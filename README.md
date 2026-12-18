# Nexify Presence

Nexify Presence is a Kotlin and Jetpack Compose Android companion for Discord profile viewing, local activity creation, saved presets, and optional Android media/app detection. It uses original near-black and violet branding.

## What works

- Four destinations: Home, Create, Presets, and Settings.
- Discord profile login using the official OAuth2 authorization-code flow, PKCE S256, and the `identify` scope. The app fetches profile data from `GET https://discord.com/api/v10/users/@me`; it never asks for a password or embeds a client secret.
- Tokens are encrypted with AES-GCM using an Android Keystore key. The Home profile uses real fetched data only; cached data is labelled unverified until the profile request succeeds.
- An optional local bio note. Discord's documented current-user response does not provide a bio.
- Activity editor, local preview, and persistent presets. Starting/updating uses the official Android Social SDK; Nexify marks an activity live only after Discord's SDK confirms the update.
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

## Discord Social SDK and Rich Presence

Nexify integrates the Android `discord_partner_sdk.aar` (Social SDK 1.11) using its packaged Prefab C++ API, CMake, Android NDK 27, and a JNI bridge. The Gradle task `downloadDiscordSdk` fetches the exact AAR from the repository's `discord-sdk-android` GitHub Release and verifies SHA-256 `4b9214674087efeaab5a5a87a58fc92d431a1fed1bdbc2042c5bdba33f9672b2` before Gradle can compile. The AAR is generated under `app/build/` and is not committed.

The [official Rich Presence guide](https://github.com/discord/discord-api-docs/blob/main/developers/discord-social-sdk/development-guides/setting-rich-presence.mdx) documents Android RPC without SDK OAuth authentication starting with Social SDK 1.10. Nexify uses the SDK's `Client::SetApplicationId`, `Activity`, `UpdateRichPresence`, and `ClearRichPresence` APIs. Rich Presence is separate from the profile's OAuth login and does not use OAuth tokens. Discord for Android must be installed and signed in, and the Application ID must be valid. A successful SDK update callback is required before Nexify displays **Live on Discord**. Console game choices are manual; Android cannot detect what is running on PlayStation or Xbox.

For activity art, use a Discord Developer Portal Rich Presence asset key or an HTTPS image URL. A device image selected in Nexify is available to the local preview but cannot be sent as a `content://` URI to Discord. Custom activity buttons are sent using the SDK; Discord displays them to other users, not to the account that published them.

**Stop behavior limitation:** the SDK's documented `Client::ClearRichPresence()` method returns `void` and has no completion callback. Nexify sends the official clear request and shows **Stop requested**, not a confirmed stopped state. The UI explicitly says remote removal cannot be verified; it does not fabricate a stop acknowledgement. On process restart, Nexify does not restore an old activity as live.

### Developer Portal requirements

1. Use Application ID `1583562460185759960` and enable **Public Client** for unauthenticated Social SDK Rich Presence, as required by the official guide.
2. Register the exact OAuth redirect URI shown above. Profile login uses Authorization Code + PKCE S256 and only the `identify` scope; no client secret is packaged.
3. Obtain the Android AAR through an account authorized for the official Discord Social SDK and comply with the applicable SDK terms before distributing builds. The supplied AAR contains no license file, so its checksum verifies integrity but does not prove redistribution rights or partner entitlement. Nexify does not bypass Discord's Developer Portal access or terms.

## Permissions and privacy

- Notification access reads active media-session metadata only.
- Usage Access checks selected launcher-visible Android apps only; it cannot detect what is running on PC or consoles.
- Android 13+ notification permission is requested only when the user starts background monitoring.
- Background monitoring is user-started, runs with a persistent notification and Stop action, and is unrelated to Discord publishing.
- Android's document picker is used for individual images; no broad package, storage, overlay, accessibility, microphone, contacts, SMS, or battery-exemption permission is requested.

Activity and preset data, profile cache, selected app names and media metadata are kept in app-private storage. No tokens or profile details are logged.

## Build

Use JDK 17, Android SDK Platform 35, NDK `27.0.12077973`, and CMake `3.22.1`. Gradle downloads and verifies the AAR automatically:

```bash
./gradlew downloadDiscordSdk
./gradlew testDebugUnitTest lintDebug assembleDebug
```

The manual [Build debug APK workflow](.github/workflows/build-apk.yml) installs the required Android toolchains, downloads and verifies the SDK, runs tests/lint/build, and uploads `nexify-presence-debug-apk` as an Actions artifact.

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
