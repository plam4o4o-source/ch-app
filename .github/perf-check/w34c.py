"""TEMPORARY helpers of the 1.2.54 check (w34c.sh, debug/w30-check → emulator-results/v154check).

The output is kept small (v153check was 0.9 GB, mostly the small frames and the contact sheets): per recording
one contact sheet (sheets/an-<name>.jpg, ~2 frames a second + the frames of the motion, 180 px tiles) and the
picks at a third of the size; only the owner pick is full size.

  w34c.py motion TMP TAP_S PICKDIR PREFIX SHEETDIR [reduced]
        as w33c.py motion (the changed pixels per frame, 270x600 grey, |d| > 14; the motion = the first changed
        frame after TAP_S − 0.1 s and every changed frame up to 1.2 s after the previous one, at most 8 s), but:
        the picks (25 / mid / 75 % / end + W33_PICKS "at" times) at 1/3 size, JPEG 70; W34_OWN="pick:/dest.jpg" —
        that pick also at full size (JPEG 88) to /dest.jpg; the frames → one contact sheet SHEETDIR/PREFIX.jpg.
        W34_BOX="l t r b" (screen px of a W34_SW-wide screen) — also the motion inside that box only (a small
        Lottie view: the rest of the screen may move for other reasons).
  w34c.py sceneat TMP TAP_S MSG_BOX SCENE_BOX SW
        the Home header after a cold start: when the header is first drawn (the messages icon box equal to its
        final state) and when the season scene box first changes after that → "SCENEAT header +a s, scene +b s,
        delay b-a s; final scene ink N %" (boxes "l t r b" in px of a SW-wide screen).
  w34c.py apkdelta NEW.apk BASE.apk         the two APKs by group (1.2.53 → 1.2.54)
  w34c.py onscreen UI W H TEXT              (w33c.py) a node with TEXT centred on the screen → "yes x y" / "no"
  w34c.py bounds UI TEXTRX [MAXY]           bounds "l t r b" of the first node whose text / content-desc matches
  w34c.py below UI TEXT                     the header geometry: TEXT node bounds and the top of the first node
                                            that starts below it → "HDR text t..b, next top N (gap G px)"
  w34c.py jank GFX                          janky frames and percentiles of a dumpsys gfxinfo → one line
"""
import os
import re
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import w33c  # noqa: E402


def _save_small(src, dst, frac=1 / 3.0, q=70):
    from PIL import Image
    im = Image.open(src).convert('RGB')
    im.resize((max(1, int(im.width * frac)), max(1, int(im.height * frac)))).save(dst, quality=q, optimize=True)


def _sheet(paths, labels, dst, tile=180, cols=8):
    from PIL import Image, ImageDraw
    tiles = []
    for p, lab in zip(paths, labels):
        try:
            im = Image.open(p).convert('RGB')
        except Exception:  # noqa: BLE001
            continue
        s = tile / float(min(im.size)) if im.height >= im.width else tile * 1.6 / float(im.width)
        im = im.resize((max(1, int(im.width * s)), max(1, int(im.height * s))))
        t = Image.new('RGB', (im.width, im.height + 16), (255, 255, 255))
        t.paste(im, (0, 0))
        ImageDraw.Draw(t).text((3, im.height + 2), lab[:30], fill=(0, 0, 0))
        tiles.append(t)
    if not tiles:
        return 0
    tw, th = max(t.width for t in tiles), max(t.height for t in tiles)
    cols = min(cols if tiles[0].height >= tiles[0].width else 4, len(tiles))
    rows = (len(tiles) + cols - 1) // cols
    sh = Image.new('RGB', (cols * (tw + 4), rows * (th + 4)), (90, 90, 90))
    for i, t in enumerate(tiles):
        sh.paste(t, ((i % cols) * (tw + 4), (i // cols) * (th + 4)))
    os.makedirs(os.path.dirname(dst) or '.', exist_ok=True)
    sh.save(dst, quality=68, optimize=True)
    return len(tiles)


def _box_scaled(box, sw, img_w):
    l, t, r, b = [int(v) for v in box.split()]
    k = img_w / float(sw)
    return int(l * k), int(t * k), int(r * k), int(b * k)


def cmd_motion(tmp, tap_s, pick, prefix, sheetdir, mode=''):
    import numpy as np
    from PIL import Image
    fs, times = w33c._frames(tmp)
    os.makedirs(pick, exist_ok=True)
    tag = f"MOTION {prefix}{' reduced' if mode else ''}"
    if len(fs) < 4:
        print(f"{tag}: only {len(fs)} frames")
        return
    tap = float(tap_s)
    g = [w33c._grey(os.path.join(tmp, f)) for f in fs]
    npx = float(g[0].size)
    ch = [0] + [int((np.abs(g[i] - g[i - 1]) > 14).sum()) for i in range(1, len(g))]
    # the motion inside a box (W34_BOX, screen px of a W34_SW-wide screen) — the small Lottie view alone
    boxinfo = ''
    boxseg = None
    if os.environ.get('W34_BOX') and os.environ.get('W34_SW'):
        im0 = Image.open(os.path.join(tmp, fs[0]))
        l, t, r, b = _box_scaled(os.environ['W34_BOX'], os.environ['W34_SW'], im0.width)
        sx, sy = g[0].shape[1] / float(im0.width), g[0].shape[0] / float(im0.height)
        bl, bt, br, bb = int(l * sx), int(t * sy), max(int(l * sx) + 1, int(r * sx)), max(int(t * sy) + 1, int(b * sy))
        bc = [0] + [int((np.abs(g[i][bt:bb, bl:br] - g[i - 1][bt:bb, bl:br]) > 14).sum()) for i in range(1, len(g))]
        t0b = w33c._at(times, tap - 0.1)
        mv = [i for i in range(t0b + 1, len(g)) if bc[i] > 2]
        if mv:
            boxinfo = (f"; in the box {os.environ['W34_BOX']}: changes {times[mv[0]] - tap:+.2f} … {times[mv[-1]] - tap:+.2f} s "
                       f"({len(mv)} changed frames, {times[mv[-1]] - times[mv[0]]:.2f} s)")
            # run 2: the segments of change inside the box (gaps up to 1.2 s); the picks follow the LAST one with ≥ 2
            # frames — on a cold start that is the small Lottie view after the splash, not the launcher or the splash
            segs, cur = [], [mv[0]]
            for i in mv[1:]:
                if times[i] - times[cur[-1]] <= 1.2:
                    cur.append(i)
                else:
                    segs.append(cur)
                    cur = [i]
            segs.append(cur)
            good = [x for x in segs if len(x) >= 2] or segs
            boxseg = (good[-1][0], good[-1][-1])
            boxinfo += f"; {len(segs)} box segment(s), the picks follow the last: {times[boxseg[0]] - tap:+.2f} … {times[boxseg[1]] - tap:+.2f} s"
        else:
            boxinfo = f"; in the box {os.environ['W34_BOX']}: NO change"
    t0 = w33c._at(times, tap - 0.1)
    # run 2: a few pixels (a ripple, the status bar clock) right after the tap started the motion and the
    # software-rendered emulator answered only 1–3 s later — the motion starts with ≥ 60 changed px now
    moving = [i for i in range(t0 + 1, len(g)) if ch[i] > 60]
    step2 = max(1, int(round(0.5 / max(1e-3, (times[-1] - times[0]) / max(1, len(times) - 1)))))
    if not moving and boxseg:
        moving = [boxseg[0], boxseg[1]] if boxseg[1] != boxseg[0] else [boxseg[0]]
    if not moving:
        print(f"{tag}: NO CHANGE after the tap (max {max(ch[t0 + 1:] or [0])} px){boxinfo}")
        _save_small(os.path.join(tmp, fs[-1]), os.path.join(pick, f'{prefix}-end.jpg'))
        keep = sorted(set(range(0, len(fs), step2)) | {len(fs) - 1})
        _sheet([os.path.join(tmp, fs[i]) for i in keep], [f'{times[i] - tap:+.2f}s' for i in keep], os.path.join(sheetdir, f'{prefix}.jpg'))
        return
    gap = float(os.environ.get('W33_GAP', '2.0'))
    seg = [moving[0]]
    for i in moving[1:]:
        if times[i] - times[seg[-1]] <= gap and times[i] - times[seg[0]] <= 8.0:
            seg.append(i)
        elif times[i] - times[seg[-1]] > gap:
            break
    a, b = seg[0], seg[-1]
    if boxseg:
        a, b = boxseg
    ta, tb = times[a], times[b]
    area = max(ch[i] for i in seg) / npx
    if mode == 'reduced':
        picks = [('first', a), ('plus0.2s', w33c._at(times, ta + 0.2)), ('end', w33c._at(times, tb + 0.4))]
        verdict = 'STILL within 0.4 s — the final frame at once' if tb - ta <= 0.4 else f'changes for {tb - ta:.2f} s (see the sheet)'
    else:
        picks = [('25', w33c._at(times, ta + 0.25 * (tb - ta))), ('mid', w33c._at(times, ta + 0.5 * (tb - ta))),
                 ('75', w33c._at(times, ta + 0.75 * (tb - ta))), ('end', w33c._at(times, tb + 0.4))]
        verdict = ''
    for v in os.environ.get('W33_PICKS', '').split():
        try:
            picks.append((f'at{v}', w33c._at(times, ta + float(v))))
        except ValueError:
            pass
    own = os.environ.get('W34_OWN', '')
    own_name, own_dst = (own.split(':', 1) + [''])[:2] if own else ('', '')
    for name, i in picks:
        _save_small(os.path.join(tmp, fs[i]), os.path.join(pick, f'{prefix}-{name}.jpg'))
        if own_name and name == own_name and own_dst:
            os.makedirs(os.path.dirname(own_dst), exist_ok=True)
            Image.open(os.path.join(tmp, fs[i])).convert('RGB').save(own_dst, quality=88, optimize=True)
    step = max(1, (b - a + 11) // 12)
    keep = sorted(set(range(0, len(fs), step2)) | set(range(max(0, a - 2), min(len(fs), b + 6), step)))
    n = 0 if os.environ.get('W34_NOSHEET') == '1' else _sheet([os.path.join(tmp, fs[i]) for i in keep], [f'{times[i] - tap:+.2f}s' for i in keep], os.path.join(sheetdir, f'{prefix}.jpg'))
    print(f"{tag}: motion {ta - tap:+.2f} … {tb - tap:+.2f} s after the tap ({tb - ta:.2f} s, {len(seg)} changed "
          f"frames of {len(fs)}; largest change {area * 100:.1f} % of the screen){boxinfo}"
          f"{' → ' + verdict if verdict else ''}; picks {[(nm, f'{times[i] - tap:+.2f}s') for nm, i in picks]}; sheet {n} frames")


def cmd_sceneat(tmp, tap_s, msg_box, scene_box, sw):
    import numpy as np
    from PIL import Image
    fs, times = w33c._frames(tmp)
    if len(fs) < 4:
        print(f"SCENEAT: only {len(fs)} frames")
        return
    tap = float(tap_s)

    def crop(i, box):
        im = Image.open(os.path.join(tmp, fs[i])).convert('L')
        l, t, r, b = _box_scaled(box, sw, im.width)
        return np.asarray(im.crop((l, t, max(l + 1, r), max(t + 1, b))), dtype=np.int16)

    ref = crop(len(fs) - 1, msg_box)
    if np.abs(crop(0, msg_box) - ref).mean() < 8:
        print("SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?)")
        return
    hdr = None
    for i in range(len(fs)):
        c = crop(i, msg_box)
        if c.shape == ref.shape and np.abs(c - ref).mean() < 5:
            hdr = i
            break
    if hdr is None:
        print("SCENEAT: the header (messages icon) never matched its final state")
        return
    s0 = crop(hdr, scene_box)
    sc = None
    for i in range(hdr + 1, len(fs)):
        if int((np.abs(crop(i, scene_box) - s0) > 18).sum()) > 30:
            sc = i
            break
    fin = crop(len(fs) - 1, scene_box)
    bg = np.median(fin)
    ink = float((np.abs(fin - bg) > 30).mean() * 100)
    if sc is None:
        print(f"SCENEAT header {times[hdr] - tap:+.2f} s, the scene box never changed after it; final scene ink {ink:.1f} %")
        return
    print(f"SCENEAT header {times[hdr] - tap:+.2f} s, scene {times[sc] - tap:+.2f} s, delay {times[sc] - times[hdr]:.2f} s "
          f"(expected ≥ 0.9 s); final scene ink {ink:.1f} %")


def cmd_apkdelta(new, base):
    a, b = w33c._groups(new), w33c._groups(base)
    sn, sb = os.path.getsize(new), os.path.getsize(base)
    print("group | 1.2.53 (bytes, compressed) | 1.2.54 | delta")
    print("---|---|---|---")
    for k in sorted(set(a) | set(b), key=lambda k: -(a.get(k, 0))):
        print(f"{k} | {b.get(k, 0)} | {a.get(k, 0)} | {a.get(k, 0) - b.get(k, 0):+d}")
    x = a.get('lib/x86_64', 0) - b.get('lib/x86_64', 0)
    print(f"APK file | {sb} | {sn} | {sn - sb:+d} ({(sn - sb) / 1024:+.1f} KiB, {(sn - sb) * 100.0 / max(1, sb):+.2f} %)")
    print(f"without lib/x86_64 (the shipped ABIs) | | | {sn - sb - x:+d} ({(sn - sb - x) / 1024:+.1f} KiB)")
    raw = [i for i in zipfile.ZipFile(new).infolist() if i.filename.startswith('res/raw/')]
    rawb = [i for i in zipfile.ZipFile(base).infolist() if i.filename.startswith('res/raw/')]
    print(f"\nres/raw: 1.2.53 {len(rawb)} entries, {sum(i.compress_size for i in rawb)} B compressed; "
          f"1.2.54 {len(raw)} entries, {sum(i.compress_size for i in raw)} B compressed "
          f"({sum(i.compress_size for i in raw) - sum(i.compress_size for i in rawb):+d} B; R8 renames resources)")


def _nodes(ui):
    import xml.etree.ElementTree as ET
    try:
        root = ET.parse(ui).getroot()
    except Exception:  # noqa: BLE001
        return []
    out = []
    for n in root.iter('node'):
        m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
        if m:
            out.append((n, tuple(map(int, m.groups()))))
    return out


def cmd_bounds(ui, rx, maxy='100000'):
    r = re.compile(rx)
    for n, (l, t, rr, b) in _nodes(ui):
        if t > int(maxy):
            continue
        if r.search(n.get('text') or '') or r.search(n.get('content-desc') or ''):
            print(l, t, rr, b)
            return


def cmd_below(ui, text):
    nodes = _nodes(ui)
    hit = None
    for n, bb in nodes:
        if (n.get('text') or '') == text:
            hit = bb
            break
    if not hit:
        print(f"HDR '{text}': not on the screen")
        return
    l, t, r, b = hit
    nxt = min((bb[1] for n, bb in nodes if bb[1] >= b and bb[3] > bb[1] + 20 and (n.get('clickable') == 'true' or n.get('content-desc'))), default=None)
    print(f"HDR '{text}': text {t}..{b} (h {b - t} px), next node top {nxt} (gap {None if nxt is None else nxt - b} px)")


def cmd_jank(path):
    s = open(path, encoding='utf-8', errors='replace').read() if os.path.exists(path) else ''

    def g(rx):
        m = re.search(rx, s)
        return m.group(1) if m else '?'
    keys = [('frames', r'Total frames rendered: (\d+)'), ('janky', r'Janky frames: (\d+ \([0-9.]+%\))'),
            ('p50', r'50th percentile: (\d+ms)'), ('p90', r'90th percentile: (\d+ms)'), ('p95', r'95th percentile: (\d+ms)'),
            ('p99', r'99th percentile: (\d+ms)'), ('slow UI thread', r'Number Slow UI thread: (\d+)')]
    print(', '.join(f'{k} {g(rx)}' for k, rx in keys))


if __name__ == '__main__':
    c, args = sys.argv[1], sys.argv[2:]
    {'motion': cmd_motion, 'sceneat': cmd_sceneat, 'apkdelta': cmd_apkdelta, 'onscreen': w33c.cmd_onscreen,
     'bounds': cmd_bounds, 'below': cmd_below, 'jank': cmd_jank}[c](*args)
