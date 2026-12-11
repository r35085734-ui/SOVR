package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sovr.app.data.db.AlarmEntity
import com.sovr.app.data.db.WeekDays
import com.sovr.app.ui.components.DetailScaffold
import com.sovr.app.ui.components.RepeatDaysSelector
import com.sovr.app.ui.components.TimeInputField
import com.sovr.app.ui.formatTime
import com.sovr.app.ui.sovrApp
import com.sovr.app.ui.weekDaySummary
import kotlinx.coroutines.launch

@Composable
fun AlarmScreen(onBack: () -> Unit) {
    val app = sovrApp()
    val scope = rememberCoroutineScope()

    val alarms by app.scheduleRepository.alarms.collectAsState(initial = emptyList())
    val wakeEnabled by app.scheduleRepository.wakeAlarmEnabled.collectAsState(initial = false)

    var showNew by remember { mutableStateOf(false) }

    DetailScaffold("Wake-up alarms", onBack) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alarms", fontWeight = FontWeight.SemiBold)
                            Text("Wake-up alarm system", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = wakeEnabled,
                            onCheckedChange = { value ->
                                scope.launch {
                                    app.scheduleRepository.setWakeAlarmEnabled(value)
                                    app.scheduler.rescheduleAll()
                                }
                            }
                        )
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(alarms, key = { it.id }) { alarm ->
                        AlarmRow(
                            alarm = alarm,
                            wakeEnabled = wakeEnabled,
                            onToggle = { value ->
                                scope.launch {
                                    app.scheduleRepository.saveAlarm(alarm.copy(enabled = value))
                                    app.scheduler.rescheduleAll()
                                }
                            },
                            onDelete = {
                                scope.launch {
                                    app.scheduleRepository.deleteAlarm(alarm)
                                    app.scheduler.rescheduleAll()
                                }
                            }
                        )
                    }
                }
            }
            FloatingActionButton(
                onClick = { showNew = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
            ) { Icon(Icons.Filled.Add, contentDescription = "Add alarm") }
        }
    }

    if (showNew) {
        AlarmEditDialog(
            onDismiss = { showNew = false },
            onSave = { alarm ->
                scope.launch {
                    app.scheduleRepository.saveAlarm(alarm)
                    app.scheduler.rescheduleAll()
                }
                showNew = false
            }
        )
    }
}

@Composable
private fun AlarmRow(
    alarm: AlarmEntity,
    wakeEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(formatTime(alarm.timeMinutes), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    if (alarm.label.isBlank()) weekDaySummary(alarm.repeatDays) else "${alarm.label} · ${weekDaySummary(alarm.repeatDays)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = alarm.enabled && wakeEnabled, onCheckedChange = onToggle)
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Delete") }
        }
    }
}

@Composable
private fun AlarmEditDialog(
    onDismiss: () -> Unit,
    onSave: (AlarmEntity) -> Unit
) {
    var label by remember { mutableStateOf("Wake up") }
    var timeMinutes by remember { mutableStateOf<Int?>(7 * 60) }
    var repeatDays by remember { mutableStateOf(WeekDays.ALL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New alarm") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true
                )
                TimeInputField("Time", timeMinutes, onChange = { timeMinutes = it })
                Text("Repeat days", style = MaterialTheme.typography.labelLarge)
                RepeatDaysSelector(repeatDays) { repeatDays = it }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val t = timeMinutes ?: return@TextButton
                    onSave(
                        AlarmEntity(
                            label = label.trim().ifBlank { "Wake up" },
                            timeMinutes = t,
                            repeatDays = repeatDays,
                            enabled = true
                        )
                    )
                },
                enabled = timeMinutes != null
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
