package com.sovr.app.services.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sovr.app.SovrApp
import com.sovr.app.services.notification.Notifications
import com.sovr.app.services.notification.ReminderActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as SovrApp
        CoroutineScope(Dispatchers.IO).launch {
            when (intent.action) {
                ReminderActions.ACTION_HABIT -> {
                    val id = intent.getLongExtra(ReminderActions.EXTRA_HABIT_ID, -1L)
                    val habit = app.habitRepository.get(id)
                    if (habit != null) Notifications.showHabit(context, habit) else app.scheduler.rescheduleAll()
                }

                ReminderActions.ACTION_WATER -> {
                    Notifications.showWater(context)
                    app.scheduler.scheduleWater()
                }

                ReminderActions.ACTION_EXERCISE -> {
                    Notifications.showExercise(context)
                    app.scheduler.scheduleExercise()
                }

                ReminderActions.ACTION_WAKE -> {
                    val id = intent.getLongExtra(ReminderActions.EXTRA_ALARM_ID, -1L)
                    val label = app.scheduleRepository.alarm(id)?.label ?: "Wake up"
                    Notifications.showWakeAlarm(context, label)
                }

                ReminderActions.ACTION_SLEEP -> Notifications.showSleep(context)

                ReminderActions.ACTION_SNOOZE -> scheduleSnooze(context, app)

                ReminderActions.ACTION_SNOOZE_FIRED -> Notifications.showWakeAlarm(context, "Wake up")

                ReminderActions.ACTION_WATER_INTAKE -> {
                    val amount = intent.getIntExtra(ReminderActions.EXTRA_AMOUNT, 250)
                    app.waterRepository.addIntake(amount)
                }
            }
        }
    }

    private fun scheduleSnooze(context: Context, app: SovrApp) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context,
            2100,
            Intent(context, ReminderReceiver::class.java).apply {
                action = ReminderActions.ACTION_SNOOZE_FIRED
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val at = System.currentTimeMillis() + 10 * 60 * 1000L
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }
}
