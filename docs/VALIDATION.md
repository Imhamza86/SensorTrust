# Validation plan

## Automated checks

The pure Kotlin core has unit tests for a regular window, insufficient samples, duplicate timestamps, large gaps and non-finite values. Run with `gradle :core:test` in an environment with Gradle 8.9 and JDK 17.

## Not yet verified

- Android compilation and installation on a physical device (not yet verified).
- Sensor availability and vendor-specific sampling behaviour.
- App background/foreground transitions and lifecycle unregistration.
- Long-running collection, thermal effects and power consumption.
- Threshold calibration across device models and sensor units.

## Device test protocol

1. Record device model, Android version, sensor vendor/name, resolution and maximum range.
2. Confirm that both sensors are detected and that the dashboard sample/event counts increase during collection.
2. Run stationary and controlled-motion sessions at several requested sampling rates.
3. Preserve raw timestamped traces locally with explicit consent.
4. Compare observed intervals, gaps and discontinuities against system logs.
5. Repeat after screen-off, app backgrounding, rotation and process recreation.
6. Document each result with device/build identifiers; do not generalize from one handset.
