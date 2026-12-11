package com.sovr.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Days of the week a schedule repeats on. Stored as a bitmask in the DB. */
object WeekDays {
    const val MONDAY = 1
    const val TUESDAY = 1 shl 1
    const val WEDNESDAY = 1 shl 2
    const val THURSDAY = 1 shl 3
    const val FRIDAY = 1 shl 4
    const val SATURDAY = 1 shl 5
    const val SUNDAY = 1 shl 6
    const val ALL = MONDAY or TUESDAY or WEDNESDAY or THURSDAY or FRIDAY or SATURDAY or SUNDAY
}

enum class HabitCategory { HEALTH, FITNESS, SLEEP, PERSONAL, CUSTOM }

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val category: HabitCategory = HabitCategory.PERSONAL,
    val iconName: String = "star",
    /** Reminder time of day, minutes from midnight. -1 = no reminder. */
    val reminderMinutes: Int = -1,
    /** Bitmask of weekdays from [WeekDays]. 0 = every day. */
    val repeatDays: Int = WeekDays.ALL,
    val enabled: Boolean = true,
    val createdAt: LocalDate = LocalDate.now()
)

@Entity(
    tableName = "habit_completions",
    primaryKeys = ["habitId", "date"]
)
data class HabitCompletionEntity(
    val habitId: Long,
    val date: LocalDate,
    val completed: Boolean = false,
    val skipped: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_intake")
data class WaterIntakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercise_sessions")
data class ExerciseSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val durationMinutes: Int = 0,
    val date: LocalDate,
    val completed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String = "Alarm",
    /** Minutes from midnight. */
    val timeMinutes: Int,
    /** Bitmask of weekdays from [WeekDays]. 0 = once. */
    val repeatDays: Int = 0,
    val enabled: Boolean = true
)

/** True when [repeatDays] (bitmask of [WeekDays]) includes [date]'s weekday. 0 = every day. */
fun repeatDaysMatch(repeatDays: Int, date: LocalDate): Boolean {
    if (repeatDays == 0) return true
    val bit = 1 shl (date.dayOfWeek.value - 1)
    return (repeatDays and bit) != 0
}

@Entity(tableName = "sleep_schedules")
data class SleepScheduleEntity(
    @PrimaryKey val id: Int = 1,
    val bedtimeMinutes: Int,
    val wakeMinutes: Int,
    val repeatDays: Int = WeekDays.ALL,
    val enabled: Boolean = false
)
