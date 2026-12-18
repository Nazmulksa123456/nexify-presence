package com.nexify.presence.feature.create

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexify.presence.data.catalog.CatalogGame
import com.nexify.presence.data.catalog.GameCatalog
import com.nexify.presence.data.model.ActivityButton
import com.nexify.presence.data.model.ActivityConfiguration
import com.nexify.presence.data.model.ActivityPlatform
import com.nexify.presence.data.model.SavedGame
import com.nexify.presence.ui.components.DiscordRemoteImage
import com.nexify.presence.ui.components.NexifyCard
import com.nexify.presence.ui.components.NexifyChoiceChip
import com.nexify.presence.ui.components.NexifyPrimaryButton
import com.nexify.presence.ui.components.NexifyTextField
import com.nexify.presence.ui.components.SectionEyebrow
import com.nexify.presence.ui.components.SettingSwitchRow
import com.nexify.presence.ui.theme.PresenceColors
import com.nexify.presence.ui.theme.PresenceSpacing
import kotlinx.coroutines.delay

@Composable
fun CreateScreen(
    savedGames: List<SavedGame>,
    compactLayout: Boolean,
    onSelectGame: (CatalogGame) -> Unit,
    onCreateCustom: () -> Unit,
) {
    var selectedPlatform by remember { mutableStateOf(ActivityPlatform.PC) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val visibleGames = GameCatalog.allGames(savedGames)
        .filter { it.platform == selectedPlatform }
        .filter { search.isBlank() || it.name.contains(search.trim(), ignoreCase = true) }
        .filter { selectedCategory == "All" || it.category == selectedCategory }
        .distinctBy { "${it.name}|${it.platform}|${it.category}" }
    val categories = listOf("All") + GameCatalog.allGames(savedGames)
        .filter { it.platform == selectedPlatform }
        .map { it.category }
        .distinct()
        .sorted()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = PresenceSpacing.xl,
            vertical = PresenceSpacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(if (compactLayout) 14.dp else 20.dp),
    ) {
        item {
            ScreenHeading(
                eyebrow = "BUILD YOUR STATUS",
                title = "Create activity",
                subtitle = "Choose a platform or start with a blank activity.",
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.sm),
            ) {
                ActivityPlatform.entries.forEach { platform ->
                    NexifyChoiceChip(
                        label = when (platform) {
                            ActivityPlatform.PC -> "PC games"
                            ActivityPlatform.PLAYSTATION -> "PlayStation"
                            ActivityPlatform.XBOX -> "Xbox"
                            ActivityPlatform.CUSTOM -> "Custom"
                        },
                        selected = selectedPlatform == platform,
                        onClick = {
                            selectedPlatform = platform
                            selectedCategory = "All"
                            search = ""
                        },
                    )
                }
            }
        }
        if (selectedPlatform == ActivityPlatform.CUSTOM) {
            item {
                NexifyCard {
                    SectionEyebrow("START FROM SCRATCH")
                    Spacer(Modifier.height(PresenceSpacing.sm))
                    Text(
                        text = "Make an activity for anything",
                        style = MaterialTheme.typography.titleLarge,
                        color = PresenceColors.textPrimary,
                    )
                    Spacer(Modifier.height(PresenceSpacing.xs))
                    Text(
                        text = "No game or platform is required. Add a name and optional details in the editor.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PresenceColors.textSecondary,
                    )
                    Spacer(Modifier.height(PresenceSpacing.lg))
                    NexifyPrimaryButton(text = "Create custom activity", onClick = onCreateCustom)
                }
            }
            val savedCustomGames = GameCatalog.allGames(savedGames)
                .filter { it.platform == ActivityPlatform.CUSTOM }
            if (savedCustomGames.isNotEmpty()) {
                item { SectionEyebrow("YOUR CUSTOM GAMES") }
                items(savedCustomGames, key = { "custom-${it.name}" }) { game ->
                    GameCatalogCard(game = game, onClick = { onSelectGame(game) })
                }
            }
            item {
                Text(
                    "Add a custom game name and optional image URL in its editor, then save it to My games.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
        } else {
            item {
                NexifyTextField(
                    label = "Search ${selectedPlatform.label} games",
                    value = search,
                    onValueChange = { search = it },
                    placeholder = "Search by game title",
                )
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.xs),
                ) {
                    categories.forEach { category ->
                        NexifyChoiceChip(
                            label = category,
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                        )
                    }
                }
            }
            if (visibleGames.isEmpty()) {
                item {
                    EmptyCatalogState(
                        title = "No games found",
                        message = "Try another search, or add a custom game from the editor.",
                    )
                }
            } else {
                visibleGames.groupBy { it.category }.forEach { (category, games) ->
                    item(key = "category-$category") {
                        SectionEyebrow(
                            when {
                                category.startsWith("PS") -> "${selectedPlatform.label} · $category"
                                category.startsWith("Xbox") -> "$category"
                                else -> category
                            },
                            modifier = Modifier.padding(top = PresenceSpacing.xs),
                        )
                    }
                    items(games, key = { "${it.platform}-${it.category}-${it.name}" }) { game ->
                        GameCatalogCard(game = game, onClick = { onSelectGame(game) })
                    }
                }
            }
            item {
                Text(
                    text = "Game selection is manual. Nexify does not detect games or connect to a platform account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
        }
    }
}

@Composable
private fun GameCatalogCard(game: CatalogGame, onClick: () -> Unit) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PresenceColors.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, PresenceColors.outline),
    ) {
        Row(
            modifier = Modifier.padding(PresenceSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(PresenceColors.purpleDeep, PresenceColors.surfaceHighlight),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (game.artworkMark.startsWith("content://")) {
                    DiscordRemoteImage(
                        imageUrl = game.artworkMark,
                        contentDescription = "${game.name} image",
                        modifier = Modifier.fillMaxSize(),
                        fallbackText = game.artworkMark,
                    )
                } else {
                    Text(
                        game.artworkMark.take(2).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = PresenceColors.purpleLight,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    game.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = PresenceColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    game.category,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                )
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = PresenceColors.textMuted)
        }
    }
}

@Composable
private fun EmptyCatalogState(title: String, message: String) {
    NexifyCard {
        Text(title, style = MaterialTheme.typography.titleLarge, color = PresenceColors.textPrimary)
        Spacer(Modifier.height(PresenceSpacing.xs))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = PresenceColors.textSecondary)
    }
}

@Composable
fun ActivityEditorScreen(
    initialConfiguration: ActivityConfiguration,
    compactLayout: Boolean,
    hasPublishedActivity: Boolean,
    stopRequested: Boolean,
    activityBusy: Boolean,
    activityMessage: String?,
    onSave: (ActivityConfiguration) -> Unit,
    onPublish: (ActivityConfiguration) -> Unit,
    onStop: () -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    var activityName by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.activityName) }
    var gameName by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.gameName) }
    var platformLabel by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.platformLabel) }
    var details by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.details) }
    var state by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.state) }
    var largeImage by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.largeImage) }
    var smallImage by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.smallImage) }
    var imageText by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.imageText) }
    var startTimestamp by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.startTimestamp) }
    var endTimestamp by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.endTimestamp) }
    var customGameImage by remember(initialConfiguration.id) { mutableStateOf(initialConfiguration.customGameImage) }
    var saveGameToLibrary by remember(initialConfiguration.id) {
        mutableStateOf(initialConfiguration.saveGameToLibrary)
    }
    var firstButtonLabel by remember(initialConfiguration.id) {
        mutableStateOf(initialConfiguration.buttons.getOrNull(0)?.label.orEmpty())
    }
    var firstButtonUrl by remember(initialConfiguration.id) {
        mutableStateOf(initialConfiguration.buttons.getOrNull(0)?.url.orEmpty())
    }
    var secondButtonLabel by remember(initialConfiguration.id) {
        mutableStateOf(initialConfiguration.buttons.getOrNull(1)?.label.orEmpty())
    }
    var secondButtonUrl by remember(initialConfiguration.id) {
        mutableStateOf(initialConfiguration.buttons.getOrNull(1)?.url.orEmpty())
    }
    var validationMessage by remember(initialConfiguration.id) { mutableStateOf("") }
    val imagePicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                customGameImage = uri.toString()
                validationMessage = ""
            } catch (failure: SecurityException) {
                validationMessage = failure.message
                    ?: "Android could not keep access to that image. Choose another image."
            }
        }
    }

    val draft = initialConfiguration.copy(
        activityName = activityName,
        gameName = gameName,
        platformLabel = platformLabel,
        details = details,
        state = state,
        largeImage = largeImage,
        smallImage = smallImage,
        imageText = imageText,
        startTimestamp = startTimestamp,
        endTimestamp = endTimestamp,
        customGameImage = customGameImage,
        saveGameToLibrary = saveGameToLibrary,
        buttons = listOf(
            ActivityButton(firstButtonLabel, firstButtonUrl),
            ActivityButton(secondButtonLabel, secondButtonUrl),
        ),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = PresenceSpacing.xl,
            vertical = PresenceSpacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(if (compactLayout) 12.dp else PresenceSpacing.lg),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionEyebrow("ACTIVITY WORKSHOP")
                    Text(
                        "Edit activity",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PresenceColors.textPrimary,
                    )
                }
                TextButton(onClick = onCancel) { Text("Back") }
            }
        }
        item { ActivityPreview(draft, useCompactLayout = compactLayout) }
        item {
            EditorSection(title = "Activity") {
                NexifyTextField("Activity name", activityName, { activityName = it })
                NexifyTextField(
                    "Game name (optional for custom activity)",
                    gameName,
                    { gameName = it },
                )
                NexifyTextField(
                    "Platform label",
                    platformLabel,
                    { platformLabel = it },
                    placeholder = "For example, PlayStation 5 or Studio",
                )
                NexifyTextField(
                    "Details",
                    details,
                    { details = it },
                    placeholder = "What are you doing?",
                )
                NexifyTextField(
                    "State",
                    state,
                    { state = it },
                    placeholder = "A short secondary line",
                )
                OutlinedButton(
                    onClick = { imagePicker.launch(arrayOf("image/*")) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (customGameImage.startsWith("content://")) "Change device image" else "Choose device image")
                }
                if (customGameImage.startsWith("content://")) {
                    DiscordRemoteImage(
                        imageUrl = customGameImage,
                        contentDescription = "Selected custom game image",
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        fallbackText = "Image unavailable",
                    )
                    TextButton(onClick = { customGameImage = "" }) { Text("Remove image") }
                }
                SettingSwitchRow(
                    title = "Save game to My games",
                    subtitle = "Keep this manually added game in the catalog.",
                    checked = saveGameToLibrary,
                    onCheckedChange = { saveGameToLibrary = it },
                )
            }
        }
        item {
            EditorSection(title = "Artwork") {
                NexifyTextField(
                    "Large image key or URL",
                    largeImage,
                    { largeImage = it },
                    placeholder = "Asset key or image URL",
                )
                NexifyTextField(
                    "Small image key or URL",
                    smallImage,
                    { smallImage = it },
                    placeholder = "Optional asset key or URL",
                )
                NexifyTextField(
                    "Image hover text",
                    imageText,
                    { imageText = it },
                    placeholder = "Text shown when hovering over artwork",
                )
            }
        }
        item {
            EditorSection(title = "Activity timing") {
                NexifyTextField(
                    "Start timestamp · Unix seconds (optional)",
                    startTimestamp,
                    { startTimestamp = it },
                    keyboardType = KeyboardType.Number,
                )
                NexifyTextField(
                    "End timestamp · Unix seconds (optional)",
                    endTimestamp,
                    { endTimestamp = it },
                    keyboardType = KeyboardType.Number,
                )
                Text(
                    "These timestamps are sent to Discord when the activity is published.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
        }
        item {
            EditorSection(title = "Activity buttons · up to 2") {
                NexifyTextField("Button 1 label", firstButtonLabel, { firstButtonLabel = it })
                NexifyTextField(
                    "Button 1 URL",
                    firstButtonUrl,
                    { firstButtonUrl = it },
                    placeholder = "https://…",
                    keyboardType = KeyboardType.Uri,
                )
                NexifyTextField("Button 2 label", secondButtonLabel, { secondButtonLabel = it })
                NexifyTextField(
                    "Button 2 URL",
                    secondButtonUrl,
                    { secondButtonUrl = it },
                    placeholder = "https://…",
                    keyboardType = KeyboardType.Uri,
                )
                Text(
                    "Discord shows up to two activity buttons to people viewing your profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                )
            }
        }
        if (hasPublishedActivity) {
            item {
                SectionEyebrow("LIVE ON DISCORD")
            }
        }
        if (activityMessage != null) {
            item {
                Text(
                    activityMessage,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PresenceColors.purple.copy(alpha = 0.12f))
                        .padding(PresenceSpacing.md),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.purpleLight,
                )
            }
        }
        if (validationMessage.isNotBlank()) {
            item {
                Text(
                    validationMessage,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PresenceColors.purple.copy(alpha = 0.12f))
                        .padding(PresenceSpacing.md),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.purpleLight,
                )
            }
        }
        item {
            NexifyPrimaryButton(
                text = when {
                    activityBusy -> "Waiting for Discord…"
                    hasPublishedActivity -> "Update Activity"
                    else -> "Start Activity"
                },
                onClick = {
                    validationMessage = validateDraft(draft)
                    if (validationMessage.isBlank() && !activityBusy) onPublish(draft)
                },
            )
        }
        if (hasPublishedActivity || stopRequested) {
            item {
                OutlinedButton(
                    onClick = onStop,
                    enabled = !activityBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (stopRequested) "Retry Stop Request" else "Stop Activity")
                }
            }
        }
        item {
            NexifyPrimaryButton(
                text = "Save activity preset",
                onClick = {
                    validationMessage = validateDraft(draft)
                    if (validationMessage.isBlank()) onSave(draft)
                },
            )
        }
        item {
            Text(
                "Saving a preset is separate from publishing an activity to Discord.",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = PresenceColors.textMuted,
            )
        }
    }
}

private fun validateDraft(configuration: ActivityConfiguration): String {
    if (configuration.activityName.isBlank()) return "Activity name is required."
    val timestamps = listOf(configuration.startTimestamp, configuration.endTimestamp).filter { it.isNotBlank() }
    if (timestamps.any { timestamp -> timestamp.toLongOrNull()?.let { it < 0 } != false }) {
        return "Timestamps must be non-negative Unix seconds (numbers only)."
    }
    val start = configuration.startTimestamp.toLongOrNull()
    val end = configuration.endTimestamp.toLongOrNull()
    if (start != null && end != null && end < start) return "End timestamp must be after the start timestamp."
    for (button in configuration.buttons.take(2)) {
        if (button.label.isBlank() && button.url.isBlank()) continue
        if (button.label.isBlank() || button.url.isBlank()) return "Each activity button needs both a label and a URL."
        if (!button.url.startsWith("https://", ignoreCase = true) &&
            !button.url.startsWith("http://", ignoreCase = true)
        ) {
            return "Activity button URLs must start with https:// or http://."
        }
    }
    if (configuration.saveGameToLibrary && configuration.gameName.isBlank()) {
        return "Add a game name before saving it to My games."
    }
    return ""
}

@Composable
private fun EditorSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    NexifyCard {
        Text(title, style = MaterialTheme.typography.titleLarge, color = PresenceColors.textPrimary)
        Spacer(Modifier.height(PresenceSpacing.sm))
        Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.md), content = content)
    }
}

@Composable
fun ActivityPreview(
    configuration: ActivityConfiguration?,
    useCompactLayout: Boolean,
    statusLabel: String = "LOCAL",
) {
    val current = configuration ?: ActivityConfiguration(
        activityName = "Midnight Studio",
        gameName = "Creative session",
        platform = ActivityPlatform.CUSTOM,
        platformLabel = "Local preview",
        details = "Designing something new",
        state = "Late night session",
    )
    val startTimestamp = current.startTimestamp.toLongOrNull()?.takeIf { it > 0 }
    var nowSeconds by remember(startTimestamp) {
        mutableLongStateOf(System.currentTimeMillis() / 1000)
    }
    LaunchedEffect(startTimestamp) {
        if (startTimestamp != null) {
            while (true) {
                nowSeconds = System.currentTimeMillis() / 1000
                delay(1000)
            }
        }
    }
    NexifyCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionEyebrow(if (statusLabel == "LOCAL") "ACTIVITY PREVIEW" else "CURRENT ACTIVITY")
            Text(statusLabel, style = MaterialTheme.typography.labelSmall, color = PresenceColors.purpleLight)
        }
        Spacer(Modifier.height(if (useCompactLayout) 12.dp else PresenceSpacing.lg))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(if (useCompactLayout) 48.dp else 58.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(PresenceColors.purpleDeep, PresenceColors.surfaceHighlight),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val image = when {
                    statusLabel == "LOCAL" && current.customGameImage.startsWith("content://") ->
                        current.customGameImage
                    current.largeImage.startsWith("https://", ignoreCase = true) -> current.largeImage
                    else -> null
                }
                if (image != null) {
                    DiscordRemoteImage(
                        imageUrl = image,
                        contentDescription = "${current.activityName} artwork",
                        modifier = Modifier.fillMaxSize(),
                        fallbackText = current.gameName,
                    )
                } else {
                    Text(
                        current.gameName.take(1).ifBlank { "✦" }.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PresenceColors.purpleLight,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    current.activityName.ifBlank { "Untitled activity" },
                    style = MaterialTheme.typography.titleLarge,
                    color = PresenceColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    current.details.ifBlank { current.gameName.ifBlank { "No activity details" } },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOf(current.platformLabel, current.state).filter { it.isNotBlank() }.joinToString(" · ")
                        .ifBlank { "Local activity" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PresenceColors.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                startTimestamp?.let { startedAt ->
                    Text(
                        "Elapsed · ${formatElapsed((nowSeconds - startedAt).coerceAtLeast(0))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PresenceColors.textMuted,
                    )
                }
            }
        }
        val buttons = current.buttons.filter { it.label.isNotBlank() }
        if (buttons.isNotEmpty()) {
            Spacer(Modifier.height(PresenceSpacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(PresenceSpacing.sm)) {
                buttons.take(2).forEach { button ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PresenceColors.surfaceHighlight,
                    ) {
                        Text(
                            button.label,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = PresenceColors.purpleLight,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(PresenceSpacing.md))
        Text(
            when {
                statusLabel == "LOCAL" -> "Local preview only · not connected to Discord"
                statusLabel == "LIVE ON DISCORD" -> "Discord confirmed this activity update"
                else -> "Clear request sent · Discord does not provide a stop confirmation callback"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = PresenceColors.textMuted,
        )
    }
}

private fun formatElapsed(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

@Composable
private fun ScreenHeading(eyebrow: String, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(PresenceSpacing.xs)) {
        SectionEyebrow(eyebrow)
        Text(title, style = MaterialTheme.typography.displaySmall, color = PresenceColors.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = PresenceColors.textSecondary)
    }
}

fun newCustomActivity(): ActivityConfiguration =
    ActivityConfiguration(category = "Custom", platform = ActivityPlatform.CUSTOM)

fun configurationFor(game: CatalogGame): ActivityConfiguration =
    ActivityConfiguration(
        activityName = game.name,
        gameName = game.name,
        platform = game.platform,
        platformLabel = when {
            game.platform == ActivityPlatform.PLAYSTATION -> "PlayStation ${game.category.removePrefix("PS")}"
            game.platform == ActivityPlatform.XBOX -> game.category
            else -> game.platform.label
        },
        details = "Playing ${game.name}",
        state = "Set your current status",
        category = "Gaming",
        saveGameToLibrary = false,
    )
