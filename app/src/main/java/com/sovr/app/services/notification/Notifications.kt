package com.sovr.app.services.notification

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.sovr.app.MainActivity
import com.sovr.app.R
import com.sovr.app.data.db.HabitEntity
import com.sovr.app.services.reminders.ReminderReceiver

/** Builds and posts notifications. All builders funnel through shared helpers. */
object Notifications {

    private fun base(
        context: Context,
        channelId: String,
        title: String,
        text: String
    ): NotificationCompat.Builder {
        // Tap opens the app.
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
    }

    fun showHabit(context: Context, habit: HabitEntity) {
        post(context, base(context, NotificationChannels.HABITS, habit.name,
            if (habit.description.isBlank()) "Time for your habit." else habit.description).build())
    }

    fun showWater(context: Context) {
        val markIntent = PendingIntent.getBroadcast(
            context,
            700,
            Intent(context, ReminderReceiver::class.java).apply {
                action = ReminderActions.ACTION_WATER_INTAKE
                putExtra(ReminderActions.EXTRA_AMOUNT, 250)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        post(context, base(context, NotificationChannels.HYDRATION, "Time for water",
            "Drink a glass of water.").addAction(0, "Log 250 ml", markIntent).build())
    }

    fun showExercise(context: Context) {
        post(context, base(context, NotificationChannels.EXERCISE, "Exercise reminder",
            "Time for your workout.").build())
    }

    fun showWakeAlarm(context: Context, label: String) {
        val snooze = PendingIntent.getBroadcast(
            context,
            701,
            Intent(context, ReminderReceiver::class.java).apply { action = ReminderActions.ACTION_SNOOZE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        post(context, base(context, NotificationChannels.WAKE_ALARM, label, "Wake up!").apply {
            setCategory(NotificationCompat.CATEGORY_ALARM)
            addAction(0, "Snooze 10 min", snooze)
        }.build())
    }

    fun showSleep(context: Context) {
        post(context, base(context, NotificationChannels.SLEEP, "Bedtime",
            "Time to wind down for sleep.").build())
    }

    private fun post(context: Context, notification: Notification) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
            ) return
        }
        manager.notify(notification.hashCode(), notification)
    }
}
