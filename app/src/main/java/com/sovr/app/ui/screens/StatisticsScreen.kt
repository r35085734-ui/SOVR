package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sovr.app.data.db.repeatDaysMatch
import com.sovr.app.ui.components.DashboardCard
import com.sovr.app.ui.components.SectionHeader
import com.sovr.app.ui.sovrApp
import java.time.LocalDate

@Composable
fun StatisticsScreen() {
    val app = sovrApp()
    val today = remember { LocalDate.now() }

    val habits by app.habitRepository.habits.collectAsState(initial = emptyList())
    val completions by app.habitRepository.completions.collectAsState(initial = emptyList())

    val scheduled = habits.filter { it.enabled && repeatDaysMatch(it.repeatDays, today) }
    val completedToday = scheduled.count { h ->
        completions.any { it.habitId == h.id && it.date == today && it.completed }
    }
    val percent = if (scheduled.isEmpty()) 0 else completedToday * 100 / scheduled.size
    val totalCompletedRecords = completions.count { it.completed }
    val habitsWithHistory = completions.map { it.habitId }.distinct().size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Statistics", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("From your local data.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        SectionHeader("Habits")
        DashboardCard("Active habits", habits.size.toString(), "Enabled habits in your routine")
        DashboardCard("Completed today", "$completedToday / ${scheduled.size}", "Habits completed today")
        DashboardCard("Today's progress", "$percent%", "Completed ÷ scheduled")

        SectionHeader("History")
        DashboardCard("Total completion records", totalCompletedRecords.toString(), "All time")
        DashboardCard("Habits with history", habitsWithHistory.toString(), "Habits that have a completion record")

        Text(
            "Full charts and weekly reports arrive in Phase 6.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
