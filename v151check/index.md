# Check of the 1.2.51 candidate 0690d960 (wave32/integ) against 1.2.50 (main 10f56a26)

TEMPORARY check on debug/w30-check of the 1.2.51 candidate 0690d960 (wave32/integ) against release 1.2.50 (main
10f56a26). Built as prodRelease (minified) x86_64 with a throwaway key, package org.chyavorec.app, versionCode 2001100
(1.2.50: 2001000, the same key); devDebug of 0690d960 for the demo sign-in. pixel_6 1080x2400 at 420 dpi, Bulgarian.
No app code is changed. Nothing is sent: no hold, no renewal, no membership application (the „Стани член“ form of
the crawl is filled but not sent); the event bell and „Искам да прочета“ are local only.

- `w32f_26` / `w32f_36x` — crash crawl: the new screens first (`NH` Начало to the end with gfxinfo and the
  „Из галерията“ section, `NQ` every quick action, a gallery photo, „Всички снимки“, `NA` the About story and a card,
  `NP` the four palettes in turn, `NT` the reading thread on the longest article, the site page /history and a short
  article, `NN` Settings › Известия, `NB` „За приложението“ and the creator link), then the crawl of part_w30f.
- `w32t_36x` — tablet 1600x2560 at 320 dpi, landscape: Начало to the end (fast and slow swipes; uiautomator dump
  failures = never idle; gfxinfo), the new screens, rotation of the new screens and of every main screen, portrait.
- `w32s_26` / `w32s_33` / `w32s_36x` — splash: cold starts recorded (screenrecord, every frame with its time) in light
  and dark, at normal speed and with the animator scale 5 (slow motion); a deep link to Контакти / Събития; reduced
  motion; battery saver; the Night palette. `SPLASH` lines: the splash frames, the exit time, luminance per frame
  (FLASH = a frame much brighter / darker than both neighbours), the status bar icons on each pick. Picks in
  `shots/owner/splash/` (`-0-splash`, `-1-25pct`, `-2-50pct`, `-3-75pct`, `-4-landed`, `-5-after`), every frame
  of the window in `frames/splash-*`, sheets in `sheets/splash-*`.
- `w32c_36x` — cold start TotalTime (`am start -W`): 1.2.50 and 1.2.51 alternately (base, new, new, base), each a fresh
  install, then 5 cold starts as installed and 5 after `cmd package compile -m speed-profile -f` (`START` lines).
- `w32l_26` / `w32l_36x` — Lottie: global search for nonsense, Settings › Известия switch on (bell), event bell
  (calendar), „Искам да прочета“ (open book), About horo, the error state offline; recorded, picks at 25 / 50 / 75 %
  of the motion and 0.4 s after it (`shots/owner/lottie/`); then the same with the animator duration scale 0
  (reduced motion: `MOTION … reduced` compares the first changed frame with the one 1 s later).
- `w32o_36x` — owner screenshots (full size, `shots/owner/phone-light*/`): Начало as a guest (greeting, quick actions),
  „Из галерията“, the article and /history with the thread, the About story sections, the palette picker,
  „За приложението“ bottom; the greeting at 09:00 / 14:00 / 20:00 Sofia; the reader signed in with the devDebug demo
  sign-in (greeting with the name, reader quick actions; emulator screenshots).
- `w32n_36x` — the palette „Нощ“ in light and dark (and OLED, font 2.0): Начало, Каталог, book pages, events, Settings.
- `w32u_26` / `w32u_36x` — 1.2.50 with bells, „Искам да прочета“ and the palette Шевица, then `adb install -r` of
  1.2.51: the first launch, the data after it.

Run 2 (w32s_*, w32l_*, w32o_36x, w32n_36x again): in run 1 the frames of the recordings were extracted in passthrough
mode and the image muxer dropped frames with close times, so the frame times (and the picks, the `SPLASH` / `MOTION`
lines) were wrong — now the recording is resampled at a constant 60 fps (30 for Lottie); the reduced-motion verdict is
the length of the motion after the tap (≤ 0.4 s = the final frame at once). The Home search was opened by the
scroll-to-top swipes on API 36 too (the Night Home shots) — the swipes start lower and an open search is closed. The
greeting hours use 16 Dec (17 Dec is a name day: the greeting gives way to it by design). The quick actions are
looked for below a reader's loan card.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 49901234098 @ dc44f1a). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, the rest scaled down; sheets/ = contact sheets. Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w32l_26 | COMPLETE; part=w32l_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w32l_36x | COMPLETE; part=w32l_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32n_36x | COMPLETE; part=w32n_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32o_36x | COMPLETE; part=w32o_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32s_26 | COMPLETE; part=w32s_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w32s_33 | COMPLETE; part=w32s_33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w32s_36x | COMPLETE; part=w32s_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest)
devDebug 1.2.51 0690d96 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key)
1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest)
app-base.apk 4929134 bytes
app-dev.apk 31353771 bytes
app.apk 5088266 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4231018 | 8249208
res | 429630 | 864456
resources.arsc | 348472 | 348472
assets/dexopt | 23083 | 23083
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5774 | 25560
META-INF | 847 | 1288
TOTAL (entries) | 5060815 | 9563011

## w32l_26

```
part w32l_26; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 2565 ms
## L1-normal. Global search for nonsense (the empty search Lottie)
REC lottie-search-empty-normal: FRAMES: 42 recorded frames (0.00–8.98 s) → 284 frames at 30 fps
MOTION search-empty-normal: motion +0.67 … +1.50 s after the tap (0.83 s, 6 changed frames of 284); picks [('25', '+0.87s'), ('mid', '+1.07s'), ('75', '+1.27s'), ('end', '+1.90s')]
L1-normal: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="qqzzxjjwq" 
## L2-normal. Settings › Известия: a notification switched on (the bell rings)
540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 786 checked=true Новини / Нова публикация в сайта
540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1483 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1752 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2049 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-normal: FRAMES: 13 recorded frames (0.00–5.91 s) → 181 frames at 30 fps
MOTION bell-normal: motion +0.70 … +1.37 s after the tap (0.67 s, 6 changed frames of 181); picks [('25', '+0.83s'), ('mid', '+1.03s'), ('75', '+1.20s'), ('end', '+1.77s')]
L2-normal after: 540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 786 checked=true Новини / Нова публикация в сайта;540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-normal. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-normal bell before: off
REC lottie-event-bell-normal: FRAMES: 21 recorded frames (0.00–6.33 s) → 192 frames at 30 fps
MOTION event-bell-normal: motion +0.87 … +1.67 s after the tap (0.80 s, 6 changed frames of 192); picks [('25', '+1.07s'), ('mid', '+1.27s'), ('75', '+1.47s'), ('end', '+2.07s')]
L3-normal after: bell SET; snackbar []
## L4-normal. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-normal: FRAMES: 18 recorded frames (0.00–6.23 s) → 189 frames at 30 fps
MOTION want-normal: motion +1.10 … +1.97 s after the tap (0.87 s, 7 changed frames of 189); picks [('25', '+1.30s'), ('mid', '+1.53s'), ('75', '+1.73s'), ('end', '+2.37s')]
L4-normal after: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
## L5-normal. „За читалището“: the horo (Lottie) above the groups
L5-normal: the heading appears after 18 slow swipes at y=2208
REC lottie-horo-normal: FRAMES: 65 recorded frames (0.00–12.06 s) → 364 frames at 30 fps
MOTION horo-normal: motion +0.77 … +2.17 s after the tap (1.40 s, 12 changed frames of 364); picks [('25', '+1.10s'), ('mid', '+1.47s'), ('75', '+1.80s'), ('end', '+2.57s')]
L5-normal after: 233 1252 | Групи и състави | (42, 1217, 424, 1287)
## L6-normal. The error state offline (a site page not loaded before)
offline: airplane=0
REC lottie-error-normal: FRAMES: 8 recorded frames (0.00–2.57 s) → 80 frames at 30 fps
MOTION error-normal: motion +0.53 … +0.53 s after the tap (0.00 s, 1 changed frames of 80); picks [('25', '+0.53s'), ('mid', '+0.53s'), ('75', '+0.53s'), ('end', '+0.93s')]
L6-normal: text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Фотодокументална изложба" text="Архивни фотографии и документален текст в четири раздела — читалището, стопанският двор (ТКЗС), село Яворец и училището в Яворец." text="1922 Година на&#10;ос
## LR. Reduced motion: animator duration scale 0 — the final frame at once
## L1-reduced. Global search for nonsense (the empty search Lottie)
REC lottie-search-empty-reduced: FRAMES: 29 recorded frames (0.00–8.62 s) → 274 frames at 30 fps
MOTION search-empty-reduced reduced: motion +0.77 … +0.90 s after the tap (0.13 s, 2 changed frames of 274) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.77s'), ('plus0.2s', '+0.97s'), ('end', '+1.30s')]
L1-reduced: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="qqzzxjjwq" 
## L2-reduced. Settings › Известия: a notification switched on (the bell rings)
540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 786 checked=true Новини / Нова публикация в сайта
540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1483 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1752 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2049 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-reduced: FRAMES: 8 recorded frames (0.00–5.87 s) → 178 frames at 30 fps
MOTION bell-reduced reduced: motion +0.60 … +0.87 s after the tap (0.27 s, 3 changed frames of 178) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.60s'), ('plus0.2s', '+0.80s'), ('end', '+1.27s')]
L2-reduced after: 540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 786 checked=true Новини / Нова публикация в сайта;540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-reduced. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-reduced bell before: SET
L3-reduced bell switched off first: off
REC lottie-event-bell-reduced: FRAMES: 8 recorded frames (0.00–5.82 s) → 177 frames at 30 fps
MOTION event-bell-reduced reduced: motion +0.67 … +0.90 s after the tap (0.23 s, 3 changed frames of 177) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.67s'), ('plus0.2s', '+0.87s'), ('end', '+1.30s')]
L3-reduced after: bell SET; snackbar []
## L4-reduced. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-reduced: FRAMES: 7 recorded frames (0.00–5.79 s) → 176 frames at 30 fps
MOTION want-reduced reduced: motion +0.70 … +0.93 s after the tap (0.23 s, 3 changed frames of 176) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.70s'), ('plus0.2s', '+0.90s'), ('end', '+1.33s')]
L4-reduced after: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
## L5-reduced. „За читалището“: the horo (Lottie) above the groups
L5-reduced: the heading appears after 18 slow swipes at y=2172
REC lottie-horo-reduced: FRAMES: 67 recorded frames (0.00–11.96 s) → 360 frames at 30 fps
MOTION horo-reduced reduced: motion +0.77 … +2.17 s after the tap (1.40 s, 12 changed frames of 360) → ANIMATES for 1.40 s; picks [('first', '+0.77s'), ('plus0.2s', '+0.97s'), ('end', '+2.57s')]
L5-reduced after: 233 1266 | Групи и състави | (42, 1231, 424, 1301)
## L9. Summary lines
MOTION search-empty-normal: motion +0.67 … +1.50 s after the tap (0.83 s, 6 changed frames of 284); picks [('25', '+0.87s'), ('mid', '+1.07s'), ('75', '+1.27s'), ('end', '+1.90s')]
MOTION bell-normal: motion +0.70 … +1.37 s after the tap (0.67 s, 6 changed frames of 181); picks [('25', '+0.83s'), ('mid', '+1.03s'), ('75', '+1.20s'), ('end', '+1.77s')]
MOTION event-bell-normal: motion +0.87 … +1.67 s after the tap (0.80 s, 6 changed frames of 192); picks [('25', '+1.07s'), ('mid', '+1.27s'), ('75', '+1.47s'), ('end', '+2.07s')]
MOTION want-normal: motion +1.10 … +1.97 s after the tap (0.87 s, 7 changed frames of 189); picks [('25', '+1.30s'), ('mid', '+1.53s'), ('75', '+1.73s'), ('end', '+2.37s')]
MOTION horo-normal: motion +0.77 … +2.17 s after the tap (1.40 s, 12 changed frames of 364); picks [('25', '+1.10s'), ('mid', '+1.47s'), ('75', '+1.80s'), ('end', '+2.57s')]
MOTION error-normal: motion +0.53 … +0.53 s after the tap (0.00 s, 1 changed frames of 80); picks [('25', '+0.53s'), ('mid', '+0.53s'), ('75', '+0.53s'), ('end', '+0.93s')]
MOTION search-empty-reduced reduced: motion +0.77 … +0.90 s after the tap (0.13 s, 2 changed frames of 274) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.77s'), ('plus0.2s', '+0.97s'), ('end', '+1.30s')]
MOTION bell-reduced reduced: motion +0.60 … +0.87 s after the tap (0.27 s, 3 changed frames of 178) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.60s'), ('plus0.2s', '+0.80s'), ('end', '+1.27s')]
MOTION event-bell-reduced reduced: motion +0.67 … +0.90 s after the tap (0.23 s, 3 changed frames of 177) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.67s'), ('plus0.2s', '+0.87s'), ('end', '+1.30s')]
MOTION want-reduced reduced: motion +0.70 … +0.93 s after the tap (0.23 s, 3 changed frames of 176) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.70s'), ('plus0.2s', '+0.90s'), ('end', '+1.33s')]
MOTION horo-reduced reduced: motion +0.77 … +2.17 s after the tap (1.40 s, 12 changed frames of 360) → ANIMATES for 1.40 s; picks [('first', '+0.77s'), ('plus0.2s', '+0.97s'), ('end', '+2.57s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32l_26 (API 26, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32l_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 31 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: няма | Студен старт · 2 | Първи кадър: медиана 1033 мс, последен 940 мс | Пълно показване: медиана 1260 мс, последно 1394 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: няма" text="Студен старт · 2" text="Първи кадър: медиана 1033 мс, последен 940 мс" text="Пълно показване: медиана 1260 мс, последно 1394 мс" text="Няма записани грешки." content-desc="Назад" 
APP W/E lines (pids ['5368', '8755']): 10 in 5 groups
       3  E/eglCodecCommon: glUtilsParamSize: unknow param #
       2  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       2  E/ResourceType: Style contains key with bad entry: #
       2  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#d#-bca#-#eeb-#f#-bf#c#f#, generation=#)
contact sheets: 32 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5368', '8755']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=44 total=75
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32l_36x

```
part w32l_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 14811 ms
## L1-normal. Global search for nonsense (the empty search Lottie)
REC lottie-search-empty-normal: FRAMES: 34 recorded frames (0.00–8.69 s) → 276 frames at 30 fps
MOTION search-empty-normal: motion +0.53 … +0.53 s after the tap (0.00 s, 1 changed frames of 276); picks [('25', '+0.53s'), ('mid', '+0.53s'), ('75', '+0.53s'), ('end', '+0.93s')]
L1-normal: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="qqzzxjjwq" 
## L2-normal. Settings › Известия: a notification switched on (the bell rings)
540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 851 checked=true Новини / Нова публикация в сайта
540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1548 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1817 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2114 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-normal: FRAMES: 13 recorded frames (0.00–5.68 s) → 175 frames at 30 fps
MOTION bell-normal: motion +0.60 … +0.93 s after the tap (0.33 s, 3 changed frames of 175); picks [('25', '+0.67s'), ('mid', '+0.73s'), ('75', '+0.83s'), ('end', '+1.33s')]
L2-normal after: 540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 851 checked=true Новини / Нова публикация в сайта;540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-normal. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-normal bell before: off
REC lottie-event-bell-normal: FRAMES: 23 recorded frames (0.00–6.58 s) → 201 frames at 30 fps
MOTION event-bell-normal: motion +0.77 … +0.87 s after the tap (0.10 s, 2 changed frames of 201); picks [('25', '+0.77s'), ('mid', '+0.80s'), ('75', '+0.83s'), ('end', '+1.27s')]
L3-normal after: bell SET; snackbar []
## L4-normal. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-normal: FRAMES: 17 recorded frames (0.00–6.33 s) → 195 frames at 30 fps
MOTION want-normal: motion +1.27 … +1.33 s after the tap (0.07 s, 2 changed frames of 195); picks [('25', '+1.27s'), ('mid', '+1.30s'), ('75', '+1.30s'), ('end', '+1.73s')]
L4-normal after: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
## L5-normal. „За читалището“: the horo (Lottie) above the groups
L5-normal: the heading appears after 18 slow swipes at y=2325
REC lottie-horo-normal: FRAMES: 62 recorded frames (0.00–11.40 s) → 345 frames at 30 fps
MOTION horo-normal: motion +0.60 … +2.03 s after the tap (1.43 s, 12 changed frames of 345); picks [('25', '+0.93s'), ('mid', '+1.30s'), ('75', '+1.67s'), ('end', '+2.43s')]
L5-normal after: 233 1586 | Групи и състави | (42, 1551, 425, 1621)
## L6-normal. The error state offline (a site page not loaded before)
offline: airplane=1
REC lottie-error-normal: FRAMES: 9 recorded frames (0.00–8.28 s) → 421 frames at 30 fps
MOTION error-normal: motion +0.53 … +0.53 s after the tap (0.00 s, 1 changed frames of 421); picks [('25', '+0.53s'), ('mid', '+0.53s'), ('75', '+0.53s'), ('end', '+0.93s')]
L6-normal: text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Фотодокументална изложба" text="Архивни фотографии и документален текст в четири раздела — читалището, стопанският двор (ТКЗС), село Яворец и училището в Яворец." text="1922 Година на&#10;ос
## LR. Reduced motion: animator duration scale 0 — the final frame at once
## L1-reduced. Global search for nonsense (the empty search Lottie)
REC lottie-search-empty-reduced: FRAMES: 27 recorded frames (0.00–8.71 s) → 277 frames at 30 fps
MOTION search-empty-reduced reduced: motion +0.57 … +0.70 s after the tap (0.13 s, 2 changed frames of 277) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.57s'), ('plus0.2s', '+0.77s'), ('end', '+1.10s')]
L1-reduced: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="qqzzxjjwq" 
## L2-reduced. Settings › Известия: a notification switched on (the bell rings)
540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 851 checked=true Новини / Нова публикация в сайта
540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1548 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1817 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2114 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-reduced: FRAMES: 9 recorded frames (0.00–5.71 s) → 174 frames at 30 fps
MOTION bell-reduced reduced: motion +0.57 … +0.67 s after the tap (0.10 s, 2 changed frames of 174) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.57s'), ('plus0.2s', '+0.77s'), ('end', '+1.07s')]
L2-reduced after: 540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 851 checked=true Новини / Нова публикация в сайта;540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-reduced. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-reduced bell before: SET
L3-reduced bell switched off first: off
REC lottie-event-bell-reduced: FRAMES: 9 recorded frames (0.00–5.65 s) → 171 frames at 30 fps
MOTION event-bell-reduced reduced: motion +0.57 … +0.90 s after the tap (0.33 s, 3 changed frames of 171) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.57s'), ('plus0.2s', '+0.77s'), ('end', '+1.30s')]
L3-reduced after: bell SET; snackbar []
## L4-reduced. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-reduced: FRAMES: 8 recorded frames (0.00–5.74 s) → 175 frames at 30 fps
MOTION want-reduced reduced: motion +0.87 … +0.93 s after the tap (0.07 s, 2 changed frames of 175) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.87s'), ('plus0.2s', '+1.07s'), ('end', '+1.33s')]
L4-reduced after: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
## L5-reduced. „За читалището“: the horo (Lottie) above the groups
L5-reduced: the heading appears after 18 slow swipes at y=2336
REC lottie-horo-reduced: FRAMES: 59 recorded frames (0.00–13.05 s) → 438 frames at 30 fps
MOTION horo-reduced reduced: motion +0.63 … +2.10 s after the tap (1.47 s, 12 changed frames of 438) → ANIMATES for 1.47 s; picks [('first', '+0.63s'), ('plus0.2s', '+0.83s'), ('end', '+2.50s')]
L5-reduced after: 233 1468 | Групи и състави | (42, 1433, 425, 1503)
## L9. Summary lines
MOTION search-empty-normal: motion +0.53 … +0.53 s after the tap (0.00 s, 1 changed frames of 276); picks [('25', '+0.53s'), ('mid', '+0.53s'), ('75', '+0.53s'), ('end', '+0.93s')]
MOTION bell-normal: motion +0.60 … +0.93 s after the tap (0.33 s, 3 changed frames of 175); picks [('25', '+0.67s'), ('mid', '+0.73s'), ('75', '+0.83s'), ('end', '+1.33s')]
MOTION event-bell-normal: motion +0.77 … +0.87 s after the tap (0.10 s, 2 changed frames of 201); picks [('25', '+0.77s'), ('mid', '+0.80s'), ('75', '+0.83s'), ('end', '+1.27s')]
MOTION want-normal: motion +1.27 … +1.33 s after the tap (0.07 s, 2 changed frames of 195); picks [('25', '+1.27s'), ('mid', '+1.30s'), ('75', '+1.30s'), ('end', '+1.73s')]
MOTION horo-normal: motion +0.60 … +2.03 s after the tap (1.43 s, 12 changed frames of 345); picks [('25', '+0.93s'), ('mid', '+1.30s'), ('75', '+1.67s'), ('end', '+2.43s')]
MOTION error-normal: motion +0.53 … +0.53 s after the tap (0.00 s, 1 changed frames of 421); picks [('25', '+0.53s'), ('mid', '+0.53s'), ('75', '+0.53s'), ('end', '+0.93s')]
MOTION search-empty-reduced reduced: motion +0.57 … +0.70 s after the tap (0.13 s, 2 changed frames of 277) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.57s'), ('plus0.2s', '+0.77s'), ('end', '+1.10s')]
MOTION bell-reduced reduced: motion +0.57 … +0.67 s after the tap (0.10 s, 2 changed frames of 174) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.57s'), ('plus0.2s', '+0.77s'), ('end', '+1.07s')]
MOTION event-bell-reduced reduced: motion +0.57 … +0.90 s after the tap (0.33 s, 3 changed frames of 171) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.57s'), ('plus0.2s', '+0.77s'), ('end', '+1.30s')]
MOTION want-reduced reduced: motion +0.87 … +0.93 s after the tap (0.07 s, 2 changed frames of 175) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.87s'), ('plus0.2s', '+1.07s'), ('end', '+1.33s')]
MOTION horo-reduced reduced: motion +0.63 … +2.10 s after the tap (1.47 s, 12 changed frames of 438) → ANIMATES for 1.47 s; picks [('first', '+0.63s'), ('plus0.2s', '+0.83s'), ('end', '+2.50s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32l_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32l_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 26 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2442 мс, последен 2545 мс | Пълно показване: медиана 2760 мс, последно 3181 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2442 мс, последен 2545 мс" text="Пълно показване: медиана 2760 мс, последно 3181 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4097', '8388']): 360 in 31 groups
     114  W/Codec2Client: query -- param skipped: index = #.
      83  W/ColorUtils: expected specified color aspects (#:#:#:#)
      30  W/HWUI: Image decoding logging dropped!
      29  E/MediaCodec: Media Quality Service not found.
      29  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      29  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       2  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@bbd#a#d
       2  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       2  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       2  W/g.chyavorec.app: Missing inline cache for void u#.u()
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#a#-d#d-#f#-#e#-#b#c#f#, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void zj#.z()(r#-map-id-#b#e#c#b#b#f#c#aca
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object v#.t(java.lang.Object)
       1  E/FrameTracker: force finish cuj, time out: J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       1  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       1  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@d#f#a#
contact sheets: 27 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4097', '8388']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=58 total=369
== Davey: 28
   davey events=28 max=1493ms median=788ms
== NativeLink: 2
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32n_36x

```
part w32n_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4581 ms
PALETTE now: current (under „Палитра“) [Нощ]; selected option ['Нощ']
## N-light. Палитра „Нощ“ (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
OWNER night-light/home-01-top: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и нез
OWNER night-light/home-02-scrolled: front app; content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събития" text="Галерия" text="За читалището" text="Конта
OWNER night-light/catalog-01: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 14.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична  ·  201
OWNER night-light/book-01: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER night-light/book-02-scrolled: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER night-light/book-03-off-shelf: front app; text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" 
OWNER night-light/events-01-list: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="18–23" text="ПТ–СР" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="след 2 дни" text="20" text="НД" 
OWNER night-light/events-02-leaf: front app; content-desc="Петък, 18 декември 2026 г., след 2 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Напомни ми" text="Маршрут" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
OWNER night-light/settings-01-palette: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Нощ" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Нощ" text="Тъмносиньо и виолетово" text="Черно (OLED)" 
OWNER night-light/settings-02-scrolled: front app; text="Палитра" text="Нощ" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Нощ" text="Тъмносиньо и виолетово" text="Черно (OLED)" text="Чисто черен фон в тъмната тема — пести батерия на OLED екрани" text="Цветове от тапета" text="Цветовете на телефона, взети от тапета, вместо тези на читалището — и в
OWNER night-light/more-01: front app; text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" 
OWNER night-light/news-01: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Събитие" text="Библиотека" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="В навечерието на най-светлите празници Народно читалище „Васил Левски – 1922“ – с. Яворец, съвместно с ДГ „Дъга“ – с. Яворец, организир
NIGHT light: FATAL(any process)=0 of the app=0 ANR=0
## N-dark. Палитра „Нощ“ (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0)
OWNER night-dark/home-01-top: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и нез
OWNER night-dark/home-02-scrolled: front app; content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събития" text="Галерия" text="За читалището" text="Конта
OWNER night-dark/catalog-01: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 14.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична  ·  201
OWNER night-dark/book-01: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER night-dark/book-02-scrolled: front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" 
OWNER night-dark/book-03-off-shelf: front app; text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" 
OWNER night-dark/events-01-list: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="Читалище" text="18–23" text="ПТ–СР" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="след 2 дни" text="20" text="НД" 
OWNER night-dark/events-02-leaf: front app; content-desc="Петък, 18 декември 2026 г., след 2 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Напомни ми" text="Маршрут" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
OWNER night-dark/settings-01-palette: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Нощ" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Нощ" text="Тъмносиньо и виолетово" text="Черно (OLED)" 
OWNER night-dark/settings-02-scrolled: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Нощ" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Нощ" text="Тъмносиньо и виолетово" text="Черно (OLED)" 
OWNER night-dark/more-01: front app; text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" text="Стани член" text="Заявление · 2,00 € на година" text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" 
OWNER night-dark/news-01: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Събитие" text="Библиотека" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="В навечерието на най-светлите празници Народно читалище „Васил Левски – 1922“ – с. Яворец, съвместно с ДГ „Дъга“ – с. Яворец, организир
NIGHT dark: FATAL(any process)=0 of the app=0 ANR=0
OWNER night-dark-oled/settings-oled: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Нощ" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Нощ" text="Тъмносиньо и виолетово" text="Черно (OLED)" 
OWNER night-dark-oled/home-oled: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и нез
OWNER night-light-font200/home-01-top: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15.12.2026" text="Коледна магия в Яворец – театър, усмивки и незабравима 
OWNER night-light-font200/settings-01-palette: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Нощ" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Нощ" text="Тъмносиньо и виолетово" text="Черно (OLED)" 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32n_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32n_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2360 мс, последен 2360 мс | Пълно показване: медиана 2997 мс, последно 2997 мс | Насечени кадри по екрани | more: 5,1 % от 39 кадъра · най-бавен 375 мс | CPU време на кадъра (без ви
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2360 мс, последен 2360 мс" text="Пълно показване: медиана 2997 мс, последно 2997 мс" text="Насечени кадри по екрани" text="more: 5,1 %
APP W/E lines (pids ['4209', '7103', '8849', '9014', '9591']): 473 in 29 groups
     147  W/Codec2Client: query -- param skipped: index = #.
     104  W/ColorUtils: expected specified color aspects (#:#:#:#)
      42  W/HWUI: Image decoding logging dropped!
      37  E/MediaCodec: Media Quality Service not found.
      37  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      37  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       5  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       5  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       5  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       5  W/HWUI: Unknown dataspace #
       5  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       5  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@eec#a#c
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       3  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Missing inline cache for void u#.u()
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@bf#dfeb
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void zj#.l()(r#-map-id-#b#e#c#b#b#f#c#aca
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#c#be#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#df#a-#f#-#b#-#f#f-#c#d#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object v#.t(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#c#d#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@#b#cdb
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@fd#
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4209', '7103', '8849', '9014', '9591']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 16
   skipped-frames events=16 max=100 total=747
== Davey: 43
   davey events=43 max=2106ms median=903ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32o_36x

```
part w32o_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4026 ms
## O-phone-light. Owner screenshots (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
OWNER phone-light/home-01-guest-top: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и нез
HOME guest: greeting [text="Добър вечер"] (Sofia 22 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
OWNER phone-light/home-02-guest-scrolled: front app; content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събития" text="Галерия" text="За читалището" text="Конта
OWNER phone-light/home-03-gallery-section: front app; text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="20" text="ДЕК" text="Традиционен народен обичай — Игнажден." text="НАРОДЕН ОБИЧАЙ" text="ГАЛЕРИЯ" text="Из галерията" text="Всички снимки" content-desc="Снимка 1" text="Фотодокументална изложба" text="30 снимки" content-desc="Сградата на читалищет
THREAD article opened https://chyavorec.org/news/chetem-zaedno-madrostta-na-pokoleniyata: front app; content-desc="Четем заедно – мъдростта на поколенията" text="БИБЛИОТЕКА  ·  11 ноември 2026 г." text="Четем заедно – мъдростта на поколенията" text="НЧ „Васил Л
OWNER phone-light/article-0-top: front app; content-desc="Четем заедно – мъдростта на поколенията" text="БИБЛИОТЕКА  ·  11 ноември 2026 г." text="Четем заедно – мъдростта на поколенията" text="НЧ „Васил Левски – 1922“ – с. Яворец се включва в инициативите, посветени на Деня на четенето и Деня на европейските автори с посланието #ReadForReal." text="На 25 ноември 2026 г. от 10:30 ч. в Народно читалище „Васил Левски – 1922
OWNER phone-light/article-2-scrolled: front app; text="НЧ „Васил Левски – 1922“ – с. Яворец се включва в инициативите, посветени на Деня на четенето и Деня на европейските автори с посланието #ReadForReal." text="На 25 ноември 2026 г. от 10:30 ч. в Народно читалище „Васил Левски – 1922“ – с. Яворец ще се проведе литературна среща с участието на хора от третата възраст." text="Инициативата е посветена на силата на книгите, удо
THREAD article after 2 swipes: THREAD: row y=296 (113 dp), drawn 39 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
OWNER phone-light/article-4-scrolled: front app; text="Участниците ще имат възможност да споделят своите любими автори и книги, да разкажат за произведенията, оставили следа в живота им, и да си припомнят незабравими литературни моменти." text="Специално внимание ще бъде отделено на личните истории и спомените, свързани с книгите – онези произведения, които са вдъхновявали, учили и давали надежда през годините." text="Чрез та
THREAD article after 4 swipes: THREAD: none found under the top bar
OWNER phone-light/article-9-end: front app; text="Участниците ще имат възможност да споделят своите любими автори и книги, да разкажат за произведенията, оставили следа в живота им, и да си припомнят незабравими литературни моменти." text="Специално внимание ще бъде отделено на личните истории и спомените, свързани с книгите – онези произведения, които са вдъхновявали, учили и давали надежда през годините." text="Чрез та
THREAD article at the end: THREAD: none found under the top bar
THREAD article top: THREAD: none found under the top bar (expected none at the top)
THREAD sitepage-history opened https://chyavorec.org/history: front app; text="Над 100 години история" text="Пазители на духа и паметта" text="Народно читалище „Васил Левски – 1922“ е едно от най-старите средища на просвета и култура
OWNER phone-light/sitepage-history-0-top: front app; text="Над 100 години история" text="Пазители на духа и паметта" text="Народно читалище „Васил Левски – 1922“ е едно от най-старите средища на просвета и култура в с. Яворец. Неговата история минава през две войни, периоди на прекъсване и възстановяване, доброволен труд на цяло село — и днес продължава да живее като общностен и информационен център." content-desc="Историческа сн
OWNER phone-light/sitepage-history-2-scrolled: front app; content-desc="Историческа снимка на читалището" text="Историческа снимка на читалището" text="Читалищната сграда — архивна снимка" text="Първите читалища не били само библиотеки — техните членове обсъждали културни, стопански и обществени въпроси, важни за цялата общност." text="Из историята на читалищното дело в Яворец" text="Читалището е наречено в чест на Васил Левски — имет
THREAD sitepage-history after 2 swipes: THREAD: row y=296 (113 dp), drawn 5 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
OWNER phone-light/sitepage-history-4-scrolled: front app; text="Из историята на читалищното дело в Яворец" text="Читалището е наречено в чест на Васил Левски — името, избрано от самите основатели след успеха на едноименната театрална пиеса, поставена от младежите на селото." text="Зараждането — театралният кръжец на учениците (1900 г.)" text="Идеята за читалище в Яворец се ражда сред младежта. Яворски ученици, учещи в Севлиевската гим
THREAD sitepage-history after 4 swipes: THREAD: row y=296 (113 dp), drawn 9 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
OWNER phone-light/sitepage-history-9-end: front app; text="Годините на прехода след 1989 г. са изпитание — субсидиите намаляват, а дейността на читалището за период остава предимно библиотечна. Въпреки трудностите, общността не позволява вратите да се затворят." text="В следващите десетилетия читалището постепенно възражда и разширява дейността си отвъд библиотеката — фолклорни групи, танцов клуб и нови формати на културен живот 
THREAD sitepage-history at the end: THREAD: row y=296 (113 dp), drawn 46 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
THREAD sitepage-history top: THREAD: none found under the top bar (expected none at the top)
ABOUT about opened: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител на образованието, културата и народната традиция в с. Яворец 
OWNER phone-light/about-01-hero: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител на образованието, културата и народната традиция в с. Яворец от 1922 година до днес." text="1922" text="Година на основаване" text="104" text
OWNER phone-light/about-02-history: front app; text="7200+" text="Тома в библиотеката" text="2" text="Активни групи" text="ИСТОРИЯ" text="Пътят ни през годините" text="Народно читалище „Васил Левски – 1922“ е едно от най-старите средища на просвета и култура в с. Яворец. Неговата история минава през две войни, периоди на прекъсване и възстановяване, доброволен труд на цяло село — и днес продължава да живее като общностен и 
OWNER phone-light/about-04-groups-horo: front app; content-desc="Сградата на читалището в Яворец" text="ИЗ АРХИВА" text="Фотодокументална изложба" text="Архивни фотографии и документален текст в четири раздела — читалището, стопанският двор (ТКЗС), село Яворец и училището в Яворец." text="САМОДЕЙНОСТ" text="Групи и състави" content-desc="Фолклорна група Явор — групова снимка" text="Фолклорна група „Явор“" text="Фолклорната груп
OWNER phone-light/about-05-clubs: front app; text="Детски и младежки сценичен ансамбъл към НЧ „Васил Левски – 1922“, основан с вярата, че изкуството и сцената могат да формират характера и да вдъхновяват младите таланти на Яворец." text="ОБЩНОСТ" text="Клубове и кръжоци" text="Читалището е дом на общностния живот. Нашите клубове и кръжоци обединяват хора от всички възрасти около общи интереси, творчество и взаимопомощ — з
OWNER phone-light/about-06-achievements: front app; content-desc="Кръжок Твори и рисувай" text="КРЪЖОК" text="„Твори и рисувай“ — съвместен кръжок с ДГ „Дъга“" text="Читалището и Детска градина „Дъга“, с. Яворец работят съвместно в рамките на специален кръжок, насочен към най-малките жители на Яворец." text="Прочети цялата страница" text="УСПЕХИ" text="С какво се гордеем" text="100-годишен юбилей" text="През 2022 г. отбелязахме 
OWNER phone-light/about-07-projects: front app; text="Регионални участия" text="Представяне на читалището на регионални детски прегледи и общински тържества из Габровска област." text="Сценичен ансамбъл „Яворски хлапета“" text="ПРОЕКТИ" text="Реализирани проекти" content-desc="ИТ оборудване" text="ПРОЕКТ 01 · БИБЛИОТЕКА" text="Програма „Глобални библиотеки“" text="Програма „Глоб@лни библиотеки – България“ е национална инициа
OWNER phone-light/about-09-bottom: front app; content-desc="Проект – представяне" text="ПРОЕКТ 03 · ДИГИТАЛИЗАЦИЯ · НПВУ" text="„Изграждане на мрежа от дигитални клубове“" text="НЧ „Васил Левски – 1922“ реализира проект „Равен достъп до дигитални умения и учене през целия живот“ с регистрационен номер BG-RRP-1.024-0402-C01, финансиран от Министерство на труда и социалната политика по Националния план за…" text="МТСП · Наци
ABOUT about: 37 swipes; sections seen: 02-history 04-groups-horo 05-clubs 06-achievements 07-projects; bottom: content-desc="Проект – представяне" text="ПРОЕКТ 03 · ДИГИТАЛИЗАЦИЯ · НПВУ" text="„Изграждане на мрежа от дигитални клубове“" text="НЧ „Васил Левски – 1922“ реализира проект „Равен достъп до дигитални умения и учене през целия живот“ с регистрационен номер BG-RRP-1.024-0402-C01, финансиран от Минист
OWNER phone-light/settings-01-palette-picker: front app; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" text="Яворец" text="Яворец" text="Злато и жито" text="Левски" text="Зелено и сребро" text="Шевица" text="Червено, черно и слонова кост" text="Нощ" text="Тъмносиньо и виолетово" text="Черно (OLED)" 
## NB-owner. „За приложението“: the bottom with the creator logo and phdigital.eu; the link (1.2.51)
OWNER phone-light/owner-appabout-bottom: front app; text="Новини, събития, снимки, документи и страници — направо от данните, които публикува сайтът chyavorec.org. Библиотечният каталог — от публичния каталог на системата InvLib, която библиотеката използва. Нищо не се въвежда два пъти: служителите поддържат съдържанието само в сайта и в InvLib." text="Поверителност" text="Без реклами, без проследяване, без анализ на поведението
APPABOUT owner bottom: phdigital.eu text absent; link node [content-desc="Създател: phdigital.eu — отвори сайта"] clickable 540 2094 | Създател: phdigital.eu — отвори сайта | (63, 1914, 1017, 2274) 
APPABOUT owner tap on the creator link @ 540 2094: front now com.android.chrome/org.chromium.chrome.browser.firstrun.FirstRunActivity; intent: 12-16 21:07:31.519   620  1958 I ActivityTaskManager: START u0 {act=android.intent.action.VIEW dat=https://phdigital.eu/... xflg=0x4 cmp=com.android.chrome/com.google.android.apps.chrome.IntentDispatcher (has extras)} with LAUNCH_MULTIPLE from uid 10216 (sr=10 12-16 21:07:31.520  1007  1046 V WindowManagerShell: Transition requested (#17): android.os.BinderProxy@e5de3c TransitionRequestInfo { type = OPEN, triggerTask = TaskInfo{userId=0 taskId=8 effectiveUid=10216 displayId=0 isRunning=true baseIntent=Intent { act=a 
APPABOUT owner: FATAL(any process)=0 of the app=0 ANR=0
## O-H. The greeting at 09:00, 14:00 and 20:00 on 16 Dec (Europe/Sofia; run 1 used 17 Dec, a name day — the greeting gives way to it by design): device clock moved
timezone → Europe/Sofia: prop Europe/Sofia; device Wed 2026-12-16 23:07 EET
TZ: Wed 2026-12-16 23:07:55 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Dec 16 09:00:02 EET 2026
OWNER phone-light/home-hello-0900: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" text="Няма интернет връзка. Показваме последно наличните данни." text="Последна синхронизация: току-що" content-desc="Последни но
HOME at-0900: greeting [text="Добро утро"] (Sofia 09 h → expected „Добро утро…“); quick actions [ → MIXED / partial]
device date now: Wed Dec 16 14:00:02 EET 2026
OWNER phone-light/home-hello-1400: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незаб
HOME at-1400: greeting [text="Добър ден"] (Sofia 14 h → expected „Добър ден…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
device date now: Wed Dec 16 20:00:02 EET 2026
OWNER phone-light/home-hello-2000: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 20 ноември 2026 г." text="Деня на християнското семейство" text="Събития"
HOME at-2000: greeting [text="Добър вечер"] (Sofia 20 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-12-16 18:01 UTC
device date now: Wed Dec 16 21:11:18 UTC 2026
## O-R. The reader signed in (devDebug of 0690d960, demo sign-in DEMO-0001)
installed: devDebug 1.2.51 0690d96 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.51-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3097 ms
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1943 enabled=true class=android.view.View bounds=(63, 1875, 1017, 2012); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[495,1917][586,1970]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
OWNER phone-light-reader/home-04-reader-top (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="По
HOME reader: greeting [text="Добър вечер, Демо"] (Sofia 23 h → expected „Добър вечер…“); quick actions [ → MIXED / partial]
OWNER phone-light-reader/home-05b-reader-quick-actions (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="По
OWNER phone-light-reader/home-05-reader-scrolled (emulator screenshot): front app; content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, 
OWNER phone-dark-reader/home-06-reader-top-dark (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="16 декември 2026 г. · Св. прор. Агей. Св. мч
HOME reader-dark: greeting [text="Добър вечер, Демо"] (Sofia 23 h → expected „Добър вечер…“); quick actions [ → MIXED / partial]
OWNER phone-dark-reader/home-07-reader-quick-actions-dark (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="16 декември 2026 г. · Св. прор. Агей. Св. мч
## NQ-reader. Quick actions on Начало → where they lead (1.2.51)
QA reader gallery photo @ 352 1002 → content-desc="Снимка 1 от 30" content-desc="Затвори" text="1 / 30" content-desc="Сподели" content-desc="Отвори в сайта" ; text="1 / 30"
QA reader „Всички снимки“ → text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
QA reader: FATAL(any process)=0 of the app=0 ANR=0
OWNER: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32o_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32o_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2674 мс, последен 2270 мс | Пълно показване: медиана 3226 мс, последно 2979 мс | Топъл старт · 4 | Първи кадър: медиана 440 мс, последен 471 мс | Насечени кадри по екрани | more: 5,
DIAG SCREEN (scrolled): text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2674 мс, последен 2270 мс" text="Пълно показване: медиана 3226 мс, последно 2979 мс" text="Топъл старт · 4" text="Първи кадър: медиана 440 мс, последен 471 мс" text="Насечени кадри по екрани" text="more: 5,5 % от 73 кадъра · най-бавен 248 мс" text="CPU време на кадъра (без видеокартата): средно 225 мс, най-бавен 607 мс" text="about: 3,8 % от 52 кадъра · най-бавен 189 мс" text="CPU време на кадъра (без видеокартата): средно 212 мс, най-бавен 360 мс" text="article: 1,0 % от 196 кадъра · най-бавен 452 мс" text="CPU време на кадъра (без видеокартата): средно 235 мс, най-бавен 715 мс" text="home:
APP W/E lines (pids ['4087', '9183', '9764', '10161', '10640', '10892', '11938', '12331']): 1421 in 138 groups
     376  W/Codec2Client: query -- param skipped: index = #.
     267  W/ColorUtils: expected specified color aspects (#:#:#:#)
     111  W/HWUI: Image decoding logging dropped!
      94  E/MediaCodec: Media Quality Service not found.
      94  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      66  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      28  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      16  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      16  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      16  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      11  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      11  W/HWUI: Unknown dataspace #
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       8  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       8  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       8  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#ad#a#
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#
       5  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       4  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4087', '9183', '9764', '10161', '10640']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 19
   skipped-frames events=19 max=118 total=990
== Davey: 38
   davey events=38 max=2429ms median=936ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32s_26

```
part w32s_26; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1757 ms
HOME splash-ready: greeting [text="Добър вечер"] (Sofia 22 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
## S-light-1x. Cold start with the screen recorded (1.2.51, API 26, animator scale 1, night no)
REC splash-light-1x: FRAMES: 57 recorded frames (0.00–9.00 s) → 91 frames at 10 fps
S-light-1x launch: Status: ok TotalTime: 1247 WaitTime: 1272 
S-light-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-light-1x: 91 frames; splash-like frames 23–34 (1.10 s on screen); the exit from 3.40 s; frames in the 320 ms flight window: 8; luminance there [240, 240, 172, 170, 170, 170, 181, 181]; FLASH: none
SPLASH splash-light-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 121, 5220 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 121, 5220 px)] | 2-50pct@+0.100s [bg 247, DARK icons (mean 121, 5220 px)] | 3-75pct@+0.200s [bg 247, DARK icons (mean 121, 5220 px)] | 4-landed@+0.300s [bg 247, DARK icons (mean 121, 5220 px)] | 5-after@+0.900s [bg 247, DARK icons (mean 121, 5225 px)]
S-light-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-5x. Cold start with the screen recorded (1.2.51, API 26, animator scale 5, night no)
REC splash-light-5x: FRAMES: 114 recorded frames (0.00–16.89 s) → 170 frames at 10 fps
S-light-5x launch: Status: ok TotalTime: 1479 WaitTime: 1491 
S-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-light-5x: 170 frames; splash-like frames 42–43 (0.10 s on screen); the exit from 4.30 s; frames in the 1600 ms flight window: 21; luminance there [238, 238, 223, 224, 208, 208, 208, 208, 188, 187, 187, 187, 187, 187, 187, 187, 187, 187, 187, 187, 187]; FLASH: none
SPLASH splash-light-5x picks: 0-splash@+0.000s [bg 200, LIGHT icons (mean 252, 3455 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 197, 4093 px)] | 2-50pct@+0.800s [bg 247, no icons found] | 3-75pct@+1.200s [bg 247, no icons found] | 4-landed@+1.600s [bg 247, no icons found] | 5-after@+2.200s [bg 247, no icons found]
S-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-1x-b. Cold start with the screen recorded (1.2.51, API 26, animator scale 1, night no)
REC splash-light-1x-b: FRAMES: 56 recorded frames (0.00–8.84 s) → 89 frames at 10 fps
S-light-1x-b launch: Status: ok TotalTime: 1606 WaitTime: 1613 
S-light-1x-b then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-light-1x-b: 89 frames; splash-like frames 23–37 (1.40 s on screen); the exit from 3.70 s; frames in the 320 ms flight window: 8; luminance there [240, 240, 172, 172, 170, 177, 177, 182]; FLASH: none
SPLASH splash-light-1x-b picks: 0-splash@+0.000s [bg 247, DARK icons (mean 121, 5109 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 121, 5109 px)] | 2-50pct@+0.100s [bg 247, DARK icons (mean 121, 5109 px)] | 3-75pct@+0.200s [bg 247, DARK icons (mean 121, 5109 px)] | 4-landed@+0.300s [bg 247, DARK icons (mean 121, 5109 px)] | 5-after@+0.900s [bg 247, DARK icons (mean 121, 5113 px)]
S-light-1x-b: FATAL(any process)=0 of the app=0 ANR=0
## S-D. Dark theme
THEME (in-app, API 26) → yes
## S-dark-1x. Cold start with the screen recorded (1.2.51, API 26, animator scale 1, night no)
REC splash-dark-1x: FRAMES: 57 recorded frames (0.00–8.94 s) → 91 frames at 10 fps
S-dark-1x launch: Status: ok TotalTime: 1363 WaitTime: 1383 
S-dark-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-dark-1x: 91 frames; splash-like frames 23–34 (1.10 s on screen); the exit from 3.40 s; frames in the 320 ms flight window: 8; luminance there [240, 240, 31, 31, 34, 34, 51, 53]; FLASH: none
SPLASH splash-dark-1x picks: 0-splash@+0.000s [bg 247, no icons found] | 1-25pct@+0.000s [bg 247, no icons found] | 2-50pct@+0.100s [bg 19, LIGHT icons (mean 198, 5834 px)] | 3-75pct@+0.200s [bg 19, LIGHT icons (mean 198, 5834 px)] | 4-landed@+0.300s [bg 19, LIGHT icons (mean 197, 5872 px)] | 5-after@+0.900s [bg 19, LIGHT icons (mean 198, 5837 px)]
S-dark-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-dark-5x. Cold start with the screen recorded (1.2.51, API 26, animator scale 5, night no)
REC splash-dark-5x: FRAMES: 114 recorded frames (0.00–16.85 s) → 170 frames at 10 fps
S-dark-5x launch: Status: ok TotalTime: 1556 WaitTime: 1569 
S-dark-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-dark-5x: no splash-like frame found (170 frames); luminance [141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 209, 226, 231, 162, 36, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 52, 50, 45, 41, 40, 42, 43, 44, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45]
S-dark-5x: FATAL(any process)=0 of the app=0 ANR=0
THEME (in-app, API 26) → no
## S-link-kontakti-1x. Cold start with the screen recorded (1.2.51, API 26, animator scale 1, night no)
REC splash-link-kontakti-1x: FRAMES: 33 recorded frames (0.00–5.55 s) → 56 frames at 10 fps
S-link-kontakti-1x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok Activity: org.chyavorec.app/.MainActivity ThisTime: 1394 TotalTime: 139
S-link-kontakti-1x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: 
SPLASH splash-link-kontakti-1x: 56 frames; splash-like frames 23–35 (1.20 s on screen); the exit from 3.50 s; frames in the 320 ms flight window: 8; luminance there [240, 240, 235, 235, 237, 237, 237, 237]; FLASH: none
SPLASH splash-link-kontakti-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 121, 5071 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 121, 5071 px)] | 2-50pct@+0.100s [bg 247, DARK icons (mean 121, 5071 px)] | 3-75pct@+0.200s [bg 247, DARK icons (mean 121, 5071 px)] | 4-landed@+0.300s [bg 247, DARK icons (mean 121, 5071 px)] | 5-after@+0.900s [bg 247, DARK icons (mean 121, 5071 px)]
S-link-kontakti-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-kontakti-5x. Cold start with the screen recorded (1.2.51, API 26, animator scale 5, night no)
REC splash-link-kontakti-5x: FRAMES: 65 recorded frames (0.00–15.50 s) → 156 frames at 10 fps
S-link-kontakti-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok Activity: org.chyavorec.app/.MainActivity ThisTime: 1355 TotalTime: 135
S-link-kontakti-5x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: 
SPLASH splash-link-kontakti-5x: no splash-like frame found (156 frames); luminance [141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 194, 209, 229, 237, 237, 236, 239, 235, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 232, 231]
S-link-kontakti-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-events-5x. Cold start with the screen recorded (1.2.51, API 26, animator scale 5, night no)
REC splash-link-events-5x: FRAMES: 73 recorded frames (0.00–15.61 s) → 157 frames at 10 fps
S-link-events-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... pkg=org.chyavorec.app } Status: ok Activity: org.chyavorec.app/.MainActivity ThisTime: 1597 TotalTime: 1597 WaitTime: 16
S-link-events-5x then: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; bars: 
SPLASH splash-link-events-5x: 157 frames; splash-like frames 42–43 (0.10 s on screen); the exit from 4.30 s; frames in the 1600 ms flight window: 21; luminance there [233, 233, 237, 236, 236, 236, 234, 234, 234, 234, 234, 234, 234, 234, 234, 235, 234, 234, 232, 232, 229]; FLASH: none
SPLASH splash-link-events-5x picks: 0-splash@+0.000s [bg 149, LIGHT icons (mean 246, 4269 px)] | 1-25pct@+0.400s [bg 200, LIGHT icons (mean 252, 3363 px)] | 2-50pct@+0.800s [bg 247, no icons found] | 3-75pct@+1.200s [bg 247, no icons found] | 4-landed@+1.600s [bg 247, no icons found] | 5-after@+2.200s [bg 247, no icons found]
S-link-events-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-R. Reduced motion
REC splash-reduced: FRAMES: 15 recorded frames (0.00–3.49 s) → 36 frames at 10 fps
SPLASH splash-reduced: 36 frames; splash-like frames 16–26 (1.00 s on screen); the exit from 2.60 s; frames in the 320 ms flight window: 8; luminance there [234, 234, 227, 227, 227, 169, 169, 169]; FLASH: none
SPLASH splash-reduced picks: 0-splash@+0.000s [bg 247, DARK icons (mean 120, 5066 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 120, 5066 px)] | 2-50pct@+0.100s [bg 247, DARK icons (mean 120, 5071 px)] | 3-75pct@+0.200s [bg 247, DARK icons (mean 120, 5071 px)] | 4-landed@+0.300s [bg 247, DARK icons (mean 120, 5071 px)] | 5-after@+0.900s [bg 247, DARK icons (mean 120, 5071 px)]
S-R: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE on: low_power=1; mIsPowered=false mLowPowerModeEnabled=true 
## S-powersave-1x. Cold start with the screen recorded (1.2.51, API 26, animator scale 1, night no)
REC splash-powersave-1x: FRAMES: 23 recorded frames (0.00–4.60 s) → 47 frames at 10 fps
S-powersave-1x launch: Status: ok TotalTime: 944 WaitTime: 953 
S-powersave-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-powersave-1x: 47 frames; splash-like frames 17–26 (0.90 s on screen); the exit from 2.60 s; frames in the 320 ms flight window: 8; luminance there [227, 227, 224, 224, 165, 165, 164, 164]; FLASH: none
SPLASH splash-powersave-1x picks: 0-splash@+0.000s [bg 76, LIGHT icons (mean 210, 5008 px)] | 1-25pct@+0.000s [bg 76, LIGHT icons (mean 210, 5008 px)] | 2-50pct@+0.100s [bg 76, LIGHT icons (mean 210, 5008 px)] | 3-75pct@+0.200s [bg 76, LIGHT icons (mean 210, 5008 px)] | 4-landed@+0.300s [bg 76, LIGHT icons (mean 210, 5008 px)] | 5-after@+0.900s [bg 76, LIGHT icons (mean 210, 5008 px)]
S-powersave-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-powersave-5x. Cold start with the screen recorded (1.2.51, API 26, animator scale 5, night no)
REC splash-powersave-5x: FRAMES: 86 recorded frames (0.00–13.86 s) → 139 frames at 10 fps
S-powersave-5x launch: Status: ok TotalTime: 965 WaitTime: 988 
S-powersave-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-powersave-5x: 139 frames; splash-like frames 17–27 (1.00 s on screen); the exit from 2.70 s; frames in the 1600 ms flight window: 21; luminance there [227, 227, 224, 224, 166, 166, 165, 170, 170, 181, 183, 183, 182, 182, 181, 181, 181, 181, 180, 180, 180]; FLASH: none
SPLASH splash-powersave-5x picks: 0-splash@+0.000s [bg 76, LIGHT icons (mean 210, 5008 px)] | 1-25pct@+0.400s [bg 76, LIGHT icons (mean 210, 5008 px)] | 2-50pct@+0.800s [bg 76, LIGHT icons (mean 210, 5008 px)] | 3-75pct@+1.200s [bg 76, LIGHT icons (mean 210, 5008 px)] | 4-landed@+1.600s [bg 76, LIGHT icons (mean 210, 5008 px)] | 5-after@+2.200s [bg 76, LIGHT icons (mean 210, 5008 px)]
S-powersave-5x: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE off: low_power=0; mIsPowered=true mLowPowerModeEnabled=false 
## S-night-light-5x. Cold start with the screen recorded (1.2.51, API 26, animator scale 5, night no)
REC splash-night-light-5x: FRAMES: 115 recorded frames (0.00–16.82 s) → 169 frames at 10 fps
S-night-light-5x launch: Status: ok TotalTime: 1298 WaitTime: 1304 
S-night-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-night-light-5x: no splash-like frame found (169 frames); luminance [141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 141, 143, 200, 200, 202, 190, 189, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 188, 184, 182, 175, 174, 175, 175, 176, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177]
S-night-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32s_26 (API 26, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32s_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: няма | Студен старт · 17 | Първи кадър: медиана 1202 мс, последен 1152 мс | Пълно показване: медиана 1527 мс, последно 1595 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: няма" text="Студен старт · 17" text="Първи кадър: медиана 1202 мс, последен 1152 мс" text="Пълно показване: медиана 1527 мс, последно 1595 мс" text="Няма записани грешки." content-desc="Назад
APP W/E lines (pids ['5334', '6148', '6261', '6480', '6736', '7049', '7539', '7683', '7902', '8451', '8589', '8816', '9084', '9321', '9475', '9660', '10177']): 75 in 6 groups
      19  E/eglCodecCommon: glUtilsParamSize: unknow param #
      17  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      17  E/ResourceType: Style contains key with bad entry: #
      17  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/ImageReader_JNI: Unable to acquire a buffer item, very likely client tried to acquire more than maxImages buffers
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#c#a#-ba#-#bc-#-a#c#a#, generation=#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5334', '6148', '6261', '6480', '6736', '7049', '7539', '7683', '7902', '8451', '8589', '8816', '9084', '9321', '9475', '9660', '10177']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 18
   skipped-frames events=18 max=59 total=751
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32s_33

```
part w32s_33; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4042 ms
HOME splash-ready: greeting [text="Добър вечер"] (Sofia 23 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
## S-light-1x. Cold start with the screen recorded (1.2.51, API 33, animator scale 1, night no)
REC splash-light-1x: FRAMES: 22 recorded frames (0.00–4.61 s) → 47 frames at 10 fps
S-light-1x launch: Status: ok LaunchState: COLD TotalTime: 4952 WaitTime: 4954 
S-light-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-1x: 47 frames; splash-like frames 32–46 (1.40 s on screen); the exit from 4.60 s; frames in the 320 ms flight window: 2; luminance there [240, 240]; FLASH: none
SPLASH splash-light-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 112, 1150 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 112, 1150 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 112, 1150 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 112, 1150 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 112, 1150 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 112, 1150 px)]
S-light-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-5x. Cold start with the screen recorded (1.2.51, API 33, animator scale 5, night no)
REC splash-light-5x: FRAMES: 37 recorded frames (0.00–10.17 s) → 113 frames at 10 fps
S-light-5x launch: Status: ok LaunchState: COLD TotalTime: 5682 WaitTime: 5687 
S-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-5x: 113 frames; splash-like frames 33–112 (7.90 s on screen); the exit from 11.20 s; frames in the 1600 ms flight window: 2; luminance there [242, 242]; FLASH: none
SPLASH splash-light-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 112, 1148 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 112, 1148 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 112, 1148 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 112, 1148 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 112, 1148 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 112, 1148 px)]
S-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-1x-b. Cold start with the screen recorded (1.2.51, API 33, animator scale 1, night no)
REC splash-light-1x-b: FRAMES: 22 recorded frames (0.00–4.42 s) → 45 frames at 10 fps
S-light-1x-b launch: Status: ok LaunchState: COLD TotalTime: 4401 WaitTime: 4404 
S-light-1x-b then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-1x-b: 45 frames; splash-like frames 30–44 (1.40 s on screen); the exit from 4.40 s; frames in the 320 ms flight window: 1; luminance there [240]; FLASH: none
SPLASH splash-light-1x-b picks: 0-splash@+0.000s [bg 247, DARK icons (mean 113, 1140 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 113, 1140 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 113, 1140 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 113, 1140 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 113, 1140 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 113, 1140 px)]
S-light-1x-b: FATAL(any process)=0 of the app=0 ANR=0
## S-D. Dark theme
## S-dark-1x. Cold start with the screen recorded (1.2.51, API 33, animator scale 1, night yes)
REC splash-dark-1x: FRAMES: 34 recorded frames (0.00–8.38 s) → 85 frames at 10 fps
S-dark-1x launch: Status: ok LaunchState: COLD TotalTime: 2426 WaitTime: 2428 
S-dark-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-dark-1x: 85 frames; splash-like frames 28–63 (3.50 s on screen); the exit from 6.30 s; frames in the 320 ms flight window: 8; luminance there [25, 25, 39, 51, 51, 51, 51, 51]; FLASH: none
SPLASH splash-dark-1x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 227, 1199 px)] | 1-25pct@+0.000s [bg 19, LIGHT icons (mean 227, 1199 px)] | 2-50pct@+0.100s [bg 19, LIGHT icons (mean 227, 1200 px)] | 3-75pct@+0.200s [bg 19, LIGHT icons (mean 174, 1938 px)] | 4-landed@+0.300s [bg 19, LIGHT icons (mean 174, 1938 px)] | 5-after@+0.900s [bg 19, LIGHT icons (mean 167, 2118 px)]
S-dark-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-dark-5x. Cold start with the screen recorded (1.2.51, API 33, animator scale 5, night yes)
REC splash-dark-5x: FRAMES: 66 recorded frames (0.00–15.01 s) → 153 frames at 10 fps
S-dark-5x launch: Status: ok LaunchState: COLD TotalTime: 3832 WaitTime: 3843 
S-dark-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-dark-5x: 153 frames; splash-like frames 37–80 (4.30 s on screen); the exit from 8.00 s; frames in the 1600 ms flight window: 21; luminance there [27, 27, 30, 30, 38, 38, 38, 46, 46, 46, 46, 53, 53, 53, 53, 52, 52, 52, 52, 52, 52]; FLASH: none
SPLASH splash-dark-5x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 227, 1200 px)] | 1-25pct@+0.400s [bg 19, LIGHT icons (mean 227, 1200 px)] | 2-50pct@+0.800s [bg 19, LIGHT icons (mean 165, 1996 px)] | 3-75pct@+1.200s [bg 19, LIGHT icons (mean 162, 2224 px)] | 4-landed@+1.600s [bg 19, LIGHT icons (mean 143, 3003 px)] | 5-after@+2.200s [bg 19, LIGHT icons (mean 148, 2752 px)]
S-dark-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-kontakti-1x. Cold start with the screen recorded (1.2.51, API 33, animator scale 1, night no)
REC splash-link-kontakti-1x: FRAMES: 25 recorded frames (0.00–4.77 s) → 50 frames at 10 fps
S-link-kontakti-1x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 
S-link-kontakti-1x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-kontakti-1x: 50 frames; splash-like frames 23–49 (2.60 s on screen); the exit from 4.90 s; frames in the 320 ms flight window: 1; luminance there [240]; FLASH: none
SPLASH splash-link-kontakti-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 111, 1103 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 111, 1103 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 111, 1103 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 111, 1103 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 111, 1103 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 111, 1103 px)]
S-link-kontakti-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-kontakti-5x. Cold start with the screen recorded (1.2.51, API 33, animator scale 5, night no)
REC splash-link-kontakti-5x: FRAMES: 34 recorded frames (0.00–9.50 s) → 105 frames at 10 fps
S-link-kontakti-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 
S-link-kontakti-5x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-kontakti-5x: 105 frames; splash-like frames 69–104 (3.50 s on screen); the exit from 10.40 s; frames in the 1600 ms flight window: 2; luminance there [240, 240]; FLASH: none
SPLASH splash-link-kontakti-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 112, 1127 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 112, 1127 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 112, 1127 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 112, 1127 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 112, 1127 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 112, 1127 px)]
S-link-kontakti-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-events-5x. Cold start with the screen recorded (1.2.51, API 33, animator scale 5, night no)
REC splash-link-events-5x: FRAMES: 49 recorded frames (0.00–14.06 s) → 142 frames at 10 fps
S-link-events-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... pkg=org.chyavorec.app } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 6332 WaitTime:
S-link-events-5x then: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-events-5x: 142 frames; splash-like frames 39–136 (9.70 s on screen); the exit from 13.60 s; frames in the 1600 ms flight window: 7; luminance there [240, 240, 247, 247, 247, 239, 238]; FLASH: none
SPLASH splash-link-events-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 112, 1123 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 112, 1123 px)] | 2-50pct@+0.500s [bg 247, DARK icons (mean 112, 1123 px)] | 3-75pct@+0.500s [bg 247, DARK icons (mean 112, 1123 px)] | 4-landed@+0.500s [bg 247, DARK icons (mean 112, 1123 px)] | 5-after@+0.500s [bg 247, DARK icons (mean 112, 1123 px)]
S-link-events-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-R. Reduced motion
REC splash-reduced: FRAMES: 28 recorded frames (0.00–6.41 s) → 65 frames at 10 fps
SPLASH splash-reduced: 65 frames; splash-like frames 27–54 (2.70 s on screen); the exit from 5.40 s; frames in the 320 ms flight window: 7; luminance there [240, 247, 247, 247, 247, 193, 193]; FLASH: -0.100s (247→175→240)
SPLASH splash-reduced picks: 0-splash@+0.000s [bg 247, DARK icons (mean 112, 1112 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 112, 1112 px)] | 2-50pct@+0.100s [bg 247, DARK icons (mean 112, 1112 px)] | 3-75pct@+0.200s [bg 247, DARK icons (mean 112, 1112 px)] | 4-landed@+0.300s [bg 247, DARK icons (mean 112, 1112 px)] | 5-after@+0.900s [bg 247, DARK icons (mean 112, 1112 px)]
S-R: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE on: low_power=1; mIsPowered=false mIsPowered=false 
## S-powersave-1x. Cold start with the screen recorded (1.2.51, API 33, animator scale 1, night no)
REC splash-powersave-1x: FRAMES: 31 recorded frames (0.00–7.33 s) → 76 frames at 10 fps
S-powersave-1x launch: Status: ok LaunchState: COLD TotalTime: 2337 WaitTime: 2354 
S-powersave-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-powersave-1x: 76 frames; splash-like frames 26–62 (3.60 s on screen); the exit from 6.20 s; frames in the 320 ms flight window: 7; luminance there [25, 19, 19, 19, 19, 49, 52]; FLASH: none
SPLASH splash-powersave-1x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 215, 1198 px)] | 1-25pct@+0.000s [bg 19, LIGHT icons (mean 215, 1198 px)] | 2-50pct@+0.100s [bg 19, LIGHT icons (mean 215, 1198 px)] | 3-75pct@+0.200s [bg 19, LIGHT icons (mean 215, 1198 px)] | 4-landed@+0.300s [bg 19, LIGHT icons (mean 215, 1198 px)] | 5-after@+0.900s [bg 19, LIGHT icons (mean 186, 1560 px)]
S-powersave-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-powersave-5x. Cold start with the screen recorded (1.2.51, API 33, animator scale 5, night no)
REC splash-powersave-5x: FRAMES: 75 recorded frames (0.00–16.76 s) → 169 frames at 10 fps
S-powersave-5x launch: Status: ok LaunchState: COLD TotalTime: 3898 WaitTime: 3978 
S-powersave-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-powersave-5x: 169 frames; splash-like frames 36–74 (3.80 s on screen); the exit from 7.40 s; frames in the 1600 ms flight window: 20; luminance there [25, 39, 39, 43, 43, 43, 43, 47, 50, 50, 51, 51, 51, 51, 51, 51, 51, 51, 52, 52]; FLASH: none
SPLASH splash-powersave-5x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 215, 1179 px)] | 1-25pct@+0.400s [bg 19, LIGHT icons (mean 184, 1501 px)] | 2-50pct@+0.800s [bg 19, LIGHT icons (mean 185, 1536 px)] | 3-75pct@+1.200s [bg 19, LIGHT icons (mean 185, 1536 px)] | 4-landed@+1.600s [bg 19, LIGHT icons (mean 185, 1537 px)] | 5-after@+2.200s [bg 19, LIGHT icons (mean 185, 1542 px)]
S-powersave-5x: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE off: low_power=0; mIsPowered=true mIsPowered=true 
## S-night-light-5x. Cold start with the screen recorded (1.2.51, API 33, animator scale 5, night no)
REC splash-night-light-5x: FRAMES: 52 recorded frames (0.00–13.96 s) → 140 frames at 10 fps
S-night-light-5x launch: Status: ok LaunchState: COLD TotalTime: 6234 WaitTime: 6240 
S-night-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-night-light-5x: 140 frames; splash-like frames 38–137 (9.90 s on screen); the exit from 13.70 s; frames in the 1600 ms flight window: 4; luminance there [240, 240, 234, 230]; FLASH: none
SPLASH splash-night-light-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 112, 1102 px)] | 1-25pct@+0.200s [bg 247, DARK icons (mean 112, 1102 px)] | 2-50pct@+0.200s [bg 247, DARK icons (mean 112, 1102 px)] | 3-75pct@+0.200s [bg 247, DARK icons (mean 112, 1102 px)] | 4-landed@+0.200s [bg 247, DARK icons (mean 112, 1102 px)] | 5-after@+0.200s [bg 247, DARK icons (mean 112, 1102 px)]
S-night-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32s_33 (API 33, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32s_33 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 18 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 17 | Първи кадър: медиана 3929 мс, последен 5955 мс | Пълно показване: медиана 4886 мс, последно 6754 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 17" text="Първи кадър: медиана 3929 мс, последен 5955 мс" text="Пълно показване: медиана 4886 мс, последно 6754 мс" text="Няма записани грешки." content-desc="Назад
APP W/E lines (pids ['5286', '6552', '6989', '7760', '8121', '8731', '8954', '9137', '9381', '9769', '9993', '10258', '10526', '10778', '10994', '11223', '11823']): 153 in 11 groups
      19  W/Parcel: Expecting binder but got null!
      17  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      17  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, kabylake, default
      17  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  W/OpenGLRenderer: Failed to initialize #-# format, error = EGL_SUCCESS
      17  W/Gralloc4: allocator #.x is not supported
      17  E/OpenGLRenderer: Unable to match the desired swap behavior.
      15  W/System: A resource failed to call release. 
      14  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  E/FrameEvents: updateAcquireFence: Did not find frame.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ad#-e#-#-#de-a#c#c#a#f#, generation=#)
contact sheets: 19 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5286', '6552', '6989', '7760', '8121', '8731', '8954', '9137', '9381', '9769', '9993', '10258', '10526', '10778', '10994', '11223', '11823']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 77
   skipped-frames events=77 max=298 total=5842
== Davey: 136
   davey events=136 max=6511ms median=1033ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32s_36x

```
part w32s_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 7565 ms
HOME splash-ready: greeting [text="Добър вечер"] (Sofia 23 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
## S-light-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-light-1x: FRAMES: 24 recorded frames (0.00–5.14 s) → 54 frames at 10 fps
S-light-1x launch: Status: ok LaunchState: COLD TotalTime: 3208 WaitTime: 3208 
S-light-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-1x: 54 frames; splash-like frames 29–53 (2.40 s on screen); the exit from 5.30 s; frames in the 320 ms flight window: 2; luminance there [240, 240]; FLASH: none
SPLASH splash-light-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 110, 1151 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 110, 1151 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 110, 1151 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 110, 1151 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 110, 1151 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 110, 1151 px)]
S-light-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-light-5x: FRAMES: 49 recorded frames (0.00–13.69 s) → 138 frames at 10 fps
S-light-5x launch: Status: ok LaunchState: COLD TotalTime: 4478 WaitTime: 4516 
S-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-5x: 138 frames; splash-like frames 40–89 (4.90 s on screen); the exit from 8.90 s; frames in the 1600 ms flight window: 21; luminance there [240, 240, 232, 232, 232, 221, 221, 214, 214, 214, 214, 214, 198, 196, 196, 196, 196, 196, 196, 196, 196]; FLASH: none
SPLASH splash-light-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 110, 1103 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 110, 1103 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 110, 1103 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 110, 1103 px)] | 4-landed@+1.600s [bg 247, DARK icons (mean 110, 1103 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 110, 1106 px)]
S-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-1x-b. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-light-1x-b: FRAMES: 28 recorded frames (0.00–6.18 s) → 63 frames at 10 fps
S-light-1x-b launch: Status: ok LaunchState: COLD TotalTime: 3030 WaitTime: 3166 
S-light-1x-b then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-1x-b: 63 frames; splash-like frames 29–62 (3.30 s on screen); the exit from 6.20 s; frames in the 320 ms flight window: 1; luminance there [240]; FLASH: none
SPLASH splash-light-1x-b picks: 0-splash@+0.000s [bg 247, DARK icons (mean 110, 1103 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 110, 1103 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 110, 1103 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 110, 1103 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 110, 1103 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 110, 1103 px)]
S-light-1x-b: FATAL(any process)=0 of the app=0 ANR=0
## S-D. Dark theme
## S-dark-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night yes)
REC splash-dark-1x: FRAMES: 27 recorded frames (0.00–6.06 s) → 62 frames at 10 fps
S-dark-1x launch: Status: ok LaunchState: COLD TotalTime: 2750 WaitTime: 2913 
S-dark-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-dark-1x: 62 frames; splash-like frames 29–60 (3.10 s on screen); the exit from 6.00 s; frames in the 320 ms flight window: 3; luminance there [25, 25, 30]; FLASH: none
SPLASH splash-dark-1x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 231, 1214 px)] | 1-25pct@+0.000s [bg 19, LIGHT icons (mean 231, 1214 px)] | 2-50pct@+0.100s [bg 19, LIGHT icons (mean 198, 1577 px)] | 3-75pct@+0.100s [bg 19, LIGHT icons (mean 198, 1577 px)] | 4-landed@+0.100s [bg 19, LIGHT icons (mean 198, 1577 px)] | 5-after@+0.100s [bg 19, LIGHT icons (mean 198, 1577 px)]
S-dark-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-dark-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night yes)
REC splash-dark-5x: FRAMES: 59 recorded frames (0.00–14.44 s) → 145 frames at 10 fps
S-dark-5x launch: Status: ok LaunchState: COLD TotalTime: 3775 WaitTime: 3795 
S-dark-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-dark-5x: 145 frames; splash-like frames 34–104 (7.00 s on screen); the exit from 10.40 s; frames in the 1600 ms flight window: 21; luminance there [25, 25, 35, 53, 53, 53, 53, 53, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52]; FLASH: none
SPLASH splash-dark-5x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 230, 1204 px)] | 1-25pct@+0.400s [bg 19, LIGHT icons (mean 156, 2494 px)] | 2-50pct@+0.800s [bg 19, LIGHT icons (mean 139, 3382 px)] | 3-75pct@+1.200s [bg 19, LIGHT icons (mean 139, 3429 px)] | 4-landed@+1.600s [bg 19, LIGHT icons (mean 143, 3077 px)] | 5-after@+2.200s [bg 19, LIGHT icons (mean 144, 3048 px)]
S-dark-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-kontakti-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-link-kontakti-1x: FRAMES: 33 recorded frames (0.00–5.80 s) → 60 frames at 10 fps
S-link-kontakti-1x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 
S-link-kontakti-1x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-kontakti-1x: 60 frames; splash-like frames 21–59 (3.80 s on screen); the exit from 5.90 s; frames in the 320 ms flight window: 1; luminance there [240]; FLASH: none
SPLASH splash-link-kontakti-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 110, 1135 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 110, 1135 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 110, 1135 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 110, 1135 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 110, 1135 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 110, 1135 px)]
S-link-kontakti-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-kontakti-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-link-kontakti-5x: FRAMES: 38 recorded frames (0.00–7.84 s) → 80 frames at 10 fps
S-link-kontakti-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 
S-link-kontakti-5x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-kontakti-5x: 80 frames; splash-like frames 31–68 (3.70 s on screen); the exit from 6.80 s; frames in the 1600 ms flight window: 13; luminance there [240, 239, 239, 239, 239, 239, 238, 238, 238, 238, 238, 238, 238]; FLASH: none
SPLASH splash-link-kontakti-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 111, 1124 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 111, 1124 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 111, 1124 px)] | 3-75pct@+1.100s [bg 247, DARK icons (mean 111, 1124 px)] | 4-landed@+1.100s [bg 247, DARK icons (mean 111, 1124 px)] | 5-after@+1.100s [bg 247, DARK icons (mean 111, 1124 px)]
S-link-kontakti-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-events-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-link-events-5x: FRAMES: 51 recorded frames (0.00–11.11 s) → 113 frames at 10 fps
S-link-events-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... pkg=org.chyavorec.app } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 3950 WaitTime:
S-link-events-5x then: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-events-5x: 113 frames; splash-like frames 33–74 (4.10 s on screen); the exit from 7.40 s; frames in the 1600 ms flight window: 20; luminance there [240, 239, 239, 240, 240, 240, 240, 240, 239, 239, 239, 239, 240, 240, 240, 240, 240, 240, 239, 236]; FLASH: none
SPLASH splash-link-events-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 110, 1107 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 110, 1107 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 110, 1107 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 110, 1107 px)] | 4-landed@+1.600s [bg 247, DARK icons (mean 110, 1107 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 110, 1107 px)]
S-link-events-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-R. Reduced motion
REC splash-reduced: FRAMES: 24 recorded frames (0.00–4.83 s) → 51 frames at 10 fps
SPLASH splash-reduced: 51 frames; splash-like frames 24–50 (2.60 s on screen); the exit from 5.00 s; frames in the 320 ms flight window: 2; luminance there [240, 240]; FLASH: none
SPLASH splash-reduced picks: 0-splash@+0.000s [bg 247, DARK icons (mean 110, 1106 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 110, 1106 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 110, 1106 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 110, 1106 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 110, 1106 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 110, 1106 px)]
S-R: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE on: low_power=1; mIsPowered=false mIsPowered=false 
## S-powersave-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-powersave-1x: FRAMES: 32 recorded frames (0.00–7.19 s) → 74 frames at 10 fps
S-powersave-1x launch: Status: ok LaunchState: COLD TotalTime: 1922 WaitTime: 1924 
S-powersave-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-powersave-1x: 74 frames; splash-like frames 24–58 (3.40 s on screen); the exit from 5.80 s; frames in the 320 ms flight window: 8; luminance there [25, 25, 19, 19, 19, 19, 19, 19]; FLASH: none
SPLASH splash-powersave-1x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 226, 1202 px)] | 1-25pct@+0.000s [bg 19, LIGHT icons (mean 226, 1202 px)] | 2-50pct@+0.100s [bg 19, LIGHT icons (mean 226, 1202 px)] | 3-75pct@+0.200s [bg 19, LIGHT icons (mean 226, 1202 px)] | 4-landed@+0.300s [bg 19, LIGHT icons (mean 226, 1202 px)] | 5-after@+0.900s [bg 19, LIGHT icons (mean 194, 1567 px)]
S-powersave-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-powersave-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-powersave-5x: FRAMES: 68 recorded frames (0.00–16.48 s) → 166 frames at 10 fps
S-powersave-5x launch: Status: ok LaunchState: COLD TotalTime: 3939 WaitTime: 3991 
S-powersave-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: 
SPLASH splash-powersave-5x: 166 frames; splash-like frames 31–79 (4.80 s on screen); the exit from 7.90 s; frames in the 1600 ms flight window: 20; luminance there [25, 31, 31, 31, 31, 34, 34, 34, 34, 34, 34, 34, 34, 34, 51, 51, 51, 52, 52, 52]; FLASH: none
SPLASH splash-powersave-5x picks: 0-splash@+0.000s [bg 19, LIGHT icons (mean 225, 1230 px)] | 1-25pct@+0.400s [bg 19, LIGHT icons (mean 193, 1568 px)] | 2-50pct@+0.800s [bg 19, LIGHT icons (mean 194, 1586 px)] | 3-75pct@+1.200s [bg 19, LIGHT icons (mean 194, 1586 px)] | 4-landed@+1.600s [bg 19, LIGHT icons (mean 194, 1593 px)] | 5-after@+2.200s [bg 19, LIGHT icons (mean 194, 1593 px)]
S-powersave-5x: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE off: low_power=0; mIsPowered=true mIsPowered=true 
## S-night-light-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-night-light-5x: FRAMES: 57 recorded frames (0.00–13.39 s) → 135 frames at 10 fps
S-night-light-5x launch: Status: ok LaunchState: COLD TotalTime: 4315 WaitTime: 4316 
S-night-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-night-light-5x: 135 frames; splash-like frames 37–87 (5.00 s on screen); the exit from 8.70 s; frames in the 1600 ms flight window: 21; luminance there [240, 240, 232, 232, 232, 226, 226, 219, 219, 219, 219, 209, 197, 197, 197, 194, 194, 194, 194, 194, 194]; FLASH: none
SPLASH splash-night-light-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 110, 1136 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 110, 1136 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 110, 1136 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 110, 1136 px)] | 4-landed@+1.600s [bg 247, DARK icons (mean 110, 1136 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 109, 1139 px)]
S-night-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32s_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32s_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 21 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 17 | Първи кадър: медиана 2988 мс, последен 4019 мс | Пълно показване: медиана 3833 мс, последно 4735 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 17" text="Първи кадър: медиана 2988 мс, последен 4019 мс" text="Пълно показване: медиана 3833 мс, последно 4735 мс" text="Няма записани грешки." content-desc="Назад
APP W/E lines (pids ['3928', '5244', '5529', '5888', '6215', '6577', '6813', '7021', '7284', '7542', '7723', '8001', '8295', '8523', '8757', '9000', '9598']): 1118 in 29 groups
     337  W/Codec2Client: query -- param skipped: index = #.
     253  W/ColorUtils: expected specified color aspects (#:#:#:#)
      97  W/HWUI: Image decoding logging dropped!
      86  E/MediaCodec: Media Quality Service not found.
      86  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      86  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      17  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      17  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      17  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      17  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      17  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      17  W/HWUI: Unknown dataspace #
      17  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#faa#f#
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#d#c#
       5  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#c#
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@fa#c#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@ce#e#
       2  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#c#c#-#f#-#-a#eb-#a#b#a#f, generation=#)
       1  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object v#.t(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@d#bf#
       1  W/g.chyavorec.app: Long monitor contention with owner binder:#_# (#) at boolean android.os.MessageQueue.enqueueMessageLegacy(andr
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@f#d
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at g# t#.a(java.lang.Object, tg#, m#)(r#-map
contact sheets: 22 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3928', '5244', '5529', '5888', '6215', '6577', '6813', '7021', '7284', '7542', '7723', '8001', '8295', '8523', '8757', '9000', '9598']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 67
   skipped-frames events=67 max=207 total=3125
== Davey: 199
   davey events=199 max=2382ms median=884ms
== NativeLink: 16
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

