# Credits and acknowledgements

DashCore (formerly RoadDeck and DriveLite) is an independent Android launcher by **Shivansh Singh**. Thank you to the developers and communities behind the following projects. DashCore opens separately installed apps using Android intents and controls compatible native media sessions. DashCore does not bundle the third-party APKs, source code, icons, streams, trademarks or SDKs. Its optional Jancar compatibility path independently implements documented media protocol facts (see below).

| Project | Developer / community | Role | Upstream license or terms |
|---|---|---|---|
| [Metrolist](https://github.com/MetrolistGroup/Metrolist) | MetrolistGroup and contributors | Online music shortcut | [GPL-3.0](https://github.com/MetrolistGroup/Metrolist/blob/main/LICENSE) |
| [NewPipe](https://github.com/TeamNewPipe/NewPipe) | TeamNewPipe and contributors | Video shortcut | [GPL-3.0](https://github.com/TeamNewPipe/NewPipe/blob/dev/LICENSE) |
| [Google Maps](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) | Google LLC | Navigation shortcut | Google's app and [service terms](https://www.google.com/intl/en/help/terms_maps/) |
| [Via Browser](https://play.google.com/store/apps/details?id=mark.via.gp) | Tu Yafeng | Browser shortcut | Publisher's own app terms; no open-source license asserted |
| [Open Headunit (formerly Headunit Revived)](https://github.com/andreknieriem/open-headunit) | André Rinas and contributors; original headunit project by Michael Reid | Android Auto receiver shortcut (package ID unchanged) | [AGPL-3.0](https://github.com/andreknieriem/open-headunit/blob/main/LICENSE) |
| [Open-Meteo](https://open-meteo.com/) | Open-Meteo and its weather-data providers | Weather, sunrise/sunset and city search | [Weather data attribution: CC BY 4.0](https://open-meteo.com/en/license); [API terms](https://open-meteo.com/en/terms); server code AGPLv3, not bundled |
| [GeoNames](https://www.geonames.org/) | GeoNames contributors | Location database via Open-Meteo [geocoding API](https://open-meteo.com/en/docs/geocoding-api) | [Attribution license](https://www.geonames.org/export/) |
| [Vanilla Music](https://github.com/vanilla-music/vanilla) | Kanedias, Vanilla Music contributors; F-Droid build and distribution | Optional offline music player (pinned F-Droid 1.3.2 APK) | [GPL-3.0-only](https://f-droid.org/packages/ch.blinkenlights.android.vanilla/) |
| OEM / user-selected offline music app | Its respective vendor or developer | Local audio and USB playback | App-specific terms; device-dependent |
| Android platform | Android Open Source Project and contributors | Native UI, media sessions, app launching | [AOSP licenses](https://source.android.com/docs/setup/about/licenses) |

Weather data is credited on the dashboard and screensaver. The app rounds temperatures for display, converts weather codes into text/icons, and caches the latest reading; coordinates in requests are rounded to two decimals. The free public Open-Meteo endpoint is intended for non-commercial use subject to its terms. Commercial deployments must arrange appropriate API access.

The [MIT License](LICENSE) applies to DashCore's original project code and documentation, not the separately installed apps, services, or their content. Trademarks belong to their respective owners. DashCore is not an official product of Tata Motors, Google, or any listed project, and no endorsement is implied.

## Jancar local-player compatibility (firmware-dependent)

The vendor media-only Binder protocol used by the optional `com.jancar.music` integration was checked against these public implementations. Thank you to their authors and contributors. DashCore's implementation is independent; no upstream UI, APK, or source files are bundled.

- [web-gdl / Laucher_8227L_JCAC10003](https://github.com/web-gdl/Laucher_8227L_JCAC10003/tree/e88da5330fdcb9c831ff6e53c35cba0e9c953698) — Unlicense; protocol reference `JancarBridge.java` and `MediaState.java`.
- [Rochafelip / JancarLauncher](https://github.com/Rochafelip/JancarLauncher/tree/6af878c7101fab805d97ebea93c2b5a86b4a031d) — MIT; protocol reference `JancarMediaClient.kt`.

Jancar factory software remains the property of its respective vendor. DashCore only attempts the exported media-service interface for the explicitly selected local player, with a normal app-opening fallback. Compatibility with other firmware builds is not guaranteed.
