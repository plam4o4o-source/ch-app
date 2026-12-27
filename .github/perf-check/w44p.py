"""TEMPORARY helpers of the 1.2.64 check (w44c.sh, debug/w30-check → emulator-results/v164). Screenshots only — no uiautomator.
  w44p.py book DIR [W H]   each PNG in DIR (name = <ms since start>.png): share of book-cover pixels (burgundy) in the middle of
                           the screen (x 22–78 %, y 18–70 %) → "t share" lines + a summary: first/last frame with a book,
                           the frame with the most book (its name), how many frames
  w44p.py strip A B Y0 Y1 [X0 X1]  mean |Δ| (0–255) of a strip of two screenshots (rows Y0..Y1, columns X0..X1, fractions or px)
"""
import os
import sys
import warnings

warnings.filterwarnings('ignore')

from PIL import Image


def book_share(path):
    im = Image.open(path).convert('RGB')
    w, h = im.size
    box = im.crop((int(w * 0.22), int(h * 0.18), int(w * 0.78), int(h * 0.70))).resize((140, 130))
    n = hit = 0
    for r, g, b in box.getdata():
        n += 1
        # the cover and spine of the living book (Яворец light/dark: 7A212E, 54141E, 7E2432) — burgundy, not grey text
        if 60 <= r <= 175 and g <= 70 and b <= 85 and r - g >= 45 and r - b >= 30:
            hit += 1
        # the gilt edges / page edges of the open book (gild D9B45E / E3C06C, edge CDBB97) — the open book shows little cover
        elif 185 <= r <= 240 and 145 <= g <= 200 and 60 <= b <= 125 and r - b >= 80:
            hit += 1
    return 100.0 * hit / n if n else 0.0


def cmd_book(d, min_ms='0', *_):
    min_ms = int(min_ms)
    rows = []
    for f in sorted(os.listdir(d), key=lambda x: int(x.split('.')[0]) if x.split('.')[0].isdigit() else 10 ** 12):
        if not f.endswith('.png'):
            continue
        try:
            rows.append((int(f.split('.')[0]), book_share(os.path.join(d, f)), f))
        except Exception as e:  # noqa: BLE001
            print(f"  {f}: unreadable ({e})")
    with_book = [r for r in rows if r[1] >= 0.6 and r[0] >= min_ms]
    for t, s, _ in rows:
        print(f"  t={t / 1000:.1f}s book {s:.1f}%{'  ← book' if s >= 0.6 else ''}")
    if not rows:
        print('BOOK: no frames')
        return
    late = [r for r in rows if r[0] >= min_ms] or rows
    best = max(late, key=lambda r: r[1])
    if with_book:
        print(f"BOOK: seen in {len(with_book)}/{len([r for r in rows if r[0] >= min_ms])} frames from t={min_ms / 1000:.1f}s, first t={with_book[0][0] / 1000:.1f}s, last t={with_book[-1][0] / 1000:.1f}s; "
              f"most in {best[2]} ({best[1]:.1f}%); last frame {rows[-1][1]:.1f}% at t={rows[-1][0] / 1000:.1f}s")
    else:
        print(f"BOOK: not seen in {len([r for r in rows if r[0] >= min_ms])} frames from t={min_ms / 1000:.1f}s (max {best[1]:.1f}% in {best[2]})")
    print(f"BEST {best[2]}")


def cmd_strip(a, b, y0, y1, x0='0', x1='1'):
    A = Image.open(a).convert('L')
    B = Image.open(b).convert('L')
    w, h = A.size

    def px(v, full):
        v = float(v)
        return int(v * full) if v <= 1 else int(v)
    box = (px(x0, w), px(y0, h), px(x1, w), px(y1, h))
    pa, pb = list(A.crop(box).getdata()), list(B.crop(box).getdata())
    print(f"{sum(abs(p - q) for p, q in zip(pa, pb)) / max(1, len(pa)):.1f}")


if __name__ == '__main__':
    {'book': cmd_book, 'strip': cmd_strip}[sys.argv[1]](*sys.argv[2:])
