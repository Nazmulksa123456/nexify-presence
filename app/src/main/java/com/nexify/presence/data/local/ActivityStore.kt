package com.nexify.presence.data.local

import android.content.Context
import android.content.SharedPreferences
import com.nexify.presence.data.model.ActivityButton
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.data.model.ActivityPlatform
import com.nexify.presence.data.model.SavedGame
import org.json.JSONArray
import org.json.JSONObject

class ActivityStore(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("nexify_local_data", Context.MODE_PRIVATE)

    fun loadConfigurations(): List<ActivityConfiguration> =
        readArray(CONFIGURATIONS).mapObjects(::configurationFromJson)

    fun saveConfigurations(configurations: List<ActivityConfiguration>) {
        writeArray(CONFIGURATIONS, JSONArray().apply {
            configurations.forEach { put(configurationToJson(it)) }
        })
    }

    fun loadSavedGames(): List<SavedGame> =
        readArray(SAVED_GAMES).mapObjects(::savedGameFromJson)

    fun saveSavedGames(games: List<SavedGame>) {
        writeArray(SAVED_GAMES, JSONArray().apply {
            games.forEach { put(savedGameToJson(it)) }
        })
    }

    fun loadCompactLayout(): Boolean = preferences.getBoolean(COMPACT_LAYOUT, false)

    fun saveCompactLayout(compact: Boolean) {
        preferences.edit().putBoolean(COMPACT_LAYOUT, compact).apply()
    }

    fun hasCompletedSetup(): Boolean = preferences.getBoolean(SETUP_COMPLETE, false)

    fun saveSetupComplete(complete: Boolean) {
        preferences.edit().putBoolean(SETUP_COMPLETE, complete).apply()
    }

    private fun readArray(key: String): JSONArray =
        JSONArray(preferences.getString(key, "[]"))

    private fun writeArray(key: String, value: JSONArray) {
        preferences.edit().putString(key, value.toString()).apply()
    }

    private fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
        buildList {
            for (index in 0 until length()) {
                add(transform(getJSONObject(index)))
            }
        }

    private fun configurationToJson(configuration: ActivityConfiguration) =
        JSONObject().apply {
            put("id", configuration.id)
            put("activityName", configuration.activityName)
            put("gameName", configuration.gameName)
            put("platform", configuration.platform.name)
            put("platformLabel", configuration.platformLabel)
            put("details", configuration.details)
            put("state", configuration.state)
            put("largeImage", configuration.largeImage)
            put("smallImage", configuration.smallImage)
            put("imageText", configuration.imageText)
            put("startTimestamp", configuration.startTimestamp)
            put("endTimestamp", configuration.endTimestamp)
            put("buttons", JSONArray().apply {
                configuration.buttons.take(2).forEach { button ->
                    put(JSONObject().put("label", button.label).put("url", button.url))
                }
            })
            put("category", configuration.category)
            put("saveGameToLibrary", configuration.saveGameToLibrary)
            put("customGameImage", configuration.customGameImage)
        }

    private fun configurationFromJson(json: JSONObject) = ActivityConfiguration(
        id = json.optString("id"),
        activityName = json.optString("activityName"),
        gameName = json.optString("gameName"),
        platform = json.optString("platform").toPlatform(),
        platformLabel = json.optString("platformLabel"),
        details = json.optString("details"),
        state = json.optString("state"),
        largeImage = json.optString("largeImage"),
        smallImage = json.optString("smallImage"),
        imageText = json.optString("imageText"),
        startTimestamp = json.optString("startTimestamp"),
        endTimestamp = json.optString("endTimestamp"),
        buttons = json.optJSONArray("buttons").toButtons(),
        category = json.optString("category", "Gaming"),
        saveGameToLibrary = json.optBoolean("saveGameToLibrary"),
        customGameImage = json.optString("customGameImage"),
    )

    private fun savedGameToJson(game: SavedGame) = JSONObject().apply {
        put("id", game.id)
        put("name", game.name)
        put("platform", game.platform.name)
        put("category", game.category)
        put("image", game.image)
    }

    private fun savedGameFromJson(json: JSONObject) = SavedGame(
        id = json.optString("id"),
        name = json.optString("name"),
        platform = json.optString("platform").toPlatform(),
        category = json.optString("category"),
        image = json.optString("image"),
    )

    private fun String.toPlatform(): ActivityPlatform =
        ActivityPlatform.valueOf(this)

    private fun JSONArray?.toButtons(): List<ActivityButton> {
        val saved = this ?: return listOf(ActivityButton(), ActivityButton())
        return (0 until minOf(saved.length(), 2)).map { index ->
            saved.optJSONObject(index)?.let {
                ActivityButton(it.optString("label"), it.optString("url"))
            } ?: ActivityButton()
        }.let { if (it.size < 2) it + ActivityButton() else it }
    }

    private companion object {
        const val CONFIGURATIONS = "activity_configurations"
        const val SAVED_GAMES = "saved_games"
        const val COMPACT_LAYOUT = "compact_layout"
        const val SETUP_COMPLETE = "setup_complete"
    }
}
