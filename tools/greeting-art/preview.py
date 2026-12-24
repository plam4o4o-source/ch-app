# Данните за прегледа на всички картички с истинските текстове: out/preview.json (празници по дати, после имени дни).
import json, re, datetime as dt, pathlib
here = pathlib.Path(__file__).parent; root = here.parent.parent
src = (root / "tools/generate_namedays.py").read_text(encoding="utf-8")
C = {}
exec(src[src.index("C = {"):src.index("\n}", src.index("C = {")) + 2], C); C = C["C"]
E27 = dt.date(2027, 5, 2)
MOV = {"todorovden": -43, "lazarovden": -8, "tsvetnitsa": -7, "easter": 0, "zhivopriemen": 5, "tomina": 7, "spasovden": 39, "all_saints": 56, "bg_saints": 63}
M = "ЯНУАРИ ФЕВРУАРИ МАРТ АПРИЛ МАЙ ЮНИ ЮЛИ АВГУСТ СЕПТЕМВРИ ОКТОМВРИ НОЕМВРИ ДЕКЕМВРИ".split()
OCC = dict(spring="03-20", summer="06-21", autumn="09-23", winter="12-22", new_year="01-01", liberation="03-03", labour="05-01", gergyovden="05-06", may24="05-24", unification="09-06", independence="09-22", easter="05-02", christmas_eve="12-24", christmas="12-25", levski_birth="07-18", enlighteners="11-01", children_book="04-02", book_day="04-23", children_day="06-01", jordan="01-06", babinden="01-21", trifon="02-14", baba_marta="03-01", lazarovden="04-24", tsvetnitsa="04-25", forgiveness="03-14", ascension="06-10", enyovden="06-24", ilinden="07-20", assumption="08-15", dimitrovden="10-26", nikulden="12-06", ignazhden="12-20", chitalishte_birthday="12-17")
raw = {h["title"]: h for h in json.loads((root / "tools/namedays-imenata.json").read_text(encoding="utf-8"))}
L = {"custom": "ОБИЧАЯТ", "feast": "ПРАЗНИКЪТ", "name": "ИМЕТО", "season": "СЕЗОНЪТ"}
T = {x["key"]: x for f in ("namedays-1", "namedays-2") for x in json.loads((here / f"texts/{f}.json").read_text(encoding="utf-8"))}
O = {x["key"]: x for x in json.loads((here / "texts/occasions.json").read_text(encoding="utf-8"))}
out = []
def add(x, md, kind, feast="", names=None):
    d, m = int(md[3:]), int(md[:2])
    fact = x["factBg"] + (f" Празнуват {', '.join(names)} и други." if names else "")
    art = {"chitalishte_birthday": "birthday"}.get(x["art"], x["art"])
    out.append(dict(id=f"{kind}-{x['key']}", md=md, art=art, feast=feast, initial=names[0][0] if names else "105", date=f"{d} {M[m-1]}",
                    demo=dict(h=x["titleBg"], w=x["wishBg"].replace("\n", "<br>"), q=1 if "\n" in x["wishBg"] else 0, l=fact, label=L[x["label"]]), note=x["note"]))
for k, md in sorted(OCC.items(), key=lambda t: t[1]): add(O[k], md, "praznik")
nd = []
for k, (i, bg, _, names) in C.items():
    md = k if k[0].isdigit() else (E27 + dt.timedelta(MOV[k])).strftime("%m-%d")
    nd.append((md, i, bg, names.split()))
for md, i, bg, names in sorted(nd): add(T[i], md, "imen", bg, names)
(here / "out").mkdir(exist_ok=True)
(here / "out/preview.json").write_text(json.dumps(out, ensure_ascii=False), encoding="utf-8")
have = {p.stem for p in (here / "art").glob("*.js")}
print(len(out), "липсващи рисунки:", sorted({x["art"] for x in out} - have))
