package com.sovr.app.data.repository

import com.sovr.app.data.db.ExerciseSessionDao
import com.sovr.app.data.db.ExerciseSessionEntity
import com.sovr.app.data.prefs.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ExerciseRepository(
    private val dao: ExerciseSessionDao,
    private val prefs: UserPreferences
) {
    val enabled: Flow<Boolean> = prefs.exerciseEnabled
    val sessions: Flow<List<ExerciseSessionEntity>> = dao.observeAll()

    val reminderMinutes: Flow<Int> = prefs.exerciseReminderMinutes
    val repeatDays: Flow<Int> = prefs.exerciseRepeatDays

    suspend fun addSession(name: String, durationMinutes: Int, date: LocalDate = LocalDate.now()) {
        dao.upsert(ExerciseSessionEntity(name = name, durationMinutes = durationMinutes, date = date))
    }

    suspend fun markCompleted(id: Long) = dao.markCompleted(id)
    suspend fun delete(session: ExerciseSessionEntity) = dao.delete(session)
    suspend fun sessionsForDate(date: LocalDate): List<ExerciseSessionEntity> = dao.forDate(date)

    suspend fun setEnabled(value: Boolean) = prefs.setExerciseEnabled(value)
    suspend fun setReminder(minutes: Int, days: Int) {
        prefs.setExerciseReminderMinutes(minutes)
        prefs.setExerciseRepeatDays(days)
    }
    suspend fun currentReminder(): Pair<Int, Int> = prefs.exerciseReminderMinutes.first() to prefs.exerciseRepeatDays.first()
}
