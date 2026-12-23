package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CustomKundliChart
import com.example.data.GocharCalculator
import com.example.data.GocharStatus
import com.example.data.WorldCity
import com.example.ui.theme.LocalJyotishColors
import java.util.Calendar

/**
 * Interactive Gochar (Transit) Planetary Calculator comparing real-time or custom-date
 * planetary positions against the native birth chart (Moon & Lagna).
 */
@Composable
fun GocharTransitCard(
    natalChart: CustomKundliChart,
    city: WorldCity,
    onPlanetClick: ((PlanetSheetContext) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val now = remember { Calendar.getInstance() }
    var tDay by remember { mutableStateOf(now.get(Calendar.DAY_OF_MONTH).toString()) }
    var tMonth by remember { mutableStateOf((now.get(Calendar.MONTH) + 1).toString()) }
    var tYear by remember { mutableStateOf(now.get(Calendar.YEAR).toString()) }
    var showDateEditor by remember { mutableStateOf(false) }

    val report = remember(natalChart, tDay, tMonth, tYear, city) {
        val d = tDay.toIntOrNull()?.takeIf { it in 1..31 }
        val m = tMonth.toIntOrNull()?.takeIf { it in 1..12 }
        val y = tYear.toIntOrNull()?.takeIf { it in 1900..2100 }
        GocharCalculator.computeCurrentGochar(
            natalChart = natalChart,
            year = y,
            month = m,
            day = d,
            city = city,
        )
    }

    val scoreColor = when {
        report.overallScorePercent >= 62 -> jc.shubhAccent
        report.overallScorePercent >= 42 -> jc.mishritAccent
        else -> jc.ashubhAccent
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("gochar_transit_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(12.dp),
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "लाइव गोचर फल • वेध एवं साढ़ेसाती परीक्षण",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = "गोचर (Transit) ग्रह गणक",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "तिथि: ${report.transitDateLabel} • चंद्र राशि: ${report.natalMoonRashiName} • लग्न: ${report.natalLagnaRashiName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Date Controls (Toggle custom date or reset to Today)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { showDateEditor = !showDateEditor },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gochar_toggle_date_button"),
                ) {
                    Text(if (showDateEditor) "तिथि चयन छिपाएँ" else "अन्य तिथि पर गोचर देखें")
                }
                OutlinedButton(
                    onClick = {
                        val c = Calendar.getInstance()
                        tDay = c.get(Calendar.DAY_OF_MONTH).toString()
                        tMonth = (c.get(Calendar.MONTH) + 1).toString()
                        tYear = c.get(Calendar.YEAR).toString()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("gochar_reset_today_button"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "आज का गोचर", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("आज")
                }
            }

            if (showDateEditor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = tDay,
                        onValueChange = { if (it.length <= 2) tDay = it.filter(Char::isDigit) },
                        label = { Text("दिन") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("gochar_day_input"),
                    )
                    OutlinedTextField(
                        value = tMonth,
                        onValueChange = { if (it.length <= 2) tMonth = it.filter(Char::isDigit) },
                        label = { Text("माह") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("gochar_month_input"),
                    )
                    OutlinedTextField(
                        value = tYear,
                        onValueChange = { if (it.length <= 4) tYear = it.filter(Char::isDigit) },
                        label = { Text("वर्ष") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.3f).testTag("gochar_year_input"),
                    )
                }
            }

            // Overall Transit Score Bar
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "समग्र गोचर अनुकूलता सूचकांक",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${toDevanagariDigits(report.overallScorePercent)}%",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = scoreColor,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (report.overallScorePercent / 100f).coerceIn(0f, 1f) },
                        color = scoreColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp)),
                    )
                    Text(
                        text = report.guruTransitNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Shani Sade Sati / Dhaiya Banner
            val ssAccent = if (report.isSadeSatiActive || report.isDhaiyaActive) jc.mishritAccent else jc.shubhAccent
            val ssBg = if (report.isSadeSatiActive || report.isDhaiyaActive) jc.mishritContainer.copy(alpha = 0.45f) else jc.shubhContainer.copy(alpha = 0.45f)
            Surface(
                color = ssBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ssAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = report.sadeSatiHeadline,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ssAccent,
                    )
                    Text(
                        text = report.sadeSatiDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // 9 Transiting Planets Comparison List
            Text(
                text = "नवग्रह गोचर स्थिति (किसी भी ग्रह पर स्पर्श कर विस्तृत फल व उपाय देखें)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )

            report.planetResults.forEach { res ->
                val (sAccent, sBg) = when (res.status) {
                    GocharStatus.AUSPICIOUS -> jc.shubhAccent to jc.shubhContainer
                    GocharStatus.VEDHA_BLOCKED -> jc.mishritAccent to jc.mishritContainer
                    GocharStatus.MIXED -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.tertiaryContainer
                    GocharStatus.CHALLENGING -> jc.ashubhAccent to jc.ashubhContainer
                }
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("gochar_row_${res.planetId}")
                        .clickable(enabled = onPlanetClick != null) {
                            onPlanetClick?.invoke(
                                PlanetSheetContext(
                                    grahaId = res.planetId,
                                    rashiName = "${res.transitRashiName} (गोचर)",
                                    houseNumber = res.houseFromLagna,
                                    dms = res.transitDms,
                                    nakshatraLabel = "${res.transitNakshatra} (पाद ${toDevanagariDigits(res.transitPada)})",
                                    isRetrograde = res.isRetrograde,
                                ),
                            )
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = res.nameHindi + if (res.isRetrograde) " (व)" else "",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${res.transitRashiName} ${res.transitDms}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryBadge(
                                    label = res.status.labelHindi,
                                    textColor = sAccent,
                                    containerColor = sBg,
                                )
                                if (onPlanetClick != null) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = res.predictionText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
