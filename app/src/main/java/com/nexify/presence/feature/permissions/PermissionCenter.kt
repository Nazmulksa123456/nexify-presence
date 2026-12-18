package com.nexify.presence.feature.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.permission.DetectedApplication
import com.nexify.presence.data.permission.MediaNotificationData
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.components.SettingSwitchRow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun PermissionCenter(
    notificationAccessGranted: Boolean,
    usageAccessGranted: Boolean,
    notificationsGranted: Boolean,
    backgroundDetectionEnabled: Boolean,
    selectedApplicationCount: Int,
    selectedPackageNames: Set<String>,
    detectedApplication: String?,
    mediaData: MediaNotificationData?,
    installedApplications: List<DetectedApplication>,
    message: String?,
    onNotificationAccess: () -> Unit,
    onUsageAccess: () -> Unit,
    onSelectApplications: () -> Unit,
    onSaveApplications: (Set<String>) -> Unit,
    onToggleBackgroundDetection: (Boolean) -> Unit,
) {
    var showApplicationPicker by remember { mutableStateOf(false) }
    var selectedPackages by remember(installedApplications, selectedPackageNames) {
        mutableStateOf(selectedPackageNames.toSet())
    }

    if (showApplicationPicker) {
        AlertDialog(
            onDismissRequest = { showApplicationPicker = false },
            title = { Text("Choose Android apps") },
            text = {
                Column {
                    Text(
                        "Only selected apps are tracked. Usage data stays on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                    Spacer(Modifier.height(PresenceSpacing.sm))
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        items(installedApplications, key = { it.packageName }) { application ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = application.packageName in selectedPackages,
                                    onCheckedChange = { checked ->
                                        selectedPackages = if (checked) {
                                            selectedPackages + application.packageName
                                        } else {
                                            selectedPackages - application.packageName
                                        }
                                    },
                                )
                                Column {
                                    Text(
                                        application.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PresenceColors.textPrimary,
                                    )
                                    Text(
                                        application.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PresenceColors.textMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveApplications(selectedPackages)
                        showApplicationPicker = false
                    },
                ) { Text("Save selection") }
            },
            dismissButton = {
                TextButton(onClick = { showApplicationPicker = false }) { Text("Cancel") }
            },
            containerColor = PresenceColors.surfaceRaised,
            titleContentColor = PresenceColors.textPrimary,
            textContentColor = PresenceColors.textSecondary,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.md)) {
        NexifyCard {
            SectionEyebrow("1 · MEDIA DETECTION")
            Spacer(Modifier.height(PresenceSpacing.xs))
            Text(
                "Reads media title, artist and playback state from active media sessions.",
                style = MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textSecondary,
            )
            StatusLine("Notification access", notificationAccessGranted)
            if (mediaData != null) {
                Text(
                    listOf(mediaData.title, mediaData.artist, mediaData.playbackState)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.purpleLight,
                )
            } else if (notificationAccessGranted) {
                Text(
                    "No active media session was found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
            Spacer(Modifier.height(PresenceSpacing.xs))
            OutlinedButton(
                onClick = onNotificationAccess,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (notificationAccessGranted) "Manage notification access" else "Open notification access")
            }
        }

        NexifyCard {
            SectionEyebrow("2 · APP DETECTION")
            Spacer(Modifier.height(PresenceSpacing.xs))
            Text(
                "Usage Access checks which selected Android app is currently in the foreground. " +
                    "It cannot detect PlayStation or Xbox console games.",
                style = MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textSecondary,
            )
            StatusLine("Usage Access", usageAccessGranted)
            if (!detectedApplication.isNullOrBlank()) {
                Text(
                    "Currently detected · $detectedApplication",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.purpleLight,
                )
            }
            OutlinedButton(
                onClick = onUsageAccess,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (usageAccessGranted) "Manage Usage Access" else "Open Usage Access settings")
            }
            OutlinedButton(
                onClick = {
                    onSelectApplications()
                    showApplicationPicker = true
                },
                enabled = usageAccessGranted,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Choose installed apps · $selectedApplicationCount selected")
            }
            Text(
                "Nexify lists launcher-visible apps only; it does not request broad QUERY_ALL_PACKAGES access.",
                style = MaterialTheme.typography.bodySmall,
                color = PresenceColors.textMuted,
            )
        }

        NexifyCard {
            SectionEyebrow("3 · BACKGROUND APP DETECTION")
            Spacer(Modifier.height(PresenceSpacing.xs))
            Text(
                "When enabled, a visible ongoing notification accompanies a foreground service that checks selected apps every few seconds. " +
                    "This does not publish activity to Discord.",
                style = MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textSecondary,
            )
            if (!notificationsGranted) {
                Text(
                    "Android notification permission is needed before Nexify can start its visible monitoring service.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.purpleLight,
                )
            }
            SettingSwitchRow(
                title = "Monitor selected apps",
                subtitle = if (backgroundDetectionEnabled) {
                    "Active · use the persistent notification's Stop action."
                } else {
                    "Off by default. Start only when you choose."
                },
                checked = backgroundDetectionEnabled,
                onCheckedChange = onToggleBackgroundDetection,
            )
            if (message != null) {
                Text(message, style = MaterialTheme.typography.bodyMedium, color = PresenceColors.purpleLight)
            }
            Text(
                "On Android 13+, notification permission is requested only when you enable monitoring. " +
                    "Battery-optimization exemptions are not requested.",
                style = MaterialTheme.typography.bodySmall,
                color = PresenceColors.textMuted,
            )
        }
    }
}

@Composable
private fun StatusLine(label: String, granted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = PresenceSpacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PresenceColors.textPrimary)
        Text(
            if (granted) "GRANTED" else "NOT GRANTED",
            style = MaterialTheme.typography.labelSmall,
            color = if (granted) PresenceColors.accentGreen else PresenceColors.textMuted,
        )
    }
}
