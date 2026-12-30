# RoadDeck v0.4 — Android car launcher

An original, lightweight landscape launcher for the AC8227L / 8227L_demo family, personalized for the owner’s Tata Punch. RoadDeck is the new display name of DriveLite, not an official Tata application. The owner tested v0.1–v0.3 on the head unit. v0.4 addresses feedback about the factory Home screen reappearing after restart and Metrolist’s saved queue. Hardware validation of v0.4 is pending. The repository, package ID, preferences, signing key and APK asset names are unchanged for in-place updates.

![RoadDeck graphite and gold icon](docs/previews/roaddeck-icon.svg)

## Download RoadDeck

**[⬇ Download latest APK](https://github.com/Stinger0512/DriveLite/raw/refs/heads/main/downloads/DriveLite-latest.apk)** — currently **v0.4**, approximately **136 KiB**

[Versioned v0.4 APK](https://github.com/Stinger0512/DriveLite/releases/download/v0.4/DriveLite-v0.4-test.apk) · [All releases](https://github.com/Stinger0512/DriveLite/releases) · [SHA-256 checksums](downloads/SHA256SUMS) · [Test report](docs/TEST-REPORT.md)

Minimum Android API 21; no architecture-specific native libraries. This is a debug-signed test build, not a stable release. Install while parked and open as a normal app before choosing it as your default Home launcher. If upgrading from v0.3, use Settings → Software update, or install over the existing app without uninstalling.

The permanent latest-APK URL points to the same signed binary as the current versioned test APK. GitHub **Releases**, rather than the dependency-oriented Packages registry, hosts the installable Android builds. Releases are marked as test pre-releases until hardware validation is complete.

## Interface preview

Historical illustrations based on the v0.3 native fullscreen layout, color palette and sample clock/weather values. v0.4 retains the same layout and colors, adding TATA PUNCH above the clock at left; only Wi-Fi, Bluetooth and location remain at right. These are **not** screenshots captured from an emulator or physical stereo. The Android system bars and actual display scaling depend on the device.

### Night dashboard

![DriveLite v0.3 dark dashboard preview](docs/previews/v03-home-dark.png)

### Day dashboard

![DriveLite v0.3 light dashboard preview](docs/previews/v03-home-light.png)

### Clean More section

![DriveLite v0.3 More screen preview](docs/previews/v03-more.png)

### Screensaver — day and night

| Day · 45% default brightness | Night · 12% default brightness |
| --- | --- |
| ![Day screensaver](docs/previews/screensaver-day.png) | ![Night screensaver](docs/previews/screensaver-night.png) |

The brightness values describe the app's window brightness setting; actual screen luminance depends on the head unit. These previews do not add any images or resources to the APK.

### What's new in v0.4

- RoadDeck display name and custom compact graphite/gold icon; TATA PUNCH text in the existing top-left space.
- Default Home status and user-approved Android Home selection; one-time prompt if RoadDeck is not currently the resolved Home.
- Optional true-boot assist for API 21–28, off by default. One boot event, no persistent watcher or wakeup; does not try to start on a locked/noninteractive screen. API 29+ uses the platform Home choice.
- Diagnostics show resolved Home package, uptime, and last observed boot event/result. ACC sleep/wake may not emit BOOT_COMPLETED; some OEM Home buttons bypass Android's default Home selection. No OEM firmware changes.
- When a cold Metrolist session is missing, a deliberate Home Play press opens Metrolist immediately, observes its restored queue and sends one targeted Play command when ready (up to 12 seconds). No automatic playback on startup. Other players retain direct native session/browser resume with a bounded fallback.
- Same package, signer and asset naming: install over v0.3 without clearing settings.

### Retained from v0.3

- Fullscreen by default: Android's system bars temporarily reveal on edge swipe and auto-hide, with an always-visible Settings fallback for OEM firmware.
- More contains the installed-app grid only. File Manager stays as an installed app; Hidden apps management moved to Settings.
- Music defaults to Metrolist; Videos defaults to NewPipe. Legacy matching v0.1/v0.2 assignments migrate, other custom choices are retained.
- Event-driven media session status and song metadata, immediate action acknowledgment, and short bounded reconciliation after button presses for OEM compatibility.
- Preferred Music Player (defaults to the Music shortcut). Press Play on Home to try restoring the selected player's previous playback through its public Android media interface; open the player if unsupported.
- Visible, dismissible checking/download progress dialog for GitHub software updates. No automatic background update or silent installation.


## Hardware / build configuration

- Java 8 source, programmatic native Android views, Canvas icons and built-in Android themes.
- No WebView, Compose, React Native, Flutter, embedded map, native CPU-specific library, root or OEM firmware modifications.
- Minimum SDK 21 (Android 5.0), compile SDK 35, target SDK 34. Android 8.1 / API 27 is the intended first hardware test. Compatibility with older vendor Android versions is a design goal, not a measured result.
- AGP 8.7.3, Gradle 8.9, JDK 17 recommended.
- Android package: `com.drivelite.launcher`.
- Version: 0.4, version code 4. Debug builds are for testing.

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
3. Open RoadDeck as a normal app **before** changing the default Home app.
4. Check settings → Device information. Actual reported API level, display pixels, RAM, CPU ABI and kernel are shown in an in-app dialog. Vendor firmware properties may be modified.
5. Verify all shortcuts and screen sizes. Settings → App shortcuts or long-press a home shortcut to assign a different installed app.
6. When satisfied, Settings → Default Home app → RoadDeck, if supported by the head unit firmware.
7. Return to the factory launcher via the same default-home settings. If the OEM firmware ignores third-party HOME selection, RoadDeck can still open as a normal application. Do not remove the OEM launcher.

## Home / shortcuts

The dashboard follows the approved layout: large left-side clock; date, city, weather; right-side player, previous/play-pause/next and mute; full-width Android Auto button; six shortcut tiles.

| Button | Default application/package |
| --- | --- |
| Music | Metrolist — com.metrolist.music |
| Maps | Google Maps — com.google.android.apps.maps |
| Videos | NewPipe — org.schabi.newpipe |
| Browser | Via — mark.via.gp |
| Android Auto | Headunit Revived / Open Headunit — com.andrerinas.headunitrevived |
| Settings | RoadDeck settings, Android settings link |
| More | Installed launchable apps, including the installed File Manager |

Metrolist is the Music shortcut; NewPipe is the Videos shortcut. Long-press any shortcut to choose another installed app. The launcher does not include, download, stream or install these external apps. They must already be installed, and their functionality/version support depends on each vendor. Headunit Revived's connection/setup remains separate.

The original Android system bars are auto-hidden on RoadDeck screens by default. Swipe from the screen edge to reveal the native bars temporarily; a second swipe may be needed for the system notification shade. Settings → System bars → Always visible is a reversible fallback for OEM firmware that does not support immersive mode. The custom notification panel remains removed. Other apps and the system retain responsibility for their own bars.

Top-right Wi-Fi/Bluetooth/location icons show real state (gold on, grey off, neutral while switching/unknown). Wi-Fi and Bluetooth toggle directly on supported older Android versions; restricted firmware falls back to native settings. Long-press Wi-Fi or Bluetooth to open its settings. Location opens native location settings. Mute affects the Android media stream, not necessarily OEM amplifier/radio audio.

## Music controls and Smart Resume

Enable optional music-controls notification access. RoadDeck observes native Android media sessions and playback/metadata callbacks while its Home screen is active, with a brief post-launch handoff only after the user presses Play. Currently playing sessions take precedence; the preferred player and recent valid paused session are eligible when idle. A brief, bounded recheck follows controls for OEM compatibility; there is no constant media polling service.

Settings → Preferred Music Player follows Music (Metrolist by default) or can choose another installed player. On Home, Play attempts the active paused player's play command, or discovers the preferred player's exported MediaBrowser service and sends a play command. When that connection is unavailable, an unambiguous exported media-button receiver of the **same package** may receive a targeted Play command. No global media key, arbitrary cross-app broadcast, automatic boot playback, or permanent player binding is used. Direct resume requests are released when Home is left; the explicit post-launch handoff can continue for up to 12 seconds, stops if playback is already starting, and sends at most one Play when a paused or stopped player exposes a title or queue and a supported Play action. The launcher shows a locally cached last-played title only as historical metadata, not proof of current playback.

Whether the last song can resume after a cold boot depends on the installed player, saved queue, network, OEM process restrictions and the player's exposed media APIs. If playback cannot start within the bounded attempt, RoadDeck opens that player and attempts one bounded handoff. For a cold Metrolist session, RoadDeck opens it first because this stereo restores the saved queue when its UI starts. The launcher cannot create or restore another app's queue itself. Check Metrolist's persistent queue setting if available.

## Software updates

Install this v0.4 APK over v0.3 (same package and signing key; version code increased). In installed v0.3, open Settings → Software update, wait for version 0.4 to appear, choose Download & install and approve Android's installer. Update checks display a Checking for update… dialog with an indeterminate spinner (and a separate download/verification progress dialog). Hide dismisses the popup without cancelling the request; tap Software update again to view progress/results. The updater accepts a newer matching DriveLite test release asset only, verifies HTTPS URL, asset SHA-256 and size, Android package name, version code and the installed app's signing certificate before passing the APK to Android's installer. Android may require allowing installation from RoadDeck; user approval remains necessary. No periodic update service or automatic silent installs. Android 5–7 may use the global unknown-sources setting. Use the release page if the OEM installer does not accept the content URI. The same signing key is required for future releases; GitHub CI artifacts have independent debug keys. For each new signed test release, update the versioned APK and its checksum, copy the identical binary to `downloads/DriveLite-latest.apk`, and update the README's current-version label. The release workflow checks that the permanent download is byte-for-byte identical before publishing.

## Weather and clock

- Time/date follow the Android system clock and its 12/24-hour setting.
- On first launch weather shows a placeholder until a city is selected.
- Tap the weather area or navigate to Settings → Weather location. Choose a manual city (no location permission needed) or allow one approximate device location request. Name and region are shown before manual selection is accepted.
- Weather and city lookup use Open-Meteo's HTTPS Forecast and Geocoding APIs. One approximate coordinate (rounded to 0.01 degrees) is sent to the forecast service. Reverse geocoding may also use the OS geocoder service. Weather requests need internet; no API key is required for ordinary personal non-commercial use (see service terms).
- Cached weather refresh is attempted at most every 30 minutes while RoadDeck is active, except explicit manual Refresh. Failed requests keep the old weather if available; older-than-90-minute data is marked Cached / *.
- Auto theme uses the day's sunrise/sunset from the last valid weather response; when unavailable, uses local time 06:00–18:00 for Day mode. User can force day or night in Settings.
- Optional saver starts after 120 seconds of no interaction on the home page, with an adjustable delay and brightness. Black screen, brighter warm clock by day (45% default), dim clock by night (12% default; existing night setting retained), date and temperature. Separate day/night brightness settings, automatically based on solar times or system clock. Tap or Back to leave. It is a launcher-only screen, not a system-wide overlay. It never appears on top of Maps or another app.

## More / bloatware / USB

More lists installed apps with launcher activities and accessible package visibility, as a two-column grid. The duplicate dedicated File Manager and Hidden apps rows have been removed. The installed OEM File Manager remains a normal app tile; use it for USB drives. Hidden apps management is now in Settings → Hidden apps. Long-press a tile to hide it or open Android app info; hiding is reversible, and Android app info exposes uninstall/disable only when permitted. No broad storage permission or forced removal of system apps.

## Optional access and privacy

- Notification access is optional. Once granted, the launcher can query active media sessions for track/artist/transport controls. No notification message content is displayed, read by the app, or stored. The last actual playing track title/artist and player package may be cached locally for the resume card; no remote transmission occurs. The Android notification shade remains the system's responsibility.
- Approximate location is optional; use manual city if desired. No background location permission.
- No ads, telemetry, cloud account or embedded web browser. No music/video content is bundled.
- Android may keep the optional notification listener bound in the background. Foreground UI and weather timers stop when the activity pauses; an in-flight weather call can finish and cache its result. No custom continuous service, alarm or wake lock. A boot receiver only handles a true boot; optional 12-second media handoff runs through the already granted notification listener after an explicit Play tap.
- Use videos, browser and settings while safely parked. No driving-state detection or CAN/OBD functions are included.

## Testing status

See `docs/TEST-REPORT.md` for checks already run. Run `bash tests/run-checks.sh` (JDK with compiler module and Python 3) to reproduce Java parsing, 80 logic assertions and resource/manifest tests.

Android SDK compilation, resource linking, DEX conversion, APK signing, alignment and package verification passed. Android Lint, emulator/device installation, v0.3 → v0.4 in-app update on the head unit, cold-resume behavior, bars on the actual firmware, and real RAM/CPU usage remain pending.

## First hardware test checklist

- Open normally, verify clock/date, screenshot Home and Device information.
- Verify no clipping on the actual landscape screen; check day and night theme. Swipe from the upper edge to reveal the OEM bar; verify it auto-hides, and a second swipe opens the system shade if needed. If it fails, use Settings → System bars → Always visible. Test the three quick controls.
- Set city, verify weather online, disconnect internet and check cached display.
- Launch each external shortcut; confirm correct package; remap if necessary.
- Enable or deny media notification access. Check Music opens Metrolist and Videos opens NewPipe. Play a track, return Home, press pause/play/next/previous, and check the title/icon response. Reboot or cold-start the stereo, press Play on Home, and note whether the player resumes without opening; confirm fallback opens Metrolist if unsupported. Test media mute/unmute.
- Verify More contains just installed apps, including the OEM File Manager; test USB with that app. Check Settings → Hidden apps.
- Open Settings → Default Home app, choose RoadDeck and verify Selected. Press the physical Home button from another app. Test both brief ACC sleep and a longer off period; record resolved Home, API and boot result under Device information. On older Android only, optionally enable Startup assist and repeat; turn off if undesired.
- Wait 2 min on Home; verify saver, dim brightness, touch to wake; verify saver doesn't appear in navigation app.
- Check memory and responsiveness. In ADB (if available): `adb shell dumpsys meminfo com.drivelite.launcher` and `adb shell dumpsys cpuinfo` with home idle, then active playback. Do not set a RAM usage claim before measurement.
- Verify reboot and return to launcher, optional access revocation, and no disruption to OEM functions. Test the update from installed v0.3 first; after installing v0.4, check Settings → Software update shows the new progress dialog and reports up to date.
