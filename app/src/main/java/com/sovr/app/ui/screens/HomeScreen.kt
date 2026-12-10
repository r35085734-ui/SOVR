package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sovr.app.ui.components.DashboardCard

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val cards = listOf(
        Triple("Discipline Score", "--%", "Calculated from completed habits & active limits"),
        Triple("Today's Habits", "0 / 0", "Complete habits to raise your score"),
        Triple("Screen Time", "--", "Needs Usage Access (Phase 4)"),
        Triple("Focus Time", "--", "Focus mode arrives in Phase 5"),
        Triple("Websites Blocked", "0", "Blocklist engine in Phase 3"),
        Triple("Habit Streak", "0 days", "Tracks consecutive completed days")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Today at a glance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        items(cards) { (title, value, caption) ->
            DashboardCard(title = title, value = value, caption = caption)
        }
    }
}
