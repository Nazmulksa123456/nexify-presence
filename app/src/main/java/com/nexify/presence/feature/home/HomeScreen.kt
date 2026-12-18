package com.nexify.presence.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.data.model.DiscordProfile
import com.nexify.presence.feature.create.ActivityPreview
import com.nexify.presence.ui.components.DiscordRemoteImage
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.NexifyPrimaryButton
import com.nexify.presence.ui.components.NexifyTextField
import com.nexify.presence.ui.components.NexifyWordmark
import com.nexify.presence.ui.components.ProfileAvatar
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun HomeScreen(
    profile: DiscordProfile?,
    localBio: String,
    accountAuthorized: Boolean,
    profileLoading: Boolean,
    profileError: String?,
    discordClientConfigured: Boolean,
    onConnectDiscord: () -> Unit,
    onRefreshProfile: () -> Unit,
    onDisconnectDiscord: () -> Unit,
    onUpdateLocalBio: (String) -> Unit,
    publishedActivity: ActivityConfiguration?,
    activityStopRequested: Boolean,
    activityBusy: Boolean,
    activityMessage: String?,
    onEditActivity: () -> Unit,
    onStopActivity: () -> Unit,
    onCreateActivity: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = PresenceSpacing.xl,
            top = PresenceSpacing.md,
            end = PresenceSpacing.xl,
            bottom = PresenceSpacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(PresenceSpacing.lg),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = PresenceSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NexifyWordmark()
            }
        }
        item {
            ProfileCard(
                profile = profile,
                localBio = localBio,
                accountAuthorized = accountAuthorized,
                profileLoading = profileLoading,
                profileError = profileError,
                discordClientConfigured = discordClientConfigured,
                onConnectDiscord = onConnectDiscord,
                onRefreshProfile = onRefreshProfile,
                onDisconnectDiscord = onDisconnectDiscord,
                onUpdateLocalBio = onUpdateLocalBio,
            )
        }
        item {
            if (publishedActivity != null) {
                Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.sm)) {
                    ActivityPreview(
                        configuration = publishedActivity,
                        useCompactLayout = true,
                        statusLabel = if (activityStopRequested) "STOP REQUESTED" else "LIVE ON DISCORD",
                    )
                    NexifyCard {
                        activityMessage?.let { message ->
                            Text(
                                message,
                                style = MaterialTheme.typography.bodySmall,
                                color = PresenceColors.textSecondary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = onEditActivity, enabled = !activityBusy) {
                                Text("Edit")
                            }
                            OutlinedButton(
                                onClick = onStopActivity,
                                enabled = !activityBusy,
                            ) {
                                Text(if (activityStopRequested) "Retry stop request" else "Stop")
                            }
                        }
                    }
                }
            } else {
                NexifyCard {
                    SectionEyebrow("CURRENT ACTIVITY")
                    Spacer(Modifier.height(PresenceSpacing.sm))
                    Text(
                        if (activityBusy) "Waiting for Discord…" else "No activity is running",
                        style = MaterialTheme.typography.titleLarge,
                        color = PresenceColors.textPrimary,
                    )
                    activityMessage?.let { message ->
                        Text(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PresenceColors.textSecondary,
                        )
                    }
                    Spacer(Modifier.height(PresenceSpacing.md))
                    NexifyPrimaryButton("Create activity", onCreateActivity)
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(
    profile: DiscordProfile?,
    localBio: String,
    accountAuthorized: Boolean,
    profileLoading: Boolean,
    profileError: String?,
    discordClientConfigured: Boolean,
    onConnectDiscord: () -> Unit,
    onRefreshProfile: () -> Unit,
    onDisconnectDiscord: () -> Unit,
    onUpdateLocalBio: (String) -> Unit,
) {
    var showBioEditor by remember { mutableStateOf(false) }
    var bioDraft by remember(localBio) { mutableStateOf(localBio) }

    if (showBioEditor) {
        AlertDialog(
            onDismissRequest = { showBioEditor = false },
            title = { Text("Edit profile note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.sm)) {
                    Text(
                        "This note is private to Nexify; Discord does not provide a bio in its profile endpoint.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                    NexifyTextField(
                        label = "Local bio",
                        value = bioDraft,
                        onValueChange = { bioDraft = it },
                        singleLine = false,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateLocalBio(bioDraft)
                        showBioEditor = false
                    },
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showBioEditor = false }) { Text("Cancel") } },
            containerColor = PresenceColors.surfaceRaised,
            titleContentColor = PresenceColors.textPrimary,
            textContentColor = PresenceColors.textSecondary,
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = PresenceColors.surface,
        border = BorderStroke(1.dp, PresenceColors.outline),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                profile?.accentColor?.let { Color(0xFF000000 or it.toLong()) }
                                    ?: Color(0xFF6446C5),
                                Color(0xFF30205F),
                                PresenceColors.surfaceHighlight,
                            ),
                        ),
                    ),
            ) {
                if (profile?.bannerUrl != null) {
                    DiscordRemoteImage(
                        imageUrl = profile.bannerUrl,
                        contentDescription = "Discord profile banner",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = PresenceSpacing.lg)
                        .clip(RoundedCornerShape(24.dp))
                        .background(PresenceColors.surface)
                        .padding(4.dp),
                ) {
                    if (profile != null) {
                        DiscordRemoteImage(
                            imageUrl = profile.avatarUrl,
                            contentDescription = "Discord avatar",
                            modifier = Modifier.size(82.dp),
                            fallbackText = profile.displayName,
                            circular = true,
                        )
                    } else {
                        ProfileAvatar(monogram = "?", large = true)
                    }
                }
            }
            Column(
                modifier = Modifier.padding(
                    start = PresenceSpacing.lg,
                    top = 54.dp,
                    end = PresenceSpacing.lg,
                    bottom = PresenceSpacing.md,
                ),
                verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs),
            ) {
                if (profile != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            profile.displayName,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineSmall,
                            color = PresenceColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        ConnectionBadge(
                            label = when {
                                accountAuthorized -> "CONNECTED"
                                profileLoading -> "CHECKING"
                                else -> "NOT VERIFIED"
                            },
                            connected = accountAuthorized,
                        )
                    }
                    Text(
                        "@${profile.username}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.purpleLight,
                    )
                    Spacer(Modifier.height(PresenceSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("DISCORD ID", style = MaterialTheme.typography.labelSmall, color = PresenceColors.textMuted)
                        Text(profile.id, style = MaterialTheme.typography.bodySmall, color = PresenceColors.textSecondary)
                    }
                    Spacer(Modifier.height(PresenceSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (accountAuthorized) {
                            TextButton(onClick = { showBioEditor = true }) { Text("Edit profile") }
                        }
                        TextButton(onClick = onRefreshProfile, enabled = !profileLoading) {
                            Text(if (profileLoading) "Checking…" else "Refresh")
                        }
                        if (profile != null) {
                            TextButton(onClick = onDisconnectDiscord) { Text("Disconnect") }
                        }
                    }
                } else {
                    Text(
                        "Discord profile",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PresenceColors.textPrimary,
                    )
                    Text(
                        if (profileLoading) "Checking your saved account…" else "Connect to show your profile.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                    if (profileLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        NexifyPrimaryButton(
                            text = "Connect Discord",
                            onClick = onConnectDiscord,
                        )
                        if (!discordClientConfigured) {
                            Text(
                                "Discord sign-in is unavailable in this build.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PresenceColors.textMuted,
                            )
                        }
                    }
                }
                profileError?.let { message ->
                    Text(message, style = MaterialTheme.typography.bodySmall, color = PresenceColors.purpleLight)
                }
            }
        }
    }
}

@Composable
private fun ConnectionBadge(label: String, connected: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(PresenceColors.surfaceHighlight)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (connected) PresenceColors.accentGreen else PresenceColors.textMuted),
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (connected) PresenceColors.accentGreen else PresenceColors.textMuted,
        )
    }
}
