/*
 * Copyright 2026 MindSparQ Education and Technology
 */
package com.zs.core.playback

import android.content.Context
import android.os.Build

enum class NotificationAction(
    val id: String,
    val title: String
) {
    SHUFFLE("shuffle", "Shuffle"),
    REPEAT("repeat", "Repeat"),
    FAVORITE("favorite", "Favorite"),
    SEEK_BACK("seek_back", "Seek back 10 seconds"),
    SEEK_FORWARD("seek_forward", "Seek forward 10 seconds"),
    SPEED("speed", "Playback speed"),
    SLEEP_TIMER("sleep_timer", "Sleep timer"),
    STOP("stop", "Stop"),
    QUEUE("queue", "Open queue"),
    LYRICS("lyrics", "Lyrics"),
    AUDIO_OUTPUT("audio_output", "Audio output")
}

data class NotificationPreferences(
    val enabled: Boolean = true,
    val showArtwork: Boolean = true,
    val showProgress: Boolean = true,
    val showPrevious: Boolean = true,
    val showPlayPause: Boolean = true,
    val showNext: Boolean = true,
    val compactLayout: Boolean = true,
    val expandedLayout: Boolean = true,
    val actions: List<NotificationAction> = NotificationAction.entries
        .filter {
            it != NotificationAction.AUDIO_OUTPUT || Build.VERSION.SDK_INT >= 35
        } - NotificationAction.STOP
)

object NotificationPreferencesStore {
    const val PREFERENCES_NAME = "notification_prefs"
    const val KEY_ENABLED = "enabled"
    const val KEY_SHOW_ARTWORK = "show_artwork"
    const val KEY_SHOW_PROGRESS = "show_progress"
    const val KEY_SHOW_PREVIOUS = "show_previous"
    const val KEY_SHOW_PLAY_PAUSE = "show_play_pause"
    const val KEY_SHOW_NEXT = "show_next"
    const val KEY_COMPACT_LAYOUT = "compact_layout"
    const val KEY_EXPANDED_LAYOUT = "expanded_layout"
    const val KEY_ACTIONS = "actions"

    fun read(context: Context): NotificationPreferences {
        val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        val savedIds = preferences.getString(KEY_ACTIONS, null)
            ?.split('|')
            ?.distinct()
        val default = NotificationPreferences()

        return NotificationPreferences(
            enabled = preferences.getBoolean(KEY_ENABLED, default.enabled),
            showArtwork = preferences.getBoolean(KEY_SHOW_ARTWORK, default.showArtwork),
            showProgress = preferences.getBoolean(KEY_SHOW_PROGRESS, default.showProgress),
            showPrevious = preferences.getBoolean(KEY_SHOW_PREVIOUS, default.showPrevious),
            showPlayPause = preferences.getBoolean(KEY_SHOW_PLAY_PAUSE, default.showPlayPause),
            showNext = preferences.getBoolean(KEY_SHOW_NEXT, default.showNext),
            compactLayout = preferences.getBoolean(KEY_COMPACT_LAYOUT, default.compactLayout),
            expandedLayout = preferences.getBoolean(KEY_EXPANDED_LAYOUT, default.expandedLayout),
            actions = savedIds?.mapNotNull { id ->
                NotificationAction.entries.firstOrNull {
                    it.id == id && (it != NotificationAction.AUDIO_OUTPUT || Build.VERSION.SDK_INT >= 35)
                }
            } ?: default.actions
        )
    }

    fun write(context: Context, value: NotificationPreferences) {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, value.enabled)
            .putBoolean(KEY_SHOW_ARTWORK, value.showArtwork)
            .putBoolean(KEY_SHOW_PROGRESS, value.showProgress)
            .putBoolean(KEY_SHOW_PREVIOUS, value.showPrevious)
            .putBoolean(KEY_SHOW_PLAY_PAUSE, value.showPlayPause)
            .putBoolean(KEY_SHOW_NEXT, value.showNext)
            .putBoolean(KEY_COMPACT_LAYOUT, value.compactLayout)
            .putBoolean(KEY_EXPANDED_LAYOUT, value.expandedLayout)
            .putString(KEY_ACTIONS, value.actions.distinct().joinToString("|") { it.id })
            .apply()
    }
}
