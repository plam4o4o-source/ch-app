#!/usr/bin/env python3
"""
Звънчето за проява в предишната и в новата версия (emulator-check.yml, вход `previous`): приложение, което системата
държи в строг фонов режим, заспал телефон (Doze) и Battery Saver. Колко след обещания час идва напомнянето?
Поставя се през самия екран на проявата; нищо не се изпраща. $1 — версията на Android.
"""
import sys
import time

from audit import API, bell_in_restricted_mode, prepare, set_bell
from emu import *  # noqa: F403

prepare()
came = {}
for version in ("previous", "new"):
    print(f"== {version}", flush=True)
    try:
        run("adb", "uninstall", PKG)
        install(version, "-g")
        start()
        assert welcome(), "началният екран не се показа"
        time.sleep(6)
        assert set_bell(), "няма бъдеща проява със звънче"
        rows = snapshot(f"bell-{version}")["tables"]["event_reminders"]
        # Спряното приложение губи алармите си; отварянето ги поставя наново — после то остава на заден план.
        start()
        wait(HOME, 30)
        time.sleep(15)
        now = int(sh("date +%s"))
        came[version] = bell_in_restricted_mode(rows, patience=420 if version == "previous" else 720)
        sh(f"date @{now + 900}; settings put global auto_time 1")
    except Exception as e:  # noqa: BLE001
        print(f"FAIL {version}: {e!r}\n   на екрана: {' | '.join(t for t in (x.text or x.desc for x in screen()) if t)[:600]}", flush=True)
words = {v: "не е измерено" if v not in came else "не дойде" if came[v] is None else f"{came[v]:+d} s" for v in ("previous", "new")}
print(f"=== API {API}: звънчето спрямо часа — предишна версия: {words['previous']}; нова: {words['new']}", flush=True)
sys.exit(0 if came.get("new") is not None and abs(came["new"]) <= 60 else 1)
