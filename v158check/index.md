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

## Runs and parts

debug/w30-check (runs in runs.txt, latest 51033680701 @ 4f513e7). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w38m_36x | COMPLETE; part=w38m_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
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

## w38m_36x

```
part w38m_36x; APK: 1.2.58 ac060b9 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5457076 bytes
base APK: 1.2.57 e83829d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001700; update manifest: the real one (releases/latest) size 5399827 bytes
host: 4 cpu, 15700 MB RAM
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
first-install catalogue results after 5287 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN m: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
## M1. The first member sign-in: the card screen right after it (the history stamps must NOT strike; the years stitch once)
## M-card. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT card: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN card: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
M1 right after the sign-in: stamps box [84 1562 494 1688]; stamps STILL: 10 shots, box changed between neighbours: 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%; whole screen MOVES: 10 shots, box changed between neighbours: 0.5% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
M1 years [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Нова година" ]; org [content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" ]
SHOT owner/member-card/m02-years: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
M1 second opening (nothing should stitch or strike again): MOVES: 10 shots, box changed between neighbours: 54.5% 0.1% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%; stamps MOVES: 10 shots, box changed between neighbours: 85.4% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
## M2. The sheen with the tilt (emulator sensors over the console), two shots
SENSOR status: acceleration: enabled. gyroscope: enabled. magnetic-field: enabled. orientation: enabled. temperature: enabled. proximity: enabled. light: enabled. pressure: enabled. humidity: enabled. magnetic-field-uncalibrated: enabled. gyroscope-uncalibrated: enabled. hinge-angle0: disabled. hinge-angle1: disab
SENSOR a: acceleration 0:9.81:0, magnetic 0:30:-30 → [OK  / OK ]
SHOT owner/member-card/m03-sheen-a: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
SENSOR b: acceleration 4.5:7.5:4.5, magnetic 20:20:-30 → [OK  / OK ]
SHOT owner/member-card/m03-sheen-b: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
SHEEN card box [42 328 1038 956]: mean difference between the two tilts 10.33 (about 0 = the sheen did not move)
SENSOR rest: acceleration 0:9.81:0, magnetic 0:30:-30 → [OK  / OK ]
## M3. The flight Моето ↔ card (recording), leaving while the QR side shows, reopening
REC an-flight-open (emu): FRAMES: 69 recorded frames (0.00–4.12 s) → 125 frames at 30 fps
MOTION flight-open: motion +0.43 … +3.57 s after the tap (3.13 s, 7 changed frames of 125; largest change 32.1 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 98)); picks [('25', '+1.20s'), ('mid', '+2.00s'), ('75', '+2.77s'), ('end', '+3.83s')]
FLIGHT open → card screen
REC an-flight-back (emu): FRAMES: 67 recorded frames (0.00–4.09 s) → 124 frames at 30 fps
MOTION flight-back: motion +1.57 … +3.53 s after the tap (1.97 s, 5 changed frames of 124; largest change 39.4 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.03s'), ('mid', '+2.53s'), ('75', '+3.03s'), ('end', '+3.80s')]
SHOT owner/member-card/m04-qr-side: text="QR КОД ЗА ПРОВЕРКА" text="Член № 1" content-desc="QR код на членската карта № 1. Покажи го в читалището." text="Кодът се подновява сам на няколко минути." text="Покажи на цял екран" text="Покажи лицето на картата" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" tex
REC an-flight-back-qr (emu): FRAMES: 79 recorded frames (0.00–4.14 s) → 125 frames at 30 fps
MOTION flight-back-qr: motion +1.53 … +3.07 s after the tap (1.53 s, 5 changed frames of 125; largest change 59.8 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 124)); picks [('25', '+1.90s'), ('mid', '+2.30s'), ('75', '+2.67s'), ('end', '+3.47s')]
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
M5 hub, dues unpaid: doors 0; library line []; hint []; wallet switch centre; reader name no; member name yes; dues [text="Вносът за 2026 — до 31.12.2026"]; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR SHOWN; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line [text="Вносът за 2026 — до 31.12.2026" ]
SHOT owner/member-card/m08-hub-unpaid: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Докосни за QR кода" text="Вносът за 2026 — до 31.12.2026" text="10 € · виж как да плат
FLAG w37-unpaid off: files/ datastore profileInstalled 
M5 now paid: stamps [content-desc="2024: платено на 11 април 2024 г. · 10 €. 2025: платено на 20 февруари 2025 г. · 10 €. 2026: платено на 2 март 2026 г. · 10 €"]; stamps region on this visit (the strike expected): MOVES: 12 shots, box changed between neighbours: 63.3% 75.7% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
SHOT owner/member-card/m06-stamp-struck: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Не предлагай отново" text="Членски внос за 2026" text="Платен" content-desc="2024: платено на 11 апри
M5 the next visit (no strike expected): MOVES: 10 shots, box changed between neighbours: 89.9% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
M5 hub, dues paid: doors 0; library line []; hint []; wallet switch centre; reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR SHOWN; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line [text="Вносът за 2026 е платен" ]
## M6. The dues unknown (the dues request answers 404): the member signs out and in again
FLAG w38-nodues on: files/ datastore profileInstalled w38-nodues 
## M-card. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT card: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN card: DEMO MEMBER SHOWN: text="Не открихме търсеното съдържание." text="Опитай отново" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за д
M6 hub, dues unknown: doors 0; library line []; hint []; wallet switch centre; reader name no; member name yes; dues [text="Вносът за 2026 е платен"]; scan absent; old „Членство“ group gone; validity []; renew link absent; tap-for-QR SHOWN; big QR button gone; rows „Членски внос“/„Членска карта“ gone; dues line [text="Вносът за 2026 е платен" ]
SHOT owner/member-card/m07-dues-unknown: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Библиотека" text="Читалище" content-desc="Отпред: Читалище" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Извес
FLAG w38-nodues off: files/ datastore profileInstalled 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38m_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38m_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 15 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1513 мс, последен 1513 мс | Пълно показване: медиана 1513 мс, последно 1513 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1513 мс, последен 1513 мс" text="Пълно показване: медиана 1513 мс, последно 1513 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4315', '5882', '10526']): 989 in 148 groups
      80  W/Codec2Client: query -- param skipped: index = #.
      56  W/ColorUtils: expected specified color aspects (#:#:#:#)
      25  W/HWUI: Image decoding logging dropped!
      24  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      20  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      20  E/MediaCodec: Media Quality Service not found.
      20  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      18  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      15  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      12  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       8  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       8  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       8  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       8  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       8  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.runtime.CompositionLocalKt.CompositionLocalProvider(CompositionLocal.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField-XvU#IwQ(SecureTextField.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.runtime.GapComposer.doCompose-aFTiNEg(GapComposer.kt:#)
contact sheets: 16 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10526']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=41 total=143
== Davey: 4
   davey events=4 max=1367ms median=998ms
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
first-install catalogue results after 1631 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## WG1. Add „Моята карта“ from Settings
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Моята карта" text="4 × 1" content-desc="Ширина 4 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
WIDGET bound: 1 (ids id=3 ); options 
WIDGET default bounds []
## WG2. Guest
WIDGET w1-guest light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w1-guest dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap guest: nothing to tap (card guest)
## WG3. Library only (the demo reader)
LOGIN wg: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
WIDGET w2-library light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w2-library dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap library: nothing to tap (card 1)
## WG4. Both (+ the demo member)
## M-widget. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT widget: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN widget: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
WIDGET w3-both light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w3-both dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap both-first: nothing to tap (card 1)
WIDGET tap both-second: nothing to tap (card 2)
## WG5. Sizes: small 2×1, large 4×2
## WG6. Member only (the reader signed out)
SIGNOUT wg dialog: text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT wg confirmed: reader name gone
WIDGET w7-member light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w7-member dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap member: nothing to tap (card 1)
## WG7. Signed out everywhere → the widget clears
WIDGET w8-guest-again light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET after force-stop: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38w_26 (API 26, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38w_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 511 мс, последен 511 мс | Пълно показване: медиана 511 мс, последно 511 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 511 мс, последен 511 мс" text="Пълно показване: медиана 511 мс, последно 511 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5647', '6684', '10443']): 471 in 106 groups
      18  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       9  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       6  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       6  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.CompositionLocalKt.CompositionLocalProvider(CompositionLocal.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField-XvU#IwQ(SecureTextField.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.GapComposer.doCompose-aFTiNEg(GapComposer.kt:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       6  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       6  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       6  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       6  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
       6  W/BasicSecureTextField: 	at com.android.internal.os.Zygote$MethodAndArgsCaller.run(Zygote.java:#)
       6  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10443']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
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
first-install catalogue results after 6570 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## WG1. Add „Моята карта“ from Settings
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets (dev)" text="Touch &amp; hold the widget to move it around the home screen" content-desc="My card widget, 4 wide by 1 high Your nearest due date and your barcode or QR code — one tap away" content-desc="My card" text="Barcode" text="By 15 October · 3 days left" text="QR co
WIDGET bound: 1 (ids id=2 ); options 
WIDGET default bounds []
## WG2. Guest
WIDGET w1-guest light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w1-guest dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap guest: nothing to tap (card guest)
## WG3. Library only (the demo reader)
LOGIN wg: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
WIDGET w2-library light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w2-library dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap library: nothing to tap (card 1)
## WG4. Both (+ the demo member)
## M-widget. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT widget: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN widget: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
WIDGET w3-both light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w3-both dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap both-first: nothing to tap (card 1)
WIDGET tap both-second: nothing to tap (card 2)
## WG5. Sizes: small 2×1, large 4×2
## WG6. Member only (the reader signed out)
SIGNOUT wg dialog: text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT wg confirmed: reader name gone
WIDGET w7-member light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET w7-member dark: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET tap member: nothing to tap (card 1)
## WG7. Signed out everywhere → the widget clears
WIDGET w8-guest-again light: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
WIDGET after force-stop: views from org.chyavorec.app: 0 [ids: ]; bounds []; texts: |; error text: 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w38w_36x (API 36, 1.2.58): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w38w_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.58 (2001800) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1924 мс, последен 1924 мс | Пълно показване: медиана 1924 мс, последно 1924 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.58 (2001800)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1924 мс, последен 1924 мс" text="Пълно показване: медиана 1924 мс, последно 1924 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4423', '5995', '9615']): 810 in 155 groups
     100  W/Codec2Client: query -- param skipped: index = #.
      70  W/ColorUtils: expected specified color aspects (#:#:#:#)
      30  W/HWUI: Image decoding logging dropped!
      25  E/MediaCodec: Media Quality Service not found.
      25  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      20  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      15  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      12  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      11  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       9  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       6  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       6  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       6  W/BasicSecureTextField: 	at android.os.Looper.loopOnce(Looper.java:#)
       6  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       6  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       6  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
       6  W/BasicSecureTextField: 	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:#)
       6  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9615']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=54 total=127
== Davey: 6
   davey events=6 max=1511ms median=887ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

