# Architecture

SensorTrust is split into two boundaries:

- `core`: pure Kotlin models and deterministic window analysis. No Android framework dependencies.
- `app`: Android lifecycle, sensor discovery/acquisition, presentation and permission handling.

The app currently connects a foreground `SensorManager` collector to the dashboard. Accelerometer samples are timestamped using Android's monotonic event timestamp and copied into immutable core models; gyroscope readings are displayed separately. Collection unregisters when the app is paused or the user stops the session.

## Data flow

`SensorEvent` → immutable `SensorSample` → analysis window → `QualityMetrics` → heuristic score + decision + reason codes → dashboard.

Sensor timestamps should use `SensorEvent.timestamp` (monotonic nanoseconds), not wall-clock time. Samples should be copied immediately because Android may reuse event objects.

## Boundaries

The core accepts values and timestamps only. Android-specific concerns (sensor availability, registration rate, lifecycle, event threading) belong in the app module. Network access is not part of this prototype.
