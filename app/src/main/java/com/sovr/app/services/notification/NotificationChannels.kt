package com.sovr.app.services.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

/** All notification channels, created once at app startup. */
object NotificationChannels {
    const val HYDRATION = "channel_hydration"
    const val EXERCISE = "channel_exercise"
    const val WAKE_ALARM = "channel_wake_alarm"
    const val HABITS = "channel_habits"
    const val SLEEP = "channel_sleep"

    fun create(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        fun add(id: String, name: String, importance: Int) {
            manager.createNotificationChannel(
                NotificationChannel(id, name, importance).apply { description = name }
            )
        }

        add(HYDRATION, "Hydration reminders", NotificationManager.IMPORTANCE_HIGH)
        add(EXERCISE, "Exercise reminders", NotificationManager.IMPORTANCE_DEFAULT)
        add(WAKE_ALARM, "Wake-up alarms", NotificationManager.IMPORTANCE_HIGH)
        add(HABITS, "Habit reminders", NotificationManager.IMPORTANCE_DEFAULT)
        add(SLEEP, "Sleep reminders", NotificationManager.IMPORTANCE_DEFAULT)
    }
}
