package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sovr.app.ui.components.DetailScaffold
import com.sovr.app.ui.components.NumericField
import com.sovr.app.ui.components.RepeatDaysSelector
import com.sovr.app.ui.components.SectionHeader
import com.sovr.app.ui.components.TimeInputField
import com.sovr.app.ui.sovrApp
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun ExerciseScreen(onBack: () -> Unit) {
    val app = sovrApp()
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }

    val enabled by app.exerciseRepository.enabled.collectAsState(initial = false)
    val reminderMin by app.exerciseRepository.reminderMinutes.collectAsState(initial = 18 * 60)
    val repeatDays by app.exerciseRepository.repeatDays.collectAsState(initial = 0)
    val sessions by app.exerciseRepository.sessions.collectAsState(initial = emptyList())
    val todaySessions = remember(sessions) { sessions.filter { it.date == today } }

    var name by remember { mutableStateOf("") }
    var dur by remember { mutableStateOf("30") }

    DetailScaffold("Exercise", onBack) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reminders", modifier = Modifier.weight(1f))
                    Switch(
                        checked = enabled,
                        onCheckedChange = { value ->
                            scope.launch {
                                app.exerciseRepository.setEnabled(value)
                                app.scheduler.rescheduleAll()
                            }
                        }
                    )
                }
            }

            SectionHeader("Reminder time")
            TimeInputField("Time", reminderMin, onChange = { value ->
                scope.launch {
                    app.exerciseRepository.setReminder(value ?: 18 * 60, repeatDays)
                    app.scheduler.scheduleExercise()
                }
            })
            Text("Repeat days", style = MaterialTheme.typography.labelLarge)
            RepeatDaysSelector(repeatDays) { value ->
                scope.launch {
                    app.exerciseRepository.setReminder(reminderMin, value)
                    app.scheduler.scheduleExercise()
                }
            }

            SectionHeader("Add session")
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Workout name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            NumericField("Duration (minutes)", dur, onChange = { dur = it.toString() })
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        scope.launch { app.exerciseRepository.addSession(name.trim(), dur.toIntOrNull() ?: 0) }
                        name = ""
                        dur = "30"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add session") }

            SectionHeader("Today")
            if (todaySessions.isEmpty()) {
                Text(
                    "No sessions logged today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                todaySessions.forEach { session ->
                    Card {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(session.name, modifier = Modifier.weight(1f))
                            Text("${session.durationMinutes} min", style = MaterialTheme.typography.bodySmall)
                            IconButton(onClick = { scope.launch { app.exerciseRepository.markCompleted(session.id) } }) {
                                Icon(Icons.Filled.CheckCircle, "Completed", tint = if (session.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                            }
                            IconButton(onClick = { scope.launch { app.exerciseRepository.delete(session) } }) {
                                Icon(Icons.Filled.Delete, "Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}
