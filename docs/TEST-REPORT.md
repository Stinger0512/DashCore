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

## Pending physical hardware verification

Owner has tested earlier RoadDeck versions on the Tata Punch head unit. No v0.5 Android emulator or physical stereo was attached to this build environment. Stable release classification is the requested distribution channel; it is not a claim of universal hardware validation.

1. Park safely. Update from v0.4 through Settings → Software update and approve Android installer. Do not uninstall. Check app relaunch after update; if firmware blocks it, press Home. Verify Settings → Default Home app and Device information. On API 21–28, enable Startup assist if desired.
2. Edit car name (e.g., HONDA CITY), restart and verify persistence, default reset and no overlap with three toggles.
3. Open Settings → Screensaver; adjust delay, day/night brightness and preview. Verify preview returns to submenu and normal idle screensaver exits to Home. Normal launcher brightness should follow Android display setting.
4. Long-press Music → Offline → select built-in Music app or another installed local player. Play a USB/local track. Return Home, test Play/Pause/Next/Previous. Restart stereo; tap Play once and check chosen player opens/resumes if its session supports it. Toggle back to Metrolist and repeat. No boot autoplay expected.
5. Test optional music controls access and denied/revoked access.
6. Confirm maps, videos, browser, Android Auto, More, weather, and system bars still work.
7. Test physical Home after short ACC sleep and full boot; record actual API and Home result if factory launcher takes over.
8. Test RAM using Android Running services/cached processes or `adb shell dumpsys meminfo com.drivelite.launcher`; report foreground PSS separately from cached. Target ~20 MB, no guaranteed maximum.

GitHub CI builds an independent debug APK; only the same-key signed release APK supports updates from the existing installation.
