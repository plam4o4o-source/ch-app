"""TEMPORARY helpers of the 1.2.53 check (w33c.sh, debug/w30-check → emulator-results/v153check).

  w33c.py motion TMP TAP_S PICK PREFIX SMALL [reduced]
        the motion after TAP_S s in the frames of a recording (TMP/fNNNNN.jpg + TMP/times.txt, from w32c.py frames):
        per frame the number of pixels that changed (270x600 grey, |d| > 14) — small Lottie views count too (the
        1.2.51 check used the mean difference, which missed them). The motion = the first changed frame after the
        tap and every changed frame up to W33_GAP (1.2) s after the previous one (at most 8 s); the small frames
        (→ SMALL) cover the whole recording at ~4 per second. Picks (full size → PICK):
        25 / mid / 75 % and 0.4 s after its end; reduced — the first changed frame, +0.2 s and the end, with the
        verdict STILL (≤ 0.4 s) or ANIMATES. W33_HALF=1 — the picks at half size. The largest share of the screen that changed in one frame, and the
        scattered change (CONFETTI-LIKE: ≥ 4 frames with ≥ 12 changed 30 px cells between 8 and 80 % of the height).
        W33_PICKS="0.45 1.2" — also the frames that long after the start of the motion (-at0.45, -at1.2).
  w33c.py pickat TMP TAP_S DT DEST          the frame shown DT s after the tap (full size) → DEST
  w33c.py hprof HPROF [MAPPING]             the classes of com.airbnb.lottie loaded in a heap dump (Android hprof;
                                            obfuscated names translated with the R8 mapping) — "LOTTIE …" line
  w33c.py apkdelta NEW.apk BASE.apk         the APKs by group (dex, lib/<abi>, res/raw, res, arsc, assets, …),
                                            compressed sizes and the difference; without lib/x86_64 = the shipped ABIs
  w33c.py slide UI                          „Слайд X от Y“ of the year story in a dump → "X Y"
  w33c.py onscreen UI W H TEXT              a node with TEXT centred on the screen? → "yes x y" / "no"
"""
import os
import re
import shutil
import struct
import sys
import zipfile


def _frames(tmp):
    fs = sorted(f for f in os.listdir(tmp) if f.endswith('.jpg'))
    tp = os.path.join(tmp, 'times.txt')
    times = [float(v) for v in open(tp).read().split()] if os.path.exists(tp) else []
    if len(times) < len(fs):
        times += [(times[-1] if times else 0.0) + 0.033 * (i + 1) for i in range(len(fs) - len(times))]
    return fs, times


def _grey(path):
    from PIL import Image
    import numpy as np
    im = Image.open(path)
    w, h = im.size
    sz = (270, 600) if h >= w else (600, 270)
    return np.asarray(im.convert('L').resize(sz), dtype=np.int16)


def _at(times, t):
    k = 0
    for i, v in enumerate(times):
        if v <= t + 1e-6:
            k = i
    return k


def _small(src, dst):
    from PIL import Image
    im = Image.open(src).convert('RGB')
    s = 300 / max(1, min(im.size))
    im.resize((max(1, int(im.width * s)), max(1, int(im.height * s)))).save(dst, quality=78)


def cmd_motion(tmp, tap_s, pick, prefix, small, mode=''):
    import numpy as np
    fs, times = _frames(tmp)
    os.makedirs(pick, exist_ok=True)
    os.makedirs(small, exist_ok=True)
    tag = f"MOTION {prefix}{' reduced' if mode else ''}"
    if len(fs) < 4:
        print(f"{tag}: only {len(fs)} frames")
        return
    tap = float(tap_s)
    g = [_grey(os.path.join(tmp, f)) for f in fs]
    npx = float(g[0].size)
    ch = [0] + [int((np.abs(g[i] - g[i - 1]) > 14).sum()) for i in range(1, len(g))]
    t0 = _at(times, tap - 0.1)
    moving = [i for i in range(t0 + 1, len(g)) if ch[i] > 6]
    if not moving:
        print(f"{tag}: NO CHANGE after the tap (max {max(ch[t0 + 1:] or [0])} px)")
        shutil.copy(os.path.join(tmp, fs[-1]), os.path.join(pick, f'{prefix}-end.jpg'))
        return
    # run 1: with a gap of 0.5 s most motions ended after their first frame — the software-rendered emulator draws a
    # new frame only every few hundred ms while loading; now gaps up to W33_GAP (1.2 s) belong to the motion
    gap = float(os.environ.get('W33_GAP', '1.2'))
    seg = [moving[0]]
    for i in moving[1:]:
        if times[i] - times[seg[-1]] <= gap and times[i] - times[seg[0]] <= 8.0:
            seg.append(i)
        elif times[i] - times[seg[-1]] > gap:
            break
    a, b = seg[0], seg[-1]
    ta, tb = times[a], times[b]
    area = max(ch[i] for i in seg) / npx
    # scattered change: 30x30 px cells (of the 270x600 frame) with ≥ 8 changed px, in the band 8–80 % of the height
    # (the snackbar at the bottom and the status bar left out); confetti = many cells in several frames (a page
    # transition looks the same — the verdict only means something on a screen that does not change otherwise)
    def cells(i):
        d = np.abs(g[i] - g[i - 1]) > 14
        hh, ww = d.shape
        d = d[int(hh * 0.08):int(hh * 0.80), :]
        n = 0
        for y in range(0, d.shape[0] - 29, 30):
            for x in range(0, ww - 29, 30):
                if d[y:y + 30, x:x + 30].sum() >= 8:
                    n += 1
        return n
    sc = [cells(i) for i in seg]
    big = sum(1 for v in sc if v >= 12)
    conf = (f'CONFETTI-LIKE ({big} frames with ≥ 12 scattered cells, max {max(sc)})' if big >= 4
            else f'no scattered motion ({big} frames with ≥ 12 cells, max {max(sc)})')
    if mode == 'reduced':
        picks = [('first', a), ('plus0.2s', _at(times, ta + 0.2)), ('end', _at(times, tb + 0.4))]
        verdict = 'STILL within 0.4 s — the final frame at once' if tb - ta <= 0.4 else f'changes for {tb - ta:.2f} s (see the frames)'
    else:
        picks = [('25', _at(times, ta + 0.25 * (tb - ta))), ('mid', _at(times, ta + 0.5 * (tb - ta))),
                 ('75', _at(times, ta + 0.75 * (tb - ta))), ('end', _at(times, tb + 0.4))]
        verdict = ''
    # extra picks at fixed times after the start of the motion (W33_PICKS="0.45 1.2" → -at0.45, -at1.2)
    for v in os.environ.get('W33_PICKS', '').split():
        try:
            picks.append((f'at{v}', _at(times, ta + float(v))))
        except ValueError:
            pass
    half = os.environ.get('W33_HALF') == '1'
    for name, i in picks:
        if half:  # parts without the owner set: the picks at half size (the branch stays small)
            from PIL import Image
            im = Image.open(os.path.join(tmp, fs[i])).convert('RGB')
            im.resize((im.width // 2, im.height // 2)).save(os.path.join(pick, f'{prefix}-{name}.jpg'), quality=80)
        else:
            shutil.copy(os.path.join(tmp, fs[i]), os.path.join(pick, f'{prefix}-{name}.jpg'))
    # the small frames: the whole recording at ~4 per second, and the changed frames of the motion (at most ~24)
    step = max(1, (b - a + 15) // 24)
    keep = set(range(0, len(fs), 8)) | set(range(max(0, a - 3), min(len(fs), b + 12), step))
    for i in sorted(keep):
        _small(os.path.join(tmp, fs[i]), os.path.join(small, f'{prefix}-{i:04d}-{times[i] - tap:+.2f}s.jpg'))
    print(f"{tag}: motion {ta - tap:+.2f} … {tb - tap:+.2f} s after the tap ({tb - ta:.2f} s, {len(seg)} changed "
          f"frames of {len(fs)}; largest change {area * 100:.1f} % of the screen; {conf})"
          f"{' → ' + verdict if verdict else ''}; picks {[(n, f'{times[i] - tap:+.2f}s') for n, i in picks]}")


def cmd_pickat(tmp, tap_s, dt, dest):
    fs, times = _frames(tmp)
    if not fs:
        print("PICKAT: no frames")
        return
    i = _at(times, float(tap_s) + float(dt))
    os.makedirs(os.path.dirname(dest) or '.', exist_ok=True)
    shutil.copy(os.path.join(tmp, fs[i]), dest)
    print(f"PICKAT {os.path.basename(dest)}: frame {i} at {times[i] - float(tap_s):+.2f} s")


def _mapping(path):
    m = {}
    if not path or not os.path.exists(path):
        return m
    for line in open(path, encoding='utf-8', errors='replace'):
        if line.startswith((' ', '#')) or ' -> ' not in line:
            continue
        orig, obf = line.rstrip().rstrip(':').split(' -> ', 1)
        m[obf.strip()] = orig.strip()
    return m


def cmd_hprof(path, mapping=''):
    mp = _mapping(mapping)
    with open(path, 'rb') as f:
        data = f.read()
    z = data.index(b'\0')
    idsize = struct.unpack('>I', data[z + 1:z + 5])[0]
    pos = z + 1 + 4 + 8
    fmt = '>I' if idsize == 4 else '>Q'
    strings, names = {}, []
    while pos + 9 <= len(data):
        tag = data[pos]
        ln = struct.unpack('>I', data[pos + 5:pos + 9])[0]
        body = pos + 9
        if tag == 0x01:
            sid = struct.unpack(fmt, data[body:body + idsize])[0]
            strings[sid] = data[body + idsize:body + ln].decode('utf-8', 'replace')
        elif tag == 0x02:
            nid = struct.unpack(fmt, data[body + 8 + idsize:body + 8 + 2 * idsize])[0]
            names.append(nid)
        pos = body + ln
    cls = []
    for nid in names:
        n = strings.get(nid, '').replace('/', '.')
        cls.append(mp.get(n, n))
    lot = sorted({c for c in cls if c.startswith('com.airbnb.lottie')})
    comp = [c for c in lot if re.search(r'LottieComposition|parser\.|LottieCompositionFactory|model\.layer', c)]
    print(f"LOTTIE {os.path.basename(path)}: {len(cls)} classes loaded; com.airbnb.lottie: {len(lot)}; "
          f"composition / parser / layer classes: {len(comp)} {comp[:8]}; first: {lot[:6]}")


def _groups(apk):
    out = {}
    for i in zipfile.ZipFile(apk).infolist():
        n = i.filename
        if n.endswith('.dex'):
            k = 'dex'
        elif n.startswith('lib/'):
            k = 'lib/' + n.split('/')[1]
        elif n.startswith('res/raw/'):
            k = 'res/raw'
        elif n.startswith('res/'):
            k = 'res (other)'
        elif n == 'resources.arsc':
            k = 'resources.arsc'
        elif n.startswith('assets/'):
            k = 'assets'
        elif n.startswith('META-INF/'):
            k = 'META-INF'
        else:
            k = 'other'
        out[k] = out.get(k, 0) + i.compress_size
    return out


def cmd_apkdelta(new, base):
    a, b = _groups(new), _groups(base)
    sn, sb = os.path.getsize(new), os.path.getsize(base)
    print("group | 1.2.52 (bytes, compressed) | 1.2.53 | delta")
    print("---|---|---|---")
    for k in sorted(set(a) | set(b), key=lambda k: -(a.get(k, 0))):
        print(f"{k} | {b.get(k, 0)} | {a.get(k, 0)} | {a.get(k, 0) - b.get(k, 0):+d}")
    x = a.get('lib/x86_64', 0) - b.get('lib/x86_64', 0)
    print(f"APK file | {sb} | {sn} | {sn - sb:+d} ({(sn - sb) / 1024:+.1f} KiB, {(sn - sb) * 100.0 / max(1, sb):+.2f} %)")
    print(f"without lib/x86_64 (the shipped ABIs) | | | {sn - sb - x:+d} ({(sn - sb - x) / 1024:+.1f} KiB)")
    raw = [i for i in zipfile.ZipFile(new).infolist() if i.filename.startswith('res/raw/')]
    rawb = {i.filename for i in zipfile.ZipFile(base).infolist() if i.filename.startswith('res/raw/')}
    newraw = [i for i in raw if i.filename not in rawb]
    print(f"\nres/raw entries only in 1.2.53: {len(newraw)}, {sum(i.compress_size for i in newraw)} bytes compressed, "
          f"{sum(i.file_size for i in newraw)} uncompressed (R8 renames resources, so names may not match the source)")


def cmd_onscreen(ui, w, h, text):
    """Is a node whose text / content-desc contains TEXT centred on the screen (a pager composes its neighbours off
    the screen)? → "yes x y" / "no"."""
    import xml.etree.ElementTree as ET
    try:
        root = ET.parse(ui).getroot()
    except Exception:  # noqa: BLE001
        print('no')
        return
    w, h = int(w), int(h)
    for n in root.iter('node'):
        if text not in (n.get('text') or '') and text not in (n.get('content-desc') or ''):
            continue
        m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
        if not m:
            continue
        x1, y1, x2, y2 = map(int, m.groups())
        cx, cy = (x1 + x2) // 2, (y1 + y2) // 2
        if 0 <= cx < w and 0 <= cy < h and x1 > -w // 4:
            print(f'yes {cx} {cy}')
            return
    print('no')


def cmd_slide(ui):
    s = open(ui, encoding='utf-8', errors='replace').read() if os.path.exists(ui) else ''
    m = re.search(r'Слайд (\d+) от (\d+)|Slide (\d+) of (\d+)', s)
    if m:
        x, y = (m.group(1), m.group(2)) if m.group(1) else (m.group(3), m.group(4))
        print(x, y)


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'motion': cmd_motion, 'pickat': cmd_pickat, 'hprof': cmd_hprof, 'apkdelta': cmd_apkdelta, 'slide': cmd_slide,
     'onscreen': cmd_onscreen}[c](*args)
