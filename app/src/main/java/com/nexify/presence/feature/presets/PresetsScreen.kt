package com.nexify.presence.feature.presets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.NexifyPrimaryButton
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing

@Composable
fun PresetsScreen(
    builtInPresets: List<ActivityConfiguration>,
    savedPresets: List<ActivityConfiguration>,
    compactLayout: Boolean,
    onChoose: (ActivityConfiguration) -> Unit,
    onEdit: (ActivityConfiguration) -> Unit,
    onDuplicate: (ActivityConfiguration) -> Unit,
    onDelete: (ActivityConfiguration) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<ActivityConfiguration?>(null) }

    pendingDelete?.let { preset ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this preset?") },
            text = { Text("“${preset.activityName}” will be removed from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(preset)
                        pendingDelete = null
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Keep preset") }
            },
            containerColor = PresenceColors.surfaceRaised,
            titleContentColor = PresenceColors.textPrimary,
            textContentColor = PresenceColors.textSecondary,
        )
    }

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
                SectionEyebrow("YOUR LIBRARY")
                Text("Presets", style = MaterialTheme.typography.displaySmall, color = PresenceColors.textPrimary)
                Text(
                    "Start from a template or reopen an activity saved on this device.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PresenceColors.textSecondary,
                )
            }
        }
        item {
            SectionEyebrow("STARTER PRESETS")
        }
        builtInPresets.groupBy { it.category }.forEach { (category, presets) ->
            item(key = "starter-$category") {
                SectionEyebrow(category)
            }
            items(presets, key = { it.id }) { preset ->
                PresetCard(
                    preset = preset,
                    saved = false,
                    onChoose = { onChoose(preset) },
                    onEdit = { onChoose(preset) },
                    onDuplicate = null,
                    onDelete = null,
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SectionEyebrow("SAVED ON THIS DEVICE")
                Text(
                    savedPresets.size.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PresenceColors.purpleLight,
                )
            }
        }
        if (savedPresets.isEmpty()) {
            item {
                NexifyCard {
                    Text(
                        "Your presets will appear here",
                        style = MaterialTheme.typography.titleLarge,
                        color = PresenceColors.textPrimary,
                    )
                    Spacer(Modifier.height(PresenceSpacing.xs))
                    Text(
                        "Create an activity and save it. Your configurations stay on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                }
            }
        } else {
            savedPresets.groupBy { it.category }.forEach { (category, presets) ->
                item(key = "saved-$category") { SectionEyebrow(category) }
                items(presets, key = { "saved-${it.id}" }) { preset ->
                    PresetCard(
                        preset = preset,
                        saved = true,
                        onChoose = { onEdit(preset) },
                        onEdit = { onEdit(preset) },
                        onDuplicate = { onDuplicate(preset) },
                        onDelete = { pendingDelete = preset },
                    )
                }
            }
        }
        item {
            Text(
                "Starter presets are examples. Saved presets are local and are not published to Discord.",
                style = MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textMuted,
            )
        }
    }
}

@Composable
private fun PresetCard(
    preset: ActivityConfiguration,
    saved: Boolean,
    onChoose: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    NexifyCard {
        Text(preset.activityName, style = MaterialTheme.typography.titleLarge, color = PresenceColors.textPrimary)
        Spacer(Modifier.height(PresenceSpacing.xs))
        Text(
            listOf(preset.gameName, preset.platformLabel).filter { it.isNotBlank() }.joinToString(" · ")
                .ifBlank { "Custom activity" },
            style = MaterialTheme.typography.bodyMedium,
            color = PresenceColors.purpleLight,
        )
        Text(
            listOf(preset.details, preset.state).filter { it.isNotBlank() }.joinToString(" · "),
            modifier = Modifier.padding(top = PresenceSpacing.xs),
            style = MaterialTheme.typography.bodyMedium,
            color = PresenceColors.textSecondary,
        )
        Spacer(Modifier.height(PresenceSpacing.md))
        if (!saved) {
            NexifyPrimaryButton("Customize preset", onChoose)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.xs),
            ) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Edit") }
                OutlinedButton(onClick = { onDuplicate?.invoke() }, modifier = Modifier.weight(1f)) {
                    Text("Duplicate")
                }
                TextButton(onClick = { onDelete?.invoke() }) { Text("Delete") }
            }
        }
    }
}
