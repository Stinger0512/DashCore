# RoadDeck v0.5 – Verification report

## Completed in the build environment

- 15 Android Java source files parsed.
- 102 plain JVM assertions passed, covering existing weather/time/theme logic, car-name normalization, source selection, stale-player rejection, update-asset policy and legacy post-update/boot launch gates.
- XML/manifest checks passed: default HOME and LAUNCHER filters, version 5, package name, three quick toggles, compact settings, permission boundaries, package-replaced receiver, native media handoff, stable release validation and identical MIT license in repository and APK assets.
- AAPT2 link against Android SDK 35, Java compilation, D8 release DEX (min API 21), ZIP alignment and signing succeeded.
- APK label RoadDeck, version name 0.5, version code 5, min SDK 21, target SDK 34; non-debuggable, with a compressed DEX, no native libraries or runtime dependencies.
- APK v1 and v2 signatures valid, including verification for API 21–27. Certificate SHA-256 matches all previous releases: `76c8f3ce8f52551443e35955dac118677b698bbd2fa0dc9127bbb18ff38c8f5c`.
- APK size: 70,197 bytes (68.55 KiB). SHA-256: `77492ea8994e80f48aeaa69ce14d912cc587cf14adc0688d58b966189f5643ff`.
- Versioned APK, permanent download and old-version compatibility alias are byte-for-byte identical. Historical APK checksums passed.
- Release APK is smaller than v0.4 (139,765 bytes), largely owing to release DEX conversion and compression; not a measure of runtime memory.

## Physical hardware verification — 30 December 2026

**Status: partial real-device verification.** The owner supplied five original photos from the v0.5 test session. Installation/version is reported by the owner; the photos do not separately show the app's version number. No Android emulator or physical stereo is directly attached to the build environment.

| Test device | Owner-reported configuration |
|---|---|
| Vehicle | Tata Punch |
| Head unit | AC8227L / 8227L_demo |
| CPU | ARMv7 |
| RAM / storage | 4 GB / 32 GB as displayed by the device |
| OS | Vendor displays Android 12; actual OS API remains unconfirmed |
| Test date | 30 December 2026 |

### Photo evidence

| Observation | Result | Evidence |
|---|---|---|
| Light dashboard rendering | Observed | [Light mode](device-photos/v05-light.webp) |
| Dark dashboard rendering | Observed | [Dark mode](device-photos/v05-dark.webp) |
| Custom header | “HELLO PASSENGERS” visible; editing/persistence not independently tested | [Dashboard](device-photos/v05-dark.webp) |
| Clock, date and weather display | Visible, with city, 12°C, weather condition and Open-Meteo attribution; live refresh not established | [Dashboard](device-photos/v05-light.webp) |
| Music card, mute and quick toggles | UI visible in both themes; playback and toggle behavior not established. Music card says “Enable music access” | [Dashboard](device-photos/v05-dark.webp) |
| Screensaver rendering | Large clock, date, weather and attribution visible; automatic activation/brightness behavior not established | [Screensaver](device-photos/v05-screensaver.webp) |
| More drawer | Two-column installed app list visible, including OEM File Manager; app launches and USB browsing not established | [More](device-photos/v05-more.webp) |
| Cached background RAM | **16 MB** displayed by Android Settings | [RAM observation](device-photos/v05-ram-cached.webp) |

### RAM observation

![Android Running services showing RoadDeck as a 16 MB cached background process](device-photos/v05-ram-cached.webp)

Android Settings → Running services → cached processes displays RoadDeck at **16 MB** at approximately 8:13 PM. The owner previously reported approximately 18 MB for an earlier build. Both observations are below the 20 MB design target; the newer snapshot is 2 MB lower. These are individual cached-process observations, not a controlled before/after benchmark. Foreground proportional set size (PSS), steady-state memory, peak usage and the external apps' own memory use are not established. The 20 MB goal is not a guaranteed maximum.

The five photographs are supplied by the owner, not generated previews. The release remains stable as requested; its distribution classification does not imply that all hardware-specific behavior has been verified.

## Remaining functional verification

1. Park safely. Update from v0.4 through Settings → Software update and approve Android installer. Do not uninstall. Check app relaunch after update; if firmware blocks it, press Home. Verify Settings → Default Home app and Device information. On API 21–28, enable Startup assist if desired.
2. Edit car name (e.g., HONDA CITY), restart and verify persistence, default reset and no overlap with three toggles.
3. Open Settings → Screensaver; adjust delay, day/night brightness and preview. Verify preview returns to submenu and normal idle screensaver exits to Home. Normal launcher brightness should follow Android display setting.
4. Long-press Music → Offline → select built-in Music app or another installed local player. Play a USB/local track. Return Home, test Play/Pause/Next/Previous. Restart stereo; tap Play once and check chosen player opens/resumes if its session supports it. Toggle back to Metrolist and repeat. No boot autoplay expected.
5. Test optional music controls access and denied/revoked access.
6. Confirm maps, videos, browser, Android Auto, More, weather, and system bars still work.
7. Test physical Home after short ACC sleep and full boot; record actual API and Home result if factory launcher takes over.
8. Measure foreground PSS with `adb shell dumpsys meminfo com.drivelite.launcher` while the launcher is visible, then repeat after opening More and using Settings. Record multiple samples and separate foreground from the documented 16 MB cached reading. Target ~20 MB, no guaranteed maximum.

GitHub CI builds an independent debug APK; only the same-key signed release APK supports updates from the existing installation.
