# DashCore v0.5.1 — Repository Migration Patch

**Developer:** Shivansh Singh · **License:** MIT  
**Stable patch release — 1 January 2027**

DashCore is the new name of RoadDeck (originally DriveLite). This patch prepares the existing repository for a later rename; it is not a feature update.

- App label and visible branding are now DashCore, with a minimal D monogram in the existing vector icon style.
- Update checker supports the exact DriveLite and future DashCore GitHub repository paths. The new address is preferred; the legacy address is used if the request fails.
- Existing dashboard layout, preferences, Android package ID, external-app mappings, permissions and signing certificate are unchanged. No new background service, feature, dependency or RAM diagnostic.
- All three release APK names contain identical bytes. The RoadDeck and DriveLite aliases are for older installed updaters.

## Installation

While parked, open RoadDeck v0.5 → Settings → Software update → approve the update and installation. Install over the existing app; **do not uninstall**. Android will show the name DashCore after the patch is installed. If OEM firmware prevents automatic relaunch, press Home or open DashCore manually.

- Primary: `DashCore-v0.5.1.apk`
- Compatibility: `RoadDeck-v0.5.1.apk` and `DriveLite-v0.5.1-test.apk`

**APK:** 70,173 bytes (68.53 KiB); version code 6; package `com.drivelite.launcher`.  
**SHA-256:** `624541a19260b3c99bdf3ea727e68e922c4eb22dfadcc6822656d2f1a88bf89e`.

## Verification

Passed 133 JVM assertions, Android source and manifest checks, SDK compilation, release DEX, APK alignment and v1/v2 signatures. The unmodified v0.5 update policy accepts both legacy-named aliases, the version is higher, and the signing certificate matches v0.5. The previous build observed 16 MB cached background RAM on the owner's stereo; patch foreground or cached RAM has not been physically measured.

**Do not rename the repository yet.** Physical v0.5 → v0.5.1 installation and saved settings require owner confirmation first. The rename and post-rename live update check are separate steps.

[Patch notes and migration checklist](https://github.com/Stinger0512/DriveLite/blob/main/docs/PATCH-NOTES-v0.5.1.md) · [Verification report](https://github.com/Stinger0512/DriveLite/blob/main/docs/TEST-REPORT-v0.5.1.md)
