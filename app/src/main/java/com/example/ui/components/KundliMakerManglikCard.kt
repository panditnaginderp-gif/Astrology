package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CustomKundliChart
import com.example.data.KundliMakerEngine
import com.example.data.KundliPdfExporter
import com.example.data.ManglikAnalysis
import com.example.data.ManglikSeverity
import com.example.data.SavedKundliEntity
import com.example.data.WorldCitiesData
import com.example.data.WorldCity
import com.example.ui.theme.LocalJyotishColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class KundliInputMode(val labelHindi: String) {
    BIRTH_DETAILS("जन्म विवरण से बनाएँ"),
    MANUAL_PLANETS("सीधे ग्रह बैठाएँ"),
}

@Composable
fun KundliMakerManglikCard(
    modifier: Modifier = Modifier,
    onChartUpdated: ((CustomKundliChart) -> Unit)? = null,
    savedKundlis: List<SavedKundliEntity> = emptyList(),
    onSaveKundli: ((
        personName: String,
        day: Int,
        month: Int,
        year: Int,
        hour: Int,
        minute: Int,
        city: WorldCity,
        chart: CustomKundliChart,
        manglik: ManglikAnalysis,
    ) -> Unit)? = null,
    onDeleteSavedKundli: ((Long) -> Unit)? = null,
) {
    val context = LocalContext.current
    val jc = LocalJyotishColors.current
    val scope = rememberCoroutineScope()

    var inputMode by remember { mutableStateOf(KundliInputMode.BIRTH_DETAILS) }
    var chartStyle by remember { mutableStateOf(KundaliChartStyle.NORTH_INDIAN) }
    var chart by remember { mutableStateOf(KundliMakerEngine.presetAriesManglik) }
    var selectedHouse by remember { mutableIntStateOf(7) }

    LaunchedEffect(chart) {
        onChartUpdated?.invoke(chart)
    }

    // Birth details form state
    var personName by remember { mutableStateOf("") }
    var dayText by remember { mutableStateOf("15") }
    var monthText by remember { mutableStateOf("08") }
    var yearText by remember { mutableStateOf("1995") }
    var hourText by remember { mutableStateOf("06") }
    var minuteText by remember { mutableStateOf("30") }
    var selectedCity by remember { mutableStateOf(WorldCitiesData.allCities.first()) }
    var showCitySearchSheet by remember { mutableStateOf(false) }
    var showSavedKundlisSheet by remember { mutableStateOf(false) }
    var formFeedback by remember { mutableStateOf<String?>(null) }

    var isExportingPdf by remember { mutableStateOf(false) }
    var pdfFeedback by remember { mutableStateOf<String?>(null) }
    var activePlanetSheet by remember { mutableStateOf<PlanetSheetContext?>(null) }

    val housePlanets = remember(chart) { chart.housePlanetsMap() }
    val manglik = remember(chart) { KundliMakerEngine.analyzeManglik(chart) }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri != null) {
            isExportingPdf = true
            pdfFeedback = null
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            KundliPdfExporter.exportToStream(
                                context = context,
                                chart = chart,
                                analysis = manglik,
                                outputStream = os,
                                birthYear = yearText.toIntOrNull(),
                                birthMonth = monthText.toIntOrNull(),
                                birthDay = dayText.toIntOrNull(),
                                city = selectedCity,
                            )
                        } ?: error("फ़ाइल सहेजने हेतु स्ट्रीम उपलब्ध नहीं हुई।")
                    }
                }
                isExportingPdf = false
                pdfFeedback = result.fold(
                    onSuccess = { "२०-पृष्ठीय संपूर्ण कुंडली PDF (फलादेश, दशा व गोचर सहित) सफलतापूर्वक सहेजा गया!" },
                    onFailure = { "PDF सहेजने में त्रुटि: ${it.localizedMessage ?: "पुनः प्रयास करें।"}" },
                )
            }
        }
    }

    val (severityAccent, severityContainer) = when (manglik.severity) {
        ManglikSeverity.NONE -> jc.shubhAccent to jc.shubhContainer
        ManglikSeverity.CANCELLED -> jc.shubhAccent to jc.shubhContainer
        ManglikSeverity.PARTIAL -> jc.mishritAccent to jc.mishritContainer
        ManglikSeverity.FULL -> jc.ashubhAccent to jc.ashubhContainer
        ManglikSeverity.DOUBLE_TRIPLE -> jc.ashubhAccent to jc.ashubhContainer
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "स्वयं जन्म कुंडली निर्माण • मंगल विचार",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = "कुंडली निर्माता एवं मांगलिक दोष विश्लेषक",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "लग्न, चंद्र व शुक्र कुंडली से मांगलिक दोष, परिहार (भंग) एवं उपाय जाँचें",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Quick Example Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = chart.personName == KundliMakerEngine.presetAriesManglik.personName,
                    onClick = {
                        chart = KundliMakerEngine.presetAriesManglik
                        selectedHouse = 7
                        formFeedback = null
                    },
                    label = { Text("मांगलिक उदाहरण") },
                    modifier = Modifier.testTag("maker_preset_manglik"),
                )
                FilterChip(
                    selected = chart.personName == KundliMakerEngine.presetCancerCancelled.personName,
                    onClick = {
                        chart = KundliMakerEngine.presetCancerCancelled
                        selectedHouse = 7
                        formFeedback = null
                    },
                    label = { Text("दोष भंग उदाहरण") },
                    modifier = Modifier.testTag("maker_preset_cancelled"),
                )
                FilterChip(
                    selected = chart.personName == KundliMakerEngine.presetNonManglik.personName,
                    onClick = {
                        chart = KundliMakerEngine.presetNonManglik
                        selectedHouse = 11
                        formFeedback = null
                    },
                    label = { Text("अमांगलिक उदाहरण") },
                    modifier = Modifier.testTag("maker_preset_non_manglik"),
                )
            }

            // Input Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KundliInputMode.entries.forEach { mode ->
                    FilterChip(
                        selected = inputMode == mode,
                        onClick = { inputMode = mode },
                        label = { Text(mode.labelHindi) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("maker_mode_${mode.name.lowercase()}"),
                    )
                }
            }

            // Input Panel
            Crossfade(
                targetState = inputMode,
                animationSpec = tween(durationMillis = 280),
                label = "kundli_input_mode",
            ) { mode ->
                when (mode) {
                    KundliInputMode.BIRTH_DETAILS -> {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = personName,
                                    onValueChange = { personName = it },
                                    label = { Text("नाम (वैकल्पिक)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("maker_name_input"),
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = dayText,
                                        onValueChange = { if (it.length <= 2) dayText = it.filter(Char::isDigit) },
                                        label = { Text("दिन") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("maker_day_input"),
                                    )
                                    OutlinedTextField(
                                        value = monthText,
                                        onValueChange = { if (it.length <= 2) monthText = it.filter(Char::isDigit) },
                                        label = { Text("माह") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("maker_month_input"),
                                    )
                                    OutlinedTextField(
                                        value = yearText,
                                        onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit) },
                                        label = { Text("वर्ष") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1.3f).testTag("maker_year_input"),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = hourText,
                                        onValueChange = { if (it.length <= 2) hourText = it.filter(Char::isDigit) },
                                        label = { Text("घंटा (0-23)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("maker_hour_input"),
                                    )
                                    OutlinedTextField(
                                        value = minuteText,
                                        onValueChange = { if (it.length <= 2) minuteText = it.filter(Char::isDigit) },
                                        label = { Text("मिनट (0-59)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("maker_minute_input"),
                                    )
                                }

                                val parsedH = hourText.toIntOrNull()
                                val parsedM = minuteText.toIntOrNull()
                                val timePreview = if (parsedH != null && parsedH in 0..23 && parsedM != null && parsedM in 0..59) {
                                    val period = when (parsedH) {
                                        in 0..3 -> "मध्यरात्रि"
                                        in 4..11 -> "सुबह"
                                        in 12..15 -> "दोपहर"
                                        in 16..19 -> "शाम"
                                        else -> "रात्रि"
                                    }
                                    val h12 = when {
                                        parsedH == 0 -> 12
                                        parsedH > 12 -> parsedH - 12
                                        else -> parsedH
                                    }
                                    val amPm = if (parsedH < 12) "AM" else "PM"
                                    "समय: $period ${String.format("%02d:%02d", h12, parsedM)} $amPm (24-घंटे प्रारूप) • विदेश में Daylight Saving (DST) होने पर कस्टम UTC चुनें"
                                } else {
                                    "24-घंटे प्रारूप में समय लिखें (जैसे शाम 6:30 = 18:30) • विदेश में DST होने पर कस्टम UTC चुनें"
                                }
                                Text(
                                    text = timePreview,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )

                                Text(
                                    text = "जन्म स्थान (${toDevanagariDigits(WorldCitiesData.allCities.size)}+ शहर / कस्टम स्थान)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .testTag("open_city_search_button")
                                        .clickable { showCitySearchSheet = true },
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
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${selectedCity.nameHindi} (${selectedCity.nameEnglish})",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = buildString {
                                                    if (selectedCity.stateOrArea.isNotBlank()) append("${selectedCity.stateOrArea}, ")
                                                    append("${selectedCity.countryHindi} • ${WorldCitiesData.formatUtcOffset(selectedCity.utcOffsetHours)}")
                                                    append(" (${String.format("%.2f°, %.2f°", selectedCity.latitude, selectedCity.longitude)})")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "शहर खोजें",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        val d = dayText.toIntOrNull()
                                        val m = monthText.toIntOrNull()
                                        val y = yearText.toIntOrNull()
                                        val h = hourText.toIntOrNull()
                                        val min = minuteText.toIntOrNull()
                                        if (d == null || d !in 1..31 || m == null || m !in 1..12 || y == null || y !in 1900..2100 || h == null || h !in 0..23 || min == null || min !in 0..59) {
                                            formFeedback = "कृपया सही जन्म तिथि (1–31 / 1–12 / 1900–2100) और समय (0–23 / 0–59) दर्ज करें।"
                                        } else {
                                            val computed = KundliMakerEngine.computeApproxChart(
                                                personName = personName,
                                                day = d,
                                                month = m,
                                                year = y,
                                                hour = h,
                                                minute = min,
                                                city = selectedCity,
                                            )
                                            chart = computed
                                            selectedHouse = computed.placements
                                                .find { it.id == "mars" }
                                                ?.let { ((it.rashiIndex - computed.lagnaRashiIndex + 12) % 12) + 1 } ?: 1
                                            formFeedback = "कुंडली, इष्टकाल, भयात, भभोग एवं ग्रह स्पष्ट तैयार! सटीक अंशों के लिए 'सीधे ग्रह बैठाएँ' से कोई भी ग्रह बदल सकते हैं।"
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("generate_kundli_button"),
                                ) {
                                    Text("कुंडली, इष्टकाल व मांगलिक रिपोर्ट बनाएँ")
                                }

                                AnimatedVisibility(visible = !formFeedback.isNullOrBlank()) {
                                    Text(
                                        text = formFeedback.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                if (onSaveKundli != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val d = dayText.toIntOrNull()
                                                val m = monthText.toIntOrNull()
                                                val y = yearText.toIntOrNull()
                                                val h = hourText.toIntOrNull()
                                                val min = minuteText.toIntOrNull()
                                                if (d == null || d !in 1..31 || m == null || m !in 1..12 || y == null || y !in 1900..2100 || h == null || h !in 0..23 || min == null || min !in 0..59) {
                                                    formFeedback = "सहेजने से पहले कृपया सही जन्म तिथि व समय दर्ज करें।"
                                                } else {
                                                    val computed = KundliMakerEngine.computeApproxChart(
                                                        personName = personName,
                                                        day = d,
                                                        month = m,
                                                        year = y,
                                                        hour = h,
                                                        minute = min,
                                                        city = selectedCity,
                                                    )
                                                    val analysis = KundliMakerEngine.analyzeManglik(computed)
                                                    chart = computed
                                                    onSaveKundli(personName, d, m, y, h, min, selectedCity, computed, analysis)
                                                    formFeedback = "कुंडली '${personName.ifBlank { "निजी कुंडली" }}' सुरक्षित रूप से सहेजी गई! कभी भी 'सहेजे गए चार्ट' से लोड करें।"
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("save_kundli_button"),
                                        ) {
                                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("कुंडली सहेजें", maxLines = 1)
                                        }

                                        OutlinedButton(
                                            onClick = { showSavedKundlisSheet = true },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("open_saved_kundlis_button"),
                                        ) {
                                            Icon(Icons.Default.Bookmarks, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("सहेजे चार्ट (${toDevanagariDigits(savedKundlis.size)})", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    KundliInputMode.MANUAL_PLANETS -> {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "लग्न राशि: ${KundliMakerEngine.rashiNames[chart.lagnaRashiIndex]}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    OutlinedButton(
                                        onClick = { chart = KundliMakerEngine.defaultCleanChart() },
                                        modifier = Modifier.testTag("maker_reset_button"),
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("रीसेट")
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    KundliMakerEngine.rashiNames.forEachIndexed { idx, name ->
                                        FilterChip(
                                            selected = chart.lagnaRashiIndex == idx,
                                            onClick = {
                                                chart = chart.copy(
                                                    personName = personName.ifBlank { "निजी कुंडली" },
                                                    lagnaRashiIndex = idx,
                                                    isApproxFromDob = false,
                                                    panchanga = null,
                                                )
                                            },
                                            label = { Text(name) },
                                            modifier = Modifier.testTag("maker_lagna_$idx"),
                                        )
                                    }
                                }

                                Text(
                                    text = "नवग्रह राशि चयन (स्पर्श करते ही चार्ट व मांगलिक विश्लेषण अपडेट होगा)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                chart.placements.forEach { planet ->
                                    val house = ((planet.rashiIndex - chart.lagnaRashiIndex + 12) % 12) + 1
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = planet.nameHindi,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (planet.id == "mars") FontWeight.Bold else FontWeight.Medium,
                                                ),
                                                color = if (planet.id == "mars") jc.ashubhAccent else MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = "${KundliMakerEngine.rashiNames[planet.rashiIndex]} • ${toDevanagariDigits(house)}वाँ भाव",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.tertiary,
                                            )
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            KundliMakerEngine.rashiNames.forEachIndexed { rIdx, rName ->
                                                FilterChip(
                                                    selected = planet.rashiIndex == rIdx,
                                                    onClick = {
                                                        val updated = chart.placements.map { p ->
                                                            if (p.id == planet.id) p.copy(rashiIndex = rIdx) else p
                                                        }
                                                        chart = chart.copy(
                                                            personName = personName.ifBlank { "निजी कुंडली" },
                                                            placements = updated,
                                                            isApproxFromDob = false,
                                                            panchanga = null,
                                                        )
                                                        if (planet.id == "mars") {
                                                            selectedHouse = ((rIdx - chart.lagnaRashiIndex + 12) % 12) + 1
                                                        }
                                                    },
                                                    label = { Text(rName) },
                                                    modifier = Modifier.testTag("maker_${planet.id}_rashi_$rIdx"),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live North-Indian Diamond Chart Output
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = chart.personName.ifBlank { "लग्न कुंडली (${KundliMakerEngine.rashiNames[chart.lagnaRashiIndex]})" },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    CategoryBadge(
                        label = manglik.severity.labelHindi,
                        textColor = severityAccent,
                        containerColor = severityContainer,
                    )
                }

                if (chart.isApproxFromDob) {
                    Text(
                        text = "JPL/Meeus लाहिरि अयनांश आधारित गणना (~१–३ कला सटीकता) — सीमा-अंश व DST के लिए जन्मपत्री से मिलान करें।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }

                AdaptiveKundaliChart(
                    style = chartStyle,
                    onStyleChange = { chartStyle = it },
                    lagnaRashiNumber = chart.lagnaRashiIndex + 1,
                    housePlanets = housePlanets,
                    primaryHighlights = setOf(manglik.marsHouseFromLagna),
                    secondaryHighlights = setOf(1, 4, 7, 8, 12),
                    selectedHouse = selectedHouse,
                    axisColor = severityAccent,
                    centerTitle = "जन्म चक्र",
                    onHouseClick = { selectedHouse = it },
                    contentDesc = "निर्मित जन्म कुंडली — मंगल ${manglik.marsHouseFromLagna}वें भाव में",
                )

                val selectedList = housePlanets[selectedHouse].orEmpty()
                Text(
                    text = if (selectedList.isNotEmpty()) {
                        "${toDevanagariDigits(selectedHouse)}वाँ भाव (${KundliMakerEngine.rashiNames[(chart.lagnaRashiIndex + selectedHouse - 1) % 12]}): ${selectedList.joinToString(", ")}"
                    } else {
                        "${toDevanagariDigits(selectedHouse)}वाँ भाव (${KundliMakerEngine.rashiNames[(chart.lagnaRashiIndex + selectedHouse - 1) % 12]}): कोई ग्रह स्थित नहीं"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Ishtakaal, Bhayat, Bhabhog, Dasha Balance & Clickable Graha Spashta Table
            PanchangaGrahaSpashtaSection(
                chart = chart,
                onPlanetClick = { activePlanetSheet = it },
            )

            // Interactive Vimshottari Mahadasha & Antardasha Analysis
            VimshottariDashaSection(
                chart = chart,
                birthYear = yearText.toIntOrNull(),
                birthMonth = monthText.toIntOrNull(),
                birthDay = dayText.toIntOrNull(),
                onInspectPlanet = { pId ->
                    val pl = chart.placements.find { it.id == pId }
                    if (pl != null) {
                        val (nak, pada) = pl.nakshatraAndPada()
                        activePlanetSheet = PlanetSheetContext(
                            grahaId = pl.id,
                            rashiName = KundliMakerEngine.rashiNames[pl.rashiIndex],
                            houseNumber = ((pl.rashiIndex - chart.lagnaRashiIndex + 12) % 12) + 1,
                            dms = pl.formatDMS(),
                            nakshatraLabel = "$nak (पाद ${toDevanagariDigits(pada)})",
                            isRetrograde = pl.isRetrograde && pl.id !in listOf("rahu", "ketu"),
                        )
                    } else {
                        activePlanetSheet = PlanetSheetContext(grahaId = pId)
                    }
                },
            )

            // Real-Time Gochar (Transit) Planetary Calculator
            GocharTransitCard(
                natalChart = chart,
                city = selectedCity,
                onPlanetClick = { activePlanetSheet = it },
            )

            // Manglik Dosha Analysis Summary Card
            Surface(
                color = severityContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, severityAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manglik_result_banner"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (manglik.severity == ManglikSeverity.NONE || manglik.severity == ManglikSeverity.CANCELLED) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.WarningAmber
                            },
                            contentDescription = null,
                            tint = severityAccent,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "मांगलिक विश्लेषण: ${manglik.severity.labelHindi}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = severityAccent,
                        )
                    }

                    Text(
                        text = manglik.summaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    // 3-Chart Check (Lagna, Moon, Venus)
                    manglik.anchorChecks.forEach { check ->
                        Surface(
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${check.anchorName} (${check.anchorRashi})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = check.statusNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                CategoryBadge(
                                    label = if (check.isDoshaHouse) "भाव ${toDevanagariDigits(check.marsHouseFromAnchor)}" else "मुक्त",
                                    textColor = if (check.isDoshaHouse) {
                                        if (check.isExtendedSecondOnly) jc.mishritAccent else jc.ashubhAccent
                                    } else {
                                        jc.shubhAccent
                                    },
                                    containerColor = if (check.isDoshaHouse) {
                                        if (check.isExtendedSecondOnly) jc.mishritContainer else jc.ashubhContainer
                                    } else {
                                        jc.shubhContainer
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Cancellations (Parihara / Bhanga)
            if (manglik.cancellations.isNotEmpty()) {
                Surface(
                    color = jc.shubhContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, jc.shubhAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "मांगलिक दोष परिहार (भंग) संकेत",
                            style = MaterialTheme.typography.labelLarge,
                            color = jc.shubhAccent,
                        )
                        manglik.cancellations.forEach { note ->
                            Text(
                                text = "• $note",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Impact & Traditional Remedies
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "भाव प्रभाव एवं पारंपरिक उपाय",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    manglik.impactPoints.forEach { pt ->
                        Text(text = pt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    manglik.remedies.forEach { rem ->
                        Text(
                            text = "• $rem",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Balanced Disclaimer
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = manglik.disclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // Export PDF (Save / Share) & Share Text
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        enabled = !isExportingPdf,
                        onClick = {
                            val filename = KundliPdfExporter.suggestedFileName(chart)
                            createPdfLauncher.launch(filename)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_kundli_pdf_save_button"),
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("२०-पृष्ठ PDF")
                    }

                    OutlinedButton(
                        enabled = !isExportingPdf,
                        onClick = {
                            isExportingPdf = true
                            pdfFeedback = null
                            scope.launch {
                                val result = runCatching {
                                    withContext(Dispatchers.IO) {
                                        KundliPdfExporter.exportToCacheUri(
                                            context = context,
                                            chart = chart,
                                            analysis = manglik,
                                            birthYear = yearText.toIntOrNull(),
                                            birthMonth = monthText.toIntOrNull(),
                                            birthDay = dayText.toIntOrNull(),
                                            city = selectedCity,
                                        )
                                    }
                                }
                                isExportingPdf = false
                                result.fold(
                                    onSuccess = { pdfUri ->
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/pdf"
                                            putExtra(Intent.EXTRA_STREAM, pdfUri)
                                            putExtra(Intent.EXTRA_SUBJECT, "२०-पृष्ठीय जन्म कुंडली महाप्रतिवेदन — ${chart.personName}")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "२०-पृष्ठ कुंडली PDF साझा करें"))
                                    },
                                    onFailure = {
                                        pdfFeedback = "PDF साझा करने में त्रुटि: ${it.localizedMessage ?: "पुनः प्रयास करें।"}"
                                    },
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_kundli_pdf_share_button"),
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF साझा करें")
                    }
                }

                AnimatedVisibility(visible = !pdfFeedback.isNullOrBlank()) {
                    Text(
                        text = pdfFeedback.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                OutlinedButton(
                    onClick = {
                        val shareText = KundliMakerEngine.formatShareableSummary(chart, manglik)
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "कुंडली रिपोर्ट साझा करें"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("share_kundli_report_button"),
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("सारांश टेक्स्ट साझा करें")
                }
            }
        }
    }

    if (showCitySearchSheet) {
        CitySearchSheet(
            selectedCity = selectedCity,
            onSelectCity = { selectedCity = it },
            onDismiss = { showCitySearchSheet = false },
        )
    }

    if (showSavedKundlisSheet) {
        SavedKundlisSheet(
            savedKundlis = savedKundlis,
            onLoad = { entity ->
                personName = entity.personName
                dayText = entity.day.toString().padStart(2, '0')
                monthText = entity.month.toString().padStart(2, '0')
                yearText = entity.year.toString()
                hourText = entity.hour.toString().padStart(2, '0')
                minuteText = entity.minute.toString().padStart(2, '0')
                selectedCity = WorldCitiesData.allCities.find {
                    it.nameEnglish.equals(entity.cityNameEnglish, ignoreCase = true) &&
                        it.countryHindi == entity.countryHindi
                } ?: entity.toWorldCity()
                val loadedChart = entity.toComputedChart()
                chart = loadedChart
                selectedHouse = loadedChart.placements
                    .find { it.id == "mars" }
                    ?.let { ((it.rashiIndex - loadedChart.lagnaRashiIndex + 12) % 12) + 1 } ?: 1
                inputMode = KundliInputMode.BIRTH_DETAILS
                showSavedKundlisSheet = false
                formFeedback = "सहेजी गई कुंडली '${entity.personName}' (${entity.formattedDate()}) लोड हो गई!"
            },
            onDelete = { id -> onDeleteSavedKundli?.invoke(id) },
            onDismiss = { showSavedKundlisSheet = false },
        )
    }

    val sheetCtx = activePlanetSheet
    if (sheetCtx != null) {
        GrahaDetailBottomSheet(
            sheetContext = sheetCtx,
            onDismiss = { activePlanetSheet = null },
        )
    }
}
