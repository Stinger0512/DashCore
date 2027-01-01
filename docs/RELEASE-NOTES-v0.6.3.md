# DashCore v0.6.3 — Stable music compatibility update

- Integrates the owner-confirmed Jancar factory music fix from v0.6.2-test.
- Standard Android media-session detection and clearer compatibility check for other offline players.
- Vanilla Music (3.54 MiB separate download, Android 8+) from Essential apps, with pinned F-Droid package verification and Android-confirmed installation.
- Existing UI, preferences, package/signing identity and Online/Offline controls retained. No new permissions, dependency, permanent service or bundled media player.
- In-place update from v0.6.2-test and earlier stable versions. Install the canonical DashCore APK; aliases are identical for older clients.

**Verification:** 241 logic assertions, source and manifest checks, APK compilation/alignment, same-signer verification. APK: **90,653 bytes (88.53 KiB)**; SHA-256: `fc29c12a3d99feceeda78ab16f41d7b6cce2e27971968b5419cc2426337bd650`.

The owner reported the preceding Jancar test worked. The new compatibility dialog, Vanilla Music install/control flow and RAM measurement remain pending on physical hardware. Factory player support varies by firmware; the launcher never claims compatibility from app names alone.

[Compatibility guide](https://github.com/Stinger0512/DashCore/blob/main/docs/MUSIC-COMPATIBILITY.md) · [Verification report](https://github.com/Stinger0512/DashCore/blob/main/docs/TEST-REPORT-v0.6.3.md) · [Credits](https://github.com/Stinger0512/DashCore/blob/main/CREDITS.md)
