"""Helpers of the final 1.2.50 check (TEMPORARY, debug/w30-check, results in emulator-results/v150final).

  w31c.py facts UI.xml SHOT.png OUTDIR NAME   the fact strip of a book page (cells „Година“, „Сигнатура“, „Раздел“,
                                              „Език“ in the dump — the label is the node's text): rows × columns,
                                              per cell the text lines in the screenshot (bands of ink rows; a value
                                              broken over two lines gives 3 bands instead of 2); crops of the strip
                                              and of the language cell → OUTDIR/NAME-strip.png, NAME-lang.png
  w31c.py chips UI.xml SHOT.png OUTDIR NAME W DENS
                                              the catalogue control row: sort / „Филтри“ / „Полица“ chips (dump
                                              bounds of the clickable chip and the drawn outline in the shot), the
                                              end margin after „Полица“ in px and dp, whether the row scrolls; crop
                                              of the row → OUTDIR/NAME-row.png
  w31c.py ocr PNG                             tesseract (bul+eng) of a crop, upscaled 3× (one line, or nothing)
  w31c.py screen UI.xml                       a short signature of the screen: selected tab, back arrow, search
                                              open, results count, gallery / viewer / leaf markers, first texts
"""
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

FACT_LABELS = ['Година', 'Сигнатура', 'Раздел', 'Език', 'Year', 'Call number', 'Section', 'Language']
TAB_LABELS = {'Начало', 'Каталог', 'Моето', 'Новини', 'Още', 'Home', 'Catalogue', 'My library', 'News', 'More'}


def load(path):
    try:
        return ET.parse(path).getroot()
    except Exception:  # noqa: BLE001
        return None


def bnds(n):
    m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def ink_bands(im, box, inset=8):
    """Bands of rows with ink inside box (l, t, r, b) of an RGB image; returns [(y0, y1, x0, x1)] in image coords."""
    import numpy as np
    l, t, r, b = box
    l, t, r, b = l + inset, t + inset // 2, r - inset, b - inset // 2
    if r <= l or b <= t:
        return []
    a = np.asarray(im.crop((l, t, r, b)).convert('RGB'), dtype=np.int16)
    bg = np.median(a.reshape(-1, 3), axis=0)
    d = np.abs(a - bg).max(axis=2)
    mask = d > 55
    rows = mask.sum(axis=1) >= 2
    bands, start, gap = [], None, 0
    for y, on in enumerate(rows):
        if on:
            if start is None:
                start = y
            gap = 0
            end = y
        elif start is not None:
            gap += 1
            if gap >= 3:
                bands.append((start, end))
                start, gap = None, 0
    if start is not None:
        bands.append((start, end))
    out = []
    for y0, y1 in bands:
        if y1 - y0 < 8:  # a border line, a dotted stitch or a speck — not a text line (run 1: read as an extra line)
            continue
        cols = np.where(mask[y0:y1 + 1].any(axis=0))[0]
        out.append((t + y0, t + y1, l + int(cols.min()), l + int(cols.max())))
    return out


def facts(ui, png, outdir, name):
    from PIL import Image
    root = load(ui)
    if root is None:
        print('FACTS: no dump')
        return
    cells = []
    for n in root.iter('node'):
        t = (n.get('text') or '').strip()
        b = bnds(n)
        if t in FACT_LABELS and b and b[2] - b[0] > 60 and b[3] - b[1] > 60:
            cells.append((t, b))
    if not cells:
        print('FACTS: no strip cells in the dump')
        return
    tops = sorted({b[1] for _, b in cells})
    rows = [[c for c in cells if c[1][1] == y] for y in tops]
    layout = 'x'.join(str(len(r)) for r in rows)
    im = Image.open(png).convert('RGB')
    os.makedirs(outdir, exist_ok=True)
    l = min(b[0] for _, b in cells); t = min(b[1] for _, b in cells)
    r = max(b[2] for _, b in cells); bt = max(b[3] for _, b in cells)
    im.crop((max(0, l - 16), max(0, t - 16), min(im.width, r + 16), min(im.height, bt + 16))).save(os.path.join(outdir, f'{name}-strip.png'))
    parts = []
    lang_lines = None
    for lab, b in cells:
        bands = ink_bands(im, b)
        n = len(bands)
        widest = max((x1 - x0 for _, _, x0, x1 in bands), default=0)
        parts.append(f"{lab} [{b[0]},{b[1]}][{b[2]},{b[3]}] w={b[2] - b[0]} lines={n} ink-w={widest}")
        if lab in ('Език', 'Language'):
            lang_lines = n
            c = im.crop(b)
            c.save(os.path.join(outdir, f'{name}-lang.png'))
            if bands:  # the value only (the first band) for OCR
                y0, y1, x0, x1 = bands[0]
                im.crop((max(b[0], x0 - 10), max(b[1], y0 - 10), min(b[2], x1 + 10), min(b[3], y1 + 10))).save(os.path.join(outdir, f'{name}-lang-value.png'))
    others = [len(ink_bands(im, b)) for lab, b in cells if lab not in ('Език', 'Language')]
    verdict = 'no language cell'
    if lang_lines is not None:
        base = max(others) if others else 2
        verdict = 'language on ONE line (no break)' if lang_lines <= max(2, base) else f'language BROKEN over {lang_lines - 1} lines'
    edge = 'all cells inside the screen' if l >= 0 and r <= im.width else 'CELL OUTSIDE THE SCREEN'
    print(f"FACTS {name}: {len(cells)} cells, layout {layout} (cells per row); {verdict}; {edge} | " + ' | '.join(parts))


def chips(ui, png, outdir, name, W, dens):
    from PIL import Image
    import numpy as np
    W, dens = int(W), int(dens)
    root = load(ui)
    if root is None:
        print('CHIPS: no dump')
        return
    par = {c: p for p in root.iter() for c in p}

    def clickable_anc(n):
        p = n
        for _ in range(4):
            if p is None:
                return None
            if p.get('clickable') == 'true':
                return p
            p = par.get(p)
        return None

    found = {}
    for n in root.iter('node'):
        t = (n.get('text') or '').strip(); d = (n.get('content-desc') or '').strip()
        key = None
        if d.startswith('Подреждане') or d.startswith('Sort'):
            key = 'sort'
        elif t in ('Филтри', 'Filters') or d.startswith('Филтри') or re.match(r'^\d+ (активни )?филт', d):
            key = 'filters'
        elif t in ('Полица', 'Shelf', 'Списък', 'List') or d in ('Полица', 'Shelf', 'Списък', 'List'):
            key = 'shelf'
        if key and key not in found:
            a = clickable_anc(n)
            found[key] = (t or d, bnds(n), bnds(a) if a is not None else None, a)
    if 'shelf' not in found:
        print(f"CHIPS {name}: no „Полица“ chip in the dump ({sorted(found)})")
        return
    sv = None
    a = found['shelf'][3]
    p = a
    for _ in range(4):
        p = par.get(p) if p is not None else None
        if p is not None and p.get('scrollable') == 'true':
            sv = p
            break
    rowb = bnds(sv) if sv is not None else found['shelf'][2]
    im = Image.open(png).convert('RGB')
    os.makedirs(outdir, exist_ok=True)
    y0, y1 = rowb[1], rowb[3]
    im.crop((0, max(0, y0 - 6), im.width, min(im.height, y1 + 6))).save(os.path.join(outdir, f'{name}-row.png'))
    # The drawn outline / fill of the chips: columns that differ from the screen background in the row's middle band.
    arr = np.asarray(im.crop((0, y0, im.width, y1)), dtype=np.int16)
    bg = np.median(arr[:, -3:].reshape(-1, 3), axis=0) if found['shelf'][2][2] < im.width - 4 else np.median(arr[:, :3].reshape(-1, 3), axis=0)
    diff = np.abs(arr - bg).max(axis=2) > 28
    colhit = diff.sum(axis=0) >= 3
    xs = np.where(colhit)[0]
    drawn_right = int(xs.max()) if len(xs) else -1
    sb = found['shelf'][2]
    margin_node = W - sb[2]
    margin_drawn = W - 1 - drawn_right if drawn_right >= 0 else -1
    px16 = 16 * dens / 160.0
    ok = margin_drawn >= px16 - 3 and margin_node >= 0
    desc = ' | '.join(f"{k}: '{v[0]}' node{v[1]} chip{v[2]}" for k, v in found.items())
    print(f"CHIPS {name}: row scrollable={'yes' if sv is not None else 'no'} {rowb}; „Полица“ chip right {sb[2]} → end margin {margin_node} px "
          f"({margin_node * 160 / dens:.1f} dp) by the node, drawn edge at x={drawn_right} → {margin_drawn} px ({margin_drawn * 160 / dens:.1f} dp); "
          f"{'END MARGIN OK (>= 16 dp)' if ok else 'END MARGIN SHORT (< 16 dp)'} | {desc}")


def ocr(png):
    from PIL import Image
    try:
        im = Image.open(png).convert('L')
        im = im.resize((im.width * 3, im.height * 3))
        tmp = png + '.ocr.png'
        im.save(tmp)
        r = subprocess.run(['tesseract', tmp, '-', '-l', 'bul+eng', '--psm', '7'], capture_output=True, text=True, timeout=60)
        os.remove(tmp)
        print(' '.join(r.stdout.split()) or '(nothing)')
    except Exception as e:  # noqa: BLE001
        print(f'(ocr failed: {type(e).__name__})')


def screen(ui):
    root = load(ui)
    if root is None:
        print('screen: no dump')
        return
    txt = [(n.get('text') or '') for n in root.iter('node')]
    cds = [(n.get('content-desc') or '') for n in root.iter('node')]
    back = any(re.fullmatch(r'Назад|Back', c) for c in cds)
    search = any(re.search(r'Лента за търсене|Search bar', c) for c in cds)
    res = next((m.group(0) for t in txt for m in [re.match(r'[0-9]+ (results?|резултата?)', t)] if m), '')
    gal = next((t for t in txt if re.fullmatch(r'[0-9]+ (photos?|снимк[аи])', t)), '')
    viewer = next((t for t in txt if re.fullmatch(r'[0-9]+ / [0-9]+.*', t)), '')
    first = [t for t in txt if t.strip()][:5]
    print(f"back-arrow={'yes' if back else 'no'} home-search={'open' if search and back else 'closed'} results=[{res}] gallery=[{gal}] viewer=[{viewer}] texts={first}")


if __name__ == '__main__':
    cmd, a = sys.argv[1], sys.argv[2:]
    {'facts': facts, 'chips': chips, 'ocr': ocr, 'screen': screen}[cmd](*a)
