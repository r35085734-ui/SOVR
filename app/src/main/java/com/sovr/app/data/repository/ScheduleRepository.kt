package com.sovr.app.data.repository

import com.sovr.app.data.db.AlarmDao
import com.sovr.app.data.db.AlarmEntity
import com.sovr.app.data.db.SleepScheduleDao
import com.sovr.app.data.db.SleepScheduleEntity
import com.sovr.app.data.prefs.UserPreferences
import kotlinx.coroutines.flow.Flow

/** Alarms + sleep schedule. */
class ScheduleRepository(
    private val alarmDao: AlarmDao,
    private val sleepDao: SleepScheduleDao,
    private val prefs: UserPreferences
) {
    val alarms: Flow<List<AlarmEntity>> = alarmDao.observeAll()
    val sleep: Flow<SleepScheduleEntity?> = sleepDao.observe()
    val wakeAlarmEnabled: Flow<Boolean> = prefs.wakeAlarmEnabled
    val sleepEnabled: Flow<Boolean> = prefs.sleepEnabled

    suspend fun saveAlarm(alarm: AlarmEntity): Long = alarmDao.upsert(alarm)
    suspend fun deleteAlarm(alarm: AlarmEntity) = alarmDao.delete(alarm)
    suspend fun alarm(id: Long): AlarmEntity? = alarmDao.getById(id)

    suspend fun setWakeAlarmEnabled(value: Boolean) = prefs.setWakeAlarmEnabled(value)
    suspend fun saveSleep(schedule: SleepScheduleEntity) = sleepDao.upsert(schedule)
    suspend fun setSleepEnabled(value: Boolean) = prefs.setSleepEnabled(value)
}
