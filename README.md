# Nexify Presence

Nexify Presence is a premium Android companion for composing and saving Discord-style activity configurations. It uses Kotlin, Jetpack Compose, Material 3, and an original near-black and violet visual system.

## Features

- Four persistent destinations: Home, Create, Presets, and Settings.
- Responsive profile preview and locally rendered activity preview.
- Searchable, categorized sample catalogs for PC, PlayStation 4/5, and Xbox One/Series.
- Manual game selection, custom activities, and user-added games with optional image URL metadata.
- Editable activity name, details, state, platform label, image keys/URLs and hover text, Unix timestamps, and up to two validated buttons.
- Local activity/preset create, edit, duplicate, delete, and persistence across app restarts.
- A persistent compact-layout preference.
- No extra Android permissions, Discord passwords, or user tokens.

Catalog covers are original gradient monograms, not game artwork. A custom image URL can be stored with a custom game; the app currently does not fetch remote images.

## Project structure

```text
app/src/main/java/com/nexify/presence/
  data/catalog/       # Expandable sample game and starter-preset catalog
  data/local/         # SharedPreferences persistence
  data/model/         # Activity and game models
  feature/create/     # Game selection, custom activity, editor, local preview
  feature/home/       # Profile and activity dashboard
  feature/presets/    # Starter and user-saved preset management
  feature/settings/   # Appearance, app, privacy, integration information
  ui/components/      # Shared Nexify components and navigation glyphs
  ui/theme/           # Palette, typography, spacing, Material 3 theme
  MainActivity.kt     # App shell and bottom navigation state
```

## Build

Use Android Studio with JDK 17 and Android SDK Platform 35, or run:

```bash
./gradlew assembleDebug
```

The manually triggered [Build debug APK workflow](.github/workflows/build-apk.yml) also builds and uploads `app-debug.apk` as a GitHub Actions artifact.

## Discord integration status

The app currently provides **local previews and local saved configurations only**. Selecting a PC, PlayStation, or Xbox game is manual; there is no console or PC game detection, account connection, or live publishing.

Discord's official [Social SDK mobile documentation](https://discord.com/developers/docs/discord-social-sdk/core-concepts/mobile) lists Android support through standalone C++20, Unity, or Unreal integrations, rather than a native Kotlin SDK. Discord's [Rich Presence guide](https://discord.com/developers/docs/discord-social-sdk/development-guides/setting-rich-presence) documents Android RPC support from Social SDK 1.10 when the Discord app is installed and signed in. This app does not contain that SDK or a native bridge, so it does not claim to connect or publish. No self-bots, user tokens, desktop-RPC assumptions, or undocumented APIs are used.

## Kizzy inspiration

[Kizzy](https://github.com/dead8309/Kizzy) was reviewed for its feature-oriented organization and separation of navigation, custom activity, console selection, and settings. Nexify uses its own branding, screen design, components, and placeholder artwork.
