#!/usr/bin/env bash
# Втори етап: съгласие, сривове, ANR, почистен текст, дистанционни настройки. $1 — API ниво.
set -u
API=$1; P=org.chyavorec.app; mkdir -p out; R=out/fb2.txt; echo "== Сривове и настройки · API $API" > $R
say() { echo "$*" | tee -a $R; }
adb root > /dev/null; sleep 3; adb wait-for-device
adb install -r app/build/outputs/apk/prod/debug/app-prod-debug.apk > /dev/null
adb install -r app/build/outputs/apk/androidTest/prod/debug/app-prod-debug-androidTest.apk > /dev/null
[ "$API" -ge 33 ] && adb shell pm grant $P android.permission.POST_NOTIFICATIONS
adb shell settings put global hide_error_dialogs 1
for t in FirebaseCrashlytics TRuntime.CctTransportBackend FirebaseSessions FirebasePerformance; do adb shell setprop log.tag.$t DEBUG; done
start() { adb shell am start -W -n $P/.MainActivity > /dev/null; sleep "${1:-12}"; }
kind() { adb shell am broadcast -n $P/.firebase.CrashTestReceiver --es kind "$1" > /dev/null; sleep "${2:-4}"; }
log() { adb logcat -d | tr -d '\r'; }
sent() { log | grep -c "report successfully enqueued"; }
up() { log | grep "CctTransportBackend" | grep -c "Status Code: 200"; }
files() { adb shell "find /data/data/$P/files -path '*crashlytics*' -type f 2>/dev/null" | tr -d '\r'; }
adb logcat -c
say "-- без съгласие"
start 20; kind nonfatal; kind crash 6; start 15
say "изпратени отчети: $(sent), качвания към Google: $(up), записи на сесии: $(log | grep -ci 'Session Event\|Successfully logged Session')"
say "файлове на Crashlytics: $(files | wc -l)"
adb logcat -c
say "-- със съгласие"
kind consent; adb shell am force-stop $P; start 20
say "изпратено след включването (трябва 0 — старите се трият): $(sent)"
kind nonfatal 5
L=$(files); say "записана грешка: $(echo "$L" | grep -c '/event')"
HIT=$(for f in $L; do adb exec-out cat "$f" | (gzip -dcf 2>/dev/null || cat) | grep -a -c '1234567\|pin=0000\|/api/test'; done | awk '{s+=$1} END{print s+0}'); say "следи от номера и адреса в записаното: $HIT"
say "видът на грешката е записан: $(for f in $L; do adb exec-out cat "$f" | (gzip -dcf 2>/dev/null || cat) | grep -a -c 'IllegalState'; done | awk '{s+=$1} END{print s+0}')"
kind crash 8; start 25; say "след срив — изпратени: $(sent), качвания: $(up)"
HIT=$(for f in $(files); do adb exec-out cat "$f" | (gzip -dcf 2>/dev/null || cat) | grep -a -c '1234567\|pin=0000'; done | awk '{s+=$1} END{print s+0}'); say "следи след срива: $HIT"
if [ "$API" -ge 30 ]; then
  N=$(sent); say "множител на времето: [$(adb shell getprop ro.hw_timeout_multiplier | tr -d '\r')], процес [$(adb shell pidof $P | wc -w)]"
  adb shell am broadcast -f 0x10000000 -n $P/.firebase.CrashTestReceiver --es kind anr > /dev/null & sleep 2
  for _ in 1 2 3; do timeout 8 adb shell input tap 300 900; done; sleep 40
  log | grep -iE "anr|not respond|timed? ?out|Timeout of broadcast|Killing .*$P" | grep -iE "$P|broadcast|input" | cut -c1-200 | tail -8 | tee -a $R
  say "ANR в дневника: $(log | grep -c "ANR in $P"), прозорец на фокус: $(adb shell dumpsys window | tr -d '\r' | grep -m1 mCurrentFocus | grep -c $P)"
  say "ANR записан от системата: $(adb shell dumpsys activity exit-info $P | grep -c 'reason=6')"
  adb shell am force-stop $P; start 25; say "след ANR — нови отчети: $(( $(sent) - N ))"
fi
say "измервания (имена): $(log | grep -o 'Logging trace metric: [a-z_]*\|Logging network request trace: [^ ]*' | sort | uniq -c | tr '\n' ';')"
log | grep -i 'FirebasePerformance' | grep -oE 'https?://[^ ,)?]+' | sort | uniq -c | head -12 | tee -a $R
say "-- отказ"
kind withdraw; adb logcat -c; adb shell am force-stop $P; start 15; kind nonfatal; kind crash 6; start 15
say "след отказа — изпратени: $(sent), качвания: $(up)"
log | grep 'FirebaseCrashlytics' | grep -iE 'collection|report|unsent|disabled|enabled' | cut -c1-170 | sed -E 's/[0-9a-f]{24,}/***/Ig' | head -14 | tee -a $R
say "-- дистанционни настройки"
timeout 300 adb shell am instrument -w -r -e class org.chyavorec.app.RemoteRealTest $P.test/androidx.test.runner.AndroidJUnitRunner 2>&1 | grep -oE "REAL=.*|^OK .*|^FAILURES.*" | tee -a $R
say "измервания при принудително зареждане: $(log | grep -oE 'Logging (trace metric: [a-z_]*|network request trace: [^ ]*)' | sort | uniq -c | tr '\n' ';')"
adb shell "svc wifi disable; svc data disable"; sleep 5; adb logcat -c; adb shell am force-stop $P; start 15
say "без мрежа: сривове $(log | grep -c 'FATAL EXCEPTION'), процес [$(adb shell pidof $P | wc -w)]"
adb shell "svc wifi enable; svc data enable"; sleep 15
log | grep -A12 "FATAL EXCEPTION" | grep -v "Проба" | head -20
adb uninstall $P > /dev/null
exit 0
