#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
if command -v javac >/dev/null; then J=(javac); else J=(java -m jdk.compiler/com.sun.tools.javac.Main); fi
"${J[@]}" -d "$tmp" tests/SourceCheck.java
java -cp "$tmp" SourceCheck app/src/main/java
"${J[@]}" -source 8 -target 8 -Xlint:-options -d "$tmp" app/src/main/java/com/drivelite/launcher/DashboardLogic.java tests/LogicTest.java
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
assert "android.permission.REQUEST_INSTALL_PACKAGES" not in perms
assert "android.permission.WRITE_SETTINGS" not in perms
assert "android.permission.ACCESS_FINE_LOCATION" not in perms
a=manifest.find("application/activity")
assert a.attrib[ns+"name"]==".MainActivity"
filters=[{c.attrib[ns+"name"] for c in f.findall("category")} for f in a.findall("intent-filter")]
assert any("android.intent.category.HOME" in cats and "android.intent.category.DEFAULT" in cats for cats in filters)
assert any("android.intent.category.LAUNCHER" in cats for cats in filters)
assert "minSdk 21" in Path("app/build.gradle").read_text()
assert "versionName '0.1'" in Path("app/build.gradle").read_text()
print(f"PASS: {len(files)} XML files, HOME/LAUNCHER filters, minimum SDK and permission checks")
PY
