package com.nexify.presence.feature.home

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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.data.model.DiscordProfile
import com.nexify.presence.feature.create.ActivityPreview
import com.nexify.presence.ui.components.ConnectionStatusCard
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
    latestActivity: ActivityConfiguration?,
    profile: DiscordProfile?,
    localBio: String,
    accountAuthorized: Boolean,
    profileLoading: Boolean,
    profileError: String?,
    compactLayout: Boolean,
    discordClientConfigured: Boolean,
    detectedApplication: String?,
    onConnectDiscord: () -> Unit,
    onRefreshProfile: () -> Unit,
    onDisconnectDiscord: () -> Unit,
    onUpdateLocalBio: (String) -> Unit,
    onCreateActivity: () -> Unit,
) {
    val sectionGap = if (compactLayout) PresenceSpacing.lg else PresenceSpacing.xl
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = PresenceSpacing.xl,
            top = PresenceSpacing.md,
            end = PresenceSpacing.xl,
            bottom = PresenceSpacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(sectionGap),
    ) {
        item { Header() }
        item { WelcomeBlock() }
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
            Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.sm)) {
                SectionEyebrow("Discord connection")
                ConnectionStatusCard(connected = accountAuthorized)
                Text(
                    text = if (accountAuthorized) {
                        "Discord account authorization is stored securely on this device."
                    } else {
                        "Profile and activity previews remain local until you connect an account."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
        }
        if (!detectedApplication.isNullOrBlank()) {
            item {
                NexifyCard {
                    SectionEyebrow("LOCAL APP DETECTION")
                    Spacer(Modifier.height(PresenceSpacing.xs))
                    Text(
                        detectedApplication,
                        style = MaterialTheme.typography.titleLarge,
                        color = PresenceColors.textPrimary,
                    )
                    Text(
                        "Detected from your selected Android apps · this is not published to Discord.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                }
            }
        }
        item { ActivityPreview(configuration = latestActivity, useCompactLayout = compactLayout) }
        item {
            NexifyCard {
                SectionEyebrow("Make it yours")
                Spacer(Modifier.height(PresenceSpacing.sm))
                Text(
                    "Build a local activity profile and keep your favorite setups as presets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
                Spacer(Modifier.height(PresenceSpacing.lg))
                NexifyPrimaryButton("Create an activity", onCreateActivity)
            }
        }
        item { PrivacyNote() }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = PresenceSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NexifyWordmark()
    }
}

@Composable
private fun WelcomeBlock() {
    Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs)) {
        Text("Your presence,", style = MaterialTheme.typography.displaySmall, color = PresenceColors.textPrimary)
        Text("your way.", style = MaterialTheme.typography.displaySmall, color = PresenceColors.purpleLight)
        Text(
            "A little space to make your status feel like you.",
            modifier = Modifier.padding(top = PresenceSpacing.xs),
            style = MaterialTheme.typography.bodyLarge,
            color = PresenceColors.textSecondary,
        )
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
            title = { Text("Local profile note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.sm)) {
                    Text(
                        "Discord's official current-user endpoint does not include a bio. This optional note stays on your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                    NexifyTextField(
                        label = "Your local bio",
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
                ) { Text("Save note") }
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
        border = androidx.compose.foundation.BorderStroke(1.dp, PresenceColors.outline),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                profile?.accentColor?.let { Color(0xFF000000 or it.toLong()) }
                                    ?: Color(0xFF5132A6),
                                Color(0xFF32235F),
                                PresenceColors.surfaceHighlight,
                            ),
                        ),
                    ),
            ) {
                if (accountAuthorized && profile?.bannerUrl != null) {
                    DiscordRemoteImage(
                        imageUrl = profile.bannerUrl,
                        contentDescription = "Discord profile banner",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                SectionEyebrow(
                    text = if (accountAuthorized) "DISCORD PROFILE" else "PROFILE PREVIEW",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = PresenceSpacing.lg, end = PresenceSpacing.lg),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = PresenceSpacing.lg)
                        .clip(RoundedCornerShape(24.dp))
                        .background(PresenceColors.surface)
                        .padding(4.dp),
                ) {
                    if (accountAuthorized && profile != null) {
                        DiscordRemoteImage(
                            imageUrl = profile.avatarUrl,
                            contentDescription = "Discord avatar",
                            modifier = Modifier.size(80.dp),
                            fallbackText = profile.displayName,
                            circular = true,
                        )
                    } else {
                        ProfileAvatar(monogram = if (accountAuthorized) "D" else "?", large = true)
                    }
                }
            }
            Column(
                modifier = Modifier.padding(
                    start = PresenceSpacing.lg,
                    top = 56.dp,
                    end = PresenceSpacing.lg,
                    bottom = PresenceSpacing.lg,
                ),
                verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs),
            ) {
                if (accountAuthorized && profile != null) {
                    Text(
                        profile.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PresenceColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "@${profile.username}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.purpleLight,
                    )
                    Spacer(Modifier.height(PresenceSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "USER ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = PresenceColors.textMuted,
                        )
                        Text(
                            profile.id,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PresenceColors.textSecondary,
                        )
                    }
                } else if (accountAuthorized) {
                    Text(
                        if (profileLoading) "Loading your Discord profile…" else "Discord account authorized",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PresenceColors.textPrimary,
                    )
                    Text(
                        "Your profile details are not available yet. Retry to fetch them from Discord.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                } else {
                    Text(
                        if (profileLoading) "Loading your Discord profile…" else "Your Discord profile",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PresenceColors.textPrimary,
                    )
                    Text(
                        "Connect securely to show your real avatar, username and profile details.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                }
                Spacer(Modifier.height(PresenceSpacing.xs))
                Text("LOCAL BIO", style = MaterialTheme.typography.labelSmall, color = PresenceColors.textMuted)
                Text(
                    localBio.ifBlank { "Add an optional note visible only in this app." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
                OutlinedButton(onClick = { showBioEditor = true }) {
                    Text(if (localBio.isBlank()) "Add local bio" else "Edit local bio")
                }

                if (profileLoading) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Refreshing profile…", style = MaterialTheme.typography.bodyMedium, color = PresenceColors.textSecondary)
                    }
                }
                profileError?.let { error ->
                    Text(error, style = MaterialTheme.typography.bodyMedium, color = PresenceColors.purpleLight)
                    if (accountAuthorized) {
                        OutlinedButton(onClick = onRefreshProfile) { Text("Retry profile refresh") }
                    }
                }
                Spacer(Modifier.height(PresenceSpacing.sm))
                if (accountAuthorized) {
                    Row(horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.sm)) {
                        IconButton(
                            onClick = onRefreshProfile,
                            enabled = !profileLoading,
                            modifier = Modifier.size(48.dp).semantics {
                                contentDescription = "Refresh Discord profile"
                            },
                        ) {
                            RefreshGlyph()
                        }
                        TextButton(onClick = onDisconnectDiscord) { Text("Disconnect") }
                    }
                } else {
                    NexifyPrimaryButton(
                        text = if (profileLoading) "Connecting…" else "Continue with Discord",
                        onClick = onConnectDiscord,
                    )
                    if (!discordClientConfigured) {
                        Text(
                            "Discord OAuth needs a Client ID configured for this build; no ID or secret is bundled.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PresenceColors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RefreshGlyph() {
    androidx.compose.foundation.Canvas(Modifier.size(22.dp)) {
        val stroke = 2.dp.toPx()
        val arc = androidx.compose.ui.geometry.Rect(
            left = size.width * 0.18f,
            top = size.height * 0.18f,
            right = size.width * 0.82f,
            bottom = size.height * 0.82f,
        )
        drawArc(
            color = PresenceColors.purpleLight,
            startAngle = 45f,
            sweepAngle = 275f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(arc.left, arc.top),
            size = androidx.compose.ui.geometry.Size(arc.width, arc.height),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
        )
        val arrow = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.72f, size.height * 0.1f)
            lineTo(size.width * 0.88f, size.height * 0.28f)
            lineTo(size.width * 0.64f, size.height * 0.3f)
        }
        drawPath(
            arrow,
            PresenceColors.purpleLight,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
        )
    }
}

@Composable
private fun PrivacyNote() {
    Text(
        "Discord profile data is fetched from the official API and cached locally. Any bio shown here is a separate local note.",
        modifier = Modifier.padding(horizontal = PresenceSpacing.xs),
        style = MaterialTheme.typography.bodyMedium,
        color = PresenceColors.textMuted,
    )
}
