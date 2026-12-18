package com.nexify.presence.data.local

import android.content.Context
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class OAuthTokens(
    val accessToken: String,
    val refreshToken: String?,
    val expiresAtMillis: Long,
)

data class PendingOAuthRequest(
    val state: String,
    val verifier: String,
)

class SecureCredentialStore(context: Context) {
    private val preferences =
        context.getSharedPreferences("nexify_secure_credentials", Context.MODE_PRIVATE)
    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }

    @Synchronized
    fun saveTokens(tokens: OAuthTokens) {
        val payload = JSONObject()
            .put("access_token", tokens.accessToken)
            .put("refresh_token", tokens.refreshToken)
            .put("expires_at", tokens.expiresAtMillis)
            .toString()
        saveEncrypted(TOKEN_KEY, payload)
    }

    @Synchronized
    fun loadTokens(): OAuthTokens? =
        loadEncrypted(TOKEN_KEY)?.let { payload ->
            val json = JSONObject(payload)
            OAuthTokens(
                accessToken = json.getString("access_token"),
                refreshToken = json.optString("refresh_token").takeIf(String::isNotBlank),
                expiresAtMillis = json.getLong("expires_at"),
            )
        }

    @Synchronized
    fun savePendingRequest(request: PendingOAuthRequest) {
        saveEncrypted(
            PENDING_KEY,
            JSONObject()
                .put("state", request.state)
                .put("verifier", request.verifier)
                .toString(),
        )
    }

    @Synchronized
    fun consumePendingRequest(): PendingOAuthRequest? {
        val pending = loadEncrypted(PENDING_KEY)?.let { payload ->
            val json = JSONObject(payload)
            PendingOAuthRequest(json.getString("state"), json.getString("verifier"))
        }
        preferences.edit().remove(PENDING_KEY).apply()
        return pending
    }

    @Synchronized
    fun clear() {
        preferences.edit().clear().apply()
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
    }

    private fun saveEncrypted(preferenceKey: String, plaintext: String) {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        preferences.edit()
            .putString("$preferenceKey.iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("$preferenceKey.data", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            .apply()
    }

    private fun loadEncrypted(preferenceKey: String): String? {
        val ivValue = preferences.getString("$preferenceKey.iv", null) ?: return null
        val dataValue = preferences.getString("$preferenceKey.data", null) ?: return null
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateKey(),
            GCMParameterSpec(GCM_TAG_LENGTH_BITS, Base64.decode(ivValue, Base64.NO_WRAP)),
        )
        val plaintext = cipher.doFinal(Base64.decode(dataValue, Base64.NO_WRAP))
        return plaintext.toString(Charsets.UTF_8)
    }

    private fun getOrCreateKey(): SecretKey {
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance("AES", ANDROID_KEY_STORE)
        generator.init(
            android.security.keystore.KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or
                    android.security.keystore.KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "nexify.discord.oauth.aes"
        const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_LENGTH_BITS = 128
        const val TOKEN_KEY = "discord.oauth.tokens"
        const val PENDING_KEY = "discord.oauth.pending"
    }
}
