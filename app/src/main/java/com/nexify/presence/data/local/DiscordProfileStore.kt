package com.nexify.presence.data.local

import android.content.Context
import com.nexify.presence.data.model.DiscordProfile
import org.json.JSONObject

class DiscordProfileStore(context: Context) {
    private val preferences =
        context.getSharedPreferences("nexify_discord_profile", Context.MODE_PRIVATE)

    fun load(): DiscordProfile? =
        preferences.getString(PROFILE_KEY, null)?.let { stored ->
            val json = JSONObject(stored)
            DiscordProfile(
                id = json.getString("id"),
                username = json.getString("username"),
                globalName = json.optionalString("global_name"),
                avatarHash = json.optionalString("avatar"),
                bannerHash = json.optionalString("banner"),
                accentColor = json.takeIf { it.has("accent_color") && !it.isNull("accent_color") }
                    ?.optInt("accent_color"),
                localBio = loadLocalBio(),
            )
        }

    fun save(profile: DiscordProfile) {
        val json = JSONObject()
            .put("id", profile.id)
            .put("username", profile.username)
            .put("global_name", profile.globalName)
            .put("avatar", profile.avatarHash)
            .put("banner", profile.bannerHash)
        profile.accentColor?.let { json.put("accent_color", it) }
        preferences.edit().putString(PROFILE_KEY, json.toString()).apply()
    }

    fun saveLocalBio(bio: String) {
        preferences.edit().putString(LOCAL_BIO_KEY, bio).apply()
    }

    fun loadLocalBio(): String = preferences.getString(LOCAL_BIO_KEY, "").orEmpty()

    fun clear() {
        preferences.edit().clear().apply()
    }

    private fun JSONObject.optionalString(key: String): String? =
        takeIf { has(key) && !isNull(key) }?.optString(key)?.takeIf(String::isNotBlank)

    private companion object {
        const val PROFILE_KEY = "discord.profile"
        const val LOCAL_BIO_KEY = "discord.local_bio"
    }
}
