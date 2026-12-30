# DriveLite v0.3 — test report

## Verified in the build environment

- Java 8 syntax parsing: 11 Android source files.
- 67 JVM assertions: existing clock/date/weather/theme/volume/update rules, v0.3 release eligibility, media-shortcut defaults/migration and media-session preference policy.
- XML, permissions, launcher filters, version, fullscreen, drawer, native media listener and scoped-resume source checks.
- Official Android SDK 35 AAPT2 resource linking, Java compilation, D8 (min API 21), APK alignment and signature verification passed.
- v0.2 and v0.3 signing certificate SHA-256 values match: `76c8f3ce8f52551443e35955dac118677b698bbd2fa0dc9127bbb18ff38c8f5c`.
- Package `com.drivelite.launcher`, version 0.3, code 3, min SDK 21, target SDK 34.
- APK size: 131,573 bytes (129 KiB); SHA-256: `b92112afb5125b345d7fefccaed21a3ee65948e57929065c3c1a3a1c1cf3b956`.
- No native libraries, embedded images, third-party dependencies, boot receiver, automated update service or new privileged permissions. The permanent download and versioned APK are byte-for-byte identical.

## On-device checklist (not yet verified for v0.3)

The owner confirmed v0.2 runs on the AC8227L stereo, with a persistent OEM bar, duplicate drawer rows and music metadata delay. v0.3 implements changes in response. System bar auto-hide behavior, cold player resume, callback timing and the app installer depend on the firmware and exact installed media player. No emulator or physical unit is attached to this build environment.

1. From installed v0.2, choose Settings → Software update → Download & install. Confirm Android's install permission and installer prompts. Do not uninstall.
2. Verify v0.3 in Device information/Software update, check that existing weather, theme, hidden apps and other settings survived.
3. Swipe from the screen edge; confirm the native bar appears temporarily and auto-hides. If OEM firmware interferes, Settings → System bars → Always visible.
4. More shows installed apps only; File Manager is a normal app. Hidden apps management is in Settings.
5. Music opens Metrolist and Videos opens NewPipe. Play a song, return to Home, test Play/Pause and Next/Previous, and observe icon/metadata reaction.
6. Cold-start, press Play from Home and observe whether Metrolist restores its queue. If it cannot, DriveLite should open the player. No playback is started merely by booting.
7. Open Software update in v0.3; verify the progress dialog and up-to-date result. The distinct progress popup is a v0.3 feature, not present in the installed v0.2.
8. Check real memory and CPU usage on the head unit. No numeric RAM or latency claim is made.

Use the released signed APK for upgrades; CI debug artifacts have a different signer.
