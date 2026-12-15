# Contributing to SensorTrust

Thank you for considering a contribution. SensorTrust is an early-stage engineering project; small, evidence-backed improvements are more valuable than large unreviewable changes.

## Before you start
- Read the [README](README.md) for current scope and limitations.
- Review [Architecture](docs/ARCHITECTURE.md) and [Signal methodology](docs/METHODOLOGY.md) before changing the analysis pipeline.
- Check existing issues and pull requests for duplicate work.
- For substantial changes, open an issue first to discuss the approach.

## Development environment
- JDK 17
- Gradle 8.9
- Android SDK Platform 35
- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- Jetpack Compose

Open the project in Android Studio or use a local Gradle 8.9 installation. The Gradle wrapper is not currently committed.

## Project boundaries
- `:core` must remain platform-independent Kotlin. Do not add Android framework dependencies there.
- `:app` owns Android lifecycle, `SensorManager`, UI and platform-specific concerns.
- Keep acquisition separate from analysis and presentation.
- Do not add network transmission, analytics or background collection without a documented design and privacy review.

## Reviewable changes
1. Create a focused branch from `main`.
2. Keep each pull request limited to one coherent change.
3. Use descriptive commit messages (for example, `fix: handle duplicate sensor timestamps`).
4. Add or update tests alongside behaviour changes.
5. Update methodology and architecture docs when calculations or boundaries change.
6. Run relevant checks before requesting review.

## Testing expectations
```bash
gradle :core:test
gradle :app:assembleDebug
```
When reporting results, distinguish unit tests with deterministic fixtures, emulator tests, physical-device tests and multi-device validation. Never describe a synthetic fixture or successful CI run as proof of real-world sensor accuracy.

## Signal-analysis requirements
Every new metric, threshold or decision rule must include:
- a precise definition and units;
- expected behaviour for empty, short and malformed windows;
- deterministic tests for normal and edge cases;
- an explanation of limitations;
- documentation updates in `docs/METHODOLOGY.md`.

Avoid thresholds that silently assume every device, sensor vendor or sampling rate behaves identically. Do not call the heuristic score a probability or calibrated confidence.

## Pull request checklist
- [ ] The change has a clear, narrow purpose.
- [ ] Core code remains free of Android dependencies.
- [ ] Tests cover relevant normal and edge cases.
- [ ] Documentation reflects the implementation.
- [ ] No secrets, personal data or raw sensor traces are included.
- [ ] Privacy and lifecycle implications have been considered.
- [ ] Validation claims accurately describe the environment.
- [ ] AI-assisted work, if used, has been reviewed and understood by the submitter.

## AI-assisted contributions
AI tools may be used as development aids. The contributor remains responsible for code, tests, licensing provenance and security. Review generated changes carefully; do not submit code you cannot explain or validate. Disclose material AI assistance in the pull request description.

## Reporting issues
Use the issue templates. For sensor-specific bugs, include device model, Android version, sensor metadata, reproducible steps and relevant logs with personal data removed. Do not publish private sensor traces, credentials or sensitive information.

Participation is governed by the [Code of Conduct](CODE_OF_CONDUCT.md).
