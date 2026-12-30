#!/usr/bin/env bash
# Истинският Firebase проект, без изпращане. $1 — API ниво.
set -u
P=org.chyavorec.app; mkdir -p out
[ "${REAL:-0}" = 1 ] || { echo "няма тайна GOOGLE_SERVICES_JSON" | tee out/results.txt; exit 0; }
adb install -r app/build/outputs/apk/prod/debug/app-prod-debug.apk > /dev/null
adb install -r app/build/outputs/apk/androidTest/prod/debug/app-prod-debug-androidTest.apk > /dev/null
[ "$1" -ge 33 ] && adb shell pm grant $P android.permission.POST_NOTIFICATIONS
echo "API $1" > out/results.txt
timeout 400 adb shell am instrument -w -r -e class org.chyavorec.app.FirebaseRealTest $P.test/androidx.test.runner.AndroidJUnitRunner > out/raw.txt 2>&1
grep -oE "REAL=.*|^OK .*|^FAILURES.*|^Tests run.*" out/raw.txt | tee -a out/results.txt
exit 0
