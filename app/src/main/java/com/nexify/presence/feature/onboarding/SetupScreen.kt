package com.nexify.presence.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexify.presence.feature.permissions.PermissionCenter
import com.nexify.presence.data.permission.DetectedApplication
import com.nexify.presence.data.permission.MediaNotificationData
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
            vertical = PresenceSpacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(PresenceSpacing.lg),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs)) {
                SectionEyebrow("WELCOME TO NEXIFY")
                Text(
                    "Set up at your pace.",
                    style = MaterialTheme.typography.displaySmall,
                    color = PresenceColors.textPrimary,
                )
                Text(
                    "Connect Discord or enable only the Android access you want. You can skip everything and create activities manually.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PresenceColors.textSecondary,
                )
            }
        }
        item {
            OutlinedButton(
                onClick = onConnectDiscord,
                enabled = discordClientConfigured,
            ) {
                Text(if (discordClientConfigured) "Connect Discord · optional" else "Discord sign-in not configured")
            }
            if (!discordClientConfigured || connectionMessage != null) {
                Text(
                    connectionMessage
                        ?: "Discord OAuth needs a Client ID configured for this build; no ID or secret is bundled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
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
            )
        }
        item {
            Spacer(Modifier.height(PresenceSpacing.xs))
            NexifyPrimaryButton("Finish setup", onFinishSetup)
        }
        item {
            OutlinedButton(onClick = onFinishSetup) {
                Text("Skip setup and use manual activities")
            }
        }
        item {
            Text(
                "System access is optional and is never enabled silently.",
                style = MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textMuted,
            )
        }
    }
}
