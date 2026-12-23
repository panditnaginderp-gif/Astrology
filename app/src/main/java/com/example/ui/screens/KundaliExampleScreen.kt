package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CustomKundliChart
import com.example.data.ManglikAnalysis
import com.example.data.NocturneInteractiveData
import com.example.data.SavedKundliEntity
import com.example.data.WorldCity
import com.example.data.YogaAndGrahaData
import com.example.data.YogaCategory
import com.example.ui.KundaliExplorerResult
import com.example.ui.components.AdaptiveKundaliChart
import com.example.ui.components.CategoryBadge
import com.example.ui.components.KundaliChartStyle
import com.example.ui.components.KundaliMilanCard
import com.example.ui.components.KundliMakerManglikCard
import com.example.ui.components.NorthIndianKundaliChart
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.toDevanagariDigits
import com.example.ui.components.yogaCategoryColors
import com.example.ui.theme.LocalJyotishColors

@Composable
fun KundaliExampleScreen(
    selectedPresetId: String,
    selectedHouse: Int,
    showKaalsarpAxis: Boolean,
    explorerMoonHouse: Int,
    explorerGuruHouse: Int,
    explorerResult: KundaliExplorerResult,
    onSelectPreset: (String) -> Unit,
    onSelectHouse: (Int) -> Unit,
    onToggleKaalsarpAxis: (Boolean) -> Unit,
    onSelectExplorerMoon: (Int) -> Unit,
    onSelectExplorerGuru: (Int) -> Unit,
    onOpenChapter: (String) -> Unit,
    onOpenConsult: () -> Unit = {},
    onOpenAiChat: () -> Unit = {},
    onOpenMilan: () -> Unit = {},
    onOpenMuhurat: () -> Unit = {},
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
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    var showResearchGuide by remember { mutableStateOf(false) }
    var labChartStyle by remember { mutableStateOf(KundaliChartStyle.NORTH_INDIAN) }
    val strings = com.example.data.LocalAppStrings.current

    val activePreset = remember(selectedPresetId) {
        NocturneInteractiveData.kundaliPresets.find { it.id == selectedPresetId }
            ?: NocturneInteractiveData.kundaliPresets.first()
    }
    val (presetAccent, presetContainer) = yogaCategoryColors(activePreset.category)

    val displayedPlanets = remember(activePreset, showKaalsarpAxis) {
        val base = activePreset.housePlanets.mapValues { it.value.toMutableList() }.toMutableMap()
        if (showKaalsarpAxis) {
            base.getOrPut(3) { mutableListOf() }.add("राहु")
            base.getOrPut(9) { mutableListOf() }.add("केतु")
        }
        base.mapValues { it.value.toList() }
    }

    val selectedHouseInfo = remember(selectedHouse) {
        YogaAndGrahaData.dhanuLagnaHouses.first { it.houseNumber == selectedHouse }
    }

    val explorerPlanets = remember(explorerMoonHouse, explorerGuruHouse) {
        val map = mutableMapOf<Int, MutableList<String>>()
        map.getOrPut(explorerGuruHouse) { mutableListOf() }.add("गुरु")
        map.getOrPut(explorerMoonHouse) { mutableListOf() }.add("चंद्रमा")
        map.mapValues { it.value.toList() }
    }

    val (expAccent, expContainer) = when (explorerResult.kind) {
        YogaCategory.SHUBH -> jc.shubhAccent to jc.shubhContainer
        YogaCategory.MISHRIT -> jc.mishritAccent to jc.mishritContainer
        YogaCategory.ASHUBH -> jc.ashubhAccent to jc.ashubhContainer
        null -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.tertiaryContainer
    }

    val kundliMakerBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeaderRow(
                title = "कुंडली निर्माण एवं मांगलिक दोष विश्लेषक",
                subtitle = "जन्म विवरण या सीधे ग्रह बैठाकर लग्न, चंद्र व शुक्र कुंडली से मांगलिक भंग व उपाय देखें",
            )
            KundliMakerManglikCard(
                onChartUpdated = onChartUpdated,
                savedKundlis = savedKundlis,
                onSaveKundli = onSaveKundli,
                onDeleteSavedKundli = onDeleteSavedKundli,
            )
        }
    }

    val quickShortcutsBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_ai_chat_from_kundli_card")
                    .clickable(onClick = onOpenAiChat),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "वैदिक AI ज्योतिष सहायक",
                        tint = jc.goldAccent,
                        modifier = Modifier.size(28.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "वैदिक AI ज्योतिष चैट सहायक",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "इस कुंडली पर करियर, विवाह, धन, दशा या उपाय से जुड़े प्रश्न पूछें",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("kundli_shortcut_milan")
                        .clickable(onClick = onOpenMilan),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "गुण मिलान",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "गुण मिलान",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, jc.shubhAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("kundli_shortcut_consult")
                        .clickable(onClick = onOpenConsult),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "परामर्श",
                            tint = jc.shubhAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "परामर्श लें",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, jc.goldAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("kundli_shortcut_muhurat")
                    .clickable(onClick = onOpenMuhurat),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.EventAvailable,
                        contentDescription = "शुभ मुहूर्त खोजक",
                        tint = jc.goldAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "शुभ मुहूर्त खोजक (पंचांग आधारित)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "विवाह, गृह प्रवेश, उपनयन, शिलान्यास, वाहन खरीद एवं नामकरण",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isDesktopSplit = maxWidth >= 960.dp

        val secondaryPane: @Composable (Modifier) -> Unit = { paneMod ->
            LazyColumn(
                modifier = paneMod,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!isDesktopSplit) {
                    item(key = "kundli_maker_section") { kundliMakerBlock() }
                }
                item(key = "kundli_quick_ai_milan_strip") { quickShortcutsBlock() }


            // Interactive 12-House Kundali Preset Lab
            item(key = "example_header") {
                SectionHeaderRow(
                    title = strings.chartLabTitle,
                    subtitle = strings.chartLabSubtitle,
                )
            }

            item(key = "preset_selector") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NocturneInteractiveData.kundaliPresets.forEach { preset ->
                        val isSel = preset.id == activePreset.id
                        val (pAccent, pContainer) = yogaCategoryColors(preset.category)
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectPreset(preset.id) },
                            label = { Text(preset.buttonLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = pContainer,
                                selectedLabelColor = pAccent,
                            ),
                            modifier = Modifier.testTag("kundali_preset_${preset.id}"),
                        )
                    }
                }
            }

            // Main Kundali Lab Card
            item(key = "kundali_lab_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = activePreset.lagnaLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f),
                            )
                            CategoryBadge(
                                label = activePreset.category.labelHindi,
                                textColor = presetAccent,
                                containerColor = presetContainer,
                            )
                        }

                        AdaptiveKundaliChart(
                            style = labChartStyle,
                            onStyleChange = { labChartStyle = it },
                            lagnaRashiNumber = activePreset.lagnaRashiNumber,
                            housePlanets = displayedPlanets,
                            primaryHighlights = activePreset.activeHouses,
                            secondaryHighlights = if (showKaalsarpAxis) {
                                activePreset.secondaryHouses + setOf(3, 9)
                            } else {
                                activePreset.secondaryHouses
                            },
                            selectedHouse = selectedHouse,
                            axisPair = if (showKaalsarpAxis) 3 to 9 else activePreset.axisPair,
                            axisColor = if (showKaalsarpAxis) jc.ashubhAccent else presetAccent,
                            centerTitle = activePreset.buttonLabel.take(14),
                            onHouseClick = onSelectHouse,
                            contentDesc = activePreset.title,
                        )

                        // Active Preset Thesis Description
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = activePreset.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = activePreset.rule,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = activePreset.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Caution callout from Nocturne artifact
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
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
                                    text = activePreset.caution,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        // Selected House Inspector
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = selectedHouseInfo.bhavaTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                    Text(
                                        text = "राशि: ${selectedHouseInfo.rashiName} (${toDevanagariDigits(selectedHouseInfo.rashiNumber)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                val housePlanetsList = displayedPlanets[selectedHouse].orEmpty()
                                Text(
                                    text = if (housePlanetsList.isNotEmpty()) {
                                        "इस स्थिति में: ${housePlanetsList.joinToString(", ")}"
                                    } else {
                                        selectedHouseInfo.note
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        // Kaalsarp Axis Overlay Toggle
                        Surface(
                            color = if (showKaalsarpAxis) jc.ashubhContainer.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "कालसर्प अक्ष (राहु–केतु) दर्शाएँ",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "प्रचलित धारणा बनाम शास्त्रीय विवेचन",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = showKaalsarpAxis,
                                    onCheckedChange = onToggleKaalsarpAxis,
                                    modifier = Modifier.testTag("kaalsarp_axis_toggle"),
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Guru-Chandra Yoga Rule Explorer
            item(key = "explorer_header") {
                SectionHeaderRow(
                    title = "गुरु–चंद्र योग नियम परीक्षक",
                    subtitle = "अध्याय ३ एवं ५ — भाव चुनकर गजकेसरी अथवा शकट संबंध जाँचें",
                )
            }

            item(key = "explorer_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "गुरु का भाव चुनें: ${toDevanagariDigits(explorerGuruHouse)}वाँ भाव",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                (1..12).forEach { house ->
                                    FilterChip(
                                        selected = explorerGuruHouse == house,
                                        onClick = { onSelectExplorerGuru(house) },
                                        label = { Text(toDevanagariDigits(house)) },
                                        modifier = Modifier.testTag("guru_house_$house"),
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "चंद्रमा का भाव चुनें: ${toDevanagariDigits(explorerMoonHouse)}वाँ भाव",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                (1..12).forEach { house ->
                                    FilterChip(
                                        selected = explorerMoonHouse == house,
                                        onClick = { onSelectExplorerMoon(house) },
                                        label = { Text(toDevanagariDigits(house)) },
                                        modifier = Modifier.testTag("moon_house_$house"),
                                    )
                                }
                            }
                        }

                        Surface(
                            color = expContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, expAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NorthIndianKundaliChart(
                                    lagnaRashiNumber = 9,
                                    housePlanets = explorerPlanets,
                                    primaryHighlights = setOf(explorerGuruHouse, explorerMoonHouse),
                                    axisPair = if (explorerGuruHouse != explorerMoonHouse) explorerGuruHouse to explorerMoonHouse else null,
                                    axisColor = expAccent,
                                    compact = true,
                                    modifier = Modifier.size(92.dp),
                                    contentDesc = "गुरु और चंद्रमा की चुनी हुई स्थिति",
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    CategoryBadge(
                                        label = explorerResult.badge,
                                        textColor = expAccent,
                                        containerColor = expContainer,
                                    )
                                    Text(
                                        text = explorerResult.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = explorerResult.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                        Text(
                            text = explorerResult.caution,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Interactive Ashtakoota Guna Milan (Kundali Milan) Section
            item(key = "kundali_milan_header") {
                SectionHeaderRow(
                    title = "कुंडली मिलान (अष्टकूट गुण मिलान)",
                    subtitle = "वर–वधू के ३६ गुण, नाड़ी दोष, भकूट दोष एवं शास्त्रीय परिहार",
                )
            }

            item(key = "kundali_milan_card") {
                KundaliMilanCard(
                    onOpenFullArticle = { onOpenChapter("sp_kundali_milan") },
                    onOpenConsult = onOpenConsult,
                )
            }

            // Classical Texts List (Chapter 10)
            item(key = "books_header") {
                SectionHeaderRow(
                    title = "प्रमुख शास्त्रीय ग्रंथ",
                    subtitle = "दशम अध्याय — आधारभूत होरा ग्रंथ",
                )
            }

            items(items = YogaAndGrahaData.classicalTexts, key = { it.title }) { text ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = text.orderLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                            Text(
                                text = text.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (!text.author.isNullOrBlank()) {
                                Text(
                                    text = "रचयिता: ${text.author}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = text.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Expandable Research Method Note (from Nocturne HTML)
            item(key = "research_guide") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("research_guide_toggle")
                        .clickable { showResearchGuide = !showResearchGuide },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "शास्त्रीय ग्रंथ अध्ययन हेतु शोध विधि",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                imageVector = if (showResearchGuide) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (showResearchGuide) "बंद करें" else "खोलें",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        AnimatedVisibility(visible = showResearchGuide) {
                            Text(
                                text = "इन चारों प्रमुख ग्रंथों का अध्ययन करते समय केवल किसी प्रचलित आधुनिक परिभाषा को प्राचीन ग्रंथों का सिद्धांत नहीं मान लेना चाहिए। प्रामाणिक निष्कर्ष के लिए मूल संस्कृत श्लोक, अध्याय, श्लोक संख्या तथा उपलब्ध पाठांतरों का मिलान करना आवश्यक है।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }

            // Conclusion Thesis Anchor
            item(key = "conclusion_thesis") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "उपसंहार · समन्वित फलादेश का मूल मंत्र",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "भारतीय ज्योतिष में योग केवल ग्रहों का सामान्य संयोजन नहीं है, बल्कि यह ग्रहों, भावों, राशियों और उनके पारस्परिक संबंधों का एक व्यवस्थित विज्ञान है। प्रत्येक ग्रह और प्रत्येक भाव का स्वतंत्र परीक्षण करने के बाद ही सभी योगों का समन्वित विश्लेषण करना चाहिए।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            item(key = "chart_consult_cta") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chart_consult_cta")
                        .clickable(onClick = onOpenConsult),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "पं. नागिंदर शर्मा से विस्तृत परामर्श",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "अपनी कुंडली, दशा व गोचर के लिए कॉल या WhatsApp बुकिंग करें",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onOpenConsult,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("chart_open_consult_button"),
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("परामर्श")
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
            }
        }

        if (isDesktopSplit) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1320.dp),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1.06f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(key = "desktop_left_kundli_maker") {
                        kundliMakerBlock()
                    }
                }
                secondaryPane(
                    Modifier
                        .weight(0.94f)
                        .fillMaxHeight(),
                )
            }
        } else {
            secondaryPane(
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
            )
        }
    }
}
