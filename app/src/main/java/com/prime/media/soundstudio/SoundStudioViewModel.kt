/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Professional Sound Studio ViewModel
 */

package com.prime.media.soundstudio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.core.playback.PlaybackController
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SoundStudioViewModel(
    val audioEngine: AudioEngine,
    private val playbackController: PlaybackController
) : ViewModel() {

    val state: StateFlow<SoundStudioState> = audioEngine.state

    init {
        syncSessionId()
    }

    fun syncSessionId() {
        viewModelScope.launch {
            val sessionId = playbackController.getAudioSessionId()
            if (sessionId > 0) {
                audioEngine.attachSession(sessionId)
            }
        }
    }

    fun setMasterEnabled(enabled: Boolean) = audioEngine.setMasterEnabled(enabled)
    fun setPreset(preset: SoundPreset) = audioEngine.setPreset(preset)
    fun setBandLevel(bandIndex: Int, levelDb: Float) = audioEngine.setBandLevel(bandIndex, levelDb)
    fun setBassBoost(strength: Int) = audioEngine.setBassBoost(strength)
    fun setLoudness(gainMb: Int) = audioEngine.setLoudness(gainMb)
    fun setLimiterEnabled(enabled: Boolean) = audioEngine.setLimiterEnabled(enabled)
}
