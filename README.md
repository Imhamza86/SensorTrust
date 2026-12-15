# SensorTrust

**An explainable sensor-reliability layer for mobile AI systems.**

SensorTrust evaluates the quality of smartphone motion-sensor streams before downstream applications use them. The first implementation targets Android accelerometer and gyroscope data, with a deterministic Kotlin analysis core separated from Android sensor acquisition.

> **Status:** Early prototype / active development. Scores are heuristic indicators, not calibrated probabilities or safety certifications. Physical-device behaviour still requires verification.

## What it is

Raw sensor readings are not automatically trustworthy. Sampling gaps, irregular timing, abrupt discontinuities and excessive variation can make downstream inference less reliable. SensorTrust makes these conditions visible and recommends an explicit next step:

- **ACCEPT** — the observed window passes the current quality checks.
- **PREPROCESS** — the window is usable only after an explicitly documented treatment.
- **RECOLLECT** — gather another window because the current evidence is insufficient.
- **REJECT** — the window fails hard quality constraints.

The initial release focuses on transparent measurements and reproducible decisions rather than opaque machine-learning claims.

## Project structure

```
app/                 Android application and sensor acquisition
core/                Platform-independent signal analysis and decision logic
docs/                Architecture, methodology, validation and privacy notes
```

## Current scope

- Android accelerometer and gyroscope acquisition while the app is in the foreground.
- Timestamped samples and sensor availability reporting.
- Deterministic quality metrics: sample count, interval regularity, missing/large gaps, magnitude variation and discontinuity indicators.
- Explainable heuristic reliability score and decision outcome.
- Local dashboard for the latest analysis window.
- Unit tests for the pure Kotlin analysis core.

Not yet claimed: calibrated confidence, clinical or safety use, background collection guarantees, cross-device calibration, production SDK/API stability, or physical-device validation.

## Build

Requires Android Studio with a compatible JDK (17) and Android SDK platform 35.

Open the repository in Android Studio and sync Gradle. From a configured command line:

```bash
./gradlew test
./gradlew assembleDebug
```

The Gradle wrapper JAR is intentionally not committed in this initial scaffold; Android Studio can generate/refresh the wrapper for the installed Gradle distribution. CI will use the Gradle setup action.

## Design principles

1. **Measure before claiming.** Every displayed metric must have a defined calculation.
2. **Deterministic core.** The analysis engine has no Android dependencies.
3. **Explain decisions.** Outcomes include machine-readable reason codes and human-readable explanations.
4. **Privacy by default.** Sensor samples remain on-device; no network transmission is implemented.
5. **Honest validation.** Synthetic unit tests are not presented as physical-device verification.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Signal methodology](docs/METHODOLOGY.md)
- [Validation plan](docs/VALIDATION.md)
- [Privacy](docs/PRIVACY.md)
- [Roadmap](ROADMAP.md)
- [Contributing](CONTRIBUTING.md)

## License

License selection is pending. Until a license is added, standard copyright restrictions apply; do not assume this repository is open for reuse.
