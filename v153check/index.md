# Check of the 1.2.53 candidate 531f9d4a (wave33/integ) against 1.2.52 (main 7b8eaa66)

## Results (pass / fail, with the evidence)

Runs (debug/w30-check): 50270433492 (run 1, all 18 parts — A crawl, C cold start, D release upgrade are from it),
50278785716 (run 2: B animation parts, reader parts w33r*/w33s_36x, devDebug upgrade w33d*), 50286384527 (run 3:
w33o_36x — owner set, holidays on API 36, „Дари спомен“). Each folder holds the last run of that part. Recordings:
`frames/an-*` (whole recording, ~4 frames/s), `sheets/an-*`, full-size picks in `shots/owner/anim/`.

| part | result | evidence |
|---|---|---|
| A crash crawl (API 26, 36, tablet) | PASS — 0 app FATAL, 0 app ANR in all 19 parts | `w33f_26`, `w33f_36x` (49–52 crawl targets, 20 rotations of the new screens, scanner opened/closed 3×, pull-to-refresh on 9 screens), `w33t_36x` (1600x2560 landscape + rotation + portrait); only ANRs: com.google.android.gms.persistent (w33r_36x, w33u_36x) |
| B animations play | PASS for 13 of 15; 2 not reachable on the emulator (scanner beam, join envelope) | see the table below |
| B reduced motion | PASS — static final frames, no confetti, no card issue | `w33bm_36x`, `w33bm_26`, `w33rm_36x`, `w33s_36x/frames/an-stamp-reduced` |
| C cold start | PASS — no regression; Lottie not loaded on the startup path | `w33c_36x/cs-summary.txt` |
| D upgrade 1.2.52 → 1.2.53 | PASS (one note) | `w33u_26`, `w33u_36x`, `w33d_26`, `w33d_36x` |
| E APK size | +54 707 B (+53.4 KiB, +1.08 %) | `size/apk-delta.txt` |
| F owner screenshots | 20 phone-light + 6 Нощ | `w33o_36x/shots/owner/curated-phone-light/`, `curated-night/` |

### B — each animation (API 36 light unless noted; dark `w33bd_36x`, Нощ `w33bn_36x`, API 26 `w33bl_26`)
1. Pull-to-refresh shevitsa row — PASS: Home, Каталог, Новини, Събития, Галерия, За читалището, Контакти, Документи,
   Съобщения, „Моите книги“ (`frames/an-refresh-*`). Note: on Home the disk sits over the header title while it refreshes.
2. Page-flip book + „Прелистваме каталога…/новините…“ — PASS (first loads with the app's connections dropped): `w33bl_36x/frames/an-book-*`.
3. „Върната“ stamp — PASS on the devstamp test build (demo reader returns „Под игото“, pull to refresh): seal, ink drops,
   book slides into „Прочетени книги“ (`w33s_36x/frames/an-stamp-light|dark`); reduced: the printed seal at once.
4. Hourglass — PASS: Home due card (overdue +3) and „Моите книги“ beside „+3“ and „2 дни“, none beside „7“ (`w33r_36x/frames/an-loans-light`, `an-due-home-light`).
5. Card issued — PASS: drawer → card → logo on the first sign-in (`w33r_36x/frames/an-login-first-light`, also after
   a cleared app in dark); NOT on sign-in again after sign-out (`an-login-again-*`), not after the upgrade with a signed-in
   reader (`card_issue_shown` = 1 on the first 1.2.53 launch; `w33d_36x/frames/an-login-after-upgrade`), not under reduced motion.
6. Confetti — PASS: first want-to-read book (+ „Първата ти книга…“ snackbar), History 25 books („Прочете 25 книги — браво!“),
   last slide of „Моята година“; once only (opened again: none); Back tapped during the confetti went through (book page and
   History closed: `TOUCH-THROUGH` lines); none under reduced motion.
7. Holidays — PASS: 25.12 star, 1.01 survachka, 1.03 martenitsa, 2.05.2027 Easter egg, 24.05 letters next to the greeting
   (`w33o_36x/frames/an-festive-*`, API 26 `w33bl_26/frames/an-festive-christmas-light`, Нощ dark `an-festive-*-nightdark`).
8. Reading lamp — PASS: lights up on Тъмна, goes out on Светла (`frames/an-lamp-*`).
9. Maple leaf — PASS: falls onto the Home hero skeleton on a first load (`w33bl_36x/frames/an-leaf-home-light` ~+9 s) and on /selo-yavorec.
10. Bagpipe + drum beside the horo — PASS (`frames/an-ensemble-*`).
11. Owl — PASS: „Няма съобщения от читалището“ (guest) and „Нямаш заети книги“ (devstamp, no loans), reader messages empty.
12. Book onto the shelf in the snackbar — PASS („Добавена в „Искам да прочета““).
13. Scanner — success frame PASS (hit sheet with the small frame for manual 399560, rotation OK); the beam NOT REACHABLE:
    the emulator has no Google code scanner module, so the screen is in the „Скенерът не е достъпен“ (OFF) state.
14. Envelope — „Дари спомен“ PASS (`w33o_36x/frames/an-envelope-donate-light`); the join form's envelope not reached (no application is ever sent).
15. Developing photo — PASS: gallery skeleton and „Дари спомен“ intro.

### C — cold start (API 36, TotalTime of `am start -W`, ms, 20 starts per build and mode, 8 alternating rounds)
| | 1.2.52 median | 1.2.53 median |
|---|---|---|
| as installed | 3905 | 3880 |
| after speed-profile | 3800 | 3784 |
Heap dump 8 s after a cold start to Начало: 2 com.airbnb.lottie classes loaded in both builds, no
LottieCompositionFactory / parser (no composition read); 107 once Settings shows the lamp (control).

### D — upgrade
Release (w33u_26/36x): bells Игнажден + Силивистри SET, want list (2 books) and palette Шевица kept; the first launch
shows no confetti; a third want book → plain „Добавена…“ snackbar. devDebug with the demo reader signed in (w33d_26/36x):
still signed in, `card_issue_shown` set on the first launch, bell / want list / Шевица kept, no card on sign-in again.
Note: the first opening of „Прочетени книги“ after the update shows the milestone confetti „Прочете 25 книги — браво!“
for a reader who already had 30 books (retroactive, once) — `w33d_36x/frames/an-dev-upgrade-history`.

### E — size
x86_64-added release builds, same key: 5 083 182 → 5 137 889 B (+54 707 B; dex +23 263, res +25 644, arsc +3 412).
CI of 531f9d4a (arm prodRelease): 5 130 673 B vs released 1.2.52 5 075 906 B = +53.5 KB.

### Found
- „Дари спомен“ shows the flying envelope and „Писмото е готово — довърши го в приложението си за имейл“ even when the system
  chooser had no app („No apps can perform this action.“): `handedOff` is set as soon as the chooser starts
  (`DonateMemoryScreen.kt` send()) — `w33o_36x/frames/an-envelope-donate-light` (+6.1 s chooser, +11.7 s envelope).
- Upgrade: retroactive milestone confetti in History for existing readers (above) — decide if intended.
- With the network unreachable / after a date jump, the splash stayed 7–9 s before Начало on API 36 (`w33bl_36x/frames/an-leaf-home-light`,
  `w33o_36x/frames/an-festive-*`) — not compared with 1.2.52; probably the existing splash wait.
- Harness notes: the emulator recorder draws FLAG_SECURE windows black, so the reader parts use devDebug builds without
  FLAG_SECURE (`w33-devstamp.py --nosecure`); the stamp/empty-loans states need the devstamp test patch (the release code skips
  return stamps for demo data). No hold, renewal, join application or e-mail was sent.


---


TEMPORARY check on debug/w30-check of the 1.2.53 candidate 531f9d4a (wave33/integ) against release 1.2.52 (main
7b8eaa66). Built as prodRelease (minified) x86_64 with a throwaway key, package org.chyavorec.app, versionCode 2001300
(1.2.52: 2001200, the same key); devDebug of 531f9d4a and of 7b8eaa66 for the demo reader (DEMO-0001); devstamp =
devDebug of 531f9d4a with `w33-devstamp.py` (test only: the demo reader can return a book, so the „Върната“ stamp and
the empty loans / messages can be reached). pixel_6 1080x2400 at 420 dpi, Bulgarian. No app code is changed. Nothing
is sent: no hold, no renewal, no membership application (the „Стани член“ form of the crawl is filled, never sent);
„Дари спомен“ stops at the system chooser, closed with Back in airplane mode — the app only hands a letter to an
e-mail app and none is chosen. The join form's envelope (shown only after a real application is sent) is not reached.

Recordings: API 36 and every devDebug part with the emulator's recorder (FLAG_SECURE screens), API 26 with the
device's screenrecord; frames at 30 fps. `MOTION` lines: the motion after the action counted in changed pixels
(270x600 grey) — small Lottie views count too; picks `-25 / -mid / -75 / -end` (+ `-atN` = N s after the start of the
motion) in `shots/owner/anim/`, the frames (small) in `frames/an-*`, contact sheets in `sheets/an-*`. Reduced motion
(animator scales 0): `→ STILL` = the final frame within 0.4 s; `CONFETTI-LIKE` = scattered change over the screen in
≥ 4 frames (on a screen that does not change otherwise). Owner screenshots (full size): `shots/owner/phone-light/`
(w33bl_36x, w33r_36x, w33s_36x), `shots/owner/phone-night/` and `phone-night-dark/` (w33bn_36x).

- A `w33f_26` / `w33f_36x` — crash crawl: every wave 33 screen (want-to-read, first loads without cache, pull-to-
  refresh on Home / Каталог / Новини / Събития / Галерия / За читалището / Контакти / Документи / Съобщения, the village
  page, Състави, the lamp, the scanner, „Дари спомен“, the holidays), each turned to landscape and back; the scanner
  opened and closed 3×; then the crawl of part_w32f. `w33t_36x` — the same on a 1600x2560 / 320 dpi tablet in
  landscape, then the rotation of every main screen and portrait.
- B `w33bl_36x` (Яворец light, + the five holidays) / `w33bd_36x` (dark) / `w33bn_36x` (Нощ light, then dark) /
  `w33bm_36x` (reduced motion); `w33bl_26` / `w33bm_26` on API 26. First loads: every cache and database deleted
  (settings kept), the emulator network at gsm speed. Holidays: the device date moved (Europe/Sofia) to 25.12.2026,
  1.01, 1.03, 2.05 (Orthodox Easter 2027) and 24.05.2027, a cold start recorded each time.
- B (reader, devDebug demo) `w33r_36x` / `w33r_26` / `w33rm_36x` (reduced): the first sign-in (card issued),
  the hourglass on the Home due card and in „Моите книги“, the History milestone confetti once (the demo history has
  ~29 books → 25), the year story's last slide, sign out + sign in again (no card), messages; w33r_36x again from a
  cleared app in dark with the back arrow tapped during the History confetti. `w33s_36x` (devstamp): „Под игото“
  returned → pull to refresh in „Моите книги“ → the stamp (light, dark, reduced); no loans → the owl; no messages.
- C `w33c_36x` — cold start TotalTime (`am start -W`), 1.2.52 and 1.2.53 alternately in 8 rounds (each a fresh
  install, 5 cold starts as installed + 5 after `cmd package compile -m speed-profile -f`) = 20 + 20 per build; heap
  dumps 8 s after a cold start to Начало (`HEAP` lines: com.airbnb.lottie classes loaded; the 1.2.53 Settings with
  the lamp as the control).
- D `w33u_26` / `w33u_36x` — 1.2.52 (release) with bells, „Искам да прочета“ and the palette Шевица, `adb install -r`
  of 1.2.53, the first launch recorded, the data after it, a third want-to-read book (no first-book confetti).
  `w33d_26` / `w33d_36x` — the same with the devDebug builds and the demo reader signed in on 1.2.52: no card issue,
  `card_issue_shown` set on the first launch, sign out + sign in again (no card), History, a third book.
- E — `size/apk-delta.txt` (publish step): the two release builds by group; without lib/x86_64 = the shipped ABIs.

Run 2 (the B parts, w33r*, w33s_36x, w33d*): run 1 measured the motion from 1.0 s of the video and ended it at the
first pause over 0.5 s, so on the software-rendered emulator most motions were cut to one frame, and only the frames
around it were kept — now the motion is measured from 0.3 s, pauses up to 1.2 s belong to it, and the small frames
cover the whole recording (~4 per second, `frames/an-*`, sheets in `sheets/an-*`). Run 1's first loads were instant
(the emulator's „network speed gsm“ does not slow the API 36 Wi-Fi): now the app's own connections are dropped with
iptables while the first loads are recorded. The emulator recorder draws FLAG_SECURE windows black (run 1: sign-in,
Моето, „Моите книги“, History were black), so the reader parts use devDebug builds without FLAG_SECURE
(`w33-devstamp.py --nosecure`: devns = 1.2.53, devbase = 1.2.52; devstamp has it too). The year story is walked by its
slides (the last but one is „Твоят читателски тип“). „Дари спомен“: the remove-photo label is „Премахни снимка 1“ now.

Run 3 (`w33o_36x`): the owner set again with the picks where the animation is (run 2's middle of the motion was often
the splash or the skeleton), the five holidays on API 36 recorded for 20 s (run 2: after the date jump Начало came
only after ~9 s, past the end of the 11 s recordings), „Дари спомен“ with the test photo shared through the helper
(run 2: `am start SEND` → „1 снимка не се прочете“, so the envelope was not reached), Нощ dark.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 50286384527 @ cf83f6a). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, the rest scaled down; sheets/ = contact sheets. Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w33bd_36x | COMPLETE; part=w33bd_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33bl_26 | COMPLETE; part=w33bl_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w33bl_36x | COMPLETE; part=w33bl_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33bm_26 | COMPLETE; part=w33bm_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w33bm_36x | COMPLETE; part=w33bm_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33bn_36x | COMPLETE; part=w33bn_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33c_36x | COMPLETE; part=w33c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33d_26 | COMPLETE; part=w33d_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w33d_36x | COMPLETE; part=w33d_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33f_26 | COMPLETE; part=w33f_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w33f_36x | COMPLETE; part=w33f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33o_36x | COMPLETE; part=w33o_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33r_26 | COMPLETE; part=w33r_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w33r_36x | COMPLETE; part=w33r_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33rm_36x | COMPLETE; part=w33rm_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33s_36x | COMPLETE; part=w33s_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33t_36x | COMPLETE; part=w33t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w33u_26 | COMPLETE; part=w33u_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w33u_36x | COMPLETE; part=w33u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest)
devDebug 1.2.52 7b8eaa6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001200, no FLAG_SECURE (w33-devstamp.py --nosecure))
devDebug 1.2.53 531f9d4 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, no FLAG_SECURE (w33-devstamp.py --nosecure))
devDebug 1.2.53 531f9d4 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300)
devDebug 1.2.53 531f9d4 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, w33-devstamp.py applied (stamp flags, no FLAG_SECURE))
1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest)
app-base.apk 5083182 bytes
app-dev-base.apk 31353771 bytes
app-dev-ns.apk 31468979 bytes
app-dev.apk 31468979 bytes
app-devstamp.apk 31468979 bytes
app.apk 5137889 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4249189 | 8285488
res | 455274 | 1098427
resources.arsc | 351884 | 351884
assets/dexopt | 23222 | 23222
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5773 | 25560
META-INF | 847 | 1288
TOTAL (entries) | 5108180 | 9836813

### APK size, 1.2.53 against 1.2.52 (same build setup)

group | 1.2.52 (bytes, compressed) | 1.2.53 | delta
---|---|---|---
dex | 4225926 | 4249189 | +23263
res (other) | 429630 | 455274 | +25644
resources.arsc | 348472 | 351884 | +3412
assets | 23090 | 23222 | +132
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5773 | 5773 | +0
META-INF | 846 | 847 | +1
APK file | 5083182 | 5137889 | +54707 (+53.4 KiB, +1.08 %)
without lib/x86_64 (the shipped ABIs) | | | +54707 (+53.4 KiB)

res/raw entries only in 1.2.53: 0, 0 bytes compressed, 0 uncompressed (R8 renames resources, so names may not match the source)

## w33bd_36x

```
part w33bd_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5771 ms
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## B0-dark. Every wave 33 animation of the release build, 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0
## B6-dark. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-dark before: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-first-dark (emu): FRAMES: 112 recorded frames (0.00–8.11 s) → 244 frames at 30 fps
MOTION want-first-dark: motion +2.37 … +7.70 s after the tap (5.33 s, 12 changed frames of 244; largest change 35.4 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+3.70s'), ('mid', '+5.03s'), ('75', '+6.33s'), ('end', '+7.80s'), ('at0.3', '+2.67s'), ('at0.5', '+2.87s'), ('at0.8', '+3.17s')]
B6-dark TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-dark the book again: [checked=true selected=false bounds=[53,1198][1027,1335]] (expected checked=true)
B6-dark removed: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-again-dark (emu): FRAMES: 92 recorded frames (0.00–7.26 s) → 219 frames at 30 fps
MOTION want-again-dark: motion +1.60 … +4.50 s after the tap (2.90 s, 7 changed frames of 219; largest change 13.9 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 29)); picks [('25', '+2.30s'), ('mid', '+3.03s'), ('75', '+3.77s'), ('end', '+4.90s'), ('at0.5', '+2.10s'), ('at1.0', '+2.60s')]
B6-dark added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
B6-dark: FATAL(any process)=0 of the app=0 ANR=0
## B1-dark. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml ./shared_prefs/widget_preview.xml 
NET the app's connections DROPPED (uid 10216): 1 rule(s)
REC an-leaf-home-dark (emu): FRAMES: 132 recorded frames (0.00–10.30 s) → 310 frames at 30 fps
MOTION leaf-home-dark: motion +3.43 … +5.07 s after the tap (1.63 s, 4 changed frames of 310; largest change 36.9 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 55)); picks [('25', '+3.83s'), ('mid', '+4.23s'), ('75', '+4.63s'), ('end', '+5.47s')]
B1-dark Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма връзка" text="Провери интернет връзкат
REC an-book-news-dark (emu): FRAMES: 102 recorded frames (0.00–7.89 s) → 238 frames at 30 fps
MOTION book-news-dark: motion +0.67 … +7.57 s after the tap (6.90 s, 19 changed frames of 238; largest change 28.3 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+2.37s'), ('mid', '+4.10s'), ('75', '+5.83s'), ('end', '+7.60s')]
B1-dark Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
REC an-book-catalogue-dark (emu): FRAMES: 110 recorded frames (0.00–8.25 s) → 249 frames at 30 fps
MOTION book-catalogue-dark: motion +1.47 … +7.70 s after the tap (6.23 s, 17 changed frames of 249; largest change 32.2 % of the screen; CONFETTI-LIKE (13 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+3.00s'), ('mid', '+4.57s'), ('75', '+6.13s'), ('end', '+7.97s')]
B1-dark Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
REC an-photo-develop-gallery-dark (emu): FRAMES: 104 recorded frames (0.00–8.27 s) → 249 frames at 30 fps
MOTION photo-develop-gallery-dark: motion +1.43 … +7.77 s after the tap (6.33 s, 15 changed frames of 249; largest change 39.6 % of the screen; CONFETTI-LIKE (13 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+3.00s'), ('mid', '+4.60s'), ('75', '+6.17s'), ('end', '+7.97s')]
B1-dark Галерия: content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
NET the app's connections allowed again: 0 rule(s) left
B1-dark catalogue loaded after 3368 ms (full speed)
B1-dark: FATAL(any process)=0 of the app=0 ANR=0
## B2-dark. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-dark (emu): FRAMES: 132 recorded frames (0.00–7.93 s) → 239 frames at 30 fps
MOTION refresh-home-dark: motion +1.50 … +5.30 s after the tap (3.80 s, 10 changed frames of 239; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 1)); picks [('25', '+2.43s'), ('mid', '+3.40s'), ('75', '+4.33s'), ('end', '+5.70s')]
B2-dark home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-catalog-dark (emu): FRAMES: 120 recorded frames (0.00–8.23 s) → 248 frames at 30 fps
MOTION refresh-catalog-dark: motion +2.33 … +4.73 s after the tap (2.40 s, 7 changed frames of 248; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+2.93s'), ('mid', '+3.53s'), ('75', '+4.13s'), ('end', '+5.13s')]
B2-dark catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
REC an-refresh-news-dark (emu): FRAMES: 193 recorded frames (0.00–8.10 s) → 244 frames at 30 fps
MOTION refresh-news-dark: NO CHANGE after the tap (max 1 px)
B2-dark news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
REC an-refresh-events-dark (emu): FRAMES: 136 recorded frames (0.00–8.05 s) → 243 frames at 30 fps
MOTION refresh-events-dark: motion +1.63 … +5.27 s after the tap (3.63 s, 11 changed frames of 243; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+2.53s'), ('mid', '+3.43s'), ('75', '+4.33s'), ('end', '+5.67s')]
B2-dark events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
REC an-refresh-gallery-dark (emu): FRAMES: 104 recorded frames (0.00–7.96 s) → 240 frames at 30 fps
MOTION refresh-gallery-dark: motion +0.43 … +0.47 s after the tap (0.03 s, 2 changed frames of 240; largest change 1.3 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 78)); picks [('25', '+0.43s'), ('mid', '+0.43s'), ('75', '+0.43s'), ('end', '+0.87s')]
B2-dark gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
REC an-refresh-about-dark (emu): FRAMES: 123 recorded frames (0.00–8.19 s) → 247 frames at 30 fps
MOTION refresh-about-dark: motion +1.60 … +3.63 s after the tap (2.03 s, 8 changed frames of 247; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+2.10s'), ('mid', '+2.60s'), ('75', '+3.10s'), ('end', '+4.03s')]
B2-dark about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
B2-dark: FATAL(any process)=0 of the app=0 ANR=0
## B3-dark. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-dark (emu): FRAMES: 115 recorded frames (0.00–8.25 s) → 249 frames at 30 fps
MOTION leaf-village-dark: motion +1.47 … +6.17 s after the tap (4.70 s, 16 changed frames of 249; largest change 59.1 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+2.63s'), ('mid', '+3.80s'), ('75', '+4.97s'), ('end', '+6.57s')]
B3-dark: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
## B4-dark. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-dark: the heading first seen after 15 swipes at y=2322 (of 2400)
REC an-ensemble-dark (emu): FRAMES: 157 recorded frames (0.00–9.01 s) → 272 frames at 30 fps
MOTION ensemble-dark: motion +1.77 … +4.87 s after the tap (3.10 s, 10 changed frames of 272; largest change 46.2 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+2.53s'), ('mid', '+3.30s'), ('75', '+4.07s'), ('end', '+5.27s')]
B4-dark after: 233 1815 | Групи и състави | (42, 1780, 425, 1850)
## B5-dark. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-dark (emu): FRAMES: 135 recorded frames (0.00–7.25 s) → 219 frames at 30 fps
MOTION owl-messages-dark: motion +1.53 … +4.30 s after the tap (2.77 s, 8 changed frames of 219; largest change 56.3 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 121)); picks [('25', '+2.20s'), ('mid', '+2.90s'), ('75', '+3.60s'), ('end', '+4.70s')]
B5-dark Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B7-dark. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-off-dark (emu): FRAMES: 86 recorded frames (0.00–6.08 s) → 184 frames at 30 fps
MOTION lamp-off-dark: motion +1.73 … +1.73 s after the tap (0.00 s, 1 changed frames of 184; largest change 84.8 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 120)); picks [('25', '+1.73s'), ('mid', '+1.73s'), ('75', '+1.73s'), ('end', '+2.13s')]
B7-dark after =Светла|=Light: text="ИЗГЛЕД" text="Тема" text="Светла" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-on-dark (emu): FRAMES: 88 recorded frames (0.00–6.18 s) → 187 frames at 30 fps
MOTION lamp-on-dark: motion +1.87 … +4.97 s after the tap (3.10 s, 9 changed frames of 187; largest change 91.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 126)); picks [('25', '+2.63s'), ('mid', '+3.40s'), ('75', '+4.17s'), ('end', '+5.37s')]
B7-dark theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-dark: FATAL(any process)=0 of the app=0 ANR=0
## B8-dark. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-dark (emu): FRAMES: 137 recorded frames (0.00–9.27 s) → 279 frames at 30 fps
MOTION scan-open-dark: motion +1.57 … +8.90 s after the tap (7.33 s, 21 changed frames of 279; largest change 68.4 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+3.40s'), ('mid', '+5.23s'), ('75', '+7.03s'), ('end', '+8.97s')]
B8-dark after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-dark the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
REC an-scan-success-dark (emu): FRAMES: 88 recorded frames (0.00–7.20 s) → 217 frames at 30 fps
MOTION scan-success-dark: motion +0.17 … +1.60 s after the tap (1.43 s, 4 changed frames of 217; largest change 41.1 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 93)); picks [('25', '+0.50s'), ('mid', '+0.87s'), ('75', '+1.23s'), ('end', '+2.00s'), ('at0.4', '+0.57s'), ('at0.8', '+0.97s')]
B8-dark after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
B8-dark: FATAL(any process)=0 of the app=0 ANR=0
## B9-dark. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/20
REC an-photo-develop-donate-dark (emu): FRAMES: 147 recorded frames (0.00–8.23 s) → 248 frames at 30 fps
MOTION photo-develop-donate-dark: motion +1.63 … +4.40 s after the tap (2.77 s, 8 changed frames of 248; largest change 41.0 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 122)); picks [('25', '+2.30s'), ('mid', '+3.00s'), ('75', '+3.70s'), ('end', '+4.80s')]
B9-dark donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
## B10-dark. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 030110002027.00:martenitsa
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:13 EET
TZ: Fri 2026-12-18 13:13:17 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-dark (emu): FRAMES: 123 recorded frames (0.00–10.89 s) → 328 frames at 30 fps
MOTION festive-christmas-dark: motion +0.07 … +1.93 s after the tap (1.87 s, 8 changed frames of 328; largest change 43.6 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+0.53s'), ('mid', '+1.00s'), ('75', '+1.43s'), ('end', '+2.33s'), ('at1.5', '+1.57s'), ('at2.5', '+2.57s'), ('at3.5', '+3.57s')]
B10-dark christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-dark (emu): FRAMES: 123 recorded frames (0.00–11.15 s) → 336 frames at 30 fps
MOTION festive-martenitsa-dark: motion -0.03 … +1.87 s after the tap (1.90 s, 5 changed frames of 336; largest change 65.2 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 124)); picks [('25', '+0.43s'), ('mid', '+0.90s'), ('75', '+1.37s'), ('end', '+2.27s'), ('at1.5', '+1.47s'), ('at2.5', '+2.47s'), ('at3.5', '+3.47s')]
B10-dark martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:00 UTC
device date now: Fri Dec 18 11:14:50 UTC 2026
B10-dark: FATAL(any process)=0 of the app=0 ANR=0
## B99. Summary lines
MOTION want-first-dark: motion +2.37 … +7.70 s after the tap (5.33 s, 12 changed frames of 244; largest change 35.4 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+3.70s'), ('mid', '+5.03s'), ('75', '+6.33s'), ('end', '+7.80s'), ('at0.3', '+2.67s'), ('at0.5', '+2.87s'), ('at0.8', '+3.17s')]
B6-dark TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
MOTION want-again-dark: motion +1.60 … +4.50 s after the tap (2.90 s, 7 changed frames of 219; largest change 13.9 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 29)); picks [('25', '+2.30s'), ('mid', '+3.03s'), ('75', '+3.77s'), ('end', '+4.90s'), ('at0.5', '+2.10s'), ('at1.0', '+2.60s')]
B6-dark added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
MOTION leaf-home-dark: motion +3.43 … +5.07 s after the tap (1.63 s, 4 changed frames of 310; largest change 36.9 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 55)); picks [('25', '+3.83s'), ('mid', '+4.23s'), ('75', '+4.63s'), ('end', '+5.47s')]
MOTION book-news-dark: motion +0.67 … +7.57 s after the tap (6.90 s, 19 changed frames of 238; largest change 28.3 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+2.37s'), ('mid', '+4.10s'), ('75', '+5.83s'), ('end', '+7.60s')]
B1-dark Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
MOTION book-catalogue-dark: motion +1.47 … +7.70 s after the tap (6.23 s, 17 changed frames of 249; largest change 32.2 % of the screen; CONFETTI-LIKE (13 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+3.00s'), ('mid', '+4.57s'), ('75', '+6.13s'), ('end', '+7.97s')]
B1-dark Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
MOTION photo-develop-gallery-dark: motion +1.43 … +7.77 s after the tap (6.33 s, 15 changed frames of 249; largest change 39.6 % of the screen; CONFETTI-LIKE (13 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+3.00s'), ('mid', '+4.60s'), ('75', '+6.17s'), ('end', '+7.97s')]
MOTION refresh-home-dark: motion +1.50 … +5.30 s after the tap (3.80 s, 10 changed frames of 239; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 1)); picks [('25', '+2.43s'), ('mid', '+3.40s'), ('75', '+4.33s'), ('end', '+5.70s')]
MOTION refresh-catalog-dark: motion +2.33 … +4.73 s after the tap (2.40 s, 7 changed frames of 248; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+2.93s'), ('mid', '+3.53s'), ('75', '+4.13s'), ('end', '+5.13s')]
MOTION refresh-news-dark: NO CHANGE after the tap (max 1 px)
MOTION refresh-events-dark: motion +1.63 … +5.27 s after the tap (3.63 s, 11 changed frames of 243; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+2.53s'), ('mid', '+3.43s'), ('75', '+4.33s'), ('end', '+5.67s')]
MOTION refresh-gallery-dark: motion +0.43 … +0.47 s after the tap (0.03 s, 2 changed frames of 240; largest change 1.3 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 78)); picks [('25', '+0.43s'), ('mid', '+0.43s'), ('75', '+0.43s'), ('end', '+0.87s')]
MOTION refresh-about-dark: motion +1.60 … +3.63 s after the tap (2.03 s, 8 changed frames of 247; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+2.10s'), ('mid', '+2.60s'), ('75', '+3.10s'), ('end', '+4.03s')]
MOTION leaf-village-dark: motion +1.47 … +6.17 s after the tap (4.70 s, 16 changed frames of 249; largest change 59.1 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+2.63s'), ('mid', '+3.80s'), ('75', '+4.97s'), ('end', '+6.57s')]
MOTION ensemble-dark: motion +1.77 … +4.87 s after the tap (3.10 s, 10 changed frames of 272; largest change 46.2 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+2.53s'), ('mid', '+3.30s'), ('75', '+4.07s'), ('end', '+5.27s')]
MOTION owl-messages-dark: motion +1.53 … +4.30 s after the tap (2.77 s, 8 changed frames of 219; largest change 56.3 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 121)); picks [('25', '+2.20s'), ('mid', '+2.90s'), ('75', '+3.60s'), ('end', '+4.70s')]
B5-dark Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
MOTION lamp-off-dark: motion +1.73 … +1.73 s after the tap (0.00 s, 1 changed frames of 184; largest change 84.8 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 120)); picks [('25', '+1.73s'), ('mid', '+1.73s'), ('75', '+1.73s'), ('end', '+2.13s')]
MOTION lamp-on-dark: motion +1.87 … +4.97 s after the tap (3.10 s, 9 changed frames of 187; largest change 91.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 126)); picks [('25', '+2.63s'), ('mid', '+3.40s'), ('75', '+4.17s'), ('end', '+5.37s')]
MOTION scan-open-dark: motion +1.57 … +8.90 s after the tap (7.33 s, 21 changed frames of 279; largest change 68.4 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+3.40s'), ('mid', '+5.23s'), ('75', '+7.03s'), ('end', '+8.97s')]
MOTION scan-success-dark: motion +0.17 … +1.60 s after the tap (1.43 s, 4 changed frames of 217; largest change 41.1 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 93)); picks [('25', '+0.50s'), ('mid', '+0.87s'), ('75', '+1.23s'), ('end', '+2.00s'), ('at0.4', '+0.57s'), ('at0.8', '+0.97s')]
B8-dark after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
MOTION photo-develop-donate-dark: motion +1.63 … +4.40 s after the tap (2.77 s, 8 changed frames of 248; largest change 41.0 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 122)); picks [('25', '+2.30s'), ('mid', '+3.00s'), ('75', '+3.70s'), ('end', '+4.80s')]
MOTION festive-christmas-dark: motion +0.07 … +1.93 s after the tap (1.87 s, 8 changed frames of 328; largest change 43.6 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+0.53s'), ('mid', '+1.00s'), ('75', '+1.43s'), ('end', '+2.33s'), ('at1.5', '+1.57s'), ('at2.5', '+2.57s'), ('at3.5', '+3.57s')]
MOTION festive-martenitsa-dark: motion -0.03 … +1.87 s after the tap (1.90 s, 5 changed frames of 336; largest change 65.2 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 124)); picks [('25', '+0.43s'), ('mid', '+0.90s'), ('75', '+1.37s'), ('end', '+2.27s'), ('at1.5', '+1.47s'), ('at2.5', '+2.47s'), ('at3.5', '+3.47s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33bd_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33bd_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 86 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 7 | Първи кадър: медиана 4130 мс, последен 1552 мс | Пълно показване: медиана 5397 мс, последно 2616 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 7" text="Първи кадър: медиана 4130 мс, последен 1552 мс" text="Пълно показване: медиана 5397 мс, последно 2616 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4101', '5539', '6443', '7014', '10027', '10388', '10714']): 973 in 47 groups
     294  W/Codec2Client: query -- param skipped: index = #.
     219  W/ColorUtils: expected specified color aspects (#:#:#:#)
      82  W/HWUI: Image decoding logging dropped!
      74  E/MediaCodec: Media Quality Service not found.
      74  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      74  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      15  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      11  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      11  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       9  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       9  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       9  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       9  W/HWUI: Unknown dataspace #
       9  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       6  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void pk#.l()(r#-map-id-#a#acfc#f#eef#e#ee
       5  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       4  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ab#d#e-#a#-#-#f#b-#cd#cefcf#, generation=#)
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#a#
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#ce#c-ccec-#d#-#-#ee#b#c, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#e#c#
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object z#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@a#f#f#
       2  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@c#f#de
contact sheets: 87 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4101', '5539', '6443', '7014', '10027', '10388', '10714']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 85
   skipped-frames events=85 max=192 total=4403
== Davey: 370
   davey events=370 max=3824ms median=878ms
== NativeLink: 9
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33bl_26

```
part w33bl_26; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1642 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## B0-light. Every wave 33 animation of the release build, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0
## B6-light. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-light before: [checked=false selected=false bounds=[53,1133][1027,1270]]
REC an-want-first-light (dev): FRAMES: 29 recorded frames (0.00–4.73 s) → 144 frames at 30 fps
MOTION want-first-light: motion +1.43 … +4.37 s after the tap (2.93 s, 24 changed frames of 144; largest change 35.0 % of the screen; CONFETTI-LIKE (18 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.13s'), ('mid', '+2.90s'), ('75', '+3.63s'), ('end', '+4.47s'), ('at0.3', '+1.73s'), ('at0.5', '+1.93s'), ('at0.8', '+2.23s')]
B6-light TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-light the book again: [checked=true selected=false bounds=[53,1133][1027,1270]] (expected checked=true)
B6-light removed: [checked=false selected=false bounds=[53,1133][1027,1270]]
REC an-want-again-light (dev): FRAMES: 21 recorded frames (0.00–6.03 s) → 183 frames at 30 fps
MOTION want-again-light: motion +1.33 … +2.73 s after the tap (1.40 s, 15 changed frames of 183; largest change 14.7 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 22)); picks [('25', '+1.67s'), ('mid', '+2.03s'), ('75', '+2.37s'), ('end', '+3.13s'), ('at0.5', '+1.83s'), ('at1.0', '+2.33s')]
B6-light added again: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
B6-light: FATAL(any process)=0 of the app=0 ANR=0
## B1-light. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_language.xml ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml 
NET the app's connections DROPPED (uid 10077): 1 rule(s)
REC an-leaf-home-light (dev): FRAMES: 77 recorded frames (0.00–9.98 s) → 303 frames at 30 fps
MOTION leaf-home-light: motion +1.87 … +9.70 s after the tap (7.83 s, 66 changed frames of 303; largest change 63.1 % of the screen; CONFETTI-LIKE (45 frames with ≥ 12 scattered cells, max 84)); picks [('25', '+3.80s'), ('mid', '+5.77s'), ('75', '+7.73s'), ('end', '+9.77s')]
B1-light Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма връзка" text="Провери интернет връзкат
REC an-book-news-light (dev): FRAMES: 80 recorded frames (0.00–7.92 s) → 239 frames at 30 fps
MOTION book-news-light: motion +0.23 … +7.63 s after the tap (7.40 s, 57 changed frames of 239; largest change 14.6 % of the screen; CONFETTI-LIKE (25 frames with ≥ 12 scattered cells, max 88)); picks [('25', '+2.07s'), ('mid', '+3.93s'), ('75', '+5.77s'), ('end', '+7.63s')]
B1-light Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
REC an-book-catalogue-light (dev): FRAMES: 77 recorded frames (0.00–7.92 s) → 240 frames at 30 fps
MOTION book-catalogue-light: motion -0.03 … +7.63 s after the tap (7.67 s, 57 changed frames of 240; largest change 14.9 % of the screen; CONFETTI-LIKE (26 frames with ≥ 12 scattered cells, max 83)); picks [('25', '+1.87s'), ('mid', '+3.80s'), ('75', '+5.70s'), ('end', '+7.67s')]
B1-light Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
B1-light Галерия: content-desc="Зареждане…" content-desc="Назад" content-desc="Отвори в сайта" text="За читалището" 
NET the app's connections allowed again: 0 rule(s) left
B1-light catalogue loaded after 1654 ms (full speed)
B1-light: FATAL(any process)=0 of the app=0 ANR=0
## B2-light. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-light (dev): FRAMES: 30 recorded frames (0.00–4.35 s) → 132 frames at 30 fps
MOTION refresh-home-light: motion +1.30 … +4.00 s after the tap (2.70 s, 23 changed frames of 132; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+1.97s'), ('mid', '+2.63s'), ('75', '+3.30s'), ('end', '+4.07s')]
B2-light home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-catalog-light (dev): FRAMES: 25 recorded frames (0.00–3.99 s) → 123 frames at 30 fps
MOTION refresh-catalog-light: motion +1.43 … +3.60 s after the tap (2.17 s, 21 changed frames of 123; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)); picks [('25', '+1.97s'), ('mid', '+2.50s'), ('75', '+3.03s'), ('end', '+3.77s')]
B2-light catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
REC an-refresh-news-light (dev): FRAMES: 28 recorded frames (0.00–4.24 s) → 129 frames at 30 fps
MOTION refresh-news-light: motion +1.43 … +3.90 s after the tap (2.47 s, 22 changed frames of 129; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+2.03s'), ('mid', '+2.63s'), ('75', '+3.27s'), ('end', '+3.97s')]
B2-light news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
REC an-refresh-events-light (dev): FRAMES: 29 recorded frames (0.00–4.36 s) → 132 frames at 30 fps
MOTION refresh-events-light: motion +1.37 … +4.00 s after the tap (2.63 s, 25 changed frames of 132; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+2.00s'), ('mid', '+2.67s'), ('75', '+3.33s'), ('end', '+4.07s')]
B2-light events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
REC an-refresh-gallery-light (dev): FRAMES: 36 recorded frames (0.00–5.23 s) → 159 frames at 30 fps
MOTION refresh-gallery-light: motion +1.37 … +4.87 s after the tap (3.50 s, 30 changed frames of 159; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+2.23s'), ('mid', '+3.10s'), ('75', '+3.97s'), ('end', '+4.97s')]
B2-light gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
REC an-refresh-about-light (dev): FRAMES: 33 recorded frames (0.00–4.85 s) → 147 frames at 30 fps
MOTION refresh-about-light: motion +1.40 … +4.50 s after the tap (3.10 s, 26 changed frames of 147; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.17s'), ('mid', '+2.93s'), ('75', '+3.70s'), ('end', '+4.57s')]
B2-light about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
B2-light: FATAL(any process)=0 of the app=0 ANR=0
## B3-light. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-light (dev): FRAMES: 27 recorded frames (0.00–4.07 s) → 124 frames at 30 fps
MOTION leaf-village-light: motion +1.27 … +3.53 s after the tap (2.27 s, 22 changed frames of 124; largest change 32.5 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 114)); picks [('25', '+1.83s'), ('mid', '+2.40s'), ('75', '+2.93s'), ('end', '+3.80s')]
B3-light: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
## B4-light. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-light: the heading first seen after 15 swipes at y=2008 (of 2400)
REC an-ensemble-light (dev): FRAMES: 13 recorded frames (0.00–2.81 s) → 86 frames at 30 fps
MOTION ensemble-light: motion +1.33 … +2.43 s after the tap (1.10 s, 11 changed frames of 86; largest change 53.9 % of the screen; CONFETTI-LIKE (11 frames with ≥ 12 scattered cells, max 121)); picks [('25', '+1.60s'), ('mid', '+1.87s'), ('75', '+2.13s'), ('end', '+2.53s')]
B4-light after: 233 1251 | Групи и състави | (42, 1216, 424, 1286)
## B5-light. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-light (dev): FRAMES: 23 recorded frames (0.00–3.63 s) → 111 frames at 30 fps
MOTION owl-messages-light: motion +1.27 … +3.10 s after the tap (1.83 s, 18 changed frames of 111; largest change 37.5 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 125)); picks [('25', '+1.70s'), ('mid', '+2.17s'), ('75', '+2.63s'), ('end', '+3.37s')]
B5-light Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B7-light. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-light (dev): FRAMES: 19 recorded frames (0.00–3.49 s) → 108 frames at 30 fps
MOTION lamp-on-light: motion +1.43 … +2.73 s after the tap (1.30 s, 12 changed frames of 108; largest change 99.2 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.73s'), ('mid', '+2.07s'), ('75', '+2.40s'), ('end', '+3.13s')]
B7-light after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-off-light (dev): FRAMES: 17 recorded frames (0.00–3.34 s) → 102 frames at 30 fps
MOTION lamp-off-light: motion +1.47 … +2.47 s after the tap (1.00 s, 9 changed frames of 102; largest change 79.4 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 108)); picks [('25', '+1.70s'), ('mid', '+1.97s'), ('75', '+2.20s'), ('end', '+2.87s')]
B7-light theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-light: FATAL(any process)=0 of the app=0 ANR=0
## B8-light. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-light (dev): FRAMES: 32 recorded frames (0.00–8.54 s) → 271 frames at 30 fps
MOTION scan-open-light: motion +1.23 … +8.23 s after the tap (7.00 s, 27 changed frames of 271; largest change 81.6 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+2.97s'), ('mid', '+4.73s'), ('75', '+6.47s'), ('end', '+8.63s')]
B8-light after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-light the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
REC an-scan-success-light (dev): FRAMES: 20 recorded frames (0.00–3.43 s) → 105 frames at 30 fps
MOTION scan-success-light: motion -0.07 … +2.70 s after the tap (2.77 s, 13 changed frames of 105; largest change 59.1 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+0.60s'), ('mid', '+1.30s'), ('75', '+2.00s'), ('end', '+3.10s'), ('at0.4', '+0.33s'), ('at0.8', '+0.73s')]
B8-light after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
B8-light: FATAL(any process)=0 of the app=0 ANR=0
## B9-light. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/33
REC an-photo-develop-donate-light (dev): FRAMES: 23 recorded frames (0.00–4.68 s) → 142 frames at 30 fps
MOTION photo-develop-donate-light: motion +1.27 … +3.10 s after the tap (1.83 s, 17 changed frames of 142; largest change 22.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 121)); picks [('25', '+1.70s'), ('mid', '+2.17s'), ('75', '+2.63s'), ('end', '+3.50s')]
B9-light donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
## B10-light. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 010110002027.00:new-year 030110002027.00:martenitsa 050210002027.00:easter 052410002027.00:may24
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:06 EET
TZ: Fri 2026-12-18 13:06:32 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-light (dev): FRAMES: 79 recorded frames (0.00–10.93 s) → 332 frames at 30 fps
MOTION festive-christmas-light: motion +1.90 … +9.90 s after the tap (8.00 s, 62 changed frames of 332; largest change 77.0 % of the screen; CONFETTI-LIKE (19 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+3.90s'), ('mid', '+5.90s'), ('75', '+7.90s'), ('end', '+10.30s'), ('at1.5', '+3.40s'), ('at2.5', '+4.40s'), ('at3.5', '+5.40s')]
B10-light christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Fri Jan  1 10:00:02 EET 2027
REC an-festive-new-year-light (dev): FRAMES: 77 recorded frames (0.00–10.92 s) → 333 frames at 30 fps
MOTION festive-new-year-light: motion +1.90 … +9.87 s after the tap (7.97 s, 59 changed frames of 333; largest change 70.7 % of the screen; CONFETTI-LIKE (19 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+3.87s'), ('mid', '+5.87s'), ('75', '+7.87s'), ('end', '+10.27s'), ('at1.5', '+3.40s'), ('at2.5', '+4.40s'), ('at3.5', '+5.40s')]
B10-light new-year (2027-01-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Нова година!" text="Сурва, сурва година, весела година! Здраве и много хубави книги." text="Имен ден: Васил, Василка, Веселин, Весела и Веселина" text="Всички имена (12)" c
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-light (dev): FRAMES: 43 recorded frames (0.00–10.58 s) → 319 frames at 30 fps
MOTION festive-martenitsa-light: motion +1.83 … +4.37 s after the tap (2.53 s, 17 changed frames of 319; largest change 62.9 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.43s'), ('mid', '+3.10s'), ('75', '+3.73s'), ('end', '+4.77s'), ('at1.5', '+3.33s'), ('at2.5', '+4.33s'), ('at3.5', '+5.33s')]
B10-light martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Mon Mar  1 10:00:30 EET 2027
REC an-festive-easter-light (dev): FRAMES: 41 recorded frames (0.00–10.28 s) → 310 frames at 30 fps
MOTION festive-easter-light: motion +1.77 … +4.30 s after the tap (2.53 s, 18 changed frames of 310; largest change 70.7 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.40s'), ('mid', '+3.03s'), ('75', '+3.63s'), ('end', '+4.70s'), ('at1.5', '+3.27s'), ('at2.5', '+4.27s'), ('at3.5', '+5.27s')]
B10-light easter (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Mon Mar  1 10:00:57 EET 2027
REC an-festive-may24-light (dev): FRAMES: 43 recorded frames (0.00–10.34 s) → 312 frames at 30 fps
MOTION festive-may24-light: motion +0.03 … +0.03 s after the tap (0.00 s, 1 changed frames of 312; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.03s'), ('mid', '+0.03s'), ('75', '+0.03s'), ('end', '+0.43s'), ('at1.5', '+1.53s'), ('at2.5', '+2.53s'), ('at3.5', '+3.53s')]
B10-light may24 (2027-03-01 10:01 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:01 UTC
device date now: Fri Dec 18 11:09:02 UTC 2026
B10-light: FATAL(any process)=0 of the app=0 ANR=0
## B99. Summary lines
MOTION want-first-light: motion +1.43 … +4.37 s after the tap (2.93 s, 24 changed frames of 144; largest change 35.0 % of the screen; CONFETTI-LIKE (18 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.13s'), ('mid', '+2.90s'), ('75', '+3.63s'), ('end', '+4.47s'), ('at0.3', '+1.73s'), ('at0.5', '+1.93s'), ('at0.8', '+2.23s')]
B6-light TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
MOTION want-again-light: motion +1.33 … +2.73 s after the tap (1.40 s, 15 changed frames of 183; largest change 14.7 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 22)); picks [('25', '+1.67s'), ('mid', '+2.03s'), ('75', '+2.37s'), ('end', '+3.13s'), ('at0.5', '+1.83s'), ('at1.0', '+2.33s')]
B6-light added again: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
MOTION leaf-home-light: motion +1.87 … +9.70 s after the tap (7.83 s, 66 changed frames of 303; largest change 63.1 % of the screen; CONFETTI-LIKE (45 frames with ≥ 12 scattered cells, max 84)); picks [('25', '+3.80s'), ('mid', '+5.77s'), ('75', '+7.73s'), ('end', '+9.77s')]
MOTION book-news-light: motion +0.23 … +7.63 s after the tap (7.40 s, 57 changed frames of 239; largest change 14.6 % of the screen; CONFETTI-LIKE (25 frames with ≥ 12 scattered cells, max 88)); picks [('25', '+2.07s'), ('mid', '+3.93s'), ('75', '+5.77s'), ('end', '+7.63s')]
B1-light Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
MOTION book-catalogue-light: motion -0.03 … +7.63 s after the tap (7.67 s, 57 changed frames of 240; largest change 14.9 % of the screen; CONFETTI-LIKE (26 frames with ≥ 12 scattered cells, max 83)); picks [('25', '+1.87s'), ('mid', '+3.80s'), ('75', '+5.70s'), ('end', '+7.67s')]
B1-light Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
MOTION refresh-home-light: motion +1.30 … +4.00 s after the tap (2.70 s, 23 changed frames of 132; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+1.97s'), ('mid', '+2.63s'), ('75', '+3.30s'), ('end', '+4.07s')]
MOTION refresh-catalog-light: motion +1.43 … +3.60 s after the tap (2.17 s, 21 changed frames of 123; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)); picks [('25', '+1.97s'), ('mid', '+2.50s'), ('75', '+3.03s'), ('end', '+3.77s')]
MOTION refresh-news-light: motion +1.43 … +3.90 s after the tap (2.47 s, 22 changed frames of 129; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+2.03s'), ('mid', '+2.63s'), ('75', '+3.27s'), ('end', '+3.97s')]
MOTION refresh-events-light: motion +1.37 … +4.00 s after the tap (2.63 s, 25 changed frames of 132; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+2.00s'), ('mid', '+2.67s'), ('75', '+3.33s'), ('end', '+4.07s')]
MOTION refresh-gallery-light: motion +1.37 … +4.87 s after the tap (3.50 s, 30 changed frames of 159; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+2.23s'), ('mid', '+3.10s'), ('75', '+3.97s'), ('end', '+4.97s')]
MOTION refresh-about-light: motion +1.40 … +4.50 s after the tap (3.10 s, 26 changed frames of 147; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.17s'), ('mid', '+2.93s'), ('75', '+3.70s'), ('end', '+4.57s')]
MOTION leaf-village-light: motion +1.27 … +3.53 s after the tap (2.27 s, 22 changed frames of 124; largest change 32.5 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 114)); picks [('25', '+1.83s'), ('mid', '+2.40s'), ('75', '+2.93s'), ('end', '+3.80s')]
MOTION ensemble-light: motion +1.33 … +2.43 s after the tap (1.10 s, 11 changed frames of 86; largest change 53.9 % of the screen; CONFETTI-LIKE (11 frames with ≥ 12 scattered cells, max 121)); picks [('25', '+1.60s'), ('mid', '+1.87s'), ('75', '+2.13s'), ('end', '+2.53s')]
MOTION owl-messages-light: motion +1.27 … +3.10 s after the tap (1.83 s, 18 changed frames of 111; largest change 37.5 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 125)); picks [('25', '+1.70s'), ('mid', '+2.17s'), ('75', '+2.63s'), ('end', '+3.37s')]
B5-light Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
MOTION lamp-on-light: motion +1.43 … +2.73 s after the tap (1.30 s, 12 changed frames of 108; largest change 99.2 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.73s'), ('mid', '+2.07s'), ('75', '+2.40s'), ('end', '+3.13s')]
MOTION lamp-off-light: motion +1.47 … +2.47 s after the tap (1.00 s, 9 changed frames of 102; largest change 79.4 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 108)); picks [('25', '+1.70s'), ('mid', '+1.97s'), ('75', '+2.20s'), ('end', '+2.87s')]
MOTION scan-open-light: motion +1.23 … +8.23 s after the tap (7.00 s, 27 changed frames of 271; largest change 81.6 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+2.97s'), ('mid', '+4.73s'), ('75', '+6.47s'), ('end', '+8.63s')]
MOTION scan-success-light: motion -0.07 … +2.70 s after the tap (2.77 s, 13 changed frames of 105; largest change 59.1 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+0.60s'), ('mid', '+1.30s'), ('75', '+2.00s'), ('end', '+3.10s'), ('at0.4', '+0.33s'), ('at0.8', '+0.73s')]
B8-light after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
MOTION photo-develop-donate-light: motion +1.27 … +3.10 s after the tap (1.83 s, 17 changed frames of 142; largest change 22.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 121)); picks [('25', '+1.70s'), ('mid', '+2.17s'), ('75', '+2.63s'), ('end', '+3.50s')]
MOTION festive-christmas-light: motion +1.90 … +9.90 s after the tap (8.00 s, 62 changed frames of 332; largest change 77.0 % of the screen; CONFETTI-LIKE (19 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+3.90s'), ('mid', '+5.90s'), ('75', '+7.90s'), ('end', '+10.30s'), ('at1.5', '+3.40s'), ('at2.5', '+4.40s'), ('at3.5', '+5.40s')]
MOTION festive-new-year-light: motion +1.90 … +9.87 s after the tap (7.97 s, 59 changed frames of 333; largest change 70.7 % of the screen; CONFETTI-LIKE (19 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+3.87s'), ('mid', '+5.87s'), ('75', '+7.87s'), ('end', '+10.27s'), ('at1.5', '+3.40s'), ('at2.5', '+4.40s'), ('at3.5', '+5.40s')]
MOTION festive-martenitsa-light: motion +1.83 … +4.37 s after the tap (2.53 s, 17 changed frames of 319; largest change 62.9 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.43s'), ('mid', '+3.10s'), ('75', '+3.73s'), ('end', '+4.77s'), ('at1.5', '+3.33s'), ('at2.5', '+4.33s'), ('at3.5', '+5.33s')]
MOTION festive-easter-light: motion +1.77 … +4.30 s after the tap (2.53 s, 18 changed frames of 310; largest change 70.7 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.40s'), ('mid', '+3.03s'), ('75', '+3.63s'), ('end', '+4.70s'), ('at1.5', '+3.27s'), ('at2.5', '+4.27s'), ('at3.5', '+5.27s')]
MOTION festive-may24-light: motion +0.03 … +0.03 s after the tap (0.00 s, 1 changed frames of 312; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.03s'), ('mid', '+0.03s'), ('75', '+0.03s'), ('end', '+0.43s'), ('at1.5', '+1.53s'), ('at2.5', '+2.53s'), ('at3.5', '+3.53s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33bl_26 (API 26, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33bl_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 85 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: няма | Студен старт · 10 | Първи кадър: медиана 979 мс, последен 1015 мс | Пълно показване: медиана 1344 мс, последно 1425 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: няма" text="Студен старт · 10" text="Първи кадър: медиана 979 мс, последен 1015 мс" text="Пълно показване: медиана 1344 мс, последно 1425 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['5260', '6572', '7128', '7898', '11451', '11708', '11966', '12182', '12380', '12614']): 81 in 15 groups
      17  E/eglCodecCommon: glUtilsParamSize: unknow param #
      15  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      15  E/ResourceType: Style contains key with bad entry: #
      15  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/ImageReader_JNI: Unable to acquire a buffer item, very likely client tried to acquire more than maxImages buffers
       2  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       2  W/GoogleApiManager: The service for dl# is not available: r#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       2  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#-b#a#-#d#a-a#-c#c#fbd#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#e#-#-#-#-#da#f#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#e#e#f-#f#c-#a-b#-d#b#e#a#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#-a#e-#f-#c-#defe#af, generation=#)
       1  W/zygote64: No such thread id for suspend: #
       1  W/ConnectionStatusConfig: Dynamic lookup for intent failed for action: com.google.android.gms.chimera.container.moduleinstall.ModuleInst
       1  W/GmsClient: unable to connect to service: com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.STAR
contact sheets: 86 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5260', '6572', '7128', '7898', '11451', '11708', '11966', '12182', '12380', '12614']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 15
   skipped-frames events=15 max=42 total=512
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33bl_36x

```
part w33bl_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4239 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## B0-light. Every wave 33 animation of the release build, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B6-light. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-light before: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-first-light (emu): FRAMES: 144 recorded frames (0.00–7.99 s) → 241 frames at 30 fps
MOTION want-first-light: motion +1.57 … +6.23 s after the tap (4.67 s, 15 changed frames of 241; largest change 29.4 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.73s'), ('mid', '+3.90s'), ('75', '+5.03s'), ('end', '+6.63s'), ('at0.3', '+1.87s'), ('at0.5', '+2.07s'), ('at0.8', '+2.37s')]
OWNER phone-light/08-want-first-confetti.jpg ← want-first-light-at0.5
B6-light TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-light the book again: [checked=true selected=false bounds=[53,1198][1027,1335]] (expected checked=true)
B6-light removed: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-again-light (emu): FRAMES: 135 recorded frames (0.00–7.21 s) → 218 frames at 30 fps
MOTION want-again-light: motion +1.53 … +3.77 s after the tap (2.23 s, 9 changed frames of 218; largest change 12.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 36)); picks [('25', '+2.07s'), ('mid', '+2.63s'), ('75', '+3.20s'), ('end', '+4.17s'), ('at0.5', '+2.03s'), ('at1.0', '+2.53s')]
OWNER phone-light/09-want-shelf.jpg ← want-again-light-mid
B6-light added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
B6-light: FATAL(any process)=0 of the app=0 ANR=0
## B1-light. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml ./shared_prefs/widget_preview.xml 
NET the app's connections DROPPED (uid 10216): 1 rule(s)
REC an-leaf-home-light (emu): FRAMES: 167 recorded frames (0.00–10.38 s) → 313 frames at 30 fps
MOTION leaf-home-light: motion +2.37 … +3.87 s after the tap (1.50 s, 6 changed frames of 313; largest change 92.3 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)); picks [('25', '+2.73s'), ('mid', '+3.10s'), ('75', '+3.47s'), ('end', '+4.27s')]
OWNER phone-light/04-leaf-home.jpg ← leaf-home-light-mid
B1-light Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г." text="Няма връзка" tex
REC an-book-news-light (emu): FRAMES: 124 recorded frames (0.00–8.19 s) → 247 frames at 30 fps
MOTION book-news-light: motion +0.03 … +7.73 s after the tap (7.70 s, 27 changed frames of 247; largest change 24.5 % of the screen; CONFETTI-LIKE (16 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+1.93s'), ('mid', '+3.87s'), ('75', '+5.80s'), ('end', '+7.90s')]
OWNER phone-light/03-book-news.jpg ← book-news-light-mid
B1-light Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
REC an-book-catalogue-light (emu): FRAMES: 130 recorded frames (0.00–8.21 s) → 247 frames at 30 fps
MOTION book-catalogue-light: motion +1.40 … +7.70 s after the tap (6.30 s, 23 changed frames of 247; largest change 25.7 % of the screen; CONFETTI-LIKE (16 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.97s'), ('mid', '+4.53s'), ('75', '+6.10s'), ('end', '+7.90s')]
OWNER phone-light/02-book-catalogue.jpg ← book-catalogue-light-mid
B1-light Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
REC an-photo-develop-gallery-light (emu): FRAMES: 118 recorded frames (0.00–8.19 s) → 247 frames at 30 fps
MOTION photo-develop-gallery-light: motion +1.50 … +7.80 s after the tap (6.30 s, 20 changed frames of 247; largest change 23.4 % of the screen; CONFETTI-LIKE (15 frames with ≥ 12 scattered cells, max 113)); picks [('25', '+3.07s'), ('mid', '+4.63s'), ('75', '+6.20s'), ('end', '+7.90s')]
OWNER phone-light/14-photo-develop-gallery.jpg ← photo-develop-gallery-light-mid
B1-light Галерия: content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
NET the app's connections allowed again: 0 rule(s) left
B1-light catalogue loaded after 3304 ms (full speed)
B1-light: FATAL(any process)=0 of the app=0 ANR=0
## B2-light. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-light (emu): FRAMES: 169 recorded frames (0.00–8.34 s) → 251 frames at 30 fps
MOTION refresh-home-light: motion +1.50 … +4.47 s after the tap (2.97 s, 12 changed frames of 251; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.23s'), ('mid', '+2.97s'), ('75', '+3.70s'), ('end', '+4.87s')]
OWNER phone-light/01-refresh-home.jpg ← refresh-home-light-mid
B2-light home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-catalog-light (emu): FRAMES: 159 recorded frames (0.00–8.29 s) → 250 frames at 30 fps
MOTION refresh-catalog-light: motion +1.70 … +4.63 s after the tap (2.93 s, 8 changed frames of 250; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+2.43s'), ('mid', '+3.13s'), ('75', '+3.87s'), ('end', '+5.03s')]
B2-light catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
REC an-refresh-news-light (emu): FRAMES: 197 recorded frames (0.00–8.12 s) → 245 frames at 30 fps
MOTION refresh-news-light: motion +0.17 … +0.17 s after the tap (0.00 s, 1 changed frames of 245; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.17s'), ('mid', '+0.17s'), ('75', '+0.17s'), ('end', '+0.57s')]
B2-light news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
REC an-refresh-events-light (emu): FRAMES: 168 recorded frames (0.00–8.43 s) → 254 frames at 30 fps
MOTION refresh-events-light: motion +1.43 … +5.30 s after the tap (3.87 s, 15 changed frames of 254; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+2.37s'), ('mid', '+3.33s'), ('75', '+4.33s'), ('end', '+5.70s')]
B2-light events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
REC an-refresh-gallery-light (emu): FRAMES: 125 recorded frames (0.00–7.95 s) → 240 frames at 30 fps
MOTION refresh-gallery-light: motion +0.43 … +5.67 s after the tap (5.23 s, 19 changed frames of 240; largest change 0.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 54)); picks [('25', '+1.73s'), ('mid', '+3.03s'), ('75', '+4.33s'), ('end', '+6.07s')]
B2-light gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
REC an-refresh-about-light (emu): FRAMES: 135 recorded frames (0.00–8.19 s) → 247 frames at 30 fps
MOTION refresh-about-light: motion +1.50 … +6.77 s after the tap (5.27 s, 20 changed frames of 247; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.80s'), ('mid', '+4.13s'), ('75', '+5.43s'), ('end', '+7.17s')]
B2-light about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
B2-light: FATAL(any process)=0 of the app=0 ANR=0
## B3-light. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-light (emu): FRAMES: 149 recorded frames (0.00–8.27 s) → 249 frames at 30 fps
MOTION leaf-village-light: motion +1.43 … +5.60 s after the tap (4.17 s, 17 changed frames of 249; largest change 25.5 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 107)); picks [('25', '+2.47s'), ('mid', '+3.50s'), ('75', '+4.53s'), ('end', '+6.00s')]
OWNER phone-light/05-leaf-village.jpg ← leaf-village-light-mid
B3-light: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
## B4-light. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-light: the heading first seen after 15 swipes at y=2294 (of 2400)
REC an-ensemble-light (emu): FRAMES: 183 recorded frames (0.00–8.97 s) → 270 frames at 30 fps
MOTION ensemble-light: motion +1.60 … +4.13 s after the tap (2.53 s, 12 changed frames of 270; largest change 53.9 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.23s'), ('mid', '+2.83s'), ('75', '+3.47s'), ('end', '+4.53s')]
OWNER phone-light/06-ensemble.jpg ← ensemble-light-mid
B4-light after: 233 1548 | Групи и състави | (42, 1513, 425, 1583)
## B5-light. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-light (emu): FRAMES: 145 recorded frames (0.00–7.23 s) → 218 frames at 30 fps
MOTION owl-messages-light: motion +1.43 … +4.13 s after the tap (2.70 s, 10 changed frames of 218; largest change 12.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 108)); picks [('25', '+2.10s'), ('mid', '+2.77s'), ('75', '+3.43s'), ('end', '+4.53s')]
OWNER phone-light/07-owl-messages.jpg ← owl-messages-light-mid
B5-light Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B7-light. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-light (emu): FRAMES: 105 recorded frames (0.00–6.18 s) → 187 frames at 30 fps
MOTION lamp-on-light: motion +1.60 … +3.57 s after the tap (1.97 s, 8 changed frames of 187; largest change 91.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 126)); picks [('25', '+2.07s'), ('mid', '+2.57s'), ('75', '+3.07s'), ('end', '+3.97s')]
OWNER phone-light/10-lamp-on.jpg ← lamp-on-light-mid
B7-light after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-off-light (emu): FRAMES: 107 recorded frames (0.00–6.22 s) → 188 frames at 30 fps
MOTION lamp-off-light: motion +1.60 … +1.60 s after the tap (0.00 s, 1 changed frames of 188; largest change 85.0 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 120)); picks [('25', '+1.60s'), ('mid', '+1.60s'), ('75', '+1.60s'), ('end', '+2.00s')]
OWNER phone-light/10b-lamp-off.jpg ← lamp-off-light-mid
B7-light theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-light: FATAL(any process)=0 of the app=0 ANR=0
## B8-light. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-light (emu): FRAMES: 163 recorded frames (0.00–9.36 s) → 282 frames at 30 fps
MOTION scan-open-light: motion +1.47 … +9.07 s after the tap (7.60 s, 24 changed frames of 282; largest change 51.9 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 120)); picks [('25', '+3.37s'), ('mid', '+5.27s'), ('75', '+7.17s'), ('end', '+9.07s')]
OWNER phone-light/11-scan-beam.jpg ← scan-open-light-mid
B8-light after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-light the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
REC an-scan-success-light (emu): FRAMES: 120 recorded frames (0.00–7.27 s) → 219 frames at 30 fps
MOTION scan-success-light: motion +0.30 … +1.57 s after the tap (1.27 s, 4 changed frames of 219; largest change 20.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 100)); picks [('25', '+0.60s'), ('mid', '+0.93s'), ('75', '+1.23s'), ('end', '+1.97s'), ('at0.4', '+0.70s'), ('at0.8', '+1.10s')]
OWNER phone-light/12-scan-success.jpg ← scan-success-light-mid
B8-light after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
B8-light: FATAL(any process)=0 of the app=0 ANR=0
## B9-light. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/20
REC an-photo-develop-donate-light (emu): FRAMES: 176 recorded frames (0.00–8.21 s) → 247 frames at 30 fps
MOTION photo-develop-donate-light: motion +1.47 … +3.63 s after the tap (2.17 s, 9 changed frames of 247; largest change 23.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 114)); picks [('25', '+2.00s'), ('mid', '+2.53s'), ('75', '+3.07s'), ('end', '+4.03s')]
OWNER phone-light/15-photo-develop-donate.jpg ← photo-develop-donate-light-mid
B9-light donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
## B10-light. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 010110002027.00:new-year 030110002027.00:martenitsa 050210002027.00:easter 052410002027.00:may24
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:11 EET
TZ: Fri 2026-12-18 13:11:32 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-light (emu): FRAMES: 179 recorded frames (0.00–11.31 s) → 340 frames at 30 fps
MOTION festive-christmas-light: motion -0.06 … +2.50 s after the tap (2.57 s, 9 changed frames of 340; largest change 2.9 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 18)); picks [('25', '+0.57s'), ('mid', '+1.20s'), ('75', '+1.84s'), ('end', '+2.90s'), ('at1.5', '+1.44s'), ('at2.5', '+2.44s'), ('at3.5', '+3.44s')]
OWNER phone-light/16-festive-christmas.jpg ← festive-christmas-light-mid
B10-light christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Fri Jan  1 10:00:02 EET 2027
REC an-festive-new-year-light (emu): FRAMES: 160 recorded frames (0.00–11.07 s) → 333 frames at 30 fps
MOTION festive-new-year-light: motion +0.00 … +2.07 s after the tap (2.07 s, 9 changed frames of 333; largest change 75.9 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+0.50s'), ('mid', '+1.03s'), ('75', '+1.53s'), ('end', '+2.47s'), ('at1.5', '+1.50s'), ('at2.5', '+2.50s'), ('at3.5', '+3.50s')]
OWNER phone-light/16-festive-new-year.jpg ← festive-new-year-light-mid
B10-light new-year (2027-01-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Нова година!" text="Сурва, сурва година, весела година! Здраве и много хубави книги." text="Имен ден: Васил, Василка, Веселин, Весела и Веселина" text="Всички имена (12)" c
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-light (emu): FRAMES: 167 recorded frames (0.00–11.37 s) → 342 frames at 30 fps
MOTION festive-martenitsa-light: motion +0.30 … +5.37 s after the tap (5.07 s, 15 changed frames of 342; largest change 83.3 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 124)); picks [('25', '+1.53s'), ('mid', '+2.83s'), ('75', '+4.10s'), ('end', '+5.77s'), ('at1.5', '+1.80s'), ('at2.5', '+2.80s'), ('at3.5', '+3.80s')]
OWNER phone-light/16-festive-martenitsa.jpg ← festive-martenitsa-light-mid
B10-light martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Sun May  2 10:00:02 EEST 2027
REC an-festive-easter-light (emu): FRAMES: 154 recorded frames (0.00–10.94 s) → 330 frames at 30 fps
MOTION festive-easter-light: motion -0.10 … +4.70 s after the tap (4.80 s, 19 changed frames of 330; largest change 79.2 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.10s'), ('mid', '+2.30s'), ('75', '+3.50s'), ('end', '+5.10s'), ('at1.5', '+1.40s'), ('at2.5', '+2.40s'), ('at3.5', '+3.40s')]
OWNER phone-light/16-festive-easter.jpg ← festive-easter-light-mid
B10-light easter (2027-05-02 10:00 EEST): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Христос воскресе!" text="Воистина воскресе! Честит Великден на всички!" text="Имен ден: Борис, Борислав, Борислава, Боряна, Велико, Велика, Величко, Величка и Велин" text="Всички и
device date now: Mon May 24 10:00:02 EEST 2027
REC an-festive-may24-light (emu): FRAMES: 158 recorded frames (0.00–11.05 s) → 333 frames at 30 fps
MOTION festive-may24-light: motion +0.07 … +6.57 s after the tap (6.50 s, 18 changed frames of 333; largest change 81.0 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.67s'), ('mid', '+3.30s'), ('75', '+4.93s'), ('end', '+6.97s'), ('at1.5', '+1.57s'), ('at2.5', '+2.57s'), ('at3.5', '+3.57s')]
OWNER phone-light/16-festive-may24.jpg ← festive-may24-light-mid
B10-light may24 (2027-05-24 10:00 EEST): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="24 май – Ден на светите Кирил и Методий" text="Ден на българската азбука, просвета и култура и на славянската книжовност. Честит празник!" text="Към книгите" content-desc="Изпрати 
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-05-24 07:00 UTC
device date now: Fri Dec 18 11:14:58 UTC 2026
B10-light: FATAL(any process)=0 of the app=0 ANR=0
## B99. Summary lines
MOTION want-first-light: motion +1.57 … +6.23 s after the tap (4.67 s, 15 changed frames of 241; largest change 29.4 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.73s'), ('mid', '+3.90s'), ('75', '+5.03s'), ('end', '+6.63s'), ('at0.3', '+1.87s'), ('at0.5', '+2.07s'), ('at0.8', '+2.37s')]
B6-light TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
MOTION want-again-light: motion +1.53 … +3.77 s after the tap (2.23 s, 9 changed frames of 218; largest change 12.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 36)); picks [('25', '+2.07s'), ('mid', '+2.63s'), ('75', '+3.20s'), ('end', '+4.17s'), ('at0.5', '+2.03s'), ('at1.0', '+2.53s')]
B6-light added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
MOTION leaf-home-light: motion +2.37 … +3.87 s after the tap (1.50 s, 6 changed frames of 313; largest change 92.3 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)); picks [('25', '+2.73s'), ('mid', '+3.10s'), ('75', '+3.47s'), ('end', '+4.27s')]
MOTION book-news-light: motion +0.03 … +7.73 s after the tap (7.70 s, 27 changed frames of 247; largest change 24.5 % of the screen; CONFETTI-LIKE (16 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+1.93s'), ('mid', '+3.87s'), ('75', '+5.80s'), ('end', '+7.90s')]
B1-light Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
MOTION book-catalogue-light: motion +1.40 … +7.70 s after the tap (6.30 s, 23 changed frames of 247; largest change 25.7 % of the screen; CONFETTI-LIKE (16 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.97s'), ('mid', '+4.53s'), ('75', '+6.10s'), ('end', '+7.90s')]
B1-light Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
MOTION photo-develop-gallery-light: motion +1.50 … +7.80 s after the tap (6.30 s, 20 changed frames of 247; largest change 23.4 % of the screen; CONFETTI-LIKE (15 frames with ≥ 12 scattered cells, max 113)); picks [('25', '+3.07s'), ('mid', '+4.63s'), ('75', '+6.20s'), ('end', '+7.90s')]
MOTION refresh-home-light: motion +1.50 … +4.47 s after the tap (2.97 s, 12 changed frames of 251; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.23s'), ('mid', '+2.97s'), ('75', '+3.70s'), ('end', '+4.87s')]
MOTION refresh-catalog-light: motion +1.70 … +4.63 s after the tap (2.93 s, 8 changed frames of 250; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+2.43s'), ('mid', '+3.13s'), ('75', '+3.87s'), ('end', '+5.03s')]
MOTION refresh-news-light: motion +0.17 … +0.17 s after the tap (0.00 s, 1 changed frames of 245; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.17s'), ('mid', '+0.17s'), ('75', '+0.17s'), ('end', '+0.57s')]
MOTION refresh-events-light: motion +1.43 … +5.30 s after the tap (3.87 s, 15 changed frames of 254; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+2.37s'), ('mid', '+3.33s'), ('75', '+4.33s'), ('end', '+5.70s')]
MOTION refresh-gallery-light: motion +0.43 … +5.67 s after the tap (5.23 s, 19 changed frames of 240; largest change 0.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 54)); picks [('25', '+1.73s'), ('mid', '+3.03s'), ('75', '+4.33s'), ('end', '+6.07s')]
MOTION refresh-about-light: motion +1.50 … +6.77 s after the tap (5.27 s, 20 changed frames of 247; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.80s'), ('mid', '+4.13s'), ('75', '+5.43s'), ('end', '+7.17s')]
MOTION leaf-village-light: motion +1.43 … +5.60 s after the tap (4.17 s, 17 changed frames of 249; largest change 25.5 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 107)); picks [('25', '+2.47s'), ('mid', '+3.50s'), ('75', '+4.53s'), ('end', '+6.00s')]
MOTION ensemble-light: motion +1.60 … +4.13 s after the tap (2.53 s, 12 changed frames of 270; largest change 53.9 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.23s'), ('mid', '+2.83s'), ('75', '+3.47s'), ('end', '+4.53s')]
MOTION owl-messages-light: motion +1.43 … +4.13 s after the tap (2.70 s, 10 changed frames of 218; largest change 12.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 108)); picks [('25', '+2.10s'), ('mid', '+2.77s'), ('75', '+3.43s'), ('end', '+4.53s')]
B5-light Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
MOTION lamp-on-light: motion +1.60 … +3.57 s after the tap (1.97 s, 8 changed frames of 187; largest change 91.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 126)); picks [('25', '+2.07s'), ('mid', '+2.57s'), ('75', '+3.07s'), ('end', '+3.97s')]
MOTION lamp-off-light: motion +1.60 … +1.60 s after the tap (0.00 s, 1 changed frames of 188; largest change 85.0 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 120)); picks [('25', '+1.60s'), ('mid', '+1.60s'), ('75', '+1.60s'), ('end', '+2.00s')]
MOTION scan-open-light: motion +1.47 … +9.07 s after the tap (7.60 s, 24 changed frames of 282; largest change 51.9 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 120)); picks [('25', '+3.37s'), ('mid', '+5.27s'), ('75', '+7.17s'), ('end', '+9.07s')]
MOTION scan-success-light: motion +0.30 … +1.57 s after the tap (1.27 s, 4 changed frames of 219; largest change 20.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 100)); picks [('25', '+0.60s'), ('mid', '+0.93s'), ('75', '+1.23s'), ('end', '+1.97s'), ('at0.4', '+0.70s'), ('at0.8', '+1.10s')]
B8-light after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
MOTION photo-develop-donate-light: motion +1.47 … +3.63 s after the tap (2.17 s, 9 changed frames of 247; largest change 23.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 114)); picks [('25', '+2.00s'), ('mid', '+2.53s'), ('75', '+3.07s'), ('end', '+4.03s')]
MOTION festive-christmas-light: motion -0.06 … +2.50 s after the tap (2.57 s, 9 changed frames of 340; largest change 2.9 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 18)); picks [('25', '+0.57s'), ('mid', '+1.20s'), ('75', '+1.84s'), ('end', '+2.90s'), ('at1.5', '+1.44s'), ('at2.5', '+2.44s'), ('at3.5', '+3.44s')]
MOTION festive-new-year-light: motion +0.00 … +2.07 s after the tap (2.07 s, 9 changed frames of 333; largest change 75.9 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+0.50s'), ('mid', '+1.03s'), ('75', '+1.53s'), ('end', '+2.47s'), ('at1.5', '+1.50s'), ('at2.5', '+2.50s'), ('at3.5', '+3.50s')]
MOTION festive-martenitsa-light: motion +0.30 … +5.37 s after the tap (5.07 s, 15 changed frames of 342; largest change 83.3 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 124)); picks [('25', '+1.53s'), ('mid', '+2.83s'), ('75', '+4.10s'), ('end', '+5.77s'), ('at1.5', '+1.80s'), ('at2.5', '+2.80s'), ('at3.5', '+3.80s')]
MOTION festive-easter-light: motion -0.10 … +4.70 s after the tap (4.80 s, 19 changed frames of 330; largest change 79.2 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.10s'), ('mid', '+2.30s'), ('75', '+3.50s'), ('end', '+5.10s'), ('at1.5', '+1.40s'), ('at2.5', '+2.40s'), ('at3.5', '+3.40s')]
MOTION festive-may24-light: motion +0.07 … +6.57 s after the tap (6.50 s, 18 changed frames of 333; largest change 81.0 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.67s'), ('mid', '+3.30s'), ('75', '+4.93s'), ('end', '+6.97s'), ('at1.5', '+1.57s'), ('at2.5', '+2.57s'), ('at3.5', '+3.57s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33bl_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33bl_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 103 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 10 | Първи кадър: медиана 3360 мс, последен 2502 мс | Пълно показване: медиана 4532 мс, последно 2680 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 10" text="Първи кадър: медиана 3360 мс, последен 2502 мс" text="Пълно показване: медиана 4532 мс, последно 2680 мс" text="Няма записани грешки." content-desc="Назад
APP W/E lines (pids ['4314', '5716', '6298', '6929', '9951', '10333', '10633', '10850', '11077', '11359']): 1266 in 52 groups
     380  W/Codec2Client: query -- param skipped: index = #.
     265  W/ColorUtils: expected specified color aspects (#:#:#:#)
     111  W/HWUI: Image decoding logging dropped!
      95  E/MediaCodec: Media Quality Service not found.
      95  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      95  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      33  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      16  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      16  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      15  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      15  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      15  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      15  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      15  W/HWUI: Unknown dataspace #
      15  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/g.chyavorec.app: Long monitor contention with owner md# Dispatcher (#) at void ok#.f(ek#, boolean)(r#-map-id-#a#acfc#f#eef#e#ee
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@c#d#b
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#e#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@bcd#
       3  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@a#a#e#
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object z#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#fc#a#
       2  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#-d#a#-#f#-#e#-#c#, generation=#)
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#d#f#-bdcc-#dc-b#f#-#aee#, generation=#)
contact sheets: 104 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4314', '5716', '6298', '6929', '9951', '10333', '10633', '10850', '11077', '11359']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 75
   skipped-frames events=75 max=154 total=4007
== Davey: 211
   davey events=211 max=3657ms median=909ms
== NativeLink: 14
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33bm_26

```
part w33bm_26; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1906 ms
THEME (in-app, API 26) → no
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 0
## B0-reduced. Every wave 33 animation of the release build, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0
## B6-reduced. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-reduced before: [checked=false selected=false bounds=[53,1133][1027,1270]]
REC an-want-first-reduced (dev): FRAMES: 8 recorded frames (0.00–5.76 s) → 175 frames at 30 fps
MOTION want-first-reduced reduced: motion +1.37 … +1.67 s after the tap (0.30 s, 4 changed frames of 175; largest change 13.8 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 18)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+2.07s')]
B6-reduced first book: snackbar []
B6-reduced the book again: [checked=true selected=false bounds=[53,1133][1027,1270]] (expected checked=true)
B6-reduced removed: [checked=false selected=false bounds=[53,1133][1027,1270]]
REC an-want-again-reduced (dev): FRAMES: 7 recorded frames (0.00–5.71 s) → 173 frames at 30 fps
MOTION want-again-reduced reduced: motion +1.33 … +1.57 s after the tap (0.23 s, 4 changed frames of 173; largest change 12.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 18)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+1.97s'), ('at0.5', '+1.83s'), ('at1.0', '+2.33s')]
B6-reduced added again: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
B6-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B1-reduced. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_language.xml ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml 
NET the app's connections DROPPED (uid 10077): 1 rule(s)
REC an-leaf-home-reduced (dev): FRAMES: 16 recorded frames (0.00–3.59 s) → 110 frames at 30 fps
MOTION leaf-home-reduced reduced: motion +1.30 … +3.20 s after the tap (1.90 s, 6 changed frames of 110; largest change 97.0 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)) → changes for 1.90 s (see the frames); picks [('first', '+1.30s'), ('plus0.2s', '+1.50s'), ('end', '+3.33s')]
B1-reduced Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г." text="Събития" text="Г
REC an-book-news-reduced (dev): FRAMES: 10 recorded frames (0.00–1.96 s) → 60 frames at 30 fps
MOTION book-news-reduced reduced: motion +0.80 … +1.60 s after the tap (0.80 s, 6 changed frames of 60; largest change 31.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 105)) → changes for 0.80 s (see the frames); picks [('first', '+0.80s'), ('plus0.2s', '+1.00s'), ('end', '+1.67s')]
B1-reduced Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" content-desc="Зареждане…" text="Новини и събития" content-desc="Търсене" 
REC an-book-catalogue-reduced (dev): FRAMES: 8 recorded frames (0.00–7.41 s) → 299 frames at 30 fps
MOTION book-catalogue-reduced reduced: motion +1.33 … +1.60 s after the tap (0.27 s, 3 changed frames of 299; largest change 29.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 118)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+2.00s')]
B1-reduced Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Няма връзка" 
REC an-photo-develop-gallery-reduced (dev): FRAMES: 5 recorded frames (0.00–1.87 s) → 59 frames at 30 fps
MOTION photo-develop-gallery-reduced reduced: motion +1.30 … +1.47 s after the tap (0.17 s, 3 changed frames of 59; largest change 29.1 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 122)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.30s'), ('plus0.2s', '+1.50s'), ('end', '+1.63s')]
B1-reduced Галерия: content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
NET the app's connections allowed again: 0 rule(s) left
B1-reduced catalogue loaded after 1541 ms (full speed)
B1-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B2-reduced. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-reduced (dev): FRAMES: 22 recorded frames (0.00–3.77 s) → 116 frames at 30 fps
MOTION refresh-home-reduced reduced: motion +1.47 … +3.37 s after the tap (1.90 s, 18 changed frames of 116; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)) → changes for 1.90 s (see the frames); picks [('first', '+1.47s'), ('plus0.2s', '+1.67s'), ('end', '+3.53s')]
B2-reduced home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-catalog-reduced (dev): FRAMES: 25 recorded frames (0.00–3.70 s) → 113 frames at 30 fps
MOTION refresh-catalog-reduced reduced: motion +1.37 … +3.33 s after the tap (1.97 s, 21 changed frames of 113; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 1.97 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.43s')]
B2-reduced catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
REC an-refresh-news-reduced (dev): FRAMES: 25 recorded frames (0.00–3.70 s) → 114 frames at 30 fps
MOTION refresh-news-reduced reduced: motion +1.40 … +3.30 s after the tap (1.90 s, 21 changed frames of 114; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 1.90 s (see the frames); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+3.47s')]
B2-reduced news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
REC an-refresh-events-reduced (dev): FRAMES: 25 recorded frames (0.00–3.73 s) → 113 frames at 30 fps
MOTION refresh-events-reduced reduced: motion +1.37 … +3.37 s after the tap (2.00 s, 22 changed frames of 113; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 2.00 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.43s')]
B2-reduced events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
REC an-refresh-gallery-reduced (dev): FRAMES: 28 recorded frames (0.00–4.00 s) → 122 frames at 30 fps
MOTION refresh-gallery-reduced reduced: motion +1.33 … +3.63 s after the tap (2.30 s, 22 changed frames of 122; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)) → changes for 2.30 s (see the frames); picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+3.73s')]
B2-reduced gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
REC an-refresh-about-reduced (dev): FRAMES: 26 recorded frames (0.00–3.85 s) → 117 frames at 30 fps
MOTION refresh-about-reduced reduced: motion +1.37 … +3.50 s after the tap (2.13 s, 23 changed frames of 117; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)) → changes for 2.13 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.57s')]
B2-reduced about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
B2-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B3-reduced. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-reduced (dev): FRAMES: 15 recorded frames (0.00–2.68 s) → 82 frames at 30 fps
MOTION leaf-village-reduced reduced: motion +1.20 … +1.73 s after the tap (0.53 s, 4 changed frames of 82; largest change 41.7 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)) → changes for 0.53 s (see the frames); picks [('first', '+1.20s'), ('plus0.2s', '+1.40s'), ('end', '+2.13s')]
B3-reduced: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
## B4-reduced. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-reduced: the heading first seen after 15 swipes at y=1975 (of 2400)
REC an-ensemble-reduced (dev): FRAMES: 14 recorded frames (0.00–2.76 s) → 85 frames at 30 fps
MOTION ensemble-reduced reduced: motion +1.33 … +2.47 s after the tap (1.13 s, 13 changed frames of 85; largest change 52.3 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 117)) → changes for 1.13 s (see the frames); picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+2.50s')]
B4-reduced after: 233 1226 | Групи и състави | (42, 1191, 424, 1261)
## B5-reduced. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-reduced (dev): FRAMES: 7 recorded frames (0.00–1.93 s) → 60 frames at 30 fps
MOTION owl-messages-reduced reduced: motion +1.23 … +1.57 s after the tap (0.33 s, 3 changed frames of 60; largest change 39.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 125)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.23s'), ('plus0.2s', '+1.43s'), ('end', '+1.67s')]
B5-reduced Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B7-reduced. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-reduced (dev): FRAMES: 7 recorded frames (0.00–2.14 s) → 66 frames at 30 fps
MOTION lamp-on-reduced reduced: motion +1.40 … +1.83 s after the tap (0.43 s, 5 changed frames of 66; largest change 84.3 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 126)) → changes for 0.43 s (see the frames); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+1.87s')]
B7-reduced after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-off-reduced (dev): FRAMES: 6 recorded frames (0.00–2.04 s) → 64 frames at 30 fps
MOTION lamp-off-reduced reduced: motion +1.43 … +1.73 s after the tap (0.30 s, 4 changed frames of 64; largest change 98.5 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 126)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.43s'), ('plus0.2s', '+1.63s'), ('end', '+1.80s')]
B7-reduced theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B8-reduced. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-reduced (dev): FRAMES: 31 recorded frames (0.00–9.07 s) → 287 frames at 30 fps
MOTION scan-open-reduced reduced: motion +1.20 … +8.77 s after the tap (7.57 s, 24 changed frames of 287; largest change 81.5 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 126)) → changes for 7.57 s (see the frames); picks [('first', '+1.20s'), ('plus0.2s', '+1.40s'), ('end', '+9.17s')]
B8-reduced after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-reduced the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
REC an-scan-success-reduced (dev): FRAMES: 12 recorded frames (0.00–2.37 s) → 74 frames at 30 fps
MOTION scan-success-reduced reduced: motion +0.37 … +1.97 s after the tap (1.60 s, 8 changed frames of 74; largest change 53.6 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 91)) → changes for 1.60 s (see the frames); picks [('first', '+0.37s'), ('plus0.2s', '+0.57s'), ('end', '+2.13s'), ('at0.4', '+0.77s'), ('at0.8', '+1.17s')]
B8-reduced after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
B8-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B9-reduced. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/33
REC an-photo-develop-donate-reduced (dev): FRAMES: 5 recorded frames (0.00–1.80 s) → 57 frames at 30 fps
MOTION photo-develop-donate-reduced reduced: motion +1.27 … +1.40 s after the tap (0.13 s, 3 changed frames of 57; largest change 26.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 118)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.27s'), ('plus0.2s', '+1.47s'), ('end', '+1.57s')]
B9-reduced donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
## B10-reduced. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 030110002027.00:martenitsa
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:06 EET
TZ: Fri 2026-12-18 13:06:10 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-reduced (dev): FRAMES: 19 recorded frames (0.00–4.21 s) → 140 frames at 30 fps
MOTION festive-christmas-reduced reduced: motion +1.37 … +3.37 s after the tap (2.00 s, 10 changed frames of 140; largest change 97.1 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 126)) → changes for 2.00 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.77s'), ('at1.5', '+2.87s'), ('at2.5', '+3.87s'), ('at3.5', '+4.33s')]
B10-reduced christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-reduced (dev): FRAMES: 19 recorded frames (0.00–3.82 s) → 117 frames at 30 fps
MOTION festive-martenitsa-reduced reduced: motion +1.37 … +3.30 s after the tap (1.93 s, 10 changed frames of 117; largest change 97.3 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 126)) → changes for 1.93 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.57s'), ('at1.5', '+2.87s'), ('at2.5', '+3.57s'), ('at3.5', '+3.57s')]
B10-reduced martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:00 UTC
device date now: Fri Dec 18 11:06:59 UTC 2026
B10-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B99. Summary lines
MOTION want-first-reduced reduced: motion +1.37 … +1.67 s after the tap (0.30 s, 4 changed frames of 175; largest change 13.8 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 18)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+2.07s')]
B6-reduced first book: snackbar []
MOTION want-again-reduced reduced: motion +1.33 … +1.57 s after the tap (0.23 s, 4 changed frames of 173; largest change 12.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 18)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+1.97s'), ('at0.5', '+1.83s'), ('at1.0', '+2.33s')]
B6-reduced added again: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
MOTION leaf-home-reduced reduced: motion +1.30 … +3.20 s after the tap (1.90 s, 6 changed frames of 110; largest change 97.0 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)) → changes for 1.90 s (see the frames); picks [('first', '+1.30s'), ('plus0.2s', '+1.50s'), ('end', '+3.33s')]
MOTION book-news-reduced reduced: motion +0.80 … +1.60 s after the tap (0.80 s, 6 changed frames of 60; largest change 31.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 105)) → changes for 0.80 s (see the frames); picks [('first', '+0.80s'), ('plus0.2s', '+1.00s'), ('end', '+1.67s')]
B1-reduced Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" content-desc="Зареждане…" text="Новини и събития" content-desc="Търсене" 
MOTION book-catalogue-reduced reduced: motion +1.33 … +1.60 s after the tap (0.27 s, 3 changed frames of 299; largest change 29.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 118)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+2.00s')]
B1-reduced Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Няма връзка" 
MOTION photo-develop-gallery-reduced reduced: motion +1.30 … +1.47 s after the tap (0.17 s, 3 changed frames of 59; largest change 29.1 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 122)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.30s'), ('plus0.2s', '+1.50s'), ('end', '+1.63s')]
MOTION refresh-home-reduced reduced: motion +1.47 … +3.37 s after the tap (1.90 s, 18 changed frames of 116; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)) → changes for 1.90 s (see the frames); picks [('first', '+1.47s'), ('plus0.2s', '+1.67s'), ('end', '+3.53s')]
MOTION refresh-catalog-reduced reduced: motion +1.37 … +3.33 s after the tap (1.97 s, 21 changed frames of 113; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 1.97 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.43s')]
MOTION refresh-news-reduced reduced: motion +1.40 … +3.30 s after the tap (1.90 s, 21 changed frames of 114; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 1.90 s (see the frames); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+3.47s')]
MOTION refresh-events-reduced reduced: motion +1.37 … +3.37 s after the tap (2.00 s, 22 changed frames of 113; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 2.00 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.43s')]
MOTION refresh-gallery-reduced reduced: motion +1.33 … +3.63 s after the tap (2.30 s, 22 changed frames of 122; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)) → changes for 2.30 s (see the frames); picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+3.73s')]
MOTION refresh-about-reduced reduced: motion +1.37 … +3.50 s after the tap (2.13 s, 23 changed frames of 117; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)) → changes for 2.13 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.57s')]
MOTION leaf-village-reduced reduced: motion +1.20 … +1.73 s after the tap (0.53 s, 4 changed frames of 82; largest change 41.7 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)) → changes for 0.53 s (see the frames); picks [('first', '+1.20s'), ('plus0.2s', '+1.40s'), ('end', '+2.13s')]
MOTION ensemble-reduced reduced: motion +1.33 … +2.47 s after the tap (1.13 s, 13 changed frames of 85; largest change 52.3 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 117)) → changes for 1.13 s (see the frames); picks [('first', '+1.33s'), ('plus0.2s', '+1.53s'), ('end', '+2.50s')]
MOTION owl-messages-reduced reduced: motion +1.23 … +1.57 s after the tap (0.33 s, 3 changed frames of 60; largest change 39.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 125)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.23s'), ('plus0.2s', '+1.43s'), ('end', '+1.67s')]
B5-reduced Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
MOTION lamp-on-reduced reduced: motion +1.40 … +1.83 s after the tap (0.43 s, 5 changed frames of 66; largest change 84.3 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 126)) → changes for 0.43 s (see the frames); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+1.87s')]
MOTION lamp-off-reduced reduced: motion +1.43 … +1.73 s after the tap (0.30 s, 4 changed frames of 64; largest change 98.5 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 126)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.43s'), ('plus0.2s', '+1.63s'), ('end', '+1.80s')]
MOTION scan-open-reduced reduced: motion +1.20 … +8.77 s after the tap (7.57 s, 24 changed frames of 287; largest change 81.5 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 126)) → changes for 7.57 s (see the frames); picks [('first', '+1.20s'), ('plus0.2s', '+1.40s'), ('end', '+9.17s')]
MOTION scan-success-reduced reduced: motion +0.37 … +1.97 s after the tap (1.60 s, 8 changed frames of 74; largest change 53.6 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 91)) → changes for 1.60 s (see the frames); picks [('first', '+0.37s'), ('plus0.2s', '+0.57s'), ('end', '+2.13s'), ('at0.4', '+0.77s'), ('at0.8', '+1.17s')]
B8-reduced after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
MOTION photo-develop-donate-reduced reduced: motion +1.27 … +1.40 s after the tap (0.13 s, 3 changed frames of 57; largest change 26.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 118)) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.27s'), ('plus0.2s', '+1.47s'), ('end', '+1.57s')]
MOTION festive-christmas-reduced reduced: motion +1.37 … +3.37 s after the tap (2.00 s, 10 changed frames of 140; largest change 97.1 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 126)) → changes for 2.00 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.77s'), ('at1.5', '+2.87s'), ('at2.5', '+3.87s'), ('at3.5', '+4.33s')]
MOTION festive-martenitsa-reduced reduced: motion +1.37 … +3.30 s after the tap (1.93 s, 10 changed frames of 117; largest change 97.3 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 126)) → changes for 1.93 s (see the frames); picks [('first', '+1.37s'), ('plus0.2s', '+1.57s'), ('end', '+3.57s'), ('at1.5', '+2.87s'), ('at2.5', '+3.57s'), ('at3.5', '+3.57s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33bm_26 (API 26, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33bm_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 63 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: няма | Студен старт · 7 | Първи кадър: медиана 661 мс, последен 661 мс | Пълно показване: медиана 1244 мс, последно 1000 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: няма" text="Студен старт · 7" text="Първи кадър: медиана 661 мс, последен 661 мс" text="Пълно показване: медиана 1244 мс, последно 1000 мс" text="Няма записани грешки." content-desc="Назад" t
APP W/E lines (pids ['5370', '6606', '7115', '7616', '11012', '11203', '11425']): 51 in 13 groups
      11  E/eglCodecCommon: glUtilsParamSize: unknow param #
       9  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       9  E/ResourceType: Style contains key with bad entry: #
       9  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       2  W/GoogleApiManager: The service for dl# is not available: r#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bf-#-#b#-#-#ff#e#f#b, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#b#-aecf-#b#a-#d#-#ebcb#b#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#a#c#-e#b#-#b#-#-fd#afb#, generation=#)
       1  W/zygote64: Long wait of #.#ms for Thread[#,tid=#,Suspended,Thread*=#,peer=#,"Jit thread pool worker thread #"] suspension
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       1  W/ConnectionStatusConfig: Dynamic lookup for intent failed for action: com.google.android.gms.chimera.container.moduleinstall.ModuleInst
       1  W/GmsClient: unable to connect to service: com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.STAR
contact sheets: 64 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5370', '6606', '7115', '7616', '11012', '11203', '11425']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33bm_36x

```
part w33bm_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5180 ms
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## B0-reduced. Every wave 33 animation of the release build, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B6-reduced. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-reduced before: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-first-reduced (emu): FRAMES: 152 recorded frames (0.00–8.25 s) → 249 frames at 30 fps
MOTION want-first-reduced reduced: motion +1.67 … +3.53 s after the tap (1.87 s, 5 changed frames of 249; largest change 12.9 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 18)) → changes for 1.87 s (see the frames); picks [('first', '+1.67s'), ('plus0.2s', '+1.87s'), ('end', '+3.93s')]
B6-reduced first book: snackbar []
B6-reduced the book again: [checked=true selected=false bounds=[53,1198][1027,1335]] (expected checked=true)
B6-reduced removed: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-again-reduced (emu): FRAMES: 133 recorded frames (0.00–7.26 s) → 219 frames at 30 fps
MOTION want-again-reduced reduced: motion +1.60 … +3.40 s after the tap (1.80 s, 5 changed frames of 219; largest change 15.2 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 18)) → changes for 1.80 s (see the frames); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+3.80s'), ('at0.5', '+2.10s'), ('at1.0', '+2.60s')]
B6-reduced added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
B6-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B1-reduced. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml ./shared_prefs/widget_preview.xml 
NET the app's connections DROPPED (uid 10216): 1 rule(s)
REC an-leaf-home-reduced (emu): FRAMES: 136 recorded frames (0.01–10.04 s) → 302 frames at 30 fps
MOTION leaf-home-reduced reduced: motion +0.34 … +0.34 s after the tap (0.00 s, 1 changed frames of 302; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.34s'), ('plus0.2s', '+0.54s'), ('end', '+0.74s')]
B1-reduced Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма връзка" text="Провери интернет връзкат
REC an-book-news-reduced (emu): FRAMES: 181 recorded frames (0.00–8.27 s) → 249 frames at 30 fps
MOTION book-news-reduced reduced: motion +1.77 … +2.47 s after the tap (0.70 s, 3 changed frames of 249; largest change 24.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 105)) → changes for 0.70 s (see the frames); picks [('first', '+1.77s'), ('plus0.2s', '+1.97s'), ('end', '+2.87s')]
B1-reduced Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
REC an-book-catalogue-reduced (emu): FRAMES: 186 recorded frames (0.00–8.29 s) → 250 frames at 30 fps
MOTION book-catalogue-reduced reduced: motion +1.53 … +2.10 s after the tap (0.57 s, 3 changed frames of 250; largest change 25.5 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 110)) → changes for 0.57 s (see the frames); picks [('first', '+1.53s'), ('plus0.2s', '+1.73s'), ('end', '+2.50s')]
B1-reduced Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
REC an-photo-develop-gallery-reduced (emu): FRAMES: 181 recorded frames (0.00–8.21 s) → 248 frames at 30 fps
MOTION photo-develop-gallery-reduced reduced: motion +1.57 … +2.33 s after the tap (0.77 s, 3 changed frames of 248; largest change 17.6 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 107)) → changes for 0.77 s (see the frames); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+2.73s')]
B1-reduced Галерия: content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
NET the app's connections allowed again: 0 rule(s) left
B1-reduced catalogue loaded after 2857 ms (full speed)
B1-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B2-reduced. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-reduced (emu): FRAMES: 137 recorded frames (0.00–8.13 s) → 245 frames at 30 fps
MOTION refresh-home-reduced reduced: motion +1.60 … +5.23 s after the tap (3.63 s, 12 changed frames of 245; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)) → changes for 3.63 s (see the frames); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+5.63s')]
B2-reduced home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-catalog-reduced (emu): FRAMES: 133 recorded frames (0.00–8.26 s) → 249 frames at 30 fps
MOTION refresh-catalog-reduced reduced: motion +1.90 … +6.17 s after the tap (4.27 s, 10 changed frames of 249; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)) → changes for 4.27 s (see the frames); picks [('first', '+1.90s'), ('plus0.2s', '+2.10s'), ('end', '+6.57s')]
B2-reduced catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
REC an-refresh-news-reduced (emu): FRAMES: 194 recorded frames (0.00–8.14 s) → 245 frames at 30 fps
MOTION refresh-news-reduced reduced: motion +6.13 … +6.13 s after the tap (0.00 s, 1 changed frames of 245; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+6.13s'), ('plus0.2s', '+6.33s'), ('end', '+6.53s')]
B2-reduced news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
REC an-refresh-events-reduced (emu): FRAMES: 152 recorded frames (0.00–8.12 s) → 245 frames at 30 fps
MOTION refresh-events-reduced reduced: motion +1.43 … +4.77 s after the tap (3.33 s, 10 changed frames of 245; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 3.33 s (see the frames); picks [('first', '+1.43s'), ('plus0.2s', '+1.63s'), ('end', '+5.17s')]
B2-reduced events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
REC an-refresh-gallery-reduced (emu): FRAMES: 139 recorded frames (0.00–8.24 s) → 248 frames at 30 fps
MOTION refresh-gallery-reduced reduced: motion +0.43 … +5.13 s after the tap (4.70 s, 14 changed frames of 248; largest change 1.0 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 66)) → changes for 4.70 s (see the frames); picks [('first', '+0.43s'), ('plus0.2s', '+0.63s'), ('end', '+5.53s')]
B2-reduced gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
REC an-refresh-about-reduced (emu): FRAMES: 128 recorded frames (0.00–8.04 s) → 242 frames at 30 fps
MOTION refresh-about-reduced reduced: motion +1.70 … +5.43 s after the tap (3.73 s, 12 changed frames of 242; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)) → changes for 3.73 s (see the frames); picks [('first', '+1.70s'), ('plus0.2s', '+1.90s'), ('end', '+5.83s')]
B2-reduced about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
B2-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B3-reduced. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-reduced (emu): FRAMES: 139 recorded frames (0.00–8.38 s) → 253 frames at 30 fps
MOTION leaf-village-reduced reduced: motion +1.43 … +2.90 s after the tap (1.47 s, 4 changed frames of 253; largest change 30.7 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 111)) → changes for 1.47 s (see the frames); picks [('first', '+1.43s'), ('plus0.2s', '+1.63s'), ('end', '+3.30s')]
B3-reduced: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
## B4-reduced. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-reduced: the heading first seen after 15 swipes at y=2211 (of 2400)
REC an-ensemble-reduced (emu): FRAMES: 189 recorded frames (0.00–9.06 s) → 273 frames at 30 fps
MOTION ensemble-reduced reduced: motion +0.03 … +0.03 s after the tap (0.00 s, 1 changed frames of 273; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.03s'), ('plus0.2s', '+0.23s'), ('end', '+0.43s')]
B4-reduced after: 233 1680 | Групи и състави | (42, 1645, 425, 1715)
## B5-reduced. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-reduced (emu): FRAMES: 154 recorded frames (0.00–7.27 s) → 219 frames at 30 fps
MOTION owl-messages-reduced reduced: motion +1.57 … +2.87 s after the tap (1.30 s, 3 changed frames of 219; largest change 16.3 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 114)) → changes for 1.30 s (see the frames); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+3.27s')]
B5-reduced Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B7-reduced. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-reduced (emu): FRAMES: 105 recorded frames (0.00–6.18 s) → 187 frames at 30 fps
MOTION lamp-on-reduced reduced: motion +1.67 … +4.60 s after the tap (2.93 s, 10 changed frames of 187; largest change 91.6 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)) → changes for 2.93 s (see the frames); picks [('first', '+1.67s'), ('plus0.2s', '+1.87s'), ('end', '+5.00s')]
B7-reduced after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-off-reduced (emu): FRAMES: 118 recorded frames (0.01–6.21 s) → 187 frames at 30 fps
MOTION lamp-off-reduced reduced: motion +1.54 … +3.51 s after the tap (1.97 s, 6 changed frames of 187; largest change 84.8 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 120)) → changes for 1.97 s (see the frames); picks [('first', '+1.54s'), ('plus0.2s', '+1.74s'), ('end', '+3.91s')]
B7-reduced theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B8-reduced. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-reduced (emu): FRAMES: 129 recorded frames (0.00–8.84 s) → 266 frames at 30 fps
MOTION scan-open-reduced reduced: motion +1.57 … +8.33 s after the tap (6.77 s, 17 changed frames of 266; largest change 49.9 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 120)) → changes for 6.77 s (see the frames); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+8.53s')]
B8-reduced after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-reduced the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
REC an-scan-success-reduced (emu): FRAMES: 80 recorded frames (0.00–7.21 s) → 218 frames at 30 fps
MOTION scan-success-reduced reduced: motion +0.17 … +2.37 s after the tap (2.20 s, 4 changed frames of 218; largest change 20.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 100)) → changes for 2.20 s (see the frames); picks [('first', '+0.17s'), ('plus0.2s', '+0.37s'), ('end', '+2.77s'), ('at0.4', '+0.57s'), ('at0.8', '+0.97s')]
B8-reduced after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
B8-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B9-reduced. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/19
REC an-photo-develop-donate-reduced (emu): FRAMES: 179 recorded frames (0.00–8.30 s) → 250 frames at 30 fps
MOTION photo-develop-donate-reduced reduced: motion +1.53 … +2.60 s after the tap (1.07 s, 4 changed frames of 250; largest change 23.1 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 112)) → changes for 1.07 s (see the frames); picks [('first', '+1.53s'), ('plus0.2s', '+1.73s'), ('end', '+3.00s')]
B9-reduced donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
## B10-reduced. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 030110002027.00:martenitsa
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:11 EET
TZ: Fri 2026-12-18 13:11:49 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-reduced (emu): FRAMES: 136 recorded frames (0.00–10.84 s) → 326 frames at 30 fps
MOTION festive-christmas-reduced reduced: motion +0.40 … +0.50 s after the tap (0.10 s, 2 changed frames of 326; largest change 0.2 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.40s'), ('plus0.2s', '+0.60s'), ('end', '+0.90s'), ('at1.5', '+1.90s'), ('at2.5', '+2.90s'), ('at3.5', '+3.90s')]
B10-reduced christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-reduced (emu): FRAMES: 122 recorded frames (0.00–11.09 s) → 334 frames at 30 fps
MOTION festive-martenitsa-reduced reduced: motion +0.00 … +1.50 s after the tap (1.50 s, 4 changed frames of 334; largest change 0.2 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 2)) → changes for 1.50 s (see the frames); picks [('first', '+0.00s'), ('plus0.2s', '+0.20s'), ('end', '+1.90s'), ('at1.5', '+1.50s'), ('at2.5', '+2.50s'), ('at3.5', '+3.50s')]
B10-reduced martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:00 UTC
device date now: Fri Dec 18 11:13:04 UTC 2026
B10-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B99. Summary lines
MOTION want-first-reduced reduced: motion +1.67 … +3.53 s after the tap (1.87 s, 5 changed frames of 249; largest change 12.9 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 18)) → changes for 1.87 s (see the frames); picks [('first', '+1.67s'), ('plus0.2s', '+1.87s'), ('end', '+3.93s')]
B6-reduced first book: snackbar []
MOTION want-again-reduced reduced: motion +1.60 … +3.40 s after the tap (1.80 s, 5 changed frames of 219; largest change 15.2 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 18)) → changes for 1.80 s (see the frames); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+3.80s'), ('at0.5', '+2.10s'), ('at1.0', '+2.60s')]
B6-reduced added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
MOTION leaf-home-reduced reduced: motion +0.34 … +0.34 s after the tap (0.00 s, 1 changed frames of 302; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.34s'), ('plus0.2s', '+0.54s'), ('end', '+0.74s')]
MOTION book-news-reduced reduced: motion +1.77 … +2.47 s after the tap (0.70 s, 3 changed frames of 249; largest change 24.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 105)) → changes for 0.70 s (see the frames); picks [('first', '+1.77s'), ('plus0.2s', '+1.97s'), ('end', '+2.87s')]
B1-reduced Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
MOTION book-catalogue-reduced reduced: motion +1.53 … +2.10 s after the tap (0.57 s, 3 changed frames of 250; largest change 25.5 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 110)) → changes for 0.57 s (see the frames); picks [('first', '+1.53s'), ('plus0.2s', '+1.73s'), ('end', '+2.50s')]
B1-reduced Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
MOTION photo-develop-gallery-reduced reduced: motion +1.57 … +2.33 s after the tap (0.77 s, 3 changed frames of 248; largest change 17.6 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 107)) → changes for 0.77 s (see the frames); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+2.73s')]
MOTION refresh-home-reduced reduced: motion +1.60 … +5.23 s after the tap (3.63 s, 12 changed frames of 245; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)) → changes for 3.63 s (see the frames); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+5.63s')]
MOTION refresh-catalog-reduced reduced: motion +1.90 … +6.17 s after the tap (4.27 s, 10 changed frames of 249; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)) → changes for 4.27 s (see the frames); picks [('first', '+1.90s'), ('plus0.2s', '+2.10s'), ('end', '+6.57s')]
MOTION refresh-news-reduced reduced: motion +6.13 … +6.13 s after the tap (0.00 s, 1 changed frames of 245; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+6.13s'), ('plus0.2s', '+6.33s'), ('end', '+6.53s')]
MOTION refresh-events-reduced reduced: motion +1.43 … +4.77 s after the tap (3.33 s, 10 changed frames of 245; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 3.33 s (see the frames); picks [('first', '+1.43s'), ('plus0.2s', '+1.63s'), ('end', '+5.17s')]
MOTION refresh-gallery-reduced reduced: motion +0.43 … +5.13 s after the tap (4.70 s, 14 changed frames of 248; largest change 1.0 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 66)) → changes for 4.70 s (see the frames); picks [('first', '+0.43s'), ('plus0.2s', '+0.63s'), ('end', '+5.53s')]
MOTION refresh-about-reduced reduced: motion +1.70 … +5.43 s after the tap (3.73 s, 12 changed frames of 242; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)) → changes for 3.73 s (see the frames); picks [('first', '+1.70s'), ('plus0.2s', '+1.90s'), ('end', '+5.83s')]
MOTION leaf-village-reduced reduced: motion +1.43 … +2.90 s after the tap (1.47 s, 4 changed frames of 253; largest change 30.7 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 111)) → changes for 1.47 s (see the frames); picks [('first', '+1.43s'), ('plus0.2s', '+1.63s'), ('end', '+3.30s')]
MOTION ensemble-reduced reduced: motion +0.03 … +0.03 s after the tap (0.00 s, 1 changed frames of 273; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.03s'), ('plus0.2s', '+0.23s'), ('end', '+0.43s')]
MOTION owl-messages-reduced reduced: motion +1.57 … +2.87 s after the tap (1.30 s, 3 changed frames of 219; largest change 16.3 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 114)) → changes for 1.30 s (see the frames); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+3.27s')]
B5-reduced Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
MOTION lamp-on-reduced reduced: motion +1.67 … +4.60 s after the tap (2.93 s, 10 changed frames of 187; largest change 91.6 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)) → changes for 2.93 s (see the frames); picks [('first', '+1.67s'), ('plus0.2s', '+1.87s'), ('end', '+5.00s')]
MOTION lamp-off-reduced reduced: motion +1.54 … +3.51 s after the tap (1.97 s, 6 changed frames of 187; largest change 84.8 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 120)) → changes for 1.97 s (see the frames); picks [('first', '+1.54s'), ('plus0.2s', '+1.74s'), ('end', '+3.91s')]
MOTION scan-open-reduced reduced: motion +1.57 … +8.33 s after the tap (6.77 s, 17 changed frames of 266; largest change 49.9 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 120)) → changes for 6.77 s (see the frames); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+8.53s')]
MOTION scan-success-reduced reduced: motion +0.17 … +2.37 s after the tap (2.20 s, 4 changed frames of 218; largest change 20.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 100)) → changes for 2.20 s (see the frames); picks [('first', '+0.17s'), ('plus0.2s', '+0.37s'), ('end', '+2.77s'), ('at0.4', '+0.57s'), ('at0.8', '+0.97s')]
B8-reduced after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
MOTION photo-develop-donate-reduced reduced: motion +1.53 … +2.60 s after the tap (1.07 s, 4 changed frames of 250; largest change 23.1 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 112)) → changes for 1.07 s (see the frames); picks [('first', '+1.53s'), ('plus0.2s', '+1.73s'), ('end', '+3.00s')]
MOTION festive-christmas-reduced reduced: motion +0.40 … +0.50 s after the tap (0.10 s, 2 changed frames of 326; largest change 0.2 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.40s'), ('plus0.2s', '+0.60s'), ('end', '+0.90s'), ('at1.5', '+1.90s'), ('at2.5', '+2.90s'), ('at3.5', '+3.90s')]
MOTION festive-martenitsa-reduced reduced: motion +0.00 … +1.50 s after the tap (1.50 s, 4 changed frames of 334; largest change 0.2 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 2)) → changes for 1.50 s (see the frames); picks [('first', '+0.00s'), ('plus0.2s', '+0.20s'), ('end', '+1.90s'), ('at1.5', '+1.50s'), ('at2.5', '+2.50s'), ('at3.5', '+3.50s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33bm_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33bm_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 92 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 7 | Първи кадър: медиана 4054 мс, последен 1399 мс | Пълно показване: медиана 4382 мс, последно 2165 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 7" text="Първи кадър: медиана 4054 мс, последен 1399 мс" text="Пълно показване: медиана 4382 мс, последно 2165 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3951', '5667', '6518', '7075', '10040', '10386', '10712']): 866 in 44 groups
     264  W/Codec2Client: query -- param skipped: index = #.
     192  W/ColorUtils: expected specified color aspects (#:#:#:#)
      70  W/HWUI: Image decoding logging dropped!
      67  E/MediaCodec: Media Quality Service not found.
      67  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      67  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      15  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      11  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      11  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       9  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       9  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       9  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       9  W/HWUI: Unknown dataspace #
       9  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#d#a#
       3  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       3  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@bc#be
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object z#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#b#d#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#c#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#e#-bf#e-#ef#-#-#eb#c#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#ead#
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void pk#.l()(r#-map-id-#a#acfc#f#eef#e#ee
       2  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at javax.net.ssl.SSLEngineResult com.a
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#ffc#b
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at jk# pk#.i(java.lang.String)(r#-map-id-#a#
contact sheets: 93 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3951', '5667', '6518', '7075', '10040', '10386', '10712']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 59
   skipped-frames events=59 max=191 total=3525
== Davey: 164
   davey events=164 max=5017ms median=935ms
== NativeLink: 9
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33bn_36x

```
part w33bn_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3860 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## B0-night. Every wave 33 animation of the release build, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B6-night. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-night before: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-first-night (emu): FRAMES: 151 recorded frames (0.00–8.18 s) → 247 frames at 30 fps
MOTION want-first-night: motion +1.53 … +6.63 s after the tap (5.10 s, 15 changed frames of 247; largest change 27.0 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 115)); picks [('25', '+2.80s'), ('mid', '+4.07s'), ('75', '+5.33s'), ('end', '+7.03s'), ('at0.3', '+1.83s'), ('at0.5', '+2.03s'), ('at0.8', '+2.33s')]
OWNER phone-night/08-want-first-confetti.jpg ← want-first-night-at0.5
B6-night TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-night the book again: [checked=true selected=false bounds=[53,1198][1027,1335]] (expected checked=true)
B6-night removed: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-again-night (emu): FRAMES: 136 recorded frames (0.00–7.22 s) → 218 frames at 30 fps
MOTION want-again-night: motion +1.70 … +3.57 s after the tap (1.87 s, 8 changed frames of 218; largest change 12.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 31)); picks [('25', '+2.13s'), ('mid', '+2.63s'), ('75', '+3.10s'), ('end', '+3.97s'), ('at0.5', '+2.20s'), ('at1.0', '+2.70s')]
OWNER phone-night/09-want-shelf.jpg ← want-again-night-mid
B6-night added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
B6-night: FATAL(any process)=0 of the app=0 ANR=0
## B1-night. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml ./shared_prefs/widget_preview.xml 
NET the app's connections DROPPED (uid 10216): 1 rule(s)
REC an-leaf-home-night (emu): FRAMES: 146 recorded frames (0.00–9.85 s) → 297 frames at 30 fps
MOTION leaf-home-night: motion +0.13 … +1.03 s after the tap (0.90 s, 6 changed frames of 297; largest change 6.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+0.33s'), ('mid', '+0.57s'), ('75', '+0.80s'), ('end', '+1.43s')]
OWNER phone-night/04-leaf-home.jpg ← leaf-home-night-mid
B1-night Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Събития" text="Галерия" text="За читалището
REC an-book-news-night (emu): FRAMES: 125 recorded frames (0.00–8.07 s) → 243 frames at 30 fps
MOTION book-news-night: motion +0.07 … +7.77 s after the tap (7.70 s, 31 changed frames of 243; largest change 20.1 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 104)); picks [('25', '+1.97s'), ('mid', '+3.90s'), ('75', '+5.83s'), ('end', '+7.77s')]
OWNER phone-night/03-book-news.jpg ← book-news-night-mid
B1-night Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
REC an-book-catalogue-night (emu): FRAMES: 132 recorded frames (0.00–8.25 s) → 249 frames at 30 fps
MOTION book-catalogue-night: motion +1.40 … +7.80 s after the tap (6.40 s, 24 changed frames of 249; largest change 20.3 % of the screen; CONFETTI-LIKE (14 frames with ≥ 12 scattered cells, max 108)); picks [('25', '+3.00s'), ('mid', '+4.60s'), ('75', '+6.20s'), ('end', '+7.97s')]
OWNER phone-night/02-book-catalogue.jpg ← book-catalogue-night-mid
B1-night Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
REC an-photo-develop-gallery-night (emu): FRAMES: 121 recorded frames (0.00–8.12 s) → 245 frames at 30 fps
MOTION photo-develop-gallery-night: motion +1.37 … +7.60 s after the tap (6.23 s, 19 changed frames of 245; largest change 18.9 % of the screen; CONFETTI-LIKE (14 frames with ≥ 12 scattered cells, max 101)); picks [('25', '+2.90s'), ('mid', '+4.47s'), ('75', '+6.03s'), ('end', '+7.83s')]
OWNER phone-night/14-photo-develop-gallery.jpg ← photo-develop-gallery-night-mid
B1-night Галерия: content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
NET the app's connections allowed again: 0 rule(s) left
B1-night catalogue loaded after 2936 ms (full speed)
B1-night: FATAL(any process)=0 of the app=0 ANR=0
## B2-night. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-night (emu): FRAMES: 158 recorded frames (0.00–7.96 s) → 240 frames at 30 fps
MOTION refresh-home-night: motion +1.47 … +4.50 s after the tap (3.03 s, 12 changed frames of 240; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+2.20s'), ('mid', '+2.97s'), ('75', '+3.73s'), ('end', '+4.90s')]
OWNER phone-night/01-refresh-home.jpg ← refresh-home-night-mid
B2-night home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-catalog-night (emu): FRAMES: 152 recorded frames (0.00–8.18 s) → 247 frames at 30 fps
MOTION refresh-catalog-night: motion +1.70 … +5.20 s after the tap (3.50 s, 11 changed frames of 247; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+2.57s'), ('mid', '+3.43s'), ('75', '+4.30s'), ('end', '+5.60s')]
B2-night catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
REC an-refresh-news-night (emu): FRAMES: 198 recorded frames (0.00–8.11 s) → 245 frames at 30 fps
MOTION refresh-news-night: NO CHANGE after the tap (max 0 px)
B2-night news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
REC an-refresh-events-night (emu): FRAMES: 178 recorded frames (0.00–8.36 s) → 252 frames at 30 fps
MOTION refresh-events-night: motion +1.40 … +5.00 s after the tap (3.60 s, 12 changed frames of 252; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+2.30s'), ('mid', '+3.20s'), ('75', '+4.10s'), ('end', '+5.40s')]
B2-night events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
REC an-refresh-gallery-night (emu): FRAMES: 142 recorded frames (0.00–8.10 s) → 244 frames at 30 fps
MOTION refresh-gallery-night: motion +0.43 … +5.97 s after the tap (5.53 s, 18 changed frames of 244; largest change 1.1 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 71)); picks [('25', '+1.80s'), ('mid', '+3.20s'), ('75', '+4.57s'), ('end', '+6.37s')]
B2-night gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
REC an-refresh-about-night (emu): FRAMES: 142 recorded frames (0.00–7.97 s) → 240 frames at 30 fps
MOTION refresh-about-night: motion +1.47 … +4.80 s after the tap (3.33 s, 13 changed frames of 240; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.30s'), ('mid', '+3.13s'), ('75', '+3.93s'), ('end', '+5.20s')]
B2-night about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
B2-night: FATAL(any process)=0 of the app=0 ANR=0
## B3-night. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-night (emu): FRAMES: 145 recorded frames (0.00–8.29 s) → 250 frames at 30 fps
MOTION leaf-village-night: motion +1.43 … +5.20 s after the tap (3.77 s, 17 changed frames of 250; largest change 13.2 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 86)); picks [('25', '+2.37s'), ('mid', '+3.30s'), ('75', '+4.23s'), ('end', '+5.60s')]
OWNER phone-night/05-leaf-village.jpg ← leaf-village-night-mid
B3-night: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
## B4-night. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-night: the heading first seen after 15 swipes at y=2147 (of 2400)
REC an-ensemble-night (emu): FRAMES: 199 recorded frames (0.00–9.42 s) → 284 frames at 30 fps
MOTION ensemble-night: motion +1.43 … +4.13 s after the tap (2.70 s, 12 changed frames of 284; largest change 54.4 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 121)); picks [('25', '+2.10s'), ('mid', '+2.77s'), ('75', '+3.43s'), ('end', '+4.53s')]
OWNER phone-night/06-ensemble.jpg ← ensemble-night-mid
B4-night after: 233 1429 | Групи и състави | (42, 1394, 425, 1464)
## B5-night. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-night (emu): FRAMES: 145 recorded frames (0.00–7.21 s) → 218 frames at 30 fps
MOTION owl-messages-night: motion +1.43 … +4.20 s after the tap (2.77 s, 11 changed frames of 218; largest change 10.7 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+2.10s'), ('mid', '+2.80s'), ('75', '+3.50s'), ('end', '+4.60s')]
OWNER phone-night/07-owl-messages.jpg ← owl-messages-night-mid
B5-night Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B7-night. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-night (emu): FRAMES: 96 recorded frames (0.00–6.14 s) → 185 frames at 30 fps
MOTION lamp-on-night: motion +1.73 … +3.73 s after the tap (2.00 s, 10 changed frames of 185; largest change 99.4 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+2.23s'), ('mid', '+2.73s'), ('75', '+3.23s'), ('end', '+4.13s')]
OWNER phone-night/10-lamp-on.jpg ← lamp-on-night-mid
B7-night after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-off-night (emu): FRAMES: 103 recorded frames (0.00–6.18 s) → 187 frames at 30 fps
MOTION lamp-off-night: motion +1.70 … +1.70 s after the tap (0.00 s, 1 changed frames of 187; largest change 47.1 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 106)); picks [('25', '+1.70s'), ('mid', '+1.70s'), ('75', '+1.70s'), ('end', '+2.10s')]
OWNER phone-night/10b-lamp-off.jpg ← lamp-off-night-mid
B7-night theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-night: FATAL(any process)=0 of the app=0 ANR=0
## B8-night. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-night (emu): FRAMES: 162 recorded frames (0.00–9.25 s) → 279 frames at 30 fps
MOTION scan-open-night: motion +1.40 … +8.57 s after the tap (7.17 s, 23 changed frames of 279; largest change 51.7 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 120)); picks [('25', '+3.17s'), ('mid', '+4.97s'), ('75', '+6.77s'), ('end', '+8.97s')]
OWNER phone-night/11-scan-beam.jpg ← scan-open-night-mid
B8-night after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-night the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
REC an-scan-success-night (emu): FRAMES: 110 recorded frames (0.00–7.25 s) → 219 frames at 30 fps
MOTION scan-success-night: motion +0.07 … +1.87 s after the tap (1.80 s, 4 changed frames of 219; largest change 19.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 82)); picks [('25', '+0.50s'), ('mid', '+0.97s'), ('75', '+1.40s'), ('end', '+2.27s'), ('at0.4', '+0.47s'), ('at0.8', '+0.87s')]
OWNER phone-night/12-scan-success.jpg ← scan-success-night-mid
B8-night after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
B8-night: FATAL(any process)=0 of the app=0 ANR=0
## B9-night. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/20
REC an-photo-develop-donate-night (emu): FRAMES: 177 recorded frames (0.00–8.25 s) → 249 frames at 30 fps
MOTION photo-develop-donate-night: motion +1.50 … +3.93 s after the tap (2.43 s, 11 changed frames of 249; largest change 21.3 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 113)); picks [('25', '+2.10s'), ('mid', '+2.70s'), ('75', '+3.30s'), ('end', '+4.33s')]
OWNER phone-night/15-photo-develop-donate.jpg ← photo-develop-donate-night-mid
B9-night donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
## B10-night. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 030110002027.00:martenitsa
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:11 EET
TZ: Fri 2026-12-18 13:11:45 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-night (emu): FRAMES: 166 recorded frames (0.00–11.21 s) → 338 frames at 30 fps
MOTION festive-christmas-night: motion +0.07 … +1.40 s after the tap (1.33 s, 8 changed frames of 338; largest change 8.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 9)); picks [('25', '+0.40s'), ('mid', '+0.73s'), ('75', '+1.03s'), ('end', '+1.80s'), ('at1.5', '+1.57s'), ('at2.5', '+2.57s'), ('at3.5', '+3.57s')]
OWNER phone-night/16-festive-christmas.jpg ← festive-christmas-night-mid
B10-night christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-night (emu): FRAMES: 163 recorded frames (0.00–11.28 s) → 339 frames at 30 fps
MOTION festive-martenitsa-night: motion -0.10 … +4.67 s after the tap (4.77 s, 19 changed frames of 339; largest change 85.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.07s'), ('mid', '+2.27s'), ('75', '+3.47s'), ('end', '+5.07s'), ('at1.5', '+1.40s'), ('at2.5', '+2.40s'), ('at3.5', '+3.40s')]
OWNER phone-night/16-festive-martenitsa.jpg ← festive-martenitsa-night-mid
B10-night martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:00 UTC
device date now: Fri Dec 18 11:13:10 UTC 2026
B10-night: FATAL(any process)=0 of the app=0 ANR=0
## B0-nightdark. Нощ in the dark theme: pull-to-refresh, the shelf snackbar, the lamp, the holiday
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG nightdark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## B2-nightdark. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home news)
REC an-refresh-home-nightdark (emu): FRAMES: 163 recorded frames (0.00–8.23 s) → 248 frames at 30 fps
MOTION refresh-home-nightdark: motion +0.43 … +0.47 s after the tap (0.03 s, 2 changed frames of 248; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.43s'), ('mid', '+0.43s'), ('75', '+0.43s'), ('end', '+0.87s')]
OWNER phone-night-dark/01-refresh-home.jpg ← refresh-home-nightdark-mid
B2-nightdark home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-news-nightdark (emu): FRAMES: 199 recorded frames (0.00–8.15 s) → 246 frames at 30 fps
MOTION refresh-news-nightdark: NO CHANGE after the tap (max 1 px)
B2-nightdark news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
B2-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B7-nightdark. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-off-nightdark (emu): FRAMES: 106 recorded frames (0.00–6.18 s) → 187 frames at 30 fps
MOTION lamp-off-nightdark: motion +1.67 … +5.23 s after the tap (3.57 s, 11 changed frames of 187; largest change 82.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 125)); picks [('25', '+2.53s'), ('mid', '+3.43s'), ('75', '+4.33s'), ('end', '+5.63s')]
OWNER phone-night-dark/10b-lamp-off.jpg ← lamp-off-nightdark-mid
B7-nightdark after =Светла|=Light: text="ИЗГЛЕД" text="Тема" text="Светла" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-on-nightdark (emu): FRAMES: 105 recorded frames (0.00–6.25 s) → 189 frames at 30 fps
MOTION lamp-on-nightdark: motion +1.57 … +5.37 s after the tap (3.80 s, 14 changed frames of 189; largest change 98.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+2.50s'), ('mid', '+3.47s'), ('75', '+4.40s'), ('end', '+5.77s')]
OWNER phone-night-dark/10-lamp-on.jpg ← lamp-on-nightdark-mid
B7-nightdark theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B10-nightdark. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:17 EET
TZ: Fri 2026-12-18 13:17:53 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-nightdark (emu): FRAMES: 159 recorded frames (0.00–11.29 s) → 340 frames at 30 fps
MOTION festive-christmas-nightdark: motion +0.37 … +3.67 s after the tap (3.30 s, 10 changed frames of 340; largest change 35.7 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 55)); picks [('25', '+1.17s'), ('mid', '+2.00s'), ('75', '+2.83s'), ('end', '+4.07s'), ('at1.5', '+1.87s'), ('at2.5', '+2.87s'), ('at3.5', '+3.87s')]
OWNER phone-night-dark/16-festive-christmas.jpg ← festive-christmas-nightdark-mid
B10-nightdark christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-25 08:00 UTC
device date now: Fri Dec 18 11:18:37 UTC 2026
B10-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B99. Summary lines
MOTION want-first-night: motion +1.53 … +6.63 s after the tap (5.10 s, 15 changed frames of 247; largest change 27.0 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 115)); picks [('25', '+2.80s'), ('mid', '+4.07s'), ('75', '+5.33s'), ('end', '+7.03s'), ('at0.3', '+1.83s'), ('at0.5', '+2.03s'), ('at0.8', '+2.33s')]
B6-night TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
MOTION want-again-night: motion +1.70 … +3.57 s after the tap (1.87 s, 8 changed frames of 218; largest change 12.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 31)); picks [('25', '+2.13s'), ('mid', '+2.63s'), ('75', '+3.10s'), ('end', '+3.97s'), ('at0.5', '+2.20s'), ('at1.0', '+2.70s')]
B6-night added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
MOTION leaf-home-night: motion +0.13 … +1.03 s after the tap (0.90 s, 6 changed frames of 297; largest change 6.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+0.33s'), ('mid', '+0.57s'), ('75', '+0.80s'), ('end', '+1.43s')]
MOTION book-news-night: motion +0.07 … +7.77 s after the tap (7.70 s, 31 changed frames of 243; largest change 20.1 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 104)); picks [('25', '+1.97s'), ('mid', '+3.90s'), ('75', '+5.83s'), ('end', '+7.77s')]
B1-night Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
MOTION book-catalogue-night: motion +1.40 … +7.80 s after the tap (6.40 s, 24 changed frames of 249; largest change 20.3 % of the screen; CONFETTI-LIKE (14 frames with ≥ 12 scattered cells, max 108)); picks [('25', '+3.00s'), ('mid', '+4.60s'), ('75', '+6.20s'), ('end', '+7.97s')]
B1-night Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
MOTION photo-develop-gallery-night: motion +1.37 … +7.60 s after the tap (6.23 s, 19 changed frames of 245; largest change 18.9 % of the screen; CONFETTI-LIKE (14 frames with ≥ 12 scattered cells, max 101)); picks [('25', '+2.90s'), ('mid', '+4.47s'), ('75', '+6.03s'), ('end', '+7.83s')]
MOTION refresh-home-night: motion +1.47 … +4.50 s after the tap (3.03 s, 12 changed frames of 240; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+2.20s'), ('mid', '+2.97s'), ('75', '+3.73s'), ('end', '+4.90s')]
MOTION refresh-catalog-night: motion +1.70 … +5.20 s after the tap (3.50 s, 11 changed frames of 247; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+2.57s'), ('mid', '+3.43s'), ('75', '+4.30s'), ('end', '+5.60s')]
MOTION refresh-news-night: NO CHANGE after the tap (max 0 px)
MOTION refresh-events-night: motion +1.40 … +5.00 s after the tap (3.60 s, 12 changed frames of 252; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+2.30s'), ('mid', '+3.20s'), ('75', '+4.10s'), ('end', '+5.40s')]
MOTION refresh-gallery-night: motion +0.43 … +5.97 s after the tap (5.53 s, 18 changed frames of 244; largest change 1.1 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 71)); picks [('25', '+1.80s'), ('mid', '+3.20s'), ('75', '+4.57s'), ('end', '+6.37s')]
MOTION refresh-about-night: motion +1.47 … +4.80 s after the tap (3.33 s, 13 changed frames of 240; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.30s'), ('mid', '+3.13s'), ('75', '+3.93s'), ('end', '+5.20s')]
MOTION leaf-village-night: motion +1.43 … +5.20 s after the tap (3.77 s, 17 changed frames of 250; largest change 13.2 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 86)); picks [('25', '+2.37s'), ('mid', '+3.30s'), ('75', '+4.23s'), ('end', '+5.60s')]
MOTION ensemble-night: motion +1.43 … +4.13 s after the tap (2.70 s, 12 changed frames of 284; largest change 54.4 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 121)); picks [('25', '+2.10s'), ('mid', '+2.77s'), ('75', '+3.43s'), ('end', '+4.53s')]
MOTION owl-messages-night: motion +1.43 … +4.20 s after the tap (2.77 s, 11 changed frames of 218; largest change 10.7 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+2.10s'), ('mid', '+2.80s'), ('75', '+3.50s'), ('end', '+4.60s')]
B5-night Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
MOTION lamp-on-night: motion +1.73 … +3.73 s after the tap (2.00 s, 10 changed frames of 185; largest change 99.4 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+2.23s'), ('mid', '+2.73s'), ('75', '+3.23s'), ('end', '+4.13s')]
MOTION lamp-off-night: motion +1.70 … +1.70 s after the tap (0.00 s, 1 changed frames of 187; largest change 47.1 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 106)); picks [('25', '+1.70s'), ('mid', '+1.70s'), ('75', '+1.70s'), ('end', '+2.10s')]
MOTION scan-open-night: motion +1.40 … +8.57 s after the tap (7.17 s, 23 changed frames of 279; largest change 51.7 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 120)); picks [('25', '+3.17s'), ('mid', '+4.97s'), ('75', '+6.77s'), ('end', '+8.97s')]
MOTION scan-success-night: motion +0.07 … +1.87 s after the tap (1.80 s, 4 changed frames of 219; largest change 19.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 82)); picks [('25', '+0.50s'), ('mid', '+0.97s'), ('75', '+1.40s'), ('end', '+2.27s'), ('at0.4', '+0.47s'), ('at0.8', '+0.87s')]
B8-night after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
MOTION photo-develop-donate-night: motion +1.50 … +3.93 s after the tap (2.43 s, 11 changed frames of 249; largest change 21.3 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 113)); picks [('25', '+2.10s'), ('mid', '+2.70s'), ('75', '+3.30s'), ('end', '+4.33s')]
MOTION festive-christmas-night: motion +0.07 … +1.40 s after the tap (1.33 s, 8 changed frames of 338; largest change 8.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 9)); picks [('25', '+0.40s'), ('mid', '+0.73s'), ('75', '+1.03s'), ('end', '+1.80s'), ('at1.5', '+1.57s'), ('at2.5', '+2.57s'), ('at3.5', '+3.57s')]
MOTION festive-martenitsa-night: motion -0.10 … +4.67 s after the tap (4.77 s, 19 changed frames of 339; largest change 85.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.07s'), ('mid', '+2.27s'), ('75', '+3.47s'), ('end', '+5.07s'), ('at1.5', '+1.40s'), ('at2.5', '+2.40s'), ('at3.5', '+3.40s')]
MOTION refresh-home-nightdark: motion +0.43 … +0.47 s after the tap (0.03 s, 2 changed frames of 248; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.43s'), ('mid', '+0.43s'), ('75', '+0.43s'), ('end', '+0.87s')]
MOTION refresh-news-nightdark: NO CHANGE after the tap (max 1 px)
MOTION lamp-off-nightdark: motion +1.67 … +5.23 s after the tap (3.57 s, 11 changed frames of 187; largest change 82.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 125)); picks [('25', '+2.53s'), ('mid', '+3.43s'), ('75', '+4.33s'), ('end', '+5.63s')]
MOTION lamp-on-nightdark: motion +1.57 … +5.37 s after the tap (3.80 s, 14 changed frames of 189; largest change 98.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+2.50s'), ('mid', '+3.47s'), ('75', '+4.40s'), ('end', '+5.77s')]
MOTION festive-christmas-nightdark: motion +0.37 … +3.67 s after the tap (3.30 s, 10 changed frames of 340; largest change 35.7 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 55)); picks [('25', '+1.17s'), ('mid', '+2.00s'), ('75', '+2.83s'), ('end', '+4.07s'), ('at1.5', '+1.87s'), ('at2.5', '+2.87s'), ('at3.5', '+3.87s')]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33bn_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33bn_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 102 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 10 | Първи кадър: медиана 2330 мс, последен 1403 мс | Пълно показване: медиана 2778 мс, последно 1578 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 10" text="Първи кадър: медиана 2330 мс, последен 1403 мс" text="Пълно показване: медиана 2778 мс, последно 1578 мс" text="Няма записани грешки." content-desc="Назад
APP W/E lines (pids ['4185', '5477', '6337', '6903', '9934', '10321', '10632', '11082', '12209', '12446']): 1154 in 55 groups
     354  W/Codec2Client: query -- param skipped: index = #.
     249  W/ColorUtils: expected specified color aspects (#:#:#:#)
     101  W/HWUI: Image decoding logging dropped!
      89  E/MediaCodec: Media Quality Service not found.
      89  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      89  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      20  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      14  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      14  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      13  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
      13  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#bbcf#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#a#a
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@ae#d#ad
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object z#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#c#c
       2  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#e#eb-#a#-#b#-#-#f#e#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@eda#a#
       2  W/JobService: onNetworkChanged() not implemented in androidx.work.impl.background.systemjob.SystemJobService. Must override 
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ab#a#f-#a-#a#c-ac#-dad#dc#e#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#b#b#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#d#e#-b#ce-#ff#-#bb#-#fe#ba#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#-#-#b-#f-#caa#ec#, generation=#)
contact sheets: 103 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4185', '5477', '6337', '6903', '9934', '10321', '10632', '11082', '12209', '12446']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 63
   skipped-frames events=63 max=167 total=2958
== Davey: 192
   davey events=192 max=4463ms median=852ms
== NativeLink: 12
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33c_36x

```
part w33c_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182;  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=5450ms median=6996ms max=8239ms  all=[5450, 6996, 8239, 5926, 7953]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=4062ms median=4435ms max=5289ms  all=[5289, 4435, 5209, 4062, 4102]  states=['COLD']
## C-new-1. 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=3835ms median=4184ms max=4740ms  all=[4184, 3835, 4291, 3909, 4740]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=3579ms median=3872ms max=5488ms  all=[3821, 5488, 3579, 4149, 3872]  states=['COLD']
## C-new-2. 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=3532ms median=3734ms max=4501ms  all=[4501, 4104, 3734, 3532, 3725]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=3054ms median=3580ms max=4635ms  all=[3580, 3054, 4635, 3119, 4153]  states=['COLD']
## C-base-2. 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182;  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=3307ms median=3613ms max=3938ms  all=[3443, 3307, 3613, 3938, 3872]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=3522ms median=3574ms max=3731ms  all=[3574, 3596, 3731, 3522, 3572]  states=['COLD']
## C-base-3. 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-3: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182;  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-3 installed n=5 min=3427ms median=3737ms max=4665ms  all=[4034, 4665, 3465, 3737, 3427]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-3 speed-prof n=5 min=2623ms median=3736ms max=4228ms  all=[3751, 4228, 3291, 3736, 2623]  states=['COLD']
## C-new-3. 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-3: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-3 installed n=5 min=3034ms median=3821ms max=4187ms  all=[3821, 3611, 4187, 3850, 3034]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-3 speed-prof n=5 min=3332ms median=3992ms max=5537ms  all=[3332, 3992, 5537, 3905, 4220]  states=['COLD']
## C-new-4. 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-4: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-4 installed n=5 min=3571ms median=3912ms max=4059ms  all=[4059, 3571, 3621, 3912, 3953]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-4 speed-prof n=5 min=3234ms median=3366ms max=3746ms  all=[3443, 3746, 3275, 3234, 3366]  states=['COLD']
## C-base-4. 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-4: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182;  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-4 installed n=5 min=3442ms median=3812ms max=5018ms  all=[5018, 3812, 3442, 3729, 4354]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-4 speed-prof n=5 min=3392ms median=3970ms max=5566ms  all=[3392, 4337, 5566, 3970, 3850]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 20 per build and mode when every round ran)
START base-installed-all n=20 min=3307ms median=3905ms max=8239ms  all=[5450, 6996, 8239, 5926, 7953, 3443, 3307, 3613, 3938, 3872, 4034, 4665, 3465, 3737, 3427, 5018, 3812, 3442, 3729, 4354]  states=['COLD']
START new-installed-all  n=20 min=3034ms median=3880ms max=4740ms  all=[4184, 3835, 4291, 3909, 4740, 4501, 4104, 3734, 3532, 3725, 3821, 3611, 4187, 3850, 3034, 4059, 3571, 3621, 3912, 3953]  states=['COLD']
START base-sp-all        n=20 min=2623ms median=3800ms max=5566ms  all=[5289, 4435, 5209, 4062, 4102, 3574, 3596, 3731, 3522, 3572, 3751, 4228, 3291, 3736, 2623, 3392, 4337, 5566, 3970, 3850]  states=['COLD']
START new-sp-all         n=20 min=3054ms median=3784ms max=5537ms  all=[3821, 5488, 3579, 4149, 3872, 3580, 3054, 4635, 3119, 4153, 3332, 3992, 5537, 3905, 4220, 3443, 3746, 3275, 3234, 3366]  states=['COLD']
## C8-base. Lottie on the startup path: heap dump 8 s after a cold start to Начало (caches warm, nothing touched)
installed heap-base: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182;  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
HEAP base-home (50044893 B): LOTTIE heap-base-home.hprof: 33548 classes loaded; com.airbnb.lottie: 2; composition / parser / layer classes: 1 ['com.airbnb.lottie.parser.ValueParser']; first: ['com.airbnb.lottie.manager.ImageAssetManager', 'com.airbnb.lottie.parser.ValueParser']
## C8-new. Lottie on the startup path: heap dump 8 s after a cold start to Начало (caches warm, nothing touched); then Settings open (the lamp: a Lottie — the control)
installed heap-new: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
HEAP new-home (50255681 B): LOTTIE heap-new-home.hprof: 33581 classes loaded; com.airbnb.lottie: 2; composition / parser / layer classes: 1 ['com.airbnb.lottie.LottieComposition']; first: ['com.airbnb.lottie.LottieComposition', 'com.airbnb.lottie.manager.ImageAssetManager']
HEAP new-settings (53725661 B): LOTTIE heap-new-settings.hprof: 34164 classes loaded; com.airbnb.lottie: 107; composition / parser / layer classes: 33 ['com.airbnb.lottie.LottieComposition', 'com.airbnb.lottie.LottieCompositionFactory', 'com.airbnb.lottie.LottieCompositionFactory$$ExternalSyntheticLambda0', 'com.airbnb.lottie.LottieCompositionFactory$$ExternalSyntheticLambda1', 'com.airbnb.lottie.compose.LottieCompositionResultImpl', 'com.airbnb.lottie.compose.LottieCompositionResultImpl$isComplete$2', 'com.airbnb.lottie.compose.LottieCompositionSpec$RawRes', 'com.airbnb.lottie.compose.RememberLottieCompositionKt$await$2$1']; first: ['com.airbnb.lottie.LottieComposition', 'com.airbnb.lottie.LottieCompositionFactory', 'com.airbnb.lottie.LottieCompositionFactory$$ExternalSyntheticLambda0', 'com.airbnb.lottie.LottieCompositionFactory$$ExternalSyntheticLambda1', 'com.airbnb.lottie.LottieDrawable', 'com.airbnb.lottie.LottieDrawable$$ExternalSyntheticLambda1']
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33c_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33c_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 3503 мс, последен 3945 мс | Пълно показване: медиана 3938 мс, последно 4814 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 3503 мс, последен 3945 мс" text="Пълно показване: медиана 3938 мс, последно 4814 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3933', '5085', '5608', '5764', '5981', '6083', '6230', '6499', '6752', '6830', '6916', '6986', '7080', '7168', '7468', '7771', '7900', '7989', '8060', '8136', '8205', '8275', '8373', '8443', '8513', '8587', '8657', '8728', '8974', '9263', '9393', '9463', '9533', '9603', '9679', '9750', '9842', '9919', '9994', '10063', '10132', '10203', '10438', '10739', '10888', '10959', '11029', '11099', '11172', '11243', '11335', '11411', '11481', '11550', '11620', '11718', '11946', '12240', '12369', '12440', '12510', '12578', '12648', '12717', '12819', '12891', '12963', '13033', '13104', '13175', '13400', '13696', '13821', '13892', '13964', '14034', '14101', '14171', '14264', '14335', '14405', '14475', '14549', '14618', '14876', '15178', '15307', '15377', '15448', '15516', '15603', '15679', '15772', '15843', '15914', '15986', '16055', '16124', '16353', '16653', '16783', '16851', '16932', '17002', '17073', '17142', '17235', '17307', '17377', '17484', '17564', '17642', '17874', '18173', '18495', '18827']): 6778 in 62 groups
    2047  W/Codec2Client: query -- param skipped: index = #.
    1512  W/ColorUtils: expected specified color aspects (#:#:#:#)
     618  W/HWUI: Image decoding logging dropped!
     516  E/MediaCodec: Media Quality Service not found.
     516  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     516  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     116  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
     116  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
     116  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
     116  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
     116  W/HWUI: Unknown dataspace #
     116  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
     116  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      32  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      20  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      16  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zc#@c#c#
      16  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@b#add#
      14  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zc#@e#f#ca
      14  W/AMessage: failed to deliver message as target handler # is gone.
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#d#
      12  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@a#dfe#
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zc#@#fe#c
       8  W/g.chyavorec.app: Suspending all threads took: #.#ms
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zc#@f#b#f
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@dd#cd
       5  W/g.chyavorec.app: Missing inline cache for java.lang.Object u#.t(java.lang.Object)
       5  W/g.chyavorec.app: Missing inline cache for java.lang.Object z#.t(java.lang.Object)
       4  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void wf#.run()(r#-map-id-#d#e#db#f#af#e#a
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zc#@#ed#
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3933', '5085', '5608', '5764', '5981', '6083', '6230', '6499', '6752', '6830', '6916', '6986', '7080', '7168', '7468', '7771', '7900', '7989', '8060', '8136', '8205', '8275', '8373', '8443', '8513', '8587', '8657', '8728', '8974', '9263', '9393', '9463', '9533', '9603', '9679', '9750', '9842', '9919', '9994', '10063', '10132', '10203', '10438', '10739', '10888', '10959', '11029', '11099', '11172', '11243', '11335', '11411', '11481', '11550', '11620', '11718', '11946', '12240', '12369', '12440', '12510', '12578', '12648', '12717', '12819', '12891', '12963', '13033', '13104', '13175', '13400', '13696', '13821', '13892', '13964', '14034', '14101', '14171', '14264', '14335', '14405', '14475', '14549', '14618', '14876', '15178', '15307', '15377', '15448', '15516', '15603', '15679', '15772', '15843', '15914', '15986', '16055', '16124', '16353', '16653', '16783', '16851', '16932', '17002', '17073', '17142', '17235', '17307', '17377', '17484', '17564', '17642', '17874', '18173', '18495', '18827']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 457
   skipped-frames events=457 max=241 total=24917
== Davey: 955
   davey events=955 max=4259ms median=972ms
== NativeLink: 116
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33d_26

```
part w33d_26; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
app-dev.apk := app-dev-ns.apk (devDebug without FLAG_SECURE); 1.2.52: devDebug 1.2.52 7b8eaa6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001200, no FLAG_SECURE (w33-devstamp.py --nosecure))
installed 1.2.52 devDebug: devDebug 1.2.52 7b8eaa6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001200, no FLAG_SECURE (w33-devstamp.py --nosecure));  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2207 ms
## D1. On 1.2.52 devDebug: the demo reader signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
CAP dev-base/d-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.52: current (under „Палитра“) [Шевица]; selected option ['Шевица']
D1 card_issue_shown on 1.2.52: 0 (the key does not exist there)
## D2. adb install -r of the 1.2.53 devDebug, the first launch recorded
adb install -r: Success; now:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
REC an-dev-upgrade-first (emu): FRAMES: 175 recorded frames (0.00–12.28 s) → 370 frames at 30 fps
MOTION dev-upgrade-first: motion +2.47 … +2.87 s after the tap (0.40 s, 4 changed frames of 370; largest change 62.6 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 81)); picks [('25', '+2.57s'), ('mid', '+2.67s'), ('75', '+2.77s'), ('end', '+3.27s')]
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър ден, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-d
D2 card_issue_shown after the first launch of 1.2.53: 1 (expected 1: the signed-in reader is marked)
D2 Моето: still SIGNED IN; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
## D3. Data after the update: the bell, „Искам да прочета“, the palette
D3 bell Игнажден: SET (expected SET)
OWNER dev-upgraded/d-want-list (emulator screenshot): front app; text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc="Назад" text="Искам да прочета" content-desc="Изчисти списъка" 
D3 want list: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
## D4. „Моите книги“ and „Прочетени книги“ after the update (the History milestone: once, if at all — recorded)
REC an-dev-upgrade-loans (emu): FRAMES: 150 recorded frames (0.00–8.28 s) → 249 frames at 30 fps
MOTION dev-upgrade-loans: motion +1.67 … +4.50 s after the tap (2.83 s, 8 changed frames of 249; largest change 31.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 126)); picks [('25', '+2.37s'), ('mid', '+3.07s'), ('75', '+3.77s'), ('end', '+4.90s')]
REC an-dev-upgrade-history (emu): FRAMES: 160 recorded frames (0.00–9.24 s) → 278 frames at 30 fps
MOTION dev-upgrade-history: motion +1.60 … +4.77 s after the tap (3.17 s, 12 changed frames of 278; largest change 17.8 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.37s'), ('mid', '+3.17s'), ('75', '+3.97s'), ('end', '+5.17s')]
D4 History snackbar []
## D5. A third book into „Искам да прочета“: no first-book confetti
REC an-dev-upgrade-want-third (emu): FRAMES: 133 recorded frames (0.00–7.89 s) → 238 frames at 30 fps
MOTION dev-upgrade-want-third: motion +2.87 … +4.97 s after the tap (2.10 s, 10 changed frames of 238; largest change 6.6 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 24)); picks [('25', '+3.37s'), ('mid', '+3.90s'), ('75', '+4.43s'), ('end', '+5.37s')]
D5 snackbar []
## D6. Sign out (diary kept) and sign in again after the update: NO card issue expected
SIGNOUT d-so dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT d-so after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT d-so confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
REC an-login-after-upgrade (emu): FRAMES: 174 recorded frames (0.00–11.32 s) → 341 frames at 30 fps
MOTION login-after-upgrade: motion +0.13 … +2.27 s after the tap (2.13 s, 5 changed frames of 341; largest change 5.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 11)); picks [('25', '+0.63s'), ('mid', '+1.20s'), ('75', '+1.73s'), ('end', '+2.67s'), ('at0.4', '+0.53s'), ('at0.8', '+0.93s'), ('at1.2', '+1.33s'), ('at1.6', '+1.73s'), ('at2.2', '+2.33s')]
LOGIN after-upgrade: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
D6 card_issue_shown: 1
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33d_26 (API 26, 1.2.53-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33d_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1
== MISSING: 0 distinct
== SMALL: 1 distinct
   'Виж публикацията'  [1 screens: d-bell-ignazhden]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 26 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 1041 мс, последен 1041 мс | Пълно показване: медиана 1041 мс, последно 1041 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 1041 мс, последен 1041 мс" text="Пълно показване: медиана 1041 мс, последно 1041 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['6022', '7786', '9677']): 429 in 106 groups
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       9  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       8  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  E/eglCodecCommon: glUtilsParamSize: unknow param #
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
       4  W/BasicSecureTextField: 	at org.chyavorec.app.ui.screens.my.LoginScreenKt.LoginScreen$lambda$#(LoginScreen.kt:#)
contact sheets: 27 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9677']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33d_36x

```
part w33d_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
app-dev.apk := app-dev-ns.apk (devDebug without FLAG_SECURE); 1.2.52: devDebug 1.2.52 7b8eaa6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001200, no FLAG_SECURE (w33-devstamp.py --nosecure))
installed 1.2.52 devDebug: devDebug 1.2.52 7b8eaa6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001200, no FLAG_SECURE (w33-devstamp.py --nosecure));  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4764 ms
## D1. On 1.2.52 devDebug: the demo reader signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
CAP dev-base/d-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.52: current (under „Палитра“) [Шевица]; selected option ['Шевица']
D1 card_issue_shown on 1.2.52: 0 (the key does not exist there)
## D2. adb install -r of the 1.2.53 devDebug, the first launch recorded
adb install -r: Success; now:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
REC an-dev-upgrade-first (emu): FRAMES: 205 recorded frames (0.00–11.93 s) → 359 frames at 30 fps
MOTION dev-upgrade-first: motion +3.13 … +4.53 s after the tap (1.40 s, 8 changed frames of 359; largest change 91.4 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)); picks [('25', '+3.47s'), ('mid', '+3.83s'), ('75', '+4.17s'), ('end', '+4.93s')]
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър ден, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-d
D2 card_issue_shown after the first launch of 1.2.53: 1 (expected 1: the signed-in reader is marked)
D2 Моето: still SIGNED IN; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
## D3. Data after the update: the bell, „Искам да прочета“, the palette
D3 bell Игнажден: SET (expected SET)
OWNER dev-upgraded/d-want-list (emulator screenshot): front app; text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc="Назад" text="Искам да прочета" content-desc="Изчисти списъка" 
D3 want list: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
## D4. „Моите книги“ and „Прочетени книги“ after the update (the History milestone: once, if at all — recorded)
REC an-dev-upgrade-loans (emu): FRAMES: 161 recorded frames (0.00–8.23 s) → 248 frames at 30 fps
MOTION dev-upgrade-loans: motion +1.50 … +4.70 s after the tap (3.20 s, 10 changed frames of 248; largest change 30.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 125)); picks [('25', '+2.30s'), ('mid', '+3.10s'), ('75', '+3.90s'), ('end', '+5.10s')]
REC an-dev-upgrade-history (emu): FRAMES: 172 recorded frames (0.00–9.30 s) → 280 frames at 30 fps
MOTION dev-upgrade-history: motion +1.47 … +4.83 s after the tap (3.37 s, 13 changed frames of 280; largest change 16.5 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 113)); picks [('25', '+2.30s'), ('mid', '+3.13s'), ('75', '+3.97s'), ('end', '+5.23s')]
D4 History snackbar []
## D5. A third book into „Искам да прочета“: no first-book confetti
REC an-dev-upgrade-want-third (emu): FRAMES: 164 recorded frames (0.00–8.28 s) → 250 frames at 30 fps
MOTION dev-upgrade-want-third: motion +1.73 … +3.93 s after the tap (2.20 s, 12 changed frames of 250; largest change 6.6 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 35)); picks [('25', '+2.27s'), ('mid', '+2.83s'), ('75', '+3.37s'), ('end', '+4.33s')]
D5 snackbar []
## D6. Sign out (diary kept) and sign in again after the update: NO card issue expected
SIGNOUT d-so dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT d-so after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT d-so confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
REC an-login-after-upgrade (emu): FRAMES: 232 recorded frames (0.00–11.40 s) → 343 frames at 30 fps
MOTION login-after-upgrade: motion +0.23 … +5.70 s after the tap (5.47 s, 14 changed frames of 343; largest change 50.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)); picks [('25', '+1.57s'), ('mid', '+2.93s'), ('75', '+4.33s'), ('end', '+6.10s'), ('at0.4', '+0.63s'), ('at0.8', '+1.03s'), ('at1.2', '+1.43s'), ('at1.6', '+1.83s'), ('at2.2', '+2.43s')]
LOGIN after-upgrade: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
D6 card_issue_shown: 1
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33d_36x (API 36, 1.2.53-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33d_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 27 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1297 мс, последен 1297 мс | Пълно показване: медиана 1297 мс, последно 1297 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1297 мс, последен 1297 мс" text="Пълно показване: медиана 1297 мс, последно 1297 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4284', '7029', '8923']): 689 in 134 groups
      68  W/Codec2Client: query -- param skipped: index = #.
      48  W/ColorUtils: expected specified color aspects (#:#:#:#)
      22  W/HWUI: Image decoding logging dropped!
      17  E/MediaCodec: Media Quality Service not found.
      17  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      12  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       8  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
contact sheets: 28 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8923']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=37 total=37
== Davey: 6
   davey events=6 max=1386ms median=782ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33f_26

```
part w33f_26; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 2180 ms
## N0. The wave 33 screens on a phone (1.2.53, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0); each screen turned to landscape and back
## B6-crawl. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-crawl before: [checked=false selected=false bounds=[53,1133][1027,1270]]
REC an-want-first-crawl (dev): FRAMES: 17 recorded frames (0.00–4.09 s) → 125 frames at 30 fps
MOTION want-first-crawl: motion +0.67 … +3.03 s after the tap (2.37 s, 15 changed frames of 125; largest change 33.5 % of the screen; CONFETTI-LIKE (13 frames with ≥ 12 scattered cells, max 122)); picks [('25', '+1.23s'), ('mid', '+1.83s'), ('75', '+2.43s'), ('end', '+3.13s'), ('at0.3', '+0.97s'), ('at0.5', '+1.17s'), ('at0.8', '+1.47s')]
B6-crawl TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-crawl the book again: [checked=true selected=false bounds=[53,1133][1027,1270]] (expected checked=true)
B6-crawl removed: [checked=false selected=false bounds=[53,1133][1027,1270]]
REC an-want-again-crawl (dev): FRAMES: 18 recorded frames (0.00–6.21 s) → 189 frames at 30 fps
MOTION want-again-crawl: motion +0.83 … +2.20 s after the tap (1.37 s, 11 changed frames of 189; largest change 16.2 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 24)); picks [('25', '+1.17s'), ('mid', '+1.50s'), ('75', '+1.83s'), ('end', '+2.60s'), ('at0.5', '+1.33s'), ('at1.0', '+1.83s')]
B6-crawl added again: [checked=true selected=false bounds=[53,1133][1027,1270]]; snackbar []
ROT want-crawl: turned (0 → 1): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" 
ROT want-crawl: back (0): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
B6-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B1-crawl. First loads (no cache, slow network): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_language.xml ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml 
NET slow (emulator: speed gsm, delay gprs):  
REC an-leaf-home-crawl (dev): FRAMES: 59 recorded frames (0.00–9.92 s) → 302 frames at 30 fps
MOTION leaf-home-crawl: motion +1.03 … +1.60 s after the tap (0.57 s, 5 changed frames of 302; largest change 71.1 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 99)); picks [('25', '+1.17s'), ('mid', '+1.30s'), ('75', '+1.43s'), ('end', '+2.00s')]
B1-crawl Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г." text="Събития" text="Г
REC an-book-news-crawl (dev): FRAMES: 55 recorded frames (0.00–7.83 s) → 239 frames at 30 fps
MOTION book-news-crawl: motion +0.00 … +3.70 s after the tap (3.70 s, 25 changed frames of 239; largest change 28.4 % of the screen; CONFETTI-LIKE (15 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+0.90s'), ('mid', '+1.83s'), ('75', '+2.77s'), ('end', '+4.10s')]
B1-crawl Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
ROT first-news-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT first-news-crawl: back (0): front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-book-catalogue-crawl (dev): FRAMES: 44 recorded frames (0.00–7.95 s) → 242 frames at 30 fps
MOTION book-catalogue-crawl: motion +0.63 … +3.23 s after the tap (2.60 s, 18 changed frames of 242; largest change 14.6 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 69)); picks [('25', '+1.27s'), ('mid', '+1.93s'), ('75', '+2.57s'), ('end', '+3.63s')]
B1-crawl Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
ROT first-catalogue-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT first-catalogue-crawl: back (0): front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-photo-develop-gallery-crawl (dev): FRAMES: 40 recorded frames (0.00–7.87 s) → 245 frames at 30 fps
MOTION photo-develop-gallery-crawl: motion +0.70 … +3.10 s after the tap (2.40 s, 15 changed frames of 245; largest change 21.4 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+1.30s'), ('mid', '+1.90s'), ('75', '+2.50s'), ('end', '+3.50s')]
B1-crawl Галерия: content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
ROT first-gallery-crawl: turned (0 → 1): front app; content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
ROT first-gallery-crawl: back (0): front app; content-desc="Зареждане…" content-desc="Назад" text="Галерия" ; FATAL(any process)=0 of the app=0 ANR=0
NET full speed
B1-crawl catalogue loaded after 1891 ms (full speed)
B1-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B2-crawl. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-crawl (dev): FRAMES: 21 recorded frames (0.00–4.63 s) → 143 frames at 30 fps
MOTION refresh-home-crawl: motion +1.03 … +2.87 s after the tap (1.83 s, 13 changed frames of 143; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.47s'), ('mid', '+1.93s'), ('75', '+2.40s'), ('end', '+3.27s')]
B2-crawl home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
ROT refresh-home-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-home-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-catalog-crawl (dev): FRAMES: 22 recorded frames (0.00–4.40 s) → 134 frames at 30 fps
MOTION refresh-catalog-crawl: motion +0.83 … +3.33 s after the tap (2.50 s, 17 changed frames of 134; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)); picks [('25', '+1.43s'), ('mid', '+2.07s'), ('75', '+2.70s'), ('end', '+3.43s')]
B2-crawl catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
ROT refresh-catalog-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-catalog-crawl: back (0): front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-news-crawl (dev): FRAMES: 1 recorded frames (0.00–0.00 s) → 0 frames at 30 fps
MOTION refresh-news-crawl: only 0 frames
B2-crawl news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
ROT refresh-news-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-news-crawl: back (0): front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-events-crawl (dev): FRAMES: 26 recorded frames (0.00–4.82 s) → 147 frames at 30 fps
MOTION refresh-events-crawl: motion +0.73 … +3.77 s after the tap (3.03 s, 22 changed frames of 147; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+1.47s'), ('mid', '+2.23s'), ('75', '+3.00s'), ('end', '+3.87s')]
B2-crawl events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
ROT refresh-events-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-events-crawl: back (0): front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-gallery-crawl (dev): FRAMES: 32 recorded frames (0.00–5.94 s) → 180 frames at 30 fps
MOTION refresh-gallery-crawl: motion +0.73 … +4.87 s after the tap (4.13 s, 28 changed frames of 180; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.73s'), ('mid', '+2.80s'), ('75', '+3.83s'), ('end', '+4.97s')]
B2-crawl gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
ROT refresh-gallery-crawl: turned (0 → 1): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
ROT refresh-gallery-crawl: back (0): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-about-crawl (dev): FRAMES: 31 recorded frames (0.00–5.65 s) → 171 frames at 30 fps
MOTION refresh-about-crawl: motion +0.73 … +4.60 s after the tap (3.87 s, 26 changed frames of 171; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.67s'), ('mid', '+2.63s'), ('75', '+3.63s'), ('end', '+4.67s')]
B2-crawl about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
ROT refresh-about-crawl: turned (0 → 1): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." content-
ROT refresh-about-crawl: back (0): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · о; FATAL(any process)=0 of the app=0 ANR=0
B2-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B3-crawl. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-crawl (dev): FRAMES: 24 recorded frames (0.00–4.50 s) → 138 frames at 30 fps
MOTION leaf-village-crawl: motion +0.57 … +3.33 s after the tap (2.77 s, 20 changed frames of 138; largest change 40.4 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.23s'), ('mid', '+1.93s'), ('75', '+2.63s'), ('end', '+3.57s')]
B3-crawl: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
ROT village-crawl: turned (0 → 1): front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата сте
ROT village-crawl: back (0): front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габров; FATAL(any process)=0 of the app=0 ANR=0
## B4-crawl. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-crawl: the heading first seen after 15 swipes at y=2133 (of 2400)
REC an-ensemble-crawl (dev): FRAMES: 19 recorded frames (0.00–4.23 s) → 130 frames at 30 fps
MOTION ensemble-crawl: motion +0.70 … +2.93 s after the tap (2.23 s, 16 changed frames of 130; largest change 55.8 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+1.23s'), ('mid', '+1.80s'), ('75', '+2.37s'), ('end', '+3.30s')]
B4-crawl after: 233 1328 | Групи и състави | (42, 1293, 424, 1363)
ROT ensemble-crawl: turned (0 → 1): front app; content-desc="Сградата на читалището в Яворец" text="ИЗ АРХИВА" text="Фотодокументална изложба" text="Архивни фотографии и документален текст в четири
ROT ensemble-crawl: back (0): front app; content-desc="Сградата на читалището в Яворец" text="ИЗ АРХИВА" text="Фотодокументална изложба" text="Архивни фотографии; FATAL(any process)=0 of the app=0 ANR=0
## B5-crawl. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-crawl (dev): FRAMES: 32 recorded frames (0.00–5.25 s) → 160 frames at 30 fps
MOTION owl-messages-crawl: motion +0.57 … +4.10 s after the tap (3.53 s, 24 changed frames of 160; largest change 39.4 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 125)); picks [('25', '+1.43s'), ('mid', '+2.33s'), ('75', '+3.20s'), ('end', '+4.30s')]
B5-crawl Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
ROT messages-crawl: turned (0 → 1): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." con
ROT messages-crawl: back (0): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в ; FATAL(any process)=0 of the app=0 ANR=0
## B7-crawl. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-crawl (dev): FRAMES: 15 recorded frames (0.00–4.14 s) → 128 frames at 30 fps
MOTION lamp-on-crawl: motion +0.90 … +2.57 s after the tap (1.67 s, 8 changed frames of 128; largest change 99.4 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.30s'), ('mid', '+1.73s'), ('75', '+2.13s'), ('end', '+2.97s')]
B7-crawl after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
ROT lamp-crawl: turned (0 → 1): front app; text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" 
ROT lamp-crawl: back (0): front app; text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-lamp-off-crawl (dev): FRAMES: 16 recorded frames (0.00–3.71 s) → 115 frames at 30 fps
MOTION lamp-off-crawl: motion +0.77 … +2.07 s after the tap (1.30 s, 9 changed frames of 115; largest change 72.2 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 108)); picks [('25', '+1.07s'), ('mid', '+1.40s'), ('75', '+1.73s'), ('end', '+2.47s')]
B7-crawl theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B8-crawl. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-crawl (dev): FRAMES: 29 recorded frames (0.00–8.81 s) → 280 frames at 30 fps
MOTION scan-open-crawl: motion +0.57 … +6.30 s after the tap (5.73 s, 20 changed frames of 280; largest change 81.6 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+2.00s'), ('mid', '+3.43s'), ('75', '+4.83s'), ('end', '+6.70s')]
B8-crawl after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-crawl the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
ROT scan-intro-crawl: turned (0 → 1): front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръ
ROT scan-intro-crawl: back (0): front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още с; FATAL(any process)=0 of the app=0 ANR=0
REC an-scan-success-crawl (dev): FRAMES: 22 recorded frames (0.00–4.22 s) → 130 frames at 30 fps
MOTION scan-success-crawl: motion +0.00 … +2.63 s after the tap (2.63 s, 13 changed frames of 130; largest change 72.7 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 125)); picks [('25', '+0.63s'), ('mid', '+1.30s'), ('75', '+1.97s'), ('end', '+3.03s'), ('at0.4', '+0.40s'), ('at0.8', '+0.80s')]
B8-crawl after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
ROT scan-hit-crawl: turned (0 → 1): front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="201
ROT scan-hit-crawl: back (0): front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Га; FATAL(any process)=0 of the app=0 ANR=0
B8-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B9-crawl. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/29
REC an-photo-develop-donate-crawl (dev): FRAMES: 18 recorded frames (0.00–3.59 s) → 110 frames at 30 fps
MOTION photo-develop-donate-crawl: motion +0.60 … +2.50 s after the tap (1.90 s, 15 changed frames of 110; largest change 22.1 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 120)); picks [('25', '+1.07s'), ('mid', '+1.53s'), ('75', '+2.00s'), ('end', '+2.63s')]
B9-crawl donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
ROT donate-crawl: turned (0 → 1): front app; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ"
ROT donate-crawl: back (0): front app; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоар; FATAL(any process)=0 of the app=0 ANR=0
## B2-crawl. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (kontakti load messages)
REC an-refresh-kontakti-crawl (dev): FRAMES: 26 recorded frames (0.00–4.47 s) → 136 frames at 30 fps
MOTION refresh-kontakti-crawl: motion +0.70 … +3.40 s after the tap (2.70 s, 23 changed frames of 136; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+1.37s'), ('mid', '+2.03s'), ('75', '+2.70s'), ('end', '+3.50s')]
B2-crawl kontakti after the pull: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" 
ROT refresh-kontakti-crawl: turned (0 → 1): front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" 
ROT refresh-kontakti-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на чит; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-load-crawl (dev): FRAMES: 30 recorded frames (0.00–4.79 s) → 146 frames at 30 fps
MOTION refresh-load-crawl: motion +0.77 … +3.70 s after the tap (2.93 s, 24 changed frames of 146; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+1.50s'), ('mid', '+2.23s'), ('75', '+2.93s'), ('end', '+3.83s')]
B2-crawl load after the pull: front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Зак
ROT refresh-load-crawl: turned (0 → 1): front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 
ROT refresh-load-crawl: back (0): front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интере; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-messages-crawl (dev): FRAMES: 4 recorded frames (0.00–6.05 s) → 184 frames at 30 fps
MOTION refresh-messages-crawl: motion +4.90 … +4.90 s after the tap (0.00 s, 1 changed frames of 184; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+4.90s'), ('mid', '+4.90s'), ('75', '+4.90s'), ('end', '+5.10s')]
B2-crawl messages after the pull: front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc=
ROT refresh-messages-crawl: turned (0 → 1): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." con
ROT refresh-messages-crawl: back (0): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в ; FATAL(any process)=0 of the app=0 ANR=0
B2-crawl: FATAL(any process)=0 of the app=0 ANR=0
## N1. Scanner opened and closed three times
SCANNER #1 open: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи но
SCANNER #1 closed: front app
SCANNER #2 open: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи но
SCANNER #2 closed: front app
SCANNER #3 open: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи но
SCANNER #3 closed: front app
N1: FATAL(any process)=0 of the app=0 ANR=0
## B10-crawl. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 030110002027.00:martenitsa
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 12:23 EET
TZ: Fri 2026-12-18 12:23:18 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-crawl (dev): FRAMES: 56 recorded frames (0.00–10.79 s) → 328 frames at 30 fps
MOTION festive-christmas-crawl: motion +1.13 … +1.77 s after the tap (0.63 s, 5 changed frames of 328; largest change 82.2 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 117)); picks [('25', '+1.27s'), ('mid', '+1.43s'), ('75', '+1.60s'), ('end', '+2.17s'), ('at1.5', '+2.63s'), ('at2.5', '+3.63s'), ('at3.5', '+4.63s')]
B10-crawl christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-crawl (dev): FRAMES: 34 recorded frames (0.00–10.86 s) → 328 frames at 30 fps
MOTION festive-martenitsa-crawl: motion +1.13 … +1.80 s after the tap (0.67 s, 5 changed frames of 328; largest change 83.0 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+1.27s'), ('mid', '+1.43s'), ('75', '+1.63s'), ('end', '+2.20s'), ('at1.5', '+2.63s'), ('at2.5', '+3.63s'), ('at3.5', '+4.63s')]
B10-crawl martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:00 UTC
device date now: Fri Dec 18 10:24:29 UTC 2026
B10-crawl: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.53)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 11 ноември 2026 г. · Четем заедно – мъдростта на  · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=24 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.53)
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 482 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 483 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'СЪБИТИЕ' @ 449 1108 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Събития' @ 166 1709 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Галерия' @ 415 1709 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'За читалището' @ 664 1730 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1709 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 969 2018 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 11 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|
CRAWL home/1 '18–23' @ 409 1492 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1463 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 895 1794 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 1971 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Сградата на читалището в Яворец' @ 860 1971 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: 18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1314 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 900 1612 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 1940 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 1940 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 1940 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 10 targets: Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/3 'Пътят на пътя' @ 194 1909 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1909 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1909 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 10 targets: Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Място 1' @ 230 1933 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1933 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1933 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more/0 'Стани член' @ 540 818 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 970 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1122 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1274 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1544 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Коя от тези книги е написана от Нора Робъртс?" text="Град на демони" text="Мечтатели" text="Лятно щастие по време на път" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1775 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.53 (2001300)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 305 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 151 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 444 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 52 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.53)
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
## C2. Catalogue: shelf view, the alphabet scrubber (tap / drag), grouped copies and a grouped book (1.2.53)
CAP fn/c-01-list: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAT list: 764 results; controls [ Подреждане: Нови постъпления , Филтри , Филтри , Полица , Изненадай ме , Изненадай ме ,]; grouped rows:  764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 14.12.2026 , 6 екземпляра · 5 на рафта  ·  2020 · книга · за деца ,
CAP fn/c-02-shelf: targets=45 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=16 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
CAP fn/c-03-shelf-2: targets=46 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=23 | front: app | texts=51 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Нови постъпления · Нови постъпления · Филтри · Филтри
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
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.53)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 16 минути" conten
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 14.12.2026 · Отдел: за деца · Затворено · отваря в понедел
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библ
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 14.12.2026 · Отдел: краеведски · Затворено · отваря в понедел
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря в понедел · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 17 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всич
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.53)
CAP fn/e-01-list: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 2 дни" text="след 3 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=45 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=19 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-05-calendar-next: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-06-leaf: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.53)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.53)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.53 (2001300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1667|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1865|FIELD [0888000000] focused=false y=2063|FIELD [test@] focused=true y=2261|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1108|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1306|FIELD [0888000000] focused=false y=1504|FIELD [test@] focused=true y=1702|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=313|FIELD [0888000000] focused=false y=511|FIELD [test@] focused=true y=709|FIELD [] focused=false y=1595|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=397|FIELD [0888000000] focused=false y=595|FIELD [test@] focused=true y=793|FIELD [] focused=false y=1571|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=580|FIELD [с. Яворец, ул. Тестова 1] focused=false y=778|FIELD [0888000000] focused=false y=976|FIELD [test@] focused=false y=1174|FIELD [Родител Тестов] focused=true y=2060|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=19 ellipsized=0 | test@ · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението
JOIN dark: FIELD [test@] focused=false y=231|FIELD [Родител Тестов] focused=true y=1002|FIELD [] focused=false y=1780|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2168][1038,2274]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.53)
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
CAP gsearch/01-home-collapsed: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=0 | Последни новини · СЪБИТИЕ · · 15 декември 2026 г. · Коледна магия в Яворец – теа · Събития · Галерия
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 25 ноември 2026 г. · Ден на четенето 2026 – „Чете · Събития · Галерия
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
SEARCH 'кога работи библиотеката': quick answer absent; [Новини] cx=232 (21% of W) bounds=(160, 284, 304, 327)|[Новини и събития] cx=398 (36% of W) bounds=(164, 110, 632, 183)|[Новини] cx=760 (70% of W) bounds=(699, 2190, 822, 2232)|
    texts: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" text="Библиотека" text="Народен обичай" text="18–23" text="ПТ–СР" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" text="днес" text="20" text="НД" text="Игнажден" 
SEARCH 04-qa-library-source: no „Източник:“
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
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33f_26 (API 26, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33f_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 80 screens analysed, 0 dumps failed; totals MISSING=11 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=87
== MISSING: 9 distinct
   View@[1045,390][1080,516]  [2 screens: 03-qa-library, e-01-list]
   View@[1045,222][1080,348]  [2 screens: e-02-list-2, e-03-list-3]
   View@[0,2048][1001,2064]  [1 screens: tab-catalog-2]
   View@[42,231][1038,245]  [1 screens: tab-more-2]
   View@[0,608][1001,689]  [1 screens: c-09-scrub-tap-YA]
   View@[42,2031][1038,2064]  [1 screens: e-03-list-3]
   View@[42,1962][524,2274]  [1 screens: g-02-albums-scrolled]
   View@[556,1962][1038,2274]  [1 screens: g-02-albums-scrolled]
   View@[0,2243][1080,2274]  [1 screens: m-10-notifications]
== SMALL: 46 distinct
   'Всички'  [5 screens: 11-collapsed-dark, b-10-off-shelf, e-03-list-3, tab-home, tab-news-2]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   ''  [2 screens: e-03-list-3, tab-more-2]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   '2 Блага Димитрова 105 г. от ро'  [2 screens: 03-qa-library, e-01-list]
   'Фолклорен състав при читалищет'  [2 screens: 01-home-collapsed, 02-expanded-empty]
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Клубове и кръжоци'  [2 screens: 52-minor, 53-org]
   'Доброволчество'  [2 screens: 52-minor, 53-org]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
contact sheets: 74 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: няма | Студен старт · 5 | Първи кадър: медиана 1551 мс, последен 1329 мс | Пълно показване: медиана 2159 мс, последно 1780 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: няма" text="Студен старт · 5" text="Първи кадър: медиана 1551 мс, последен 1329 мс" text="Пълно показване: медиана 2159 мс, последно 1780 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['5188', '6326', '13051', '13291', '13551']): 283 in 88 groups
      62  E/ResourceType: Style contains key with bad entry: #
      12  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
      12  W/GoogleApiManager: The service for dl# is not available: r#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       7  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       7  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  W/ConnectionStatusConfig: Dynamic lookup for intent failed for action: com.google.android.gms.chimera.container.moduleinstall.ModuleInst
       6  W/GmsClient: unable to connect to service: com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.STAR
       4  W/BasicSecureTextField: 	at w#.d(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       3  W/ImageReader_JNI: Unable to acquire a buffer item, very likely client tried to acquire more than maxImages buffers
       3  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#db#b#-a#fb-#bd#-#a#-#a#acd#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bc#fa#-f#d-#c#-acec-d#d#cbfb, generation=#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at jr#.a(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at d#.a(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at eo#.invoke(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at ix#.c(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at ix#.invoke(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at pd#.f(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at go#.a(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at ap#.f(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at ix#.e(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       2  W/BasicSecureTextField: 	at ix#.f(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
contact sheets: 75 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5188', '6326', '13051', '13291', '13551']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 14
   skipped-frames events=14 max=55 total=530
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33f_36x

```
part w33f_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3874 ms
## N0. The wave 33 screens on a phone (1.2.53, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0); each screen turned to landscape and back
## B6-crawl. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-crawl before: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-first-crawl (emu): FRAMES: 132 recorded frames (0.00–8.12 s) → 245 frames at 30 fps
MOTION want-first-crawl: motion +0.87 … +5.23 s after the tap (4.37 s, 15 changed frames of 245; largest change 29.4 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+1.93s'), ('mid', '+3.03s'), ('75', '+4.13s'), ('end', '+5.63s'), ('at0.3', '+1.17s'), ('at0.5', '+1.37s'), ('at0.8', '+1.67s')]
B6-crawl TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-crawl the book again: [checked=true selected=false bounds=[53,1198][1027,1335]] (expected checked=true)
B6-crawl removed: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-again-crawl (emu): FRAMES: 127 recorded frames (0.00–7.25 s) → 219 frames at 30 fps
MOTION want-again-crawl: motion +0.80 … +2.80 s after the tap (2.00 s, 8 changed frames of 219; largest change 14.6 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 28)); picks [('25', '+1.30s'), ('mid', '+1.80s'), ('75', '+2.30s'), ('end', '+3.20s'), ('at0.5', '+1.30s'), ('at1.0', '+1.80s')]
B6-crawl added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
ROT want-crawl: turned (0 → 1): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" 
ROT want-crawl: back (0): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
B6-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B1-crawl. First loads (no cache, slow network): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml ./shared_prefs/widget_preview.xml 
NET slow (emulator: speed gsm, delay gprs):  
REC an-leaf-home-crawl (emu): FRAMES: 129 recorded frames (0.00–10.33 s) → 311 frames at 30 fps
MOTION leaf-home-crawl: motion -0.06 … +0.47 s after the tap (0.53 s, 3 changed frames of 311; largest change 0.3 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.04s'), ('mid', '+0.20s'), ('75', '+0.34s'), ('end', '+0.87s')]
B1-crawl Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йер
REC an-book-news-crawl (emu): FRAMES: 155 recorded frames (0.00–8.29 s) → 250 frames at 30 fps
MOTION book-news-crawl: motion +0.83 … +0.83 s after the tap (0.00 s, 1 changed frames of 250; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.83s'), ('mid', '+0.83s'), ('75', '+0.83s'), ('end', '+1.23s')]
B1-crawl Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Събитие" text="Библиотека" text="СЪБИТИЕ  ·  15 декември 2026 г." 
ROT first-news-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT first-news-crawl: back (0): front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-book-catalogue-crawl (emu): FRAMES: 169 recorded frames (0.00–8.26 s) → 249 frames at 30 fps
MOTION book-catalogue-crawl: motion +0.60 … +1.57 s after the tap (0.97 s, 4 changed frames of 249; largest change 37.4 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 125)); picks [('25', '+0.83s'), ('mid', '+1.07s'), ('75', '+1.30s'), ('end', '+1.97s')]
B1-crawl Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем
ROT first-catalogue-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT first-catalogue-crawl: back (0): front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-photo-develop-gallery-crawl (emu): FRAMES: 172 recorded frames (0.00–8.26 s) → 249 frames at 30 fps
MOTION photo-develop-gallery-crawl: motion +0.73 … +0.73 s after the tap (0.00 s, 1 changed frames of 249; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.73s'), ('mid', '+0.73s'), ('75', '+0.73s'), ('end', '+1.13s')]
B1-crawl Галерия: text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" 
ROT first-gallery-crawl: turned (0 → 1): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
ROT first-gallery-crawl: back (0): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" ; FATAL(any process)=0 of the app=0 ANR=0
NET full speed
B1-crawl catalogue loaded after 2907 ms (full speed)
B1-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B2-crawl. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-crawl (emu): FRAMES: 145 recorded frames (0.00–8.32 s) → 251 frames at 30 fps
MOTION refresh-home-crawl: motion +0.80 … +4.23 s after the tap (3.43 s, 14 changed frames of 251; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.63s'), ('mid', '+2.50s'), ('75', '+3.37s'), ('end', '+4.63s')]
B2-crawl home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
ROT refresh-home-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-home-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-catalog-crawl (emu): FRAMES: 135 recorded frames (0.00–7.98 s) → 241 frames at 30 fps
MOTION refresh-catalog-crawl: motion +1.20 … +1.20 s after the tap (0.00 s, 1 changed frames of 241; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 1)); picks [('25', '+1.20s'), ('mid', '+1.20s'), ('75', '+1.20s'), ('end', '+1.60s')]
B2-crawl catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
ROT refresh-catalog-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-catalog-crawl: back (0): front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-news-crawl (emu): FRAMES: 198 recorded frames (0.00–8.14 s) → 245 frames at 30 fps
MOTION refresh-news-crawl: NO CHANGE after the tap (max 0 px)
B2-crawl news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
ROT refresh-news-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-news-crawl: back (0): front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-events-crawl (emu): FRAMES: 157 recorded frames (0.00–8.34 s) → 251 frames at 30 fps
MOTION refresh-events-crawl: motion +0.73 … +3.00 s after the tap (2.27 s, 11 changed frames of 251; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+1.27s'), ('mid', '+1.83s'), ('75', '+2.43s'), ('end', '+3.40s')]
B2-crawl events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
ROT refresh-events-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-events-crawl: back (0): front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-gallery-crawl (emu): FRAMES: 115 recorded frames (0.00–8.15 s) → 246 frames at 30 fps
MOTION refresh-gallery-crawl: motion +0.77 … +4.50 s after the tap (3.73 s, 16 changed frames of 246; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+1.70s'), ('mid', '+2.63s'), ('75', '+3.53s'), ('end', '+4.90s')]
B2-crawl gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
ROT refresh-gallery-crawl: turned (0 → 1): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
ROT refresh-gallery-crawl: back (0): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-about-crawl (emu): FRAMES: 120 recorded frames (0.00–8.37 s) → 252 frames at 30 fps
MOTION refresh-about-crawl: motion +0.83 … +4.67 s after the tap (3.83 s, 16 changed frames of 252; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+1.77s'), ('mid', '+2.73s'), ('75', '+3.70s'), ('end', '+5.07s')]
B2-crawl about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
ROT refresh-about-crawl: turned (0 → 1): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." content-
ROT refresh-about-crawl: back (0): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · о; FATAL(any process)=0 of the app=0 ANR=0
B2-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B3-crawl. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-crawl (emu): FRAMES: 123 recorded frames (0.00–8.29 s) → 250 frames at 30 fps
MOTION leaf-village-crawl: motion +0.73 … +0.73 s after the tap (0.00 s, 1 changed frames of 250; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.73s'), ('mid', '+0.73s'), ('75', '+0.73s'), ('end', '+1.13s')]
B3-crawl: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
ROT village-crawl: turned (0 → 1): front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата сте
ROT village-crawl: back (0): front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габров; FATAL(any process)=0 of the app=0 ANR=0
## B4-crawl. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-crawl: the heading first seen after 15 swipes at y=2223 (of 2400)
REC an-ensemble-crawl (emu): FRAMES: 174 recorded frames (0.00–9.01 s) → 272 frames at 30 fps
MOTION ensemble-crawl: motion +1.00 … +3.73 s after the tap (2.73 s, 11 changed frames of 272; largest change 57.5 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 123)); picks [('25', '+1.67s'), ('mid', '+2.33s'), ('75', '+3.03s'), ('end', '+4.13s')]
B4-crawl after: 233 1533 | Групи и състави | (42, 1498, 425, 1568)
ROT ensemble-crawl: turned (0 → 1): front app; text="Цялата лента на времето" text="Прочети цялата страница" content-desc="Сградата на читалището в Яворец" text="ИЗ АРХИВА" text="Фотодокументална и
ROT ensemble-crawl: back (0): front app; text="Цялата лента на времето" text="Прочети цялата страница" content-desc="Сградата на читалището в Яворец" text="ИЗ АР; FATAL(any process)=0 of the app=0 ANR=0
## B5-crawl. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-crawl (emu): FRAMES: 122 recorded frames (0.00–7.27 s) → 219 frames at 30 fps
MOTION owl-messages-crawl: motion +0.80 … +0.80 s after the tap (0.00 s, 1 changed frames of 219; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.80s'), ('mid', '+0.80s'), ('75', '+0.80s'), ('end', '+1.20s')]
B5-crawl Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
ROT messages-crawl: turned (0 → 1): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." con
ROT messages-crawl: back (0): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в ; FATAL(any process)=0 of the app=0 ANR=0
## B7-crawl. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-crawl (emu): FRAMES: 97 recorded frames (0.00–6.21 s) → 187 frames at 30 fps
MOTION lamp-on-crawl: motion +0.84 … +2.80 s after the tap (1.97 s, 9 changed frames of 187; largest change 98.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+1.30s'), ('mid', '+1.80s'), ('75', '+2.30s'), ('end', '+3.20s')]
B7-crawl after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
ROT lamp-crawl: turned (0 → 1): front app; text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" 
ROT lamp-crawl: back (0): front app; text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-lamp-off-crawl (emu): FRAMES: 104 recorded frames (0.00–6.21 s) → 187 frames at 30 fps
MOTION lamp-off-crawl: motion +1.00 … +1.00 s after the tap (0.00 s, 1 changed frames of 187; largest change 85.0 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 120)); picks [('25', '+1.00s'), ('mid', '+1.00s'), ('75', '+1.00s'), ('end', '+1.40s')]
B7-crawl theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B8-crawl. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-crawl (emu): FRAMES: 151 recorded frames (0.00–9.35 s) → 282 frames at 30 fps
MOTION scan-open-crawl: motion +0.80 … +4.93 s after the tap (4.13 s, 17 changed frames of 282; largest change 49.9 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 120)); picks [('25', '+1.83s'), ('mid', '+2.83s'), ('75', '+3.87s'), ('end', '+5.33s')]
B8-crawl after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-crawl the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
ROT scan-intro-crawl: turned (0 → 1): front app; content-desc="Назад" text="Сканиране" 
ROT scan-intro-crawl: back (0): front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още с; FATAL(any process)=0 of the app=0 ANR=0
REC an-scan-success-crawl (emu): FRAMES: 95 recorded frames (0.00–7.24 s) → 218 frames at 30 fps
MOTION scan-success-crawl: motion +0.53 … +0.73 s after the tap (0.20 s, 2 changed frames of 218; largest change 20.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 98)); picks [('25', '+0.57s'), ('mid', '+0.63s'), ('75', '+0.67s'), ('end', '+1.13s'), ('at0.4', '+0.93s'), ('at0.8', '+1.33s')]
B8-crawl after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
ROT scan-hit-crawl: turned (0 → 1): front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="201
ROT scan-hit-crawl: back (0): front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Га; FATAL(any process)=0 of the app=0 ANR=0
B8-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B9-crawl. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/20
REC an-photo-develop-donate-crawl (emu): FRAMES: 174 recorded frames (0.00–8.31 s) → 251 frames at 30 fps
MOTION photo-develop-donate-crawl: motion +0.83 … +0.83 s after the tap (0.00 s, 1 changed frames of 251; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.83s'), ('mid', '+0.83s'), ('75', '+0.83s'), ('end', '+1.23s')]
B9-crawl donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
ROT donate-crawl: turned (0 → 1): front app; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ"
ROT donate-crawl: back (0): front app; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоар; FATAL(any process)=0 of the app=0 ANR=0
## B2-crawl. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (kontakti load messages)
REC an-refresh-kontakti-crawl (emu): FRAMES: 157 recorded frames (0.00–8.13 s) → 245 frames at 30 fps
MOTION refresh-kontakti-crawl: motion +0.73 … +3.07 s after the tap (2.33 s, 13 changed frames of 245; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)); picks [('25', '+1.30s'), ('mid', '+1.90s'), ('75', '+2.47s'), ('end', '+3.47s')]
B2-crawl kontakti after the pull: front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" 
ROT refresh-kontakti-crawl: turned (0 → 1): front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" 
ROT refresh-kontakti-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на чит; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-load-crawl (emu): FRAMES: 182 recorded frames (0.00–8.37 s) → 252 frames at 30 fps
MOTION refresh-load-crawl: motion +1.23 … +1.23 s after the tap (0.00 s, 1 changed frames of 252; largest change 1.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+1.23s'), ('mid', '+1.23s'), ('75', '+1.23s'), ('end', '+1.63s')]
B2-crawl load after the pull: front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Зак
ROT refresh-load-crawl: turned (0 → 1): front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 
ROT refresh-load-crawl: back (0): front app; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интере; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-messages-crawl (emu): FRAMES: 199 recorded frames (0.00–8.18 s) → 247 frames at 30 fps
MOTION refresh-messages-crawl: NO CHANGE after the tap (max 0 px)
B2-crawl messages after the pull: front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc=
ROT refresh-messages-crawl: turned (0 → 1): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." con
ROT refresh-messages-crawl: back (0): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в ; FATAL(any process)=0 of the app=0 ANR=0
B2-crawl: FATAL(any process)=0 of the app=0 ANR=0
## N1. Scanner opened and closed three times
SCANNER #1 open: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи но
SCANNER #1 closed: front app
SCANNER #2 open: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи но
SCANNER #2 closed: front app
SCANNER #3 open: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи но
SCANNER #3 closed: front app
N1: FATAL(any process)=0 of the app=0 ANR=0
## B10-crawl. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 030110002027.00:martenitsa
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 12:26 EET
TZ: Fri 2026-12-18 12:26:26 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-crawl (emu): FRAMES: 151 recorded frames (0.00–11.28 s) → 340 frames at 30 fps
MOTION festive-christmas-crawl: motion +0.04 … +0.04 s after the tap (0.00 s, 1 changed frames of 340; largest change 3.0 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 18)); picks [('25', '+0.04s'), ('mid', '+0.04s'), ('75', '+0.04s'), ('end', '+0.44s'), ('at1.5', '+1.54s'), ('at2.5', '+2.54s'), ('at3.5', '+3.54s')]
B10-crawl christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Mon Mar  1 10:00:03 EET 2027
REC an-festive-martenitsa-crawl (emu): FRAMES: 135 recorded frames (0.00–11.13 s) → 335 frames at 30 fps
MOTION festive-martenitsa-crawl: motion -0.03 … +1.00 s after the tap (1.03 s, 6 changed frames of 335; largest change 1.4 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 12)); picks [('25', '+0.20s'), ('mid', '+0.47s'), ('75', '+0.73s'), ('end', '+1.40s'), ('at1.5', '+1.47s'), ('at2.5', '+2.47s'), ('at3.5', '+3.47s')]
B10-crawl martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:00 UTC
device date now: Fri Dec 18 10:27:57 UTC 2026
B10-crawl: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.53)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | Последни новини · СЪБИТИЕ · · 15 декември 2026 г. · Коледна магия в Яворец – теа · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=26 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Стани член · Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.53)
CRAWL home page 0: 0 targets: 
CRAWL home page 1: 11 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|
CRAWL home/1 'СЪБИТИЕ' @ 449 392 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Събития' @ 166 993 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Галерия' @ 415 993 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'За читалището' @ 664 1014 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Контакти' @ 913 993 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички' @ 970 1320 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1558 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1529 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 897 1860 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 2035 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: stopped after 10 targets
CRAWL home page 2: 11 targets: Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1467 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 902 1765 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 2048 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 2048 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 2048 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 10 targets: Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/3 'Пътят на пътя' @ 194 1974 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1974 → app; back arrow yes; tabs hidden; text="Св ж" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1974 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 10 targets: Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Място 1' @ 230 2019 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 2019 → app; back arrow no; tabs visible; content-desc="Снимка 1" text="Фотодокументална изложба" text="9 снимки" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 2019 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more/1 'Познай Яворец' @ 540 1264 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Коя от тези книги е написана от Нора Робъртс?" text="Град на демони" text="Мечтатели" text="Лятно щастие по време на път" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1534 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1686 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1838 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.53 (2001300)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 370 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 150 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 440 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 49 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.53)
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
## C2. Catalogue: shelf view, the alphabet scrubber (tap / drag), grouped copies and a grouped book (1.2.53)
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
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.53)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 18 минути" conten
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 14.12.2026 · Отдел: за деца · Затворено · отваря в понедел
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библ
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 14.12.2026 · Отдел: краеведски · Затворено · отваря в понедел
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря в понедел · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 20 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всич
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.53)
CAP fn/e-01-list: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 2 дни" text="след 3 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=47 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=51 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-05-calendar-next: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-06-leaf: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.53)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.53)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=30 ellipsized=0 | Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата · Карта
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Палитра · Яворец · Яворец · Злато и жито · Левски · Зелено и сребро
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.53 (2001300) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1732|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1930|FIELD [0888000000] focused=false y=2128|FIELD [test@] focused=true y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1182|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1380|FIELD [0888000000] focused=false y=1578|FIELD [test@] focused=true y=1776|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=11 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=469|FIELD [с. Яворец, ул. Тестова 1] focused=false y=667|FIELD [0888000000] focused=false y=865|FIELD [test@] focused=true y=1063|FIELD [] focused=false y=1949|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=457|FIELD [0888000000] focused=false y=655|FIELD [test@] focused=true y=853|FIELD [] focused=false y=1631|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=11 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=452|FIELD [с. Яворец, ул. Тестова 1] focused=false y=650|FIELD [0888000000] focused=false y=848|FIELD [test@] focused=false y=1046|FIELD [Родител Тестов] focused=true y=1932|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов · Име на родител / настойник *
JOIN dark: FIELD [Родител Тестов] focused=true y=875|FIELD [] focused=false y=1653|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2041][1038,2305]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.53)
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
CAP gsearch/01-home-collapsed: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER ImmersiveModeConfirmation | texts=3 ellipsized=0 | Viewing full screen · To exit, swipe down from the · Got it
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: OTHER ImmersiveModeConfirmation | texts=3 ellipsized=0 | Viewing full screen · To exit, swipe down from the · Got it
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=0 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Снимка 1 от 9
SEARCH 'кога работи библиотеката': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: content-desc="Снимка 1 от 9" 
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
CAP gsearch/08-results-vazov-noime: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33f_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33f_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 80 screens analysed, 0 dumps failed; totals MISSING=11 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=70
== MISSING: 11 distinct
   View@[0,673][1001,752]  [1 screens: c-09-scrub-tap-YA]
   View@[42,2124][524,2337]  [1 screens: g-02-albums-scrolled]
   View@[556,2124][1038,2337]  [1 screens: g-02-albums-scrolled]
   View@[0,2308][1080,2400]  [1 screens: m-10-notifications]
   View@[84,2323][405,2400]  [1 screens: 52-minor]
   View@[426,2323][835,2400]  [1 screens: 52-minor]
   View@[84,2306][405,2400]  [1 screens: 54-minor-parent]
   View@[426,2306][835,2400]  [1 screens: 54-minor-parent]
   View@[84,2297][538,2400]  [1 screens: 62-dark-2]
   View@[559,2297][974,2400]  [1 screens: 62-dark-2]
   View@[42,2305][676,2400]  [1 screens: 63-dark-3]
== SMALL: 33 distinct
   'Всички'  [6 screens: 08-results-vazov-noime, 09-results-dark, 11-collapsed-dark, e-03-list-3, tab-home, tab-news-2]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Изгубеният изгрева, Красимир М'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Изгубеният дома, Христо Костов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Огънят на здрача, Радост Георг'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Дългият горите, Анета Симеонов'  [2 screens: c-02-shelf, c-03-shelf-2]
   'Всичко'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Заглавие'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Автор'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'ISBN'  [2 screens: c-03-shelf-2, c-09-scrub-tap-YA]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
   'Събитие'  [1 screens: tab-news-2]
contact sheets: 60 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 4164 мс, последен 3439 мс | Пълно показване: медиана 5908 мс, последно 4167 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 4164 мс, последен 3439 мс" text="Пълно показване: медиана 5908 мс, последно 4167 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4352', '5922', '11862', '12212', '12513']): 2036 in 175 groups
     564  W/Codec2Client: query -- param skipped: index = #.
     403  W/ColorUtils: expected specified color aspects (#:#:#:#)
     158  W/HWUI: Image decoding logging dropped!
     141  E/MediaCodec: Media Quality Service not found.
     141  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     141  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      30  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      28  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      24  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@e#b#
      15  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      14  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
      12  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       7  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       7  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/HWUI: Unknown dataspace #
       7  W/g.chyavorec.app: Suspending all threads took: #.#ms
       7  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#b#a
       7  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       7  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@eb#c#
       5  W/BasicSecureTextField: 	at w#.d(r#-map-id-#a#acfc#f#eef#e#eeef#fcb#c#c#a#d#b#e:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@c#b#a#
contact sheets: 61 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4352', '5922', '11862', '12212', '12513']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 128
   skipped-frames events=128 max=162 total=5876
== Davey: 425
   davey events=425 max=4589ms median=851ms
== NativeLink: 7
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33o_36x

```
part w33o_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4068 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## O0. The owner set (phone, light, Яворец), the holidays recorded for 20 s, „Дари спомен“ through the helper
## B6-light. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-light before: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-first-light (emu): FRAMES: 165 recorded frames (0.00–8.47 s) → 255 frames at 30 fps
MOTION want-first-light: motion +1.73 … +5.67 s after the tap (3.93 s, 13 changed frames of 255; largest change 21.8 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 118)); picks [('25', '+2.70s'), ('mid', '+3.70s'), ('75', '+4.67s'), ('end', '+6.07s'), ('at0.5', '+2.23s'), ('at1.0', '+2.73s'), ('at1.5', '+3.23s'), ('at2.0', '+3.73s'), ('at2.5', '+4.23s')]
OWNER phone-light/08-want-first-confetti.jpg ← want-first-light-at1.5
B6-light TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-light the book again: [checked=true selected=false bounds=[53,1198][1027,1335]] (expected checked=true)
B6-light removed: [checked=false selected=false bounds=[53,1198][1027,1335]]
REC an-want-again-light (emu): FRAMES: 146 recorded frames (0.00–7.32 s) → 221 frames at 30 fps
MOTION want-again-light: motion +1.70 … +3.30 s after the tap (1.60 s, 8 changed frames of 221; largest change 12.5 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 34)); picks [('25', '+2.10s'), ('mid', '+2.50s'), ('75', '+2.90s'), ('end', '+3.70s'), ('at0.5', '+2.20s'), ('at1.0', '+2.70s')]
OWNER phone-light/09-want-shelf.jpg ← want-again-light-mid
B6-light added again: [checked=true selected=false bounds=[53,1198][1027,1335]]; snackbar []
B6-light: FATAL(any process)=0 of the app=0 ANR=0
## B1-light. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml ./shared_prefs/widget_preview.xml 
NET the app's connections DROPPED (uid 10216): 1 rule(s)
REC an-leaf-home-light (emu): FRAMES: 226 recorded frames (0.00–14.22 s) → 428 frames at 30 fps
MOTION leaf-home-light: motion +2.67 … +4.17 s after the tap (1.50 s, 6 changed frames of 428; largest change 83.5 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)); picks [('25', '+3.03s'), ('mid', '+3.40s'), ('75', '+3.77s'), ('end', '+4.57s'), ('at5', '+7.67s'), ('at6', '+8.67s'), ('at7', '+9.67s'), ('at8', '+10.67s'), ('at9', '+11.67s')]
OWNER phone-light/04-leaf-home.jpg ← leaf-home-light-at7
B1-light Начало, cold start without cache: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г." text="Няма връзка" tex
REC an-book-news-light (emu): FRAMES: 142 recorded frames (0.00–8.34 s) → 252 frames at 30 fps
MOTION book-news-light: motion +1.47 … +7.90 s after the tap (6.43 s, 26 changed frames of 252; largest change 24.3 % of the screen; CONFETTI-LIKE (18 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+3.07s'), ('mid', '+4.67s'), ('75', '+6.27s'), ('end', '+8.07s')]
OWNER phone-light/03-book-news.jpg ← book-news-light-mid
B1-light Новини: caption []; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Няма връзка" text="Провери интернет връзката си и опитай отново." text="Опитай отново" 
REC an-book-catalogue-light (emu): FRAMES: 146 recorded frames (0.00–8.26 s) → 249 frames at 30 fps
MOTION book-catalogue-light: motion +1.47 … +7.97 s after the tap (6.50 s, 28 changed frames of 249; largest change 25.6 % of the screen; CONFETTI-LIKE (19 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+3.07s'), ('mid', '+4.70s'), ('75', '+6.33s'), ('end', '+7.97s')]
OWNER phone-light/02-book-catalogue.jpg ← book-catalogue-light-mid
B1-light Каталог: caption []; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" content-desc="Зареждане…" 
REC an-photo-develop-gallery-light (emu): FRAMES: 133 recorded frames (0.00–8.31 s) → 250 frames at 30 fps
MOTION photo-develop-gallery-light: motion +1.40 … +7.90 s after the tap (6.50 s, 24 changed frames of 250; largest change 22.4 % of the screen; CONFETTI-LIKE (18 frames with ≥ 12 scattered cells, max 113)); picks [('25', '+3.00s'), ('mid', '+4.63s'), ('75', '+6.27s'), ('end', '+8.00s')]
OWNER phone-light/14-photo-develop-gallery.jpg ← photo-develop-gallery-light-mid
B1-light Галерия: content-desc="Зареждане…" content-desc="Назад" text="Галерия" 
NET the app's connections allowed again: 0 rule(s) left
B1-light catalogue loaded after 2828 ms (full speed)
B1-light: FATAL(any process)=0 of the app=0 ANR=0
## B2-light. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-light (emu): FRAMES: 172 recorded frames (0.00–8.48 s) → 256 frames at 30 fps
MOTION refresh-home-light: motion +1.40 … +5.07 s after the tap (3.67 s, 18 changed frames of 256; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.30s'), ('mid', '+3.23s'), ('75', '+4.13s'), ('end', '+5.47s')]
OWNER phone-light/01-refresh-home.jpg ← refresh-home-light-mid
B2-light home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-refresh-catalog-light (emu): FRAMES: 168 recorded frames (0.00–8.48 s) → 256 frames at 30 fps
MOTION refresh-catalog-light: motion +1.63 … +4.63 s after the tap (3.00 s, 12 changed frames of 256; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+2.37s'), ('mid', '+3.13s'), ('75', '+3.87s'), ('end', '+5.03s')]
B2-light catalog after the pull: front app; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" 
REC an-refresh-news-light (emu): FRAMES: 199 recorded frames (0.00–8.14 s) → 246 frames at 30 fps
MOTION refresh-news-light: NO CHANGE after the tap (max 2 px)
B2-light news after the pull: front app; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" 
REC an-refresh-events-light (emu): FRAMES: 177 recorded frames (0.00–8.48 s) → 256 frames at 30 fps
MOTION refresh-events-light: motion +1.40 … +5.33 s after the tap (3.93 s, 20 changed frames of 256; largest change 0.5 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 8)); picks [('25', '+2.37s'), ('mid', '+3.33s'), ('75', '+4.33s'), ('end', '+5.73s')]
B2-light events after the pull: front app; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" 
REC an-refresh-gallery-light (emu): FRAMES: 137 recorded frames (0.00–8.01 s) → 241 frames at 30 fps
MOTION refresh-gallery-light: motion +0.43 … +6.80 s after the tap (6.37 s, 23 changed frames of 241; largest change 1.3 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 74)); picks [('25', '+2.00s'), ('mid', '+3.60s'), ('75', '+5.20s'), ('end', '+7.20s')]
B2-light gallery after the pull: front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
REC an-refresh-about-light (emu): FRAMES: 155 recorded frames (0.00–8.27 s) → 249 frames at 30 fps
MOTION refresh-about-light: motion +1.10 … +6.13 s after the tap (5.03 s, 21 changed frames of 249; largest change 0.9 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.33s'), ('mid', '+3.60s'), ('75', '+4.87s'), ('end', '+6.53s')]
B2-light about after the pull: front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно чита
B2-light: FATAL(any process)=0 of the app=0 ANR=0
## B3-light. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-light (emu): FRAMES: 169 recorded frames (0.00–8.28 s) → 250 frames at 30 fps
MOTION leaf-village-light: motion +1.33 … +4.37 s after the tap (3.03 s, 16 changed frames of 250; largest change 28.6 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 105)); picks [('25', '+2.07s'), ('mid', '+2.83s'), ('75', '+3.60s'), ('end', '+4.77s')]
OWNER phone-light/05-leaf-village.jpg ← leaf-village-light-end
B3-light: front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата стена, край реките Лопушница и Лъкавец, с богата история, уникална етнография и съхранена при
## B4-light. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-light: the heading first seen after 15 swipes at y=2160 (of 2400)
REC an-ensemble-light (emu): FRAMES: 201 recorded frames (0.00–9.21 s) → 277 frames at 30 fps
MOTION ensemble-light: motion +1.60 … +3.90 s after the tap (2.30 s, 12 changed frames of 277; largest change 55.6 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 121)); picks [('25', '+2.17s'), ('mid', '+2.73s'), ('75', '+3.30s'), ('end', '+4.30s')]
OWNER phone-light/06-ensemble.jpg ← ensemble-light-end
B4-light after: 233 1514 | Групи и състави | (42, 1479, 425, 1549)
## B5-light. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-light (emu): FRAMES: 150 recorded frames (0.00–7.19 s) → 217 frames at 30 fps
MOTION owl-messages-light: motion +1.33 … +3.80 s after the tap (2.47 s, 12 changed frames of 217; largest change 12.9 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 108)); picks [('25', '+1.93s'), ('mid', '+2.53s'), ('75', '+3.17s'), ('end', '+4.20s')]
OWNER phone-light/07-owl-messages.jpg ← owl-messages-light-end
B5-light Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B7-light. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-light (emu): FRAMES: 118 recorded frames (0.00–6.19 s) → 187 frames at 30 fps
MOTION lamp-on-light: motion +1.53 … +5.13 s after the tap (3.60 s, 14 changed frames of 187; largest change 91.6 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 126)); picks [('25', '+2.43s'), ('mid', '+3.33s'), ('75', '+4.23s'), ('end', '+5.53s')]
OWNER phone-light/10-lamp-on.jpg ← lamp-on-light-mid
B7-light after =Тъмна|=Dark: text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-off-light (emu): FRAMES: 121 recorded frames (0.00–6.23 s) → 188 frames at 30 fps
MOTION lamp-off-light: motion +1.60 … +1.60 s after the tap (0.00 s, 1 changed frames of 188; largest change 84.8 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 120)); picks [('25', '+1.60s'), ('mid', '+1.60s'), ('75', '+1.60s'), ('end', '+2.00s')]
OWNER phone-light/10b-lamp-off.jpg ← lamp-off-light-mid
B7-light theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-light: FATAL(any process)=0 of the app=0 ANR=0
## B8-light. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-light (emu): FRAMES: 173 recorded frames (0.00–9.40 s) → 283 frames at 30 fps
MOTION scan-open-light: motion +1.37 … +8.90 s after the tap (7.53 s, 31 changed frames of 283; largest change 50.8 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 120)); picks [('25', '+3.23s'), ('mid', '+5.13s'), ('75', '+7.00s'), ('end', '+9.10s')]
OWNER phone-light/11-scan-beam.jpg ← scan-open-light-mid
B8-light after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-light the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
REC an-scan-success-light (emu): FRAMES: 124 recorded frames (0.00–7.34 s) → 222 frames at 30 fps
MOTION scan-success-light: motion +0.10 … +1.60 s after the tap (1.50 s, 4 changed frames of 222; largest change 20.5 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 91)); picks [('25', '+0.47s'), ('mid', '+0.83s'), ('75', '+1.20s'), ('end', '+2.00s'), ('at0.4', '+0.50s'), ('at0.8', '+0.90s')]
OWNER phone-light/12-scan-success.jpg ← scan-success-light-end
B8-light after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
B8-light: FATAL(any process)=0 of the app=0 ANR=0
## B9-light. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/19
REC an-photo-develop-donate-light (emu): FRAMES: 205 recorded frames (0.00–9.32 s) → 281 frames at 30 fps
MOTION photo-develop-donate-light: motion +1.83 … +4.17 s after the tap (2.33 s, 12 changed frames of 281; largest change 23.6 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 113)); picks [('25', '+2.40s'), ('mid', '+3.00s'), ('75', '+3.57s'), ('end', '+4.57s')]
OWNER phone-light/15-photo-develop-donate.jpg ← photo-develop-donate-light-end
B9-light donate: front app; photo SHOWN; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" content-desc="Снимка 1" content-desc="Премахни сн
offline: airplane=1
B9-light consent [CHECKSTATE 'Съгласен': checked=true (node itself/ancestor, clickable=true)]; „Изпрати“ @ 580 2116 enabled enabled="true"
REC an-envelope-donate-light (emu): FRAMES: 202 recorded frames (0.00–11.99 s) → 361 frames at 30 fps
MOTION envelope-donate-light: motion +1.77 … +1.90 s after the tap (0.13 s, 2 changed frames of 361; largest change 1.2 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+1.80s'), ('mid', '+1.83s'), ('75', '+1.83s'), ('end', '+2.30s')]
OWNER phone-light/13-envelope-donate.jpg ← envelope-donate-light-mid
B9-light after „Изпрати“: the window in front 3 s after the tap [com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher] (closed with Back); now front app; „Писмото е готово“ SHOWN; text="ЗА СНИМКИТЕ" text="Кой е на снимката" text="Кога (приблизително)" text="Къде" text="ВРЪЗКА С ТЕБ" text="Твоето име и телефон (по желание)" text="Съгласен/съгласна съм читалището да покаже снимки
B9-light: FATAL(any process)=0 of the app=0 ANR=0
## B10-light. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 010110002027.00:new-year 030110002027.00:martenitsa 050210002027.00:easter 052410002027.00:may24
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 13:58 EET
TZ: Fri 2026-12-18 13:58:11 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-light (emu): FRAMES: 326 recorded frames (0.00–20.17 s) → 606 frames at 30 fps
MOTION festive-christmas-light: motion +0.00 … +1.33 s after the tap (1.33 s, 7 changed frames of 606; largest change 6.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+0.33s'), ('mid', '+0.63s'), ('75', '+0.97s'), ('end', '+1.73s'), ('at4', '+4.00s'), ('at5', '+5.00s'), ('at6', '+6.00s'), ('at7', '+7.00s'), ('at8', '+8.00s'), ('at9', '+9.00s'), ('at10', '+10.00s'), ('at11', '+11.00s'), ('at12', '+12.00s'), ('at13', '+13.00s')]
OWNER phone-light/16-festive-christmas.jpg ← festive-christmas-light-at9
B10-light christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Fri Jan  1 10:00:02 EET 2027
REC an-festive-new-year-light (emu): FRAMES: 326 recorded frames (0.00–20.36 s) → 612 frames at 30 fps
MOTION festive-new-year-light: motion +0.37 … +4.73 s after the tap (4.37 s, 17 changed frames of 612; largest change 83.4 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.43s'), ('mid', '+2.53s'), ('75', '+3.63s'), ('end', '+5.13s'), ('at4', '+4.37s'), ('at5', '+5.37s'), ('at6', '+6.37s'), ('at7', '+7.37s'), ('at8', '+8.37s'), ('at9', '+9.37s'), ('at10', '+10.37s'), ('at11', '+11.37s'), ('at12', '+12.37s'), ('at13', '+13.37s')]
OWNER phone-light/16-festive-new-year.jpg ← festive-new-year-light-at9
B10-light new-year (2027-01-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Нова година!" text="Сурва, сурва година, весела година! Здраве и много хубави книги." text="Имен ден: Васил, Василка, Веселин, Весела и Веселина" text="Всички имена (12)" c
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-light (emu): FRAMES: 310 recorded frames (0.00–20.14 s) → 605 frames at 30 fps
MOTION festive-martenitsa-light: motion +0.07 … +3.67 s after the tap (3.60 s, 18 changed frames of 605; largest change 87.9 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+0.97s'), ('mid', '+1.87s'), ('75', '+2.77s'), ('end', '+4.07s'), ('at4', '+4.07s'), ('at5', '+5.07s'), ('at6', '+6.07s'), ('at7', '+7.07s'), ('at8', '+8.07s'), ('at9', '+9.07s'), ('at10', '+10.07s'), ('at11', '+11.07s'), ('at12', '+12.07s'), ('at13', '+13.07s')]
OWNER phone-light/16-festive-martenitsa.jpg ← festive-martenitsa-light-at9
B10-light martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Sun May  2 10:00:02 EEST 2027
REC an-festive-easter-light (emu): FRAMES: 311 recorded frames (0.00–20.01 s) → 602 frames at 30 fps
MOTION festive-easter-light: motion +0.33 … +1.13 s after the tap (0.80 s, 6 changed frames of 602; largest change 6.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+0.53s'), ('mid', '+0.73s'), ('75', '+0.93s'), ('end', '+1.53s'), ('at4', '+4.33s'), ('at5', '+5.33s'), ('at6', '+6.33s'), ('at7', '+7.33s'), ('at8', '+8.33s'), ('at9', '+9.33s'), ('at10', '+10.33s'), ('at11', '+11.33s'), ('at12', '+12.33s'), ('at13', '+13.33s')]
OWNER phone-light/16-festive-easter.jpg ← festive-easter-light-at9
B10-light easter (2027-05-02 10:00 EEST): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Христос воскресе!" text="Воистина воскресе! Честит Великден на всички!" text="Имен ден: Борис, Борислав, Борислава, Боряна, Велико, Велика, Величко, Величка и Велин" text="Всички и
device date now: Mon May 24 10:00:02 EEST 2027
REC an-festive-may24-light (emu): FRAMES: 325 recorded frames (0.00–20.20 s) → 607 frames at 30 fps
MOTION festive-may24-light: motion +0.07 … +4.37 s after the tap (4.30 s, 20 changed frames of 607; largest change 83.3 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.13s'), ('mid', '+2.20s'), ('75', '+3.27s'), ('end', '+4.77s'), ('at4', '+4.07s'), ('at5', '+5.07s'), ('at6', '+6.07s'), ('at7', '+7.07s'), ('at8', '+8.07s'), ('at9', '+9.07s'), ('at10', '+10.07s'), ('at11', '+11.07s'), ('at12', '+12.07s'), ('at13', '+13.07s')]
OWNER phone-light/16-festive-may24.jpg ← festive-may24-light-at9
B10-light may24 (2027-05-24 10:00 EEST): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="24 май – Ден на светите Кирил и Методий" text="Ден на българската азбука, просвета и култура и на славянската книжовност. Честит празник!" text="Към книгите" content-desc="Изпрати 
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-05-24 07:00 UTC
device date now: Fri Dec 18 12:02:25 UTC 2026
B10-light: FATAL(any process)=0 of the app=0 ANR=0
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG nightdark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## B2-nightdark. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home)
REC an-refresh-home-nightdark (emu): FRAMES: 171 recorded frames (0.00–8.15 s) → 246 frames at 30 fps
MOTION refresh-home-nightdark: motion +0.43 … +4.70 s after the tap (4.27 s, 17 changed frames of 246; largest change 0.4 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+1.47s'), ('mid', '+2.53s'), ('75', '+3.63s'), ('end', '+5.10s')]
OWNER phone-night-dark/01-refresh-home.jpg ← refresh-home-nightdark-mid
B2-nightdark home after the pull: front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
B2-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B7-nightdark. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-off-nightdark (emu): FRAMES: 124 recorded frames (0.00–6.20 s) → 187 frames at 30 fps
MOTION lamp-off-nightdark: motion +1.50 … +4.60 s after the tap (3.10 s, 13 changed frames of 187; largest change 82.3 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+2.27s'), ('mid', '+3.03s'), ('75', '+3.80s'), ('end', '+5.00s')]
OWNER phone-night-dark/10b-lamp-off.jpg ← lamp-off-nightdark-mid
B7-nightdark after =Светла|=Light: text="ИЗГЛЕД" text="Тема" text="Светла" text="Размер на текста" text="Стандартен" text="Палитра" 
REC an-lamp-on-nightdark (emu): FRAMES: 121 recorded frames (0.00–6.24 s) → 188 frames at 30 fps
MOTION lamp-on-nightdark: motion +1.50 … +4.73 s after the tap (3.23 s, 16 changed frames of 188; largest change 99.1 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+2.30s'), ('mid', '+3.10s'), ('75', '+3.90s'), ('end', '+5.13s')]
OWNER phone-night-dark/10-lamp-on.jpg ← lamp-on-nightdark-mid
B7-nightdark theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B4-nightdark. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-nightdark: the heading first seen after 15 swipes at y=2253 (of 2400)
REC an-ensemble-nightdark (emu): FRAMES: 197 recorded frames (0.00–9.33 s) → 281 frames at 30 fps
MOTION ensemble-nightdark: motion +1.50 … +4.23 s after the tap (2.73 s, 13 changed frames of 281; largest change 53.2 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 117)); picks [('25', '+2.17s'), ('mid', '+2.83s'), ('75', '+3.53s'), ('end', '+4.63s')]
OWNER phone-night-dark/06-ensemble.jpg ← ensemble-nightdark-end
B4-nightdark after: 233 1460 | Групи и състави | (42, 1425, 425, 1495)
## B5-nightdark. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-nightdark (emu): FRAMES: 151 recorded frames (0.00–7.25 s) → 219 frames at 30 fps
MOTION owl-messages-nightdark: motion +1.30 … +4.17 s after the tap (2.87 s, 13 changed frames of 219; largest change 48.0 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+2.00s'), ('mid', '+2.73s'), ('75', '+3.43s'), ('end', '+4.57s')]
OWNER phone-night-dark/07-owl-messages.jpg ← owl-messages-nightdark-end
B5-nightdark Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
## B10-nightdark. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas 030110002027.00:martenitsa
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 14:08 EET
TZ: Fri 2026-12-18 14:08:25 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-nightdark (emu): FRAMES: 312 recorded frames (0.00–20.13 s) → 605 frames at 30 fps
MOTION festive-christmas-nightdark: motion +0.44 … +3.54 s after the tap (3.10 s, 12 changed frames of 605; largest change 33.4 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 55)); picks [('25', '+1.20s'), ('mid', '+1.97s'), ('75', '+2.74s'), ('end', '+3.94s'), ('at4', '+4.44s'), ('at5', '+5.44s'), ('at6', '+6.44s'), ('at7', '+7.44s'), ('at8', '+8.44s'), ('at9', '+9.44s'), ('at10', '+10.44s'), ('at11', '+11.44s'), ('at12', '+12.44s'), ('at13', '+13.44s')]
OWNER phone-night-dark/16-festive-christmas.jpg ← festive-christmas-nightdark-at9
B10-nightdark christmas (2026-12-25 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честито Рождество Христово!" text="Весела Коледа на всички от читалището!" text="Имен ден: Христо, Христина, Емил, Младен, Радослав и Радослава" text="Всички имена (16)" content-de
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-festive-martenitsa-nightdark (emu): FRAMES: 302 recorded frames (0.00–19.92 s) → 599 frames at 30 fps
MOTION festive-martenitsa-nightdark: motion +0.13 … +3.00 s after the tap (2.87 s, 12 changed frames of 599; largest change 30.6 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 55)); picks [('25', '+0.83s'), ('mid', '+1.53s'), ('75', '+2.27s'), ('end', '+3.40s'), ('at4', '+4.13s'), ('at5', '+5.13s'), ('at6', '+6.13s'), ('at7', '+7.13s'), ('at8', '+8.13s'), ('at9', '+9.13s'), ('at10', '+10.13s'), ('at11', '+11.13s'), ('at12', '+12.13s'), ('at13', '+13.13s')]
OWNER phone-night-dark/16-festive-martenitsa.jpg ← festive-martenitsa-nightdark-at9
B10-nightdark martenitsa (2027-03-01 10:00 EET): text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-03-01 08:00 UTC
device date now: Fri Dec 18 12:10:10 UTC 2026
B10-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33o_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33o_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 155 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 14 | Първи кадър: медиана 2650 мс, последен 1025 мс | Пълно показване: медиана 3296 мс, последно 1721 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 14" text="Първи кадър: медиана 2650 мс, последен 1025 мс" text="Пълно показване: медиана 3296 мс, последно 1721 мс" text="Няма записани грешки." content-desc="Назад
APP W/E lines (pids ['4279', '5763', '6293', '6935', '10250', '10628', '11045', '11293', '11567', '11846', '12283', '13854', '14046', '14291']): 1789 in 58 groups
     548  W/Codec2Client: query -- param skipped: index = #.
     381  W/ColorUtils: expected specified color aspects (#:#:#:#)
     160  W/HWUI: Image decoding logging dropped!
     137  E/MediaCodec: Media Quality Service not found.
     137  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     137  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      42  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      23  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      23  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      21  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      21  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      21  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      21  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      21  W/HWUI: Unknown dataspace #
      21  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       4  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#d#e
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@ea#a#
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object z#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#c#c#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#
       2  W/g.chyavorec.app: Missing inline cache for void j#.u()
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#cc#
       2  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#cf#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#cfe#-#-#-#eb-#d#bd#f, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#cd#f#
contact sheets: 156 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4279', '5763', '6293', '6935', '10250', '10628', '11045', '11293', '11567', '11846', '12283', '13854', '14046', '14291']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 82
   skipped-frames events=82 max=84 total=3743
== Davey: 279
   davey events=279 max=2324ms median=891ms
== NativeLink: 21
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33r_26

```
part w33r_26; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
app-dev.apk := app-dev-ns.apk (devDebug without FLAG_SECURE — run 1: the emulator recorder drew the secure screens black)
installed: devDebug 1.2.53 531f9d4 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, no FLAG_SECURE (w33-devstamp.py --nosecure));  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1601 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## R1-light. The first sign-in of this install: the library card is issued (Lottie) — expected YES
R1-light card_issue_shown before: 0
REC an-login-first-light (emu): FRAMES: 234 recorded frames (0.00–11.45 s) → 345 frames at 30 fps
MOTION login-first-light: motion +0.13 … +6.77 s after the tap (6.63 s, 28 changed frames of 345; largest change 36.6 % of the screen; CONFETTI-LIKE (16 frames with ≥ 12 scattered cells, max 120)); picks [('25', '+1.77s'), ('mid', '+3.43s'), ('75', '+5.10s'), ('end', '+7.17s'), ('at0.4', '+0.53s'), ('at0.8', '+0.93s'), ('at1.2', '+1.33s'), ('at1.6', '+1.73s'), ('at2.2', '+2.33s')]
LOGIN first-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
R1-light card_issue_shown after: 1 (expected 1)
## R2-light. Начало: the due card with the hourglass (demo: one loan in 2 days, one overdue)
REC an-due-home-light (emu): FRAMES: 192 recorded frames (0.00–10.14 s) → 306 frames at 30 fps
MOTION due-home-light: motion +2.07 … +9.83 s after the tap (7.77 s, 36 changed frames of 306; largest change 86.6 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+4.00s'), ('mid', '+5.93s'), ('75', '+7.87s'), ('end', '+9.87s'), ('at1.5', '+3.57s'), ('at2.5', '+4.57s'), ('at3.5', '+5.57s')]
R2-light Начало: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър ден, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)
## R3-light. „Моите книги“: the hourglass beside the days of the loan due in 2 days and of the overdue one
REC an-loans-light (emu): FRAMES: 177 recorded frames (0.00–8.20 s) → 247 frames at 30 fps
MOTION loans-light: motion +0.43 … +4.10 s after the tap (3.67 s, 18 changed frames of 247; largest change 44.3 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+1.33s'), ('mid', '+2.23s'), ('75', '+3.17s'), ('end', '+4.50s'), ('at0.6', '+1.03s'), ('at1.2', '+1.63s')]
R3-light loans: text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Срокът изтече на 15.12.2026" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
REC an-refresh-loans-light (emu): FRAMES: 176 recorded frames (0.00–8.03 s) → 242 frames at 30 fps
MOTION refresh-loans-light: motion +0.43 … +0.47 s after the tap (0.03 s, 2 changed frames of 242; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+0.43s'), ('mid', '+0.43s'), ('75', '+0.43s'), ('end', '+0.87s')]
## R4-light. „Прочетени книги“: the milestone confetti once (demo: ~29 books → 25), the snackbar; opened again — none
REC an-history-light (emu): FRAMES: 208 recorded frames (0.00–9.19 s) → 277 frames at 30 fps
MOTION history-light: motion +1.47 … +4.23 s after the tap (2.77 s, 16 changed frames of 277; largest change 44.9 % of the screen; CONFETTI-LIKE (15 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+2.13s'), ('mid', '+2.83s'), ('75', '+3.53s'), ('end', '+4.63s'), ('at0.8', '+2.27s'), ('at1.2', '+2.67s'), ('at1.6', '+3.07s'), ('at2.0', '+3.47s')]
R4-light snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" 
REC an-history-again-light (emu): FRAMES: 189 recorded frames (0.00–8.17 s) → 246 frames at 30 fps
MOTION history-again-light: motion +1.47 … +2.60 s after the tap (1.13 s, 8 changed frames of 246; largest change 44.9 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+1.73s'), ('mid', '+2.03s'), ('75', '+2.30s'), ('end', '+3.00s')]
R4-light again: snackbar [] (expected none)
## R5-light. „Моята читателска година“: the confetti on the last slide (once a year)
YEAR light: after 7 steps the slide on the screen: archetype (content-desc="|content-desc="|content-desc="|)
REC an-year-finale-light (emu): FRAMES: 132 recorded frames (0.00–8.24 s) → 248 frames at 30 fps
MOTION year-finale-light: motion +2.60 … +5.30 s after the tap (2.70 s, 13 changed frames of 248; largest change 65.6 % of the screen; CONFETTI-LIKE (12 frames with ≥ 12 scattered cells, max 94)); picks [('25', '+3.27s'), ('mid', '+3.93s'), ('75', '+4.60s'), ('end', '+5.70s'), ('at0.5', '+3.10s'), ('at0.9', '+3.50s'), ('at1.3', '+3.90s')]
YEAR light after the tap: OUTRO on the screen yes 540 1158
## R6-light. Sign out (diary kept) and sign in again: the card must NOT be issued again
SIGNOUT so-light dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT so-light after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT so-light confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
R6-light card_issue_shown: 1
REC an-login-again-light (emu): FRAMES: 233 recorded frames (0.01–11.06 s) → 333 frames at 30 fps
MOTION login-again-light: motion +0.04 … +5.71 s after the tap (5.67 s, 19 changed frames of 333; largest change 51.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)); picks [('25', '+1.44s'), ('mid', '+2.84s'), ('75', '+4.27s'), ('end', '+6.11s'), ('at0.4', '+0.44s'), ('at0.8', '+0.84s'), ('at1.2', '+1.24s'), ('at1.6', '+1.64s'), ('at2.2', '+2.24s')]
LOGIN again-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
## R7-light. Съобщения (demo: two personal messages)
REC an-messages-reader-light (emu): FRAMES: 163 recorded frames (0.00–7.16 s) → 216 frames at 30 fps
MOTION messages-reader-light: motion +1.57 … +3.23 s after the tap (1.67 s, 10 changed frames of 216; largest change 45.4 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+1.97s'), ('mid', '+2.40s'), ('75', '+2.80s'), ('end', '+3.63s')]
R7-light: text="18 декември 2026 г., 11:01" text="Ново" text="Запазената книга пристигна" text="Демо: книгата, която запазихте, ви чака на гишето до петък." text="Лично" text="13 декември 2026 г., 13:01" text="
R-light: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33r_26 (API 26, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33r_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 37 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 582 мс, последен 582 мс | Пълно показване: медиана 582 мс, последно 582 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 582 мс, последен 582 мс" text="Пълно показване: медиана 582 мс, последно 582 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5513', '6565', '7242', '8693']): 374 in 88 groups
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       9  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  E/eglCodecCommon: glUtilsParamSize: unknow param #
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       4  E/ResourceType: Style contains key with bad entry: #
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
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
       4  W/BasicSecureTextField: 	at org.chyavorec.app.ui.screens.my.LoginScreenKt.LoginScreen$lambda$#(LoginScreen.kt:#)
       4  W/BasicSecureTextField: 	at org.chyavorec.app.ui.screens.my.LoginScreenKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.ScaffoldLayout_FMILGgc$lambda$#$#$#(Scaffold.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.$r#$lambda$W#WuQGinItyPJBLx#IDCRjLF_tI(Unknown Source:#)
       4  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.Expect_jvmKt.invokeComposable(Expect.jvmAndAndroid.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.runtime.GapComposer.doCompose-aFTiNEg(GapComposer.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.runtime.GapComposer.composeContent--ZbOJvo$androidx_compose_runtime_runtime(GapComposer.k
contact sheets: 38 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8693']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=31 total=31
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'SIGNAL': 1} → crashes.txt
```

## w33r_36x

```
part w33r_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
app-dev.apk := app-dev-ns.apk (devDebug without FLAG_SECURE — run 1: the emulator recorder drew the secure screens black)
installed: devDebug 1.2.53 531f9d4 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, no FLAG_SECURE (w33-devstamp.py --nosecure));  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 8585 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## R1-light. The first sign-in of this install: the library card is issued (Lottie) — expected YES
R1-light card_issue_shown before: 0
REC an-login-first-light (emu): FRAMES: 166 recorded frames (0.00–11.35 s) → 342 frames at 30 fps
MOTION login-first-light: motion -0.03 … +7.90 s after the tap (7.93 s, 27 changed frames of 342; largest change 16.5 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 85)); picks [('25', '+1.93s'), ('mid', '+3.93s'), ('75', '+5.90s'), ('end', '+8.30s'), ('at0.4', '+0.37s'), ('at0.8', '+0.77s'), ('at1.2', '+1.17s'), ('at1.6', '+1.57s'), ('at2.2', '+2.17s')]
OWNER phone-light/20-card-issue.jpg ← login-first-light-at0.8
LOGIN first-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
R1-light card_issue_shown after: 1 (expected 1)
## R2-light. Начало: the due card with the hourglass (demo: one loan in 2 days, one overdue)
REC an-due-home-light (emu): FRAMES: 144 recorded frames (0.00–10.13 s) → 305 frames at 30 fps
MOTION due-home-light: motion -0.03 … +6.10 s after the tap (6.13 s, 18 changed frames of 305; largest change 92.2 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.50s'), ('mid', '+3.04s'), ('75', '+4.54s'), ('end', '+6.50s'), ('at1.5', '+1.47s'), ('at2.5', '+2.47s'), ('at3.5', '+3.47s')]
OWNER phone-light/21-hourglass-home.jpg ← due-home-light-mid
R2-light Начало: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър ден, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)
## R3-light. „Моите книги“: the hourglass beside the days of the loan due in 2 days and of the overdue one
REC an-loans-light (emu): FRAMES: 133 recorded frames (0.00–8.41 s) → 254 frames at 30 fps
MOTION loans-light: motion -0.07 … +5.23 s after the tap (5.30 s, 12 changed frames of 254; largest change 50.3 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.23s'), ('mid', '+2.57s'), ('75', '+3.90s'), ('end', '+5.63s'), ('at0.6', '+0.53s'), ('at1.2', '+1.13s')]
OWNER phone-light/22-hourglass-loans.jpg ← loans-light-mid
R3-light loans: text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Срокът изтече на 15.12.2026" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
REC an-refresh-loans-light (emu): FRAMES: 112 recorded frames (0.00–8.23 s) → 248 frames at 30 fps
MOTION refresh-loans-light: motion +1.87 … +7.90 s after the tap (6.03 s, 16 changed frames of 248; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 6)); picks [('25', '+3.37s'), ('mid', '+4.87s'), ('75', '+6.37s'), ('end', '+7.93s')]
## R4-light. „Прочетени книги“: the milestone confetti once (demo: ~29 books → 25), the snackbar; opened again — none
REC an-history-light (emu): FRAMES: 160 recorded frames (0.00–9.28 s) → 280 frames at 30 fps
MOTION history-light: motion +1.53 … +5.13 s after the tap (3.60 s, 10 changed frames of 280; largest change 41.3 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+2.43s'), ('mid', '+3.33s'), ('75', '+4.23s'), ('end', '+5.53s'), ('at0.8', '+2.33s'), ('at1.2', '+2.73s'), ('at1.6', '+3.13s'), ('at2.0', '+3.53s')]
OWNER phone-light/23-history-confetti.jpg ← history-light-at1.6
R4-light snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" 
REC an-history-again-light (emu): FRAMES: 166 recorded frames (0.00–8.24 s) → 248 frames at 30 fps
MOTION history-again-light: motion +1.57 … +2.97 s after the tap (1.40 s, 6 changed frames of 248; largest change 42.0 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 111)); picks [('25', '+1.90s'), ('mid', '+2.27s'), ('75', '+2.60s'), ('end', '+3.37s')]
R4-light again: snackbar [] (expected none)
## R5-light. „Моята читателска година“: the confetti on the last slide (once a year)
YEAR light: after 5 steps the slide on the screen: archetype (content-desc="|content-desc="|content-desc="|)
REC an-year-finale-light (emu): FRAMES: 124 recorded frames (0.00–8.26 s) → 249 frames at 30 fps
MOTION year-finale-light: motion -0.03 … +4.83 s after the tap (4.87 s, 13 changed frames of 249; largest change 79.0 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.17s'), ('mid', '+2.40s'), ('75', '+3.60s'), ('end', '+5.23s'), ('at0.5', '+0.47s'), ('at0.9', '+0.87s'), ('at1.3', '+1.27s')]
OWNER phone-light/24-year-confetti.jpg ← year-finale-light-at0.9
YEAR light after the tap: OUTRO on the screen no
## R6-light. Sign out (diary kept) and sign in again: the card must NOT be issued again
SIGNOUT so-light dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT so-light after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT so-light confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
R6-light card_issue_shown: 1
REC an-login-again-light (emu): FRAMES: 215 recorded frames (0.00–11.43 s) → 344 frames at 30 fps
MOTION login-again-light: motion -0.03 … +5.30 s after the tap (5.33 s, 13 changed frames of 344; largest change 50.2 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 126)); picks [('25', '+1.30s'), ('mid', '+2.63s'), ('75', '+3.93s'), ('end', '+5.70s'), ('at0.4', '+0.37s'), ('at0.8', '+0.77s'), ('at1.2', '+1.17s'), ('at1.6', '+1.57s'), ('at2.2', '+2.17s')]
LOGIN again-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
## R7-light. Съобщения (demo: two personal messages)
REC an-messages-reader-light (emu): FRAMES: 143 recorded frames (0.00–7.24 s) → 219 frames at 30 fps
MOTION messages-reader-light: motion +1.53 … +4.00 s after the tap (2.47 s, 10 changed frames of 219; largest change 48.3 % of the screen; CONFETTI-LIKE (8 frames with ≥ 12 scattered cells, max 121)); picks [('25', '+2.13s'), ('mid', '+2.73s'), ('75', '+3.37s'), ('end', '+4.40s')]
R7-light: text="18 декември 2026 г., 11:04" text="Ново" text="Запазената книга пристигна" text="Демо: книгата, която запазихте, ви чака на гишето до петък." text="Лично" text="13 декември 2026 г., 13:04" text="
R-light: FATAL(any process)=0 of the app=0 ANR=0
## R0-dark. The reader again from a cleared app, dark theme (Back tapped during the History confetti)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" 
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## R1-dark. The first sign-in of this install: the library card is issued (Lottie) — expected YES
R1-dark card_issue_shown before: 0
REC an-login-first-dark (emu): FRAMES: 154 recorded frames (0.00–10.91 s) → 329 frames at 30 fps
MOTION login-first-dark: motion +0.00 … +7.60 s after the tap (7.60 s, 23 changed frames of 329; largest change 47.2 % of the screen; CONFETTI-LIKE (10 frames with ≥ 12 scattered cells, max 121)); picks [('25', '+1.90s'), ('mid', '+3.80s'), ('75', '+5.70s'), ('end', '+8.00s'), ('at0.4', '+0.40s'), ('at0.8', '+0.80s'), ('at1.2', '+1.20s'), ('at1.6', '+1.60s'), ('at2.2', '+2.20s')]
LOGIN first-dark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
R1-dark card_issue_shown after: 1 (expected 1)
## R2-dark. Начало: the due card with the hourglass (demo: one loan in 2 days, one overdue)
REC an-due-home-dark (emu): FRAMES: 142 recorded frames (0.00–10.11 s) → 305 frames at 30 fps
MOTION due-home-dark: motion +0.17 … +4.20 s after the tap (4.03 s, 10 changed frames of 305; largest change 36.8 % of the screen; CONFETTI-LIKE (6 frames with ≥ 12 scattered cells, max 55)); picks [('25', '+1.17s'), ('mid', '+2.17s'), ('75', '+3.17s'), ('end', '+4.60s'), ('at1.5', '+1.67s'), ('at2.5', '+2.67s'), ('at3.5', '+3.67s')]
R2-dark Начало: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър ден, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)
## R3-dark. „Моите книги“: the hourglass beside the days of the loan due in 2 days and of the overdue one
REC an-loans-dark (emu): FRAMES: 124 recorded frames (0.00–8.33 s) → 251 frames at 30 fps
MOTION loans-dark: motion +0.43 … +5.93 s after the tap (5.50 s, 16 changed frames of 251; largest change 48.7 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+1.80s'), ('mid', '+3.17s'), ('75', '+4.53s'), ('end', '+6.33s'), ('at0.6', '+1.03s'), ('at1.2', '+1.63s')]
R3-dark loans: text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Срокът изтече на 15.12.2026" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
REC an-refresh-loans-dark (emu): FRAMES: 110 recorded frames (0.00–8.40 s) → 253 frames at 30 fps
MOTION refresh-loans-dark: motion +0.43 … +4.83 s after the tap (4.40 s, 12 changed frames of 253; largest change 0.8 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.53s'), ('mid', '+2.63s'), ('75', '+3.73s'), ('end', '+5.23s')]
## R4-dark. „Прочетени книги“: the milestone confetti once (demo: ~29 books → 25), the snackbar; opened again — none; Back tapped during the confetti
REC an-history-dark (emu): FRAMES: 174 recorded frames (0.00–9.35 s) → 282 frames at 30 fps
MOTION history-dark: motion +1.50 … +5.30 s after the tap (3.80 s, 12 changed frames of 282; largest change 46.7 % of the screen; CONFETTI-LIKE (9 frames with ≥ 12 scattered cells, max 119)); picks [('25', '+2.43s'), ('mid', '+3.40s'), ('75', '+4.33s'), ('end', '+5.70s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s'), ('at1.5', '+3.00s')]
R4-dark TOUCH-THROUGH (the back arrow tapped @ 74 212 1.6 s after opening, during the confetti): History closed — the tap went through
REC an-history-again-dark (emu): FRAMES: 166 recorded frames (0.00–8.30 s) → 250 frames at 30 fps
MOTION history-again-dark: motion +1.50 … +2.90 s after the tap (1.40 s, 5 changed frames of 250; largest change 40.0 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 116)); picks [('25', '+1.83s'), ('mid', '+2.20s'), ('75', '+2.53s'), ('end', '+3.30s')]
R4-dark again: snackbar [] (expected none)
## R5-dark. „Моята читателска година“: the confetti on the last slide (once a year)
YEAR dark: after 5 steps the slide on the screen: outro (content-desc="|content-desc="|content-desc="|)
YEAR dark: the last but one slide not reached — no recording
## R6-dark. Sign out (diary kept) and sign in again: the card must NOT be issued again
SIGNOUT so-dark dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT so-dark after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT so-dark confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
R6-dark card_issue_shown: 1
REC an-login-again-dark (emu): FRAMES: 198 recorded frames (0.00–11.42 s) → 344 frames at 30 fps
MOTION login-again-dark: motion +0.07 … +6.30 s after the tap (6.23 s, 18 changed frames of 344; largest change 53.2 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 125)); picks [('25', '+1.60s'), ('mid', '+3.17s'), ('75', '+4.73s'), ('end', '+6.70s'), ('at0.4', '+0.47s'), ('at0.8', '+0.87s'), ('at1.2', '+1.27s'), ('at1.6', '+1.67s'), ('at2.2', '+2.27s')]
LOGIN again-dark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
## R7-dark. Съобщения (demo: two personal messages)
REC an-messages-reader-dark (emu): FRAMES: 138 recorded frames (0.00–7.24 s) → 218 frames at 30 fps
MOTION messages-reader-dark: motion +1.57 … +4.07 s after the tap (2.50 s, 8 changed frames of 218; largest change 37.7 % of the screen; CONFETTI-LIKE (7 frames with ≥ 12 scattered cells, max 123)); picks [('25', '+2.17s'), ('mid', '+2.80s'), ('75', '+3.43s'), ('end', '+4.47s')]
R7-dark: text="18 декември 2026 г., 11:13" text="Ново" text="Запазената книга пристигна" text="Демо: книгата, която запазихте, ви чака на гишето до петък." text="Лично" text="13 декември 2026 г., 13:13" text="
R-dark: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33r_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w33r_36x app FATAL blocks: 0; ANR of the app: 0
12-18 10:54:31.863   643  2689 E ActivityManager: ANR in com.google.android.gms.persistent
12-18 10:54:31.863   643  2689 E ActivityManager: PID: 1328
12-18 10:54:31.863   643  2689 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 74 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1925 мс, последен 1925 мс | Пълно показване: медиана 1925 мс, последно 1925 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1925 мс, последен 1925 мс" text="Пълно показване: медиана 1925 мс, последно 1925 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4387', '6080', '6802', '8287', '8760', '9330', '10621', '10663']): 1392 in 141 groups
     148  W/Codec2Client: query -- param skipped: index = #.
     104  W/ColorUtils: expected specified color aspects (#:#:#:#)
      51  W/HWUI: Image decoding logging dropped!
      37  E/MediaCodec: Media Quality Service not found.
      37  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      32  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      28  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      24  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      24  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      23  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      15  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      15  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
      14  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
contact sheets: 75 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10663']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=63 total=229
== Davey: 10
   davey events=10 max=1374ms median=966ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w33rm_36x

```
part w33rm_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
app-dev.apk := app-dev-ns.apk (devDebug without FLAG_SECURE — run 1: the emulator recorder drew the secure screens black)
installed: devDebug 1.2.53 531f9d4 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, no FLAG_SECURE (w33-devstamp.py --nosecure));  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7750 ms
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## R1-reduced. The first sign-in of this install: the library card is issued (Lottie) — expected NOT under reduced motion (sign-in at once)
R1-reduced card_issue_shown before: 0
REC an-login-first-reduced (emu): FRAMES: 225 recorded frames (0.00–11.38 s) → 343 frames at 30 fps
MOTION login-first-reduced reduced: motion +0.40 … +5.10 s after the tap (4.70 s, 11 changed frames of 343; largest change 32.9 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 120)) → changes for 4.70 s (see the frames); picks [('first', '+0.40s'), ('plus0.2s', '+0.60s'), ('end', '+5.50s'), ('at0.4', '+0.80s'), ('at0.8', '+1.20s'), ('at1.2', '+1.60s'), ('at1.6', '+2.00s'), ('at2.2', '+2.60s')]
LOGIN first-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
R1-reduced card_issue_shown after: 1 (expected 1)
## R2-reduced. Начало: the due card with the hourglass (demo: one loan in 2 days, one overdue)
REC an-due-home-reduced (emu): FRAMES: 154 recorded frames (0.00–10.11 s) → 304 frames at 30 fps
MOTION due-home-reduced reduced: motion +0.07 … +0.47 s after the tap (0.40 s, 2 changed frames of 304; largest change 0.2 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.07s'), ('plus0.2s', '+0.27s'), ('end', '+0.87s'), ('at1.5', '+1.57s'), ('at2.5', '+2.57s'), ('at3.5', '+3.57s')]
R2-reduced Начало: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър ден, Демо" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Просрочено" text="1 книга е просрочена" text="Демо заглавие (просрочено)
## R3-reduced. „Моите книги“: the hourglass beside the days of the loan due in 2 days and of the overdue one
REC an-loans-reduced (emu): FRAMES: 163 recorded frames (0.00–8.27 s) → 249 frames at 30 fps
MOTION loans-reduced reduced: motion +1.53 … +3.10 s after the tap (1.57 s, 3 changed frames of 249; largest change 44.1 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 112)) → changes for 1.57 s (see the frames); picks [('first', '+1.53s'), ('plus0.2s', '+1.73s'), ('end', '+3.50s'), ('at0.6', '+2.13s'), ('at1.2', '+2.73s')]
R3-reduced loans: text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Срокът изтече на 15.12.2026" text="Демо заглавие (наближава срок)" text="остават 2 дни" text="Удължи срока" 
REC an-refresh-loans-reduced (emu): FRAMES: 160 recorded frames (0.00–8.29 s) → 250 frames at 30 fps
MOTION refresh-loans-reduced reduced: motion +0.43 … +4.43 s after the tap (4.00 s, 13 changed frames of 250; largest change 0.6 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 5)) → changes for 4.00 s (see the frames); picks [('first', '+0.43s'), ('plus0.2s', '+0.63s'), ('end', '+4.83s')]
## R4-reduced. „Прочетени книги“: the milestone confetti once (demo: ~29 books → 25), the snackbar; opened again — none
REC an-history-reduced (emu): FRAMES: 200 recorded frames (0.00–9.28 s) → 280 frames at 30 fps
MOTION history-reduced reduced: motion +1.50 … +3.40 s after the tap (1.90 s, 4 changed frames of 280; largest change 45.9 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 121)) → changes for 1.90 s (see the frames); picks [('first', '+1.50s'), ('plus0.2s', '+1.70s'), ('end', '+3.80s'), ('at0.8', '+2.30s'), ('at1.2', '+2.70s'), ('at1.6', '+3.10s'), ('at2.0', '+3.50s')]
R4-reduced snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" text="2025" text="2026" text="30 книги" 
REC an-history-again-reduced (emu): FRAMES: 182 recorded frames (0.00–8.24 s) → 248 frames at 30 fps
MOTION history-again-reduced reduced: motion +1.60 … +3.23 s after the tap (1.63 s, 4 changed frames of 248; largest change 45.9 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 121)) → changes for 1.63 s (see the frames); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+3.63s')]
R4-reduced again: snackbar [] (expected none)
## R5-reduced. „Моята читателска година“: the confetti on the last slide (once a year)
YEAR reduced: after 7 steps the slide on the screen: archetype (content-desc="|content-desc="|content-desc="|)
REC an-year-finale-reduced (emu): FRAMES: 188 recorded frames (0.00–8.20 s) → 247 frames at 30 fps
MOTION year-finale-reduced reduced: motion +1.57 … +2.13 s after the tap (0.57 s, 2 changed frames of 247; largest change 79.0 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 114)) → changes for 0.57 s (see the frames); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+2.53s'), ('at0.5', '+2.07s'), ('at0.9', '+2.47s'), ('at1.3', '+2.87s')]
YEAR reduced after the tap: OUTRO on the screen yes 540 1222
## R6-reduced. Sign out (diary kept) and sign in again: the card must NOT be issued again
SIGNOUT so-reduced dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT so-reduced after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT so-reduced confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
R6-reduced card_issue_shown: 1
REC an-login-again-reduced (emu): FRAMES: 235 recorded frames (0.00–11.39 s) → 343 frames at 30 fps
MOTION login-again-reduced reduced: motion +0.10 … +4.37 s after the tap (4.27 s, 10 changed frames of 343; largest change 32.9 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 120)) → changes for 4.27 s (see the frames); picks [('first', '+0.10s'), ('plus0.2s', '+0.30s'), ('end', '+4.77s'), ('at0.4', '+0.50s'), ('at0.8', '+0.90s'), ('at1.2', '+1.30s'), ('at1.6', '+1.70s'), ('at2.2', '+2.30s')]
LOGIN again-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
## R7-reduced. Съобщения (demo: two personal messages)
REC an-messages-reader-reduced (emu): FRAMES: 162 recorded frames (0.00–7.22 s) → 218 frames at 30 fps
MOTION messages-reader-reduced reduced: motion +1.53 … +2.60 s after the tap (1.07 s, 3 changed frames of 218; largest change 48.5 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 121)) → changes for 1.07 s (see the frames); picks [('first', '+1.53s'), ('plus0.2s', '+1.73s'), ('end', '+3.00s')]
R7-reduced: text="18 декември 2026 г., 11:02" text="Ново" text="Запазената книга пристигна" text="Демо: книгата, която запазихте, ви чака на гишето до петък." text="Лично" text="13 декември 2026 г., 13:02" text="
R-reduced: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33rm_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33rm_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 41 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1610 мс, последен 1610 мс | Пълно показване: медиана 1610 мс, последно 1610 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1610 мс, последен 1610 мс" text="Пълно показване: медиана 1610 мс, последно 1610 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4337', '5929', '6648', '8282']): 739 in 136 groups
      80  W/Codec2Client: query -- param skipped: index = #.
      58  W/ColorUtils: expected specified color aspects (#:#:#:#)
      28  W/HWUI: Image decoding logging dropped!
      20  E/MediaCodec: Media Quality Service not found.
      20  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      15  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      11  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.ScaffoldLayout_FMILGgc$lambda$#$#(Scaffold.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.MeasurePassDelegate.measure-BRTryo#(MeasurePassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       7  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.$r#$lambda$A#Ql#frQ#rgxvKFg-ckjH#Pbi#A(Unknown Source:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState$createMeasurePolicy$#.measure-#p#s#s(SubcomposeL
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.BoxMeasurePolicy.measure-#p#s#s(Box.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.FillNode.measure-#p#s#s(Size.kt:#)
       6  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/HWUI: Unknown dataspace #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
contact sheets: 42 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8282']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=44 total=87
== Davey: 7
   davey events=7 max=1240ms median=855ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33s_36x

```
part w33s_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.53 531f9d4 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, w33-devstamp.py applied (stamp flags, no FLAG_SECURE));  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5831 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## S1-light. „Моите книги“ of the demo reader; „Под игото“ returned (flag) → pull to refresh → the „Върната“ stamp
LOGIN s-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
REC an-stamp-known-light (emu): FRAMES: 156 recorded frames (0.00–8.42 s) → 254 frames at 30 fps
MOTION stamp-known-light: motion +1.50 … +5.97 s after the tap (4.47 s, 14 changed frames of 254; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 7)); picks [('25', '+2.60s'), ('mid', '+3.73s'), ('75', '+4.83s'), ('end', '+6.37s')]
S1-light loans before the return: text="Демо заглавие (просрочено)" text="Демо заглавие (наближава срок)" text="Под игото" 
FLAG demo-return on: files/ datastore demo-return profileInstalled 
REC an-stamp-light (emu): FRAMES: 255 recorded frames (0.00–14.47 s) → 435 frames at 30 fps
MOTION stamp-light: motion +0.43 … +6.43 s after the tap (6.00 s, 20 changed frames of 435; largest change 24.6 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 105)); picks [('25', '+1.93s'), ('mid', '+3.43s'), ('75', '+4.93s'), ('end', '+6.83s'), ('at1.0', '+1.43s'), ('at1.6', '+2.03s'), ('at2.2', '+2.63s'), ('at3.0', '+3.43s')]
OWNER phone-light/25-return-stamp.jpg ← stamp-light-at1.6
S1-light after: stamp card not in the dump; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" text="Срокът изтече на 15.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." t
S1-light 6 s later: text="Демо заглавие (просрочено)" text="Демо заглавие (наближава срок)" 
## S2-light. No loans (flag) → the owl of „Нямаш заети книги“; no personal messages (flag) → „Няма съобщения“
FLAG demo-noloans on: files/ datastore demo-noloans demo-return profileInstalled 
REC an-owl-loans-light (emu): FRAMES: 153 recorded frames (0.00–9.09 s) → 274 frames at 30 fps
MOTION owl-loans-light: motion +1.47 … +7.73 s after the tap (6.27 s, 25 changed frames of 274; largest change 14.0 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 94)); picks [('25', '+3.03s'), ('mid', '+4.60s'), ('75', '+6.13s'), ('end', '+8.13s')]
OWNER phone-light/26-owl-loans.jpg ← owl-loans-light-mid
S2-light loans: empty state SHOWN; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Нямаш заети книги" text="Разгледай каталога — може би нещо ще те заинтригува." content-desc="Назад" te
FLAG demo-nomsgs on: files/ datastore demo-noloans demo-nomsgs demo-return profileInstalled 
REC an-owl-messages-reader-light (emu): FRAMES: 161 recorded frames (0.00–9.26 s) → 279 frames at 30 fps
MOTION owl-messages-reader-light: motion +1.47 … +8.47 s after the tap (7.00 s, 30 changed frames of 279; largest change 3.7 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 50)); picks [('25', '+3.20s'), ('mid', '+4.97s'), ('75', '+6.70s'), ('end', '+8.87s')]
OWNER phone-light/27-owl-messages-reader.jpg ← owl-messages-reader-light-mid
S2-light messages: empty state SHOWN; text="Няма съобщения от читалището" content-desc="Назад" text="Съобщения" 
FLAG demo-noloans off: files/ datastore demo-nomsgs demo-return profileInstalled 
FLAG demo-nomsgs off: files/ datastore demo-return profileInstalled 
FLAG demo-return off: files/ datastore profileInstalled 
S-light: FATAL(any process)=0 of the app=0 ANR=0
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" 
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## S1-dark. „Моите книги“ of the demo reader; „Под игото“ returned (flag) → pull to refresh → the „Върната“ stamp
LOGIN s-dark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
REC an-stamp-known-dark (emu): FRAMES: 131 recorded frames (0.00–8.40 s) → 253 frames at 30 fps
MOTION stamp-known-dark: motion +0.43 … +4.40 s after the tap (3.97 s, 13 changed frames of 253; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.40s'), ('mid', '+2.40s'), ('75', '+3.40s'), ('end', '+4.80s')]
S1-dark loans before the return: text="Демо заглавие (просрочено)" text="Демо заглавие (наближава срок)" text="Под игото" 
FLAG demo-return on: files/ datastore demo-return profileInstalled 
REC an-stamp-dark (emu): FRAMES: 188 recorded frames (0.00–14.06 s) → 423 frames at 30 fps
MOTION stamp-dark: motion +0.43 … +4.67 s after the tap (4.23 s, 14 changed frames of 423; largest change 0.7 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.47s'), ('mid', '+2.53s'), ('75', '+3.60s'), ('end', '+5.07s'), ('at1.0', '+1.43s'), ('at1.6', '+2.03s'), ('at2.2', '+2.63s'), ('at3.0', '+3.43s')]
S1-dark after: stamp card not in the dump; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" text="Срокът изтече на 15.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." t
S1-dark 6 s later: text="Демо заглавие (просрочено)" text="Демо заглавие (наближава срок)" 
FLAG demo-return off: files/ datastore profileInstalled 
S-dark: FATAL(any process)=0 of the app=0 ANR=0
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" 
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## S1-reduced. „Моите книги“ of the demo reader; „Под игото“ returned (flag) → pull to refresh → the „Върната“ stamp
LOGIN s-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ДЧ" text="Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, любимият ав
REC an-stamp-known-reduced (emu): FRAMES: 169 recorded frames (0.00–8.25 s) → 249 frames at 30 fps
MOTION stamp-known-reduced reduced: motion +0.43 … +0.47 s after the tap (0.03 s, 2 changed frames of 249; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.43s'), ('plus0.2s', '+0.63s'), ('end', '+0.87s')]
S1-reduced loans before the return: text="Демо заглавие (просрочено)" text="Демо заглавие (наближава срок)" text="Под игото" 
FLAG demo-return on: files/ datastore demo-return profileInstalled 
REC an-stamp-reduced (emu): FRAMES: 294 recorded frames (0.00–14.31 s) → 431 frames at 30 fps
MOTION stamp-reduced reduced: motion +0.43 … +5.47 s after the tap (5.03 s, 17 changed frames of 431; largest change 24.2 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 106)) → changes for 5.03 s (see the frames); picks [('first', '+0.43s'), ('plus0.2s', '+0.63s'), ('end', '+5.87s'), ('at1.0', '+1.43s'), ('at1.6', '+2.03s'), ('at2.2', '+2.63s'), ('at3.0', '+3.43s')]
S1-reduced after: stamp card not in the dump; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" text="Срокът изтече на 15.12.2026" text="Удължаването е отказано: Книгата е заявена от друг читател." t
S1-reduced 6 s later: text="Демо заглавие (просрочено)" text="Демо заглавие (наближава срок)" 
FLAG demo-return off: files/ datastore profileInstalled 
S-reduced: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33s_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33s_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 39 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1804 мс, последен 1804 мс | Пълно показване: медиана 1804 мс, последно 1804 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1804 мс, последен 1804 мс" text="Пълно показване: медиана 1804 мс, последно 1804 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4378', '5898', '7085', '7586', '8417', '8887', '9653']): 1179 in 154 groups
     144  W/Codec2Client: query -- param skipped: index = #.
     102  W/ColorUtils: expected specified color aspects (#:#:#:#)
      47  W/HWUI: Image decoding logging dropped!
      36  E/MediaCodec: Media Quality Service not found.
      36  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      31  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      18  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      18  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      18  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      14  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      13  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      12  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      10  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       9  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.BoxMeasurePolicy.measure-#p#s#s(Box.kt:#)
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.ScaffoldLayout_FMILGgc$lambda$#$#(Scaffold.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.$r#$lambda$A#Ql#frQ#rgxvKFg-ckjH#Pbi#A(Unknown Source:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState$createMeasurePolicy$#.measure-#p#s#s(SubcomposeL
       8  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.FillNode.measure-#p#s#s(Size.kt:#)
contact sheets: 40 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9653']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=39 total=39
== Davey: 5
   davey events=5 max=844ms median=811ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33t_36x

```
part w33t_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 7962 ms
## T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape — 1.2.53
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
## B6-tablet. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)
B6-tablet before: [checked=false selected=false bounds=[1281,744][2520,848]]
REC an-want-first-tablet (emu): FRAMES: 103 recorded frames (0.00–8.20 s) → 247 frames at 30 fps
MOTION want-first-tablet: motion +1.37 … +1.37 s after the tap (0.00 s, 1 changed frames of 247; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 1)); picks [('25', '+1.37s'), ('mid', '+1.37s'), ('75', '+1.37s'), ('end', '+1.77s'), ('at0.3', '+1.67s'), ('at0.5', '+1.87s'), ('at0.8', '+2.17s')]
B6-tablet TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page CLOSED — the tap went through the confetti
B6-tablet the book again: [checked=true selected=false bounds=[1281,744][2520,848]] (expected checked=true)
B6-tablet removed: [checked=false selected=false bounds=[1281,744][2520,848]]
REC an-want-again-tablet (emu): FRAMES: 95 recorded frames (0.00–7.23 s) → 218 frames at 30 fps
MOTION want-again-tablet: motion +1.20 … +2.43 s after the tap (1.23 s, 4 changed frames of 218; largest change 4.8 % of the screen; no scattered motion (2 frames with ≥ 12 cells, max 20)); picks [('25', '+1.50s'), ('mid', '+1.80s'), ('75', '+2.10s'), ('end', '+2.83s'), ('at0.5', '+1.70s'), ('at1.0', '+2.20s')]
B6-tablet added again: [checked=true selected=false bounds=[1281,744][2520,848]]; snackbar []
ROT want-tablet: turned (1 → 0): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" 
ROT want-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
B6-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B1-tablet. First loads (no cache, slow network): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton
NOCACHE: left . ./files ./files/datastore ./no_backup ./no_backup/androidx.work.workdb ./no_backup/androidx.work.workdb-shm ./no_backup/androidx.work.workdb-wal ./no_backup/diagnostics ./shared_prefs ./shared_prefs/app_shortcuts.xml ./shared_prefs/event-keys.xml ./shared_prefs/widget_preview.xml 
NET slow (emulator: speed gsm, delay gprs):  
REC an-leaf-home-tablet (emu): FRAMES: 110 recorded frames (0.00–10.23 s) → 308 frames at 30 fps
MOTION leaf-home-tablet: motion +0.17 … +0.77 s after the tap (0.60 s, 3 changed frames of 308; largest change 4.2 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 40)); picks [('25', '+0.30s'), ('mid', '+0.47s'), ('75', '+0.60s'), ('end', '+1.17s')]
B1-tablet Начало, cold start without cache: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" 
REC an-book-news-tablet (emu): FRAMES: 133 recorded frames (0.00–8.33 s) → 251 frames at 30 fps
MOTION book-news-tablet: motion +1.03 … +1.03 s after the tap (0.00 s, 1 changed frames of 251; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 2)); picks [('25', '+1.03s'), ('mid', '+1.03s'), ('75', '+1.03s'), ('end', '+1.43s')]
B1-tablet Новини: caption []; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Новини" text="Календар" text="Търси в новините" 
ROT first-news-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT first-news-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-book-catalogue-tablet (emu): FRAMES: 162 recorded frames (0.00–8.28 s) → 250 frames at 30 fps
MOTION book-catalogue-tablet: motion +0.77 … +0.77 s after the tap (0.00 s, 1 changed frames of 250; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 3)); picks [('25', '+0.77s'), ('mid', '+0.77s'), ('75', '+0.77s'), ('end', '+1.17s')]
B1-tablet Каталог: caption []; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" 
ROT first-catalogue-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT first-catalogue-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-photo-develop-gallery-tablet (emu): FRAMES: 158 recorded frames (0.00–8.24 s) → 248 frames at 30 fps
MOTION photo-develop-gallery-tablet: motion +0.87 … +3.27 s after the tap (2.40 s, 8 changed frames of 248; largest change 11.7 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 40)); picks [('25', '+1.47s'), ('mid', '+2.07s'), ('75', '+2.67s'), ('end', '+3.67s')]
B1-tablet Галерия: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" 
ROT first-gallery-tablet: turned (1 → 0): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
ROT first-gallery-tablet: back (1): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" ; FATAL(any process)=0 of the app=0 ANR=0
NET full speed
B1-tablet catalogue loaded after 3166 ms (full speed)
B1-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B2-tablet. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog news events gallery about)
REC an-refresh-home-tablet (emu): FRAMES: 135 recorded frames (0.00–8.31 s) → 251 frames at 30 fps
MOTION refresh-home-tablet: motion +2.50 … +3.50 s after the tap (1.00 s, 4 changed frames of 251; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 2)); picks [('25', '+2.73s'), ('mid', '+3.00s'), ('75', '+3.23s'), ('end', '+3.90s')]
B2-tablet home after the pull: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-home-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-home-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-catalog-tablet (emu): FRAMES: 199 recorded frames (0.00–8.14 s) → 245 frames at 30 fps
MOTION refresh-catalog-tablet: NO CHANGE after the tap (max 0 px)
B2-tablet catalog after the pull: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-catalog-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-catalog-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-news-tablet (emu): FRAMES: 193 recorded frames (0.00–8.14 s) → 245 frames at 30 fps
MOTION refresh-news-tablet: motion +5.20 … +5.20 s after the tap (0.00 s, 1 changed frames of 245; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 0)); picks [('25', '+5.20s'), ('mid', '+5.20s'), ('75', '+5.20s'), ('end', '+5.60s')]
B2-tablet news after the pull: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-news-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-news-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-events-tablet (emu): FRAMES: 133 recorded frames (0.00–8.38 s) → 253 frames at 30 fps
MOTION refresh-events-tablet: motion +2.03 … +3.53 s after the tap (1.50 s, 6 changed frames of 253; largest change 0.1 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 2)); picks [('25', '+2.40s'), ('mid', '+2.77s'), ('75', '+3.13s'), ('end', '+3.93s')]
B2-tablet events after the pull: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-events-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-events-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-gallery-tablet (emu): FRAMES: 117 recorded frames (0.00–8.21 s) → 248 frames at 30 fps
MOTION refresh-gallery-tablet: motion +2.13 … +3.57 s after the tap (1.43 s, 6 changed frames of 248; largest change 0.2 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+2.47s'), ('mid', '+2.83s'), ('75', '+3.20s'), ('end', '+3.97s')]
B2-tablet gallery after the pull: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-gallery-tablet: turned (1 → 0): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" 
ROT refresh-gallery-tablet: back (1): front app; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-refresh-about-tablet (emu): FRAMES: 110 recorded frames (0.00–7.91 s) → 239 frames at 30 fps
MOTION refresh-about-tablet: motion +1.43 … +3.37 s after the tap (1.93 s, 7 changed frames of 239; largest change 0.3 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 4)); picks [('25', '+1.90s'), ('mid', '+2.40s'), ('75', '+2.87s'), ('end', '+3.77s')]
B2-tablet about after the pull: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT refresh-about-tablet: turned (1 → 0): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="На
ROT refresh-about-tablet: back (1): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · о; FATAL(any process)=0 of the app=0 ANR=0
B2-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B3-tablet. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text
REC an-leaf-village-tablet (emu): FRAMES: 112 recorded frames (0.00–8.32 s) → 251 frames at 30 fps
MOTION leaf-village-tablet: motion +2.10 … +3.80 s after the tap (1.70 s, 6 changed frames of 251; largest change 5.3 % of the screen; no scattered motion (3 frames with ≥ 12 cells, max 22)); picks [('25', '+2.50s'), ('mid', '+2.93s'), ('75', '+3.37s'), ('end', '+4.20s')]
B3-tablet: front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" 
ROT village-tablet: turned (1 → 0): front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габрово — в подножието на Витата сте
ROT village-tablet: back (1): front app; text="Община Габрово · Централен Балкан" text="Село Яворец" text="Едно от най-старите и живописни селища в община Габров; FATAL(any process)=0 of the app=0 ANR=0
## B4-tablet. „За читалището“ › Състави: bagpipe and drum beside the horo
B4-tablet: the heading first seen after 17 swipes at y=1523 (of 1600)
REC an-ensemble-tablet (emu): FRAMES: 163 recorded frames (0.00–9.41 s) → 283 frames at 30 fps
MOTION ensemble-tablet: motion +1.23 … +2.60 s after the tap (1.37 s, 5 changed frames of 283; largest change 18.7 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 50)); picks [('25', '+1.57s'), ('mid', '+1.90s'), ('75', '+2.23s'), ('end', '+3.00s')]
B4-tablet after: 1422 1114 | Групи и състави | (1273, 1087, 1571, 1141)
ROT ensemble-tablet: turned (1 → 0): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="На
ROT ensemble-tablet: back (1): front app; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · о; FATAL(any process)=0 of the app=0 ANR=0
## B5-tablet. „Съобщения“ (the owl librarian when there are none)
REC an-owl-messages-tablet (emu): FRAMES: 113 recorded frames (0.00–7.31 s) → 221 frames at 30 fps
MOTION owl-messages-tablet: motion +0.77 … +0.77 s after the tap (0.00 s, 1 changed frames of 221; largest change 4.0 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 37)); picks [('25', '+0.77s'), ('mid', '+0.77s'), ('75', '+0.77s'), ('end', '+1.17s')]
B5-tablet Съобщения: empty state SHOWN; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" text="Съобщения" 
ROT messages-tablet: turned (1 → 0): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." con
ROT messages-tablet: back (1): front app; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в ; FATAL(any process)=0 of the app=0 ANR=0
## B7-tablet. Settings › „Тема“: the reading lamp lights up / goes out on a theme change
REC an-lamp-on-tablet (emu): FRAMES: 94 recorded frames (0.00–6.22 s) → 188 frames at 30 fps
MOTION lamp-on-tablet: motion +0.93 … +1.27 s after the tap (0.33 s, 2 changed frames of 188; largest change 65.7 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 117)); picks [('25', '+1.00s'), ('mid', '+1.10s'), ('75', '+1.17s'), ('end', '+1.67s')]
B7-tablet after =Тъмна|=Dark: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Дари спомен" 
ROT lamp-tablet: turned (1 → 0): front app; text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" text="Стандартен" 
ROT lamp-tablet: back (1): front app; text="ИЗГЛЕД" text="Тема" text="Тъмна" text="Размер на текста" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-lamp-off-tablet (emu): FRAMES: 90 recorded frames (0.00–6.16 s) → 186 frames at 30 fps
MOTION lamp-off-tablet: motion +0.83 … +1.20 s after the tap (0.37 s, 2 changed frames of 186; largest change 64.2 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 116)); picks [('25', '+0.90s'), ('mid', '+1.00s'), ('75', '+1.10s'), ('end', '+1.60s')]
B7-tablet theme back to the system: text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" text="Палитра" 
B7-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B8-tablet. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation
REC an-scan-open-tablet (emu): FRAMES: 128 recorded frames (0.00–9.32 s) → 281 frames at 30 fps
MOTION scan-open-tablet: motion +0.80 … +0.80 s after the tap (0.00 s, 1 changed frames of 281; largest change 4.0 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 37)); picks [('25', '+0.80s'), ('mid', '+0.80s'), ('75', '+0.80s'), ('end', '+1.20s')]
B8-tablet after opening: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
B8-tablet the scan screen: front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко." text="ISBN-ът (1
ROT scan-intro-tablet: turned (1 → 0): front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръ
ROT scan-intro-tablet: back (1): front app; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още с; FATAL(any process)=0 of the app=0 ANR=0
REC an-scan-success-tablet (emu): FRAMES: 82 recorded frames (0.00–7.33 s) → 221 frames at 30 fps
MOTION scan-success-tablet: motion +0.03 … +0.03 s after the tap (0.00 s, 1 changed frames of 221; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 1)); picks [('25', '+0.03s'), ('mid', '+0.03s'), ('75', '+0.03s'), ('end', '+0.43s'), ('at0.4', '+0.43s'), ('at0.8', '+0.83s')]
B8-tablet after the manual code: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="2011" text="Налична" text="инв. № 399560" text="Затвори" text="Отвори книгата" ; hit sheet SHOWN
ROT scan-hit-tablet: turned (1 → 0): front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="201
ROT scan-hit-tablet: back (1): front app; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="12 -те вятъра" text="Га; FATAL(any process)=0 of the app=0 ANR=0
B8-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B9-tablet. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope
SHARE: test photo 190442 B → content://media/external/images/media/20
REC an-photo-develop-donate-tablet (emu): FRAMES: 165 recorded frames (0.00–8.27 s) → 249 frames at 30 fps
MOTION photo-develop-donate-tablet: motion +1.03 … +1.03 s after the tap (0.00 s, 1 changed frames of 249; largest change 6.4 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 44)); picks [('25', '+1.03s'), ('mid', '+1.03s'), ('75', '+1.03s'), ('end', '+1.43s')]
B9-tablet donate: front app; photo none; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки от галерията на телефона." tex
ROT donate-tablet: turned (1 → 0): front app; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ"
ROT donate-tablet: back (1): front app; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоар; FATAL(any process)=0 of the app=0 ANR=0
## B10-tablet. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): 122510002026.00:christmas
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 12:25 EET
TZ: Fri 2026-12-18 12:25:56 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 25 10:00:02 EET 2026
REC an-festive-christmas-tablet (emu): FRAMES: 126 recorded frames (0.00–10.95 s) → 330 frames at 30 fps
MOTION festive-christmas-tablet: motion +0.77 … +0.77 s after the tap (0.00 s, 1 changed frames of 330; largest change 2.3 % of the screen; no scattered motion (1 frames with ≥ 12 cells, max 20)); picks [('25', '+0.77s'), ('mid', '+0.77s'), ('75', '+0.77s'), ('end', '+1.17s'), ('at1.5', '+2.27s'), ('at2.5', '+3.27s'), ('at3.5', '+4.27s')]
B10-tablet christmas (2026-12-25 10:00 EET): text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" 
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-25 08:00 UTC
device date now: Fri Dec 18 10:26:48 UTC 2026
B10-tablet: FATAL(any process)=0 of the app=0 ANR=0
## TR-tablet-rot. Rotation on every main screen (1.2.53)
CAP tablet-rot/r-home-land: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-rot/r-home-port: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=44 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-rot/r-home-land2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=42 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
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
CAP tablet-rot/r-catalog-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | "Ох..." · Джиан, Филип · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP tablet-rot/r-catalog-book-land2: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog-book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-book-land: targets=25 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=58 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-book-port: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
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
CAP tablet-rot/r-event-leaf-land: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг · 18–23 декември 2026
CAP tablet-rot/r-event-leaf-port: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг · 18–23 декември 2026
CAP tablet-rot/r-event-leaf-land2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг · 18–23 декември 2026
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
CAP tablet-rot/r-settings-land: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=50 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Галерия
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
## NH-tab-port. Начало: greeting, quick actions, then to the end (1.2.53, 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-port/tab-port-home-top: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=44 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
HOME tab-port-top: greeting [text="Добър ден"] (Sofia 12 h → expected „Добър ден…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
CAP tablet-port/home-tab-port-gallery-section: targets=30 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=60 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Предстоящи събития
HOME gallery section (home-tab-port): header at y=431; nodes below it:  Начало , Каталог , Моето , Новини , Още , Всички снимки , Снимка 1 , Фотодокументална изложба ,
CAP tablet-port/tab-port-home-end: targets=27 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дъхът на спомените — том 3
HOME-END tab-port: 12 swipes in 65 s, uiautomator dump failures 0; last texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" ; front app
GFX home-scroll-tab-port frames=   76  janky=76 (100.00%)  p50=850ms p90=1500ms p95=1700ms p99=1950ms  slowUI=25 slowDraw=76 highInput=0
HOME tab-port: FATAL(any process)=0 of the app=0 ANR=0
## B2-tablet-port. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (home catalog)
WARN: tab bar not reached
REC an-refresh-home-tablet-port (emu): FRAMES: 199 recorded frames (0.00–8.15 s) → 246 frames at 30 fps
MOTION refresh-home-tablet-port: motion +1.70 … +1.70 s after the tap (0.00 s, 1 changed frames of 246; largest change 0.0 % of the screen; no scattered motion (0 frames with ≥ 12 cells, max 1)); picks [('25', '+1.70s'), ('mid', '+1.70s'), ('75', '+1.70s'), ('end', '+2.10s')]
B2-tablet-port home after the pull: front app; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Добави в календара" text="Напомни ми" text="Маршрут" text="Виж публикацията" 
REC an-refresh-catalog-tablet-port (emu): FRAMES: 194 recorded frames (0.00–8.17 s) → 246 frames at 30 fps
MOTION refresh-catalog-tablet-port: NO CHANGE after the tap (max 6 px)
B2-tablet-port catalog after the pull: front app; text="Джиан, Филип" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" 
B2-tablet-port: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33t_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33t_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 57 screens analysed, 0 dumps failed; totals MISSING=11 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=63
== MISSING: 7 distinct
   View@[329,1521][1207,1600]  [2 screens: r-my-land, r-my-land2]
   View@[329,1274][1041,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1073,1274][1785,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1817,1274][2528,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1273,1460][1676,1556]  [1 screens: r-gallery-land]
   View@[1700,1460][2102,1556]  [1 screens: r-gallery-land]
   View@[2126,1460][2528,1556]  [1 screens: r-gallery-land]
== SMALL: 15 distinct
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
   'Запази: Ден на четенето 2026 –'  [2 screens: r-article-land, r-article-land2]
   'Бевълстоук : Кн. 1 - 2, Куин, '  [1 screens: r-shelf-port]
   'Галерия Снимки от сайта'  [1 screens: r-settings-land]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 46 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 6 | Първи кадър: медиана 4552 мс, последен 3468 мс | Пълно показване: медиана 4902 мс, последно 4094 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 6" text="Първи кадър: медиана 4552 мс, последен 3468 мс" text="Пълно показване: медиана 4902 мс, последно 4094 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3881', '5353', '6646', '11905', '12354', '16812']): 3035 in 61 groups
    1023  W/Codec2Client: query -- param skipped: index = #.
     788  W/ColorUtils: expected specified color aspects (#:#:#:#)
     271  E/MediaCodec: Media Quality Service not found.
     271  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     271  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     218  W/HWUI: Image decoding logging dropped!
      15  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void pk#.l()(r#-map-id-#a#acfc#f#eef#e#ee
      10  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       7  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       7  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       7  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/HWUI: Unknown dataspace #
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       6  W/AMessage: failed to deliver message as target handler # is gone.
       5  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       5  W/AMessage: failed to post message as target looper for handler # is gone.
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#fd#a#
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       4  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       4  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@b#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@f#f#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@#adedb#
       3  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       3  W/g.chyavorec.app: Missing inline cache for void j#.u()
contact sheets: 47 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3881', '5353', '6646', '11905', '12354', '16812']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 170
   skipped-frames events=170 max=177 total=7934
== Davey: 691
   davey events=691 max=2899ms median=881ms
== NativeLink: 7
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w33u_26

```
part w33u_26; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
## U0. Install 1.2.52 (1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh
installed base: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182;  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1607 ms
## U1. On 1.2.52: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
CAP base/b-bell-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 28 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
CAP base/b-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.52: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP base/b-palette: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE on 1.2.52: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP base/b-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
STATE before: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE before: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 17 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.53 over 1.2.52, the first launch recorded (no card, no confetti expected)
adb install -r: Success; now:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
REC an-upgrade-first (dev): FRAMES: 89 recorded frames (0.00–11.91 s) → 361 frames at 30 fps
MOTION upgrade-first: motion +1.13 … +1.50 s after the tap (0.37 s, 4 changed frames of 361; largest change 70.7 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 90)); picks [('25', '+1.20s'), ('mid', '+1.30s'), ('75', '+1.40s'), ('end', '+1.90s')]
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 
CAP upgraded/u-01-first-screen: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
HOME upgraded: greeting [text="Добър ден"] (Sofia 12 h → expected „Добър ден…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7837
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 17 files
STATE after-open: app jobs in JobScheduler: 4 [JOB #u0a79/4: JOB #u0a79/5: JOB #u0a79/6: JOB #u0a79/7: ]
## U3. After the update: the bells, „Искам да прочета“, the palette, every tab
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.53: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-palette: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
CAP upgraded/u-tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=53 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## U4. A third book into „Искам да прочета“ after the update: the normal snackbar, NO first-book confetti
REC an-upgrade-want-third (dev): FRAMES: 23 recorded frames (0.00–6.02 s) → 183 frames at 30 fps
MOTION upgrade-want-third: motion +0.63 … +2.10 s after the tap (1.47 s, 15 changed frames of 183; largest change 11.7 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 18)); picks [('25', '+0.97s'), ('mid', '+1.33s'), ('75', '+1.73s'), ('end', '+2.50s')]
U4 snackbar [] (expected „Добавена…“, not „Първата ти книга…“)
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 17 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33u_26 (API 26, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w33u_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 15 screens analysed, 0 dumps failed; totals MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=13
== MISSING: 2 distinct
   View@[1045,222][1080,348]  [1 screens: u-tab-news]
   View@[42,231][1038,245]  [1 screens: u-tab-more]
== SMALL: 8 distinct
   'Всички'  [4 screens: b-home, u-01-first-screen, u-tab-home, u-tab-news]
   'Виж публикацията'  [2 screens: b-bell-ignazhden, u-leaf-ignazhden]
   'Сезонни украси'  [2 screens: b-palette, u-palette]
   'Известия'  [1 screens: u-tab-my]
   'Библиотека'  [1 screens: u-tab-news]
   'Народен обичай'  [1 screens: u-tab-news]
   '15 Жан-Батист Молиер 405 г. от'  [1 screens: u-tab-news]
   ''  [1 screens: u-tab-more]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: няма | Първи старт след обновяването | Първи кадър 1036 мс, пълно показване 1217 мс | Студен старт · 1 | Първи кадър: медиана 1003 мс, последен 1003 мс | Пълно показване: медиана 1335 мс, последно 1335 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1036 мс, пълно показване 1217 мс" text="Студен старт · 1" text="Първи кадър: медиана 1003 мс, последен 1003 мс" text="Пълно показв
APP W/E lines (pids ['5547', '7837', '9940']): 14 in 6 groups
       3  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       3  E/ResourceType: Style contains key with bad entry: #
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#bf#-a#-#a#-#-#a#b#, generation=#)
       1  W/ImageReader_JNI: Unable to acquire a buffer item, very likely client tried to acquire more than maxImages buffers
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5547', '7837', '9940']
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

## w33u_36x

```
part w33u_36x; APK: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
base APK: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.53 531f9d4 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5137889 bytes
installed:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## U0. Install 1.2.52 (1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh
installed base: 1.2.52 7b8eaa6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001200; update manifest: the real one (releases/latest) size 5083182;  versionCode=2001200 minSdk=26 targetSdk=37  versionName=1.2.52 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5082 ms
## U1. On 1.2.52: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 28 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
CAP base/b-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.52: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP base/b-palette: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE on 1.2.52: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP base/b-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
STATE before: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE before: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.53 over 1.2.52, the first launch recorded (no card, no confetti expected)
adb install -r: Success; now:  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
REC an-upgrade-first (emu): FRAMES: 139 recorded frames (0.00–11.81 s) → 356 frames at 30 fps
MOTION upgrade-first: motion +3.77 … +5.00 s after the tap (1.23 s, 7 changed frames of 356; largest change 87.9 % of the screen; CONFETTI-LIKE (5 frames with ≥ 12 scattered cells, max 126)); picks [('25', '+4.07s'), ('mid', '+4.37s'), ('75', '+4.67s'), ('end', '+5.40s')]
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър ден" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 
CAP upgraded/u-01-first-screen: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
HOME upgraded: greeting [text="Добър ден"] (Sofia 12 h → expected „Добър ден…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7776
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
WANT list on 1.2.53: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-palette: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
CAP upgraded/u-tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър ден · Лента за търсене · Търси книга, новина, събитие
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=51 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Стани член · Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
## U4. A third book into „Искам да прочета“ after the update: the normal snackbar, NO first-book confetti
REC an-upgrade-want-third (emu): FRAMES: 138 recorded frames (0.00–8.29 s) → 250 frames at 30 fps
MOTION upgrade-want-third: motion +1.20 … +3.17 s after the tap (1.97 s, 7 changed frames of 250; largest change 11.7 % of the screen; CONFETTI-LIKE (4 frames with ≥ 12 scattered cells, max 38)); picks [('25', '+1.67s'), ('mid', '+2.17s'), ('75', '+2.67s'), ('end', '+3.57s')]
U4 snackbar [] (expected „Добавена…“, not „Първата ти книга…“)
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w33u_36x (API 36, 1.2.53): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w33u_36x app FATAL blocks: 0; ANR of the app: 0
12-18 10:03:06.307   647  2631 E ActivityManager: ANR in com.google.android.gms.persistent
12-18 10:03:06.307   647  2631 E ActivityManager: PID: 1331
12-18 10:03:06.307   647  2631 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 15 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5
== MISSING: 0 distinct
== SMALL: 3 distinct
   'Всички'  [3 screens: b-home, u-01-first-screen, u-tab-home]
   'Известия'  [1 screens: u-tab-my]
   'Стани член Заявление · 2,00 € '  [1 screens: u-tab-more]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Първи старт след обновяването | Първи кадър 6261 мс, пълно показване 7357 мс | Студен старт · 1 | Първи кадър: медиана 2108 мс, последен 2108 мс | Пълно показване: медиана 2656 мс, последно 2656 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 6261 мс, пълно показване 7357 мс" text="Студен старт · 1" text="Първи кадър: медиана 2108 мс, последен 2108 мс" text="Пълно показв
APP W/E lines (pids ['4067', '7776', '9840']): 234 in 21 groups
      71  W/Codec2Client: query -- param skipped: index = #.
      53  W/ColorUtils: expected specified color aspects (#:#:#:#)
      21  W/HWUI: Image decoding logging dropped!
      18  E/MediaCodec: Media Quality Service not found.
      18  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      18  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zc#@#ef#c
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@f#a#b
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#fa#d#-#-#e#-#b#-eb#cc#c#b#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object u#.t(java.lang.Object)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=sd#@cf#
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4067', '7776', '9840']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 24
   skipped-frames events=24 max=104 total=1115
== Davey: 84
   davey events=84 max=3564ms median=812ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

