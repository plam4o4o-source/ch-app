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
import re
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
    # Зеленото на знамето (3 март) — и стъблата и листата на сезонните сцени (Lottie.kt, FlagGreen).
    "green": (0x00, 0x96, 0x6E),
    # Слънчогледът (лятната сцена): жълтите листенца и слънцето, кафявата среда — във всяка палитра (Lottie.kt).
    "yellow": (0xE8, 0xA3, 0x00),
    "brown": (0x6B, 0x42, 0x26),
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
        self.markers = []

    def marker(self, name, frame):
        """Именуван кадър (composition.getMarker(name) в приложението) — напр. докъде е бродирано."""
        self.markers.append({"tm": frame, "cm": name, "dr": 0})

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
                "ddd": 0, "assets": [], "layers": list(reversed(self.layers)), "markers": self.markers}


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


# ---- Вълна 33 · марката: яворовото листо, гайда и тъпан, совата библиотекар ----

def _maple_outline(cx, cy, k=1.0):
    """Яворово листо (пет дяла със зъбци) около (cx, cy) — правите линии на шевицата, без
    криви. k — мащаб. Връща (пътя, върховете на дяловете) — жилките отиват към върховете."""
    # (ъгъл в градуси, радиус) — по часовника от горния дял; 90° е дръжката (надолу).
    lobes = [(-90, 33), (-33, 30), (24, 22)]
    pts, tips = [], []

    def at(deg, rad):
        a = math.radians(deg)
        return (cx + rad * k * math.cos(a), cy + rad * k * math.sin(a))

    # Дясната половина: върхът горе → зъбец → вдлъбнатина → зъбец → … → дръжката.
    right = [(-90, 33), (-79, 23), (-62, 13), (-46, 23), (-33, 30), (-20, 21), (-3, 13), (11, 17), (24, 22), (40, 14), (62, 9)]
    for deg, rad in right:
        pts.append(at(deg, rad))
    pts.append(at(90, 6))
    for deg, rad in reversed(right[1:]):
        pts.append(at(180 - deg, rad))
    pts.append(pts[0])
    for deg, rad in lobes:
        tips.append(at(deg, rad * 0.78))
        if deg != -90:
            tips.append(at(180 - deg, rad * 0.78))
    return path(pts, closed=True), tips


def maple_leaf():
    """Яворовото листо — селото носи името на явора: листо пада отгоре, полюшва се и се
    завърта, а когато легне, в средата му се избродира ромбче. Малък знак на марката: едно
    кратко падане и покой. 1,2 s."""
    c = Comp("maple_leaf", 96, 96, 72)
    cx, cy = 48, 44
    c.layer("accent", [group("halo", [ellipse(cx, 50, 80, 72), fill("accent", 12)],
                             tr(p=(cx, 50), a=(cx, 50), s=anim((40, [70, 70], "out"), (64, [100, 100])),
                                o=anim((40, 0, "lin"), (52, 100))))])
    rig = c.rig(Comp.ks(
        p=anim((0, [36, -6, 0], "soft"), (16, [60, 14, 0], "soft"), (32, [38, 30, 0], "soft"), (48, [52, 42, 0], "out"),
               (60, [cx, cy, 0])),
        a=(cx, cy),
        rot=anim((0, -150, "soft"), (16, -40, "soft"), (32, 30, "soft"), (48, -10, "out"), (60, 0)),
        s=anim((0, [70, 70], "out"), (48, [100, 100]), (54, [106, 94], "soft"), (62, [100, 100])),
        o=anim((0, 0, "lin"), (8, 100))))
    outline, tips = _maple_outline(cx, cy)
    c.layer("accent", [group("leaf", [outline, fill("accent", 30)])], parent=rig)
    c.layer("accent", [group("edge", [outline, stroke("accent", 3)])], parent=rig)
    veins = [path([(cx, cy + 6), t]) for t in tips] + [path([(cx, cy + 6), (cx + 2, cy + 30)])]
    c.layer("ink", [group("veins", veins + [stroke("ink", 2.5)])], parent=rig)
    c.layer("ink", [group("stitch", [rhomb(cx, cy + 3, 6, 4.8), fill("ink")], pop(52, (cx, cy + 3), dur=12, peak=130))],
            parent=rig)
    return c


def _note(name, x, y, t0, rise=12):
    """Нота (осминка), която изплува нагоре и се успокоява — като в хорото."""
    items = [group("head", [ellipse(x, y, 9, 7), fill("accent")], tr(p=(x, y), a=(x, y), rot=-20)),
             group("stem", [path([(x + 4, y - 1), (x + 4, y - 18)]), stroke("accent", 2.5)]),
             group("flag", [path([(x + 4, y - 18), (x + 10, y - 15, x + 13, y - 10, x + 11, y - 6)]), stroke("accent", 2.5)])]
    return group(name, items, tr(p=anim((t0, [x, y + rise], "out"), (t0 + 28, [x, y])), a=(x, y),
                                 rot=anim((t0, -8, "soft"), (t0 + 14, 6, "soft"), (t0 + 28, 0)),
                                 o=anim((t0, 0, "lin"), (t0 + 10, 100))))


def bagpipe():
    """Гайда: мехът се надува на два дъха (въздухът минава по духалото), ручилото леко
    трепва и от него излитат ноти. Същият овал и мащаб като хорото. 1,5 s."""
    c = Comp("bagpipe", 160, 120, 90)
    halo(c, 80, 60, 132, 100)
    bx, by = 76, 68
    # Ручилото (дългата свирка над рамото): от меха нагоре вдясно, с камбанка накрая.
    drone_tr = lambda: tr(p=(98, 58), a=(98, 58), rot=anim((30, 0, "soft"), (36, 3, "soft"), (42, -2, "soft"), (48, 1, "soft"), (54, 0)))
    c.layer("accent", [group("drone", [path([(98, 58), (126, 22)]), stroke("accent", 5)], drone_tr())])
    c.layer("ink", [group("drone", [path([(105, 49), (110, 53)]), path([(114, 38), (119, 42)]),
                                    rhomb(128, 19, 6, 5), stroke("ink", 2.5)], drone_tr())])
    # Духалото: от устата (горе вляво) до меха; въздухът — две ромбчета, които се спускат по него.
    c.layer("ink", [group("blow", [path([(40, 26), (60, 52)]), stroke("ink", 4)]),
                    group("mouth", [rhomb(39, 24, 5, 4), fill("ink")])])
    puffs = []
    for i, t0 in enumerate((0, 26)):
        puffs.append(group("air%d" % i, [rhomb(0, 0, 3.5, 3), fill("accent")],
                           tr(p=anim((t0, [42, 29], "in"), (t0 + 12, [58, 50])),
                              o=anim((t0, 0, "lin"), (t0 + 3, 100), (t0 + 10, 100, "lin"), (t0 + 13, 0)))))
    c.layer("accent", puffs)
    # Гайдуницата (свирката с дупките): надолу от меха.
    c.layer("accent", [group("chanter", [path([(62, 80), (54, 108)]), stroke("accent", 5.5)])])
    # Мехът: надува се на два пъти и леко „сяда“.
    bag_s = anim((0, [74, 70], "out"), (14, [96, 94], "soft"), (22, [92, 89], "out"), (38, [106, 104], "soft"), (50, [100, 100]))
    bag = lambda items: group("bag", items, tr(p=(bx, by), a=(bx, by), rot=-14, s=bag_s))
    c.layer("accent", [bag([ellipse(bx, by, 60, 40), stroke("accent", 3.5), fill("accent", 30)])])
    c.layer("ink", [bag([rhomb(bx - 14, by, 5, 4), rhomb(bx, by, 6, 5), rhomb(bx + 14, by, 5, 4), fill("ink")]),
                    bag(cross(bx - 7, by + 11, 2.5) + cross(bx + 7, by + 11, 2.5) + cross(bx - 7, by - 11, 2.5)
                        + cross(bx + 7, by - 11, 2.5) + [stroke("ink", 2)])])
    c.layer("ink", [group("holes", [ellipse(59.6, 88.4, 3.5), ellipse(57.9, 94.4, 3.5), ellipse(56.2, 100.4, 3.5), fill("ink")])])
    c.layer("accent", [_note("n1", 132, 44, 36), _note("n2", 28, 62, 52)])
    return c


def drum():
    """Тъпан: кукудата се засилва и удря два пъти — кожата трепва, отстрани трептят дъги и
    отскачат ромбчета; накрая палката спира малко над тъпана. Опънът е зигзаг като на шевица. 1,5 s."""
    c = Comp("drum", 160, 120, 90)
    halo(c, 80, 60, 132, 100)
    hits = (18, 46)
    # Тъпанът трепва при всеки удар (пружинира от долния ръб).
    squash = anim((0, [100, 100]), (hits[0], [100, 100], "out"), (hits[0] + 4, [103, 95], "soft"), (hits[0] + 12, [100, 100]),
                  (hits[1], [100, 100], "out"), (hits[1] + 4, [103, 95], "soft"), (hits[1] + 12, [100, 100]))
    rig = c.rig(Comp.ks(p=(76, 100), a=(76, 100), s=squash))
    body = path([(38, 52), (38, 90), (38, 104, 114, 104, 114, 90), (114, 52)])
    c.layer("accent", [group("body", [path([(38, 52), (38, 90), (38, 104, 114, 104, 114, 90), (114, 52), (38, 52)], closed=True),
                                      fill("accent", 30)])], parent=rig)
    c.layer("accent", [group("side", [body, stroke("accent", 3.5)]),
                       group("rim", [path([(38, 86), (38, 98, 114, 98, 114, 86)]), stroke("accent", 3)])], parent=rig)
    zig = [(42, 60)]
    for i in range(1, 9):
        zig.append((42 + i * 8.5, 86 if i % 2 else 60))
    c.layer("ink", [group("rope", [path(zig), trim(anim((0, 0, "out"), (16, 100))), stroke("ink", 2.5)])], parent=rig)
    c.layer("paper", [group("head", [ellipse(76, 52, 76, 22), fill("paper")])], parent=rig)
    c.layer("accent", [group("head", [ellipse(76, 52, 76, 22), stroke("accent", 3.5)]),
                       group("skin", [ellipse(76, 52, 56, 13), stroke("accent", 2, 50)])], parent=rig)
    # Дъгите на звука — отляво, при всеки удар.
    def boom(t0, peak):
        return anim((0, 0, "lin"), (t0, 0, "lin"), (t0 + 2, peak), (t0 + 14, 0))
    for i, t0 in enumerate(hits):
        pk = 100 if i == 0 else 80
        c.layer("accent", [group("b%d" % i, [path([(28, 50), (20, 60, 20, 76, 28, 86)]), path([(19, 44), (8, 58, 8, 78, 19, 92)]),
                                             stroke("accent", 3.5, boom(t0, pk))],
                                 tr(p=(28, 68), a=(28, 68), s=anim((t0, [80, 80], "out"), (t0 + 14, [110, 110]))))])
    # Искрите при удара: три ромбчета отскачат от кожата и гаснат.
    sparks = []
    for i, t0 in enumerate(hits):
        for j, (dx, dy) in enumerate([(-12, -12), (2, -18), (14, -10)]):
            sparks.append(group("s%d%d" % (i, j), [rhomb(0, 0, 3.5, 2.8), fill("ink")],
                                tr(p=anim((t0, [92, 44], "out"), (t0 + 12, [92 + dx, 44 + dy])),
                                   o=anim((0, 0, "lin"), (t0, 0, "lin"), (t0 + 1, 100), (t0 + 6, 100, "lin"), (t0 + 13, 0)))))
    c.layer("ink", sparks)
    # Кукудата: дръжка от горе вдясно и топка, която докосва кожата при 0°; в покой — вдигната.
    pivot = (140, 12)
    swing = anim((0, 18, "soft"), (10, 34, "in"), (hits[0], 0, "out"), (hits[0] + 8, 14, "soft"), (hits[0] + 18, 32, "in"),
                 (hits[1], 0, "out"), (hits[1] + 10, 14, "soft"), (hits[1] + 24, 18))
    stick_tr = lambda: tr(p=pivot, a=pivot, rot=swing)
    c.layer("accent", [group("handle", [path([pivot, (100, 38)]), stroke("accent", 4.5)], stick_tr())])
    c.layer("ink", [group("ball", [ellipse(96, 40, 15), fill("ink")], stick_tr()),
                    group("grip", [rhomb(141, 11, 5, 4), fill("ink")], stick_tr())])
    return c


def library_owl():
    """Совата библиотекар: седи на затворена книга, примигва и върти глава наляво и надясно
    (очите — ромбчета от бод в кръгли очила), гърдите — кръстат бод. Талисманът на
    библиотеката за празните ѝ списъци. 1,5 s."""
    c = Comp("library_owl", 160, 120, 90)
    halo(c, 80, 62, 112, 96)
    appear = Comp.ks(p=(80, 108), a=(80, 108), s=anim((0, [84, 84], "out"), (14, [103, 103]), (22, [100, 100])),
                     o=anim((0, 0, "lin"), (6, 100)))
    rig = c.rig(appear)
    # Книгата под нея.
    c.layer("paper", [group("book", [rect(80, 106, 66, 11, 2), fill("paper")])], parent=rig)
    c.layer("accent", [group("book", [rect(80, 106, 66, 11, 2), stroke("accent", 3)]),
                       group("pages", [path([(52, 106), (108, 106)]), stroke("accent", 1.5, 60)])], parent=rig)
    c.layer("ink", [group("ribbon", [path([(100, 111), (100, 118), (103, 115), (106, 118), (106, 111)]), fill("ink")])],
            parent=rig)
    # Тялото: овал с крила-дъги и кръстат бод на гърдите.
    c.layer("accent", [group("body", [ellipse(80, 78, 50, 52), fill("accent", 30), stroke("accent", 3)]),
                       group("wings", [path([(58, 66), (50, 80, 54, 92, 64, 98)]), path([(102, 66), (110, 80, 106, 92, 96, 98)]),
                                       stroke("accent", 3)])], parent=rig)
    chest = []
    for x, y in [(73, 74), (87, 74), (80, 82), (73, 90), (87, 90)]:
        chest += cross(x, y, 2.6)
    c.layer("ink", [group("chest", chest + [stroke("ink", 2)]),
                    group("feet", [path([(72, 99), (72, 103)]), path([(76, 99), (76, 103)]), path([(84, 99), (84, 103)]),
                                   path([(88, 99), (88, 103)]), stroke("ink", 2.5)])], parent=rig)
    # Главата: обръща се наляво, после надясно и пак напред.
    turn = Comp.ks(p=anim((18, [80, 58, 0], "soft"), (28, [76, 58, 0], "soft"), (44, [76, 58, 0], "soft"), (56, [84, 58, 0], "soft"),
                          (70, [84, 58, 0], "soft"), (80, [80, 58, 0])),
                   a=(80, 58), rot=anim((18, 0, "soft"), (28, -9, "soft"), (44, -9, "soft"), (56, 8, "soft"), (70, 8, "soft"), (80, 0)))
    head = c.rig(turn)
    c.layers[-1]["parent"] = rig  # главата се появява заедно с тялото
    shape = path([(58, 26), (67, 33), (93, 33), (102, 26), (104, 44), (104, 56, 94, 62, 80, 62), (66, 62, 56, 56, 56, 44), (58, 26)],
                 closed=True)
    c.layer("paper", [group("head", [shape, fill("paper")])], parent=head)
    c.layer("accent", [group("head", [path([(58, 26), (67, 33), (93, 33), (102, 26), (104, 44), (104, 56, 94, 62, 80, 62),
                                            (66, 62, 56, 56, 56, 44), (58, 26)], closed=True), stroke("accent", 3)]),
                       group("glasses", [ellipse(70, 45, 17), ellipse(90, 45, 17), path([(78.5, 45), (81.5, 45)]),
                                         stroke("accent", 2.5)])], parent=head)
    # Зениците — ромбчета, които гледат натам, накъдето е главата, и примигват два пъти.
    look = anim((18, [0, 0], "soft"), (28, [-2, 0], "soft"), (44, [-2, 0], "soft"), (56, [2, 0], "soft"), (70, [2, 0], "soft"), (80, [0, 0]))
    blink = anim((0, [100, 100]), (34, [100, 100], "in"), (37, [110, 8], "out"), (41, [100, 100]),
                 (62, [100, 100], "in"), (65, [110, 8], "out"), (69, [100, 100]))
    eyes = [group("e%d" % i, [rhomb(x, 45, 5, 4), fill("ink")], tr(p=(x, 45), a=(x, 45), s=blink)) for i, x in enumerate((70, 90))]
    c.layer("ink", [group("eyes", eyes, tr(p=look)),
                    group("beak", [path([(77, 52), (83, 52), (80, 57), (77, 52)], closed=True), fill("ink")]),
                    group("tufts", [rhomb(60, 30, 3, 2.4), rhomb(100, 30, 3, 2.4), fill("ink")])], parent=head)
    return c


# ---- Вълна 33 „actions“: книгата на рафта, баркодът, пликът, снимката в проявителя ----

def book_shelf():
    """„Искам да прочета“: книга прелита по дъга и застава в празното място на рафта между
    другите (те леко се побутват), а над нея светва ромбче. За снекбара (36 dp). 1,0 s."""
    c = Comp("book_shelf", 96, 96, 60)
    shelf_y = 78
    c.layer("accent", [group("shelf", [path([(8, shelf_y + 2.5), (88, shelf_y + 2.5)]), stroke("accent", 5)]),
                       group("brackets", [path([(20, shelf_y + 5), (20, shelf_y + 12)]), path([(76, shelf_y + 5), (76, shelf_y + 12)]),
                                          stroke("accent", 3.5)])])

    def nudge(x_pivot, angle, t0=31):
        """Съседната книга се побутва при приземяването и се връща."""
        return tr(p=(x_pivot, shelf_y), a=(x_pivot, shelf_y),
                  rot=anim((t0, 0, "out"), (t0 + 5, angle, "soft"), (t0 + 14, 0)))
    # Книгите на рафта (по-бледите корици) и тънките гръбчета в цвета на фона.
    standing = [("a", 13, 27, 40, 0), ("b", 29, 40, 33, -5), ("c", 60, 73, 44, 5), ("d", 75, 85, 28, 0)]
    books, spines = [], []
    for name, x0, x1, h, angle in standing:
        cx, cy, w = (x0 + x1) / 2, shelf_y - h / 2, x1 - x0
        pivot = x1 if angle < 0 else x0
        t = nudge(pivot, angle) if angle else tr()
        books.append(group(name, [rect(cx, cy, w, h, 2), fill("muted", 70)], t))
        spines.append(group(name, [path([(x0 + 2.5, shelf_y - h + 7), (x1 - 2.5, shelf_y - h + 7)]),
                                   path([(x0 + 2.5, shelf_y - 7), (x1 - 2.5, shelf_y - 7)]), stroke("paper", 2)], t))
    c.layer("muted", books)
    c.layer("paper", spines)
    # Прелитащата книга: скелет с котва долу в средата (за „приклякането“ при кацането).
    land = (50, shelf_y)
    rig = c.rig(Comp.ks(
        p=anim((0, [88, 48, 0], "out"), (16, [70, 40, 0], "in"), (29, [50, shelf_y, 0], "lin"), (31, [50, shelf_y, 0])),
        a=land,
        rot=anim((0, 38, "std"), (27, -6, "out"), (33, 3, "soft"), (40, 0)),
        s=anim((0, [62, 62, 100], "std"), (28, [100, 100, 100], "out"), (31, [110, 90, 100], "out"), (38, [97, 103, 100], "soft"),
               (44, [100, 100, 100]))))
    appear = anim((0, 0, "lin"), (5, 100))
    c.layer("ink", [group("book", [rect(50, shelf_y - 19, 14, 38, 2), fill("ink")])], Comp.ks(o=appear), parent=rig)
    c.layer("accent", [group("bands", [path([(45, shelf_y - 31), (55, shelf_y - 31)]), path([(45, shelf_y - 7), (55, shelf_y - 7)]),
                                       stroke("accent", 2.5)]),
                       group("rhomb", [rhomb(50, shelf_y - 19, 6, 4), fill("accent")])], Comp.ks(o=appear), parent=rig)
    # Ромбче и два бода светват над новата книга.
    c.layer("accent", [group("spark", [rhomb(50, 27, 6, 4.6), fill("accent")], pop(33, (50, 27), dur=12, peak=135)),
                       group("x1", cross(37, 31, 3) + [stroke("accent", 2.5)], pop(37, (37, 31), dur=10, peak=130)),
                       group("x2", cross(63, 31, 3) + [stroke("accent", 2.5)], pop(39, (63, 31), dur=10, peak=130))])
    return c


SCAN_W, SCAN_H = 120, 90
SCAN_BOX = (16, 12, 104, 78)  # рамката на скенера: x0, y0, x1, y1
# Чертите на баркода: (x, ширина) — неравни, като истински EAN.
SCAN_BARS = [(28, 3), (33, 1.6), (37, 4), (43, 1.6), (47, 2.4), (52, 4), (58, 1.6), (62, 3), (67, 1.6), (71, 4), (77, 2.4),
             (82, 1.6), (86, 3), (91, 1.6)]


def _scan_frame(c, transform=None):
    """Рамката (ъглите) и ромбчетата в тях — обща за лъча и за успеха."""
    x0, y0, x1, y1 = SCAN_BOX
    arm = 15
    corners = [path([(x0, y0 + arm), (x0, y0), (x0 + arm, y0)]), path([(x1 - arm, y0), (x1, y0), (x1, y0 + arm)]),
               path([(x1, y1 - arm), (x1, y1), (x1 - arm, y1)]), path([(x0 + arm, y1), (x0, y1), (x0, y1 - arm)])]
    c.layer("accent", [group("corners", corners + [stroke("accent", 5)], transform)])


def _scan_bars(opacity=100):
    bars = [rect(x + w / 2, 41, w, 34) for x, w in SCAN_BARS]
    return [group("bars", bars + [fill("ink", opacity)]),
            group("digits", [path([(28, 66), (92.6, 66)]), stroke("muted", 3, 80, dash=(4, 2.6))])]


def barcode_sweep():
    """Скенерът чака: светъл лъч минава отгоре надолу през рамката с баркода (с ореол) и
    угасва долу. Повтаря се само докато скенерът се отваря; в покой (и при намалено
    движение) — рамката и баркодът без лъча. 1,2 s."""
    c = Comp("barcode_sweep", SCAN_W, SCAN_H, 72)
    _scan_frame(c)
    bars = _scan_bars(85)
    c.layer("ink", [bars[0]])
    c.layer("muted", [bars[1]])
    x0, y0, x1, y1 = SCAN_BOX
    sweep = tr(p=anim((0, [60, y0 + 6], "soft"), (68, [60, y1 - 6])), a=(60, 0),
               o=anim((0, 0, "lin"), (10, 100), (56, 100, "lin"), (70, 0)))
    c.layer("accent", [group("beam", [
        group("glow", [rect(60, -5, x1 - x0 - 10, 12, 6), fill("accent", 22)]),
        group("line", [path([(x0 + 6, 0), (x1 - 6, 0)]), stroke("accent", 3)]),
    ], sweep)])
    return c


def barcode_success():
    """Разчетено: ъглите на рамката „щракват“ навътре, рамката светва (в цвета на успеха —
    приложението подава зеленото като `accent`), чертите избледняват под отметка и в ъглите
    изскачат ромбчета. 0,8 s."""
    c = Comp("barcode_success", SCAN_W, SCAN_H, 48)
    cx, cy = 60, 45
    x0, y0, x1, y1 = SCAN_BOX
    c.layer("accent", [group("glow", [rect(cx, cy, x1 - x0, y1 - y0, 10), fill("accent", anim((4, 0, "out"), (10, 34, "soft"), (34, 14)))]),
                       group("ring", [rect(cx, cy, x1 - x0, y1 - y0, 10), stroke("accent", 2.5, anim((8, 70, "out"), (30, 0)))],
                             tr(p=(cx, cy), a=(cx, cy), s=anim((8, [100, 100], "out"), (30, [118, 124]))))])
    bars = _scan_bars(anim((6, 85, "std"), (18, 28)))
    c.layer("ink", [bars[0]])
    c.layer("muted", [bars[1]])
    _scan_frame(c, tr(p=(cx, cy), a=(cx, cy), s=anim((0, [114, 114], "in"), (7, [92, 92], "out"), (16, [102, 102], "soft"), (24, [100, 100]))))
    c.layer("accent", [group("check", [path([(44, 46), (55, 57), (77, 34)]), trim(anim((12, 0, "out"), (28, 100))), stroke("accent", 7)])])
    pts = [(x0, y0), (x1, y0), (x1, y1), (x0, y1)]
    c.layer("ink", [group("r%d" % i, [rhomb(x, y, 4.5, 3.6), fill("ink")], pop(14 + 2 * i, (x, y), dur=10, peak=140))
                    for i, (x, y) in enumerate(pts)])
    return c


def envelope_seal():
    """Изпратено: писмото влиза в плика, капакът се затваря, отгоре се „удря“ восъчен печат с
    розетка и пликът отлита нагоре вдясно по пунктирна следа — в покой е малък, на път. 1,5 s."""
    c = Comp("envelope_seal", 160, 120, 90)
    cx, cy, w, h = 80, 74, 84, 54
    left, right, top, bottom = cx - w / 2, cx + w / 2, cy - h / 2, cy + h / 2
    # Следата на полета (под плика): пунктир от долу вляво до мястото, където пликът спира.
    trail = path([(20, 108), (52, 104, 84, 90, 100, 66), (110, 51, 118, 42, 126, 37)])
    c.layer("accent", [group("trail", [trail, trim(anim((52, 0, "out"), (80, 100))), stroke("accent", 2.5, 70, dash=(4, 5))]),
                       group("puff", cross(22, 98, 3) + cross(32, 110, 2.5) + [stroke("accent", 2.2)], pop(54, (27, 104), dur=10, peak=130))])
    # Скелетът на плика: кацва (0–8), леко се снишава при печата (40–46) и отлита (52–80).
    rig = c.rig(Comp.ks(
        p=anim((0, [cx, cy + 8, 0], "out"), (8, [cx, cy, 0]), (40, [cx, cy, 0], "out"), (43, [cx, cy + 2.5, 0], "soft"), (48, [cx, cy, 0], "in"),
               (54, [cx - 3, cy + 3, 0], "std"), (80, [128, 34, 0], "soft"), (88, [126, 36, 0])),
        a=(cx, cy),
        s=anim((0, [92, 92, 100], "out"), (8, [100, 100, 100]), (52, [100, 100, 100], "std"), (80, [46, 46, 100], "soft"), (88, [50, 50, 100])),
        rot=anim((52, 0, "std"), (72, -16, "soft"), (88, -10))))
    show = anim((0, 0, "lin"), (5, 100))
    # Задният капак (отворен, сочи нагоре) — зад писмото; до кадър 29 се свива към ръба.
    back_flap = path([(left, top), (cx, top - 30), (right, top), (left, top)], closed=True)
    flap_back_tr = tr(p=(cx, top), a=(cx, top), s=anim((20, [100, 100], "in"), (29, [100, 0])))
    c.layer("paper", [group("flap", [back_flap, fill("paper")], flap_back_tr)], Comp.ks(o=anim((0, 0, "lin"), (5, 100), (29, 100, "lin"), (30, 0))), parent=rig)
    c.layer("accent", [group("flap", [back_flap, stroke("accent", 3)], flap_back_tr)],
            Comp.ks(o=anim((0, 0, "lin"), (5, 100), (29, 100, "lin"), (30, 0))), parent=rig)
    c.layer("paper", [group("back", [rect(cx, cy, w, h, 4), fill("paper")])], Comp.ks(o=show), parent=rig)
    # Писмото: влиза отгоре в джоба.
    letter_tr = tr(p=anim((2, [cx, cy - 34], "std"), (22, [cx, cy - 4])), a=(cx, cy - 12))
    c.layer("paper", [group("letter", [rect(cx, cy - 12, 64, 46, 3), fill("paper")], letter_tr)], Comp.ks(o=show), parent=rig)
    c.layer("muted", [group("letter", [rect(cx, cy - 12, 64, 46, 3), stroke("muted", 2),
                                       path([(cx - 22, cy - 26), (cx + 22, cy - 26)]), path([(cx - 22, cy - 17), (cx + 16, cy - 17)]),
                                       path([(cx - 22, cy - 8), (cx + 8, cy - 8)])], letter_tr)],
            Comp.ks(o=show), parent=rig)
    # Предният джоб (закрива долната част на писмото) и контурът на плика.
    pocket = path([(left, top + 6), (cx, cy + 6), (right, top + 6), (right, bottom), (left, bottom), (left, top + 6)], closed=True)
    c.layer("paper", [group("pocket", [pocket, fill("paper")])], Comp.ks(o=show), parent=rig)
    c.layer("accent", [group("edge", [rect(cx, cy, w, h, 4), stroke("accent", 3.5)]),
                       group("folds", [path([(left + 2, bottom - 2), (cx - 12, cy + 2)]), path([(right - 2, bottom - 2), (cx + 12, cy + 2)]),
                                       stroke("accent", 2.5, 55)]),
                       group("pocket", [path([(left, top + 6), (cx, cy + 6), (right, top + 6)]), stroke("accent", 2.5, 70)])],
            Comp.ks(o=show), parent=rig)
    # Предният капак: от ръба надолу до печата.
    front_flap = path([(left, top), (cx, cy + 8), (right, top), (left, top)], closed=True)
    flap_tr = tr(p=(cx, top), a=(cx, top), s=anim((29, [100, 0], "out"), (37, [100, 106], "soft"), (41, [100, 100])))
    front_o = anim((29, 0, "lin"), (30, 100))
    c.layer("paper", [group("flap", [front_flap, fill("paper")], flap_tr)], Comp.ks(o=front_o), parent=rig)
    c.layer("accent", [group("flap", [front_flap, stroke("accent", 3)], flap_tr)], Comp.ks(o=front_o), parent=rig)
    # Восъчният печат с розетка — „удря“ се на върха на капака.
    sx, sy = cx, cy + 8

    def stamp(t0):
        return tr(p=(sx, sy), a=(sx, sy), s=anim((t0, [170, 170], "in"), (t0 + 5, [88, 88], "out"), (t0 + 10, [106, 106], "soft"), (t0 + 15, [100, 100])),
                  o=anim((t0, 0, "lin"), (t0 + 3, 100)))
    wax = path([(sx, sy - 11), (sx + 7, sy - 9, sx + 11, sy - 6, sx + 11, sy), (sx + 11, sy + 7, sx + 6, sy + 11, sx, sy + 11),
                (sx - 7, sy + 11, sx - 11, sy + 6, sx - 11, sy), (sx - 11, sy - 6, sx - 7, sy - 10, sx, sy - 11)], closed=True)
    c.layer("ink", [group("wax", [wax, fill("ink")], stamp(38))], parent=rig)
    petals = []
    for i in range(4):
        a = i * math.pi / 2
        px, py = sx + 4.4 * math.cos(a), sy + 4.4 * math.sin(a)
        petals.append(rhomb(px, py, 2.8, 1.7) if i % 2 == 0 else rhomb(px, py, 1.7, 2.8))
    c.layer("accent", [group("rosette", petals + [ellipse(sx, sy, 3), fill("accent")], stamp(38))], parent=rig)
    return c


def photo_develop():
    """Стара снимка се проявява: лежи в тавата с проявител, по течността минава вълничка, а
    образът излиза от бледа сепия (небе, хълмове) към ясните линии (къщата, слънцето); накрая
    снимката се надига и в ъглите ѝ светват ромбчета. Като заместител, не като чакане. 1,5 s."""
    c = Comp("photo_develop", 160, 120, 90)
    cx, cy = 80, 60
    # Тавата: заоблен правоъгълник с бледа течност.
    c.layer("accent", [group("tray", [rect(cx, cy + 2, 148, 108, 14), stroke("accent", 3), fill("accent", 10)])])
    # Вълничките по течността: минават отляво надясно и утихват.
    wave = path([(-20, 0), (-13, -3, -7, -3, 0, 0), (7, 3, 13, 3, 20, 0)])
    c.layer("muted", [group("w%d" % i, [wave, stroke("muted", 2.2, anim((t0, 0, "lin"), (t0 + 8, 70), (t0 + 34, 0)))],
                            tr(p=anim((t0, [x, y], "soft"), (t0 + 40, [x + 26, y]))))
                      for i, (x, y, t0) in enumerate([(30, 21, 0), (100, 104, 10), (34, 100, 24)])])
    # Снимката (с лек наклон): надига се в края.
    rig = c.rig(Comp.ks(p=anim((0, [cx, cy + 2, 0], "soft"), (66, [cx, cy + 2, 0], "std"), (84, [cx, cy - 2, 0])), a=(cx, cy),
                        rot=anim((0, -3, "soft"), (66, -3, "std"), (84, -5)),
                        s=anim((0, [96, 96, 100], "soft"), (66, [96, 96, 100], "std"), (84, [100, 100, 100]))))
    pw, ph = 100, 76
    iw, ih = 86, 60
    ix0, iy0 = cx - iw / 2, cy - ih / 2
    ix1, iy1 = cx + iw / 2, cy + ih / 2
    c.layer("paper", [group("photo", [rect(cx, cy, pw, ph, 3), fill("paper")])], parent=rig)
    c.layer("muted", [group("edge", [rect(cx, cy, pw, ph, 3), stroke("muted", 1.6, 60)]),
                      # Сепията: първо бледото небе, после хълмовете.
                      group("sky", [rect(cx, cy, iw, ih, 1), fill("muted", anim((6, 0, "soft"), (40, 26)))]),
                      group("hills", [path([(ix0, iy1 - 14), (ix0 + 18, iy1 - 28, ix0 + 30, iy1 - 26, ix0 + 42, iy1 - 18),
                                            (ix0 + 54, iy1 - 30, ix0 + 70, iy1 - 30, ix1, iy1 - 20), (ix1, iy1), (ix0, iy1), (ix0, iy1 - 14)], closed=True),
                                      fill("muted", anim((14, 0, "soft"), (52, 62)))])], parent=rig)
    # Ясните линии: къщата (читалището) и слънцето.
    hx, hy = cx - 12, iy1 - 14
    house = path([(hx - 11, hy + 8), (hx - 11, hy - 6), (hx, hy - 15), (hx + 11, hy - 6), (hx + 11, hy + 8), (hx - 11, hy + 8)], closed=True)
    c.layer("ink", [group("house", [house, fill("ink", anim((30, 0, "soft"), (66, 100)))])], parent=rig)
    c.layer("paper", [group("window", [rhomb(hx, hy - 5, 3.2, 2.6), rect(hx, hy + 3.5, 5, 9, 1), fill("paper", anim((40, 0, "soft"), (70, 100)))])],
            parent=rig)
    c.layer("accent", [group("sun", [ellipse(cx + 24, iy0 + 16, 13), fill("accent", anim((24, 0, "soft"), (60, 100)))]),
                       group("frame", [rect(cx, cy, iw, ih, 1), stroke("accent", 1.6, anim((20, 0, "soft"), (60, 80)))])], parent=rig)
    # Ромбчетата в ъглите на снимката — накрая, като закачалки на албума.
    pts = [(cx - pw / 2, cy - ph / 2), (cx + pw / 2, cy - ph / 2), (cx + pw / 2, cy + ph / 2), (cx - pw / 2, cy + ph / 2)]
    c.layer("ink", [group("r%d" % i, [rhomb(x, y, 5, 4), fill("ink")], pop(70 + 3 * i, (x, y), dur=12, peak=130)) for i, (x, y) in enumerate(pts)],
            parent=rig)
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


# Докъде е бродирана редицата при опресняването (кадър; в приложението — маркерът „stitched“).
REFRESH_STITCHED = 45


def shevitsa_row():
    """Дърпане за опресняване: ред шевица — три ромба от кръстати бодове с общи върхове — се
    бродира бод по бод (първата половина; приложението я „превърта“ с дърпането), в средите и
    между ромбовете изскачат златни бодове. Втората половина (при опресняването): златен конец
    минава по двете зигзаг линии и средите трепват, когато ги подмине; накрая — спокойната
    готова редица. 1,5 s (две половини по 0,75 s)."""
    c = Comp("shevitsa_row", 120, 60, 90)
    c.marker("stitched", REFRESH_STITCHED)
    cell = 9.0

    def at(col, row):
        return 6 + cell * col, 12 + cell * row

    centres = [2, 6, 10]
    cells = sorted({(cc + dx, 2 + dy) for cc in centres for dx in range(-2, 3) for dy in range(-2, 3)
                    if abs(dx) + abs(dy) == 2})
    half = 3.4
    arms = []
    for col, row in cells:
        x, y = at(col, row)
        # Първо „/“, после „\“ — както се бродира кръстат бод; по колони отляво надясно.
        arms.append(path([(x - half, y + half), (x + half, y - half)]))
        arms.append(path([(x - half, y - half), (x + half, y + half)]))
    # Подрязването „поотделно“ (m = 2) изтегля пътищата един след друг — бод по бод.
    c.layer("ink", [group("row", arms + [{"ty": "tm", "s": static(0), "e": anim((0, 0, "lin"), (34, 100)), "o": static(0), "m": 2},
                                         stroke("ink", 3.8)])])
    tips = []
    for col in (4, 8):
        for row in (0, 4):
            x, y = at(col, row)
            tips += cross(x, y, half)
    c.layer("accent", [group("tips", tips + [{"ty": "tm", "s": static(0), "e": anim((24, 0, "lin"), (36, 100)), "o": static(0), "m": 2},
                                             stroke("accent", 3.8)])])
    # Средите: изскачат при бродирането и трепват, когато конецът мине през тях.
    mids = []
    for i, col in enumerate(centres):
        x, y = at(col, 2)
        t0 = 30 + 3 * i
        beat = REFRESH_STITCHED + 5 + 10 * i
        mids.append(group("m%d" % i, cross(x, y, 3.9) + [stroke("accent", 4.2)],
                          tr(p=(x, y), a=(x, y),
                             s=anim((t0, [0, 0], "out"), (t0 + 5, [120, 120]), (t0 + 9, [100, 100], "lin"), (beat, [100, 100]),
                                    (beat + 5, [138, 138]), (beat + 13, [100, 100])),
                             o=anim((t0, 0, "lin"), (t0 + 3, 100)))))
    c.layer("accent", mids)
    # Конецът: къс златен отрязък тича по горната и долната зигзаг линия на редицата и излиза вдясно.
    upper = [at(col, 2 if col % 4 == 0 else 0) for col in range(0, 13, 2)]
    lower = [at(col, 2 if col % 4 == 0 else 4) for col in range(0, 13, 2)]
    b = REFRESH_STITCHED
    c.layer("accent", [group("thread", [path(upper), path(lower),
                                        trim(anim((b, 0, "lin"), (b + 30, 100)), anim((b + 12, 0, "lin"), (b + 42, 100))),
                                        stroke("accent", 3, 90)])])
    return c


def page_flip():
    """Първо зареждане (каталогът, новините): разтворена книга, чиито три страници се прелистват
    една по една отдясно наляво; накрая пада лентичката и над гръбчето изскача ромбче — и
    книгата остава отворена (спокойният кадър). 1,4 s, веднъж."""
    c = Comp("page_flip", 120, 90, 84)
    sp = 60
    rig = c.rig(Comp.ks(p=(sp, 50), a=(sp, 50), s=anim((0, [90, 90], "out"), (16, [100, 100])), o=anim((0, 0, "lin"), (8, 100))))
    cover = path([(12, 28), (12, 76), (32, 74, 48, 76, sp, 82), (72, 76, 88, 74, 108, 76), (108, 28)])
    c.layer("accent", [group("cover", [cover, stroke("accent", 4.5, 75)])], parent=rig)
    ribbon = path([(56, 76), (56, 89), (60, 85), (64, 89), (64, 76), (56, 76)], closed=True)
    c.layer("ink", [group("ribbon", [ribbon, fill("ink")],
                          tr(p=(sp, 76), a=(sp, 76), s=anim((60, [100, 0], "out"), (70, [100, 112]), (76, [100, 100]))))],
            parent=rig)

    def page_shape(mirror=False):
        pts = [(sp, 30), (68, 24, 82, 22, 100, 24), (100, 72), (82, 70, 68, 72, sp, 78), (sp, 30)]
        if mirror:
            pts = [tuple(2 * sp - v if k % 2 == 0 else v for k, v in enumerate(p)) for p in pts]
        return path(pts, closed=True)

    def lines(mirror=False):
        rows = [((68, 36), (92, 34)), ((68, 46), (92, 44)), ((68, 56), (86, 54.5))]
        out = []
        for a, b2 in rows:
            if mirror:
                a, b2 = (2 * sp - a[0], a[1]), (2 * sp - b2[0], b2[1])
            out.append(path([a, b2]))
        return out

    # Неподвижните страници: лявата и дясната.
    c.layer("paper", [group("left", [page_shape(True), fill("paper")]), group("right", [page_shape(), fill("paper")])], parent=rig)
    c.layer("accent", [group("left", [page_shape(True), stroke("accent", 3.5)]), group("right", [page_shape(), stroke("accent", 3.5)])],
            parent=rig)

    # Прелистваните страници: обръщат се около гръбчето (мащаб по x от 100 до −100), леко
    # повдигнати в средата. Хартията, позлатата и контурът — в слоевете на ролите си, закачени за
    # един невидим слой с движението; по-късната страница е над по-ранната.
    for i in range(3):
        t0 = 12 + 15 * i
        turn = c.rig(Comp.ks(p=(sp, 50), a=(sp, 50),
                             s=anim((t0, [100, 100, 100], "in"), (t0 + 7, [55, 108, 100], "lin"), (t0 + 13, [-55, 108, 100], "out"),
                                    (t0 + 20, [-100, 100, 100]))))
        c.layers[-1]["parent"] = rig
        c.layer("paper", [group("p%d" % i, [page_shape(), fill("paper")])], parent=turn)
        # Докато се обръща, страницата е леко позлатена — иначе на светло не се различава от другите.
        c.layer("accent", [group("p%d" % i, [page_shape(), fill("accent", anim((t0, 0, "out"), (t0 + 10, 26), (t0 + 20, 0)))])], parent=turn)
        c.layer("accent", [group("p%d" % i, [page_shape(), stroke("accent", 3.5)])], parent=turn)
    # Редовете — над страниците: при обръщането „текстът“ остава на мястото си.
    c.layer("muted", [group("text", lines(True) + lines() + [stroke("muted", 2.6, 80)])], parent=rig)
    c.layer("ink", [group("stitch", [rhomb(sp, 16, 5.5, 4.5), fill("ink")], pop(64, (sp, 16), dur=12))], parent=rig)
    c.layer("accent", [group("spine", [path([(sp, 30), (sp, 78)]), stroke("accent", 2.5, 70)])], parent=rig)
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
    """1 март: червен конец се извива в примка, по него се „усуква“ бялото, а от двата края се
    спускат Пижо (бял) и Пенда (червена) — завъртат се на конеца и се полюшват; в средата —
    златно мънисто. 1,3 s."""
    c = Comp("martenitsa", 96, 96, 78)
    specs = [[(48, 30), (37, 24, 36, 6, 48, 6), (60, 6, 59, 24, 48, 30)],
             [(48, 30), (42, 36, 34, 38, 28, 42)],
             [(48, 30), (54, 36, 62, 38, 68, 42)]]
    cords = [path(sp) for sp in specs]
    draw = lambda: trim(anim((0, 0, "out"), (22, 100)))
    # Контурът под конеца — за да се вижда бялото върху светлата хартия.
    c.layer("muted", [group("edge", cords + [draw(), stroke("muted", 6, 45)])])
    c.layer("red", [group("cord", cords + [draw(), stroke("red", 4)])])
    twist = []
    for sp in specs:
        for x, y, a in _along(sp, 5):
            dx, dy = math.cos(a + 0.9) * 1.8, math.sin(a + 0.9) * 1.8
            twist.append(path([(x - dx, y - dy), (x + dx, y + dy)]))
    c.layer("white", [group("twist", twist + [stroke("white", 1.8)], tr(o=anim((12, 0, "lin"), (24, 100))))])

    def doll(x, y, t0, swing):
        """Куклата виси от края на конеца: спуска се, завърта се (обръща гръб и пак лице) и се полюшва."""
        return c.rig(Comp.ks(p=(x, y), s=anim((t0, [100, 0, 100], "out"), (t0 + 10, [100, 108, 100]), (t0 + 16, [100, 100, 100], "soft"),
                                              (t0 + 26, [-100, 100, 100], "soft"), (t0 + 40, [100, 100, 100])),
                             rot=anim(*[(t0 + 14 + 10 * k, swing * v, "soft") for k, v in enumerate((0, 1, -0.6, 0.3, 0))])))
    # Пижо: бял, с червен пояс и червено пискюлче на калпачето; ръце встрани, крачета.
    pz = doll(28, 42, 18, 8)
    head = ellipse(0, 9, 11)
    body = [rect(0, 22, 12, 16, 3), rect(0, 19, 22, 4.5, 2), rect(-3.2, 36, 4.6, 14, 2), rect(3.2, 36, 4.6, 14, 2)]
    c.layer("muted", [group("pizho", [head] + body + [stroke("muted", 1.6, 70)])], parent=pz)
    c.layer("white", [group("pizho", [head] + body + [fill("white")])], parent=pz)
    c.layer("red", [group("belt", [rect(0, 25, 12, 3), fill("red")]), group("cap", [rhomb(0, 3, 3.4, 2.6), fill("red")])], parent=pz)
    # Пенда: червена, с бяла престилка и бял ред по полата; ръце встрани.
    pd = doll(68, 42, 22, -8)
    skirt = path([(-4, 14), (4, 14), (11, 42), (-11, 42), (-4, 14)], closed=True)
    c.layer("red", [group("penda", [ellipse(0, 9, 11), skirt, rect(0, 19, 20, 4.5, 2), fill("red")])], parent=pd)
    hem = [(-10, 39)] + [(-10 + 2.5 * k, 36 if k % 2 else 39.5) for k in range(1, 8)] + [(10, 39)]
    c.layer("white", [group("apron", [path([(-3, 24), (3, 24), (4.5, 34), (-4.5, 34), (-3, 24)], closed=True), fill("white")]),
                      group("hem", [path(hem), stroke("white", 1.6)])], parent=pd)
    c.layer("accent", [group("bead", [rhomb(48, 30, 5.5, 4.2), fill("accent")], pop(16, (48, 30), dur=12, peak=130))])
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


# ---- Вълна 34 „screens“: кавалът и стомната във викторината, венецът за резултата, печатната
# преса на вестника и перото на лентата на времето ----

def _quiz_note(name, x, y, t0, dx=0):
    """Малка нота (за 96 × 96): изплува от кавала с полюшване и остава горе."""
    items = [group("head", [ellipse(x, y, 7, 5.5), fill("ink")], tr(p=(x, y), a=(x, y), rot=-20)),
             group("stem", [path([(x + 3, y - 1), (x + 3, y - 13)]), path([(x + 3, y - 13), (x + 9, y - 9)]), stroke("ink", 2.2)])]
    return group(name, items, tr(p=anim((t0, [x - dx, y + 16], "out"), (t0 + 24, [x, y])), a=(x, y),
                                 rot=anim((t0, -10, "soft"), (t0 + 12, 8, "soft"), (t0 + 24, 0)),
                                 o=anim((t0, 0, "lin"), (t0 + 6, 100))))


def quiz_kaval():
    """Верен отговор: кавалът (овчарската свирка) поема дъх и леко се накланя, а от края му
    изплуват три ноти, които се полюшват и остават горе. 1,0 s."""
    c = Comp("kaval", 96, 96, 60)
    halo(c, 48, 52, 84, 76)
    # Кавалът: дълга дървена тръба по диагонала (духалото горе вляво), с резбовани пояси.
    a, b = (14, 34), (74, 82)
    lean = c.rig(Comp.ks(p=(44, 58), a=(44, 58), rot=anim((0, -6, "soft"), (14, 3, "soft"), (28, -1, "soft"), (40, 0))))
    c.layer("accent", [group("tube", [path([a, b]), stroke("accent", 7)])], parent=lean)
    ux, uy = (b[0] - a[0]) / 76.8, (b[1] - a[1]) / 76.8  # единичната посока (дължината е 76,8)

    def at(d):
        return a[0] + ux * d, a[1] + uy * d
    bands = []
    for d in (5, 62, 70):
        x, y = at(d)
        bands.append(path([(x - uy * 5, y + ux * 5), (x + uy * 5, y - ux * 5)]))
    c.layer("ink", [group("bands", bands + [stroke("ink", 2.2)])], parent=lean)
    holes = [rhomb(*at(d), 2.6, 2.2) for d in (24, 32, 40, 48)]
    c.layer("paper", [group("holes", holes + [fill("paper")])], parent=lean)
    # Въздухът излиза от края: три ноти една след друга, полюшват се и застават горе вдясно.
    c.layer("ink", [_quiz_note("n1", 64, 36, 10, dx=-6), _quiz_note("n2", 80, 24, 20, dx=-4), _quiz_note("n3", 50, 18, 30, dx=6)])
    c.layer("accent", [group("x1", cross(86, 46, 2.6) + [stroke("accent", 2)], pop(34, (86, 46), dur=10, peak=140)),
                       group("x2", cross(36, 16, 2.6) + [stroke("accent", 2)], pop(42, (36, 16), dur=10, peak=140))])
    return c


def quiz_jug():
    """Грешен отговор: глинената стомна (с пояс от шевица) се олюлява насам-натам по дъното си —
    все по-слабо — и застава права; не пада. До нея трепват две чертички. 1,0 s."""
    c = Comp("jug", 96, 96, 60)
    halo(c, 48, 52, 84, 76)
    c.layer("muted", [group("floor", [path([(18, 88), (78, 88)]), stroke("muted", 2.4, 60)])])
    # Олюляването: около ръба на дъното — първо наляво (около левия ръб), после надясно.
    rock = c.rig(Comp.ks(p=(48, 88), a=(48, 88),
                         rot=anim((0, 0, "out"), (7, -11, "soft"), (17, 8, "soft"), (27, -5, "soft"), (36, 3, "soft"), (44, -1, "soft"), (50, 0))))
    body = path([(40, 22), (40, 30), (28, 38, 22, 50, 24, 62), (26, 76, 34, 86, 40, 87), (56, 87), (62, 86, 70, 76, 72, 62),
                 (74, 50, 68, 38, 56, 30), (56, 22), (40, 22)], closed=True)
    handle = path([(56, 30), (70, 26, 78, 34, 70, 50)])
    c.layer("accent", [group("handle", [handle, stroke("accent", 4)])], parent=rock)
    c.layer("paper", [group("body", [body, fill("paper")])], parent=rock)
    c.layer("accent", [group("body", [body, fill("accent", 22)]), group("rim", [rect(48, 21, 20, 5, 2.5), fill("accent")])], parent=rock)
    c.layer("accent", [group("outline", [body, stroke("accent", 3)])], parent=rock)
    zig = [(27, 58)] + [(27 + 4.5 * k, 54 if k % 2 else 62) for k in range(1, 10)] + [(69, 58)]
    c.layer("ink", [group("band", [path(zig), stroke("ink", 2.4)]),
                    group("dots", [rhomb(40, 72, 3.5, 2.8), rhomb(48, 74, 3.5, 2.8), rhomb(56, 72, 3.5, 2.8), fill("ink")])], parent=rock)
    # Чертичките на трептенето — при двете най-големи люлеения.
    def shake(name, pts, t0):
        return group(name, [path(pts[0]), path(pts[1]), stroke("muted", 2.2)],
                     tr(o=anim((t0, 0, "lin"), (t0 + 3, 100), (t0 + 8, 100, "lin"), (t0 + 12, 0))))
    c.layer("muted", [shake("l", (((12, 40), (8, 46)), ((14, 50), (9, 54))), 4),
                      shake("r", (((84, 40), (88, 46)), ((82, 50), (87, 54))), 14)])
    return c


# Венецът: клонките до кадър 18, после по една двойка листа на 6 кадъра (5 двойки до 48), а златото
# (розетката и звездичката) — 48–72. Приложението спира на кадъра, който отговаря на резултата
# (виж QuizWreath в ui/screens/quiz) — маркерите са същите числа.
WREATH_BRANCH = 18
WREATH_PAIR = 6
WREATH_PAIRS = 5
WREATH_FULL = WREATH_BRANCH + WREATH_PAIR * WREATH_PAIRS
WREATH_END = 72


def quiz_wreath():
    """Резултатът от викторината: венец от две клонки, по които израстват двойки листа — колкото
    повече верни отговори, толкова повече двойки (приложението спира по-рано); при всички верни
    накрая се връзва златна розетка и над венеца грейва звездичка. 1,2 s."""
    c = Comp("wreath", 120, 120, WREATH_END)
    c.marker("branch", WREATH_BRANCH)
    c.marker("full", WREATH_FULL)
    cx, cy, rad = 60, 58, 40

    def arc_pt(deg):
        a = math.radians(deg)
        return cx + rad * math.cos(a), cy + rad * math.sin(a)
    # Клонките: от дъното (90°) нагоре до 215° (лявата) и −35° (дясната) — венецът е отворен горе.
    def branch(sign):
        degs = [90 + sign * k * 31.25 for k in range(5)]
        pts = [arc_pt(degs[0])]
        for d0, d1 in zip(degs, degs[1:]):
            # Дъга с кубична крива (κ = 4/3·tg(θ/4)).
            k = 4 / 3 * math.tan(math.radians(d1 - d0) / 4)
            x0, y0 = arc_pt(d0)
            x1, y1 = arc_pt(d1)
            a0, a1 = math.radians(d0), math.radians(d1)
            pts.append((x0 - k * rad * math.sin(a0), y0 + k * rad * math.cos(a0),
                        x1 + k * rad * math.sin(a1), y1 - k * rad * math.cos(a1), x1, y1))
        return path(pts)
    c.layer("ink", [group("branches", [branch(1), branch(-1), trim(anim((0, 0, "out"), (WREATH_BRANCH, 100))), stroke("ink", 3)])])
    leaves = []
    leaf = path([(0, -11), (5.5, -6, 5.5, 4, 0, 10), (-5.5, 4, -5.5, -6, 0, -11)], closed=True)
    for k in range(WREATH_PAIRS):
        t0 = WREATH_BRANCH + WREATH_PAIR * k
        for side, sign in (("l", 1), ("r", -1)):
            deg = 90 + sign * (22 + 26 * k)
            x, y = arc_pt(deg)
            # Листото (заострен овал) сочи нагоре по клонката (към отвора) и леко навън.
            along = deg + 180 if sign > 0 else deg
            g = group("%s%d" % (side, k), [leaf, fill("ink")],
                      tr(p=(x, y), a=(0, 2), rot=along + sign * 32,
                         s=anim((t0, [0, 0], "out"), (t0 + WREATH_PAIR * 0.6, [118, 118]), (t0 + WREATH_PAIR, [100, 100]))))
            leaves.append(g)
    c.layer("ink", leaves)
    # Златото: розетката, която връзва клонките долу, и звездичката горе в отвора.
    g0 = WREATH_FULL
    bx, by = arc_pt(90)
    petals = [rhomb(bx + 7 * math.cos(math.radians(a)), by + 7 * math.sin(math.radians(a)), 4.5, 3.2) for a in (0, 90, 180, 270)]
    c.layer("accent", [group("glow", [ellipse(cx, cy, 104), fill("accent", anim((g0, 0, "lin"), (g0 + 10, 14), (WREATH_END, 9)))]),
                       group("rosette", petals + [fill("accent")], pop(g0, (bx, by), dur=12, peak=130)),
                       group("star", [rhomb(cx, 12, 6, 4.5), fill("accent")], pop(g0 + 8, (cx, 12), dur=12, peak=140)),
                       group("x1", cross(cx - 14, 18, 2.6) + [stroke("accent", 2)], pop(g0 + 12, (cx - 14, 18), dur=10, peak=140)),
                       group("x2", cross(cx + 14, 18, 2.6) + [stroke("accent", 2)], pop(g0 + 14, (cx + 14, 18), dur=10, peak=140))])
    c.layer("ink", [group("knot", [rhomb(bx, by, 3.2, 3.2), fill("ink")], pop(g0 + 4, (bx, by), dur=10, peak=140))])
    return c


def newspaper_press():
    """Вестникът се отваря: ръчната печатна преса — дръжката на винта се завърта, плочата слиза и
    притиска листа, вдига се, и отпечатаният лист (със заглавна шевица и редове) се изплъзва
    вдясно и ляга; над него проблясва златен бод. 1,1 s."""
    c = Comp("press", 160, 120, 66)
    c.layer("muted", [group("desk", [path([(8, 106), (152, 106)]), stroke("muted", 2.4, 60)])])
    # Листът — под пресата: излиза изпод плочата (тънък) и се разгръща вдясно.
    # (Плътността на родителя не се наследява — до кадър 29 листът е с мащаб 0.)
    slide = c.rig(Comp.ks(p=anim((30, [56, 92, 0], "out"), (50, [122, 66, 0], "soft"), (58, [122, 68, 0])),
                          s=anim((29, [0, 0, 100], "lin"), (30, [30, 10, 100], "out"), (50, [100, 100, 100])),
                          rot=anim((30, 0, "out"), (46, -8, "soft"), (58, 0))))
    sheet = rect(0, 0, 42, 54, 1.5)
    c.layer("paper", [group("sheet", [sheet, fill("paper")])], parent=slide)
    c.layer("accent", [group("sheet", [sheet, stroke("accent", 2.4)])], parent=slide)
    head = [rhomb(-12, -18, 3.4, 2.6), rhomb(-4, -18, 3.4, 2.6), rhomb(4, -18, 3.4, 2.6), rhomb(12, -18, 3.4, 2.6)]
    c.layer("ink", [group("head", head + [fill("ink")])], parent=slide)
    rows = [path([(-14, y), (14 if i % 3 != 2 else 6, y)]) for i, y in enumerate((-8, -1, 6, 13, 20))]
    c.layer("muted", [group("rows", rows + [stroke("muted", 2, 85)])], parent=slide)
    # Пресата: две колони, горна греда, легло (долу) и винт с плоча.
    c.layer("ink", [group("frame", [path([(30, 104), (30, 26)]), path([(90, 104), (90, 26)]), path([(24, 26), (96, 26)]),
                                     stroke("ink", 5)]),
                    group("feet", [path([(22, 104), (38, 104)]), path([(82, 104), (98, 104)]), stroke("ink", 4)]),
                    group("bed", [rect(60, 96, 66, 7, 1.5), fill("ink")])])
    press = anim((0, [0, 0, 0], "in"), (12, [0, 34, 0], "lin"), (14, [0, 36, 0], "out"), (20, [0, 34, 0], "std"), (32, [0, 0, 0]))
    # Винтът: от гредата (26) до плочата (горе 48), удължава се заедно с нея.
    c.layer("accent", [group("screw", [rect(60, 37, 6, 22), fill("accent")],
                             tr(p=(60, 26), a=(60, 26), s=anim((0, [100, 100], "in"), (12, [100, 255], "lin"), (14, [100, 264], "out"),
                                                                (20, [100, 255], "std"), (32, [100, 100]))))])
    plate = c.rig(Comp.ks(p=press))
    c.layer("accent", [group("platen", [rect(60, 52, 48, 8, 2), fill("accent")])], parent=plate)
    c.layer("ink", [group("platen_rim", [path([(38, 57), (82, 57)]), stroke("ink", 2)])], parent=plate)
    # Дръжката на винта: прът над гредата, който „се върти“ (мащаб по x 100 → −100 → 100).
    spin = c.rig(Comp.ks(p=(60, 14), a=(60, 14), s=anim((0, [100, 100, 100], "soft"), (6, [-100, 100, 100], "soft"), (12, [100, 100, 100], "soft"),
                                                        (20, [100, 100, 100], "soft"), (26, [-100, 100, 100], "soft"), (32, [100, 100, 100]))))
    c.layer("accent", [group("handle", [path([(40, 14), (80, 14)]), stroke("accent", 4)]),
                       group("knobs", [ellipse(40, 14, 6), ellipse(80, 14, 6), fill("accent")])], parent=spin)
    c.layer("accent", [group("hub", [rect(60, 18, 8, 10, 1.5), fill("accent")])])
    # Ударът: две кръстчета мастило отскачат от двете страни на леглото.
    c.layer("ink", [group("hit", cross(20, 88, 3) + cross(100, 88, 3) + [stroke("ink", 2)],
                          tr(o=anim((13, 0, "lin"), (15, 100), (22, 100, "lin"), (28, 0))))])
    c.layer("accent", [group("spark", cross(147, 36, 3) + [rhomb(139, 24, 3.6, 2.8), stroke("accent", 2.2)], pop(52, (143, 30), dur=12, peak=135))])
    return c


# Перото: върхът пише от x = 16 до 48 (по линията на годината в медалията 64 × 64) между кадри 6 и 38
# — приложението открива текста със същото темпо (виж TimelineQuill в ui/screens/timeline).
QUILL_WRITE_FROM, QUILL_WRITE_TO = 6, 38
QUILL_END = 48


def timeline_quill():
    """Лентата на времето: перо от шевица влиза над медалията, върхът му „изписва“ годината
    отляво надясно (малки подскоци като при цифрите), накрая перото се вдига и изчезва — остава
    само написаното (то е текст в приложението). Краят е празен кадър. 0,8 s."""
    c = Comp("quill", 80, 64, QUILL_END)
    steps = 8
    keys = []
    for i in range(steps + 1):
        t = QUILL_WRITE_FROM + (QUILL_WRITE_TO - QUILL_WRITE_FROM) * i / steps
        x = 16 + 32 * i / steps
        y = 37 if i % 2 == 0 else 28
        keys.append((t, [x, y], "lin"))
    pos = anim((0, [22, 30], "out"), *keys, (QUILL_END, [56, 20]))
    tip = c.rig(Comp.ks(p=pos, a=(0, 0), rot=anim((0, 6, "soft"), (QUILL_WRITE_FROM, 0, "soft"), (QUILL_WRITE_TO, 0, "soft"), (QUILL_END, -10)),
                        o=anim((0, 0, "lin"), (QUILL_WRITE_FROM, 100), (QUILL_WRITE_TO + 2, 100, "lin"), (QUILL_END, 0))))
    # В собствени координати: върхът е (0, 0), перото се издига нагоре вдясно.
    vane = path([(2.5, -5), (5, -16, 11, -23, 17, -28), (15.5, -20, 11, -11, 2.5, -5)], closed=True)
    # Светло перо с тъмен контур — вижда се и върху златната медалия, и върху фона до нея.
    c.layer("paper", [group("vane", [vane, fill("paper")])], parent=tip)
    c.layer("accent", [group("barbs", [rhomb(7.5, -12.5, 2.2, 1.7), rhomb(11.5, -19, 2.2, 1.7), fill("accent")])], parent=tip)
    c.layer("ink", [group("vane_line", [vane, stroke("ink", 1.5)]),
                    group("shaft", [path([(0, 0), (18, -29)]), stroke("ink", 1.6)]),
                    group("nib", [path([(0, 0), (1.5, -6), (4.5, -5), (0, 0)], closed=True), fill("ink")])], parent=tip)
    # Мастилото: капчица на върха, докато пише.
    c.layer("ink", [group("drop", [ellipse(0, 0, 2.4), fill("ink")], tr(o=anim((QUILL_WRITE_FROM, 0, "lin"), (QUILL_WRITE_FROM + 2, 100),
                                                                               (QUILL_WRITE_TO, 100, "lin"), (QUILL_WRITE_TO + 2, 0))))],
            parent=tip)
    return c


# ---- Вълна 34 „welcome“: въведението (вратата, книгата, хорото), „Стани член“, шевицата ----

def _ellipse_arc(cx, cy, rx, ry, front):
    """Половин елипса (две четвъртини с кубични криви): предната (долната) или задната."""
    k = 0.5523
    s = 1 if front else -1
    return path([(cx - rx, cy), (cx - rx, cy + s * ry * k, cx - rx * k, cy + s * ry, cx, cy + s * ry),
                 (cx + rx * k, cy + s * ry, cx + rx, cy + s * ry * k, cx + rx, cy)])


def door_open():
    """Въведението, „Добре дошли“: фасадата на читалището (фронтон с розетка, два прозореца) —
    двукрилата врата се отваря навътре, отвътре блика светлина, прозорците светват, а по
    прага се разлива сноп. 1,2 s. В покой: вратата е отворена и светла."""
    c = Comp("door_open", 120, 120, 72)
    ground = 104
    # Снопът по земята пред вратата — под всичко.
    spill = path([(48, ground), (72, ground), (96, 118), (24, 118), (48, ground)], closed=True)
    c.layer("accent", [group("spill", [spill, fill("accent", 30)], tr(o=anim((14, 0, "out"), (40, 100))))])
    walls = rect(60, 77, 72, 54)
    pediment = path([(16, 50), (60, 20), (104, 50), (16, 50)], closed=True)
    c.layer("paper", [group("house", [walls, pediment, fill("paper")])])
    # Прозорците светват след вратата.
    panes = [rect(36, 72, 12, 16, 1.5), rect(84, 72, 12, 16, 1.5)]
    c.layer("accent", [group("lit", panes + [fill("accent", 70)], tr(o=anim((26, 0, "out"), (46, 100))))])
    arch_pts = [(48, ground), (48, 64), (48, 57.4, 53.4, 52, 60, 52), (66.6, 52, 72, 57.4, 72, 64), (72, ground)]
    doorway = path(arch_pts + [(48, ground)], closed=True)
    c.layer("accent", [group("light", [doorway, fill("accent", 92)], tr(o=anim((6, 0, "out"), (30, 100))))])
    c.layer("accent", [
        group("ground", [path([(8, ground), (112, ground)]), stroke("accent", 2.5, 60)]),
        group("house", [walls, pediment, stroke("accent", 3)]),
        group("windows", panes + [path([(36, 64), (36, 80)]), path([(30, 72), (42, 72)]), stroke("accent", 2)]),
        group("cornice", [path([(20, 56), (100, 56)]), stroke("accent", 1.8, 70)]),
        group("doorway", [path(arch_pts), stroke("accent", 3)]),
    ])
    # Розетката във фронтона и два кръстати бода до нея.
    c.layer("ink", [group("rosette", [rhomb(60, 38, 7, 3), rhomb(60, 38, 3, 7), fill("ink")]),
                    group("stitches", cross(42, 44, 2.5) + cross(78, 44, 2.5) + [stroke("ink", 2)])])
    # Крилата: всяко се „завърта“ около пантата си (свиване по x) — отпред към светлината.
    left = path([(48, ground), (48, 64), (48, 57.4, 53.4, 52, 60, 52), (60, ground), (48, ground)], closed=True)
    right = path([(72, ground), (72, 64), (72, 57.4, 66.6, 52, 60, 52), (60, ground), (72, ground)], closed=True)

    def swing(hinge, t0):
        return tr(p=(hinge, 80), a=(hinge, 80), s=anim((t0, [100, 100], "std"), (t0 + 26, [14, 100], "soft"), (t0 + 32, [18, 100])))
    lt, rt = swing(48, 6), swing(72, 8)
    c.layer("paper", [group("left", [left, fill("paper")], lt), group("right", [right, fill("paper")], rt)])
    c.layer("accent", [group("left", [left, rhomb(54, 78, 5, 3.5), stroke("accent", 2)], lt),
                       group("right", [right, rhomb(66, 78, 5, 3.5), stroke("accent", 2)], rt)])
    # Лъчите от вратата и ромбче над фронтона.
    rays = []
    for ang in (-150, -115, -65, -30):
        a = math.radians(ang)
        rays.append(path([(60 + 18 * math.cos(a), 66 + 18 * math.sin(a)), (60 + 25 * math.cos(a), 66 + 25 * math.sin(a))]))
    c.layer("accent", [group("rays", rays + [trim(anim((28, 0, "out"), (42, 100))), stroke("accent", 2.2)]),
                       group("spark", [rhomb(60, 10, 5, 3.6), fill("accent")], pop(44, (60, 10), dur=12, peak=135))])
    return c


def book_flight():
    """Въведението, „Удобно за теб“: от рафта (книгите леко се побутват) една книга изскача,
    прелита надолу към теб, расте и се разтваря; редовете се изписват, над нея — ромбче. 1,25 s."""
    c = Comp("book_flight", 120, 120, 75)
    shelf = 44
    c.layer("accent", [group("shelf", [path([(12, shelf + 2.5), (108, shelf + 2.5)]), stroke("accent", 4.5)]),
                       group("brackets", [path([(24, shelf + 5), (24, shelf + 12)]), path([(96, shelf + 5), (96, shelf + 12)]),
                                          stroke("accent", 3)])])
    standing = [("a", 18, 29, 30, 0), ("b", 30, 39, 24, -6), ("c", 53, 64, 32, 6), ("d", 65, 73, 26, 0), ("e", 76, 88, 28, 0),
                ("f", 89, 98, 22, 0)]
    books = []
    for name, x0, x1, h, angle in standing:
        cx, cy, w = (x0 + x1) / 2, shelf - h / 2, x1 - x0
        pivot = x1 if angle < 0 else x0
        t = tr(p=(pivot, shelf), a=(pivot, shelf), rot=anim((6, 0, "out"), (11, angle, "soft"), (22, 0))) if angle else tr()
        books.append(group(name, [rect(cx, cy, w, h, 1.5), fill("muted", 75)], t))
    c.layer("muted", books)
    # Летящата книга: котва долу в средата; накланя се навън, полита по дъга, расте и изчезва
    # в мига, в който отдолу се разтваря голямата.
    rig = c.rig(Comp.ks(
        p=anim((0, [46, shelf, 0], "std"), (8, [47, shelf - 3, 0], "out"), (18, [40, 70, 0], "in"), (28, [60, 98, 0])),
        a=(46, shelf),
        rot=anim((0, 0, "std"), (8, -16, "out"), (18, 20, "std"), (28, 0)),
        s=anim((0, [100, 100, 100], "std"), (8, [100, 100, 100], "in"), (28, [150, 150, 100]))))
    gone = anim((25, 100, "lin"), (30, 0))
    c.layer("ink", [group("book", [rect(46, shelf - 14, 12, 28, 1.5), fill("ink")])], Comp.ks(o=gone), parent=rig)
    c.layer("accent", [group("bands", [path([(41, shelf - 23), (51, shelf - 23)]), path([(41, shelf - 5), (51, shelf - 5)]),
                                       stroke("accent", 2)]),
                       group("rhomb", [rhomb(46, shelf - 14, 4, 3), fill("accent")])], Comp.ks(o=gone), parent=rig)
    # Разтворената книга: две страници от гръбчето навън.
    sx, top, bot = 60, 70, 104
    left = path([(sx, top + 5), (52, top - 1, 40, top - 2, 28, top), (28, bot - 4), (40, bot - 6, 52, bot - 5, sx, bot), (sx, top + 5)], closed=True)
    right = path([(sx, top + 5), (68, top - 1, 80, top - 2, 92, top), (92, bot - 4), (80, bot - 6, 68, bot - 5, sx, bot), (sx, top + 5)], closed=True)

    def page(name, shape, paint, t0):
        return group(name, [shape, paint], tr(p=(sx, 88), a=(sx, 88), s=anim((t0, [0, 96], "out"), (t0 + 10, [106, 102], "soft"),
                                                                          (t0 + 16, [100, 100]))))
    c.layer("ink", [page("left", left, fill("ink", 22), 26), page("right", right, fill("ink", 22), 28)])
    c.layer("accent", [page("left", left, stroke("accent", 2.5), 26), page("right", right, stroke("accent", 2.5), 28)])
    # Редовете се изписват един след друг (trim „поотделно“ — като едно перо по страницата).
    def lines(name, segs, t0):
        t = trim(anim((t0, 0, "lin"), (t0 + 18, 100)))
        t["m"] = 2
        return group(name, [path(sg) for sg in segs] + [t, stroke("muted", 2.2)])
    c.layer("muted", [lines("left", [[(34, 78), (54, 80)], [(34, 86), (54, 88)], [(34, 94), (49, 96)]], 40),
                      lines("right", [[(66, 80), (86, 78)], [(66, 88), (86, 86)], [(71, 96), (86, 94)]], 44)],
            Comp.ks(o=anim((39, 0, "lin"), (40, 100))))
    c.layer("accent", [group("spark", [rhomb(sx, 60, 4, 2.8)] + cross(sx - 13, 63, 2.5) + cross(sx + 13, 63, 2.5)
                             + [fill("accent"), stroke("accent", 2)], pop(52, (sx, 62), dur=12, peak=118))])
    return c


def horo_ring():
    """Въведението, „Вход и читателска карта“: хоро — шест фигури от шевица, хванати за ръце в
    кръг (виждан отстрани — елипса), пристъпват четири пъти надясно и подскачат; задните са
    по-бледи. Всяка фигура върви по дъгата на елипсата (позиция с пространствени допирателни —
    точна дъга, без завъртане и изкривяване). 1,4 s."""
    c = Comp("horo_ring", 160, 96, 84)
    cx, cy, rx, ry, hand = 80, 74, 54, 15, 22
    n, steps, step = 6, 4, 22.5
    times = [4, 21, 38, 55, 72]
    c.layer("accent", [group("ground", [ellipse(cx, cy, 2 * rx + 8, 2 * ry + 4), stroke("accent", 1.8, 45, dash=(3, 4))])])
    # Подскокът — по веднъж на всяка стъпка.
    hops = [(4, 0)]
    for t0, t1 in zip(times, times[1:]):
        hops += [((t0 + t1) / 2, -3), (t1, 0)]
    hop = c.rig(Comp.ks(p=_anim_compact(*[(t, [cx, cy + dy, 0], "soft") for t, dy in hops])))
    c.layer("ink", [group("hands", [_ellipse_arc(0, -hand, rx, ry, front=False), stroke("ink", 2, 55)])], parent=hop)
    k = 4 / 3 * math.tan(math.radians(step) / 4)
    x1, y1, x2, y2 = EASE["std"]
    # Всяка фигура — свой слой (позицията и прозрачността са на слоя); задните се рисуват първи.
    for i in sorted(range(n), key=lambda i: math.sin(math.radians(90 + i * 360 / n))):
        phi0 = 90 + i * 360 / n
        role = "accent" if i % 2 == 0 else "ink"
        pos, fade = [], []
        for j, t in enumerate(times):
            a = math.radians(phi0 + j * step)
            pt = r([round(rx * math.cos(a), 1), round(ry * math.sin(a), 1), 0])
            kf = {"t": t, "s": pt}
            # Колкото по-назад (горната половина на елипсата), толкова по-бледа.
            o = {"t": t, "s": [round(100 - 45 * (1 - math.sin(a)) / 2)]}
            if j < steps:
                b = math.radians(phi0 + (j + 1) * step)
                kf["to"] = r([round(-rx * math.sin(a) * k, 1), round(ry * math.cos(a) * k, 1), 0])
                kf["ti"] = r([round(rx * math.sin(b) * k, 1), round(-ry * math.cos(b) * k, 1), 0])
                kf["o"], kf["i"] = {"x": r([x1]), "y": r([y1])}, {"x": r([x2]), "y": r([y2])}
                o["o"], o["i"] = {"x": [0], "y": [0]}, {"x": [1], "y": [1]}
            pos.append(kf)
            if j % 2 == 0:
                fade.append(o)
        # Силует от шевица: глава-ромб и пола (запълнени), ръцете и краката (отворени пътища —
        # запълването не ги закача).
        shapes = [rhomb(0, -27, 5, 4), path([(-4, -21), (4, -21), (10, -4), (-10, -4), (-4, -21)], closed=True),
                  path([(-10, -hand), (-3, -19), (3, -19), (10, -hand)]), path([(-5, 0), (-4, -4), (4, -4), (5, 0)]),
                  fill(role), stroke(role, 2)]
        c.layer(role, [group("d%d" % i, shapes)], Comp.ks(p={"a": 1, "k": pos}, o={"a": 1, "k": fade}), parent=hop)
    c.layer("ink", [group("hands", [_ellipse_arc(0, -hand, rx, ry, front=True), stroke("ink", 2)])], parent=hop)
    return c


def handshake_heart():
    """„Стани член“: две ръце (ръкави с бродирани маншети) се срещат и се ръкуват, после се
    стопяват в сърце от кръстати бодове — ред по ред от върха нагоре, както се шие: първо
    „////“, после обратно „\\\\“ (една нишка — trim „поотделно“). 1,4 s. В покой — сърцето."""
    c = Comp("handshake_heart", 96, 96, 84)
    shake = c.rig(Comp.ks(p=anim((12, [48, 56, 0], "soft"), (16, [48, 52, 0], "soft"), (20, [48, 59, 0], "soft"), (24, [48, 54, 0], "soft"),
                                 (28, [48, 56, 0])),
                          a=(48, 56), s=anim((26, [100, 100, 100], "in"), (36, [40, 40, 100]))))
    fade = anim((0, 0, "lin"), (4, 100), (28, 100, "in"), (36, 0))
    sleeve_l = path([(2, 70), (14, 84), (36, 64), (26, 52), (2, 70)], closed=True)
    sleeve_r = path([(94, 70), (82, 84), (60, 64), (70, 52), (94, 70)], closed=True)
    slide_l = tr(p=anim((0, [-14, 8], "out"), (12, [0, 0])))
    slide_r = tr(p=anim((0, [14, 8], "out"), (12, [0, 0])))
    clasp = rect(48, 56, 30, 20, 9)
    clasp_tr = pop(9, (48, 56), dur=8, peak=108)
    c.layer("paper", [group("l", [sleeve_l, fill("paper")], slide_l), group("r", [sleeve_r, fill("paper")], slide_r),
                      group("clasp", [clasp, fill("paper")], clasp_tr)], Comp.ks(o=fade), parent=shake)
    # Контурите, маншетите (ромбче) и пръстите — в един слой.
    c.layer("accent", [group("l", [sleeve_l, rhomb(19, 70, 4, 3), stroke("accent", 2.4)], slide_l),
                       group("r", [sleeve_r, rhomb(77, 70, 4, 3), stroke("accent", 2.4)], slide_r),
                       group("clasp", [clasp, path([(42, 47), (46, 42, 53, 42, 56, 46)]), path([(42, 52), (42, 61)]),
                                       path([(48, 51), (48, 62)]), path([(54, 52), (54, 61)]), stroke("accent", 2.2)], clasp_tr)],
            Comp.ks(o=fade), parent=shake)
    # Сърцето: редовете от върха нагоре; всеки ред — отиване („/“) и връщане („\\“) с една нишка.
    rows = [".XX.XX.", "XXXXXXX", "XXXXXXX", ".XXXXX.", "..XXX..", "...X..."]
    h = 4.4
    groups = []
    for order, ri in enumerate(reversed(range(len(rows)))):
        y = 50 + (ri - 2.5) * 2 * h
        runs = [(m.start(), m.end() - 1) for m in re.finditer("X+", rows[ri])]
        there, back = [], []
        for a, b in runs:
            xl, cnt = 48 + (a - 3) * 2 * h - h, b - a + 1
            there.append(path([(xl + 2 * h * k, y + h if k % 2 == 0 else y - h) for k in range(cnt + 1)]))
            back.insert(0, path([(xl + 2 * h * k, y - h if k % 2 == 0 else y + h) for k in reversed(range(cnt + 1))]))
        t0 = 30 + order * 6
        thread = trim(anim((t0, 0, "lin"), (t0 + 10, 100)))
        thread["m"] = 2
        groups.append(group("row%d" % ri, there + back + [thread, stroke("ink", 2)]))
    c.layer("ink", groups, Comp.ks(p=(48, 50), a=(48, 50), o=anim((29, 0, "lin"), (30, 100)), s=anim((68, [100, 100, 100], "out"), (72, [108, 108, 100], "soft"),
                                                                 (78, [100, 100, 100]))))
    c.layer("accent", [group("spark", [rhomb(14, 22, 4.5, 3.2), rhomb(82, 22, 4.5, 3.2), fill("accent")], pop(70, (48, 22), dur=10, peak=115))])
    return c


def needle_knot():
    """Шевицата е готова (запазена): върху значка-платно иглата с червен конец прави последния
    кръстат бод в средата на ромба — едното рамо, после другото — връзва възелче и отлита;
    около значката светват ромбчета. 1,4 s. В покой — довършеният мотив с възела."""
    c = Comp("needle_knot", 96, 96, 84)
    c.layer("paper", [group("badge", [ellipse(48, 48, 88), fill("paper")])])
    c.layer("accent", [group("ring", [ellipse(48, 48, 82), stroke("accent", 2.5)]),
                       group("inner", [ellipse(48, 48, 74), stroke("accent", 1.2, 45, dash=(2, 3))])])
    cell, half, mx, my = 9, 3.2, 46, 50
    done = []
    for dx, dy in ((0, -2), (-1, -1), (1, -1), (-2, 0), (2, 0), (-1, 1), (1, 1), (0, 2)):
        done += cross(mx + dx * cell, my + dy * cell, half)
    c.layer("red", [group("motif", done + [stroke("red", 2.4)])])
    leg1 = path([(mx - half, my + half), (mx + half, my - half)])
    leg2 = path([(mx - half, my - half), (mx + half, my + half)])
    knot = ellipse(mx + 9, my + 8, 6)
    tail = path([(mx + half, my + half), (mx + 6, my + 6)])
    end = path([(mx + 11, my + 11), (mx + 15, my + 16, mx + 19, my + 13, mx + 22, my + 18)])
    c.layer("red", [group("leg1", [leg1, trim(anim((12, 0, "out"), (20, 100))), stroke("red", 3)]),
                    group("leg2", [leg2, trim(anim((28, 0, "out"), (36, 100))), stroke("red", 3)]),
                    group("tail", [tail, trim(anim((38, 0, "out"), (42, 100))), stroke("red", 2.4)]),
                    group("knot", [knot, trim(anim((40, 0, "out"), (50, 100))), stroke("red", 2.6)],
                          tr(p=(mx + 9, my + 8), a=(mx + 9, my + 8), s=anim((50, [130, 130], "in"), (56, [70, 70], "out"), (62, [80, 80])))),
                    group("end", [end, trim(anim((50, 0, "out"), (60, 100))), stroke("red", 2.2)])])
    # Иглата: върхът е (0, 0), ухото — горе вдясно; движи се с върха по бода.
    tip = [(0, [76, 14], "out"), (12, [mx - half, my + half], "std"), (20, [mx + half, my - half], "soft"),
           (28, [mx - half, my - half], "std"), (36, [mx + half, my + half], "soft"), (42, [mx + 9, my + 14], "soft"),
           (50, [mx + 13, my + 6], "std"), (56, [mx + 16, my + 12], "in"), (70, [94, 2], "lin")]
    needle = c.rig(Comp.ks(p=anim(*[(t, v + [0], e) for t, v, e in tip]), a=(0, 0),
                           rot=anim((0, 0, "soft"), (42, 0, "soft"), (50, -20, "soft"), (60, 10, "soft"), (70, 0))))
    show = anim((0, 0, "lin"), (6, 100), (62, 100, "lin"), (70, 0))
    c.layer("red", [group("thread", [path([(19, -19), (26, -24, 30, -16, 34, -22)]), stroke("red", 2)])], Comp.ks(o=show), parent=needle)
    c.layer("muted", [group("needle", [path([(0, 0), (19, -19)]), stroke("muted", 2.6)]),
                      group("eye", [ellipse(17, -17, 4.5, 2.5), stroke("muted", 1.4)], tr(p=(17, -17), a=(17, -17), rot=-45))],
            Comp.ks(o=show), parent=needle)
    # Ромбчета и бод около значката (запълването не закача отворените рамена на бода).
    c.layer("accent", [group("spark", [rhomb(20, 26, 4, 2.8), rhomb(78, 66, 4, 2.8)] + cross(24, 70, 2.5) + [fill("accent"), stroke("accent", 2)],
                             pop(60, (48, 48), dur=12, peak=112))])
    return c


# ---- Вълна 34 „books“: червейчето книгояд, заявената книга, удълженият срок ----

def bookworm():
    """Червейчето книгояд — второто талисманче на библиотеката до совата: с кръгли очилца
    и рогца-ромбчета се показва от дупка в корицата на легнала книга (гръбчето — с шевица),
    оглежда се наляво и надясно, примигва, прибира се наполовина и пак наднича. Предният ръб на
    дупката и гръбчето са над него — така „влиза“ в книгата без маски. 1,5 s."""
    c = Comp("bookworm", 80, 72, 90)
    cut = 44
    # Книгата легнала, гръбчето към нас: корицата отгоре (с дупката), гръбчето отпред.
    top = path([(16, 40), (64, 40), (71, 48), (9, 48), (16, 40)], closed=True)
    c.layer("paper", [group("cover", [top, fill("paper")])])
    c.layer("accent", [group("cover", [top, fill("accent", 24), stroke("accent", 2.2)])])
    c.layer("ink", [group("hole", [ellipse(40, cut, 19, 5), fill("ink")])])
    # Червейчето: излиза (разтяга се от дупката), оглежда се, прибира се наполовина и пак наднича.
    rig = c.rig(Comp.ks(p=anim((0, [40, cut, 0], "out"), (16, [40, cut - 2, 0], "soft"), (22, [40, cut, 0], "soft"), (62, [40, cut, 0], "in"),
                               (71, [40, cut + 9, 0], "out"), (82, [40, cut + 4, 0], "soft"), (90, [40, cut + 5, 0])),
                        a=(40, cut),
                        s=anim((0, [60, 0, 100], "out"), (14, [100, 106, 100], "soft"), (22, [100, 100, 100])),
                        rot=anim((20, 0, "soft"), (28, -9, "soft"), (38, -9, "soft"), (48, 8, "soft"), (56, 8, "soft"), (64, 0))))
    c.layer("accent", [group("body", [rect(40, 41, 13, 26, 6.5), fill("accent", 40), stroke("accent", 2.2)])], parent=rig)
    c.layer("paper", [group("head", [ellipse(40, 22, 21), fill("paper")])], parent=rig)
    rings = [path([(34.5, 35.5), (37, 37.3, 43, 37.3, 45.5, 35.5)]), path([(34, 41.5), (37, 43.3, 43, 43.3, 46, 41.5)])]
    c.layer("accent", [group("head", [ellipse(40, 22, 21), stroke("accent", 2.2)]),
                       group("rings", rings + [stroke("accent", 1.4)]),
                       group("feelers", [path([(36.5, 13), (33, 7.5)]), path([(43.5, 13), (47, 7.5)]), stroke("accent", 1.6)])], parent=rig)
    look = anim((20, [0, 0], "soft"), (28, [-1.2, 0], "soft"), (38, [-1.2, 0], "soft"), (48, [1.2, 0], "soft"), (56, [1.2, 0], "soft"),
                (64, [0, 0]))
    blink = anim((0, [100, 100]), (40, [100, 100], "in"), (43, [100, 10], "out"), (47, [100, 100]),
                 (74, [100, 100], "in"), (77, [100, 10], "out"), (81, [100, 100]))
    # Двете очи са на един ред — мигат заедно (една група, котвата на реда им).
    eyes = [group("blink", [rhomb(35.5, 21.5, 2.2, 1.7), rhomb(44.5, 21.5, 2.2, 1.7), fill("ink")], tr(p=(40, 21.5), a=(40, 21.5), s=blink))]
    c.layer("ink", [group("glasses", [ellipse(35.5, 21.5, 8.4), ellipse(44.5, 21.5, 8.4), path([(39.7, 21.5), (40.3, 21.5)]),
                                      stroke("ink", 1.3)]),
                    group("eyes", eyes, tr(p=look)),
                    group("smile", [path([(37.5, 27.5), (39, 29.3, 41, 29.3, 42.5, 27.5)]), stroke("ink", 1.3)]),
                    group("tips", [rhomb(32.6, 6.6, 2.3, 1.8), rhomb(47.4, 6.6, 2.3, 1.8), fill("ink")]),
                    group("stitch", cross(40, 39.5, 1.7) + [stroke("ink", 1.2)])], parent=rig)
    # Предната половина на корицата и на дупката — пред червейчето.
    lip = path([(12.5, cut), (67.5, cut), (71, 48), (9, 48), (12.5, cut)], closed=True)
    c.layer("paper", [group("lip", [lip, fill("paper")])])
    c.layer("accent", [group("lip", [lip, fill("accent", 24)]),
                       group("edge", [path([(12.5, cut), (9, 48), (71, 48), (67.5, cut)]), stroke("accent", 2.2)])])
    # Гръбчето отпред (позлатени ленти, ромбче и кръстати бодове) и предният ръб на дупката.
    front = path([(30.5, cut), (30.5, cut + 1.6, 34.8, cut + 2.5, 40, cut + 2.5), (45.2, cut + 2.5, 49.5, cut + 1.6, 49.5, cut), (30.5, cut)],
                 closed=True)
    spine = rect(40, 57.5, 64, 19, 2.5)
    c.layer("paper", [group("spine", [spine, fill("paper")])])
    c.layer("accent", [group("spine", [rect(40, 57.5, 64, 19, 2.5), fill("accent", 42), stroke("accent", 2.2)]),
                       group("bands", [path([(13, 52.5), (67, 52.5)]), path([(13, 62.5), (67, 62.5)]), stroke("accent", 1.6)])])
    c.layer("ink", [group("hole", [front, fill("ink")]), group("rhomb", [rhomb(40, 57.5, 3.4, 2.8), fill("ink")]),
                    group("x", cross(28, 57.5, 2) + cross(52, 57.5, 2) + [stroke("ink", 1.4)])])
    return c


def hold_placed():
    """Заявена книга: лентичка-разделител пада по корицата (краят ѝ — с лястовича опашка под
    книгата), книгата леко приклякка, а горе лентичката се завързва на панделка; светват ромбче
    и два бода. На мястото на отметката при успешна заявка. 1,2 s."""
    c = Comp("hold_placed", 96, 96, 72)
    rig = c.rig(Comp.ks(p=(48, 86), a=(48, 86),
                        s=anim((0, [100, 100, 100]), (18, [100, 100, 100], "out"), (21, [104, 95, 100], "soft"), (27, [100, 100, 100]))))
    cover = rect(48, 57, 46, 56, 3)
    c.layer("paper", [group("cover", [cover, fill("paper")])], parent=rig)
    c.layer("accent", [group("cover", [rect(48, 57, 46, 56, 3), fill("accent", 14), stroke("accent", 3.2)]),
                       group("spine", [path([(31, 30), (31, 84)]), stroke("accent", 2)]),
                       group("band", [path([(34, 76), (68, 76)]), stroke("accent", 1.8, 80)]),
                       group("motif", [rhomb(39.5, 56, 4.4, 3.4), rhomb(58.5, 56, 4.4, 3.4), fill("accent")])], parent=rig)
    # Лентата пада отгоре по средата на корицата.
    strip = path([(44.6, 27), (51.4, 27), (51.4, 93), (48, 89.5), (44.6, 93), (44.6, 27)], closed=True)
    drop = tr(p=anim((2, [0, -74], "in"), (17, [0, 0], "out"), (21, [0, 2.5], "soft"), (26, [0, 0])),
              o=anim((2, 0, "lin"), (6, 100)))
    knot = (48, 28)
    loop_l = tr(p=knot, a=knot, s=anim((24, [0, 0], "out"), (34, [112, 112], "soft"), (40, [100, 100])),
                rot=anim((24, 40, "out"), (36, -6, "soft"), (46, 4, "soft"), (54, 0)))
    loop_r = tr(p=knot, a=knot, s=anim((27, [0, 0], "out"), (37, [112, 112], "soft"), (43, [100, 100])),
                rot=anim((27, -40, "out"), (39, 6, "soft"), (49, -4, "soft"), (57, 0)))
    tails = [group("tl", [path([(48, 29), (44, 36, 40, 40, 36.5, 45)]), trim(anim((30, 0, "out"), (42, 100))), stroke("ink", 3.6)]),
             group("tr", [path([(48, 29), (52, 36, 56, 40, 59.5, 45)]), trim(anim((32, 0, "out"), (44, 100))), stroke("ink", 3.6)])]
    c.layer("ink", [group("strip", [strip, fill("ink")], drop)] + tails + [
        group("left", [path([(48, 28), (40, 16, 28, 15, 29, 24), (30, 31, 41, 31, 48, 28)], closed=True), stroke("ink", 3.4)], loop_l),
        group("right", [path([(48, 28), (56, 16, 68, 15, 67, 24), (66, 31, 55, 31, 48, 28)], closed=True), stroke("ink", 3.4)], loop_r),
        group("knot", [rect(48, 28, 8, 8, 2.5), fill("ink")], pop(26, knot, dur=10, peak=125))], parent=rig)
    c.layer("accent", [group("spark", [rhomb(78, 18, 5.5, 4.2), fill("accent")], pop(44, (78, 18), dur=12, peak=135)),
                       group("x1", cross(17, 22, 2.8) + [stroke("accent", 2.2)], pop(48, (17, 22), dur=10, peak=130)),
                       group("x2", cross(82, 36, 2.6) + [stroke("accent", 2.2)], pop(51, (82, 36), dur=10, peak=130))])
    return c


def renew_clock():
    """Удължен срок: стрелките на часовника се завъртат назад (два оборота, около тях — дъга
    със стрелка), после листът на календара се обръща нагоре и под него денят е отбелязан по-късно
    (ромбче в рамка от бод). За снекбара на удължаването. 1,3 s."""
    c = Comp("renew_clock", 112, 88, 78)
    cx, cy, rad = 34, 48, 24
    # Дъгата „назад“ (обратно на часовника), над часовника.
    arc = []
    for k in range(9):
        a = math.radians(-50 - 17 * k)  # от 1 часа към 10 часа (обратно на часовниковата стрелка)
        arc.append((cx + 31 * math.cos(a), cy + 31 * math.sin(a)))
    c.layer("accent", [group("arc", [path(arc), trim(anim((4, 0, "out"), (30, 100))), stroke("accent", 3.4, 85)]),
                       group("head", [path([(arc[-1][0] + 1.5, arc[-1][1] - 6.5), arc[-1], (arc[-1][0] + 6.8, arc[-1][1] + 2)]),
                                      stroke("accent", 3.4, 85)], pop(28, arc[-1], dur=8, peak=125))])
    c.layer("paper", [group("face", [ellipse(cx, cy, rad * 2), fill("paper")])])
    ticks = [rhomb(cx + 18 * math.cos(math.radians(a)), cy + 18 * math.sin(math.radians(a)), 3, 2.4) for a in (-90, 0, 90, 180)]
    c.layer("accent", [group("face", [ellipse(cx, cy, rad * 2), fill("accent", 14), stroke("accent", 4)]),
                       group("ticks", ticks + [fill("accent")])])
    c.layer("ink", [group("minute", [path([(cx, cy), (cx, cy - 16)]), stroke("ink", 3.6)],
                          tr(p=(cx, cy), a=(cx, cy), rot=anim((4, 0, "std"), (40, -720)))),
                    group("hour", [path([(cx, cy), (cx, cy - 10)]), stroke("ink", 4.4)],
                          tr(p=(cx, cy), a=(cx, cy), rot=anim((4, 120, "std"), (40, 60)))),
                    group("pin", [ellipse(cx, cy, 6), fill("ink")])])
    # Календарът: подложката с новия ден…
    x0, x1, y0, y1 = 70, 106, 28, 80
    mx, cw = (x0 + x1) / 2, x1 - x0
    sheet_h = y1 - (y0 + 9)

    def grid():
        return [rect(x0 + 8 + 10 * (i % 3), y0 + 18 + 11 * (i // 3), 5, 5, 1.2) for i in range(9)]
    c.layer("paper", [group("pad", [rect(mx, (y0 + y1) / 2, cw, y1 - y0, 3), fill("paper")])])
    # Новият срок — същият ден от седмицата, две седмици по-късно (досегашният е горе в средата).
    c.layer("muted", [group("grid", [g for i, g in enumerate(grid()) if i != 7] + [fill("muted", 70)])])
    new_day = (x0 + 18, y0 + 40)
    c.layer("accent", [group("pad", [rect(mx, (y0 + y1) / 2, cw, y1 - y0, 3), stroke("accent", 3.4)]),
                       group("day", [rhomb(new_day[0], new_day[1], 5, 4), fill("accent")], pop(52, new_day, dur=12, peak=140)),
                       group("ring", [rhomb(new_day[0], new_day[1], 9, 7), stroke("accent", 2.4)], pop(56, new_day, dur=12, peak=125))])
    # …и листът с досегашния срок: обръща се нагоре около халките и изчезва.
    flip = c.rig(Comp.ks(p=(mx, y0 + 9), a=(mx, y0 + 9),
                         s=anim((0, [100, 100, 100]), (34, [100, 100, 100], "in"), (46, [100, 0, 100], "out"), (54, [100, -40, 100]))))

    def gone():
        """Прозрачността не се наследява от родителя — всеки слой на листа избледнява сам."""
        return Comp.ks(o=anim((46, 100, "lin"), (52, 0)))
    leaf = rect(mx, y0 + 9 + sheet_h / 2, cw - 2, sheet_h, 2)
    c.layer("paper", [group("leaf", [leaf, fill("paper")])], gone(), parent=flip)
    c.layer("muted", [group("grid", [g for i, g in enumerate(grid()) if i != 1] + [fill("muted", 70)])], gone(), parent=flip)
    c.layer("accent", [group("leaf", [rect(mx, y0 + 9 + sheet_h / 2, cw - 2, sheet_h, 2), fill("accent", 10), stroke("accent", 2.8)])],
            gone(), parent=flip)
    c.layer("ink", [group("old", cross(x0 + 18, y0 + 18, 3.4) + [stroke("ink", 2.8)])], gone(), parent=flip)
    # Горната лента с халките — над всичко.
    c.layer("ink", [group("band", [rect(mx, y0 + 4.5, cw, 9, 2), fill("ink")])])
    c.layer("accent", [group("rings", [rect(x0 + 9, y0, 3.6, 9, 1.8), rect(x1 - 9, y0, 3.6, 9, 1.8), fill("accent")])])
    return c



# ---- Вълна 34 „seasons“: сезонната сцена в заглавката, още празници, рожденият ден на читалището ----

def _slim(c):
    """Закръглява числата в слоевете на [c] до 0,1 (цветовете остават) — сцените са малки
    (44 dp), а файлът става с около една пета по-малък. Връща [c]."""
    def walk(node):
        if isinstance(node, dict):
            for k, v in node.items():
                if k == "c" and node.get("ty") in ("fl", "st"):
                    continue
                node[k] = walk(v)
            return node
        if isinstance(node, list):
            return [walk(v) for v in node]
        if isinstance(node, float):
            v = round(node, 1)
            return int(v) if v == int(v) else v
        return node
    c.layers = walk(c.layers)
    return c


def _tr(p=None, a=None, s=None, rot=None, o=None):
    """Преобразуване на група само с дадените полета (останалите — по подразбиране): по-малък файл."""
    t = {"ty": "tr"}
    for key, v in (("p", p), ("a", a), ("s", s), ("r", rot), ("o", o)):
        if v is not None:
            t[key] = v if isinstance(v, dict) else static(list(v) if isinstance(v, tuple) else v)
    return t


def _path_data(points, closed=False):
    """Данните на пътя ({c, v, i, o}) — за ключовите кадри на форма (_morph)."""
    return path(points, closed)["ks"]["k"]


def _morph(*keys, ease="soft"):
    """Път, който се променя: (кадър, точки) — всички с еднакъв брой върхове (затворени)."""
    k = []
    for i, (t, pts) in enumerate(keys):
        kf = {"t": t, "s": [_path_data(pts, closed=True)]}
        if i < len(keys) - 1:
            x1, y1, x2, y2 = EASE[ease]
            kf["o"] = {"x": [x1], "y": [y1]}
            kf["i"] = {"x": [x2], "y": [y2]}
        k.append(kf)
    return {"ty": "sh", "ks": {"a": 1, "k": k}}


def _smooth(pts):
    """Гладка крива през точките (Catmull-Rom → кубични сегменти) във формата на path()."""
    out = [pts[0]]
    for i in range(len(pts) - 1):
        p0 = pts[i - 1] if i > 0 else pts[i]
        p1, p2 = pts[i], pts[i + 1]
        p3 = pts[i + 2] if i + 2 < len(pts) else p2
        out.append((p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6,
                    p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6, p2[0], p2[1]))
    return out


def _leaf_shape(length, width, x=0, y=0, deg=0):
    """Продълговато листо с основа в (x, y), завъртяно на [deg] (0 — връх нагоре) — за венеца,
    китката и стъблата. Завъртяно направо в точките — без преобразуване (по-малък файл)."""
    h, w = length, width / 2
    a = math.radians(deg)
    ca, sa = math.cos(a), math.sin(a)

    def at(p):
        return tuple(v for i in range(0, len(p), 2) for v in (x + p[i] * ca - p[i + 1] * sa, y + p[i] * sa + p[i + 1] * ca))
    return path([at(p) for p in [(0, 0), (w * 1.3, -h * 0.3, w, -h * 0.8, 0, -h), (-w, -h * 0.8, -w * 1.3, -h * 0.3, 0, 0)]], closed=True)


def _snowflake(cx, cy, rad, branches=True):
    """Снежинка от шевицата: шест рамена, по средата — чертички „V“, на върха — ромбче."""
    lines, tips = [], []
    for k in range(6):
        a = math.radians(-90 + 60 * k)
        ca, sa = math.cos(a), math.sin(a)
        lines.append(path([(cx, cy), (cx + rad * ca, cy + rad * sa)]))
        if branches:
            mx, my = cx + rad * 0.55 * ca, cy + rad * 0.55 * sa
            for side in (-1, 1):
                b = a + side * math.radians(45)
                lines.append(path([(mx, my), (mx + rad * 0.32 * math.cos(b), my + rad * 0.32 * math.sin(b))]))
        tips.append((cx + rad * ca, cy + rad * sa))
    return lines, tips


def season_winter():
    """Зима: голяма снежинка от шевицата се завърта и се изрисува, около нея падат и застават
    малки снежинки, отдолу — снежна пряспа; накрая звездичките трепват веднъж. 1,2 s."""
    c = Comp("winter", 96, 96, 72)
    drift = path([(4, 92), (16, 82, 30, 82, 42, 86), (54, 80, 76, 79, 92, 88), (92, 92), (4, 92)], closed=True)
    c.layer("white", [group("drift", [drift, fill("white")], tr(o=anim((0, 0, "lin"), (14, 100))))])
    c.layer("muted", [group("edge", [path([(4, 92), (16, 82, 30, 82, 42, 86), (54, 80, 76, 79, 92, 88)]),
                                     trim(anim((0, 0, "out"), (18, 100))), stroke("muted", 2, 60)])])
    cx, cy = 46, 42
    lines, tips = _snowflake(cx, cy, 27)
    spin = tr(p=(cx, cy), a=(cx, cy), s=anim((0, [30, 30], "out"), (24, [108, 108]), (32, [100, 100])),
              rot=anim((0, -90, "out"), (32, 0)))
    c.layer("ink", [group("flake", lines + [trim(anim((2, 0, "out"), (26, 100))), stroke("ink", 3.2)], spin)])
    c.layer("accent", [group("tips", [rhomb(x, y, 3.6, 2.8) for x, y in tips] + [fill("accent")], pop(22, (cx, cy), dur=12, peak=112)),
                       group("heart", [rhomb(cx, cy, 6, 6), fill("accent")], pop(18, (cx, cy), dur=12, peak=135))])
    small = [(14, 18, 6), (82, 20, 7), (80, 62, 5.5), (16, 62, 5)]
    flakes = []
    for i, (x, y, rad) in enumerate(small):
        t0 = 6 + 7 * i
        ls, _ = _snowflake(x, y, rad, branches=False)
        sway = 5 if i % 2 == 0 else -5
        flakes.append(group("s%d" % i, ls + [stroke("accent", 2.2)],
                            tr(p=anim((t0, [x - sway, y - 26], "soft"), (t0 + 18, [x + sway, y - 8], "soft"), (t0 + 32, [x, y])),
                               a=(x, y), rot=anim((t0, -120, "out"), (t0 + 32, 0)),
                               s=anim((t0 + 32, [100, 100], "soft"), (t0 + 37, [125, 125], "soft"), (t0 + 42, [100, 100])),
                               o=anim((t0, 0, "lin"), (t0 + 6, 100)))))
    c.layer("accent", flakes)
    return _slim(c)


def _falling_leaf(c, role, vein_role, start, end, t0, t1, rot0, rot1, k=0.48):
    """Яворово листо, което пада от [start] в [end], полюшвайки се (между t0 и t1)."""
    (x0, y0), (x1, y1) = start, end
    mx, my = (x0 + x1) / 2, (y0 + y1) / 2
    rig = c.rig(Comp.ks(
        p=anim((t0, [x0, y0, 0], "soft"), (t0 + (t1 - t0) * 0.35, [mx + 14, y0 + (y1 - y0) * 0.35, 0], "soft"),
               (t0 + (t1 - t0) * 0.7, [mx - 10, y0 + (y1 - y0) * 0.72, 0], "soft"), (t1, [x1, y1, 0])),
        rot=anim((t0, rot0, "soft"), (t0 + (t1 - t0) * 0.35, rot0 + 50, "soft"), (t0 + (t1 - t0) * 0.7, rot1 - 30, "soft"),
                 (t1, rot1)),
        o=anim((max(0, t0 - 8), 0, "lin"), (t0, 100))))
    outline, tips = _maple_outline(0, 0, k)
    c.layer(role, [group("leaf", [outline, fill(role)])], parent=rig)
    veins = [path([(0, 3), t]) for t in tips] + [path([(0, 3), (0.3, 8)])]
    c.layer(vein_role, [group("veins", veins + [stroke(vein_role, 1.6, 85)])], parent=rig)
    return rig


def season_autumn():
    """Есен: от яворовата клонка се откъсват две листа (червено и бордо), полюшват се и лягат
    на земята; златното остава на клонката и кимва. 1,4 s."""
    c = Comp("autumn", 96, 96, 84)
    c.layer("muted", [group("ground", [path([(6, 90), (30, 86, 66, 86, 90, 90)]), trim(anim((30, 0, "out"), (50, 100))),
                                       stroke("muted", 2, 55)])])
    branch = [path([(2, 14), (26, 8, 54, 8, 80, 18)]), path([(40, 10), (46, 4)]), path([(64, 13), (68, 24)])]
    c.layer("muted", [group("branch", branch + [trim(anim((0, 0, "out"), (14, 100))), stroke("muted", 3)])])
    # Златното листо — на клонката (с дръжката нагоре): изскача и кимва с вятъра.
    hang = c.rig(Comp.ks(p=(68, 24), rot=anim((10, 0, "soft"), (36, 14, "soft"), (56, -8, "soft"), (72, 4, "soft"), (84, 0)),
                         s=anim((4, [0, 0, 100], "out"), (14, [110, 110, 100]), (20, [100, 100, 100]))))
    outline, tips = _maple_outline(0, 0, 0.5)
    down = tr(p=(0, 10), rot=180)
    veins = [path([(0, 3), t]) for t in tips]
    c.layer("muted", [group("stalk", [path([(0, 0), (0, 8)]), stroke("muted", 1.8)])], parent=hang)
    c.layer("accent", [group("leaf", [outline, fill("accent")], down)], parent=hang)
    c.layer("paper", [group("veins", veins + [stroke("paper", 1.6, 85)], down)], parent=hang)
    _falling_leaf(c, "red", "paper", (22, 18), (28, 78), 8, 64, -30, -24)
    _falling_leaf(c, "ink", "accent", (48, 14), (66, 80), 20, 78, 20, 30)
    return _slim(c)


def _snowdrop(c, base, top, flower, t0, size=1.0, mirror=False, bud=False):
    """Кокиче: стъблото расте от [base] през [top] и се извива към цвета в [flower]; цветът
    (три бели листенца под зелена шапчица) изскача затворен и се разтваря."""
    bx, by = base
    tx, ty = top
    fx, fy = flower
    stem = path([(bx, by), (bx, by - (by - ty) * 0.5, tx, ty + 10, tx, ty), (tx, ty - 6, fx, fy - 8, fx, fy)])
    draw = trim(anim((t0, 0, "out"), (t0 + 20, 100)))
    c.layer("green", [group("stem", [stem, draw, stroke("green", 2.6 * size)]),
                      group("leaf", [_leaf_shape(30 * size, 7 * size, bx, by, 18 if mirror else -18), fill("green")],
                            _tr(p=(bx, by), a=(bx, by), s=anim((t0 + 4, [0, 0], "out"), (t0 + 18, [100, 100]))))])
    rig = c.rig(Comp.ks(p=(fx, fy), s=anim((t0 + 16, [0, 0, 100], "out"), (t0 + 26, [100 * size, 100 * size, 100])),
                        rot=anim((t0 + 26, 0, "soft"), (t0 + 44, -8 if mirror else 8, "soft"), (t0 + 58, 0))))
    petal = path([(0, 2), (6, 5, 7, 14, 0, 19), (-7, 14, -6, 5, 0, 2)], closed=True)

    def petals(paint):
        # Пъпката (bud) — само средното листенце, затворено.
        gs = []
        for name, rot in ((("m", 0),) if bud else (("l", -1), ("r", 1), ("m", 0))):
            gs.append(group(name, [petal, paint],
                            _tr(rot=anim((t0 + 24, rot * 4, "out"), (t0 + 44, rot * 38))) if rot else _tr(s=None if bud else (86, 92))))
        return gs
    c.layer("muted", petals(stroke("muted", 1.6, 70)), parent=rig)
    c.layer("white", petals(fill("white")), parent=rig)
    c.layer("green", [group("cap", [ellipse(0, 1, 6, 5), fill("green")])], parent=rig)


def season_spring():
    """Пролет: от земята израстват две кокичета и една пъпка, белите цветове изскачат затворени
    и се разтварят; отгоре трепва златно слънчице-ромбче. 1,3 s."""
    c = Comp("spring", 96, 96, 78)
    c.layer("muted", [group("ground", [path([(6, 90), (34, 86, 62, 86, 90, 90)]), trim(anim((0, 0, "out"), (16, 100))),
                                       stroke("muted", 2, 55)])])
    _snowdrop(c, (30, 90), (30, 30), (42, 36), 4)
    _snowdrop(c, (62, 90), (62, 42), (50, 50), 12, size=0.86, mirror=True)
    _snowdrop(c, (78, 90), (80, 60), (88, 64), 18, size=0.72, bud=True)
    c.layer("accent", [group("sun", [rhomb(16, 16, 6, 5), fill("accent")], pop(40, (16, 16), dur=12, peak=135)),
                       group("x", cross(70, 16, 2.6) + cross(14, 50, 2.2) + [stroke("accent", 2)], tr(o=anim((46, 0, "lin"), (52, 100))))])
    return _slim(c)


def _sunflower(c, cx, cy, rad, t0, stem_to, leaf_side=1):
    """Слънчоглед: стъбло с листо и глава (листенца-ромбове около тъмна среда с бодове), която
    е обърната настрани и се завърта към слънцето."""
    sx, sy = stem_to
    c.layer("green", [group("stem", [path([(sx, sy), (sx, sy - (sy - cy) * 0.5, cx - 2, cy + rad, cx, cy)]),
                                     trim(anim((t0, 0, "out"), (t0 + 16, 100))), stroke("green", 3)]),
                      group("leaf", [_leaf_shape(18, 10), fill("green")],
                            tr(p=(sx, sy - (sy - cy) * 0.45), a=(0, 0), rot=55 * leaf_side,
                               s=anim((t0 + 8, [0, 0], "out"), (t0 + 20, [100, 100]))))])
    rig = c.rig(Comp.ks(p=(cx, cy),
                        s=anim((t0 + 10, [0, 0, 100], "out"), (t0 + 18, [34, 96, 100], "std"), (t0 + 30, [34, 100, 100], "soft"),
                               (t0 + 50, [106, 100, 100], "soft"), (t0 + 58, [100, 100, 100])),
                        rot=anim((t0 + 10, -24, "soft"), (t0 + 50, 4, "soft"), (t0 + 60, 0))))
    # Листенцата — една звезда с 12 върха (по-малък файл от 12 отделни ромба).
    star = []
    for k in range(24):
        a = math.radians(15 * k)
        rr = rad if k % 2 == 0 else rad * 0.52
        star.append((rr * math.cos(a), rr * math.sin(a)))
    # Истинските цветове на слънчогледа (роли „yellow“ и „brown“) — не тези на палитрата.
    c.layer("yellow", [group("petals", [path(star + [star[0]], closed=True), fill("yellow")])], parent=rig)
    c.layer("brown", [group("heart", [ellipse(0, 0, rad), fill("brown")])], parent=rig)
    d = rad * 0.2
    c.layer("yellow", [group("seeds", cross(0, 0, d * 0.7) + [ellipse(0, 0, rad * 0.62), stroke("yellow", 1.3, 70)])], parent=rig)


def season_summer():
    """Лято: в ъгъла изгрява жълто слънце с лъчи от шевицата, а два слънчогледа израстват и
    обръщат главите си към него; земята е златна линия от палитрата. 1,3 s."""
    c = Comp("summer", 96, 96, 78)
    c.layer("accent", [group("ground", [path([(6, 90), (34, 86, 62, 86, 90, 90)]), trim(anim((0, 0, "out"), (14, 100))),
                                        stroke("accent", 2, 60)])])
    sx, sy = 80, 15
    rays = []
    for k in range(8):
        a = math.radians(45 * k)
        rays.append(path([(sx + 10 * math.cos(a), sy + 10 * math.sin(a)), (sx + 15 * math.cos(a), sy + 15 * math.sin(a))]))
    c.layer("yellow", [group("sun", [ellipse(sx, sy, 13), fill("yellow")], pop(0, (sx, sy), dur=14, peak=120)),
                       group("rays", rays + [stroke("yellow", 2.4)],
                             tr(p=(sx, sy), a=(sx, sy), rot=anim((6, -45, "out"), (40, 0)), o=anim((6, 0, "lin"), (14, 100))))])
    _sunflower(c, 34, 38, 18, 4, (32, 90), leaf_side=1)
    _sunflower(c, 64, 56, 12, 14, (66, 90), leaf_side=-1)
    return _slim(c)



def _flag_band(x0, x1, top, height, amp, phase):
    """Една ивица на знамето: горният и долният ръб са вълна, която расте от пилона навън."""
    n = 4

    def edge(y):
        pts = []
        for k in range(n):
            x = x0 + (x1 - x0) * k / (n - 1)
            f = (x - x0) / (x1 - x0)
            pts.append((x, y + amp * f * math.sin(2 * math.pi * f * 1.1 - phase)))
        return pts
    upper = _smooth(edge(top))
    lower = _smooth(list(reversed(edge(top + height))))
    return [upper[0]] + upper[1:] + [lower[0]] + lower[1:] + [upper[0]]


def tricolor():
    """3 март: на пилона със златен връх се развява трикольорът — бяло, зелено, червено (цветовете
    на знамето, не на палитрата); вълната затихва и знамето остава леко развято. 1,4 s."""
    c = Comp("tricolor", 96, 96, 84)
    c.layer("muted", [group("pole", [path([(20, 12), (20, 92)]), trim(anim((0, 0, "out"), (14, 100))), stroke("muted", 3.4)]),
                      group("base", [path([(10, 92), (30, 92)]), stroke("muted", 3, 70)])])
    c.layer("accent", [group("finial", [rhomb(20, 9, 5.5, 4), fill("accent")], pop(8, (20, 9), dur=12, peak=135))])
    x0, x1, top, hh = 21, 88, 18, 15
    waves = [(0, 0.0, 0.0), (20, 9.0, 0.8), (40, 7.0, 3.0), (62, 5.0, 5.2), (84, 3.0, 7.4)]
    unfurl = tr(p=(x0, top), a=(x0, top), s=anim((4, [0, 100], "out"), (26, [100, 100])))
    roles = ("white", "green", "red")
    for i, role in enumerate(roles):
        keys = [(t, _flag_band(x0, x1, top + hh * i, hh, amp, ph)) for t, amp, ph in waves]
        c.layer(role, [group(role, [_morph(*keys), fill(role)], unfurl)])
    # Тънък контур — бялата ивица върху светлата хартия.
    outline = [(t, _flag_band(x0, x1, top, hh * 3, amp, ph)) for t, amp, ph in waves]
    c.layer("muted", [group("edge", [_morph(*outline), stroke("muted", 1.4, 60)], unfurl)])
    return _slim(c)


def gergyovden():
    """Гергьовден: зелен венец от листа се сплита лист по лист, по него разцъфват червени и бели
    цветчета, а в средата му се люлее люлка — все по-тихо, докато застане. 1,4 s."""
    c = Comp("gergyovden", 96, 96, 84)
    cx, cy, rad = 48, 48, 36
    c.layer("green", [group("vine", [ellipse(cx, cy, rad * 2), trim(anim((0, 0, "out"), (22, 100))), stroke("green", 2.2)])])
    n = 12
    # Листата — на два пъти (през едно), всяко легнало по венеца.
    for half in (0, 1):
        leaves = []
        for k in range(half, n, 2):
            a = -90 + 360 * k / n
            x, y = cx + rad * math.cos(math.radians(a)), cy + rad * math.sin(math.radians(a))
            leaves.append(_leaf_shape(16, 9, x, y, a + 160))
        t0 = 6 + 8 * half
        c.layer("green", [group("leaves%d" % half, leaves + [fill("green")],
                                tr(p=(cx, cy), a=(cx, cy), s=anim((t0, [80, 80], "out"), (t0 + 14, [100, 100])),
                                   rot=anim((t0, -30, "out"), (t0 + 14, 0)), o=anim((t0, 0, "lin"), (t0 + 6, 100))))])
    spots = [(cx + rad * math.cos(math.radians(-45 + 90 * k)), cy + rad * math.sin(math.radians(-45 + 90 * k))) for k in range(4)]

    def blooms(ks, paint):
        return [group("f%d" % k, [rhomb(spots[k][0], spots[k][1], 5, 5), paint], pop(26 + 4 * k, spots[k], dur=10, peak=135)) for k in ks]
    c.layer("muted", blooms((1, 3), stroke("muted", 1.4, 60)))
    c.layer("white", blooms((1, 3), fill("white")))
    c.layer("red", blooms((0, 2), fill("red")))
    # Люлката: въженцата от горния ръб на венеца и седалка с бодове; люлее се около (48, 18).
    swing = c.rig(Comp.ks(p=(48, 18), a=(48, 18), rot=anim((20, 0, "soft"), (32, 22, "soft"), (46, -16, "soft"), (58, 10, "soft"),
                                                             (70, -5, "soft"), (84, 0))))
    c.layer("muted", [group("ropes", [path([(40, 18), (38, 60)]), path([(56, 18), (58, 60)]),
                                      trim(anim((10, 0, "out"), (24, 100))), stroke("muted", 1.8)])], parent=swing)
    c.layer("accent", [group("seat", [rect(48, 62, 28, 5, 2), fill("accent")], pop(20, (48, 62), dur=10, peak=120))], parent=swing)
    c.layer("ink", [group("x", cross(42, 62, 1.6) + cross(48, 62, 1.6) + cross(54, 62, 1.6) + [stroke("ink", 1.4)],
                          tr(o=anim((26, 0, "lin"), (30, 100))))], parent=swing)
    c.layer("accent", [group("knot", [rhomb(48, 14, 4, 3.2), fill("accent")], pop(14, (48, 14), dur=10, peak=135))])
    return _slim(c)


def enyovden():
    """Еньовден: китка билки — стръкчетата израстват, разцъфват златен звъника и бял равнец,
    червен конец увива китката, а накрая по нея проблясва роса. 1,4 s."""
    c = Comp("enyovden", 96, 96, 84)
    knot = (48, 68)
    tops = [(22, 26), (34, 14), (50, 10), (64, 18), (76, 30), (40, 30), (58, 34)]
    stems = [path([knot, (knot[0], knot[1] - 18, x, y + 16, x, y)]) for x, y in tops]
    c.layer("green", [group("stems", stems + [trim(anim((0, 0, "out"), (22, 100))), stroke("green", 2.2)]),
                      group("tail", [path([(44, 68), (40, 90)]), path([(48, 68), (48, 92)]), path([(52, 68), (56, 90)]), stroke("green", 2.2)])])
    leaves = [_leaf_shape(12, 6, x, y, rot) for x, y, rot in [(34, 52, -50), (60, 50, 50), (28, 42, -35), (68, 42, 40), (46, 46, -10)]]
    c.layer("green", [group("leaves", leaves + [fill("green")], tr(p=(48, 50), a=(48, 50), s=anim((10, [60, 60], "out"), (24, [100, 100])),
                                                                     o=anim((10, 0, "lin"), (16, 100))))])
    gold = []
    for i, (x, y) in enumerate([tops[1], tops[3], tops[5]]):
        # Звъника: звездичка с пет върха.
        pts = [(x + (6 if k % 2 == 0 else 2.6) * math.cos(math.radians(-90 + 36 * k)),
                y + (6 if k % 2 == 0 else 2.6) * math.sin(math.radians(-90 + 36 * k))) for k in range(10)]
        gold.append(group("z%d" % i, [path(pts + [pts[0]], closed=True), fill("accent")], pop(22 + 4 * i, (x, y), dur=12, peak=130)))
    c.layer("accent", gold)
    heads = [tops[0], tops[2], tops[4], tops[6]]

    def yarrow(paint):
        # Всички глави на равнеца — в една група (по-малък файл): разцъфват заедно над китката.
        dots = [ellipse(x + dx, y + dy, 5) for x, y in heads for dx, dy in ((0, -2), (-3.4, 2), (3.4, 2))]
        return [group("yarrow", dots + [paint], pop(26, (48, 26), dur=14, peak=112))]
    c.layer("muted", yarrow(stroke("muted", 1.2, 65)))
    c.layer("white", yarrow(fill("white")))
    wrap = [path([(42, 64), (54, 67)]), path([(42, 68), (54, 71)]), path([(42, 72), (54, 75)])]
    c.layer("red", [group("tie", wrap + [{"ty": "tm", "s": static(0), "e": anim((24, 0, "lin"), (40, 100)), "o": static(0), "m": 2},
                                         stroke("red", 2.6)])])
    # Росата: златна капчица проблясва на листото.
    c.layer("accent", [group("dew", [rhomb(64, 45, 3.4, 2.6), fill("accent")], pop(56, (64, 45), dur=14, peak=150))])
    return _slim(c)


def nikulden():
    """Никулден: шаран с шевица по люспите изскача от водата в дъга, опашката му трепва, от водата
    пръскат капки; накрая рибката стои над вълните. 1,3 s."""
    c = Comp("nikulden", 96, 96, 78)
    waves = []
    for i, y in enumerate((80, 88)):
        pts = [(8 + 10 * k, y + (2.4 if k % 2 else -2.4)) for k in range(9)]
        waves.append(group("w%d" % i, [path(_smooth(pts)), trim(anim((4 * i, 0, "out"), (4 * i + 18, 100))), stroke("muted", 2.4, 75 - 15 * i)]))
    c.layer("muted", waves)
    drops = [(30, 70, 14), (38, 64, 17), (24, 64, 20)]
    c.layer("accent", [group("d%d" % i, [ellipse(x, y, 4.2), fill("accent", 80)],
                             tr(p=anim((t, [x, y + 10], "out"), (t + 12, [x, y]), (t + 24, [x - 2, y + 12])), a=(x, y),
                                o=anim((t, 0, "lin"), (t + 3, 100), (t + 16, 100, "lin"), (t + 24, 0))))
                       for i, (x, y, t) in enumerate(drops)])
    fish = c.rig(Comp.ks(p=anim((0, [26, 86, 0], "out"), (16, [42, 40, 0], "soft"), (30, [52, 46, 0], "soft"), (42, [48, 50, 0], "soft"),
                                (56, [50, 48, 0])),
                         a=(50, 48), rot=anim((0, -55, "out"), (16, -18, "soft"), (30, 8, "soft"), (44, -3, "soft"), (56, 0)),
                         o=anim((0, 0, "lin"), (6, 100))))
    tail = tr(p=(33, 48), a=(33, 48), rot=anim((16, 0, "soft"), (24, 16, "soft"), (32, -12, "soft"), (40, 9, "soft"), (48, -5, "soft"), (58, 0)))
    body = path([(80, 48), (71, 32, 47, 30, 32, 46), (32, 50), (47, 66, 71, 64, 80, 48)], closed=True)
    tailp = path([(35, 48), (17, 35), (22, 48), (17, 61), (35, 48)], closed=True)
    fin = path([(50, 34), (56, 24), (64, 33), (50, 34)], closed=True)
    c.layer("ink", [group("tail", [tailp, fill("ink")], tail), group("fin", [fin, fill("ink")]), group("body", [body, fill("ink")])], parent=fish)
    zig = [(42, 48)] + [(42 + 4 * k, 45 if k % 2 else 51) for k in range(1, 7)] + [(66, 48)]
    c.layer("accent", [group("band", [path(zig), trim(anim((22, 0, "out"), (44, 100))), stroke("accent", 2)]),
                       group("dots", [rhomb(48, 39, 2.4, 2), rhomb(58, 38, 2.4, 2), rhomb(48, 57, 2.4, 2), rhomb(58, 58, 2.4, 2), fill("accent")],
                             _tr(o=anim((40, 0, "lin"), (46, 100)))),
                       group("gill", [path([(66, 38), (63, 44, 63, 52, 66, 58)]), stroke("accent", 1.8)])], parent=fish)
    c.layer("paper", [group("eye", [ellipse(72, 44, 6.5), fill("paper")])], parent=fish)
    c.layer("ink", [group("pupil", [ellipse(72.6, 44, 3), fill("ink")])], parent=fish)
    return _slim(c)


def _quill(c, keys, scale=100):
    """Перото: бяло перо със златна тръбичка; върхът му (0, 0) следва [keys] — (кадър, x, y)."""
    t0, t1 = keys[0][0], keys[-1][0]
    wiggle = [(t, -4 if i % 2 else 3, "soft") for i, t in enumerate(range(t0, t1 - 8, 10))] + [(t1, 0)]
    rig = c.rig(Comp.ks(p=anim(*[(t, [x, y, 0], "lin") for t, x, y in keys]), rot=anim(*wiggle),
                        s=(scale, scale), o=anim((t0, 0, "lin"), (t0 + 5, 100))))
    vane = path([(4, -6), (10, -22, 22, -34, 34, -42), (28, -30, 18, -14, 4, -6)], closed=True)
    c.layer("muted", [group("vane", [vane, stroke("muted", 1.4, 80)])], parent=rig)
    c.layer("white", [group("vane", [vane, fill("white")])], parent=rig)
    c.layer("muted", [group("barbs", [path([(12, -12), (20, -18)]), path([(16, -20), (25, -26)]), path([(22, -28), (30, -34)]),
                                      stroke("muted", 1, 70)])], parent=rig)
    c.layer("accent", [group("shaft", [path([(0, 0), (6, -9), (34, -42)]), stroke("accent", 1.8)])], parent=rig)
    return rig


def _writing(segments, t0, t1, gap=3):
    """Разпределя кадрите [t0, t1] между пътищата по дължината им; връща (трим за всеки път,
    ключовите кадри на перото по пътищата)."""
    lengths = [len(_along(seg, 0.5)) * 0.5 for seg in segments]
    total = sum(lengths)
    span = (t1 - t0) - gap * (len(segments) - 1)
    trims, keys = [], []
    t = t0
    for seg, ln in zip(segments, lengths):
        d = max(4, round(span * ln / total))
        trims.append(trim(anim((t, 0, "lin"), (t + d, 100))))
        m = max(2, d // 7)
        pts = _along(seg, ln / m)
        keys.append((t, seg[0][0], seg[0][1]))
        for k, (x, y, _) in enumerate(pts[1:-1] if len(pts) > 2 else [], start=1):
            keys.append((t + round(d * k / (len(pts) - 1)), x, y))
        end = seg[-1][-2:]
        keys.append((t + d, end[0], end[1]))
        t += d + gap
    # Без два ключа в един кадър.
    clean = []
    for k in keys:
        if clean and k[0] <= clean[-1][0]:
            continue
        clean.append(k)
    return trims, clean


def _candle(c, x, base, t0, h=30, w=12):
    """Свещ: бяло тяло на златна поставка, фитилът се запалва — пламъкът изскача, трепва, а
    около него се разлива мека светлина."""
    top = base - h
    c.layer("accent", [group("glow", [ellipse(x, top - 8, 34, 38), fill("accent", 16)],
                             tr(p=(x, top - 8), a=(x, top - 8), s=anim((t0 + 6, [30, 30], "out"), (t0 + 22, [100, 100])),
                                o=anim((t0 + 6, 0, "lin"), (t0 + 14, 100))))])
    c.layer("muted", [group("wax", [rect(x, base - h / 2, w, h, 2), stroke("muted", 1.6, 80)])])
    c.layer("white", [group("wax", [rect(x, base - h / 2, w, h, 2), fill("white")])])
    c.layer("accent", [group("holder", [ellipse(x, base + 1, w + 14, 6), fill("accent")])])
    c.layer("ink", [group("wick", [path([(x, top), (x, top - 4)]), stroke("ink", 1.6)])])
    flame = path([(x, top - 18), (x + 5, top - 11, x + 5, top - 5, x, top - 4), (x - 5, top - 5, x - 5, top - 11, x, top - 18)], closed=True)
    core = path([(x, top - 12), (x + 2.4, top - 8, x + 2.4, top - 5, x, top - 4.5), (x - 2.4, top - 5, x - 2.4, top - 8, x, top - 12)],
                closed=True)
    lit = tr(p=(x, top - 4), a=(x, top - 4),
             s=anim((t0, [0, 0], "out"), (t0 + 8, [120, 130], "soft"), (t0 + 14, [92, 96], "soft"), (t0 + 20, [104, 106], "soft"),
                    (t0 + 26, [100, 100])),
             rot=anim((t0 + 8, 0, "soft"), (t0 + 14, -6, "soft"), (t0 + 20, 4, "soft"), (t0 + 26, 0)))
    c.layer("accent", [group("flame", [flame, fill("accent")], lit)])
    c.layer("red", [group("core", [core, fill("red", 85)], lit)])


def enlighteners():
    """1 ноември: свещта се запалва, а перо изписва три реда по листа до нея. 1,4 s."""
    c = Comp("enlighteners", 96, 96, 84)
    sheet = path([(40, 42), (82, 38), (84, 84), (42, 88), (40, 42)], closed=True)
    c.layer("paper", [group("sheet", [sheet, fill("paper")])])
    c.layer("muted", [group("sheet", [sheet, stroke("muted", 1.8, 80)])])
    lines = []
    for i, (y, x1) in enumerate(((54, 74), (64, 76), (74, 64))):
        pts = [(46 + 4 * k, y - 0.35 * k + (-1.6 if k % 2 else 1.6)) for k in range(int((x1 - 46) / 4) + 1)]
        lines.append(_smooth(pts))
    trims, keys = _writing(lines, 18, 70)
    c.layer("ink", [group("l%d" % i, [path(seg), tm, stroke("ink", 2)]) for i, (seg, tm) in enumerate(zip(lines, trims))])
    _candle(c, 20, 86, 0, h=34, w=13)
    keys = [(10, keys[0][1] + 10, keys[0][2] - 14)] + keys + [(keys[-1][0] + 12, keys[-1][1] + 4, keys[-1][2] - 4)]
    _quill(c, keys, scale=66)
    return _slim(c)


def _digit(ch, x, y):
    """Цифрите на „1922“ (височина 40) като един непрекъснат щрих, с център (x, y) — за перото."""
    if ch == "1":
        pts = [(-6, -12), (3, -20), (3, 20)]
    elif ch == "9":
        pts = [(8.5, -9), (8.5, -14, 4.5, -18, 0, -18), (-4.5, -18, -8.5, -14, -8.5, -9), (-8.5, -4, -4.5, -0.5, 0, -0.5),
               (4.5, -0.5, 8.5, -4, 8.5, -9), (8.5, 4, 5, 16, -6, 20)]
    else:
        pts = [(-8, -11), (-7, -17, -3, -20, 1, -20), (6, -20, 9, -16, 9, -11), (9, -4, -2, 4, -9, 20), (10, 20)]
    return [tuple(v + (x if i % 2 == 0 else y) for i, v in enumerate(p)) for p in pts]


def chitalishte_birthday():
    """Рожденият ден на читалището (17 декември 1922): перо изписва „1922“, под годината се
    изтегля златна линия с ромбче, а свещта до нея се запалва. 1,5 s."""
    c = Comp("chitalishte_birthday", 192, 96, 90)
    digits = [_digit(ch, x, 48) for ch, x in zip("1922", (66, 92, 120, 148))]
    trims, keys = _writing(digits, 6, 62, gap=2)
    c.layer("ink", [group("d%d" % i, [path(seg), tm, stroke("ink", 4.6)]) for i, (seg, tm) in enumerate(zip(digits, trims))])
    under = [(52, 80), (82, 76, 132, 84, 164, 78)]
    c.layer("accent", [group("line", [path(under), trim(anim((58, 0, "out"), (80, 100))), stroke("accent", 2.6)]),
                       group("rhomb", [rhomb(108, 79, 4.5, 3.6), fill("accent")], pop(72, (108, 79), dur=12, peak=135)),
                       group("x", cross(48, 22, 3) + cross(168, 18, 3) + [stroke("accent", 2)], _tr(o=anim((74, 0, "lin"), (80, 100))))])
    _candle(c, 24, 88, 56, h=38, w=14)
    first = keys[0]
    keys = [(0, first[1] + 18, first[2] - 22)] + [(max(k[0], 1), k[1], k[2]) for k in keys]
    last = keys[-1]
    keys.append((last[0] + 16, 160, 66))
    _quill(c, keys, scale=90)
    return _slim(c)


# ---- Вълна 34 „reader“: именният ден на читателя, серията на четене, читателското дръвче ----

def _grow(t0, pivot, dur=12, peak=118):
    """Като pop(), но само с мащаба (от 0 и без това не се вижда) — по-малък файл."""
    return tr(p=pivot, a=pivot, s=anim((t0, [0, 0], "out"), (t0 + dur * 0.6, [peak, peak]), (t0 + dur, [100, 100])))


def name_day_geranium():
    """Именният ден на читателя („Моето“): китка здравец — три стръка израстват, кръглите листа
    се разтварят, цветовете (червени, с бяло сърце) изскачат един след друг, а накрая лентата се
    завързва на панделка и краищата ѝ се развиват надолу. 1,4 s."""
    c = Comp("name_day_geranium", 96, 96, 84)
    c.layer("accent", [group("halo", [ellipse(48, 50, 84, 78), fill("accent", 12)],
                             tr(p=(48, 50), a=(48, 50), s=anim((46, [70, 70], "out"), (70, [100, 100])),
                                o=anim((46, 0, "lin"), (58, 100))))])
    stems = [path([(45, 90), (47, 74, 36, 54, 30, 40)]), path([(48, 91), (48, 70, 48, 50, 48, 28)]),
             path([(51, 90), (49, 74, 60, 54, 66, 40)])]
    c.layer("accent", [group("stems", stems + [trim(anim((0, 0, "out"), (20, 100))), stroke("accent", 2.4)])])
    # Листата на здравеца — кръгли, с три жилки от дръжката; разтварят се от стръка.
    leaves = []
    for i, (x, y, rot) in enumerate([(37, 63, -30), (59, 63, 30), (41, 52, -20), (56, 51, 24)]):
        veins = [path([(0, 6), (0, -5)]), path([(0, 4), (-5, -2)]), path([(0, 4), (5, -2)])]
        t0 = 10 + 3 * i
        leaves.append(group("l%d" % i, [ellipse(0, 0, 15, 13)] + veins + [fill("accent", 30), stroke("accent", 1.5)],
                            tr(p=(x, y), a=(0, 6), rot=rot, s=anim((t0, [0, 0], "out"), (t0 + 8, [112, 112]), (t0 + 12, [100, 100])))))
    c.layer("accent", leaves)
    # Цветовете: чадърче от пет венчелистчета около бяло сърце.
    blooms, hearts = [], []
    for i, (x, y) in enumerate([(30, 38), (48, 26), (66, 38)]):
        t0 = 22 + 5 * i
        petals = [ellipse(x + 5.2 * math.cos(math.radians(a)), y + 5.2 * math.sin(math.radians(a)), 7) for a in range(-90, 270, 72)]
        blooms.append(group("b%d" % i, petals + [fill("red")], _grow(t0, (x, y), dur=14, peak=122)))
        hearts.append(group("h%d" % i, [ellipse(x, y, 4.2), fill("white")], _grow(t0 + 4, (x, y), dur=10)))
    c.layer("red", blooms)
    c.layer("white", hearts)
    # Лентата: краищата се развиват надолу от възела.
    tails = [path([(48, 72), (45, 80, 40, 86, 37, 93)]), path([(48, 72), (51, 80, 56, 86, 59, 93)])]
    c.layer("ink", [group("tails", tails + [trim(anim((46, 0, "out"), (66, 100))), stroke("ink", 3)])])
    bow = [path([(48, 72), (42, 63, 33, 64, 35, 71), (37, 77, 44, 75, 48, 72)], closed=True),
           path([(48, 72), (54, 63, 63, 64, 61, 71), (59, 77, 52, 75, 48, 72)], closed=True)]
    c.layer("ink", [group("bow", bow + [fill("ink")],
                          tr(p=(48, 72), a=(48, 72), s=anim((40, [0, 30], "out"), (50, [116, 104]), (56, [100, 100])),
                             rot=anim((40, -10, "soft"), (50, 4, "soft"), (58, 0))))])
    c.layer("accent", [group("knot", [rhomb(48, 72, 3.8, 3.2), fill("accent")], _grow(48, (48, 72), dur=10, peak=135)),
                       group("ends", [rhomb(37, 93, 2.4, 2), rhomb(59, 93, 2.4, 2), fill("accent")], _grow(64, (48, 93), dur=10))])
    return c


# Кадрите, в които пламъкът на кандилото е достигнал степен 1–4 (ReadingStreak.stage) — маркерите
# „flame_1“ … „flame_4“; приложението спира там (KANDILO_STAGE_FRAMES в ReadingFlame.kt).
KANDILO_STAGE_FRAMES = [26, 46, 66, 88]


def reading_kandilo():
    """Серията на четене: кандило на верижки — фитилът пламва, а пламъкът (червен, с топло бяло
    сърце) расте на степени (една седмица, 2–3, 4–7, от 8 нагоре; маркерите flame_1 … flame_4) и
    трепва при всяка; на последната около него светват искри. Чашата е с шевица от ромбчета.
    Платното е тясно (64 × 96) — кандилото го запълва и се подрежда до текста. 1,5 s."""
    c = Comp("reading_kandilo", 64, 96, 90)
    for i, f in enumerate(KANDILO_STAGE_FRAMES):
        c.marker("flame_%d" % (i + 1), f)
    f1, f2, f3, f4 = KANDILO_STAGE_FRAMES
    cx = 32
    sizes = [60, 80, 100, 120]
    c.layer("muted", [group("hook", [ellipse(cx, 5, 6), stroke("muted", 1.6)]),
                      group("chains", [path([(cx, 8), (cx - 15, 46)]), path([(cx, 8), (cx + 15, 46)]),
                                       stroke("muted", 1.6, dash=(2.6, 2.4))])])
    # Сиянието и пламъкът са закачени за фитила: растат с него и трепват заедно.
    scale = anim((0, [0, 0], "out"), (8, [42, 54]), (14, [36, 40], "soft"), (20, [62, 66], "soft"), (f1, [sizes[0]] * 2),
                 (f1 + 4, [sizes[0]] * 2, "out"), (f2 - 8, [sizes[1] + 4, sizes[1] + 12], "soft"), (f2, [sizes[1]] * 2),
                 (f2 + 4, [sizes[1]] * 2, "out"), (f3 - 8, [sizes[2] + 4, sizes[2] + 12], "soft"), (f3, [sizes[2]] * 2),
                 (f3 + 4, [sizes[2]] * 2, "out"), (f4 - 10, [sizes[3] + 4, sizes[3] + 14], "soft"), (f4, [sizes[3]] * 2))
    flicker = anim((0, 0, "soft"), (10, -6, "soft"), (18, 5, "soft"), (f1, 0, "soft"), (f2 - 6, -5, "soft"), (f2, 0, "soft"),
                   (f3 - 6, 5, "soft"), (f3, 0, "soft"), (f4 - 8, -5, "soft"), (f4, 0))
    wick = c.rig(Comp.ks(p=(cx, 45), a=(0, 0), s=scale, rot=flicker))
    c.layer("accent", [group("glow", [ellipse(0, -11, 34, 38), fill("accent", 18)])], parent=wick)
    outer = path([(0, 0), (-8, 0, -9, -11, 0, -24), (9, -11, 8, 0, 0, 0)], closed=True)
    inner = path([(0, -1), (-4, -1, -4.5, -6, 0, -12), (4.5, -6, 4, -1, 0, -1)], closed=True)
    c.layer("red", [group("flame", [outer, fill("red")])], parent=wick)
    c.layer("white", [group("core", [inner, fill("white", 90)])], parent=wick)
    # Чашата: стъкло (бледо злато), ръбът и шевицата от ромбчета; отдолу — дръжката с ромбче.
    bowl = path([(cx - 16, 46), (cx - 16, 62, cx - 8, 72, cx, 72), (cx + 8, 72, cx + 16, 62, cx + 16, 46), (cx - 16, 46)], closed=True)
    c.layer("accent", [group("bowl", [bowl, fill("accent", 18)]),
                       group("rim", [bowl, path([(cx, 72), (cx, 80)]), stroke("accent", 2.4)]),
                       group("drop", [rhomb(cx, 85, 5, 3.6), fill("accent")])])
    c.layer("ink", [group("band", [rhomb(x, 57, 3.4, 2.8) for x in (cx - 8, cx, cx + 8)] + [fill("ink")])])
    # Искрите около пламъка — само на последната степен (8 и повече седмици).
    sparks = [group("s%d" % i, [rhomb(x, y, 2.6, 2), fill("accent")], _grow(f4 - 8 + 2 * i, (x, y), dur=8, peak=140))
              for i, (x, y) in enumerate([(cx - 14, 26), (cx + 14, 26), (cx - 9, 13), (cx + 9, 13)])]
    c.layer("accent", sparks)
    return c


TREE_LEAVES = 24


def _lin(*keys):
    """Линейни ключови кадри (кадър, стойност) — без кривите на смекчаване (по-малък файл)."""
    return {"a": 1, "k": [{"t": t, "s": r(v) if isinstance(v, (list, tuple)) else [r(v)]} for t, v in keys]}


def reading_tree():
    """„Моята година“: читателското дръвче — от земята израства фиданка на явор и с всяка
    прочетена книга ѝ пониква ново листо (злато и червено, като есенен явор); клоните излизат
    преди листата си. Листата поникват през равни кадри: маркерът leaf_first е кадърът, в който
    първото е цяло, leaf_last — последното (24-ото); приложението спира на листото за броя книги
    (24 и повече — цялото дърво). 1,5 s."""
    c = Comp("reading_tree", 120, 120, 90)
    root, top = (60, 110), (60, 28)
    branches = [((60, 90), (42, 80)), ((60, 84), (79, 74)), ((60, 74), (37, 62)), ((60, 68), (83, 56)),
                ((60, 56), (41, 44)), ((60, 50), (78, 38))]

    def heading(dx, dy):
        return math.degrees(math.atan2(dx, -dy))

    # Листата по реда, в който поникват: двете на фиданката, по три на всеки клон, четири на върха.
    # Листата сочат навън и нагоре (не надолу): по клона — накъдето расте, отстрани — по-изправени.
    leaves = [((60, 97), -45, None), ((60, 95), 45, None)]
    for b, ((bx, by), (tx, ty)) in enumerate(branches):
        h = heading(tx - bx, ty - by)
        side = 1 if tx > bx else -1
        for t, turn in ((0.45, -35 * side), (0.75, 30 * side), (1.0, -10 * side)):
            rot = max(-80, min(80, h + turn))
            leaves.append(((round(bx + (tx - bx) * t), round(by + (ty - by) * t)), rot, b))
    leaves += [((60, 30), 0, None), ((59, 36), -45, None), ((61, 36), 45, None), ((60, 44), 70, None)]
    assert len(leaves) == TREE_LEAVES
    # Всяко листо изскача за [grow] кадъра — точно до началото на следващото: в кадъра на N-тата
    # книга N-тото листо е цяло, а (N+1)-вото още не е тръгнало.
    first, step = 14, 3
    grow = step
    appear = [first + step * k for k in range(TREE_LEAVES)]
    c.marker("leaf_first", appear[0] + grow)
    c.marker("leaf_last", appear[-1] + grow)

    c.layer("muted", [group("ground", [path([(24, 110), (40, 104, 80, 104, 96, 110), (24, 110)], closed=True), fill("muted", 30)])])
    # Тичащ бод по земята.
    c.layer("accent", [group("stitches", [path([(34, 110), (86, 110)]), stroke("accent", 2.4, 80, dash=(4, 4))])])
    # Стъблото расте нагоре точно колкото да стигне следващия клон, преди той да излезе.
    length = root[1] - top[1]
    keys = [(0, 0), (first, (root[1] - 97 + 3) / length * 100)]
    starts = []
    for b, ((bx, by), _) in enumerate(branches):
        # Клонът излиза заедно с първото си листо (не по-рано — без голи клонки между книгите).
        start = min(appear[k] for k, leaf in enumerate(leaves) if leaf[2] == b)
        starts.append(start)
        keys.append((start, min(100, (root[1] - by + 3) / length * 100)))
    keys.append((appear[-4] - 2, 100))
    c.layer("muted", [group("trunk", [path([root, (59, 86, 61, 58, top[0], top[1])]), trim(_lin(*keys)), stroke("muted", 4.2)])])
    # Клоните — един път след друг (подрязване „поред“, m = 2): всеки излиза за [grow] кадъра.
    lengths = [math.hypot(tx - bx, ty - by) for (bx, by), (tx, ty) in branches]
    total = sum(lengths)
    keys, done = [(0, 0)], 0.0
    for s0, ln in zip(starts, lengths):
        keys.append((s0, done / total * 100))
        done += ln
        keys.append((s0 + grow, done / total * 100))
    twig_trim = {"ty": "tm", "s": static(0), "e": _lin(*keys), "o": static(0), "m": 2}
    c.layer("muted", [group("twigs", [path([base, tip]) for base, tip in branches] + [twig_trim, stroke("muted", 2.6)])])
    # Листото: три дяла като на явора (широки странични дялове), с дръжката в началото на
    # координатите (расте от клона).
    # Без имена и без криви на смекчаване (линейно за 7 кадъра) — 24 листа в малък файл.
    shape = path([(0, 0), (-5, -3), (-8, -9), (-3, -8), (0, -14), (3, -8), (8, -9), (5, -3), (0, 0)], closed=True)
    by_role = {"accent": [], "red": []}
    for k, ((x, y), rot, _) in enumerate(leaves):
        role = "red" if k % 3 == 1 else "accent"
        t0 = appear[k]
        t = {"ty": "tr", "p": static([x, y]), "r": static(round(rot)),
             "s": {"a": 1, "k": [{"t": t0, "s": [0, 0]}, {"t": t0 + grow, "s": [100, 100]}]}}
        by_role[role].append({"ty": "gr", "it": [shape, t], "np": 1})
    c.layer("red", [group("leaves", by_role["red"] + [fill("red")])])
    c.layer("accent", [group("leaves", by_role["accent"] + [fill("accent")])])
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
    ("brand", maple_leaf),
    ("ensembles", bagpipe),
    ("ensembles", drum),
    ("states", library_owl),
    ("books", book_shelf),
    ("scan", barcode_sweep),
    ("scan", barcode_success),
    ("feedback", envelope_seal),
    ("gallery", photo_develop),
    ("loans", return_stamp),
    ("loans", hourglass_running),
    ("loans", hourglass_overdue),
    ("loans", card_issue),
    ("refresh", shevitsa_row),
    ("loading", page_flip),
    ("celebrate", milestone_confetti),
    ("holiday", survachka),
    ("holiday", martenitsa),
    ("holiday", easter_egg),
    ("holiday", letters_day),
    ("holiday", christmas_star),
    ("settings", reading_lamp_on),
    ("settings", reading_lamp_off),
    ("quiz", quiz_kaval),
    ("quiz", quiz_jug),
    ("quiz", quiz_wreath),
    ("newspaper", newspaper_press),
    ("timeline", timeline_quill),
    ("onboarding", door_open),
    ("onboarding", book_flight),
    ("onboarding", horo_ring),
    ("membership", handshake_heart),
    ("embroidery", needle_knot),
    ("books", bookworm),
    ("books", hold_placed),
    ("loans", renew_clock),
    ("season", season_autumn),
    ("season", season_winter),
    ("season", season_spring),
    ("season", season_summer),
    ("holiday", tricolor),
    ("holiday", gergyovden),
    ("holiday", enyovden),
    ("holiday", nikulden),
    ("holiday", enlighteners),
    ("holiday", chitalishte_birthday),
    ("reader", name_day_geranium),
    ("reader", reading_kandilo),
    ("reader", reading_tree),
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
