# Check of the 1.2.49 (9c441463) and 1.2.50 (28b78c0a) candidates against 1.2.48 (7d9670db)

TEMPORARY check on debug/w30-check of two release candidates against release 1.2.48 (main 7d9670db):
1.2.49 = 9c441463 (wave30/integ: insets, the navigation guard, holidays in the opening hours, „В ремонт“, updater /
notification / locale fixes, „ти“ texts and the date formats, ISBN-10 with X, the book title at large fonts, TalkBack
labels) and 1.2.50 = 28b78c0a (wave31/integ, contains 1.2.49: the new design). All built as prodRelease (minified)
x86_64 with the same throwaway key and package org.chyavorec.app (versionCodes 2000800 / 2000900 / 2001000), so
`adb install -r` of a candidate over 1.2.48 is a real update that keeps the data; the devDebug builds
(org.chyavorec.app.dev, demo sign-in DEMO-0001) give a signed-in reader for the loans. No app code is changed.

- `w30f49_26` / `w30f49_36x` / `w30f50_26` / `w30f50_36x` — crash crawl of one candidate: every tab, every target on
  Начало / Моето / Новини / Още (`CRAWL` lines), catalogue (search, every sort order, filters, shelf, the scrubber
  tap / drag, „Белият дома“ with 7 copies), the book page (details, „Искам да прочета“, share, more actions; a book off
  the shelf with „Попитай“ / „Кажи ми“; the hold is never tapped), events list / calendar / leaf, gallery album → photo
  → 3 swipes → back, contacts, documents, settings, messages, „Стани член“ (no send), the scanner with the manual
  ISBN 080442957X, the Home search and the Search screen. Shots in `shots/tour/fn/`.
- `w30v49_*` / `w30v50_*` — every screen (the w20 tour + the shelf chip, scrubber, contacts hours, Search) in dark,
  at font scale 2.0 and 1.3 (`shots/tour/dark|font200|font130/`).
- `w30s26` / `w30s36x` — 1.2.48 first, then 1.2.49 installed over it, with 3-button navigation: `STRIP` lines (bottom
  bar top, the list's bottom edge, the uniform band above the bar) for Каталог / Моето / Новини / Още / Начало at the
  top, scrolled and at the end (`shots/strip/`); `SEARCH SCREEN` / `KB` — the Search screen, the login and card forms
  with a 280 dp test keyboard (the helper's ImeKb) and its Search key; `DBACK` / `DTAP` — double Back on Settings;
  `CUTOUT` (API 36) — an emulated tall cutout in landscape.
- `w30h36x` — 1.2.48 then 1.2.49: the clock on 25 Dec 2026 10:00 (Коледа), 24 Dec and 23 Dec 10:00 (`HOURS`,
  `HOLIDAY`, `WIDGET` lines, `shots/hours/`, `shots/widget/`); `DATES` lines — the date formats on the book pages,
  events, news, in English, and in the loans / Home card / history of the 1.2.49 devDebug with the demo sign-in.
- `w30o36x` — 1.2.50 screenshots for the owner, full size in `shots/owner/phone-light/` (and `phone-dark/`,
  `phone-font200/`): book page, catalogue with grouped copies and the scrubber, the scrubber drag with the bubble,
  Home „Най-търсени“, Още, Settings with the large title expanded / collapsed, events with sticky month headers,
  contacts with the hours table, documents, messages, gallery opening (3 frames of the transition picked from a
  recording: `gal-04-opening-1/2/3`; all frames in `frames/`); loans with the demo sign-in (emulator screenshots,
  FLAG_SECURE).
- `w30t36x` — tablet 1600x2560 px at 320 dpi in landscape: the owner set (`shots/owner/tablet-land/`), rotation on every
  main screen of 1.2.50 and of 1.2.49 (`shots/tour/tablet-rot50|tablet-rot49/`).
- `w30u26` / `w30u36x` — 1.2.48 with bells on Игнажден and Силивистри and two books in „Искам да прочета“ →
  `adb install -r` 1.2.50 → first launch; the bells and the list after the update (`state/` before / after).

## Runs and parts

debug/w30-check (runs in runs.txt, latest 49163942047 @ d44eb95). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, the rest scaled down; sheets/ = contact sheets. Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w30f49_26 | COMPLETE; part=w30f49_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w30f49_36x | COMPLETE; part=w30f49_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30f50_26 | COMPLETE; part=w30f50_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w30f50_36x | COMPLETE; part=w30f50_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30h36x | COMPLETE; part=w30h36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30o36x | COMPLETE; part=w30o36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30s26 | COMPLETE; part=w30s26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w30s36x | COMPLETE; part=w30s36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30t36x | COMPLETE; part=w30t36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30u26 | COMPLETE; part=w30u26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w30u36x | COMPLETE; part=w30u36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30v49_26 | COMPLETE; part=w30v49_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w30v49_36x | COMPLETE; part=w30v49_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w30v50_26 | COMPLETE; part=w30v50_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w30v50_36x | COMPLETE; part=w30v50_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest)
devDebug 1.2.50 28b78c0 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key)
devDebug 1.2.49 9c44146 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key)
1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest)
app-base.apk 4856510 bytes
app-dev.apk 30878225 bytes
app-dev49.apk 30677605 bytes
app.apk 4930138 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4088879 | 7986200
res | 421302 | 798540
resources.arsc | 342340 | 342340
assets/dexopt | 22516 | 22516
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5773 | 25560
META-INF | 846 | 1288
TOTAL (entries) | 4903647 | 9227388

## w30f49_26

```
part w30f49_26; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1898 ms
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.50)
CAP fn/tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP fn/tab-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Сканирай · Читателска карта
WARN: tab bar not reached
CAP fn/tab-catalog: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP fn/tab-catalog-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Хърватия · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP fn/tab-my: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ту · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP fn/tab-news: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP fn/tab-news-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Хърватия · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP fn/tab-more: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP fn/tab-more-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Хърватия · Лента за търсене · Назад · Изчисти · Всички · Книги
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.50)
WARN: tab bar not reached
CRAWL home page 0: 4 targets: Всички|Книги|Новини|Събития|
CRAWL home/0 'Всички' @ 151 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/0 'Книги' @ 382 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/0 'Новини' @ 617 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/0 'Събития' @ 882 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home page 1: 5 targets: Всички|Книги|Новини|Събития|Библиотека|
CRAWL home/1 'Библиотека' @ 540 649 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки ж; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 6 targets: Всички|Книги|Новини|Събития|Изчисти|търсене|
CRAWL home/2 'Изчисти' @ 951 477 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'търсене' @ 540 613 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки ж; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 5 targets: Всички|Книги|Новини|Събития|Библиотека|
CRAWL home page 4: 5 targets: Всички|Книги|Новини|Събития|Библиотека|
WARN: tab bar not reached
CRAWL my page 0: 6 targets: Всички|Книги|Новини|Събития|Изчисти|търсене ту|
CRAWL my/0 'Всички' @ 151 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Книги' @ 382 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Новини' @ 617 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Събития' @ 882 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Изчисти' @ 951 477 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'търсене ту' @ 540 613 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my page 1: 5 targets: Всички|Книги|Новини|Събития|Библиотека|
CRAWL my/1 'Библиотека' @ 540 649 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки ж; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 13 targets: Съобщения|Събития|Дейности|Контакти|За читалището|Стани член|Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|
CRAWL more/0 'Съобщения' @ 154 366 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 411 366 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 668 366 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 925 366 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 540 666 → app; back arrow yes; tabs hidden; text="Народно читалище · с. Яворец" text="„Васил Левски – 1922“ За нас" text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 818 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 970 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1122 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1274 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1544 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; text="7200+" text="Тома в библиотеката" text="2" text="Активни групи" text="Нашата мисия" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL total: 35 targets opened; left the app: 0; FATAL lines 0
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
SCRUB tap М: top rows Всичко|Заглавие|Автор|
SCRUB DRAG В → П (a 5 s swipe, the shot at ~3 s)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Всичко|Заглавие|Автор|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
SCRUB tap #: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP fn/c-10-grouped-search: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED 'Белият дома': 1 results; rows Белият дома|
CAP fn/c-11-grouped-book: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/c-12-grouped-book-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED book: copies lines  1 резултат  ·  7 екземпляра  ·  данни от InvLib към 09.12.2026 , 7 екземпляра · 5 на рафта  ·  1955 · книга · краеведски ,
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.50)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 22 минути" content-desc="
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря днес в 08
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекаря
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря днес в 08
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря днес в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 23 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" cont
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.50)
CAP fn/e-01-list: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 4 дни" text="след 6 дни" text="след 7 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=50 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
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
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.50)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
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
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1098|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1296|FIELD [0888000000] focused=false y=1494|FIELD [test@] focused=true y=1692|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=243|FIELD [с. Яворец, ул. Тестова 1] focused=false y=441|FIELD [0888000000] focused=false y=639|FIELD [test@] focused=true y=837|FIELD [] focused=false y=1723|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=378|FIELD [0888000000] focused=false y=576|FIELD [test@] focused=true y=774|FIELD [] focused=false y=1552|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=493|FIELD [с. Яворец, ул. Тестова 1] focused=false y=691|FIELD [0888000000] focused=false y=889|FIELD [test@] focused=false y=1087|FIELD [Родител Тестов] focused=true y=1973|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов · Име на родител / настойник *
JOIN dark: FIELD [Родител Тестов] focused=true y=774|FIELD [] focused=false y=1552|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1940][1038,2204]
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
CAP gsearch/01-home-collapsed: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 116, 806, 182)
CAP gsearch/02-expanded-empty: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 116, 806, 182); IME mInputShown=true
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 461, 419, 495)|[Източник: Библиотека] cx=312 (28% of W) bounds=(85, 713, 539, 766)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома във фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома във фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години пр
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=false
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=1 […читалище „Васил Левски – 1922] | е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer absent; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[СТРАНИЦИ] cx=210 (19% of W) bounds=(116, 465, 304, 499)|
    texts: text="е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="За нас" text="…читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител на образованието, културата и народната традиция в с.…" 
SEARCH 06-qa-chairman-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[СТРАНИЦИ] cx=210 (19% of W) bounds=(116, 465, 304, 499)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH result rows: rows 2, without text 0
CAP gsearch/09-results-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/10-qa-dark: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/11-collapsed-dark: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
WARN: tab bar not reached
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
WARN: tab bar not reached
SEARCH SCREEN: no „Търсене“ in the top bar: content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="С
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30f49_26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30f49_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 79 screens analysed, 0 dumps failed; totals MISSING=7 DOUBLE=0 SAME-LABEL=4 SMALL(<48dp)=76
== MISSING: 6 distinct
   View@[1045,222][1080,348]  [2 screens: e-02-list-2, e-03-list-3]
   View@[0,608][1001,689]  [1 screens: c-09-scrub-tap-YA]
   View@[860,2246][1059,2274]  [1 screens: b-10-off-shelf]
   View@[1045,390][1080,516]  [1 screens: e-01-list]
   View@[42,2053][524,2274]  [1 screens: g-02-albums-scrolled]
   View@[556,2053][1038,2274]  [1 screens: g-02-albums-scrolled]
== SMALL: 37 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [3 screens: e-02-list-2, e-03-list-3, tab-home]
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
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Тест Тестов Тестов'  [2 screens: 53-org, 62-dark-2]
   'Клубове и кръжоци'  [2 screens: 53-org, 62-dark-2]
   'Доброволчество'  [2 screens: 53-org, 62-dark-2]
   'Гласът на реката, Петър Георги'  [1 screens: c-02-shelf]
   'Забравеният морето — том 3, Ан'  [1 screens: c-02-shelf]
   'Черният изгрева, Веска Здравко'  [1 screens: c-02-shelf]
   'Черен лед, Ирса Сигурдардотир'  [1 screens: c-02-shelf]
   'Далечният войната, Стоян Русев'  [1 screens: c-02-shelf]
contact sheets: 17 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: tab bar not reached
WARN: Settings not found
APP W/E lines (pids ['5441']): 44 in 16 groups
       6  E/ResourceType: Style contains key with bad entry: #
       6  W/IInputConnectionWrapper: getTextAfterCursor on inactive InputConnection
       6  W/IInputConnectionWrapper: getSelectedText on inactive InputConnection
       6  W/IInputConnectionWrapper: endBatchEdit on inactive InputConnection
       3  W/IInputConnectionWrapper: setComposingRegion on inactive InputConnection
       3  W/IInputConnectionWrapper: beginBatchEdit on inactive InputConnection
       3  W/IInputConnectionWrapper: getTextBeforeCursor on inactive InputConnection
       2  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       2  W/GoogleApiManager: The service for z# is not available: mx#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       1  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       1  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#aa#a-a#-#f#-b#-#dff#a, generation=#)
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       1  W/ConnectionStatusConfig: Dynamic lookup for intent failed for action: com.google.android.gms.chimera.container.moduleinstall.ModuleInst
       1  W/GmsClient: unable to connect to service: com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.STAR
contact sheets: 17 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5441']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=32 total=94
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30f49_36x

```
part w30f49_36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 6937 ms
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.50)
CAP fn/tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP fn/tab-home-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 г.
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-news-2: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.50)
CRAWL home page 0: 10 targets: Изпрати честитка|Скрий поздрава|Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home/0 'Изпрати честитка' @ 839 487 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Честитка от Яворец" text="Картичката се създава на телефона и излиза от н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Скрий поздрава' @ 965 487 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Лента за търсене' @ 540 677 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 678 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 449 1189 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1790 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1811 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1811 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1790 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2090 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 12 targets: БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/1 '18–23' @ 409 1552 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., след 5 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1523 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Към каталога' @ 902 1854 → app; back arrow no; tabs visible; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Дъхът на спомените — том 3' @ 194 2072 → app; back arrow no; tabs visible; text="13 декември 2026 г. · + 11 Неделя след Неделя подир Въздвижение - на св. Праотци. Св. мчци Евстратий, Авксентий, Евгений, Мардарий и Орест. Св. мчца Лукия девица. Г; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Гласът на реката' @ 536 2072 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Забравеният морето — том 3' @ 878 2072 → app; back arrow yes; tabs hidden; text="Забравеният морето — том 3" text="Анета Георгиева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 14 targets: Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/2 'Пътят на пътя' @ 194 2057 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Огънят на здрача' @ 536 2057 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на любовта' @ 878 2057 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 09.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/3 'Място 1' @ 230 1798 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 2' @ 636 1798 → app; back arrow no; tabs visible; text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 3' @ 962 1798 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 09.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 8 targets: Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|
CRAWL home/4 'СЪБИТИЕ  ·  16 октомври 2026 г.' @ 540 2043 → app; back arrow yes; tabs hidden; content-desc="Световен ден на хляба! &#127838;&#129747;&#129366;" text="СЪБИТИЕ  ·  16 октомври 2026 г." text="Световен ден на хляба! &#127838;&#129747;&#129366;" text="Х; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1112 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1264 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="В коя година: „Решение за собствена сграда“?" text="1927" text="1936" text="1947" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1534 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1686 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1838 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.50 (2001000)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 370 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 150 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 440 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 51 targets opened; left the app: 0; FATAL lines 0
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
CAP fn/c-03-shelf-2: targets=46 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=23 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-04-back-to-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
SCRUBBER bounds [1001 747 1080 2116]; node: content-desc="Азбучен показалец"
CAP fn/c-05-scrubber: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
CAP fn/c-06-scrub-tap-M: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap М: top rows Всичко|Заглавие|Автор|
SCRUB DRAG В → П (motionevent, held at 1040,1523 for the shot)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Всичко|Заглавие|Автор|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Ключова дума|Школа по готварство "Храна на Любовта"|Ще ми платиш за това|
SCRUB tap #: top rows Ключова дума|Школа по готварство "Храна на Любовта"|Ще ми платиш за това|
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP fn/c-10-grouped-search: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
GROUPED 'Белият дома':  results; rows Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|
CAP fn/c-11-grouped-book: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Пътят на пътя · Георги Георгиев · Налична · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
CAP fn/c-12-grouped-book-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Искам да прочета · Описание · Тестова анотация за нуждите  · Библиографски данни · Всички · Издателство
GROUPED book: copies lines  Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, ко , 7 екземпляра: 7 налични ,
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.50)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 19 минути" content-desc="
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря днес в 08
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекаря
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря днес в 08
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря днес в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 21 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" cont
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.50)
CAP fn/e-01-list: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 4 дни" text="след 6 дни" text="след 7 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-05-calendar-next: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-06-leaf: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.50)
WARN: Gallery not found in More
GALLERY: not loaded: text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Стар
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.50)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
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
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1154|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1352|FIELD [0888000000] focused=false y=1550|FIELD [test@] focused=true y=1748|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=431|FIELD [с. Яворец, ул. Тестова 1] focused=false y=629|FIELD [0888000000] focused=false y=827|FIELD [test@] focused=true y=1025|FIELD [] focused=false y=1911|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=509|FIELD [с. Яворец, ул. Тестова 1] focused=false y=707|FIELD [0888000000] focused=false y=905|FIELD [test@] focused=true y=1103|FIELD [] focused=false y=1881|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | с. Яворец, ул. Тестова 1 · 0888000000 · Телефон * · test@ · Имейл (ако имаш) · ВИД ЧЛЕНСТВО
JOIN minor-parent: FIELD [с. Яворец, ул. Тестова 1] focused=false y=296|FIELD [0888000000] focused=false y=427|FIELD [test@] focused=false y=625|FIELD [Родител Тестов] focused=true y=1511|FIELD [] focused=false y=2289|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
CAP join2/62-dark-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | test@ · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението
JOIN dark: FIELD [test@] focused=false y=296|FIELD [Родител Тестов] focused=true y=1137|FIELD [] focused=false y=1915|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2303][1038,2400]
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
CAP gsearch/01-home-collapsed: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
SEARCH 'кога работи библиотеката': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: content-desc="Петък, 18 декември 2026 г., след 4 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Напомни ми" text="Маршрут" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
SEARCH 04-qa-library-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Контакти] cx=293 (27% of W) bounds=(85, 722, 502, 775)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
SEARCH 06-qa-chairman-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[СТРАНИЦИ] cx=208 (19% of W) bounds=(116, 530, 300, 564)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
SEARCH result rows: rows 10, without text 0
CAP gsearch/09-results-dark: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
CAP gsearch/ss-01-typed: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN typed: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 294, 1080, 452) → list bottom 452 above the keyboard (not covered); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. » above the keyboard
CAP gsearch/ss-02-after-search-key: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN after the Search key: IME mInputShown=false; keyboard top ; COVER: keyboard top unknown; list (0, 294, 1080, 452); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. »; editor action: 12-13 22:13:29.940 15212 15212 W PCIME   : editor action 3 ok=true field imeOptions=33554435
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH SCREEN: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30f49_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30f49_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 73 screens analysed, 0 dumps failed; totals MISSING=6 DOUBLE=0 SAME-LABEL=3 SMALL(<48dp)=68
== MISSING: 6 distinct
   View@[0,2120][1080,2127]  [1 screens: tab-news-2]
   View@[0,673][1001,752]  [1 screens: c-09-scrub-tap-YA]
   View@[862,2311][1059,2400]  [1 screens: b-10-off-shelf]
   View@[42,2091][1038,2127]  [1 screens: e-02-list-2]
   View@[42,361][1038,424]  [1 screens: e-03-list-3]
   EditText@[84,2289][996,2400]  [1 screens: 54-minor-parent]
== SMALL: 30 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [4 screens: e-02-list-2, e-03-list-3, tab-home, tab-news-2]
   'Библиотека'  [3 screens: e-02-list-2, e-03-list-3, tab-news-2]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Народен обичай'  [2 screens: e-02-list-2, e-03-list-3]
   ''  [2 screens: e-02-list-2, e-03-list-3]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запазени'  [1 screens: tab-news-2]
   'Снимки от сайта'  [1 screens: tab-more-2]
   'Гласът на реката, Петър Георги'  [1 screens: c-02-shelf]
   'Забравеният морето — том 3, Ан'  [1 screens: c-02-shelf]
   'Черният изгрева, Веска Здравко'  [1 screens: c-02-shelf]
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 5768 мс, последен 5768 мс | Пълно показване: медиана 5768 мс, последно 5768 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 5768 мс, последен 5768 мс" text="Пълно показване: медиана 5768 мс, последно 5768 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3923']): 489 in 145 groups
      83  W/Codec2Client: query -- param skipped: index = #.
      63  W/ColorUtils: expected specified color aspects (#:#:#:#)
      32  W/HWUI: Image decoding logging dropped!
      25  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@c#ffc
      21  E/MediaCodec: Media Quality Service not found.
      21  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      21  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      13  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@baad#be
       4  E/BLASTBufferQueue: [VRI[Изскачащ прозорец]##](f:#,a:#) Applying pending transactions on dtor #
       3  W/BasicSecureTextField: 	at uy#.d(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Missing inline cache for void rw#.u()
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at fj#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/BasicSecureTextField: 	at ds#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/BasicSecureTextField: 	at pf#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/BasicSecureTextField: 	at hu#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/BasicSecureTextField: 	at hu#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/BasicSecureTextField: 	at jm#.d(Unknown Source:#)
       2  W/BasicSecureTextField: 	at rf#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3923']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 92
   skipped-frames events=92 max=157 total=3980
== Davey: 368
   davey events=368 max=4338ms median=864ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30f50_26

```
part w30f50_26; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1806 ms
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.50)
CAP fn/tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP fn/tab-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Сканирай · Читателска карта
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-news-2: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=25 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.50)
CRAWL home page 0: 4 targets: Всички|Книги|Новини|Събития|
CRAWL home/0 'Всички' @ 151 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/0 'Книги' @ 382 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/0 'Новини' @ 617 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/0 'Събития' @ 882 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home page 1: 5 targets: Всички|Книги|Новини|Събития|Библиотека|
CRAWL home/1 'Библиотека' @ 540 649 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки ж; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 1 targets: Книги в библиотеката|
CRAWL home/2 'Книги в библиотеката' @ 540 1583 → app; back arrow no; tabs hidden; content-desc="Книги в библиотеката" content-desc="Затвори" text="1 / 4  ·  Книги в библиотеката" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/3 'Дъхът на спомените — том 3' @ 194 594 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Гласът на реката' @ 536 594 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки ж; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Забравеният морето — том 3' @ 878 594 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки ж; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Пътят на пътя' @ 194 1267 → app; back arrow no; tabs hidden; content-desc="Книги в библиотеката" content-desc="Затвори" text="1 / 4  ·  Книги в библиотеката" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1267 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1267 → app; back arrow yes; tabs hidden; text="търсене ту търсене ту" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/3 'Място 1' @ 230 1894 → app; back arrow yes; tabs hidden; text="търсене ту търсене д" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/3 'Място 2' @ 636 1894 → app; back arrow yes; tabs hidden; text="търсене търсене ту й" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home/3 'Място 3' @ 962 1894 → app; back arrow yes; tabs hidden; text="търсене търсене търсене ш" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL home page 4: 5 targets: Всички|Книги|Новини|Събития|Библиотека|
WARN: tab bar not reached
CRAWL my page 0: 7 targets: Всички|Книги|Новини|Събития|Изчисти|търсене ту търсене ту|търсене|
CRAWL my/0 'Всички' @ 151 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Книги' @ 382 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Новини' @ 617 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Събития' @ 882 324 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'Изчисти' @ 951 477 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'търсене ту търсене ту' @ 540 613 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my/0 'търсене' @ 540 760 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
WARN: tab bar not reached
WARN: tab bar not reached
CRAWL my page 1: 5 targets: Всички|Книги|Новини|Събития|Библиотека|
CRAWL my/1 'Библиотека' @ 540 649 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки ж; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 0 targets: 
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Дари спомен' @ 540 323 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Документи и архив' @ 540 475 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Извези шевица' @ 540 745 → app; back arrow yes; tabs hidden; text="7200+" text="Тома в библиотеката" text="2" text="Активни групи" text="Нашата мисия" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Старият вестник' @ 540 897 → app; back arrow yes; tabs hidden; text="Старият вестник" text="Юбилеен вестник · 1959" text="Двадесет статии от юбилейния вестник — докосни, за да прочетеш. След първото отваряне се четат и без връзка." t; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; text="7200+" text="Тома в библиотеката" text="2" text="Активни групи" text="Нашата мисия" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; text="7200+" text="Тома в библиотеката" text="2" text="Активни групи" text="Нашата мисия" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1775 → app; back arrow yes; tabs hidden; text="Година на основаване" text="Години история" text="7200+" text="Тома в библиотеката" text="2" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.50 (2001000)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 9 targets: Календар|Търси в новините|Всички|Запазени|Библиотека|Събитие|БИБЛИОТЕКА  ·  25 ноември 2026 г.|СЪБИТИЕ  ·  20 ноември 2026 г.|Запази: Деня на християнското семейство|
CRAWL news/0 'Календар' @ 790 305 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Търси в новините' @ 540 465 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 151 614 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Запазени' @ 437 614 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 775 614 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 38 targets opened; left the app: 0; FATAL lines 0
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
CAP fn/c-03-shelf-2: targets=46 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=24 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-04-back-to-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
SCRUBBER bounds [1001 682 1080 2053]; node: content-desc="Азбучен показалец"
CAP fn/c-05-scrubber: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
CAP fn/c-06-scrub-tap-M: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap М: top rows Всичко|Заглавие|Автор|
SCRUB DRAG В → П (a 5 s swipe, the shot at ~3 s)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Всичко|Заглавие|Автор|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
SCRUB tap #: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP fn/c-10-grouped-search: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED 'Белият дома': 1 results; rows Белият дома|
CAP fn/c-11-grouped-book: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/c-12-grouped-book-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED book: copies lines  1 резултат  ·  7 екземпляра  ·  данни от InvLib към 09.12.2026 , 7 екземпляра · 5 на рафта  ·  1955 · книга · краеведски ,
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.50)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 27 минути" content-desc="
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря днес в 08
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекаря
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря днес в 08
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря днес в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря днес в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 29 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" cont
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.50)
CAP fn/e-01-list: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 19 дни" text="след 22 дни" text="след 26 дни" ]; month headers [text="Януари 2027" ]
CAP fn/e-02-list-2: targets=19 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=45 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=45 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=84 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-05-calendar-next: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=84 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-06-leaf: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Събота, 2 януари 2027 г., Де · Блага Димитрова · НЧ „Васил Левски – 1922“, пл · 105 г. от рождението на Благ · Добави в календара · Напомни ми
CAP fn/e-07-leaf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Събота, 2 януари 2027 г., Де · Блага Димитрова · НЧ „Васил Левски – 1922“, пл · 105 г. от рождението на Благ · Добави в календара · Напомни ми
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.50)
WARN: Gallery not found in More
GALLERY: not loaded: text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Стар
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.50)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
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
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1112|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1310|FIELD [0888000000] focused=false y=1508|FIELD [test@] focused=true y=1706|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=401|FIELD [0888000000] focused=false y=599|FIELD [test@] focused=true y=797|FIELD [] focused=false y=1683|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=353|FIELD [0888000000] focused=false y=551|FIELD [test@] focused=true y=749|FIELD [] focused=false y=1527|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=574|FIELD [с. Яворец, ул. Тестова 1] focused=false y=772|FIELD [0888000000] focused=false y=970|FIELD [test@] focused=false y=1168|FIELD [Родител Тестов] focused=true y=2054|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=13 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
CAP join2/63-dark-3: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов
JOIN dark: FIELD [Родител Тестов] focused=true y=939|FIELD [] focused=false y=1717|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2105][1038,2274]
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
CAP gsearch/01-home-collapsed: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 116, 806, 182)
CAP gsearch/02-expanded-empty: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 116, 806, 182); IME mInputShown=true
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 461, 419, 495)|[Източник: Библиотека] cx=312 (28% of W) bounds=(85, 713, 539, 766)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома във фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома във фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години пр
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=false
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=1 […читалище „Васил Левски – 1922] | е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer absent; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[СТРАНИЦИ] cx=210 (19% of W) bounds=(116, 465, 304, 499)|
    texts: text="е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="За нас" text="…читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител на образованието, културата и народната традиция в с.…" 
SEARCH 06-qa-chairman-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[СТРАНИЦИ] cx=210 (19% of W) bounds=(116, 465, 304, 499)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH result rows: rows 2, without text 0
CAP gsearch/09-results-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/10-qa-dark: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/11-collapsed-dark: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
WARN: tab bar not reached
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
WARN: tab bar not reached
SEARCH SCREEN: no „Търсене“ in the top bar: content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="С
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30f50_26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30f50_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 72 screens analysed, 0 dumps failed; totals MISSING=9 DOUBLE=0 SAME-LABEL=2 SMALL(<48dp)=80
== MISSING: 8 distinct
   View@[1045,222][1080,348]  [2 screens: e-02-list-2, e-03-list-3]
   View@[42,231][1038,245]  [1 screens: tab-more-2]
   View@[0,608][1001,689]  [1 screens: c-09-scrub-tap-YA]
   View@[860,2246][1059,2274]  [1 screens: b-10-off-shelf]
   View@[1045,390][1080,516]  [1 screens: e-01-list]
   View@[42,296][1038,359]  [1 screens: e-02-list-2]
   View@[84,2249][473,2274]  [1 screens: 62-dark-2]
   View@[494,2249][948,2274]  [1 screens: 62-dark-2]
== SMALL: 37 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [4 screens: e-02-list-2, e-03-list-3, tab-home, tab-news-2]
   ''  [4 screens: 62-dark-2, b-10-off-shelf, e-02-list-2, tab-more-2]
   'Библиотека'  [3 screens: e-02-list-2, e-03-list-3, tab-news-2]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Народен обичай'  [2 screens: e-02-list-2, e-03-list-3]
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запазени'  [1 screens: tab-news-2]
   'Гласът на реката, Петър Георги'  [1 screens: c-02-shelf]
contact sheets: 17 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: tab bar not reached
WARN: Settings not found
APP W/E lines (pids ['5188']): 58 in 17 groups
       9  W/IInputConnectionWrapper: getTextAfterCursor on inactive InputConnection
       9  W/IInputConnectionWrapper: getSelectedText on inactive InputConnection
       9  W/IInputConnectionWrapper: endBatchEdit on inactive InputConnection
       6  E/ResourceType: Style contains key with bad entry: #
       5  W/IInputConnectionWrapper: beginBatchEdit on inactive InputConnection
       5  W/IInputConnectionWrapper: getTextBeforeCursor on inactive InputConnection
       4  W/IInputConnectionWrapper: setComposingRegion on inactive InputConnection
       2  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       1  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       1  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/zygote64: Long wait of #.#ms for Thread[#,tid=#,Native,Thread*=#,peer=#,"Jit thread pool worker thread #"] suspension!
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=b#a#ec-#d#a-#d#-#d-#ebea#a, generation=#)
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       1  W/GoogleApiManager: The service for z# is not available: mx#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       1  W/ConnectionStatusConfig: Dynamic lookup for intent failed for action: com.google.android.gms.chimera.container.moduleinstall.ModuleInst
       1  W/GmsClient: unable to connect to service: com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.STAR
contact sheets: 17 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5188']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=38 total=105
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30f50_36x

```
part w30f50_36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3972 ms
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.50)
CAP fn/tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP fn/tab-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 г. · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-news-2: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=26 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.50)
CRAWL home page 0: 10 targets: Изпрати честитка|Скрий поздрава|Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home/0 'Изпрати честитка' @ 839 487 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Честитка от Яворец" text="Картичката се създава на телефона и излиза от н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Скрий поздрава' @ 965 487 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Лента за търсене' @ 540 677 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 678 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 449 1189 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1790 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1811 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1811 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1790 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2090 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 12 targets: БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/1 '18–23' @ 409 1380 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., след 5 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1351 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Към каталога' @ 902 1682 → app; back arrow no; tabs visible; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Дъхът на спомените — том 3' @ 194 1986 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Гласът на реката' @ 536 1986 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., след 5 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Забравеният морето — том 3' @ 878 1986 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: Всички|18–23|20|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/2 'Пътят на пътя' @ 194 1881 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Огънят на здрача' @ 536 1881 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪСТАВИ" text=" · 14 ноември 2026 г." text="20 години - Празник на райската ябълка в с. Хрищени" text="Сканирай" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на любовта' @ 878 1881 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 09.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 10 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|
CRAWL home/3 'Място 1' @ 230 1715 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 2' @ 636 1715 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Място 3' @ 962 1715 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 09.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 10 targets: Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|СЪБИТИЕ  ·  27 септември 2026 г.|СЪБИТИЕ  ·  26 септември 2026 г.|
CRAWL home/4 'СЪБИТИЕ  ·  16 октомври 2026 г.' @ 540 1485 → app; back arrow yes; tabs hidden; content-desc="Световен ден на хляба! &#127838;&#129747;&#129366;" text="СЪБИТИЕ  ·  16 октомври 2026 г." text="Световен ден на хляба! &#127838;&#129747;&#129366;" text="Х; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'СЪБИТИЕ  ·  27 септември 2026 г.' @ 540 1770 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 09.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'СЪБИТИЕ  ·  26 септември 2026 г.' @ 540 2020 → app; back arrow yes; tabs hidden; content-desc="Празника „38 читалища. Един ден. Една общност.“, който се проведе в парк „Градище“." text="СЪБИТИЕ  ·  27 септември 2026 г." text="Празника „38 читалища. Ед; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1112 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1264 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="В коя година: „Решение за собствена сграда“?" text="1927" text="1936" text="1947" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1534 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1686 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1838 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.50 (2001000)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 370 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 150 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 440 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 53 targets opened; left the app: 0; FATAL lines 0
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
FILTERS (state after the checks above): Само налични=true;книга=false;видеодокумент=false;картографско издание=false;друго=false;електронен документ=false;графично издание=false;аудиодокумент=false;продължаващо издание=false;патент/стандарт=false;нотно издание=false;Общ отдел=false;Философия. Психология=false;Религия=false;Обществени науки=false;Природни науки=false;Приложни науки. Техника=false;Изкуство. Спорт=false;Език. Литература=fa; content-desc="Манипулатор за преместване с плъзгане" text="Филтри" text="Без филтри" text="Само налични" text="Вид документ" text="книга" text="видеодокумент" text="картографско издание" text="друго" text="електронен документ" text="графично издание" text="аудиодокумент" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. Психология" text="Религия" text="Обществени науки" text="Природни науки" text="Приложни науки. Техник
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
SCRUB tap М: top rows Всичко|Заглавие|Автор|
SCRUB DRAG В → П (motionevent, held at 1040,1523 for the shot)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Всичко|Заглавие|Автор|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Ключова дума|Школа по готварство "Храна на Любовта"|Ще ми платиш за това|
SCRUB tap #: top rows Ключова дума|Школа по готварство "Храна на Любовта"|Ще ми платиш за това|
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP fn/c-10-grouped-search: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
GROUPED 'Белият дома':  results; rows Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|СЪБИТИЕ  ·  27 септември 2026 г.|
CAP fn/c-11-grouped-book: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Далечният морето · Анета Пенчева · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/c-12-grouped-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Далечният морето · Анета Пенчева · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
GROUPED book: copies lines  Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, ко ,
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.50)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 18 минути" content-desc="
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекаря
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 20 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" cont
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.50)
CAP fn/e-01-list: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 4 дни" text="след 6 дни" text="след 7 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=51 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-05-calendar-next: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-06-leaf: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.50)
WARN: Gallery not found in More
GALLERY: not loaded: text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Стар
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.50)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Стандартен · Палитра · Яворец · Яворец · Злато и жито · Левски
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
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1154|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1352|FIELD [0888000000] focused=false y=1550|FIELD [test@] focused=true y=1748|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=440|FIELD [0888000000] focused=false y=638|FIELD [test@] focused=true y=836|FIELD [] focused=false y=1722|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=302|FIELD [с. Яворец, ул. Тестова 1] focused=false y=500|FIELD [0888000000] focused=false y=698|FIELD [test@] focused=true y=896|FIELD [] focused=false y=1674|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | с. Яворец, ул. Тестова 1 · 0888000000 · Телефон * · test@ · Имейл (ако имаш) · ВИД ЧЛЕНСТВО
JOIN minor-parent: FIELD [с. Яворец, ул. Тестова 1] focused=false y=296|FIELD [0888000000] focused=false y=424|FIELD [test@] focused=false y=622|FIELD [Родител Тестов] focused=true y=1508|FIELD [] focused=false y=2286|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов · Име на родител / настойник *
JOIN dark: FIELD [Родител Тестов] focused=true y=804|FIELD [] focused=false y=1582|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1970][1038,2234]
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
CAP gsearch/01-home-collapsed: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=1 [Търси книга, новина, събитие…] | Всички имена (6) · Изпрати честитка · Скрий поздрава · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 216, 827, 282)
CAP gsearch/02-expanded-empty: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 181, 806, 247); IME mInputShown=true
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Библиотека] cx=309 (28% of W) bounds=(85, 778, 533, 831)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома във фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома във фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години пр
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Контакти] cx=293 (27% of W) bounds=(85, 722, 502, 775)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[СТРАНИЦИ] cx=208 (19% of W) bounds=(116, 530, 300, 564)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
SEARCH result rows: rows 10, without text 0
CAP gsearch/09-results-dark: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. мъченици Тирс и Левкий · Честит имен ден на Снежана,  · Всички имена (6)
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
CAP gsearch/ss-01-typed: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN typed: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 294, 1080, 452) → list bottom 452 above the keyboard (not covered); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. » above the keyboard
CAP gsearch/ss-02-after-search-key: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN after the Search key: IME mInputShown=false; keyboard top ; COVER: keyboard top unknown; list (0, 294, 1080, 452); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. »; editor action: 12-13 22:12:33.054 15456 15456 W PCIME   : editor action 3 ok=true field imeOptions=33554435
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH SCREEN: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30f50_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30f50_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 75 screens analysed, 0 dumps failed; totals MISSING=7 DOUBLE=0 SAME-LABEL=2 SMALL(<48dp)=68
== MISSING: 7 distinct
   View@[0,2058][1080,2127]  [1 screens: tab-news-2]
   View@[42,296][1038,308]  [1 screens: tab-more-2]
   View@[0,673][1001,752]  [1 screens: c-09-scrub-tap-YA]
   View@[862,2311][1059,2400]  [1 screens: b-10-off-shelf]
   View@[84,2300][538,2400]  [1 screens: 53-org]
   View@[559,2300][974,2400]  [1 screens: 53-org]
   EditText@[84,2286][996,2400]  [1 screens: 54-minor-parent]
== SMALL: 32 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [3 screens: e-03-list-3, tab-home, tab-news-2]
   'Библиотека'  [2 screens: e-03-list-3, tab-news-2]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Тест Тестов Тестов'  [2 screens: 52-minor, 62-dark-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запазени'  [1 screens: tab-news-2]
   ''  [1 screens: tab-more-2]
   'Гласът на реката, Петър Георги'  [1 screens: c-02-shelf]
   'Забравеният морето — том 3, Ан'  [1 screens: c-02-shelf]
   'Черният изгрева, Веска Здравко'  [1 screens: c-02-shelf]
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2869 мс, последен 2869 мс | Пълно показване: медиана 2869 мс, последно 2869 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2869 мс, последен 2869 мс" text="Пълно показване: медиана 2869 мс, последно 2869 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4196']): 564 in 142 groups
     104  W/Codec2Client: query -- param skipped: index = #.
      74  W/ColorUtils: expected specified color aspects (#:#:#:#)
      38  W/HWUI: Image decoding logging dropped!
      29  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#c#
      26  E/MediaCodec: Media Quality Service not found.
      26  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      26  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      21  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      19  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      13  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#f#a#d#
       3  W/BasicSecureTextField: 	at uy#.d(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       3  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       3  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#a#d#-#-#ec-a#-#f#e, generation=#)
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Missing inline cache for void rw#.u()
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at fj#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/BasicSecureTextField: 	at ds#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       2  W/BasicSecureTextField: 	at pf#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4196']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 18
   skipped-frames events=18 max=79 total=724
== Davey: 73
   davey events=73 max=2097ms median=830ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30h36x

```
part w30h36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 23:26 EET
TZ: Sun 2026-12-13 23:26:07 EET; persist.sys.timezone Europe/Sofia
## H0. 1.2.48 (1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh install, the main widget
installed base: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510;  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
device date now: Fri Dec 25 10:00:03 EET 2026
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3085 ms
PIN main dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets widget, 4 wide by 2 high Due dates, the next event and a quick scan" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="
## H-b48-dec25. Clock 122510002026.00 (Europe/Sofia): Home, a book, Contacts, the widget
device date now: Fri Dec 25 10:00:02 EET 2026
HOURS b48-dec25 home (device Fri 25 Dec 10:00 EET): text="Читалище · Отворено до 16:00 · библиотеката до 12:00" 
    home nodes: [Читалище · Отворено до 16:00 · библиотеката до 12:00] y=1944-1981 h=37 x=42-1034|
HOURS b48-dec25 book: text="Отворено до 12:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Отворено до 12:00] y=663-700 h=37 x=426-781|[Библиотека] y=1792-1836 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=1961-2133 h=172 x=53-1027|
HOURS b48-dec25 contacts: [Работно време] y=908-952 h=44 x=195-494|[Читалище] y=968-1012 h=44 x=195-392|[Отворено до 16:00] y=1017-1054 h=37 x=195-550|[Понеделник – четвъртък: 08:00 – 16:30] y=1064-1171 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1181-1230 h=49 x=195-637|[Събота – неделя: почивен ден] y=1240-1289 h=49 x=195-836|[Библиотека] y=1336-1380 h=44 x=195-421|[Отворено до 12:00] y=1385-1422 h=37 x=195-550|[Понеделник – петък: 08:00 – 12:00] y=1432-1481 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-494|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:00] y=957-994 h=37 x=195-550|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Отворено до 12:00] y=1325-1362 h=37 x=195-550|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
HOLIDAY b48-dec25: Home/book/Contacts mention „празник“: b48-dec25-home.xml 
nudge: Broadcast completed: result=0
WIDGET hol-b48-dec25: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET hol-b48-dec25: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 94 1013 708]; texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|„Празник на пелина“|декември 2026|Блага Димитров
WIDGET hol-b48-dec25: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET b48-dec25 texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|„Празник на пелина“|декември 2026|Блага Димитрова|2 януари 2027|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
WIDGET b48-dec25 holiday line: text="Отворено до 16:00" 
device date now: Wed Dec 23 10:00:02 EET 2026
## DT-b48-bg. Date formats: book pages, events list, a leaf ([bg-BG])
DATES b48-bg book pages:
DATES bg short NEW „05.12.2026“: 4 × — «09.12.2026»×4
DATES b48-bg events list:
DATES: none found
DATES b48-bg event leaf:
DATES bg long OLD (no „г.“): 2 × — «2 януари 2027»×2
DATES b48-bg news list:
DATES bg long NEW „5 декември 2026 г.“: 1 × — «25 ноември 2026 г.»×1
DATES bg long OLD (no „г.“): 3 × — «25 ноември 2026»×1; «20 ноември 2026»×1; «14 ноември 2026»×1
## H1. adb install -r of 1.2.49 over 1.2.48 (the widget stays)
adb install -r: Success; now:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
first launch of 1.2.49: FATAL(any process)=0 of the app=0 ANR=0
## H-n49-dec25. Clock 122510002026.00 (Europe/Sofia): Home, a book, Contacts, the widget
device date now: Fri Dec 25 10:00:03 EET 2026
HOURS n49-dec25 home (device Fri 25 Dec 10:00 EET): text="Читалище · Затворено · отваря във вторник в 08:00" 
    home nodes: [Читалище · Затворено · отваря във вторник в 08:00] y=1986-2023 h=37 x=42-981|
HOURS n49-dec25 book: text="Затворено · отваря във вторник в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря във вторник в 08:00] y=690-727 h=37 x=426-950|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=1683-1855 h=172 x=53-1027|
HOURS n49-dec25 contacts: [Работно време] y=1083-1127 h=44 x=195-494|[Затворено · отваря във вторник в 08:00] y=1201-1322 h=121 x=395-671|[Понеделник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1338-1443 h=105 x=95-985|[Вторник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1443-1548 h=105 x=95-985|[Сряда — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1548-1653 h=105 x=95-985|[Четвъртък — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1653-1758 h=105 x=95-985|[Събота — читалище: почивен ден; библиотека: почивен ден] y=1863-1968 h=105 x=95-985|[Днес е официален празник — читалището и библиотеката не работят.] y=2099-2199 h=100 x=179-969|
    contacts after a short scroll: [Работно време] y=676-720 h=44 x=195-494|[Затворено · отваря във вторник в 08:00] y=794-915 h=121 x=395-671|[Понеделник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=931-1036 h=105 x=95-985|[Вторник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1036-1141 h=105 x=95-985|[Сряда — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1141-1246 h=105 x=95-985|[Четвъртък — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1246-1351 h=105 x=95-985|[Събота — читалище: почивен ден; библиотека: почивен ден] y=1456-1561 h=105 x=95-985|[Днес е официален празник — читалището и библиотеката не работят.] y=1692-1792 h=100 x=179-969|
HOLIDAY n49-dec25: Home/book/Contacts mention „празник“: n49-dec25-contacts.xml n49-dec25-home.xml 
nudge: Broadcast completed: result=0
WIDGET hol-n49-dec25: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET hol-n49-dec25: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 94 1013 708]; texts: Читалище Яворец|Затворено · вт. 08:00|Читалище · Затворено · отваря във вторник в 08:00|Сканирай|Каталог|Предстоящи събития|„Празник на пелина“|дек
WIDGET hol-n49-dec25: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET n49-dec25 texts: Читалище Яворец|Затворено · вт. 08:00|Читалище · Затворено · отваря във вторник в 08:00|Сканирай|Каталог|Предстоящи събития|„Празник на пелина“|декември 2026|Блага Димитрова|2 януари 2027 г.|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
WIDGET n49-dec25 holiday line: text="Затворено · вт. 08:00" 
## H-n49-dec24. Clock 122410002026.00 (Europe/Sofia): Home, a book, Contacts, the widget
device date now: Thu Dec 24 10:00:02 EET 2026
HOURS n49-dec24 home (device Thu 24 Dec 10:00 EET): text="Читалище · Затворено · отваря във вторник в 08:00" 
    home nodes: [Читалище · Затворено · отваря във вторник в 08:00] y=1690-1727 h=37 x=42-981|
HOURS n49-dec24 book: text="Затворено · отваря във вторник в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря във вторник в 08:00] y=690-727 h=37 x=426-950|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=1683-1855 h=172 x=53-1027|
HOURS n49-dec24 contacts: [Работно време] y=1103-1147 h=44 x=195-494|[Затворено · отваря във вторник в 08:00] y=1221-1342 h=121 x=328-638|[Понеделник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1358-1463 h=105 x=95-985|[Вторник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1463-1568 h=105 x=95-985|[Сряда — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1568-1673 h=105 x=95-985|[Петък — читалище: от 08:00 до 16:00; библиотека: от 08:00 до 12:00] y=1778-1883 h=105 x=95-985|[Събота — читалище: почивен ден; библиотека: почивен ден] y=1883-1988 h=105 x=95-985|[Днес е официален празник — читалището и библиотеката не работят.] y=2119-2219 h=100 x=179-969|
    contacts after a short scroll: [Работно време] y=674-718 h=44 x=195-494|[Затворено · отваря във вторник в 08:00] y=792-913 h=121 x=328-638|[Понеделник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=929-1034 h=105 x=95-985|[Вторник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1034-1139 h=105 x=95-985|[Сряда — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1139-1244 h=105 x=95-985|[Петък — читалище: от 08:00 до 16:00; библиотека: от 08:00 до 12:00] y=1349-1454 h=105 x=95-985|[Събота — читалище: почивен ден; библиотека: почивен ден] y=1454-1559 h=105 x=95-985|[Днес е официален празник — читалището и библиотеката не работят.] y=1690-1790 h=100 x=179-969|
HOLIDAY n49-dec24: Home/book/Contacts mention „празник“: n49-dec24-contacts.xml n49-dec24-home.xml 
nudge: Broadcast completed: result=0
WIDGET hol-n49-dec24: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET hol-n49-dec24: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 94 1013 708]; texts: Читалище Яворец|Затворено · вт. 08:00|Читалище · Затворено · отваря във вторник в 08:00|Сканирай|Каталог|Предстоящи събития|„Празник на пелина“|дек
WIDGET hol-n49-dec24: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET n49-dec24 texts: Читалище Яворец|Затворено · вт. 08:00|Читалище · Затворено · отваря във вторник в 08:00|Сканирай|Каталог|Предстоящи събития|„Празник на пелина“|декември 2026|Блага Димитрова|2 януари 2027 г.|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
WIDGET n49-dec24 holiday line: text="Затворено · вт. 08:00" 
## H-n49-dec23. Clock 122310002026.00 (Europe/Sofia): Home, a book, Contacts, the widget
device date now: Wed Dec 23 10:00:02 EET 2026
HOURS n49-dec23 home (device Wed 23 Dec 10:00 EET): text="Читалище · Отворено до 16:30 · библиотеката до 12:00" 
    home nodes: [Читалище · Отворено до 16:30 · библиотеката до 12:00] y=1807-1844 h=37 x=42-1030|
HOURS n49-dec23 book: text="Отворено до 12:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Отворено до 12:00] y=690-727 h=37 x=426-781|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=1683-1855 h=172 x=53-1027|
HOURS n49-dec23 contacts: [Работно време] y=1352-1396 h=44 x=195-494|[Отворено до 16:30] y=1470-1549 h=79 x=382-665|[Отворено до 12:00] y=1470-1549 h=79 x=686-969|[Понеделник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1565-1670 h=105 x=95-985|[Вторник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1670-1775 h=105 x=95-985|[Сряда, днес — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1775-1880 h=105 x=95-985|[Четвъртък — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1880-1985 h=105 x=95-985|[Петък — читалище: от 08:00 до 16:00; библиотека: от 08:00 до 12:00] y=1985-2090 h=105 x=95-985|[Събота — читалище: почивен ден; библиотека: почивен ден] y=2090-2195 h=105 x=95-985|
    contacts after a short scroll: [Работно време] y=942-986 h=44 x=195-494|[Отворено до 16:30] y=1060-1139 h=79 x=382-665|[Отворено до 12:00] y=1060-1139 h=79 x=686-969|[Понеделник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1155-1260 h=105 x=95-985|[Вторник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1260-1365 h=105 x=95-985|[Сряда, днес — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1365-1470 h=105 x=95-985|[Четвъртък — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00] y=1470-1575 h=105 x=95-985|[Петък — читалище: от 08:00 до 16:00; библиотека: от 08:00 до 12:00] y=1575-1680 h=105 x=95-985|[Събота — читалище: почивен ден; библиотека: почивен ден] y=1680-1785 h=105 x=95-985|
HOLIDAY n49-dec23: Home/book/Contacts mention „празник“: 
nudge: Broadcast completed: result=0
WIDGET hol-n49-dec23: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET hol-n49-dec23: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 94 1013 708]; texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 202
WIDGET hol-n49-dec23: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET n49-dec23 texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Нова година|21–23 декември 2026|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
WIDGET n49-dec23 holiday line: text="Отворено до 16:30" 
## DT-n49-bg. Date formats: book pages, events list, a leaf ([bg-BG])
DATES n49-bg book pages:
DATES bg short NEW „05.12.2026“: 4 × — «09.12.2026»×4
DATES n49-bg events list:
DATES: none found
DATES n49-bg event leaf:
DATES: none found
DATES n49-bg news list:
DATES bg long NEW „5 декември 2026 г.“: 4 × — «25 ноември 2026 г.»×2; «20 ноември 2026 г.»×1; «14 ноември 2026 г.»×1
## DT-n49-en. Date formats: book pages, events list, a leaf ([en-US])
DATES n49-en book pages:
DATES en short NEW „5 Dec 2026“: 5 × — «9 Dec 2026»×5
DATES n49-en events list:
DATES: none found
DATES n49-en event leaf:
DATES en long NEW „5 December 2026“: 2 × — «2 January 2027»×2
DATES en day month NEW „5 Dec“: 2 × — «2 Jan»×2
DATES n49-en news list:
DATES bg long NEW „5 декември 2026 г.“: 1 × — «25 ноември 2026 г.»×1
DATES en long NEW „5 December 2026“: 3 × — «25 November 2026»×1; «20 November 2026»×1; «14 November 2026»×1
DATES en day month NEW „5 Dec“: 3 × — «25 Nov»×1; «20 Nov»×1; «14 Nov»×1
## L-n49. Loans with the demo sign-in (devDebug: devDebug 1.2.49 9c44146 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key))
installed: devDebug 1.2.49 9c44146 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.49-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1932 enabled=true class=android.view.View bounds=(63, 1864, 1017, 2001); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[495,1906][586,1959]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,112][261,182]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
LOANS n49: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="Взета на 13.11.2026" text="Срокът изтече на 20.12.2026" text="просрочена с 3 дни" text="Удължавана 2 пъти" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Демо заглавие (наближава срок)" text="Демо автор" text="Взета на 25.11.2026" text="Връщане: 25.12.2026" text="остават 2 дни" text="В петък библиотеката не работи — върни книгата до днес 12:00" text="Удължавана 1 път" text="Удължи срока" text="Под игото" text="Иван Вазов" text="Взета на 09.12.2026" text="Връщане: 30.12.2026" text="остават 7 дни" text="Удължи срока" con
DATES n49 loans:
DATES bg short NEW „05.12.2026“: 12 × — «13.11.2026»×2; «20.12.2026»×2; «25.11.2026»×2; «25.12.2026»×2; «09.12.2026»×2; «30.12.2026»×2
DATES n49 Home (the loan card):
DATES bg long NEW „5 декември 2026 г.“: 1 × — «11 ноември 2026 г.»×1
DATES n49 history:
DATES bg short NEW „05.12.2026“: 12 × — «23.12.2026»×3; «24.10.2026»×1; «23.11.2026»×1; «23.04.2026»×1; «23.05.2026»×1; «20.12.2026»×1
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-12-23 08:07 UTC
device date now: Sun Dec 13 21:43:28 UTC 2026
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30h36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30h36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Първи старт след обновяването | Първи кадър 3183 мс, пълно показване 3464 мс | Студен старт · 6 | Първи кадър: медиана 2223 мс, последен 2481 мс | Пълно показване: медиана 2701 мс, последно 2931 мс | Топъл старт · 2 | Пър
DIAG SCREEN (scrolled): text="Пълно показване: медиана 2701 мс, последно 2931 мс" text="Топъл старт · 2" text="Първи кадър: медиана 842 мс, последен 320 мс" text="Насечени кадри по екрани" text="event: 3,2 % от 31 кадъра · най-бавен 242 мс" text="CPU време на кадъра (без видеокартата): средно 251 мс, най-бавен 569 мс" text="home: 0,3 % от 1043 кадъра · най-бавен 1321 мс" text="CPU време на кадъра (без видеокартата): средно 344 мс, най-бавен 1739 мс" text="book: 0,0 % от 130 кадъра · най-бавен 951 мс" text="CPU време на кадъра (без видеокартата): средно 405 мс, най-бавен 1321 мс" text="contacts: 0,0 % от 126 кадъра · най-бавен 350 мс" text="CPU време на кадъра (без видеокартата): средно 220 мс, най-бавен 605 мс" tex
APP W/E lines (pids ['4720', '5576', '6128', '6816', '7500', '7795', '8409', '9079', '10065', '10716', '10958', '11920']): 2209 in 132 groups
     564  W/Codec2Client: query -- param skipped: index = #.
     396  W/ColorUtils: expected specified color aspects (#:#:#:#)
     168  W/HWUI: Image decoding logging dropped!
     141  E/MediaCodec: Media Quality Service not found.
     141  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     131  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      25  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      25  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      23  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      23  W/HWUI: Unknown dataspace #
      21  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      21  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      21  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      21  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      18  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      10  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void mh#.l()(r#-map-id-a#caa#aaf#b#f#f#e#
       4  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#b#-#-#a#c-#-#c#a#f, generation=#)
       4  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#d#d#
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4720', '5576', '6128', '6816', '7500', '7795', '8409', '9079', '10065', '10716', '11920']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 53
   skipped-frames events=53 max=111 total=3054
== Davey: 108
   davey events=108 max=2238ms median=1178ms
== NativeLink: 21
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30o36x

```
part w30o36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4798 ms
## O-phone-light. Screenshots for the owner (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
OWNER phone-light/book-01-on-shelf: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER phone-light/book-02-on-shelf-scrolled: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER phone-light/book-03-details-open: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER phone-light/book-04-off-shelf-ask-notify: front app; text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" 
OWNER phone-light/book-05-grouped-copies: front app; text="Белият дома" text="Николай Симеонов" text="Налична" text="Наличност към 09.12.2026" text="Отдел: краеведски" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" 
OWNER phone-light/book-06-grouped-scrolled: front app; text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато
OWNER phone-light/cat-01-list: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична  ·  201
OWNER phone-light/cat-02-list-scrubber: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична  ·  201
SCRUB DRAG В → Н (motionevent, held at 1040,1363 for the shot)
OWNER phone-light/cat-04-after-drag: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Най-дългият годеж" text="Жапризо, Себастиен" text="налична  ·  2007 · книга · за възрастни" text="Направи ми услуга - умри" text="Чейс, Джеймс Хадли" text="налична  ·  2002 · книга · за възрастни" text="Насле
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
OWNER phone-light/cat-05-grouped-rows: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 11 ноември 20
OWNER phone-light/home-01-top: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 20
OWNER phone-light/home-02-naj-tarseni: front app; text="Читалище · Затворено · отваря утре в 08:00" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният изгрева" text="НАЙ-ЧЕТЕНИ И НОВИ" text="За теб" content-desc="Пътят на пътя" content-desc="Огънят на здрача" content-desc="Дъхът на любовта" content-desc="Забравеният звездите" text="ВИТРИНА" 
HOME ranking:  Най-търсени , Място 1 , Място 2 , Място 3 ,
OWNER phone-light/more-01: front app; text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" 
OWNER phone-light/more-02-scrolled: front app; text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text="Пет въпроса всеки ден" text="ПРИЛОЖЕНИЕ
OWNER phone-light/more-03-end: front app; text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text="Пет въпроса всеки ден" text="ПРИЛОЖЕНИЕ
OWNER phone-light/settings-01-title-expanded: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Яворец" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Черно (OLED)" text="Чисто черен фон в тъмната тема — пести батерия на OLED екрани" text="Цветове от тапета" 
OWNER phone-light/settings-02-title-collapsing: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Яворец" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Черно (OLED)" text="Чисто черен фон в тъмната тема — пести батерия на OLED екрани" text="Цветове от тапета" 
OWNER phone-light/settings-03-title-collapsed: front app; text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Черно (OLED)" text="Чисто черен фон в тъмната тема — пести батерия на OLED екрани" text="Цветове от тапета" text="Цветовете на телефона, взети от тапета, вместо тези на читалището — и в уиджета" text="Език" text="Български" text="Сезонни украси" text="
OWNER phone-light/events-01-list: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="18–23" text="ПТ–СР" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="след 5 дни" text="20" text="НД" 
OWNER phone-light/events-02-scrolled-sticky: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="18–23" text="ПТ–СР" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="след 5 дни" text="20" text="НД" 
OWNER phone-light/events-03-scrolled-sticky: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="21–23" text="ПН–СР" text="Нова година" text="Новогодишни тържества и програма в читалището." text="КОЛЕДНО" text="след 8 дни" text="ДЕК" text="„Празник на пелина“" 
OWNER phone-light/events-04-scrolled-sticky: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="Януари 2027" text="11 събития" text="2" text="СБ" text="Блага Димитрова" text="105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литературна критичка (1922–2003)." text="БИБЛИОТЕКА
OWNER phone-light/contacts-01-title-expanded: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. „9-ти септември“ 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица за контакт" text="Предсе
OWNER phone-light/contacts-02-hours-table: front app; text="Председател: Пламен Христов" content-desc="Обади се на Пламен Христов: 0897 284 168" text="0897 284 168" text="Секретар: Даниела Цвяткова" content-desc="Обади се на Даниела Цвяткова: 0878 911 273" text="0878 911 273" text="Имейл" text="chitalishte_yavorec@abv.bg" text="Работно време" text="ЧИТАЛИЩЕ" text="Затворено · отваря утре в 08:00" text="БИБЛИОТЕКА" text="Затворено 
OWNER phone-light/documents-01-title-expanded: front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за народните читалища на председателя, секретаря и членовете на настоятелството — подадени на 14 май 2026 г. Никой от декларираните не участва в търговски дружества или юридически лица с нестопанска цел, нито има час
OWNER phone-light/documents-02-title-collapsed: front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за народните читалища на председателя, секретаря и членовете на настоятелството — подадени на 14 май 2026 г. Никой от декларираните не участва в търговски дружества или юридически лица с нестопанска цел, нито има час
OWNER phone-light/messages-01-title-expanded: front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
OWNER phone-light/messages-02-scrolled: front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
OWNER phone-light/gal-01-albums: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="6 снимки" content-desc="Назад" text="Галерия" 
OWNER phone-light/gal-02-albums-title-collapsed: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Галерия" 
OWNER phone-light/gal-03-album-before: front app; text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл „Яворски хлапета“" content-desc="Фолклорна група „Явор“" content-desc="Клуб за народни танци" content-desc="Основоположници на ТКЗС" c
GALLERY OPEN (phone-light): PICK3: 146 frames, motion in frames 62-94 (diffs 0, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 164, 0, 0, 0, 0, 40, 0, 0, 0, 0, 0, 0, 44, 0, 0, 0, 0, 0, 0, 0, 0, 0, 8, 0); picked ['f062.jpg', 'f079.jpg', 'f095.jpg']
OWNER phone-light/gal-05-photo-after: front app; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта" content-desc="За снимката" 
OWNER phone-light/gal-07-back-in-album: front app; text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл „Яворски хлапета“" content-desc="Фолклорна група „Явор“" content-desc="Клуб за народни танци" content-desc="Основоположници на ТКЗС" c
OWNER phone-light/my-01-guest: front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" text="Искам да прочета" text="Книги, които искаш да вземеш" text="Моето членство" text="Статус и вали
OWNER phone-light: FATAL(any process)=0 of the app=0 ANR=0
## O-phone-dark. Screenshots for the owner (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
OWNER phone-dark/book-01-on-shelf: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER phone-dark/book-02-on-shelf-scrolled: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER phone-dark/book-03-details-open: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER phone-dark/book-04-off-shelf-ask-notify: front app; text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" 
OWNER phone-dark/book-05-grouped-copies: front app; text="Белият дома" text="Николай Симеонов" text="Налична" text="Наличност към 09.12.2026" text="Отдел: краеведски" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" 
OWNER phone-dark/book-06-grouped-scrolled: front app; text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато
OWNER phone-dark/cat-01-list: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична  ·  201
OWNER phone-dark/cat-02-list-scrubber: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична  ·  201
SCRUB DRAG В → Н (motionevent, held at 1040,1363 for the shot)
OWNER phone-dark/cat-04-after-drag: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Най-дългият годеж" text="Жапризо, Себастиен" text="налична  ·  2007 · книга · за възрастни" text="Направи ми услуга - умри" text="Чейс, Джеймс Хадли" text="налична  ·  2002 · книга · за възрастни" text="Насле
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
OWNER phone-dark/cat-05-grouped-rows: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 11 ноември 20
OWNER phone-dark/home-01-top: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 20
OWNER phone-dark/home-02-naj-tarseni: front app; text="БИБЛИОТЕКА" text="Нови постъпления" text="Към каталога" text="Читалище · Затворено · отваря утре в 08:00" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният изгрева" text="НАЙ-ЧЕТЕНИ И НОВИ" text="За теб" content-desc="Пътят на пътя" content-desc="Огънят на здрача" content-desc="Дъхът н
HOME ranking:  Най-търсени , Място 1 , Място 2 , Място 3 ,
OWNER phone-dark/more-01: front app; text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" 
OWNER phone-dark/more-02-scrolled: front app; text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text="Пет въпроса всеки ден" text="ПРИЛОЖЕНИЕ
OWNER phone-dark/settings-01-title-expanded: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Яворец" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Черно (OLED)" text="Чисто черен фон в тъмната тема — пести батерия на OLED екрани" text="Цветове от тапета" 
OWNER phone-dark/settings-02-title-collapsing: front app; text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Яворец" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Черно (OLED)" text="Чисто черен фон в тъмната тема — пести батерия на OLED екрани" text="Цветове от тапета" text="Цветовете на телефона, взети от 
OWNER phone-dark/settings-03-title-collapsed: front app; text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Черно (OLED)" text="Чисто черен фон в тъмната тема — пести батерия на OLED екрани" text="Цветове от тапета" text="Цветовете на телефона, взети от тапета, вместо тези на читалището — и в уиджета" text="Език" text="Български" text="Сезонни украси" text="
OWNER phone-dark/events-01-list: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="18–23" text="ПТ–СР" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="след 5 дни" text="20" text="НД" 
OWNER phone-dark/events-02-scrolled-sticky: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="18–23" text="ПТ–СР" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="след 5 дни" text="20" text="НД" 
OWNER phone-dark/events-03-scrolled-sticky: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="20" text="НД" text="Традиционен народен обичай — Игнажден." text="НАРОДЕН ОБИЧАЙ" text="след 7 дни" text="21–23" text="ПН–СР" text="Нова година" 
OWNER phone-dark/events-04-scrolled-sticky: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="ДЕК" text="„Празник на пелина“" text="Участие на фолклорната група — с. Змейово." text="ФОЛКЛОР" text="Януари 2027" text="11 събития" text="2" text="СБ" 
OWNER phone-dark/contacts-01-title-expanded: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. „9-ти септември“ 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица за контакт" text="Предсе
OWNER phone-dark/contacts-02-hours-table: front app; text="пл. „9-ти септември“ 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица за контакт" text="Председател: Пламен Христов" content-desc="Обади се на Пламен Христов: 0897 284 168" text="0897 284 168" text="Секретар: Даниела Цвяткова" content-desc="Обади се на Даниела Цвяткова: 0878 911 273" text="0878 911 273" text="Имейл" text="chitalishte_yavorec@abv.bg" text="Ра
OWNER phone-dark/gal-01-albums: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="6 снимки" content-desc="Назад" text="Галерия" 
OWNER phone-dark/gal-02-albums-title-collapsed: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Галерия" 
OWNER phone-dark/gal-03-album-before: front app; text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл „Яворски хлапета“" content-desc="Фолклорна група „Явор“" content-desc="Клуб за народни танци" content-desc="Основоположници на ТКЗС" c
GALLERY OPEN (phone-dark): PICK3: 148 frames, motion in frames 62-81 (diffs 0, 4, 0, 0, 0, 0, 0, 0, 0, 51, 0, 0, 0, 0, 40, 0, 0, 0, 4, 0, 9, 0); picked ['f062.jpg', 'f072.jpg', 'f082.jpg']
OWNER phone-dark/gal-05-photo-after: front app; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта" content-desc="За снимката" 
OWNER phone-dark/gal-07-back-in-album: front app; text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл „Яворски хлапета“" content-desc="Фолклорна група „Явор“" content-desc="Клуб за народни танци" content-desc="Основоположници на ТКЗС" c
OWNER phone-dark/my-01-guest: front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" text="Искам да прочета" text="Книги, които искаш да вземеш" text="Моето членство" text="Статус и вали
OWNER phone-dark: FATAL(any process)=0 of the app=0 ANR=0
OWNER phone-font200/book-01: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
OWNER phone-font200/book-02-off-shelf: front app; text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 09.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" content-desc="Назад" 
OWNER phone-font200/cat-01: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична  ·  2011 · книга · за
OWNER phone-font200/more-01: front app; text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Още" content-desc="Търсене" 
installed: devDebug 1.2.50 28b78c0 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.50-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1943 enabled=true class=android.view.View bounds=(63, 1875, 1017, 2012); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[495,1917][586,1970]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
## OL-light. My › loans (devDebug of 1.2.50, demo sign-in DEMO-0001)
OWNER phone-light/my-signed-in-01 (emulator screenshot): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книг
OWNER phone-light/loans-01 (emulator screenshot): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 03.11.2026" text="Срокът изтече на 10.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Удължавана 2 пъти" text="Демо заглавие (наближава срок)" text="Демо автор" 
OWNER phone-light/loans-02-scrolled (emulator screenshot): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 03.11.2026" text="Срокът изтече на 10.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Удължавана 2 пъти" text="Демо заглавие (наближава срок)" text="Демо автор" 
LOANS (phone-light): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 03.11.2026" text="Срокът изтече на 10.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Удължавана 2 пъти" text="Демо заглавие (наближава срок)" text="Демо автор" text="остават 2 дни" text="Взета на 15.11.2026" text="Връщане: 15.12.2026" text="Удължи срока" text="Удължавана 1 път" text="Под игото" text="Иван Вазов" text="остават 7 дни" text="Взета на 29.11.2026" text="Връщане: 20.12.2026" text="В неделя библиотеката не работи — върни книгата до петък 12:00" text="Удължи срока" c
OWNER phone-light/home-loan-card (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (прос
OWNER phone-light/my-signed-in-02 (emulator screenshot): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книг
## OL-dark. My › loans (devDebug of 1.2.50, demo sign-in DEMO-0001)
OWNER phone-dark/my-signed-in-01 (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" 
OWNER phone-dark/loans-01 (emulator screenshot): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: преди 1 минута" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 03.11.2026" text="Срокът изтече на 10.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Удължавана 2 пъти" text="Демо заглавие (наближава срок)" text="Демо 
OWNER phone-dark/loans-02-scrolled (emulator screenshot): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: преди 1 минута" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 03.11.2026" text="Срокът изтече на 10.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Удължавана 2 пъти" text="Демо заглавие (наближава срок)" text="Демо 
LOANS (phone-dark): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: преди 1 минута" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 03.11.2026" text="Срокът изтече на 10.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Удължавана 2 пъти" text="Демо заглавие (наближава срок)" text="Демо автор" text="остават 2 дни" text="Взета на 15.11.2026" text="Връщане: 15.12.2026" text="Удължи срока" text="Удължавана 1 път" text="Под игото" text="Иван Вазов" text="остават 7 дни" text="Взета на 29.11.2026" text="Връщане: 20.12.2026" text="В неделя библиотеката не работи — върни книгата до петък 12:00" text="Удължи с
OWNER phone-dark/home-loan-card (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" 
OWNER phone-dark/my-signed-in-02 (emulator screenshot): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книг
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30o36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30o36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 3826 мс, последен 4337 мс | Пълно показване: медиана 4229 мс, последно 5209 мс | Топъл старт · 2 | Първи кадър: медиана 526 мс, последен 601 мс | Насечени кадри по екрани | home: 0,
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 3826 мс, последен 4337 мс" text="Пълно показване: медиана 4229 мс, последно 5209 мс" text="Топъл старт · 2" text="Първи кадър: медиана
APP W/E lines (pids ['4001', '8753', '11389', '11567', '12020', '12293', '13146']): 1292 in 141 groups
     343  W/Codec2Client: query -- param skipped: index = #.
     257  W/ColorUtils: expected specified color aspects (#:#:#:#)
      95  W/HWUI: Image decoding logging dropped!
      87  E/MediaCodec: Media Quality Service not found.
      87  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      77  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      12  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      10  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       9  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void mh#.l()(r#-map-id-a#caa#aaf#b#f#f#e#
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/HWUI: Unknown dataspace #
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       5  W/g.chyavorec.app: Missing inline cache for void rw#.u()
       5  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       5  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/AMessage: failed to deliver message as target handler # is gone.
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4001', '8753', '11389', '11567', '12020']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 40
   skipped-frames events=40 max=137 total=1948
== Davey: 126
   davey events=126 max=3033ms median=880ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30s26

```
part w30s26; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
NAV on: overlays []; navigation_mode null; bar []
## S0. 1.2.48 (1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh install
installed base: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510;  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1597 ms
## S-148. The strip between the list and the bottom bar: Каталог, Моето, Новини, Още (and Начало for reference)
STRIP 148 catalog (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 529, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 2032 (gap 32 px = 12 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 catalog (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 529, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 catalog (end): STRIP: bottom bar not found
STRIP 148 my (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 132 px = 50 dp (grey 247)
STRIP 148 my (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1854 (gap 210 px = 80 dp); uniform band right above the bar: 210 px = 80 dp (grey 247)
STRIP 148 my (end): STRIP: bottom bar not found
STRIP 148 news (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 677, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 news (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 509, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 news (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 509, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1875 (gap 189 px = 72 dp); uniform band right above the bar: 225 px = 86 dp (grey 247)
STRIP 148 more (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 more (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1967 (gap 97 px = 37 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 more (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1875 (gap 189 px = 72 dp); uniform band right above the bar: 236 px = 90 dp (grey 247)
STRIP 148 home (top): STRIP: bottom bar not found
STRIP 148 home (mid): STRIP: bottom bar not found
STRIP 148 home (end): STRIP: bottom bar not found
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.48)
IME now: org.pc.helper/.ImeKb
WARN: tab bar not reached
SEARCH SCREEN: no „Търсене“ in the top bar: content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="К
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## K-148. Keyboard over the login form and the card form
IME now: org.pc.helper/.ImeKb
WARN: tab bar not reached
KB 148: no „Вход“ on Моето
KB 148 card screen: text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text="Номер на картата" text="Главни латински букви, цифри и „-“" text="Име (по желание)" text="Запази" text="Вход с читателски данни" 
KB 148 card form: IME mInputShown=true; keyboard top ?; COVER: keyboard top unknown; list None; lowest app text bottom 1299 «Вход с читателски данни»; buttons [540 1104 | Запази | (474, 1078, 607, 1131) ]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## D-148. Double Back on Settings (expected: Още), double tap on the Settings row
DBACK 148 #1: after the double Back: front app; selected tab [none selected] — NOT More; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" 
DBACK 148 #2: after the double Back: front app; selected tab [Начало] — NOT More; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и 
DBACK 148 #3: after the double Back: front app; selected tab [Начало] — NOT More; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и 
DTAP 148: after a double tap on „Настройки“: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" 
DTAP 148: after ONE Back: still on a screen (text="ИЗГЛЕД" text="Тема" text="Както системата" ) — Settings was opened TWICE
## S1. adb install -r of 1.2.49 over 1.2.48 (data kept)
adb install -r: Success; now:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
first launch of 1.2.49: FATAL(any process)=0 of the app=0 ANR=0
## S-149. The strip between the list and the bottom bar: Каталог, Моето, Новини, Още (and Начало for reference)
STRIP 149 catalog (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 534, 1001, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 catalog (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 534, 1001, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 catalog (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 534, 1001, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 my (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 my (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 1980 (gap 84 px = 32 dp); uniform band right above the bar: 84 px = 32 dp (grey 247)
STRIP 149 my (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 1980 (gap 84 px = 32 dp); uniform band right above the bar: 84 px = 32 dp (grey 247)
STRIP 149 news (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 677, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); uniform band right above the bar: 31 px = 12 dp (grey 247)
STRIP 149 news (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 509, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 news (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 509, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2001 (gap 63 px = 24 dp); uniform band right above the bar: 99 px = 38 dp (grey 247)
STRIP 149 more (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); uniform band right above the bar: 20 px = 8 dp (grey 234)
STRIP 149 more (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2001 (gap 63 px = 24 dp); uniform band right above the bar: 63 px = 24 dp (grey 247)
STRIP 149 more (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 231, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2001 (gap 63 px = 24 dp); uniform band right above the bar: 63 px = 24 dp (grey 247)
STRIP 149 home (top): STRIP: bottom bar not found
STRIP 149 home (mid): STRIP: bottom bar not found
STRIP 149 home (end): STRIP: bottom bar not found
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
WARN: tab bar not reached
SEARCH SCREEN: no „Търсене“ in the top bar: content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="К
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## K-149. Keyboard over the login form and the card form
IME now: org.pc.helper/.ImeKb
WARN: tab bar not reached
KB 149: no „Вход“ on Моето
KB 149 card screen: text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text="Номер на картата" text="Главни латински букви, цифри и „-“" text="Име (по желание)" text="Запази" text="Вход с читателски данни" 
KB 149 card form: IME mInputShown=true; keyboard top ?; COVER: keyboard top unknown; list None; lowest app text bottom 1299 «Вход с читателски данни»; buttons [540 1104 | Запази | (474, 1078, 607, 1131) ]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## D-149. Double Back on Settings (expected: Още), double tap on the Settings row
DBACK 149 #1: after the double Back: front app; selected tab [none selected] — NOT More; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" 
DBACK 149 #2: after the double Back: front app; selected tab [Начало] — NOT More; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и 
DBACK 149 #3: after the double Back: front app; selected tab [Начало] — NOT More; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и 
DTAP 149: after a double tap on „Настройки“: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" 
DTAP 149: after ONE Back: on the tab [Още] — one screen
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30s26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30s26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: няма | Първи старт след обновяването | Първи кадър 1269 мс, пълно показване 1668 мс | Преди това · Версия 1.2.48 (2000800) | Студен старт · 1 | Първи кадър: медиана 657 мс, последен 657 мс | Пълно показване: медиана 657 мс, посл
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1269 мс, пълно показване 1668 мс" text="Преди това · Версия 1.2.48 (2000800)" text="Студен старт · 1" text="Първи кадър: медиана 6
APP W/E lines (pids ['5717', '9626']): 11 in 6 groups
       2  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       2  E/ResourceType: Style contains key with bad entry: #
       2  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  E/eglCodecCommon: glUtilsParamSize: unknow param #
       2  W/InputMethodManager: Ignoring onBind: cur seq=#, given seq=#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#abd#bdd-#c#e-#-b#e-eb#fdd#fae, generation=#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5717', '9626']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30s36x

```
part w30s36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
NAV on: overlays [[x] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [ ] com.android.internal.systemui.navbar.gestural ]; navigation_mode 0; bar [frame=[0,2274][1080,2400]]
## S0. 1.2.48 (1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh install
installed base: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510;  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4743 ms
## S-148. The strip between the list and the bottom bar: Каталог, Моето, Новини, Още (and Начало for reference)
STRIP 148 catalog (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 594, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 catalog (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 594, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 2014 (gap 50 px = 19 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 catalog (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 594, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 my (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1938 (gap 126 px = 48 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 my (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1854 (gap 210 px = 80 dp); uniform band right above the bar: 210 px = 80 dp (grey 247)
STRIP 148 my (end): STRIP: bottom bar not found
STRIP 148 news (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 742, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1971 (gap 93 px = 35 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 news (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 574, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 2031 (gap 33 px = 13 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 news (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 574, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1875 (gap 189 px = 72 dp); uniform band right above the bar: 223 px = 85 dp (grey 247)
STRIP 148 more (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 2000 (gap 64 px = 24 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 more (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 1938); LIST GAP 126 px (48 dp); lowest content bottom 1968 (gap 96 px = 37 dp); uniform band right above the bar: 126 px = 48 dp (grey 247)
STRIP 148 more (end): STRIP: bottom bar not found
STRIP 148 home (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 0, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); uniform band right above the bar: 1 px = 0 dp (grey 247)
STRIP 148 home (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 0, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2040 (gap 24 px = 9 dp); uniform band right above the bar: 40 px = 15 dp (grey 247)
STRIP 148 home (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 0, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 1933 (gap 131 px = 50 dp); uniform band right above the bar: 84 px = 32 dp (grey 247)
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.48)
IME now: org.pc.helper/.ImeKb
CAP kb148/ss-01-typed: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN typed: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 294, 1080, 452) → list bottom 452 above the keyboard (not covered); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. » above the keyboard
CAP kb148/ss-02-after-search-key: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN after the Search key: IME mInputShown=true; keyboard top 1539; COVER: keyboard top unknown; list (0, 294, 1080, 452); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. »; editor action: 12-13 21:31:32.301  7515  7515 W PCIME   : editor action 3 ok=true field imeOptions=33554435
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH SCREEN: FATAL(any process)=0 of the app=0 ANR=0
## K-148. Keyboard over the login form and the card form
IME now: org.pc.helper/.ImeKb
KB 148 login: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 296, 1080, 1413) → list bottom 1413 above the keyboard (not covered); lowest app text bottom 1413 «ПИН (от библиотеката)» above the keyboard; the sign-in button: [204 212 | Вход | (148, 177, 261, 247)]
KB 148 login scrolled with the keyboard up: the sign-in button [204 212 | Вход | (148, 177, 261, 247)]; keyboard top 1539
KB 148 card screen: text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text="Номер на картата" text="Главни латински букви, цифри и „-“" text="Име (по желание)" text="Запази" text="Вход с читателски данни" 
KB 148 card form: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list None → no list; lowest app text bottom 1364 «Вход с читателски данни» above the keyboard; buttons [540 1169 | Запази | (475, 1143, 606, 1196) ]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## D-148. Double Back on Settings (expected: Още), double tap on the Settings row
DBACK 148 #1: after the double Back: front app; selected tab [Начало] — NOT More; text="БИБЛИОТЕКА" text="Нови постъпления" text="Към каталога" text="Читалище · Затворено · отваря утре в 08:00" content-desc="Дъхът на споме
DBACK 148 #2: after the double Back: front app; selected tab [Начало] — NOT More; text="БИБЛИОТЕКА" text="Нови постъпления" text="Към каталога" text="Читалище · Затворено · отваря утре в 08:00" content-desc="Дъхът на споме
DBACK 148 #3: after the double Back: front app; selected tab [Начало] — NOT More; text="БИБЛИОТЕКА" text="Нови постъпления" text="Към каталога" text="Читалище · Затворено · отваря утре в 08:00" content-desc="Дъхът на споме
DTAP 148: after a double tap on „Настройки“: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" 
DTAP 148: after ONE Back: on the tab [Още] — one screen
## CU-148. Display cutout (emulated), landscape
CUTOUT com.android.internal.display.cutout.emulation.corner: DisplayCutout{insets=Rect(0, 128 - 0, 0) waterfall=Insets{left=0, top=0, right=0, bottom=0
CUTOUT 148 home: left edges [ Начало  (174, 277, 292, 319)  Каталог  (160, 435, 305, 477)  Още  (195, 909, 270, 951)  Търси книга, новина, събитие…  (517, 579, 1165, 645) ]
CUTOUT 148 catalogue: [ Начало  (174, 277, 292, 319)  Каталог  (160, 435, 305, 477)  Търси навсякъде  (645, 263, 999, 329)  Каталог  (630, 100, 842, 173) ]
CUTOUT 148 book: back arrow [171 116 234 179]
## S1. adb install -r of 1.2.49 over 1.2.48 (data kept)
adb install -r: Success; now:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
first launch of 1.2.49: FATAL(any process)=0 of the app=0 ANR=0
## S-149. The strip between the list and the bottom bar: Каталог, Моето, Новини, Още (and Начало for reference)
STRIP 149 catalog (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 599, 1001, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 catalog (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 599, 1001, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 catalog (end): STRIP: bottom bar not found
STRIP 149 my (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2033 (gap 31 px = 12 dp); uniform band right above the bar: 31 px = 12 dp (grey 247)
STRIP 149 my (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 1980 (gap 84 px = 32 dp); uniform band right above the bar: 84 px = 32 dp (grey 247)
STRIP 149 my (end): STRIP: bottom bar not found
STRIP 149 news (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 742, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 news (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 574, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 news (end): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 574, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2001 (gap 63 px = 24 dp); uniform band right above the bar: 97 px = 37 dp (grey 247)
STRIP 149 more (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 more (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 296, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2001 (gap 63 px = 24 dp); uniform band right above the bar: 63 px = 24 dp (grey 247)
STRIP 149 more (end): STRIP: bottom bar not found
STRIP 149 home (top): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 0, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); uniform band right above the bar: 1 px = 0 dp (grey 247)
STRIP 149 home (mid): STRIP: bar top 2064 (bar (0, 2064, 1080, 2274)); list (0, 0, 1080, 2064); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 0 px = 0 dp); no uniform band above the bar
STRIP 149 home (end): STRIP: bottom bar not found
## SS. The Search screen (top bar of Още): 'вазов' with the 280 dp test keyboard, then its Search key (1.2.50)
IME now: org.pc.helper/.ImeKb
CAP kb149/ss-01-typed: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN typed: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 294, 1080, 452) → list bottom 452 above the keyboard (not covered); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. » above the keyboard
CAP kb149/ss-02-after-search-key: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | Всички · Книги · Новини · Събития · Страници · СТРАНИЦИ
SEARCH SCREEN after the Search key: IME mInputShown=false; keyboard top ; COVER: keyboard top unknown; list (0, 294, 1080, 452); lowest app text bottom 1113 «…Иван Вазов Не помня кога е основано с. »; editor action: 12-13 21:41:10.272  7515  7515 W PCIME   : editor action 3 ok=true field imeOptions=33554435
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH SCREEN: FATAL(any process)=0 of the app=0 ANR=0
## K-149. Keyboard over the login form and the card form
IME now: org.pc.helper/.ImeKb
KB 149 login: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list (0, 296, 1080, 1539) → list bottom 1539 above the keyboard (not covered); lowest app text bottom 1660 «Запомни ме на това устройство» UNDER the keyboard; the sign-in button: [204 212 | Вход | (148, 177, 261, 247)]
KB 149 login scrolled with the keyboard up: the sign-in button [204 212 | Вход | (148, 177, 261, 247)]; keyboard top 1539
KB 149 card screen: text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text="Номер на картата" text="Главни латински букви, цифри и „-“" text="Име (по желание)" text="Запази" text="Вход с читателски данни" 
KB 149 card form: IME mInputShown=true; keyboard top 1539; COVER: keyboard top 1539; list None → no list; lowest app text bottom 1364 «Вход с читателски данни» above the keyboard; buttons [540 1169 | Запази | (475, 1143, 606, 1196) ]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## D-149. Double Back on Settings (expected: Още), double tap on the Settings row
DBACK 149 #1: after the double Back: front app; selected tab [Начало] — NOT More; content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният из
DBACK 149 #2: after the double Back: front app; selected tab [Начало] — NOT More; content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният из
DBACK 149 #3: after the double Back: front app; selected tab [Начало] — NOT More; content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният из
DTAP 149: after a double tap on „Настройки“: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" 
DTAP 149: after ONE Back: on the tab [Още] — one screen
## CU-149. Display cutout (emulated), landscape
CUTOUT com.android.internal.display.cutout.emulation.corner: DisplayCutout{insets=Rect(0, 128 - 0, 0) waterfall=Insets{left=0, top=0, right=0, bottom=0
CUTOUT 149 home: left edges [ Начало  (174, 277, 292, 319)  Каталог  (160, 435, 305, 477)  Още  (195, 909, 270, 951)  Търси книга, новина, събитие…  (517, 579, 1165, 645) ]
CUTOUT 149 catalogue: [ Начало  (174, 277, 292, 319)  Каталог  (160, 435, 305, 477)  Търси навсякъде  (517, 263, 871, 329)  Каталог  (502, 100, 714, 173) ]
CUTOUT 149 book: back arrow [171 116 234 179]
## S2. 1.2.49 with gesture navigation (for reference)
NAV off: overlays [[ ] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [x] com.android.internal.systemui.navbar.gestural ]; navigation_mode 2; bar [frame=[0,2337][1080,2400]]
STRIP gest149 catalog (top): STRIP: bar top 2127 (bar (0, 2127, 1080, 2337)); list (0, 599, 1001, 2127); LIST GAP 0 px (0 dp); lowest content bottom 2127 (gap 0 px = 0 dp); no uniform band above the bar
STRIP gest149 catalog (mid): STRIP: bar top 2127 (bar (0, 2127, 1080, 2337)); list (0, 599, 1001, 2127); LIST GAP 0 px (0 dp); lowest content bottom 2127 (gap 0 px = 0 dp); no uniform band above the bar
STRIP gest149 catalog (end): STRIP: bottom bar not found
STRIP gest149 more (top): STRIP: bar top 2127 (bar (0, 2127, 1080, 2337)); list (0, 296, 1080, 2127); LIST GAP 0 px (0 dp); lowest content bottom 2127 (gap 0 px = 0 dp); uniform band right above the bar: 18 px = 7 dp (grey 233)
STRIP gest149 more (mid): STRIP: bar top 2127 (bar (0, 2127, 1080, 2337)); list (0, 296, 1080, 2127); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 63 px = 24 dp); uniform band right above the bar: 63 px = 24 dp (grey 247)
STRIP gest149 more (end): STRIP: bar top 2127 (bar (0, 2127, 1080, 2337)); list (0, 296, 1080, 2127); LIST GAP 0 px (0 dp); lowest content bottom 2064 (gap 63 px = 24 dp); uniform band right above the bar: 63 px = 24 dp (grey 247)
NAV on: overlays [[x] com.android.internal.systemui.navbar.threebutton [ ] com.android.internal.systemui.navbar.twobutton [ ] com.android.internal.systemui.navbar.transparent [ ] com.android.internal.systemui.navbar.gestural ]; navigation_mode 0; bar [frame=[0,2274][1080,2400]]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30s36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=1; FATAL lines 0, ANR lines 2, app process deaths 0
W30C w30s36x app FATAL blocks: 0; ANR of the app: 0
12-13 21:25:32.231   647  2827 E ActivityManager: ANR in com.google.android.gms.persistent
12-13 21:25:32.231   647  2827 E ActivityManager: PID: 1335
12-13 21:25:32.231   647  2827 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-13 21:26:39.435   647  4347 E ActivityManager: ANR in com.google.android.gms.persistent
12-13 21:26:39.435   647  4347 E ActivityManager: PID: 2940
12-13 21:26:39.435   647  4347 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 4 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 9 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Първи старт след обновяването | Първи кадър 3805 мс, пълно показване 3920 мс | Студен старт · 3 | Първи кадър: медиана 3841 мс, последен 3841 мс | Пълно показване: медиана 4405 мс, последно 4698 мс | Насечени кадри по екр
DIAG SCREEN (scrolled): text="Пълно показване: медиана 4405 мс, последно 4698 мс" text="Насечени кадри по екрани" text="more: 5,6 % от 342 кадъра · най-бавен 1274 мс" text="CPU време на кадъра (без видеокартата): средно 378 мс, най-бавен 1558 мс" text="article: 2,4 % от 42 кадъра · най-бавен 678 мс" text="CPU време на кадъра (без видеокартата): средно 454 мс, най-бавен 1250 мс" text="catalog: 1,5 % от 196 кадъра · най-бавен 747 мс" text="CPU време на кадъра (без видеокартата): средно 502 мс, най-бавен 1391 мс" text="search: 1,3 % от 80 кадъра · най-бавен 361 мс" text="CPU време на кадъра (без видеокартата): средно 152 мс, най-бавен 656 мс" text="my: 0,9 % от 113 кадъра · най-бавен 465 мс" text="CPU време на кадъра 
APP W/E lines (pids ['4128', '9108', '9629', '9822', '12947', '13419', '13631']): 1583 in 172 groups
     400  W/Codec2Client: query -- param skipped: index = #.
     293  W/ColorUtils: expected specified color aspects (#:#:#:#)
     109  W/HWUI: Image decoding logging dropped!
     102  E/MediaCodec: Media Quality Service not found.
     102  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     102  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      10  W/AMessage: failed to deliver message as target handler # is gone.
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       9  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       7  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       7  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/HWUI: Unknown dataspace #
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=s#@#c#c#
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ImeCallback=ImeOnBackInvokedCallback@# Callback=android.windo
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@a#e#d
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
contact sheets: 10 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4128', '9108', '9629', '9822', '12947', '13419', '13631']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 39
   skipped-frames events=39 max=93 total=1781
== Davey: 162
   davey events=162 max=2524ms median=851ms
== NativeLink: 7
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

## w30t36x

```
part w30t36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5693 ms
## T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape (1280x800 dp) — 1.2.50
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
## O-tablet-land. Screenshots for the owner (2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1)
OWNER tablet-land/book-01-on-shelf: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
OWNER tablet-land/book-02-on-shelf-scrolled: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
OWNER tablet-land/book-03-details-open: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
OWNER tablet-land/book-04-off-shelf-ask-notify: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
OWNER tablet-land/book-05-grouped-copies: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
OWNER tablet-land/book-06-grouped-scrolled: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
OWNER tablet-land/cat-01-list: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
OWNER tablet-land/cat-02-list-scrubber: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 09.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text
SCRUB DRAG В → Н (motionevent, held at 1209,971 for the shot)
OWNER tablet-land/cat-04-after-drag: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Най-дългият годеж" text="Жапризо, Себастиен" text="налична  ·  2007 · книга · за възрастни" text="Направи ми услуга - умри" 
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
OWNER tablet-land/cat-05-grouped-rows: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" cont
OWNER tablet-land/home-01-top: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" cont
OWNER tablet-land/home-02-naj-tarseni: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Читалище · Затворено · отваря утре в 08:00" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният изгрева" content-desc="Черен лед" content-desc="Заглавие" content-desc="Далечният войната" content-desc="Забравеният пролетта
HOME ranking:  Най-търсени , Място 1 , Място 2 , Място 3 , Място 4 , Място 5 , Място 6 , Място 7 , Място 8 ,
OWNER tablet-land/more-01: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
OWNER tablet-land/more-02-scrolled: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
WARN: Settings not found
OWNER tablet-land/events-01-list: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="Фолклор" text="Национален" text="Коледно" 
OWNER tablet-land/events-02-scrolled-sticky: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="Фолклор" text="Национален" text="Коледно" 
OWNER tablet-land/events-03-scrolled-sticky: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="Фолклор" text="Национален" text="Коледно" 
OWNER tablet-land/events-04-scrolled-sticky: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="Фолклор" text="Национален" text="Коледно" 
OWNER tablet-land/contacts-01-title-expanded: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. „9-ти септември“ 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица за контакт" text="Предсе
OWNER tablet-land/contacts-02-hours-table: front app; text="Секретар: Даниела Цвяткова" content-desc="Обади се на Даниела Цвяткова: 0878 911 273" text="0878 911 273" text="Имейл" text="chitalishte_yavorec@abv.bg" text="Работно време" text="ЧИТАЛИЩЕ" text="Затворено · отваря утре в 08:00" text="БИБЛИОТЕКА" text="Затворено · отваря утре в 08:00" content-desc="Понеделник — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00" c
OWNER tablet-land/gal-01-albums: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
OWNER tablet-land/gal-02-albums-title-collapsed: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" 
OWNER tablet-land/my-01-guest: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" text="Искам да прочета" text="Книг
OWNER tablet-land: FATAL(any process)=0 of the app=0 ANR=0
## TR-tablet-rot50. Rotation on every main screen (1.2.50)
CAP tablet-rot50/r-home-land: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
CAP tablet-rot50/r-home-port: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
CAP tablet-rot50/r-home-land2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
ROTATE home: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-catalog-land: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot50/r-catalog-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=53 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot50/r-catalog-land2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-shelf-land: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot50/r-shelf-port: targets=51 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=20 | front: app | texts=57 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot50/r-shelf-land2: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE shelf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-catalog-book-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot50/r-catalog-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | "Ох..." · Джиан, Филип · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP tablet-rot50/r-catalog-book-land2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog-book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-book-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot50/r-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP tablet-rot50/r-book-land2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-my-land: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-rot50/r-my-port: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-rot50/r-my-land2: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
ROTATE my: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-news-land: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot50/r-news-port: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot50/r-news-land2: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE news: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-article-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot50/r-article-port: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP tablet-rot50/r-article-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE article: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-events-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot50/r-events-port: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=73 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot50/r-events-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE events: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-event-leaf-land: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
CAP tablet-rot50/r-event-leaf-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
CAP tablet-rot50/r-event-leaf-land2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
ROTATE event-leaf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-more-land: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot50/r-more-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot50/r-more-land2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
ROTATE more: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-gallery-land: targets=28 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot50/r-gallery-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP tablet-rot50/r-gallery-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
ROTATE gallery: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-album-land: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot50/r-album-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot50/r-album-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
ROTATE album: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-photo-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot50/r-photo-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot50/r-photo-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
ROTATE photo: front app; FATAL(any process)=0 of the app=0 ANR=0
WARN: Settings not found
CAP tablet-rot50/r-contacts-land: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot50/r-contacts-port: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot50/r-contacts-land2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
ROTATE contacts: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-search-land: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot50/r-search-port: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot50/r-search-land2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
ROTATE search: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot50/r-scanner-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot50/r-scanner-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot50/r-scanner-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
ROTATE scanner: front app; FATAL(any process)=0 of the app=0 ANR=0
ROTATIONS tablet-rot50: FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land-dark/d-home: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-land-dark/d-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-land-dark/d-book: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-land-dark/d-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30t36x (API 36, 1.2.50): FATAL(any process)=1 of the app=0 ANR=0; FATAL lines 1, ANR lines 0, app process deaths 0
W30C w30t36x app FATAL blocks: 0; ANR of the app: 0
12-13 21:27:07.635  3981  3981 E AndroidRuntime: FATAL EXCEPTION: main
12-13 21:27:07.635  3981  3981 E AndroidRuntime: PID: 3981
12-13 21:27:07.635  3981  3981 E AndroidRuntime: java.lang.RuntimeException: java.util.concurrent.TimeoutException: Timeout while connecting UiAutomation@d41a297[id=-1, displayId=0, flags=0]
A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=12 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=63
== MISSING: 8 distinct
   View@[329,1521][1207,1600]  [2 screens: r-my-land, r-my-land2]
   View@[329,1274][1041,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1073,1274][1785,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1817,1274][2528,1536]  [2 screens: r-news-land, r-news-land2]
   View@[2295,1585][2552,1600]  [1 screens: d-home]
   View@[1273,1460][1676,1556]  [1 screens: r-gallery-land]
   View@[1700,1460][2102,1556]  [1 screens: r-gallery-land]
   View@[2126,1460][2528,1556]  [1 screens: r-gallery-land]
== SMALL: 14 distinct
   'Инвентарен номер 399560'  [4 screens: d-book, r-book-land, r-book-land2, r-book-port]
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
   'Белият морето, Радост Георгиев'  [2 screens: r-shelf-land, r-shelf-land2]
   'Запази: Деня на християнското '  [2 screens: r-article-land, r-article-land2]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [1 screens: r-shelf-port]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 11 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 2806 мс, последен 2880 мс | Пълно показване: медиана 3730 мс, последно 3429 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 2806 мс, последен 2880 мс" text="Пълно показване: медиана 3730 мс, последно 3429 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3842', '5448', '13039', '13617']): 1828 in 43 groups
     620  W/Codec2Client: query -- param skipped: index = #.
     483  W/ColorUtils: expected specified color aspects (#:#:#:#)
     167  E/MediaCodec: Media Quality Service not found.
     167  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     167  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     123  W/HWUI: Image decoding logging dropped!
       8  W/AMessage: failed to deliver message as target handler # is gone.
       8  W/AMessage: failed to post message as target looper for handler # is gone.
       7  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void mh#.l()(r#-map-id-a#caa#aaf#b#f#f#e#
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@e#ec#
       5  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@ff#f#
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/CCodec: [c#.android.av#-dav#d.decoder] previous call to stop exceeded timeout
       3  E/MediaCodec: Codec reported err #/UNKNOWN_ERROR, actionCode #, while in state #/STOPPING
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Missing inline cache for void rw#.u()
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=e#e#-cbae-#f-be#-#cf#d#a#, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@#ec#
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
contact sheets: 12 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3842', '5448', '13039', '13617']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 73
   skipped-frames events=73 max=128 total=3382
== Davey: 306
   davey events=306 max=2880ms median=895ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'FATAL': 1} → crashes.txt
```

## w30u26

```
part w30u26; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 23:26 EET
TZ: Sun 2026-12-13 23:26:15 EET; persist.sys.timezone Europe/Sofia
## U0. Install 1.2.48 (1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia
device date now: Sun Dec 13 10:00:02 EET 2026
installed base: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510;  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2052 ms
## U1. On 1.2.48: bells on Игнажден (20.12) and Силивистри (15.01); „Искам да прочета“ on two books; theme dark in Settings? (no — data only)
(top_of opened a screen: content-desc="Петък, 18 декември 2026, след 5 дни" text="Коледа — Дядо Коледа пристига" text="18–23  → back)
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="
CAP base/b-bell-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по но
WANT: 399560 added
WANT: 312 added
CAP base/b-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 09.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия
WANT list on 1.2.48: text="Наличност към 09.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия" content-desc="Назад" text="Искам да проч
STATE before: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE before: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.50 over 1.2.48, then the first launch
adb install -r: Success; now:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
first launch after the update: Status: ok TotalTime: 1428 WaitTime: 1444 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий п
CAP upgraded/u-01-first-screen: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7599
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE after-open: app jobs in JobScheduler: 4 [JOB #u0a79/4: JOB #u0a79/5: JOB #u0a79/6: JOB #u0a79/7: ]
## U3. After the update: the bells in the UI, „Искам да прочета“, every tab
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 09.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.50: text="Наличност към 09.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=52 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 14 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-13 08:06 UTC
device date now: Sun Dec 13 21:32:51 UTC 2026
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30u26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30u26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 12 screens analysed, 0 dumps failed; totals MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=9
== MISSING: 1 distinct
   View@[1045,222][1080,348]  [1 screens: u-tab-news]
== SMALL: 6 distinct
   'Всички'  [3 screens: u-01-first-screen, u-tab-home, u-tab-news]
   'Виж публикацията'  [2 screens: b-bell-ignazhden, u-leaf-ignazhden]
   'Известия'  [1 screens: u-tab-my]
   'Библиотека'  [1 screens: u-tab-news]
   'Народен обичай'  [1 screens: u-tab-news]
   '2 СБ 105 г. от рождението на Б'  [1 screens: u-tab-news]
== SAME-LABEL: 1 distinct
   'Още действия' x2  [1 screens: b-want-list]
== DOUBLE: 0 distinct
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: няма | Първи старт след обновяването | Първи кадър 1372 мс, пълно показване 1846 мс | Студен старт · 1 | Първи кадър: медиана 1341 мс, последен 1341 мс | Пълно показване: медиана 1838 мс, последно 1838 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1372 мс, пълно показване 1846 мс" text="Студен старт · 1" text="Първи кадър: медиана 1341 мс, последен 1341 мс" text="Пълно показв
APP W/E lines (pids ['5988', '7599', '9268']): 13 in 5 groups
       3  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       3  E/ResourceType: Style contains key with bad entry: #
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#f#-#a#-#fb-#-#bc#, generation=#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5988', '7599', '9268']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=36 total=70
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30u36x

```
part w30u36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 23:25 EET
TZ: Sun 2026-12-13 23:26:03 EET; persist.sys.timezone Europe/Sofia
## U0. Install 1.2.48 (1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia
device date now: Sun Dec 13 10:00:02 EET 2026
installed base: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510;  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6162 ms
## U1. On 1.2.48: bells on Игнажден (20.12) and Силивистри (15.01); „Искам да прочета“ on two books; theme dark in Settings? (no — data only)
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по но
WANT: 399560 added
WANT: 312 added
CAP base/b-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 09.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия
WANT list on 1.2.48: text="Наличност към 09.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия" content-desc="Назад" text="Искам да проч
STATE before: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE before: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.50 over 1.2.48, then the first launch
adb install -r: Success; now:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
first launch after the update: Status: ok LaunchState: COLD TotalTime: 3056 WaitTime: 3173 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий п
CAP upgraded/u-01-first-screen: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7237
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE after-open: app jobs in JobScheduler: 0 []
## U3. After the update: the bells in the UI, „Искам да прочета“, every tab
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 09.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.50: text="Наличност към 09.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-tab-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 14 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-13 08:09 UTC
device date now: Sun Dec 13 21:35:14 UTC 2026
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30u36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30u36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 12 screens analysed, 0 dumps failed; totals MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=4
== MISSING: 1 distinct
   View@[42,2119][1038,2127]  [1 screens: u-tab-news]
== SMALL: 3 distinct
   'Всички'  [2 screens: u-01-first-screen, u-tab-home]
   'Известия'  [1 screens: u-tab-my]
   ''  [1 screens: u-tab-news]
== SAME-LABEL: 1 distinct
   'Още действия' x2  [1 screens: b-want-list]
== DOUBLE: 0 distinct
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Първи старт след обновяването | Първи кадър 2743 мс, пълно показване 3717 мс | Студен старт · 1 | Първи кадър: медиана 2595 мс, последен 2595 мс | Пълно показване: медиана 3209 мс, последно 3209 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 2743 мс, пълно показване 3717 мс" text="Студен старт · 1" text="Първи кадър: медиана 2595 мс, последен 2595 мс" text="Пълно показв
APP W/E lines (pids ['4276', '7237', '9014']): 454 in 29 groups
     134  W/Codec2Client: query -- param skipped: index = #.
     104  W/ColorUtils: expected specified color aspects (#:#:#:#)
      36  W/HWUI: Image decoding logging dropped!
      35  E/MediaCodec: Media Quality Service not found.
      35  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      35  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       7  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       5  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       5  W/HWUI: Unknown dataspace #
       5  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/AMessage: failed to post message as target looper for handler # is gone.
       3  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void mh#.l()(r#-map-id-a#caa#aaf#b#f#f#e#
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#-eaa#-#-#c#b-f#c#ae#, generation=#)
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object x#.t(java.lang.Object)
       2  W/CCodec: [c#.android.av#-dav#d.decoder] previous call to stop exceeded timeout
       2  E/MediaCodec: Codec reported err #/UNKNOWN_ERROR, actionCode #, while in state #/STOPPING
       2  E/NdkMediaCodec: untranslated sf error code: -#
       2  E/Codec2-types: Failed to receive buffer from bufferpool -- resultStatus = #.
       2  E/Codec2-types: Invalid WorkBundle::baseBlocks[#].
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Long monitor contention with owner binder:#_# (#) at boolean android.os.MessageQueue.enqueueMessageLegacy(andr
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=s#@#dcb#b
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=v#@d#ada
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4276', '7237', '9014']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 36
   skipped-frames events=36 max=176 total=1894
== Davey: 100
   davey events=100 max=3307ms median=914ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30v49_26

```
part w30v49_26; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1752 ms
## V1. Dark theme (1.2.50)
THEME (in-app, API 26) → yes
## T-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
CAP dark/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Сканирай · Читателска карта
CAP dark/01c-home-3: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
CAP dark/01d-home-4: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP dark/01e-search-12: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP dark/02-catalog: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP dark/02g-search-12: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP dark/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03c-book-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Огънят на селот · Още една · Към книгата · Затвори
CAP dark/05-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP dark/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на този телефо
CAP dark/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP dark/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/08b-news-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=28 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP dark/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/10-calendar: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/12-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP dark/12b-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
CAP dark/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP dark/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP dark/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова · Обади се на Даниела Цвяткова
CAP dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Тъмна · Размер на текста · Стандартен · Палитра
CAP dark/18b-settings-2: targets=11 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=19 ellipsized=0 | Зелено и сребро · Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Език · Както системата
CAP dark/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP dark/18d-settings-4: targets=7 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия · Версия 1.2.50 · ДАННИ
CAP dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP dark/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR dark: A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=4 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=19
CAP dark/x-shelf: targets=43 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=15 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/x-scrubber: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/x-scrub-K: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/x-book-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (dark): 726 351 | Белият детството | (426, 263, 1027, 439) 
CAP dark/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP dark/x-book-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP dark/x-contacts-hours: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=27 ellipsized=0 | Покажи читалището на картата · Карта · Отвори сайта на читалището · Сайт · Адрес · пл. „9-ти септември“ 3, с. Я
CAP dark/x-search-screen: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · СКОРОШНИ ТЪРСЕНИЯ
THEME (in-app, API 26) → no
## V2. Font scale 2.0 (1.2.50)
## T-font200. All screens (1080x2400 px, density 420, font_scale 2.0, night no, app locale , rotation 0)
CAP font200/01-home: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font200/01b-home-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=1 [Търси книга, новина, събитие…] | Честит имен ден на Евгений и · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · Последни новини · СЪСТАВИ
CAP font200/01c-home-3: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Последни новини · Четем заедно – мъдростта на  · Моите книги · Читателска карта · Искам да прочета · Контакти
CAP font200/01d-home-4: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
CAP font200/01e-search-12: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP font200/02-catalog: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP font200/02g-search-12: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font200/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font200/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP font200/03c-book-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=15 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Всички · Издателство · Сиела, Русе
CAP font200/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Далечният звезд · Още една · Към книгата · Затвори
CAP font200/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font200/05b-my-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след  · Искам да прочета · Книги, които искаш да вземеш
CAP font200/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font200/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font200/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font200/08-news: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/08b-news-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=18 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP font200/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Назад
CAP font200/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font200/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/10-calendar: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font200/11-event: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Назад
CAP font200/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font200/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/12-more: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font200/12b-more-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив
CAP font200/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font200/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font200/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font200/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font200/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font200/17-documents: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font200/17b-documents-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Документи · Исторически публикации · Отчет за дейността през 2025 · Отчетът за дейността през 20 · Учредителни документи · 30.0 · Устав на читалището
CAP font200/18-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=16 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font200/18b-settings-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос · Черно (OLED)
CAP font200/18c-settings-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Чисто черен фон в тъмната те · Език · Както системата · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“
CAP font200/18d-settings-4: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=8 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
CAP font200/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font200/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font200/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font200/18h-notifications: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
WARN: settings item =Политика за поверителност|=Privacy policy not found
CAP font200/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Назад · Условия за използване
CAP font200/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font200/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Назад
CAP font200/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font200/19-login: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font200/20-scanner: targets=3 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · Назад · Сканиране
CAP font200/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font200: A11Y AGG: 50 screens analysed, 0 dumps failed; totals MISSING=5 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=12
CAP font200/x-scrubber: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/x-scrub-K: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (font200): 726 380 | Белият детството | (426, 263, 1027, 498) 
CAP font200/x-book-off-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
CAP font200/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP font200/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font200/x-search-screen: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · СКОРОШНИ ТЪРСЕНИЯ · Изчисти · 12
## V3. Font scale 1.3 (1.2.50)
## T-font130. All screens (1080x2400 px, density 420, font_scale 1.3, night no, app locale , rotation 0)
CAP font130/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font130/01b-home-2: targets=14 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Лента за търсене · Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Моите книги
CAP font130/01c-home-3: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Моите книги · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP font130/01d-home-4: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=32 ellipsized=0 | 18–23 · ДЕК · Коледа — Дядо Коледа пристиг · Коледни тържества в читалище · КОЛЕДНО · БИБЛИОТЕКА
CAP font130/01e-search-12: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP font130/02-catalog: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP font130/02g-search-12: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font130/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font130/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година
CAP font130/03c-book-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година
CAP font130/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Златният изгрев · Още една · Към книгата · Затвори
CAP font130/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font130/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font130/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font130/08-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/08b-news-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=23 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Режим за четене
CAP font130/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха  · Назад · Групата за народни танци при
CAP font130/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font130/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/10-calendar: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font130/11-event: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/12-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font130/12b-more-2: targets=16 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP font130/13-gallery: targets=7 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font130/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font130/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font130/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font130/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова · Обади се на Даниела Цвяткова
CAP font130/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/18-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130/18b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP font130/18c-settings-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
CAP font130/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат · ИЗВЕСТИЯ · Избери известията
CAP font130/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font130/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font130/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font130/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP font130/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP font130/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP font130/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font130/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font130/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Времената на стартиране и пл · Версия 1.2.50 (2001000) · Профил: няма · Студен старт · 4 · Първи кадър: медиана 1012 мс · Пълно показване: медиана 123
CAP font130/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font130/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP font130/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font130: A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=10 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=13
CAP font130/x-shelf: targets=43 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=15 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/x-scrubber: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/x-scrub-K: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря днес в 08
BOOK TITLE (font130): 726 354 | Белият детството | (426, 263, 1027, 445) 
CAP font130/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP font130/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря днес в 08
CAP font130/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP font130/x-search-screen: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · СКОРОШНИ ТЪРСЕНИЯ · Изчисти
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30v49_26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30v49_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 175 screens analysed, 0 dumps failed; totals MISSING=21 DOUBLE=0 SAME-LABEL=4 SMALL(<48dp)=82
== MISSING: 21 distinct
   View@[1045,390][1080,516]  [1 screens: 10-calendar]
   View@[42,231][1038,245]  [1 screens: 12b-more-2]
   View@[84,231][370,355]  [1 screens: 18b-settings-2]
   View@[42,231][1038,233]  [1 screens: 18d-settings-4]
   View@[0,2060][1001,2064]  [1 screens: x-scrub-K]
   View@[860,2246][1059,2274]  [1 screens: x-book-off-shelf]
   View@[42,1897][540,2064]  [1 screens: 01-home]
   View@[540,1897][1038,2064]  [1 screens: 01-home]
   View@[903,0][1029,23]  [1 screens: 01b-home-2]
   View@[1030,1844][1080,2064]  [1 screens: 01b-home-2]
   View@[1030,728][1080,1026]  [1 screens: 01c-home-3]
   View@[1030,0][1080,144]  [1 screens: 01d-home-4]
   View@[42,231][1038,239]  [1 screens: 12b-more-2]
   View@[42,2051][1038,2064]  [1 screens: 12b-more-2]
   View@[42,1881][524,2274]  [1 screens: 13-gallery]
   View@[556,1881][1038,2274]  [1 screens: 13-gallery]
   View@[1030,1516][1080,1919]  [1 screens: 01c-home-3]
   View@[1030,351][1080,754]  [1 screens: 01d-home-4]
   View@[913,2254][1039,2274]  [1 screens: 17-documents]
   EditText@[63,1291][676,1417]  [1 screens: 20-scanner]
   View@[359,1291][655,1417]  [1 screens: 20-scanner]
== SMALL: 46 distinct
   ''  [5 screens: 12b-more-2, 17-documents, 18b-settings-2, 18d-settings-4, x-book-off-shelf]
   'Всички'  [3 screens: 01-home, 08b-news-2, x-book-off-shelf]
   'Инвентарен номер 399560'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Покажи всички (9)'  [2 screens: 01e-search-12, 02g-search-12]
   'Известия'  [1 screens: 05-my]
   'Запазени'  [1 screens: 08b-news-2]
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 1012 мс, последен 1060 мс | Пълно показване: медиана 1238 мс, последно 1266 мс | Насечени кадри по екрани | card/full: 73,0 % от 37 кадъра · най-бавен 429 мс | CPU време на кадъра (
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 1012 мс, последен 1060 мс" text="Пълно показване: медиана 1238 мс, последно 1266 мс" text="Насечени кадри по екрани" text="card/full: 73,0 % от 37 кадъра · най-бавен 429 мс" text="CPU време на кадъра (без видеокартата): средно 269 мс, най-бавен 546 мс" text="gallery: 64,9 % от 97 кадъра · най-бавен 215 мс" text="CPU време на кадъра (без видеокартата): средно 206 мс, най-бавен 419 мс" text="news: 64,1 % от 259 кадъра · най-бавен 231 мс" text="CPU време на кадъра (без 
APP W/E lines (pids ['5217', '6159', '12972', '19310']): 442 in 89 groups
      11  W/BasicSecureTextField: 	at uy#.d(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  E/ResourceType: Style contains key with bad entry: #
       6  W/IInputConnectionWrapper: getTextAfterCursor on inactive InputConnection
       6  W/IInputConnectionWrapper: getSelectedText on inactive InputConnection
       6  W/IInputConnectionWrapper: endBatchEdit on inactive InputConnection
       6  W/BasicSecureTextField: 	at ds#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at dv#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at pk#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at a#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at qk#.M#(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at qk#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at p#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       6  W/GoogleApiManager: The service for z# is not available: mx#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       5  E/eglCodecCommon: glUtilsParamSize: unknow param #
       5  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       5  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       5  W/BasicSecureTextField: 	at fj#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at pf#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at jm#.d(Unknown Source:#)
       5  W/BasicSecureTextField: 	at rf#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at e#.f(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.e(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.f(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5217', '6159', '12972', '19310']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=42 total=154
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30v49_36x

```
part w30v49_36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3925 ms
## V1. Dark theme (1.2.50)
## T-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP dark/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 г. · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP dark/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Сканирай · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP dark/01d-home-4: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP dark/01e-search-12: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | 122 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP dark/02-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/02b-filters: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP dark/02c-filters-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Манипулатор за преместване с · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел · Философия. Психология
CAP dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP dark/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03b-book-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03c-book-3: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Далечният селот · Още една · Към книгата · Затвори
CAP dark/05-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP dark/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на този телефо
CAP dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP dark/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/08b-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP dark/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/10-calendar: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/12-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP dark/12b-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
CAP dark/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP dark/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP dark/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/18-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP dark/18b-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP dark/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ
CAP dark/18d-settings-4: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат · ИЗВЕСТИЯ · Избери известията · Заемания, събития, съобщения
CAP dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP dark/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR dark: A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=8
CAP dark/x-shelf: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16 | front: app | texts=53 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
CAP dark/x-book-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (dark): 726 416 | Белият детството | (426, 328, 1027, 504) 
CAP dark/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP dark/x-book-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP dark/x-contacts-hours: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=28 ellipsized=0 | Покажи читалището на картата · Карта · Отвори сайта на читалището · Сайт · Адрес · пл. „9-ти септември“ 3, с. Я
CAP dark/x-search-screen: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
## V2. Font scale 2.0 (1.2.50)
## T-font200. All screens (1080x2400 px, density 420, font_scale 2.0, night no, app locale [bg-BG], rotation 0)
CAP font200/01-home: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font200/01b-home-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · Последни новини · СЪБИТИЕ · · 16.10.2026
CAP font200/01c-home-3: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Последни новини · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта · Искам да прочета · Контакти
CAP font200/01d-home-4: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
CAP font200/01e-search-12: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font200/02-catalog: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/02b-filters: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP font200/02c-filters-2: targets=17 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=18 ellipsized=0 | Манипулатор за преместване с · продължаващо издание · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел
CAP font200/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP font200/02g-search-12: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font200/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
CAP font200/03c-book-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=15 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Всички · Издателство · Сиела, Русе
CAP font200/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Белият морето — · Още една · Към книгата · Затвори
CAP font200/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font200/05b-my-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след  · Искам да прочета · Книги, които искаш да вземеш
CAP font200/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font200/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font200/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font200/08-news: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/08b-news-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=17 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP font200/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Назад
CAP font200/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font200/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/10-calendar: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font200/11-event: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Назад
CAP font200/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font200/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/12-more: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font200/12b-more-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Стани член · Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
CAP font200/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font200/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font200/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font200/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font200/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font200/17-documents: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font200/17b-documents-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Документи · Исторически публикации · Годишни отчети · 30.04.2026  · Отчет за дейността през 2025 · Отчетът за дейността през 20 · Учредителни документи · 30.0
CAP font200/18-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font200/18b-settings-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос · Черно (OLED)
CAP font200/18c-settings-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български · Сезонни украси
CAP font200/18d-settings-4: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Цветовете на телефона, взети · Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“
CAP font200/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font200/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font200/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font200/18h-notifications: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
WARN: settings item =Политика за поверителност|=Privacy policy not found
WARN: settings item =Условия за използване|=Terms of use not found
CAP font200/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font200/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Назад
CAP font200/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font200/19-login: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font200/20-scanner: targets=3 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · Назад · Сканиране
CAP font200/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font200: A11Y AGG: 52 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=10
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
CAP font200/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (font200): 726 445 | Белият детството | (426, 328, 1027, 563) 
CAP font200/x-book-off-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
CAP font200/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP font200/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP font200/x-search-screen: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Какво търсиш? · Търсенето обхваща каталога,  · Назад
## V3. Font scale 1.3 (1.2.50)
## T-font130. All screens (1080x2400 px, density 420, font_scale 1.3, night no, app locale [bg-BG], rotation 0)
CAP font130/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font130/01b-home-2: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · Последни новини · СЪБИТИЕ · · 16 октомври 2026 г.
CAP font130/01c-home-3: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Моите книги · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP font130/01d-home-4: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=32 ellipsized=0 | 18–23 · ДЕК · Коледа — Дядо Коледа пристиг · Коледни тържества в читалище · КОЛЕДНО · БИБЛИОТЕКА
CAP font130/01e-search-12: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font130/02-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/02b-filters: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP font130/02c-filters-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Манипулатор за преместване с · аудиодокумент · продължаващо издание · патент/стандарт · нотно издание · Раздел (жанр)
CAP font130/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP font130/02g-search-12: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font130/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година · Сигнатура
CAP font130/03c-book-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година · Сигнатура
CAP font130/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Изгубеният мечт · Още една · Към книгата · Затвори
CAP font130/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font130/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font130/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font130/08-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/08b-news-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=22 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Режим за четене
CAP font130/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха  · Назад · Групата за народни танци при
CAP font130/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font130/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/10-calendar: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font130/11-event: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/12-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font130/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
CAP font130/13-gallery: targets=7 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font130/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font130/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font130/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font130/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font130/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/18-settings: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130/18b-settings-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP font130/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Цветовете на телефона, взети · Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“
CAP font130/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат
CAP font130/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font130/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font130/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font130/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP font130/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP font130/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP font130/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font130/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font130/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Версия 1.2.50 (2001000) · Профил: чака · Студен старт · 4 · Първи кадър: медиана 2506 мс · Пълно показване: медиана 296 · Топъл старт · 3
CAP font130/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font130/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP font130/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font130: A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=7 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=6
CAP font130/x-shelf: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=18 | front: app | texts=51 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
CAP font130/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря днес в 08
BOOK TITLE (font130): 726 419 | Белият детството | (426, 328, 1027, 510) 
CAP font130/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP font130/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря днес в 08
CAP font130/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP font130/x-search-screen: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Какво търсиш? · Търсенето обхваща каталога, 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30v49_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30v49_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 177 screens analysed, 0 dumps failed; totals MISSING=17 DOUBLE=0 SAME-LABEL=4 SMALL(<48dp)=61
== MISSING: 17 distinct
   View@[42,296][1038,308]  [1 screens: 12b-more-2]
   View@[862,2311][1059,2400]  [1 screens: x-book-off-shelf]
   View@[42,1962][540,2127]  [1 screens: 01-home]
   View@[540,1962][1038,2127]  [1 screens: 01-home]
   View@[1030,1876][1080,2127]  [1 screens: 01b-home-2]
   View@[1030,843][1080,1141]  [1 screens: 01c-home-3]
   View@[1030,0][1080,245]  [1 screens: 01d-home-4]
   View@[42,1946][524,2337]  [1 screens: 13-gallery]
   View@[556,1946][1038,2337]  [1 screens: 13-gallery]
   View@[1030,1332][1080,1735]  [1 screens: 01c-home-3]
   View@[1030,309][1080,712]  [1 screens: 01d-home-4]
   View@[0,2112][1001,2127]  [1 screens: 02-catalog]
   View@[53,2323][837,2400]  [1 screens: 02b-filters]
   View@[53,192][708,275]  [1 screens: 02c-filters-2]
   View@[913,2319][1039,2400]  [1 screens: 17-documents]
   EditText@[63,1338][675,1464]  [1 screens: 20-scanner]
   View@[358,1338][654,1464]  [1 screens: 20-scanner]
== SMALL: 30 distinct
   'Всички'  [2 screens: 01-home, 08b-news-2]
   ''  [2 screens: 02c-filters-2, 12b-more-2]
   'Известия'  [1 screens: 05-my]
   'Запазени'  [1 screens: 08b-news-2]
   'Библиотека'  [1 screens: 08b-news-2]
   '2 Блага Димитрова 105 г. от ро'  [1 screens: 10-calendar]
   'Български'  [1 screens: 18c-settings-3]
   'Белият дома, Николай Симеонов'  [1 screens: x-shelf]
   'Белият пътя, Мила Здравкова'  [1 screens: x-shelf]
   'Времето на горите, Ивана Здрав'  [1 screens: x-shelf]
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 2506 мс, последен 2741 мс | Пълно показване: медиана 2965 мс, последно 3169 мс | Топъл старт · 3 | Първи кадър: медиана 2000 мс, последен 2003 мс | Пълно показване: медиана 2188 мс,
DIAG SCREEN (scrolled): text="Студен старт · 4" text="Първи кадър: медиана 2506 мс, последен 2741 мс" text="Пълно показване: медиана 2965 мс, последно 3169 мс" text="Топъл старт · 3" text="Първи кадър: медиана 2000 мс, последен 2003 мс" text="Пълно показване: медиана 2188 мс, последно 2247 мс" text="Насечени кадри по екрани" text="article: 16,5 % от 176 кадъра · най-бавен 762 мс" text="CPU време на кадъра (без видеокартата): средно 260 мс, най-бавен 1079 мс" text="catalog: 8,9 % от 582 кадъра · най-бавен 1192 мс" text="CPU време на кадъра (без видеокартата): средно 328 мс, най-бавен 1392 мс" text="event: 8,3 % от 193 кадъра · най-бавен 843 мс" text="CPU време на кадъра (без видеокартата): средно 277 мс, най-бавен 1
APP W/E lines (pids ['4129', '5119', '11313', '16778']): 1836 in 169 groups
     448  W/Codec2Client: query -- param skipped: index = #.
     317  W/ColorUtils: expected specified color aspects (#:#:#:#)
     137  W/HWUI: Image decoding logging dropped!
     112  E/MediaCodec: Media Quality Service not found.
     112  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     112  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      45  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      38  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      12  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
      10  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  W/BasicSecureTextField: 	at uy#.d(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at ds#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/g.chyavorec.app: Missing inline cache for void rw#.u()
       5  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       5  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       5  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       5  W/BasicSecureTextField: 	at fj#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at pf#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at jm#.d(Unknown Source:#)
       5  W/BasicSecureTextField: 	at rf#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at e#.f(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4129', '5119', '11313', '16778']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 52
   skipped-frames events=52 max=131 total=2222
== Davey: 140
   davey events=140 max=2610ms median=897ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30v50_26

```
part w30v50_26; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 2336 ms
## V1. Dark theme (1.2.50)
THEME (in-app, API 26) → yes
## T-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
CAP dark/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 11 ноември 2026 г. · Четем заедно – мъдростта на  · Сканирай · Читателска карта
CAP dark/01c-home-3: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | 18–23 · ДЕК · Коледа — Дядо Коледа пристиг · Коледни тържества в читалище · КОЛЕДНО · 20
CAP dark/01d-home-4: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | НАЙ-ЧЕТЕНИ И НОВИ · За теб · Пътят на пътя · Огънят на здрача · Дъхът на любовта · Забравеният звездите
CAP dark/01e-search-12: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP dark/02-catalog: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP dark/02g-search-12: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP dark/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03c-book-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Тишината на зим · Още една · Към книгата · Затвори
CAP dark/05-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP dark/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на този телефо
CAP dark/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP dark/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/08b-news-2: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP dark/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/10-calendar: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/12-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP dark/12b-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
CAP dark/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP dark/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP dark/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Тъмна · Размер на текста · Стандартен · Палитра
CAP dark/18b-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP dark/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=17 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
CAP dark/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Добави „Книга на деня“ · Всеки ден друга книга от кат · ИЗВЕСТИЯ · Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ
CAP dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP dark/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR dark: A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=4 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=15
CAP dark/x-shelf: targets=43 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=15 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/x-scrubber: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/x-scrub-K: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/x-book-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (dark): 726 351 | Белият детството | (426, 263, 1027, 439) 
CAP dark/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP dark/x-book-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP dark/x-contacts-hours: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=28 ellipsized=0 | Покажи читалището на картата · Карта · Отвори сайта на читалището · Сайт · Адрес · пл. „9-ти септември“ 3, с. Я
CAP dark/x-search-screen: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · СКОРОШНИ ТЪРСЕНИЯ
THEME (in-app, API 26) → no
## V2. Font scale 2.0 (1.2.50)
## T-font200. All screens (1080x2400 px, density 420, font_scale 2.0, night no, app locale , rotation 0)
CAP font200/01-home: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font200/01b-home-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · Последни новини · СЪСТАВИ · · 14.11.2026
CAP font200/01c-home-3: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Последни новини · Моите книги · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР
CAP font200/01d-home-4: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг · Коледни тържества в читалище
CAP font200/01e-search-12: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP font200/02-catalog: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP font200/02g-search-12: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font200/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font200/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP font200/03c-book-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=15 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Всички · Издателство · Сиела, Русе
CAP font200/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Тишината на меч · Още една · Към книгата · Затвори
CAP font200/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font200/05b-my-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след  · Искам да прочета · Книги, които искаш да вземеш
CAP font200/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font200/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font200/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font200/08-news: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/08b-news-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=18 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP font200/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Назад
CAP font200/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font200/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/10-calendar: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font200/11-event: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Назад
CAP font200/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font200/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/12-more: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font200/12b-more-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив
CAP font200/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font200/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font200/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font200/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font200/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font200/17-documents: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font200/17b-documents-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Документи · Исторически публикации · Отчет за дейността през 2025 · Отчетът за дейността през 20 · Учредителни документи · 30.0 · Устав на читалището
CAP font200/18-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=16 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font200/18b-settings-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос · Черно (OLED)
CAP font200/18c-settings-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Чисто черен фон в тъмната те · Език · Както системата · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“
CAP font200/18d-settings-4: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=8 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
CAP font200/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font200/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font200/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font200/18h-notifications: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
WARN: settings item =Политика за поверителност|=Privacy policy not found
WARN: settings item =Условия за използване|=Terms of use not found
CAP font200/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font200/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Назад
CAP font200/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font200/19-login: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font200/20-scanner: targets=3 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · Назад · Сканиране
CAP font200/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font200: A11Y AGG: 49 screens analysed, 0 dumps failed; totals MISSING=6 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=12
CAP font200/x-scrubber: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/x-scrub-K: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (font200): 726 380 | Белият детството | (426, 263, 1027, 498) 
CAP font200/x-book-off-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
CAP font200/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP font200/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP font200/x-search-screen: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · СКОРОШНИ ТЪРСЕНИЯ · Изчисти · 12
## V3. Font scale 1.3 (1.2.50)
## T-font130. All screens (1080x2400 px, density 420, font_scale 1.3, night no, app locale , rotation 0)
CAP font130/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font130/01b-home-2: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Моите книги · Читателска карта
CAP font130/01c-home-3: targets=20 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=31 ellipsized=0 | Моите книги · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP font130/01d-home-4: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Нови постъпления · Към каталога · Читалище · Затворено · отвар · Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3
CAP font130/01e-search-12: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
WARN: tab bar not reached
CAP font130/02-catalog: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP font130/02g-search-12: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font130/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font130/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година
CAP font130/03c-book-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Гарфилд, Джудит и др. · Налична · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година
CAP font130/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Пътят на мечтит · Още една · Към книгата · Затвори
CAP font130/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font130/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font130/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font130/08-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/08b-news-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=23 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Режим за четене
CAP font130/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха  · Назад
CAP font130/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font130/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/10-calendar: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font130/11-event: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/12-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font130/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=26 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP font130/13-gallery: targets=7 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font130/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font130/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font130/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font130/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font130/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/18-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130/18b-settings-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Злато и жито · Зелено и сребро · Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Език
CAP font130/18c-settings-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
CAP font130/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат · ИЗВЕСТИЯ · Избери известията · Заемания, събития, съобщения
CAP font130/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font130/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font130/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font130/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP font130/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP font130/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP font130/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font130/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font130/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Версия 1.2.50 (2001000) · Профил: няма · Студен старт · 4 · Първи кадър: медиана 1243 мс · Пълно показване: медиана 169 · Насечени кадри по екрани
CAP font130/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font130/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP font130/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font130: A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=6 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16
CAP font130/x-shelf: targets=43 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=15 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/x-scrubber: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/x-scrub-K: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря днес в 08
BOOK TITLE (font130): 726 354 | Белият детството | (426, 263, 1027, 445) 
CAP font130/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP font130/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря днес в 08
CAP font130/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP font130/x-search-screen: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · СКОРОШНИ ТЪРСЕНИЯ · Изчисти
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30v50_26 (API 26, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30v50_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 174 screens analysed, 0 dumps failed; totals MISSING=18 DOUBLE=0 SAME-LABEL=4 SMALL(<48dp)=81
== MISSING: 18 distinct
   View@[0,2014][1080,2064]  [1 screens: 01d-home-4]
   View@[913,2060][1039,2105]  [1 screens: 08b-news-2]
   View@[1045,390][1080,516]  [1 screens: 10-calendar]
   View@[42,231][1038,245]  [1 screens: 12b-more-2]
   View@[0,2060][1001,2064]  [1 screens: x-scrub-K]
   View@[860,2246][1059,2274]  [1 screens: x-book-off-shelf]
   View@[42,1897][540,2064]  [1 screens: 01-home]
   View@[540,1897][1038,2064]  [1 screens: 01-home]
   View@[1030,1544][1080,1842]  [1 screens: 01b-home-2]
   View@[1030,555][1080,853]  [1 screens: 01c-home-3]
   View@[42,1881][524,2274]  [1 screens: 13-gallery]
   View@[556,1881][1038,2274]  [1 screens: 13-gallery]
   View@[126,0][954,19]  [1 screens: 01c-home-3]
   View@[1030,1264][1080,1667]  [1 screens: 01c-home-3]
   View@[1030,200][1080,603]  [1 screens: 01d-home-4]
   View@[913,2254][1039,2274]  [1 screens: 17-documents]
   EditText@[63,1291][676,1417]  [1 screens: 20-scanner]
   View@[359,1291][655,1417]  [1 screens: 20-scanner]
== SMALL: 46 distinct
   ''  [4 screens: 08b-news-2, 12b-more-2, 17-documents, x-book-off-shelf]
   'Всички'  [3 screens: 01-home, 08b-news-2, x-book-off-shelf]
   'Инвентарен номер 399560'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Празници, сезони и обичаи: поз'  [2 screens: 18c-settings-3, 18d-settings-4]
   'Покажи всички (9)'  [2 screens: 01e-search-12, 02g-search-12]
   'Известия'  [1 screens: 05-my]
   'Запазени'  [1 screens: 08b-news-2]
   'Библиотека'  [1 screens: 08b-news-2]
   '2 Блага Димитрова 105 г. от ро'  [1 screens: 10-calendar]
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 1243 мс, последен 1241 мс | Пълно показване: медиана 1691 мс, последно 1718 мс | Насечени кадри по екрани | want-to-read: 87,1 % от 295 кадъра · най-бавен 308 мс | CPU време на кадъ
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 1243 мс, последен 1241 мс" text="Пълно показване: медиана 1691 мс, последно 1718 мс" text="Насечени кадри по екрани" text="want-to-read: 87,1 % от 295 кадъра · най-бавен 308 мс" text="CPU време на кадъра (без видеокартата): средно 194 мс, най-бавен 476 мс" text="card/full: 81,3 % от 32 кадъра · най-бавен 588 мс" text="CPU време на кадъра (без видеокартата): средно 383 мс, най-бавен 732 мс" text="documents: 79,1 % от 91 кадъра · най-бавен 313 мс" text="CPU време на ка
APP W/E lines (pids ['5071', '6141', '12918', '19253']): 450 in 90 groups
      11  W/BasicSecureTextField: 	at uy#.d(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
      10  E/ResourceType: Style contains key with bad entry: #
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  W/IInputConnectionWrapper: getTextAfterCursor on inactive InputConnection
       6  W/IInputConnectionWrapper: getSelectedText on inactive InputConnection
       6  W/IInputConnectionWrapper: endBatchEdit on inactive InputConnection
       6  W/BasicSecureTextField: 	at ds#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at dv#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at pk#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at a#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at qk#.M#(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at qk#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at p#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       6  W/GoogleApiManager: The service for z# is not available: mx#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       5  W/IInputConnectionWrapper: beginBatchEdit on inactive InputConnection
       5  W/IInputConnectionWrapper: getTextBeforeCursor on inactive InputConnection
       5  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       5  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       5  W/BasicSecureTextField: 	at fj#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at pf#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at hu#.invoke(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at jm#.d(Unknown Source:#)
       5  W/BasicSecureTextField: 	at rf#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       5  W/BasicSecureTextField: 	at e#.f(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5071', '6141', '12918', '19253']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=48 total=196
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w30v50_36x

```
part w30v50_36x; APK: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
base APK: 1.2.48 7d9670d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4856510 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.50 28b78c0 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4930138 bytes
installed:  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3869 ms
## V1. Dark theme (1.2.50)
## T-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP dark/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 г. · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP dark/01c-home-3: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
CAP dark/01d-home-4: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP dark/02-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/02b-filters: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP dark/02c-filters-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Манипулатор за преместване с · Раздел (жанр) · Общ отдел · Философия. Психология · Религия · Обществени науки
CAP dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP dark/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP dark/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03b-book-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/03c-book-3: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Всички опасни н · Още една · Към книгата · Затвори
CAP dark/05-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP dark/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на този телефо
CAP dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP dark/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/08b-news-2: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=26 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP dark/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP dark/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/10-calendar: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP dark/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP dark/12-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP dark/12b-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
CAP dark/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP dark/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP dark/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP dark/18-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP dark/18b-settings-2: targets=11 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Зелено и сребро · Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети
CAP dark/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
CAP dark/18d-settings-4: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=17 ellipsized=0 | Всеки ден друга книга от кат · ИЗВЕСТИЯ · Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване
CAP dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP dark/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR dark: A11Y AGG: 53 screens analysed, 0 dumps failed; totals MISSING=3 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=8
CAP dark/x-shelf: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16 | front: app | texts=53 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
CAP dark/x-book-off-shelf: targets=10 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (dark): 726 416 | Белият детството | (426, 328, 1027, 504) 
CAP dark/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP dark/x-book-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP dark/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP dark/x-search-screen: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
## V2. Font scale 2.0 (1.2.50)
## T-font200. All screens (1080x2400 px, density 420, font_scale 2.0, night no, app locale [bg-BG], rotation 0)
CAP font200/01-home: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font200/01b-home-2: targets=13 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=18 ellipsized=1 [Търси книга, новина, събитие…] | Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка · Скрий поздрава · Лента за търсене · Търси книга, новина, събитие
CAP font200/01c-home-3: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Последни новини · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта · Искам да прочета · Контакти
CAP font200/01d-home-4: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=23 ellipsized=0 | Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития · Всички · 18–23
CAP font200/01e-search-12: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font200/02-catalog: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/02b-filters: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP font200/02c-filters-2: targets=17 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Манипулатор за преместване с · аудиодокумент · продължаващо издание · патент/стандарт · нотно издание · Раздел (жанр)
CAP font200/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP font200/02g-search-12: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font200/03-book: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font200/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP font200/03c-book-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=15 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Всички · Издателство · Сиела, Русе
CAP font200/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Дългият войната · Още една · Към книгата · Затвори
CAP font200/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font200/05b-my-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след  · Искам да прочета · Книги, които искаш да вземеш
CAP font200/06-card: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font200/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font200/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font200/08-news: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/08b-news-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=19 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP font200/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Назад
CAP font200/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font200/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/10-calendar: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font200/11-event: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Назад
CAP font200/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font200/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font200/12-more: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font200/12b-more-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив
CAP font200/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font200/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font200/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font200/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font200/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font200/17-documents: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font200/17b-documents-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Документи · Исторически публикации · Отчет за дейността през 2025 · Отчетът за дейността през 20 · Учредителни документи · 30.0 · Устав на читалището
CAP font200/18-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font200/18b-settings-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP font200/18c-settings-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български · Сезонни украси
CAP font200/18d-settings-4: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Цветовете на телефона, взети · Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“
CAP font200/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font200/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font200/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font200/18h-notifications: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
WARN: settings item =Политика за поверителност|=Privacy policy not found
WARN: settings item =Условия за използване|=Terms of use not found
CAP font200/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font200/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Назад
CAP font200/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font200/19-login: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font200/20-scanner: targets=3 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · Назад · Сканиране
CAP font200/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font200: A11Y AGG: 52 screens analysed, 0 dumps failed; totals MISSING=10 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=13
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
CAP font200/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK TITLE (font200): 726 445 | Белият детството | (426, 328, 1027, 563) 
CAP font200/x-book-off-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
CAP font200/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP font200/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP font200/x-search-screen: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Какво търсиш? · Търсенето обхваща каталога,  · Назад
## V3. Font scale 1.3 (1.2.50)
## T-font130. All screens (1080x2400 px, density 420, font_scale 1.3, night no, app locale [bg-BG], rotation 0)
CAP font130/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Св. Евстратий и Евгений · Честит имен ден на Евгений и · Изпрати честитка
CAP font130/01b-home-2: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Последни новини · СЪБИТИЕ · · 16 октомври 2026 г. · Фолклорно пътешествие из Пир · Моите книги · Читателска карта
CAP font130/01c-home-3: targets=20 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=31 ellipsized=0 | Моите книги · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP font130/01d-home-4: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Нови постъпления · Към каталога · Читалище · Затворено · отвар · Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3
CAP font130/01e-search-12: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font130/02-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/02b-filters: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP font130/02c-filters-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Манипулатор за преместване с · продължаващо издание · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел
CAP font130/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP font130/02g-search-12: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP font130/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP font130/03b-book-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година · Сигнатура
CAP font130/03c-book-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Не е на рафта · Наличност към 09.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08 · Година · Сигнатура
CAP font130/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Бал на чувстват · Още една · Към книгата · Затвори
CAP font130/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Срокове и удължаване · след 
CAP font130/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font130/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font130/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font130/08-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/08b-news-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=23 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Режим за четене
CAP font130/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха  · Назад · Групата за народни танци при
CAP font130/09c-reader-sheet: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font130/09d-share-sheet: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/10-calendar: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font130/11-event: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP font130/11c-event-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/12-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP font130/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
CAP font130/13-gallery: targets=7 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP font130/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font130/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font130/16-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP font130/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168 · Секретар: Даниела Цвяткова
CAP font130/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP font130/18-settings: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130/18b-settings-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP font130/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Цветовете на телефона, взети · Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“
CAP font130/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат
CAP font130/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font130/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font130/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font130/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP font130/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 13 де · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP font130/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP font130/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.50 (2001000) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font130/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.50 (2001000)
CAP font130/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Времената на стартиране и пл · Версия 1.2.50 (2001000) · Профил: чака · Студен старт · 4 · Първи кадър: медиана 2222 мс · Пълно показване: медиана 253
CAP font130/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font130/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP font130/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font130: A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=6 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=10
CAP font130/x-shelf: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=18 | front: app | texts=51 ellipsized=0 | 12 · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
CAP font130/x-book-off-shelf: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 09.12.2026 · Отдел: за деца · Затворено · отваря днес в 08
BOOK TITLE (font130): 726 419 | Белият детството | (426, 328, 1027, 510) 
CAP font130/x-book-off-shelf-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | Година · Сигнатура · Раздел · Език · Искам да прочета · Попитай библиотеката
CAP font130/x-book-grouped: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 09.12.2026 · Отдел: краеведски · Затворено · отваря днес в 08
CAP font130/x-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP font130/x-search-screen: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Какво търсиш? · Търсенето обхваща каталога, 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w30v50_36x (API 36, 1.2.50): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w30v50_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 176 screens analysed, 0 dumps failed; totals MISSING=20 DOUBLE=0 SAME-LABEL=4 SMALL(<48dp)=66
== MISSING: 20 distinct
   View@[0,2078][1080,2127]  [1 screens: 08b-news-2]
   View@[42,296][1038,308]  [1 screens: 12b-more-2]
   View@[84,296][370,431]  [1 screens: 18b-settings-2]
   View@[862,2311][1059,2400]  [1 screens: x-book-off-shelf]
   View@[42,1962][540,2127]  [1 screens: 01-home]
   View@[540,1962][1038,2127]  [1 screens: 01-home]
   View@[1030,1590][1080,1888]  [1 screens: 01b-home-2]
   View@[1030,603][1080,901]  [1 screens: 01c-home-3]
   View@[42,1946][524,2337]  [1 screens: 13-gallery]
   View@[556,1946][1038,2337]  [1 screens: 13-gallery]
   View@[42,2033][540,2127]  [1 screens: 01b-home-2]
   View@[540,2033][1038,2127]  [1 screens: 01b-home-2]
   View@[1030,1657][1080,2060]  [1 screens: 01c-home-3]
   View@[1030,670][1080,1073]  [1 screens: 01d-home-4]
   View@[0,2112][1001,2127]  [1 screens: 02-catalog]
   View@[53,2323][837,2400]  [1 screens: 02b-filters]
   View@[53,2323][511,2400]  [1 screens: 02c-filters-2]
   View@[913,2319][1039,2400]  [1 screens: 17-documents]
   EditText@[63,1338][675,1464]  [1 screens: 20-scanner]
   View@[358,1338][654,1464]  [1 screens: 20-scanner]
== SMALL: 33 distinct
   'Всички'  [2 screens: 01-home, 08b-news-2]
   ''  [2 screens: 01b-home-2, 12b-more-2]
   'Известия'  [1 screens: 05-my]
   'Запазени'  [1 screens: 08b-news-2]
   'Библиотека'  [1 screens: 08b-news-2]
   '2 Блага Димитрова 105 г. от ро'  [1 screens: 10-calendar]
   'Всеки ден друга книга от катал'  [1 screens: 18d-settings-4]
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 2222 мс, последен 2435 мс | Пълно показване: медиана 2532 мс, последно 2879 мс | Топъл старт · 2 | Първи кадър: медиана 1681 мс, последен 1890 мс | Пълно показване: медиана 1879 мс,
DIAG SCREEN (scrolled): text="Студен старт · 4" text="Първи кадър: медиана 2222 мс, последен 2435 мс" text="Пълно показване: медиана 2532 мс, последно 2879 мс" text="Топъл старт · 2" text="Първи кадър: медиана 1681 мс, последен 1890 мс" text="Пълно показване: медиана 1879 мс, последно 2022 мс" text="Насечени кадри по екрани" text="article: 16,5 % от 194 кадъра · най-бавен 1197 мс" text="CPU време на кадъра (без видеокартата): средно 210 мс, най-бавен 1617 мс" text="catalog: 9,9 % от 626 кадъра · най-бавен 1098 мс" text="CPU време на кадъра (без видеокартата): средно 288 мс, най-бавен 1469 мс" text="event: 5,4 % от 205 кадъра · най-бавен 653 мс" text="CPU време на кадъра (без видеокартата): средно 234 мс, най-бавен 
APP W/E lines (pids ['4354', '5168', '11225', '16715']): 1861 in 159 groups
     436  W/Codec2Client: query -- param skipped: index = #.
     306  W/ColorUtils: expected specified color aspects (#:#:#:#)
     132  W/HWUI: Image decoding logging dropped!
     109  E/MediaCodec: Media Quality Service not found.
     109  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     109  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      43  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      35  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      13  W/BasicSecureTextField: 	at uy#.d(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
      11  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/BasicSecureTextField: 	at dv#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at pk#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at a#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at qk#.M#(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at qk#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at u#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at p#.c(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       6  W/BasicSecureTextField: 	at fj#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
       6  W/BasicSecureTextField: 	at ds#.a(r#-map-id-a#caa#aaf#b#f#f#e#c#bb#fc#eac#dbc#e:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4354', '5168', '11225', '16715']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 37
   skipped-frames events=37 max=90 total=1546
== Davey: 97
   davey events=97 max=1657ms median=883ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

