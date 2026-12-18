import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val discordClientId = providers.gradleProperty("DISCORD_CLIENT_ID")
    .orElse("1583562460185759960")
    .get()
require(discordClientId.isBlank() || discordClientId.all(Char::isDigit)) {
    "DISCORD_CLIENT_ID must be the numeric client ID from the Discord Developer Portal."
}
val discordOAuthScheme = if (discordClientId.isBlank()) "discord-unconfigured" else "discord-$discordClientId"
val discordSdkUrl =
    "https://github.com/Nazmulksa123456/nexify-presence/releases/download/discord-sdk-android/discord_partner_sdk.aar"
val discordSdkSha256 = "4b9214674087efeaab5a5a87a58fc92d431a1fed1bdbc2042c5bdba33f9672b2"
val discordSdkAar = layout.buildDirectory.file("generated/discord-sdk/discord_partner_sdk.aar").get().asFile

val downloadDiscordSdk = tasks.register("downloadDiscordSdk") {
    outputs.file(discordSdkAar)
    outputs.upToDateWhen { false }

    doLast {
        fun sha256(file: File): String =
            MessageDigest.getInstance("SHA-256").let { digest ->
                file.inputStream().use { input ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                    }
                }
                digest.digest().joinToString("") { "%02x".format(it) }
            }

        if (!discordSdkAar.exists()) {
            discordSdkAar.parentFile.mkdirs()
            val temporaryFile = File(discordSdkAar.parentFile, "${discordSdkAar.name}.download")
            try {
                val connection = URL(discordSdkUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 30_000
                connection.readTimeout = 60_000
                connection.instanceFollowRedirects = true
                try {
                    check(connection.responseCode in 200..299) {
                        "Discord Social SDK download failed with HTTP ${connection.responseCode}."
                    }
                    connection.inputStream.use { input ->
                        temporaryFile.outputStream().use { output -> input.copyTo(output) }
                    }
                } finally {
                    connection.disconnect()
                }
                check(sha256(temporaryFile) == discordSdkSha256) {
                    "Discord Social SDK SHA-256 mismatch; refusing to use the downloaded AAR."
                }
                check(temporaryFile.renameTo(discordSdkAar)) {
                    "Could not move the verified Discord Social SDK AAR into the build directory."
                }
            } finally {
                temporaryFile.delete()
            }
        }

        check(sha256(discordSdkAar) == discordSdkSha256) {
            "Discord Social SDK SHA-256 mismatch; refusing to use app/build/generated/discord-sdk/discord_partner_sdk.aar."
        }
    }
}

android {
    namespace = "com.nexify.presence"
    compileSdk = 35
    ndkVersion = "27.0.12077973"

    defaultConfig {
        applicationId = "com.nexify.presence"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        manifestPlaceholders["discordOAuthScheme"] = discordOAuthScheme
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        }
        externalNativeBuild {
            cmake {
                cppFlags += listOf("-std=c++20")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
        prefab = true
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "DISCORD_CLIENT_ID", "\"$discordClientId\"")
        }
        release {
            buildConfigField("String", "DISCORD_CLIENT_ID", "\"$discordClientId\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

tasks.named("preBuild").configure {
    dependsOn(downloadDiscordSdk)
}

dependencies {
    implementation(files(discordSdkAar))
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
