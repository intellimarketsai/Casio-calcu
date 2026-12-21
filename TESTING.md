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
The pre-fix engine had 45 test methods passing in a lightweight local Kotlin/JUnit-compatible harness. The independent-memory patch adds five net cases (50 total methods). This updated suite still requires a successful Gradle/JUnit run; do not treat the earlier 45/45 baseline as validation of this patch.

## CI and hardware verification status
The baseline main-branch workflow previously passed unit tests and built an APK. This bug-fix pull request requires its own successful Gradle/JUnit run before the fix can be called verified. Android emulator UI testing and physical comparison against an MJ-12D are separate outstanding validations.
