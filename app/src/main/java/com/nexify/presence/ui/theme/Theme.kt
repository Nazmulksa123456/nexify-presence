package com.nexify.presence.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NexifyDarkColors = darkColorScheme(
    primary = PresenceColors.purple,
    onPrimary = Color(0xFF160E2B),
    secondary = PresenceColors.purpleLight,
    background = PresenceColors.background,
    onBackground = PresenceColors.textPrimary,
    surface = PresenceColors.surface,
    onSurface = PresenceColors.textPrimary,
    surfaceVariant = PresenceColors.surfaceRaised,
    onSurfaceVariant = PresenceColors.textSecondary,
    outline = PresenceColors.outline,
)

@Composable
fun NexifyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexifyDarkColors,
        typography = NexifyTypography,
        content = content,
    )
}
