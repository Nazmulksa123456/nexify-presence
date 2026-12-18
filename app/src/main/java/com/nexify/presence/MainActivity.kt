package com.nexify.presence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.catalog.GameCatalog
import com.nexify.presence.data.local.ActivityStore
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.data.model.ActivityPlatform
import com.nexify.presence.data.model.SavedGame
import com.nexify.presence.feature.create.ActivityEditorScreen
import com.nexify.presence.feature.create.CreateScreen
import com.nexify.presence.feature.create.configurationFor
import com.nexify.presence.feature.create.newCustomActivity
import com.nexify.presence.feature.home.HomeScreen
import com.nexify.presence.feature.presets.PresetsScreen
import com.nexify.presence.feature.settings.SettingsScreen
import com.nexify.presence.ui.components.NavGlyph
import com.nexify.presence.ui.theme.NexifyTheme
import com.nexify.presence.ui.theme.PresenceColors

private enum class Destination(val label: String, val icon: String) {
    HOME("Home", "home"),
    CREATE("Create", "create"),
    PRESETS("Presets", "presets"),
    SETTINGS("Settings", "settings"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = ActivityStore(applicationContext)
        setContent {
            NexifyTheme {
                var destination by remember { mutableStateOf(Destination.HOME) }
                var editorConfiguration by remember { mutableStateOf<ActivityConfiguration?>(null) }
                var configurations by remember { mutableStateOf(store.loadConfigurations()) }
                var savedGames by remember { mutableStateOf(store.loadSavedGames()) }
                var compactLayout by remember { mutableStateOf(store.loadCompactLayout()) }

                fun persistConfigurations(updated: List<ActivityConfiguration>) {
                    configurations = updated
                    store.saveConfigurations(updated)
                }

                fun edit(configuration: ActivityConfiguration) {
                    editorConfiguration = configuration
                    destination = Destination.CREATE
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = PresenceColors.background,
                    contentColor = PresenceColors.textPrimary,
                    bottomBar = {
                        NavigationBar(
                            containerColor = PresenceColors.surface,
                            contentColor = PresenceColors.textSecondary,
                        ) {
                            Destination.entries.forEach { item ->
                                NavigationBarItem(
                                    selected = destination == item,
                                    onClick = { destination = item },
                                    icon = {
                                        NavGlyph(
                                            kind = item.icon,
                                            selected = destination == item,
                                        )
                                    },
                                    label = { Text(item.label) },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PresenceColors.purpleLight,
                                        selectedTextColor = PresenceColors.purpleLight,
                                        indicatorColor = PresenceColors.purple.copy(alpha = 0.18f),
                                        unselectedIconColor = PresenceColors.textMuted,
                                        unselectedTextColor = PresenceColors.textMuted,
                                    ),
                                )
                            }
                        }
                    },
                ) { contentPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding),
                        color = PresenceColors.background,
                    ) {
                        when (destination) {
                            Destination.HOME -> HomeScreen(
                                latestActivity = configurations.lastOrNull(),
                                compactLayout = compactLayout,
                                onCreateActivity = {
                                    editorConfiguration = newCustomActivity()
                                    destination = Destination.CREATE
                                },
                            )

                            Destination.CREATE -> {
                                val currentEditor = editorConfiguration
                                if (currentEditor == null) {
                                    CreateScreen(
                                        savedGames = savedGames,
                                        compactLayout = compactLayout,
                                        onSelectGame = { game ->
                                            edit(configurationFor(game))
                                        },
                                        onCreateCustom = {
                                            edit(newCustomActivity())
                                        },
                                    )
                                } else {
                                    ActivityEditorScreen(
                                        initialConfiguration = currentEditor,
                                        compactLayout = compactLayout,
                                        onSave = { configuration ->
                                            val savedConfiguration = configuration.copy(
                                                saveGameToLibrary = false,
                                            )
                                            val updated = if (configurations.any { it.id == configuration.id }) {
                                                configurations.map {
                                                    if (it.id == configuration.id) savedConfiguration else it
                                                }
                                            } else {
                                                configurations + savedConfiguration
                                            }
                                            persistConfigurations(updated)
                                            if (configuration.saveGameToLibrary && configuration.gameName.isNotBlank()) {
                                                val gameCategory = when (configuration.platform) {
                                                    ActivityPlatform.PLAYSTATION -> when {
                                                        configuration.platformLabel.contains("5") -> "PS5"
                                                        else -> "PS4"
                                                    }
                                                    ActivityPlatform.XBOX -> if (
                                                        configuration.platformLabel.contains("series", ignoreCase = true)
                                                    ) {
                                                        "Xbox Series"
                                                    } else {
                                                        "Xbox One"
                                                    }
                                                    ActivityPlatform.PC -> "My games"
                                                    ActivityPlatform.CUSTOM -> "Custom"
                                                }
                                                val updatedGames = savedGames.filterNot {
                                                    it.name.equals(configuration.gameName.trim(), ignoreCase = true) &&
                                                        it.platform == configuration.platform
                                                } + SavedGame(
                                                    name = configuration.gameName.trim(),
                                                    platform = configuration.platform,
                                                    category = gameCategory,
                                                    image = configuration.customGameImage.trim(),
                                                )
                                                savedGames = updatedGames
                                                store.saveSavedGames(updatedGames)
                                            }
                                            editorConfiguration = null
                                            destination = Destination.PRESETS
                                        },
                                        onCancel = { editorConfiguration = null },
                                    )
                                }
                            }

                            Destination.PRESETS -> PresetsScreen(
                                builtInPresets = GameCatalog.presets,
                                savedPresets = configurations,
                                compactLayout = compactLayout,
                                onChoose = { preset ->
                                    edit(preset.copy(id = java.util.UUID.randomUUID().toString()))
                                },
                                onEdit = ::edit,
                                onDuplicate = { preset ->
                                    val duplicate = preset.copy(
                                        id = java.util.UUID.randomUUID().toString(),
                                        activityName = "${preset.activityName} copy",
                                        saveGameToLibrary = false,
                                    )
                                    persistConfigurations(configurations + duplicate)
                                },
                                onDelete = { preset ->
                                    persistConfigurations(configurations.filterNot { it.id == preset.id })
                                },
                            )

                            Destination.SETTINGS -> SettingsScreen(
                                compactLayout = compactLayout,
                                onCompactLayoutChange = { compact ->
                                    compactLayout = compact
                                    store.saveCompactLayout(compact)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
