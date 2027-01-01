# Offline music compatibility

DashCore is a launcher, not a media player. It opens a user's chosen local audio app. Music files stay within that app and are not uploaded or scanned by DashCore.

## Check a player

1. Park safely. On Home tap **Offline**, choose your installed music player, start one local song in that app and return Home.
2. If details and playback controls work, no change is required. To inspect advertised support, go to **Settings → Music player → Check offline player compatibility**.
3. The result reports song details, playback state, Play/Pause, and Previous/Next for the selected package. A missing session is not proof of incompatibility; it could mean the player is idle, notification access is unavailable, or the firmware does not expose a usable session. Android's notification access may be needed to read standard sessions.
4. Tap **Open player**, **Change player** or **Vanilla Music**. If the selected session offers a transport action, DashCore can send it to that player's session. Older players may receive a targeted media-button event instead. Actual playback and display depend on the player; no global media keys or fabricated track info.

## Factory stereo integration

The owner identified the Jancar player as `com.jancar.music`. DashCore v0.6.2 added a narrowly scoped Jancar media-service interface and the owner subsequently reported that it worked. This integration is carried forward into v0.6.3. The compatibility dialog may display its last observed Home capabilities, identified as such. DashCore does not assume arbitrary factory packages share that interface. Other proprietary firmware may need its own supported media interface; use a standard player instead.

## Recommended alternative: Vanilla Music

- **App:** [Vanilla Music](https://f-droid.org/packages/ch.blinkenlights.android.vanilla/), by Kanedias and contributors.
- **Release:** 1.3.2 (13200), Android 8.0/API 26+, universal APK, about 3.54 MiB. This is a pinned release published by F-Droid in January 2024, not a claim of the latest maintained player.
- **Download:** [Official F-Droid APK](https://f-droid.org/repo/ch.blinkenlights.android.vanilla_13200.apk). Exact size 3,712,830 bytes, SHA-256 `0150f08387032ed3d5a5952dbe13646bff2878f01c2c9267e6dc32ecb8747003`. DashCore refuses a different URL, mismatched digest, package, version or incompatible ABI.
- **Source:** [Vanilla Music 1.3.2](https://github.com/vanilla-music/vanilla/tree/1.3.2); [MediaSessionTracker](https://github.com/vanilla-music/vanilla/blob/1.3.2/app/src/main/java/ch/blinkenlights/android/vanilla/MediaSessionTracker.java) exposes metadata/state and standard play, pause, next and previous actions. Source support is not a substitute for actual playback testing on a stereo.
- **License:** GPL-3.0-only, separate from DashCore's MIT license. Not bundled or redistributed by DashCore; the user downloads the unmodified F-Droid APK directly. Installed-app updates are managed by the player or F-Droid, not DashCore.

In DashCore use **Settings → Essential apps → Vanilla Music → Download & install**. Android asks you to approve installation. After it is installed, tap the Vanilla Music entry again to select it for Offline and open its library. Grant the player its required media access, start a song, then return Home. This does not overwrite the existing factory music app or force a source change just because an APK was installed. Android versions below API 26 can still select another compatible already-installed player.

If the F-Droid server is temporarily unreachable, retry later or use F-Droid itself. A package served with different bytes is refused rather than accepted without verification.

## Performance and limitations

The compatibility check is a one-shot query, not a new polling service. The standard listener runs on Home as before; Jancar binds only on Home when selected. Vanilla is an independent app and consumes its own RAM. APK size is not RAM usage. There is no claim that every proprietary player, USB storage mount, or MCU-controlled source works. If reporting a problem, include the selected player name/package, Android/API, firmware family, what actions actually worked, and status from the compatibility dialog; omit device identifiers or personal media information.
