package com.nexify.presence.data.catalog

import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.data.model.ActivityPlatform
import com.nexify.presence.data.model.SavedGame

data class CatalogGame(
    val name: String,
    val platform: ActivityPlatform,
    val category: String,
    val artworkMark: String,
)

object GameCatalog {
    val games = listOf(
        CatalogGame("Minecraft", ActivityPlatform.PC, "Sandbox", "M"),
        CatalogGame("Stardew Valley", ActivityPlatform.PC, "Simulation", "S"),
        CatalogGame("Baldur's Gate 3", ActivityPlatform.PC, "RPG", "B"),
        CatalogGame("Cyberpunk 2077", ActivityPlatform.PC, "RPG", "C"),
        CatalogGame("Elden Ring", ActivityPlatform.PC, "Action RPG", "E"),
        CatalogGame("Valorant", ActivityPlatform.PC, "Competitive", "V"),
        CatalogGame("League of Legends", ActivityPlatform.PC, "Competitive", "L"),
        CatalogGame("Overwatch 2", ActivityPlatform.PC, "Competitive", "O"),
        CatalogGame("Hades II", ActivityPlatform.PC, "Action", "H"),
        CatalogGame("The Sims 4", ActivityPlatform.PC, "Simulation", "S"),
        CatalogGame("Final Fantasy XIV", ActivityPlatform.PC, "MMO", "F"),
        CatalogGame("Apex Legends", ActivityPlatform.PC, "Competitive", "A"),
        CatalogGame("Ghost of Tsushima", ActivityPlatform.PLAYSTATION, "PS5", "G"),
        CatalogGame("Astro Bot", ActivityPlatform.PLAYSTATION, "PS5", "A"),
        CatalogGame("Marvel's Spider-Man 2", ActivityPlatform.PLAYSTATION, "PS5", "S"),
        CatalogGame("God of War Ragnarök", ActivityPlatform.PLAYSTATION, "PS5", "G"),
        CatalogGame("Horizon Forbidden West", ActivityPlatform.PLAYSTATION, "PS5", "H"),
        CatalogGame("The Last of Us Part II", ActivityPlatform.PLAYSTATION, "PS4", "T"),
        CatalogGame("Bloodborne", ActivityPlatform.PLAYSTATION, "PS4", "B"),
        CatalogGame("Ghost of Tsushima", ActivityPlatform.PLAYSTATION, "PS4", "G"),
        CatalogGame("God of War", ActivityPlatform.PLAYSTATION, "PS4", "G"),
        CatalogGame("Halo Infinite", ActivityPlatform.XBOX, "Xbox Series", "H"),
        CatalogGame("Forza Horizon 5", ActivityPlatform.XBOX, "Xbox Series", "F"),
        CatalogGame("Starfield", ActivityPlatform.XBOX, "Xbox Series", "S"),
        CatalogGame("Sea of Thieves", ActivityPlatform.XBOX, "Xbox Series", "S"),
        CatalogGame("Forza Horizon 4", ActivityPlatform.XBOX, "Xbox One", "F"),
        CatalogGame("Ori and the Will of the Wisps", ActivityPlatform.XBOX, "Xbox One", "O"),
        CatalogGame("Gears 5", ActivityPlatform.XBOX, "Xbox One", "G"),
        CatalogGame("Minecraft", ActivityPlatform.XBOX, "Xbox One", "M"),
    )

    val presets: List<ActivityConfiguration> = listOf(
        ActivityConfiguration(
            id = "preset-cozy-gaming",
            activityName = "Cozy evening",
            gameName = "Stardew Valley",
            platform = ActivityPlatform.PC,
            platformLabel = "PC",
            details = "A quiet day on the farm",
            state = "Year 2 · Spring",
            category = "Gaming",
        ),
        ActivityConfiguration(
            id = "preset-ranked-session",
            activityName = "Ranked session",
            gameName = "Valorant",
            platform = ActivityPlatform.PC,
            platformLabel = "PC",
            details = "Queueing for a match",
            state = "Ready when you are",
            category = "Gaming",
        ),
        ActivityConfiguration(
            id = "preset-console-night",
            activityName = "Console night",
            gameName = "Ghost of Tsushima",
            platform = ActivityPlatform.PLAYSTATION,
            platformLabel = "PlayStation 5",
            details = "Exploring Tsushima",
            state = "Photo mode on",
            category = "Gaming",
        ),
        ActivityConfiguration(
            id = "preset-custom-focus",
            activityName = "Deep focus",
            gameName = "",
            platform = ActivityPlatform.CUSTOM,
            platformLabel = "Studio",
            details = "Working on something new",
            state = "Do not disturb",
            category = "Custom",
        ),
        ActivityConfiguration(
            id = "preset-listening",
            activityName = "On repeat",
            gameName = "",
            platform = ActivityPlatform.CUSTOM,
            platformLabel = "Music",
            details = "Finding a new favorite",
            state = "Headphones on",
            category = "Custom",
        ),
    )

    fun allGames(savedGames: List<SavedGame>): List<CatalogGame> =
        games + savedGames.map {
            CatalogGame(it.name, it.platform, it.category, it.image.ifBlank { it.name.take(1).uppercase() })
        }
}
