package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BalarishtaCheckItem
import com.example.data.BalarishtaData
import com.example.ui.theme.LocalJyotishColors

private enum class BalarishtaSectionTab(val label: String) {
    STEPS("६ चरण"),
    YOGAS("दोष व भंग"),
    ORGANS("अंग व ग्रह"),
    CHECKER("दोष परीक्षक"),
    REMEDIES("रक्षा उपाय"),
}

@Composable
fun BalarishtaGuideCard(
    onOpenFullArticle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(BalarishtaSectionTab.STEPS) }
    var selectedRisks by remember { mutableStateOf(setOf<String>()) }
    var selectedCancels by remember { mutableStateOf(setOf<String>()) }
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val cardAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "balarishta_card_fade",
    )
    val cardOffsetY by animateFloatAsState(
        targetValue = if (appeared) 0f else 16f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "balarishta_card_offset",
    )
    val jyotish = LocalJyotishColors.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = cardAlpha
                translationY = cardOffsetY
            },
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Title Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Default.ChildCare,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "शिशु स्वास्थ्य एवं बालारिष्ट अध्ययन केंद्र",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "६-चरणीय विधि, अंग-ग्रह संबंध, अरिष्ट भंग व रक्षात्मक उपाय",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Prominent Medical Priority Notice
            Surface(
                color = jyotish.ashubhContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, jyotish.ashubhAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = "चिकित्सा प्राथमिकता चेतावनी",
                        tint = jyotish.ashubhAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "चिकित्सा परामर्श सदैव सर्वोपरि",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = jyotish.ashubhAccent,
                        )
                        Text(
                            text = BalarishtaData.medicalDisclaimer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Sub-section Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BalarishtaSectionTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("balarishta_tab_${tab.name.lowercase()}"),
                    )
                }
            }

            // Active Tab Content with smooth fade-in transition
            Crossfade(
                targetState = activeTab,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                label = "balarishta_tab_crossfade",
            ) { tab ->
                when (tab) {
                    BalarishtaSectionTab.STEPS -> StepsTabContent()
                    BalarishtaSectionTab.YOGAS -> YogasAndCancellationsTabContent()
                    BalarishtaSectionTab.ORGANS -> OrgansTabContent()
                    BalarishtaSectionTab.CHECKER -> CheckerTabContent(
                        selectedRisks = selectedRisks,
                        selectedCancels = selectedCancels,
                        onToggleRisk = { id ->
                            selectedRisks = if (id in selectedRisks) selectedRisks - id else selectedRisks + id
                        },
                        onToggleCancel = { id ->
                            selectedCancels = if (id in selectedCancels) selectedCancels - id else selectedCancels + id
                        },
                    )
                    BalarishtaSectionTab.REMEDIES -> RemediesTabContent()
                }
            }

            // Full Article Button
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_balarishta_article")
                    .clickable(onClick = onOpenFullArticle),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "संपूर्ण बालारिष्ट एवं रक्षा उपाय लेख पढ़ें",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BalarishtaData.analysisSteps.forEach { step ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    ) {
                        Text(
                            text = toDevanagariDigits(step.number),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = step.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "मुख्य आधार: ${step.classicalFocus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrgansTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BalarishtaData.planetBodyParts.forEach { entry ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color(entry.accentHex), CircleShape),
                        )
                        Text(
                            text = entry.planet,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "• ${entry.bodyParts}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = entry.sensitivityNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "रक्षा उपाय: ${entry.remedyHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckerTabContent(
    selectedRisks: Set<String>,
    selectedCancels: Set<String>,
    onToggleRisk: (String) -> Unit,
    onToggleCancel: (String) -> Unit,
) {
    val jyotish = LocalJyotishColors.current
    val riskCount = selectedRisks.size
    val cancelCount = selectedCancels.size

    val summaryTitle: String
    val summaryDetail: String
    val summaryTint: Color
    val summaryBg: Color

    when {
        riskCount == 0 && cancelCount == 0 -> {
            summaryTitle = "अध्ययन हेतु बिंदु चुनें"
            summaryDetail = "कुंडली के बालारिष्ट योग और अरिष्ट भंग (शुभ संरक्षण) दोनों को चुनकर शास्त्रीय संतुलन समझें।"
            summaryTint = MaterialTheme.colorScheme.primary
            summaryBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        }
        cancelCount >= riskCount -> {
            summaryTitle = "प्रबल शुभ संरक्षण (अरिष्ट भंग संकेत)"
            summaryDetail = "चयनित बिंदुओं में ${toDevanagariDigits(cancelCount)} शुभ संरक्षण योग उपस्थित हैं। पारंपरिक मत से ये चुनौतियों को शांत करते हैं; नियमित स्वास्थ्य जाँच व स्वच्छ देखभाल जारी रखें।"
            summaryTint = jyotish.shubhAccent
            summaryBg = jyotish.shubhContainer.copy(alpha = 0.7f)
        }
        else -> {
            summaryTitle = "सजग देखभाल व आध्यात्मिक शांति उपयुक्त"
            summaryDetail = "शास्त्रीय रूप से ${toDevanagariDigits(riskCount)} चुनौतीपूर्ण एवं ${toDevanagariDigits(cancelCount)} रक्षात्मक बिंदु चयनित हैं। भय न करें — बाल रोग विशेषज्ञ की नियमित सलाह सर्वोपरि रखें और पारिवारिक शांति हेतु सात्विक प्रार्थना अपनाएँ।"
            summaryTint = jyotish.mishritAccent
            summaryBg = jyotish.mishritContainer.copy(alpha = 0.65f)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Balanced Evaluation Card
        Surface(
            color = summaryBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, summaryTint.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = summaryTint,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "$summaryTitle (केवल शास्त्रीय अध्ययन)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = summaryTint,
                    )
                }
                Text(
                    text = summaryDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Text(
            text = "१. पारंपरिक बालारिष्ट बिंदु (परीक्षण हेतु चुनें)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        BalarishtaData.riskIndicators.forEach { item ->
            CheckFactorRow(
                item = item,
                checked = item.id in selectedRisks,
                accentColor = jyotish.ashubhAccent,
                onClick = { onToggleRisk(item.id) },
            )
        }

        Text(
            text = "२. अरिष्ट भंग / शुभ संरक्षण बिंदु",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        BalarishtaData.cancellationIndicators.forEach { item ->
            CheckFactorRow(
                item = item,
                checked = item.id in selectedCancels,
                accentColor = jyotish.shubhAccent,
                onClick = { onToggleCancel(item.id) },
            )
        }
    }
}

@Composable
private fun CheckFactorRow(
    item: BalarishtaCheckItem,
    checked: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        color = if (checked) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (checked) 1.5.dp else 1.dp,
            color = if (checked) accentColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("balarishta_check_${item.id}")
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (checked) "चयनित" else "अचयनित",
                tint = if (checked) accentColor else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AnimatedVisibility(visible = checked) {
                    Text(
                        text = item.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RemediesTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Highlighted Mahamrityunjaya Mantra Card
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "सर्वोत्तम सुरक्षा प्रार्थना — महामृत्युंजय मंत्र",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = BalarishtaData.mahamrityunjayaMantra,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "परिवारजन शिशु के आरोग्य और मानसिक शांति की कामना हेतु श्रद्धापूर्वक पाठ करते हैं।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // All 9 planetary remedies
        BalarishtaData.protectiveRemedies.forEach { remedy ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = remedy.planet,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = remedy.mantra,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    Text(
                        text = remedy.practice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "दान: ${remedy.dayAndDonation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Practical Pediatric Care Checklist
        val jyotish = LocalJyotishColors.current
        Surface(
            color = jyotish.shubhContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, jyotish.shubhAccent.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "व्यावहारिक शिशु सुरक्षा व स्वास्थ्य जाँच-सूची",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = jyotish.shubhAccent,
                )
                BalarishtaData.practicalCareChecklist.forEach { line ->
                    Text(
                        text = "• $line",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun YogasAndCancellationsTabContent() {
    val jyotish = LocalJyotishColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BalarishtaData.namedYogasAndCancellations.forEach { yoga ->
            val accent = if (yoga.isCancellation) jyotish.shubhAccent else jyotish.ashubhAccent
            val bg = if (yoga.isCancellation) jyotish.shubhContainer.copy(alpha = 0.38f)
            else jyotish.ashubhContainer.copy(alpha = 0.35f)
            Surface(
                color = bg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = yoga.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (yoga.isCancellation) "अरिष्ट भंग" else "परीक्षण योग",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                        )
                    }
                    Text(
                        text = yoga.rule,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = yoga.outcomeNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
