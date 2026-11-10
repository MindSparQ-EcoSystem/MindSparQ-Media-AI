/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Professional Sound Studio Screen
 */

package com.prime.media.soundstudio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.content.Intent
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.TextButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import com.zs.core_ui.adaptive.contentInsets
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.prime.media.common.Route
import com.zs.core.playback.NowPlaying2
import com.zs.core.playback.Playback
import com.zs.core.playback.PlaybackController
import com.zs.core_ui.AppTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import com.zs.core.playback.NotificationPreferences
import com.zs.core.playback.NotificationPreferencesStore

object RouteSoundStudio : Route {
    override val route: String = "route_sound_studio"
}

@Composable
fun SoundStudio(viewModel: SoundStudioViewModel) {
    val state by viewModel.state.collectAsState()
    val playback by viewModel.playbackState.collectAsState()
    val context = LocalContext.current
    var notificationPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationPermissionGranted = granted
    }
    var notificationPreferences by remember {
        mutableStateOf(NotificationPreferencesStore.read(context))
    }

    LaunchedEffect(Unit) {
        viewModel.syncSessionId()
    }

    val updateNotificationPreferences: (NotificationPreferences) -> Unit = { preferences ->
        notificationPreferences = preferences
        NotificationPreferencesStore.write(context, preferences)
        context.startService(
            Intent(context, Playback::class.java)
                .setAction(Playback.ACTION_UPDATE_NOTIFICATION_CONTROLS)
        )
    }

    val colors = AppTheme.colors
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Professional Sound Studio",
                    style = MaterialTheme.typography.h6.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Speaker,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = if (state.audioSessionId > 0) colors.accent else Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (state.audioSessionId > 0) "Session #${state.audioSessionId} Active" else "Awaiting Playback",
                        fontSize = 11.sp,
                        color = colors.onBackground.copy(alpha = 0.6f)
                    )
                }
            }

            Switch(
                checked = state.isEnabled,
                onCheckedChange = { viewModel.setMasterEnabled(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.accent,
                    checkedTrackColor = colors.accent.copy(alpha = 0.5f)
                )
            )
        }

        NowPlayingCard(
            playback = playback,
            onTogglePlayback = viewModel::togglePlayback,
            onSkipPrevious = viewModel::skipToPrevious,
            onSkipNext = viewModel::skipToNext,
            onToggleFavorite = viewModel::toggleFavorite,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onSeek = viewModel::seekTo
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Real-Time Audio Spectrum Visualizer
        AudioSpectrumCard(fft = state.visualizerFft, isEnabled = state.isEnabled)

        Spacer(modifier = Modifier.height(16.dp))

        // Preset Chips Row
        PresetSelectorRow(
            currentPreset = state.currentPreset,
            onSelect = { viewModel.setPreset(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 10-Band Equalizer Section
        TenBandEqualizerSection(
            bands = state.bands,
            levels = state.bandLevels,
            isEnabled = state.isEnabled,
            onBandChange = { index, level -> viewModel.setBandLevel(index, level) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Pro DSP Sound Enhancements
        SoundEnhancementsSection(
            state = state,
            onBassBoostChange = { viewModel.setBassBoost(it) },
            onLoudnessChange = { viewModel.setLoudness(it) },
            onLimiterToggle = { viewModel.setLimiterEnabled(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Notification Controls Section (Positioned at the end)
        NotificationControlsSection(
            preferences = notificationPreferences,
            onPreferencesChange = updateNotificationPreferences,
            notificationPermissionGranted = notificationPermissionGranted,
            onRequestNotificationPermission = {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        )

        // Protect against bottom navigation bar overlap
        val inAppNavBarInsets = WindowInsets.contentInsets.asPaddingValues()
        Spacer(modifier = Modifier.padding(inAppNavBarInsets))
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun studioCardBackground(): Color {
    val colors = AppTheme.colors
    return if (colors.isLight) colors.background(1.dp) else Color(0xFF1C1530)
}

@Composable
private fun studioCardBorder(): BorderStroke {
    val colors = AppTheme.colors
    return BorderStroke(
        1.dp,
        if (colors.isLight) colors.onBackground.copy(alpha = 0.08f) else colors.accent.copy(alpha = 0.22f)
    )
}

@Composable
private fun NowPlayingCard(
    playback: NowPlaying2?,
    onTogglePlayback: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSeek: (Float) -> Unit
) {
    val colors = AppTheme.colors
    val hasMedia = playback?.title?.isNotBlank() == true
    var position by remember(playback?.data) {
        mutableLongStateOf(playback?.position?.coerceAtLeast(0L) ?: 0L)
    }
    var seekValue by remember { mutableFloatStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }
    val duration = playback?.duration?.takeIf { it > 0L } ?: 0L

    LaunchedEffect(playback?.timeStamp, playback?.playing, duration) {
        position = playback?.position?.coerceAtLeast(0L) ?: 0L
        while (playback?.playing == true) {
            delay(1_000)
            val increment = (1_000 * (playback.speed.takeIf { it > 0f } ?: 1f)).toLong()
            position = (position + increment).let {
                if (duration > 0L) it.coerceAtMost(duration) else it
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = studioCardBackground(),
        border = studioCardBorder(),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Now playing",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!hasMedia) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Choose a track from your library to start playback.",
                        color = colors.onBackground.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        backgroundColor = colors.background(2.dp),
                        elevation = 0.dp,
                        modifier = Modifier.size(64.dp)
                    ) {
                        if (playback.artwork != null) {
                            AsyncImage(
                                model = playback.artwork,
                                contentDescription = "Artwork for ${playback.title}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MusicNote,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playback.title.orEmpty(),
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onBackground,
                            maxLines = 1
                        )
                        Text(
                            text = playback.subtitle.orEmpty().ifBlank { "Unknown artist" },
                            fontSize = 12.sp,
                            color = colors.onBackground.copy(alpha = 0.6f),
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (playback.favourite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Filled.FavoriteBorder
                            },
                            contentDescription = if (playback.favourite) {
                                "Remove from favorites"
                            } else {
                                "Add to favorites"
                            },
                            tint = if (playback.favourite) colors.accent else colors.onBackground
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = when {
                        isSeeking -> seekValue
                        duration > 0L -> (position.toFloat() / duration).coerceIn(0f, 1f)
                        else -> 0f
                    },
                    onValueChange = {
                        isSeeking = true
                        seekValue = it
                    },
                    onValueChangeFinished = {
                        if (duration > 0L) {
                            position = (seekValue * duration).toLong()
                            onSeek(seekValue)
                        }
                        isSeeking = false
                    },
                    enabled = duration > 0L,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accent,
                        activeTrackColor = colors.accent
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = DateUtils.formatElapsedTime(position / 1_000),
                        fontSize = 10.sp,
                        color = colors.onBackground.copy(alpha = 0.55f)
                    )
                    Text(
                        text = if (duration > 0L) {
                            DateUtils.formatElapsedTime(duration / 1_000)
                        } else {
                            "--:--"
                        },
                        fontSize = 10.sp,
                        color = colors.onBackground.copy(alpha = 0.55f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Shuffle Icon Button
                    IconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (playback.shuffle) colors.accent.copy(alpha = 0.22f)
                                else if (colors.isLight) colors.onBackground.copy(alpha = 0.06f)
                                else Color(0xFF281E45)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (playback.shuffle) colors.accent else colors.onBackground.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Skip Previous
                    IconButton(
                        onClick = onSkipPrevious,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (colors.isLight) colors.onBackground.copy(alpha = 0.06f) else Color(0xFF281E45)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = colors.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Play / Pause Toggle
                    IconButton(
                        onClick = onTogglePlayback,
                        modifier = Modifier
                            .size(54.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.accent, colors.accent.copy(alpha = 0.82f))
                                )
                            )
                    ) {
                        Icon(
                            imageVector = if (playback.playing) {
                                Icons.Filled.Pause
                            } else {
                                Icons.Filled.PlayArrow
                            },
                            contentDescription = if (playback.playing) "Pause" else "Play",
                            modifier = Modifier.size(32.dp),
                            tint = colors.onAccent
                        )
                    }

                    // Skip Next
                    IconButton(
                        onClick = onSkipNext,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (colors.isLight) colors.onBackground.copy(alpha = 0.06f) else Color(0xFF281E45)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next track",
                            tint = colors.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Repeat Icon Button
                    IconButton(
                        onClick = onCycleRepeat,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (playback.repeatMode != PlaybackController.REPEAT_MODE_OFF) colors.accent.copy(alpha = 0.22f)
                                else if (colors.isLight) colors.onBackground.copy(alpha = 0.06f)
                                else Color(0xFF281E45)
                            )
                    ) {
                        Icon(
                            imageVector = if (playback.repeatMode == PlaybackController.REPEAT_MODE_ONE) {
                                Icons.Outlined.RepeatOne
                            } else {
                                Icons.Outlined.Repeat
                            },
                            contentDescription = "Repeat mode",
                            tint = if (playback.repeatMode != PlaybackController.REPEAT_MODE_OFF) colors.accent else colors.onBackground.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioSpectrumCard(fft: FloatArray, isEnabled: Boolean) {
    val colors = AppTheme.colors
    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = studioCardBackground(),
        border = studioCardBorder(),
        elevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colors.accent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Real-Time Spectrum Visualizer",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onBackground
                    )
                }
                Text(
                    text = if (isEnabled) "Active DSP" else "Bypassed",
                    fontSize = 10.sp,
                    color = if (isEnabled) colors.accent else Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                fft.forEach { magnitude ->
                    val animatedHeight by animateFloatAsState(
                        targetValue = if (isEnabled) magnitude.coerceIn(0.05f, 1f) else 0.05f,
                        label = "fft_bar"
                    )
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .fillMaxHeight(animatedHeight)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(colors.accent, colors.accent.copy(alpha = 0.3f))
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetSelectorRow(
    currentPreset: SoundPreset,
    onSelect: (SoundPreset) -> Unit
) {
    val scrollState = rememberScrollState()
    val colors = AppTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SoundPreset.values().forEach { preset ->
            val isSelected = preset == currentPreset
            val chipBg = if (isSelected) {
                colors.accent
            } else {
                if (colors.isLight) Color(0xFFECE6FB) else Color(0xFF281E45)
            }
            val chipBorder = if (isSelected) {
                colors.accent
            } else {
                if (colors.isLight) colors.onBackground.copy(alpha = 0.12f) else colors.accent.copy(alpha = 0.28f)
            }
            val chipTextColor = if (isSelected) colors.onAccent else colors.onBackground

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(chipBg)
                    .border(
                        width = 1.dp,
                        color = chipBorder,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelect(preset) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = preset.title,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = chipTextColor
                )
            }
        }
    }
}

@Composable
private fun TenBandEqualizerSection(
    bands: List<Int>,
    levels: List<Float>,
    isEnabled: Boolean,
    onBandChange: (Int, Float) -> Unit
) {
    val colors = AppTheme.colors

    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = studioCardBackground(),
        border = studioCardBorder(),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "10-Band Graphic Equalizer",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.onBackground
                )
                Text(
                    text = "±15 dB",
                    fontSize = 11.sp,
                    color = colors.onBackground.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sliders row (horizontally scrollable if needed)
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                bands.forEachIndexed { index, freqHz ->
                    val level = levels.getOrElse(index) { 0f }
                    val label = if (freqHz >= 1000) "${freqHz / 1000}k" else "${freqHz}"

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(44.dp)
                    ) {
                        Text(
                            text = "${level.toInt()}dB",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (level != 0f) colors.accent else colors.onBackground.copy(alpha = 0.5f)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Custom vertical slider wrapper
                        Slider(
                            value = level,
                            onValueChange = { onBandChange(index, it) },
                            valueRange = -15f..15f,
                            enabled = isEnabled,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accent,
                                activeTrackColor = colors.accent,
                                inactiveTrackColor = colors.onBackground.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.width(100.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onBackground
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundEnhancementsSection(
    state: SoundStudioState,
    onBassBoostChange: (Int) -> Unit,
    onLoudnessChange: (Int) -> Unit,
    onLimiterToggle: (Boolean) -> Unit
) {
    val colors = AppTheme.colors

    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = studioCardBackground(),
        border = studioCardBorder(),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Studio DSP Enhancements",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Deep Bass Boost
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Deep Bass Boost",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = colors.onBackground
                    )
                    Text(
                        text = "${state.bassBoostStrength / 10}% sub-bass harmonics",
                        fontSize = 11.sp,
                        color = colors.onBackground.copy(alpha = 0.6f)
                    )
                }

                Slider(
                    value = (state.bassBoostStrength / 10).toFloat(),
                    onValueChange = { onBassBoostChange((it * 10).toInt()) },
                    valueRange = 0f..100f,
                    enabled = state.isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accent,
                        activeTrackColor = colors.accent
                    ),
                    modifier = Modifier.width(140.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Loudness Enhancer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Loudness & Dialogue",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = colors.onBackground
                    )
                    Text(
                        text = "+${state.loudnessGainMb / 100} dB clarity gain",
                        fontSize = 11.sp,
                        color = colors.onBackground.copy(alpha = 0.6f)
                    )
                }

                Slider(
                    value = (state.loudnessGainMb / 10).toFloat(),
                    onValueChange = { onLoudnessChange((it * 10).toInt()) },
                    valueRange = 0f..100f,
                    enabled = state.isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accent,
                        activeTrackColor = colors.accent
                    ),
                    modifier = Modifier.width(140.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Anti-Clipping Limiter (DynamicsProcessing)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (state.isLimiterEnabled) colors.accent else Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Anti-Clipping Peak Limiter",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.onBackground
                        )
                        Text(
                            text = if (state.isDynamicsProcessingSupported) "Hardware DynamicsProcessing Active" else "Soft Saturation Protection",
                            fontSize = 10.sp,
                            color = colors.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }

                Switch(
                    checked = state.isLimiterEnabled,
                    onCheckedChange = { onLimiterToggle(it) },
                    enabled = state.isEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.accent,
                        checkedTrackColor = colors.accent.copy(alpha = 0.5f)
                    )
                )
            }
        }
    }
}
