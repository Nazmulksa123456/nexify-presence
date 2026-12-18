package com.nexify.presence.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardType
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
                style = MaterialTheme.typography.titleMedium,
                color = PresenceColors.textPrimary,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "NEXIFY",
                style = MaterialTheme.typography.titleMedium,
                color = PresenceColors.textPrimary,
                letterSpacing = 1.2.sp,
            )
            Text(
                text = "PRESENCE",
                style = MaterialTheme.typography.labelSmall,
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
        style = MaterialTheme.typography.labelSmall,
        color = PresenceColors.textMuted,
    )
}

@Composable
fun ProfileAvatar(monogram: String, modifier: Modifier = Modifier, large: Boolean = false) {
    val avatarSize = if (large) 80.dp else 42.dp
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
            style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            color = PresenceColors.textPrimary,
        )
    }
}

@Composable
fun ConnectionStatusCard(connected: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PresenceColors.surface,
        border = BorderStroke(1.dp, PresenceColors.outline),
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
                Text("D", style = MaterialTheme.typography.titleMedium, color = PresenceColors.textSecondary)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text("Discord", style = MaterialTheme.typography.titleMedium, color = PresenceColors.textPrimary)
                Text(
                    if (connected) "Discord profile authorization" else "Local preview only",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(shape = RoundedCornerShape(50), color = PresenceColors.surfaceHighlight) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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
                        if (connected) "AUTHORIZED" else "NOT CONNECTED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (connected) PresenceColors.accentGreen else PresenceColors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
fun NexifyTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = if (placeholder.isBlank()) null else ({ Text(placeholder) }),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PresenceColors.purple,
            unfocusedBorderColor = PresenceColors.outline,
            focusedLabelColor = PresenceColors.purpleLight,
            cursorColor = PresenceColors.purpleLight,
            focusedTextColor = PresenceColors.textPrimary,
            unfocusedTextColor = PresenceColors.textPrimary,
        ),
    )
}

@Composable
fun NexifyPrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PresenceColors.purple,
            contentColor = Color(0xFF160E2B),
        ),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 5.dp),
        )
    }
}

@Composable
fun NexifyChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PresenceColors.purple.copy(alpha = 0.2f),
            selectedLabelColor = PresenceColors.purpleLight,
            labelColor = PresenceColors.textSecondary,
        ),
    )
}

@Composable
fun NexifyCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = PresenceColors.surface,
        border = BorderStroke(1.dp, PresenceColors.outline),
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun NavGlyph(kind: String, selected: Boolean, modifier: Modifier = Modifier) {
    val color = if (selected) PresenceColors.purpleLight else PresenceColors.textMuted
    Canvas(modifier = modifier.size(24.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        when (kind) {
            "home" -> {
                val roof = Path().apply {
                    moveTo(size.width * 0.15f, size.height * 0.46f)
                    lineTo(centerX, size.height * 0.16f)
                    lineTo(size.width * 0.85f, size.height * 0.46f)
                }
                drawPath(roof, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                drawRoundRect(
                    color,
                    topLeft = Offset(size.width * 0.24f, size.height * 0.42f),
                    size = Size(size.width * 0.52f, size.height * 0.43f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                    style = Stroke(strokeWidth),
                )
                drawLine(
                    color,
                    Offset(centerX, size.height * 0.62f),
                    Offset(centerX, size.height * 0.85f),
                    strokeWidth,
                )
            }
            "create" -> {
                drawLine(
                    color,
                    Offset(centerX, size.height * 0.18f),
                    Offset(centerX, size.height * 0.82f),
                    strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color,
                    Offset(size.width * 0.18f, centerY),
                    Offset(size.width * 0.82f, centerY),
                    strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
            "presets" -> {
                val bookmark = Path().apply {
                    moveTo(size.width * 0.27f, size.height * 0.16f)
                    lineTo(size.width * 0.73f, size.height * 0.16f)
                    lineTo(size.width * 0.73f, size.height * 0.86f)
                    lineTo(centerX, size.height * 0.68f)
                    lineTo(size.width * 0.27f, size.height * 0.86f)
                    close()
                }
                drawPath(bookmark, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
            }
            else -> {
                drawCircle(
                    color,
                    radius = size.minDimension * 0.24f,
                    center = Offset(centerX, centerY),
                    style = Stroke(strokeWidth),
                )
                repeat(8) { index ->
                    val angle = index * (Math.PI / 4.0)
                    val innerRadius = size.minDimension * 0.33f
                    val outerRadius = size.minDimension * 0.43f
                    drawLine(
                        color,
                        Offset(
                            centerX + kotlin.math.cos(angle).toFloat() * innerRadius,
                            centerY + kotlin.math.sin(angle).toFloat() * innerRadius,
                        ),
                        Offset(
                            centerX + kotlin.math.cos(angle).toFloat() * outerRadius,
                            centerY + kotlin.math.sin(angle).toFloat() * outerRadius,
                        ),
                        strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PresenceColors.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = PresenceColors.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
