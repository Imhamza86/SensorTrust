# Architecture

SensorTrust is split into two boundaries:

- `core`: pure Kotlin models and deterministic window analysis. No Android framework dependencies.
- `app`: Android lifecycle, sensor discovery/acquisition, presentation and permission handling.

The current UI is intentionally a **synthetic demonstration stream**. It exercises the analysis core and dashboard without pretending that hardware acquisition is complete. The next implementation milestone replaces the demo source with a foreground `SensorManager` collector while keeping the core API unchanged.

## Data flow

`SensorEvent` → immutable `SensorSample` → analysis window → `QualityMetrics` → heuristic score + decision + reason codes → dashboard.

Sensor timestamps should use `SensorEvent.timestamp` (monotonic nanoseconds), not wall-clock time. Samples should be copied immediately because Android may reuse event objects.

## Boundaries

The core accepts values and timestamps only. Android-specific concerns (sensor availability, registration rate, lifecycle, event threading) belong in the app module. Network access is not part of this prototype.
