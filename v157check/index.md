# Check of the 1.2.57 candidate 8a0faf28 (wave37/integ) against release 1.2.56 (main 6fd3414f)

Emulator check of the 1.2.57 candidate 8a0faf28 (wave37/integ: the „Моето“ membership redesign — guest doors, reader hub
with the library line and the hint, member card on top, the two-card wallet, staff row in Settings, member card screen
with flip / stamps / „За членове“ / „Покани приятел“ / tile prompt, Home quick action, dynamic shortcut, QS tile) against
release 1.2.56 (main 6fd3414f). Release builds: prodRelease (minified) x86_64, throwaway key, versionCode 2001700 /
2001600. devDebug (org.chyavorec.app.dev, the local demo reader „Тихомир Демо Читател“) with `w37-devstamp.py` (test
only: no FLAG_SECURE); the devstamp build also has `--member`: every request of the member-card client is answered
inside the app by a test interceptor (demo member „Тихомир Демо Член“, № 1, demo dues) — nothing reaches the bridge;
its member sign-in screen carries „ТЕСТОВО ДЕМО“, and the harness types the dummy 1 / 000000 only there.
The verify screen gets only „AB12“ (the app's own 16-character check stops it). No holds, renewals, e-mail or join.

- A + E `w37l_36x` — release guest (doors, member sign-in screen, join form opened, staff row → verify) with rotation;
  then the flow in light (owner set `shots/owner/phone-light/`): devDebug guest doors → demo reader (reader hub, Home
  quick actions, staff row) → + demo member (wallet: switch, swipe, peeking card; member card screen; dues unpaid
  variant; shortcut; QS tile) → reader signed out (member only) → member signed out (guest).
- `w37n_36x` — the flow in Нощ (owner set `phone-night`) + font 2.0; `w37a_26` — API 26: release crawl + the flow with
  rotation of every screen and font 2.0; `w37t_36x` — tablet 1600x2560 at 320 dpi, landscape (owner set `tablet`).
- B `w37u_36x` — release 1.2.56 → 1.2.57 (guest, bell, Шевица); devDebug 1.2.56 → 1.2.57 with the demo reader + goal.
- C `w37c_36x` — cold start (4 rounds, 10 + 10 per build and mode); opening „Моето“ with the demo reader (6 per build).
- D — `size/apk-delta.txt`.

## Results (runs 50862017525, 50869009018, 50878311497 — re-runs only for harness fixes)

How the member states were reached: the devstamp build answers every request of the member-card client inside the app
(test-only `TestMemberDemo`, demo member „Тихомир Демо Член“, № 1). Nothing reached the real member bridge, reader bridge
or verifier. The dummy 1 / 000000 was typed only on the sign-in screen marked „ТЕСТОВО ДЕМО“, and the verify screen got
only „AB12“.

| part | result |
|---|---|
| A crash crawl (API 26 + 36, light, Нощ, font 2.0, rotation, tablet) | **PASS** — 0 app FATAL / 0 app ANR in every part. All four states of „Моето“ were reached and are right: guest — 3 doors; reader only — the reader hub, „Читател на библиотеката · валидна до 31 декември 2026 г.“, the hint „Член си и на читалището? …“ at the end; both — the wallet (the „Библиотека / Читалище“ switch swaps the cards; a swipe swapped them in Нощ, API 26 and tablet, but not in light); member only — the member card on top, „Вносът за 2026 е платен“, the hint „Четеш и в библиотеката? …“ + „Добави карта“. The bottom „Членство“ group is gone everywhere; „Сканирай карта“ is absent (no verifier). The doors: member → member sign-in (2 fields), join → the form (not submitted), library → „Вход“ / „Добави читателска карта“. Settings › „ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО“ › „Проверка на членска карта“ opens the verify screen; „AB12“ gets the local 16-character message (release and dev). Member card screen: face, flip to the QR („QR КОД ЗА ПРОВЕРКА“), dues stamps 2024–2026, „Добави в бързите настройки“, „За членове“ (events), „Покани приятел“ (chooser opened, nothing sent), sign-out → back to the doors. Home quick actions: reader — Читателска карта / Искам да прочета / Контакти; both — Читателска карта / Членска карта / Искам да прочета; member only — Членска карта / Контакти. Dynamic shortcut „member-card“ published; its intent opens the card. The QS tile „Членска карта · Покажи QR кода“ was added and clicked → the card. Rotation of every screen on API 26 and tablet: app kept, no crash. |
| B upgrade 1.2.56 → 1.2.57 | **PASS** — devDebug with the demo reader: still signed in; the hub shows the reader state (library line, no doors, no „Членство“ group); the goal card „Цел за 2027“ kept; bell Силивистри SET; Шевица kept. Release guest: the 3 doors, bell SET, Шевица kept. 0 crashes. |
| C cold start / opening Моето | **PASS** — median of 10: installed 2364 → 2354 ms, speed-profile 2478 → 2242 ms. Opening „Моето“ (devDebug, reader; median of 6): 5990 → 5764 ms. |
| D APK size | 5,346,815 → 5,396,935 B: **+50,120 B (+48.9 KiB, +0.94 %)** — dex +39.4 KB, resources.arsc +9.3 KB. |
| E owner screenshots | `w37l_36x/shots/owner/phone-light/` (15), `w37n_36x/shots/owner/phone-night/` (15), `w37t_36x/shots/owner/tablet/` (7, portrait). |

Problems:
- **Tablet (1600x2560 portrait, wallet with the library card in front):** the reader card in front is a short, wide strip. Almost the whole member card behind it shows above it (`tablet/03-wallet-library-front.jpg`). On the phone only a thin strip peeks. Looks like a layout issue: the front card does not take the back card's size on wide screens.
- Possible, as in v155: a fast downward flick at the top of „Моето“ that starts on a clickable element acted as a tap. It opened „Членство в библиотеката“ from the library line 10 times and the guest sample card 4 times. This may only be emulator input timing; worth one try on a real phone.
- The harness could not locate the peeking card behind the front one: it has no node in the accessibility tree (by design: `clearAndSetSemantics`, with the swap as a custom action). So tapping the peeking card was not tested.

Not reached / not checked: „Сканирай карта“ and the verifier's signed-in screens (need a real verifier code); the
member states against the real bridge (only the in-app demo member); member only on the tablet (the harness did not find
the reader „Изход“ there); the tile prompt's system dialog was opened but not answered.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 50878311497 @ bcebaa1). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w37a_26 | COMPLETE; part=w37a_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w37c_36x | COMPLETE; part=w37c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w37l_36x | COMPLETE; part=w37l_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w37n_36x | COMPLETE; part=w37n_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w37t_36x | COMPLETE; part=w37t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w37u_36x | COMPLETE; part=w37u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest)
devDebug 1.2.56 6fd3414 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001600, w37-devstamp.py (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.57 8a0faf2 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001700, w37-devstamp.py (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.57 8a0faf2 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001700, w37-devstamp.py --member (no FLAG_SECURE, demo reader Тихомир, member demo answered inside the app, sign-in marker ТЕСТОВО ДЕМО))
1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest)
app-base.apk 5346815 bytes
app-dev-base.apk 32069954 bytes
app-dev-ns.apk 32245770 bytes
app-devstamp.apk 32245794 bytes
app.apk 5396935 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4424498 | 8623304
res | 488556 | 1396922
resources.arsc | 398940 | 398940
assets/dexopt | 23801 | 23801
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5850 | 26176
META-INF | 847 | 1288
TOTAL (entries) | 5364483 | 10521375

### APK size, 1.2.57 against 1.2.56 (same build setup)

group | 1.2.56 (bytes, compressed) | 1.2.57 | delta
---|---|---|---
dex | 4385089 | 4424498 | +39409
res (other) | 487520 | 488556 | +1036
resources.arsc | 389652 | 398940 | +9288
assets | 23658 | 23801 | +143
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5793 | 5850 | +57
META-INF | 847 | 847 | +0
APK file | 5346815 | 5396935 | +50120 (+48.9 KiB, +0.94 %)
without lib/x86_64 (the shipped ABIs) | | | +50120 (+48.9 KiB)

## w37a_26

```
part w37a_26; APK: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
base APK: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
installed:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1578 ms
## R0. Release 1.2.57 (1.2.57), guest: the doors (member sign-in screen, join form), the staff row → verify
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
ROT staff-rel: back (0): front app; text="Изчисти временните данни" text="Новините, събитията, каталогът, кориците и снимките, запазени за четене без интерн; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel: title SHOWN; code field 1; scan button absent
VERIFY rel wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/rel/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-rel: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-rot. devDebug 1.2.57: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1570 ms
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
LOGIN r-rot: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
STATE reader rot: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/rot/02-reader-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите кн
ROT reader-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT reader-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Актив; FATAL(any process)=0 of the app=0 ANR=0
HINT rot: [text="Член си и на читалището? Добави членската си карта" ]
SHOT m37/rot/02b-reader-hint: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 21 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" 
HOME QA rot (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT m37/rot/14-home-reader: content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 11 ноември 2026 г." text="Четем заедно – мъдростта на поколенията" text="Моите книги" text="Читателска карта" text="Искам да прочета" text="Контакти" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
## S-rot. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF rot: group ABSENT; row [text="Вход с код от администратора"]
SHOT m37/rot/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
ROT staff-rot: turned (0 → 1): front app; text="Изтриване на профила и данните" text="Искане за изтриване на читателския профил и свързаните с него данни (chyavorec.org)" text="Условия за изпо
ROT staff-rot: back (0): front app; text="Новините, събитията, каталогът, кориците и снимките, запазени за четене без интернет, и изтеглените документи. Изт; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rot: title SHOWN; code field 1; scan button absent
VERIFY rot wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/rot/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-rot: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-rot. adb install -r of the devstamp build (the member demo) over it — the reader stays
installed app-devstamp.apk (keep):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
## M-rot. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT rot: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN rot: DEMO MEMBER SHOWN: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: плат
SHOT m37/rot/member-after-signin: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март
## W-rot. The wallet (reader + member): „Библиотека / Читалище“, swipe, the peeking card
STATE both rot: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
WALLET rot front: library
SHOT m37/rot/03-wallet-library-front: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="
ROT wallet-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT wallet-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Актив; FATAL(any process)=0 of the app=0 ANR=0
WALLET rot after „Читалище“: centre
SHOT m37/rot/04-wallet-centre-front: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" te
WALLET rot after „Библиотека“: library
WALLET rot after a swipe (y 768): centre; front app
WALLET rot: the peeking card not located in the dump
W-rot: FATAL(any process)=0 of the app=0 ANR=0
## C-rot. Home quick actions; the member card screen
HOME QA rot (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT m37/rot/15-home-member: content-desc="Последни новини" text="СЪСТАВИ" text=" · 14 ноември 2026 г." text="20 години - Празник на райската ябълка в с. Хрищени" text="Моите книги" text="Читателска карта" text="Членска карта" text="Искам да прочета" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
CARD rot: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. ·
SHOT m37/rot/06-member-card-face: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март
ROT mcard-rot: turned (0 → 1): front app; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" content-desc="Наза
ROT mcard-rot: back (0): front app; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активн; FATAL(any process)=0 of the app=0 ANR=0
CARD rot QR side: ?; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи
SHOT m37/rot/07-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €. 20
ROT mqr-rot: turned (0 → 1): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." content-desc="Назад" text="Членска кар
ROT mqr-rot: back (0): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Ко; FATAL(any process)=0 of the app=0 ANR=0
CORNER rot: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил 
SHOT m37/rot/09-members-corner: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Нова година" text="21–23 декември 2026 ·
SHOT m37/rot/09b-invite: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Нова година" text="21–23 декември 2026 ·
INVITE rot → front app (the chooser; nothing sent)
TILE PROMPT rot: not shown on the card screen
C-rot: FATAL(any process)=0 of the app=0 ANR=0
## Q-rot. Dynamic shortcut and Quick Settings tile „Членска карта“
SHORTCUT rot: dynamic member-card 1 line(s)
SHORTCUT rot intent (as the launcher would): Status: ok  → content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="
## F-rot. font_scale 2.0: the wallet and the member card
STATE font 2.0: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
CARD font 2.0: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="
## MO-rot. Reader signed out (diary kept) → member only
SIGNOUT mo-rot dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT mo-rot after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT mo-rot confirmed: NOT a guest screen; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" t
STATE member only rot: doors 0; library line []; hint []; wallet switch none (no switch); reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone
SHOT m37/rot/05-member-only-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" text="Членска карта" text="Данните на картата и изход" text="Искам д
ROT monly-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT monly-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. ; FATAL(any process)=0 of the app=0 ANR=0
HINT rot: [text="Четеш и в библиотеката? Влез с читателската си карта" text="Добави карта" ]
SHOT m37/rot/05b-member-only-hint: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" text="Членска карта" text="Данните на картата и изход" text="Искам да прочета" text="Известия" text="Кои да получаваш: ср
HOME QA rot (member-only): [text="Членска карта" text="Контакти" ]
## MX-rot. Member sign-out (the card screen › „Изход от членската карта“) → guest
STATE after the member sign-out rot: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/rot/guest-again: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text
FLOW-rot: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w37a_26 (API 26, 1.2.57): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w37a_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.57 (2001700) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 398 мс, последен 398 мс | Пълно показване: медиана 398 мс, последно 398 мс | Топъл старт · 3 | Първи кадър: медиана 93 мс, последен 141 мс | Насечени кадри по екрани | more: 70,1 % 
DIAG SCREEN (scrolled): text="Версия 1.2.57 (2001700)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 398 мс, последен 398 мс" text="Пълно показване: медиана 398 мс, последно 398 мс" text="Топъл старт · 3" text="Първи кадър: медиана 93 мс, последен 141 мс" text="Насечени кадри по екрани" text="more: 70,1 % от 67 кадъра · най-бавен 175 мс" text="CPU време на кадъра (без видеокартата): средно 173 мс, най-бавен 314 мс" text="settings: 59,1 % от 323 кадъра · най-бавен 250 мс" text="CPU време на кадъра (без видеокартата): средно 128 мс, най-бавен 370 мс" text="my: 46,0 % от 354 кадъра · най-бавен 241 мс" text="CPU време на кадъра (без видеокартата): средно 168 мс, най-бавен 410 мс" text="home: 28
APP W/E lines (pids ['5253', '8536', '9375', '13499', '16456', '17086']): 1146 in 176 groups
      41  E/ResourceType: Style contains key with bad entry: #
      30  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      22  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      19  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      14  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      14  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
      13  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
      13  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
      13  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
      13  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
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
      11  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
      11  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
      11  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
      11  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
      11  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
      11  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5253']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w37c_36x

```
part w37c_36x; APK: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
base APK: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
installed:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815;  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=1992ms median=2322ms max=2869ms  all=[2206, 2869, 1992, 2322, 2406]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=2142ms median=2572ms max=2692ms  all=[2610, 2453, 2572, 2142, 2692]  states=['COLD']
## C-new-1. 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935;  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=2211ms median=2375ms max=2600ms  all=[2293, 2600, 2211, 2375, 2514]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=2124ms median=2246ms max=2399ms  all=[2399, 2246, 2124, 2211, 2265]  states=['COLD']
## C-new-2. 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935;  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=1900ms median=2349ms max=2545ms  all=[2186, 2360, 2545, 2349, 1900]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=2064ms median=2239ms max=2479ms  all=[2214, 2479, 2239, 2303, 2064]  states=['COLD']
## C-base-2. 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815;  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=2164ms median=2422ms max=2587ms  all=[2164, 2587, 2230, 2476, 2422]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=1742ms median=2207ms max=2748ms  all=[2207, 2748, 2047, 1742, 2502]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 10 per build and mode)
START base-installed-all n=10 min=1992ms median=2364ms max=2869ms  all=[2206, 2869, 1992, 2322, 2406, 2164, 2587, 2230, 2476, 2422]  states=['COLD']
START new-installed-all  n=10 min=1900ms median=2354ms max=2600ms  all=[2293, 2600, 2211, 2375, 2514, 2186, 2360, 2545, 2349, 1900]  states=['COLD']
START base-sp-all        n=10 min=1742ms median=2478ms max=2748ms  all=[2610, 2453, 2572, 2142, 2692, 2207, 2748, 2047, 1742, 2502]  states=['COLD']
START new-sp-all         n=10 min=2064ms median=2242ms max=2479ms  all=[2399, 2246, 2124, 2211, 2265, 2214, 2479, 2239, 2303, 2064]  states=['COLD']
## C-my-base. devDebug 1.2.56 6fd3414 (org.chyavorec.app.dev, demo sign-in: opening „Моето“ (tap → the reader's name in a dump; gfxinfo of the opening)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5135 ms
LOGIN my-base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
MYOPEN base #1: name in a dump after 6830 ms; frames 31, janky 31 (100.00%), p50 250ms, p90 850ms, p95 1500ms, p99 3500ms, slow UI thread 19
MYOPEN base #2: name in a dump after 5998 ms; frames 26, janky 26 (100.00%), p50 350ms, p90 1400ms, p95 1700ms, p99 2350ms, slow UI thread 16
MYOPEN base #3: name in a dump after 5828 ms; frames 24, janky 24 (100.00%), p50 350ms, p90 1100ms, p95 1500ms, p99 2300ms, slow UI thread 17
C-my-base: waiting 200 s (the loans cache older than 3 min)
MYOPEN base #4 (cache > 3 min): name in a dump after 5118 ms; frames 22, janky 22 (100.00%), p50 600ms, p90 750ms, p95 1050ms, p99 1350ms, slow UI thread 17
MYOPEN base #5 (cache > 3 min): name in a dump after 6055 ms; frames 25, janky 25 (100.00%), p50 250ms, p90 850ms, p95 950ms, p99 1300ms, slow UI thread 18
MYOPEN base #6 (cache > 3 min): name in a dump after 5983 ms; frames 23, janky 23 (100.00%), p50 350ms, p90 1100ms, p95 1300ms, p99 2000ms, slow UI thread 17
## C-my-new. devDebug 1.2.57 8a0faf2 (org.chyavorec.app.dev, demo sign-in: opening „Моето“ (tap → the reader's name in a dump; gfxinfo of the opening)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4947 ms
LOGIN my-new: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
MYOPEN new #1: name in a dump after 5832 ms; frames 22, janky 22 (100.00%), p50 500ms, p90 900ms, p95 1050ms, p99 1400ms, slow UI thread 17
MYOPEN new #2: name in a dump after 5366 ms; frames 18, janky 18 (100.00%), p50 550ms, p90 1050ms, p95 1450ms, p99 1450ms, slow UI thread 12
MYOPEN new #3: name in a dump after 5697 ms; frames 27, janky 27 (100.00%), p50 250ms, p90 900ms, p95 1100ms, p99 1900ms, slow UI thread 18
C-my-new: waiting 200 s (the loans cache older than 3 min)
MYOPEN new #4 (cache > 3 min): name in a dump after 5544 ms; frames 21, janky 21 (100.00%), p50 600ms, p90 850ms, p95 900ms, p99 1450ms, slow UI thread 15
MYOPEN new #5 (cache > 3 min): name in a dump after 5976 ms; frames 23, janky 23 (100.00%), p50 400ms, p90 800ms, p95 1250ms, p99 2350ms, slow UI thread 15
MYOPEN new #6 (cache > 3 min): name in a dump after 5832 ms; frames 24, janky 24 (100.00%), p50 350ms, p90 1000ms, p95 1250ms, p99 1700ms, slow UI thread 17
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w37c_36x (API 36, 1.2.57): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w37c_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.56 (2001600) | Профил: компилиран | Студен старт · 14 | Първи кадър: медиана 2080 мс, последен 2198 мс | Пълно показване: медиана 2203 мс, последно 2216 мс | Топъл старт · 14 | Първи кадър: медиана 317 мс, последен 309 мс | Насечени кадри по екрани | 
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.56 (2001600)" text="Профил: компилиран" text="Студен старт · 14" text="Първи кадър: медиана 2080 мс, последен 2198 мс" text="Пълно показване: медиана 2203 мс, последно 2216 мс" text="Топъл старт · 14" text="Първи кадър:
APP W/E lines (pids ['4379', '5136', '5643', '5721', '5789', '5860', '5952', '6024', '6117', '6190', '6268', '6340', '6432', '6506', '6770', '7225', '7354', '7427', '7496', '7568', '7640', '7709', '7809', '7882', '7953', '8027', '8155', '8230', '8459', '8744', '8871', '8944', '9022', '9094', '9162', '9233', '9324', '9394', '9465', '9534', '9603', '9676', '9912', '10208', '10339', '10409', '10485', '10556', '10626', '10694', '10792', '10864', '10934', '11003', '11094', '11181', '11377', '12139', '12444', '12655', '12916', '13189', '13439', '13754', '14484', '14743', '14988', '15285', '15570', '15809']): 4529 in 160 groups
    1248  W/Codec2Client: query -- param skipped: index = #.
     879  W/ColorUtils: expected specified color aspects (#:#:#:#)
     387  W/HWUI: Image decoding logging dropped!
     312  E/MediaCodec: Media Quality Service not found.
     312  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     238  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      74  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      74  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      74  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      70  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      70  W/HWUI: Unknown dataspace #
      56  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      56  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      56  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      18  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      14  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      14  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      12  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       9  W/AMessage: failed to deliver message as target handler # is gone.
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sj#@#f#c#
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ul#@b#db#
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4379', '5136', '5643', '5721', '5789', '5860', '5952', '6024', '6117', '6190', '6268', '6340', '6432', '6506', '6770', '7225', '7354', '7427', '7496', '7568', '7640', '7709', '7809', '7882', '7953', '8027', '8155', '8230', '8459', '8744', '8871', '8944', '9022', '9094', '9162', '9233', '9324', '9394', '9465', '9534', '9603', '9676', '9912', '10208', '10339', '10409', '10485', '10556', '10626', '10694', '10792', '10864', '10934', '11003', '11094', '11181']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 66
   skipped-frames events=66 max=100 total=2757
== Davey: 183
   davey events=183 max=1580ms median=877ms
== NativeLink: 56
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w37l_36x

```
part w37l_36x; APK: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
base APK: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
installed:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4187 ms
## R0. Release 1.2.57 (1.2.57), guest: the doors (member sign-in screen, join form), the staff row → verify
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
ROT staff-rel: back (0): front app; text="Изчисти временните данни" text="Новините, събитията, каталогът, кориците и снимките, запазени за четене без интерн; FATAL(any process)=0 of the app=0 ANR=0
VERIFY rel: title SHOWN; code field 1; scan button absent
VERIFY rel wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/rel/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-rel: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-light. devDebug 1.2.57: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5306 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## G-light. Guest „Моето“: the three doors and where they lead
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text)
STATE guest light: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT owner/phone-light/01-guest-doors: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text)
DOOR member light → heading [text="Електронна членска карта"]; fields 2
SHOT owner/phone-light/12-member-signin: text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет." content-desc="На
DOOR join light → text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ (the form is NOT submitted)
SHOT owner/phone-light/13-join-form: text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членски внос" text="от 1922" text="в служба на Яворец" text="ЗАЩО ДА СТАНЕШ ЧЛЕН" text="Безплатен достъп до библиотеката и читалнята" text="Участие в самодейните групи, клубовете и курсовете" tex
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text)
DOOR library light: button [text="Вход" text="Добави читателска карта" ]
G-light: FATAL(any process)=0 of the app=0 ANR=0
LOGIN r-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
STATE reader light: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SHOT owner/phone-light/02-reader-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите кн
HINT light: [text="Член си и на читалището? Добави членската си карта" ]
SHOT owner/phone-light/02b-reader-hint: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 21 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" 
HOME QA light (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT owner/phone-light/14-home-reader: content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Моите книги" text="Читателска карта" text="Искам да прочета" text="Контакти" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
## S-light. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF light: group ABSENT; row [text="Вход с код от администратора"]
SHOT owner/phone-light/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
VERIFY light: title SHOWN; code field 1; scan button absent
VERIFY light wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/light/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-light: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-light. adb install -r of the devstamp build (the member demo) over it — the reader stays
installed app-devstamp.apk (keep):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
## M-light. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT light: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN light: DEMO MEMBER SHOWN: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отнов
SHOT m37/light/member-after-signin: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
## W-light. The wallet (reader + member): „Библиотека / Читалище“, swipe, the peeking card
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" )
STATE both light: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
WALLET light front: library
SHOT owner/phone-light/03-wallet-library-front: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="
WALLET light after „Читалище“: centre
SHOT owner/phone-light/04-wallet-centre-front: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" te
WALLET light after „Библиотека“: library
WALLET light after a swipe (y 833): library; front app
WALLET light: the peeking card not located in the dump
W-light: FATAL(any process)=0 of the app=0 ANR=0
## C-light. Home quick actions; the member card screen
HOME QA light (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT owner/phone-light/15-home-member: text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Моите книги" text="Читателска карта" text="Членска карта" text="Искам да прочета" text="КАЛЕНДАР" text="Пре
CARD light: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: плате
SHOT owner/phone-light/06-member-card-face: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
CARD light QR side: ?; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи
SHOT owner/phone-light/07-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
CORNER light: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил 
SHOT owner/phone-light/09-members-corner: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Нова година" text="21–23 декември 2026 ·
SHOT m37/light/09b-invite: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Нова година" text="21–23 декември 2026 ·
INVITE light → front app (the chooser; nothing sent)
TILE PROMPT light: not shown on the card screen
C-light: FATAL(any process)=0 of the app=0 ANR=0
## U-light. The demo dues unpaid for this year (flag w37-unpaid)
FLAG w37-unpaid on: files/ datastore profileInstalled w37-unpaid 
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" )
STATE both, unpaid light: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/light/04b-wallet-unpaid: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Вносът за 2026 — до 31 декември 2026 г." content-desc="Отпред: Библиотека" text="Читател на библиотеката · валидна до 31 декември 
FLAG w37-unpaid off: files/ datastore profileInstalled 
## Q-light. Dynamic shortcut and Quick Settings tile „Членска карта“
SHORTCUT light: dynamic member-card 1 line(s)
SHORTCUT light intent (as the launcher would): Status: ok  → content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="
QS light: tile label 3 node(s); [text="Членска карта, Покажи QR кода" content-desc="Членска карта" ]
QS light click → front app; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="
## MO-light. Reader signed out (diary kept) → member only
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" )
SIGNOUT mo-light dialog: 
SIGNOUT mo-light confirmed: reader name gone
STATE member only light: doors 0; library line []; hint []; wallet switch none (no switch); reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone
SHOT owner/phone-light/05-member-only-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" text="Членска карта" text="Данните на картата и изход" text="Искам д
HINT light: [text="Четеш и в библиотеката? Влез с читателската си карта" text="Добави карта" ]
SHOT owner/phone-light/05b-member-only-hint: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" text="Членска карта" text="Данните на картата и изход" text="Искам да прочета" text="Известия" text="Кои да получаваш: ср
HOME QA light (member-only): [text="Членска карта" text="Контакти" ]
## MX-light. Member sign-out (the card screen › „Изход от членската карта“) → guest
STATE after the member sign-out light: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/light/guest-again: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text
FLOW-light: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w37l_36x (API 36, 1.2.57): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w37l_36x app FATAL blocks: 0; ANR of the app: 0
12-21 19:30:22.756   643  2415 E ActivityManager: ANR in com.google.android.gms.persistent
12-21 19:30:22.756   643  2415 E ActivityManager: PID: 1351
12-21 19:30:22.756   643  2415 E ActivityManager: Reason: Broadcast of Intent { act=android.safetycenter.action.REFRESH_SAFETY_SOURCES flg=0x10000010 xflg=0x4 pkg=com.google.android.gms cmp=com.google.android.gms/.chimera.GmsIntentOperation
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.57 (2001700) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3368 мс, последен 3368 мс | Пълно показване: медиана 3368 мс, последно 3368 мс | Топъл старт · 3 | Първи кадър: медиана 675 мс, последен 675 мс | Насечени кадри по екрани | more: 3,
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3368 мс, последен 3368 мс" text="Пълно показване: медиана 3368 мс, последно 3368 мс" text="Топъл старт · 3" text="Първи кадър: медиана 675 мс, последен 675 мс" text="Насечени кадри по екрани" text="more: 3,0 % от 33 кадъра · най-бавен 344 мс" text="CPU време на кадъра (без видеокартата): средно 352 мс, най-бавен 718 мс" text="my: 2,6 % от 272 кадъра · най-бавен 772 мс" text="CPU време на кадъра (без видеокартата): средно 400 мс, най-бавен 1015 мс" text="my/member/verify: 1,3 % от 75 кадъра · най-бавен 466 мс" text="CPU време на кадъра (без видеокартата): средно 183 мс, най-бавен 813 мс" text="settings: 1,3 % от 159 кадъра
APP W/E lines (pids ['3891', '8288', '8922', '12640']): 2200 in 216 groups
     129  W/Codec2Client: query -- param skipped: index = #.
      96  W/ColorUtils: expected specified color aspects (#:#:#:#)
      48  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      42  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      38  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      36  W/HWUI: Image decoding logging dropped!
      34  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      34  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      33  E/MediaCodec: Media Quality Service not found.
      33  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      28  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      23  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      20  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      20  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      20  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
      19  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
      19  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
      19  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
      19  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
      19  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
      19  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
      19  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3891']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 17
   skipped-frames events=17 max=119 total=818
== Davey: 48
   davey events=48 max=2643ms median=898ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w37n_36x

```
part w37n_36x; APK: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
base APK: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
installed:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3514 ms
## FLOW-night. devDebug 1.2.57: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4897 ms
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
LOGIN r-night: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на б
STATE reader night: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SHOT owner/phone-night/02-reader-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите кн
HINT night: [text="Член си и на читалището? Добави членската си карта" ]
SHOT owner/phone-night/02b-reader-hint: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 21 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" content-desc="Изгубеният изгрева" 
HOME QA night (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT owner/phone-night/14-home-reader: content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Моите книги" text="Читателска карта" text="Искам да прочета" text="Контакти" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" 
## S-night. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)
STAFF night: group ABSENT; row [text="Вход с код от администратора"]
SHOT owner/phone-night/11-settings-staff: text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" te
VERIFY night: title SHOWN; code field 1; scan button absent
VERIFY night wrong code 'AB12' (4 of 16): local message SHOWN (nothing sent); „Грешен код“ no
SHOT m37/night/verify-wrong-code: text="Проверка на членска карта" text="За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора." text="AB12" text="Код за проверка" content-desc="Покажи ПИН-а" text="Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни)." text="Вход" text="Кодът не се пази на телефона. Достъпът и ключовете
S-night: FATAL(any process)=0 of the app=0 ANR=0
## FLOW-night. adb install -r of the devstamp build (the member demo) over it — the reader stays
installed app-devstamp.apk (keep):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
## M-night. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT night: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN night: DEMO MEMBER SHOWN: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отнов
SHOT m37/night/member-after-signin: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
## W-night. The wallet (reader + member): „Библиотека / Читалище“, swipe, the peeking card
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" )
STATE both night: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
WALLET night front: library
SHOT owner/phone-night/03-wallet-library-front: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="
WALLET night after „Читалище“: centre
SHOT owner/phone-night/04-wallet-centre-front: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" te
WALLET night after „Библиотека“: library
WALLET night after a swipe (y 833): centre; front app
WALLET night: the peeking card not located in the dump
W-night: FATAL(any process)=0 of the app=0 ANR=0
## C-night. Home quick actions; the member card screen
HOME QA night (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT owner/phone-night/15-home-member: content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Моите книги" text="Читателска карта" text="Членска карта" text="Искам да прочета" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" text="ДЕК" text="Коледа — Дядо Коледа присти
CARD night: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: плате
SHOT owner/phone-night/06-member-card-face: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
CARD night QR side: ?; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи
SHOT owner/phone-night/07-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
CORNER night: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил 
SHOT owner/phone-night/09-members-corner: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Нова година" text="21–23 декември 2026 ·
SHOT m37/night/09b-invite: content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €" text="ЗА ЧЛЕНОВЕ" text="Предстоящи събития" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Нова година" text="21–23 декември 2026 ·
INVITE night → front app (the chooser; nothing sent)
TILE PROMPT night: not shown on the card screen
C-night: FATAL(any process)=0 of the app=0 ANR=0
## Q-night. Dynamic shortcut and Quick Settings tile „Членска карта“
SHORTCUT night: dynamic member-card 1 line(s)
SHORTCUT night intent (as the launcher would): Status: ok  → content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="
QS night: tile label 3 node(s); [text="Членска карта, Покажи QR кода" content-desc="Членска карта" ]
QS night click → front app; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="
## F-night. font_scale 2.0: the wallet and the member card
STATE font 2.0: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
CARD font 2.0: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="
## MO-night. Reader signed out (diary kept) → member only
SIGNOUT mo-night dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT mo-night after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT mo-night confirmed: NOT a guest screen; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" t
STATE member only night: doors 0; library line []; hint []; wallet switch none (no switch); reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone
SHOT owner/phone-night/05-member-only-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" text="Членска карта" text="Данните на картата и изход" text="Искам д
HINT night: [text="Четеш и в библиотеката? Влез с читателската си карта" text="Добави карта" ]
SHOT owner/phone-night/05b-member-only-hint: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Вносът за 2026 е платен" text="Покажи QR кода" text="Членски внос" text="Сума, срок и как да платиш" text="Членска карта" text="Данните на картата и изход" text="Искам да прочета" text="Известия" text="Кои да получаваш: ср
HOME QA night (member-only): [text="Членска карта" text="Контакти" ]
## MX-night. Member sign-out (the card screen › „Изход от членската карта“) → guest
STATE after the member sign-out night: doors 3; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/night/guest-again: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text
FLOW-night: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w37n_36x (API 36, 1.2.57): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w37n_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.57 (2001700) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2187 мс, последен 2187 мс | Пълно показване: медиана 2187 мс, последно 2187 мс | Топъл старт · 3 | Първи кадър: медиана 444 мс, последен 384 мс | Насечени кадри по екрани | home: 1,
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.57 (2001700)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2187 мс, последен 2187 мс" text="Пълно показване: медиана 2187 мс, последно 2187 мс" text="Топъл старт · 3" text="Първи кадър: медиана
APP W/E lines (pids ['4211', '5133', '6195', '9775', '12599', '13310']): 1555 in 157 groups
     232  W/Codec2Client: query -- param skipped: index = #.
     160  W/ColorUtils: expected specified color aspects (#:#:#:#)
      66  W/HWUI: Image decoding logging dropped!
      58  E/MediaCodec: Media Quality Service not found.
      58  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      40  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      27  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      18  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      17  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      17  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      14  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      10  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      10  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       9  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4211']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=75 total=398
== Davey: 22
   davey events=22 max=1391ms median=908ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w37t_36x

```
part w37t_36x; APK: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
base APK: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
installed:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## T0. Tablet 1600x2560 px at density 320, portrait, every screen also turned to landscape and back (run 2: in landscape the reader sign-in button was not found by the harness)
## FLOW-tablet. devDebug 1.2.57: guest doors → the demo reader → + the demo member (wallet) → member only → guest
installed app-dev-ns.apk (fresh):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 10072 ms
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
STATE reader tablet: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SHOT owner/tablet/02-reader-hub: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" 
ROT reader-tablet: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT reader-tablet: back (0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
HINT tablet: [text="Член си и на читалището? Добави членската си карта" ]
SHOT owner/tablet/02b-reader-hint: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="2 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази сам
HOME QA tablet (reader): [text="Читателска карта" text="Искам да прочета" text="Контакти" ]
SHOT m37/tablet/14-home-reader: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Моите книги" 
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
installed app-devstamp.apk (keep):  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
## M-tablet. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT tablet: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN tablet: DEMO MEMBER SHOWN: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отнов
SHOT m37/tablet/member-after-signin: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
## W-tablet. The wallet (reader + member): „Библиотека / Читалище“, swipe, the peeking card
(hub37: not on the tab root after the flicks — back: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Демо Читател" text="Активно" text="Членски номер" )
STATE both tablet: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
WALLET tablet front: library
SHOT owner/tablet/03-wallet-library-front: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" text="Читател на библиотеката · валидна до 31 декември 2026 г." 
ROT wallet-tablet: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT wallet-tablet: back (0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
WALLET tablet after „Читалище“: centre
SHOT owner/tablet/04-wallet-centre-front: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Вносът за 2026 е платен" text="Покаж
WALLET tablet after „Библиотека“: library
WALLET tablet after a swipe (y 1068): centre; front app
WALLET tablet: the peeking card not located in the dump
W-tablet: FATAL(any process)=0 of the app=0 ANR=0
## C-tablet. Home quick actions; the member card screen
HOME QA tablet (member): [text="Читателска карта" text="Членска карта" text="Искам да прочета" ]
SHOT m37/tablet/15-home-member: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="БИБЛИОТЕКА" text=" · 25 ноември 2026 г." text="Ден на четенето 2026 – „Четем заедно – мъдростта на поколенията“" text="Моите книги" text="Читателска карта" 
CARD tablet: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: плате
SHOT owner/tablet/06-member-card-face: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
ROT mcard-tablet: turned (0 → 1): front app; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR ко
ROT mcard-tablet: back (0): front app; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активн; FATAL(any process)=0 of the app=0 ANR=0
CARD tablet QR side: ?; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи
SHOT m37/tablet/07-member-card-qr: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
ROT mqr-tablet: turned (0 → 1): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколк
ROT mqr-tablet: back (0): front app; text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Ко; FATAL(any process)=0 of the app=0 ANR=0
CORNER tablet: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отнов
SHOT m37/tablet/09-members-corner: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
SHOT m37/tablet/09b-invite: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
INVITE tablet → front app (the chooser; nothing sent)
SHOT m37/tablet/10-tile-prompt: content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 април 2024 г. · 10 €.
TILE PROMPT tablet → text="Chitalishte Yavorets (dev) wants to add the following tile to Quick Settings" text="Членска карта, On" content-desc="Членска карта" text="Членска карта" text="Do not add tile" text="Add tile"  (front OTHER TileRequestDialog)
C-tablet: FATAL(any process)=0 of the app=0 ANR=0
## Q-tablet. Dynamic shortcut and Quick Settings tile „Членска карта“
SHORTCUT tablet: dynamic member-card 1 line(s)
SHORTCUT tablet intent (as the launcher would): Status: ok  → content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="
QS tablet: tile label 3 node(s); [text="Членска карта, Покажи QR кода" content-desc="Членска карта" ]
QS tablet click → front app; content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="
## MO-tablet. Reader signed out (diary kept) → member only
SIGNOUT mo-tablet: no „Изход“ at the end of the hub: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. yavorec. Тихомир Демо Член. Член № 1. Действителен 
MO-tablet: the reader sign-out failed
## MX-tablet. Member sign-out (the card screen › „Изход от членската карта“) → guest
MX-tablet: no „Изход от членската карта“
FLOW-tablet: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w37t_36x (API 36, 1.2.57): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w37t_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.57 (2001700) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2071 мс, последен 2071 мс | Пълно показване: медиана 2071 мс, последно 2071 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.57 (2001700)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2071 мс, последен 2071 мс" text="Пълно показване: медиана 2071 мс, последно 2071 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4515', '6249', '10156', '14371']): 1629 in 137 groups
     265  W/Codec2Client: query -- param skipped: index = #.
     197  W/ColorUtils: expected specified color aspects (#:#:#:#)
      69  E/MediaCodec: Media Quality Service not found.
      69  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      64  W/HWUI: Image decoding logging dropped!
      64  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      24  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      22  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      14  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      14  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['14371']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=47 total=92
== Davey: 5
   davey events=5 max=1127ms median=1047ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w37u_36x

```
part w37u_36x; APK: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
base APK: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.57 8a0faf2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5396935 bytes
installed:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## U0. Release 1.2.56 (1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app), guest: a bell, palette Шевица
installed base: 1.2.56 6fd3414 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001600; update manifest: the real one (releases/latest) size 5346815;  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6928 ms
CAP base/u-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 25 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
PALETTE on 1.2.56: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## U1. adb install -r of the 1.2.57 release: „Моето“ as a guest (the doors), bell, palette
adb install -r: Success; now:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57 
WHATS-NEW u-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на св. Юлиания" text="Честит имен ден на Юлиана, Юлияна, Юлиян и Юлиан!" content-desc="Изпрати честитка" content-des
UPGRADE release state: doors 1; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/upgraded/upgraded-guest: text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text="Членската карта с QR код и членският внос" text="Ис
UPGRADE bell Силивистри: SET (expected SET)
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
UPGRADE (release): FATAL(any process)=0 of the app=0 ANR=0
## D1. devDebug 1.2.56: the demo reader signed in, a bell, palette Шевица, a reading goal (52)
installed app-dev-base.apk (fresh):  versionCode=2001600 minSdk=26 targetSdk=37  versionName=1.2.56-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5392 ms
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
CAP dev-base/d-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 25 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
PALETTE on 1.2.56: current (under „Палитра“) [Шевица]; selected option ['Шевица']
D1 goal: text="Цел за 2027" text="Започва на 1 януари — напредъкът ще е тук." 
SHOT m37/dev-base/hub-1.2.56: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="пр
## D2. adb install -r of the 1.2.57 devDebug: still signed in, the reader state, goal / bell / palette kept
adb install -r: Success; now:  versionCode=2001700 minSdk=26 targetSdk=37  versionName=1.2.57-dev 
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" text="Ден на св. Юлиания" text="Честит имен ден на Юлиана, Юлияна, Юлиян 
D2 state: doors 0; library line [text="Читател на библиотеката · валидна до 31 декември 2026 г."]; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SHOT m37/dev-upgraded/upgraded-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Читател на библиотеката · валидна до 31 декември 2026 г." text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите кн
D2 Моето: still SIGNED IN
SHOT m37/dev-upgraded/upgraded-goal: text="30" text="книги тази година" text="Иван Вазов" text="любим автор" text="11" text="месеца поред — рекорд" text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="2 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпр
D2 goal: text="Цел за 2027" text="Започва на 1 януари — напредъкът ще е тук." 
D3 bell Силивистри: SET (expected SET)
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w37u_36x (API 36, 1.2.57-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w37u_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 2 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: settings item =Диагностика|=Diagnostics not found
APP W/E lines (pids ['4065', '6513', '7772', '9985']): 566 in 131 groups
      99  W/Codec2Client: query -- param skipped: index = #.
      74  W/ColorUtils: expected specified color aspects (#:#:#:#)
      30  W/HWUI: Image decoding logging dropped!
      25  E/MediaCodec: Media Quality Service not found.
      25  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      13  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      12  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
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
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4065', '6513']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 21
   skipped-frames events=21 max=81 total=995
== Davey: 52
   davey events=52 max=2664ms median=876ms
== NativeLink: 2
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

