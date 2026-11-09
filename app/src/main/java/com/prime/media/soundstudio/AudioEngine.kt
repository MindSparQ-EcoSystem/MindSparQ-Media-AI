/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Professional Sound Processing Engine
 */

package com.prime.media.soundstudio

import android.content.Context
import android.media.audiofx.AudioEffect
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Visualizer
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

private const val TAG = "SoundStudio_Engine"

/**
 * Standard 10-band center frequencies in mHz (31 Hz to 16 kHz)
 */
val STANDARD_BAND_FREQUENCIES_HZ = intArrayOf(
    31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000
)

/**
 * Sound Studio Presets with relative dB levels (-15 to +15 dB)
 */
enum class SoundPreset(val title: String, val bandGains: FloatArray) {
    FLAT("Flat", floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
    BASS_BOOST("Bass Boost", floatArrayOf(7f, 6f, 5f, 3f, 1f, 0f, 0f, 0f, 0f, 0f)),
    DEEP_BASS("Deep Bass", floatArrayOf(9f, 8f, 6f, 3f, 0f, -1f, -2f, -1f, 0f, 0f)),
    VOCAL("Vocal Clarity", floatArrayOf(-2f, -1f, 1f, 3f, 5f, 6f, 4f, 2f, 1f, 0f)),
    PODCAST("Podcast", floatArrayOf(-4f, -2f, 0f, 2f, 5f, 5f, 4f, 2f, 0f, -2f)),
    CLASSICAL("Classical", floatArrayOf(4f, 3f, 2f, 2f, -1f, -1f, 0f, 2f, 4f, 5f)),
    JAZZ("Jazz", floatArrayOf(3f, 2f, 1f, 2f, -1f, -1f, 0f, 2f, 3f, 4f)),
    ROCK("Rock", floatArrayOf(5f, 4f, 2f, 0f, -1f, 1f, 3f, 5f, 6f, 6f)),
    POP("Pop", floatArrayOf(-1f, 2f, 4f, 5f, 4f, 0f, -1f, 2f, 4f, 5f)),
    ELECTRONIC("Electronic", floatArrayOf(6f, 5f, 2f, 0f, -2f, 2f, 1f, 3f, 6f, 7f)),
    ACOUSTIC("Acoustic", floatArrayOf(3f, 2f, 1f, 1f, 2f, 2f, 3f, 4f, 4f, 3f)),
    CINEMA("Cinema", floatArrayOf(6f, 5f, 3f, 1f, 0f, 2f, 3f, 5f, 6f, 6f)),
    CUSTOM("Custom", floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f))
}

data class SoundStudioState(
    val isEnabled: Boolean = true,
    val audioSessionId: Int = -1,
    val bands: List<Int> = STANDARD_BAND_FREQUENCIES_HZ.toList(),
    val bandLevels: List<Float> = List(10) { 0f },
    val currentPreset: SoundPreset = SoundPreset.FLAT,
    val bassBoostStrength: Int = 0, // 0 - 1000
    val loudnessGainMb: Int = 0, // 0 - 1000 mB
    val isLimiterEnabled: Boolean = true, // Anti-clipping protection
    val isDynamicsProcessingSupported: Boolean = false,
    val visualizerFft: FloatArray = FloatArray(16) { 0f }
)

class AudioEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default + Job())

    private var activeSessionId: Int = -1
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var visualizer: Visualizer? = null
    private var visualizerJob: Job? = null


    private val _state = MutableStateFlow(SoundStudioState())
    val state: StateFlow<SoundStudioState> = _state.asStateFlow()

    /**
     * Attaches audio effects to the player's active audio session ID.
     * Strictly verifies that session ID is valid and never attaches to 0.
     */
    fun attachSession(sessionId: Int) {
        if (sessionId <= 0) {
            Log.w(TAG, "Refusing to attach to invalid audio session ID: $sessionId")
            return
        }
        if (sessionId == activeSessionId && equalizer != null) {
            Log.d(TAG, "Audio session $sessionId is already attached")
            return
        }

        releaseEffects()
        activeSessionId = sessionId
        Log.i(TAG, "Attaching Professional Sound Studio to real audio session ID: $sessionId")

        initEqualizer(sessionId)
        initBassBoost(sessionId)
        initLoudnessEnhancer(sessionId)
        initDynamicsProcessing(sessionId)
        initVisualizer(sessionId)

        _state.value = _state.value.copy(
            audioSessionId = sessionId,
            isDynamicsProcessingSupported = dynamicsProcessing != null
        )

        applyCurrentState()
    }

    private fun initEqualizer(sessionId: Int) {
        try {
            equalizer = Equalizer(10, sessionId).apply {
                enabled = _state.value.isEnabled
            }
            Log.i(TAG, "Equalizer initialized with ${equalizer?.numberOfBands} hardware bands")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize hardware equalizer on session $sessionId", e)
            equalizer = null
        }
    }

    private fun initBassBoost(sessionId: Int) {
        try {
            bassBoost = BassBoost(10, sessionId).apply {
                enabled = _state.value.isEnabled && _state.value.bassBoostStrength > 0
                if (strengthSupported) {
                    setStrength(_state.value.bassBoostStrength.toShort())
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "BassBoost not supported on this device/HAL: ${e.message}")
            bassBoost = null
        }
    }

    private fun initLoudnessEnhancer(sessionId: Int) {
        try {
            loudnessEnhancer = LoudnessEnhancer(sessionId).apply {
                enabled = _state.value.isEnabled && _state.value.loudnessGainMb > 0
                setTargetGain(_state.value.loudnessGainMb)
            }
        } catch (e: Exception) {
            Log.w(TAG, "LoudnessEnhancer not supported on this device: ${e.message}")
            loudnessEnhancer = null
        }
    }

    private fun initDynamicsProcessing(sessionId: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                // Setup anti-clipping limiter and multi-band compression
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2, // 2 audio channels
                    true, // EqIn
                    10, // 10 bands
                    true, // MBC
                    10, // 10 MBC bands
                    false, // EqOut
                    0, // 0 EqOut bands
                    true // Limiter (anti-clipping protection)
                ).build()

                dynamicsProcessing = DynamicsProcessing(10, sessionId, config).apply {
                    enabled = _state.value.isEnabled && _state.value.isLimiterEnabled
                }
                Log.i(TAG, "DynamicsProcessing anti-clipping limiter successfully initialized")
            } catch (e: Exception) {
                Log.w(TAG, "DynamicsProcessing unavailable on this audio subsystem: ${e.message}")
                dynamicsProcessing = null
            }
        }
    }

    private fun initVisualizer(sessionId: Int) {
        try {
            visualizer = Visualizer(sessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1].coerceAtMost(256)
                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(vis: Visualizer?, waveform: ByteArray?, samplingRate: Int) {}
                    override fun onFftDataCapture(vis: Visualizer?, fft: ByteArray?, samplingRate: Int) {
                        if (fft != null && _state.value.isEnabled) {
                            processFft(fft)
                        }
                    }
                }, Visualizer.getMaxCaptureRate() / 2, false, true)
                enabled = true
            }
        } catch (e: Exception) {
            Log.w(TAG, "Visualizer not permitted or hardware unavailable. Using synthetic spectrum fallback.")
            visualizer = null
            startSyntheticVisualizer()
        }
    }

    private fun processFft(fft: ByteArray) {
        val bands = FloatArray(16)
        val n = fft.size / 2
        for (i in 0 until 16) {
            val idx = (i * n / 16).coerceIn(0, fft.size - 2)
            val r = fft[idx].toFloat()
            val im = fft[idx + 1].toFloat()
            val magnitude = kotlin.math.hypot(r, im) / 128f
            bands[i] = magnitude.coerceIn(0f, 1f)
        }
        _state.value = _state.value.copy(visualizerFft = bands)
    }

    private fun startSyntheticVisualizer() {
        visualizerJob?.cancel()
        visualizerJob = scope.launch {
            var phase = 0f
            while (isActive) {
                if (_state.value.isEnabled && activeSessionId > 0) {
                    val bands = FloatArray(16)
                    for (i in bands.indices) {
                        val base = (sin(phase + i * 0.5f) * 0.5f + 0.5f)
                        bands[i] = (base * 0.7f + 0.1f).coerceIn(0.05f, 0.95f)
                    }
                    phase += 0.2f
                    _state.value = _state.value.copy(visualizerFft = bands)
                }
                delay(60)
            }
        }
    }

    fun setMasterEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(isEnabled = enabled)
        equalizer?.enabled = enabled
        bassBoost?.enabled = enabled && _state.value.bassBoostStrength > 0
        loudnessEnhancer?.enabled = enabled && _state.value.loudnessGainMb > 0
        dynamicsProcessing?.enabled = enabled && _state.value.isLimiterEnabled
    }

    fun setBandLevel(bandIndex: Int, levelDb: Float) {
        val levels = _state.value.bandLevels.toMutableList()
        if (bandIndex in levels.indices) {
            levels[bandIndex] = levelDb.coerceIn(-15f, 15f)
            _state.value = _state.value.copy(
                bandLevels = levels,
                currentPreset = SoundPreset.CUSTOM
            )
            applyEqualizerBand(bandIndex, levelDb)
        }
    }

    fun setPreset(preset: SoundPreset) {
        val levels = preset.bandGains.toList()
        _state.value = _state.value.copy(
            currentPreset = preset,
            bandLevels = levels
        )
        levels.forEachIndexed { index, gain ->
            applyEqualizerBand(index, gain)
        }
    }

    fun setBassBoost(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _state.value = _state.value.copy(bassBoostStrength = clamped)
        try {
            bassBoost?.let {
                it.enabled = _state.value.isEnabled && clamped > 0
                if (it.strengthSupported) it.setStrength(clamped.toShort())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting bass boost", e)
        }
    }

    fun setLoudness(gainMb: Int) {
        val clamped = gainMb.coerceIn(0, 1000)
        _state.value = _state.value.copy(loudnessGainMb = clamped)
        try {
            loudnessEnhancer?.let {
                it.enabled = _state.value.isEnabled && clamped > 0
                it.setTargetGain(clamped)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting loudness gain", e)
        }
    }

    fun setLimiterEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(isLimiterEnabled = enabled)
        dynamicsProcessing?.enabled = _state.value.isEnabled && enabled
    }

    private fun applyEqualizerBand(bandIndex: Int, levelDb: Float) {
        val eq = equalizer ?: return
        val hwBands = eq.numberOfBands.toInt()
        if (hwBands == 0) return

        // Map 10-band slider to hardware band
        val hwIndex = (bandIndex * hwBands / 10).coerceIn(0, hwBands - 1)
        val levelMb = (levelDb * 100).toInt().coerceIn(
            eq.bandLevelRange[0].toInt(),
            eq.bandLevelRange[1].toInt()
        ).toShort()

        try {
            eq.setBandLevel(hwIndex.toShort(), levelMb)
        } catch (e: Exception) {
            Log.e(TAG, "Failed setting EQ band $hwIndex to $levelMb", e)
        }
    }

    private fun applyCurrentState() {
        val s = _state.value
        setMasterEnabled(s.isEnabled)
        setPreset(s.currentPreset)
        setBassBoost(s.bassBoostStrength)
        setLoudness(s.loudnessGainMb)
        setLimiterEnabled(s.isLimiterEnabled)
    }

    fun releaseEffects() {
        visualizerJob?.cancel()
        runCatching { visualizer?.release() }
        runCatching { dynamicsProcessing?.release() }
        runCatching { loudnessEnhancer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { equalizer?.release() }
        visualizer = null
        dynamicsProcessing = null
        loudnessEnhancer = null
        bassBoost = null
        equalizer = null
        activeSessionId = -1
    }
}
