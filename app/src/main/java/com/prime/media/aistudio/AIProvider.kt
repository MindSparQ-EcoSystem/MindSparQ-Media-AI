/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - AI Intelligence Engine Interfaces
 */

package com.prime.media.aistudio

import android.net.Uri

sealed interface VoiceCommandAction {
    object Play : VoiceCommandAction
    object Pause : VoiceCommandAction
    object SkipNext : VoiceCommandAction
    object SkipPrevious : VoiceCommandAction
    data class SetVolume(val deltaPercent: Int) : VoiceCommandAction
    data class SetSpeed(val speed: Float) : VoiceCommandAction
    data class SetEqualizerPreset(val presetName: String) : VoiceCommandAction
    data class BoostBass(val deltaPercent: Int) : VoiceCommandAction
    data class OpenScreen(val route: String) : VoiceCommandAction
    object SummarizeCurrent : VoiceCommandAction
    data class SearchQuery(val query: String) : VoiceCommandAction
    data class Unknown(val rawText: String) : VoiceCommandAction
}

data class SummarizeResult(
    val title: String,
    val summary: String,
    val keyPoints: List<String> = emptyList(),
    val timestamps: List<Pair<String, String>> = emptyList()
)

interface AIProvider {
    val id: String
    val displayName: String
    val isConfigured: Boolean

    suspend fun generateText(prompt: String): Result<String>
    suspend fun summarizeMedia(title: String, durationMs: Long, contextNotes: String = ""): Result<SummarizeResult>
    suspend fun generateSmartPlaylist(moodPrompt: String, availableTracks: List<String>): Result<List<String>>
    fun parseVoiceCommand(command: String): VoiceCommandAction
    suspend fun validateApiKey(key: String): Result<Boolean> = Result.success(true)
}
