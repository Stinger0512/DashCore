# DashCore v0.6.1 — Offline playback compatibility preview
**Status:** Signed test build, not yet a stable release · 1 January 2027

## Owner-reported physical results on v0.6
- Vehicle: Tata Punch; aftermarket 8227L head unit, ARMv7, 4 GB reported RAM, 32 GB storage. Exact Android API level unconfirmed.
- Metrolist (Online) controls work.
- Offline Music shortcut opens the selected preinstalled music player.
- Offline dashboard Play/Pause incorrectly presents the Enable music access dialog even while DashCore's notification access is enabled.

## Patch
- Separate permission authorization from notification-listener connection and active media-session availability.
- API 27+ authorization check with exact legacy enabled-component setting fallback; guarded API 24+ reconnection, no new service or timer.
- Enumerate Android media sessions without requiring the notification listener callback; use fresh snapshots on user taps; keep the established Online resume flow.
- If the selected local player's standard media session does not expose controls, try its own exported Android media-button endpoint. Commands are targeted only to the chosen app; no global keys or guessed vendor broadcasts. Without a public endpoint, open the player on Play or advise using its controls. Never claim that a sent command proves playback.
- Bluetooth calling remains managed by the head unit; no new calling or contact permissions.

## Local verification
- 18 Android source files parsed; 176 logic assertions and 3 XML/static checks passed.
- Compiled against SDK 35 with Java 8 source/target; D8, zipalign, APK v1/v2 signature and badging verified.
- Package com.drivelite.launcher, version name 0.6.1, version code 8, min SDK 21, target SDK 34. Existing signing certificate SHA-256 matches v0.6.
- APK size: 82,461 bytes (80.53 KiB). SHA-256: f7463bcc9dae40392f45a81bb7e3046f226db6e8f9d48c68084195ef3634433d.
- Manifest unchanged; no additional permissions, services, runtime libraries or bundled third-party APKs. Actual RAM is not measured for this preview.

## Physical verification pending
While parked, install the signed preview over v0.6 without uninstalling. Test both modes, switching while playing, offline play/pause/next/previous and displayed song details with existing access enabled. Check behavior if the chosen OEM player exposes no public control interface. Verify Metrolist, sleep/restart and Bluetooth incoming-call handling; measure foreground and cached RAM. Publish stable only after confirmation.
