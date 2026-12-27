# -*- coding: utf-8 -*-
# Генератор на текстовете на честитките (shared/.../domain/occasion/CardTextsData.kt) от
# tools/greeting-art/texts/*.json (одобрени от собственика на 24.12.2026): списък от {key, titleBg, titleEn,
# wishBg, wishEn, label (custom|feast|name|season), factBg, factEn, art, sources, note}. namedays*.json са именните
# дни (key — id от NameDaysData.kt), останалите — празниците (key — Occasion.id). Нов ред в пожеланието — стих,
# в заглавието — нарочно пренасяне (иначе е на един ред, ако се събира).
# Всеки празник от GreetingCards.IDS и всеки имен ден трябва да има текст, а всяка рисунка — да е изнесена.
#
# Изпълнение от корена (след node tools/greeting-art/export.js, ако има нова рисунка):
#   python3 tools/generate_greetings.py
import glob
import json
import os
import re
import sys

from fontTools.ttLib import TTFont

DIR = "tools/greeting-art/texts"
OUT = "shared/src/main/kotlin/org/chyavorec/domain/occasion/CardTextsData.kt"
SHARED = "shared/src/main/kotlin/org/chyavorec/domain/occasion/"
RAW = "app/src/main/res/raw/greet_%s.txt"
FONTS = ["cormorant_garamond_semibold", "cormorant_garamond_italic", "sofia_sans_regular"]
# Най-много знаци — картичката ги събира и с дълъг личен ред и шест имена.
LIMITS = {"titleBg": 40, "titleEn": 40, "wishBg": 125, "wishEn": 125, "factBg": 170, "factEn": 190}
LABELS = {"custom", "feast", "name", "season"}
# Рисунката на рождения ден на читалището е „birthday“ и когато текстът я нарича по ключа си.
ART_ALIAS = {"chitalishte_birthday": "birthday"}


def known_keys():
    """(поводите с картичка, именните дни) — от самия код."""
    cards = open(SHARED + "GreetingCards.kt", encoding="utf-8").read()
    ids = set(re.findall(r'"([a-z0-9_]+)"', cards[cards.index("val IDS"):cards.index("fun available")]))
    ids.add("chitalishte_birthday")  # там е ChitalishteBirthday.ID
    days = re.findall(r'^    "[^|"]+\|([^|]+)\|', open(SHARED + "NameDaysData.kt", encoding="utf-8").read(), re.M)
    return ids, days


def main():
    ids, days = known_keys()
    entries, errors = {}, []
    for path in sorted(glob.glob(DIR + "/*.json")):
        name = os.path.basename(path)
        nameday = name.startswith("namedays")
        for e in json.load(open(path, encoding="utf-8")):
            if e["key"] not in (days if nameday else ids):
                errors.append("%s: непознат ключ „%s“" % (name, e["key"]))
            elif (nameday, e["key"]) in entries:
                errors.append("%s: „%s“ вече е в %s" % (name, e["key"], entries[(nameday, e["key"])][0]))
            else:
                entries[(nameday, e["key"])] = (name, e)
    missing = sorted(ids - {k for n, k in entries if not n}), [d for d in days if (True, d) not in entries]
    for title, m in zip(("празници", "именни дни"), missing):
        if m:
            errors.append("без текст — %s: %s" % (title, ", ".join(m)))
    cmaps = [(n, set(TTFont("app/src/main/res/font/%s.ttf" % n).getBestCmap())) for n in FONTS]
    wishes, rows, no_art = {}, [], {}
    for (nameday, key), (name, e) in sorted(entries.items()):
        where = "%s „%s“" % (name, key)
        for f, limit in LIMITS.items():
            t = e.get(f, "")
            if not t.strip() or t != t.strip():
                errors.append("%s: празно поле или интервал в края — %s" % (where, f))
            if len(t) > limit:
                errors.append("%s: %s е %d знака (най-много %d)" % (where, f, len(t), limit))
            if "|" in t or "\t" in t or ("\n" in t and not f.startswith(("wish", "title"))):
                errors.append("%s: непозволен знак в %s" % (where, f))
            for font, cmap in cmaps:
                bad = sorted({c for c in t if c != "\n" and ord(c) not in cmap})
                if bad:
                    errors.append("%s: %s — няма ги в %s: %s" % (where, f, font, " ".join(bad)))
        for f in ("wishBg", "wishEn"):
            if e.get(f) in wishes:
                errors.append("%s: същото пожелание като %s" % (where, wishes[e[f]]))
            wishes[e.get(f)] = where
        if e.get("label") not in LABELS:
            errors.append("%s: етикет „%s“" % (where, e.get("label")))
        art = e.get("art", "")
        if not os.path.exists(RAW % art):
            art = ART_ALIAS.get(art, art)
        if not os.path.exists(RAW % art):
            no_art.setdefault(art, []).append(key)
        rows.append("|".join(["n" if nameday else "o", key, e["titleBg"], e["titleEn"], e["wishBg"], e["wishEn"],
                              e["label"].upper(), e["factBg"], e["factEn"], art]))
    if no_art:
        errors.append("няма рисунка (node tools/greeting-art/export.js): " + "; ".join("%s ← %s" % (a, ", ".join(k)) for a, k in sorted(no_art.items())))
    if errors:
        print("ГРЕШКИ:\n  " + "\n  ".join(errors), file=sys.stderr)
        sys.exit(1)
    esc = lambda t: t.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$").replace("\n", "\\n")
    out = [
        "package org.chyavorec.domain.occasion",
        "",
        "// Генерирано от tools/generate_greetings.py — не се редактира на ръка.",
        "// Ред: o (празник) или n (имен ден) | ключ | заглавие bg | en | пожелание bg | en | вид на факта | факт bg | en | рисунка.",
        "internal val CARD_TEXT_ROWS: List<String> = listOf(",
    ] + ['    "%s",' % esc(r) for r in rows] + [")"]
    open(OUT, "w", encoding="utf-8").write("\n".join(out) + "\n")
    print("%d празника и %d именни дни" % (len(ids), len(days)))


main()
