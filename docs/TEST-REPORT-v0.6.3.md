# DashCore v0.6.3 — stable release verification

Released 2027-01-01. Stable successor to v0.6 and v0.6.2-test (versionCode 9); v0.6.3 uses versionCode 10 so existing testers can update in place.

## Owner verification

The owner of the AC8227L/Jancar stereo reported that the v0.6.2 offline music fix now works. Earlier feedback showed online Metrolist controls worked, while the factory player previously played without dashboard metadata/controls. The exact factory player `com.jancar.music` was identified by the owner. The stable build retains that tested compatibility path. This is a user report of the earlier test, not a physical test of all new v0.6.3 features.

## Changes
- Includes v0.6.1 notification-access fix and targeted offline fallback, v0.6.2 Jancar media-only integration.
- Automatic choice of standard sessions or supported Jancar media service while on Home.
- On-demand compatibility check for selected offline player's advertised metadata, playback state and transport flags. No indefinite permission popup for unsupported Jancar players; ordinary third-party players have a clear fallback.
- Optional Vanilla Music in Essential apps, exact official F-Droid 1.3.2 pinned download (not bundled). Installed entry explicitly selects it only when tapped.
- Switching to a different offline player preserves the previous package for source handoff and clears old Jancar observations.
- No new permissions, runtime dependencies or persistent services. No new diagnostic polling or firmware modification.

## Source, package and signing verification

| Check | Result |
|---|---|
| Java syntax | PASS — 21 Android source files |
| Logic assertions | PASS — 241 |
| XML/static checks | PASS — 3 XML files and security/behavior assertions |
| Android compile, DEX, zipalign | PASS |
| APK v1 and v2 signature | PASS — existing project signing certificate |
| Permissions vs v0.6.2 | Unchanged |
| Package ID | com.drivelite.launcher |
| Version | 0.6.3 (10), min API 21 / target API 34 |
| Signed APK size | 90,653 bytes (88.53 KiB) |
| SHA-256 | `fc29c12a3d99feceeda78ab16f41d7b6cce2e27971968b5419cc2426337bd650` |

The canonical APK and two historical naming aliases are byte-identical; the existing test signing certificate is retained for in-place updates. The signing key is not committed. The release workflow checks all aliases, runs the source checks and verifies the pinned Vanilla Music artifact before publishing.

## What still needs real-device verification
- Install v0.6.3 over v0.6.2-test or v0.6; confirm preferences and Home role remain.
- Check Jancar song metadata and play/pause/skip again; test switching between online and offline sources.
- Download Vanilla Music from Essential apps, approve installation, select it explicitly, grant its media permission, start local music and return Home. Verify displayed status and controls, including USB media if applicable.
- Try a player not exposing a MediaSession; check the fallback and permission guidance.
- Test incoming Bluetooth call, suspend/resume, screensaver and home relaunch while parked.
- Measure foreground and cached RAM. Prior v0.5 cached reading was 16 MB; v0.6.3 memory has not been measured. The 20 MB target is not a certified maximum.

[Music compatibility guide](MUSIC-COMPATIBILITY.md) · [Credits](../CREDITS.md) · [Prior Jancar test release](https://github.com/Stinger0512/DashCore/releases/tag/v0.6.2-test)
