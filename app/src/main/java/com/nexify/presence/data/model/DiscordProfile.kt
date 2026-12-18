package com.nexify.presence.data.model

data class DiscordProfile(
    val id: String,
    val username: String,
    val globalName: String?,
    val avatarHash: String?,
    val bannerHash: String?,
    val accentColor: Int?,
    val localBio: String = "",
) {
    val displayName: String
        get() = globalName?.takeIf(String::isNotBlank) ?: username

    val avatarUrl: String
        get() {
            val hash = avatarHash
            if (hash == null) {
                val defaultAvatarIndex = ((id.toULongOrNull() ?: 0uL) shr 22).rem(6uL)
                return "https://cdn.discordapp.com/embed/avatars/$defaultAvatarIndex.png?size=256"
            }
            val extension = if (hash.startsWith("a_")) "gif" else "png"
            return "https://cdn.discordapp.com/avatars/$id/$hash.$extension?size=256"
        }

    val bannerUrl: String?
        get() = bannerHash?.let { hash ->
            val extension = if (hash.startsWith("a_")) "gif" else "png"
            "https://cdn.discordapp.com/banners/$id/$hash.$extension?size=1024"
        }
}
