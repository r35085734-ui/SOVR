package com.sovr.app.services.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sovr.app.SovrApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Re-schedules all alarms after device reboot and after clock / timezone changes
 * so reminders survive restarts and never fire twice due to a clock jump.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val app = context.applicationContext as SovrApp
            CoroutineScope(Dispatchers.IO).launch { app.scheduler.rescheduleAll() }
        }
    }
}
