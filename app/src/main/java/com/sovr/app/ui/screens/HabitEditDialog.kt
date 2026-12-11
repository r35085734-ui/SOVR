package com.sovr.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sovr.app.data.db.HabitCategory
import com.sovr.app.data.db.HabitEntity
import com.sovr.app.data.db.WeekDays
import com.sovr.app.ui.components.RepeatDaysSelector
import com.sovr.app.ui.components.TimeInputField
import com.sovr.app.ui.components.availableIcons
import com.sovr.app.ui.components.habitIcon
import java.time.LocalDate

@Composable
fun HabitEditDialog(
    initial: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var category by remember(initial) { mutableStateOf(initial?.category ?: HabitCategory.PERSONAL) }
    var iconName by remember(initial) { mutableStateOf(initial?.iconName ?: "star") }
    var reminderMinutes by remember(initial) { mutableStateOf(initial?.reminderMinutes?.takeIf { it >= 0 }) }
    var repeatDays by remember(initial) { mutableStateOf(initial?.repeatDays ?: WeekDays.ALL) }
    var enabled by remember(initial) { mutableStateOf(initial?.enabled ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New habit" else "Edit habit") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                CategoryDropdown(category) { category = it }

                Text("Icon", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    availableIcons.forEach { icon ->
                        Icon(
                            imageVector = habitIcon(icon),
                            contentDescription = icon,
                            tint = if (iconName == icon) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable { iconName = icon }
                                .size(36.dp)
                                .background(
                                    color = if (iconName == icon) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.small
                                )
                                .padding(6.dp)
                        )
                    }
                }

                TimeInputField("Reminder time (optional)", reminderMinutes, onChange = { reminderMinutes = it })
                Text("Repeat days", style = MaterialTheme.typography.labelLarge)
                RepeatDaysSelector(repeatDays) { repeatDays = it }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enabled", modifier = Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            HabitEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                description = description.trim(),
                                category = category,
                                iconName = iconName,
                                reminderMinutes = reminderMinutes ?: -1,
                                repeatDays = repeatDays,
                                enabled = enabled,
                                createdAt = initial?.createdAt ?: LocalDate.now()
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(selected: HabitCategory, onSelect: (HabitCategory) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.name,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            HabitCategory.entries.forEach { c ->
                DropdownMenuItem(text = { Text(c.name) }, onClick = { onSelect(c); expanded = false })
            }
        }
    }
}
