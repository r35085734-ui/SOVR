package com.sovr.app.data.repository

import com.sovr.app.data.db.HabitCompletionDao
import com.sovr.app.data.db.HabitCompletionEntity
import com.sovr.app.data.db.HabitDao
import com.sovr.app.data.db.HabitEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** All habit + completion access. Single source for habit domain logic. */
class HabitRepository(
    private val habitDao: HabitDao,
    private val completionDao: HabitCompletionDao
) {
    val habits: Flow<List<HabitEntity>> = habitDao.observeAll()
    val completions: Flow<List<HabitCompletionEntity>> = completionDao.observeAll()

    suspend fun save(habit: HabitEntity): Long = habitDao.upsert(habit)
    suspend fun delete(habit: HabitEntity) = habitDao.delete(habit)
    suspend fun get(id: Long): HabitEntity? = habitDao.getById(id)

    suspend fun setEnabled(id: Long, enabled: Boolean) {
        habitDao.getById(id)?.let { habitDao.update(it.copy(enabled = enabled)) }
    }

    /** Marks a habit complete for [date]. Overwrites a previous skip. */
    suspend fun setCompleted(habitId: Long, date: LocalDate) {
        completionDao.upsert(HabitCompletionEntity(habitId, date, completed = true, skipped = false))
    }

    /** Marks a habit skipped for [date] (does not count as completed). */
    suspend fun setSkipped(habitId: Long, date: LocalDate) {
        completionDao.upsert(HabitCompletionEntity(habitId, date, completed = false, skipped = true))
    }

    /** Clears the completion record for [date] (back to pending). */
    suspend fun clearStatus(habitId: Long, date: LocalDate) {
        completionDao.get(habitId, date)?.let { completionDao.delete(it) }
    }

    suspend fun completionsFor(date: LocalDate): List<HabitCompletionEntity> = completionDao.forDate(date)
    suspend fun completionFor(habitId: Long, date: LocalDate): HabitCompletionEntity? =
        completionDao.get(habitId, date)

    /** Consecutive completed days ending today (or yesterday if today not yet done). */
    suspend fun streakDays(habitId: Long): Int {
        var streak = 0
        var cursor = LocalDate.now()
        if (completionDao.get(habitId, cursor)?.completed != true) cursor = cursor.minusDays(1)
        while (completionDao.get(habitId, cursor)?.completed == true) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
