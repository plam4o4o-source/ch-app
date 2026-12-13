"""Helpers of the w30 check (TEMPORARY, debug/w30-check): 1.2.49 / 1.2.50 candidates against 1.2.48.

  w30c.py strip UI.xml SHOT.png W H DENS   the bottom bar against the list above it: the bar's top edge, the
                                           scrollable list's bottom edge (gap = the blank strip), the lowest
                                           content node, and the band of uniform pixel rows right above the bar
  w30c.py seltab UI.xml                    the selected tab (bottom bar / rail): its label
  w30c.py dates FILE...                    date-like strings in the texts of uiautomator dumps, by format
  w30c.py imeframe < dumpsys-window.txt    the top edge (px) of the visible soft keyboard, or nothing
  w30c.py cover UI.xml IME_TOP             the list / the lowest content node against the keyboard's top edge
  w30c.py scrub UI.xml                     bounds "l t r b" of the alphabet scrubber, or nothing
  w30c.py letter_y L T R B INDEX N         y of the INDEX-th of N letters on the scrubber (as the app lays them out)
  w30c.py nodes UI.xml REGEX               "x y | text" of every node whose text / content-desc matches REGEX
  w30c.py band SHOT.png Y0 Y1              mean colour and the share of uniform rows between Y0 and Y1
  w30c.py pick3 FRAMES_DIR OUT_DIR PREFIX  the transition in a series of frames (f001.jpg …): the first changed,
                                           the middle and the last changed frame → OUT_DIR/PREFIX-1/2/3.jpg
"""
import re
import sys
import xml.etree.ElementTree as ET

TAB_LABELS = {'Начало', 'Каталог', 'Моето', 'Новини', 'Още', 'Home', 'Catalogue', 'My library', 'News', 'More'}


def load(path):
    try:
        return ET.parse(path).getroot()
    except Exception:  # noqa: BLE001
        return None


def bnds(n):
    m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def label(n):
    return (n.get('text') or '') or (n.get('content-desc') or '')


def parents(root):
    return {c: p for p in root.iter() for c in p}


def tab_nodes(root, H):
    out = []
    for n in root.iter('node'):
        t = (n.get('text') or '').strip()
        b = bnds(n)
        if t in TAB_LABELS and b:
            out.append((n, b))
    return out


def bar_top(root, W, H):
    """Top edge of the bottom bar: the smallest ancestor holding >= 3 tab labels near the bottom."""
    tabs = [(n, b) for n, b in tab_nodes(root, H) if (b[1] + b[3]) / 2 > H * 0.75]
    if len(tabs) < 3:
        return None, None
    par = parents(root)
    best = None
    for n, b in tabs:
        a = par.get(n)
        while a is not None:
            ab = bnds(a)
            if ab and ab[3] - ab[1] < H * 0.25 and ab[2] - ab[0] > W * 0.6:
                inside = sum(1 for _, tb in tabs if ab[0] <= tb[0] and ab[2] >= tb[2] and ab[1] <= tb[1] and ab[3] >= tb[3])
                if inside >= 3 and (best is None or ab[1] < best[1]):
                    best = ab
            a = par.get(a)
    if best is None:
        best = (0, min(b[1] for _, b in tabs) - 20, W, H)
    return best[1], best


def strip(ui, png, W, H, dens):
    root = load(ui)
    if root is None:
        print('STRIP: no dump')
        return
    W, H, dens = int(W), int(H), int(dens)
    dp = lambda px: round(px * 160 / dens)  # noqa: E731
    top, bar = bar_top(root, W, H)
    if top is None:
        print('STRIP: bottom bar not found')
        return
    lists = []
    for n in root.iter('node'):
        b = bnds(n)
        if not b or n.get('scrollable') != 'true':
            continue
        if b[1] < top and b[2] - b[0] >= W * 0.5 and b[3] - b[1] > H * 0.2:
            lists.append(((b[2] - b[0]) * (b[3] - b[1]), b, n))
    lists.sort(key=lambda x: -x[0])
    lb = lists[0][1] if lists else None
    content = 0
    if lists:
        for d in lists[0][2].iter('node'):
            b = bnds(d)
            if b and (label(d) or d.get('clickable') == 'true') and b[3] <= top + 2 and b[3] > b[1]:
                content = max(content, b[3])
    else:
        for d in root.iter('node'):
            b = bnds(d)
            if b and label(d) and b[3] <= top and label(d).strip() not in TAB_LABELS:
                content = max(content, b[3])
    gap = (top - lb[3]) if lb else None
    s = f"bar top {top} (bar {bar}); list {lb if lb else 'none'}; LIST GAP {gap if gap is not None else '?'} px" \
        f" ({dp(gap) if gap is not None else '?'} dp); lowest content bottom {content} (gap {top - content} px = {dp(top - content)} dp)"
    try:
        from PIL import Image
        import numpy as np
        im = np.asarray(Image.open(png).convert('L'), dtype=np.float32)
        if im.shape[0] != H:  # rotated / scaled shot
            raise ValueError(f'shot {im.shape} vs {W}x{H}')
        x0, x1 = int(W * 0.04), int(W * 0.96)
        k = 0
        ref = None
        for y in range(top - 1, max(0, top - int(140 * dens / 160)), -1):
            row = im[y, x0:x1]
            if row.std() > 3.0:
                break
            if ref is None:
                ref = row.mean()
            elif abs(row.mean() - ref) > 4:
                break
            k += 1
        s += f"; uniform band right above the bar: {k} px = {dp(k)} dp (grey {ref:.0f})" if ref is not None else "; no uniform band above the bar"
    except Exception as e:  # noqa: BLE001
        s += f"; pixels: {e}"
    print('STRIP: ' + s)


def seltab(ui):
    root = load(ui)
    if root is None:
        print('?')
        return
    par = parents(root)
    for n in root.iter('node'):
        t = (n.get('text') or '').strip()
        if t not in TAB_LABELS:
            continue
        a = n
        for _ in range(4):
            if a is None:
                break
            if a.get('selected') == 'true' or a.get('checked') == 'true':
                print(t)
                return
            a = par.get(a)
    print('none selected')


MON_BG = 'януари|февруари|март|април|май|юни|юли|август|септември|октомври|ноември|декември'
MON_EN = 'January|February|March|April|May|June|July|August|September|October|November|December'
MON_EN3 = 'Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec'
PATTERNS = [
    ('bg long NEW „5 декември 2026 г.“', rf'(?<![\d–-])\d{{1,2}} (?:{MON_BG}) \d{{4}} г\.'),
    ('bg long OLD (no „г.“)', rf'(?<![\d–-])\d{{1,2}} (?:{MON_BG}) \d{{4}}(?! г\.)'),
    ('bg range „18–23 декември 2026“', rf'\d{{1,2}}[–-]\d{{1,2}} (?:{MON_BG}) \d{{4}}(?: г\.)?'),
    ('bg day+month in words (old dayMonth)', rf'(?<![\d–-])\d{{1,2}} (?:{MON_BG})(?! \d{{4}})(?![а-я])'),
    ('bg short NEW „05.12.2026“', r'(?<![\d.])\d{2}\.\d{2}\.\d{4}(?! г)(?![\d.])'),
    ('bg short with „г.“ (DateUtils, OLD)', r'(?<![\d.])\d{1,2}\.\d{1,2}\.\d{4} г\.'),
    ('bg short 1-digit „5.12.2026“ (OLD?)', r'(?<![\d.])(?:\d\.\d{1,2}|\d{1,2}\.\d)\.\d{4}(?![\d.])'),
    ('bg day.month NEW „05.12“', r'(?<![\d.:])\d{2}\.\d{2}(?![\d.])'),
    ('en long NEW „5 December 2026“', rf'(?<!\d)\d{{1,2}} (?:{MON_EN}) \d{{4}}'),
    ('en short NEW „5 Dec 2026“', rf'(?<!\d)\d{{1,2}} (?:{MON_EN3}) \d{{4}}'),
    ('en US OLD „December 5, 2026“ / „Dec 5, 2026“', rf'(?:{MON_EN}|{MON_EN3}) \d{{1,2}}, \d{{4}}'),
    ('en day month NEW „5 Dec“', rf'(?<!\d)\d{{1,2}} (?:{MON_EN3}|{MON_EN})(?! \d)'),
    ('en month day OLD „Dec 5“', rf'(?:{MON_EN3}|{MON_EN}) \d{{1,2}}(?![\d,])'),
]


def dates(files):
    seen = {}
    for f in files:
        root = load(f)
        if root is None:
            continue
        for n in root.iter('node'):
            for t in (n.get('text') or '', n.get('content-desc') or ''):
                if not t:
                    continue
                for name, rx in PATTERNS:
                    for m in re.finditer(rx, t):
                        seen.setdefault(name, {})
                        seen[name][m.group(0)] = seen[name].get(m.group(0), 0) + 1
    if not seen:
        print('DATES: none found')
        return
    for name, _ in PATTERNS:
        if name in seen:
            ex = sorted(seen[name].items(), key=lambda x: -x[1])[:6]
            print(f"DATES {name}: {sum(seen[name].values())} × — " + '; '.join(f'«{k}»×{v}' for k, v in ex))


def imeframe(text):
    lines = text.splitlines()
    # 1) the insets source of the IME (API 30+): "… type=ime frame=[0,1539][1080,2274] visible=true …"
    for ln in lines:
        if re.search(r'type=ime\b', ln) and 'visible=true' in ln:
            m = re.search(r'frame=\[(\d+),(\d+)\]\[(\d+),(\d+)\]', ln)
            if m and int(m.group(4)) > int(m.group(2)):
                print(m.group(2))
                return
    # 2) the InputMethod window: its frame plus the given content insets
    for i, ln in enumerate(lines):
        if 'Window{' in ln and 'InputMethod}' in ln:
            fr = gi = None
            vis = True
            for l2 in lines[i + 1:i + 80]:
                if 'Window{' in l2:
                    break
                m = re.search(r'(?:mFrame|frame)=\[(\d+),(\d+)\]\[(\d+),(\d+)\]', l2)
                if m and fr is None:
                    fr = tuple(map(int, m.groups()))
                m = re.search(r'mGivenContentInsets=\[(\d+),(\d+)\]', l2)
                if m:
                    gi = int(m.group(2))
                if 'mViewVisibility=0x8' in l2 or 'isVisible=false' in l2:
                    vis = False
            if fr and vis and fr[3] > fr[1]:
                print(fr[1] + (gi or 0))
                return


def cover(ui, ime_top):
    root = load(ui)
    if root is None:
        print('COVER: no dump')
        return
    it = int(ime_top) if str(ime_top).isdigit() else None
    lists = []
    for n in root.iter('node'):
        b = bnds(n)
        if b and n.get('scrollable') == 'true' and b[2] - b[0] > 300:
            lists.append(((b[2] - b[0]) * (b[3] - b[1]), b, n))
    lists.sort(key=lambda x: -x[0])
    lb = lists[0][1] if lists else None
    low = (0, '')
    for n in root.iter('node'):
        b = bnds(n)
        if b and label(n) and b[3] > low[0] and (n.get('package') or '').startswith('org.chyavorec'):
            low = (b[3], label(n)[:40])
    if it is None:
        print(f"COVER: keyboard top unknown; list {lb}; lowest app text bottom {low[0]} «{low[1]}»")
        return
    s = f"keyboard top {it}; list {lb} → " + (f"list bottom {lb[3]} {'BELOW the keyboard top by ' + str(lb[3] - it) + ' px (covered)' if lb[3] > it + 4 else 'above the keyboard (not covered)'}" if lb else 'no list')
    s += f"; lowest app text bottom {low[0]} «{low[1]}» {'UNDER the keyboard' if low[0] > it + 4 else 'above the keyboard'}"
    print('COVER: ' + s)


def scrub(ui):
    root = load(ui)
    if root is None:
        return
    for n in root.iter('node'):
        d = (n.get('content-desc') or '') + ' ' + (n.get('text') or '')
        if re.search(r'Азбучен показалец|Alphabet|alphabet', d):
            b = bnds(n)
            if b:
                print(*b)
                return


def letter_y(l, t, r, b, idx, n):
    # the app: padding 6 dp at the ends — approximated with 1.5 % of the height on each side
    l, t, r, b, idx, n = map(int, (l, t, r, b, idx, n))
    pad = (b - t) * 0.015
    track = (b - t) - 2 * pad
    print(int(t + pad + (idx + 0.5) * track / n))


def nodes(ui, rx):
    root = load(ui)
    if root is None:
        return
    for n in root.iter('node'):
        t = label(n)
        if t and re.search(rx, t):
            b = bnds(n)
            if b:
                print(f"{(b[0] + b[2]) // 2} {(b[1] + b[3]) // 2} | {t[:80]} | {b}")


def band(png, y0, y1):
    from PIL import Image
    import numpy as np
    im = np.asarray(Image.open(png).convert('RGB'), dtype=np.float32)
    y0, y1 = int(y0), int(y1)
    reg = im[y0:y1]
    g = reg.mean(axis=2)
    uni = (g.std(axis=1) < 3).mean() if len(g) else 0
    c = reg.reshape(-1, 3).mean(axis=0) if reg.size else [0, 0, 0]
    print(f"BAND {y0}-{y1}: mean RGB {int(c[0])},{int(c[1])},{int(c[2])}; uniform rows {uni:.0%}")


def pick3(d, out, prefix):
    import os
    import shutil
    from PIL import Image
    import numpy as np
    fs = sorted(f for f in os.listdir(d) if f.endswith('.jpg'))
    if len(fs) < 3:
        print(f'PICK3: only {len(fs)} frames')
        return
    arr = [np.asarray(Image.open(os.path.join(d, f)).convert('L').resize((90, 200)), dtype=np.float32) for f in fs]
    diff = [float(np.abs(arr[i] - arr[i - 1]).mean()) for i in range(1, len(arr))]
    moving = [i for i, v in enumerate(diff, start=1) if v > 1.5]
    if not moving:
        print(f'PICK3: no change between frames (max diff {max(diff):.1f})')
        return
    a, b = moving[0], moving[-1]
    picks = [max(0, a - 1), (a + b) // 2, min(len(fs) - 1, b)]
    os.makedirs(out, exist_ok=True)
    for k, i in enumerate(picks, start=1):
        shutil.copy(os.path.join(d, fs[i]), os.path.join(out, f'{prefix}-{k}.jpg'))
    print(f'PICK3: {len(fs)} frames, motion in frames {a}-{b} (diffs {", ".join(f"{v:.0f}" for v in diff[max(0, a - 2):b + 1])}); picked {[fs[i] for i in picks]}')


if __name__ == '__main__':
    cmd, a = sys.argv[1], sys.argv[2:]
    if cmd == 'strip':
        strip(*a)
    elif cmd == 'seltab':
        seltab(*a)
    elif cmd == 'dates':
        dates(a)
    elif cmd == 'imeframe':
        imeframe(sys.stdin.read())
    elif cmd == 'cover':
        cover(*a)
    elif cmd == 'scrub':
        scrub(*a)
    elif cmd == 'letter_y':
        letter_y(*a)
    elif cmd == 'nodes':
        nodes(*a)
    elif cmd == 'band':
        band(*a)
    elif cmd == 'pick3':
        pick3(*a)
