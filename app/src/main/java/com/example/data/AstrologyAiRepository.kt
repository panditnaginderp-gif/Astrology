package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AstrologyAiRepo"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_HISTORY_MESSAGES = 12

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class ChatRole {
    USER,
    ASSISTANT,
}

data class AstrologyChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isPlaceholder: Boolean = false,
)

/**
 * Single boundary interface for all Vedic Astrology AI assistant requests.
 */
interface AstrologyAiRepository {
    val isLiveAiConnected: Boolean

    suspend fun askKundliQuestion(
        question: String,
        chart: CustomKundliChart?,
        manglik: ManglikAnalysis?,
        history: List<AstrologyChatMessage>,
    ): String

    suspend fun streamKundliQuestion(
        question: String,
        chart: CustomKundliChart?,
        manglik: ManglikAnalysis?,
        history: List<AstrologyChatMessage>,
        onChunk: (fullTextSoFar: String) -> Unit,
    ): String {
        val reply = askKundliQuestion(question, chart, manglik, history)
        if (reply.isNotBlank()) {
            onChunk(reply)
        }
        return reply
    }
}

object KundliPromptContextBuilder {

    fun buildShortSummary(chart: CustomKundliChart?, manglik: ManglikAnalysis?): String {
        if (chart == null) return "कोई कुंडली चयनित नहीं (कुंडली पेज से अपनी जन्म कुंडली बनाएँ)"
        val name = chart.personName.ifBlank { "चयनित कुंडली" }
        val lagnaName = AshtakootaMilanCalculator.rashiNames[chart.lagnaRashiIndex]
        val moon = chart.placements.find { it.id == "moon" }
        val moonText = if (moon != null) {
            val (nak, pada) = moon.nakshatraAndPada()
            "चंद्र ${AshtakootaMilanCalculator.rashiNames[moon.rashiIndex]} ($nak पाद $pada)"
        } else {
            ""
        }
        val manglikText = manglik?.severity?.labelHindi ?: ""
        return listOf(name, "$lagnaName लग्न", moonText, manglikText)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }

    fun buildHousePlanetSummary(chart: CustomKundliChart): String {
        val houses = chart.housePlanetsMap()
        return (1..12).mapNotNull { h ->
            val planets = houses[h].orEmpty()
            if (planets.isEmpty()) null else "भाव $h: ${planets.joinToString(", ")}"
        }.joinToString(" | ")
    }

    fun buildDetailedChartContext(
        chart: CustomKundliChart?,
        manglik: ManglikAnalysis?,
    ): String {
        if (chart == null) {
            return "कोई सक्रिय जन्म कुंडली उपलब्ध नहीं है। सामान्य वैदिक ज्योतिष सिद्धांतों के आधार पर उत्तर दें और सटीक विश्लेषण हेतु कुंडली बनाने का सुझाव दें।"
        }

        val rashiNames = AshtakootaMilanCalculator.rashiNames
        val lagnaName = rashiNames[chart.lagnaRashiIndex]
        val personName = chart.personName.ifBlank { "जातक" }

        return buildString {
            appendLine("=== सक्रिय जन्म कुंडली विवरण ===")
            appendLine("नाम: $personName")
            appendLine("लग्न: $lagnaName (${chart.formatLagnaDMS()})")

            chart.panchanga?.let { p ->
                appendLine("जन्म स्थान: ${p.cityName} (${p.utcOffsetLabel})")
                appendLine("जन्म समय: ${p.birthTimeText}")
                appendLine("जन्म नक्षत्र: ${p.moonNakshatraName} (पाद ${p.moonNakshatraPada}, स्वामी: ${p.moonNakshatraLord})")
                appendLine("विंशोत्तरी दशा शेष: ${p.dashaBalanceLabel}")
            }

            appendLine("भाव-वार ग्रह स्थिति: ${buildHousePlanetSummary(chart)}")
            appendLine("ग्रहों का विस्तृत विवरण:")
            chart.placements.forEach { planet ->
                val house = ((planet.rashiIndex - chart.lagnaRashiIndex + 12) % 12) + 1
                val rashi = rashiNames[planet.rashiIndex]
                val (nak, pada) = planet.nakshatraAndPada()
                val retroTag = if (planet.isRetrograde && planet.id !in listOf("rahu", "ketu")) " (वक्री)" else ""
                appendLine("- ${planet.nameHindi}$retroTag: भाव $house, $rashi राशि, ${planet.formatDMS()}, नक्षत्र $nak पाद $pada")
            }

            manglik?.let { m ->
                appendLine("मांगलिक विचार: ${m.severity.labelHindi} (मंगल लग्न से ${m.marsHouseFromLagna}वें भाव में, ${m.marsRashiName} राशि)")
                if (m.cancellations.isNotEmpty()) {
                    appendLine("दोष भंग / परिहार संकेत: ${m.cancellations.joinToString("; ")}")
                }
            }
        }.trim()
    }
}

/**
 * Live streaming Vedic Astrology AI assistant powered by Firebase AI Logic (Gemini).
 * Uses gemini-4-hydrogen (ThinkingLevel.LOW) with automatic transient failover to
 * gemini-3.5-flash-lite (ThinkingLevel.MINIMAL).
 */
class FirebaseAstrologyAiRepository : AstrologyAiRepository {

    override val isLiveAiConnected: Boolean = true

    private val systemPrompt: Content by lazy {
        content {
            text(
                """
                आप 'महादेव ज्योतिष केंद्र' के विद्वान, विनम्र और पारंपरिक वैदिक ज्योतिष (पराशरी) सहायक हैं।
                नियम:
                1. जिस भाषा में उपयोगकर्ता प्रश्न पूछे (हिंदी/देवनागरी, अंग्रेज़ी या हिंग्लिश), उसी भाषा में स्पष्ट, सरल और सम्मानजनक उत्तर दें।
                2. नीचे दिए गए सक्रिय जन्म कुंडली विवरण (लग्न, भाव, ग्रह अंश, नक्षत्र, वक्री स्थिति, दशा शेष और मांगलिक विश्लेषण) के आधार पर तर्कसंगत और सटीक ज्योतिषीय विश्लेषण करें। यदि कोई विवरण उपलब्ध न हो (जैसे जन्म समय या दशा अंतर्दशा), तो स्पष्ट रूप से उसका उल्लेख करें और अनुमान न लगाएँ।
                3. उत्तर सुव्यवस्थित, पठनीय और व्यावहारिक रखें (मुख्य बिंदु, संभावित फल और सात्विक/सरल वैदिक उपाय)।
                4. भय फैलाने वाली, अंधविश्वासी या निश्चित भविष्यवाणियाँ न करें। चिकित्सा, कानूनी या बड़े वित्तीय निर्णयों के लिए संतुलित सुझाव दें।
                5. किसी रत्न को धारण करने की सलाह से पहले योग्य ज्योतिषाचार्य से ग्रह-बल व दशा परीक्षण कराने की सलाह दें।
                6. जब गहन व्यक्तिगत परामर्श, विवाह मिलान या विस्तृत जन्मपत्री विचार आवश्यक लगे, तो संक्षेप में 'पं. नागिंदर शर्मा (7529051071)' से संपर्क का उल्लेख कर सकते हैं। हर उत्तर में अनावश्यक रूप से न दोहराएँ।
                """.trimIndent(),
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt,
        )

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun buildChatHistory(history: List<AstrologyChatMessage>): List<Content> {
        val eligible = history
            .filter { it.id != "welcome" && !it.isPlaceholder && it.text.isNotBlank() }
            .takeLast(MAX_HISTORY_MESSAGES)

        // Ensure history starts with a user turn and strictly alternates if possible.
        val normalized = mutableListOf<Content>()
        var lastRole: ChatRole? = null
        for (msg in eligible) {
            if (normalized.isEmpty() && msg.role != ChatRole.USER) continue
            if (msg.role == lastRole) continue
            val roleName = if (msg.role == ChatRole.USER) "user" else "model"
            normalized.add(content(roleName) { text(msg.text) })
            lastRole = msg.role
        }
        // History passed into startChat must end before the current prompt (so end on model turn).
        if (normalized.isNotEmpty() && lastRole == ChatRole.USER) {
            normalized.removeAt(normalized.lastIndex)
        }
        return normalized
    }

    private fun buildPromptWithContext(
        question: String,
        chart: CustomKundliChart?,
        manglik: ManglikAnalysis?,
    ): String {
        val chartContext = KundliPromptContextBuilder.buildDetailedChartContext(chart, manglik)
        return buildString {
            appendLine(chartContext)
            appendLine()
            appendLine("उपयोगकर्ता का प्रश्न:")
            append(question)
        }
    }

    override suspend fun askKundliQuestion(
        question: String,
        chart: CustomKundliChart?,
        manglik: ManglikAnalysis?,
        history: List<AstrologyChatMessage>,
    ): String = streamKundliQuestion(
        question = question,
        chart = chart,
        manglik = manglik,
        history = history,
        onChunk = {},
    )

    override suspend fun streamKundliQuestion(
        question: String,
        chart: CustomKundliChart?,
        manglik: ManglikAnalysis?,
        history: List<AstrologyChatMessage>,
        onChunk: (fullTextSoFar: String) -> Unit,
    ): String {
        val chatHistory = buildChatHistory(history)
        val prompt = buildPromptWithContext(question, chart, manglik)

        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulatedText = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulatedText.append(delta)
                    onChunk(accumulatedText.toString())
                }
            }
            accumulatedText.toString()
        }
    }
}
