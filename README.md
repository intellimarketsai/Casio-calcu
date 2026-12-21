# MJ-12D Simulator

An offline-first native Android learning simulator inspired by the Casio MJ-12D mini desk calculator. Independent and unofficial.

## Current implementation
- Kotlin + Jetpack Compose; no network permission, analytics, login, backend, or ads.
- BigDecimal arithmetic engine.
- 12-digit entry guard, basic arithmetic, percentage, sign change, clear, memory, GT and 150-entry step buffer.
- Portrait-first calculator UI and About disclaimer.
- GitHub Actions builds a debug APK and uploads it as an artifact.

## Build
Requirements: Android Studio with JDK 17 and Android SDK 35, or Gradle 8.9.
```bash
gradle testDebugUnitTest
gradle assembleDebug
```
Open the repository in Android Studio and sync Gradle. APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Download APK from GitHub Actions
Open Actions, select the latest successful **Android build** run, and download the **MJ-12D-Simulator** artifact. The artifact contains `MJ-12D-Simulator.apk`.

## Release APK
Create a keystore outside version control, configure signing through local Gradle properties or CI secrets, then run `gradle assembleRelease`. Never commit keystores or passwords. The current workflow intentionally produces an unsigned debug APK.

## Research and limitations
See [RESEARCH.md](RESEARCH.md) and [TESTING.md](TESTING.md). Exact key artwork, percentage rules, GT triggers, hardware rounding, and full Check & Correct replay require comparison against a physical MJ-12D. This is a functional prototype, not certified hardware parity.

## Screenshots
Capture screenshots from an Android emulator/device after installing the generated APK. No emulator screenshot is claimed yet.

## Disclaimer
"Unofficial educational calculator simulator. Not affiliated with or endorsed by Casio." Casio and MJ-12D are trademarks of their respective owner. This project is not sponsored by Casio.
