package com.sovr.app.data.repository

import com.sovr.app.data.db.WaterIntakeDao
import com.sovr.app.data.db.WaterIntakeEntity
import com.sovr.app.data.prefs.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class WaterRepository(
    private val dao: WaterIntakeDao,
    private val prefs: UserPreferences
) {
    val enabled: Flow<Boolean> = prefs.waterEnabled
    val goalMl: Flow<Int> = prefs.waterGoal
    val intervalMinutes: Flow<Int> = prefs.waterInterval

    fun todayTotal(date: LocalDate): Flow<Int> = dao.observeTotalForDate(date)

    suspend fun addIntake(amountMl: Int, date: LocalDate = LocalDate.now()) {
        dao.insert(WaterIntakeEntity(date = date, amountMl = amountMl))
    }

    suspend fun intakeForDate(date: LocalDate): List<WaterIntakeEntity> = dao.forDate(date)

    /** Returns (startMinutes, endMinutes, intervalMinutes). */
    suspend fun scheduleSettings(): Triple<Int, Int, Int> = Triple(
        prefs.waterStart.first(),
        prefs.waterEnd.first(),
        prefs.waterInterval.first()
    )

    suspend fun setEnabled(value: Boolean) = prefs.setWaterEnabled(value)
    suspend fun setInterval(minutes: Int) = prefs.setWaterInterval(minutes)
    suspend fun setGoal(ml: Int) = prefs.setWaterGoal(ml)
    suspend fun setWindow(start: Int, end: Int) {
        prefs.setWaterStart(start)
        prefs.setWaterEnd(end)
    }
}
