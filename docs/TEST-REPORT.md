# DriveLite v0.1 — local test report

## Passed in the authoring environment

- JDK compiler parser: 5 Android Java source files parsed using Java 8 source syntax.
- 32 executed assertions covering the date and time display, 12/24-hour formatting, sunrise/sunset and fallback auto theme, day/night manual overrides, weather condition/icon selection, absent/stale/future cache behavior, and restored media volume bounds.
- 3 XML documents parsed (manifest, drawable, styles).
- Static manifest tests: HOME and LAUNCHER filters, minSdk 21, version 0.1, internet permission and absence of background location, fine location, broad package visibility, overlay, write settings or installer permissions.

## APK build and verification (official Android SDK 35)

- AAPT2 resource compilation and resource linking passed.
- All Java sources compiled against the Android platform 35 API, D8 conversion passed with minimum API 21.
- APK signed with Android v1 and v2 schemes; apksigner verified the package for APIs 21–27 and all supported SDKs.
- zipalign and zip integrity checks passed.
- Package: com.drivelite.launcher, version 0.1 (code 1), minimum SDK 21, target SDK 34.
- No ABI-specific native libraries. APK size 98,805 bytes.
- SHA-256: 8bc60b66cd30de22745f9bb99d62e7b8d7349cb6129fd995def80dee6996a479

## Not tested

- Gradle assemble and Android Lint; the published APK was built directly with the official Android SDK build tools.
- Installation and runtime on an Android emulator or real AC8227L.
- Player transport behavior, head unit hardware volume, storage detection, screenshots, OEM Home selection and permissions.
- Live weather network requests from this execution environment.
- Actual RAM, CPU or power measurements.

The Android SDK and build tools were installed for the direct APK build. No emulator or connected stereo is available for runtime testing.

Compilation and package verification passed; physical installation and runtime behavior are not yet confirmed. Run the hardware test checklist in README before selecting DriveLite as the default launcher.
