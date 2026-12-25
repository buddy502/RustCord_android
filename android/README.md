# RustCord for Android

RustCord Android is a native Kotlin/Jetpack Compose Discord **bot client**. It uses
Discord's documented bot REST API and Gateway; it is not a personal Discord account
replacement and does not use user tokens, browser cookies, or private client APIs.

## Implemented

- Bot-token connection using the `Bot` authorization scheme.
- Discord Gateway v10 connection, identify, heartbeat, and live message events.
- Initial server discovery from Gateway `GUILD_CREATE` events.
- Server text-channel listing through the Discord REST API.
- Recent channel history (up to 50 messages).
- Sending messages in channels where the bot has permission.
- Live incoming messages in the selected channel.
- Explicit connection status and disconnect action.
- Token kept in app memory only; it is not persisted by this app.

## Setup

1. Create an application and bot in the [Discord Developer Portal](https://discord.com/developers/applications).
2. Under **Bot**, enable **Message Content Intent**. This app requests the
   `GUILD_MESSAGES` and privileged `MESSAGE_CONTENT` Gateway intents.
3. Use OAuth2 URL Generator to invite the bot to a server with at least
   **View Channels**, **Read Message History**, and **Send Messages** permissions.
4. Copy the bot token from the Developer Portal and paste it into RustCord Android.
5. Connect, select a server, select a text channel, and send a message.

If the privileged Message Content Intent is not enabled for the bot, Discord may
reject the Gateway identify request or omit message content. The bot only sees
servers and channels where it has been invited and granted access. Direct messages,
attachments, voice, push notifications, background reconnect, and offline caching
are not implemented yet.

## Security

- Enter a bot token only. A personal user-account token is unsupported.
- The token is held in process memory and cleared when Disconnect is pressed or
  the app process exits. Do not share screenshots containing credentials.
- Use a dedicated bot with the minimum permissions it needs. If a token is exposed,
  reset it immediately in the Developer Portal.
- This project is licensed under PolyForm Noncommercial; review the license before
  redistribution or commercial use.

## Build

Open this `android/` directory in Android Studio with JDK 17 and Android SDK 35,
or run the repository's Android APK GitHub Actions workflow. The debug APK artifact
is named `rustcord-android-debug`.

A successful APK build confirms Android compilation only. It does not prove that
your bot has been invited, that Gateway intents are enabled, or that Discord will
grant the bot access to a particular server or channel.
