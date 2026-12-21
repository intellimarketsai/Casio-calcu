# Testing

## Automated unit tests included
- Basic addition, subtraction, multiplication and division.
- Decimal addition and multiplication.
- Repeating decimal division using BigDecimal precision.
- Memory add/recall.
- GT accumulation across completed calculations.
- Clear-entry versus GT retention.
- 12-digit entry limit.

## Not yet verified
- Percentage examples against a physical MJ-12D.
- Correct-mode editing and full dependent-step replay.
- Auto Review timing and review cursor parity.
- Exact independent memory key sequence and GT reset rules.
- LCD rounding/overflow/error glyph parity.
- Compose UI interaction tests and device/emulator smoke tests.

## Running tests
```bash
gradle testDebugUnitTest
gradle connectedDebugAndroidTest
```
GitHub Actions runs unit tests before assembling the debug APK. No successful CI result is claimed until the workflow has run.
