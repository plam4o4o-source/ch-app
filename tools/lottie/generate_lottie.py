#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Lottie анимациите на приложението — генерирани от код (само стандартната библиотека).

Всяка анимация е собствена рисунка в народния стил на приложението: ромбчета, кръстат бод
(шевица), розетка и златни линии като в илюстрациите ill_*.xml. Няма изтеглени файлове и
чужди анимации — всичко тук е написано на ръка, затова лицензът е този на приложението.

Слоевете носят ИМЕНАТА НА РОЛИТЕ на цветовете — `accent`, `ink`, `paper`, `muted`, празничните
`red` и `white` (мартеницата, яйцето, конфетито) и `rig` за невидимите „скелети“ без цвят.
Цветовете в JSON-а са само подразбиране (светла „Яворец“): приложението ги сменя по време на
работа с цветовете на текущата палитра и тема чрез rememberLottieDynamicProperties по
KeyPath(<роля>, "**") — виж ui/components/Lottie.kt.

Къде: app/src/main/res/raw/lottie_<раздел>_<име>.json — raw ресурси (R.raw.*: проверка при
компилиране, свиването на ресурсите маха неизползваните), а разделът е в името, защото
res/raw не допуска подпапки.

Пускане от корена на проекта:
    python3 tools/lottie/generate_lottie.py           # пише файловете
    python3 tools/lottie/generate_lottie.py --check   # само проверява, че са актуални (CI)

Правила: 60 fps, 0,9–1,5 s, без безкрайни цикли (всяка анимация завършва в спокоен кадър —
той е и статичният кадър при намалено движение), под 15 KB на файл. Слоевете продължават
един кадър след края (op + 1) — иначе в последния кадър Lottie ги смята за излезли.
"""
import json
import math
import os
import sys

FPS = 60
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT_DIR = os.path.join(ROOT, "app", "src", "main", "res", "raw")
MAX_BYTES = 15 * 1024

# Цветовете по подразбиране (светла „Яворец“) — само ако приложението не ги смени.
DEFAULTS = {
    "accent": (0x78, 0x5A, 0x10),  # Brand.GoldText
    "ink": (0x6B, 0x1F, 0x2A),     # Brand.Burgundy
    "paper": (0xFA, 0xF7, 0xF2),   # Brand.Cream
    "muted": (0x8A, 0x7E, 0x6E),   # Brand.Muted
    # Празничните роли (мартеница, яйце, конфети): червено и бяло — в тъмна тема по-меки (Lottie.kt).
    "red": (0xC6, 0x28, 0x28),
    "white": (0xFF, 0xFF, 0xFF),
}

# Кубичните криви на смекчаване (x1, y1, x2, y2) — като AppMotion / FastOutSlowIn.
EASE = {
    "std": (0.4, 0.0, 0.2, 1.0),   # FastOutSlowIn
    "out": (0.0, 0.0, 0.2, 1.0),   # LinearOutSlowIn — влиза и забавя
    "in": (0.4, 0.0, 1.0, 1.0),    # FastOutLinearIn — излиза
    "lin": (0.0, 0.0, 1.0, 1.0),
    "soft": (0.33, 0.0, 0.67, 1.0),  # мек синус (люлеене)
}


def r(v):
    """Закръгляне до 2 знака — по-малък файл, а при 60 fps разликата не се вижда."""
    if isinstance(v, (list, tuple)):
        return [r(x) for x in v]
    if isinstance(v, float):
        v = round(v, 2)
        return int(v) if v == int(v) else v
    return v


def static(v):
    return {"a": 0, "k": r(v)}


def anim(*keys, ease="std"):
    """Ключови кадри: (кадър, стойност[, смекчаване към следващия]). Скаларите стават [v]."""
    k = []
    for i, key in enumerate(keys):
        t, v = key[0], key[1]
        e = key[2] if len(key) > 2 else ease
        kf = {"t": t, "s": r(v) if isinstance(v, (list, tuple)) else [r(v)]}
        if i < len(keys) - 1:
            x1, y1, x2, y2 = EASE[e]
            kf["o"] = {"x": [x1], "y": [y1]}
            kf["i"] = {"x": [x2], "y": [y2]}
        k.append(kf)
    return {"a": 1, "k": k}


def val(v):
    """Стойност или вече готов {"a":…} обект."""
    return v if isinstance(v, dict) else static(v)


def rgba(role):
    c = DEFAULTS[role]
    return [round(c[0] / 255, 3), round(c[1] / 255, 3), round(c[2] / 255, 3), 1]


# ---- Форми ----

def path(points, closed=False):
    """Път от сегменти: първата точка (x, y); следващите — (x, y) за права или
    (c1x, c1y, c2x, c2y, x, y) за кубична крива."""
    vs, ins, outs = [], [], []
    for p in points:
        if len(p) == 2:
            vs.append([p[0], p[1]]); ins.append([0, 0]); outs.append([0, 0])
        else:
            c1x, c1y, c2x, c2y, x, y = p
            px, py = vs[-1]
            outs[-1] = [c1x - px, c1y - py]
            vs.append([x, y]); ins.append([c2x - x, c2y - y]); outs.append([0, 0])
    if closed and len(vs) > 1 and vs[-1] == vs[0]:
        # Затворен път, който свършва в началото: последната точка става входящият тангенс на първата.
        ins[0] = ins[-1]
        vs.pop(); ins.pop(); outs.pop()
    return {"ty": "sh", "ks": static({"c": closed, "v": r(vs), "i": r(ins), "o": r(outs)})}


def rhomb(cx, cy, h, w=None):
    """Ромб (връх нагоре) с център (cx, cy), полудиагонали h (верт.) и w (хор.)."""
    w = h if w is None else w
    return path([(cx, cy - h), (cx + w, cy), (cx, cy + h), (cx - w, cy), (cx, cy - h)], closed=True)


def ellipse(cx, cy, w, h=None):
    return {"ty": "el", "p": static([cx, cy]), "s": static([w, w if h is None else h]), "d": 1}


def rect(cx, cy, w, h, radius=0):
    return {"ty": "rc", "p": static([cx, cy]), "s": static([w, h]), "r": static(radius), "d": 1}


def fill(role, opacity=100):
    return {"ty": "fl", "c": static(rgba(role)), "o": val(opacity), "r": 1}


def stroke(role, width, opacity=100, dash=None):
    s = {"ty": "st", "c": static(rgba(role)), "o": val(opacity), "w": val(width), "lc": 2, "lj": 2}
    if dash:
        s["d"] = [{"n": "d", "nm": "dash", "v": static(dash[0])}, {"n": "g", "nm": "gap", "v": static(dash[1])},
                  {"n": "o", "nm": "offset", "v": static(0)}]
    return s


def trim(end, start=0):
    return {"ty": "tm", "s": val(start), "e": val(end), "o": static(0), "m": 1}


def tr(p=(0, 0), a=(0, 0), s=(100, 100), rot=0, o=100):
    def v(x):
        return x if isinstance(x, dict) else static(list(x))
    return {"ty": "tr", "p": v(p), "a": v(a), "s": v(s), "r": val(rot), "o": val(o)}


def group(name, items, transform=None):
    return {"ty": "gr", "nm": name, "it": list(items) + [transform or tr()], "np": len(items)}


def pop(t0, pivot, dur=12, peak=118, o_dur=4):
    """Преобразуване на група, която „изскача“ в [pivot]: 0 → peak → 100 %, от кадър t0."""
    return tr(p=pivot, a=pivot,
              s=anim((t0, [0, 0], "out"), (t0 + dur * 0.6, [peak, peak]), (t0 + dur, [100, 100])),
              o=anim((t0, 0, "lin"), (t0 + o_dur, 100)))


# ---- Слоеве и композиция ----

class Comp:
    def __init__(self, name, w, h, frames):
        self.name, self.w, self.h, self.op = name, w, h, frames
        self.layers = []

    def layer(self, role, shapes, ks=None, parent=None):
        """Слой с форми; [role] е името му (цветовата роля). Връща индекса (за parent).
        Всяко запълване и контур в слоя трябва да е в цвета на ролята — приложението оцветява
        целия слой (KeyPath(role, "**")), затова друг цвят в него би се изгубил."""
        _check_role(role, shapes)
        ind = len(self.layers) + 1
        lay = {"ddd": 0, "ind": ind, "ty": 4, "nm": role, "sr": 1, "ks": ks or self.ks(), "ao": 0,
               "shapes": shapes, "ip": 0, "op": self.op + 1, "st": 0, "bm": 0}
        if parent:
            lay["parent"] = parent
        self.layers.append(lay)
        return ind

    def rig(self, ks):
        """Невидим слой (null), чието движение наследяват слоевете с parent = индекса му."""
        ind = len(self.layers) + 1
        self.layers.append({"ddd": 0, "ind": ind, "ty": 3, "nm": "rig", "sr": 1, "ks": ks, "ao": 0,
                            "ip": 0, "op": self.op + 1, "st": 0, "bm": 0})
        return ind

    @staticmethod
    def ks(p=(0, 0), a=(0, 0), s=(100, 100), rot=0, o=100):
        sv = s if isinstance(s, dict) else static(list(s) + [100])
        return {"o": val(o), "r": val(rot), "p": p if isinstance(p, dict) else static(list(p) + [0]),
                "a": a if isinstance(a, dict) else static(list(a) + [0]), "s": sv}

    def to_json(self):
        # Слоевете в Lottie са отгоре надолу — тук се добавят отдолу нагоре (по реда на рисуване).
        # Индексите (ind) остават — parent ги сочи; редът в масива определя кое е отгоре.
        return {"v": "5.7.0", "fr": FPS, "ip": 0, "op": self.op, "w": self.w, "h": self.h, "nm": self.name,
                "ddd": 0, "assets": [], "layers": list(reversed(self.layers)), "markers": []}


def _check_role(role, node):
    if isinstance(node, dict):
        if node.get("ty") in ("fl", "st") and node["c"]["k"] != r(rgba(role)):
            raise SystemExit("Слой „%s“ съдържа %s в друг цвят" % (role, node["ty"]))
        for v in node.values():
            _check_role(role, v)
    elif isinstance(node, list):
        for v in node:
            _check_role(role, v)


def cross(cx, cy, half):
    """Кръстат бод: две рамена на „X“ с център (cx, cy)."""
    return [path([(cx - half, cy - half), (cx + half, cy + half)]), path([(cx - half, cy + half), (cx + half, cy - half)])]


def halo(c, cx, cy, w, h):
    """Бледият овал зад илюстрациите на празните състояния (като в ill_*.xml и EmptyAnimations)."""
    c.layer("accent", [group("halo", [ellipse(cx, cy, w, h), fill("accent", 12)],
                             tr(p=(cx, cy), a=(cx, cy), s=anim((0, [86, 86], "out"), (24, [100, 100]))))])


# =====================================================================================
# Анимациите
# =====================================================================================

def success_check():
    """Успех: венец от ромбчета и кръстати бодове (като бродирания медальон) се избродира
    около златен кръг, а в средата се изтегля отметка. 1,0 s."""
    c = Comp("success_check", 120, 120, 60)
    cx = cy = 60
    c.layer("accent", [group("disc", [ellipse(cx, cy, 68), fill("accent", 20)],
                             tr(p=(cx, cy), a=(cx, cy),
                                s=anim((0, [0, 0], "out"), (14, [108, 108]), (22, [100, 100], "soft"),
                                       (46, [100, 100], "soft"), (53, [104, 104], "soft"), (60, [100, 100]))))])
    ring = 49
    stitches, rhombs = [], []
    for i in range(8):
        a = i * math.pi / 4 - math.pi / 2
        px, py = cx + ring * math.cos(a), cy + ring * math.sin(a)
        t0 = 4 + i * 3
        if i % 2 == 0:
            rhombs.append(group("r%d" % i, [rhomb(px, py, 7, 5.5), fill("ink")], pop(t0, (px, py))))
        else:
            stitches.append(group("x%d" % i, cross(px, py, 4.5) + [stroke("accent", 3.2)], pop(t0, (px, py))))
    c.layer("accent", stitches)
    c.layer("ink", rhombs)
    check = [path([(40, 61), (54, 75), (81, 46)]),
             trim(anim((18, 0, "out"), (38, 100))), stroke("ink", 8)]
    c.layer("ink", [group("check", check)])
    return c


def notification_bell():
    """Звънче с бродирани ромбчета: удря два-три пъти и замира; звукът — две дъги. 0,9 s."""
    c = Comp("notification_bell", 96, 96, 54)
    pivot = (48, 15)
    rig = c.rig(Comp.ks(p=pivot, a=pivot, rot=anim((0, 0), (8, 16), (17, -13), (26, 9), (35, -6), (44, 3), (54, 0))))
    # Езичето — малко закъснява след звънчето.
    c.layer("ink", [group("clapper", [ellipse(48, 75, 13), fill("ink")])],
            Comp.ks(p=(48, 30), a=(48, 30), rot=anim((0, 0), (10, -10), (19, 12), (28, -8), (37, 5), (46, -2), (54, 0))),
            parent=rig)
    body = path([(22, 68), (28, 62, 30, 58, 30, 47), (30, 32, 38, 24, 48, 24), (58, 24, 66, 32, 66, 47),
                 (66, 58, 68, 62, 74, 68), (22, 68)], closed=True)
    c.layer("accent", [group("body", [body, stroke("accent", 5.5), fill("accent", 28)]),
                       group("rim", [path([(19, 68.5), (77, 68.5)]), stroke("accent", 6)])], parent=rig)
    c.layer("ink", [group("band", [rhomb(38, 50, 4, 3.2), rhomb(48, 50, 4, 3.2), rhomb(58, 50, 4, 3.2), fill("ink")]),
                    group("top", [rhomb(48, 15, 7, 5.5), fill("ink")])], parent=rig)
    # Звукът: дъгите светват при двата най-силни удара.
    c.layer("accent", [
        group("left", [path([(15, 30), (8, 39, 8, 53, 15, 62)]), stroke("accent", 5, anim((4, 0, "out"), (9, 100), (22, 0, "in"), (24, 0, "out"), (28, 70), (40, 0)))]),
        group("right", [path([(81, 30), (88, 39, 88, 53, 81, 62)]), stroke("accent", 5, anim((12, 0, "out"), (17, 100), (30, 0, "in"), (32, 0, "out"), (36, 70), (48, 0)))]),
    ])
    return c


def calendar_event():
    """Напомняне/събитие: листче от календара пада на мястото си, а денят се отбелязва с
    кръстат бод в ромб. 1,1 s."""
    c = Comp("calendar_event", 96, 96, 66)
    rig = c.rig(Comp.ks(p=(48, 52), a=(48, 52),
                        s=anim((0, [0, 0], "out"), (12, [106, 106]), (20, [100, 100])),
                        rot=anim((0, -10, "out"), (14, 3), (22, 0))))
    page = rect(48, 52, 64, 60, 8)
    c.layer("paper", [group("page", [page, fill("paper")])], parent=rig)
    c.layer("accent", [group("frame", [rect(48, 52, 64, 60, 8), stroke("accent", 5)])], parent=rig)
    band = path([(16, 38), (16, 30), (16, 25.6, 19.6, 22, 24, 22), (72, 22), (76.4, 22, 80, 25.6, 80, 30), (80, 38), (16, 38)],
                closed=True)
    c.layer("ink", [group("band", [band, fill("ink")])], parent=rig)
    c.layer("accent", [group("rings", [rect(34, 21, 7, 14, 3.5), rect(62, 21, 7, 14, 3.5), fill("accent")])], parent=rig)
    dots = []
    for i, (x, y) in enumerate([(30, 50), (48, 50), (66, 50), (30, 66), (66, 66)]):
        dots.append(group("d%d" % i, [ellipse(x, y, 5.5), fill("muted")], pop(14 + 2 * i, (x, y), dur=9, peak=130)))
    c.layer("muted", dots, parent=rig)
    mark = [group("a", [path([(42.5, 60.5), (53.5, 71.5)]), trim(anim((24, 0, "out"), (32, 100))), stroke("ink", 5)]),
            group("b", [path([(42.5, 71.5), (53.5, 60.5)]), trim(anim((31, 0, "out"), (39, 100))), stroke("ink", 5)])]
    c.layer("ink", mark, parent=rig)
    c.layer("accent", [group("frame", [rhomb(48, 66, 12.5, 12.5), stroke("accent", 3)], pop(37, (48, 66), dur=15, peak=116))],
            parent=rig)
    return c


def open_book():
    """„Искам да прочета“: книгата се разтваря от гръбчето, редовете се изписват и пада
    лентичката-разделител. Кратко и тихо. 0,9 s."""
    c = Comp("open_book", 96, 96, 54)
    rig = c.rig(Comp.ks(p=(48, 54), a=(48, 54), s=anim((0, [90, 90], "out"), (20, [100, 100]))))
    cover = path([(10, 30), (10, 75), (26, 73, 40, 75, 48, 81), (56, 75, 70, 73, 86, 75), (86, 30)])
    c.layer("accent", [group("cover", [cover, stroke("accent", 4.5, 75)])], parent=rig)
    # Лентичката виси под гръбчето — в слоя под страниците.
    ribbon = path([(44, 76), (44, 91), (48, 87), (52, 91), (52, 76), (44, 76)], closed=True)
    c.layer("ink", [group("ribbon", [ribbon, fill("ink")],
                          tr(p=(48, 76), a=(48, 76), s=anim((30, [100, 0], "out"), (42, [100, 112]), (48, [100, 100]))))],
            parent=rig)
    left = path([(48, 30), (40, 24, 28, 22, 15, 24), (15, 70), (28, 68, 40, 70, 48, 76), (48, 30)], closed=True)
    right = path([(48, 30), (56, 24, 68, 22, 81, 24), (81, 70), (68, 68, 56, 70, 48, 76), (48, 30)], closed=True)
    def page(name, shape, paint, t0):
        return group(name, [shape, paint], tr(p=(48, 50), a=(48, 50), s=anim((t0, [0, 100], "out"), (t0 + 18, [100, 100]))))
    # Страницата: хартията и контурът в отделни слоеве (всеки слой е една цветова роля).
    c.layer("paper", [page("left", left, fill("paper"), 0), page("right", right, fill("paper"), 2)], parent=rig)
    c.layer("accent", [page("left", left, stroke("accent", 4.5), 0), page("right", right, stroke("accent", 4.5), 2)], parent=rig)
    lines = []
    rows = [((22, 35), (40, 38)), ((22, 45), (40, 48)), ((22, 55), (36, 57.5)),
            ((56, 38), (74, 35)), ((56, 48), (74, 45)), ((60, 57.5), (74, 55))]
    for i, (a, b) in enumerate(rows):
        t0 = 14 + (i % 3) * 4 + (i // 3) * 2
        lines.append(group("l%d" % i, [path([a, b]), trim(anim((t0, 0, "out"), (t0 + 10, 100))), stroke("muted", 3)]))
    c.layer("muted", lines, parent=rig)
    c.layer("ink", [group("stitch", [rhomb(48, 18, 5, 4), fill("ink")], pop(38, (48, 18), dur=12))], parent=rig)
    return c


def empty_search():
    """Няма резултати: лупа минава над ред кръстати бодове и спира над празното място. 1,4 s.
    Всичко е горе вляво — долу вдясно в празното състояние стои бродираният медальон."""
    c = Comp("empty_search", 160, 120, 84)
    halo(c, 66, 52, 112, 92)
    row = 62
    c.layer("muted", [group("linen", [path([(4, 76), (96, 76)]), stroke("muted", 2.5, 45)])])
    xs = [10, 28, 46, 82]
    acc, ink = [], []
    for i, x in enumerate(xs):
        g = group("x%d" % i, cross(x, row, 5.5) + [stroke("ink" if i % 2 == 0 else "accent", 3.5)], pop(i * 4, (x, row)))
        (ink if i % 2 == 0 else acc).append(g)
    c.layer("ink", ink)
    c.layer("accent", acc)
    c.layer("muted", [group("gap", [rect(64, row, 12, 12, 2), stroke("muted", 2.5, anim((44, 0, "lin"), (56, 100)), dash=(3, 3))])])
    # Лупата: идва отляво над бодовете, подминава празното място и се връща над него.
    lens = [group("glass", [ellipse(64, row, 32), stroke("accent", 4.5), fill("accent", 14)]),
            group("handle", [path([(75.5, 73.5), (85, 83)]), stroke("accent", 7.5)])]
    c.layer("accent", lens, Comp.ks(p=anim((10, [22, row - 4, 0], "std"), (50, [72, row - 2, 0], "soft"), (66, [62, row + 1, 0], "soft"), (78, [64, row, 0])),
                                    a=(64, row), rot=anim((10, -14, "std"), (50, 6, "soft"), (66, -2, "soft"), (78, 0)),
                                    o=anim((10, 0, "lin"), (18, 100))))
    return c


def empty_gallery():
    """Празна галерия: две рамки — задната се плъзва, предната се „закача“, в нея се изтегля
    планина и изгрява слънце, а ъглите се избродират с ромбчета. 1,2 s."""
    c = Comp("empty_gallery", 160, 120, 72)
    halo(c, 70, 56, 112, 96)
    c.layer("accent", [group("back", [rect(60, 48, 62, 46, 6), stroke("accent", 3, 60), fill("accent", 14)],
                             tr(p=anim((0, [50, 58], "out"), (20, [60, 48])), a=(60, 48), rot=anim((0, 0, "out"), (20, -10)),
                                o=anim((0, 0, "lin"), (8, 100))))])
    front_tr = lambda: tr(p=(80, 60), a=(80, 60), rot=4,
                          s=anim((6, [82, 82], "out"), (20, [104, 104]), (28, [100, 100])),
                          o=anim((6, 0, "lin"), (12, 100)))
    c.layer("paper", [group("front", [rect(80, 60, 64, 48, 6), fill("paper")], front_tr())])
    c.layer("accent", [group("front", [
        group("frame", [rect(80, 60, 64, 48, 6), stroke("accent", 3.5)]),
        group("hills", [path([(52, 78), (64, 63), (72, 71), (84, 57), (106, 78)]), trim(anim((20, 0, "out"), (44, 100))),
                        stroke("accent", 3)]),
    ], front_tr())])
    corners = [(48, 36), (112, 36), (48, 84), (112, 84)]
    c.layer("ink", [group("front", [
        group("sun", [ellipse(95, 46, 10), fill("ink")], pop(38, (95, 46), dur=12, peak=125)),
    ] + [group("c%d" % i, [rhomb(x, y, 4.5, 3.6), fill("ink")], pop(46 + 3 * i, (x, y), dur=10, peak=130)) for i, (x, y) in enumerate(corners)],
        front_tr())])
    return c


def error_state():
    """Грешка: в гергефа се избродира зигзаг, конецът се скъсва в средата и краищата
    увисват — нещо се е „разшило“, ще го зашием пак. 1,2 s."""
    c = Comp("error_state", 160, 120, 72)
    halo(c, 70, 56, 112, 96)
    cx, cy = 70, 54
    c.layer("accent", [group("hoop", [ellipse(cx, cy, 76), stroke("accent", 4), fill("accent", 10)]),
                       group("inner", [ellipse(cx, cy, 66), stroke("accent", 2, 55)]),
                       group("clamp", [rect(cx, 14, 12, 8, 2), fill("accent")])],
            Comp.ks(p=(cx, cy), a=(cx, cy), s=anim((0, [90, 90], "out"), (18, [100, 100]))))
    left = path([(38, 56), (46, 48), (54, 56), (62, 48), (70, 56)])
    right = path([(70, 56), (78, 48), (86, 56), (94, 48), (102, 56)])
    c.layer("ink", [group("left", [left, trim(anim((4, 0, "lin"), (18, 100))), stroke("ink", 3.5)],
                          tr(p=anim((34, [38, 56], "out"), (52, [38, 59])), a=(38, 56), rot=anim((34, 0, "out"), (46, 16, "soft"), (58, 12))))])
    c.layer("ink", [group("right", [right, trim(anim((18, 0, "out"), (30, 100))), stroke("ink", 3.5)],
                          tr(p=anim((34, [102, 56], "out"), (52, [102, 59])), a=(102, 56), rot=anim((34, 0, "out"), (46, -16, "soft"), (58, -12))))])
    sparks = [path([(70, 44), (70, 36)]), path([(62, 46), (56, 41)]), path([(78, 46), (84, 41)])]
    c.layer("accent", [group("snap", sparks + [stroke("accent", 3)],
                             tr(p=(70, 48), a=(70, 48), s=anim((33, [50, 50], "out"), (44, [120, 120])),
                                o=anim((33, 0, "lin"), (36, 100), (50, 100, "in"), (60, 0))))])
    # Малък кръстат бод вляво — вече избродираното, което остава цяло.
    c.layer("accent", [group("done", cross(50, 74, 5) + cross(62, 74, 5) + [stroke("accent", 3)], pop(10, (56, 74), dur=12))])
    return c


def folk_music():
    """Фолклор: три фигури от шевица (ромб-глава, пола-триъгълник) се хващат на хоро,
    стъпват два пъти надясно, а над тях изплуват ноти. 1,5 s (веднъж, после спокоен кадър)."""
    c = Comp("folk_music", 160, 120, 90)
    halo(c, 80, 60, 132, 100)
    # Хорото пристъпва надясно: от −6 до +6 около средата (в покой — пак в средата на овала).
    bounce = anim((14, [-6, 0], "std"), (22, [-3, -6]), (30, [0, 0]), (38, [3, -6]), (46, [6, 0], "soft"), (60, [6, 0]))
    rig = c.rig(Comp.ks(p=bounce, a=(0, 0)))
    xs = [46, 80, 114]
    # Ръцете: от рамото на всяка фигура до ръката на съседната (хващат се на хоро).
    arms = [path([(25, 71), (41, 57)]), path([(51, 57), (63, 68), (75, 57)]), path([(85, 57), (97, 68), (109, 57)]),
            path([(119, 57), (135, 71)])]
    c.layer("ink", [group("hands", arms + [trim(anim((8, 0, "out"), (22, 100))), stroke("ink", 3)])], parent=rig)
    bodies, marks = [], []
    for i, x in enumerate(xs):
        t0 = i * 3
        body = path([(x - 5, 53), (x + 5, 53), (x + 14, 88), (x - 14, 88), (x - 5, 53)], closed=True)
        bodies.append(group("b%d" % i, [body, stroke("accent", 3), fill("accent", 30)], pop(t0, (x, 88), dur=14, peak=108)))
        marks.append(group("h%d" % i, [rhomb(x, 42, 8, 6.5), fill("ink")], pop(t0 + 4, (x, 42), dur=12)))
        marks.append(group("m%d" % i, [rhomb(x, 72, 6, 4.5), fill("ink")], pop(t0 + 8, (x, 72), dur=10, peak=130)))
        marks.append(group("l%d" % i, [path([(x - 5, 89), (x - 6, 98)]), path([(x + 5, 89), (x + 6, 98)]), stroke("ink", 3)],
                           pop(t0 + 2, (x, 89), dur=10)))
    c.layer("accent", bodies, parent=rig)
    c.layer("ink", marks, parent=rig)

    def note(name, x, y, t0, double=False):
        head = ellipse(x, y, 9, 7)
        items = [group("head", [head, fill("accent")], tr(p=(x, y), a=(x, y), rot=-20)),
                 group("stem", [path([(x + 4, y - 1), (x + 4, y - 20)]) if not double else
                                path([(x + 4, y - 1), (x + 4, y - 20), (x + 18, y - 24), (x + 18, y - 5)]), stroke("accent", 2.5)])]
        if double:
            items.insert(0, group("head2", [ellipse(x + 14, y - 4, 9, 7), fill("accent")], tr(p=(x + 14, y - 4), a=(x + 14, y - 4), rot=-20)))
        else:
            items.append(group("flag", [path([(x + 4, y - 20), (x + 10, y - 17, x + 13, y - 12, x + 11, y - 7)]), stroke("accent", 2.5)]))
        return group(name, items, tr(p=anim((t0, [x, y + 12], "out"), (t0 + 30, [x, y])), a=(x, y),
                                     rot=anim((t0, -8, "soft"), (t0 + 16, 6, "soft"), (t0 + 30, 0)),
                                     o=anim((t0, 0, "lin"), (t0 + 10, 100))))
    c.layer("accent", [note("n1", 22, 34, 26), note("n2", 124, 26, 40, double=True)])
    return c


# ---- Вълна 33 „celebrate“: конфети за постижение, празниците на „Начало“, лампата в „Настройки“ ----

def _lcg(seed):
    """Детерминиран генератор (без random — изходът е еднакъв на всяка машина и версия на Python)."""
    state = [seed]

    def nxt():
        state[0] = (state[0] * 1103515245 + 12345) % 2147483648
        return state[0] / 2147483648
    return nxt


def _anim_compact(*keys):
    """Като anim(), но с точност 0,1 и без излишните „.0“ в кривите — за десетките частици."""
    out = anim(*keys)
    for kf in out["k"]:
        kf["s"] = [round(v, 1) if isinstance(v, float) else v for v in kf["s"]]
        kf["s"] = [int(v) if v == int(v) else v for v in kf["s"]]
        for side in ("o", "i"):
            if side in kf:
                kf[side] = {ax: r(list(kf[side][ax])) for ax in ("x", "y")}
    return out


def milestone_confetti():
    """Постижение (10-ата прочетена книга, краят на „Моята година“, първата книга в „Искам да
    прочета“): ромбчета и кръстати бодове изскачат ветрилообразно нагоре от точката, въртят се
    и падат, после изчезват. Краят е празен кадър — това е слой над съдържанието. 1,5 s."""
    c = Comp("milestone_confetti", 320, 320, 90)
    rnd = _lcg(1922)
    ox, oy = 160, 196
    roles = {"accent": [], "ink": [], "red": []}
    order = ["accent", "ink", "red", "accent", "red", "ink"]
    for i in range(24):
        role = order[i % len(order)]
        ang = math.radians(-160 + 140 * rnd())
        sp = 70 + 70 * rnd()
        ax, ay = ox + math.cos(ang) * sp * 1.3, oy + math.sin(ang) * sp * 1.25 - 12
        ex = ax + math.cos(ang) * 26 + (rnd() - 0.5) * 24
        ey = ay + 70 + 50 * rnd()
        t_apex = 20 + int(8 * rnd())
        r0 = int(360 * rnd())
        spin = (1 if rnd() < 0.5 else -1) * (180 + int(300 * rnd()))
        h = 6 + 3 * rnd()
        p = _anim_compact((0, [ox, oy], "out"), (t_apex, [ax, ay], "soft"), (90, [ex, ey]))
        # Само положение и завъртане (котвата, мащабът и плътността са по подразбиране) — по-малък файл.
        t = {"ty": "tr", "p": p, "r": _anim_compact((0, r0, "lin"), (90, r0 + spin))}
        if role == "accent" and i % 2 == 1:
            shape = cross(0, 0, h * 0.55) + [stroke("accent", 2.4)]
        else:
            shape = [rhomb(0, 0, h, h * 0.62), fill(role)]
        roles[role].append(group("c%d" % i, shape, t))
    # Изскачане и затихване — общо за слоя (по-малък файл, отколкото за всяка частица).
    fade = Comp.ks(o=anim((0, 0, "lin"), (3, 100), (58, 100, "in"), (90, 0)))
    for role in ("red", "ink", "accent"):
        c.layer(role, roles[role], fade)
    return c


def _along(points, step):
    """Точки по пътя от сегменти (както в path()) през ~[step] единици: (x, y, ъгъл на посоката)."""
    out = []
    px, py = points[0]
    for seg in points[1:]:
        if len(seg) == 2:
            c1x, c1y, c2x, c2y, x, y = px, py, seg[0], seg[1], seg[0], seg[1]
        else:
            c1x, c1y, c2x, c2y, x, y = seg
        pts = []
        for k in range(41):
            t = k / 40
            u = 1 - t
            pts.append((u ** 3 * px + 3 * u * u * t * c1x + 3 * u * t * t * c2x + t ** 3 * x,
                        u ** 3 * py + 3 * u * u * t * c1y + 3 * u * t * t * c2y + t ** 3 * y))
        acc = step / 2
        for (ax, ay), (bx, by) in zip(pts, pts[1:]):
            d = math.hypot(bx - ax, by - ay)
            while acc <= d and d > 0:
                f = acc / d
                out.append((ax + (bx - ax) * f, ay + (by - ay) * f, math.atan2(by - ay, bx - ax)))
                acc += step
            acc -= d
        px, py = x, y
    return out


def martenitsa():
    """1 март: червен конец се извива в примка, по него се „усуква“ бялото (наклонени бодове),
    двете пискюлчета (бяло и червено) падат и се полюшват; в средата — златно мънисто. 1,2 s."""
    c = Comp("martenitsa", 96, 96, 72)
    specs = [[(48, 38), (36, 32, 35, 12, 48, 12), (61, 12, 60, 32, 48, 38)],
             [(48, 38), (44, 46, 37, 50, 32, 58)],
             [(48, 38), (52, 46, 59, 50, 64, 58)]]
    cords = [path(sp) for sp in specs]
    draw = lambda: trim(anim((0, 0, "out"), (26, 100)))
    # Контурът под конеца — за да се вижда бялото върху светлата хартия.
    c.layer("muted", [group("edge", cords + [draw(), stroke("muted", 6.5, 45)])])
    c.layer("red", [group("cord", cords + [draw(), stroke("red", 4.5)])])
    # Усукването: къси наклонени бели бодове през червения конец (като на истинската мартеница).
    twist = []
    for sp in specs:
        for x, y, a in _along(sp, 5):
            dx, dy = math.cos(a + 0.9) * 2.0, math.sin(a + 0.9) * 2.0
            twist.append(path([(x - dx, y - dy), (x + dx, y + dy)]))
    c.layer("white", [group("twist", twist + [stroke("white", 2)], tr(o=anim((14, 0, "lin"), (28, 100))))])

    def tassel(x, t0, swing):
        zig = [(x - 4, 63), (x + 4, 63), (x + 9, 87)]
        for k in range(6):
            zig.append((x + 9 - 3.6 * (k + 1), 83 if k % 2 == 0 else 87))
        zig.append((x - 4, 63))
        shape = [ellipse(x, 60, 9, 8), path(zig, closed=True)]
        t = tr(p=(x, 58), a=(x, 58), s=anim((t0, [100, 0], "out"), (t0 + 12, [100, 108]), (t0 + 18, [100, 100])),
               rot=anim(*[(t0 + 14 + 9 * k, swing * v) for k, v in enumerate((0, 1, -0.6, 0.3, 0))]))
        return shape, t
    lw, lt = tassel(32, 20, 9)
    rw, rt = tassel(64, 24, -9)
    c.layer("muted", [group("pizho", lw + [stroke("muted", 2, 55)], lt)])
    c.layer("white", [group("pizho", lw + [fill("white")], lt)])
    c.layer("red", [group("penda", rw + [fill("red")], rt)])
    c.layer("accent", [group("bead", [rhomb(48, 38, 6, 4.5), fill("accent")], pop(18, (48, 38), dur=12, peak=130))])
    return c


def survachka():
    """1 януари: сурвачка — златна дренова пръчка се извива в сърце, накичват я червени мъниста и
    бели пуканки, а дръжката се увива с кръстати бодове; накрая се полюшва. 1,2 s."""
    c = Comp("survachka", 96, 96, 72)
    rig = c.rig(Comp.ks(p=(48, 90), a=(48, 90), rot=anim((44, 0, "soft"), (52, 5, "soft"), (60, -3, "soft"), (66, 1.5), (72, 0))))
    stem = path([(48, 90), (48, 56)])
    heart = path([(48, 56), (30, 52, 16, 38, 24, 24), (30, 13, 43, 14, 48, 26), (53, 14, 66, 13, 72, 24), (80, 38, 66, 52, 48, 56)])
    bar = path([(33, 40), (63, 40)])
    # Пръчката расте отдолу: дръжката, после сърцето, накрая напречната клонка.
    c.layer("accent", [group("stem", [stem, trim(anim((0, 0, "out"), (10, 100))), stroke("accent", 4)]),
                       group("heart", [heart, trim(anim((8, 0, "out"), (28, 100))), stroke("accent", 4)]),
                       group("bar", [bar, trim(anim((20, 0, "out"), (30, 100))), stroke("accent", 4)])], parent=rig)
    wrap = []
    for i, y in enumerate((65, 74, 83)):
        wrap.append(group("w%d" % i, cross(48, y, 3) + [stroke("ink", 2.4)], pop(22 + 3 * i, (48, y), dur=10, peak=130)))
    c.layer("ink", wrap, parent=rig)
    beads = [(24, 25), (72, 25), (48, 40), (36, 49), (60, 49)]
    pops = [(18, 36), (78, 36), (48, 22), (40, 40), (56, 40)]
    c.layer("muted", [group("e%d" % i, [ellipse(x, y, 8), stroke("muted", 1.8, 55)], pop(30 + 3 * i, (x, y), dur=10, peak=125))
                      for i, (x, y) in enumerate(pops)], parent=rig)
    c.layer("white", [group("p%d" % i, [ellipse(x, y, 8), fill("white")], pop(30 + 3 * i, (x, y), dur=10, peak=125))
                      for i, (x, y) in enumerate(pops)], parent=rig)
    c.layer("red", [group("b%d" % i, [rhomb(x, y, 5, 4), fill("red")], pop(24 + 3 * i, (x, y), dur=10, peak=130))
                    for i, (x, y) in enumerate(beads)], parent=rig)
    return c


def easter_egg():
    """Великден: червено яйце изскача, леко се сплесква и се поклаща; по него се изписват златна
    шевица (зигзаг между две линии) и бели ромбчета. 1,2 s."""
    c = Comp("easter_egg", 96, 96, 72)
    rig = c.rig(Comp.ks(p=(48, 86), a=(48, 86),
                        s=anim((0, [0, 0, 100], "out"), (12, [106, 106, 100]), (18, [112, 90, 100], "out"), (26, [100, 100, 100])),
                        rot=anim((28, 0, "soft"), (38, 8, "soft"), (48, -5, "soft"), (58, 2, "soft"), (66, 0))))
    egg = path([(48, 18), (62, 18, 72, 40, 72, 56), (72, 73, 61, 86, 48, 86), (35, 86, 24, 73, 24, 56),
                (24, 40, 34, 18, 48, 18)], closed=True)
    c.layer("red", [group("egg", [egg, fill("red")])], parent=rig)
    c.layer("white", [group("shine", [ellipse(37, 38, 6, 13), fill("white", 45)], tr(p=(37, 38), a=(37, 38), rot=20))], parent=rig)
    zig = [(27, 54)] + [(27 + 4.6 * k, 50 if k % 2 else 58) for k in range(1, 10)] + [(69, 54)]
    band = [path([(27, 46), (69, 46)]), path([(26, 62), (70, 62)]), path(zig)]
    c.layer("accent", [group("band", band + [trim(anim((18, 0, "out"), (40, 100))), stroke("accent", 2.6)])], parent=rig)
    dots = [(48, 31), (40, 73), (56, 73)]
    c.layer("white", [group("r%d" % i, [rhomb(x, y, 5, 4), fill("white")], pop(34 + 4 * i, (x, y), dur=10, peak=130))
                      for i, (x, y) in enumerate(dots)], parent=rig)
    return c


def _glyph(letter, x, y):
    """Буквите А, Б, В (височина 18) с център (x, y) — пътища за конец."""
    def P(*pts):
        return path([tuple(v + (x if i % 2 == 0 else y) for i, v in enumerate(p)) for p in pts])
    if letter == "А":
        return [P((-6.5, 9), (0, -9), (6.5, 9)), P((-3.8, 3.5), (3.8, 3.5))]
    if letter == "Б":
        return [P((5.5, -9), (-5, -9), (-5, 9), (1, 9), (6, 9, 7, 6.5, 7, 4.5), (7, 2.5, 6, 0, 1, 0), (-5, 0))]
    return [P((-5, 9), (-5, -9), (0.5, -9), (4.5, -9, 5.5, -7, 5.5, -4.8), (5.5, -2.5, 4, -0.5, 0.5, -0.5), (-5, -0.5)),
            P((0.5, -0.5), (5, -0.5, 6.5, 1.8, 6.5, 4.2), (6.5, 7, 5, 9, 0.5, 9), (-5, 9))]


def letters_day():
    """24 май: книгата се разтваря и от нея изплуват буквите А, Б, В в дъга, над тях — златно
    ромбче. 1,2 s."""
    c = Comp("letters_day", 96, 96, 72)
    left = path([(48, 64), (40, 59, 28, 58, 14, 60), (14, 84), (28, 82, 40, 83, 48, 88), (48, 64)], closed=True)
    right = path([(48, 64), (56, 59, 68, 58, 82, 60), (82, 84), (68, 82, 56, 83, 48, 88), (48, 64)], closed=True)

    def page(name, shape, paint, t0):
        return group(name, [shape, paint], tr(p=(48, 74), a=(48, 74), s=anim((t0, [0, 100], "out"), (t0 + 16, [100, 100]))))
    c.layer("paper", [page("l", left, fill("paper"), 0), page("r", right, fill("paper"), 2)])
    c.layer("accent", [page("l", left, stroke("accent", 3.5), 0), page("r", right, stroke("accent", 3.5), 2)])
    rows = [((20, 67), (40, 66)), ((20, 74), (40, 73.5)), ((56, 66), (76, 67)), ((56, 73.5), (76, 74))]
    c.layer("muted", [group("l%d" % i, [path(list(ab)), trim(anim((12 + 2 * i, 0, "out"), (24 + 2 * i, 100))), stroke("muted", 2.4)])
                      for i, ab in enumerate(rows)])
    glyphs = []
    for i, (ch, x, y) in enumerate((("А", 24, 36), ("Б", 48, 27), ("В", 72, 36))):
        t0 = 14 + 6 * i
        glyphs.append(group(ch, _glyph(ch, x, y) + [stroke("ink", 3.4)],
                            tr(p=anim((t0, [48, 66], "out"), (t0 + 22, [x, y])), a=(x, y),
                               s=anim((t0, [30, 30], "out"), (t0 + 16, [108, 108]), (t0 + 22, [100, 100])),
                               o=anim((t0, 0, "lin"), (t0 + 6, 100)))))
    c.layer("ink", glyphs)
    c.layer("accent", [group("star", [rhomb(48, 9, 4.5, 3.6), fill("accent")], pop(46, (48, 9), dur=12, peak=135)),
                       group("s1", cross(32, 14, 2.6) + [stroke("accent", 2)], pop(50, (32, 14), dur=10)),
                       group("s2", cross(64, 14, 2.6) + [stroke("accent", 2)], pop(53, (64, 14), dur=10))])
    return c


def christmas_star():
    """Коледа: осмолъчна звезда от шевицата (два квадрата) се завърта и разгръща, в средата
    грейва ромб, около нея проблясват лъчи и малки бодове; накрая свети тихо. 1,2 s."""
    c = Comp("christmas_star", 96, 96, 72)
    cx, cy = 48, 48
    c.layer("accent", [group("glow", [ellipse(cx, cy, 84), fill("accent", anim((0, 0, "lin"), (12, 14)))],
                             tr(p=(cx, cy), a=(cx, cy), s=anim((10, [40, 40], "out"), (34, [100, 100]))))])
    rays = []
    for k in range(8):
        a = math.radians(22.5 + 45 * k)
        rays.append(path([(cx + 32 * math.cos(a), cy + 32 * math.sin(a)), (cx + 40 * math.cos(a), cy + 40 * math.sin(a))]))
    c.layer("accent", [group("rays", rays + [stroke("accent", 2.6, anim((22, 0, "lin"), (28, 100), (52, 100, "soft"), (66, 55)))],
                             tr(p=(cx, cy), a=(cx, cy), s=anim((22, [70, 70], "out"), (34, [100, 100]))))])
    pts = []
    for k in range(16):
        a = math.radians(-90 + 22.5 * k)
        rad = 29 if k % 2 == 0 else 29 * 0.765
        pts.append((cx + rad * math.cos(a), cy + rad * math.sin(a)))
    star = path(pts + [pts[0]], closed=True)
    spin = tr(p=(cx, cy), a=(cx, cy), s=anim((0, [0, 0], "out"), (20, [112, 112]), (30, [100, 100])),
              rot=anim((0, -135, "out"), (30, 0)))
    c.layer("accent", [group("star", [star, fill("accent")], spin)])
    inner = path([(cx, cy - 15), (cx + 15, cy), (cx, cy + 15), (cx - 15, cy), (cx, cy - 15)], closed=True)
    c.layer("paper", [group("inner", [inner, fill("paper")], pop(16, (cx, cy), dur=12, peak=115))])
    c.layer("ink", [group("heart", [rhomb(cx, cy, 8, 8), fill("ink")], pop(22, (cx, cy), dur=12, peak=130))] +
            [group("x%d" % i, cross(x, y, 2.8) + [stroke("ink", 2)], pop(34 + 4 * i, (x, y), dur=10, peak=140))
             for i, (x, y) in enumerate(((14, 16), (82, 78), (84, 18)))])
    return c


def _reading_lamp(name, on):
    """Лампата за четене над разтворена книга: шнурчето се дръпва, абажурът кимва, крушката и
    снопът светлина се включват ([on]) или изключват. Шевица от ромбчета по абажура. 0,9 s."""
    c = Comp(name, 96, 96, 54)
    lit = anim((10, 0, "out"), (20, 100)) if on else anim((10, 100, "in"), (22, 0))
    cone_o = anim((12, 0, "out"), (26, 100)) if on else anim((8, 100, "in"), (22, 0))
    c.layer("muted", [group("desk", [path([(6, 89), (90, 89)]), stroke("muted", 2.5, 50)])])
    # Снопът светлина — под всичко (вижда се върху книгата).
    beam = path([(36, 45), (60, 30), (94, 84), (40, 84), (36, 45)], closed=True)
    c.layer("accent", [group("beam", [beam, fill("accent", 22)], tr(o=cone_o))])
    book = path([(38, 77), (46, 74, 54, 75, 61, 78), (68, 75, 76, 74, 84, 77), (84, 85), (76, 83, 68, 84, 61, 87),
                 (54, 84, 46, 83, 38, 85), (38, 77)], closed=True)
    c.layer("paper", [group("book", [book, fill("paper")])])
    c.layer("accent", [group("book", [book, stroke("accent", 2.4)])])
    c.layer("muted", [group("lines", [path([(43, 79), (55, 80)]), path([(67, 80), (79, 79)]), stroke("muted", 1.8, 80)])])
    arm = [path([(18, 86), (14, 56)]), path([(14, 56), (40, 28)])]
    c.layer("ink", [group("base", [ellipse(18, 86, 22, 7), fill("ink")]), group("arm", arm + [stroke("ink", 3.4)])])
    c.layer("accent", [group("joint", [ellipse(14, 56, 6), fill("accent")])])
    # Абажурът: в собствени координати (отворът надолу), завъртян към книгата; кимва при дръпването.
    hinge = c.rig(Comp.ks(p=(42, 28), a=(0, 0), rot=anim((0, -32, "std"), (8, -40, "soft"), (18, -27, "soft"), (28, -32))))
    shade = path([(-5, -8), (5, -8), (15, 11), (-15, 11), (-5, -8)], closed=True)
    c.layer("muted", [group("bulb", [ellipse(0, 12, 10, 7), fill("muted")])], parent=hinge)
    c.layer("accent", [group("glow", [ellipse(0, 13, 26, 20), fill("accent", 30)], tr(o=lit)),
                       group("bulb", [ellipse(0, 12, 10, 7), fill("accent")], tr(o=lit))], parent=hinge)
    c.layer("ink", [group("shade", [shade, fill("ink")]),
                    group("chain", [path([(10, 6), (12, 20)]), stroke("ink", 1.4)],
                          tr(p=(10, 6), a=(10, 6), s=anim((0, [100, 100], "out"), (5, [100, 125]), (12, [100, 100]))))], parent=hinge)
    c.layer("accent", [group("rim", [path([(-15, 11), (15, 11)]), stroke("accent", 2.6)]),
                       group("motif", [rhomb(-6, 3, 2.8, 2.2), rhomb(0, 3, 2.8, 2.2), rhomb(6, 3, 2.8, 2.2), fill("accent")]),
                       group("bead", [ellipse(12, 21, 4.5), fill("accent")],
                             tr(p=anim((0, [0, 0], "out"), (5, [0.6, 3]), (12, [0, 0])), a=(0, 0)))], parent=hinge)
    return c


def reading_lamp_on():
    return _reading_lamp("reading_lamp_on", True)


def reading_lamp_off():
    return _reading_lamp("reading_lamp_off", False)


ANIMATIONS = [
    ("feedback", success_check),
    ("notify", notification_bell),
    ("events", calendar_event),
    ("books", open_book),
    ("states", empty_search),
    ("states", empty_gallery),
    ("states", error_state),
    ("ensembles", folk_music),
    ("celebrate", milestone_confetti),
    ("holiday", survachka),
    ("holiday", martenitsa),
    ("holiday", easter_egg),
    ("holiday", letters_day),
    ("holiday", christmas_star),
    ("settings", reading_lamp_on),
    ("settings", reading_lamp_off),
]


def render(comp):
    return json.dumps(comp.to_json(), ensure_ascii=False, separators=(",", ":"), sort_keys=False) + "\n"


def main():
    check = "--check" in sys.argv[1:]
    stale = []
    for feature, fn in ANIMATIONS:
        comp = fn()
        name = "lottie_%s_%s.json" % (feature, comp.name)
        text = render(comp)
        size = len(text.encode("utf-8"))
        if size > MAX_BYTES:
            raise SystemExit("%s: %d B > %d B" % (name, size, MAX_BYTES))
        dest = os.path.join(OUT_DIR, name)
        if check:
            current = open(dest, encoding="utf-8").read() if os.path.exists(dest) else None
            if current != text:
                stale.append(name)
            continue
        os.makedirs(OUT_DIR, exist_ok=True)
        with open(dest, "w", encoding="utf-8", newline="\n") as f:
            f.write(text)
        print("%-44s %5d B  %4.2f s  %d fps" % (name, size, comp.op / FPS, FPS))
    if check:
        if stale:
            raise SystemExit("Остарели Lottie файлове (пусни python3 tools/lottie/generate_lottie.py): " + ", ".join(stale))
        print("Lottie файловете са актуални.")


if __name__ == "__main__":
    main()
