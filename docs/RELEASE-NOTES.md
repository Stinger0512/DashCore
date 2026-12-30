# RoadDeck v0.5 — Stable release

**Developer:** Shivansh Singh · **License:** MIT

The first regular, non-prerelease RoadDeck release. This release changes the app's settings and media selection without replacing its familiar, minimal dashboard.

- Customizable car name (default: TATA PUNCH).
- A single Screensaver menu with activation delay, day/night brightness and preview.
- Normal launcher brightness follows Android; a single Brightness entry opens system display settings. Removed the old launcher-only brightness override.
- Music: tap to open the remembered selected source; hold to choose Metrolist (online) or a separately installed offline player. Home Play uses active sessions or the selected player, with a short user-initiated cold-resume handoff.
- One-shot update relaunch attempt after the app's own package is replaced on eligible Android 5–9 head units. No background watchdog and no boot autoplay. Modern Android and OEM firmware may block relaunch, and local players must expose compatible media controls.
- Removed the generic shortcut customization UI; retained previously saved non-music shortcut mappings to avoid breaking upgrades. Three quick toggles and existing dashboard layout remain.
- Lighter foreground status checks, compact vector UI, no new runtime libraries, RAM monitor, analytics or ads.
- MIT license, upstream credits, privacy policy, usage instructions and verification report.

**Install:** Use Settings → Software update from v0.4, or install the official `RoadDeck-v0.5.apk` over the existing copy. No uninstall required. The legacy-named APK is an identical compatibility alias solely for older updater versions. The stable APK is non-debuggable and retains the previous signing certificate for upgrades.

Verified: SDK compilation, 102 pure JVM logic checks, manifest/source checks, APK alignment, SHA-256 and v1/v2 signature verification. After release, owner-provided photos dated 30 December 2026 documented light/dark dashboard rendering, custom header, screensaver and More drawer on an AC8227L stereo. Android Settings showed RoadDeck at **16 MB cached background RAM** in one snapshot. Offline playback controls, hardware restart, post-update relaunch and foreground memory tests remain pending. The 20 MB RAM target is not a guaranteed or measured maximum. See the [updated physical verification report](TEST-REPORT.md).
