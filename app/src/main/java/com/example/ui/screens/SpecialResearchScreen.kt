package com.example.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Chapter
import com.example.data.DivisionalChartCalculator
import com.example.data.LocalAppStrings
import com.example.data.UserReadingPrefs
import com.example.ui.components.BalarishtaGuideCard
import com.example.ui.components.GrahaDetailBottomSheet
import com.example.ui.components.GrahaShantiRatnaMantraCard
import com.example.ui.components.NakshatraTreesCard
import com.example.ui.components.PlanetSheetContext
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.VimshottariDashaSection
import com.example.ui.components.toDevanagariDigits
import com.example.ui.theme.LocalJyotishColors

private enum class ResearchTopicFilter(val label: String, val ids: Set<String>?) {
    ALL("सभी", null),
    REMEDY_DASHA("दशा व उपाय (२)", setOf("sp_graha_shanti_ratna_mantra", "sp_vimshottari_dasha")),
    DIVISIONAL("वर्ग चार्ट (७)", setOf("sp_d30", "sp_d27", "sp_d20", "sp_d18", "sp_d17", "sp_d13", "sp_d10")),
    BHAVAS(
        "भाव अध्ययन (१६)",
        setOf(
            "sp_bhava1_lagna", "sp_lagna_edu", "sp_bhava2", "sp_bhava3", "sp_bhava3_mahatta",
            "sp_bhava4", "sp_bhava5", "sp_bhava6", "sp_bhava7", "sp_bhava7_mahatta",
            "sp_bhavat_bhavam_anand", "sp_bhava8", "sp_ashtam_ayur",
            "sp_bhava9", "sp_bhava10", "sp_bhava11",
        ),
    ),
    CAREER_VIDESH("आजीविका, विदेश व योग (५)", setOf("sp_career", "sp_d10_career", "sp_videsh", "sp_drishti", "sp_parivartan_rajyoga")),
    NAKSHATRA_FAMILY(
        "नक्षत्र, वास्तु व मिलान (८)",
        setOf("sp_nakshatra", "sp_santan", "sp_balarishta", "sp_nakshatra_trees", "sp_ayur", "sp_vastu_trees", "sp_kundali_milan", "sp_kalpurush_vastupurush"),
    ),
}

@Composable
fun SpecialResearchScreen(
    articles: List<Chapter>,
    readingPrefs: UserReadingPrefs,
    onOpenChapter: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var topicFilter by remember { mutableStateOf(ResearchTopicFilter.ALL) }
    var selectedRashiIdx by remember { mutableIntStateOf(0) } // Mesha
    var degreeValue by remember { mutableFloatStateOf(10f) }
    var activePlanetSheet by remember { mutableStateOf<PlanetSheetContext?>(null) }

    val filteredArticles = remember(articles, topicFilter) {
        val ids = topicFilter.ids
        if (ids == null) articles else articles.filter { it.id in ids }
    }

    val calcResult = remember(selectedRashiIdx, degreeValue) {
        DivisionalChartCalculator.calculate(selectedRashiIdx, degreeValue)
    }

    val jyotish = LocalJyotishColors.current
    val strings = LocalAppStrings.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Nocturne Header Card
            item(key = "research_hero") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surfaceContainerHigh,
                                        MaterialTheme.colorScheme.surfaceContainer,
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    ),
                                ),
                            )
                            .padding(20.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = "${toDevanagariDigits(articles.size)} ${strings.researchBadgeSuffix}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = strings.researchHeroTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.researchHeroSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Topic Filters
            item(key = "topic_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ResearchTopicFilter.entries.forEach { filter ->
                        val chipLabel = when (filter) {
                            ResearchTopicFilter.ALL -> "${strings.filterAll} (${toDevanagariDigits(articles.size)})"
                            ResearchTopicFilter.REMEDY_DASHA -> filter.label
                            ResearchTopicFilter.DIVISIONAL -> strings.filterDivisional
                            ResearchTopicFilter.BHAVAS -> strings.filterBhavas
                            ResearchTopicFilter.CAREER_VIDESH -> strings.filterCareerVidesh
                            ResearchTopicFilter.NAKSHATRA_FAMILY -> strings.filterNakshatraFamily
                        }
                        FilterChip(
                            selected = topicFilter == filter,
                            onClick = { topicFilter = filter },
                            label = { Text(chipLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.testTag("research_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            // Featured Interactive Graha Shanti, Ratna & Vedic Mantra + Vimshottari Dasha
            if (topicFilter == ResearchTopicFilter.ALL || topicFilter == ResearchTopicFilter.REMEDY_DASHA) {
                item(key = "featured_shanti_ratna_mantra") {
                    GrahaShantiRatnaMantraCard(
                        onOpenFullArticle = { onOpenChapter("sp_graha_shanti_ratna_mantra") },
                    )
                }
                item(key = "featured_vimshottari_dasha") {
                    VimshottariDashaSection(
                        onOpenFullArticle = { onOpenChapter("sp_vimshottari_dasha") },
                        onInspectPlanet = { pId -> activePlanetSheet = PlanetSheetContext(grahaId = pId) },
                    )
                }
            }

            // Featured Interactive Infant Health, Balarishta & Protective Remedies Section
            if (topicFilter == ResearchTopicFilter.ALL || topicFilter == ResearchTopicFilter.NAKSHATRA_FAMILY) {
                item(key = "balarishta_guide_card_featured") {
                    BalarishtaGuideCard(
                        onOpenFullArticle = { onOpenChapter("sp_balarishta") },
                    )
                }
            }

            // Research Articles List
            items(items = filteredArticles, key = { it.id }) { article ->
                val isCompleted = article.id in readingPrefs.completedChapterIds
                val isBookmarked = article.id in readingPrefs.bookmarkedChapterIds

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = tween(durationMillis = 320),
                            fadeOutSpec = tween(durationMillis = 200),
                        )
                        .testTag("research_card_${article.id}")
                        .clickable { onOpenChapter(article.id) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    color = if (isCompleted) jyotish.shubhContainer else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp),
                                ),
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = if (isCompleted) jyotish.shubhAccent else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = article.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "${toDevanagariDigits(article.readMinutes)} मिनट",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = article.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = article.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(article.id) },
                            modifier = Modifier.testTag("bookmark_research_${article.id}"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isBookmarked) "बुकमार्क हटाएँ" else "बुकमार्क करें",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Live Divisional Chart Calculator (7 Charts)
            item(key = "divisional_calc_header") {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeaderRow(
                    title = strings.calcTitle,
                    subtitle = strings.calcSubtitle,
                )
            }

            item(key = "divisional_calc_card") {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "राशि एवं अंश चुनकर वर्ग स्थिति निकालें",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            DivisionalChartCalculator.rashiNames.forEachIndexed { idx, name ->
                                FilterChip(
                                    selected = selectedRashiIdx == idx,
                                    onClick = { selectedRashiIdx = idx },
                                    label = { Text(name) },
                                    modifier = Modifier.testTag("calc_rashi_$idx"),
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "ग्रह का अंश (०° से ३०°)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${DivisionalChartCalculator.rashiNames[selectedRashiIdx]} • ${String.format("%.1f", degreeValue)}°",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Slider(
                                value = degreeValue,
                                onValueChange = { degreeValue = it },
                                valueRange = 0f..29.9f,
                                modifier = Modifier.testTag("calc_degree_slider"),
                            )
                        }

                        // Result grid (all 7 divisional charts)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CalcResultRow(
                                chartLabel = "D-30 त्रिंशांश",
                                primary = "${calcResult.d30Rashi} राशि (स्वामी: ${calcResult.d30Lord})",
                                detail = "तत्व: ${calcResult.d30Element} • षड्रिपु: ${calcResult.d30Vice}",
                            )
                            CalcResultRow(
                                chartLabel = "D-27 सप्तविंशांश (भंसा)",
                                primary = "${calcResult.d27Rashi} राशि",
                                detail = "परिवृत्ति चक्र खंड संख्या: ${toDevanagariDigits(calcResult.d27Part)} / २७",
                            )
                            CalcResultRow(
                                chartLabel = "D-20 विंशांशा (भक्ति व साधना)",
                                primary = "${calcResult.d20Rashi} राशि (देवी: ${calcResult.d20Deity})",
                                detail = "१°३०' खंड संख्या: ${toDevanagariDigits(calcResult.d20Part)} / २०",
                            )
                            CalcResultRow(
                                chartLabel = "D-18 अष्टादशांश",
                                primary = "${calcResult.d18Rashi} राशि",
                                detail = "१°४०' खंड संख्या: ${toDevanagariDigits(calcResult.d18Part)} / १८",
                            )
                            CalcResultRow(
                                chartLabel = "D-17 सप्तदशांश (सुख व समृद्धि)",
                                primary = "${calcResult.d17Rashi} राशि",
                                detail = "१°४५'५३\" खंड संख्या: ${toDevanagariDigits(calcResult.d17Part)} / १७",
                            )
                            CalcResultRow(
                                chartLabel = "D-13 त्रयोदशांश (साहस व भ्रातृ)",
                                primary = "${calcResult.d13Rashi} राशि",
                                detail = "२°१८'२८\" खंड संख्या: ${toDevanagariDigits(calcResult.d13Part)} / १३",
                            )
                            CalcResultRow(
                                chartLabel = "D-10 दशमांश / कर्ममांश (करियर)",
                                primary = "${calcResult.d10Rashi} राशि",
                                detail = "३° खंड संख्या: ${toDevanagariDigits(calcResult.d10Part)} / १०",
                            )
                        }
                    }
                }
            }

            // 27 Nakshatra Trees Interactive Quick Reference
            item(key = "nakshatra_trees_header") {
                SectionHeaderRow(
                    title = strings.nakshatraTreesTitle,
                    subtitle = strings.nakshatraTreesSubtitle,
                )
            }

            item(key = "nakshatra_trees_card") {
                NakshatraTreesCard(
                    onOpenFullArticle = { onOpenChapter("sp_nakshatra_trees") },
                )
            }

            // Parashari Pindayu Quick Reference Table
            item(key = "pindayu_header") {
                SectionHeaderRow(
                    title = strings.pindayuTitle,
                    subtitle = strings.pindayuSubtitle,
                )
            }

            item(key = "pindayu_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DivisionalChartCalculator.pindayuTable.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.background,
                                        RoundedCornerShape(10.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = entry.planet,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${toDevanagariDigits(entry.baseYears)} वर्ष",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = entry.combustNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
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
private fun CalcResultRow(
    chartLabel: String,
    primary: String,
    detail: String,
) {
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
            Text(
                text = chartLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = primary,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
