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

android {
    namespace = "com.nexify.presence"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nexify.presence"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        manifestPlaceholders["discordOAuthScheme"] = discordOAuthScheme
    }

    buildFeatures {
        compose = true
        buildConfig = true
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

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
