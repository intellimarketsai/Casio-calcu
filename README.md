# MJ-12D Simulator

An offline-first native Android simulator for learning the layout and operation of the Casio MJ-12D. It is an independent educational project and is not made by Casio.

## Implemented features
- Native Kotlin and Jetpack Compose interface, arranged around the MJ-12D front-panel key layout.
- 12-significant-digit display output, right alignment, Indian/Western grouping toggle, negative values and overflow error state.
- Basic arithmetic, sequential operations, operator replacement and repeated-equals operation.
- Regular percentage behaviour for addition, subtraction, multiplication and division, based on the MJ-12D guide examples.
- Square root and mark-up (MU) workflow.
- C and AC handling, sign change, double-zero and shift/backspace key.
- Independent memory keys MRC, M− and M+. M+ / M− add or subtract the displayed operand without evaluating or clearing the pending arithmetic expression. AC preserves independent memory. MRC recall and the common second-press clear gesture are implemented; the accessible MJ-12D guide documents the rear Memory Clear reset but does not explicitly describe the front-key double-press sequence.
- GT accumulation and the documented consecutive-equals GT reset.
- Up to 150 stored calculation steps, review navigation, timed Auto Review and numeric/operator correction with dependent result recalculation.
- Local offline persistence of memory, GT, step history and in-progress arithmetic state.
- No network permission, account, login, backend, ads, analytics or tracking.

## Technology
- Kotlin
- Jetpack Compose / Material 3
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- JDK 17 / Gradle 8.9
- BigDecimal arithmetic; 24-digit working context and 12-significant-digit display rounding

## Testing status
The independent-memory fix adds five net regression cases (50 engine test methods total). The updated suite has not yet been confirmed by a successful Gradle/JUnit run; check the pull request's Actions checks before treating this change as validated.

## Research and accuracy
See [RESEARCH.md](RESEARCH.md) for model-specific sources, the physical key inventory and unresolved assumptions. The implementation is based on the MJ-12D guide and product references; it has not yet been compared key-for-key against a physical unit. In particular, LCD rounding modes, every DISP format, MRC toggling, and exact Check & Correct flashing behaviour remain candidates for hardware validation.

## Build locally
Requirements: Android Studio with JDK 17 and Android SDK 35. The standard Gradle Wrapper is included in the repository (`gradlew`, `gradlew.bat`, and `gradle/wrapper/`). Run:
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
Open the project root in Android Studio and sync Gradle.

## Download the APK
1. Open [GitHub Actions](https://github.com/intellimarketsai/Casio-calcu/actions).
2. Open the latest successful **Android build** run.
3. Download the **MJ-12D-Simulator** artifact.
4. Install the APK on Android. You may need to allow installation from the browser or file manager used to open it.

The artifact is named `MJ-12D-Simulator.apk`. The APK is a debug-signed build intended for testing, not Play Store distribution.

## Release build
For a locally signed release, create a private keystore and configure signing credentials in untracked local Gradle properties or GitHub Actions secrets. Add a release signing configuration to `app/build.gradle.kts`, then run:
```bash
./gradlew assembleRelease
```
Never commit keystores, passwords or signing credentials. Tagged GitHub releases currently attach the tested debug APK; a signed production release requires private signing configuration.

## Screenshots
No emulator screenshots are claimed yet. Capture the running application from an Android emulator/device after installing the APK.

## Known limitations
- Exact display rounding and precision rules have not been measured against physical MJ-12D hardware.
- DISP currently switches Indian and Western grouping; it does not implement all four documented regional display formats or alternate decimal separators.
- The MRC double-press clear behaviour is provisional; the MJ-12D product photograph confirms the MRC key, but its exact double-press sequence needs physical confirmation.
- Auto Review is a timed visual approximation and does not reproduce any sound-assist behaviour.
- Check & Correct supports one selected step and recalculates the associated calculation; the LCD's flashing-field presentation and all edge cases are not yet hardware-verified.
- No hardware-level comparison or successful CI APK build is claimed until a workflow run completes successfully.

## Trademark disclaimer
"Unofficial educational calculator simulator. Not affiliated with or endorsed by Casio." Casio and MJ-12D are trademarks of their respective owner. This project is not sponsored by Casio.
