#!/usr/bin/env python3
"""
Проверка на истински Android (emulator-check.yml, вход `previous` — предишното издание със същия временен ключ):
обновяване със запазени данни, спрян процес, малко памет, без интернет, недостъпен сайт, бавна връзка, строг фонов
режим с напомняне навреме, отказани известия, завъртане и таблет, екрани в покой, без отчети без съгласие.

Данните се създават в предишната версия през самите екрани — измислен номер на карта, книга, звънче, тъмна тема.
Нищо не се изпраща: без вход, без заявления, без въпрос към изкуствен интелект. $1 — версията на Android.
Редовете PASS/FAIL/SKIP са резултатът; снимките и данните остават в out/.
"""
import glob
import json
import re
import sys
import time

import emu
from emu import *  # noqa: F403

API = int(sys.argv[1].split(".")[0]) if len(sys.argv) > 1 else 36  # и „37.0“
CARD = "BP2026"
SITE = "chyavorec.org"
SEARCH, BOOKS = ("Search books", "Търси книга"), ("Books", "Книги")
UPCOMING = ("Upcoming events", "Предстоящи събития")
# Отчетите за сривове и за бързина са само при съгласие, а статистика и реклами няма изобщо.
# Служебните записи (кога е проверявано, какво е показано) се сменят сами; изборът на човека — не.
OWN_NOTES = re.compile(r"last_|_at$|_until$|_log$|interval|signature|_code$|_id$|_ids$|push_|digest_(baseline|last|shown)|background_setup|event_bells|"
                       r"loan_reminder|notified|traces|evicted|initialized|morning_sync|dismissed|asked|returns?_|perf|misses|checks", re.I)
LIBRARIES = re.compile(r"xml:(com\.google|androidx|FirebaseApp|WebView|com\.crashlytics)|PersistedInstallation|firebase", re.I)
NO_CONSENT = re.compile(r"crashlytics|firebaselogging|app-measurement|google-analytics|doubleclick|googleads|googlesyndication")
results = []


def report(ok, name, detail=""):
    word = {True: "PASS", False: "FAIL", None: "SKIP"}[ok]
    results.append((word, name))
    print(f"{word} API {API} | {name}{' — ' + str(detail)[:900] if detail != '' else ''}", flush=True)
    if not ok:
        shot(f"{word.lower()}-{len(results)}")
        print("   на екрана:", " | ".join(t for t in (n.text or n.desc for n in screen()) if t)[:700], flush=True)


def shot(name):
    with open(f"out/{API}-{name}.png", "wb") as f:
        f.write(run("adb", "exec-out", "screencap", "-p", text=False))


def alive(name):
    bad = crashes()
    report(bool(pid()) and on_screen() and not bad, name, bad[0] if bad else "")


def step(f):
    """Грешка в една стъпка не спира останалите."""
    print(f"== {f.__doc__.strip()}", flush=True)
    try:
        f()
    except Exception as e:  # noqa: BLE001
        report(False, f.__name__, repr(e))


def rows_below(y, nodes=None):
    """Широките докосваеми части под [y] (редове на книги, прояви), отгоре надолу."""
    w, h = size()
    rows = [n for n in nodes or screen() if n.clickable and n.pkg == PKG and n.box[1] >= y and n.box[3] <= h * 0.93 and n.box[2] - n.box[0] > w * 0.5 and n.box[3] - n.box[1] > 60]
    return sorted(rows, key=lambda n: n.box[1])


def first_clickable_below(y):
    return next(iter(rows_below(y)), None)


def open_catalog_book():
    """Отваря първата книга в каталога и връща заглавието ѝ — надписа, който го има и в реда, и на страницата ѝ."""
    tab(CATALOG)
    head = wait(RESULTS, 60)
    assert head, "каталогът не се зареди"
    row = first_clickable_below(head.box[3])
    assert row, "няма книга под заглавката"
    listed = {row.text} | {n.text for n in screen() if n.pkg == PKG and n.inside(row)}
    tap(row)
    assert wait(BACK, 15), "страницата на книгата не се отвори"
    time.sleep(1.5)
    both = [n for n in screen() if n.pkg == PKG and n.text and n.text in listed]
    return max(both, key=lambda n: n.box[3] - n.box[1]).text if both else ""


def open_book_from_search():
    """Книга от търсенето на „Начало“: при връщане там то се разгръща пак — затова не бива да закрие „Начало“ от известие."""
    tab(HOME)
    assert press(SEARCH, 30, part=True), "полето за търсене го няма"
    time.sleep(2)
    sh("input text 12")
    time.sleep(3)
    chip = press(BOOKS, 10)
    assert chip, "търсенето не се разгърна"
    time.sleep(2)
    row = first_clickable_below(chip.box[3])
    assert row, "няма намерена книга"
    tap(row)
    time.sleep(2)
    nodes = screen()
    assert find(BACK, nodes) and not find(BOOKS, nodes), "книгата не се отвори"


def set_bells(count=1, title=None):
    """Звънче на първите [count] прояви, които го предлагат; [title] — само на тази. Връща колко са сложени."""
    tab(NEWS)
    if not press(CALENDAR, 20):
        return 0
    time.sleep(4)
    done, seen = 0, set()
    for _ in range(8):
        nodes = screen()
        head = find(CALENDAR, nodes)
        for row in rows_below(head.box[3] + 20, nodes) if head else []:
            label = " ".join([row.text, row.desc] + [n.text for n in nodes if n.inside(row)]).strip()
            if label in seen or title and title not in label:
                continue
            seen.add(label)
            tap(row)
            if not wait(BACK, 8):
                continue
            bell = scroll_to(("Remind me", "Напомни ми"), 2)
            if bell:
                tap(bell)
                time.sleep(1.5)
                done += bool(find(("Remove reminder", "Премахни напомнянето")))
            key("KEYCODE_BACK", 1.5)
            if done == count or title:
                return done
        swipe_up()
    return done


# ——— Обновяване от предишната версия ———

before = {}


def old_version_data():
    """Предишната версия: въведение, карта, „Искам да прочета“, звънче, тъмна тема"""
    global before
    install("previous", "-g")
    version = sh(f"dumpsys package {PKG} | grep -m1 versionCode").strip()
    start()
    assert welcome(), "началният екран не се показа"
    time.sleep(6)
    # Читателска карта без вход (пази се шифрована с ключ от Android Keystore).
    tab(MY)
    card = scroll_to(("Card", "Карта", "Library card", "Читателска карта"), 3)
    assert card, "няма „Карта“ в „Моето“"
    tap(card)
    field = None
    for _ in range(10):
        field = next((n for n in sorted(screen(), key=lambda n: n.box[1]) if n.cls.endswith("EditText")), None)
        if field:
            break
        time.sleep(1)
    assert field, "няма поле за номера"
    tap(field)
    sh(f"input text {CARD}")
    time.sleep(1)
    if "mInputShown=true" in sh("dumpsys input_method | grep -m1 mInputShown"):
        key("KEYCODE_BACK")
    press(("Save", "Запази"))
    saved = wait((CARD, "Show card", "Покажи картата"), 15, part=True)
    report(bool(saved), "предишна версия: картата е запазена", version)
    shot("old-card")
    key("KEYCODE_BACK")
    # Книга в „Искам да прочета“.
    open_catalog_book()
    want = scroll_to(("Want to read", "Искам да прочета"), 3)
    assert want, "няма „Искам да прочета“"
    tap(want)
    time.sleep(1.5)
    key("KEYCODE_BACK")
    # Първото е за строгия фонов режим, останалите — за известията, които системата събира под общ ред.
    bells = set_bells(4)
    report(bells > 0 or None, "предишна версия: звънчето е сложено", bells)
    # Тъмна тема.
    tab(MORE)
    settings = scroll_to(("Settings", "Настройки"), 6)
    if settings:
        tap(settings)
        dark = scroll_to(("Dark", "Тъмна"), 4)
        if dark:
            tap(dark)
            time.sleep(1)
    before = snapshot("before")
    rows = {t: len(r) for t, r in before["tables"].items() if isinstance(r, list)}
    report(rows.get("want_to_read", 0) == 1 and "no_backup/secure/card.bin" in before["files"], "предишна версия: данните са на диска", rows)


def update_keeps_everything():
    """Обновяване: нищо запазено не се губи"""
    install("new")
    sh("logcat -c")
    start()
    assert wait(HOME, 45), "началният екран не се показа след обновяването"
    report(find(SKIP) is None, "обновяване: въведението не се показва отново")
    time.sleep(12)
    alive("обновяване: тръгва без срив")
    shot("after-update")
    after = snapshot("after")
    lost, renewed = [], []
    for table, rows in before["tables"].items():
        if not isinstance(rows, list):
            continue
        now = after["tables"].get(table)
        if now is None:
            lost.append(f"таблицата {table}")
            continue
        for r in rows:
            first = next(iter(r))  # ключът на реда
            same = next((n for n in now if n.get(first) == r[first]), None)
            diff = [k for k, v in r.items() if not same or same.get(k) != v]
            # Наличността на книгата се опреснява от каталога — другото в реда е на човека.
            (renewed if same and set(diff) <= {"lastKnownAvailable"} else lost).extend([f"{table}.{k}: {r[k]!r}" for k in diff] if same else [f"{table}: {r}"])
    report(not lost, "обновяване: таблиците на потребителя са същите",
           lost or f"{sum(len(r) for r in before['tables'].values() if isinstance(r, list))} реда; версия {before['tables']['#version']} → {after['tables']['#version']}, {after['tables']['#integrity']}{'; опреснено: ' + str(renewed) if renewed else ''}")
    gone, changed = [], []
    for store, values in before["prefs"].items():
        now = after["prefs"].get(store, {})
        for k, v in values.items():
            if now.get(k) == v:
                continue
            (changed if LIBRARIES.search(store) or OWN_NOTES.search(k) else gone).append(f"{store}/{k}: {str(v)[:60]} → {str(now.get(k))[:60]}")
    report(not gone, "обновяване: изборите в настройките са същите", gone or f"{sum(map(len, before['prefs'].values()))} записа; служебни, сменени от само себе си: {[c.split(':')[0] for c in changed]}")
    user = {f for f in before["files"] if f.startswith(("no_backup/secure/", "files/shevitsa"))}
    report(user <= after["files"], "обновяване: личните файлове са на място", sorted(user - after["files"]) or f"{len(user)} файла")
    # Картата се чете със същия ключ от Keystore и книгата е в списъка.
    start()
    wait(HOME, 30)
    tab(MY)
    time.sleep(1.5)
    card = scroll_to(("Card", "Карта", "Library card", "Читателска карта"), 3)
    if card:
        tap(card)
    report(bool(wait((CARD,), 15, part=True)), "обновяване: номерът на картата се чете")
    shot("new-card")


def one_task():
    """Една карта в „Последни приложения“: от иконата, от връзка към сайта, след „Назад“ и след спиране"""
    def one(name):
        time.sleep(3)
        cards = tasks()
        report(on_screen() and len(cards) == 1, name, cards)

    link = f"am start -W -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d https://{SITE}/news {PKG}"
    sh(f"am force-stop {PKG}")
    start()
    wait(HOME, 30)
    out = sh(link)
    time.sleep(3)
    field = next((n for n in screen() if n.cls.endswith("EditText") and n.pkg == PKG), None)
    report(on_screen() and bool(field), "връзка към сайта: отваря „Новини“ в приложението", " ".join(out.split())[-120:] if not field else "")
    one("връзка към сайта: пак една карта")
    for _ in range(5):
        if not on_screen():
            break
        key("KEYCODE_BACK", 1.5)
    sh(link)
    one("„Назад“ до началния екран и връзка: пак една карта")
    # Както след обновяване: екраните ги няма, картата стои.
    sh(f"am force-stop {PKG}")
    sh(link)
    one("спряно приложение и връзка: пак една карта")
    sh(f"am force-stop {PKG}")
    start()
    one("спряно приложение и иконата: пак една карта")
    # Проява → връзката в края ѝ (публикацията в приложението или сайтът в браузъра) → назад → същата проява.
    tab(NEWS)
    if not press(CALENDAR, 20):
        return report(None, "проява → връзката ѝ: няма „Календар“")
    time.sleep(4)
    row = first_clickable_below(find(CALENDAR).box[3] + 20)
    if not row:
        return report(None, "проява → връзката ѝ: няма прояви")
    tap(row)
    post = ("View the post", "Виж публикацията", "Open on the website", "Отвори в сайта")
    button = scroll_to(post, 4)
    if not button:
        return report(None, "проява → връзката ѝ: няма връзка")
    label = button.text or button.desc
    tap(button)
    time.sleep(5)
    opened = find(post) is None
    where = "в приложението" if on_screen() else "в браузъра"
    for _ in range(4):
        key("KEYCODE_BACK", 2)
        if on_screen() and find(post):
            break
    report(opened and on_screen() and bool(wait(post, 8)), "проява → връзката ѝ → назад: същата проява", f"„{label}“, {where}")
    key("KEYCODE_BACK")


# ——— Android спира приложението; малко памет; завъртане ———

def process_death():
    """Android спира приложението на заден план"""
    start()
    wait(HOME, 30)
    title, old = open_catalog_book(), pid()
    assert title, "заглавието на книгата не се намери"
    key("KEYCODE_HOME", 6)
    sh(f"am kill {PKG}")
    time.sleep(2)
    if pid() == old:
        # Приложението още довършва работа на заден план — както системата при недостиг на памет.
        sh(f"kill -9 {old}")
        time.sleep(2)
    gone = pid() != old
    start()
    time.sleep(5)
    # „Назад“ го има само на страницата на книгата — на „Начало“ и в каталога го няма.
    same = bool(wait((title,), 20)) and find(BACK) is not None
    report(gone and same and pid() != old, "спрян процес: връща се същата книга", f"„{title}“")
    alive("спрян процес: без срив")


def low_memory():
    """Малко памет: системата иска паметта си обратно"""
    had = memory()
    sh(f"am send-trim-memory {PKG} RUNNING_CRITICAL")
    time.sleep(3)
    wanted = memory()
    swipe_up()
    alive("малко памет: на екрана — продължава")
    key("KEYCODE_HOME", 3)
    for level in ("BACKGROUND", "COMPLETE"):
        sh(f"am send-trim-memory {PKG} {level}")
        time.sleep(2)
    hidden = memory()
    start()
    time.sleep(3)
    alive("малко памет: връща се от заден план")
    print(f"   памет (PSS, MB): на екрана {had['pss']:.0f} → след искане {wanted['pss']:.0f} → на заден план {hidden['pss']:.0f}", flush=True)


def rotation():
    """Завъртане и таблет"""
    sh("settings put system accelerometer_rotation 0")
    for turned in (1, 0):
        sh(f"settings put system user_rotation {turned}")
        time.sleep(4)
        alive(f"завъртане: {'легнал' if turned else 'изправен'}")
    key("KEYCODE_BACK")
    was = re.findall(r"(\d+x\d+)", sh("wm size"))[0], re.findall(r"density: (\d+)", sh("wm density"))[0]
    sh("wm size 1600x2560; wm density 320")
    time.sleep(6)
    try:
        start()
        time.sleep(4)
        opened = [names[0] for names in (HOME, CATALOG, NEWS, MY, MORE) if tab(names) and on_screen()]
        report(len(opened) == 5, "таблет 800×1280: всички раздели се отварят", ", ".join(opened))
        alive("таблет 800×1280: без срив")
        shot("tablet")
        sh("settings put system user_rotation 1")
        time.sleep(5)
        alive("таблет, легнал")
        shot("tablet-landscape")
    finally:
        sh("settings put system user_rotation 0; wm size reset; wm density reset")
        time.sleep(6)
    print(f"   екранът е върнат: {was}", flush=True)


def at_rest():
    """В покой: отворен раздел, който никой не пипа, спира да рисува — иначе харчи батерия, докато телефонът стои"""
    scales = ("window_animation_scale", "transition_animation_scale", "animator_duration_scale")
    # В останалите стъпки движенията са изключени; тук са като на обикновен телефон.
    sh(f"am force-stop {PKG}; " + "; ".join(f"settings put global {name} 1" for name in scales))
    try:
        start()
        wait(HOME, 30)
        for name, words in (("Начало", HOME), ("Каталог", CATALOG), ("Новини", NEWS), ("Моето", MY), ("Още", MORE)):
            tab(words)
            sh(f"dumpsys gfxinfo {PKG} reset")
            begun, drawn, still = time.time(), None, 0
            # Десет секунди без нито един нов кадър; самите движения са ограничени до половин минута.
            while still < 2 and time.time() - begun < 70:
                time.sleep(5)
                m = re.search(r"Total frames rendered: (\d+)", sh(f"dumpsys gfxinfo {PKG}"))
                now = m and int(m[1])
                drawn, still = now, still + 1 if m and now == drawn else 0
            report(still == 2, f"в покой: „{name}“ спира да рисува", f"до {max(time.time() - begun - 10, 0):.0f} s, {drawn} кадъра")
    finally:
        sh(f"am force-stop {PKG}; " + "; ".join(f"settings put global {name} 0" for name in scales))


# ——— Мрежата ———

proxy = Proxy()


def offline():
    """Без интернет: запазеното се показва, връзката се връща сама"""
    sh(f"am force-stop {PKG}")
    assert network(False), "мрежата не се изключи"
    try:
        start()
        home = wait(HOME, 30)
        banner = wait(OFFLINE, 20, part=True)
        time.sleep(3)
        shown = [n for n in screen() if n.text and n.pkg == PKG]
        report(bool(home and banner) and len(shown) > 8, "без интернет: началният екран е със запазеното", f"{len(shown)} надписа; „{banner.text or banner.desc if banner else '—'}“")
        shot("offline-home")
        tab(CATALOG)
        report(bool(wait(RESULTS, 20)), "без интернет: каталогът се отваря")
        alive("без интернет: без срив")
    finally:
        network(True)
    gone = False
    end = time.time() + 60
    while time.time() < end and not gone:
        time.sleep(2)
        gone = find(OFFLINE, part=True) is None
    report(gone, "без интернет: след връщането му съобщението изчезва само")


def site_down():
    """Сайтът не отговаря: ясно съобщение и „Опитай отново“"""
    sh(f"pm clear {PKG}")
    proxy.down = {SITE, "raw.githubusercontent.com", "cdn.jsdelivr.net"}
    proxy.on()
    if API >= 33:
        sh(f"pm grant {PKG} android.permission.POST_NOTIFICATIONS")
    try:
        start()
        assert welcome(), "началният екран не се показа"
        tab(NEWS)
        retry, moved = reach(RETRY)
        report(bool(retry), "сайтът не отговаря: има „Опитай отново“", "след превъртане" if moved else "вижда се веднага")
        shot("site-down")
        if moved:
            swipe_down(2)
        lie = find(OFFLINE, part=True)
        report(lie is None, "сайтът не отговаря: не пише, че телефонът е без интернет", lie.text or lie.desc if lie else "")
        tab(CATALOG)
        retry, moved = reach(RETRY)
        report(bool(retry), "каталогът не отговаря: има „Опитай отново“", "след превъртане" if moved else "вижда се веднага")
        alive("сайтът не отговаря: без срив")
        proxy.down = set()
        press(RETRY, 5)
        report(bool(wait(RESULTS, 60)), "каталогът се зарежда след „Опитай отново“")
    finally:
        proxy.down = set()


def slow_network():
    """Бавна връзка (24 KB/s) и чисто инсталиране"""
    sh(f"pm clear {PKG}")
    proxy.speed = 24 * 1024
    proxy.reset()
    sh("logcat -c")
    try:
        start()
        assert welcome(), "началният екран не се показа"
        tab(MORE)
        report(bool(wait(("Settings", "Настройки"), 10) or scroll_to(("Settings", "Настройки"), 5)), "бавна връзка: екраните се отварят, докато се тегли")
        tab(NEWS)
        t = time.time()
        loaded = None
        while time.time() - t < 120 and not loaded:
            loaded = next((n for n in screen() if n.pkg == PKG and re.search(r"\b20\d\d\b", n.text + n.desc)), None)
            time.sleep(1)
        report(bool(loaded), "бавна връзка: новините идват", f"след {time.time() - t:.0f} s")
        alive("бавна връзка: без „не отговаря“")
    finally:
        proxy.speed = None


def no_reports_without_consent():
    """Без съгласие: нито един отчет, статистика или реклама"""
    proxy.reset()
    sh(f"am force-stop {PKG}")
    start()
    wait(HOME, 30)
    for names in (CATALOG, NEWS, MY, MORE, HOME):
        tab(names)
        time.sleep(2)
    time.sleep(15)
    bad = [h for h in proxy.calls if NO_CONSENT.search(h)]
    report(not bad, "без съгласие: няма отчети и статистика", bad or proxy.table())
    flags = {k: v for s, values in snapshot("consent")["prefs"].items() for k, v in values.items() if re.search(r"crashlytics|performance", k, re.I)}
    print(f"   записано за отчетите: {flags}", flush=True)


# ——— Известия и фонов режим ———

def denied_notifications():
    """Отказани известия"""
    if API < 33:
        return report(None, "отказани известия: разрешението е от Android 13")
    sh(f"am force-stop {PKG}; pm revoke {PKG} android.permission.POST_NOTIFICATIONS")
    start()
    wait(HOME, 30)
    time.sleep(3)
    later = find(NOT_NOW + DENY)
    if later:
        tap(later)
    report(wait(HOME, 10) is not None, "отказани известия: приложението работи")
    alive("отказани известия: без срив")


def set_clock(seconds):
    sh(f"date @{seconds}")
    if abs(int(sh("date +%s")) - seconds) > 30:
        sh(time.strftime("date -u %m%d%H%M%Y.%S", time.gmtime(seconds)))
    return int(sh("date +%s"))


def fall_asleep():
    """Строг фонов режим, Battery Saver и заспал телефон (Doze); връща какво казва самата система."""
    if API >= 33:
        sh(f"pm grant {PKG} android.permission.POST_NOTIFICATIONS")
    key("KEYCODE_HOME", 2)
    sh("dumpsys battery unplug")
    sh(f"am set-inactive {PKG} true")
    if API >= 28:
        sh(f"am set-standby-bucket {PKG} {'restricted' if API >= 31 else 'rare'}")
    sh("settings put global low_power 1; input keyevent KEYCODE_SLEEP")
    idle = ""
    for _ in range(5):
        time.sleep(2)
        sh("dumpsys deviceidle force-idle")
        idle = sh("dumpsys deviceidle get deep").strip()
        if idle == "IDLE":
            break
    return f"режим {sh(f'am get-standby-bucket {PKG}').strip() if API >= 28 else '—'}, Doze {idle}"


def wake_up():
    sh("dumpsys deviceidle unforce; dumpsys battery reset; settings put global low_power 0; input keyevent KEYCODE_WAKEUP; wm dismiss-keyguard")
    sh(f"am set-standby-bucket {PKG} active")


def wait_bell(title, at, patience):
    """Колко секунди след обещания час [at] е дошло напомнянето; None — до [patience] s след него го няма."""
    while True:
        now = int(sh("date +%s"))
        # Точно това напомняне: утринното за празник и имен ден идва по същото време.
        if any(title[:40] in text for _, text in notices()):
            return now - at
        if now > at + patience:
            return None
        time.sleep(5)


def old_bells():
    """Звънчетата от предишната версия по реда на часа им: (заглавие, час)."""
    rows = before.get("tables", {}).get("event_reminders")
    return sorted([(r["title"], r["remindAtMillis"] // 1000) for r in rows], key=lambda b: b[1]) if isinstance(rows, list) else []


def together():
    """Android 14+ събира още две известия на приложението под общ ред; по-старите — чак четири."""
    return API >= 34 and len(notices()) > 1


def notice_row(title):
    """Отваря лентата и намира известието с този текст."""
    for _ in range(3):
        sh("cmd statusbar expand-notifications")
        time.sleep(2)
        for _ in range(2):
            item = find((title,), part=True)
            if item:
                return item
            swipe_up()
    return None


def open_notice(title):
    """Докосва точно това известие — събраното под общ ред първо се разгъва със стрелката му. Отвори ли се самата проява?"""
    for _ in range(3):
        item = notice_row(title)
        if item and together():
            arrows = [n for n in screen() if (n.rid.endswith("expand_button") or n.has(("Expand", "Разгъване"))) and not n.has(("Collapse", "Свиване")) and n.box[1] <= item.box[3]]
            if arrows:
                tap(arrows[-1])
                time.sleep(2)
                shot("group-open")
                item = find((title,), part=True) or item
        if item:
            tap(item)
            time.sleep(4)
        if on_screen() and find(BACK):
            break
    sh("cmd statusbar collapse")
    return on_screen() and bool(find(BACK)) and bool(wait((title,), 8, part=True))


def reminder_in_restricted_mode():
    """Звънче, строг фонов режим и заспал телефон: напомнянето идва, макар алармата за деня да е само една"""
    bells = old_bells()
    if not bells:
        return report(None, "напомняне: няма звънче")
    report(any("REMINDER" in a for a in alarms()), "напомняне: има своя аларма в системата", alarms())
    (title, at), now = bells[0], int(sh("date +%s"))
    print(f"   звънче за „{title[:60]}“ след {(at - now) / 3600:.1f} ч.; всички: {len(bells)}", flush=True)
    state = fall_asleep()
    # Часът се мести до минута преди напомнянето (телефонът „преспива“ дните дотогава). Алармите от дните между тях
    # излизат наведнъж — в строгия режим това е единствената възможност на приложението за денонощието.
    sh("logcat -c; settings put global auto_time 0")
    moved = set_clock(at - 45)
    assert abs(moved - at) < 120, f"часът не се премести: {moved} вместо {at - 45}"
    late = wait_bell(title, at, 420)
    print(f"   {state}; в лентата: {notices()}", flush=True)
    wake_up()
    if late is None:
        set_clock(now + 900)
        sh("settings put global auto_time 1")
    report(late is not None and -60 <= late <= 60, "напомняне: идва навреме и при строг фонов режим, Doze и Battery Saver", f"{late:+d} s" if late is not None else "не дойде")
    # Докосването на известието отваря самата проява, в същата карта.
    if late is not None:
        report(open_notice(title[:40]), "напомняне: докосването отваря самата проява")
        report(len(tasks()) == 1, "напомняне: в същата карта", tasks())
        set_clock(now + 900)
        sh("settings put global auto_time 1")


def upcoming_on_home(title, passed):
    """Ред „Предстоящи събития“ на „Начало“: (картата на [title], картата на вече минала проява)."""
    head = scroll_to(UPCOMING, 6, part=True)
    assert head, "на „Начало“ няма „Предстоящи събития“"
    w, h = size()
    for _ in range(3):
        if head.box[3] < h * 0.5:
            break
        # Бавно, без засилване: картите под заглавката да се покажат цели.
        sh(f"input swipe {w // 2} {h * 7 // 10} {w // 2} {h * 45 // 100} 900")
        time.sleep(1)
        head = find(UPCOMING, part=True) or head
    old = find(passed, part=True) if passed else None
    # Картите са една до друга — на малък телефон се вижда само първата.
    for _ in range(5):
        card = find((title,), part=True)
        if card:
            return card, old
        sh(f"input swipe {w * 85 // 100} {head.box[3] + w // 4} {w * 15 // 100} {head.box[3] + w // 4} 400")
        time.sleep(1.2)
    return None, old


def notices_under_one_row():
    """Няколко известия под общ ред на системата (Android 14+): редът отваря „Начало“, разгънатото — точната проява"""
    if API < 34:
        return print("   до Android 13 системата събира чак от четири известия нагоре", flush=True)

    def exact(title):
        report(open_notice(title), "събрани известия: разгънатото отваря точната проява", title)

    def whole_row(title):
        item = notice_row(title)
        assert item, "известието го няма в лентата"
        shot("group")
        tap(item)
        time.sleep(5)
        sh("cmd statusbar collapse")
        nodes = screen()
        label = find(HOME, nodes)
        chosen = [n for n in nodes if n.checked and n.pkg == PKG and (n.has(HOME) or label and label.inside(n))]
        report(on_screen() and bool(chosen) and find(BACK, nodes) is None, "събрани известия: общият ред отваря „Начало“, а не последния екран", f"останали в лентата: {notices()}")
        at = next(hour for name, hour in old_bells() if name.startswith(title))
        passed = tuple(name[:40] for name, hour in old_bells() if hour < at - 24 * 3600)
        card, old = upcoming_on_home(title, passed)
        report(bool(card), "събрани известия: проявата е сред предстоящите на „Начало“", title)
        report(old is None, "събрани известия: миналата вече я няма там", ", ".join(passed))

    # Последният екран е книга — да се види, че не той се показва; втората е отворена от търсенето на „Начало“.
    now, left = int(sh("date +%s")), [(open_catalog_book, exact), (open_book_from_search, whole_row)]
    sh("settings put global auto_time 0")
    try:
        for title, at in old_bells()[1:]:
            if not left:
                break
            leave, check = left[0]
            start()
            wait(HOME, 30)
            try:
                leave()
            except AssertionError as e:
                report(None, "събрани известия: последният екран е друга книга", e)
                open_catalog_book()
            key("KEYCODE_HOME", 2)
            set_clock(at - 45)
            late = wait_bell(title, at, 120)
            print(f"   {title[:40]}: {late} s; в лентата: {notices()}", flush=True)
            if late is not None and together():
                left.pop(0)
                check(title[:40])
                report(len(tasks()) == 1, "събрани известия: в същата карта", tasks())
        if left:
            report(None, f"събрани известия: не се събраха още {len(left)} пъти")
    finally:
        set_clock(now + 900)
        sh("settings put global auto_time 1")


def background_work():
    """Колко пъти приложението би събудило телефона"""
    print(f"   задачи: {len(jobs())}, аларми: {alarms()}", flush=True)
    for line in jobs()[:12]:
        print("   ", line[:160], flush=True)


def main_thread_is_free():
    """Пробният вариант (devDebug): чете ли или пише нещо наше на главната нишка"""
    apk = glob.glob("apks/*dev-debug.apk")
    if not apk:
        return report(None, "главна нишка: няма devDebug (входът tasks: „release devDebug“)")
    sh(f"am force-stop {PKG}")
    assert "Success" in run("adb", "install", "-r", "-g", apk[0], timeout=240)
    emu.PKG = PKG + ".dev"
    try:
        sh("logcat -c")
        start()
        assert welcome(), "началният екран не се показа"
        places = {"старт и „Начало“": None, "каталог": CATALOG, "новини": NEWS, "Моето": MY, "Още": MORE}
        ours, total, read = {}, 0, set()
        for place, words in places.items():
            if words:
                tab(words)
            time.sleep(4)
            swipe_up(2)
            log = sh("logcat -d -s StrictMode:D", timeout=60)
            sh("logcat -c")
            for one in re.split(r"(?=[^\n]*StrictMode policy violation)", log):
                kind = re.search(r"(?:strictmode\.|StrictMode\$StrictMode)(\w+)Violation", one)  # Android 9+ и Android 8
                # „logcat -c“ не чисти винаги (Android 11): вече прочетеното не се брои втори път.
                first = one.split("\n", 1)[0]
                if not kind or first in read:
                    continue
                read.add(first)
                total += 1
                mine = re.search(r"at (org\.chyavorec\.[\w.$]+)\(([\w.]+:\d+|[^)]*)\)", one)
                if mine:
                    ms = re.search(r"~duration=(\d+)", one)
                    at = ours.setdefault(f"{kind[1]} {mine[1].removeprefix('org.chyavorec.')} ({mine[2]}) — {place}", [0, 0])
                    at[0] += 1
                    at[1] = max(at[1], int(ms[1]) if ms else 0)
        for where, (times, ms) in sorted(ours.items(), key=lambda x: -x[1][1]):
            print(f"   ×{times}, до {ms} ms: {where}", flush=True)
        report(not any(w.startswith(("Network", "LeakedClosable")) for w in ours), "главна нишка: няма мрежа и незатворени файлове", f"места с наш код: {len(ours)}, общо записа със системните: {total}")
    finally:
        emu.PKG = PKG
        run("adb", "uninstall", PKG + ".dev")


def prepare():
    print(f"=== Android {sh('getprop ro.build.version.release').strip()} (API {API}), root: {root()}", flush=True)
    sh("settings put secure immersive_mode_confirmations confirmed; settings put system screen_off_timeout 1800000")
    sh("logcat -G 16M; logcat -c")


if __name__ == "__main__":
    prepare()
    for s in (old_version_data, update_keeps_everything, one_task, process_death, low_memory, rotation, at_rest, offline, reminder_in_restricted_mode, notices_under_one_row, background_work,
              denied_notifications, site_down, slow_network, no_reports_without_consent, main_thread_is_free):
        step(s)
    proxy.off()
    bad = crashes()
    if bad:
        print("=== сривове в лога:\n" + "\n---\n".join(bad)[:3000], flush=True)
    failed = [n for w, n in results if w == "FAIL"]
    print(f"=== API {API}: {sum(w == 'PASS' for w, _ in results)} PASS, {len(failed)} FAIL, {sum(w == 'SKIP' for w, _ in results)} SKIP {failed or ''}", flush=True)
    sys.exit(1 if failed else 0)
