"""Helpers for w27c.sh (TEMPORARY, debug/w27-check; results in emulator-results/v146check).

  w27c.py badges UI.xml               opening-hours texts (badges, hours lines, block headers) with bounds and height
  w27c.py wlines UI.xml               the opening-hours line of every main widget on the screen: "pkg=[text]" per package
  w27c.py consent UI.xml REGEX        the checkbox state of the consent row: "checkable=… checked=…" (from the node or
                                      the nearest checkable ancestor), "unknown" if none is checkable, "absent"
  w27c.py gap UI.xml DENS             a dialog with a „Затвори“/„Close“ button: the lowest node above the button, the gap
  w27c.py where UI.xml REGEX W        nodes whose text / content-desc matches REGEX: centre x as % of W, bounds
  w27c.py cols UI.xml W H [MINX]      big clickable cards / cells (≥ 120 px) in the content area: count, columns by left x
  w27c.py textw UI.xml W DENS         the widest long text nodes: left / right margins, width in px and dp
  w27c.py sizes UI.xml                file sizes in the texts (number + unit): every one, and the units used
  w27c.py rows UI.xml TOP BOTTOM      clickable rows between TOP and BOTTOM: the texts inside each (empty = no text)
  w27c.py fields UI.xml               EditText fields: text, bounds; error texts („Моля…“, „Провери…“) with bounds
"""
import re
import sys
import xml.etree.ElementTree as ET


def bounds(n):
    m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def root_of(path):
    try:
        return ET.parse(path).getroot()
    except Exception:  # noqa: BLE001
        return None


def label(n):
    return ((n.get('text') or '').strip() or (n.get('content-desc') or '').strip())


HRS = re.compile(r'(Отворено|Затворено|Затваря|Отваря|библиотеката|Open|Closed|Closing|Opens|library|'
                 r'Понеделник|Събота|Monday|Saturday|Mon|\d\d:\d\d)')
HEAD = re.compile(r'^(Читалище|Библиотека|Community centre|Library|Работно време|Opening hours)$')


def cmd_badges(path):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    seen = set()
    for n in r.iter('node'):
        t = label(n)
        if not t or t in seen:
            continue
        if HRS.search(t) or HEAD.match(t):
            b = bounds(n)
            if b is None:
                continue
            seen.add(t)
            print(f"[{t}] y={b[1]}-{b[3]} h={b[3] - b[1]} x={b[0]}-{b[2]}")


def cmd_wlines(path):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    out = []
    for n in r.iter('node'):
        rid = n.get('resource-id') or ''
        if rid.endswith(':id/widget_open_text'):
            out.append(f"{rid.split(':id/')[0]}=[{(n.get('text') or '').strip()}]")
    print(' '.join(out) if out else 'none')


def cmd_consent(path, rx):
    r = root_of(path)
    if r is None:
        print('absent (no dump)')
        return
    parent = {c: p for p in r.iter() for c in p}
    pat = re.compile(rx)
    for n in r.iter('node'):
        if pat.search(label(n)):
            k = n
            for _ in range(5):
                if k is None or k.tag != 'node':
                    break
                if k.get('checkable') == 'true':
                    print(f"checkable=true checked={k.get('checked')} bounds={k.get('bounds')}")
                    return
                k = parent.get(k)
            print(f"unknown (no checkable node) bounds={n.get('bounds')}")
            return
    print('absent')


def cmd_gap(path, dens):
    dens = int(dens)
    r = root_of(path)
    if r is None:
        print('gap: no dump')
        return
    nodes = [(n, bounds(n)) for n in r.iter('node') if bounds(n)]
    btn = None
    for n, b in nodes:
        if label(n) in ('Затвори', 'Close'):
            btn = (n, b)
    if btn is None:
        print('gap: no „Затвори“/„Close“ button')
        return
    bb = btn[1]
    # the dialog: the smallest node that holds the button and is narrower than the screen
    sw = max(b[2] for _, b in nodes)
    holders = [b for n, b in nodes if b[0] <= bb[0] and b[2] >= bb[2] and b[1] <= bb[1] and b[3] >= bb[3] and b != bb]
    narrow = [b for b in holders if (b[2] - b[0]) < sw * 0.97 or (b[3] - b[1]) < (max(x[3] for x in holders) * 0.9 if holders else 0)]
    pick = narrow or holders
    dlg = max(pick, key=lambda b: (b[2] - b[0]) * (b[3] - b[1])) if pick else None
    above = [(b[3], label(n)) for n, b in nodes if label(n) and b[3] <= bb[1] + 2 and (dlg is None or (b[1] >= dlg[1] and b[0] >= dlg[0] and b[2] <= dlg[2]))]
    if not above:
        print(f"gap: button {bb}, nothing above it in the dialog {dlg}")
        return
    low, what = max(above)
    g = bb[1] - low
    texts = [t for _, t in sorted(above)]
    print(f"gap: dialog {dlg}; lowest text above the button [{what[:40]}] bottom {low}; button top {bb[1]}; "
          f"gap {g} px = {g * 160 / dens:.0f} dp; texts: {' | '.join(t[:30] for t in texts[-8:])}")


def cmd_where(path, rx, W):
    W = int(W)
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    pat = re.compile(rx)
    k = 0
    for n in r.iter('node'):
        t = label(n)
        if t and pat.search(t):
            b = bounds(n)
            if not b:
                continue
            cx = (b[0] + b[2]) // 2
            print(f"[{t[:60]}] cx={cx} ({100 * cx // max(W, 1)}% of W) bounds={b}")
            k += 1
            if k >= 8:
                break
    if k == 0:
        print(f"none for /{rx}/")


def cmd_cols(path, W, H, minx='0'):
    W, H, minx = int(W), int(H), int(minx)
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    cells = []
    for n in r.iter('node'):
        if n.get('clickable') != 'true':
            continue
        b = bounds(n)
        if not b:
            continue
        w, h = b[2] - b[0], b[3] - b[1]
        if w < 120 or h < 120 or b[1] < H * 0.06 or b[3] > H * 0.97 or b[0] < minx or w > W * 0.98:
            continue
        cells.append(b)
    lefts = sorted({round(b[0] / 20) * 20 for b in cells})
    widths = sorted({round((b[2] - b[0]) / 20) * 20 for b in cells})
    print(f"{len(cells)} cards/cells (≥120 px, x ≥ {minx}); columns by left x: {lefts[:12]}; widths: {widths[:10]}")


def cmd_textw(path, W, dens):
    W, dens = int(W), int(dens)
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    rows = []
    for n in r.iter('node'):
        t = (n.get('text') or '').strip()
        b = bounds(n)
        if b and len(t) >= 60:
            rows.append((b[2] - b[0], b, t))
    rows.sort(reverse=True)
    if not rows:
        print('no long text nodes')
        return
    for w, b, t in rows[:3]:
        print(f"width {w} px = {w * 160 / dens:.0f} dp; left {b[0]} right margin {W - b[2]} (W {W}); [{t[:50]}]")


SIZE = re.compile(r'(\d+(?:[.,]\d+)?)\s?(Б|КБ|МБ|ГБ|B|KB|MB|GB|kB|KiB|MiB|Kb|Mb|кБ|кб|мб|Кб|Мб)(?![\w])')


def cmd_sizes(path):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    found = []
    for n in r.iter('node'):
        for k in ('text', 'content-desc'):
            t = n.get(k) or ''
            for m in SIZE.finditer(t):
                found.append(m.group(0))
    units = sorted({re.sub(r'^[\d.,\s]+', '', f) for f in found})
    print(f"{len(found)} size(s); units {units}; {' | '.join(found[:14])}")


def cmd_rows(path, top, bottom):
    top, bottom = int(top), int(bottom)
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    k = 0
    empty = 0
    for n in r.iter('node'):
        if n.get('clickable') != 'true':
            continue
        b = bounds(n)
        if not b or b[1] < top or b[3] > bottom or (b[3] - b[1]) < 90:
            continue
        ts = [label(c) for c in n.iter('node') if label(c)]
        k += 1
        if not ts:
            empty += 1
        print(f"row {k} y={b[1]}-{b[3]}: {' / '.join(t[:40] for t in ts[:4]) or '(NO TEXT)'}")
    print(f"rows {k}, without text {empty}")


def cmd_fields(path):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    for n in r.iter('node'):
        b = bounds(n)
        if n.get('class') == 'android.widget.EditText':
            print(f"FIELD [{(n.get('text') or '')[:50]}] focused={n.get('focused')} y={b[1] if b else '?'}")
    for n in r.iter('node'):
        t = label(n)
        if t and re.search(r'^(Моля|Провери|Имейлът|Нужно е|Please|Check the|The e-mail|Consent|You need)', t):
            b = bounds(n)
            print(f"ERROR [{t[:70]}] y={b[1] if b else '?'}")


if __name__ == '__main__':
    c, a = sys.argv[1], sys.argv[2:]
    {'badges': cmd_badges, 'wlines': cmd_wlines, 'consent': cmd_consent, 'gap': cmd_gap, 'where': cmd_where,
     'cols': cmd_cols, 'textw': cmd_textw, 'sizes': cmd_sizes, 'rows': cmd_rows, 'fields': cmd_fields}[c](*a)
