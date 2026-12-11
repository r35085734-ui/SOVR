package com.sovr.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString()

    @TypeConverter
    fun toLocalDate(value: String): LocalDate = LocalDate.parse(value)
}

@Database(
    entities = [
        HabitEntity::class,
        HabitCompletionEntity::class,
        WaterIntakeEntity::class,
        ExerciseSessionEntity::class,
        AlarmEntity::class,
        SleepScheduleEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SovrDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun exerciseSessionDao(): ExerciseSessionDao
    abstract fun alarmDao(): AlarmDao
    abstract fun sleepScheduleDao(): SleepScheduleDao

    companion object {
        @Volatile
        private var INSTANCE: SovrDatabase? = null

        fun get(context: Context): SovrDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SovrDatabase::class.java,
                    "sovr.db"
                ).build()
                    .also { INSTANCE = it }
            }
    }
}
