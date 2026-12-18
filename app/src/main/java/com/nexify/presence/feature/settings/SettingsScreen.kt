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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.components.SettingSwitchRow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun SettingsScreen(
    compactLayout: Boolean,
    onCompactLayoutChange: (Boolean) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = PresenceSpacing.xl,
            vertical = PresenceSpacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(if (compactLayout) 14.dp else PresenceSpacing.lg),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs)) {
                SectionEyebrow("PREFERENCES")
                Text("Settings", style = MaterialTheme.typography.displaySmall, color = PresenceColors.textPrimary)
                Text(
                    "Make Nexify feel right on your device.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PresenceColors.textSecondary,
                )
            }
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
                SectionEyebrow("APP INFORMATION")
                Spacer(Modifier.height(PresenceSpacing.md))
                InfoRow("App", "Nexify Presence")
                InfoRow("Version", "0.1.0 · early access")
                InfoRow("Platform", "Android · Kotlin + Jetpack Compose")
            }
        }
        item {
            NexifyCard {
                SectionEyebrow("PRIVACY")
                Spacer(Modifier.height(PresenceSpacing.md))
                Text(
                    "Activities, presets, and custom game entries are stored locally on this device. " +
                        "Nexify does not request Discord passwords or user tokens. This app currently makes no Discord connection.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
                Spacer(Modifier.height(PresenceSpacing.md))
                Text(
                    "No additional Android permissions are required.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.purpleLight,
                )
            }
        }
        item {
            NexifyCard {
                SectionEyebrow("FUTURE DISCORD INTEGRATION")
                Spacer(Modifier.height(PresenceSpacing.md))
                Text(
                    "Discord's official Social SDK supports Android through its native C++ integration, " +
                        "but this Kotlin app does not yet include that SDK bridge. Rich Presence publishing " +
                        "is not available here. Game selection is manual; automatic game detection is not implemented.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
            }
        }
        item {
            Text(
                "Local previews and saved presets are separate from live Discord Rich Presence.",
                style = MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textMuted,
            )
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
