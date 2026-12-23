package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AstrologyAiRepository
import com.example.data.AstrologyChatMessage
import com.example.data.ChatRole
import com.example.data.CustomKundliChart
import com.example.data.FirebaseAstrologyAiRepository
import com.example.data.KundliMakerEngine
import com.example.data.ManglikAnalysis
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "AstrologyChatVM"

data class AstrologyChatUiState(
    val messages: List<AstrologyChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val isStreaming: Boolean = false,
    val errorMessage: String? = null,
    val activeChart: CustomKundliChart? = null,
    val activeManglik: ManglikAnalysis? = null,
    val isLiveAiConnected: Boolean = true,
)

class AstrologyChatViewModel(
    private val repository: AstrologyAiRepository = FirebaseAstrologyAiRepository(),
) : ViewModel() {

    val suggestedQuestions: List<String> = listOf(
        "मेरी कुंडली का लग्न और स्वभाव कैसा है?",
        "मेरा करियर और दशम भाव क्या कहता है?",
        "विवाह योग व मांगलिक स्थिति बताएँ",
        "धन योग और आर्थिक उन्नति के संकेत",
        "दशा और गोचर के बारे में बताएँ",
        "मेरे लिए प्रमुख ग्रह शांति उपाय बताएँ",
    )

    private val _uiState = MutableStateFlow(
        AstrologyChatUiState(
            messages = listOf(welcomeMessage(repository.isLiveAiConnected)),
            isLiveAiConnected = repository.isLiveAiConnected,
        ),
    )
    val uiState: StateFlow<AstrologyChatUiState> = _uiState.asStateFlow()

    private var lastUserQuestion: String? = null
    private var activeStreamJob: Job? = null

    fun setActiveChart(chart: CustomKundliChart?) {
        val current = _uiState.value.activeChart
        if (chart == current) return
        val manglik = chart?.let { KundliMakerEngine.analyzeManglik(it) }
        _uiState.update {
            it.copy(
                activeChart = chart,
                activeManglik = manglik,
            )
        }
    }

    fun sendMessage(rawText: String, isRetry: Boolean = false) {
        val prompt = rawText.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading || _uiState.value.isStreaming) return

        lastUserQuestion = prompt

        val priorMessages = _uiState.value.messages
        val shouldAppendUser = !(isRetry &&
            priorMessages.lastOrNull()?.let { it.role == ChatRole.USER && it.text == prompt } == true)

        val userMsg = AstrologyChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.USER,
            text = prompt,
        )
        val conversationForDisplay = if (shouldAppendUser) priorMessages + userMsg else priorMessages
        // Pass only turns prior to the current prompt into chat history.
        val historyBeforeCurrent = if (shouldAppendUser) priorMessages else priorMessages.dropLast(1)

        val chart = _uiState.value.activeChart
        val manglik = _uiState.value.activeManglik
        val assistantMsgId = UUID.randomUUID().toString()

        _uiState.update {
            it.copy(
                messages = conversationForDisplay,
                isLoading = true,
                isStreaming = false,
                errorMessage = null,
            )
        }

        activeStreamJob?.cancel()
        activeStreamJob = viewModelScope.launch {
            try {
                val finalReply = repository.streamKundliQuestion(
                    question = prompt,
                    chart = chart,
                    manglik = manglik,
                    history = historyBeforeCurrent,
                    onChunk = { accumulated ->
                        if (accumulated.isNotEmpty()) {
                            _uiState.update { state ->
                                val exists = state.messages.any { it.id == assistantMsgId }
                                val updated = if (exists) {
                                    state.messages.map { msg ->
                                        if (msg.id == assistantMsgId) msg.copy(text = accumulated) else msg
                                    }
                                } else {
                                    state.messages + AstrologyChatMessage(
                                        id = assistantMsgId,
                                        role = ChatRole.ASSISTANT,
                                        text = accumulated,
                                        isPlaceholder = !repository.isLiveAiConnected,
                                    )
                                }
                                state.copy(
                                    messages = updated,
                                    isLoading = false,
                                    isStreaming = true,
                                )
                            }
                        }
                    },
                )

                if (finalReply.isBlank()) {
                    Log.e(TAG, "AI model returned an empty response.")
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.filterNot { it.id == assistantMsgId },
                            isLoading = false,
                            isStreaming = false,
                            errorMessage = "AI मॉडल से खाली उत्तर प्राप्त हुआ। कृपया पुनः प्रयास करें।",
                        )
                    }
                } else {
                    _uiState.update { state ->
                        val exists = state.messages.any { it.id == assistantMsgId }
                        val updated = if (exists) {
                            state.messages.map { msg ->
                                if (msg.id == assistantMsgId) msg.copy(text = finalReply) else msg
                            }
                        } else {
                            state.messages + AstrologyChatMessage(
                                id = assistantMsgId,
                                role = ChatRole.ASSISTANT,
                                text = finalReply,
                                isPlaceholder = !repository.isLiveAiConnected,
                            )
                        }
                        state.copy(
                            messages = updated,
                            isLoading = false,
                            isStreaming = false,
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Astrology AI streaming timed out after fallback attempt", e)
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId },
                        isLoading = false,
                        isStreaming = false,
                        errorMessage = "उत्तर मिलने में अधिक समय लगा। कृपया इंटरनेट जांचकर पुनः प्रयास करें।",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Astrology AI generation failed", e)
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId },
                        isLoading = false,
                        isStreaming = false,
                        errorMessage = e.localizedMessage
                            ?: "उत्तर प्राप्त करने में समस्या आई। कृपया पुनः प्रयास करें।",
                    )
                }
            }
        }
    }

    fun retryLast() {
        val q = lastUserQuestion ?: return
        if (!_uiState.value.isLoading && !_uiState.value.isStreaming) {
            sendMessage(q, isRetry = true)
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearConversation() {
        activeStreamJob?.cancel()
        lastUserQuestion = null
        _uiState.update {
            it.copy(
                messages = listOf(welcomeMessage(repository.isLiveAiConnected)),
                isLoading = false,
                isStreaming = false,
                errorMessage = null,
            )
        }
    }

    private fun welcomeMessage(isLive: Boolean): AstrologyChatMessage = AstrologyChatMessage(
        id = "welcome",
        role = ChatRole.ASSISTANT,
        isPlaceholder = !isLive,
        text = if (isLive) {
            "नमस्ते! मैं आपका लाइव वैदिक AI ज्योतिष सहायक हूँ। अपनी चयनित जन्म कुंडली के लग्न, योग, दशा, विवाह, करियर या ग्रह शांति उपायों के बारे में कोई भी प्रश्न पूछें।"
        } else {
            "नमस्ते! यह वैदिक ज्योतिष सहायक स्क्रीन है। लाइव AI सक्रिय न होने पर यहाँ नमूना उत्तर दिखाए जाते हैं।"
        },
    )
}
