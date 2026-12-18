#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Lottie анимациите на приложението — генерирани от код (само стандартната библиотека).

Всяка анимация е собствена рисунка в народния стил на приложението: ромбчета, кръстат бод
(шевица), розетка и златни линии като в илюстрациите ill_*.xml. Няма изтеглени файлове и
чужди анимации — всичко тук е написано на ръка, затова лицензът е този на приложението.

Слоевете носят ИМЕНАТА НА РОЛИТЕ на цветовете — `accent`, `ink`, `paper`, `muted` (и `rig`
за невидимите „скелети“ без цвят). Цветовете в JSON-а са само подразбиране (светла „Яворец“):
приложението ги сменя по време на работа с цветовете на текущата палитра и тема чрез
rememberLottieDynamicProperties по KeyPath(<роля>, "**") — виж ui/components/Lottie.kt.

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


# ---- Вълна 33 „loans“: печатът „Върната“, пясъчният часовник на срока, издаването на картата ----

def return_stamp():
    """Печатът „Върната“: в мига на удара (падането и смачкването са в ReturnSeal) пръстенът
    леко „избива“, вълничка мастило се разлива навън, вътрешният тичащ бод попива, а по ъглите
    пръскат капки мастило — няколко остават. Кадърът в покой е печатът: двата пръстена и капките.
    Цялото е в една роля (accent) — приложението го рисува в цвета на печата. 0,9 s."""
    c = Comp("return_stamp", 100, 100, 54)
    cx = cy = 50
    # Вълничката от удара — разширява се и изчезва (в покоя я няма).
    c.layer("accent", [group("ripple", [ellipse(cx, cy, 97), stroke("accent", 1.6)],
                             tr(p=(cx, cy), a=(cx, cy), s=anim((0, [100, 100], "out"), (20, [122, 122])),
                                o=anim((0, 55, "lin"), (20, 0))))])
    # Вътрешният пръстен — тичащ бод (3/3, 1,2 dp, както StitchSpec.Running): мастилото попива.
    c.layer("accent", [group("inner", [ellipse(cx, cy, 84), stroke("accent", 1.2, anim((0, 35, "out"), (24, 85)), dash=(3, 3))])])
    # Външният пръстен — „избива“ при удара и се връща.
    c.layer("accent", [group("ring", [ellipse(cx, cy, 97.4), stroke("accent", 2.6)],
                             tr(p=(cx, cy), a=(cx, cy), s=anim((0, [100, 100], "out"), (4, [104, 104]), (16, [100, 100]))))])
    # Капките: тръгват от ръба на пръстена и спират по ъглите (в квадрата на печата).
    drops = [(-40, 57, 5.2, 4.6), (-53, 60, 2.6, 2.6), (34, 58, 2.4, 2.4), (136, 56, 4.4, 3.8),
             (148, 61, 2.2, 2.2), (222, 59, 3.4, 3.0), (-28, 53, 7, 2.2), (214, 54, 6.5, 2.0)]
    items = []
    for i, (deg, rad, w, h) in enumerate(drops):
        a = math.radians(deg)
        x0, y0 = cx + 49 * math.cos(a), cy + 49 * math.sin(a)
        x1, y1 = cx + rad * math.cos(a), cy + rad * math.sin(a)
        t0 = 1 + (i % 4)
        items.append(group("d%d" % i, [ellipse(0, 0, w, h), fill("accent")],
                           tr(p=anim((t0, [x0, y0], "out"), (t0 + 12, [x1, y1])), rot=deg,
                              s=anim((t0, [0, 0], "out"), (t0 + 7, [125, 125]), (t0 + 14, [100, 100])),
                              o=anim((t0, 0, "lin"), (t0 + 2, 100)))))
    c.layer("accent", items)
    return c


def _hourglass_body(c, parent=None):
    """Рамката и стъклото на пясъчния часовник (60 × 80): дъските с ромбче и колоните — конецът
    (ink), стъклото — бледо (muted) върху хартията."""
    glass = path([(16, 12), (16, 26, 28, 32, 28, 40), (28, 48, 16, 54, 16, 68), (44, 68),
                  (44, 54, 32, 48, 32, 40), (32, 32, 44, 26, 44, 12), (16, 12)], closed=True)
    c.layer("paper", [group("glass", [glass, fill("paper", 70)])], parent=parent)
    c.layer("muted", [group("glass", [glass, stroke("muted", 2)])], parent=parent)
    c.layer("ink", [group("posts", [path([(10, 10), (10, 70)]), path([(50, 10), (50, 70)]), stroke("ink", 3)]),
                    group("bars", [rect(30, 8, 50, 7, 2.5), rect(30, 72, 50, 7, 2.5), fill("ink")])], parent=parent)
    c.layer("accent", [group("marks", [rhomb(30, 8, 2.4, 3.6), rhomb(30, 72, 2.4, 3.6), fill("accent")])], parent=parent)


def _sand_stream(t_on, t_off, end_y=66, flow=1):
    """Тънката струйка пясък от шийката надолу: тичащ пунктир, който „тече“ (отместването)."""
    s = {"ty": "st", "c": static(rgba("accent")), "o": anim((t_on, 0, "lin"), (t_on + 3, 100), (t_off - 4, 100, "lin"), (t_off, 0)),
         "w": static(1.6), "lc": 2, "lj": 2,
         "d": [{"n": "d", "nm": "dash", "v": static(2.5)}, {"n": "g", "nm": "gap", "v": static(2.5)},
               {"n": "o", "nm": "offset", "v": anim((t_on, 0, "lin"), (t_off, -40 * flow))}]}
    return group("stream", [path([(30, 41), (30, end_y)]), s])


def hourglass_running():
    """Срокът наближава (≤ 3 дни): пясъкът в горната половина се смалява към шийката, тънка
    струйка тече и купчинката долу расте. Спира с малко пясък горе. 1,2 s."""
    c = Comp("hourglass_running", 60, 80, 72)
    _hourglass_body(c)
    top = path([(19, 24), (41, 24), (31, 39), (29, 39), (19, 24)], closed=True)
    pile = path([(17, 67), (43, 67), (38, 62, 34, 55, 30, 55), (26, 55, 22, 62, 17, 67)], closed=True)
    c.layer("accent", [
        group("top", [top, fill("accent")], tr(p=(30, 39), a=(30, 39), s=anim((4, [100, 100], "soft"), (66, [42, 42])))),
        group("pile", [pile, fill("accent")], tr(p=(30, 67), a=(30, 67), s=anim((4, [62, 30], "soft"), (66, [100, 100])))),
        _sand_stream(4, 66),
    ])
    return c


def hourglass_overdue():
    """Срокът изтече: часовникът (пясъкът долу) се обръща, полюшва се и леко трепва — пясъкът
    отново е горе, а струйката тръгва. Спира изправен, без струйка. 1,4 s."""
    # Квадратно платно (90 × 90, часовникът 60 × 80 в средата): обърнат по диагонала, не се реже.
    c = Comp("hourglass_overdue", 90, 90, 84)
    rot = anim((6, 0, "std"), (30, 192, "std"), (38, 176), (44, 184), (50, 177), (56, 182), (62, 179), (68, 180))
    rig = c.rig(Comp.ks(p=(45, 45), a=(30, 40), rot=rot))
    _hourglass_body(c, parent=rig)
    # До обръщането — пясъкът долу; после (в координатите на часовника — долу, т.е. горе на екрана) — горе.
    full = path([(17, 67), (43, 67), (40, 54), (20, 54), (17, 67)], closed=True)
    top = path([(19, 56), (41, 56), (31, 41), (29, 41), (19, 56)], closed=True)
    c.layer("accent", [
        group("before", [full, fill("accent", anim((0, 100, "lin"), (28, 100, "lin"), (30, 0)))]),
        group("after", [top, fill("accent", anim((0, 0, "lin"), (28, 0, "lin"), (30, 100)))],
              tr(p=(30, 41), a=(30, 41), s=anim((50, [100, 100], "soft"), (80, [90, 90])))),
        # Струйката — в координатите на часовника нагоре от шийката (на екрана — надолу).
        group("stream", [path([(30, 39), (30, 14)]), {
            "ty": "st", "c": static(rgba("accent")), "o": anim((48, 0, "lin"), (52, 100), (74, 100, "lin"), (80, 0)),
            "w": static(1.6), "lc": 2, "lj": 2,
            "d": [{"n": "d", "nm": "dash", "v": static(2.5)}, {"n": "g", "nm": "gap", "v": static(2.5)},
                  {"n": "o", "nm": "offset", "v": anim((48, 0, "lin"), (80, -20))}]}]),
    ], parent=rig)
    return c


def card_issue():
    """Читателската карта се „издава“: от чекмеджето на каталога (рамката с медна табелка и
    дръжката) излиза картата, чекмеджето слиза, картата застава в цял ръст и логото на
    читалището се отпечатва горе вляво (вълничка мастило и ромбчета). 254 × 160 — пропорциите
    на истинската карта. 1,5 s."""
    c = Comp("card_issue", 254, 160, 90)
    card_rig = c.rig(Comp.ks(p=anim((0, [127, 150, 0], "std"), (34, [127, 70, 0], "std"), (54, [127, 80, 0])), a=(127, 80),
                             s=anim((0, [62, 62, 100], "lin"), (30, [62, 62, 100], "std"), (54, [100, 100, 100]))))
    body = rect(127, 80, 254, 160, 17)
    c.layer("ink", [group("card", [body, fill("ink")])], parent=card_rig)
    c.layer("accent", [
        group("edge", [rect(127, 80, 246, 152, 14), stroke("accent", 1.2, 55)]),
        group("shevitsa", [rhomb(200 + 13 * i, 26, 3.4, 3.4) for i in range(3)] + [fill("accent", 55)]),
        # Редът над името на читалището и номерът на читателя — изписват се заедно.
        group("lines", [path([(60, 28), (128, 28)]), path([(20, 112), (104, 112)]), trim(anim((54, 0, "out"), (74, 100))),
                        stroke("accent", 2.6, 85)]),
        group("org", [path([(60, 42), (162, 42)]), trim(anim((56, 0, "out"), (72, 100))), stroke("accent", 4.5)]),
    ], parent=card_rig)
    # Баркодът — два пунктира с височината на чертите (тънки и дебели), без отделен път за всяка черта.
    bars = path([(26, 138), (228, 138)])
    c.layer("paper", [
        group("name", [path([(20, 96), (142, 96)]), trim(anim((58, 0, "out"), (74, 100))), stroke("paper", 6)]),
        group("strip", [rect(127, 138, 222, 28, 5), fill("paper")]),
    ], parent=card_rig)
    thin, thick = stroke("ink", 18, dash=(1.4, 4.2)), stroke("ink", 18, dash=(3, 13.8))
    thin["lc"] = thick["lc"] = 1  # прав край: всяка черта е тясна ивица, не кръгче
    c.layer("ink", [group("thin", [bars, thin]), group("thick", [bars, thick])], parent=card_rig)
    # Чекмеджето — над картата (тя излиза от него), после слиза и изчезва.
    drawer_rig = c.rig(Comp.ks(p=anim((32, [0, 0, 0], "in"), (52, [0, 76, 0]))))
    drawer = lambda: Comp.ks(o=anim((36, 100, "lin"), (50, 0)))
    front = rect(127, 128, 214, 64, 7)
    c.layer("paper", [group("front", [front, fill("paper")])], drawer(), parent=drawer_rig)
    c.layer("accent", [
        group("frame", [front, stroke("accent", 3)]),
        group("holder", [rect(127, 120, 64, 20, 3), stroke("accent", 2.4)]),
        group("pull", [path([(112, 140), (112, 146, 142, 146, 142, 140)]), stroke("accent", 3.2)]),
        group("corners", [rhomb(44, 128, 5, 4), rhomb(210, 128, 5, 4), fill("accent")]),
    ], drawer(), parent=drawer_rig)
    # Логото — отпечатва се горе вляво (където е емблемата на истинската карта).
    ex, ey = 30, 30
    c.layer("accent", [group("splash", [ellipse(ex, ey, 30), stroke("accent", 2)],
                             tr(p=(ex, ey), a=(ex, ey), s=anim((66, [100, 100], "out"), (82, [175, 175])),
                                o=anim((65, 0, "lin"), (66, 70, "lin"), (82, 0))))])
    # Печатът с логото пада от високо, „удря“ (смачква се) и застава.
    # Прозрачността на rig не се наследява — затова е на всеки слой на печата.
    shown = lambda: Comp.ks(o=anim((57, 0, "lin"), (62, 100)))
    stamp = c.rig(Comp.ks(p=(ex, ey), a=(ex, ey), rot=anim((58, -18, "std"), (66, 0)),
                          s=anim((58, [190, 190, 100], "in"), (66, [92, 92, 100], "out"), (72, [104, 104, 100]), (78, [100, 100, 100]))))
    c.layer("paper", [group("disc", [ellipse(ex, ey, 30), fill("paper")])], shown(), parent=stamp)
    c.layer("accent", [group("ring", [ellipse(ex, ey, 30), stroke("accent", 2.2), ellipse(ex, ey, 22), stroke("accent", 1, 70)]),
                       group("core", [rhomb(ex, ey, 2.4, 2.4), fill("accent")])], shown(), parent=stamp)
    petals = [rhomb(ex, ey - 5.8, 4.4, 2.8), rhomb(ex, ey + 5.8, 4.4, 2.8), rhomb(ex - 5.8, ey, 2.8, 4.4), rhomb(ex + 5.8, ey, 2.8, 4.4)]
    c.layer("ink", [group("rosette", petals + [fill("ink")])], shown(), parent=stamp)
    # Ромбчетата от удара — разлитат се и угасват.
    sparks = [rhomb(ex + 20 * math.cos(math.radians(d)), ey + 20 * math.sin(math.radians(d)), 3, 2.2) for d in (-60, 20, 100, 200)]
    c.layer("ink", [group("sparks", sparks + [fill("ink")],
                          tr(p=(ex, ey), a=(ex, ey), s=anim((66, [70, 70], "out"), (82, [130, 130])),
                             o=anim((66, 0, "lin"), (69, 100), (76, 100, "lin"), (86, 0))))])
    return c


ANIMATIONS = [
    ("feedback", success_check),
    ("notify", notification_bell),
    ("events", calendar_event),
    ("books", open_book),
    ("states", empty_search),
    ("states", empty_gallery),
    ("states", error_state),
    ("ensembles", folk_music),
    ("loans", return_stamp),
    ("loans", hourglass_running),
    ("loans", hourglass_overdue),
    ("loans", card_issue),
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
