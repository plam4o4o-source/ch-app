#!/usr/bin/env bash
# Приемане на известия на емулатор: $1 — API ниво. Резултатът е в out/results.txt.
set -u
API=$1; P=org.chyavorec.app; mkdir -p out
say() { echo "$*" | tee -a out/results.txt; }
adb root > /dev/null; sleep 3; adb wait-for-device
adb shell setprop persist.sys.timezone Europe/Sofia
adb shell "setprop persist.sys.locale bg-BG; stop; sleep 2; start"; sleep 15
for _ in $(seq 60); do [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1 ] && adb shell pm path android > /dev/null 2>&1 && break; sleep 3; done; sleep 15
stop_app() { local p; p=$(adb shell pidof $P | tr -d '\r'); [ -n "$p" ] && adb shell "kill -9 $p"; sleep 3; }
clock() { adb shell "settings put global auto_time 0; date $1 > /dev/null"; }   # ММДДЧЧмм
clock "$(date +%m%d)1200"; say "API $API · $(adb shell date)"
adb install -r app/build/outputs/apk/prod/debug/app-prod-debug.apk > /dev/null
curl -s https://chyavorec.org/data/news.json > out/news.json
ID=$(jq -r '.[0].id' out/news.json); TITLE=$(jq -r '.[0].title' out/news.json)
titles() { adb shell dumpsys notification --noredact 2>/dev/null | tr -d '\r' | awk '/NotificationRecord\(/{p=index($0,"pkg='$P' ")>0} p&&/android.(title|text)=/{print}' | sort | uniq -c; }
shot() { adb exec-out screencap -p > "out/$1.png"; }
# вид, номер, sendId, заглавие, текст, още…
send() {
  local t=$1 i=$2 s=$3 h=$4 b=$5; shift 5
  adb shell "am broadcast -a com.google.android.c2dm.intent.RECEIVE -n $P/com.google.firebase.iid.FirebaseInstanceIdReceiver --es from /topics/x --es google.message_id m$RANDOM$RANDOM --es google.delivered_priority high --es v 1 --es type '$t' --es id '$i' --es sendId '$s' --es title '$h' --es body '$b' --es sentAt $(adb shell date -u +%Y-%m-%dT%H:%M:%SZ | tr -d '\r') $*" > /dev/null 2>&1
  sleep "${WAIT:-6}"
}
has() { titles | grep -qF "$1"; }
ok() { if "${@:2}"; then say "OK    $1"; else say "ГРЕШКА $1"; titles | sed 's/^/        /' | tee -a out/results.txt; fi; }
no() { ! has "$1"; }
one() { [ "$(titles | grep -cF "$1")" = 1 ] && titles | grep -F "$1" | grep -qE '^ *1 '; }

tap() {
  adb shell uiautomator dump /sdcard/u.xml > /dev/null 2>&1; adb pull /sdcard/u.xml "out/$2.xml" > /dev/null 2>&1
  python3 - "$1" "out/$2.xml" <<'PY'
import re,sys
s=open(sys.argv[2],encoding='utf8').read()
for m in re.finditer(r'<node[^>]*text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',s):
    if m.group(1).startswith(sys.argv[1]): print((int(m[2])+int(m[4]))//2,(int(m[3])+int(m[5]))//2); break
PY
}

if [ "$API" -ge 33 ]; then
  adb shell am start -W -n $P/.MainActivity > /dev/null; sleep 6
  WAIT=6 send message denied-1 d1 "Отказано разрешение" "не бива да се вижда" --es priority high
  ok "без разрешение — без известие" no "Отказано разрешение"
  adb shell pm grant $P android.permission.POST_NOTIFICATIONS
fi
adb logcat -c
adb shell am start -W -n $P/.MainActivity | tr -d '\r' | grep TotalTime | tee -a out/results.txt; sleep 15; XY=$(tap "Пропусни" skip); say "начално представяне: [$XY]"; [ -n "$XY" ] && adb shell input tap $XY; sleep 8; shot 1-open
send message fg-1 s1 "Отворено приложение" "Проба на преден план" --es priority high
ok "на преден план" one "Отворено приложение"
adb shell input keyevent HOME; sleep 2
send news "$ID" s2 "$TITLE" "Проба във фон" --es resend 1   # вече видяна при отварянето на приложението
ok "във фон — новина" one "$TITLE"
send news "$ID" s2 "$TITLE" "Проба във фон"; send news "$ID" s2b "$TITLE" "Проба във фон"
ok "повторена доставка — пак едно" one "$TITLE"
stop_app; say "процес след спирането: [$(adb shell pidof $P | tr -d '\r')]"
send event "ev:2027-01-06:богоявление-йордановден" s3 "Богоявление · Йордановден" "6 януари 2027 г."
ok "спрян процес — събитие" one "Богоявление"
send message prob-1 t1 "Пробно" "само за тестови" --es test 1
ok "пробно на обикновен телефон — без известие" no "Пробно"
clock "$(date +%m%d)2330"; stop_app
send message night-1 n1 "Нощно съобщение" "чака сутринта"
ok "23:30 — отложено" no "Нощно съобщение"
send message night-2 n2 "Спешно съобщение" "веднага" --es urgent 1 --es priority high
ok "23:30 — спешното веднага" one "Спешно съобщение"
adb shell dumpsys jobscheduler $P 2>/dev/null | tr -d '\r' | grep -iE "Minimum latency|delay" | sort | uniq | head -5 | sed 's/^/        /' | tee -a out/results.txt
adb shell cmd statusbar expand-notifications; sleep 4; shot 2-shade
# докосване на новината: свиваме, оставяме само нея и отваряме
# чист списък, приложението е спряно, само новината → докосване
clock "$(date +%m%d)1205"; adb shell cmd statusbar collapse; adb shell service call notification 1 > /dev/null; stop_app
send news "$ID" s9 "$TITLE" "Проба" --es resend 1
adb shell cmd statusbar expand-notifications; sleep 4; shot 2b-news
XY=$(tap "${TITLE:0:20}" shade)
if [ -n "$XY" ]; then adb shell input tap $XY; sleep 15; shot 3-opened; adb shell uiautomator dump /sdcard/o.xml > /dev/null 2>&1; adb pull /sdcard/o.xml out/opened.xml > /dev/null 2>&1
  if grep -qF "${TITLE:0:20}" out/opened.xml && grep -q "package=\"$P\"" out/opened.xml; then say "OK    докосването отваря новината"; else say "ГРЕШКА докосването"; fi
else say "?     новината не е на видимо място в списъка (виж 2-shade.png)"; fi
if [ "${REAL:-0}" = 1 ]; then
  adb shell "run-as $P cat files/datastore/settings.preferences_pb" 2>/dev/null | strings | grep -A3 push_topics | tr '\n' ' ' | tee -a out/results.txt; say ""
fi
adb logcat -d > out/logcat.txt
say "сривове: $(grep -c "FATAL EXCEPTION" out/logcat.txt) $(grep -A2 "FATAL EXCEPTION" out/logcat.txt | grep -c "Process: $P")"
grep -E "Process: $P" -A12 out/logcat.txt | head -30 | tee -a out/results.txt
exit 0
