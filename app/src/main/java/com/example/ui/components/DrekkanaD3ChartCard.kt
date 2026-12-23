package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomKundliChart
import com.example.data.DrekkanaCalculator
import com.example.data.HouseCuspInfo
import com.example.data.VargaChartAnalysis
import com.example.data.VargaChartCalculator
import com.example.data.VargaChartType
import com.example.data.VargaPlanetEntry
import com.example.ui.theme.LocalJyotishColors
import com.example.ui.theme.NotoSansDevanagari
import kotlin.math.abs

private fun placementIdToMandalaId(id: String): String = when (id) {
    "sun" -> "surya"
    "moon" -> "chandra"
    "mars" -> "mangal"
    "mercury" -> "budh"
    "jupiter" -> "guru"
    "venus" -> "shukra"
    "saturn" -> "shani"
    "rahu" -> "rahu"
    "ketu" -> "ketu"
    else -> "surya"
}

private fun mandalaIdToPlacementId(id: String): String = when (id) {
    "surya" -> "sun"
    "chandra" -> "moon"
    "mangal" -> "mars"
    "budh" -> "mercury"
    "guru" -> "jupiter"
    "shukra" -> "venus"
    "shani" -> "saturn"
    "rahu" -> "rahu"
    "ketu" -> "ketu"
    else -> "sun"
}

private fun planetColorFor(placementId: String): Color = when (placementId) {
    "sun" -> Color(0xFFD96B27)
    "moon" -> Color(0xFF7CA2CE)
    "mars" -> Color(0xFFD6453A)
    "mercury" -> Color(0xFF39A26B)
    "jupiter" -> Color(0xFFE0A938)
    "venus" -> Color(0xFFC678A8)
    "saturn" -> Color(0xFF5D76A5)
    "rahu" -> Color(0xFF8389A8)
    "ketu" -> Color(0xFFB38B63)
    else -> Color(0xFFE0A938)
}

private fun planetShortSymbol(placementId: String): String = when (placementId) {
    "sun" -> "सू"
    "moon" -> "चं"
    "mars" -> "मं"
    "mercury" -> "बु"
    "jupiter" -> "गु"
    "venus" -> "शु"
    "saturn" -> "श"
    "rahu" -> "रा"
    "ketu" -> "के"
    else -> "ग्र"
}

private fun norm360(deg: Float): Float {
    var d = deg % 360f
    if (d < 0f) d += 360f
    return d
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrekkanaD3ChartCard(
    chart: CustomKundliChart,
    selectedGrahaId: String,
    onSelectGraha: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    var selectedChartType by remember { mutableStateOf(VargaChartType.D3_DREKKANA) }
    var d3ChartStyle by remember { mutableStateOf(KundaliChartStyle.NORTH_INDIAN) }
    var selectedHouse by remember { mutableIntStateOf(1) }
    var showVargaDegreesOnStrip by remember { mutableStateOf(false) }
    var showAllChartsSheet by remember { mutableStateOf(false) }

    val analysis = remember(chart, selectedChartType) {
        VargaChartCalculator.analyze(chart, selectedChartType)
    }

    val selectedPlacementId = mandalaIdToPlacementId(selectedGrahaId)
    val selectedEntry = remember(analysis, selectedPlacementId) {
        analysis.entries.find { it.id == selectedPlacementId } ?: analysis.entries.firstOrNull()
    }
    val selectedCusp = remember(analysis, selectedHouse) {
        analysis.houseCusps.find { it.houseNumber == selectedHouse } ?: analysis.houseCusps.first()
    }
    val primaryHighlights = remember(selectedEntry) {
        selectedEntry?.let { setOf(it.vargaHouse) } ?: emptySet()
    }

    val chartTypes = VargaChartType.entries
    val currentIndex = chartTypes.indexOf(selectedChartType).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("d3_drekkana_chart_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Card Header + All Charts Switcher Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = jc.goldAccent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = analysis.chartType.titleHindi,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${analysis.personName} • ${analysis.chartType.significanceHindi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Prev / Open All Charts Grid / Next Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        val prev = (currentIndex - 1 + chartTypes.size) % chartTypes.size
                        selectedChartType = chartTypes[prev]
                    },
                    modifier = Modifier.testTag("varga_prev_chart_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "पिछला चार्ट",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }

                OutlinedButton(
                    onClick = { showAllChartsSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_all_charts_picker_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "सभी चार्ट बदलें (${toDevanagariDigits(chartTypes.size)}) • ${selectedChartType.code}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = {
                        val next = (currentIndex + 1) % chartTypes.size
                        selectedChartType = chartTypes[next]
                    },
                    modifier = Modifier.testTag("varga_next_chart_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "अगला चार्ट",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Horizontal Quick-Switch Chip Row for All 18 Divisional & Special Charts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                chartTypes.forEach { vType ->
                    val isSel = vType == selectedChartType
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedChartType = vType },
                        label = {
                            Text(
                                text = vType.shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                ),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("varga_chip_${vType.name.lowercase()}"),
                    )
                }
            }

            // Lagna Summary Badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CategoryBadge(
                    label = "D-1 लग्न: ${analysis.d1LagnaRashiName} (${DrekkanaCalculator.formatDMS(analysis.d1LagnaDegree)})",
                    textColor = jc.goldAccent,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                )
                CategoryBadge(
                    label = "${analysis.chartType.code} लग्न: ${analysis.vargaLagnaRashiName} (${DrekkanaCalculator.formatDMS(analysis.vargaLagnaDegree)})",
                    textColor = jc.shubhAccent,
                    containerColor = jc.shubhContainer.copy(alpha = 0.75f),
                )
                val vargottamaCount = analysis.entries.count { it.isVargottama }
                if (vargottamaCount > 0) {
                    CategoryBadge(
                        label = "वर्गोत्तम ग्रह: ${toDevanagariDigits(vargottamaCount)}",
                        textColor = MaterialTheme.colorScheme.tertiary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    )
                }
            }

            // Interactive Chart (North / South / Both Style Toggle)
            AdaptiveKundaliChart(
                style = d3ChartStyle,
                onStyleChange = { d3ChartStyle = it },
                lagnaRashiNumber = analysis.vargaLagnaRashiIndex + 1,
                housePlanets = analysis.vargaHousePlanets,
                primaryHighlights = primaryHighlights,
                selectedHouse = selectedHouse,
                axisColor = jc.goldAccent,
                centerTitle = analysis.chartType.shortLabel,
                onHouseClick = { clickedHouse ->
                    selectedHouse = clickedHouse
                    analysis.entries.firstOrNull { it.vargaHouse == clickedHouse }?.let { entry ->
                        onSelectGraha(placementIdToMandalaId(entry.id))
                    }
                },
                contentDesc = "इंटरैक्टिव ${analysis.chartType.titleHindi}",
            )

            // Active Planet Detail Well
            if (selectedEntry != null) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, planetColorFor(selectedEntry.id).copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = buildString {
                                        append(selectedEntry.nameHindi)
                                        if (selectedEntry.isRetrograde && selectedEntry.id !in listOf("rahu", "ketu")) {
                                            append(" (वक्री)")
                                        }
                                        append(" • ${selectedEntry.partLabel}")
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = planetColorFor(selectedEntry.id),
                                )
                                if (selectedEntry.isVargottama) {
                                    CategoryBadge(
                                        label = "वर्गोत्तम",
                                        textColor = jc.shubhAccent,
                                        containerColor = jc.shubhContainer,
                                    )
                                }
                            }
                            Text(
                                text = "${analysis.chartType.code} भाव ${toDevanagariDigits(selectedEntry.vargaHouse)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = jc.goldAccent,
                            )
                        }
                        Text(
                            text = "D-1 स्पष्ट: ${selectedEntry.d1RashiName} ${DrekkanaCalculator.formatDMS(selectedEntry.d1Degree)} (भाव ${toDevanagariDigits(selectedEntry.d1House)})  →  ${analysis.chartType.code}: ${selectedEntry.vargaRashiName} ${DrekkanaCalculator.formatDMS(selectedEntry.vargaDegree)} (स्वामी: ${selectedEntry.vargaLordName})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Interactive 360° House-Cusp & Planet Degree Distribution Strip
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "३६०° भाव-संधि व ग्रह अंश वितरण पट्टी",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Toggle between D-1 original degrees vs active Varga degrees on cusp strip
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showVargaDegreesOnStrip,
                        onClick = { showVargaDegreesOnStrip = false },
                        label = { Text("मूल D-1 अंश") },
                        modifier = Modifier.testTag("strip_mode_d1"),
                    )
                    FilterChip(
                        selected = showVargaDegreesOnStrip,
                        onClick = { showVargaDegreesOnStrip = true },
                        label = { Text("${analysis.chartType.code} वर्ग अंश") },
                        modifier = Modifier.testTag("strip_mode_varga"),
                    )
                }

                VargaHouseCuspDistributionStrip(
                    analysis = analysis,
                    useVargaDegrees = showVargaDegreesOnStrip,
                    selectedHouse = selectedHouse,
                    selectedPlacementId = selectedPlacementId,
                    onSelectHouse = { selectedHouse = it },
                    onSelectPlacement = { onSelectGraha(placementIdToMandalaId(it)) },
                )

                // Selected House Cusp Readout
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "चयनित ${analysis.chartType.code} भाव ${toDevanagariDigits(selectedCusp.houseNumber)} (${selectedCusp.rashiName} · स्वामी ${selectedCusp.lordName})  |  मध्य: ${DrekkanaCalculator.formatShortDeg(selectedCusp.midAbsDeg)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "विस्तार: आदि ${DrekkanaCalculator.formatShortDeg(selectedCusp.startAbsDeg)} → मध्य ${DrekkanaCalculator.formatShortDeg(selectedCusp.midAbsDeg)} → अंत ${DrekkanaCalculator.formatShortDeg(selectedCusp.endAbsDeg)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (selectedCusp.residingPlanets.isNotEmpty()) {
                                "स्थित ग्रह: ${selectedCusp.residingPlanets.joinToString(", ")}"
                            } else {
                                "इस भाव-सीमा (±१५° मध्य से) में कोई ग्रह स्थित नहीं है।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Planetary Degrees & Active Chart Breakdown
            Text(
                text = "नवग्रह अंश एवं ${analysis.chartType.code} तालिका (स्पर्श कर चयन करें)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                analysis.entries.forEach { entry ->
                    val isSel = entry.id == selectedPlacementId
                    VargaPlanetRow(
                        chartCode = analysis.chartType.code,
                        entry = entry,
                        isSelected = isSel,
                        onClick = {
                            onSelectGraha(placementIdToMandalaId(entry.id))
                            selectedHouse = entry.vargaHouse
                        },
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Exact 12-House Cusp Distribution Grid
            Text(
                text = "द्वादश भाव सटीक संधि वितरण (${analysis.chartType.shortLabel} • लग्न मध्य ±१५°)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 560.dp
                if (twoColumns) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        analysis.houseCusps.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                pair.forEach { cusp ->
                                    HouseCuspCard(
                                        cusp = cusp,
                                        isSelected = cusp.houseNumber == selectedHouse,
                                        onClick = { selectedHouse = cusp.houseNumber },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        analysis.houseCusps.forEach { cusp ->
                            HouseCuspCard(
                                cusp = cusp,
                                isSelected = cusp.houseNumber == selectedHouse,
                                onClick = { selectedHouse = cusp.houseNumber },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAllChartsSheet) {
        AllChartsPickerSheet(
            chart = chart,
            selectedType = selectedChartType,
            onSelect = {
                selectedChartType = it
                showAllChartsSheet = false
            },
            onDismiss = { showAllChartsSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllChartsPickerSheet(
    chart: CustomKundliChart,
    selectedType: VargaChartType,
    onSelect: (VargaChartType) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val jc = LocalJyotishColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("all_charts_picker_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "सभी षोडशवर्ग एवं विशेष चार्ट (${toDevanagariDigits(VargaChartType.entries.size)})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                TextButton(onClick = onDismiss) {
                    Text("बंद करें")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = VargaChartType.entries, key = { it.name }) { vType ->
                    val isSel = vType == selectedType
                    val preview = remember(chart, vType) { VargaChartCalculator.analyze(chart, vType) }
                    Surface(
                        color = if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSel) 1.5.dp else 1.dp,
                            color = if (isSel) jc.goldAccent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("picker_varga_${vType.name.lowercase()}")
                            .clickable { onSelect(vType) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = vType.titleHindi,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = vType.significanceHindi,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            CategoryBadge(
                                label = "लग्न: ${preview.vargaLagnaRashiName}",
                                textColor = if (isSel) jc.shubhAccent else jc.goldAccent,
                                containerColor = MaterialTheme.colorScheme.background,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VargaHouseCuspDistributionStrip(
    analysis: VargaChartAnalysis,
    useVargaDegrees: Boolean,
    selectedHouse: Int,
    selectedPlacementId: String,
    onSelectHouse: (Int) -> Unit,
    onSelectPlacement: (String) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val jc = LocalJyotishColors.current
    val textMeasurer = rememberTextMeasurer()

    val firstCuspStart = if (useVargaDegrees) {
        analysis.houseCusps.first().startAbsDeg
    } else {
        norm360((analysis.d1LagnaRashiIndex * 30f + analysis.d1LagnaDegree) - 15f)
    }

    fun planetAbs(entry: VargaPlanetEntry): Float =
        if (useVargaDegrees) entry.vargaAbsoluteDeg else entry.d1AbsoluteDeg

    val bg = colorScheme.surfaceContainerLowest
    val borderColor = jc.goldAccent.copy(alpha = 0.5f)
    val selectedBand = colorScheme.primaryContainer.copy(alpha = 0.72f)
    val altBand = colorScheme.surfaceContainerLow.copy(alpha = 0.65f)
    val tickColor = colorScheme.outline
    val midLineColor = jc.goldAccent.copy(alpha = 0.55f)
    val textColor = colorScheme.onSurface
    val labelMuted = colorScheme.onSurfaceVariant

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(106.dp)
            .testTag("d3_house_cusp_strip")
            .semantics { contentDescription = "३६० अंश भाव-संधि एवं ग्रह वितरण पट्टी" }
            .pointerInput(analysis, useVargaDegrees) {
                detectTapGestures { offset ->
                    val padH = 12.dp.toPx()
                    val usableW = (size.width - padH * 2).coerceAtLeast(1f)
                    val relRatio = ((offset.x - padH) / usableW).coerceIn(0f, 0.9999f)
                    val houseIdx = (relRatio * 12f).toInt().coerceIn(0, 11) + 1
                    onSelectHouse(houseIdx)

                    val tapDeg = relRatio * 360f
                    val closest = analysis.entries.minByOrNull { entry ->
                        val pRel = norm360(planetAbs(entry) - firstCuspStart)
                        abs(pRel - tapDeg)
                    }
                    if (closest != null) {
                        val pRel = norm360(planetAbs(closest) - firstCuspStart)
                        if (abs(pRel - tapDeg) <= 14f) {
                            onSelectPlacement(closest.id)
                        }
                    }
                }
            },
    ) {
        val padH = 12.dp.toPx()
        val usableW = size.width - padH * 2
        val bandTop = 20.dp.toPx()
        val bandH = 44.dp.toPx()

        drawRect(color = bg, topLeft = Offset(padH, bandTop), size = Size(usableW, bandH))

        val cellW = usableW / 12f
        val houseStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = labelMuted,
        )
        val degStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = 7.5.sp,
            color = labelMuted,
        )

        for (i in 0 until 12) {
            val houseNum = i + 1
            val x = padH + i * cellW
            val fill = when {
                houseNum == selectedHouse -> selectedBand
                i % 2 == 1 -> altBand
                else -> Color.Transparent
            }
            if (fill != Color.Transparent) {
                drawRect(color = fill, topLeft = Offset(x, bandTop), size = Size(cellW, bandH))
            }
            drawLine(
                color = tickColor.copy(alpha = 0.7f),
                start = Offset(x, bandTop),
                end = Offset(x, bandTop + bandH),
                strokeWidth = 1.dp.toPx(),
            )
            val midX = x + cellW / 2f
            drawLine(
                color = midLineColor,
                start = Offset(midX, bandTop),
                end = Offset(midX, bandTop + bandH),
                strokeWidth = 0.9.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f),
            )
            val hLayout = textMeasurer.measure(
                "भा${toDevanagariDigits(houseNum)}",
                style = houseStyle.copy(color = if (houseNum == selectedHouse) jc.goldAccent else labelMuted),
            )
            drawText(
                hLayout,
                topLeft = Offset(midX - hLayout.size.width / 2f, bandTop - hLayout.size.height - 2.dp.toPx()),
            )
            if (i % 2 == 0) {
                val midDeg = norm360(firstCuspStart + i * 30f + 15f).toInt()
                val dLayout = textMeasurer.measure("${midDeg}°", style = degStyle)
                drawText(
                    dLayout,
                    topLeft = Offset(midX - dLayout.size.width / 2f, bandTop + bandH + 4.dp.toPx()),
                )
            }
        }

        drawRect(
            color = borderColor,
            topLeft = Offset(padH, bandTop),
            size = Size(usableW, bandH),
            style = Stroke(width = 1.2.dp.toPx()),
        )

        val sortedEntries = analysis.entries.sortedBy { norm360(planetAbs(it) - firstCuspStart) }
        val symStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        sortedEntries.forEachIndexed { idx, entry ->
            val relDeg = norm360(planetAbs(entry) - firstCuspStart)
            val cx = padH + (relDeg / 360f) * usableW
            val lane = idx % 3
            val cy = bandTop + 10.dp.toPx() + lane * 12.dp.toPx()
            val isSel = entry.id == selectedPlacementId
            val pColor = planetColorFor(entry.id)

            if (isSel) {
                drawCircle(color = pColor.copy(alpha = 0.28f), radius = 12.dp.toPx(), center = Offset(cx, cy))
                drawCircle(
                    color = jc.goldAccent,
                    radius = 9.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
            }
            drawCircle(color = pColor, radius = if (isSel) 7.5.dp.toPx() else 6.dp.toPx(), center = Offset(cx, cy))

            val sLayout = textMeasurer.measure(
                planetShortSymbol(entry.id),
                style = symStyle.copy(fontSize = if (isSel) 7.5.sp else 6.5.sp, color = if (isSel) Color.White else textColor),
            )
            drawText(sLayout, topLeft = Offset(cx - sLayout.size.width / 2f, cy - sLayout.size.height / 2f))
        }

        val capText = if (useVargaDegrees) {
            "${analysis.chartType.code} वर्ग अंश • लग्न भाव-संधि आरंभ से ०°–३६०°"
        } else {
            "मूल D-1 अंश • लग्न भाव-संधि आरंभ से ०°–३६०°"
        }
        val capLayout = textMeasurer.measure(capText, style = degStyle.copy(fontSize = 8.sp))
        drawText(
            capLayout,
            topLeft = Offset(padH + (usableW - capLayout.size.width) / 2f, size.height - capLayout.size.height - 2.dp.toPx()),
        )
    }
}

@Composable
private fun VargaPlanetRow(
    chartCode: String,
    entry: VargaPlanetEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val jc = LocalJyotishColors.current
    val pColor = planetColorFor(entry.id)

    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) pColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("d3_planet_row_${entry.id}")
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .background(pColor.copy(alpha = 0.9f), CircleShape),
            ) {
                Text(
                    text = planetShortSymbol(entry.id),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = buildString {
                            append(entry.nameHindi)
                            if (entry.isRetrograde && entry.id !in listOf("rahu", "ketu")) append(" (व)")
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (entry.isVargottama) {
                        Text(
                            text = "वर्गोत्तम",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = jc.shubhAccent,
                        )
                    } else {
                        Text(
                            text = "भाग ${toDevanagariDigits(entry.partNumber)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = jc.goldAccent,
                        )
                    }
                }
                Text(
                    text = "D-1: ${entry.d1RashiName} ${DrekkanaCalculator.formatDMS(entry.d1Degree)} (भाव ${toDevanagariDigits(entry.d1House)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$chartCode: ${entry.vargaRashiName}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "भाव ${toDevanagariDigits(entry.vargaHouse)} • ${DrekkanaCalculator.formatShortDeg(entry.vargaDegree)} (${entry.vargaLordName})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

@Composable
private fun HouseCuspCard(
    cusp: HouseCuspInfo,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
        else MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) jc.goldAccent else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .heightIn(min = 56.dp)
            .testTag("d3_cusp_card_${cusp.houseNumber}")
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "भाव ${toDevanagariDigits(cusp.houseNumber)} · ${cusp.rashiName} (${cusp.lordName})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "मध्य ${DrekkanaCalculator.formatShortDeg(cusp.midInSignDeg)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = jc.goldAccent,
                )
            }
            Text(
                text = "सीमा: ${DrekkanaCalculator.formatShortDeg(cusp.startAbsDeg)} → ${DrekkanaCalculator.formatShortDeg(cusp.endAbsDeg)} (${DrekkanaCalculator.formatShortDeg(cusp.midAbsDeg)})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (cusp.residingPlanets.isNotEmpty()) {
                Text(
                    text = "ग्रह: ${cusp.residingPlanets.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = jc.shubhAccent,
                )
            }
        }
    }
}
