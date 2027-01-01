# DashCore v0.6 — Release verification

**Build date:** 1 January 2027 · **Stable release approved:** 1 January 2027

- Source syntax: 17 Java files; 160 logic assertions; manifest and permission checks passed.
- Android SDK 35 compile, Java 8-compatible compile, release DEX, alignment, APK v1/v2 signature validation. APK is non-debuggable, application ID unchanged, version code 7, version 0.6, min SDK 21, target SDK 34.
- Same signer as v0.5.1: certificate SHA-256 `76c8f3ce8f52551443e35955dac118677b698bbd2fa0dc9127bbb18ff38c8f5c`.
- Signed APK size 78,389 bytes; SHA-256 `88c3d626de3d209cc7c82745e18398ccf97a8aff930d8b434410a1005d0c7f2b`. Increase of 8,216 bytes over v0.5.1. APK size is not a RAM measurement.
- Tested source selection ranks, online/offline target selection and previous idle-player suppression. Exact asset names, package/source expectations, beta/debug/alternate artifact rejection, redirect host restrictions and bounded size validated in logic tests.
- The unmodified v0.5.1 UpdatePolicy was compiled and tested against v0.6's exact canonical asset names, size and SHA-256. It recognizes v0.6 as newer, accepts all three assets and prefers DashCore-v0.6.apk.
- Official release metadata inspected: Metrolist v14.2.1 (regular APK), NewPipe v0.29.4, Open Headunit v.4.2.3 (stable; v.4.3.0-beta1 excluded even though listed as latest). Via global direct APK link verified in developer repository. Dynamic APK downloads not exercised on a physical unit here.

## Physical checklist (pending)

- [ ] Install v0.6 over v0.5.1 with no data reset. Confirm home, settings and automatic theme still work.
- [ ] Tap Online and Offline, choose a local player if prompted, check Play/Pause and previous/next; switch while playing; verify saved source after restart.
- [ ] Open Settings → Essential apps; confirm installed state and open, download an uninstalled app on a compatible device, verify Android permission/installer flow and status after return. Cancel a download and test failed-network behavior.
- [ ] Check updated launcher RAM in foreground and cached states; goal remains approximately 20 MB, not a verified maximum.
- [ ] Verify the next public stable release in-app when published.

No new runtime dependency, background service, permission or third-party APK has been included. The launcher cannot guarantee compatibility of all upstream versions with vendor firmware. Android's installer remains the authority for first-install signing and OS compatibility. Via does not expose a separately verified checksum in its official download link.
