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
import androidx.compose.material3.Scaffold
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
import com.nexify.presence.data.demo.demoActivity
import com.nexify.presence.ui.components.ActivityPreviewCard
import com.nexify.presence.ui.components.ConnectionStatusCard
import com.nexify.presence.ui.components.DemoBadge
import com.nexify.presence.ui.components.NexifyWordmark
import com.nexify.presence.ui.components.ProfileAvatar
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun HomeScreen() {
    Scaffold(
        containerColor = PresenceColors.background,
        contentColor = PresenceColors.textPrimary,
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(
                start = PresenceSpacing.xl,
                top = PresenceSpacing.md,
                end = PresenceSpacing.xl,
                bottom = 36.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xl),
        ) {
            item {
                Header()
            }
            item {
                WelcomeBlock()
            }
            item {
                ProfileCard()
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionEyebrow("Connection")
                    ConnectionStatusCard()
                }
            }
            item {
                ActivityPreviewCard(
                    name = demoActivity.name,
                    details = demoActivity.details,
                    state = demoActivity.state,
                )
            }
            item {
                FooterNote()
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = PresenceSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        NexifyWordmark()
        DemoBadge()
    }
}

@Composable
private fun WelcomeBlock() {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
            modifier = Modifier.padding(top = 3.dp),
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
                    .height(116.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                purpleGradientStart,
                                purpleGradientMiddle,
                                PresenceColors.surfaceHighlight,
                            ),
                        ),
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 18.dp, end = 18.dp),
                ) {
                    SectionEyebrow("PROFILE PREVIEW")
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(PresenceColors.surface)
                        .padding(4.dp),
                ) {
                    ProfileAvatar(monogram = demoProfile.avatarMonogram, large = true)
                }
            }
            Column(
                modifier = Modifier.padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 19.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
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
                    modifier = Modifier.padding(top = 5.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
                Spacer(modifier = Modifier.height(9.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PresenceColors.surfaceRaised)
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                        overflow = TextOverflow.Clip,
                    )
                }
            }
        }
    }
}

@Composable
private fun FooterNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PresenceColors.surface.copy(alpha = 0.76f))
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "i",
            style = MaterialTheme.typography.titleMedium,
            color = PresenceColors.purpleLight,
        )
        Text(
            text = "This is a visual preview with sample profile details. Discord connection and live activity are not available yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = PresenceColors.textSecondary,
        )
    }
}

private val purpleGradientStart = androidx.compose.ui.graphics.Color(0xFF5132A6)
private val purpleGradientMiddle = androidx.compose.ui.graphics.Color(0xFF32235F)
