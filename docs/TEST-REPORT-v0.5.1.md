# DashCore v0.5.1 — Migration patch verification

**Build verification:** 1 January 2027 · **Physical verification:** owner-reported installation and basic operation confirmed; detailed checks pending

## Completed local tests

- 15 Android Java source files parsed; 133 JVM logic assertions passed. New cases cover new/legacy API addresses, 0.5 → 0.5.1 numeric version comparison, exact approved repository URLs and three filenames, canonical alias priority, invalid URL/digest/version rejection, simulated pre-rename fallback, post-rename primary success, cancellation and no redundant request on a successful no-update response.
- Existing XML/manifest/source checks passed: same application ID, HOME/LAUNCHER filters, no additional Android permissions/services, existing media/settings logic, compact display, installer validation and MIT license.
- Unmodified v0.5 UpdatePolicy from release tag v0.5 compiled and evaluated against the actual patch size and SHA-256: accepts both older-named aliases at the current repository and detects 0.5.1 as newer. It does not accept the new DashCore filename, so aliases are required.
- AAPT2 resources/link against SDK 35, Java 8-compatible compilation, D8 release conversion, ZIP alignment, APK v1/v2 verification (including API 21–27) succeeded.
- APK badging: label DashCore, package `com.drivelite.launcher`, version name 0.5.1, version code 6, minimum SDK 21, target SDK 34, non-debuggable. No native libraries or new runtime dependencies.
- Actual signer matches v0.5: certificate SHA-256 `76c8f3ce8f52551443e35955dac118677b698bbd2fa0dc9127bbb18ff38c8f5c`. Uses the existing development certificate for compatible upgrades; the private key is not committed.
- APK size **70,173 bytes (68.53 KiB)**, compared with v0.5's 70,197 bytes. SHA-256 `624541a19260b3c99bdf3ea727e68e922c4eb22dfadcc6822656d2f1a88bf89e`.
- Three versioned release filenames and permanent download were verified byte-identical; all historical and current APK checksums pass.

## GitHub release verification

- [GitHub Actions run 53088603108](https://github.com/Stinger0512/DashCore/actions/runs/53088603108) completed successfully, including the independent Android build, APK signature/badging checks and release publication.
- [v0.5.1](https://github.com/Stinger0512/DashCore/releases/tag/v0.5.1) was published as a stable release (not a draft or prerelease). Release commit: `37097da5c72ecb63bf22908605fd8c7f675b7749`.
- GitHub release metadata confirms all three uploaded assets are 70,173 bytes with SHA-256 `624541a19260b3c99bdf3ea727e68e922c4eb22dfadcc6822656d2f1a88bf89e`, and before the rename the RoadDeck alias had the exact URL recognized by v0.5.
- After owner confirmation of a successful v0.5.1 update and normal operation, the existing public repository was renamed to `Stinger0512/DashCore` (repository ID `1517623012`, unchanged) on 1 January 2027.
- The canonical `/repos/Stinger0512/DashCore/releases/latest` API reports the same stable release and all three exact new download URLs, with unchanged size and SHA-256 digests. The legacy repository and latest-release API endpoints returned permanent redirects to the same repository ID.
- Repository description and 11 relevant search topics were saved. No APK rebuild or new release was made.
- These checks verify live GitHub metadata, not detailed on-device behavior or a new download of the APK bytes after rename.

## Physical and migration checks

- [x] Owner reported successfully updating the app to v0.5.1 and confirmed normal operation before rename. Exact selected asset and retained settings not independently confirmed.
- [ ] Confirm retained settings, Home/ACC behavior and media access in detail.
- [ ] Confirm installed patch can check for updates under the old repository name.
- [x] Owner approved rename; same repository renamed to DashCore. New latest-release API, asset URL metadata and old API redirects verified.
- [x] Owner reported the post-rename in-app update check worked correctly on the physical head unit.
- [ ] Verify installation of the next real release.
- [ ] Optional real-device RAM measurement separate from APK size; the earlier v0.5 cached background observation was 16 MB. No v0.5.1 device RAM ceiling or runtime performance has been established.

The simulated endpoint tests and compiled APK verification are not an end-to-end test on this head unit. Owner feedback confirms installation and basic operation; no physical stereo or emulator was attached to the build environment. The owner later confirmed the post-rename check worked; detailed physical checks remain pending.

[Original v0.5 physical verification and photos](TEST-REPORT.md) · [Patch notes](PATCH-NOTES-v0.5.1.md)
