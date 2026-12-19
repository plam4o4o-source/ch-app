# Check of the 1.2.56 candidate 04919c9b (wave36/integ) against the 1.2.55 candidate 22b505eb (wave35/integ)

Emulator check of the 1.2.56 candidate 04919c9b (wave36/integ: member card stage 2 merged into the new hub — CHM2 QR and
offline pass on the member card screen, the new screen „Проверка на членска карта“, its row in „Моето“ › „Членство“,
privacy text) against the 1.2.55 candidate 22b505eb. Release builds: prodRelease (minified) x86_64, throwaway key,
versionCode 2001600 / 2001500. devDebug builds with `w35-devstamp.py --nosecure` (test only: no FLAG_SECURE, demo reader
„Тихомир Демо Читател“; the reader services are the local demo). pixel_6 1080x2400 at 420 dpi, Bulgarian.
Nothing reaches a server with member data: no member sign-in (the member card screen is only looked at), and the verify
screen gets only two codes far shorter than 16 characters (AB12, abc-123), which the app's own check stops before any
request. No holds, renewals, e-mail or join.

- A + E `w36a_26` / `w36a_36x` — release (guest): the three „Членство“ rows opened with rotation, font 2.0, the deep link
  `chyavorec://app/my/member-verify` (cold, warm); devDebug with the demo reader: light (owner set `shots/owner/phone-light/`
  on API 36), rotation, Нощ (`shots/owner/phone-night/`), font 2.0, the deep link. Owner names: 01-membership-group,
  02-verify-signed-out, 03-verify-wrong-code, 04-member-signin, 05-library-membership.
- B `w36u_36x` — release 1.2.55 → 1.2.56 with guest data (bell, want list, Шевица); devDebug 1.2.55 → 1.2.56 with the demo
  reader signed in and a reading goal (52).
- C `w36c_36x` — cold start TotalTime, 1.2.55 and 1.2.56 alternately in 4 rounds (10 + 10 per build and mode).
- D — `size/apk-delta.txt`.

## Results (run 50548713007; candidate 04919c9b — wave36/integ later moved to 3f2408c7, a baseline-profile journey change only)

| part | result |
|---|---|
| A crash crawl | **PASS** — 0 app FATAL / 0 app ANR in all 4 parts. On API 26 + 36 the three „Членство“ rows open (Моето членство, Членска карта, Проверка на членска карта): release as a guest (with rotation, font 2.0) and devDebug with the demo reader (light, rotation, Нощ). The verify screen signed out shows the title, the intro, one code field and „Вход“ (disabled while empty), and no scan button. Two wrong codes (AB12, abc-123: 4 and 6 of 16 characters) got the app's own message „Кодът е от 16 знака …“ and no „Грешен код“ / offline / unavailable message, so no request was sent. The member card row opens the member sign-in screen (2 fields), which was not submitted. On release the verify and member screens capture black: FLAG_SECURE (personal route), as intended. The deep link: an outside VIEW intent `chyavorec://app/my/member-verify` (cold and warm) lands on Начало. That is by design — `LaunchIntents.linkOf` takes chyavorec:// links only from the app's own shortcuts/notifications — and there were no crashes. Not covered: font 2.0 with the demo reader signed in — the harness did not scroll far enough down the long hub to the group (guest font 2.0 covered). |
| B upgrade 1.2.55 → 1.2.56 | **PASS** — devDebug with the demo reader: still signed in; the goal set on 1.2.55 (52 for 2027) is kept; bell Силивистри SET; palette Шевица kept; the „Членство“ group has the 3 rows. Release with guest data: bell SET, Шевица kept, the 3 rows. 0 crashes. The want list was not checked: the harness's „add to want list“ did not work on the 1.2.55 hub (harness, not app). |
| C cold start | **PASS** — median of 10: installed 1.2.55 2486 → 1.2.56 2198 ms, speed-profile 2102 → 2210 ms; both within the noise. |
| D APK size | 5,312,375 → 5,350,519 B: **+38,144 B (+37.2 KiB, +0.72 %)** — dex +25.6 KB, resources.arsc +12.8 KB. |
| E owner screenshots | `w36a_36x/shots/owner/phone-light/` and `phone-night/` — each: 01-membership-group, 02-verify-signed-out, 03-verify-wrong-code, 04-member-signin, 05-library-membership (demo reader, full size). |

Not reachable without a real sign-in, so not checked: the stage-2 member card (CHM2 QR, offline pass) and the verifier's scan / result screens.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 50548713007 @ 23a558b). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w36a_26 | COMPLETE; part=w36a_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w36a_36x | COMPLETE; part=w36a_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w36c_36x | COMPLETE; part=w36c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w36u_36x | COMPLETE; part=w36u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest)
devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.56 04919c9 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001600, w35-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest)
app-base.apk 5312375 bytes
app-dev-base.apk 31958854 bytes
app-dev-ns.apk 32069954 bytes
app.apk 5350519 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4389101 | 8557564
res | 487520 | 1394878
resources.arsc | 389652 | 389652
assets/dexopt | 23353 | 23353
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5793 | 25780
META-INF | 847 | 1288
TOTAL (entries) | 5318257 | 10443459

### APK size, 1.2.56 against 1.2.55 (same build setup)

group | 1.2.55 (bytes, compressed) | 1.2.56 | delta
---|---|---|---
dex | 4363512 | 4389101 | +25589
res (other) | 487523 | 487520 | -3
resources.arsc | 376860 | 389652 | +12792
assets | 23588 | 23353 | -235
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5792 | 5793 | +1
META-INF | 847 | 847 | +0
APK file | 5312375 | 5350519 | +38144 (+37.2 KiB, +0.72 %)
without lib/x86_64 (the shipped ABIs) | | | +38144 (+37.2 KiB)

## w36a_26

```
part w36a_26; APK: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
base APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
installed:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1885 ms
## A0. Release build (1.2.56), guest: the „Членство“ rows with rotation; font 2.0; the deep link
## M-rel-guest. „Моето“ › „Членство“: the three rows; the verify screen signed out + two wrong codes (local check); the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
GROUP rel-guest: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/rel-guest/01-membership-group: text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Карта" text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="ЧЛЕНСТВО" text="Моето членство
ROT group-rel-guest: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT group-rel-guest: back (0): front app; text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените ; FATAL(any process)=0 of the app=0 ANR=0
ROW library rel-guest → text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text=
SHOT m36/rel-guest/05-library-membership: text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Още не си член?" text="Подай заявление от телефона — членският внос е 2,00 € на година." text="Стани член" content-desc="Назад" t
ROT lib-rel-guest: turned (0 → 1): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Чита
ROT lib-rel-guest: back (0): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за г; FATAL(any process)=0 of the app=0 ANR=0
ROW member card rel-guest → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/rel-guest/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
ROT msign-rel-guest: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-rel-guest: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel-guest signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/rel-guest/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
ROT verify-rel-guest: turned (0 → 1): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text
ROT verify-rel-guest: back (0): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте пол; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel-guest wrong code #1 ('AB12', 4 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри 
SHOT m36/rel-guest/03-verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на 
VERIFY rel-guest wrong code #2 ('abc-123', 6 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="ABC-123" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и циф
M-rel-guest: FATAL(any process)=0 of the app=0 ANR=0
## M-rel-font2. „Моето“ › „Членство“: the three rows; the verify screen signed out; the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 2.0, night no, app locale , rotation 0)
GROUP rel-font2: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/rel-font2/01-membership-group: text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" text="Моето" content-desc="
ROW library rel-font2 → text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text=
SHOT m36/rel-font2/05-library-membership: text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Още не си член?" text="Подай заявление от телефона — членският внос е 2,00 € на година." content-desc="Назад" text="Моето членств
ROW member card rel-font2 → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/rel-font2/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
VERIFY rel-font2 signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/rel-font2/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
M-rel-font2: FATAL(any process)=0 of the app=0 ANR=0
## L-rel. The deep link chyavorec://app/my/member-verify (cold, then warm)
DEEPLINK rel cold → front app; verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пла
SHOT m36/link-rel/verify-deeplink-cold: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пламен, Пламена и Искра" text="Всички имена (9)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за
DEEPLINK rel warm → verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пла
DEEPLINK rel: FATAL(any process)=0 of the app=0 ANR=0
## A1. devDebug 1.2.56 with the demo reader signed in: light (owner set on API 36), rotation, Нощ (owner set on API 36), font 2.0
installed app-dev-ns.apk:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1912 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
LOGIN a: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## M-light. „Моето“ › „Членство“: the three rows; the verify screen signed out + two wrong codes (local check); the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
GROUP light: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/light/01-membership-group: text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката
ROW library light → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" 
SHOT m36/light/05-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="20 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: току-що" content-desc="Назад" 
ROW member card light → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/light/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
VERIFY light signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/light/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
VERIFY light wrong code #1 ('AB12', 4 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри 
SHOT m36/light/03-verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на 
VERIFY light wrong code #2 ('abc-123', 6 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="ABC-123" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и циф
M-light: FATAL(any process)=0 of the app=0 ANR=0
## M-rot. „Моето“ › „Членство“: the three rows; the verify screen signed out; the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
GROUP rot: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/rot/01-membership-group: text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката
ROT group-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT group-rot: back (0): front app; text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" ; FATAL(any process)=0 of the app=0 ANR=0
ROW library rot → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" 
SHOT m36/rot/05-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="20 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: току-що" content-desc="Назад" 
ROT lib-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" 
ROT lib-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" ; FATAL(any process)=0 of the app=0 ANR=0
ROW member card rot → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/rot/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
ROT msign-rot: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-rot: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rot signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/rot/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
ROT verify-rot: turned (0 → 1): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text
ROT verify-rot: back (0): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте пол; FATAL(any process)=0 of the app=0 ANR=0
M-rot: FATAL(any process)=0 of the app=0 ANR=0
THEME (in-app, API 26) → no
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## M-night. „Моето“ › „Членство“: the three rows; the verify screen signed out + two wrong codes (local check); the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
GROUP night: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/night/01-membership-group: text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката
ROW library night → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" 
SHOT m36/night/05-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="20 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: току-що" content-desc="Назад" 
ROW member card night → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/night/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
VERIFY night signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/night/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
VERIFY night wrong code #1 ('AB12', 4 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри 
SHOT m36/night/03-verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на 
VERIFY night wrong code #2 ('abc-123', 6 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="ABC-123" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и циф
M-night: FATAL(any process)=0 of the app=0 ANR=0
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## M-dev-font2. „Моето“ › „Членство“: the three rows; the verify screen signed out; the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 2.0, night no, app locale , rotation 0)
GROUP dev-font2: no „Проверка на членска карта“ row: text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text
ROW library dev-font2 → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" 
SHOT m36/dev-font2/05-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="20 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: преди 1 минута" content-desc="Назад" 
M-dev-font2: FATAL(any process)=0 of the app=0 ANR=0
## L-dev. The deep link chyavorec://app/my/member-verify (cold, then warm)
DEEPLINK dev cold → front app; verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Игнажден" 
SHOT m36/link-dev/verify-deeplink-cold: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пламен, Пламена и Искра" text="Всички имена (9)" content-desc="Изпрати честитка"
DEEPLINK dev warm → verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Игнажден" 
DEEPLINK dev: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w36a_26 (API 26, 1.2.56-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w36a_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 9 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.56 (2001600) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 1245 мс, последен 1249 мс | Пълно показване: медиана 1737 мс, последно 1762 мс | Топъл старт · 8 | Първи кадър: медиана 482 мс, последен 1120 мс | Пълно показване: медиана 915 мс, п
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.56 (2001600)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 1245 мс, последен 1249 мс" text="Пълно показване: медиана 1737 мс, последно 1762 мс" text="Топъл старт · 8" text="Първи кадър: медиана 482 мс, последен 1120 мс" text="Пълно показване: медиана 915 мс, последно 871 мс" text="Насечени кадри по екрани" text="membership: 95,2 % от 62 кадъра · най-бавен 359 мс" text="CPU време на кадъра (без видеокартата): средно 246 мс, най-бавен 550 мс" text="my: 54,9 % от 1003 кадъра · най-бавен 328 мс" text="CPU време на кадъра (без ви
APP W/E lines (pids ['5271', '8237', '10015', '10129', '10721', '11574', '18044', '21399', '21636', '24351', '24466']): 1994 in 163 groups
      48  E/ResourceType: Style contains key with bad entry: #
      46  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      42  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      42  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      37  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      29  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      28  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
      28  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      24  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      23  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      23  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
      21  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
      21  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
      21  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      21  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
      21  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
contact sheets: 10 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5271', '8237', '10015', '10129']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=51 total=269
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w36a_36x

```
part w36a_36x; APK: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
base APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
installed:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5398 ms
## A0. Release build (1.2.56), guest: the „Членство“ rows with rotation; font 2.0; the deep link
## M-rel-guest. „Моето“ › „Членство“: the three rows; the verify screen signed out + two wrong codes (local check); the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
GROUP rel-guest: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/rel-guest/01-membership-group: text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Карта" text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="ЧЛЕНСТВО" text="Моето членство
ROT group-rel-guest: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT group-rel-guest: back (0): front app; text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателск; FATAL(any process)=0 of the app=0 ANR=0
ROW library rel-guest → text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text=
SHOT m36/rel-guest/05-library-membership: text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Още не си член?" text="Подай заявление от телефона — членският внос е 2,00 € на година." text="Стани член" content-desc="Назад" t
ROT lib-rel-guest: turned (0 → 1): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Чита
ROT lib-rel-guest: back (0): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за г; FATAL(any process)=0 of the app=0 ANR=0
ROW member card rel-guest → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/rel-guest/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
ROT msign-rel-guest: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-rel-guest: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel-guest signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/rel-guest/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
ROT verify-rel-guest: turned (0 → 1): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text
ROT verify-rel-guest: back (0): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте пол; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel-guest wrong code #1 ('AB12', 4 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри 
SHOT m36/rel-guest/03-verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на 
VERIFY rel-guest wrong code #2 ('abc-123', 6 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="ABC-123" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и циф
M-rel-guest: FATAL(any process)=0 of the app=0 ANR=0
## M-rel-font2. „Моето“ › „Членство“: the three rows; the verify screen signed out; the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 2.0, night no, app locale [bg-BG], rotation 0)
GROUP rel-font2: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/rel-font2/01-membership-group: text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" text="Моето" content-desc="
ROW library rel-font2 → text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text=
SHOT m36/rel-font2/05-library-membership: text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Още не си член?" text="Подай заявление от телефона — членският внос е 2,00 € на година." content-desc="Назад" text="Моето членств
ROW member card rel-font2 → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/rel-font2/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
VERIFY rel-font2 signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/rel-font2/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
M-rel-font2: FATAL(any process)=0 of the app=0 ANR=0
## L-rel. The deep link chyavorec://app/my/member-verify (cold, then warm)
DEEPLINK rel cold → front app; verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пла
SHOT m36/link-rel/verify-deeplink-cold: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пламен, Пламена и Искра" text="Всички имена (9)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" content-desc="Лента за
DEEPLINK rel warm → verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пла
DEEPLINK rel: FATAL(any process)=0 of the app=0 ANR=0
## A1. devDebug 1.2.56 with the demo reader signed in: light (owner set on API 36), rotation, Нощ (owner set on API 36), font 2.0
installed app-dev-ns.apk:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6131 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN a: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## M-light. „Моето“ › „Членство“: the three rows; the verify screen signed out + two wrong codes (local check); the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
GROUP light: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT owner/phone-light/01-membership-group: text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката
ROW library light → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" 
SHOT owner/phone-light/05-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="20 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: преди 1 минута" content-desc="Назад" 
ROW member card light → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT owner/phone-light/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
VERIFY light signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT owner/phone-light/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
VERIFY light wrong code #1 ('AB12', 4 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри 
SHOT owner/phone-light/03-verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на 
VERIFY light wrong code #2 ('abc-123', 6 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="ABC-123" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и циф
M-light: FATAL(any process)=0 of the app=0 ANR=0
## M-rot. „Моето“ › „Членство“: the three rows; the verify screen signed out; the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
GROUP rot: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/rot/01-membership-group: text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката
ROT group-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT group-rot: back (0): front app; text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г."; FATAL(any process)=0 of the app=0 ANR=0
ROW library rot → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" 
SHOT m36/rot/05-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="20 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: преди 1 минута" content-desc="Назад" 
ROT lib-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" 
ROT lib-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" ; FATAL(any process)=0 of the app=0 ANR=0
ROW member card rot → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT m36/rot/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
ROT msign-rot: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-rot: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rot signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT m36/rot/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
ROT verify-rot: turned (0 → 1): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text
ROT verify-rot: back (0): front app; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте пол; FATAL(any process)=0 of the app=0 ANR=0
M-rot: FATAL(any process)=0 of the app=0 ANR=0
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## M-night. „Моето“ › „Членство“: the three rows; the verify screen signed out + two wrong codes (local check); the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
GROUP night: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT owner/phone-night/01-membership-group: text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката
ROW library night → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" 
SHOT owner/phone-night/05-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="20 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: преди 2 минути" content-desc="Назад" 
ROW member card night → heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" tex
SHOT owner/phone-night/04-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и б
VERIFY night signed out: title SHOWN; code fields 1; intro SHOWN; scan button absent; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят 
SHOT owner/phone-night/02-verify-signed-out: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="Код за проверка" content-desc="Покажи ПИН-а" text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройс
VERIFY night wrong code #1 ('AB12', 4 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри 
SHOT owner/phone-night/03-verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на 
VERIFY night wrong code #2 ('abc-123', 6 of 16): the local format message SHOWN (expected — nothing sent); „Грешен код“ no; offline/unavailable no; text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="ABC-123" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и циф
M-night: FATAL(any process)=0 of the app=0 ANR=0
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## M-dev-font2. „Моето“ › „Членство“: the three rows; the verify screen signed out; the member card sign-in screen; the library membership (1080x2400 px, density 420, font_scale 2.0, night no, app locale [bg-BG], rotation 0)
GROUP dev-font2: no „Проверка на членска карта“ row: text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" 
M-dev-font2: FATAL(any process)=0 of the app=0 ANR=0
## L-dev. The deep link chyavorec://app/my/member-verify (cold, then warm)
DEEPLINK dev cold → front app; verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Игнажден" 
SHOT m36/link-dev/verify-deeplink-cold: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пламен, Пламена и Искра" text="Всички имена (9)" content-desc="Изпрати честитка"
DEEPLINK dev warm → verify screen ABSENT; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Игнажден" 
DEEPLINK dev: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w36a_36x (API 36, 1.2.56-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w36a_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.56 (2001600) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 4887 мс, последен 4506 мс | Пълно показване: медиана 5360 мс, последно 5452 мс | Топъл старт · 8 | Първи кадър: медиана 824 мс, последен 482 мс | Пълно показване: медиана 3719 мс, п
DIAG SCREEN (scrolled): text="Версия 1.2.56 (2001600)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 4887 мс, последен 4506 мс" text="Пълно показване: медиана 5360 мс, последно 5452 мс" text="Топъл старт · 8" text="Първи кадър: медиана 824 мс, последен 482 мс" text="Пълно показване: медиана 3719 мс, последно 3319 мс" text="Насечени кадри по екрани" text="membership: 10,3 % от 39 кадъра · най-бавен 572 мс" text="CPU време на кадъра (без видеокартата): средно 451 мс, най-бавен 854 мс" text="my/member/verify: 2,9 % от 136 кадъра · най-бавен 541 мс" text="CPU време на кадъра (без видеокартата): средно 255 мс, най-бавен 1379 мс" text="my: 1,4 % от 739 кадъра · най-бавен 942 мс" text="CPU време н
APP W/E lines (pids ['3830', '7988', '9766', '9923', '10630', '11264', '17256', '20268', '20537', '22989', '23156']): 3118 in 213 groups
     337  W/Codec2Client: query -- param skipped: index = #.
     244  W/ColorUtils: expected specified color aspects (#:#:#:#)
      95  W/HWUI: Image decoding logging dropped!
      85  E/MediaCodec: Media Quality Service not found.
      85  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      49  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      42  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      42  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      42  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      42  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      36  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      35  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      28  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      28  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      22  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
      22  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
      22  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
      22  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
      22  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
      22  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
      21  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
      21  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
      21  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
      21  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3830', '7988', '9766', '9923']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 44
   skipped-frames events=44 max=230 total=2579
== Davey: 130
   davey events=130 max=4089ms median=862ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w36c_36x

```
part w36c_36x; APK: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
base APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
installed:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.55 22b505e built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375;  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=2259ms median=2711ms max=2885ms  all=[2885, 2711, 2527, 2816, 2259]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=1945ms median=2065ms max=2363ms  all=[2065, 2363, 2233, 1945, 2034]  states=['COLD']
## C-new-1. 1.2.56 04919c9 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519;  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=1947ms median=2181ms max=2357ms  all=[2230, 2357, 2020, 1947, 2181]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=1821ms median=2252ms max=2700ms  all=[2258, 2700, 1980, 2252, 1821]  states=['COLD']
## C-new-2. 1.2.56 04919c9 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519;  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=2024ms median=2215ms max=2385ms  all=[2264, 2385, 2031, 2024, 2215]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=2012ms median=2175ms max=2367ms  all=[2175, 2101, 2244, 2012, 2367]  states=['COLD']
## C-base-2. 1.2.55 22b505e built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375;  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=1851ms median=2431ms max=2808ms  all=[2387, 2445, 1851, 2808, 2431]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=1846ms median=2138ms max=2258ms  all=[2188, 2258, 1846, 2138, 1879]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 10 per build and mode)
START base-installed-all n=10 min=1851ms median=2486ms max=2885ms  all=[2885, 2711, 2527, 2816, 2259, 2387, 2445, 1851, 2808, 2431]  states=['COLD']
START new-installed-all  n=10 min=1947ms median=2198ms max=2385ms  all=[2230, 2357, 2020, 1947, 2181, 2264, 2385, 2031, 2024, 2215]  states=['COLD']
START base-sp-all        n=10 min=1846ms median=2102ms max=2363ms  all=[2065, 2363, 2233, 1945, 2034, 2188, 2258, 1846, 2138, 1879]  states=['COLD']
START new-sp-all         n=10 min=1821ms median=2210ms max=2700ms  all=[2258, 2700, 1980, 2252, 1821, 2175, 2101, 2244, 2012, 2367]  states=['COLD']
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w36c_36x (API 36, 1.2.56): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w36c_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: компилиран | Студен старт · 14 | Първи кадър: медиана 1882 мс, последен 1568 мс | Пълно показване: медиана 2311 мс, последно 1585 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: компилиран" text="Студен старт · 14" text="Първи кадър: медиана 1882 мс, последен 1568 мс" text="Пълно показване: медиана 2311 мс, последно 1585 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['4462', '5394', '6045', '6129', '6204', '6279', '6404', '6490', '6583', '6669', '6746', '6839', '6915', '6988', '7274', '7576', '7707', '7780', '7850', '7922', '7995', '8064', '8158', '8229', '8310', '8399', '8469', '8542', '8773', '9077', '9214', '9288', '9361', '9430', '9501', '9574', '9667', '9739', '9808', '9878', '9952', '10026', '10252', '10547', '10684', '10759', '10831', '10901', '10973', '11057', '11152', '11227', '11297', '11368', '11465', '11534']): 3134 in 44 groups
     952  W/Codec2Client: query -- param skipped: index = #.
     674  W/ColorUtils: expected specified color aspects (#:#:#:#)
     298  W/HWUI: Image decoding logging dropped!
     238  E/MediaCodec: Media Quality Service not found.
     238  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     238  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      56  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      56  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      56  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      56  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      56  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      56  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      56  W/HWUI: Unknown dataspace #
      13  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      10  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@d#bb#
       8  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tj#@c#b#
       7  W/AMessage: failed to deliver message as target handler # is gone.
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@#e#a#
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tj#@d#bb#
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@#ebe#
       4  W/g.chyavorec.app: Missing inline cache for java.lang.Object s#.t(java.lang.Object)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tj#@#e#a#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tj#@#b#bf#
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@#bd#
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void il#.l()(r#-map-id-d#f#dd#b#ff#f#dc#c
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tj#@#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tj#@#ebe#
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4462', '5394', '6045', '6129', '6204', '6279', '6404', '6490', '6583', '6669', '6746', '6839', '6915', '6988', '7274', '7576', '7707', '7780', '7850', '7922', '7995', '8064', '8158', '8229', '8310', '8399', '8469', '8542', '8773', '9077', '9214', '9288', '9361', '9430', '9501', '9574', '9667', '9739', '9808', '9878', '9952', '10026', '10252', '10547', '10684', '10759', '10831', '10901', '10973', '11057', '11152', '11227', '11297', '11368', '11465', '11534']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 56
   skipped-frames events=56 max=95 total=2299
== Davey: 149
   davey events=149 max=1599ms median=892ms
== NativeLink: 56
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w36u_36x

```
part w36u_36x; APK: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
base APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.56 04919c9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5350519 bytes
installed:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## U0. Release 1.2.55 (1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app), guest: a bell, want list ×2, palette Шевица
installed base: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375;  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3418 ms
CAP base/u-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 26 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.55: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## U1. adb install -r of the 1.2.56 release, the first launch, „Моето“ › „Членство“
adb install -r: Success; now:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
WHATS-NEW u-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Игнажден" text="Започват коледните празници. Нека първият гост донесе късмет!" text="Имен ден: Игнат, Огнян, Огняна, Пла
UPGRADE group: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/upgraded/upgraded-group: text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Карта" text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="ЧЛЕНСТВО" text="Моето членство
UPGRADE bell Силивистри: SET (expected SET)
UPGRADE want list: text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Карта" text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
UPGRADE (release): FATAL(any process)=0 of the app=0 ANR=0
## D1. devDebug 1.2.55: the demo reader signed in (remember me), a bell, want list ×2, palette Шевица, a reading goal (52)
installed app-dev-base.apk:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3261 ms
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
CAP dev-base/d-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 26 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.55: current (under „Палитра“) [Шевица]; selected option ['Шевица']
D1 goal: text="Цел за 2027" text="52 книги" text="Започва на 1 януари — напредъкът ще е тук." text="1 от 5 раздела" 
SHOT m36/dev-base/hub-1.2.55: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
## D2. adb install -r of the 1.2.56 devDebug: the first launch, „Моето“ (still signed in? the goal, the bell, the want list, the palette kept?)
adb install -r: Success; now:  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56-dev 
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Игнажден" text="Започват коледните празници. Нека първият гост доне
SHOT m36/dev-upgraded/upgraded-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
D2 Моето: still SIGNED IN
SHOT m36/dev-upgraded/upgraded-goal: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" content-desc="Промени целта" text="52 книги" text="Започ
D2 goal: text="Цел за 2027" text="52 книги" text="Започва на 1 януари — напредъкът ще е тук." text="1 от 5 раздела" 
D2 group: text="Моето членство" text="Библиотеката · статус и валидност" text="Членска карта" text="Читалището · вход с членски номер и ПИН" text="Проверка на членска карта" text="За служители — вход с код" 
SHOT m36/dev-upgraded/upgraded-group: text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 20 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" content-desc="Изгубеният дома" text="ЧЛЕНСТВО" text="Моето членство" text="Библиотеката
D3 bell Силивистри: SET (expected SET)
WARN: 'Want to read' tile not found in My
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w36u_36x (API 36, 1.2.56-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w36u_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 2 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.56 (2001600) | Профил: чака | Първи старт след обновяването | Първи кадър 2578 мс, пълно показване 3104 мс | Топъл старт · 2 | Първи кадър: медиана 379 мс, последен 448 мс | Насечени кадри по екрани | home: 0,0 % от 207 кадъра · най-бавен 1114 мс | CP
DIAG SCREEN (scrolled): text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 2578 мс, пълно показване 3104 мс" text="Топъл старт · 2" text="Първи кадър: медиана 379 мс, последен 448 мс" text="Насечени кадри по екрани" text="home: 0,0 % от 207 кадъра · най-бавен 1114 мс" text="CPU време на кадъра (без видеокартата): средно 311 мс, най-бавен 1512 мс" text="my: 0,0 % от 176 кадъра · най-бавен 270 мс" text="CPU време на кадъра (без видеокартата): средно 262 мс, най-бавен 550 мс" text="news: 0,0 % от 97 кадъра · най-бавен 226 мс" text="CPU време на кадъра (без видеокартата): средно 260 мс, най-бавен 528 мс" text="more: 0,0 % от 30 кадъра · най-бавен 201 мс" text="CPU време на кадъра (без видеокарта
APP W/E lines (pids ['4348', '6515', '7925', '10225']): 543 in 119 groups
      96  W/Codec2Client: query -- param skipped: index = #.
      68  W/ColorUtils: expected specified color aspects (#:#:#:#)
      30  W/HWUI: Image decoding logging dropped!
      24  E/MediaCodec: Media Quality Service not found.
      24  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      12  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      12  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       4  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4348', '6515']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=45 total=189
== Davey: 14
   davey events=14 max=1566ms median=838ms
== NativeLink: 2
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

