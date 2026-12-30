# RoadDeck

<img src="docs/previews/roaddeck-icon.svg" width="96" alt="RoadDeck icon">

**A lightweight, native Android car launcher.**  
By **Shivansh Singh** · [MIT License](LICENSE) · v0.5 stable

RoadDeck (formerly DriveLite) is designed around a simple landscape dashboard for aftermarket Android head units, including the AC8227L / 8227L_demo family. No embedded browser, music streaming engine, navigation SDK, ads, analytics, or heavy animation engine.

## Download

**[Download RoadDeck v0.5 APK](https://github.com/Stinger0512/DriveLite/releases/download/v0.5/RoadDeck-v0.5.apk)** · **69 KiB** (70,197 bytes)

[Latest release](https://github.com/Stinger0512/DriveLite/releases/latest) · [Release history](https://github.com/Stinger0512/DriveLite/releases) · [Checksums](downloads/SHA256SUMS) · [Test report](docs/TEST-REPORT.md)

From v0.4: open Settings → Software update, approve the download, and install over the existing app. No uninstall or data reset is required. The permanent [direct download](https://github.com/Stinger0512/DriveLite/raw/refs/heads/main/downloads/DriveLite-latest.apk) is identical to the signed release. The historical compatibility alias `DriveLite-v0.5-test.apk` has exactly the same bytes and is included only because old versions require that asset name. This is a **stable GitHub release**, not a prerelease.

## Dashboard

Day/night themes, large system clock and date, cached weather, native media controls, mute, Android Auto and six primary shortcuts. The car label can be edited or reset under Settings → Car name. Default: TATA PUNCH. Only Wi-Fi, Bluetooth and Location remain as the upper-right quick controls.

### Real-device photos

Captured by Shivansh Singh on the Tata Punch AC8227L head unit on 30 December 2026, during the v0.5 physical verification session. These are actual photographs of the installed launcher, not design renders.

| Light mode | Dark mode |
|---|---|
| ![RoadDeck light dashboard on the car stereo](docs/device-photos/v05-light.webp) | ![RoadDeck dark dashboard on the car stereo](docs/device-photos/v05-dark.webp) |

| Screensaver | More (installed apps) |
|---|---|
| ![RoadDeck screensaver on the car stereo](docs/device-photos/v05-screensaver.webp) | ![RoadDeck installed apps drawer on the car stereo](docs/device-photos/v05-more.webp) |

The dashboard photos show the customized header, three quick controls, system clock and date, temperature and Open-Meteo attribution, music card, Android Auto shortcut and six primary buttons. The More grid shows installed apps including the OEM File Manager. The photo session demonstrates layout and rendering, not the operation of every control.

## v0.5 changes

- Custom car label (up to 32 characters; fits the top-left header without pushing out the toggles).
- Compact **Screensaver** menu: activation delay, day brightness, night brightness and preview.
- One **Brightness** entry opens Android system Display settings. Normal dashboard brightness follows the system; screensaver retains independent window brightness.
- Online/offline music selection and remembered preferred source.
- Update relaunch attempt using an Android package-replaced broadcast; no new background service.
- Removed separate App shortcuts settings and generic long-press mapping. Old non-music mappings are retained for smooth upgrades.
- Stable APK distribution, MIT license and documented external-app credits.

See [release notes](docs/RELEASE-NOTES.md) and [changelog](CHANGELOG.md).

## Music and external apps

| Button | App |
|---|---|
| Music | Metrolist (online) or installed offline music player |
| Maps | Google Maps |
| Videos | NewPipe |
| Browser | Via Browser |
| Android Auto | Headunit Revived / Open Headunit |
| More | Installed apps and OEM File Manager |

Long-press **Music** or open Settings → Music player to choose **Online** or **Offline**. On first offline selection, pick the installed local player (for example, the stereo's Music app). The selected source is remembered; tap Music to open it. USB and internal music files are accessed by that external player, not by RoadDeck. Changing offline player is available within the same selector. No other app is bundled or installed automatically.

Enable optional Music controls access in this selector to use Home's playback controls and song details. A playing media session takes priority; when none is playing, Home Play targets the selected player rather than an unrelated paused session. If a cold session is absent, the player opens and RoadDeck waits briefly (up to 12 seconds) for its restored queue/title and supported Play action before sending one Play command. Since RoadDeck cannot rebuild another app's queue, some OEM players require pressing Play within their own interface. No autoplay at boot.

## Startup and software updates

1. While parked, open RoadDeck and select it under Settings → Default Home app.
2. On compatible Android 5–9 devices only, optional Startup assist attempts to open RoadDeck once at full boot if the factory launcher is selected. It is off by default.
3. When Android completes an update of RoadDeck, an unlocked and interactive Android 5–9 device attempts one relaunch if RoadDeck is default Home **or** Startup assist is enabled. This does not try to wake a sleeping device. Android 10+ and OEM launch restrictions may prevent automatic opening. Press Home or open the app manually if necessary.
4. Settings → Device information shows the OS API, resolved Home and last boot/update result. Retain the OEM launcher; physical Home routing and ACC sleep behavior depend on firmware.

Updates are checked on demand against stable GitHub releases. The updater validates HTTPS hosts, exact release asset name/URL, size, SHA-256, package name, version and matching app signature. Installation remains user-approved. Do not use CI debug APKs for upgrades: they have an independent signer. The v0.5 release is non-debuggable but retains the existing development signing certificate for installed-user compatibility.

## Weather and display

System time/date and 12/24-hour preference are used automatically. Select a manual city or grant one optional approximate location request. Weather by [Open-Meteo](https://open-meteo.com/) is retrieved via HTTPS and cached. Automatic refresh attempts are limited to every 30 minutes while RoadDeck is active. Stale data is indicated. Auto theme uses sunrise/sunset when available or local 06:00–18:00 fallback. Free public weather API access is for non-commercial use subject to its [terms](https://open-meteo.com/en/terms). See [credits](CREDITS.md) for attribution and service licenses.

Normal brightness follows Android display settings. Screensaver uses a black background with adjustable window-level brightness (day default 45%, night default 12%). Preview returns to the Screensaver submenu; normal screensaver exits to Home. Tap or press Back to exit. Swipe the edge for the native notification shade; System bars → Always visible is the OEM fallback. No custom notification panel.

Wi-Fi/Bluetooth direct toggles depend on Android version and privileges; restricted devices use Android's settings screens. Location opens Android location settings. Mute operates the Android media stream and may not control an OEM radio amplifier.

## Lightweight design and compatibility

- Native Java and Android platform views, original vector icon, no third-party runtime dependencies or native CPU-specific libraries.
- Minimum API 21 (Android 5.0); target API 34; compile SDK 35. Intended for landscape ARMv7/ARM64 or other Android-supported architectures. A real OS API matters more than the vendor's marketed Android version.
- Foreground-only dashboard timer (aligned to minute boundary), event-driven native media controls, app drawer on demand, no album art decoding, minimal preferences and cache.
- No new RAM diagnostics, background polling service, wake locks, CAN/OBD integration or embedded browser.
- **16 MB observed** for RoadDeck as a cached background process in Android Settings on the physical stereo (30 December 2026). The owner previously reported about 18 MB. This single reading is below the 20 MB design target, but is not a measurement of foreground usage, peak RAM or a guaranteed maximum. APK download size does not measure RAM. [View the Android RAM evidence](docs/device-photos/v05-ram-cached.webp).

## Build from source

Install Android Studio or JDK 17/21, Gradle 8.9, Android SDK Platform 35 and suitable Build Tools. Open this repository folder (containing `settings.gradle`), or run:

```bash
bash tests/run-checks.sh
gradle :app:assembleDebug
```

The CI build produces an independently signed debug artifact. The distributed v0.5 APK is built with Android SDK AAPT2, Java 8-compatible compilation, D8 release DEX conversion and the existing private signing key. The key is not committed. For personal builds, signing with your own certificate requires uninstalling an existing differently signed copy before installation.

## Known issues & verification

The owner tested earlier v0.1–v0.4 versions on an AC8227L stereo. v0.5 passed 102 logic assertions, source/manifest checks, Android compilation and APK signing/verification. Owner-provided v0.5 photos now verify light/dark dashboard rendering, a custom header, the screensaver, the More app drawer and a 16 MB cached-process reading on the real head unit. Live music playback, permissions, shortcut actions, automatic theme switching, ACC/full-boot Home routing, update relaunch and foreground RAM still require explicit functional measurements. OEM firmware, notification access and external media APIs determine the reliability of integration. Screensaver timing and window-level brightness can vary on vendor firmware. Use video, browser, settings and app selection while safely parked.

[Detailed verification and on-device checklist](docs/TEST-REPORT.md) · [Report an issue](https://github.com/Stinger0512/DriveLite/issues)

## Credits, licenses & privacy

**Copyright © 2026 Shivansh Singh.** RoadDeck's original software is under the [MIT License](LICENSE), also included inside the APK.

Thanks to MetrolistGroup, TeamNewPipe, Google Maps / Google LLC, Via Browser / Tu Yafeng, Open Headunit / André Rinas and the original headunit contributors, Open-Meteo, GeoNames, Android and the respective OEM music player developers. These apps and services are independent and retain their own terms and licenses.

- [Complete credits and upstream license links](CREDITS.md)
- [Privacy policy](PRIVACY.md)
- [Changelog](CHANGELOG.md)

RoadDeck is independent and is not affiliated with or endorsed by Tata Motors or the listed projects.
