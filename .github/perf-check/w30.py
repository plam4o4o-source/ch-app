"""TEMPORARY (debug/w30-type, results in emulator-results/v145perf): where the cold start goes — one Perfetto trace
of `am start -W` from a stopped process, the main thread (and the busiest other threads of the app) from the
process start to the end of the first frame of the activity, plus the TotalTime medians of untraced cold starts.

  w30.py start TRACE PKG NAME CSV [TOTALTIME]   one trace → summary lines + a CSV row (NAME = <variant>@<i>)
  w30.py agg CSV                                 medians per variant
  w30.py totals LABEL FILE...                    TotalTime/WaitTime from `am start -W` output: n, median, mean, min, max
"""
import csv as csvmod
import os
import re
import statistics as stx
import sys
from collections import defaultdict

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from w27 import S, Cpu, q, nest, walk  # noqa: E402

DIG = re.compile(r'\d+')


def norm(name):
    n = name or ''
    if n.startswith('msg '):
        n = re.sub(r'\(\w+\)\s*', '', n)
    if n.startswith('Choreographer#doFrame'):
        return 'Choreographer#doFrame'
    return DIG.sub('#', n)[:90]


def cmd_start(trace, pkg, name, csvp, total=''):
    from perfetto.trace_processor import TraceProcessor
    tp = TraceProcessor(trace=trace)
    try:
        procs = q(tp, f"select upid, pid, name, start_ts from process where name = '{pkg}' order by upid")
        if not procs:
            print(f"C {name}: app process {pkg} not in the trace")
            return
        p = procs[-1]
        upid, pid = p.upid, p.pid
        utid = q(tp, f"select utid from thread where upid = {upid} and tid = {pid}")[0].utid
        bounds = q(tp, "select start_ts, end_ts from trace_bounds")[0]
        # The startup: android_startups (stdlib) or the system_server „launching: <pkg>“ async slice.
        st = None
        try:
            tp.query("include perfetto module android.startup.startups")
            r = q(tp, f"select ts, ts_end, dur from android_startups where package = '{pkg}' order by ts desc limit 1")
            if r:
                st = (r[0].ts, r[0].ts_end)
        except Exception:
            pass
        if st is None:
            r = q(tp, f"select ts, dur from slice where name = 'launching: {pkg}' order by ts desc limit 1")
            if r:
                st = (r[0].ts, r[0].ts + r[0].dur)
        rows = q(tp, f"select s.ts, s.dur, s.name from slice s join thread_track t on s.track_id = t.id where t.utid = {utid}")
        sl = nest([S(x.ts, x.dur if x.dur >= 0 else bounds.end_ts - x.ts, x.name or '') for x in rows])
        states = q(tp, f"select ts, dur, state, blocked_function from thread_state where utid = {utid}")
        cpu = Cpu([(x.ts, x.dur if x.dur >= 0 else 0, x.state, x.blocked_function) for x in states])
        bind = next((x for x in sl if x.name == 'bindApplication'), None)
        t0 = st[0] if st else (bind.ts if bind else bounds.start_ts)
        t1 = st[1] if st else bounds.end_ts
        # The first frame: the first doFrame after activityResume that ends before t1 (the reported draw)
        resume = next((x for x in sl if x.name.startswith('activityResume')), None)
        frames = [x for x in sl if x.name.startswith('Choreographer#doFrame') and x.ts >= (resume.end if resume else t0)]
        first = frames[0] if frames else None
        ms = lambda v: v / 1e6
        off = lambda ts: ms(ts - t0)

        # Main-thread states in [t0, t1]
        agg = defaultdict(float)
        blocked = defaultdict(float)
        for x in states:
            a, b = max(x.ts, t0), min(x.ts + max(x.dur, 0), t1)
            if b <= a:
                continue
            s = x.state
            key = {'Running': 'run', 'R': 'runnable', 'R+': 'runnable', 'S': 'sleep', 'D': 'io', 'DK': 'io'}.get(s, s)
            agg[key] += b - a
            if key == 'io' and x.blocked_function:
                blocked[x.blocked_function] += b - a
        # Top-level main-thread slices in the window
        top = defaultdict(lambda: [0.0, 0.0, 0])
        for x in sl:
            if x.depth == 0 and x.end > t0 and x.ts < t1:
                k = norm(x.name)
                top[k][0] += x.dur
                top[k][1] += cpu(max(x.ts, t0), min(x.end, t1))
                top[k][2] += 1
        # Named slices of interest at any depth (self wall time), incl. the w30 sections
        sel = defaultdict(lambda: [0.0, 0])
        for x in sl:
            if x.end <= t0 or x.ts >= t1:
                continue
            own = x.dur - sum(k.dur for k in x.kids)
            sel[norm(x.name)][0] += own
            sel[norm(x.name)][1] += 1
        w30 = [(x.ts, x.dur, x.name) for x in sl if x.name.startswith('w30 ')]
        # Font files opened on the main thread in the window (Typeface created there, not taken from a cache)
        fonts = [x for x in sl if x.name.startswith('AssetManager::OpenNonAssetFd(res/') and x.name.endswith('.ttf)') and t0 <= x.ts < t1]
        nfont = len(fonts)
        fparent = sum((x.parent.dur if x.parent else x.dur) for x in fonts)
        # Async (bg) sections of the app process
        asy = q(tp, f"select s.ts, s.dur, s.name from slice s join process_track t on s.track_id = t.id where t.upid = {upid} and s.name like 'w30 %'")
        # Other threads of the app: Running time in the window
        thr = q(tp, f"""select t.utid, t.tid, t.name, sum(min(ts.ts + ts.dur, {t1}) - max(ts.ts, {t0})) as run
                        from thread_state ts join thread t using(utid)
                        where t.upid = {upid} and ts.state = 'Running' and ts.ts < {t1} and ts.ts + ts.dur > {t0}
                        group by t.utid order by run desc limit 9""")
        # System-wide CPU busy in the window (all CPUs): is the emulator CPU-bound?
        ncpu = q(tp, "select count(distinct cpu) as n from sched")[0].n or 1
        busy = q(tp, f"""select sum(min(ts + dur, {t1}) - max(ts, {t0})) as b from sched
                         where utid != 0 and ts < {t1} and ts + dur > {t0}""")[0].b or 0
        win = t1 - t0
        def get(pref):
            x = next((x for x in sl if x.name.startswith(pref) and x.end > t0 and x.ts < t1), None)
            return x
        b_ = get('bindApplication'); a_ = get('activityStart'); r_ = get('activityResume')
        mk = lambda n: next((x for x in sl if x.name == n), None)
        ready = mk('w30 settings ready')
        print(f"C {name}: startup {ms(win):.0f} ms{f' (TotalTime {total})' if total else ''}; main thread: running {ms(agg['run']):.0f}, "
              f"runnable {ms(agg['runnable']):.0f}, sleeping {ms(agg['sleep']):.0f}, io {ms(agg['io']):.0f} ms; "
              f"all CPUs busy {100 * busy / (win * ncpu):.0f}% of {ncpu}; font files opened on main {nfont} (their parent slices {ms(fparent):.0f} ms)")
        def seg(x, label):
            return f"{label} @{off(x.ts):.0f} +{ms(x.dur):.0f} (cpu {ms(cpu(x.ts, x.end)):.0f})" if x else f"{label} -"
        print("  phases: " + '; '.join([seg(b_, 'bindApplication'), seg(a_, 'activityStart'), seg(r_, 'activityResume'),
                                         seg(first, 'first doFrame')])
              + (f"; settings ready @{off(ready.ts):.0f}" if ready else '')
              + f"; end @{ms(win):.0f}")
        if w30:
            print("  w30 (main): " + ', '.join(f"{n[4:]} @{off(ts):.0f} +{ms(d):.1f}" for ts, d, n in w30[:24]))
        if asy:
            print("  w30 (bg): " + ', '.join(f"{x.name[4:]} @{off(x.ts):.0f} +{ms(x.dur):.0f}" for x in asy[:12]))
        tl = sorted(top.items(), key=lambda kv: -kv[1][1])[:12]
        print("  main top-level by cpu: " + ', '.join(f"{k} {ms(v[1]):.0f}/{ms(v[0]):.0f}{'×' + str(v[2]) if v[2] > 1 else ''}" for k, v in tl))
        sl_ = sorted(sel.items(), key=lambda kv: -kv[1][0])[:22]
        print("  main self wall: " + ', '.join(f"{k} {ms(v[0]):.0f}{'×' + str(v[1]) if v[1] > 1 else ''}" for k, v in sl_ if v[0] >= 2e6))
        if blocked:
            print("  main io: " + ', '.join(f"{k} {ms(v):.0f}" for k, v in sorted(blocked.items(), key=lambda kv: -kv[1])[:6]))
        print("  threads (running ms): " + ', '.join(f"{x.name or x.tid} {ms(x.run or 0):.0f}" for x in thr))
        if first:
            # The first frame in detail: the biggest children
            kids = sorted(walk(first), key=lambda k: -(k.dur - sum(c.dur for c in k.kids)))[:10]
            print("  first frame self: " + ', '.join(f"{norm(k.name)} {ms(k.dur - sum(c.dur for c in k.kids)):.0f}" for k in kids))
        head = not os.path.exists(csvp)
        with open(csvp, 'a', encoding='utf-8') as fo:
            w = csvmod.writer(fo)
            if head:
                w.writerow(['name', 'total', 'startup', 'run', 'runnable', 'sleep', 'io', 'busy_pct', 'bind', 'bind_cpu', 'astart', 'astart_cpu',
                            'aresume', 'first_at', 'first', 'first_cpu', 'ready_at', 'gap_resume_first', 'main_fonts'])
            w.writerow([name, total, f"{ms(win):.1f}", f"{ms(agg['run']):.1f}", f"{ms(agg['runnable']):.1f}", f"{ms(agg['sleep']):.1f}",
                        f"{ms(agg['io']):.1f}", f"{100 * busy / (win * ncpu):.0f}",
                        f"{ms(b_.dur):.1f}" if b_ else '', f"{ms(cpu(b_.ts, b_.end)):.1f}" if b_ else '',
                        f"{ms(a_.dur):.1f}" if a_ else '', f"{ms(cpu(a_.ts, a_.end)):.1f}" if a_ else '',
                        f"{ms(r_.dur):.1f}" if r_ else '',
                        f"{off(first.ts):.1f}" if first else '', f"{ms(first.dur):.1f}" if first else '',
                        f"{ms(cpu(first.ts, first.end)):.1f}" if first else '',
                        f"{off(ready.ts):.1f}" if ready else '',
                        f"{ms(first.ts - r_.end):.1f}" if first and r_ else '', nfont])
    finally:
        tp.close()


def cmd_agg(csvp):
    g = defaultdict(list)
    for r in csvmod.DictReader(open(csvp, encoding='utf-8')):
        g[r['name'].split('@')[0]].append(r)
    cols = ['total', 'startup', 'run', 'runnable', 'sleep', 'io', 'busy_pct', 'bind', 'bind_cpu', 'astart', 'astart_cpu', 'aresume',
            'gap_resume_first', 'first_at', 'first', 'first_cpu', 'ready_at', 'main_fonts']
    print("traced cold starts, medians (ms; busy_pct — all CPUs) | n | " + ' | '.join(cols))
    print('---|---|' + '---|' * len(cols))
    for v, rs in g.items():
        def md(c):
            xs = [float(r[c]) for r in rs if r.get(c) not in (None, '')]
            return f"{stx.median(xs):.0f}" if xs else '-'
        print(f"{v} | {len(rs)} | " + ' | '.join(md(c) for c in cols))


def cmd_totals(label, *files):
    tt, wt = [], []
    for f in files:
        if not os.path.exists(f):
            continue
        for line in open(f, encoding='utf-8', errors='replace'):
            m = re.search(r'TotalTime:\s*(\d+)', line)
            if m:
                tt.append(int(m.group(1)))
            m = re.search(r'WaitTime:\s*(\d+)', line)
            if m:
                wt.append(int(m.group(1)))
    if not tt:
        print(f"TOTALS {label}: no TotalTime")
        return
    qs = stx.quantiles(tt, n=4) if len(tt) >= 4 else [min(tt), max(tt)]
    print(f"TOTALS {label}: n {len(tt)}, TotalTime median {stx.median(tt):.0f} ms (IQR {qs[0]:.0f}–{qs[-1]:.0f}), mean {stx.mean(tt):.0f}, "
          f"min {min(tt)}, max {max(tt)}; WaitTime median {stx.median(wt) if wt else 0:.0f}; all: {' '.join(map(str, tt))}")


if __name__ == '__main__':
    c, a = sys.argv[1], sys.argv[2:]
    if c == 'start':
        cmd_start(*a)
    elif c == 'agg':
        cmd_agg(*a)
    elif c == 'totals':
        cmd_totals(*a)
