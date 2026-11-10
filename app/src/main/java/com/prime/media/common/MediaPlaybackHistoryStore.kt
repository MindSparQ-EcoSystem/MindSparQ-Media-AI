/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Media Playback History and Progress Store
 */

package com.prime.media.common

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages persistent playback progress and "Recently Viewed" / In-Progress status
 * for Audio and Video media items.
 */
object MediaPlaybackHistoryStore {
    private const val PREFS_NAME = "media_playback_history_v1"
    private const val KEY_PREFIX_POS = "pos_"
    private const val KEY_PREFIX_DUR = "dur_"
    private const val KEY_PREFIX_TIME = "time_"

    data class PlaybackProgress(
        val uri: String,
        val position: Long,
        val duration: Long,
        val timestamp: Long
    ) {
        val fraction: Float
            get() = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f

        /**
         * Returns true if the media was partially played and left midway
         * (played for more than 3 seconds and less than 95% of total duration).
         */
        val isRecentlyViewed: Boolean
            get() = position > 3_000L && fraction in 0.02f..0.95f
    }

    private val _historyFlow = MutableStateFlow<Map<String, PlaybackProgress>>(emptyMap())
    val historyFlow: StateFlow<Map<String, PlaybackProgress>> = _historyFlow.asStateFlow()

    private var initialized = false

    /**
     * Initializes the store from SharedPreferences cache.
     */
    fun init(context: Context) {
        if (initialized) return
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val map = mutableMapOf<String, PlaybackProgress>()
        sp.all.forEach { (key, value) ->
            if (key.startsWith(KEY_PREFIX_POS) && value is Long && value > 0L) {
                val uriStr = key.removePrefix(KEY_PREFIX_POS)
                val pos = value
                val dur = sp.getLong(KEY_PREFIX_DUR + uriStr, 0L)
                val time = sp.getLong(KEY_PREFIX_TIME + uriStr, 0L)
                map[uriStr] = PlaybackProgress(uriStr, pos, dur, time)
            }
        }
        _historyFlow.value = map
        initialized = true
    }

    /**
     * Records or updates the playback progress for a given media URI.
     */
    fun recordProgress(context: Context, uri: Uri?, position: Long, duration: Long) {
        if (uri == null || position <= 0L) return
        val uriStr = uri.toString()
        val now = System.currentTimeMillis()
        val progress = PlaybackProgress(uriStr, position, duration, now)

        val updated = _historyFlow.value.toMutableMap()
        updated[uriStr] = progress
        _historyFlow.value = updated

        // Persist asynchronously
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_PREFIX_POS + uriStr, position)
            .putLong(KEY_PREFIX_DUR + uriStr, duration)
            .putLong(KEY_PREFIX_TIME + uriStr, now)
            .apply()
    }

    /**
     * Retrieves the current progress for a given media URI, if any.
     */
    fun getProgress(uri: Uri?): PlaybackProgress? {
        if (uri == null) return null
        return _historyFlow.value[uri.toString()]
    }

    /**
     * Composable helper to observe all playback history in real-time.
     */
    @Composable
    fun rememberHistoryState(): State<Map<String, PlaybackProgress>> {
        return historyFlow.collectAsState()
    }

    /**
     * Clears progress for a specific item (e.g. after full completion or user dismissal).
     */
    fun clearProgress(context: Context, uri: Uri?) {
        if (uri == null) return
        val uriStr = uri.toString()
        val updated = _historyFlow.value.toMutableMap()
        updated.remove(uriStr)
        _historyFlow.value = updated

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_PREFIX_POS + uriStr)
            .remove(KEY_PREFIX_DUR + uriStr)
            .remove(KEY_PREFIX_TIME + uriStr)
            .apply()
    }
}
