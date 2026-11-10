/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Media View Mode Selector & Thumbnail Size Controller
 */

package com.prime.media.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PhotoSizeSelectActual
import androidx.compose.material.icons.outlined.PhotoSizeSelectSmall
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewStream
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.primex.preferences.Key
import com.primex.preferences.Preferences
import com.primex.preferences.floatPreferenceKey
import com.primex.preferences.stringPreferenceKey
import com.zs.core_ui.AppTheme

/**
 * Supported Media View Modes as specified in the Media View Mode Selector.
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
        description = "Standard vertical rows with metadata",
        icon = Icons.AutoMirrored.Outlined.List,
        isGrid = false,
        defaultThumbnailSizeDp = 56f,
        itemPaddingVerticalDp = 6f,
        columns = 1
    ),
    GRID(
        title = "Grid View",
        description = "Multi-column modern media grid",
        icon = Icons.Outlined.GridView,
        isGrid = true,
        defaultThumbnailSizeDp = 120f,
        itemPaddingVerticalDp = 6f,
        columns = 2
    ),
    COMPACT(
        title = "Compact View",
        description = "High-density list for large media libraries",
        icon = Icons.Outlined.ViewStream,
        isGrid = false,
        defaultThumbnailSizeDp = 40f,
        itemPaddingVerticalDp = 2f,
        columns = 1
    ),
    COMFORTABLE(
        title = "Comfortable View",
        description = "Spacious arrangement with relaxed breathing room",
        icon = Icons.Outlined.ViewAgenda,
        isGrid = false,
        defaultThumbnailSizeDp = 72f,
        itemPaddingVerticalDp = 12f,
        columns = 1
    ),
    LARGE_THUMBNAIL(
        title = "Large Thumbnail View",
        description = "Immersive cards emphasizing visual artwork",
        icon = Icons.Outlined.PhotoSizeSelectActual,
        isGrid = true,
        defaultThumbnailSizeDp = 160f,
        itemPaddingVerticalDp = 8f,
        columns = 2
    ),
    SMALL_THUMBNAIL(
        title = "Small Thumbnail View",
        description = "Minimalist layout with micro-preview badges",
        icon = Icons.Outlined.PhotoSizeSelectSmall,
        isGrid = false,
        defaultThumbnailSizeDp = 34f,
        itemPaddingVerticalDp = 4f,
        columns = 1
    );

    companion object {
        fun fromName(name: String?): MediaViewMode {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LIST
        }
    }
}

/**
 * Shared preferences keys for Media View & Layout Controls.
 */
object MediaLayoutPreferences {
    val KEY_VIEW_MODE = stringPreferenceKey("MindSparQ_media_view_mode", MediaViewMode.LIST.name)
    val KEY_THUMBNAIL_SIZE = floatPreferenceKey("MindSparQ_media_thumbnail_size", 56f)

    @Volatile
    var currentMode: MediaViewMode = MediaViewMode.LIST

    @Volatile
    var currentThumbnailSize: Float = 56f
}

/**
 * Header toggle button opening the View & Layout Controls dialog.
 */
@Composable
fun MediaLayoutToggleButton(
    currentMode: MediaViewMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    IconButton(
        onClick = onClick,
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (colors.isLight) colors.onBackground.copy(alpha = 0.06f) else Color(0xFF281E45)
            )
    ) {
        Icon(
            imageVector = currentMode.icon,
            contentDescription = "View & Layout Controls",
            tint = colors.accent,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Media View Mode Selector and Thumbnail Size Controller dialog.
 */
@Composable
fun MediaViewControlsDialog(
    currentMode: MediaViewMode,
    thumbnailSizeDp: Float,
    onModeSelect: (MediaViewMode) -> Unit,
    onThumbnailSizeChange: (Float) -> Unit,
    onDismissRequest: () -> Unit
) {
    val colors = AppTheme.colors
    var activeMode by remember { mutableStateOf(currentMode) }
    var activeSize by remember { mutableFloatStateOf(thumbnailSizeDp) }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            shape = RoundedCornerShape(24.dp),
            backgroundColor = if (colors.isLight) colors.background(1.dp) else Color(0xFF1C1530),
            elevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "View & Layout Controls",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = colors.onBackground
                        )
                        Text(
                            text = "Media View Mode Selector",
                            fontSize = 12.sp,
                            color = colors.accent
                        )
                    }
                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                if (colors.isLight) colors.onBackground.copy(alpha = 0.08f) else Color(0xFF281E45),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = colors.onBackground,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 6 Layout Mode Options
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(MediaViewMode.entries) { mode ->
                        val isSelected = mode == activeMode
                        val itemBg = if (isSelected) {
                            colors.accent
                        } else {
                            if (colors.isLight) Color(0xFFECE6FB) else Color(0xFF281E45)
                        }
                        val itemBorder = if (isSelected) {
                            colors.accent
                        } else {
                            if (colors.isLight) colors.onBackground.copy(alpha = 0.08f) else colors.accent.copy(alpha = 0.2f)
                        }
                        val textCol = if (isSelected) colors.onAccent else colors.onBackground

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(itemBg)
                                .border(1.dp, itemBorder, RoundedCornerShape(14.dp))
                                .clickable {
                                    activeMode = mode
                                    activeSize = mode.defaultThumbnailSizeDp
                                    onModeSelect(mode)
                                    onThumbnailSizeChange(mode.defaultThumbnailSizeDp)
                                }
                                .padding(10.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = mode.icon,
                                        contentDescription = null,
                                        tint = textCol,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = mode.title,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = textCol,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = mode.description,
                                    fontSize = 10.sp,
                                    color = textCol.copy(alpha = if (isSelected) 0.85f else 0.6f),
                                    lineHeight = 12.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Divider(
                    color = if (colors.isLight) colors.onBackground.copy(alpha = 0.08f) else colors.accent.copy(alpha = 0.15f)
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Thumbnail Size Controller Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Thumbnail Size Controller",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.onBackground
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${activeSize.toInt()} dp",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.accent,
                            modifier = Modifier
                                .background(
                                    colors.accent.copy(alpha = 0.15f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Reset",
                            fontSize = 11.sp,
                            color = colors.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    activeSize = activeMode.defaultThumbnailSizeDp
                                    onThumbnailSizeChange(activeMode.defaultThumbnailSizeDp)
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Slider(
                    value = activeSize,
                    onValueChange = {
                        activeSize = it
                        onThumbnailSizeChange(it)
                    },
                    valueRange = 30f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accent,
                        activeTrackColor = colors.accent,
                        inactiveTrackColor = if (colors.isLight) colors.onBackground.copy(alpha = 0.12f) else Color(0xFF281E45)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Close Button
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    TextButton(
                        onClick = onDismissRequest,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Done",
                            color = colors.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
