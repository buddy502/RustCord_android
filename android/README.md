# RustCord for Android — initial scaffold

This directory is the start of the Android client. It is deliberately a separate app
module: the existing `apps/rustcord` remains the desktop application.

## Current state

- Native Android application module using Kotlin and Jetpack Compose.
- Minimal dark UI scaffold to establish the mobile layout.
- No Discord sign-in, gateway connection, message sync, voice, or Rust JNI bridge yet.
- This is a development scaffold, not a usable Discord client.

## Build

Open this `android/` directory in Android Studio with JDK 17 and Android SDK 35
installed, then run the `app` configuration on an emulator or Android device.

## Planned integration

1. Audit and isolate the portable Discord REST/gateway code in `crates/discord`.
2. Make the Rust core Android-compatible (including TLS, randomness, storage, and
   native build dependencies) and expose a small JNI interface.
3. Add secure Android credential storage and lifecycle-safe connection management.
4. Replace the preview channel list with live guilds, channels, and message history.
5. Add attachments, notifications, and voice after reliable text chat is working.

The existing desktop app depends on desktop windowing, clipboard, keyring, media,
and platform integrations. Those are not part of this Android module.
