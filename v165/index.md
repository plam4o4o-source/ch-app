# 1.2.65 6c050a48 (wave45/integ) against 1.2.64 (a71e561b) on a weak emulator: functional pass and performance

Release gate of the 1.2.65 candidate (wave45/integ 6c050a485) against the released 1.2.64 (v1.2.64 = a71e561ba).
Both builds: devRelease org.chyavorec.app.dev, x86_64, the same throwaway key, w45-devstamp.py (w38 --member + the ЯВОРА
demo/guard of w39): the demo reader and member of the dev flavour, nothing of the reader, member or ЯВОРА reaches a server.
Parts: g5u_* — the in-place update 1.2.64 → 1.2.65 with data, the daily catalogue book, sign-out offline + kill;
g5m_* — „Моето“ tabs (screenshot bursts), renew / „Удължи всички“ (demo), the year story with animations off;
g5p_* — first / cold start, PSS after a forced GC, the „Моята карта“ widget after the deferred start, idle frames / CPU.
Summary lines per part: <part>/g45-summary.txt.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 52401214379 @ 60fbacc). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| g5u_26 | COMPLETE; part=g5u_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| g5u_36x | COMPLETE; part=g5u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
devRelease 1.2.64 a71e561 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE)
devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE)
app-rel-base.apk 6252838 bytes
app-rel-new.apk 6631052 bytes
helper.apk 25115 bytes
```


### APK size, 1.2.61 against 1.2.58 (same build setup)


## g5u_26

```
part g5u_26; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-28 22:52:45  5003  5003 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## U0. 1.2.64 alone: install, demo reader + member, „Искам да прочета“, a bell (the catalogue opened in the warm-up = the book seen on 1.2.64)
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2747 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-g5u_26-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT g5u_26-base: no hint for the other card at the end of the hub
MEMBER-IN g5u_26-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
CAP g45-g5u_26/u0-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Сряда, 6 януари 2027 г., Чес · Богоявление · Йордановден · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара · Премахни напомнянето
BELL 'Богоявление': now SET; snackbar []; leaf: content-desc="Сряда, 6 януари 2027 г., Честит Йордановден!, след 8 дни" text="Богоявление · Йордановден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен
BELL45 'Богоявление': SET
U0 state 1.2.64: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
U0 want 1.2.64: []; covers 0
CATBOOK base-again [base]: the large book no (result line at y=596 of 2400, after 11 s; shots/w44/cat-base-again.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
## U1. adb install -r of 1.2.65 over it (the same key): still signed in, card, list and bell kept, no crash
U1 adb install -r: Success; now:  versionCode=2002500 minSdk=26 targetSdk=37  versionName=1.2.65-dev 
WHATS-NEW u1-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина…" content-desc=
CHECK 1 hub after the update: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK 1 want after the update: []; covers 0
CHECK 1 bell after the update 'Богоявление': SET
CHECK 1 crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## U2. The large book after the update (1.2.64 had shown it): first opening today → shown; second → not
CATBOOK after-update-1 [new]: the large book yes (result line at y=1171 of 2400, after 10 s; shots/w44/cat-after-update-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK after-update-2 [new]: the large book no (result line at y=596 of 2400, after 9 s; shots/w44/cat-after-update-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 after the update: first yes (expected yes), second no (expected no) → PASS
## U3. The process killed, cold start: still signed in
CHECK 1 after kill + cold start: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
## U4. The next day (the clock +1 day, 10:00): the book once again, then not
CLOCK → 122910002026.00: device Tue Dec 29 10:00:02 UTC 2026
CATBOOK next-day-1 [new]: the large book no (result line at y=596 of 2400, after 10 s; shots/w44/cat-next-day-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK next-day-2 [new]: the large book no (result line at y=596 of 2400, after 9 s; shots/w44/cat-next-day-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 next day: first no (expected yes), second no (expected no) → FAIL
  clock back to network time: Mon Dec 28 23:09:26 UTC 2026
## U5. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“
SIGNOUT45 u5 dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
  network OFF: Active default network: none
SIGNOUT45 u5: confirmed and killed at once (pid now: )
  network ON: Active default network: 103
CHECK 2 after the offline sign-out + kill + start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0 → PASS (signed out)
  once more after a second cold start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0
LOGIN again: no 'Вход' on Моето: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="4 книги в с
CHECK 2 sign in again: HARNESS — the sign-in did not complete
CHECK g5u crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5u_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5u_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1
== MISSING: 0 distinct
== SMALL: 1 distinct
   'Виж публикацията'  [1 screens: u0-bell]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: няма | Първи старт след обновяването | Първи кадър 1232 мс, пълно показване 1796 мс | Студен старт · 10 | Първи кадър: медиана 1143 мс, последен 1143 мс | Пълно показване: медиана 1642 мс, последно 1607 мс | Преди това · Вер
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1232 мс, пълно показване 1796 мс" text="Студен старт · 10" text="Първи кадър: медиана 1143 мс, последен 1143 мс" text="Пълно п
APP W/E lines (pids ['5649', '6790', '6970', '7922', '8315', '8503', '8623', '8793', '9114', '9274', '10668', '11311', '11560', '12568', '12651', '12913', '13391', '13892', '13971', '14146', '14227', '14803']): 352 in 80 groups
      30  E/eglCodecCommon: glUtilsParamSize: unknow param #
      22  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      22  E/ResourceType: Style contains key with bad entry: #
      22  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/BasicSecureTextField: 	at ko#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       7  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/BasicSecureTextField: 	at t#.h(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at fq#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at m#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at tx#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at zh#.c(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at ux#.M#(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at ux#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at i#.c(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at oh#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5649', '6790', '6970', '7922', '8315', '8503', '8623', '8793', '9114', '9274', '10668', '11311', '11560', '12568', '12651', '12913', '13391', '13892', '13971', '14146', '14227', '14803']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 21
   skipped-frames events=21 max=55 total=759
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5u_36x

```
part g5u_36x; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532296 kB; emulation EGL
## U0. 1.2.64 alone: install, demo reader + member, „Искам да прочета“, a bell (the catalogue opened in the warm-up = the book seen on 1.2.64)
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3613 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-g5u_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT g5u_36x-base: no hint for the other card at the end of the hub
MEMBER-IN g5u_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「налична  ·  2014 · книга · за възрастни」)
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「налична  ·  2016 · книга · за възрастни」)
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
CAP g45-g5u_36x/u0-bell: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Сряда, 6 януари 2027 г., Чес · Богоявление · Йордановден · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара · Премахни напомнянето
BELL 'Богоявление': now SET; snackbar []; leaf: content-desc="Сряда, 6 януари 2027 г., Честит Йордановден!, след 8 дни" text="Богоявление · Йордановден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен
BELL45 'Богоявление': SET
U0 state 1.2.64: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
U0 want 1.2.64: []; covers 0
CATBOOK base-again [base]: the large book no (result line at y=661 of 2400, after 12 s; shots/w44/cat-base-again.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
## U1. adb install -r of 1.2.65 over it (the same key): still signed in, card, list and bell kept, no crash
U1 adb install -r: Success; now:  versionCode=2002500 minSdk=26 targetSdk=37  versionName=1.2.65-dev 
WHATS-NEW u1-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина…" content-desc=
CHECK 1 hub after the update: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK 1 want after the update: []; covers 0
CHECK 1 bell after the update 'Богоявление': SET
CHECK 1 crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## U2. The large book after the update (1.2.64 had shown it): first opening today → shown; second → not
CATBOOK after-update-1 [new]: the large book yes (result line at y=1236 of 2400, after 13 s; shots/w44/cat-after-update-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK after-update-2 [new]: the large book no (result line at y=661 of 2400, after 12 s; shots/w44/cat-after-update-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 after the update: first yes (expected yes), second no (expected no) → PASS
## U3. The process killed, cold start: still signed in
CHECK 1 after kill + cold start: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
## U4. The next day (the clock +1 day, 10:00): the book once again, then not
CLOCK → 122910002026.00: device Tue Dec 29 10:00:02 UTC 2026
CATBOOK next-day-1 [new]: the large book no (result line at y=661 of 2400, after 11 s; shots/w44/cat-next-day-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK next-day-2 [new]: the large book no (result line at y=661 of 2400, after 11 s; shots/w44/cat-next-day-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 next day: first no (expected yes), second no (expected no) → FAIL
  clock back to network time: Mon Dec 28 23:14:17 UTC 2026
## U5. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“
SIGNOUT45 u5 dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
  network OFF: Active default network: none
SIGNOUT45 u5: confirmed and killed at once (pid now: )
  network ON: Active default network: 103
CHECK 2 after the offline sign-out + kill + start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0 → PASS (signed out)
  once more after a second cold start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0
LOGIN again: no 'Вход' on Моето: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="4 книги в с
CHECK 2 sign in again: HARNESS — the sign-in did not complete
CHECK g5u crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5u_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5u_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 1 distinct
   View@[303,2297][777,2400]  [1 screens: u0-bell]
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: чака | Първи старт след обновяването | Първи кадър 2788 мс, пълно показване 3084 мс | Студен старт · 10 | Първи кадър: медиана 2171 мс, последен 1669 мс | Пълно показване: медиана 2543 мс, последно 2310 мс | Преди това · Вер
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 2788 мс, пълно показване 3084 мс" text="Студен старт · 10" text="Първи кадър: медиана 2171 мс, последен 1669 мс" text="Пълно п
APP W/E lines (pids ['4503', '6216', '6404', '7391', '7808', '8038', '8180', '8389', '8757', '8936', '10336', '11004', '11337', '12404', '12519', '12807', '13366', '13734', '13837', '14046', '14145', '14725']): 1734 in 125 groups
     452  W/Codec2Client: query -- param skipped: index = #.
     305  W/ColorUtils: expected specified color aspects (#:#:#:#)
     136  W/HWUI: Image decoding logging dropped!
     113  E/MediaCodec: Media Quality Service not found.
     113  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     113  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      22  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      22  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      22  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      22  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      22  W/HWUI: Unknown dataspace #
      22  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      22  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      22  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       7  W/BasicSecureTextField: 	at ko#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=pr#@a#afd#
       6  W/BasicSecureTextField: 	at t#.h(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       5  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void pp#.m()(r#-map-id-bfb#d#bc#f#ba#aa#d
       4  W/BasicSecureTextField: 	at fq#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at m#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at tx#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at zh#.c(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at ux#.M#(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at ux#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4503', '6216', '6404', '7391', '7808', '8038', '8180', '8389', '8757', '8936', '10336', '11004', '11337', '12404', '12519', '12807', '13366', '13734', '13837', '14046', '14145', '14725']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 37
   skipped-frames events=37 max=148 total=1993
== Davey: 80
   davey events=80 max=1414ms median=874ms
== NativeLink: 22
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

