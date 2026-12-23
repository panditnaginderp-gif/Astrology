package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CityRegion
import com.example.data.WorldCity
import com.example.data.WorldCitiesData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchSheet(
    selectedCity: WorldCity,
    onSelectCity: (WorldCity) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf(CityRegion.ALL) }
    var showCustomForm by remember { mutableStateOf(false) }

    // Custom city state
    var customName by remember { mutableStateOf("") }
    var customLat by remember { mutableStateOf("28.61") }
    var customLon by remember { mutableStateOf("77.21") }
    var customUtc by remember { mutableStateOf("5.5") }
    var customError by remember { mutableStateOf<String?>(null) }

    val filtered = remember(query, selectedRegion) {
        val q = query.trim()
        WorldCitiesData.allCities.filter { city ->
            val regionOk = selectedRegion == CityRegion.ALL || city.region == selectedRegion
            val qOk = q.isEmpty() ||
                city.nameHindi.contains(q, ignoreCase = true) ||
                city.nameEnglish.contains(q, ignoreCase = true) ||
                city.countryHindi.contains(q, ignoreCase = true) ||
                city.stateOrArea.contains(q, ignoreCase = true)
            regionOk && qOk
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "जन्म स्थान खोजें",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${toDevanagariDigits(WorldCitiesData.allCities.size)}+ भारतीय व वैश्विक नगर • कस्टम स्थान भी जोड़ें",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_city_sheet")) {
                    Icon(Icons.Default.Close, contentDescription = "बंद करें")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("शहर, राज्य या देश खोजें (जैसे Kanpur, Punjab, London)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "खोज साफ़ करें")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_sheet_search_input"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CityRegion.entries.forEach { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        label = { Text(region.labelHindi) },
                        modifier = Modifier.testTag("city_sheet_region_${region.name.lowercase()}"),
                    )
                }
            }

            // Custom City Toggle
            OutlinedButton(
                onClick = { showCustomForm = !showCustomForm },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("toggle_custom_city_button"),
            ) {
                Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (showCustomForm) "कस्टम स्थान फ़ॉर्म बंद करें" else "मेरा गाँव/शहर नहीं है — अक्षांश व देशांतर दर्ज करें")
            }

            AnimatedVisibility(visible = showCustomForm) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("शहर / गाँव का नाम") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("custom_city_name"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedTextField(
                                value = customLat,
                                onValueChange = { customLat = it },
                                label = { Text("अक्षांश (Lat)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("custom_city_lat"),
                            )
                            OutlinedTextField(
                                value = customLon,
                                onValueChange = { customLon = it },
                                label = { Text("देशांतर (Lon)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("custom_city_lon"),
                            )
                            OutlinedTextField(
                                value = customUtc,
                                onValueChange = { customUtc = it },
                                label = { Text("UTC (+/-)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(0.9f).testTag("custom_city_utc"),
                            )
                        }
                        if (!customError.isNullOrBlank()) {
                            Text(customError.orEmpty(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                        Button(
                            onClick = {
                                val lat = customLat.toDoubleOrNull()
                                val lon = customLon.toDoubleOrNull()
                                val utc = customUtc.toDoubleOrNull()
                                if (lat == null || lat !in -66.0..66.0 || lon == null || lon !in -180.0..180.0 || utc == null || utc !in -12.0..14.0) {
                                    customError = "सही अक्षांश (-66..66), देशांतर (-180..180) व UTC (-12..14) दर्ज करें।"
                                } else {
                                    val label = customName.trim().ifBlank { "कस्टम स्थान" }
                                    onSelectCity(
                                        WorldCity(
                                            nameHindi = label,
                                            nameEnglish = label,
                                            countryHindi = "कस्टम",
                                            region = CityRegion.ALL,
                                            latitude = lat,
                                            longitude = lon,
                                            utcOffsetHours = utc,
                                        ),
                                    )
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_custom_city_button"),
                        ) {
                            Text("यह स्थान लागू करें")
                        }
                    }
                }
            }

            Text(
                text = "परिणाम: ${toDevanagariDigits(filtered.size)} स्थान",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(
                    items = filtered,
                    key = { "${it.nameEnglish}_${it.countryHindi}" },
                ) { city ->
                    val isSelected = city == selectedCity
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("pick_city_${city.nameEnglish.lowercase().replace(" ", "_")}")
                            .clickable {
                                onSelectCity(city)
                                onDismiss()
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                val subtitle = buildString {
                                    if (city.stateOrArea.isNotBlank()) append("${city.stateOrArea}, ")
                                    append(city.countryHindi)
                                    append(" • ${WorldCitiesData.formatUtcOffset(city.utcOffsetHours)}")
                                }
                                Text(
                                    text = "${city.nameHindi} (${city.nameEnglish})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "चयनित",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
