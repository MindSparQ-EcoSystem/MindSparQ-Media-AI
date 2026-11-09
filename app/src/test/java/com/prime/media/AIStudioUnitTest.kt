/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - AI Studio Unit Tests
 */

package com.prime.media

import com.prime.media.aistudio.DeterministicVoiceParser
import com.prime.media.aistudio.VoiceCommandAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AIStudioUnitTest {

    @Test
    fun testPlaybackCommands() {
        assertEquals(VoiceCommandAction.Play, DeterministicVoiceParser.parse("play"))
        assertEquals(VoiceCommandAction.Play, DeterministicVoiceParser.parse("please resume playback"))
        assertEquals(VoiceCommandAction.Pause, DeterministicVoiceParser.parse("pause the music"))
        assertEquals(VoiceCommandAction.SkipNext, DeterministicVoiceParser.parse("skip to next song"))
        assertEquals(VoiceCommandAction.SkipPrevious, DeterministicVoiceParser.parse("previous track please"))
    }

    @Test
    fun testBassAndSoundStudioCommands() {
        val bassBoostAction = DeterministicVoiceParser.parse("boost bass slightly")
        assertTrue(bassBoostAction is VoiceCommandAction.BoostBass)
        assertEquals(20, (bassBoostAction as VoiceCommandAction.BoostBass).deltaPercent)

        val rockAction = DeterministicVoiceParser.parse("switch to rock preset")
        assertTrue(rockAction is VoiceCommandAction.SetEqualizerPreset)
        assertEquals("Rock", (rockAction as VoiceCommandAction.SetEqualizerPreset).presetName)

        val jazzAction = DeterministicVoiceParser.parse("jazz preset")
        assertTrue(jazzAction is VoiceCommandAction.SetEqualizerPreset)
        assertEquals("Jazz", (jazzAction as VoiceCommandAction.SetEqualizerPreset).presetName)
    }

    @Test
    fun testSummarizeAndSpeedCommands() {
        assertEquals(VoiceCommandAction.SummarizeCurrent, DeterministicVoiceParser.parse("summarize lecture"))
        assertEquals(VoiceCommandAction.SummarizeCurrent, DeterministicVoiceParser.parse("give me notes"))

        val speedAction = DeterministicVoiceParser.parse("play at 1.5x speed")
        assertTrue(speedAction is VoiceCommandAction.SetSpeed)
        assertEquals(1.5f, (speedAction as VoiceCommandAction.SetSpeed).speed)
    }

    @Test
    fun testApiKeyValidationRejectsBlankAndShortKeys() = kotlinx.coroutines.runBlocking {
        val provider = com.prime.media.aistudio.GeminiAIProvider()
        val blankResult = provider.validateApiKey("")
        assertTrue(blankResult.isFailure)
        assertTrue(blankResult.exceptionOrNull() is IllegalArgumentException)

        val shortResult = provider.validateApiKey("short_key_123")
        assertTrue(shortResult.isFailure)
        assertTrue(shortResult.exceptionOrNull() is IllegalArgumentException)
    }
}

