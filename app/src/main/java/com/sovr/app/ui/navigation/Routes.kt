package com.sovr.app.ui.navigation

object Routes {
    const val HOME = "home"
    const val DISCIPLINE = "discipline"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"

    const val HABITS = "discipline/habits"
    const val WATER = "discipline/water"
    const val EXERCISE = "discipline/exercise"
    const val ALARM = "discipline/alarm"
    const val SLEEP = "discipline/sleep"

    /** Routes that show the bottom navigation bar. */
    val topLevel = setOf(HOME, DISCIPLINE, STATISTICS, SETTINGS)
}
