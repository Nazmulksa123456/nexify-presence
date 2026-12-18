package com.nexify.presence.data.permission

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.nexify.presence.MainActivity
import com.nexify.presence.R
import com.nexify.presence.ui.theme.PresenceColors

class AppDetectionService : Service() {
    private val permissionStore by lazy { PermissionStore(applicationContext) }
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var monitoringRunnable: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_MONITORING) {
            stopMonitoring()
            return START_NOT_STICKY
        }
        if (!PermissionAccess.hasUsageAccess(this) ||
            permissionStore.selectedPackages().isEmpty() ||
            !PermissionAccess.hasPostNotificationsPermission(this)
        ) {
            stopSelf()
            return START_NOT_STICKY
        }
        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        permissionStore.setBackgroundDetectionEnabled(true)
        startMonitoring()
        return START_STICKY
    }

    override fun onDestroy() {
        monitoringRunnable?.let(handler::removeCallbacks)
        permissionStore.setBackgroundDetectionEnabled(false)
        permissionStore.setDetectedApplication(null)
        super.onDestroy()
    }

    private fun startMonitoring() {
        val task = object : Runnable {
            override fun run() {
                if (!PermissionAccess.hasUsageAccess(this@AppDetectionService) ||
                    !PermissionAccess.hasPostNotificationsPermission(this@AppDetectionService)
                ) {
                    stopMonitoring()
                    return
                }
                val application = PermissionAccess.activeApplication(this@AppDetectionService)
                permissionStore.setDetectedApplication(
                    application?.takeIf { it.packageName in permissionStore.selectedPackages() }?.label,
                )
                handler.postDelayed(this, POLL_INTERVAL_MILLIS)
            }
        }
        monitoringRunnable = task
        handler.post(task)
    }

    private fun stopMonitoring() {
        permissionStore.setBackgroundDetectionEnabled(false)
        permissionStore.setDetectedApplication(null)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.detection_notification_channel),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    private fun buildNotification(): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopService = PendingIntent.getService(
            this,
            1,
            Intent(this, AppDetectionService::class.java).setAction(ACTION_STOP_MONITORING),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(getString(R.string.detection_notification_title))
            .setContentText(getString(R.string.detection_notification_text))
            .setContentIntent(openApp)
            .setOngoing(true)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.stop_detection),
                stopService,
            )
            .build()
    }

    private companion object {
        const val CHANNEL_ID = "nexify_app_detection"
        const val NOTIFICATION_ID = 4215
        const val POLL_INTERVAL_MILLIS = 5_000L
        const val ACTION_STOP_MONITORING = "com.nexify.presence.action.STOP_APP_DETECTION"
    }
}
