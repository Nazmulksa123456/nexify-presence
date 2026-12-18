package com.nexify.presence.data.permission

import android.content.ComponentName
import android.media.MediaMetadata
import android.media.session.PlaybackState
import android.media.session.MediaSessionManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MediaNotificationListener : NotificationListenerService() {
    private val permissionStore by lazy { PermissionStore(applicationContext) }

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshActiveMedia()
    }

    override fun onListenerDisconnected() {
        permissionStore.setMediaNotification(null)
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshActiveMedia()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshActiveMedia()
    }

    private fun refreshActiveMedia() {
        if (!PermissionAccess.hasNotificationListenerAccess(this)) {
            permissionStore.setMediaNotification(null)
            return
        }
        val sessions = try {
            val sessionManager = getSystemService(MEDIA_SESSION_SERVICE) as MediaSessionManager
            sessionManager.getActiveSessions(
                ComponentName(this, MediaNotificationListener::class.java),
            )
        } catch (_: SecurityException) {
            permissionStore.setMediaNotification(null)
            return
        }
        val activeSession = sessions.firstOrNull { controller ->
            controller.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: sessions.firstOrNull()
        val metadata = activeSession?.metadata
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        if (title.isBlank()) {
            permissionStore.setMediaNotification(null)
            return
        }
        val playbackState = when (activeSession?.playbackState?.state) {
            PlaybackState.STATE_PLAYING -> "Playing"
            PlaybackState.STATE_PAUSED -> "Paused"
            else -> "Available"
        }
        permissionStore.setMediaNotification(
            MediaNotificationData(
                title = title,
                artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty(),
                playbackState = playbackState,
            ),
        )
    }
}
