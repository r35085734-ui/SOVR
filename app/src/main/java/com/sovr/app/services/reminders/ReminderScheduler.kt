package com.sovr.app.services.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.sovr.app.data.db.AlarmEntity
import com.sovr.app.data.db.HabitEntity
import com.sovr.app.data.db.SleepScheduleEntity
import com.sovr.app.data.db.repeatDaysMatch
import com.sovr.app.data.repository.ExerciseRepository
import com.sovr.app.data.repository.HabitRepository
import com.sovr.app.data.repository.ScheduleRepository
import com.sovr.app.data.repository.WaterRepository
import com.sovr.app.services.notification.ReminderActions
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Schedules one-shot exact alarms via AlarmManager. Only time-sensitive reminders are
 * scheduled here; anything that does not need exact timing is not relied upon here.
 */
class ReminderScheduler(
    private val context: Context,
    private val habits: HabitRepository,
    private val water: WaterRepository,
    private val exercise: ExerciseRepository,
    private val schedule: ScheduleRepository
) {
    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private val waterRequestCode = 1000
    private val exerciseRequestCode = 1001
    private val sleepRequestCode = 1002

    /** Re-asserts every enabled schedule. Called on boot, time changes and app start. */
    suspend fun rescheduleAll() {
        habits.habits.first().forEach { scheduleHabit(it) }

        if (water.enabled.first()) scheduleWater() else cancelFor(ReminderActions.ACTION_WATER, waterRequestCode)
        if (exercise.enabled.first()) scheduleExercise() else cancelFor(ReminderActions.ACTION_EXERCISE, exerciseRequestCode)
        schedule.sleep.first()?.let {
            if (it.enabled && schedule.sleepEnabled.first()) scheduleSleep(it)
            else cancelFor(ReminderActions.ACTION_SLEEP, sleepRequestCode)
        }
        schedule.alarms.first().forEach { alarm ->
            if (alarm.enabled && schedule.wakeAlarmEnabled.first()) scheduleWakeAlarm(alarm)
            else cancelFor(ReminderActions.ACTION_WAKE, (alarm.id + 10_000).toInt())
        }
    }

    // ---- Habits ----

    suspend fun scheduleHabit(habit: HabitEntity) {
        cancelFor(ReminderActions.ACTION_HABIT, habit.id.toInt())
        if (!habit.enabled || habit.reminderMinutes < 0) return
        val pi = pendingBroadcast(
            ReminderActions.ACTION_HABIT,
            mapOf(ReminderActions.EXTRA_HABIT_ID to habit.id),
            habit.id.toInt()
        )
        setExact(nextTrigger(habit.reminderMinutes, habit.repeatDays), pi)
    }

    // ---- Water ----

    suspend fun scheduleWater() {
        cancelFor(ReminderActions.ACTION_WATER, waterRequestCode)
        val (start, end, interval) = water.scheduleSettings()
        if (interval <= 0) return
        val now = LocalDateTime.now()
        val startAt = now.toLocalDate().atTime(start / 60, start % 60)
        val endAt = now.toLocalDate().atTime(end / 60, end % 60)
        var tick = startAt
        var guard = 0
        while (tick.isBefore(now) && guard++ < 240) tick = tick.plusMinutes(interval.toLong())
        if (tick.isAfter(endAt)) return // schedule window for today already passed
        val pi = pendingBroadcast(ReminderActions.ACTION_WATER, emptyMap(), waterRequestCode)
        setExact(tick, pi)
    }

    // ---- Exercise ----

    suspend fun scheduleExercise() {
        cancelFor(ReminderActions.ACTION_EXERCISE, exerciseRequestCode)
        val (minutes, days) = exercise.currentReminder()
        val pi = pendingBroadcast(ReminderActions.ACTION_EXERCISE, emptyMap(), exerciseRequestCode)
        setExact(nextTrigger(minutes, days), pi)
    }

    // ---- Wake-up alarm ----

    suspend fun scheduleWakeAlarm(alarm: AlarmEntity) {
        cancelFor(ReminderActions.ACTION_WAKE, (alarm.id + 10_000).toInt())
        if (!alarm.enabled) return
        val pi = pendingBroadcast(
            ReminderActions.ACTION_WAKE,
            mapOf(ReminderActions.EXTRA_ALARM_ID to alarm.id),
            (alarm.id + 10_000).toInt()
        )
        val at = nextTrigger(alarm.timeMinutes, alarm.repeatDays)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), pi),
                pi
            )
        } else {
            setExact(at, pi)
        }
    }

    // ---- Sleep ----

    suspend fun scheduleSleep(scheduleEntity: SleepScheduleEntity) {
        cancelFor(ReminderActions.ACTION_SLEEP, sleepRequestCode)
        if (!scheduleEntity.enabled) return
        val pi = pendingBroadcast(ReminderActions.ACTION_SLEEP, emptyMap(), sleepRequestCode)
        setExact(nextTrigger(scheduleEntity.bedtimeMinutes, scheduleEntity.repeatDays), pi)
    }

    // ---- Generic helpers ----

    private fun setExact(at: LocalDateTime, pi: PendingIntent) {
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            } else {
                alarmManager.setWindow(AlarmManager.RTC_WAKEUP, millis, 10 * 60 * 1000L, pi)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    private fun pendingBroadcast(action: String, extras: Map<String, Any>, requestCode: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            extras.forEach { (k, v) ->
                when (v) {
                    is Long -> putExtra(k, v)
                    is Int -> putExtra(k, v)
                    is String -> putExtra(k, v)
                    is Boolean -> putExtra(k, v)
                }
            }
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelFor(action: String, requestCode: Int) {
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, ReminderReceiver::class.java).apply { this.action = action },
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    private fun nextTrigger(minutesFromMidnight: Int, repeatDays: Int): LocalDateTime {
        var candidate = LocalDateTime.now().toLocalDate()
            .atTime(minutesFromMidnight / 60, minutesFromMidnight % 60)
        if (!candidate.isAfter(LocalDateTime.now())) candidate = candidate.plusDays(1)
        while (repeatDays != 0 && !repeatDaysMatch(repeatDays, candidate.toLocalDate())) {
            candidate = candidate.plusDays(1)
        }
        return candidate
    }
}
