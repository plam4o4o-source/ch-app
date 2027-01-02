#!/usr/bin/env python3
"""
Звънчето за проява в предишната и в новата версия (emulator-check.yml, вход `previous`): приложение, което системата
държи в строг фонов режим, заспал телефон (Doze) и Battery Saver. Колко след обещания час идва напомнянето?

Часовникът се мести, преди звънчето да се постави, и нататък времето тече истински: системата отброява отлагането на
задачите (предишната версия) в изминало време — преместен после, часовникът би приближил само алармата на новата.
Поставя се през самия екран на проявата; нищо не се изпраща. $1 — версията на Android.
"""
import os
import shutil
import sqlite3
import sys
import time

from audit import API, fall_asleep, prepare, set_bell, set_clock, wait_bell, wake_up
from emu import *  # noqa: F403

LEAD, AFTER = 7 * 60, 6 * 60  # s преди и след обещания час


def fresh(version):
    run("adb", "uninstall", PKG)
    install(version, "-g")
    start()
    assert welcome(), "началният екран не се показа"
    time.sleep(6)
    assert set_bell(), "няма бъдеща проява със звънче"


def bells(at):
    """Звънчетата в базата, без приложението да се спира: спирането маха и алармите му."""
    sh(f"rm -rf /data/local/tmp/bell; mkdir -p /data/local/tmp/bell; cp {DATA}/databases/* /data/local/tmp/bell/; chmod -R a+rX /data/local/tmp/bell")
    shutil.rmtree("out/bell", ignore_errors=True)
    run("adb", "pull", "/data/local/tmp/bell", "out/bell")
    for name in sorted(os.listdir("out/bell")):
        if name.endswith(".db"):
            db = sqlite3.connect(f"out/bell/{name}")
            try:
                return [(t[:40], ms // 1000 - at) for t, ms in db.execute("select title, remindAtMillis from event_reminders")]
            except sqlite3.Error:
                continue
            finally:
                db.close()
    return []


prepare()
fresh("new")
bell = snapshot("bell")["tables"]["event_reminders"][0]
title, at = bell["title"], bell["remindAtMillis"] // 1000
print(f"   звънче за „{title[:60]}“", flush=True)
came = {}
t0 = time.time()


def state(when):
    print("\n      ".join([f"   [{time.time() - t0:5.0f} s, {int(sh('date +%s')) - at:+d} s] {when}: режим {sh(f'am get-standby-bucket {PKG}').strip()}, Doze {sh('dumpsys deviceidle get deep').strip()}"] + alarm_policies("org.chyavorec.app.action")), flush=True)


for turn, version in enumerate(("new", "new")):
    print(f"== {version} {turn}", flush=True)
    try:
        sh("settings put global auto_time 0")
        set_clock(at - LEAD)
        state("преди инсталирането")
        fresh(version)
        left = at - int(sh("date +%s"))
        print(f"   поставено {left} s преди часа; аларми: {alarms()}; задачи: {len(jobs())}", flush=True)
        print(f"   звънчета (секунди спрямо часа): {bells(at)}", flush=True)
        state("преди съня")
        sh("logcat -b events -c; logcat -c")
        print(f"   {fall_asleep()}", flush=True)
        if turn:
            sh("settings put global low_power 0")
            print("   този път — без Battery Saver", flush=True)
        state("заспал")
        while int(sh("date +%s")) < at + 240:
            time.sleep(25)
            state("чака")
            if any(title[:40] in text for _, text in notices()):
                came[turn] = int(sh("date +%s")) - at
                break
        print(f"   в лентата: {notices()}", flush=True)
        print("\n      ".join(["   системата:"] + system_log()), flush=True)
        print("\n      ".join(["   приложението:"] + [x[:260] for x in sh("logcat -d -v time").splitlines() if any(w in x for w in (PKG, "AlarmManager", "chyavorec"))][-60:]), flush=True)
        stats = sh("dumpsys alarm", timeout=60).splitlines()
        for i, x in enumerate(stats):
            if f":{PKG} " in x and "wake" in x:
                print("   броене:", " | ".join(y.strip() for y in stats[i:i + 8])[:900], flush=True)
    except Exception as e:  # noqa: BLE001
        print(f"FAIL {version}: {e!r}\n   на екрана: {' | '.join(t for t in (x.text or x.desc for x in screen()) if t)[:600]}", flush=True)
    wake_up()
    time.sleep(8)
    print(f"   след събуждането: {notices()}", flush=True)
sh("settings put global auto_time 1")
print(f"=== API {API}: {came}", flush=True)
