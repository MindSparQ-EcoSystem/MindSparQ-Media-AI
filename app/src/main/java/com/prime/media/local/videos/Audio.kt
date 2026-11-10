/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Apple-Inspired Audio Library Item & Grid Card Views
 */

package com.prime.media.local.videos

import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import com.prime.media.common.MediaPlaybackHistoryStore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.prime.media.R
import com.prime.media.common.menu.Action
import com.primex.core.SignalWhite
import com.primex.core.rememberVectorPainter
import com.primex.core.textResource
import com.primex.core.withSpanStyle
import com.primex.material2.DropDownMenuItem
import com.primex.material2.Label
import com.primex.material2.ListTile
import com.primex.material2.Text
import com.primex.material2.menu.DropDownMenu2
import com.zs.core.store.Audio
import com.zs.core.store.MediaProvider
import com.zs.core.util.PathUtils
import com.zs.core_ui.AppTheme
import com.zs.core_ui.ContentPadding as CP

/**
 * Extracts a clean audio format badge string (e.g., MP3, FLAC, WAV, AAC, M4A).
 */
private fun getAudioFormatBadge(audio: Audio): String {
    val mime = audio.mimeType.lowercase()
    return when {
        mime.contains("flac") -> "FLAC"
        mime.contains("mp3") || mime.contains("mpeg") -> "MP3"
        mime.contains("wav") -> "WAV"
        mime.contains("aac") -> "AAC"
        mime.contains("ogg") || mime.contains("opus") -> "OGG"
        mime.contains("m4a") -> "M4A"
        else -> audio.path.substringAfterLast(".", "").uppercase().take(4).ifEmpty { "AUDIO" }
    }
}

/**
 * Clean Artwork display with fallback music icon.
 */
@Composable
private fun AudioArtworkView(
    audio: Audio,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = AppTheme.colors
    var hasError by remember(audio.id) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(
            if (colors.isLight) Color(0xFFECE6FB) else Color(0xFF281E45),
            RoundedCornerShape(8.dp)
        ),
        contentAlignment = Alignment.Center
    ) {
        if (!hasError) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(audio.artworkUri)
                    .crossfade(true)
                    .build(),
                contentDescription = audio.name,
                contentScale = ContentScale.Crop,
                onError = { hasError = true },
                modifier = Modifier.fillMaxSize()
            )
        }
        if (hasError) {
            Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Represents the [Audio] list item with dynamic thumbnail sizing and density padding.
 */
@Composable
fun AudioItem(
    value: Audio,
    actions: List<Action>,
    onAction: (action: Action?, value: Audio) -> Unit,
    modifier: Modifier = Modifier,
    thumbnailSize: DpSize = DpSize(56.dp, 56.dp),
    verticalPadding: Dp = CP.medium
) {
    val historyState by MediaPlaybackHistoryStore.rememberHistoryState()
    val progress = historyState[value.uri.toString()]
    val isRecentlyViewed = progress?.isRecentlyViewed == true
    val colors = AppTheme.colors
    val isLight = colors.isLight
    val context = LocalContext.current
    val formatTag = remember(value.id) { getAudioFormatBadge(value) }
    val displayArtist = if (value.artist == MediaProvider.UNKNOWN_STRING || value.artist.isBlank()) null else value.artist
    val displayAlbum = if (value.album == MediaProvider.UNKNOWN_STRING || value.album.isBlank()) null else value.album

    ListTile(
        overline = {
            Label(
                value.name,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = AppTheme.typography.bodyMedium
            )
        },
        headline = {
            val subtitleText = when {
                displayArtist != null && displayAlbum != null -> "$displayArtist · $displayAlbum"
                displayArtist != null -> displayArtist
                displayAlbum != null -> displayAlbum
                else -> PathUtils.parent(value.path)
            }
            Text(
                subtitleText,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = AppTheme.typography.caption,
                modifier = Modifier.padding(vertical = (verticalPadding / 3).coerceAtLeast(1.dp)),
                color = LocalContentColor.current.copy(ContentAlpha.medium)
            )
        },
        subtitle = {
            val color = if (colors.isLight) colors.accent else colors.onBackground
            Label(
                buildAnnotatedString {
                    withSpanStyle(color.copy(ContentAlpha.medium), background = color.copy(0.12f)) {
                        append(" $formatTag ")
                    }
                    append("  ")
                    withSpanStyle(color.copy(ContentAlpha.medium), background = color.copy(0.12f)) {
                        append(" ${Formatter.formatShortFileSize(context, value.size)} ")
                    }
                },
                fontWeight = FontWeight.SemiBold,
                style = AppTheme.typography.caption2
            )
        },
        modifier = Modifier
            .clip(AppTheme.shapes.small)
            .then(
                if (isRecentlyViewed) {
                    Modifier
                        .background(
                            if (isLight) Color(0xFFF3EDFC) else Color(0xFF261D42),
                            AppTheme.shapes.small
                        )
                        .border(
                            BorderStroke(1.dp, colors.accent.copy(alpha = 0.65f)),
                            AppTheme.shapes.small
                        )
                        .padding(horizontal = 6.dp)
                } else Modifier
            )
            .clickable { onAction(null, value) }
            .then(modifier),
        padding = PaddingValues(horizontal = 0.dp, vertical = verticalPadding),
        leading = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .size(thumbnailSize)
            ) {
                AudioArtworkView(
                    audio = value,
                    modifier = Modifier.fillMaxSize()
                )

                // Recent Viewed badge & progress overlay
                if (isRecentlyViewed) {
                    Surface(
                        shape = RoundedCornerShape(3.dp),
                        color = colors.accent,
                        modifier = Modifier
                            .padding(start = 2.dp, top = 2.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "Recent",
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                        )
                    }

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.Black.copy(0.45f))
                            .align(Alignment.BottomCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.fraction)
                                .fillMaxHeight()
                                .background(colors.accent)
                        )
                    }
                }

                if (thumbnailSize.height >= 48.dp) {
                    Label(
                        " ${android.text.format.DateUtils.formatElapsedTime(value.duration.toLong() / 1000)} ",
                        modifier = Modifier
                            .padding(end = 3.dp, bottom = 3.dp)
                            .background(Color.Black.copy(0.68f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                            .align(Alignment.BottomEnd),
                        color = Color.SignalWhite,
                        style = AppTheme.typography.caption2.copy(fontSize = 9.sp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        trailing = {
            var expanded by remember { mutableStateOf(false) }
            IconButton(onClick = { expanded = !expanded }) {
                Icon(imageVector = Icons.Outlined.MoreVert, contentDescription = "more")
                DropDownMenu2(
                    expanded,
                    onDismissRequest = { expanded = false },
                    shape = AppTheme.shapes.compact,
                    elevation = 9.dp,
                    modifier = Modifier.scale(0.95f),
                    border = if (colors.isLight) null else BorderStroke(
                        0.5.dp,
                        colors.background(20.dp)
                    ),
                    content = {
                        actions.forEach { action ->
                            DropDownMenuItem(
                                title = textResource(action.label),
                                icon = rememberVectorPainter(action.icon!!),
                                enabled = action.enabled,
                                modifier = Modifier.widthIn(min = 170.dp),
                                onClick = {
                                    onAction(action, value)
                                    expanded = false
                                }
                            )
                        }
                    }
                )
            }
        }
    )
}

/**
 * Grid arrangement card for [Audio] items with album artwork and metadata.
 */
@Composable
fun AudioGridCard(
    value: Audio,
    actions: List<Action>,
    onAction: (action: Action?, value: Audio) -> Unit,
    modifier: Modifier = Modifier,
    thumbnailHeight: Dp = 110.dp
) {
    val historyState by MediaPlaybackHistoryStore.rememberHistoryState()
    val progress = historyState[value.uri.toString()]
    val isRecentlyViewed = progress?.isRecentlyViewed == true
    val colors = AppTheme.colors
    val isLight = colors.isLight
    val context = LocalContext.current
    val formatTag = remember(value.id) { getAudioFormatBadge(value) }

    Card(
        shape = RoundedCornerShape(14.dp),
        backgroundColor = if (isRecentlyViewed) {
            if (isLight) Color(0xFFF3EDFC) else Color(0xFF261D42)
        } else {
            if (isLight) colors.background(1.dp) else Color(0xFF1C1530)
        },
        border = BorderStroke(
            if (isRecentlyViewed) 1.5.dp else 1.dp,
            if (isRecentlyViewed) colors.accent else if (isLight) colors.onBackground.copy(alpha = 0.08f) else colors.accent.copy(alpha = 0.2f)
        ),
        elevation = if (isRecentlyViewed) 4.dp else 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onAction(null, value) }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(thumbnailHeight)
            ) {
                AudioArtworkView(
                    audio = value,
                    modifier = Modifier.fillMaxSize()
                )
                // If recently viewed, show Recent Viewed tag on top left
                if (isRecentlyViewed) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = colors.accent,
                        modifier = Modifier
                            .padding(start = 6.dp, top = 6.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Recent Viewed",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Progress bar line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .background(Color.Black.copy(0.5f))
                            .align(Alignment.BottomCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.fraction)
                                .fillMaxHeight()
                                .background(colors.accent)
                        )
                    }
                } else {
                    // Format Badge (Top Left)
                    Label(
                        text = " $formatTag ",
                        modifier = Modifier
                            .padding(start = 6.dp, top = 6.dp)
                            .background(colors.accent.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                            .align(Alignment.TopStart),
                        color = Color.White,
                        style = AppTheme.typography.caption2.copy(fontSize = 9.sp),
                        fontWeight = FontWeight.Bold
                    )
                }
                // Duration Badge (Bottom Right)
                Label(
                    " ${android.text.format.DateUtils.formatElapsedTime(value.duration.toLong() / 1000)} ",
                    modifier = Modifier
                        .padding(end = 4.dp, bottom = 4.dp)
                        .background(Color.Black.copy(0.68f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .align(Alignment.BottomEnd),
                    color = Color.SignalWhite,
                    style = AppTheme.typography.caption2,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = value.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = AppTheme.typography.bodyMedium,
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                val artistText = if (value.artist == MediaProvider.UNKNOWN_STRING || value.artist.isBlank()) {
                    Formatter.formatShortFileSize(context, value.size)
                } else {
                    "${value.artist} · ${Formatter.formatShortFileSize(context, value.size)}"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = artistText,
                        style = AppTheme.typography.caption2,
                        color = colors.onBackground.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    var expanded by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "more",
                            modifier = Modifier.size(16.dp),
                            tint = colors.onBackground
                        )
                        DropDownMenu2(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            shape = AppTheme.shapes.compact,
                            content = {
                                actions.forEach { action ->
                                    DropDownMenuItem(
                                        title = textResource(action.label),
                                        icon = rememberVectorPainter(action.icon!!),
                                        enabled = action.enabled,
                                        onClick = {
                                            onAction(action, value)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
