# Nexify Presence

Nexify Presence is a premium Android companion app concept for preparing and managing Discord Rich Presence. It is built with Kotlin and Jetpack Compose, with an original dark-purple visual identity.

> **Project status:** Phase 1 — Android foundation and demo dashboard. The profile and activity shown in the app are sample data only. Discord connection and publishing are not implemented.

## What is here

- A native Android app using Kotlin, Jetpack Compose, and Material 3.
- A feature-oriented structure with shared design-system components.
- A responsive, dark home dashboard with a demo profile and activity preview.
- An explicit disconnected state; the app does not collect Discord credentials or tokens.

## Project structure

```text
app/
  src/main/
    java/com/nexify/presence/
      data/demo/          # Clearly identified sample content
      feature/home/       # Home dashboard
      ui/components/      # Reusable Nexify UI building blocks
      ui/theme/           # Palette, typography, spacing, and theme
      MainActivity.kt
    res/                  # Android app resources
.github/
  copilot-instructions.md # Project conventions for Copilot
```

## Build

Open the repository in Android Studio and allow Gradle sync to finish. Use JDK 17 or newer and Android SDK Platform 35.

```bash
./gradlew assembleDebug
```

## Discord integration research

Discord's official [Social SDK mobile guide](https://discord.com/developers/docs/discord-social-sdk/core-concepts/mobile) documents Android 7.0+ support. Its [platform compatibility](https://discord.com/developers/docs/discord-social-sdk/core-concepts/platform-compatibility) and [getting-started guides](https://discord.com/developers/docs/discord-social-sdk/getting-started) list standalone C++20, Unity, and Unreal integrations—not a native Kotlin SDK.

The official [Rich Presence guide](https://discord.com/developers/docs/discord-social-sdk/development-guides/setting-rich-presence) says Android Rich Presence without authentication is supported from Social SDK 1.10 when the Discord app is installed and signed in. The legacy [Game SDK](https://discord.com/developers/docs/developer-tools/game-sdk) is archived. This project will not use desktop RPC assumptions, self-bots, user tokens, or undocumented APIs. Selecting a supported SDK integration for a standalone Android companion app remains a separate engineering decision before implementing a connection.

## Current limitations

- Demo data is local, static, and visibly labeled as demo content.
- There is no Discord connection, account profile lookup, activity publishing, or persistence yet.
- No Discord credentials or tokens are requested or stored.

## Next phase

Evaluate the official Android Social SDK distribution and its supported app-to-client integration model, then choose a viable connection design before adding any live Discord functionality.
