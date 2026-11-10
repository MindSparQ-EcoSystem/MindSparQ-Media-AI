/*
 * Copyright 2026 MindSparQ Education and Technology
 */
package com.prime.media.soundstudio

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.TextButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zs.core.playback.NotificationAction
import com.zs.core.playback.NotificationPreferences
import com.zs.core_ui.AppTheme

@Composable
fun NotificationControlsSection(
    preferences: NotificationPreferences,
    onPreferencesChange: (NotificationPreferences) -> Unit,
    notificationPermissionGranted: Boolean,
    onRequestNotificationPermission: () -> Unit
) {
    val colors = AppTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = if (colors.isLight) colors.background(1.dp) else Color(0xFF1C1530),
        border = BorderStroke(
            1.dp,
            if (colors.isLight) colors.onBackground.copy(alpha = 0.08f) else colors.accent.copy(alpha = 0.22f)
        ),
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Notification controls",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.onBackground
            )
            Text(
                text = "Configure the native Android media notification. Android System UI decides its final appearance and button capacity.",
                fontSize = 11.sp,
                color = colors.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )

            PreferenceSwitch(
                title = "Enable media notification",
                checked = preferences.enabled,
                onCheckedChange = { onPreferencesChange(preferences.copy(enabled = it)) }
            )
            PreferenceSwitch(
                title = "Show album artwork",
                checked = preferences.showArtwork,
                enabled = preferences.enabled,
                onCheckedChange = { onPreferencesChange(preferences.copy(showArtwork = it)) }
            )
            PreferenceSwitch(
                title = "Show playback progress",
                checked = preferences.showProgress,
                enabled = preferences.enabled,
                onCheckedChange = { onPreferencesChange(preferences.copy(showProgress = it)) }
            )
            PreferenceSwitch(
                title = "Show previous button",
                checked = preferences.showPrevious,
                enabled = preferences.enabled,
                onCheckedChange = { onPreferencesChange(preferences.copy(showPrevious = it)) }
            )
            PreferenceSwitch(
                title = "Show play / pause button",
                checked = preferences.showPlayPause,
                enabled = preferences.enabled,
                onCheckedChange = { onPreferencesChange(preferences.copy(showPlayPause = it)) }
            )
            PreferenceSwitch(
                title = "Show next button",
                checked = preferences.showNext,
                enabled = preferences.enabled,
                onCheckedChange = { onPreferencesChange(preferences.copy(showNext = it)) }
            )
            PreferenceSwitch(
                title = "Compact notification actions",
                checked = preferences.compactLayout,
                enabled = preferences.enabled && preferences.expandedLayout,
                onCheckedChange = { onPreferencesChange(preferences.copy(compactLayout = it)) }
            )
            PreferenceSwitch(
                title = "Show expanded notification actions",
                checked = preferences.expandedLayout,
                enabled = preferences.enabled,
                onCheckedChange = { onPreferencesChange(preferences.copy(expandedLayout = it)) }
            )

            Text(
                text = "Additional notification actions",
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.onBackground,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
            val availableActions = NotificationAction.entries.filter {
                it != NotificationAction.AUDIO_OUTPUT || Build.VERSION.SDK_INT >= 35
            }
            val orderedActions = preferences.actions.filter(availableActions::contains) +
                availableActions.filterNot(preferences.actions::contains)
            orderedActions.forEach { action ->
                val index = preferences.actions.indexOf(action)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = action.title,
                            fontSize = 13.sp,
                            color = colors.onBackground
                        )
                    }
                    if (index >= 0) {
                        IconButton(
                            onClick = {
                                val reordered = preferences.actions.toMutableList()
                                val target = index - 1
                                if (target >= 0) {
                                    val item = reordered.removeAt(index)
                                    reordered.add(target, item)
                                    onPreferencesChange(preferences.copy(actions = reordered))
                                }
                            },
                            enabled = index > 0,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Outlined.ArrowUpward,
                                contentDescription = "Move ${action.title} up",
                                tint = if (index > 0) colors.onBackground else Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        IconButton(
                            onClick = {
                                val reordered = preferences.actions.toMutableList()
                                val target = index + 1
                                if (target < reordered.size) {
                                    val item = reordered.removeAt(index)
                                    reordered.add(target, item)
                                    onPreferencesChange(preferences.copy(actions = reordered))
                                }
                            },
                            enabled = index < preferences.actions.lastIndex,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Outlined.ArrowDownward,
                                contentDescription = "Move ${action.title} down",
                                tint = if (index < preferences.actions.lastIndex) colors.onBackground else Color.Gray
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(74.dp))
                    }
                    Switch(
                        checked = index >= 0,
                        enabled = preferences.enabled,
                        onCheckedChange = { checked ->
                            val actions = if (checked) {
                                preferences.actions + action
                            } else {
                                preferences.actions - action
                            }
                            onPreferencesChange(preferences.copy(actions = actions))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.accent,
                            checkedTrackColor = colors.accent.copy(alpha = 0.5f)
                        )
                    )
                }
            }
            if (Build.VERSION.SDK_INT >= 33 && !notificationPermissionGranted) {
                Text(
                    text = "Allow notification access to show playback controls outside the app. Android may still show a required foreground-service indicator during playback.",
                    fontSize = 11.sp,
                    color = colors.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 8.dp)
                )
                TextButton(onClick = onRequestNotificationPermission) {
                    Text("Allow notifications", color = colors.accent)
                }
            }
            Text(
                text = "Tap on Lyrics in the notification to launch synchronized lyrics. Downloads are restricted to authorized media per privacy and security policies.",
                fontSize = 11.sp,
                color = colors.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun PreferenceSwitch(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.accent,
                checkedTrackColor = colors.accent.copy(alpha = 0.5f)
            )
        )
    }
}