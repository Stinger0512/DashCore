# DashCore v0.5.1 — Rebranding & Repository Migration Patch

**Status:** Stable v0.5.1 published and verified on GitHub. Physical update and the repository rename remain pending.  
**Plan date:** 1 January 2027  
**Developer:** Shivansh Singh  
**License:** MIT

## Overview

DashCore is the new name of RoadDeck (originally DriveLite), the lightweight native Android car launcher. This is a small compatibility patch to prepare the existing GitHub repository for a later rename. No additional user-facing features or dashboard redesign are planned.

| Item | Current (v0.5) | Patch (v0.5.1) |
|---|---|---|
| App display name | RoadDeck | DashCore |
| Repository | `Stinger0512/DriveLite` | Same repository, renamed to `Stinger0512/DashCore` only after verification |
| Version name / code | `0.5` / `5` | `0.5.1` / `6` |
| GitHub release tag | `v0.5` | `v0.5.1` (stable patch, not a prerelease) |
| Android package | `com.drivelite.launcher` | Unchanged |

## Implemented changes

### Branding
- App visible name and app-owned branding text changed to DashCore; the existing vector icon now uses a D monogram.
- Retain the existing lightweight dashboard layout, theme palette and controls. No new interface feature or heavy graphic asset added.
- Preserve historical release names and documentation as historical records. Use the descriptive public project name **DashCore — Lightweight Android Car Launcher** to distinguish it from unrelated projects.

### Repository migration and update compatibility
- Prepare the updater to use the future canonical repository `https://github.com/Stinger0512/DashCore` and the existing `https://github.com/Stinger0512/DriveLite` as a transition fallback.
- Support the GitHub releases API at both exact repository paths. Before rename, the current repository must continue to work; after rename, the new path must work.
- Validate only the explicitly approved owner/repository paths and expected versioned asset names, including the new DashCore name and the historical RoadDeck/DriveLite names. Preserve HTTPS/redirect host restrictions, bounded download size, SHA-256 validation, APK package identity, increasing version code and matching signing certificate.
- Keep update checks user-initiated. Do not add a background polling service, new permissions, or auto-install behavior.
- Update project download/documentation links when the repository is actually renamed. Until then, retain the working current URLs.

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

## Release and rename sequence

1. Implement the compatibility changes and build the patch using the same signing certificate as the existing release.
2. Run source/manifest, version, update-policy, APK integrity and signature checks.
3. Publish stable `v0.5.1` with the required exact compatibility assets on **the current DriveLite repository**. Do not rename yet.
4. On the owner's parked car stereo, use **Settings → Software update** from v0.5. Verify the update is detected, installed over RoadDeck and the app becomes DashCore while preserving user settings. Verify the installed 0.5.1 version and Home behavior.
5. Only after owner confirmation, rename the existing GitHub repository from DriveLite to DashCore. Do not create a replacement repository or reuse the old DriveLite name. Preserve source history, releases, issues and documentation.
6. Update repository links, README identity, description and topics. Check the new releases API, exact asset paths, old-link redirection and the installed v0.5.1 update checker. A real future update should be tested once available; do not publish a dummy production update merely to exercise it.

## Verification checklist

- [ ] Current v0.5 → v0.5.1 detected using the RoadDeck compatibility asset under the old repository name.
- [ ] Installed patch uses app label DashCore, package ID `com.drivelite.launcher`, version name 0.5.1 and version code 6.
- [ ] Original signer, source settings and media preferences are retained after installation.
- [x] Both approved repository paths and the three asset names pass local policy tests; unrelated repositories, malformed URLs, invalid digests and older versions are rejected. Existing APK signer validation retained, and the signed patch certificate matches v0.5.
- [x] Unmodified v0.5 policy accepts the actual patch size/digest and both compatibility asset names under the old repository address.
- [ ] Current GitHub release list remains reachable before rename; renamed repository and its assets are reachable afterward.
- [ ] Existing dashboard and settings appear unchanged. No new services, permissions, dependencies or continuous update checks.
- [x] APK size, digest, non-debuggable manifest and v1/v2 signatures verified.
- [x] GitHub Actions passed and published stable v0.5.1 on DriveLite. All three release assets are uploaded and their published SHA-256/size match the signed local APK.
- [ ] Record the real device's cached/foreground RAM observations separately if measured.

## Compatibility limitation

Users remaining on v0.5 or older after the repository rename may not receive updates automatically because their installed code validates the old exact repository URL and filename. They can download the official same-signer DashCore APK from the renamed repository and install it over their existing app. Do not uninstall first. Keep the old name free so GitHub can maintain its redirects.

**The current repository name is still DriveLite.** The patch is build-verified; the owner must confirm installation and retained settings before the rename. See the [patch verification report](TEST-REPORT-v0.5.1.md) and [release page](https://github.com/Stinger0512/DriveLite/releases/tag/v0.5.1).
