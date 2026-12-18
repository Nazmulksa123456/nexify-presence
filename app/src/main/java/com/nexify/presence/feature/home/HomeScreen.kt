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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.demo.demoProfile
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.feature.create.ActivityPreview
import com.nexify.presence.ui.components.ConnectionStatusCard
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.NexifyPrimaryButton
import com.nexify.presence.ui.components.NexifyWordmark
import com.nexify.presence.ui.components.ProfileAvatar
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun HomeScreen(
    latestActivity: ActivityConfiguration?,
    compactLayout: Boolean,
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
        item { ProfileCard() }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.sm)) {
                SectionEyebrow("Discord connection")
                ConnectionStatusCard()
                Text(
                    text = "Not connected · this app does not collect Discord credentials.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
        }
        item {
            ActivityPreview(
                configuration = latestActivity,
                useCompactLayout = compactLayout,
            )
        }
        item {
            NexifyCard {
                SectionEyebrow("Make it yours")
                Spacer(Modifier.height(PresenceSpacing.sm))
                Text(
                    text = "Build a local activity profile and keep your favorite setups as presets.",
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = PresenceSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NexifyWordmark()
    }
}

@Composable
private fun WelcomeBlock() {
    Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs)) {
        Text(
            text = "Your presence,",
            style = MaterialTheme.typography.displaySmall,
            color = PresenceColors.textPrimary,
        )
        Text(
            text = "your way.",
            style = MaterialTheme.typography.displaySmall,
            color = PresenceColors.purpleLight,
        )
        Text(
            text = "A little space to make your status feel like you.",
            modifier = Modifier.padding(top = PresenceSpacing.xs),
            style = MaterialTheme.typography.bodyLarge,
            color = PresenceColors.textSecondary,
        )
    }
}

@Composable
private fun ProfileCard() {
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
                                androidx.compose.ui.graphics.Color(0xFF5132A6),
                                androidx.compose.ui.graphics.Color(0xFF32235F),
                                PresenceColors.surfaceHighlight,
                            ),
                        ),
                    ),
            ) {
                SectionEyebrow(
                    text = "PROFILE PREVIEW",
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
                    ProfileAvatar(monogram = demoProfile.avatarMonogram, large = true)
                }
            }
            Column(
                modifier = Modifier.padding(
                    start = PresenceSpacing.lg,
                    top = 54.dp,
                    end = PresenceSpacing.lg,
                    bottom = PresenceSpacing.lg,
                ),
                verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs),
            ) {
                Text(
                    text = demoProfile.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = PresenceColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "@${demoProfile.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.purpleLight,
                )
                Text(
                    text = demoProfile.about,
                    modifier = Modifier.padding(top = PresenceSpacing.xs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
                Spacer(modifier = Modifier.height(PresenceSpacing.sm))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PresenceColors.surfaceRaised)
                        .padding(horizontal = PresenceSpacing.md, vertical = PresenceSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.sm),
                ) {
                    Text(
                        text = "USER ID",
                        style = MaterialTheme.typography.labelSmall,
                        color = PresenceColors.textMuted,
                    )
                    Text(
                        text = demoProfile.userId,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyNote() {
    Text(
        text = "Profile and activity previews are stored on this device only. Nothing here is connected to or published to Discord.",
        modifier = Modifier.padding(horizontal = PresenceSpacing.xs),
        style = MaterialTheme.typography.bodyMedium,
        color = PresenceColors.textMuted,
    )
}
