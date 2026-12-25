"""TEMPORARY helpers of the 1.2.62 smoothness check (w42c.sh, debug/w30-check → emulator-results/v162perf).
  w42p.py gfx DUMP NAME VER ROUND CSV   one measured window: `dumpsys gfxinfo PKG framestats` after a reset →
                                        frames, janky %, total-frame P50/P90/P95/P99 (HWUI histogram, all frames),
                                        GPU P50/P90 (API 28+), UI-thread P50/P90/P99 + share over 16.7 / 32 ms
                                        (PROFILEDATA, the last ≤120 frames) → a line and a CSV row
  w42p.py agg CSV                       per interaction and version: median and min–max over the rounds
  w42p.py bar UI H                      the bottom navigation bar: VISIBLE (top y) / HIDDEN
  w42p.py tabsel UI                     the selected tab of „Моето“ (Днес / Четене / Профил)
  run 2 (v162perf on 4090c585): gfx takes STATUS (OK | INVALID:reason) — a window with < 5 frames is INVALID too
  (exit 2: the harness retries it once); `inval` writes an INVALID row for a failed assertion; agg uses the valid
  rows of numbered rounds only.
  w42p.py hrow UI RX [YMIN]             horizontally scrolling rows (scrollable, wide, not tall) holding RX → "cy x1 x2 y1 y2"
  w42p.py at UI X Y                     the nodes under a point (innermost last): class, text/desc, clickable, scrollable
  w42p.py sel UI RX                     selected / not selected: the node with text RX or its nearest checkable ancestor
  w42p.py chan DUMPSYS PKG              the notification channels of PKG from `dumpsys notification --noredact`
  w42p.py sp REPORT MAPPING PID NAME    simpleperf report (tid, comm, symbol) → top symbols of the main thread and the
                                        RenderThread, Java names de-obfuscated with the R8 mapping
"""
import csv as csvmod
import os
import re
import statistics
import sys
import xml.etree.ElementTree as ET

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from w27 import fs_rows, nz, split  # noqa: E402


def first(rx, t, cast=float):
    m = re.search(rx, t, re.M)
    return cast(m.group(1)) if m else None


def pct(v, q):
    if not v:
        return None
    v = sorted(v)
    return v[min(len(v) - 1, int(round(q / 100.0 * (len(v) - 1))))]


COLS_CSV = 'name,ver,round,frames,janky,p50,p90,p95,p99,gpu50,gpu90,ui50,ui90,ui99,ui16,ui32,wk50,wk90,lay90,rt50,rt90,status'


def _row(csvp, vals):
    head = not os.path.exists(csvp)
    with open(csvp, 'a', encoding='utf-8') as fh:
        if head:
            fh.write(COLS_CSV + '\n')
        fh.write(','.join(str(x).replace(',', ';') for x in vals) + '\n')


def cmd_inval(name, ver, rnd, reason, csvp):
    print(f"G42 {name} [{ver} r{rnd}]: INVALID — {reason}")
    _row(csvp, [name, ver, rnd] + [''] * 18 + ['INVALID: ' + reason[:120]])


def cmd_gfx(dump, name, ver, rnd, csvp, status='OK'):
    t = open(dump, encoding='utf-8', errors='replace').read()
    frames = first(r'Total frames rendered:\s*(\d+)', t, int) or 0
    janky = first(r'Janky frames:\s*\d+\s*\(([\d.]+)%\)', t) or 0.0
    p = [first(rf'^\s*{q}th percentile:\s*(\d+)ms', t, int) for q in (50, 90, 95, 99)]
    g = [first(rf'^\s*{q}th gpu percentile:\s*(\d+)ms', t, int) for q in (50, 90)]
    slow_ui = first(r'Number Slow UI thread:\s*(\d+)', t, int)
    slow_draw = first(r'Number Slow issue draw commands:\s*(\d+)', t, int)
    rows = list(fs_rows(dump).values())
    ui = [nz(split(r)['ui']) for r in rows]
    u = [pct(ui, q) for q in (50, 90, 99)]
    o16 = 100.0 * sum(x > 16.7 for x in ui) / len(ui) if ui else 0.0
    o32 = 100.0 * sum(x > 32 for x in ui) / len(ui) if ui else 0.0
    # the app's own main-thread work per frame (input + animation + measure/layout + draw recording; no waiting)
    # and the RenderThread (sync + issue draw commands + swap — the software GPU on the emulator)
    wk = [nz(split(r)['input']) + nz(split(r)['anim']) + nz(split(r)['layout']) + nz(split(r)['draw']) for r in rows]
    lay = [nz(split(r)['layout']) for r in rows]
    rt = [nz(split(r)['rt']) for r in rows]
    w = [pct(wk, 50), pct(wk, 90), pct(lay, 90), pct(rt, 50), pct(rt, 90)]
    f = lambda x: '-' if x is None else (f'{x:.1f}' if isinstance(x, float) else str(x))  # noqa: E731
    if status == 'OK' and frames < 5:
        status = f'INVALID: only {frames} frames'
    print(f"G42 {name} [{ver} r{rnd}] {status if status != 'OK' else 'valid'}: frames {frames}, janky {janky:.1f}% | total P50/P90/P95/P99 {f(p[0])}/{f(p[1])}/{f(p[2])}/{f(p[3])} ms"
          f" | GPU P50/P90 {f(g[0])}/{f(g[1])} | UI thread (last {len(ui)}) P50/P90/P99 {f(u[0])}/{f(u[1])}/{f(u[2])} ms, >16.7 {o16:.0f}%, >32 {o32:.0f}%"
          f" | main-thread work P50/P90 {f(w[0])}/{f(w[1])} (layout P90 {f(w[2])}) | RenderThread P50/P90 {f(w[3])}/{f(w[4])} ms"
          f" | slow UI {f(slow_ui)}, slow draw {f(slow_draw)}")
    _row(csvp, [name, ver, rnd, frames, janky, *[('' if x is None else x) for x in p + g],
                *[('' if x is None else round(x, 1)) for x in u], round(o16, 1), round(o32, 1),
                *[('' if x is None else round(x, 1)) for x in w], status])
    if status != 'OK':
        sys.exit(2)


def cmd_agg(csvp):
    if not os.path.exists(csvp):
        print('(no measurements)')
        return
    allrows = [r for r in csvmod.DictReader(open(csvp, encoding='utf-8')) if (r.get('round') or '').isdigit()]
    ok_ = lambda r: (r.get('status') or 'OK') == 'OK' and float(r.get('frames') or 0) >= 5  # noqa: E731
    rows = allrows
    keys = []
    for r in rows:
        k = (r['name'], r['ver'])
        if k not in keys:
            keys.append(k)

    def col(rs, c):
        v = [float(r[c]) for r in rs if r.get(c) not in ('', None) and ok_(r)]
        if not v:
            return '-'
        g = lambda x: f"{x:.1f}" if abs(x) < 10 else f"{x:.0f}"  # noqa: E731
        return f"{g(statistics.median(v))} ({g(min(v))}–{g(max(v))})" if len(v) > 1 else g(v[0])

    print('interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90')
    print('---|---|---|---|---|---|---|---|---|---|---|---|---|---')
    for name, ver in keys:
        rs = [r for r in rows if r['name'] == name and r['ver'] == ver]
        ok = sum(1 for r in rs if ok_(r))
        print(f"{name} | {ver} | {ok}/{len(rs)} | {col(rs, 'frames')} | {col(rs, 'janky')} | {col(rs, 'p50')} | {col(rs, 'p90')} | {col(rs, 'p99')} | "
              f"{col(rs, 'ui90')} | {col(rs, 'ui16')} | {col(rs, 'wk50')} | {col(rs, 'wk90')} | {col(rs, 'lay90')} | {col(rs, 'rt90')}")


def _nodes(ui):
    try:
        return list(ET.parse(ui).getroot().iter('node'))
    except (ET.ParseError, OSError):
        return []


def _b(n):
    m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def cmd_bar(ui, h):
    h = int(h)
    for n in _nodes(ui):
        if (n.get('text') or '') in ('Начало', 'Home') or (n.get('content-desc') or '') in ('Начало', 'Home'):
            b = _b(n)
            if b and b[1] > h * 0.75:
                print(f"VISIBLE (y {b[1]}–{b[3]})" if b[3] <= h + 2 and b[1] < h - 10 else f"HIDDEN (off screen y {b[1]})")
                return
    print('HIDDEN (not in the tree)')


def cmd_tabsel(ui):
    for n in _nodes(ui):
        t = (n.get('text') or '') + (n.get('content-desc') or '')
        if n.get('selected') == 'true' and re.search(r'Днес|Четене|Профил', t):
            print(re.search(r'Днес|Четене|Профил', t).group(0))
            return
    # the selected flag may sit on the parent Tab: look for a selected node containing a tab text
    for n in _nodes(ui):
        if n.get('selected') == 'true':
            for c in n.iter('node'):
                t = (c.get('text') or '')
                if t in ('Днес', 'Четене', 'Профил'):
                    print(t)
                    return
    print('?')


def _txt(n):
    return ((n.get('text') or '') + ' ' + (n.get('content-desc') or '')).strip()


def _tree(ui):
    try:
        return ET.parse(ui).getroot()
    except (ET.ParseError, OSError):
        return None


def cmd_hrow(ui, rx, ymin='0'):
    root = _tree(ui)
    if root is None:
        return
    ymin = int(ymin)
    sw = max((_b(n) or (0, 0, 0, 0))[2] for n in root.iter('node')) or 1080
    sh = max((_b(n) or (0, 0, 0, 0))[3] for n in root.iter('node')) or 2400
    out = []
    for n in root.iter('node'):
        b = _b(n)
        if not b or n.get('scrollable') != 'true':
            continue
        w, h = b[2] - b[0], b[3] - b[1]
        if w < 0.6 * sw or h > 0.5 * sh or h < 40 or b[1] < ymin:
            continue
        if rx and not any(re.search(rx, _txt(c)) for c in n.iter('node')):
            continue
        first_t = next((_txt(c) for c in n.iter('node') if _txt(c)), '')[:60]
        out.append((b[1], f"{(b[1] + b[3]) // 2} {b[0]} {b[2]} {b[1]} {b[3]} | {first_t}"))
    for _, line in sorted(out):
        print(line)


def cmd_at(ui, x, y):
    root = _tree(ui)
    if root is None:
        print('(no dump)')
        return
    x, y = int(x), int(y)
    chain = []

    def walk(n, depth):
        b = _b(n)
        if b and b[0] <= x < b[2] and b[1] <= y < b[3]:
            chain.append(n)
        for c in n:
            walk(c, depth + 1)
    walk(root, 0)
    parts = []
    for n in chain[-5:]:
        fl = ''.join(k[0] for k in ('clickable', 'scrollable', 'long-clickable') if n.get(k) == 'true')
        parts.append(f"{(n.get('class') or '').split('.')[-1]}[{fl}]{('「' + _txt(n)[:40] + '」') if _txt(n) else ''}")
    print(' > '.join(parts) or '(nothing)')


def cmd_sel(ui, rx):
    root = _tree(ui)
    if root is None:
        print('?')
        return
    parent = {c: p for p in root.iter() for c in p}
    for n in root.iter('node'):
        if re.search(rx, n.get('text') or '') or re.search(rx, n.get('content-desc') or ''):
            m = n
            while m is not None:
                if m.get('selected') == 'true' or m.get('checked') == 'true':
                    print('selected')
                    return
                if m.get('checkable') == 'true' or m.get('clickable') == 'true':
                    break
                m = parent.get(m)
            print('not selected')
            return
    print('absent')


def cmd_chan(dump, pkg):
    t = open(dump, encoding='utf-8', errors='replace').read()
    seen = []
    for m in re.finditer(r"NotificationChannel\{(.*?)\}(?=\s|,|$)", t, re.S):
        body = m.group(1)
        # only this package's channels: the nearest preceding package mention must be pkg
        pre = t[max(0, m.start() - 4000):m.start()]
        pk = re.findall(r'(?:AppSettings: |pkg=|package=)([\w.]+)', pre)
        if pk and pk[-1] != pkg:
            continue
        cid = re.search(r"mId='([^']*)'", body)
        imp = re.search(r'mImportance=(-?\d+)', body)
        snd = re.search(r'mSound=([^,]*)', body)
        dele = re.search(r'mDeleted=(\w+)', body)
        item = f"{cid.group(1) if cid else '?'}(importance {imp.group(1) if imp else '?'}, sound {(snd.group(1) if snd else '?')[:40]}, deleted {dele.group(1) if dele else '?'})"
        if item not in seen:
            seen.append(item)
    print('; '.join(seen) if seen else '(no channels found)')


def _mapping(path):
    cls, meth = {}, {}
    if not path or not os.path.exists(path):
        return cls, meth
    cur = None
    for line in open(path, encoding='utf-8', errors='replace'):
        if line.startswith('#'):
            continue
        if not line.startswith(' '):
            m = re.match(r'(\S+) -> (\S+):', line)
            if m:
                cls[m.group(2)] = m.group(1)
                cur = m.group(2)
        elif cur:
            m = re.match(r'\s+(?:\d+:\d+:)?\S+ (\S+)\(.*?\)\S* -> (\S+)', line)
            if m:
                orig = m.group(1).split('.')[-1]
                meth.setdefault((cur, m.group(2)), [])
                if orig not in meth[(cur, m.group(2))]:
                    meth[(cur, m.group(2))].append(orig)
    return cls, meth


def _deob(sym, cls, meth):
    def one(m):
        full = m.group(1)
        if '.' not in full:
            return full
        c, f = full.rsplit('.', 1)
        oc = cls.get(c)
        if not oc:
            return full
        om = meth.get((c, f))
        short = oc.replace('org.chyavorec.app.', '').replace('androidx.compose.', 'compose.')
        return f"{short}.{'|'.join(om[:2]) if om else f}"
    return re.sub(r'([A-Za-z_$][\w$]*(?:\.[\w$<>-]+)+)(?=\()', one, sym)


def cmd_sp(report, mp, pid, name):
    cls, meth = _mapping(mp)
    rows = []
    for line in open(report, encoding='utf-8', errors='replace'):
        m = re.match(r'\s*([\d.]+)%\s+(\d+)\s+(.+?)\s{2,}(.+)$', line.rstrip())
        if m:
            rows.append((float(m.group(1)), int(m.group(2)), m.group(3).strip(), m.group(4).strip()))
    if not rows:
        print(f"SP {name}: no samples ({open(report, encoding='utf-8', errors='replace').read()[:200].strip()!r})")
        return
    pid = int(pid) if pid.isdigit() else -1
    tot = {}
    for pc, tid, comm, _ in rows:
        k = 'main' if tid == pid else ('RenderThread' if comm.startswith('RenderThread') else 'other')
        tot[k] = tot.get(k, 0) + pc
    print(f"SP {name}: CPU samples by thread — main {tot.get('main', 0):.0f}%, RenderThread {tot.get('RenderThread', 0):.0f}%, other threads {tot.get('other', 0):.0f}%")
    for k in ('main', 'RenderThread'):
        sel = [r for r in rows if ('main' if r[1] == pid else ('RenderThread' if r[2].startswith('RenderThread') else 'other')) == k]
        sel.sort(key=lambda r: -r[0])
        print(f"  {k}: " + '; '.join(f"{_deob(r[3], cls, meth)[:110]} {r[0]:.1f}%" for r in sel[:10]))


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'gfx': cmd_gfx, 'agg': cmd_agg, 'bar': cmd_bar, 'tabsel': cmd_tabsel, 'inval': cmd_inval, 'hrow': cmd_hrow,
     'at': cmd_at, 'sel': cmd_sel, 'chan': cmd_chan, 'sp': cmd_sp}[c](*args)
