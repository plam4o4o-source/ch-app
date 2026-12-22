"""TEMPORARY helpers of the 1.2.58 check (w38c.sh, debug/w30-check → emulator-results/v158check).
  w38c.py cardbox UI H            "l t r b" of the front card in „Моето“ (the largest clickable node in the top 70 %
                                  whose subtree names „Тихомир Демо“), or nothing
  w38c.py corners PNG l t r b OUT the bottom corners of the front card: is something other than the page drawn just
                                  outside the rounded corner (a sliver of the back card)? Saves a 4× crop to OUT
  w38c.py region DIR l t r b      shots back to back in DIR: how much the box changes between them → STILL / MOVES
  w38c.py diff A B l t r b        how much the box differs between two shots (mean abs, 0–255)
  w38c.py bounds UI ATTR REGEX    "l t r b" of the first node whose ATTR matches REGEX
"""
import os
import re
import sys
import xml.etree.ElementTree as ET


def _b(n):
    m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def cmd_cardbox(ui, h):
    h = int(h)
    best = None
    for n in ET.parse(ui).getroot().iter('node'):
        b = _b(n)
        if not b or n.get('clickable') != 'true' or b[1] > h * 70 // 100:
            continue
        txt = ' '.join((c.get('text') or '') + ' ' + (c.get('content-desc') or '') for c in n.iter('node'))
        if 'Тихомир Демо' not in txt:
            continue
        area = (b[2] - b[0]) * (b[3] - b[1])
        if best is None or area > best[0]:
            best = (area, b)
    if best:
        print(*best[1])


def _img(p):
    from PIL import Image
    return Image.open(p).convert('RGB')


def _dist(a, b):
    return sum(abs(x - y) for x, y in zip(a, b)) / 3


def cmd_corners(png, l, t, r, b, out):
    l, t, r, b = map(int, (l, t, r, b))
    im = _img(png)
    w, h = im.size
    res = []
    for side, x0 in (('left', l), ('right', r)):
        inner = 3 if side == 'left' else -4
        corner = im.getpixel((max(0, min(w - 1, x0 + inner)), max(0, min(h - 1, b - 4))))
        page = im.getpixel((max(0, min(w - 1, x0 - 12 if side == 'left' else x0 + 12)), max(0, min(h - 1, b - 4))))
        face = im.getpixel((max(0, min(w - 1, x0 + (30 if side == 'left' else -30))), max(0, min(h - 1, b - 30))))
        d_page, d_face = _dist(corner, page), _dist(corner, face)
        verdict = 'page (clean)' if d_page <= 18 else ('card face (square corner?)' if d_face <= 18 else 'OTHER colour — a sliver?')
        res.append(f'{side}: corner {corner} page {page} face {face} → {verdict}')
        box = (max(0, x0 - 40), max(0, b - 60), min(w, x0 + 40), min(h, b + 20))
        im.crop(box).resize(((box[2] - box[0]) * 4, (box[3] - box[1]) * 4)).save(f'{out}-{side}.png')
    print('; '.join(res))


def cmd_region(d, l, t, r, b):
    l, t, r, b = map(int, (l, t, r, b))
    fs = sorted(f for f in os.listdir(d) if f.endswith('.png'))
    if len(fs) < 2:
        print('too few shots')
        return
    ims = [_img(os.path.join(d, f)).crop((l, t, r, b)).resize((max(1, (r - l) // 4), max(1, (b - t) // 4))) for f in fs]
    ch = []
    for a, c in zip(ims, ims[1:]):
        pa, pc = list(a.getdata()), list(c.getdata())
        ch.append(sum(1 for x, y in zip(pa, pc) if _dist(x, y) > 12) * 100.0 / max(1, len(pa)))
    tag = 'STILL' if max(ch) < 0.5 else 'MOVES'
    print(f"{tag}: {len(fs)} shots, box changed between neighbours: {' '.join(f'{v:.1f}%' for v in ch)}")


def cmd_diff(pa, pb, l, t, r, b):
    l, t, r, b = map(int, (l, t, r, b))
    a, c = _img(pa).crop((l, t, r, b)), _img(pb).crop((l, t, r, b))
    xa, xc = list(a.getdata()), list(c.getdata())
    print(f'{sum(_dist(x, y) for x, y in zip(xa, xc)) / max(1, len(xa)):.2f}')


def cmd_bounds(ui, attr, rx):
    r = re.compile(rx)
    for n in ET.parse(ui).getroot().iter('node'):
        if r.search(n.get(attr) or ''):
            b = _b(n)
            if b:
                print(*b)
                return


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'cardbox': cmd_cardbox, 'corners': cmd_corners, 'region': cmd_region, 'diff': cmd_diff, 'bounds': cmd_bounds}[c](*args)
