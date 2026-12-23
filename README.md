# Addon Studio

Native Android addon studio for Minecraft Bedrock Edition 1.26+.

## Features

- Jetpack Compose Material 3 UI with a dark-green theme and light/dark/system modes.
- Full-mod AI pipeline: architect blueprint, editable plan, WorkManager batch generation, validation and `.mcaddon` packaging.
- Offline fallback engine for timeouts, network errors and HTTP failures.
- Procedural 16×16/32×32 pixel-art textures and Bedrock `.geo.json` models with UV textures and walk animation.
- OpenGL ES 2.0 voxel preview.
- Room projects/generation history and EncryptedSharedPreferences for AI credentials.
- Shizuku world discovery and direct world pack installation when permission is granted.

## Build

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## AI configuration

Open **Настройки → Подключение нейросети**. OpenAI-compatible providers and Pollinations presets are available. The API key is stored only in EncryptedSharedPreferences. If a request fails or times out, the app uses the local planner and shows a notification.

## Shizuku

Shizuku is optional. Grant permission in the app, then open **Экспорт → Выбрать мир → Обновить миры**. Direct installation targets Minecraft's `Android/data/com.mojang.minecraftpe` world directory only after Shizuku permission is granted. Without Shizuku, use the `.mcaddon` FileProvider import flow.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

## Ready APK

A debug-signed, installable APK is included at `artifacts/addon-studio-1.0-debug.apk`.
Its SHA-256 is recorded in `artifacts/SHA256SUMS.txt`.
