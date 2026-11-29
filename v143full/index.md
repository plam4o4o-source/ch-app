# Full emulator test of main 474be27 (release v1.2.43 + two dependency bumps); A/B parts against v1.2.42 (5a14578)

TEMPORARY test on debug/full-test-143: main 474be27 (release v1.2.43 + two dependency bumps), no app code changed.

- `app.apk` — prodRelease (minified) x86_64, throwaway key, org.chyavorec.app; `app-dev.apk` — devDebug (demo sign-in
  DEMO-0001); `app-base.apk` — v1.2.42 as org.chyavorec.app.b (A/B in one emulator run); `app-base-upd.apk` — v1.2.42
  as org.chyavorec.app (update, cold start A/B); `app-new-upd-local.apk` — main with versionCode-1 and the update
  manifest on the runner (the in-app update dialog).
- New parts (`ft.sh`): `vis33a` (bg light + dark), `vis33b` (en light + dark), `vis36x` (API 36: bg light, en dark) —
  every screen: `shots/tour/<config>/` is the tour, `<config>-new` the newer screens (embroidery, old newspaper,
  timeline, quiz, settings, event), `<config>-x` „Дари спомен“ and the empty states; `big33` — font 1.3 + dark, font
  1.5 + dark + English, phone landscape; `fn33` / `fn36x` — crawl of every target on Начало / Моето / Още, catalogue,
  „Искам да прочета“, gallery, settings through the UI; `w25a33` / `w25a36x` — the 1.2.43 features („Отворено сега“
  by device time, empty states, the first frames after a tab switch and after Back from a book, animations off);
  `dv33` / `dv36x` — devDebug with the demo sign-in (card, loans, renew, messages, diary, the sign-out dialog with the
  diary checkbox, loan reminders by weekday); `pf33` / `pf36x` — main-thread CPU per frame of the main flows (Perfetto,
  as in v142perf), main against v1.2.42, and memory; `st33` — cold start A/B; `ntf33` — notification settings.
- Parts of the older harness files, as they were: `smk33` `smk36x` (crash smoke: timeline, quiz to 5/5, event and
  calendar, „Дари спомен“, share to the app, dark, font 2.0, tablet), `c36` (API 36: tour, rotation, process death,
  monkey), `tour38b` (font 1.3, 320 dp, tablet), `robust` (rotation and process death on every screen), `offline`,
  `func`, `dev38`, `perf38` (idle CPU, jank, memory), `mon38` (monkey 2 × 6000), `upd33` (v1.2.42 → main with state),
  `dm33` (in-app update from a local HTTPS server), `wd33` (widgets), `onb36` (first launch), `gtb33` `gtb36x` `fbk33`
  `fty33` (frame CPU A/B: tab entries, Back from a book, typing in the catalogue search).
- Section titles inside the older parts still carry the version numbers they were written for (1.2.35 … 1.2.40):
  „new“ is always main 474be27 and „base“ v1.2.42.
- Host CPUs of the runners differ (a part can be 2× slower than another): compare numbers only within one part.
- The device clock is changed in `w25a*` and `dv*` (the „Отворено сега“ badge and the loan reminders depend on the
  weekday and the hour); it is set back from the runner's clock at the end of the part.

## Runs and parts

debug/full-test-143 (runs in runs.txt, latest 46302795607 @ 422eb5c). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x or is c36 (API 36). Screenshots are JPEG, scaled down; sheets/ = contact sheets. The previous full test: [../v135full/index.md](../v135full/index.md); the last frame-time A/B: [../v142perf/index.md](../v142perf/index.md).

| part | status |
|---|---|
| big33 | COMPLETE; part=big33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| c36 | COMPLETE; part=c36 target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| cr33 | COMPLETE; part=cr33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| cr36x | COMPLETE; part=cr36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| dev33 | COMPLETE; part=dev33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| dev38 | COMPLETE; part=dev38 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| dm33 | COMPLETE; part=dm33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| dv33 | COMPLETE; part=dv33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| dv36x | COMPLETE; part=dv36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| fbk33 | COMPLETE; part=fbk33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| fn33 | COMPLETE; part=fn33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| fn36x | COMPLETE; part=fn36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| fty33 | COMPLETE; part=fty33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| func | COMPLETE; part=func target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| gtb33 | COMPLETE; part=gtb33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| gtb36x | COMPLETE; part=gtb36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| mon38 | COMPLETE; part=mon38 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| ntf33 | COMPLETE; part=ntf33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| offline | COMPLETE; part=offline target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| onb36 | COMPLETE; part=onb36 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| perf38 | COMPLETE; part=perf38 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| pf33 | COMPLETE; part=pf33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| pf36x | COMPLETE; part=pf36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| robust | COMPLETE; part=robust target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| smk33 | COMPLETE; part=smk33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| smk36x | COMPLETE; part=smk36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| st33 | COMPLETE; part=st33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| tour38b | COMPLETE; part=tour38b target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| upd33 | COMPLETE; part=upd33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| vis33a | COMPLETE; part=vis33a target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| vis33b | COMPLETE; part=vis33b target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| vis36x | COMPLETE; part=vis36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w25a33 | COMPLETE; part=w25a33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w25a36x | COMPLETE; part=w25a36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| wd33 | COMPLETE; part=wd33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |

```
1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest)
1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest)
devDebug 1.2.43 474be27 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key)
1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000299; update manifest: https://10.0.2.2:8443/update.json (local test server)
1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest)
app-base-upd.apk 4682818 bytes
app-base.apk 4682814 bytes
app-dev.apk 28985858 bytes
app-new-upd-local.apk 4701802 bytes
app.apk 4701886 bytes
helper.apk 21019 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 3900445 | 7650092
res | 420301 | 795744
resources.arsc | 303780 | 303780
assets/dexopt | 21915 | 21915
lib/arm64-v8a | 8642 | 20472
lib/x86_64 | 7426 | 18184
lib/armeabi-v7a | 6601 | 13116
other | 5733 | 25296
META-INF | 845 | 1288
TOTAL (entries) | 4675688 | 8849887

## big33

```
part big33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15700 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3253 ms
## T-font130-dark. All screens (1080x2400 px, density 420, font_scale 1.3, night yes, app locale [bg-BG], rotation 0)
CAP font130-dark/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP font130-dark/01b-home-2: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP font130-dark/01c-home-3: targets=20 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития · Всички · 1
CAP font130-dark/01d-home-4: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | БИБЛИОТЕКА · Нови постъпления · Към каталога · Затворено · отваря утре в 08 · Дъхът на спомените — том 3 · Гласът на реката
CAP font130-dark/02-catalog: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP font130-dark/02b-filters: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP font130-dark/02c-filters-2: targets=23 MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=24 ellipsized=0 | Манипулатор за преместване с · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел · Философия. Психология
CAP font130-dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP font130-dark/02e-shelf: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=50 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP font130-dark/02f-shelf-2: targets=44 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=21 | front: app | texts=46 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP font130-dark/02g-search-12: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP font130-dark/03-book: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP font130-dark/03b-book-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Библиографски данни · Издателство · Сиела, Русе · Година · 1972 · ISBN
CAP font130-dark/03c-book-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ISBN · 9789546551135 · Език · български · Вид · графично издание
CAP font130-dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Завръщането на  · Още една · Към книгата · Затвори
CAP font130-dark/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP font130-dark/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта · Добави номера от своята карт
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
CAP font130-dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font130-dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font130-dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font130-dark/08-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130-dark/08b-news-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=22 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130-dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP font130-dark/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=3 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · Назад
CAP font130-dark/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font130-dark/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130-dark/10-calendar: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font130-dark/11-event: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP font130-dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP font130-dark/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130-dark/12-more: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP font130-dark/12b-more-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP font130-dark/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP font130-dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font130-dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font130-dark/16-contacts: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP font130-dark/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време · Затворено · отваря утре в 08 · Понеделник: 08:00 – 16:30
CAP font130-dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP font130-dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP font130-dark/18-settings: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130-dark/18b-settings-2: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език
CAP font130-dark/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=14 ellipsized=0 | Цветовете на телефона, взети · Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“
CAP font130-dark/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=14 ellipsized=0 | Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат
CAP font130-dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font130-dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font130-dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font130-dark/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
WARN: settings item =Политика за поверителност|=Privacy policy not found
CAP font130-dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP font130-dark/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font130-dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP font130-dark/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Времената на стартиране и пл · Версия 1.2.43 (2000300) · Профил: чака · Студен старт · 2 · Първи кадър: медиана 1744 мс · Пълно показване: медиана 194
CAP font130-dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font130-dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP font130-dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font130-dark: A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=11 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=46
## NP-font130-dark-new (brief). New screens (1080x2400 px, density 420, font_scale 1.3, night yes, app locale [bg-BG], rotation 0)
CAP font130-dark-new/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP font130-dark-new/02-more: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP font130-dark-new/em-01-open: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 0 → after 6 taps + a stroke 17
CAP font130-dark-new/em-02-stitched: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 17 → 6
EMB redo: 6 → 17
EMB save: text="Моите шевици" 
CAP font130-dark-new/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP font130-dark-new/np-01-list: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2718 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP font130-dark-new/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=30 std=25.0
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2533 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" text="Няма интернет връзк
CAP font130-dark-new/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели · Няма интернет връзка
NEWSPAPER offline page content: mean=30 std=25.1
CAP font130-dark-new/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=3 ellipsized=1 [Зареждане…] | Зареждане… · Назад · Лента на времето
CAP font130-dark-new/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP font130-dark-new/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | 17 дек. 1922. Възстановяване · Дейността се възобновява под · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание · Уставът е приет на 22 януари
QUIZ ready after 1997 ms: text="Въпрос 1 от 5" text="Какво се случва в читалището през 1922 г.?" text="Театрален кръжец и зараждане на идеята" text="Възстановяване и официално учредяване" text="Прекъсване от войните" text="Организирано читалищно дело" content-desc="
CAP font130-dark-new/qz-01-q1: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP font130-dark-new/qz-01-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Не точно
CAP font130-dark-new/qz-06-result: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
QUIZ result: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
CAP font130-dark-new/st-01: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130-dark-new/st-02: targets=9 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=12 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP font130-dark-new/st-03: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=14 ellipsized=0 | Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога
CAP font130-dark-new/st-04: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат · ИЗВЕСТИЯ
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP font130-dark-new/11-event: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
NP font130-dark-new: FATAL(any process)=0 of the app=0 ANR=0; app process 12886; logcat app errors: 0
## X-font130-dark. „Дари спомен“ (1080x2400 px, density 420, font_scale 1.3, night yes, app locale [bg-BG], rotation 0)
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text="Пет въпроса всеки ден" text="ПРИЛОЖЕНИЕТО" text="Настройки" text="Политика за поверителност" te
## E-font130-dark-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.3, night yes, app locale [bg-BG], rotation 0)
CAP font130-dark-x/60-empty-catalog: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue font130-dark-x: text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-desc="Подреждане" cont
CAP font130-dark-x/61-search-start: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP font130-dark-x/61b-empty-search: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search font130-dark-x: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP font130-dark-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list font130-dark-x: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
EXTRA font130-dark: FATAL(any process)=0 of the app=0 ANR=0; app process 12886
MEM font130-dark-after-tour (raw) PSS=86010KB  Java=21188KB  Native=27868KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=14)  RSS=167528KB  Views=20 Activities=1
MEM font130-dark-after-tour (trimmed) PSS=78213KB  Java=11520KB  Native=26952KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=14)  RSS=163516KB  Views=13 Activities=1
## T-font150-en-dark. All screens (1080x2400 px, density 420, font_scale 1.5, night yes, app locale [en-US], rotation 0)
CAP font150-en-dark/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=18 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP font150-en-dark/01b-home-2: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Latest news · БИБЛИОТЕКА · · November 25, 2026 · Ден на четенето 2026 – „Чете · My books · Library card
CAP font150-en-dark/01c-home-3: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | My books · Library card · Want to read · Contacts · CALENDAR · Upcoming events
CAP font150-en-dark/01d-home-4: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | LIBRARY · New arrivals · Open catalogue · Closed · opens tomorrow at 0 · Дъхът на спомените — том 3 · Гласът на реката
CAP font150-en-dark/02-catalog: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=43 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP font150-en-dark/02b-filters: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Drag handle · Filters · Reset filters · Available only · Document type · книга
CAP font150-en-dark/02c-filters-2: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=2 | front: app | texts=20 ellipsized=0 | Drag handle · електронен документ · графично издание · аудиодокумент · продължаващо издание · патент/стандарт
CAP font150-en-dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Best match  ✓ · Title (A–Z) · Author (A–Z) · Year (newest first) · Year (oldest first) · Recently added
CAP font150-en-dark/02e-shelf: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=50 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP font150-en-dark/02f-shelf-2: targets=44 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=21 | front: app | texts=46 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP font150-en-dark/02g-search-12: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | 12 · Clear · Everything · Title · Author · ISBN
CAP font150-en-dark/03-book: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Спомен за здрача · Веска Пенчева · Not on the shelf · Availability as of Nov 9, 20 · Closed · opens tomorrow at 0 · Want to read
CAP font150-en-dark/03b-book-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year · 1972
CAP font150-en-dark/03c-book-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | български · Type · графично издание · Section · Language. Literature (UDC 82 · Keywords
CAP font150-en-dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Suggestion: Спомен за пътя — · Another one · Open the book · Close
CAP font150-en-dark/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Borrowed books and due dates
CAP font150-en-dark/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Borrowed books and due dates
CAP font150-en-dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345 · Show card
CAP font150-en-dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Close · LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345
CAP font150-en-dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
CAP font150-en-dark/08-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP font150-en-dark/08b-news-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=21 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP font150-en-dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · Reading mode · Aa
CAP font150-en-dark/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=3 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · Back
CAP font150-en-dark/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Close sheet · Drag handle · Reading mode · Font size · Aa · Small text
CAP font150-en-dark/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP font150-en-dark/10-calendar: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | News · Calendar · Subscribe to the calendar · Calendar view · All · Библиотека
CAP font150-en-dark/11-event: targets=6 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Thursday, December 3, 2026,  · Международен ден на инвалида · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Програма с клуба на инвалида · Add to calendar
CAP font150-en-dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Thursday, December 3, 2026,  · Международен ден на инвалида · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Програма с клуба на инвалида · Add to calendar
CAP font150-en-dark/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP font150-en-dark/12-more: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP font150-en-dark/12b-more-2: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=21 ellipsized=0 | Gallery · Photos from the website · Donate a memory · Old photos for the archive · Documents & archive · Statute, reports, jubilee ne
CAP font150-en-dark/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 photos · Фотодокументална изложба · 4 photos · Фолклорна група „Явор“ · 6 photos · Клуб за народни танци
CAP font150-en-dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Have old photos? Donate a me · Photo 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font150-en-dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 9 · Close · 1 / 9 · Share · Open on the website
CAP font150-en-dark/16-contacts: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CAP font150-en-dark/16b-contacts-2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Contact persons · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Email · chitalishte_yavorec@abv.bg · Opening hours
CAP font150-en-dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP font150-en-dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP font150-en-dark/18-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP font150-en-dark/18b-settings-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Levski · Green and silver · Shevitsa · Red, black and ivory · Black (OLED) · Pure black background in the
CAP font150-en-dark/18c-settings-3: targets=6 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Colours from wallpaper · Material You colours from yo · Language · English · Seasonal decorations · Holidays, seasons and tradit
CAP font150-en-dark/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Holidays, seasons and tradit · Shake for “Surprise me” · Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an
CAP font150-en-dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Text size · Multiplies the font size set · Small · Standard · Large · Extra large
CAP font150-en-dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
CAP font150-en-dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
CAP font150-en-dark/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Notifications are prepared o · Messages · Messages the centre sends to · News · A new post on the website · Events
WARN: settings item =Политика за поверителност|=Privacy policy not found
CAP font150-en-dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Purpose · The app provides information · Content · News, events, photos and tex · Book availability · Catalogue availability is in
CAP font150-en-dark/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Chitalishte Yavorets · Community Centre “Vasil Levs · Version 1.2.43 (2000300) · The official mobile app of t · Where the data comes from · News, events, photos, docume
CAP font150-en-dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.43 (2000300)
CAP font150-en-dark/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Start-up times and screen sm · Version 1.2.43 (2000300) · Profile: waiting · Cold start · 4 · First frame: median 1293 ms, · Fully drawn: median 1823 ms,
CAP font150-en-dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Sample library card with nam · This is how your card will l · Reader sign-in · Reader number · PIN (from the library) · Show PIN
CAP font150-en-dark/20-scanner: targets=3 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Back · Scan
CAP font150-en-dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
TOUR font150-en-dark: A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=49
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history of the centre since 1900" text="Know Yavorets" text="Five questions every day" text="THE APP" text="Settings" text="Privacy policy
## E-font150-en-dark-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.5, night yes, app locale [en-US], rotation 0)
CAP font150-en-dark-x/60-empty-catalog: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | 12qqzzxxqq · Clear · Everything · Title · Author · ISBN
EMPTY catalogue font150-en-dark-x: text="12qqzzxxqq" content-desc="Clear" text="Everything" text="Title" text="Author" text="ISBN" text="No books match this search." text="Try another word, check the spelling or remove filters." text="Catalogue" content-desc="Surprise me" content-desc="Shelf" content-desc="Sort" content-desc="Filters
CAP font150-en-dark-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
WANT list font150-en-dark-x: text="Your list is empty" text="Mark a book with “Want to read” on its catalogue page — here you’ll see whether it’s on the shelf." content-desc="Back" text="Want to read" 
CAP font150-en-dark-x/70-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Timeline · From 1900 to today · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP font150-en-dark-x/70b-timeline-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | 1912–1918. Прекъсване от вой · Прекъсване от войните · Балканската война (1912) пре · 17 дек. 1922. Възстановяване · 17 дек. 1922 · Възстановяване и официално у
CAP font150-en-dark-x/71-quiz: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Tomorrow will be better — Ya · 1/5 · 1 correct out of 5 · Embroider your answers · Streak: 1 day in a row · New questions tomorrow.
TOUR_ROT=1: screen now 2400x1080
## T-landscape-light. All screens (2400x1080 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 1)
CAP landscape-light/01-home: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP landscape-light/01b-home-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · Лента за търсене
CAP landscape-light/01c-home-3: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
CAP landscape-light/01d-home-4: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Моите книги
CAP landscape-light/01e-search-12: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP landscape-light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP landscape-light/02b-filters: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP landscape-light/02c-filters-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP landscape-light/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP landscape-light/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP landscape-light/02f-shelf-2: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP landscape-light/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP landscape-light/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP landscape-light/03b-book-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP landscape-light/03c-book-3: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP landscape-light/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Гласът на селот · Още една · Към книгата · Затвори
CAP landscape-light/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP landscape-light/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP landscape-light/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP landscape-light/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP landscape-light/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP landscape-light/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP landscape-light/08b-news-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=28 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP landscape-light/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP landscape-light/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP landscape-light/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP landscape-light/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP landscape-light/10-calendar: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP landscape-light/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP landscape-light/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP landscape-light/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP landscape-light/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP landscape-light/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Снимки от сайта · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · Контакти · Адрес, телефон, местоположен
CAP landscape-light/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP landscape-light/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP landscape-light/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP landscape-light/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP landscape-light/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време
CAP landscape-light/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP landscape-light/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP landscape-light/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP landscape-light/18b-settings-2: targets=11 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP landscape-light/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP landscape-light/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия
CAP landscape-light/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP landscape-light/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP landscape-light/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP landscape-light/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP landscape-light/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP landscape-light/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP landscape-light/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP landscape-light/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP landscape-light/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Профил: чака · Студен старт · 5 · Първи кадър: медиана 1435 мс · Пълно показване: медиана 183 · Топъл старт · 2 · Първи кадър: медиана 814 мс,
CAP landscape-light/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP landscape-light/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP landscape-light/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR landscape-light: A11Y AGG: 56 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=19
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text=
## E-landscape-light-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP landscape-light-x/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 12qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue landscape-light-x: text="12qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-
CAP landscape-light-x/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP landscape-light-x/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search landscape-light-x: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP landscape-light-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list landscape-light-x: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
CAP landscape-light-x/70-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP landscape-light-x/71-quiz: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
## BA. Accessibility findings; crashes of the whole part
A11Y AGG: 198 screens analysed, 0 dumps failed; totals MISSING=32 DOUBLE=0 SAME-LABEL=15 SMALL(<48dp)=118
== MISSING: 30 distinct
   View@[42,1990][540,2127]  [1 screens: 01-home]
   View@[540,1990][1038,2127]  [1 screens: 01-home]
   View@[84,296][370,361]  [1 screens: st-02]
   View@[396,296][683,361]  [1 screens: st-02]
   View@[709,296][996,361]  [1 screens: st-02]
   View@[1030,1444][1080,1815]  [1 screens: 01b-home-2]
   View@[42,0][540,9]  [1 screens: 01c-home-3]
   View@[540,0][1038,9]  [1 screens: 01c-home-3]
   View@[1030,529][1080,900]  [1 screens: 01c-home-3]
   View@[0,2054][1080,2127]  [1 screens: 02-catalog]
   View@[53,192][760,264]  [1 screens: 02c-filters-2]
   View@[0,2051][1080,2127]  [1 screens: 02g-search-12]
   View@[84,296][370,437]  [1 screens: 18b-settings-2]
   View@[396,296][683,437]  [1 screens: 18b-settings-2]
   View@[42,2041][540,2127]  [1 screens: 01-home]
   View@[540,2041][1038,2127]  [1 screens: 01-home]
   View@[1030,1651][1080,2064]  [1 screens: 01b-home-2]
   View@[1030,669][1080,1082]  [1 screens: 01c-home-3]
   View@[53,2332][1027,2400]  [1 screens: 11-event]
   View@[42,296][1038,331]  [1 screens: 12b-more-2]
   View@[42,2335][1038,2400]  [1 screens: 18c-settings-3]
   View@[410,1438][672,1564]  [1 screens: 20-scanner]
   View@[42,2030][1038,2127]  [1 screens: 10-calendar]
   View@[42,1982][524,2108]  [1 screens: 12-more]
   View@[556,1982][1038,2108]  [1 screens: 12-more]
== SMALL: 34 distinct
   ''  [6 screens: 01-home, 02c-filters-2, 10-calendar, 12b-more-2, 18b-settings-2, st-02]
   'Манипулатор за преместване с п'  [5 screens: 02b-filters, 02c-filters-2, 09c-reader-sheet, 09d-share-sheet, 11c-event-share]
   'Drag handle'  [5 screens: 02b-filters, 02c-filters-2, 09c-reader-sheet, 09d-share-sheet, 11c-event-share]
   'Ключова дума'  [4 screens: 02-catalog, 02e-shelf, 02f-shelf-2, 02g-search-12]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [2 screens: 02e-shelf, 02f-shelf-2]
   'Безсрамна добродетел, Робъртс,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Белият дома, Николай Симеонов,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Език Български'  [1 screens: st-03]
   '12 -те вятъра, Гарфилд, Джудит'  [1 screens: 02e-shelf]
   'Аз обичам Ню Йорк, Келк, Линдз'  [1 screens: 02e-shelf]
   'Ако върнеш времето назад, Потъ'  [1 screens: 02e-shelf]
   'Алтъна, Никова, Ивелина'  [1 screens: 02e-shelf]
BIG big33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0
contact sheets: 25 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 1435 мс, последен 2858 мс | Пълно показване: медиана 1836 мс, последно 3126 мс | Топъл старт · 3 | Първи кадър: медиана 652 мс, последен 460 мс | Насечени кадри по екрани | quiz:
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 1435 мс, последен 2858 мс" text="Пълно показване: медиана 1836 мс, последно 3126 мс" text="Топъл старт · 3" text="Първи кадър: медиана 652 мс, последен 460 мс" text="Насечени кадри по екрани" text="quiz: 16,0 % от 162 кадъра · най-бавен 708 мс" text="CPU време на кадъра (без видеокартата): средно 194 мс, най-бавен 853 мс" text="article: 11,2 % от 116 кадъра · най-бавен 496 мс" text="CPU време на кадъра (без видеокартата): средно 233 мс, най-бавен 676 мс" text="embroidery: 10,4 % от 106 кадъра · най-бавен 371 мс" text="CPU време на кадъра (без видеокартата): средно 269 мс, най-бавен 852 мс" text="my: 6,0 % от 166 кадъра · 
APP W/E lines (pids ['5467', '6843', '12886', '17924', '24266']): 601 in 94 groups
      44  E/OpenGLRenderer: Unable to match the desired swap behavior.
      42  W/Parcel: Expecting binder but got null!
      13  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
      12  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      10  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       9  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       8  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/BasicSecureTextField: 	at pq#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at gf#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at s#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at hf#.I#(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at hf#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at dz.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at h#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       6  W/RemoteInputConnectionImpl: setComposingRegion on inactive InputConnection
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       6  W/BasicSecureTextField: 	at cd#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       6  W/BasicSecureTextField: 	at w#.b(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       6  W/BasicSecureTextField: 	at w#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       6  W/BasicSecureTextField: 	at f#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       6  W/BasicSecureTextField: 	at cq#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       6  W/BasicSecureTextField: 	at cq#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
contact sheets: 26 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5467', '6843', '12886', '17924', '24266']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 33
   skipped-frames events=33 max=112 total=1440
== Davey: 75
   davey events=75 max=2305ms median=786ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## c36

```
part c36; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5130 ms
## C1. Tour of all screens on API 36
## T-api36-light. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP api36-light/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP api36-light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP api36-light/01c-home-3: targets=18 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 1 · ДЕК · Световен ден за борба срещу 
CAP api36-light/01d-home-4: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP api36-light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP api36-light/02b-filters: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP api36-light/02c-filters-2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=29 ellipsized=0 | Манипулатор за преместване с · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел · Философия. Психология
CAP api36-light/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP api36-light/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP api36-light/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP api36-light/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP api36-light/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP api36-light/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP api36-light/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP api36-light/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Времето на пътя · Още една · Към книгата · Затвори
CAP api36-light/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP api36-light/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
CAP api36-light/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP api36-light/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP api36-light/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP api36-light/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP api36-light/08b-news-2: targets=20 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=26 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP api36-light/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP api36-light/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP api36-light/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP api36-light/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP api36-light/10-calendar: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP api36-light/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP api36-light/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP api36-light/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP api36-light/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP api36-light/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Снимки от сайта · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · Контакти · Адрес, телефон, местоположен
CAP api36-light/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP api36-light/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP api36-light/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP api36-light/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP api36-light/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време
CAP api36-light/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP api36-light/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP api36-light/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP api36-light/18b-settings-2: targets=11 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP api36-light/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP api36-light/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия
CAP api36-light/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP api36-light/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP api36-light/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP api36-light/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP api36-light/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP api36-light/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP api36-light/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP api36-light/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP api36-light/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP api36-light/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP api36-light/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP api36-light/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR api36-light: A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=13 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=60
## T-api36-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP api36-dark/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP api36-dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта
CAP api36-dark/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Моите книги · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP api36-dark/01d-home-4: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP api36-dark/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP api36-dark/02b-filters: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP api36-dark/02c-filters-2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=29 ellipsized=0 | Манипулатор за преместване с · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел · Философия. Психология
CAP api36-dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP api36-dark/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP api36-dark/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP api36-dark/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP api36-dark/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP api36-dark/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP api36-dark/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP api36-dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Прокудените — Х · Още една · Към книгата · Затвори
CAP api36-dark/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP api36-dark/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP api36-dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP api36-dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP api36-dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP api36-dark/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP api36-dark/08b-news-2: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=25 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP api36-dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP api36-dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP api36-dark/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP api36-dark/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP api36-dark/10-calendar: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP api36-dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP api36-dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP api36-dark/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP api36-dark/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP api36-dark/12b-more-2: targets=16 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=24 ellipsized=0 | Документи и архив · Устав, отчети, юбилейният ве · Контакти · Адрес, телефон, местоположен · ЗАНИМАНИЯ · Извези шевица
CAP api36-dark/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP api36-dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP api36-dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP api36-dark/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP api36-dark/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време
CAP api36-dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP api36-dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP api36-dark/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP api36-dark/18b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP api36-dark/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP api36-dark/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия · Версия 1.2.43
CAP api36-dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP api36-dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP api36-dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP api36-dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP api36-dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP api36-dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP api36-dark/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP api36-dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP api36-dark/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP api36-dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP api36-dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP api36-dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR api36-dark: A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=10 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=54
A11Y AGG: 110 screens analysed, 0 dumps failed; totals MISSING=23 DOUBLE=0 SAME-LABEL=10 SMALL(<48dp)=114
== MISSING: 16 distinct
   View@[42,2115][777,2127]  [1 screens: 01-home]
   View@[809,2115][1080,2127]  [1 screens: 01-home]
   View@[0,2051][1080,2127]  [1 screens: 01d-home-4]
   View@[42,2030][1038,2127]  [1 screens: 10-calendar]
   View@[42,1982][524,2108]  [1 screens: 12-more]
   View@[556,1982][1038,2108]  [1 screens: 12-more]
   View@[42,296][524,327]  [1 screens: 12b-more-2]
   View@[556,296][1038,327]  [1 screens: 12b-more-2]
   View@[42,2321][524,2400]  [1 screens: 13-gallery]
   View@[556,2321][1038,2400]  [1 screens: 13-gallery]
   View@[291,0][540,25]  [1 screens: 01c-home-3]
   View@[540,0][789,25]  [1 screens: 01c-home-3]
   View@[913,2037][1039,2082]  [1 screens: 08b-news-2]
   View@[84,296][370,300]  [1 screens: 18b-settings-2]
   View@[396,296][683,300]  [1 screens: 18b-settings-2]
   View@[709,296][996,300]  [1 screens: 18b-settings-2]
== SMALL: 26 distinct
   ''  [5 screens: 01-home, 08b-news-2, 10-calendar, 12b-more-2, 18b-settings-2]
   'Манипулатор за преместване с п'  [5 screens: 02b-filters, 02c-filters-2, 09c-reader-sheet, 09d-share-sheet, 11c-event-share]
   'Сигнатура 82-П24'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Инвентарен номер 12'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [2 screens: 02e-shelf, 02f-shelf-2]
   'Безсрамна добродетел, Робъртс,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Белият дома, Николай Симеонов,'  [2 screens: 02e-shelf, 02f-shelf-2]
   '12 -те вятъра, Гарфилд, Джудит'  [1 screens: 02e-shelf]
   'Аз обичам Ню Йорк, Келк, Линдз'  [1 screens: 02e-shelf]
   'Ако върнеш времето назад, Потъ'  [1 screens: 02e-shelf]
   'Алтъна, Никова, Ивелина'  [1 screens: 02e-shelf]
## C2. Home ribbon and the card on API 36
IDLE card36-3-18s (15 s, no input): frames +96; cpu=45.0% (ticks 675 in 15 s; 100 ticks = 1 cpu-s) threads: RenderThread=44.2%, g.chyavorec.app=0.5%, binder:15306_2=0.1%, binder:15306_1=0.1%, Jit thread pool=0.1%; pid 15306
CARD fullscreen on API 36: yes; app in front yes
IDLE cardfull36-30-45s (15 s, no input): frames +0; cpu=0.1% (ticks 1 in 15 s; 100 ticks = 1 cpu-s) threads: g.chyavorec.app=0.1%; pid 15306
## C3. Surprise ×2, share a book as an image on API 36
SURPRISE 1: text="Още една" text="Към книгата" ; app in front yes
SURPRISE 2: text="Още една" text="Към книгата" ; app in front yes
SHARE book36: chooser OPEN after 3 s; cache/share: 924763 2026-11-29 18:52 chyavorec-book-399560-1795978369526.png;
SHARE book36 file: chyavorec-book-399560-1795978369526.png 924763 B; PNG (1080, 1920) RGBA
SHARE book36 received by the helper: action=android.intent.action.SEND type=image/png flags=0x1b080001 clipItems=1 stream=content://org.chyavorec.app.files/share/chyavorec-book-399560-1795978369526.png mime=image/png bytes=924763 png=true dims=1080x1920 subject=12 -те вятъра text=12 -те вятъра Гарфилд, Джудит и др. В електронния каталог: https://chyavorec.org/elektronen-katalog#zapis=399560
## C4. Predictive back (gesture navigation) on API 36: „Изненадай ме“, a book, an article
gesture nav:  navigation_mode=2
enable_back_animation: null
PBACK surprise open: text="Още една" text="Към книгата" 
PBACK surprise after a cancelled gesture: still open (expected)
PBACK surprise after the committed gesture: closed; catalogue shown; in front app
PBACK surprise mid-gesture vs open: diff 3.42
PBACK book: after the gesture book screen STILL OPEN; in front app
PBACK article: closed; in front app
PBACK viewer: closed; in front app
PBACK on Home (root): in front after the gesture: com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity
## C5. Rotation and process death on API 36 (book, catalogue, article)
ROT book: pid 15306→15306 (same); landscape: kept 42% of 26 texts; lost e.g. ['Вид', 'Език', 'Отдел', 'книга']; back to portrait: kept 100% of 26 texts
PROCDEATH book: killed yes; new pid 17629; restored: kept 100% of 26 texts; front app
ROT catalog: pid 17629→17629 (same); landscape: kept 71% of 34 texts; lost e.g. ['Белият дома', 'Белият пътя', 'Ключова дума', 'Мартин Тонев']; back to portrait: kept 100% of 34 texts
PROCDEATH catalog: killed yes; new pid 18067; restored: kept 100% of 34 texts; front app
ROT article: pid 18067→18067 (same); landscape: kept 78% of 9 texts; lost e.g. ['СЪБИТИЕ  ·  25 юли 2026', 'Групата за народни танци при Н']; back to portrait: kept 100% of 9 texts
PROCDEATH article: killed yes; new pid 18352; restored: kept 100% of 9 texts; front app
## C6. Monkey 2000 (seed 1357) on API 36
## W. First launch and warm-up
first-install catalogue results after 3055 ms
## K. Monkey 2000 events (seed 1357, CAMERA revoked)
camera permission before monkey: 
monkey start pid=18700
MONKEY exit=0 duration=138 s; Events injected: 2000 // Monkey finished 
MONKEY markers: CRASH=0 ANR=0 FATAL=0
pid after monkey: '18700'; airplane=0; camera: 
MEM after-monkey (raw) PSS=90309KB  Java=20200KB  Native=45104KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=73)  RSS=206188KB  Views=26 Activities=1
MEM after-monkey (trimmed) PSS=88149KB  Java=14360KB  Native=43720KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=73)  RSS=204616KB  Views=15 Activities=1
## C6. Monkey 2000 (seed 4242) on API 36
## W. First launch and warm-up
first-install: NO catalogue results
## K. Monkey 2000 events (seed 1357, CAMERA revoked)
camera permission before monkey: 
monkey start pid=20534
MONKEY exit=0 duration=124 s; Events injected: 2000 // Monkey finished 
MONKEY markers: CRASH=0 ANR=0 FATAL=0
pid after monkey: '20534'; airplane=0; camera: 
MEM after-monkey (raw) PSS=90284KB  Java=14200KB  Native=46208KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=53)  RSS=208172KB  Views=26 Activities=1
MEM after-monkey (trimmed) PSS=96274KB  Java=15540KB  Native=46164KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=53)  RSS=214988KB  Views=26 Activities=1
## C6. Monkey 2000 (seed 777) on API 36
## W. First launch and warm-up
first-install catalogue results after 2877 ms
## K. Monkey 2000 events (seed 1357, CAMERA revoked)
camera permission before monkey: 
monkey start pid=21272
MONKEY exit=0 duration=134 s; Events injected: 2000 // Monkey finished 
MONKEY markers: CRASH=0 ANR=0 FATAL=0
pid after monkey: '21272'; airplane=0; camera: 
MEM after-monkey (raw) PSS=115726KB  Java=19856KB  Native=68040KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=73)  RSS=231500KB  Views=22 Activities=1
MEM after-monkey (trimmed) PSS=110655KB  Java=12756KB  Native=65120KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=73)  RSS=227032KB  Views=14 Activities=1
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 10 | Първи кадър: медиана 2141 мс, последен 2496 мс | Пълно показване: медиана 2814 мс, последно 2857 мс | Топъл старт · 9 | Първи кадър: медиана 922 мс, последен 922 мс | Пълно показване: медиана 2240 м
DIAG SCREEN (scrolled): text="Първи кадър: медиана 2141 мс, последен 2496 мс" text="Пълно показване: медиана 2814 мс, последно 2857 мс" text="Топъл старт · 9" text="Първи кадър: медиана 922 мс, последен 922 мс" text="Пълно показване: медиана 2240 мс, последно 2240 мс" text="Насечени кадри по екрани" text="news: 23,1 % от 39 кадъра · най-бавен 2362 мс" text="CPU време на кадъра (без видеокартата): средно 538 мс, най-бавен 2753 мс" text="article: 11,8 % от 187 кадъра · най-бавен 897 мс" text="CPU време на кадъра (без видеокартата): средно 393 мс, най-бавен 1229 мс" text="book: 8,8 % от 215 кадъра · най-бавен 2441 мс" text="CPU време на кадъра (без видеокартата): средно 460 мс, най-бавен 3322 мс" text="more: 5,4 % от 
APP W/E lines (pids ['4187', '5198', '10633', '15306', '17629', '18067', '18352', '18700', '20534', '21272']): 2368 in 205 groups
     601  W/Codec2Client: query -- param skipped: index = #.
     436  W/ColorUtils: expected specified color aspects (#:#:#:#)
     176  W/HWUI: Image decoding logging dropped!
     151  E/MediaCodec: Media Quality Service not found.
     151  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     151  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      58  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      53  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      28  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
      18  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#
      17  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      12  W/VRI[MainActivity]: Cancelling event (no window focus):KeyEvent { action=ACTION_UP, keyCode=KEYCODE_DPAD_DOWN, scanCode=#, metaSta
      10  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      10  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      10  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      10  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      10  W/HWUI: Unknown dataspace #
       9  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       9  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#b#ee
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@#a#eba#
       8  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
       7  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.k()(r#-map-id-aca#eab#aedba#ac#b
       6  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       6  W/AMessage: failed to deliver message as target handler # is gone.
       6  E/FrameTracker: force finish cuj, time out: J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       6  W/InputEventReceiver: Attempted to finish an input event but the input event receiver has already been disposed.
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#cc#
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4187', '5198', '10633', '15306', '17629', '18067', '18352', '18700', '20534', '21272']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 232
   skipped-frames events=232 max=179 total=10819
== Davey: 625
   davey events=625 max=3703ms median=969ms
== NativeLink: 9
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## cr33

```
part cr33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3693 ms
## F1. Crawl: every tappable target on Начало, Моето (guest) and Още — where it leads, then back to the tab
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 477 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 478 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай пак сл; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдрост; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1704 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай пак сл; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1725 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1725 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1704 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 12 targets: БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|1|3|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/1 '1' @ 409 1408 → app; back arrow yes; tabs hidden; content-desc="Вторник, 1 декември 2026, след 2 дни" text="Световен ден за борба срещу СПИН" text="Събитие от годишния календар на читалището — повтаря се всяка година на ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '3' @ 944 1408 → app; back arrow yes; tabs hidden; content-desc="Четвъртък, 3 декември 2026, след 4 дни" text="Международен ден на инвалида" text="Събитие от годишния календар на читалището — повтаря се всяка година на та; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Към каталога' @ 901 1710 → app; back arrow no; tabs visible; content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Сканирай" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Дъхът на спомените — том 3' @ 194 2000 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Гласът на реката' @ 536 2000 → app; back arrow no; tabs visible; content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="29 ноември 2026 · + 13 Неделя след Неделя подир Въздвижение. Св.; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Забравеният морето — том 3' @ 878 2000 → app; back arrow yes; tabs hidden; text="Забравеният морето — том 3" text="Анета Георгиева" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: Всички|1|3|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/2 'Пътят на пътя' @ 194 1973 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Огънят на здрача' @ 536 1973 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на любовта' @ 878 1973 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 09.11.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 10 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Далечният морето|Дългият пътя|Дъхът на планините|Всички|
CRAWL home/3 'Далечният морето' @ 194 1666 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дългият пътя' @ 536 1666 → app; back arrow no; tabs visible; text="Сканирай" text="Читателска карта" text="Искам да прочета" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на планините' @ 878 1666 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 09.11.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 9 targets: Пътят на пътя|Огънят на здрача|Дъхът на любовта|Далечният морето|Дългият пътя|Дъхът на планините|Всички|СЪБИТИЕ  ·  16 октомври 2026|СЪБИТИЕ  ·  27 септември 2026|
CRAWL home/4 'СЪБИТИЕ  ·  16 октомври 2026' @ 540 1685 → app; back arrow yes; tabs hidden; content-desc="Световен ден на хляба! &#127838;&#129747;&#129366;" text="СЪБИТИЕ  ·  16 октомври 2026" text="Световен ден на хляба! &#127838;&#129747;&#129366;" text="Хляб; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'СЪБИТИЕ  ·  27 септември 2026' @ 540 1970 → app; back arrow yes; tabs hidden; content-desc="Празника „38 читалища. Един ден. Една общност.“, който се проведе в парк „Градище“." text="СЪБИТИЕ  ·  27 септември 2026" text="Празника „38 читалища. Един ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 6 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|
CRAWL my/0 'Вход' @ 541 1000 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1126 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 283 1473 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моите книги' @ 797 1473 → app; back arrow yes; tabs hidden; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моите книги" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 283 1857 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моето членство' @ 797 1857 → app; back arrow yes; tabs hidden; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моето членство" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 7 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|Известия|
CRAWL my/1 'Известия' @ 540 1880 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 9 targets: Съобщения|Събития|Дейности|За читалището|Галерия|Дари спомен|Документи и архив|Контакти|(no label 482x126)|
CRAWL more/0 'Съобщения' @ 283 559 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 797 559 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 283 920 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и Кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 797 920 → app; back arrow yes; tabs hidden; text="Народно читалище · с. Яворец" text="„Васил Левски – 1922“ За нас" text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 283 1282 → app; back arrow yes; tabs hidden; text="30 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 797 1282 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 283 1666 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 1; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 797 1666 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 '(no label 482x126)' @ 283 2045 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 1: 9 targets: Галерия|Дари спомен|Документи и архив|Контакти|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|(no label 1080x72)|
CRAWL more/1 'Извези шевица' @ 283 1376 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Старият вестник' @ 797 1376 → app; back arrow yes; tabs hidden; text="Старият вестник" text="Юбилеен вестник · 1959" text="Двадесет статии от юбилейния вестник — докосни, за да прочетеш. След първото отваряне се четат и без връзка." t; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Лента на времето' @ 283 1760 → app; back arrow no; tabs visible; text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 797 1760 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1922 г.?" text="Театрален кръжец и зараждане на идеята" text="Възстановяване и официално учредяване" text="Пр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 '(no label 1080x72)' @ 540 2091 → app; back arrow no; tabs visible; text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Устав, отчети, юбилейният вестник|Адрес, телефон, местоположение|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/2 'Устав, отчети, юбилейният вестник' @ 283 357 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 1; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Адрес, телефон, местоположение' @ 797 357 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Настройки' @ 540 1486 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Политика за поверителност' @ 540 1633 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 22 ноември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното м; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Добави на началния екран' @ 540 1780 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.43 (2000300)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL total: 49 targets opened; left the app: 0; FATAL lines 0
## G. From the runner: the photos of two gallery pages (original and the 384 px variant the app asks for)
PROBE /fotodokumentalna-izlozhba: PAGE /fotodokumentalna-izlozhba: 200 0.23s 100618 bytes;img tags: 36;; originals: 200 × 15, 404 × 21, other × 0; w384 variant: 200 × 0, 404 × 0
#01 '' original 200 0.14s 118KB text/html; charset=utf-8 | w384: not optimizable
#02 'НЧ Васил Левски – 1922' original 200 0.04s 11KB image/webp | w384 200 0.24s 8KB image/jpeg
#03 'НЧ Васил Левски – 1922' original 200 0.11s 11KB image/webp | w384 200 0.22s 8KB image/jpeg
#04 '' original 200 0.23s 106KB image/webp | w384 200 0.04s 26KB image/jpeg
#05 'Сградата на читалището в Яворец' original 200 0.07s 114KB image/webp | w384 200 0.23s 19KB image/jpeg
#06 'Фолклорен състав при читалището' original 200 0.06s 65KB image/webp | w384 200 0.06s 20KB image/jpeg
#07 'Самодейци' original 200 0.08s 75KB image/webp | w384 200 0.22s 20KB image/jpeg
#08 'Сградата през 70-те години' original 200 0.09s 139KB image/webp | w384 200 0.05s 18KB image/jpeg
#09 'Сценичен ансамбъл Яворски хлапета' original 200 0.07s 50KB image/webp | w384 200 0.08s 18KB image/jpeg
#10 'Фолклорна група Явор' original 200 0.08s 151KB image/webp | w384 200 0.04s 32KB image/jpeg
#11 'Клуб за народни танци' original 200 0.08s 120KB image/webp | w384 200 0.04s 20KB image/jpeg
#12 'Стопанският двор на ТКЗС в Яворец' original 404 0.24s 0KB  | w384: not optimizable
#13 'Селскостопанска техника' original 404 0.04s 0KB  | w384: not optimizable
#14 'Трудов ден' original 404 0.21s 0KB  | w384: not optimizable
#15 'Животновъдна ферма' original 404 0.07s 0KB  | w384: not optimizable
#16 'Овчари и стада' original 404 0.06s 0KB  | w384: not optimizable
#17 'Жътва' original 404 0.28s 0KB  | w384: not optimizable
#18 'Харман' original 404 0.04s 0KB  | w384: not optimizable
#19 'Бригада' original 404 0.04s 0KB  | w384: not optimizable
#20 'Складове' original 404 0.04s 0KB  | w384: not optimizable
#21 'Възпоменателна табела на основоположници' original 200 0.06s 137KB image/webp | w384 200 0.05s 27KB image/jpeg
#22 'Панорама на село Яворец' original 404 0.04s 0KB  | w384: not optimizable
#23 'Улиците на Яворец' original 404 0.05s 0KB  | w384: not optimizable
#24 'Жителите на Яворец' original 404 0.05s 0KB  | w384: not optimizable
#25 'Селски празник' original 404 0.05s 0KB  | w384: not optimizable
#26 'Църквата в Яворец' original 404 0.04s 0KB  | w384: not optimizable
#27 'Площадът' original 404 0.04s 0KB  | w384: not optimizable
#28 'Чешмата' original 404 0.03s 0KB  | w384: not optimizable
#29 'Природата около Яворец' original 404 0.08s 0KB  | w384: not optimizable
#30 'Стари занаяти' original 404 0.09s 0KB  | w384: not optimizable
#31 'Училището в Яворец' original 404 0.04s 0KB  | w384: not optimizable
#32 'Класна снимка' original 404 0.04s 0KB  | w384: not optimizable
#33 'Учителите' original 404 0.03s 0KB  | w384: not optimizable
#34 '' original 200 0.07s 118KB text/html; charset=utf-8 | w384: not optimizable
#35 'НЧ Васил Левски – 1922' original 200 0.05s 11KB image/webp | w384 200 0.05s 8KB image/jpeg
#36 '' original 200 0.22s 15KB image/webp | w384 200 0.08s 6KB image/jpeg
PROBE /tancov-klub: PAGE /tancov-klub: 200 0.06s 95073 bytes;img tags: 14;; originals: 200 × 12, 404 × 2, other × 0; w384 variant: 200 × 0, 404 × 0
#01 '' original 200 0.07s 118KB text/html; charset=utf-8 | w384: not optimizable
#02 'НЧ Васил Левски – 1922' original 200 0.03s 11KB image/webp | w384 200 0.05s 8KB image/jpeg
#03 'НЧ Васил Левски – 1922' original 200 0.22s 11KB image/webp | w384 200 0.04s 8KB image/jpeg
#04 '' original 200 0.08s 268KB image/webp | w384 200 0.06s 32KB image/jpeg
#05 'Клуб народни танци — групова снимка' original 200 0.05s 126KB image/webp | w384 200 0.05s 19KB image/jpeg
#06 'Ради Мирчев — ръководител' original 200 0.05s 144KB image/webp | w384 200 0.04s 49KB image/jpeg
#07 'Изпълнение на сцена' original 200 0.26s 268KB image/webp | w384 200 0.04s 32KB image/jpeg
#08 'Репетиция' original 200 0.34s 112KB image/webp | w384 200 0.04s 17KB image/jpeg
#09 'Детска група' original 404 0.04s 0KB  | w384 400 0.08s 0KB 
#10 'Фестивал' original 200 0.06s 120KB image/webp | w384 200 0.04s 20KB image/jpeg
#11 'Народни носии' original 404 0.04s 0KB  | w384 400 0.05s 0KB 
#12 '' original 200 0.07s 118KB text/html; charset=utf-8 | w384: not optimizable
#13 'НЧ Васил Левски – 1922' original 200 0.04s 11KB image/webp | w384 200 0.05s 8KB image/jpeg
#14 '' original 200 0.04s 15KB image/webp | w384 200 0.22s 6KB image/jpeg
## DN. „Дари спомен“ in light / dark, Bulgarian / English (the tile was not reached in round 1: „Още“ was left scrolled)
CAP bg-light-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP bg-light-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
CAP bg-light-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
DONATE bg-light-x: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE bg-light-x picker: fg com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 7:58:54 PM" content-desc="Cancel" content-desc="Photos" text="Photos" 
DONATE bg-light-x after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP bg-light-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP bg-dark-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP bg-dark-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
CAP bg-dark-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
DONATE bg-dark-x: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE bg-dark-x picker: fg com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 8:21:59 PM" content-desc="Cancel" content-desc="Photos" text="Photos" 
DONATE bg-dark-x after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP bg-dark-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP en-dark-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CAP en-dark-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
CAP en-dark-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
DONATE en-dark-x: text="Do you keep old photos of Yavorets — people, feasts, houses, streets? Send them to the community centre and they will stay in the village’s photo archive." text="PHOTOS" text="Up to 10 photos from your phone’s gallery." text="Choose photos" text="ABOUT THE PHOTOS" text="Who is in the photo" text="When (roughly)" text="Where" text="HOW TO REACH YOU" text="Your name and phone (optional)" text="I agree that the community centre may show the photos in its archive and on its website." content-d
DONATE en-dark-x picker: fg com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 8:21:59 PM" content-desc="Cancel" content-desc="Photos" text="Photos" 
DONATE en-dark-x after cancelling the picker: front app; donate screen no; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP en-dark-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CAP en-light-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CAP en-light-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
CAP en-light-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
DONATE en-light-x: text="Do you keep old photos of Yavorets — people, feasts, houses, streets? Send them to the community centre and they will stay in the village’s photo archive." text="PHOTOS" text="Up to 10 photos from your phone’s gallery." text="Choose photos" text="ABOUT THE PHOTOS" text="Who is in the photo" text="When (roughly)" text="Where" text="HOW TO REACH YOU" text="Your name and phone (optional)" text="I agree that the community centre may show the photos in its archive and on its website." content-d
DONATE en-light-x picker: fg com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 8:21:59 PM" content-desc="Cancel" content-desc="Photos" text="Photos" 
DONATE en-light-x after cancelling the picker: front app; donate screen no; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP en-light-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CR cr33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0
contact sheets: 10 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2385 мс, последен 2405 мс | Пълно показване: медиана 2385 мс, последно 2608 мс | Насечени кадри по екрани | donate: 0,8 % от 133 кадъра · най-бавен 300 мс | CPU време на кадъра (
DIAG SCREEN (scrolled): text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2385 мс, последен 2405 мс" text="Пълно показване: медиана 2385 мс, последно 2608 мс" text="Насечени кадри по екрани" text="donate: 0,8 % от 133 кадъра · най-бавен 300 мс" text="CPU време на кадъра (без видеокартата): средно 342 мс, най-бавен 719 мс" text="home: 0,0 % от 390 кадъра · най-бавен 1415 мс" text="CPU време на кадъра (без видеокартата): средно 307 мс, най-бавен 1538 мс" text="more: 0,0 % от 46 кадъра · н
APP W/E lines (pids ['5529', '17543', '18170', '18734', '19323']): 129 in 88 groups
       9  W/Parcel: Expecting binder but got null!
       9  E/OpenGLRenderer: Unable to match the desired swap behavior.
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       5  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       5  W/Gralloc4: allocator #.x is not supported
       2  W/BasicSecureTextField: 	at w#.b(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       2  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.b(sd#, boolean)(r#-map-id-aca#ea
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       1  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       1  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       1  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       1  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       1  W/BasicSecureTextField: 	at cd#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at cd#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at w#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at f#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at cq#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at cq#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at o#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at g#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       1  W/BasicSecureTextField: 	at n#.f(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
contact sheets: 11 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5529', '17543', '18170', '18734', '19323']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 18
   skipped-frames events=18 max=80 total=899
== Davey: 41
   davey events=41 max=2837ms median=961ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## cr36x

```
part cr36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5798 ms
## F1. Crawl: every tappable target on Начало, Моето (guest) and Още — where it leads, then back to the tab
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 477 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 478 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай пак сл; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow yes; tabs hidden; content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдрост; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1704 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай пак сл; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1725 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1725 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1704 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 12 targets: БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|1|3|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/1 '1' @ 409 1338 → app; back arrow yes; tabs hidden; content-desc="Вторник, 1 декември 2026, след 2 дни" text="Световен ден за борба срещу СПИН" text="Събитие от годишния календар на читалището — повтаря се всяка година на ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '3' @ 944 1338 → app; back arrow yes; tabs hidden; content-desc="Четвъртък, 3 декември 2026, след 4 дни" text="Международен ден на инвалида" text="Събитие от годишния календар на читалището — повтаря се всяка година на та; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Към каталога' @ 902 1640 → app; back arrow no; tabs visible; content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Сканирай" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Дъхът на спомените — том 3' @ 194 1965 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Гласът на реката' @ 536 1965 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Забравеният морето — том 3' @ 878 1965 → app; back arrow no; tabs visible; content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Сканирай" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: Всички|1|3|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/2 'Пътят на пътя' @ 194 1924 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Огънят на здрача' @ 536 1924 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на любовта' @ 878 1924 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 09.11.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Далечният морето|Дългият пътя|Дъхът на планините|
CRAWL home/3 'Далечният морето' @ 194 1769 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дългият пътя' @ 536 1769 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на планините' @ 878 1769 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 09.11.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Далечният морето|Дългият пътя|Дъхът на планините|
CRAWL my page 0: 6 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|
CRAWL my/0 'Вход' @ 540 1000 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1126 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 283 1473 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моите книги' @ 797 1473 → app; back arrow yes; tabs hidden; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моите книги" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 283 1857 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моето членство' @ 797 1857 → app; back arrow yes; tabs hidden; text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моето членство" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 7 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|Известия|
CRAWL my/1 'Известия' @ 540 1880 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 9 targets: Съобщения|Събития|Дейности|За читалището|Галерия|Дари спомен|Документи и архив|Контакти|(no label 482x126)|
CRAWL more/0 'Съобщения' @ 283 559 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 797 559 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 283 920 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и Кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 797 920 → app; back arrow yes; tabs hidden; text="Народно читалище · с. Яворец" text="„Васил Левски – 1922“ За нас" text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 283 1282 → app; back arrow yes; tabs hidden; text="30 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 797 1282 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 283 1666 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 1; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 797 1666 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 '(no label 482x126)' @ 283 2045 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 1: 8 targets: Галерия|Дари спомен|Документи и архив|Контакти|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|
CRAWL more/1 'Извези шевица' @ 283 1379 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Старият вестник' @ 797 1379 → app; back arrow yes; tabs hidden; text="Старият вестник" text="Юбилеен вестник · 1959" text="Двадесет статии от юбилейния вестник — докосни, за да прочетеш. След първото отваряне се четат и без връзка." t; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Лента на времето' @ 283 1763 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 797 1763 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1922 г.?" text="Театрален кръжец и зараждане на идеята" text="Възстановяване и официално учредяване" text="Пр; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Устав, отчети, юбилейният вестник|Адрес, телефон, местоположение|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/2 'Устав, отчети, юбилейният вестник' @ 283 357 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 1; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Адрес, телефон, местоположение' @ 797 357 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Настройки' @ 540 1486 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Политика за поверителност' @ 540 1633 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 22 ноември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното м; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'Добави на началния екран' @ 540 1780 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/2 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.43 (2000300)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL total: 46 targets opened; left the app: 0; FATAL lines 0
## G. From the runner: the photos of two gallery pages (original and the 384 px variant the app asks for)
PROBE /fotodokumentalna-izlozhba: PAGE /fotodokumentalna-izlozhba: 200 0.22s 100618 bytes;img tags: 36;; originals: 200 × 15, 404 × 21, other × 0; w384 variant: 200 × 0, 404 × 0
#01 '' original 200 0.41s 118KB text/html; charset=utf-8 | w384: not optimizable
#02 'НЧ Васил Левски – 1922' original 200 0.26s 11KB image/webp | w384 200 0.14s 6KB image/jpeg
#03 'НЧ Васил Левски – 1922' original 200 0.23s 11KB image/webp | w384 200 0.26s 6KB image/jpeg
#04 '' original 200 0.13s 106KB image/webp | w384 200 0.44s 26KB image/jpeg
#05 'Сградата на читалището в Яворец' original 200 0.25s 114KB image/webp | w384 200 0.28s 19KB image/jpeg
#06 'Фолклорен състав при читалището' original 200 0.13s 65KB image/webp | w384 200 0.68s 20KB image/jpeg
#07 'Самодейци' original 200 0.10s 75KB image/webp | w384 200 0.29s 20KB image/jpeg
#08 'Сградата през 70-те години' original 200 0.08s 139KB image/webp | w384 200 0.46s 18KB image/jpeg
#09 'Сценичен ансамбъл Яворски хлапета' original 200 0.08s 50KB image/webp | w384 200 0.14s 18KB image/jpeg
#10 'Фолклорна група Явор' original 200 0.44s 151KB image/webp | w384 200 0.13s 32KB image/jpeg
#11 'Клуб за народни танци' original 200 0.09s 120KB image/webp | w384 200 0.31s 20KB image/jpeg
#12 'Стопанският двор на ТКЗС в Яворец' original 404 0.22s 0KB  | w384: not optimizable
#13 'Селскостопанска техника' original 404 0.08s 0KB  | w384: not optimizable
#14 'Трудов ден' original 404 0.29s 0KB  | w384: not optimizable
#15 'Животновъдна ферма' original 404 0.04s 0KB  | w384: not optimizable
#16 'Овчари и стада' original 404 0.04s 0KB  | w384: not optimizable
#17 'Жътва' original 404 0.03s 0KB  | w384: not optimizable
#18 'Харман' original 404 0.04s 0KB  | w384: not optimizable
#19 'Бригада' original 404 0.04s 0KB  | w384: not optimizable
#20 'Складове' original 404 0.04s 0KB  | w384: not optimizable
#21 'Възпоменателна табела на основоположници' original 200 0.11s 137KB image/webp | w384 200 0.18s 27KB image/jpeg
#22 'Панорама на село Яворец' original 404 0.22s 0KB  | w384: not optimizable
#23 'Улиците на Яворец' original 404 0.04s 0KB  | w384: not optimizable
#24 'Жителите на Яворец' original 404 0.09s 0KB  | w384: not optimizable
#25 'Селски празник' original 404 0.05s 0KB  | w384: not optimizable
#26 'Църквата в Яворец' original 404 0.22s 0KB  | w384: not optimizable
#27 'Площадът' original 404 0.04s 0KB  | w384: not optimizable
#28 'Чешмата' original 404 0.07s 0KB  | w384: not optimizable
#29 'Природата около Яворец' original 404 0.03s 0KB  | w384: not optimizable
#30 'Стари занаяти' original 404 0.04s 0KB  | w384: not optimizable
#31 'Училището в Яворец' original 404 0.21s 0KB  | w384: not optimizable
#32 'Класна снимка' original 404 0.05s 0KB  | w384: not optimizable
#33 'Учителите' original 404 0.03s 0KB  | w384: not optimizable
#34 '' original 200 0.07s 118KB text/html; charset=utf-8 | w384: not optimizable
#35 'НЧ Васил Левски – 1922' original 200 0.05s 11KB image/webp | w384 200 0.05s 6KB image/jpeg
#36 '' original 200 0.05s 15KB image/webp | w384 200 0.07s 5KB image/jpeg
PROBE /tancov-klub: PAGE /tancov-klub: 200 0.07s 95073 bytes;img tags: 14;; originals: 200 × 12, 404 × 2, other × 0; w384 variant: 200 × 0, 404 × 0
#01 '' original 200 0.06s 118KB text/html; charset=utf-8 | w384: not optimizable
#02 'НЧ Васил Левски – 1922' original 200 0.03s 11KB image/webp | w384 200 0.06s 8KB image/jpeg
#03 'НЧ Васил Левски – 1922' original 200 0.04s 11KB image/webp | w384 200 0.06s 8KB image/jpeg
#04 '' original 200 0.11s 268KB image/webp | w384 200 0.11s 32KB image/jpeg
#05 'Клуб народни танци — групова снимка' original 200 0.09s 126KB image/webp | w384 200 0.30s 19KB image/jpeg
#06 'Ради Мирчев — ръководител' original 200 0.09s 144KB image/webp | w384 200 0.10s 49KB image/jpeg
#07 'Изпълнение на сцена' original 200 0.08s 268KB image/webp | w384 200 0.08s 32KB image/jpeg
#08 'Репетиция' original 200 0.08s 112KB image/webp | w384 200 0.12s 17KB image/jpeg
#09 'Детска група' original 404 0.03s 0KB  | w384 400 0.07s 0KB 
#10 'Фестивал' original 200 0.06s 120KB image/webp | w384 200 0.05s 20KB image/jpeg
#11 'Народни носии' original 404 0.05s 0KB  | w384 400 0.06s 0KB 
#12 '' original 200 0.06s 118KB text/html; charset=utf-8 | w384: not optimizable
#13 'НЧ Васил Левски – 1922' original 200 0.08s 11KB image/webp | w384 200 0.04s 8KB image/jpeg
#14 '' original 200 0.04s 15KB image/webp | w384 200 0.05s 5KB image/jpeg
## DN. „Дари спомен“ in light / dark, Bulgarian / English (the tile was not reached in round 1: „Още“ was left scrolled)
CAP bg-light-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP bg-light-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
CAP bg-light-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
DONATE bg-light-x: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE bg-light-x picker: fg com.google.android.photopicker/com.android.photopicker.MainActivity; content-desc="Drag handle" text="Photos" text="Albums" content-desc="More" text="Chitalishte Yavorets will only have access to the photos you select" text="Dismiss" 
DONATE bg-light-x after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP bg-light-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP bg-dark-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP bg-dark-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
CAP bg-dark-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
DONATE bg-dark-x: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE bg-dark-x picker: fg com.google.android.photopicker/com.android.photopicker.MainActivity; content-desc="Drag handle" text="Photos" text="Albums" content-desc="More" text="Chitalishte Yavorets will only have access to the photos you select" text="Dismiss" 
DONATE bg-dark-x after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP bg-dark-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP en-dark-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CAP en-dark-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
CAP en-dark-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
DONATE en-dark-x: text="Do you keep old photos of Yavorets — people, feasts, houses, streets? Send them to the community centre and they will stay in the village’s photo archive." text="PHOTOS" text="Up to 10 photos from your phone’s gallery." text="Choose photos" text="ABOUT THE PHOTOS" text="Who is in the photo" text="When (roughly)" text="Where" text="HOW TO REACH YOU" text="Your name and phone (optional)" text="I agree that the community centre may show the photos in its archive and on its website." content-d
DONATE en-dark-x picker: fg com.google.android.photopicker/com.android.photopicker.MainActivity; content-desc="Drag handle" text="Photos" text="Albums" content-desc="More" text="Chitalishte Yavorets will only have access to the photos you select" text="Dismiss" 
DONATE en-dark-x after cancelling the picker: front app; donate screen no; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP en-dark-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CAP en-light-x/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CAP en-light-x/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
CAP en-light-x/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo · When (roughly) · Where
DONATE en-light-x: text="Do you keep old photos of Yavorets — people, feasts, houses, streets? Send them to the community centre and they will stay in the village’s photo archive." text="PHOTOS" text="Up to 10 photos from your phone’s gallery." text="Choose photos" text="ABOUT THE PHOTOS" text="Who is in the photo" text="When (roughly)" text="Where" text="HOW TO REACH YOU" text="Your name and phone (optional)" text="I agree that the community centre may show the photos in its archive and on its website." content-d
DONATE en-light-x picker: fg com.google.android.photopicker/com.android.photopicker.MainActivity; content-desc="Drag handle" text="Photos" text="Albums" content-desc="More" text="Chitalishte Yavorets will only have access to the photos you select" text="Dismiss" 
DONATE en-light-x after cancelling the picker: front app; donate screen no; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP en-light-x/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Do you keep old photos of Ya · PHOTOS · Up to 10 photos from your ph · Choose photos · ABOUT THE PHOTOS · Who is in the photo
CR cr36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0
contact sheets: 10 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2906 мс, последен 2972 мс | Пълно показване: медиана 3027 мс, последно 3601 мс | Насечени кадри по екрани | more: 4,7 % от 43 кадъра · най-бавен 479 мс | CPU време на кадъра (без
DIAG SCREEN (scrolled): text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2906 мс, последен 2972 мс" text="Пълно показване: медиана 3027 мс, последно 3601 мс" text="Насечени кадри по екрани" text="more: 4,7 % от 43 кадъра · най-бавен 479 мс" text="CPU време на кадъра (без видеокартата): средно 393 мс, най-бавен 873 мс" text="donate: 3,2 % от 126 кадъра · най-бавен 427 мс" text="CPU време на кадъра (без видеокартата): средно 409 мс, най-бавен 942 мс" text="home: 0,0 % от 281 кадъра · най
APP W/E lines (pids ['3911', '14056', '14651', '15221', '15791']): 705 in 118 groups
     156  W/Codec2Client: query -- param skipped: index = #.
     116  W/ColorUtils: expected specified color aspects (#:#:#:#)
      47  W/HWUI: Image decoding logging dropped!
      40  E/MediaCodec: Media Quality Service not found.
      40  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      40  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      18  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@d#d#c
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       5  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       5  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       5  W/HWUI: Unknown dataspace #
       5  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       5  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       4  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#b#f#
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#aff#
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
contact sheets: 11 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3911', '14056', '14651', '15221', '15791']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 46
   skipped-frames events=46 max=137 total=2020
== Davey: 177
   davey events=177 max=3841ms median=856ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## dev33

```
part dev33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
installed: devDebug 1.2.43 474be27 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.43-dev 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4251 ms
## D1. Sign-in with the BUTTON; „Картата е издадена“ recorded from the host (10 frames/s)
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1880 enabled=true class=android.view.View bounds=(63, 1812, 1017, 1949); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[494,1854][586,1907]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
REC login-fly (emu): marker 1675 ms after the recording start; 65 frames at 10/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книги" text="1 книга е просрочена" text="Искам да прочета" text="Книги, които искаш да
FRAMES login-fly: frames 65; frames that differ from the previous one (>0.35): 3, first #14, last #65; diffs: 0.0 0.1 0.2 0.0 0.1 0.1 0.1 0.1 0.3 0.3 0.1 0.0 6.6 0.0 0.2 0.0 0.0 0.0 0.0 0.2 0.2 0.0 0.1 0.0 0.0 0.1 0.1 0.0 0.0 0.1 0.0 0.0 0.2 0.0 0.1 0.1 0.0 0.0 0.1 0.1 0.0 0.0 0.1 0.0 0.1 0.0 0.0 0.0 0.1 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.1 27.9 0.0 0.0 0.0 0.1 15.1
## D2. Loans: „Удължи срока“ on demo-1 (debug branch: accepted at once, new due date) → „Нов лист“, host recording
LOANS: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: Преди 0 минути" text="Демо заглавие (просрочено)" text="Демо автор" text="Взета на 20.10.2026" text="Срокът изтече на 26.11.2026" text="просрочена с 3 дни" text="Удължавана 2 пъти" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Демо заглавие (наближава срок)" text="Демо автор" text="Взета на 01.11.2026" text="Връщане: 01.12.2026" text="остават 2 дни" text="Удължавана 1 път" text="Удължи с
REC renew-leaf (emu): marker 1550 ms after the recording start; 55 frames at 10/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
RENEW: leaf node absent; Удължаването е отказано: Книгата е заявена от друг читател.|Заявено удължаване · чака библиотеката|
FRAMES renew-leaf: frames 55; frames that differ from the previous one (>0.35): 2, first #22, last #35; diffs: 0.1 0.1 0.1 0.2 0.0 0.0 0.0 0.2 0.1 0.0 0.1 0.0 0.1 0.1 0.0 0.0 0.0 0.1 0.0 0.0 2.6 0.0 0.0 0.1 0.0 0.0 0.0 0.1 0.0 0.0 0.0 0.0 0.0 18.7 0.0 0.0 0.3 0.0 0.0 0.0 0.3 0.1 0.0 0.0 0.0 0.1 0.1 0.0 0.0 0.0 0.0 0.0 0.0 0.0
RENEW second loan (pending): leaf nodes 0; Заявено удължаване · чака библиотеката|Заявено удължаване · чака библиотеката|
## D3. Diary: 5 rosettes on the first book, then the year story with no taps (slides change by themselves)
DIARY rated: content-desc="Оценка на книгата" 
YEAR slide #1 at +4 s: През 2026 г. взе 30 книги от библиотеката. в 10 различни месеца
YEAR slide #2 at +10 s: Любим автор: Иван Вазов — 6 книги през годината.
YEAR slide #3 at +15 s: (no slide description)
YEAR slide #4 at +21 s: Най-харесана книга: Немили-недраги, Иван Вазов — 5 от 5 розетки в дневника.
YEAR: the favourite-book slide is #4
YEAR slide #5 at +28 s: Най-четен раздел: Език. Литература — 2 книги.
YEAR slide #6 at +34 s: Рекорден месец: Октомври — 5 книги.
YEAR slide #7 at +39 s: Най-дълга поредица: 10 месеца подред с поне една книга.
YEAR slide #8 at +46 s: Твоят читателски тип: Книжен дракон. Поглъщаш книга след книга — рафтовете едва смогват.
YEAR slide #9 at +51 s: Благодарим ти, че четеш с нас! Библиотеката на читалището те очаква и през 2027 г. Твоята шевица: лента, избродирана от 30 книги през годината.
YEAR walk: 9 distinct slides in 80 s (23 polls, 0 failed dumps)
## D4. Tablet landscape (1280x800 dp), signed in: two panes in Моето (uiautomator, the card pane is FLAG_SECURE)
TABLET Моето (2560 x 1600): signed in
PANES: left 24 texts, right 2 texts; likely pane border x=696 (27% of 2560)
  LEFT: Начало | Каталог | Моето | Новини | Още | ДЕМО ДАННИ — само за разработка, не са р | ДЧ | Демо Читател | Читателски № DEMO-0001 | Активно | БИБЛИОТЕКА | Читателска карта | Покажи картата на гишето | Моите книги | 1 книга е просрочена | Искам да прочета | Книги, които искаш да вземеш | Моето членство | Статус и валидност | Прочетени книги | Историята на четенето и подобни книги | Моят профил
  RIGHT: Търсене | Избери раздел вляво — картата и книгите 
TABLET Моето › '=Моите книги|=My books' (tapped at 793 797): tabs visible; back arrow yes
PANES: left 24 texts, right 25 texts; likely pane border x=1376 (53% of 2560)
  LEFT: Начало | Каталог | Моето | Новини | Още | ДЕМО ДАННИ — само за разработка, не са р | ДЧ | Демо Читател | Читателски № DEMO-0001 | Активно | БИБЛИОТЕКА | Читателска карта | Покажи картата на гишето | Моите книги | 1 книга е просрочена | Искам да прочета | Книги, които искаш да вземеш | Моето членство | Статус и валидност | Прочетени книги | Историята на четенето и подобни книги | Моят профил
  RIGHT: Търсене | ДЕМО ДАННИ — само за разработка, не са р | Последна синхронизация: Преди 0 минути | Демо заглавие (просрочено) | Демо автор | Взета на 20.10.2026 | Срокът изтече на 26.11.2026 | просрочена с 3 дни | Удължавана 2 пъти | Удължаването е отказано: Книгата е заяве | Демо заглавие (наближава срок) | Демо автор | Взета на 01.11.2026 | Връщане: 01.12.2026 | остават 2 дни | Удължавана 1 път | Удължи срока | Под игото | Иван Вазов | Взета на 15.11.2026 | Връщане: 06.12.2026 | остават 7 дни
TABLET Моето › '=Читателска карта|=Library card' (tapped at 360 797): tabs visible; back arrow yes
PANES: left 24 texts, right 13 texts; likely pane border x=696 (27% of 2560)
  LEFT: Начало | Каталог | Моето | Новини | Още | ДЕМО ДАННИ — само за разработка, не са р | ДЧ | Демо Читател | Читателски № DEMO-0001 | Активно | БИБЛИОТЕКА | Читателска карта | Покажи картата на гишето | Моите книги | 1 книга е просрочена | Искам да прочета | Книги, които искаш да вземеш | Моето членство | Статус и валидност | Прочетени книги | Историята на четенето и подобни книги | Моят профил
  RIGHT: Търсене | ДЕМО ДАННИ — само за разработка, не са р | ЧИТАТЕЛСКА КАРТА | НЧ „Васил Левски – 1922“ | Демо Читател | Читателски № DEMO-0001 | Активно | Баркод на карта DEMO-0001 | Покажи картата | Последна синхронизация: Преди 0 минути | Покажи картата на библиотекаря; баркодът | Назад | Читателска карта
TABLET Моето › '=Моето членство|=My membership' (tapped at 823 1055): tabs visible; back arrow yes
PANES: left 24 texts, right 14 texts; likely pane border x=696 (27% of 2560)
  LEFT: Начало | Каталог | Моето | Новини | Още | ДЕМО ДАННИ — само за разработка, не са р | ДЧ | Демо Читател | Читателски № DEMO-0001 | Активно | БИБЛИОТЕКА | Читателска карта | Покажи картата на гишето | Моите книги | 1 книга е просрочена | Искам да прочета | Книги, които искаш да вземеш | Моето членство | Статус и валидност | Прочетени книги | Историята на четенето и подобни книги | Моят профил
  RIGHT: Търсене | ДЕМО ДАННИ — само за разработка, не са р | Демо Читател | Активно | Членски номер | DEMO-0001 | Член от | 29 ноември 2024 | Валидно до | 31 декември 2026 | QR код на картата | Последна синхронизация: Преди 0 минути | Назад | Моето членство
TABLET: '=История|=Reading history|История на заемане' not found in Моето: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Читателска карта" text="Покажи картата на гишето" text="Моите книги" text="1 книга е просрочена" text="Искам да прочета" text="Книги, които искаш да вземеш" text="Моето членство" text="Статус и валидност" text="Прочетени книги"
TABLET Моето › '=Искам да прочета|=Want to read' (tapped at 351 505): tabs hidden; back arrow yes
PANES: left 2 texts, right 2 texts; likely pane border x=1096 (42% of 2560)
  LEFT: Назад | Искам да прочета
  RIGHT: Списъкът е празен | Отбележи книга с „Искам да прочета“ на с
## D5. The card: 14 November (no band), 15 December and 15 January (the „Твоята шевица“ band)
CARD nov: Моето: signed in
CARD nov (2026-11-29): band absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" content-desc="Баркод на карта DEMO-0001" text="Покажи картата" tex
CARD full nov: band absent
device date now: Tue Dec 15 10:00:07 UTC 2026
CARD dec: Моето: signed in
CARD dec (2026-12-15): band absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" content-desc="Баркод на карта DEMO-0001" text="Покажи картата" tex
CARD full dec: band PRESENT
device date now: Fri Jan 15 10:00:04 UTC 2027
CARD jan: Моето: signed in
CARD jan (2027-01-15): band absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" content-desc="Баркод на карта DEMO-0001" text="Покажи картата" tex
CARD full jan: band PRESENT
device date now: Sun Nov 29 20:05:27 UTC 2026
DEV part: FATAL(any process)=0 of the app=0 ANR=0
contact sheets: 14 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43-dev (1) | Профил: чака | Студен старт · 6 | Първи кадър: медиана 5178 мс, последен 6360 мс | Пълно показване: медиана 5855 мс, последно 7552 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43-dev (1)" text="Профил: чака" text="Студен старт · 6" text="Първи кадър: медиана 5178 мс, последен 6360 мс" text="Пълно показване: медиана 5855 мс, последно 7552 мс" text="Няма записани грешки." content-desc="Н
APP W/E lines (pids ['4855', '9225', '9755', '10122', '11307', '12275']): 284 in 120 groups
       9  E/OpenGLRenderer: Unable to match the desired swap behavior.
       7  W/Parcel: Expecting binder but got null!
       6  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       6  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, kabylake, default
       6  W/ziparchive: Unable to open '/data/app/~~xMKNkqcHN-v#OmakHJJpnw==/org.chyavorec.app.dev-lnP#TJ#_kbyq#j#OM#bOQ==/base.dm': N
       6  W/yavorec.app.dev: Accessing hidden method Landroid/os/SystemProperties;->addChangeCallback(Ljava/lang/Runnable;)V (unsupported, 
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/Gralloc4: allocator #.x is not supported
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       5  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$OutlinedSecureTextField$#.invoke(SecureTextField.kt:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$ui(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$ui(LayoutNodeLayoutDeleg
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       3  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       3  W/yavorec.app.dev: Accessing hidden method Landroid/view/ViewTreeObserver;->dispatchOnScrollChanged()V (unsupported, reflection, 
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
contact sheets: 15 in sheets/
## COMPLETE
## logcat findings
app pids seen: []
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## dev38

```
part dev38; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
installed: devDebug 1.2.43 474be27 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.43-dev 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 7639 ms
## DV1. Моето as a guest and the login screen (FLAG_SECURE: emulator screenshots)
CAP dev38/my-guest: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ДЕМО ДАННИ — само за разрабо · Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА
## DV2. „Картата е издадена“: the sign-in tap recorded from outside (the card lifts, then flies to the hub tile)
EREC login-fly: 50 frames; frames 50; changed between consecutive frames: 4; max diff 1.1; frames=50 motion-start=#10 moving-frames=0 (span 0) kept #9..#20; diffs: 0 1 1 0 0 0 0 0 0 0 0 0
after the sign-in: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Демо вход: DEMO-0001 / demo" text="DEMO-0001demo" text="Читателски номер" text="ПИН (от библиотеката)" content-desc="По
CAP dev38/my-signed-in: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ДЕМО ДАННИ — само за разрабо · Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА
MY signed in: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и срокове за връщане" text="Искам да прочета" text="Книги, които искаш да вземеш" text="Мо
## DV3. Loans and renewal (demo: renew → pending, no new due date → no „Нов лист“ expected)
LOANS: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" content-desc="Назад" text="Моите книги" 
RENEW: no 'Удължи срока' button
## DV4. Messages
MESSAGES: entry not found in Моето: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и с
## DV5. Diary: 5 rosettes on the first book, then the year story (favourite slide)
DIARY: no rating node
YEAR: story did not open
## DV6. The card on 10 December (the „Твоята шевица“ strip) and in fullscreen; 20 January; 14 November (no strip)
device date now: Thu Dec 10 10:00:02 UTC 2026
CARD dec: band node absent
device date now: Wed Jan 20 10:00:05 UTC 2027
CARD jan: band node absent
device date now: Sun Nov 29 18:29:23 UTC 2026
CARD nov: band node absent
## DV7. Tablet landscape: two panes in Моето signed in
TABLET after '=Заети книги|=Loans|Заети': text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изг
TABLET after '=Читателска карта|=Library card': text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изг
DEV38 part: FATAL(any process)=0 of the app=0 ANR=0
A11Y AGG: 2 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43-dev (1) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 5453 мс, последен 4138 мс | Пълно показване: медиана 5856 мс, последно 4624 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43-dev (1)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 5453 мс, последен 4138 мс" text="Пълно показване: медиана 5856 мс, последно 4624 мс" text="Няма записани грешки." content-desc="Н
APP W/E lines (pids ['5360', '9068', '9684', '10445']): 253 in 115 groups
       6  E/OpenGLRenderer: Unable to match the desired swap behavior.
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  W/ziparchive: Unable to open '/data/app/~~UdXSzzFIHpCP-NZ#MoRCfw==/org.chyavorec.app.dev-gGRvjHlOa#DsBrtZOyvOpQ==/base.dm': 
       5  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       4  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, kabylake, default
       4  W/Parcel: Expecting binder but got null!
       4  W/yavorec.app.dev: Accessing hidden method Landroid/os/SystemProperties;->addChangeCallback(Ljava/lang/Runnable;)V (unsupported, 
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/Gralloc4: allocator #.x is not supported
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$OutlinedSecureTextField$#.invoke(SecureTextField.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-egD#TGM(BasicSecureTextField.
       2  W/BasicSecureTextField: 	at androidx.compose.runtime.CompositionLocalKt.CompositionLocalProvider(CompositionLocal.kt:#)
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: []
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'SIGNAL': 1} → crashes.txt
```

## dm33

```
part dm33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
## DM0. Files and the local HTTPS server (runner 10.0.2.2:8443, test CA in the system store)
-rw-r--r-- 1 runner runner 4701802 Nov 29 18:20 app-new-upd-local.apk
-rw-r--r-- 1 runner runner 4701886 Nov 29 18:20 app.apk

dm/:
total 52
-rw-r--r-- 1 runner runner 22181 Nov 29 18:20 app.v0_1_0_p.dm
-rw-r--r-- 1 runner runner 21780 Nov 29 18:20 app.v0_1_5_s.dm
-rw-r--r-- 1 runner runner   409 Nov 29 18:20 dm.json
[{"format":"v0_1_0_p","minSdk":28,"maxSdk":30,"file":"app.v0_1_0_p.dm","sha256":"26302d133aba539419dab4e1f9944c6fb2b684e76d58039e0d3ff5c08b4db18f","size":22181},{"format":"v0_1_5_s","minSdk":31,"maxSdk":null,"file":"app.v0_1_5_s.dm","sha256":"c6d1263b5169c68d1a8906c2140ced5cf5bcfa3b41b0cbe11ddd57a0fb24f760","size":21780}][{"format":"v0_1_0_p","minSdk":28,"maxSdk":30,"file":"app-base.v0_1_0_p.dm","sha256":"9ae1a4fb4dadc4d0b3d7c626c42438a55e7597718a247bdad14914dfef0fa705","size":22078},{"format":"v0_1_5_s","minSdk":31,"maxSdk":null,"file":"app-base.v0_1_5_s.dm","sha256":"9a7ca9918f6bd6e9425c5790

updater build: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000299; update manifest: https://10.0.2.2:8443/update.json (local test server)
test CA in the system store: -rw-r--r-- 1 root root 1159 2026-11-29 18:24 /system/etc/security/cacerts/e84129e0.0; certs: 126
## DM1. Control: pm install session with base.apk + base.dm (no app code), then the same without .dm
CONTROL with-dm (app.v0_1_5_s.dm): session 746746801 → Success;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
CONTROL with-dm dexopt:  path: /data/app/~~7LCodc9AjpHiY-zUjzwigQ==/org.chyavorec.app-kW70rBLeFl8UDYNClyoqQA==/base.apk| x86_64: [status=speed-profile] [reason=install-dm]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
CONTROL with-dm files: /data/misc/profiles/cur/0/org.chyavorec.app:;0 2026-11-29 18:24 primary.prof;/data/misc/profiles/ref/org.chyavorec.app:;20062 2026-11-29 18:24 primary.prof;4701886 2026-11-29 18:24 base.apk;21780 2026-11-29 18:24 base.dm;4096 2026-11-29 18:24 lib;4096 2026-11-29 18:24 oat;
CONTROL with-dm installd/PM: 11-29 18:24:22.991   482   538 I system_server: No primary.vdex file in DexMetadata archive. Not doing fast verification.|11-29 18:24:22.993   421   428 V installd: Running /apex/com.android.art/bin/dex2oat64 in=base.apk out=/data/app/~~7LCodc9AjpHiY-zUjzwigQ==/org.chyavorec.app-kW70rBLeFl8UDYNClyoqQA==/oat/x86_64/base.odex|11-29 18:24:23.062  5772  5772 W dex2oat64: Unexpected CPU variant for x86: x86_64.|11-29 18:24:23.062  5772  5772 W dex2oat64: Known variants: atom, sandybridge, silvermont, kabylake, default|
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CONTROL with-dm first cold starts: TotalTime: 1609 Fully drawn org.chyavorec.app/.MainActivity: +1s669ms TotalTime: 2150 Fully drawn org.chyavorec.app/.MainActivity: +2s159ms TotalTime: 1898 Fully drawn org.chyavorec.app/.MainActivity: +1s991ms 
CONTROL without-dm (app.v0_1_5_s.dm): session 1432437363 → Success;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
CONTROL without-dm dexopt:  path: /data/app/~~2sc5zqtMy5NQBk1aPndbtg==/org.chyavorec.app-pNkKUaA_oWQz02BSH--APw==/base.apk| x86_64: [status=verify] [reason=install]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
CONTROL without-dm files: /data/misc/profiles/cur/0/org.chyavorec.app:;0 2026-11-29 18:25 primary.prof;/data/misc/profiles/ref/org.chyavorec.app:;4701886 2026-11-29 18:25 base.apk;4096 2026-11-29 18:25 lib;4096 2026-11-29 18:25 oat;
CONTROL without-dm installd/PM: 11-29 18:25:15.479   421   421 V installd: Running /apex/com.android.art/bin/dex2oat64 in=base.apk out=/data/app/~~2sc5zqtMy5NQBk1aPndbtg==/org.chyavorec.app-pNkKUaA_oWQz02BSH--APw==/oat/x86_64/base.odex|11-29 18:25:15.558  7270  7270 W dex2oat64: Unexpected CPU variant for x86: x86_64.|11-29 18:25:15.558  7270  7270 W dex2oat64: Known variants: atom, sandybridge, silvermont, kabylake, default|11-29 18:25:15.561  7270  7270 W dex2oat64: Mismatch between dex2oat instruction set features to use (ISA: X86_64 Feature string: -ssse3,-sse4.1,-sse4.2,-avx,-avx2,-popcnt) and those from CPP defines (ISA: X86_64 Feature|
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CONTROL without-dm first cold starts: TotalTime: 1419 Fully drawn org.chyavorec.app/.MainActivity: +1s823ms TotalTime: 1385 Fully drawn org.chyavorec.app/.MainActivity: +1s546ms TotalTime: 1565 Fully drawn org.chyavorec.app/.MainActivity: +1s803ms 
## DM-good. In-app update 1.2.43-local (vc 2000299) → 1.2.43 (vc 2000300) from https://10.0.2.2:8443; dm: 28:30:dm/app.v0_1_0_p.dm 31::dm/app.v0_1_5_s.dm
manifest: vc 2000300 app.apk 4701886 B; dm: 28-30 app.v0_1_0_p.dm 22181 B sha 26302d133a, 31-None app.v0_1_5_s.dm 21780 B sha c6d1263b51
installed upd-local: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000299; update manifest: https://10.0.2.2:8443/update.json (local test server) size 4701802;  versionCode=2000299 minSdk=26 targetSdk=37  versionName=1.2.43 
install-unknown-apps: REQUEST_INSTALL_PACKAGES: allow
DM good: dialog dialog after 13256 ms: text="Нова версия 1.2.43" text="Новата версия е изтеглена и проверена (контролна сума и подпис)." text="Какво ново" text="• Тестово обновяване (емулатор)" text="По-късно" text="Инсталирай" ; files: 4701886 2026-11-29 18:26 update-2000300.apk;21780 2026-11-29 18:26 update-2000300.dm;
DM good RESULT: INSTALLED in 4 s;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
DM good dexopt:  path: /data/app/~~h66EJA26HWoXSABhYOcyCg==/org.chyavorec.app-24sygrCj9PIZZOgYP-hRWw==/base.apk| x86_64: [status=speed-profile] [reason=install-dm]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
DM good files: /data/misc/profiles/cur/0/org.chyavorec.app:;0 2026-11-29 18:26 primary.prof;/data/misc/profiles/ref/org.chyavorec.app:;20062 2026-11-29 18:26 primary.prof;4701886 2026-11-29 18:26 base.apk;21780 2026-11-29 18:26 base.dm;4096 2026-11-29 18:26 lib;4096 2026-11-29 18:26 oat;
DM good server: GET /update.json Range=None If-Range=None -> 200 sent 722/722 B in 0.0 s (rate 0 B/s)~GET /app.apk Range=None If-Range=None -> 200 START (4701886 B)~GET /app.apk Range=None If-Range=None -> 200 sent 4701886/4701886 B in 0.5 s (rate 0 B/s)~GET /app.v0_1_5_s.dm Range=None If-Range=None -> 200 START (21780 B)~GET /app.v0_1_5_s.dm Range=None If-Range=None -> 200 sent 21780/21780 B in 0.0 s (rate 0 B/s)~
DM good PackageManager/installd: 11-29 18:26:19.403   482   538 I system_server: No primary.vdex file in DexMetadata archive. Not doing fast verification.|11-29 18:26:19.404   482   538 I PackageDexOptimizer: Running dexopt (dexoptNeeded=1) on: /data/app/~~h66EJA26HWoXSABhYOcyCg==/org.chyavorec.app-24sygrCj9PIZZOgYP-hRWw==/base.apk pkg=org.chyavorec.app isa=x86_64 dexoptFlags=boot_c|11-29 18:26:19.456  8275  8275 W dex2oat64: /apex/com.android.art/bin/dex2oat64 --zip-fd=8 --zip-location=base.apk --oat-fd=9 --oat-location=/data/app/~~h66EJA26HWoXSABhYOcyCg==/org.chyavorec.app-24sygrCj9PIZZOgYP-hRWw==/oat/x86_6|11-29 18:26:19.466  8275  8275 I dex2oat64: No primary.vdex file in DexMetadata archive. Not doing fast verification.|11-29 18:26:19.466  8275  8275 I dex2oat64: /apex/com.android.art/bin/dex2oat64 --input-vdex-fd=-1 --output-vdex-fd=10 --dm-fd=14 --profile-file-fd=12 --classpath-dir=/data/app/~~h66EJA26HWoXSABhYOcyCg==/org.chyavorec.app-24sygrCj|11-29 18:26:22.489   482   515 W BroadcastQueue: Background execution not allowed: receiving Intent { act=android.intent.action.PACKAGE_ADDED dat=package: flg=0x4000010 (has extras) } to com.google.android.packageinstaller/com.and|11-29 18:26:22.501   482   538 D PackageInstallerSession: Marking session 1620033022 as applied|11-29 18:26:25.925   482  1679 W ziparchive: Unable to open '/product/overlay/ManagedProvisioning__auto_generated_rro_product.dm': No such file or directory|
DM good app diagnostics (update.*): 
DM good: FATAL(any process)=0 of the app=0 ANR=0
DM good first cold starts after the update: TotalTime: 1226 Fully drawn org.chyavorec.app/.MainActivity: +1s273ms TotalTime: 1103 Fully drawn org.chyavorec.app/.MainActivity: +1s303ms TotalTime: 1202 Fully drawn org.chyavorec.app/.MainActivity: +1s245ms 
## DM-badsha. In-app update 1.2.43-local (vc 2000299) → 1.2.43 (vc 2000300) from https://10.0.2.2:8443; dm: 28:30:dm/app.v0_1_0_p.dm:0000000000000000000000000000000000000000000000000000000000000000 31::dm/app.v0_1_5_s.dm:0000000000000000000000000000000000000000000000000000000000000000
manifest: vc 2000300 app.apk 4701886 B; dm: 28-30 app.v0_1_0_p.dm 22181 B sha 0000000000, 31-None app.v0_1_5_s.dm 21780 B sha 0000000000
installed upd-local: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000299; update manifest: https://10.0.2.2:8443/update.json (local test server) size 4701802;  versionCode=2000299 minSdk=26 targetSdk=37  versionName=1.2.43 
install-unknown-apps: REQUEST_INSTALL_PACKAGES: allow
DM badsha: dialog dialog after 12676 ms: text="Нова версия 1.2.43" text="Новата версия е изтеглена и проверена (контролна сума и подпис)." text="Какво ново" text="• Тестово обновяване (емулатор)" text="По-късно" text="Инсталирай" ; files: 4701886 2026-11-29 18:27 update-2000300.apk;
DM badsha RESULT: INSTALLED in 4 s;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
DM badsha dexopt:  path: /data/app/~~6O4HJtZxsWZUe5a3l7j7pQ==/org.chyavorec.app-DQc9um6qiUqfdnFSIT0w8Q==/base.apk| x86_64: [status=verify] [reason=install]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
DM badsha files: /data/misc/profiles/cur/0/org.chyavorec.app:;0 2026-11-29 18:27 primary.prof;/data/misc/profiles/ref/org.chyavorec.app:;4701886 2026-11-29 18:27 base.apk;4096 2026-11-29 18:27 lib;4096 2026-11-29 18:27 oat;
DM badsha server: GET /update.json Range=None If-Range=None -> 200 sent 722/722 B in 0.0 s (rate 0 B/s)~GET /app.apk Range=None If-Range=None -> 200 START (4701886 B)~GET /app.apk Range=None If-Range=None -> 200 sent 4701886/4701886 B in 0.0 s (rate 0 B/s)~GET /app.v0_1_5_s.dm Range=None If-Range=None -> 200 START (21780 B)~GET /app.v0_1_5_s.dm Range=None If-Range=None -> 200 sent 21780/21780 B in 0.0 s (rate 0 B/s)~
DM badsha PackageManager/installd: 11-29 18:27:15.552   482   538 W ziparchive: Unable to open '/data/app/~~6O4HJtZxsWZUe5a3l7j7pQ==/org.chyavorec.app-DQc9um6qiUqfdnFSIT0w8Q==/base.dm': No such file or directory|11-29 18:27:15.552   482   538 I PackageDexOptimizer: Running dexopt (dexoptNeeded=1) on: /data/app/~~6O4HJtZxsWZUe5a3l7j7pQ==/org.chyavorec.app-DQc9um6qiUqfdnFSIT0w8Q==/base.apk pkg=org.chyavorec.app isa=x86_64 dexoptFlags=boot_c|11-29 18:27:16.618   482   538 D PackageInstallerSession: Marking session 1608376851 as applied|11-29 18:27:16.663   482   515 W BroadcastQueue: Background execution not allowed: receiving Intent { act=android.intent.action.PACKAGE_ADDED dat=package: flg=0x4000010 (has extras) } to com.google.android.packageinstaller/com.and|11-29 18:27:22.318   482   749 W ziparchive: Unable to open '/product/overlay/ManagedProvisioning__auto_generated_rro_product.dm': No such file or directory|11-29 18:27:22.318   482   749 W ziparchive: Unable to open '/product/overlay/ManagedProvisioning__auto_generated_rro_product.dm': No such file or directory|11-29 18:27:22.318   482   749 W ziparchive: Unable to open '/vendor/overlay/CarrierConfig__auto_generated_rro_vendor.dm': No such file or directory|11-29 18:27:22.318   482   749 W ziparchive: Unable to open '/vendor/overlay/CarrierConfig__auto_generated_rro_vendor.dm': No such file or directory|
DM badsha app diagnostics (update.*): {"at":1795976830974,"tag":"update.dm","error":"dm checksum mismatch"}|
DM badsha: FATAL(any process)=0 of the app=0 ANR=0
DM badsha first cold starts after the update: TotalTime: 1135 Fully drawn org.chyavorec.app/.MainActivity: +1s302ms TotalTime: 1323 Fully drawn org.chyavorec.app/.MainActivity: +1s536ms TotalTime: 1515 Fully drawn org.chyavorec.app/.MainActivity: +1s786ms 
## DM-junk. In-app update 1.2.43-local (vc 2000299) → 1.2.43 (vc 2000300) from https://10.0.2.2:8443; dm: 28:30:/home/runner/upc-srv/junk.v0_1_0_p.dm 31::/home/runner/upc-srv/junk.v0_1_5_s.dm
manifest: vc 2000300 app.apk 4701886 B; dm: 28-30 junk.v0_1_0_p.dm 24000 B sha 3b03277fb1, 31-None junk.v0_1_5_s.dm 24000 B sha 3b03277fb1
installed upd-local: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000299; update manifest: https://10.0.2.2:8443/update.json (local test server) size 4701802;  versionCode=2000299 minSdk=26 targetSdk=37  versionName=1.2.43 
install-unknown-apps: REQUEST_INSTALL_PACKAGES: allow
DM junk: dialog dialog after 12373 ms: text="Нова версия 1.2.43" text="Новата версия е изтеглена и проверена (контролна сума и подпис)." text="Какво ново" text="• Тестово обновяване (емулатор)" text="По-късно" text="Инсталирай" ; files: 4701886 2026-11-29 18:28 update-2000300.apk;24000 2026-11-29 18:28 update-2000300.dm;
INSTALLER: text="Chitalishte Yavorets" text="Do you want to update this app?" text="Cancel" text="Update" 
DM junk RESULT: INSTALLED in 9 s;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
DM junk dexopt:  path: /data/app/~~qhFyLYiuoA2rZvWOf7x2lg==/org.chyavorec.app-EHy7KalxudkTI2j_rMKwCQ==/base.apk| x86_64: [status=verify] [reason=install]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
DM junk files: /data/misc/profiles/cur/0/org.chyavorec.app:;0 2026-11-29 18:28 primary.prof;/data/misc/profiles/ref/org.chyavorec.app:;4701886 2026-11-29 18:28 base.apk;4096 2026-11-29 18:28 lib;4096 2026-11-29 18:28 oat;
DM junk server: GET /update.json Range=None If-Range=None -> 200 sent 724/724 B in 0.0 s (rate 0 B/s)~GET /app.apk Range=None If-Range=None -> 200 START (4701886 B)~GET /app.apk Range=None If-Range=None -> 200 sent 4701886/4701886 B in 0.1 s (rate 0 B/s)~GET /junk.v0_1_5_s.dm Range=None If-Range=None -> 200 START (24000 B)~GET /junk.v0_1_5_s.dm Range=None If-Range=None -> 200 sent 24000/24000 B in 0.0 s (rate 0 B/s)~
DM junk PackageManager/installd: 11-29 18:28:12.323   482   538 D ziparchive: Zip: EOCD not found, /data/app/vmdl1891037638.tmp/base.dm is not zip|11-29 18:28:12.352   482   538 W PackageManager: Failed parse during installPackageLI: Error opening /data/app/vmdl1891037638.tmp/base.dm: Invalid file|11-29 18:28:12.362   482   538 D PackageInstallerSession: Marking session 1891037638 as failed: INSTALL_FAILED_BAD_DEX_METADATA: Failed parse during installPackageLI: Error opening /data/app/vmdl1891037638.tmp/base.dm: Invalid fil|11-29 18:28:12.534   482  2702 I ActivityTaskManager: START u0 {act=android.content.pm.action.CONFIRM_INSTALL flg=0x10000000 pkg=com.google.android.packageinstaller cmp=com.google.android.packageinstaller/com.android.packageinstal|11-29 18:28:12.557   482  2702 V SplashScreenExceptionList: SplashScreen checking exception for package com.google.android.packageinstaller (target sdk:33) -> false|11-29 18:28:12.738   482  2734 I ActivityTaskManager: START u0 {act=android.content.pm.action.CONFIRM_INSTALL flg=0x2000001 pkg=com.google.android.packageinstaller cmp=com.google.android.packageinstaller/com.android.packageinstall|11-29 18:28:13.038   482   831 D CoreBackPreview: Window{46079ac u0 com.google.android.packageinstaller/com.android.packageinstaller.PackageInstallerActivity}: Setting back callback OnBackInvokedCallbackInfo{mCallback=android.wind|11-29 18:28:13.288   482   504 I ActivityTaskManager: Displayed com.google.android.packageinstaller/com.android.
DM junk app diagnostics (update.*): {"at":1795976892373,"tag":"update.install-status","error":"PackageInstaller status 4"}|{"at":1795976892375,"tag":"update.dm","error":"install with dm failed (4), retrying without it"}|
DM junk: FATAL(any process)=0 of the app=0 ANR=0
DM junk first cold starts after the update: TotalTime: 1213 Fully drawn org.chyavorec.app/.MainActivity: +1s420ms TotalTime: 1414 Fully drawn org.chyavorec.app/.MainActivity: +1s628ms TotalTime: 1543 Fully drawn org.chyavorec.app/.MainActivity: +1s768ms 
## DM-old137. In-app update 1.2.43-local (vc 2000299) → 1.2.43 (vc 2000300) from https://10.0.2.2:8443; dm: 31::dm-base/app-base.v0_1_5_s.dm
manifest: vc 2000300 app.apk 4701886 B; dm: 31-None app-base.v0_1_5_s.dm 21654 B sha 9a7ca9918f
installed upd-local: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000299; update manifest: https://10.0.2.2:8443/update.json (local test server) size 4701802;  versionCode=2000299 minSdk=26 targetSdk=37  versionName=1.2.43 
install-unknown-apps: REQUEST_INSTALL_PACKAGES: allow
DM old137: dialog dialog after 12334 ms: text="Нова версия 1.2.43" text="Новата версия е изтеглена и проверена (контролна сума и подпис)." text="Какво ново" text="• Тестово обновяване (емулатор)" text="По-късно" text="Инсталирай" ; files: 4701886 2026-11-29 18:29 update-2000300.apk;21654 2026-11-29 18:29 update-2000300.dm;
DM old137 RESULT: INSTALLED in 4 s;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
DM old137 dexopt:  path: /data/app/~~pOVUKP_7W_tJ8ZaheTc9Ww==/org.chyavorec.app-MrKGVbJpYlgfpzel7y-TEA==/base.apk| x86_64: [status=speed-profile] [reason=install-dm]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
DM old137 files: /data/misc/profiles/cur/0/org.chyavorec.app:;20062 2026-11-29 18:29 primary.prof;/data/misc/profiles/ref/org.chyavorec.app:;19938 2026-11-29 18:29 primary.prof;4701886 2026-11-29 18:29 base.apk;21654 2026-11-29 18:29 base.dm;4096 2026-11-29 18:29 lib;4096 2026-11-29 18:29 oat;
DM old137 server: GET /update.json Range=None If-Range=None -> 200 sent 535/535 B in 0.0 s (rate 0 B/s)~GET /app.apk Range=None If-Range=None -> 200 START (4701886 B)~GET /app.apk Range=None If-Range=None -> 200 sent 4701886/4701886 B in 0.1 s (rate 0 B/s)~GET /app-base.v0_1_5_s.dm Range=None If-Range=None -> 200 START (21654 B)~GET /app-base.v0_1_5_s.dm Range=None If-Range=None -> 200 sent 21654/21654 B in 0.0 s (rate 0 B/s)~
DM old137 PackageManager/installd: 11-29 18:29:16.183   482   538 I system_server: No primary.vdex file in DexMetadata archive. Not doing fast verification.|11-29 18:29:16.183   482   538 I PackageDexOptimizer: Running dexopt (dexoptNeeded=1) on: /data/app/~~pOVUKP_7W_tJ8ZaheTc9Ww==/org.chyavorec.app-MrKGVbJpYlgfpzel7y-TEA==/base.apk pkg=org.chyavorec.app isa=x86_64 dexoptFlags=boot_c|11-29 18:29:16.271 10450 10450 W dex2oat64: /apex/com.android.art/bin/dex2oat64 --zip-fd=8 --zip-location=base.apk --oat-fd=9 --oat-location=/data/app/~~pOVUKP_7W_tJ8ZaheTc9Ww==/org.chyavorec.app-MrKGVbJpYlgfpzel7y-TEA==/oat/x86_6|11-29 18:29:16.278 10450 10450 I dex2oat64: No primary.vdex file in DexMetadata archive. Not doing fast verification.|11-29 18:29:16.278 10450 10450 I dex2oat64: /apex/com.android.art/bin/dex2oat64 --input-vdex-fd=-1 --output-vdex-fd=10 --dm-fd=14 --profile-file-fd=12 --classpath-dir=/data/app/~~pOVUKP_7W_tJ8ZaheTc9Ww==/org.chyavorec.app-MrKGVbJp|11-29 18:29:16.905   482   538 D PackageInstallerSession: Marking session 2017699381 as applied|11-29 18:29:16.941   482   515 W BroadcastQueue: Background execution not allowed: receiving Intent { act=android.intent.action.PACKAGE_ADDED dat=package: flg=0x4000010 (has extras) } to com.google.android.packageinstaller/com.and|11-29 18:29:22.749   482   833 W ziparchive: Unable to open '/product/overlay/ManagedProvisioning__auto_generated_rro_product.dm': No such file or directory|
DM old137 app diagnostics (update.*): 
DM old137: FATAL(any process)=0 of the app=0 ANR=0
DM old137 first cold starts after the update: TotalTime: 1831 Fully drawn org.chyavorec.app/.MainActivity: +2s141ms TotalTime: 1371 Fully drawn org.chyavorec.app/.MainActivity: +1s532ms TotalTime: 1254 Fully drawn org.chyavorec.app/.MainActivity: +1s475ms 
## DM-none. In-app update 1.2.43-local (vc 2000299) → 1.2.43 (vc 2000300) from https://10.0.2.2:8443; dm: none
manifest: vc 2000300 app.apk 4701886 B; dm: 
installed upd-local: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000299; update manifest: https://10.0.2.2:8443/update.json (local test server) size 4701802;  versionCode=2000299 minSdk=26 targetSdk=37  versionName=1.2.43 
install-unknown-apps: REQUEST_INSTALL_PACKAGES: allow
DM none: dialog dialog after 12566 ms: text="Нова версия 1.2.43" text="Новата версия е изтеглена и проверена (контролна сума и подпис)." text="Какво ново" text="• Тестово обновяване (емулатор)" text="По-късно" text="Инсталирай" ; files: 4701886 2026-11-29 18:30 update-2000300.apk;
DM none RESULT: INSTALLED in 4 s;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
DM none dexopt:  path: /data/app/~~rP0Rc7Hfmmh2ItngISHmQQ==/org.chyavorec.app--u8r4gL1NJx2wy_nR4INQw==/base.apk| x86_64: [status=verify] [reason=install]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
DM none files: /data/misc/profiles/cur/0/org.chyavorec.app:;20062 2026-11-29 18:30 primary.prof;/data/misc/profiles/ref/org.chyavorec.app:;4701886 2026-11-29 18:30 base.apk;4096 2026-11-29 18:30 lib;4096 2026-11-29 18:30 oat;
DM none server: GET /update.json Range=None If-Range=None -> 200 sent 324/324 B in 0.0 s (rate 0 B/s)~GET /app.apk Range=None If-Range=None -> 200 START (4701886 B)~GET /app.apk Range=None If-Range=None -> 200 sent 4701886/4701886 B in 0.4 s (rate 0 B/s)~
DM none PackageManager/installd: 11-29 18:30:14.683   482   538 W ziparchive: Unable to open '/data/app/~~rP0Rc7Hfmmh2ItngISHmQQ==/org.chyavorec.app--u8r4gL1NJx2wy_nR4INQw==/base.dm': No such file or directory|11-29 18:30:14.684   482   538 I PackageDexOptimizer: Running dexopt (dexoptNeeded=1) on: /data/app/~~rP0Rc7Hfmmh2ItngISHmQQ==/org.chyavorec.app--u8r4gL1NJx2wy_nR4INQw==/base.apk pkg=org.chyavorec.app isa=x86_64 dexoptFlags=boot_c|11-29 18:30:15.804   482   538 D PackageInstallerSession: Marking session 1953181256 as applied|11-29 18:30:15.886   482   515 W BroadcastQueue: Background execution not allowed: receiving Intent { act=android.intent.action.PACKAGE_ADDED dat=package: flg=0x4000010 (has extras) } to com.google.android.packageinstaller/com.and|11-29 18:30:21.467   482  1500 W ziparchive: Unable to open '/product/overlay/ManagedProvisioning__auto_generated_rro_product.dm': No such file or directory|11-29 18:30:21.467   482  1500 W ziparchive: Unable to open '/product/overlay/ManagedProvisioning__auto_generated_rro_product.dm': No such file or directory|11-29 18:30:21.467   482  1500 W ziparchive: Unable to open '/vendor/overlay/CarrierConfig__auto_generated_rro_vendor.dm': No such file or directory|11-29 18:30:21.467   482  1500 W ziparchive: Unable to open '/vendor/overlay/CarrierConfig__auto_generated_rro_vendor.dm': No such file or directory|
DM none app diagnostics (update.*): 
DM none: FATAL(any process)=0 of the app=0 ANR=0
DM none first cold starts after the update: TotalTime: 1381 Fully drawn org.chyavorec.app/.MainActivity: +1s609ms TotalTime: 1417 Fully drawn org.chyavorec.app/.MainActivity: +1s629ms TotalTime: 1262 Fully drawn org.chyavorec.app/.MainActivity: +1s463ms 
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 1271 мс, последен 1106 мс | Пълно показване: медиана 1495 мс, последно 1313 мс | Топъл старт · 1 | Първи кадър: медиана 1090 мс, последен 1090 мс | Пълно показване: медиана 1296 
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 1271 мс, последен 1106 мс" text="Пълно показване: медиана 1495 мс, последно 1313 мс" text="Топъл старт · 1" text="Първи кадър: 
APP W/E lines (pids ['6049', '6757', '6959', '7075', '7427', '7700', '7842', '7915', '8089', '8320', '8487', '8560', '8617', '8805', '8989', '9199', '9256', '9317', '9509', '9801', '9964', '10023', '10085', '10277', '10466', '10743', '10866', '10925', '11123', '11303', '11483', '11538', '11599']): 269 in 16 groups
      48  E/OpenGLRenderer: Unable to match the desired swap behavior.
      43  W/Parcel: Expecting binder but got null!
      33  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      33  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
      33  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      33  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      33  W/Gralloc4: allocator #.x is not supported
       5  W/PackageParser: Unknown element under <manifest>: queries at /data/user/#/org.chyavorec.app/no_backup/updates/update-#.apk.par
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#da#d#e-#c-#-a#d#-#d#e#a#d#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#ffd#-#d-#-a#-#fdee#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=b#ecad-#c-#-b#ae-#c#aadb#a#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#-ef#a-#a#-b#f-#e#c#f#, generation=#)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#bea-#f#-#de-#-#fe#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ba#d#-#-#d-#ed-a#a#c#f, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#eaf#-#-#c-#c#c-e#dfd#a, generation=#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6049', '6757', '6959', '7075', '7427', '7700', '7842', '7915', '8089', '8320', '8487', '8560', '8617', '8805', '8989', '9199', '9256', '9317', '9509', '9801', '9964', '10023', '10085', '10277', '10466', '10743', '10866', '10925', '11123', '11303', '11483', '11538', '11599']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 26
   skipped-frames events=26 max=59 total=925
== Davey: 37
   davey events=37 max=1341ms median=826ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## dv33

```
part dv33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
installed: devDebug 1.2.43 474be27 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.43-dev 
## D0. Time zone Europe/Sofia, device date Thursday 3 December 2026 12:00: the demo loan „demo-2“ is due in 2 days (Saturday, closed)
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-11-29 21:57 EET
device date now: Thu Dec  3 12:00:16 EET 2026
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5654 ms
## D1. Demo sign-in (DEMO-0001 / demo)
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1880 enabled=true class=android.view.View bounds=(63, 1812, 1017, 1949); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[494,1854][586,1907]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
## D2. Loan reminder two days before (Thursday → due Saturday, a closed day): the notification text
LOANS (Thursday): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: Преди 0 минути" text="Демо заглавие (просрочено)" text="Демо автор" text="Взета на 24.10.2026" text="Срокът изтече на 30.11.2026" text="просрочена с 3 дни" text="Удължавана 2 пъти" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Демо заглавие (наближава срок)" text="Демо автор" text="Взета на 05.11.2026" text="Връщане: 05.12.2026" text="остават 2 дни" text="Удължавана 1 път" text="Удължи срока" text="Под игото" text="Иван Вазов" text="Взета на 19.11.2026" text="Връщане: 10.12.2026" text="остават 7 дни" text="Удължи срока" content-desc="Назад" text="Моите книги" 
jobscheduler run -f 0: Running job [FORCED]
jobscheduler run -f 3: Running job [FORCED]
jobscheduler run -f 4: Running job [FORCED]
jobscheduler run -f 5: Running job [FORCED]
jobscheduler run -f 7: Running job [FORCED]
[thu-1200] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 05.12] bigText=[Демо заглавие (наближава срок) — до 05.12] actions=['Удължи']
[thu-1200] NOTIF total for org.chyavorec.app.dev: 1
## D3. The signed-in screens (light)
MY tile 'Моят профил|My profile' (light): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Читателски номер" text="DEMO-0001" text="Категория" text="възрастен" text="Дата на регистрация" text="3 декември 2024" text="Активно" text="Последна синхронизаци
MY tile 'Моето членство|My membership' (light): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="3 декември 2024" text="Валидно до" text="31 декември 2026" content-desc="QR код на картата" 
MY tile 'Известия|Notifications' (light): text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събит
## D4. Renew
RENEW: Удължаването е отказано: Книгата е заявена от друг читател.|Заявено удължаване · чака библиотеката|
## D5. Diary: 5 rosettes and a note on the first book
DIARY before: rating [content-desc="Оценка на книгата" content-desc="Оценка на книгата" ] note absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
DIARY after 5 rosettes and a note: rating [content-desc="Оценка на книгата" ] note PRESENT; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
## D6. Sign-out: cancel; then keep the diary (checkbox unticked, rotated while open) → sign in → the diary is back
SIGNOUT c1 dialog: checkbox [checked=true]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Изтрий и бележките от читателския дневник" text="Отказ" text="Изход" 
SIGNOUT c1 cancelled: „Изход“ still on the screen yes; text="МОЕТО ЧЕТЕНЕ" text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="По раздели" 
SIGNOUT k1 dialog: checkbox [checked=true]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Изтрий и бележките от читателския дневник" text="Отказ" text="Изход" 
SIGNOUT k1 after a tap on the checkbox: [checked=false]; the note „остават само на този телефон“ SHOWN
SIGNOUT k1 in landscape: dialog shown; checkbox [checked=false]; buttons visible
SIGNOUT k1 back in portrait: dialog shown; checkbox [checked=false]
SIGNOUT k1 confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
DIARY as a guest after the sign-out (kept): rating row not found
DIARY as a guest after the sign-out (kept): rating [] note absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" text="Влез, за да водиш читателски дневник — оценки на прочетените к
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1880 enabled=true class=android.view.View bounds=(63, 1812, 1017, 1949); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[494,1854][586,1907]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
DIARY after the next sign-in (kept → expected PRESENT): rating [content-desc="Оценка на книгата" ] note PRESENT; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
## D7. Sign-out with the default (delete the diary) → sign in → the diary is empty; a sign-out with an empty diary has no checkbox
SIGNOUT d1 dialog: checkbox [checked=true]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Изтрий и бележките от читателския дневник" text="Отказ" text="Изход" 
SIGNOUT d1 confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1880 enabled=true class=android.view.View bounds=(63, 1812, 1017, 1949); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[494,1854][586,1907]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
DIARY after the next sign-in (deleted → expected absent): rating [content-desc="Оценка на книгата" content-desc="Оценка на книгата" ] note absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
SIGNOUT c2 dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Отказ" text="Изход" 
SIGNOUT c2 cancelled: „Изход“ still on the screen yes; text="МОЕТО ЧЕТЕНЕ" text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="По раздели" 
## D8. Reminder texts by weekday (each: new date, restart, loans, 80 s, jobs forced)
device date now: Mon Nov 30 11:00:05 EET 2026
LOANS on Mon 2026-11-30 11:00: text="Демо заглавие (просрочено)" text="Срокът изтече на 27.11.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
jobscheduler run -f 8: Running job [FORCED]
jobscheduler run -f 22: Running job [FORCED]
jobscheduler run -f 23: Running job [FORCED]
jobscheduler run -f 25: Running job [FORCED]
jobscheduler run -f 26: Running job [FORCED]
[mon-1100] NOTIF id=600 tag=null channel=loans title=[Известия за заетите книги] text=[null] bigText=[-] actions=[]
[mon-1100] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 02.12] bigText=[Демо заглавие (наближава срок) — до 02.12] actions=['Удължи']
[mon-1100] NOTIF id=55832 tag=null channel=loans title=[Срокът е удължен] text=[Срокът на „Демо заглавие (наближава срок)“ е удължен до 02.12.2026] bigText=[Срокът на „Демо заглавие (наближава срок)“ е удължен до 02.12.2026] actions=[]
[mon-1100] NOTIF total for org.chyavorec.app.dev: 3
device date now: Fri Dec  4 12:00:02 EET 2026
LOANS on Fri 2026-12-04 12:00: text="Демо заглавие (просрочено)" text="Срокът изтече на 01.12.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
jobscheduler run -f 27: Running job [FORCED]
jobscheduler run -f 30: Running job [FORCED]
jobscheduler run -f 31: Running job [FORCED]
jobscheduler run -f 33: Running job [FORCED]
jobscheduler run -f 34: Running job [FORCED]
[fri-1200] NOTIF id=600 tag=null channel=loans title=[Известия за заетите книги] text=[null] bigText=[-] actions=[]
[fri-1200] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 06.12] bigText=[Демо заглавие (наближава срок) — до 06.12] actions=['Удължи']
[fri-1200] NOTIF id=25833 tag=null channel=loans title=[Просрочена книга] text=[Демо заглавие (просрочено] bigText=[Демо заглавие (просрочено] actions=[]
[fri-1200] NOTIF total for org.chyavorec.app.dev: 3
device date now: Fri Dec  4 17:30:04 EET 2026
LOANS on Fri 2026-12-04 17:30: text="Демо заглавие (просрочено)" text="Срокът изтече на 01.12.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
jobscheduler run -f 35: Running job [FORCED]
jobscheduler run -f 38: Running job [FORCED]
[fri-1730] NOTIF total for org.chyavorec.app.dev: 0
device date now: Sat Dec  5 11:00:03 EET 2026
LOANS on Sat 2026-12-05 11:00: text="Демо заглавие (просрочено)" text="Срокът изтече на 02.12.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
jobscheduler run -f 42: Running job [FORCED]
jobscheduler run -f 43: Running job [FORCED]
jobscheduler run -f 45: Running job [FORCED]
jobscheduler run -f 46: Running job [FORCED]
jobscheduler run -f 47: Running job [FORCED]
[sat-1100] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 07.12] bigText=[Демо заглавие (наближава срок) — до 07.12] actions=['Удължи']
[sat-1100] NOTIF total for org.chyavorec.app.dev: 1
device date now: Wed Dec  2 20:30:04 EET 2026
LOANS on Wed 2026-12-02 20:30: text="Демо заглавие (просрочено)" text="Срокът изтече на 29.11.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
jobscheduler run -f 49: Running job [FORCED]
jobscheduler run -f 51: Running job [FORCED]
jobscheduler run -f 52: Running job [FORCED]
jobscheduler run -f 53: Running job [FORCED]
jobscheduler run -f 54: Running job [FORCED]
[wed-2030-quiet-expect-none] NOTIF total for org.chyavorec.app.dev: 0
## D9. The signed-in screens in dark, and in English + dark
MY tile 'Моят профил|My profile' (dark): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Читателски номер" text="DEMO-0001" text="Категория" text="възрастен" text="Дата на регистрация" text="2 декември 2024" text="Активно" text="Последна синхронизаци
MY tile 'Моето членство|My membership' (dark): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="2 декември 2024" text="Валидно до" text="31 декември 2026" content-desc="QR код на картата" 
MY tile 'Известия|Notifications' (dark): text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събит
MY tile 'Моят профил|My profile' (en-dark): text="DEMO DATA — development only, not real" text="Демо Читател" text="Reader number" text="DEMO-0001" text="Category" text="възрастен" text="Registration date" text="December 2, 2024" text="Active" text="Last synced: 1 minute ago" 
MY tile 'Моето членство|My membership' (en-dark): text="DEMO DATA — development only, not real" text="Демо Читател" text="Active" text="Member number" text="DEMO-0001" text="Member since" text="December 2, 2024" text="Valid until" text="December 31, 2026" content-desc="Card QR code" 
MY tile 'Известия|Notifications' (en-dark): text="Notifications are prepared on the device itself — no advertising or tracking services." text="Messages" text="Messages the centre sends to app users" text="News" text="A new post on the website" text="Events" text="Event reminders" te
SIGNOUT en dialog: checkbox [label not found]; text="Sign out?" text="Your session and all reader data stored on this device will be deleted." text="Cancel" text="Sign out" 
SIGNOUT en cancelled: „Изход“ still on the screen yes; text="MY READING" text="Books per month" text="Full history" content-desc="30 books in the last 12 months, most in October" text="By section" 
## D10. StrictMode and errors of the debug build
STRICT pids of org.chyavorec.app.dev: ['6653', '13559', '14227', '15538', '16242', '17028', '17375', '18518']; StrictMode/CloseGuard messages: 0
STACKS (one example per kind):
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-12-02 18:40 UTC
device date now: Sun Nov 29 20:31:51 UTC 2026
DV dv33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0; StrictMode lines 1373
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43-dev (1) | Профил: чака | Студен старт · 8 | Първи кадър: медиана 3682 мс, последен 2096 мс | Пълно показване: медиана 4344 мс, последно 2826 мс | Топъл старт · 3 | Първи кадър: медиана 452 мс, последен 359 мс | Насечени кадри по екрани | my: 4,3
DIAG SCREEN (scrolled): text="Версия 1.2.43-dev (1)" text="Профил: чака" text="Студен старт · 8" text="Първи кадър: медиана 3682 мс, последен 2096 мс" text="Пълно показване: медиана 4344 мс, последно 2826 мс" text="Топъл старт · 3" text="Първи кадър: медиана 452 мс, последен 359 мс" text="Насечени кадри по екрани" text="my: 4,3 % от 513 кадъра · най-бавен 694 мс" text="CPU време на кадъра (без видеокартата): средно 318 мс, най-бавен 866 мс" text="login: 3,1 % от 97 кадъра · най-бавен 505 мс" text="CPU време на кадъра (без видеокартата): средно 217 мс, най-бавен 721 мс" text="card/full: 1,7 % от 59 кадъра · най-бавен 536 мс" text="CPU време на кадъра (без видеокартата): средно 538 мс, най-бавен 979 мс" text="home: 1
APP W/E lines (pids ['6653', '13559', '14227', '15538', '16242', '17028', '17375', '18518']): 1472 in 118 groups
      46  E/OpenGLRenderer: Unable to match the desired swap behavior.
      36  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      36  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      32  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      32  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      30  W/Parcel: Expecting binder but got null!
      28  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      24  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$OutlinedSecureTextField$#.invoke(SecureTextField.kt:#)
      24  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$ui(LookaheadPassDelegate.kt:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$ui(LayoutNodeLayoutDeleg
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      20  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
      18  W/ziparchive: Unable to open '/data/app/~~bYRF#m#ZctT#P#VZSB#Uw==/org.chyavorec.app.dev-TtYHEhsLslsEyRCv#BhGDQ==/base.dm': N
      16  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      16  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, kabylake, default
      16  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      16  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      16  W/yavorec.app.dev: Accessing hidden method Landroid/os/SystemProperties;->addChangeCallback(Ljava/lang/Runnable;)V (unsupported, 
      16  W/Gralloc4: allocator #.x is not supported
      16  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
      16  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
      12  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
      12  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: []
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'SIGNAL': 2} → crashes.txt
```

## dv36x

```
part dv36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
installed: devDebug 1.2.43 474be27 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.43-dev 
## D0. Time zone Europe/Sofia, device date Thursday 3 December 2026 12:00: the demo loan „demo-2“ is due in 2 days (Saturday, closed)
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-11-29 21:57 EET
device date now: Thu Dec  3 12:00:02 EET 2026
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 10887 ms
## D1. Demo sign-in (DEMO-0001 / demo)
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1880 enabled=true class=android.view.View bounds=(63, 1812, 1017, 1949); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[495,1854][586,1907]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
## D2. Loan reminder two days before (Thursday → due Saturday, a closed day): the notification text
LOANS (Thursday): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: Преди 0 минути" text="Демо заглавие (просрочено)" text="Демо автор" text="Взета на 24.10.2026" text="Срокът изтече на 30.11.2026" text="просрочена с 3 дни" text="Удължавана 2 пъти" text="Удължаването е отказано: Книгата е заявена от друг читател." text="Демо заглавие (наближава срок)" text="Демо автор" text="Взета на 05.11.2026" text="Връщане: 05.12.2026" text="остават 2 дни" text="Удължавана 1 път" text="Удължи срока" text="Под игото" text="Иван Вазов" text="Взета на 19.11.2026" text="Връщане: 10.12.2026" text="остават 7 дни" text="Удължи срока" content-desc="Назад" text="Моите книги" 
[thu-1200] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 05.12] bigText=[Демо заглавие (наближава срок) — до 05.12] actions=['Удължи']
[thu-1200] NOTIF total for org.chyavorec.app.dev: 1
## D3. The signed-in screens (light)
MY tile 'Моят профил|My profile' (light): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Читателски номер" text="DEMO-0001" text="Категория" text="възрастен" text="Дата на регистрация" text="3 декември 2024" text="Активно" text="Последна синхронизаци
MY tile 'Моето членство|My membership' (light): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="3 декември 2024" text="Валидно до" text="31 декември 2026" content-desc="QR код на картата" 
MY tile 'Известия|Notifications' (light): text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събит
## D4. Renew
RENEW: Удължаването е отказано: Книгата е заявена от друг читател.|Заявено удължаване · чака библиотеката|
## D5. Diary: 5 rosettes and a note on the first book
DIARY before: rating [content-desc="Оценка на книгата" content-desc="Оценка на книгата" ] note absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
DIARY after 5 rosettes and a note: rating [content-desc="Оценка на книгата" ] note PRESENT; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
## D6. Sign-out: cancel; then keep the diary (checkbox unticked, rotated while open) → sign in → the diary is back
SIGNOUT c1 dialog: checkbox [checked=true]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Изтрий и бележките от читателския дневник" text="Отказ" text="Изход" 
SIGNOUT c1 cancelled: „Изход“ still on the screen yes; text="МОЕТО ЧЕТЕНЕ" text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="По раздели" 
SIGNOUT k1 dialog: checkbox [checked=true]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Изтрий и бележките от читателския дневник" text="Отказ" text="Изход" 
SIGNOUT k1 after a tap on the checkbox: [checked=false]; the note „остават само на този телефон“ SHOWN
SIGNOUT k1 in landscape: dialog shown; checkbox [checked=false]; buttons visible
SIGNOUT k1 back in portrait: dialog shown; checkbox [checked=false]
SIGNOUT k1 confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
DIARY as a guest after the sign-out (kept): rating row not found
DIARY as a guest after the sign-out (kept): rating [] note absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Нещо се обърка" text="Сесията е изтекла. Моля, влез отново." text="Вход" text="Влез, за да водиш читателски дневник — оценки на прочетените к
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1880 enabled=true class=android.view.View bounds=(63, 1812, 1017, 1949); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[495,1854][586,1907]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
DIARY after the next sign-in (kept → expected PRESENT): rating [content-desc="Оценка на книгата" ] note PRESENT; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
## D7. Sign-out with the default (delete the diary) → sign in → the diary is empty; a sign-out with an empty diary has no checkbox
SIGNOUT d1 dialog: checkbox [checked=true]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Изтрий и бележките от читателския дневник" text="Отказ" text="Изход" 
SIGNOUT d1 confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1880 enabled=true class=android.view.View bounds=(63, 1812, 1017, 1949); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[495,1854][586,1907]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
DIARY after the next sign-in (deleted → expected absent): rating [content-desc="Оценка на книгата" content-desc="Оценка на книгата" ] note absent; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" text="Под игото" text="Иван Вазов" 
SIGNOUT c2 dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на устройството читателски данни ще бъдат изтрити." text="Отказ" text="Изход" 
SIGNOUT c2 cancelled: „Изход“ still on the screen yes; text="МОЕТО ЧЕТЕНЕ" text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="По раздели" 
## D8. Reminder texts by weekday (each: new date, restart, loans, 80 s, jobs forced)
device date now: Mon Nov 30 11:00:02 EET 2026
LOANS on Mon 2026-11-30 11:00: text="Демо заглавие (просрочено)" text="Срокът изтече на 27.11.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
[mon-1100] NOTIF id=600 tag=null channel=loans title=[Известия за заетите книги] text=[null] bigText=[-] actions=[]
[mon-1100] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 02.12] bigText=[Демо заглавие (наближава срок) — до 02.12] actions=['Удължи']
[mon-1100] NOTIF id=55832 tag=null channel=loans title=[Срокът е удължен] text=[Срокът на „Демо заглавие (наближава срок)“ е удължен до 02.12.2026] bigText=[Срокът на „Демо заглавие (наближава срок)“ е удължен до 02.12.2026] actions=[]
[mon-1100] NOTIF total for org.chyavorec.app.dev: 3
device date now: Fri Dec  4 12:00:02 EET 2026
LOANS on Fri 2026-12-04 12:00: text="Демо заглавие (просрочено)" text="Срокът изтече на 01.12.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
[fri-1200] NOTIF id=600 tag=null channel=loans title=[Известия за заетите книги] text=[null] bigText=[-] actions=[]
[fri-1200] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 06.12] bigText=[Демо заглавие (наближава срок) — до 06.12] actions=['Удължи']
[fri-1200] NOTIF id=25833 tag=null channel=loans title=[Просрочена книга] text=[Демо заглавие (просрочено] bigText=[Демо заглавие (просрочено] actions=[]
[fri-1200] NOTIF total for org.chyavorec.app.dev: 3
device date now: Fri Dec  4 17:30:02 EET 2026
LOANS on Fri 2026-12-04 17:30: text="Демо заглавие (просрочено)" text="Срокът изтече на 01.12.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
[fri-1730] NOTIF total for org.chyavorec.app.dev: 0
device date now: Sat Dec  5 11:00:02 EET 2026
LOANS on Sat 2026-12-05 11:00: text="Демо заглавие (просрочено)" text="Срокът изтече на 02.12.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
[sat-1100] NOTIF id=15832 tag=null channel=loans title=[Наближава срок за връщане] text=[Демо заглавие (наближава срок) — до 07.12] bigText=[Демо заглавие (наближава срок) — до 07.12] actions=['Удължи']
[sat-1100] NOTIF total for org.chyavorec.app.dev: 1
device date now: Wed Dec  2 20:30:02 EET 2026
LOANS on Wed 2026-12-02 20:30: text="Демо заглавие (просрочено)" text="Срокът изтече на 29.11.2026" text="просрочена с 3 дни" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
[wed-2030-quiet-expect-none] NOTIF total for org.chyavorec.app.dev: 0
## D9. The signed-in screens in dark, and in English + dark
MY tile 'Моят профил|My profile' (dark): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Читателски номер" text="DEMO-0001" text="Категория" text="възрастен" text="Дата на регистрация" text="2 декември 2024" text="Активно" text="Последна синхронизаци
MY tile 'Моето членство|My membership' (dark): text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="2 декември 2024" text="Валидно до" text="31 декември 2026" content-desc="QR код на картата" 
MY tile 'Известия|Notifications' (dark): text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събит
MY tile 'Моят профил|My profile' (en-dark): text="DEMO DATA — development only, not real" text="Демо Читател" text="Reader number" text="DEMO-0001" text="Category" text="възрастен" text="Registration date" text="December 2, 2024" text="Active" text="Last synced: 1 minute ago" 
MY tile 'Моето членство|My membership' (en-dark): text="DEMO DATA — development only, not real" text="Демо Читател" text="Active" text="Member number" text="DEMO-0001" text="Member since" text="December 2, 2024" text="Valid until" text="December 31, 2026" content-desc="Card QR code" 
MY tile 'Известия|Notifications' (en-dark): text="Notifications are prepared on the device itself — no advertising or tracking services." text="Messages" text="Messages the centre sends to app users" text="News" text="A new post on the website" text="Events" text="Event reminders" te
SIGNOUT en dialog: checkbox [label not found]; text="Sign out?" text="Your session and all reader data stored on this device will be deleted." text="Cancel" text="Sign out" 
SIGNOUT en cancelled: „Изход“ still on the screen yes; text="MY READING" text="Books per month" text="Full history" content-desc="30 books in the last 12 months, most in October" text="By section" 
## D10. StrictMode and errors of the debug build
STRICT pids of org.chyavorec.app.dev: ['4412', '9947', '10320', '10805', '11163', '11485', '11784', '12894']; StrictMode/CloseGuard messages: 0
STACKS (one example per kind):
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-12-02 18:41 UTC
device date now: Sun Nov 29 20:32:29 UTC 2026
DV dv36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0; StrictMode lines 612
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43-dev (1) | Профил: чака | Студен старт · 8 | Първи кадър: медиана 2935 мс, последен 2047 мс | Пълно показване: медиана 4224 мс, последно 3763 мс | Топъл старт · 3 | Първи кадър: медиана 1715 мс, последен 1715 мс | Пълно показване: медиана 2268 мс
DIAG SCREEN (scrolled): text="Студен старт · 8" text="Първи кадър: медиана 2935 мс, последен 2047 мс" text="Пълно показване: медиана 4224 мс, последно 3763 мс" text="Топъл старт · 3" text="Първи кадър: медиана 1715 мс, последен 1715 мс" text="Пълно показване: медиана 2268 мс, последно 2268 мс" text="Насечени кадри по екрани" text="catalog: 74,4 % от 39 кадъра · най-бавен 3113 мс" text="CPU време на кадъра (без видеокартата): средно 429 мс, най-бавен 3338 мс" text="card/full: 8,2 % от 61 кадъра · най-бавен 1654 мс" text="CPU време на кадъра (без видеокартата): средно 532 мс, най-бавен 2075 мс" text="my: 6,9 % от 537 кадъра · най-бавен 719 мс" text="CPU време на кадъра (без видеокартата): средно 324 мс, най-бавен 119
APP W/E lines (pids ['4412', '9947', '10320', '10805', '11163', '11485', '11784', '12894']): 2780 in 139 groups
     456  W/Codec2Client: query -- param skipped: index = #.
     318  W/ColorUtils: expected specified color aspects (#:#:#:#)
     132  W/HWUI: Image decoding logging dropped!
     114  E/MediaCodec: Media Quality Service not found.
     114  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     114  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      46  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      44  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      36  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      36  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      28  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      28  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      26  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      26  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      24  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$OutlinedSecureTextField$#.invoke(SecureTextField.kt:#)
      24  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      22  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      22  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      22  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      16  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      16  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      16  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      16  W/HWUI: Unknown dataspace #
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$ui(LookaheadPassDelegate.kt:#)
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$ui(LayoutNodeLayoutDeleg
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: []
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## fbk33

```
part fbk33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 7763 64-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 4625 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~x9U05_9KuUPXyYT_iafPyA==/org.chyavorec.app-aPIFfLaPTVYISU1h0nb9CQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3069 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~8BiktrgIMAWQOXkzdKzHlA==/org.chyavorec.app.b-yIfFTkDRfp2qNA1QgXY4pA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
## B1. Round 1: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r1-1: worst 53.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 8 (5 with >= 3 ms); entry frame 53.2 + next 6.4 (from the entry: 53.2, 6.4, 6.9, 3.0); rows composed per frame max 0
M book-back@base@r1-2: worst 42.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 42.2 + next 5.0 (from the entry: 42.2, 5.0, 6.7, 4.1); rows composed per frame max 0
M book-back@base@r1-3: worst 30.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 30.7 + next 7.2 (from the entry: 30.7, 7.2, 8.0, 4.7); rows composed per frame max 0
M book-back@x@r1-1: worst 41.0 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 1 of 9 (8 with >= 3 ms); entry frame 41.0 + next 13.9 (from the entry: 41.0, 13.9, 25.8, 3.3); rows composed per frame max 0
M book-back@x@r1-2: worst 27.8 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 27.8 + next 16.8 (from the entry: 27.8, 16.8, 14.5, 4.3); rows composed per frame max 0
M book-back@x@r1-3: worst 33.7 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 9 (8 with >= 3 ms); entry frame 33.7 + next 14.6 (from the entry: 33.7, 14.6, 24.1, 5.2); rows composed per frame max 0
## B2. Round 2: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r2-1: worst 38.7 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 9 (8 with >= 3 ms); entry frame 38.7 + next 19.0 (from the entry: 38.7, 19.0, 22.2, 4.4); rows composed per frame max 0
M book-back@x@r2-2: worst 27.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (8 with >= 3 ms); entry frame 27.1 + next 15.9 (from the entry: 27.1, 15.9, 14.9, 7.6); rows composed per frame max 0
M book-back@x@r2-3: worst 34.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 34.0 + next 12.6 (from the entry: 34.0, 12.6, 13.0, 8.0); rows composed per frame max 0
M book-back@base@r2-1: worst 43.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 8 (6 with >= 3 ms); entry frame 43.9 + next 7.6 (from the entry: 43.9, 7.6, 4.2, 4.6); rows composed per frame max 0
M book-back@base@r2-2: worst 29.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (6 with >= 3 ms); entry frame 29.3 + next 10.8 (from the entry: 29.3, 10.8, 4.3, 4.5); rows composed per frame max 0
M book-back@base@r2-3: worst 40.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 40.3 + next 5.4 (from the entry: 40.3, 5.4, 8.9, 10.2); rows composed per frame max 0
## B3. Round 3: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r3-1: worst 56.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 56.3 + next 6.3 (from the entry: 56.3, 6.3, 3.0, 2.5); rows composed per frame max 0
M book-back@base@r3-2: worst 50.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (7 with >= 3 ms); entry frame 50.2 + next 6.7 (from the entry: 50.2, 6.7, 4.1, 5.3); rows composed per frame max 0
M book-back@base@r3-3: worst 46.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 46.4 + next 7.6 (from the entry: 46.4, 7.6, 8.7, 6.5); rows composed per frame max 0
M book-back@x@r3-1: worst 42.6 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 42.6 + next 18.1 (from the entry: 42.6, 18.1, 14.6, 6.3); rows composed per frame max 0
M book-back@x@r3-2: worst 39.7 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 1 of 9 (7 with >= 3 ms); entry frame 39.7 + next 27.7 (from the entry: 39.7, 27.7, 18.0, 7.1); rows composed per frame max 0
M book-back@x@r3-3: worst 17.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 17.3 + next 13.0 (from the entry: 17.3, 13.0, 11.3, 3.9); rows composed per frame max 0
## B4. Round 4: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r4-1: worst 25.6 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 9 (6 with >= 3 ms); entry frame 22.4 + next 25.6 (from the entry: 22.4, 25.6, 13.1, 4.3); rows composed per frame max 0
M book-back@x@r4-2: worst 35.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 21.0 + next 35.4 (from the entry: 21.0, 35.4, 12.4, 13.6); rows composed per frame max 0
M book-back@x@r4-3: worst 34.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 9 (8 with >= 3 ms); entry frame 34.4 + next 11.4 (from the entry: 34.4, 11.4, 19.0, 4.6); rows composed per frame max 0
M book-back@base@r4-1: worst 29.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 29.3 + next 5.2 (from the entry: 29.3, 5.2, 9.0, 3.3); rows composed per frame max 0
M book-back@base@r4-2: worst 40.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 40.9 + next 6.0 (from the entry: 40.9, 6.0, 3.7, 7.3); rows composed per frame max 0
M book-back@base@r4-3: worst 44.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 44.2 + next 6.7 (from the entry: 44.2, 6.7, 3.3, 10.9); rows composed per frame max 0
## B5. Round 5: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r5-1: worst 34.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 8 (6 with >= 3 ms); entry frame 34.1 + next 5.3 (from the entry: 34.1, 5.3, 5.9, 7.2); rows composed per frame max 0
M book-back@base@r5-2: worst 73.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 73.8 + next 5.5 (from the entry: 73.8, 5.5, 4.5, 6.9); rows composed per frame max 0
M book-back@base@r5-3: worst 38.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 38.6 + next 7.0 (from the entry: 38.6, 7.0, 6.6, 4.2); rows composed per frame max 0
M book-back@x@r5-1: worst 30.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (8 with >= 3 ms); entry frame 30.9 + next 15.1 (from the entry: 30.9, 15.1, 15.2, 6.8); rows composed per frame max 0
M book-back@x@r5-2: worst 45.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 45.7 + next 10.7 (from the entry: 45.7, 10.7, 11.1, 4.6); rows composed per frame max 0
M book-back@x@r5-3: worst 20.3 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 18.8 + next 20.3 (from the entry: 18.8, 20.3, 19.2, 3.7); rows composed per frame max 0
## BV. Visual: open a book and Back, screen recording at 8 frames/s
REC open-base (emu): marker 1546 ms after the recording start; 60 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC back-base (emu): marker 1558 ms after the recording start; 60 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
VIS base: back on the list yes; text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" 
REC open-x (emu): marker 1550 ms after the recording start; 60 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC back-x (emu): marker 1563 ms after the recording start; 60 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
VIS x: back on the list yes; text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" 
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | rows composed in the worst frame (median) | CPU of all frames, median
---|---|---|---|---|---|---|---|---|---
book-back | base | 15 | 42.2 / 43.6 / 73.8 | 42.2 | 6.4 | 15 | 13 | 0 | 78
book-back | x | 15 | 34.0 / 32.9 / 45.7 | 33.7 | 15.9 | 15 | 10 | 0 | 94
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 28
contact sheets: 17 in sheets/
contact sheets: 17 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4934', '7985', '8539', '8911', '10145', '10610', '11726', '12406']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 43
   skipped-frames events=43 max=148 total=2656
== Davey: 77
   davey events=77 max=3229ms median=1016ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## fn33

```
part fn33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3499 ms
## F1. Crawl: every tappable target on Начало, Моето (guest) and Още — where it leads, then back to the tab
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|СЪБИТИЕ|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 477 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 478 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'СЪБИТИЕ' @ 631 1103 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home/1 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home page 3: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home page 4: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL my page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL my/0 'Лента за търсене' @ 540 477 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Сканирай баркод' @ 966 478 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Сканирай' @ 166 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 415 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 664 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Контакти' @ 913 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL more page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL more/0 'Лента за търсене' @ 540 477 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Сканирай баркод' @ 966 478 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Сканирай' @ 166 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Читателска карта' @ 415 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Искам да прочета' @ 664 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 913 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 1: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL more page 2: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL total: 25 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search through the test IME, clear, no results, filter, every sort order, shelf
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAT all: 2446 results
IME now: org.pc.helper/.Ime
CAT search 'вазов':  results; rows: 
CAT after the clear button: 2446 results (all: 2446)
CAT search 'щъркел':  results; text="щъркел" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" 
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## C1. Catalogue: search, filter 'Само налични', sort, shelf view
search '12': 108 results
FILTERS sheet: content-desc="Манипулатор за преместване с плъзгане" text="Филтри" text="Без филтри" text="Само налични" text="Вид документ" text="книга" text="видеодокумент" text="картографско издание" text="друго" text="електронен документ" text="графично издание" text="аудиодокумент" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. П
FILTER 'Само налични': 108 → 98 results; chips: 
SORT options: text="Най-подходящи  ✓" text="Заглавие (А–Я)" text="Автор (А–Я)" text="Година (нови първо)" text="Година (стари първо)" text="Нови постъпления" 
after sort by year: text="12" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="12 -те вятъра" text="98 резултата  ·  данни от InvLib към 09.11.2026" text="Дъхът на любовта" 
GFX shelf-scroll frames=   75  janky=75 (100.00%)  p50=150ms p90=250ms p95=300ms p99=300ms  slowUI=25 slowDraw=75 highInput=0
SORT options found: Заглавие (А–Я)|Автор (А–Я)|Година (нови първо)  ✓|Година (стари първо)|Нови постъпления|
SORT 'Заглавие (А–Я)': 98 results; top rows: 12 -те вятъра|Белият дома|Белият здрача|
SORT 'Автор (А–Я)': 98 results; top rows: Гласът на детството|Дъхът на любовта|Гласът на мечтите — том 1|
SORT 'Година (нови първо)  ✓': 98 results; top rows: Дъхът на любовта|Огънят на здрача|Сянката на горите — том 1|
SORT 'Година (стари първо)': 98 results; top rows: Белият дома|Златният дома|Златният реката|
SORT 'Нови постъпления': 98 results; top rows: Огънят на здрача|Дъхът на любовта|Сянката на горите — том 1|
FILTERS (state after the checks above): Само налични=true;книга=false;видеодокумент=false;картографско издание=false;друго=false;електронен документ=false;графично издание=false;аудиодокумент=false;продължаващо издание=false;патент/стандарт=false;нотно издание=false;Общ отдел=false;Философия. Психология=false;Религия=false;Обществени науки=false;Природни науки=false;Приложни науки. Техника=false;Изкуство. Спорт=false;Език. Литература=fa; content-desc="Манипулатор за преместване с плъзгане" text="Филтри" text="Без филтри" text="Само налични" text="Вид документ" text="книга" text="видеодокумент" text="картографско издание" text="друго" text="електронен документ" text="графично издание" text="аудиодокумент" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. Психология" text="Религия" text="Обществени науки" text="Природни науки" text="Приложни науки. Техник
CAT after clearing the filters: 98 results; text="12" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="12 -те вятъра" 
CAT query cleared: 2122 results (all at the start: 2446)
## F3. Book page and „Искам да прочета“: add, the list, open from the list, remove, undo, remove → empty list
BOOK: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" text="български" text="Вид" text="книга" text="Раздел" text="Език. Литература (УДК 8)" text="Сигнатура" text="ЦБ/820(73)/Г 23" text="Инвентарен номер" 
WANT before: [checked=false selected=false bounds=[426]
WANT after the tap: [checked=true selected=false bounds=[426,]; text="Добавена в „Искам да прочета“" 
WANT list: has the book yes; text="Наличност към 09.11.2026" text="Плъзни книга настрани, за да я премахнеш." text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия" content-desc="Назад" text="Искам да прочета" content-desc="Изчисти списъка" 
WANT → book: back arrow yes; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" 
WANT removed: [checked=false selected=false bounds=[426]; undo offered: yes
WANT after undo: [checked=true selected=false bounds=[426,]
WANT list after the removal: book gone; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## F4. Gallery: each album on the first screen — grid (are all cells drawn?), the viewer's count against the album's, paging
GALLERY albums on the first screen: text="30 снимки" text="4 снимки" text="6 снимки" text="7 снимки" text="6 снимки" text="6 снимки" 
ALBUM 1 (30 photos on the cover): 'text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" '; visible cells 9; cells checked 9, flat (std < 4, nothing drawn?) 0 ; std min 46.7 median 66.2
VIEWER album 1: text="1 / 9" — the album cover says 30, the viewer has 9 (DIFFERENT: photos hidden as missing?); middle of the screen: std 84.3 mean 82
VIEWER album 1 #2: text="2 / 9  ·  Сградата на читалището в Яворец"; middle of the screen: std 79.7 mean 72
VIEWER album 1 #3: text="3 / 9  ·  Фолклорен състав при читалището"; middle of the screen: std 86.2 mean 61
VIEWER album 1 #4: text="4 / 9  ·  Хорът на сцена"; middle of the screen: std 94.5 mean 82
VIEWER album 1 #5: text="5 / 9  ·  70-те години"; middle of the screen: std 79.8 mean 71
VIEWER album 1 #6: text="6 / 9  ·  Сценичен ансамбъл Яворски хлапета"; middle of the screen: std 67.5 mean 56
ALBUM 2 (4 photos on the cover): 'content-desc="Снимка 1" content-desc="Станчо Кържин — ръководител" '; visible cells 4; cells checked 4, flat (std < 4, nothing drawn?) 0 ; std min 46.3 median 57.3
VIEWER album 2: text="1 / 4" — the album cover says 4, the viewer has 4 ; middle of the screen: std 74.8 mean 85
VIEWER album 2 #2: text="2 / 4  ·  Станчо Кържин — ръководител"; middle of the screen: std 88.6 mean 139
VIEWER album 2 #3: text="3 / 4  ·  Концертно изпълнение"; middle of the screen: std 67.1 mean 75
VIEWER album 2 #4: text="4 / 4  ·  Фестивал"; middle of the screen: std 84.6 mean 121
VIEWER album 2 #5: text="4 / 4  ·  Фестивал"; middle of the screen: std 84.6 mean 121
VIEWER album 2 #6: text="4 / 4  ·  Фестивал"; middle of the screen: std 84.6 mean 121
ALBUM 3 (6 photos on the cover): 'content-desc="Снимка 1" content-desc="Клуб народни танци — групова снимка" '; visible cells 4; cells checked 4, flat (std < 4, nothing drawn?) 0 ; std min 55.2 median 62.3
VIEWER album 3: text="1 / 4" — the album cover says 6, the viewer has 4 (DIFFERENT: photos hidden as missing?); middle of the screen: std 69.3 mean 66
ALBUM 4 (7 photos on the cover): 'content-desc="Снимка 1" content-desc="Сценичен ансамбъл Яворски хлапета" '; visible cells 7; cells checked 7, flat (std < 4, nothing drawn?) 0 ; std min 51.4 median 73.0
VIEWER album 4: text="1 / 7" — the album cover says 7, the viewer has 7 ; middle of the screen: std 73.5 mean 57
ALBUM 5 (6 photos on the cover): 'content-desc="Снимка 1" content-desc="Витата стена с. Яворец" '; visible cells 6; cells checked 6, flat (std < 4, nothing drawn?) 0 ; std min 26.1 median 40.4
VIEWER album 5: text="1 / 6" — the album cover says 6, the viewer has 6 ; middle of the screen: std 80.8 mean 84
ALBUM 6 (6 photos on the cover): 'content-desc="Снимка 1" content-desc="Скален феномен Момичките" '; visible cells 6; cells checked 6, flat (std < 4, nothing drawn?) 0 ; std min 31.5 median 41.7
VIEWER album 6: text="1 / 6" — the album cover says 6, the viewer has 6 ; middle of the screen: std 50.0 mean 118
## F5. Settings through the UI: theme, text size, language, switches, notifications
THEME options: text="Тема" text="Както системата" text="Светла" text="Тъмна" text="Затвори" 
THEME '=Светла|=Light': mean brightness of the settings screen 241 (light ≈ 200+, dark < 80)
THEME '=Тъмна|=Dark': mean brightness of the settings screen 34 (light ≈ 200+, dark < 80)
THEME '=Както системата|=System default': mean brightness of the settings screen 241 (light ≈ 200+, dark < 80)
TEXT SIZE now: text="Голям" 
TEXT SIZE now: text="Стандартен" 
APP language chosen in Settings: English; get-app-locales: [en]; pid 6039
LANGUAGE English from the UI: tabs text="More" text="Home" text="Catalogue" text="My library" text="News" text="More" 
APP language chosen in Settings: Български; get-app-locales: [bg]; pid 6039
LANGUAGE Български from the UI: tabs text="Още" text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
SETTING 'Черно (OLED)': checked=false → tap → checked=true → tap → checked=false OK; in front app
SETTING 'Цветове от тапета': checked=false → tap → checked=true → tap → checked=false OK; in front app
SETTING 'Сезонни украси': checked=true → tap → checked=false → tap → checked=true OK; in front app
SETTING 'Корици от интернет': checked=true → tap → checked=false → tap → checked=true OK; in front app
SETTING 'Корици само по Wi-Fi': checked=false → tap → checked=true → tap → checked=false OK; in front app
SETTING 'Разклащане за': checked=true → tap → checked=false → tap → checked=true OK; in front app
NOTIF screen: text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събития" text="Напомняния за събития" text="Срокове за връщане" text="Наближаващ или изтекъл срок на заета книга" text="Отново на рафта" text="Книги от „Искам да прочета“, които отново са на рафта" text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Напомняне „Утре“" 
NOTIF switches: Съобщения=true;Новини=true;Събития=true;Срокове за връщане=true;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;
NOTIF after a tap on the first 4: Съобщения=false;Новини=false;Събития=false;Срокове за връщане=false;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;; in front app
NOTIF after a restart: Съобщения=false;Новини=false;Събития=false;Срокове за връщане=false;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;; kept: yes
NOTIF restored: same as at the start: yes
NOTIF below: Съобщения=true;Новини=true;Събития=true;Срокове за връщане=true;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;; text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събития" text="Напомняния за събития" text="Срокове за връщане" text="Наближаващ или изтекъл срок на заета книга" text="Отново на рафта" text="Книги от „Искам да прочета“, които отново са на рафта" text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Напомняне 
## F6. Documents / PDF, contacts actions
## DOC. Documents: the list and opening a PDF
DOCUMENTS: text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, който членовете на ръководните органи на читалището подават, за да обявят дали имат частни интереси, които могат да повлияят на тяхната безпристрастност при вземане на решения. Тя е аналог на деклараци
PDF doc1 +7214 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +10177 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +12933 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +15730 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +18501 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 final +26879 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; content-desc="&#13;&#10;" content-desc="&#13;&#10;" content-desc="&#13;&#10;" text="Декларация за частни интереси.pdf" content-desc="Find" content-desc="Add to Drive" 
PDF doc1 FILE NAME shown: text="Декларация за частни интереси.pdf"; browser URL: text="Декларация за частни интереси.pdf"
PDF doc1 logcat (toast/download): 11-29 18:56:47.423   489  2252 I ActivityTaskManager: START u0 {act=android.intent.action.VIEW dat=content://org.chyavorec.app.files/... typ=application/pdf flg=0x10000001 cmp=com.google.android.apps. 11-29 18:56:47.497   489   524 I ActivityManager: Start proc 20810:com.google.android.apps.docs/u0a121 for next-top-activity {com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActiv 11-29 18:56:49.299   489   524 I ActivityManager: Start proc 20898:com.google.android.apps.docs:com.google.android.apps.viewer.pdflib.PdfDocumentService/u0ai9000 for service {com.google.android.apps.d 11-29 18:56:49.302 20898 20898 I DocumentService: Using CollectorTypeCC GC. 
CONTACTS fn: ROWS: 0 matches in 0 row(s) (tops []); ROWS: 0 matches in 0 row(s) (tops []) 
## F9. Crashes and ANRs of the whole part
FN fn33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 1973 мс, последен 2269 мс | Пълно показване: медиана 2078 мс, последно 2479 мс | Топъл старт · 1 | Първи кадър: медиана 515 мс, последен 515 мс | Насечени кадри по екрани | notif
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 1973 мс, последен 2269 мс" text="Пълно показване: медиана 2078 мс, последно 2479 мс" text="Топъл старт · 1" text="Първи кадър: медиана 515 мс, последен 515 мс" text="Насечени кадри по екрани" text="notifications: 16,0 % от 119 кадъра · най-бавен 187 мс" text="CPU време на кадъра (без видеокартата): средно 126 мс, най-бавен 380 мс" text="more: 10,4 % от 405 кадъра · най-бавен 304 мс" text="CPU време на кадъра (без видеокартата): средно 175 мс, най-бавен 588 мс" text="book: 7,3 % от 109 кадъра · най-бавен 325 мс" text="CPU време на кадъра (без видеокартата): средно 184 мс, най-бавен 516 мс" text="catalog: 4,9 % от 839 кадър
APP W/E lines (pids ['6039', '20269']): 84 in 11 groups
      27  E/OpenGLRenderer: Unable to match the desired swap behavior.
      21  W/Parcel: Expecting binder but got null!
      13  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       2  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       2  W/Gralloc4: allocator #.x is not supported
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#ef#f#-c#d#-#c#-a#f-baa#, generation=#)
       1  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       1  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.k()(r#-map-id-aca#eab#aedba#ac#b
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6039', '20269']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 12
   skipped-frames events=12 max=88 total=561
== Davey: 15
   davey events=15 max=2256ms median=1208ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## fn36x

```
part fn36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5290 ms
## F1. Crawl: every tappable target on Начало, Моето (guest) and Още — where it leads, then back to the tab
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 477 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 478 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай' @ 166 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Читателска карта' @ 415 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Искам да прочета' @ 664 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home page 2: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home page 3: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL home page 4: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL my page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL my/0 'Лента за търсене' @ 540 477 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Сканирай баркод' @ 966 478 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Сканирай' @ 166 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 415 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 664 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Контакти' @ 913 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL more page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL more/0 'Лента за търсене' @ 540 477 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Сканирай баркод' @ 966 478 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'БИБЛИОТЕКА' @ 449 1103 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Сканирай' @ 166 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Читателска карта' @ 415 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Искам да прочета' @ 664 1725 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 913 1704 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Всички' @ 970 2031 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 1: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL more page 2: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Сканирай|Читателска карта|Искам да прочета|Контакти|Всички|
CRAWL total: 24 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search through the test IME, clear, no results, filter, every sort order, shelf
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAT all: 2446 results
IME now: org.pc.helper/.Ime
CAT search 'вазов':  results; rows: 
CAT after the clear button: 2446 results (all: 2446)
CAT search 'щъркел':  results; text="щъркел" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" 
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## C1. Catalogue: search, filter 'Само налични', sort, shelf view
search '12': 108 results
FILTERS sheet: content-desc="Манипулатор за преместване с плъзгане" text="Филтри" text="Без филтри" text="Само налични" text="Вид документ" text="книга" text="видеодокумент" text="картографско издание" text="друго" text="електронен документ" text="графично издание" text="аудиодокумент" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. П
FILTER 'Само налични': 108 → 98 results; chips: 
SORT options: 
after sort by year: text="12" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="12 -те вятъра" text="98 резултата  ·  данни от InvLib към 09.11.2026" text="Дъхът на любовта" 
GFX shelf-scroll frames=   48  janky=48 (100.00%)  p50=400ms p90=600ms p95=600ms p99=650ms  slowUI=22 slowDraw=48 highInput=0
SORT options found: Заглавие (А–Я)|Автор (А–Я)|Година (нови първо)  ✓|Година (стари първо)|Нови постъпления|
SORT 'Заглавие (А–Я)': 98 results; top rows: 12 -те вятъра|Белият дома|Белият здрача|
SORT 'Автор (А–Я)': 98 results; top rows: Гласът на детството|Дъхът на любовта|Гласът на мечтите — том 1|
SORT 'Година (нови първо)  ✓': 98 results; top rows: Дъхът на любовта|Огънят на здрача|Сянката на горите — том 1|
SORT 'Година (стари първо)': 98 results; top rows: Белият дома|Златният дома|Златният реката|
SORT 'Нови постъпления': 98 results; top rows: Огънят на здрача|Дъхът на любовта|Сянката на горите — том 1|
FILTERS (state after the checks above): ; 
CAT after clearing the filters: 98 results; text="12" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="12 -те вятъра" 
CAT query cleared: 2122 results (all at the start: 2446)
## F3. Book page and „Искам да прочета“: add, the list, open from the list, remove, undo, remove → empty list
BOOK: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" text="български" text="Вид" text="книга" text="Раздел" text="Език. Литература (УДК 8)" text="Сигнатура" text="ЦБ/820(73)/Г 23" text="Инвентарен номер" 
WANT before: [checked=false selected=false bounds=[426]
WANT after the tap: [checked=true selected=false bounds=[426,]; text="Добавена в „Искам да прочета“" 
WANT list: has the book yes; text="Наличност към 09.11.2026" text="Плъзни книга настрани, за да я премахнеш." text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия" content-desc="Назад" text="Искам да прочета" content-desc="Изчисти списъка" 
WANT → book: back arrow yes; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" 
WANT removed: [checked=false selected=false bounds=[426]; undo offered: yes
WANT after undo: [checked=true selected=false bounds=[426,]
WANT list after the removal: book gone; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## F4. Gallery: each album on the first screen — grid (are all cells drawn?), the viewer's count against the album's, paging
GALLERY albums on the first screen: text="30 снимки" text="4 снимки" text="6 снимки" text="7 снимки" text="6 снимки" text="6 снимки" 
ALBUM 1 (30 photos on the cover): 'text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" '; visible cells 9; cells checked 9, flat (std < 4, nothing drawn?) 0 ; std min 46.3 median 65.9
VIEWER album 1: text="1 / 9" — the album cover says 30, the viewer has 9 (DIFFERENT: photos hidden as missing?); middle of the screen: std 84.3 mean 82
VIEWER album 1 #2: text="2 / 9  ·  Сградата на читалището в Яворец"; middle of the screen: std 79.7 mean 72
VIEWER album 1 #3: text="3 / 9  ·  Фолклорен състав при читалището"; middle of the screen: std 86.2 mean 61
VIEWER album 1 #4: text="4 / 9  ·  Хорът на сцена"; middle of the screen: std 94.5 mean 82
VIEWER album 1 #5: text="5 / 9  ·  70-те години"; middle of the screen: std 79.8 mean 71
VIEWER album 1 #6: text="6 / 9  ·  Сценичен ансамбъл Яворски хлапета"; middle of the screen: std 67.5 mean 56
ALBUM 2 (4 photos on the cover): 'content-desc="Снимка 1" content-desc="Станчо Кържин — ръководител" '; visible cells 4; cells checked 4, flat (std < 4, nothing drawn?) 0 ; std min 45.9 median 57.0
VIEWER album 2: text="1 / 4" — the album cover says 4, the viewer has 4 ; middle of the screen: std 74.8 mean 85
VIEWER album 2 #2: text="2 / 4  ·  Станчо Кържин — ръководител"; middle of the screen: std 88.6 mean 139
VIEWER album 2 #3: text="3 / 4  ·  Концертно изпълнение"; middle of the screen: std 67.0 mean 75
VIEWER album 2 #4: text="4 / 4  ·  Фестивал"; middle of the screen: std 84.5 mean 121
VIEWER album 2 #5: text="4 / 4  ·  Фестивал"; middle of the screen: std 84.5 mean 121
VIEWER album 2 #6: text="4 / 4  ·  Фестивал"; middle of the screen: std 84.5 mean 121
ALBUM 3 (6 photos on the cover): 'content-desc="Снимка 1" content-desc="Клуб народни танци — групова снимка" '; visible cells 4; cells checked 4, flat (std < 4, nothing drawn?) 0 ; std min 55.3 median 62.0
VIEWER album 3: text="1 / 4" — the album cover says 6, the viewer has 4 (DIFFERENT: photos hidden as missing?); middle of the screen: std 69.0 mean 66
ALBUM 4 (7 photos on the cover): 'content-desc="Снимка 1" content-desc="Сценичен ансамбъл Яворски хлапета" '; visible cells 7; cells checked 7, flat (std < 4, nothing drawn?) 0 ; std min 51.1 median 73.0
VIEWER album 4: text="1 / 7" — the album cover says 7, the viewer has 7 ; middle of the screen: std 73.5 mean 57
ALBUM 5 (6 photos on the cover): 'content-desc="Снимка 1" content-desc="Витата стена с. Яворец" '; visible cells 6; cells checked 6, flat (std < 4, nothing drawn?) 0 ; std min 25.7 median 40.1
VIEWER album 5: text="1 / 6" — the album cover says 6, the viewer has 6 ; middle of the screen: std 80.8 mean 84
ALBUM 6 (6 photos on the cover): 'content-desc="Снимка 1" content-desc="Скален феномен Момичките" '; visible cells 6; cells checked 6, flat (std < 4, nothing drawn?) 0 ; std min 31.3 median 41.1
VIEWER album 6: text="1 / 6" — the album cover says 6, the viewer has 6 ; middle of the screen: std 49.9 mean 118
## F5. Settings through the UI: theme, text size, language, switches, notifications
THEME options: text="Тема" text="Както системата" text="Светла" text="Тъмна" text="Затвори" 
THEME '=Светла|=Light': mean brightness of the settings screen 241 (light ≈ 200+, dark < 80)
THEME '=Тъмна|=Dark': mean brightness of the settings screen 34 (light ≈ 200+, dark < 80)
THEME '=Както системата|=System default': mean brightness of the settings screen 241 (light ≈ 200+, dark < 80)
TEXT SIZE now: text="Голям" 
TEXT SIZE now: text="Стандартен" 
APP language chosen in Settings: English; get-app-locales: [en]; pid 3902
LANGUAGE English from the UI: tabs text="More" text="Home" text="Catalogue" text="My library" text="News" text="More" 
APP language chosen in Settings: Български; get-app-locales: [bg]; pid 3902
LANGUAGE Български from the UI: tabs text="Още" text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
SETTING 'Черно (OLED)': checked=false → tap → checked=true → tap → checked=false OK; in front app
SETTING 'Цветове от тапета': checked=false → tap → checked=true → tap → checked=false OK; in front app
SETTING 'Сезонни украси': checked=true → tap → checked=false → tap → checked=true OK; in front app
SETTING 'Корици от интернет': checked=true → tap → checked=false → tap → checked=true OK; in front app
SETTING 'Корици само по Wi-Fi': checked=false → tap → checked=true → tap → checked=false OK; in front app
SETTING 'Разклащане за': checked=true → tap → checked=false → tap → checked=true OK; in front app
NOTIF screen: text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събития" text="Напомняния за събития" text="Срокове за връщане" text="Наближаващ или изтекъл срок на заета книга" text="Отново на рафта" text="Книги от „Искам да прочета“, които отново са на рафта" text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Напомняне „Утре“" 
NOTIF switches: Съобщения=true;Новини=true;Събития=true;Срокове за връщане=true;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;
NOTIF after a tap on the first 4: Съобщения=false;Новини=false;Събития=false;Срокове за връщане=false;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;; in front app
NOTIF after a restart: Съобщения=false;Новини=false;Събития=false;Срокове за връщане=false;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;; kept: yes
NOTIF restored: same as at the start: yes
NOTIF below: Съобщения=true;Новини=true;Събития=true;Срокове за връщане=true;Отново на рафта=true;Седмичен преглед=false;Напомняне „Утре“=false;; text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събития" text="Напомняния за събития" text="Срокове за връщане" text="Наближаващ или изтекъл срок на заета книга" text="Отново на рафта" text="Книги от „Искам да прочета“, които отново са на рафта" text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Напомняне 
## F6. Documents / PDF, contacts actions
## DOC. Documents: the list and opening a PDF
DOCUMENTS: text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, който членовете на ръководните органи на читалището подават, за да обявят дали имат частни интереси, които могат да повлияят на тяхната безпристрастност при вземане на решения. Тя е аналог на деклараци
PDF doc1 +6816 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +10780 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +13876 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +17018 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +20068 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 final +28607 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; content-desc="page 1" content-desc="page 2" content-desc="page 3" content-desc="Back" text="Декларация за частни интереси.pdf" content-desc="Find" 
PDF doc1 FILE NAME shown: text="Декларация за частни интереси.pdf"; browser URL: text="Декларация за частни интереси.pdf"
PDF doc1 logcat (toast/download): 11-29 18:59:04.259   638   658 I ActivityTaskManager: START u0 {act=android.intent.action.VIEW dat=content://org.chyavorec.app.files/... typ=application/pdf flg=0x10000001 xflg=0x4 cmp=com.google.andr 11-29 18:59:04.350   638   675 I ActivityManager: Start proc 17977:com.google.android.apps.docs/u0a172 for next-top-activity {com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActiv 11-29 18:59:04.356  1008  1056 V WindowManagerShell: Transition requested (#18): android.os.BinderProxy@c10b3bf TransitionRequestInfo { type = OPEN, triggerTask = TaskInfo{userId=0 taskId=10 effective 11-29 18:59:05.011   638   663 V WindowManager: Sent Transition (#18) createdAt=11-29 18:59:04.223 via request=TransitionRequestInfo { type = OPEN, triggerTask = TaskInfo{userId=0 taskId=10 effectiveU 
CONTACTS fn: ROWS: 0 matches in 0 row(s) (tops []); ROWS: 0 matches in 0 row(s) (tops []) 
## F9. Crashes and ANRs of the whole part
FN fn36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 2
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 3006 мс, последен 2507 мс | Пълно показване: медиана 3608 мс, последно 3710 мс | Топъл старт · 1 | Първи кадър: медиана 937 мс, последен 937 мс | Насечени кадри по екрани | notif
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 3006 мс, последен 2507 мс" text="Пълно показване: медиана 3608 мс, последно 3710 мс" text="Топъл старт · 1" text="Първи кадър: медиана 937 мс, последен 937 мс" text="Насечени кадри по екрани" text="notifications: 8,5 % от 82 кадъра · най-бавен 300 мс" text="CPU време на кадъра (без видеокартата): средно 242 мс, най-бавен 507 мс" text="catalog: 7,8 % от 694 кадъра · най-бавен 1647 мс" text="CPU време на кадъра (без видеокартата): средно 367 мс, най-бавен 2072 мс" text="settings: 7,2 % от 388 кадъра · най-бавен 1074 мс" text="CPU време на кадъра (без видеокартата): средно 455 мс, най-бавен 2235 мс" text="more: 4,4 % от 319 
APP W/E lines (pids ['3902', '17413']): 1043 in 56 groups
     352  W/Codec2Client: query -- param skipped: index = #.
     257  W/ColorUtils: expected specified color aspects (#:#:#:#)
      91  W/HWUI: Image decoding logging dropped!
      88  E/MediaCodec: Media Quality Service not found.
      88  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      88  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       9  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       4  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@bdfa#a#
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       2  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@e#da
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@#b#b#d
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#ef-#-#e#-bdab-#fbc#af#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object n#.s(java.lang.Object)
       1  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       1  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       1  E/FrameTracker: force finish cuj, time out: J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@#a#a#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wg@c#f#aa
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3902', '17413']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 85
   skipped-frames events=85 max=99 total=3721
== Davey: 197
   davey events=197 max=2803ms median=969ms
== NativeLink: 2
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

## fty33

```
part fty33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 4371 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~K_96m-PVB3_xKhZCXHlcYg==/org.chyavorec.app-uFGD3bhCYWso0iebuUSzGw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 2657 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~mSgqCOLVnKuDAuRbKvgIfQ==/org.chyavorec.app.b-sLwBu_FkSGCFqdqN_3S1vg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms), × (clear), sort by year / relevance, „Покажи още“, a fling, a slow drag
M type@base@r1-1: worst 20.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 32 (7 with >= 3 ms); entry frame 13.8 + next 0.6 (from the entry: 13.8, 0.6, 1.3, 3.5); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 22.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 22.4 + next 0.2 (from the entry: 22.4, 0.2, 0.3, 0.3); rows composed per frame max 0
M type@base@r1-2: worst 27.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 28 (7 with >= 3 ms); entry frame 10.1 + next 0.2 (from the entry: 10.1, 0.2, 0.4, 5.6); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 21.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 21.4 + next 1.0 (from the entry: 21.4, 1.0, 0.8, 1.3); rows composed per frame max 0
M type@base@r1-3: worst 28.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 29 (8 with >= 3 ms); entry frame 10.8 + next 0.2 (from the entry: 10.8, 0.2, 0.3, 3.0); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 26.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 16 (2 with >= 3 ms); entry frame 26.8 + next 1.0 (from the entry: 26.8, 1.0, 1.0, 1.1); rows composed per frame max 0
M sort-open@base@r1: worst 7.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M sort-year@base@r1: worst 40.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (2 with >= 3 ms); entry frame 40.4 + next 0.3 (from the entry: 40.4, 0.3, 1.2, 0.6); rows composed per frame max 0
M sort-open@base@r1-2: worst 6.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 53 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M sort-rel@base@r1: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 10.3 + next 0.2 (from the entry: 10.3, 0.2, 0.4, 0.3); rows composed per frame max 0
  load-more button at [540 1896] after 11 swipes (base)
M loadmore@base@r1: worst 3.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
  after load more: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" 
M fling@base@r1: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 91 (14 with >= 3 ms); entry frame 14.0 + next 2.1 (from the entry: 14.0, 2.1, 6.2, 0.4); rows composed per frame max 0
M drag@base@r1: worst 9.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 9.4 + next 3.6 (from the entry: 9.4, 3.6, 0.8, 1.6); rows composed per frame max 0
M type@x@r1-1: worst 19.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 39 (11 with >= 3 ms); entry frame 9.7 + next 0.4 (from the entry: 9.7, 0.4, 0.3, 5.6); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 27.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (1 with >= 3 ms); entry frame 27.8 + next 0.6 (from the entry: 27.8, 0.6, 0.3, 0.3); rows composed per frame max 0
M type@x@r1-2: worst 31.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 35 (10 with >= 3 ms); entry frame 16.0 + next 0.4 (from the entry: 16.0, 0.4, 0.3, 7.8); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 21.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 21.8 + next 1.6 (from the entry: 21.8, 1.6, 1.0, 2.8); rows composed per frame max 0
M type@x@r1-3: worst 29.2 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 35 (9 with >= 3 ms); entry frame 10.3 + next 0.9 (from the entry: 10.3, 0.9, 1.1, 6.4); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 21.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 21.9 + next 0.6 (from the entry: 21.9, 0.6, 0.3, 0.3); rows composed per frame max 0
M sort-open@x@r1: worst 8.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 13 (2 with >= 3 ms); entry frame 8.2 + next 1.5 (from the entry: 8.2, 1.5, 3.7, 0.3); rows composed per frame max 0
M sort-year@x@r1: worst 26.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 18 (3 with >= 3 ms); entry frame 26.8 + next 0.4 (from the entry: 26.8, 0.4, 0.9, 0.3); rows composed per frame max 0
M sort-open@x@r1-2: worst 7.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 62 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M sort-rel@x@r1: worst 14.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 14.3 + next 0.4 (from the entry: 14.3, 0.4, 0.4, 2.8); rows composed per frame max 0
  load-more button at [540 1896] after 11 swipes (x)
M loadmore@x@r1: worst 4.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
  after load more: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" 
M fling@x@r1: worst 35.8 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 92 (14 with >= 3 ms); entry frame 24.3 + next 35.8 (from the entry: 24.3, 35.8, 0.5, 1.7); rows composed per frame max 0
M drag@x@r1: worst 21.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 21.0 + next 8.1 (from the entry: 21.0, 8.1, 0.9, 1.7); rows composed per frame max 0
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms), × (clear), sort by year / relevance, „Покажи още“, a fling, a slow drag
M type@x@r2-1: worst 27.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 39 (11 with >= 3 ms); entry frame 27.5 + next 0.4 (from the entry: 27.5, 0.4, 0.4, 7.2); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 33.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (1 with >= 3 ms); entry frame 33.9 + next 0.3 (from the entry: 33.9, 0.3, 0.3, 0.3); rows composed per frame max 0
M type@x@r2-2: worst 29.8 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 35 (5 with >= 3 ms); entry frame 25.9 + next 0.3 (from the entry: 25.9, 0.3, 0.3, 4.1); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 12.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 12.3 + next 1.2 (from the entry: 12.3, 1.2, 0.7, 0.9); rows composed per frame max 0
M type@x@r2-3: worst 25.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 34 (7 with >= 3 ms); entry frame 25.1 + next 0.4 (from the entry: 25.1, 0.4, 0.8, 2.9); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 20.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 20.7 + next 1.1 (from the entry: 20.7, 1.1, 2.2, 0.7); rows composed per frame max 0
M sort-open@x@r2: worst 8.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 41 (1 with >= 3 ms); entry frame 8.3 + next 1.3 (from the entry: 8.3, 1.3, 1.9, 0.5); rows composed per frame max 0
M sort-year@x@r2: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (2 with >= 3 ms); entry frame 12.7 + next 0.3 (from the entry: 12.7, 0.3, 0.7, 0.4); rows composed per frame max 0
M sort-open@x@r2-2: worst 21.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 61 (1 with >= 3 ms); entry frame 21.3 + next 1.3 (from the entry: 21.3, 1.3, 1.7, 0.4); rows composed per frame max 0
M sort-rel@x@r2: worst 25.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 20 (2 with >= 3 ms); entry frame 25.6 + next 0.4 (from the entry: 25.6, 0.4, 0.4, 0.3); rows composed per frame max 0
  load-more button at [540 1896] after 10 swipes (x)
M loadmore@x@r2: worst 5.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
  after load more: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" 
M fling@x@r2: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 95 (13 with >= 3 ms); entry frame 11.4 + next 1.6 (from the entry: 11.4, 1.6, 11.2, 0.4); rows composed per frame max 0
M drag@x@r2: worst 6.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M type@base@r2-1: worst 26.7 ms CPU (rows composed in it 0); frames >16 4, >25 1, >30 0 of 32 (7 with >= 3 ms); entry frame 20.0 + next 0.2 (from the entry: 20.0, 0.2, 2.5, 26.7); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 16.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 16.7 + next 0.3 (from the entry: 16.7, 0.3, 0.5, 0.3); rows composed per frame max 0
M type@base@r2-2: worst 18.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 29 (6 with >= 3 ms); entry frame 10.6 + next 0.3 (from the entry: 10.6, 0.3, 0.3, 10.1); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 10.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 10.5 + next 0.4 (from the entry: 10.5, 0.4, 0.3, 0.3); rows composed per frame max 0
M type@base@r2-3: worst 21.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 28 (7 with >= 3 ms); entry frame 21.2 + next 0.2 (from the entry: 21.2, 0.2, 0.3, 4.4); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 15.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 15.5 + next 1.1 (from the entry: 15.5, 1.1, 3.4, 1.3); rows composed per frame max 0
M sort-open@base@r2: worst 7.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 29 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M sort-year@base@r2: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 9.5 + next 0.2 (from the entry: 9.5, 0.2, 0.3, 0.8); rows composed per frame max 0
M sort-open@base@r2-2: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 58 (1 with >= 3 ms); entry frame 12.7 + next 1.2 (from the entry: 12.7, 1.2, 1.5, 0.3); rows composed per frame max 0
M sort-rel@base@r2: worst 12.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 12.5 + next 0.3 (from the entry: 12.5, 0.3, 3.4, 0.4); rows composed per frame max 0
  load-more button at [540 2015] after 11 swipes (base)
M loadmore@base@r2: worst 3.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
  after load more: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" 
M fling@base@r2: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 95 (13 with >= 3 ms); entry frame 9.5 + next 9.2 (from the entry: 9.5, 9.2, 0.6, 0.2); rows composed per frame max 0
M drag@base@r2: worst 11.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (4 with >= 3 ms); entry frame 11.2 + next 5.2 (from the entry: 11.2, 5.2, 1.1, 5.6); rows composed per frame max 0
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms), × (clear), sort by year / relevance, „Покажи още“, a fling, a slow drag
M type@base@r3-1: worst 35.4 ms CPU (rows composed in it 0); frames >16 4, >25 1, >30 1 of 31 (10 with >= 3 ms); entry frame 11.6 + next 0.3 (from the entry: 11.6, 0.3, 9.0, 0.5); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 17.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 17.5 + next 0.3 (from the entry: 17.5, 0.3, 0.2, 0.3); rows composed per frame max 0
M type@base@r3-2: worst 18.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 30 (4 with >= 3 ms); entry frame 18.6 + next 0.2 (from the entry: 18.6, 0.2, 0.3, 2.7); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 19.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 19.7 + next 2.2 (from the entry: 19.7, 2.2, 0.9, 1.3); rows composed per frame max 0
M type@base@r3-3: worst 18.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 30 (6 with >= 3 ms); entry frame 17.9 + next 0.2 (from the entry: 17.9, 0.2, 0.4, 2.3); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 20.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (4 with >= 3 ms); entry frame 20.8 + next 3.4 (from the entry: 20.8, 3.4, 3.1, 1.3); rows composed per frame max 0
M sort-open@base@r3: worst 6.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 39 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M sort-year@base@r3: worst 9.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 9.1 + next 0.2 (from the entry: 9.1, 0.2, 1.2, 0.4); rows composed per frame max 0
M sort-open@base@r3-2: worst 12.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 60 (1 with >= 3 ms); entry frame 12.0 + next 0.9 (from the entry: 12.0, 0.9, 1.5, 0.3); rows composed per frame max 0
M sort-rel@base@r3: worst 13.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 13.1 + next 0.2 (from the entry: 13.1, 0.2, 0.3, 0.7); rows composed per frame max 0
  load-more button at [540 1896] after 10 swipes (base)
M loadmore@base@r3: worst 3.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
  after load more: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" 
M fling@base@r3: worst 25.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 87 (10 with >= 3 ms); entry frame 11.7 + next 2.7 (from the entry: 11.7, 2.7, 5.5, 0.6); rows composed per frame max 0
M drag@base@r3: worst 4.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M type@x@r3-1: worst 21.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 39 (10 with >= 3 ms); entry frame 13.1 + next 0.3 (from the entry: 13.1, 0.3, 4.8, 0.4); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 13.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 13.2 + next 0.3 (from the entry: 13.2, 0.3, 0.4, 0.4); rows composed per frame max 0
M type@x@r3-2: worst 18.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 39 (7 with >= 3 ms); entry frame 18.3 + next 0.3 (from the entry: 18.3, 0.3, 0.3, 0.3); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 9.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 9.2 + next 0.4 (from the entry: 9.2, 0.4, 0.3, 0.3); rows composed per frame max 0
M type@x@r3-3: worst 20.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 33 (9 with >= 3 ms); entry frame 20.0 + next 0.6 (from the entry: 20.0, 0.6, 0.3, 6.2); rows composed per frame max 0 [no input slice: from the trace start]
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 10.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 10.6 + next 1.1 (from the entry: 10.6, 1.1, 0.8, 0.9); rows composed per frame max 0
M sort-open@x@r3: worst 6.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M sort-year@x@r3: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 11.4 + next 0.3 (from the entry: 11.4, 0.3, 0.4, 0.7); rows composed per frame max 0
M sort-open@x@r3-2: worst 5.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 77 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M sort-rel@x@r3: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 11.4 + next 0.2 (from the entry: 11.4, 0.2, 0.2, 0.3); rows composed per frame max 0
  load-more button at [540 1896] after 11 swipes (x)
M loadmore@x@r3: worst 3.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
  after load more: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" 
M fling@x@r3: worst 36.5 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 87 (19 with >= 3 ms); entry frame 17.8 + next 4.6 (from the entry: 17.8, 4.6, 0.8, 15.3); rows composed per frame max 0
M drag@x@r3: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (5 with >= 3 ms); entry frame 8.7 + next 4.7 (from the entry: 8.7, 4.7, 4.2, 1.8); rows composed per frame max 0
## TV. Visual: typing a word, recorded
REC type-base (emu): marker 1546 ms after the recording start; 52 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC type-x (emu): marker 1537 ms after the recording start; 52 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | rows composed in the worst frame (median) | CPU of all frames, median
---|---|---|---|---|---|---|---|---|---
type | base | 9 | 21.2 / 23.8 / 35.4 | 13.8 | 0.2 | 4 | 1 | 0 | 76
type | x | 9 | 25.1 / 24.8 / 31.5 | 18.3 | 0.4 | 6 | 1 | 0 | 101
clear | base | 9 | 19.7 / 19.0 / 26.8 | 19.7 | 1.0 | 1 | 0 | 0 | 30
clear | x | 9 | 20.7 / 19.0 / 33.9 | 20.7 | 0.6 | 2 | 1 | 0 | 34
sort-open | base | 6 | 7.8 / 8.9 / 12.7 | 0.0 | 0.0 | 0 | 0 | 0 | 17
sort-open | x | 6 | 7.8 / 9.6 / 21.3 | 4.1 | 0.7 | 0 | 0 | 0 | 17
sort-year | base | 3 | 9.5 / 19.7 / 40.4 | 9.5 | 0.2 | 1 | 1 | 0 | 19
sort-year | x | 3 | 12.7 / 17.0 / 26.8 | 12.7 | 0.3 | 1 | 0 | 0 | 24
sort-rel | base | 3 | 12.5 / 12.0 / 13.1 | 12.5 | 0.2 | 0 | 0 | 0 | 22
sort-rel | x | 3 | 14.3 / 17.1 / 25.6 | 14.3 | 0.4 | 1 | 0 | 0 | 26
loadmore | base | 3 | 3.6 / 3.6 / 3.7 | 0.0 | 0.0 | 0 | 0 | 0 | 8
loadmore | x | 3 | 4.2 / 4.3 / 5.6 | 0.0 | 0.0 | 0 | 0 | 0 | 9
fling | base | 3 | 14.0 / 16.2 / 25.0 | 11.7 | 2.7 | 0 | 0 | 0 | 121
fling | x | 3 | 35.8 / 27.9 / 36.5 | 17.8 | 4.6 | 2 | 2 | 0 | 179
drag | base | 3 | 9.4 / 8.2 / 11.2 | 9.4 | 3.6 | 0 | 0 | 0 | 34
drag | x | 3 | 8.7 / 12.1 / 21.0 | 8.7 | 4.7 | 0 | 0 | 0 | 42
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 17
contact sheets: 8 in sheets/
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5661', '8343', '9683', '10754', '13715', '14845']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 26
   skipped-frames events=26 max=101 total=1397
== Davey: 55
   davey events=55 max=2607ms median=978ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## func

```
part func; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3612 ms
## PR. Pull-to-refresh rosette: slow 1500 ms pull from the top, screencaps on the device mid-gesture
REFRESH news: top-area diff vs before (mid-pull 1,2,3 | released 4 | +0.5 s 5 | +1.7 s 6): 0.00 0.01 0.01 0.01 0.01 0.01 
REFRESH home: top-area diff vs before (mid-pull 1,2,3 | released 4 | +0.5 s 5 | +1.7 s 6): 25.46 25.19 25.19 25.19 25.19 25.19 
REFRESH calendar: top-area diff vs before (mid-pull 1,2,3 | released 4 | +0.5 s 5 | +1.7 s 6): 0.00 0.00 0.00 0.00 0.00 0.00 
REFRESH my: top-area diff vs before (mid-pull 1,2,3 | released 4 | +0.5 s 5 | +1.7 s 6): 0.21 18.16 0.23 0.23 0.23 0.23 
REFRESH gallery: top-area diff vs before (mid-pull 1,2,3 | released 4 | +0.5 s 5 | +1.7 s 6): 0.05 0.69 0.00 0.00 0.00 0.00 
REFRESH catalog: top-area diff vs before (mid-pull 1,2,3 | released 4 | +0.5 s 5 | +1.7 s 6): 0.00 0.00 0.00 0.00 0.00 0.00 
## PR2. The same pull on News, recorded (screenrecord, 8 fps)
REC refresh-news: screenrecord gave no frames
## C1. Catalogue: search, filter 'Само налични', sort, shelf view
search '12': 108 results
FILTERS sheet: content-desc="Манипулатор за преместване с плъзгане" text="Филтри" text="Без филтри" text="Само налични" text="Вид документ" text="книга" text="видеодокумент" text="картографско издание" text="друго" text="електронен документ" text="графично издание" text="аудиодокумент" text="продължаващо издание" text="патент/стандарт" text="нотно издание" text="Раздел (жанр)" text="Общ отдел" text="Философия. П
FILTER 'Само налични': 108 → 98 results; chips: 
SORT options: text="Най-подходящи  ✓" text="Заглавие (А–Я)" text="Автор (А–Я)" text="Година (нови първо)" text="Година (стари първо)" text="Нови постъпления" 
after sort by year: text="12" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="12 -те вятъра" text="98 резултата  ·  данни от InvLib към 09.11.2026" text="Дъхът на любовта" 
GFX shelf-scroll frames=   45  janky=45 (100.00%)  p50=300ms p90=450ms p95=450ms p99=500ms  slowUI=11 slowDraw=45 highInput=0
## B6. Book open: catalogue → book (cover rotates around the spine) and back (recording)
REC bookopen: 43 frames @8 fps; motion 0 150 1080 2150: frames=43 moving-frames(>1.0)=7 max-step=22.1 max-vs-first=31.8 steps=[0.0 0.1 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 18.9 0.2 0.6 0.4 0.0 0.0 16.5 0.0 7.2 0.1 0.0 0.0 0.1 0.0 0.0 0.0 0.0 1.4 0.0 0.0 0.0 0.0 14.3 22.1 0.0 0.0 11.0 0.2 0.0 0.0 0.1]
BOOKOPEN after back: catalogue shown
REC bookopen-home: 42 frames @8 fps; motion all: frames=42 moving-frames(>1.0)=0 max-step=0.1 max-vs-first=0.2 steps=[0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.1 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0]
## B12. 'Изненадай ме': the dice button in the catalogue
REC surprise-dice: 47 frames @8 fps; motion all: frames=47 moving-frames(>1.0)=3 max-step=177.0 max-vs-first=202.0 steps=[0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 2.0 0.0 0.0 0.0 0.0 0.0 177.0 32.3 0.0 0.0 0.0 0.3 0.0 0.0 0.1 0.0 0.0]
SURPRISE dice: text="Още една" text="Към книгата" ; bottom bar hidden
SURPRISE 'Към книгата' → book screen yes: text="Сянката на изгрева — том 1" text="Кирил Иванов" text="Налична" 
## B13. 'Изненадай ме' by shaking (emulator accelerometer: two peaks > 2.3 g within 0.7 s)
accelerometer: 0000000000) Goldfish 3-axis Accelerometer | The Android Open Source Project | ver: 1 | type: android.sensor.acceleromete
SHAKE one short peak (info; a peak held > 120 ms counts twice by design): not triggered
SHAKE double peak: TRIGGERED; text="Към книгата" 
## B13b. Shake on another tab (catalogue not resumed) must not trigger
on Home before the shake: TAB selected: ['Начало']
SHAKE on Home: not triggered
## B4. Article: stitched progress thread, hero parallax, floating toolbar (Аа / bookmark / share / browser)
ARTICLE toolbar at open: content-desc="Режим за четене" content-desc="Запази" content-desc="Сподели" content-desc="Отвори в сайта" 
ARTICLE hero parallax: top area diff after a small scroll 92.01
ARTICLE toolbar after a further short scroll down (~480 px): VISIBLE (expected hidden)
ARTICLE toolbar after two long scrolls: visible
ARTICLE toolbar after scrolling up: visible
ARTICLE thread (top 260 px) changed with reading: 5.96
## B3b. Reader text size (connected button group in the 'Аа' sheet)
READER sizes: Малък шрифт[checked=false] Нормален шрифт[checked=true] Голям шрифт[checked=false] Много голям шрифт[checked=false] 
READER after 'Голям шрифт': Нормален шрифт[checked=false] Голям шрифт[checked=true] 
ARTICLE bookmark: now content-desc="Премахни от запазените"
## B11c. Article toolbar: share as image
SHARE article sheet: text="Сподели като картинка" text="Карта с QR код — за Instagram, Facebook, Viber…" text="Сподели връзката" text="Текст с адреса в сайта" 
SHARE article: chooser OPEN after 2 s (fg android/com.android.internal.app.ChooserActivity); app log: 11-29 18:33:30.992 11120 11120 I AccessibilityNodeInfoDumper: Skipping invisible child: android.view.accessibility.AccessibilityNodeInfo@31072; boundsInParent: ~
SHARE article cache/share: 296541 2026-11-29 18:33 chyavorec-news-1795977220555.jpg;
SHARE article PNG: chyavorec-news-1795977220555.jpg → PNG-signature=NO size=296541 B dims=1080x1350 mode=RGB
SHARE article received by the helper: action=android.intent.action.SEND type=image/jpeg flags=0x1b080001 clipItems=1 stream=content://org.chyavorec.app.files/share/chyavorec-news-1795977220555.jpg mime=image/jpeg bytes=296541 png=false dims=1080x1350 subject=Групата за народни танци при читалището, ФФ „Врабево в ритми“ 2026 text=Групата за народни танци при читалището, ФФ „Врабево в ритми“ 2026 https://chyavorec.org/news/grupata-za-narodni-tantsi-pri-chitalishteto-ff-vrabevo-v-ritmi-2026
ARTICLE 'Отвори в сайта' → fg com.android.chrome/org.chromium.chrome.browser.firstrun.FirstRunActivity
## B5. Gallery viewer floating toolbar: share / open on site / photo info
VIEWER toolbar: content-desc="Сподели" content-desc="Отвори в сайта" 
VIEWER 'Сподели' → fg android/com.android.internal.app.ChooserActivity; sheet: 
SHARE viewer received by the helper: action=android.intent.action.SEND type=text/plain flags=0x1b080001 clipItems=1 stream=null subject=Фотодокументална изложба text=Фотодокументална изложба https://chyavorec.org/fotodokumentalna-izlozhba
VIEWER 'Отвори в сайта' → fg com.android.chrome/org.chromium.chrome.browser.firstrun.FirstRunActivity
## VZ. Gallery viewer: toolbar and zoom (double tap, pinch)
touch device: /dev/input/event2 x-max=32767 y-max=32767 pressure=11
VIEWER double tap: diff 85.13
VIEWER pinch: diff 122.37
## B10. Event: reminder set (confetti) and share as image
EVENT: content-desc="Четвъртък, 3 декември 2026, след 4 дни" text="Международен ден на инвалида" text="Събитие от годишния календар на читалището — повтаря се всяка го
REC confetti-reminder: 21 frames @8 fps; motion all: frames=21 moving-frames(>1.0)=2 max-step=8.7 max-vs-first=11.2 steps=[0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.5 0.1 8.7 2.2 0.2 0.0 0.3 0.0 0.2 0.0 0.0 0.1 0.0]
CONFETTI reminder: confetti-like new saturated points per frame (max 158): [0, 0, 0, 0, 0, 0, 0, 0, 148, 158, 53, 84, 71, 71, 66, 66, 46, 46, 45, 44, 44]
REMINDER: ; bell: on
SHARE event sheet: text="Сподели като картинка" text="Карта с QR код — за Instagram, Facebook, Viber…" text="Сподели връзката" text="Текст с адреса в сайта" 
SHARE event: chooser OPEN after 2 s (fg android/com.android.internal.app.ChooserActivity); app log: 
SHARE event cache/share: 649909 2026-11-29 18:37 chyavorec-event-1795977428119.png;
SHARE event PNG: chyavorec-event-1795977428119.png → PNG-signature=yes size=649909 B dims=1080x1920 mode=RGBA
SHARE event received by the helper: action=android.intent.action.SEND type=image/png flags=0x1b080001 clipItems=1 stream=content://org.chyavorec.app.files/share/chyavorec-event-1795977428119.png mime=image/png bytes=649909 png=true dims=1080x1920 subject=Международен ден на инвалида text=Международен ден на инвалида 3 декември 2026 НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец https://chyavorec.org/events
## EV2. Event: „Маршрут“
ROUTE ev1: fg com.google.android.apps.maps/com.google.android.maps.MapsActivity; geo intent: act=android.intent.action.VIEW dat=geo: flg=0x10000000 cmp=com.google.android.apps.maps/com.google.android.maps.MapsActivity}; cmp=com.google.android.apps.maps/com.google.android.maps.MapsActivity 
## DOC. Documents: the list and opening a PDF
DOCUMENTS: text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, който членовете на ръководните органи на читалището подават, за да обявят дали имат частни интереси, които могат да повлияят на тяхната безпристрастност при вземане на решения. Тя е аналог на деклараци
PDF doc1 +7682 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +10812 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +13796 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +16796 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 +19774 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; text="Декларация за частни интереси.pdf" 
PDF doc1 final +28232 ms: fg com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActivity; content-desc="&#13;&#10;" content-desc="page 2" content-desc="page 3" text="Декларация за частни интереси.pdf" content-desc="Find" content-desc="Add to Drive" 
PDF doc1 FILE NAME shown: text="Декларация за частни интереси.pdf"; browser URL: text="Декларация за частни интереси.pdf"
PDF doc1 logcat (toast/download): 11-29 18:38:08.935   484  1428 I ActivityTaskManager: START u0 {act=android.intent.action.VIEW dat=content://org.chyavorec.app.files/... typ=application/pdf flg=0x10000001 cmp=com.google.android.apps. 11-29 18:38:09.170   484   527 I ActivityManager: Start proc 14049:com.google.android.apps.docs/u0a126 for next-top-activity {com.google.android.apps.docs/com.google.android.apps.viewer.PdfViewerActiv 11-29 18:38:11.598   484   527 I ActivityManager: Start proc 14139:com.google.android.apps.docs:com.google.android.apps.viewer.pdflib.PdfDocumentService/u0ai9000 for service {com.google.android.apps.d 11-29 18:38:11.606 14139 14139 I DocumentService: Using CollectorTypeCC GC. 
## CT. Contacts: action buttons
CONTACTS 40-standard: ROWS: 0 matches in 0 row(s) (tops []); ROWS: 0 matches in 0 row(s) (tops []) 
## CARD. Self-entered card: foil with tilt
SENSORS: Accelerometer (handle=0x00000000, connectio;Accelerometer Uncalibrated ;Game Rotation Vector Sensor ;Gyroscope ;Gyroscope (uncalibrated) ;Gyroscope Bias (debug)    ;Gyroscope Sensor ;Magnetic field sensor ;Magnetic field sensor (uncalibrated) ;Rotation Vector Sensor ;Rotation Vector Sensor    ;accel
emu console: sensor status → acceleration: enabled. gyroscope: enabled. 
SENSORS release-woken: lines with the app 0: 
TILT release: noise rest→rest-b 0.00; rest→accA 0.00; accA→accB 0.00; accB→back 0.00
IDLE release-after-tilt-20-35s (15 s, no input): frames +0; cpu=0.0% (ticks 0 in 15 s; 100 ticks = 1 cpu-s) threads: none; pid 5159
SENSORS release-after-tilt: lines with the app 0: 
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: Settings not found
APP W/E lines (pids ['5159']): 37 in 11 groups
      14  E/OpenGLRenderer: Unable to match the desired swap behavior.
       8  W/Parcel: Expecting binder but got null!
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  E/FrameEvents: updateAcquireFence: Did not find frame.
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       1  W/Gralloc4: allocator #.x is not supported
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#db#-b#f-#-ae#-a#cd#f#, generation=#)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
contact sheets: 16 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5159']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 47
   skipped-frames events=47 max=125 total=2072
== Davey: 108
   davey events=108 max=3966ms median=894ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## gtb33

```
part gtb33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  INTEL(R) XEON(R) PLATINUM 8573C
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3220 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~kjbtAEo04PUQWX5q-yTgeA==/org.chyavorec.app-0NsdvZI-CgpeWFYj36irEw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3176 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~yU-JXIompLLbfsx3-Z1_Og==/org.chyavorec.app.b-YiUJjZiHiEhKjqH0XKylmg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
## E1. Round 1: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@base@r1: worst 29.3 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 13 (4 with >= 3 ms); entry frame 9.3 + next 29.3 (from the entry: 9.3, 29.3, 1.9, 1.4); rows composed per frame max 0
M tab-my-cold@base@r1: worst 30.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 27 (5 with >= 3 ms); entry frame 30.6 + next 3.9 (from the entry: 30.6, 3.9, 1.5, 4.2); rows composed per frame max 0
M tab-more-cold@base@r1: worst 22.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 13 (4 with >= 3 ms); entry frame 22.6 + next 2.8 (from the entry: 22.6, 2.8, 4.5, 1.4); rows composed per frame max 0
M tab-catalog-cold@base@r1: worst 26.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 12 (7 with >= 3 ms); entry frame 21.5 + next 7.6 (from the entry: 21.5, 7.6, 26.1, 2.8); rows composed per frame max 0
M tab-home@base@r1-1: worst 26.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (4 with >= 3 ms); entry frame 26.7 + next 1.8 (from the entry: 26.7, 1.8, 6.2, 5.9); rows composed per frame max 0
M tab-more@base@r1-1: worst 38.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (3 with >= 3 ms); entry frame 38.9 + next 2.2 (from the entry: 38.9, 2.2, 3.0, 1.4); rows composed per frame max 0
M tab-my@base@r1-1: worst 14.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (2 with >= 3 ms); entry frame 14.6 + next 2.7 (from the entry: 14.6, 2.7, 0.9, 1.0); rows composed per frame max 0
M tab-news@base@r1-1: worst 36.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (3 with >= 3 ms); entry frame 36.5 + next 2.4 (from the entry: 36.5, 2.4, 1.1, 1.0); rows composed per frame max 0
M tab-home@base@r1-2: worst 49.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (4 with >= 3 ms); entry frame 49.7 + next 5.0 (from the entry: 49.7, 5.0, 1.8, 1.2); rows composed per frame max 0
M tab-news@base@r1-2: worst 31.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (5 with >= 3 ms); entry frame 10.2 + next 31.0 (from the entry: 10.2, 31.0, 2.4, 3.5); rows composed per frame max 0
M tab-my@base@r1-2: worst 26.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 10 (3 with >= 3 ms); entry frame 26.9 + next 2.2 (from the entry: 26.9, 2.2, 1.2, 1.1); rows composed per frame max 0
M tab-more@base@r1-2: worst 16.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 16.0 + next 2.4 (from the entry: 16.0, 2.4, 1.0, 1.1); rows composed per frame max 0
M tab-catalog@base@r1: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 13.1 + next 2.8 (from the entry: 13.1, 2.8, 14.0, 6.5); rows composed per frame max 0
M tab-home@base@r1-3: worst 26.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (3 with >= 3 ms); entry frame 26.0 + next 2.3 (from the entry: 26.0, 2.3, 0.8, 3.9); rows composed per frame max 0
M tab-news-cold@x@r1: worst 18.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 13 (7 with >= 3 ms); entry frame 18.4 + next 5.4 (from the entry: 18.4, 5.4, 11.3, 2.0); rows composed per frame max 0
M tab-my-cold@x@r1: worst 21.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 28 (5 with >= 3 ms); entry frame 21.2 + next 4.1 (from the entry: 21.2, 4.1, 2.0, 4.3); rows composed per frame max 0
M tab-more-cold@x@r1: worst 15.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (7 with >= 3 ms); entry frame 12.4 + next 2.2 (from the entry: 12.4, 2.2, 15.8, 1.1); rows composed per frame max 0
M tab-catalog-cold@x@r1: worst 41.0 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 14 (7 with >= 3 ms); entry frame 31.9 + next 2.1 (from the entry: 31.9, 2.1, 6.0, 4.5); rows composed per frame max 0
M tab-home@x@r1-1: worst 37.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 29 (3 with >= 3 ms); entry frame 37.7 + next 2.3 (from the entry: 37.7, 2.3, 8.1, 10.2); rows composed per frame max 0
M tab-more@x@r1-1: worst 22.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 22.0 + next 3.5 (from the entry: 22.0, 3.5, 8.8, 0.8); rows composed per frame max 0
M tab-my@x@r1-1: worst 24.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 14 (3 with >= 3 ms); entry frame 24.7 + next 1.8 (from the entry: 24.7, 1.8, 1.6, 1.0); rows composed per frame max 0
M tab-news@x@r1-1: worst 19.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 19.9 + next 2.4 (from the entry: 19.9, 2.4, 5.9, 3.3); rows composed per frame max 0
M tab-home@x@r1-2: worst 32.0 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 10 (6 with >= 3 ms); entry frame 32.0 + next 3.1 (from the entry: 32.0, 3.1, 24.2, 1.9); rows composed per frame max 0
M tab-news@x@r1-2: worst 12.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 12.4 + next 2.2 (from the entry: 12.4, 2.2, 5.2, 0.7); rows composed per frame max 0
M tab-my@x@r1-2: worst 25.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 10 (3 with >= 3 ms); entry frame 25.3 + next 2.0 (from the entry: 25.3, 2.0, 1.2, 1.0); rows composed per frame max 0
M tab-more@x@r1-2: worst 17.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 17.3 + next 1.7 (from the entry: 17.3, 1.7, 7.3, 1.2); rows composed per frame max 0
M tab-catalog@x@r1: worst 15.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 13.9 + next 2.9 (from the entry: 13.9, 2.9, 15.8, 1.1); rows composed per frame max 0
M tab-home@x@r1-3: worst 21.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (3 with >= 3 ms); entry frame 21.3 + next 2.4 (from the entry: 21.3, 2.4, 10.8, 2.7); rows composed per frame max 0
## E2. Round 2: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@x@r2: worst 19.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 12 (6 with >= 3 ms); entry frame 8.5 + next 19.4 (from the entry: 8.5, 19.4, 5.7, 2.1); rows composed per frame max 0
M tab-my-cold@x@r2: worst 26.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 30 (3 with >= 3 ms); entry frame 26.9 + next 4.1 (from the entry: 26.9, 4.1, 1.3, 1.2); rows composed per frame max 0
M tab-more-cold@x@r2: worst 21.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (7 with >= 3 ms); entry frame 12.4 + next 6.0 (from the entry: 12.4, 6.0, 21.6, 4.0); rows composed per frame max 0
M tab-catalog-cold@x@r2: worst 37.8 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 12 (7 with >= 3 ms); entry frame 36.3 + next 6.8 (from the entry: 36.3, 6.8, 37.8, 6.5); rows composed per frame max 0
M tab-home@x@r2-1: worst 17.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 28 (6 with >= 3 ms); entry frame 17.3 + next 5.6 (from the entry: 17.3, 5.6, 8.5, 1.9); rows composed per frame max 0
M tab-more@x@r2-1: worst 13.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 13.2 + next 12.1 (from the entry: 13.2, 12.1, 2.5, 8.8); rows composed per frame max 0
M tab-my@x@r2-1: worst 13.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (2 with >= 3 ms); entry frame 13.6 + next 1.7 (from the entry: 13.6, 1.7, 0.8, 1.4); rows composed per frame max 0
M tab-news@x@r2-1: worst 12.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 12.9 + next 2.4 (from the entry: 12.9, 2.4, 6.9, 1.1); rows composed per frame max 0
M tab-home@x@r2-2: worst 20.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (6 with >= 3 ms); entry frame 20.5 + next 3.1 (from the entry: 20.5, 3.1, 9.7, 1.1); rows composed per frame max 0
M tab-news@x@r2-2: worst 13.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (6 with >= 3 ms); entry frame 10.9 + next 3.5 (from the entry: 10.9, 3.5, 13.5, 5.5); rows composed per frame max 0
M tab-my@x@r2-2: worst 22.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 22.4 + next 5.7 (from the entry: 22.4, 5.7, 4.7, 1.0); rows composed per frame max 0
M tab-more@x@r2-2: worst 26.9 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 10 (3 with >= 3 ms); entry frame 26.9 + next 2.4 (from the entry: 26.9, 2.4, 16.3, 0.9); rows composed per frame max 0
M tab-catalog@x@r2: worst 21.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (7 with >= 3 ms); entry frame 21.6 + next 5.0 (from the entry: 21.6, 5.0, 14.9, 4.8); rows composed per frame max 0
M tab-home@x@r2-3: worst 20.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 20.4 + next 2.5 (from the entry: 20.4, 2.5, 14.5, 1.5); rows composed per frame max 0
M tab-news-cold@base@r2: worst 16.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 13 (6 with >= 3 ms); entry frame 16.2 + next 13.9 (from the entry: 16.2, 13.9, 4.3, 1.2); rows composed per frame max 0
M tab-my-cold@base@r2: worst 26.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 27 (4 with >= 3 ms); entry frame 26.9 + next 2.5 (from the entry: 26.9, 2.5, 2.8, 1.1); rows composed per frame max 0
M tab-more-cold@base@r2: worst 19.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 12 (6 with >= 3 ms); entry frame 19.1 + next 1.8 (from the entry: 19.1, 1.8, 9.3, 7.4); rows composed per frame max 0
M tab-catalog-cold@base@r2: worst 34.5 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 12 (4 with >= 3 ms); entry frame 34.5 + next 2.4 (from the entry: 34.5, 2.4, 18.5, 3.1); rows composed per frame max 0
M tab-home@base@r2-1: worst 24.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (3 with >= 3 ms); entry frame 24.2 + next 2.7 (from the entry: 24.2, 2.7, 1.1, 1.2); rows composed per frame max 0
M tab-more@base@r2-1: worst 20.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 17.2 + next 20.1 (from the entry: 17.2, 20.1, 4.5, 4.9); rows composed per frame max 0
M tab-my@base@r2-1: worst 25.2 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 12 (4 with >= 3 ms); entry frame 18.2 + next 25.2 (from the entry: 18.2, 25.2, 1.6, 3.5); rows composed per frame max 0
M tab-news@base@r2-1: worst 41.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (4 with >= 3 ms); entry frame 41.2 + next 2.9 (from the entry: 41.2, 2.9, 4.1, 8.5); rows composed per frame max 0
M tab-home@base@r2-2: worst 42.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (4 with >= 3 ms); entry frame 42.5 + next 2.4 (from the entry: 42.5, 2.4, 1.2, 1.1); rows composed per frame max 0
M tab-news@base@r2-2: worst 15.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 10.9 + next 15.3 (from the entry: 10.9, 15.3, 2.0, 1.1); rows composed per frame max 0
M tab-my@base@r2-2: worst 13.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (2 with >= 3 ms); entry frame 13.8 + next 2.4 (from the entry: 13.8, 2.4, 1.4, 1.3); rows composed per frame max 0
M tab-more@base@r2-2: worst 31.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (5 with >= 3 ms); entry frame 31.1 + next 5.0 (from the entry: 31.1, 5.0, 0.9, 0.9); rows composed per frame max 0
M tab-catalog@base@r2: worst 35.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (3 with >= 3 ms); entry frame 13.6 + next 2.3 (from the entry: 13.6, 2.3, 35.0, 1.5); rows composed per frame max 0
M tab-home@base@r2-3: worst 36.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (5 with >= 3 ms); entry frame 36.4 + next 5.8 (from the entry: 36.4, 5.8, 3.9, 6.0); rows composed per frame max 0
## E3. Round 3: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@base@r3: worst 21.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 13 (6 with >= 3 ms); entry frame 16.6 + next 1.9 (from the entry: 16.6, 1.9, 1.5, 21.5); rows composed per frame max 0
M tab-my-cold@base@r3: worst 39.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 27 (5 with >= 3 ms); entry frame 39.8 + next 3.4 (from the entry: 39.8, 3.4, 1.0, 1.2); rows composed per frame max 0
M tab-more-cold@base@r3: worst 19.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 14 (6 with >= 3 ms); entry frame 19.5 + next 6.0 (from the entry: 19.5, 6.0, 1.5, 7.7); rows composed per frame max 0
M tab-catalog-cold@base@r3: worst 44.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 12 (4 with >= 3 ms); entry frame 17.6 + next 2.9 (from the entry: 17.6, 2.9, 44.1, 8.9); rows composed per frame max 0
M tab-home@base@r3-1: worst 22.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (6 with >= 3 ms); entry frame 22.8 + next 4.6 (from the entry: 22.8, 4.6, 1.6, 1.5); rows composed per frame max 0
M tab-more@base@r3-1: worst 42.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (4 with >= 3 ms); entry frame 42.7 + next 2.4 (from the entry: 42.7, 2.4, 2.2, 1.0); rows composed per frame max 0
M tab-my@base@r3-1: worst 19.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (7 with >= 3 ms); entry frame 19.7 + next 5.3 (from the entry: 19.7, 5.3, 2.5, 1.0); rows composed per frame max 0
M tab-news@base@r3-1: worst 40.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (1 with >= 3 ms); entry frame 40.8 + next 2.6 (from the entry: 40.8, 2.6, 2.0, 1.1); rows composed per frame max 0
M tab-home@base@r3-2: worst 27.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 13 (4 with >= 3 ms); entry frame 27.5 + next 2.2 (from the entry: 27.5, 2.2, 5.2, 1.4); rows composed per frame max 0
M tab-news@base@r3-2: worst 17.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 17.1 + next 5.5 (from the entry: 17.1, 5.5, 1.5, 7.3); rows composed per frame max 0
M tab-my@base@r3-2: worst 31.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (4 with >= 3 ms); entry frame 31.3 + next 7.1 (from the entry: 31.3, 7.1, 2.0, 1.4); rows composed per frame max 0
M tab-more@base@r3-2: worst 29.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 10 (3 with >= 3 ms); entry frame 29.4 + next 2.2 (from the entry: 29.4, 2.2, 3.2, 0.9); rows composed per frame max 0
M tab-catalog@base@r3: worst 27.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 10 (3 with >= 3 ms); entry frame 27.5 + next 2.7 (from the entry: 27.5, 2.7, 14.6, 0.9); rows composed per frame max 0
M tab-home@base@r3-3: worst 22.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 12 (5 with >= 3 ms); entry frame 22.5 + next 8.8 (from the entry: 22.5, 8.8, 2.0, 0.8); rows composed per frame max 0
M tab-news-cold@x@r3: worst 21.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 14 (6 with >= 3 ms); entry frame 21.5 + next 3.1 (from the entry: 21.5, 3.1, 6.7, 0.9); rows composed per frame max 0
M tab-my-cold@x@r3: worst 35.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 25 (4 with >= 3 ms); entry frame 35.2 + next 2.5 (from the entry: 35.2, 2.5, 3.6, 1.3); rows composed per frame max 0
M tab-more-cold@x@r3: worst 16.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (5 with >= 3 ms); entry frame 16.2 + next 2.3 (from the entry: 16.2, 2.3, 12.0, 2.0); rows composed per frame max 0
M tab-catalog-cold@x@r3: worst 20.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 12 (5 with >= 3 ms); entry frame 16.4 + next 3.8 (from the entry: 16.4, 3.8, 20.7, 3.4); rows composed per frame max 0
M tab-home@x@r3-1: worst 33.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (4 with >= 3 ms); entry frame 33.9 + next 1.9 (from the entry: 33.9, 1.9, 9.4, 2.4); rows composed per frame max 0
M tab-more@x@r3-1: worst 20.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (5 with >= 3 ms); entry frame 14.3 + next 12.8 (from the entry: 14.3, 12.8, 2.4, 20.7); rows composed per frame max 0
M tab-my@x@r3-1: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 12 (5 with >= 3 ms); entry frame 12.2 + next 7.0 (from the entry: 12.2, 7.0, 1.9, 1.1); rows composed per frame max 0
M tab-news@x@r3-1: worst 23.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 23.0 + next 4.4 (from the entry: 23.0, 4.4, 15.0, 1.0); rows composed per frame max 0
M tab-home@x@r3-2: worst 19.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 11 (6 with >= 3 ms); entry frame 18.2 + next 15.7 (from the entry: 18.2, 15.7, 19.9, 2.5); rows composed per frame max 0
M tab-news@x@r3-2: worst 16.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 10.4 + next 16.6 (from the entry: 10.4, 16.6, 2.6, 6.0); rows composed per frame max 0
M tab-my@x@r3-2: worst 26.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 10 (5 with >= 3 ms); entry frame 26.2 + next 3.8 (from the entry: 26.2, 3.8, 0.9, 6.2); rows composed per frame max 0
M tab-more@x@r3-2: worst 35.8 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 10 (4 with >= 3 ms); entry frame 35.8 + next 2.1 (from the entry: 35.8, 2.1, 17.5, 0.8); rows composed per frame max 0
M tab-catalog@x@r3: worst 25.9 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 11 (6 with >= 3 ms); entry frame 25.9 + next 9.4 (from the entry: 25.9, 9.4, 24.8, 1.6); rows composed per frame max 0
M tab-home@x@r3-3: worst 16.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (6 with >= 3 ms); entry frame 16.4 + next 3.0 (from the entry: 16.4, 3.0, 12.8, 0.9); rows composed per frame max 0
## E4. Round 4: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@x@r4: worst 18.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 14 (5 with >= 3 ms); entry frame 13.0 + next 18.6 (from the entry: 13.0, 18.6, 4.5, 2.0); rows composed per frame max 0
M tab-my-cold@x@r4: worst 36.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 25 (5 with >= 3 ms); entry frame 36.6 + next 8.7 (from the entry: 36.6, 8.7, 1.4, 3.6); rows composed per frame max 0
M tab-more-cold@x@r4: worst 14.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (4 with >= 3 ms); entry frame 14.8 + next 2.1 (from the entry: 14.8, 2.1, 8.5, 1.4); rows composed per frame max 0
M tab-catalog-cold@x@r4: worst 21.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 12 (5 with >= 3 ms); entry frame 21.6 + next 7.1 (from the entry: 21.6, 7.1, 18.8, 2.8); rows composed per frame max 0
M tab-home@x@r4-1: worst 21.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 33 (7 with >= 3 ms); entry frame 17.2 + next 5.6 (from the entry: 17.2, 5.6, 21.8, 2.0); rows composed per frame max 0
M tab-more@x@r4-1: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 15.7 + next 10.7 (from the entry: 15.7, 10.7, 2.1, 12.1); rows composed per frame max 0
M tab-my@x@r4-1: worst 13.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (6 with >= 3 ms); entry frame 13.3 + next 6.9 (from the entry: 13.3, 6.9, 2.5, 3.1); rows composed per frame max 0
M tab-news@x@r4-1: worst 19.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 19.6 + next 2.6 (from the entry: 19.6, 2.6, 5.1, 1.0); rows composed per frame max 0
M tab-home@x@r4-2: worst 36.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 32 (5 with >= 3 ms); entry frame 36.9 + next 2.7 (from the entry: 36.9, 2.7, 12.1, 0.9); rows composed per frame max 0
M tab-news@x@r4-2: worst 24.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 10.9 + next 24.9 (from the entry: 10.9, 24.9, 2.3, 12.2); rows composed per frame max 0
M tab-my@x@r4-2: worst 23.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 23.2 + next 2.9 (from the entry: 23.2, 2.9, 3.8, 1.0); rows composed per frame max 0
M tab-more@x@r4-2: worst 20.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (4 with >= 3 ms); entry frame 20.5 + next 3.7 (from the entry: 20.5, 3.7, 11.0, 0.8); rows composed per frame max 0
M tab-catalog@x@r4: worst 14.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (3 with >= 3 ms); entry frame 13.8 + next 2.6 (from the entry: 13.8, 2.6, 14.2, 1.2); rows composed per frame max 0
M tab-home@x@r4-3: worst 17.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 29 (5 with >= 3 ms); entry frame 17.3 + next 4.5 (from the entry: 17.3, 4.5, 16.1, 1.3); rows composed per frame max 0
M tab-news-cold@base@r4: worst 16.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 13 (4 with >= 3 ms); entry frame 10.9 + next 16.3 (from the entry: 10.9, 16.3, 1.9, 9.5); rows composed per frame max 0
M tab-my-cold@base@r4: worst 20.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 29 (4 with >= 3 ms); entry frame 20.3 + next 8.4 (from the entry: 20.3, 8.4, 1.9, 1.1); rows composed per frame max 0
M tab-more-cold@base@r4: worst 23.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 12 (5 with >= 3 ms); entry frame 23.5 + next 2.1 (from the entry: 23.5, 2.1, 2.1, 4.7); rows composed per frame max 0
M tab-catalog-cold@base@r4: worst 24.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 13 (6 with >= 3 ms); entry frame 24.1 + next 5.8 (from the entry: 24.1, 5.8, 9.9, 24.1); rows composed per frame max 0
M tab-home@base@r4-1: worst 32.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 23 (3 with >= 3 ms); entry frame 32.5 + next 1.9 (from the entry: 32.5, 1.9, 7.2, 2.8); rows composed per frame max 0
M tab-more@base@r4-1: worst 26.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 10 (3 with >= 3 ms); entry frame 26.1 + next 2.6 (from the entry: 26.1, 2.6, 1.6, 1.0); rows composed per frame max 0
M tab-my@base@r4-1: worst 23.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 14 (3 with >= 3 ms); entry frame 23.6 + next 1.7 (from the entry: 23.6, 1.7, 0.9, 0.9); rows composed per frame max 0
M tab-news@base@r4-1: worst 16.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (4 with >= 3 ms); entry frame 16.8 + next 2.2 (from the entry: 16.8, 2.2, 3.8, 1.0); rows composed per frame max 0
M tab-home@base@r4-2: worst 53.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (5 with >= 3 ms); entry frame 53.9 + next 2.0 (from the entry: 53.9, 2.0, 2.3, 4.2); rows composed per frame max 0
M tab-news@base@r4-2: worst 16.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 16.7 + next 11.6 (from the entry: 16.7, 11.6, 2.2, 2.4); rows composed per frame max 0
M tab-my@base@r4-2: worst 37.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (4 with >= 3 ms); entry frame 37.4 + next 2.1 (from the entry: 37.4, 2.1, 3.6, 1.0); rows composed per frame max 0
M tab-more@base@r4-2: worst 38.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (3 with >= 3 ms); entry frame 38.3 + next 2.0 (from the entry: 38.3, 2.0, 1.2, 6.1); rows composed per frame max 0
M tab-catalog@base@r4: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (3 with >= 3 ms); entry frame 13.4 + next 2.8 (from the entry: 13.4, 2.8, 14.1, 1.9); rows composed per frame max 0
M tab-home@base@r4-3: worst 22.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (5 with >= 3 ms); entry frame 22.9 + next 2.0 (from the entry: 22.9, 2.0, 1.0, 4.2); rows composed per frame max 0
## E5. Round 5: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@base@r5: worst 17.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 13 (6 with >= 3 ms); entry frame 17.5 + next 2.5 (from the entry: 17.5, 2.5, 4.6, 16.2); rows composed per frame max 0
M tab-my-cold@base@r5: worst 33.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 27 (3 with >= 3 ms); entry frame 33.5 + next 8.1 (from the entry: 33.5, 8.1, 1.3, 1.1); rows composed per frame max 0
M tab-more-cold@base@r5: worst 27.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 13 (4 with >= 3 ms); entry frame 8.1 + next 27.6 (from the entry: 8.1, 27.6, 1.6, 3.5); rows composed per frame max 0
M tab-catalog-cold@base@r5: worst 18.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 13 (6 with >= 3 ms); entry frame 14.8 + next 6.7 (from the entry: 14.8, 6.7, 7.8, 18.0); rows composed per frame max 0
M tab-home@base@r5-1: worst 32.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (4 with >= 3 ms); entry frame 32.4 + next 2.3 (from the entry: 32.4, 2.3, 3.6, 5.7); rows composed per frame max 0
M tab-more@base@r5-1: worst 35.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (3 with >= 3 ms); entry frame 35.9 + next 2.2 (from the entry: 35.9, 2.2, 1.1, 1.2); rows composed per frame max 0
M tab-my@base@r5-1: worst 20.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (2 with >= 3 ms); entry frame 20.3 + next 2.3 (from the entry: 20.3, 2.3, 3.5, 0.8); rows composed per frame max 0
M tab-news@base@r5-1: worst 43.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (1 with >= 3 ms); entry frame 43.2 + next 2.2 (from the entry: 43.2, 2.2, 0.9, 0.6); rows composed per frame max 0
M tab-home@base@r5-2: worst 30.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (3 with >= 3 ms); entry frame 30.9 + next 2.0 (from the entry: 30.9, 2.0, 3.6, 1.8); rows composed per frame max 0
M tab-news@base@r5-2: worst 23.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (6 with >= 3 ms); entry frame 8.3 + next 23.7 (from the entry: 8.3, 23.7, 5.2, 4.9); rows composed per frame max 0
M tab-my@base@r5-2: worst 20.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (4 with >= 3 ms); entry frame 20.4 + next 4.1 (from the entry: 20.4, 4.1, 7.4, 0.8); rows composed per frame max 0
M tab-more@base@r5-2: worst 32.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (3 with >= 3 ms); entry frame 32.6 + next 2.2 (from the entry: 32.6, 2.2, 1.2, 0.7); rows composed per frame max 0
M tab-catalog@base@r5: worst 30.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (5 with >= 3 ms); entry frame 13.7 + next 5.9 (from the entry: 13.7, 5.9, 30.2, 1.2); rows composed per frame max 0
M tab-home@base@r5-3: worst 24.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 24.2 + next 2.3 (from the entry: 24.2, 2.3, 1.3, 7.2); rows composed per frame max 0
M tab-news-cold@x@r5: worst 21.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 14 (3 with >= 3 ms); entry frame 19.4 + next 2.4 (from the entry: 19.4, 2.4, 2.2, 1.2); rows composed per frame max 0
M tab-my-cold@x@r5: worst 24.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 27 (5 with >= 3 ms); entry frame 24.7 + next 8.0 (from the entry: 24.7, 8.0, 2.6, 4.3); rows composed per frame max 0
M tab-more-cold@x@r5: worst 29.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (5 with >= 3 ms); entry frame 29.4 + next 2.1 (from the entry: 29.4, 2.1, 10.5, 3.9); rows composed per frame max 0
M tab-catalog-cold@x@r5: worst 18.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 13 (8 with >= 3 ms); entry frame 15.3 + next 3.6 (from the entry: 15.3, 3.6, 7.6, 18.5); rows composed per frame max 0
M tab-home@x@r5-1: worst 19.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (6 with >= 3 ms); entry frame 19.4 + next 8.2 (from the entry: 19.4, 8.2, 14.1, 4.8); rows composed per frame max 0
M tab-more@x@r5-1: worst 13.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (4 with >= 3 ms); entry frame 10.9 + next 13.9 (from the entry: 10.9, 13.9, 2.4, 11.4); rows composed per frame max 0
M tab-my@x@r5-1: worst 25.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 14 (2 with >= 3 ms); entry frame 25.2 + next 2.3 (from the entry: 25.2, 2.3, 1.1, 0.8); rows composed per frame max 0
M tab-news@x@r5-1: worst 21.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (2 with >= 3 ms); entry frame 21.9 + next 2.2 (from the entry: 21.9, 2.2, 7.9, 0.7); rows composed per frame max 0
M tab-home@x@r5-2: worst 32.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 31 (6 with >= 3 ms); entry frame 32.1 + next 6.1 (from the entry: 32.1, 6.1, 17.4, 1.1); rows composed per frame max 0
M tab-news@x@r5-2: worst 13.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 13.4 + next 2.4 (from the entry: 13.4, 2.4, 12.6, 4.1); rows composed per frame max 0
M tab-my@x@r5-2: worst 21.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (3 with >= 3 ms); entry frame 8.5 + next 21.3 (from the entry: 8.5, 21.3, 2.1, 0.9); rows composed per frame max 0
M tab-more@x@r5-2: worst 18.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 10 (3 with >= 3 ms); entry frame 18.3 + next 2.0 (from the entry: 18.3, 2.0, 17.8, 1.4); rows composed per frame max 0
M tab-catalog@x@r5: worst 27.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 11 (4 with >= 3 ms); entry frame 15.2 + next 2.2 (from the entry: 15.2, 2.2, 27.6, 1.4); rows composed per frame max 0
M tab-home@x@r5-3: worst 17.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 31 (5 with >= 3 ms); entry frame 17.4 + next 2.7 (from the entry: 17.4, 2.7, 16.3, 1.2); rows composed per frame max 0
## EV. Visual: the tab entries recorded at 8 frames/s
REC tab-news-base (emu): marker 1692 ms after the recording start; 48 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-more-base (emu): marker 1584 ms after the recording start; 44 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-home-base (emu): marker 1561 ms after the recording start; 44 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-news-x (emu): marker 1595 ms after the recording start; 44 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-more-x (emu): marker 1558 ms after the recording start; 44 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-home-x (emu): marker 1542 ms after the recording start; 44 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | rows composed in the worst frame (median) | CPU of all frames, median
---|---|---|---|---|---|---|---|---|---
tab-news-cold | base | 5 | 17.5 / 20.2 / 29.3 | 16.2 | 13.9 | 1 | 0 | 0 | 66
tab-news-cold | x | 5 | 19.4 / 19.9 / 21.6 | 18.4 | 5.4 | 0 | 0 | 0 | 64
tab-my-cold | base | 5 | 30.6 / 30.2 / 39.8 | 30.6 | 3.9 | 4 | 3 | 0 | 65
tab-my-cold | x | 5 | 26.9 / 28.9 / 36.6 | 26.9 | 4.1 | 3 | 2 | 0 | 57
tab-more-cold | base | 5 | 22.6 / 22.5 / 27.6 | 19.5 | 2.8 | 1 | 0 | 0 | 56
tab-more-cold | x | 5 | 16.2 / 19.6 / 29.4 | 14.8 | 2.2 | 1 | 0 | 0 | 68
tab-catalog-cold | base | 5 | 26.1 / 29.4 / 44.1 | 21.5 | 5.8 | 3 | 2 | 0 | 87
tab-catalog-cold | x | 5 | 21.6 / 27.9 / 41.0 | 21.6 | 3.8 | 4 | 4 | 0 | 76
tab-home | base | 15 | 27.5 / 31.7 / 53.9 | 27.5 | 2.3 | 10 | 7 | 0 | 51
tab-home | x | 15 | 20.5 / 24.3 / 37.7 | 20.4 | 3.1 | 5 | 5 | 0 | 61
tab-more | base | 10 | 31.9 / 31.1 / 42.7 | 31.9 | 2.3 | 8 | 6 | 0 | 53
tab-more | x | 10 | 19.4 / 20.4 / 35.8 | 17.8 | 3.6 | 2 | 1 | 0 | 51
tab-my | base | 10 | 22.0 / 23.3 / 37.4 | 20.4 | 2.5 | 4 | 2 | 0 | 45
tab-my | x | 10 | 22.8 / 20.7 / 26.2 | 22.8 | 3.3 | 3 | 0 | 0 | 41
tab-news | base | 10 | 27.4 / 28.2 / 43.2 | 17.0 | 4.2 | 5 | 5 | 0 | 53
tab-news | x | 10 | 18.1 / 17.8 / 24.9 | 13.2 | 2.5 | 0 | 0 | 0 | 47
tab-catalog | base | 5 | 27.5 / 24.2 / 35.0 | 13.6 | 2.8 | 3 | 2 | 0 | 55
tab-catalog | x | 5 | 21.6 / 21.0 / 27.6 | 15.2 | 2.9 | 2 | 0 | 0 | 58
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 57
contact sheets: 19 in sheets/
contact sheets: 19 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5190', '7583', '8267', '8796', '10295', '10771', '12225', '12982']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 33
   skipped-frames events=33 max=151 total=2083
== Davey: 57
   davey events=57 max=3365ms median=992ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## gtb36x

```
part gtb36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 9V45 96-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3507 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~xGXh3jPJeuGimf-YT7a8BA==/org.chyavorec.app-8WJA7mjy50trU9cYlCO9DQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~hu8gCP4Egxgp9XaaXPlojw==/org.chyavorec.app.b-vLmMrmFxhsNkcada1RGgeg==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 2575 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~hu8gCP4Egxgp9XaaXPlojw==/org.chyavorec.app.b-vLmMrmFxhsNkcada1RGgeg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
## E1. Round 1: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@base@r1: worst 16.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 27 (8 with >= 3 ms); entry frame 8.4 + next 8.4 (from the entry: 8.4, 8.4, 16.6, 16.5); rows composed per frame max 0
M tab-my-cold@base@r1: worst 16.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 50 (5 with >= 3 ms); entry frame 16.9 + next 4.0 (from the entry: 16.9, 4.0, 3.9, 0.9); rows composed per frame max 0
M tab-more-cold@base@r1: worst 20.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 31 (4 with >= 3 ms); entry frame 20.3 + next 20.2 (from the entry: 20.3, 20.2, 1.4, 1.3); rows composed per frame max 0
M tab-catalog-cold@base@r1: worst 12.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 30 (5 with >= 3 ms); entry frame 12.3 + next 2.0 (from the entry: 12.3, 2.0, 1.9, 3.5); rows composed per frame max 0
M tab-home@base@r1-1: worst 12.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 61 (1 with >= 3 ms); entry frame 12.5 + next 2.0 (from the entry: 12.5, 2.0, 1.9, 0.8); rows composed per frame max 0
M tab-more@base@r1-1: worst 11.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (5 with >= 3 ms); entry frame 11.9 + next 11.8 (from the entry: 11.9, 11.8, 1.8, 1.7); rows composed per frame max 0
M tab-my@base@r1-1: worst 6.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 28 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@base@r1-1: worst 12.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (3 with >= 3 ms); entry frame 12.0 + next 4.7 (from the entry: 12.0, 4.7, 4.6, 1.3); rows composed per frame max 0
M tab-home@base@r1-2: worst 16.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 68 (1 with >= 3 ms); entry frame 16.8 + next 1.3 (from the entry: 16.8, 1.3, 1.3, 0.9); rows composed per frame max 0
M tab-news@base@r1-2: worst 19.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 19 (6 with >= 3 ms); entry frame 19.8 + next 19.7 (from the entry: 19.8, 19.7, 3.9, 3.8); rows composed per frame max 0
M tab-my@base@r1-2: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-more@base@r1-2: worst 17.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 19 (1 with >= 3 ms); entry frame 17.6 + next 1.5 (from the entry: 17.6, 1.5, 1.8, 1.4); rows composed per frame max 0
M tab-catalog@base@r1: worst 10.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 10.5 + next 1.5 (from the entry: 10.5, 1.5, 8.0, 1.4); rows composed per frame max 0
M tab-home@base@r1-3: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 63 (3 with >= 3 ms); entry frame 10.8 + next 0.9 (from the entry: 10.8, 0.9, 1.3, 1.3); rows composed per frame max 0
M tab-news-cold@x@r1: worst 12.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (7 with >= 3 ms); entry frame 12.6 + next 12.5 (from the entry: 12.6, 12.5, 1.4, 1.3); rows composed per frame max 0
M tab-my-cold@x@r1: worst 7.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 60 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-more-cold@x@r1: worst 13.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 36 (8 with >= 3 ms); entry frame 13.6 + next 13.6 (from the entry: 13.6, 13.6, 2.0, 1.9); rows composed per frame max 0
M tab-catalog-cold@x@r1: worst 14.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 31 (13 with >= 3 ms); entry frame 14.2 + next 1.7 (from the entry: 14.2, 1.7, 2.1, 2.1); rows composed per frame max 0
M tab-home@x@r1-1: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (3 with >= 3 ms); entry frame 8.7 + next 2.8 (from the entry: 8.7, 2.8, 2.8, 6.1); rows composed per frame max 0
M tab-more@x@r1-1: worst 8.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (5 with >= 3 ms); entry frame 8.4 + next 7.2 (from the entry: 8.4, 7.2, 1.1, 1.0); rows composed per frame max 0
M tab-my@x@r1-1: worst 10.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 31 (4 with >= 3 ms); entry frame 10.7 + next 3.6 (from the entry: 10.7, 3.6, 3.6, 0.5); rows composed per frame max 0
M tab-news@x@r1-1: worst 10.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (7 with >= 3 ms); entry frame 10.0 + next 1.7 (from the entry: 10.0, 1.7, 1.7, 3.8); rows composed per frame max 0
M tab-home@x@r1-2: worst 8.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 75 (4 with >= 3 ms); entry frame 8.5 + next 1.6 (from the entry: 8.5, 1.6, 1.5, 4.0); rows composed per frame max 0
M tab-news@x@r1-2: worst 8.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (5 with >= 3 ms); entry frame 8.5 + next 8.4 (from the entry: 8.5, 8.4, 2.0, 1.9); rows composed per frame max 0
M tab-my@x@r1-2: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 10.3 + next 1.3 (from the entry: 10.3, 1.3, 1.2, 0.6); rows composed per frame max 0
M tab-more@x@r1-2: worst 7.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-catalog@x@r1: worst 10.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (4 with >= 3 ms); entry frame 10.1 + next 3.3 (from the entry: 10.1, 3.3, 3.2, 1.0); rows composed per frame max 0
M tab-home@x@r1-3: worst 7.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 61 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
## E2. Round 2: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@x@r2: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (6 with >= 3 ms); entry frame 9.6 + next 9.5 (from the entry: 9.6, 9.5, 1.6, 1.6); rows composed per frame max 0
M tab-my-cold@x@r2: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 59 (1 with >= 3 ms); entry frame 10.8 + next 2.7 (from the entry: 10.8, 2.7, 2.7, 1.5); rows composed per frame max 0
M tab-more-cold@x@r2: worst 13.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 38 (5 with >= 3 ms); entry frame 8.3 + next 8.2 (from the entry: 8.3, 8.2, 1.5, 1.4); rows composed per frame max 0
M tab-catalog-cold@x@r2: worst 18.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 27 (2 with >= 3 ms); entry frame 13.2 + next 2.4 (from the entry: 13.2, 2.4, 2.3, 18.3); rows composed per frame max 0
M tab-home@x@r2-1: worst 8.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (4 with >= 3 ms); entry frame 8.5 + next 1.9 (from the entry: 8.5, 1.9, 1.9, 5.0); rows composed per frame max 0
M tab-more@x@r2-1: worst 7.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my@x@r2-1: worst 6.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 33 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@x@r2-1: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 10.8 + next 1.4 (from the entry: 10.8, 1.4, 1.4, 3.8); rows composed per frame max 0
M tab-home@x@r2-2: worst 10.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 66 (3 with >= 3 ms); entry frame 10.2 + next 1.7 (from the entry: 10.2, 1.7, 6.7, 1.4); rows composed per frame max 0
M tab-news@x@r2-2: worst 8.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (6 with >= 3 ms); entry frame 8.2 + next 8.1 (from the entry: 8.2, 8.1, 1.7, 1.6); rows composed per frame max 0
M tab-my@x@r2-2: worst 22.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 22.3 + next 1.7 (from the entry: 22.3, 1.7, 1.6, 1.1); rows composed per frame max 0
M tab-more@x@r2-2: worst 8.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (5 with >= 3 ms); entry frame 8.3 + next 0.8 (from the entry: 8.3, 0.8, 5.8, 5.6); rows composed per frame max 0
M tab-catalog@x@r2: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-home@x@r2-3: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 60 (4 with >= 3 ms); entry frame 8.7 + next 1.4 (from the entry: 8.7, 1.4, 4.4, 4.4); rows composed per frame max 0
M tab-news-cold@base@r2: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 28 (6 with >= 3 ms); entry frame 9.6 + next 9.5 (from the entry: 9.6, 9.5, 1.6, 1.5); rows composed per frame max 0
M tab-my-cold@base@r2: worst 12.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (3 with >= 3 ms); entry frame 12.3 + next 2.7 (from the entry: 12.3, 2.7, 2.6, 1.3); rows composed per frame max 0
M tab-more-cold@base@r2: worst 18.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 34 (2 with >= 3 ms); entry frame 18.0 + next 18.0 (from the entry: 18.0, 18.0, 1.5, 1.4); rows composed per frame max 0
M tab-catalog-cold@base@r2: worst 20.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 26 (4 with >= 3 ms); entry frame 16.3 + next 2.0 (from the entry: 16.3, 2.0, 2.0, 20.6); rows composed per frame max 0
M tab-home@base@r2-1: worst 12.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (3 with >= 3 ms); entry frame 12.0 + next 1.8 (from the entry: 12.0, 1.8, 1.8, 0.9); rows composed per frame max 0
M tab-more@base@r2-1: worst 9.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (5 with >= 3 ms); entry frame 9.4 + next 9.4 (from the entry: 9.4, 9.4, 1.7, 1.6); rows composed per frame max 0
M tab-my@base@r2-1: worst 7.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 28 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@base@r2-1: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 10.8 + next 1.5 (from the entry: 10.8, 1.5, 1.5, 1.0); rows composed per frame max 0
M tab-home@base@r2-2: worst 21.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 73 (1 with >= 3 ms); entry frame 21.5 + next 1.4 (from the entry: 21.5, 1.4, 1.3, 0.7); rows composed per frame max 0
M tab-news@base@r2-2: worst 8.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (4 with >= 3 ms); entry frame 8.5 + next 8.4 (from the entry: 8.5, 8.4, 1.8, 1.7); rows composed per frame max 0
M tab-my@base@r2-2: worst 6.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-more@base@r2-2: worst 17.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 17.6 + next 1.0 (from the entry: 17.6, 1.0, 1.2, 1.1); rows composed per frame max 0
M tab-catalog@base@r2: worst 12.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 12.9 + next 3.1 (from the entry: 12.9, 3.1, 8.0, 1.6); rows composed per frame max 0
M tab-home@base@r2-3: worst 10.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (3 with >= 3 ms); entry frame 10.7 + next 0.8 (from the entry: 10.7, 0.8, 1.3, 1.2); rows composed per frame max 0
## E3. Round 3: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@base@r3: worst 13.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 29 (6 with >= 3 ms); entry frame 13.0 + next 13.0 (from the entry: 13.0, 13.0, 1.9, 1.8); rows composed per frame max 0
M tab-my-cold@base@r3: worst 8.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 61 (3 with >= 3 ms); entry frame 8.6 + next 2.5 (from the entry: 8.6, 2.5, 2.5, 1.4); rows composed per frame max 0
M tab-more-cold@base@r3: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 32 (8 with >= 3 ms); entry frame 15.7 + next 15.6 (from the entry: 15.7, 15.6, 4.0, 3.9); rows composed per frame max 0
M tab-catalog-cold@base@r3: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 10.1 + next 2.4 (from the entry: 10.1, 2.4, 2.4, 12.8); rows composed per frame max 0
M tab-home@base@r3-1: worst 11.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 69 (1 with >= 3 ms); entry frame 11.8 + next 1.9 (from the entry: 11.8, 1.9, 1.8, 0.6); rows composed per frame max 0
M tab-more@base@r3-1: worst 14.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (5 with >= 3 ms); entry frame 14.7 + next 14.6 (from the entry: 14.7, 14.6, 1.6, 1.5); rows composed per frame max 0
M tab-my@base@r3-1: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@base@r3-1: worst 10.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (2 with >= 3 ms); entry frame 10.5 + next 3.4 (from the entry: 10.5, 3.4, 0.9, 0.9); rows composed per frame max 0
M tab-home@base@r3-2: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 73 (6 with >= 3 ms); entry frame 14.1 + next 4.0 (from the entry: 14.1, 4.0, 4.0, 0.6); rows composed per frame max 0
M tab-news@base@r3-2: worst 12.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (5 with >= 3 ms); entry frame 12.4 + next 12.3 (from the entry: 12.4, 12.3, 2.4, 2.3); rows composed per frame max 0
M tab-my@base@r3-2: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 12.7 + next 1.1 (from the entry: 12.7, 1.1, 0.9, 1.3); rows composed per frame max 0
M tab-more@base@r3-2: worst 11.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (1 with >= 3 ms); entry frame 11.1 + next 0.8 (from the entry: 11.1, 0.8, 1.4, 1.4); rows composed per frame max 0
M tab-catalog@base@r3: worst 12.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (2 with >= 3 ms); entry frame 12.3 + next 1.5 (from the entry: 12.3, 1.5, 1.5, 1.1); rows composed per frame max 0
M tab-home@base@r3-3: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 69 (1 with >= 3 ms); entry frame 12.7 + next 1.7 (from the entry: 12.7, 1.7, 1.7, 1.2); rows composed per frame max 0
M tab-news-cold@x@r3: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my-cold@x@r3: worst 17.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 58 (5 with >= 3 ms); entry frame 17.4 + next 2.4 (from the entry: 17.4, 2.4, 2.4, 1.3); rows composed per frame max 0
M tab-more-cold@x@r3: worst 10.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 40 (7 with >= 3 ms); entry frame 10.6 + next 10.5 (from the entry: 10.6, 10.5, 1.6, 1.5); rows composed per frame max 0
M tab-catalog-cold@x@r3: worst 18.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 31 (4 with >= 3 ms); entry frame 18.4 + next 18.3 (from the entry: 18.4, 18.3, 2.4, 2.3); rows composed per frame max 0
M tab-home@x@r3-1: worst 8.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 70 (6 with >= 3 ms); entry frame 8.3 + next 3.2 (from the entry: 8.3, 3.2, 3.1, 3.9); rows composed per frame max 0
M tab-more@x@r3-1: worst 6.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my@x@r3-1: worst 6.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@x@r3-1: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 10.3 + next 1.5 (from the entry: 10.3, 1.5, 1.5, 3.9); rows composed per frame max 0
M tab-home@x@r3-2: worst 12.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 74 (3 with >= 3 ms); entry frame 12.9 + next 4.6 (from the entry: 12.9, 4.6, 4.3, 1.5); rows composed per frame max 0
M tab-news@x@r3-2: worst 7.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (6 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my@x@r3-2: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 11.4 + next 1.2 (from the entry: 11.4, 1.2, 0.9, 1.3); rows composed per frame max 0
M tab-more@x@r3-2: worst 7.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-catalog@x@r3: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-home@x@r3-3: worst 9.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (4 with >= 3 ms); entry frame 9.0 + next 1.8 (from the entry: 9.0, 1.8, 1.8, 3.8); rows composed per frame max 0
## E4. Round 4: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@x@r4: worst 18.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 26 (9 with >= 3 ms); entry frame 18.0 + next 17.9 (from the entry: 18.0, 17.9, 4.1, 4.0); rows composed per frame max 0
M tab-my-cold@x@r4: worst 10.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 63 (1 with >= 3 ms); entry frame 10.0 + next 2.7 (from the entry: 10.0, 2.7, 2.7, 1.6); rows composed per frame max 0
M tab-more-cold@x@r4: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 38 (2 with >= 3 ms); entry frame 9.5 + next 1.7 (from the entry: 9.5, 1.7, 1.6, 7.1); rows composed per frame max 0
M tab-catalog-cold@x@r4: worst 18.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 27 (6 with >= 3 ms); entry frame 11.0 + next 1.8 (from the entry: 11.0, 1.8, 1.8, 18.8); rows composed per frame max 0
M tab-home@x@r4-1: worst 8.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 68 (7 with >= 3 ms); entry frame 8.4 + next 4.7 (from the entry: 8.4, 4.7, 4.7, 4.7); rows composed per frame max 0
M tab-more@x@r4-1: worst 6.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my@x@r4-1: worst 14.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 46 (3 with >= 3 ms); entry frame 14.4 + next 2.4 (from the entry: 14.4, 2.4, 2.4, 0.5); rows composed per frame max 0
M tab-news@x@r4-1: worst 12.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 12.0 + next 1.6 (from the entry: 12.0, 1.6, 1.5, 3.5); rows composed per frame max 0
M tab-home@x@r4-2: worst 8.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 74 (5 with >= 3 ms); entry frame 8.4 + next 4.5 (from the entry: 8.4, 4.5, 5.5, 5.4); rows composed per frame max 0
M tab-news@x@r4-2: worst 16.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 20 (7 with >= 3 ms); entry frame 16.2 + next 16.1 (from the entry: 16.2, 16.1, 2.7, 2.6); rows composed per frame max 0
M tab-my@x@r4-2: worst 6.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-more@x@r4-2: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 12.1 + next 1.6 (from the entry: 12.1, 1.6, 1.6, 9.9); rows composed per frame max 0
M tab-catalog@x@r4: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (3 with >= 3 ms); entry frame 9.5 + next 9.4 (from the entry: 9.5, 9.4, 2.1, 2.0); rows composed per frame max 0
M tab-home@x@r4-3: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news-cold@base@r4: worst 14.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (10 with >= 3 ms); entry frame 8.6 + next 8.6 (from the entry: 8.6, 8.6, 11.6, 11.6); rows composed per frame max 0
M tab-my-cold@base@r4: worst 7.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 64 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-more-cold@base@r4: worst 16.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 32 (3 with >= 3 ms); entry frame 16.2 + next 16.1 (from the entry: 16.2, 16.1, 1.5, 1.4); rows composed per frame max 0
M tab-catalog-cold@base@r4: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (8 with >= 3 ms); entry frame 12.1 + next 12.0 (from the entry: 12.1, 12.0, 2.3, 2.3); rows composed per frame max 0
M tab-home@base@r4-1: worst 8.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (3 with >= 3 ms); entry frame 8.9 + next 1.8 (from the entry: 8.9, 1.8, 1.7, 0.8); rows composed per frame max 0
M tab-more@base@r4-1: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (5 with >= 3 ms); entry frame 12.2 + next 3.7 (from the entry: 12.2, 3.7, 3.7, 1.9); rows composed per frame max 0
M tab-my@base@r4-1: worst 7.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 30 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@base@r4-1: worst 11.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 11.7 + next 5.0 (from the entry: 11.7, 5.0, 4.9, 1.0); rows composed per frame max 0
M tab-home@base@r4-2: worst 20.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 20.7 + next 1.2 (from the entry: 20.7, 1.2, 1.1, 0.6); rows composed per frame max 0
M tab-news@base@r4-2: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (8 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my@base@r4-2: worst 13.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 13.2 + next 1.7 (from the entry: 13.2, 1.7, 1.7, 0.8); rows composed per frame max 0
M tab-more@base@r4-2: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (1 with >= 3 ms); entry frame 12.8 + next 0.9 (from the entry: 12.8, 0.9, 1.4, 1.4); rows composed per frame max 0
M tab-catalog@base@r4: worst 8.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 8.4 + next 8.3 (from the entry: 8.4, 8.3, 1.5, 1.5); rows composed per frame max 0
M tab-home@base@r4-3: worst 10.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (1 with >= 3 ms); entry frame 10.2 + next 0.8 (from the entry: 10.2, 0.8, 1.4, 1.3); rows composed per frame max 0
## E5. Round 5: per variant a new process on Home; News, Моето, Още, Каталог, Home (first entries), then warm entries
M tab-news-cold@base@r5: worst 8.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (8 with >= 3 ms); entry frame 8.6 + next 7.9 (from the entry: 8.6, 7.9, 1.8, 1.8); rows composed per frame max 0
M tab-my-cold@base@r5: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 58 (5 with >= 3 ms); entry frame 12.8 + next 5.5 (from the entry: 12.8, 5.5, 5.4, 0.5); rows composed per frame max 0
M tab-more-cold@base@r5: worst 21.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 33 (2 with >= 3 ms); entry frame 21.7 + next 21.6 (from the entry: 21.7, 21.6, 1.5, 1.4); rows composed per frame max 0
M tab-catalog-cold@base@r5: worst 14.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 30 (3 with >= 3 ms); entry frame 14.5 + next 2.5 (from the entry: 14.5, 2.5, 2.4, 2.2); rows composed per frame max 0
M tab-home@base@r5-1: worst 12.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 71 (5 with >= 3 ms); entry frame 12.5 + next 4.9 (from the entry: 12.5, 4.9, 4.9, 1.0); rows composed per frame max 0
M tab-more@base@r5-1: worst 9.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (4 with >= 3 ms); entry frame 9.3 + next 9.1 (from the entry: 9.3, 9.1, 2.0, 1.9); rows composed per frame max 0
M tab-my@base@r5-1: worst 6.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 29 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@base@r5-1: worst 12.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 12.6 + next 1.6 (from the entry: 12.6, 1.6, 1.6, 2.7); rows composed per frame max 0
M tab-home@base@r5-2: worst 16.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 75 (3 with >= 3 ms); entry frame 16.5 + next 3.6 (from the entry: 16.5, 3.6, 3.5, 0.8); rows composed per frame max 0
M tab-news@base@r5-2: worst 10.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (4 with >= 3 ms); entry frame 10.1 + next 1.6 (from the entry: 10.1, 1.6, 1.5, 1.1); rows composed per frame max 0
M tab-my@base@r5-2: worst 7.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-more@base@r5-2: worst 12.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 12.0 + next 1.0 (from the entry: 12.0, 1.0, 1.2, 1.2); rows composed per frame max 0
M tab-catalog@base@r5: worst 7.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-home@base@r5-3: worst 15.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 66 (1 with >= 3 ms); entry frame 15.4 + next 1.1 (from the entry: 15.4, 1.1, 1.3, 1.2); rows composed per frame max 0
M tab-news-cold@x@r5: worst 17.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 26 (6 with >= 3 ms); entry frame 17.8 + next 17.7 (from the entry: 17.8, 17.7, 1.5, 1.4); rows composed per frame max 0
M tab-my-cold@x@r5: worst 10.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 61 (6 with >= 3 ms); entry frame 10.9 + next 4.5 (from the entry: 10.9, 4.5, 4.5, 1.4); rows composed per frame max 0
M tab-more-cold@x@r5: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 40 (4 with >= 3 ms); entry frame 8.7 + next 8.5 (from the entry: 8.7, 8.5, 1.7, 1.7); rows composed per frame max 0
M tab-catalog-cold@x@r5: worst 15.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 13.9 + next 2.6 (from the entry: 13.9, 2.6, 2.6, 15.8); rows composed per frame max 0
M tab-home@x@r5-1: worst 11.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 68 (3 with >= 3 ms); entry frame 11.6 + next 2.1 (from the entry: 11.6, 2.1, 2.0, 4.8); rows composed per frame max 0
M tab-more@x@r5-1: worst 6.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my@x@r5-1: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 30 (3 with >= 3 ms); entry frame 14.1 + next 1.2 (from the entry: 14.1, 1.2, 1.2, 1.3); rows composed per frame max 0
M tab-news@x@r5-1: worst 9.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (7 with >= 3 ms); entry frame 9.8 + next 1.5 (from the entry: 9.8, 1.5, 1.4, 4.0); rows composed per frame max 0
M tab-home@x@r5-2: worst 7.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 73 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-news@x@r5-2: worst 6.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M tab-my@x@r5-2: worst 11.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 11.2 + next 1.5 (from the entry: 11.2, 1.5, 1.4, 0.5); rows composed per frame max 0
M tab-more@x@r5-2: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (7 with >= 3 ms); entry frame 9.6 + next 5.2 (from the entry: 9.6, 5.2, 5.1, 8.1); rows composed per frame max 0
M tab-catalog@x@r5: worst 10.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (4 with >= 3 ms); entry frame 10.2 + next 1.4 (from the entry: 10.2, 1.4, 7.8, 1.3); rows composed per frame max 0
M tab-home@x@r5-3: worst 8.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 65 (6 with >= 3 ms); entry frame 8.1 + next 1.4 (from the entry: 8.1, 1.4, 6.1, 6.0); rows composed per frame max 0
## EV. Visual: the tab entries recorded at 8 frames/s
REC tab-news-base (emu): marker 1701 ms after the recording start; 45 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-more-base (emu): marker 1531 ms after the recording start; 45 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-home-base (emu): marker 1528 ms after the recording start; 44 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-news-x (emu): marker 1606 ms after the recording start; 46 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-more-x (emu): marker 1532 ms after the recording start; 44 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
REC tab-home-x (emu): marker 1533 ms after the recording start; 43 frames at 8/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | rows composed in the worst frame (median) | CPU of all frames, median
---|---|---|---|---|---|---|---|---|---
tab-news-cold | base | 5 | 13.0 / 12.4 / 16.6 | 8.6 | 8.6 | 0 | 0 | 0 | 76
tab-news-cold | x | 5 | 12.6 / 13.0 / 18.0 | 12.6 | 12.5 | 0 | 0 | 0 | 74
tab-my-cold | base | 5 | 12.3 / 11.6 / 16.9 | 12.3 | 2.7 | 0 | 0 | 0 | 52
tab-my-cold | x | 5 | 10.8 / 11.3 / 17.4 | 10.8 | 2.7 | 0 | 0 | 0 | 46
tab-more-cold | base | 5 | 18.0 / 18.4 / 21.7 | 18.0 | 18.0 | 0 | 0 | 0 | 80
tab-more-cold | x | 5 | 10.6 / 11.2 / 13.6 | 9.5 | 8.5 | 0 | 0 | 0 | 74
tab-catalog-cold | base | 5 | 12.8 / 14.5 / 20.6 | 12.3 | 2.4 | 0 | 0 | 0 | 68
tab-catalog-cold | x | 5 | 18.3 / 17.1 / 18.8 | 13.9 | 2.4 | 0 | 0 | 0 | 77
tab-home | base | 15 | 12.5 / 13.8 / 21.5 | 12.5 | 1.7 | 0 | 0 | 0 | 44
tab-home | x | 15 | 8.5 / 9.0 / 12.9 | 8.5 | 1.8 | 0 | 0 | 0 | 48
tab-more | base | 10 | 12.1 / 12.9 / 17.6 | 12.1 | 2.6 | 0 | 0 | 0 | 39
tab-more | x | 10 | 7.3 / 8.0 / 12.1 | 0.0 | 0.0 | 0 | 0 | 0 | 40
tab-my | base | 10 | 7.1 / 8.1 / 13.2 | 0.0 | 0.0 | 0 | 0 | 0 | 28
tab-my | x | 10 | 10.9 / 11.4 / 22.3 | 10.9 | 1.2 | 0 | 0 | 0 | 35
tab-news | base | 10 | 11.2 / 11.6 / 19.8 | 11.2 | 4.0 | 0 | 0 | 0 | 38
tab-news | x | 10 | 9.9 / 9.9 / 16.2 | 9.9 | 1.6 | 0 | 0 | 0 | 42
tab-catalog | base | 5 | 10.5 / 10.3 / 12.9 | 10.5 | 1.5 | 0 | 0 | 0 | 39
tab-catalog | x | 5 | 9.5 / 8.9 / 10.2 | 9.5 | 1.4 | 0 | 0 | 0 | 40
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 0
contact sheets: 19 in sheets/
contact sheets: 19 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4469', '5652', '6497', '7054', '8665', '9216', '10802', '11484']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 11
   skipped-frames events=11 max=88 total=627
== Davey: 23
   davey events=23 max=2043ms median=985ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## mon38

```
part mon38; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3452 ms
## K. Monkey 6000 events (seed 1357, CAMERA revoked)
camera permission before monkey: 
monkey start pid=6035
MONKEY exit=0 duration=358 s; Events injected: 6000 // Monkey finished 
MONKEY markers: CRASH=0 ANR=0 FATAL=0
pid after monkey: '6035'; airplane=1; camera: 
MEM after-monkey (raw) PSS=73932KB  Java=9484KB  Native=13784KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=5)  RSS=103796KB  Views=19 Activities=1
MEM after-monkey (trimmed) PSS=66016KB  Java=8804KB  Native=10588KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=4)  RSS=99472KB  Views=17 Activities=1
MON36 round 1 (seed 1357): whole log so far: FATAL=0
## K2. Monkey 6000 events, seed 4242
## W. First launch and warm-up
first-install catalogue results after 3909 ms
## K. Monkey 6000 events (seed 1357, CAMERA revoked)
camera permission before monkey: 
monkey start pid=9358
MONKEY exit=0 duration=442 s; Events injected: 6000 // Monkey finished 
MONKEY markers: CRASH=0 ANR=0 FATAL=0
pid after monkey: '9358'; airplane=0; camera: 
MEM after-monkey (raw) PSS=118182KB  Java=22620KB  Native=61388KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=25)  RSS=201984KB  Views=28 Activities=1
MEM after-monkey (trimmed) PSS=113714KB  Java=14604KB  Native=60728KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=24)  RSS=198688KB  Views=24 Activities=1
MON36 round 2 done: whole log FATAL=0 ANR lines=0
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: tab bar not reached
WARN: Settings not found
APP W/E lines (pids ['5228', '6035', '9024', '9358']): 4102 in 39 groups
    3805  W/InputEventSender: Received 'finished' signal for unknown seq number = #
      53  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
      41  W/Parcel: Expecting binder but got null!
      41  E/OpenGLRenderer: Unable to match the desired swap behavior.
      36  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
      11  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      11  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      10  W/RemoteInputConnectionImpl: setComposingText on inactive InputConnection
       9  W/VRI[MainActivity]: Cancelling event (no window focus):KeyEvent { action=ACTION_UP, keyCode=KEYCODE_DPAD_RIGHT, scanCode=#, metaSt
       8  W/VRI[MainActivity]: Cancelling event (no window focus):KeyEvent { action=ACTION_UP, keyCode=KEYCODE_DPAD_UP, scanCode=#, metaState
       7  W/RemoteInputConnectionImpl: setComposingRegion on inactive InputConnection
       6  W/InputEventReceiver: Attempted to finish an input event but the input event receiver has already been disposed.
       5  W/VRI[MainActivity]: Dropping event (no window focus):KeyEvent { action=ACTION_DOWN, keyCode=KEYCODE_DPAD_UP, scanCode=#, metaState
       5  W/System: A resource failed to call release. 
       5  W/VRI[MainActivity]: Cancelling event (no window focus):KeyEvent { action=ACTION_UP, keyCode=KEYCODE_DPAD_LEFT, scanCode=#, metaSta
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       4  W/Gralloc4: allocator #.x is not supported
       4  E/ImeBackDispatcher: Ime callback not found. Ignoring unregisterReceivedCallback. callbackId: #
       4  W/VRI[MainActivity]: Cancelling event (no window focus):KeyEvent { action=ACTION_UP, keyCode=KEYCODE_DPAD_CENTER, scanCode=#, metaS
       3  W/VRI[MainActivity]: Dropping event (no window focus):KeyEvent { action=ACTION_DOWN, keyCode=KEYCODE_DPAD_LEFT, scanCode=#, metaSta
       3  W/InputMethodManager: Unable to send input event to IME: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
       2  W/VRI[MainActivity]: Dropping event (no window focus):MotionEvent { action=ACTION_MOVE, actionButton=#, id[#]=#, x[#]=#.#, y[#]=-#.
       2  W/VRI[MainActivity]: Dropping event (no window focus):MotionEvent { action=ACTION_MOVE, actionButton=#, id[#]=#, x[#]=#.#, y[#]=#.#
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/VRI[MainActivity]: Dropping event (no window focus):KeyEvent { action=ACTION_DOWN, keyCode=KEYCODE_DPAD_RIGHT, scanCode=#, metaSt
       2  W/VRI[MainActivity]: Dropping event due to root view being removed: MotionEvent { action=ACTION_MOVE, actionButton=#, id[#]=#, x[#]
       2  W/InputEventSender: Failed to send motion event sample on channel 'ClientState{#ef#b# uid=# pid=# displayId=#} (server)'.  status=
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=e#f#-ed#-#ad#-b#b#-f#a#a#, generation=#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5228', '6035', '9024', '9358']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 235
   skipped-frames events=235 max=153 total=10298
== Davey: 703
   davey events=703 max=3191ms median=890ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## ntf33

```
part ntf33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
base for this part: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest)
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4143 ms
## NG1. A quick swipe down that starts on a row at the top of a list: does it open the row? 1.2.36, then 1.2.35
SWIPE new Settings, down from 25% to 75% of the height in 200 ms: nothing opened
SWIPE new Settings, down from 25% to 75% of the height in 80 ms: nothing opened
SWIPE new Settings, down from 25% to 75% of the height in 600 ms: nothing opened
SWIPE new Settings, down from 30% to 60% of the height in 120 ms: nothing opened
SWIPE new Settings, down from 22% to 80% of the height in 300 ms: nothing opened
SWIPE new Още, down from 30% to 75% in 200 ms: nothing opened
SWIPE new Още, down from 30% to 75% in 80 ms: nothing opened
SWIPE new Каталог, down from 45% to 85% in 200 ms: nothing opened
SWIPE new Каталог, down from 45% to 85% in 80 ms: nothing opened
installed base: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682818;  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
SWIPE base Settings, down from 25% to 75% of the height in 200 ms: nothing opened
SWIPE base Settings, down from 25% to 75% of the height in 80 ms: nothing opened
SWIPE base Settings, down from 25% to 75% of the height in 600 ms: nothing opened
SWIPE base Settings, down from 30% to 60% of the height in 120 ms: nothing opened
SWIPE base Settings, down from 22% to 80% of the height in 300 ms: nothing opened
SWIPE base Още, down from 30% to 75% in 200 ms: nothing opened
SWIPE base Още, down from 30% to 75% in 80 ms: nothing opened
SWIPE base Каталог, down from 45% to 85% in 200 ms: nothing opened
SWIPE base Каталог, down from 45% to 85% in 80 ms: nothing opened
installed new: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## NG2. Settings › Избери известията: the weekly digest switch (permission granted)
NOTIF screen: text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събития" text="Напомняния за събития" text="Срокове за връщане" text="Наближаващ или изтекъл срок на заета книга" text="Отново на рафта" text="Книги от „Искам да прочета“, които отново са на рафта" text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Напомняне „Утре“" text="Ден преди събитие на читалището с начален час — едно кратко известие. Изключено по подразбиран
DIGEST row before: 'Седмичен преглед': checked=false (node itself/ancestor, clickable=true); sections row absent
DIGEST after the tap: 'Седмичен преглед': checked=true (node itself/ancestor, clickable=true); fg org.chyavorec.app/org.chyavorec.app.MainActivity; texts: text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Ограничават реда „Нови на рафта“ в прегледа. Без избор — всички нови книги." 
below the digest row: text="Събития" text="Напомняния за събития" text="Срокове за връщане" text="Наближаващ или изтекъл срок на заета книга" text="Отново на рафта" text="Книги от „Искам да прочета“, които отново са на рафта" text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Любими раздели" text="Ограничават реда „Нови на рафта“ в прегледа. Без избор — всички нови книги." text="Общ отдел" text="Философия. Психология" te
favourite sections: text="Събития" text="Напомняния за събития" text="Срокове за връщане" text="Наближаващ или изтекъл срок на заета книга" text="Отново на рафта" text="Книги от „Искам да прочета“, които отново са на рафта" text="Седмичен преглед" text="Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране." text="Любими раздели" text="Ограничават реда „Нови на
## NG3. The same switch without the notification permission (revoked, flags cleared): is the system prompt shown?
permission now: android.permission.POST_NOTIFICATIONS: granted=false, flags=[ USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]
NOTIF screen without the permission: text="Известията са изключени за приложението — нищо от изброеното долу няма да се показва." text="Отвори настройките" text="Известията се подготвят на самото устройство — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на приложението" text="Новини" text="Нова публикация в сайта" text="Събития" text="Напомняния за събития" text="Ср
DIGEST row (no permission): 'Седмичен преглед': checked=true (node itself/ancestor, clickable=true)
DIGEST switched off first: 'Седмичен преглед': checked=false (node itself/ancestor, clickable=true)
after the tap: fg com.google.android.permissioncontroller/com.android.permissioncontroller.permission.ui.GrantPermissionsActivity; text="Allow Chitalishte Yavorets to send you notifications?" text="Allow" text="Don’t allow" 
system prompt → Allow; permission android.permission.POST_NOTIFICATIONS: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]; DIGEST row: 'Седмичен преглед': checked=true (node itself/ancestor, clickable=true)
DIGEST row before the clock jump: 'Седмичен преглед': checked=true (node itself/ancestor, clickable=true)
## NG4. Digest notification: the clock jumps to Sunday 6 Dec 2026 18:30 (also Никулден), the periodic worker runs
device date before: Sun Nov 29 18:33:51 UTC 2026; tz Etc/UTC
device date now: Sun Dec  6 18:30:06 UTC 2026
jobs: 0 4 
jobscheduler run -f 0: Running job [FORCED]
jobscheduler run -f 4: Running job [FORCED]
NOTIF id=510 channel=digest title=String (Тази седмица в Яворец) text=String (1 събитие · 3 нови книги) template=String (android.app.Notification$BigTextStyle) picture=NO largeIcon=yes actions=1 ['Нови книги']
NOTIF total for org.chyavorec.app: 1
SHADE digest expanded: buttons []; big picture view no; text="On" content-desc="Internet,AndroidWifi" text="Internet" text="On" content-desc="Bluetooth." text="Bluetooth" text="Flashlight" text="Off" content-desc="Do Not Disturb." text="Do Not Disturb" text="Silent" content-desc="Clear all silent notifications" text="Тази седмица в Яворец" text="•" text="now" text="1 събити
DIGEST logcat: ; FATAL(any process)=0 of the app=0 ANR=0
## NG5. Никулден (6 Dec): the greeting on Home, „Честитка“, the composer, share as an image
HOME on 6 Dec: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците. Честит имен ден на всички, които празнуват!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 16 октомври 2026" text="Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в Яворец." 
GREETING: no „Честитка“ on Home on 6 Dec: content-desc="Снимка 1 от 1 – Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" content-desc="Затвори" text="1 / 1" content-desc="Сподели" content-desc="Отвори в сайта" 
WARN: tab bar not reached
NG part: FATAL(any process)=0 of the app=0 ANR=0; FATAL lines in the whole log: 0
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: tab bar not reached
WARN: Settings not found
APP W/E lines (pids ['5347', '9088', '10102', '11122', '13143']): 41 in 11 groups
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       5  W/Parcel: Expecting binder but got null!
       5  W/Gralloc4: allocator #.x is not supported
       5  E/OpenGLRenderer: Unable to match the desired swap behavior.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ef#b#a-d#f#-#a-b#c-edf#f#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#a#-#f#c-#d#-#bc-#ea#c#c#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#df#b#ee-#dd#-#a-#b#e-ef#fe#dcf, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.k()(r#-map-id-aca#eab#aedba#ac#b
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5347', '9088', '10102', '11122', '13143']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 49
   skipped-frames events=49 max=104 total=2352
== Davey: 73
   davey events=73 max=2803ms median=967ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'SIGNAL': 1} → crashes.txt
```

## offline

```
part offline; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
## O1. Online warm-up (fills the caches)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4219 ms
online-warm home: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="29 ноември 2026 · + 13 Неделя след Неделя подир Въздвижение. Св. мчк Парамон и 370 мъченици. Св. мчк Филумен. Преп. Акак
online-warm catalogue: results (2446, 2698 ms)
online-warm catalogue: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" text="Джиан, Филип" text="налична" text="  ·  " text="2016 · книга · за възрастни" text="12 -те вятъра" text="Гарф
online-warm book: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" text="български" text="Вид" text="книга" text="Раздел" 
online-warm My: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и срокове за връщане" text="Искам да прочет
online-warm Want to read: text="Наличност към 09.11.2026" text="Плъзни книга настрани, за да я премахнеш." text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия" content-desc="Назад" text="Искам да прочета" content-desc="Изчисти списъка" 
online-warm news: text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Библиотека" text="Събитие" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – 
online-warm article: content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с. Яворец отбеляза Деня на четенето с
online-warm calendar: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Читалище" text="Народен обичай" text="1" text="ДЕК" text="Световен ден за борба срещу СПИН" text="Информационна инициатива за младежи и ученици." text="ЧИТАЛИЩЕ"
online-warm More: text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива
online-warm gallery: text="30 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Гал
online-warm album: text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл Яворски хлапета" content-desc="Фолклорна група Явор" c
online-warm contacts: text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица 
online-warm documents: text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, който членовете на ръководните органи на читалището подават, за да обявят дали имат частни интереси, 
## O2. Offline cold start with caches: all tabs
offline: airplane=1
offline-cached home: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="29 ноември 2026 · + 13 Неделя след Неделя подир Въздвижение. Св. мчк Парамон и 370 мъченици. Св. мчк Филумен. Преп. Акак
offline-cached catalogue: results (2446, 2514 ms)
offline-cached catalogue: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" text="Джиан, Филип" text="налична" text="  ·  " text="2016 · книга · за възрастни" text="12 -те вятъра" text="Гарф
offline-cached book: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" text="български" text="Вид" text="книга" text="Раздел" 
offline-cached My: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и срокове за връщане" text="Искам да прочет
offline-cached Want to read: text="Наличност към 09.11.2026" text="Плъзни книга настрани, за да я премахнеш." text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия" content-desc="Назад" text="Искам да прочета" content-desc="Изчисти списъка" text="Няма интернет връзка" 
offline-cached news: text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Библиотека" text="Събитие" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – 
offline-cached article: content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с. Яворец отбеляза Деня на четенето с
offline-cached calendar: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Читалище" text="Народен обичай" text="1" text="ДЕК" text="Световен ден за борба срещу СПИН" text="Информационна инициатива за младежи и ученици." text="ЧИТАЛИЩЕ"
offline-cached More: text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива
offline-cached gallery: text="Няма интернет връзка. Показваме последно наличните данни." text="Последна синхронизация: Преди 2 минути" text="30 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“"
offline-cached album: text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл Яворски хлапета" content-desc="Фолклорна група Явор" c
offline-cached contacts: text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица 
offline-cached documents: text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, който членовете на ръководните органи на читалището подават, за да обявят дали имат частни интереси, 
## O3. Reconnect on Contacts (no touch), then the other screens
contacts +10s after reconnect (no touch): text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. 9-ти Септември 3, с. Яворец,
contacts +25s after reconnect (no touch): text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. 9-ти Септември 3, с. Яворец,
recovered home: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="29 ноември 2026 · + 13 Неделя след Неделя подир Въздвижение. Св. мчк Парамон и 370 мъченици. Св. мчк Филумен. Преп. Акак
recovered catalogue: results (2446, 2726 ms)
recovered catalogue: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" text="Джиан, Филип" text="налична" text="  ·  " text="2016 · книга · за възрастни" text="12 -те вятъра" text="Гарф
recovered book: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" text="български" text="Вид" text="книга" text="Раздел" 
recovered My: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и срокове за връщане" text="Искам да прочет
recovered Want to read: text="Наличност към 09.11.2026" text="Плъзни книга настрани, за да я премахнеш." text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия" content-desc="Назад" text="Искам да прочета" content-desc="Изчисти списъка" 
recovered news: text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Библиотека" text="Събитие" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – 
recovered article: content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с. Яворец отбеляза Деня на четенето с
recovered calendar: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Читалище" text="Народен обичай" text="1" text="ДЕК" text="Световен ден за борба срещу СПИН" text="Информационна инициатива за младежи и ученици." text="ЧИТАЛИЩЕ"
recovered More: text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива
recovered gallery: text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Гале
recovered album: text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл Яворски хлапета" content-desc="Фолклорна група Явор" c
recovered contacts: text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица 
recovered documents: text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, който членовете на ръководните органи на читалището подават, за да обявят дали имат частни интереси, 
## O4. Empty cache, offline, guest: all tabs (MyHub)
offline: airplane=1
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
MY offline guest (empty cache): add-card shown; note shown; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Добави читателска карта" text="Не можем да проверим дали онлайн входът е включен." text="Опитай отново" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите к
offline-empty home: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" text="Сканирай" text="Читателска 
offline-empty catalogue: NO results
offline-empty catalogue: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-desc=
offline-empty book: text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" content-desc="Назад" text="Няма интернет връзка" 
offline-empty My: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Добави читателска карта" text="Не можем да проверим дали онлайн входът е включен." text="Опитай отново" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите к
offline-empty Want to read: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" text="Няма интернет връзка" 
offline-empty news: text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" text="Новини и събития" content-desc="Търсене" text="Няма интернет връзка" text="Начало" text="Каталог" text="Моето" 
offline-empty calendar: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" text="Новини и събития" content-desc="Търсене" text="Няма интернет връзка" text="Начало" tex
offline-empty More: text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива
offline-empty gallery: text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" content-desc="Назад" text="Галерия" text="Няма интернет връзка" 
offline-empty contacts: text="Контактите от сайта не се заредиха — показваме основните данни, вградени в приложението. Може да не са актуални." text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читал
offline-empty documents: text="Документи" text="Исторически публикации" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" content-desc="Назад" text="Документи и архив" text="Няма интернет връзка" 
## O5. Reconnect with the empty cache: Gallery (no touch), then all tabs
GALLERY (empty cache) reconnect: albums shown after 8665 ms (-1 = not within 60 s); text="30 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" 
recovered-empty home: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдрос
recovered-empty catalogue: results (2446, 2991 ms)
recovered-empty catalogue: text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="2446 резултата  ·  данни от InvLib към 09.11.2026" text="Джиан, Филип" text="налична" text="  ·  " text="2016 · книга · за възрастни" text="12 -те вятъра" text="Гарф
recovered-empty book: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 09.11.2026" text="Затворено · отваря утре в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" text="български" text="Вид" text="книга" text="Раздел" 
recovered-empty My: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и срокове за връщане" text="Искам да прочет
recovered-empty Want to read: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
recovered-empty news: text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Библиотека" text="Събитие" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – 
recovered-empty article: content-desc="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="БИБЛИОТЕКА  ·  25 ноември 2026" text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Днес, 25 ноември 2026 г., Народно читалище „Васил Левски – 1922“ – с. Яворец отбеляза Деня на четенето с
recovered-empty calendar: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Читалище" text="Народен обичай" text="1" text="ДЕК" text="Световен ден за борба срещу СПИН" text="Информационна инициатива за младежи и ученици." text="ЧИТАЛИЩЕ"
recovered-empty More: text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива
recovered-empty gallery: text="30 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="6 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="Село Яворец" text="6 снимки" text="Природата край Яворец" content-desc="Назад" text="Гал
recovered-empty album: text="Имаш стари снимки? Дари спомен" content-desc="Снимка 1" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" content-desc="Хорът на сцена" content-desc="70-те години" content-desc="Сценичен ансамбъл Яворски хлапета" content-desc="Фолклорна група Явор" c
recovered-empty contacts: text="НЧ „Васил Левски – 1922“" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" text="пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334" text="Лица 
recovered-empty documents: text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 4.1 MB" text="Декларация за частни интереси" text="Декларацията за частни интереси по чл. 19а ЗНЧ е официален документ, който членовете на ръководните органи на читалището подават, за да обявят дали имат частни интереси, 
## O6. My offline as guest again (after the online start)
offline: airplane=1
MY offline guest #2: add-card shown; note absent; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Заети книги и срокове за връщане" text="Искам да прочет
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 1350 мс, последен 1402 мс | Пълно показване: медиана 1541 мс, последно 1785 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 1350 мс, последен 1402 мс" text="Пълно показване: медиана 1541 мс, последно 1785 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['5256', '8883', '11611', '15016']): 30 in 9 groups
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       4  W/Parcel: Expecting binder but got null!
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/Gralloc4: allocator #.x is not supported
       4  E/OpenGLRenderer: Unable to match the desired swap behavior.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d-#da-#e#c-a#-de#dee#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#a#-fb#a-#-#ed#-dc#d#bbc#, generation=#)
contact sheets: 11 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5256', '8883', '11611', '15016']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=125 total=438
== Davey: 9
   davey events=9 max=2282ms median=1189ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## onb36

```
part onb36; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## O1. Fresh install of 1.2.36: BrandIntro (recorded) and onboarding pages
installed new: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
REC brandintro: 35 frames @8 fps; motion all: frames=35 moving-frames(>1.0)=3 max-step=168.5 max-vs-first=168.3 steps=[0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.0 0.1 0.0 0.0 0.0 0.1 0.0 0.0 0.2 0.0 168.5 0.0 7.6 2.2 0.0 0.0 0.0 0.1 0.0 0.1 0.0 0.1 0.0 0.0 0.0 0.0]
CAP onb-default/p1-welcome: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Пропусни · Читалище Яворец · НЧ „Васил Левски – 1922“ · Официалното приложение на чи · Новини и събития · Концерти, празници и срещи —
CAP onb-default/p1b-welcome-scrolled: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Пропусни · Читалище Яворец · НЧ „Васил Левски – 1922“ · Официалното приложение на чи · Новини и събития · Концерти, празници и срещи —
CAP onb-default/p2-settings: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пропусни · Удобно за теб · Размерът на текста и извести · Размер на текста · Малък · Стандартен
CAP onb-default/p2b-xlarge: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пропусни · Удобно за теб · Размерът на текста и извести · Размер на текста · Малък · Стандартен
CAP onb-default/p3-signin: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Пропусни · Примерна читателска карта с  · Така ще изглежда картата ти  · Вход и читателска карта · Влез с данните си от библиот · Страница 3 от 3
CAP onb-default/p3b-sample-card-tilt: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Пропусни · Примерна читателска карта с  · Така ще изглежда картата ти  · Вход и читателска карта · Влез с данните си от библиот · Страница 3 от 3
CAP onb-default/p4-home-first: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
ONB default: FATAL/ANR FATAL(any process)=0 of the app=0 ANR=0; main screen after: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="29 ноември 2026 · + 
catalogue (first install) after 3021 ms
PERF CARD fresh: Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2276 мс, последен 2276 мс | Пълно показване: медиана 2276 мс, последно 2276 мс | Няма записани грешки. | Диагностика
PERF CARD fresh (scrolled): Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2276 мс, последен 2276 мс | Пълно показване: медиана 2276 мс, последно 2276 мс | Няма записани грешки. | Диагностика
## O2. Onboarding again (data cleared): font 1.3 + English; then landscape; then a skip on page 1
CAP onb-font130-en/p1-welcome: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Skip · Chitalishte Yavorets · Community Centre “Vasil Levs · The centre’s official app —  · News and events · Concerts, celebrations and m
CAP onb-font130-en/p1b-welcome-scrolled: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Skip · Chitalishte Yavorets · Community Centre “Vasil Levs · The centre’s official app —  · News and events · Concerts, celebrations and m
CAP onb-font130-en/p2-settings: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Skip · Make it yours · Text size and notifications  · Text size · Small · Standard
CAP onb-font130-en/p2b-scrolled: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Skip · Make it yours · Text size and notifications  · Text size · Small · Standard
CAP onb-font130-en/p3-signin: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Skip · Sample library card with nam · This is how your card will l · Sign in and library card · Sign in with your library de · Page 3 of 3
CAP onb-font130-en/p3b-scrolled: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Skip · Sample library card with nam · This is how your card will l · Sign in and library card · Sign in with your library de · Page 3 of 3
CAP onb-landscape/p1-welcome: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Пропусни · Читалище Яворец · НЧ „Васил Левски – 1922“ · Официалното приложение на чи · Новини и събития · Концерти, празници и срещи —
CAP onb-landscape/p1b-welcome-scrolled: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Пропусни · Читалище Яворец · НЧ „Васил Левски – 1922“ · Официалното приложение на чи · Новини и събития · Концерти, празници и срещи —
CAP onb-landscape/p2-settings: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пропусни · Удобно за теб · Размерът на текста и извести · Размер на текста · Малък · Стандартен
CAP onb-landscape/p3-signin: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Пропусни · Примерна читателска карта с  · Така ще изглежда картата ти  · Вход и читателска карта · Влез с данните си от библиот · Страница 3 от 3
after 'Пропусни' on page 1: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="29 ноември 2026 · + 
ONB part: FATAL/ANR FATAL(any process)=0 of the app=0 ANR=0
A11Y AGG: 17 screens analysed, 0 dumps failed; totals MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1
== MISSING: 2 distinct
   View@[42,2115][777,2127]  [1 screens: p4-home-first]
   View@[809,2115][1080,2127]  [1 screens: p4-home-first]
== SMALL: 1 distinct
   ''  [1 screens: p4-home-first]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1724 мс, последен 1724 мс | Пълно показване: медиана 1724 мс, последно 1724 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1724 мс, последен 1724 мс" text="Пълно показване: медиана 1724 мс, последно 1724 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['5553', '8833', '9254', '9593']): 31 in 9 groups
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       4  W/Parcel: Expecting binder but got null!
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/Gralloc4: allocator #.x is not supported
       4  E/OpenGLRenderer: Unable to match the desired swap behavior.
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=cf#ed#c-e#-#fe-a#fe-#e#c#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#b#a-#ad-#b-b#-#ac#b#d#e#f, generation=#)
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5553', '8833', '9254', '9593']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 21
   skipped-frames events=21 max=108 total=1214
== Davey: 41
   davey events=41 max=2832ms median=1207ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## perf38

```
part perf38; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15700 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
## P0. Fresh install of new (1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chy), first launch, catalogue, a card by hand
installed new: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
## P1. CPU and frames at rest (30 s after opening, then a 15 s window): Home after a cold start (~45 s), the card, fullscreen card, Още, Моето, quiz, timeline
IDLE home38-new (15 s, no input): frames +0; cpu=0.0% (ticks 0 in 15 s; 100 ticks = 1 cpu-s) threads: none; pid 7361
IDLE card38-new (15 s, no input): frames +0; cpu=0.2% (ticks 3 in 15 s; 100 ticks = 1 cpu-s) threads: g.chyavorec.app=0.2%; pid 7361
IDLE cardfull38-new (15 s, no input): frames +0; cpu=0.1% (ticks 2 in 15 s; 100 ticks = 1 cpu-s) threads: g.chyavorec.app=0.1%; pid 7361
IDLE more38-new (15 s, no input): frames +0; cpu=0.0% (ticks 0 in 15 s; 100 ticks = 1 cpu-s) threads: none; pid 7361
IDLE my38-new (15 s, no input): frames +0; cpu=0.0% (ticks 0 in 15 s; 100 ticks = 1 cpu-s) threads: none; pid 7361
IDLE quiz38-new (15 s, no input): frames +0; cpu=0.0% (ticks 0 in 15 s; 100 ticks = 1 cpu-s) threads: none; pid 7361
IDLE timeline38-new (15 s, no input): frames +0; cpu=0.0% (ticks 0 in 15 s; 100 ticks = 1 cpu-s) threads: none; pid 7361
## P2. Jank (animations ON, 1080x2400): Home, Още, Моето, timeline, quiz answering
GFX p38-new-home-scroll frames=   67  janky=66 (98.51%)  p50=250ms p90=400ms p95=400ms p99=500ms  slowUI=40 slowDraw=66 highInput=1
  GFXMEM p38-new-home-scroll: pipeline: Skia (OpenGL); GPU total: 44211592 bytes, 42.16 MB (35.08 MB is purgeable); textures: 4.76 MB (8 entries) | 5.71 MB (35 entries) | 6.94 MB (27 entries); frames: 67
  FS p38-new-home-scroll: n=66 slowest=630.9ms (frame #9; ui 189.3 rt 169.3 issue 51.0 flags 0) first5=[132, 386, 417, 523, 506] >32ms=66 >64ms=65 >100ms=64 span=10600ms
  p38-new-home-scroll HIST: frames=67 slowest-bucket=500ms ≥50ms=67 ≥100ms=64 ≥200ms=46 ≥500ms=1
GFX p38-new-more frames=   77  janky=77 (100.00%)  p50=200ms p90=300ms p95=550ms p99=650ms  slowUI=40 slowDraw=77 highInput=0
  GFXMEM p38-new-more: pipeline: Skia (OpenGL); GPU total: 60117512 bytes, 57.33 MB (52.75 MB is purgeable); textures: 1.76 MB (3 entries) | 4.64 MB (60 entries) | 6.94 MB (27 entries); frames: 77
  FS p38-new-more: n=72 slowest=769.5ms (frame #38; ui 450.9 rt 205.8 issue 66.5 flags 0) first5=[40, 62, 132, 240, 145] >32ms=72 >64ms=69 >100ms=65 span=11033ms
  p38-new-more HIST: frames=77 slowest-bucket=650ms ≥50ms=75 ≥100ms=67 ≥200ms=41 ≥500ms=6
GFX p38-new-my   frames=    0  janky=0 (0.00%)  p50=4950ms p90=4950ms p95=4950ms p99=4950ms  slowUI=0 slowDraw=0 highInput=0
  GFXMEM p38-new-my: pipeline: Skia (OpenGL); GPU total: 40560952 bytes, 38.68 MB (35.31 MB is purgeable); textures: 4.28 MB (50 entries) | 5.56 MB (15 entries); frames: 0
  FS p38-new-my: no frames
  p38-new-my HIST: frames=0 slowest-bucket=0ms ≥50ms=0 ≥100ms=0 ≥200ms=0 ≥500ms=0
GFX p38-new-timeline frames=  113  janky=108 (95.58%)  p50=150ms p90=250ms p95=250ms p99=300ms  slowUI=64 slowDraw=108 highInput=7
  GFXMEM p38-new-timeline: pipeline: Skia (OpenGL); GPU total: 88055384 bytes, 83.98 MB (80.85 MB is purgeable); textures: 1.01 MB (69 entries) | 5.19 MB (12 entries); frames: 113
  FS p38-new-timeline: n=113 slowest=428.7ms (frame #78; ui 126.6 rt 178.9 issue 92.6 flags 0) first5=[52, 61, 126, 223, 272] >32ms=112 >64ms=101 >100ms=98 span=11367ms
  p38-new-timeline HIST: frames=113 slowest-bucket=300ms ≥50ms=104 ≥100ms=92 ≥200ms=37 ≥500ms=0
GFX p38-new-quizflow frames=  138  janky=136 (98.55%)  p50=89ms p90=150ms p95=200ms p99=200ms  slowUI=43 slowDraw=136 highInput=3
  GFXMEM p38-new-quizflow: pipeline: Skia (OpenGL); GPU total: 10991605 bytes, 10.48 MB (5.74 MB is purgeable); textures: 637.93 KB (42 entries) | 2.00 MB (2 entries); frames: 138
## P3. Memory: 12 cycles over Още/Моето/quiz/timeline/card/embroidery, then a full tour
MEM new-c00 (raw)    PSS=61991KB  Java=8428KB  Native=24252KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=23)  RSS=145420KB  Views=7 Activities=1
MEM new-c00 (trimmed) PSS=65884KB  Java=8880KB  Native=24204KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=23)  RSS=153272KB  Views=7 Activities=1
MEM new-c04 (raw)    PSS=75379KB  Java=15004KB  Native=27480KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=167912KB  Views=10 Activities=1
MEM new-c04 (trimmed) PSS=67935KB  Java=8736KB  Native=26312KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=160468KB  Views=10 Activities=1
MEM new-c08 (raw)    PSS=70237KB  Java=10252KB  Native=25824KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=23)  RSS=163848KB  Views=10 Activities=1
MEM new-c08 (trimmed) PSS=68652KB  Java=8720KB  Native=25772KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=23)  RSS=162264KB  Views=10 Activities=1
MEM new-c12 (raw)    PSS=69466KB  Java=9488KB  Native=26108KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=164440KB  Views=10 Activities=1
MEM new-c12 (trimmed) PSS=68754KB  Java=8796KB  Native=26096KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=163728KB  Views=10 Activities=1
## T-perf-new. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP perf-new/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP perf-new/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта
CAP perf-new/01c-home-3: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Последни новини · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта · Искам да прочета · Контакти
CAP perf-new/01d-home-4: targets=19 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | БИБЛИОТЕКА · Нови постъпления · Към каталога · Затворено · отваря утре в 08 · Дъхът на спомените — том 3 · Гласът на реката
CAP perf-new/01e-search-12: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP perf-new/02-catalog: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Търси книга, новина, събитие · Сканирай баркод · 29 ноември 2026 · + 13 Недел · Последни новини · БИБЛИОТЕКА
CAP perf-new/02g-search-12: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP perf-new/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP perf-new/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP perf-new/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP perf-new/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Талисманът — Сп · Още една · Към книгата · Затвори
CAP perf-new/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP perf-new/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP perf-new/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP perf-new/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP perf-new/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP perf-new/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP perf-new/08b-news-2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP perf-new/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP perf-new/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP perf-new/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP perf-new/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP perf-new/10-calendar: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP perf-new/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP perf-new/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP perf-new/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP perf-new/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP perf-new/12b-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Снимки от сайта · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · Контакти · Адрес, телефон, местоположен
CAP perf-new/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP perf-new/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP perf-new/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP perf-new/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP perf-new/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време
CAP perf-new/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP perf-new/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP perf-new/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP perf-new/18b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български · Сезонни украси
CAP perf-new/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP perf-new/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия · Версия 1.2.43
CAP perf-new/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP perf-new/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP perf-new/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP perf-new/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP perf-new/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP perf-new/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP perf-new/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP perf-new/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP perf-new/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP perf-new/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP perf-new/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP perf-new/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR perf-new: A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=10 DOUBLE=0 SAME-LABEL=3 SMALL(<48dp)=17
MEM new-after-tour (raw) PSS=123698KB  Java=27544KB  Native=62244KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=17)  RSS=217528KB  Views=12 Activities=1
MEM new-after-tour (trimmed) PSS=104887KB  Java=12580KB  Native=55724KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=17)  RSS=202288KB  Views=12 Activities=1
PERF38 new: FATAL=0; pid 19221
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2243 мс, последен 2243 мс | Пълно показване: медиана 2609 мс, последно 2609 мс | Топъл старт · 1 | Първи кадър: медиана 512 мс, последен 512 мс | Насечени кадри по екрани | home:
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2243 мс, последен 2243 мс" text="Пълно показване: медиана 2609 мс, последно 2609 мс" text="Топъл старт · 1" text="Първи кадър: 
APP W/E lines (pids ['5938', '7361', '8731', '10065', '19221']): 230 in 89 groups
      16  E/OpenGLRenderer: Unable to match the desired swap behavior.
      15  W/Parcel: Expecting binder but got null!
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
       6  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       5  W/Gralloc4: allocator #.x is not supported
       4  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       2  W/RemoteInputConnectionImpl: clearMetaKeyStates on inactive InputConnection
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at cd#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at w#.b(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at w#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at f#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at cq#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at cq#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at o#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at g#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at n#.f(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       2  W/BasicSecureTextField: 	at cq#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5938', '7361', '8731', '10065', '19221']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 21
   skipped-frames events=21 max=89 total=1036
== Davey: 40
   davey events=40 max=2482ms median=870ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## pf33

```
part pf33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3858 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~uSP5JjaQZgIySzEd4xz0uw==/org.chyavorec.app-vNI5IwoxJVdDcSBbdWDQ_Q==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 2901 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~lHlE-U2XpG0YeyLjO2guzw==/org.chyavorec.app.b-K4ftvWnP28dt7TzDj5Qwlg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
## P1. Round 1: per build a new process; Home fling, book, article, News fling, calendar, event, gallery → album → photo, timeline, quiz, „Дари спомен“, settings, Моето, Още
MEM pf-base-start (raw) PSS=76745KB  Java=13200KB  Native=23684KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=31)  RSS=152996KB  Views=7 Activities=1
MEM pf-base-start (trimmed) PSS=82550KB  Java=12704KB  Native=23724KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=31)  RSS=159512KB  Views=7 Activities=1
M home-fling@base@r1: worst 49.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 61 (13 with >= 3 ms); entry frame 9.3 + next 1.7 (from the entry: 9.3, 1.7, 3.3, 49.6); rows composed per frame max 0
M book-open@base@r1: worst 30.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (5 with >= 3 ms); entry frame 30.0 + next 4.7 (from the entry: 30.0, 4.7, 12.5, 1.2); rows composed per frame max 0
M book-scroll@base@r1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M article-open@base@r1: worst 22.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (6 with >= 3 ms); entry frame 22.0 + next 3.4 (from the entry: 22.0, 3.4, 2.4, 4.6); rows composed per frame max 0
M news-fling@base@r1: worst 22.0 ms CPU (rows composed in it 0); frames >16 5, >25 0, >30 0 of 99 (13 with >= 3 ms); entry frame 18.3 + next 22.0 (from the entry: 18.3, 22.0, 20.3, 16.9); rows composed per frame max 0
SKIP calendar-open@base@r1: no position
SKIP event-open@base@r1: no position
SKIP gallery-open@base@r1: no position
M timeline-open@base@r1: worst 34.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 29 (5 with >= 3 ms); entry frame 34.0 + next 1.0 (from the entry: 34.0, 1.0, 0.8, 0.8); rows composed per frame max 0
M timeline-fling@base@r1: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 113 (12 with >= 3 ms); entry frame 14.0 + next 11.3 (from the entry: 14.0, 11.3, 8.9, 1.4); rows composed per frame max 0
M quiz-open@base@r1: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (4 with >= 3 ms); entry frame 11.4 + next 6.0 (from the entry: 11.4, 6.0, 1.2, 3.4); rows composed per frame max 0
M quiz-answer@base@r1: worst 3.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@base@r1: worst 41.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (2 with >= 3 ms); entry frame 41.7 + next 1.6 (from the entry: 41.7, 1.6, 1.2, 1.2); rows composed per frame max 0
M settings-open@base@r1: worst 22.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (2 with >= 3 ms); entry frame 22.9 + next 1.4 (from the entry: 22.9, 1.4, 1.2, 1.8); rows composed per frame max 0
M settings-fling@base@r1: worst 39.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 84 (2 with >= 3 ms); entry frame 39.4 + next 0.8 (from the entry: 39.4, 0.8, 0.6, 0.6); rows composed per frame max 0
M my-fling@base@r1: worst 3.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 95 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@base@r1: worst 5.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 92 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
MEM pf-x-start (raw) PSS=82868KB  Java=14256KB  Native=24388KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=28)  RSS=159008KB  Views=7 Activities=1
MEM pf-x-start (trimmed) PSS=88185KB  Java=14180KB  Native=24348KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=28)  RSS=164720KB  Views=7 Activities=1
M home-fling@x@r1: worst 14.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 98 (5 with >= 3 ms); entry frame 14.7 + next 1.4 (from the entry: 14.7, 1.4, 3.1, 4.1); rows composed per frame max 0
  (no catalogue results: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам)
SKIP book-open@x@r1: no position
SKIP article-open@x@r1: no position
M news-fling@x@r1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 58 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
SKIP calendar-open@x@r1: no position
SKIP event-open@x@r1: no position
SKIP gallery-open@x@r1: no position
M timeline-open@x@r1: worst 18.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 28 (4 with >= 3 ms); entry frame 18.2 + next 0.9 (from the entry: 18.2, 0.9, 0.8, 0.8); rows composed per frame max 0
M timeline-fling@x@r1: worst 6.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 114 (13 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M quiz-open@x@r1: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 14 (3 with >= 3 ms); entry frame 9.5 + next 1.2 (from the entry: 9.5, 1.2, 1.1, 0.8); rows composed per frame max 0
M quiz-answer@x@r1: worst 3.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@x@r1: worst 18.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 18.7 + next 2.4 (from the entry: 18.7, 2.4, 4.1, 1.0); rows composed per frame max 0
M settings-open@x@r1: worst 35.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 12 (2 with >= 3 ms); entry frame 35.8 + next 1.0 (from the entry: 35.8, 1.0, 0.8, 1.1); rows composed per frame max 0
M settings-fling@x@r1: worst 22.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 108 (4 with >= 3 ms); entry frame 22.0 + next 1.0 (from the entry: 22.0, 1.0, 0.6, 0.7); rows composed per frame max 0
M my-fling@x@r1: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 97 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@x@r1: worst 1.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 92 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
## P2. Round 2: per build a new process; Home fling, book, article, News fling, calendar, event, gallery → album → photo, timeline, quiz, „Дари спомен“, settings, Моето, Още
M home-fling@x@r2: worst 9.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 99 (7 with >= 3 ms); entry frame 9.3 + next 1.8 (from the entry: 9.3, 1.8, 0.2, 2.3); rows composed per frame max 0
M book-open@x@r2: worst 16.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (4 with >= 3 ms); entry frame 16.8 + next 5.8 (from the entry: 16.8, 5.8, 1.6, 0.2); rows composed per frame max 0
M book-scroll@x@r2: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M article-open@x@r2: worst 23.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (5 with >= 3 ms); entry frame 23.4 + next 3.0 (from the entry: 23.4, 3.0, 1.9, 1.9); rows composed per frame max 0
M news-fling@x@r2: worst 19.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 86 (6 with >= 3 ms); entry frame 11.3 + next 0.3 (from the entry: 11.3, 0.3, 0.7, 6.8); rows composed per frame max 0
M calendar-open@x@r2: worst 9.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 12 (3 with >= 3 ms); entry frame 9.0 + next 0.8 (from the entry: 9.0, 0.8, 0.6, 0.6); rows composed per frame max 0
M event-open@x@r2: worst 28.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 8 (4 with >= 3 ms); entry frame 28.4 + next 4.7 (from the entry: 28.4, 4.7, 3.5, 4.9); rows composed per frame max 0
M gallery-open@x@r2: worst 16.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 16.6 + next 0.9 (from the entry: 16.6, 0.9, 1.0, 1.1); rows composed per frame max 0
M album-open@x@r2: worst 23.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 13 (7 with >= 3 ms); entry frame 22.5 + next 2.5 (from the entry: 22.5, 2.5, 5.3, 6.0); rows composed per frame max 0
M photo-open@x@r2: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 9 (3 with >= 3 ms); entry frame 9.5 + next 5.0 (from the entry: 9.5, 5.0, 1.0, 0.5); rows composed per frame max 0
M photo-swipe@x@r2: worst 3.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M timeline-open@x@r2: worst 17.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 8.5 + next 1.6 (from the entry: 8.5, 1.6, 9.0, 2.5); rows composed per frame max 0
M timeline-fling@x@r2: worst 10.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 103 (13 with >= 3 ms); entry frame 10.9 + next 2.1 (from the entry: 10.9, 2.1, 4.0, 1.4); rows composed per frame max 0
M quiz-open@x@r2: worst 8.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 8.2 + next 0.9 (from the entry: 8.2, 0.9, 4.6, 6.2); rows composed per frame max 0
M quiz-answer@x@r2: worst 3.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@x@r2: worst 31.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 11 (2 with >= 3 ms); entry frame 31.4 + next 2.4 (from the entry: 31.4, 2.4, 1.0, 1.1); rows composed per frame max 0
M settings-open@x@r2: worst 26.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 12 (3 with >= 3 ms); entry frame 26.7 + next 1.3 (from the entry: 26.7, 1.3, 0.8, 5.1); rows composed per frame max 0
M settings-fling@x@r2: worst 24.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 112 (2 with >= 3 ms); entry frame 24.1 + next 1.2 (from the entry: 24.1, 1.2, 0.6, 0.5); rows composed per frame max 0
M my-fling@x@r2: worst 1.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 85 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@x@r2: worst 15.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 56 (4 with >= 3 ms); entry frame 15.4 + next 3.6 (from the entry: 15.4, 3.6, 1.1, 4.4); rows composed per frame max 0
M home-fling@base@r2: worst 27.9 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 89 (11 with >= 3 ms); entry frame 11.6 + next 0.7 (from the entry: 11.6, 0.7, 0.3, 0.4); rows composed per frame max 0
M book-open@base@r2: worst 7.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M book-scroll@base@r2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M article-open@base@r2: worst 17.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (5 with >= 3 ms); entry frame 17.7 + next 8.2 (from the entry: 17.7, 8.2, 2.1, 1.9); rows composed per frame max 0
M news-fling@base@r2: worst 25.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 102 (11 with >= 3 ms); entry frame 25.1 + next 0.8 (from the entry: 25.1, 0.8, 0.6, 0.4); rows composed per frame max 0
SKIP calendar-open@base@r2: no position
SKIP event-open@base@r2: no position
SKIP gallery-open@base@r2: no position
M timeline-open@base@r2: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 12.2 + next 2.4 (from the entry: 12.2, 2.4, 5.9, 1.3); rows composed per frame max 0
M timeline-fling@base@r2: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 114 (12 with >= 3 ms); entry frame 12.2 + next 7.0 (from the entry: 12.2, 7.0, 5.1, 6.4); rows composed per frame max 0
M quiz-open@base@r2: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 14.1 + next 5.3 (from the entry: 14.1, 5.3, 0.6, 0.0); rows composed per frame max 0
M quiz-answer@base@r2: worst 3.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@base@r2: worst 11.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (2 with >= 3 ms); entry frame 11.9 + next 2.3 (from the entry: 11.9, 2.3, 1.1, 1.7); rows composed per frame max 0
M settings-open@base@r2: worst 23.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (2 with >= 3 ms); entry frame 23.4 + next 1.4 (from the entry: 23.4, 1.4, 1.5, 1.9); rows composed per frame max 0
M settings-fling@base@r2: worst 39.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 105 (3 with >= 3 ms); entry frame 39.0 + next 1.2 (from the entry: 39.0, 1.2, 0.6, 0.5); rows composed per frame max 0
M my-fling@base@r2: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 86 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@base@r2: worst 16.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 73 (1 with >= 3 ms); entry frame 16.0 + next 1.9 (from the entry: 16.0, 1.9, 1.3, 1.6); rows composed per frame max 0
## P3. Round 3: per build a new process; Home fling, book, article, News fling, calendar, event, gallery → album → photo, timeline, quiz, „Дари спомен“, settings, Моето, Още
M home-fling@base@r3: worst 9.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 97 (11 with >= 3 ms); entry frame 9.3 + next 1.1 (from the entry: 9.3, 1.1, 0.6, 0.0); rows composed per frame max 0
M book-open@base@r3: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (7 with >= 3 ms); entry frame 12.8 + next 8.4 (from the entry: 12.8, 8.4, 3.0, 5.3); rows composed per frame max 0
M book-scroll@base@r3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M article-open@base@r3: worst 28.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 11 (5 with >= 3 ms); entry frame 28.1 + next 2.7 (from the entry: 28.1, 2.7, 2.6, 1.9); rows composed per frame max 0
M news-fling@base@r3: worst 20.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 99 (11 with >= 3 ms); entry frame 16.4 + next 0.8 (from the entry: 16.4, 0.8, 0.7, 0.3); rows composed per frame max 0
SKIP calendar-open@base@r3: no position
SKIP event-open@base@r3: no position
SKIP gallery-open@base@r3: no position
M timeline-open@base@r3: worst 15.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 13.4 + next 2.3 (from the entry: 13.4, 2.3, 15.0, 1.2); rows composed per frame max 0
M timeline-fling@base@r3: worst 10.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 122 (9 with >= 3 ms); entry frame 8.7 + next 0.8 (from the entry: 8.7, 0.8, 10.0, 6.6); rows composed per frame max 0
M quiz-open@base@r3: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 8 (3 with >= 3 ms); entry frame 10.3 + next 0.8 (from the entry: 10.3, 0.8, 4.2, 0.6); rows composed per frame max 0
M quiz-answer@base@r3: worst 3.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@base@r3: worst 17.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (3 with >= 3 ms); entry frame 17.2 + next 2.2 (from the entry: 17.2, 2.2, 1.5, 1.0); rows composed per frame max 0
M settings-open@base@r3: worst 54.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 12 (3 with >= 3 ms); entry frame 54.4 + next 1.3 (from the entry: 54.4, 1.3, 1.1, 6.8); rows composed per frame max 0
M settings-fling@base@r3: worst 37.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 104 (2 with >= 3 ms); entry frame 37.1 + next 1.1 (from the entry: 37.1, 1.1, 0.7, 0.6); rows composed per frame max 0
M my-fling@base@r3: worst 7.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 98 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@base@r3: worst 0.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 1 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0 [no input slice: from the trace start]
MEM pf-base-after-walk (raw) PSS=84522KB  Java=12460KB  Native=33972KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=1)  RSS=170680KB  Views=11 Activities=1
MEM pf-base-after-walk (trimmed) PSS=90802KB  Java=13564KB  Native=33976KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=5)  RSS=177660KB  Views=11 Activities=1
M home-fling@x@r3: worst 14.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 101 (4 with >= 3 ms); entry frame 10.7 + next 1.5 (from the entry: 10.7, 1.5, 0.6, 1.1); rows composed per frame max 0
  (no catalogue results: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам)
SKIP book-open@x@r3: no position
SKIP article-open@x@r3: no position
M news-fling@x@r3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 59 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
SKIP calendar-open@x@r3: no position
SKIP event-open@x@r3: no position
SKIP gallery-open@x@r3: no position
M timeline-open@x@r3: worst 14.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 14.3 + next 2.3 (from the entry: 14.3, 2.3, 8.4, 1.3); rows composed per frame max 0
M timeline-fling@x@r3: worst 16.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 108 (13 with >= 3 ms); entry frame 16.0 + next 5.0 (from the entry: 16.0, 5.0, 1.3, 1.1); rows composed per frame max 0
M quiz-open@x@r3: worst 10.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 8 (3 with >= 3 ms); entry frame 10.1 + next 0.8 (from the entry: 10.1, 0.8, 3.7, 0.6); rows composed per frame max 0
M quiz-answer@x@r3: worst 3.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@x@r3: worst 13.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 11 (3 with >= 3 ms); entry frame 13.5 + next 5.3 (from the entry: 13.5, 5.3, 1.1, 1.0); rows composed per frame max 0
M settings-open@x@r3: worst 20.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 11 (5 with >= 3 ms); entry frame 20.8 + next 1.1 (from the entry: 20.8, 1.1, 1.2, 3.0); rows composed per frame max 0
M settings-fling@x@r3: worst 10.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 92 (1 with >= 3 ms); entry frame 10.2 + next 1.3 (from the entry: 10.2, 1.3, 0.2, 0.3); rows composed per frame max 0
M my-fling@x@r3: worst 3.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 96 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@x@r3: worst 21.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 77 (3 with >= 3 ms); entry frame 21.5 + next 3.4 (from the entry: 21.5, 3.4, 1.2, 1.3); rows composed per frame max 0
MEM pf-x-after-walk (raw) PSS=81676KB  Java=14064KB  Native=28200KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=168604KB  Views=17 Activities=1
MEM pf-x-after-walk (trimmed) PSS=87480KB  Java=14640KB  Native=28144KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=175000KB  Views=11 Activities=1
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | rows composed in the worst frame (median) | CPU of all frames, median
---|---|---|---|---|---|---|---|---|---
home-fling | base | 3 | 27.9 / 28.9 / 49.6 | 9.3 | 1.1 | 2 | 1 | 0 | 144
home-fling | x | 3 | 14.4 / 12.8 / 14.7 | 10.7 | 1.5 | 0 | 0 | 0 | 97
book-open | base | 3 | 12.8 / 16.8 / 30.0 | 12.8 | 4.7 | 1 | 0 | 0 | 54
book-open | x | 1 | 16.8 / 16.8 / 16.8 | 16.8 | 5.8 | 0 | 0 | 0 | 44
book-scroll | base | 3 | 0.3 / 0.3 / 0.4 | 0.0 | 0.0 | 0 | 0 | 0 | 4
book-scroll | x | 1 | 0.9 / 0.9 / 0.9 | 0.0 | 0.0 | 0 | 0 | 0 | 5
article-open | base | 3 | 22.0 / 22.6 / 28.1 | 22.0 | 3.4 | 1 | 0 | 0 | 56
article-open | x | 1 | 23.4 / 23.4 / 23.4 | 23.4 | 3.0 | 0 | 0 | 0 | 53
news-fling | base | 3 | 22.0 / 22.7 / 25.1 | 18.3 | 0.8 | 1 | 0 | 0 | 137
news-fling | x | 3 | 0.3 / 6.7 / 19.6 | 0.0 | 0.0 | 0 | 0 | 0 | 7
timeline-open | base | 3 | 15.0 / 20.4 / 34.0 | 13.4 | 2.3 | 1 | 1 | 0 | 49
timeline-open | x | 3 | 17.3 / 16.6 / 18.2 | 14.3 | 1.6 | 0 | 0 | 0 | 51
timeline-fling | base | 3 | 12.2 / 12.1 / 14.0 | 12.2 | 7.0 | 0 | 0 | 0 | 130
timeline-fling | x | 3 | 10.9 / 11.2 / 16.0 | 10.9 | 2.1 | 0 | 0 | 0 | 123
quiz-open | base | 3 | 11.4 / 11.9 / 14.1 | 11.4 | 5.3 | 0 | 0 | 0 | 36
quiz-open | x | 3 | 9.5 / 9.3 / 10.1 | 9.5 | 0.9 | 0 | 0 | 0 | 26
quiz-answer | base | 3 | 3.4 / 3.4 / 3.6 | 0.0 | 0.0 | 0 | 0 | 0 | 6
quiz-answer | x | 3 | 3.3 / 3.3 / 3.3 | 0.0 | 0.0 | 0 | 0 | 0 | 6
donate-open | base | 3 | 17.2 / 23.6 / 41.7 | 17.2 | 2.2 | 1 | 1 | 0 | 33
donate-open | x | 3 | 18.7 / 21.2 / 31.4 | 18.7 | 2.4 | 1 | 1 | 0 | 38
settings-open | base | 3 | 23.4 / 33.6 / 54.4 | 23.4 | 1.4 | 1 | 1 | 0 | 46
settings-open | x | 3 | 26.7 / 27.8 / 35.8 | 26.7 | 1.1 | 2 | 1 | 0 | 50
settings-fling | base | 3 | 39.0 / 38.5 / 39.4 | 39.0 | 1.1 | 3 | 3 | 0 | 80
settings-fling | x | 3 | 22.0 / 18.8 / 24.1 | 22.0 | 1.2 | 0 | 0 | 0 | 69
my-fling | base | 3 | 3.2 / 3.7 / 7.0 | 0.0 | 0.0 | 0 | 0 | 0 | 27
my-fling | x | 3 | 1.0 / 1.8 / 3.8 | 0.0 | 0.0 | 0 | 0 | 0 | 24
more-fling | base | 3 | 5.3 / 7.1 / 16.0 | 0.0 | 0.0 | 0 | 0 | 0 | 38
more-fling | x | 3 | 15.4 / 12.9 / 21.5 | 15.4 | 3.4 | 0 | 0 | 0 | 50
calendar-open | x | 1 | 9.0 / 9.0 / 9.0 | 9.0 | 0.8 | 0 | 0 | 0 | 25
event-open | x | 1 | 28.4 / 28.4 / 28.4 | 28.4 | 4.7 | 1 | 0 | 0 | 48
gallery-open | x | 1 | 16.6 / 16.6 / 16.6 | 16.6 | 0.9 | 0 | 0 | 0 | 44
album-open | x | 1 | 23.2 / 23.2 / 23.2 | 22.5 | 2.5 | 0 | 0 | 0 | 75
photo-open | x | 1 | 9.5 / 9.5 / 9.5 | 9.5 | 5.0 | 0 | 0 | 0 | 24
photo-swipe | x | 1 | 3.8 / 3.8 / 3.8 | 0.0 | 0.0 | 0 | 0 | 0 | 11
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 15
contact sheets: 1 in sheets/
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5629', '8180', '10549', '12400', '17667']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 22
   skipped-frames events=22 max=94 total=1166
== Davey: 33
   davey events=33 max=2308ms median=1217ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## pf36x

```
part pf36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 5243 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~TVLDswfzT8aH7ujF-glUNA==/org.chyavorec.app-TOq2UydVI4G7hAPqDgxDwQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~Q5zOOiS3bZinRkGiO3nwdQ==/org.chyavorec.app.b-m0FxhvCmjlBDquMHeAN1KA==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3291 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~Q5zOOiS3bZinRkGiO3nwdQ==/org.chyavorec.app.b-m0FxhvCmjlBDquMHeAN1KA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
## P1. Round 1: per build a new process; Home fling, book, article, News fling, calendar, event, gallery → album → photo, timeline, quiz, „Дари спомен“, settings, Моето, Още
MEM pf-base-start (raw) PSS=65325KB  Java=7544KB  Native=20016KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=64)  RSS=167884KB  Views=8 Activities=1
MEM pf-base-start (trimmed) PSS=72275KB  Java=9380KB  Native=19968KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=64)  RSS=175328KB  Views=8 Activities=1
M home-fling@base@r1: worst 23.7 ms CPU (rows composed in it 0); frames >16 4, >25 0, >30 0 of 172 (27 with >= 3 ms); entry frame 11.7 + next 4.6 (from the entry: 11.7, 4.6, 4.0, 1.2); rows composed per frame max 0
  (no catalogue results: content-desc="Снимка 1 от 1 – 45-ти общински фолклорен събор на народното творчество „От Тимок до Вита“, село Черни Вит." content-desc="Затвори" text="1 / 1" co)
SKIP book-open@base@r1: no position
SKIP article-open@base@r1: no position
M news-fling@base@r1: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 134 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
SKIP calendar-open@base@r1: no position
SKIP event-open@base@r1: no position
SKIP gallery-open@base@r1: no position
M timeline-open@base@r1: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 67 (8 with >= 3 ms); entry frame 15.7 + next 15.6 (from the entry: 15.7, 15.6, 1.3, 1.2); rows composed per frame max 0
M timeline-fling@base@r1: worst 6.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 199 (16 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M quiz-open@base@r1: worst 6.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 34 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M quiz-answer@base@r1: worst 3.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@base@r1: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 15.9 + next 2.4 (from the entry: 15.9, 2.4, 2.3, 1.5); rows composed per frame max 0
M settings-open@base@r1: worst 31.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (4 with >= 3 ms); entry frame 31.3 + next 1.4 (from the entry: 31.3, 1.4, 1.3, 1.2); rows composed per frame max 0
M settings-fling@base@r1: worst 11.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 149 (4 with >= 3 ms); entry frame 11.2 + next 11.1 (from the entry: 11.2, 11.1, 3.7, 3.6); rows composed per frame max 0
M my-fling@base@r1: worst 4.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 147 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@base@r1: worst 13.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 136 (5 with >= 3 ms); entry frame 13.9 + next 2.7 (from the entry: 13.9, 2.7, 2.6, 1.4); rows composed per frame max 0
MEM pf-x-start (raw) PSS=67966KB  Java=9072KB  Native=20836KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=65)  RSS=175468KB  Views=8 Activities=1
MEM pf-x-start (trimmed) PSS=74370KB  Java=10460KB  Native=20808KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=64)  RSS=182420KB  Views=8 Activities=1
M home-fling@x@r1: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 146 (22 with >= 3 ms); entry frame 8.2 + next 5.2 (from the entry: 8.2, 5.2, 4.0, 3.9); rows composed per frame max 0
  (no catalogue results: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Режим за четене" text="Размер на шрифта" text="Аа" content-desc)
M book-open@x@r1: worst 3.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 12 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M book-scroll@x@r1: worst 1.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 36 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
SKIP article-open@x@r1: no position
M news-fling@x@r1: worst 0.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 0 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0 [no input slice: from the trace start]
SKIP calendar-open@x@r1: no position
SKIP event-open@x@r1: no position
SKIP gallery-open@x@r1: no position
M timeline-open@x@r1: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 61 (7 with >= 3 ms); entry frame 11.4 + next 1.8 (from the entry: 11.4, 1.8, 1.7, 0.7); rows composed per frame max 0
M timeline-fling@x@r1: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 198 (15 with >= 3 ms); entry frame 12.1 + next 12.0 (from the entry: 12.1, 12.0, 2.9, 2.8); rows composed per frame max 0
M quiz-open@x@r1: worst 6.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 38 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M quiz-answer@x@r1: worst 3.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@x@r1: worst 24.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 24.6 + next 2.3 (from the entry: 24.6, 2.3, 2.2, 0.8); rows composed per frame max 0
M settings-open@x@r1: worst 25.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 25.0 + next 1.7 (from the entry: 25.0, 1.7, 1.6, 1.2); rows composed per frame max 0
M settings-fling@x@r1: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 115 (6 with >= 3 ms); entry frame 10.8 + next 1.6 (from the entry: 10.8, 1.6, 1.5, 0.5); rows composed per frame max 0
M my-fling@x@r1: worst 4.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 138 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@x@r1: worst 17.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 97 (10 with >= 3 ms); entry frame 14.1 + next 3.6 (from the entry: 14.1, 3.6, 3.5, 1.5); rows composed per frame max 0
## P2. Round 2: per build a new process; Home fling, book, article, News fling, calendar, event, gallery → album → photo, timeline, quiz, „Дари спомен“, settings, Моето, Още
M home-fling@x@r2: worst 13.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 126 (15 with >= 3 ms); entry frame 10.9 + next 4.9 (from the entry: 10.9, 4.9, 1.8, 0.4); rows composed per frame max 0
M book-open@x@r2: worst 29.9 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 33 (4 with >= 3 ms); entry frame 29.9 + next 29.8 (from the entry: 29.9, 29.8, 2.6, 2.5); rows composed per frame max 0
M book-scroll@x@r2: worst 1.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M article-open@x@r2: worst 43.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (10 with >= 3 ms); entry frame 43.0 + next 10.8 (from the entry: 43.0, 10.8, 10.3, 7.9); rows composed per frame max 0
M news-fling@x@r2: worst 17.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 173 (19 with >= 3 ms); entry frame 14.5 + next 12.1 (from the entry: 14.5, 12.1, 12.1, 1.5); rows composed per frame max 0
SKIP calendar-open@x@r2: no position
SKIP event-open@x@r2: no position
SKIP gallery-open@x@r2: no position
M timeline-open@x@r2: worst 16.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 38 (6 with >= 3 ms); entry frame 15.0 + next 1.6 (from the entry: 15.0, 1.6, 1.5, 16.2); rows composed per frame max 0
M timeline-fling@x@r2: worst 12.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 186 (16 with >= 3 ms); entry frame 8.8 + next 0.8 (from the entry: 8.8, 0.8, 0.7, 1.4); rows composed per frame max 0
M quiz-open@x@r2: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (5 with >= 3 ms); entry frame 10.3 + next 1.6 (from the entry: 10.3, 1.6, 1.6, 9.8); rows composed per frame max 0
M quiz-answer@x@r2: worst 3.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@x@r2: worst 19.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 20 (5 with >= 3 ms); entry frame 19.9 + next 5.3 (from the entry: 19.9, 5.3, 5.2, 1.2); rows composed per frame max 0
M settings-open@x@r2: worst 29.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 19 (6 with >= 3 ms); entry frame 29.6 + next 1.7 (from the entry: 29.6, 1.7, 1.6, 1.4); rows composed per frame max 0
M settings-fling@x@r2: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 96 (8 with >= 3 ms); entry frame 9.5 + next 3.2 (from the entry: 9.5, 3.2, 3.1, 0.2); rows composed per frame max 0
M my-fling@x@r2: worst 16.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 159 (10 with >= 3 ms); entry frame 16.3 + next 16.3 (from the entry: 16.3, 16.3, 1.8, 1.7); rows composed per frame max 0
M more-fling@x@r2: worst 0.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 0 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0 [no input slice: from the trace start]
M home-fling@base@r2: worst 10.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 190 (5 with >= 3 ms); entry frame 8.7 + next 10.9 (from the entry: 8.7, 10.9, 10.8, 1.7); rows composed per frame max 0
  (no catalogue results: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам)
SKIP book-open@base@r2: no position
SKIP article-open@base@r2: no position
M news-fling@base@r2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 50 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
SKIP calendar-open@base@r2: no position
SKIP event-open@base@r2: no position
SKIP gallery-open@base@r2: no position
M timeline-open@base@r2: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (5 with >= 3 ms); entry frame 8.8 + next 8.7 (from the entry: 8.8, 8.7, 2.5, 2.4); rows composed per frame max 0
M timeline-fling@base@r2: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 192 (21 with >= 3 ms); entry frame 10.8 + next 10.7 (from the entry: 10.8, 10.7, 3.5, 3.5); rows composed per frame max 0
M quiz-open@base@r2: worst 7.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 14 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M quiz-answer@base@r2: worst 3.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 14 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@base@r2: worst 22.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (4 with >= 3 ms); entry frame 22.4 + next 2.6 (from the entry: 22.4, 2.6, 2.4, 1.9); rows composed per frame max 0
M settings-open@base@r2: worst 34.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 19 (5 with >= 3 ms); entry frame 34.7 + next 2.2 (from the entry: 34.7, 2.2, 2.1, 1.0); rows composed per frame max 0
M settings-fling@base@r2: worst 24.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 117 (4 with >= 3 ms); entry frame 24.9 + next 24.9 (from the entry: 24.9, 24.9, 0.9, 0.9); rows composed per frame max 0
M my-fling@base@r2: worst 4.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 134 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M more-fling@base@r2: worst 18.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 99 (4 with >= 3 ms); entry frame 18.3 + next 2.8 (from the entry: 18.3, 2.8, 2.7, 1.6); rows composed per frame max 0
## P3. Round 3: per build a new process; Home fling, book, article, News fling, calendar, event, gallery → album → photo, timeline, quiz, „Дари спомен“, settings, Моето, Още
M home-fling@base@r3: worst 14.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 185 (10 with >= 3 ms); entry frame 14.3 + next 14.2 (from the entry: 14.3, 14.2, 5.4, 5.2); rows composed per frame max 0
  (no catalogue results: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам)
SKIP book-open@base@r3: no position
SKIP article-open@base@r3: no position
M news-fling@base@r3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 50 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
SKIP calendar-open@base@r3: no position
SKIP event-open@base@r3: no position
SKIP gallery-open@base@r3: no position
M timeline-open@base@r3: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (5 with >= 3 ms); entry frame 9.7 + next 2.6 (from the entry: 9.7, 2.6, 2.5, 10.3); rows composed per frame max 0
M timeline-fling@base@r3: worst 10.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 197 (17 with >= 3 ms); entry frame 10.1 + next 9.9 (from the entry: 10.1, 9.9, 3.2, 3.1); rows composed per frame max 0
M quiz-open@base@r3: worst 22.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 22.2 + next 1.8 (from the entry: 22.2, 1.8, 1.7, 1.1); rows composed per frame max 0
M quiz-answer@base@r3: worst 3.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 14 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@base@r3: worst 26.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (3 with >= 3 ms); entry frame 26.9 + next 2.8 (from the entry: 26.9, 2.8, 2.8, 1.4); rows composed per frame max 0
M settings-open@base@r3: worst 28.9 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 21 (6 with >= 3 ms); entry frame 28.9 + next 28.8 (from the entry: 28.9, 28.8, 1.6, 1.5); rows composed per frame max 0
M settings-fling@base@r3: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 148 (4 with >= 3 ms); entry frame 9.6 + next 9.5 (from the entry: 9.6, 9.5, 1.2, 1.0); rows composed per frame max 0
M my-fling@base@r3: worst 16.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 160 (9 with >= 3 ms); entry frame 16.4 + next 16.3 (from the entry: 16.4, 16.3, 1.6, 1.5); rows composed per frame max 0
M more-fling@base@r3: worst 0.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 0 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0 [no input slice: from the trace start]
MEM pf-base-after-walk (raw) PSS=69391KB  Java=7612KB  Native=23348KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=75)  RSS=180952KB  Views=11 Activities=1
MEM pf-base-after-walk (trimmed) PSS=76930KB  Java=10092KB  Native=23340KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=75)  RSS=189068KB  Views=11 Activities=1
M home-fling@x@r3: worst 19.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 152 (15 with >= 3 ms); entry frame 13.9 + next 0.3 (from the entry: 13.9, 0.3, 0.2, 0.7); rows composed per frame max 0
  (no catalogue results: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Режим за четене" text="Размер на шрифта" text="Аа" content-desc)
M book-open@x@r3: worst 3.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 13 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M book-scroll@x@r3: worst 4.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 35 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
SKIP article-open@x@r3: no position
M news-fling@x@r3: worst 0.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 0 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0 [no input slice: from the trace start]
SKIP calendar-open@x@r3: no position
SKIP event-open@x@r3: no position
SKIP gallery-open@x@r3: no position
M timeline-open@x@r3: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (7 with >= 3 ms); entry frame 9.5 + next 1.7 (from the entry: 9.5, 1.7, 1.6, 8.4); rows composed per frame max 0
M timeline-fling@x@r3: worst 12.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 187 (13 with >= 3 ms); entry frame 10.8 + next 10.7 (from the entry: 10.8, 10.7, 12.3, 12.2); rows composed per frame max 0
M quiz-open@x@r3: worst 4.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M quiz-answer@x@r3: worst 3.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 14 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0
M donate-open@x@r3: worst 15.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (3 with >= 3 ms); entry frame 15.3 + next 5.0 (from the entry: 15.3, 5.0, 4.9, 1.6); rows composed per frame max 0
M settings-open@x@r3: worst 47.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (3 with >= 3 ms); entry frame 47.4 + next 1.5 (from the entry: 47.4, 1.5, 1.4, 1.0); rows composed per frame max 0
M settings-fling@x@r3: worst 18.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 129 (3 with >= 3 ms); entry frame 18.3 + next 18.2 (from the entry: 18.3, 18.2, 1.3, 1.2); rows composed per frame max 0
M my-fling@x@r3: worst 15.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 161 (6 with >= 3 ms); entry frame 15.4 + next 15.3 (from the entry: 15.4, 15.3, 1.5, 1.4); rows composed per frame max 0
M more-fling@x@r3: worst 0.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 0 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); rows composed per frame max 0 [no input slice: from the trace start]
MEM pf-x-after-walk (raw) PSS=77083KB  Java=7448KB  Native=29936KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=75)  RSS=188592KB  Views=11 Activities=1
MEM pf-x-after-walk (trimmed) PSS=84616KB  Java=9932KB  Native=29940KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=75)  RSS=196644KB  Views=11 Activities=1
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | rows composed in the worst frame (median) | CPU of all frames, median
---|---|---|---|---|---|---|---|---|---
home-fling | base | 3 | 14.3 / 16.3 / 23.7 | 11.7 | 10.9 | 0 | 0 | 0 | 203
home-fling | x | 3 | 14.1 / 15.8 / 19.8 | 10.9 | 4.9 | 0 | 0 | 0 | 201
news-fling | base | 3 | 0.4 / 2.8 / 7.7 | 0.0 | 0.0 | 0 | 0 | 0 | 10
news-fling | x | 3 | 0.0 / 5.9 / 17.8 | 0.0 | 0.0 | 0 | 0 | 0 | 0
timeline-open | base | 3 | 10.8 / 12.3 / 15.7 | 9.7 | 8.7 | 0 | 0 | 0 | 77
timeline-open | x | 3 | 11.4 / 12.4 / 16.2 | 11.4 | 1.7 | 0 | 0 | 0 | 95
timeline-fling | base | 3 | 10.1 / 9.1 / 10.8 | 10.1 | 9.9 | 0 | 0 | 0 | 212
timeline-fling | x | 3 | 12.3 / 12.3 / 12.5 | 10.8 | 10.7 | 0 | 0 | 0 | 228
quiz-open | base | 3 | 7.8 / 12.2 / 22.2 | 0.0 | 0.0 | 0 | 0 | 0 | 47
quiz-open | x | 3 | 6.9 / 7.3 / 10.3 | 0.0 | 0.0 | 0 | 0 | 0 | 50
quiz-answer | base | 3 | 3.5 / 3.5 / 3.7 | 0.0 | 0.0 | 0 | 0 | 0 | 9
quiz-answer | x | 3 | 3.2 / 3.3 / 3.4 | 0.0 | 0.0 | 0 | 0 | 0 | 8
donate-open | base | 3 | 22.4 / 21.7 / 26.9 | 22.4 | 2.6 | 1 | 0 | 0 | 51
donate-open | x | 3 | 19.9 / 19.9 / 24.6 | 19.9 | 5.0 | 0 | 0 | 0 | 52
settings-open | base | 3 | 31.3 / 31.6 / 34.7 | 31.3 | 2.2 | 4 | 2 | 0 | 72
settings-open | x | 3 | 29.6 / 34.0 / 47.4 | 29.6 | 1.7 | 2 | 1 | 0 | 63
settings-fling | base | 3 | 11.2 / 15.2 / 24.9 | 11.2 | 11.1 | 0 | 0 | 0 | 95
settings-fling | x | 3 | 10.8 / 12.9 / 18.3 | 10.8 | 3.2 | 0 | 0 | 0 | 82
my-fling | base | 3 | 4.4 / 8.3 / 16.4 | 0.0 | 0.0 | 0 | 0 | 0 | 75
my-fling | x | 3 | 15.4 / 12.1 / 16.3 | 15.4 | 15.3 | 0 | 0 | 0 | 107
more-fling | base | 3 | 13.9 / 10.7 / 18.3 | 13.9 | 2.7 | 0 | 0 | 0 | 107
more-fling | x | 3 | 0.0 / 5.7 / 17.2 | 0.0 | 0.0 | 0 | 0 | 0 | 0
book-open | x | 3 | 3.0 / 12.0 / 29.9 | 0.0 | 0.0 | 2 | 0 | 0 | 18
book-scroll | x | 3 | 1.1 / 2.0 / 4.0 | 0.0 | 0.0 | 0 | 0 | 0 | 20
article-open | x | 1 | 43.0 / 43.0 / 43.0 | 43.0 | 10.8 | 1 | 1 | 0 | 114
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 8
contact sheets: 2 in sheets/
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4254', '6007', '8280', '10098', '14970']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 27
   skipped-frames events=27 max=140 total=1199
== Davey: 60
   davey events=60 max=2567ms median=921ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## robust

```
part robust; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4087 ms
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
## RB. Rotation (portrait → landscape → portrait) and process death (Home, am kill, launcher) on every tab and the deep screens
ROT home: pid 5278→5278 (same); landscape: kept 61% of 23 texts; lost e.g. ['Всички', 'КАЛЕНДАР', 'Контакти', 'Моите книги']; back to portrait: kept 87% of 23 texts; lost e.g. ['БИБЛИОТЕКА', '· 11 ноември 2026', 'Четем заедно – мъдростта на по']
PROCDEATH home: killed yes; new pid 8303; restored: kept 87% of 23 texts; lost e.g. ['БИБЛИОТЕКА', '· 11 ноември 2026', 'Четем заедно – мъдростта на по']; front app
ROT catalog: pid 8303→8303 (same); landscape: kept 65% of 37 texts; lost e.g. ['Белият пътя', 'Белият дома', 'Ключова дума', 'Елена Русева']; back to portrait: kept 100% of 37 texts
PROCDEATH catalog: killed yes; new pid 8810; restored: kept 100% of 37 texts; front app
ROT my: pid 8810→8810 (same); landscape: kept 78% of 18 texts; lost e.g. ['Известия', 'Моето членство', 'Статус и валидност', 'Кои да получаваш: срокове, съб']; back to portrait: kept 100% of 18 texts
PROCDEATH my: killed yes; new pid 9147; restored: kept 100% of 18 texts; front app
ROT news: pid 9147→9147 (same); landscape: kept 68% of 19 texts; lost e.g. ['СЪБИТИЕ  ·  20 ноември 2026', 'БИБЛИОТЕКА  ·  25 ноември 2026', 'Деня на християнското семейств', 'Запази: Деня на християнското ']; back to portrait: kept 100% of 19 texts
PROCDEATH news: killed yes; new pid 9436; restored: kept 100% of 19 texts; front app
ROT more: pid 9436→9436 (same); landscape: kept 79% of 24 texts; lost e.g. ['Контакти', 'ЗАНИМАНИЯ', 'Документи и архив', 'Адрес, телефон, местоположение']; back to portrait: kept 100% of 24 texts
PROCDEATH more: killed yes; new pid 9966; restored: kept 100% of 24 texts; front app
ROT calendar: pid 9966→9966 (same); landscape: kept 74% of 27 texts; lost e.g. ['ЯНУ', 'Игнажден', 'Никулден', 'Богоявление']; back to portrait: kept 100% of 27 texts
PROCDEATH calendar: killed yes; new pid 10270; restored: kept 100% of 27 texts; front app
ROT book: pid 10270→10270 (same); landscape: kept 38% of 26 texts; lost e.g. ['Вид', 'Език', 'Отдел', 'книга']; back to portrait: kept 96% of 26 texts; lost e.g. ['Последна синхронизация: Преди ']
PROCDEATH book: killed yes; new pid 10537; restored: kept 96% of 26 texts; lost e.g. ['Последна синхронизация: Преди ']; front app
ROT want: pid 10537→10537 (same); landscape: kept 100% of 9 texts; back to portrait: kept 100% of 9 texts
PROCDEATH want: killed yes; new pid 10955; restored: kept 100% of 9 texts; front app
ROT article: pid 10955→10955 (same); landscape: kept 78% of 9 texts; lost e.g. ['СЪБИТИЕ  ·  25 юли 2026', 'Групата за народни танци при Н']; back to portrait: kept 100% of 9 texts
PROCDEATH article: killed yes; new pid 11285; restored: kept 100% of 9 texts; front app
ROT event: pid 11285→11285 (same); landscape: kept 73% of 11 texts; lost e.g. ['Маршрут', 'Напомни ми', 'Добави в календара']; back to portrait: kept 100% of 11 texts
PROCDEATH event: killed yes; new pid 11729; restored: kept 100% of 11 texts; front app
ROT gallery: pid 11729→11729 (same); landscape: kept 83% of 12 texts; lost e.g. ['Село Яворец', 'Природата край Яворец']; back to portrait: kept 100% of 12 texts
PROCDEATH gallery: killed yes; new pid 12165; restored: kept 100% of 12 texts; front app
ROT album: pid 12165→12165 (same); landscape: kept 100% of 12 texts; back to portrait: kept 100% of 12 texts
PROCDEATH album: killed yes; new pid 12643; restored: kept 100% of 12 texts; front app
ROT viewer: pid 12643→12643 (same); landscape: kept 100% of 5 texts; back to portrait: kept 100% of 5 texts
PROCDEATH viewer: killed yes; new pid 13142; restored: kept 60% of 5 texts; lost e.g. ['1 / 9', 'Снимка 1 от 9']; front app
ROT settings: pid 13142→13142 (same); landscape: kept 59% of 17 texts; lost e.g. ['УИДЖЕТИ', 'ИЗВЕСТИЯ', 'Добави „Книга на деня“', 'Добави уиджета „Читалище Яворе']; back to portrait: kept 100% of 17 texts
PROCDEATH settings: killed yes; new pid 13600; restored: kept 100% of 17 texts; front app
ROT diagnostics: pid 13600→13600 (same); landscape: kept 52% of 23 texts; lost e.g. ['Насечени кадри по екрани', 'my: 10,2 % от 59 кадъра · най-', 'album: 6,3 % от 48 кадъра · на', 'gallery: 6,8 % от 74 кадъра · ']; back to portrait: kept 100% of 23 texts
PROCDEATH diagnostics: killed yes; new pid 14341; restored: kept 83% of 23 texts; lost e.g. ['Студен старт · 14', 'more: 10,6 % от 113 кадъра · н', 'Първи кадър: медиана 2407 мс, ', 'CPU време на кадъра (без видео']; front app
ROT card: pid 14341→14341 (same); landscape: kept 36% of 14 texts; lost e.g. ['Промени', 'Премахни', 'Покажи картата', 'Не предлагай отново']; back to portrait: kept 100% of 14 texts
PROCDEATH card: killed yes; new pid 14682; restored: kept 100% of 14 texts; front app
ROT search: pid 14682→14682 (same); landscape: kept 58% of 33 texts; lost e.g. ['НОВИНИ', 'СЪБИТИЯ', 'Белият морето', 'Белият зимата']; back to portrait: kept 100% of 33 texts
PROCDEATH search: killed yes; new pid 15104; restored: kept 76% of 33 texts; lost e.g. ['НОВИНИ', 'СЪБИТИЯ', 'Белият морето', 'Георги Раковски']; front app
ROT surprise: pid 15104→15104 (same); landscape: kept 100% of 4 texts; back to portrait: kept 100% of 4 texts
PROCDEATH surprise: killed yes; new pid 15545; restored: kept 100% of 4 texts; front app
ROT contacts: pid 15545→15545 (same); landscape: kept 52% of 27 texts; lost e.g. ['В интернет', 'Работно време', 'Неделя: Почивен ден', 'Събота: Почивен ден']; back to portrait: kept 100% of 27 texts
PROCDEATH contacts: killed yes; new pid 15897; restored: kept 100% of 27 texts; front app
ROT documents: pid 15897→15897 (same); landscape: kept 75% of 16 texts; lost e.g. ['Устав', 'Отвори с приложение за PDF: Ус', 'Учредителни документи · 30.04.', 'Уставът представлява основният']; back to portrait: kept 100% of 16 texts
PROCDEATH documents: killed yes; new pid 16210; restored: kept 100% of 16 texts; front app
## RB2. Process death, back from Recents (article, viewer)
PD book before: book title kept; back button yes
PROCDEATH book (recents): killed yes; ; restored: book title kept; back button yes
## RB3. Totals
ROT not fully kept (<90%): ROT home 
PROCDEATH not fully restored (<90%): PROCDEATH home PROCDEATH viewer PROCDEATH diagnostics PROCDEATH search PROCDEATH book (recents) 
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 20 | Първи кадър: медиана 2231 мс, последен 2228 мс | Пълно показване: медиана 8128 мс, последно 12003 мс | Насечени кадри по екрани | more: 9,7 % от 165 кадъра · най-бавен 1450 мс | CPU време на кадъра 
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 20" text="Първи кадър: медиана 2231 мс, последен 2228 мс" text="Пълно показване: медиана 8128 мс, последно 12003 мс" text="Насечени кадри по екрани" text="more: 9,7 % от 165 кадъра · най-бавен 1450 мс" text="CPU време на кадъра (без видеокартата): средно 295 мс, най-бавен 1732 мс" text="my: 9,0 % от 67 кадъра · най-бавен 1495 мс" text="CPU време на кадъра (без видеокартата): средно 406 мс, най-бавен 1849 мс" text="gallery: 6,8 % от 74 кадъра · най-бавен 816 мс" text="CPU време на кадъра (без в
APP W/E lines (pids ['5278', '8303', '8810', '9147', '9436', '9966', '10270', '10537', '10955', '11285', '11729', '12165', '12643', '13142', '13600', '14341', '14682', '15104', '15545', '15897', '16210', '16421']): 236 in 14 groups
      67  E/OpenGLRenderer: Unable to match the desired swap behavior.
      25  W/Parcel: Expecting binder but got null!
      25  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      25  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      22  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      22  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
      22  W/Gralloc4: allocator #.x is not supported
      12  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
      10  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       2  W/RemoteInputConnectionImpl: clearMetaKeyStates on inactive InputConnection
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#c#aa-#a#-#fa-#-#b#b#, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner arch_disk_io_# (#) at android.database.sqlite.SQLiteConnection android.data
       1  W/RemoteInputConnectionImpl: setComposingRegion on inactive InputConnection
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.k()(r#-map-id-aca#eab#aedba#ac#b
contact sheets: 10 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5278', '8303', '8810', '9147', '9436', '9966', '10270', '10537', '10955', '11285', '11729', '12165', '12643', '13142', '13600', '14341', '14682', '15104', '15545', '15897', '16210', '16421']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 102
   skipped-frames events=102 max=174 total=4885
== Davey: 217
   davey events=217 max=3527ms median=966ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## smk33

```
part smk33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3169 ms
## S1-light. Main screens, timeline (scroll + scrubber drag), quiz to 5/5, event, „Дари спомен“, share, settings (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP light/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP light/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Сканирай · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP light/03-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP light/04-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP light/05-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP light/05b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Снимки от сайта · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · Контакти · Адрес, телефон, местоположен
CAP light/10-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
TIMELINE light top: first=1900 min=1900 max=1922 n=13; text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. Успехът на пиесата „Левски“ ги навежда на мисълта да основат читалище „Васил Левски“. Петко Владов дарява първите книги." content-desc="1900. Театрален кръжец и зараждане на идеята" content-desc="1909. Организирано читалищно дело. Влади Илиев, Христо Лалев и Недко Станчев поставят по-трайно начало. Дарени 50–60 тома, по-късно още 25–30. Библиотеката е в дома на Хр. Лалев." content-desc="1909. Организирано читалищно дело" content-desc="1912–1918. Прек
CAP light/10b-timeline-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | 1923–1924. Устав и държавно  · Устав и държавно признание · Уставът е приет на 22 януари · 1927. Въздържателно дружеств · Въздържателно дружество „Бор · 1927. Въздържателно дружеств
TIMELINE light after 3 swipes: first=1923 min=1920 max=1947 n=15; content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." text="Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." content-desc="1927. Въздържателно дружество „Борба“. Основано от активни читалищни дейци с председател Илия Христов. Беседи, реферати и театрални постановки." content-desc="1927. Въздържателно дружество „Борба“" content-desc="1934. Първият р
TL-DRAG light thumb at 44 dp below the list top (x=68 y=411, list 296..2337): before [first=1900 min=1900 max=1922 n=13] after [first=1922 min=1920 max=1936 n=16]
TL-DRAG light: scrubber CAUGHT (list jumped 1900 → 1922) ; FATAL(any process)=0 of the app=0 ANR=0
QUIZ learn-light q1: WRONG	Първият радиоапарат в селото; content-desc="Избродирай отговорите. 0 верни от 1 отговорени, общо 5 въпроса" 
QUIZ learn-light q2: WRONG	Июн Ли; content-desc="Избродирай отговорите. 0 верни от 2 отговорени, общо 5 въпроса" 
QUIZ learn-light q3: WRONG	Възстановяване и официално учредяване; content-desc="Избродирай отговорите. 0 верни от 3 отговорени, общо 5 въпроса" 
QUIZ learn-light q4: RIGHT; content-desc="Избродирай отговорите. 1 верни от 4 отговорени, общо 5 въпроса" 
QUIZ learn-light q5: WRONG	Театрален кръжец и зараждане на идеята; content-desc="Избродирай отговорите. 1 верни от 5 отговорени, общо 5 въпроса" 
QUIZ learn-light result: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ answers learned: Първият радиоапарат в селото|Июн Ли|Възстановяване и официално учредяване|Дъщерята на пеперудите|Театрален кръжец и зараждане на идеята|
QUIZ r5-light q1: RIGHT; content-desc="Избродирай отговорите. 1 верни от 1 отговорени, общо 5 въпроса" 
QUIZ r5-light q2: RIGHT; content-desc="Избродирай отговорите. 2 верни от 2 отговорени, общо 5 въпроса" 
QUIZ r5-light q3: RIGHT; content-desc="Избродирай отговорите. 3 верни от 3 отговорени, общо 5 въпроса" 
QUIZ r5-light q4: RIGHT; content-desc="Избродирай отговорите. 4 верни от 4 отговорени, общо 5 въпроса" 
QUIZ r5-light q5: answer at [540 1050]; band label bounds []; next button y 2226; animator_duration_scale=1 transition=1 window=1
REC q5-r5-light (emu): marker 1535 ms after the recording start; 131 frames at 20/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
W25 log after the 5th answer (r5-light; times from the marker just before 'input tap'):
CFTIME q5-r5-light: cftime: 131 frames at 20/s; band 75-91% of the height; transient saturated points outside the band per frame: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 31, 31, 31, 31, 31, 31, 31, 31, 138, 137, 136, 76, 77, 77, 79, 41, 39, 39, 0, 0, 0, 0, 3, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0] cftime: tap response at frame #15; first confetti frame #47 = 1600 ms after it (±50 ms); peak #55 (138 points, 2000 ms); last #64 (2450 ms); frames with confetti 18 cftime: first confetti frame spans 71-72% of the height (band top 75%); highest point in the first 4 confetti frames 71%; starts ABOVE the band 
FRAMES q5-r5-light: confetti-like new saturated points outside the band, per frame (level at the end 5167; peak #62 = 5347; frames with >=6: 117, first #15, last #131): [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 5053, 5055, 5055, 5055, 5053, 5053, 5059, 5063, 5063, 5061, 5061, 5061, 5104, 5106, 5104, 5138, 5139, 5139, 5138, 5150, 5148, 5149, 5150, 5156, 5157, 5157, 5156, 5158, 5159, 5161, 5161, 5161, 5195, 5195, 5191, 5191, 5194, 5196, 5194, 5191, 5301, 5301, 5300, 5248, 5249, 5249, 5256, 5347, 5343, 5342, 5122, 51 vertical span of those points: 43-95% 43-95% 43-95% 43-95% 43-95% 43-95% 43-95% 43-95% 43-95% 43-95% 43-95% 43-95% 
QUIZ r5-light q5: RIGHT; content-desc="Шевицата е цяла!. 5 верни от 5 отговорени, общо 5 въпроса" 
QUIZ r5-light result: text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ light after the 5/5 pass: text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="Контакти" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" 
REC ev-open-light (emu): marker 1530 ms after the recording start; 51 frames at 20/s from 0.5 s before the marker (the tap itself needs ~0.3-1 s to arrive)
CAP light/20-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT light back from the leaf: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" 
CALENDAR light: fg android/com.android.internal.app.ResolverActivity; helper: 
CAP light/20c-event-after-calendar: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT light after the calendar: ''; content-desc="Вторник, 1 декември 2026, след 2 дни, Отворено в календара" text="Световен ден за борба срещу СПИН" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, пл. 
CAP light/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP light/30b-donate-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
CAP light/30c-donate-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката · Кога (приблизително) · Къде
DONATE light: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE light picker: fg com.google.android.providers.media.module/com.android.providers.media.photopicker.PhotoPickerActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 6:53:31 PM" content-desc="Photo taken on Nov 29, 2026, 6:47:59 PM" content-desc="Cancel" 
DONATE light after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP light/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
SHARE: test photo 190442 B → content://media/external/images/media/1000000020
## SH-light. Sharing a photo to the app (ACTION_SEND image/jpeg, EXTRA_STREAM content://media/external/images/media/1000000020)
SHARE am start (cold, --grant-read-uri-permission): Status: ok TotalTime: 2056 
CAP light/31-shared-light-am: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · 1 снимка не се прочете · ЗА СНИМКИТЕ
SHARE light-am: front app; donate screen yes; PHOTO none; count ''; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="1 снимка не се прочете" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="С; FATAL(any process)=0 of the app=0 ANR=0
SHARE helper: uri=content://media/external/images/media/1000000020 pkg=org.chyavorec.app helper-read=190442 started
CAP light/31-shared-light-helper: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · Снимка 1 · Махни снимка 1 · Добави още · 1 от 10
SHARE light-helper: front app; donate screen yes; PHOTO SHOWN; count 'text="1 от 10"'; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" content-desc="Снимка 1" content-desc="Махни снимка 1" content-desc="Добави още" text="1 от 10" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" ; FATAL(any process)=0 of the app=0 ANR=0
CAP light/31b-shared-scrolled: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Снимка 1 · Махни снимка 1 · Добави още · 1 от 10 · ЗА СНИМКИТЕ · Кой е на снимката
SHARE am start WITHOUT a read grant (warm): Status: ok 
CAP light/31-shared-light-nogrant: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · Снимка 1 · Махни снимка 1 · Добави още · 1 от 10
SHARE light-nogrant: front app; donate screen yes; PHOTO SHOWN; count 'text="1 от 10"'; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" content-desc="Снимка 1" content-desc="Махни снимка 1" content-desc="Добави още" text="1 от 10" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" ; FATAL(any process)=0 of the app=0 ANR=0
CAP light/40-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP light/40b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP light/40c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
SMOKE light: FATAL(any process)=0 of the app=0 ANR=0; app process 11848
## S2-dark. Dark theme (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP dark/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP dark/01b-home-2: targets=17 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Последни новини · Сканирай · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР
CAP dark/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP dark/03-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP dark/04-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/05-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP dark/05b-more-2: targets=16 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=24 ellipsized=0 | Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · Контакти · Адрес, телефон, местоположен · ЗАНИМАНИЯ
CAP dark/10-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
TIMELINE dark top: first=1900 min=1900 max=1922 n=13; text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. Успехът на пиесата „Левски“ ги навежда на мисълта да основат читалище „Васил Левски“. Петко Владов дарява първите книги." content-desc="1900. Театрален кръжец и зараждане на идеята" content-desc="1909. Организирано читалищно дело. Влади Илиев, Христо Лалев и Недко Станчев поставят по-трайно начало. Дарени 50–60 тома, по-късно още 25–30. Библиотеката е в дома на Хр. Лалев." content-desc="1909. Организирано читалищно дело" content-desc="1912–1918. Прек
CAP dark/10b-timeline-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 17 дек. 1922. Възстановяване · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание · Уставът е приет на 22 януари · 1927. Въздържателно дружеств
TIMELINE dark after 3 swipes: first=1922 min=1920 max=1947 n=18; content-desc="17 дек. 1922. Възстановяване и официално учредяване. Дейността се възобновява под името НЧ „Васил Левски“. По инициатива на Христо Лалев читалището се отделя в самостоятелна институция, настанена в Общината." content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." text="1923–1924" text="Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." c
TL-DRAG dark thumb at 44 dp below the list top (x=68 y=411, list 296..2337): before [first=1900 min=1900 max=1922 n=13] after [first=1923 min=1920 max=1947 n=17]
TL-DRAG dark: scrubber CAUGHT (list jumped 1900 → 1923) ; FATAL(any process)=0 of the app=0 ANR=0
QUIZ: no question: text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
CAP dark/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
DONATE dark: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE dark picker: fg com.google.android.providers.media.module/com.android.providers.media.photopicker.PhotoPickerActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 6:59:21 PM" content-desc="Photo taken on Nov 29, 2026, 6:58:32 PM" content-desc="Photo ta
DONATE dark after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP dark/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP dark/40-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP dark/40b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP dark/40c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
SMOKE dark: FATAL(any process)=0 of the app=0 ANR=0; app process 12829
## S3-font200. Font scale 2.0 (1080x2400 px, density 420, font_scale 2.0, night no, app locale [bg-BG], rotation 0)
CAP font200/01-home: targets=10 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=16 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP font200/01b-home-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=16 ellipsized=0 | Последни новини · СЪБИТИЕ · · 16 октомври 2026 · Фолклорно пътешествие из Пир · Сканирай · Читателска карта
CAP font200/02-catalog: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · 2446 резултата  ·  данни от 
CAP font200/03-my: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP font200/04-news: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/05-more: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP font200/05b-more-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | Групи, клубове, проекти · За читалището · История и мисия · Галерия · Снимки от сайта · Дари спомен
CAP font200/10-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
TIMELINE font200 top: first=1900 min=1900 max=1900 n=3; text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. Успехът на пиесата „Левски“ ги навежда на мисълта да основат читалище „Васил Левски“. Петко Владов дарява първите книги." content-desc="1900. Театрален кръжец и зараждане на идеята" 
CAP font200/10b-timeline-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | 1909. Организирано читалищно · Влади Илиев, Христо Лалев и  · 1912–1918. Прекъсване от вой · 1912–1918 · Прекъсване от войните · Балканската война (1912) пре
TIMELINE font200 after 3 swipes: first=1909 min=1900 max=1918 n=8; content-desc="1909. Организирано читалищно дело. Влади Илиев, Христо Лалев и Недко Станчев поставят по-трайно начало. Дарени 50–60 тома, по-късно още 25–30. Библиотеката е в дома на Хр. Лалев." content-desc="1912–1918. Прекъсване от войните. Балканската война (1912) прекъсва дейността. Читалището не функционира и по времето на Първата световна война." text="1912–1918" text="Балканската война (1912) прекъсва дейността. Читалището не функционира и по времето на Първата световна война." content-desc="Лента на времето, 1900-те години" 
TL-DRAG font200 thumb at 44 dp below the list top (x=68 y=411, list 296..2337): before [first=1900 min=1900 max=1900 n=3] after [first=1927 min=1920 max=1934 n=5]
TL-DRAG font200: scrubber CAUGHT (list jumped 1900 → 1927) ; FATAL(any process)=0 of the app=0 ANR=0
QUIZ: no question: text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
CAP font200/30-donate: targets=4 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
DONATE font200: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" content-desc="Назад" text="Дари спомен" 
DONATE font200 picker: fg com.google.android.providers.media.module/com.android.providers.media.photopicker.PhotoPickerActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 7:03:46 PM" content-desc="Photo taken on Nov 29, 2026, 7:02:50 PM" content-desc="Photo ta
DONATE font200 after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP font200/30e-after-cancel: targets=4 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
## SH-font200. Sharing a photo to the app (ACTION_SEND image/jpeg, EXTRA_STREAM content://media/external/images/media/1000000020)
SHARE am start (cold, --grant-read-uri-permission): Status: ok TotalTime: 2205 
CAP font200/31-shared-font200-am: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · 1 снимка не се прочете · ЗА СНИМКИТЕ
SHARE font200-am: front app; donate screen yes; PHOTO none; count ''; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="1 снимка не се прочете" text="ЗА СНИМКИТЕ" text="Кой е на снимката" content-desc="Назад" text="Дари спомен" ; FATAL(any process)=0 of the app=0 ANR=0
SHARE helper: uri=content://media/external/images/media/1000000020 pkg=org.chyavorec.app helper-read=190442 started
CAP font200/31-shared-font200-helper: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · Снимка 1 · Махни снимка 1 · Добави още · 1 от 10
SHARE font200-helper: front app; donate screen yes; PHOTO SHOWN; count 'text="1 от 10"'; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" content-desc="Снимка 1" content-desc="Махни снимка 1" content-desc="Добави още" text="1 от 10" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" content-desc="Назад" text="Дари спомен" ; FATAL(any process)=0 of the app=0 ANR=0
CAP font200/40-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font200/40b-settings-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос · Черно (OLED)
CAP font200/40c-settings-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български · Сезонни украси
SMOKE font200: FATAL(any process)=0 of the app=0 ANR=0; app process 16786
## S3b-font130. Font scale 1.3: the timeline medallions (1080x2400 px, density 420, font_scale 1.3, night no, app locale [bg-BG], rotation 0)
CAP font130/10-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP font130/10b-timeline-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 1912–1918. Прекъсване от вой · 17 дек. 1922. Възстановяване · 17 дек. 1922 · Възстановяване и официално у · Дейността се възобновява под · 1923–1924. Устав и държавно 
SMOKE font130: FATAL(any process)=1 of the app=0 ANR=0; app process 17570
## TB-tablet-landscape. Tablet two-pane (2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-landscape/tab-l-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
CAP tablet-landscape/tab-l-more-Gallery: targets=25 MISSING=5 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
HUB tab-l after '=Галерия|=Gallery': back arrow yes; tabs visible
CAP tablet-landscape/tab-l-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-landscape/tab-l-my-Wanttoread: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP tablet-landscape-b/50-tablet-donate: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
TABLET donate pane: back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" tex
MORE: tile 'Лента на времето|Timeline' not found: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="С
SMOKE tablet-landscape-b: FATAL(any process)=0 of the app=0 ANR=0; app process 18155
## S9. Crashes and ANRs of the whole part
SMOKE TOTAL (smk33, API 33): FATAL(any process)=1 of the app=0 ANR=0; FATAL lines 1, app FATAL 0, ANR 0
A11Y AGG: 60 screens analysed, 0 dumps failed; totals MISSING=22 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=13
== MISSING: 15 distinct
   EditText@[84,2262][996,2388]  [2 screens: 30-donate, 30e-after-cancel]
   View@[192,1461][647,1557]  [2 screens: tab-l-more, tab-l-more-Gallery]
   View@[671,1461][1127,1557]  [2 screens: tab-l-more, tab-l-more-Gallery]
   View@[42,2115][777,2127]  [1 screens: 01-home]
   View@[809,2115][1080,2127]  [1 screens: 01-home]
   View@[0,0][726,343]  [1 screens: 01b-home-2]
   View@[42,1982][524,2108]  [1 screens: 05-more]
   View@[556,1982][1038,2108]  [1 screens: 05-more]
   View@[42,296][524,344]  [1 screens: 05b-more-2]
   View@[0,2017][1080,2127]  [1 screens: 05b-more-2]
   View@[42,2075][540,2127]  [1 screens: 01-home]
   View@[540,2075][1038,2127]  [1 screens: 01-home]
   View@[1193,1385][1622,1481]  [1 screens: tab-l-more-Gallery]
   View@[1646,1385][2075,1481]  [1 screens: tab-l-more-Gallery]
   View@[2099,1385][2528,1481]  [1 screens: tab-l-more-Gallery]
== SMALL: 8 distinct
   ''  [2 screens: 01-home, 05b-more-2]
   'Стари снимки за фотоархива'  [1 screens: 05b-more-2]
   'Всички'  [1 screens: 01b-home-2]
   'Дари спомен'  [1 screens: 05-more]
   'Групи, клубове, проекти'  [1 screens: 05b-more-2]
   'Злато и жито'  [1 screens: 40b-settings-2]
   'Снимки от сайта'  [1 screens: 05b-more-2]
   'Махни снимка 1'  [1 screens: 31b-shared-scrolled]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 30 in sheets/
contact sheets: 30 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6134', '7459', '9143', '9919', '11848', '12829', '14967', '16786', '17570', '18155']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 26
   skipped-frames events=26 max=112 total=1370
== Davey: 44
   davey events=44 max=2868ms median=1060ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'FATAL': 1} → crashes.txt
```

## smk36x

```
part smk36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5322 ms
## S1-light. Main screens, timeline (scroll + scrubber drag), quiz to 5/5, event, „Дари спомен“, share, settings (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP light/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP light/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Сканирай · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP light/03-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP light/04-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP light/05-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP light/05b-more-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP light/10-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
TIMELINE light top: first=1900 min=1900 max=1922 n=13; text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. Успехът на пиесата „Левски“ ги навежда на мисълта да основат читалище „Васил Левски“. Петко Владов дарява първите книги." content-desc="1900. Театрален кръжец и зараждане на идеята" content-desc="1909. Организирано читалищно дело. Влади Илиев, Христо Лалев и Недко Станчев поставят по-трайно начало. Дарени 50–60 тома, по-късно още 25–30. Библиотеката е в дома на Хр. Лалев." content-desc="1909. Организирано читалищно дело" content-desc="1912–1918. Прек
CAP light/10b-timeline-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 17 дек. 1922. Възстановяване · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание · Уставът е приет на 22 януари · 1927. Въздържателно дружеств
TIMELINE light after 3 swipes: first=1922 min=1920 max=1947 n=17; content-desc="17 дек. 1922. Възстановяване и официално учредяване. Дейността се възобновява под името НЧ „Васил Левски“. По инициатива на Христо Лалев читалището се отделя в самостоятелна институция, настанена в Общината." content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." text="1923–1924" text="Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." c
TL-DRAG light thumb at 44 dp below the list top (x=68 y=411, list 296..2337): before [first=1900 min=1900 max=1922 n=13] after [first=1900 min=1900 max=1922 n=13]
TL-DRAG light thumb at 32 dp below the list top (x=68 y=380, list 296..2337): before [first=1900 min=1900 max=1922 n=13] after [first=1923 min=1920 max=1947 n=17]
TL-DRAG light: scrubber CAUGHT (list jumped 1900 → 1923) ; FATAL(any process)=0 of the app=0 ANR=0
QUIZ learn-light q1: WRONG	Първият радиоапарат в селото; content-desc="Избродирай отговорите. 0 верни от 1 отговорени, общо 5 въпроса" 
QUIZ learn-light q2: WRONG	Июн Ли; content-desc="Избродирай отговорите. 0 верни от 2 отговорени, общо 5 въпроса" 
QUIZ learn-light q3: WRONG	Възстановяване и официално учредяване; content-desc="Избродирай отговорите. 0 верни от 3 отговорени, общо 5 въпроса" 
QUIZ learn-light q4: RIGHT; content-desc="Избродирай отговорите. 1 верни от 4 отговорени, общо 5 въпроса" 
QUIZ learn-light q5: WRONG	Театрален кръжец и зараждане на идеята; content-desc="Избродирай отговорите. 1 верни от 5 отговорени, общо 5 въпроса" 
QUIZ learn-light result: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ answers learned: Първият радиоапарат в селото|Июн Ли|Възстановяване и официално учредяване|Дъщерята на пеперудите|Театрален кръжец и зараждане на идеята|
QUIZ r5-light q1: RIGHT; content-desc="Избродирай отговорите. 1 верни от 1 отговорени, общо 5 въпроса" 
QUIZ r5-light q2: RIGHT; content-desc="Избродирай отговорите. 2 верни от 2 отговорени, общо 5 въпроса" 
QUIZ r5-light q3: RIGHT; content-desc="Избродирай отговорите. 3 верни от 3 отговорени, общо 5 въпроса" 
QUIZ r5-light q4: RIGHT; content-desc="Избродирай отговорите. 4 верни от 4 отговорени, общо 5 въпроса" 
QUIZ r5-light q5: answer at [540 1050]; band label bounds []; next button y 2226; animator_duration_scale=1 transition=1 window=1
W25 log after the 5th answer (r5-light; times from the marker just before 'input tap'):
QUIZ r5-light q5: RIGHT; content-desc="Шевицата е цяла!. 5 верни от 5 отговорени, общо 5 въпроса" 
QUIZ r5-light result: text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ light after the 5/5 pass: text="Снимки от сайта" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="Контакти" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" 
CAP light/20-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT light back from the leaf: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" 
CALENDAR light: fg android/com.android.internal.app.ResolverActivity; helper: 
CAP light/20c-event-after-calendar: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT light after the calendar: ''; content-desc="Вторник, 1 декември 2026, след 2 дни, Отворено в календара" text="Световен ден за борба срещу СПИН" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, пл. 
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text=
SHARE: test photo 190442 B → content://media/external/images/media/21
## SH-light. Sharing a photo to the app (ACTION_SEND image/jpeg, EXTRA_STREAM content://media/external/images/media/21)
SHARE am start (cold, --grant-read-uri-permission): Status: ok TotalTime: 4386 
CAP light/31-shared-light-am: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · 1 снимка не се прочете · ЗА СНИМКИТЕ
SHARE light-am: front app; donate screen yes; PHOTO none; count ''; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="1 снимка не се прочете" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="С; FATAL(any process)=0 of the app=0 ANR=0
SHARE helper: uri=content://media/external/images/media/21 pkg=org.chyavorec.app helper-read=190442 started
CAP light/31-shared-light-helper: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · Снимка 1 · Махни снимка 1 · Добави още · 1 от 10
SHARE light-helper: front app; donate screen yes; PHOTO SHOWN; count 'text="1 от 10"'; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" content-desc="Снимка 1" content-desc="Махни снимка 1" content-desc="Добави още" text="1 от 10" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" ; FATAL(any process)=0 of the app=0 ANR=0
CAP light/31b-shared-scrolled: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Снимка 1 · Махни снимка 1 · Добави още · 1 от 10 · ЗА СНИМКИТЕ · Кой е на снимката
SHARE am start WITHOUT a read grant (warm): Status: ok 
CAP light/31-shared-light-nogrant: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · Снимка 1 · Махни снимка 1 · Добави още · 1 от 10
SHARE light-nogrant: front app; donate screen yes; PHOTO SHOWN; count 'text="1 от 10"'; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" content-desc="Снимка 1" content-desc="Махни снимка 1" content-desc="Добави още" text="1 от 10" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" ; FATAL(any process)=0 of the app=0 ANR=0
CAP light/40-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP light/40b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP light/40c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
SMOKE light: FATAL(any process)=0 of the app=0 ANR=0; app process 9223
## S2-dark. Dark theme (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP dark/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP dark/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP dark/03-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP dark/04-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP dark/05-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP dark/05b-more-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP dark/10-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
TIMELINE dark top: first=1900 min=1900 max=1922 n=13; text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. Успехът на пиесата „Левски“ ги навежда на мисълта да основат читалище „Васил Левски“. Петко Владов дарява първите книги." content-desc="1900. Театрален кръжец и зараждане на идеята" content-desc="1909. Организирано читалищно дело. Влади Илиев, Христо Лалев и Недко Станчев поставят по-трайно начало. Дарени 50–60 тома, по-късно още 25–30. Библиотеката е в дома на Хр. Лалев." content-desc="1909. Организирано читалищно дело" content-desc="1912–1918. Прек
CAP dark/10b-timeline-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 17 дек. 1922. Възстановяване · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание · Уставът е приет на 22 януари · 1927. Въздържателно дружеств
TIMELINE dark after 3 swipes: first=1922 min=1920 max=1936 n=16; content-desc="17 дек. 1922. Възстановяване и официално учредяване. Дейността се възобновява под името НЧ „Васил Левски“. По инициатива на Христо Лалев читалището се отделя в самостоятелна институция, настанена в Общината." content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." text="1923–1924" text="Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. Читалището става член на национален читалищен съюз." c
TL-DRAG dark thumb at 44 dp below the list top (x=68 y=411, list 296..2337): before [first=1900 min=1900 max=1924 n=16] after [first=1900 min=1900 max=1922 n=13]
TL-DRAG dark thumb at 32 dp below the list top (x=68 y=380, list 296..2337): before [first=1900 min=1900 max=1922 n=13] after [first=1922 min=1920 max=1936 n=16]
TL-DRAG dark: scrubber CAUGHT (list jumped 1900 → 1922) ; FATAL(any process)=0 of the app=0 ANR=0
QUIZ: no question: text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
CAP dark/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
DONATE dark: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE dark picker: fg com.google.android.photopicker/com.android.photopicker.MainActivity; content-desc="Drag handle" text="Photos" text="Albums" content-desc="More" text="Chitalishte Yavorets will only have access to the photos you select" text="Dismiss" 
DONATE dark after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP dark/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
CAP dark/40-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP dark/40b-settings-2: targets=11 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP dark/40c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво
SMOKE dark: FATAL(any process)=0 of the app=0 ANR=0; app process 10035
## S3-font200. Font scale 2.0 (1080x2400 px, density 420, font_scale 2.0, night no, app locale [bg-BG], rotation 0)
CAP font200/01-home: targets=10 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=16 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP font200/01b-home-2: targets=10 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=16 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP font200/02-catalog: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · 2446 резултата  ·  данни от 
CAP font200/03-my: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP font200/04-news: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font200/05-more: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP font200/05b-more-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Календар на читалището · Дейности · Групи, клубове, проекти · За читалището · История и мисия · Галерия
CAP font200/10-timeline: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
TIMELINE font200 top: first=1900 min=1900 max=1900 n=3; text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. Успехът на пиесата „Левски“ ги навежда на мисълта да основат читалище „Васил Левски“. Петко Владов дарява първите книги." content-desc="1900. Театрален кръжец и зараждане на идеята" 
CAP font200/10b-timeline-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | 1909. Организирано читалищно · Организирано читалищно дело · 1909. Организирано читалищно · Влади Илиев, Христо Лалев и  · 1912–1918. Прекъсване от вой · 1912–1918
TIMELINE font200 after 3 swipes: first=1909 min=1900 max=1918 n=9; content-desc="1909. Организирано читалищно дело. Влади Илиев, Христо Лалев и Недко Станчев поставят по-трайно начало. Дарени 50–60 тома, по-късно още 25–30. Библиотеката е в дома на Хр. Лалев." content-desc="1909. Организирано читалищно дело" content-desc="1912–1918. Прекъсване от войните. Балканската война (1912) прекъсва дейността. Читалището не функционира и по времето на Първата световна война." text="1912–1918" text="Балканската война (1912) прекъсва дейността. Читалището не функционира и по времето на Първата световна война." content-desc="Лента на времето, 1900-те години" 
TL-DRAG font200 thumb at 44 dp below the list top (x=68 y=411, list 296..2337): before [first=1900 min=1900 max=1900 n=3] after [first=1923 min=1920 max=1934 n=11]
TL-DRAG font200: scrubber CAUGHT (list jumped 1900 → 1923) ; FATAL(any process)=0 of the app=0 ANR=0
QUIZ: no question: text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
CAP font200/30-donate: targets=4 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
DONATE font200: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" content-desc="Назад" text="Дари спомен" 
DONATE font200 picker: fg com.google.android.photopicker/com.android.photopicker.MainActivity; content-desc="Drag handle" text="Photos" text="Albums" content-desc="More" text="Chitalishte Yavorets will only have access to the photos you select" text="Dismiss" 
DONATE font200 after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP font200/30e-after-cancel: targets=4 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
## SH-font200. Sharing a photo to the app (ACTION_SEND image/jpeg, EXTRA_STREAM content://media/external/images/media/21)
SHARE am start (cold, --grant-read-uri-permission): Status: ok TotalTime: 4278 
CAP font200/31-shared-font200-am: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · 1 снимка не се прочете · ЗА СНИМКИТЕ
SHARE font200-am: front app; donate screen yes; PHOTO none; count ''; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="1 снимка не се прочете" text="ЗА СНИМКИТЕ" text="Кой е на снимката" content-desc="Назад" text="Дари спомен" ; FATAL(any process)=0 of the app=0 ANR=0
SHARE helper: uri=content://media/external/images/media/21 pkg=org.chyavorec.app helper-read=190442 started
CAP font200/31-shared-font200-helper: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · Снимка 1 · Махни снимка 1 · Добави още · 1 от 10
SHARE font200-helper: front app; donate screen yes; PHOTO SHOWN; count 'text="1 от 10"'; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" content-desc="Снимка 1" content-desc="Махни снимка 1" content-desc="Добави още" text="1 от 10" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" content-desc="Назад" text="Дари спомен" ; FATAL(any process)=0 of the app=0 ANR=0
CAP font200/40-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font200/40b-settings-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос · Черно (OLED)
CAP font200/40c-settings-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български · Сезонни украси
SMOKE font200: FATAL(any process)=0 of the app=0 ANR=0; app process 13871
## TB-tablet-landscape. Tablet two-pane (2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-landscape/tab-l-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
CAP tablet-landscape/tab-l-more-Gallery: targets=25 MISSING=5 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
HUB tab-l after '=Галерия|=Gallery': back arrow yes; tabs visible
CAP tablet-landscape/tab-l-my: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-landscape/tab-l-my-Wanttoread: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP tablet-landscape-b/50-tablet-donate: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
TABLET donate pane: back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" tex
MORE: tile 'Лента на времето|Timeline' not found: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="С
SMOKE tablet-landscape-b: FATAL(any process)=0 of the app=0 ANR=0; app process 14688
## S9. Crashes and ANRs of the whole part
SMOKE TOTAL (smk36x, API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, app FATAL 0, ANR 0
A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=23 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=10
== MISSING: 14 distinct
   View@[42,2075][540,2127]  [2 screens: 01-home, 01b-home-2]
   View@[540,2075][1038,2127]  [2 screens: 01-home, 01b-home-2]
   EditText@[84,2262][996,2388]  [2 screens: 30-donate, 30e-after-cancel]
   View@[192,1461][647,1557]  [2 screens: tab-l-more, tab-l-more-Gallery]
   View@[671,1461][1127,1557]  [2 screens: tab-l-more, tab-l-more-Gallery]
   View@[42,2115][777,2127]  [1 screens: 01-home]
   View@[809,2115][1080,2127]  [1 screens: 01-home]
   View@[42,1982][524,2108]  [1 screens: 05-more]
   View@[556,1982][1038,2108]  [1 screens: 05-more]
   View@[42,2323][1038,2400]  [1 screens: 40b-settings-2]
   View@[1193,1385][1622,1536]  [1 screens: tab-l-more-Gallery]
   View@[1646,1385][2075,1536]  [1 screens: tab-l-more-Gallery]
   View@[2099,1385][2528,1536]  [1 screens: tab-l-more-Gallery]
   View@[192,1524][1127,1600]  [1 screens: tab-l-my]
== SMALL: 5 distinct
   ''  [2 screens: 01-home, 01b-home-2]
   'Дари спомен'  [1 screens: 05-more]
   'Злато и жито'  [1 screens: 40b-settings-2]
   'Махни снимка 1'  [1 screens: 31b-shared-scrolled]
   'Празници, сезони и обичаи: поз'  [1 screens: 40c-settings-3]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 15 in sheets/
contact sheets: 15 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3923', '5120', '7067', '7776', '9223', '10035', '12127', '13871', '14688']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 42
   skipped-frames events=42 max=184 total=2592
== Davey: 116
   davey events=116 max=3413ms median=922ms
== NativeLink: 9
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## st33

```
part st33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
base for this part: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest)
## S0. Emulator warm-up block (not counted): both apps, 2 installs × 5 cold starts
installed warm-base: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682818;  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
installed warm-new: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
block order (each a fresh install): new base base new new base base new
## S new-1: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed new-1: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
new-1 catalogue after 3233 ms
new-1 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
new-1: n=5 min=3032ms median=3290ms max=3423ms
## S base-2: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed base-2: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682818;  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
base-2 catalogue after 3286 ms
base-2 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
base-2: n=5 min=2736ms median=2928ms max=3077ms
## S base-3: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed base-3: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682818;  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
base-3 catalogue after 3064 ms
base-3 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
base-3: n=5 min=2970ms median=3323ms max=3683ms
## S new-4: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed new-4: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
new-4 catalogue after 3546 ms
new-4 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
new-4: n=5 min=2918ms median=2998ms max=3096ms
## S new-5: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed new-5: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
new-5 catalogue after 3125 ms
new-5 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
new-5: n=5 min=2944ms median=3161ms max=3368ms
## S base-6: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed base-6: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682818;  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
base-6 catalogue after 3377 ms
base-6 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
base-6: n=5 min=2868ms median=3093ms max=3514ms
## S base-7: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed base-7: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682818;  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
base-7 catalogue after 3121 ms
base-7 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
base-7: n=5 min=2724ms median=2976ms max=3181ms
## S new-8: fresh install, first launch + catalogue, 2 excluded + 5 cold starts (TotalTime, Fully drawn)
installed new-8: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886;  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
new-8 catalogue after 3125 ms
new-8 dexopt: x86_64: [status=verify] x86_64: [status=verify] 
new-8: n=5 min=2552ms median=2934ms max=3144ms
## S totals (n=20 per app)
START cold new           n=20 min=2552ms median=3084ms max=3423ms  all=[3309, 3423, 3072, 3032, 3290, 3030, 2989, 2918, 2998, 3096, 3095, 3240, 2944, 3368, 3161, 3144, 2575, 2934, 3113, 2552]  states=['COLD']
DRAWN new: TotalTime n=20 min=2552ms median=3084ms max=3423ms; fully drawn n=20 median=3593ms min=2810 max=4009 all=[3690, 3634, 3460, 4009, 3691, 3670, 3528, 3689, 3749, 3343, 3552, 3707, 3463, 3774, 3525, 3360, 3093, 3421, 3778, 2810]; without line: 0
START cold base          n=20 min=2724ms median=3013ms max=3683ms  all=[2736, 2928, 2894, 3029, 3077, 3323, 3378, 2997, 3683, 2970, 3514, 3093, 2946, 3110, 2868, 2724, 3083, 2829, 3181, 2976]  states=['COLD']
DRAWN base: TotalTime n=20 min=2724ms median=3013ms max=3683ms; fully drawn n=20 median=3414ms min=2784 max=4139 all=[2784, 3578, 3135, 3210, 3544, 3870, 3833, 3502, 4139, 3226, 3871, 3463, 3366, 3694, 3192, 3356, 3336, 3349, 3530, 3235]; without line: 0
AB TotalTime  : 1.2.35 n=20 median 3084 ms (mean 3064) | 1.2.34 n=20 median 3013 ms (mean 3067) | diff of medians +70 ms (+2.3%) | Mann-Whitney p=0.50
AB Fully drawn: 1.2.35 n=20 median 3593 ms (mean 3547) | 1.2.34 n=20 median 3414 ms (mean 3461) | diff of medians +178 ms (+5.2%) | Mann-Whitney p=0.23
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 8 | Първи кадър: медиана 2647 мс, последен 2418 мс | Пълно показване: медиана 3211 мс, последно 2679 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 8" text="Първи кадър: медиана 2647 мс, последен 2418 мс" text="Пълно показване: медиана 3211 мс, последно 2679 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['5353', '6012', '6405', '6580', '6686', '6878', '7319', '7782', '7905', '8093', '8281', '8361', '8580', '8905', '8967', '9027', '9089', '9150', '9212', '9274', '9464', '10047', '10108', '10166', '10226', '10286', '10365', '10425', '10598', '10921', '10983', '11044', '11166', '11234', '11294', '11355', '11709', '12040', '12099', '12159', '12218', '12281', '12341', '12401', '12582', '12881', '12941', '13000', '13060', '13119', '13185', '13244', '13417', '13814', '13873', '13932', '13992', '14052', '14118', '14178', '14353', '14647', '14707', '14766', '14824', '14884', '14943', '15007', '15182', '15501', '15561', '15620', '15680', '15740', '15802', '15862']): 544 in 18 groups
      76  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      76  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
      76  W/Parcel: Expecting binder but got null!
      76  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      76  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      76  W/Gralloc4: allocator #.x is not supported
      76  E/OpenGLRenderer: Unable to match the desired swap behavior.
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#e-#-#fb#-#a#e-#d#a#af#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ceb#-#dc-#aff-b#-#cb#c#a#f#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#faabd#-#a#-#-ac#-#ee#d#f, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#e#e#-b#f#-#-#-#c#e#e#, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object iy#.getValue()(r#-map-id
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#df#-#d#a-#b#c-b#-d#c#ac#a#a, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#fcdc#-#c#d-#e#d-#-#bcfda#dcc, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#-#f#-#c#-a#-a#b#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=beb#-a#e#-#dfa-#-#cdd#ec#f, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ec#-#a-#-b#-#c#cda#a#e, generation=#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5353', '6012', '6405', '6580', '6686', '6878', '7319', '7782', '7905', '8093', '8281', '8361', '8580', '8905', '8967', '9027', '9089', '9150', '9212', '9274', '9464', '10047', '10108', '10166', '10226', '10286', '10365', '10425', '10598', '10921', '10983', '11044', '11166', '11234', '11294', '11355', '11709', '12040', '12099', '12159', '12218', '12281', '12341', '12401', '12582', '12881', '12941', '13000', '13060', '13119', '13185', '13244', '13417', '13814', '13873', '13932', '13992', '14052', '14118', '14178', '14353', '14647', '14707', '14766', '14824', '14884', '14943', '15007', '15182', '15501', '15561', '15620', '15680', '15740', '15802', '15862']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 291
   skipped-frames events=291 max=118 total=15968
== Davey: 395
   davey events=395 max=3291ms median=1309ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'FATAL': 1} → crashes.txt
```

## tour38b

```
part tour38b; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15700 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3178 ms
## T-font130. All screens (1080x2400 px, density 420, font_scale 1.3, night no, app locale [bg-BG], rotation 0)
CAP font130/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP font130/01b-home-2: targets=17 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=29 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP font130/01c-home-3: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития · Всички · 1
CAP font130/01d-home-4: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP font130/01e-search-12: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP font130/02-catalog: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP font130/02b-filters: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP font130/02c-filters-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=2 | front: app | texts=22 ellipsized=0 | Манипулатор за преместване с · продължаващо издание · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел
CAP font130/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP font130/02e-shelf: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=50 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP font130/02f-shelf-2: targets=44 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=21 | front: app | texts=46 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP font130/02g-search-12: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP font130/03-book: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP font130/03b-book-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година · 1972
CAP font130/03c-book-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ISBN · 9789546551135 · Език · български · Вид · графично издание
CAP font130/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Сянката на план · Още една · Към книгата · Затвори
CAP font130/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP font130/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта · Добави номера от своята карт
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
CAP font130/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP font130/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP font130/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP font130/08-news: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/08b-news-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=22 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP font130/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP font130/09b-article-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Групата за народни танци при · Режим за четене · Аа · Запази · Сподели · Отвори в сайта
CAP font130/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP font130/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/10-calendar: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP font130/11-event: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP font130/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP font130/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP font130/12-more: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP font130/12b-more-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP font130/13-gallery: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP font130/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP font130/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP font130/16-contacts: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP font130/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време · Затворено · отваря утре в 08 · Понеделник: 08:00 – 16:30
CAP font130/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP font130/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP font130/18-settings: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130/18b-settings-2: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език
CAP font130/18c-settings-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога
CAP font130/18d-settings-4: targets=6 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат · ИЗВЕСТИЯ
CAP font130/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP font130/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP font130/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP font130/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP font130/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP font130/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP font130/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP font130/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP font130/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Версия 1.2.43 (2000300) · Профил: чака · Студен старт · 2 · Първи кадър: медиана 2917 мс · Пълно показване: медиана 328 · Топъл старт · 1
CAP font130/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP font130/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP font130/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR font130: A11Y AGG: 56 screens analysed, 0 dumps failed; totals MISSING=10 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=48
## NP-font130 (brief). New screens (1080x2400 px, density 420, font_scale 1.3, night no, app locale [bg-BG], rotation 0)
CAP font130/01-home: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP font130/02-more: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP font130/em-01-open: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 0 → after 6 taps + a stroke 16
CAP font130/em-02-stitched: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 16 → 6
EMB redo: 6 → 16
EMB save: text="Моите шевици" 
CAP font130/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB share: chooser OPEN after 3 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP font130/np-01-list: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2687 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP font130/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=225 std=29.4
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2738 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" text="Няма интернет връзк
CAP font130/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели · Няма интернет връзка
NEWSPAPER offline page content: mean=225 std=29.4
CAP font130/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP font130/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 1912–1918. Прекъсване от вой · 1912–1918 · Прекъсване от войните · Балканската война (1912) пре · 17 дек. 1922. Възстановяване · 17 дек. 1922
CAP font130/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 1934. Първият радиоапарат в  · Първият радиоапарат в селото · 1934. Първият радиоапарат в  · Закупен от читалището. По вр · 1936. Дружество „Воля“. Ново · Дружество „Воля“
QUIZ ready after 1997 ms: text="Въпрос 1 от 5" text="Какво се случва в читалището през 1922 г.?" text="Театрален кръжец и зараждане на идеята" text="Възстановяване и официално учредяване" text="Прекъсване от войните" text="Организирано читалищно дело" content-desc="
CAP font130/qz-01-q1: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP font130/qz-01-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Не точно
CAP font130/qz-06-result: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
QUIZ result: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
CAP font130/st-01: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP font130/st-02: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език
CAP font130/st-03: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=14 ellipsized=0 | Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога
CAP font130/st-04: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат · ИЗВЕСТИЯ
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP font130/11-event: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
NP font130: FATAL(any process)=0 of the app=0 ANR=0; app process 12947; logcat app errors: 0
## T-w320dp. All screens (1080x2400 px, density 540, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP w320dp/01-home: targets=10 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP w320dp/01b-home-2: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта
CAP w320dp/01c-home-3: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития · Всички · 1
CAP w320dp/01d-home-4: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | БИБЛИОТЕКА · Нови постъпления · Към каталога · Затворено · отваря утре в 08 · Дъхът на спомените — том 3 · Гласът на реката
CAP w320dp/02-catalog: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · 2446 резултата  ·  данни от 
CAP w320dp/02b-filters: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=16 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP w320dp/02c-filters-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=15 ellipsized=0 | Манипулатор за преместване с · електронен документ · графично издание · аудиодокумент · продължаващо издание · патент/стандарт
CAP w320dp/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP w320dp/02e-shelf: targets=30 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=7 | front: app | texts=32 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · 2446 резултата  ·  данни от 
CAP w320dp/02f-shelf-2: targets=38 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=15 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · Алтъна, Никова, Ивелина
CAP w320dp/02g-search-12: targets=19 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · 12 -те вятъра
CAP w320dp/03-book: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP w320dp/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=26 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP w320dp/03c-book-3: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | ISBN · 9789546551135 · Език · български · Вид · графично издание
CAP w320dp/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Невидимият живо · Още една · Към книгата · Затвори
CAP w320dp/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP w320dp/05b-my-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ · Искам да прочета
CAP w320dp/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP w320dp/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP w320dp/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP w320dp/08-news: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP w320dp/08b-news-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP w320dp/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP w320dp/09b-article-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=3 ellipsized=0 | Групата за народни танци при · Групата за народни танци при · Назад
CAP w320dp/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP w320dp/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP w320dp/10-calendar: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP w320dp/11-event: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Четвъртък, 3 декември 2026,  · Международен ден на инвалида · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Назад · Сподели
CAP w320dp/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Четвъртък, 3 декември 2026,  · Международен ден на инвалида · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Програма с клуба на инвалида · Добави в календара
CAP w320dp/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP w320dp/12-more: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP w320dp/12b-more-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=20 ellipsized=0 | Групи, клубове, проекти · История и мисия · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
CAP w320dp/13-gallery: targets=3 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | 30 снимки · Фотодокументална изложба · Назад · Галерия
CAP w320dp/14-album: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP w320dp/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 30 · Затвори · 1 / 30 · Сподели · Отвори в сайта
CAP w320dp/16-contacts: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP w320dp/16b-contacts-2: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Адрес · пл. 9-ти Септември 3, с. Яво · Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл
CAP w320dp/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP w320dp/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP w320dp/18-settings: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP w320dp/18b-settings-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=13 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP w320dp/18c-settings-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български · Сезонни украси
CAP w320dp/18d-settings-4: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво
CAP w320dp/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP w320dp/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP w320dp/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP w320dp/18h-notifications: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
WARN: settings item =Политика за поверителност|=Privacy policy not found
CAP w320dp/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP w320dp/18k-about: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP w320dp/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP w320dp/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300) · Профил: чака · Студен старт · 4 · Първи кадър: медиана 2665 мс
CAP w320dp/19-login: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP w320dp/20-scanner: targets=3 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Назад · Сканиране
CAP w320dp/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR w320dp: A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=12 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=39
## NP-w320dp (brief). New screens (1080x2400 px, density 540, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP w320dp/01-home: targets=10 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP w320dp/02-more: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP w320dp/em-01-open: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 18 → after 6 taps + a stroke 3
CAP w320dp/em-02-stitched: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 3 → 12
EMB redo: 12 → 3
EMB save: text="Моите шевици" text="Шевицата е запазена" 
CAP w320dp/em-06-after-save: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=30 ellipsized=0 | Бордо · Злато · Черно · Кремаво · Зелено · Бод
EMB share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP w320dp/np-01-list: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2276 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP w320dp/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=225 std=29.2
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2277 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" text="Няма интернет връзк
CAP w320dp/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели · Няма интернет връзка
NEWSPAPER offline page content: mean=226 std=29.5
CAP w320dp/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP w320dp/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 1909. Организирано читалищно · Влади Илиев, Христо Лалев и  · 1912–1918. Прекъсване от вой · 1912–1918 · Прекъсване от войните · Балканската война (1912) пре
CAP w320dp/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 1927. Въздържателно дружеств · Въздържателно дружество „Бор · 1927. Въздържателно дружеств · Основано от активни читалищн · 1934. Първият радиоапарат в  · Първият радиоапарат в селото
QUIZ ready after 2014 ms: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
CAP w320dp/qz-01-q1: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
CAP w320dp/qz-01-answered: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | ЗАНИМАНИЯ · Извези шевица · Бод по бод, като на кърпа · Старият вестник · Статии от юбилейния вестник · Лента на времето
QUIZ q1: no next button: text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text="Пет въпроса всеки ден" text="ПРИЛОЖЕНИЕТО" text="Настройки" text="Политика за поверителност" text="Добави на началния екран" text="За приложението" text="Още" content-
CAP w320dp/qz-06-result: targets=13 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=16 ellipsized=0 | Лента на времето · Историята на читалището от 1 · Познай Яворец · Пет въпроса всеки ден · ПРИЛОЖЕНИЕТО · Настройки
QUIZ result: text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text="Пет въпроса всеки ден" text="ПРИЛОЖЕНИЕТО" text="Настройки" text="Политика за поверителност" text="Добави на началния екран" text="За приложението" text="Още" content-desc="Търсене" text="Начало" 
QUIZ: no share button: text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text="Пет въпроса всеки ден" text="ПРИЛОЖЕНИЕТО" text="Настройки" text="Политика за поверителност" text="Добави на началния екран" text="За приложението"
CAP w320dp/st-01: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP w320dp/st-02: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP w320dp/st-03: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български · Сезонни украси
CAP w320dp/st-04: targets=6 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP w320dp/11-event: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Назад · Сподели
NP w320dp: FATAL(any process)=0 of the app=0 ANR=0; app process 22143; logcat app errors: 0
CAP tablet-portrait/tab-p-more: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
CAP tablet-portrait/tab-p-more-KnowYavorets: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
HUB tab-p after 'Познай Яворец|Know Yavorets': back arrow yes; tabs hidden
CAP tablet-portrait/tab-p-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Вход
CAP tablet-portrait/tab-p-my-Wanttoread: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
## NP-tablet-portrait (brief). New screens (1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-portrait/01-home: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-portrait/02-more: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
CAP tablet-portrait/em-01-open: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 1 → after 6 taps + a stroke 17
CAP tablet-portrait/em-02-stitched: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 17 → 7
EMB redo: 7 → 17
EMB save: text="Моите шевици" 
CAP tablet-portrait/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB share: chooser OPEN after 3 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP tablet-portrait/np-01-list: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2641 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP tablet-portrait/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=227 std=36.8
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2666 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP tablet-portrait/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER offline page content: mean=227 std=36.8
CAP tablet-portrait/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP tablet-portrait/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | 1927. Въздържателно дружеств · Въздържателно дружество „Бор · 1927. Въздържателно дружеств · Основано от активни читалищн · 1934. Първият радиоапарат в  · Първият радиоапарат в селото
CAP tablet-portrait/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | 1936. Дружество „Воля“. Ново · 1947. Решение за собствена с · Решение за собствена сграда · 1947. Решение за собствена с · Започва отчуждаване на терен · 17 март 1958. Първа копка. С
QUIZ ready after 1999 ms: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
CAP tablet-portrait/qz-01-q1: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
CAP tablet-portrait/qz-01-answered: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
QUIZ q1: no next button: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" 
CAP tablet-portrait/qz-06-result: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
QUIZ result: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" 
QUIZ: no share button: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" 
CAP tablet-portrait/st-01: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP tablet-portrait/st-02: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво
CAP tablet-portrait/st-03: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия · Версия 1.2.43 · ДАННИ
CAP tablet-portrait/st-04: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия · Версия 1.2.43 · ДАННИ
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP tablet-portrait/11-event: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Четвъртък, 3 декември 2026,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Международен ден на инвалида
NP tablet-portrait: FATAL(any process)=0 of the app=0 ANR=0; app process 26669; logcat app errors: 0
CAP tablet-landscape/tab-l-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
CAP tablet-landscape/tab-l-more-Gallery: targets=25 MISSING=5 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
HUB tab-l after '=Галерия|=Gallery': back arrow yes; tabs visible
CAP tablet-landscape/tab-l-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Вход
CAP tablet-landscape/tab-l-my-Wanttoread: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
## NP-tablet-landscape (brief). New screens (2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-landscape/01-home: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-landscape/02-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
MORE: tile 'Извези шевица|Embroider a pattern' not found: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="С
MORE: tile 'Старият вестник|The old newspaper' not found: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="С
MORE: tile 'Лента на времето|Timeline' not found: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="С
MORE: tile 'Познай Яворец|Know Yavorets' not found: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ЧИТАЛИЩЕТО" text="Съобщения" text="Съобщения и покани от читалището" text="Събития" text="Календар на читалището" text="Дейности" text="Групи, клубове, проекти" text="За читалището" text="История и мисия" text="Галерия" text="С
WARN: Settings not found
CAP tablet-landscape/11-event: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Световен ден за борба срещу 
NP tablet-landscape: FATAL(any process)=0 of the app=0 ANR=0; app process 30465; logcat app errors: 0
CAP tablet-landscape-dark/tab-ld-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
CAP tablet-landscape-dark/tab-ld-more-Gallery: targets=25 MISSING=5 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ЧИТАЛИЩЕТО
HUB tab-ld after '=Галерия|=Gallery': back arrow yes; tabs visible
CAP tablet-landscape-dark/tab-ld-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Вход
CAP tablet-landscape-dark/tab-ld-my-Wanttoread: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
## TA. Accessibility over the tours
A11Y AGG: 64 screens analysed, 0 dumps failed; totals MISSING=18 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=9
== MISSING: 14 distinct
   View@[192,1461][647,1557]  [3 screens: 02-more, tab-ld-more, tab-ld-more-Gallery]
   View@[671,1461][1127,1557]  [3 screens: 02-more, tab-ld-more, tab-ld-more-Gallery]
   View@[42,1990][540,2127]  [1 screens: 01-home]
   View@[540,1990][1038,2127]  [1 screens: 01-home]
   View@[84,296][370,441]  [1 screens: st-02]
   View@[396,296][683,441]  [1 screens: st-02]
   View@[1193,1385][1622,1481]  [1 screens: tab-ld-more-Gallery]
   View@[1646,1385][2075,1481]  [1 screens: tab-ld-more-Gallery]
   View@[2099,1385][2528,1481]  [1 screens: tab-ld-more-Gallery]
   View@[54,1852][540,2049]  [1 screens: 01-home]
   View@[540,1852][1026,2049]  [1 screens: 01-home]
   View@[54,344][519,353]  [1 screens: qz-06-result]
   View@[560,344][1026,353]  [1 screens: qz-06-result]
   View@[54,344][1026,374]  [1 screens: st-04]
== SMALL: 7 distinct
   ''  [2 screens: qz-06-result, st-04]
   'Език Български'  [1 screens: st-03]
   'Бордо'  [1 screens: em-06-after-save]
   'Злато'  [1 screens: em-06-after-save]
   'Черно'  [1 screens: em-06-after-save]
   'Кремаво'  [1 screens: em-06-after-save]
   'Зелено'  [1 screens: em-06-after-save]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
TOUR38 part: FATAL lines 0, app FATAL 0, ANR 0
contact sheets: 24 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 10 | Първи кадър: медиана 1745 мс, последен 888 мс | Пълно показване: медиана 2163 мс, последно 1265 мс | Топъл старт · 1 | Първи кадър: медиана 780 мс, последен 780 мс | Насечени кадри по екрани | quiz:
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 10" text="Първи кадър: медиана 1745 мс, последен 888 мс" text="Пълно показване: медиана 2163 мс, последно 1265 мс" text="Топъл старт · 1" text="Първи кадър: медиана 780 мс, последен 780 мс" text="Насечени кадри по екрани" text="quiz: 25,3 % от 174 кадъра · най-бавен 686 мс" text="CPU време на кадъра (без видеокартата): средно 151 мс, най-бавен 865 мс" text="more: 9,5 % от 169 кадъра · най-бавен 298 мс" text="CPU време на кадъра (без видеокартата): средно 198 мс, най-бавен 766 мс" text="embroidery: 9,2 % от 87 кадъра · най-бавен 1257 мс" text="CPU време на кадъра (без видеокартата): средно 256 мс, най-бавен 1498 мс" text="home: 2,7 % от 708 кадъра · на
APP W/E lines (pids ['5334', '6482', '12947', '17206', '22143', '26013', '26669', '29798', '30465', '32222']): 336 in 88 groups
      33  W/Parcel: Expecting binder but got null!
      33  E/OpenGLRenderer: Unable to match the desired swap behavior.
      12  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      10  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      10  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
      10  W/Gralloc4: allocator #.x is not supported
       8  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.k()(r#-map-id-aca#eab#aedba#ac#b
       5  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
       4  W/BasicSecureTextField: 	at w#.b(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  E/FrameEvents: updateAcquireFence: Did not find frame.
       3  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       3  W/BasicSecureTextField: 	at cd#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       3  W/BasicSecureTextField: 	at w#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       3  W/BasicSecureTextField: 	at f#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       3  W/BasicSecureTextField: 	at cq#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       3  W/BasicSecureTextField: 	at cq#.invoke(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       3  W/BasicSecureTextField: 	at o#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       3  W/BasicSecureTextField: 	at g#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       3  W/BasicSecureTextField: 	at n#.f(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
contact sheets: 25 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5334', '6482', '12947', '17206', '22143', '26013', '26669', '29798', '30465', '32222']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 38
   skipped-frames events=38 max=115 total=1883
== Davey: 69
   davey events=69 max=3284ms median=870ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## upd33

```
part upd33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
UPD: 1.2.38 = 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) → the candidate 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) (section titles below come from part_upd36: „1.2.35“ = 1.2.38, „1.2.36“ = 1.2.39)
HELPER installed: package:org.pc.helper
## U0. Install 1.2.35 (1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) as a fresh install
installed base: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682818;  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.42 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## U1. State on 1.2.35: books in „Искам да прочета“, a card by hand, text size „Голям“, dark theme, the widget, a few screens
ADD by hand: text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" 
TEXT SIZE now: text="Голям" 
WIDGET b135 long-press menu: content-desc="Wallpaper" content-desc="Bird’s-Eye View, Zion National Park" content-desc="Light the Way, Schwyz" content-desc="White Sands, Sonoran Desert" text="Wallpaper &amp; style" text="Widgets" 
WIDGET b135 picker: our row @ 437 837; size label @ 540 1745; texts: Chitalishte Yavorets|3 × 2|Chitalishte Yavorets|Chitalishte Yavorets|
WIDGET b135 after drop: fg com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity; 
WIDGET b135: widgets of ours bound: 0 -> 1 (ids id=2 ); options: 
WIDGET on 1.2.35: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_title ]; bounds [309 537 1023 1123]; texts: Книга на деня|Нощна тъма|Робъртс, Нора|; error text: 
locale before the update: Locales for org.chyavorec.app for user 0 are [en-US]
STATE before settings: 
STATE before night mode of the app window: ; app locale [en-US]
STATE before card: shown (TEST-12345)
STATE before want-to-read: book listed; text="Availability as of Nov 9, 2026" text="Swipe a book aside to remove it." text="Последният мечтите" text="Соня Петрова" text="available" content-desc="More actions" text="Дългият любовта" text="Пе
DB[before] files: 4096 chitalishte.db;32768 chitalishte.db-shm;70072 chitalishte.db-wal;0 ls.txt;
DB chitalishte.db: user_version=3 identity_hash=58c41260b36c41894669690a8febdb1a; tables: event_reminders=0 favorite_news=0 reading_diary=0 room_master_table=1 want_to_read=3; want_to_read: 1:Дългият любовта; 2:Последният мечтите; 399560:12 -те вятъра
FILES[before]: 26 files: databases/catalog-index.db databases/chitalishte.db files/datastore/settings.preferences_pb files/profileInstalled files/profileinstaller_profileWrittenFor_lastUpdateTime.dat no_backup/androidx.work.workdb no_backup/androidx.work.workdb-shm no_backup/androidx.work.workdb-wal no_backup/cache/public/1ebfb91784270a823e84c3bd83429c0268dd92904a2dd8e1a4dfd63aad2c1839.json no_backup/cache/public/288782f6475e076286d714aeb0dda24f43f1298026ee7a45902c0407942f5c8d.json no_backup/cache/public/3111e84832a5450
prefs/datastore files before: /data/data/org.chyavorec.app/files: datastore profileInstalled profileinstaller_profileWrittenFor_lastUpdateTime.dat  /data/data/org.chyavorec.app/shared_prefs: app_shortcuts.xml cover_misses.xml widget_book.xml 
## U2. adb install -r of 1.2.36 over 1.2.35 (same signing key)
adb install -r 1.2.36: Success; now:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
WIDGET after the update (app not opened): views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_title ]; bounds [309 537 1023 1123]; texts: Book of the day|Нощна тъма|Робъртс, Нора|; error text: 
widget ids before/after: [id=2 ] / [id=2 ]
logcat since the install (app not opened): FATAL(any process)=0 of the app=0 ANR=0
## U3. First launch of 1.2.36 on the old data
first launch after the update: Status: ok LaunchState: WARM TotalTime: 3163 WaitTime: 3172 
first screen: text="“Vasil Levski – 1922”" text="Yavorets village" content-desc="Messages" content-desc="Search" text="Search books, news, events…" content-desc="Scan barcode" text="November 29, 2026 · + 13 Неделя след Неделя подир Въздвижение. Св. мчк Парамон и 370 мъченици. Св. мчк Филумен. Преп. Акакий Синайск
WHATS-NEW 31-whats-new: not shown; screen: text="“Vasil Levski – 1922”" text="Yavorets village" content-desc="Messages" content-desc="Search" text="Search books, news, events…" content-desc="Scan barcode" text="November 29, 2026 · + 13 Неделя 
logcat since the first launch: FATAL(any process)=0 of the app=0 ANR=0; process 10226
Room/migration lines: 
locale after the update: Locales for org.chyavorec.app for user 0 are [en-US] (UI shows: text="“Vasil Levski – 1922”" text="Yavorets village" content-desc="Messages" content-desc="Search" )
STATE after settings: text="Тъмна" text="Голям" 
STATE after night mode of the app window: ; app locale [bg-BG]
STATE after card: shown (TEST-12345)
STATE after want-to-read: book listed; text="Наличност към 09.11.2026" text="Плъзни книга настрани, за да я премахнеш." text="Последният мечтите" text="Соня Петрова" text="налична" content-desc="Още действия" text="Дългият любовта" text="П
## U4. Database and files after the update
DB[after] files: 4096 chitalishte.db;32768 chitalishte.db-shm;70072 chitalishte.db-wal;0 ls.txt;
DB chitalishte.db: user_version=3 identity_hash=58c41260b36c41894669690a8febdb1a; tables: event_reminders=0 favorite_news=0 reading_diary=0 room_master_table=1 want_to_read=3; want_to_read: 1:Дългият любовта; 2:Последният мечтите; 399560:12 -те вятъра
FILES[after]: 26 files: databases/catalog-index.db databases/chitalishte.db files/datastore/settings.preferences_pb files/profileInstalled files/profileinstaller_profileWrittenFor_lastUpdateTime.dat no_backup/androidx.work.workdb no_backup/androidx.work.workdb-shm no_backup/androidx.work.workdb-wal no_backup/cache/public/1ebfb91784270a823e84c3bd83429c0268dd92904a2dd8e1a4dfd63aad2c1839.json no_backup/cache/public/288782f6475e076286d714aeb0dda24f43f1298026ee7a45902c0407942f5c8d.json no_backup/cache/public/3111e84832a5450
FILES before 26, after 26; removed 0: ; new 0: ; size changed 2: ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics/perf.json
## U5. Widget after opening the app; Diagnostics › Бързодействие after the update; new screens on the migrated data
WIDGET after opening the app: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_title ]; bounds [309 537 1023 1123]; texts: Книга на деня|Нощна тъма|Робъртс, Нора|; error text: 
WIDGET click catalog: 'widget_catalog' not on the home screen
WIDGET click scan: 'widget_scan' not on the home screen
WIDGET click event: 'widget_event' not on the home screen
WIDGET click app: 't:Chitalishte Yavorets|Читалище Яворец' not on the home screen
WARN: settings item =Диагностика|=Diagnostics not found
## NP-after-update (brief). New screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP after-update/01-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP after-update/02-more: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP after-update/em-01-open: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 0 → after 6 taps + a stroke 15
CAP after-update/em-02-stitched: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 15 → 6
EMB redo: 6 → 15
EMB save: text="Моите шевици" 
CAP after-update/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB share: chooser OPEN after 4 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP after-update/np-01-list: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2754 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP after-update/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=30 std=25.0
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2654 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" text="Няма интернет връзк
CAP after-update/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели · Няма интернет връзка
NEWSPAPER offline page content: mean=30 std=25.1
CAP after-update/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP after-update/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | 1912–1918. Прекъсване от вой · Балканската война (1912) пре · 17 дек. 1922. Възстановяване · 17 дек. 1922 · Възстановяване и официално у · Дейността се възобновява под
CAP after-update/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 1936. Дружество „Воля“. Ново · Ново въздържателно дружество · 1947. Решение за собствена с · Решение за собствена сграда · 1947. Решение за собствена с · Започва отчуждаване на терен
QUIZ ready after 2030 ms: text="Въпрос 1 от 5" text="Какво се случва в читалището през 1934 г.?" text="Първа копка" text="Проект „Глобални библиотеки“" text="Първият радиоапарат в селото" text="Организирано читалищно дело" content-desc="Избродирай отговорите. 0 верн
CAP after-update/qz-01-q1: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Първа копка · Проект „Глобални библиотеки“ · Първият радиоапарат в селото · Организирано читалищно дело
CAP after-update/qz-01-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Първа копка · Проект „Глобални библиотеки“ · Първият радиоапарат в селото · Организирано читалищно дело
CAP after-update/qz-06-result: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
QUIZ result: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
CAP after-update/st-01: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Тъмна · Размер на текста · Голям · Палитра
CAP after-update/st-02: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език
CAP after-update/st-03: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=16 ellipsized=0 | Език · Български · Сезонни украси · Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога
CAP after-update/st-04: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=16 ellipsized=0 | Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP after-update/11-event: targets=7 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
NP after-update: FATAL(any process)=0 of the app=0 ANR=0; app process 12269; logcat app errors: 0
## U6. Logcat of the whole part
FATAL/ANR since the install: FATAL(any process)=0 of the app=0 ANR=0
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: settings item =Диагностика|=Diagnostics not found
APP W/E lines (pids ['5421', '9137', '10226', '11362', '11633', '11706', '11771', '12269']): 84 in 12 groups
      16  W/Parcel: Expecting binder but got null!
      15  E/OpenGLRenderer: Unable to match the desired swap behavior.
       8  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       8  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       8  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/Gralloc4: allocator #.x is not supported
       4  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
       4  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       2  W/RemoteInputConnectionImpl: clearMetaKeyStates on inactive InputConnection
       2  E/FrameEvents: updateAcquireFence: Did not find frame.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#b#a#-#de#-#-a#dd-e#b#f#be, generation=#)
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5421', '9137', '10226', '11362', '11633', '11706', '11771', '12269']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 47
   skipped-frames events=47 max=120 total=2628
== Davey: 91
   davey events=91 max=2927ms median=1141ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## vis33a

```
part vis33a; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15700 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 2569 ms
MEM first-launch (raw) PSS=95370KB  Java=24404KB  Native=43796KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=182696KB  Views=11 Activities=1
MEM first-launch (trimmed) PSS=85773KB  Java=14436KB  Native=40372KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=12)  RSS=172268KB  Views=11 Activities=1
## T-bg-light. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP bg-light/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP bg-light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP bg-light/01c-home-3: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | 1 · ДЕК · Световен ден за борба срещу  · Информационна инициатива за  · ЧИТАЛИЩЕ · 3
CAP bg-light/01d-home-4: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | НАЙ-ЧЕТЕНИ И НОВИ · За теб · Пътят на пътя · Огънят на здрача · Дъхът на любовта · Забравеният звездите
CAP bg-light/01e-search-12: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | 12 · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP bg-light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-light/02b-filters: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP bg-light/02c-filters-2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=29 ellipsized=0 | Манипулатор за преместване с · патент/стандарт · нотно издание · Раздел (жанр) · Общ отдел · Философия. Психология
CAP bg-light/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP bg-light/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-light/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-light/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP bg-light/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP bg-light/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP bg-light/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP bg-light/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Студеният рекат · Още една · Към книгата · Затвори
CAP bg-light/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP bg-light/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
CAP bg-light/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP bg-light/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP bg-light/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP bg-light/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP bg-light/08b-news-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=29 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP bg-light/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP bg-light/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP bg-light/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP bg-light/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP bg-light/10-calendar: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP bg-light/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP bg-light/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP bg-light/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP bg-light/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP bg-light/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP bg-light/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP bg-light/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP bg-light/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP bg-light/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP bg-light/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време
CAP bg-light/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP bg-light/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP bg-light/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP bg-light/18b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP bg-light/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“ · Всеки ден друга книга от кат
CAP bg-light/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия · Версия 1.2.43 · ДАННИ
CAP bg-light/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP bg-light/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP bg-light/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP bg-light/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP bg-light/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP bg-light/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP bg-light/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP bg-light/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP bg-light/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP bg-light/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP bg-light/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP bg-light/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR bg-light: A11Y AGG: 56 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=53
## NP-bg-light-new (full). New screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP bg-light-new/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP bg-light-new/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта
CAP bg-light-new/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Моите книги · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP bg-light-new/01d-home-4: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP bg-light-new/01e-home-5: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | ВИТРИНА · Най търсени · Далечният морето · Дългият пътя · Дъхът на планините · Дъхът на спомените
CAP bg-light-new/02-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP bg-light-new/02b-more-2: targets=16 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=24 ellipsized=0 | Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · Контакти · Адрес, телефон, местоположен · ЗАНИМАНИЯ
CAP bg-light-new/02c-more-3: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=23 ellipsized=0 | Устав, отчети, юбилейният ве · Адрес, телефон, местоположен · ЗАНИМАНИЯ · Извези шевица · Бод по бод, като на кърпа · Старият вестник
CAP bg-light-new/em-01-open: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 0 → after 6 taps + a stroke 16
CAP bg-light-new/em-02-stitched: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 16 → 6
EMB redo: 6 → 16
EMB four-way mirror, 2 taps: 16 → 18 (+8 expected)
CAP bg-light-new/em-03-mirror: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
CAP bg-light-new/em-04-lower: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
CAP bg-light-new/em-05-template: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB save: text="Моите шевици" 
CAP bg-light-new/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB share: chooser OPEN after 3 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP bg-light-new/np-01-list: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
CAP bg-light-new/np-01b-list-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Баба Дамяна разказва (продъл · Възстановяването на селото с · СТАТИЯ 03 · СПОМЕНИ · Читалището — покровител и за · Спомени за читалището в запа · СТАТИЯ 04 · ИСТОРИЯ
NEWSPAPER first open: page label after 2622 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP bg-light-new/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=225 std=29.4
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
touch device: /dev/input/event2 x-max=32767 y-max=32767 pressure=11
NEWSPAPER double tap: diff vs page 24.69
NEWSPAPER pinch: diff vs page 25.39
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2609 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP bg-light-new/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER offline page content: mean=225 std=29.4
CAP bg-light-new/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP bg-light-new/tl-02: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | 1909. Организирано читалищно · Организирано читалищно дело · 1909. Организирано читалищно · Влади Илиев, Христо Лалев и  · 1912–1918. Прекъсване от вой · 1912–1918
CAP bg-light-new/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | 17 дек. 1922. Възстановяване · Възстановяване и официално у · Дейността се възобновява под · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание
CAP bg-light-new/tl-04: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 1927. Въздържателно дружеств · Въздържателно дружество „Бор · 1927. Въздържателно дружеств · Основано от активни читалищн · 1934. Първият радиоапарат в  · Първият радиоапарат в селото
CAP bg-light-new/tl-05: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 1936. Дружество „Воля“. Ново · Ново въздържателно дружество · 1947. Решение за собствена с · Решение за собствена сграда · 1947. Решение за собствена с · Започва отчуждаване на терен
CAP bg-light-new/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 17 март 1958. Първа копка. С · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го · След 1989. Трудни години — у
CAP bg-light-new/tl-07: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 17 март 1958. Първа копка. С · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го · След 1989. Трудни години — у
QUIZ ready after 2005 ms: text="Въпрос 1 от 5" text="Какво се случва в читалището през 1922 г.?" text="Театрален кръжец и зараждане на идеята" text="Възстановяване и официално учредяване" text="Прекъсване от войните" text="Организирано читалищно дело" content-desc="
CAP bg-light-new/qz-01-q1: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP bg-light-new/qz-01-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP bg-light-new/qz-02-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Въпрос 2 от 5 · Кой е авторът на „Калната ре · Таркуин Хол · Страшимир Кринчев · Июн Ли · Матю Греъм Скарсбрук
CAP bg-light-new/qz-03-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Въпрос 3 от 5 · Коя от тези книги е написана · Дъщерята на пеперудите · Глина · Sanktus · Във вихъра на танца
CAP bg-light-new/qz-04-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Въпрос 4 от 5 · В коя година: „Открита читал · 1936 · 1947 · 1952 · 1961
CAP bg-light-new/qz-05-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Въпрос 5 от 5 · Какво се случва в читалището · Първа копка · Проект „Глобални библиотеки“ · Първият радиоапарат в селото · Организирано читалищно дело
CAP bg-light-new/qz-06-result: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
QUIZ result: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
CAP bg-light-new/qz-07-again: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
QUIZ again the same day: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text
CAP bg-light-new/st-01: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP bg-light-new/st-02: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP bg-light-new/st-03: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=17 ellipsized=0 | Празници, сезони и обичаи: п · Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо
CAP bg-light-new/st-04: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | ИЗВЕСТИЯ · Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два 
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP bg-light-new/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP bg-light-new/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
NP bg-light-new: FATAL(any process)=0 of the app=0 ANR=0; app process 12468; logcat app errors: 0
## X-bg-light. „Дари спомен“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text=
## E-bg-light-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP bg-light-x/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue bg-light-x: text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-de
CAP bg-light-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list bg-light-x: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
EXTRA bg-light: FATAL(any process)=0 of the app=0 ANR=0; app process 12468
MEM bg-light-after-tour (raw) PSS=83111KB  Java=17500KB  Native=28920KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=11)  RSS=163144KB  Views=13 Activities=1
MEM bg-light-after-tour (trimmed) PSS=74921KB  Java=8932KB  Native=26404KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=11)  RSS=158920KB  Views=13 Activities=1
## T-bg-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP bg-dark/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP bg-dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Моите книги · Читателска карта
CAP bg-dark/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=37 ellipsized=0 | Предстоящи събития · Всички · 1 · ДЕК · Световен ден за борба срещу  · Информационна инициатива за 
CAP bg-dark/01d-home-4: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP bg-dark/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-dark/02b-filters: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP bg-dark/02c-filters-2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Манипулатор за преместване с · графично издание · аудиодокумент · продължаващо издание · патент/стандарт · нотно издание
CAP bg-dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP bg-dark/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-dark/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-dark/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP bg-dark/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP bg-dark/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP bg-dark/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP bg-dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Вила в Прованс  · Още една · Към книгата · Затвори
CAP bg-dark/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP bg-dark/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Вход · БИБЛИОТЕКА · Читателска карта · Въведена от теб карта · Моите книги · Заети книги и срокове за връ
CAP bg-dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP bg-dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP bg-dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP bg-dark/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP bg-dark/08b-news-2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP bg-dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP bg-dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP bg-dark/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP bg-dark/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP bg-dark/10-calendar: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP bg-dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP bg-dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP bg-dark/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP bg-dark/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP bg-dark/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP bg-dark/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP bg-dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP bg-dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP bg-dark/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP bg-dark/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време
CAP bg-dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP bg-dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP bg-dark/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP bg-dark/18b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP bg-dark/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP bg-dark/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия
CAP bg-dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP bg-dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP bg-dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP bg-dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP bg-dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP bg-dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP bg-dark/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP bg-dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP bg-dark/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP bg-dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP bg-dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP bg-dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR bg-dark: A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=55
## NP-bg-dark-new (brief). New screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP bg-dark-new/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP bg-dark-new/02-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP bg-dark-new/em-01-open: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 47 → after 6 taps + a stroke 54
CAP bg-dark-new/em-02-stitched: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 54 → 48
EMB redo: 48 → 54
EMB save: text="Моите шевици" 
CAP bg-dark-new/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP bg-dark-new/np-01-list: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2678 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP bg-dark-new/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=30 std=25.0
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2653 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP bg-dark-new/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER offline page content: mean=30 std=25.0
CAP bg-dark-new/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP bg-dark-new/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | 17 дек. 1922. Възстановяване · Възстановяване и официално у · Дейността се възобновява под · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание
CAP bg-dark-new/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 17 март 1958. Първа копка. С · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го · След 1989. Трудни години — у
QUIZ ready after 2015 ms: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
CAP bg-dark-new/qz-01-q1: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
CAP bg-dark-new/qz-01-answered: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
QUIZ q1: no next button: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалищет
CAP bg-dark-new/qz-06-result: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=23 ellipsized=0 | Устав, отчети, юбилейният ве · Адрес, телефон, местоположен · ЗАНИМАНИЯ · Извези шевица · Бод по бод, като на кърпа · Старият вестник
QUIZ result: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text=
QUIZ: no share button: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Ис
CAP bg-dark-new/st-01: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP bg-dark-new/st-02: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP bg-dark-new/st-03: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=17 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP bg-dark-new/st-04: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=17 ellipsized=0 | ИЗВЕСТИЯ · Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два 
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP bg-dark-new/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
NP bg-dark-new: FATAL(any process)=0 of the app=0 ANR=0; app process 23602; logcat app errors: 0
## X-bg-dark. „Дари спомен“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text=
## E-bg-dark-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP bg-dark-x/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue bg-dark-x: text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-de
CAP bg-dark-x/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP bg-dark-x/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search bg-dark-x: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP bg-dark-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list bg-dark-x: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
EXTRA bg-dark: FATAL(any process)=0 of the app=0 ANR=0; app process 23602
MEM bg-dark-after-tour (raw) PSS=85744KB  Java=22320KB  Native=33908KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=180820KB  Views=20 Activities=1
MEM bg-dark-after-tour (trimmed) PSS=77304KB  Java=11864KB  Native=33024KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=176056KB  Views=13 Activities=1
## VA. Accessibility findings over the tours; crashes of the whole part
A11Y AGG: 175 screens analysed, 0 dumps failed; totals MISSING=30 DOUBLE=0 SAME-LABEL=10 SMALL(<48dp)=122
== MISSING: 14 distinct
   View@[42,1982][524,2108]  [2 screens: 02-more, 12-more]
   View@[556,1982][1038,2108]  [2 screens: 02-more, 12-more]
   View@[42,296][1038,312]  [2 screens: st-03, st-04]
   View@[42,2115][777,2127]  [1 screens: 01-home]
   View@[809,2115][1080,2127]  [1 screens: 01-home]
   View@[42,296][524,303]  [1 screens: qz-01-answered]
   View@[556,296][1038,303]  [1 screens: qz-01-answered]
   View@[0,2036][1080,2127]  [1 screens: 01d-home-4]
   View@[42,2030][1038,2127]  [1 screens: 10-calendar]
   View@[42,2321][524,2400]  [1 screens: 13-gallery]
   View@[556,2321][1038,2400]  [1 screens: 13-gallery]
   View@[42,296][524,344]  [1 screens: 02b-more-2]
   View@[0,2017][1080,2127]  [1 screens: 02b-more-2]
   View@[0,2057][1080,2127]  [1 screens: 01d-home-4]
== SMALL: 31 distinct
   ''  [6 screens: 01-home, 02b-more-2, 10-calendar, qz-01-answered, st-03, st-04]
   'Манипулатор за преместване с п'  [5 screens: 02b-filters, 02c-filters-2, 09c-reader-sheet, 09d-share-sheet, 11c-event-share]
   'Сигнатура 82-П24'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Инвентарен номер 12'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Устав, отчети, юбилейният вест'  [2 screens: 02c-more-3, qz-06-result]
   'Адрес, телефон, местоположение'  [2 screens: 02c-more-3, qz-06-result]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [2 screens: 02e-shelf, 02f-shelf-2]
   'Безсрамна добродетел, Робъртс,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Белият дома, Николай Симеонов,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Далечният морето'  [1 screens: 01c-home-3]
   'Дългият пътя'  [1 screens: 01c-home-3]
   'Дъхът на планините'  [1 screens: 01c-home-3]
   '12 -те вятъра, Гарфилд, Джудит'  [1 screens: 02e-shelf]
   'Аз обичам Ню Йорк, Келк, Линдз'  [1 screens: 02e-shelf]
   'Ако върнеш времето назад, Потъ'  [1 screens: 02e-shelf]
   'Алтъна, Никова, Ивелина'  [1 screens: 02e-shelf]
   'Анатомът, Андахази, Федерико'  [1 screens: 02e-shelf]
   'Белият звездите, Диана Христов'  [1 screens: 02e-shelf]
   'Всичко'  [1 screens: 02f-shelf-2]
   'Заглавие'  [1 screens: 02f-shelf-2]
   'Автор'  [1 screens: 02f-shelf-2]
   'ISBN'  [1 screens: 02f-shelf-2]
   'Белият вятъра, Петър Здравков'  [1 screens: 02f-shelf-2]
VIS vis33a (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0
contact sheets: 22 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2552 мс, последен 1340 мс | Пълно показване: медиана 2668 мс, последно 2206 мс | Топъл старт · 2 | Първи кадър: медиана 665 мс, последен 774 мс | Насечени кадри по екрани | embro
DIAG SCREEN (scrolled): text="Версия 1.2.43 (2000300)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2552 мс, последен 1340 мс" text="Пълно показване: медиана 2668 мс, последно 2206 мс" text="Топъл старт · 2" text="Първи кадър: медиана 665 мс, последен 774 мс" text="Насечени кадри по екрани" text="embroidery: 6,0 % от 84 кадъра · най-бавен 934 мс" text="CPU време на кадъра (без видеокартата): средно 348 мс, най-бавен 1389 мс" text="home: 4,1 % от 613 кадъра · най-бавен 1142 мс" text="CPU време на кадъра (без видеокартата): средно 292 мс, най-бавен 1536 мс" text="more: 2,4 % от 251 кадъра · най-бавен 670 мс" text="CPU време на кадъра (без видеокартата): средно 308 мс, най-бавен 993 мс" text=
APP W/E lines (pids ['5473', '6206', '12468', '18599', '23602']): 417 in 92 groups
      26  W/Parcel: Expecting binder but got null!
      25  E/OpenGLRenderer: Unable to match the desired swap behavior.
      22  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
      17  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       8  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       7  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       5  W/Gralloc4: allocator #.x is not supported
       5  W/BasicSecureTextField: 	at pq#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at gf#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at s#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at hf#.I#(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at hf#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at dz.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at h#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       5  W/RemoteInputConnectionImpl: setComposingRegion on inactive InputConnection
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at cd#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
contact sheets: 23 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5473', '6206', '12468', '18599', '23602']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 36
   skipped-frames events=36 max=71 total=1439
== Davey: 77
   davey events=77 max=2270ms median=814ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## vis33b

```
part vis33b; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3651 ms
MEM first-launch (raw) PSS=86833KB  Java=12672KB  Native=17944KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=5)  RSS=113656KB  Views=11 Activities=1
MEM first-launch (trimmed) PSS=71113KB  Java=11092KB  Native=15272KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=5)  RSS=105944KB  Views=11 Activities=1
## T-en-light. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [en-US], rotation 0)
CAP en-light/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Latest news · БИБЛИОТЕКА · · November 25, 2026 · Ден на четенето 2026 – „Чете · Scan · Library card
CAP en-light/01c-home-3: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | 1 · DEC · Световен ден за борба срещу  · Информационна инициатива за  · ЧИТАЛИЩЕ · 3
CAP en-light/01d-home-4: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · POPULAR AND NEW · For you
CAP en-light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-light/02b-filters: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=30 ellipsized=0 | Drag handle · Filters · Reset filters · Available only · Document type · книга
CAP en-light/02c-filters-2: targets=25 MISSING=2 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=4 | front: app | texts=29 ellipsized=0 | Drag handle · патент/стандарт · нотно издание · Section (genre) · General works · Philosophy. Psychology
CAP en-light/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Best match  ✓ · Title (A–Z) · Author (A–Z) · Year (newest first) · Year (oldest first) · Recently added
CAP en-light/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-light/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-light/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Clear · Everything · Title · Author · ISBN
CAP en-light/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Not on the shelf · Availability as of Nov 9, 20 · Closed · opens tomorrow at 0 · Want to read
CAP en-light/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-light/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-light/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Suggestion: Историята на сел · Another one · Open the book · Close
CAP en-light/05-my: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Sample library card with nam · This is how your card will l · Sign in · Add library card · LIBRARY · Library card
CAP en-light/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Sample library card with nam · This is how your card will l · Sign in · Add library card · LIBRARY · Library card
CARD added 'TEST-12345': text="LIBRARY CARD" text="“Vasil Levski – 1922”" text="—" text="Reader no. TEST-12345" content-desc="Barcode for card TEST-12345" text="Show card" text="You entered this number; it hasn’t been verified by the library. It is stored encrypted on this device only
CAP en-light/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345 · Show card
CAP en-light/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Close · LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345
CAP en-light/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
CAP en-light/08-news: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP en-light/08b-news-2: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=24 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP en-light/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · Reading mode · Aa
CAP en-light/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · Reading mode · Aa
CAP en-light/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Close sheet · Drag handle · Reading mode · Font size · Aa · Small text
CAP en-light/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-light/10-calendar: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=41 ellipsized=0 | News · Calendar · Subscribe to the calendar · Calendar view · All · Библиотека
CAP en-light/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-light/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-light/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-light/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-light/12b-more-2: targets=16 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=24 ellipsized=0 | Documents & archive · Statute, reports, jubilee ne · Contacts · Address, phone, location · PASTIMES · Embroider a pattern
CAP en-light/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 photos · Фотодокументална изложба · 4 photos · Фолклорна група „Явор“ · 6 photos · Клуб за народни танци
CAP en-light/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Have old photos? Donate a me · Photo 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP en-light/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 9 · Close · 1 / 9 · Share · Open on the website
CAP en-light/16-contacts: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Community Centre “Vasil Levs · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CAP en-light/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Contact persons · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Email · chitalishte_yavorec@abv.bg · Opening hours
CAP en-light/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-light/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-light/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-light/18b-settings-2: targets=11 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=17 ellipsized=0 | Black (OLED) · Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English
CAP en-light/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Shake for “Surprise me” · Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an · Add “Book of the day”
CAP en-light/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Choose notifications · Loans, events, messages and  · UPDATES · Automatic updates · Checked on launch and twice  · Check for updates
CAP en-light/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Text size · Multiplies the font size set · Small · Standard · Large · Extra large
CAP en-light/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
CAP en-light/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
CAP en-light/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Notifications are prepared o · Messages · Messages the centre sends to · News · A new post on the website · Events
CAP en-light/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | See also: Политика за повери · Last updated: November 22, 2 · Who processes the data · “Chitalishte Yavorets” is th · Principle · The app collects as little d
CAP en-light/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Purpose · The app provides information · Content · News, events, photos and tex · Book availability · Catalogue availability is in
CAP en-light/18k-about: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Chitalishte Yavorets · Community Centre “Vasil Levs · Version 1.2.43 (2000300) · The official mobile app of t · Where the data comes from · News, events, photos, docume
CAP en-light/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.43 (2000300)
CAP en-light/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.43 (2000300)
CAP en-light/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Sample library card with nam · This is how your card will l · Reader sign-in · Reader number · PIN (from the library) · Show PIN
CAP en-light/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
CAP en-light/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
TOUR en-light: A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=14 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=62
## NP-en-light-new (brief). New screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [en-US], rotation 0)
CAP en-light-new/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-light-new/02-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-light-new/em-01-open: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB stitches: start 0 → after 6 taps + a stroke 16
CAP en-light-new/em-02-stitched: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB undo: 16 → 6
EMB redo: 6 → 16
EMB save: text="My patterns" 
CAP en-light-new/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB share: chooser OPEN after 3 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP en-light-new/np-01-list: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | The old newspaper · Jubilee newspaper · 1959 · Twenty articles from the jub · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2833 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
CAP en-light-new/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Page 1 · Back · Баба Дамяна разказва · Open in another app · Share
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=225 std=29.4
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2990 ms: content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
CAP en-light-new/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Page 1 · Back · Баба Дамяна разказва · Open in another app · Share
NEWSPAPER offline page content: mean=225 std=29.4
CAP en-light-new/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Timeline · From 1900 to today · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP en-light-new/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | 17 дек. 1922. Възстановяване · Възстановяване и официално у · Дейността се възобновява под · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание
CAP en-light-new/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 17 март 1958. Първа копка. С · 17 март 1958 · Първа копка · Самооблагане 3% по Закона за · 1961. Открита читалищната сг · Открита читалищната сграда
QUIZ ready after 2043 ms: text="Question 1 of 5" text="What happens at the centre in 1922?" text="Театрален кръжец и зараждане на идеята" text="Възстановяване и официално учредяване" text="Прекъсване от войните" text="Организирано читалищно дело" content-desc="Embro
CAP en-light-new/qz-01-q1: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Question 1 of 5 · What happens at the centre i · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP en-light-new/qz-01-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Question 1 of 5 · What happens at the centre i · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP en-light-new/qz-06-result: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Tomorrow will be better — Ya · 1/5 · 1 correct out of 5 · Embroider your answers · Streak: 1 day in a row · New questions tomorrow.
QUIZ result: text="Tomorrow will be better — Yavorets has more to tell." text="1/5" text="1 correct out of 5" text="Embroider your answers" text="Streak: 1 day in a row" text="New questions tomorrow." text="Share the result" text="Close" content-desc="Back" text="Know Yavorets" 
QUIZ share: chooser OPEN after 2 s; fg android/com.android.internal.app.ChooserActivity
CAP en-light-new/st-01: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-light-new/st-02: targets=11 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=17 ellipsized=0 | Black (OLED) · Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English
CAP en-light-new/st-03: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Holidays, seasons and tradit · Shake for “Surprise me” · Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an
CAP en-light-new/st-04: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=17 ellipsized=0 | NOTIFICATIONS · Choose notifications · Loans, events, messages and  · UPDATES · Automatic updates · Checked on launch and twice 
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP en-light-new/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
NP en-light-new: FATAL(any process)=0 of the app=0 ANR=0; app process 13256; logcat app errors: 0
## X-en-light. „Дари спомен“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [en-US], rotation 0)
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history of the centre since 1900" text="Know Ya
## E-en-light-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [en-US], rotation 0)
CAP en-light-x/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Clear · Everything · Title · Author · ISBN
EMPTY catalogue en-light-x: text="qqzzxxqq" content-desc="Clear" text="Everything" text="Title" text="Author" text="ISBN" text="Keyword" text="No books match this search." text="Try another word, check the spelling or remove filters." text="Catalogue" content-desc="Surprise me" content-desc="Shelf" content-desc="Sort" content-
CAP en-light-x/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Search books, news, events…] | Search · Back · Search books, news, events… · Scan barcode · All · Books
CAP en-light-x/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxq · Search · Back · Clear · All · Books
EMPTY search en-light-x: text="qqzzxxq" content-desc="Search" content-desc="Back" content-desc="Clear" text="All" text="Books" text="News" text="Events" text="Pages" text="No results" text="Try another word or a shorter search." 
CAP en-light-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
WANT list en-light-x: text="Your list is empty" text="Mark a book with “Want to read” on its catalogue page — here you’ll see whether it’s on the shelf." content-desc="Back" text="Want to read" 
EXTRA en-light: FATAL(any process)=0 of the app=0 ANR=0; app process 13256
MEM en-light-after-tour (raw) PSS=78438KB  Java=14640KB  Native=26508KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=19)  RSS=158140KB  Views=13 Activities=1
MEM en-light-after-tour (trimmed) PSS=74771KB  Java=10012KB  Native=24648KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=19)  RSS=158272KB  Views=13 Activities=1
## T-en-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
CAP en-dark/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Latest news · БИБЛИОТЕКА · · November 25, 2026 · Ден на четенето 2026 – „Чете · My books · Library card
CAP en-dark/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | My books · Library card · Want to read · Contacts · CALENDAR · Upcoming events
CAP en-dark/01d-home-4: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | New arrivals · Open catalogue · Closed · opens tomorrow at 0 · Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3
CAP en-dark/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-dark/02b-filters: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=30 ellipsized=0 | Drag handle · Filters · Reset filters · Available only · Document type · книга
CAP en-dark/02c-filters-2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=29 ellipsized=0 | Drag handle · патент/стандарт · нотно издание · Section (genre) · General works · Philosophy. Psychology
CAP en-dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Best match  ✓ · Title (A–Z) · Author (A–Z) · Year (newest first) · Year (oldest first) · Recently added
CAP en-dark/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-dark/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-dark/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Clear · Everything · Title · Author · ISBN
CAP en-dark/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Not on the shelf · Availability as of Nov 9, 20 · Closed · opens tomorrow at 0 · Want to read
CAP en-dark/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-dark/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Suggestion: Последният селот · Another one · Open the book · Close
CAP en-dark/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Borrowed books and due dates
CAP en-dark/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Borrowed books and due dates
CAP en-dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345 · Show card
CAP en-dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Close · LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345
CAP en-dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
CAP en-dark/08-news: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP en-dark/08b-news-2: targets=22 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=26 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP en-dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · Reading mode · Aa
CAP en-dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · Reading mode · Aa
CAP en-dark/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Close sheet · Drag handle · Reading mode · Font size · Aa · Small text
CAP en-dark/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-dark/10-calendar: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=41 ellipsized=0 | News · Calendar · Subscribe to the calendar · Calendar view · All · Библиотека
CAP en-dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-dark/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-dark/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-dark/12b-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=25 ellipsized=0 | Photos from the website · Old photos for the archive · Documents & archive · Statute, reports, jubilee ne · Contacts · Address, phone, location
CAP en-dark/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 photos · Фотодокументална изложба · 4 photos · Фолклорна група „Явор“ · 6 photos · Клуб за народни танци
CAP en-dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Have old photos? Donate a me · Photo 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP en-dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 9 · Close · 1 / 9 · Share · Open on the website
CAP en-dark/16-contacts: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Community Centre “Vasil Levs · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CAP en-dark/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Contact persons · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Email · chitalishte_yavorec@abv.bg · Opening hours
CAP en-dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-dark/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-dark/18b-settings-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English · Seasonal decorations
CAP en-dark/18c-settings-3: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Shake for “Surprise me” · Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an · Add “Book of the day”
CAP en-dark/18d-settings-4: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | A different catalogue book o · NOTIFICATIONS · Choose notifications · Loans, events, messages and  · UPDATES · Automatic updates
CAP en-dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Text size · Multiplies the font size set · Small · Standard · Large · Extra large
CAP en-dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
CAP en-dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
CAP en-dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Notifications are prepared o · Messages · Messages the centre sends to · News · A new post on the website · Events
CAP en-dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | See also: Политика за повери · Last updated: November 22, 2 · Who processes the data · “Chitalishte Yavorets” is th · Principle · The app collects as little d
CAP en-dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Purpose · The app provides information · Content · News, events, photos and tex · Book availability · Catalogue availability is in
CAP en-dark/18k-about: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Chitalishte Yavorets · Community Centre “Vasil Levs · Version 1.2.43 (2000300) · The official mobile app of t · Where the data comes from · News, events, photos, docume
CAP en-dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.43 (2000300)
CAP en-dark/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Start-up times and screen sm · Version 1.2.43 (2000300) · Profile: waiting · Cold start · 4 · First frame: median 3138 ms, · Fully drawn: median 3471 ms,
CAP en-dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Sample library card with nam · This is how your card will l · Reader sign-in · Reader number · PIN (from the library) · Show PIN
CAP en-dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
CAP en-dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
TOUR en-dark: A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=9 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=58
## NP-en-dark-new (brief). New screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
CAP en-dark-new/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-dark-new/02-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-dark-new/em-01-open: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB stitches: start 17 → after 6 taps + a stroke 2
CAP en-dark-new/em-02-stitched: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB undo: 2 → 11
EMB redo: 11 → 2
EMB save: text="My patterns" 
CAP en-dark-new/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB share: chooser OPEN after 3 s; fg android/com.android.internal.app.ChooserActivity
EMB end: front app
CAP en-dark-new/np-01-list: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | The old newspaper · Jubilee newspaper · 1959 · Twenty articles from the jub · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2799 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
CAP en-dark-new/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Page 1 · Back · Баба Дамяна разказва · Open in another app · Share
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=30 std=25.0
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 3090 ms: content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" text="No internet connection" 
CAP en-dark-new/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Баба Дамяна разказва. Page 1 · Back · Баба Дамяна разказва · Open in another app · Share · No internet connection
NEWSPAPER offline page content: mean=30 std=25.1
CAP en-dark-new/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Timeline · From 1900 to today · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP en-dark-new/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 17 дек. 1922. Възстановяване · Дейността се възобновява под · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание · Уставът е приет на 22 януари
CAP en-dark-new/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 17 март 1958. Първа копка. С · Самооблагане 3% по Закона за · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го
QUIZ: no question in 45 s: text="Tomorrow will be better — Yavorets has more to tell." text="1/5" text="1 correct out of 5" text="Embroider your answers" text="Streak: 1 day in a row" text="New questions tomorrow." text="Share the result" text="Close" 
CAP en-dark-new/qz-01-q1: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Tomorrow will be better — Ya · 1/5 · 1 correct out of 5 · Embroider your answers · Streak: 1 day in a row · New questions tomorrow.
CAP en-dark-new/qz-01-answered: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Gallery · Photos from the website · Donate a memory · Old photos for the archive · Documents & archive · Statute, reports, jubilee ne
QUIZ q1: no next button: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history
CAP en-dark-new/qz-06-result: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=23 ellipsized=0 | Statute, reports, jubilee ne · Address, phone, location · PASTIMES · Embroider a pattern · Stitch by stitch, like on a  · The old newspaper
QUIZ result: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history of the centre since 1900" text="Know Ya
QUIZ: no share button: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timelin
CAP en-dark-new/st-01: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-dark-new/st-02: targets=11 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=17 ellipsized=0 | Black (OLED) · Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English
CAP en-dark-new/st-03: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Seasonal decorations · Holidays, seasons and tradit · Shake for “Surprise me” · Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret
CAP en-dark-new/st-04: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Add “Book of the day” · A different catalogue book o · NOTIFICATIONS · Choose notifications · Loans, events, messages and  · UPDATES
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP en-dark-new/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
NP en-dark-new: FATAL(any process)=0 of the app=0 ANR=0; app process 23133; logcat app errors: 0
## X-en-dark. „Дари спомен“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history of the centre since 1900" text="Know Ya
## E-en-dark-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
CAP en-dark-x/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Clear · Everything · Title · Author · ISBN
EMPTY catalogue en-dark-x: text="qqzzxxqq" content-desc="Clear" text="Everything" text="Title" text="Author" text="ISBN" text="Keyword" text="No books match this search." text="Try another word, check the spelling or remove filters." text="Catalogue" content-desc="Surprise me" content-desc="Shelf" content-desc="Sort" content-
CAP en-dark-x/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Search books, news, events…] | Search · Back · Search books, news, events… · Scan barcode · All · Books
CAP en-dark-x/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxq · Search · Back · Clear · All · Books
EMPTY search en-dark-x: text="qqzzxxq" content-desc="Search" content-desc="Back" content-desc="Clear" text="All" text="Books" text="News" text="Events" text="Pages" text="No results" text="Try another word or a shorter search." 
CAP en-dark-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
WANT list en-dark-x: text="Your list is empty" text="Mark a book with “Want to read” on its catalogue page — here you’ll see whether it’s on the shelf." content-desc="Back" text="Want to read" 
EXTRA en-dark: FATAL(any process)=0 of the app=0 ANR=0; app process 23133
MEM en-dark-after-tour (raw) PSS=83485KB  Java=20204KB  Native=31276KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=15)  RSS=172920KB  Views=20 Activities=1
MEM en-dark-after-tour (trimmed) PSS=76590KB  Java=11652KB  Native=30120KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=15)  RSS=169784KB  Views=13 Activities=1
## VA. Accessibility findings over the tours; crashes of the whole part
A11Y AGG: 156 screens analysed, 0 dumps failed; totals MISSING=34 DOUBLE=0 SAME-LABEL=10 SMALL(<48dp)=132
== MISSING: 24 distinct
   View@[42,1937][524,2064]  [2 screens: 02-more, 12-more]
   View@[556,1937][1038,2064]  [2 screens: 02-more, 12-more]
   View@[84,296][370,365]  [1 screens: st-02]
   View@[396,296][683,365]  [1 screens: st-02]
   View@[709,296][996,365]  [1 screens: st-02]
   View@[1055,616][1080,742]  [1 screens: 08-news]
   View@[1055,448][1080,511]  [1 screens: 08b-news-2]
   View@[0,2042][1080,2127]  [1 screens: 08b-news-2]
   View@[0,2027][1080,2127]  [1 screens: 12b-more-2]
   View@[42,2321][524,2400]  [1 screens: 13-gallery]
   View@[556,2321][1038,2400]  [1 screens: 13-gallery]
   View@[42,296][1038,317]  [1 screens: 18c-settings-3]
   View@[84,296][370,319]  [1 screens: st-02]
   View@[396,296][683,319]  [1 screens: st-02]
   View@[709,296][996,319]  [1 screens: st-02]
   View@[42,296][1038,307]  [1 screens: st-04]
   View@[53,192][429,277]  [1 screens: 02c-filters-2]
   View@[450,192][988,277]  [1 screens: 02c-filters-2]
   View@[42,2020][1038,2127]  [1 screens: 05-my]
   View@[42,296][524,320]  [1 screens: 12b-more-2]
   View@[556,296][1038,320]  [1 screens: 12b-more-2]
   View@[84,296][370,309]  [1 screens: 18b-settings-2]
   View@[396,296][683,309]  [1 screens: 18b-settings-2]
   View@[709,296][996,309]  [1 screens: 18b-settings-2]
== SMALL: 31 distinct
   ''  [7 screens: 02c-filters-2, 05-my, 12b-more-2, 18b-settings-2, 18c-settings-3, st-02 …]
   'Drag handle'  [5 screens: 02b-filters, 02c-filters-2, 09c-reader-sheet, 09d-share-sheet, 11c-event-share]
   'Call number 82-П24'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Inventory number 12'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'All'  [2 screens: 01d-home-4, 08b-news-2]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [2 screens: 02e-shelf, 02f-shelf-2]
   'Безсрамна добродетел, Робъртс,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Белият дома, Николай Симеонов,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Световен ден за борба срещу СП'  [1 screens: 01-home]
   'Statute, reports, jubilee news'  [1 screens: qz-06-result]
   'Address, phone, location'  [1 screens: qz-06-result]
   '12 -те вятъра, Гарфилд, Джудит'  [1 screens: 02e-shelf]
   'Аз обичам Ню Йорк, Келк, Линдз'  [1 screens: 02e-shelf]
VIS vis33b (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 0
contact sheets: 20 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2947 мс, последен 1486 мс | Пълно показване: медиана 2947 мс, последно 1882 мс | Топъл старт · 2 | Първи кадър: медиана 785 мс, последен 839 мс | Насечени кадри по екрани | quiz:
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2947 мс, последен 1486 мс" text="Пълно показване: медиана 2947 мс, последно 1882 мс" text="Топъл старт · 2" text="Първи кадър: медиана 785 мс, последен 839 мс" text="Насечени кадри по екрани" text="quiz: 13,5 % от 155 кадъра · най-бавен 786 мс" text="CPU време на кадъра (без видеокартата): средно 216 мс, най-бавен 964 мс" text="embroidery: 6,0 % от 166 кадъра · най-бавен 1517 мс" text="CPU време на кадъра (без видеокартата): средно 413 мс, най-бавен 2040 мс" text="home: 4,5 % от 599 кадъра · най-бавен 1707 мс" text="CPU време на кадъра (без видеокартата): средно 404 мс, най-бавен 1815 мс" text="onboarding: 2,7 % от 37 кад
APP W/E lines (pids ['5264', '6868', '13256', '18172', '23133']): 436 in 93 groups
      29  W/Parcel: Expecting binder but got null!
      28  E/OpenGLRenderer: Unable to match the desired swap behavior.
      14  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
      12  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       8  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/RemoteInputConnectionImpl: setComposingRegion on inactive InputConnection
       7  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       5  W/Gralloc4: allocator #.x is not supported
       5  W/BasicSecureTextField: 	at pq#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at gf#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at s#.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at hf#.I#(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at hf#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at dz.c(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       5  W/BasicSecureTextField: 	at h#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at cd#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: 	at w#.b(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: 	at w#.a(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
contact sheets: 21 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5264', '6868', '13256', '18172', '23133']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 70
   skipped-frames events=70 max=195 total=3177
== Davey: 206
   davey events=206 max=3865ms median=840ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## vis36x

```
part vis36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4028 ms
MEM first-launch (raw) PSS=75540KB  Java=14556KB  Native=21304KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=162976KB  Views=12 Activities=1
MEM first-launch (trimmed) PSS=77572KB  Java=12708KB  Native=18716KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=21)  RSS=159152KB  Views=12 Activities=1
## T-bg-light. All screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP bg-light/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP bg-light/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP bg-light/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Сканирай · Читателска карта · Искам да прочета · Контакти · КАЛЕНДАР · Предстоящи събития
CAP bg-light/01d-home-4: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · НАЙ-ЧЕТЕНИ И НОВИ · За теб
CAP bg-light/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-light/02b-filters: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=26 ellipsized=0 | Манипулатор за преместване с · Филтри · Без филтри · Само налични · Вид документ · книга
CAP bg-light/02c-filters-2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Манипулатор за преместване с · Раздел (жанр) · Общ отдел · Философия. Психология · Религия · Обществени науки
CAP bg-light/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Най-подходящи  ✓ · Заглавие (А–Я) · Автор (А–Я) · Година (нови първо) · Година (стари първо) · Нови постъпления
CAP bg-light/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-light/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP bg-light/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP bg-light/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Не е на рафта · Наличност към 09.11.2026 · Затворено · отваря утре в 08 · Искам да прочета
CAP bg-light/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP bg-light/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Попитай библиотеката · Кажи ми, когато е на рафта · Библиографски данни · Издателство · Сиела, Русе · Година
CAP bg-light/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Предложение: Забравеният изг · Още една · Към книгата · Затвори
CAP bg-light/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP bg-light/05b-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
CAP bg-light/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345 · Покажи картата
CAP bg-light/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Затвори · ЧИТАТЕЛСКА КАРТА · НЧ „Васил Левски – 1922“ · — · Читателски № TEST-12345 · Баркод на карта TEST-12345
CAP bg-light/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
CAP bg-light/08-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP bg-light/08b-news-2: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=28 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP bg-light/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP bg-light/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · Режим за четене · Аа
CAP bg-light/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Затваряне на таблицата · Манипулатор за преместване с · Режим за четене · Размер на шрифта · Аа · Малък шрифт
CAP bg-light/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP bg-light/10-calendar: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP bg-light/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP bg-light/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
CAP bg-light/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP bg-light/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP bg-light/12b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP bg-light/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 6 снимки · Клуб за народни танци
CAP bg-light/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP bg-light/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP bg-light/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта · Отвори сайта на читалището
CAP bg-light/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Лица за контакт · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Имейл · chitalishte_yavorec@abv.bg · Работно време
CAP bg-light/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP bg-light/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
CAP bg-light/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP bg-light/18b-settings-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP bg-light/18c-settings-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP bg-light/18d-settings-4: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия
CAP bg-light/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP bg-light/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP bg-light/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP bg-light/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP bg-light/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Виж и: Политика за поверител · Последна актуализация: 22 но · Кой обработва данните · Приложението „Читалище Яворе · Принцип · Приложението събира възможно
CAP bg-light/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Предназначение · Приложението предоставя инфо · Съдържание · Новините, събитията, снимкит · Наличност на книгите · Наличността в каталога е инф
CAP bg-light/18k-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.43 (2000300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP bg-light/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP bg-light/18m-diagnostics-2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Тук приложението записва тех · Сподели · Изчисти · Бързодействие · Времената на стартиране и пл · Версия 1.2.43 (2000300)
CAP bg-light/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход за читатели · Читателски номер · ПИН (от библиотеката) · Покажи ПИН-а
CAP bg-light/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP bg-light/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
TOUR bg-light: A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=7 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=53
## NP-bg-light-new (brief). New screens (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP bg-light-new/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP bg-light-new/02-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP bg-light-new/em-01-open: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB stitches: start 0 → after 6 taps + a stroke 17
CAP bg-light-new/em-02-stitched: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB undo: 17 → 6
EMB redo: 6 → 17
EMB save: text="Моите шевици" 
CAP bg-light-new/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Платно за шевица, 15 на 15 к · Цвят на конеца · Бордо · Злато · Черно · Кремаво
EMB share: chooser OPEN after 4 s; fg com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher
EMB end: front app
CAP bg-light-new/np-01-list: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Старият вестник · Юбилеен вестник · 1959 · Двадесет статии от юбилейния · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2924 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP bg-light-new/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=225 std=29.4
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2740 ms: content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-desc="Сподели" 
CAP bg-light-new/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Страни · Назад · Баба Дамяна разказва · Отвори във външно приложение · Сподели
NEWSPAPER offline page content: mean=225 std=29.4
CAP bg-light-new/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Лента на времето · От 1900 г. до днес · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP bg-light-new/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 17 дек. 1922. Възстановяване · Дейността се възобновява под · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание · Уставът е приет на 22 януари
CAP bg-light-new/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 17 март 1958. Първа копка. С · Самооблагане 3% по Закона за · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го
QUIZ ready after 2046 ms: text="Въпрос 1 от 5" text="Какво се случва в читалището през 1922 г.?" text="Театрален кръжец и зараждане на идеята" text="Възстановяване и официално учредяване" text="Прекъсване от войните" text="Организирано читалищно дело" content-desc="
CAP bg-light-new/qz-01-q1: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP bg-light-new/qz-01-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Театрален кръжец и зараждане · Възстановяване и официално у · Прекъсване от войните · Организирано читалищно дело
CAP bg-light-new/qz-06-result: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Утре ще е по-добре — Яворец  · 1/5 · 1 верни от 5 · Избродирай отговорите · Серия: 1 ден поред · Нови въпроси — утре.
QUIZ result: text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден поред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" content-desc="Назад" text="Познай Яворец" 
QUIZ share: chooser OPEN after 2 s; fg com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher
CAP bg-light-new/st-01: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP bg-light-new/st-02: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език · Български
CAP bg-light-new/st-03: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Разклащане за „Изненадай ме“ · Разклати телефона в каталога · УИДЖЕТИ · Добави уиджета „Читалище Яво · Срокове за връщане, следващо · Добави „Книга на деня“
CAP bg-light-new/st-04: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Избери известията · Заемания, събития, съобщения · ОБНОВЛЕНИЯ · Автоматично обновяване · Проверка при отваряне и два  · Провери за нова версия
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP bg-light-new/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
NP bg-light-new: FATAL(any process)=0 of the app=0 ANR=0; app process 10598; logcat app errors: 0
## X-bg-light. „Дари спомен“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Устав, отчети, юбилейният вестник" text="Адрес, телефон, местоположение" text="ЗАНИМАНИЯ" text="Извези шевица" text="Бод по бод, като на кърпа" text="Старият вестник" text="Статии от юбилейния вестник" text="Лента на времето" text="Историята на читалището от 1900 г." text="Познай Яворец" text=
## E-bg-light-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP bg-light-x/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue bg-light-x: text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-de
CAP bg-light-x/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP bg-light-x/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search bg-light-x: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP bg-light-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list bg-light-x: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
EXTRA bg-light: FATAL(any process)=0 of the app=0 ANR=0; app process 10598
MEM bg-light-after-tour (raw) PSS=86180KB  Java=14620KB  Native=34440KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=62)  RSS=200972KB  Views=11 Activities=1
MEM bg-light-after-tour (trimmed) PSS=83196KB  Java=12980KB  Native=28144KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=62)  RSS=198644KB  Views=11 Activities=1
## T-en-dark. All screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
CAP en-dark/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-dark/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Latest news · БИБЛИОТЕКА · · November 25, 2026 · Ден на четенето 2026 – „Чете · My books · Library card
CAP en-dark/01c-home-3: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=37 ellipsized=0 | Upcoming events · All · 1 · DEC · Световен ден за борба срещу  · Информационна инициатива за 
CAP en-dark/01d-home-4: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Дъхът на спомените — том 3 · Гласът на реката · Забравеният морето — том 3 · Черният изгрева · POPULAR AND NEW · For you
CAP en-dark/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-dark/02b-filters: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=30 ellipsized=0 | Drag handle · Filters · Reset filters · Available only · Document type · книга
CAP en-dark/02c-filters-2: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=29 ellipsized=0 | Drag handle · патент/стандарт · нотно издание · Section (genre) · General works · Philosophy. Psychology
CAP en-dark/02d-sort: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Best match  ✓ · Title (A–Z) · Author (A–Z) · Year (newest first) · Year (oldest first) · Recently added
CAP en-dark/02e-shelf: targets=48 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=14 | front: app | texts=51 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-dark/02f-shelf-2: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=22 | front: app | texts=47 ellipsized=0 | Search everything · Scan barcode · Everything · Title · Author · ISBN
CAP en-dark/02g-search-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Clear · Everything · Title · Author · ISBN
CAP en-dark/03-book: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Спомен за здрача · Веска Пенчева · Not on the shelf · Availability as of Nov 9, 20 · Closed · opens tomorrow at 0 · Want to read
CAP en-dark/03b-book-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-dark/03c-book-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Ask the library · Notify me when it’s on the s · Bibliographic details · Publisher · Сиела, Русе · Year
CAP en-dark/04-surprise: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Suggestion: Златният пролетт · Another one · Open the book · Close
CAP en-dark/05-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Borrowed books and due dates
CAP en-dark/05b-my-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Sign in · LIBRARY · Library card · Card you entered · My books · Borrowed books and due dates
CAP en-dark/06-card: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345 · Show card
CAP en-dark/06b-card-full: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Close · LIBRARY CARD · “Vasil Levski – 1922” · — · Reader no. TEST-12345 · Barcode for card TEST-12345
CAP en-dark/07-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
CAP en-dark/08-news: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP en-dark/08b-news-2: targets=21 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=27 ellipsized=0 | News · Calendar · Search news · All · Saved · Библиотека
CAP en-dark/09-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · Reading mode · Aa
CAP en-dark/09b-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  July 25, 2026 · Групата за народни танци при · Групата за народни танци при · Reading mode · Aa
CAP en-dark/09c-reader-sheet: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Close sheet · Drag handle · Reading mode · Font size · Aa · Small text
CAP en-dark/09d-share-sheet: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-dark/10-calendar: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=41 ellipsized=0 | News · Calendar · Subscribe to the calendar · Calendar view · All · Библиотека
CAP en-dark/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-dark/11b-event-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
CAP en-dark/11c-event-share: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=7 ellipsized=1 [A card with a QR code — for In] | Close sheet · Drag handle · Share · Share as an image · A card with a QR code — for  · Share the link
CAP en-dark/12-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-dark/12b-more-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Gallery · Photos from the website · Donate a memory · Old photos for the archive · Documents & archive · Statute, reports, jubilee ne
CAP en-dark/13-gallery: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 30 photos · Фотодокументална изложба · 4 photos · Фолклорна група „Явор“ · 6 photos · Клуб за народни танци
CAP en-dark/14-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Have old photos? Donate a me · Photo 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP en-dark/15-viewer: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Photo 1 of 9 · Close · 1 / 9 · Share · Open on the website
CAP en-dark/16-contacts: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Email the centre · Email · Show the centre on the map · Map · Open the centre’s website
CAP en-dark/16b-contacts-2: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Contact persons · Председател: Пламен Христов · Секретар: Даниела Цвяткова · Email · chitalishte_yavorec@abv.bg · Opening hours
CAP en-dark/17-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-dark/17b-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Декларации · May 14, 2026 ·  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
CAP en-dark/18-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-dark/18b-settings-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English · Seasonal decorations
CAP en-dark/18c-settings-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an · Add “Book of the day” · A different catalogue book o
CAP en-dark/18d-settings-4: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | UPDATES · Automatic updates · Checked on launch and twice  · Check for updates · Version 1.2.43 · DATA
CAP en-dark/18e-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Text size · Multiplies the font size set · Small · Standard · Large · Extra large
CAP en-dark/18f-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
CAP en-dark/18g-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
CAP en-dark/18h-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Notifications are prepared o · Messages · Messages the centre sends to · News · A new post on the website · Events
CAP en-dark/18i-privacy-policy: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | See also: Политика за повери · Last updated: November 22, 2 · Who processes the data · “Chitalishte Yavorets” is th · Principle · The app collects as little d
CAP en-dark/18j-terms: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Purpose · The app provides information · Content · News, events, photos and tex · Book availability · Catalogue availability is in
CAP en-dark/18k-about: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Chitalishte Yavorets · Community Centre “Vasil Levs · Version 1.2.43 (2000300) · The official mobile app of t · Where the data comes from · News, events, photos, docume
CAP en-dark/18l-diagnostics: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | The app records technical er · Share · Clear · Performance · Start-up times and screen sm · Version 1.2.43 (2000300)
CAP en-dark/18m-diagnostics-2: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Version 1.2.43 (2000300) · Profile: waiting · Cold start · 4 · First frame: median 1419 ms, · Fully drawn: median 1723 ms, · Warm start · 1
CAP en-dark/19-login: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Sample library card with nam · This is how your card will l · Reader sign-in · Reader number · PIN (from the library) · Show PIN
CAP en-dark/20-scanner: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
CAP en-dark/20b-scan-manual: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Enter the number manually · The barcode scanner comes wi · The ISBN (10 or 13 digits un · ISBN or inventory number · Cancel · Search
TOUR en-dark: A11Y AGG: 55 screens analysed, 0 dumps failed; totals MISSING=7 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=57
## NP-en-dark-new (brief). New screens (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
CAP en-dark-new/01-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Search books, news, events…] | “Vasil Levski – 1922” · Yavorets village · Messages · Search · Search books, news, events… · Scan barcode
CAP en-dark-new/02-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | THE CENTRE · Messages · Announcements and invitation · Events · Community centre calendar · Activities
CAP en-dark-new/em-01-open: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB stitches: start 16 → after 6 taps + a stroke 3
CAP en-dark-new/em-02-stitched: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB undo: 3 → 12
EMB redo: 12 → 3
EMB save: text="My patterns" 
CAP en-dark-new/em-06-after-save: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Embroidery canvas, 15 by 15  · Thread colour · Burgundy · Gold · Black · Cream
EMB share: chooser OPEN after 3 s; fg com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher
EMB end: front app
CAP en-dark-new/np-01-list: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | The old newspaper · Jubilee newspaper · 1959 · Twenty articles from the jub · СТАТИЯ 01 · СПОМЕНИ · Баба Дамяна разказва · Спомен от Освобождението — д
NEWSPAPER first open: page label after 2610 ms (-1 = none in 100 s): content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
CAP en-dark-new/np-02-reader: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Page 1 · Back · Баба Дамяна разказва · Open in another app · Share
NEWSPAPER page content (std of the brightness, ≈0 = blank): mean=30 std=25.0
NEWSPAPER: no zoom button: content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
NEWSPAPER: no next-page button (one page?)
NEWSPAPER logcat: ; FATAL(any process)=0 of the app=0 ANR=0
offline: airplane=1
NEWSPAPER reopened OFFLINE: after 2547 ms: content-desc="Баба Дамяна разказва. Page 1 of 1. Pinch or double-tap to zoom." content-desc="Back" text="Баба Дамяна разказва" content-desc="Open in another app" content-desc="Share" 
CAP en-dark-new/np-05-offline: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Баба Дамяна разказва. Page 1 · Back · Баба Дамяна разказва · Open in another app · Share
NEWSPAPER offline page content: mean=30 std=25.0
CAP en-dark-new/tl-01: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Timeline · From 1900 to today · 1900. Театрален кръжец и зар · Театрален кръжец и зараждане · 1900. Театрален кръжец и зар · Ученици от Севлиевската гимн
CAP en-dark-new/tl-03: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 17 дек. 1922. Възстановяване · Възстановяване и официално у · Дейността се възобновява под · 1923–1924. Устав и държавно  · 1923–1924 · Устав и държавно признание
CAP en-dark-new/tl-06: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | 17 март 1958. Първа копка. С · Самооблагане 3% по Закона за · 1961. Открита читалищната сг · Открита читалищната сграда · 1961. Открита читалищната сг · Нова сграда с библиотека, го
QUIZ: no question in 45 s: text="Tomorrow will be better — Yavorets has more to tell." text="1/5" text="1 correct out of 5" text="Embroider your answers" text="Streak: 1 day in a row" text="New questions tomorrow." text="Share the result" text="Close" 
CAP en-dark-new/qz-01-q1: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Tomorrow will be better — Ya · 1/5 · 1 correct out of 5 · Embroider your answers · Streak: 1 day in a row · New questions tomorrow.
CAP en-dark-new/qz-01-answered: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Activities · Groups, clubs, projects · About us · History and mission · Gallery · Photos from the website
QUIZ q1: no next button: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history
CAP en-dark-new/qz-06-result: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=23 ellipsized=0 | Statute, reports, jubilee ne · Address, phone, location · PASTIMES · Embroider a pattern · Stitch by stitch, like on a  · The old newspaper
QUIZ result: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history of the centre since 1900" text="Know Ya
QUIZ: no share button: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timelin
CAP en-dark-new/st-01: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP en-dark-new/st-02: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Black (OLED) · Pure black background in the · Colours from wallpaper · Material You colours from yo · Language · English
CAP en-dark-new/st-03: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Shake for “Surprise me” · Shake the phone in the catal · WIDGETS · Add the “Chitalishte Yavoret · Due dates, the next event an · Add “Book of the day”
CAP en-dark-new/st-04: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=17 ellipsized=0 | Loans, events, messages and  · UPDATES · Automatic updates · Checked on launch and twice  · Check for updates · Version 1.2.43
WARN: settings item Седмичен преглед|Weekly digest not found
SETTINGS: no digest row
CAP en-dark-new/11-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Tuesday, December 1, 2026, i · Световен ден за борба срещу  · An event from the centre’s a · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Add to calendar
NP en-dark-new: FATAL(any process)=0 of the app=0 ANR=0; app process 19512; logcat app errors: 0
## X-en-dark. „Дари спомен“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
MORE: tile '=Дари спомен|=Donate a memory' not found: text="Statute, reports, jubilee newspaper" text="Address, phone, location" text="PASTIMES" text="Embroider a pattern" text="Stitch by stitch, like on a towel" text="The old newspaper" text="Articles from the jubilee newspaper" text="Timeline" text="The history of the centre since 1900" text="Know Ya
## E-en-dark-x. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [en-US], rotation 0)
CAP en-dark-x/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Clear · Everything · Title · Author · ISBN
EMPTY catalogue en-dark-x: text="qqzzxxqq" content-desc="Clear" text="Everything" text="Title" text="Author" text="ISBN" text="Keyword" text="No books match this search." text="Try another word, check the spelling or remove filters." text="Catalogue" content-desc="Surprise me" content-desc="Shelf" content-desc="Sort" content-
CAP en-dark-x/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Search books, news, events…] | Search · Back · Search books, news, events… · Scan barcode · All · Books
CAP en-dark-x/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Search · Back · Clear · All · Books
EMPTY search en-dark-x: text="qqzzxxqq" content-desc="Search" content-desc="Back" content-desc="Clear" text="All" text="Books" text="News" text="Events" text="Pages" text="No results" text="Try another word or a shorter search." 
CAP en-dark-x/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Your list is empty · Mark a book with “Want to re · Back · Want to read
WANT list en-dark-x: text="Your list is empty" text="Mark a book with “Want to read” on its catalogue page — here you’ll see whether it’s on the shelf." content-desc="Back" text="Want to read" 
EXTRA en-dark: FATAL(any process)=0 of the app=0 ANR=0; app process 19512
MEM en-dark-after-tour (raw) PSS=86102KB  Java=14792KB  Native=32104KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=64)  RSS=201944KB  Views=11 Activities=1
MEM en-dark-after-tour (trimmed) PSS=82779KB  Java=12252KB  Native=26240KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=64)  RSS=199308KB  Views=11 Activities=1
## VA. Accessibility findings over the tours; crashes of the whole part
A11Y AGG: 156 screens analysed, 0 dumps failed; totals MISSING=21 DOUBLE=0 SAME-LABEL=10 SMALL(<48dp)=116
== MISSING: 13 distinct
   View@[42,1982][524,2108]  [2 screens: 02-more, 12-more]
   View@[556,1982][1038,2108]  [2 screens: 02-more, 12-more]
   View@[42,1937][524,2064]  [2 screens: 02-more, 12-more]
   View@[556,1937][1038,2064]  [2 screens: 02-more, 12-more]
   View@[42,2115][777,2127]  [1 screens: 01-home]
   View@[809,2115][1080,2127]  [1 screens: 01-home]
   View@[42,2030][1038,2127]  [1 screens: 10-calendar]
   View@[42,2321][524,2400]  [1 screens: 13-gallery]
   View@[556,2321][1038,2400]  [1 screens: 13-gallery]
   View@[42,296][1038,305]  [1 screens: st-03]
   View@[0,2111][1080,2127]  [1 screens: 01d-home-4]
   View@[1051,616][1080,742]  [1 screens: 08-news]
   View@[1051,448][1080,511]  [1 screens: 08b-news-2]
== SMALL: 41 distinct
   'Манипулатор за преместване с п'  [5 screens: 02b-filters, 02c-filters-2, 09c-reader-sheet, 09d-share-sheet, 11c-event-share]
   'Drag handle'  [5 screens: 02b-filters, 02c-filters-2, 09c-reader-sheet, 09d-share-sheet, 11c-event-share]
   ''  [3 screens: 01-home, 10-calendar, st-03]
   'Сигнатура 82-П24'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Инвентарен номер 12'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Call number 82-П24'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Inventory number 12'  [3 screens: 03-book, 03b-book-2, 03c-book-3]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [2 screens: 02e-shelf, 02f-shelf-2]
   'Безсрамна добродетел, Робъртс,'  [2 screens: 02e-shelf, 02f-shelf-2]
   'Белият дома, Николай Симеонов,'  [2 screens: 02e-shelf, 02f-shelf-2]
   '12 -те вятъра, Гарфилд, Джудит'  [1 screens: 02e-shelf]
   'Аз обичам Ню Йорк, Келк, Линдз'  [1 screens: 02e-shelf]
   'Ако върнеш времето назад, Потъ'  [1 screens: 02e-shelf]
   'Алтъна, Никова, Ивелина'  [1 screens: 02e-shelf]
   'Анатомът, Андахази, Федерико'  [1 screens: 02e-shelf]
   'Белият звездите, Диана Христов'  [1 screens: 02e-shelf]
   'Всичко'  [1 screens: 02f-shelf-2]
   'Заглавие'  [1 screens: 02f-shelf-2]
   'Автор'  [1 screens: 02f-shelf-2]
   'ISBN'  [1 screens: 02f-shelf-2]
   'Белият вятъра, Петър Здравков'  [1 screens: 02f-shelf-2]
   'Белият детството, Симеон Колев'  [1 screens: 02f-shelf-2]
   'Всички'  [1 screens: 08b-news-2]
   'Запазени'  [1 screens: 08b-news-2]
VIS vis36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR 1
contact sheets: 20 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 1723 мс, последен 1723 мс | Пълно показване: медиана 2069 мс, последно 2330 мс | Топъл старт · 2 | Първи кадър: медиана 1250 мс, последен 1102 мс | Пълно показване: медиана 1583 
DIAG SCREEN (scrolled): text="Студен старт · 5" text="Първи кадър: медиана 1723 мс, последен 1723 мс" text="Пълно показване: медиана 2069 мс, последно 2330 мс" text="Топъл старт · 2" text="Първи кадър: медиана 1250 мс, последен 1102 мс" text="Пълно показване: медиана 1583 мс, последно 1403 мс" text="Насечени кадри по екрани" text="quiz: 16,0 % от 175 кадъра · най-бавен 675 мс" text="CPU време на кадъра (без видеокартата): средно 167 мс, най-бавен 859 мс" text="embroidery: 8,2 % от 184 кадъра · най-бавен 1122 мс" text="CPU време на кадъра (без видеокартата): средно 307 мс, най-бавен 1687 мс" text="my: 4,2 % от 48 кадъра · най-бавен 249 мс" text="CPU време на кадъра (без видеокартата): средно 259 мс, най-бавен 505 мс
APP W/E lines (pids ['4302', '5226', '10598', '14865', '19512']): 1390 in 148 groups
     368  W/Codec2Client: query -- param skipped: index = #.
     255  W/ColorUtils: expected specified color aspects (#:#:#:#)
     113  W/HWUI: Image decoding logging dropped!
      92  E/MediaCodec: Media Quality Service not found.
      92  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      92  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      30  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      30  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      10  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       8  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       7  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.k()(r#-map-id-aca#eab#aedba#ac#b
       6  W/g.chyavorec.app: Missing inline cache for void rq#.u()
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       5  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       5  W/HWUI: Unknown dataspace #
       5  W/AMessage: failed to deliver message as target handler # is gone.
       4  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       4  W/BasicSecureTextField: 	at w#.b(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: 	at br#.d(r#-map-id-aca#eab#aedba#ac#b#e#c#b#fc#b#dac#b#e#ebd#:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@d#ce#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#deb#
contact sheets: 21 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4302', '5226', '10598', '14865', '19512']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 42
   skipped-frames events=42 max=86 total=1811
== Davey: 128
   davey events=128 max=1812ms median=852ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w25a33

```
part w25a33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3577 ms
## A1. „Отворено сега“ on a fresh install, the device's own date and time zone
device: Sun Nov 29 18:24:53 UTC 2026; time zone property 'Etc/UTC'
BADGE natural (device Sun 2026-11-29 18:25 UTC): home [Затворено · отваря утре в 08:00] book [Затворено · отваря утре в 08:00] contacts [Затворено · отваря утре в 08:00]; expected /./: OK
CONTACTS hours on the screen: text="Работно време" text="Понеделник: 08:00 – 16:30" text="Петък: 08:00 – 16:00" text="Събота: Почивен ден" 
## A2. The badge by device time (time zone Europe/Sofia). With Mon–Thu 08:00–16:30, Fri 08:00–16:00, Sat–Sun closed:
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-11-29 20:26 EET
device date now: Mon Nov 30 10:00:02 EET 2026
BADGE mon-1000 (device Mon 2026-11-30 10:01 EET): home [Отворено до 16:30] book [Отворено до 16:30] contacts [Отворено до 16:30]; expected /Отворено до 16:30/: OK
device date now: Mon Nov 30 16:10:02 EET 2026
BADGE mon-1610 (device Mon 2026-11-30 16:10 EET): home [Затваря скоро — до 16:30] book [Затваря скоро — до 16:30] contacts [Затваря скоро — до 16:30]; expected /Затваря скоро — до 16:30/: OK
device date now: Mon Nov 30 16:31:02 EET 2026
BADGE mon-1631 (device Mon 2026-11-30 16:31 EET): home [Затворено · отваря утре в 08:00] book [Затворено · отваря утре в 08:00] contacts [Затворено · отваря утре в 08:00]; expected /отваря утре в 08:00/: OK
device date now: Tue Dec  1 06:30:02 EET 2026
BADGE tue-0630 (device Tue 2026-12-01 06:30 EET): home [Затворено · отваря днес в 08:00] book [Затворено · отваря днес в 08:00] contacts [Затворено · отваря днес в 08:00]; expected /отваря днес в 08:00/: OK
device date now: Tue Dec  1 08:00:32 EET 2026
BADGE tue-0800 (device Tue 2026-12-01 08:01 EET): home [Отворено до 16:30] book [Отворено до 16:30] contacts [Отворено до 16:30]; expected /Отворено до 16:30/: OK
device date now: Fri Dec  4 15:29:02 EET 2026
BADGE fri-1529 (device Fri 2026-12-04 15:29 EET): home [Отворено до 16:00] book [Отворено до 16:00] contacts [Отворено до 16:00]; expected /Отворено до 16:00/: OK
device date now: Fri Dec  4 15:45:02 EET 2026
BADGE fri-1545 (device Fri 2026-12-04 15:45 EET): home [Затваря скоро — до 16:00] book [Затваря скоро — до 16:00] contacts [Затваря скоро — до 16:00]; expected /Затваря скоро — до 16:00/: OK
device date now: Fri Dec  4 17:00:02 EET 2026
BADGE fri-1700 (device Fri 2026-12-04 17:00 EET): home [Затворено · отваря в понеделник в 08:00] book [Затворено · отваря в понеделник в 08:00] contacts [Затворено · отваря в понеделник в 08:00]; expected /отваря в понеделник в 08:00/: OK
device date now: Sat Dec  5 12:00:02 EET 2026
BADGE sat-1200 (device Sat 2026-12-05 12:00 EET): home [Затворено · отваря в понеделник в 08:00] book [Затворено · отваря в понеделник в 08:00] contacts [Затворено · отваря в понеделник в 08:00]; expected /отваря в понеделник в 08:00/: OK
device date now: Sun Dec  6 12:00:03 EET 2026
BADGE sun-1200 (device Sun 2026-12-06 12:00 EET): home [Затворено · отваря утре в 08:00] book [Затворено · отваря утре в 08:00] contacts [Затворено · отваря утре в 08:00]; expected /отваря утре в 08:00/: OK
## A2b. The badge changes by itself: Monday, from before 16:00 to after 16:00, on the Contacts screen (no restart)
device date now: Mon Nov 30 15:58:42 EET 2026
BADGE live, at 15:59:09: [Отворено до 16:30]
BADGE live, at 16:00:36: [Затваря скоро — до 16:30] (changed without a restart: OK)
## A2c. English and dark (Monday 10:00)
device date now: Mon Nov 30 10:00:02 EET 2026
BADGE en-dark-mon-1000 (device Mon 2026-11-30 10:01 EET): home [Open until 16:30] book [Open until 16:30] contacts [Open until 16:30]; expected /Open until 16:30/: OK
device date now: Fri Dec  4 17:00:02 EET 2026
BADGE en-dark-fri-1700 (device Fri 2026-12-04 17:00 EET): home [Closed · opens on Monday at 08:00] book [Closed · opens on Monday at 08:00] contacts [Closed · opens on Monday at 08:00]; expected /opens on Monday at 08:00/: OK
## A2d. Another device time zone: America/New_York, Monday 03:00 there = 10:00 in Bulgaria
timezone → America/New_York: prop America/New_York; device Fri 2026-12-04 10:01 EST
device date now: Mon Nov 30 03:00:03 EST 2026
BADGE ny-mon-0300 (device Mon 2026-11-30 03:01 EST): home [Отворено до 16:30] book [Отворено до 16:30] contacts [Отворено до 16:30]; expected /Отворено до 16:30/: OK
timezone → Etc/UTC: prop Etc/UTC; device Mon 2026-11-30 08:01 UTC
device date now: Sun Nov 29 18:40:55 UTC 2026
WARN: tab bar not reached
device date restored: Sun Nov 29 18:42:04 UTC 2026
## E-empty-light. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
WARN: tab bar not reached
CAP empty-light/60-empty-catalog: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=3 ellipsized=0 | System UI keeps stopping · App info · Close app
EMPTY catalogue empty-light: text="System UI keeps stopping" text="App info" text="Close app" 
WARN: tab bar not reached
CAP empty-light/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list empty-light: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## E-empty-dark. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP empty-dark/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue empty-dark: text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-de
CAP empty-dark/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP empty-dark/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search empty-dark: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP empty-dark/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list empty-dark: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## E-empty-landscape. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (2400x1080 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 1)
CAP empty-landscape/60-empty-catalog: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · qqzzxxqq
EMPTY catalogue empty-landscape: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" 
CAP empty-landscape/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP empty-landscape/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search empty-landscape: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP empty-landscape/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list empty-landscape: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## A4. Tab switch: three screencaps right after the tap and the settled frame; the scroll position over a switch; Back from a book
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
TAB-ENTRY 01-news: content area against the settled frame (shots 1, 2, 3 → 4): 58.70 56.24 0.00 
TAB-ENTRY 02-more: content area against the settled frame (shots 1, 2, 3 → 4): 65.17 6.11 0.04 
TAB-ENTRY 03-catalog: content area against the settled frame (shots 1, 2, 3 → 4): 26.10 20.68 16.62 
TAB-ENTRY 04-home: content area against the settled frame (shots 1, 2, 3 → 4): 81.88 3.22 0.14 
TAB-ENTRY 05-my: content area against the settled frame (shots 1, 2, 3 → 4): 99.80 2.60 0.13 
TAB-ENTRY 06-news: content area against the settled frame (shots 1, 2, 3 → 4): 82.89 0.00 0.00 
TAB-ENTRY 07-home: content area against the settled frame (shots 1, 2, 3 → 4): 58.83 0.00 0.00 
TAB-ENTRY 08-more: content area against the settled frame (shots 1, 2, 3 → 4): 81.78 0.00 0.00 
TAB-ENTRY 09-catalog: content area against the settled frame (shots 1, 2, 3 → 4): 26.10 20.71 0.00 
TAB-STATE home (scrolled, → more → back): texts kept 100% of 32 texts; picture difference 0.00
TAB-STATE news (scrolled, → more → back): texts kept 100% of 27 texts; picture difference 0.00
TAB-STATE more (scrolled, → home → back): texts kept 100% of 22 texts; picture difference 0.00
TAB-STATE catalog (scrolled, → more → back): texts kept 100% of 35 texts; picture difference 0.00
TAB-STATE my (scrolled, → more → back): texts kept 100% of 21 texts; picture difference 0.00
BACK from a book: against the settled list (shots 1–4 → 5): 33.16 24.73 0.00 0.00 ; the list before against after: 0.00
## A6. Animations off (the three animation scales 0): tabs, quiz answer, event, „Дари спомен“
CAP anim0/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP anim0/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP anim0/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP anim0/03-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP anim0/04-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP anim0/05-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP anim0/05b-more-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP anim0/15-quiz: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Първа копка · Проект „Глобални библиотеки“ · Първият радиоапарат в селото · Организирано читалищно дело
CAP anim0/15b-quiz-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Първа копка · Проект „Глобални библиотеки“ · Първият радиоапарат в селото · Организирано читалищно дело
CAP anim0/20-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT anim0 back from the leaf: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" 
CALENDAR anim0: fg com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity; helper: 
CAP anim0/20c-event-after-calendar: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT anim0 after the calendar: ''; content-desc="Вторник, 1 декември 2026, след 2 дни, Отворено в календара" text="Световен ден за борба срещу СПИН" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, пл. 
CAP anim0/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
DONATE anim0: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE anim0 picker: fg com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity; text="This app can only access the photos you select" text="Recent" content-desc="Photo taken on Nov 29, 2026, 6:56:44 PM" content-desc="Photo taken on Nov 29, 2026, 6:53:27 PM" content-desc="Photo ta
DONATE anim0 after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP anim0/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
SMOKE anim0: FATAL(any process)=0 of the app=0 ANR=0; app process 19659
## A9. Crashes and ANRs of the whole part
W25A w25a33 (API 33): FATAL(any process)=3 of the app=0 ANR=0; FATAL lines 3, ANR 0
contact sheets: 15 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 19 | Първи кадър: медиана 1915 мс, последен 886 мс | Пълно показване: медиана 2230 мс, последно 1099 мс | Топъл старт · 5 | Първи кадър: медиана 141 мс, последен 895 мс | Насечени кадри по екрани | home:
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 19" text="Първи кадър: медиана 1915 мс, последен 886 мс" text="Пълно показване: медиана 2230 мс, последно 1099 мс" text="Топъл старт · 5" text="Първи кадър: медиана 141 мс, последен 895 мс" text="Насечени кадри по екрани" text="home: 2,7 % от 1145 кадъра · най-бавен 1718 мс" text="CPU време на кадъра (без видеокартата): средно 254 мс, най-бавен 1792 мс" text="my: 2,3 % от 132 кадъра · най-бавен 335 мс" text="CPU време на кадъра (без видеокартата): средно 228 мс, най-бавен 478 мс" text="catalog: 1,3 % от 307 кадъра · най-бавен 286 мс" text="CPU време на кадъра (без видеокартата): средно 208 мс, най-бавен 645 мс" text="want-to-read: 0,0 % от 213 кадъра 
APP W/E lines (pids ['5308', '6884', '7649', '8218', '8620', '9049', '9436', '9799', '10217', '10615', '11321', '11944', '12627', '12924', '13316', '14101', '14655', '18467', '19659']): 294 in 20 groups
      49  E/OpenGLRenderer: Unable to match the desired swap behavior.
      41  W/Parcel: Expecting binder but got null!
      33  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      33  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
      33  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      33  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      33  W/Gralloc4: allocator #.x is not supported
      12  W/RemoteInputConnectionImpl: setComposingRegion on inactive InputConnection
       4  W/RemoteInputConnectionImpl: getSurroundingText on inactive InputConnection
       3  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       3  W/RemoteInputConnectionImpl: getTextBeforeCursor on inactive InputConnection
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#ba-#b#-#-abd#-#f#b#d#a#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=b#eaf#c-bc#-#ea-#-de#b#c#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#af#bf-#ef#-#eb-#f#b-#fd#d, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#ebd#-#-#-a#dd-#bc#f#a#b, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#df#b#-a#d#-#f#e-a#f-e#f#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#db#b#-#b-#a#-#f#-#b#af#a#e#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#f#cd-#b#-#dac-#c-#f#a#a#, generation=#)
       2  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at android.security.net.config.Network
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bc#-ee#-#-#db#-edc#ac#, generation=#)
contact sheets: 16 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5308', '6884', '7649', '8218', '8620', '9049', '9436', '9799', '10217', '10615', '11321', '11944', '12627', '12924', '13316', '14101', '14655', '18467', '19659']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 77
   skipped-frames events=77 max=97 total=3782
== Davey: 132
   davey events=132 max=2615ms median=1124ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 5 block(s) {'FATAL': 5} → crashes.txt
```

## w25a36x

```
part w25a36x; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 7842 ms
## A1. „Отворено сега“ on a fresh install, the device's own date and time zone
device: Sun Nov 29 18:43:12 UTC 2026; time zone property 'Etc/UTC'
BADGE natural (device Sun 2026-11-29 18:44 UTC): home [Затворено · отваря утре в 08:00] book [Затворено · отваря утре в 08:00] contacts [Затворено · отваря утре в 08:00]; expected /./: OK
CONTACTS hours on the screen: text="Работно време" text="Понеделник: 08:00 – 16:30" text="Петък: 08:00 – 16:00" text="Събота: Почивен ден" 
## A2. The badge by device time (time zone Europe/Sofia). With Mon–Thu 08:00–16:30, Fri 08:00–16:00, Sat–Sun closed:
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-11-29 20:44 EET
device date now: Mon Nov 30 10:00:03 EET 2026
BADGE mon-1000 (device Mon 2026-11-30 10:01 EET): home [Отворено до 16:30] book [Отворено до 16:30] contacts [Отворено до 16:30]; expected /Отворено до 16:30/: OK
device date now: Mon Nov 30 16:10:02 EET 2026
BADGE mon-1610 (device Mon 2026-11-30 16:11 EET): home [Затваря скоро — до 16:30] book [Затваря скоро — до 16:30] contacts [Затваря скоро — до 16:30]; expected /Затваря скоро — до 16:30/: OK
device date now: Mon Nov 30 16:31:02 EET 2026
BADGE mon-1631 (device Mon 2026-11-30 16:32 EET): home [Затворено · отваря утре в 08:00] book [Затворено · отваря утре в 08:00] contacts [Затворено · отваря утре в 08:00]; expected /отваря утре в 08:00/: OK
device date now: Tue Dec  1 06:30:02 EET 2026
BADGE tue-0630 (device Tue 2026-12-01 06:31 EET): home [Затворено · отваря днес в 08:00] book [Затворено · отваря днес в 08:00] contacts [Затворено · отваря днес в 08:00]; expected /отваря днес в 08:00/: OK
device date now: Tue Dec  1 08:00:32 EET 2026
BADGE tue-0800 (device Tue 2026-12-01 08:01 EET): home [Отворено до 16:30] book [Отворено до 16:30] contacts [Отворено до 16:30]; expected /Отворено до 16:30/: OK
device date now: Fri Dec  4 15:29:02 EET 2026
BADGE fri-1529 (device Fri 2026-12-04 15:30 EET): home [Отворено до 16:00] book [Отворено до 16:00] contacts [Затваря скоро — до 16:00]; expected /Отворено до 16:00/: MISMATCH
device date now: Fri Dec  4 15:45:02 EET 2026
BADGE fri-1545 (device Fri 2026-12-04 15:46 EET): home [Затваря скоро — до 16:00] book [Затваря скоро — до 16:00] contacts [Затваря скоро — до 16:00]; expected /Затваря скоро — до 16:00/: OK
device date now: Fri Dec  4 17:00:02 EET 2026
BADGE fri-1700 (device Fri 2026-12-04 17:01 EET): home [Затворено · отваря в понеделник в 08:00] book [Затворено · отваря в понеделник в 08:00] contacts [Затворено · отваря в понеделник в 08:00]; expected /отваря в понеделник в 08:00/: OK
device date now: Sat Dec  5 12:00:02 EET 2026
BADGE sat-1200 (device Sat 2026-12-05 12:01 EET): home [Затворено · отваря в понеделник в 08:00] book [Затворено · отваря в понеделник в 08:00] contacts [Затворено · отваря в понеделник в 08:00]; expected /отваря в понеделник в 08:00/: OK
device date now: Sun Dec  6 12:00:02 EET 2026
BADGE sun-1200 (device Sun 2026-12-06 12:01 EET): home [Затворено · отваря утре в 08:00] book [Затворено · отваря утре в 08:00] contacts [Затворено · отваря утре в 08:00]; expected /отваря утре в 08:00/: OK
## A2b. The badge changes by itself: Monday, from before 16:00 to after 16:00, on the Contacts screen (no restart)
device date now: Mon Nov 30 15:58:42 EET 2026
BADGE live, at 15:59:24: [Отворено до 16:30]
BADGE live, at 16:00:51: [Затваря скоро — до 16:30] (changed without a restart: OK)
## A2c. English and dark (Monday 10:00)
device date now: Mon Nov 30 10:00:02 EET 2026
BADGE en-dark-mon-1000 (device Mon 2026-11-30 10:01 EET): home [Open until 16:30] book [Open until 16:30] contacts [Open until 16:30]; expected /Open until 16:30/: OK
device date now: Fri Dec  4 17:00:02 EET 2026
BADGE en-dark-fri-1700 (device Fri 2026-12-04 17:01 EET): home [Closed · opens on Monday at 08:00] book [Closed · opens on Monday at 08:00] contacts [Closed · opens on Monday at 08:00]; expected /opens on Monday at 08:00/: OK
## A2d. Another device time zone: America/New_York, Monday 03:00 there = 10:00 in Bulgaria
timezone → America/New_York: prop America/New_York; device Fri 2026-12-04 10:01 EST
device date now: Mon Nov 30 03:00:03 EST 2026
BADGE ny-mon-0300 (device Mon 2026-11-30 03:01 EST): home [Отворено до 16:30] book [Отворено до 16:30] contacts [Отворено до 16:30]; expected /Отворено до 16:30/: OK
timezone → Etc/UTC: prop Etc/UTC; device Mon 2026-11-30 08:01 UTC
device date now: Sun Nov 29 19:03:11 UTC 2026
device date restored: Sun Nov 29 19:03:44 UTC 2026
## E-empty-light. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP empty-light/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue empty-light: text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-de
CAP empty-light/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP empty-light/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search empty-light: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP empty-light/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list empty-light: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## E-empty-dark. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
CAP empty-dark/60-empty-catalog: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | qqzzxxqq · Изчисти · Всичко · Заглавие · Автор · ISBN
EMPTY catalogue empty-dark: text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Ключова дума" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" content-desc="Изненадай ме" content-desc="Полица" content-de
CAP empty-dark/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP empty-dark/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search empty-dark: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP empty-dark/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list empty-dark: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## E-empty-landscape. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ (2400x1080 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 1)
CAP empty-landscape/60-empty-catalog: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · qqzzxxqq
EMPTY catalogue empty-landscape: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="qqzzxxqq" content-desc="Изчисти" text="Всичко" text="Заглавие" text="Автор" text="ISBN" text="Не открихме книги по това търсене." text="Опитай с друга дума, провери правописа или премахни филтрите." text="Каталог" 
CAP empty-landscape/61-search-start: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
CAP empty-landscape/61b-empty-search: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | qqzzxxqq · Лента за търсене · Назад · Изчисти · Всички · Книги
EMPTY search empty-landscape: text="qqzzxxqq" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." 
CAP empty-landscape/62-want: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Списъкът е празен · Отбележи книга с „Искам да п · Назад · Искам да прочета
WANT list empty-landscape: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочета" 
## A4. Tab switch: three screencaps right after the tap and the settled frame; the scroll position over a switch; Back from a book
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
TAB-ENTRY 01-news: content area against the settled frame (shots 1, 2, 3 → 4): 58.80 48.54 0.00 
TAB-ENTRY 02-more: content area against the settled frame (shots 1, 2, 3 → 4): 65.18 0.19 0.00 
TAB-ENTRY 03-catalog: content area against the settled frame (shots 1, 2, 3 → 4): 26.10 19.87 0.25 
TAB-ENTRY 04-home: content area against the settled frame (shots 1, 2, 3 → 4): 81.89 0.00 0.00 
TAB-ENTRY 05-my: content area against the settled frame (shots 1, 2, 3 → 4): 98.13 1.76 0.13 
TAB-ENTRY 06-news: content area against the settled frame (shots 1, 2, 3 → 4): 82.94 0.00 0.00 
TAB-ENTRY 07-home: content area against the settled frame (shots 1, 2, 3 → 4): 52.20 0.00 0.00 
TAB-ENTRY 08-more: content area against the settled frame (shots 1, 2, 3 → 4): 87.18 0.00 0.00 
TAB-ENTRY 09-catalog: content area against the settled frame (shots 1, 2, 3 → 4): 26.10 0.00 0.00 
TAB-STATE home (scrolled, → more → back): texts kept 100% of 32 texts; picture difference 0.00
TAB-STATE news (scrolled, → more → back): texts kept 100% of 27 texts; picture difference 0.00
TAB-STATE more (scrolled, → home → back): texts kept 100% of 24 texts; picture difference 0.00
TAB-STATE catalog (scrolled, → more → back): texts kept 100% of 35 texts; picture difference 0.00
TAB-STATE my (scrolled, → more → back): texts kept 100% of 21 texts; picture difference 0.00
BACK from a book: against the settled list (shots 1–4 → 5): 33.17 0.00 0.00 0.00 ; the list before against after: 0.00
## A6. Animations off (the three animation scales 0): tabs, quiz answer, event, „Дари спомен“
CAP anim0/01-home: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
CAP anim0/01b-home-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 · Ден на четенето 2026 – „Чете · Сканирай · Читателска карта
CAP anim0/02-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CAP anim0/03-my: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP anim0/04-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Библиотека
CAP anim0/05-more: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | ЧИТАЛИЩЕТО · Съобщения · Съобщения и покани от читали · Събития · Календар на читалището · Дейности
CAP anim0/05b-more-2: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
CAP anim0/15-quiz: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Първа копка · Проект „Глобални библиотеки“ · Първият радиоапарат в селото · Организирано читалищно дело
CAP anim0/15b-quiz-answered: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Въпрос 1 от 5 · Какво се случва в читалището · Първа копка · Проект „Глобални библиотеки“ · Първият радиоапарат в селото · Организирано читалищно дело
CAP anim0/20-event: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT anim0 back from the leaf: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" 
CALENDAR anim0: fg android/com.android.internal.app.ResolverActivity; helper: 
CAP anim0/20c-event-after-calendar: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Вторник, 1 декември 2026, сл · Световен ден за борба срещу  · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Информационна инициатива за  · Добави в календара
EVENT anim0 after the calendar: ''; content-desc="Вторник, 1 декември 2026, след 2 дни, Отворено в календара" text="Световен ден за борба срещу СПИН" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, пл. 
CAP anim0/30-donate: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
DONATE anim0: text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." text="Избери снимки" text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимките в архива и на сайта си." content-desc="Назад" text="Дари спомен" 
DONATE anim0 picker: fg com.google.android.photopicker/com.android.photopicker.MainActivity; content-desc="Drag handle" text="Photos" text="Albums" content-desc="More" text="Chitalishte Yavorets will only have access to the photos you select" text="Dismiss" 
DONATE anim0 after cancelling the picker: front app; donate screen yes; photo none; FATAL(any process)=0 of the app=0 ANR=0
CAP anim0/30e-after-cancel: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Пазиш ли стари снимки от Яво · СНИМКИ · До 10 снимки от галерията на · Избери снимки · ЗА СНИМКИТЕ · Кой е на снимката
SMOKE anim0: FATAL(any process)=0 of the app=0 ANR=0; app process 16951
## A9. Crashes and ANRs of the whole part
W25A w25a36x (API 36): FATAL(any process)=3 of the app=0 ANR=3; FATAL lines 3, ANR 3
contact sheets: 14 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.43 (2000300) | Профил: чака | Студен старт · 19 | Първи кадър: медиана 4305 мс, последен 3076 мс | Пълно показване: медиана 5077 мс, последно 3959 мс | Топъл старт · 6 | Първи кадър: медиана 865 мс, последен 3404 мс | Пълно показване: медиана 4512 
DIAG SCREEN (scrolled): text="Студен старт · 19" text="Първи кадър: медиана 4305 мс, последен 3076 мс" text="Пълно показване: медиана 5077 мс, последно 3959 мс" text="Топъл старт · 6" text="Първи кадър: медиана 865 мс, последен 3404 мс" text="Пълно показване: медиана 4512 мс, последно 4512 мс" text="Насечени кадри по екрани" text="my: 5,1 % от 78 кадъра · най-бавен 795 мс" text="CPU време на кадъра (без видеокартата): средно 566 мс, най-бавен 1353 мс" text="home: 2,9 % от 951 кадъра · най-бавен 2485 мс" text="CPU време на кадъра (без видеокартата): средно 621 мс, най-бавен 3274 мс" text="catalog: 1,6 % от 381 кадъра · най-бавен 722 мс" text="CPU време на кадъра (без видеокартата): средно 443 мс, най-бавен 1415 мс" 
APP W/E lines (pids ['3511', '4917', '6404', '7334', '7817', '8336', '8905', '9399', '9809', '10166', '10546', '10966', '11354', '11686', '12074', '12681', '13233', '15793', '16951']): 2788 in 75 groups
     832  W/Codec2Client: query -- param skipped: index = #.
     630  W/ColorUtils: expected specified color aspects (#:#:#:#)
     230  W/HWUI: Image decoding logging dropped!
     212  E/MediaCodec: Media Quality Service not found.
     212  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     212  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      50  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      36  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      36  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      33  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      33  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      33  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      33  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      33  W/HWUI: Unknown dataspace #
      16  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void de#.k()(r#-map-id-aca#eab#aedba#ac#b
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      12  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       9  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       7  W/AMessage: failed to deliver message as target handler # is gone.
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@#e#
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@#a
       4  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at void j#.c(d#, long)(r#-map-id-aca#e
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=wz#@#d#
       3  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       3  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#aa#d#
       3  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
contact sheets: 15 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3511', '4917', '6404', '7334', '7817', '8336', '8905', '9399', '9809', '10166', '10546', '10966', '11354', '11686', '12074', '12681', '13233', '15793', '16951']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 268
   skipped-frames events=268 max=257 total=14845
== Davey: 829
   davey events=829 max=4491ms median=851ms
== NativeLink: 33
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 8 block(s) {'ANR': 3, 'FATAL': 5} → crashes.txt
```

## wd33

```
part wd33; APK: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
base APK: 1.2.42 5a14578 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000200; update manifest: the real one (releases/latest) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000300; update manifest: the real one (releases/latest) size 4701886 bytes
installed:  versionCode=2000300 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3488 ms
CARD added 'TEST-12345': text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="—" text="Читателски № TEST-12345" content-desc="Баркод на карта TEST-12345" text="Покажи картата" text="Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на това устрой
launcher: com.google.android.apps.nexuslauncher
## WD1. Both widgets pinned from Settings › Уиджети (the launcher's pin dialog)
PIN main dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="2 books to return" text="in 3 days" text="Oct 15" text="Next event" text="Literary evening" text="Octobe
WIDGET 10-main: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 10-main: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_logo widget_next_event_label widget_scan widget_title ]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|;
WIDGET 10-main: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
PIN book dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Book of the day" text="Book of the day" text="Under the Yoke" text="Ivan Vazov" text="Book of the day" content-desc="Book of the day widget" text="3 × 2" content-desc="3 wide by 2 high" tex
WIDGET 20-both: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 20-both: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 20-both: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET 21-after-catalog: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 21-after-catalog: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 21-after-catalog: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET 22-still-light-20s: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 22-still-light-20s: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 22-still-light-20s: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
## WD2. App theme → „Тъмна“ (Settings › Тема), system still light: 5 s, 40 s
THEME → =Тъмна|=Dark: Settings now shows: text="Тъмна" ; app night mode: 
WIDGET 30-app-dark-5s: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 30-app-dark-5s: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 30-app-dark-5s: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET 31-app-dark-40s: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 31-app-dark-40s: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 31-app-dark-40s: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
## WD3. System dark mode on as well: 10 s, 40 s, 90 s
WIDGET 40-sys-dark-10s: found after 1 page swipe(s) from the first home page; night: Night mode: yes
WIDGET 40-sys-dark-10s: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 40-sys-dark-10s: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET 40-sys-dark-40s: found after 1 page swipe(s) from the first home page; night: Night mode: yes
WIDGET 40-sys-dark-40s: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 40-sys-dark-40s: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET 40-sys-dark-90s: found after 1 page swipe(s) from the first home page; night: Night mode: yes
WIDGET 40-sys-dark-90s: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 40-sys-dark-90s: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
launcher/appwidget log since the pins: 11-29 18:25:35.041  6499  6499 D BoundBrokerSvc: onUnbind: Intent { act=com.google.android.gms.gmscompliance.service.START dat=chimera-action:/... cmp=com.google.android.gms/.chimera.PersistentBoundBrokerService }|11-29 18:25:36.862  6499  6499 D BoundBrokerSvc: onUnbind: Intent { act=com.google.android.gms.phenotype.service.START dat=chimera-action:/... cmp=com.google.android.gms/.chimera.PersistentApiService }|11-29 18:25:43.062  6499  6499 D BoundBrokerSvc: onUnbind: Intent { act=com.google.android.gms.scheduler.ACTION_PROXY_SCHEDULE dat=chimera-action:/... cmp=com.google.android.gms/.chimera.PersistentApiService }|11-29 18:25:51.952  6499  6499 D BoundBrokerSvc: onUnbind: Intent { act=com.google.android.gms.clearcut.service.START dat=chimera-action:/... cmp=com.google.android.gms/.chimera.PersistentDirectBootAwareApiService }|11-29 18:25:52.424  6517  6517 D BoundBrokerSvc: onUnbind: Intent { act=com.google.android.gms.feedback.internal.IFeedbackService dat=chimera-action:/... cmp=com.google.android.gms/.chimera.GmsBoundBrokerService }|11-29 18:26:27.020   480  1887 I AppWidgetServiceImpl: Bound widget 2 to provider ProviderId{user:0, app:10174, cmp:ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver}}|11-29 18:26:37.530  6517  6517 D BoundBrokerSvc: onUnbind: Intent { act=com.google.android.gms.feedback.internal.IFeedbackService dat=chimera-action:/... cmp=com.google.android.gms/.chimera.GmsBoundBroker
## WD4. Launcher restarted in dark (force-stop of the launcher), then system light and app theme „Както системата“
WIDGET 50-launcher-restarted: found after 1 page swipe(s) from the first home page; night: Night mode: yes
WIDGET 50-launcher-restarted: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 50-launcher-restarted: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET 60-sys-light: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 60-sys-light: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 60-sys-light: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
THEME → =Както системата|=Same as the system|=System: Settings now shows: text="Както системата" ; app night mode: 
WIDGET 61-app-system: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 61-app-system: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 61-app-system: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
## WD5. Does a widget tap still open the app (if the widgets are there)
WIDGET 70-before-tap: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 70-before-tap: views from org.chyavorec.app: 1 [ids: widget_book_author widget_book_cover widget_book_title widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_]; bounds [57 223 1023 809]; texts: Читалище Яворец|Сканирай|Каталог|Предстоящи събития|Световен ден за борба срещу СПИН|1 декември 2026|Международен ден на инвалида|3 декември 2026|
WIDGET 70-before-tap: bound ids [id=2 id=3 ]; providers:  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
widget 'Каталог' tap → fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" text="ISBN" 
  [0] id=2
    host=HostId{user:0, app:10151, hostId:1024, pkg:com.google.android.apps.nexuslauncher}
    provider=ProviderId{user:0, app:10174, cmp:ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver}}
  [1] id=3
    host=HostId{user:0, app:10151, hostId:1024, pkg:com.google.android.apps.nexuslauncher}
    provider=ProviderId{user:0, app:10174, cmp:ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver}}
WD part: FATAL(any process)=0 of the app=0 ANR=0
contact sheets: 3 in sheets/
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5799', '7837', '8291']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 15
   skipped-frames events=15 max=89 total=681
== Davey: 24
   davey events=24 max=2319ms median=940ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

