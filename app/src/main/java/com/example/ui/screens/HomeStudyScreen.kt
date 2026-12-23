package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Chapter
import com.example.data.ConsultAstrologerData
import com.example.data.LocalAppLanguage
import com.example.data.LocalAppStrings
import com.example.data.TreatiseRepository
import com.example.data.UserReadingPrefs
import com.example.ui.components.DailyHoroscopeWidgetCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.toDevanagariDigits
import com.example.ui.theme.LocalJyotishColors

@Composable
fun HomeStudyScreen(
    chapters: List<Chapter>,
    readingPrefs: UserReadingPrefs,
    searchQuery: String,
    showOnlyBookmarked: Boolean,
    onSearchChange: (String) -> Unit,
    onToggleBookmarkedFilter: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenLanguagePicker: () -> Unit = {},
    onQuickToggleLanguage: () -> Unit = {},
    onOpenConsult: () -> Unit = {},
    onOpenMilan: () -> Unit = {},
    onOpenMuhurat: () -> Unit = {},
    onOpenAiChat: () -> Unit = {},
    defaultRashiIndex: Int = 0,
    modifier: Modifier = Modifier,
) {
    var searchExpanded by remember { mutableStateOf(searchQuery.isNotEmpty()) }
    val context = LocalContext.current
    val jyotishColors = LocalJyotishColors.current
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current

    val filteredChapters by remember(chapters, searchQuery, showOnlyBookmarked, readingPrefs.bookmarkedChapterIds) {
        derivedStateOf {
            val q = searchQuery.trim()
            val pool = if (q.isEmpty()) chapters else TreatiseRepository.combinedChapters
            pool.filter { ch ->
                val matchesBookmark = !showOnlyBookmarked || ch.id in readingPrefs.bookmarkedChapterIds
                val matchesQuery = q.isEmpty() ||
                    ch.title.contains(q, ignoreCase = true) ||
                    ch.subtitle.contains(q, ignoreCase = true) ||
                    ch.label.contains(q, ignoreCase = true) ||
                    ch.blocks.any { it.text.contains(q, ignoreCase = true) || (it.label?.contains(q, ignoreCase = true) == true) }
                matchesBookmark && matchesQuery
            }
        }
    }

    val completedCount = readingPrefs.completedChapterIds.size
    val totalCount = chapters.size.coerceAtLeast(1)
    val progress = (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val continueChapter = remember(readingPrefs.lastReadChapterId) {
        TreatiseRepository.getChapterById(readingPrefs.lastReadChapterId)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isDesktopWide = maxWidth >= 840.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isDesktopWide) 1160.dp else 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Banner Card
            item(key = "hero") {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF152238)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_vedic),
                            contentDescription = "प्राचीन वैदिक ज्योतिष ग्रंथ और दीप",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                        )
                        // Subtle gradient scrim for crisp Hindi typography contrast
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x660F1624),
                                            Color(0xB80F1624),
                                            Color(0xF00F1624),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = Color(0x38E2B357),
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(1.dp, Color(0x88E2B357)),
                                ) {
                                    Text(
                                        text = strings.treatiseBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFDE8B9),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        color = Color(0xCC2A1E0A),
                                        shape = RoundedCornerShape(99.dp),
                                        border = BorderStroke(1.dp, Color(0xFFE2B357)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("home_quick_hi_en_toggle")
                                            .clickable(onClick = onQuickToggleLanguage),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = if (currentLanguage == com.example.data.AppLanguage.ENGLISH) "हिं" else "EN",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFFFDE8B9),
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color(0xB30F1624),
                                        shape = RoundedCornerShape(99.dp),
                                        border = BorderStroke(1.dp, Color(0x88E2B357)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("home_language_button")
                                            .clickable(onClick = onOpenLanguagePicker),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Translate,
                                                contentDescription = strings.chooseLanguageTitle,
                                                tint = Color(0xFFFDE8B9),
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color(0x990F1624),
                                        shape = CircleShape,
                                    ) {
                                        Text(
                                            text = "${toDevanagariDigits(completedCount)}/${toDevanagariDigits(totalCount)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFFDE8B9),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = strings.treatiseTitle,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color(0xFFFFF8EA),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = strings.treatiseSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE7DEC9),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Button(
                                        onClick = { onOpenChapter(continueChapter.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFE2B357),
                                            contentColor = Color(0xFF281A00),
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .height(48.dp)
                                            .testTag("continue_reading_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (readingPrefs.lastReadChapterId == "intro" && completedCount == 0) {
                                                strings.actionStartReading
                                            } else {
                                                "${strings.actionContinueReading} : ${continueChapter.label}"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Surface(
                                        color = Color(0xCC12281F),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color(0xAA4ADE80)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("hero_consult_button")
                                            .clickable(onClick = onOpenConsult),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Call,
                                                contentDescription = "पं. नागिंदर शर्मा से परामर्श",
                                                tint = Color(0xFF86EFAC),
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "परामर्श",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFFDCFCE7),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reading Progress + Summary Metrics
            item(key = "progress_stats") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.readingProgressTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${toDevanagariDigits((progress * 100).toInt())}% ${strings.progressCompleteSuffix}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp)),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            StatPill(count = "१०", label = strings.statMainChapters)
                            StatPill(
                                count = toDevanagariDigits(TreatiseRepository.specialChapters.size),
                                label = strings.statResearchArticles,
                            )
                            StatPill(count = "९", label = strings.statNavagrahas)
                            StatPill(count = "४", label = strings.statClassicalTexts)
                        }
                    }
                }
            }

            // Daily Horoscope, Vedic Quote, Auspicious Color & Gemstone of the Day
            item(key = "daily_horoscope_widget") {
                DailyHoroscopeWidgetCard(
                    defaultRashiIndex = defaultRashiIndex,
                )
            }

            // Featured Quick Access: Ashtakoot Gun Milan (Two-Chart Matchmaking)
            item(key = "featured_milan_card") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_featured_milan_card")
                        .clickable(onClick = onOpenMilan),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(12.dp)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "अष्टकूट गुण मिलान",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "अष्टकूट गुण मिलान (विवाह अनुकूलता)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "दोनों जन्म कुंडलियों से ३६ गुण, परस्पर मांगलिक व नवमांश (D-9) मिलान करें",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Featured Quick Access: Muhurat Finder (Panchang-based auspicious timings)
            item(key = "featured_muhurat_card") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, jyotishColors.shubhAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_featured_muhurat_card")
                        .clickable(onClick = onOpenMuhurat),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(jyotishColors.shubhContainer, RoundedCornerShape(12.dp)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventAvailable,
                                contentDescription = "शुभ मुहूर्त खोजक",
                                tint = jyotishColors.shubhAccent,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "शुभ मुहूर्त खोजक (पंचांग आधारित)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "विवाह, गृह प्रवेश, उपनयन, शिलान्यास, वाहन खरीद एवं नामकरण के शुभ समय",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Featured Quick Access: Vedic AI Astrology Chat Assistant
            item(key = "featured_ai_chat_card") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_featured_ai_chat_card")
                        .clickable(onClick = onOpenAiChat),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(12.dp)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "वैदिक AI ज्योतिष सहायक",
                                tint = jyotishColors.goldAccent,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "वैदिक AI ज्योतिष चैट सहायक",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "अपनी कुंडली पर करियर, विवाह, धन, दशा और उपाय से जुड़े प्रश्न पूछें",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Quick-Jump Navigation Strip for ALL 10 Chapters
            item(key = "ten_chapter_quick_nav") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.quickNavTenChapters,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TreatiseRepository.tenMainChapters.forEach { ch ->
                            val isDone = ch.id in readingPrefs.completedChapterIds
                            Surface(
                                color = if (isDone) jyotishColors.shubhContainer
                                else MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDone) jyotishColors.shubhAccent.copy(alpha = 0.5f)
                                    else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("quick_nav_ch_${ch.index}")
                                    .clickable { onOpenChapter(ch.id) },
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                ) {
                                    Text(
                                        text = ch.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isDone) jyotishColors.shubhAccent
                                        else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Featured Quick Access: Infant Health, Balarishta & Protective Remedies
            item(key = "featured_balarishta_card") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_featured_balarishta_card")
                        .clickable { onOpenChapter("sp_balarishta") },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChildCare,
                                contentDescription = "शिशु स्वास्थ्य एवं बालारिष्ट दोष",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.featuredBalarishtaTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.featuredBalarishtaSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Section Header + Search & Bookmark Filters
            item(key = "chapters_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = strings.contentsTitle,
                        subtitle = strings.contentsSubtitle,
                        trailing = {
                            IconButton(
                                onClick = {
                                    searchExpanded = !searchExpanded
                                    if (!searchExpanded && searchQuery.isNotEmpty()) {
                                        onSearchChange("")
                                    }
                                },
                                modifier = Modifier.testTag("toggle_search_button"),
                            ) {
                                Icon(
                                    imageVector = if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                                    contentDescription = strings.searchPlaceholder,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                    )

                    AnimatedVisibility(visible = searchExpanded) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text(strings.searchPlaceholder) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chapter_search_input"),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showOnlyBookmarked,
                            onClick = { if (showOnlyBookmarked) onToggleBookmarkedFilter() },
                            label = { Text("${strings.filterAll} (${toDevanagariDigits(chapters.size)})") },
                            modifier = Modifier.testTag("filter_all_chapters"),
                        )
                        FilterChip(
                            selected = showOnlyBookmarked,
                            onClick = { if (!showOnlyBookmarked) onToggleBookmarkedFilter() },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (showOnlyBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text("${strings.filterSaved} (${toDevanagariDigits(readingPrefs.bookmarkedChapterIds.size)})") },
                            modifier = Modifier.testTag("filter_bookmarked_chapters"),
                        )
                    }
                }
            }

            if (filteredChapters.isEmpty()) {
                item(key = "empty_state") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (showOnlyBookmarked) Icons.Outlined.BookmarkBorder else Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = stringResource(
                                    if (showOnlyBookmarked) R.string.empty_bookmarks_title else R.string.empty_search_title
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(
                                    if (showOnlyBookmarked) R.string.empty_bookmarks_subtitle else R.string.empty_search_subtitle
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else if (isDesktopWide) {
                items(items = filteredChapters.chunked(2), key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { chapter ->
                            val isCompleted = chapter.id in readingPrefs.completedChapterIds
                            val isBookmarked = chapter.id in readingPrefs.bookmarkedChapterIds
                            val isLastRead = chapter.id == readingPrefs.lastReadChapterId
                            Box(modifier = Modifier.weight(1f)) {
                                ChapterRowCard(
                                    chapter = chapter,
                                    isCompleted = isCompleted,
                                    isBookmarked = isBookmarked,
                                    isLastRead = isLastRead,
                                    completedColor = jyotishColors.shubhAccent,
                                    onOpen = { onOpenChapter(chapter.id) },
                                    onToggleBookmark = { onToggleBookmark(chapter.id) },
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(items = filteredChapters, key = { it.id }) { chapter ->
                    val isCompleted = chapter.id in readingPrefs.completedChapterIds
                    val isBookmarked = chapter.id in readingPrefs.bookmarkedChapterIds
                    val isLastRead = chapter.id == readingPrefs.lastReadChapterId

                    ChapterRowCard(
                        chapter = chapter,
                        isCompleted = isCompleted,
                        isBookmarked = isBookmarked,
                        isLastRead = isLastRead,
                        completedColor = jyotishColors.shubhAccent,
                        onOpen = { onOpenChapter(chapter.id) },
                        onToggleBookmark = { onToggleBookmark(chapter.id) },
                    )
                }
            }

            // Mahadev jyotish kender — Astrologer Contact & Booking Card
            item(key = "astrologer_contact_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("astrologer_contact_card")
                        .clickable(onClick = onOpenConsult),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = ConsultAstrologerData.KENDER_NAME,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Astrologer: ${ConsultAstrologerData.ASTROLOGER_NAME_EN} (${ConsultAstrologerData.ASTROLOGER_NAME_HI})",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "संपर्क सूत्र: +91 ${ConsultAstrologerData.PHONE_DISPLAY} • व्यक्तिगत कुंडली व मिलान परामर्श",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onOpenConsult,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("open_consult_screen_button"),
                            ) {
                                Text("परामर्श बुक करें", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { ConsultAstrologerData.dialAstrologer(context) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .testTag("call_astrologer_button"),
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "कॉल करें", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Call")
                            }
                            Button(
                                onClick = {
                                    ConsultAstrologerData.openWhatsApp(
                                        context,
                                        ConsultAstrologerData.formatQuickWhatsAppMessage(),
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = jyotishColors.shubhAccent,
                                    contentColor = Color(0xFF062115),
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_whatsapp_button"),
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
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
}

@Composable
private fun StatPill(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChapterRowCard(
    chapter: Chapter,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    isLastRead: Boolean,
    completedColor: Color,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLastRead) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            },
        ),
        border = BorderStroke(
            width = if (isLastRead) 1.5.dp else 1.dp,
            color = if (isLastRead) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_card_${chapter.id}")
            .clickable(onClick = onOpen),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Ornate numeral badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (isCompleted) completedColor.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                    ),
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "पूर्ण अध्याय",
                        tint = completedColor,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text(
                        text = when {
                            chapter.id == "intro" -> "प्र"
                            chapter.id == "conclusion" -> "उप"
                            chapter.index >= 100 -> "श${toDevanagariDigits(chapter.index - 100)}"
                            else -> toDevanagariDigits(chapter.index)
                        },
                        style = if (chapter.index >= 100) {
                            MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        } else {
                            MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        },
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = chapter.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.Outlined.Circle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(4.dp),
                    )
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${toDevanagariDigits(chapter.readMinutes)} मिनट",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = chapter.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_chapter_${chapter.id}"),
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = if (isBookmarked) {
                        stringResource(R.string.action_remove_bookmark)
                    } else {
                        stringResource(R.string.action_bookmark)
                    },
                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
