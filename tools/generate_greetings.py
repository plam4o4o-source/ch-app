# -*- coding: utf-8 -*-
# Генератор на текстовете на честитките (shared/.../domain/occasion/CardTextsData.kt) от
# tools/greeting-art/texts/*.json: списък от {key, titleBg, titleEn, wishBg, wishEn, label (custom|feast|name|season),
# factBg, factEn, art, sources, note}. namedays*.json са именните дни (key — id от NameDaysData.kt или дата „ММ-ДД“),
# останалите — празниците (key — Occasion.id); запис с "nameday": true е имен ден и в друг файл.
# Един ключ в два файла: approved.json (одобрените) е с предимство.
#
#   python3 tools/generate_greetings.py                    # само одобрените (note започва с „одобрен“)
#   python3 tools/generate_greetings.py --all              # всички — след одобрението; липсващ ден е грешка
#   python3 tools/generate_greetings.py --texts ПАПКА      # текстовете от друга папка (заедно с тези тук)
#   python3 tools/generate_greetings.py --all --partial    # всички готови; за липсващите остават общите низове
#
# Преди това — рисунките: node tools/greeting-art/export.js (проверява се, че всяка рисунка я има).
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
FONTS = ["cormorant_garamond_semibold", "cormorant_garamond_italic", "raleway_regular"]
# Най-много знаци — картичката ги събира и с дълъг личен ред и шест имена.
LIMITS = {"titleBg": 40, "titleEn": 40, "wishBg": 125, "wishEn": 125, "factBg": 170, "factEn": 190}
LABELS = {"custom", "feast", "name", "season"}
# Рисунката на рождения ден на читалището е „birthday“ и когато текстът я нарича по ключа си.
ART_ALIAS = {"chitalishte_birthday": "birthday"}


def known_keys():
    cards = open(SHARED + "GreetingCards.kt", encoding="utf-8").read()
    ids = set(re.findall(r'"([a-z0-9_]+)"', cards[cards.index("val IDS"):cards.index("fun available")]))
    ids.add("chitalishte_birthday")
    rows = re.findall(r'^    "([^|"]+)\|([^|]+)\|', open(SHARED + "NameDaysData.kt", encoding="utf-8").read(), re.M)
    return ids, {i for _, i in rows}, dict(rows)


def load(dirs, ids, days, dates):
    entries, errors = {}, []
    files = [f for d in dirs for f in sorted(glob.glob(d + "/*.json"))]
    for path in sorted(files, key=lambda f: os.path.basename(f) == "approved.json"):  # одобрените — последни
        name = os.path.basename(path)
        for e in json.load(open(path, encoding="utf-8")):
            nameday = name.startswith("namedays") or e.get("nameday") is True
            key = dates.get(e["key"], e["key"]) if nameday else e["key"]
            if key not in (days if nameday else ids):
                errors.append("%s: непознат ключ „%s“" % (name, e["key"]))
                continue
            old = entries.get((nameday, key))
            if old and name != "approved.json":
                errors.append("%s: „%s“ вече е в %s" % (name, key, old[0]))
            entries[(nameday, key)] = (name, dict(e, key=key))
    return entries, errors


def main():
    args = sys.argv[1:]
    dirs = [DIR]
    if "--texts" in args:
        dirs.insert(0, args[args.index("--texts") + 1])
    everything, partial = "--all" in args, "--partial" in args
    ids, days, dates = known_keys()
    entries, errors = load(dirs, ids, days, dates)
    if not everything:
        entries = {k: v for k, v in entries.items() if v[1].get("note", "").strip().lower().startswith("одобрен")}
    cmaps = [(n, set(TTFont("app/src/main/res/font/%s.ttf" % n).getBestCmap())) for n in FONTS]
    wishes, rows, no_art = {}, [], {}
    # В реда на календара: празниците — по GreetingCards.IDS, именните дни — по датите.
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
    have = {k for n, k in entries if not n}, {k for n, k in entries if n}
    missing = sorted(ids - {"nameday"} - have[0]), sorted(days - have[1])
    print("%d празника (липсват %d), %d именни дни (липсват %d)" % (len(have[0]), len(missing[0]), len(have[1]), len(missing[1])))
    if everything:
        for title, m in zip(("празници", "именни дни"), missing):
            if m:
                print("  без текст — %s: %s" % (title, ", ".join(m)))
        if any(missing) and not partial:
            errors.append("има дни без текст (--partial — остават с общите низове)")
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
    ] + ['    "%s",' % esc(r) for r in rows] + [
        ")",
        "",
        "/** Има ли всеки празник и имен ден свой текст (иначе за липсващите са общите низове на приложението). */",
        "internal const val CARD_TEXTS_COMPLETE: Boolean = %s" % ("false" if any(missing) else "true"),
    ]
    open(OUT, "w", encoding="utf-8").write("\n".join(out) + "\n")


main()
