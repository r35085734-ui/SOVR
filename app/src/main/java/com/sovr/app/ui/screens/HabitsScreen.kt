package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sovr.app.data.db.HabitCompletionEntity
import com.sovr.app.data.db.HabitEntity
import com.sovr.app.data.db.repeatDaysMatch
import com.sovr.app.ui.components.DetailScaffold
import com.sovr.app.ui.components.habitIcon
import com.sovr.app.ui.formatTime
import com.sovr.app.ui.sovrApp
import com.sovr.app.ui.weekDaySummary
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun HabitsScreen(onBack: () -> Unit) {
    val app = sovrApp()
    val scope = rememberCoroutineScope()
    val habits by app.habitRepository.habits.collectAsState(initial = emptyList())
    val completions by app.habitRepository.completions.collectAsState(initial = emptyList())
    val today = remember { LocalDate.now() }

    var editing by remember { mutableStateOf<HabitEntity?>(null) }
    var showNew by remember { mutableStateOf(false) }

    DetailScaffold("Habits", onBack) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (habits.isEmpty()) {
                Text(
                    "No habits yet. Tap + to create one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(habits, key = { it.id }) { habit ->
                        HabitRow(
                            habit = habit,
                            completion = completions.firstOrNull { it.habitId == habit.id && it.date == today },
                            streak = streakFrom(completions, habit.id, today),
                            onToggleEnabled = { enabled ->
                                scope.launch {
                                    app.habitRepository.setEnabled(habit.id, enabled)
                                    app.scheduler.rescheduleAll()
                                }
                            },
                            onComplete = {
                                scope.launch { app.habitRepository.setCompleted(habit.id, today) }
                            },
                            onSkip = {
                                scope.launch { app.habitRepository.setSkipped(habit.id, today) }
                            },
                            onEdit = { editing = habit },
                            onDelete = {
                                scope.launch { app.habitRepository.delete(habit) }
                            }
                        )
                    }
                }
            }
            FloatingActionButton(
                onClick = { showNew = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
            ) { Icon(Icons.Filled.Add, contentDescription = "Add habit") }
        }
    }

    if (showNew) {
        HabitEditDialog(
            initial = null,
            onDismiss = { showNew = false },
            onSave = { habit ->
                scope.launch {
                    app.habitRepository.save(habit)
                    app.scheduler.rescheduleAll()
                }
                showNew = false
            }
        )
    }
    editing?.let { habit ->
        HabitEditDialog(
            initial = habit,
            onDismiss = { editing = null },
            onSave = { updated ->
                scope.launch {
                    app.habitRepository.save(updated)
                    app.scheduler.rescheduleAll()
                }
                editing = null
            }
        )
    }
}

@Composable
private fun HabitRow(
    habit: HabitEntity,
    completion: HabitCompletionEntity?,
    streak: Int,
    onToggleEnabled: (Boolean) -> Unit,
    onComplete: () -> Unit,
    onSkip: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = habitIcon(habit.iconName),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(habit.name, fontWeight = FontWeight.SemiBold)
                    Text(
                        buildString {
                            append(habit.category.name.lowercase().replaceFirstChar { it.uppercase() })
                            if (habit.reminderMinutes >= 0) append(" · ${formatTime(habit.reminderMinutes)}")
                            append(" · ${weekDaySummary(habit.repeatDays)}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = habit.enabled, onCheckedChange = onToggleEnabled)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Streak: $streak", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onComplete) { Icon(Icons.Filled.CheckCircle, "Complete") }
                IconButton(onClick = onSkip) { Icon(Icons.Filled.SkipNext, "Skip") }
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Edit") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Delete") }
            }
        }
    }
}

private fun streakFrom(completions: List<HabitCompletionEntity>, habitId: Long, date: LocalDate): Int {
    val done = completions.filter { it.habitId == habitId && it.completed }.map { it.date }.toSet()
    var count = 0
    var cursor = date
    if (date !in done) cursor = cursor.minusDays(1)
    while (cursor in done) {
        count++
        cursor = cursor.minusDays(1)
    }
    return count
}
