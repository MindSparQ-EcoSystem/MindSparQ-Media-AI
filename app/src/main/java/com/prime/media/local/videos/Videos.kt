/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Videos Screen with View & Layout Controls
 */

@file:OptIn(ExperimentalMaterialApi::class)

package com.prime.media.local.videos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReplyAll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.prime.media.R
import com.prime.media.common.Filters
import com.prime.media.common.ListHeader
import com.prime.media.common.Mapped
import com.prime.media.common.MediaLayoutPreferences
import com.prime.media.common.MediaLayoutToggleButton
import com.prime.media.common.MediaViewControlsDialog
import com.prime.media.common.MediaViewMode
import com.prime.media.common.emit
import com.prime.media.common.menu.Action
import com.prime.media.console.RouteConsole
import com.prime.media.old.common.LocalNavController
import com.primex.core.drawHorizontalDivider
import com.primex.core.fadingEdge
import com.primex.core.findActivity
import com.primex.core.plus
import com.primex.material2.IconButton
import com.primex.material2.Label
import com.primex.material2.neumorphic.NeumorphicTopAppBar
import com.zs.core.store.Video
import com.zs.core_ui.AppTheme
import com.zs.core_ui.adaptive.TwoPane
import com.zs.core_ui.adaptive.contentInsets
import androidx.compose.foundation.layout.PaddingValues as Padding
import com.primex.core.textResource as stringResource
import com.zs.core_ui.ContentElevation as CE
import com.zs.core_ui.ContentPadding as CP

private val C_PADDING = Padding(CP.normal)

@Composable
private fun TopBar(
    currentMode: MediaViewMode,
    onOpenLayoutControls: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeumorphicTopAppBar(
        shape = CircleShape,
        elevation = CE.low,
        modifier = Modifier
            .padding(top = CP.medium)
            .then(modifier),
        lightShadowColor = AppTheme.colors.lightShadowColor,
        darkShadowColor = AppTheme.colors.darkShadowColor,
        title = {
            Label(
                text = stringResource(R.string.videos),
                modifier = Modifier.padding(end = CP.normal),
                maxLines = 2
            )
        },
        navigationIcon = {
            val navigator = LocalNavController.current
            IconButton(
                onClick = navigator::navigateUp,
                imageVector = Icons.AutoMirrored.Outlined.ReplyAll,
                contentDescription = null
            )
        },
        actions = {
            MediaLayoutToggleButton(
                currentMode = currentMode,
                onClick = onOpenLayoutControls,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
    )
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
    val inAppNavBarInsets = WindowInsets.contentInsets
    var viewMode by remember { mutableStateOf(MediaLayoutPreferences.currentMode) }
    var thumbnailSize by remember { mutableFloatStateOf(MediaLayoutPreferences.currentThumbnailSize) }
    var showLayoutControls by remember { mutableStateOf(false) }

    if (showLayoutControls) {
        MediaViewControlsDialog(
            currentMode = viewMode,
            thumbnailSizeDp = thumbnailSize,
            onModeSelect = {
                viewMode = it
                MediaLayoutPreferences.currentMode = it
            },
            onThumbnailSizeChange = {
                thumbnailSize = it
                MediaLayoutPreferences.currentThumbnailSize = it
            },
            onDismissRequest = { showLayoutControls = false }
        )
    }

    TwoPane(
        topBar = {
            TopBar(
                currentMode = viewMode,
                onOpenLayoutControls = { showLayoutControls = true },
                modifier = Modifier
                    .statusBarsPadding()
                    .drawHorizontalDivider(color = AppTheme.colors.onBackground)
                    .padding(bottom = CP.medium),
            )
        },
        primary = {
            val data by viewState.data.collectAsState()
            val context = LocalContext.current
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
                // Multi-Column Grid Layout (Grid View, Large Thumbnail View)
                val gridState = rememberLazyGridState()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(viewMode.columns),
                    state = gridState,
                    contentPadding = contentPadding,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.contentInsets)
                        .fadingEdge(gridState, false, 16.dp),
                    content = {
                        val values = emit(data) ?: return@LazyVerticalGrid
                        // Filters span full line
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
                                    thumbnailHeight = thumbnailSize.dp,
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                )
            } else {
                // List Layout (List View, Compact View, Comfortable View, Small Thumbnail View)
                val listState = rememberLazyListState()
                val dynamicThumbnailSize = DpSize(
                    (thumbnailSize * 1.4f).dp,
                    thumbnailSize.dp
                )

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
                            thumbnailSize = dynamicThumbnailSize,
                            verticalPadding = viewMode.itemPaddingVerticalDp
                        )
                    }
                )
            }
        }
    )
}
