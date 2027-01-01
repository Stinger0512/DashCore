# DashCore v0.5.1 — Rebranding & Repository Migration Patch

**Status:** Stable v0.5.1 published; owner-reported installation and basic operation confirmed; repository migration completed on 1 January 2027. Post-rename on-device update check pending.  
**Plan date:** 1 January 2027  
**Developer:** Shivansh Singh  
**License:** MIT

## Overview

DashCore is the new name of RoadDeck (originally DriveLite), the lightweight native Android car launcher. This small compatibility patch prepared the existing GitHub repository for its rename to DashCore. No additional user-facing features or dashboard redesign were introduced.

| Item | Current (v0.5) | Patch (v0.5.1) |
|---|---|---|
| App display name | RoadDeck | DashCore |
| Repository | `Stinger0512/DriveLite` | Same repository, renamed to `Stinger0512/DashCore` after owner confirmation |
| Version name / code | `0.5` / `5` | `0.5.1` / `6` |
| GitHub release tag | `v0.5` | `v0.5.1` (stable patch, not a prerelease) |
| Android package | `com.drivelite.launcher` | Unchanged |

## Implemented changes

### Branding
- App visible name and app-owned branding text changed to DashCore; the existing vector icon now uses a D monogram.
- Retain the existing lightweight dashboard layout, theme palette and controls. No new interface feature or heavy graphic asset added.
- Preserve historical release names and documentation as historical records. Use the descriptive public project name **DashCore — Lightweight Android Car Launcher** to distinguish it from unrelated projects.

### Repository migration and update compatibility
- The updater uses the canonical repository `https://github.com/Stinger0512/DashCore` and the legacy `https://github.com/Stinger0512/DriveLite` as a transition fallback.
- Support the GitHub releases API at both exact repository paths. Before rename, the current repository must continue to work; after rename, the new path must work.
- Validate only the explicitly approved owner/repository paths and expected versioned asset names, including the new DashCore name and the historical RoadDeck/DriveLite names. Preserve HTTPS/redirect host restrictions, bounded download size, SHA-256 validation, APK package identity, increasing version code and matching signing certificate.
- Keep update checks user-initiated. Do not add a background polling service, new permissions, or auto-install behavior.
- Project download/documentation links now point to DashCore. The legacy address remains an updater fallback.

### Release assets
- `DashCore-v0.5.1.apk` — primary signed patch APK.
- `RoadDeck-v0.5.1.apk` — byte-identical compatibility alias recognized by the installed v0.5 updater.
- `DriveLite-v0.5.1-test.apk` — byte-identical legacy alias for older compatible updaters; the filename does not make the stable release a test build.
- Preserve the existing permanent download path for older installations; update its contents and published checksums only when the patch is released.
- All APK aliases must contain the same signed APK bytes. Package ID and signing certificate must match v0.5 so users can update without uninstalling or losing saved preferences.

## What remains unchanged

- Existing light/dark dashboard, clock/date/weather, media controls and mute, Wi-Fi/Bluetooth/location, Android Auto, More, screensaver and settings.
- Online/offline music selection, external app mappings, startup assistance and saved preferences.
- Native Java/platform views, baseline Android API compatibility, no runtime dependencies, no additional RAM diagnostics or background services.
- MIT license, upstream acknowledgements, developer credit, and historical verification evidence.

The RAM goal remains approximately 20 MB; the v0.5 device photo recorded 16 MB **cached background RAM**. Patch APK size is 70,173 bytes (68.53 KiB), 24 bytes less than v0.5; v0.5.1 device RAM is not yet measured. APK size does not establish runtime memory.

## Original release and rename sequence

1. Implement the compatibility changes and build the patch using the same signing certificate as the existing release.
2. Run source/manifest, version, update-policy, APK integrity and signature checks.
3. Publish stable `v0.5.1` with the required exact compatibility assets on **the current DriveLite repository**. Do not rename yet.
4. On the owner's parked car stereo, use **Settings → Software update** from v0.5. Verify the update is detected, installed over RoadDeck and the app becomes DashCore while preserving user settings. Verify the installed 0.5.1 version and Home behavior.
5. Only after owner confirmation, rename the existing GitHub repository from DriveLite to DashCore. Do not create a replacement repository or reuse the old DriveLite name. Preserve source history, releases, issues and documentation.
6. Update repository links, README identity, description and topics. Check the new releases API, exact asset paths, old-link redirection and the installed v0.5.1 update checker. A real future update should be tested once available; do not publish a dummy production update merely to exercise it.

## Verification checklist

- [x] Owner reported v0.5.1 installed and working before the repository rename (exact selected asset not independently confirmed).
- [ ] Installed patch uses app label DashCore, package ID `com.drivelite.launcher`, version name 0.5.1 and version code 6.
- [ ] Original signer, source settings and media preferences are retained after installation.
- [x] Both approved repository paths and the three asset names pass local policy tests; unrelated repositories, malformed URLs, invalid digests and older versions are rejected. Existing APK signer validation retained, and the signed patch certificate matches v0.5.
- [x] Unmodified v0.5 policy accepts the actual patch size/digest and both compatibility asset names under the old repository address.
- [x] GitHub release metadata verified before and after rename. Same repository ID, same latest stable release, and unchanged asset sizes and SHA-256 digests. Old API paths return permanent redirects.
- [ ] Installed DashCore checks for updates successfully after rename.
- [ ] Existing dashboard and settings appear unchanged. No new services, permissions, dependencies or continuous update checks.
- [x] APK size, digest, non-debuggable manifest and v1/v2 signatures verified.
- [x] GitHub Actions passed and published stable v0.5.1 on DriveLite. All three release assets are uploaded and their published SHA-256/size match the signed local APK.
- [ ] Record the real device's cached/foreground RAM observations separately if measured.

## Compatibility limitation

Users remaining on v0.5 or older after the repository rename may not receive updates automatically because their installed code validates the old exact repository URL and filename. They can download the official same-signer DashCore APK from the renamed repository and install it over their existing app. Do not uninstall first. Keep the old name free so GitHub can maintain its redirects.

**The canonical repository is now DashCore.** The existing repository was renamed after the owner reported a successful patch installation and normal operation. No APK was rebuilt or replaced. The [patch verification report](TEST-REPORT-v0.5.1.md) records completed and pending checks; the [release page](https://github.com/Stinger0512/DashCore/releases/tag/v0.5.1) contains the same signed assets.
