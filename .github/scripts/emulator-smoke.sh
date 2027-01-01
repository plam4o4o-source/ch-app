#!/usr/bin/env bash
# Кратка проверка на емулатор (emulator-check.yml): всяко APK от apks/ се инсталира, тръгва студено и
# остава на екрана без срив и без „не отговаря“, и след завъртане, и след връщане от заден план.
# $1 — версията на Android (само за имената). Снимките и логът — в out/.
set -uo pipefail
API=${1:-?}
mkdir -p out
FAIL=0
bad() { echo "::error::API $API, $PKG: $1"; FAIL=1; }

AAPT2=$(find "$ANDROID_HOME/build-tools" -name aapt2 | sort -V | tail -1)
for apk in apks/*.apk; do
  PKG=$("$AAPT2" dump packagename "$apk")
  echo "== API $API: $PKG ($(basename "$apk"))"
  adb logcat -c
  if ! adb install -r -g "$apk" > /dev/null; then bad "не се инсталира"; continue; fi
  ACT=$(adb shell cmd package resolve-activity --brief -c android.intent.category.LAUNCHER "$PKG" | tail -1 | tr -d '\r')
  adb shell am start -W -n "$ACT" | tee "out/$API-$PKG-start.txt"
  for step in start rotate background; do
    case $step in
      rotate)
        adb shell settings put system accelerometer_rotation 0
        adb shell settings put system user_rotation 1
        sleep 4
        adb shell settings put system user_rotation 0 ;;
      background)
        adb shell input keyevent KEYCODE_HOME
        sleep 2
        adb shell am start -W -n "$ACT" > /dev/null ;;
    esac
    sleep 8
    adb exec-out screencap -p > "out/$API-$PKG-$step.png"
    [ -n "$(adb shell pidof "$PKG" | tr -d '\r')" ] || bad "не работи след „${step}“"
    TOP=$(adb shell dumpsys activity activities | grep 'ResumedActivity')
    grep -qF "$PKG" <<< "$TOP" || bad "не е на екрана след „${step}“"
  done
  adb logcat -d > "out/$API-$PKG-logcat.txt"
  if grep -E "FATAL EXCEPTION|ANR in $PKG" -A 12 "out/$API-$PKG-logcat.txt" | grep -F "$PKG"; then bad "срив или „не отговаря“ в лога"; fi
  adb uninstall "$PKG" > /dev/null
done
[ "$FAIL" -eq 0 ] && echo "API $API: OK"
exit "$FAIL"
