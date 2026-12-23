package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Chapter
import com.example.data.ContentBlock
import com.example.data.ContentBlockType
import com.example.data.LocalAppLanguage
import com.example.data.LocalAppStrings
import com.example.data.ReaderThemeMode
import com.example.data.TreatiseRepository
import com.example.data.UserReadingPrefs
import com.example.ui.components.ChapterAudioPlayerBar
import com.example.ui.components.ManuscriptDivider
import com.example.ui.components.rememberChapterAudioState
import com.example.ui.components.toDevanagariDigits
import com.example.ui.theme.LocalJyotishColors
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.NotoSerifDevanagari
import com.example.ui.theme.ReaderIvoryAccent
import com.example.ui.theme.ReaderIvoryBg
import com.example.ui.theme.ReaderIvoryInk
import com.example.ui.theme.ReaderNightAccent
import com.example.ui.theme.ReaderNightBg
import com.example.ui.theme.ReaderNightInk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterReaderScreen(
    chapter: Chapter,
    readingPrefs: UserReadingPrefs,
    onBack: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onThemeModeChange: (ReaderThemeMode) -> Unit,
    onOpenLanguagePicker: () -> Unit = {},
    onQuickToggleLanguage: () -> Unit = {},
) {
    BackHandler(onBack = onBack)

    var showSettingsSheet by remember { mutableStateOf(false) }

    val isBookmarked = chapter.id in readingPrefs.bookmarkedChapterIds
    val isCompleted = chapter.id in readingPrefs.completedChapterIds
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current

    val (surfaceBg, inkColor, accentColor, cardBg, borderCol) = when (readingPrefs.readerThemeMode) {
        ReaderThemeMode.IVORY -> ReaderPalette(
            bg = ReaderIvoryBg,
            ink = ReaderIvoryInk,
            accent = ReaderIvoryAccent,
            card = Color(0xFFFFFBF2),
            border = Color(0xFFD9C9AE),
        )
        ReaderThemeMode.NIGHT -> ReaderPalette(
            bg = ReaderNightBg,
            ink = ReaderNightInk,
            accent = ReaderNightAccent,
            card = Color(0xFF1A253A),
            border = Color(0xFF32415E),
        )
        ReaderThemeMode.SYSTEM -> ReaderPalette(
            bg = MaterialTheme.colorScheme.background,
            ink = MaterialTheme.colorScheme.onBackground,
            accent = MaterialTheme.colorScheme.primary,
            card = MaterialTheme.colorScheme.surfaceContainerLow,
            border = MaterialTheme.colorScheme.outlineVariant,
        )
    }

    val jyotish = LocalJyotishColors.current
    val audioState = rememberChapterAudioState(
        chapter = chapter,
        language = currentLanguage,
    )

    Scaffold(
        containerColor = surfaceBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceBg,
                    titleContentColor = inkColor,
                    navigationIconContentColor = inkColor,
                    actionIconContentColor = inkColor,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                title = {
                    Crossfade(
                        targetState = chapter.label,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                        label = "reader_title_fade",
                    ) { labelText ->
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onQuickToggleLanguage,
                        modifier = Modifier.testTag("reader_quick_hi_en_toggle"),
                    ) {
                        Text(
                            text = if (currentLanguage == com.example.data.AppLanguage.ENGLISH) "हिं" else "EN",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = accentColor,
                        )
                    }
                    IconButton(
                        onClick = onOpenLanguagePicker,
                        modifier = Modifier.testTag("reader_language_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = strings.chooseLanguageTitle,
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_text_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.TextFields,
                            contentDescription = strings.textSettingsTitle,
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("reader_bookmark_button"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isBookmarked) {
                                stringResource(R.string.action_remove_bookmark)
                            } else {
                                stringResource(R.string.action_bookmark)
                            },
                            tint = if (isBookmarked) accentColor else inkColor,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                ChapterAudioPlayerBar(
                    state = audioState,
                    inkColor = inkColor,
                    accentColor = accentColor,
                    cardBg = cardBg,
                    borderColor = borderCol,
                    isEnglish = currentLanguage == com.example.data.AppLanguage.ENGLISH,
                    modifier = Modifier.widthIn(max = 700.dp),
                )
            }
            Crossfade(
                targetState = chapter,
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                label = "chapter_content_crossfade",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { animatedChapter ->
            val listState = rememberLazyListState()
            var contentLoaded by remember(animatedChapter.id) { mutableStateOf(false) }
            LaunchedEffect(animatedChapter.id) {
                listState.scrollToItem(0)
                contentLoaded = true
            }
            LaunchedEffect(audioState.currentBlockIndex, animatedChapter.id) {
                if (audioState.currentBlockIndex >= 0 && animatedChapter.id == chapter.id) {
                    val targetItem = audioState.currentBlockIndex.coerceAtMost(animatedChapter.blocks.size)
                    listState.animateScrollToItem(targetItem)
                }
            }
            val contentAlpha by animateFloatAsState(
                targetValue = if (contentLoaded) 1f else 0f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                label = "chapter_load_alpha",
            )
            val contentOffsetY by animateFloatAsState(
                targetValue = if (contentLoaded) 0f else 18f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                label = "chapter_load_offset",
            )
            val chapterCompleted = animatedChapter.id in readingPrefs.completedChapterIds
            val prevChapter = remember(animatedChapter.id) { TreatiseRepository.getPreviousChapter(animatedChapter.id) }
            val nextChapter = remember(animatedChapter.id) { TreatiseRepository.getNextChapter(animatedChapter.id) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = contentOffsetY
                    },
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Chapter Title Header
                    item(key = "header_${animatedChapter.id}") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = animatedChapter.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = accentColor,
                            )
                            Text(
                                text = animatedChapter.title,
                                fontFamily = NotoSerifDevanagari,
                                fontWeight = FontWeight.Bold,
                                fontSize = (readingPrefs.fontSizeSp + 9f).sp,
                                lineHeight = (readingPrefs.fontSizeSp + 19f).sp,
                                color = inkColor,
                            )
                            Text(
                                text = animatedChapter.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = inkColor.copy(alpha = 0.75f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            ManuscriptDivider(color = accentColor.copy(alpha = 0.6f))
                        }
                    }

                    // Content Blocks
                    items(
                        items = animatedChapter.blocks.mapIndexed { idx, block -> idx to block },
                        key = { "${animatedChapter.id}_${it.first}" },
                    ) { (idx, block) ->
                        val isSpoken = animatedChapter.id == chapter.id && audioState.currentBlockIndex == idx + 1
                        ReaderContentBlock(
                            block = block,
                            fontSizeSp = readingPrefs.fontSizeSp,
                            inkColor = inkColor,
                            accentColor = accentColor,
                            cardBg = cardBg,
                            borderCol = borderCol,
                            isHighlightedByAudio = isSpoken,
                        )
                    }

                    // Completion & Navigation Footer
                    item(key = "footer_${animatedChapter.id}") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ManuscriptDivider(color = accentColor.copy(alpha = 0.55f))

                            Button(
                                onClick = onToggleCompleted,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (chapterCompleted) jyotish.shubhAccent else accentColor,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("mark_chapter_complete_button"),
                            ) {
                                Icon(
                                    imageVector = if (chapterCompleted) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (chapterCompleted) {
                                        "${strings.markedComplete} ✓"
                                    } else {
                                        strings.markComplete
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                if (prevChapter != null) {
                                    OutlinedButton(
                                        onClick = { onOpenChapter(prevChapter.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, borderCol),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .testTag("reader_prev_chapter_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            tint = inkColor,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = prevChapter.label,
                                            color = inkColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }

                                if (nextChapter != null) {
                                    FilledTonalButton(
                                        onClick = { onOpenChapter(nextChapter.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .testTag("reader_next_chapter_button"),
                                    ) {
                                        Text(
                                            text = nextChapter.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    text = strings.textSettingsTitle,
                    style = MaterialTheme.typography.titleLarge,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(strings.fontSizeLabel, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${toDevanagariDigits(readingPrefs.fontSizeSp.toInt())} pt",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = readingPrefs.fontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 15f..24f,
                        steps = 8,
                        modifier = Modifier.testTag("font_size_slider"),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.readerBackgroundLabel, style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ReaderThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = readingPrefs.readerThemeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.labelHindi) },
                                modifier = Modifier.testTag("reader_theme_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.languageSettingLabel, style = MaterialTheme.typography.titleSmall)
                    OutlinedButton(
                        onClick = {
                            showSettingsSheet = false
                            onOpenLanguagePicker()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_open_language_picker"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${currentLanguage.nativeName} (${currentLanguage.englishName})")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

private data class ReaderPalette(
    val bg: Color,
    val ink: Color,
    val accent: Color,
    val card: Color,
    val border: Color,
)

@Composable
private fun ReaderContentBlock(
    block: ContentBlock,
    fontSizeSp: Float,
    inkColor: Color,
    accentColor: Color,
    cardBg: Color,
    borderCol: Color,
    isHighlightedByAudio: Boolean = false,
) {
    val audioHighlightModifier = if (isHighlightedByAudio) {
        Modifier
            .fillMaxWidth()
            .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    } else {
        Modifier.fillMaxWidth()
    }
    Box(modifier = audioHighlightModifier) {
    when (block.type) {
        ContentBlockType.PARAGRAPH -> {
            Text(
                text = block.text,
                fontFamily = NotoSerifDevanagari,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.72f).sp,
                color = inkColor.copy(alpha = 0.94f),
            )
        }
        ContentBlockType.SUBHEADING -> {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = block.text,
                    fontFamily = NotoSerifDevanagari,
                    fontWeight = FontWeight.Bold,
                    fontSize = (fontSizeSp + 3.5f).sp,
                    lineHeight = ((fontSizeSp + 3.5f) * 1.45f).sp,
                    color = accentColor,
                )
            }
        }
        ContentBlockType.HIGHLIGHT -> {
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, borderCol),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(accentColor),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (!block.label.isNullOrBlank()) {
                            Text(
                                text = block.label,
                                fontFamily = NotoSansDevanagari,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = accentColor,
                            )
                        }
                        Text(
                            text = block.text,
                            fontFamily = NotoSerifDevanagari,
                            fontWeight = FontWeight.Medium,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.68f).sp,
                            color = inkColor,
                        )
                    }
                }
            }
        }
        ContentBlockType.KEY_POINT -> {
            Surface(
                color = cardBg.copy(alpha = 0.8f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, borderCol.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!block.label.isNullOrBlank()) {
                        Text(
                            text = block.label,
                            fontFamily = NotoSansDevanagari,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = accentColor,
                        )
                    }
                    Text(
                        text = block.text,
                        fontFamily = NotoSerifDevanagari,
                        fontSize = (fontSizeSp - 0.5f).sp,
                        lineHeight = ((fontSizeSp - 0.5f) * 1.68f).sp,
                        color = inkColor.copy(alpha = 0.92f),
                    )
                }
            }
        }
    }
    }
}
