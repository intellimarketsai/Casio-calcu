# Testing

## Automated unit coverage
The calculation-engine test suite includes:
- Basic addition, subtraction, multiplication and division.
- Decimal addition and multiplication; repeating decimal division.
- 12-digit entry guard and overflow error.
- Addition, subtraction, multiplication and division percentage calculations.
- MU selling-price and profit sequence.
- Square root.
- MRC memory recall/clear, memory add/recall, and memory persistence.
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

## Verification status
Tests are authored but their execution result is not asserted in this document until a successful CI run is visible. Physical comparison against an MJ-12D is still required for exact percent/rounding parity, MRC clearing, MU edge cases, DISP modes, Auto Review timing and Check & Correct LCD behaviour.
