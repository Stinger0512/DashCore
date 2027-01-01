# DashCore v0.6.2 — Jancar Music Compatibility Test

**Experimental pre-release; not the stable update.** The stable v0.6 release remains unchanged.

## Why this test exists

The tester's 8227L/Jancar car head unit uses the built-in offline player `com.jancar.music`. In the owner's v0.6.1 test, pressing Play opened the factory player and started audio, but returning to DashCore did not show its song metadata or allow reliable transport control. Online Metrolist worked. The provided photos showed the active factory player, no corresponding standard media notification, and the exact installed package name.

## Changes

- When Offline is explicitly selected with `com.jancar.music`, use a standard Android media session when available, otherwise try the installed Jancar exported media-service interface.
- Receive title, artist and actual playback state via callbacks. Ignore artwork and repeated progress-only updates.
- Route Play/Pause, Previous and Next only when the service confirms the active source is local audio. No vendor-global toggle or command to radio, calls, or other sources. No automatic playback on boot.
- If the interface is absent, incompatible or inaccessible, retain the factory player opening fallback; no repeated notification-access dialog for this specific player.
- Bind while DashCore home is visible and the Jancar player is selected. Release the connection when leaving home or switching sources. Reuse the existing worker, without additional polling, permanent service, native library, or permission. Existing standard media session path and online source remain.
- Credit public protocol references in [CREDITS.md](../CREDITS.md).

## Build verification

| Item | Result |
|---|---|
| Java syntax | PASS — 20 Android source files |
| Logic assertions | PASS — 210 |
| XML and static checks | PASS |
| APK compile, dex, zipalign | PASS |
| APK v1/v2 signing verification | PASS; same existing project test signing certificate |
| Permissions compared to v0.6.1 | Unchanged |
| Application ID | com.drivelite.launcher |
| Version | 0.6.2 (versionCode 9) |
| Android compatibility declared | min SDK 21, target SDK 34 |
| APK size | 86,557 bytes (84.53 KiB) |
| SHA-256 | `7e072fe87d235b31fe79b7b2fdddfc27f820b50211da22ba1b44471cfd997421` |

These are source, build and packaging checks, not execution on the owner's stereo. The older private vendor interface may differ between firmware releases or require permissions unavailable to third-party apps. No runtime RAM measurement, vehicle-call behavior, or physical verification of the new bridge has yet been performed. Do not infer physical compatibility from the unit tests.

## Physical test checklist (parked vehicle)

1. Install the test APK over the existing DashCore build without uninstalling it. Confirm v0.6.2 in Settings.
2. Choose Offline and the built-in Music player (`com.jancar.music`). Start a local song in that player once; return to DashCore using Home.
3. Confirm the title, artist and real play/pause indicator appear. Try Pause, Play, Next and Previous without opening the player.
4. Switch to Online and check Metrolist. Verify offline playback stops when changing source; verify no unrelated audio source responds.
5. Check cold restart and suspend/resume, plus an incoming Bluetooth call while parked. Confirm navigation and factory call UI remain normal.
6. Check cached/foreground memory via Android system settings or ADB, and send results. The existing low-memory design remains, but the RAM target is not certified for this build.

If the vendor bridge is unavailable, the Music shortcut remains usable. Report the exact displayed status and observed behavior. The stable in-app update channel does not promote this test.
