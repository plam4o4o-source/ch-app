# Emulator check of wave 27 (b6584400, the 1.2.46 candidate); A/B steps against main c71e82e8 (release 1.2.45)

TEMPORARY check on debug/w27-check: the merged wave 27, b6584400 on claude/charming-rubin-3lzor2 (the 1.2.46
candidate), built as prodRelease (minified) x86_64 with a throwaway key (`app.apk`, org.chyavorec.app); A/B steps
against main c71e82e8 = release 1.2.45 (`app-base.apk`, org.chyavorec.app.b). No app code is changed.

- `w27a33` / `w27a36x`: 1 library vs centre hours — the live /library page read on the runner, Contacts at the
  device's own time, then Wednesday 2 Dec 07:30 / 10:00 / 12:00:30 / 13:00 Europe/Sofia (`shots/hours/`: Home badge,
  book badge with its height, Contacts blocks), English, the book at font 1.3; 3 „Стани член“ from Още and from
  Моето › Моето членство as a guest (`tour/join/`): fields typed with the test IME, kind minor / org, validation —
  „Изпрати заявлението“ is tapped ONLY with the consent box unchecked (checked in the dump right before) AND in
  airplane mode, so nothing can be sent; light and dark; 4 Home search pill collapsed / expanded, quick answers
  „кога работи библиотеката“ and „кой е председателят“ and their sources (`tour/gsearch/`); 5 catalogue typing and
  the rows after it settles (`tour/catalog/`); 7 documents sizes bg / en, theme and language dialogs with the gap
  above „Затвори“ (`tour/polish/`); 8 Settings / documents / search rows; on API 33 the same rows and dialogs on
  1.2.45 (`tour/base/`).
- `w27t33` / `w27t36x` (`tour/tablet-*`): 6 tablet 1600x2560 px at density 320 (800x1280 dp) and landscape
  (1280x800 dp): News columns, the article text width (≤ 680 dp, centred), the catalogue placeholder „Избери книга
  вляво“ and a book on the right, „Искам да прочета“ (7 books added) in the right pane; landscape English dark.
- `w27w33` / `w27w36x` (`shots/widget/`): 2 the main widget of 1.2.46 and of 1.2.45 pinned from their Settings;
  the device clock set to Tue 07:59:30 (with the alarm's own broadcast), Tue 16:29:35 (clock jump only), Wed
  15:59:40 (broadcast), Wed 16:29:30 (jump only); both widget lines polled every ~2 s (`WFAST` lines in summary.txt).
- Run 2: `w27j33` / `w27j36x` (`tour/join2/`): the form typed, kind minor / org / minor with the parent, light and dark,
  with NO send tap at all (run 1 showed the send tap crashes the app). `w27w33` / `w27w36x` again, with an isolated
  A/B: run 1 showed that with both versions alive the system delivers the 1.2.45 alarm together with the 1.2.46 one,
  so now one version is force-stopped (its alarms cancelled) while the other is watched (`new-only-*`, `base-only-*`).

## Runs and parts

debug/w27-check (runs in runs.txt, latest 47576092266 @ f599872). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x (API 36). Screenshots are JPEG, scaled down; sheets/ = contact sheets; frames/ = frames of screen recordings. The wave 26 check: [../v144check/index.md](../v144check/index.md).

| part | status |
|---|---|
| w27a33 | COMPLETE; part=w27a33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w27a36x | COMPLETE; part=w27a36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w27j33 | COMPLETE; part=w27j33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w27j36x | COMPLETE; part=w27j36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w27t33 | COMPLETE; part=w27t33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w27t36x | COMPLETE; part=w27t36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w27w33 | COMPLETE; part=w27w33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w27w36x | COMPLETE; part=w27w36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest)
1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest)
app-base.apk 4760402 bytes
app.apk 4823206 bytes
helper.apk 21019 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 3988211 | 7806508
res | 421307 | 798540
resources.arsc | 336200 | 336200
assets/dexopt | 22384 | 22384
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5782 | 25608
META-INF | 847 | 1288
TOTAL (entries) | 4796722 | 9041472

## w27a33

```
part w27a33; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 2785 ms
## 1. Library vs centre hours: the live /library page, Contacts at the device's own time, then Wednesday 2 Dec 10:00 and 13:00 (Europe/Sofia)
RUNNER /library: Понеделник|08:00 – 12:00|08:00 – 12:00|08:00 – 12:00|08:00 – 12:00|08:00 – 12:00|Събота|
RUNNER /kontakti: 08:00 – 16:30|08:00 – 16:30|08:00 – 16:30|08:00 – 16:30|08:00 – 16:00|
CAP hours/01-contacts-now: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Секретар: Даниела Цвяткова · Обади се на Даниела Цвяткова · 0878 911 273 · Имейл · chitalishte_yavorec@abv.bg · Работно време
HOURS contacts at the device's own time (Sat Dec  5 21:38:53 UTC 2026): [Работно време] y=891-935 h=44 x=195-495|[Читалище] y=951-995 h=44 x=195-392|[Затворено · отваря в понеделник в 08:00] y=1000-1037 h=37 x=195-937|[Понеделник – четвъртък: 08:00 – 16:30] y=1047-1154 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1164-1213 h=49 x=195-637|[Събота – неделя: почивен ден] y=1223-1272 h=49 x=195-836|[Библиотека] y=1319-1363 h=44 x=195-421|[Понеделник – петък: 08:00 – 12:00] y=1415-1464 h=49 x=195-929|
HOURS cache files with 'library-hours': none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-05 23:38 EET
device date now: Wed Dec  2 10:00:02 EET 2026
HOURS wed-1000 home (device Wed 02 Dec 10:00 EET): text="Читалище · Отворено до 16:30 · библиотеката до 12:00" 
    home nodes: [Читалище · Отворено до 16:30 · библиотеката до 12:00] y=2038-2075 h=37 x=42-1031|
HOURS wed-1000 book: text="Отворено до 12:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Отворено до 12:00] y=728-765 h=37 x=426-782|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-1000 contacts: [Работно време] y=848-892 h=44 x=195-495|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:30] y=957-994 h=37 x=195-547|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Отворено до 12:00] y=1325-1362 h=37 x=195-551|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-495|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:30] y=957-994 h=37 x=195-547|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Отворено до 12:00] y=1325-1362 h=37 x=195-551|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
device date now: Wed Dec  2 13:00:02 EET 2026
HOURS wed-1300 home (device Wed 02 Dec 13:00 EET): text="Читалище · Отворено до 16:30 · библиотеката е затворена" 
    home nodes: [Читалище · Отворено до 16:30 · библиотеката е затворена] y=2046-2125 h=79 x=42-1038|
HOURS wed-1300 book: text="Затворено · отваря утре в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря утре в 08:00] y=728-765 h=37 x=426-823|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-1300 contacts: [Работно време] y=883-927 h=44 x=195-495|[Читалище] y=943-987 h=44 x=195-392|[Отворено до 16:30] y=992-1029 h=37 x=195-547|[Понеделник – четвъртък: 08:00 – 16:30] y=1039-1146 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1156-1205 h=49 x=195-637|[Събота – неделя: почивен ден] y=1215-1264 h=49 x=195-836|[Библиотека] y=1311-1355 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1360-1397 h=37 x=195-801|[Понеделник – петък: 08:00 – 12:00] y=1407-1456 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-495|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:30] y=957-994 h=37 x=195-547|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1325-1362 h=37 x=195-801|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
device date now: Wed Dec  2 07:30:02 EET 2026
HOURS wed-0730 home (device Wed 02 Dec 07:30 EET): text="Читалище · Затворено · отваря днес в 08:00" 
    home nodes: [Читалище · Затворено · отваря днес в 08:00] y=2023-2060 h=37 x=42-844|
HOURS wed-0730 book: text="Затворено · отваря днес в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря днес в 08:00] y=728-765 h=37 x=426-1022|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-0730 contacts: [Работно време] y=877-921 h=44 x=195-495|[Читалище] y=937-981 h=44 x=195-392|[Затворено · отваря днес в 08:00] y=986-1023 h=37 x=195-791|[Понеделник – четвъртък: 08:00 – 16:30] y=1033-1140 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1150-1199 h=49 x=195-637|[Събота – неделя: почивен ден] y=1209-1258 h=49 x=195-836|[Библиотека] y=1305-1349 h=44 x=195-421|[Понеделник – петък: 08:00 – 12:00] y=1401-1450 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-495|[Читалище] y=908-952 h=44 x=195-392|[Затворено · отваря днес в 08:00] y=957-994 h=37 x=195-791|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
device date now: Wed Dec  2 12:00:32 EET 2026
HOURS wed-1200 home (device Wed 02 Dec 12:01 EET): text="Читалище · Отворено до 16:30 · библиотеката е затворена" 
    home nodes: [Читалище · Отворено до 16:30 · библиотеката е затворена] y=2047-2126 h=79 x=42-1038|
HOURS wed-1200 book: text="Затворено · отваря утре в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря утре в 08:00] y=728-765 h=37 x=426-823|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-1200 contacts: [Работно време] y=903-947 h=44 x=195-495|[Читалище] y=963-1007 h=44 x=195-392|[Отворено до 16:30] y=1012-1049 h=37 x=195-547|[Понеделник – четвъртък: 08:00 – 16:30] y=1059-1166 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1176-1225 h=49 x=195-637|[Събота – неделя: почивен ден] y=1235-1284 h=49 x=195-836|[Библиотека] y=1331-1375 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1380-1417 h=37 x=195-801|[Понеделник – петък: 08:00 – 12:00] y=1427-1476 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-495|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:30] y=957-994 h=37 x=195-547|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1325-1362 h=37 x=195-801|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
## 1b. English, Wednesday 10:00 and 13:00 (Home and Contacts)
device date now: Wed Dec  2 10:00:02 EET 2026
HOURS en-wed-1000 home (device Wed 02 Dec 10:00 EET): text="Centre · Open until 16:30 · library until 12:00" 
    home nodes: [Open catalogue] y=1871-1924 h=53 x=747-1037|[Centre · Open until 16:30 · library until 12:00] y=1981-2018 h=37 x=42-779|[My library] y=2253-2295 h=42 x=460-620|
HOURS en-wed-1000 book: text="Open until 12:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Open until 12:00] y=728-765 h=37 x=426-724|[Library] y=1857-1901 h=44 x=53-449|[Availability comes from the library’s public catalogue (InvLib) and updates when the librarian saves changes. “Not on the shelf” means the item is on loan or temporarily unavailable.] y=2082-2209 h=127 x=53-1027|
HOURS en-wed-1000 contacts: [Opening hours] y=906-950 h=44 x=195-461|[Community centre] y=966-1010 h=44 x=195-511|[Open until 16:30] y=1015-1052 h=37 x=195-489|[Monday – Thursday: 08:00 – 16:30] y=1062-1111 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1121-1170 h=49 x=195-615|[Saturday – Sunday: closed] y=1180-1229 h=49 x=195-723|[Library] y=1276-1320 h=44 x=195-314|[Open until 12:00] y=1325-1362 h=37 x=195-493|[Monday – Friday: 08:00 – 12:00] y=1372-1421 h=49 x=195-819|
    contacts after a short scroll: [Opening hours] y=906-950 h=44 x=195-461|[Community centre] y=966-1010 h=44 x=195-511|[Open until 16:30] y=1015-1052 h=37 x=195-489|[Monday – Thursday: 08:00 – 16:30] y=1062-1111 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1121-1170 h=49 x=195-615|[Saturday – Sunday: closed] y=1180-1229 h=49 x=195-723|[Library] y=1276-1320 h=44 x=195-314|[Open until 12:00] y=1325-1362 h=37 x=195-493|[Monday – Friday: 08:00 – 12:00] y=1372-1421 h=49 x=195-819|
device date now: Wed Dec  2 13:00:02 EET 2026
HOURS en-wed-1300 home (device Wed 02 Dec 13:00 EET): text="Centre · Open until 16:30 · library closed" 
    home nodes: [Open catalogue] y=1974-2027 h=53 x=747-1037|[Centre · Open until 16:30 · library closed] y=2084-2121 h=37 x=42-713|[My library] y=2253-2295 h=42 x=460-620|
HOURS en-wed-1300 book: text="Closed · opens tomorrow at 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Closed · opens tomorrow at 08:00] y=728-765 h=37 x=426-1004|[Library] y=1857-1901 h=44 x=53-449|[Availability comes from the library’s public catalogue (InvLib) and updates when the librarian saves changes. “Not on the shelf” means the item is on loan or temporarily unavailable.] y=2082-2209 h=127 x=53-1027|
HOURS en-wed-1300 contacts: [Opening hours] y=906-950 h=44 x=195-461|[Community centre] y=966-1010 h=44 x=195-511|[Open until 16:30] y=1015-1052 h=37 x=195-489|[Monday – Thursday: 08:00 – 16:30] y=1062-1111 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1121-1170 h=49 x=195-615|[Saturday – Sunday: closed] y=1180-1229 h=49 x=195-723|[Library] y=1276-1320 h=44 x=195-314|[Closed · opens tomorrow at 08:00] y=1325-1362 h=37 x=195-773|[Monday – Friday: 08:00 – 12:00] y=1372-1421 h=49 x=195-819|
    contacts after a short scroll: [Opening hours] y=906-950 h=44 x=195-461|[Community centre] y=966-1010 h=44 x=195-511|[Open until 16:30] y=1015-1052 h=37 x=195-489|[Monday – Thursday: 08:00 – 16:30] y=1062-1111 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1121-1170 h=49 x=195-615|[Saturday – Sunday: closed] y=1180-1229 h=49 x=195-723|[Library] y=1276-1320 h=44 x=195-314|[Closed · opens tomorrow at 08:00] y=1325-1362 h=37 x=195-773|[Monday – Friday: 08:00 – 12:00] y=1372-1421 h=49 x=195-819|
## 1c. Book page at font scale 1.3 (13:00): the badge falls back to the short text or wraps
device date now: Wed Dec  2 13:00:03 EET 2026
HOURS font 1.3 book: [Затворено · отваря утре в 08:00] y=784-832 h=48 x=426-930|
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-12-02 11:00 UTC
device date now: Sat Dec  5 21:46:34 UTC 2026
HOURS: FATAL(any process)=0 of the app=0 ANR=0
## 3. „Стани член“: from Още (tile) and from Моето › Моето членство as a guest; fields, kind, validation errors (send only with the consent unchecked and offline), light / dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAP join/01-from-more: targets=5 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN from Още: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" text="Ранна информация за предстоящите съби
CAP join/02-scroll-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Име, презиме и фамилия * · Населено място и адрес * · Телефон *
CAP join/03-scroll-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Имейл (ако имаш) · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ)
CAP join/04-scroll-4: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Колективно — организация · ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ) · Библиотека · Фолклорна група · Народни танци · „Яворски хлапета“
CAP join/10-membership-guest: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Влез, за да видиш членството · След вход тук е членството т · Вход · Читателският номер и ПИН-ът  · Още не си член? · Подай заявление от телефона 
MEMBERSHIP guest: invite SHOWN; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Още не си член?" text="Подай заявление от телефона — членският внос е 2,00 € на година." text="Стани член" content-desc="Назад" text="Моето членство" 
CAP join/11-from-membership: targets=5 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN from Моето членство: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" 
## 3b. The form: send tapped with every field empty (offline, consent unchecked) → field errors
offline: airplane=1
IME now: org.pc.helper/.Ime
JOIN empty-before: FIELD [] focused=false y=1732|FIELD [] focused=false y=1930|FIELD [] focused=false y=2128|FIELD [] focused=false y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
JOIN empty: consent [checkable=true checked=false bounds=[42,1671][1038,1935]], airplane mode on → tap „Изпрати заявлението“ @ 579 2150 (validation must stop it: the consent is required)
CAP join/20-empty-sent: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
JOIN empty-after-send: ; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join/21-empty-errors-top: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER NotificationShade | texts=24 ellipsized=0 | Off · Internet,,Airplane mode · Internet · Off · Bluetooth. · Bluetooth
JOIN empty-top: ; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join/22-empty-errors-2: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
## 3c. Filled name / place / phone, a bad e-mail, kind → minor (parent field), org, back to minor with no parent; send again
JOIN: field 'Име, презиме и фамилия *|First, middle and last name *' not found
CAP join/30-name: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=50 ellipsized=0 | Calendar · Calendar · Camera · Camera · Chrome · Chrome
JOIN: field 'Населено място и адрес *|Town or village and address *' not found
JOIN: field 'Телефон *|Phone *' not found
JOIN: field 'Имейл (ако имаш)|E-mail (if you have one)' not found
CAP join/31-fields: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=50 ellipsized=0 | Calendar · Calendar · Camera · Camera · Chrome · Chrome
JOIN filled: FIELD [Search apps, web and more] focused=false y=156|; parent field absent; org field absent; offline notice absent; sent no; consent absent
JOIN: 'спомагателен член (до 18|associate member (under 18' not found
JOIN: 'Колективно — организация|Collective — an organisation' not found
JOIN: 'спомагателен член (до 18|associate member (under 18' not found
JOIN invalid: send button not found
JOIN: 'действителен член (навършени|full member (18 and over' not found
## 3d. Dark theme (system night mode): the form with the errors
CAP join/40-dark-top: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER NotificationShade | texts=24 ellipsized=0 | Off · Internet,,Airplane mode · Internet · Off · Bluetooth. · Bluetooth
CAP join/41-dark-2: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
CAP join/42-dark-bottom: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=50 ellipsized=0 | Calendar · Calendar · Camera · Camera · Chrome · Chrome
JOIN dark: FIELD [Search apps, web and more] focused=false y=156|; parent field absent; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
online again: airplane 0
JOIN: logcat lines with 'membership' since the start of the section: 
JOIN: FATAL(any process)=1 of the app=1 ANR=0
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 444, 827, 510)
CAP gsearch/02-expanded-empty: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
SEARCH 'кога работи библиотеката': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: text="Sat, Dec 5" content-desc="Sat, Dec 5" text="Gmail" content-desc="Gmail" text="Photos" content-desc="Photos" text="YouTube" content-desc="YouTube" content-desc="Home" text="Phone" content-desc="Phone" text="Messages" content-desc="Messages" text="Chrome" content-desc="Chrome" text="Yavorets" 
SEARCH 04-qa-library-source: no „Източник:“
SEARCH reopened: expanded=no query-12=no hint=no tabbar=no app-in-front=NO IME mInputShown=false
CAP gsearch/05-qa-chairman: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER org.chyavorec.app | texts=3 ellipsized=0 | Chitalishte Yavorets keeps s · App info · Close app
SEARCH 'кой е председателят': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: text="Chitalishte Yavorets keeps stopping" text="App info" text="Close app" 
SEARCH 06-qa-chairman-source: no „Източник:“
SEARCH reopened: expanded=no query-12=no hint=no tabbar=no app-in-front=NO IME mInputShown=false
CAP gsearch/07-results-vazov: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER org.chyavorec.app | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
SEARCH 'вазов': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: text="Sat, Dec 5" content-desc="Sat, Dec 5" text="Gmail" content-desc="Gmail" text="Photos" content-desc="Photos" text="YouTube" content-desc="YouTube" content-desc="Home" text="Phone" content-desc="Phone" text="Messages" content-desc="Messages" text="Chrome" content-desc="Chrome" text="Yavorets" 
CAP gsearch/08-results-vazov-noime: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER org.chyavorec.app | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER org.chyavorec.app | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
CAP gsearch/10-qa-dark: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER org.chyavorec.app | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
CAP gsearch/11-collapsed-dark: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER org.chyavorec.app | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=3 of the app=3 ANR=1
## 5. Catalogue: typing (Cyrillic, test IME), the rows after typing settles (title / author / cover), „×“ clears
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAP catalog/01-all: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CATALOG all: 2446 results
IME now: org.pc.helper/.Ime
CAP catalog/02-va: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=51 ellipsized=0 | ва · Изчисти · Всичко · Заглавие · Автор · ISBN
CATALOG 'ва': field [ text="ва"] 174 results; row 1 y=811-1029: Легенда за изгрева / Димитър Василев / налична / ·|row 2 y=1029-1247: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 3 y=1247-1465: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 4 y=1465-1683: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 5 y=1683-1901: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 6 y=1901-2064: Далечният селото — том 3 / Васил Ангелов / налична / ·|rows 6, without text 0|
CAP catalog/03-vazov: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | вазов · Изчисти · Всичко · Заглавие · Автор · ISBN
CATALOG 'вазов': field [ text="вазов"]  results; rows 0, without text 0|
CAP catalog/04-vazov-noime: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | вазов · Изчисти · Всичко · Заглавие · Автор · ISBN
CAP catalog/05-cleared: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CATALOG after „×“: field [ text=""] 2446 results (all: 2446)
CAP catalog/06-shtarkel: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | щъркел · Изчисти · Всичко · Заглавие · Автор · ISBN
CATALOG 'щъркел': field [ text="щъркел"]  results; rows 0, without text 0|
CAP catalog/07-deleted: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CATALOG after deleting: field [ text=""] 2446 results (all: 2446)
CAP catalog/08-12: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CATALOG '12': 108 results; rows 6, without text 0
CAP catalog/09-12-scrolled: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=48 ellipsized=0 | 12 · Изчисти · Всичко · Заглавие · Автор · ISBN
CATALOG '12' scrolled: rows 14, without text 0
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CATALOG: FATAL(any process)=0 of the app=0 ANR=0
## 7/8. Documents sizes (КБ/МБ, English KB/MB), Settings rows, the theme and language dialogs (gap above „Затвори“)
CAP polish/docs-bg-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4, · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
DOCS bg: 3 size(s); units ['КБ', 'МБ']; 4,1 МБ | 393,1 КБ | 988,2 КБ
CAP polish/docs-bg-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4, · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
DOCS bg (scrolled): 3 size(s); units ['КБ', 'МБ']; 4,1 МБ | 393,1 КБ | 988,2 КБ
CAP polish/settings-bg-top: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP polish/settings-bg-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Злато и жито · Зелено и сребро · Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета
CAP polish/theme-dialog-bg: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
THEME DIALOG bg: gap: dialog (120, 849, 960, 1615); lowest text above the button [Тъмна] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Тема | Както системата | Светла | Тъмна
CAP polish/lang-dialog-bg: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
LANGUAGE DIALOG bg: gap: dialog (120, 849, 960, 1615); lowest text above the button [English] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Език | Както системата | Български | English
CAP polish/docs-en-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
DOCS en: 3 size(s); units ['KB', 'MB']; 4.1 MB | 393.1 KB | 988.2 KB
CAP polish/docs-en-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
DOCS en (scrolled): 3 size(s); units ['KB', 'MB']; 4.1 MB | 393.1 KB | 988.2 KB
CAP polish/settings-en-top: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP polish/settings-en-2: targets=11 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=18 ellipsized=0 | Red, black and ivory · Black (OLED) · Pure black background in the · Colours from wallpaper · Material You colours from yo · Language
CAP polish/theme-dialog-en: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
THEME DIALOG en: gap: dialog (120, 849, 960, 1615); lowest text above the button [Dark] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Theme | System default | Light | Dark
CAP polish/lang-dialog-en: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
LANGUAGE DIALOG en: gap: dialog (120, 849, 960, 1615); lowest text above the button [English] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Language | System default | Български | English
POLISH: FATAL(any process)=0 of the app=0 ANR=0
## AB. Rows and dialogs on main c71e82e8 (release 1.2.45, org.chyavorec.app.b): Settings, documents, search list, theme / language dialogs
BASE installed: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode;  versionCode=2000500 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CAP base/docs-base-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
DOCS base: 3 size(s); units ['KB', 'Kb', 'MB']; 4.1 MB | 393.1 KB | 988.2 Kb
CAP base/docs-base-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4. · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
DOCS base (scrolled): 3 size(s); units ['KB', 'Kb', 'MB']; 4.1 MB | 393.1 KB | 988.2 Kb
CAP base/settings-base-top: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP base/settings-base-2: targets=11 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=18 ellipsized=0 | Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети · Език
CAP base/theme-dialog-base: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
THEME DIALOG base: gap: dialog (120, 828, 960, 1637); lowest text above the button [Тъмна] bottom 1350; button top 1485; gap 135 px = 51 dp; texts: Тема | Както системата | Светла | Тъмна
CAP base/lang-dialog-base: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
LANGUAGE DIALOG base: gap: dialog (120, 828, 960, 1637); lowest text above the button [English] bottom 1350; button top 1485; gap 135 px = 51 dp; texts: Език | Както системата | Български | English
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP base/search-base: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 […Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH LIST base: rows 7, without text 0; text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СЪБИТИЯ" text="Ден на независимостта · Иван Вазов" text="22 септември 2027" 
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP rows-new/search-new: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER org.chyavorec.app | texts=21 ellipsized=0 | Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos · Photos
SEARCH LIST new: rows 7, without text 0; text="Sat, Dec 5" content-desc="Sat, Dec 5" text="Gmail" content-desc="Gmail" text="Photos" content-desc="Photos" text="YouTube" content-desc="YouTube" content-desc="Home" text="Phone" content-desc="Phone" text="Messages" 
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z0. Crashes and ANRs of the whole part
W27C w27a33 (API 33): FATAL(any process)=5 of the app=5 ANR=1; FATAL lines 5, ANR lines 1, app process deaths 4
W27C w27a33 app FATAL blocks: 5; ANR of the app: 0
12-05 21:49:00.810 11156 11156 E AndroidRuntime: FATAL EXCEPTION: main
12-05 21:49:00.810 11156 11156 E AndroidRuntime: Process: org.chyavorec.app, PID: 11156
12-05 21:49:00.810 11156 11156 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 21:49:00.810 11156 11156 E AndroidRuntime: 	at p7.a(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:345)
--
12-05 21:59:34.545 16702 16702 E AndroidRuntime: FATAL EXCEPTION: main
12-05 21:59:34.545 16702 16702 E AndroidRuntime: Process: org.chyavorec.app, PID: 16702
12-05 21:59:34.545 16702 16702 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 21:59:34.545 16702 16702 E AndroidRuntime: 	at om4.c(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:1)
--
12-05 22:00:45.796 17709 17709 E AndroidRuntime: FATAL EXCEPTION: main
12-05 22:00:45.796 17709 17709 E AndroidRuntime: Process: org.chyavorec.app, PID: 17709
12-05 22:00:45.796 17709 17709 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 22:00:45.796 17709 17709 E AndroidRuntime: 	at om4.c(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:1)
--
12-05 22:00:50.979   485   591 I WindowManager: ANR in Window{d8dd88d u0 org.chyavorec.app/org.chyavorec.app.MainActivity}. Reason:d8dd88d org.chyavorec.app/org.chyavorec.app.MainActivity (server) is not responding. Waited 5001ms for FocusE
12-05 22:00:50.987   485   591 D CompatibilityChangeReporter: Compat change id reported: 174042980; UID 10174; state: DISABLED
12-05 22:00:50.987   485   591 D CompatibilityChangeReporter: Compat change id reported: 181136395; UID 10174; state: DISABLED
--
12-05 22:01:59.649 18215 18215 E AndroidRuntime: FATAL EXCEPTION: main
12-05 22:01:59.649 18215 18215 E AndroidRuntime: Process: org.chyavorec.app, PID: 18215
12-05 22:01:59.649 18215 18215 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 22:01:59.649 18215 18215 E AndroidRuntime: 	at om4.c(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:1)
--
contact sheets: 13 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: 2 entries, 1 distinct
     2  crash: java.lang.ExceptionInInitializerError ← java.util.regex.PatternSyntaxException: Syntax error in regexp pattern near inde
   keys of an entry: at, count, error, stack, tag
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 16 | Първи кадър: медиана 1809 мс, последен 1616 мс | Пълно показване: медиана 2036 мс, последно 1819 мс | Топъл старт · 1 | Първи кадър: медиана 147 мс, последен 147 мс | Насечени кадри по екрани | more
DIAG SCREEN (scrolled): text="Пълно показване: медиана 2036 мс, последно 1819 мс" text="Топъл старт · 1" text="Първи кадър: медиана 147 мс, последен 147 мс" text="Насечени кадри по екрани" text="more: 9,0 % от 100 кадъра · най-бавен 167 мс" text="CPU време на кадъра (без видеокартата): средно 155 мс, най-бавен 396 мс" text="settings: 3,8 % от 261 кадъра · най-бавен 300 мс" text="CPU време на кадъра (без видеокартата): средно 197 мс, най-бавен 582 мс" text="home: 0,8 % от 1296 кадъра · най-бавен 1583 мс" text="CPU време на кадъра (без видеокартата): средно 192 мс, най-бавен 2007 мс" text="catalog: 0,2 % от 477 кадъра · най-бавен 264 мс" text="CPU време на кадъра (без видеокартата): средно 192 мс, най-бавен 461 мс" t
APP W/E lines (pids ['6390', '7547', '8079', '8545', '9071', '9786', '10251', '10803', '11156', '16702', '17709', '18215', '19001', '20383', '21047', '22719']): 917 in 239 groups
      41  W/Parcel: Expecting binder but got null!
      37  E/OpenGLRenderer: Unable to match the desired swap behavior.
      23  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      23  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
      23  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      23  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      23  W/Gralloc4: allocator #.x is not supported
      10  E/AndroidRuntime: 	at java.util.regex.Pattern.compile(Pattern.java:#)
       8  E/ComposeInternal: 	at b#.a(r#-map-id-#d#d#e#a#f#abd#e#c#d#e#a#e#fd#b#f#b#b#:#)
       8  E/ComposeInternal: 	at pu#.j(r#-map-id-#d#d#e#a#f#abd#e#c#d#e#a#e#fd#b#f#b#b#:#)
       8  E/ComposeInternal: 	at android.view.ViewGroup.dispatchAttachedToWindow(ViewGroup.java:#)
       8  E/ComposeInternal: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  E/ComposeInternal: 	at java.util.regex.Pattern.compile(Pattern.java:#)
       8  E/AndroidRuntime: 	at pu#.j(r#-map-id-#d#d#e#a#f#abd#e#c#d#e#a#e#fd#b#f#b#b#:#)
       8  E/AndroidRuntime: 	at android.view.ViewGroup.dispatchAttachedToWindow(ViewGroup.java:#)
       8  E/AndroidRuntime: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  E/AndroidRuntime: 	at b#.a(r#-map-id-#d#d#e#a#f#abd#e#c#d#e#a#e#fd#b#f#b#b#:#)
       5  E/AndroidRuntime: FATAL EXCEPTION: main
       5  E/AndroidRuntime: Process: org.chyavorec.app, PID: #
       5  E/AndroidRuntime: java.lang.ExceptionInInitializerError
       5  E/AndroidRuntime: 	at android.os.Looper.loopOnce(Looper.java:#)
       5  E/AndroidRuntime: 	at android.os.Looper.loop(Looper.java:#)
       5  E/AndroidRuntime: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       5  E/AndroidRuntime: 	at java.lang.reflect.Method.invoke(Native Method)
       5  E/AndroidRuntime: 	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:#)
       5  E/AndroidRuntime: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
       5  E/AndroidRuntime: Caused by: java.util.regex.PatternSyntaxException: Syntax error in regexp pattern near index #
       5  E/AndroidRuntime:    ^
       5  E/AndroidRuntime: 	at com.android.icu.util.regex.PatternNative.compileImpl(Native Method)
contact sheets: 14 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6390', '7547', '8079', '8545', '9071', '9786', '10251', '10803', '11156', '16702', '17709', '18215', '19001', '20383', '21047', '22719']
== FATAL: 10
== ANR: 0
== StrictMode: 0
== Skipped: 68
   skipped-frames events=68 max=113 total=3079
== Davey: 94
   davey events=94 max=2444ms median=1182ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 6 block(s) {'FATAL': 5, 'ANR': 1} → crashes.txt
```

## w27a36x

```
part w27a36x; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3176 ms
## 1. Library vs centre hours: the live /library page, Contacts at the device's own time, then Wednesday 2 Dec 10:00 and 13:00 (Europe/Sofia)
RUNNER /library: Понеделник|08:00 – 12:00|08:00 – 12:00|08:00 – 12:00|08:00 – 12:00|08:00 – 12:00|Събота|
RUNNER /kontakti: 08:00 – 16:30|08:00 – 16:30|08:00 – 16:30|08:00 – 16:30|08:00 – 16:00|
CAP hours/01-contacts-now: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Секретар: Даниела Цвяткова · Обади се на Даниела Цвяткова · 0878 911 273 · Имейл · chitalishte_yavorec@abv.bg · Работно време
HOURS contacts at the device's own time (Sat Dec  5 21:38:53 UTC 2026): [Работно време] y=858-902 h=44 x=195-494|[Читалище] y=918-962 h=44 x=195-392|[Затворено · отваря в понеделник в 08:00] y=967-1004 h=37 x=195-936|[Понеделник – четвъртък: 08:00 – 16:30] y=1014-1121 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1131-1180 h=49 x=195-637|[Събота – неделя: почивен ден] y=1190-1239 h=49 x=195-836|[Библиотека] y=1286-1330 h=44 x=195-421|[Понеделник – петък: 08:00 – 12:00] y=1382-1431 h=49 x=195-929|
HOURS cache files with 'library-hours': none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-05 23:38 EET
device date now: Wed Dec  2 10:00:02 EET 2026
HOURS wed-1000 home (device Wed 02 Dec 10:00 EET): text="Читалище · Отворено до 16:30 · библиотеката до 12:00" 
    home nodes: [Читалище · Отворено до 16:30 · библиотеката до 12:00] y=2092-2127 h=35 x=42-1030|
HOURS wed-1000 book: text="Отворено до 12:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Отворено до 12:00] y=728-765 h=37 x=426-781|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-1000 contacts: [Работно време] y=874-918 h=44 x=195-494|[Читалище] y=934-978 h=44 x=195-392|[Отворено до 16:30] y=983-1020 h=37 x=195-546|[Понеделник – четвъртък: 08:00 – 16:30] y=1030-1137 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1147-1196 h=49 x=195-637|[Събота – неделя: почивен ден] y=1206-1255 h=49 x=195-836|[Библиотека] y=1302-1346 h=44 x=195-421|[Отворено до 12:00] y=1351-1388 h=37 x=195-550|[Понеделник – петък: 08:00 – 12:00] y=1398-1447 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-494|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:30] y=957-994 h=37 x=195-546|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Отворено до 12:00] y=1325-1362 h=37 x=195-550|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
device date now: Wed Dec  2 13:00:02 EET 2026
HOURS wed-1300 home (device Wed 02 Dec 13:00 EET): text="Читалище · Отворено до 16:30 · библиотеката е затворена" 
    home nodes: [Читалище · Отворено до 16:30 · библиотеката е затворена] y=2090-2127 h=37 x=42-1038|
HOURS wed-1300 book: text="Затворено · отваря утре в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря утре в 08:00] y=728-765 h=37 x=426-822|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-1300 contacts: [Работно време] y=886-930 h=44 x=195-494|[Читалище] y=946-990 h=44 x=195-392|[Отворено до 16:30] y=995-1032 h=37 x=195-546|[Понеделник – четвъртък: 08:00 – 16:30] y=1042-1149 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1159-1208 h=49 x=195-637|[Събота – неделя: почивен ден] y=1218-1267 h=49 x=195-836|[Библиотека] y=1314-1358 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1363-1400 h=37 x=195-800|[Понеделник – петък: 08:00 – 12:00] y=1410-1459 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-494|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:30] y=957-994 h=37 x=195-546|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1325-1362 h=37 x=195-800|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
device date now: Wed Dec  2 07:30:02 EET 2026
HOURS wed-0730 home (device Wed 02 Dec 07:30 EET): text="Читалище · Затворено · отваря днес в 08:00" 
    home nodes: [Читалище · Затворено · отваря днес в 08:00] y=2071-2108 h=37 x=42-842|
HOURS wed-0730 book: text="Затворено · отваря днес в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря днес в 08:00] y=728-765 h=37 x=426-1021|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-0730 contacts: [Работно време] y=852-896 h=44 x=195-494|[Читалище] y=912-956 h=44 x=195-392|[Затворено · отваря днес в 08:00] y=961-998 h=37 x=195-790|[Понеделник – четвъртък: 08:00 – 16:30] y=1008-1115 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1125-1174 h=49 x=195-637|[Събота – неделя: почивен ден] y=1184-1233 h=49 x=195-836|[Библиотека] y=1280-1324 h=44 x=195-421|[Понеделник – петък: 08:00 – 12:00] y=1376-1425 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-494|[Читалище] y=908-952 h=44 x=195-392|[Затворено · отваря днес в 08:00] y=957-994 h=37 x=195-790|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
device date now: Wed Dec  2 12:00:32 EET 2026
HOURS wed-1200 home (device Wed 02 Dec 12:01 EET): text="Читалище · Отворено до 16:30 · библиотеката е затворена" 
    home nodes: [Читалище · Отворено до 16:30 · библиотеката е затворена] y=2094-2127 h=33 x=42-1038|
HOURS wed-1200 book: text="Затворено · отваря утре в 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Затворено · отваря утре в 08:00] y=728-765 h=37 x=426-822|[Библиотека] y=1857-1901 h=44 x=53-449|[Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.] y=2026-2198 h=172 x=53-1027|
HOURS wed-1200 contacts: [Работно време] y=952-996 h=44 x=195-494|[Читалище] y=1012-1056 h=44 x=195-392|[Отворено до 16:30] y=1061-1098 h=37 x=195-546|[Понеделник – четвъртък: 08:00 – 16:30] y=1108-1215 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1225-1274 h=49 x=195-637|[Събота – неделя: почивен ден] y=1284-1333 h=49 x=195-836|[Библиотека] y=1380-1424 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1429-1466 h=37 x=195-800|[Понеделник – петък: 08:00 – 12:00] y=1476-1525 h=49 x=195-929|
    contacts after a short scroll: [Работно време] y=848-892 h=44 x=195-494|[Читалище] y=908-952 h=44 x=195-392|[Отворено до 16:30] y=957-994 h=37 x=195-546|[Понеделник – четвъртък: 08:00 – 16:30] y=1004-1111 h=107 x=195-985|[Петък: 08:00 – 16:00] y=1121-1170 h=49 x=195-637|[Събота – неделя: почивен ден] y=1180-1229 h=49 x=195-836|[Библиотека] y=1276-1320 h=44 x=195-421|[Затворено · отваря утре в 08:00] y=1325-1362 h=37 x=195-800|[Понеделник – петък: 08:00 – 12:00] y=1372-1421 h=49 x=195-929|
## 1b. English, Wednesday 10:00 and 13:00 (Home and Contacts)
device date now: Wed Dec  2 10:00:02 EET 2026
HOURS en-wed-1000 home (device Wed 02 Dec 10:00 EET): text="Centre · Open until 16:30 · library until 12:00" 
    home nodes: [Open catalogue] y=1487-1540 h=53 x=747-1037|[Centre · Open until 16:30 · library until 12:00] y=1597-1634 h=37 x=42-778|[My library] y=2253-2295 h=42 x=461-620|
HOURS en-wed-1000 book: text="Open until 12:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Open until 12:00] y=728-765 h=37 x=426-723|[Library] y=1857-1901 h=44 x=53-449|[Availability comes from the library’s public catalogue (InvLib) and updates when the librarian saves changes. “Not on the shelf” means the item is on loan or temporarily unavailable.] y=2082-2209 h=127 x=53-1027|
HOURS en-wed-1000 contacts: [Opening hours] y=969-1013 h=44 x=195-460|[Community centre] y=1029-1073 h=44 x=195-511|[Open until 16:30] y=1078-1115 h=37 x=195-488|[Monday – Thursday: 08:00 – 16:30] y=1125-1174 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1184-1233 h=49 x=195-615|[Saturday – Sunday: closed] y=1243-1292 h=49 x=195-723|[Library] y=1339-1383 h=44 x=195-314|[Open until 12:00] y=1388-1425 h=37 x=195-492|[Monday – Friday: 08:00 – 12:00] y=1435-1484 h=49 x=195-819|
    contacts after a short scroll: [Opening hours] y=906-950 h=44 x=195-460|[Community centre] y=966-1010 h=44 x=195-511|[Open until 16:30] y=1015-1052 h=37 x=195-488|[Monday – Thursday: 08:00 – 16:30] y=1062-1111 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1121-1170 h=49 x=195-615|[Saturday – Sunday: closed] y=1180-1229 h=49 x=195-723|[Library] y=1276-1320 h=44 x=195-314|[Open until 12:00] y=1325-1362 h=37 x=195-492|[Monday – Friday: 08:00 – 12:00] y=1372-1421 h=49 x=195-819|
device date now: Wed Dec  2 13:00:02 EET 2026
HOURS en-wed-1300 home (device Wed 02 Dec 13:00 EET): text="Centre · Open until 16:30 · library closed" 
    home nodes: [Open catalogue] y=1946-1999 h=53 x=747-1037|[Centre · Open until 16:30 · library closed] y=2056-2093 h=37 x=42-712|[My library] y=2253-2295 h=42 x=461-620|
HOURS en-wed-1300 book: text="Closed · opens tomorrow at 08:00" 
    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): [Closed · opens tomorrow at 08:00] y=728-765 h=37 x=426-1003|[Library] y=1857-1901 h=44 x=53-449|[Availability comes from the library’s public catalogue (InvLib) and updates when the librarian saves changes. “Not on the shelf” means the item is on loan or temporarily unavailable.] y=2082-2209 h=127 x=53-1027|
HOURS en-wed-1300 contacts: [Opening hours] y=906-950 h=44 x=195-460|[Community centre] y=966-1010 h=44 x=195-511|[Open until 16:30] y=1015-1052 h=37 x=195-488|[Monday – Thursday: 08:00 – 16:30] y=1062-1111 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1121-1170 h=49 x=195-615|[Saturday – Sunday: closed] y=1180-1229 h=49 x=195-723|[Library] y=1276-1320 h=44 x=195-314|[Closed · opens tomorrow at 08:00] y=1325-1362 h=37 x=195-772|[Monday – Friday: 08:00 – 12:00] y=1372-1421 h=49 x=195-819|
    contacts after a short scroll: [Opening hours] y=906-950 h=44 x=195-460|[Community centre] y=966-1010 h=44 x=195-511|[Open until 16:30] y=1015-1052 h=37 x=195-488|[Monday – Thursday: 08:00 – 16:30] y=1062-1111 h=49 x=195-882|[Friday: 08:00 – 16:00] y=1121-1170 h=49 x=195-615|[Saturday – Sunday: closed] y=1180-1229 h=49 x=195-723|[Library] y=1276-1320 h=44 x=195-314|[Closed · opens tomorrow at 08:00] y=1325-1362 h=37 x=195-772|[Monday – Friday: 08:00 – 12:00] y=1372-1421 h=49 x=195-819|
## 1c. Book page at font scale 1.3 (13:00): the badge falls back to the short text or wraps
device date now: Wed Dec  2 13:00:04 EET 2026
HOURS font 1.3 book: [Затворено · отваря утре в 08:00] y=784-832 h=48 x=426-928|
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-12-02 11:00 UTC
device date now: Sat Dec  5 21:47:06 UTC 2026
HOURS: FATAL(any process)=0 of the app=0 ANR=0
## 3. „Стани член“: from Още (tile) and from Моето › Моето членство as a guest; fields, kind, validation errors (send only with the consent unchecked and offline), light / dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAP join/01-from-more: targets=5 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN from Още: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" text="Ранна информация за предстоящите съби
CAP join/02-scroll-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Име, презиме и фамилия * · Населено място и адрес * · Телефон *
CAP join/03-scroll-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Имейл (ако имаш) · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ)
CAP join/04-scroll-4: targets=13 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=15 ellipsized=0 | Колективно — организация · ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ) · Библиотека · Фолклорна група · Народни танци · „Яворски хлапета“
CAP join/10-membership-guest: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Влез, за да видиш членството · След вход тук е членството т · Вход · Читателският номер и ПИН-ът  · Още не си член? · Подай заявление от телефона 
MEMBERSHIP guest: invite SHOWN; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Още не си член?" text="Подай заявление от телефона — членският внос е 2,00 € на година." text="Стани член" content-desc="Назад" text="Моето членство" 
CAP join/11-from-membership: targets=5 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN from Моето членство: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" 
## 3b. The form: send tapped with every field empty (offline, consent unchecked) → field errors
offline: airplane=1
IME now: org.pc.helper/.Ime
JOIN empty-before: FIELD [] focused=false y=1732|FIELD [] focused=false y=1930|FIELD [] focused=false y=2128|FIELD [] focused=false y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
JOIN empty: consent [checkable=true checked=false bounds=[42,1445][1038,1709]], airplane mode on → tap „Изпрати заявлението“ @ 580 1924 (validation must stop it: the consent is required)
CAP join/20-empty-sent: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
JOIN empty-after-send: ; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join/21-empty-errors-top: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER NotificationShade | texts=29 ellipsized=0 | Silent · Android System · • · 13 minutes ago · Expand · 2
JOIN empty-top: ; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join/22-empty-errors-2: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
## 3c. Filled name / place / phone, a bad e-mail, kind → minor (parent field), org, back to minor with no parent; send again
JOIN: field 'Име, презиме и фамилия *|First, middle and last name *' not found
CAP join/30-name: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=53 ellipsized=0 | Search · Google app · Search web and more · Voice search · Google Lens · Calendar
JOIN: field 'Населено място и адрес *|Town or village and address *' not found
JOIN: field 'Телефон *|Phone *' not found
JOIN: field 'Имейл (ако имаш)|E-mail (if you have one)' not found
CAP join/31-fields: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=53 ellipsized=0 | Search · Google app · Search web and more · Voice search · Google Lens · Calendar
JOIN filled: FIELD [Search web and more] focused=false y=156|; parent field absent; org field absent; offline notice absent; sent no; consent absent
JOIN: 'спомагателен член (до 18|associate member (under 18' not found
JOIN: 'Колективно — организация|Collective — an organisation' not found
JOIN: 'спомагателен член (до 18|associate member (under 18' not found
JOIN invalid: send button not found
JOIN: 'действителен член (навършени|full member (18 and over' not found
## 3d. Dark theme (system night mode): the form with the errors
CAP join/40-dark-top: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER NotificationShade | texts=29 ellipsized=0 | Silent · Android System · • · 22 minutes ago · Expand · 2
CAP join/41-dark-2: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
CAP join/42-dark-bottom: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=53 ellipsized=0 | Search · Google app · Search web and more · Voice search · Google Lens · Calendar
JOIN dark: FIELD [Search web and more] focused=false y=156|; parent field absent; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
online again: airplane 0
JOIN: logcat lines with 'membership' since the start of the section: 
JOIN: FATAL(any process)=1 of the app=1 ANR=0
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 689, 827, 755)
CAP gsearch/02-expanded-empty: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.gms/com.google.android.gms.auth.uiflows.minutemaid.MinuteMaidActivity | texts=1 ellipsized=1 [Checking info…] | Checking info…
SEARCH 'кога работи библиотеката': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: text="Checking info…" 
SEARCH 04-qa-library-source: no „Източник:“
SEARCH reopened: expanded=no query-12=no hint=no tabbar=no app-in-front=NO IME mInputShown=false
CAP gsearch/05-qa-chairman: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.gms/com.google.android.gms.auth.uiflows.minutemaid.MinuteMaidActivity | texts=5 ellipsized=0 | Sign in - Google Accounts · Sign in with ease · We can search for accounts c · SKIP · NEXT
SEARCH 'кой е председателят': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: text="Sign in - Google Accounts" text="Sign in with ease" text="We can search for accounts connected to this phone number by obtaining your number from your carrier and exchanging device info, such as your SIM card identifier (standard message and data rates may apply)." text="SKIP" text="NEXT" 
SEARCH 06-qa-chairman-source: no „Източник:“
SEARCH reopened: expanded=no query-12=no hint=no tabbar=no app-in-front=NO IME mInputShown=false
CAP gsearch/07-results-vazov: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
SEARCH 'вазов': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: content-desc="At a glance" text="Sat, Dec 5" content-desc="Sat, Dec 5" text="Gmail" content-desc="Gmail" text="Photos" content-desc="Photos" text="YouTube" content-desc="YouTube" content-desc="Home" text="Phone" content-desc="Phone" text="Messages" content-desc="Messages" text="Chrome" content-desc="Chrome" 
CAP gsearch/08-results-vazov-noime: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
CAP gsearch/10-qa-dark: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.gms/com.google.android.gms.auth.uiflows.minutemaid.MinuteMaidActivity | texts=5 ellipsized=0 | Sign in - Google Accounts · Sign in with ease · We can search for accounts c · SKIP · NEXT
CAP gsearch/11-collapsed-dark: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=3 of the app=3 ANR=1
## 5. Catalogue: typing (Cyrillic, test IME), the rows after typing settles (title / author / cover), „×“ clears
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
CAP catalog/01-all: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Търси навсякъде · Сканирай баркод · Всичко · Заглавие · Автор · ISBN
CATALOG all: 2446 results
IME now: org.pc.helper/.Ime
CAP catalog/02-va: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=51 ellipsized=0 | ва · Изчисти · Всичко · Заглавие · Автор · ISBN
CATALOG 'ва': field [ text="ва"] 174 results; row 1 y=811-1029: Легенда за изгрева / Димитър Василев / налична / ·|row 2 y=1029-1247: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 3 y=1247-1465: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 4 y=1465-1683: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 5 y=1683-1901: Далечният селото — том 3 / Васил Ангелов / налична / ·|row 6 y=1901-2064: Далечният селото — том 3 / Васил Ангелов / налична / ·|rows 6, without text 0|
CAP catalog/03-vazov: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | вазов · Изчисти · Всичко · Заглавие · Автор · ISBN
CATALOG 'вазов': field [ text="вазов"]  results; rows 0, without text 0|
CAP catalog/04-vazov-noime: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Честит Никулден! · Ден на рибарите и моряците.  · Изпрати честитка
CATALOG: no „×“: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците. Честит имен ден на всички, които празнуват!" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за търсене" text="Търси книга, новина, съ
CAP catalog/06-shtarkel: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
CATALOG 'щъркел': field []  results; row 1 y=1483-1756: Gmail|row 2 y=1483-1756: Photos|row 3 y=1483-1756: YouTube|row 4 y=1873-2068: Phone|row 5 y=1873-2068: Messages|row 6 y=1873-2068: Chrome|row 7 y=1873-2068: Gmail|rows 7, without text 0|
CAP catalog/07-deleted: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
CATALOG after deleting: field []  results (all: 2446)
CAP catalog/08-12: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
CATALOG '12':  results; rows 7, without text 0
CAP catalog/09-12-scrolled: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=53 ellipsized=0 | Search · Google app · Search web and more · Voice search · Google Lens · Calendar
CATALOG '12' scrolled: rows 20, without text 0
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CATALOG: FATAL(any process)=1 of the app=1 ANR=0
## 7/8. Documents sizes (КБ/МБ, English KB/MB), Settings rows, the theme and language dialogs (gap above „Затвори“)
CAP polish/docs-bg-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4, · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
DOCS bg: 3 size(s); units ['КБ', 'МБ']; 4,1 МБ | 393,1 КБ | 988,2 КБ
CAP polish/docs-bg-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 4, · Декларация за частни интерес · Декларацията за частни интер · Отвори с приложение за PDF: 
DOCS bg (scrolled): 3 size(s); units ['КБ', 'МБ']; 4,1 МБ | 393,1 КБ | 988,2 КБ
CAP polish/settings-bg-top: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP polish/settings-bg-2: targets=11 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Зелено и сребро · Червено, черно и слонова кос · Черно (OLED) · Чисто черен фон в тъмната те · Цветове от тапета · Цветовете на телефона, взети
CAP polish/theme-dialog-bg: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
THEME DIALOG bg: gap: dialog (120, 849, 960, 1615); lowest text above the button [Тъмна] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Тема | Както системата | Светла | Тъмна
CAP polish/lang-dialog-bg: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
LANGUAGE DIALOG bg: gap: dialog (120, 849, 960, 1615); lowest text above the button [English] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Език | Както системата | Български | English
CAP polish/docs-en-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
DOCS en: 3 size(s); units ['KB', 'MB']; 4.1 MB | 393.1 KB | 988.2 KB
CAP polish/docs-en-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Documents · Historical articles · Declarations · May 14, 2026  · Декларация за частни интерес · Декларацията за частни интер · Open with a PDF app: Деклара
DOCS en (scrolled): 3 size(s); units ['KB', 'MB']; 4.1 MB | 393.1 KB | 988.2 KB
CAP polish/settings-en-top: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | APPEARANCE · Theme · System default · Text size · Standard · Palette
CAP polish/settings-en-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Gold and wheat · Green and silver · Red, black and ivory · Black (OLED) · Pure black background in the · Colours from wallpaper
CAP polish/theme-dialog-en: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Theme · System default · Light · Dark · Close
THEME DIALOG en: gap: dialog (120, 849, 960, 1615); lowest text above the button [Dark] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Theme | System default | Light | Dark
CAP polish/lang-dialog-en: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Language · System default · Български · English · Close
LANGUAGE DIALOG en: gap: dialog (120, 849, 960, 1615); lowest text above the button [English] bottom 1370; button top 1463; gap 93 px = 35 dp; texts: Language | System default | Български | English
POLISH: FATAL(any process)=0 of the app=0 ANR=0
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP rows-new/search-new: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER com.google.android.apps.nexuslauncher/com.google.android.apps.nexuslauncher.NexusLauncherActivity | texts=22 ellipsized=0 | At a glance · Sat, Dec 5 · Sat, Dec 5 · Gmail · Gmail · Photos
SEARCH LIST new: rows 7, without text 0; content-desc="At a glance" text="Sat, Dec 5" content-desc="Sat, Dec 5" text="Gmail" content-desc="Gmail" text="Photos" content-desc="Photos" text="YouTube" content-desc="YouTube" content-desc="Home" text="Phone" content-desc="Phone" 
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z0. Crashes and ANRs of the whole part
W27C w27a36x (API 36): FATAL(any process)=6 of the app=6 ANR=1; FATAL lines 6, ANR lines 1, app process deaths 5
W27C w27a36x app FATAL blocks: 6; ANR of the app: 0
12-05 21:49:41.659  9351  9351 E AndroidRuntime: FATAL EXCEPTION: main
12-05 21:49:41.659  9351  9351 E AndroidRuntime: Process: org.chyavorec.app, PID: 9351
12-05 21:49:41.659  9351  9351 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 21:49:41.659  9351  9351 E AndroidRuntime: 	at p7.a(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:345)
--
12-05 22:00:42.551 14232 14232 E AndroidRuntime: FATAL EXCEPTION: main
12-05 22:00:42.551 14232 14232 E AndroidRuntime: Process: org.chyavorec.app, PID: 14232
12-05 22:00:42.551 14232 14232 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 22:00:42.551 14232 14232 E AndroidRuntime: 	at wa2.<init>(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:139)
--
12-05 22:02:01.209 15233 15233 E AndroidRuntime: FATAL EXCEPTION: main
12-05 22:02:01.209 15233 15233 E AndroidRuntime: Process: org.chyavorec.app, PID: 15233
12-05 22:02:01.209 15233 15233 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 22:02:01.209 15233 15233 E AndroidRuntime: 	at wa2.<init>(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:139)
--
12-05 22:02:06.263   638   749 I WindowManager: ANR in Window{c1c7b10 u0 org.chyavorec.app/org.chyavorec.app.MainActivity}. Reason:Input dispatching timed out (c1c7b10 org.chyavorec.app/org.chyavorec.app.MainActivity is not responding. Wait
12-05 22:02:06.267   638 15561 D ActivityManager: created ANR temporary file:/data/anr/temp_anr_2379638900495823157.txt
12-05 22:02:06.267   638 15561 I ActivityManager: Collecting stacks for pid 15233 into temporary file temp_anr_2379638900495823157.txt
--
12-05 22:03:26.372 15885 15885 E AndroidRuntime: FATAL EXCEPTION: main
12-05 22:03:26.372 15885 15885 E AndroidRuntime: Process: org.chyavorec.app, PID: 15885
12-05 22:03:26.372 15885 15885 E AndroidRuntime: java.lang.ExceptionInInitializerError
12-05 22:03:26.372 15885 15885 E AndroidRuntime: 	at wa2.<init>(r8-map-id-24d014d4e70a84f4abd955097e1c709d653e5a5e1fd54b34489f15816b27b846:139)
--
contact sheets: 12 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: 2 entries, 1 distinct
     2  crash: java.lang.ExceptionInInitializerError ← java.util.regex.PatternSyntaxException: Syntax error in regexp pattern near inde
   keys of an entry: at, count, error, stack, tag
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 17 | Първи кадър: медиана 1727 мс, последен 1727 мс | Пълно показване: медиана 2092 мс, последно 1767 мс | Насечени кадри по екрани | more: 6,4 % от 110 кадъра · най-бавен 254 мс | CPU време на кадъра (б
DIAG SCREEN (scrolled): text="Пълно показване: медиана 2092 мс, последно 1767 мс" text="Насечени кадри по екрани" text="more: 6,4 % от 110 кадъра · най-бавен 254 мс" text="CPU време на кадъра (без видеокартата): средно 183 мс, най-бавен 434 мс" text="settings: 3,8 % от 239 кадъра · най-бавен 565 мс" text="CPU време на кадъра (без видеокартата): средно 241 мс, най-бавен 898 мс" text="home: 0,6 % от 971 кадъра · най-бавен 1019 мс" text="CPU време на кадъра (без видеокартата): средно 220 мс, най-бавен 1569 мс" text="contacts: 0,0 % от 93 кадъра · най-бавен 219 мс" text="CPU време на кадъра (без видеокартата): средно 189 мс, най-бавен 512 мс" text="book: 0,0 % от 58 кадъра · най-бавен 196 мс" text="CPU време на кадъра 
APP W/E lines (pids ['4435', '5637', '6304', '6820', '7350', '7842', '8339', '8926', '9351', '14232', '15233', '15885', '16655', '17475', '18160', '18834', '19296']): 2475 in 293 groups
     488  W/Codec2Client: query -- param skipped: index = #.
     345  W/ColorUtils: expected specified color aspects (#:#:#:#)
     147  W/HWUI: Image decoding logging dropped!
     122  E/MediaCodec: Media Quality Service not found.
     122  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     122  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      24  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      24  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      24  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      24  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      24  W/HWUI: Unknown dataspace #
      24  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      24  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      24  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      12  E/AndroidRuntime: 	at java.util.regex.Pattern.compile(Pattern.java:#)
      10  E/ComposeInternal: 	at pu#.j(r#-map-id-#d#d#e#a#f#abd#e#c#d#e#a#e#fd#b#f#b#b#:#)
      10  E/ComposeInternal: 	at android.view.ViewGroup.dispatchAttachedToWindow(ViewGroup.java:#)
      10  E/ComposeInternal: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      10  E/ComposeInternal: 	at java.util.regex.Pattern.compile(Pattern.java:#)
      10  E/AndroidRuntime: 	at pu#.j(r#-map-id-#d#d#e#a#f#abd#e#c#d#e#a#e#fd#b#f#b#b#:#)
      10  E/AndroidRuntime: 	at android.view.ViewGroup.dispatchAttachedToWindow(ViewGroup.java:#)
      10  E/AndroidRuntime: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  E/ComposeInternal: 	at b#.a(r#-map-id-#d#d#e#a#f#abd#e#c#d#e#a#e#fd#b#f#b#b#:#)
       6  E/AndroidRuntime: FATAL EXCEPTION: main
       6  E/AndroidRuntime: Process: org.chyavorec.app, PID: #
       6  E/AndroidRuntime: java.lang.ExceptionInInitializerError
       6  E/AndroidRuntime: 	at android.os.Looper.loopOnce(Looper.java:#)
       6  E/AndroidRuntime: 	at android.os.Looper.loop(Looper.java:#)
       6  E/AndroidRuntime: 	at android.app.ActivityThread.main(ActivityThread.java:#)
contact sheets: 13 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4435', '5637', '6304', '6820', '7350', '7842', '8339', '8926', '9351', '14232', '15233', '15885', '16655', '17475', '18160', '18834', '19296']
== FATAL: 12
== ANR: 0
== StrictMode: 0
== Skipped: 43
   skipped-frames events=43 max=101 total=2248
== Davey: 80
   davey events=80 max=2537ms median=1010ms
== NativeLink: 24
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 7 block(s) {'FATAL': 6, 'ANR': 1} → crashes.txt
```

## w27j33

```
part w27j33; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5156 ms
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1732|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1930|FIELD [0888000000] focused=false y=2128|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1195|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1393|FIELD [0888000000] focused=false y=1591|FIELD [test@] focused=true y=1789|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=334|FIELD [с. Яворец, ул. Тестова 1] focused=false y=532|FIELD [0888000000] focused=false y=730|FIELD [test@] focused=true y=928|FIELD [] focused=false y=1706|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=407|FIELD [с. Яворец, ул. Тестова 1] focused=false y=605|FIELD [0888000000] focused=false y=803|FIELD [test@] focused=true y=1001|FIELD [] focused=false y=1779|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=655|FIELD [с. Яворец, ул. Тестова 1] focused=false y=853|FIELD [0888000000] focused=false y=1051|FIELD [test@] focused=false y=1249|FIELD [Родител Тестов] focused=true y=2027|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
CAP join2/62-dark-2: targets=13 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
CAP join2/63-dark-3: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | 0888000000 · test@ · Имейл (ако имаш) · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен 
JOIN dark: FIELD [0888000000] focused=false y=296|FIELD [test@] focused=false y=341|FIELD [Родител Тестов] focused=true y=1119|FIELD [] focused=false y=1897|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2285][1038,2400]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W27C w27j33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W27C w27j33 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3661 мс, последен 3661 мс | Пълно показване: медиана 3661 мс, последно 3661 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3661 мс, последен 3661 мс" text="Пълно показване: медиана 3661 мс, последно 3661 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['5156']): 8 in 8 groups
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       1  W/Parcel: Expecting binder but got null!
       1  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       1  W/Gralloc4: allocator #.x is not supported
       1  E/OpenGLRenderer: Unable to match the desired swap behavior.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=e#d#a#-#ec-#bd#-#-#b#b#bd#, generation=#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5156']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 16
   skipped-frames events=16 max=92 total=898
== Davey: 33
   davey events=33 max=2814ms median=894ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w27j36x

```
part w27j36x; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 6857 ms
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1667|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1865|FIELD [0888000000] focused=false y=2063|FIELD [test@] focused=true y=2261|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1161|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1359|FIELD [0888000000] focused=false y=1557|FIELD [test@] focused=true y=1755|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=409|FIELD [0888000000] focused=false y=607|FIELD [test@] focused=true y=805|FIELD [] focused=false y=1583|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=293|FIELD [с. Яворец, ул. Тестова 1] focused=false y=491|FIELD [0888000000] focused=false y=689|FIELD [test@] focused=true y=887|FIELD [] focused=false y=1665|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=480|FIELD [с. Яворец, ул. Тестова 1] focused=false y=678|FIELD [0888000000] focused=false y=876|FIELD [test@] focused=false y=1074|FIELD [Родител Тестов] focused=true y=1852|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
CAP join2/62-dark-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
CAP join2/63-dark-3: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | test@ · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · Родител Тестов
JOIN dark: FIELD [test@] focused=false y=231|FIELD [Родител Тестов] focused=true y=906|FIELD [] focused=false y=1684|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2072][1038,2336]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W27C w27j36x (API 36): FATAL(any process)=0 of the app=0 ANR=1; FATAL lines 0, ANR lines 2, app process deaths 0
W27C w27j36x app FATAL blocks: 0; ANR of the app: 0
12-05 22:26:55.334   633  2560 E ActivityManager: ANR in com.google.android.gms.persistent
12-05 22:26:55.334   633  2560 E ActivityManager: PID: 1356
12-05 22:26:55.334   633  2560 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-05 22:28:16.872   633  4514 E ActivityManager: ANR in com.google.android.gms.persistent
12-05 22:28:16.872   633  4514 E ActivityManager: PID: 2926
12-05 22:28:16.872   633  4514 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2349 мс, последен 2349 мс | Пълно показване: медиана 2349 мс, последно 2349 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на устройството — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2349 мс, последен 2349 мс" text="Пълно показване: медиана 2349 мс, последно 2349 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['3752']): 138 in 22 groups
      40  W/Codec2Client: query -- param skipped: index = #.
      33  W/ColorUtils: expected specified color aspects (#:#:#:#)
      11  E/MediaCodec: Media Quality Service not found.
      11  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      11  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       9  W/HWUI: Image decoding logging dropped!
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       1  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       1  W/HWUI: Unknown dataspace #
       1  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#eb#e#-b#e#-#-a#-ad#eb#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object t#.u(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@fc#daec
       1  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#efbe#e
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3752']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 16
   skipped-frames events=16 max=126 total=865
== Davey: 34
   davey events=34 max=2874ms median=1200ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

## w27t33

```
part w27t33; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3292 ms
## 6a. „Искам да прочета“: books added by inventory-number links (phone layout)
WANT added 7 books (inv 1..7)
## 6b. Tablet portrait 1600x2560 px at density 320 (800x1280 dp)
TABLET: 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0
CAP tablet-portrait/01-home: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-portrait/10-news: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET portrait news: 5 cards/cells (≥120 px, x ≥ 0); columns by left x: [200, 900]; widths: [680, 1380]
CAP tablet-portrait/11-news-2: targets=24 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=6 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET portrait news scrolled: 7 cards/cells (≥120 px, x ≥ 0); columns by left x: [200, 900]; widths: [680, 1380]
CAP tablet-portrait/20-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
TABLET portrait article: width 1280 px = 640 dp; left 160 right margin 160 (W 1600); [Групата за народни танци при читалището, ФФ „Врабе]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [Нашите танцьори представиха достойно читалището и ]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [С много настроение, талант и любов към българския ]|
CAP tablet-portrait/21-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
TABLET portrait article scrolled: width 1280 px = 640 dp; left 160 right margin 160 (W 1600); [Групата за народни танци при читалището, ФФ „Врабе]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [Нашите танцьори представиха достойно читалището и ]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [С много настроение, талант и любов към българския ]|
CAP tablet-portrait/30-catalog: targets=28 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=75 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET portrait catalogue: placeholder [none for /Избери книга вляво|Pick a book on the left/|]; results header [[2446 резултата  ·  данни от InvLib към 04.12.2026] cx=518 (32% of W) bounds=(192, 503, 844, 532)|]
CAP tablet-portrait/31-catalog-book: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=28 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 04.12.2026 · Затворено · отваря в понедел · Искам да прочета
TABLET portrait catalogue after a tap on the first row (@ 880 793): placeholder [none for /Избери книга вляво|Pick a book on the left/|]; want button [[Искам да прочета] cx=531 (33% of W) bounds=(400, 672, 663, 705)|]; texts: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 04.12.2026" text="Затворено · отваря в понеделник в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" 
CAP tablet-portrait/32-catalog-after-back: targets=28 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=75 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET portrait after Back: placeholder [none for /Избери книга вляво|Pick a book on the left/|]
CAP tablet-portrait/40-want: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | Наличност към 04.12.2026 · Плъзни книга настрани, за да · Времето на изгрева — том 3 · Димитър Николов · Още действия · налична
TABLET portrait want-to-read: title [[Искам да прочета] cx=278 (17% of W) bounds=(112, 174, 444, 228)|]; cells right of 35% W: 3 cards/cells (≥120 px, x ≥ 560); columns by left x: [660, 960, 1280]; widths: [300]
TABLET portrait want-to-read texts: text="Наличност към 04.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Времето на изгрева — том 3" text="Димитър Николов" content-desc="Още действия" text="налична" text="Гласът на любовта" text="Симеон Василев" content-desc="Още действия" text="налична" text="Времето на любовта" text="Владимир Христов" content-desc="Още действия" text="налична" 
## 6c. Tablet landscape (2560x1600 px, 1280x800 dp)
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
CAP tablet-landscape/01-home: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-landscape/10-news: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape news: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape/11-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=6 | front: app | texts=28 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape news scrolled: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape/20-article: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape article: width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [С много настроение, талант и любов към българския ]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Групата за народни танци при НЧ „Васил Левски – 19]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Групата за народни танци при читалището, ФФ „Врабе]|
CAP tablet-landscape/21-article-2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape article scrolled: width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [С много настроение, талант и любов към българския ]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Групата за народни танци при НЧ „Васил Левски – 19]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Групата за народни танци при читалището, ФФ „Врабе]|
CAP tablet-landscape/30-catalog: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET landscape catalogue: placeholder [[Избери книга вляво — тя ще се отвори тук.] cx=1901 (74% of W) bounds=(1545, 840, 2257, 877)|]; results header [[2446 резултата  ·  данни от InvLib към 04.12.2026] cx=792 (30% of W) bounds=(466, 414, 1118, 443)|]
CAP tablet-landscape/31-catalog-book: targets=29 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=74 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET landscape catalogue after a tap on the first row (@ 836 704): placeholder [none for /Избери книга вляво|Pick a book on the left/|]; want button [[Искам да прочета] cx=1909 (74% of W) bounds=(1778, 583, 2041, 616)|]; texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" 
CAP tablet-landscape/32-catalog-after-back: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET landscape after Back: placeholder [[Избери книга вляво — тя ще се отвори тук.] cx=1901 (74% of W) bounds=(1545, 840, 2257, 877)|]
CAP tablet-landscape/40-want: targets=26 MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET landscape want-to-read: title [[Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|[Искам да прочета] cx=1656 (64% of W) bounds=(1490, 85, 1822, 139)|]; cells right of 35% W: 6 cards/cells (≥120 px, x ≥ 896); columns by left x: [1380]; widths: [1180]
TABLET landscape want-to-read texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" 
CAP tablet-landscape/41-want-book: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET landscape a cover tapped (@ 1027 1071): [Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" 
CAP tablet-landscape/42-want-after-back: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
## 6d. Landscape, dark, English: News and the catalogue
CAP tablet-landscape-en-dark/10-news: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Home · Catalogue · My library · News · More · News
TABLET land-en-dark news: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape-en-dark/11-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=6 | front: app | texts=28 ellipsized=0 | Home · Catalogue · My library · News · More · News
TABLET land-en-dark news scrolled: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape-en-dark/30-catalog: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Home · Catalogue · My library · News · More · Search everything
TABLET land-en-dark catalogue: placeholder [[Pick a book on the left — it opens here.] cx=1901 (74% of W) bounds=(1613, 840, 2189, 877)|]; results header [[2446 results  ·  InvLib data as of Dec 4, 2026] cx=738 (28% of W) bounds=(466, 414, 1010, 443)|]
CAP tablet-landscape-en-dark/31-catalog-book: targets=29 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=74 ellipsized=0 | Home · Catalogue · My library · News · More · Search everything
TABLET land-en-dark catalogue after a tap on the first row (@ 836 704): placeholder [none for /Избери книга вляво|Pick a book on the left/|]; want button [[Want to read] cx=1864 (72% of W) bounds=(1778, 583, 1951, 616)|]; texts: text="Home" text="Catalogue" text="My library" text="News" text="More" text="Search everything" content-desc="Scan barcode" text="Everything" text="Title" text="Author" 
CAP tablet-landscape-en-dark/32-catalog-after-back: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Home · Catalogue · My library · News · More · Search everything
TABLET land-en-dark after Back: placeholder [[Pick a book on the left — it opens here.] cx=1901 (74% of W) bounds=(1613, 840, 2189, 877)|]
TABLET: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W27C w27t33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W27C w27t33 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 2896 мс, последен 4398 мс | Пълно показване: медиана 3243 мс, последно 4916 мс | Насечени кадри по екрани | catalog: 2,4 % от 83 кадъра · най-бавен 477 мс | CPU време на кадъра (
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 2896 мс, последен 4398 мс" text="Пълно показване: медиана 3243 мс, последно 4916 мс" text="Насечени кадри по екрани" text="catalog: 2,4 % от 83 кадъра · най-бавен 477 мс" text="CPU време на кадъра (без видеокартата): средно 452 мс, най-бавен 1036 мс" text="my: 0,6 % от 157 кадъра · най-бавен 747 мс" text="CPU време на кадъра (без видеокартата): средно 425 мс, най-бавен 1306 мс" text="home: 0,0 % от 273 кадъра · най-бавен 1316 мс" text="CPU вре
APP W/E lines (pids ['5278', '8223', '10592', '11308']): 38 in 9 groups
      10  E/OpenGLRenderer: Unable to match the desired swap behavior.
       6  W/Parcel: Expecting binder but got null!
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/Gralloc4: allocator #.x is not supported
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#f-#a-#-#a#b-#e#cc, generation=#)
       1  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5278', '8223', '10592', '11308']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 38
   skipped-frames events=38 max=124 total=1755
== Davey: 103
   davey events=103 max=3756ms median=850ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w27t36x

```
part w27t36x; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4111 ms
## 6a. „Искам да прочета“: books added by inventory-number links (phone layout)
WANT added 7 books (inv 1..7)
## 6b. Tablet portrait 1600x2560 px at density 320 (800x1280 dp)
TABLET: 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0
CAP tablet-portrait/01-home: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-portrait/10-news: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET portrait news: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [200, 900]; widths: [680, 1380]
CAP tablet-portrait/11-news-2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=38 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET portrait news scrolled: 5 cards/cells (≥120 px, x ≥ 0); columns by left x: [200, 900]; widths: [680]
CAP tablet-portrait/20-article: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
TABLET portrait article: width 1280 px = 640 dp; left 160 right margin 160 (W 1600); [Групата за народни танци при читалището, ФФ „Врабе]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [Нашите танцьори представиха достойно читалището и ]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [С много настроение, талант и любов към българския ]|
CAP tablet-portrait/21-article-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
TABLET portrait article scrolled: width 1280 px = 640 dp; left 160 right margin 160 (W 1600); [Групата за народни танци при читалището, ФФ „Врабе]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [Нашите танцьори представиха достойно читалището и ]|width 1200 px = 600 dp; left 160 right margin 240 (W 1600); [С много настроение, талант и любов към българския ]|
CAP tablet-portrait/30-catalog: targets=28 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=79 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET portrait catalogue: placeholder [none for /Избери книга вляво|Pick a book on the left/|]; results header [[2446 резултата  ·  данни от InvLib към 04.12.2026] cx=517 (32% of W) bounds=(192, 503, 843, 532)|]
CAP tablet-portrait/31-catalog-book: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=28 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 04.12.2026 · Затворено · отваря в понедел · Искам да прочета
TABLET portrait catalogue after a tap on the first row (@ 880 793): placeholder [none for /Избери книга вляво|Pick a book on the left/|]; want button [[Искам да прочета] cx=531 (33% of W) bounds=(400, 672, 662, 705)|]; texts: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 04.12.2026" text="Затворено · отваря в понеделник в 08:00" text="Искам да прочета" text="Библиографски данни" text="Година" text="2011" text="Език" 
CAP tablet-portrait/32-catalog-after-back: targets=28 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=79 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET portrait after Back: placeholder [none for /Избери книга вляво|Pick a book on the left/|]
CAP tablet-portrait/40-want: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | Наличност към 04.12.2026 · Плъзни книга настрани, за да · Времето на изгрева — том 3 · Димитър Николов · Още действия · налична
TABLET portrait want-to-read: title [[Искам да прочета] cx=278 (17% of W) bounds=(112, 174, 444, 228)|]; cells right of 35% W: 3 cards/cells (≥120 px, x ≥ 560); columns by left x: [660, 960, 1280]; widths: [300]
TABLET portrait want-to-read texts: text="Наличност към 04.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Времето на изгрева — том 3" text="Димитър Николов" content-desc="Още действия" text="налична" text="Гласът на любовта" text="Симеон Василев" content-desc="Още действия" text="налична" text="Времето на любовта" text="Владимир Христов" content-desc="Още действия" text="налична" 
## 6c. Tablet landscape (2560x1600 px, 1280x800 dp)
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
CAP tablet-landscape/01-home: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-landscape/10-news: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape news: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape/11-news-2: targets=23 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=6 | front: app | texts=28 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape news scrolled: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape/20-article: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape article: width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Нашите танцьори представиха достойно читалището и ]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [С много настроение, талант и любов към българския ]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Групата за народни танци при НЧ „Васил Левски – 19]|
CAP tablet-landscape/21-article-2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
TABLET landscape article scrolled: width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Нашите танцьори представиха достойно читалището и ]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [С много настроение, талант и любов към българския ]|width 1102 px = 551 dp; left 1418 right margin 40 (W 2560); [Групата за народни танци при НЧ „Васил Левски – 19]|
CAP tablet-landscape/30-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=51 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET landscape catalogue: placeholder [[Избери книга вляво — тя ще се отвори тук.] cx=1901 (74% of W) bounds=(1545, 840, 2257, 877)|]; results header [[2446 резултата  ·  данни от InvLib към 04.12.2026] cx=791 (30% of W) bounds=(466, 414, 1117, 443)|]
CAP tablet-landscape/31-catalog-book: targets=29 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=77 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET landscape catalogue after a tap on the first row (@ 836 704): placeholder [none for /Избери книга вляво|Pick a book on the left/|]; want button [[Искам да прочета] cx=1909 (74% of W) bounds=(1778, 583, 2040, 616)|]; texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" text="Всичко" text="Заглавие" text="Автор" 
CAP tablet-landscape/32-catalog-after-back: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=51 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
TABLET landscape after Back: placeholder [[Избери книга вляво — тя ще се отвори тук.] cx=1901 (74% of W) bounds=(1545, 840, 2257, 877)|]
CAP tablet-landscape/40-want: targets=28 MISSING=2 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=50 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET landscape want-to-read: title [[Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|[Искам да прочета] cx=1656 (64% of W) bounds=(1490, 85, 1822, 139)|]; cells right of 35% W: 6 cards/cells (≥120 px, x ≥ 896); columns by left x: [1380]; widths: [1180]
TABLET landscape want-to-read texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" 
CAP tablet-landscape/41-want-book: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
TABLET landscape a cover tapped (@ 1027 1071): [Искам да прочета] cx=625 (24% of W) bounds=(494, 1369, 756, 1402)|; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" 
CAP tablet-landscape/42-want-after-back: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
## 6d. Landscape, dark, English: News and the catalogue
CAP tablet-landscape-en-dark/10-news: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Home · Catalogue · My library · News · More · News
TABLET land-en-dark news: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape-en-dark/11-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=6 | front: app | texts=28 ellipsized=0 | Home · Catalogue · My library · News · More · News
TABLET land-en-dark news scrolled: 4 cards/cells (≥120 px, x ≥ 0); columns by left x: [460, 1160, 1860]; widths: [660, 2060]
CAP tablet-landscape-en-dark/30-catalog: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=51 ellipsized=0 | Home · Catalogue · My library · News · More · Search everything
TABLET land-en-dark catalogue: placeholder [[Pick a book on the left — it opens here.] cx=1901 (74% of W) bounds=(1613, 840, 2189, 877)|]; results header [[2446 results  ·  InvLib data as of Dec 4, 2026] cx=737 (28% of W) bounds=(466, 414, 1009, 443)|]
CAP tablet-landscape-en-dark/31-catalog-book: targets=29 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=77 ellipsized=0 | Home · Catalogue · My library · News · More · Search everything
TABLET land-en-dark catalogue after a tap on the first row (@ 836 704): placeholder [none for /Избери книга вляво|Pick a book on the left/|]; want button [[Want to read] cx=1864 (72% of W) bounds=(1778, 583, 1950, 616)|]; texts: text="Home" text="Catalogue" text="My library" text="News" text="More" text="Search everything" content-desc="Scan barcode" text="Everything" text="Title" text="Author" 
CAP tablet-landscape-en-dark/32-catalog-after-back: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=51 ellipsized=0 | Home · Catalogue · My library · News · More · Search everything
TABLET land-en-dark after Back: placeholder [[Pick a book on the left — it opens here.] cx=1901 (74% of W) bounds=(1613, 840, 2189, 877)|]
TABLET: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part
W27C w27t36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W27C w27t36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 1911 мс, последен 1849 мс | Пълно показване: медиана 2277 мс, последно 2308 мс | Насечени кадри по екрани | catalog: 3,2 % от 94 кадъра · най-бавен 545 мс | CPU време на кадъра (
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 1911 мс, последен 1849 мс" text="Пълно показване: медиана 2277 мс, последно 2308 мс" text="Насечени кадри по екрани" text="catalog: 3,2 % от 94 кадъра · най-бавен 545 мс" text="CPU време на кадъра (без видеокартата): средно 346 мс, най-бавен 817 мс" text="my: 2,0 % от 202 кадъра · най-бавен 368 мс" text="CPU време на кадъра (без видеокартата): средно 286 мс, най-бавен 810 мс" text="news: 0,6 % от 161 кадъра · най-бавен 445 мс" text="CPU време 
APP W/E lines (pids ['4216', '5961', '8184', '8918']): 630 in 27 groups
     212  W/Codec2Client: query -- param skipped: index = #.
     153  W/ColorUtils: expected specified color aspects (#:#:#:#)
      58  W/HWUI: Image decoding logging dropped!
      53  E/MediaCodec: Media Quality Service not found.
      53  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      53  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@bc#da#
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void af#.m()(r#-map-id-#d#d#e#a#f#abd#e#c
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#cc#b-#c#-#d#-#ec#-#ebac#f#, generation=#)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object t#.u(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#bb#
       1  W/g.chyavorec.app: Missing inline cache for void ks#.u()
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@f#f#
       1  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at int l#.b()(r#-map-id-#d#d#e#a#f#abd#e#c#d
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@b#ff
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@b#d
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4216', '5961', '8184', '8918']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 14
   skipped-frames events=14 max=73 total=621
== Davey: 29
   davey events=29 max=2107ms median=968ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w27w33

```
part w27w33; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3486 ms
launcher: com.google.android.apps.nexuslauncher
## 2a. Install 1.2.45 (main c71e82e8) as org.chyavorec.app.b next to 1.2.46
BASE:  versionCode=2000500 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## 2b. The main widget of each version pinned from its Settings
PIN main-new dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="2 books to return" text="in 3 days" text="Oct 15" text="Next event" text="Literary evening" text="Octobe
WIDGET 10-main-new: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 10-main-new: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игн
WIDGET 10-main-new: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.ChitalishteWidgetReceiver  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetRecei
PIN main-base dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="2 books to return" text="in 3 days" text="Oct 15" text="Next event" text="Literary evening" text="Octobe
WIDGET 11-both: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 11-both: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игн
WIDGET 11-both: bound ids [id=2 id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.ChitalishteWidgetReceiver  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetRecei
WPAGE: page 1 from the first: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-06 00:32 EET
## 2-tue-0800. Device clock → 120107592026.30 (Europe/Sofia), nudge; the widget lines polled every ~2 s until 080215 (no app UI touched)
device date now: Tue Dec  1 07:59:33 EET 2026
WLINE tue-0800 right after the clock change (Tue 07:59:39): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
nudge org.chyavorec.app (the alarm's own broadcast): Broadcast completed: result=0
nudge org.chyavorec.app.b: Broadcast completed: result=0
WLINE tue-0800 after the nudge (07:59:44): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
ALARM tue-0800-start:  RTC #1: Alarm{8b6f45f type 1 origWhen 1796104791732 whenElapsed 386667 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 07:59:51.732 window=+9s268ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+6s615ms maxWhenElapsed=+15s883ms| RTC #3: Alarm{abc8998 type 1 origWhen 1796104801000 whenElapsed 395935 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 08:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+15s883ms maxWhenElapsed=+2m15s883ms|
WFAST tue-0800 07:59:45: org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST tue-0800 08:00:00: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]  ← CHANGED
ALARM tue-0800-080000:  RTC #23: Alarm{446c6f8 type 1 origWhen 1796133001000 whenElapsed 28595935 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 15:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h49m57s432ms maxWhenElapsed=+7h59m57s432ms| RTC #25: Alarm{184e236 type 1 origWhen 1796133601000 whenElapsed 29195935 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h59m57s432ms maxWhenElapsed=+8h9m57s432ms|
WFAST tue-0800 08:00:11: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:00:36: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:01:00: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:01:25: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:01:50: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:02:15: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WLINE tue-0800 end (08:02:18): org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
## 2-tue-1630. Device clock → 120116292026.35 (Europe/Sofia), none; the widget lines polled every ~2 s until 163215 (no app UI touched)
device date now: Tue Dec  1 16:29:37 EET 2026
WLINE tue-1630 right after the clock change (Tue 16:29:43): org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
ALARM tue-1630-start:  RTC #2: Alarm{cadfab4 type 1 origWhen 1796135390075 whenElapsed 550893 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:29:50.075 window=+10s925ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+5s581ms maxWhenElapsed=+16s506ms| RTC #4: Alarm{c069923 type 1 origWhen 1796135401000 whenElapsed 561818 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+16s506ms maxWhenElapsed=+2m16s506ms|
WFAST tue-1630 16:29:44: org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
WFAST tue-1630 16:30:02: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]  ← CHANGED
ALARM tue-1630-163002:  RTC #23: Alarm{e4b0cbb type 1 origWhen 1796161801000 whenElapsed 26961818 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 23:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h19m56s340ms maxWhenElapsed=+7h29m56s340ms| RTC #26: Alarm{aa2cd31 type 1 origWhen 1796162401000 whenElapsed 27561819 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h29m56s341ms maxWhenElapsed=+7h39m56s341ms|
WFAST tue-1630 16:30:10: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST tue-1630 16:30:34: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST tue-1630 16:30:59: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST tue-1630 16:31:24: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST tue-1630 16:31:48: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST tue-1630 16:32:13: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WLINE tue-1630 end (16:32:16): org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
## 2c. Isolated A/B (run 2): with both versions alive, the system batches the 1.2.45 alarm with the 1.2.46 one. Now only ONE version runs: the other is force-stopped (that cancels its alarms; its widget stays as it was)
WPAGE: page 1 from the first: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
only org.chyavorec.app: alarms of org.chyavorec.app.b after force-stop: 0
## 2-new-only-wed-0800. Device clock → 120207592026.30 (Europe/Sofia), nudge; the widget lines polled every ~2 s until 080215 (no app UI touched)
device date now: Wed Dec  2 07:59:33 EET 2026
WLINE new-only-wed-0800 right after the clock change (Wed 07:59:39): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
nudge org.chyavorec.app (the alarm's own broadcast): Broadcast completed: result=0
WLINE new-only-wed-0800 after the nudge (07:59:44): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
ALARM new-only-wed-0800-start:  RTC #1: Alarm{b7fd395 type 1 origWhen 1796191191881 whenElapsed 734389 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 07:59:51.881 window=+9s119ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+6s570ms maxWhenElapsed=+15s689ms| RTC #5: Alarm{e9ed3e4 type 1 origWhen 1796191201000 whenElapsed 743507 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 08:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+15s688ms maxWhenElapsed=+2m15s688ms|
WFAST new-only-wed-0800 07:59:45: org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST new-only-wed-0800 08:00:00: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]  ← CHANGED
ALARM new-only-wed-0800-080000:  RTC #24: Alarm{8655397 type 1 origWhen 1796219401000 whenElapsed 28943508 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 15:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h49m57s447ms maxWhenElapsed=+7h59m57s447ms| RTC #25: Alarm{d42356d type 1 origWhen 1796220001000 whenElapsed 29543508 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 16:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h59m57s447ms maxWhenElapsed=+8h9m57s447ms|
WFAST new-only-wed-0800 08:00:11: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST new-only-wed-0800 08:00:36: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST new-only-wed-0800 08:01:00: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST new-only-wed-0800 08:01:25: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST new-only-wed-0800 08:01:50: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST new-only-wed-0800 08:02:14: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WLINE new-only-wed-0800 end (08:02:17): org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
## 2-new-only-wed-1630. Device clock → 120216292026.35 (Europe/Sofia), none; the widget lines polled every ~2 s until 163215 (no app UI touched)
device date now: Wed Dec  2 16:29:39 EET 2026
WLINE new-only-wed-1630 right after the clock change (Wed 16:29:45): org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
ALARM new-only-wed-1630-start:  RTC #1: Alarm{b731451 type 1 origWhen 1796221790818 whenElapsed 898391 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 16:29:50.818 window=+10s182ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+4s430ms maxWhenElapsed=+14s612ms| RTC #3: Alarm{dda0124 type 1 origWhen 1796221801000 whenElapsed 908574 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+14s613ms maxWhenElapsed=+2m14s613ms|
WFAST new-only-wed-1630 16:29:46: org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
WFAST new-only-wed-1630 16:30:01: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]  ← CHANGED
ALARM new-only-wed-1630-163001:  RTC #1: Alarm{dda0124 type 1 origWhen 1796221801000 whenElapsed 908574 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=-2s851ms maxWhenElapsed=+1m57s149ms| RTC #23: Alarm{c6d9cca type 1 origWhen 1796248201000 whenElapsed 27308574 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 23:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h19m57s149ms maxWhenElapsed=+7h29m57s149ms|
WFAST new-only-wed-1630 16:30:11: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]
WFAST new-only-wed-1630 16:30:36: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]
WFAST new-only-wed-1630 16:31:01: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]
WFAST new-only-wed-1630 16:31:26: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]
WFAST new-only-wed-1630 16:31:50: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]
WFAST new-only-wed-1630 16:32:00: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]  ← CHANGED
ALARM new-only-wed-1630-163200:  RTC #21: Alarm{c6d9cca type 1 origWhen 1796248201000 whenElapsed 27308574 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 23:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h17m57s483ms maxWhenElapsed=+7h27m57s483ms| RTC #25: Alarm{98b895f type 1 origWhen 1796248801000 whenElapsed 27908574 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h27m57s483ms maxWhenElapsed=+7h37m57s483ms|
WLINE new-only-wed-1630 end (16:32:16): org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WPAGE: page 1 from the first: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
## 2-base-only-thu-0800. Device clock → 120307592026.30 (Europe/Sofia), nudge; the widget lines polled every ~2 s until 080315 (no app UI touched)
device date now: Thu Dec  3 07:59:34 EET 2026
WLINE base-only-thu-0800 right after the clock change (Thu 07:59:40): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
nudge org.chyavorec.app.b: Broadcast completed: result=0
WLINE base-only-thu-0800 after the nudge (07:59:46): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
ALARM base-only-thu-0800-start:  RTC #1: Alarm{ddbcad8 type 1 origWhen 1796277588815 whenElapsed 1094293 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 07:59:48.815 window=+12s185ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+2s36ms maxWhenElapsed=+14s221ms| RTC #4: Alarm{876d0a2 type 1 origWhen 1796277601000 whenElapsed 1106478 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 08:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+14s221ms maxWhenElapsed=+2m14s221ms|
WFAST base-only-thu-0800 07:59:46: org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST base-only-thu-0800 08:00:02: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]  ← CHANGED
ALARM base-only-thu-0800-080002:  RTC #23: Alarm{f1e84c9 type 1 origWhen 1796305801000 whenElapsed 29306478 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 15:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h49m55s864ms maxWhenElapsed=+7h59m55s864ms| RTC #24: Alarm{c7376ef type 1 origWhen 1796306401000 whenElapsed 29906478 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 16:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h59m55s864ms maxWhenElapsed=+8h9m55s864ms|
WFAST base-only-thu-0800 08:00:12: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:00:37: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:01:02: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:01:27: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:01:52: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:02:17: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:02:41: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:03:06: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WLINE base-only-thu-0800 end (08:03:16): org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
## 2-base-only-thu-1630. Device clock → 120316292026.35 (Europe/Sofia), none; the widget lines polled every ~2 s until 163315 (no app UI touched)
device date now: Thu Dec  3 16:29:40 EET 2026
WLINE base-only-thu-1630 right after the clock change (Thu 16:29:46): org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
ALARM base-only-thu-1630-start:  RTC #1: Alarm{75e3124 type 1 origWhen 1796308191246 whenElapsed 1320551 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 16:29:51.246 window=+9s754ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+3s734ms maxWhenElapsed=+13s488ms| RTC #3: Alarm{7475653 type 1 origWhen 1796308201000 whenElapsed 1330304 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+13s487ms maxWhenElapsed=+2m13s487ms|
WFAST base-only-thu-1630 16:29:47: org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
WFAST base-only-thu-1630 16:29:59: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]  ← CHANGED
ALARM base-only-thu-1630-162959:  RTC #21: Alarm{7f9e809 type 1 origWhen 1796334601000 whenElapsed 27730304 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 23:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h19m58s530ms maxWhenElapsed=+7h29m58s530ms| RTC #25: Alarm{6a3ac2f type 1 origWhen 1796335201000 whenElapsed 28330305 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-04 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h29m58s531ms maxWhenElapsed=+7h39m58s531ms|
WFAST base-only-thu-1630 16:30:12: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:30:37: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:31:02: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:31:26: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:31:51: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:32:15: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:32:40: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:33:05: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WLINE base-only-thu-1630 end (16:33:17): org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-03 14:33 UTC
device date now: Sat Dec  5 22:51:51 UTC 2026
WIDGET 70-restored: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 70-restored: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [57 223 1023 809]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игн
WIDGET 70-restored: bound ids [id=2 id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.ChitalishteWidgetReceiver  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetRecei
## Z0. Crashes and ANRs of the whole part
W27C w27w33 (API 33): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W27C w27w33 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 1885 мс, последен 1498 мс | Пълно показване: медиана 2219 мс, последно 2165 мс | Топъл старт · 3 | Първи кадър: медиана 954 мс, последен 954 мс | Пълно показване: медиана 2671 мс
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 1885 мс, последен 1498 мс" text="Пълно показване: медиана 2219 мс, последно 2165 мс" text="Топъл старт · 3" text="Първи кадър: медиана 954 мс, последен 954 мс" text="Пълно показване: медиана 2671 мс, последно 2671 мс" text="Насечени кадри по екрани" text="settings: 15,0 % от 40 кадъра · най-бавен 208 мс" text="CPU време на кадъра (без видеокартата): средно 176 мс, най-бавен 464 мс" text="onboarding: 3,8 % от 53 кадъра · най-бавен 1177 мс" text="CPU време на кадъра
APP W/E lines (pids ['5389', '7831', '17037']): 33 in 9 groups
       6  E/OpenGLRenderer: Unable to match the desired swap behavior.
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
       4  W/Parcel: Expecting binder but got null!
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/Gralloc4: allocator #.x is not supported
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at android.content.res.AssetFileDescriptor a
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ebeefb-#-#c#c-#cd-#f#b#cbb#, generation=#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5389', '7831', '17037']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 15
   skipped-frames events=15 max=68 total=662
== Davey: 29
   davey events=29 max=1596ms median=1014ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w27w36x

```
part w27w36x; APK: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
base APK: 1.2.45 c71e82e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key; versionCode 2000500; update manifest: the real one (releases/latest) size 4760402 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.46 b658440 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000600; update manifest: the real one (releases/latest) size 4823206 bytes
installed:  versionCode=2000600 minSdk=26 targetSdk=37  versionName=1.2.46 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5659 ms
launcher: com.google.android.apps.nexuslauncher
## 2a. Install 1.2.45 (main c71e82e8) as org.chyavorec.app.b next to 1.2.46
BASE:  versionCode=2000500 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## 2b. The main widget of each version pinned from its Settings
PIN main-new dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets widget, 4 wide by 2 high Due dates, the next event and a quick scan" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="
WIDGET 10-main-new: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 10-main-new: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игн
WIDGET 10-main-new: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.ChitalishteWidgetReceiver  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetRecei
PIN main-base dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets widget, 4 wide by 2 high Due dates, the next event and a quick scan" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="
WIDGET 11-both: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET 11-both: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игн
WIDGET 11-both: bound ids [id=2 id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.ChitalishteWidgetReceiver  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetRecei
WPAGE: page 1 from the first: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-06 00:32 EET
## 2-tue-0800. Device clock → 120107592026.30 (Europe/Sofia), nudge; the widget lines polled every ~2 s until 080215 (no app UI touched)
device date now: Tue Dec  1 07:59:33 EET 2026
WLINE tue-0800 right after the clock change (Tue 07:59:39): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
nudge org.chyavorec.app (the alarm's own broadcast): Broadcast completed: result=0
nudge org.chyavorec.app.b: Broadcast completed: result=0
WLINE tue-0800 after the nudge (07:59:44): org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
ALARM tue-0800-start:  RTC #3: Alarm{9a886d9 type 1 origWhen 1796104791749 whenElapsed 448524 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 07:59:51.749 window=+9s251ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+6s305ms maxWhenElapsed=+15s556ms| RTC #6: Alarm{9a33811 type 1 origWhen 1796104801000 whenElapsed 457776 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 08:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+15s557ms maxWhenElapsed=+2m15s557ms|
WFAST tue-0800 07:59:45: org.chyavorec.app=[Затворено · днес 08:00] org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST tue-0800 08:00:01: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Затворено · днес 08:00]  ← CHANGED
ALARM tue-0800-080001:  RTC #19: Alarm{7c4692a type 1 origWhen 1796133001000 whenElapsed 28657776 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 15:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h49m56s530ms maxWhenElapsed=+7h59m56s530ms| RTC #20: Alarm{b427cb8 type 1 origWhen 1796133601000 whenElapsed 29257776 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h59m56s530ms maxWhenElapsed=+8h9m56s530ms|
WFAST tue-0800 08:00:04: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]  ← CHANGED
ALARM tue-0800-080004:  RTC #20: Alarm{7c4692a type 1 origWhen 1796133001000 whenElapsed 28657776 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 15:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h49m53s333ms maxWhenElapsed=+7h59m53s333ms| RTC #21: Alarm{b427cb8 type 1 origWhen 1796133601000 whenElapsed 29257776 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h59m53s333ms maxWhenElapsed=+8h9m53s333ms|
WFAST tue-0800 08:00:13: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:00:38: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:01:03: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:01:28: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WFAST tue-0800 08:01:53: org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
WLINE tue-0800 end (08:02:16): org.chyavorec.app=[Отворено до 16:30] org.chyavorec.app.b=[Отворено до 16:30]
## 2-tue-1630. Device clock → 120116292026.35 (Europe/Sofia), none; the widget lines polled every ~2 s until 163215 (no app UI touched)
device date now: Tue Dec  1 16:29:38 EET 2026
WLINE tue-1630 right after the clock change (Tue 16:29:45): org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
ALARM tue-1630-start:  RTC #1: Alarm{40e1d55 type 1 origWhen 1796135391021 whenElapsed 612372 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:29:51.021 window=+9s979ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+5s193ms maxWhenElapsed=+15s172ms| RTC #4: Alarm{50a50f8 type 1 origWhen 1796135401000 whenElapsed 622352 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+15s173ms maxWhenElapsed=+2m15s173ms|
WFAST tue-1630 16:29:45: org.chyavorec.app=[Затваря в 16:30] org.chyavorec.app.b=[Затваря в 16:30]
WFAST tue-1630 16:30:01: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]  ← CHANGED
ALARM tue-1630-163001:  RTC #1: Alarm{50a50f8 type 1 origWhen 1796135401000 whenElapsed 622352 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=-3s279ms maxWhenElapsed=+1m56s721ms| RTC #21: Alarm{ac6e9e6 type 1 origWhen 1796161801000 whenElapsed 27022351 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 23:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h19m56s720ms maxWhenElapsed=+7h29m56s720ms|
WFAST tue-1630 16:30:12: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]
WFAST tue-1630 16:30:37: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затваря в 16:30]
WFAST tue-1630 16:30:47: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]  ← CHANGED
ALARM tue-1630-163047:  RTC #20: Alarm{ac6e9e6 type 1 origWhen 1796161801000 whenElapsed 27022351 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-01 23:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h19m9s850ms maxWhenElapsed=+7h29m9s850ms| RTC #22: Alarm{1027e99 type 1 origWhen 1796162401000 whenElapsed 27622351 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h29m9s850ms maxWhenElapsed=+7h39m9s850ms|
WFAST tue-1630 16:31:04: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST tue-1630 16:31:29: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST tue-1630 16:31:55: org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
WLINE tue-1630 end (16:32:18): org.chyavorec.app=[Затворено · утре 08:00] org.chyavorec.app.b=[Затворено · утре 08:00]
## 2c. Isolated A/B (run 2): with both versions alive, the system batches the 1.2.45 alarm with the 1.2.46 one. Now only ONE version runs: the other is force-stopped (that cancels its alarms; its widget stays as it was)
WPAGE: page 1 from the first: org.chyavorec.app=[Затворено · утре 08:00]
only org.chyavorec.app: alarms of org.chyavorec.app.b after force-stop: 0
## 2-new-only-wed-0800. Device clock → 120207592026.30 (Europe/Sofia), nudge; the widget lines polled every ~2 s until 080215 (no app UI touched)
device date now: Wed Dec  2 07:59:34 EET 2026
WLINE new-only-wed-0800 right after the clock change (Wed 07:59:40): org.chyavorec.app=[Затворено · днес 08:00]
nudge org.chyavorec.app (the alarm's own broadcast): Broadcast completed: result=0
WLINE new-only-wed-0800 after the nudge (07:59:45): org.chyavorec.app=[Затворено · днес 08:00]
ALARM new-only-wed-0800-start:  RTC #1: Alarm{fcd7b9b type 1 origWhen 1796191192211 whenElapsed 809355 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 07:59:52.211 window=+8s789ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+5s951ms maxWhenElapsed=+14s740ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS| *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST new-only-wed-0800 07:59:46: org.chyavorec.app=[Затворено · днес 08:00]
WFAST new-only-wed-0800 08:00:02: org.chyavorec.app=[Отворено до 16:30]  ← CHANGED
ALARM new-only-wed-0800-080002:  RTC #20: Alarm{8b81e38 type 1 origWhen 1796219401000 whenElapsed 29018143 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 15:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h49m56s218ms maxWhenElapsed=+7h59m56s218ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS| *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST new-only-wed-0800 08:00:12: org.chyavorec.app=[Отворено до 16:30]
WFAST new-only-wed-0800 08:00:38: org.chyavorec.app=[Отворено до 16:30]
WFAST new-only-wed-0800 08:01:03: org.chyavorec.app=[Отворено до 16:30]
WFAST new-only-wed-0800 08:01:28: org.chyavorec.app=[Отворено до 16:30]
WFAST new-only-wed-0800 08:01:54: org.chyavorec.app=[Отворено до 16:30]
WLINE new-only-wed-0800 end (08:02:16): org.chyavorec.app=[Отворено до 16:30]
## 2-new-only-wed-1630. Device clock → 120216292026.35 (Europe/Sofia), none; the widget lines polled every ~2 s until 163215 (no app UI touched)
device date now: Wed Dec  2 16:29:37 EET 2026
WLINE new-only-wed-1630 right after the clock change (Wed 16:29:43): org.chyavorec.app=[Затваря в 16:30]
ALARM new-only-wed-1630-start:  RTC #2: Alarm{39f5b72 type 1 origWhen 1796221790400 whenElapsed 972312 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 16:29:50.400 window=+10s600ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+5s906ms maxWhenElapsed=+16s506ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS| *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST new-only-wed-1630 16:29:44: org.chyavorec.app=[Затваря в 16:30]
WFAST new-only-wed-1630 16:30:00: org.chyavorec.app=[Затворено · утре 08:00]  ← CHANGED
ALARM new-only-wed-1630-163000:  RTC #21: Alarm{9b5f17a type 1 origWhen 1796248201000 whenElapsed 27382912 org.chyavorec.app}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-02 23:50:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h19m57s248ms maxWhenElapsed=+7h29m57s248ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS| *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST new-only-wed-1630 16:30:11: org.chyavorec.app=[Затворено · утре 08:00]
WFAST new-only-wed-1630 16:30:37: org.chyavorec.app=[Затворено · утре 08:00]
WFAST new-only-wed-1630 16:31:02: org.chyavorec.app=[Затворено · утре 08:00]
WFAST new-only-wed-1630 16:31:27: org.chyavorec.app=[Затворено · утре 08:00]
WFAST new-only-wed-1630 16:31:52: org.chyavorec.app=[Затворено · утре 08:00]
WLINE new-only-wed-1630 end (16:32:18): org.chyavorec.app=[Затворено · утре 08:00]
WPAGE: page 0 from the first: org.chyavorec.app.b=[Затворено · утре 08:00]
## 2-base-only-thu-0800. Device clock → 120307592026.30 (Europe/Sofia), nudge; the widget lines polled every ~2 s until 080315 (no app UI touched)
device date now: Thu Dec  3 07:59:33 EET 2026
WLINE base-only-thu-0800 right after the clock change (Thu 07:59:39): org.chyavorec.app.b=[Затворено · днес 08:00]
nudge org.chyavorec.app.b: Broadcast completed: result=0
WLINE base-only-thu-0800 after the nudge (07:59:44): org.chyavorec.app.b=[Затворено · днес 08:00]
ALARM base-only-thu-0800-start:  RTC #3: Alarm{97e408d type 1 origWhen 1796277601000 whenElapsed 1195256 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 08:00:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+15s764ms maxWhenElapsed=+2m15s764ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST base-only-thu-0800 07:59:45: org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST base-only-thu-0800 08:00:10: org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST base-only-thu-0800 08:00:36: org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST base-only-thu-0800 08:01:01: org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST base-only-thu-0800 08:01:26: org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST base-only-thu-0800 08:01:51: org.chyavorec.app.b=[Затворено · днес 08:00]
WFAST base-only-thu-0800 08:02:02: org.chyavorec.app.b=[Отворено до 16:30]  ← CHANGED
ALARM base-only-thu-0800-080202:  RTC #19: Alarm{5d96e47 type 1 origWhen 1796306401000 whenElapsed 29995256 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 16:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h57m56s140ms maxWhenElapsed=+8h7m56s140ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS| *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST base-only-thu-0800 08:02:18: org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:02:43: org.chyavorec.app.b=[Отворено до 16:30]
WFAST base-only-thu-0800 08:03:09: org.chyavorec.app.b=[Отворено до 16:30]
WLINE base-only-thu-0800 end (08:03:17): org.chyavorec.app.b=[Отворено до 16:30]
## 2-base-only-thu-1630. Device clock → 120316292026.35 (Europe/Sofia), none; the widget lines polled every ~2 s until 163315 (no app UI touched)
device date now: Thu Dec  3 16:29:37 EET 2026
WLINE base-only-thu-1630 right after the clock change (Thu 16:29:43): org.chyavorec.app.b=[Затваря в 16:30]
ALARM base-only-thu-1630-start:  RTC #2: Alarm{c2c6b86 type 1 origWhen 1796308201000 whenElapsed 1420209 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-03 16:30:01.000 window=+2m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+16s543ms maxWhenElapsed=+2m16s543ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS| *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST base-only-thu-1630 16:29:44: org.chyavorec.app.b=[Затваря в 16:30]
WFAST base-only-thu-1630 16:30:10: org.chyavorec.app.b=[Затваря в 16:30]
WFAST base-only-thu-1630 16:30:35: org.chyavorec.app.b=[Затваря в 16:30]
WFAST base-only-thu-1630 16:31:01: org.chyavorec.app.b=[Затваря в 16:30]
WFAST base-only-thu-1630 16:31:27: org.chyavorec.app.b=[Затваря в 16:30]
WFAST base-only-thu-1630 16:31:52: org.chyavorec.app.b=[Затваря в 16:30]
WFAST base-only-thu-1630 16:32:00: org.chyavorec.app.b=[Затворено · утре 08:00]  ← CHANGED
ALARM base-only-thu-1630-163200:  RTC #20: Alarm{d09ec18 type 1 origWhen 1796335201000 whenElapsed 28420209 org.chyavorec.app.b}| tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS| type=RTC origWhen=2026-12-04 00:00:01.000 window=+10m0s0ms repeatInterval=0 count=0 flags=0x0| whenElapsed=+7h27m57s80ms maxWhenElapsed=+7h37m57s80ms| type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | type=RTC tag=*alarm*:org.chyavorec.app.widget.OPEN_STATUS | *alarm*:org.chyavorec.app.widget.OPEN_STATUS| *alarm*:org.chyavorec.app.widget.OPEN_STATUS|
WFAST base-only-thu-1630 16:32:19: org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:32:45: org.chyavorec.app.b=[Затворено · утре 08:00]
WFAST base-only-thu-1630 16:33:10: org.chyavorec.app.b=[Затворено · утре 08:00]
WLINE base-only-thu-1630 end (16:33:18): org.chyavorec.app.b=[Затворено · утре 08:00]
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-03 14:33 UTC
device date now: Sat Dec  5 22:52:59 UTC 2026
WIDGET 70-restored: found after 1 page swipe(s) from the first home page; night: Night mode: no
WIDGET 70-restored: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 223 1013 811]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Никулден|6 декември 2026|Игн
WIDGET 70-restored: bound ids [id=2 id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app.b/org.chyavorec.app.widget.ChitalishteWidgetReceiver  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetRecei
## Z0. Crashes and ANRs of the whole part
W27C w27w36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W27C w27w36x app FATAL blocks: 0; ANR of the app: 0
12-05 22:27:04.714   661  2895 E ActivityManager: ANR in com.google.android.as
12-05 22:27:04.714   661  2895 E ActivityManager: PID: 1596
12-05 22:27:04.714   661  2895 E ActivityManager: Reason: No response to onStartJob
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.46 (2000600) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 2801 мс, последен 2801 мс | Пълно показване: медиана 3715 мс, последно 4047 мс | Топъл старт · 2 | Първи кадър: медиана 1144 мс, последен 1688 мс | Насечени кадри по екрани | onb
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни." text="Версия 1.2.46 (2000600)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 2801 мс, последен 2801 мс" text="Пълно показване: медиана 3715 мс, последно 4047 мс" text="Топъл старт · 2" text="Първи кадър: медиана 1144 мс, последен 1688 мс" text="Насечени кадри по екрани" text="onboarding: 3,2 % от 31 кадъра · най-бавен 1978 мс" text="CPU време на кадъра (без видеокартата): средно 1067 мс, най-бавен 3470 мс" text="more: 2,9 % от 34 кадъра · най-бавен 329 мс" text="CPU време на кадъра (без видеокартата): средно 328 мс, най-бавен 632 мс" text=
APP W/E lines (pids ['3881', '5966', '16444']): 320 in 25 groups
      96  W/Codec2Client: query -- param skipped: index = #.
      74  W/ColorUtils: expected specified color aspects (#:#:#:#)
      26  W/HWUI: Image decoding logging dropped!
      25  E/MediaCodec: Media Quality Service not found.
      25  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      25  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       5  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       4  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at cw# lv#.a(java.lang.Object, i#, wt#)(r#-m
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@cb#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#-#b-#-acd#-#aeae#dc#bd, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ab#.run()(r#-map-id-#d#d#e#a#f#abd#e
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object t#.u(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#fd#f#b
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@befe#
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3881', '5966', '16444']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 28
   skipped-frames events=28 max=118 total=1591
== Davey: 60
   davey events=60 max=3524ms median=1237ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

