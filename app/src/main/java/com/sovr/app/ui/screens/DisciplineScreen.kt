package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sovr.app.ui.navigation.Routes

private data class DisciplineFeature(val label: String, val caption: String, val icon: ImageVector, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisciplineScreen(onNavigate: (String) -> Unit) {
    val features = listOf(
        DisciplineFeature("Habit management", "Create, edit and track daily habits", Icons.Filled.List, Routes.HABITS),
        DisciplineFeature("Water reminders", "Hydration schedule and daily goal", Icons.Filled.WaterDrop, Routes.WATER),
        DisciplineFeature("Exercise reminders", "Workout schedule and sessions", Icons.Filled.DirectionsRun, Routes.EXERCISE),
        DisciplineFeature("Wake-up alarm", "Recurring alarms with snooze", Icons.Filled.Alarm, Routes.ALARM),
        DisciplineFeature("Sleep schedule", "Bedtime reminders and sleep goal", Icons.Filled.Bedtime, Routes.SLEEP)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Discipline", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        features.forEach { feature ->
            Card(onClick = { onNavigate(feature.route) }, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(feature.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.padding(start = 14.dp)) {
                        Text(feature.label, fontWeight = FontWeight.SemiBold)
                        Text(
                            feature.caption,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
