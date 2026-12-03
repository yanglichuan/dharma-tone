package com.dharmatone.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState as AndroidPlaybackState
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.dharmatone.app.MainActivity
import com.dharmatone.app.MainApplication
import com.dharmatone.app.R
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.PlaybackState
import com.dharmatone.app.domain.service.DharmaPlaybackController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Lightweight Android ForegroundService with native MediaSession for background Buddhist music playback.
 */
class DharmaPlaybackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaSession: MediaSession? = null
    private var controller: DharmaPlaybackController? = null

    override fun onCreate() {
        super.onCreate()
        val app = application as MainApplication
        controller = app.container.playbackController
        createNotificationChannel()
        initMediaSession()
        observePlaybackState()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_PLAY -> controller?.togglePlayPause()
            ACTION_NEXT -> controller?.skipNext()
            ACTION_PREV -> controller?.skipPrevious()
            ACTION_STOP -> {
                val activeController = controller
                if (activeController != null && activeController.playbackState.value.isPlaying) {
                    activeController.togglePlayPause()
                }
                stopSelfCleanly()
                return START_NOT_STICKY
            }
        }
        controller?.playbackState?.value?.let(::promoteToForeground)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        val isPlaying = controller?.playbackState?.value?.isPlaying == true
        if (!isPlaying) {
            stopSelfCleanly()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }

    private fun initMediaSession() {
        val session = MediaSession(this, "DharmaToneSession")
        session.setCallback(object : MediaSession.Callback() {
            override fun onPlay() {
                if (controller?.playbackState?.value?.isPlaying == false) {
                    controller?.togglePlayPause()
                }
            }

            override fun onPause() {
                if (controller?.playbackState?.value?.isPlaying == true) {
                    controller?.togglePlayPause()
                }
            }

            override fun onSkipToNext() {
                controller?.skipNext()
            }

            override fun onSkipToPrevious() {
                controller?.skipPrevious()
            }

            override fun onStop() {
                stopSelfCleanly()
            }
        })
        session.isActive = true
        mediaSession = session
    }

    private fun observePlaybackState() {
        val activeController = controller ?: return
        serviceScope.launch {
            activeController.playbackState.collect { state ->
                updateMediaSessionMetadata(state)
                if (state.isPlaying) {
                    promoteToForeground(state)
                } else {
                    stopForeground(STOP_FOREGROUND_DETACH)
                    val manager = getSystemService(NotificationManager::class.java)
                    manager?.notify(NOTIFICATION_ID, buildNotification(state))
                }
            }
        }
    }

    private fun updateMediaSessionMetadata(state: PlaybackState) {
        val track = BuddhistMusicCatalog.findTrackById(state.currentTrackId)
        val session = mediaSession ?: return
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, track.subtitle)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, track.durationSeconds * 1000L)
            .build()
        session.setMetadata(metadata)

        val playState = if (state.isPlaying) {
            AndroidPlaybackState.STATE_PLAYING
        } else {
            AndroidPlaybackState.STATE_PAUSED
        }
        val playback = AndroidPlaybackState.Builder()
            .setActions(
                AndroidPlaybackState.ACTION_PLAY_PAUSE or
                    AndroidPlaybackState.ACTION_SKIP_TO_NEXT or
                    AndroidPlaybackState.ACTION_SKIP_TO_PREVIOUS or
                    AndroidPlaybackState.ACTION_STOP
            )
            .setState(playState, (state.positionSeconds * 1000L).toLong(), state.tempoMultiplier)
            .build()
        session.setPlaybackState(playback)
    }

    private fun promoteToForeground(state: PlaybackState) {
        val notification = buildNotification(state)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (exception: SecurityException) {
            Log.w(LOG_TAG, "Cannot promote foreground service cleanly", exception)
        }
    }

    private fun buildNotification(state: PlaybackState): Notification {
        val track = BuddhistMusicCatalog.findTrackById(state.currentTrackId)
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val playPauseAction = Notification.Action.Builder(
            Icon.createWithResource(
                this,
                if (state.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
            ),
            if (state.isPlaying) "暂停" else "播放",
            servicePendingIntent(ACTION_TOGGLE_PLAY, 1)
        ).build()

        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle(track.title)
            .setContentText(track.subtitle)
            .setSmallIcon(R.drawable.ic_notification_lotus)
            .setContentIntent(contentIntent)
            .setOngoing(state.isPlaying)
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(mediaSession?.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, android.R.drawable.ic_media_previous),
                    "上一曲",
                    servicePendingIntent(ACTION_PREV, 2)
                ).build()
            )
            .addAction(playPauseAction)
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, android.R.drawable.ic_media_next),
                    "下一曲",
                    servicePendingIntent(ACTION_NEXT, 3)
                ).build()
            )
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, DharmaPlaybackService::class.java).setAction(action)
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "梵音禅境播放控制",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "后台播放佛教音乐与自然声景控制"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun stopSelfCleanly() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        private const val LOG_TAG = "DharmaPlaybackService"
        private const val CHANNEL_ID = "dharma_playback_channel"
        private const val NOTIFICATION_ID = 1008

        const val ACTION_TOGGLE_PLAY = "com.dharmatone.app.action.TOGGLE_PLAY"
        const val ACTION_NEXT = "com.dharmatone.app.action.NEXT"
        const val ACTION_PREV = "com.dharmatone.app.action.PREV"
        const val ACTION_STOP = "com.dharmatone.app.action.STOP"

        /** Starts foreground service safely when background playback is active. */
        fun startServiceSafely(context: Context) {
            val intent = Intent(context, DharmaPlaybackService::class.java)
            runCatching {
                context.startForegroundService(intent)
            }.onFailure { error ->
                Log.w(LOG_TAG, "Skipped foreground start", error)
            }
        }
    }
}
