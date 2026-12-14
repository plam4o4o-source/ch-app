# Final check of the 1.2.50 candidate 616e755e (wave31/integ)

## Results (pass / fail, with the evidence)

Candidate 616e755e built as 1.2.50 (versionCode 2001000). Runs 49228850019 (`w31k_*`, `w31f_*`, `w31t_36x`) and
49237930209 (`w31h_*`). No app crash and no app ANR in any part.

### Crashes and ANRs (app process)

| part | API | what | FATAL of the app | ANR of the app | other |
|---|---|---|---|---|---|
| w31f_26 | 26 | crash crawl (47 targets + catalogue, book, events, gallery, misc, join, scanner, search) | 0 | 0 | — |
| w31f_36x | 36 | crash crawl (52 targets + the same sections) | 0 | 0 | — |
| w31k_26 | 26 | fixes 1–4 | 0 | 0 | one SIGSEGV of the `cmd` tool (harness `cmd locale` on API 26), not the app |
| w31k_36x | 36 | fixes 1–4 + predictive back | 0 | 0 | — |
| w31h_26 / w31h_36x | 26 / 36 | Home search ×2 passes | 0 | 0 | — |
| w31t_36x | 36 | tablet 1600x2560 / 320 dpi, rotation on 17 screens | 0 | 0 | — |

### 1. Book fact strip — PASS

- Font 1.0 (1080x2400, 420 dpi, Bulgarian), 136 „Белият детството“: four columns, language „бълг.“ on one line, no
  break (API 26 and 36: `w31k_*/shots/facts/crops/font100-136-strip.jpg`). 312 (German, 1955): four columns,
  „немски“ whole.
- Long call numbers at font 1.0 (399663 ЦБ/949.72.052.2/Б 26, 399657, 399665, 399514, 399633, 399560): the strip
  goes 2×2, the call number on one line, „български“ whole (`font100-399*-strip.jpg`).
- Font 2.0: 136 / 312 / 399560 / 399633 → 2×2 with the full „български“ / „немски“; the longest call numbers
  (399663, 399657, 399665, 399514) → one column (1×4), every value whole (`font200-*-strip.jpg`).
- Note (minor, not the language): at font 2.0 in the 2×2 strip the call number wraps at the slash — „ЦБ/820(73)/ |
  Г 23“ (399560) and „Д/820(73)-93/ | Т 43“ (399633), both APIs (`font200-399560-strip.jpg`, `font200-399633-strip.jpg`).
- The automatic `lines=` / „BROKEN“ verdict in the `FACTS` lines of run 1 is a false positive (the strip's border
  read as a text line); judge by the crops. The OCR line is unreliable for the italic Cormorant.
- Cosmetic: on API 26 the strip dividers are solid lines, on API 36 dotted.

### 2. Home search and Back — PASS

- API 26 (w31k_26 and w31h_26, 3 + 6 rounds of the system Back key, 2 + 4 rounds of the arrow): typed „12“ → Back #1
  hides the keyboard, Back #2 closes the search (tabs back); 1.5 s later still closed (no re-expand); the pill opens
  it again. The in-app arrow closes it with one tap, and it opens again. The crawl probe agrees (`HB` in w31f_26).
  1.2.50 of v149-150check never closed it.
- API 36 (w31h_36x, two passes): the same with the key and the arrow; the back gesture: #1 hides the keyboard, #2
  closes the search (also a slow gesture held mid-way, `shots/hs/gesture-2-2-held.jpg`); opens again. In run 1
  (w31k_36x) three „did not open“ lines were failed uiautomator dumps — the screenshots show it open.
- Minor (API 36 only): when the search is opened again after closing, the field is focused but the keyboard is
  sometimes not shown (8 of 20 re-openings, e.g. `w31h_36x/shots/hs/key-2-reopened.jpg`); the first opening
  always shows it; API 26 always shows it.

### 3. Back on Settings, single Back, predictive back — PASS

- Fast double system Back on Settings → Още: API 26 3/3 (key), API 36 6/6 (key, 3-button and gesture navigation),
  two back gestures one after the other 3/3; the double tap on the arrow 3/3 and 6/6 (`DBACK`, `shots/dback/`).
  A double tap on the Settings row opens one screen.
- A single Back: 14/14 checks on API 26 (key), 14/14 key + 14/14 gesture on API 36 — Settings, Contacts, Messages,
  Documents → Още; photo → album → albums → Още; catalogue book → catalogue; event → events; article → news;
  login → Моето; Search screen → Още; Каталог tab → Начало; Начало → leaves the app (`SB`, `shots/sb/`).
- Predictive back gesture on API 36 from a catalogue book page: 3/3 back to the catalogue (Каталог selected, list
  intact); mid-gesture the page shrinks and slides and the cover turns open as a book
  (`w31k_36x/shots/pb/*-1-held-40pct.jpg`, `frames/pb-1/f078–f080.jpg`, `sheets/pb/sheet-01.jpg`).

### 4. Catalogue chip row — PASS

- Font 1.0: „Най-подходящи ▾ / Филтри / Полица“ fit, the row does not scroll; end margin after „Полица“ 52 px =
  19.8 dp (API 36), 101 px = 38.5 dp (API 26).
- „Нови постъпления“: the label whole (no „…“), end margin 49 px = 18.7 dp (API 36, with ▾), 87 px = 33.1 dp
  (API 26, ▾ dropped by the fit rules). `w31k_*/shots/chips/crops/*-row.jpg`. (Run 1 lost the crops of three other
  sort orders to a file-name bug of the harness; „Заглавие (А–Я)“ also fits.)

### 5. Crash crawl and tablet — PASS

- See the table: 0 app crashes, 0 app ANRs, no system ANR dialog; the tablet rotation (17 screens × land / port /
  land) without a crash (one „Settings not found“ in the harness, the screen was skipped).


TEMPORARY final check on debug/w30-check of the 1.2.50 candidate 616e755e (wave31/integ) before the release, after
the check of 28b78c0a (emulator-results/v149-150check). Built as prodRelease (minified) x86_64 with a throwaway key,
package org.chyavorec.app, versionCode 2001000; pixel_6 1080x2400 at 420 dpi, Bulgarian. No app code is changed.

- `w31k_26` / `w31k_36x` — the fixes since 28b78c0a:
  - `FACTS` (K1) — the fact strip of book pages 136, 399560, the longest call numbers (399663 ЦБ/949.72.052.2/Б 26,
    399657, 399514, 399633, 399665) and 312 (German) at font 1.0 and 2.0: rows × columns from the dump, text lines per
    cell from the screenshot (a value broken over two lines = 3 bands), OCR of the language value; crops in
    `shots/facts/crops/` (`*-strip.png`, `*-lang.png`).
  - `CHIPS` (K4) — the catalogue control row at font 1.0: end margin after „Полица“ (node and drawn edge), whether the
    row scrolls, for the default order and every sort order („Нови постъпления“ …); crops in `shots/chips/crops/`.
  - `HS` (K2) — the Home search: system Back one press at a time (typed „12“ ×2, nothing typed ×1), the in-app
    „Назад“ arrow ×2, the back gesture on API 36 ×2 (one slow, held for a shot); after closing — no re-expand
    1.5 s later, and the pill opens it again (`shots/hs/`).
  - `DBACK` (K3) — Settings: two arrow taps at once ×3, two Back key presses in one input command ×3, double tap on
    the row; API 36 with 3-button and with gesture navigation, plus two back gestures one after the other ×3
    (`shots/dback/`). `SB` — a single Back (key; API 36 also the gesture) on Settings, Contacts, Messages,
    Documents, photo → album → albums → Още, a catalogue book, an event, an article, the login, the Search screen,
    the tabs (`shots/sb/`). `PB` (API 36) — predictive back gesture from a catalogue book page: a shot held at 40 %,
    a recording, the frames (`frames/pb-*`, `sheets/pb-*`, `shots/pb/`).
- `w31f_26` / `w31f_36x` — crash crawl (`part_w30f`: every tab and target, catalogue, book actions, events, gallery,
  contacts, documents, settings, messages, „Стани член“ without sending, scanner, searches).
- `w31h_26` / `w31h_36x` (run 2) — the `HS` section twice more, with the uiautomator dump retried (run 1 on API 36:
  a failed dump while the search was open read as „did not open“).
- `w31t_36x` — tablet 1600x2560 at 320 dpi: rotation on every main screen (`shots/tour/tablet-rot/`).

## Runs and parts

debug/w30-check (runs in runs.txt, latest 49237930209 @ 2c08b07). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, the rest scaled down; sheets/ = contact sheets. Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w31f_26 | COMPLETE; part=w31f_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w31f_36x | COMPLETE; part=w31f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w31h_26 | COMPLETE; part=w31h_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w31h_36x | COMPLETE; part=w31h_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w31k_26 | COMPLETE; part=w31k_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w31k_36x | COMPLETE; part=w31k_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w31t_36x | COMPLETE; part=w31t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest)
app.apk 4928170 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4086923 | 7988980
res | 421302 | 798540
resources.arsc | 342340 | 342340
assets/dexopt | 22506 | 22506
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5773 | 25560
META-INF | 847 | 1288
TOTAL (entries) | 4901682 | 9230158

## w31f_26

```
part w31f_26; APK: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 2108 ms
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.50)
CAP fn/tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
CAP fn/tab-home-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · Последни новини · СЪСТАВИ · · 14 ноември 2026 г.
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-news-2: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=25 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## HB-1250. The Home search and the system Back key (1.2.50, API 26)
HB 1250 typed '12': IME mInputShown=true; search open yes; text="12" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
HB 1250 after system Back #1: IME mInputShown=false; search open YES; tabs hidden; field [] focused focused="true"
HB 1250 after system Back #2: IME mInputShown=false; search open no; tabs visible; field [] focused focused="false"
HB 1250: FATAL(any process)=0 of the app=0 ANR=0
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.50)
CRAWL home page 0: 10 targets: Всички имена (6)|Изпрати честитка|Скрий поздрава|Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|
CRAWL home/0 'Всички имена (6)' @ 371 593 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. мъченици Тирс и Левкий" text="Честит имен ден на Снежана, Снежа, Снежка, Снежи и всичк; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Изпрати честитка' @ 839 508 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Честитка от Яворец" text="Картичката се създава на телефона и излиза от н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Скрий поздрава' @ 965 508 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Лента за търсене' @ 540 783 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 784 → app; back arrow yes; tabs hidden; content-desc="Деня на християнското семейство" text="СЪБИТИЕ  ·  20 ноември 2026 г." text="Деня на християнското семейство" text="На 21 ноември – Деня на християнското се; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 449 1295 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1896 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1917 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1917 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1896 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 12 targets: БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/1 'Всички' @ 969 1041 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1279 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., след 4 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1250 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 6 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Към каталога' @ 900 1581 → app; back arrow no; tabs visible; content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Сканирай" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Дъхът на спомените — том 3' @ 194 1904 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Гласът на реката' @ 536 1904 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Забравеният морето — том 3' @ 878 1904 → app; back arrow yes; tabs hidden; text="Забравеният морето — том 3" text="Анета Георгиева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/2 'Пътят на пътя' @ 194 1880 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Огънят на здрача' @ 536 1880 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на любовта' @ 878 1880 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 09.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/3 'Място 1' @ 230 1790 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 2' @ 636 1790 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 3' @ 962 1790 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 09.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 9 targets: Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|СЪБИТИЕ  ·  27 септември 2026 г.|
CRAWL home/4 'СЪБИТИЕ  ·  16 октомври 2026 г.' @ 540 1606 → app; back arrow yes; tabs hidden; content-desc="Световен ден на хляба! &#127838;&#129747;&#129366;" text="СЪБИТИЕ  ·  16 октомври 2026 г." text="Световен ден на хляба! &#127838;&#129747;&#129366;" text="Х; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'СЪБИТИЕ  ·  27 септември 2026 г.' @ 540 1891 → app; back arrow yes; tabs hidden; content-desc="С хоро и песен във Водица" text="СЪБИТИЕ  ·  26 септември 2026 г." text="С хоро и песен във Водица" text="През почивните дни фолклорна група „Явор“ към НЧ „; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 6 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|
CRAWL my/0 'Вход' @ 540 935 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1061 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 283 1408 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моите книги' @ 797 1408 → app; back arrow yes; tabs hidden; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Чит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 283 1792 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моето членство' @ 797 1792 → app; back arrow yes; tabs hidden; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 7 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|Известия|
CRAWL my/1 'Известия' @ 540 1880 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самия телефон — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на прил; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 0 targets: 
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Дари спомен' @ 540 323 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Документи и архив' @ 540 475 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Извези шевица' @ 540 745 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Старият вестник' @ 540 897 → app; back arrow yes; tabs hidden; text="Старият вестник" text="Юбилеен вестник · 1959" text="Двадесет статии от юбилейния вестник — докосни, за да прочетеш. След първото отваряне се четат и без връзка." t; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Коя от тези книги е написана от Нора Робъртс?" text="Очи с цвят на вода" text="Розата и ключът" text="Стъпки от огън" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; text="7200+" text="Тома в библиотеката" text="2" text="Активни групи" text="Нашата мисия" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1775 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.50 (2001000)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 0 targets: 
CRAWL more page 3: 0 targets: 
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 305 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 151 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 444 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 47 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.50)
## F2. Catalogue: Cyrillic search through the test IME, clear, no results, filter, every sort order, shelf
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
CAT all: 764 results
IME now: org.pc.helper/.Ime
CAT search 'вазов':  results; rows: Всичко|Заглавие|Автор|
CAT after the clear button: 764 results (all: 764)
CAT search 'щъркел':  results; text="щъркел" content-desc="Изчисти" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" text="Заглавие" text="Автор" 
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## C1. Catalogue: search, filter 'Само налични', sort, shelf view
search '12': 108 results
FILTERS sheet: content-desc="Манипулатор за преместване с плъзгане" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. Психология" text="Религия" text="Обществени науки" text="Природни науки" text="Приложни науки. Техника" text="Изкуство. Спорт" text="Език. Литература" text="География. История" text="Отдел" text="за възрастни" text="за д
FILTER 'Само налични': 108 → 108 results; chips: text="Филтри" 
SORT options: text="Най-подходящи  ✓" text="Заглавие (А–Я)" text="Автор (А–Я)" text="Година (нови първо)" text="Година (стари първо)" text="Нови постъпления" 
after sort by year: text="12" content-desc="Изчисти" content-desc="Подреждане: Година (нови първо)" text="Година (нови първо)" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" text="Заглавие" text="Автор" 
SORT options found: Най-подходящи|Заглавие (А–Я)|Автор (А–Я)|Година (нови първо)  ✓|Година (стари първо)|Нови постъпления|
SORT 'Най-подходящи': 108 results; top rows: Спомен за здрача|12 -те вятъра|Белият дома|
SORT 'Заглавие (А–Я)': 108 results; top rows: 12 -те вятъра|Белият дома|Белият здрача|
SORT 'Автор (А–Я)': 108 results; top rows: Гласът на детството|Дългият града|Дъхът на любовта|
SORT 'Година (нови първо)  ✓': 108 results; top rows: Дъхът на любовта|Огънят на здрача|Сянката на горите — том 1|
SORT 'Година (стари първо)': 108 results; top rows: Белият дома|Златният дома|Златният реката|
SORT 'Нови постъпления': 108 results; top rows: Огънят на здрача|Дъхът на любовта|Сянката на горите — том 1|
FILTERS (state after the checks above): продължаващо издание=false;патент/стандарт=false;нотно издание=false;Общ отдел=false;Философия. Психология=false;Религия=false;Обществени науки=false;Природни науки=false;Приложни науки. Техника=false;Изкуство. Спорт=false;Език. Литература=false;География. История=false;за възрастни=false;за деца=false;справочен=false;краеведски=false;български=false;английски=false;немски=false;френски=false;руск; content-desc="Манипулатор за преместване с плъзгане" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. Психология" text="Религия" text="Обществени науки" text="Природни науки" text="Приложни науки. Техника" text="Изкуство. Спорт" text="Език. Литература" text="География. История" text="Отдел" text="за възрастни" text="за деца" text="справочен" text="краеведски" text="Език" text="български" text="английски" text="немски" 
CAT after clearing the filters: 108 results; text="12" content-desc="Изчисти" content-desc="Подреждане: Нови постъпления" text="Нови постъпления" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" 
CAT query cleared: 764 results (all at the start: 764)
## C2. Catalogue: shelf view, the alphabet scrubber (tap / drag), grouped copies and a grouped book (1.2.50)
CAP fn/c-01-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAT list: 764 results; controls [ Подреждане: Нови постъпления , Филтри , Филтри , Полица , Изненадай ме , Изненадай ме ,]; grouped rows:  764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026 , 6 екземпляра · 5 на рафта  ·  2020 · книга · за деца ,
CAP fn/c-02-shelf: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-03-shelf-2: targets=46 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=23 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-04-back-to-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
SCRUBBER bounds [1001 682 1080 2053]; node: content-desc="Азбучен показалец"
CAP fn/c-05-scrubber: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
CAP fn/c-06-scrub-tap-M: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap М: top rows Мария Стюарт|Мехмед Завоевателя|Мечтатели|
SCRUB DRAG В → П (a 5 s swipe, the shot at ~3 s)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Палецът на инженера|Пансионът|Партньори|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
CAP fn/c-09b-scrub-tap-hash: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap # (the top letter): top rows "Ох..."|12 -те вятъра|6 дни в Ал Араф|
IME now: org.pc.helper/.Ime
CAP fn/c-10-grouped-search: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED 'Белият дома': 1 results; rows Белият дома|
CAP fn/c-11-grouped-book: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/c-12-grouped-book-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED book: copies lines  1 резултат  ·  7 екземпляра  ·  данни от InvLib към 09.12.2026 , 7 екземпляра · 5 на рафта  ·  1955 · книга · краеведски ,
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.50)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Отворено до 12:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 13 минути" content-desc="Назад" content
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Отворено до 12:00
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Отворено до 12:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише проме
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Отворено до 12:00
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Отворено до 12:00 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Отворено до 12:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 15 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" content-desc="Бели
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.50)
CAP fn/e-01-list: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 4 дни" text="след 6 дни" text="след 7 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=46 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=49 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-05-calendar-next: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-06-leaf: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.50)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Фолклорен състав при читалищ · Затвори · 3 / 9  ·  Фолклорен състав п · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="3 / 9  ·  Фолклорен състав при читалището"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.50)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=26 ellipsized=0 | Покажи читалището на картата · Отвори сайта на читалището · Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Яворец · Яворец · Злато и жито · Левски · Зелено и сребро · Шевица
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1667|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1865|FIELD [0888000000] focused=false y=2063|FIELD [test@] focused=true y=2261|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1197|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1395|FIELD [0888000000] focused=false y=1593|FIELD [test@] focused=true y=1791|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=390|FIELD [0888000000] focused=false y=588|FIELD [test@] focused=true y=786|FIELD [] focused=false y=1672|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=366|FIELD [0888000000] focused=false y=564|FIELD [test@] focused=true y=762|FIELD [] focused=false y=1540|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=423|FIELD [с. Яворец, ул. Тестова 1] focused=false y=621|FIELD [0888000000] focused=false y=819|FIELD [test@] focused=false y=1017|FIELD [Родител Тестов] focused=true y=1903|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов
JOIN dark: FIELD [Родител Тестов] focused=true y=828|FIELD [] focused=false y=1606|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1994][1038,2258]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.50)
CAP join2/s-01-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP join2/s-02-typed: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · 080442957X · ISBN или инвентарен номер · Отказ
SCAN manual field: [text="080442957X"]; texts text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (10 или 13 цифри под баркода) или инвентар
CAP join2/s-03-result: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Няма я в библиотеката · Не намерихме книга с ISBN 08 · Затвори · Търси в каталога
SCAN result for 080442957X: front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Няма я в библиотеката" text="Не намерихме книга с ISBN 080442957X в каталога." text="Затвори" text="Търси в каталога" 
    accepted as an ISBN: no invalid-code message
SCAN: FATAL(any process)=0 of the app=0 ANR=0
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 г. · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=34 ellipsized=0 | Последни новини · СЪБИТИЕ · · 20 ноември 2026 г. · Деня на християнското семейс · Сканирай · Читателска карта
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Ден на четенето 2026 – „Чете · БИБЛИОТЕКА  ·  25 ноември 20 · Ден на четенето 2026 – „Чете · Днес, 25 ноември 2026 г., На · В центъра на събитието бяха  · Срещата премина под знака на
SEARCH 'кога работи библиотеката': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с. Яворец отбеляза Деня на четенето с инициативата „Четем заедно – мъдростта на поколенията“, вдъхновена от посланията на кампанията #ReadForReal." text="В центъра на събитието бяха хората от третата възраст – пазители на житейски опит, спомени и мъдрост, които продължават да намират вдъхновение в света на книгите." text="Срещата пр
SEARCH 04-qa-library-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 461, 419, 495)|[Източник: Контакти] cx=296 (27% of W) bounds=(85, 657, 507, 710)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[СТРАНИЦИ] cx=210 (19% of W) bounds=(116, 465, 304, 499)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH result rows: rows 2, without text 0
CAP gsearch/09-results-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/10-qa-dark: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/11-collapsed-dark: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## SS. The Search screen (top bar of Още): „ва“ (many results) with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
CAP gsearch/ss-01-typed: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Всички · Книги · Новини · Събития · Страници · АВТОРИ
SEARCH SCREEN typed: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 387, 1080, 1539) → list bottom 1539 above the keyboard (not covered); lowest app text bottom 1539 «Димитър Василев» above the keyboard
CAP gsearch/ss-02-after-search-key: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Всички · Книги · Новини · Събития · Страници · АВТОРИ
SEARCH SCREEN after the Search key: IME mInputShown=false; keyboard top ; COVER: keyboard top unknown; list (0, 387, 1080, 2274); lowest app text bottom 2266 «налична  ·  1980 · книга · за възрастни»; editor action: 12-14 07:27:27.549 17231 17231 W PCIME   : editor action 3 ok=true field imeOptions=33554435
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH SCREEN: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w31f_26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w31f_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 72 screens analysed, 0 dumps failed; totals MISSING=10 DOUBLE=0 SAME-LABEL=6 SMALL(<48dp)=85
== MISSING: 9 distinct
   View@[1045,222][1080,348]  [2 screens: e-02-list-2, e-03-list-3]
   View@[0,608][1001,689]  [1 screens: c-09-scrub-tap-YA]
   View@[1045,390][1080,516]  [1 screens: e-01-list]
   View@[42,296][1038,359]  [1 screens: e-02-list-2]
   View@[42,1993][524,2274]  [1 screens: g-02-albums-scrolled]
   View@[556,1993][1038,2274]  [1 screens: g-02-albums-scrolled]
   View@[42,2050][777,2064]  [1 screens: 11-collapsed-dark]
   View@[809,2050][1080,2064]  [1 screens: 11-collapsed-dark]
   View@[42,2258][683,2274]  [1 screens: 63-dark-3]
== SMALL: 41 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [3 screens: b-10-off-shelf, e-02-list-2, e-03-list-3]
   ''  [3 screens: 11-collapsed-dark, 63-dark-3, e-02-list-2]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Библиотека'  [2 screens: e-02-list-2, e-03-list-3]
   'Народен обичай'  [2 screens: e-02-list-2, e-03-list-3]
   'Дъхът на спомените — том 3'  [2 screens: 01-home-collapsed, 02-expanded-empty]
   'Гласът на реката'  [2 screens: 01-home-collapsed, 02-expanded-empty]
   'Забравеният морето — том 3'  [2 screens: 01-home-collapsed, 02-expanded-empty]
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Тест Тестов Тестов'  [2 screens: 53-org, 62-dark-2]
contact sheets: 18 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 802 мс, последен 802 мс | Пълно показване: медиана 802 мс, последно 802 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 802 мс, последен 802 мс" text="Пълно показване: медиана 802 мс, последно 802 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5291']): 129 in 84 groups
       6  E/ResourceType: Style contains key with bad entry: #
       3  W/BasicSecureTextField: 	at ty#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at rj#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at bs#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at nf#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at iu#.c(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at iu#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at pw#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at pf#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at i#.f(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at iu#.e(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at iu#.f(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at g#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at bj#.I(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at rc#.n(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at qw#.j(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at sz#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at pc#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at qw#.B(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at m#.m(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at h#.V(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at ca#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at j#.c(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at fv#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at qk#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
contact sheets: 19 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5291']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=30 total=30
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w31f_36x

```
part w31f_36x; APK: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 6122 ms
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.50)
CAP fn/tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
CAP fn/tab-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 г. · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=17 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=26 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
## HB-1250. The Home search and the system Back key (1.2.50, API 36)
HB 1250 typed '12': IME mInputShown=false; search open yes; text="122" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
HB 1250 after system Back #1: IME mInputShown=false; search open no; tabs visible; field [] focused focused="false"
HB 1250: FATAL(any process)=0 of the app=0 ANR=0
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.50)
CRAWL home page 0: 10 targets: Всички имена (6)|Изпрати честитка|Скрий поздрава|Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|
CRAWL home/0 'Всички имена (6)' @ 373 658 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. мъченици Тирс и Левкий" text="Честит имен ден на Снежана, Снежа, Снежка, Снежи и всичк; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Изпрати честитка' @ 839 573 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Честитка от Яворец" text="Картичката се създава на телефона и излиза от н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Скрий поздрава' @ 965 573 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Лента за търсене' @ 540 848 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 849 → app; back arrow yes; tabs hidden; content-desc="Деня на християнското семейство" text="СЪБИТИЕ  ·  20 ноември 2026 г." text="Деня на християнското семейство" text="На 21 ноември – Деня на християнското се; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 449 1360 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1961 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1981 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1981 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1961 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 12 targets: БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/1 'Всички' @ 970 1124 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1362 → app; back arrow no; tabs visible; content-desc="Лента за търсене" text="14 декември 2026 г. · Св. мчци Тирс, Левкий, Филимон, Ариан и Калиник" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1333 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Към каталога' @ 902 1664 → app; back arrow no; tabs visible; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Дъхът на спомените — том 3' @ 194 1977 → app; back arrow no; tabs visible; text="14 декември 2026 г. · Св. мчци Тирс, Левкий, Филимон, Ариан и Калиник" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026 г." text="Ден на че; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Гласът на реката' @ 536 1977 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Забравеният морето — том 3' @ 878 1977 → app; back arrow no; tabs visible; content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Сканирай" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/2 'Пътят на пътя' @ 194 1949 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Огънят на здрача' @ 536 1949 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на любовта' @ 878 1949 → app; back arrow no; tabs visible; content-desc="Последни новини" text="20 години - Празник на райската ябълка в с. Хрищени" text="Сканирай" text="Читателска карта" text="Искам да прочета" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 10 targets: Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/3 'Място 1' @ 230 2068 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 2' @ 636 2068 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 3' @ 962 2068 → app; back arrow no; tabs visible; text="БИБЛИОТЕКА" text="Нови постъпления" text="Към каталога" text="Читалище · Отворено до 16:30 · библиотеката до 12:00" content-desc="Дъхът на спомените — том 3" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 8 targets: Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|
CRAWL home/4 'СЪБИТИЕ  ·  16 октомври 2026 г.' @ 540 2014 → app; back arrow yes; tabs hidden; content-desc="Световен ден на хляба! &#127838;&#129747;&#129366;" text="СЪБИТИЕ  ·  16 октомври 2026 г." text="Световен ден на хляба! &#127838;&#129747;&#129366;" text="Х; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 6 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|
CRAWL my/0 'Вход' @ 540 1000 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1126 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 283 1473 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моите книги' @ 797 1473 → app; back arrow yes; tabs hidden; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Чит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 283 1857 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моето членство' @ 797 1857 → app; back arrow yes; tabs hidden; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 7 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|Известия|
CRAWL my/1 'Известия' @ 540 1943 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самия телефон — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на прил; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 13 targets: Съобщения|Събития|Дейности|Контакти|За читалището|Стани член|Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|
CRAWL more/0 'Съобщения' @ 154 431 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 411 431 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 668 431 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 925 431 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 540 731 → app; back arrow yes; tabs hidden; text="Народно читалище · с. Яворец" text="„Васил Левски – 1922“ За нас" text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 883 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 1035 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1187 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1339 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1609 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|
CRAWL more/1 'Лента на времето' @ 540 1302 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1454 → app; back arrow no; tabs visible; text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1724 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1876 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 2028 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.50 (2001000)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/2 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.50 (2001000)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 370 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 150 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 440 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 52 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.50)
## F2. Catalogue: Cyrillic search through the test IME, clear, no results, filter, every sort order, shelf
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
CAT all: 764 results
IME now: org.pc.helper/.Ime
CAT search 'вазов':  results; rows: Всичко|Заглавие|Автор|
CAT after the clear button: 764 results (all: 764)
CAT search 'щъркел':  results; text="щъркел" content-desc="Изчисти" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" text="Заглавие" text="Автор" 
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## C1. Catalogue: search, filter 'Само налични', sort, shelf view
search '12': 108 results
FILTERS sheet: content-desc="Манипулатор за преместване с плъзгане" text="Филтри" text="Без филтри" text="Само налични" text="Вид документ" text="книга" text="видеодокумент" text="картографско издание" text="друго" text="електронен документ" text="графично издание" text="аудиодокумент" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. П
FILTER 'Само налични': 108 → 98 results; chips: text="Филтри" 
SORT options: text="Най-подходящи  ✓" text="Заглавие (А–Я)" text="Автор (А–Я)" text="Година (нови първо)" text="Година (стари първо)" text="Нови постъпления" 
after sort by year: text="12" content-desc="Изчисти" content-desc="Подреждане: Година (нови първо)" text="Година (нови първо)" content-desc="Филтри: 1 избран" text="Филтри" text="1" text="Полица" text="Всичко" text="Заглавие" 
SORT options found: Най-подходящи|Заглавие (А–Я)|Автор (А–Я)|Година (нови първо)  ✓|Година (стари първо)|Нови постъпления|
SORT 'Най-подходящи': 98 results; top rows: 12 -те вятъра|Белият дома|Белият здрача|
SORT 'Заглавие (А–Я)': 98 results; top rows: 12 -те вятъра|Белият дома|Белият здрача|
SORT 'Автор (А–Я)': 98 results; top rows: Гласът на детството|Дъхът на любовта|Гласът на мечтите — том 1|
SORT 'Година (нови първо)  ✓': 98 results; top rows: Дъхът на любовта|Огънят на здрача|Сянката на горите — том 1|
SORT 'Година (стари първо)': 98 results; top rows: Белият дома|Златният дома|Златният реката|
SORT 'Нови постъпления': 98 results; top rows: Огънят на здрача|Дъхът на любовта|Сянката на горите — том 1|
FILTERS (state after the checks above): ; 
CAT after clearing the filters: 108 results; text="12" content-desc="Изчисти" content-desc="Подреждане: Нови постъпления" text="Нови постъпления" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" 
CAT query cleared: 764 results (all at the start: 764)
## C2. Catalogue: shelf view, the alphabet scrubber (tap / drag), grouped copies and a grouped book (1.2.50)
CAP fn/c-01-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAT list: 764 results; controls [ Подреждане: Нови постъпления , Филтри , Филтри , Полица , Изненадай ме , Изненадай ме ,]; grouped rows:  764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026 , 6 екземпляра · 5 на рафта  ·  2020 · книга · за деца ,
CAP fn/c-02-shelf: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-03-shelf-2: targets=46 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=24 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-04-back-to-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
SCRUBBER bounds [1001 747 1080 2116]; node: content-desc="Азбучен показалец"
CAP fn/c-05-scrubber: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
CAP fn/c-06-scrub-tap-M: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap М: top rows Мария Стюарт|Мехмед Завоевателя|Мечтатели|
SCRUB DRAG В → П (motionevent, held at 1040,1523 for the shot)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Палецът на инженера|Пансионът|Партньори|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
CAP fn/c-09b-scrub-tap-hash: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap # (the top letter): top rows "Ох..."|12 -те вятъра|6 дни в Ал Араф|
IME now: org.pc.helper/.Ime
CAP fn/c-10-grouped-search: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED 'Белият дома': 1 results; rows Белият дома|
CAP fn/c-11-grouped-book: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/c-12-grouped-book-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED book: copies lines  1 резултат  ·  7 екземпляра  ·  данни от InvLib към 09.12.2026 , 7 екземпляра · 5 на рафта  ·  1955 · книга · краеведски ,
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.50)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Отворено до 12:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 18 минути" content-desc="Назад" content
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Отворено до 12:00
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Отворено до 12:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише проме
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Отворено до 12:00
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Отворено до 12:00 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Отворено до 12:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 20 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" content-desc="Бели
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.50)
CAP fn/e-01-list: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 4 дни" text="след 6 дни" text="след 7 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=50 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-05-calendar-next: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-06-leaf: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.50)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.50)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Тема · Както системата · Размер на текста · Стандартен · Палитра · Яворец
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1732|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1930|FIELD [0888000000] focused=false y=2128|FIELD [test@] focused=true y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1237|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1435|FIELD [0888000000] focused=false y=1633|FIELD [test@] focused=true y=1831|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=482|FIELD [0888000000] focused=false y=680|FIELD [test@] focused=true y=878|FIELD [] focused=false y=1764|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=305|FIELD [с. Яворец, ул. Тестова 1] focused=false y=503|FIELD [0888000000] focused=false y=701|FIELD [test@] focused=true y=899|FIELD [] focused=false y=1677|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=330|FIELD [0888000000] focused=false y=528|FIELD [test@] focused=false y=726|FIELD [Родител Тестов] focused=true y=1612|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
CAP join2/62-dark-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | test@ · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението
JOIN dark: FIELD [test@] focused=false y=296|FIELD [Родител Тестов] focused=true y=1040|FIELD [] focused=false y=1818|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2206][1038,2337]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.50)
CAP join2/s-01-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP join2/s-02-typed: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · 080442957X · ISBN или инвентарен номер · Отказ
SCAN manual field: [text="080442957X"]; texts text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (10 или 13 цифри под баркода) или инвентар
CAP join2/s-03-result: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Няма я в библиотеката · Не намерихме книга с ISBN 08 · Затвори · Търси в каталога
SCAN result for 080442957X: front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Няма я в библиотеката" text="Не намерихме книга с ISBN 080442957X в каталога." text="Затвори" text="Търси в каталога" 
    accepted as an ISBN: no invalid-code message
SCAN: FATAL(any process)=0 of the app=0 ANR=0
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · 14 декември 2026 г. · Св. мч · Последни новини · БИБЛИОТЕКА
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 71, 827, 137)
CAP gsearch/02-expanded-empty: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · 14 декември 2026 г. · Св. мч · Последни новини · СЪБИТИЕ
SEARCH expanded: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 71, 827, 137); IME mInputShown=false
CAP gsearch/03-qa-library: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer absent; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|
    texts: content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Какво търсиш?" text="Търсенето обхваща каталога, новините, събитията и страниците на читалището." 
SEARCH 04-qa-library-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=false
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Контакти] cx=293 (27% of W) bounds=(85, 722, 502, 775)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=false
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[СТРАНИЦИ] cx=208 (19% of W) bounds=(116, 530, 300, 564)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/10-qa-dark: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/11-collapsed-dark: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## SS. The Search screen (top bar of Още): „ва“ (many results) with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
CAP gsearch/ss-01-typed: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Всички · Книги · Новини · Събития · Страници · АВТОРИ
SEARCH SCREEN typed: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 452, 1080, 1539) → list bottom 1539 above the keyboard (not covered); lowest app text bottom 1467 «Покажи всички (20)» above the keyboard
CAP gsearch/ss-02-after-search-key: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Всички · Книги · Новини · Събития · Страници · АВТОРИ
SEARCH SCREEN after the Search key: IME mInputShown=false; keyboard top ; COVER: keyboard top unknown; list (0, 452, 1080, 2337); lowest app text bottom 2331 «налична  ·  1980 · книга · за възрастни»; editor action: 12-14 07:37:21.660 15278 15278 W PCIME   : editor action 3 ok=true field imeOptions=33554435
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH SCREEN: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w31f_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w31f_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 72 screens analysed, 0 dumps failed; totals MISSING=9 DOUBLE=0 SAME-LABEL=6 SMALL(<48dp)=63
== MISSING: 9 distinct
   View@[0,673][1001,752]  [1 screens: c-09-scrub-tap-YA]
   View@[42,2079][524,2337]  [1 screens: g-02-albums-scrolled]
   View@[556,2079][1038,2337]  [1 screens: g-02-albums-scrolled]
   View@[42,2115][777,2127]  [1 screens: 11-collapsed-dark]
   View@[809,2115][1080,2127]  [1 screens: 11-collapsed-dark]
   View@[0,1503][1080,1629]  [1 screens: ss-01-typed]
   View@[84,2331][996,2400]  [1 screens: 51-fields]
   View@[84,2303][538,2400]  [1 screens: 53-org]
   View@[559,2303][974,2400]  [1 screens: 53-org]
== SMALL: 28 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Всички'  [2 screens: e-02-list-2, e-03-list-3]
   'Библиотека'  [2 screens: e-02-list-2, e-03-list-3]
   'Народен обичай'  [2 screens: e-02-list-2, e-03-list-3]
   'Гласът на реката, Петър Георги'  [1 screens: c-02-shelf]
   'Забравеният морето — том 3, Ан'  [1 screens: c-02-shelf]
   'Черният изгрева, Веска Здравко'  [1 screens: c-02-shelf]
   'Черен лед, Ирса Сигурдардотир'  [1 screens: c-02-shelf]
   'Далечният войната, Стоян Русев'  [1 screens: c-02-shelf]
   'Забравеният пролетта, Даниела '  [1 screens: c-02-shelf]
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2719 мс, последен 2719 мс | Пълно показване: медиана 2719 мс, последно 2719 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2719 мс, последен 2719 мс" text="Пълно показване: медиана 2719 мс, последно 2719 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3802']): 827 in 151 groups
     199  W/Codec2Client: query -- param skipped: index = #.
     146  W/ColorUtils: expected specified color aspects (#:#:#:#)
      67  W/HWUI: Image decoding logging dropped!
      50  E/MediaCodec: Media Quality Service not found.
      50  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      50  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      22  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#a#
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      12  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      10  W/VRI[MainActivity]: Dropping event (no window focus):KeyEvent { action=ACTION_MULTIPLE, keyCode=KEYCODE_UNKNOWN, scanCode=#, chara
       5  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@dc#e
       3  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/BasicSecureTextField: 	at ty#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/InputMethodManager: Timeout waiting for IME to handle input event after # ms: com.google.android.inputmethod.latin/com.android.inp
       2  W/g.chyavorec.app: Missing inline cache for void rw#.u()
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at rj#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at bs#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at nf#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3802']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 109
   skipped-frames events=109 max=119 total=4482
== Davey: 369
   davey events=369 max=2948ms median=877ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w31h_26

```
part w31h_26; APK: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1605 ms
## K2. Home search and Back (1.2.50, API 26): system Back key; the in-app arrow; opening again
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
HS key-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-1 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-1 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-2 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-2 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 open (nothing typed): search OPEN; IME true; tabs hidden; field focused true
HS key-3 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-3 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-1 after the „Назад“ arrow #1 @ 95 149: search closed; IME false; tabs visible; field focused false
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-2 after the „Назад“ arrow #1 @ 95 149: search closed; IME false; tabs visible; field focused false
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS: FATAL(any process)=0 of the app=0 ANR=0
## K2b. The Home search and Back — a second pass
## K2. Home search and Back (1.2.50, API 26): system Back key; the in-app arrow; opening again
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
HS key-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-1 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-1 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-2 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-2 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 open (nothing typed): search OPEN; IME true; tabs hidden; field focused true
HS key-3 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-3 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-1 after the „Назад“ arrow #1 @ 95 149: search closed; IME false; tabs visible; field focused false
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-2 after the „Назад“ arrow #1 @ 95 149: search closed; IME false; tabs visible; field focused false
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS: FATAL(any process)=0 of the app=0 ANR=0
## K9. Summary lines
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w31h_26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w31h_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 543 мс, последен 543 мс | Пълно показване: медиана 543 мс, последно 543 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 543 мс, последен 543 мс" text="Пълно показване: медиана 543 мс, последно 543 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5167']): 5 in 5 groups
       1  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       1  E/ResourceType: Style contains key with bad entry: #
       1  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ee#-aa#-#c#-#c#e-#d#b#bdc#, generation=#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5167']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w31h_36x

```
part w31h_36x; APK: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4114 ms
## K2. Home search and Back (1.2.50, API 36): system Back key; the in-app arrow; the back gesture (predictive back); opening again
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
HS key-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-1 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-1 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-2 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-2 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-2 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS key-3 open (nothing typed): search OPEN; IME true; tabs hidden; field focused true
HS key-3 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-3 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-1 after the „Назад“ arrow #1 @ 95 214: search closed; IME false; tabs visible; field focused false
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-2 after the „Назад“ arrow #1 @ 95 214: search closed; IME false; tabs visible; field focused false
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
NAV off: overlays [[ ] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [x] com.android.internal.systemui.navbar.gestural ]; navigation_mode 2; bar [frame=[0,2337][1080,2400]]
HS gesture-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS gesture-1 after back gesture #1: search OPEN; IME false; tabs hidden; field focused true
HS gesture-1 after back gesture #2: search closed; IME false; tabs visible; field focused false
HS gesture-1 RESULT: closed by back gesture #2
HS gesture-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS gesture-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS gesture-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS gesture-2 after back gesture #1: search OPEN; IME false; tabs hidden; field focused true
HS gesture-2 after back gesture #2 (slow, held for a shot): search closed; IME false; tabs visible; field focused false
HS gesture-2 RESULT: closed by back gesture #2
HS gesture-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS gesture-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS: FATAL(any process)=0 of the app=0 ANR=0
## K2b. The Home search and Back — a second pass
## K2. Home search and Back (1.2.50, API 36): system Back key; the in-app arrow; the back gesture (predictive back); opening again
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
HS key-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-1 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-1 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS key-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-2 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-2 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-2 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS key-3 open (nothing typed): search OPEN; IME true; tabs hidden; field focused true
HS key-3 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-3 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-3 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-1 after the „Назад“ arrow #1 @ 95 214: search closed; IME false; tabs visible; field focused false
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-2 after the „Назад“ arrow #1 @ 95 214: search closed; IME false; tabs visible; field focused false
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
NAV off: overlays [[ ] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [x] com.android.internal.systemui.navbar.gestural ]; navigation_mode 2; bar [frame=[0,2337][1080,2400]]
HS gesture-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS gesture-1 after back gesture #1: search OPEN; IME false; tabs hidden; field focused true
HS gesture-1 after back gesture #2: search closed; IME false; tabs visible; field focused false
HS gesture-1 RESULT: closed by back gesture #2
HS gesture-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS gesture-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS gesture-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS gesture-2 after back gesture #1: search OPEN; IME false; tabs hidden; field focused true
HS gesture-2 after back gesture #2 (slow, held for a shot): search closed; IME false; tabs visible; field focused false
HS gesture-2 RESULT: closed by back gesture #2
HS gesture-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS gesture-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS: FATAL(any process)=0 of the app=0 ANR=0
## K9. Summary lines
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS gesture-1 RESULT: closed by back gesture #2
HS gesture-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS gesture-2 RESULT: closed by back gesture #2
HS gesture-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS gesture-1 RESULT: closed by back gesture #2
HS gesture-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS gesture-2 RESULT: closed by back gesture #2
HS gesture-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w31h_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w31h_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1992 мс, последен 1992 мс | Пълно показване: медиана 1992 мс, последно 1992 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1992 мс, последен 1992 мс" text="Пълно показване: медиана 1992 мс, последно 1992 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4508']): 306 in 92 groups
      55  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      32  W/Codec2Client: query -- param skipped: index = #.
      23  W/ColorUtils: expected specified color aspects (#:#:#:#)
      21  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      12  E/ImeBackDispatcher: Ime callback not found. Ignoring unregisterReceivedCallback. callbackId: #
      10  W/HWUI: Image decoding logging dropped!
       8  E/MediaCodec: Media Quality Service not found.
       8  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       8  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       8  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       8  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#cc#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#f#
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@df#d#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@bf#e#bd
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#f#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@a#f#c#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#afb#d
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@d#c#
       2  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#e#b#f#
       2  W/FrameTracker: Missed App frame:JANK_APPLICATION, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#d#b#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@b#fa#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#f#f#a
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#ccf#
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4508']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 18
   skipped-frames events=18 max=73 total=694
== Davey: 69
   davey events=69 max=1840ms median=848ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w31k_26

```
part w31k_26; APK: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1660 ms
K: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0
## K1-font100. Book fact strip (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0): 136 399560 399663 399657 399514 399633 399665 312
FACTS-BOOK font100 inv 136: text="Белият детството" text="Симеон Колев" text="Не е на рафта" 
FACTS font100-136: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,856][296,1017] w=243 lines=3 ink-w=182 | Сигнатура [296,856][539,1017] w=243 lines=2 ink-w=194 | Раздел [539,856][783,1017] w=244 lines=2 ink-w=146 | Език [783,856][1027,1017] w=244 lines=4 ink-w=106
    OCR of the language value: [aN]
FACTS-BOOK font100 inv 399560: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" 
FACTS font100-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,769][540,930] w=487 lines=3 ink-w=136 | Сигнатура [540,769][1027,930] w=487 lines=3 ink-w=371 | Раздел [53,930][540,1091] w=487 lines=2 ink-w=300 | Език [540,930][1027,1091] w=487 lines=3 ink-w=230
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399663: text="Моите спомени от Балканските войни" text="Барбар, Отон" text="Налична" 
FACTS font100-399663: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,856][540,1017] w=487 lines=3 ink-w=136 | Сигнатура [540,856][1027,1017] w=487 lines=3 ink-w=451 | Раздел [53,1017][540,1178] w=487 lines=2 ink-w=300 | Език [540,1017][1027,1178] w=487 lines=3 ink-w=230
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399657: text="Последната крепост" text="Карагеоргиев, Владислав" text="Налична" 
FACTS font100-399657: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,859][540,1020] w=487 lines=3 ink-w=136 | Сигнатура [540,859][1027,1020] w=487 lines=3 ink-w=444 | Раздел [53,1020][540,1181] w=487 lines=2 ink-w=300 | Език [540,1020][1027,1181] w=487 lines=3 ink-w=230
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399514: text="Квантово лечение" text="Щаден, Сиранус Свен фон" text="Налична" 
FACTS font100-399514: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,772][540,933] w=487 lines=3 ink-w=136 | Сигнатура [540,772][1027,933] w=487 lines=3 ink-w=432 | Раздел [53,933][540,1094] w=487 lines=2 ink-w=300 | Език [540,933][1027,1094] w=487 lines=3 ink-w=230
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399633: text="Приключенията на Хъкълбери Фин" text="Твен, Марк" text="Налична" 
FACTS font100-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,856][540,1017] w=487 lines=3 ink-w=136 | Сигнатура [540,856][1027,1017] w=487 lines=3 ink-w=418 | Раздел [53,1017][540,1178] w=487 lines=2 ink-w=300 | Език [540,1017][1027,1178] w=487 lines=3 ink-w=230
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399665: text="Спомени" text="Пешев, Димитър" text="Налична" 
FACTS font100-399665: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,769][540,930] w=487 lines=3 ink-w=136 | Сигнатура [540,769][1027,930] w=487 lines=3 ink-w=443 | Раздел [53,930][540,1091] w=487 lines=2 ink-w=300 | Език [540,930][1027,1091] w=487 lines=3 ink-w=230
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 312: text="Белият дома" text="Николай Симеонов" text="Налична" 
FACTS font100-312: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,769][296,930] w=243 lines=3 ink-w=182 | Сигнатура [296,769][539,930] w=243 lines=2 ink-w=194 | Раздел [539,769][783,930] w=244 lines=2 ink-w=144 | Език [783,769][1027,930] w=244 lines=4 ink-w=164
    OCR of the language value: [aN]
FACTS font100: FATAL(any process)=0 of the app=0 ANR=0
## K4. Catalogue chip row at font 1.0: „Най-подходящи ▾ / Филтри / Полица“, then each sort order
CHIPS 01-default: row scrollable=no (754, 408, 979, 534); „Полица“ chip right 979 → end margin 101 px (38.5 dp) by the node, drawn edge at x=978 → 101 px (38.5 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 429, 480, 513) chip(42, 408, 480, 534) | filters: 'Филтри' node(496, 429, 738, 513) chip(496, 408, 738, 534) | shelf: 'Полица' node(796, 449, 937, 493) chip(754, 408, 979, 534)
CHIPS sort „Нови постъпления“: content-desc [content-desc="Подреждане: Нови постъпления"]
CHIPS sort-Нови_постъпления: row scrollable=no (768, 408, 993, 534); „Полица“ chip right 993 → end margin 87 px (33.1 dp) by the node, drawn edge at x=992 → 87 px (33.1 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Нови постъпления' node(42, 429, 494, 513) chip(42, 408, 494, 534) | filters: 'Филтри' node(510, 429, 752, 513) chip(510, 408, 752, 534) | shelf: 'Полица' node(810, 449, 951, 493) chip(768, 408, 993, 534)
CHIPS sort „Година (стари първо)“: content-desc [content-desc="Подреждане: Година (стари първо)"]
Traceback (most recent call last):
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 219, in <module>
    {'facts': facts, 'chips': chips, 'ocr': ocr, 'screen': screen}[cmd](*a)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 165, in chips
    im = Image.open(png).convert('RGB')
         ~~~~~~~~~~^^^^^
  File "/usr/lib/python3/dist-packages/PIL/Image.py", line 3518, in open
    fp = builtins.open(filename, "rb")
FileNotFoundError: [Errno 2] No such file or directory: 'out/w31k_26/shots/chips/sort-\udcd0_одина_ста\udcd1_и_пъ\udcd1_во_.png'
CHIPS sort „Година (нови първо)“: content-desc [content-desc="Подреждане: Година (нови първо)"]
Traceback (most recent call last):
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 219, in <module>
    {'facts': facts, 'chips': chips, 'ocr': ocr, 'screen': screen}[cmd](*a)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 165, in chips
    im = Image.open(png).convert('RGB')
         ~~~~~~~~~~^^^^^
  File "/usr/lib/python3/dist-packages/PIL/Image.py", line 3518, in open
    fp = builtins.open(filename, "rb")
FileNotFoundError: [Errno 2] No such file or directory: 'out/w31k_26/shots/chips/sort-\udcd0_одина_нови_пъ\udcd1_во_.png'
CHIPS sort „Заглавие (А–Я)“: content-desc [content-desc="Подреждане: Заглавие (А–Я)"]
CHIPS sort-Заглавие_А_Я_: row scrollable=no (789, 408, 1014, 534); „Полица“ chip right 1014 → end margin 66 px (25.1 dp) by the node, drawn edge at x=1013 → 66 px (25.1 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Заглавие (А–Я)' node(42, 429, 458, 513) chip(42, 408, 458, 534) | filters: 'Филтри' node(479, 429, 768, 513) chip(479, 408, 768, 534) | shelf: 'Полица' node(831, 449, 972, 493) chip(789, 408, 1014, 534)
CHIPS sort „Автор (А–Я)“: content-desc [content-desc="Подреждане: Автор (А–Я)"]
Traceback (most recent call last):
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 219, in <module>
    {'facts': facts, 'chips': chips, 'ocr': ocr, 'screen': screen}[cmd](*a)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 165, in chips
    im = Image.open(png).convert('RGB')
         ~~~~~~~~~~^^^^^
  File "/usr/lib/python3/dist-packages/PIL/Image.py", line 3518, in open
    fp = builtins.open(filename, "rb")
FileNotFoundError: [Errno 2] No such file or directory: 'out/w31k_26/shots/chips/sort-Авто\udcd1_А_Я_.png'
CHIPS sort „Най-подходящи“: content-desc [content-desc="Подреждане: Най-подходящи"]
CHIPS sort-Най-подходящи: row scrollable=no (754, 408, 979, 534); „Полица“ chip right 979 → end margin 101 px (38.5 dp) by the node, drawn edge at x=978 → 101 px (38.5 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 429, 480, 513) chip(42, 408, 480, 534) | filters: 'Филтри' node(496, 429, 738, 513) chip(496, 408, 738, 534) | shelf: 'Полица' node(796, 449, 937, 493) chip(754, 408, 979, 534)
CHIPS: FATAL(any process)=0 of the app=0 ANR=0
## K2. Home search and Back (1.2.50, API 26): system Back key; the in-app arrow; opening again
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
HS key-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-1 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-1 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS key-2 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-2 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 open (nothing typed): search OPEN; IME true; tabs hidden; field focused true
HS key-3 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-3 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-1 after the „Назад“ arrow #1 @ 95 149: search closed; IME false; tabs visible; field focused false
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-2 after the „Назад“ arrow #1 @ 95 149: search closed; IME false; tabs visible; field focused false
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS: FATAL(any process)=0 of the app=0 ANR=0
## K3. Fast double Back on Settings (expected: Още), 1.2.50, API 26
## D-150f. Double „Назад“ on Settings (expected: Още): the top-bar arrow (the guarded action) and the system Back key; double tap on the Settings row
DBACK-ARROW 150f #1: two taps on „Назад“ @ 74 147 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f #2: two taps on „Назад“ @ 74 147 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f #3: two taps on „Назад“ @ 74 147 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #1: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #2: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #3: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DTAP 150f: after a double tap on „Настройки“: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" 
DTAP 150f: after ONE „Назад“: on the tab [Още] — one screen
DBACK totals: arrow OK 3 / 3; key OK 3 / 3; gesture OK 0 / 0
DBACK: FATAL(any process)=0 of the app=0 ANR=0
## K3-key. A single system Back (key) on every kind of screen (1.2.50, API 26)
SB key settings: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['ИЗГЛЕД', 'Тема', 'Както системата', 'Размер на текста', 'Стандартен'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Дари спомен', 'Стари снимки за фотоархива', 'Документи и архив', 'Устав, отчети, юбилейният вестник', 'ЗАНИМАНИЯ']
SB key contacts: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'Обади се', 'Имейл', 'Карта', 'Сайт'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key messages: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Няма съобщения от читалището', 'Някои съобщения са само за членове. Въведи читателскат | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key documents: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Документи', 'Исторически публикации', 'Декларации · 14.05.2026 · 1,8\xa0МБ', 'Декларац | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key photo: OK (expected: the album (photo viewer closed)) | before: tab [none selected] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[1 / 9] texts=['1 / 9'] | after: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба']
SB key album: OK (expected: the album list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба'] | after: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', '4 снимки']
SB key gallery: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', ' | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key catalog-book: OK (expected: the catalogue list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['"Ох..."', 'Джиан, Филип', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за възрастни' | after: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026']
SB key event-leaf: OK (expected: the events list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Коледа — Дядо Коледа пристига', '18–23 декември 2026', 'НЧ „Васил Левски – 1922“, пл.  | after: tab [Новини] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Новини', 'Календар', 'Всички', 'Библиотека', 'Народен обичай']
SB key article: OK (expected: the news list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['СЪБИТИЕ  ·  20 ноември 2026 г.', 'Деня на християнското семейство', 'На 21 ноември – Д | after: tab [Новини] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Новини', 'Календар', 'Търси в новините', 'Всички', 'Запазени']
SB key login: OK (expected: Моето) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход за читатели', 'Читателски номер', 'ПИН (от библиот | after: tab [Моето] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход', 'Добави читателска карта', 'БИБЛИОТЕКА', 'Читателска карта']
SB key search-screen: the first Back with the keyboard up → tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници']
SB key search-screen: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key tab-catalog: OK (expected: Начало (the start tab)) | before: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 е | after: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Честит имен ден на Снежана, Снежа, Снежка, Снежи и всички, които празнуват!', 'Всич
SB key tab-home: OK (expected: the app leaves the screen (launcher)) | before: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Честит имен ден на Снеж | after: tab [none selected] front OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['14 декември', 'ПОНЕДЕЛНИК, 2026 Г.', 'Maps', 'Т
SB key TOTAL: 14 checks so far, 0 FAIL; FATAL(any process)=0 of the app=0 ANR=0
## K1-font200. Book fact strip (1080x2400 px, density 420, font_scale 2.0, night no, app locale , rotation 0): 136 399560 399663 399657 399514 399633 399665 312
FACTS-BOOK font200 inv 136: text="Белият детството" text="Симеон Колев" text="Не е на рафта" 
FACTS font200-136: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1231][540,1467] w=487 lines=3 ink-w=276 | Сигнатура [540,1231][1027,1467] w=487 lines=3 ink-w=395 | Раздел [53,1467][540,1703] w=487 lines=3 ink-w=254 | Език [540,1467][1027,1703] w=487 lines=3 ink-w=367
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399560: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" 
FACTS font200-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1283][540,1620] w=487 lines=3 ink-w=276 | Сигнатура [540,1283][1027,1620] w=487 lines=4 ink-w=429 | Раздел [53,1620][540,1856] w=487 lines=3 ink-w=254 | Език [540,1620][1027,1856] w=487 lines=3 ink-w=367
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399663: text="Моите спомени от Балканските войни" text="Барбар, Отон" text="Налична" 
FACTS font200-399663: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1125][1027,1361] w=974 lines=3 ink-w=957 | Сигнатура [53,1361][1027,1597] w=974 lines=2 ink-w=775 | Раздел [53,1597][1027,1833] w=974 lines=2 ink-w=254 | Език [53,1833][1027,2069] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399657: text="Карагеоргиев, Владислав" text="Налична" text="Наличност към 09.12.2026" 
FACTS font200-399657: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,969][1027,1205] w=974 lines=3 ink-w=957 | Сигнатура [53,1205][1027,1441] w=974 lines=2 ink-w=782 | Раздел [53,1441][1027,1677] w=974 lines=2 ink-w=254 | Език [53,1677][1027,1913] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399514: text="Щаден, Сиранус Свен фон" text="Налична" text="Наличност към 09.12.2026" 
FACTS font200-399514: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1047][1027,1283] w=974 lines=3 ink-w=957 | Сигнатура [53,1283][1027,1519] w=974 lines=2 ink-w=694 | Раздел [53,1519][1027,1755] w=974 lines=2 ink-w=273 | Език [53,1755][1027,1991] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399633: text="Приключенията на Хъкълбери Фин" text="Твен, Марк" text="Налична" 
FACTS font200-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1547][540,1856] w=487 lines=3 ink-w=276 | Сигнатура [540,1547][1027,1856] w=487 lines=4 ink-w=419 | Раздел [53,1856][540,2092] w=487 lines=3 ink-w=301 | Език [540,1856][1027,2092] w=487 lines=3 ink-w=367
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399665: text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" 
FACTS font200-399665: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,826][1027,1062] w=974 lines=3 ink-w=957 | Сигнатура [53,1062][1027,1298] w=974 lines=2 ink-w=730 | Раздел [53,1298][1027,1534] w=974 lines=2 ink-w=254 | Език [53,1534][1027,1770] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 312: text="Белият дома" text="Николай Симеонов" text="Налична" 
FACTS font200-312: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1283][540,1519] w=487 lines=3 ink-w=276 | Сигнатура [540,1283][1027,1519] w=487 lines=3 ink-w=395 | Раздел [53,1519][540,1755] w=487 lines=3 ink-w=254 | Език [540,1519][1027,1755] w=487 lines=3 ink-w=261
    OCR of the language value: [немски]
FACTS font200: FATAL(any process)=0 of the app=0 ANR=0
## K9. Summary lines
FACTS font100-136: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,856][296,1017] w=243 lines=3 ink-w=182 | Сигнатура [296,856][539,1017] w=243 lines=2 ink-w=194 | Раздел [539,856][783,1017] w=244 lines
FACTS font100-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,769][540,930] w=487 lines=3 ink-w=136 | Сигнатура [540,769][1027,930] w=487 lines=3 ink-w=371 | Раздел [53,930][540,1091] w=487
FACTS font100-399663: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,856][540,1017] w=487 lines=3 ink-w=136 | Сигнатура [540,856][1027,1017] w=487 lines=3 ink-w=451 | Раздел [53,1017][540,1178] w=
FACTS font100-399657: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,859][540,1020] w=487 lines=3 ink-w=136 | Сигнатура [540,859][1027,1020] w=487 lines=3 ink-w=444 | Раздел [53,1020][540,1181] w=
FACTS font100-399514: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,772][540,933] w=487 lines=3 ink-w=136 | Сигнатура [540,772][1027,933] w=487 lines=3 ink-w=432 | Раздел [53,933][540,1094] w=487
FACTS font100-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,856][540,1017] w=487 lines=3 ink-w=136 | Сигнатура [540,856][1027,1017] w=487 lines=3 ink-w=418 | Раздел [53,1017][540,1178] w=
FACTS font100-399665: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,769][540,930] w=487 lines=3 ink-w=136 | Сигнатура [540,769][1027,930] w=487 lines=3 ink-w=443 | Раздел [53,930][540,1091] w=487
FACTS font100-312: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,769][296,930] w=243 lines=3 ink-w=182 | Сигнатура [296,769][539,930] w=243 lines=2 ink-w=194 | Раздел [539,769][783,930] w=244 lines=2 
FACTS font100: FATAL(any process)=0 of the app=0 ANR=0
CHIPS 01-default: row scrollable=no (754, 408, 979, 534); „Полица“ chip right 979 → end margin 101 px (38.5 dp) by the node, drawn edge at x=978 → 101 px (38.5 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 429, 480, 513) chip(42, 4
CHIPS sort „Нови постъпления“: content-desc [content-desc="Подреждане: Нови постъпления"]
CHIPS sort-Нови_постъпления: row scrollable=no (768, 408, 993, 534); „Полица“ chip right 993 → end margin 87 px (33.1 dp) by the node, drawn edge at x=992 → 87 px (33.1 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Нови постъпления' node(42, 429, 494, 513
CHIPS sort „Година (стари първо)“: content-desc [content-desc="Подреждане: Година (стари първо)"]
CHIPS sort „Година (нови първо)“: content-desc [content-desc="Подреждане: Година (нови първо)"]
CHIPS sort „Заглавие (А–Я)“: content-desc [content-desc="Подреждане: Заглавие (А–Я)"]
CHIPS sort-Заглавие_А_Я_: row scrollable=no (789, 408, 1014, 534); „Полица“ chip right 1014 → end margin 66 px (25.1 dp) by the node, drawn edge at x=1013 → 66 px (25.1 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Заглавие (А–Я)' node(42, 429, 458, 513) 
CHIPS sort „Автор (А–Я)“: content-desc [content-desc="Подреждане: Автор (А–Я)"]
CHIPS sort „Най-подходящи“: content-desc [content-desc="Подреждане: Най-подходящи"]
CHIPS sort-Най-подходящи: row scrollable=no (754, 408, 979, 534); „Полица“ chip right 979 → end margin 101 px (38.5 dp) by the node, drawn edge at x=978 → 101 px (38.5 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 429, 480, 513) ch
HS key-1 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
DBACK-ARROW 150f #1: two taps on „Назад“ @ 74 147 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f #2: two taps on „Назад“ @ 74 147 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f #3: two taps on „Назад“ @ 74 147 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #1: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #2: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #3: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK totals: arrow OK 3 / 3; key OK 3 / 3; gesture OK 0 / 0
SB key settings: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['ИЗГЛЕД', 'Тема', 'Както системата', 'Размер на текста', 'Стандартен'] | after: tab [Още] front app I
SB key contacts: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'Обади се', 'Имейл', 'Карта', 'Сайт'] | after: tab [Още] front app IME fa
SB key messages: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Няма съобщения от читалището', 'Някои съобщения са само за членове. Въведи читателскат | after: tab 
SB key documents: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Документи', 'Исторически публикации', 'Декларации · 14.05.2026 · 1,8\xa0МБ', 'Декларац | after: tab
SB key photo: OK (expected: the album (photo viewer closed)) | before: tab [none selected] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[1 / 9] texts=['1 / 9'] | after: tab [none selected] front app IME false back-arrow=yes
SB key album: OK (expected: the album list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба'] | after: tab [none selected] fr
SB key gallery: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', ' | after: tab [
SB key catalog-book: OK (expected: the catalogue list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['"Ох..."', 'Джиан, Филип', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за възра
SB key event-leaf: OK (expected: the events list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Коледа — Дядо Коледа пристига', '18–23 декември 2026', 'НЧ „Васил Левски – 19
SB key article: OK (expected: the news list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['СЪБИТИЕ  ·  20 ноември 2026 г.', 'Деня на християнското семейство', 'На 21 ноември
SB key login: OK (expected: Моето) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход за читатели', 'Читателски номер', 'ПИН (от библиот | after: tab [
SB key search-screen: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници'] | after: tab [Още] front app IME false back-
SB key tab-catalog: OK (expected: Начало (the start tab)) | before: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·
SB key tab-home: OK (expected: the app leaves the screen (launcher)) | before: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Чест
SB key TOTAL: 14 checks so far, 0 FAIL; FATAL(any process)=0 of the app=0 ANR=0
FACTS font200-136: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1231][540,1467] w=487 lines=3 ink-w=276 | Сигнатура [540,1231][1027,1467] w=487 lines=3 ink-w=395 | Раздел [53,1467][540,1703] w=4
FACTS font200-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1283][540,1620] w=487 lines=3 ink-w=276 | Сигнатура [540,1283][1027,1620] w=487 lines=4 ink-w=429 | Раздел [53,1620][540,1856] 
FACTS font200-399663: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1125][1027,1361] w=974 lines=3 ink-w=957 | Сигнатура [53,1361][1027,1597] w=974 lines=2 ink-w=775 | Раздел [53,1597][1027,1
FACTS font200-399657: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,969][1027,1205] w=974 lines=3 ink-w=957 | Сигнатура [53,1205][1027,1441] w=974 lines=2 ink-w=782 | Раздел [53,1441][1027,16
FACTS font200-399514: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1047][1027,1283] w=974 lines=3 ink-w=957 | Сигнатура [53,1283][1027,1519] w=974 lines=2 ink-w=694 | Раздел [53,1519][1027,1
FACTS font200-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1547][540,1856] w=487 lines=3 ink-w=276 | Сигнатура [540,1547][1027,1856] w=487 lines=4 ink-w=419 | Раздел [53,1856][540,2092] 
FACTS font200-399665: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,826][1027,1062] w=974 lines=3 ink-w=957 | Сигнатура [53,1062][1027,1298] w=974 lines=2 ink-w=730 | Раздел [53,1298][1027,15
FACTS font200-312: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1283][540,1519] w=487 lines=3 ink-w=276 | Сигнатура [540,1283][1027,1519] w=487 lines=3 ink-w=395 | Раздел [53,1519][540,1755] w=4
FACTS font200: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w31k_26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w31k_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 15 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: няма | Студен старт · 3 | Първи кадър: медиана 1046 мс, последен 1066 мс | Пълно показване: медиана 1233 мс, последно 1410 мс | Топъл старт · 1 | Първи кадър: медиана 321 мс, последен 321 мс | Пълно показване: медиана 579 мс, по
DIAG SCREEN (scrolled): text="Версия 1.2.50 (2001000)" text="Профил: няма" text="Студен старт · 3" text="Първи кадър: медиана 1046 мс, последен 1066 мс" text="Пълно показване: медиана 1233 мс, последно 1410 мс" text="Топъл старт · 1" text="Първи кадър: медиана 321 мс, последен 321 мс" text="Пълно показване: медиана 579 мс, последно 579 мс" text="Насечени кадри по екрани" text="news: 72,7 % от 55 кадъра · най-бавен 193 мс" text="CPU време на кадъра (без видеокартата): средно 189 мс, най-бавен 406 мс" text="documents: 67,7 % от 31 кадъра · най-бавен 218 мс" text="CPU време на кадъра (без видеокартата): средно 167 мс, най-бавен 419 мс" text="home: 63,4 % от 584 кадъра · най-бавен 660 мс" text="CPU време на кадъра (без
APP W/E lines (pids ['5248', '13899', '14668']): 95 in 79 groups
       7  E/ResourceType: Style contains key with bad entry: #
       3  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  E/eglCodecCommon: glUtilsParamSize: unknow param #
       2  W/BasicSecureTextField: 	at bs#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at ty#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       2  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bae#-b#a-#e#d-#fab-e#d#d#aa#, generation=#)
       1  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       1  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       1  W/BasicSecureTextField: 	at rj#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at rj#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at nf#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at iu#.c(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at iu#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at pw#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at pf#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at i#.f(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at iu#.e(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at iu#.f(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at g#.invoke(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at bj#.I(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at rc#.n(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at qw#.j(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at sz#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       1  W/BasicSecureTextField: 	at pc#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
contact sheets: 16 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5248', '13899', '14668']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=39 total=110
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'SIGNAL': 1} → crashes.txt
```

## w31k_36x

```
part w31k_36x; APK: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 6625 ms
K: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## K1-font100. Book fact strip (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0): 136 399560 399663 399657 399514 399633 399665 312
FACTS-BOOK font100 inv 136: text="Белият детството" text="Симеон Колев" text="Не е на рафта" 
FACTS font100-136: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,921][296,1082] w=243 lines=3 ink-w=182 | Сигнатура [296,921][539,1082] w=243 lines=2 ink-w=192 | Раздел [539,921][783,1082] w=244 lines=2 ink-w=145 | Език [783,921][1027,1082] w=244 lines=4 ink-w=105
    OCR of the language value: [aN]
FACTS-BOOK font100 inv 399560: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" 
FACTS font100-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,834][540,995] w=487 lines=3 ink-w=135 | Сигнатура [540,834][1027,995] w=487 lines=3 ink-w=370 | Раздел [53,995][540,1156] w=487 lines=2 ink-w=299 | Език [540,995][1027,1156] w=487 lines=3 ink-w=229
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399663: text="Моите спомени от Балканските войни" text="Барбар, Отон" text="Налична" 
FACTS font100-399663: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,921][540,1082] w=487 lines=3 ink-w=135 | Сигнатура [540,921][1027,1082] w=487 lines=3 ink-w=449 | Раздел [53,1082][540,1243] w=487 lines=2 ink-w=299 | Език [540,1082][1027,1243] w=487 lines=3 ink-w=229
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399657: text="Последната крепост" text="Карагеоргиев, Владислав" text="Налична" 
FACTS font100-399657: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,924][540,1085] w=487 lines=3 ink-w=135 | Сигнатура [540,924][1027,1085] w=487 lines=3 ink-w=442 | Раздел [53,1085][540,1246] w=487 lines=2 ink-w=299 | Език [540,1085][1027,1246] w=487 lines=3 ink-w=229
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399514: text="Квантово лечение" text="Щаден, Сиранус Свен фон" text="Налична" 
FACTS font100-399514: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,837][540,998] w=487 lines=3 ink-w=135 | Сигнатура [540,837][1027,998] w=487 lines=3 ink-w=431 | Раздел [53,998][540,1159] w=487 lines=2 ink-w=299 | Език [540,998][1027,1159] w=487 lines=3 ink-w=229
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399633: text="Приключенията на Хъкълбери Фин" text="Твен, Марк" text="Налична" 
FACTS font100-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,921][540,1082] w=487 lines=3 ink-w=135 | Сигнатура [540,921][1027,1082] w=487 lines=3 ink-w=418 | Раздел [53,1082][540,1243] w=487 lines=2 ink-w=299 | Език [540,1082][1027,1243] w=487 lines=3 ink-w=229
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 399665: text="Спомени" text="Пешев, Димитър" text="Налична" 
FACTS font100-399665: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,834][540,995] w=487 lines=3 ink-w=135 | Сигнатура [540,834][1027,995] w=487 lines=3 ink-w=442 | Раздел [53,995][540,1156] w=487 lines=2 ink-w=299 | Език [540,995][1027,1156] w=487 lines=3 ink-w=229
    OCR of the language value: [българсКи]
FACTS-BOOK font100 inv 312: text="Белият дома" text="Николай Симеонов" text="Налична" 
FACTS font100-312: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,834][296,995] w=243 lines=3 ink-w=182 | Сигнатура [296,834][539,995] w=243 lines=2 ink-w=192 | Раздел [539,834][783,995] w=244 lines=2 ink-w=143 | Език [783,834][1027,995] w=244 lines=4 ink-w=163
    OCR of the language value: [aN]
FACTS font100: FATAL(any process)=0 of the app=0 ANR=0
## K4. Catalogue chip row at font 1.0: „Най-подходящи ▾ / Филтри / Полица“, then each sort order
CHIPS 01-default: row scrollable=no (805, 473, 1028, 599); „Полица“ chip right 1028 → end margin 52 px (19.8 dp) by the node, drawn edge at x=1027 → 52 px (19.8 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 494, 476, 578) chip(42, 473, 476, 599) | filters: 'Филтри' node(497, 494, 784, 578) chip(497, 473, 784, 599) | shelf: 'Полица' node(847, 514, 986, 558) chip(805, 473, 1028, 599)
CHIPS sort „Нови постъпления“: content-desc [content-desc="Подреждане: Нови постъпления"]
CHIPS sort-Нови_постъпления: row scrollable=no (808, 473, 1031, 599); „Полица“ chip right 1031 → end margin 49 px (18.7 dp) by the node, drawn edge at x=1030 → 49 px (18.7 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Нови постъпления' node(42, 494, 536, 578) chip(42, 473, 536, 599) | filters: 'Филтри' node(552, 494, 792, 578) chip(552, 473, 792, 599) | shelf: 'Полица' node(850, 514, 989, 558) chip(808, 473, 1031, 599)
CHIPS sort „Година (стари първо)“: content-desc [content-desc="Подреждане: Година (стари първо)"]
Traceback (most recent call last):
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 219, in <module>
    {'facts': facts, 'chips': chips, 'ocr': ocr, 'screen': screen}[cmd](*a)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 165, in chips
    im = Image.open(png).convert('RGB')
         ~~~~~~~~~~^^^^^
  File "/usr/lib/python3/dist-packages/PIL/Image.py", line 3518, in open
    fp = builtins.open(filename, "rb")
FileNotFoundError: [Errno 2] No such file or directory: 'out/w31k_36x/shots/chips/sort-\udcd0_одина_ста\udcd1_и_пъ\udcd1_во_.png'
CHIPS sort „Година (нови първо)“: content-desc [content-desc="Подреждане: Година (нови първо)"]
Traceback (most recent call last):
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 219, in <module>
    {'facts': facts, 'chips': chips, 'ocr': ocr, 'screen': screen}[cmd](*a)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 165, in chips
    im = Image.open(png).convert('RGB')
         ~~~~~~~~~~^^^^^
  File "/usr/lib/python3/dist-packages/PIL/Image.py", line 3518, in open
    fp = builtins.open(filename, "rb")
FileNotFoundError: [Errno 2] No such file or directory: 'out/w31k_36x/shots/chips/sort-\udcd0_одина_нови_пъ\udcd1_во_.png'
CHIPS sort „Заглавие (А–Я)“: content-desc [content-desc="Подреждане: Заглавие (А–Я)"]
CHIPS sort-Заглавие_А_Я_: row scrollable=no (783, 473, 1006, 599); „Полица“ chip right 1006 → end margin 74 px (28.2 dp) by the node, drawn edge at x=1005 → 74 px (28.2 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Заглавие (А–Я)' node(42, 494, 454, 578) chip(42, 473, 454, 599) | filters: 'Филтри' node(475, 494, 762, 578) chip(475, 473, 762, 599) | shelf: 'Полица' node(825, 514, 964, 558) chip(783, 473, 1006, 599)
CHIPS sort „Автор (А–Я)“: content-desc [content-desc="Подреждане: Автор (А–Я)"]
Traceback (most recent call last):
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 219, in <module>
    {'facts': facts, 'chips': chips, 'ocr': ocr, 'screen': screen}[cmd](*a)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^
  File "/home/runner/work/ch-app/ch-app/.github/perf-check/w31c.py", line 165, in chips
    im = Image.open(png).convert('RGB')
         ~~~~~~~~~~^^^^^
  File "/usr/lib/python3/dist-packages/PIL/Image.py", line 3518, in open
    fp = builtins.open(filename, "rb")
FileNotFoundError: [Errno 2] No such file or directory: 'out/w31k_36x/shots/chips/sort-Авто\udcd1_А_Я_.png'
CHIPS sort „Най-подходящи“: content-desc [content-desc="Подреждане: Най-подходящи"]
CHIPS sort-Най-подходящи: row scrollable=no (805, 473, 1028, 599); „Полица“ chip right 1028 → end margin 52 px (19.8 dp) by the node, drawn edge at x=1027 → 52 px (19.8 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 494, 476, 578) chip(42, 473, 476, 599) | filters: 'Филтри' node(497, 494, 784, 578) chip(497, 473, 784, 599) | shelf: 'Полица' node(847, 514, 986, 558) chip(805, 473, 1028, 599)
CHIPS: FATAL(any process)=0 of the app=0 ANR=0
## K2. Home search and Back (1.2.50, API 36): system Back key; the in-app arrow; the back gesture (predictive back); opening again
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
HS key-1: the search did not open: 
HS key-2 open, typed '12': search closed; IME true; tabs hidden; field focused 
HS key-2 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-2 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 open (nothing typed): search OPEN; IME true; tabs hidden; field focused true
HS key-3 after system Back #1: search OPEN; IME false; tabs hidden; field focused true
HS key-3 after system Back #2: search closed; IME false; tabs visible; field focused false
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-1 after the „Назад“ arrow #1 @ 95 214: search closed; IME false; tabs visible; field focused false
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-2 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS arrow-2 after the „Назад“ arrow #1 @ 95 214: search closed; IME false; tabs visible; field focused false
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS arrow-2 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
NAV off: overlays [[ ] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [x] com.android.internal.systemui.navbar.gestural ]; navigation_mode 2; bar [frame=[0,2337][1080,2400]]
HS gesture-1 open, typed '12': search OPEN; IME true; tabs hidden; field focused true
HS gesture-1 after back gesture #1: search OPEN; IME false; tabs hidden; field focused true
HS gesture-1 after back gesture #2: search closed; IME false; tabs visible; field focused false
HS gesture-1 RESULT: closed by back gesture #2
HS gesture-1 1.5 s later (no re-expand?): search closed; IME false; tabs visible; field focused false
HS gesture-1 opened again: search closed; IME true; tabs hidden; field focused  — did NOT open
HS gesture-2: the search did not open
HS: FATAL(any process)=0 of the app=0 ANR=0
## K3. Fast double Back on Settings (expected: Още), 1.2.50, API 36
NAV on: overlays [[x] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [ ] com.android.internal.systemui.navbar.gestural ]; navigation_mode 0; bar [frame=[0,2274][1080,2400]]
## D-150f. Double „Назад“ on Settings (expected: Още): the top-bar arrow (the guarded action) and the system Back key; double tap on the Settings row
DBACK-ARROW 150f #1: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f #2: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-ARROW 150f #3: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-KEY 150f #1: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #2: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" 
DBACK-KEY 150f #3: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" 
DTAP 150f: after a double tap on „Настройки“: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" 
DTAP 150f: after ONE „Назад“: on the tab [Още] — one screen
NAV off: overlays [[ ] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [x] com.android.internal.systemui.navbar.gestural ]; navigation_mode 2; bar [frame=[0,2337][1080,2400]]
## D-150f-gestnav. Double „Назад“ on Settings (expected: Още): the top-bar arrow (the guarded action) and the system Back key; double tap on the Settings row
DBACK-ARROW 150f-gestnav #1: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f-gestnav #2: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-ARROW 150f-gestnav #3: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" 
DBACK-KEY 150f-gestnav #1: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-KEY 150f-gestnav #2: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f-gestnav #3: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DTAP 150f-gestnav: after a double tap on „Настройки“: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" 
DTAP 150f-gestnav: after ONE „Назад“: on the tab [Още] — one screen
DBACK-GESTURE #1: two back gestures one after the other: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-GESTURE #2: two back gestures one after the other: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-GESTURE #3: two back gestures one after the other: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK totals: arrow OK 6 / 6; key OK 6 / 6; gesture OK 3 / 3
DBACK: FATAL(any process)=0 of the app=0 ANR=0
## K3-key. A single system Back (key) on every kind of screen (1.2.50, API 36)
SB key settings: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['ИЗГЛЕД', 'Тема', 'Както системата', 'Размер на текста', 'Стандартен'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Стани член', 'Заявление · 2,00 € на година', 'Галерия', 'Снимки от сайта', 'Дари спомен']
SB key contacts: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'Обади се', 'Имейл', 'Карта', 'Сайт'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key messages: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Няма съобщения от читалището', 'Някои съобщения са само за членове. Въведи читателскат | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key documents: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Документи', 'Исторически публикации', 'Декларации · 14.05.2026 · 1,8\xa0МБ', 'Декларац | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key photo: OK (expected: the album (photo viewer closed)) | before: tab [none selected] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[1 / 9] texts=['1 / 9'] | after: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба']
SB key album: OK (expected: the album list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба'] | after: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', '4 снимки']
SB key gallery: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', ' | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key catalog-book: OK (expected: the catalogue list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['"Ох..."', 'Джиан, Филип', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за възрастни' | after: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026']
SB key event-leaf: OK (expected: the events list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Коледа — Дядо Коледа пристига', '18–23 декември 2026', 'НЧ „Васил Левски – 1922“, пл.  | after: tab [Новини] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Новини', 'Календар', 'Всички', 'Библиотека', 'Народен обичай']
SB key article: OK (expected: the news list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['СЪБИТИЕ  ·  20 ноември 2026 г.', 'Деня на християнското семейство', 'На 21 ноември – Д | after: tab [Новини] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Новини', 'Календар', 'Търси в новините', 'Всички', 'Запазени']
SB key login: OK (expected: Моето) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход за читатели', 'Читателски номер', 'ПИН (от библиот | after: tab [Моето] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход', 'Добави читателска карта', 'БИБЛИОТЕКА', 'Читателска карта']
SB key search-screen: the first Back with the keyboard up → tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници']
SB key search-screen: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB key tab-catalog: OK (expected: Начало (the start tab)) | before: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 е | after: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Честит имен ден на Снежана, Снежа, Снежка, Снежи и всички, които празнуват!', 'Всич
SB key tab-home: OK (expected: the app leaves the screen (launcher)) | before: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Честит имен ден на Снеж | after: tab [none selected] front OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Mon, Dec 14', 'Gmail', 'Photos', 'YouTube', 'Ph
SB key TOTAL: 14 checks so far, 0 FAIL; FATAL(any process)=0 of the app=0 ANR=0
## K3-PB. Predictive back gesture from a book page to the catalogue (cover animation; recording, frames)
NAV off: overlays [[ ] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [x] com.android.internal.systemui.navbar.gestural ]; navigation_mode 2; bar [frame=[0,2337][1080,2400]]
predictive back: app enableOnBackInvokedCallback=(not shown by dumpsys); navigation_mode 2
PB 1 book page: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['"Ох..."', 'Джиан, Филип', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за възрастни'
PB 1 after the gesture: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни  → the catalogue — OK
PB 1 frames: PICK3: 81 frames, motion in frames 78-78 (diffs 0, 12, 0); picked ['f078.jpg', 'f079.jpg', 'f079.jpg']
PB 2 book page: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['12 -те вятъра', 'Гарфилд, Джудит и др.', 'Налична', 'Наличност към 09.12.2026', 'Отдел
PB 2 after the gesture: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни  → the catalogue — OK
PB 2 frames: PICK3: 78 frames, motion in frames 74-74 (diffs 0, 14, 0); picked ['f074.jpg', 'f075.jpg', 'f075.jpg']
PB 3 book page: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['6 дни в Ал Араф', 'Райт, Мишел', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за въз
PB 3 after the gesture: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни  → the catalogue — OK
PB 3 frames: PICK3: 82 frames, motion in frames 64-64 (diffs 0, 6, 0); picked ['f064.jpg', 'f065.jpg', 'f065.jpg']
PB: FATAL(any process)=0 of the app=0 ANR=0
## K3-gesture. A single system Back (gesture) on every kind of screen (1.2.50, API 36)
NAV off: overlays [[ ] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [x] com.android.internal.systemui.navbar.gestural ]; navigation_mode 2; bar [frame=[0,2337][1080,2400]]
SB gesture settings: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['ИЗГЛЕД', 'Тема', 'Както системата', 'Размер на текста', 'Стандартен'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Стани член', 'Заявление · 2,00 € на година', 'Галерия', 'Снимки от сайта', 'Дари спомен']
SB gesture contacts: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'Обади се', 'Имейл', 'Карта', 'Сайт'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB gesture messages: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Няма съобщения от читалището', 'Някои съобщения са само за членове. Въведи читателскат | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB gesture documents: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Документи', 'Исторически публикации', 'Декларации · 14.05.2026 · 1,8\xa0МБ', 'Декларац | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB gesture photo: OK (expected: the album (photo viewer closed)) | before: tab [none selected] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[1 / 9] texts=['1 / 9'] | after: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба']
SB gesture album: OK (expected: the album list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба'] | after: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', '4 снимки']
SB gesture gallery: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', ' | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB gesture catalog-book: OK (expected: the catalogue list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['"Ох..."', 'Джиан, Филип', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за възрастни' | after: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026']
SB gesture event-leaf: OK (expected: the events list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Коледа — Дядо Коледа пристига', '18–23 декември 2026', 'НЧ „Васил Левски – 1922“, пл.  | after: tab [Новини] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Новини', 'Календар', 'Всички', 'Библиотека', 'Народен обичай']
SB gesture article: OK (expected: the news list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['СЪБИТИЕ  ·  20 ноември 2026 г.', 'Деня на християнското семейство', 'На 21 ноември – Д | after: tab [Новини] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Новини', 'Календар', 'Търси в новините', 'Всички', 'Запазени']
SB gesture login: OK (expected: Моето) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход за читатели', 'Читателски номер', 'ПИН (от библиот | after: tab [Моето] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход', 'Добави читателска карта', 'БИБЛИОТЕКА', 'Читателска карта']
SB gesture search-screen: the first Back with the keyboard up → tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници']
SB gesture search-screen: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници'] | after: tab [Още] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Съобщения', 'Събития', 'Дейности', 'Контакти', 'ЧИТАЛИЩЕТО']
SB gesture tab-catalog: OK (expected: Начало (the start tab)) | before: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 е | after: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Честит имен ден на Снежана, Снежа, Снежка, Снежи и всички, които празнуват!', 'Всич
SB gesture tab-home: OK (expected: the app leaves the screen (launcher)) | before: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Честит имен ден на Снеж | after: tab [none selected] front OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['Mon, Dec 14', 'Gmail', 'Photos', 'YouTube', 'Ph
SB gesture TOTAL: 28 checks so far, 0 FAIL; FATAL(any process)=0 of the app=0 ANR=0
## K1-font200. Book fact strip (1080x2400 px, density 420, font_scale 2.0, night no, app locale [bg-BG], rotation 0): 136 399560 399663 399657 399514 399633 399665 312
FACTS-BOOK font200 inv 136: text="Белият детството" text="Симеон Колев" text="Не е на рафта" 
FACTS font200-136: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1296][540,1532] w=487 lines=3 ink-w=276 | Сигнатура [540,1296][1027,1532] w=487 lines=3 ink-w=394 | Раздел [53,1532][540,1768] w=487 lines=3 ink-w=254 | Език [540,1532][1027,1768] w=487 lines=3 ink-w=367
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399560: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" 
FACTS font200-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1348][540,1685] w=487 lines=3 ink-w=276 | Сигнатура [540,1348][1027,1685] w=487 lines=4 ink-w=427 | Раздел [53,1685][540,1921] w=487 lines=3 ink-w=254 | Език [540,1685][1027,1921] w=487 lines=3 ink-w=367
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399663: text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" 
FACTS font200-399663: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,896][1027,1132] w=974 lines=3 ink-w=957 | Сигнатура [53,1132][1027,1368] w=974 lines=2 ink-w=774 | Раздел [53,1368][1027,1604] w=974 lines=2 ink-w=254 | Език [53,1604][1027,1840] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399657: text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Отворено до 12:00" 
FACTS font200-399657: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,780][1027,1016] w=974 lines=3 ink-w=957 | Сигнатура [53,1016][1027,1252] w=974 lines=2 ink-w=780 | Раздел [53,1252][1027,1488] w=974 lines=2 ink-w=254 | Език [53,1488][1027,1724] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399514: text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" 
FACTS font200-399514: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,868][1027,1104] w=974 lines=3 ink-w=957 | Сигнатура [53,1104][1027,1340] w=974 lines=2 ink-w=692 | Раздел [53,1340][1027,1576] w=974 lines=2 ink-w=273 | Език [53,1576][1027,1812] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399633: text="Приключенията на Хъкълбери Фин" text="Твен, Марк" text="Налична" 
FACTS font200-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1173][540,1482] w=487 lines=3 ink-w=276 | Сигнатура [540,1173][1027,1482] w=487 lines=4 ink-w=419 | Раздел [53,1482][540,1718] w=487 lines=3 ink-w=301 | Език [540,1482][1027,1718] w=487 lines=3 ink-w=367
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 399665: text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" 
FACTS font200-399665: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,912][1027,1148] w=974 lines=3 ink-w=957 | Сигнатура [53,1148][1027,1384] w=974 lines=2 ink-w=728 | Раздел [53,1384][1027,1620] w=974 lines=2 ink-w=254 | Език [53,1620][1027,1856] w=974 lines=3 ink-w=957
    OCR of the language value: [българсКи]
FACTS-BOOK font200 inv 312: text="Белият дома" text="Николай Симеонов" text="Налична" 
FACTS font200-312: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1348][540,1584] w=487 lines=3 ink-w=276 | Сигнатура [540,1348][1027,1584] w=487 lines=3 ink-w=394 | Раздел [53,1584][540,1820] w=487 lines=3 ink-w=254 | Език [540,1584][1027,1820] w=487 lines=3 ink-w=261
    OCR of the language value: [немсКи]
FACTS font200: FATAL(any process)=0 of the app=0 ANR=0
## K9. Summary lines
FACTS font100-136: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,921][296,1082] w=243 lines=3 ink-w=182 | Сигнатура [296,921][539,1082] w=243 lines=2 ink-w=192 | Раздел [539,921][783,1082] w=244 lines
FACTS font100-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,834][540,995] w=487 lines=3 ink-w=135 | Сигнатура [540,834][1027,995] w=487 lines=3 ink-w=370 | Раздел [53,995][540,1156] w=487
FACTS font100-399663: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,921][540,1082] w=487 lines=3 ink-w=135 | Сигнатура [540,921][1027,1082] w=487 lines=3 ink-w=449 | Раздел [53,1082][540,1243] w=
FACTS font100-399657: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,924][540,1085] w=487 lines=3 ink-w=135 | Сигнатура [540,924][1027,1085] w=487 lines=3 ink-w=442 | Раздел [53,1085][540,1246] w=
FACTS font100-399514: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,837][540,998] w=487 lines=3 ink-w=135 | Сигнатура [540,837][1027,998] w=487 lines=3 ink-w=431 | Раздел [53,998][540,1159] w=487
FACTS font100-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,921][540,1082] w=487 lines=3 ink-w=135 | Сигнатура [540,921][1027,1082] w=487 lines=3 ink-w=418 | Раздел [53,1082][540,1243] w=
FACTS font100-399665: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,834][540,995] w=487 lines=3 ink-w=135 | Сигнатура [540,834][1027,995] w=487 lines=3 ink-w=442 | Раздел [53,995][540,1156] w=487
FACTS font100-312: 4 cells, layout 4 (cells per row); language BROKEN over 3 lines; all cells inside the screen | Година [53,834][296,995] w=243 lines=3 ink-w=182 | Сигнатура [296,834][539,995] w=243 lines=2 ink-w=192 | Раздел [539,834][783,995] w=244 lines=2 
FACTS font100: FATAL(any process)=0 of the app=0 ANR=0
CHIPS 01-default: row scrollable=no (805, 473, 1028, 599); „Полица“ chip right 1028 → end margin 52 px (19.8 dp) by the node, drawn edge at x=1027 → 52 px (19.8 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 494, 476, 578) chip(42, 
CHIPS sort „Нови постъпления“: content-desc [content-desc="Подреждане: Нови постъпления"]
CHIPS sort-Нови_постъпления: row scrollable=no (808, 473, 1031, 599); „Полица“ chip right 1031 → end margin 49 px (18.7 dp) by the node, drawn edge at x=1030 → 49 px (18.7 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Нови постъпления' node(42, 494, 536, 
CHIPS sort „Година (стари първо)“: content-desc [content-desc="Подреждане: Година (стари първо)"]
CHIPS sort „Година (нови първо)“: content-desc [content-desc="Подреждане: Година (нови първо)"]
CHIPS sort „Заглавие (А–Я)“: content-desc [content-desc="Подреждане: Заглавие (А–Я)"]
CHIPS sort-Заглавие_А_Я_: row scrollable=no (783, 473, 1006, 599); „Полица“ chip right 1006 → end margin 74 px (28.2 dp) by the node, drawn edge at x=1005 → 74 px (28.2 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Заглавие (А–Я)' node(42, 494, 454, 578) 
CHIPS sort „Автор (А–Я)“: content-desc [content-desc="Подреждане: Автор (А–Я)"]
CHIPS sort „Най-подходящи“: content-desc [content-desc="Подреждане: Най-подходящи"]
CHIPS sort-Най-подходящи: row scrollable=no (805, 473, 1028, 599); „Полица“ chip right 1028 → end margin 52 px (19.8 dp) by the node, drawn edge at x=1027 → 52 px (19.8 dp); END MARGIN OK (>= 16 dp) | sort: 'Подреждане: Най-подходящи' node(42, 494, 476, 578) c
HS key-2 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-2 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS key-3 RESULT: closed by system Back #2 (expected #2 with the keyboard up: #1 hides the keyboard)
HS key-3 opened again: search OPEN; IME true; tabs hidden; field focused true — OK
HS arrow-1 RESULT: closed by arrow tap #1
HS arrow-1 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS arrow-2 RESULT: closed by arrow tap #1
HS arrow-2 opened again: search OPEN; IME false; tabs hidden; field focused true — OK
HS gesture-1 RESULT: closed by back gesture #2
HS gesture-1 opened again: search closed; IME true; tabs hidden; field focused  — did NOT open
DBACK-ARROW 150f #1: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f #2: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-ARROW 150f #3: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-KEY 150f #1: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f #2: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" 
DBACK-KEY 150f #3: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" 
DBACK-ARROW 150f-gestnav #1: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-ARROW 150f-gestnav #2: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-ARROW 150f-gestnav #3: two taps on „Назад“ @ 74 212 at once: front app; selected tab [Още] — More (OK); text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" 
DBACK-KEY 150f-gestnav #1: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-KEY 150f-gestnav #2: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" 
DBACK-KEY 150f-gestnav #3: two system Back key presses (one input command): front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-GESTURE #1: two back gestures one after the other: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-GESTURE #2: two back gestures one after the other: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK-GESTURE #3: two back gestures one after the other: front app; selected tab [Още] — More (OK); text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
DBACK totals: arrow OK 6 / 6; key OK 6 / 6; gesture OK 3 / 3
SB key settings: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['ИЗГЛЕД', 'Тема', 'Както системата', 'Размер на текста', 'Стандартен'] | after: tab [Още] front app I
SB key contacts: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'Обади се', 'Имейл', 'Карта', 'Сайт'] | after: tab [Още] front app IME fa
SB key messages: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Няма съобщения от читалището', 'Някои съобщения са само за членове. Въведи читателскат | after: tab 
SB key documents: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Документи', 'Исторически публикации', 'Декларации · 14.05.2026 · 1,8\xa0МБ', 'Декларац | after: tab
SB key photo: OK (expected: the album (photo viewer closed)) | before: tab [none selected] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[1 / 9] texts=['1 / 9'] | after: tab [none selected] front app IME false back-arrow=yes
SB key album: OK (expected: the album list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба'] | after: tab [none selected] fr
SB key gallery: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', ' | after: tab [
SB key catalog-book: OK (expected: the catalogue list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['"Ох..."', 'Джиан, Филип', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за възра
SB key event-leaf: OK (expected: the events list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Коледа — Дядо Коледа пристига', '18–23 декември 2026', 'НЧ „Васил Левски – 19
SB key article: OK (expected: the news list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['СЪБИТИЕ  ·  20 ноември 2026 г.', 'Деня на християнското семейство', 'На 21 ноември
SB key login: OK (expected: Моето) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход за читатели', 'Читателски номер', 'ПИН (от библиот | after: tab [
SB key search-screen: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници'] | after: tab [Още] front app IME false back-
SB key tab-catalog: OK (expected: Начало (the start tab)) | before: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·
SB key tab-home: OK (expected: the app leaves the screen (launcher)) | before: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', 'Чест
SB key TOTAL: 14 checks so far, 0 FAIL; FATAL(any process)=0 of the app=0 ANR=0
PB 1 after the gesture: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни  → the catalogue
PB 2 after the gesture: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни  → the catalogue
PB 3 after the gesture: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултата  ·  2446 екземпляра  ·  данни  → the catalogue
SB gesture settings: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['ИЗГЛЕД', 'Тема', 'Както системата', 'Размер на текста', 'Стандартен'] | after: tab [Още] front a
SB gesture contacts: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'Обади се', 'Имейл', 'Карта', 'Сайт'] | after: tab [Още] front app IM
SB gesture messages: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Няма съобщения от читалището', 'Някои съобщения са само за членове. Въведи читателскат | after: 
SB gesture documents: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Документи', 'Исторически публикации', 'Декларации · 14.05.2026 · 1,8\xa0МБ', 'Декларац | after:
SB gesture photo: OK (expected: the album (photo viewer closed)) | before: tab [none selected] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[1 / 9] texts=['1 / 9'] | after: tab [none selected] front app IME false back-arrow
SB gesture album: OK (expected: the album list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Имаш стари снимки? Дари спомен', 'Фотодокументална изложба'] | after: tab [none selected
SB gesture gallery: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[9 снимки] viewer=[] texts=['9 снимки', 'Фотодокументална изложба', '4 снимки', 'Фолклорна група „Явор“', ' | after: t
SB gesture catalog-book: OK (expected: the catalogue list) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['"Ох..."', 'Джиан, Филип', 'Налична', 'Наличност към 09.12.2026', 'Отдел: за в
SB gesture event-leaf: OK (expected: the events list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Коледа — Дядо Коледа пристига', '18–23 декември 2026', 'НЧ „Васил Левски 
SB gesture article: OK (expected: the news list (Новини)) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['СЪБИТИЕ  ·  20 ноември 2026 г.', 'Деня на християнското семейство', 'На 21 ное
SB gesture login: OK (expected: Моето) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Така ще изглежда картата ти', 'Вход за читатели', 'Читателски номер', 'ПИН (от библиот | after: t
SB gesture search-screen: OK (expected: Още) | before: tab [none selected] front app IME false back-arrow=yes home-search=closed results=[] gallery=[] viewer=[] texts=['Всички', 'Книги', 'Новини', 'Събития', 'Страници'] | after: tab [Още] front app IME false b
SB gesture tab-catalog: OK (expected: Начало (the start tab)) | before: tab [Каталог] front app IME false back-arrow=no home-search=closed results=[764 резултата] gallery=[] viewer=[] texts=['Търси навсякъде', 'Най-подходящи', 'Филтри', 'Полица', '764 резултат
SB gesture tab-home: OK (expected: the app leaves the screen (launcher)) | before: tab [Начало] front app IME false back-arrow=no home-search=closed results=[] gallery=[] viewer=[] texts=['НЧ „Васил Левски – 1922“', 'с. Яворец', 'Св. мъченици Тирс и Левкий', '
SB gesture TOTAL: 28 checks so far, 0 FAIL; FATAL(any process)=0 of the app=0 ANR=0
FACTS font200-136: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1296][540,1532] w=487 lines=3 ink-w=276 | Сигнатура [540,1296][1027,1532] w=487 lines=3 ink-w=394 | Раздел [53,1532][540,1768] w=4
FACTS font200-399560: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1348][540,1685] w=487 lines=3 ink-w=276 | Сигнатура [540,1348][1027,1685] w=487 lines=4 ink-w=427 | Раздел [53,1685][540,1921] 
FACTS font200-399663: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,896][1027,1132] w=974 lines=3 ink-w=957 | Сигнатура [53,1132][1027,1368] w=974 lines=2 ink-w=774 | Раздел [53,1368][1027,16
FACTS font200-399657: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,780][1027,1016] w=974 lines=3 ink-w=957 | Сигнатура [53,1016][1027,1252] w=974 lines=2 ink-w=780 | Раздел [53,1252][1027,14
FACTS font200-399514: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,868][1027,1104] w=974 lines=3 ink-w=957 | Сигнатура [53,1104][1027,1340] w=974 lines=2 ink-w=692 | Раздел [53,1340][1027,15
FACTS font200-399633: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1173][540,1482] w=487 lines=3 ink-w=276 | Сигнатура [540,1173][1027,1482] w=487 lines=4 ink-w=419 | Раздел [53,1482][540,1718] 
FACTS font200-399665: 4 cells, layout 1x1x1x1 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,912][1027,1148] w=974 lines=3 ink-w=957 | Сигнатура [53,1148][1027,1384] w=974 lines=2 ink-w=728 | Раздел [53,1384][1027,16
FACTS font200-312: 4 cells, layout 2x2 (cells per row); language on ONE line (no break); all cells inside the screen | Година [53,1348][540,1584] w=487 lines=3 ink-w=276 | Сигнатура [540,1348][1027,1584] w=487 lines=3 ink-w=394 | Раздел [53,1584][540,1820] w=4
FACTS font200: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w31k_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w31k_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 38 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 3518 мс, последен 4859 мс | Пълно показване: медиана 3518 мс, последно 5643 мс | Топъл старт · 2 | Първи кадър: медиана 3400 мс, последен 3075 мс | Пълно показване: медиана 4030 мс,
DIAG SCREEN (scrolled): text="Студен старт · 3" text="Първи кадър: медиана 3518 мс, последен 4859 мс" text="Пълно показване: медиана 3518 мс, последно 5643 мс" text="Топъл старт · 2" text="Първи кадър: медиана 3400 мс, последен 3075 мс" text="Пълно показване: медиана 4030 мс, последно 3960 мс" text="Насечени кадри по екрани" text="catalog: 6,4 % от 564 кадъра · най-бавен 1540 мс" text="CPU време на кадъра (без видеокартата): средно 698 мс, най-бавен 2030 мс" text="home: 5,7 % от 698 кадъра · най-бавен 2238 мс" text="CPU време на кадъра (без видеокартата): средно 602 мс, най-бавен 2956 мс" text="article: 3,3 % от 30 кадъра · най-бавен 461 мс" text="CPU време на кадъра (без видеокартата): средно 387 мс, най-бавен 132
APP W/E lines (pids ['3749', '19848', '20734']): 1305 in 162 groups
     290  W/Codec2Client: query -- param skipped: index = #.
     220  W/ColorUtils: expected specified color aspects (#:#:#:#)
      74  E/MediaCodec: Media Quality Service not found.
      74  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      74  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      72  W/HWUI: Image decoding logging dropped!
      24  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       9  W/BasicSecureTextField: 	at ty#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       8  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void oh#.l()(r#-map-id-ea#d#cbfba#a#d#d#c
       5  E/ImeBackDispatcher: Ime callback not found. Ignoring unregisterReceivedCallback. callbackId: #
       5  W/BasicSecureTextField: 	at fv#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       5  W/BasicSecureTextField: 	at qk#.a(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       5  W/BasicSecureTextField: 	at d#.c(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       5  W/BasicSecureTextField: 	at rk#.M#(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       5  W/BasicSecureTextField: 	at rk#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       5  W/BasicSecureTextField: 	at z#.c(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       5  W/BasicSecureTextField: 	at s#.d(r#-map-id-ea#d#cbfba#a#d#d#c#a#f#bc#:#)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@aa#c#fa
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
contact sheets: 39 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3749', '19848', '20734']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 221
   skipped-frames events=221 max=240 total=10081
== Davey: 792
   davey events=792 max=3262ms median=884ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w31t_36x

```
part w31t_36x; APK: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 616e755 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4928170 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3918 ms
## T0. Tablet 1600x2560 px at density 320 (800x1280 dp) — 1.2.50 final (1.2.50)
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
## TR-tablet-rot. Rotation on every main screen (1.2.50)
CAP tablet-rot/r-home-land: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-rot/r-home-port: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=46 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-rot/r-home-land2: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
ROTATE home: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-catalog-land: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=53 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-land2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-shelf-land: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-shelf-port: targets=51 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=20 | front: app | texts=57 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-shelf-land2: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE shelf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-catalog-book-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | "Ох..." · Джиан, Филип · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP tablet-rot/r-catalog-book-land2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog-book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-book-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Отворено до 12:00
CAP tablet-rot/r-book-land2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-my-land: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-rot/r-my-port: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-rot/r-my-land2: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
ROTATE my: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-news-land: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-news-port: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-news-land2: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE news: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-article-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-article-port: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP tablet-rot/r-article-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE article: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-events-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-events-port: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=73 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-events-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE events: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-event-leaf-land: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
CAP tablet-rot/r-event-leaf-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
CAP tablet-rot/r-event-leaf-land2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
ROTATE event-leaf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-more-land: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-more-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-more-land2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
ROTATE more: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-gallery-land: targets=28 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-gallery-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP tablet-rot/r-gallery-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
ROTATE gallery: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-album-land: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot/r-album-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot/r-album-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
ROTATE album: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-photo-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot/r-photo-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot/r-photo-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
ROTATE photo: front app; FATAL(any process)=0 of the app=0 ANR=0
WARN: Settings not found
CAP tablet-rot/r-contacts-land: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot/r-contacts-port: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot/r-contacts-land2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
ROTATE contacts: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-search-land: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot/r-search-port: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot/r-search-land2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
ROTATE search: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-scanner-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot/r-scanner-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot/r-scanner-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
ROTATE scanner: front app; FATAL(any process)=0 of the app=0 ANR=0
ROTATIONS tablet-rot: FATAL(any process)=0 of the app=0 ANR=0
FACTS tablet-land-399560: 4 cells, layout 4 (cells per row); language on ONE line (no break); all cells inside the screen | Година [1281,588][1590,712] w=309 lines=4 ink-w=106 | Сигнатура [1590,588][1900,712] w=310 lines=2 ink-w=274 | Раздел [1900,588][2210,712] w=310 lines=2 ink-w=114 | Език [2210,588][2520,712] w=310 lines=4 ink-w=176
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w31t_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w31t_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=11 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=62
== MISSING: 7 distinct
   View@[329,1521][1207,1600]  [2 screens: r-my-land, r-my-land2]
   View@[329,1274][1041,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1073,1274][1785,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1817,1274][2528,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1273,1460][1676,1556]  [1 screens: r-gallery-land]
   View@[1700,1460][2102,1556]  [1 screens: r-gallery-land]
   View@[2126,1460][2528,1556]  [1 screens: r-gallery-land]
== SMALL: 14 distinct
   '12 -те вятъра, Гарфилд, Джудит'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Аз обичам Ню Йорк, Келк, Линдз'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Ако върнеш времето назад, Потъ'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Алтъна, Никова, Ивелина'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Анатомът, Андахази, Федерико'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Безсрамна добродетел, Робъртс,'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Белият звездите, Диана Христов'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Белият здрача, Мартин Тонев'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Белият изгрева, Георги Тодоров'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Инвентарен номер 399666'  [3 screens: r-catalog-book-land, r-catalog-book-land2, r-catalog-book-port]
   'Инвентарен номер 399560'  [3 screens: r-book-land, r-book-land2, r-book-port]
   'Белият морето, Радост Георгиев'  [2 screens: r-shelf-land, r-shelf-land2]
   'Запази: Деня на християнското '  [2 screens: r-article-land, r-article-land2]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [1 screens: r-shelf-port]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 9 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 1960 мс, последен 2168 мс | Пълно показване: медиана 2736 мс, последно 3719 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 1960 мс, последен 2168 мс" text="Пълно показване: медиана 2736 мс, последно 3719 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4262', '5366']): 1254 in 33 groups
     433  W/Codec2Client: query -- param skipped: index = #.
     330  W/ColorUtils: expected specified color aspects (#:#:#:#)
     114  E/MediaCodec: Media Quality Service not found.
     114  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     114  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      91  W/HWUI: Image decoding logging dropped!
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#cc#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#cf#
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       2  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#be#a#
       2  W/g.chyavorec.app: Missing inline cache for void rw#.u()
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#a#c#-#ce#-#-b#-aad#ba#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object l#.t(java.lang.Object)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at af# dh#.g(int)(r#-map-id-ea#d#cbfba#a#d#d
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object fp.t(java.lang.Object)
       1  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       1  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       1  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
contact sheets: 10 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4262', '5366']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 20
   skipped-frames events=20 max=103 total=939
== Davey: 58
   davey events=58 max=2582ms median=850ms
== NativeLink: 2
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

