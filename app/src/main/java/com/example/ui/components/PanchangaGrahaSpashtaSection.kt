package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CustomKundliChart
import com.example.data.KundliMakerEngine
import com.example.ui.theme.LocalJyotishColors

@Composable
fun PanchangaGrahaSpashtaSection(
    chart: CustomKundliChart,
    onPlanetClick: ((PlanetSheetContext) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val panchanga = chart.panchanga

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Ishtakaal, Bhayat, Bhabhog, Bhashesh & Dasha Balance
        if (panchanga != null) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("panchanga_ishtakaal_bhayat_card"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "इष्टकाल, भयात, भभोग एवं दशा शेष",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${panchanga.cityName} (${panchanga.utcOffsetLabel}) • सूर्योदय ${panchanga.approxSunriseText} | जन्म ${panchanga.birthTimeText}" +
                            if (panchanga.isBeforeSunrise) " (पूर्व सूर्योदय से गणना)" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PanchangaMetricTile(
                            label = "इष्टकाल",
                            value = panchanga.ishtakaal.formatCompact(),
                            subLabel = "घटी:पल:विपल",
                            modifier = Modifier.weight(1f),
                        )
                        PanchangaMetricTile(
                            label = "जन्म नक्षत्र",
                            value = panchanga.moonNakshatraName,
                            subLabel = "पाद ${toDevanagariDigits(panchanga.moonNakshatraPada)} • स्वामी ${panchanga.moonNakshatraLord}",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PanchangaMetricTile(
                            label = "भयात",
                            value = panchanga.bhayat.formatCompact(),
                            subLabel = "बीता मान",
                            modifier = Modifier.weight(1f),
                        )
                        PanchangaMetricTile(
                            label = "भभोग",
                            value = panchanga.bhabhog.formatCompact(),
                            subLabel = "कुल मान",
                            modifier = Modifier.weight(1f),
                        )
                        PanchangaMetricTile(
                            label = "भशेष",
                            value = panchanga.bhashesh.formatCompact(),
                            subLabel = "शेष मान",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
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
                            Text(
                                text = "विंशोत्तरी दशा शेष",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = panchanga.dashaBalanceLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        // Graha Spashta Table (Lagna + 9 Grahas)
        Surface(
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("graha_spashta_table"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "ग्रह स्पष्ट सारणी (लग्न एवं नवग्रह)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                if (onPlanetClick != null) {
                    Text(
                        text = "किसी भी ग्रह पर क्लिक करें — उस ग्रह का फल, रत्न व शांति उपाय खुलेंगे",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }

                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                            RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("ग्रह", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1.0f))
                    Text("राशि", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1.0f))
                    Text("स्पष्ट अंश", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1.35f))
                    Text("नक्षत्र / पाद", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1.55f))
                }

                // Lagna Row
                val lagnaDummy = com.example.data.PlanetPlacement("lagna", "लग्न", chart.lagnaRashiIndex, chart.lagnaDegree)
                val (lagnaNak, lagnaPada) = lagnaDummy.nakshatraAndPada()
                val lagnaRashi = KundliMakerEngine.rashiNames[chart.lagnaRashiIndex]
                val lagnaDms = lagnaDummy.formatDMS()
                SpashtaRow(
                    name = "लग्न",
                    rashi = lagnaRashi,
                    dms = lagnaDms,
                    nakPada = "$lagnaNak • पाद ${toDevanagariDigits(lagnaPada)}",
                    isHighlight = true,
                    isRetro = false,
                    testTag = "spashta_row_lagna",
                    onClick = onPlanetClick?.let { cb ->
                        {
                            cb(
                                PlanetSheetContext(
                                    grahaId = "lagna",
                                    rashiName = lagnaRashi,
                                    houseNumber = 1,
                                    dms = lagnaDms,
                                    nakshatraLabel = "$lagnaNak (पाद ${toDevanagariDigits(lagnaPada)})",
                                ),
                            )
                        }
                    },
                )

                // 9 Planet Rows
                chart.placements.forEach { planet ->
                    val (nak, pada) = planet.nakshatraAndPada()
                    val house = ((planet.rashiIndex - chart.lagnaRashiIndex + 12) % 12) + 1
                    val rashi = KundliMakerEngine.rashiNames[planet.rashiIndex]
                    val dms = planet.formatDMS()
                    val isRetro = planet.isRetrograde && planet.id !in listOf("rahu", "ketu")
                    SpashtaRow(
                        name = "${planet.nameHindi} (${toDevanagariDigits(house)})",
                        rashi = rashi,
                        dms = dms,
                        nakPada = "$nak • पाद ${toDevanagariDigits(pada)}",
                        isHighlight = planet.id == "mars",
                        isRetro = isRetro,
                        retroColor = jc.mishritAccent,
                        testTag = "spashta_row_${planet.id}",
                        onClick = onPlanetClick?.let { cb ->
                            {
                                cb(
                                    PlanetSheetContext(
                                        grahaId = planet.id,
                                        rashiName = rashi,
                                        houseNumber = house,
                                        dms = dms,
                                        nakshatraLabel = "$nak (पाद ${toDevanagariDigits(pada)})",
                                        isRetrograde = isRetro,
                                    ),
                                )
                            }
                        },
                    )
                }

                Text(
                    text = "सूत्र: १ घंटा = २.५ घटी | इष्टकाल = सूर्योदय से जन्म तक | भयात = नक्षत्र में बीता समय | भभोग = नक्षत्र कुल अवधि | भशेष = भभोग − भयात | (व) = वक्री ग्रह।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun PanchangaMetricTile(
    label: String,
    value: String,
    subLabel: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SpashtaRow(
    name: String,
    rashi: String,
    dms: String,
    nakPada: String,
    isHighlight: Boolean,
    isRetro: Boolean,
    retroColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.tertiary,
    testTag: String = "",
    onClick: (() -> Unit)? = null,
) {
    val labelColor = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (onClick != null) 48.dp else 0.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isHighlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
            )
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (isRetro) "$name (व)" else name,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isRetro) retroColor else labelColor,
            modifier = Modifier.weight(1.0f),
        )
        Text(
            text = rashi,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1.0f),
        )
        Text(
            text = dms,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1.35f),
        )
        Text(
            text = nakPada,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1.45f),
        )
        if (onClick != null) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "$name फल व उपाय",
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
