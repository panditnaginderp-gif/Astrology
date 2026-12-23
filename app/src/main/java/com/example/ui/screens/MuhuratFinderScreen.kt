package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyPanchangSnapshot
import com.example.data.MuhuratCalculator
import com.example.data.MuhuratCandidate
import com.example.data.MuhuratGrade
import com.example.data.MuhuratType
import com.example.data.TimeSlotWindow
import com.example.data.WorldCitiesData
import com.example.data.WorldCity
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CitySearchSheet
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.toDevanagariDigits
import com.example.ui.theme.LocalJyotishColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

private fun iconForMuhuratType(type: MuhuratType): ImageVector = when (type) {
    MuhuratType.VIVAHA -> Icons.Default.Favorite
    MuhuratType.GRIHA_PRAVESH -> Icons.Default.Home
    MuhuratType.UPNAYAN -> Icons.Default.AutoAwesome
    MuhuratType.SHILANYAS -> Icons.Default.Construction
    MuhuratType.VAHAN_KHARID -> Icons.Default.DirectionsCar
    MuhuratType.NAMKARAN -> Icons.Default.ChildCare
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MuhuratFinderScreen(
    onBack: () -> Unit,
    onOpenConsult: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val jc = LocalJyotishColors.current

    var selectedType by remember { mutableStateOf(MuhuratType.VIVAHA) }
    var selectedCity by remember { mutableStateOf(WorldCitiesData.allCities.first()) }
    var scanDays by remember { mutableIntStateOf(45) }
    var onlyUttam by remember { mutableStateOf(false) }
    var showCitySheet by remember { mutableStateOf(false) }
    var showTodayChoghadiya by remember { mutableStateOf(false) }
    var expandedDateKey by remember { mutableStateOf<String?>(null) }

    var isComputing by remember { mutableStateOf(true) }
    var todayPanchang by remember { mutableStateOf<DailyPanchangSnapshot?>(null) }
    var candidates by remember { mutableStateOf<List<MuhuratCandidate>>(emptyList()) }

    LaunchedEffect(selectedType, selectedCity, scanDays) {
        isComputing = true
        val (today, list) = withContext(Dispatchers.Default) {
            val cal = Calendar.getInstance()
            val pToday = MuhuratCalculator.computeDailyPanchang(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
                city = selectedCity,
            )
            val found = MuhuratCalculator.findUpcomingMuhurats(
                type = selectedType,
                city = selectedCity,
                daysAhead = scanDays,
                startCal = cal,
                includeAvoid = false,
            )
            pToday to found
        }
        todayPanchang = today
        candidates = list
        isComputing = false
    }

    val displayedCandidates = remember(candidates, onlyUttam) {
        if (onlyUttam) candidates.filter { it.grade == MuhuratGrade.UTTAM } else candidates
    }

    val uttamCount = remember(candidates) { candidates.count { it.grade == MuhuratGrade.UTTAM } }
    val shubhCount = remember(candidates) { candidates.count { it.grade == MuhuratGrade.SHUBH } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("muhurat_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "वापस जाएँ",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "शुभ मुहूर्त खोजक",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "पंचांग आधारित • ${selectedCity.nameHindi}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWide = maxWidth >= 840.dp
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWide) 1140.dp else 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // City Selector Card
                item(key = "muhurat_city_selector") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("muhurat_city_button")
                            .clickable { showCitySheet = true },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "स्थान चुनें",
                                tint = jc.goldAccent,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedCity.nameHindi} (${selectedCity.nameEnglish})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${selectedCity.countryHindi} • ${WorldCitiesData.formatUtcOffset(selectedCity.utcOffsetHours)} (सूर्योदय/राहुकाल हेतु)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "शहर बदलें",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Today's Live Panchang Card
                todayPanchang?.let { tp ->
                    item(key = "today_panchang_card") {
                        TodayPanchangCard(
                            panchang = tp,
                            expanded = showTodayChoghadiya,
                            onToggleExpand = { showTodayChoghadiya = !showTodayChoghadiya },
                        )
                    }
                }

                // Occasion Type Selector (All 6 requested occasions)
                item(key = "muhurat_occasion_header") {
                    SectionHeaderRow(
                        title = "संस्कार / कार्य चुनें",
                        subtitle = "विवाह, गृह प्रवेश, उपनयन, शिलान्यास, वाहन खरीद एवं नामकरण",
                    )
                }

                item(key = "muhurat_type_chips") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        MuhuratType.entries.forEach { type ->
                            val isSel = type == selectedType
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedType = type },
                                leadingIcon = {
                                    Icon(
                                        imageVector = iconForMuhuratType(type),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = type.titleHindi,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    selectedLeadingIconColor = jc.goldAccent,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("muhurat_type_${type.id}"),
                            )
                        }
                    }
                }

                // Active Occasion Classical Note + Range & Quality Filters
                item(key = "muhurat_filter_controls") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "${selectedType.titleHindi} • ${selectedType.subtitleHindi}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = selectedType.classicalNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                listOf(30, 45, 60, 90).forEach { days ->
                                    FilterChip(
                                        selected = scanDays == days,
                                        onClick = { scanDays = days },
                                        label = { Text("अगले ${toDevanagariDigits(days)} दिन") },
                                        modifier = Modifier.testTag("muhurat_days_$days"),
                                    )
                                }
                                FilterChip(
                                    selected = onlyUttam,
                                    onClick = { onlyUttam = !onlyUttam },
                                    label = { Text("केवल अति उत्तम") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = jc.shubhContainer,
                                        selectedLabelColor = jc.shubhAccent,
                                    ),
                                    modifier = Modifier.testTag("muhurat_filter_uttam"),
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CategoryBadge(
                                    label = "अति उत्तम: ${toDevanagariDigits(uttamCount)}",
                                    textColor = jc.shubhAccent,
                                    containerColor = jc.shubhContainer,
                                )
                                CategoryBadge(
                                    label = "शुभ: ${toDevanagariDigits(shubhCount)}",
                                    textColor = jc.goldAccent,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                )
                                CategoryBadge(
                                    label = "कुल तिथियाँ: ${toDevanagariDigits(displayedCandidates.size)}",
                                    textColor = MaterialTheme.colorScheme.tertiary,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                )
                            }
                        }
                    }
                }

                // Loading / Empty / Result Cards
                if (isComputing) {
                    item(key = "muhurat_loading") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = jc.goldAccent,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "पंचांग गणना जारी है…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else if (displayedCandidates.isEmpty()) {
                    item(key = "muhurat_empty") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EventAvailable,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(34.dp),
                                )
                                Text(
                                    text = "इस अवधि में कोई '${if (onlyUttam) "अति उत्तम" else "शुभ"}' मुहूर्त नहीं मिला",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "कृपया अवधि को ६० या ९० दिन बढ़ाएँ या 'केवल अति उत्तम' फ़िल्टर हटाएँ।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else if (isWide) {
                    val rows = displayedCandidates.chunked(2)
                    items(items = rows, key = { row -> row.joinToString("_") { it.panchang.dateLabel } }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            pair.forEach { candidate ->
                                val key = "${candidate.panchang.year}-${candidate.panchang.month}-${candidate.panchang.day}"
                                MuhuratResultCard(
                                    candidate = candidate,
                                    city = selectedCity,
                                    isExpanded = expandedDateKey == key,
                                    onToggleExpand = {
                                        expandedDateKey = if (expandedDateKey == key) null else key
                                    },
                                    onShare = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, MuhuratCalculator.formatShareableMuhurat(candidate, selectedCity))
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "शुभ मुहूर्त साझा करें"))
                                    },
                                    onConsult = onOpenConsult,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                } else {
                    items(
                        items = displayedCandidates,
                        key = { "${it.panchang.year}-${it.panchang.month}-${it.panchang.day}" },
                    ) { candidate ->
                        val key = "${candidate.panchang.year}-${candidate.panchang.month}-${candidate.panchang.day}"
                        MuhuratResultCard(
                            candidate = candidate,
                            city = selectedCity,
                            isExpanded = expandedDateKey == key,
                            onToggleExpand = {
                                expandedDateKey = if (expandedDateKey == key) null else key
                            },
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, MuhuratCalculator.formatShareableMuhurat(candidate, selectedCity))
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "शुभ मुहूर्त साझा करें"))
                            },
                            onConsult = onOpenConsult,
                        )
                    }
                }

                // Balanced Disclaimer & Pandit Ji CTA
                item(key = "muhurat_disclaimer") {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "यह मुहूर्त गणना JPL/Meeus लाहिरि अयनांश पंचांग पर आधारित है। विवाह, गृह प्रवेश एवं उपनयन में व्यक्तिगत जन्म-राशि (चंद्र व तारा बल), गुरु–शुक्र अस्त काल तथा लग्न शुद्धि की अंतिम पुष्टि पं. नागिंदर शर्मा से अवश्य कराएँ।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Button(
                                onClick = onOpenConsult,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("muhurat_consult_button"),
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("पं. नागिंदर शर्मा से मुहूर्त की पुष्टि करें")
                            }
                        }
                    }
                }

                item(key = "muhurat_bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showCitySheet) {
        CitySearchSheet(
            selectedCity = selectedCity,
            onSelectCity = { selectedCity = it },
            onDismiss = { showCitySheet = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayPanchangCard(
    panchang: DailyPanchangSnapshot,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    val jc = LocalJyotishColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, jc.goldAccent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_panchang_card")
            .clickable(onClick = onToggleExpand),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = jc.goldAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "आज का पंचांग • ${panchang.dateLabel}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${panchang.weekdayHindi} • सूर्योदय ${panchang.sunriseTime} | सूर्यास्त ${panchang.sunsetTime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "पंचांग समेटें" else "चौघड़िया देखें",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CategoryBadge(
                    label = "${panchang.pakshaHindi} ${panchang.tithiName}",
                    textColor = jc.goldAccent,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                )
                CategoryBadge(
                    label = "नक्षत्र: ${panchang.nakshatraName}",
                    textColor = jc.shubhAccent,
                    containerColor = jc.shubhContainer.copy(alpha = 0.7f),
                )
                CategoryBadge(
                    label = "योग: ${panchang.yogaName}",
                    textColor = MaterialTheme.colorScheme.tertiary,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                )
                CategoryBadge(
                    label = "करण: ${panchang.karanaName}",
                    textColor = if (panchang.hasBhadra) jc.ashubhAccent else MaterialTheme.colorScheme.onSurface,
                    containerColor = if (panchang.hasBhadra) jc.ashubhContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniTimeBox(
                    title = "अभिजित मुहूर्त",
                    value = panchang.abhijitWindow?.let { "${it.startTime}–${it.endTime}" } ?: "बुधवार को नहीं",
                    accent = jc.shubhAccent,
                    modifier = Modifier.weight(1f),
                )
                MiniTimeBox(
                    title = "राहु काल (वर्जित)",
                    value = "${panchang.rahuKaalWindow.startTime}–${panchang.rahuKaalWindow.endTime}",
                    accent = jc.ashubhAccent,
                    modifier = Modifier.weight(1f),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "चंद्र राशि: ${panchang.moonRashiName}  •  सूर्य राशि: ${panchang.sunRashiName}  •  तिथि अंत ~${panchang.tithiEndTime}  •  नक्षत्र अंत ~${panchang.nakshatraEndTime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "यमगण्ड: ${panchang.yamagandaWindow.startTime}–${panchang.yamagandaWindow.endTime}  •  गुलिक: ${panchang.gulikaWindow.startTime}–${panchang.gulikaWindow.endTime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = jc.mishritAccent,
                    )
                    Text(
                        text = "दिन का चौघड़िया (स्थानीय समय)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        panchang.dayChoghadiya.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                pair.forEach { slot ->
                                    ChoghadiyaChip(slot = slot, modifier = Modifier.weight(1f))
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniTimeBox(
    title: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ChoghadiyaChip(
    slot: TimeSlotWindow,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val accent = when {
        slot.isAuspicious -> jc.shubhAccent
        slot.overlapsRahuKaal -> jc.ashubhAccent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = if (slot.isAuspicious) jc.shubhContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = slot.title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                Text(
                    text = "${slot.startTime}–${slot.endTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (slot.overlapsRahuKaal) {
                Text(
                    text = "राहुकाल स्पर्श",
                    style = MaterialTheme.typography.labelSmall,
                    color = jc.ashubhAccent,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MuhuratResultCard(
    candidate: MuhuratCandidate,
    city: WorldCity,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onShare: () -> Unit,
    onConsult: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val p = candidate.panchang
    val (gradeAccent, gradeBg) = when (candidate.grade) {
        MuhuratGrade.UTTAM -> jc.shubhAccent to jc.shubhContainer
        MuhuratGrade.SHUBH -> jc.goldAccent to MaterialTheme.colorScheme.primaryContainer
        MuhuratGrade.MADHYAM -> jc.mishritAccent to jc.mishritContainer
        MuhuratGrade.AVOID -> jc.ashubhAccent to jc.ashubhContainer
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(
            width = if (candidate.grade == MuhuratGrade.UTTAM) 1.5.dp else 1.dp,
            color = if (candidate.grade == MuhuratGrade.UTTAM) jc.shubhAccent.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("muhurat_card_${p.year}_${p.month}_${p.day}")
            .clickable(onClick = onToggleExpand),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${p.dateLabel} • ${p.weekdayHindi}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${p.pakshaHindi} ${p.tithiName} (अंत ~${p.tithiEndTime})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                CategoryBadge(
                    label = "${candidate.grade.labelHindi} · ${toDevanagariDigits(candidate.score)}",
                    textColor = gradeAccent,
                    containerColor = gradeBg,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CategoryBadge(
                    label = "नक्षत्र: ${p.nakshatraName}",
                    textColor = jc.goldAccent,
                    containerColor = MaterialTheme.colorScheme.background,
                )
                CategoryBadge(
                    label = "योग: ${p.yogaName}",
                    textColor = MaterialTheme.colorScheme.tertiary,
                    containerColor = MaterialTheme.colorScheme.background,
                )
                CategoryBadge(
                    label = "चंद्र: ${p.moonRashiName}",
                    textColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )
                if (p.hasBhadra) {
                    CategoryBadge(
                        label = "भद्रा सावधानी",
                        textColor = jc.ashubhAccent,
                        containerColor = jc.ashubhContainer,
                    )
                }
            }

            // Best Auspicious Windows
            if (candidate.bestWindows.isNotEmpty()) {
                Surface(
                    color = jc.shubhContainer.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, jc.shubhAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = jc.shubhAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "सर्वश्रेष्ठ शुभ समय (${city.nameHindi})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = jc.shubhAccent,
                            )
                        }
                        candidate.bestWindows.forEach { w ->
                            Text(
                                text = "• ${w.title}: ${w.startTime} – ${w.endTime}  (${w.qualityLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Rahu Kaal Warning Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = jc.ashubhAccent,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "राहु काल (वर्जित): ${p.rahuKaalWindow.startTime} – ${p.rahuKaalWindow.endTime}  •  नक्षत्र अंत ~${p.nakshatraEndTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (candidate.reasons.isNotEmpty()) {
                        candidate.reasons.forEach { r ->
                            Text(
                                text = "✓ $r",
                                style = MaterialTheme.typography.bodySmall,
                                color = jc.shubhAccent,
                            )
                        }
                    }
                    if (candidate.cautions.isNotEmpty()) {
                        candidate.cautions.forEach { c ->
                            Text(
                                text = "⚠ $c",
                                style = MaterialTheme.typography.bodySmall,
                                color = jc.mishritAccent,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onShare,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("muhurat_share_${p.day}_${p.month}"),
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("साझा करें")
                        }
                        Button(
                            onClick = onConsult,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("पुष्टि करें")
                        }
                    }
                }
            }
        }
    }
}
