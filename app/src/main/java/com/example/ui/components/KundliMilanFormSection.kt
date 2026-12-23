package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.WorldCity
import com.example.data.WorldCitiesData
import java.util.Locale

data class PartnerBirthInput(
    val name: String,
    val day: String,
    val month: String,
    val year: String,
    val hour: String,
    val minute: String,
    val city: WorldCity,
) {
    fun isValid(): Boolean {
        val d = day.toIntOrNull() ?: return false
        val m = month.toIntOrNull() ?: return false
        val y = year.toIntOrNull() ?: return false
        val h = hour.toIntOrNull() ?: return false
        val min = minute.toIntOrNull() ?: return false
        return d in 1..31 && m in 1..12 && y in 1900..2100 && h in 0..23 && min in 0..59
    }

    fun formattedDate(): String = "${day.padStart(2, '0')}/${month.padStart(2, '0')}/$year"
    fun formattedTime(): String = "${hour.padStart(2, '0')}:${minute.padStart(2, '0')}"
}

@Composable
fun PartnerBirthDetailsForm(
    roleLabel: String,
    tagPrefix: String,
    accentColor: Color,
    input: PartnerBirthInput,
    onChange: (PartnerBirthInput) -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val openDatePicker = {
        val curY = input.year.toIntOrNull()?.coerceIn(1900, 2100) ?: 1995
        val curM = ((input.month.toIntOrNull() ?: 1) - 1).coerceIn(0, 11)
        val curD = (input.day.toIntOrNull() ?: 15).coerceIn(1, 28)
        DatePickerDialog(
            context,
            { _, y, m, d ->
                onChange(
                    input.copy(
                        day = String.format(Locale.US, "%02d", d),
                        month = String.format(Locale.US, "%02d", m + 1),
                        year = y.toString(),
                    ),
                )
            },
            curY,
            curM,
            curD,
        ).show()
    }

    val openTimePicker = {
        val curH = input.hour.toIntOrNull()?.coerceIn(0, 23) ?: 6
        val curMin = input.minute.toIntOrNull()?.coerceIn(0, 59) ?: 30
        TimePickerDialog(
            context,
            { _, h, min ->
                onChange(
                    input.copy(
                        hour = String.format(Locale.US, "%02d", h),
                        minute = String.format(Locale.US, "%02d", min),
                    ),
                )
            },
            curH,
            curMin,
            true,
        ).show()
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                )
                Row {
                    IconButton(
                        onClick = openDatePicker,
                        modifier = Modifier.testTag("${tagPrefix}_date_picker"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "जन्म तिथि चुनें",
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = openTimePicker,
                        modifier = Modifier.testTag("${tagPrefix}_time_picker"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "जन्म समय चुनें",
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = input.name,
                onValueChange = { onChange(input.copy(name = it)) },
                label = { Text("नाम") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_name_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = input.day,
                    onValueChange = { if (it.length <= 2) onChange(input.copy(day = it.filter(Char::isDigit))) },
                    label = { Text("दिन") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f).testTag("${tagPrefix}_day_input"),
                )
                OutlinedTextField(
                    value = input.month,
                    onValueChange = { if (it.length <= 2) onChange(input.copy(month = it.filter(Char::isDigit))) },
                    label = { Text("माह") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f).testTag("${tagPrefix}_month_input"),
                )
                OutlinedTextField(
                    value = input.year,
                    onValueChange = { if (it.length <= 4) onChange(input.copy(year = it.filter(Char::isDigit))) },
                    label = { Text("वर्ष") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1.2f).testTag("${tagPrefix}_year_input"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = input.hour,
                    onValueChange = { if (it.length <= 2) onChange(input.copy(hour = it.filter(Char::isDigit))) },
                    label = { Text("घंटा (0–23)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("${tagPrefix}_hour_input"),
                )
                OutlinedTextField(
                    value = input.minute,
                    onValueChange = { if (it.length <= 2) onChange(input.copy(minute = it.filter(Char::isDigit))) },
                    label = { Text("मिनट (0–59)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("${tagPrefix}_minute_input"),
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("${tagPrefix}_city_picker")
                    .clickable(onClick = onOpenCityPicker),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${input.city.nameHindi} (${input.city.nameEnglish})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${input.city.countryHindi} • ${WorldCitiesData.formatUtcOffset(input.city.utcOffsetHours)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "शहर खोजें",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
