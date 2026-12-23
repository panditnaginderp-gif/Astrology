package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GrahaRemedyDashaData
import com.example.ui.theme.LocalJyotishColors

private enum class RemedyTab(val labelHindi: String) {
    SHANTI("ग्रह शांति व दान"),
    RATNA("रत्न धारण विधान"),
    MANTRA("वैदिक मंत्र अनुष्ठान"),
}

/**
 * Interactive classical remedies section covering Graha Shanti, Ratna Dharana,
 * and Vedic/Beej Mantra Anushthana for all 9 planets.
 */
@Composable
fun GrahaShantiRatnaMantraCard(
    onOpenFullArticle: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val ninePlanets = remember { GrahaRemedyDashaData.grahaProfiles.filter { it.id != "lagna" } }
    var selectedGrahaId by remember { mutableStateOf("sun") }
    var activeTab by remember { mutableStateOf(RemedyTab.SHANTI) }

    val profile = remember(selectedGrahaId) { GrahaRemedyDashaData.profileFor(selectedGrahaId) }
    val pColor = Color(profile.colorHex)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("graha_shanti_ratna_mantra_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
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
                        imageVector = Icons.Default.Spa,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "शास्त्रीय उपाय • शांति, रत्न एवं अनुष्ठान",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = "ग्रह शांति, रत्न धारण एवं वैदिक मंत्र",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "नवग्रह चुनकर दान, व्रत, रत्न नियम, जप संख्या और मूल वैदिक मंत्र देखें",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 9-Planet Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ninePlanets.forEach { g ->
                    val isSel = g.id == selectedGrahaId
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedGrahaId = g.id },
                        label = { Text(g.nameHindi) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("remedy_graha_chip_${g.id}"),
                    )
                }
            }

            // 3 Remedy Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RemedyTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        leadingIcon = {
                            Icon(
                                imageVector = when (tab) {
                                    RemedyTab.SHANTI -> Icons.Default.Spa
                                    RemedyTab.RATNA -> Icons.Default.Diamond
                                    RemedyTab.MANTRA -> Icons.Default.AutoAwesome
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text(tab.labelHindi) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                        modifier = Modifier.testTag("remedy_tab_${tab.name.lowercase()}"),
                    )
                }
            }

            // Animated Tab Content
            Crossfade(
                targetState = Triple(selectedGrahaId, activeTab, profile),
                animationSpec = tween(durationMillis = 250),
                label = "remedy_tab_content",
            ) { (_, tab, p) ->
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, pColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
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
                            Text(
                                text = "${p.nameHindi} (${p.sanskritName})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            CategoryBadge(
                                label = p.shantiDay,
                                textColor = MaterialTheme.colorScheme.tertiary,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                            )
                        }

                        when (tab) {
                            RemedyTab.SHANTI -> {
                                RemedyItemRow("आराध्य देव", p.shantiDeity)
                                RemedyItemRow("दान सामग्री", p.shantiCharity)
                                RemedyItemRow("व्रत एवं पूजा", p.shantiVrata)
                                RemedyItemRow("दैनिक आचरण व सेवा", p.shantiBehavior)
                            }

                            RemedyTab.RATNA -> {
                                RemedyItemRow("मुख्य रत्न", p.ratnaPrimary)
                                RemedyItemRow("उपरत्न विकल्प", p.ratnaSub)
                                RemedyItemRow("वजन / धातु", "${p.ratnaWeight} • ${p.ratnaMetal}")
                                RemedyItemRow("उँगली एवं मुहूर्त", "${p.ratnaFinger} • ${p.ratnaTime}")
                                Surface(
                                    color = jc.ashubhContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "आवश्यक सावधानी: ${p.ratnaCaution}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = jc.ashubhAccent,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }

                            RemedyTab.MANTRA -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = "वैदिक मंत्र",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = p.vedicMantra,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                RemedyItemRow("तांत्रिक / बीज मंत्र", p.beejMantra)
                                RemedyItemRow("शास्त्रीय जप संख्या", "${toDevanagariDigits(p.japaCount)} जप (मूल मान)")
                                RemedyItemRow("हवन समिधा", p.havanSamidha)
                                Text(
                                    text = p.anushthanaNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            if (onOpenFullArticle != null) {
                OutlinedButton(
                    onClick = onOpenFullArticle,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_graha_shanti_article_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ग्रह शांति, रत्न व मंत्र का पूरा अध्याय पढ़ें")
                }
            }
        }
    }
}

@Composable
private fun RemedyItemRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.tertiary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
