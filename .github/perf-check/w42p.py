"""TEMPORARY helpers of the 1.2.62 smoothness check (w42c.sh, debug/w30-check → emulator-results/v162perf).
  w42p.py gfx DUMP NAME VER ROUND CSV   one measured window: `dumpsys gfxinfo PKG framestats` after a reset →
                                        frames, janky %, total-frame P50/P90/P95/P99 (HWUI histogram, all frames),
                                        GPU P50/P90 (API 28+), UI-thread P50/P90/P99 + share over 16.7 / 32 ms
                                        (PROFILEDATA, the last ≤120 frames) → a line and a CSV row
  w42p.py agg CSV                       per interaction and version: median and min–max over the rounds
  w42p.py bar UI H                      the bottom navigation bar: VISIBLE (top y) / HIDDEN
  w42p.py tabsel UI                     the selected tab of „Моето“ (Днес / Четене / Профил)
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


def cmd_gfx(dump, name, ver, rnd, csvp):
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
    f = lambda x: '-' if x is None else (f'{x:.1f}' if isinstance(x, float) else str(x))  # noqa: E731
    print(f"G42 {name} [{ver} r{rnd}]: frames {frames}, janky {janky:.1f}% | total P50/P90/P95/P99 {f(p[0])}/{f(p[1])}/{f(p[2])}/{f(p[3])} ms"
          f" | GPU P50/P90 {f(g[0])}/{f(g[1])} | UI thread (last {len(ui)}) P50/P90/P99 {f(u[0])}/{f(u[1])}/{f(u[2])} ms, >16.7 {o16:.0f}%, >32 {o32:.0f}%"
          f" | slow UI {f(slow_ui)}, slow draw {f(slow_draw)}")
    head = not os.path.exists(csvp)
    with open(csvp, 'a', encoding='utf-8') as fh:
        if head:
            fh.write('name,ver,round,frames,janky,p50,p90,p95,p99,gpu50,gpu90,ui50,ui90,ui99,ui16,ui32\n')
        fh.write(','.join(str(x) for x in [name, ver, rnd, frames, janky, *[('' if x is None else x) for x in p + g],
                                            *[('' if x is None else round(x, 1)) for x in u], round(o16, 1), round(o32, 1)]) + '\n')


def cmd_agg(csvp):
    if not os.path.exists(csvp):
        print('(no measurements)')
        return
    rows = list(csvmod.DictReader(open(csvp, encoding='utf-8')))
    keys = []
    for r in rows:
        k = (r['name'], r['ver'])
        if k not in keys:
            keys.append(k)

    def col(rs, c):
        v = [float(r[c]) for r in rs if r[c] not in ('', None)]
        if not v:
            return '-'
        return f"{statistics.median(v):.0f} ({min(v):.0f}–{max(v):.0f})" if len(v) > 1 else f"{v[0]:.0f}"

    print('interaction | ver | rounds | frames | janky % | P50 | P90 | P99 | UI P90 | UI P99 | UI >16.7 % | GPU P90')
    print('---|---|---|---|---|---|---|---|---|---|---|---')
    for name, ver in keys:
        rs = [r for r in rows if r['name'] == name and r['ver'] == ver]
        print(f"{name} | {ver} | {len(rs)} | {col(rs, 'frames')} | {col(rs, 'janky')} | {col(rs, 'p50')} | {col(rs, 'p90')} | {col(rs, 'p99')} | "
              f"{col(rs, 'ui90')} | {col(rs, 'ui99')} | {col(rs, 'ui16')} | {col(rs, 'gpu90')}")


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


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'gfx': cmd_gfx, 'agg': cmd_agg, 'bar': cmd_bar, 'tabsel': cmd_tabsel}[c](*args)
