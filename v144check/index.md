# Emulator check of wave 26 (aa31b92f, the 1.2.44 candidate); A/B steps against main 474be274 (release 1.2.43)

TEMPORARY check on debug/w26-check: the merged wave 26, aa31b92f on claude/charming-rubin-3lzor2 (the 1.2.44
candidate), built as prodRelease (minified) x86_64 with a throwaway key (`app.apk`, org.chyavorec.app); A/B steps
against main 474be27 = release 1.2.43 (`app-base.apk`, org.chyavorec.app.b). No app code is changed.

- `w26a33` / `w26a36x` (`shots/tour/<step>/`, `shots/w26/`, `frames/`): 1 guest „Моето“ and its tiles (invitation, not
  „Сесията е изтекла“); 2 gallery album counts while the photos are probed, after force-stop + relaunch (screen
  recording 15/s and OCR of the counts) and after `am kill`; 3 „За читалището“ counters as stat cards; 4 article pill
  (hide / return / end), paragraphs, drop cap, the last line; 8 timeline stitches; 9 palette / theme change with the
  circular reveal (recordings at 20/s in `frames/`, a screencap burst in `shots/theme/`); 10 catalogue search typing;
  on API 33 the guest and gallery steps again on 1.2.43 (`guest-base`, `gal-base-*`).
- `w26b33` / `w26b36x`: 5 English — every screen (`tour/en-light`), the Cyrillic texts per screen (`cyr-en-light.txt`),
  font scale 1.5 English (`tour/font150-en`); 6 tablet Home 800x1280 dp and 1280x800 dp (`tour/tablet-*`).
- `w26w33` / `w26w36x` (`shots/widget/`): 7 both widgets pinned from Settings; the opening-hours line, the alarm
  (`dumpsys alarm`), the device clock across Monday 16:30, a jump to Tuesday 07:59 → 08:00, Friday 16:00; English,
  dark. The device clock is set back from the runner's clock at the end.

## Runs and parts

debug/w26-check (runs in runs.txt, latest 46503888653 @ 2f64e45). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x (API 36). Screenshots are JPEG, scaled down; sheets/ = contact sheets; frames/ = frames of screen recordings. The full test of 1.2.43: [../v143full/index.md](../v143full/index.md).

| part | status |
|---|---|
| w26a33 | COMPLETE; part=w26a33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w26a36x | COMPLETE; part=w26a36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w26b33 | COMPLETE; part=w26b33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w26b36x | COMPLETE; part=w26b36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w26w33 | COMPLETE; part=w26w33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w26w36x | COMPLETE; part=w26w36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest)
1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest)
app-base.apk 4701886 bytes
app.apk 4763554 bytes
helper.apk 21019 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 3944530 | 7729148
res | 421300 | 798540
resources.arsc | 320464 | 320464
assets/dexopt | 22205 | 22205
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5730 | 25296
META-INF | 847 | 1288
TOTAL (entries) | 4737067 | 8947885

## w26a33

```
part w26a33; APK: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
base APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
installed:  versionCode=2000400 minSdk=26 targetSdk=37  versionName=1.2.44 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3316 ms
## 1-new. Guest, never signed in: „Моето“, its tiles „Моите книги“ / „Моето членство“ and the history link
CAP guest-new/01-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
GUEST new Моето: tiles with '· след вход': text="Срокове и удължаване · след вход" text="Статус и валидност · след вход" 
GUEST new Моето texts: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" text="Искам да прочета" text="Книги, които искаш да вземеш" text="Моето членство" text="Статус и валидност · след вход" text="Моето" content-desc="Търсене" text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
CAP guest-new/01b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP guest-new/02-loans: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш книгите си · След вход тук са заетите ти  · Вход · Читателският номер и ПИН-ът  · Назад · Моите книги
GUEST new Моите книги: invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Моите книги" 
CAP guest-new/02b-loans-2: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш книгите си · След вход тук са заетите ти  · Вход · Читателският номер и ПИН-ът  · Назад · Моите книги
CAP guest-new/03-membership: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш членството · След вход тук е членството т · Вход · Читателският номер и ПИН-ът  · Назад · Моето членство
GUEST new Моето членство: invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Моето членство" 
CAP guest-new/04-history: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш прочетенот · След вход тук е историята на · Вход · Читателският номер и ПИН-ът  · Назад · Прочетени книги
GUEST new history (deep link my/history): invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш прочетеното" text="След вход тук е историята на четенето ти, подобни книги и читателският дневник — оценките остават само на телефона." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Прочетени книги" 
CAP guest-new/05-loans-link: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш книгите си · След вход тук са заетите ти  · Вход · Читателският номер и ПИН-ът  · Назад · Моите книги
GUEST new loans (deep link my/loans): invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Моите книги" 
## 2-new. Gallery on a fresh install: the album counts while the photos are probed (every 2 s for ~25 s), albums 1 and 3, the viewer
GALLERY new first counts (2540 ms after the screen opened): [9 4 6 7 6 6]
GALLERY new albums: text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Галерия" 
GALLERY new counts at +7 s: [9 4 4 7 6 6]
GALLERY new counts at +11 s: [9 4 4 7 6 6]
GALLERY new counts at +15 s: [9 4 4 7 6 6]
GALLERY new counts at +19 s: [9 4 4 7 6 6]
GALLERY new counts at +23 s: [9 4 4 7 6 6]
GALLERY new counts at +27 s: [9 4 4 7 6 6]
GALLERY new counts at +31 s: [9 4 4 7 6 6]
GALLERY new counts at +35 s: [9 4 4 7 6 6]
GALLERY new counts at +39 s: [9 4 4 7 6 6]
GALLERY new counts at +43 s: [9 4 4 7 6 6]
ALBUM new 1: 'text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" '; visible cells 9
VIEWER new album 1: text="1 / 9"
GALLERY new counts after album 1: [9 4 4 7 6 6]
ALBUM new 3: 'content-desc="Снимка 1" content-desc="Клуб народни танци — групова снимка" content-desc="Ради Мирчев — ръководител" '; visible cells 4
VIEWER new album 3: text="1 / 4"
GALLERY new counts after album 3: [9 4 4 7 6 6]
GALLERY new: FATAL(any process)=0 of the app=0 ANR=0
## 2b-new. Force-stop and relaunch: Gallery and album 1 must show the corrected counts at once (screen recording 15/s, OCR of the counts)
GALLERY-PD new: app pid 9118 (new process after force-stop)
REC gal-pd-new: 23 frames at 15/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/15 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
GALLERY-PD new counts in the dump after the recording (~5 s): [9 4 4 7 6 6]
OCR gal-pd-new (frame:counts read, 10 frames/s from 0.3 s before the tap): f001: f002: f003: f004: f005: f006: f007: f008: f009: f010: f011:9 f012:4 f013:9,4,4,7,6,6 f014:9,4,7,6 f015:9,4,7,6 
REC gal-pd-album-new: 12 frames at 10/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/10 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
GALLERY-PD new album 1: visible cells 9; text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" 
GALLERY-PD new viewer album 1: text="1 / 9"
## 2c-new. Process killed in the background (am kill) and the viewer restored: page counter
GALLERY-PK new viewer before: text="2 / 9  ·  Сградата на читалището в Яворец"
GALLERY-PK new: process after am kill: ''
GALLERY-PK new viewer after the restore: text="2 / 9  ·  Сградата на читалището в Яворец"; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" c
GALLERY-PD new: FATAL(any process)=0 of the app=0 ANR=0
## 3. „За читалището“ (About): the counters as separate stat cards
CAP about/01-top: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Народно читалище · с. Яворец · „Васил Левски – 1922“ За нас · Народно читалище „Васил Левс · 1922 · Година на основаване · 104
CAP about/02-counters: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Народно читалище · с. Яворец · „Васил Левски – 1922“ За нас · Народно читалище „Васил Левс · 1922 · Година на основаване · 104
ABOUT counters (1 swipes): counter-like nodes: 4|  [[53,432][909,521]] text='„Васил Левски – 1922“ За нас' clickable=false|  [[53,560][1027,873]] text='Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител' clickable=false|  [[90,955][221,1044]] text='1922' clickable=false|  [[90,1210][257,1299]] text='7200+' clickable=false|
CAP about/03-counters-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Народно читалище „Васил Левс · 1922 · Година на основаване · 104 · Години история · 7200+
CAP about/04-counters-3: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | 7200+ · Тома в библиотеката · 2 · Активни групи · Нашата мисия · Какво представляваме
ABOUT: FATAL(any process)=0 of the app=0 ANR=0
## 4. Article: the action pill hides on reading down and returns on scroll up and at the end; paragraphs, drop cap, the last line
ARTICLE (the longest in news.json): https://chyavorec.org/news/chetem-zaedno-madrostta-na-pokoleniyata
CAP article/01-top: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL top: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 4; lowest text node above the pill ends at y=2337 ('ния, разкази и откъси от литературни произведения.'), gap to the pill -178 px; text nodes overlapping the pill: 1 → [2157-2337] В рамките на събитието ще се потопим в с
CAP article/02-down: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=10 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a short scroll down: pill HIDDEN (buttons in the dump: 0, on screen: 0); long text nodes (paragraphs) on screen: 6; lowest text node ends at y=2337 of 2400
CAP article/03-up: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a short scroll up: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 5; lowest text node above the pill ends at y=2255 ('ния, разкази и откъси от литературни произведения.'), gap to the pill -96 px; text nodes overlapping the pill: 1 → [1942-2255] В рамките на събитието ще се потопим в с
CAP article/04-slow-down: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a slow drag down (~192 px in 2.5 s): pill HIDDEN (buttons in the dump: 0, on screen: 0); long text nodes (paragraphs) on screen: 5; lowest text node ends at y=2337 of 2400
PILL after a tiny drag up (72 px): pill HIDDEN (buttons in the dump: 0, on screen: 0); long text nodes (paragraphs) on screen: 5; lowest text node ends at y=2337 of 2400
CAP article/05-slow-up: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a slow drag up (240 px): pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 4; lowest text node above the pill ends at y=2337 ('ния, разкази и откъси от литературни произведения.'), gap to the pill -178 px; text nodes overlapping the pill: 1 → [2039-2337] В рамките на събитието ще се потопим в с
CAP article/06-end: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн · Каним всички участници да се
PILL at the end (6 flings): pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 6; lowest text node above the pill ends at y=2022 (' любовта към книгите остава жива през целия живот.'), gap to the pill 137 px; text nodes overlapping the pill: 0
CAP article/07-end-up: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Инициативата е посветена на  · В рамките на събитието ще се · Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат
PILL a bit above the end: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 7; lowest text node above the pill ends at y=2168 ('заслужават да бъдат споделяни и предавани нататък.'), gap to the pill -9 px; text nodes overlapping the pill: 2 → [1921-2168] Вярваме, че хората от третата възраст но | [2207-2337] Нашето послание е просто: книгите нямат 
CAP article/08-end-again: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн · Каним всички участници да се
PILL at the end again: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 6; lowest text node above the pill ends at y=2022 (' любовта към книгите остава жива през целия живот.'), gap to the pill 137 px; text nodes overlapping the pill: 0
ARTICLE: FATAL(any process)=0 of the app=0 ANR=0
## 8. Timeline: the embroidered thread stitches
CAP timeline/01-top: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP timeline/02: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн · 1909. Организирано читалищно · Организирано читалищно дело · 1909. Организирано читалищно · Влади Илиев, Христо Лалев и 
CAP timeline/03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 1927. Въздържателно дружеств · Въздържателно дружество „Бор · 1927. Въздържателно дружеств · Основано от активни читалищн · 1934. Първият радиоапарат в  · Първият радиоапарат в селото
CAP timeline/04: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 17 март 1958. Първа копка. С · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го · След 1989. Трудни години — у
TIMELINE: FATAL(any process)=0 of the app=0 ANR=0
## 9. Settings: palette and theme changes with the circular reveal (recordings 20 frames/s, a screencap burst), logcat
animator_duration_scale=1 transition=1 window=1
CAP theme/01-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
REC palette-shevitsa: 37 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/02-shevitsa: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE → Шевица: 241
BURST yavorets: 241 241 241 241 241  (mean brightness of each screencap)
CAP theme/03-yavorets: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
REC palette-levski: 39 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/03b-levski: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP theme/04-theme-dialog: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
REC theme-dark: 66 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/05-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Тъмна · Размер на текста · Стандартен · Палитра
REC oled-on: 45 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/06-oled: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Тъмна · Размер на текста · Стандартен · Палитра
REC theme-light: 66 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/07-light: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Светла · Размер на текста · Стандартен · Палитра
CAP theme/08-system: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
THEME logcat lines (errors / exceptions since the marker): 11-30 20:39:39.513 11549 11549 D AndroidRuntime: >>>>>> START com.android.internal.os.RuntimeInit uid 0 <<<<<<|11-30 20:39:39.515 11549 11549 I AndroidRuntime: Using default boot image|11-30 20:39:39.515 11549 11549 I AndroidRuntime: Leaving lock profiling enabled|11-30 20:39:39.564 11549 11549 D AndroidRuntime: Calling main entry com.android.commands.uiautomator.Launcher|11-30 20:39:40.589 11549 11549 D AndroidRuntime: Shutting down VM|11-30 20:39:41.571 11568 11568 D AndroidRuntime: >>>>>> START com.android.internal.os.RuntimeInit uid 0 <<<<<<|11-30 20:39:41.573 11568 11568 I AndroidRuntime: Using default boot image|11-30 20:39:41.573 11568 11568 I AndroidRuntime: Leaving lock profiling enabled|
THEME: FATAL(any process)=0 of the app=0 ANR=0
## 10. Catalogue search: typing through the test IME (Cyrillic), the row under the field, „×“ clears, deleting
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAP search/01-all: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH all: 2446 results
IME now: org.pc.helper/.Ime
CAP search/02-focused: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH focused: IME mInputShown=true; text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" text="Джиан, Филип" text="налична" text="  ·  " text="2016 · книга · за възрастни" text="12 -те вятъра" text="Гарф
CAP search/03-va: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=51 ellipsized=0 | ва · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH 'ва': field [ text="ва"] 174 results; text="ва" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Даниела Василева" text="Симеон Василев" text="Тодор Василев" text="174 резултата  ·  данни от InvLib към 09.11.2026" text="Легенда за изгрева" text="Димитър Василев" text="налична" 
CAP search/04-vazov: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | вазов · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH 'вазов': field [ text="вазов"]  results; text="вазов" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-desc=
CAP search/05-cleared: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH after „×“: field [ text=""] 2446 results (all: 2446); IME mInputShown=true
CAP search/06-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH '12': field [ text="12"] 108 results
CAP search/07-deleted: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH after deleting both: field [ text=""] 2446 results (all: 2446)
CAP search/08-shtarkel: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | щъркел · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH 'щъркел': field [ text="щъркел"]  results; text="щъркел" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" 
SEARCH cleared again: field [ text=""] 2446 results
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## AB. The same guest and gallery steps on main 474be27 (release 1.2.43, org.chyavorec.app.b)
BASE installed: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## 1-base. Guest, never signed in: „Моето“, its tiles „Моите книги“ / „Моето членство“ and the history link
CAP guest-base/01-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
GUEST base Моето: tiles with '· след вход': 
GUEST base Моето texts: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и срокове за връщане" text="Искам да прочета" text="Книги, които искаш да вземеш" text="Моето членство" text="Статус и валидност" text="Моето" content-desc="Търсене" text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
CAP guest-base/01b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP guest-base/02-loans: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Нещо се обърка · Сесията е изтекла. Моля, вле · Вход · Назад · Моите книги
GUEST base Моите книги: invitation absent; 'session expired' SHOWN; sign-in button yes; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моите книги" 
CAP guest-base/02b-loans-2: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Нещо се обърка · Сесията е изтекла. Моля, вле · Вход · Назад · Моите книги
CAP guest-base/03-membership: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Нещо се обърка · Сесията е изтекла. Моля, вле · Вход · Назад · Моето членство
GUEST base Моето членство: invitation absent; 'session expired' SHOWN; sign-in button yes; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моето членство" 
CAP guest-base/04-history: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Нещо се обърка · Сесията е изтекла. Моля, вле · Вход · Влез, за да водиш читателски · Назад · Прочетени книги
GUEST base history (deep link my/history): invitation absent; 'session expired' SHOWN; sign-in button yes; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" text="Влез, за да водиш читателски дневник — оценки на прочетените книги, само на телефона." content-desc="Назад" text="Прочетени книги" 
CAP guest-base/05-loans-link: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Нещо се обърка · Сесията е изтекла. Моля, вле · Вход · Назад · Моите книги
GUEST base loans (deep link my/loans): invitation absent; 'session expired' SHOWN; sign-in button yes; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моите книги" 
## 2-base. Gallery on a fresh install: the album counts while the photos are probed (every 2 s for ~25 s), albums 1 and 3, the viewer
GALLERY base first counts (2289 ms after the screen opened): [30 4 6 7 6 6]
GALLERY base albums: text="30 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Галерия" 
GALLERY base counts at +6 s: [30 4 6 7 6 6]
GALLERY base counts at +10 s: [30 4 6 7 6 6]
GALLERY base counts at +14 s: [30 4 6 7 6 6]
GALLERY base counts at +18 s: [30 4 6 7 6 6]
GALLERY base counts at +22 s: [30 4 6 7 6 6]
GALLERY base counts at +26 s: [30 4 6 7 6 6]
GALLERY base counts at +30 s: [30 4 6 7 6 6]
GALLERY base counts at +34 s: [30 4 6 7 6 6]
GALLERY base counts at +38 s: [30 4 6 7 6 6]
GALLERY base counts at +42 s: [30 4 6 7 6 6]
ALBUM base 1: 'text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" '; visible cells 9
VIEWER base album 1: text="1 / 9"
GALLERY base counts after album 1: [9 4 6 7 6 6]
ALBUM base 3: 'content-desc="Снимка 1" content-desc="Клуб народни танци — групова снимка" content-desc="Ради Мирчев — ръководител" '; visible cells 4
VIEWER base album 3: text="1 / 4"
GALLERY base counts after album 3: [9 4 4 7 6 6]
GALLERY base: FATAL(any process)=0 of the app=0 ANR=0
## 2b-base. Force-stop and relaunch: Gallery and album 1 must show the corrected counts at once (screen recording 15/s, OCR of the counts)
GALLERY-PD base: app pid 15622 (new process after force-stop)
REC gal-pd-base: 24 frames at 15/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/15 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
GALLERY-PD base counts in the dump after the recording (~5 s): [30 4 6 7 6 6]
OCR gal-pd-base (frame:counts read, 10 frames/s from 0.3 s before the tap): f001: f002: f003: f004: f005: f006: f007: f008: f009: f010: f011:4,6,7 f012:4,6,7 f013:30,4,6,7,6,6 f014:30,4,6,7,6,6 f015:30,4,6,7,6 f016:4,6,7,6,6 
REC gal-pd-album-base: 12 frames at 10/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/10 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
GALLERY-PD base album 1: visible cells 9; text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" 
GALLERY-PD base viewer album 1: text="1 / 9"
## 2c-base. Process killed in the background (am kill) and the viewer restored: page counter
GALLERY-PK base viewer before: text="2 / 9  ·  Сградата на читалището в Яворец"
GALLERY-PK base: process after am kill: ''
GALLERY-PK base viewer after the restore: text="2 / 30  ·  Сградата на читалището в Яворец"; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 30  ·  Сградата на читалището в Яворец" 
GALLERY-PD base: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W26C w26a33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
contact sheets: 32 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: Settings not found
APP W/E lines (pids ['6240', '9118', '10015']): 59 in 10 groups
      15  W/Parcel: Expecting binder but got null!
       9  E/FrameEvents: updateAcquireFence: Did not find frame.
       8  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       8  E/OpenGLRenderer: Unable to match the desired swap behavior.
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       3  W/Gralloc4: allocator #.x is not supported
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ffd#f-#ab#-#f#b-aa#-cbdfc#ae#, generation=#)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
contact sheets: 33 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6240', '9118', '10015']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=101 total=414
== Davey: 23
   davey events=23 max=2548ms median=917ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w26a36x

```
part w26a36x; APK: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
base APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
installed:  versionCode=2000400 minSdk=26 targetSdk=37  versionName=1.2.44 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5166 ms
## 1-new. Guest, never signed in: „Моето“, its tiles „Моите книги“ / „Моето членство“ and the history link
CAP guest-new/01-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
GUEST new Моето: tiles with '· след вход': text="Срокове и удължаване · след вход" text="Статус и валидност · след вход" 
GUEST new Моето texts: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" text="Искам да прочета" text="Книги, които искаш да вземеш" text="Моето членство" text="Статус и валидност · след вход" text="Моето" content-desc="Търсене" text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
CAP guest-new/01b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP guest-new/02-loans: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш книгите си · След вход тук са заетите ти  · Вход · Читателският номер и ПИН-ът  · Назад · Моите книги
GUEST new Моите книги: invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Моите книги" 
CAP guest-new/02b-loans-2: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш книгите си · След вход тук са заетите ти  · Вход · Читателският номер и ПИН-ът  · Назад · Моите книги
CAP guest-new/03-membership: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш членството · След вход тук е членството т · Вход · Читателският номер и ПИН-ът  · Назад · Моето членство
GUEST new Моето членство: invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Моето членство" 
CAP guest-new/04-history: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш прочетенот · След вход тук е историята на · Вход · Читателският номер и ПИН-ът  · Назад · Прочетени книги
GUEST new history (deep link my/history): invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш прочетеното" text="След вход тук е историята на четенето ти, подобни книги и читателският дневник — оценките остават само на телефона." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Прочетени книги" 
CAP guest-new/05-loans-link: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Влез, за да видиш книгите си · След вход тук са заетите ти  · Вход · Читателският номер и ПИН-ът  · Назад · Моите книги
GUEST new loans (deep link my/loans): invitation SHOWN; 'session expired' absent; sign-in button yes; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." content-desc="Назад" text="Моите книги" 
## 2-new. Gallery on a fresh install: the album counts while the photos are probed (every 2 s for ~25 s), albums 1 and 3, the viewer
GALLERY new first counts (7089 ms after the screen opened): [9 4 4 7 6 6]
GALLERY new albums: text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Галерия" 
GALLERY new counts at +12 s: [9 4 4 7 6 6]
GALLERY new counts at +16 s: [9 4 4 7 6 6]
GALLERY new counts at +20 s: [9 4 4 7 6 6]
GALLERY new counts at +24 s: [9 4 4 7 6 6]
GALLERY new counts at +28 s: [9 4 4 7 6 6]
GALLERY new counts at +32 s: [9 4 4 7 6 6]
GALLERY new counts at +36 s: [9 4 4 7 6 6]
GALLERY new counts at +40 s: [9 4 4 7 6 6]
GALLERY new counts at +44 s: [9 4 4 7 6 6]
GALLERY new counts at +49 s: [9 4 4 7 6 6]
ALBUM new 1: 'text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" '; visible cells 9
VIEWER new album 1: text="1 / 9"
GALLERY new counts after album 1: [9 4 4 7 6 6]
ALBUM new 3: 'content-desc="Снимка 1" content-desc="Клуб народни танци — групова снимка" content-desc="Ради Мирчев — ръководител" '; visible cells 4
VIEWER new album 3: text="1 / 4"
GALLERY new counts after album 3: [9 4 4 7 6 6]
GALLERY new: FATAL(any process)=0 of the app=0 ANR=0
## 2b-new. Force-stop and relaunch: Gallery and album 1 must show the corrected counts at once (screen recording 15/s, OCR of the counts)
GALLERY-PD new: app pid 7533 (new process after force-stop)
REC gal-pd-new: 52 frames at 15/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/15 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
GALLERY-PD new counts in the dump after the recording (~5 s): [9 4 4 7 6 6]
OCR gal-pd-new (frame:counts read, 10 frames/s from 0.3 s before the tap): f001: f002: f003: f004: f005: f006: f007: f008: f009: f010: f011: f012: f013: f014: f015: f016: f017: f018: f019: f020: f021:9 f022:9,4 f023:9,4 f024:9,4,4 f025:9,4,4 f026:4 f027:4,4,6 f028:4,4,6 f029:4,4,6 f030:9,4,4,7,6 f031:9,4,4,7,6 f032:9,4,4,7,6 f033:4,4,6 f034:4,4,6 f035:4,4,7,6 
REC gal-pd-album-new: 26 frames at 10/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/10 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
GALLERY-PD new album 1: visible cells 9; text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" 
GALLERY-PD new viewer album 1: text="1 / 9"
## 2c-new. Process killed in the background (am kill) and the viewer restored: page counter
GALLERY-PK new viewer before: text="2 / 9  ·  Сградата на читалището в Яворец"
GALLERY-PK new: process after am kill: ''
GALLERY-PK new viewer after the restore: text="2 / 9  ·  Сградата на читалището в Яворец"; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" c
GALLERY-PD new: FATAL(any process)=0 of the app=0 ANR=0
## 3. „За читалището“ (About): the counters as separate stat cards
CAP about/01-top: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Народно читалище · с. Яворец · „Васил Левски – 1922“ За нас · Народно читалище „Васил Левс · 1922 · Година на основаване · 104
CAP about/02-counters: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Народно читалище · с. Яворец · „Васил Левски – 1922“ За нас · Народно читалище „Васил Левс · 1922 · Година на основаване · 104
ABOUT counters (1 swipes): counter-like nodes: 4|  [[53,432][909,521]] text='„Васил Левски – 1922“ За нас' clickable=false|  [[53,560][1027,873]] text='Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител' clickable=false|  [[90,955][221,1044]] text='1922' clickable=false|  [[90,1210][257,1299]] text='7200+' clickable=false|
CAP about/03-counters-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Народно читалище „Васил Левс · 1922 · Година на основаване · 104 · Години история · 7200+
CAP about/04-counters-3: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | 7200+ · Тома в библиотеката · 2 · Активни групи · Нашата мисия · Какво представляваме
ABOUT: FATAL(any process)=0 of the app=0 ANR=0
## 4. Article: the action pill hides on reading down and returns on scroll up and at the end; paragraphs, drop cap, the last line
ARTICLE (the longest in news.json): https://chyavorec.org/news/chetem-zaedno-madrostta-na-pokoleniyata
CAP article/01-top: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL top: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 4; lowest text node above the pill ends at y=2337 ('ния, разкази и откъси от литературни произведения.'), gap to the pill -178 px; text nodes overlapping the pill: 1 → [2157-2337] В рамките на събитието ще се потопим в с
CAP article/02-down: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=9 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a short scroll down: pill HIDDEN (buttons in the dump: 0, on screen: 0); long text nodes (paragraphs) on screen: 5; lowest text node ends at y=2322 of 2400
CAP article/03-up: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a short scroll up: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 4; lowest text node above the pill ends at y=2302 ('ния, разкази и откъси от литературни произведения.'), gap to the pill -143 px; text nodes overlapping the pill: 1 → [1989-2302] В рамките на събитието ще се потопим в с
CAP article/04-slow-down: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a slow drag down (~192 px in 2.5 s): pill HIDDEN (buttons in the dump: 0, on screen: 0); long text nodes (paragraphs) on screen: 5; lowest text node ends at y=2337 of 2400
PILL after a tiny drag up (72 px): pill HIDDEN (buttons in the dump: 0, on screen: 0); long text nodes (paragraphs) on screen: 5; lowest text node ends at y=2337 of 2400
CAP article/05-slow-up: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
PILL after a slow drag up (240 px): pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 4; lowest text node above the pill ends at y=2337 ('ния, разкази и откъси от литературни произведения.'), gap to the pill -178 px; text nodes overlapping the pill: 1 → [2069-2337] В рамките на събитието ще се потопим в с
CAP article/06-end: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн · Каним всички участници да се
PILL at the end (6 flings): pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 6; lowest text node above the pill ends at y=2022 (' любовта към книгите остава жива през целия живот.'), gap to the pill 137 px; text nodes overlapping the pill: 0
CAP article/07-end-up: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Инициативата е посветена на  · В рамките на събитието ще се · Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат
PILL a bit above the end: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 7; lowest text node above the pill ends at y=2193 ('заслужават да бъдат споделяни и предавани нататък.'), gap to the pill -34 px; text nodes overlapping the pill: 2 → [1946-2193] Вярваме, че хората от третата възраст но | [2232-2337] Нашето послание е просто: книгите нямат 
CAP article/08-end-again: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн · Каним всички участници да се
PILL at the end again: pill SHOWN, buttons box [283 2159 778 2264]; long text nodes (paragraphs) on screen: 6; lowest text node above the pill ends at y=2022 (' любовта към книгите остава жива през целия живот.'), gap to the pill 137 px; text nodes overlapping the pill: 0
ARTICLE: FATAL(any process)=0 of the app=0 ANR=0
## 8. Timeline: the embroidered thread stitches
CAP timeline/01-top: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP timeline/02: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн · 1909. Организирано читалищно · Организирано читалищно дело · 1909. Организирано читалищно · Влади Илиев, Христо Лалев и 
CAP timeline/03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 1927. Въздържателно дружеств · Въздържателно дружество „Бор · 1927. Въздържателно дружеств · Основано от активни читалищн · 1934. Първият радиоапарат в  · Първият радиоапарат в селото
CAP timeline/04: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 17 март 1958. Първа копка. С · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го · След 1989. Трудни години — у
TIMELINE: FATAL(any process)=0 of the app=0 ANR=0
## 9. Settings: palette and theme changes with the circular reveal (recordings 20 frames/s, a screencap burst), logcat
animator_duration_scale=1 transition=1 window=1
CAP theme/01-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
REC palette-shevitsa: 47 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/02-shevitsa: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE → Шевица: 241
BURST yavorets: 241 241 241 241 241  (mean brightness of each screencap)
CAP theme/03-yavorets: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
REC palette-levski: 48 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/03b-levski: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP theme/04-theme-dialog: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
REC theme-dark: 64 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/05-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Тъмна · Размер на текста · Стандартен · Палитра
REC oled-on: 58 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/06-oled: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Тъмна · Размер на текста · Стандартен · Палитра
REC theme-light: 63 frames at 20/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/20 s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)
CAP theme/07-light: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Светла · Размер на текста · Стандартен · Палитра
CAP theme/08-system: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
THEME logcat lines (errors / exceptions since the marker): 11-30 20:36:37.565  9901  9901 D AndroidRuntime: >>>>>> START com.android.internal.os.RuntimeInit uid 0 <<<<<<|11-30 20:36:37.568  9901  9901 I AndroidRuntime: Using default boot image|11-30 20:36:37.568  9901  9901 I AndroidRuntime: Leaving lock profiling enabled|11-30 20:36:37.654  9901  9901 D AndroidRuntime: Calling main entry com.android.commands.uiautomator.Launcher|11-30 20:36:37.664  9901  9901 E FeatureFlagsImplExport: android.os.flagging.AconfigStorageReadException: ERROR_PACKAGE_NOT_FOUND: package android.xr cannot be found on the device|11-30 20:36:38.702  9901  9901 D AndroidRuntime: Shutting down VM|11-30 20:36:39.811  9921  9921 D AndroidRuntime: >>>>>> START com.android.internal.os.RuntimeInit uid 0 <<<<<<|11-30 20:36:39.814  9921  9921 I AndroidRuntime: Using default boot image|
THEME: FATAL(any process)=0 of the app=0 ANR=0
## 10. Catalogue search: typing through the test IME (Cyrillic), the row under the field, „×“ clears, deleting
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAP search/01-all: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH all: 2446 results
IME now: org.pc.helper/.Ime
CAP search/02-focused: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH focused: IME mInputShown=true; text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" text="Джиан, Филип" text="налична" text="  ·  " text="2016 · книга · за възрастни" text="12 -те вятъра" text="Гарф
CAP search/03-va: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=51 ellipsized=0 | ва · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH 'ва': field [ text="ва"] 174 results; text="ва" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Даниела Василева" text="Симеон Василев" text="Тодор Василев" text="174 резултата  ·  данни от InvLib към 09.11.2026" text="Легенда за изгрева" text="Димитър Василев" text="налична" 
CAP search/04-vazov: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | вазов · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH 'вазов': field [ text="вазов"]  results; text="вазов" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-desc=
CAP search/05-cleared: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH after „×“: field [ text=""] 2446 results (all: 2446); IME mInputShown=true
CAP search/06-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH '12': field [ text="12"] 108 results
CAP search/07-deleted: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
SEARCH after deleting both: field [ text=""] 2446 results (all: 2446)
CAP search/08-shtarkel: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | щъркел · Изчисти · Всичко · Заглавие · Автор · ISBN
SEARCH 'щъркел': field [ text="щъркел"]  results; text="щъркел" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" 
SEARCH cleared again: field [ text=""] 2446 results
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W26C w26a36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 2, app process deaths 0
11-30 20:24:34.637   645  2722 E ActivityManager: ANR in com.google.android.as
11-30 20:24:34.637   645  2722 E ActivityManager: PID: 1646
11-30 20:24:34.637   645  2722 E ActivityManager: Reason: No response to onStartJob
--
11-30 20:24:35.945   645  2722 E ActivityManager: ANR in com.google.android.gms.persistent
11-30 20:24:35.945   645  2722 E ActivityManager: PID: 1381
11-30 20:24:35.945   645  2722 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
contact sheets: 31 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.44 (2000400) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2827 мс, последен 4022 мс | Пълно показване: медиана 3198 мс, последно 4765 мс | Насечени кадри по екрани | more: 5,9 % от 34 кадъра · най-бавен 445 мс | CPU време на кадъра (без
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.44 (2000400)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2827 мс, последен 4022 мс" text="Пълно показване: медиана 3198 мс, последно 4765 мс" text="Насечени кадри по екрани" text="more: 5,9 % от 34 кадъра · най-бавен 445 мс" text="CPU време на кадъра (без видеокартата): средно 343 мс, най-бавен 754 мс" text="home: 0,0 % от 129 кадъра · най-бавен 853 мс" text="CPU време на кадъра (без видеокартата): средно 435 мс, най-бавен 1900 мс" text="gallery: 0,0 % от 37 кадъра · най-бавен 425 мс" text="CPU врем
APP W/E lines (pids ['4020', '7533', '8378']): 941 in 29 groups
     326  W/Codec2Client: query -- param skipped: index = #.
     236  W/ColorUtils: expected specified color aspects (#:#:#:#)
      84  W/HWUI: Image decoding logging dropped!
      82  E/MediaCodec: Media Quality Service not found.
      82  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      82  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       6  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Unknown dataspace #
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ga#.run()(r#-map-id-c#fe#b#ae#cc#d#f
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#b#-#ac#-#-#-ff#bb#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object f#.s(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@#e#ae#d
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ee#.m()(r#-map-id-c#fe#b#ae#cc#d#fbc
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@be#c#d#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@#e#f
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@#cd#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@be#fe#e
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@f#a#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@#fbf
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@a#f#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@fedcc#
contact sheets: 32 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4020', '7533', '8378']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 32
   skipped-frames events=32 max=82 total=1542
== Davey: 92
   davey events=92 max=2427ms median=916ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

## w26b33

```
part w26b33; APK: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
base APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
installed:  versionCode=2000400 minSdk=26 targetSdk=37  versionName=1.2.44 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3765 ms
## 5a. English (app locale en-US): every screen; texts with Cyrillic letters on each screen
## T-en-light. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [en-US], rotation 0)
CAP en-light/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Latest news · LIBRARY · · November 25, 2026 · Ден на четенето 2026 – „Чете · Scan · Library card
CAP en-light/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Scan · Library card · Want to read · Contacts · CALENDAR · Upcoming events
CAP en-light/01d-home-4: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | CALENDAR · Upcoming events · All · 1 · DEC · Световен ден за борба срещу 
WARN: tab bar not reached
CAP en-light/02-catalog: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 1 – Ден на четене · Close · 1 / 1 · Share · Open on the website
CAP en-light/02g-search-12: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 1 – Ден на четене · Close · 1 / 1 · Share · Open on the website
WARN: tab bar not reached
WARN: tab bar not reached
CAP en-light/05-my: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 1 – Ден на четене · Close · 1 / 1 · Share · Open on the website
CAP en-light/05b-my-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Ден на четенето 2026 – „Чете · LIBRARY  ·  November 25, 202 · Ден на четенето 2026 – „Чете · Днес, 25 ноември 2026 г., На · В центъра на събитието бяха  · Срещата премина под знака на
CARD added 'TEST-12345': text="LIBRARY CARD" text="“Vasil Levski – 1922”" text="—" text="Reader no. TEST-12345" content-desc="Barcode for card TEST-12345" text="Show card" text="You entered this number; it hasn’t been verified by the library. It is stored encrypted on this device only
CAP en-light/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345 · Show card
CAP en-light/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Close · LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345
CAP en-light/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
CAP en-light/08-news: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | News · Calendar · Search news · All · Saved · Library
CAP en-light/08b-news-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=28 ellipsized=0 | News · Calendar · Search news · All · Saved · Library
CAP en-light/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · EVENT  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP en-light/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · EVENT  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP en-light/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Close sheet · Drag handle · Reading mode · Font size · Aa · Small text
CAP en-light/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-light/10-calendar: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=41 ellipsized=0 | News · Calendar · Subscribe to the calendar · Calendar view · All · Library
CAP en-light/11-event: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-light/11b-event-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-light/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-light/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-light/12b-more-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Gallery · Photos from the website · Donate a memory · Old photos for the archive · Documents & archive · Statute, reports, jubilee ne
CAP en-light/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 photos · Фотодокументална изложба · 4 photos · Фолклорна група „Явор“ · 4 photos · Клуб за народни танци
CAP en-light/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Have old photos? Donate a me · Photo 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP en-light/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 9 · Close · 1 / 9 · Share · Open on the website
CAP en-light/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Community Centre “Vasil Levs · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CAP en-light/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Address · пл. 9-ти Септември 3, с. Яво · Contact persons · Chair: Пламен Христов · Secretary: Даниела Цвяткова · Email
CAP en-light/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-light/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-light/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-light/18b-settings-2: targets=11 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=17 ellipsized=0 | Black (OLED) · Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English
CAP en-light/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Holidays, seasons and tradit · Shake for “Surprise me” · Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an
CAP en-light/18d-settings-4: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=17 ellipsized=0 | NOTIFICATIONS · Choose notifications · Loans, events, messages and  · UPDATES · Automatic updates · Checked on launch and twice 
CAP en-light/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Text size · Multiplies the font size set · Small · Standard · Large · Extra large
CAP en-light/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
CAP en-light/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
CAP en-light/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Notifications are prepared o · Messages · Messages the centre sends to · News · A new post on the website · Events
CAP en-light/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | See also the page on the web · Last updated: November 22, 2 · Who processes the data · “Chitalishte Yavorets” is th · Principle · The app collects as little d
CAP en-light/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Purpose · The app provides information · Content · News, events, photos and tex · Book availability · Catalogue availability is in
CAP en-light/18k-about: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Chitalishte Yavorets · Community Centre “Vasil Levs · Version 1.2.44 (2000400) · The official mobile app of t · Where the data comes from · News, events, photos, docume
CAP en-light/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.44 (2000400)
CAP en-light/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.44 (2000400)
CAP en-light/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Sample library card with nam · This is how your card will l · Reader sign-in · Reader number · PIN (from the library) · Show PIN
CAP en-light/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
CAP en-light/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
TOUR en-light: A11Y AGG: 46 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=11
en-light/01-home.xml: 4 Cyrillic text(s): November 30, 2026 · *Св. ап. Андрей Първозвани (Андреевден) (Тип. с. 1 | Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Световен ден за борба срещу СПИН | Международен ден на инвалида
en-light/01b-home-2.xml: 9 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Международен ден на инвалида | Програма с клуба на инвалида към читалището. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева
en-light/01c-home-3.xml: 12 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Международен ден на инвалида | Програма с клуба на инвалида към читалището. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева | Пътят на пътя | Огънят на здрача | Дъхът на любовта | Забравеният звездите
en-light/01d-home-4.xml: 12 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Международен ден на инвалида | Програма с клуба на инвалида към читалището. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева | Пътят на пътя | Огънят на здрача | Дъхът на любовта | Забравеният звездите
en-light/02-catalog.xml: 1 Cyrillic text(s): Photo 1 of 1 – Ден на четенето 2026 – „Четем заедно – мъдростта на пок
en-light/02g-search-12.xml: 1 Cyrillic text(s): Photo 1 of 1 – Ден на четенето 2026 – „Четем заедно – мъдростта на пок
en-light/05-my.xml: 1 Cyrillic text(s): Photo 1 of 1 – Ден на четенето 2026 – „Четем заедно – мъдростта на пок
en-light/05b-my-2.xml: 4 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с.  | В центъра на събитието бяха хората от третата възраст – пазители на жи | Срещата премина под знака на споделеното четене, любовта към литератур
en-light/06-card.xml: 0 Cyrillic text(s)
en-light/06b-card-full.xml: 0 Cyrillic text(s)
en-light/07-want.xml: 0 Cyrillic text(s)
en-light/08-news.xml: 4 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с.  | Деня на християнското семейство | Save: Деня на християнското семейство
en-light/08b-news-2.xml: 10 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с.  | Деня на християнското семейство | Save: Деня на християнското семейство | 20 години - Празник на райската ябълка в с. Хрищени | Save: 20 години - Празник на райската ябълка в с. Хрищени | Четем заедно – мъдростта на поколенията | Save: Четем заедно – мъдростта на поколенията | Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в Яворе | Save: Фолклорно пътешествие из Пиринска, Родопска и Тракийска о
en-light/09-article.xml: 4 Cyrillic text(s): Групата за народни танци при читалището, ФФ „Врабево в ритми“ 2026 | Групата за народни танци при НЧ „Васил Левски – 1922“ с. Яворец с ръко | С много настроение, талант и любов към българския фолклор Групата за н | Нашите танцьори представиха достойно читалището и село Яворец, като по
en-light/09b-article-2.xml: 4 Cyrillic text(s): Групата за народни танци при читалището, ФФ „Врабево в ритми“ 2026 | Групата за народни танци при НЧ „Васил Левски – 1922“ с. Яворец с ръко | С много настроение, талант и любов към българския фолклор Групата за н | Нашите танцьори представиха достойно читалището и село Яворец, като по
en-light/09c-reader-sheet.xml: 0 Cyrillic text(s)
en-light/09d-share-sheet.xml: 0 Cyrillic text(s)
en-light/10-calendar.xml: 10 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Международен ден на инвалида | Програма с клуба на инвалида към читалището. | Никулден | Традиционен народен и религиозен празник. | Игнажден | Традиционен народен обичай — Игнажден. | Богоявление | Ивановден · Стоян Михайловски
en-light/11-event.xml: 3 Cyrillic text(s): Световен ден за борба срещу СПИН | НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец | Информационна инициатива за младежи и ученици.
en-light/11b-event-2.xml: 3 Cyrillic text(s): Световен ден за борба срещу СПИН | НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец | Информационна инициатива за младежи и ученици.
en-light/11c-event-share.xml: 0 Cyrillic text(s)
en-light/12-more.xml: 0 Cyrillic text(s)
en-light/12b-more-2.xml: 0 Cyrillic text(s)
en-light/13-gallery.xml: 6 Cyrillic text(s): Фотодокументална изложба | Фолклорна група „Явор“ | Клуб за народни танци | Ансамбъл „Яворски хлапета“ | Село Яворец | Природата край Яворец
en-light/14-album.xml: 9 Cyrillic text(s): Сградата на читалището в Яворец | Фолклорен състав при читалището | Хорът на сцена | 70-те години | Сценичен ансамбъл Яворски хлапета | Фолклорна група Явор | Клуб за народни танци | Основоположници на ТКЗС | Фотодокументална изложба
en-light/15-viewer.xml: 0 Cyrillic text(s)
en-light/16-contacts.xml: 3 Cyrillic text(s): пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334 | Chair: Пламен Христов | Secretary: Даниела Цвяткова
en-light/16b-contacts-2.xml: 3 Cyrillic text(s): пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334 | Chair: Пламен Христов | Secretary: Даниела Цвяткова
en-light/17-documents.xml: 9 Cyrillic text(s): Декларация за частни интереси | Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, к | Open with a PDF app: Декларация за частни интереси | Отчет за дейност 2025 | Отчетът за дейността през 2025 г. представя основните инициативи, пост | Open with a PDF app: Отчет за дейност 2025 | Устав | Уставът представлява основният вътрешен документ, който определя целит | Open with a PDF app: Устав
en-light/17b-documents-2.xml: 9 Cyrillic text(s): Декларация за частни интереси | Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, к | Open with a PDF app: Декларация за частни интереси | Отчет за дейност 2025 | Отчетът за дейността през 2025 г. представя основните инициативи, пост | Open with a PDF app: Отчет за дейност 2025 | Устав | Уставът представлява основният вътрешен документ, който определя целит | Open with a PDF app: Устав
en-light/18-settings.xml: 0 Cyrillic text(s)
en-light/18b-settings-2.xml: 0 Cyrillic text(s)
en-light/18c-settings-3.xml: 0 Cyrillic text(s)
en-light/18d-settings-4.xml: 0 Cyrillic text(s)
en-light/18e-text-size.xml: 0 Cyrillic text(s)
en-light/18f-language.xml: 1 Cyrillic text(s): Български
en-light/18g-theme.xml: 0 Cyrillic text(s)
en-light/18h-notifications.xml: 0 Cyrillic text(s)
en-light/18i-privacy-policy.xml: 0 Cyrillic text(s)
en-light/18j-terms.xml: 0 Cyrillic text(s)
en-light/18k-about.xml: 0 Cyrillic text(s)
en-light/18l-diagnostics.xml: 0 Cyrillic text(s)
en-light/18m-diagnostics-2.xml: 0 Cyrillic text(s)
en-light/19-login.xml: 0 Cyrillic text(s)
en-light/20-scanner.xml: 0 Cyrillic text(s)
en-light/20b-scan-manual.xml: 0 Cyrillic text(s)
TOTAL Cyrillic texts over 46 screens: 122
CAP en-extra/01-contacts-hours: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Community Centre “Vasil Levs · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CONTACTS en hours: text="Closed · opens tomorrow at 08:00" text="Monday – Thursday: 08:00 – 16:30" text="Friday: 08:00 – 16:00" text="Saturday – Sunday: closed" 
en-extra/01-contacts-hours.xml: 3 Cyrillic text(s): пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334 | Chair: Пламен Христов | Secretary: Даниела Цвяткова
TOTAL Cyrillic texts over 1 screens: 3
## 5b. Font scale 1.5, English: tab labels, Home covers, the other tabs
CAP font150-en/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=18 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
    CLIP: cut 0, squeezed 0, overlapping clickables 0
TABS font150-en: bottom tab labels: 5: Home=[38,2247][161,2302] w123 h55 Catalogue=[231,2247][410,2302] w179 h55 My library=[451,2247][630,2302] w179 h55 News=[703,2247][817,2302] w114 h55 More=[928,2247][1033,2302] w105 h55
CAP font150-en/01b-home-2: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Latest news · LIBRARY · · Nov 25, 2026 · Ден на четенето 2026 – „Чете · My books · Library card
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/01c-home-3: targets=17 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Latest news · My books · Library card · Want to read · Contacts · CALENDAR
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/01d-home-4: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | 1 · DEC · Световен ден за борба срещу  · Информационна инициатива за  · COMMUNITY CENTRE · LIBRARY
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/02-catalog: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=43 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
    CLIP: cut 1, squeezed 0, overlapping clickables 0: 'ISBN' touches the right edge (1028, 526, 1080, 594)
CAP font150-en/02-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | News · Calendar · Search news · All · Saved · Library
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/02-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Due dates and renewals · aft
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/02-more: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
    CLIP: cut 0, squeezed 0, overlapping clickables 0
TABS font150-en (on More): bottom tab labels: 5: Home=[38,2247][161,2302] w123 h55 Catalogue=[231,2247][410,2302] w179 h55 My library=[451,2247][630,2302] w179 h55 News=[703,2247][817,2302] w114 h55 More=[928,2247][1033,2302] w105 h55
font150-en/01-home.xml: 2 Cyrillic text(s): November 30, 2026 · *Св. ап. Андрей Първозвани (Андреевден) (Тип. с. 1 | Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в Яворе
font150-en/01b-home-2.xml: 3 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици.
font150-en/01c-home-3.xml: 6 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева
font150-en/01d-home-4.xml: 14 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева | Пътят на пътя | Огънят на здрача | Дъхът на любовта | Забравеният звездите | Далечният морето | Дългият пътя | Дъхът на планините | Дъхът на спомените
font150-en/02-catalog.xml: 11 Cyrillic text(s): "Ох..." | Джиан, Филип | 12 -те вятъра | Гарфилд, Джудит и др. | 6 дни в Ал Араф | Райт, Мишел | 66 градуса Северна ширина | Ридпат, Майкъл | Аз обичам Ню Йорк | Келк, Линдзи | Аз обичам Париж
font150-en/02-more.xml: 0 Cyrillic text(s)
font150-en/02-my.xml: 0 Cyrillic text(s)
font150-en/02-news.xml: 2 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с. 
TOTAL Cyrillic texts over 8 screens: 38
## 6. Tablet: 1600x2560 px at density 320 (800x1280 dp, Home = TABLET) and landscape (1280x800 dp, Home = SPLIT)
TABLET: 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0
CAP tablet-portrait/01-home: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-portrait/01b-home-2: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
CAP tablet-portrait/01c-home-3: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=51 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
WARN: tab bar not reached
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
CAP tablet-landscape/01-home: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 1 – Ден на четен · Затвори · 1 / 1 · Сподели · Отвори в сайта
CAP tablet-landscape/01b-home-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Ден на четенето 2026 – „Чете · Режим за четене · Аа · Запази · Сподели · Отвори в сайта
CAP tablet-landscape/01c-home-3: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Ден на четенето 2026 – „Чете · БИБЛИОТЕКА  ·  25 ноември 20 · Ден на четенето 2026 – „Чете · Днес, 25 ноември 2026 г., На · В центъра на събитието бяха  · Назад
CAP tablet-landscape-en/01-home: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Search books, news, events…] | Home · Catalogue · My library · News · More · “Vasil Levski – 1922”
CAP tablet-landscape-en/01b-home-2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Home · Catalogue · My library · News · More · Latest news
## Z0. Crashes and ANRs of the whole part
W26C w26b33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
contact sheets: 13 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.44 (2000400) | Профил: чака | Студен старт · 6 | Първи кадър: медиана 3555 мс, последен 4372 мс | Пълно показване: медиана 4045 мс, последно 4792 мс | Насечени кадри по екрани | more: 9,1 % от 99 кадъра · най-бавен 371 мс | CPU време на кадъра (без
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.44 (2000400)" text="Профил: чака" text="Студен старт · 6" text="Първи кадър: медиана 3555 мс, последен 4372 мс" text="Пълно показване: медиана 4045 мс, последно 4792 мс" text="Насечени кадри по екрани" text="more: 9,1 % от 99 кадъра · най-бавен 371 мс" text="CPU време на кадъра (без видеокартата): средно 287 мс, най-бавен 684 мс" text="catalog: 8,1 % от 37 кадъра · най-бавен 762 мс" text="CPU време на кадъра (без видеокартата): средно 454 мс, най-бавен 1142 мс" text="article: 7,1 % от 113 кадъра · най-бавен 541 мс" text="CPU време на кадъра (без в
APP W/E lines (pids ['5162', '6304', '13848', '15098', '15979', '16386']): 239 in 87 groups
      23  E/OpenGLRenderer: Unable to match the desired swap behavior.
      19  W/Parcel: Expecting binder but got null!
       9  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       6  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       6  W/Gralloc4: allocator #.x is not supported
       5  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at cr#.d(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at vc#.a(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at p#.a(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at q#.invoke(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at br#.c(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at br#.invoke(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at at#.a(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at s#.a(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at d#.b(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at br#.d(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at br#.b(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       2  W/BasicSecureTextField: 	at qs#.invoke(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
contact sheets: 14 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5162', '6304', '13848', '15098', '15979', '16386']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 57
   skipped-frames events=57 max=152 total=2930
== Davey: 135
   davey events=135 max=4658ms median=883ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w26b36x

```
part w26b36x; APK: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
base APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
installed:  versionCode=2000400 minSdk=26 targetSdk=37  versionName=1.2.44 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3853 ms
## 5a. English (app locale en-US): every screen; texts with Cyrillic letters on each screen
## T-en-light. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [en-US], rotation 0)
CAP en-light/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Latest news · EVENT · · November 20, 2026 · Деня на християнското семейс · Scan · Library card
CAP en-light/01c-home-3: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | CALENDAR · Upcoming events · All · 1 · DEC · Световен ден за борба срещу 
CAP en-light/01d-home-4: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · POPULAR AND NEW · For you
CAP en-light/01e-search-12: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | 12 · Search · Back · Clear · All · Books
CAP en-light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-light/02b-filters: targets=28 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Drag handle · Filters · Reset filters · Available only · Document type · book
CAP en-light/02c-filters-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Drag handle · patent/standard · sheet music · Section (genre) · General works · Philosophy. Psychology
CAP en-light/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Best match  ✓ · Title (A–Z) · Author (A–Z) · Year (newest first) · Year (oldest first) · Recently added
CAP en-light/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-light/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-light/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Clear · Everything · Title · Author · ISBN
CAP en-light/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Not on the shelf · Availability as of Nov 9, 20 · Closed · opens tomorrow at 0 · Want to read
CAP en-light/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-light/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-light/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Suggestion: Легенда за детст · Another one · Open the book · Close
CAP en-light/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Sample library card with nam · This is how your card will l · Sign in · Add library card · LIBRARY · Library card
CAP en-light/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Sample library card with nam · This is how your card will l · Sign in · Add library card · LIBRARY · Library card
CARD added 'TEST-12345': text="LIBRARY CARD" text="“Vasil Levski – 1922”" text="—" text="Reader no. TEST-12345" content-desc="Barcode for card TEST-12345" text="Show card" text="You entered this number; it hasn’t been verified by the library. It is stored encrypted on this device only
CAP en-light/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345 · Show card
CAP en-light/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Close · LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345
CAP en-light/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
CAP en-light/08-news: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | News · Calendar · Search news · All · Saved · Library
CAP en-light/08b-news-2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=29 ellipsized=0 | News · Calendar · Search news · All · Saved · Library
CAP en-light/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · EVENT  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP en-light/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · EVENT  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP en-light/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Close sheet · Drag handle · Reading mode · Font size · Aa · Small text
CAP en-light/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-light/10-calendar: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=41 ellipsized=0 | News · Calendar · Subscribe to the calendar · Calendar view · All · Library
CAP en-light/11-event: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-light/11b-event-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-light/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-light/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-light/12b-more-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Documents & archive · Statute, reports, jubilee ne · Contacts · Address, phone, location · PASTIMES · Embroider a pattern
CAP en-light/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 10 photos · Фотодокументална изложба · 4 photos · Фолклорна група „Явор“ · 4 photos · Клуб за народни танци
CAP en-light/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Have old photos? Donate a me · Photo 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP en-light/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 9 · Close · 1 / 9 · Share · Open on the website
CAP en-light/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Community Centre “Vasil Levs · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CAP en-light/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Address · пл. 9-ти Септември 3, с. Яво · Contact persons · Chair: Пламен Христов · Secretary: Даниела Цвяткова · Email
CAP en-light/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-light/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-light/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-light/18b-settings-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English · Seasonal decorations
CAP en-light/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an · Add “Book of the day” · A different catalogue book o
CAP en-light/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | UPDATES · Automatic updates · Checked on launch and twice  · Check for updates · Version 1.2.44 · DATA
CAP en-light/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Text size · Multiplies the font size set · Small · Standard · Large · Extra large
CAP en-light/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
CAP en-light/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
CAP en-light/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Notifications are prepared o · Messages · Messages the centre sends to · News · A new post on the website · Events
CAP en-light/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | See also the page on the web · Last updated: November 22, 2 · Who processes the data · “Chitalishte Yavorets” is th · Principle · The app collects as little d
CAP en-light/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Purpose · The app provides information · Content · News, events, photos and tex · Book availability · Catalogue availability is in
CAP en-light/18k-about: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Chitalishte Yavorets · Community Centre “Vasil Levs · Version 1.2.44 (2000400) · The official mobile app of t · Where the data comes from · News, events, photos, docume
CAP en-light/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.44 (2000400)
CAP en-light/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.44 (2000400)
CAP en-light/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Sample library card with nam · This is how your card will l · Reader sign-in · Reader number · PIN (from the library) · Show PIN
CAP en-light/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
CAP en-light/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
TOUR en-light: A11Y AGG: 56 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=50
en-light/01-home.xml: 4 Cyrillic text(s): November 30, 2026 · *Св. ап. Андрей Първозвани (Андреевден) (Тип. с. 1 | Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в Яворе | Световен ден за борба срещу СПИН | Международен ден на инвалида
en-light/01b-home-2.xml: 9 Cyrillic text(s): Деня на християнското семейство | Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Международен ден на инвалида | Програма с клуба на инвалида към читалището. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева
en-light/01c-home-3.xml: 12 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Международен ден на инвалида | Програма с клуба на инвалида към читалището. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева | Пътят на пътя | Огънят на здрача | Дъхът на любовта | Забравеният звездите
en-light/01d-home-4.xml: 13 Cyrillic text(s): Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева | Пътят на пътя | Огънят на здрача | Дъхът на любовта | Забравеният звездите | Далечният морето | Дългият пътя | Дъхът на планините | Дъхът на спомените | Световен ден на хляба! 🍞🫓🥖
en-light/01e-search-12.xml: 12 Cyrillic text(s): Спомен за здрача | Веска Пенчева | 12 -те вятъра | Гарфилд, Джудит и др. | Белият дома | Николай Симеонов | Белият здрача | Мартин Тонев | Белият пътя | Мила Здравкова | ГОФ „Явор“ представи достойно Яворец на Националния фестивал „Песни в  | Световен ден на книгата · Пенчо Славейков
en-light/02-catalog.xml: 12 Cyrillic text(s): "Ох..." | Джиан, Филип | 12 -те вятъра | Гарфилд, Джудит и др. | 6 дни в Ал Араф | Райт, Мишел | 66 градуса Северна ширина | Ридпат, Майкъл | Аз обичам Ню Йорк | Келк, Линдзи | Аз обичам Париж | Ако върнеш времето назад
en-light/02b-filters.xml: 0 Cyrillic text(s)
en-light/02c-filters-2.xml: 0 Cyrillic text(s)
en-light/02d-sort.xml: 0 Cyrillic text(s)
en-light/02e-shelf.xml: 33 Cyrillic text(s): "Ох...", Джиан, Филип | 12 -те вятъра, Гарфилд, Джудит и др. | 6 дни в Ал Араф, Райт, Мишел | 66 градуса Северна ширина, Ридпат, Майкъл | Аз обичам Ню Йорк, Келк, Линдзи | Аз обичам Париж, Келк, Линдзи | Ако върнеш времето назад, Потър, Александра | Ако останеш, Коул, Кортни | Алтъна, Никова, Ивелина | Анатомът, Андахази, Федерико | Бал на чувствата Най-доброто парти правено някога, Бакстър, Рода | Бевълстоук : Кн. 1 - 2, Куин, Джулия, copy 1 of 2 | Бевълстоук : Кн. 1 - 2, Куин, Джулия, copy 2 of 2 | Безсрамна добродетел, Робъртс, Нора
en-light/02f-shelf-2.xml: 29 Cyrillic text(s): Бевълстоук : Кн. 1 - 2, Куин, Джулия, copy 1 of 2 | Бевълстоук : Кн. 1 - 2, Куин, Джулия, copy 2 of 2 | Безсрамна добродетел, Робъртс, Нора | Белият вятъра, Петър Здравков | Белият детството, Симеон Колев | Белият дома, Николай Симеонов, copy 1 of 7 | Белият дома, Николай Симеонов, copy 2 of 7 | Белият дома, Николай Симеонов, copy 3 of 7 | Белият дома, Николай Симеонов, copy 4 of 7 | Белият дома, Николай Симеонов, copy 5 of 7 | Белият дома, Николай Симеонов, copy 6 of 7 | Белият дома, Николай Симеонов, copy 7 of 7 | Белият звездите, Диана Христова
en-light/02g-search-12.xml: 12 Cyrillic text(s): 12 -те вятъра | Спомен за здрача | Веска Пенчева | Гарфилд, Джудит и др. | Белият дома | Николай Симеонов | Белият здрача | Мартин Тонев | Белият пътя | Мила Здравкова | Времето на войната | Елена Русева
en-light/03-book.xml: 5 Cyrillic text(s): Спомен за здрача | Веска Пенчева | Сиела, Русе | изкуство | 82-П24
en-light/03b-book-2.xml: 3 Cyrillic text(s): Сиела, Русе | изкуство | 82-П24
en-light/03c-book-3.xml: 3 Cyrillic text(s): Сиела, Русе | изкуство | 82-П24
en-light/04-surprise.xml: 1 Cyrillic text(s): Suggestion: Легенда за детството — Васил Николов
en-light/05-my.xml: 0 Cyrillic text(s)
en-light/05b-my-2.xml: 0 Cyrillic text(s)
en-light/06-card.xml: 0 Cyrillic text(s)
en-light/06b-card-full.xml: 0 Cyrillic text(s)
en-light/07-want.xml: 0 Cyrillic text(s)
en-light/08-news.xml: 4 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с.  | Деня на християнското семейство | Save: Деня на християнското семейство
en-light/08b-news-2.xml: 11 Cyrillic text(s): Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с.  | Деня на християнското семейство | Save: Деня на християнското семейство | 20 години - Празник на райската ябълка в с. Хрищени | Save: 20 години - Празник на райската ябълка в с. Хрищени | Четем заедно – мъдростта на поколенията | Save: Четем заедно – мъдростта на поколенията | Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в Яворе | Save: Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в | Световен ден на хляба! 🍞🫓🥖 | Save: Световен ден на хляба!
en-light/09-article.xml: 4 Cyrillic text(s): Групата за народни танци при читалището, ФФ „Врабево в ритми“ 2026 | Групата за народни танци при НЧ „Васил Левски – 1922“ с. Яворец с ръко | С много настроение, талант и любов към българския фолклор Групата за н | Нашите танцьори представиха достойно читалището и село Яворец, като по
en-light/09b-article-2.xml: 4 Cyrillic text(s): Групата за народни танци при читалището, ФФ „Врабево в ритми“ 2026 | Групата за народни танци при НЧ „Васил Левски – 1922“ с. Яворец с ръко | С много настроение, талант и любов към българския фолклор Групата за н | Нашите танцьори представиха достойно читалището и село Яворец, като по
en-light/09c-reader-sheet.xml: 0 Cyrillic text(s)
en-light/09d-share-sheet.xml: 0 Cyrillic text(s)
en-light/10-calendar.xml: 10 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Международен ден на инвалида | Програма с клуба на инвалида към читалището. | Никулден | Традиционен народен и религиозен празник. | Игнажден | Традиционен народен обичай — Игнажден. | Богоявление | Ивановден · Стоян Михайловски
en-light/11-event.xml: 3 Cyrillic text(s): Световен ден за борба срещу СПИН | НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец | Информационна инициатива за младежи и ученици.
en-light/11b-event-2.xml: 3 Cyrillic text(s): Световен ден за борба срещу СПИН | НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец | Информационна инициатива за младежи и ученици.
en-light/11c-event-share.xml: 0 Cyrillic text(s)
en-light/12-more.xml: 0 Cyrillic text(s)
en-light/12b-more-2.xml: 0 Cyrillic text(s)
en-light/13-gallery.xml: 6 Cyrillic text(s): Фотодокументална изложба | Фолклорна група „Явор“ | Клуб за народни танци | Ансамбъл „Яворски хлапета“ | Село Яворец | Природата край Яворец
en-light/14-album.xml: 9 Cyrillic text(s): Сградата на читалището в Яворец | Фолклорен състав при читалището | Хорът на сцена | 70-те години | Сценичен ансамбъл Яворски хлапета | Фолклорна група Явор | Клуб за народни танци | Основоположници на ТКЗС | Фотодокументална изложба
en-light/15-viewer.xml: 0 Cyrillic text(s)
en-light/16-contacts.xml: 3 Cyrillic text(s): пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334 | Chair: Пламен Христов | Secretary: Даниела Цвяткова
en-light/16b-contacts-2.xml: 3 Cyrillic text(s): пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334 | Chair: Пламен Христов | Secretary: Даниела Цвяткова
en-light/17-documents.xml: 9 Cyrillic text(s): Декларация за частни интереси | Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, к | Open with a PDF app: Декларация за частни интереси | Отчет за дейност 2025 | Отчетът за дейността през 2025 г. представя основните инициативи, пост | Open with a PDF app: Отчет за дейност 2025 | Устав | Уставът представлява основният вътрешен документ, който определя целит | Open with a PDF app: Устав
en-light/17b-documents-2.xml: 9 Cyrillic text(s): Декларация за частни интереси | Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, к | Open with a PDF app: Декларация за частни интереси | Отчет за дейност 2025 | Отчетът за дейността през 2025 г. представя основните инициативи, пост | Open with a PDF app: Отчет за дейност 2025 | Устав | Уставът представлява основният вътрешен документ, който определя целит | Open with a PDF app: Устав
en-light/18-settings.xml: 0 Cyrillic text(s)
en-light/18b-settings-2.xml: 0 Cyrillic text(s)
en-light/18c-settings-3.xml: 0 Cyrillic text(s)
en-light/18d-settings-4.xml: 0 Cyrillic text(s)
en-light/18e-text-size.xml: 0 Cyrillic text(s)
en-light/18f-language.xml: 1 Cyrillic text(s): Български
en-light/18g-theme.xml: 0 Cyrillic text(s)
en-light/18h-notifications.xml: 0 Cyrillic text(s)
en-light/18i-privacy-policy.xml: 0 Cyrillic text(s)
en-light/18j-terms.xml: 0 Cyrillic text(s)
en-light/18k-about.xml: 0 Cyrillic text(s)
en-light/18l-diagnostics.xml: 0 Cyrillic text(s)
en-light/18m-diagnostics-2.xml: 0 Cyrillic text(s)
en-light/19-login.xml: 0 Cyrillic text(s)
en-light/20-scanner.xml: 0 Cyrillic text(s)
en-light/20b-scan-manual.xml: 0 Cyrillic text(s)
TOTAL Cyrillic texts over 56 screens: 227
CAP en-extra/01-contacts-hours: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Community Centre “Vasil Levs · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CONTACTS en hours: text="Closed · opens tomorrow at 08:00" text="Monday – Thursday: 08:00 – 16:30" text="Friday: 08:00 – 16:00" text="Saturday – Sunday: closed" 
en-extra/01-contacts-hours.xml: 3 Cyrillic text(s): пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334 | Chair: Пламен Христов | Secretary: Даниела Цвяткова
TOTAL Cyrillic texts over 1 screens: 3
## 5b. Font scale 1.5, English: tab labels, Home covers, the other tabs
CAP font150-en/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=18 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
    CLIP: cut 0, squeezed 0, overlapping clickables 0
TABS font150-en: bottom tab labels: 5: Home=[39,2247][160,2302] w121 h55 Catalogue=[232,2247][409,2302] w177 h55 My library=[449,2247][632,2302] w183 h55 News=[704,2247][817,2302] w113 h55 More=[928,2247][1032,2302] w104 h55
CAP font150-en/01b-home-2: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Latest news · EVENT · · October 16, 2026 · Фолклорно пътешествие из Пир · My books · Library card
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/01c-home-3: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Want to read · Contacts · CALENDAR · Upcoming events · All · 1
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/01d-home-4: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | New arrivals · Open catalogue · Closed · opens tomorrow at 0 · Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/02-catalog: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=43 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
    CLIP: cut 1, squeezed 0, overlapping clickables 0: 'ISBN' touches the right edge (1025, 526, 1080, 594)
CAP font150-en/02-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | News · Calendar · Search news · All · Saved · Library
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/02-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Due dates and renewals · aft
    CLIP: cut 0, squeezed 0, overlapping clickables 0
CAP font150-en/02-more: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
    CLIP: cut 0, squeezed 0, overlapping clickables 0
TABS font150-en (on More): bottom tab labels: 5: Home=[39,2247][160,2302] w121 h55 Catalogue=[232,2247][409,2302] w177 h55 My library=[449,2247][632,2302] w183 h55 News=[704,2247][817,2302] w113 h55 More=[928,2247][1032,2302] w104 h55
font150-en/01-home.xml: 2 Cyrillic text(s): November 30, 2026 · *Св. ап. Андрей Първозвани (Андреевден) (Тип. с. 1 | Четем заедно – мъдростта на поколенията
font150-en/01b-home-2.xml: 3 Cyrillic text(s): Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в Яворе | Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици.
font150-en/01c-home-3.xml: 10 Cyrillic text(s): Световен ден за борба срещу СПИН | Информационна инициатива за младежи и ученици. | Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева | Пътят на пътя | Огънят на здрача | Дъхът на любовта | Забравеният звездите
font150-en/01d-home-4.xml: 12 Cyrillic text(s): Дъхът на спомените — том 3 | Гласът на реката | Забравеният морето — том 3 | Черният изгрева | Пътят на пътя | Огънят на здрача | Дъхът на любовта | Забравеният звездите | Далечният морето | Дългият пътя | Дъхът на планините | Дъхът на спомените
font150-en/02-catalog.xml: 11 Cyrillic text(s): "Ох..." | Джиан, Филип | 12 -те вятъра | Гарфилд, Джудит и др. | 6 дни в Ал Араф | Райт, Мишел | 66 градуса Северна ширина | Ридпат, Майкъл | Аз обичам Ню Йорк | Келк, Линдзи | Аз обичам Париж
font150-en/02-more.xml: 0 Cyrillic text(s)
font150-en/02-my.xml: 0 Cyrillic text(s)
font150-en/02-news.xml: 2 Cyrillic text(s): Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“ | Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с. 
TOTAL Cyrillic texts over 8 screens: 40
## 6. Tablet: 1600x2560 px at density 320 (800x1280 dp, Home = TABLET) and landscape (1280x800 dp, Home = SPLIT)
TABLET: 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0
CAP tablet-portrait/01-home: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-portrait/01b-home-2: targets=32 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=57 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
CAP tablet-portrait/01c-home-3: targets=30 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · БИБЛИОТЕКА
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
CAP tablet-landscape/01-home: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=41 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-landscape/01b-home-2: targets=23 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=43 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
CAP tablet-landscape/01c-home-3: targets=38 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=50 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
CAP tablet-landscape-en/01-home: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Search books, news, events…] | Home · Catalogue · My library · News · More · “Vasil Levski – 1922”
CAP tablet-landscape-en/01b-home-2: targets=31 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=52 ellipsized=0 | Home · Catalogue · My library · News · More · Latest news
## Z0. Crashes and ANRs of the whole part
W26C w26b36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
contact sheets: 11 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.44 (2000400) | Профил: чака | Студен старт · 6 | Първи кадър: медиана 2238 мс, последен 1512 мс | Пълно показване: медиана 2484 мс, последно 1711 мс | Топъл старт · 1 | Първи кадър: медиана 1262 мс, последен 1262 мс | Пълно показване: медиана 1676 
DIAG SCREEN (scrolled): text="Версия 1.2.44 (2000400)" text="Профил: чака" text="Студен старт · 6" text="Първи кадър: медиана 2238 мс, последен 1512 мс" text="Пълно показване: медиана 2484 мс, последно 1711 мс" text="Топъл старт · 1" text="Първи кадър: медиана 1262 мс, последен 1262 мс" text="Пълно показване: медиана 1676 мс, последно 1676 мс" text="Насечени кадри по екрани" text="article: 11,3 % от 71 кадъра · най-бавен 558 мс" text="CPU време на кадъра (без видеокартата): средно 207 мс, най-бавен 795 мс" text="event: 7,2 % от 69 кадъра · най-бавен 575 мс" text="CPU време на кадъра (без видеокартата): средно 241 мс, най-бавен 805 мс" text="catalog: 7,2 % от 236 кадъра · най-бавен 953 мс" text="CPU време на кадъра 
APP W/E lines (pids ['4318', '5130', '10556', '11266', '11944', '12489']): 1534 in 132 groups
     448  W/Codec2Client: query -- param skipped: index = #.
     322  W/ColorUtils: expected specified color aspects (#:#:#:#)
     122  W/HWUI: Image decoding logging dropped!
     113  E/MediaCodec: Media Quality Service not found.
     113  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     113  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       6  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       6  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       6  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       6  W/HWUI: Unknown dataspace #
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       5  W/BasicSecureTextField: 	at cr#.d(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       5  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ee#.m()(r#-map-id-c#fe#b#ae#cc#d#fbc
       4  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/AMessage: failed to deliver message as target handler # is gone.
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@b#
       3  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/BasicSecureTextField: 	at dq#.d(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       3  W/BasicSecureTextField: 	at ze#.a(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
       3  W/BasicSecureTextField: 	at b#.c(r#-map-id-c#fe#b#ae#cc#d#fbc#e#be#ce#dfa#b#de#c#e#d#f#d#dc#:#)
contact sheets: 12 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4318', '5130', '10556', '11266', '11944', '12489']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 26
   skipped-frames events=26 max=93 total=1220
== Davey: 64
   davey events=64 max=2266ms median=881ms
== NativeLink: 6
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w26w33

```
part w26w33; APK: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
base APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
installed:  versionCode=2000400 minSdk=26 targetSdk=37  versionName=1.2.44 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5649 ms
launcher: com.google.android.apps.nexuslauncher
## 7a. Both widgets pinned from Settings › Уиджети (guest, device clock as the runner's)
PIN main dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="2 books to return" text="in 3 days" text="Oct 15" text="Next event" text="Literary evening" text="Octobe
WIDGET 10-main: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 10-main: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · утре 08:00|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на ин
WIDGET 10-main: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WARN: Settings not found
WIDGET 20-both: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 20-both: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · утре 08:00|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на ин
WIDGET 20-both: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 20-both (device Mon 20:28:51 UTC): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][491,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][491,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · утре 08:00' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
WIDGET line now: ['Затворено · утре 08:00']
ALARM 20-both:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-11-30 22:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+1h31m0s679ms app_standby=-1m7s174ms device_idle=-- battery_saver=-1m7s174ms tare=-1m7s174ms| whenElapsed=+1h31m0s679ms maxWhenElapsed=+1h41m0s679ms|
## 7b. Device clock Monday 30 Nov 16:28:40 Europe/Sofia (Mon–Thu 08:00–16:30): expect „Затваря в 16:30“, then by itself after 16:30:01 (+ alarm window ≤ 2 min) „Затворено · утре 08:00“
timezone → Europe/Sofia: prop Europe/Sofia; device Mon 2026-11-30 22:29 EET
device date now: Mon Nov 30 16:28:42 EET 2026
nudge (the alarm's own broadcast, OPEN_STATUS): Broadcast completed: result=0
WIDGET 30-mon-1628: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 30-mon-1628: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затваря в 16:30|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|
WIDGET 30-mon-1628: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 30-mon-1628 (device Mon 16:29:03 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][400,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][400,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затваря в 16:30' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
WIDGET line at 16:29:12: ['Затваря в 16:30']
ALARM 30-mon-1628:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-11-30 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+48s590ms app_standby=-27s417ms device_idle=-- battery_saver=-27s417ms tare=-27s417ms| whenElapsed=+48s590ms maxWhenElapsed=+2m48s590ms|
WATCH mon 16:29:33: ['Затваря в 16:30']
WATCH mon 16:29:53: ['Затваря в 16:30']
WATCH mon 16:30:14: ['Затваря в 16:30']
WATCH mon 16:30:35: ['Затваря в 16:30']
WATCH mon 16:30:55: ['Затваря в 16:30']
WATCH mon 16:31:16: ['Затваря в 16:30']
WATCH mon 16:31:37: ['Затворено · утре 08:00']  ← CHANGED
WATCH mon 16:31:58: ['Затворено · утре 08:00']
WATCH mon 16:32:19: ['Затворено · утре 08:00']
WATCH mon 16:32:40: ['Затворено · утре 08:00']
WATCH mon 16:33:01: ['Затворено · утре 08:00']
WATCH mon 16:33:22: ['Затворено · утре 08:00']
WATCH mon 16:33:42: ['Затворено · утре 08:00']
WIDGET 31-mon-after: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 31-mon-after: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · утре 08:00|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на ин
WIDGET 31-mon-after: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 31-mon-after (device Mon 16:33:55 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][491,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][491,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · утре 08:00' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
ALARM 31-mon-after:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+7h26m5s800ms app_standby=-2m24s294ms device_idle=-- battery_saver=-2m24s294ms tare=-2m24s294ms| whenElapsed=+7h26m5s800ms maxWhenElapsed=+7h36m5s800ms|--| *alarm*:org.chyavorec.app.widget.OPEN_STATUS| | Alarm manager stats:|
## 7c. Clock jumped forward to Tuesday 1 Dec 07:59:20 (the midnight alarm is now in the past), then 08:00 opening
device date now: Tue Dec  1 07:59:25 EET 2026
WIDGET line after the jump at 07:59:44: ['Затворено · утре 08:00']
WSTATUS 40-tue-0759 (device Tue 07:59:45 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][491,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][491,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · утре 08:00' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
ALARM 40-tue-0759:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=-7h59m44s449ms app_standby=-2m49s853ms device_idle=-- battery_saver=-2m49s853ms tare=-2m49s853ms| whenElapsed=-2m49s853ms maxWhenElapsed=+24855d3h14m7s422ms|--| *alarm*:org.chyavorec.app.widget.OPEN_STATUS| | Alarm manager stats:|
WATCH tue 08:00:06: ['Затворено · утре 08:00']
WATCH tue 08:00:27: ['Затворено · утре 08:00']
WATCH tue 08:00:47: ['Затворено · утре 08:00']
WATCH tue 08:01:09: ['Затворено · утре 08:00']
WATCH tue 08:01:30: ['Затворено · утре 08:00']
WATCH tue 08:01:52: ['Затворено · утре 08:00']
WATCH tue 08:02:13: ['Затворено · утре 08:00']
WATCH tue 08:02:35: ['Затворено · утре 08:00']
WATCH tue 08:02:56: ['Затворено · утре 08:00']
WATCH tue 08:03:18: ['Затворено · утре 08:00']
WIDGET 41-tue-after: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 41-tue-after: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · утре 08:00|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на ин
WIDGET 41-tue-after: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 41-tue-after (device Tue 08:03:32 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][491,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][491,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · утре 08:00' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
ALARM 41-tue-after:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=-8h3m31s281ms app_standby=-6m36s685ms device_idle=-- battery_saver=-6m36s685ms tare=-6m36s685ms| whenElapsed=-6m36s685ms maxWhenElapsed=+24855d3h14m7s590ms|--| *alarm*:org.chyavorec.app.widget.OPEN_STATUS| | Alarm manager stats:|
## 7d. Friday 4 Dec 15:59:20 → 16:00 („Затваря скоро“ on Friday, closes 16:00)
device date now: Fri Dec  4 15:59:25 EET 2026
nudge: Broadcast completed: result=0
WIDGET line at 15:59:42: ['Затваря в 16:00']
ALARM 50-fri-1559:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-04 16:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+17s652ms app_standby=-15s507ms device_idle=-- battery_saver=-15s507ms tare=-15s507ms| whenElapsed=+17s652ms maxWhenElapsed=+2m17s652ms|--| *alarm*:org.chyavorec.app.widget.OPEN_STATUS| | Alarm manager stats:|
WATCH fri 16:00:04: ['Затваря в 16:00']
WATCH fri 16:00:24: ['Затворено · пон. 08:00']  ← CHANGED
WATCH fri 16:00:46: ['Затворено · пон. 08:00']
WATCH fri 16:01:07: ['Затворено · пон. 08:00']
WATCH fri 16:01:28: ['Затворено · пон. 08:00']
WATCH fri 16:01:48: ['Затворено · пон. 08:00']
WATCH fri 16:02:09: ['Затворено · пон. 08:00']
WATCH fri 16:02:29: ['Затворено · пон. 08:00']
WATCH fri 16:02:50: ['Затворено · пон. 08:00']
WATCH fri 16:03:11: ['Затворено · пон. 08:00']
WIDGET 51-fri-after: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 51-fri-after: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · пон. 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игнажден|20 декември 2026|Влез с читателската 
WIDGET 51-fri-after: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 51-fri-after (device Fri 16:03:23 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][491,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][491,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · пон. 08:00' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
## 7e. English (app language) and dark, Saturday 12:00 (closed, the longest line „Closed · Mon 08:00“)
device date now: Sat Dec  5 12:00:06 EET 2026
nudge: Broadcast completed: result=0
WIDGET 60-en-sat: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 60-en-sat: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Chitalishte Yavorets|Closed · Mon 08:00|Scan|Catalogue|Upcoming events|Никулден|December 6, 2026|Игнажден|December 20, 2026|Sign in with your libr
WIDGET 60-en-sat: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 60-en-sat (device Sat 12:00:30 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][555,297]] resource-id='org.chyavorec.app:id/widget_title' text='Chitalishte Yavorets' id=org.chyavorec.app:id/widget_title|[[157,297][433,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][433,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Closed · Mon 08:00' id=org.chyavorec.app:id/widget_open_text|[[642,223][768,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Scan' id=org.chyavorec.app:id/widget_scan|[[789,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Catalogue' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,435]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Sign in with your library card to see your due dates here.' id=org.chyavorec.app:id/widget_guest_text|[[556,424][706,550]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Sign in' id=org.chyavorec.app:id/widget_sign_in|
nudge: Broadcast completed: result=0
WIDGET 61-en-sat-dark: found after 1 page swipe(s) from the first home page; night: Night mode: yes
WIDGET 61-en-sat-dark: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Chitalishte Yavorets|Closed · Mon 08:00|Scan|Catalogue|Upcoming events|Никулден|December 6, 2026|Игнажден|December 20, 2026|Sign in with your libr
WIDGET 61-en-sat-dark: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 61-en-sat-dark (device Sat 12:00:54 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][555,297]] resource-id='org.chyavorec.app:id/widget_title' text='Chitalishte Yavorets' id=org.chyavorec.app:id/widget_title|[[157,297][433,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][433,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Closed · Mon 08:00' id=org.chyavorec.app:id/widget_open_text|[[642,223][768,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Scan' id=org.chyavorec.app:id/widget_scan|[[789,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Catalogue' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,435]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Sign in with your library card to see your due dates here.' id=org.chyavorec.app:id/widget_guest_text|[[556,424][706,550]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Sign in' id=org.chyavorec.app:id/widget_sign_in|
nudge: Broadcast completed: result=0
WIDGET 62-bg-sat: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 62-bg-sat: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · пон. 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игнажден|20 декември 2026|Влез с читателската 
WIDGET 62-bg-sat: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 62-bg-sat (device Sat 12:01:15 EET): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][491,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][491,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · пон. 08:00' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
timezone → Etc/UTC: prop Etc/UTC; device Sat 2026-12-05 10:01 UTC
device date now: Mon Nov 30 20:43:55 UTC 2026
WIDGET 70-restored: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 70-restored: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · пон. 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игнажден|20 декември 2026|Влез с читателската 
WIDGET 70-restored: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 70-restored (device Mon 20:44:13 UTC): [[94,262][141,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[157,236][541,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[157,297][491,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[157,308][173,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[186,297][491,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · пон. 08:00' id=org.chyavorec.app:id/widget_open_text|[[596,223][793,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[814,223][986,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][986,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|
## Z0. Crashes and ANRs of the whole part
W26C w26w33 (API 33): FATAL(any process)=2 of the app=0 ANR=0; FATAL lines 2, ANR lines 0, app process deaths 0
11-30 20:28:11.158  8135  8135 E AndroidRuntime: FATAL EXCEPTION: main
11-30 20:28:11.158  8135  8135 E AndroidRuntime: PID: 8135
11-30 20:28:11.158  8135  8135 E AndroidRuntime: java.lang.NullPointerException: Attempt to invoke virtual method 'java.lang.CharSequence android.view.accessibility.AccessibilityNodeInfo.getContentDescription()' on a null object reference
--
11-30 20:28:18.383  8174  8174 E AndroidRuntime: FATAL EXCEPTION: main
11-30 20:28:18.383  8174  8174 E AndroidRuntime: PID: 8174
11-30 20:28:18.383  8174  8174 E AndroidRuntime: java.lang.NullPointerException: Attempt to invoke virtual method 'java.lang.CharSequence android.view.accessibility.AccessibilityNodeInfo.getContentDescription()' on a null object reference
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.44 (2000400) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 3601 мс, последен 3601 мс | Пълно показване: медиана 3986 мс, последно 3986 мс | Топъл старт · 1 | Първи кадър: медиана 1479 мс, последен 1479 мс | Насечени кадри по екрани | set
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.44 (2000400)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 3601 мс, последен 3601 мс" text="Пълно показване: медиана 3986 мс, последно 3986 мс" text="Топъл старт · 1" text="Първи кадър: медиана 1479 мс, последен 1479 мс" text="Насечени кадри по екрани" text="settings: 27,8 % от 36 кадъра · най-бавен 1417 мс" text="CPU време на кадъра (без видеокартата): средно 361 мс, най-бавен 1891 мс" text="more: 9,7 % от 31 кадъра · най-бавен 725 мс" text="CPU време на кадъра (без видеокартата): средно 388 мс, най-
APP W/E lines (pids ['5197', '6517', '8062']): 23 in 8 groups
       4  E/OpenGLRenderer: Unable to match the desired swap behavior.
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       3  W/Parcel: Expecting binder but got null!
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/Gralloc4: allocator #.x is not supported
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ed#e-#b#-#f#-a#b-#cc#df#b#, generation=#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5197', '6517', '8062']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 26
   skipped-frames events=26 max=100 total=1421
== Davey: 51
   davey events=51 max=2844ms median=1041ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 4 block(s) {'FATAL': 2, 'SIGNAL': 2} → crashes.txt
```

## w26w36x

```
part w26w36x; APK: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
base APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.44 aa31b92 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000400; update manifest: the real one (releases/latest) size 4763554 bytes
installed:  versionCode=2000400 minSdk=26 targetSdk=37  versionName=1.2.44 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3892 ms
launcher: com.google.android.apps.nexuslauncher
## 7a. Both widgets pinned from Settings › Уиджети (guest, device clock as the runner's)
PIN main dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets widget, 4 wide by 2 high Due dates, the next event and a quick scan" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="
WIDGET 10-main: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 10-main: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · утре 08:00|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на ин
WIDGET 10-main: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
PIN book dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Book of the day widget, 3 wide by 2 high A different book from the library catalogue every day, with its cover, title and author" content-desc="Book of the day" text="Book of the day" text=
WIDGET 20-both: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 20-both: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · утре 08:00|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на ин
WIDGET 20-both: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 20-both (device Mon 20:28:37 UTC): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][501,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][501,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · утре 08:00' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,989][675,1056]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1061][729,1256]] resource-id='org.chyavorec.app:id/widget_book_title' text='Невидимият жи
WIDGET line now: ['Затворено · утре 08:00']
ALARM 20-both:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-11-30 22:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+1h31m16s632ms app_standby=-1m15s597ms device_idle=-- battery_saver=-1m15s597ms| whenElapsed=+1h31m16s632ms maxWhenElapsed=+1h41m16s632ms|--| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | policyWhenElapsed: requester=+1h31m16s632ms app_standby=-1m29s705ms device_idle=-- battery_saver=-1m18s795ms| |
## 7b. Device clock Monday 30 Nov 16:28:40 Europe/Sofia (Mon–Thu 08:00–16:30): expect „Затваря в 16:30“, then by itself after 16:30:01 (+ alarm window ≤ 2 min) „Затворено · утре 08:00“
timezone → Europe/Sofia: prop Europe/Sofia; device Mon 2026-11-30 22:28 EET
device date now: Mon Nov 30 16:28:42 EET 2026
nudge (the alarm's own broadcast, OPEN_STATUS): Broadcast completed: result=0
WIDGET 30-mon-1628: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 30-mon-1628: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затваря в 16:30|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|
WIDGET 30-mon-1628: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 30-mon-1628 (device Mon 16:29:06 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][410,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][410,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затваря в 16:30' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,989][675,1056]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1061][729,1256]] resource-id='org.chyavorec.app:id/widget_book_title' text='Невидимият живот на 
WIDGET line at 16:29:18: ['Затваря в 16:30']
ALARM 30-mon-1628:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-11-30 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+42s880ms app_standby=-31s657ms device_idle=-- battery_saver=-31s657ms| whenElapsed=+42s880ms maxWhenElapsed=+2m42s880ms|--| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | policyWhenElapsed: requester=+1h30m35s875ms app_standby=-2m10s462ms device_idle=-- battery_saver=-1m59s552ms| |
WATCH mon 16:29:41: ['Затваря в 16:30']
WATCH mon 16:30:03: ['Затваря в 16:30']
WATCH mon 16:30:24: ['Затворено · утре 08:00']  ← CHANGED
WATCH mon 16:30:49: ['Затворено · утре 08:00']
WATCH mon 16:31:10: ['Затворено · утре 08:00']
WATCH mon 16:31:31: ['Затворено · утре 08:00']
WATCH mon 16:31:55: ['Затворено · утре 08:00']
WATCH mon 16:32:16: ['Затворено · утре 08:00']
WATCH mon 16:32:37: ['Затворено · утре 08:00']
WATCH mon 16:33:01: ['Затворено · утре 08:00']
WATCH mon 16:33:22: ['Затворено · утре 08:00']
WATCH mon 16:33:45: ['Затворено · утре 08:00']
WIDGET 31-mon-after: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 31-mon-after: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · утре 08:00|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на ин
WIDGET 31-mon-after: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 31-mon-after (device Mon 16:33:59 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][501,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][501,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · утре 08:00' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,989][675,1056]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1061][729,1256]] resource-id='org.chyavorec.app:id/widget_book_title' text='Невидимият жи
ALARM 31-mon-after:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+7h26m1s202ms app_standby=-3m55s945ms device_idle=-- battery_saver=-3m55s945ms| whenElapsed=+7h26m1s202ms maxWhenElapsed=+7h36m1s202ms|--| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | policyWhenElapsed: requester=+1h25m54s198ms app_standby=-6m52s139ms device_idle=-- battery_saver=-6m41s229ms| |
## 7c. Clock jumped forward to Tuesday 1 Dec 07:59:20 (the midnight alarm is now in the past), then 08:00 opening
device date now: Tue Dec  1 07:59:22 EET 2026
WIDGET line after the jump at 07:59:42: ['Затворено · днес 08:00']
WSTATUS 40-tue-0759 (device Tue 07:59:42 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][507,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][507,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · днес 08:00' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,989][675,1056]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1061][729,1256]] resource-id='org.chyavorec.app:id/widget_book_title' text='Невидимият жи
ALARM 40-tue-0759:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 08:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+18s64ms app_standby=-21s946ms device_idle=-- battery_saver=-21s946ms| whenElapsed=+18s64ms maxWhenElapsed=+2m18s64ms|--| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | policyWhenElapsed: requester=+1h25m31s175ms app_standby=-7m15s162ms device_idle=-- battery_saver=-7m4s252ms| |
WATCH tue 08:00:04: ['Затворено · днес 08:00']
WATCH tue 08:00:27: ['Затворено · днес 08:00']
WATCH tue 08:00:50: ['Затворено · днес 08:00']
WATCH tue 08:01:11: ['Затворено · днес 08:00']
WATCH tue 08:01:34: ['Затворено · днес 08:00']
WATCH tue 08:01:56: ['Затворено · днес 08:00']
WATCH tue 08:02:19: ['Отворено до 16:30']  ← CHANGED
WATCH tue 08:02:41: ['Отворено до 16:30']
WATCH tue 08:03:04: ['Отворено до 16:30']
WIDGET 41-tue-after: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 41-tue-after: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Читалище Яворец|Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалид
WIDGET 41-tue-after: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 41-tue-after (device Tue 08:03:18 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][449,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][449,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Отворено до 16:30' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,989][675,1056]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1061][729,1256]] resource-id='org.chyavorec.app:id/widget_book_title' text='Невидимият живот н
ALARM 41-tue-after:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+7h56m42s333ms app_standby=-1m17s632ms device_idle=-- battery_saver=-1m17s632ms| whenElapsed=+7h56m42s333ms maxWhenElapsed=+8h6m42s333ms|--| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | policyWhenElapsed: requester=+1h21m55s444ms app_standby=-10m50s893ms device_idle=-- battery_saver=-10m39s983ms| |
## 7d. Friday 4 Dec 15:59:20 → 16:00 („Затваря скоро“ on Friday, closes 16:00)
device date now: Fri Dec  4 15:59:22 EET 2026
nudge: Broadcast completed: result=0
WIDGET line at 15:59:42: ['Затваря в 16:00']
ALARM 50-fri-1559:  tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-04 16:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| policyWhenElapsed: requester=+17s906ms app_standby=-18s277ms device_idle=-- battery_saver=-18s277ms| whenElapsed=+17s906ms maxWhenElapsed=+2m17s906ms|--| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | policyWhenElapsed: requester=+1h21m32s261ms app_standby=-11m14s76ms device_idle=-- battery_saver=-11m3s166ms| |
WATCH fri 16:00:04: ['Затваря в 16:00']
WATCH fri 16:00:27: ['Затваря в 16:00']
WATCH fri 16:00:48: ['Затваря в 16:00']
WATCH fri 16:01:10: ['Затваря в 16:00']
WATCH fri 16:01:33: ['Затворено · пон. 08:00']  ← CHANGED
WATCH fri 16:01:55: ['Затворено · пон. 08:00']
WATCH fri 16:02:18: ['Затворено · пон. 08:00']
WATCH fri 16:02:39: ['Затворено · пон. 08:00']
WATCH fri 16:03:00: ['Затворено · пон. 08:00']
WATCH fri 16:03:23: ['Затворено · пон. 08:00']
WIDGET 51-fri-after: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 51-fri-after: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · пон. 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игнажден|20 декември 2026|Влез с читателската 
WIDGET 51-fri-after: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 51-fri-after (device Fri 16:03:37 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][501,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][501,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · пон. 08:00' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,989][675,1056]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1061][729,1256]] resource-id='org.chyavorec.app:id/widget_book_title' text='Невидимият жи
## 7e. English (app language) and dark, Saturday 12:00 (closed, the longest line „Closed · Mon 08:00“)
device date now: Sat Dec  5 12:00:02 EET 2026
nudge: Broadcast completed: result=0
WIDGET 60-en-sat: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 60-en-sat: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Chitalishte Yavorets|Closed · Mon 08:00|Scan|Catalogue|Upcoming events|Никулден|December 6, 2026|Игнажден|December 20, 2026|Sign in with your libr
WIDGET 60-en-sat: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 60-en-sat (device Sat 12:00:27 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][565,297]] resource-id='org.chyavorec.app:id/widget_title' text='Chitalishte Yavorets' id=org.chyavorec.app:id/widget_title|[[167,297][443,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][443,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Closed · Mon 08:00' id=org.chyavorec.app:id/widget_open_text|[[632,223][758,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Scan' id=org.chyavorec.app:id/widget_scan|[[779,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Catalogue' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,435]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Sign in with your library card to see your due dates here.' id=org.chyavorec.app:id/widget_guest_text|[[556,424][706,550]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Sign in' id=org.chyavorec.app:id/widget_sign_in|[[350,1020][690,1087]] resource-id='org.chyavorec.app:id/widget_title' text='Book of the day' id=org.chyavorec.app:id/widget_title|[[350,1092][729,1225]] resource-id='org.chyavorec.app:id/widget_book_title' text='Крадците на мрака' 
nudge: Broadcast completed: result=0
WIDGET 61-en-sat-dark: found after 0 page swipe(s) from the first home page; night: Night mode: yes
WIDGET 61-en-sat-dark: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Chitalishte Yavorets|Closed · Mon 08:00|Scan|Catalogue|Upcoming events|Никулден|December 6, 2026|Игнажден|December 20, 2026|Sign in with your libr
WIDGET 61-en-sat-dark: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 61-en-sat-dark (device Sat 12:00:49 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][565,297]] resource-id='org.chyavorec.app:id/widget_title' text='Chitalishte Yavorets' id=org.chyavorec.app:id/widget_title|[[167,297][443,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][443,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Closed · Mon 08:00' id=org.chyavorec.app:id/widget_open_text|[[632,223][758,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Scan' id=org.chyavorec.app:id/widget_scan|[[779,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Catalogue' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,435]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Sign in with your library card to see your due dates here.' id=org.chyavorec.app:id/widget_guest_text|[[556,424][706,550]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Sign in' id=org.chyavorec.app:id/widget_sign_in|[[350,1020][690,1087]] resource-id='org.chyavorec.app:id/widget_title' text='Book of the day' id=org.chyavorec.app:id/widget_title|[[350,1092][729,1225]] resource-id='org.chyavorec.app:id/widget_book_title' text='Крадците на мрака' 
nudge: Broadcast completed: result=0
WIDGET 62-bg-sat: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 62-bg-sat: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · пон. 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игнажден|20 декември 2026|Влез с читателската 
WIDGET 62-bg-sat: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 62-bg-sat (device Sat 12:01:08 EET): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][501,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][501,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · пон. 08:00' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,1020][675,1087]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1092][729,1225]] resource-id='org.chyavorec.app:id/widget_book_title' text='Крадците на 
timezone → Etc/UTC: prop Etc/UTC; device Sat 2026-12-05 10:01 UTC
device date now: Mon Nov 30 20:43:37 UTC 2026
WIDGET 70-restored: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 70-restored: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · пон. 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игнажден|20 декември 2026|Влез с читателската 
WIDGET 70-restored: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WSTATUS 70-restored (device Mon 20:43:56 UTC): [[104,262][151,309]] resource-id='org.chyavorec.app:id/widget_logo' text='' id=org.chyavorec.app:id/widget_logo|[[167,236][551,297]] resource-id='org.chyavorec.app:id/widget_title' text='Читалище Яворец' id=org.chyavorec.app:id/widget_title|[[167,297][501,336]] resource-id='org.chyavorec.app:id/widget_open' text='' id=org.chyavorec.app:id/widget_open|[[167,308][183,324]] resource-id='org.chyavorec.app:id/widget_open_dot' text='' id=org.chyavorec.app:id/widget_open_dot|[[196,297][501,336]] resource-id='org.chyavorec.app:id/widget_open_text' text='Затворено · пон. 08:00' id=org.chyavorec.app:id/widget_open_text|[[585,223][782,349]] resource-id='org.chyavorec.app:id/widget_scan' text='Сканирай' id=org.chyavorec.app:id/widget_scan|[[803,223][976,349]] resource-id='org.chyavorec.app:id/widget_catalog' text='Каталог' id=org.chyavorec.app:id/widget_catalog|[[556,354][976,473]] resource-id='org.chyavorec.app:id/widget_guest_text' text='Влез с читателската си карта — тук ще виждаш сроковете на книгите си.' id=org.chyavorec.app:id/widget_guest_text|[[556,462][682,588]] resource-id='org.chyavorec.app:id/widget_sign_in' text='Вход' id=org.chyavorec.app:id/widget_sign_in|[[350,1020][675,1087]] resource-id='org.chyavorec.app:id/widget_title' text='Книга на деня' id=org.chyavorec.app:id/widget_title|[[350,1092][729,1225]] resource-id='org.chyavorec.app:id/widget_book_title' text='Крадците на 
## Z0. Crashes and ANRs of the whole part
W26C w26w36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
11-30 20:24:43.004   631  2945 E ActivityManager: ANR in com.google.android.gms.persistent
11-30 20:24:43.004   631  2945 E ActivityManager: PID: 1354
11-30 20:24:43.004   631  2945 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.44 (2000400) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 2760 мс, последен 2129 мс | Пълно показване: медиана 2841 мс, последно 2497 мс | Топъл старт · 1 | Първи кадър: медиана 2273 мс, последен 2273 мс | Насечени кадри по екрани | mor
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.44 (2000400)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 2760 мс, последен 2129 мс" text="Пълно показване: медиана 2841 мс, последно 2497 мс" text="Топъл старт · 1" text="Първи кадър: медиана 2273 мс, последен 2273 мс" text="Насечени кадри по екрани" text="more: 5,0 % от 60 кадъра · най-бавен 251 мс" text="CPU време на кадъра (без видеокартата): средно 231 мс, най-бавен 540 мс" text="settings: 2,5 % от 80 кадъра · най-бавен 576 мс" text="CPU време на кадъра (без видеокартата): средно 269 мс, най-бав
APP W/E lines (pids ['4112', '5240', '5990']): 225 in 23 groups
      68  W/Codec2Client: query -- param skipped: index = #.
      49  W/ColorUtils: expected specified color aspects (#:#:#:#)
      21  W/HWUI: Image decoding logging dropped!
      17  E/MediaCodec: Media Quality Service not found.
      17  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      17  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Unknown dataspace #
       3  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ee#.m()(r#-map-id-c#fe#b#ae#cc#d#fbc
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ed#dded-#-#-a#-#c#f#a#fe#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object f#.s(java.lang.Object)
       1  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@#c#e#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@#a#e
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nz#@#b
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4112', '5240', '5990']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 11
   skipped-frames events=11 max=106 total=628
== Davey: 26
   davey events=26 max=2486ms median=1080ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

