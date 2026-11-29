"""Helpers for ft.sh (TEMPORARY, debug/full-test-143; results in emulator-results/v143full).

  ft.py crawl UI.xml MIN_Y MAX_Y [MIN_H]   tappable targets between MIN_Y and MAX_Y: "x y<TAB>label" per line
                                           (label: the first text / content-desc of the node or its descendants)
  ft.py checks UI.xml                      checkable nodes: "x y<TAB>label<TAB>checked"
  ft.py blank PNG x y [x y ...]            are the picture cells around these centres drawn (grey std per cell)
  ft.py photo PNG                          the middle of a full-screen photo: std / mean of the brightness
  ft.py lum PNG                            mean brightness of the whole screenshot (0-255)
  ft.py notif DUMPSYS PKG                  title / text / big text of the package's notifications
"""
import re
import sys
import xml.etree.ElementTree as ET


def bounds(n):
    m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def label_of(n):
    for d in n.iter('node'):
        for k in ('text', 'content-desc'):
            v = (d.get(k) or '').strip()
            if v:
                return v.replace('\n', ' ').replace('\t', ' ')
    return ''


def root_of(path):
    try:
        return ET.parse(path).getroot()
    except Exception:  # noqa: BLE001
        return None


def cmd_crawl(path, lo, hi, min_h='60'):
    root = root_of(path)
    if root is None:
        return
    lo, hi, min_h = int(lo), int(hi), int(min_h)
    seen = set()
    for n in root.iter('node'):
        b = bounds(n)
        if n.get('clickable') != 'true' or not b:
            continue
        w, h = b[2] - b[0], b[3] - b[1]
        cy = (b[1] + b[3]) // 2
        if w < 90 or h < min_h or not (lo <= cy <= hi):
            continue
        lab = label_of(n)[:70] or f"(no label {w}x{h})"
        if lab in seen:
            continue
        seen.add(lab)
        print(f"{(b[0] + b[2]) // 2} {cy}\t{lab}")


def cmd_checks(path):
    root = root_of(path)
    if root is None:
        return
    parent = {c: p for p in root.iter() for c in p}
    for n in root.iter('node'):
        if n.get('checkable') != 'true':
            continue
        b = bounds(n)
        if not b:
            continue
        lab = label_of(n)
        cur = n
        for _ in range(3):
            if lab:
                break
            cur = parent.get(cur)
            if cur is None or cur.tag != 'node':
                break
            lab = label_of(cur)
        print(f"{(b[0] + b[2]) // 2} {(b[1] + b[3]) // 2}\t{lab[:60] or '(no label)'}\t{n.get('checked')}")


def grey(path):
    from PIL import Image
    return Image.open(path).convert('L')


def cmd_blank(path, *xy):
    from PIL import ImageStat
    im = grey(path)
    pts = [(int(xy[i]), int(xy[i + 1])) for i in range(0, len(xy) - 1, 2)]
    stds, blank = [], []
    for k, (x, y) in enumerate(pts, 1):
        c = im.crop((max(0, x - 70), max(0, y - 70), min(im.width, x + 70), min(im.height, y + 70)))
        s = ImageStat.Stat(c).stddev[0]
        stds.append(s)
        if s < 4.0:
            blank.append(k)
    if not stds:
        print("no cells")
        return
    ss = sorted(stds)
    print(f"cells checked {len(stds)}, flat (std < 4, nothing drawn?) {len(blank)} {blank if blank else ''}; "
          f"std min {ss[0]:.1f} median {ss[len(ss) // 2]:.1f}")


def cmd_photo(path):
    from PIL import ImageStat
    im = grey(path)
    c = im.crop((im.width // 5, im.height // 4, im.width * 4 // 5, im.height * 3 // 4))
    st = ImageStat.Stat(c)
    s, m = st.stddev[0], st.mean[0]
    print(f"middle of the screen: std {s:.1f} mean {m:.0f}{' — FLAT (no picture?)' if s < 3 else ''}")


def cmd_lum(path):
    from PIL import ImageStat
    print(f"{ImageStat.Stat(grey(path)).mean[0]:.0f}")


def cmd_notif(path, pkg):
    t = open(path, encoding='utf-8', errors='replace').read()
    recs = re.split(r'\n\s*NotificationRecord\(', t)
    n = 0
    for r in recs[1:]:
        head = r.split('\n', 1)[0]
        if f'pkg={pkg} ' not in head and f'pkg={pkg}\n' not in head + '\n':
            continue
        n += 1

        def g(k):
            m = re.search(rf'{k}=(?:String|SpannableString)? ?\(?([^\n]*)', r)
            return (m.group(1).strip().rstrip(')') if m else '-')[:320]
        nid = (re.search(r'id=(-?\d+)', head) or [0, '?'])[1]
        tag = (re.search(r'tag=([^ ]+)', head) or [0, '-'])[1]
        chan = (re.search(r'channel=([^ ,]+)', r) or [0, '?'])[1]
        acts = re.findall(r'\[\d+\] "([^"]*)" -> PendingIntent', r)
        print(f"NOTIF id={nid} tag={tag} channel={chan} title=[{g('android.title')}] text=[{g('android.text')}] "
              f"bigText=[{g('android.bigText')}] actions={acts}")
    print(f"NOTIF total for {pkg}: {n}")


if __name__ == '__main__':
    c, *a = sys.argv[1:]
    {'crawl': cmd_crawl, 'checks': cmd_checks, 'blank': cmd_blank, 'photo': cmd_photo, 'lum': cmd_lum,
     'notif': cmd_notif}[c](*a)
