# RoadDeck v0.4 — test report

## Verified in the build environment

- Java 8 syntax parsing: 15 Android source files.
- 80 JVM assertions, including legacy boot opt-in gates, queue-ready handoff policy, and v0.3 updater compatibility.
- Manifest, version, Home/Launcher filters, permissions including scoped BOOT_COMPLETED, brand/header, exactly three quick controls, fullscreen, drawer, media callbacks, bounded handoff and updater source checks.
- Android SDK 35 AAPT2 resource linking, Java compilation, D8 (min API 21), APK alignment and v1/v2 signature verification passed, including API 21–27.
- Same signing certificate as v0.3: `76c8f3ce8f52551443e35955dac118677b698bbd2fa0dc9127bbb18ff38c8f5c`.
- Package `com.drivelite.launcher`, label RoadDeck, version 0.4, code 4, minimum API 21, target API 34.
- APK size: 139,765 bytes (136 KiB); SHA-256 `d4744df98a97f08be4e314c46cdabffb27849997685cc35476a9bfaa5c2b236f`.
- Versioned and permanent download match byte-for-byte; historical checksums pass. No third-party dependencies, native libraries, bitmap assets in the APK, continuous boot watcher, automatic boot music or wake lock. Icon is an Android vector drawable.

## Hardware verification pending

Owner confirmed v0.3 runs on Tata Punch's AC8227L unit, but physical Home sometimes routes to the factory launcher after restart. On cold start, Metrolist's saved song is ready after opening its UI and requires Play. v0.4 responds to those observations, but the exact runtime API and OEM Home routing are unconfirmed. No physical device or emulator was used here.

1. Park the vehicle. From v0.3 use Settings → Software update → Download & install, with Android's install confirmation. Retain settings; do not uninstall.
2. Verify RoadDeck label/icon, TATA PUNCH above clock and only three quick toggles.
3. Select RoadDeck at Settings → Default Home app. Verify Selected; open another app and press physical Home. Test short ACC sleep and long off/cold boot. If it fails, open RoadDeck manually and capture Device information (runtime API, resolved Home, uptime, last boot event).
4. On API 21–28, optionally enable Startup assist and repeat a true boot. It does not wake a locked/sleeping screen, watch ACC events or override an OEM hard-coded Home button. Switch it off if undesired.
5. Enable music-controls access, select Metrolist as Preferred Music Player and play a song. After restart, press Play once on RoadDeck. If no session exists, Metrolist should open; the short handoff waits for a title/queue and supported Play. If it doesn't play, note the player UI/state. No queue reconstruction or automatic boot music. Test Play/Pause/Next/Previous when session active, and verify Mute.
6. Check software update, weather, screensaver/theme, More and existing app shortcuts. Measure RAM/CPU on hardware: source checks and APK size alone cannot establish memory use.
7. If the OEM overrides default Home, retain the factory launcher, use its own Home preference if available, and report diagnostics before further changes.

Use the same-key signed GitHub APK for upgrades, not the independent CI debug build.
