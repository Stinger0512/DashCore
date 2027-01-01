# DashCore v0.6 — Music Source & Essential Apps

**Developer:** Shivansh Singh · **License:** MIT  
**Stable release — 1 January 2027**

## Changes

- Online and Offline controls in the dashboard music card; existing local player selection and remembered source retained. A manual source choice targets that player directly. Switching pauses the previously selected player if it exposes pause, but never autoplays.
- Settings → Essential apps: Open Headunit (Headunit Revived), NewPipe, Metrolist and Via Browser. Installed apps can be opened; missing apps can be downloaded directly and installed through Android's user-confirmed installer. No embedded browser or bundled third-party APKs.
- Official GitHub release metadata, stable tag/asset validation, SHA-256 and package/ABI checks. Via uses the official global HTTPS download advertised by its publisher; no independently published checksum is available. Signed archive/package identity is checked. Android verifies installability and signature at installation.
- No new permissions, services or dependencies. Previous settings and signing certificate remain compatible.

**APK:** 78,389 bytes (76.55 KiB) · version code 7 · min SDK 21 · package `com.drivelite.launcher`.
**SHA-256:** `88c3d626de3d209cc7c82745e18398ccf97a8aff930d8b434410a1005d0c7f2b`.

## Installation

While safely parked, open DashCore v0.5.1 → Settings → Software update and approve the update. Install over the existing app; do not uninstall. Earlier versions can use the official signed APK. The `RoadDeck-v0.6.apk` and `DriveLite-v0.6-test.apk` aliases contain the same bytes for compatibility.

## Verification

160 logic assertions passed, Java and XML checks passed, compiled against Android SDK 35, D8, zipalign, v1/v2 signing verified. The unmodified v0.5.1 update policy accepts v0.6's canonical asset and both compatibility aliases. Physical stereo testing of the new controls and direct downloads is pending. v0.5.1's post-rename updater was owner-confirmed working.
