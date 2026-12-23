"""TEMPORARY helpers of the ЯВОРА check (w39c.sh, debug/w30-check → emulator-results/v159check).
  w39c.py answer UI      the texts below the last question bubble („Вие: …“) and above the input field, in order
  w39c.py field UI       "l t r b" of the input field („Вашият въпрос“)
  w39c.py below UI A T   "x y" of the lowest node whose text/content-desc starts with T and lies below the last node that
                         contains A (the near link of the AI card, not the same title in the local answer above it)
  w39c.py pos UI T       "top bottom fieldtop" of the LAST node whose text/content-desc contains T ("absent" if none)
"""
import re
import sys
import xml.etree.ElementTree as ET


def _b(n):
    m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def _nodes(ui):
    try:
        return list(ET.parse(ui).getroot().iter('node'))
    except (ET.ParseError, OSError):
        return []


def _field(ns):
    for n in ns:
        if (n.get('content-desc') or '') == 'Вашият въпрос' or n.get('class') == 'android.widget.EditText':
            b = _b(n)
            if b:
                return b
    return None


def cmd_field(ui):
    b = _field(_nodes(ui))
    if b:
        print(*b)


def cmd_answer(ui):
    ns = _nodes(ui)
    f = _field(ns)
    bottom = f[1] if f else 10 ** 9
    q = None
    for n in ns:
        if (n.get('content-desc') or '').startswith('Вие: '):
            b = _b(n)
            if b and (q is None or b[1] >= q[1]):
                q = b
    top = q[3] if q else 0
    out, seen = [], set()
    for n in ns:
        b = _b(n)
        if not b or b[1] < top - 2 or b[3] > bottom + 2:
            continue
        for a in ('text', 'content-desc'):
            v = (n.get(a) or '').strip()
            if v and v not in seen and not v.startswith('Вие: '):
                seen.add(v)
                out.append(v)
    print(' | '.join(out) if out else '(nothing below the question)')


def cmd_below(ui, anchor, target):
    ns = _nodes(ui)
    top = None
    for n in ns:
        v = (n.get('text') or '') + ' ' + (n.get('content-desc') or '')
        b = _b(n)
        if anchor in v and b and (top is None or b[1] > top):
            top = b[1]
    if top is None:
        return
    best = None
    for n in ns:
        b = _b(n)
        if not b or b[1] <= top:
            continue
        if (n.get('text') or '').startswith(target) or (n.get('content-desc') or '').startswith(target):
            if best is None or b[1] > best[1]:
                best = b
    if best:
        print((best[0] + best[2]) // 2, (best[1] + best[3]) // 2)


def cmd_pos(ui, target):
    ns = _nodes(ui)
    f = _field(ns)
    best = None
    for n in ns:
        v = (n.get('text') or '') + ' ' + (n.get('content-desc') or '')
        b = _b(n)
        if target in v and b and (best is None or b[1] >= best[1]):
            best = b
    print(f"{best[1]} {best[3]} {f[1] if f else -1}" if best else 'absent')


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'answer': cmd_answer, 'field': cmd_field, 'below': cmd_below, 'pos': cmd_pos}[c](*args)
