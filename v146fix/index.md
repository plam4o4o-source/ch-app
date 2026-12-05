# Fix check of the 1.2.46 candidate (323bc628): the regex crashes and the tablet want-to-read pane

TEMPORARY fix check on debug/w27-check: 323bc628 on claude/charming-rubin-3lzor2 (the two `(?U)` regex crashes of
b6584400 fixed; the „Искам да прочета“ tablet pane with coverGridFits), built as prodRelease (minified) x86_64 with a
throwaway key (`app.apk`, org.chyavorec.app). No app code is changed. The wave 27 check of b6584400: ../v146check.

- `w27f33` / `w27f36x`: F1 the Home search bar expanded, quick answers „кога работи библиотеката“ and „кой е
  председателят“ with their sources, a normal query („вазов“) and its result list, dark (`tour/gsearch/`); F2
  „Стани член“ validation (`tour/joinv/`): airplane mode on for the whole section, the consent box never touched
  (checked unchecked in the dump right before every tap), send tapped with all fields empty, then with the name
  „Тест“ and the e-mail „abc“; F3 tablet 2560x1600 px landscape, „Искам да прочета“ in the right pane
  (`tour/tablet-landscape/`).

## Runs and parts

debug/w27-check (runs in runs.txt, latest 47580304743 @ b442df2). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x (API 36). Screenshots are JPEG, scaled down; sheets/ = contact sheets; frames/ = frames of screen recordings. The wave 27 check: [../v146check/index.md](../v146check/index.md).

| part | status |
|---|---|
| w27f33 | COMPLETE; part=w27f33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w27f36x | COMPLETE; part=w27f36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest)
1.2.46 323bc62 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest)
app-base.apk 4760402 bytes
app.apk 4821706 bytes
helper.apk 21019 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 3986741 | 7806324
res | 421307 | 798540
resources.arsc | 336200 | 336200
assets/dexopt | 22352 | 22352
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5782 | 25608
META-INF | 846 | 1288
TOTAL (entries) | 4795219 | 9041256

## w27f33

```
part w27f33; APK: 1.2.46 323bc62 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4821706 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 323bc62 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4821706 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4344 ms
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 689, 827, 755)
CAP gsearch/02-expanded-empty: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 181, 806, 247); IME mInputShown=true
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=380 (35% of W) bounds=(323, 367, 438, 411)|[Новини] cx=614 (56% of W) bounds=(543, 367, 685, 411)|[Събития] cx=877 (81% of W) bounds=(790, 367, 965, 411)|[Страници] cx=1075 (99% of W) bounds=(1070, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 526, 418, 560)|[Източник: Библиотека] cx=309 (28% of W) bounds=(85, 778, 534, 831)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома в фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома в фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години прос
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=380 (35% of W) bounds=(323, 367, 438, 411)|[Новини] cx=614 (56% of W) bounds=(543, 367, 685, 411)|[Събития] cx=877 (81% of W) bounds=(790, 367, 965, 411)|[Страници] cx=1075 (99% of W) bounds=(1070, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 526, 418, 560)|[Източник: Контакти] cx=293 (27% of W) bounds=(85, 722, 502, 775)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 […Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=380 (35% of W) bounds=(323, 367, 438, 411)|[Новини] cx=614 (56% of W) bounds=(543, 367, 685, 411)|[Събития] cx=877 (81% of W) bounds=(790, 367, 965, 411)|[Страници] cx=1075 (99% of W) bounds=(1070, 367, 1080, 411)|[СЪБИТИЯ] cx=199 (18% of W) bounds=(116, 530, 282, 564)|[СТРАНИЦИ] cx=209 (19% of W) bounds=(116, 845, 303, 879)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СЪБИТИЯ" text="Ден на независимостта · Иван Вазов" text="22 септември 2027" text="СТРАНИЦИ" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 […Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 […Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/10-qa-dark: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/11-collapsed-dark: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## F2. „Стани член“ validation: airplane mode ON for the whole section, consent NEVER touched; send with all fields empty, then with a one-word name and the e-mail „abc“
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
offline: airplane=1
IME now: org.pc.helper/.Ime
JOIN empty-before: FIELD [] focused=false y=1732|FIELD [] focused=false y=1930|FIELD [] focused=false y=2128|; parent field absent; org field absent; offline notice absent; sent no; consent absent
JOIN empty: consent [checkable=true checked=false bounds=[42,1368][1038,1632]], airplane mode on → tap „Изпрати заявлението“ @ 579 1847 (validation must stop it: the consent is required)
CAP joinv/20-empty-sent: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Име, презиме и фамилия * · Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон * · Моля, напиши телефон за връз
JOIN empty-after-send: FIELD [] focused=true y=296|FIELD [] focused=false y=528|FIELD [] focused=false y=782|FIELD [] focused=false y=1036|ERROR [Моля, напиши имената си.] y=457|ERROR [Моля, напиши населено място и адрес.] y=711|ERROR [Моля, напиши телефон за връзка.] y=965|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/21-empty-errors-top: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN empty-top: FIELD [] focused=true y=1732|FIELD [] focused=false y=1986|ERROR [Моля, напиши имената си.] y=1915|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/22-empty-errors-1: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP joinv/23-empty-errors-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон * · Моля, напиши телефон за връз · Имейл (ако имаш)
CAP joinv/24-empty-errors-3: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ) · Библиотека
CAP joinv/25-empty-errors-4: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=15 ellipsized=0 | Библиотека · Фолклорна група · Народни танци · „Яворски хлапета“ · Клубове и кръжоци · Доброволчество
JOIN empty-bottom: FIELD [] focused=false y=758|ERROR [Провери отбелязаните полета.] y=1661|; parent field absent; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1146][1038,1410]
JOIN invalid: consent [checkable=true checked=false bounds=[42,1066][1038,1330]], airplane mode on → tap „Изпрати заявлението“ @ 579 1725 (validation must stop it: the consent is required)
CAP joinv/30-invalid-sent: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест · Име, презиме и фамилия * · Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон *
JOIN invalid-after-send: FIELD [Тест] focused=true y=296|FIELD [] focused=false y=528|FIELD [] focused=false y=782|FIELD [abc] focused=false y=1036|ERROR [Моля, напиши имената си.] y=457|ERROR [Моля, напиши населено място и адрес.] y=711|ERROR [Моля, напиши телефон за връзка.] y=965|ERROR [Имейлът изглежда непълен.] y=1219|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/31-invalid-top: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN invalid-top: FIELD [Тест] focused=true y=1732|FIELD [] focused=false y=1986|ERROR [Моля, напиши имената си.] y=1915|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/32-invalid-1: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
CAP joinv/33-invalid-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Тест · Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон * · Моля, напиши телефон за връз
CAP joinv/34-invalid-3: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | abc · Имейлът изглежда непълен. · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация
CAP joinv/35-invalid-4: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ) · Библиотека · Фолклорна група · Народни танци · „Яворски хлапета“ · Клубове и кръжоци
JOIN invalid-bottom: FIELD [] focused=false y=877|ERROR [Провери отбелязаните полета.] y=1780|; parent field absent; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1265][1038,1529]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOINV: airplane mode at the end of the section: 1; app in front: yes
JOINV: FATAL(any process)=0 of the app=0 ANR=0
## F3. Tablet landscape (2560x1600 px, density 320): „Искам да прочета“ in the right pane
WANT added 7 books (inv 1..7)
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
CAP tablet-landscape/40-want: targets=22 MISSING=3 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET want-to-read: title [[Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|[Искам да прочета] cx=1656 (64% of W) bounds=(1490, 85, 1822, 139)|]; cells right of 50% W: 6 cards/cells (≥120 px, x ≥ 1280); columns by left x: [1400, 1780, 2160]; widths: [360]
TABLET want-to-read texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" text="Искам да прочета" text="7 книги в списъка" text="Моето членство" text="Статус и валидност · след вход" text="Моето" content-desc="Търсене" 
CAP tablet-landscape/41-want-book: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET a cover in the right pane tapped (@ 1586 621): [Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|[Искам да прочета] cx=1909 (74% of W) bounds=(1778, 583, 2041, 616)|; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" 
CAP tablet-landscape/42-want-after-back: targets=22 MISSING=3 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET after Back: cells right of 50% W: 6 cards/cells (≥120 px, x ≥ 1280); columns by left x: [1400, 1780, 2160]; widths: [360]
TABLET: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W27C w27f33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W27C w27f33 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 3782 мс, последен 4425 мс | Пълно показване: медиана 3782 мс, последно 4672 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 3782 мс, последен 4425 мс" text="Пълно показване: медиана 3782 мс, последно 4672 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['5429', '13334', '13942']): 42 in 11 groups
      12  E/OpenGLRenderer: Unable to match the desired swap behavior.
       8  W/Parcel: Expecting binder but got null!
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       3  W/Gralloc4: allocator #.x is not supported
       2  E/ImeBackDispatcher: Ime callback not found. Ignoring unregisterReceivedCallback. callbackId: #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#cf#-ea#-#c#-b#c-#a#e#, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at java.security.cert.TrustAnchor com.
       1  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5429', '13334', '13942']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 34
   skipped-frames events=34 max=144 total=1700
== Davey: 98
   davey events=98 max=4075ms median=838ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w27f36x

```
part w27f36x; APK: 1.2.46 323bc62 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4821706 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 323bc62 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4821706 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 6805 ms
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 689, 827, 755)
CAP gsearch/02-expanded-empty: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 181, 806, 247); IME mInputShown=false
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Библиотека] cx=309 (28% of W) bounds=(85, 778, 533, 831)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома в фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома в фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години прос
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Контакти] cx=293 (27% of W) bounds=(85, 722, 502, 775)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 […Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[СЪБИТИЯ] cx=197 (18% of W) bounds=(116, 530, 278, 564)|[СТРАНИЦИ] cx=208 (19% of W) bounds=(116, 845, 300, 879)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СЪБИТИЯ" text="Ден на независимостта · Иван Вазов" text="22 септември 2027" text="СТРАНИЦИ" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
SEARCH result rows: rows 9, without text 0
CAP gsearch/09-results-dark: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## F2. „Стани член“ validation: airplane mode ON for the whole section, consent NEVER touched; send with all fields empty, then with a one-word name and the e-mail „abc“
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
offline: airplane=1
IME now: org.pc.helper/.Ime
JOIN empty-before: FIELD [] focused=false y=1732|FIELD [] focused=false y=1930|FIELD [] focused=false y=2128|; parent field absent; org field absent; offline notice absent; sent no; consent absent
JOIN empty: consent [checkable=true checked=false bounds=[42,1264][1038,1528]], airplane mode on → tap „Изпрати заявлението“ @ 580 1743 (validation must stop it: the consent is required)
CAP joinv/20-empty-sent: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=17 ellipsized=0 | Име, презиме и фамилия * · Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон * · Моля, напиши телефон за връз
JOIN empty-after-send: FIELD [] focused=true y=296|FIELD [] focused=false y=528|FIELD [] focused=false y=782|FIELD [] focused=false y=1036|ERROR [Моля, напиши имената си.] y=457|ERROR [Моля, напиши населено място и адрес.] y=711|ERROR [Моля, напиши телефон за връзка.] y=965|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/21-empty-errors-top: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN empty-top: FIELD [] focused=true y=1732|FIELD [] focused=false y=1986|ERROR [Моля, напиши имената си.] y=1915|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/22-empty-errors-1: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP joinv/23-empty-errors-2: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон * · Моля, напиши телефон за връз · Имейл (ако имаш)
CAP joinv/24-empty-errors-3: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ) · Библиотека
CAP joinv/25-empty-errors-4: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=15 ellipsized=0 | Библиотека · Фолклорна група · Народни танци · „Яворски хлапета“ · Клубове и кръжоци · Доброволчество
JOIN empty-bottom: FIELD [] focused=false y=693|ERROR [Провери отбелязаните полета.] y=1596|; parent field absent; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1081][1038,1345]
JOIN invalid: consent [checkable=true checked=false bounds=[42,1284][1038,1548]], airplane mode on → tap „Изпрати заявлението“ @ 580 1943 (validation must stop it: the consent is required)
CAP joinv/30-invalid-sent: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест · Име, презиме и фамилия * · Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон *
JOIN invalid-after-send: FIELD [Тест] focused=true y=296|FIELD [] focused=false y=528|FIELD [] focused=false y=782|FIELD [abc] focused=false y=1036|ERROR [Моля, напиши имената си.] y=457|ERROR [Моля, напиши населено място и адрес.] y=711|ERROR [Моля, напиши телефон за връзка.] y=965|ERROR [Имейлът изглежда непълен.] y=1219|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/31-invalid-top: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN invalid-top: FIELD [Тест] focused=true y=1732|FIELD [] focused=false y=1986|ERROR [Моля, напиши имената си.] y=1915|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP joinv/32-invalid-1: targets=6 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP joinv/33-invalid-2: targets=12 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=19 ellipsized=0 | Тест · Моля, напиши имената си. · Населено място и адрес * · Моля, напиши населено място  · Телефон * · Моля, напиши телефон за връз
CAP joinv/34-invalid-3: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | abc · Имейл (ако имаш) · Имейлът изглежда непълен. · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен 
CAP joinv/35-invalid-4: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=16 ellipsized=0 | Колективно — организация · ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ) · Библиотека · Фолклорна група · Народни танци · „Яворски хлапета“
JOIN invalid-bottom: FIELD [] focused=false y=1046|ERROR [Провери отбелязаните полета.] y=1949|; parent field absent; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1434][1038,1698]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOINV: airplane mode at the end of the section: 1; app in front: yes
JOINV: FATAL(any process)=0 of the app=0 ANR=0
## F3. Tablet landscape (2560x1600 px, density 320): „Искам да прочета“ in the right pane
WANT added 7 books (inv 1..7)
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
CAP tablet-landscape/40-want: targets=26 MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=43 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET want-to-read: title [[Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|[Искам да прочета] cx=1656 (64% of W) bounds=(1490, 85, 1822, 139)|]; cells right of 50% W: 6 cards/cells (≥120 px, x ≥ 1280); columns by left x: [1400, 1780, 2160]; widths: [360]
TABLET want-to-read texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" text="Искам да прочета" text="7 книги в списъка" text="Моето членство" text="Статус и валидност · след вход" text="Моето" content-desc="Търсене" 
CAP tablet-landscape/41-want-book: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET a cover in the right pane tapped (@ 1586 621): [Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|[Искам да прочета] cx=1909 (74% of W) bounds=(1778, 583, 2040, 616)|; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" 
CAP tablet-landscape/42-want-after-back: targets=26 MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=43 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET after Back: cells right of 50% W: 6 cards/cells (≥120 px, x ≥ 1280); columns by left x: [1400, 1780, 2160]; widths: [360]
TABLET: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W27C w27f36x (API 36): FATAL(any process)=0 of the app=0 ANR=1; FATAL lines 0, ANR lines 2, app process deaths 0
W27C w27f36x app FATAL blocks: 0; ANR of the app: 0
12-05 23:11:30.443   645  2980 E ActivityManager: ANR in com.google.android.gms.persistent
12-05 23:11:30.443   645  2980 E ActivityManager: PID: 1338
12-05 23:11:30.443   645  2980 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-05 23:12:20.043   645  4400 E ActivityManager: ANR in com.google.android.gms.persistent
12-05 23:12:20.043   645  4400 E ActivityManager: PID: 3109
12-05 23:12:20.043   645  4400 E ActivityManager: Reason: executing service com.google.android.gms/com.google.android.location.network.NetworkLocationService, waited 20504ms
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 3076 мс, последен 3076 мс | Пълно показване: медиана 3447 мс, последно 3447 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 3076 мс, последен 3076 мс" text="Пълно показване: медиана 3447 мс, последно 3447 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['4115', '9282', '9926']): 375 in 36 groups
     113  W/Codec2Client: query -- param skipped: index = #.
      86  W/ColorUtils: expected specified color aspects (#:#:#:#)
      29  W/HWUI: Image decoding logging dropped!
      29  E/MediaCodec: Media Quality Service not found.
      29  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      29  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=r#@#d#d
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Unknown dataspace #
       3  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/g.chyavorec.app: Missing inline cache for void ls#.u()
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#ef-c#f#-#efa-b#-a#c#, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://github.com/... (#) at qe# af#.i(long, java.lang.String)(r#-m
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=r#@d#c
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=r#@f#f#cdd
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#ae#
       1  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=r#@#e#d#f
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=r#@#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@d#c#f#
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4115', '9282', '9926']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 17
   skipped-frames events=17 max=182 total=899
== Davey: 68
   davey events=68 max=3272ms median=855ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

