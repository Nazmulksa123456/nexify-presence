# Nexify Presence

Nexify Presence is an Android companion for composing local Discord-style activity configurations, viewing an authorized Discord profile, and optionally detecting media or selected Android apps. It uses Kotlin, Jetpack Compose, Material 3, and original near-black and violet branding.

## Features

- Home, Create, Presets, and Settings destinations.
- Optional Discord OAuth2 sign-in using the official browser authorization flow, `identify` scope, state validation, and PKCE S256.
- Real profile fields from the official `GET /api/v10/users/@me` endpoint: username, display name, user ID, avatar, banner, and accent color when available.
- An optional local bio note, kept separate from Discord profile data because the documented current-user object does not expose a bio.
- Notification access for active media-session title, artist, and playback state.
- Optional Usage Access monitoring for only the Android apps selected by the user. Background monitoring is user-started, uses an ongoing notification with a Stop action, and stops if required access is revoked.
- Searchable manual catalogs for PC, PlayStation 4/5, and Xbox One/Series games. Console detection is not possible through this Android app.
- Local activities and presets with edit, duplicate, delete, and restart-safe persistence.
- Custom game images selected with Android's document picker; Nexify stores access only to the chosen image.
- No Discord password collection, self-bots, Discord user tokens, broad installed-app permission, or undocumented endpoints.

Catalog covers use original gradient monograms rather than game artwork. Rich Presence previews and configurations are local; this app does not publish an activity to Discord.

## Discord OAuth setup

OAuth is disabled until a project owner supplies the Discord application's **Client ID**. The ID is a public identifier, not a client secret; do not add a client secret to the APK or repository.

1. Create/configure an application in the [Discord Developer Portal](https://discord.com/developers/applications).
2. Register this redirect URI in its OAuth2 redirect list, replacing the placeholder with the exact Client ID:

   ```text
   discord-<YOUR_CLIENT_ID>:/authorize/callback
   ```

3. Build with the same ID:

   ```bash
   ./gradlew assembleDebug -PDISCORD_CLIENT_ID=<YOUR_CLIENT_ID>
   ```

   Alternatively, add `DISCORD_CLIENT_ID=<YOUR_CLIENT_ID>` to your local Gradle user properties. Do not commit credentials or secrets.

Nexify requests only the `identify` scope. It opens Discord in the system browser, uses an authorization code with PKCE S256, validates the OAuth state and issuer, and requests the profile from the documented API. Access and refresh tokens are encrypted with an AES-GCM key held by Android Keystore. Disconnect removes the local tokens, key, cached profile, and local bio; revoke the separate authorization in Discord's **Authorized Apps** page if desired. OAuth/profile access is not Rich Presence publishing.

## Permission center and privacy

Onboarding is optional and can be skipped. Permissions are granted only after the user chooses the related feature:

- **Notification access:** reads active media-session metadata; Nexify does not read arbitrary notification contents.
- **Usage Access:** checks which selected, launcher-visible Android app is active. It cannot detect PC, PlayStation, or Xbox games.
- **Notifications:** requested on Android 13+ only when starting the visible background monitor.
- **Background operation:** explicitly started by the user, accompanied by a persistent notification and Stop action. No battery-optimization exemption, overlay, or wake lock is requested.
- **Images:** Android's document picker grants access to the individual selected image; no broad storage permission is requested.

Profile and activity data, selected app names, and media metadata are kept in app-private local storage. Discord profile fields are fetched only after OAuth. The local bio is not sent to Discord.

## Architecture

```text
app/src/main/java/com/nexify/presence/
  data/catalog/       # Expandable game and starter-preset catalogs
  data/discord/       # Official OAuth2, token refresh, and profile retrieval
  data/local/         # Encrypted OAuth credentials and local persistence
  data/model/         # Activity, profile, and game models
  data/permission/    # Permission checks, media listener, app monitor
  feature/create/     # Game selection, activity editor, local preview
  feature/home/       # Profile and activity dashboard
  feature/onboarding/ # Optional first-run setup
  feature/permissions/# Permission center
  feature/presets/    # Starter and user-saved preset management
  feature/settings/   # Account, privacy, permissions, and app information
  ui/components/      # Shared Nexify components
  ui/theme/           # Palette, typography, spacing, Material 3 theme
```

## Build

Use JDK 17 and Android SDK Platform 35, then run:

```bash
./gradlew assembleDebug
```

The manually triggered [Build debug APK workflow](.github/workflows/build-apk.yml) builds and uploads `app-debug.apk` as a GitHub Actions artifact. To enable OAuth in an Actions build, add the public `DISCORD_CLIENT_ID` as a repository Actions variable and register its matching redirect URI in the Developer Portal. Never use a client secret.

## Rich Presence limitation

Discord's official [Social SDK mobile documentation](https://discord.com/developers/docs/discord-social-sdk/core-concepts/mobile) describes Android support through C++20, Unity, or Unreal integrations, rather than a native Kotlin SDK. Its [Rich Presence guide](https://discord.com/developers/docs/discord-social-sdk/development-guides/setting-rich-presence) documents Android support from Social SDK 1.10 under its stated requirements. This project does not include that SDK or a native bridge, so it makes no claim to publish Rich Presence. No self-bots, user tokens, desktop-RPC assumptions, or undocumented APIs are used.

## Design reference

[Kizzy](https://github.com/dead8309/Kizzy) was reviewed for feature organization and permission onboarding. Nexify uses its own branding, screen design, components, and artwork.
