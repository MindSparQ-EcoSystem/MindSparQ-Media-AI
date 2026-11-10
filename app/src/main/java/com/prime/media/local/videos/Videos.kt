/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Apple-Inspired Unified Audio & Video Library
 */

@file:OptIn(ExperimentalMaterialApi::class)

package com.prime.media.local.videos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.zs.core.store.Audio
import com.zs.core.store.Video
import com.zs.core_ui.AppTheme
import com.zs.core_ui.adaptive.TwoPane
import com.zs.core_ui.adaptive.contentInsets
import androidx.compose.foundation.layout.PaddingValues as Padding
import com.zs.core_ui.ContentPadding as CP

/**
 * Segmented Media Tab Bar: [ Audio ] [ Video ]
 * Apple-inspired capsule toggle with tactile haptic feedback.
 */
@Composable
private fun SegmentedMediaTabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val isLight = colors.isLight
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isLight) Color(0xFFECE6FB) else Color(0xFF1C1530),
        border = BorderStroke(1.dp, if (isLight) Color(0xFFDFD8F3) else Color(0xFF281E45)),
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Audio Tab
            val isAudio = selectedTab == 0
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        if (isAudio) {
                            if (isLight) Color.White else Color(0xFF2B2048)
                        } else Color.Transparent
                    )
                    .clickable {
                        if (!isAudio) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTabSelected(0)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = if (isAudio) colors.accent else colors.onBackground.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.audio),
                        fontWeight = if (isAudio) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (isAudio) colors.accent else colors.onBackground.copy(alpha = 0.7f)
                    )
                }
            }

            // Video Tab
            val isVideo = selectedTab == 1
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        if (isVideo) {
                            if (isLight) Color.White else Color(0xFF2B2048)
                        } else Color.Transparent
                    )
                    .clickable {
                        if (!isVideo) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTabSelected(1)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SmartDisplay,
                        contentDescription = null,
                        tint = if (isVideo) colors.accent else colors.onBackground.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.video),
                        fontWeight = if (isVideo) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (isVideo) colors.accent else colors.onBackground.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

/**
 * Clean category filter chips row for quick sub-filtering.
 */
@Composable
private fun CategoryChipsRow(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val isLight = colors.isLight
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            val isSelected = category == selectedCategory
            Surface(
                shape = CircleShape,
                color = if (isSelected) colors.accent else if (isLight) Color(0xFFECE6FB).copy(alpha = 0.6f) else Color(0xFF281E45),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) colors.accent else if (isLight) Color(0xFFDFD8F3) else Color(0xFF382A5E)
                ),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onCategorySelected(category) }
            ) {
                Text(
                    text = category,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else colors.onBackground.copy(alpha = 0.75f),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Clean, Apple-inspired Media Library Header with Title, Subtitle, Internal Tabs, and ONE Unified View Options Button.
 */
@Composable
private fun MediaLibraryHeader(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    currentMode: MediaViewMode,
    onModeChange: (MediaViewMode) -> Unit,
    onAutoSwitchStateChange: (Boolean, MediaViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.audio_and_video),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = colors.onBackground
                )
                Text(
                    text = "Manage and enjoy your media collection.",
                    fontSize = 12.sp,
                    color = colors.onBackground.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            ViewOptionsButton(
                currentMode = currentMode,
                onModeChange = onModeChange,
                onAutoSwitchStateChange = onAutoSwitchStateChange
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Internal Content Tabs: [ Audio ] [ Video ]
        SegmentedMediaTabBar(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected
        )
    }
}

/**
 * List rendering content for Video
 */
private fun LazyListScope.videoContent(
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
            contentType = { "video" },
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

/**
 * List rendering content for Audio
 */
private fun LazyListScope.audioContent(
    data: Mapped<Audio>,
    actions: List<Action>,
    onAction: (action: Action?, audio: Audio) -> Unit,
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
            key = Audio::id,
            contentType = { "audio" },
            itemContent = {
                AudioItem(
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

    // Restores and maintains persistent active tab across application restarts
    var selectedTab by remember {
        mutableStateOf(MediaLayoutPreferences.getPersistedActiveTab(context))
    }

    // Category filters state
    var selectedAudioCategory by remember { mutableStateOf("All") }
    var selectedVideoCategory by remember { mutableStateOf("All") }
    val audioCategories = remember { listOf("All", "Music", "Podcasts", "Recordings") }
    val videoCategories = remember { listOf("All", "Movies", "Recordings", "Other") }

    // Independent scroll states for Audio and Video to preserve navigation context
    val audioListState = rememberLazyListState()
    val audioGridState = rememberLazyGridState()
    val videoListState = rememberLazyListState()
    val videoGridState = rememberLazyGridState()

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
                .padding(top = 70.dp)
                .zIndex(10f)
        )

        TwoPane(
            topBar = {
                MediaLibraryHeader(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        selectedTab = tab
                        MediaLayoutPreferences.persistActiveTab(context, tab)
                    },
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
                val navController = LocalNavController.current
                val contentPadding = Padding(CP.normal) + (WindowInsets.navigationBars.union(inAppNavBarInsets)).asPaddingValues()

                if (selectedTab == 0) {
                    // --- AUDIO TAB ---
                    val rawAudioData by viewState.audioData.collectAsState()
                    val filteredAudioData = remember(rawAudioData, selectedAudioCategory) {
                        if (rawAudioData == null || selectedAudioCategory == "All") rawAudioData
                        else {
                            val result = mutableMapOf<CharSequence, List<Audio>>()
                            for ((header, items) in rawAudioData!!) {
                                val filtered = items.filter { audio ->
                                    when (selectedAudioCategory) {
                                        "Music" -> !audio.path.contains("Recordings", ignoreCase = true) &&
                                                !audio.path.contains("Voice", ignoreCase = true) &&
                                                !audio.path.contains("Podcast", ignoreCase = true)
                                        "Podcasts" -> audio.path.contains("podcast", ignoreCase = true) ||
                                                audio.album.contains("podcast", ignoreCase = true)
                                        "Recordings" -> audio.path.contains("recording", ignoreCase = true) ||
                                                audio.name.startsWith("Record", ignoreCase = true) ||
                                                audio.path.contains("Voice", ignoreCase = true)
                                        else -> true
                                    }
                                }
                                if (filtered.isNotEmpty()) {
                                    result[header] = filtered
                                }
                            }
                            result
                        }
                    }

                    val onAudioAction = { action: Action?, audio: Audio ->
                        when (action) {
                            VideosViewState.ACTION_DELETE -> viewState.deleteAudio(context.findActivity(), audio)
                            VideosViewState.ACTION_SHARE -> viewState.shareAudio(context.findActivity(), audio)
                            null -> {
                                viewState.playAudio(audio)
                                navController.navigate(RouteConsole())
                            }
                            else -> Unit
                        }
                    }

                    if (viewMode.isGrid) {
                        val gridColumns = viewMode.columns
                        val thumbHeight = viewMode.defaultThumbnailSizeDp.dp

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridColumns),
                            state = audioGridState,
                            contentPadding = contentPadding,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.contentInsets),
                            content = {
                                val values = emit(filteredAudioData) ?: return@LazyVerticalGrid

                                // Category chips
                                item(
                                    "audio_categories",
                                    contentType = "categories",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    CategoryChipsRow(
                                        categories = audioCategories,
                                        selectedCategory = selectedAudioCategory,
                                        onCategorySelected = { selectedAudioCategory = it }
                                    )
                                }

                                // Sorting chips
                                item(
                                    "audio_filters",
                                    contentType = "filters",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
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
                                    items(itemsList, key = Audio::id) { audio ->
                                        AudioGridCard(
                                            value = audio,
                                            actions = viewState.actions,
                                            onAction = onAudioAction,
                                            thumbnailHeight = thumbHeight,
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }
                            }
                        )
                    } else {
                        val thumbSize = when (viewMode) {
                            MediaViewMode.COMPACT -> DpSize(40.dp, 40.dp)
                            MediaViewMode.COMFORTABLE -> DpSize(72.dp, 72.dp)
                            else -> DpSize(56.dp, 56.dp) // LIST
                        }

                        LazyColumn(
                            state = audioListState,
                            contentPadding = contentPadding,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.contentInsets)
                                .fadingEdge(audioListState, false, 16.dp),
                            content = {
                                val values = emit(filteredAudioData) ?: return@LazyColumn

                                // Category chips
                                item(
                                    "audio_categories",
                                    contentType = "categories"
                                ) {
                                    CategoryChipsRow(
                                        categories = audioCategories,
                                        selectedCategory = selectedAudioCategory,
                                        onCategorySelected = { selectedAudioCategory = it }
                                    )
                                }

                                // Sorting chips
                                item(
                                    "audio_filters",
                                    contentType = "filters"
                                ) {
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

                                audioContent(
                                    data = values,
                                    actions = viewState.actions,
                                    onAction = onAudioAction,
                                    thumbnailSize = thumbSize,
                                    verticalPadding = viewMode.itemPaddingVerticalDp
                                )
                            }
                        )
                    }
                } else {
                    // --- VIDEO TAB ---
                    val rawVideoData by viewState.data.collectAsState()
                    val filteredVideoData = remember(rawVideoData, selectedVideoCategory) {
                        if (rawVideoData == null || selectedVideoCategory == "All") rawVideoData
                        else {
                            val result = mutableMapOf<CharSequence, List<Video>>()
                            for ((header, items) in rawVideoData!!) {
                                val filtered = items.filter { video ->
                                    when (selectedVideoCategory) {
                                        "Movies" -> video.duration > 1800000 ||
                                                video.path.contains("Movie", ignoreCase = true) ||
                                                video.path.contains("Film", ignoreCase = true)
                                        "Recordings" -> video.path.contains("DCIM", ignoreCase = true) ||
                                                video.path.contains("Camera", ignoreCase = true) ||
                                                video.path.contains("Screen", ignoreCase = true)
                                        "Other" -> video.duration <= 1800000 &&
                                                !video.path.contains("DCIM", ignoreCase = true) &&
                                                !video.path.contains("Camera", ignoreCase = true) &&
                                                !video.path.contains("Screen", ignoreCase = true)
                                        else -> true
                                    }
                                }
                                if (filtered.isNotEmpty()) {
                                    result[header] = filtered
                                }
                            }
                            result
                        }
                    }

                    val onVideoAction = { action: Action?, video: Video ->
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

                    if (viewMode.isGrid) {
                        val gridColumns = viewMode.columns
                        val thumbHeight = viewMode.defaultThumbnailSizeDp.dp

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridColumns),
                            state = videoGridState,
                            contentPadding = contentPadding,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.contentInsets),
                            content = {
                                val values = emit(filteredVideoData) ?: return@LazyVerticalGrid

                                // Category chips
                                item(
                                    "video_categories",
                                    contentType = "categories",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    CategoryChipsRow(
                                        categories = videoCategories,
                                        selectedCategory = selectedVideoCategory,
                                        onCategorySelected = { selectedVideoCategory = it }
                                    )
                                }

                                // Sorting chips
                                item(
                                    "video_filters",
                                    contentType = "filters",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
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
                                            onAction = onVideoAction,
                                            thumbnailHeight = thumbHeight,
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }
                            }
                        )
                    } else {
                        val thumbSize = when (viewMode) {
                            MediaViewMode.COMPACT -> DpSize(52.dp, 36.dp)
                            MediaViewMode.COMFORTABLE -> DpSize(100.dp, 68.dp)
                            else -> DpSize(84.dp, 56.dp) // LIST
                        }

                        LazyColumn(
                            state = videoListState,
                            contentPadding = contentPadding,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.contentInsets)
                                .fadingEdge(videoListState, false, 16.dp),
                            content = {
                                val values = emit(filteredVideoData) ?: return@LazyColumn

                                // Category chips
                                item(
                                    "video_categories",
                                    contentType = "categories"
                                ) {
                                    CategoryChipsRow(
                                        categories = videoCategories,
                                        selectedCategory = selectedVideoCategory,
                                        onCategorySelected = { selectedVideoCategory = it }
                                    )
                                }

                                // Sorting chips
                                item(
                                    "video_filters",
                                    contentType = "filters"
                                ) {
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

                                videoContent(
                                    data = values,
                                    actions = viewState.actions,
                                    onAction = onVideoAction,
                                    thumbnailSize = thumbSize,
                                    verticalPadding = viewMode.itemPaddingVerticalDp
                                )
                            }
                        )
                    }
                }
            }
        )
    }
}
