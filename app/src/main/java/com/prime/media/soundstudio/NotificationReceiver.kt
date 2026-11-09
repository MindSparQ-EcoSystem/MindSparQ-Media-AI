/*
 * Copyright 2026 MindSparQ Education and Technology
 * Handles explicit playback actions routed to the shared PlaybackController.
 */
package com.prime.media.soundstudio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.zs.core.playback.PlaybackController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NotificationReceiver"
        const val ACTION_PLAY = "com.prime.media.PLAY"
        const val ACTION_PAUSE = "com.prime.media.PAUSE"
        const val ACTION_PREV = "com.prime.media.PREV"
        const val ACTION_NEXT = "com.prime.media.NEXT"
        const val ACTION_SHUFFLE_TOGGLE = "com.prime.media.SHUFFLE_TOGGLE"
        const val ACTION_REPEAT_TOGGLE = "com.prime.media.REPEAT_TOGGLE"
        const val ACTION_FAVORITE = "com.prime.media.FAVORITE"
        const val ACTION_SEEK_BACK = "com.prime.media.SEEK_BACK"
        const val ACTION_SEEK_FORWARD = "com.prime.media.SEEK_FORWARD"
        const val ACTION_STOP = "com.prime.media.STOP"
        const val ACTION_SPEED_CYCLE = "com.prime.media.SPEED_CYCLE"
        const val ACTION_SLEEP_TIMER = "com.prime.media.SLEEP_TIMER"
        const val ACTION_QUEUE = "com.prime.media.QUEUE"
        const val ACTION_LYRICS = "com.prime.media.LYRICS"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val controller = PlaybackController.invoke(context)
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).launch {
            try {
                when (action) {
                    ACTION_PLAY -> controller.play()
                    ACTION_PAUSE -> controller.pause()
                    ACTION_PREV -> {
                        val pos = controller.getNowPlaying()?.position ?: 0L
                        if (pos > 3000L) {
                            controller.seekTo(mills = 0L)
                        } else {
                            controller.skipToPrevious()
                        }
                    }
                    ACTION_NEXT -> controller.skipToNext()
                    ACTION_SHUFFLE_TOGGLE -> {
                        controller.shuffle(controller.getNowPlaying()?.shuffle != true)
                    }
                    ACTION_REPEAT_TOGGLE -> controller.cycleRepeatMode()
                    ACTION_FAVORITE -> controller.toggleLike(null)
                    ACTION_SEEK_BACK -> controller.seekBy(-10_000L)
                    ACTION_SEEK_FORWARD -> controller.seekBy(10_000L)
                    ACTION_STOP -> controller.stop()
                    ACTION_SPEED_CYCLE -> {
                        val speeds = floatArrayOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)
                        val currentSpeed = controller.getPlaybackSpeed()
                        val nextIndex = speeds.indexOfFirst { it > currentSpeed + 0.001f }
                        val nextSpeed = speeds[if (nextIndex == -1) 0 else nextIndex]
                        controller.setPlaybackSpeed(nextSpeed)
                    }
                    ACTION_SLEEP_TIMER -> {
                        val current = controller.getNowPlaying()?.sleepAt
                        val now = System.currentTimeMillis()
                        val updated = if (current != null &&
                            current != PlaybackController.TIME_UNSET && current > now
                        ) {
                            PlaybackController.SLEEP_TIME_UNSET
                        } else {
                            now + 15 * 60_000L
                        }
                        controller.setSleepAtMs(updated)
                    }
                    ACTION_QUEUE -> {
                        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                        if (launchIntent != null) {
                            launchIntent.action = "com.prime.media.action.OPEN_QUEUE"
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            context.startActivity(launchIntent)
                        }
                    }
                    ACTION_LYRICS -> {
                        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                        if (launchIntent != null) {
                            launchIntent.action = "com.prime.media.action.OPEN_LYRICS"
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            context.startActivity(launchIntent)
                        }
                    }
                }
            } catch (exception: Exception) {
                Log.e(TAG, "Failed to handle playback action: $action", exception)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
