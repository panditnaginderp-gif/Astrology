package com.example.ui.components

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.Chapter
import java.util.Locale

class ChapterAudioState(
    val isReady: Boolean,
    val isPlaying: Boolean,
    val isPaused: Boolean,
    val currentBlockIndex: Int, // -1 when idle, 0..totalBlocks-1 when active
    val totalBlocks: Int,
    val speechRate: Float,
    val statusMessage: String?,
    val onPlayPause: () -> Unit,
    val onStop: () -> Unit,
    val onPrevious: () -> Unit,
    val onNext: () -> Unit,
    val onCycleSpeed: () -> Unit,
)

@Composable
fun rememberChapterAudioState(
    chapter: Chapter,
    language: AppLanguage,
): ChapterAudioState {
    val context = LocalContext.current

    // Build clean spoken segments: index 0 = title & subtitle, 1..n = content blocks
    val spokenSegments = remember(chapter.id) {
        val list = mutableListOf<String>()
        list.add("${chapter.label}. ${chapter.title}. ${chapter.subtitle}")
        chapter.blocks.forEach { block ->
            val prefix = if (!block.label.isNullOrBlank()) "${block.label}. " else ""
            list.add("$prefix${block.text}".replace("•", "").replace("✓", "").trim())
        }
        list
    }

    var isReady by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var currentIndex by remember(chapter.id) { mutableIntStateOf(-1) }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var ttsRef by remember { mutableStateOf<TextToSpeech?>(null) }
    var activeGeneration by remember { mutableIntStateOf(0) }

    fun resolvePreferredLocale(lang: AppLanguage): Locale = when (lang) {
        AppLanguage.HINDI, AppLanguage.SANSKRIT -> Locale("hi", "IN")
        AppLanguage.ENGLISH -> Locale("en", "IN")
        AppLanguage.PUNJABI -> Locale("pa", "IN")
        AppLanguage.MARATHI -> Locale("mr", "IN")
        AppLanguage.GUJARATI -> Locale("gu", "IN")
        AppLanguage.BENGALI -> Locale("bn", "IN")
    }

    fun applyLanguage(tts: TextToSpeech, lang: AppLanguage) {
        val target = resolvePreferredLocale(lang)
        val res = tts.setLanguage(target)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            val hindiFallback = tts.setLanguage(Locale("hi", "IN"))
            if (hindiFallback == TextToSpeech.LANG_MISSING_DATA || hindiFallback == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault())
                statusMessage = "डिवाइस पर हिन्दी वॉइस पैक उपलब्ध नहीं है — डिफ़ॉल्ट आवाज़ उपयोग की जा रही है।"
            } else {
                statusMessage = null
            }
        } else {
            statusMessage = null
        }
    }

    fun speakAt(index: Int) {
        val tts = ttsRef
        if (tts == null || !isReady) {
            statusMessage = "ऑडियो वाचन इंजन प्रारंभ हो रहा है..."
            return
        }
        if (index !in spokenSegments.indices) {
            tts.stop()
            isPlaying = false
            isPaused = false
            currentIndex = -1
            return
        }
        activeGeneration++
        val gen = activeGeneration
        currentIndex = index
        isPlaying = true
        isPaused = false
        tts.setSpeechRate(speechRate)
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "utt_${chapter.id}_${gen}_$index")
        }
        tts.speak(spokenSegments[index], TextToSpeech.QUEUE_FLUSH, params, "utt_${chapter.id}_${gen}_$index")
    }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.let { tts ->
                    applyLanguage(tts, language)
                    tts.setSpeechRate(speechRate)
                    ttsRef = tts
                    isReady = true
                }
            } else {
                isReady = false
                statusMessage = "इस डिवाइस पर टेक्स्ट-टू-स्पीच (ऑडियो वाचन) सेवा उपलब्ध नहीं है।"
            }
        }
        onDispose {
            engine?.stop()
            engine?.shutdown()
            ttsRef = null
        }
    }

    // Attach utterance listener synced with current chapter segments (main-thread safe)
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    LaunchedEffect(ttsRef, chapter.id, isReady, speechRate) {
        val tts = ttsRef ?: return@LaunchedEffect
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    if (utteranceId == null || !utteranceId.startsWith("utt_${chapter.id}_${activeGeneration}_")) return@post
                    val idx = utteranceId.substringAfterLast('_').toIntOrNull() ?: return@post
                    val next = idx + 1
                    if (isPlaying && !isPaused && next in spokenSegments.indices) {
                        activeGeneration++
                        val nextGen = activeGeneration
                        currentIndex = next
                        val params = Bundle().apply {
                            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "utt_${chapter.id}_${nextGen}_$next")
                        }
                        tts.speak(spokenSegments[next], TextToSpeech.QUEUE_FLUSH, params, "utt_${chapter.id}_${nextGen}_$next")
                    } else if (next >= spokenSegments.size) {
                        isPlaying = false
                        isPaused = false
                        currentIndex = -1
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    isPlaying = false
                    isPaused = false
                }
            }
        })
    }

    // Stop reading when switching chapters
    LaunchedEffect(chapter.id) {
        ttsRef?.stop()
        activeGeneration++
        isPlaying = false
        isPaused = false
        currentIndex = -1
    }

    // Update TTS locale when user changes language (Hindi is primary for treatise text)
    LaunchedEffect(language, ttsRef, isReady) {
        val tts = ttsRef ?: return@LaunchedEffect
        if (isReady) {
            applyLanguage(tts, if (language == AppLanguage.ENGLISH) AppLanguage.HINDI else language)
        }
    }

    return ChapterAudioState(
        isReady = isReady,
        isPlaying = isPlaying,
        isPaused = isPaused,
        currentBlockIndex = currentIndex,
        totalBlocks = spokenSegments.size,
        speechRate = speechRate,
        statusMessage = statusMessage,
        onPlayPause = {
            if (isPlaying && !isPaused) {
                activeGeneration++
                ttsRef?.stop()
                isPlaying = false
                isPaused = true
            } else {
                val startIdx = if (currentIndex in spokenSegments.indices) currentIndex else 0
                speakAt(startIdx)
            }
        },
        onStop = {
            activeGeneration++
            ttsRef?.stop()
            isPlaying = false
            isPaused = false
            currentIndex = -1
        },
        onPrevious = {
            val prev = (currentIndex - 1).coerceAtLeast(0)
            speakAt(prev)
        },
        onNext = {
            val next = (currentIndex + 1).coerceAtMost(spokenSegments.lastIndex)
            speakAt(next)
        },
        onCycleSpeed = {
            val speeds = listOf(0.8f, 1.0f, 1.25f, 1.5f)
            val nextSpeed = speeds[(speeds.indexOfFirst { it == speechRate } + 1) % speeds.size]
            speechRate = nextSpeed
            ttsRef?.setSpeechRate(nextSpeed)
            if (isPlaying && currentIndex in spokenSegments.indices) {
                speakAt(currentIndex)
            }
        },
    )
}

@Composable
fun ChapterAudioPlayerBar(
    state: ChapterAudioState,
    inkColor: Color,
    accentColor: Color,
    cardBg: Color,
    borderColor: Color,
    isEnglish: Boolean,
    modifier: Modifier = Modifier,
) {
    val isActive = state.isPlaying || state.isPaused || state.currentBlockIndex >= 0
    val progress = if (state.totalBlocks > 0 && state.currentBlockIndex >= 0) {
        ((state.currentBlockIndex + 1).toFloat() / state.totalBlocks.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isActive) accentColor.copy(alpha = 0.55f) else borderColor),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact Top Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { state.onPlayPause() }
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            state.isPlaying -> if (isEnglish) "Listening..." else "अध्याय वाचन जारी..."
                            state.isPaused -> if (isEnglish) "Paused" else "वाचन रुका हुआ"
                            else -> if (isEnglish) "Listen to this chapter" else "यह अध्याय बोलकर सुनें"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = inkColor,
                    )
                    Text(
                        text = if (isActive) {
                            val cur = (state.currentBlockIndex + 1).coerceAtLeast(1)
                            if (isEnglish) "Section $cur / ${state.totalBlocks}"
                            else "खंड ${toDevanagariDigits(cur)} / ${toDevanagariDigits(state.totalBlocks)}"
                        } else {
                            if (isEnglish) "Tap to start audio reading (Hindi TTS)"
                            else "ऑडियो वाचन शुरू करने के लिए स्पर्श करें"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = inkColor.copy(alpha = 0.72f),
                    )
                }

                // Speed chip when active
                if (isActive) {
                    Surface(
                        color = accentColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .testTag("audio_speed_button")
                            .clickable { state.onCycleSpeed() },
                    ) {
                        Text(
                            text = "${if (state.speechRate == 1.0f) "1" else state.speechRate}×",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }

                IconButton(
                    onClick = state.onPlayPause,
                    modifier = Modifier.testTag("audio_play_pause_button"),
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.isPlaying) "रोकें" else "सुनें",
                        tint = accentColor,
                    )
                }
            }

            // Expanded Transport Controls while playing/paused
            AnimatedVisibility(
                visible = isActive,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = accentColor,
                        trackColor = borderColor.copy(alpha = 0.45f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp)),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = state.onPrevious,
                            enabled = state.currentBlockIndex > 0,
                            modifier = Modifier.testTag("audio_prev_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "पिछला खंड",
                                tint = if (state.currentBlockIndex > 0) inkColor else inkColor.copy(alpha = 0.35f),
                            )
                        }
                        IconButton(
                            onClick = state.onStop,
                            modifier = Modifier.testTag("audio_stop_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "बंद करें",
                                tint = inkColor,
                            )
                        }
                        IconButton(
                            onClick = state.onNext,
                            enabled = state.currentBlockIndex < state.totalBlocks - 1,
                            modifier = Modifier.testTag("audio_next_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "अगला खंड",
                                tint = if (state.currentBlockIndex < state.totalBlocks - 1) inkColor else inkColor.copy(alpha = 0.35f),
                            )
                        }
                    }
                }
            }

            if (!state.statusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = state.statusMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                )
            }
        }
    }
}
