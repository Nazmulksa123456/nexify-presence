package com.nexify.presence.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nexify.presence.data.permission.DetectedApplication
import com.nexify.presence.data.permission.MediaNotificationData
import com.nexify.presence.feature.permissions.PermissionCenter
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.NexifyPrimaryButton
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun SetupScreen(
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
    discordClientConfigured: Boolean,
    connectionMessage: String?,
    onConnectDiscord: () -> Unit,
    onNotificationAccess: () -> Unit,
    onUsageAccess: () -> Unit,
    onSelectApplications: () -> Unit,
    onSaveApplications: (Set<String>) -> Unit,
    onToggleBackgroundDetection: (Boolean) -> Unit,
    onFinishSetup: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = PresenceSpacing.xl,
            vertical = PresenceSpacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(PresenceSpacing.md),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs)) {
                SectionEyebrow("WELCOME TO NEXIFY")
                Text(
                    "Quick setup",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PresenceColors.textPrimary,
                )
                Text(
                    "Choose what you want to enable. Everything is optional.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
        }
        item {
            NexifyCard {
                SectionEyebrow("DISCORD ACCOUNT")
                Text(
                    "Connect your profile · optional",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
                OutlinedButton(
                    onClick = onConnectDiscord,
                    enabled = discordClientConfigured,
                ) {
                    Text(if (discordClientConfigured) "Connect Discord" else "Sign-in unavailable")
                }
                if (!discordClientConfigured || connectionMessage != null) {
                    Text(
                        connectionMessage ?: "Discord sign-in is not configured in this build.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PresenceColors.textMuted,
                    )
                }
            }
        }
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
                compact = true,
            )
        }
        item {
            NexifyPrimaryButton("Finish setup", onFinishSetup)
            OutlinedButton(
                onClick = onFinishSetup,
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
            ) {
                Text("Skip setup")
            }
        }
    }
}
