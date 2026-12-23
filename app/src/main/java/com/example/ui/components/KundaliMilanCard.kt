package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AshtakootaMilanCalculator
import com.example.data.ConsultAstrologerData
import com.example.data.KootaScore
import com.example.data.KundliMakerEngine
import com.example.data.MilanCompatibilityBand
import com.example.data.WorldCitiesData
import com.example.ui.theme.LocalJyotishColors

private enum class MilanInputMode(val labelHindi: String, val tag: String) {
    TWO_CHARTS("दो जन्म कुंडलियों से", "milan_mode_two_charts"),
    QUICK_NAKSHATRA("सीधे नक्षत्र / राशि से", "milan_mode_quick_nak"),
}

@Composable
fun KundaliMilanCard(
    onOpenFullArticle: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenConsult: (() -> Unit)? = null,
) {
    val jc = LocalJyotishColors.current
    val context = LocalContext.current

    val defaultBrideCity = remember {
        WorldCitiesData.allCities.firstOrNull { it.nameEnglish.equals("Delhi", ignoreCase = true) }
            ?: WorldCitiesData.allCities.first()
    }
    val defaultGroomCity = remember {
        WorldCitiesData.allCities.firstOrNull { it.nameEnglish.equals("Jaipur", ignoreCase = true) }
            ?: WorldCitiesData.allCities.first()
    }
    val chandigarhCity = remember {
        WorldCitiesData.allCities.firstOrNull { it.nameEnglish.equals("Chandigarh", ignoreCase = true) }
            ?: defaultBrideCity
    }
    val mumbaiCity = remember {
        WorldCitiesData.allCities.firstOrNull { it.nameEnglish.equals("Mumbai", ignoreCase = true) }
            ?: defaultGroomCity
    }

    var mode by remember { mutableStateOf(MilanInputMode.TWO_CHARTS) }
    var activeCityTarget by remember { mutableStateOf<Int?>(null) } // 0=bride, 1=groom

    // Two-chart birth details state
    var brideInput by remember {
        mutableStateOf(
            PartnerBirthInput(
                name = "राधिका",
                day = "14",
                month = "08",
                year = "1998",
                hour = "07",
                minute = "25",
                city = defaultBrideCity,
            ),
        )
    }
    var groomInput by remember {
        mutableStateOf(
            PartnerBirthInput(
                name = "आदित्य",
                day = "22",
                month = "11",
                year = "1996",
                hour = "18",
                minute = "40",
                city = defaultGroomCity,
            ),
        )
    }

    // Quick Nakshatra/Rashi mode state
    var brideNakIdx by remember { mutableIntStateOf(0) }
    var brideRashiIdx by remember { mutableIntStateOf(0) }
    var groomNakIdx by remember { mutableIntStateOf(7) }
    var groomRashiIdx by remember { mutableIntStateOf(3) }

    val inputsValid = brideInput.isValid() && groomInput.isValid()

    val dualResult = remember(mode, brideInput, groomInput, inputsValid) {
        if (mode == MilanInputMode.TWO_CHARTS && inputsValid) {
            val brideChart = KundliMakerEngine.computeApproxChart(
                personName = brideInput.name.trim().ifBlank { "वधू" },
                day = brideInput.day.toInt(),
                month = brideInput.month.toInt(),
                year = brideInput.year.toInt(),
                hour = brideInput.hour.toInt(),
                minute = brideInput.minute.toInt(),
                city = brideInput.city,
            )
            val groomChart = KundliMakerEngine.computeApproxChart(
                personName = groomInput.name.trim().ifBlank { "वर" },
                day = groomInput.day.toInt(),
                month = groomInput.month.toInt(),
                year = groomInput.year.toInt(),
                hour = groomInput.hour.toInt(),
                minute = groomInput.minute.toInt(),
                city = groomInput.city,
            )
            AshtakootaMilanCalculator.evaluateBirthCharts(brideChart, groomChart)
        } else {
            null
        }
    }

    val quickResult = remember(brideRashiIdx, brideNakIdx, groomRashiIdx, groomNakIdx) {
        AshtakootaMilanCalculator.evaluate(
            brideRashiIdx = brideRashiIdx,
            brideNakIdx = brideNakIdx,
            groomRashiIdx = groomRashiIdx,
            groomNakIdx = groomNakIdx,
        )
    }

    val result = dualResult?.ashtakoota ?: quickResult

    val shareText = remember(dualResult, quickResult, brideRashiIdx, brideNakIdx, groomRashiIdx, groomNakIdx) {
        if (dualResult != null) {
            AshtakootaMilanCalculator.formatShareableMilanReport(dualResult)
        } else {
            buildString {
                appendLine("॥ श्री गणेशाय नमः ॥")
                appendLine("${ConsultAstrologerData.KENDER_NAME} — ${ConsultAstrologerData.ASTROLOGER_NAME_HI} (${ConsultAstrologerData.PHONE_DISPLAY})")
                appendLine("अष्टकूट गुण मिलान प्रतिवेदन")
                appendLine("वधू: ${AshtakootaMilanCalculator.rashiNames[brideRashiIdx]} • ${AshtakootaMilanCalculator.all27Nakshatras[brideNakIdx].nameHindi}")
                appendLine("वर: ${AshtakootaMilanCalculator.rashiNames[groomRashiIdx]} • ${AshtakootaMilanCalculator.all27Nakshatras[groomNakIdx].nameHindi}")
                appendLine("कुल गुणांक: ${AshtakootaMilanCalculator.formatScore(quickResult.totalScore)} / 36 — ${quickResult.verdictTitle}")
                quickResult.kootas.forEach { k ->
                    appendLine("• ${k.nameHindi}: ${AshtakootaMilanCalculator.formatScore(k.earnedScore)}/${AshtakootaMilanCalculator.formatScore(k.maxScore)}")
                }
                append("परामर्श: ${ConsultAstrologerData.PHONE_DISPLAY}")
            }
        }
    }

    val targetProgress = (result.totalScore / result.maxTotal).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 420),
        label = "milan_progress",
    )

    val (bandAccent, bandContainer, bandLabel) = when (result.band) {
        MilanCompatibilityBand.UTTAM -> Triple(jc.shubhAccent, jc.shubhContainer, "उत्तम")
        MilanCompatibilityBand.MADHYAM -> Triple(jc.mishritAccent, jc.mishritContainer, "मध्यम")
        MilanCompatibilityBand.ALPA -> Triple(jc.ashubhAccent, jc.ashubhContainer, "न्यून")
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
            // Card Header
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
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "अष्टकूट गुण मिलान · ३६ गुण · मांगलिक · D-9",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = "विवाह कुंडली मिलान परीक्षक",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "दोनों जन्म कुंडलियों अथवा सीधे नक्षत्र–राशि से सटीक विवाह अनुकूलता जांचें",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Mode Switcher Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MilanInputMode.entries.forEach { option ->
                    FilterChip(
                        selected = mode == option,
                        onClick = { mode = option },
                        label = {
                            Text(
                                text = option.labelHindi,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (mode == option) FontWeight.Bold else FontWeight.Medium,
                                ),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag(option.tag),
                    )
                }
            }

            if (mode == MilanInputMode.TWO_CHARTS) {
                // Quick Example Couple Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            brideInput = PartnerBirthInput("राधिका", "14", "08", "1998", "07", "25", defaultBrideCity)
                            groomInput = PartnerBirthInput("आदित्य", "22", "11", "1996", "18", "40", defaultGroomCity)
                        },
                        label = { Text("उत्तम युगल उदाहरण") },
                        modifier = Modifier.testTag("milan_preset_compatible"),
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            brideInput = PartnerBirthInput("काव्या", "03", "05", "1997", "11", "10", chandigarhCity)
                            groomInput = PartnerBirthInput("रोहित", "19", "02", "1995", "21", "45", mumbaiCity)
                        },
                        label = { Text("मांगलिक परिहार उदाहरण") },
                        modifier = Modifier.testTag("milan_preset_manglik"),
                    )
                }

                // Dual Birth Details Forms
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth >= 600.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PartnerBirthDetailsForm(
                                roleLabel = "वधू (कन्या / Bride)",
                                tagPrefix = "milan_bride",
                                accentColor = MaterialTheme.colorScheme.primary,
                                input = brideInput,
                                onChange = { brideInput = it },
                                onOpenCityPicker = { activeCityTarget = 0 },
                                modifier = Modifier.weight(1f),
                            )
                            PartnerBirthDetailsForm(
                                roleLabel = "वर (Groom)",
                                tagPrefix = "milan_groom",
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                input = groomInput,
                                onChange = { groomInput = it },
                                onOpenCityPicker = { activeCityTarget = 1 },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PartnerBirthDetailsForm(
                                roleLabel = "वधू (कन्या / Bride)",
                                tagPrefix = "milan_bride",
                                accentColor = MaterialTheme.colorScheme.primary,
                                input = brideInput,
                                onChange = { brideInput = it },
                                onOpenCityPicker = { activeCityTarget = 0 },
                            )
                            PartnerBirthDetailsForm(
                                roleLabel = "वर (Groom)",
                                tagPrefix = "milan_groom",
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                input = groomInput,
                                onChange = { groomInput = it },
                                onOpenCityPicker = { activeCityTarget = 1 },
                            )
                        }
                    }
                }

                if (!inputsValid) {
                    Surface(
                        color = jc.ashubhContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, jc.ashubhAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "कृपया दोनों के लिए मान्य जन्म तिथि (१९००–२१००) और समय (०–२३ घंटा, ०–५९ मिनट) दर्ज करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = jc.ashubhAccent,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            } else {
                PersonSelectorBlock(
                    roleLabel = "वधू (कन्या / Bride)",
                    tagPrefix = "milan_bride",
                    selectedNakIdx = brideNakIdx,
                    selectedRashiIdx = brideRashiIdx,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onSelectNak = { idx ->
                        brideNakIdx = idx
                        val nak = AshtakootaMilanCalculator.all27Nakshatras[idx]
                        if (brideRashiIdx !in nak.validRashiIndices) {
                            brideRashiIdx = nak.primaryRashiIndex
                        }
                    },
                    onSelectRashi = { brideRashiIdx = it },
                )
                PersonSelectorBlock(
                    roleLabel = "वर (Groom)",
                    tagPrefix = "milan_groom",
                    selectedNakIdx = groomNakIdx,
                    selectedRashiIdx = groomRashiIdx,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onSelectNak = { idx ->
                        groomNakIdx = idx
                        val nak = AshtakootaMilanCalculator.all27Nakshatras[idx]
                        if (groomRashiIdx !in nak.validRashiIndices) {
                            groomRashiIdx = nak.primaryRashiIndex
                        }
                    },
                    onSelectRashi = { groomRashiIdx = it },
                )
            }

            // Total Score Summary Banner
            Surface(
                color = bandContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, bandAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milan_score_banner"),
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
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "कुल गुणांक",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${AshtakootaMilanCalculator.formatScore(result.totalScore)} / 36",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = bandAccent,
                            )
                        }
                        CategoryBadge(
                            label = bandLabel,
                            textColor = bandAccent,
                            containerColor = bandContainer,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = bandAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp)),
                    )

                    Text(
                        text = result.verdictTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = result.verdictSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Side-by-Side North Indian Charts + Mutual Manglik + Navamsa D-9 (Two-Chart Mode)
            if (dualResult != null) {
                DualChartComparisonSection(dualResult = dualResult)
            }

            // Dosha Alerts Strip (if any)
            AnimatedVisibility(visible = result.doshaHighlights.isNotEmpty()) {
                Surface(
                    color = jc.ashubhContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, jc.ashubhAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = jc.ashubhAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "प्रमुख दोष एवं परिहार संकेत",
                                style = MaterialTheme.typography.labelLarge,
                                color = jc.ashubhAccent,
                            )
                        }
                        result.doshaHighlights.forEach { line ->
                            Text(
                                text = "• $line",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // All 8 Koota Breakdown Rows
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "अष्टकूट विस्तृत गुण तालिका",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                result.kootas.forEach { koota ->
                    KootaRowCard(koota = koota)
                }
            }

            // Balanced Classical Note
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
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
                        text = result.classicalNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // Share, WhatsApp & Consult Actions
            MilanShareAndConsultActions(
                onShare = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "अष्टकूट गुण मिलान प्रतिवेदन")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(sendIntent, "गुण मिलान रिपोर्ट साझा करें"))
                    }.onFailure {
                        Toast.makeText(context, "शेयर विकल्प उपलब्ध नहीं है।", Toast.LENGTH_SHORT).show()
                    }
                },
                onSendWhatsApp = { ConsultAstrologerData.openWhatsApp(context, shareText) },
                onOpenConsult = onOpenConsult,
            )

            // Open Full Guide Chapter Button
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_kundali_milan_article")
                    .clickable(onClick = onOpenFullArticle),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "  संपूर्ण अष्टकूट कुंडली मिलान अध्याय पढ़ें",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    if (activeCityTarget != null) {
        val currentCity = if (activeCityTarget == 0) brideInput.city else groomInput.city
        CitySearchSheet(
            selectedCity = currentCity,
            onSelectCity = { picked ->
                if (activeCityTarget == 0) {
                    brideInput = brideInput.copy(city = picked)
                } else {
                    groomInput = groomInput.copy(city = picked)
                }
                activeCityTarget = null
            },
            onDismiss = { activeCityTarget = null },
        )
    }
}

@Composable
private fun PersonSelectorBlock(
    roleLabel: String,
    tagPrefix: String,
    selectedNakIdx: Int,
    selectedRashiIdx: Int,
    accentColor: Color,
    onSelectNak: (Int) -> Unit,
    onSelectRashi: (Int) -> Unit,
) {
    val activeNak = AshtakootaMilanCalculator.all27Nakshatras[selectedNakIdx]
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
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
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                )
                Text(
                    text = "${activeNak.nameHindi} • ${AshtakootaMilanCalculator.rashiNames[selectedRashiIdx]}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "जन्म नक्षत्र (२७)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AshtakootaMilanCalculator.all27Nakshatras.forEach { nak ->
                    FilterChip(
                        selected = selectedNakIdx == nak.index,
                        onClick = { onSelectNak(nak.index) },
                        label = { Text(nak.nameHindi) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = accentColor,
                        ),
                        modifier = Modifier.testTag("${tagPrefix}_nak_${nak.index}"),
                    )
                }
            }

            Text(
                text = if (activeNak.validRashiIndices.size > 1) {
                    "चंद्र राशि (यह नक्षत्र २ राशियों में पड़ता है)"
                } else {
                    "चंद्र राशि (१२ राशियाँ — आवश्यकता अनुसार बदलें)"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AshtakootaMilanCalculator.rashiNames.forEachIndexed { idx, name ->
                    val isSuggested = idx in activeNak.validRashiIndices
                    FilterChip(
                        selected = selectedRashiIdx == idx,
                        onClick = { onSelectRashi(idx) },
                        label = { Text(if (isSuggested) "$name ★" else name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            selectedLabelColor = accentColor,
                        ),
                        modifier = Modifier.testTag("${tagPrefix}_rashi_$idx"),
                    )
                }
            }
        }
    }
}

@Composable
private fun KootaRowCard(koota: KootaScore) {
    val jc = LocalJyotishColors.current
    val ratio = if (koota.maxScore > 0f) koota.earnedScore / koota.maxScore else 0f
    val (scoreColor, scoreBg) = when {
        koota.hasDosha && koota.earnedScore <= 1f -> jc.ashubhAccent to jc.ashubhContainer
        ratio >= 0.7f -> jc.shubhAccent to jc.shubhContainer
        ratio >= 0.4f -> jc.mishritAccent to jc.mishritContainer
        else -> jc.ashubhAccent to jc.ashubhContainer
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = koota.nameHindi,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (!koota.doshaLabel.isNullOrBlank()) {
                        CategoryBadge(
                            label = koota.doshaLabel,
                            textColor = jc.ashubhAccent,
                            containerColor = jc.ashubhContainer,
                        )
                    }
                }
                CategoryBadge(
                    label = "${AshtakootaMilanCalculator.formatScore(koota.earnedScore)} / ${AshtakootaMilanCalculator.formatScore(koota.maxScore)}",
                    textColor = scoreColor,
                    containerColor = scoreBg,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "वधू: ${koota.brideAttribute}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "वर: ${koota.groomAttribute}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = koota.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!koota.cancellationNote.isNullOrBlank()) {
                Text(
                    text = koota.cancellationNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
