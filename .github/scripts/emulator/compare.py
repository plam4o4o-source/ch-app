#!/usr/bin/env python3
"""
Предишната и новата версия една до друга на един емулатор (emulator-check.yml, вход `previous`): студен, топъл и
горещ старт, плавност при превъртане, памет и затворени екрани, които остават в нея, процесор (на екрана, в покой и на
заден план), трафик и място на телефона.

Двете се редуват (предишна, нова, нова, предишна): иначе разликата може да е от загряването на емулатора. Двете са
сглобени на една машина, с един ключ и с профила си (speed-profile, както след инсталиране от Google Play).
Числата са за сравнение помежду им — на истински телефон са други. $1 — версията на Android.
"""
import json
import re
import statistics
import sys
import time

from audit import open_catalog_book, proxy
from emu import *  # noqa: F403

API = int(sys.argv[1].split(".")[0]) if len(sys.argv) > 1 else 36  # и „37.0“
ROUNDS = ("previous", "new", "new", "previous")
COLD, WARM, HOT, IDLE, BOOKS_OPENED = 10, 8, 8, 20, 15
# Име → (надпис, единица, по-малкото е по-добро)
METRICS = {
    "cold": ("студен старт до първия кадър", "ms"), "full": ("студен старт до пълното съдържание", "ms"),
    "warm": ("топъл старт", "ms"), "hot": ("горещ старт", "ms"),
    "home_p50": ("„Начало“, кадър: медиана", "ms"), "home_p90": ("„Начало“, кадър: 90 %", "ms"), "home_p99": ("„Начало“, кадър: 99 %", "ms"),
    "home_jank": ("„Начало“, накъсани кадри", "%"),
    "cat_p50": ("каталог, кадър: медиана", "ms"), "cat_p90": ("каталог, кадър: 90 %", "ms"), "cat_p99": ("каталог, кадър: 99 %", "ms"),
    "cat_jank": ("каталог, накъсани кадри", "%"),
    "scroll_cpu": ("процесор за превъртанията", "s"), "idle_cpu": (f"процесор в покой на „Начало“ за {IDLE} s", "s"),
    "idle_frames": (f"кадри в покой на „Начало“ за {IDLE} s", "бр."), "back_cpu": (f"процесор на заден план за {IDLE} s", "s"),
    "pss": ("памет на екрана (PSS)", "MB"), "java": ("  от нея Java", "MB"), "native": ("  от нея native", "MB"),
    "graphics": ("  от нея графика", "MB"), "code": ("  от нея код", "MB"), "back_pss": ("памет на заден план (PSS)", "MB"),
    "screens": (f"живи екрани след {WARM} нови отваряния на приложението", "бр."),
    "kept": (f"памет (Java), задържана след {BOOKS_OPENED} отворени и затворени книги", "MB"),
    "first_kb": ("трафик при първото пускане", "KB"), "first_calls": ("връзки при първото пускане", "бр."),
    "next_kb": ("трафик при следващо пускане", "KB"), "next_calls": ("връзки при следващо пускане", "бр."),
    "app_mb": ("инсталирано приложение", "MB"), "data_mb": ("данни и кеш след пускането", "MB"),
    "alarms": ("поставени аларми", "бр."), "jobs": ("поставени задачи", "бр."),
}
got = {v: {m: [] for m in METRICS} for v in dict.fromkeys(ROUNDS)}
hosts = {}


def add(version, name, value):
    if value is not None:
        got[version][name].append(float(value))


def frames(version, prefix, words):
    """Осем бързи плъзгания по [words]; кадрите — от самата система (gfxinfo)."""
    tab(words)
    time.sleep(2)
    if words is CATALOG and not wait(RESULTS, 40):
        print(f"   {version}: каталогът не се показа", flush=True)
        return
    sh(f"dumpsys gfxinfo {PKG} reset")
    cpu = cpu_seconds()
    swipe_up(4, 130)
    swipe_down(4, 130)
    out = sh(f"dumpsys gfxinfo {PKG}")
    for name, pattern in (("p50", r"50th percentile: (\d+)ms"), ("p90", r"90th percentile: (\d+)ms"), ("p99", r"99th percentile: (\d+)ms"), ("jank", r"Janky frames: \d+ \(([\d.]+)%\)")):
        m = re.search(pattern, out)
        add(version, f"{prefix}_{name}", m and m[1])
    return cpu_seconds() - cpu


def after_cleaning():
    """Принудително чистене на паметта, после: (живи екрани, памет на Java в MB). Задържан затворен екран би останал в броя."""
    for _ in range(2):
        sh(f"kill -10 {pid()}")
        time.sleep(3)
    m = re.search(r"\bActivities:\s+(\d+)", sh(f"dumpsys meminfo {PKG}"))
    return m and m[1], memory().get("java")


def books(version):
    """Една и съща книга — отворена и затворена много пъти: паметта след това трябва да е същата."""
    # След измерването на плавността списъкът може да е малко под началото си и броят на резултатите да не се вижда.
    tab(CATALOG)
    for _ in range(6):
        if find(RESULTS):
            break
        swipe_down()
    assert open_catalog_book(), "няма книга"
    key("KEYCODE_BACK", 2)
    row = find(RESULTS)
    assert row, "каталогът не се върна"
    w, h = size()
    _, had = after_cleaning()
    for i in range(BOOKS_OPENED):
        sh(f"input tap {w // 2} {min(row.box[3] + 70, h - 120)}")
        time.sleep(1.6)
        assert i or find(BACK), "докосването не отвори книга"
        key("KEYCODE_BACK", 1.2)
    _, left = after_cleaning()
    add(version, "kept", left - had if had and left else None)


def cold(version):
    sh(f"am force-stop {PKG}; sync; echo 3 > /proc/sys/vm/drop_caches")
    time.sleep(1.5)
    sh("logcat -c")
    add(version, "cold", start())
    end = time.time() + 15
    while time.time() < end:
        m = re.search(rf"Fully drawn {re.escape(PKG)}/.*?\+(?:(\d+)s)?(\d+)ms", sh("logcat -d -s ActivityTaskManager:I ActivityManager:I"))
        if m:
            return add(version, "full", int(m[1] or 0) * 1000 + int(m[2]))
        time.sleep(0.5)


def one(version, proxy):
    run("adb", "uninstall", PKG)
    install(version, "-g")
    # Първо пускане: всичко се тегли за пръв път.
    proxy.on()
    proxy.reset()
    start()
    assert welcome(), "началният екран не се показа"
    proxy.quiet()
    add(version, "first_kb", sum(proxy.bytes.values()) / 1024)
    add(version, "first_calls", sum(proxy.calls.values()))
    hosts.setdefault(version, proxy.table())
    for words in (CATALOG, NEWS, MY, MORE, HOME):
        tab(words)
        if words is CATALOG:
            wait(RESULTS, 60)
        time.sleep(2)
    proxy.quiet()
    # Профилът — както го прави Google Play при инсталиране, а системата — през нощта.
    sh(f"am broadcast -a androidx.profileinstaller.action.INSTALL_PROFILE {PKG}/androidx.profileinstaller.ProfileInstallReceiver")
    time.sleep(2)
    compiled = sh(f"cmd package compile -m speed-profile -f {PKG}", timeout=240).strip()
    # Следващо пускане: кешът е пълен.
    sh(f"am force-stop {PKG}")
    proxy.reset()
    start()
    proxy.quiet()
    add(version, "next_kb", sum(proxy.bytes.values()) / 1024)
    add(version, "next_calls", sum(proxy.calls.values()))
    proxy.off()
    add(version, "data_mb", int(sh(f"du -sk {DATA}").split()[0]) / 1024)
    where = sh(f"pm path {PKG} | head -1").strip().removeprefix("package:").rsplit("/", 1)[0]
    add(version, "app_mb", int(sh(f"du -sk {where}").split()[0]) / 1024)
    add(version, "alarms", len(alarms()))
    add(version, "jobs", len(jobs()))
    print(f"   {version}: {compiled}; {proxy.table()}", flush=True)
    # Старт.
    for _ in range(COLD):
        cold(version)
    component = activity()
    for _ in range(WARM):
        # Процесът е жив, екранът се прави наново.
        m = re.search(r"TotalTime: (\d+)", sh(f"am start -W --activity-clear-task -n {component}", timeout=60))
        add(version, "warm", m and m[1])
        time.sleep(2)
    add(version, "screens", after_cleaning()[0])
    for _ in range(HOT):
        key("KEYCODE_HOME", 1.5)
        add(version, "hot", start())
        time.sleep(1)
    # Плавност, процесор, памет.
    used = [x for x in (frames(version, "home", HOME), frames(version, "cat", CATALOG)) if x is not None]
    add(version, "scroll_cpu", sum(used) if len(used) == 2 else None)
    now = memory()
    for part in ("pss", "java", "native", "graphics", "code"):
        add(version, part, now.get(part))
    books(version)
    tab(HOME)
    swipe_down(2)
    time.sleep(6)
    sh(f"dumpsys gfxinfo {PKG} reset")
    cpu = cpu_seconds()
    time.sleep(IDLE)
    add(version, "idle_cpu", cpu_seconds() - cpu)
    m = re.search(r"Total frames rendered: (\d+)", sh(f"dumpsys gfxinfo {PKG}"))
    add(version, "idle_frames", m and m[1])
    key("KEYCODE_HOME", 12)
    cpu = cpu_seconds()
    time.sleep(IDLE)
    add(version, "back_cpu", cpu_seconds() - cpu)
    add(version, "back_pss", memory()["pss"])
    bad = crashes()
    print(f"   {version}: {'без срив' if not bad else bad[0]}", flush=True)
    return not bad


print(f"=== Android {sh('getprop ro.build.version.release').strip()} (API {API}), root: {root()}", flush=True)
# Тук анимациите са включени — те са част от цената.
for scale in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
    sh(f"settings put global {scale} 1")
sh("settings put secure immersive_mode_confirmations confirmed; settings put system screen_off_timeout 1800000; svc power stayon true; logcat -G 16M")
ok = True
for n, version in enumerate(ROUNDS, 1):
    print(f"== {n}/{len(ROUNDS)}: {version}", flush=True)
    try:
        ok &= one(version, proxy)
    except Exception as e:  # noqa: BLE001
        ok = False
        print(f"FAIL {version}: {e!r}\n   на екрана: {' | '.join(t for t in (x.text or x.desc for x in screen()) if t)[:600]}", flush=True)
    finally:
        proxy.off()

print(f"\n| API {API} | предишна | нова | разлика |\n| --- | ---: | ---: | ---: |")
for m, (label, unit) in METRICS.items():
    a, b = got["previous"][m], got["new"][m]
    if not a or not b:
        print(f"| {label} | {'—' if not a else round(statistics.median(a), 1)} | {'—' if not b else round(statistics.median(b), 1)} | |")
        continue
    x, y = statistics.median(a), statistics.median(b)
    show = lambda v, all_: f"{v:.{0 if v >= 100 else 1 if v >= 10 else 2}f} {unit} ({min(all_):.4g}–{max(all_):.4g})"  # noqa: E731
    print(f"| {label} | {show(x, a)} | {show(y, b)} | {f'{(y - x) / x * 100:+.0f} %' if x else '—'} |")
print("\nсървъри при първото пускане:")
for v, t in hosts.items():
    print(f"  {v}: {t}")
with open("out/compare.json", "w", encoding="utf-8") as f:
    json.dump(got, f, ensure_ascii=False, indent=1)
print("JSON " + json.dumps(got, separators=(",", ":")), flush=True)
sys.exit(0 if ok else 1)
