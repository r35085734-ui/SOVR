package com.sovr.app

import android.app.Application
import com.sovr.app.data.db.SovrDatabase
import com.sovr.app.data.prefs.UserPreferences
import com.sovr.app.data.repository.ExerciseRepository
import com.sovr.app.data.repository.HabitRepository
import com.sovr.app.data.repository.ScheduleRepository
import com.sovr.app.data.repository.WaterRepository
import com.sovr.app.services.notification.NotificationChannels
import com.sovr.app.services.reminders.ReminderScheduler

/**
 * Manual dependency container. SOVR is a single-user, single-device app; a simple
 * Application-scoped holder keeps dependencies explicit without Hilt overhead.
 */
class SovrApp : Application() {

    val database: SovrDatabase by lazy { SovrDatabase.get(this) }
    val preferences: UserPreferences by lazy { UserPreferences(this) }

    val habitRepository: HabitRepository by lazy {
        HabitRepository(database.habitDao(), database.habitCompletionDao())
    }
    val waterRepository: WaterRepository by lazy {
        WaterRepository(database.waterIntakeDao(), preferences)
    }
    val exerciseRepository: ExerciseRepository by lazy {
        ExerciseRepository(database.exerciseSessionDao(), preferences)
    }
    val scheduleRepository: ScheduleRepository by lazy {
        ScheduleRepository(database.alarmDao(), database.sleepScheduleDao(), preferences)
    }
    val scheduler: ReminderScheduler by lazy {
        ReminderScheduler(this, habitRepository, waterRepository, exerciseRepository, scheduleRepository)
    }

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.create(this)
    }
}
