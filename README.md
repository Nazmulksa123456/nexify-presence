# Nexify Presence

Nexify Presence is a Kotlin and Jetpack Compose Android companion for Discord profile viewing, local activity creation, saved presets, and optional Android media/app detection. It uses original near-black and violet branding.

## What works

- Four destinations: Home, Create, Presets, and Settings.
- Discord profile login using the official OAuth2 authorization-code flow, PKCE S256, and the `identify` scope. The app fetches profile data from `GET https://discord.com/api/v10/users/@me`; it never asks for a password or embeds a client secret.
- Tokens are encrypted with AES-GCM using an Android Keystore key. The Home profile uses real fetched data only; cached data is labelled unverified until the profile request succeeds.
- An optional local bio note. Discord's documented current-user response does not provide a bio.
- Local activity editor/preview and persistent presets; editing and catalog selection do not publish activities.
- Searchable manual PC, PlayStation, Xbox and custom game catalogs. Console titles are never auto-detected.
- Optional media notification access, selected Android app detection through Usage Access, and user-started background monitoring with a visible Stop notification.
- Compact, skippable onboarding; optional permissions are never silently enabled.

## Discord Application setup

The public Application ID supplied for this project is `1583562460185759960`. It is configured as the default `DISCORD_CLIENT_ID` for debug and Actions builds; you may override it with a Gradle property. The ID is not a secret.

Register the following exact URI in the Discord Developer Portal OAuth2 redirect list:

```text
discord-1583562460185759960:/authorize/callback
```

Nexify requests only `identify` and uses PKCE. The OAuth flow opens Discord's official authorization page, validates its redirect and state, and retrieves the profile through the documented API. Disconnect clears local tokens, the Keystore key, cached profile and local bio; any remaining authorization can be revoked in Discord's Authorized Apps settings. OAuth profile login is independent of Rich Presence.

## Rich Presence: not yet publishable

Discord's official [mobile SDK guide](https://discord.com/developers/docs/discord-social-sdk/core-concepts/mobile) supports Android. Its [Rich Presence guide](https://github.com/discord/discord-api-docs/blob/main/developers/discord-social-sdk/development-guides/setting-rich-presence.mdx) documents unauthenticated Android RPC from Social SDK 1.10+, requiring the Discord Android app to be installed and signed in and a valid Application ID.

The documented standalone Android integration requires the official `discord_partner_sdk.aar`, Prefab, CMake/Android NDK, and C++20/JNI integration. Discord distributes that AAR from the authenticated Social SDK Downloads section of the Developer Portal; the package and its applicable distribution terms were not present in this repository or supplied for this change. Therefore Nexify does **not** call `UpdateRichPresence`, show a live state, or offer non-working Start/Stop buttons. The Home screen explicitly reports that nothing is running. To complete publishing, the project owner must provide the official Android AAR and confirm its applicable SDK terms; then the native bridge and callback-confirmed start/update/stop flow can be implemented and tested against Discord for Android. Never substitute desktop RPC, private APIs, or self-bots.

## Permissions and privacy

- Notification access reads active media-session metadata only.
- Usage Access checks selected launcher-visible Android apps only; it cannot detect what is running on PC or consoles.
- Android 13+ notification permission is requested only when the user starts background monitoring.
- Background monitoring is user-started, runs with a persistent notification and Stop action, and is unrelated to Discord publishing.
- Android's document picker is used for individual images; no broad package, storage, overlay, accessibility, microphone, contacts, SMS, or battery-exemption permission is requested.

Activity and preset data, profile cache, selected app names and media metadata are kept in app-private storage. No tokens or profile details are logged.

## Build

Use JDK 17 and Android SDK Platform 35:

```bash
./gradlew assembleDebug
```

The manual [Build debug APK workflow](.github/workflows/build-apk.yml) uploads the debug APK as an Actions artifact.

## Project layout

```text
app/src/main/java/com/nexify/presence/
  data/catalog/       # Expandable game and preset catalogs
  data/discord/       # OAuth and profile API
  data/local/         # Encrypted credentials and local persistence
  data/model/         # Activity, profile, and game models
  data/permission/    # Android permission checks and detection services
  feature/create/     # Catalog, editor, and local preview
  feature/home/       # Discord profile and activity status
  feature/onboarding/ # Optional first-run setup
  feature/permissions/# Permission center
  feature/presets/    # Persistent local presets
  feature/settings/   # Account, privacy, and app settings
  ui/components/      # Shared UI components
  ui/theme/           # Palette, typography, spacing, Material 3
```

[Kizzy](https://github.com/dead8309/Kizzy) was consulted for feature organization only; Nexify's design and branding are original.
