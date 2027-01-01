#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
if command -v javac >/dev/null; then J=(javac); else J=(java -m jdk.compiler/com.sun.tools.javac.Main); fi
"${J[@]}" -d "$tmp" tests/SourceCheck.java
java -cp "$tmp" SourceCheck app/src/main/java
"${J[@]}" -source 8 -target 8 -Xlint:-options -d "$tmp" app/src/main/java/com/drivelite/launcher/DashboardLogic.java app/src/main/java/com/drivelite/launcher/UpdatePolicy.java app/src/main/java/com/drivelite/launcher/MediaPolicy.java app/src/main/java/com/drivelite/launcher/JancarPolicy.java app/src/main/java/com/drivelite/launcher/MusicCompatibility.java app/src/main/java/com/drivelite/launcher/StartupPolicy.java app/src/main/java/com/drivelite/launcher/EssentialPolicy.java tests/LogicTest.java
java -cp "$tmp" com.drivelite.launcher.LogicTest
python3 - <<'PY'
import xml.etree.ElementTree as ET
from pathlib import Path
files=list(Path("app/src/main").rglob("*.xml"))
for p in files: ET.parse(p)
manifest=ET.parse("app/src/main/AndroidManifest.xml").getroot()
ns="{http://schemas.android.com/apk/res/android}"
perms={x.attrib[ns+"name"] for x in manifest.findall("uses-permission")}
assert "android.permission.INTERNET" in perms
assert "android.permission.ACCESS_BACKGROUND_LOCATION" not in perms
assert "android.permission.QUERY_ALL_PACKAGES" not in perms
assert "android.permission.SYSTEM_ALERT_WINDOW" not in perms
assert "android.permission.REQUEST_INSTALL_PACKAGES" in perms
assert "android.permission.CHANGE_WIFI_STATE" in perms
assert "android.permission.BLUETOOTH_CONNECT" in perms
assert "android.permission.WRITE_SECURE_SETTINGS" not in perms
provider=manifest.find("application/provider")
assert provider.attrib[ns+"exported"]=="false"
assert provider.attrib[ns+"grantUriPermissions"]=="true"
assert provider.attrib[ns+"authorities"]=="com.drivelite.launcher.updatefile"
assert "android.permission.WRITE_SETTINGS" not in perms
assert "android.permission.ACCESS_FINE_LOCATION" not in perms
a=manifest.find("application/activity")
assert a.attrib[ns+"name"]==".MainActivity"
filters=[{c.attrib[ns+"name"] for c in f.findall("category")} for f in a.findall("intent-filter")]
assert any("android.intent.category.HOME" in cats and "android.intent.category.DEFAULT" in cats for cats in filters)
assert any("android.intent.category.LAUNCHER" in cats for cats in filters)
assert "minSdk 21" in Path("app/build.gradle").read_text()
assert "versionName '0.6.3'" in Path("app/build.gradle").read_text()
assert "versionCode 10" in Path("app/build.gradle").read_text()
main=Path("app/src/main/java/com/drivelite/launcher/MainActivity.java").read_text()
assert "showPanel(" not in main and "refreshNotifications(" not in main
assert "SYSTEM_UI_FLAG_IMMERSIVE_STICKY" in main and "BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE" in main
more=main[main.index("private void showMore("):main.index("private Set<String> hiddenApps(")]
assert 'item(list,"folder","File Manager"' not in more and 'item(list,"apps","Hidden apps"' not in more
assert 'Checking for update…' in main and "ProgressBar progress" in main
assert 'MediaPolicy.defaultMediaPackage(key)' in main and "migrateMediaShortcuts()" in main
monitor=Path("app/src/main/java/com/drivelite/launcher/MediaMonitor.java").read_text()
assert "onMetadataChanged" in monitor and "onPlaybackStateChanged" in monitor and "removeOnActiveSessionsChangedListener" in monitor
resume=Path("app/src/main/java/com/drivelite/launcher/MediaResume.java").read_text()
assert "setPackage(pkg)" in resume and "setComponent(" in resume and "KEYCODE_MEDIA_PLAY" in resume
assert "dispatchMediaKeyEvent" not in resume
assert "android.permission.RECEIVE_BOOT_COMPLETED" in perms
receiver=manifest.find("application/receiver")
assert receiver.attrib[ns+"name"]==".StartupReceiver" and receiver.attrib[ns+"exported"]=="false"
assert {a.attrib[ns+"name"] for a in receiver.findall("intent-filter/action")}=={"android.intent.action.BOOT_COMPLETED","android.intent.action.MY_PACKAGE_REPLACED"}
assert manifest.find("application").attrib[ns+"label"]=="DashCore"
assert 'label(carName()' in main and "DashboardLogic.carName" in main
header=main[main.index("LinearLayout header=row();"):main.index("root.addView(header")]
assert header.count("iconButton(")==3
assert 'HomeSetup.request(this,HOME_ROLE_REQUEST)' in main
handoff=Path("app/src/main/java/com/drivelite/launcher/MediaHandoff.java").read_text()
assert '12000' in handoff and 'pkg.equals(c.getPackageName())' in handoff and 'if (stopped || sent' in handoff
assert 'dispatchMediaKeyEvent' not in handoff and 'ACTION_SCREEN_ON' not in main
settings=main[main.index("private void showSettings("):main.index("private String installedVersion(")]
assert settings.count('"Screensaver"')==1 and settings.count('"Brightness"')==1
assert "Settings.ACTION_DISPLAY_SETTINGS" in settings and "Launcher brightness" not in settings
assert "App shortcuts" not in settings and "RAM diagnostics" not in settings
assert "chooseMusicPlayer(true)" in main and "chooseOfflinePlayer" in main and "offlineSelected" in main
access=Path("app/src/main/java/com/drivelite/launcher/MediaAccess.java").read_text()
buttons=Path("app/src/main/java/com/drivelite/launcher/MediaButtons.java").read_text()
transport=main[main.index("private void transport("):main.index("private boolean openForResume(")]
assert "isNotificationListenerAccessGranted" in access and '"enabled_notification_listeners"' in access
assert "requestRebind" in access and "30000L" in access and "Build.VERSION.SDK_INT<24" in access
assert 'if(MediaAccess.instance==null)' not in transport and 'if(needsMusicPermission())' in transport
assert transport.index("MediaButtons.send")<transport.index("if(needsMusicPermission())")
assert "MediaButtons.session(controller,preferred,action)" in transport
assert "setPackage(pkg)" in buttons and "setComponent(target)" in buttons and "KEYCODE_MEDIA_PLAY_PAUSE" in buttons
assert "info.exported&&info.enabled" in buttons and "pkg.equals(info.packageName)" in buttons
assert "dispatchMediaKeyEvent" not in buttons and "ACTION_DOWN" in buttons and "ACTION_UP" in buttons
assert "getActiveSessions(access)" in monitor and "isSubscribed()" in monitor
assert "MediaAccess.instance==null" not in main[main.index("private void ensureMediaListening()"):main.index("private void stopMediaListening()")]
bridge=Path("app/src/main/java/com/drivelite/launcher/JancarMediaClient.java").read_text()
assert 'jancarSelected()' in transport and transport.index('jancar.command(action')<transport.index('MediaButtons.send')
assert 'com.jancar.services' in bridge and '".media.MediaService"' in bridge and 'MEDIA.equals(binder.getInterfaceDescriptor())' in bridge
assert 'REGISTER=5, UNREGISTER=6, ACTIVE=7, REQUEST=22' in bridge
assert 'int active=active(b)' in bridge and 'JancarPolicy.command(active,c.lastState,action)' in bridge
assert 'Binder.getCallingUid()!=uid' in bridge and 'data.enforceInterface(CALLBACK)' in bridge
assert 'createByteArray' not in bridge and 'Bitmap' not in bridge and 'HandlerThread' not in bridge
assert 'app.unbindService(c)' in bridge and 'UNREGISTER,c.callback' in bridge and 'if(!live&&registered)' in bridge
assert 'new JancarMediaClient(this,ui,appWorker' in main
assert 'if(jancarSelected())jancar.start();else jancar.stop();' in main
assert 'if(jancar!=null)jancar.stop();' in main
assert 'controller==null&&jancarSelected()&&jancar!=null&&jancar.hasLocal()' in main
assert 'ISystem' not in bridge and 'ICar' not in bridge and 'startService(' not in bridge
assert 'com.jancar.services' in {x.attrib[ns+"name"] for x in manifest.findall("queries/package")}
assert len(manifest.findall("application/service"))==1
assert "showSaverSettings()" in main and "saverPreview" in main and '.remove("brightness")' in main
client=Path("app/src/main/java/com/drivelite/launcher/UpdateClient.java").read_text()
assert 'optBoolean("prerelease",false)' in client and "UpdatePolicy.assetName(tag)" in client
assert "UpdatePolicy.withRepositoryFallback" in client and "UpdatePolicy.assetRank(tag,name)" in client
assert "UpdatePolicy.digestMatches" in client and "verifyArchive(context,temp,release.version())" in client
assert "APK signing key differs from installed app" in client
assert "com.drivelite.launcher" in Path("app/build.gradle").read_text()
assert manifest.find("application/service").attrib[ns+"label"]=="DashCore music controls"
assert 'musicSourceButton("Online",false)' in main and 'musicSourceButton("Offline",true)' in main
assert 'case "essential":showEssentialApps();break;' in main and '"Essential apps"' in settings
assert 'ESSENTIAL_PERMISSION_REQUEST' in main and 'ESSENTIAL_INSTALL_REQUEST' in main
assert 'Intent.EXTRA_RETURN_RESULT,true' in main and 'UpdateFileProvider.ESSENTIAL_URI' in main
assert 'cancelEssentialDownload()' in main and 'updateWorker.submit(' in main
essential=Path("app/src/main/java/com/drivelite/launcher/EssentialClient.java").read_text()
assert 'verifyArchive(context,temp,app)' in essential and 'UpdatePolicy.digestMatches' in essential
assert 'app.pkg.equals(info.packageName)' in essential and 'Build.SUPPORTED_ABIS' in essential
assert 'Thread.currentThread().isInterrupted()' in essential and 'EssentialPolicy.MAX_APK' in essential
assert 'new ZipFile(file)' in essential and 'info.signatures.length==0' in essential
assert 'connectVia(asset.url)' in essential and 'optBoolean("prerelease",false)' in essential
assert 'RoadDeck' not in main
assert Path("LICENSE").read_bytes()==Path("app/src/main/assets/LICENSE.txt").read_bytes()
assert "Copyright (c) 2026 Shivansh Singh" in Path("LICENSE").read_text()
print(f"PASS: {len(files)} XML files; HOME/LAUNCHER, permission, compact settings, branding, media, relaunch, stable update and license checks")
PY
