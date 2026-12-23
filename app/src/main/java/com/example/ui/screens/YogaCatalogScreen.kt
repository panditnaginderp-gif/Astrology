package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.YogaCategory
import com.example.data.LocalAppStrings
import com.example.data.YogaInfo
import com.example.ui.components.CategoryBadge
import com.example.ui.components.NorthIndianKundaliChart
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.toDevanagariDigits
import com.example.ui.components.yogaCategoryColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YogaCatalogScreen(
    yogas: List<YogaInfo>,
    selectedCategory: YogaCategory?,
    onSelectCategory: (YogaCategory?) -> Unit,
    onOpenChapter: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeYoga by remember { mutableStateOf<YogaInfo?>(null) }
    val strings = LocalAppStrings.current

    val filteredYogas = remember(yogas, selectedCategory) {
        if (selectedCategory == null) yogas else yogas.filter { it.category == selectedCategory }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "yoga_hero") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_shubh_yogas),
                            contentDescription = "शुभ कमल और चंद्र सूर्य प्रतीकात्मक चित्र",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xDC121B2E), Color(0x66121B2E)),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = strings.yogaCatalogTitle,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color(0xFFFFF8EA),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.yogaCatalogSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE7DEC9),
                            )
                        }
                    }
                }
            }

            item(key = "filter_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("${stringResource(R.string.filter_all)} (${toDevanagariDigits(yogas.size)})") },
                        modifier = Modifier.testTag("yoga_filter_all"),
                    )
                    YogaCategory.entries.forEach { cat ->
                        val (accent, container) = yogaCategoryColors(cat)
                        val count = yogas.count { it.category == cat }
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text("${cat.labelHindi} (${toDevanagariDigits(count)})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = container,
                                selectedLabelColor = accent,
                            ),
                            modifier = Modifier.testTag("yoga_filter_${cat.name.lowercase()}"),
                        )
                    }
                }
            }

            items(items = filteredYogas, key = { it.id }) { yoga ->
                YogaCatalogCard(
                    yoga = yoga,
                    onClick = { activeYoga = yoga },
                )
            }

            // Panchamahapurusha Structured Comparison Table (from Nocturne HTML)
            item(key = "panchamahapurusha_table_header") {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeaderRow(
                    title = "पंचमहापुरुष योग तालिका",
                    subtitle = "केंद्र (१, ४, ७, १०) में स्वराशि या उच्च राशि के ५ ग्रह",
                )
            }

            item(key = "panchamahapurusha_table_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        com.example.data.NocturneInteractiveData.panchamahapurushaRows.forEach { row ->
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
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = row.yogaName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "${row.planet} • ${row.bhavaRule}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                        )
                                    }
                                    Text(
                                        text = "राशियाँ: ${row.rashis}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = row.effect,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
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

    activeYoga?.let { yoga ->
        ModalBottomSheet(
            onDismissRequest = { activeYoga = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            YogaDetailSheetContent(
                yoga = yoga,
                onOpenChapter = {
                    val chId = yoga.chapterId
                    activeYoga = null
                    onOpenChapter(chId)
                },
            )
        }
    }
}

@Composable
private fun YogaCatalogCard(
    yoga: YogaInfo,
    onClick: () -> Unit,
) {
    val (accent, container) = yogaCategoryColors(yoga.category)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("yoga_card_${yoga.id}")
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Compact Kundali diagram preview
            NorthIndianKundaliChart(
                lagnaRashiNumber = 9,
                primaryHighlights = yoga.highlightedHouses.toSet(),
                secondaryHighlights = yoga.secondaryHouses.toSet(),
                compact = true,
                modifier = Modifier.size(72.dp),
                contentDesc = "${yoga.name} भाव स्थिति",
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                CategoryBadge(
                    label = yoga.category.labelHindi,
                    textColor = accent,
                    containerColor = container,
                )
                Text(
                    text = yoga.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = yoga.shortTag,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (yoga.subYogas.isNotEmpty()) {
                    Text(
                        text = yoga.subYogas.joinToString(" • ") { it.name },
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "विवरण देखें",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun YogaDetailSheetContent(
    yoga: YogaInfo,
    onOpenChapter: () -> Unit,
) {
    val (accent, container) = yogaCategoryColors(yoga.category)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            NorthIndianKundaliChart(
                lagnaRashiNumber = 9,
                primaryHighlights = yoga.highlightedHouses.toSet(),
                secondaryHighlights = yoga.secondaryHouses.toSet(),
                axisPair = if (yoga.id == "gajakesari" || yoga.id == "kaalsarp") 1 to 7 else null,
                axisColor = accent,
                compact = true,
                modifier = Modifier.size(96.dp),
                contentDesc = "${yoga.name} भाव चित्र",
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CategoryBadge(
                    label = yoga.category.labelHindi,
                    textColor = accent,
                    containerColor = container,
                )
                Text(
                    text = yoga.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "संबंधित ग्रह: ${yoga.planetsInvolved.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        DetailBlock(title = "निर्माण नियम", body = yoga.formationRule)
        DetailBlock(title = "संभावित फल", body = yoga.indications)

        if (yoga.subYogas.isNotEmpty()) {
            SectionHeaderRow(title = "प्रमुख प्रकार (${toDevanagariDigits(yoga.subYogas.size)})")
            yoga.subYogas.forEach { sub ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = sub.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                            )
                            Text(
                                text = sub.planet,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(text = sub.rule, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = sub.effect,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Classical caution callout
        Surface(
            color = container.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "शास्त्रीय सावधानी",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                    Text(
                        text = yoga.classicalCaution,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Button(
            onClick = onOpenChapter,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("yoga_open_chapter_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("संबंधित अध्याय पढ़ें", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun DetailBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
