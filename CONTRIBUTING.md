# Contributing

Thanks for taking an interest in SensorTrust.

## Before opening a change
- Keep Android framework code out of `:core`.
- Define each metric and threshold in the methodology documentation.
- Add deterministic tests for analysis changes, including edge cases.
- Never label synthetic test results as physical-device validation.
- Avoid collecting, uploading or logging raw sensor traces without explicit user action.

## Development
Use JDK 17 and Gradle 8.9. Run `gradle :core:test` before submitting core changes. Android build validation is required once the SDK and build environment are available.

## Reports
Include device model, Android version and reproducible steps for hardware-specific issues. Do not attach private sensor traces without reviewing their contents.
