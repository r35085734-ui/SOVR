package com.sovr.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.sovr.app.data.db.HabitCategory

fun habitIcon(name: String): ImageVector = when (name) {
    "favorite" -> Icons.Filled.Favorite
    "directions_run" -> Icons.Filled.DirectionsRun
    "bedtime" -> Icons.Filled.Bedtime
    "self_improvement" -> Icons.Filled.SelfImprovement
    "water_drop" -> Icons.Filled.WaterDrop
    "check_circle" -> Icons.Filled.CheckCircle
    "menu_book" -> Icons.Filled.MenuBook
    "label" -> Icons.Filled.Label
    else -> Icons.Filled.Star
}

val availableIcons = listOf(
    "star", "favorite", "directions_run", "bedtime",
    "self_improvement", "water_drop", "check_circle", "menu_book"
)

fun categoryIcon(category: HabitCategory): ImageVector = when (category) {
    HabitCategory.HEALTH -> Icons.Filled.Favorite
    HabitCategory.FITNESS -> Icons.Filled.DirectionsRun
    HabitCategory.SLEEP -> Icons.Filled.Bedtime
    HabitCategory.PERSONAL -> Icons.Filled.Star
    HabitCategory.CUSTOM -> Icons.Filled.Label
}
