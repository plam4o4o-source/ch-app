"""TEMPORARY helpers of the 1.2.57 check (w37c.sh, debug/w30-check → emulator-results/v157check).
  w37c.py seg UI          which wallet segment is selected: library | centre | none (the switch „Библиотека / Читалище“)
  w37c.py peek UI W H     "x y" of the visible strip of the card behind in the wallet (a clickable node without text
                          under the front card), or nothing
"""
import re
import sys
import xml.etree.ElementTree as ET


def nodes(path):
    return list(ET.parse(path).getroot().iter('node'))


def bounds(n):
    m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def cmd_seg(ui):
    sel = {}
    ns = nodes(ui)
    parent = {}
    for p in ns:
        for c in p:
            parent[c] = p
    for n in ns:
        t = (n.get('text') or '').strip()
        if t in ('Библиотека', 'Читалище'):
            s, k = n, 0
            while s is not None and k < 4:
                if s.get('selected') == 'true':
                    sel[t] = True
                    break
                s, k = parent.get(s), k + 1
            sel.setdefault(t, False)
    if not sel:
        print('none (no switch)')
    elif sel.get('Читалище'):
        print('centre')
    elif sel.get('Библиотека'):
        print('library')
    else:
        print('unknown ' + str(sel))


def cmd_peek(ui, w, h):
    w, h = int(w), int(h)
    ns = nodes(ui)
    sw = [bounds(n) for n in ns if (n.get('text') or '').strip() in ('Библиотека', 'Читалище')]
    top_switch = min((b[1] for b in sw if b), default=h * 60 // 100)
    cl = []
    for n in ns:
        b = bounds(n)
        if not b or n.get('clickable') != 'true':
            continue
        if b[3] > top_switch + 4 or b[1] < h * 6 // 100:
            continue
        area = (b[2] - b[0]) * (b[3] - b[1])
        if area < w * h // 40:
            continue
        has_text = any((c.get('text') or c.get('content-desc') or '').strip() for c in n.iter('node'))
        cl.append((b, has_text, area))
    back = [c for c in cl if not c[1]]
    front = [c for c in cl if c[1]]
    if not back:
        return
    b = max(back, key=lambda c: c[2])[0]
    f = max(front, key=lambda c: c[2])[0] if front else None
    if f is None:
        print(f'{(b[0] + b[2]) // 2} {(b[1] + b[3]) // 2}')
    elif b[3] > f[3] + 8:
        print(f'{(b[0] + b[2]) // 2} {(f[3] + b[3]) // 2}')
    elif b[1] < f[1] - 8:
        print(f'{(b[0] + b[2]) // 2} {(b[1] + f[1]) // 2}')
    elif b[2] > f[2] + 8:
        print(f'{(f[2] + b[2]) // 2} {(b[1] + b[3]) // 2}')
    elif b[0] < f[0] - 8:
        print(f'{(b[0] + f[0]) // 2} {(b[1] + b[3]) // 2}')


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'seg': cmd_seg, 'peek': cmd_peek}[c](*args)
