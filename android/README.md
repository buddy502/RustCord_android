# RustCord for Android

This is the native Android application module for the RustCord project. The desktop
application remains in `apps/rustcord`; Android uses Kotlin and Jetpack Compose.

## Current implementation status

- Native Android launcher and Compose application shell.
- Dark RustCord visual theme and explicit disconnected state.
- No fabricated guilds, channels, messages, or connected indicator.
- No Discord authentication, REST/gateway session, persistence, JNI bridge, push
  notifications, or voice support yet.

The current APK is **not a working Discord client**. The UI intentionally says so.

## Why the Discord core is not wired in yet

`crates/discord` is RustCord's existing REST and gateway implementation, but it is
not currently an Android library. Its HTTP stack, TLS/browser emulation, runtime,
randomness, and native build dependencies need a target-specific compatibility
audit before it can be linked into an APK. The desktop app also depends on native
windowing, clipboard, keyring, media, and other desktop integrations that must
not be pulled into the Android process.

The existing protocol implementation expects a login token. Do not add token
scraping, credential extraction, or a fake sign-in form. Before implementing
account sign-in, the project needs a documented, permitted authentication model.
Discord OAuth scopes for ordinary integrations do not automatically grant access
to a user's full client session or arbitrary user message history. A bot account
integration is a different product and has different permissions and capabilities.

## Android architecture plan

1. Confirm the permitted authentication and API access model, and review the
   repository's PolyForm Noncommercial license before distributing builds.
2. Isolate a portable Rust core from desktop-only crates and dependencies.
3. Cross-compile that core for Android ABIs and expose a narrow, lifecycle-safe
   Kotlin/JNI interface.
4. Add Android-native secure credential storage and connection lifecycle handling.
5. Load real server, channel, and message data only after a supported connection
   path is implemented and tested.
6. Add local caching, attachments, notifications, and finally voice.

## Build

Open this `android/` directory in Android Studio with JDK 17 and Android SDK 35
installed, then run the `app` configuration on an emulator or Android device.

The GitHub Actions workflow in `.github/workflows/android-apk.yml` builds a debug
APK artifact. A successful APK build verifies Android compilation only; it does
not imply Discord connectivity.
