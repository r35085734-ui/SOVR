package com.sovr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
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
import com.sovr.app.data.db.SleepScheduleEntity
import com.sovr.app.data.db.WeekDays
import com.sovr.app.ui.components.DetailScaffold
import com.sovr.app.ui.components.RepeatDaysSelector
import com.sovr.app.ui.components.SectionHeader
import com.sovr.app.ui.components.TimeInputField
import com.sovr.app.ui.sovrApp
import kotlinx.coroutines.launch

@Composable
fun SleepScreen(onBack: () -> Unit) {
    val app = sovrApp()
    val scope = rememberCoroutineScope()

    val sleepEnabled by app.scheduleRepository.sleepEnabled.collectAsState(initial = false)
    val schedule by app.scheduleRepository.sleep.collectAsState(initial = null)

    var bedtime by remember { mutableStateOf<Int?>(null) }
    var wake by remember { mutableStateOf<Int?>(null) }
    var repeatDays by remember { mutableStateOf(WeekDays.ALL) }

    LaunchedEffect(schedule) {
        schedule?.let {
            bedtime = it.bedtimeMinutes
            wake = it.wakeMinutes
            repeatDays = it.repeatDays
        }
    }

    fun save() {
        val b = bedtime ?: return
        val w = wake ?: return
        scope.launch {
            app.scheduleRepository.saveSleep(
                SleepScheduleEntity(
                    bedtimeMinutes = b,
                    wakeMinutes = w,
                    repeatDays = repeatDays,
                    enabled = sleepEnabled
                )
            )
            app.scheduler.rescheduleAll()
        }
    }

    val duration = if (bedtime != null && wake != null) {
        val raw = (wake!! - bedtime!!) % (24 * 60)
        val h = if (raw < 0) raw + 24 * 60 else raw
        "${h / 60}h ${h % 60}m"
    } else "--"

    DetailScaffold("Sleep schedule", onBack) { padding ->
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Schedule", style = MaterialTheme.typography.titleMedium)
                        Text("Bedtime reminders", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = sleepEnabled,
                        onCheckedChange = { value ->
                            scope.launch {
                                app.scheduleRepository.setSleepEnabled(value)
                                app.scheduler.rescheduleAll()
                            }
                        }
                    )
                }
            }

            SectionHeader("Bedtime")
            TimeInputField("Bedtime", bedtime, onChange = { bedtime = it; save() })
            SectionHeader("Wake-up")
            TimeInputField("Wake-up time", wake, onChange = { wake = it; save() })

            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Planned sleep duration", style = MaterialTheme.typography.labelMedium)
                    Text(duration, style = MaterialTheme.typography.headlineMedium)
                }
            }

            Text("Repeat days", style = MaterialTheme.typography.labelLarge)
            RepeatDaysSelector(repeatDays) { value ->
                repeatDays = value
                save()
            }

            Text(
                "SOVR only reminds you at bedtime; it never changes Android system settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
