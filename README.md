<div align="center">

<img src="assets/sensortrust-banner.svg" alt="SensorTrust — trustworthy signals for intelligent systems" width="100%" />

# SensorTrust

### Trust the signal before you trust the model.

An explainable, on-device sensor-quality evaluation layer for Android applications and mobile AI systems.

<p>
<a href="https://github.com/Imhamza86/SensorTrust/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Imhamza86/SensorTrust/ci.yml?branch=main&style=for-the-badge&label=CI" alt="CI status"></a>
<a href="https://github.com/Imhamza86/SensorTrust/blob/main/LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-8B7CC7.svg?style=for-the-badge" alt="Apache 2.0"></a>
<img src="https://img.shields.io/badge/platform-Android-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white" alt="Android">
<img src="https://img.shields.io/badge/language-Kotlin-7F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
<img src="https://img.shields.io/badge/status-early%20prototype-D6A85A.svg?style=for-the-badge" alt="Early prototype">
</p>

[Architecture](docs/ARCHITECTURE.md) · [Methodology](docs/METHODOLOGY.md) · [Roadmap](ROADMAP.md) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md)

</div>

---

## The problem

Mobile applications increasingly make decisions from motion-sensor data. But a sensor stream can look plausible while containing timing gaps, irregular sampling, invalid values or abrupt changes.

**A downstream model cannot reliably reason about evidence that was never checked.**

SensorTrust is being built as a transparent quality gate between raw motion sensors and the systems that consume their output. It measures signal integrity, explains what it found and recommends what should happen next.

## How it works

```mermaid
flowchart TD
    A["Android motion sensors"] --> B["Timestamped sample window"]
    B --> C["Signal-quality analysis"]
    C --> D["Explainable metrics"]
    D --> E["Heuristic reliability index"]
    E --> F{"Quality decision"}
    F -->|Passes current checks| G["ACCEPT"]
    F -->|Needs explicit treatment| H["PREPROCESS"]
    F -->|Evidence insufficient| I["RECOLLECT"]
    F -->|Fails minimum validity| J["REJECT"]
```

The decision is explicit. SensorTrust does not silently turn a weak signal into a confident prediction.

## Current implementation

| Area | Current state |
|---|---|
| Android accelerometer | Foreground acquisition implemented |
| Android gyroscope | Foreground event acquisition implemented |
| Timestamp handling | Android monotonic sensor-event timestamps |
| Analysis core | Platform-independent Kotlin module |
| Quality metrics | Sample count, interval median/jitter, large gaps, invalid values, magnitude variation and adjacent change |
| Decision layer | ACCEPT / PREPROCESS / RECOLLECT / REJECT |
| Dashboard | Jetpack Compose, local session view |
| Automated tests | Core unit tests included; CI configured |
| Physical-device validation | Not yet independently verified |
| Calibration | Initial heuristics; not calibrated across devices |

> [!IMPORTANT]
> The reliability index is a **heuristic engineering score**, not a probability, confidence estimate, sensor certification or safety guarantee. Thresholds are early defaults and require device- and sensor-specific validation. This is an experimental prototype, not a production safety component.

## Why SensorTrust

- **Observable, not opaque** — quality decisions are backed by named metrics and reason codes.
- **Deterministic core** — signal analysis is isolated from Android framework code.
- **Local by default** — sensor samples are processed on-device; no telemetry or cloud upload is implemented.
- **Lifecycle-aware collection** — collection is foreground-scoped and listeners are unregistered when the screen leaves the resumed state.
- **Honest engineering** — automated tests, synthetic fixtures and physical-device validation are reported separately.

## Quick start

### Requirements

- Android Studio with Android SDK Platform 35
- JDK 17
- Gradle 8.9
- Android device or emulator with motion sensors for interactive hardware testing

### Build and test

```bash
git clone https://github.com/Imhamza86/SensorTrust.git
cd SensorTrust
gradle :core:test
gradle :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

> **Build note:** Gradle wrapper scripts/JAR are not included yet. Use a local Gradle 8.9 installation or open the project in Android Studio and use its Gradle integration. CI provisions Gradle and the Android SDK on its runner.

## Repository map

```text
SensorTrust/
├── app/                         # Android application and sensor collection
├── core/                        # Pure Kotlin signal analysis and unit tests
├── docs/                        # Architecture, methodology, privacy, validation
├── assets/                      # Project identity assets
├── .github/
│   ├── ISSUE_TEMPLATE/
│   └── workflows/
├── CONTRIBUTING.md
├── CODE_OF_CONDUCT.md
├── SECURITY.md
├── LICENSE
└── ROADMAP.md
```

## Engineering principles

| Principle | What it means here |
|---|---|
| Measurement before claims | Every displayed metric has a documented definition. |
| Separation of concerns | Android acquisition stays outside the pure Kotlin analysis module. |
| Reproducibility | Deterministic inputs produce deterministic assessments. |
| Explainability | Decisions expose reason codes and human-readable explanations. |
| Privacy by default | No network transmission of raw sensor data. |
| Validation honesty | CI success is not a substitute for real-device testing. |

## Roadmap

- [x] Platform-independent analysis module
- [x] Initial deterministic quality metrics and decision outcomes
- [x] Core unit tests and GitHub Actions CI
- [x] Foreground accelerometer and gyroscope acquisition
- [x] Initial local dashboard
- [ ] Physical Android device installation and sensor verification
- [ ] Sensor-specific thresholds and units
- [ ] Recorded-trace replay and regression fixtures
- [ ] Validation across multiple device models
- [ ] Stable developer-facing integration API

See the [full roadmap](ROADMAP.md) and [validation plan](docs/VALIDATION.md).

## Contributing

Contributions, careful reviews and reproducible bug reports are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md), follow the [Code of Conduct](CODE_OF_CONDUCT.md), and review the [security policy](SECURITY.md). Use the repository's issue templates for bugs and feature proposals.

## License

SensorTrust is licensed under the [Apache License 2.0](LICENSE).

---

<div align="center">

**SensorTrust** · An independent engineering project by [Hamja Shaikh](https://github.com/Imhamza86)

<sub>Intelligent systems deserve evidence they can trust.</sub>

</div>
