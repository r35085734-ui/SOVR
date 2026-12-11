package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sovr.app.data.db.repeatDaysMatch
import com.sovr.app.ui.components.DashboardCard
import com.sovr.app.ui.components.SectionHeader
import com.sovr.app.ui.formatTime
import com.sovr.app.ui.navigation.Routes
import com.sovr.app.ui.sovrApp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val app = sovrApp()
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }

    val habits by app.habitRepository.habits.collectAsState(initial = emptyList())
    val completions by app.habitRepository.completions.collectAsState(initial = emptyList())
    val waterTotal by app.waterRepository.todayTotal(today).collectAsState(initial = 0)
    val waterGoal by app.waterRepository.goalMl.collectAsState(initial = 2000)

    val scheduled = habits.filter { it.enabled && repeatDaysMatch(it.repeatDays, today) }
    val completedCount = scheduled.count { h ->
        completions.any { it.habitId == h.id && it.date == today && it.completed }
    }
    val percent = if (scheduled.isEmpty()) 0 else completedCount * 100 / scheduled.size
    val upcoming = scheduled.filter { it.reminderMinutes >= 0 }.sortedBy { it.reminderMinutes }

    val hour = LocalTime.now().hour
    val greeting = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    today.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(greeting, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            }
        }

        item {
            DashboardCard("Daily progress", "$percent%", "$completedCount of ${scheduled.size} habits completed")
        }

        item {
            DashboardCard("Hydration", "$waterTotal / $waterGoal ml", "Daily water goal") {
                LinearProgressIndicator(
                    progress = { if (waterGoal > 0) waterTotal.toFloat() / waterGoal else 0f },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        }

        item { SectionHeader("Today's checklist") }
        item {
            if (scheduled.isEmpty()) {
                Text("No habits scheduled today.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    scheduled.forEach { h ->
                        val completed = completions.any { it.habitId == h.id && it.date == today && it.completed }
                        val skipped = completions.any { it.habitId == h.id && it.date == today && it.skipped }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(h.name, modifier = Modifier.weight(1f))
                            Text(
                                when {
                                    completed -> "Completed"
                                    skipped -> "Skipped"
                                    else -> "Pending"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { scope.launch { app.habitRepository.setCompleted(h.id, today) } }) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    "Complete",
                                    tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            }
                            IconButton(onClick = { scope.launch { app.habitRepository.setSkipped(h.id, today) } }) {
                                Icon(
                                    Icons.Filled.SkipNext,
                                    "Skip",
                                    tint = if (skipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Upcoming reminders")
                if (upcoming.isEmpty()) {
                    Text("No reminders scheduled.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    upcoming.forEach { h ->
                        Text("• ${h.name} at ${formatTime(h.reminderMinutes)}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item { SectionHeader("Quick actions") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onNavigate(Routes.HABITS) }) { Text("Habits") }
                Button(onClick = { onNavigate(Routes.WATER) }) { Text("Water") }
                Button(onClick = { onNavigate(Routes.EXERCISE) }) { Text("Exercise") }
            }
        }
    }
}
