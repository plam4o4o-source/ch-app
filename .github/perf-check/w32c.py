"""TEMPORARY helpers of the 1.2.51 check (w32c.sh, debug/w30-check → emulator-results/v151check).

  w32c.py qa UI H                         the quick-action labels on Начало (guest / reader set), left to right
  w32c.py part HOUR                       the greeting expected at that hour (Europe/Sofia): утро 4–11, ден 12–17, вечер
  w32c.py frames MP4 TMP                  every frame of a recording at its own time → TMP/fNNNNN.jpg + TMP/times.txt
  w32c.py motion TMP TAP_S PICK PREFIX SMALL [reduced]
                                          the motion after TAP_S s (a Lottie in a snackbar / a header): picks the
                                          frames at 25 / 50 / 75 % of it and 0.4 s after its end (full size → PICK),
                                          the window scaled down → SMALL; reduced — the first changed frame against
                                          the one 1 s later (a still final frame = PASS)
  w32c.py splash TMP PICK PREFIX SMALL DENS SCALE
                                          a cold start: the last splash frame, 25 / 50 / 75 / 100 % of the flight
                                          (320 ms × SCALE) after it, +0.6 s; luminance per frame (flash), the
                                          status bar icons (light / dark) on each pick
  w32c.py thread PNG DENS                 the reading thread (3 dp) under the top bar: its row and the drawn part
  w32c.py sbar PNG DENS                   the status bar icons of a screenshot: light or dark
"""
import os
import re
import shutil
import subprocess
import sys


def load_ui(path):
    import xml.etree.ElementTree as ET
    try:
        return ET.parse(path).getroot()
    except Exception:  # noqa: BLE001
        return None


def bnds(n):
    m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds', ''))
    return tuple(int(v) for v in m.groups()) if m else None


QA = ['Събития', 'Галерия', 'За читалището', 'Контакти', 'Моите книги', 'Читателска карта', 'Искам да прочета',
      'Events', 'Gallery', 'About', 'Contacts', 'My books', 'Library card', 'Want to read']


def cmd_qa(ui, H):
    root = load_ui(ui)
    if root is None:
        print('(no dump)')
        return
    H = int(H)
    found = []
    for n in root.iter('node'):
        t = n.get('text') or ''
        if t in QA:
            b = bnds(n)
            if b and b[1] < H * 0.8:
                found.append((b[1] // 40, b[0], t))
    found.sort()
    labels = [t for _, _, t in found]
    guest = {'Събития', 'Галерия', 'За читалището', 'Контакти'}
    reader = {'Моите книги', 'Читателска карта', 'Искам да прочета', 'Контакти'}
    kind = 'GUEST set' if guest <= set(labels) and not ({'Моите книги', 'Читателска карта'} & set(labels)) else \
        'READER set' if reader <= set(labels) else 'MIXED / partial'
    print(f"{' / '.join(labels)} → {kind}")


def cmd_part(hour):
    h = int(hour)
    print('Добро утро' if 4 <= h <= 11 else 'Добър ден' if 12 <= h <= 17 else 'Добър вечер')


def cmd_frames(mp4, tmp):
    """Every decoded frame with its presentation time (screenrecord writes a frame only when the screen changes)."""
    os.makedirs(tmp, exist_ok=True)
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-i', mp4, '-vsync', '0', '-q:v', '3', os.path.join(tmp, 'f%05d.jpg')], check=False)
    r = subprocess.run(['ffprobe', '-v', 'error', '-select_streams', 'v', '-show_entries', 'frame=pts_time,best_effort_timestamp_time',
                        '-of', 'csv=p=0', mp4], capture_output=True, text=True)
    ts = []
    for line in r.stdout.splitlines():
        vals = [v for v in line.split(',') if v and v != 'N/A']
        if vals:
            try:
                ts.append(float(vals[0]))
            except ValueError:
                pass
    n = len([f for f in os.listdir(tmp) if f.endswith('.jpg')])
    with open(os.path.join(tmp, 'times.txt'), 'w') as f:
        for i in range(n):
            f.write(f"{ts[i] if i < len(ts) else (ts[-1] if ts else 0) + 0.001 * i:.4f}\n")
    print(f"FRAMES: {n} frames, {len(ts)} timestamps, {ts[0] if ts else 0:.2f}–{ts[-1] if ts else 0:.2f} s")


def _seq(tmp, size=(108, 240)):
    from PIL import Image
    import numpy as np
    fs = sorted(f for f in os.listdir(tmp) if f.endswith('.jpg'))
    times = [float(v) for v in open(os.path.join(tmp, 'times.txt')).read().split()] if os.path.exists(os.path.join(tmp, 'times.txt')) else []
    if len(times) < len(fs):
        times += [times[-1] + 0.033 * (i + 1) if times else 0.033 * i for i in range(len(fs) - len(times))]
    g = []
    for f in fs:
        im = Image.open(os.path.join(tmp, f))
        w, h = im.size
        sz = (size[0], size[1]) if h >= w else (size[1], size[0])
        g.append(np.asarray(im.convert('L').resize(sz), dtype=np.float32))
    return fs, times, g


def _at(times, t):
    """Index of the frame shown at time t (the last frame that started at or before t)."""
    k = 0
    for i, v in enumerate(times):
        if v <= t + 1e-6:
            k = i
    return k


def _small(src, dst):
    from PIL import Image
    im = Image.open(src).convert('RGB')
    s = 360 / max(1, min(im.size))
    im.resize((max(1, int(im.width * s)), max(1, int(im.height * s)))).save(dst, quality=78)


def sbar(png_or_im, dens):
    """Status bar icons: the strip of the top 24 dp; background = median, icons = pixels far from it."""
    from PIL import Image
    import numpy as np
    im = png_or_im if not isinstance(png_or_im, str) else Image.open(png_or_im)
    a = np.asarray(im.convert('L'), dtype=np.float32)
    h = max(8, int(24 * float(dens) / 160))
    strip = a[2:h - 2, int(a.shape[1] * 0.02):int(a.shape[1] * 0.98)]
    bg = float(np.median(strip))
    ic = strip[np.abs(strip - bg) > 45]
    if ic.size < 30:
        return f"bg {bg:.0f}, no icons found"
    tone = 'LIGHT icons' if float(ic.mean()) > bg else 'DARK icons'
    return f"bg {bg:.0f}, {tone} (mean {float(ic.mean()):.0f}, {ic.size} px)"


def cmd_sbar(png, dens):
    print(sbar(png, dens))


def cmd_motion(tmp, tap_s, pick, prefix, small, mode=''):
    import numpy as np
    fs, times, g = _seq(tmp)
    if len(fs) < 4:
        print(f"MOTION {prefix}: only {len(fs)} frames")
        return
    tap = float(tap_s)
    t0 = _at(times, tap - 0.1)
    diffs = [0.0] + [float(np.abs(g[i] - g[i - 1]).mean()) for i in range(1, len(g))]
    moving = [i for i in range(t0 + 1, len(g)) if diffs[i] > 0.25]
    os.makedirs(pick, exist_ok=True)
    os.makedirs(small, exist_ok=True)
    if not moving:
        print(f"MOTION {prefix}: no change after the tap (max diff {max(diffs[t0 + 1:] or [0]):.2f})")
        shutil.copy(os.path.join(tmp, fs[-1]), os.path.join(pick, f'{prefix}-end.jpg'))
        return
    # the first motion segment: gaps up to 0.35 s belong to it (a snackbar's exit ~4 s later does not)
    seg = [moving[0]]
    for i in moving[1:]:
        if times[i] - times[seg[-1]] <= 0.35:
            seg.append(i)
        else:
            break
    a, b = seg[0], seg[-1]
    ta, tb = times[a], times[b]
    if mode == 'reduced':
        later = _at(times, ta + 1.0)
        d = np.abs(g[later] - g[a])
        ch = np.abs(g[a] - g[max(0, a - 1)]) > 12
        region = float(d[ch].mean()) if ch.any() else float(d.mean())
        verdict = 'STILL (final frame at once)' if region < 1.5 else 'CHANGES (animates)'
        print(f"MOTION {prefix} reduced: first change at {ta - tap:+.2f} s after the tap, changed frames in the first "
              f"segment {len(seg)} over {tb - ta:.2f} s; first changed frame vs +1 s: mean diff in the changed region "
              f"{region:.2f} → {verdict}")
        shutil.copy(os.path.join(tmp, fs[a]), os.path.join(pick, f'{prefix}-first.jpg'))
        shutil.copy(os.path.join(tmp, fs[later]), os.path.join(pick, f'{prefix}-plus1s.jpg'))
        return
    picks = [('25', _at(times, ta + 0.25 * (tb - ta))), ('mid', _at(times, ta + 0.5 * (tb - ta))),
             ('75', _at(times, ta + 0.75 * (tb - ta))), ('end', _at(times, tb + 0.4))]
    for name, i in picks:
        shutil.copy(os.path.join(tmp, fs[i]), os.path.join(pick, f'{prefix}-{name}.jpg'))
    for i in range(max(0, a - 3), min(len(fs), b + 8)):
        _small(os.path.join(tmp, fs[i]), os.path.join(small, f'{prefix}-{i:04d}-{times[i] - tap:+.2f}s.jpg'))
    print(f"MOTION {prefix}: motion {ta - tap:+.2f} … {tb - tap:+.2f} s after the tap ({tb - ta:.2f} s, {len(seg)} changed "
          f"frames, {len(fs)} frames in all); picks {[(n, f'{times[i] - tap:+.2f}s') for n, i in picks]}")


def cmd_splash(tmp, pick, prefix, small, dens, scale):
    from PIL import Image
    import numpy as np
    fs, times, g = _seq(tmp)
    if len(fs) < 4:
        print(f"SPLASH {prefix}: only {len(fs)} frames")
        return
    scale = float(scale)

    def splashlike(x):
        h, w = x.shape
        border = np.concatenate([x[int(h * .12):int(h * .3), :].ravel(), x[int(h * .7):int(h * .9), :].ravel(),
                                 x[int(h * .3):int(h * .7), :int(w * .15)].ravel(), x[int(h * .3):int(h * .7), int(w * .85):].ravel()])
        centre = x[int(h * .4):int(h * .6), int(w * .3):int(w * .7)]
        return float(border.std()) < 7 and abs(float(centre.mean()) - float(border.mean())) > 12

    sl = [splashlike(x) for x in g]
    idx = [i for i, v in enumerate(sl) if v]
    lum = [float(x.mean()) for x in g]
    if not idx:
        print(f"SPLASH {prefix}: no splash-like frame found ({len(fs)} frames); luminance {[round(v) for v in lum[::3]]}")
        return
    s = idx[-1]
    first = idx[0]
    ts = times[s]
    dur = 0.32 * scale
    picks = [('0-splash', s), ('1-25pct', _at(times, ts + 0.25 * dur)), ('2-50pct', _at(times, ts + 0.5 * dur)),
             ('3-75pct', _at(times, ts + 0.75 * dur)), ('4-landed', _at(times, ts + dur + 0.05)),
             ('5-after', _at(times, ts + dur + 0.6))]
    os.makedirs(pick, exist_ok=True)
    os.makedirs(small, exist_ok=True)
    out = []
    for name, i in picks:
        dst = os.path.join(pick, f'{prefix}-{name}.jpg')
        shutil.copy(os.path.join(tmp, fs[i]), dst)
        out.append(f"{name}@{times[i] - ts:+.3f}s [{sbar(Image.open(dst), dens)}]")
    # a flash: a frame much brighter / darker than both neighbours (from the first splash frame on)
    flash = []
    for i in range(max(1, first), min(len(lum) - 1, _at(times, ts + dur + 1.0))):
        d1, d2 = lum[i] - lum[i - 1], lum[i] - lum[i + 1]
        if abs(d1) > 18 and abs(d2) > 18 and (d1 > 0) == (d2 > 0):
            flash.append(f"{times[i] - ts:+.3f}s ({lum[i - 1]:.0f}→{lum[i]:.0f}→{lum[i + 1]:.0f})")
    for i in range(max(0, s - 4), min(len(fs), _at(times, ts + dur + 0.8) + 1)):
        _small(os.path.join(tmp, fs[i]), os.path.join(small, f'{prefix}-{i:04d}-{times[i] - ts:+.3f}s.jpg'))
    win = [i for i in range(len(fs)) if ts - 0.1 <= times[i] <= ts + dur + 0.3]
    print(f"SPLASH {prefix}: {len(fs)} frames; splash-like frames {first}–{s} ({times[s] - times[first]:.2f} s on screen); "
          f"the exit from {ts:.2f} s; frames in the {dur * 1000:.0f} ms flight window: {len(win)}; "
          f"luminance there {[round(lum[i]) for i in win]}; FLASH: {'; '.join(flash) if flash else 'none'}")
    print(f"SPLASH {prefix} picks: " + ' | '.join(out))


def cmd_thread(png, dens):
    """The 3 dp reading thread right under the top bar: a run of rows (2–5 dp) whose left part differs from its right part."""
    from PIL import Image
    import numpy as np
    a = np.asarray(Image.open(png).convert('RGB'), dtype=np.int32)
    h, w, _ = a.shape
    dp = float(dens) / 160
    best = None
    for y in range(int(24 * dp), int(h * 0.22)):
        row = a[y]
        right = row[int(w * 0.97):].mean(axis=0)
        left = row[:int(w * 0.03)].mean(axis=0)
        if np.abs(left - right).sum() < 60:
            continue
        far = np.abs(row - right).sum(axis=1) > 60
        # the drawn part: from the left edge to the last pixel that still differs (a run, holes allowed)
        run = 0
        for x in range(w):
            if far[x]:
                run = x + 1
            elif x - run > int(8 * dp):
                break
        frac = run / w
        if 0.02 < frac < 0.995:
            above = a[max(0, y - int(6 * dp))]
            if best is None or abs(frac - best[1]) > 0.0 or True:
                best = (y, frac, tuple(int(v) for v in left), tuple(int(v) for v in right), tuple(int(v) for v in above[w // 2]))
                break
    if best is None:
        print('THREAD: none found under the top bar')
    else:
        y, frac, l, r, ab = best
        print(f"THREAD: row y={y} ({y / dp:.0f} dp), drawn {frac * 100:.0f} % of the width; thread colour {l}, rest {r}")


PALS = ['Яворец', 'Левски', 'Шевица', 'Нощ', 'Yavorets', 'Levski', 'Shevitsa', 'Night']


def _label(n):
    return (n.get('text') or '') or (n.get('content-desc') or '')


def cmd_pal(ui):
    """The current palette: the supporting text of „Палитра“, and the option marked selected / checked in the picker."""
    root = load_ui(ui)
    if root is None:
        print('(no dump)')
        return
    nodes = list(root.iter('node'))
    cur = None
    for i, n in enumerate(nodes):
        if _label(n) in ('Палитра', 'Palette'):
            for m in nodes[i + 1:i + 6]:
                if _label(m) in PALS:
                    cur = _label(m)
                    break
            break
    sel = []
    for n in nodes:
        if n.get('selected') == 'true' or n.get('checked') == 'true':
            texts = [_label(m) for m in n.iter('node') if _label(m)]
            hit = [t for t in texts if t in PALS]
            if hit:
                sel.append(hit[0])
    print(f"current (under „Палитра“) [{cur or '?'}]; selected option {sel or '[none marked]'}")


def cmd_switches(ui):
    """Checkable nodes (the switches of a settings screen): "x y checked=… label"."""
    root = load_ui(ui)
    if root is None:
        return
    for n in root.iter('node'):
        if n.get('checkable') != 'true':
            continue
        b = bnds(n)
        if not b or b[3] - b[1] < 20:
            continue
        texts = [_label(m) for m in n.iter('node') if _label(m)]
        print(f"{(b[0] + b[2]) // 2} {(b[1] + b[3]) // 2} checked={n.get('checked')} {(' / '.join(texts))[:80]}")


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'qa': cmd_qa, 'part': cmd_part, 'frames': cmd_frames, 'motion': cmd_motion, 'splash': cmd_splash,
     'thread': cmd_thread, 'sbar': cmd_sbar, 'pal': cmd_pal, 'switches': cmd_switches}[c](*args)
