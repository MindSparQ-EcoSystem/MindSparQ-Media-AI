/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Apple-Inspired Unified View Options & Auto-Switching Engine
 */

package com.prime.media.common

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.PhotoSizeSelectActual
import androidx.compose.material.icons.outlined.PhotoSizeSelectSmall
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewStream
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zs.core_ui.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Six distinct Media View Modes as specified in the Media Library Navigation & View Options Redesign.
 */
enum class MediaViewMode(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val isGrid: Boolean,
    val defaultThumbnailSizeDp: Float,
    val itemPaddingVerticalDp: Float,
    val columns: Int
) {
    LIST(
        title = "List View",
        description = "Traditional vertical media list",
        icon = Icons.AutoMirrored.Outlined.List,
        isGrid = false,
        defaultThumbnailSizeDp = 56f,
        itemPaddingVerticalDp = 6f,
        columns = 1
    ),
    GRID(
        title = "Grid View",
        description = "Multiple media items arranged in a grid",
        icon = Icons.Outlined.GridView,
        isGrid = true,
        defaultThumbnailSizeDp = 115f,
        itemPaddingVerticalDp = 6f,
        columns = 2
    ),
    COMPACT(
        title = "Compact View",
        description = "Smaller items with reduced spacing",
        icon = Icons.Outlined.ViewStream,
        isGrid = false,
        defaultThumbnailSizeDp = 36f,
        itemPaddingVerticalDp = 2f,
        columns = 1
    ),
    COMFORTABLE(
        title = "Comfortable View",
        description = "Balanced spacing and readable information",
        icon = Icons.Outlined.ViewAgenda,
        isGrid = false,
        defaultThumbnailSizeDp = 68f,
        itemPaddingVerticalDp = 12f,
        columns = 1
    ),
    LARGE_THUMBNAIL(
        title = "Large Thumbnail View",
        description = "Large media thumbnails with visual emphasis",
        icon = Icons.Outlined.PhotoSizeSelectActual,
        isGrid = true,
        defaultThumbnailSizeDp = 180f,
        itemPaddingVerticalDp = 8f,
        columns = 1
    ),
    SMALL_THUMBNAIL(
        title = "Small Thumbnail View",
        description = "Smaller thumbnails with more visible items",
        icon = Icons.Outlined.PhotoSizeSelectSmall,
        isGrid = true,
        defaultThumbnailSizeDp = 75f,
        itemPaddingVerticalDp = 4f,
        columns = 3
    );

    companion object {
        fun fromName(name: String?): MediaViewMode {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LIST
        }
    }
}

/**
 * Robust persistence mechanism for Media View Options across app restarts.
 */
object MediaLayoutPreferences {
    private const val PREFS_NAME = "mindsparq_media_layout_prefs"
    private const val KEY_VIEW_MODE_STR = "key_media_view_mode"
    private const val KEY_ACTIVE_TAB = "key_media_library_active_tab"

    @Volatile
    private var _cachedMode: MediaViewMode? = null
    @Volatile
    private var _cachedTab: Int? = null

    var currentMode: MediaViewMode
        get() = _cachedMode ?: MediaViewMode.LIST
        set(value) {
            _cachedMode = value
        }

    var currentThumbnailSize: Float = 56f

    fun getPersistedMode(context: Context): MediaViewMode {
        if (_cachedMode != null) return _cachedMode!!
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = sp.getString(KEY_VIEW_MODE_STR, MediaViewMode.LIST.name)
        val mode = MediaViewMode.fromName(saved)
        _cachedMode = mode
        return mode
    }

    fun persistMode(context: Context, mode: MediaViewMode) {
        _cachedMode = mode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_VIEW_MODE_STR, mode.name)
            .apply()
    }

    fun getPersistedActiveTab(context: Context): Int {
        if (_cachedTab != null) return _cachedTab!!
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val tab = sp.getInt(KEY_ACTIVE_TAB, 0)
        _cachedTab = tab
        return tab
    }

    fun persistActiveTab(context: Context, tab: Int) {
        _cachedTab = tab
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_ACTIVE_TAB, tab)
            .apply()
    }
}

/**
 * EXACTLY ONE Main "View Options" Button supporting two interactions:
 * 1. Normal Click: Opens the View Options Dropdown with all six modes.
 * 2. Press & Hold: Cycles automatically through all six view modes every 1 second after 500ms.
 */
@Composable
fun ViewOptionsButton(
    currentMode: MediaViewMode,
    onModeChange: (MediaViewMode) -> Unit,
    modifier: Modifier = Modifier,
    onAutoSwitchStateChange: ((Boolean, MediaViewMode) -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = AppTheme.colors
    val isLight = colors.isLight
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var isMenuExpanded by remember { mutableStateOf(false) }
    var isHolding by remember { mutableStateOf(false) }

    val buttonBg = if (isLight) Color(0xFFECE6FB).copy(alpha = 0.85f) else Color(0xFF281E45)
    val buttonBorder = if (isLight) Color(0xFFDFD8F3) else Color(0xFF3D2E68)

    Box(modifier = modifier) {
        Surface(
            shape = CircleShape,
            color = buttonBg,
            border = BorderStroke(1.dp, buttonBorder),
            elevation = 2.dp,
            modifier = Modifier
                .clip(CircleShape)
                .semantics {
                    role = Role.Button
                    contentDescription = "View Options"
                }
                .pointerInput(currentMode) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var holdTriggered = false

                        val holdJob = coroutineScope.launch {
                            delay(500) // Initial hold threshold
                            holdTriggered = true
                            isHolding = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                            // Start automatic view switching sequence
                            var currentIdx = MediaViewMode.entries.indexOf(currentMode)
                            while (isActive) {
                                currentIdx = (currentIdx + 1) % MediaViewMode.entries.size
                                val nextMode = MediaViewMode.entries[currentIdx]
                                onModeChange(nextMode)
                                MediaLayoutPreferences.persistMode(context, nextMode)
                                onAutoSwitchStateChange?.invoke(true, nextMode)
                                delay(1000) // 1-second interval
                            }
                        }

                        val up = waitForUpOrCancellation()
                        holdJob.cancel()

                        if (isHolding) {
                            isHolding = false
                            onAutoSwitchStateChange?.invoke(false, currentMode)
                        }

                        // If user released before the hold threshold, handle normal click
                        if (up != null && !holdTriggered) {
                            isMenuExpanded = true
                        }
                    }
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = currentMode.icon,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "View Options",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Apple-Inspired Dropdown Menu with all Six View Modes
        DropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = { isMenuExpanded = false },
            modifier = Modifier
                .widthIn(min = 250.dp, max = 290.dp)
                .background(
                    if (isLight) Color.White else Color(0xFF1C1530),
                    RoundedCornerShape(16.dp)
                )
                .border(
                    1.dp,
                    if (isLight) Color(0xFFECE6FB) else Color(0xFF281E45),
                    RoundedCornerShape(16.dp)
                )
        ) {
            Text(
                text = "VIEW OPTIONS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.accent,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Divider(
                color = if (isLight) Color(0xFFECE6FB) else Color(0xFF281E45),
                thickness = 0.5.dp
            )

            MediaViewMode.entries.forEach { mode ->
                val isSelected = mode == currentMode
                DropdownMenuItem(
                    onClick = {
                        onModeChange(mode)
                        MediaLayoutPreferences.persistMode(context, mode)
                        isMenuExpanded = false
                    },
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) colors.accent.copy(alpha = 0.12f) else Color.Transparent
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = mode.icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.accent else colors.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (isSelected) colors.accent else colors.onBackground
                            )
                            Text(
                                text = mode.description,
                                fontSize = 10.sp,
                                color = colors.onBackground.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Selected",
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Visual Feedback HUD indicator floating during Automatic View Switching.
 */
@Composable
fun AutoSwitchingIndicator(
    isSwitching: Boolean,
    activeMode: MediaViewMode,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val isLight = colors.isLight

    AnimatedVisibility(
        visible = isSwitching,
        enter = fadeIn(tween(180)) + slideInVertically(initialOffsetY = { -it / 2 }),
        exit = fadeOut(tween(140)) + slideOutVertically(targetOffsetY = { -it / 2 }),
        modifier = modifier
    ) {
        Surface(
            shape = CircleShape,
            color = if (isLight) Color.White.copy(alpha = 0.95f) else Color(0xFF1C1530).copy(alpha = 0.95f),
            border = BorderStroke(1.dp, if (isLight) Color(0xFFECE6FB) else Color(0xFF281E45)),
            elevation = 8.dp,
            modifier = Modifier
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = activeMode.icon,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Auto Switching: ${activeMode.title}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.accent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(
                            if (isLight) Color(0xFFFF6FA5) else Color(0xFFFF79C6),
                            CircleShape
                        )
                )
            }
        }
    }
}
