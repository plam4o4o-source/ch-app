"""TEMPORARY helpers of the wave 40 check (w40c.sh, debug/w30-check → emulator-results/v160check).
  w40c.py nrec DUMP PKG ID count|detail   the day notice in `dumpsys notification --noredact`
  w40c.py alarms DUMP PKG                 the app's DAY_NOTICE alarms in `dumpsys alarm`
  w40c.py bounds UI "A|B" center|box      the first node whose text/content-desc starts with A or B
  w40c.py chip UI N                       "x y" of the N-th name chip of the greeting editor (1-based)
  w40c.py chipsel UI                      the selected chip's text
  w40c.py pdiff A.png B.png "l t r b"     % of changed pixels in the box
  w40c.py pngsize F                       "WxH" of a PNG
"""
import re
import struct
import sys
import xml.etree.ElementTree as ET


def _recs(path, pkg, nid):
    t = open(path, encoding='utf-8', errors='replace').read()
    out = []
    for r in re.split(r'\n\s*NotificationRecord\(', t)[1:]:
        head = r.split('\n', 1)[0]
        if f'pkg={pkg} ' in head and re.search(rf'\bid={nid}\b', head):
            out.append(r[:20000])
    return out


def _g(r, k):
    m = re.search(rf'{re.escape(k)}=(?:String|SpannableString|Bitmap|Icon)? ?\(?([^\n]*)', r)
    return (m.group(1).strip().rstrip(')') if m else '-')[:300]


def cmd_nrec(path, pkg, nid, mode):
    recs = _recs(path, pkg, nid)
    if mode == 'count':
        print(len(recs))
        return
    if not recs:
        print('NONE')
        return
    r = recs[0]
    acts = re.findall(r'\[\d+\] "([^"]*)" -> PendingIntent', r)
    pic = bool(re.search(r'android\.picture(Icon)?=(Bitmap|Icon)', r)) or 'android.picture=' in r and 'android.picture=null' not in r
    tmpl = _g(r, 'android.template').split('$')[-1]
    vis = (re.search(r'\bvis(?:ibility)?=([A-Z_]+|-?\d)', r) or [0, '?'])[1]
    chan = (re.search(r'channel=([^ ,]+)', r) or [0, '?'])[1]
    m = re.search(r'publicNotification=\s*\n\s*(\S+)', r)
    pub = bool(m) and m.group(1) != 'None'
    when = (re.search(r'\bwhen=(\d+)', r) or [0, '0'])[1]
    import datetime
    when = datetime.datetime.fromtimestamp(int(when) / 1000).strftime('%Y-%m-%d %H:%M:%S') if when != '0' else '?'
    tmo = (re.search(r'timeout=([^ ,\n]+)', r) or re.search(r'mTimeoutAfter=([^ ,\n]+)', r) or [0, '?'])[1]
    print(f"title=[{_g(r, 'android.title')}] text=[{_g(r, 'android.text')}] bigText=[{_g(r, 'android.bigText')}] "
          f"actions={acts} picture={'YES' if pic else 'no'} template={tmpl} channel={chan} vis={vis} publicVersion={'yes' if pub else 'no'} timeout={tmo} when={when} (runner TZ) records={len(recs)}")


def cmd_alarms(path, pkg):
    lines = open(path, encoding='utf-8', errors='replace').read().split('\n')
    seen = 0
    for i, l in enumerate(lines):
        if 'DAY_NOTICE' in l:
            blk = ' '.join(x.strip() for x in lines[max(0, i - 1):i + 2])
            print(re.sub(r'\s+', ' ', blk)[:330])
            seen += 1
    if not seen:
        print('(no DAY_NOTICE alarm)')


def _nodes(ui):
    try:
        return list(ET.parse(ui).getroot().iter('node'))
    except (ET.ParseError, OSError):
        return []


def _b(n):
    m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def cmd_bounds(ui, prefixes, mode):
    ps = prefixes.split('|')
    for n in _nodes(ui):
        v = [(n.get('text') or ''), (n.get('content-desc') or '')]
        b = _b(n)
        if b and any(x.startswith(p) for x in v for p in ps if p):
            print(f"{(b[0] + b[2]) // 2} {(b[1] + b[3]) // 2}" if mode == 'center' else f"{b[0]} {b[1]} {b[2]} {b[3]}")
            return


def _chips(ui):
    ns = _nodes(ui)
    label = None
    field = None
    for n in ns:
        t = n.get('text') or ''
        if label is None and re.match(r'(За чие име е картичката|Буквата на картичката|Whose name|The letter)', t):
            label = _b(n)
        if field is None and re.match(r'(Лично за|Personal)', t):
            field = _b(n)
    if not label:
        return ns, []
    top, bottom = label[3], (field[1] if field else label[3] + 260)
    texts = []
    for n in ns:
        b, t = _b(n), (n.get('text') or '')
        if b and t and top - 2 <= b[1] and b[3] <= bottom + 2 and b != label:
            texts.append((b, t, n))
    texts.sort(key=lambda x: x[0][0])
    return ns, texts


def cmd_chip(ui, k):
    _, texts = _chips(ui)
    k = int(k)
    if len(texts) >= k:
        b = texts[k - 1][0]
        print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)


def cmd_chipsel(ui):
    ns, texts = _chips(ui)
    sel = [(_b(n)) for n in ns if n.get('checked') == 'true' or n.get('selected') == 'true']
    out = []
    for b, t, _ in texts:
        if any(s and s[0] <= b[0] and b[2] <= s[2] and s[1] <= b[1] and b[3] <= s[3] for s in sel):
            out.append(t)
    print(', '.join(out) or '(none marked)', '| all:', ', '.join(t for _, t, _ in texts))


def cmd_pdiff(a, b, box):
    try:
        from PIL import Image, ImageChops
        l, t, r, bt = map(int, box.split())
        A = Image.open(a).convert('RGB').crop((l, t, r, bt))
        B = Image.open(b).convert('RGB').crop((l, t, r, bt))
        d = ImageChops.difference(A, B).convert('L').point(lambda v: 255 if v > 24 else 0)
        h = d.histogram()
        print(round(100.0 * h[255] / max(1, sum(h)), 2))
    except Exception as e:  # noqa: BLE001 — a helper of the harness: report, do not stop the part
        print(f'? ({e.__class__.__name__})')


def cmd_pngsize(f):
    try:
        with open(f, 'rb') as fh:
            h = fh.read(24)
        w, ht = struct.unpack('>II', h[16:24])
        print(f'{w}x{ht}')
    except Exception:  # noqa: BLE001
        print('?')


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'nrec': cmd_nrec, 'alarms': cmd_alarms, 'bounds': cmd_bounds, 'chip': cmd_chip, 'chipsel': cmd_chipsel,
     'pdiff': cmd_pdiff, 'pngsize': cmd_pngsize}[c](*args)
