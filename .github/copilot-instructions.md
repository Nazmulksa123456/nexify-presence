# Nexify Presence — Copilot Instructions

## Communication

- Communicate with the project owner in Bengali. Keep explanations beginner-friendly and straightforward.
- Keep source code, filenames, identifiers, comments, and technical documentation in English.

## Product and design

- This is Nexify Presence, a premium Android Discord Rich Presence companion app with original branding.
- Use Kotlin and Jetpack Compose. Follow the existing feature-oriented package structure and reuse `ui/components` and `ui/theme`.
- Keep the visual language polished and mobile-first: near-black surfaces, deep-purple accents, restrained gradients, generous spacing, rounded cards, and accessible contrast.
- Do not copy another app's branding or visual assets.

## Discord integration and privacy

- Use only official, documented Discord APIs and SDKs. Verify current official Android support and capabilities before proposing or implementing an integration.
- Do not assume desktop RPC works on Android. Do not use self-bots, user tokens, undocumented private APIs, or scrape Discord.
- Never ask for, log, or commit Discord passwords, self-bot/user tokens, or client secrets. Official OAuth access/refresh tokens may only be stored with Android Keystore-backed encryption and must never be logged.
- Clearly label sample content as demo data. Never present mock connection states or previews as live functionality.
- Surface unavailable or failed functionality honestly; do not silently substitute fake success.

## Engineering

- Keep changes focused, type-safe, and consistent with existing patterns.
- Add tests for meaningful new behavior and run the narrowest relevant build or checks.
- Update the README when project setup, architecture, integration status, or user-facing behavior changes.
