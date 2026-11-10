/*
 * Copyright 2024 Zakir Sheikh
 *
 * Created by Zakir Sheikh on 16-11-2024.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prime.media.R
import com.prime.media.common.MediaPlaybackHistoryStore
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
import com.zs.core.store.Video
import com.zs.core.util.PathUtils
import com.zs.core_ui.AppTheme
import com.zs.core_ui.AppTheme.colors
import coil.compose.rememberAsyncImagePainter as AsyncPainter
import com.zs.core_ui.ContentPadding as CP

private const val TAG = "Video"

private val ITEM_PADDING = PaddingValues(horizontal = 0.dp, vertical = CP.medium)
private val THUMBNAIL_SIZE = DpSize(128.dp, 72.dp)

/**
 * Represents the [Video] list item with dynamic thumbnail sizing and density padding.
 */
@Composable
fun Video(
    value: Video,
    actions: List<Action>,
    onAction: (action: Action?, value: Video) -> Unit,
    modifier: Modifier = Modifier,
    thumbnailSize: DpSize = THUMBNAIL_SIZE,
    verticalPadding: Dp = CP.medium
) {
    val historyState by MediaPlaybackHistoryStore.rememberHistoryState()
    val progress = historyState[value.contentUri.toString()]
    val isRecentlyViewed = progress?.isRecentlyViewed == true
    val colors = AppTheme.colors
    val isLight = colors.isLight

    ListTile(
        // Title
        overline = {
            Label(
                value.name,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = AppTheme.typography.bodyMedium
            )
        },
        // Path
        headline = {
            Text(
                PathUtils.parent(value.path),
                overflow = TextOverflow.StartEllipsis,
                maxLines = 1,
                style = AppTheme.typography.caption,
                modifier = Modifier.padding(vertical = (verticalPadding / 3).coerceAtLeast(1.dp)),
                color = LocalContentColor.current.copy(ContentAlpha.medium)
            )
        },
        // Properties
        subtitle = {
            val ctx = LocalContext.current
            val color =
                if (AppTheme.colors.isLight) AppTheme.colors.accent else AppTheme.colors.onBackground
            Label(
                buildAnnotatedString {
                    withSpanStyle(color.copy(ContentAlpha.medium), background = color.copy(0.12f)) {
                        append(" ${Formatter.formatShortFileSize(ctx, value.size)} ")
                    }
                    append("  ")
                    withSpanStyle(color.copy(ContentAlpha.medium), background = color.copy(0.12f)) {
                        append(" ")
                        append(stringResource(R.string.postfix_p_s, value.height))
                        append(" ")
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
            // Thumbnail
            Box(
                modifier = Modifier
                    .clip(AppTheme.shapes.compact)
                    .size(thumbnailSize),
                content = {
                    // Thumbnail
                    Image(
                        AsyncPainter(value.contentUri),
                        contentDescription = value.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    // Recent Viewed badge overlay
                    if (isRecentlyViewed) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = colors.accent,
                            modifier = Modifier
                                .padding(start = 3.dp, top = 3.dp)
                                .align(Alignment.TopStart)
                        ) {
                            Text(
                                text = "Recent Viewed",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }

                        // Progress line bar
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

                    // Duration
                    Label(
                        " ${android.text.format.DateUtils.formatElapsedTime(value.duration / 1000)} ",
                        modifier = Modifier
                            .padding(end = 4.dp, bottom = 4.dp)
                            .background(Color.Black.copy(0.65f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                            .align(Alignment.BottomEnd),
                        color = Color.SignalWhite,
                        style = AppTheme.typography.caption2,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        },
        trailing = {
            var expanded by remember { mutableStateOf(false) }
            IconButton(onClick = { expanded = !expanded }) {
                // icon
                Icon(imageVector = Icons.Outlined.MoreVert, contentDescription = "more")
                // menu
                DropDownMenu2(
                    expanded,
                    onDismissRequest = { expanded = false },
                    shape = AppTheme.shapes.compact,
                    elevation = 9.dp,
                    modifier = Modifier.scale(0.95f),
                    //  backgroundColor = Color.Transparent,
                    border = if (AppTheme.colors.isLight) null else BorderStroke(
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
 * Grid arrangement card for [Video] items with top artwork and bottom metadata.
 */
@Composable
fun VideoGridCard(
    value: Video,
    actions: List<Action>,
    onAction: (action: Action?, value: Video) -> Unit,
    modifier: Modifier = Modifier,
    thumbnailHeight: Dp = 110.dp
) {
    val historyState by MediaPlaybackHistoryStore.rememberHistoryState()
    val progress = historyState[value.contentUri.toString()]
    val isRecentlyViewed = progress?.isRecentlyViewed == true
    val colors = AppTheme.colors
    val isLight = colors.isLight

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
                Image(
                    AsyncPainter(value.contentUri),
                    contentDescription = value.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Recent Viewed badge overlay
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

                    // Progress bar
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
                }
                Label(
                    " ${android.text.format.DateUtils.formatElapsedTime(value.duration / 1000)} ",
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val ctx = LocalContext.current
                    Text(
                        text = Formatter.formatShortFileSize(ctx, value.size) + " · ${value.height}p",
                        style = AppTheme.typography.caption2,
                        color = colors.onBackground.copy(alpha = 0.65f),
                        maxLines = 1,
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
