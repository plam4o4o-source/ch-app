"""Общото за сценариите на емулатор (audit.py, bell.py, compare.py): adb, екранът, запазените данни и мрежата през малко прокси."""
import glob
import os
import re
import select
import socket
import sqlite3
import struct
import subprocess
import tarfile
import threading
import time
import xml.etree.ElementTree as ET
from collections import Counter

PKG = "org.chyavorec.app"
os.makedirs("out", exist_ok=True)
DATA = f"/data/data/{PKG}"
PROXY_PORT = 8899

# Надписите, по които се стига до екраните (емулаторът е на английски; имената са от values и values-en).
SKIP = ("Skip", "Пропусни")
NOT_NOW = ("Not now", "Не сега")
DENY = ("Don’t allow", "Don't allow", "Deny", "Не разрешавам")
HOME, CATALOG, NEWS, MY, MORE = ("Home", "Начало"), ("Catalogue", "Каталог"), ("News", "Новини"), ("My library", "My", "Моето"), ("More", "Още")
CALENDAR = ("Calendar", "Календар")
BACK = ("Back", "Назад")
OFFLINE = ("No internet connection", "Няма интернет връзка", "You’re offline", "Няма връзка")
RETRY = ("Try again", "Опитай отново")
RESULTS = re.compile(r"^[1-9][0-9,.\s ]*\s*(results?|резултата?)\b", re.I)


def run(*args, timeout=120, check=False, text=True):
    try:
        r = subprocess.run(args, capture_output=True, timeout=timeout)
    except subprocess.TimeoutExpired:
        return "" if text else b""
    if check and r.returncode:
        raise RuntimeError(f"{' '.join(args)[:200]}: {(r.stderr or r.stdout).decode(errors='replace')[-800:]}")
    return r.stdout.decode(errors="replace") if text else r.stdout


def sh(command, timeout=120):
    return run("adb", "shell", command, timeout=timeout).replace("\r", "")


class Node:
    def __init__(self, e):
        self.text, self.desc, self.rid = e.get("text", ""), e.get("content-desc", ""), e.get("resource-id", "")
        self.cls, self.pkg = e.get("class", ""), e.get("package", "")
        self.clickable, self.checked = e.get("clickable") == "true", "true" in (e.get("checked"), e.get("selected"))
        self.box = tuple(int(x) for x in re.findall(r"-?\d+", e.get("bounds", "[0,0][0,0]")))

    @property
    def area(self):
        return (self.box[2] - self.box[0]) * (self.box[3] - self.box[1])

    def has(self, words):
        """Точно съвпадение с надписа или описанието (или с регулярен израз)."""
        if hasattr(words, "search"):
            return bool(words.search(self.text) or words.search(self.desc))
        low = (self.text.strip().lower(), self.desc.strip().lower())
        return any(w.lower() in low for w in words)

    def inside(self, other):
        a, b = self.box, other.box
        return self is not other and a[0] >= b[0] and a[1] >= b[1] and a[2] <= b[2] and a[3] <= b[3]

    def contains(self, words):
        return any(w.lower() in (self.text + "\n" + self.desc).lower() for w in words)


def screen():
    """Всичко, което се вижда (и екранният четец би прочел)."""
    for _ in range(4):
        out = sh("uiautomator dump /data/local/tmp/ui.xml >/dev/null 2>&1; cat /data/local/tmp/ui.xml; rm -f /data/local/tmp/ui.xml", timeout=40)
        start = out.find("<?xml")
        if start >= 0:
            try:
                return [Node(e) for e in ET.fromstring(out[start:].strip().encode()).iter("node")]
            except ET.ParseError:
                pass
        time.sleep(0.7)
    return []


def find(words, nodes=None, part=False, last=False):
    hits = [n for n in (screen() if nodes is None else nodes) if (n.contains(words) if part else n.has(words)) and n.area > 0]
    return (hits[-1] if last else hits[0]) if hits else None


def wait(words, timeout=20, part=False, last=False):
    end = time.time() + timeout
    while True:
        n = find(words, part=part, last=last)
        if n or time.time() > end:
            return n


def tap(n):
    x, y = (n.box[0] + n.box[2]) // 2, (n.box[1] + n.box[3]) // 2
    sh(f"input tap {x} {y}")
    time.sleep(0.9)


def press(words, timeout=12, part=False, last=False):
    n = wait(words, timeout, part, last)
    if n:
        tap(n)
    return n


def key(name, pause=0.8):
    sh(f"input keyevent {name}")
    time.sleep(pause)


def size():
    w, h = re.findall(r"(\d+)x(\d+)", sh("wm size"))[-1]
    w, h = int(w), int(h)
    turned = re.search(r"(?:mCurrentRotation|mRotation|rotation)=(?:ROTATION_)?(\d+)", sh("dumpsys window displays | grep -m1 -iE 'mCurrentRotation|mRotation='"))
    return (h, w) if turned and turned[1] in ("1", "3", "90", "270") else (w, h)


def swipe_up(times=1, ms=350, top=None):
    """[top] — откъде почва списъкът: плъзгане, тръгнало от закованото над него, не мести нищо."""
    w, h = size()
    for _ in range(times):
        sh(f"input swipe {w // 2} {h * 7 // 10} {w // 2} {top or h * 3 // 10} {ms}")
        time.sleep(0.9)


def swipe_down(times=1, ms=350, top=None):
    w, h = size()
    for _ in range(times):
        sh(f"input swipe {w // 2} {top or h * 3 // 10} {w // 2} {h * 7 // 10} {ms}")
        time.sleep(0.9)


def reach(words, timeout=40):
    """Чака [words]; не се ли виждат (малък екран), превърта до тях. Връща и дали е трябвало."""
    n = wait(words, timeout)
    for _ in range(3):
        if n:
            return n, False
        swipe_up()
        n = find(words)
        if n:
            return n, True
    return None, True


def scroll_to(words, swipes=6, part=False):
    for i in range(swipes + 1):
        n = find(words, part=part)
        if n:
            return n
        if i < swipes:
            swipe_up()
    return None


def tab(words):
    """Раздел от долната лента (най-долният надпис) или от страничната на таблет."""
    for attempt in range(3):
        hits = [n for n in screen() if n.has(words) and n.area > 0 and n.pkg == PKG]
        if hits:
            tap(max(hits, key=lambda n: n.box[3]))
            return True
        if attempt == 0:
            swipe_down()
        else:
            key("KEYCODE_BACK")
    return False


def apk(version):
    """„previous“ — предишното издание, иначе новото (до него може да стои и пробният вариант)."""
    found = glob.glob("apks/previous/*.apk" if version == "previous" else "apks/*prod-release*.apk")
    assert len(found) == 1, found
    return found[0]


def install(version, *flags):
    out = run("adb", "install", "-r", *flags, apk(version), timeout=240)
    assert "Success" in out, out


def activity():
    return sh(f"cmd package resolve-activity --brief -c android.intent.category.LAUNCHER {PKG} | tail -1").strip()


def start(wait_ms=True):
    """Пуска приложението като от иконата; връща времето до първия кадър в ms (TotalTime)."""
    out = sh(f"am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n {activity()}", timeout=90)
    m = re.search(r"TotalTime: (\d+)", out)
    return int(m[1]) if m else None


def pid():
    return sh(f"pidof {PKG}").strip().split(" ")[0]


def on_screen():
    return PKG in sh("dumpsys activity activities | grep -E 'ResumedActivity|mFocusedApp' | head -3")


def tasks():
    """Картите на приложението в „Последни приложения“ — ред за всяка задача (подробният списък под него ги повтаря)."""
    return [" ".join(x.split()) for x in re.findall(
        rf"^\s*\* Recent #\d+: (.*(?:A=(?:\d+:)?{re.escape(PKG)}|I={re.escape(PKG)}/\S+)(?:[ }}].*)?)$", sh("dumpsys activity recents"), re.M)]


def notices():
    """Известията на приложението в лентата: (заглавие, текст)."""
    out = []
    for one in sh("dumpsys notification --noredact", timeout=60).split("NotificationRecord(")[1:]:
        if f"pkg={PKG} " in one[:200]:
            got = dict(re.findall(r"android\.(title|text)=\w+ \((.*)\)", one))
            if got:
                out.append((got.get("title", ""), got.get("text", "")))
    return out


def jobs():
    """Поставените задачи на приложението в системата."""
    return [x.strip() for x in re.findall(rf"^\s*JOB .*{re.escape(PKG)}/.*$", sh("dumpsys jobscheduler", timeout=60), re.M)]


def alarms():
    """Поставените аларми: „вид етикет“."""
    return [" ".join(x) for x in re.findall(
        rf"(RTC_WAKEUP|ELAPSED_WAKEUP|RTC|ELAPSED) #\d+: Alarm\{{[^}}\n]*{re.escape(PKG)}\}}\s*\n?\s*(?:tag=(\S+))?", sh("dumpsys alarm", timeout=60))]


def alarm_policies(tag):
    """Алармите с този етикет, както ги вижда системата: кога ги иска приложението и докога ги задържат групата му, Doze и Battery Saver."""
    lines, out, head = [x.strip() for x in sh("dumpsys alarm", timeout=60).splitlines()], [], ""
    for i, line in enumerate(lines):
        if line.startswith("tag=") and tag in line:
            out.append(" ".join(x for x in lines[i + 1:i + 4] if x.startswith(("type=", "policyWhenElapsed", "whenElapsed"))))
        elif line.endswith("history:"):
            head = line
        elif line.startswith(f"{PKG}, u"):
            out.append(f"{head} {line}")
    return out


def system_log(patience=40):
    """Последното, което системата е записала за приложението: пуснато, замразено, спряно, известия."""
    words = ("am_proc_start", "am_proc_died", "am_kill", "am_freeze", "am_unfreeze", "notification_enqueue", "notification_cancel")
    return [x[:230] for x in sh("logcat -b events -d -v time", timeout=60).splitlines() if PKG in x and any(w in x for w in words)][-patience:]


def welcome():
    """Първо пускане: въведението и обясненията за известията се пропускат."""
    first = wait(SKIP + HOME, 45)
    if first and first.has(SKIP):
        tap(first)
    for _ in range(3):
        later = wait(NOT_NOW + DENY + HOME, 8)
        if later and later.has(NOT_NOW + DENY):
            tap(later)
        elif later:
            break
    return wait(HOME, 20) is not None


def root():
    run("adb", "root")
    time.sleep(2)
    run("adb", "wait-for-device")
    return "uid=0" in sh("id")


def connected():
    """Има ли активна мрежа според самата система."""
    line = re.search(r"Active default network: (\S+)", sh("dumpsys connectivity"))
    return bool(line) and line[1] not in ("none", "null")


def network(on):
    """Включва или изключва интернета (и със самолетен режим, ако само Wi-Fi и мобилните данни не стигат)."""
    for plane in (False, True):
        if plane:
            sh(f"settings put global airplane_mode_on {0 if on else 1}; am broadcast -a android.intent.action.AIRPLANE_MODE --ez state {'false' if on else 'true'}")
        for what in ("wifi", "data"):
            sh(f"svc {what} {'enable' if on else 'disable'}")
        end = time.time() + 30
        while time.time() < end:
            if connected() == on:
                time.sleep(2)
                return True
            time.sleep(1)
    return False


# ——— Запазените данни ———

def snapshot(name):
    """Спира приложението и взима всичко запазено: таблиците на потребителя, настройките и имената на файловете."""
    sh(f"am force-stop {PKG}")
    time.sleep(1)
    os.makedirs("out/data", exist_ok=True)
    sh(f"cd {DATA} && tar -cf /data/local/tmp/snap.tar databases files no_backup shared_prefs 2>/dev/null")
    run("adb", "pull", "/data/local/tmp/snap.tar", f"out/data/{name}.tar", timeout=180)
    sh("rm -f /data/local/tmp/snap.tar")
    folder = f"out/data/{name}"
    with tarfile.open(f"out/data/{name}.tar") as t:
        t.extractall(folder, filter="data")
    os.remove(f"out/data/{name}.tar")
    tables, prefs, files = {}, {}, set()
    for base, _, names in os.walk(folder):
        for n in names:
            path = os.path.join(base, n)
            files.add(os.path.relpath(path, folder))
            if n.endswith(".preferences_pb"):
                prefs[n.split(".")[0]] = preferences(open(path, "rb").read())
            elif n.endswith(".xml") and base.endswith("shared_prefs"):
                prefs["xml:" + n[:-4]] = {e.get("name"): (e.get("value") or e.text or "") for e in ET.parse(path).getroot()}
    db = f"{folder}/databases/chitalishte.db"
    if os.path.exists(db):
        c = sqlite3.connect(db)
        c.row_factory = sqlite3.Row
        for (t,) in c.execute("select name from sqlite_master where type='table' and name not like 'sqlite_%' and name not in ('android_metadata','room_master_table')").fetchall():
            tables[t] = [dict(r) for r in c.execute(f"select * from {t}")]
        tables["#version"] = c.execute("pragma user_version").fetchone()[0]
        tables["#integrity"] = c.execute("pragma integrity_check").fetchone()[0]
        c.close()
    return {"tables": tables, "prefs": prefs, "files": files}


def preferences(raw):
    """Файлът на DataStore: PreferenceMap { map<string, Value> = 1 }."""
    def fields(b):
        i = 0

        def varint():
            nonlocal i
            v = s = 0
            while True:
                x = b[i]
                i += 1
                v |= (x & 127) << s
                s += 7
                if x < 128:
                    return v
        while i < len(b):
            tag = varint()
            kind = tag & 7
            if kind == 0:
                yield tag >> 3, varint()
            elif kind == 2:
                n = varint()
                yield tag >> 3, b[i:i + n]
                i += n
            else:
                n = 4 if kind == 5 else 8
                yield tag >> 3, b[i:i + n]
                i += n
    out = {}
    for _, entry in fields(raw):
        e = dict(fields(entry))
        value = list(fields(e.get(2, b"")))
        kind, v = value[0] if value else (0, None)
        if kind == 1:
            v = bool(v)
        elif kind in (2, 7):
            v = struct.unpack("<f" if kind == 2 else "<d", v)[0]
        elif kind == 5:
            v = v.decode(errors="replace")
        elif kind == 6:
            v = sorted(x.decode(errors="replace") for _, x in fields(v))
        out[e[1].decode(errors="replace")] = v
    return out


# ——— Мрежата през прокси на машината: кой сървър колко пъти и колко байта; „паднал“ сайт; бавна връзка ———

class Proxy:
    def __init__(self, port=PROXY_PORT):
        self.calls, self.bytes, self.down, self.speed = Counter(), Counter(), set(), None
        self.line = threading.Lock()  # обща линия: бавната връзка е бавна за всички заявки заедно
        self.server = socket.socket()
        self.server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        self.server.bind(("0.0.0.0", port))
        self.server.listen(128)
        threading.Thread(target=self._accept, daemon=True).start()

    def on(self):
        """Целият трафик минава оттук; пуска се само нашето приложение — броим неговото, не на Google услугите."""
        self.off()
        uid = sh(f"stat -c %u {DATA}").strip()
        self.rule = f"OUTPUT -p tcp -d 10.0.2.2 --dport {PROXY_PORT} -m owner ! --uid-owner {uid} -j REJECT"
        assert uid.isdigit() and not sh(f"iptables -I {self.rule} 2>&1").strip(), "правилото за трафика не се сложи"
        sh(f"settings put global http_proxy 10.0.2.2:{PROXY_PORT}")
        time.sleep(1)

    def off(self):
        sh("settings put global http_proxy :0")
        if getattr(self, "rule", None):
            sh(f"iptables -D {self.rule} 2>/dev/null")
            self.rule = None

    def quiet(self, pause=8, timeout=90):
        """Чака, докато приложението спре да тегли."""
        end, last, since = time.time() + timeout, -1, time.time()
        while time.time() < end and time.time() - since < pause:
            now = sum(self.bytes.values())
            if now != last:
                last, since = now, time.time()
            time.sleep(0.5)

    def reset(self):
        self.calls.clear()
        self.bytes.clear()

    def _accept(self):
        while True:
            c, _ = self.server.accept()
            threading.Thread(target=self._serve, args=(c,), daemon=True).start()

    def _serve(self, c):
        up = None
        try:
            c.settimeout(60)
            head = b""
            while b"\r\n\r\n" not in head:
                part = c.recv(8192)
                if not part:
                    return
                head += part
            line = head.split(b"\r\n", 1)[0].decode(errors="replace").split(" ")
            if line[0] == "CONNECT":
                host, port = line[1].rsplit(":", 1)
            else:
                m = re.match(r"http://([^/:]+)(?::(\d+))?(/.*)?", line[1])
                if not m:
                    return
                host, port = m[1], m[2] or "80"
            self.calls[host] += 1
            if any(host == d or host.endswith("." + d) for d in self.down):
                c.sendall(b"HTTP/1.1 502 Bad Gateway\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
                return
            up = socket.create_connection((host, int(port)), 20)
            if line[0] == "CONNECT":
                c.sendall(b"HTTP/1.1 200 Connection established\r\n\r\n")
            else:
                up.sendall(head.replace(f"http://{host}".encode() + (b":" + port.encode() if m[2] else b""), b"", 1))
            self._relay(c, up, host)
        except OSError:
            pass
        finally:
            for s in (c, up):
                if s:
                    s.close()

    def _relay(self, c, up, host):
        pair = {c: up, up: c}
        while True:
            ready, _, _ = select.select([c, up], [], [], 120)
            if not ready or any(host == d for d in self.down):
                return
            for s in ready:
                data = s.recv(65536 if self.speed is None else 4096)
                if not data:
                    return
                self.bytes[host] += len(data)
                if self.speed is not None:
                    with self.line:
                        time.sleep(len(data) / self.speed)
                pair[s].sendall(data)

    def table(self, top=14):
        return ", ".join(f"{h} ×{n} ({self.bytes[h] / 1024:.0f} KB)" for h, n in self.calls.most_common(top))


# ——— Разходът ———

def memory():
    """PSS и RSS в MB, и частите: Java, native, графика, код."""
    out = sh(f"dumpsys meminfo {PKG}")
    got = {}
    for label, name in (("TOTAL PSS", "pss"), ("TOTAL RSS", "rss"), ("Java Heap", "java"), ("Native Heap", "native"), ("Graphics", "graphics"), ("Code", "code")):
        m = re.search(rf"{label}:\s+(\d+)", out)
        if m:
            got[name] = int(m[1]) / 1024
    if "pss" not in got:
        m = re.search(r"TOTAL\s+(\d+)", out)
        got["pss"] = int(m[1]) / 1024 if m else 0.0
    return got


def cpu_seconds():
    """Процесорното време на приложението досега (всички нишки), s."""
    p = pid()
    f = sh(f"cat /proc/{p}/stat").rsplit(")", 1)[-1].split() if p else []
    return (int(f[11]) + int(f[12])) / 100 if len(f) > 12 else 0.0


def crashes():
    """Сривове и „не отговаря“ на приложението в лога."""
    log = sh("logcat -d -b crash,main,system", timeout=60)
    bad = re.findall(rf"(?:FATAL EXCEPTION[^\n]*\n[^\n]*Process: {re.escape(PKG)}[\s\S]{{0,900}}|ANR in {re.escape(PKG)}[^\n]*)", log)
    return bad
