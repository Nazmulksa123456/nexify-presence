package com.nexify.presence.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexify.presence.ui.theme.PresenceColors

@Composable
fun NexifyWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(PresenceColors.purple, PresenceColors.purpleDeep),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "N",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = PresenceColors.textPrimary,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "NEXIFY",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = PresenceColors.textPrimary,
                letterSpacing = 1.2.sp,
            )
            Text(
                text = "PRESENCE",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = PresenceColors.textMuted,
                letterSpacing = 1.5.sp,
            )
        }
    }
}

@Composable
fun SectionEyebrow(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
        color = PresenceColors.textMuted,
    )
}

@Composable
fun DemoBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = PresenceColors.purple.copy(alpha = 0.14f),
    ) {
        Text(
            text = "DEMO DATA",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = PresenceColors.purpleLight,
        )
    }
}

@Composable
fun ProfileAvatar(monogram: String, modifier: Modifier = Modifier, large: Boolean = false) {
    val avatarSize = if (large) 76.dp else 42.dp
    Box(
        modifier = modifier
            .size(avatarSize)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(PresenceColors.purpleLight, PresenceColors.purpleDeep),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = monogram,
            style = if (large) {
                androidx.compose.material3.MaterialTheme.typography.titleLarge
            } else {
                androidx.compose.material3.MaterialTheme.typography.titleMedium
            },
            color = PresenceColors.textPrimary,
        )
    }
}

@Composable
fun ConnectionStatusCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PresenceColors.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, PresenceColors.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(PresenceColors.surfaceHighlight),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "D",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = PresenceColors.textSecondary,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Discord",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = PresenceColors.textPrimary,
                )
                Text(
                    text = "Connect in a future update",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = PresenceColors.surfaceHighlight,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(PresenceColors.textMuted),
                    )
                    Text(
                        text = "OFFLINE",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = PresenceColors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityPreviewCard(
    name: String,
    details: String,
    state: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = PresenceColors.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, PresenceColors.outline),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SectionEyebrow("Activity preview")
                Text(
                    text = "SAMPLE",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = PresenceColors.purpleLight,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    PresenceColors.purpleDeep.copy(alpha = 0.9f),
                                    PresenceColors.surfaceHighlight,
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "✦",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                        color = PresenceColors.purpleLight,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = name,
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = PresenceColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = details,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = state,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(PresenceColors.outline),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Preview only · nothing is being sent to Discord",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textMuted,
            )
        }
    }
}
