# Safely managing unnecessary apps (bloatware)

Aftermarket Android head units often come with apps the owner never uses. DashCore can hide their launcher entries; Android can also uninstall or disable some packages. These are separate operations. This guide is for **your own authorized device**, while safely parked. It does not require root, factory passwords, firmware changes or deleting the stock launcher.

> **Important:** Car stereos are not ordinary phones. A seemingly unused manufacturer app can provide reverse-camera display, audio routing, steering-wheel buttons, Bluetooth calling, CAN bus, ignition sleep/wake or factory Home behavior. Package names and dependencies vary by vendor and firmware. There is no universal list of safe packages to remove.

## Choose the safest available option

| Option | Effect | How to undo |
| --- | --- | --- |
| Hide in DashCore | Removes the icon from More; app remains installed and may still run | Settings → Hidden apps, restore |
| Force stop (temporary) | Stops an app's current process; Android may start it later | Open app again |
| Uninstall in Android Settings | Removes a normal user-installed app and its data | Reinstall from the original trusted publisher; data may be lost |
| Disable in Android Settings / ADB | Prevents the app from running for that user; APK usually remains | Enable it again |
| ADB uninstall for one Android user (preinstalled app) | Makes that app unavailable for the specified user; read-only system APK remains | Install existing package for the same user if a system copy still exists, then enable |
| Physically delete a system APK / root removal | Can damage firmware, boot and car functions | Not supported or recommended |

Hiding does not reduce its memory usage. Disabling an optional app may prevent it from using background resources if it previously ran, but Android's RAM accounting and caches vary. Removing a system app for one user does **not** free the read-only system partition, and cannot guarantee a particular RAM saving.

## 1. Hide unwanted icons in DashCore (lowest risk)

Use DashCore Settings → **Hidden apps** to manage entries you have hidden. From **More**, long-press the applicable installed app, select **Hide from More**, or select **Android app info** to open the system's app-management page. The app remains available to Android and other software. Restore via Hidden apps. This is recommended if you only want a clean app drawer, especially when a factory package's purpose is unclear.

## 2. Without a phone or laptop: Android app settings

1. On the stereo, open the regular Android Settings → Apps / App management → See all apps.
2. Locate the exact optional app. Check its App info screen and package identity if shown.
3. For a normal user-installed app, choose **Uninstall** if you no longer need it and have backed up any useful data.
4. For an optional preinstalled app, choose **Disable** if the system allows it. Read the confirmation carefully. Do not disable an app just because its name looks unfamiliar.
5. To undo a disable, return to Settings → Apps, show disabled/system apps if necessary, select the app and choose **Enable**.
6. If the button is greyed out, do not bypass a device administrator or firmware security policy. Use hiding, or check with your device vendor whether the specific package is safe and whether ADB per-user disabling is supported.

Uninstall updates, if offered, only rolls back an updated preinstalled app to its factory version; it does not remove the underlying system package, and can reduce security. Do not use this as a general optimization method.

## 3. Before attempting ADB changes

ADB is an advanced device-management tool. Use it only for a clearly identified, optional app, never for protected system or vehicle components.

- Back up any important files, playlists or app data. Keep a copy of the vendor firmware/recovery instructions if provided by the manufacturer. A package list is not a full backup.
- Keep the original factory Home launcher installed and enabled as a fallback; verify that Android Settings and the stock Home remain accessible.
- Do not make multiple changes together. Record the exact package, Android user ID, method and restore command before proceeding.
- Keep system software/security updates, the Android package installer, Google Play services where required, WebView, Bluetooth, Wi-Fi, GPS, storage/USB providers and vehicle-related software enabled. Activation/diagnostic/firmware services may be essential even if they have no visible icon.
- In the Jancar/AC8227L family, keep com.jancar.services and com.jancar.music (used by DashCore's offline music bridge), plus vendor music/radio/audio, MCU/CAN, Car Info, BT Call, camera/parking, boot/power/ACC, FM, steering-wheel key, display and car-settings components. This is a **do-not-remove** list of categories and known project dependencies, not a complete inventory.
- Never use blanket package-removal scripts, all-user removal, root delete commands, system remount, bootloader unlock, firmware flashing, or online "debloat lists" copied from a different phone or head unit. Do not disable Android System, System UI, Settings, permission/security controllers, or the stock launcher.

If a package's meaning or dependencies cannot be verified on your firmware, stop at hiding it.

## 4. Connect ADB from a laptop/PC

Follow the [ADB installation section](INSTALLATION.md#7-advanced-install-over-adb-from-a-laptop) for official Platform Tools, USB authorization or the paired Android 11+ Wireless debugging method.

Check your connection before any command:

~~~bash
adb devices
adb shell getprop ro.product.model
adb shell getprop ro.build.version.sdk
adb shell am get-current-user
~~~

- Confirm the device is the head unit you intend to manage and that adb devices reports the state device (not unauthorized or offline).
- The API level is the actual SDK reported to Android apps; a customized About screen can be misleading.
- Android user 0 is common, but other users are possible. Record the user ID returned by am get-current-user. All examples below use 0 **only as an example**. Replace it if your active user is different.
- Disconnect any other phone/Android device before executing commands, or explicitly select the correct target with adb -s SERIAL. Do not post the serial publicly.

### Identify the exact package

Use the following read-only queries. Replace the sample with the package you have identified in Android App info or a trusted package inspector. Do not guess based on the visible app name.

~~~bash
adb shell pm list packages --user 0
adb shell pm list packages --user 0 -3
adb shell pm list packages --user 0 -s
adb shell pm list packages --user 0 -d
adb shell pm list packages --user 0 -u
adb shell pm path com.example.optionalapp
adb shell dumpsys package com.example.optionalapp
~~~

These list installed packages, third-party packages, system packages, disabled packages and packages known to the installer for that user, respectively; path and dumpsys provide further details. A package being third-party or installed under /data/app does not automatically make it safe to remove. Updated system apps can also be under /data/app. Review permissions, purpose, and the vendor documentation. Read pm help on older firmware if an option is unsupported.

Optionally save a local list for reference:

~~~bash
adb shell pm list packages --user 0 -u > stereo-packages-before.txt
adb shell pm list packages --user 0 -d > stereo-disabled-before.txt
~~~

This only records package names; it does not save app data or a restorable system image. Do not upload these files publicly if they reveal personal information.

### Disable the optional app first (recommended)

The package com.example.optionalapp is a **fictional placeholder**, not a real target. Replace it with the verified complete package name of an optional app and use the correct current user. Run only one command at a time.

~~~bash
adb shell pm disable-user --user 0 com.example.optionalapp
~~~

If successful, Android normally reports a disabled-user state. Confirm with:

~~~bash
adb shell pm list packages --user 0 -d
~~~

Test the head unit while parked: factory Home and Settings, audio volume/routing, FM radio, USB media, navigation, Bluetooth calls, ignition sleep/wake, reverse-camera/parking display and steering-wheel controls (if applicable, with the vehicle safely stationary). If anything changes or fails, undo immediately:

~~~bash
adb shell pm enable --user 0 com.example.optionalapp
~~~

If it reports SecurityException, unauthorized, Unknown package, or another failure, do not escalate to root, force removal, or repeat it against different packages. Check the target, user and package or stop. After re-enabling, the app may need to be opened or the unit restarted normally.

### Remove a verified nonessential preinstalled app for the current user (optional)

Only if the exact app is verified nonessential, disabling has already proved safe on this firmware, and you have a recovery route should you consider per-user removal. This is more disruptive than disabling; retaining app data is not guaranteed and some vendor firmware blocks the operation.

~~~bash
adb shell pm uninstall -k --user 0 com.example.optionalapp
~~~

- The --user argument restricts the requested removal to that Android user. For a preinstalled system package, the system partition copy remains. The -k flag requests retaining the app's data/cache; it is **not** a backup or a guarantee that data will survive.
- To remove associated data for a clearly optional app, the ordinary uninstall command without -k can be used, but assume app preferences/data will be lost. This is not needed if disabling is sufficient.
- For ordinary user-installed applications, prefer the normal Android uninstaller. A per-user uninstalled app without an existing APK may require downloading the original from its official source again.

**Restore a still-present preinstalled package:**

~~~bash
adb shell cmd package install-existing --user 0 com.example.optionalapp
adb shell pm enable --user 0 com.example.optionalapp
~~~

Where the version's cmd package interface is unavailable, its pm shell command may expose:

~~~bash
adb shell pm install-existing --user 0 com.example.optionalapp
~~~

Run the appropriate install-existing command only once, then enable the package if needed. It works only while Android still has that package installed in the system or known as an existing package. It does not download an APK, guarantee data recovery, or restore removed system files. If restoration is not supported or fails, seek the vendor's documented recovery route; do not experiment with firmware deleting or flashing.

## 5. Using an Android phone instead of a laptop

You can use an Android phone as an ADB host with a compatible USB OTG adapter and a legitimate ADB client such as [Bugjaeger Mobile ADB](https://play.google.com/store/apps/details?id=eu.sisik.hackendebug) from Roman Sisik. Refer to the [phone ADB setup](INSTALLATION.md#8-advanced-install-using-an-android-phone-as-adb-host-no-laptop), [official Bugjaeger FAQ](https://sisik.eu/bugjaeger_faq) and [paired Wi-Fi guide](https://sisik.eu/blog/android/bugjaeger/connect-wifi).

1. Install the ADB client on your Android phone.
2. Enable debugging on the stereo, connect through a manufacturer-supported USB device/debug port with the phone in host mode, and approve both the USB access request on the phone and the trusted debugging authorization prompt on the stereo. Or pair Android 11+ Wireless debugging on a private local network as supported by the client. Do not use unsecured legacy network ADB.
3. Confirm the selected target is the stereo, not the phone or a different device.
4. Open the client's **remote interactive shell**. In this shell you are already executing on the stereo; omit the adb shell prefix from the laptop commands. Verify with read-only commands first.

~~~sh
getprop ro.product.model
getprop ro.build.version.sdk
am get-current-user
pm list packages --user 0 -s
pm path com.example.optionalapp
~~~

5. After verifying the package and active user, disable only that known optional app, test the stereo and restore if needed.

~~~sh
pm disable-user --user 0 com.example.optionalapp
~~~

Undo:

~~~sh
pm enable --user 0 com.example.optionalapp
~~~

For optional per-user removal and restore, use the same safeguards as the laptop method:

~~~sh
pm uninstall -k --user 0 com.example.optionalapp
~~~

Restore the existing system copy, if still available:

~~~sh
cmd package install-existing --user 0 com.example.optionalapp
pm enable --user 0 com.example.optionalapp
~~~

Do not paste disable and restore operations together. Run individual commands only as needed. Do not use the placeholders unchanged, or apply the examples to an arbitrary list of packages. If the head unit cannot expose a supported debugging connection, use Settings or DashCore's hidden apps feature instead.

## 6. After changes: verify and secure the device

1. Test the car's factory controls and DashCore with the vehicle stationary. Restore any disabled app that affects them. If uncertain, keep the optional app enabled and simply hide it.
2. Check after a normal reboot/ACC cycle, only when safely parked. Restore immediately if the unit's default Home, audio or other features are affected.
3. Recheck the amount of available memory in Android settings if desired. A cached-process reading is not the same as foreground/peak RAM. Do not repeatedly force-stop or clear all apps to chase "free RAM."
4. Disconnect ADB, turn off USB/Wireless debugging, revoke this computer/phone's authorization or forget the paired device when no longer needed, and do not leave an ADB network port open. Keep your record of what you changed.

**No root required for the documented, Android-approved operations.** The actual availability and reversibility of per-user changes depend on firmware and user state. No package has been removed or disabled by DashCore automatically. The instructions are not a verified universal debloat list; they describe how an authorized owner can manage a genuinely optional app.

## References

- [Google Android help: disable preinstalled apps](https://support.google.com/android/answer/13627571)
- [Android Developers: ADB and package manager commands](https://developer.android.com/tools/adb)
- [Android Developers: on-device developer options](https://developer.android.com/studio/debug/dev-options)
- [AOSP package-manager shell command reference implementation](https://android.googlesource.com/platform/frameworks/base/+/master/services/core/java/com/android/server/pm/PackageManagerShellCommand.java)
- [Bugjaeger setup FAQ](https://sisik.eu/bugjaeger_faq)
- [Install DashCore](INSTALLATION.md)

For support, include your head-unit model/firmware family, actual Android API, and the exact package name you are considering in a [GitHub issue](https://github.com/Stinger0512/DashCore/issues). Do not share personal information, full device identifiers, pairing codes or network credentials.
