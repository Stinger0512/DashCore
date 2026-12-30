# DriveLite v0.2 — test report

## Verified

- JDK Java 8 syntax parse: 8 source files.
- 53 JVM assertions: date, time, theme, weather, media volume, separate daytime/nighttime screensaver brightness, numerical release versions, strict asset naming, URL, size and SHA-256 rules.
- XML, permission, private installer-provider and no custom notification panel checks.
- Official Android SDK 35 AAPT2 resource linking, Java compilation, D8 (min API 21), APK alignment and signature verification passed.
- The v0.1 and v0.2 signing certificate SHA-256 values match exactly.
- Package: com.drivelite.launcher, version 0.2, version code 2, min SDK 21, target SDK 34.
- APK size: 115,189 bytes; SHA-256: 1b517080313181225a9c7231dba485a189489ea83db51fe4cd6b92cdba4ef24c.
- No native libraries bundled. No background update service.

## Physical unit testing pending

v0.1 worked on the user's stereo. v0.2 has not yet run on it. Verify actual native shade behavior, Wi-Fi/Bluetooth direct switching and fallback, location settings, brightness in sunlight, and Android package installer permissions. The updater is manual and must reject mismatched packages/signatures/digests; the full in-app update path can only be verified with a newer signed release on the actual device. RAM use and OEM-specific behavior are not claimed.

Use v0.2 over v0.1 without uninstalling; the signing key matches. If an OEM installer rejects it, send the exact error. CI-generated artifacts use a separate debug key; use the released signed APK for installation.
