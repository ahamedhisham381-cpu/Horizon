# Horizon

**A lightweight Android launcher for Forza Horizon (2012).**

Horizon aims to bring a dedicated Forza Horizon experience to Android, providing a clean interface for managing game files, configuring compatible emulators and launching the game.

> Horizon is a launcher, NOT an Xbox 360 emulator.It can only run Forza Horizon.

## Features

- [ ] Forza Horizon-inspired dashboard.
- [ ] Game file detection and management.
- [ ] Emulator detection.
- [ ] Emulator launch integration.
- [ ] Performance profiles.
- [ ] Controller support.
- [ ] RAM and storage monitoring.
- [ ] Resolution configuration where supported.
- [ ] Offline functionality.
- [ ] Dark theme.
- [ ] Tablet-friendly interface.

## Technology

| Component       | Technology           |
| --------------- | -------------------- |
| Language        | Java                 |
| Interface       | Android XML          |
| Minimum Android | Android 10 (planned) |
| RAM target      | 3GB                  |
| Architecture    | ARM compatibility    |

## Performance

Horizon is designed to be fast and efficient for all devices.
**We cannot guarantee low storage usage (Launcher+Game files)**

## Requirements

1. Android device.
2. Horizon APK.
3. Legally obtained Forza Horizon game files.

Horizon does not distribute games, firmware or emulator binaries.

## Roadmap

**Phase 1 — Launcher**

- Main dashboard.
- Game library.
- Settings.
- Game detection.

**Phase 2 — Integration**

- Emulator detection.
- Launch integration.
- Controller support.

**Phase 3 — Optimization**

- Low-memory interface.
- Performance profiles.
- Device compatibility testing.

**Phase 4 — Polish**

- Animations.
- Improved dashboard.
- Additional customization.

## Disclaimer

Horizon is an independent, unofficial project. It is not affiliated with Microsoft, Xbox, Playground Games or Turn 10 Studios.

Forza Horizon is the property of its respective rights holders.

All game files must be obtained legally.

## Project Status

Early development.

## Android launcher

The native Android project is in `android/`. It includes:

- A Material dashboard for the original 2012 `Forza Horizon`
- Android Storage Access Framework game-file selection
- Emulator-app discovery and selection
- Persisted selections and launch controls
- Original 2012 artwork bundled as app resources

Build from the repository:

```sh
cd android
./gradlew assembleDebug
```

The debug APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.
Set `ANDROID_HOME` or `android/local.properties` to an installed Android SDK.

Horizon is a launcher and does not include, download, or distribute game files or emulator binaries.

## Tablet compatibility

The native interface is designed for landscape and portrait tablets, including the Huawei MatePad T8
(Android 10, 3 GB RAM). It uses hardware acceleration, compact resources, and a low-memory-first layout.
Actual emulator compatibility depends on the emulator app installed on the device.

**Saturn Vibecoding®,All rights reserved to their respectful owners**

*Forza Horizon is the property of Playground studios.*

*The Xbox 360 is a product developed by Microsoft® Corporation.*
