# DashCore

<img src="docs/previews/dashcore-icon.svg" width="96" alt="DashCore icon">

**A lightweight, native Android car launcher.**  
By **Shivansh Singh** · [MIT License](LICENSE) · v0.6 stable release

DashCore (formerly RoadDeck and DriveLite) is designed around a simple landscape dashboard for aftermarket Android head units, including the AC8227L / 8227L_demo family. No embedded browser, music streaming engine, navigation SDK, ads, analytics, or heavy animation engine.

## Download

**[Download DashCore v0.6 APK](https://github.com/Stinger0512/DashCore/releases/download/v0.6/DashCore-v0.6.apk)** · **76.55 KiB** (78,389 bytes)

[Latest release](https://github.com/Stinger0512/DashCore/releases/latest) · [Release history](https://github.com/Stinger0512/DashCore/releases) · [Checksums](downloads/SHA256SUMS) · [v0.6 verification](docs/TEST-REPORT-v0.6.md)

From DashCore v0.5.1, use Settings → Software update. From RoadDeck v0.5 or older, use the official signed APK above if the legacy in-app update check no longer works after the repository rename. Install over the existing app; no uninstall or data reset is required. The permanent [direct download](https://github.com/Stinger0512/DashCore/raw/refs/heads/main/downloads/DriveLite-latest.apk) is identical to the signed v0.6 release. The names `RoadDeck-v0.6.apk` and `DriveLite-v0.6-test.apk` are byte-identical compatibility aliases for earlier update clients; v0.6 is a stable release, not a test build.

## v0.6 — music source and essential apps

Stable release approved on 1 January 2027. Existing v0.5.1 release remains available in release history.

- Use the **Online / Offline** buttons in the home music card to select Metrolist or the remembered local player. First-time Offline opens the existing player selector. The highlighted choice targets that player's media session; switching source pauses the previous selected player when supported and does not autoplay.
- Settings → **Essential apps** lists Open Headunit (Headunit Revived), NewPipe, Metrolist and Via Browser. Installed apps can be opened. Missing apps download directly from the official publishers, then Android asks for installation confirmation. GitHub APKs require a published SHA-256, exact stable asset name, expected signed package and compatible ABI; Via uses its official global HTTPS APK without an independently published SHA-256. No APK is bundled; downloads are on demand and cancel when leaving the page.
- No extra permission, background service or runtime dependency. Same application ID and signing certificate; 78,389 bytes (76.55 KiB). Real-device testing of the new UI and installer is pending.

[v0.6 build verification](docs/TEST-REPORT-v0.6.md) · [Release notes](docs/RELEASE-NOTES.md)

## v0.5.1 migration patch

- App branding is now **DashCore**; the same compact vector icon uses a D monogram.
- The updater supports both the canonical DashCore repository and the legacy DriveLite address, with exact asset, checksum, package and signer validation.
- Existing dashboard, features, preferences, package ID and signing certificate are retained. No new runtime libraries, permissions, background services or RAM diagnostics.
- [Patch notes and staged migration checklist](docs/PATCH-NOTES-v0.5.1.md) · [Patch verification](docs/TEST-REPORT-v0.5.1.md).

**Repository migration completed on 1 January 2027.** After the owner reported installing v0.5.1 and confirmed it works, the existing repository was renamed from `Stinger0512/DriveLite` to `Stinger0512/DashCore`. The repository ID and release assets are unchanged; the old API paths return permanent redirects. Older APKs that miss this migration may require a manual same-signer update. The owner confirmed that the post-rename in-app update check worked on the physical stereo.

## Dashboard

Day/night themes, large system clock and date, cached weather, native media controls, mute, Android Auto and six primary shortcuts. The car label can be edited or reset under Settings → Car name. Default: TATA PUNCH. Only Wi-Fi, Bluetooth and Location remain as the upper-right quick controls.

### Interface previews

Clean, screen-only previews recreated from the v0.5 layout and the owner's real-device photos. The migration patch retains this layout. The original hardware photographs are retained separately in the [physical verification report](docs/TEST-REPORT.md).

| Light mode | Dark mode |
|---|---|
| ![RoadDeck v0.5 light dashboard](docs/previews/v05-home-light.png) | ![RoadDeck v0.5 dark dashboard](docs/previews/v05-home-dark.png) |

| Screensaver | More (installed apps) |
|---|---|
| ![RoadDeck v0.5 night screensaver](docs/previews/v05-screensaver.png) | ![RoadDeck v0.5 installed apps drawer](docs/previews/v05-more.png) |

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

Tap **Online / Offline** in the Home music card, long-press **Music**, or open Settings → Music player to choose a source. On first offline selection, pick the installed local player (for example, the stereo's Music app). The selected source is remembered; tap Music to open it. USB and internal music files are accessed by that external player, not by DashCore. Changing offline player is available within the same selector. No other app is bundled or installed automatically.

Enable optional Music controls access in this selector to use Home's playback controls and song details. Before an explicit Home source choice, a playing media session takes priority. After selecting Online or Offline, the music card targets the selected player's session rather than an unrelated session. If a cold session is absent, the player opens and DashCore waits briefly (up to 12 seconds) for its restored queue/title and supported Play action before sending one Play command. Since DashCore cannot rebuild another app's queue, some OEM players require pressing Play within their own interface. No autoplay at boot.

## Startup and software updates

1. While parked, open DashCore and select it under Settings → Default Home app.
2. On compatible Android 5–9 devices only, optional Startup assist attempts to open DashCore once at full boot if the factory launcher is selected. It is off by default.
3. When Android completes an update of DashCore, an unlocked and interactive Android 5–9 device attempts one relaunch if DashCore is default Home **or** Startup assist is enabled. This does not try to wake a sleeping device. Android 10+ and OEM launch restrictions may prevent automatic opening. Press Home or open the app manually if necessary.
4. Settings → Device information shows the OS API, resolved Home and last boot/update result. Retain the OEM launcher; physical Home routing and ACC sleep behavior depend on firmware.

Updates are checked on demand against stable GitHub releases, preferring the canonical DashCore repository address with the legacy DriveLite address as a fallback on request failure. The updater validates HTTPS hosts, exact release asset name/URL, size, SHA-256, package name, version and matching app signature. Installation remains user-approved. Do not use CI debug APKs for upgrades: they have an independent signer. The v0.6 release is non-debuggable but retains the existing development signing certificate for installed-user compatibility.

## Weather and display

System time/date and 12/24-hour preference are used automatically. Select a manual city or grant one optional approximate location request. Weather by [Open-Meteo](https://open-meteo.com/) is retrieved via HTTPS and cached. Automatic refresh attempts are limited to every 30 minutes while DashCore is active. Stale data is indicated. Auto theme uses sunrise/sunset when available or local 06:00–18:00 fallback. Free public weather API access is for non-commercial use subject to its [terms](https://open-meteo.com/en/terms). See [credits](CREDITS.md) for attribution and service licenses.

Normal brightness follows Android display settings. Screensaver uses a black background with adjustable window-level brightness (day default 45%, night default 12%). Preview returns to the Screensaver submenu; normal screensaver exits to Home. Tap or press Back to exit. Swipe the edge for the native notification shade; System bars → Always visible is the OEM fallback. No custom notification panel.

Wi-Fi/Bluetooth direct toggles depend on Android version and privileges; restricted devices use Android's settings screens. Location opens Android location settings. Mute operates the Android media stream and may not control an OEM radio amplifier.

## Lightweight design and compatibility

- Native Java and Android platform views, original vector icon, no third-party runtime dependencies or native CPU-specific libraries.
- Minimum API 21 (Android 5.0); target API 34; compile SDK 35. Intended for landscape ARMv7/ARM64 or other Android-supported architectures. A real OS API matters more than the vendor's marketed Android version.
- Foreground-only dashboard timer (aligned to minute boundary), event-driven native media controls, app drawer on demand, no album art decoding, minimal preferences and cache.
- No new RAM diagnostics, background polling service, wake locks, CAN/OBD integration or embedded browser.
- **16 MB observed** for RoadDeck v0.5 as a cached background process in Android Settings on the physical stereo (30 December 2026). The owner previously reported about 18 MB. This single reading is below the 20 MB design target, but is not a measurement of foreground usage, peak RAM or a guaranteed maximum. v0.5.1 and v0.6 RAM are not yet physically measured. APK download size does not measure RAM. [View the Android RAM evidence](docs/device-photos/v05-ram-cached.webp).

## Build from source

Install Android Studio or JDK 17/21, Gradle 8.9, Android SDK Platform 35 and suitable Build Tools. Open this repository folder (containing `settings.gradle`), or run:

```bash
bash tests/run-checks.sh
gradle :app:assembleDebug
```

The CI build produces an independently signed debug artifact. The distributed v0.6 APK is built with Android SDK AAPT2, Java 8-compatible compilation, D8 release DEX conversion and the existing private signing key. The key is not committed. For personal builds, signing with your own certificate requires uninstalling an existing differently signed copy before installation.

## Known issues & verification

The owner tested earlier v0.1–v0.4 versions on an AC8227L stereo. v0.5 passed 102 logic assertions; v0.5.1 passes 133 logic assertions, including both repository paths and migration fallback, and the unmodified v0.5 policy accepts the patch compatibility aliases. Both builds passed source/manifest checks, Android compilation and APK signing/verification. Owner-provided v0.5 photos verify light/dark dashboard rendering, a custom header, the screensaver, the More app drawer and a 16 MB cached-process reading on the real head unit. The owner reported successfully updating to v0.5.1 and that the launcher works on the physical stereo. The repository rename and the owner's post-rename v0.5.1 in-app update check are verified. v0.6 passed 160 logic assertions, source/manifest checks, Android compile and signing verification. The unmodified installed v0.5.1 update policy recognizes v0.6's exact canonical asset and both compatibility aliases. Physical installation, the added music source controls and Essential apps download/installer flow, retained settings, ACC/full-boot Home routing, update relaunch and foreground RAM remain pending for v0.6. OEM firmware, notification access and external media APIs determine the reliability of integration. Screensaver timing and window-level brightness can vary on vendor firmware. Use video, browser, settings and app selection while safely parked.

[v0.6 verification](docs/TEST-REPORT-v0.6.md) · [v0.5.1 patch verification](docs/TEST-REPORT-v0.5.1.md) · [Historical v0.5 physical verification](docs/TEST-REPORT.md) · [Report an issue](https://github.com/Stinger0512/DashCore/issues)

## Credits, licenses & privacy

**Copyright © 2026 Shivansh Singh.** DashCore's original software is under the [MIT License](LICENSE), also included inside the APK.

Thanks to MetrolistGroup, TeamNewPipe, Google Maps / Google LLC, Via Browser / Tu Yafeng, Open Headunit / André Rinas and the original headunit contributors, Open-Meteo, GeoNames, Android and the respective OEM music player developers. These apps and services are independent and retain their own terms and licenses.

- [Complete credits and upstream license links](CREDITS.md)
- [Privacy policy](PRIVACY.md)
- [Changelog](CHANGELOG.md)

DashCore is an independent Android car launcher and is not affiliated with or endorsed by Tata Motors, unrelated similarly named projects, or the listed upstream projects.
