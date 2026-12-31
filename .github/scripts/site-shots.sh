#!/usr/bin/env bash
# Екрани за phdigital.eu (1.2.68) на емулатор: „Начало“, известие за новина, отворената новина. $1 — API ниво.
# Известието се подава вътре в емулатора — нищо не минава през Google и не стига до никого.
set -u
API=$1; P=org.chyavorec.app; mkdir -p out; say() { echo "$*" | tee -a out/results.txt; }
adb root > /dev/null; sleep 3; adb wait-for-device
adb shell setprop persist.sys.timezone Europe/Sofia
adb shell "setprop persist.sys.locale bg-BG; stop; sleep 2; start"; sleep 15
for _ in $(seq 60); do [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1 ] && adb shell pm path android > /dev/null 2>&1 && break; sleep 3; done; sleep 15
adb shell "settings put global auto_time 0; date $(date +%m%d)1205 > /dev/null; settings put global hide_error_dialogs 1"
say "API $API · $(adb shell date) · $(adb shell wm size | tr -d '\r')"
adb install -r app/build/outputs/apk/prod/debug/app-prod-debug.apk > /dev/null
[ "$API" -ge 33 ] && adb shell pm grant $P android.permission.POST_NOTIFICATIONS
curl -s https://chyavorec.org/data/news.json > out/news.json; ID=$(jq -r '.[0].id' out/news.json); TITLE=$(jq -r '.[0].title' out/news.json); say "новина: $TITLE"
demo() { adb shell am broadcast -a com.android.systemui.demo -e command "$@" > /dev/null; }
adb shell settings put global sysui_demo_allowed 1
bar() { demo enter; demo clock -e hhmm 1205; demo battery -e level 100 -e plugged false; demo network -e wifi show -e level 4 -e fully true; demo notifications -e visible false; sleep 1; }
shot() { adb exec-out screencap -p > "out/$1.png"; say "$1 $(stat -c %s out/$1.png)"; }
find_xy() {
  adb shell uiautomator dump /sdcard/u.xml > /dev/null 2>&1; adb pull /sdcard/u.xml u.xml > /dev/null 2>&1
  python3 - "$1" u.xml <<'PY'
import re,sys
for m in re.finditer(r'<node[^>]*text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',open(sys.argv[2],encoding='utf8').read()):
    if m.group(1).startswith(sys.argv[1]): print((int(m[2])+int(m[4]))//2,(int(m[3])+int(m[5]))//2); break
PY
}
adb shell am start -W -n $P/.MainActivity > /dev/null; sleep 20
XY=$(find_xy "Пропусни"); say "представяне: [$XY]"; [ -n "$XY" ] && adb shell input tap $XY; sleep 20
bar; shot 1-home; adb shell input swipe 540 1700 540 900 600; sleep 4; shot 1b-home-more
adb shell input keyevent HOME; sleep 2; demo exit; adb shell service call notification 1 > /dev/null
adb shell "am broadcast -a com.google.android.c2dm.intent.RECEIVE -n $P/com.google.firebase.iid.FirebaseInstanceIdReceiver --es from /topics/x --es google.message_id m$RANDOM$RANDOM --es google.delivered_priority high --es v 1 --es type news --es id '$ID' --es sendId s9 --es title '$TITLE' --es body 'x' --es sentAt $(adb shell date -u +%Y-%m-%dT%H:%M:%SZ | tr -d '\r') --es resend 1" > /dev/null 2>&1
sleep 12; adb shell input keyevent SLEEP; sleep 4; adb shell input keyevent WAKEUP; sleep 4; shot 2-lock
adb shell wm dismiss-keyguard; sleep 3; adb shell cmd statusbar expand-notifications; sleep 5; shot 3-shade
XY=$(find_xy "${TITLE:0:20}"); say "известие: [$XY]"; [ -n "$XY" ] && adb shell input tap $XY; sleep 18; bar; shot 4-article
say "сривове: $(adb logcat -d | grep -A2 'FATAL EXCEPTION' | grep -c "Process: $P")"
exit 0
