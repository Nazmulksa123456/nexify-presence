package com.nexify.presence.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.model.DiscordProfile
import com.nexify.presence.data.permission.DetectedApplication
import com.nexify.presence.data.permission.MediaNotificationData
import com.nexify.presence.feature.permissions.PermissionCenter
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.NexifyPrimaryButton
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.components.SettingSwitchRow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun SettingsScreen(
    compactLayout: Boolean,
    onCompactLayoutChange: (Boolean) -> Unit,
    discordClientConfigured: Boolean,
    discordRedirectUri: String,
    accountAuthorized: Boolean,
    profile: DiscordProfile?,
    profileLoading: Boolean,
    onConnectDiscord: () -> Unit,
    onRefreshProfile: () -> Unit,
    onDisconnectDiscord: () -> Unit,
    notificationAccessGranted: Boolean,
    usageAccessGranted: Boolean,
    notificationsGranted: Boolean,
    backgroundDetectionEnabled: Boolean,
    selectedApplicationCount: Int,
    selectedPackageNames: Set<String>,
    detectedApplication: String?,
    mediaData: MediaNotificationData?,
    installedApplications: List<DetectedApplication>,
    permissionMessage: String?,
    onNotificationAccess: () -> Unit,
    onUsageAccess: () -> Unit,
    onSelectApplications: () -> Unit,
    onSaveApplications: (Set<String>) -> Unit,
    onToggleBackgroundDetection: (Boolean) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = PresenceSpacing.xl,
            vertical = PresenceSpacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(PresenceSpacing.lg),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs)) {
                SectionEyebrow("PREFERENCES")
                Text("Settings", style = MaterialTheme.typography.displaySmall, color = PresenceColors.textPrimary)
                Text(
                    "Your account, device access, and privacy choices.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PresenceColors.textSecondary,
                )
            }
        }
        item {
            NexifyCard {
                SectionEyebrow("DISCORD ACCOUNT")
                Spacer(Modifier.height(PresenceSpacing.md))
                if (accountAuthorized) {
                    if (profile != null) {
                        Text(
                            profile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = PresenceColors.textPrimary,
                        )
                        Text("@${profile.username} · ${profile.id}", color = PresenceColors.textSecondary)
                    } else {
                        Text(
                            "Account authorized · profile details unavailable",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PresenceColors.textSecondary,
                        )
                    }
                    TextButton(onClick = onRefreshProfile, enabled = !profileLoading) {
                        Text(if (profileLoading) "Refreshing…" else "Refresh profile")
                    }
                    TextButton(onClick = onDisconnectDiscord) { Text("Disconnect and clear local account data") }
                } else {
                    Text(
                        "No Discord account is connected.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                    Spacer(Modifier.height(PresenceSpacing.sm))
                    NexifyPrimaryButton("Connect Discord", onConnectDiscord)
                }
                if (!discordClientConfigured) {
                    Text(
                        "This build has no Discord Client ID. Configure DISCORD_CLIENT_ID in Gradle before OAuth can start.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.purpleLight,
                    )
                } else {
                    Text(
                        "Requested scope: identify only · no email, password, or client secret.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textMuted,
                    )
                    Text(
                        "Register this exact redirect URI in your Discord Developer Portal:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                    Text(
                        discordRedirectUri,
                        style = MaterialTheme.typography.bodySmall,
                        color = PresenceColors.purpleLight,
                    )
                }
            }
        }
        item { SectionEyebrow("PERMISSION CENTER") }
        item {
            PermissionCenter(
                notificationAccessGranted = notificationAccessGranted,
                usageAccessGranted = usageAccessGranted,
                notificationsGranted = notificationsGranted,
                backgroundDetectionEnabled = backgroundDetectionEnabled,
                selectedApplicationCount = selectedApplicationCount,
                selectedPackageNames = selectedPackageNames,
                detectedApplication = detectedApplication,
                mediaData = mediaData,
                installedApplications = installedApplications,
                message = permissionMessage,
                onNotificationAccess = onNotificationAccess,
                onUsageAccess = onUsageAccess,
                onSelectApplications = onSelectApplications,
                onSaveApplications = onSaveApplications,
                onToggleBackgroundDetection = onToggleBackgroundDetection,
            )
        }
        item {
            NexifyCard {
                SectionEyebrow("APPEARANCE")
                Spacer(Modifier.height(PresenceSpacing.md))
                SettingSwitchRow(
                    title = "Compact layout",
                    subtitle = "Use tighter spacing across the app.",
                    checked = compactLayout,
                    onCheckedChange = onCompactLayoutChange,
                )
                Spacer(Modifier.height(PresenceSpacing.md))
                Text(
                    "Obsidian surfaces with Nexify violet accents.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
            }
        }
        item {
            NexifyCard {
                SectionEyebrow("PRIVACY & SECURITY")
                Spacer(Modifier.height(PresenceSpacing.md))
                Text(
                    "Discord access tokens are encrypted with an AES-GCM key held by Android Keystore. " +
                        "Profile data, local bio, media metadata, selected app names, and activity presets stay in app-private storage. " +
                        "Nexify never asks for Discord passwords or user tokens and does not log OAuth credentials.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
                Spacer(Modifier.height(PresenceSpacing.md))
                Text(
                    "Only launcher-visible Android apps are listed. No broad package visibility, overlay, wake lock, or battery-exemption permission is requested.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
            }
        }
        item {
            NexifyCard {
                SectionEyebrow("APP INFORMATION")
                Spacer(Modifier.height(PresenceSpacing.md))
                InfoRow("App", "Nexify Presence")
                InfoRow("Version", "0.1.0 · early access")
                InfoRow("Platform", "Android · Kotlin + Jetpack Compose")
            }
        }
        item {
            NexifyCard {
                SectionEyebrow("FUTURE RICH PRESENCE")
                Spacer(Modifier.height(PresenceSpacing.md))
                Text(
                    "Discord's official Social SDK supports Android through C++ integrations, but this Kotlin companion does not include that bridge. " +
                        "This app currently retrieves basic account profile data with the official identify scope; it does not publish Rich Presence. " +
                        "Console game selection remains manual.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PresenceColors.textMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = PresenceColors.textPrimary)
    }
    Spacer(Modifier.height(PresenceSpacing.sm))
}
