package com.sovr.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: Long): HabitEntity?

    @Query("SELECT * FROM habits WHERE enabled = 1")
    fun observeEnabled(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habit: HabitEntity): Long

    @Update
    suspend fun update(habit: HabitEntity)

    @Delete
    suspend fun delete(habit: HabitEntity)
}

@Dao
interface HabitCompletionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(completion: HabitCompletionEntity)

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId AND date = :date")
    suspend fun get(habitId: Long, date: LocalDate): HabitCompletionEntity?

    @Delete
    suspend fun delete(completion: HabitCompletionEntity)

    /** Latest completion record per habit (for streak/history). */
    @Query("SELECT * FROM habit_completions ORDER BY date DESC")
    fun observeAll(): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions WHERE date = :date")
    suspend fun forDate(date: LocalDate): List<HabitCompletionEntity>

    @Query("SELECT COUNT(*) FROM habit_completions WHERE habitId = :habitId")
    suspend fun countForHabit(habitId: Long): Int
}

@Dao
interface WaterIntakeDao {
    @Insert
    suspend fun insert(intake: WaterIntakeEntity): Long

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_intake WHERE date = :date")
    fun observeTotalForDate(date: LocalDate): Flow<Int>

    @Query("SELECT * FROM water_intake WHERE date = :date ORDER BY timestamp")
    suspend fun forDate(date: LocalDate): List<WaterIntakeEntity>

    @Delete
    suspend fun delete(intake: WaterIntakeEntity)
}

@Dao
interface ExerciseSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: ExerciseSessionEntity): Long

    @Query("SELECT * FROM exercise_sessions WHERE date = :date ORDER BY timestamp")
    suspend fun forDate(date: LocalDate): List<ExerciseSessionEntity>

    @Query("SELECT * FROM exercise_sessions ORDER BY date DESC")
    fun observeAll(): Flow<List<ExerciseSessionEntity>>

    @Query("UPDATE exercise_sessions SET completed = 1 WHERE id = :id")
    suspend fun markCompleted(id: Long)

    @Delete
    suspend fun delete(session: ExerciseSessionEntity)
}

@Dao
interface AlarmDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(alarm: AlarmEntity): Long

    @Query("SELECT * FROM alarms ORDER BY timeMinutes")
    fun observeAll(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE id = :id")
    suspend fun getById(id: Long): AlarmEntity?

    @Delete
    suspend fun delete(alarm: AlarmEntity)
}

@Dao
interface SleepScheduleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(schedule: SleepScheduleEntity)

    @Query("SELECT * FROM sleep_schedules WHERE id = 1")
    fun observe(): Flow<SleepScheduleEntity?>

    @Query("SELECT * FROM sleep_schedules WHERE id = 1")
    suspend fun get(): SleepScheduleEntity?
}
