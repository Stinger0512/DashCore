# DriveLite v0.2 — Android car launcher

An original, lightweight landscape launcher for the AC8227L / 8227L_demo family.
This repository contains the Android Studio project and the compiled, signed v0.2 test APK. The initial v0.1 test ran successfully on the owner's stereo; on-device validation of v0.2 is pending.

## Download DriveLite

**[⬇ Download latest APK](https://github.com/Stinger0512/DriveLite/raw/refs/heads/main/downloads/DriveLite-latest.apk)** — currently **v0.2**, approximately **113 KiB**

[Versioned v0.2 APK](https://github.com/Stinger0512/DriveLite/releases/download/v0.2/DriveLite-v0.2-test.apk) · [All releases](https://github.com/Stinger0512/DriveLite/releases) · [SHA-256 checksums](downloads/SHA256SUMS) · [Test report](docs/TEST-REPORT.md)

Minimum Android API 21; no architecture-specific native libraries. This is a debug-signed test build, not a stable release. Install while parked and open as a normal app before choosing it as your default Home launcher. If upgrading from v0.1, install over the existing app without uninstalling.

The permanent latest-APK URL points to the same signed binary as the current versioned test APK. GitHub **Releases**, rather than the dependency-oriented Packages registry, hosts the installable Android builds. Releases are marked as test pre-releases until hardware validation is complete.

## Interface preview

Illustrations based on the v0.2 native layout, color palette and sample clock/weather values. These are **not** screenshots captured from an emulator or physical stereo. The Android system bars and actual display scaling depend on the device.

### Night dashboard

![DriveLite v0.2 dark dashboard preview](docs/previews/home-dark.png)

### Day dashboard

![DriveLite v0.2 light dashboard preview](docs/previews/home-light.png)

### Screensaver — day and night

| Day · 45% default brightness | Night · 12% default brightness |
| --- | --- |
| ![Day screensaver](docs/previews/screensaver-day.png) | ![Night screensaver](docs/previews/screensaver-night.png) |

The brightness values describe the app's window brightness setting; actual screen luminance depends on the head unit. These previews do not add any images or resources to the APK.

### What's new in v0.2

- Top-right Wi-Fi, Bluetooth and location controls.
- Native Android notification shade instead of the launcher's custom panel.
- Separate daytime and nighttime screensaver brightness.
- Manual GitHub software update with package/signature verification.

## Hardware / build configuration

- Java 8 source, programmatic native Android views, Canvas icons and built-in Android themes.
- No WebView, Compose, React Native, Flutter, embedded map, native CPU-specific library, root or OEM firmware modifications.
- Minimum SDK 21 (Android 5.0), compile SDK 35, target SDK 34. Android 8.1 / API 27 is the intended first hardware test. Compatibility with older vendor Android versions is a design goal, not a measured result.
- AGP 8.7.3, Gradle 8.9, JDK 17 recommended.
- Android package: `com.drivelite.launcher`.
- Version: 0.2, version code 2. Debug builds are for testing.

## Build APK (Windows / Android Studio)

1. Extract the ZIP to a normal folder. Install Android Studio, using its official installer.
2. Open the extracted **DriveLite** folder containing `settings.gradle` (not the app subfolder).
3. In SDK Manager, install Android SDK Platform 35 and Android SDK Build-Tools if prompted.
4. Use JDK 17 (or a compatible bundled Android Studio JDK) as Gradle JDK. Let Gradle sync and download the Android Gradle Plugin.
5. If Android Studio asks for a Gradle distribution, select Gradle 8.9. The source archive has no Gradle wrapper binary; use a local Gradle 8.9 installation if Studio cannot set it up automatically.
6. Choose Build → Generate App Bundles or APKs → Generate APKs (older Studio: Build → Build Bundle(s) / APK(s) → Build APK(s)).
7. The debug APK should be written to `app/build/outputs/apk/debug/app-debug.apk`.

Command line alternative, from the DriveLite directory, with Android SDK 35, JDK and Gradle 8.9 configured:

```sh
gradle :app:assembleDebug
```

Optional: create a Gradle wrapper locally with `gradle wrapper --gradle-version 8.9`, then use `./gradlew :app:assembleDebug` (Windows: `gradlew.bat :app:assembleDebug`).

Do not change the signing key between updates. The published test APK uses a private debug signing key retained outside this repository. CI-generated or local debug builds may have different signatures and may require uninstalling the old test app before installation, which removes its settings. Create and retain a private release key for stable updates. Never commit signing keys or passwords.

## Install and first test

1. Copy the compiled APK to a pendrive or transfer it through a local file server.
2. Open its file using the stereo's file manager, allow that installer to install unknown apps if Android asks, then install.
3. Open DriveLite as a normal app **before** changing the default Home app.
4. Check settings → Device information. Actual reported API level, display pixels, RAM, CPU ABI and kernel are shown in an in-app dialog. Vendor firmware properties may be modified.
5. Verify all shortcuts and screen sizes. Settings → App shortcuts or long-press a home shortcut to assign a different installed app.
6. When satisfied, Settings → Default Home app → DriveLite, if supported by the head unit firmware.
7. Return to the factory launcher via the same default-home settings. If the OEM firmware ignores third-party HOME selection, DriveLite can still open as a normal application. Do not remove the OEM launcher.

## Home / shortcuts

The dashboard follows the approved layout: large left-side clock; date, city, weather; right-side player, previous/play-pause/next and mute; full-width Android Auto button; six shortcut tiles.

| Button | Default application/package |
| --- | --- |
| Music | NewPipe — org.schabi.newpipe |
| Maps | Google Maps — com.google.android.apps.maps |
| Videos | Metrolist — com.metrolist.music |
| Browser | Via — mark.via.gp |
| Android Auto | Headunit Revived / Open Headunit — com.andrerinas.headunitrevived |
| Settings | DriveLite settings, Android settings link |
| More | Installed launchable apps, file manager, hidden apps |

**Mapping follows the user's requested arrangement**; Metrolist is a YouTube Music client, not a general video player. Long-press the Music or Videos tile if the intended mapping is reversed. The launcher does not include, download, stream or install these external apps. They must already be installed, and their functionality/version support depends on each vendor. If an app is not installed, choose another installed application. Headunit Revived's own connection/setup remains separate from this launcher.

The custom notification panel was removed in v0.2. Android's own status and navigation bars remain visible on the normal launcher; swipe down from the system status bar for the native notification shade. OEM firmware may affect gestures. Top-right Wi-Fi/Bluetooth/location icons show real status (gold on, grey off, neutral while switching/unknown). Wi-Fi and Bluetooth toggle directly on supported older Android versions; restricted or unsupported firmware falls back to native settings. Long-press Wi-Fi or Bluetooth to open its settings. Location opens the native location settings because ordinary apps cannot directly change the global location switch. Media mute still affects the Android media stream, not necessarily OEM amplifier/radio audio.

## Software updates

Install this v0.2 APK over v0.1 (same package and signing key; version code increased). In Settings → Software update, check GitHub Releases on demand. The updater accepts a newer matching DriveLite test release asset only, verifies HTTPS URL, asset SHA-256 and size, Android package name, version code and the installed app's signing certificate before passing the APK to Android's installer. Android may require allowing installation from DriveLite; user approval remains necessary. No periodic update service or automatic silent installs. Android 5–7 may use the global unknown-sources setting. Use the release page if the OEM installer does not accept the content URI. The same signing key is required for future releases; GitHub CI artifacts have independent debug keys. For each new signed test release, update the versioned APK and its checksum, copy the identical binary to `downloads/DriveLite-latest.apk`, and update the README's current-version label. The release workflow checks that the permanent download is byte-for-byte identical before publishing.

## Weather and clock

- Time/date follow the Android system clock and its 12/24-hour setting.
- On first launch weather shows a placeholder until a city is selected.
- Tap the weather area or navigate to Settings → Weather location. Choose a manual city (no location permission needed) or allow one approximate device location request. Name and region are shown before manual selection is accepted.
- Weather and city lookup use Open-Meteo's HTTPS Forecast and Geocoding APIs. One approximate coordinate (rounded to 0.01 degrees) is sent to the forecast service. Reverse geocoding may also use the OS geocoder service. Weather requests need internet; no API key is required for ordinary personal non-commercial use (see service terms).
- Cached weather refresh is attempted at most every 30 minutes while DriveLite is active, except explicit manual Refresh. Failed requests keep the old weather if available; older-than-90-minute data is marked Cached / *.
- Auto theme uses the day's sunrise/sunset from the last valid weather response; when unavailable, uses local time 06:00–18:00 for Day mode. User can force day or night in Settings.
- Optional saver starts after 120 seconds of no interaction on the home page, with an adjustable delay and brightness. Black screen, brighter warm clock by day (45% default), dim clock by night (12% default; existing night setting retained), date and temperature. Separate day/night brightness settings, automatically based on solar times or system clock. Tap or Back to leave. It is a launcher-only screen, not a system-wide overlay. It never appears on top of Maps or another app.

## More / bloatware / USB

More lists installed apps with launcher activities and accessible package visibility. Apps with no launcher icon are not necessarily listed. Long-press to hide/unhide from DriveLite, open Android app info, or launch the app. Hiding is reversible and does not disable or uninstall anything. Android app info offers ordinary uninstall/disable controls only when permitted by the firmware.

File Manager opens a recognized installed file manager or the Android file picker. For API 24+, mounted removable volumes are named using Android StorageManager; API 30+ may additionally report free/total size where readable. If an unmounted mass storage device is discoverable, the launcher indicates USB storage detected. Vendor-specific mounts may not be visible; use the stereo's OEM file manager in that case. There is no broad storage permission, deletion, or forced system-app uninstall.

## Optional access and privacy

- Notification access is optional. Once granted, the launcher can query active media sessions for track/artist/transport controls. No notification content is displayed, read by the app, or stored; the Android notification shade remains the system's responsibility.
- Approximate location is optional; use manual city if desired. No background location permission.
- No ads, telemetry, cloud account or embedded web browser. No music/video content is bundled.
- Android may keep the optional notification listener bound in the background. Foreground UI and weather timers stop when the activity pauses; an in-flight weather call can finish and cache its result. No custom continuous service, alarm or wakelock.
- Use videos, browser and settings while safely parked. No driving-state detection or CAN/OBD functions are included.

## Testing status

See `docs/TEST-REPORT.md` for checks already run. Run `bash tests/run-checks.sh` (JDK with compiler module and Python 3) to reproduce Java parsing, 53 logic assertions and resource/manifest tests.

Android SDK compilation, resource linking, DEX conversion, APK signing, alignment and package verification passed. Android Lint, emulator/device installation, layout rendering, audio hardware behavior, USB and real RAM/CPU usage remain pending.

## First hardware test checklist

- Open normally, verify clock/date, screenshot Home and Device information.
- Verify no clipping on the actual landscape screen; check day and night theme. Swipe down from the system status bar; test the three quick controls.
- Set city, verify weather online, disconnect internet and check cached display.
- Launch each external shortcut; confirm correct package; remap if necessary.
- Enable or deny notification access; test media controls with both players and media mute/unmute; check if OEM radio volume differs.
- Insert/remove pendrive; verify More / file manager, read-only browse.
- Open Settings, test default Home selection and factory launcher restore.
- Wait 2 min on Home; verify saver, dim brightness, touch to wake; verify saver doesn't appear in navigation app.
- Check memory and responsiveness. In ADB (if available): `adb shell dumpsys meminfo com.drivelite.launcher` and `adb shell dumpsys cpuinfo` with home idle, then active playback. Do not set a RAM usage claim before measurement.
- Verify reboot and return to launcher, optional access revocation, and no disruption to OEM functions. Test Settings → Software update (up to date at v0.2; actual in-app installation can be tested once v0.3 is published).
