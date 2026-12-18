package com.nexify.presence

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.catalog.GameCatalog
import com.nexify.presence.data.discord.DiscordOAuthRepository
import com.nexify.presence.data.discord.DiscordSocialSdkBridge
import com.nexify.presence.data.local.ActivityStore
import com.nexify.presence.data.local.DiscordProfileStore
import com.nexify.presence.data.local.SecureCredentialStore
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.data.model.ActivityPlatform
import com.nexify.presence.data.model.DiscordProfile
import com.nexify.presence.data.model.SavedGame
import com.nexify.presence.data.permission.AppDetectionService
import com.nexify.presence.data.permission.DetectedApplication
import com.nexify.presence.data.permission.PermissionAccess
import com.nexify.presence.data.permission.PermissionStore
import com.nexify.presence.feature.create.ActivityEditorScreen
import com.nexify.presence.feature.create.CreateScreen
import com.nexify.presence.feature.create.configurationFor
import com.nexify.presence.feature.create.newCustomActivity
import com.nexify.presence.feature.home.HomeScreen
import com.nexify.presence.feature.onboarding.SetupScreen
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

private enum class PermissionExplanation(val title: String, val body: String, val action: String) {
    NOTIFICATIONS(
        "Allow media detection?",
        "Notification access lets Nexify read the title, artist, and playback state from active media sessions. This stays on this device.",
        "Open notification access",
    ),
    USAGE(
        "Allow app detection?",
        "Usage Access lets Nexify identify which selected Android app is in the foreground. It cannot detect PlayStation or Xbox console games.",
        "Open Usage Access",
    ),
}

private data class PermissionSnapshot(
    val notificationAccess: Boolean = false,
    val usageAccess: Boolean = false,
    val postNotifications: Boolean = false,
    val backgroundDetectionEnabled: Boolean = false,
    val selectedPackages: Set<String> = emptySet(),
    val detectedApplication: String? = null,
    val mediaData: com.nexify.presence.data.permission.MediaNotificationData? = null,
)

class MainActivity : ComponentActivity() {
    private lateinit var activityStore: ActivityStore
    private lateinit var permissionStore: PermissionStore
    private lateinit var discordRepository: DiscordOAuthRepository

    private var permissionSnapshot by mutableStateOf(PermissionSnapshot())
    private var currentProfile by mutableStateOf<DiscordProfile?>(null)
    private var localBio by mutableStateOf("")
    private var accountAuthorized by mutableStateOf(false)
    private var profileLoading by mutableStateOf(false)
    private var profileError by mutableStateOf<String?>(null)
    private var connectionMessage by mutableStateOf<String?>(null)
    private var publishedActivity by mutableStateOf<ActivityConfiguration?>(null)
    private var activityStopRequested by mutableStateOf(false)
    private var activityBusy by mutableStateOf(false)
    private var activityMessage by mutableStateOf<String?>(null)
    private var permissionMessage by mutableStateOf<String?>(null)
    private var installedApplications by mutableStateOf<List<DetectedApplication>>(emptyList())
    private var pendingRedirect by mutableStateOf<Uri?>(null)
    private var permissionExplanation by mutableStateOf<PermissionExplanation?>(null)
    private var confirmDisconnect by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityStore = ActivityStore(applicationContext)
        permissionStore = PermissionStore(applicationContext)
        discordRepository = DiscordOAuthRepository(
            credentialStore = SecureCredentialStore(applicationContext),
            profileStore = DiscordProfileStore(applicationContext),
        )
        currentProfile = discordRepository.cachedProfile()
        localBio = discordRepository.localBio()
        accountAuthorized = false
        profileLoading = discordRepository.hasCredentials()
        permissionSnapshot = readPermissionSnapshot()
        pendingRedirect = intent?.data

        setContent {
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { granted ->
                if (granted) {
                    startBackgroundDetection()
                } else {
                    permissionMessage =
                        "Notifications were not allowed, so background monitoring was not started."
                }
                permissionSnapshot = readPermissionSnapshot()
            }
            var destination by remember { mutableStateOf(Destination.HOME) }
            var showOnboarding by remember { mutableStateOf(!activityStore.hasCompletedSetup()) }
            var editorConfiguration by remember { mutableStateOf<ActivityConfiguration?>(null) }
            var configurations by remember { mutableStateOf(activityStore.loadConfigurations()) }
            var savedGames by remember { mutableStateOf(activityStore.loadSavedGames()) }
            var compactLayout by remember { mutableStateOf(activityStore.loadCompactLayout()) }
            LaunchedEffect(Unit) {
                if (pendingRedirect != null) processAuthorizationRedirect()
                else if (discordRepository.hasCredentials()) refreshDiscordProfile()
            }

            permissionExplanation?.let { explanation ->
                AlertDialog(
                    onDismissRequest = { permissionExplanation = null },
                    title = { Text(explanation.title) },
                    text = { Text(explanation.body) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                permissionExplanation = null
                                openAndroidSettings(
                                    if (explanation == PermissionExplanation.NOTIFICATIONS) {
                                        Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
                                    } else {
                                        Intent("android.settings.USAGE_ACCESS_SETTINGS")
                                    },
                                )
                            },
                        ) { Text(explanation.action) }
                    },
                    dismissButton = {
                        TextButton(onClick = { permissionExplanation = null }) { Text("Not now") }
                    },
                    containerColor = PresenceColors.surfaceRaised,
                    titleContentColor = PresenceColors.textPrimary,
                    textContentColor = PresenceColors.textSecondary,
                )
            }

            if (confirmDisconnect) {
                AlertDialog(
                    onDismissRequest = { confirmDisconnect = false },
                    title = { Text("Disconnect Discord?") },
                    text = {
                        Text(
                            "Nexify will erase the locally stored OAuth tokens and cached Discord profile. " +
                                "The authorization may remain listed in Discord's Authorized Apps until you revoke it there.",
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                discordRepository.disconnect()
                                currentProfile = null
                                localBio = ""
                                accountAuthorized = false
                                profileError = null
                                connectionMessage = null
                                confirmDisconnect = false
                            },
                        ) { Text("Disconnect and clear") }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") }
                    },
                    containerColor = PresenceColors.surfaceRaised,
                    titleContentColor = PresenceColors.textPrimary,
                    textContentColor = PresenceColors.textSecondary,
                )
            }

            if (showOnboarding) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PresenceColors.background,
                ) {
                    SetupScreen(
                        notificationAccessGranted = permissionSnapshot.notificationAccess,
                        usageAccessGranted = permissionSnapshot.usageAccess,
                        notificationsGranted = permissionSnapshot.postNotifications,
                        backgroundDetectionEnabled = permissionSnapshot.backgroundDetectionEnabled,
                        selectedApplicationCount = permissionSnapshot.selectedPackages.size,
                        selectedPackageNames = permissionSnapshot.selectedPackages,
                        detectedApplication = permissionSnapshot.detectedApplication,
                        mediaData = permissionSnapshot.mediaData,
                        installedApplications = installedApplications,
                        permissionMessage = permissionMessage,
                        discordClientConfigured = discordRepository.isConfigured,
                        connectionMessage = connectionMessage,
                        onConnectDiscord = ::startDiscordAuthorization,
                        onNotificationAccess = {
                            permissionExplanation = PermissionExplanation.NOTIFICATIONS
                        },
                        onUsageAccess = {
                            permissionExplanation = PermissionExplanation.USAGE
                        },
                        onSelectApplications = ::loadInstalledApplications,
                        onSaveApplications = ::saveSelectedApplications,
                        onToggleBackgroundDetection = { enabled ->
                            toggleBackgroundDetection(enabled, notificationPermissionLauncher)
                        },
                        onFinishSetup = {
                            activityStore.saveSetupComplete(true)
                            showOnboarding = false
                        },
                    )
                }
            } else {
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
                                    icon = { NavGlyph(kind = item.icon, selected = destination == item) },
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
                        modifier = Modifier.fillMaxSize().padding(contentPadding),
                        color = PresenceColors.background,
                    ) {
                        when (destination) {
                            Destination.HOME -> HomeScreen(
                                profile = currentProfile,
                                localBio = localBio,
                                accountAuthorized = accountAuthorized,
                                profileLoading = profileLoading,
                                profileError = profileError ?: connectionMessage,
                                discordClientConfigured = discordRepository.isConfigured,
                                onConnectDiscord = ::startDiscordAuthorization,
                                onRefreshProfile = ::refreshDiscordProfile,
                                onDisconnectDiscord = { confirmDisconnect = true },
                                onUpdateLocalBio = { bio ->
                                    discordRepository.updateLocalBio(bio)
                                    localBio = bio
                                    currentProfile = currentProfile?.copy(localBio = bio)
                                },
                                publishedActivity = publishedActivity,
                                activityStopRequested = activityStopRequested,
                                activityBusy = activityBusy,
                                activityMessage = activityMessage,
                                onEditActivity = {
                                    editorConfiguration = publishedActivity
                                    destination = Destination.CREATE
                                },
                                onStopActivity = ::stopDiscordActivity,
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
                                            editorConfiguration = configurationFor(game)
                                        },
                                        onCreateCustom = { editorConfiguration = newCustomActivity() },
                                    )
                                } else {
                                    ActivityEditorScreen(
                                        initialConfiguration = currentEditor,
                                        compactLayout = compactLayout,
                                        hasPublishedActivity = publishedActivity != null && !activityStopRequested,
                                        stopRequested = activityStopRequested,
                                        activityBusy = activityBusy,
                                        activityMessage = activityMessage,
                                        onSave = { configuration ->
                                            val savedConfiguration = configuration.copy(saveGameToLibrary = false)
                                            val updated = if (configurations.any { it.id == configuration.id }) {
                                                configurations.map {
                                                    if (it.id == configuration.id) savedConfiguration else it
                                                }
                                            } else {
                                                configurations + savedConfiguration
                                            }
                                            configurations = updated
                                            activityStore.saveConfigurations(updated)
                                            if (configuration.saveGameToLibrary && configuration.gameName.isNotBlank()) {
                                                val gameCategory = when (configuration.platform) {
                                                    ActivityPlatform.PLAYSTATION ->
                                                        if (configuration.platformLabel.contains("5")) "PS5" else "PS4"
                                                    ActivityPlatform.XBOX ->
                                                        if (configuration.platformLabel.contains("series", true)) {
                                                            "Xbox Series"
                                                        } else {
                                                            "Xbox One"
                                                        }
                                                    ActivityPlatform.PC -> "My games"
                                                    ActivityPlatform.CUSTOM -> "Custom"
                                                }
                                                savedGames = savedGames.filterNot {
                                                    it.name.equals(configuration.gameName.trim(), true) &&
                                                        it.platform == configuration.platform
                                                } + SavedGame(
                                                    name = configuration.gameName.trim(),
                                                    platform = configuration.platform,
                                                    category = gameCategory,
                                                    image = configuration.customGameImage.trim(),
                                                )
                                                activityStore.saveSavedGames(savedGames)
                                            }
                                            editorConfiguration = null
                                            destination = Destination.PRESETS
                                        },
                                        onPublish = ::publishDiscordActivity,
                                        onStop = ::stopDiscordActivity,
                                        onCancel = { editorConfiguration = null },
                                    )
                                }
                            }

                            Destination.PRESETS -> PresetsScreen(
                                builtInPresets = GameCatalog.presets,
                                savedPresets = configurations,
                                compactLayout = compactLayout,
                                onChoose = { preset ->
                                    editorConfiguration = preset.copy(id = java.util.UUID.randomUUID().toString())
                                    destination = Destination.CREATE
                                },
                                onEdit = { preset ->
                                    editorConfiguration = preset
                                    destination = Destination.CREATE
                                },
                                onDuplicate = { preset ->
                                    val duplicate = preset.copy(
                                        id = java.util.UUID.randomUUID().toString(),
                                        activityName = "${preset.activityName} copy",
                                        saveGameToLibrary = false,
                                    )
                                    configurations = configurations + duplicate
                                    activityStore.saveConfigurations(configurations)
                                },
                                onDelete = { preset ->
                                    configurations = configurations.filterNot { it.id == preset.id }
                                    activityStore.saveConfigurations(configurations)
                                },
                            )

                            Destination.SETTINGS -> SettingsScreen(
                                compactLayout = compactLayout,
                                onCompactLayoutChange = {
                                    compactLayout = it
                                    activityStore.saveCompactLayout(it)
                                },
                                discordClientConfigured = discordRepository.isConfigured,
                                discordRedirectUri = discordRepository.redirectUri,
                                accountAuthorized = accountAuthorized,
                                profile = currentProfile,
                                profileLoading = profileLoading,
                                onConnectDiscord = ::startDiscordAuthorization,
                                onRefreshProfile = ::refreshDiscordProfile,
                                onDisconnectDiscord = { confirmDisconnect = true },
                                notificationAccessGranted = permissionSnapshot.notificationAccess,
                                usageAccessGranted = permissionSnapshot.usageAccess,
                                notificationsGranted = permissionSnapshot.postNotifications,
                                backgroundDetectionEnabled = permissionSnapshot.backgroundDetectionEnabled,
                                selectedApplicationCount = permissionSnapshot.selectedPackages.size,
                                selectedPackageNames = permissionSnapshot.selectedPackages,
                                detectedApplication = permissionSnapshot.detectedApplication,
                                mediaData = permissionSnapshot.mediaData,
                                installedApplications = installedApplications,
                                permissionMessage = permissionMessage,
                                onNotificationAccess = {
                                    permissionExplanation = PermissionExplanation.NOTIFICATIONS
                                },
                                onUsageAccess = { permissionExplanation = PermissionExplanation.USAGE },
                                onSelectApplications = ::loadInstalledApplications,
                                onSaveApplications = ::saveSelectedApplications,
                                onToggleBackgroundDetection = { enabled ->
                                    toggleBackgroundDetection(enabled, notificationPermissionLauncher)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::activityStore.isInitialized) permissionSnapshot = readPermissionSnapshot()
    }

    override fun onDestroy() {
        if (isFinishing && !isChangingConfigurations) DiscordSocialSdkBridge.shutdown()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingRedirect = intent.data
        if (intent.data != null) processAuthorizationRedirect()
    }

    private fun processAuthorizationRedirect() {
        val uri = pendingRedirect ?: return
        pendingRedirect = null
        if (!discordRepository.isConfigured) {
            connectionMessage = "This build has no Discord Client ID configured."
            return
        }
        profileLoading = true
        profileError = null
        connectionMessage = null
        discordRepository.handleAuthorizationRedirect(uri) { result ->
            profileLoading = false
            result.onSuccess { profile ->
                currentProfile = profile
                accountAuthorized = true
                profileError = null
            }.onFailure { failure ->
                connectionMessage = failure.message ?: "Discord sign-in did not finish."
                accountAuthorized = false
            }
        }
    }

    private fun startDiscordAuthorization() {
        if (!discordRepository.isConfigured) {
            connectionMessage = "Discord OAuth is not configured for this build. Add DISCORD_CLIENT_ID as documented in the README."
            return
        }

        connectionMessage = null
        try {
            val authorizationUri = discordRepository.beginAuthorization()
            startActivity(
                Intent(Intent.ACTION_VIEW, authorizationUri)
                    .addCategory(Intent.CATEGORY_BROWSABLE),
            )
        } catch (_: ActivityNotFoundException) {
            connectionMessage = "No secure browser is available to open Discord authorization."
        } catch (failure: Exception) {
            connectionMessage = failure.message ?: "Could not start Discord authorization."
        }
    }

    private fun publishDiscordActivity(configuration: ActivityConfiguration) {
        if (activityBusy) return
        activityBusy = true
        activityMessage = null
        DiscordSocialSdkBridge.publish(this, configuration) { result ->
            activityBusy = false
            result.onSuccess {
                publishedActivity = configuration
                activityStopRequested = false
                activityMessage = null
            }.onFailure { failure ->
                activityMessage = failure.message
                    ?: "Discord could not confirm this activity. Check Discord and try again."
            }
        }
    }

    private fun stopDiscordActivity() {
        if (activityBusy || publishedActivity == null) return
        DiscordSocialSdkBridge.clearActivity(this)
            .onSuccess {
                activityStopRequested = true
                activityMessage =
                    "Clear request sent to the Discord SDK. It provides no completion callback, so Nexify cannot verify the remote activity has stopped."
            }
            .onFailure { failure ->
                activityMessage = failure.message ?: "Discord could not accept the clear request."
            }
    }

    private fun refreshDiscordProfile() {
        if (!discordRepository.hasCredentials()) {
            profileError = "Connect Discord to load your profile."
            return
        }
        profileLoading = true
        profileError = null
        discordRepository.refreshProfile { result ->
            profileLoading = false
            result.onSuccess { profile ->
                currentProfile = profile
                accountAuthorized = true
                profileError = null
            }.onFailure { failure ->
                profileError = failure.message ?: "Could not refresh the Discord profile."
                accountAuthorized = false
            }
        }
    }

    private fun readPermissionSnapshot(): PermissionSnapshot {
        if (!::permissionStore.isInitialized) return PermissionSnapshot()
        return PermissionSnapshot(
            notificationAccess = PermissionAccess.hasNotificationListenerAccess(this),
            usageAccess = PermissionAccess.hasUsageAccess(this),
            postNotifications = PermissionAccess.hasPostNotificationsPermission(this),
            backgroundDetectionEnabled = permissionStore.isBackgroundDetectionEnabled(),
            selectedPackages = permissionStore.selectedPackages(),
            detectedApplication = permissionStore.detectedApplication(),
            mediaData = permissionStore.mediaNotification(),
        )
    }

    private fun openAndroidSettings(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            permissionMessage = "Android could not open this system settings page on this device."
        }
    }

    private fun loadInstalledApplications() {
        installedApplications = PermissionAccess.installedLaunchableApplications(this)
    }

    private fun saveSelectedApplications(packages: Set<String>) {
        permissionStore.saveSelectedPackages(packages)
        if (packages.isEmpty() && permissionStore.isBackgroundDetectionEnabled()) {
            stopService(Intent(this, AppDetectionService::class.java))
        }
        permissionSnapshot = readPermissionSnapshot()
        permissionMessage = if (packages.isEmpty()) {
            "No apps selected. Background app detection will stay off."
        } else {
            "${packages.size} app(s) selected for on-device detection."
        }
    }

    private fun toggleBackgroundDetection(
        enabled: Boolean,
        notificationPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    ) {
        permissionMessage = null
        if (!enabled) {
            stopService(Intent(this, AppDetectionService::class.java))
            permissionStore.setBackgroundDetectionEnabled(false)
            permissionSnapshot = readPermissionSnapshot()
            return
        }
        if (!PermissionAccess.hasUsageAccess(this)) {
            permissionMessage = "Grant Usage Access first, then turn on monitoring again."
            permissionExplanation = PermissionExplanation.USAGE
            return
        }
        if (permissionStore.selectedPackages().isEmpty()) {
            permissionMessage = "Choose at least one installed app before enabling monitoring."
            return
        }
        if (!PermissionAccess.hasPostNotificationsPermission(this) &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            permissionMessage = "Allow the persistent notification so monitoring remains visible."
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        startBackgroundDetection()
    }

    private fun startBackgroundDetection() {
        if (!PermissionAccess.hasUsageAccess(this)) {
            permissionMessage = "Usage Access was not granted; background monitoring did not start."
            return
        }
        if (permissionStore.selectedPackages().isEmpty()) {
            permissionMessage = "Choose at least one app before enabling monitoring."
            return
        }
        try {
            val serviceIntent = Intent(this, AppDetectionService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
            else startService(serviceIntent)
            permissionStore.setBackgroundDetectionEnabled(true)
            permissionMessage = "Background app detection is active. Use its notification to stop."
            permissionSnapshot = readPermissionSnapshot()
        } catch (failure: Exception) {
            permissionStore.setBackgroundDetectionEnabled(false)
            permissionMessage = failure.message
                ?: "Android did not allow the monitoring service to start."
            permissionSnapshot = readPermissionSnapshot()
        }
    }
}
