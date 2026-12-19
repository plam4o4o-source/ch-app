"""TEMPORARY helpers of the 1.2.55 check (w35c.sh, debug/w30-check → emulator-results/v155check).

  w35c.py below UI TEXT         the centre "x y" of the first clickable node that starts below the node with TEXT
                                (the first badge under „Значки“)
  w35c.py still DIR [DIR2]      burst screenshots (DIR/NN.png): the share of the screen that differs from the last
                                shot, per shot → "STILL" (all < 0.5 %) or "MOVES" with the list
  w35c.py apkdelta NEW BASE     the two APKs by group (1.2.54 → 1.2.55)
"""
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))


def cmd_below(ui, text):
    import xml.etree.ElementTree as ET
    try:
        root = ET.parse(ui).getroot()
    except Exception:  # noqa: BLE001
        return
    nodes = []
    for n in root.iter('node'):
        m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
        if m:
            nodes.append((n, tuple(map(int, m.groups()))))
    hit = next((b for n, b in nodes if (n.get('text') or '') == text), None)
    if not hit:
        return
    cands = [b for n, b in nodes if n.get('clickable') == 'true' and b[1] >= hit[3] - 4 and b[3] - b[1] > 40]
    if cands:
        b = min(cands, key=lambda b: (b[1], b[0]))
        print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)


def cmd_still(*dirs):
    from PIL import Image
    import numpy as np
    d = next((x for x in dirs if os.path.isdir(x) and os.listdir(x)), None)
    if not d:
        print("STILL?: no burst shots")
        return
    fs = sorted(f for f in os.listdir(d) if f.endswith(('.png', '.jpg')))
    g = [np.asarray(Image.open(os.path.join(d, f)).convert('L').resize((270, 600)), dtype=np.int16) for f in fs]
    if len(g) < 2:
        print("STILL?: one shot")
        return
    last = g[-1]
    ch = [float((np.abs(x - last) > 14).mean() * 100) for x in g]
    tag = 'STILL (every shot within 0.5 % of the last)' if max(ch[:-1]) < 0.5 else 'MOVES'
    print(f"{tag}: {len(fs)} shots, changed vs the last: {' '.join(f'{v:.1f}%' for v in ch)}")


def cmd_apkdelta(new, base, lb='1.2.54', ln='1.2.55'):
    import w33c
    import zipfile
    a, b = w33c._groups(new), w33c._groups(base)
    sn, sb = os.path.getsize(new), os.path.getsize(base)
    print(f"group | {lb} (bytes, compressed) | {ln} | delta")
    print("---|---|---|---")
    for k in sorted(set(a) | set(b), key=lambda k: -(a.get(k, 0))):
        print(f"{k} | {b.get(k, 0)} | {a.get(k, 0)} | {a.get(k, 0) - b.get(k, 0):+d}")
    x = a.get('lib/x86_64', 0) - b.get('lib/x86_64', 0)
    print(f"APK file | {sb} | {sn} | {sn - sb:+d} ({(sn - sb) / 1024:+.1f} KiB, {(sn - sb) * 100.0 / max(1, sb):+.2f} %)")
    print(f"without lib/x86_64 (the shipped ABIs) | | | {sn - sb - x:+d} ({(sn - sb - x) / 1024:+.1f} KiB)")


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'below': cmd_below, 'still': cmd_still, 'apkdelta': cmd_apkdelta}[c](*args)
