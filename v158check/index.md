# Check of the 1.2.58 candidate ac060b9a (wave38/integ) against release 1.2.57 (main e83829d4)

Emulator check of the 1.2.58 candidate ac060b9a (wave38/integ: card + hub + widget) against release 1.2.57 (main
e83829d4f). Release builds: prodRelease (minified) x86_64, throwaway key, versionCode 2001800 / 2001700. devDebug
(org.chyavorec.app.dev, local demo reader „Тихомир Демо Читател“) with `w38-devstamp.py` (test only: no FLAG_SECURE);
devstamp (1.2.58) and devbase (1.2.57) also `--member`: every request of the member-card client is answered inside the
app by a test interceptor (demo member „Тихомир Демо Член“, № 1, organization code „yavorec“, demo dues; flags
w37-unpaid / w38-nodues) — nothing reaches the bridge; its sign-in screen says „ТЕСТОВО ДЕМО“ and the harness types the
dummy 1 / 000000 only there. The verify screen gets only „AB12“. No holds, renewals, e-mail or join submissions.

- `w38l_36x` — release guest (doors, staff row → verify) with rotation, then the light flow (owner `shots/owner/phone-light/`):
  guest doors → demo reader (validity label, „Как се подновява“, hint, Home quick actions, staff row) → + demo member
  (wallet, corners of the front card, „Докосни за QR кода“, mini card library / member, card screen with the centre's name)
  → member only → guest. `w38n_36x` — the same in Нощ + font 2.0; `w38a_26` — API 26 with rotation + font 2.0;
  `w38t_36x` — tablet 1600x2560 portrait with rotation (owner `tablet`).
- `w38m_36x` — the member card: first sign-in (history must not strike), years, sheen with two tilts (emulator sensors),
  flight Моето ↔ card (recordings), leaving on the QR side, opening from Home / shortcut / tile, unpaid → paid stamp
  strike once, dues unknown (owner `member-card`).
- `w38p_36x` — flick-as-tap at the top of Моето 1.2.57 vs 1.2.58 (18 fast flicks each), press plates, sliding pill,
  animations off, mini card.
- `w38w_36x` / `w38w_26` — widget „Моята карта“ from Settings: guest, library, both, member only, signed out; taps;
  small 2×1 / large 4×2; light / dark (owner `widget-36`, `widget-26`).
- `w38u_36x` — upgrades 1.2.57 → 1.2.58 (release guest; devDebug with the demo reader + demo member and a goal).
- `w38c_36x` — cold start (4 rounds), opening Моето (6 per build), scrolling Моето past the cards (frames).

## Results (runs 51027647191, 51033680701, 51039297159, 51041210841, 51053715046, 51057829151, 51062291142)

Candidate ac060b9a builds (release + all dev builds). The re-runs were harness fixes only. Member states come from the
demo member answered inside the dev build (TestMemberDemo); nothing reached a bridge; the verify screen got only „AB12“.

| part | result |
|---|---|
| A crash crawl (API 26 + 36, light, Нощ, font 2.0, rotation, tablet) | **PASS** — 0 app FATAL / 0 app ANR in every part. All four states of „Моето“; tablet now signs in, finds the reader „Изход“ and reaches member only. |
| 1 Моето as a member | **PASS** — no big QR button, no „Членски внос“ / „Членска карта“ rows; one dues line: „Вносът за 2026 е платен“ / „Вносът за 2026 — до 31.12.2026“ (unpaid); „Докосни за QR кода“ under the card / the switch opens the card. With dues 404 the line stays „платен“ (from the card — by design). |
| 2 library validity | **PASS** — „Изтича след 9 дни · Валидна до 31.12.2026 · Как се подновява“; the row opens the library membership screen with the renew note (nothing sent). |
| 3 member card | **PASS** — 7 years („Член от 2019 г. · 7 години“); the sheen changes with the emulator tilt (mean diff 10.3 between two tilts); first sign-in: history stamps still; flight Моето ↔ card recorded (≈1.8 s of motion); back from the QR side returns to Моето, the card reopens on its face; Home / shortcut / tile open the card. |
| 4 paid stamp | **PASS** — the card first shows the cached „Неплатен“, then 2026 is stamped once when the paid dues arrive (recording `sheets/an-stamp-paid-*`); the next visit: no stamp motion. |
| 5 press plates / pill | **PASS** — the plate morphs during a long press, the pill slides; with animator scale 0 both settle at once, switch / card / QR work. |
| 6 mini card | **PASS** — library front: appears after the cards scroll away, gone at the top, a tap opens the barcode, 0 of 5 fast flicks on it opened anything (phone, Нощ, API 26, tablet). Member front: the hub fits the screen → no mini card (intended). Flick-as-tap at the top: **unconfirmed, same rate in 1.2.57** (4/18 vs 4/18 in one run, 0/18 vs 0/18 in another; every hit was an empty UI dump, no card screen seen). |
| 7 widget „Моята карта“ | **PASS** (run 51062291142, reader sign-in asserted) — guest invitation → Моето; library only: „Читателска карта · Срокът изтече на 19 декември · преди 3 дни“ → barcode; both: „Баркод · Просрочено · 3 дни“ + „QR код · Членска карта“, each opens its card; 2×1 and 4×2, light and dark; „Искай отключване“ on → „Сроковете са скрити“; reader „Изход“ → the member card alone. The Settings pin placed it on home page 1. API 26: added, guest and member states and sizes seen (the reader login of that run failed — harness). |
| 8 centre name | **PASS** — the card shows „НЧ „Васил Левски – 1922““ (1.2.57: „yavorec“). |
| 9 wallet corners | **PASS** — just outside the rounded bottom corners of the front card only the page colour (phone light / Нощ / API 26 / tablet, both fronts, member only). |
| B upgrade 1.2.57 → 1.2.58 | **PASS** — devDebug with the demo reader + demo member: both still signed in, wallet, card opens, goal „Цел за 2027 · 52 книги“, bell SET, Шевица kept; release guest: doors, bell, Шевица. |
| C start / Моето | cold start median of 10 (this runner was slower than for v157): installed 4659 → 3746 ms (1.2.57 had warm-up outliers), speed-profile 3735 → 3748 ms; opening Моето median of 6: 9343 → 8720 ms; scrolling past the cards (3 runs, software GPU, every frame janky in both): p50 550 / 600 / 600 → 850 / 550 / 850 ms. |
| D APK size | 5,399,827 → 5,457,076 B: **+57,249 B (+55.9 KiB, +1.06 %)**. |

Problem (minor, visual): the widget at 4×2 breaks the date inside the number: „Срокът изтече на 1 / 9 декември“
(`w38v_36x/shots/owner/widget-verified/v4-both-4x2*.jpg`).

## Runs and parts

debug/w30-check (runs in runs.txt, latest 51062291142 @ 4446a4c). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w38a_26 | COMPLETE; part=w38a_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w38c_36x | COMPLETE; part=w38c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38l_36x | COMPLETE; part=w38l_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38m_36x | COMPLETE; part=w38m_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38n_36x | COMPLETE; part=w38n_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38p_36x | COMPLETE; part=w38p_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38t_36x | COMPLETE; part=w38t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38u_36x | COMPLETE; part=w38u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38v_36x | COMPLETE; part=w38v_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w38w_26 | COMPLETE; part=w38w_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w38w_36x | COMPLETE; part=w38w_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest)
devDebug 1.2.57 e83829d (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001700, w38-devstamp.py --member (no FLAG_SECURE, demo reader Тихомир, member demo answered inside the app, sign-in marker ТЕСТОВО ДЕМО))
devDebug 1.2.58 ac060b9 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001800, w38-devstamp.py (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.58 ac060b9 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001800, w38-devstamp.py --member (no FLAG_SECURE, demo reader Тихомир, member demo answered inside the app, sign-in marker ТЕСТОВО ДЕМО))
1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest)
app-base.apk 5399827 bytes
app-dev-base.apk 32245794 bytes
app-dev-ns.apk 32385883 bytes
app-devstamp.apk 32385907 bytes
app.apk 5457076 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4461955 | 8699868
res | 498338 | 1420326
resources.arsc | 409772 | 409772
assets/dexopt | 23587 | 23587
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5929 | 26796
META-INF | 845 | 1288
TOTAL (entries) | 5422417 | 10632581

### APK size, 1.2.58 against 1.2.57 (same build setup)

group | 1.2.57 (bytes, compressed) | 1.2.58 | delta
---|---|---|---
dex | 4427484 | 4461955 | +34471
res (other) | 488556 | 498338 | +9782
resources.arsc | 398940 | 409772 | +10832
assets | 23709 | 23587 | -122
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5850 | 5929 | +79
META-INF | 846 | 845 | -1
APK file | 5399827 | 5457076 | +57249 (+55.9 KiB, +1.06 %)
without lib/x86_64 (the shipped ABIs) | | | +57249 (+55.9 KiB)

## w38a_26

```
part w38a_26; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1826 ms
## R0. Release 1.2.57 (1.2.58), guest: the doors (member sign-in screen, join form), the staff row → verify
## G-rel. Guest „Моето“: the three doors and where they lead
STATE guest rel: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/rel/01-guest-doors: text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text="Членската карта с QR код и членският внос" text="Ис
ROT doors-rel: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT doors-rel: back (0): front app; text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с и; FATAL(any process)=0 of the app=0 ANR=0
DOOR member rel → heading [text="Електронна членска карта"]; fields 2
SHOT m37/rel/12-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет." content-desc="На
ROT msign-rel: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-rel: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
DOOR join rel → text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ (the form is NOT submitted)
SHOT m37/rel/13-join-form: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" tex
ROT join-rel: turned (0 → 1): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €"
ROT join-rel: back (0): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се ; FATAL(any process)=0 of the app=0 ANR=0
DOOR library rel: button [text="Вход" text="Добави читателска карта" ]
G-rel: FATAL(any process)=0 of the app=0 ANR=0
## S-rel. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF rel: group ABSENT; row [text="Вход с код от администратора"]
SHOT m37/rel/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
ROT staff-rel: turned (0 → 1): front app; text="Изтриване на профила и данните" text="Искане за изтриване на читателския профил и свързаните с него данни (chyavorec.org)" text="Условия за изпо
ROT staff-rel: back (0): front app; text="По мобилни данни — само вече заредените корици, без нови заявки" text="Изчисти временните данни" text="Новините, с; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel: title SHOWN; code field 1; scan button absent
VERIFY rel wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/rel/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-rel: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-rot. devDebug 1.2.58: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2014 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## G-rot. Guest „Моето“: the three doors and where they lead
STATE guest rot: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/rot/01-guest-doors: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text
ROT doors-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT doors-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и уд; FATAL(any process)=0 of the app=0 ANR=0
DOOR member rot → heading [text="Електронна членска карта"]; fields 2
SHOT m37/rot/12-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет." content-desc="На
ROT msign-rot: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-rot: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
DOOR join rot → text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ (the form is NOT submitted)
SHOT m37/rot/13-join-form: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" tex
ROT join-rot: turned (0 → 1): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €"
ROT join-rot: back (0): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се ; FATAL(any process)=0 of the app=0 ANR=0
DOOR library rot: button [text="Вход" text="Добави читателска карта" ]
G-rot: FATAL(any process)=0 of the app=0 ANR=0
LOGIN r-rot: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
STATE reader rot: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT m37/rot/02-reader-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" text="ДНЕС" te
ROT reader-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT reader-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом; FATAL(any process)=0 of the app=0 ANR=0
VALIDITY rot: [text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" ]; content-desc [content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява"]
SHOT m37/rot/02b-reader-validity: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" text="ДНЕС" te
RENEW rot → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" ; renew note SHOWN (the „ask the library“ e-mail is NOT sent)
SHOT m37/rot/03-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: току-що" text="Читателската карта се подновява в библиотеката. Попитай какво е нужно
ROT libm-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" 
ROT libm-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" ; FATAL(any process)=0 of the app=0 ANR=0
HINT rot: [text="Член си и на читалището? Добави членската си карта" ]
SHOT m37/rot/17-reader-hint: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 22 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" 
HOME QA rot (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT m37/rot/15-home-reader: content-desc="Последни новини" text="СЪСТАВИ" text=" · 14 ноември 2026 г." text="20 години - Празник на райската ябълка в с. Хрищени" text="Моите книги" text="Читателска карта" text="Искам да прочета" text="Контакти" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
## S-rot. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF rot: group ABSENT; row [text="Вход с код от администратора"]
SHOT m37/rot/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
ROT staff-rot: turned (0 → 1): front app; text="Изтриване на профила и данните" text="Искане за изтриване на читателския профил и свързаните с него данни (chyavorec.org)" text="Условия за изпо
ROT staff-rot: back (0): front app; text="Изчисти временните данни" text="Новините, събитията, каталогът, кориците и снимките, запазени за четене без интерн; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rot: title SHOWN; code field 1; scan button absent
VERIFY rot wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/rot/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-rot: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-rot. adb install -r of the devstamp build (the member demo) over it — the reader stays
installed app-devstamp.apk (keep):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
## M-rot. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT rot: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN rot: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
## W-rot. The wallet: switch, „Докосни за QR кода“, the corners of the front card
STATE both rot: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
WALLET rot front: library
SHOT m37/rot/04-wallet-library-front: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text
ROT wallet-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT wallet-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом; FATAL(any process)=0 of the app=0 ANR=0
CORNERS rot-library-front (front card 42 410 1038 858): left: corner (243, 240, 235) page (250, 247, 242) face (42, 21, 15) → page (clean); right: corner (243, 240, 235) page (250, 247, 242) face (104, 31, 41) → page (clean)
WALLET rot after „Читалище“: centre
SHOT m37/rot/05-wallet-centre-front: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Извес
CORNERS rot-centre-front (front card 42 410 1038 1038): left: corner (250, 247, 242) page (250, 247, 242) face (18, 55, 37) → page (clean); right: corner (250, 247, 242) page (250, 247, 242) face (42, 96, 68) → page (clean)
WALLET rot after „Библиотека“: library
TAP-FOR-QR rot: „Докосни за QR кода“ not found
W-rot: FATAL(any process)=0 of the app=0 ANR=0
MINI library rot after scrolling down: label [179 269 522 303]; numbers on screen no
SHOT m37/rot/07-mini-card-library: text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазов" tex
MINI library rot tap → opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
MINI library rot: fast flicks starting on the mini card that opened a screen: 0 of 5 (expected 0 — they must scroll)
MINI library rot back at the top: label [227 463 570 497]; numbers yes (the big cards are back → the mini card is gone)
MINI member rot after scrolling down: label []; numbers on screen yes
MINI member rot back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## C-rot. Home quick actions; the member card screen
HOME QA rot (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT m37/rot/16-home-member: content-desc="Последни новини" text="СЪСТАВИ" text=" · 14 ноември 2026 г." text="20 години - Празник на райската ябълка в с. Хрищени" text="Моите книги" text="Читателска карта" text="Членска карта" text="Искам да прочета" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
CARD rot: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 ф
CARD rot org: [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="21–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name); years [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Нова година" ]
SHOT m37/rot/09-member-card-face: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: 
ROT mcard-rot: turned (0 → 1): front app; content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" c
ROT mcard-rot: back (0): front app; content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. ·; FATAL(any process)=0 of the app=0 ANR=0
CARD rot QR side: SHOWN
SHOT m37/rot/10-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €. 20
ROT mqr-rot: turned (0 → 1): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." content-desc="Назад" text="Членска кар
ROT mqr-rot: back (0): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Ко; FATAL(any process)=0 of the app=0 ANR=0
C-rot: FATAL(any process)=0 of the app=0 ANR=0
## F-rot. font_scale 2.0: the wallet and the member card
STATE font 2.0: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
CARD font 2.0: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да 
## MO-rot. Reader signed out (diary kept) → member only
SIGNOUT mo-rot dialog: text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT mo-rot confirmed: reader name gone
STATE member only rot: doors 0; library line []; hint [text="Четеш и в библиотеката? Влез с читателската си карта"]; wallet switch none (no switch); reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR SHOWN; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line [text="Вносът за 2026 е платен" ]
SHOT m37/rot/06-member-only-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="Четеш
ROT monly-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT monly-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо; FATAL(any process)=0 of the app=0 ANR=0
CORNERS rot-member-only (front card 42 352 1038 980): left: corner (250, 247, 242) page (250, 247, 242) face (19, 55, 37) → page (clean); right: corner (250, 247, 242) page (250, 247, 242) face (42, 96, 69) → page (clean)
TAP-FOR-QR rot → member card screen; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name)
MINI member rot after scrolling down: label []; numbers on screen yes
MINI member rot back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## MX-rot. Member sign-out → guest
STATE after the member sign-out rot: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
FLOW-rot: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38a_26 (API 26, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38a_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 1208 мс, последен 1208 мс | Пълно показване: медиана 1208 мс, последно 1208 мс | Топъл старт · 3 | Първи кадър: медиана 123 мс, последен 156 мс | Насечени кадри по екрани | settings
DIAG SCREEN (scrolled): text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 1208 мс, последен 1208 мс" text="Пълно показване: медиана 1208 мс, последно 1208 мс" text="Топъл старт · 3" text="Първи кадър: медиана 123 мс, последен 156 мс" text="Насечени кадри по екрани" text="settings: 63,8 % от 301 кадъра · най-бавен 216 мс" text="CPU време на кадъра (без видеокартата): средно 147 мс, най-бавен 394 мс" text="more: 61,9 % от 63 кадъра · най-бавен 246 мс" text="CPU време на кадъра (без видеокартата): средно 199 мс, най-бавен 454 мс" text="my: 55,6 % от 385 кадъра · най-бавен 348 мс" text="CPU време на кадъра (без видеокартата): средно 211 мс, най-бавен 455 мс" text="home: 28,0 % от 200 кадъра · най-б
APP W/E lines (pids ['5072', '8066', '8912', '12836', '15839', '16372']): 1169 in 159 groups
      45  E/ResourceType: Style contains key with bad entry: #
      27  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      26  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      21  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      17  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      13  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
      13  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
      13  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      13  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
      13  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
      13  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
      13  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
      13  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
      13  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
      13  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
      13  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
      13  W/BasicSecureTextField: 	at com.android.internal.os.Zygote$MethodAndArgsCaller.run(Zygote.java:#)
      13  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      13  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5072']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=35 total=68
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38c_36x

```
part w38c_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.57 e83829d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827;  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=4927ms median=7579ms max=8064ms  all=[6009, 8001, 8064, 7579, 4927]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=2999ms median=3983ms max=4578ms  all=[4578, 4123, 2999, 3514, 3983]  states=['COLD']
## C-new-1. 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076;  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=3046ms median=3668ms max=4473ms  all=[4473, 3668, 3167, 3046, 4125]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=3505ms median=3842ms max=3982ms  all=[3654, 3505, 3982, 3842, 3896]  states=['COLD']
## C-new-2. 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076;  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=3323ms median=3823ms max=4332ms  all=[4250, 3323, 3823, 4332, 3468]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=3365ms median=3604ms max=4172ms  all=[4172, 3604, 3365, 3871, 3481]  states=['COLD']
## C-base-2. 1.2.57 e83829d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827;  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=3376ms median=3736ms max=4391ms  all=[3376, 3736, 3849, 4391, 3390]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=3243ms median=3722ms max=3829ms  all=[3829, 3425, 3748, 3722, 3243]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 10 per build and mode)
START base-installed-all n=10 min=3376ms median=4659ms max=8064ms  all=[6009, 8001, 8064, 7579, 4927, 3376, 3736, 3849, 4391, 3390]  states=['COLD']
START new-installed-all  n=10 min=3046ms median=3746ms max=4473ms  all=[4473, 3668, 3167, 3046, 4125, 4250, 3323, 3823, 4332, 3468]  states=['COLD']
START base-sp-all        n=10 min=2999ms median=3735ms max=4578ms  all=[4578, 4123, 2999, 3514, 3983, 3829, 3425, 3748, 3722, 3243]  states=['COLD']
START new-sp-all         n=10 min=3365ms median=3748ms max=4172ms  all=[3654, 3505, 3982, 3842, 3896, 4172, 3604, 3365, 3871, 3481]  states=['COLD']
## C-my-base. devDebug 1.2.57 e83829d (org.chyavorec.app.dev, demo sign-in: opening „Моето“ (tap → the reader's name in a dump; gfxinfo of the opening)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6712 ms
LOGIN my-base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
MYOPEN base #1: name in a dump after 12054 ms; frames 27, janky 27 (100.00%), p50 500ms, p90 1550ms, p95 2500ms, p99 4950ms, slow UI thread 21
MYOPEN base #2: name in a dump after 9561 ms; frames 23, janky 23 (100.00%), p50 500ms, p90 1800ms, p95 2950ms, p99 4100ms, slow UI thread 14
MYOPEN base #3: name in a dump after 7507 ms; frames 21, janky 21 (100.00%), p50 800ms, p90 1500ms, p95 1800ms, p99 2950ms, slow UI thread 17
C-my-base: waiting 200 s (the loans cache older than 3 min)
MYOPEN base #4 (cache > 3 min): name in a dump after 8074 ms; frames 26, janky 26 (100.00%), p50 400ms, p90 1850ms, p95 2350ms, p99 2800ms, slow UI thread 18
MYOPEN base #5 (cache > 3 min): name in a dump after 9126 ms; frames 21, janky 21 (100.00%), p50 400ms, p90 1550ms, p95 1900ms, p99 2850ms, slow UI thread 14
MYOPEN base #6 (cache > 3 min): name in a dump after 10053 ms; frames 25, janky 25 (100.00%), p50 550ms, p90 1900ms, p95 3300ms, p99 4550ms, slow UI thread 16
## C-my-new. devDebug 1.2.58 ac060b9 (org.chyavorec.app.dev, demo sign-in: opening „Моето“ (tap → the reader's name in a dump; gfxinfo of the opening)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5744 ms
LOGIN my-new: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
MYOPEN new #1: name in a dump after 10012 ms; frames 20, janky 20 (100.00%), p50 1100ms, p90 2350ms, p95 2600ms, p99 2600ms, slow UI thread 14
MYOPEN new #2: name in a dump after 7778 ms; frames 24, janky 24 (100.00%), p50 400ms, p90 2350ms, p95 2400ms, p99 4150ms, slow UI thread 18
MYOPEN new #3: name in a dump after 8938 ms; frames 21, janky 21 (100.00%), p50 450ms, p90 1700ms, p95 1750ms, p99 3100ms, slow UI thread 15
C-my-new: waiting 200 s (the loans cache older than 3 min)
MYOPEN new #4 (cache > 3 min): name in a dump after 7499 ms; frames 21, janky 21 (100.00%), p50 500ms, p90 1050ms, p95 1200ms, p99 2550ms, slow UI thread 14
MYOPEN new #5 (cache > 3 min): name in a dump after 8501 ms; frames 25, janky 25 (100.00%), p50 450ms, p90 1250ms, p95 2450ms, p99 2600ms, slow UI thread 16
MYOPEN new #6 (cache > 3 min): name in a dump after 9449 ms; frames 27, janky 27 (100.00%), p50 400ms, p90 1400ms, p95 1850ms, p99 2000ms, slow UI thread 19
## C-scroll-base. Scrolling „Моето“ past the cards (the mini card) — frames
installed app-dev-base.apk (fresh):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5811 ms
LOGIN s-base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
(hub38: not on the tab root — back: )
SCROLL base #1: frames 18, janky 18 (100.00%), p50 550ms, p90 950ms, p95 1300ms, p99 1300ms, slow UI thread 11
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом)
SCROLL base #2: frames 21, janky 21 (100.00%), p50 600ms, p90 1050ms, p95 1100ms, p99 1150ms, slow UI thread 12
(hub38: not on the tab root — back: )
SCROLL base #3: frames 22, janky 22 (100.00%), p50 600ms, p90 950ms, p95 1050ms, p99 1050ms, slow UI thread 13
## C-scroll-new. Scrolling „Моето“ past the cards (the mini card) — frames
installed app-dev-ns.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6519 ms
LOGIN s-new: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
SCROLL new #1: frames 21, janky 21 (100.00%), p50 850ms, p90 1550ms, p95 1700ms, p99 2650ms, slow UI thread 15
SCROLL new #2: frames 19, janky 19 (100.00%), p50 550ms, p90 950ms, p95 1050ms, p99 1050ms, slow UI thread 12
SCROLL new #3: frames 23, janky 23 (100.00%), p50 850ms, p90 1100ms, p95 1150ms, p99 1150ms, slow UI thread 14
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38c_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38c_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: settings item =Диагностика|=Diagnostics not found
APP W/E lines (pids ['4107', '5292', '5626', '5771', '5937', '6271', '6517', '6613', '6779', '6877', '6993', '7074', '7143', '7244', '7532', '7837', '7979', '8064', '8140', '8212', '8283', '8356', '8459', '8535', '8626', '8701', '8775', '8853', '9094', '9380', '9511', '9591', '9671', '9744', '9817', '9887', '9979', '10054', '10127', '10201', '10271', '10343', '10579', '10877', '11009', '11079', '11154', '11247', '11317', '11387', '11480', '11552', '11623', '11692', '11764', '11833', '12041', '12830', '13188', '13459', '13744', '14017', '14273', '14684', '15423', '15697', '15938', '16239', '16489', '16715', '17070', '18587']): 5465 in 218 groups
    1369  W/Codec2Client: query -- param skipped: index = #.
    1015  W/ColorUtils: expected specified color aspects (#:#:#:#)
     407  W/HWUI: Image decoding logging dropped!
     347  E/MediaCodec: Media Quality Service not found.
     347  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     259  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      89  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      89  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      88  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      72  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      72  W/HWUI: Unknown dataspace #
      56  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      56  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      56  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      27  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      24  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      23  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      16  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      16  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4107', '5292', '5626', '5771', '5937', '6271', '6517', '6613', '6779', '6877', '6993', '7074', '7143', '7244', '7532', '7837', '7979', '8064', '8140', '8212', '8283', '8356', '8459', '8535', '8626', '8701', '8775', '8853', '9094', '9380', '9511', '9591', '9671', '9744', '9817', '9887', '9979', '10054', '10127', '10201', '10271', '10343', '10579', '10877', '11009', '11079', '11154', '11247', '11317', '11387', '11480', '11552', '11623', '11692', '11764', '11833']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 232
   skipped-frames events=232 max=257 total=12400
== Davey: 543
   davey events=543 max=4557ms median=926ms
== NativeLink: 56
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38l_36x

```
part w38l_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4207 ms
## R0. Release 1.2.57 (1.2.58), guest: the doors (member sign-in screen, join form), the staff row → verify
## G-rel. Guest „Моето“: the three doors and where they lead
STATE guest rel: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/rel/01-guest-doors: text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text="Членската карта с QR код и членският внос" text="Ис
ROT doors-rel: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT doors-rel: back (0): front app; text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с и; FATAL(any process)=0 of the app=0 ANR=0
DOOR member rel → heading [text="Електронна членска карта"]; fields 2
SHOT m37/rel/12-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет." content-desc="На
ROT msign-rel: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-rel: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
DOOR join rel → text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ (the form is NOT submitted)
SHOT m37/rel/13-join-form: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" tex
ROT join-rel: turned (0 → 1): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €"
ROT join-rel: back (0): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се ; FATAL(any process)=0 of the app=0 ANR=0
DOOR library rel: button [text="Вход" text="Добави читателска карта" ]
G-rel: FATAL(any process)=0 of the app=0 ANR=0
## S-rel. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF rel: group ABSENT; row [text="Вход с код от администратора"]
SHOT m37/rel/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
ROT staff-rel: turned (0 → 1): front app; text="Искане за изтриване на читателския профил и свързаните с него данни (chyavorec.org)" text="Условия за използване" text="За приложението" text="В
ROT staff-rel: back (0): front app; text="По мобилни данни — само вече заредените корици, без нови заявки" text="Изчисти временните данни" text="Новините, с; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel: title SHOWN; code field 1; scan button absent
VERIFY rel wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/rel/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-rel: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-light. devDebug 1.2.58: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2992 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## G-light. Guest „Моето“: the three doors and where they lead
STATE guest light: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT owner/phone-light/01-guest-doors: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text
DOOR member light → heading [text="Електронна членска карта"]; fields 2
SHOT owner/phone-light/12-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет." content-desc="На
DOOR join light → text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ (the form is NOT submitted)
SHOT owner/phone-light/13-join-form: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" tex
DOOR library light: button [text="Вход" text="Добави читателска карта" ]
G-light: FATAL(any process)=0 of the app=0 ANR=0
LOGIN r-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
STATE reader light: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT owner/phone-light/02-reader-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" text="ДНЕС" te
VALIDITY light: [text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" ]; content-desc [content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява"]
SHOT owner/phone-light/02b-reader-validity: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" text="ДНЕС" te
RENEW light → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" ; renew note SHOWN (the „ask the library“ e-mail is NOT sent)
SHOT owner/phone-light/03-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: преди 1 минута" text="Читателската карта се подновява в библиотеката. Попитай какво 
HINT light: [text="Член си и на читалището? Добави членската си карта" ]
SHOT owner/phone-light/17-reader-hint: text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 22 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" 
HOME QA light (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT owner/phone-light/15-home-reader: text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 11 ноември 2026 г." text="Четем заедно – мъдростта на поколенията" text="Моите книги" text="Читателска карта" text="Искам да прочета" text="Контакти" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" 
## S-light. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF light: group ABSENT; row [text="Вход с код от администратора"]
SHOT owner/phone-light/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
VERIFY light: title SHOWN; code field 1; scan button absent
VERIFY light wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/light/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-light: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-light. adb install -r of the devstamp build (the member demo) over it — the reader stays
installed app-devstamp.apk (keep):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
## M-light. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT light: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN light: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
## W-light. The wallet: switch, „Докосни за QR кода“, the corners of the front card
STATE both light: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
WALLET light front: library
SHOT owner/phone-light/04-wallet-library-front: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text
CORNERS light-library-front (front card 42 475 1038 923): left: corner (239, 236, 231) page (248, 245, 240) face (42, 21, 15) → page (clean); right: corner (239, 236, 231) page (248, 245, 240) face (104, 31, 41) → page (clean)
WALLET light after „Читалище“: centre
SHOT owner/phone-light/05-wallet-centre-front: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Извес
CORNERS light-centre-front (front card 42 475 1038 1103): left: corner (250, 247, 242) page (250, 247, 242) face (18, 55, 37) → page (clean); right: corner (250, 247, 242) page (250, 247, 242) face (43, 96, 69) → page (clean)
WALLET light after „Библиотека“: library
TAP-FOR-QR light → member card screen; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name)
W-light: FATAL(any process)=0 of the app=0 ANR=0
MINI library light after scrolling down: label [179 334 518 368]; numbers on screen no
SHOT owner/phone-light/07-mini-card-library: text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" 
MINI library light tap → opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
MINI library light: fast flicks starting on the mini card that opened a screen: 0 of 5 (expected 0 — they must scroll)
MINI library light back at the top: label [227 528 566 562]; numbers yes (the big cards are back → the mini card is gone)
MINI member light after scrolling down: label []; numbers on screen yes
MINI member light back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## C-light. Home quick actions; the member card screen
HOME QA light (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT owner/phone-light/16-home-member: content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 11 ноември 2026 г." text="Четем заедно – мъдростта на поколенията" text="Моите книги" text="Читателска карта" text="Членска карта" text="Искам да прочета" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
CARD light: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-
CARD light org: [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="21–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name); years [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Нова година" ]
SHOT owner/phone-light/09-member-card-face: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
CARD light QR side: SHOWN
SHOT owner/phone-light/10-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
C-light: FATAL(any process)=0 of the app=0 ANR=0
## MO-light. Reader signed out (diary kept) → member only
SIGNOUT mo-light dialog: text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT mo-light confirmed: reader name gone
STATE member only light: doors 0; library line []; hint [text="Четеш и в библиотеката? Влез с читателската си карта"]; wallet switch none (no switch); reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR SHOWN; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line [text="Вносът за 2026 е платен" ]
SHOT owner/phone-light/06-member-only-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="Четеш
CORNERS light-member-only (front card 42 417 1038 1045): left: corner (250, 247, 242) page (250, 247, 242) face (19, 55, 37) → page (clean); right: corner (250, 247, 242) page (250, 247, 242) face (43, 96, 69) → page (clean)
TAP-FOR-QR light → member card screen; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name)
MINI member light after scrolling down: label []; numbers on screen yes
MINI member light back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## MX-light. Member sign-out → guest
STATE after the member sign-out light: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
FLOW-light: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38l_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38l_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2347 мс, последен 2347 мс | Пълно показване: медиана 2682 мс, последно 2682 мс | Топъл старт · 20 | Първи кадър: медиана 219 мс, последен 255 мс | Насечени кадри по екрани | my/memb
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2347 мс, последен 2347 мс" text="Пълно показване: медиана 2682 мс, последно 2682 мс" text="Топъл старт · 20" text="Първи кадър: медиана 219 мс, последен 255 мс" text="Насечени кадри по екрани" text="my/member/verify: 3,6 % от 83 кадъра · най-бавен 259 мс" text="CPU време на кадъра (без видеокартата): средно 117 мс, най-бавен 555 мс" text="settings: 1,0 % от 206 кадъра · най-бавен 239 мс" text="CPU време на кадъра (без видеокартата): средно 216 мс, най-бавен 538 мс" text="home: 0,0 % от 179 кадъра · най-бавен 391 мс" text="CPU време на кадъра (без видеокартата): средно 216 мс, най-бавен 634 мс" text="my: 0,0 % от 79 кадъра
APP W/E lines (pids ['4246', '5118', '5803', '6294', '6758', '8041', '8649', '8892', '9157', '9447', '9753', '10372', '10606', '10965', '12499', '12646', '13198', '13612', '13934', '14639', '15590', '16092', '16335', '16627', '17392']): 2877 in 204 groups
     552  W/Codec2Client: query -- param skipped: index = #.
     370  W/ColorUtils: expected specified color aspects (#:#:#:#)
     165  W/HWUI: Image decoding logging dropped!
     138  E/MediaCodec: Media Quality Service not found.
     138  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     111  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      33  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      33  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      30  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      28  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      27  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      25  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      25  W/HWUI: Unknown dataspace #
      24  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      21  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ao#@d#da
      20  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      20  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      20  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      20  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      20  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      12  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
      12  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
      12  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
      12  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
      12  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4246', '5118', '5803', '6294', '6758']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=80 total=418
== Davey: 16
   davey events=16 max=1457ms median=794ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38m_36x

```
part w38m_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed app-devstamp.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7125 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN m: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
## M1. The first member sign-in: the card screen right after it (the history stamps must NOT strike; the years stitch once)
## M-card. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT card: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN card: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
M1 right after the sign-in: stamps box [84 1562 494 1688]; stamps MOVES: 10 shots, box changed between neighbours: 76.5% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%; whole screen MOVES: 10 shots, box changed between neighbours: 39.4% 0.4% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
M1 years [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Нова година" ]; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]
SHOT owner/member-card/m02-years: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
M1 second opening (nothing should stitch or strike again): MOVES: 10 shots, box changed between neighbours: 55.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%; stamps MOVES: 10 shots, box changed between neighbours: 88.7% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
## M2. The sheen with the tilt (emulator sensors over the console), two shots
SENSOR status: acceleration: enabled. gyroscope: enabled. magnetic-field: enabled. orientation: enabled. temperature: enabled. proximity: enabled. light: enabled. pressure: enabled. humidity: enabled. magnetic-field-uncalibrated: enabled. gyroscope-uncalibrated: enabled. hinge-angle0: disabled. hinge-angle1: disab
SENSOR a: acceleration 0:9.81:0, magnetic 0:30:-30 → [OK  / OK ]
SHOT owner/member-card/m03-sheen-a: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
SENSOR b: acceleration 4.5:7.5:4.5, magnetic 20:20:-30 → [OK  / OK ]
SHOT owner/member-card/m03-sheen-b: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
SHEEN card box [42 328 1038 956]: mean difference between the two tilts 10.44 (about 0 = the sheen did not move)
SENSOR rest: acceleration 0:9.81:0, magnetic 0:30:-30 → [OK  / OK ]
## M3. The flight Моето ↔ card (recording), leaving while the QR side shows, reopening
REC an-flight-open (emu): FRAMES: 68 recorded frames (0.00–4.14 s) → 125 frames at 30 fps
MOTION flight-open: motion +1.67 … +3.43 s after the tap (1.77 s, 4 changed frames of 125; largest change 38.0 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 100)); picks [('25', '+2.10s'), ('mid', '+2.53s'), ('75', '+2.97s'), ('end', '+3.83s')]
FLIGHT open → card screen
REC an-flight-back (emu): FRAMES: 64 recorded frames (0.00–3.98 s) → 120 frames at 30 fps
MOTION flight-back: motion +2.03 … +3.43 s after the tap (1.40 s, 3 changed frames of 120; largest change 37.4 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 113)); picks [('25', '+2.37s'), ('mid', '+2.73s'), ('75', '+3.07s'), ('end', '+3.67s')]
SHOT owner/member-card/m04-qr-side: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
REC an-flight-back-qr (emu): FRAMES: 78 recorded frames (0.00–4.10 s) → 124 frames at 30 fps
MOTION flight-back-qr: motion +1.60 … +3.43 s after the tap (1.83 s, 5 changed frames of 124; largest change 59.1 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 122)); picks [('25', '+2.03s'), ('mid', '+2.50s'), ('75', '+2.97s'), ('end', '+3.80s')]
QR-LEAVE: back from the QR side → the tab root
QR-LEAVE reopened: QR side not shown (the face)
## M4. Opening from Home, the shortcut, the tile (no source for the flight)
OPEN from Home QA → card
OPEN from the shortcut intent → card
OPEN from the tile → card
## M5. The paid stamp: the dues unpaid → paid between two visits; it strikes once
FLAG w37-unpaid on: files/ datastore profileInstalled w37-unpaid 
M5 unpaid: stamps [content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: още не е платено, срокът е до 31 декември 2026 г. · 10 €"]
SHOT owner/member-card/m05-stamp-unpaid: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Неплатен" text="Срок: 31 декември 2026 г." con
M5 hub, dues unpaid: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT owner/member-card/m08-hub-unpaid: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Вносът за 2026 — до 31.12.2026" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича
FLAG w37-unpaid off: files/ datastore profileInstalled 
REC an-stamp-paid-first (emu): FRAMES: 87 recorded frames (0.00–5.13 s) → 155 frames at 30 fps
MOTION stamp-paid-first: motion +1.64 … +4.74 s after the tap (3.10 s, 6 changed frames of 155; largest change 53.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 118)); picks [('25', '+2.40s'), ('mid', '+3.17s'), ('75', '+3.94s'), ('end', '+4.84s')]
REC an-stamp-paid-again (emu): FRAMES: 85 recorded frames (0.00–5.19 s) → 157 frames at 30 fps
MOTION stamp-paid-again: motion +1.63 … +3.90 s after the tap (2.27 s, 6 changed frames of 157; largest change 54.0 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 122)); picks [('25', '+2.17s'), ('mid', '+2.73s'), ('75', '+3.33s'), ('end', '+4.30s')]
FLAG w37-unpaid on: files/ datastore profileInstalled w37-unpaid 
FLAG w37-unpaid off: files/ datastore profileInstalled 
M5 now paid: stamps [content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €"]; stamps region on this visit (the strike expected): MOVES: 12 shots, box changed between neighbours: 60.7% 75.7% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
SHOT owner/member-card/m06-stamp-struck: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
M5 the next visit (no strike expected): MOVES: 10 shots, box changed between neighbours: 81.1% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
M5 hub, dues paid: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
## M6. The dues unknown (the dues request answers 404): the member signs out and in again
FLAG w38-nodues on: files/ datastore profileInstalled w38-nodues 
## M-card. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT card: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN card: DEMO MEMBER SHOWN: text="Не открихме търсеното съдържание." text="Опитай отново" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за д
M6 hub, dues unknown: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT owner/member-card/m07-dues-unknown: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text
FLAG w38-nodues off: files/ datastore profileInstalled 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38m_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38m_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 21 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2207 мс, последен 2207 мс | Пълно показване: медиана 2207 мс, последно 2207 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2207 мс, последен 2207 мс" text="Пълно показване: медиана 2207 мс, последно 2207 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4302', '5944', '6685', '8085', '9282', '10518', '11042', '11608', '11866']): 1511 in 151 groups
     239  W/Codec2Client: query -- param skipped: index = #.
     172  W/ColorUtils: expected specified color aspects (#:#:#:#)
      70  W/HWUI: Image decoding logging dropped!
      60  E/MediaCodec: Media Quality Service not found.
      60  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      55  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      29  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      24  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      18  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      12  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      10  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       9  W/HWUI: Unknown dataspace #
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
contact sheets: 22 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11866']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=45 total=45
== Davey: 3
   davey events=3 max=969ms median=947ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38n_36x

```
part w38n_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 8026 ms
## FLOW-night. devDebug 1.2.58: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5559 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## G-night. Guest „Моето“: the three doors and where they lead
STATE guest night: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT owner/phone-night/01-guest-doors: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text
DOOR member night → heading [text="Електронна членска карта"]; fields 2
SHOT owner/phone-night/12-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет." content-desc="На
DOOR join night → text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ (the form is NOT submitted)
SHOT owner/phone-night/13-join-form: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" tex
DOOR library night: button [text="Вход" text="Добави читателска карта" ]
G-night: FATAL(any process)=0 of the app=0 ANR=0
LOGIN r-night: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
STATE reader night: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT owner/phone-night/02-reader-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" text="ДНЕС" te
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
VALIDITY night: [text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" ]; content-desc [content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява"]
SHOT owner/phone-night/02b-reader-validity: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" text="ДНЕС" te
RENEW night → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" ; renew note SHOWN (the „ask the library“ e-mail is NOT sent)
SHOT owner/phone-night/03-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: току-що" text="Читателската карта се подновява в библиотеката. Попитай какво е нужно
HINT night: [text="Член си и на читалището? Добави членската си карта" ]
SHOT owner/phone-night/17-reader-hint: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 22 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" 
HOME QA night (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT owner/phone-night/15-home-reader: content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Моите книги" text="Читателска карта" text="Искам да прочета" text="Контакти" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
## S-night. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF night: group ABSENT; row [text="Вход с код от администратора"]
SHOT owner/phone-night/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
VERIFY night: title SHOWN; code field 1; scan button absent
VERIFY night wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/night/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-night: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-night. adb install -r of the devstamp build (the member demo) over it — the reader stays
installed app-devstamp.apk (keep):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
## M-night. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT night: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN night: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
## W-night. The wallet: switch, „Докосни за QR кода“, the corners of the front card
(hub38: not on the tab root — back: )
STATE both night: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
WALLET night front: library
SHOT owner/phone-night/04-wallet-library-front: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text
CORNERS night-library-front (front card 42 410 1038 858): left: corner (236, 237, 241) page (244, 245, 249) face (41, 21, 14) → page (clean); right: corner (236, 237, 241) page (244, 245, 249) face (104, 30, 40) → page (clean)
WALLET night after „Читалище“: centre
SHOT owner/phone-night/05-wallet-centre-front: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Извес
CORNERS night-centre-front (front card 42 410 1038 1038): left: corner (246, 247, 251) page (246, 247, 251) face (18, 55, 36) → page (clean); right: corner (246, 247, 251) page (246, 247, 251) face (41, 95, 69) → page (clean)
WALLET night after „Библиотека“: library
(hub38: not on the tab root — back: content-desc="Затвори" text="ЧИТАТЕЛСКА КАРТА" text="Читателски номер" text="DEMO-0001" )
(hub38: not on the tab root — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом)
TAP-FOR-QR night: „Докосни за QR кода“ not found
W-night: FATAL(any process)=0 of the app=0 ANR=0
MINI library night after scrolling down: label [179 269 518 303]; numbers on screen no
SHOT owner/phone-night/07-mini-card-library: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30
MINI library night tap → opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
MINI library night: fast flicks starting on the mini card that opened a screen: 0 of 5 (expected 0 — they must scroll)
MINI library night back at the top: label [227 463 566 497]; numbers yes (the big cards are back → the mini card is gone)
MINI member night after scrolling down: label []; numbers on screen yes
MINI member night back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## C-night. Home quick actions; the member card screen
HOME QA night (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT owner/phone-night/16-home-member: text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Моите книги" text="Читателска карта" text="Членска карта" text="Искам да прочета" text="КАЛЕНДАР" text="Предстоящи събития" text="Всичк
CARD night: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-
CARD night org: [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="21–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name); years [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Нова година" ]
SHOT owner/phone-night/09-member-card-face: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
CARD night QR side: SHOWN
SHOT owner/phone-night/10-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
C-night: FATAL(any process)=0 of the app=0 ANR=0
## F-night. font_scale 2.0: the wallet and the member card
STATE font 2.0: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
CARD font 2.0: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да 
## MO-night. Reader signed out (diary kept) → member only
(hub38: not on the tab root — back: )
SIGNOUT mo-night dialog: text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT mo-night confirmed: reader name gone
STATE member only night: doors 0; library line []; hint [text="Четеш и в библиотеката? Влез с читателската си карта"]; wallet switch none (no switch); reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR SHOWN; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line [text="Вносът за 2026 е платен" ]
SHOT owner/phone-night/06-member-only-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="Четеш
CORNERS night-member-only (front card 42 352 1038 980): left: corner (246, 247, 251) page (246, 247, 251) face (18, 55, 36) → page (clean); right: corner (246, 247, 251) page (246, 247, 251) face (42, 96, 69) → page (clean)
TAP-FOR-QR night → member card screen; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name)
MINI member night after scrolling down: label []; numbers on screen yes
MINI member night back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## MX-night. Member sign-out → guest
STATE after the member sign-out night: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
FLOW-night: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38n_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38n_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3691 мс, последен 3691 мс | Пълно показване: медиана 3691 мс, последно 3691 мс | Топъл старт · 3 | Първи кадър: медиана 616 мс, последен 586 мс | Насечени кадри по екрани | home: 4,
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3691 мс, последен 3691 мс" text="Пълно показване: медиана 3691 мс, последно 3691 мс" text="Топъл старт · 3" text="Първи кадър: медиана
APP W/E lines (pids ['3995', '5240', '6409', '9805', '12550', '13173']): 1704 in 174 groups
     239  W/Codec2Client: query -- param skipped: index = #.
     173  W/ColorUtils: expected specified color aspects (#:#:#:#)
      67  W/HWUI: Image decoding logging dropped!
      60  E/MediaCodec: Media Quality Service not found.
      60  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      41  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      30  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      20  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      20  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      20  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      19  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      12  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
      12  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      10  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
      10  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
      10  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3995']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 17
   skipped-frames events=17 max=180 total=1034
== Davey: 46
   davey events=46 max=4146ms median=924ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38p_36x

```
part w38p_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## P1. Flick-as-tap at the top of „Моето“ (reader signed in): 1.2.57 (dev base) against 1.2.58
installed app-dev-base.apk (fresh):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 10621 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN p57: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
(FLICK 1.2.57 from 20% #1 opened: )
(FLICK 1.2.57 from 20% #2 opened: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
(FLICK 1.2.57 from 36% #2 opened: )
(hub38: not on the tab root — back: )
(FLICK 1.2.57 from 52% #1 opened: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
FLICK-AS-TAP 1.2.57: 4 of 18 fast flicks at the top of „Моето“ opened a screen [per start height: 20%:2 28%:0 36%:1 44%:0 52%:1 60%:0]
installed app-devstamp.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5327 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN p58: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
(FLICK 1.2.58 from 20% #1 opened: )
(FLICK 1.2.58 from 20% #2 opened: )
(hub38: not on the tab root — back: )
(FLICK 1.2.58 from 44% #3 opened: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
(FLICK 1.2.58 from 52% #2 opened: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
FLICK-AS-TAP 1.2.58: 4 of 18 fast flicks at the top of „Моето“ opened a screen [per start height: 20%:2 28%:0 36%:0 44%:1 52%:1 60%:0]
## P2. The press plates morph on press; the sliding pill of the switch (animations on)
## M-press. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT press: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN press: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
PRESS p2-press (plate „Искам да прочета“): MOVES: 6 shots, box changed between neighbours: 54.9% 53.8% 9.6% 0.0% 0.0%; then opened: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата
PILL to „Читалище“ (animations on): MOVES: 6 shots, box changed between neighbours: 28.3% 33.4% 0.0% 0.0% 0.0%; now centre
## P3. Animations off (animator scale 0): the pill, the plate, the card
PILL to „Библиотека“ (animations off): MOVES: 5 shots, box changed between neighbours: 1.6% 0.0% 0.0% 0.0%; now library
PRESS p3-press-off (plate „Искам да прочета“): MOVES: 6 shots, box changed between neighbours: 0.0% 0.0% 60.6% 0.0% 0.0%; then opened: text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата
CARD with animations off: shown
QR with animations off: shown
## P4. The mini card (both cards): library front and member front
MINI library mini after scrolling down: label [179 334 518 368]; numbers on screen no
SHOT m37/mini/07-mini-card-library: content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="проср
MINI library mini tap → opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
MINI library mini: fast flicks starting on the mini card that opened a screen: 0 of 5 (expected 0 — they must scroll)
MINI library mini back at the top: label [227 528 566 562]; numbers yes (the big cards are back → the mini card is gone)
(hub38: not on the tab root — back: )
MINI member mini after scrolling down: label []; numbers on screen yes
MINI member mini back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## P5. Drags that start on the front card at the top (library front, member front) — do they open it; does the page scroll
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
(DRAG both-library 500ms #1 from the card @ y 699 opened: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
DRAG both-library: drags starting on the front card that opened it [ 500ms:1/3 150ms:0/3 ]; a swipe 80→40 % below the cards moved the page: marker y 1006 → gone
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
DRAG both-centre: drags starting on the front card that opened it [ 500ms:0/3 150ms:0/3 ]; a swipe 80→40 % below the cards moved the page: marker y 1186 → 1186
(hub38: not on the tab root — back: )
SIGNOUT p5 dialog: 
SIGNOUT p5 confirmed: reader name gone
DRAG member-only: drags starting on the front card that opened it [ 500ms:0/3 150ms:0/3 ]; a swipe 80→40 % below the cards moved the page: marker y 1097 → 1097
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38p_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38p_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3463 мс, последен 3463 мс | Пълно показване: медиана 3463 мс, последно 3463 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3463 мс, последен 3463 мс" text="Пълно показване: медиана 3463 мс, последно 3463 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4096', '6269', '6992', '7254', '7486', '7743', '8042', '8281', '8487', '8697', '8918', '9128', '9333', '9604', '9806', '10018', '10245', '10504', '10709', '10929', '11347', '11986', '12583', '12811', '13017', '13231', '13437', '13688', '13900', '14102', '14315', '14541', '14762', '14968', '15179', '15490', '15700', '15959', '16167', '16414', '16633', '17234', '17558', '17885', '18126', '18705', '19423', '19979', '20333', '20622', '20879', '21201', '21459', '21751', '22007', '22263', '22521', '22822', '23167', '23422', '23760', '24044', '24623', '24829', '25029', '25229', '25444', '25648', '25861', '26094']): 5361 in 273 groups
    1426  W/Codec2Client: query -- param skipped: index = #.
    1017  W/ColorUtils: expected specified color aspects (#:#:#:#)
     428  W/HWUI: Image decoding logging dropped!
     357  E/MediaCodec: Media Quality Service not found.
     357  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     352  E/yavorec.app.dev: Failed to query component interface for required system resources: #
     102  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      70  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      70  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      70  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      70  W/HWUI: Unknown dataspace #
      69  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      69  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      21  W/yavorec.app.dev: Suspending all threads took: #.#ms
      20  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object kotlin.SynchronizedLazyI
      18  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      18  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      18  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      15  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void coil#.disk.DiskLruCache.initialize()
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['26094']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 10
   skipped-frames events=10 max=54 total=370
== Davey: 19
   davey events=19 max=1663ms median=953ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38t_36x

```
part w38t_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## T0. Tablet 1600x2560 px at density 320, portrait; every screen also turned to landscape and back
## FLOW-tablet. devDebug 1.2.58: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 10786 ms
CONFIG light: 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## G-tablet. Guest „Моето“: the three doors and where they lead
STATE guest tablet: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT owner/tablet/01-guest-doors: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката.
ROT doors-tablet: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT doors-tablet: back (0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
DOOR member tablet → heading [text="Електронна членска карта"]; fields 2
SHOT m37/tablet/12-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет." content-desc="На
ROT msign-tablet: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT msign-tablet: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
DOOR join tablet → text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ (the form is NOT submitted)
SHOT m37/tablet/13-join-form: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" tex
ROT join-tablet: turned (0 → 1): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €"
ROT join-tablet: back (0): front app; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се ; FATAL(any process)=0 of the app=0 ANR=0
DOOR library tablet: button [text="Вход" text="Добави читателска карта" ]
G-tablet: FATAL(any process)=0 of the app=0 ANR=0
LOGIN r-tablet: SIGNED IN: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" 
STATE reader tablet: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT owner/tablet/02-reader-hub: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" 
ROT reader-tablet: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT reader-tablet: back (0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
VALIDITY tablet: [text="Изтича след 9 дни" text="Валидна до 31.12.2026" text="Как се подновява" ]; content-desc [content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява"]
SHOT owner/tablet/02b-reader-validity: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" 
RENEW tablet → text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" ; renew note SHOWN (the „ask the library“ e-mail is NOT sent)
SHOT m37/tablet/03-library-membership: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" text="Член от" text="22 декември 2024 г." text="Валидно до" text="31 декември 2026 г." content-desc="QR код на картата" text="Последна синхронизация: преди 2 минути" text="Читателската карта се подновява в библиотеката. Попитай какво 
ROT libm-tablet: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" text="DEMO-0001" 
ROT libm-tablet: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" ; FATAL(any process)=0 of the app=0 ANR=0
HINT tablet: [text="Член си и на читалището? Добави членската си карта" ]
SHOT m37/tablet/17-reader-hint: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази сам
HOME QA tablet (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT m37/tablet/15-home-reader: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="просрочена с 3 дни" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Моите книги" text="Читателска карта" text="Искам да прочета" text="Контакти" 
## S-tablet. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF tablet: group ABSENT; row [text="Вход с код от администратора"]
SHOT owner/tablet/11-settings-staff: text="ОБНОВЛЕНИЯ" text="Автоматичното обновяване работи в официалната версия от страницата с версиите." text="ДАННИ" text="Корици от интернет" text="Корици по ISBN от covers.openlibrary.org и сканираните корици от каталога (сървърите виждат IP адреса). В личните екрани — никога" text="Корици само по Wi-Fi" text="По мобилни данни — само вече заредените корици
ROT staff-tablet: turned (0 → 1): front app; text="ОБНОВЛЕНИЯ" text="Автоматичното обновяване работи в официалната версия от страницата с версиите." text="ДАННИ" text="Корици от интернет" text="К
ROT staff-tablet: back (0): front app; text="Избери известията" text="Заемания, събития, съобщения и новини — кои да получаваш" text="ОБНОВЛЕНИЯ" text="Автомат; FATAL(any process)=0 of the app=0 ANR=0
VERIFY tablet: title SHOWN; code field 1; scan button absent
VERIFY tablet wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/tablet/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-tablet: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-tablet. adb install -r of the devstamp build (the member demo) over it — the reader stays
installed app-devstamp.apk (keep):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
## M-tablet. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT tablet: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN tablet: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
## W-tablet. The wallet: switch, „Докосни за QR кода“, the corners of the front card
STATE both tablet: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
WALLET tablet front: library
SHOT owner/tablet/04-wallet-library-front: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се по
ROT wallet-tablet: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT wallet-tablet: back (0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
CORNERS tablet-library-front (front card 192 401 1568 686): left: corner (240, 237, 232) page (250, 247, 242) face (99, 78, 36) → page (clean); right: corner (238, 235, 230) page (250, 247, 242) face (143, 85, 55) → page (clean)
WALLET tablet after „Читалище“: centre
SHOT owner/tablet/05-wallet-centre-front: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Докосни за QR кода"
CORNERS tablet-centre-front (front card 192 401 1568 1269): left: corner (250, 247, 242) page (250, 247, 242) face (19, 55, 37) → page (clean); right: corner (250, 247, 242) page (250, 247, 242) face (42, 97, 70) → page (clean)
WALLET tablet after „Библиотека“: library
TAP-FOR-QR tablet → member card screen; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name)
W-tablet: FATAL(any process)=0 of the app=0 ANR=0
MINI library tablet after scrolling down: label [296 293 565 319]; numbers on screen no
SHOT owner/tablet/07-mini-card-library: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" 
MINI library tablet tap → opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
MINI library tablet: fast flicks starting on the mini card that opened a screen: 0 of 5 (expected 0 — they must scroll)
MINI library tablet back at the top: label [332 441 601 467]; numbers yes (the big cards are back → the mini card is gone)
MINI member tablet after scrolling down: label []; numbers on screen yes
MINI member tablet back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## C-tablet. Home quick actions; the member card screen
HOME QA tablet (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT m37/tablet/16-home-member: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Лента за търсене" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Колед
CARD tablet: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-
CARD tablet org: [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="21–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name); years [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Нова година" ]
SHOT owner/tablet/09-member-card-face: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
ROT mcard-tablet: turned (0 → 1): front app; content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" t
ROT mcard-tablet: back (0): front app; content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. ·; FATAL(any process)=0 of the app=0 ANR=0
CARD tablet QR side: SHOWN
SHOT m37/tablet/10-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
ROT mqr-tablet: turned (0 → 1): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколк
ROT mqr-tablet: back (0): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Ко; FATAL(any process)=0 of the app=0 ANR=0
C-tablet: FATAL(any process)=0 of the app=0 ANR=0
## MO-tablet. Reader signed out (diary kept) → member only
SIGNOUT mo-tablet dialog: text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT mo-tablet confirmed: reader name gone
STATE member only tablet: doors 0; library line []; hint [text="Четеш и в библиотеката? Влез с читателската си карта"]; wallet switch none (no switch); reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR SHOWN; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line [text="Вносът за 2026 е платен" ]
SHOT owner/tablet/06-member-only-hub: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Изве
ROT monly-tablet: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT monly-tablet: back (0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
CORNERS tablet-member-only (front card 192 357 1568 1225): left: corner (250, 247, 242) page (250, 247, 242) face (19, 55, 37) → page (clean); right: corner (250, 247, 242) page (250, 247, 242) face (42, 97, 70) → page (clean)
TAP-FOR-QR tablet → member card screen; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]; the code „yavorec“ shown YES (should be the centre name)
MINI member tablet after scrolling down: label []; numbers on screen yes
MINI member tablet back at the top: label []; numbers yes (the big cards are back → the mini card is gone)
## MX-tablet. Member sign-out → guest
STATE after the member sign-out tablet: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
FLOW-tablet: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38t_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38t_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2567 мс, последен 2567 мс | Пълно показване: медиана 2567 мс, последно 2567 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2567 мс, последен 2567 мс" text="Пълно показване: медиана 2567 мс, последно 2567 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4522', '6337', '6597', '7044', '7496', '7963', '8684', '9107', '9567', '11148', '11334', '11868', '12456', '12861', '13581', '14732', '15266', '15677', '16014', '16816', '17225']): 4696 in 197 groups
    1266  W/Codec2Client: query -- param skipped: index = #.
     972  W/ColorUtils: expected specified color aspects (#:#:#:#)
     335  E/MediaCodec: Media Quality Service not found.
     335  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     330  E/yavorec.app.dev: Failed to query component interface for required system resources: #
     284  W/HWUI: Image decoding logging dropped!
      30  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      29  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      21  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      21  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      21  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      21  W/HWUI: Unknown dataspace #
      20  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      20  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      20  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      20  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      12  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['17225']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=68 total=347
== Davey: 17
   davey events=17 max=1709ms median=1105ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38u_36x

```
part w38u_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## U0. Release 1.2.57 (1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app), guest: a bell, palette Шевица
installed base: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827;  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5308 ms
CAP base/u-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 24 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
PALETTE on 1.2.57: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## U1. adb install -r of the 1.2.58 release: „Моето“ as a guest, bell, palette
adb install -r: Success; now:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
WHATS-NEW u-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на св. Анастасия" text="Честит имен ден на Анастасия, Ася, Сийка и Сия!" content-desc="Изпрати честитка" content-des
UPGRADE release state: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT m37/upgraded/upgraded-guest: text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text="Членската карта с QR код и членският внос" text="Ис
UPGRADE bell Силивистри: SET (expected SET)
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
UPGRADE (release): FATAL(any process)=0 of the app=0 ANR=0
## D1. devDebug 1.2.57 (member demo): the demo reader + the demo member, a bell, palette Шевица, a goal (52)
installed app-dev-base.apk (fresh):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5373 ms
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
## M-dev-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT dev-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN dev-base: DEMO MEMBER SHOWN: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отнов
CAP dev-base/d-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 24 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
PALETTE on 1.2.57: current (under „Палитра“) [Шевица]; selected option ['Шевица']
D1 state: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT m37/dev-base/hub-1.2.57: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="
## D2. adb install -r of the 1.2.58 devDebug: both still signed in, the right state, goal / bell / palette kept
adb install -r: Success; now:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър ден, Тихомир" text="Ден на св. Анастасия" text="Честит имен ден на Анастасия, Ася, Сийка 
(hub38: not on the tab root — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом)
D2 state: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone; validity [text="Изтича след 9 дни"]; renew link SHOWN; tap-for-QR absent; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line []
SHOT m37/dev-upgraded/upgraded-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Читателска карта. Изтича след 9 дни. Валидна до 31 декември 2026 г.. Как се подновява" text="Изтича след 9 дни" text="Валидна до 31.12.2026" text
D2 Моето: reader still SIGNED IN; wallet switch library
D2 member card: shown
(hub38: not on the tab root — back: )
D2 goal: text="Цел за 2027" text="52 книги" 
D3 bell Силивистри: SET (expected SET)
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38u_36x (API 36, 1.2.58-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38u_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 2 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Първи старт след обновяването | Първи кадър 3543 мс, пълно показване 4276 мс | Топъл старт · 2 | Първи кадър: медиана 713 мс, последен 749 мс | Насечени кадри по екрани | home: 0,0 % от 144 кадъра · най-бавен 779 мс | CPU
DIAG SCREEN (scrolled): text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 3543 мс, пълно показване 4276 мс" text="Топъл старт · 2" text="Първи кадър: медиана 713 мс, последен 749 мс" text="Насечени кадри по екрани" text="home: 0,0 % от 144 кадъра · най-бавен 779 мс" text="CPU време на кадъра (без видеокартата): средно 492 мс, най-бавен 1736 мс" text="news: 0,0 % от 94 кадъра · най-бавен 478 мс" text="CPU време на кадъра (без видеокартата): средно 351 мс, най-бавен 638 мс" text="my: 0,0 % от 58 кадъра · най-бавен 413 мс" text="CPU време на кадъра (без видеокартата): средно 456 мс, най-бавен 719 мс" text="more: 0,0 % от 33 кадъра · най-бавен 376 мс" text="CPU време на кадъра (без видеокартата
APP W/E lines (pids ['3982', '6465', '7647', '10240']): 788 in 130 groups
     114  W/Codec2Client: query -- param skipped: index = #.
      85  W/ColorUtils: expected specified color aspects (#:#:#:#)
      33  W/HWUI: Image decoding logging dropped!
      29  E/MediaCodec: Media Quality Service not found.
      29  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      15  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      14  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       6  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3982', '6465']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 16
   skipped-frames events=16 max=84 total=703
== Davey: 42
   davey events=42 max=2712ms median=865ms
== NativeLink: 2
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38v_36x

```
part w38v_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed app-devstamp.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 8899 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## V1. Pin „Моята карта“ (Settings), find its page; then the demo reader — sign-in ASSERTED in the hub
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets (dev)" text="Touch &amp; hold the widget to move it around the home screen" content-desc="My card widget, 4 wide by 1 high Your nearest due date and your barcode or QR code — one tap away" content-desc="My card" text="Barcode" text="By 15 October · 3 days left" text="QR co
WIDGET bound: 1 (ids id=2 ); options 
WIDGET found on home page 1 (resource namespace org.chyavorec.app.dev)
WIDGET v0-guest: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [67 223 1013 496]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
(hub38: not on the tab root — back: )
(hub38: not on the tab root — back: )
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## V2. Library only: the library card with the due line; a tap → the barcode
WIDGET v1-library: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Читателска карта|Баркод|Срокът изтече на 19 декември · преди 3 дни|; error text: 
WIDGET v1-library dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Читателска карта|Баркод|Срокът изтече на 19 декември · преди 3 дни|; error text: 
WIDGET tap library (card 1 @ 540 359) → fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity;  READER CARD ; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
## V3. + the demo member: both cards; a tap on each; 2×1 and 4×2, light and dark
## M-widgetv. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT widgetv: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN widgetv: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
BOTH asserted: reader yes; switch library
WIDGET v2-both: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|Просрочено · 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET v2-both dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|Просрочено · 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET tap both-first (card 1 @ 298 359) → fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity;  READER CARD ; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
WIDGET tap both-second (card 2 @ 782 359) → fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity; MEMBER CARD  ; content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
RESIZE small (2x1): bounds [67 223 519 496] options 
WIDGET v3-both-2x1: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 519 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|изтекъл|Членска карта на читалището. Отваря QR кода.|QR код|; error text: 
WIDGET v3-both-2x1 dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 519 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|изтекъл|Членска карта на читалището. Отваря QR кода.|QR код|; error text: 
RESIZE large (4x2): bounds [67 223 1013 811] options 
WIDGET v4-both-4x2: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_chip widget_card_headline widget_card_icon widget_card_title ]; bounds [67 223 1013 811]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|Срокът изтече на 19 декември|преди 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET v4-both-4x2 dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_chip widget_card_headline widget_card_icon widget_card_title ]; bounds [67 223 1013 811]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|Срокът изтече на 19 декември|преди 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
RESIZE back (4x1): bounds [67 223 1013 496] options 
WIDGET v5-both-4x1: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|Просрочено · 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
## V4. „Искай отключване за личните екрани“ on: no due date on the widget; then off
set-pin: Pin set to '1234'
UNLOCK switch before (on): SWITCH class=android.view.View checkable=true checked=false enabled=true clickable=true bounds=[42,2235][1038,2361] texts=['Искай отключване за личните екрани']
PIN screen: PROMPT packages=['com.android.systemui'] password-fields=1 texts=['Tap to cancel authentication', 'Отключи личните екрани', 'Искай отключване за личните екрани', 'PIN area']
UNLOCK switch after (on): SWITCH class=android.view.View checkable=true checked=true enabled=true clickable=true bounds=[42,2235][1038,2361] texts=['Искай отключване за личните екрани']; fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity
WIDGET v6-locked: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Сроковете се виждат след отключване. Отваря баркода.|Баркод|Сроковете са скрити|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
UNLOCK switch before (off): SWITCH class=android.view.View checkable=true checked=true enabled=true clickable=true bounds=[42,1364][1038,1839] texts=['Искай отключване за личните екрани', 'Картата, заеманията, историята и личните съобщения се отварят след пръстов отпечатък, лице или ПИН-а на телефона.']
PIN screen: PROMPT packages=['com.android.systemui'] password-fields=1 texts=['Tap to cancel authentication', 'Отключи личните екрани', 'Искай отключване за личните екрани', 'PIN area']
UNLOCK switch after (off): SWITCH class=android.view.View checkable=true checked=false enabled=true clickable=true bounds=[42,1364][1038,1839] texts=['Искай отключване за личните екрани', 'Картата, заеманията, историята и личните съобщения се отварят след пръстов отпечатък, лице или ПИН-а на телефона.']; fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity
clear pin: Lock credential cleared
WIDGET v7-unlocked: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 19 декември · преди 3 дни. Отваря баркода.|Баркод|Просрочено · 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
## V5. Reader „Изход“: the due date goes, the member card stays
SIGNOUT v5 dialog: 
SIGNOUT v5 confirmed: reader name gone
WIDGET v8-member-only: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38v_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38v_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2250 мс, последен 2250 мс | Пълно показване: медиана 2250 мс, последно 2250 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2250 мс, последен 2250 мс" text="Пълно показване: медиана 2250 мс, последно 2250 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4385', '5967', '7297', '7859', '8606', '11296', '11910']): 959 in 154 groups
     148  W/Codec2Client: query -- param skipped: index = #.
     109  W/ColorUtils: expected specified color aspects (#:#:#:#)
      46  W/HWUI: Image decoding logging dropped!
      37  E/MediaCodec: Media Quality Service not found.
      37  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      32  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      18  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/yavorec.app.dev: Suspending all threads took: #.#ms
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/HWUI: Unknown dataspace #
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       7  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       6  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11910']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=52 total=331
== Davey: 18
   davey events=18 max=1926ms median=1024ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38w_26

```
part w38w_26; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed app-devstamp.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2202 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## WG1. Add „Моята карта“ from Settings
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Моята карта" text="4 × 1" content-desc="Ширина 4 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
WIDGET bound: 1 (ids id=3 ); options 
WIDGET found on home page 1 (resource namespace org.chyavorec.app.dev)
WIDGET default bounds [44 116 830 448]
## WG2. Guest
WIDGET w1-guest light: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [44 116 830 448]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET w1-guest dark: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [44 116 830 448]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET tap guest (card guest @ 437 282) → fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity;   МОЕТО (doors); text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читател
## WG3. Library only (the demo reader)
WARN: tab bar not reached
LOGIN wg: no 'Вход' on Моето: content-desc="Моята карта" content-desc="Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване." text="Моята карта" text="Влез или запази картата си в „Моето“ и баркодът е на едно докосване." content-desc="Списък 
WIDGET w2-library light: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [44 116 830 448]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET w2-library dark: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [44 116 830 448]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET tap library: nothing to tap (card 1)
## WG4. Both (+ the demo member)
## M-widget. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT widget: no hint for the other card at the end of the hub
MEMBER-IN widget: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
WIDGET w3-both light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [44 116 830 448]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET w3-both dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [44 116 830 448]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET tap both-first (card 1 @ 437 282) → fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity; MEMBER CARD  ; content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
WIDGET tap both-second: nothing to tap (card 2)
## WG5. Sizes: small 2×1, large 4×2
RESIZE small (2x1): bounds [44 116 416 448] options 
WIDGET w4-both-small light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [44 116 416 448]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET w4-both-small dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [44 116 416 448]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
RESIZE large (4x2): bounds [44 116 830 822] options 
WIDGET w5-both-large light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_headline widget_card_icon widget_card_title ]; bounds [44 116 830 822]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET w5-both-large dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_headline widget_card_icon widget_card_title ]; bounds [44 116 830 822]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
RESIZE back (4x1): bounds [44 116 830 448] options 
WIDGET w6-both-back light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [44 116 830 448]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
## WG6. Member only (the reader signed out)
SIGNOUT wg: no „Изход“ in the hub after 30 swipes: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство
## WG7. Signed out everywhere → the widget clears
WIDGET w8-guest-again light: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [44 116 830 448]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET after force-stop: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [44 116 830 448]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38w_26 (API 26, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38w_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 817 мс, последен 817 мс | Пълно показване: медиана 817 мс, последно 817 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 817 мс, последен 817 мс" text="Пълно показване: медиана 817 мс, последно 817 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5752', '6607', '8200', '9135', '11056', '12403']): 307 in 104 groups
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       8  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       6  E/ResourceType: Style contains key with bad entry: #
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       5  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.runtime.CompositionLocalKt.CompositionLocalProvider(CompositionLocal.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField-XvU#IwQ(SecureTextField.kt:#)
       4  W/BasicSecureTextField: 	at org.chyavorec.app.ui.screens.member.MemberCardScreenKt.MemberLoginForm(MemberCardScreen.kt:#)
       4  W/BasicSecureTextField: 	at org.chyavorec.app.ui.screens.member.MemberCardScreenKt.MemberCardScreen$lambda$#(MemberCardScreen.kt:#)
       4  W/BasicSecureTextField: 	at org.chyavorec.app.ui.screens.member.MemberCardScreenKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.runtime.GapComposer.doCompose-aFTiNEg(GapComposer.kt:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['12403']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=31 total=31
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w38w_36x

```
part w38w_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
installed:  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed app-devstamp.apk (fresh):  versionCode=2001800 minSdk=26 targetSdk=37  versionName=1.2.58-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 9516 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## WG1. Add „Моята карта“ from Settings
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets (dev)" text="Touch &amp; hold the widget to move it around the home screen" content-desc="My card widget, 4 wide by 1 high Your nearest due date and your barcode or QR code — one tap away" content-desc="My card" text="Barcode" text="By 15 October · 3 days left" text="QR co
WIDGET bound: 1 (ids id=2 ); options 
WIDGET found on home page 1 (resource namespace org.chyavorec.app.dev)
WIDGET default bounds [67 223 1013 496]
## WG2. Guest
WIDGET w1-guest light: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [67 223 1013 496]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET w1-guest dark: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [67 223 1013 496]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET tap guest (card guest @ 540 359) → fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity;   МОЕТО (doors); text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читател
## WG3. Library only (the demo reader)
WARN: tab bar not reached
LOGIN wg: no 'Вход' on Моето: content-desc="My card" content-desc="Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване." text="Моята карта" text="Влез или запази картата си в „Моето“ и баркодът е на едно докосване." content-desc="Home" text=
WIDGET w2-library light: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [67 223 1013 496]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET w2-library dark: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [67 223 1013 496]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET tap library: nothing to tap (card 1)
## WG4. Both (+ the demo member)
## M-widget. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT widget: no hint for the other card at the end of the hub
MEMBER-IN widget: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
WIDGET w3-both light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
WIDGET w3-both dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
WIDGET tap both-first (card 1 @ 540 359) → fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity; MEMBER CARD  ; content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
WIDGET tap both-second: nothing to tap (card 2)
## WG5. Sizes: small 2×1, large 4×2
RESIZE small (2x1): bounds [67 223 519 496] options 
WIDGET w4-both-small light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 519 496]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
WIDGET w4-both-small dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 519 496]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
RESIZE large (4x2): bounds [67 223 1013 811] options 
WIDGET w5-both-large light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_headline widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 811]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
WIDGET w5-both-large dark: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_headline widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 811]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
RESIZE back (4x1): bounds [67 223 1013 496] options 
WIDGET w6-both-back light: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
## WG6. Member only (the reader signed out)
SIGNOUT wg: no „Изход“ in the hub after 30 swipes: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство
## WG7. Signed out everywhere → the widget clears
WIDGET w8-guest-again light: views from org.chyavorec.app.dev: 1 [ids: widget_card_guest widget_title ]; bounds [67 223 1013 496]; texts: Моята карта. Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|Моята карта|Влез или запази картата си в „Моето“ и баркодът е на едно докосване.|; error text: 
WIDGET after force-stop: views from org.chyavorec.app.dev: 0 [ids: ]; bounds []; texts: |; error text: 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38w_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38w_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2751 мс, последен 2751 мс | Пълно показване: медиана 2751 мс, последно 2751 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2751 мс, последен 2751 мс" text="Пълно показване: медиана 2751 мс, последно 2751 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4416', '5703', '7563', '8494', '10059', '11446']): 796 in 154 groups
     140  W/Codec2Client: query -- param skipped: index = #.
      99  W/ColorUtils: expected specified color aspects (#:#:#:#)
      43  W/HWUI: Image decoding logging dropped!
      35  E/MediaCodec: Media Quality Service not found.
      35  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      30  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       6  W/HWUI: Unknown dataspace #
       6  W/yavorec.app.dev: Suspending all threads took: #.#ms
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       5  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11446']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=51 total=209
== Davey: 16
   davey events=16 max=1740ms median=852ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

