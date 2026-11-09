/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Offline Deterministic Voice Command Parser
 */

package com.prime.media.aistudio

import com.prime.media.local.videos.RouteVideos
import com.prime.media.soundstudio.RouteSoundStudio

object DeterministicVoiceParser {

    fun parse(input: String): VoiceCommandAction {
        val query = input.trim().lowercase()

        return when {
            // Speed controls (must be checked before generic 'play')
            query.contains("1.5x") || query.contains("fast") -> VoiceCommandAction.SetSpeed(1.5f)
            query.contains("2x") || query.contains("double speed") -> VoiceCommandAction.SetSpeed(2.0f)
            query.contains("normal speed") || query.contains("1x") -> VoiceCommandAction.SetSpeed(1.0f)

            // Summarizer
            query.contains("summarize") || query.contains("summary") || query.contains("notes") ->
                VoiceCommandAction.SummarizeCurrent

            // Navigation
            query.contains("equalizer") || query.contains("sound studio") || query.contains("sound fx") ->
                VoiceCommandAction.OpenScreen(RouteSoundStudio())
            query.contains("video") || query.contains("movies") || query.contains("cinema") ->
                VoiceCommandAction.OpenScreen(RouteVideos())

            // Bass & Sound Studio controls
            query.contains("bass") -> {
                when {
                    query.contains("boost") || query.contains("increase") || query.contains("more") ->
                        VoiceCommandAction.BoostBass(+20)
                    query.contains("decrease") || query.contains("less") || query.contains("reduce") ->
                        VoiceCommandAction.BoostBass(-20)
                    else -> VoiceCommandAction.SetEqualizerPreset("Bass Boost")
                }
            }

            // Presets
            query.contains("rock") -> VoiceCommandAction.SetEqualizerPreset("Rock")
            query.contains("jazz") -> VoiceCommandAction.SetEqualizerPreset("Jazz")
            query.contains("pop") -> VoiceCommandAction.SetEqualizerPreset("Pop")
            query.contains("classical") -> VoiceCommandAction.SetEqualizerPreset("Classical")
            query.contains("vocal") -> VoiceCommandAction.SetEqualizerPreset("Vocal Clarity")
            query.contains("podcast") -> VoiceCommandAction.SetEqualizerPreset("Podcast")
            query.contains("cinema") -> VoiceCommandAction.SetEqualizerPreset("Cinema")
            query.contains("flat") || query.contains("normal") -> VoiceCommandAction.SetEqualizerPreset("Flat")

            // Playback controls
            query.contains("play") || query.contains("start") || query.contains("resume") -> VoiceCommandAction.Play
            query.contains("pause") || query.contains("stop") -> VoiceCommandAction.Pause
            query.contains("next") || query.contains("skip") -> VoiceCommandAction.SkipNext
            query.contains("previous") || query.contains("prev") || query.contains("back") -> VoiceCommandAction.SkipPrevious

            // Search
            query.startsWith("find ") || query.startsWith("search ") -> {
                val term = query.removePrefix("find ").removePrefix("search ")
                VoiceCommandAction.SearchQuery(term)
            }

            else -> VoiceCommandAction.Unknown(input)
        }
    }
}
