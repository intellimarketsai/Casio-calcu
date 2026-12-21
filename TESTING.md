# Testing

## Automated unit coverage
The calculation-engine test suite includes:
- Basic addition, subtraction, multiplication and division.
- Decimal addition and multiplication; repeating decimal division.
- 12-digit entry guard and overflow error.
- Addition, subtraction, multiplication and division percentage calculations.
- MU selling-price and profit sequence.
- Square root.
- Independent-memory regression sequences A–D: repeated M+ accumulation (250), M− subtraction (200), AC preserving memory (125), and GT/calculation isolation (stored 500 remains 500 after 100 + 50 =).\n- Memory operations read only the displayed value, do not evaluate pending arithmetic, and preserve pending operations.
- GT accumulation, consecutive-equals GT clear and persistence.
- C cancellation of a pending operation.
- Repeated equals and operator replacement.
- Check & Correct dependent-result replay and isolated correction of a later calculation.
- 150-step history cap.
- Division by zero.
- Restoration of in-progress operations after app restart.

## Android UI coverage
Compose UI tests verify:
- The calculator launches directly and exposes the MJ-12D title.
- A basic 10 + 20 = 30 calculation can be entered through the on-screen keys.

## Run tests
```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```
The GitHub Actions workflow runs unit tests, starts an API 35 emulator for Compose UI tests, assembles the debug APK, and uploads it as an artifact.

## Local engine verification
The current `CalculatorEngine.kt` source was compiled with the local Kotlin compiler, and all 45 test methods in `CalculatorEngineTest.kt` were executed in a lightweight local harness: **45/45 passed**. This validates the pure calculation engine and the listed unit cases; it is not a substitute for the Gradle/JUnit task or Android emulator UI tests.

## CI and hardware verification status
GitHub Actions runs #75 and #76 completed the Gradle unit-test step successfully. The standard Gradle Wrapper scripts and JAR have now been generated and committed to main. GitHub Actions run #79 successfully completed Gradle unit tests, assembled the debug APK and uploaded the `MJ-12D-Simulator` artifact (9.1 MB). The APK ZIP was downloaded and its APK payload passed ZIP integrity validation. The emulator UI-test step was still running at the time of this update; the screenshot artifact and emulator interaction result remain unconfirmed. Physical comparison against an MJ-12D is still required for exact percent/rounding parity, MRC clearing, MU edge cases, DISP modes, Auto Review timing and Check & Correct LCD behaviour.
