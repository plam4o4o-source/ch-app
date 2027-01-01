#!/usr/bin/env python3
"""
Звънчето за проява в предишната и в новата версия (emulator-check.yml, вход `previous`): приложение, което системата
държи в строг фонов режим, заспал телефон (Doze) и Battery Saver. Колко след обещания час идва напомнянето?

Часовникът се мести, преди звънчето да се постави, и нататък времето тече истински: системата отброява отлагането на
задачите (предишната версия) в изминало време — преместен после, часовникът би приближил само алармата на новата.
Поставя се през самия екран на проявата; нищо не се изпраща. $1 — версията на Android.
"""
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


prepare()
fresh("new")
bell = snapshot("bell")["tables"]["event_reminders"][0]
title, at = bell["title"], bell["remindAtMillis"] // 1000
print(f"   звънче за „{title[:60]}“", flush=True)
came = {}
for version in ("previous", "new"):
    print(f"== {version}", flush=True)
    try:
        sh("settings put global auto_time 0")
        set_clock(at - LEAD)
        fresh(version)
        left = at - int(sh("date +%s"))
        assert left > 60, f"не остана време: {left} s"
        print(f"   поставено {left} s преди часа; аларми: {alarms()}; задачи: {len(jobs())}", flush=True)
        state = fall_asleep()
        came[version] = wait_bell(title, at, AFTER)
        print(f"   {state}; в лентата: {notices()}", flush=True)
    except Exception as e:  # noqa: BLE001
        print(f"FAIL {version}: {e!r}\n   на екрана: {' | '.join(t for t in (x.text or x.desc for x in screen()) if t)[:600]}", flush=True)
    wake_up()
sh("settings put global auto_time 1")
words = {v: "не е измерено" if v not in came else f"не дойде до {AFTER} s след него" if came[v] is None else f"{came[v]:+d} s" for v in ("previous", "new")}
print(f"=== API {API}: звънчето спрямо часа — предишна версия: {words['previous']}; нова: {words['new']}", flush=True)
# Единствената аларма за деня може да излезе малко по-рано заедно с чужда — тогава не се чака до часа.
sys.exit(0 if came.get("new") is not None and -LEAD < came["new"] <= 60 else 1)
