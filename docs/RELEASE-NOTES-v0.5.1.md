# DashCore v0.5.1 — Repository Migration Patch

**Developer:** Shivansh Singh · **License:** MIT  
**Stable patch release — 1 January 2027**

DashCore is the new name of RoadDeck (originally DriveLite). This compatibility patch prepared the existing repository for its rename to DashCore; it is not a feature update.

- App label and visible branding are now DashCore, with a minimal D monogram in the existing vector icon style.
- Update checker supports the exact legacy DriveLite and canonical DashCore GitHub repository paths. The new address is preferred; the legacy address is used if the request fails.
- Existing dashboard layout, preferences, Android package ID, external-app mappings, permissions and signing certificate are unchanged. No new background service, feature, dependency or RAM diagnostic.
- All three release APK names contain identical bytes. The RoadDeck and DriveLite aliases are for older installed updaters.

## Installation

While parked, download the official compatible APK from the DashCore release if your older installed updater cannot resolve the legacy URL. Install over the existing app; **do not uninstall**. Android will show the name DashCore after the patch is installed. If OEM firmware prevents automatic relaunch, press Home or open DashCore manually.

- Primary: `DashCore-v0.5.1.apk`
- Compatibility: `RoadDeck-v0.5.1.apk` and `DriveLite-v0.5.1-test.apk`

**APK:** 70,173 bytes (68.53 KiB); version code 6; package `com.drivelite.launcher`.  
**SHA-256:** `624541a19260b3c99bdf3ea727e68e922c4eb22dfadcc6822656d2f1a88bf89e`.

## Verification

Passed 133 JVM assertions, Android source and manifest checks, SDK compilation, release DEX, APK alignment and v1/v2 signatures. The unmodified v0.5 update policy accepts both legacy-named aliases, the version is higher, and the signing certificate matches v0.5. The previous build observed 16 MB cached background RAM on the owner's stereo; patch foreground or cached RAM has not been physically measured.

**Migration completed on 1 January 2027.** The owner reported installing v0.5.1 successfully and confirmed normal operation. The existing repository was renamed to DashCore, preserving its original ID and stable release. New release API and asset metadata verified; the old API paths return permanent redirects. The installed app’s post-rename live update check and detailed settings verification remain pending.

[Patch notes and migration checklist](https://github.com/Stinger0512/DashCore/blob/main/docs/PATCH-NOTES-v0.5.1.md) · [Verification report](https://github.com/Stinger0512/DashCore/blob/main/docs/TEST-REPORT-v0.5.1.md)
