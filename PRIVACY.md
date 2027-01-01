# DashCore privacy policy

**Developer:** Shivansh Singh  
**Applies to:** DashCore v0.5.1 through v0.6.3 (Android package `com.drivelite.launcher`)  
**Effective:** 1 January 2027

DashCore is a local-first launcher. It has no account, analytics, ads, advertising SDK or developer-operated telemetry service.

## Data stored on the device

Preferences include car header name, theme, weather city and coordinates, latest weather and sunrise/sunset, screensaver settings, selected music player, hidden app list, old shortcut preferences retained on upgrade, mute volume, Home/boot settings, and brief startup and update-relaunch outcomes. With optional music access, the last played track title, artist and player package may be cached to display the resume card. Compatibility checks read the selected player's advertised local media state on request; the optional Jancar interface receives media text/state on Home. This check does not send song titles, package lists or compatibility results to servers. Installed app names and package names are enumerated locally to show More and select an offline player. APK downloads are temporarily stored in private app cache for installation.

None of the above is sent to a DashCore developer server. Clearing app data or uninstalling removes local preferences and cache. Android and any external apps may retain their own data.

## Network requests

- **Weather:** When a city is searched, the typed city name is sent via HTTPS to Open-Meteo's geocoding service. Forecast requests send latitude and longitude rounded to two decimal places. Optional approximate device location may be obtained once, and Android's OS geocoder may be used to name it. Weather is cached; automatic refresh attempts occur at most once every 30 minutes while DashCore is active (manual refresh is separate). No background location tracking. Open-Meteo receives standard connection information such as the request IP; see its [terms and privacy information](https://open-meteo.com/en/terms). Choose a manual city without granting location access, or disable weather.
- **Software update:** A user-initiated check requests release metadata from GitHub at the approved DashCore repository path or the legacy DriveLite path if the initial request fails. A user-approved download retrieves the signed APK via HTTPS, verifies the package, version, SHA-256 and signer, then hands it to Android's installer. GitHub receives standard connection information; see [GitHub privacy statement](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
- **Essential apps (v0.6):** When the user confirms a download, DashCore requests release metadata and APKs from the three specified official GitHub repositories, Via's official global HTTPS APK from `res.viayoo.com`, or the pinned Vanilla Music APK from `f-droid.org`. Providers receive standard connection information. A temporary file is verified in private cache, and the app hands the APK to Android's package installer with user confirmation. No account, app inventory, background download or third-party APK is transmitted by DashCore. Leaving the installer menu cancels an ongoing download.
- **External apps:** Music, videos, navigation, browsing and Android Auto open separate apps. Their permissions, network traffic, content and privacy policies are their own responsibility.

## Android access

- Optional approximate location: weather location only.
- Optional notification listener access: Android requires this access to control other apps' exposed media sessions. DashCore does not display, store or transmit notification messages. Music metadata is obtained from native media sessions. You can revoke access in Android settings.
- Wi-Fi/Bluetooth state and supported controls: quick toggles; Android may restrict direct changes or require Bluetooth permission.
- Audio settings: Android media mute and restore only.
- Install packages: verify and hand off the app's own update or a user-requested Essential app download; Android must allow installation and ask for confirmation.
- Boot completed and own package replaced: one-shot launcher relaunch assistance on eligible legacy Android hardware. No continuous background service, wake lock, boot autoplay, accessibility service, or device-admin access.

Permission access can be revoked in Android Settings. DashCore's MIT software license does not override external services' privacy policies or terms.

## Contact

Report privacy concerns through the [DashCore GitHub issues page](https://github.com/Stinger0512/DashCore/issues). Avoid posting logs containing device identifiers, precise location or personal data publicly.
