"""Helpers for w29c.sh (TEMPORARY, debug/w29-check; results in emulator-results/v148check).

  w29c.py seq UI.xml TOP BOTTOM          the list from TOP to BOTTOM (px): one line per card (texts of a clickable
                                         node and its children, joined by " / ") or loose text, top to bottom
  w29c.py merge ACC NEW                  appends the lines of NEW that are not yet in ACC (order kept); prints how many
  w29c.py evcheck LIST MODE              events-list checks on the collected rows: MODE dec13 | dec21 | jan01
  w29c.py calmarks UI.xml                calendar cells marked „има събития“: the day numbers
  w29c.py after UI.xml REGEX N           the N texts after the first text matching REGEX (document order)
  w29c.py around UI.xml REGEX N          the N texts before the first text matching REGEX, and it
  w29c.py toggle UI.xml REGEX            the switch state of the row whose label matches REGEX: "checked=… @ x y"
  w29c.py rem DIR                        event_reminders rows of chitalishte.db (+ -wal) in DIR
  w29c.py work DIR [TZ]                  EventReminderWorker rows of androidx.work.workdb in DIR: state, due time,
                                         the event id / title in the input, tags, the JobScheduler id
  w29c.py due DIR KEYRX                  the JobScheduler id of the ENQUEUED reminder work whose input matches KEYRX
  w29c.py notif FILE                     event-reminder notifications of org.chyavorec.app in `dumpsys notification`
"""
import datetime
import os
import re
import shutil
import sqlite3
import sys
import tempfile
import xml.etree.ElementTree as ET

STATES = {0: 'ENQUEUED', 1: 'RUNNING', 2: 'SUCCEEDED', 3: 'FAILED', 4: 'BLOCKED', 5: 'CANCELLED'}


def root_of(path):
    try:
        return ET.parse(path).getroot()
    except Exception:  # noqa: BLE001
        return None


def bounds(n):
    m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def label(n):
    return ((n.get('text') or '').strip() or (n.get('content-desc') or '').strip())


def cmd_seq(path, top, bottom):
    top, bottom = int(top), int(bottom)
    r = root_of(path)
    if r is None:
        return
    parent = {c: p for p in r.iter() for c in p}
    items = []
    inside = set()
    for n in r.iter('node'):
        if n.get('clickable') != 'true':
            continue
        b = bounds(n)
        if not b or b[1] < top or b[3] > bottom or (b[3] - b[1]) < 90:
            continue
        ts = []
        for c in n.iter('node'):
            inside.add(c)
            t = label(c)
            if t and t not in ts:
                ts.append(t)
        if ts:
            items.append((b[1], ' / '.join(ts)))
    for n in r.iter('node'):
        if n in inside:
            continue
        t = label(n)
        b = bounds(n)
        if not t or not b or b[1] < top or b[3] > bottom:
            continue
        # loose texts only (headers): skip those inside a clickable ancestor counted above
        k = parent.get(n)
        skip = False
        while k is not None:
            if k in inside:
                skip = True
                break
            k = parent.get(k)
        if not skip:
            items.append((b[1], '# ' + t))
    for _, t in sorted(items, key=lambda x: x[0]):
        print(t.replace('\n', ' '))


def cmd_merge(acc, new):
    have = []
    if os.path.exists(acc):
        have = [l.rstrip('\n') for l in open(acc, encoding='utf-8')]
    add = [l.rstrip('\n') for l in open(new, encoding='utf-8') if l.strip()]
    k = 0
    with open(acc, 'a', encoding='utf-8') as f:
        for l in add:
            if l not in have:
                f.write(l + '\n')
                have.append(l)
                k += 1
    print(k)


DEC_TITLES = ['Коледа — Дядо Коледа пристига', 'Игнажден', 'Нова година', 'Празник на пелина']
JAN26_ONLY = ['Джек Лондон', 'Тодор Каблешков', 'Бенджамин Франклин', 'Райна Княгиня', 'Стоян Михайловски']
JAN26_EXACT = ['Богоявление']  # 2027 has „Богоявление · Йордановден“


def jan26_in(cards):
    out = [t for t in JAN26_ONLY if any(t.lower() in r.lower() for r in cards)]
    for c in cards:
        segs = [x.strip().lower() for x in re.split(r' / |, ', c)]
        out += [t for t in JAN26_EXACT if t.lower() in segs]
    return out
DAYNUM = re.compile(r'(?<![\d.:])\d{1,2}(?:\s?[–-]\s?\d{1,2})?(?![\d.:])')


def find(rows, title):
    # the most complete card with the title (a card cut by the screen edge is collected too, with fewer texts)
    hits = [(i, r) for i, r in enumerate(rows) if title.lower() in r.lower() and not r.startswith('# ')]
    if not hits:
        return -1
    return max(hits, key=lambda h: (len(h[1].split(' / ')), -h[0]))[0]


def badge(row, title):
    """The texts of the card before the title (the date badge)."""
    i = row.lower().find(title.lower())
    return row[:i] if i >= 0 else row


def cmd_evcheck(path, mode):
    rows = [l.rstrip('\n') for l in open(path, encoding='utf-8')] if os.path.exists(path) else []
    cards = [r for r in rows if not r.startswith('# ')]
    print(f"EVLIST {mode}: {len(cards)} cards collected; first 14: " + ' || '.join(c[:70] for c in cards[:14]))
    if mode == 'ref':
        return
    res = []

    def ok(name, cond, info=''):
        res.append(cond)
        print(f"  {'PASS' if cond else 'FAIL'} {name}{(': ' + info) if info else ''}")

    idx = {t: find(rows, t) for t in DEC_TITLES + ['Блага Димитрова', 'Умберто Еко', 'Никулден', 'Богоявление · Йордановден']}
    rep = lambda t: rows[idx[t]][:110] if idx[t] >= 0 else 'absent'
    allt = '\n'.join(rows)
    ok('no „Повтаря се всяка година“ text in the list', 'Повтаря се' not in allt and 'повтаря се' not in allt)
    jan26 = jan26_in(cards)
    if mode == 'dec13':
        ok('Никулден (6 Dec, past) absent', idx['Никулден'] < 0, rep('Никулден'))
        k = idx['Коледа — Дядо Коледа пристига']
        ok('Коледа listed with 18–23 and ДЕК', k >= 0 and re.search(r'18\s?[–-]\s?23', badge(rows[k], 'Коледа')) is not None and 'дек' in rows[k].lower(), rep('Коледа — Дядо Коледа пристига'))
        k = idx['Игнажден']
        ok('Игнажден listed with 20', k >= 0 and re.search(r'(?<!\d)20(?!\d)', badge(rows[k], 'Игнажден')) is not None, rep('Игнажден'))
        k = idx['Нова година']
        ok('Нова година listed with 21–23', k >= 0 and re.search(r'21\s?[–-]\s?23', badge(rows[k], 'Нова година')) is not None, rep('Нова година'))
        k = idx['Празник на пелина']
        ok('Празник на пелина listed with no day (month only)', k >= 0 and not DAYNUM.search(badge(rows[k], 'Празник на пелина')) and 'дек' in rows[k].lower(), rep('Празник на пелина'))
        k = idx['Блага Димитрова']
        ok('Блага Димитрова 2 ЯНУ', k >= 0 and re.search(r'(?<!\d)2(?!\d)', badge(rows[k], 'Блага')) is not None and 'яну' in rows[k].lower(), rep('Блага Димитрова'))
        k = idx['Умберто Еко']
        ok('Умберто Еко 5 ЯНУ', k >= 0 and re.search(r'(?<!\d)5(?!\d)', badge(rows[k], 'Умберто')) is not None and 'яну' in rows[k].lower(), rep('Умберто Еко'))
        order = [idx[t] for t in ['Коледа — Дядо Коледа пристига', 'Игнажден', 'Нова година', 'Празник на пелина', 'Блага Димитрова', 'Умберто Еко']]
        ok('order Коледа < Игнажден < Нова година < Празник на пелина < Блага Димитрова < Умберто Еко', all(i >= 0 for i in order) and order == sorted(order), str(order))
        ok('no 2026 January event (Джек Лондон, Тодор Каблешков, Бенджамин Франклин, Райна Княгиня, Стоян Михайловски, old „Богоявление“) in the list', not jan26, str(jan26))
        ok('the 2027 „Богоявление · Йордановден“ is listed', idx['Богоявление · Йордановден'] >= 0, rep('Богоявление · Йордановден'))
    elif mode == 'dec21':
        k = idx['Коледа — Дядо Коледа пристига']
        ok('Коледа (18–23, ongoing) still listed', k >= 0, rep('Коледа — Дядо Коледа пристига'))
        ok('Коледа comes before Нова година and January', k >= 0 and all(k < idx[t] or idx[t] < 0 for t in ('Нова година', 'Блага Димитрова', 'Празник на пелина')), str((k, idx['Нова година'], idx['Блага Димитрова'])))
        ok('Игнажден (20 Dec, past) absent', idx['Игнажден'] < 0, rep('Игнажден'))
        ok('Нова година (21–23) listed', idx['Нова година'] >= 0, rep('Нова година'))
        ok('Празник на пелина (December, no day) still listed', idx['Празник на пелина'] >= 0, rep('Празник на пелина'))
        ok('Блага Димитрова listed', idx['Блага Димитрова'] >= 0, rep('Блага Димитрова'))
        ok('no 2026 January event', not jan26, str(jan26))
    elif mode == 'jan01':
        dec = [t for t in DEC_TITLES if idx[t] >= 0]
        ok('no December 2026 event (Коледа, Игнажден, Нова година, Празник на пелина)', not dec, str(dec))
        ok('January 2027 listed: Блага Димитрова (2 ЯНУ) before Умберто Еко', 0 <= idx['Блага Димитрова'] < idx['Умберто Еко'], rep('Блага Димитрова'))
        ok('Умберто Еко listed', idx['Умберто Еко'] >= 0, rep('Умберто Еко'))
        ok('no 2026 January event', not jan26, str(jan26))
    print(f"EVCHECK {mode}: {'PASS' if res and all(res) else 'FAIL'} ({sum(res)}/{len(res)})")


def cmd_calmarks(path):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    days, today = [], ''
    for n in r.iter('node'):
        d = n.get('content-desc') or ''
        m = re.match(r'(\d{1,2}) ([^\s,]+) (\d{4})', d)
        if not m:
            continue
        if 'има събития' in d or 'has events' in d.lower():
            days.append(int(m.group(1)))
        if 'днес' in d or 'today' in d.lower():
            today = d
    print(f"marked days: {sorted(set(days))}; today cell: [{today}]")


def cmd_after(path, rx, n):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    ts = [label(x) for x in r.iter('node') if label(x)]
    pat = re.compile(rx)
    for i, t in enumerate(ts):
        if pat.search(t):
            print(' | '.join(x[:60] for x in ts[i:i + int(n) + 1]))
            return
    print(f'no /{rx}/')


def cmd_around(path, rx, n):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    ts_ = [label(x) for x in r.iter('node') if label(x)]
    pat = re.compile(rx)
    n = int(n)
    for i, t in enumerate(ts_):
        if pat.search(t):
            print(' | '.join(x[:60] for x in ts_[max(0, i - n):i + 1]))
            return
    print(f'no /{rx}/')


def center(b):
    return f"{(b[0] + b[2]) // 2} {(b[1] + b[3]) // 2}"


def cmd_toggle(path, rx):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    parent = {c: p for p in r.iter() for c in p}
    pat = re.compile(rx)
    seen = ''
    for n in r.iter('node'):
        if not pat.search(label(n)):
            continue
        k = n
        for _ in range(6):
            if k is None or k.tag != 'node':
                break
            if k.get('checkable') == 'true':
                print(f"checked={k.get('checked')} @ {center(bounds(k))} (node {k.get('class')} {k.get('bounds')})")
                return
            kids = [c for c in k.iter('node') if c.get('checkable') == 'true']
            if len(kids) == 1:
                c = kids[0]
                print(f"checked={c.get('checked')} @ {center(bounds(c))} (child {c.get('class')} {c.get('bounds')})")
                return
            if len(kids) > 1:
                break
            k = parent.get(k)
        seen = label(n)
    print(f"unknown (no checkable node near [{seen[:40]}])" if seen else f'absent /{rx}/')


def opendb(d, name):
    p = os.path.join(d, name)
    if not os.path.exists(p) or os.path.getsize(p) == 0:
        return None
    t = tempfile.mkdtemp()
    for suf in ('', '-wal', '-shm'):
        if os.path.exists(p + suf):
            shutil.copy(p + suf, os.path.join(t, name + suf))
    try:
        return sqlite3.connect(os.path.join(t, name))
    except Exception:  # noqa: BLE001
        return None


def ts(ms, tz=None):
    try:
        from zoneinfo import ZoneInfo
        z = ZoneInfo(tz or 'Europe/Sofia')
    except Exception:  # noqa: BLE001
        z = datetime.timezone.utc
    return datetime.datetime.fromtimestamp(ms / 1000, z).strftime('%Y-%m-%d %H:%M %Z')


def cmd_rem(d):
    c = opendb(d, 'chitalishte.db')
    if c is None:
        print('REMINDERS: chitalishte.db missing')
        return
    try:
        rows = c.execute('select eventId, title, remindAtMillis from event_reminders order by remindAtMillis').fetchall()
    except Exception as e:  # noqa: BLE001
        print(f'REMINDERS: {e}')
        return
    print(f"REMINDERS ({len(rows)}): " + ' ; '.join(f"{r[0]} [{r[1]}] at {ts(r[2])}" for r in rows))


IDRX = re.compile(r'(ev:[\w:~.\-]+|event-[\w.\-]+)')


def strings_of(blob):
    if blob is None:
        return []
    s = bytes(blob).decode('utf-8', 'replace')
    return [x for x in re.findall(r'[^\x00-\x1f�]{3,}', s)]


def work_rows(d):
    c = opendb(d, 'androidx.work.workdb')
    if c is None:
        return None, 'workdb missing'
    try:
        cols = [r[1] for r in c.execute('pragma table_info(workspec)')]
        rows = c.execute('select id, state, worker_class_name, input, initial_delay, last_enqueue_time from workspec').fetchall()
        tags = {}
        for wid, tag in c.execute('select work_spec_id, tag from worktag'):
            tags.setdefault(wid, []).append(tag)
        sysid = {}
        try:
            for r in c.execute('select work_spec_id, system_id from SystemIdInfo'):
                sysid[r[0]] = r[1]
        except Exception:  # noqa: BLE001
            pass
    except Exception as e:  # noqa: BLE001
        return None, f'workdb: {e}'
    out = []
    for wid, st, cls, inp, delay, last in rows:
        if 'EventReminder' not in (cls or '') and 'LiveUpdate' not in (cls or ''):
            continue
        strs = strings_of(inp)
        ids = [m for s in strs for m in IDRX.findall(s)]
        out.append(dict(id=wid, state=STATES.get(st, st), cls=(cls or '').split('.')[-1], due=(last or 0) + (delay or 0),
                        ids=ids, strs=[s for s in strs if s not in ('title', 'id')][:6], tags=[t for t in tags.get(wid, []) if 'event' in t], job=sysid.get(wid)))
    return out, None


def cmd_work(d, tz=None):
    rows, err = work_rows(d)
    if rows is None:
        print(f'WORK: {err}')
        return
    print(f"WORK ({len(rows)} event-reminder / live-update specs):")
    for r in sorted(rows, key=lambda r: r['due']):
        print(f"  {r['cls']} {r['state']} due {ts(r['due'], tz)} job {r['job']} ids {r['ids']} strings {[s[:50] for s in r['strs']]} tags {r['tags']}")


def cmd_due(d, keyrx):
    rows, err = work_rows(d)
    if rows is None:
        return
    pat = re.compile(keyrx)
    for r in rows:
        if r['state'] == 'ENQUEUED' and r['cls'] == 'EventReminderWorker' and any(pat.search(s) for s in r['strs'] + r['ids']) and r['job'] is not None:
            print(r['job'])


def cmd_notif(f):
    txt = open(f, encoding='utf-8', errors='replace').read()
    blocks = re.split(r'\n\s*NotificationRecord\(', txt)
    hits = []
    for b in blocks[1:]:
        if 'pkg=org.chyavorec.app' not in b[:400]:
            continue
        if 'Напомняне за събитие' in b or 'Event reminder' in b:
            t = re.search(r'android\.text=\S+ \(([^)]*)\)', b)
            w = re.search(r'when=(\d+)', b)
            hits.append(f"[{t.group(1) if t else '?'}]" + (f" when {ts(int(w.group(1)))}" if w else ''))
    print(f"EVENT REMINDER NOTIFICATIONS: {len(hits)} {' '.join(hits)}")


if __name__ == '__main__':
    c, a = sys.argv[1], sys.argv[2:]
    {'seq': cmd_seq, 'merge': cmd_merge, 'evcheck': cmd_evcheck, 'calmarks': cmd_calmarks, 'after': cmd_after,
     'toggle': cmd_toggle, 'around': cmd_around, 'rem': cmd_rem, 'work': cmd_work, 'due': cmd_due, 'notif': cmd_notif}[c](*a)
