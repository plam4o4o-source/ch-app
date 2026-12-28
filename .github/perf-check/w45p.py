"""TEMPORARY (debug/w30-check, v165): small helpers of w45c.sh.
  w45p.py resy UI.xml            — y (centre) of the catalogue's result line „N резултата …“ (empty if none)
  w45p.py flat DIR Y0 Y1         — per screenshot of a burst (named by ms): how much of the content band (Y0..Y1 of the
                                   height) differs from its dominant colour; a frame under 1.5 % = an empty content area
"""
import os
import re
import sys
import warnings
import xml.etree.ElementTree as ET

warnings.filterwarnings('ignore')


def cmd_resy(ui):
    try:
        root = ET.parse(ui).getroot()
    except Exception:  # noqa: BLE001
        return
    for n in root.iter('node'):
        t = n.get('text') or ''
        if re.match(r'^\d+ (резултат|result)', t):
            m = re.findall(r'\d+', n.get('bounds') or '')
            if len(m) == 4:
                print((int(m[1]) + int(m[3])) // 2)
                return


def cmd_after(ui, prefix, n):
    try:
        root = ET.parse(ui).getroot()
    except Exception:  # noqa: BLE001
        return
    out, on = [], False
    for nd in root.iter('node'):
        v = (nd.get('text') or nd.get('content-desc') or '').strip()
        if not v:
            continue
        if not on:
            on = v.startswith(prefix)
            continue
        if v in ('Начало', 'Каталог', 'Моето', 'Новини', 'Още') or v.startswith('ДЕМО ДАННИ'):
            continue
        out.append(v[:60])
        if len(out) >= int(n):
            break
    print(' | '.join(out))


def cmd_flat(d, y0, y1):
    from PIL import Image
    y0, y1 = float(y0), float(y1)
    fs = sorted((f for f in os.listdir(d) if f.endswith('.png')), key=lambda f: int(re.sub(r'\D', '', f) or 0))
    rows = []
    for f in fs:
        try:
            im = Image.open(os.path.join(d, f)).convert('L')
        except Exception:  # noqa: BLE001
            continue
        w, h = im.size
        band = im.crop((0, int(h * y0), w, int(h * y1))).resize((w // 6, int(h * (y1 - y0)) // 6))
        hist = band.histogram()
        dom = max(range(256), key=lambda i: hist[i])
        px = list(band.getdata())
        busy = sum(1 for p in px if abs(p - dom) > 14) * 100.0 / max(1, len(px))
        rows.append((f[:-4], busy))
        print(f'  t={f[:-4]} busy {busy:.1f}%')
    if not rows:
        print('FLAT no frames')
        return
    lo = min(rows, key=lambda r: r[1])
    empty = [r[0] for r in rows if r[1] < 1.5]
    print(f'frames {len(rows)}; flattest t={lo[0]} ms busy {lo[1]:.1f}%; empty-looking frames (<1.5 %): {len(empty)} {empty[:6]}')


if __name__ == '__main__':
    c, *a = sys.argv[1:]
    {'resy': cmd_resy, 'flat': cmd_flat, 'after': cmd_after}[c](*a)
