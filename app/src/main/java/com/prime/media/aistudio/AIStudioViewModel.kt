/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - AI Studio ViewModel
 */

package com.prime.media.aistudio

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.prime.media.common.Registry
import com.prime.media.soundstudio.AudioEngine
import com.prime.media.soundstudio.SoundPreset
import com.primex.preferences.Preferences
import com.primex.preferences.invoke
import com.zs.core.playback.PlaybackController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ApiKeyValidationStatus {
    object NotConfigured : ApiKeyValidationStatus
    object Validating : ApiKeyValidationStatus
    object Valid : ApiKeyValidationStatus
    data class Invalid(val message: String) : ApiKeyValidationStatus
}

data class AIStudioState(
    val isListening: Boolean = false,
    val lastRecognizedCommand: String = "",
    val executionFeedback: String = "",
    val isProcessing: Boolean = false,
    val summarizeResult: SummarizeResult? = null,
    val apiKey: String = "",
    val isConfigured: Boolean = false,
    val validationStatus: ApiKeyValidationStatus = ApiKeyValidationStatus.NotConfigured,
    val error: String? = null
)

class AIStudioViewModel(
    application: Application,
    private val playbackController: PlaybackController,
    private val audioEngine: AudioEngine,
    private val preferences: Preferences? = null
) : AndroidViewModel(application) {

    private val offlineProvider = OfflineAIProvider()
    private val geminiProvider = GeminiAIProvider(
        apiKeyProvider = { _state.value.apiKey }
    )

    private val _state = MutableStateFlow(AIStudioState())
    val state: StateFlow<AIStudioState> = _state.asStateFlow()

    init {
        val savedKey = preferences?.let { it(Registry.KEY_GEMINI_API_KEY) } ?: ""
        if (savedKey.isNotBlank()) {
            _state.value = _state.value.copy(
                apiKey = savedKey,
                isConfigured = true,
                validationStatus = ApiKeyValidationStatus.Valid
            )
        }
    }

    fun validateAndSaveApiKey(key: String) {
        val trimmed = key.trim()
        if (trimmed.isBlank()) {
            preferences?.set(Registry.KEY_GEMINI_API_KEY, "")
            _state.value = _state.value.copy(
                apiKey = "",
                isConfigured = false,
                validationStatus = ApiKeyValidationStatus.NotConfigured,
                executionFeedback = "API Key cleared. Running in Offline Smart Mode."
            )
            return
        }

        _state.value = _state.value.copy(
            validationStatus = ApiKeyValidationStatus.Validating,
            isProcessing = true,
            error = null
        )

        viewModelScope.launch {
            val result = geminiProvider.validateApiKey(trimmed)
            result.fold(
                onSuccess = {
                    preferences?.set(Registry.KEY_GEMINI_API_KEY, trimmed)
                    _state.value = _state.value.copy(
                        apiKey = trimmed,
                        isConfigured = true,
                        validationStatus = ApiKeyValidationStatus.Valid,
                        isProcessing = false,
                        executionFeedback = "✓ Gemini API Key successfully validated and activated!"
                    )
                },
                onFailure = { error ->
                    val msg = error.message ?: "Invalid API key"
                    _state.value = _state.value.copy(
                        validationStatus = ApiKeyValidationStatus.Invalid(msg),
                        isProcessing = false,
                        error = msg,
                        executionFeedback = "✗ Validation failed: $msg"
                    )
                }
            )
        }
    }

    fun clearApiKey() {
        preferences?.set(Registry.KEY_GEMINI_API_KEY, "")
        _state.value = _state.value.copy(
            apiKey = "",
            isConfigured = false,
            validationStatus = ApiKeyValidationStatus.NotConfigured,
            executionFeedback = "Gemini API Key removed. Offline AI is active."
        )
    }

    fun updateApiKey(key: String) {
        validateAndSaveApiKey(key)
    }

    fun submitVoiceCommand(text: String, onNavigate: (String) -> Unit = {}) {
        if (text.isBlank()) return
        _state.value = _state.value.copy(
            lastRecognizedCommand = text,
            isProcessing = true,
            error = null
        )

        viewModelScope.launch {
            val action = DeterministicVoiceParser.parse(text)
            handleAction(action, text, onNavigate)
            _state.value = _state.value.copy(isProcessing = false)
        }
    }

    private suspend fun handleAction(action: VoiceCommandAction, rawText: String, onNavigate: (String) -> Unit) {
        when (action) {
            is VoiceCommandAction.Play -> {
                playbackController.play(true)
                _state.value = _state.value.copy(executionFeedback = "▶ Resumed playback")
            }
            is VoiceCommandAction.Pause -> {
                playbackController.pause()
                _state.value = _state.value.copy(executionFeedback = "⏸ Paused playback")
            }
            is VoiceCommandAction.SkipNext -> {
                playbackController.skipToNext()
                _state.value = _state.value.copy(executionFeedback = "⏭ Skipped to next track")
            }
            is VoiceCommandAction.SkipPrevious -> {
                playbackController.skipToPrevious()
                _state.value = _state.value.copy(executionFeedback = "⏮ Returned to previous track")
            }
            is VoiceCommandAction.SetSpeed -> {
                playbackController.setPlaybackSpeed(action.speed)
                _state.value = _state.value.copy(executionFeedback = "⚡ Speed set to ${action.speed}x")
            }
            is VoiceCommandAction.BoostBass -> {
                val current = audioEngine.state.value.bassBoostStrength
                val newStrength = (current + action.deltaPercent * 10).coerceIn(0, 1000)
                audioEngine.setBassBoost(newStrength)
                _state.value = _state.value.copy(executionFeedback = "🔊 Bass boost adjusted to ${newStrength / 10}%")
            }
            is VoiceCommandAction.SetEqualizerPreset -> {
                val preset = SoundPreset.values().find {
                    it.title.equals(action.presetName, ignoreCase = true)
                } ?: SoundPreset.FLAT
                audioEngine.setPreset(preset)
                _state.value = _state.value.copy(executionFeedback = "🎚 EQ Preset changed to ${preset.title}")
            }
            is VoiceCommandAction.OpenScreen -> {
                _state.value = _state.value.copy(executionFeedback = "📂 Navigating...")
                onNavigate(action.route)
            }
            is VoiceCommandAction.SummarizeCurrent -> {
                summarizeCurrentPlaying()
            }
            is VoiceCommandAction.SearchQuery -> {
                _state.value = _state.value.copy(executionFeedback = "🔍 Searching: \"${action.query}\"")
            }
            is VoiceCommandAction.Unknown -> {
                _state.value = _state.value.copy(
                    executionFeedback = "Command noted: \"$rawText\""
                )
            }
            else -> {}
        }
    }

    fun summarizeCurrentPlaying() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null)
            val nowPlaying = playbackController.getNowPlaying()
            val title = nowPlaying?.title ?: "Current Playing Media"
            val durationMs = nowPlaying?.duration ?: 180_000L

            if (!geminiProvider.isConfigured) {
                // Offline on-device analysis
                val offlineResult = offlineProvider.summarizeMedia(title, durationMs).getOrNull()
                _state.value = _state.value.copy(
                    summarizeResult = offlineResult,
                    executionFeedback = "Generated on-device summary for \"$title\"",
                    isProcessing = false
                )
                return@launch
            }

            val res = geminiProvider.summarizeMedia(title, durationMs)
            res.fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        summarizeResult = it,
                        executionFeedback = "AI Summary generated for \"$title\"",
                        isProcessing = false
                    )
                },
                onFailure = {
                    // Fall back to offline provider gracefully
                    val fallback = offlineProvider.summarizeMedia(title, durationMs).getOrNull()
                    _state.value = _state.value.copy(
                        summarizeResult = fallback,
                        executionFeedback = "Cloud AI unreachable. Switched to On-Device Summary.",
                        error = it.message,
                        isProcessing = false
                    )
                }
            )
        }
    }
}
