"""Helpers for w26c.sh (TEMPORARY, debug/w26-check; results in emulator-results/v144check).

  w26c.py cyr PKG UI.xml...           texts with Cyrillic letters per screen (nodes of PKG only)
  w26c.py counts UI.xml               album photo counts in the order on the screen ("N снимки" / "N photos")
  w26c.py pill UI.xml W H             the article action pill: shown?, its box, the paragraph nodes, the lowest
                                      text node and whether a text node lies under the pill
  w26c.py stats UI.xml                nodes whose text has one of the About counters (1922, 7200...): text + bounds
  w26c.py nodes UI.xml REGEX          nodes whose text / content-desc matches REGEX: text, bounds, resource-id
  w26c.py tabs UI.xml H               the bottom tab bar labels: text, bounds, width of the text node
"""
import re
import sys
import xml.etree.ElementTree as ET

CYR = re.compile(r'[Ѐ-ӿ]')


def bounds(n):
    m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds', ''))
    return tuple(map(int, m.groups())) if m else None


def root_of(path):
    try:
        return ET.parse(path).getroot()
    except Exception:  # noqa: BLE001
        return None


def cmd_cyr(pkg, *paths):
    total = 0
    for p in paths:
        r = root_of(p)
        if r is None:
            print(f"{p}: no dump")
            continue
        seen = []
        for n in r.iter('node'):
            if pkg and n.get('package') != pkg:
                continue
            for k in ('text', 'content-desc'):
                t = (n.get(k) or '').strip()
                if t and CYR.search(t) and t not in seen:
                    seen.append(t)
        total += len(seen)
        name = p.rsplit('/', 2)
        name = '/'.join(name[-2:])
        print(f"{name}: {len(seen)} Cyrillic text(s)" + (": " + " | ".join(s[:70] for s in seen[:14]) if seen else ""))
    print(f"TOTAL Cyrillic texts over {len(paths)} screens: {total}")


def cmd_counts(path):
    r = root_of(path)
    if r is None:
        print('no dump')
        return
    out = []
    for n in r.iter('node'):
        t = (n.get('text') or '').strip()
        m = re.fullmatch(r'(\d+) (снимки|снимка|photos|photo)', t)
        if m:
            b = bounds(n)
            out.append((b[1] if b else 0, b[0] if b else 0, m.group(1)))
    out.sort()
    print(' '.join(c for _, _, c in out))


PILL = re.compile(r'^(Режим за четене|Reading mode|Запази|Save|Премахни от запазените|Remove from saved|Сподели|Share|'
                  r'Отвори в сайта|Open on the website|Аа|Aa)$')


def cmd_pill(path, W, H):
    W, H = int(W), int(H)
    r = root_of(path)
    if r is None:
        print('pill: no dump')
        return
    btn = []
    for n in r.iter('node'):
        d = (n.get('content-desc') or '').strip()
        t = (n.get('text') or '').strip()
        if PILL.match(d) or PILL.match(t):
            b = bounds(n)
            if b:
                btn.append(b)
    shown = [b for b in btn if b[1] < H and b[3] > 0 and b[3] - b[1] > 4]
    texts = []
    for n in r.iter('node'):
        t = (n.get('text') or '').strip()
        b = bounds(n)
        if not t or not b or b[3] <= b[1]:
            continue
        if PILL.match(t):
            continue
        texts.append((b, t))
    paras = [(b, t) for b, t in texts if len(t) >= 60]
    if shown:
        L = min(b[0] for b in shown); T = min(b[1] for b in shown); R = max(b[2] for b in shown); B = max(b[3] for b in shown)
        under = [(b, t) for b, t in texts if b[3] > T and b[1] < B and b[2] > L and b[0] < R]
        vis = [(b, t) for b, t in texts if b[1] < T]
        low = max(vis, key=lambda x: x[0][3]) if vis else None
        print(f"pill SHOWN, buttons box [{L} {T} {R} {B}]; long text nodes (paragraphs) on screen: {len(paras)}; "
              f"lowest text node above the pill ends at y={low[0][3] if low else '-'} ('{(low[1] if low else '')[-50:]}'), "
              f"gap to the pill {T - low[0][3] if low else '-'} px; text nodes overlapping the pill: {len(under)}"
              + (" → " + " | ".join(f"[{b[1]}-{b[3]}] {t[:40]}" for b, t in under[:3]) if under else ""))
    else:
        low = max(texts, key=lambda x: x[0][3]) if texts else None
        print(f"pill HIDDEN (buttons in the dump: {len(btn)}, on screen: 0); long text nodes (paragraphs) on screen: {len(paras)}; "
              f"lowest text node ends at y={low[0][3] if low else '-'} of {H}")


def cmd_stats(path):
    r = root_of(path)
    if r is None:
        print('stats: no dump')
        return
    out = []
    for n in r.iter('node'):
        for k in ('text', 'content-desc'):
            t = (n.get(k) or '').strip()
            if t and re.search(r'(^|\D)(1922|7\s?200\+?|\d{2,5}\+)(\D|$)', t) and len(t) < 200:
                out.append(f"[{n.get('bounds')}] {k}='{t[:90]}' clickable={n.get('clickable')}")
    print(f"counter-like nodes: {len(out)}")
    for o in out[:16]:
        print('  ' + o)


def cmd_nodes(path, rx):
    r = root_of(path)
    if r is None:
        print('nodes: no dump')
        return
    rx = re.compile(rx)
    for n in r.iter('node'):
        for k in ('text', 'content-desc', 'resource-id'):
            t = (n.get(k) or '').strip()
            if t and rx.search(t):
                print(f"[{n.get('bounds')}] {k}='{t[:120]}' text='{(n.get('text') or '')[:120]}' id={n.get('resource-id') or '-'}")
                break


def cmd_tabs(path, H):
    H = int(H)
    r = root_of(path)
    if r is None:
        print('tabs: no dump')
        return
    rx = re.compile(r'^(Home|News|Catalogue|My library|More|Начало|Новини|Каталог|Моето|Още)$')
    out = []
    for n in r.iter('node'):
        t = (n.get('text') or '').strip()
        b = bounds(n)
        if b and rx.match(t) and b[1] > H * 0.6:
            out.append(f"{t}=[{b[0]},{b[1]}][{b[2]},{b[3]}] w{b[2]-b[0]} h{b[3]-b[1]}")
    print(f"bottom tab labels: {len(out)}: " + ' '.join(out))


if __name__ == '__main__':
    c, *a = sys.argv[1:]
    {'cyr': cmd_cyr, 'counts': cmd_counts, 'pill': cmd_pill, 'stats': cmd_stats, 'nodes': cmd_nodes, 'tabs': cmd_tabs}[c](*a)
