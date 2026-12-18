package com.nexify.presence.data.discord

import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.nexify.presence.BuildConfig
import com.nexify.presence.data.local.DiscordProfileStore
import com.nexify.presence.data.local.OAuthTokens
import com.nexify.presence.data.local.PendingOAuthRequest
import com.nexify.presence.data.local.SecureCredentialStore
import com.nexify.presence.data.model.DiscordProfile
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class DiscordOAuthRepository(
    private val credentialStore: SecureCredentialStore,
    private val profileStore: DiscordProfileStore,
) {
    val isConfigured: Boolean
        get() = BuildConfig.DISCORD_CLIENT_ID.isNotBlank()

    val redirectUri: String
        get() = "discord-${BuildConfig.DISCORD_CLIENT_ID}:/authorize/callback"

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val requestRunning = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun beginAuthorization(): Uri {
        check(isConfigured) { "Discord OAuth is not configured for this build." }
        val state = secureRandomUrlToken(32)
        val verifier = secureRandomUrlToken(64)
        credentialStore.savePendingRequest(PendingOAuthRequest(state, verifier))
        val challenge = MessageDigest.getInstance("SHA-256")
            .digest(verifier.toByteArray(Charsets.US_ASCII))
            .let { android.util.Base64.encodeToString(it, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING) }

        return Uri.parse(AUTHORIZATION_ENDPOINT).buildUpon()
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", BuildConfig.DISCORD_CLIENT_ID)
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("scope", "identify")
            .appendQueryParameter("state", state)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .build()
    }

    fun handleAuthorizationRedirect(uri: Uri, callback: (Result<DiscordProfile>) -> Unit) {
        if (!requestRunning.compareAndSet(false, true)) return
        executor.execute {
            try {
                val pending = credentialStore.consumePendingRequest()
                    ?: error("No sign-in request is waiting for a response.")
                require(uri.scheme == "discord-${BuildConfig.DISCORD_CLIENT_ID}") {
                    "The sign-in redirect does not match this app."
                }
                require(
                    uri.host == null &&
                        uri.port == -1 &&
                        uri.encodedFragment == null &&
                        uri.path == CALLBACK_PATH
                ) {
                    "The sign-in redirect path is invalid."
                }
                require(uri.getQueryParameters("state").singleOrNull() == pending.state) {
                    "The sign-in response could not be verified. Please try again."
                }
                val issuers = uri.getQueryParameters("iss")
                require(issuers.isEmpty() || (issuers.size == 1 && issuers.single() == DISCORD_ISSUER)) {
                    "The response did not come from Discord."
                }
                val errorCode = uri.getQueryParameters("error").singleOrNull()
                val code = uri.getQueryParameters("code").singleOrNull()
                require(errorCode == null || code == null) {
                    "The sign-in response is invalid."
                }
                errorCode?.let { receivedError ->
                    if (receivedError == "access_denied") error("Discord sign-in was cancelled.")
                    error("Discord sign-in failed: $receivedError")
                }
                val authorizationCode = code ?: error("Discord did not return an authorization code.")
                val tokenJson = postForm(
                    TOKEN_ENDPOINT,
                    mapOf(
                        "client_id" to BuildConfig.DISCORD_CLIENT_ID,
                        "grant_type" to "authorization_code",
                        "code" to authorizationCode,
                        "redirect_uri" to redirectUri,
                        "code_verifier" to pending.verifier,
                    ),
                )
                val tokens = tokenJson.toTokens()
                val profile = fetchProfile(tokens)
                credentialStore.saveTokens(tokens)
                profileStore.save(profile)
                mainHandler.post { callback(Result.success(profile.withLocalBio())) }
            } catch (failure: Exception) {
                mainHandler.post { callback(Result.failure(failure)) }
            } finally {
                requestRunning.set(false)
            }
        }
    }

    fun refreshProfile(callback: (Result<DiscordProfile>) -> Unit) {
        if (!requestRunning.compareAndSet(false, true)) return
        executor.execute {
            try {
                val existingTokens = credentialStore.loadTokens()
                    ?: error("Connect Discord to load your profile.")
                val tokens = if (existingTokens.expiresAtMillis <= System.currentTimeMillis() + TOKEN_REFRESH_MARGIN) {
                    refreshTokens(existingTokens)
                } else {
                    existingTokens
                }
                val profile = try {
                    fetchProfile(tokens)
                } catch (failure: UnauthorizedException) {
                    val refreshToken = tokens.refreshToken ?: throw failure
                    fetchProfile(refreshTokens(tokens.copy(refreshToken = refreshToken)))
                }
                profileStore.save(profile)
                mainHandler.post { callback(Result.success(profile.withLocalBio())) }
            } catch (failure: Exception) {
                mainHandler.post { callback(Result.failure(failure)) }
            } finally {
                requestRunning.set(false)
            }
        }
    }

    fun updateLocalBio(bio: String) {
        profileStore.saveLocalBio(bio)
    }

    fun localBio(): String = profileStore.loadLocalBio()

    fun cachedProfile(): DiscordProfile? = profileStore.load()

    fun hasCredentials(): Boolean = credentialStore.loadTokens() != null

    fun disconnect() {
        credentialStore.clear()
        profileStore.clear()
    }

    private fun refreshTokens(current: OAuthTokens): OAuthTokens {
        val refreshToken = current.refreshToken ?: error("Discord authorization expired. Connect again.")
        val refreshed = postForm(
            TOKEN_ENDPOINT,
            mapOf(
                "client_id" to BuildConfig.DISCORD_CLIENT_ID,
                "grant_type" to "refresh_token",
                "refresh_token" to refreshToken,
            ),
        ).toTokens(previousRefreshToken = refreshToken)
        credentialStore.saveTokens(refreshed)
        return refreshed
    }

    private fun fetchProfile(tokens: OAuthTokens): DiscordProfile {
        val connection = URL(CURRENT_USER_ENDPOINT).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = NETWORK_TIMEOUT_MILLIS
            connection.readTimeout = NETWORK_TIMEOUT_MILLIS
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Authorization", "Bearer ${tokens.accessToken}")
            connection.setRequestProperty("Accept", "application/json")
            val statusCode = connection.responseCode
            if (statusCode == HttpURLConnection.HTTP_UNAUTHORIZED) throw UnauthorizedException()
            if (statusCode !in 200..299) {
                val description = readResponse(connection.errorStream)
                    .let { runCatching { JSONObject(it).optString("message") }.getOrNull() }
                    .orEmpty()
                error(if (description.isBlank()) "Discord profile request failed (HTTP $statusCode)." else description)
            }
            val json = JSONObject(readResponse(connection.inputStream))
            return DiscordProfile(
                id = json.getString("id"),
                username = json.getString("username"),
                globalName = json.optionalString("global_name"),
                avatarHash = json.optionalString("avatar"),
                bannerHash = json.optionalString("banner"),
                accentColor = json.takeIf { it.has("accent_color") && !it.isNull("accent_color") }
                    ?.optInt("accent_color"),
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun postForm(endpoint: String, fields: Map<String, String>): JSONObject {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = NETWORK_TIMEOUT_MILLIS
            connection.readTimeout = NETWORK_TIMEOUT_MILLIS
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("Accept", "application/json")
            val body = fields.entries.joinToString("&") { (key, value) ->
                "${key.formEncode()}=${value.formEncode()}"
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val statusCode = connection.responseCode
            val response = readResponse(
                if (statusCode in 200..299) connection.inputStream else connection.errorStream,
            )
            if (statusCode !in 200..299) {
                val errorCode = runCatching { JSONObject(response).optString("error") }.getOrNull()
                error(if (errorCode.isNullOrBlank()) "Discord authorization failed (HTTP $statusCode)." else "Discord authorization failed: $errorCode")
            }
            return JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONObject.toTokens(previousRefreshToken: String? = null): OAuthTokens {
        val accessToken = getString("access_token")
        val refreshToken = optString("refresh_token").takeIf(String::isNotBlank) ?: previousRefreshToken
        val expiresInSeconds = optLong("expires_in", 0L)
        require(expiresInSeconds > 0) { "Discord returned an invalid token expiry." }
        return OAuthTokens(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAtMillis = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(expiresInSeconds),
        )
    }

    private fun DiscordProfile.withLocalBio(): DiscordProfile =
        copy(localBio = profileStore.loadLocalBio())

    private fun JSONObject.optionalString(key: String): String? =
        takeIf { has(key) && !isNull(key) }?.optString(key)?.takeIf(String::isNotBlank)

    private fun String.formEncode(): String = URLEncoder.encode(this, Charsets.UTF_8.name())

    private fun secureRandomUrlToken(byteCount: Int): String {
        val bytes = ByteArray(byteCount)
        SecureRandom().nextBytes(bytes)
        return android.util.Base64.encodeToString(
            bytes,
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING,
        )
    }

    private fun readResponse(stream: InputStream?): String =
        stream?.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
        }.orEmpty()

    private class UnauthorizedException : Exception("Discord authorization expired. Reconnect Discord.")

    private companion object {
        const val AUTHORIZATION_ENDPOINT = "https://discord.com/oauth2/authorize"
        const val TOKEN_ENDPOINT = "https://discord.com/api/v10/oauth2/token"
        const val CURRENT_USER_ENDPOINT = "https://discord.com/api/v10/users/@me"
        const val DISCORD_ISSUER = "https://discord.com"
        const val CALLBACK_PATH = "/authorize/callback"
        const val NETWORK_TIMEOUT_MILLIS = 15_000
        const val TOKEN_REFRESH_MARGIN = 60_000L
    }
}
