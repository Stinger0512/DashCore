# Installing and updating DashCore

DashCore is a normal Android Home app for aftermarket car stereos. It does not replace the device firmware, require root, unlock the bootloader, or modify the MCU. Install and configure it only while the vehicle is safely parked.

## Before you start

- DashCore requires Android 5.0 (API 21) or newer; it has no architecture-specific native libraries. OEM behavior varies. A displayed Android version on an aftermarket unit can differ from its real API level. The launcher itself does not add native Android Auto support.
- Download the **stable APK**, not a source-code ZIP, Windows binary, or experimental pre-release. Apps such as Google Maps, Metrolist and Open Headunit are separate installations and have their own Android/ABI requirements.
- All installation methods below use the same signed APK. No factory reset or stock launcher removal is required.
- Official links:
  - [Latest stable release and APK](https://github.com/Stinger0512/DashCore/releases/latest)
  - [Direct APK link for older browsers](https://github.com/Stinger0512/DashCore/raw/refs/heads/main/downloads/DriveLite-latest.apk) – the legacy filename is intentional; the installed app is DashCore.
  - [SHA-256 checksums](../downloads/SHA256SUMS) – optional verification on a computer.
- For v0.6.3, the canonical file is [DashCore-v0.6.3.apk](https://github.com/Stinger0512/DashCore/releases/download/v0.6.3/DashCore-v0.6.3.apk). Choose the canonical DashCore APK in later releases. Compatibility aliases in the same release have identical bytes.

## Which method should I choose?

| Method | Requirements | Best for |
| --- | --- | --- |
| Stereo browser | Internet, existing browser | Fastest first installation |
| USB flash drive | Phone with OTG or computer, USB flash drive | Slow browser, no stereo Internet |
| Phone → stereo using LocalSend | Both devices on the same local Wi-Fi; LocalSend installed | Wireless copying without cloud storage |
| Bluetooth file transfer | Both devices support Bluetooth file receiving | Small APK, older Android units |
| Phone → stereo using cloud/link | Internet; browser or cloud app | Another way when local transfer is unavailable |
| USB cable / MTP | Stereo supports USB peripheral/file-transfer mode | Direct file copy when supported |
| ADB | Supported debugging connection and laptop/Android phone | Advanced installation and troubleshooting |
| Built-in updater | DashCore already installed, Internet | Future stable updates |

## 1. Directly from the stereo browser (recommended)

1. Park the car and connect the stereo to Wi-Fi or a phone hotspot.
2. Open the stereo browser and visit [github.com/Stinger0512/DashCore/releases/latest](https://github.com/Stinger0512/DashCore/releases/latest).
3. Scroll to **Assets** and expand it if necessary. Tap the file named **DashCore-vX.Y.Z.apk** (the actual version number will vary). Avoid source archives and releases marked Pre-release.
4. If GitHub's page is too heavy or the asset list does not open, use the [direct APK link](https://github.com/Stinger0512/DashCore/raw/refs/heads/main/downloads/DriveLite-latest.apk), or download using a phone/computer instead. You do not need a GitHub account to download the public APK.
5. Open Downloads or the downloaded file in the stereo's File Manager. Tap the APK.
6. If Android blocks installation, follow [Allow APK installation](#allow-apk-installation), then tap **Install**. When installation finishes, tap **Open**.

## 2. Using a USB flash drive

**From a laptop/desktop:**

1. Download the official APK on the computer.
2. Insert your flash drive and copy the APK onto it. Safely eject the drive after copying.
3. Connect the flash drive to the stereo's USB port intended for media/storage. Open its existing File Manager and find USB / External storage.
4. If necessary copy the APK into the stereo's internal Downloads folder, then open it, allow the file manager to install apps if prompted, and tap Install.

**From an Android phone without a computer:**

1. Download the official APK on the phone using the link above and find it in Downloads.
2. Connect a compatible USB-C or micro-USB OTG adapter/flash drive to the phone. In its Files/File Manager app, copy the APK to that drive.
3. Eject the drive safely; then follow steps 3–4 above on the stereo. An iPhone with an appropriate supported external drive/adapter can also copy the saved APK from Files; it cannot install the Android APK itself.

If the stereo cannot read the drive, try a small flash drive with the manufacturer's supported filesystem (often FAT32 on older head units). **Back up the drive before formatting it, because formatting erases its contents.** A storage/media USB port is not necessarily an ADB port.

If the stereo has a supported removable microSD card slot instead of USB storage, the same copy-and-install approach works using a compatible card reader. Do not remove a map/firmware card or overwrite its contents.

## 3. Send the APK from a phone over Wi-Fi (no cloud)

An optional tool is [LocalSend](https://localsend.org/) ([official source/releases](https://github.com/localsend/localsend/releases)). It is a separate application, not bundled with DashCore. This method assumes LocalSend is already installed on both devices or can be installed from their official app sources. If the stereo has no way to install LocalSend yet, use the browser or flash drive method first.

1. Download the DashCore APK on the phone. Android and iPhone can both transfer the file; only Android can install it.
2. Connect the phone and the stereo to the same trusted Wi-Fi network (a private hotspot may work if the network permits device-to-device traffic).
3. Open LocalSend on both. On the phone, choose Send → Files and pick the APK.
4. Select the stereo's device name in the app; verify the recipient and accept the incoming file on the stereo. Reject unexpected transfers.
5. Open the file from Downloads in the stereo's file manager and install it.

On Android devices where both the phone and stereo already support Quick Share, it is another local-transfer option: select the APK in Files → Share → Quick Share, choose the stereo, accept it there and install from Downloads. Many aftermarket units lack the required services or receiving feature; LocalSend or USB is the fallback.

No Internet is needed for the LocalSend transfer itself. If devices cannot discover each other, use a non-isolated local network, check permissions, or use USB. Older Android builds may not support the current LocalSend version, and some stereo firmware has restricted network features.

## 4. Send via Bluetooth (where supported)

1. Download the official APK on an Android phone.
2. Pair the phone and stereo in Bluetooth settings.
3. In the phone's Files app, select the downloaded APK, choose Share → Bluetooth, and select the correct stereo.
4. Accept the file on the stereo. Open it from the received files or Downloads in File Manager and install it.

Some car stereos support only hands-free calls and audio streaming over Bluetooth, not the file-transfer profile. Some phones block sending APKs over Bluetooth. If the file is not offered or cannot be received, use Wi-Fi or a flash drive rather than trying to bypass these restrictions.

## 5. Send a download link or use cloud storage

- Send the official GitHub link to yourself in a messaging app/email that is already available on the stereo; opening that link in the stereo browser still downloads directly from GitHub.
- If the browser cannot download from GitHub but a cloud drive works, download the APK on your phone, upload it privately to your own cloud storage (e.g. Google Drive or OneDrive), then download the original APK onto the stereo. Do not publish a modified or re-signed APK. You can also use a private attachment if your mail provider permits APK files.
- Log out of personal accounts on shared head units. A local Wi-Fi or USB transfer avoids needing a cloud account.

## 6. Direct USB cable/file transfer (MTP, if supported)

If the stereo actually offers a USB peripheral data/file-transfer mode, connect it to the computer with a supported data cable, select File transfer on the stereo, copy the APK to Downloads and install from File Manager. A phone that supports the correct USB host role and file-transfer software may also work, but many aftermarket stereos only have USB host ports for flash drives, DVRs or adapters. Follow the vendor's documented connection method. **Do not join two USB-A host/power ports using a male-to-male cable.** Use a flash drive if no supported file-transfer port exists.

## Allow APK installation

When opening an APK, if a system installation permission is shown:

- **Android 8.0 (API 26) and later:** enable Install unknown apps / Allow from this source for the specific browser or File Manager that you are using. The exact menu wording varies by firmware; often Settings → Apps / Special app access → Install unknown apps.
- **Android 7.1 and earlier:** Settings → Security → Unknown sources (or allow only this installation if the firmware offers that choice).
- Install only the official signed APK. You can turn this permission off again after installation. DashCore will ask separately if it later needs permission for its own updater or Essential apps.
- Do not disable Play Protect, Android security services or managed-device restrictions to force installation. If installation is blocked by an administrator or firmware security policy, follow the approved device/vendor support route.

## 7. Advanced: install over ADB from a laptop

No Android Studio installation is necessary. Use only the official [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools).

1. Extract Platform Tools on your computer and also download the DashCore APK.
2. On the stereo, open Settings → About device/car → Build number. Tap Build number seven times if Developer options are supported. Open Developer options and enable USB debugging. Some vendor firmware hides or restricts this setting.
3. Attach the laptop to the stereo using its **manufacturer-documented USB device/debug port** and a data cable. Accept the authorization prompt on the stereo only for your own trusted computer. If no supported device/debug port is available, use another installation method or the paired Wireless debugging method below.
4. In a terminal opened in the Platform Tools folder, place the downloaded APK there and run (replace the filename with your actual APK name):

~~~bash
adb devices
adb install -r DashCore-v0.6.3.apk
~~~

Windows PowerShell may require .\adb.exe instead of adb; macOS/Linux may require ./adb if Platform Tools is not on PATH. The first command should show exactly your stereo with status device. If you see unauthorized, unlock the stereo and accept its prompt. If multiple devices are connected, disconnect the others. The -r option replaces the installed app with a compatible same-signer version and retains its data. Wait for Success.

**Wireless debugging (actual Android 11+ with this feature available):**

1. Put both devices on a trusted private Wi-Fi network. In stereo Developer options, enable Wireless debugging and choose Pair device with pairing code.
2. Use the IP and pairing port displayed on the stereo. Replace PAIR_IP:PAIR_PORT and CONNECTION_IP:CONNECTION_PORT below with the displayed values (they can differ).
3. Enter the pairing code when prompted, connect to the actual debugging address, check the target, then install.

~~~bash
adb pair PAIR_IP:PAIR_PORT
adb connect CONNECTION_IP:CONNECTION_PORT
adb devices
adb install -r DashCore-v0.6.3.apk
adb disconnect CONNECTION_IP:CONNECTION_PORT
~~~

Disable Wireless debugging / USB debugging and forget the paired computer after use, unless you intentionally need it for further work. Do not expose legacy network ADB or port 5555 to a shared or public network. Older Android 8-class firmware usually lacks Android 11's pairing UI; do not assume the displayed OS version proves support.

## 8. Advanced: install using an Android phone as ADB host (no laptop)

An Android phone with USB OTG can act as the host using [Bugjaeger Mobile ADB](https://play.google.com/store/apps/details?id=eu.sisik.hackendebug) by Roman Sisik ([official setup FAQ](https://sisik.eu/bugjaeger_faq)). It is a separate third-party app; no root is required for normal ADB use.

1. Download DashCore on the phone, and install Bugjaeger from its official store.
2. Enable USB debugging on the **stereo**, not necessarily the phone. Use the appropriate OTG/data cable with the phone as the host and the stereo's documented USB device/debug port as the target.
3. Grant Bugjaeger USB-device access on the phone and approve the ADB authorization prompt on the stereo.
4. Confirm the target is the stereo. Use Bugjaeger's package/APK install function to select the downloaded APK. For an already installed app use the replacement/update option if offered. The original package signature still has to match.
5. If the stereo supports Android 11+ paired Wireless debugging, use the [developer's Wi-Fi pairing instructions](https://sisik.eu/blog/android/bugjaeger/connect-wifi) on the same private network instead.
6. Disconnect and turn off debugging when finished. Where USB device-mode and paired Wireless debugging are both unavailable, use the flash drive or browser; an Android phone cannot force the stereo to expose ADB.

## First-time setup and stock Home recovery

1. Open DashCore. In its Settings, select **Default Home app** and choose DashCore, or use Android Settings → Apps → Default apps → Home app if available. Press the stereo's Home button to verify.
2. Open DashCore Settings → Music player and grant optional music controls notification access if you want standard media metadata and playback controls. This is not needed just to use the launcher.
3. Use Settings → Weather location to choose a city or grant approximate location if desired. Wi-Fi or hotspot is needed for current online weather. Choose theme, screensaver and car name as desired.
4. In Settings → Essential apps, install only the optional apps you actually need. Maps and Android Auto receiver features are external apps. Use [Music compatibility](MUSIC-COMPATIBILITY.md) for offline player setup.
5. Keep your original factory Home app installed and enabled. If DashCore is not suitable, switch the default Home back to the original launcher in Android's Default apps settings; normal Android Settings → Apps → DashCore → Uninstall can then remove DashCore. Do not delete the original launcher to force DashCore to become Home.
6. If the device reverts to stock Home after an ACC restart, open DashCore and check default Home again; some head units override third-party Home apps. Firmware-specific limitations are not a reason to modify CAN/MCU components.

## Updating an existing DashCore installation

1. Connect the stereo to Internet.
2. Open DashCore Settings → **Software update** and wait for the update check.
3. If a newer stable version is found, choose download/install and confirm the Android installer. Allow installation from DashCore itself if requested. The app verifies the release package/version, published SHA-256 and matching signer. Test releases are excluded.
4. Restart the launcher or press Home if the vendor firmware does not return to DashCore automatically.
5. If the in-app updater cannot access GitHub, download the newest stable APK using any manual method above and install over the current version. No uninstall is normally needed.

## Common installation errors

| Symptom | What to try |
| --- | --- |
| GitHub not loading, download not visible | Open the direct APK link, or download on phone/computer and use USB or LocalSend. |
| ZIP or HTML file instead of APK | Download the APK in Releases → Assets. Do not rename an HTML error page to .apk. |
| Parse error / app not installed | Re-download the file, check file size/checksum and actual Android API. The firmware may have its own restriction. |
| Unknown-source warning | Allow only the installer source used, per the Android version. |
| App not installed / signatures conflict | Do not remove the previous working app blindly. Ensure the official stable APK is from this repository and uses the same signer. Independently built or re-signed APKs are not compatible in-place. If you intentionally change signer, back up settings manually before uninstalling; uninstalling loses the app's local data. |
| Newer version already installed | Do not downgrade by force. Wait for a higher stable version or use a supported migration route. |
| USB drive not found | Try the file manager, supported media port and filesystem; do not format without backup. |
| ADB no device / unauthorized | Check the vendor debug port, data cable, developer settings and authorization. No compatible port/pairing UI means use the beginner methods. |
| Stock Home still appears | Select DashCore as default Home and check firmware limitations; do not disable the original launcher. |

For optional checksum verification: on Windows PowerShell use Get-FileHash -Algorithm SHA256 followed by the APK path; on macOS use shasum -a 256 APK_FILENAME; on Linux use sha256sum APK_FILENAME. Compare with the matching entry in [SHA256SUMS](../downloads/SHA256SUMS). For the direct alias compare the entry named DriveLite-latest.apk. A checksum confirms the file matches the published bytes, not that third-party firmware is compatible.

## Further help

- [Safely hide, disable or remove unnecessary apps](BLOATWARE-GUIDE.md)
- [Offline music compatibility](MUSIC-COMPATIBILITY.md)
- [Official Android APK installation guidance](https://developer.android.com/studio/publish#unknown-sources)
- [Android developer options](https://developer.android.com/studio/debug/dev-options)
- [Official ADB reference](https://developer.android.com/tools/adb)
- [Report a problem](https://github.com/Stinger0512/DashCore/issues): include your head-unit model, actual API level, version and error. Do not post serial numbers, MAC/IP addresses, pairing codes or private data.

These methods are documented from Android and transfer-tool behavior; every cable, File Manager variant, phone and head-unit firmware has not been physically tested by the project. DashCore does not need debugging or a factory firmware modification for ordinary APK installation.
