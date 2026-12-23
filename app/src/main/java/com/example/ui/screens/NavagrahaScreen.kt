package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomKundliChart
import com.example.data.GrahaInfo
import com.example.data.GrahaNature
import com.example.data.KundliMakerEngine
import com.example.data.NocturneInteractiveData
import com.example.data.PhaladeshOption
import com.example.data.YogaAndGrahaData
import com.example.data.YogaCategory
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DrekkanaD3ChartCard
import com.example.ui.components.GrahaDetailBottomSheet
import com.example.ui.components.GrahaShantiRatnaMantraCard
import com.example.ui.components.NavagrahaMandalaCanvas
import com.example.ui.components.PlanetSheetContext
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.LocalJyotishColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NavagrahaScreen(
    grahas: List<GrahaInfo>,
    selectedMandalaGrahaId: String,
    simRashiKey: String,
    simAspectKey: String,
    simBalaKey: String,
    simDashaKey: String,
    onSelectMandalaGraha: (String) -> Unit,
    onSelectSimRashi: (String) -> Unit,
    onSelectSimAspect: (String) -> Unit,
    onSelectSimBala: (String) -> Unit,
    onSelectSimDasha: (String) -> Unit,
    onOpenChapter: (String) -> Unit,
    activeChart: CustomKundliChart = KundliMakerEngine.presetAriesManglik,
    modifier: Modifier = Modifier,
) {
    var natureFilter by remember { mutableStateOf<GrahaNature?>(null) }
    var activePlanetSheet by remember { mutableStateOf<PlanetSheetContext?>(null) }
    val filtered = remember(grahas, natureFilter) {
        if (natureFilter == null) grahas else grahas.filter { it.nature == natureFilter }
    }

    val activeGraha = remember(grahas, selectedMandalaGrahaId) {
        grahas.find { it.id == selectedMandalaGrahaId } ?: grahas.first()
    }
    val activeMeta = remember(activeGraha.id) {
        NocturneInteractiveData.mandalaPlanets[activeGraha.id]
    }
    val evaluation = remember(simRashiKey, simAspectKey, simBalaKey, simDashaKey) {
        NocturneInteractiveData.evaluatePhaladesh(simRashiKey, simAspectKey, simBalaKey, simDashaKey)
    }

    val jc = LocalJyotishColors.current
    val strings = com.example.data.LocalAppStrings.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1080.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "navagraha_hero") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_navagraha_wheel),
                            contentDescription = "नवग्रह चक्र एवं खगोलीय कक्षाएँ",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x550A101D), Color(0xE60A101D)),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text(
                                text = strings.grahaHeroTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF2ECE1),
                            )
                            Text(
                                text = strings.grahaHeroSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF9BA8BF),
                            )
                        }
                    }
                }
            }

            // Interactive Navagraha Mandala Card (from attached Nocturne HTML)
            item(key = "mandala_lab") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "नवग्रह आकाशीय विन्यास",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "ग्रह पर स्पर्श करें",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }

                        NavagrahaMandalaCanvas(
                            grahas = grahas,
                            selectedGrahaId = activeGraha.id,
                            onSelectGraha = onSelectMandalaGraha,
                            modifier = Modifier.widthIn(max = 290.dp),
                        )

                        // Quick 3x3 Planet Chip Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            grahas.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    rowItems.forEach { g ->
                                        val isSel = g.id == activeGraha.id
                                        Surface(
                                            color = if (isSel) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainerLow,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(
                                                width = if (isSel) 1.5.dp else 1.dp,
                                                color = if (isSel) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant,
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("mandala_chip_${g.id}")
                                                .clickable { onSelectMandalaGraha(g.id) },
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 6.dp),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                            ) {
                                                Text(
                                                    text = g.name,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Observation well for selected planet
                        val (natText, natBg) = when (activeGraha.nature) {
                            GrahaNature.SHUBH -> jc.shubhAccent to jc.shubhContainer
                            GrahaNature.PAP -> jc.ashubhAccent to jc.ashubhContainer
                            GrahaNature.VARIABLE -> jc.mishritAccent to jc.mishritContainer
                        }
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = activeGraha.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    CategoryBadge(
                                        label = activeGraha.nature.labelHindi,
                                        textColor = natText,
                                        containerColor = natBg,
                                    )
                                }
                                Text(
                                    text = "प्रमुख कारकत्व: ${activeGraha.significations.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = activeMeta?.classicalNote ?: activeGraha.natureNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                androidx.compose.material3.OutlinedButton(
                                    onClick = { activePlanetSheet = PlanetSheetContext(grahaId = activeGraha.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("mandala_open_remedy_sheet"),
                                ) {
                                    Text("${activeGraha.name} का विस्तृत फल, रत्न व मंत्र उपाय देखें")
                                }
                            }
                        }
                    }
                }
            }

            // Interactive D-3 (Drekkana) Chart & Exact House-Cusp Distribution
            item(key = "d3_drekkana_chart_card") {
                DrekkanaD3ChartCard(
                    chart = activeChart,
                    selectedGrahaId = activeGraha.id,
                    onSelectGraha = onSelectMandalaGraha,
                )
            }

            // Dedicated Classical Remedies Section: Graha Shanti, Ratna Dharana & Vedic Mantra Anushthana
            item(key = "shanti_ratna_mantra_header") {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeaderRow(
                    title = "ग्रह शांति, रत्न धारण एवं वैदिक मंत्र",
                    subtitle = "शास्त्रीय दान, व्रत, रत्न नियम व मंत्र अनुष्ठान विधि",
                )
            }

            item(key = "shanti_ratna_mantra_card") {
                GrahaShantiRatnaMantraCard(
                    onOpenFullArticle = { onOpenChapter("sp_graha_shanti_ratna_mantra") },
                )
            }

            // Interactive Phaladesh Strength & Dasha-Gochara Evaluator (Chapters 6 & 7)
            item(key = "phaladesh_header") {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeaderRow(
                    title = "फलादेश समन्वय परीक्षक",
                    subtitle = "अध्याय ६ व ७ — बल, दृष्टि और दशा का संयुक्त प्रभाव जाँचें",
                )
            }

            item(key = "phaladesh_evaluator") {
                val (evalAccent, evalBg) = when (evaluation.kind) {
                    YogaCategory.SHUBH -> jc.shubhAccent to jc.shubhContainer
                    YogaCategory.MISHRIT -> jc.mishritAccent to jc.mishritContainer
                    YogaCategory.ASHUBH -> jc.ashubhAccent to jc.ashubhContainer
                }
                val animFraction by animateFloatAsState(
                    targetValue = evaluation.scorePercent / 100f,
                    animationSpec = tween(durationMillis = 360),
                    label = "phaladesh_meter",
                )
                val animColor by animateColorAsState(
                    targetValue = evalAccent,
                    animationSpec = tween(durationMillis = 280),
                    label = "phaladesh_color",
                )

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
                        PhaladeshOptionRow(
                            label = "१. राशि बल",
                            options = NocturneInteractiveData.rashiStrengthOptions,
                            selectedKey = simRashiKey,
                            onSelect = onSelectSimRashi,
                        )
                        PhaladeshOptionRow(
                            label = "२. दृष्टि एवं युति",
                            options = NocturneInteractiveData.aspectOptions,
                            selectedKey = simAspectKey,
                            onSelect = onSelectSimAspect,
                        )
                        PhaladeshOptionRow(
                            label = "३. षड्बल व अवस्था",
                            options = NocturneInteractiveData.balaOptions,
                            selectedKey = simBalaKey,
                            onSelect = onSelectSimBala,
                        )
                        PhaladeshOptionRow(
                            label = "४. दशा एवं गोचर",
                            options = NocturneInteractiveData.dashaOptions,
                            selectedKey = simDashaKey,
                            onSelect = onSelectSimDasha,
                        )

                        // Observation Well Output
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, evalAccent.copy(alpha = 0.45f)),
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
                                    CategoryBadge(
                                        label = evaluation.statusBadge,
                                        textColor = evalAccent,
                                        containerColor = evalBg,
                                    )
                                    Text(
                                        text = evaluation.scoreLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                                Text(
                                    text = evaluation.headline,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animFraction.coerceIn(0.05f, 1f))
                                            .fillMaxHeight()
                                            .background(animColor, RoundedCornerShape(99.dp)),
                                    )
                                }
                                Text(
                                    text = evaluation.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "list_header") {
                SectionHeaderRow(
                    title = "नवग्रह विस्तृत सूची",
                    subtitle = "कारकत्व और पारंपरिक उपाय",
                )
            }

            item(key = "nature_filters") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = natureFilter == null,
                        onClick = { natureFilter = null },
                        label = { Text("सभी नवग्रह (९)") },
                        modifier = Modifier.testTag("graha_filter_all"),
                    )
                    GrahaNature.entries.forEach { nat ->
                        FilterChip(
                            selected = natureFilter == nat,
                            onClick = { natureFilter = if (natureFilter == nat) null else nat },
                            label = { Text(nat.labelHindi) },
                            modifier = Modifier.testTag("graha_filter_${nat.name.lowercase()}"),
                        )
                    }
                }
            }

            items(items = filtered, key = { it.id }) { graha ->
                GrahaCard(
                    graha = graha,
                    onClick = { activePlanetSheet = PlanetSheetContext(grahaId = graha.id) },
                )
            }

            // Strength Pillars Section (Chapter 6)
            item(key = "strength_header") {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeaderRow(
                    title = "ग्रह बल के पाँच आधार",
                    subtitle = "षष्ठ अध्याय से सार संकलन",
                )
            }

            item(key = "strength_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        YogaAndGrahaData.strengthPillars.forEach { pillar ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                ) {
                                    Text(
                                        text = pillar.number,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = pillar.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = pillar.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Balanced Remedy & Gemstone Caution (Chapter 8)
            item(key = "gemstone_caution") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "रत्न धारण चेतावनी एवं वैज्ञानिक दृष्टिकोण",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "पुखराज, हीरा, मोती और गोमेद जैसे रत्न केवल स्वाभाविक कारकत्व के आधार पर धारण न करें। लग्न, भावाधिपत्य, स्थिति और बल की जाँच आवश्यक है। इन पारंपरिक उपायों से ज्योतिषीय फल निश्चित रूप से बदलते हैं, इसका आधुनिक वैज्ञानिक प्रमाण उपलब्ध नहीं है।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    val sheetCtx = activePlanetSheet
    if (sheetCtx != null) {
        GrahaDetailBottomSheet(
            sheetContext = sheetCtx,
            onDismiss = { activePlanetSheet = null },
        )
    }
}

@Composable
private fun PhaladeshOptionRow(
    label: String,
    options: List<PhaladeshOption>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { opt ->
                val isSel = opt.key == selectedKey
                FilterChip(
                    selected = isSel,
                    onClick = { onSelect(opt.key) },
                    label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("phaladesh_${opt.key}"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrahaCard(
    graha: GrahaInfo,
    onClick: () -> Unit,
) {
    val jc = LocalJyotishColors.current
    val (natureText, natureBg) = when (graha.nature) {
        GrahaNature.SHUBH -> jc.shubhAccent to jc.shubhContainer
        GrahaNature.PAP -> jc.ashubhAccent to jc.ashubhContainer
        GrahaNature.VARIABLE -> jc.mishritAccent to jc.mishritContainer
    }
    val planetColor = Color(graha.colorHex)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("graha_card_${graha.id}")
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(planetColor.copy(alpha = 0.92f), planetColor.copy(alpha = 0.62f)),
                            ),
                            CircleShape,
                        ),
                ) {
                    Text(
                        text = graha.shortSymbol,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = graha.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        CategoryBadge(
                            label = graha.nature.labelHindi,
                            textColor = natureText,
                            containerColor = natureBg,
                        )
                    }
                    Text(
                        text = graha.sanskritQuality,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                graha.significations.forEach { sig ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = sig,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (graha.remedy != null) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "पारंपरिक उपाय: ${graha.remedy}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
