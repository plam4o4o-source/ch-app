#!/usr/bin/env python3
"""
Предишната и новата версия една до друга на един емулатор (emulator-check.yml, вход `previous`): студен, топъл и
горещ старт, плавност при превъртане, памет и затворени екрани, които остават в нея, процесор (на екрана, в покой и на
заден план), трафик и място на телефона.

Първото минаване само загрява емулатора и не се брои (в него всичко е по-бавно). После двете се редуват — предишна,
нова, нова, предишна: постепенната промяна в бързината на машината се пада по равно. Сглобени са на една машина, с един
ключ и с профила си (speed-profile, както след инсталиране от Google Play).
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
COLD, WARM, HOT, IDLE, BOOKS_OPENED = 16, 10, 10, 20, 15
# Име → (надпис, единица, по-малкото е по-добро)
METRICS = {
    "cold": ("студен старт до първия кадър", "ms"), "full": ("студен старт до пълното съдържание", "ms"),
    "warm": ("топъл старт", "ms"), "hot": ("горещ старт", "ms"),
    "home_p50": ("„Начало“, кадър: медиана", "ms"), "home_p90": ("„Начало“, кадър: 90 %", "ms"), "home_p99": ("„Начало“, кадър: 99 %", "ms"),
    "home_jank": ("„Начало“, накъсани кадри", "%"),
    "cat_p50": ("каталог, кадър: медиана", "ms"), "cat_p90": ("каталог, кадър: 90 %", "ms"), "cat_p99": ("каталог, кадър: 99 %", "ms"),
    "cat_jank": ("каталог, накъсани кадри", "%"),
    "scroll_cpu": ("процесор за превъртанията", "s"), "frame_cpu": ("процесор за един нарисуван кадър", "ms"), "idle_cpu": (f"процесор в покой на „Начало“ за {IDLE} s", "s"),
    "idle_frames": (f"кадри в покой на „Начало“ за {IDLE} s", "бр."), "back_cpu": (f"процесор на заден план за {IDLE} s", "s"),
    "pss": ("памет на екрана (PSS, след чистене)", "MB"), "java": ("  от нея Java", "MB"), "native": ("  от нея native", "MB"),
    "graphics": ("  от нея графика", "MB"), "code": ("  от нея код", "MB"), "back_pss": ("памет на заден план (PSS, след чистене)", "MB"),
    "screens": (f"живи екрани след {WARM} нови отваряния на приложението", "бр."),
    "kept": (f"обекти (Java), задържани след още {BOOKS_OPENED} отворени и затворени книги", "KB"),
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
    """Седем бързи плъзгания по [words]; кадрите — от самата система (gfxinfo). Връща (процесор, нарисувани кадри)."""
    tab(words)
    time.sleep(2)
    top = None
    if words is CATALOG:
        head = wait(RESULTS, 40)
        if not head:
            print(f"   {version}: каталогът не се показа", flush=True)
            return
        top = head.box[1] + 10  # над списъка са закованите търсене и филтри
    sh(f"dumpsys gfxinfo {PKG} reset")
    cpu = cpu_seconds()
    swipe_up(4, 130, top)
    swipe_down(3, 130, top)  # едно по-малко: най-горе плъзгането надолу опреснява — то не е за тази мярка
    out = sh(f"dumpsys gfxinfo {PKG}")
    for name, pattern in (("p50", r"50th percentile: (\d+)ms"), ("p90", r"90th percentile: (\d+)ms"), ("p99", r"99th percentile: (\d+)ms"), ("jank", r"Janky frames: \d+ \(([\d.]+)%\)")):
        m = re.search(pattern, out)
        add(version, f"{prefix}_{name}", m and m[1])
    m = re.search(r"Total frames rendered: (\d+)", out)
    return cpu_seconds() - cpu, int(m[1]) if m else 0


def clean():
    """Принудително чистене на паметта: без него частта на Java зависи от това кога системата е чистила последно."""
    for _ in range(2):
        sh(f"kill -10 {pid()}")
        time.sleep(3)


def after_cleaning():
    """Чистене, после: (живи екрани, заетото от живи обекти в Java, KB). Задържаното остава в тях."""
    clean()
    out = sh(f"dumpsys meminfo {PKG}")
    activities, heap = re.search(r"\bActivities:\s+(\d+)", out), re.search(r"^\s*Dalvik Heap\s+([\d ]+)$", out, re.M)
    return activities and activities[1], heap and int(heap[1].split()[-2])


def books(version):
    """Една и съща книга — отворена и затворена много пъти: от едно време нататък паметта вече не бива да расте."""
    tab(CATALOG)
    assert wait(RESULTS, 15), "докосването на отворения раздел не върна каталога в началото"
    assert open_catalog_book(), "няма книга"
    key("KEYCODE_BACK", 2)
    row = find(RESULTS)
    assert row, "каталогът не се върна"
    w, h = size()
    seen = []
    for _ in range(2):  # първият кръг пълни кешовете; мери се вторият
        for i in range(BOOKS_OPENED):
            sh(f"input tap {w // 2} {min(row.box[3] + 70, h - 120)}")
            time.sleep(1.6)
            assert i or find(BACK), "докосването не отвори книга"
            key("KEYCODE_BACK", 1.2)
        assert find(RESULTS), "след затварянето на книгите каталогът не е на екрана"
        seen.append(after_cleaning()[1])
    add(version, "kept", seen[1] - seen[0] if all(seen) else None)
    print(f"   {version}: живи обекти след {BOOKS_OPENED} и {2 * BOOKS_OPENED} книги: {seen} KB", flush=True)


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


def one(version, proxy, brief=False):
    """Едно минаване; [brief] — без паметта и покоя (за загряването)."""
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
    if len(used) == 2:
        # Повече процесор може да значи и повече нарисувани кадри (по-плавно) — затова и на кадър.
        cpu, drawn = map(sum, zip(*used))
        add(version, "scroll_cpu", cpu)
        add(version, "frame_cpu", cpu / drawn * 1000 if drawn else None)
    if brief:
        return True
    clean()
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
    clean()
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
for n, version in enumerate((ROUNDS[0], *ROUNDS)):
    print(f"== {n}/{len(ROUNDS)}: {version}{'' if n else ' (загряване, не се брои)'}", flush=True)
    try:
        ok &= one(version, proxy, brief=n == 0)
        if n == 0:
            for values in got[version].values():
                values.clear()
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
