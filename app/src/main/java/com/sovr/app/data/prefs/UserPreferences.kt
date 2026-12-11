package com.sovr.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sovr_prefs")

/**
 * User-facing settings stored as preferences. Feature switches live here and are
 * read by the scheduler before any notification/alarm is queued.
 */
class UserPreferences(private val context: Context) {

    private object Keys {
        val waterEnabled = booleanPreferencesKey("water_enabled")
        val waterStart = intPreferencesKey("water_start_minutes")       // from midnight
        val waterEnd = intPreferencesKey("water_end_minutes")
        val waterInterval = intPreferencesKey("water_interval_minutes")  // default 120
        val waterGoal = intPreferencesKey("water_goal_ml")              // default 2000

        val exerciseEnabled = booleanPreferencesKey("exercise_enabled")
        val exerciseReminderMinutes = intPreferencesKey("exercise_reminder_minutes") // default 18:00
        val exerciseRepeatDays = intPreferencesKey("exercise_repeat_days")        // default every day

        val wakeAlarmEnabled = booleanPreferencesKey("wake_alarm_enabled")
        val sleepEnabled = booleanPreferencesKey("sleep_enabled")
    }

    val waterEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.waterEnabled] ?: false }
    val waterStart: Flow<Int> = context.dataStore.data.map { it[Keys.waterStart] ?: 8 * 60 }
    val waterEnd: Flow<Int> = context.dataStore.data.map { it[Keys.waterEnd] ?: 22 * 60 }
    val waterInterval: Flow<Int> = context.dataStore.data.map { it[Keys.waterInterval] ?: 120 }
    val waterGoal: Flow<Int> = context.dataStore.data.map { it[Keys.waterGoal] ?: 2000 }

    val exerciseEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.exerciseEnabled] ?: false }
    val exerciseReminderMinutes: Flow<Int> = context.dataStore.data.map { it[Keys.exerciseReminderMinutes] ?: 18 * 60 }
    val exerciseRepeatDays: Flow<Int> = context.dataStore.data.map { it[Keys.exerciseRepeatDays] ?: 0 }  // 0 = every day
    val wakeAlarmEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.wakeAlarmEnabled] ?: false }
    val sleepEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.sleepEnabled] ?: false }

    suspend fun setWaterEnabled(value: Boolean) = context.dataStore.edit { it[Keys.waterEnabled] = value }
    suspend fun setWaterStart(minutes: Int) = context.dataStore.edit { it[Keys.waterStart] = minutes }
    suspend fun setWaterEnd(minutes: Int) = context.dataStore.edit { it[Keys.waterEnd] = minutes }
    suspend fun setWaterInterval(minutes: Int) = context.dataStore.edit { it[Keys.waterInterval] = minutes }
    suspend fun setWaterGoal(ml: Int) = context.dataStore.edit { it[Keys.waterGoal] = ml }

    suspend fun setExerciseEnabled(value: Boolean) = context.dataStore.edit { it[Keys.exerciseEnabled] = value }
    suspend fun setExerciseReminderMinutes(minutes: Int) = context.dataStore.edit { it[Keys.exerciseReminderMinutes] = minutes }
    suspend fun setExerciseRepeatDays(repeatDays: Int) = context.dataStore.edit { it[Keys.exerciseRepeatDays] = repeatDays }
    suspend fun setWakeAlarmEnabled(value: Boolean) = context.dataStore.edit { it[Keys.wakeAlarmEnabled] = value }
    suspend fun setSleepEnabled(value: Boolean) = context.dataStore.edit { it[Keys.sleepEnabled] = value }
}
