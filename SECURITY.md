# Security Policy

## Supported versions

SensorTrust is an early-stage prototype. Security fixes are applied to the latest state on the `main` branch. No stable release or long-term support window is currently offered.

## Reporting a vulnerability

Please do not disclose exploitable vulnerabilities in a public issue.

Use GitHub's **Private vulnerability reporting** feature on this repository if it is enabled. If that option is unavailable, contact the maintainer through the GitHub profile linked from the repository and include the repository name, affected component, impact and a reproducible description.

Allow reasonable time for triage before public disclosure. Do not include real sensor recordings, personal data, credentials or access tokens unless strictly necessary; redact them wherever possible.

## Current security posture

The current prototype processes motion samples locally, has no accounts, cloud sync, telemetry or remote inference, does not intentionally persist raw sensor streams, and collects motion data only while the foreground session is active.

These are implementation characteristics, not a security certification. Please report any behaviour that contradicts them.
