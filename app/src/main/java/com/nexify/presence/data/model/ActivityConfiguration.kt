package com.nexify.presence.data.model

import java.util.UUID

enum class ActivityPlatform(val label: String) {
    PC("PC"),
    PLAYSTATION("PlayStation"),
    XBOX("Xbox"),
    CUSTOM("Custom"),
}

data class ActivityButton(
    val label: String = "",
    val url: String = "",
)

data class ActivityConfiguration(
    val id: String = UUID.randomUUID().toString(),
    val activityName: String = "",
    val gameName: String = "",
    val platform: ActivityPlatform = ActivityPlatform.CUSTOM,
    val platformLabel: String = "",
    val details: String = "",
    val state: String = "",
    val largeImage: String = "",
    val smallImage: String = "",
    val imageText: String = "",
    val startTimestamp: String = "",
    val endTimestamp: String = "",
    val buttons: List<ActivityButton> = listOf(ActivityButton(), ActivityButton()),
    val category: String = "Gaming",
    val saveGameToLibrary: Boolean = false,
    val customGameImage: String = "",
)

data class SavedGame(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val platform: ActivityPlatform,
    val category: String,
    val image: String = "",
)
