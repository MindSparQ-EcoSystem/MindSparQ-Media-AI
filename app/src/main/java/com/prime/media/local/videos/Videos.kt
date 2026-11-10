/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Apple-Inspired Videos Library with Unified View Options
 */

@file:OptIn(ExperimentalMaterialApi::class)

package com.prime.media.local.videos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.prime.media.R
import com.prime.media.common.AutoSwitchingIndicator
import com.prime.media.common.Filters
import com.prime.media.common.ListHeader
import com.prime.media.common.Mapped
import com.prime.media.common.MediaLayoutPreferences
import com.prime.media.common.MediaViewMode
import com.prime.media.common.ViewOptionsButton
import com.prime.media.common.emit
import com.prime.media.common.menu.Action
import com.prime.media.console.RouteConsole
import com.prime.media.old.common.LocalNavController
import com.primex.core.drawHorizontalDivider
import com.primex.core.fadingEdge
import com.primex.core.findActivity
import com.primex.core.plus
import com.zs.core.store.Video
import com.zs.core_ui.AppTheme
import com.zs.core_ui.adaptive.TwoPane
import com.zs.core_ui.adaptive.contentInsets
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.PaddingValues as Padding
import com.zs.core_ui.ContentPadding as CP

private val C_PADDING = Padding(CP.normal)

/**
 * Clean, Apple-inspired Media Library Header with Title and ONE Unified View Options Button.
 * Replaces old NeumorphicTopAppBar, removing redundant back buttons and legacy navigation elements.
 */
@Composable
private fun MediaLibraryHeader(
    currentMode: MediaViewMode,
    onModeChange: (MediaViewMode) -> Unit,
    onAutoSwitchStateChange: (Boolean, MediaViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.videos),
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = AppTheme.colors.onBackground
        )

        // EXACTLY ONE Main View Options Button
        ViewOptionsButton(
            currentMode = currentMode,
            onModeChange = onModeChange,
            onAutoSwitchStateChange = onAutoSwitchStateChange
        )
    }
}

/**
 * List rendering content
 */
private fun LazyListScope.content(
    data: Mapped<Video>,
    actions: List<Action>,
    onAction: (action: Action?, video: Video) -> Unit,
    thumbnailSize: DpSize,
    verticalPadding: Float
) {
    for ((header, values) in data) {
        if (header.isNotBlank())
            stickyHeader(
                header,
                contentType = "header",
                content = {
                    ListHeader(
                        header,
                        modifier = Modifier.animateItem()
                    )
                }
            )
        items(
            values,
            key = Video::id,
            contentType = { "album" },
            itemContent = {
                Video(
                    value = it,
                    modifier = Modifier.animateItem(),
                    actions = actions,
                    onAction = onAction,
                    thumbnailSize = thumbnailSize,
                    verticalPadding = verticalPadding.dp
                )
            }
        )
    }
}

@Composable
fun Videos(viewState: VideosViewState) {
    val context = LocalContext.current
    val inAppNavBarInsets = WindowInsets.contentInsets

    // Restores and maintains persistent view mode across application restarts
    var viewMode by remember {
        mutableStateOf(MediaLayoutPreferences.getPersistedMode(context))
    }

    // State for visual feedback during press & hold auto-switching
    var isAutoSwitching by remember { mutableStateOf(false) }
    var autoSwitchingMode by remember { mutableStateOf(viewMode) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Floating HUD indicator displayed during press-and-hold automatic view switching
        AutoSwitchingIndicator(
            isSwitching = isAutoSwitching,
            activeMode = autoSwitchingMode,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 60.dp)
                .zIndex(10f)
        )

        TwoPane(
            topBar = {
                MediaLibraryHeader(
                    currentMode = viewMode,
                    onModeChange = { newMode ->
                        viewMode = newMode
                        MediaLayoutPreferences.persistMode(context, newMode)
                    },
                    onAutoSwitchStateChange = { isSwitching, activeMode ->
                        isAutoSwitching = isSwitching
                        autoSwitchingMode = activeMode
                        if (isSwitching) {
                            viewMode = activeMode
                        }
                    },
                    modifier = Modifier
                        .statusBarsPadding()
                        .drawHorizontalDivider(color = AppTheme.colors.onBackground.copy(alpha = 0.08f))
                        .padding(bottom = CP.small)
                )
            },
            primary = {
                val data by viewState.data.collectAsState()
                val navController = LocalNavController.current
                val onAction = { action: Action?, video: Video ->
                    when (action) {
                        VideosViewState.ACTION_DELETE -> viewState.delete(context.findActivity(), video)
                        VideosViewState.ACTION_SHARE -> viewState.share(context.findActivity(), video)
                        null -> {
                            viewState.play(video)
                            navController.navigate(RouteConsole())
                        }
                        else -> Unit
                    }
                }

                val contentPadding = Padding(CP.normal) + (WindowInsets.navigationBars.union(inAppNavBarInsets)).asPaddingValues()

                if (viewMode.isGrid) {
                    // Multi-Column Responsive Grid Layout:
                    // GRID: 2 columns, 115dp thumbnail
                    // LARGE_THUMBNAIL: 1 column large immersive cards, 180dp thumbnail
                    // SMALL_THUMBNAIL: 3 columns high-density micro-preview grid, 75dp thumbnail
                    val gridState = rememberLazyGridState()
                    val gridColumns = viewMode.columns
                    val thumbHeight = viewMode.defaultThumbnailSizeDp.dp

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        state = gridState,
                        contentPadding = contentPadding,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.contentInsets)
                            .fadingEdge(gridState, false, 16.dp),
                        content = {
                            val values = emit(data) ?: return@LazyVerticalGrid
                            // Sorting & Filter chips span the full row
                            item(
                                "",
                                contentType = "filters",
                                span = { GridItemSpan(maxLineSpan) },
                                content = {
                                    Filters(
                                        viewState.order,
                                        viewState.orders,
                                        onRequest = {
                                            when {
                                                it == null -> viewState.filter(!viewState.order.first)
                                                else -> viewState.filter(order = it)
                                            }
                                        }
                                    )
                                }
                            )

                            for ((header, itemsList) in values) {
                                if (header.isNotBlank()) {
                                    item(
                                        key = header,
                                        contentType = "header",
                                        span = { GridItemSpan(maxLineSpan) }
                                    ) {
                                        ListHeader(header, modifier = Modifier.animateItem())
                                    }
                                }
                                items(itemsList, key = Video::id) { video ->
                                    VideoGridCard(
                                        value = video,
                                        actions = viewState.actions,
                                        onAction = onAction,
                                        thumbnailHeight = thumbHeight,
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }
                    )
                } else {
                    // Vertical List Layout:
                    // LIST: Standard 56dp height thumbnail, 6dp vertical padding
                    // COMPACT: High-density 36dp height thumbnail, 2dp vertical padding
                    // COMFORTABLE: Spacious 68dp height thumbnail, 12dp vertical padding
                    val listState = rememberLazyListState()
                    val thumbSize = when (viewMode) {
                        MediaViewMode.COMPACT -> DpSize(52.dp, 36.dp)
                        MediaViewMode.COMFORTABLE -> DpSize(100.dp, 68.dp)
                        else -> DpSize(84.dp, 56.dp) // LIST
                    }

                    LazyColumn(
                        state = listState,
                        contentPadding = contentPadding,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.contentInsets)
                            .fadingEdge(listState, false, 16.dp),
                        content = {
                            val values = emit(data) ?: return@LazyColumn
                            item(
                                "",
                                contentType = "filters",
                                content = {
                                    Filters(
                                        viewState.order,
                                        viewState.orders,
                                        onRequest = {
                                            when {
                                                it == null -> viewState.filter(!viewState.order.first)
                                                else -> viewState.filter(order = it)
                                            }
                                        }
                                    )
                                }
                            )

                            content(
                                data = values,
                                actions = viewState.actions,
                                onAction = onAction,
                                thumbnailSize = thumbSize,
                                verticalPadding = viewMode.itemPaddingVerticalDp
                            )
                        }
                    )
                }
            }
        )
    }
}
