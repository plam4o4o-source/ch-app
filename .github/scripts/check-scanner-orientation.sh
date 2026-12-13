#!/usr/bin/env bash
# Слетият манифест ($1): прозорчето-посредник на скенера на ML Kit (GmsBarcodeScanningDelegateActivity)
# е без заключена ориентация — AndroidManifest.xml маха screenOrientation="portrait" на библиотеката
# (tools:remove). Иначе приложението се завърта вертикално при всяко сканиране на таблет/Chromebook.
set -euo pipefail
M="$1"
python3 - "$M" <<'PY'
import re, sys
xml = open(sys.argv[1], encoding="utf-8").read()
nodes = re.findall(r'<activity\b[^>]*GmsBarcodeScanningDelegateActivity"[^>]*>', xml)
if not nodes:
    print("::error::GmsBarcodeScanningDelegateActivity missing from the merged manifest")
    sys.exit(1)
node = nodes[0]
if "screenOrientation" in node:
    print("::error::The ML Kit scanner activity is still orientation-locked: " + re.sub(r"\s+", " ", node))
    sys.exit(1)
if "configChanges" not in node:
    print("::error::The ML Kit scanner activity has no configChanges (it would be recreated on rotation)")
    sys.exit(1)
print("Scanner activity OK: " + re.sub(r"\s+", " ", node))
PY
