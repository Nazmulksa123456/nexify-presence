package com.nexify.presence.data.permission

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

data class MediaNotificationData(
    val title: String,
    val artist: String,
    val playbackState: String,
)

class PermissionStore(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("nexify_permission_state", Context.MODE_PRIVATE)

    fun selectedPackages(): Set<String> =
        preferences.getStringSet(SELECTED_PACKAGES, emptySet())?.toSet().orEmpty()

    fun saveSelectedPackages(packages: Set<String>) {
        preferences.edit().putStringSet(SELECTED_PACKAGES, packages.toSet()).apply()
    }

    fun setBackgroundDetectionEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(BACKGROUND_DETECTION_ENABLED, enabled).apply()
    }

    fun isBackgroundDetectionEnabled(): Boolean =
        preferences.getBoolean(BACKGROUND_DETECTION_ENABLED, false)

    fun setDetectedApplication(label: String?) {
        preferences.edit().putString(DETECTED_APPLICATION, label).apply()
    }

    fun detectedApplication(): String? =
        preferences.getString(DETECTED_APPLICATION, null)?.takeIf(String::isNotBlank)

    fun setMediaNotification(data: MediaNotificationData?) {
        preferences.edit().apply {
            if (data == null) {
                remove(MEDIA_DATA)
            } else {
                putString(
                    MEDIA_DATA,
                    JSONArray()
                        .put(data.title)
                        .put(data.artist)
                        .put(data.playbackState)
                        .toString(),
                )
            }
        }.apply()
    }

    fun mediaNotification(): MediaNotificationData? {
        val serialized = preferences.getString(MEDIA_DATA, null) ?: return null
        val json = JSONArray(serialized)
        return MediaNotificationData(
            title = json.optString(0),
            artist = json.optString(1),
            playbackState = json.optString(2),
        )
    }

    private companion object {
        const val SELECTED_PACKAGES = "selected_packages"
        const val BACKGROUND_DETECTION_ENABLED = "background_detection_enabled"
        const val DETECTED_APPLICATION = "detected_application"
        const val MEDIA_DATA = "media_notification_data"
    }
}
