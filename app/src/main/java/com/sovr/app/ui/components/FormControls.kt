package com.sovr.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sovr.app.data.db.WeekDays

/** Text field for HH:mm input; emits minutes-from-midnight (null = invalid/empty). */
@Composable
fun TimeInputField(
    label: String,
    timeMinutes: Int?,
    onChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(timeMinutes) { mutableStateOf(timeMinutes?.let { "%02d:%02d".format(it / 60, it % 60) } ?: "") }
    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            text = raw.filter { it.isDigit() }.take(4)
            onChange(parseTime(text))
        },
        label = { Text(label) },
        placeholder = { Text("HH:mm") },
        singleLine = true,
        modifier = modifier
    )
}

private fun parseTime(s: String): Int? {
    if (s.length != 4) return null
    val h = s.substring(0, 2).toIntOrNull() ?: return null
    val m = s.substring(2).toIntOrNull() ?: return null
    if (h > 23 || m > 59) return null
    return h * 60 + m
}

private val DAY_LABELS = listOf(
    "Mon" to WeekDays.MONDAY,
    "Tue" to WeekDays.TUESDAY,
    "Wed" to WeekDays.WEDNESDAY,
    "Thu" to WeekDays.THURSDAY,
    "Fri" to WeekDays.FRIDAY,
    "Sat" to WeekDays.SATURDAY,
    "Sun" to WeekDays.SUNDAY
)

/** Chip row for toggling repeat days (bitmask). */
@Composable
fun RepeatDaysSelector(value: Int, onChange: (Int) -> Unit) {
    Row {
        DAY_LABELS.forEach { (label, bit) ->
            FilterChip(
                selected = value and bit != 0,
                onClick = { onChange(value xor bit) },
                label = { Text(label) }
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
    }
}
