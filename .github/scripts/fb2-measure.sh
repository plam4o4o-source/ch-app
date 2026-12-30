#!/usr/bin/env bash
# Сравнение: 1.2.67 (old), новата с изключени отчети (new) и с включени (on). Подредени на блокове, за да не пречи загряването.
set -u
P=org.chyavorec.app; mkdir -p out; R=out/measure.txt; : > $R
say() { echo "$*" | tee -a $R; }
adb root > /dev/null; sleep 3; adb wait-for-device
D=/data/data/$P/files/datastore
# настройките: началното представяне е минало, отчетите — изключени/включени
adb install -r app/build/outputs/apk/prod/debug/app-prod-debug.apk > /dev/null
adb shell pm grant $P android.permission.POST_NOTIFICATIONS
adb shell am start -W -n $P/.MainActivity > /dev/null; sleep 20
adb shell uiautomator dump /sdcard/u.xml > /dev/null 2>&1; adb pull /sdcard/u.xml out/u.xml > /dev/null 2>&1
XY=$(python3 -c "
import re
s=open('out/u.xml',encoding='utf8').read()
m=re.search(r'text=\"Пропусни[^\"]*\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"',s) or re.search(r'text=\"Skip[^\"]*\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"',s)
print((int(m[1])+int(m[3]))//2,(int(m[2])+int(m[4]))//2) if m else None" 2>/dev/null)
say "представяне: [$XY]"; [ -n "$XY" ] && [ "$XY" != None ] && adb shell input tap $XY; sleep 10
adb exec-out cat $D/settings.preferences_pb > off.pb
adb shell am broadcast -n $P/.firebase.CrashTestReceiver --es kind consent > /dev/null; sleep 4
adb exec-out cat $D/settings.preferences_pb > on.pb; say "настройки: $(stat -c %s off.pb on.pb | tr '\n' ' ')"
adb uninstall $P > /dev/null
adb install -r old.apk > /dev/null; adb shell pm grant $P android.permission.POST_NOTIFICATIONS
adb shell am start -W -n $P/.MainActivity > /dev/null; sleep 25
use() { # вид
  local a=new.apk s=off.pb; [ "$1" = old ] && a=old.apk; [ "$1" = on ] && s=on.pb
  adb install -r $a > /dev/null || say "ГРЕШКА при инсталиране $1"; adb shell am force-stop $P
  U=$(adb shell stat -c %u /data/data/$P | tr -d '\r'); adb push $s $D/settings.preferences_pb > /dev/null; adb shell "chown $U:$U $D/settings.preferences_pb; chmod 600 $D/settings.preferences_pb; restorecon $D/settings.preferences_pb"
  adb shell am start -W -n $P/.MainActivity > /dev/null; sleep 15; adb shell am force-stop $P
  adb shell cmd package compile -m speed-profile -f $P > /dev/null
}
ticks() { adb shell "cat /proc/$1/stat" | awk '{print $14+$15}'; }
for round in 1 2 3 4; do for v in old new on; do
  use $v; adb shell "dumpsys battery unplug; dumpsys batterystats --reset" > /dev/null 2>&1
  for i in $(seq 8); do
    adb shell am force-stop $P; sleep 2
    echo "cold $v $(adb shell am start -W -n $P/.MainActivity | tr -d '\r' | sed -n 's/TotalTime: //p')" >> $R; sleep 5
    adb shell input keyevent BACK; sleep 1; adb shell input keyevent HOME; sleep 2
    echo "warm $v $(adb shell am start -W -n $P/.MainActivity | tr -d '\r' | sed -n 's/TotalTime: //p')" >> $R; sleep 2
  done
  adb shell am force-stop $P; sleep 1; adb shell am start -W -n $P/.MainActivity > /dev/null; sleep 20
  PID=$(adb shell pidof $P | tr -d '\r')
  echo "cpu20 $v $(ticks $PID)" >> $R
  echo "pss $v $(adb shell dumpsys meminfo $P | tr -d '\r' | awk '/TOTAL PSS:/{print $3; exit}')" >> $R
  echo "threads $v $(adb shell ls /proc/$PID/task | wc -l)" >> $R
  adb shell input keyevent HOME; sleep 20; A=$(ticks $PID); sleep 60; echo "bg60 $v $(( $(ticks $PID) - A ))" >> $R
  echo "power $v $(adb shell dumpsys batterystats --usage $P 2>/dev/null | tr -d '\r' | grep -i "UID u0a$((U-10000)):" | head -1 | sed 's/fg:.*//' | awk '{print $3}')" >> $R
  adb shell dumpsys battery reset > /dev/null
done; done
use on; say "сривове: $(adb logcat -d | grep -c 'FATAL EXCEPTION')"; adb logcat -d | grep -A8 "FATAL EXCEPTION" | head -20
# обновяване от старата към новата със запазени данни
adb uninstall $P > /dev/null; adb install old.apk > /dev/null; adb shell am start -W -n $P/.MainActivity > /dev/null; sleep 20
adb shell am force-stop $P; adb install -r new.apk > /dev/null; adb logcat -c; adb shell am start -W -n $P/.MainActivity | grep -E "Status|TotalTime" | tr -d '\r' | tee -a $R; sleep 15
say "обновяване от 1.2.67: сривове $(adb logcat -d | grep -c 'FATAL EXCEPTION'), процеси $(adb shell pidof $P | wc -w)"
python3 - <<'PY' | tee -a out/summary.txt
import collections,statistics as s
d=collections.defaultdict(list)
for l in open('out/measure.txt'):
    p=l.split()
    if len(p)==3 and p[1] in('old','new','on'):
        try: d[p[0],p[1]].append(float(p[2]))
        except ValueError: pass
for k in ('cold','warm','cpu20','pss','threads','bg60','power'):
    print(k,*(f"{v}: медиана {s.median(x):.4g} средно {s.mean(x):.4g} ±{s.pstdev(x):.3g} n={len(x)};" for v in('old','new','on') if (x:=d[k,v])))
PY
exit 0
