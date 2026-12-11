package com.sovr.app.ui

import com.sovr.app.data.db.WeekDays

fun formatTime(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

fun weekDaySummary(repeatDays: Int): String {
    if (repeatDays == 0) return "Every day"
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    return labels.filterIndexed { index, _ -> repeatDays and (1 shl index) != 0 }.joinToString(", ")
}
