package com.sovr.app.services.notification

object ReminderActions {
    const val ACTION_HABIT = "com.sovr.app.action.HABIT_REMINDER"
    const val ACTION_WATER = "com.sovr.app.action.WATER_REMINDER"
    const val ACTION_EXERCISE = "com.sovr.app.action.EXERCISE_REMINDER"
    const val ACTION_WAKE = "com.sovr.app.action.WAKE_ALARM"
    const val ACTION_SLEEP = "com.sovr.app.action.SLEEP_REMINDER"
    const val ACTION_SNOOZE = "com.sovr.app.action.SNOOZE"
    const val ACTION_SNOOZE_FIRED = "com.sovr.app.action.SNOOZE_FIRED"
    const val ACTION_WATER_INTAKE = "com.sovr.app.action.WATER_INTAKE"

    const val EXTRA_HABIT_ID = "habit_id"
    const val EXTRA_ALARM_ID = "alarm_id"
    const val EXTRA_AMOUNT = "amount_ml"
}
