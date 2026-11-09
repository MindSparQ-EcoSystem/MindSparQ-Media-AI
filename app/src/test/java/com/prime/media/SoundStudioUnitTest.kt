/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Professional Sound Studio Unit Tests
 */

package com.prime.media

import com.prime.media.soundstudio.STANDARD_BAND_FREQUENCIES_HZ
import com.prime.media.soundstudio.SoundPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundStudioUnitTest {

    @Test
    fun testStandard10BandFrequencies() {
        assertEquals(10, STANDARD_BAND_FREQUENCIES_HZ.size)
        assertEquals(31, STANDARD_BAND_FREQUENCIES_HZ[0])
        assertEquals(62, STANDARD_BAND_FREQUENCIES_HZ[1])
        assertEquals(125, STANDARD_BAND_FREQUENCIES_HZ[2])
        assertEquals(250, STANDARD_BAND_FREQUENCIES_HZ[3])
        assertEquals(500, STANDARD_BAND_FREQUENCIES_HZ[4])
        assertEquals(1000, STANDARD_BAND_FREQUENCIES_HZ[5])
        assertEquals(2000, STANDARD_BAND_FREQUENCIES_HZ[6])
        assertEquals(4000, STANDARD_BAND_FREQUENCIES_HZ[7])
        assertEquals(8000, STANDARD_BAND_FREQUENCIES_HZ[8])
        assertEquals(16000, STANDARD_BAND_FREQUENCIES_HZ[9])
    }

    @Test
    fun testSoundPresetsValidity() {
        SoundPreset.values().forEach { preset ->
            assertEquals("Preset ${preset.title} must have exactly 10 band gains", 10, preset.bandGains.size)
            preset.bandGains.forEach { gainDb ->
                assertTrue(
                    "Gain $gainDb in ${preset.title} must be within ±15 dB range",
                    gainDb in -15f..15f
                )
            }
        }
    }
}

