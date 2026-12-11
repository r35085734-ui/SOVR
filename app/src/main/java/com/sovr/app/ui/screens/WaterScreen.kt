package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.sovr.app.ui.components.SectionHeader
import com.sovr.app.ui.components.TimeInputField
import com.sovr.app.ui.sovrApp
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun WaterScreen(onBack: () -> Unit) {
    val app = sovrApp()
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }

    val enabled by app.waterRepository.enabled.collectAsState(initial = false)
    val goal by app.waterRepository.goalMl.collectAsState(initial = 2000)
    val interval by app.waterRepository.intervalMinutes.collectAsState(initial = 120)
    val total by app.waterRepository.todayTotal(today).collectAsState(initial = 0)

    var startMin by remember { mutableStateOf<Int?>(null) }
    var endMin by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        val (s, e, _) = app.waterRepository.scheduleSettings()
        startMin = s
        endMin = e
    }

    fun applyWindow() {
        val s = startMin ?: return
        val e = endMin ?: return
        scope.launch {
            app.waterRepository.setWindow(s, e)
            app.scheduler.scheduleWater()
        }
    }

    DetailScaffold("Water", onBack) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Reminders", modifier = Modifier.weight(1f))
                        Switch(
                            checked = enabled,
                            onCheckedChange = { value ->
                                scope.launch {
                                    app.waterRepository.setEnabled(value)
                                    app.scheduler.rescheduleAll()
                                }
                            }
                        )
                    }
                    Text("Today", style = MaterialTheme.typography.labelMedium)
                    LinearProgressIndicator(
                        progress = { if (goal > 0) total.toFloat() / goal else 0f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("$total / $goal ml", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { scope.launch { app.waterRepository.addIntake(250) } }) { Text("+250 ml") }
                        Button(onClick = { scope.launch { app.waterRepository.addIntake(500) } }) { Text("+500 ml") }
                    }
                }
            }

            SectionHeader("Schedule")
            TimeInputField("Start time", startMin, onChange = { startMin = it; applyWindow() })
            TimeInputField("End time", endMin, onChange = { endMin = it; applyWindow() })
            NumericField("Interval (minutes)", interval.toString(), onChange = { value ->
                scope.launch {
                    app.waterRepository.setInterval(value)
                    app.scheduler.scheduleWater()
                }
            })
            NumericField("Daily goal (ml)", goal.toString(), onChange = { value ->
                scope.launch { app.waterRepository.setGoal(value) }
            })
        }
    }
}
