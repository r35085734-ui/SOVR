package com.sovr.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sovr.app.ui.components.SectionHeader
import com.sovr.app.ui.sovrApp
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val app = sovrApp()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val waterEnabled by app.waterRepository.enabled.collectAsState(initial = false)
    val exerciseEnabled by app.exerciseRepository.enabled.collectAsState(initial = false)
    val wakeEnabled by app.scheduleRepository.wakeAlarmEnabled.collectAsState(initial = false)
    val sleepEnabled by app.scheduleRepository.sleepEnabled.collectAsState(initial = false)

    var notifGranted by remember { mutableStateOf(hasNotifPermission(context)) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)

        SectionHeader("Control Center")
        SettingsSwitchRow("Water reminders", waterEnabled) { value ->
            scope.launch {
                app.waterRepository.setEnabled(value)
                app.scheduler.rescheduleAll()
            }
        }
        SettingsSwitchRow("Exercise reminders", exerciseEnabled) { value ->
            scope.launch {
                app.exerciseRepository.setEnabled(value)
                app.scheduler.rescheduleAll()
            }
        }
        SettingsSwitchRow("Wake-up alarm", wakeEnabled) { value ->
            scope.launch {
                app.scheduleRepository.setWakeAlarmEnabled(value)
                app.scheduler.rescheduleAll()
            }
        }
        SettingsSwitchRow("Sleep schedule", sleepEnabled) { value ->
            scope.launch {
                app.scheduleRepository.setSleepEnabled(value)
                app.scheduler.rescheduleAll()
            }
        }

        SectionHeader("Notifications")
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Notifications", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (notifGranted) "Allowed" else "Not allowed — reminders won't show",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!notifGranted) {
                    Button(onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text("Grant")
                    }
                }
            }
        }

        Text(
            "You stay in control of every feature. Data never leaves this device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSwitchRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = onToggle)
        }
    }
}

private fun hasNotifPermission(context: android.content.Context): Boolean =
    android.os.Build.VERSION.SDK_INT < 33 ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
