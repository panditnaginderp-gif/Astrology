package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AshtakootaMilanCalculator
import com.example.data.CustomKundliChart
import com.example.data.DualChartMilanResult
import com.example.data.ManglikAnalysis
import com.example.data.ManglikSeverity
import com.example.data.MutualManglikStatus
import com.example.ui.theme.LocalJyotishColors

@Composable
fun DualChartComparisonSection(
    dualResult: DualChartMilanResult,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val brideMarsHouse = dualResult.brideManglik.marsHouseFromLagna
    val groomMarsHouse = dualResult.groomManglik.marsHouseFromLagna

    val brideName = dualResult.brideChart.personName.ifBlank { "वधू (Bride)" }
    val groomName = dualResult.groomChart.personName.ifBlank { "वर (Groom)" }

    val brideMoonNak = AshtakootaMilanCalculator.all27Nakshatras[dualResult.brideMoonNakIdx].nameHindi
    val groomMoonNak = AshtakootaMilanCalculator.all27Nakshatras[dualResult.groomMoonNakIdx].nameHindi

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "दोनों जन्म कुंडलियों का तुलनात्मक विश्लेषण",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sideBySide = maxWidth >= 300.dp
            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PartnerMiniChartCard(
                        roleTitle = "वधू · $brideName",
                        chart = dualResult.brideChart,
                        moonRashiName = AshtakootaMilanCalculator.rashiNames[dualResult.brideMoonRashiIdx],
                        moonNakLabel = "$brideMoonNak (पाद ${toDevanagariDigits(dualResult.brideMoonPada)})",
                        manglik = dualResult.brideManglik,
                        highlightHouse = brideMarsHouse,
                        accentColor = MaterialTheme.colorScheme.primary,
                        tag = "milan_bride_chart_card",
                        modifier = Modifier.weight(1f),
                    )
                    PartnerMiniChartCard(
                        roleTitle = "वर · $groomName",
                        chart = dualResult.groomChart,
                        moonRashiName = AshtakootaMilanCalculator.rashiNames[dualResult.groomMoonRashiIdx],
                        moonNakLabel = "$groomMoonNak (पाद ${toDevanagariDigits(dualResult.groomMoonPada)})",
                        manglik = dualResult.groomManglik,
                        highlightHouse = groomMarsHouse,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        tag = "milan_groom_chart_card",
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PartnerMiniChartCard(
                        roleTitle = "वधू · $brideName",
                        chart = dualResult.brideChart,
                        moonRashiName = AshtakootaMilanCalculator.rashiNames[dualResult.brideMoonRashiIdx],
                        moonNakLabel = "$brideMoonNak (पाद ${toDevanagariDigits(dualResult.brideMoonPada)})",
                        manglik = dualResult.brideManglik,
                        highlightHouse = brideMarsHouse,
                        accentColor = MaterialTheme.colorScheme.primary,
                        tag = "milan_bride_chart_card",
                    )
                    PartnerMiniChartCard(
                        roleTitle = "वर · $groomName",
                        chart = dualResult.groomChart,
                        moonRashiName = AshtakootaMilanCalculator.rashiNames[dualResult.groomMoonRashiIdx],
                        moonNakLabel = "$groomMoonNak (पाद ${toDevanagariDigits(dualResult.groomMoonPada)})",
                        manglik = dualResult.groomManglik,
                        highlightHouse = groomMarsHouse,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        tag = "milan_groom_chart_card",
                    )
                }
            }
        }

        // Mutual Manglik Dosha Cross-Comparison Card
        val (mAccent, mContainer) = when (dualResult.mutualManglikStatus) {
            MutualManglikStatus.BOTH_CLEAR -> jc.shubhAccent to jc.shubhContainer
            MutualManglikStatus.MUTUAL_CANCELLED -> jc.shubhAccent to jc.shubhContainer
            MutualManglikStatus.ONE_CANCELLED -> jc.mishritAccent to jc.mishritContainer
            MutualManglikStatus.NEEDS_REVIEW -> jc.ashubhAccent to jc.ashubhContainer
        }

        Surface(
            color = mContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, mAccent.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("milan_manglik_comparison_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = mAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "परस्पर मांगलिक दोष मिलान",
                            style = MaterialTheme.typography.labelLarge,
                            color = mAccent,
                        )
                        Text(
                            text = dualResult.mutualManglikStatus.labelHindi,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ManglikSidePill(
                        side = "वधू मंगल",
                        severity = dualResult.brideManglik.severity,
                        house = brideMarsHouse,
                        modifier = Modifier.weight(1f),
                    )
                    ManglikSidePill(
                        side = "वर मंगल",
                        severity = dualResult.groomManglik.severity,
                        house = groomMarsHouse,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = dualResult.mutualManglikNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Navamsa (D-9) Lagna Compatibility Card
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("milan_navamsa_card"),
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
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = jc.goldAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "नवमांश (D-9) लग्न सामंजस्य",
                        style = MaterialTheme.typography.labelLarge,
                        color = jc.goldAccent,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "वधू D-9 लग्न: ${dualResult.brideD9LagnaName}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "वर D-9 लग्न: ${dualResult.groomD9LagnaName}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = dualResult.navamsaNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PartnerMiniChartCard(
    roleTitle: String,
    chart: CustomKundliChart,
    moonRashiName: String,
    moonNakLabel: String,
    manglik: ManglikAnalysis,
    highlightHouse: Int,
    accentColor: Color,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val lagnaName = AshtakootaMilanCalculator.rashiNames[chart.lagnaRashiIndex]
    val (mBadgeColor, mBadgeBg) = when (manglik.severity) {
        ManglikSeverity.NONE -> jc.shubhAccent to jc.shubhContainer
        ManglikSeverity.CANCELLED -> jc.shubhAccent to jc.shubhContainer
        ManglikSeverity.PARTIAL -> jc.mishritAccent to jc.mishritContainer
        ManglikSeverity.FULL, ManglikSeverity.DOUBLE_TRIPLE -> jc.ashubhAccent to jc.ashubhContainer
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        modifier = modifier.testTag(tag),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = roleTitle,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            NorthIndianKundaliChart(
                lagnaRashiNumber = chart.lagnaRashiIndex + 1,
                housePlanets = chart.housePlanetsMap(),
                primaryHighlights = setOf(highlightHouse),
                compact = true,
                showHouseNumbers = false,
                contentDesc = "$roleTitle लग्न कुंडली चक्र",
                modifier = Modifier.fillMaxWidth(),
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "लग्न: $lagnaName • राशि: $moonRashiName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "नक्षत्र: $moonNakLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            CategoryBadge(
                label = manglik.severity.labelHindi,
                textColor = mBadgeColor,
                containerColor = mBadgeBg,
            )
        }
    }
}

@Composable
private fun ManglikSidePill(
    side: String,
    severity: ManglikSeverity,
    house: Int,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val color = when (severity) {
        ManglikSeverity.NONE, ManglikSeverity.CANCELLED -> jc.shubhAccent
        ManglikSeverity.PARTIAL -> jc.mishritAccent
        ManglikSeverity.FULL, ManglikSeverity.DOUBLE_TRIPLE -> jc.ashubhAccent
    }
    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = "$side (${toDevanagariDigits(house)}वें भाव में)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = severity.labelHindi,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun MilanShareAndConsultActions(
    onShare: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onOpenConsult: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onShare,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("milan_share_report_button"),
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("रिपोर्ट साझा करें", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = onSendWhatsApp,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = jc.shubhAccent,
                    contentColor = Color(0xFF062115),
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("milan_whatsapp_button"),
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("WhatsApp भेजें", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (onOpenConsult != null) {
            Button(
                onClick = onOpenConsult,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("milan_consult_pandit_button"),
            ) {
                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("पं. नागिंदर शर्मा से मिलान परामर्श लें", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
