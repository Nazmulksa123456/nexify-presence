package com.nexify.presence.data.discord

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.discord.socialsdk.DiscordSocialSdkInit
import com.nexify.presence.BuildConfig
import com.nexify.presence.data.model.ActivityConfiguration
import java.util.concurrent.atomic.AtomicLong

object DiscordSocialSdkBridge {
    enum class ConnectionState {
        NOT_INITIALIZED,
        INITIALIZED,
        PUBLISHING,
        LIVE,
        CLEAR_REQUESTED,
        ERROR,
    }

    private const val TAG = "NexifyDiscordSdk"
    private const val RPC_SERVICE_ACTION = "com.discord.socialsdk.rpc.IDiscordRpcService"
    private const val RPC_TIMEOUT_MILLIS = 20_000L
    private val mainHandler = Handler(Looper.getMainLooper())
    private val nextOperationId = AtomicLong(1)
    private val pendingCallbacks = mutableMapOf<Long, (Result<Unit>) -> Unit>()
    private val pendingTimeouts = mutableMapOf<Long, Runnable>()
    private var initialized = false
    private var nativeClientCreated = false
    @Volatile
    private var connectionState = ConnectionState.NOT_INITIALIZED

    fun getConnectionState(): ConnectionState = connectionState

    private val callbackPump = object : Runnable {
        override fun run() {
            if (!initialized) return
            try {
                nativeRunCallbacks()
                mainHandler.postDelayed(this, 16L)
            } catch (failure: LinkageError) {
                Log.e(TAG, "Discord SDK callback pump is unavailable.", failure)
                failPending("Discord Rich Presence stopped responding.")
                initialized = false
                connectionState = ConnectionState.ERROR
            } catch (failure: RuntimeException) {
                Log.e(TAG, "Discord SDK callback pump failed.", failure)
                failPending("Discord Rich Presence stopped responding.")
                initialized = false
                connectionState = ConnectionState.ERROR
            }
        }
    }

    fun publish(
        activity: Activity,
        configuration: ActivityConfiguration,
        callback: (Result<Unit>) -> Unit,
    ) {
        val validationError = validate(configuration)
        if (validationError != null) {
            callback(Result.failure(IllegalArgumentException(validationError)))
            return
        }
        if (!isDiscordRpcServiceAvailable(activity)) {
            connectionState = ConnectionState.ERROR
            callback(
                Result.failure(
                    IllegalStateException("Install or update Discord for Android, then try again."),
                ),
            )
            return
        }

        val initializationError = initialize(activity)
        if (initializationError != null) {
            connectionState = ConnectionState.ERROR
            callback(Result.failure(IllegalStateException(initializationError)))
            return
        }

        connectionState = ConnectionState.PUBLISHING
        val operationId = nextOperationId.getAndIncrement()
        pendingCallbacks[operationId] = callback
        val timeout = Runnable {
            connectionState = ConnectionState.ERROR
            pendingCallbacks.remove(operationId)?.invoke(
                Result.failure(
                    IllegalStateException(
                        "Discord did not confirm this activity. Make sure you are signed in to Discord and try again.",
                    ),
                ),
            )
            pendingTimeouts.remove(operationId)
        }
        pendingTimeouts[operationId] = timeout
        mainHandler.postDelayed(timeout, RPC_TIMEOUT_MILLIS)

        try {
            val buttons = configuration.buttons.take(2)
            nativePublishActivity(
                operationId,
                configuration.activityName.trim(),
                configuration.details.trim(),
                configuration.state.trim(),
                configuration.largeImage.trim(),
                configuration.smallImage.trim(),
                configuration.imageText.trim(),
                configuration.startTimestamp.toLongOrNull() ?: 0L,
                configuration.endTimestamp.toLongOrNull() ?: 0L,
                Array(2) { index -> buttons.getOrNull(index)?.label.orEmpty().trim() },
                Array(2) { index -> buttons.getOrNull(index)?.url.orEmpty().trim() },
            )
        } catch (failure: LinkageError) {
            connectionState = ConnectionState.ERROR
            finishOperation(operationId, Result.failure(failure.toUserFailure()))
        } catch (failure: RuntimeException) {
            connectionState = ConnectionState.ERROR
            finishOperation(operationId, Result.failure(failure.toUserFailure()))
        }
    }

    fun clearActivity(activity: Activity): Result<Unit> {
        if (!initialized) {
            return Result.failure(IllegalStateException("No Discord activity is active in this app."))
        }
        return try {
            DiscordSocialSdkInit.setEngineActivity(activity)
            nativeClearActivity()?.let { error ->
                Result.failure(IllegalStateException(error))
            } ?: run {
                connectionState = ConnectionState.CLEAR_REQUESTED
                Result.success(Unit)
            }
        } catch (failure: LinkageError) {
            Result.failure(failure.toUserFailure())
        } catch (failure: RuntimeException) {
            Result.failure(failure.toUserFailure())
        }
    }

    fun shutdown() {
        mainHandler.removeCallbacks(callbackPump)
        if (nativeClientCreated) {
            try {
                nativeShutdown()
            } catch (failure: LinkageError) {
                Log.e(TAG, "Discord SDK shutdown could not complete.", failure)
            } catch (failure: RuntimeException) {
                Log.e(TAG, "Discord SDK shutdown failed.", failure)
            }
        }
        initialized = false
        nativeClientCreated = false
        failPending("Nexify closed before Discord confirmed the activity.")
        connectionState = ConnectionState.NOT_INITIALIZED
    }

    fun onNativeOperationResult(operationId: Long, successful: Boolean, message: String) {
        if (operationId !in pendingCallbacks) return
        val result = if (successful) {
            connectionState = ConnectionState.LIVE
            Log.i(TAG, "Discord confirmed an activity update.")
            Result.success(Unit)
        } else {
            connectionState = ConnectionState.ERROR
            val safeMessage = message.take(240).ifBlank {
                "Discord could not publish this activity. Check that Discord is signed in and try again."
            }
            Log.w(TAG, "Discord activity update failed: $safeMessage")
            Result.failure(IllegalStateException(safeMessage))
        }
        finishOperation(operationId, result)
    }

    
private fun initialize(activity: Activity): String? {
    return try {
        DiscordSocialSdkInit.setEngineActivity(activity)
        System.loadLibrary("nexify_presence")
        if (!nativeClientCreated) {
            val error = nativeInitialize(BuildConfig.DISCORD_CLIENT_ID)
            if (error != null) return error
            nativeClientCreated = true
        }
        if (!initialized) {
            initialized = true
            connectionState = ConnectionState.INITIALIZED
            mainHandler.removeCallbacks(callbackPump)
            mainHandler.post(callbackPump)
        }
        null
    } catch (failure: LinkageError) {
        Log.e(TAG, "Discord Social SDK native initialization failed.", failure)
        failure.message?.take(240)?.takeIf(String::isNotBlank)
            ?: "Discord Social SDK native initialization failed."
    } catch (failure: RuntimeException) {
        Log.e(TAG, "Discord Social SDK initialization failed.", failure)
        failure.message?.take(240)?.takeIf(String::isNotBlank)
            ?: "Discord Social SDK initialization failed."
    }
}

            if (!initialized) {
                initialized = true
                connectionState = ConnectionState.INITIALIZED
                mainHandler.removeCallbacks(callbackPump)
                mainHandler.post(callbackPump)
            }
            null
        } catch (failure: LinkageError) {
            Log.e(TAG, "Discord Social SDK native initialization failed.", failure)
            failure.toUserFailure()
        } catch (failure: RuntimeException) {
            Log.e(TAG, "Discord Social SDK initialization failed.", failure)
            failure.toUserFailure()
        }
    }

    private fun isDiscordRpcServiceAvailable(activity: Activity): Boolean {
        val intent = Intent(RPC_SERVICE_ACTION).setPackage("com.discord")
        return try {
            activity.packageManager.resolveService(intent, 0) != null
        } catch (failure: RuntimeException) {
            Log.w(TAG, "Could not check Discord RPC service availability.", failure)
            false
        }
    }

    private fun validate(configuration: ActivityConfiguration): String? {
        if (configuration.activityName.isBlank()) return "Activity name is required."
        if (configuration.activityName.length > 128) return "Activity name must be 128 characters or fewer."
        if (configuration.details.length > 128 || configuration.state.length > 128) {
            return "Details and state must be 128 characters or fewer."
        }
        if (configuration.imageText.length > 128) return "Artwork text must be 128 characters or fewer."
        if (listOf(configuration.largeImage, configuration.smallImage).any {
                it.length > 300 || it.startsWith("content://", ignoreCase = true)
            }
        ) {
            return "Use a Discord asset key or image URL; local device images cannot be published."
        }
        val start = configuration.startTimestamp.toLongOrNull()
        val end = configuration.endTimestamp.toLongOrNull()
        if (configuration.startTimestamp.isNotBlank() && (start == null || start < 0)) {
            return "Start time must be a non-negative Unix timestamp in seconds."
        }
        if (configuration.endTimestamp.isNotBlank() && (end == null || end < 0)) {
            return "End time must be a non-negative Unix timestamp in seconds."
        }
        if (start != null && end != null && end < start) {
            return "End time must be after the start time."
        }
        configuration.buttons.take(2).forEach { button ->
            if (button.label.isBlank() && button.url.isBlank()) return@forEach
            if (button.label.isBlank() || button.url.isBlank()) {
                return "Each activity button needs both a label and a URL."
            }
            if (button.label.length > 32 || button.url.length > 256) {
                return "Activity button labels must be at most 32 characters and URLs at most 256."
            }
            if (!button.url.startsWith("https://", true) && !button.url.startsWith("http://", true)) {
                return "Activity button URLs must start with https:// or http://."
            }
        }
        return null
    }

    private fun finishOperation(operationId: Long, result: Result<Unit>) {
        pendingTimeouts.remove(operationId)?.let(mainHandler::removeCallbacks)
        pendingCallbacks.remove(operationId)?.invoke(result)
    }

    private fun failPending(message: String) {
        pendingTimeouts.values.forEach(mainHandler::removeCallbacks)
        pendingTimeouts.clear()
        val callbacks = pendingCallbacks.values.toList()
        pendingCallbacks.clear()
        callbacks.forEach { it(Result.failure(IllegalStateException(message))) }
    }

    private fun Throwable.toUserFailure(): IllegalStateException =
        IllegalStateException(
            message?.take(240)?.takeIf(String::isNotBlank)
                ?: "Discord Rich Presence could not be initialized.",
            this,
        )

    private external fun nativeInitialize(applicationId: String): String?
    private external fun nativeRunCallbacks()
    private external fun nativePublishActivity(
        operationId: Long,
        name: String,
        details: String,
        state: String,
        largeImage: String,
        smallImage: String,
        imageText: String,
        startTimestamp: Long,
        endTimestamp: Long,
        buttonLabels: Array<String>,
        buttonUrls: Array<String>,
    )
    private external fun nativeClearActivity(): String?
    private external fun nativeShutdown()
}
