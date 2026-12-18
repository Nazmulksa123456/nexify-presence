package com.nexify.presence.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexify.presence.ui.theme.PresenceColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun DiscordRemoteImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackText: String = "",
    circular: Boolean = false,
) {
    val context = LocalContext.current
    val image = produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        key1 = imageUrl,
    ) {
        value = withContext(Dispatchers.IO) {
            if (imageUrl.isNullOrBlank()) {
                null
            } else if (Uri.parse(imageUrl).scheme == "content") {
                try {
                    context.contentResolver.openInputStream(Uri.parse(imageUrl))
                        ?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                } catch (_: Exception) {
                    null
                }
            } else {
                var connection: HttpURLConnection? = null
                try {
                    val url = URL(imageUrl)
                    if (url.protocol != "https" || url.host != "cdn.discordapp.com") {
                        null
                    } else {
                        connection = url.openConnection() as HttpURLConnection
                        connection.connectTimeout = IMAGE_TIMEOUT_MILLIS
                        connection.readTimeout = IMAGE_TIMEOUT_MILLIS
                        connection.instanceFollowRedirects = false
                        connection.setRequestProperty("User-Agent", "NexifyPresence/0.1")
                        if (connection.responseCode in 200..299) {
                            connection.inputStream.use { stream ->
                                BitmapFactory.decodeStream(stream)?.asImageBitmap()
                            }
                        } else {
                            null
                        }
                    }
                } catch (_: Exception) {
                    null
                } finally {
                    connection?.disconnect()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .then(if (circular) Modifier.clip(CircleShape) else Modifier)
            .background(
                Brush.linearGradient(
                    listOf(PresenceColors.purpleLight, PresenceColors.purpleDeep),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = image.value
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
            )
        } else if (fallbackText.isNotBlank()) {
            Text(
                fallbackText.take(2).uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = PresenceColors.textPrimary,
            )
        }
    }
}

private const val IMAGE_TIMEOUT_MILLIS = 10_000
