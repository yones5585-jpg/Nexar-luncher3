# NEXAR Launcher 2.0 — Feature Foundation

Native Android/Kotlin launcher foundation based on the supplied NEXAR-Core-2.0 starter.

## Included in this delivery
- NEXAR cinematic-style home screen and navigation
- Installed app discovery, category grouping, live search and launch
- Quick panel shortcuts to Android Wi-Fi, Bluetooth, display, sound and network settings
- Wallpaper themes with persistent selection
- Local profile name and persistent preferences
- Recent apps launched from NEXAR (Android does not expose the full system recents list to ordinary apps)
- Hardware/device information and basic memory status
- NEXAR Connect pairing-screen foundation (real phone pairing service is not implemented)
- Persian/English UI direction and language selection
- Android TV launcher intent, remote Back/Home/Menu/Settings key handling
- Picture-in-picture request when the device advertises support

## Build
GitHub Actions workflow builds a debug APK on pushes to `main` or via manual workflow dispatch.
Artifact: `NEXAR-Core-2.0-debug`.

## Requirements
- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Compile SDK 35

## Known platform limitations
- Picture-in-picture is not a TV channel player. It only requests Android PiP mode and depends on device/firmware support.
- Android restricts full system recent-task visibility for normal third-party apps.
- Connect currently provides the UI foundation only; a companion phone app and authenticated local-network service are required for real pairing/control.
- Android system settings shortcuts may vary by manufacturer.
- QUERY_ALL_PACKAGES is used for launcher app discovery. Distribution through Google Play may require policy justification.
- This is a debug-ready development baseline; validate on the target TV/box before selecting it as the default HOME app.
