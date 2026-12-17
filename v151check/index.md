# Check of the 1.2.51 candidate 0690d960 (wave32/integ) against 1.2.50 (main 10f56a26)

## Results (pass / fail, with the evidence)

Candidate 0690d960 built as 1.2.51 (versionCode 2001100); 1.2.50 = 10f56a26 (2001000), the same throwaway key. Runs:
49894189804 (run 1: w32c, w32f_*, w32u_*), 49901234098 (run 2: w32n, w32o, w32s_26, w32s_33), 49981883326 (run 3:
w32s_36x, w32t_36x, w32r_36x), 49989733753 (run 4: w32e_36x, w32l_*). Each folder holds the last run of that part.
Note: run 1 published after run 2 and put its older copies of seven parts back; commit 5854a1d restored run 2's.

### Crashes and ANRs (app process)

| part | API | what | FATAL of the app | ANR of the app | other |
|---|---|---|---|---|---|
| w32f_26 | 26 | crawl: new screens + 53 targets, catalogue, book, events, gallery, misc, join (not sent), scanner, search | 0 | 0 | — |
| w32f_36x | 36 | the same, 53 targets | 0 | 0 | — |
| w32t_36x | 36 tablet | landscape Home to the end ×2, new screens, 4 palettes, rotation of 25 screens, portrait | 0 | 0 | 1 ANR of gms.persistent |
| w32s_26 / w32s_33 / w32s_36x / w32e_36x | 26 / 33 / 36 | ~50 cold starts recorded | 0 | 0 | — |
| w32c_36x | 36 | 20 + 20 cold starts | 0 | 0 | — |
| w32l_26 / w32l_36x | 26 / 36 | Lottie, normal and reduced motion | 0 | 0 | — |
| w32o_36x / w32r_36x / w32n_36x | 36 | owner sets, reader, Night | 0 | 0 | — |
| w32u_26 / w32u_36x | 26 / 36 | upgrade 1.2.50 → 1.2.51 | 0 | 0 | 3 ANR of gms.persistent (u36x) |

No app crash, so nothing to retrace (every crashes.txt is empty or holds only the gms ANR).

### A. Crash crawl — PASS
- 0 crashes / 0 ANRs of the app in every part (table). New screens on both phones (`NH`, `NQ`, `NA`, `NP`, `NT`, `NB`
  in w32f_*): Home scrolled to the end in 8 swipes, no uiautomator dump failure; the 4 guest quick actions open Новини ›
  Календар, Галерия, За читалището, Контакти; gallery photo → viewer „1 / 9“, „Всички снимки“ → albums; About story to
  the end and from Още; palettes Яворец → Левски → Шевица → Нощ → Яворец (each marked selected); „За приложението“.
- Tablet 1600x2560 / 320 dpi landscape (w32t_36x, run 3): Начало to the end in 13 fast swipes (62 s) and 60 slow
  swipes, 0 dump failures (the screen idles — the Robolectric problem does not occur), no ANR; the „Из галерията“
  section seen; rotation land/port/land on 25 screens incl. Home top/end, About, article, /history, palette picker →
  no crash. gfxinfo shows ~98 % janky frames, as for every screen on this software-GPU emulator — not a measure.

### B. Splash — PASS (with one note)
- Flight to the header logo, light: API 36 `w32s_36x/frames/splash-light-5x`, `sheets/splash-light-5x` (run 2 picks in
  `shots/owner/splash/splash-light-5x-*`), API 33 `w32s_33/.../splash-light-5x-*`, API 26 `w32s_26/frames/splash-light-5x`.
  Dark: API 36 `w32s_36x/shots/owner/splash/splash-dark-5x-*` and `-dark-5x-b-*` (run 3), API 33 `w32s_33/frames/splash-dark-5x`.
  The emblem travels on a straight line to the header logo; while it flies the header logo is not drawn (no double
  logo); landing on the spot. FLASH (luminance jump in one frame): none in any 30/60 fps recording. Status bar icons:
  dark on cream (light), light on ink (dark) before, during and after (`SPLASH … picks` lines; dumpsys LIGHT_STATUS_BARS).
- Fade: deep links /kontakti and /events (26/33/36), the app's own notification / widget entry (OpenLink +
  `deep_link` messages / events / my/loans) and the scan shortcut (`w32e_36x`), reduced motion (animator scale 0, a
  near-instant swap), battery saver (Android 16 also switches to dark) — the logo fades in place, no flight.
- Note (API 26, in-app dark theme): Android 8 has no system dark mode, so the splash is cream and the Home is dark — a
  hard cream → dark switch with no flight (`w32s_26/frames/splash-dark-1x`). Expected for Android < 10.
- Harness: API 36 device screenrecord stopped writing frames after the first change; run 3 used the emulator recorder.

### Cold start (TotalTime of am start -W, API 36, ms; w32c_36x)
| round | as installed (median of 5) | after speed-profile (median of 5) |
|---|---|---|
| 1.2.50 round 1 | 2564 | 2115 |
| 1.2.51 round 1 | 2072 | 2226 |
| 1.2.51 round 2 | 1912 | 2156 |
| 1.2.50 round 2 | 2129 | 2047 |
| all 10, 1.2.50 / 1.2.51 | 2248 / 1944 | 2109 / 2191 |
No regression beyond the emulator noise (±300 ms between rounds of the same build).

### C. Lottie — PASS
Picks in `w32l_26/shots/owner/lottie/` and `w32l_36x/shots/owner/lottie/` (`-25`, `-mid`, `-75`, `-end`; reduced:
`-first`, `-plus0.2s`, `-end`), frames in `frames/lottie-*`.
- Empty search (API 26 mid/end: magnifier drawn over a row of cross-stitches), Известия bell (rings on switch-on,
  API 36 frames tilt then settle), event bell → calendar snackbar (API 26 mid/end), „Искам да прочета“ → open book
  (API 26 and 36), error state offline (/dostapnost: cloud + wifi), horo (end frame `w32o_36x/.../about-04-groups-horo.jpg`).
- Reduced motion: the motion after the tap is ≤ 0.3 s on every snackbar / bell / search (`MOTION … reduced` lines): the
  final frame at once. No hold, renewal or membership application was sent.

### D. Night palette — PASS
`w32n_36x/shots/owner/night-light/`, `night-dark/` (+ `night-dark-oled/`, `night-light-font200/`): Home, catalogue,
book pages, events list and leaf, Settings picker, Още, Новини.

### E. Owner screenshots — `w32o_36x/shots/owner/phone-light/`, `w32r_36x/shots/owner/phone-*-reader/`
Home guest (greeting + Събития / Галерия / За читалището / Контакти), greeting at 09 / 14 / 20 h („Добро утро“ /
„Добър ден“ / „Добър вечер“), „Из галерията“ (1 large + 2 small), article and /history with the thread, About story
sections, palette picker, „За приложението“ with the creator logo and phdigital.eu (the tap opens
https://phdigital.eu in the browser); reader via the devDebug demo sign-in: „Добро утро, Демо“ / „Добър вечер, Демо“
and Моите книги / Читателска карта / Искам да прочета / Контакти.

### F. Upgrade 1.2.50 → 1.2.51 — PASS
w32u_26 / w32u_36x: first launch without crash; bells on Игнажден and Силивистри still SET (UI, DB, WorkManager),
„Искам да прочета“ 2 books, palette Шевица kept; greeting and guest quick actions on the first screen.

### Found
- The horo starts when the first pixels of it enter the screen; at a normal scroll it has finished before it is fully
  visible (every recording shows it complete while half off-screen).
- Empty search: the Lottie magnifier plus the static magnifier badge on its circle — two magnifiers side by side
  (`search-empty-normal-end.jpg`); the error state has the same badge over the Lottie cloud.
- Night palette: the tear-off calendar header of an event leaf stays burgundy (`night-*/events-02-leaf.jpg`).
- On 17 Dec (a name day) the guest greeting gives way to the name-day card, by design (tablet run).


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

Run 3 (w32s_36x, w32l_36x, w32t_36x, w32r_36x): on API 36 the device's screenrecord stopped writing frames soon after
the first change (run 2: no snackbar in the Lottie picks, most 1× splash exits missing), so API 36 records with the
emulator's own recorder (`REC … (emu)`); the splash recordings use 30 fps (run 2 inherited 10 fps from w26.sh); more
dark cold starts on API 36 and the notification / widget entry (OpenLink with `deep_link`). The tablet again: run 1's
scroll-to-top opened the Home search there too, and Още's list is the left pane (Settings was not reached). `w32r_36x`
— the reader's Home with the quick actions on the screen.

Run 4 (w32e_36x, w32l_26, w32l_36x): `w32e_36x` — cold starts through the entry of the app's own notifications and
widget (OpenLink with the action org.chyavorec.app.action.OPEN_LINK and `deep_link` messages / events / my/loans; run 3
left the action out, so the link was ignored) and the launcher shortcut (scan), Начало as the control. Lottie: the
search types a word with results first („книга“), then the nonsense is recorded; the horo is recorded on the swipe
after its heading first shows; the error state on a page not opened before (/dostapnost, offline).

## Runs and parts

debug/w30-check (runs in runs.txt, latest 49989733753 @ 51788bd). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, the rest scaled down; sheets/ = contact sheets. Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w32c_36x | COMPLETE; part=w32c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32e_36x | COMPLETE; part=w32e_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32f_26 | COMPLETE; part=w32f_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w32f_36x | COMPLETE; part=w32f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32l_26 | COMPLETE; part=w32l_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w32l_36x | COMPLETE; part=w32l_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32n_36x | COMPLETE; part=w32n_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32o_36x | COMPLETE; part=w32o_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32r_36x | COMPLETE; part=w32r_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32s_26 | COMPLETE; part=w32s_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w32s_33 | COMPLETE; part=w32s_33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| w32s_36x | COMPLETE; part=w32s_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32t_36x | COMPLETE; part=w32t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w32u_26 | COMPLETE; part=w32u_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w32u_36x | COMPLETE; part=w32u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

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

## w32c_36x

```
part w32c_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134;  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=2224ms median=2564ms max=2955ms  all=[2955, 2564, 2611, 2273, 2224]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=2082ms median=2115ms max=2185ms  all=[2103, 2082, 2115, 2185, 2152]  states=['COLD']
## C-new-1. 1.2.51 0690d96 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266;  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=1860ms median=2072ms max=2299ms  all=[1922, 2072, 2299, 1860, 2278]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=2059ms median=2226ms max=3317ms  all=[2091, 2059, 2366, 3317, 2226]  states=['COLD']
## C-new-2. 1.2.51 0690d96 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266;  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=1678ms median=1912ms max=2086ms  all=[1965, 1801, 1678, 1912, 2086]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=1989ms median=2156ms max=2506ms  all=[2356, 2506, 2156, 1989, 2131]  states=['COLD']
## C-base-2. 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134;  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=1997ms median=2129ms max=2347ms  all=[1997, 2146, 2129, 2347, 2118]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=1802ms median=2047ms max=2192ms  all=[2047, 2159, 2046, 2192, 1802]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms)
START base-installed-all n=10 min=1997ms median=2248ms max=2955ms  all=[2955, 2564, 2611, 2273, 2224, 1997, 2146, 2129, 2347, 2118]  states=['COLD']
START new-installed-all  n=10 min=1678ms median=1944ms max=2299ms  all=[1922, 2072, 2299, 1860, 2278, 1965, 1801, 1678, 1912, 2086]  states=['COLD']
START base-sp-all        n=10 min=1802ms median=2109ms max=2192ms  all=[2103, 2082, 2115, 2185, 2152, 2047, 2159, 2046, 2192, 1802]  states=['COLD']
START new-sp-all         n=10 min=1989ms median=2191ms max=3317ms  all=[2091, 2059, 2366, 3317, 2226, 2356, 2506, 2156, 1989, 2131]  states=['COLD']
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32c_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32c_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.50 (2001000) | Профил: компилиран | Студен старт · 14 | Първи кадър: медиана 1786 мс, последен 1468 мс | Пълно показване: медиана 2090 мс, последно 1560 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.50 (2001000)" text="Профил: компилиран" text="Студен старт · 14" text="Първи кадър: медиана 1786 мс, последен 1468 мс" text="Пълно показване: медиана 2090 мс, последно 1560 мс" text="Няма записани грешки." content-desc=
APP W/E lines (pids ['4325', '5243', '5648', '5971', '6051', '6123', '6261', '6338', '6429', '6499', '6581', '6682', '6753', '6826', '7080', '7383', '7569', '7657', '7729', '7801', '7875', '7947', '8044', '8116', '8188', '8259', '8348', '8420', '8655', '8961', '9098', '9169', '9240', '9311', '9381', '9451', '9545', '9619', '9689', '9761', '9833', '9902', '10134', '10416', '10564', '10634', '10701', '10770', '10841', '10910', '11002', '11085', '11153', '11222', '11295', '11385']): 3123 in 42 groups
     956  W/Codec2Client: query -- param skipped: index = #.
     668  W/ColorUtils: expected specified color aspects (#:#:#:#)
     298  W/HWUI: Image decoding logging dropped!
     239  E/MediaCodec: Media Quality Service not found.
     239  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     239  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      56  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      56  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      56  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      56  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      56  W/HWUI: Unknown dataspace #
      56  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      56  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#c#
       8  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=h#@#a#e#
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=h#@a#f#fc
       6  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=h#@#d#ef
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#ff#e
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#d
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=h#@#da
       3  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@bfb#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=h#@cf#a#f#
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object l#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=h#@a#b#ce
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4325', '5243', '5648', '5971', '6051', '6123', '6261', '6338', '6429', '6499', '6581', '6682', '6753', '6826', '7080', '7383', '7569', '7657', '7729', '7801', '7875', '7947', '8044', '8116', '8188', '8259', '8348', '8420', '8655', '8961', '9098', '9169', '9240', '9311', '9381', '9451', '9545', '9619', '9689', '9761', '9833', '9902', '10134', '10416', '10564', '10634', '10701', '10770', '10841', '10910', '11002', '11085', '11153', '11222', '11295', '11385']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 78
   skipped-frames events=78 max=142 total=3859
== Davey: 160
   davey events=160 max=2445ms median=972ms
== NativeLink: 56
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32e_36x

```
part w32e_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15982 MB RAM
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
first-install catalogue results after 4131 ms
## S-notif-messages-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-notif-messages-5x (emu): FRAMES: 250 recorded frames (0.00–17.00 s) → 511 frames at 30 fps
S-notif-messages-5x launch: Starting: Intent { act=org.chyavorec.app.action.OPEN_LINK cmp=org.chyavorec.app/.OpenLink (has extras) } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 6174 WaitTime
S-notif-messages-5x then: front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc=; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-notif-messages-5x: 511 frames; splash-like frames 150–406 (8.53 s on screen); the exit from 13.53 s; frames in the 1600 ms flight window: 61; luminance there [240, 240, 240, 240, 245, 245, 245, 245, 245, 245, 245, 245, 245, 245, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243, 243]; FLASH: none
SPLASH splash-notif-messages-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2640 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 49, 2640 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 49, 2640 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 49, 2640 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 49, 2640 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 49, 2640 px)]
S-notif-messages-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-notif-events-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-notif-events-5x (emu): FRAMES: 270 recorded frames (0.00–17.12 s) → 515 frames at 30 fps
S-notif-events-5x launch: Starting: Intent { act=org.chyavorec.app.action.OPEN_LINK cmp=org.chyavorec.app/.OpenLink (has extras) } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 5992 WaitTime
S-notif-events-5x then: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-notif-events-5x: 515 frames; splash-like frames 134–319 (6.17 s on screen); the exit from 10.63 s; frames in the 1600 ms flight window: 61; luminance there [240, 240, 240, 240, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 237, 241, 241, 241, 241, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 239, 239, 239, 239, 239, 239, 239, 236, 236, 236, 236, 236, 236, 236, 236, 236, 231]; FLASH: none
SPLASH splash-notif-events-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 45, 2429 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 45, 2429 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 45, 2429 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 45, 2429 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 45, 2429 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 45, 2429 px)]
S-notif-events-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-notif-loans-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-notif-loans-1x (emu): FRAMES: 148 recorded frames (0.00–8.94 s) → 269 frames at 30 fps
S-notif-loans-1x launch: Starting: Intent { act=org.chyavorec.app.action.OPEN_LINK cmp=org.chyavorec.app/.OpenLink (has extras) } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 3906 WaitTime
S-notif-loans-1x then: front app; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход"; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-notif-loans-1x: 269 frames; splash-like frames 97–248 (5.03 s on screen); the exit from 8.27 s; frames in the 320 ms flight window: 22; luminance there [240, 240, 240, 240, 246, 246, 246, 246, 246, 246, 246, 246, 246, 241, 241, 241, 241, 241, 241, 241, 241, 241]; FLASH: none
SPLASH splash-notif-loans-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2624 px)] | 1-25pct@+0.067s [bg 247, DARK icons (mean 49, 2624 px)] | 2-50pct@+0.133s [bg 247, DARK icons (mean 49, 2624 px)] | 3-75pct@+0.233s [bg 247, DARK icons (mean 49, 2624 px)] | 4-landed@+0.367s [bg 247, DARK icons (mean 49, 2624 px)] | 5-after@+0.667s [bg 247, DARK icons (mean 49, 2624 px)]
S-notif-loans-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-shortcut-scan-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-shortcut-scan-5x (emu): FRAMES: 260 recorded frames (0.00–16.92 s) → 509 frames at 30 fps
S-shortcut-scan-5x launch: Starting: Intent { act=org.chyavorec.app.SHORTCUT dat=chyavorec://app/... cmp=org.chyavorec.app/.MainActivity } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 5883 W
S-shortcut-scan-5x then: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опи; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-shortcut-scan-5x: 509 frames; splash-like frames 131–291 (5.33 s on screen); the exit from 9.70 s; frames in the 1600 ms flight window: 61; luminance there [240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 239, 239, 239, 239, 239, 239, 239, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 177, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171, 171]; FLASH: none
SPLASH splash-shortcut-scan-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2637 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 49, 2637 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 49, 2637 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 49, 2637 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 49, 2637 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 49, 2637 px)]
S-shortcut-scan-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-home-control-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-home-control-5x (emu): FRAMES: 244 recorded frames (0.00–16.95 s) → 510 frames at 30 fps
S-home-control-5x launch: Status: ok LaunchState: COLD TotalTime: 5496 WaitTime: 5510 
S-home-control-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-home-control-5x: 510 frames; splash-like frames 129–401 (9.07 s on screen); the exit from 13.37 s; frames in the 1600 ms flight window: 61; luminance there [240, 240, 240, 240, 231, 231, 231, 231, 231, 231, 231, 231, 231, 231, 231, 231, 222, 222, 222, 222, 222, 222, 222, 222, 222, 222, 222, 223, 223, 223, 223, 223, 195, 195, 195, 195, 195, 195, 195, 195, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193]; FLASH: none
SPLASH splash-home-control-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 48, 2628 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 48, 2628 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 48, 2628 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 48, 2628 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 48, 2630 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 48, 2630 px)]
S-home-control-5x: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32e_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32e_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 27 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 8 | Първи кадър: медиана 4198 мс, последен 5111 мс | Пълно показване: медиана 4514 мс, последно 5886 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 8" text="Първи кадър: медиана 4198 мс, последен 5111 мс" text="Пълно показване: медиана 4514 мс, последно 5886 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4157', '5136', '5353', '5791', '6164', '6436', '6621', '6937']): 407 in 32 groups
     108  W/Codec2Client: query -- param skipped: index = #.
      78  W/ColorUtils: expected specified color aspects (#:#:#:#)
      36  W/HWUI: Image decoding logging dropped!
      27  E/MediaCodec: Media Quality Service not found.
      27  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      27  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       8  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       8  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/HWUI: Unknown dataspace #
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#a#aa
       7  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@ca#f#c
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#a
       2  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#e#f#-#cc#-#c#-#-#d#e#acc#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object v#.t(java.lang.Object)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#b#b#
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object x#.b(f#)(r#-map-id-#b#e#
       1  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
contact sheets: 28 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4157', '5136', '5353', '5791', '6164', '6436', '6621', '6937']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 37
   skipped-frames events=37 max=192 total=2066
== Davey: 89
   davey events=89 max=3696ms median=953ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32f_26

```
part w32f_26; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15700 MB RAM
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
first-install catalogue results after 1629 ms
## NH-fn. Начало: greeting, quick actions, then to the end (1.2.51, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
HOME fn-top: greeting [text="Добър вечер"] (Sofia 22 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
CAP fn/fn-home-top: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/home-fn-gallery-section: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг · Коледни тържества в читалище
HOME gallery section (home-fn): header at y=536; nodes below it:  Всички снимки , Снимка 1 , Фотодокументална изложба , 30 снимки , Сградата на читалището в Яворец , Фолклорен състав при читалището , БИБЛИОТЕКА , Нови постъпления ,
CAP fn/fn-home-end: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Място 1 · Далечният морето · Място 2 · Дългият пътя · Място 3 · Дъхът на планините
HOME-END fn: 8 swipes in 30 s, uiautomator dump failures 0; last texts: content-desc="Място 1" content-desc="Далечният морето" content-desc="Място 2" content-desc="Дългият пътя" content-desc="Място 3" content-desc="Дъхът на планините" text="НОВИНИ" text="Още новини" ; front app
GFX home-scroll-fn frames=  158  janky=148 (93.67%)  p50=109ms p90=150ms p95=200ms p99=250ms  slowUI=70 slowDraw=148 highInput=25
HOME fn: FATAL(any process)=0 of the app=0 ANR=0
## NQ-fn. Quick actions on Начало → where they lead (1.2.51)
QA fn „Събития“ @ 167 1753 → front app; back arrow no; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" 
QA fn „Галерия“ @ 415 1753 → front app; back arrow yes; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" 
QA fn „За читалището“ @ 664 1774 → front app; back arrow yes; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи
QA fn „Контакти“ @ 913 1753 → front app; back arrow yes; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалищ
QA fn gallery photo @ 352 1017 → content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; text="1 / 9"
QA fn „Всички снимки“ → text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
QA fn: FATAL(any process)=0 of the app=0 ANR=0
## NA-fn. „За читалището“ story (1.2.51)
ABOUT fn-about opened: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител на образованието, културата и народната традиция в с. Яворец 
CAP fn/fn-about-01-hero: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
CAP fn/fn-about-02-history: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Народно читалище „Васил Левс · 1922 · Година на основаване · 104 · Години история · 7200+
CAP fn/fn-about-04-groups-horo: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Сградата на читалището в Яво · ИЗ АРХИВА · Фотодокументална изложба · Архивни фотографии и докумен · САМОДЕЙНОСТ · Групи и състави
CAP fn/fn-about-05-clubs: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Детски и младежки сценичен а · ОБЩНОСТ · Клубове и кръжоци · Читалището е дом на общностн · Дигитален клуб · КЛУБ
CAP fn/fn-about-06-achievements: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Читалището и Детска градина  · Прочети цялата страница · УСПЕХИ · С какво се гордеем · 100-годишен юбилей · През 2022 г. отбелязахме век
CAP fn/fn-about-07-projects: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Повече от 30 деца открили лю · Сценичен ансамбъл „Яворски х · Регионални участия · Представяне на читалището на · Сценичен ансамбъл „Яворски х · ПРОЕКТИ
CAP fn/fn-about-09-bottom: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 [НЧ „Васил Левски – 1922“ реали] | Проект – представяне · ПРОЕКТ 03 · ДИГИТАЛИЗАЦИЯ ·  · „Изграждане на мрежа от диги · НЧ „Васил Левски – 1922“ реа · МТСП · Национален план за въ · Приключен · НПВУ
ABOUT fn-about: 34 swipes; sections seen: 02-history 04-groups-horo 05-clubs 06-achievements 07-projects; bottom: content-desc="Проект – представяне" text="ПРОЕКТ 03 · ДИГИТАЛИЗАЦИЯ · НПВУ" text="„Изграждане на мрежа от дигитални клубове“" text="НЧ „Васил Левски – 1922“ реализира проект „Равен достъп до дигитални умения и учене през целия живот“ с регистрационен номер BG-RRP-1.024-0402-C01, финансиран от Минист
ABOUT fn from Още: content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена 
CAP fn/fn-about-from-more: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
ABOUT fn: FATAL(any process)=0 of the app=0 ANR=0
## NP-fn. The four palettes in Settings (1.2.51, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
CAP fn/fn-pal-0-picker: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn at the start: current (under „Палитра“) [Яворец]; selected option ['Яворец']
CAP fn/fn-pal-levski: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → levski: current (under „Палитра“) [Левски]; selected option ['Левски']
CAP fn/fn-pal-shevitsa: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → shevitsa: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP fn/fn-pal-night: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → night: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CAP fn/fn-pal-yavorets: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → yavorets: current (under „Палитра“) [Яворец]; selected option ['Яворец']
PALETTE fn: FATAL(any process)=0 of the app=0 ANR=0
## NT-fn. The reading thread: the longest news article and the site page /history (1.2.51)
THREAD fn-article opened https://chyavorec.org/news/chetem-zaedno-madrostta-na-pokoleniyata: front app; content-desc="Четем заедно – мъдростта на поколенията" text="БИБЛИОТЕКА  ·  11 ноември 2026 г." text="Четем заедно – мъдростта на поколенията" text="НЧ „Васил Л
CAP fn/fn-article-0-top: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
CAP fn/fn-article-2-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на  · В рамките на събитието ще се · Участниците ще имат възможно · Специално внимание ще бъде о
THREAD fn-article after 2 swipes: THREAD: row y=231 (88 dp), drawn 39 % of the width; thread colour (174, 156, 111), rest (250, 247, 242)
CAP fn/fn-article-4-scrolled: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн · Каним всички участници да се
THREAD fn-article after 4 swipes: THREAD: none found under the top bar
CAP fn/fn-article-9-end: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн · Каним всички участници да се
THREAD fn-article at the end: THREAD: none found under the top bar
THREAD fn-article top: THREAD: none found under the top bar (expected none at the top)
THREAD fn-history opened https://chyavorec.org/history: front app; text="Над 100 години история" text="Пазители на духа и паметта" text="Народно читалище „Васил Левски – 1922“ е едно от най-старите средища на просвета и култура
CAP fn/fn-history-0-top: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Над 100 години история · Пазители на духа и паметта · Народно читалище „Васил Левс · Историческа снимка на читали · Историческа снимка на читали · Читалищната сграда — архивна
CAP fn/fn-history-2-scrolled: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | Историческа снимка на читали · Историческа снимка на читали · Читалищната сграда — архивна · Първите читалища не били сам · Из историята на читалищното  · Читалището е наречено в чест
THREAD fn-history after 2 swipes: THREAD: row y=231 (88 dp), drawn 5 % of the width; thread colour (174, 156, 111), rest (250, 247, 242)
CAP fn/fn-history-4-scrolled: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалището е наречено в чест · Зараждането — театралният кр · Идеята за читалище в Яворец  · Големият успех на пиесата „Л · Организирано читалищно дело  · През 1909 година започва нов
THREAD fn-history after 4 swipes: THREAD: row y=231 (88 dp), drawn 10 % of the width; thread colour (174, 156, 111), rest (250, 247, 242)
CAP fn/fn-history-9-end: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | През 2010 година НЧ „Васил Л · Хронология · Вехи от нашата история · 1900 · Театрален кръжец и зараждане · Ученици от Севлиевската гимн
THREAD fn-history at the end: THREAD: row y=231 (88 dp), drawn 52 % of the width; thread colour (174, 156, 111), rest (250, 247, 242)
THREAD fn-history top: THREAD: none found under the top bar (expected none at the top)
THREAD fn-short opened https://chyavorec.org/news/s-horo-i-pesen-vav-voditsa: front app; content-desc="С хоро и песен във Водица" text="СЪБИТИЕ  ·  26 септември 2026 г." text="С хоро и песен във Водица" text="През почивните дни фолклорна група „Явор
CAP fn/fn-short-0-top: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
CAP fn/fn-short-2-scrolled: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
THREAD fn-short after 2 swipes: THREAD: none found under the top bar
CAP fn/fn-short-4-scrolled: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
THREAD fn-short after 4 swipes: THREAD: none found under the top bar
CAP fn/fn-short-9-end: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
THREAD fn-short at the end: THREAD: none found under the top bar
THREAD fn-short top: THREAD: none found under the top bar (expected none at the top)
THREAD fn: FATAL(any process)=0 of the app=0 ANR=0
## NN-fn. Settings › Известия
CAP fn/fn-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/fn-notifications-end: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития · Напомнянията, зададени със з · Срокове за връщане
NOTIF fn: FATAL(any process)=0 of the app=0 ANR=0
## NB-fn. „За приложението“: the bottom with the creator logo and phdigital.eu; the link (1.2.51)
CAP fn/fn-appabout-bottom: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Новини, събития, снимки, док · Поверителност · Без реклами, без проследяван · Отвори сайта · Библиотечната система InvLib · Безплатната библиотечна сист
APPABOUT fn bottom: phdigital.eu text absent; link node [content-desc="Създател: phdigital.eu — отвори сайта"] clickable 540 2031 | Създател: phdigital.eu — отвори сайта | (63, 1851, 1017, 2211) 
APPABOUT fn tap on the creator link @ 540 2031: front now android/com.android.internal.app.ResolverActivity; intent: 12-16 20:36:33.841  1634  4262 I ActivityManager: START u0 {act=android.intent.action.VIEW dat=https://phdigital.eu/... cmp=android/com.android.internal.app.ResolverActivity (has extras)} from uid 10077 
APPABOUT fn: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.51)
CAP fn/tab-home: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
CAP fn/tab-home-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Снимка 1 · Фотодокументална изложба · 9 снимки · Сградата на читалището в Яво · Фолклорен състав при читалищ · БИБЛИОТЕКА
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.51)
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Събития|Галерия|За читалището|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 482 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 483 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 540 1071 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Събития' @ 166 1672 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Галерия' @ 415 1672 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'За читалището' @ 664 1693 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1672 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 969 1999 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 11 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|
CRAWL home/1 'СЪБИТИЕ' @ 449 312 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1400 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., след 2 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1371 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 4 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 895 1702 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 1925 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Сградата на читалището в Яворец' @ 860 1925 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: 18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1229 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 900 1527 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 1877 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 1877 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 1877 → app; back arrow yes; tabs hidden; text="Забравеният морето — том 3" text="Анета Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Снимка 1|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/3 'Пътят на пътя' @ 194 1872 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1872 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1872 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Място 1' @ 230 1709 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1709 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1709 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 6 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|
CRAWL my/0 'Вход' @ 540 935 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1061 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 283 1408 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моите книги' @ 797 1408 → app; back arrow yes; tabs hidden; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Чит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 283 1792 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моето членство' @ 797 1792 → app; back arrow yes; tabs hidden; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 7 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|Известия|
CRAWL my/1 'Известия' @ 540 1880 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самия телефон — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на прил; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 13 targets: Съобщения|Събития|Дейности|Контакти|За читалището|Стани член|Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|
CRAWL more/0 'Съобщения' @ 154 366 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 411 366 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 668 366 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 925 366 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 540 666 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 818 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 970 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1122 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1274 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1544 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Първа копка" text="Дружество „Воля“" text="Решение за собствена сграда" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1775 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.51 (2001100)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 305 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 151 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 444 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 53 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.51)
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
## C2. Catalogue: shelf view, the alphabet scrubber (tap / drag), grouped copies and a grouped book (1.2.51)
CAP fn/c-01-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAT list: 764 results; controls [ Подреждане: Нови постъпления , Филтри , Филтри , Полица , Изненадай ме , Изненадай ме ,]; grouped rows:  764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 14.12.2026 , 6 екземпляра · 5 на рафта  ·  2020 · книга · за деца ,
CAP fn/c-02-shelf: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-03-shelf-2: targets=46 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=24 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-04-back-to-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
SCRUBBER bounds [1001 682 1080 2053]; node: content-desc="Азбучен показалец"
CAP fn/c-05-scrubber: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
CAP fn/c-06-scrub-tap-M: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap М: top rows Мария Стюарт|Мехмед Завоевателя|Мечтатели|
SCRUB DRAG В → П (a 5 s swipe, the shot at ~3 s)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Палецът на инженера|Пансионът|Партньори|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
CAP fn/c-09b-scrub-tap-hash: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap # (the top letter): top rows "Ох..."|12 -те вятъра|6 дни в Ал Араф|
IME now: org.pc.helper/.Ime
CAP fn/c-10-grouped-search: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED 'Белият дома': 1 results; rows Белият дома|
CAP fn/c-11-grouped-book: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/c-12-grouped-book-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED book: copies lines  1 резултат  ·  7 екземпляра  ·  данни от InvLib към 14.12.2026 , 7 екземпляра · 5 на рафта  ·  1955 · книга · краеведски ,
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.51)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 15 минути" content-desc="
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 14.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекаря
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 14.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 16 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" cont
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.51)
CAP fn/e-01-list: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 2 дни" text="след 4 дни" text="след 5 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=46 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=50 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-05-calendar-next: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-06-leaf: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.51)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.51)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.51 (2001100) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1667|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1865|FIELD [0888000000] focused=false y=2063|FIELD [test@] focused=true y=2261|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1138|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1336|FIELD [0888000000] focused=false y=1534|FIELD [test@] focused=true y=1732|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=235|FIELD [с. Яворец, ул. Тестова 1] focused=false y=433|FIELD [0888000000] focused=false y=631|FIELD [test@] focused=true y=829|FIELD [] focused=false y=1715|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=327|FIELD [0888000000] focused=false y=525|FIELD [test@] focused=true y=723|FIELD [] focused=false y=1501|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=446|FIELD [с. Яворец, ул. Тестова 1] focused=false y=644|FIELD [0888000000] focused=false y=842|FIELD [test@] focused=false y=1040|FIELD [Родител Тестов] focused=true y=1926|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов
JOIN dark: FIELD [Родител Тестов] focused=true y=874|FIELD [] focused=false y=1652|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2040][1038,2274]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.51)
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
CAP gsearch/01-home-collapsed: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=1 [Търси книга, новина, събитие…] | с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 258, 827, 324)
CAP gsearch/02-expanded-empty: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 116, 806, 182); IME mInputShown=true
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 461, 419, 495)|[Източник: Библиотека] cx=312 (28% of W) bounds=(85, 713, 539, 766)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома във фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома във фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години пр
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 461, 419, 495)|[Източник: Контакти] cx=296 (27% of W) bounds=(85, 657, 507, 710)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[СТРАНИЦИ] cx=210 (19% of W) bounds=(116, 465, 304, 499)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH result rows: rows 2, without text 0
CAP gsearch/09-results-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/10-qa-dark: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32f_26 (API 26, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32f_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 112 screens analysed, 0 dumps failed; totals MISSING=13 DOUBLE=0 SAME-LABEL=6 SMALL(<48dp)=85
== MISSING: 10 distinct
   View@[0,2243][1080,2274]  [2 screens: fn-notifications, m-10-notifications]
   View@[42,231][1038,245]  [2 screens: tab-more, tab-more-2]
   View@[1045,222][1080,348]  [2 screens: e-02-list-2, e-03-list-3]
   View@[0,2037][1001,2064]  [1 screens: tab-catalog-2]
   View@[0,608][1001,689]  [1 screens: c-09-scrub-tap-YA]
   View@[1045,390][1080,516]  [1 screens: e-01-list]
   View@[42,1958][524,2274]  [1 screens: g-02-albums-scrolled]
   View@[556,1958][1038,2274]  [1 screens: g-02-albums-scrolled]
   View@[84,2260][543,2274]  [1 screens: 62-dark-2]
   View@[564,2260][983,2274]  [1 screens: 62-dark-2]
== SMALL: 41 distinct
   'Сезонни украси'  [6 screens: fn-pal-0-picker, fn-pal-levski, fn-pal-night, fn-pal-shevitsa, fn-pal-yavorets, m-05-settings]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [3 screens: b-10-off-shelf, e-03-list-3, tab-news-2]
   ''  [3 screens: 62-dark-2, tab-more, tab-more-2]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Тест Тестов Тестов'  [2 screens: 53-org, 62-dark-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Полица'  [1 screens: tab-catalog-2]
contact sheets: 22 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 689 мс, последен 689 мс | Пълно показване: медиана 689 мс, последно 689 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 689 мс, последен 689 мс" text="Пълно показване: медиана 689 мс, последно 689 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5232']): 106 in 86 groups
       6  E/ResourceType: Style contains key with bad entry: #
       4  W/ImageReader_JNI: Unable to acquire a buffer item, very likely client tried to acquire more than maxImages buffers
       4  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       4  W/GoogleApiManager: The service for fk# is not available: xz#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message
       2  W/ConnectionStatusConfig: Dynamic lookup for intent failed for action: com.google.android.gms.chimera.container.moduleinstall.ModuleInst
       2  W/GmsClient: unable to connect to service: com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.STAR
       2  W/BasicSecureTextField: 	at i#.a(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       2  W/BasicSecureTextField: 	at e#.d(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       2  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       1  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       1  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#-#-#ebe-#-dfeebf#d#be#, generation=#)
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       1  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       1  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       1  W/BasicSecureTextField: 	at oq#.a(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at oq#.d(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at on#.invoke(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at qw#.c(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at qw#.invoke(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at t#.c(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at qn#.a(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at rb#.f(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at qw#.e(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       1  W/BasicSecureTextField: 	at qw#.f(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
contact sheets: 23 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5232']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=35 total=35
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32f_36x

```
part w32f_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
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
first-install catalogue results after 3969 ms
## NH-fn. Начало: greeting, quick actions, then to the end (1.2.51, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
HOME fn-top: greeting [text="Добър вечер"] (Sofia 22 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
CAP fn/fn-home-top: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/home-fn-gallery-section: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Събития · Галерия · За читалището · Контакти · КАЛЕНДАР · Предстоящи събития
HOME gallery section (home-fn): header at y=929; nodes below it:  Всички снимки , Снимка 1 , Фотодокументална изложба , 30 снимки , Сградата на читалището в Яворец , Фолклорен състав при читалището , БИБЛИОТЕКА , Нови постъпления ,
CAP fn/fn-home-end: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Място 1 · Далечният морето · Място 2 · Дългият пътя · Място 3 · Дъхът на планините
HOME-END fn: 8 swipes in 39 s, uiautomator dump failures 0; last texts: content-desc="Място 1" content-desc="Далечният морето" content-desc="Място 2" content-desc="Дългият пътя" content-desc="Място 3" content-desc="Дъхът на планините" text="НОВИНИ" text="Още новини" ; front app
GFX home-scroll-fn frames=   90  janky=89 (98.89%)  p50=350ms p90=500ms p95=550ms p99=600ms  slowUI=45 slowDraw=89 highInput=1
HOME fn: FATAL(any process)=0 of the app=0 ANR=0
## NQ-fn. Quick actions on Начало → where they lead (1.2.51)
QA fn „Събития“ @ 166 1818 → front app; back arrow no; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" 
QA fn „Галерия“ @ 416 1818 → front app; back arrow yes; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" 
QA fn „За читалището“ @ 664 1839 → front app; back arrow yes; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи
QA fn gallery photo @ 352 1030 → content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; text="1 / 9"
QA fn „Всички снимки“ → text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
QA fn: FATAL(any process)=0 of the app=0 ANR=0
## NA-fn. „За читалището“ story (1.2.51)
ABOUT fn-about opened: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител на образованието, културата и народната традиция в с. Яворец 
CAP fn/fn-about-01-hero: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
CAP fn/fn-about-02-history: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | 7200+ · Тома в библиотеката · 2 · Активни групи · ИСТОРИЯ · Пътят ни през годините
CAP fn/fn-about-04-groups-horo: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Сградата на читалището в Яво · ИЗ АРХИВА · Фотодокументална изложба · Архивни фотографии и докумен · САМОДЕЙНОСТ · Групи и състави
CAP fn/fn-about-05-clubs: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Спектакъл · Сценичен ансамбъл „Яворски х · Детски и младежки сценичен а · ОБЩНОСТ · Клубове и кръжоци · Читалището е дом на общностн
CAP fn/fn-about-06-achievements: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | Кръжок Твори и рисувай · „Твори и рисувай“ — съвместе · Читалището и Детска градина  · Прочети цялата страница · УСПЕХИ · С какво се гордеем
CAP fn/fn-about-07-projects: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Регионални участия · Представяне на читалището на · Сценичен ансамбъл „Яворски х · ПРОЕКТИ · Реализирани проекти · ИТ оборудване
CAP fn/fn-about-09-bottom: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=1 [НЧ „Васил Левски – 1922“ реали] | Проект – представяне · ПРОЕКТ 03 · ДИГИТАЛИЗАЦИЯ ·  · „Изграждане на мрежа от диги · НЧ „Васил Левски – 1922“ реа · МТСП · Национален план за въ · Приключен · НПВУ
ABOUT fn-about: 36 swipes; sections seen: 02-history 04-groups-horo 05-clubs 06-achievements 07-projects; bottom: content-desc="Проект – представяне" text="ПРОЕКТ 03 · ДИГИТАЛИЗАЦИЯ · НПВУ" text="„Изграждане на мрежа от дигитални клубове“" text="НЧ „Васил Левски – 1922“ реализира проект „Равен достъп до дигитални умения и учене през целия живот“ с регистрационен номер BG-RRP-1.024-0402-C01, финансиран от Минист
ABOUT fn from Още: content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена 
CAP fn/fn-about-from-more: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
ABOUT fn: FATAL(any process)=0 of the app=0 ANR=0
## NP-fn. The four palettes in Settings (1.2.51, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP fn/fn-pal-0-picker: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn at the start: current (under „Палитра“) [Яворец]; selected option ['Яворец']
CAP fn/fn-pal-levski: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → levski: current (under „Палитра“) [Левски]; selected option ['Левски']
CAP fn/fn-pal-shevitsa: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → shevitsa: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP fn/fn-pal-night: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → night: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CAP fn/fn-pal-yavorets: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE fn → yavorets: current (under „Палитра“) [Яворец]; selected option ['Яворец']
PALETTE fn: FATAL(any process)=0 of the app=0 ANR=0
## NT-fn. The reading thread: the longest news article and the site page /history (1.2.51)
THREAD fn-article opened https://chyavorec.org/news/chetem-zaedno-madrostta-na-pokoleniyata: front app; content-desc="Четем заедно – мъдростта на поколенията" text="БИБЛИОТЕКА  ·  11 ноември 2026 г." text="Четем заедно – мъдростта на поколенията" text="НЧ „Васил Л
CAP fn/fn-article-0-top: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
CAP fn/fn-article-2-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на  · В рамките на събитието ще се · Участниците ще имат възможно · Специално внимание ще бъде о
THREAD fn-article after 2 swipes: THREAD: row y=296 (113 dp), drawn 30 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
CAP fn/fn-article-4-scrolled: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | В рамките на събитието ще се · Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн
THREAD fn-article after 4 swipes: THREAD: none found under the top bar
CAP fn/fn-article-9-end: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Участниците ще имат възможно · Специално внимание ще бъде о · Чрез тази среща искаме да по · Вярваме, че хората от третат · Нашето послание е просто: кн · Каним всички участници да се
THREAD fn-article at the end: THREAD: none found under the top bar
THREAD fn-article top: THREAD: none found under the top bar (expected none at the top)
THREAD fn-history opened https://chyavorec.org/history: front app; text="Над 100 години история" text="Пазители на духа и паметта" text="Народно читалище „Васил Левски – 1922“ е едно от най-старите средища на просвета и култура
CAP fn/fn-history-0-top: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Над 100 години история · Пазители на духа и паметта · Народно читалище „Васил Левс · Историческа снимка на читали · Историческа снимка на читали · Читалищната сграда — архивна
CAP fn/fn-history-2-scrolled: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Историческа снимка на читали · Историческа снимка на читали · Читалищната сграда — архивна · Първите читалища не били сам · Из историята на читалищното  · Читалището е наречено в чест
THREAD fn-history after 2 swipes: THREAD: row y=296 (113 dp), drawn 5 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
CAP fn/fn-history-4-scrolled: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Из историята на читалищното  · Читалището е наречено в чест · Зараждането — театралният кр · Идеята за читалище в Яворец  · Големият успех на пиесата „Л · Организирано читалищно дело 
THREAD fn-history after 4 swipes: THREAD: row y=296 (113 dp), drawn 10 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
CAP fn/fn-history-9-end: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | В следващите десетилетия чит · Днес — общностен и информаци · Към днешна дата библиотеката · През 2010 година НЧ „Васил Л · Хронология · Вехи от нашата история
THREAD fn-history at the end: THREAD: row y=296 (113 dp), drawn 48 % of the width; thread colour (176, 158, 114), rest (250, 247, 242)
THREAD fn-history top: THREAD: none found under the top bar (expected none at the top)
THREAD fn-short opened https://chyavorec.org/news/s-horo-i-pesen-vav-voditsa: front app; content-desc="С хоро и песен във Водица" text="СЪБИТИЕ  ·  26 септември 2026 г." text="С хоро и песен във Водица" text="През почивните дни фолклорна група „Явор
CAP fn/fn-short-0-top: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
CAP fn/fn-short-2-scrolled: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
THREAD fn-short after 2 swipes: THREAD: none found under the top bar
CAP fn/fn-short-4-scrolled: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
THREAD fn-short after 4 swipes: THREAD: none found under the top bar
CAP fn/fn-short-9-end: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | С хоро и песен във Водица · СЪБИТИЕ  ·  26 септември 202 · С хоро и песен във Водица · През почивните дни фолклорна · С много настроение, обич към · Благодарим на организаторите
THREAD fn-short at the end: THREAD: none found under the top bar
THREAD fn-short top: THREAD: none found under the top bar (expected none at the top)
THREAD fn: FATAL(any process)=0 of the app=0 ANR=0
## NN-fn. Settings › Известия
CAP fn/fn-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/fn-notifications-end: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития · Напомнянията, зададени със з · Срокове за връщане
NOTIF fn: FATAL(any process)=0 of the app=0 ANR=0
## NB-fn. „За приложението“: the bottom with the creator logo and phdigital.eu; the link (1.2.51)
CAP fn/fn-appabout-bottom: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Новини, събития, снимки, док · Поверителност · Без реклами, без проследяван · Отвори сайта · Библиотечната система InvLib · Безплатната библиотечна сист
APPABOUT fn bottom: phdigital.eu text absent; link node [content-desc="Създател: phdigital.eu — отвори сайта"] clickable 540 2094 | Създател: phdigital.eu — отвори сайта | (63, 1914, 1017, 2274) 
APPABOUT fn tap on the creator link @ 540 2094: front now com.android.chrome/org.chromium.chrome.browser.firstrun.FirstRunActivity; intent: 12-16 20:40:24.132   587   991 I ActivityTaskManager: START u0 {act=android.intent.action.VIEW dat=https://phdigital.eu/... xflg=0x4 cmp=com.android.chrome/com.google.android.apps.chrome.IntentDispatcher (has extras)} with LAUNCH_MULTIPLE from uid 10216 (sr=72 12-16 20:40:24.135  1009  1059 V WindowManagerShell: Transition requested (#18): android.os.BinderProxy@a6212fa TransitionRequestInfo { type = OPEN, triggerTask = TaskInfo{userId=0 taskId=8 effectiveUid=10216 displayId=0 isRunning=true baseIntent=Intent { act= 
APPABOUT fn: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.51)
CAP fn/tab-home: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | КАЛЕНДАР · Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг
CAP fn/tab-home-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=26 ellipsized=0 | Снимка 1 · Фотодокументална изложба · 9 снимки · Сградата на читалището в Яво · Фолклорен състав при читалищ · БИБЛИОТЕКА
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Стани член · Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.51)
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|(no label 828x779)|Събития|Галерия|За читалището|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 547 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 548 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 '(no label 828x779)' @ 472 1136 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Събития' @ 166 1737 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Галерия' @ 415 1737 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'За читалището' @ 664 1758 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1737 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2064 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 8 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|
CRAWL home/1 'СЪБИТИЕ' @ 449 789 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1955 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1926 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 11 targets: Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Всички снимки' @ 897 839 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Снимка 1' @ 352 1232 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Сградата на читалището в Яворец' @ 860 1072 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1391 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 4 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 902 1689 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 1989 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 1989 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 1989 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Снимка 1|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/3 'Пътят на пътя' @ 194 1891 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1891 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1891 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Място 1' @ 230 1881 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1881 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1881 → app; back arrow yes; tabs hidden; text="Св ш" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more/0 'За читалището' @ 540 731 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 883 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 1035 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1187 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1339 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1609 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1112 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1264 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Първа копка" text="Дружество „Воля“" text="Решение за собствена сграда" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1534 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1686 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1838 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.51 (2001100)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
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
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.51)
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
## C2. Catalogue: shelf view, the alphabet scrubber (tap / drag), grouped copies and a grouped book (1.2.51)
CAP fn/c-01-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAT list: 764 results; controls [ Подреждане: Нови постъпления , Филтри , Филтри , Полица , Изненадай ме , Изненадай ме ,]; grouped rows:  764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 14.12.2026 , 6 екземпляра · 5 на рафта  ·  2020 · книга · за деца ,
CAP fn/c-02-shelf: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-03-shelf-2: targets=46 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=24 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-04-back-to-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“
SCRUBBER bounds [1001 747 1080 2116]; node: content-desc="Азбучен показалец"
CAP fn/c-05-scrubber: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
CAP fn/c-06-scrub-tap-M: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap М: top rows Мария Стюарт|Мехмед Завоевателя|Мечтатели|
SCRUB DRAG В → П (motionevent, held at 1040,1523 for the shot)
CAP fn/c-08-after-drag: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB after the drag В→П: top rows Палецът на инженера|Пансионът|Партньори|
CAP fn/c-09-scrub-tap-YA: targets=22 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap Я: top rows Школа по готварство "Храна на Любовта"|Ще ми платиш за това|Ще си мой|
CAP fn/c-09b-scrub-tap-hash: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Заглавие (А–Я) · Заглавие (А–Я) · Филтри · Филтри
SCRUB tap # (the top letter): top rows "Ох..."|12 -те вятъра|6 дни в Ал Араф|
IME now: org.pc.helper/.Ime
CAP fn/c-10-grouped-search: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED 'Белият дома': 1 results; rows Белият дома|
CAP fn/c-11-grouped-book: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/c-12-grouped-book-2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Белият дома · Изчисти · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
GROUPED book: copies lines  1 резултат  ·  7 екземпляра  ·  данни от InvLib към 14.12.2026 , 7 екземпляра · 5 на рафта  ·  1955 · книга · краеведски ,
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAT2: FATAL(any process)=0 of the app=0 ANR=0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.51)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 18 минути" content-desc="
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря утре в 08
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 14.12.2026 · Отдел: за деца · Затворено · отваря утре в 08
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекаря
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 14.12.2026 · Отдел: краеведски · Затворено · отваря утре в 08
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря утре в 08 · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря утре в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 20 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всички" cont
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.51)
CAP fn/e-01-list: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 2 дни" text="след 4 дни" text="след 5 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=49 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=50 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-05-calendar-next: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-06-leaf: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.51)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.51)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=11 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Размер на текста · Стандартен · Палитра · Яворец · Яворец · Злато и жито
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.51 (2001100) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1732|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1930|FIELD [0888000000] focused=false y=2128|FIELD [test@] focused=true y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1261|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1459|FIELD [0888000000] focused=false y=1657|FIELD [test@] focused=true y=1855|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=467|FIELD [0888000000] focused=false y=665|FIELD [test@] focused=true y=863|FIELD [] focused=false y=1749|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=402|FIELD [0888000000] focused=false y=600|FIELD [test@] focused=true y=798|FIELD [] focused=false y=1576|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | с. Яворец, ул. Тестова 1 · 0888000000 · Телефон * · test@ · Имейл (ако имаш) · ВИД ЧЛЕНСТВО
JOIN minor-parent: FIELD [с. Яворец, ул. Тестова 1] focused=false y=296|FIELD [0888000000] focused=false y=409|FIELD [test@] focused=false y=607|FIELD [Родител Тестов] focused=true y=1493|FIELD [] focused=false y=2271|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов
JOIN dark: FIELD [Родител Тестов] focused=true y=893|FIELD [] focused=false y=1671|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2059][1038,2323]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.51)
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
CAP gsearch/01-home-collapsed: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Коледна магия в Яворец – теа · СЪБИТИЕ  ·  15 декември 2026 · Коледна магия в Яворец – теа · В навечерието на най-светлит · Малките участници се потопих · Режим за четене
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Коледна магия в Яворец – теа · СЪБИТИЕ  ·  15 декември 2026 · Коледна магия в Яворец – теа · В навечерието на най-светлит · Малките участници се потопих · Режим за четене
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
SEARCH 'кога работи библиотеката': quick answer absent; [Събития] cx=166 (15% of W) bounds=(90, 1611, 243, 1648)|[Новини] cx=760 (70% of W) bounds=(699, 2253, 822, 2295)|
    texts: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="16 декември 2026 г. · Св. прор. Агей. Св. мчк Марин" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събития" text="Галерия" text="За читалището" text="Контакти" 
SEARCH 04-qa-library-source: no „Източник:“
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
CAP gsearch/08-results-vazov-noime: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
SEARCH result rows: rows 8, without text 0
CAP gsearch/09-results-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32f_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32f_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 111 screens analysed, 0 dumps failed; totals MISSING=9 DOUBLE=0 SAME-LABEL=6 SMALL(<48dp)=73
== MISSING: 8 distinct
   View@[0,2308][1080,2400]  [2 screens: fn-notifications, m-10-notifications]
   View@[42,296][1038,308]  [1 screens: tab-more-2]
   View@[0,673][1001,752]  [1 screens: c-09-scrub-tap-YA]
   View@[42,2110][1038,2127]  [1 screens: e-02-list-2]
   View@[42,2237][524,2363]  [1 screens: g-02-albums-scrolled]
   View@[556,2237][1038,2363]  [1 screens: g-02-albums-scrolled]
   View@[42,2317][1038,2400]  [1 screens: m-06-settings-2]
   View@[42,2323][676,2400]  [1 screens: 63-dark-3]
== SMALL: 35 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [3 screens: e-02-list-2, e-03-list-3, tab-news-2]
   ''  [2 screens: e-02-list-2, tab-more-2]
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
   'Тест Тестов Тестов'  [2 screens: 53-org, 62-dark-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
contact sheets: 21 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3016 мс, последен 3016 мс | Пълно показване: медиана 3016 мс, последно 3016 мс | Топъл старт · 1 | Първи кадър: медиана 190 мс, последен 190 мс | Насечени кадри по екрани | more: 8,
DIAG SCREEN (scrolled): text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3016 мс, последен 3016 мс" text="Пълно показване: медиана 3016 мс, последно 3016 мс" text="Топъл старт · 1" text="Първи кадър: медиана 190 мс, последен 190 мс" text="Насечени кадри по екрани" text="more: 8,6 % от 116 кадъра · най-бавен 289 мс" text="CPU време на кадъра (без видеокартата): средно 221 мс, най-бавен 612 мс" text="about: 3,2 % от 62 кадъра · най-бавен 431 мс" text="CPU време на кадъра (без видеокартата): средно 238 мс, най-бавен 756 мс" text="onboarding: 2,2 % от 46 кадъра · най-бавен 730 мс" text="CPU време на кадъра (без видеокартата): средно 453 мс, най-бавен 1564 мс" text="s
APP W/E lines (pids ['4249']): 1363 in 163 groups
     368  W/Codec2Client: query -- param skipped: index = #.
     256  W/ColorUtils: expected specified color aspects (#:#:#:#)
     108  W/HWUI: Image decoding logging dropped!
      92  E/MediaCodec: Media Quality Service not found.
      92  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      92  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      38  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@e#aa#a
      32  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      28  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      13  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       6  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/AMessage: failed to deliver message as target handler # is gone.
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@ac#
       4  W/BasicSecureTextField: 	at e#.d(r#-map-id-#b#e#c#b#b#f#c#aca#fabd#e#b#f#e#fd#e#a#:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at oj# yj#.i(long, java.lang.String)(r
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#a#a#
       2  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#e#d#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#a#
       2  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#cf#a
contact sheets: 22 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4249']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 39
   skipped-frames events=39 max=63 total=1492
== Davey: 128
   davey events=128 max=1776ms median=842ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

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
first-install catalogue results after 1802 ms
## L1-normal. Global search for nonsense (the empty search Lottie)
IME now: org.pc.helper/.Ime
L1-normal prefix: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="КНИГИ" text="Покажи всички (20)" text="Джиан, Филип" 
REC lottie-search-empty-normal (dev): FRAMES: 39 recorded frames (0.00–8.91 s) → 282 frames at 30 fps
MOTION search-empty-normal: motion +0.97 … +1.17 s after the tap (0.20 s, 2 changed frames of 282); picks [('25', '+1.00s'), ('mid', '+1.07s'), ('75', '+1.10s'), ('end', '+1.57s')]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
L1-normal: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="книгаzqxj" 
## L2-normal. Settings › Известия: a notification switched on (the bell rings)
540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 786 checked=true Новини / Нова публикация в сайта
540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1483 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1752 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2049 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-normal (dev): FRAMES: 16 recorded frames (0.00–5.94 s) → 181 frames at 30 fps
MOTION bell-normal: motion +0.67 … +1.37 s after the tap (0.70 s, 7 changed frames of 181); picks [('25', '+0.83s'), ('mid', '+1.00s'), ('75', '+1.17s'), ('end', '+1.77s')]
L2-normal after: 540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 786 checked=true Новини / Нова публикация в сайта;540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-normal. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-normal bell before: off
REC lottie-event-bell-normal (dev): FRAMES: 23 recorded frames (0.00–6.33 s) → 192 frames at 30 fps
MOTION event-bell-normal: motion +0.87 … +1.73 s after the tap (0.87 s, 7 changed frames of 192); picks [('25', '+1.07s'), ('mid', '+1.30s'), ('75', '+1.50s'), ('end', '+2.13s')]
L3-normal after: bell SET; snackbar []
## L4-normal. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-normal (dev): FRAMES: 20 recorded frames (0.00–6.08 s) → 184 frames at 30 fps
MOTION want-normal: motion +0.90 … +1.83 s after the tap (0.93 s, 9 changed frames of 184); picks [('25', '+1.13s'), ('mid', '+1.33s'), ('75', '+1.57s'), ('end', '+2.23s')]
L4-normal after: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
## L5-normal. „За читалището“: the horo (Lottie) above the groups
L5-normal: the heading first seen after 15 swipes at y=2066 (of 2400)
REC lottie-horo-normal (dev): FRAMES: 13 recorded frames (0.00–2.91 s) → 89 frames at 30 fps
MOTION horo-normal: motion +0.67 … +1.87 s after the tap (1.20 s, 11 changed frames of 89); picks [('25', '+0.97s'), ('mid', '+1.27s'), ('75', '+1.57s'), ('end', '+1.93s')]
L5-normal after: 233 1265 | Групи и състави | (42, 1230, 424, 1300)
## L6-normal. The error state offline (a site page not loaded before)
offline: airplane=0
REC lottie-error-normal (dev): FRAMES: 75 recorded frames (0.00–8.89 s) → 270 frames at 30 fps
MOTION error-normal: motion +0.57 … +1.60 s after the tap (1.03 s, 8 changed frames of 270); picks [('25', '+0.80s'), ('mid', '+1.07s'), ('75', '+1.33s'), ('end', '+2.00s')]
L6-normal: text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" content-desc="Назад" content-desc="Режим за четене" text="Аа" content-desc="Отвори в сайта" text="Няма интернет връзка" 
## LR. Reduced motion: animator duration scale 0 — the final frame at once
## L1-reduced. Global search for nonsense (the empty search Lottie)
IME now: org.pc.helper/.Ime
L1-reduced prefix: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="КНИГИ" text="Покажи всички (20)" text="Джиан, Филип" 
REC lottie-search-empty-reduced (dev): FRAMES: 25 recorded frames (0.00–8.71 s) → 276 frames at 30 fps
MOTION search-empty-reduced reduced: motion +0.97 … +1.17 s after the tap (0.20 s, 2 changed frames of 276) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.97s'), ('plus0.2s', '+1.17s'), ('end', '+1.57s')]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
L1-reduced: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="книгаzqxj" 
## L2-reduced. Settings › Известия: a notification switched on (the bell rings)
540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 786 checked=true Новини / Нова публикация в сайта
540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1483 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1752 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2049 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-reduced (dev): FRAMES: 8 recorded frames (0.00–5.84 s) → 177 frames at 30 fps
MOTION bell-reduced reduced: motion +0.63 … +0.87 s after the tap (0.23 s, 3 changed frames of 177) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.63s'), ('plus0.2s', '+0.83s'), ('end', '+1.27s')]
L2-reduced after: 540 571 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 786 checked=true Новини / Нова публикация в сайта;540 1001 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1242 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-reduced. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-reduced bell before: SET
L3-reduced bell switched off first: off
REC lottie-event-bell-reduced (dev): FRAMES: 9 recorded frames (0.00–5.74 s) → 174 frames at 30 fps
MOTION event-bell-reduced reduced: motion +0.63 … +0.93 s after the tap (0.30 s, 4 changed frames of 174) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.63s'), ('plus0.2s', '+0.83s'), ('end', '+1.33s')]
L3-reduced after: bell SET; snackbar []
## L4-reduced. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-reduced (dev): FRAMES: 10 recorded frames (0.00–5.76 s) → 175 frames at 30 fps
MOTION want-reduced reduced: motion +0.67 … +0.97 s after the tap (0.30 s, 3 changed frames of 175) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.67s'), ('plus0.2s', '+0.87s'), ('end', '+1.37s')]
L4-reduced after: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
## L5-reduced. „За читалището“: the horo (Lottie) above the groups
L5-reduced: the heading first seen after 15 swipes at y=2070 (of 2400)
REC lottie-horo-reduced (dev): FRAMES: 13 recorded frames (0.00–2.91 s) → 89 frames at 30 fps
MOTION horo-reduced reduced: motion +0.67 … +1.83 s after the tap (1.17 s, 11 changed frames of 89) → ANIMATES for 1.17 s; picks [('first', '+0.67s'), ('plus0.2s', '+0.87s'), ('end', '+1.93s')]
L5-reduced after: 233 1284 | Групи и състави | (42, 1249, 424, 1319)
## L9. Summary lines
MOTION search-empty-normal: motion +0.97 … +1.17 s after the tap (0.20 s, 2 changed frames of 282); picks [('25', '+1.00s'), ('mid', '+1.07s'), ('75', '+1.10s'), ('end', '+1.57s')]
MOTION bell-normal: motion +0.67 … +1.37 s after the tap (0.70 s, 7 changed frames of 181); picks [('25', '+0.83s'), ('mid', '+1.00s'), ('75', '+1.17s'), ('end', '+1.77s')]
MOTION event-bell-normal: motion +0.87 … +1.73 s after the tap (0.87 s, 7 changed frames of 192); picks [('25', '+1.07s'), ('mid', '+1.30s'), ('75', '+1.50s'), ('end', '+2.13s')]
MOTION want-normal: motion +0.90 … +1.83 s after the tap (0.93 s, 9 changed frames of 184); picks [('25', '+1.13s'), ('mid', '+1.33s'), ('75', '+1.57s'), ('end', '+2.23s')]
MOTION horo-normal: motion +0.67 … +1.87 s after the tap (1.20 s, 11 changed frames of 89); picks [('25', '+0.97s'), ('mid', '+1.27s'), ('75', '+1.57s'), ('end', '+1.93s')]
MOTION error-normal: motion +0.57 … +1.60 s after the tap (1.03 s, 8 changed frames of 270); picks [('25', '+0.80s'), ('mid', '+1.07s'), ('75', '+1.33s'), ('end', '+2.00s')]
MOTION search-empty-reduced reduced: motion +0.97 … +1.17 s after the tap (0.20 s, 2 changed frames of 276) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.97s'), ('plus0.2s', '+1.17s'), ('end', '+1.57s')]
MOTION bell-reduced reduced: motion +0.63 … +0.87 s after the tap (0.23 s, 3 changed frames of 177) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.63s'), ('plus0.2s', '+0.83s'), ('end', '+1.27s')]
MOTION event-bell-reduced reduced: motion +0.63 … +0.93 s after the tap (0.30 s, 4 changed frames of 174) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.63s'), ('plus0.2s', '+0.83s'), ('end', '+1.33s')]
MOTION want-reduced reduced: motion +0.67 … +0.97 s after the tap (0.30 s, 3 changed frames of 175) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.67s'), ('plus0.2s', '+0.87s'), ('end', '+1.37s')]
MOTION horo-reduced reduced: motion +0.67 … +1.83 s after the tap (1.17 s, 11 changed frames of 89) → ANIMATES for 1.17 s; picks [('first', '+0.67s'), ('plus0.2s', '+0.87s'), ('end', '+1.93s')]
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: няма | Студен старт · 2 | Първи кадър: медиана 727 мс, последен 668 мс | Пълно показване: медиана 898 мс, последно 1011 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: няма" text="Студен старт · 2" text="Първи кадър: медиана 727 мс, последен 668 мс" text="Пълно показване: медиана 898 мс, последно 1011 мс" text="Няма записани грешки." content-desc="Назад" te
APP W/E lines (pids ['5197', '8469']): 9 in 5 groups
       2  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       2  E/ResourceType: Style contains key with bad entry: #
       2  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#dd#a#e-#e#-#db-#c-cd#d#d#, generation=#)
contact sheets: 32 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5197', '8469']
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
first-install catalogue results after 3740 ms
## L1-normal. Global search for nonsense (the empty search Lottie)
IME now: org.pc.helper/.Ime
L1-normal prefix: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="КНИГИ" text="Покажи всички (20)" text="Джиан, Филип" 
REC lottie-search-empty-normal (emu): FRAMES: 159 recorded frames (0.00–9.27 s) → 279 frames at 30 fps
MOTION search-empty-normal: motion +0.30 … +0.33 s after the tap (0.03 s, 2 changed frames of 279); picks [('25', '+0.30s'), ('mid', '+0.30s'), ('75', '+0.30s'), ('end', '+0.73s')]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
L1-normal: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="книгаzqxj" 
## L2-normal. Settings › Известия: a notification switched on (the bell rings)
540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 851 checked=true Новини / Нова публикация в сайта
540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1548 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1817 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2114 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-normal (emu): FRAMES: 131 recorded frames (0.00–6.14 s) → 186 frames at 30 fps
MOTION bell-normal: motion +1.40 … +1.97 s after the tap (0.57 s, 4 changed frames of 186); picks [('25', '+1.53s'), ('mid', '+1.67s'), ('75', '+1.80s'), ('end', '+2.37s')]
L2-normal after: 540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 851 checked=true Новини / Нова публикация в сайта;540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-normal. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-normal bell before: off
REC lottie-event-bell-normal (emu): FRAMES: 133 recorded frames (0.00–7.29 s) → 220 frames at 30 fps
MOTION event-bell-normal: motion +1.20 … +1.20 s after the tap (0.00 s, 1 changed frames of 220); picks [('25', '+1.20s'), ('mid', '+1.20s'), ('75', '+1.20s'), ('end', '+1.60s')]
L3-normal after: bell SET; snackbar []
## L4-normal. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-normal (emu): FRAMES: 126 recorded frames (0.00–7.22 s) → 218 frames at 30 fps
MOTION want-normal: motion +1.33 … +1.83 s after the tap (0.50 s, 3 changed frames of 218); picks [('25', '+1.43s'), ('mid', '+1.57s'), ('75', '+1.70s'), ('end', '+2.23s')]
L4-normal after: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
## L5-normal. „За читалището“: the horo (Lottie) above the groups
L5-normal: the heading first seen after 15 swipes at y=2197 (of 2400)
REC lottie-horo-normal (emu): FRAMES: 187 recorded frames (0.00–8.21 s) → 247 frames at 30 fps
MOTION horo-normal: motion +0.87 … +1.03 s after the tap (0.17 s, 2 changed frames of 247); picks [('25', '+0.90s'), ('mid', '+0.93s'), ('75', '+0.97s'), ('end', '+1.43s')]
L5-normal after: 233 1666 | Групи и състави | (42, 1631, 425, 1701)
## L6-normal. The error state offline (a site page not loaded before)
offline: airplane=1
REC lottie-error-normal (emu): FRAMES: 143 recorded frames (0.00–9.23 s) → 278 frames at 30 fps
MOTION error-normal: motion +0.67 … +0.67 s after the tap (0.00 s, 1 changed frames of 278); picks [('25', '+0.67s'), ('mid', '+0.67s'), ('75', '+0.67s'), ('end', '+1.07s')]
L6-normal: text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" content-desc="Назад" content-desc="Режим за четене" text="Аа" content-desc="Отвори в сайта" text="Няма интернет връзка" 
## LR. Reduced motion: animator duration scale 0 — the final frame at once
## L1-reduced. Global search for nonsense (the empty search Lottie)
IME now: org.pc.helper/.Ime
L1-reduced prefix: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="КНИГИ" text="Покажи всички (20)" text="Джиан, Филип" 
REC lottie-search-empty-reduced (emu): FRAMES: 185 recorded frames (0.00–9.28 s) → 280 frames at 30 fps
MOTION search-empty-reduced reduced: motion -0.07 … -0.07 s after the tap (0.00 s, 1 changed frames of 280) → STILL within 0.4 s — the final frame at once; picks [('first', '-0.07s'), ('plus0.2s', '+0.13s'), ('end', '+0.33s')]
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
L1-reduced: text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="Нищо не открихме" text="Опитай с друга дума или по-кратко търсене." text="книгаzqxj" 
## L2-reduced. Settings › Известия: a notification switched on (the bell rings)
540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението
540 851 checked=true Новини / Нова публикация в сайта
540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие
540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл срок на заета книга
540 1548 checked=true Отново на рафта / Книги от „Искам да прочета“, които отново са на рафта
540 1817 checked=false Седмичен преглед / Едно тихо известие в неделя вечер: събития, нови книги и нови
540 2114 checked=false Напомняне „Утре“ / Ден преди събитие на читалището с начален час — едно кратко и
REC lottie-bell-reduced (emu): FRAMES: 136 recorded frames (0.00–6.11 s) → 185 frames at 30 fps
MOTION bell-reduced reduced: motion +1.00 … +1.07 s after the tap (0.07 s, 2 changed frames of 185) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.00s'), ('plus0.2s', '+1.20s'), ('end', '+1.47s')]
L2-reduced after: 540 636 checked=true Съобщения / Съобщения, изпратени от читалището до потребителите на приложението;540 851 checked=true Новини / Нова публикация в сайта;540 1066 checked=true Събития / Напомнянията, зададени със звънчето на събитие;540 1307 checked=true Срокове за връщане / Наближаващ или изтекъл 
## L3-reduced. An event: the bell (the calendar Lottie in the snackbar) — Игнажден
L3-reduced bell before: SET
L3-reduced bell switched off first: off
REC lottie-event-bell-reduced (emu): FRAMES: 157 recorded frames (0.00–7.24 s) → 218 frames at 30 fps
MOTION event-bell-reduced reduced: motion +0.77 … +1.00 s after the tap (0.23 s, 2 changed frames of 218) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.77s'), ('plus0.2s', '+0.97s'), ('end', '+1.40s')]
L3-reduced after: bell SET; snackbar []
## L4-reduced. A book: „Искам да прочета“ (the open book Lottie in the snackbar)
REC lottie-want-reduced (emu): FRAMES: 153 recorded frames (0.00–7.23 s) → 218 frames at 30 fps
MOTION want-reduced reduced: motion +1.10 … +1.40 s after the tap (0.30 s, 2 changed frames of 218) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.10s'), ('plus0.2s', '+1.30s'), ('end', '+1.80s')]
L4-reduced after: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
## L5-reduced. „За читалището“: the horo (Lottie) above the groups
L5-reduced: the heading first seen after 15 swipes at y=2295 (of 2400)
REC lottie-horo-reduced (emu): FRAMES: 181 recorded frames (0.00–8.21 s) → 248 frames at 30 fps
MOTION horo-reduced reduced: motion +0.97 … +2.10 s after the tap (1.13 s, 6 changed frames of 248) → ANIMATES for 1.13 s; picks [('first', '+0.97s'), ('plus0.2s', '+1.17s'), ('end', '+2.50s')]
L5-reduced after: 233 1761 | Групи и състави | (42, 1726, 425, 1796)
## L9. Summary lines
MOTION search-empty-normal: motion +0.30 … +0.33 s after the tap (0.03 s, 2 changed frames of 279); picks [('25', '+0.30s'), ('mid', '+0.30s'), ('75', '+0.30s'), ('end', '+0.73s')]
MOTION bell-normal: motion +1.40 … +1.97 s after the tap (0.57 s, 4 changed frames of 186); picks [('25', '+1.53s'), ('mid', '+1.67s'), ('75', '+1.80s'), ('end', '+2.37s')]
MOTION event-bell-normal: motion +1.20 … +1.20 s after the tap (0.00 s, 1 changed frames of 220); picks [('25', '+1.20s'), ('mid', '+1.20s'), ('75', '+1.20s'), ('end', '+1.60s')]
MOTION want-normal: motion +1.33 … +1.83 s after the tap (0.50 s, 3 changed frames of 218); picks [('25', '+1.43s'), ('mid', '+1.57s'), ('75', '+1.70s'), ('end', '+2.23s')]
MOTION horo-normal: motion +0.87 … +1.03 s after the tap (0.17 s, 2 changed frames of 247); picks [('25', '+0.90s'), ('mid', '+0.93s'), ('75', '+0.97s'), ('end', '+1.43s')]
MOTION error-normal: motion +0.67 … +0.67 s after the tap (0.00 s, 1 changed frames of 278); picks [('25', '+0.67s'), ('mid', '+0.67s'), ('75', '+0.67s'), ('end', '+1.07s')]
MOTION search-empty-reduced reduced: motion -0.07 … -0.07 s after the tap (0.00 s, 1 changed frames of 280) → STILL within 0.4 s — the final frame at once; picks [('first', '-0.07s'), ('plus0.2s', '+0.13s'), ('end', '+0.33s')]
MOTION bell-reduced reduced: motion +1.00 … +1.07 s after the tap (0.07 s, 2 changed frames of 185) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.00s'), ('plus0.2s', '+1.20s'), ('end', '+1.47s')]
MOTION event-bell-reduced reduced: motion +0.77 … +1.00 s after the tap (0.23 s, 2 changed frames of 218) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.77s'), ('plus0.2s', '+0.97s'), ('end', '+1.40s')]
MOTION want-reduced reduced: motion +1.10 … +1.40 s after the tap (0.30 s, 2 changed frames of 218) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.10s'), ('plus0.2s', '+1.30s'), ('end', '+1.80s')]
MOTION horo-reduced reduced: motion +0.97 … +2.10 s after the tap (1.13 s, 6 changed frames of 248) → ANIMATES for 1.13 s; picks [('first', '+0.97s'), ('plus0.2s', '+1.17s'), ('end', '+2.50s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32l_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32l_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 24 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2100 мс, последен 2391 мс | Пълно показване: медиана 2267 мс, последно 2725 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2100 мс, последен 2391 мс" text="Пълно показване: медиана 2267 мс, последно 2725 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4340', '7757']): 312 in 31 groups
      92  W/Codec2Client: query -- param skipped: index = #.
      66  W/ColorUtils: expected specified color aspects (#:#:#:#)
      26  W/HWUI: Image decoding logging dropped!
      23  E/MediaCodec: Media Quality Service not found.
      23  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      23  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       4  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       2  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#d#
       2  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@b#fdb
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#f#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#-bda#-#ef-b#-a#d#fe#a, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object v#.t(java.lang.Object)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  E/FrameTracker: force finish cuj, time out: J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       1  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       1  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
contact sheets: 25 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4340', '7757']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=59 total=332
== Davey: 32
   davey events=32 max=1534ms median=814ms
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

## w32r_36x

```
part w32r_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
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
installed: devDebug 1.2.51 0690d96 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key);  versionCode=1 minSdk=26 targetSdk=37  versionName=1.2.51-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4706 ms
LOGIN try 1: card field OK
LOGIN: remember-me CHECKSTATE 'Запомни ме': checked=true (node itself/ancestor, clickable=true); the sign-in BUTTON: 540 1943 enabled=true class=android.view.View bounds=(63, 1875, 1017, 2012); all 'Вход' nodes: class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[495,1917][586,1970]"|class="android.widget.TextView" text="Вход" content-desc="" checkable="false" checked="false" clickable="false" selected="false" bounds="[148,177][261,247]"|
MY after the sign-in: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛ
OWNER phone-light-reader/home-04-reader-top (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро, Демо" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всички, които празнуват!" text="Всички имена (7)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" text="На този ден · 1922 г." text="Възстановяване и официално учредяване" text="Преди 10
HOME reader: greeting [text="Добро утро, Демо"] (Sofia 07 h → expected „Добро утро…“); quick actions [Моите книги / Читателска карта / Искам да прочета / Контакти → READER set]
OWNER phone-light-reader/home-05-reader-quick-actions (emulator screenshot): front app; text="На този ден · 1922 г." text="Възстановяване и официално учредяване" text="Преди 104 години" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." 
## NQ-reader. Quick actions on Начало → where they lead (1.2.51)
QA reader „Контакти“ @ 914 1510 → front app; back arrow yes; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалищ
QA reader „Моите книги“ @ 166 1830 → front app; back arrow yes; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" 
QA reader „Читателска карта“ @ 415 1613 → front app; back arrow yes; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Демо Читател" text="Читателски № DEMO-0001" text="Актив
QA reader „Искам да прочета“ @ 664 1537 → front app; back arrow yes; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет
QA reader gallery photo @ 352 1243 → content-desc="Снимка 1 от 30" content-desc="Затвори" text="1 / 30" content-desc="Сподели" content-desc="Отвори в сайта" ; text="1 / 30"
QA reader „Всички снимки“ → text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
QA reader: FATAL(any process)=0 of the app=0 ANR=0
OWNER phone-dark-reader/home-06-reader-top-dark (emulator screenshot): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добро утро, Демо" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всички, които празнуват!" text="Всички имена (7)" content-desc="Изпрати честитка" content-desc="Скрий поздрава" text="На този ден · 1922 г." text="Възстановяване и официално у
HOME reader-dark: greeting [text="Добро утро, Демо"] (Sofia 07 h → expected „Добро утро…“); quick actions [Моите книги / Читателска карта / Искам да прочета / Контакти → READER set]
OWNER phone-dark-reader/home-07-reader-quick-actions-dark (emulator screenshot): front app; text="На този ден · 1922 г." text="Възстановяване и официално учредяване" text="Преди 104 години" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32r_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32r_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1554 мс, последен 1554 мс | Пълно показване: медиана 1554 мс, последно 1554 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1554 мс, последен 1554 мс" text="Пълно показване: медиана 1554 мс, последно 1554 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4130', '8853', '9297', '9496']): 631 in 127 groups
     128  W/Codec2Client: query -- param skipped: index = #.
      89  W/ColorUtils: expected specified color aspects (#:#:#:#)
      38  W/HWUI: Image decoding logging dropped!
      32  E/MediaCodec: Media Quality Service not found.
      32  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      27  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       5  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       5  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       3  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9496']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=37 total=69
== Davey: 7
   davey events=7 max=1026ms median=849ms
== NativeLink: 1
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
first-install catalogue results after 4097 ms
HOME splash-ready: greeting [NONE] (Sofia 07 h → expected „Добро утро…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
## S-light-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-light-1x (emu): FRAMES: 134 recorded frames (0.00–8.94 s) → 269 frames at 30 fps
S-light-1x launch: Status: ok LaunchState: COLD TotalTime: 4197 WaitTime: 4263 
S-light-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-1x: 269 frames; splash-like frames 100–268 (5.60 s on screen); the exit from 8.94 s; frames in the 320 ms flight window: 4; luminance there [240, 240, 240, 240]; FLASH: none
SPLASH splash-light-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2644 px)] | 1-25pct@+0.000s [bg 247, DARK icons (mean 49, 2644 px)] | 2-50pct@+0.000s [bg 247, DARK icons (mean 49, 2644 px)] | 3-75pct@+0.000s [bg 247, DARK icons (mean 49, 2644 px)] | 4-landed@+0.000s [bg 247, DARK icons (mean 49, 2644 px)] | 5-after@+0.000s [bg 247, DARK icons (mean 49, 2644 px)]
S-light-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-light-5x (emu): FRAMES: 218 recorded frames (0.00–16.96 s) → 510 frames at 30 fps
S-light-5x launch: Status: ok LaunchState: COLD TotalTime: 5546 WaitTime: 5785 
S-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-5x: 510 frames; splash-like frames 119–425 (10.20 s on screen); the exit from 14.17 s; frames in the 1600 ms flight window: 60; luminance there [240, 240, 240, 230, 230, 230, 230, 230, 230, 230, 230, 230, 230, 230, 230, 221, 221, 221, 221, 221, 221, 221, 221, 221, 221, 221, 222, 202, 202, 202, 202, 202, 202, 202, 202, 202, 202, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 192, 192, 192, 192, 192, 192, 192, 192, 192, 192, 192, 192]; FLASH: none
SPLASH splash-light-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2664 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 49, 2664 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 49, 2664 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 49, 2664 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 51, 2701 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 51, 2701 px)]
S-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-light-1x-b. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-light-1x-b (emu): FRAMES: 122 recorded frames (0.00–8.84 s) → 266 frames at 30 fps
S-light-1x-b launch: Status: ok LaunchState: COLD TotalTime: 4195 WaitTime: 4230 
S-light-1x-b then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-light-1x-b: 266 frames; splash-like frames 101–259 (5.27 s on screen); the exit from 8.63 s; frames in the 320 ms flight window: 10; luminance there [240, 240, 240, 240, 240, 240, 240, 240, 240, 240]; FLASH: none
SPLASH splash-light-1x-b picks: 0-splash@+0.000s [bg 247, DARK icons (mean 50, 2654 px)] | 1-25pct@+0.067s [bg 247, DARK icons (mean 50, 2654 px)] | 2-50pct@+0.133s [bg 247, DARK icons (mean 50, 2654 px)] | 3-75pct@+0.200s [bg 247, DARK icons (mean 50, 2654 px)] | 4-landed@+0.200s [bg 247, DARK icons (mean 50, 2654 px)] | 5-after@+0.200s [bg 247, DARK icons (mean 50, 2654 px)]
S-light-1x-b: FATAL(any process)=0 of the app=0 ANR=0
## S-D. Dark theme
## S-dark-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night yes)
REC splash-dark-1x (emu): FRAMES: 129 recorded frames (0.00–9.16 s) → 276 frames at 30 fps
S-dark-1x launch: Status: ok LaunchState: COLD TotalTime: 3837 WaitTime: 3855 
S-dark-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: 
SPLASH splash-dark-1x: 276 frames; splash-like frames 115–244 (4.30 s on screen); the exit from 8.13 s; frames in the 320 ms flight window: 22; luminance there [26, 26, 26, 26, 20, 20, 20, 20, 20, 20, 38, 38, 38, 38, 38, 38, 38, 38, 38, 38, 38, 38]; FLASH: none
SPLASH splash-dark-1x picks: 0-splash@+0.000s [bg 20, LIGHT icons (mean 230, 1219 px)] | 1-25pct@+0.067s [bg 20, LIGHT icons (mean 230, 1220 px)] | 2-50pct@+0.133s [bg 20, LIGHT icons (mean 230, 1220 px)] | 3-75pct@+0.233s [bg 20, LIGHT icons (mean 198, 1582 px)] | 4-landed@+0.367s [bg 20, LIGHT icons (mean 198, 1582 px)] | 5-after@+0.900s [bg 20, LIGHT icons (mean 198, 1582 px)]
S-dark-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-dark-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night yes)
REC splash-dark-5x (emu): FRAMES: 210 recorded frames (0.00–16.96 s) → 510 frames at 30 fps
S-dark-5x launch: Status: ok LaunchState: COLD TotalTime: 4868 WaitTime: 4896 
S-dark-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: 
SPLASH splash-dark-5x: 510 frames; splash-like frames 113–407 (9.80 s on screen); the exit from 13.57 s; frames in the 1600 ms flight window: 60; luminance there [26, 26, 26, 31, 31, 31, 31, 31, 31, 31, 31, 31, 35, 35, 35, 35, 35, 35, 35, 35, 35, 35, 35, 35, 35, 35, 36, 36, 36, 36, 36, 36, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 58, 58, 58, 58, 58, 58, 58, 58, 58, 58, 58, 58, 57, 57, 57, 57, 57, 57]; FLASH: none
SPLASH splash-dark-5x picks: 0-splash@+0.000s [bg 20, LIGHT icons (mean 229, 1205 px)] | 1-25pct@+0.400s [bg 20, LIGHT icons (mean 229, 1205 px)] | 2-50pct@+0.800s [bg 20, LIGHT icons (mean 229, 1205 px)] | 3-75pct@+1.200s [bg 20, LIGHT icons (mean 144, 2690 px)] | 4-landed@+1.633s [bg 20, LIGHT icons (mean 152, 2693 px)] | 5-after@+2.200s [bg 20, LIGHT icons (mean 149, 2867 px)]
S-dark-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-dark-5x-b. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night yes)
REC splash-dark-5x-b (emu): FRAMES: 213 recorded frames (0.00–17.09 s) → 514 frames at 30 fps
S-dark-5x-b launch: Status: ok LaunchState: COLD TotalTime: 5082 WaitTime: 5088 
S-dark-5x-b then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: 
SPLASH splash-dark-5x-b: 514 frames; splash-like frames 118–408 (9.67 s on screen); the exit from 13.60 s; frames in the 1600 ms flight window: 60; luminance there [26, 26, 26, 30, 30, 30, 30, 30, 36, 36, 36, 36, 36, 36, 36, 36, 36, 36, 36, 37, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 55]; FLASH: none
SPLASH splash-dark-5x-b picks: 0-splash@+0.000s [bg 20, LIGHT icons (mean 230, 1196 px)] | 1-25pct@+0.400s [bg 20, LIGHT icons (mean 230, 1196 px)] | 2-50pct@+0.800s [bg 20, LIGHT icons (mean 145, 2790 px)] | 3-75pct@+1.200s [bg 20, LIGHT icons (mean 148, 2844 px)] | 4-landed@+1.633s [bg 20, LIGHT icons (mean 153, 2682 px)] | 5-after@+2.200s [bg 20, LIGHT icons (mean 153, 2681 px)]
S-dark-5x-b: FATAL(any process)=0 of the app=0 ANR=0
## S-dark-1x-b. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night yes)
REC splash-dark-1x-b (emu): FRAMES: 130 recorded frames (0.00–8.96 s) → 270 frames at 30 fps
S-dark-1x-b launch: Status: ok LaunchState: COLD TotalTime: 3646 WaitTime: 3655 
S-dark-1x-b then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: 
SPLASH splash-dark-1x-b: 270 frames; splash-like frames 105–240 (4.50 s on screen); the exit from 8.00 s; frames in the 320 ms flight window: 21; luminance there [26, 26, 26, 23, 23, 23, 23, 23, 23, 23, 23, 23, 23, 23, 38, 38, 38, 38, 38, 38, 38]; FLASH: none
SPLASH splash-dark-1x-b picks: 0-splash@+0.000s [bg 20, LIGHT icons (mean 231, 1176 px)] | 1-25pct@+0.067s [bg 20, LIGHT icons (mean 231, 1176 px)] | 2-50pct@+0.133s [bg 20, LIGHT icons (mean 231, 1176 px)] | 3-75pct@+0.233s [bg 20, LIGHT icons (mean 231, 1176 px)] | 4-landed@+0.367s [bg 20, LIGHT icons (mean 231, 1176 px)] | 5-after@+0.900s [bg 20, LIGHT icons (mean 197, 1539 px)]
S-dark-1x-b: FATAL(any process)=0 of the app=0 ANR=0
## S-link-kontakti-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-link-kontakti-1x (emu): FRAMES: 131 recorded frames (0.00–9.29 s) → 280 frames at 30 fps
S-link-kontakti-1x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 
S-link-kontakti-1x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-kontakti-1x: 280 frames; splash-like frames 101–274 (5.77 s on screen); the exit from 9.13 s; frames in the 320 ms flight window: 9; luminance there [240, 240, 240, 240, 246, 246, 246, 246, 246]; FLASH: none
SPLASH splash-link-kontakti-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 50, 2654 px)] | 1-25pct@+0.067s [bg 247, DARK icons (mean 50, 2654 px)] | 2-50pct@+0.133s [bg 247, DARK icons (mean 50, 2654 px)] | 3-75pct@+0.167s [bg 247, DARK icons (mean 50, 2654 px)] | 4-landed@+0.167s [bg 247, DARK icons (mean 50, 2654 px)] | 5-after@+0.167s [bg 247, DARK icons (mean 50, 2654 px)]
S-link-kontakti-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-kontakti-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-link-kontakti-5x (emu): FRAMES: 280 recorded frames (0.00–17.33 s) → 521 frames at 30 fps
S-link-kontakti-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... cmp=org.chyavorec.app/.MainActivity } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 
S-link-kontakti-5x then: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-kontakti-5x: 521 frames; splash-like frames 119–324 (6.83 s on screen); the exit from 10.80 s; frames in the 1600 ms flight window: 60; luminance there [240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 244, 244, 244, 244, 244, 244, 244, 244, 244, 243, 243, 243, 243, 243, 243, 243, 242, 242, 242, 242, 242, 242, 242, 242, 242, 242, 242, 242, 242, 238, 238, 238, 238, 238, 238, 238, 238, 238, 238, 238, 238, 238, 238, 238, 238]; FLASH: none
SPLASH splash-link-kontakti-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2662 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 50, 2662 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 49, 2662 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 49, 2662 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 50, 2662 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 49, 2662 px)]
S-link-kontakti-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-link-events-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-link-events-5x (emu): FRAMES: 249 recorded frames (0.00–17.19 s) → 517 frames at 30 fps
S-link-events-5x launch: Starting: Intent { act=android.intent.action.VIEW dat=https://chyavorec.org/... pkg=org.chyavorec.app } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 6187 WaitTime:
S-link-events-5x then: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-link-events-5x: 517 frames; splash-like frames 129–305 (5.87 s on screen); the exit from 10.17 s; frames in the 1600 ms flight window: 61; luminance there [240, 240, 240, 240, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 239, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239, 239]; FLASH: none
SPLASH splash-link-events-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 46, 2447 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 46, 2447 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 46, 2447 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 46, 2447 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 46, 2447 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 46, 2447 px)]
S-link-events-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-notif-messages-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-notif-messages-5x (emu): FRAMES: 217 recorded frames (0.00–17.26 s) → 519 frames at 30 fps
S-notif-messages-5x launch: Starting: Intent { cmp=org.chyavorec.app/.OpenLink (has extras) } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 5242 WaitTime: 5272 Complete 
S-notif-messages-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-notif-messages-5x: 519 frames; splash-like frames 121–409 (9.60 s on screen); the exit from 13.63 s; frames in the 1600 ms flight window: 61; luminance there [240, 240, 240, 240, 236, 236, 236, 236, 236, 236, 236, 236, 236, 236, 236, 236, 236, 230, 230, 230, 230, 230, 230, 230, 230, 230, 230, 206, 206, 206, 206, 206, 207, 207, 207, 207, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 193, 192, 192, 192, 192, 192, 192, 192, 192, 192, 190, 190, 190]; FLASH: none
SPLASH splash-notif-messages-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2635 px)] | 1-25pct@+0.400s [bg 247, DARK icons (mean 49, 2635 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 49, 2635 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 49, 2635 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 50, 2667 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 50, 2667 px)]
S-notif-messages-5x: FATAL(any process)=0 of the app=0 ANR=0
## S-notif-events-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-notif-events-1x (emu): FRAMES: 130 recorded frames (0.00–9.02 s) → 272 frames at 30 fps
S-notif-events-1x launch: Starting: Intent { cmp=org.chyavorec.app/.OpenLink (has extras) } Status: ok LaunchState: COLD Activity: org.chyavorec.app/.MainActivity TotalTime: 3811 WaitTime: 3844 Complete 
S-notif-events-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-notif-events-1x: 272 frames; splash-like frames 96–260 (5.47 s on screen); the exit from 8.67 s; frames in the 320 ms flight window: 15; luminance there [240, 240, 240, 240, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246, 246]; FLASH: none
SPLASH splash-notif-events-1x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2658 px)] | 1-25pct@+0.067s [bg 247, DARK icons (mean 49, 2658 px)] | 2-50pct@+0.133s [bg 247, DARK icons (mean 49, 2658 px)] | 3-75pct@+0.233s [bg 247, DARK icons (mean 50, 2662 px)] | 4-landed@+0.367s [bg 247, DARK icons (mean 49, 2658 px)] | 5-after@+0.367s [bg 247, DARK icons (mean 49, 2658 px)]
S-notif-events-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-R. Reduced motion
REC splash-reduced (emu): FRAMES: 126 recorded frames (0.07–8.30 s) → 248 frames at 30 fps
SPLASH splash-reduced: 248 frames; splash-like frames 100–232 (4.40 s on screen); the exit from 7.80 s; frames in the 320 ms flight window: 19; luminance there [240, 240, 240, 240, 246, 233, 233, 233, 233, 233, 233, 233, 233, 233, 233, 233, 233, 233, 233]; FLASH: none
SPLASH splash-reduced picks: 0-splash@+0.000s [bg 247, DARK icons (mean 49, 2658 px)] | 1-25pct@+0.067s [bg 247, DARK icons (mean 49, 2658 px)] | 2-50pct@+0.133s [bg 247, DARK icons (mean 49, 2658 px)] | 3-75pct@+0.233s [bg 247, DARK icons (mean 49, 2658 px)] | 4-landed@+0.367s [bg 247, DARK icons (mean 49, 2658 px)] | 5-after@+0.500s [bg 247, DARK icons (mean 49, 2658 px)]
S-R: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE on: low_power=1; mIsPowered=false mIsPowered=false 
## S-powersave-1x. Cold start with the screen recorded (1.2.51, API 36, animator scale 1, night no)
REC splash-powersave-1x (emu): FRAMES: 139 recorded frames (0.00–9.06 s) → 273 frames at 30 fps
S-powersave-1x launch: Status: ok LaunchState: COLD TotalTime: 3217 WaitTime: 3325 
S-powersave-1x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: 
SPLASH splash-powersave-1x: 273 frames; splash-like frames 97–254 (5.23 s on screen); the exit from 8.47 s; frames in the 320 ms flight window: 22; luminance there [26, 26, 26, 26, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20]; FLASH: none
SPLASH splash-powersave-1x picks: 0-splash@+0.000s [bg 20, LIGHT icons (mean 225, 1169 px)] | 1-25pct@+0.067s [bg 20, LIGHT icons (mean 225, 1169 px)] | 2-50pct@+0.133s [bg 20, LIGHT icons (mean 225, 1169 px)] | 3-75pct@+0.233s [bg 20, LIGHT icons (mean 225, 1169 px)] | 4-landed@+0.367s [bg 20, LIGHT icons (mean 225, 1169 px)] | 5-after@+0.600s [bg 20, LIGHT icons (mean 225, 1170 px)]
S-powersave-1x: FATAL(any process)=0 of the app=0 ANR=0
## S-powersave-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-powersave-5x (emu): FRAMES: 207 recorded frames (0.00–17.29 s) → 520 frames at 30 fps
S-powersave-5x launch: Status: ok LaunchState: COLD TotalTime: 5148 WaitTime: 5156 
S-powersave-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: 
SPLASH splash-powersave-5x: 520 frames; splash-like frames 111–408 (9.90 s on screen); the exit from 13.60 s; frames in the 1600 ms flight window: 61; luminance there [26, 26, 26, 26, 49, 49, 49, 49, 49, 49, 49, 49, 49, 49, 49, 49, 46, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 52, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56, 56]; FLASH: none
SPLASH splash-powersave-5x picks: 0-splash@+0.000s [bg 20, LIGHT icons (mean 225, 1169 px)] | 1-25pct@+0.400s [bg 20, LIGHT icons (mean 192, 1493 px)] | 2-50pct@+0.800s [bg 20, LIGHT icons (mean 192, 1525 px)] | 3-75pct@+1.200s [bg 20, LIGHT icons (mean 193, 1534 px)] | 4-landed@+1.633s [bg 20, LIGHT icons (mean 193, 1531 px)] | 5-after@+2.200s [bg 20, LIGHT icons (mean 193, 1531 px)]
S-powersave-5x: FATAL(any process)=0 of the app=0 ANR=0
POWER SAVE off: low_power=0; mIsPowered=true mIsPowered=true 
## S-night-light-5x. Cold start with the screen recorded (1.2.51, API 36, animator scale 5, night no)
REC splash-night-light-5x (emu): FRAMES: 191 recorded frames (0.00–17.20 s) → 517 frames at 30 fps
S-night-light-5x launch: Status: ok LaunchState: COLD TotalTime: 5557 WaitTime: 5592 
S-night-light-5x then: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. пророк Даниил" text="Честит имен ден на Даниел, Даниела, Данаил, Дани и всич; bars: LIGHT_STATUS_BAR apr=LIGHT_STATUS_BARS LIGHT_NAVIGATION_BARS 
SPLASH splash-night-light-5x: 517 frames; splash-like frames 131–410 (9.30 s on screen); the exit from 13.67 s; frames in the 1600 ms flight window: 61; luminance there [240, 240, 240, 240, 235, 235, 235, 235, 235, 235, 235, 235, 235, 235, 235, 235, 235, 235, 235, 228, 228, 228, 228, 228, 228, 205, 205, 205, 205, 205, 205, 205, 205, 205, 205, 205, 205, 205, 205, 205, 194, 194, 194, 194, 194, 194, 194, 194, 194, 194, 192, 192, 192, 192, 192, 192, 192, 192, 192, 191, 191]; FLASH: none
SPLASH splash-night-light-5x picks: 0-splash@+0.000s [bg 247, DARK icons (mean 50, 2663 px)] | 1-25pct@+0.400s [bg 248, DARK icons (mean 50, 2664 px)] | 2-50pct@+0.800s [bg 247, DARK icons (mean 49, 2659 px)] | 3-75pct@+1.200s [bg 247, DARK icons (mean 49, 2659 px)] | 4-landed@+1.633s [bg 247, DARK icons (mean 50, 2661 px)] | 5-after@+2.200s [bg 247, DARK icons (mean 51, 2683 px)]
S-night-light-5x: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32s_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32s_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 65 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Студен старт · 20 | Първи кадър: медиана 3686 мс, последен 5325 мс | Пълно показване: медиана 4393 мс, последно 5884 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Студен старт · 20" text="Първи кадър: медиана 3686 мс, последен 5325 мс" text="Пълно показване: медиана 4393 мс, последно 5884 мс" text="Няма записани грешки." content-desc="Назад
APP W/E lines (pids ['4353', '5271', '5438', '6035', '6269', '6475', '6702', '6879', '7061', '7247', '7424', '7602', '7772', '7990', '8204', '8401', '8587', '8766', '8932', '9099', '9572']): 1316 in 27 groups
     404  W/Codec2Client: query -- param skipped: index = #.
     286  W/ColorUtils: expected specified color aspects (#:#:#:#)
     122  W/HWUI: Image decoding logging dropped!
     101  E/MediaCodec: Media Quality Service not found.
     101  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     101  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      21  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      21  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      21  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      21  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      21  W/HWUI: Unknown dataspace #
      21  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      21  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      17  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#a#
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@d#bf#f
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@f#d#c
       4  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@d#e
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#b#
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#f
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bfcec#-a#-#f#-#e#d-#d#a#d#d#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object v#.t(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#ce#
contact sheets: 66 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4353', '5271', '5438', '6035', '6269', '6475', '6702', '6879', '7061', '7247', '7424', '7602', '7772', '7990', '8204', '8401', '8587', '8766', '8932', '9099', '9572']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 127
   skipped-frames events=127 max=248 total=7288
== Davey: 314
   davey events=314 max=5285ms median=1000ms
== NativeLink: 20
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32t_36x

```
part w32t_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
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
first-install catalogue results after 3798 ms
## T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape — 1.2.51 (1.2.51)
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
## NH-tab-land. Начало: greeting, quick actions, then to the end (1.2.51, 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1)
CAP tablet-land/tab-land-home-top: targets=20 MISSING=4 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=41 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
HOME tab-land-top: greeting [NONE] (Sofia 07 h → expected „Добро утро…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
CAP tablet-land/home-tab-land-gallery-section: targets=23 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
HOME gallery section (home-tab-land): header at y=202; nodes below it:  Начало , Каталог , Моето , Новини , Още , Всички снимки , Снимка 1 , Фотодокументална изложба ,
CAP tablet-land/tab-land-home-end: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Място 1
HOME-END tab-land: 13 swipes in 62 s, uiautomator dump failures 0; last texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Място 1" content-desc="Далечният морето" content-desc="Място 2" ; front app
GFX home-scroll-tab-land frames=  103  janky=101 (98.06%)  p50=450ms p90=850ms p95=950ms p99=1000ms  slowUI=42 slowDraw=101 highInput=2
HOME tab-land: FATAL(any process)=0 of the app=0 ANR=0
## T1. Начало on the tablet: slow scroll to the end (short swipes), gfxinfo
CAP tablet-land/tab-land-home-end-slow: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Място 1
GFX home-slow-tab-land frames=  487  janky=484 (99.38%)  p50=600ms p90=900ms p95=950ms p99=1000ms  slowUI=240 slowDraw=484 highInput=3
TSLOW: 60 swipes; FATAL(any process)=0 of the app=0 ANR=0
## NQ-tab-land. Quick actions on Начало → where they lead (1.2.51)
QA tab-land „Събития“ @ 1836 1168 → front app; back arrow no; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Новини" 
QA tab-land „Галерия“ @ 2034 1247 → front app; back arrow yes; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" 
QA tab-land „За читалището“ @ 2231 1129 → front app; back arrow yes; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи
QA tab-land „Контакти“ @ 2429 1191 → front app; back arrow yes; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалищ
QA tab-land gallery photo @ 1023 985 → content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; text="1 / 9"
QA tab-land „Всички снимки“ → text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
QA tab-land: FATAL(any process)=0 of the app=0 ANR=0
## NA-tab-land. „За читалището“ story (1.2.51)
ABOUT tab-land-about opened: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" 
CAP tablet-land/tab-land-about-01-hero: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-land/tab-land-about-02-history: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=56 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-land/tab-land-about-04-groups-horo: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=46 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-land/tab-land-about-05-clubs: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=58 ellipsized=1 [Клубът на доброволеца обединяв] | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-land/tab-land-about-06-achievements: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=57 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-land/tab-land-about-07-projects: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=53 ellipsized=1 [Проектът „Традиция, възродена ] | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-land/tab-land-about-09-bottom: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=2 SMALL(<48dp)=0 | front: app | texts=46 ellipsized=1 [НЧ „Васил Левски – 1922“ реали] | Начало · Каталог · Моето · Новини · Още · Съобщения
ABOUT tab-land-about: 33 swipes; sections seen: 02-history 04-groups-horo 05-clubs 06-achievements 07-projects; bottom: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" 
ABOUT tab-land from Още: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" 
CAP tablet-land/tab-land-about-from-more: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=2 SMALL(<48dp)=0 | front: app | texts=46 ellipsized=1 [НЧ „Васил Левски – 1922“ реали] | Начало · Каталог · Моето · Новини · Още · Съобщения
ABOUT tab-land: FATAL(any process)=0 of the app=0 ANR=0
## NP-tab-land. The four palettes in Settings (1.2.51, 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1)
CAP tablet-land/tab-land-pal-0-picker: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
PALETTE tab-land at the start: current (under „Палитра“) [Яворец]; selected option ['Яворец']
CAP tablet-land/tab-land-pal-levski: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
PALETTE tab-land → levski: current (under „Палитра“) [Левски]; selected option ['Левски']
CAP tablet-land/tab-land-pal-shevitsa: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
PALETTE tab-land → shevitsa: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP tablet-land/tab-land-pal-night: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
PALETTE tab-land → night: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CAP tablet-land/tab-land-pal-yavorets: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
PALETTE tab-land → yavorets: current (under „Палитра“) [Яворец]; selected option ['Яворец']
PALETTE tab-land: FATAL(any process)=0 of the app=0 ANR=0
## NT-tab-land. The reading thread: the longest news article and the site page /history (1.2.51)
THREAD tab-land-article opened https://chyavorec.org/news/chetem-zaedno-madrostta-na-pokoleniyata: front app; text="Начало" text="Каталог" text="Моето" text="Новини" 
CAP tablet-land/tab-land-article-0-top: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-land/tab-land-article-2-scrolled: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
THREAD tab-land-article after 2 swipes: THREAD: row y=176 (88 dp), drawn 95 % of the width; thread colour (245, 240, 232), rest (205, 191, 177)
CAP tablet-land/tab-land-article-4-scrolled: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
THREAD tab-land-article after 4 swipes: THREAD: none found under the top bar
CAP tablet-land/tab-land-article-9-end: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
THREAD tab-land-article at the end: THREAD: none found under the top bar
THREAD tab-land-article top: THREAD: row y=202 (101 dp), drawn 30 % of the width; thread colour (245, 240, 232), rest (233, 222, 193) (expected none at the top)
THREAD tab-land-history opened https://chyavorec.org/history: front app; text="Начало" text="Каталог" text="Моето" text="Новини" 
CAP tablet-land/tab-land-history-0-top: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
CAP tablet-land/tab-land-history-2-scrolled: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=39 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
THREAD tab-land-history after 2 swipes: THREAD: row y=94 (47 dp), drawn 8 % of the width; thread colour (245, 240, 232), rest (188, 181, 172)
CAP tablet-land/tab-land-history-4-scrolled: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=40 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
THREAD tab-land-history after 4 swipes: THREAD: row y=94 (47 dp), drawn 8 % of the width; thread colour (245, 240, 232), rest (188, 181, 172)
CAP tablet-land/tab-land-history-9-end: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
THREAD tab-land-history at the end: THREAD: row y=94 (47 dp), drawn 8 % of the width; thread colour (245, 240, 232), rest (188, 181, 172)
THREAD tab-land-history top: THREAD: row y=94 (47 dp), drawn 8 % of the width; thread colour (245, 240, 232), rest (188, 181, 172) (expected none at the top)
THREAD tab-land-short opened https://chyavorec.org/news/s-horo-i-pesen-vav-voditsa: front app; text="Начало" text="Каталог" text="Моето" text="Новини" 
CAP tablet-land/tab-land-short-0-top: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=33 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-land/tab-land-short-2-scrolled: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=33 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
THREAD tab-land-short after 2 swipes: THREAD: row y=190 (95 dp), drawn 60 % of the width; thread colour (245, 240, 232), rest (139, 143, 147)
CAP tablet-land/tab-land-short-4-scrolled: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=33 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
THREAD tab-land-short after 4 swipes: THREAD: row y=190 (95 dp), drawn 60 % of the width; thread colour (245, 240, 232), rest (139, 143, 147)
CAP tablet-land/tab-land-short-9-end: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=33 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
THREAD tab-land-short at the end: THREAD: row y=190 (95 dp), drawn 60 % of the width; thread colour (245, 240, 232), rest (139, 143, 147)
THREAD tab-land-short top: THREAD: row y=182 (91 dp), drawn 60 % of the width; thread colour (245, 240, 232), rest (207, 206, 205) (expected none at the top)
THREAD tab-land: FATAL(any process)=0 of the app=0 ANR=0
## NB-tab-land. „За приложението“: the bottom with the creator logo and phdigital.eu; the link (1.2.51)
CAP tablet-land/tab-land-appabout-bottom: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=38 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
APPABOUT tab-land bottom: phdigital.eu text absent; link node [content-desc="Създател: phdigital.eu — отвори сайта"] clickable 1900 1283 | Създател: phdigital.eu — отвори сайта | (1289, 1078, 2512, 1488) 
APPABOUT tab-land tap on the creator link @ 1900 1283: front now com.android.chrome/org.chromium.chrome.browser.firstrun.FirstRunActivity; intent: 12-17 05:44:39.983   646  1094 I ActivityTaskManager: START u0 {act=android.intent.action.VIEW dat=https://phdigital.eu/... xflg=0x4 cmp=com.android.chrome/com.google.android.apps.chrome.IntentDispatcher (has extras)} with LAUNCH_MULTIPLE from uid 10216 (sr=23 12-17 05:44:39.983  1013  1045 V WindowManagerShell: Transition requested (#26): android.os.BinderProxy@bd50cff TransitionRequestInfo { type = OPEN, triggerTask = TaskInfo{userId=0 taskId=9 effectiveUid=10216 displayId=0 isRunning=true baseIntent=Intent { act= 
APPABOUT tab-land: FATAL(any process)=0 of the app=0 ANR=0
## T2. Rotation of the new screens
CAP tablet-land/r-home-top-land: targets=20 MISSING=4 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=41 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-land/r-home-top-port: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=46 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-land/r-home-top-land2: targets=20 MISSING=4 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=41 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
ROTATE home-top: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land/r-home-end-land: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Място 1
CAP tablet-land/r-home-end-port: targets=27 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дъхът на спомените — том 3
CAP tablet-land/r-home-end-land2: targets=32 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дъхът на спомените — том 3
ROTATE home-end: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land/r-about-top-land: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимки от сайта
CAP tablet-land/r-about-top-port: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
CAP tablet-land/r-about-top-land2: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
ROTATE about-top: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land/r-about-scrolled-land: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
CAP tablet-land/r-about-scrolled-port: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=29 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
CAP tablet-land/r-about-scrolled-land2: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Историческа снимка на читали · НАРОДНО ЧИТАЛИЩЕ · „Васил Левски – 1922“ · с. Яворец · основано през 19 · Народно читалище „Васил Левс · 1922
ROTATE about-scrolled: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land/r-article-mid-land: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=29 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-land/r-article-mid-port: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Четем заедно – мъдростта на  · БИБЛИОТЕКА  ·  11 ноември 20 · Четем заедно – мъдростта на  · НЧ „Васил Левски – 1922“ – с · На 25 ноември 2026 г. от 10: · Инициативата е посветена на 
CAP tablet-land/r-article-mid-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE article-mid: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land/r-history-mid-land: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=43 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-land/r-history-mid-port: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Над 100 години история · Пазители на духа и паметта · Народно читалище „Васил Левс · Историческа снимка на читали · Историческа снимка на читали · Читалищната сграда — архивна
CAP tablet-land/r-history-mid-land2: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=0 | Над 100 години история · Пазители на духа и паметта · Народно читалище „Васил Левс · Историческа снимка на читали · Назад · История на читалището
ROTATE history-mid: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land/r-palette-picker-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=48 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дари спомен
CAP tablet-land/r-palette-picker-port: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP tablet-land/r-palette-picker-land2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
ROTATE palette-picker: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-land/r-palette-night-land: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP tablet-land/r-palette-night-port: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP tablet-land/r-palette-night-land2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
ROTATE palette-night: front app; FATAL(any process)=0 of the app=0 ANR=0
T2: FATAL(any process)=0 of the app=0 ANR=0
## TR-tablet-rot. Rotation on every main screen (1.2.51)
CAP tablet-rot/r-home-land: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимка 1
CAP tablet-rot/r-home-port: targets=28 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимка 1
CAP tablet-rot/r-home-land2: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Снимка 1
ROTATE home: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-catalog-land: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=53 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-land2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-shelf-land: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-shelf-port: targets=51 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=20 | front: app | texts=57 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-shelf-land2: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE shelf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-catalog-book-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | "Ох..." · Джиан, Филип · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP tablet-rot/r-catalog-book-land2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog-book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-book-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря днес в 08
CAP tablet-rot/r-book-land2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-my-land: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-rot/r-my-port: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
CAP tablet-rot/r-my-land2: targets=12 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
ROTATE my: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-news-land: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-news-port: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-news-land2: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE news: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-article-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-article-port: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP tablet-rot/r-article-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE article: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-events-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-events-port: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=73 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-events-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE events: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-event-leaf-land: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
CAP tablet-rot/r-event-leaf-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
CAP tablet-rot/r-event-leaf-land2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Напомни ми · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг
ROTATE event-leaf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-more-land: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-more-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-more-land2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
ROTATE more: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-gallery-land: targets=28 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-gallery-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP tablet-rot/r-gallery-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
ROTATE gallery: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-album-land: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot/r-album-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot/r-album-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
ROTATE album: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-photo-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot/r-photo-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot/r-photo-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
ROTATE photo: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-settings-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=48 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дари спомен
CAP tablet-rot/r-settings-port: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP tablet-rot/r-settings-land2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
ROTATE settings: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-contacts-land: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot/r-contacts-port: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot/r-contacts-land2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
ROTATE contacts: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-search-land: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot/r-search-port: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot/r-search-land2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
ROTATE search: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-scanner-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot/r-scanner-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot/r-scanner-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
ROTATE scanner: front app; FATAL(any process)=0 of the app=0 ANR=0
ROTATIONS tablet-rot: FATAL(any process)=0 of the app=0 ANR=0
## NH-tab-port. Начало: greeting, quick actions, then to the end (1.2.51, 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-port/tab-port-home-top: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=46 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
HOME tab-port-top: greeting [NONE] (Sofia 08 h → expected „Добро утро…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
CAP tablet-port/home-tab-port-gallery-section: targets=30 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=55 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
HOME gallery section (home-tab-port): header at y=889; nodes below it:  Начало , Каталог , Моето , Новини , Още , Всички снимки , Снимка 1 , Фотодокументална изложба ,
CAP tablet-port/tab-port-home-end: targets=27 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дъхът на спомените — том 3
HOME-END tab-port: 9 swipes in 45 s, uiautomator dump failures 0; last texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" ; front app
GFX home-scroll-tab-port frames=   73  janky=73 (100.00%)  p50=500ms p90=950ms p95=950ms p99=1150ms  slowUI=35 slowDraw=73 highInput=0
HOME tab-port: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32t_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w32t_36x app FATAL blocks: 0; ANR of the app: 0
12-17 05:23:23.401   646  2946 E ActivityManager: ANR in com.google.android.gms.persistent
12-17 05:23:23.401   646  2946 E ActivityManager: PID: 1397
12-17 05:23:23.401   646  2946 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 111 screens analysed, 0 dumps failed; totals MISSING=25 DOUBLE=0 SAME-LABEL=4 SMALL(<48dp)=84
== MISSING: 13 distinct
   View@[1738,1519][1935,1600]  [3 screens: r-home-top-land, r-home-top-land2, tab-land-home-top]
   View@[1935,1519][2132,1600]  [3 screens: r-home-top-land, r-home-top-land2, tab-land-home-top]
   View@[2132,1519][2330,1600]  [3 screens: r-home-top-land, r-home-top-land2, tab-land-home-top]
   View@[2330,1519][2528,1600]  [3 screens: r-home-top-land, r-home-top-land2, tab-land-home-top]
   View@[329,1521][1207,1600]  [2 screens: r-my-land, r-my-land2]
   View@[329,1274][1041,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1073,1274][1785,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1817,1274][2528,1536]  [2 screens: r-news-land, r-news-land2]
   View@[393,0][1610,28]  [1 screens: home-tab-land-gallery-section]
   View@[160,2539][1600,2560]  [1 screens: r-home-port]
   View@[1273,1460][1676,1556]  [1 screens: r-gallery-land]
   View@[1700,1460][2102,1556]  [1 screens: r-gallery-land]
   View@[2126,1460][2528,1556]  [1 screens: r-gallery-land]
== SMALL: 16 distinct
   'Запази: Ден на четенето 2026 –'  [12 screens: r-article-land, r-article-land2, r-article-mid-land, r-article-mid-land2, tab-land-article-0-top, tab-land-article-2-scrolled …]
   'Снимки от сайта'  [11 screens: r-about-top-land, tab-land-appabout-bottom, tab-land-history-0-top, tab-land-history-2-scrolled, tab-land-history-4-scrolled, tab-land-history-9-end …]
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
   'Инвентарен номер 399560'  [3 screens: r-book-land, r-book-land2, r-book-port]
   'Белият морето, Радост Георгиев'  [2 screens: r-shelf-land, r-shelf-land2]
contact sheets: 14 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: tab bar not reached
WARN: Settings not found
APP W/E lines (pids ['4438', '5516', '20314']): 2204 in 31 groups
     776  W/Codec2Client: query -- param skipped: index = #.
     543  W/ColorUtils: expected specified color aspects (#:#:#:#)
     199  W/HWUI: Image decoding logging dropped!
     195  E/MediaCodec: Media Quality Service not found.
     195  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     195  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      19  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#a#e#d
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/AMessage: failed to deliver message as target handler # is gone.
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@f#fe#
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Unknown dataspace #
       3  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#dbd#
       2  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=b#ee#-#b-#c#d-abb#-ec#bd, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object v#.t(java.lang.Object)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object fr.t(java.lang.Object)
       1  W/g.chyavorec.app: Missing inline cache for void u#.u()
       1  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
contact sheets: 15 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4438', '5516', '20314']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 44
   skipped-frames events=44 max=57 total=1546
== Davey: 340
   davey events=340 max=1416ms median=830ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w32u_26

```
part w32u_26; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
## U0. Install 1.2.50 (1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh
installed base: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134;  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1807 ms
## U1. On 1.2.50: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 4 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
CAP base/b-bell-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 30 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
CAP base/b-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.50: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP base/b-palette: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE on 1.2.50: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP base/b-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
STATE before: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE before: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 14 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.51 over 1.2.50, then the first launch
adb install -r: Success; now:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
first launch after the update: Status: ok TotalTime: 1218 WaitTime: 1229 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="1
CAP upgraded/u-01-first-screen: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
HOME upgraded: greeting [text="Добър вечер"] (Sofia 22 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7728
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE after-open: app jobs in JobScheduler: 4 [JOB #u0a79/4: JOB #u0a79/5: JOB #u0a79/6: JOB #u0a79/7: ]
## U3. After the update: the bells, „Искам да прочета“, the palette, every tab
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.51: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-palette: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
CAP upgraded/u-tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=54 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Стани член · Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32u_26 (API 26, 1.2.51): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w32u_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 15 screens analysed, 0 dumps failed; totals MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=11
== MISSING: 1 distinct
   View@[1045,222][1080,348]  [1 screens: u-tab-news]
== SMALL: 10 distinct
   'Виж публикацията'  [2 screens: b-bell-ignazhden, u-leaf-ignazhden]
   'Разклащане за „Изненадай ме“'  [1 screens: b-palette]
   'Коледа — Дядо Коледа пристига'  [1 screens: b-home]
   'Сезонни украси'  [1 screens: u-palette]
   'Известия'  [1 screens: u-tab-my]
   'Всички'  [1 screens: u-tab-news]
   'Библиотека'  [1 screens: u-tab-news]
   'Народен обичай'  [1 screens: u-tab-news]
   'СБ 105 г. от рождението на Бла'  [1 screens: u-tab-news]
   'Стани член Заявление · 2,00 € '  [1 screens: u-tab-more]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: няма | Първи старт след обновяването | Първи кадър 1193 мс, пълно показване 1637 мс | Студен старт · 1 | Първи кадър: медиана 1254 мс, последен 1254 мс | Пълно показване: медиана 1662 мс, последно 1662 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1193 мс, пълно показване 1637 мс" text="Студен старт · 1" text="Първи кадър: медиана 1254 мс, последен 1254 мс" text="Пълно показв
APP W/E lines (pids ['5548', '7728', '9537']): 15 in 6 groups
       4  E/eglCodecCommon: glUtilsParamSize: unknow param #
       3  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       3  E/ResourceType: Style contains key with bad entry: #
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#d#-#-#d#-ae#-e#fa#f#bdd, generation=#)
       1  W/ImageReader_JNI: Unable to acquire a buffer item, very likely client tried to acquire more than maxImages buffers
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5548', '7728', '9537']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=33 total=128
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w32u_36x

```
part w32u_36x; APK: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
base APK: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.51 0690d96 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001100; update manifest: the real one (releases/latest) size 5088266 bytes
installed:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## U0. Install 1.2.50 (1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh
installed base: 1.2.50 10f56a2 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001000; update manifest: the real one (releases/latest) size 4929134;  versionCode=2001000 minSdk=26 targetSdk=37  versionName=1.2.50 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5868 ms
## U1. On 1.2.50: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 4 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 30 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
CAP base/b-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.50: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP base/b-palette: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE on 1.2.50: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP base/b-home: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Лента за търсене · Търси книга, новина, събитие · Сканирай баркод
STATE before: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE before: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 14 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.51 over 1.2.50, then the first launch
adb install -r: Success; now:  versionCode=2001100 minSdk=26 targetSdk=37  versionName=1.2.51 
first launch after the update: Status: ok LaunchState: COLD TotalTime: 4159 WaitTime: 4172 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="1
CAP upgraded/u-01-first-screen: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
HOME upgraded: greeting [text="Добър вечер"] (Sofia 22 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7799
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE after-open: app jobs in JobScheduler: 0 []
## U3. After the update: the bells, „Искам да прочета“, the palette, every tab
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.51: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-palette: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
CAP upgraded/u-tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=17 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=26 ellipsized=0 | Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w32u_36x (API 36, 1.2.51): FATAL(any process)=0 of the app=0 ANR=2; FATAL lines 0, ANR lines 3, app process deaths 0
W30C w32u_36x app FATAL blocks: 0; ANR of the app: 0
12-16 20:24:41.656   611  2573 E ActivityManager: ANR in com.google.android.gms.persistent
12-16 20:24:41.656   611  2573 E ActivityManager: PID: 1383
12-16 20:24:41.656   611  2573 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-16 20:25:13.810   611  3640 E ActivityManager: ANR in com.google.android.gms.persistent
12-16 20:25:13.810   611  3640 E ActivityManager: PID: 2786
12-16 20:25:13.810   611  3640 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
--
12-16 20:26:18.464   611  4560 E ActivityManager: ANR in com.google.android.gms.persistent
12-16 20:26:18.464   611  4560 E ActivityManager: PID: 3732
12-16 20:26:18.464   611  4560 E ActivityManager: Reason: executing service com.google.android.gms/.geotimezone.GeoTimeZoneService, waited 26694ms
A11Y AGG: 15 screens analysed, 0 dumps failed; totals MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=9
== MISSING: 3 distinct
   View@[42,361][1038,424]  [1 screens: u-tab-news]
   View@[42,296][1038,322]  [1 screens: u-tab-more]
   View@[42,2083][1038,2127]  [1 screens: u-tab-more]
== SMALL: 7 distinct
   ''  [2 screens: u-tab-more, u-tab-news]
   'Коледа — Дядо Коледа пристига'  [1 screens: b-home]
   'Известия'  [1 screens: u-tab-my]
   'Всички'  [1 screens: u-tab-news]
   'Библиотека'  [1 screens: u-tab-news]
   'Народен обичай'  [1 screens: u-tab-news]
   '15 Силивистри Св. Силвестър по'  [1 screens: u-tab-news]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.51 (2001100) | Профил: чака | Първи старт след обновяването | Първи кадър 3906 мс, пълно показване 5085 мс | Студен старт · 1 | Първи кадър: медиана 3198 мс, последен 3198 мс | Пълно показване: медиана 4085 мс, последно 4085 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.51 (2001100)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 3906 мс, пълно показване 5085 мс" text="Студен старт · 1" text="Първи кадър: медиана 3198 мс, последен 3198 мс" text="Пълно показв
APP W/E lines (pids ['3934', '7799', '9765']): 268 in 25 groups
      80  W/Codec2Client: query -- param skipped: index = #.
      63  W/ColorUtils: expected specified color aspects (#:#:#:#)
      21  W/HWUI: Image decoding logging dropped!
      21  E/MediaCodec: Media Quality Service not found.
      21  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      21  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=h#@cab#
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#a#
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=fa#-#fc#-#-#-#bdedabbd#af, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object l#.t(java.lang.Object)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at ze# jh#.g(int)(r#-map-id-#aa#f#a#c#b#db#b
       1  W/g.chyavorec.app: Missing inline cache for void bx#.u()
       1  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at void du#.flush()(r#-map-id-#b#e#c#b
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=cd#@#dee#
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3934', '7799', '9765']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 33
   skipped-frames events=33 max=179 total=1668
== Davey: 139
   davey events=139 max=4076ms median=823ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 3 block(s) {'ANR': 3} → crashes.txt
```

