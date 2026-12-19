# Check of the 1.2.54 candidate dd9c0a61 (wave34/integ) against 1.2.53 (main 0fe631d4)

## Results (pass / fail, with the evidence)

Runs (debug/w30-check): **50380980440** (run 1, candidate 49cb38b1, all 16 parts; `w34bd_36x` and `w34bm_36x` are
from it), **50398684632** (run 2, candidate **dd9c0a61** with the membership card: A, C, D, the reader parts,
`w34bl_26`, `w34bl_36x`, `w34bn_36x`, control `w34x_36x`), **50453177534** (run 3, `w34o_36x`: owner candidates by
burst screenshots), **50456324585** (run 4, `w34p_36x`: the year story and a renewal by burst screenshots).
50398117375 and 50456235211 were cancelled before the emulators (harness changes), so they hold no parts. Each folder
holds the last run of that part. Per recording: `sheets/<name>.jpg` (contact sheet, ~2 frames/s + the frames of the
motion) and picks in `shots/anim/` (1/3 size); the burst candidates of runs 3–4 were deleted after the owner set was
chosen (they are in the history of this branch).

| part | result | evidence |
|---|---|---|
| A crash crawl (API 26, 36, tablet) | **PASS** — 0 app FATAL, 0 app ANR in all 19 parts (both candidates) | `w34f_26`, `w34f_36x` (16 new screens each turned to landscape and back, then the older crawl), `w34t_36x` (1600x2560 landscape, 10 screens turned, every main screen rotated), `w34r_26` (8 reader screens turned); the only ANRs: com.google.android.gms.persistent (`w34c_36x`, `w34f_36x` run 1) |
| B animations play | **PASS — all 15** (light, dark, Нощ, Нощ dark, API 26, tablet) | list below |
| B reduced motion | **PASS** — static final frames (the Lottie view appears in its rest frame, no motion) | `w34bm_36x`, `w34rm_36x` sheets |
| C cold start | **PASS** — no regression on dd9c0a61 | `w34c_36x/cs-summary.txt` |
| D upgrade 1.2.53 → 1.2.54 | **PASS** — no unexpected celebration, state kept | `w34u_36x`, `w34d_26`, `w34d_36x` |
| E APK size | +106 186 B (+103.7 KiB, +2.06 %) on dd9c0a61 (49cb38b1: +55 778 B, +1.08 %) | `size/apk-delta.txt` |
| F owner screenshots | 26 phone-light + 10 Нощ | list below |
| M membership card (dd9c0a61) | **PASS** for the tile and the sign-in screen; **NOTE**: the one sign-in attempt showed the generic error, not „…още не е включена“ | `w34f_36x/summary.txt` (`MEMBER-crawl`), owner 60 / 61 |
| X control (date jump) | **PASS** — the frame of Начало during the splash after a date jump is the same on 1.2.53 | `w34x_36x/sheets/season-*-base|new.jpg` |

### B — each animation (API 36 light unless noted)
1. **Season scene** — PASS: autumn 18.11.2026, winter 18.12.2026, spring 15.04.2027, summer 8.07.2027 (ordinary days without a name day), each in light / dark / Нощ / Нощ dark (winter, summer) / reduced / API 26 / tablet. Sunflowers **yellow in every palette** (scene box of the final frame: yellow 3.7 % light, 3.3 % dark, 3.4 % Нощ, 2.8 % Нощ dark, 3.6 % reduced, tablet screenshot `w34t_36x/shots/anim/season-summer-tablet-screen.jpg`). Never with an ornament: on the holidays the holiday art takes the place. 1.2.53 shows no scene (`w34x_36x`). ≥ 900 ms: the scene was never drawn before Начало itself; the measured gap from „header icon final“ to the scene (0.05–3.4 s, `SCENE … SCENEAT`) is not a reliable first-frame measure on this emulator (the app's first frame is under the splash exit) — **not contradicted, not measurable exactly**.
2. **Holidays** — PASS: 3.03 tricolor (red + green), 1.03 Пижо и Пенда, 6.05 Гергьовден („Честит Гергьовден!“, green), 24.06 Еньовден, 1.11 Будители, 6.12 Никулден; 6.05.2040 (Easter on Гергьовден) → „Христос воскресе!“ and the red egg — Easter wins. API 26 run 2 (dates set in UTC): all six holiday greetings shown.
3. **Chitalishte birthday** 17.12.2026 — PASS: „Честит рожден ден, читалище!“, „навършва 104 години“, quill writes „1922“ + candle (owner `2-birthday`); „На този ден“ hidden that day, shown on 17.03.2027 (`ONTHISDAY`).
4. **Name day** — PASS (devstamp; the demo reader is renamed „Тихомир Демо Читател“ in the test build — „Демо“ has no name day): on 4.01.2027 the geranium posy opens with „Честит имен ден, Тихомир!“, again / after a restart it stands still (CelebrationStore `nameday:2027-01-04`), none on 5.01 and on the real date (`w34r_36x/sheets/nameday-*`, `NAMEDAY-*`).
5. **Streak кандило** — PASS: „6 седмици поред“ with the flame; a reader with no book returned in the last 21 days: no line (`STREAK-* no-streak reader`).
6. **Reading tree** — PASS: slide „Читателското ти дръвче … 30 листа“, the sapling grows (`w34p_36x`, owner `52b` / `52`); reduced: the grown tree at once.
7. **Bookworm** — PASS: Home „За теб“, History „Подобни книги“, „Изненадай ме“ („Предложение“); header height unchanged: „За теб“ text 70 px, next node 42 px below on both 1.2.53 and 1.2.54 (`CX … HOME „За теб“`, run 1).
8. **Hold ribbon** — PASS (devDebug demo only, never a real hold): snackbar „Заявката е изпратена…“ with the ribbon and the „Заявена“ notice; reopened after 35 s — the tied bow, no replay.
9. **Renewal clock** — PASS (devDebug demo only; the test patch confirms the demo renewal at once — the stock demo answers „pending“, which shows the check mark): „Удължено до 04.01.2027“ with the clock / calendar.
10. **Quiz** — PASS: kaval on „Вярно!“, jug on „Не точно“, wreath for 1/5 without gold, gold wreath at 5/5.
11. **Newspaper press** — PASS: the press only while the article downloads (~0.5 s on CI; ~5 s with the app's connections held); a cached article opens with no added delay: page label after 2.66–2.83 s on 1.2.54 vs 2.73–2.89 s on 1.2.53 (dump polling floor, `CX`).
12. **Timeline quill** — PASS: years written as the medallions scroll in; scrolling not worse than 1.2.53 (gfxinfo p50 150 ms on both — software GPU, `CX … TIMELINE`).
13. **Onboarding** — PASS: door / book / horo on pages 1–3 after `pm clear` (all configs, API 26).
14. **Join heart** — PASS: handshake → shevitsa heart and „Всичко е попълнено — остава само да натиснеш „Изпрати заявлението““ when the consent is ticked last; gone when unticked. Airplane mode on, „Изпрати“ never tapped.
15. **Embroidery knot** — PASS: needle ties the knot badge after „Шевицата е запазена“.

### C — cold start (API 36, TotalTime of `am start -W`, ms, 20 per build and mode, 8 alternating rounds)
| run | 1.2.53 installed | 1.2.54 installed | 1.2.53 speed-profile | 1.2.54 speed-profile |
|---|---|---|---|---|
| run 2 (dd9c0a61) | 2287 | 2099 | 2018 | 1972 |
| run 1 (49cb38b1) | 2930 | 2922 | 2579 | 2780 |
Onboarding first page on a fresh install (`pm clear`, 10 per build): TotalTime 2090 → 2252 ms (run 1: 3222 → 2826 — no
consistent difference), page 1 in a dump 7.36 → 6.85 s (run 1: 12.3 → 9.8 s).

### D — upgrade (dd9c0a61)
Release with guest data: bells Игнажден + Силивистри SET, want list and Шевица kept, no intro, no celebration.
devDebug with the demo reader signed in (API 26, 36): still signed in, no name-day greeting on the real date (18.12),
streak kept, bell / want list / Шевица kept; on 4.01.2027 the posy once, static after a restart; sign out / in OK.

### M — membership card (dd9c0a61)
„Моето“ › „Читалището“ › „Членска карта“ (guest: „Вход с членски номер и ПИН“) → „Електронна членска карта“ with the
two fields; turned to landscape and back on API 26 and 36, 0 crashes. Tablet: the tile was not reached by the script
(not tested there). The single sign-in attempt of the whole check (`w34f_36x`, number 1, PIN 000000) answered
**„Временно не можем да заредим данните. Опитай отново след малко“** — not „Електронната членска карта още не е
включена“ (shown only for HTTP 503). At the time of writing GET `/api/members/yavorec/v1/me/card` without a token
answers 401 JSON, so the bridge's login probably answered something other than 503 (5xx / timeout); worth checking
which. The release screens are FLAG_SECURE (the attempt screenshot is black); owner 60 / 61 are from the devstamp build.

### F — owner screenshots
`w34bl_36x/shots/owner/phone-light/`: 01–04 seasons, 1-holiday-tricolor, 1-holiday-martenitsa, 2-birthday,
30–32 onboarding, 40-quiz-kaval, 41-quiz-jug, 42-quiz-wreath-gold, 43-newspaper-press, 44-timeline-quill,
45-join-heart, 46-embroidery-knot, 47-bookworm-home. `w34r_36x/shots/owner/phone-light/`: 50-nameday-geranium,
51-streak-kandilo, 52-reading-tree, 52b-reading-tree-growing, 53-hold-ribbon, 54-renew-clock, 60-member-tile,
61-member-signin. Нощ: `w34bn_36x/shots/owner/phone-night/` 02-season-winter, 04-season-summer, 1-holiday-tricolor,
2-birthday, 40-quiz-kaval, 41-quiz-jug, 44-timeline-quill, 45-join-heart; `w34rn_36x/shots/owner/phone-night/`
51-streak-kandilo; Нощ dark `w34bn_36x/shots/owner/phone-night-dark/45-join-heart`. Chosen by hand: 04, 30, 47, 50,
52, 54 from the burst screenshots of runs 3–4.

### Harness notes
Run 1's motion analysis started at a ripple right after the tap (most `MOTION` lines of run 1 say ~0.05 s) — the
contact sheets are the evidence there. On API 26 a summer-time date was refused by `date` (run 1 `w34bl_26`: April–
October dates stayed on 18.12); run 2 sets the dates in UTC.

TEMPORARY check on debug/w30-check of the 1.2.54 candidate (wave34/integ) against release 1.2.53 (main 0fe631d4). Run 1
(50380980440) tested 49cb38b1; run 2 tests dd9c0a61 (the same plus the membership card, stage 1) for A, C, D, the reader
parts, w34bl_26 and the control w34x_36x — the guest B parts on API 36 are from run 1 (no animation changed since). Built as prodRelease (minified) x86_64 with a throwaway key, package org.chyavorec.app, versionCode 2001400
(1.2.53: 2001300, the same key). Reader parts: devDebug (org.chyavorec.app.dev) with `w34-devstamp.py` — test only, the
reader services are the local demo: the demo reader is renamed „Тихомир Демо Читател“ (the stock „Демо Читател“ has no
name day; Тихомир — 4 January), no FLAG_SECURE (the emulator recorder blacks out secure windows); devstamp also confirms
a demo renewal at once (otherwise the snackbar shows the „pending“ check mark, not the clock) and has flag files (no
streak, return, no loans, no messages). The upgrade with the reader uses devDebug 1.2.53 / 1.2.54 with `--nosecure`
(the same name). pixel_6 1080x2400 at 420 dpi, Bulgarian. No app code is changed. Nothing reaches the library: holds
and renewals only in the devDebug demo build with the demo reader signed in (checked before each tap); the join form is
filled in airplane mode and „Изпрати заявлението“ is never tapped.

Recordings: API 36 with the emulator's recorder, API 26 with screenrecord; frames at 20 fps. `MOTION` lines: the motion
after the action (changed pixels, 270x600 grey; "in the box" — the small Lottie view alone); picks `-25 / -mid / -75 /
-end` (+ `-atN` = N s after the start of the motion) at 1/3 size in `shots/anim/`, one contact sheet per recording in
`sheets/`. Reduced motion (animator scales 0): `→ STILL` = the final frame within 0.4 s. `SCENEAT` (season scene /
holiday ornament on a cold start): when the header is first drawn and when the scene box first changes (expected ≥ 0.9 s
later), with the colours of the final scene (the sunflowers yellow in every palette). Owner screenshots (full size, the
curated set): `shots/owner/phone-light/` (w34bl_36x, w34r_36x), `shots/owner/phone-night/` (w34bn_36x, w34rn_36x),
`phone-night-dark/`.

- A `w34f_26` / `w34f_36x` — every wave 34 screen (Home „За теб“, „Изненадай ме“, the quiz, the newspaper, the
  timeline, the join form, the embroidery, the dates, the onboarding), each turned to landscape and back, then the older
  crawl; `w34t_36x` — the same on a 1600x2560 / 320 dpi tablet in landscape, rotation of every main screen, portrait.
  The reader screens (name day, streak, tree, hold, renewal, History) are crawled in the reader parts (`w34r_26` turns
  each to landscape and back).
- B guest `w34bl_36x` (Яворец light, owner set) / `w34bd_36x` (dark) / `w34bn_36x` (Нощ light, owner set, then Нощ
  dark) / `w34bm_36x` (reduced motion) / `w34bl_26`: the season scene on 18.11.2026 (autumn), 18.12.2026 (winter),
  15.04.2027 (spring), 8.07.2027 (summer) — ordinary days without a name day; the holidays 3.03, 1.03, 6.05, 24.06 2027,
  1.11, 6.12 2026; the birthday 17.12.2026 (and „На този ден“ hidden; shown on 17.03.2027); 6.05.2040 (Easter on
  Гергьовден) — a cold start recorded for 20 s each. Then the bookworm (Home „За теб“, „Изненадай ме“), the quiz (pass 1:
  the first answers — kaval / jug, the result wreath; pass 2: all right — the gold wreath), the newspaper (first open —
  the press; the cached article reopened 3× and timed; a second article with the app's connections held 5 s), the
  timeline (4 swipes, jank), the join heart (the consent ticked last), the embroidery knot, the onboarding (pm clear).
- B reader `w34r_36x` (light, then dark from a cleared app) / `w34rn_36x` (Нощ, then Нощ dark) / `w34rm_36x` (reduced)
  / `w34r_26`: the name day (date → 4.01.2027: the posy once; „Моето“ again and after a restart — static; 5.01 and today
  — none), the streak flame (and none with the no-streak flag), the tree slide, a hold (ribbon, reopened after 35 s —
  the tied bow), a renewal (clock + calendar), the bookworm by „Подобни книги“.
- C `w34c_36x` — cold start TotalTime (`am start -W`), 1.2.53 and 1.2.54 alternately in 8 rounds (each a fresh install,
  5 cold starts as installed + 5 after speed-profile) = 20 + 20 per build and mode; after rounds base-1 / new-1 the
  cached newspaper article (3 reopenings), the timeline jank (2 × 6 swipes) and the „За теб“ header geometry; the
  onboarding's first page on a fresh install (pm clear): TotalTime and the first dump with page 1, 10 per build.
- D `w34u_36x` — 1.2.53 (release) with bells, „Искам да прочета“ and Шевица, `adb install -r` of 1.2.54, the first
  launch recorded, data after it. `w34d_26` / `w34d_36x` — devDebug 1.2.53 with the demo reader signed in → 1.2.54:
  „Моето“ on the real date (no name day greeting expected), the data, then the name day on 4.01.2027 (once).
- M (run 2) — „Моето“ › „Читалището“ › „Членска карта“: the tile and the member sign-in screen in every crawl (with
  rotation) and the owner shots (`60-member-tile`, `61-member-signin`, devstamp build — the release build's screens are
  FLAG_SECURE); ONE sign-in attempt in the whole run, in `w34f_36x`, with the dummy number 1 / PIN 000000 (the bridge on
  chyavorec.org answers 503 → „Електронната членска карта още не е включена“ expected).
- X `w34x_36x` (run 2) — control: a cold start after the device date is moved, 1.2.53 against 1.2.54, recorded.
- E — `size/apk-delta.txt` (publish step): the two release builds by group; without lib/x86_64 = the shipped ABIs.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 50456324585 @ cd522cd). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w34bd_36x | COMPLETE; part=w34bd_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34bl_26 | COMPLETE; part=w34bl_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w34bl_36x | COMPLETE; part=w34bl_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34bm_36x | COMPLETE; part=w34bm_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34bn_36x | COMPLETE; part=w34bn_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34c_36x | COMPLETE; part=w34c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34d_26 | COMPLETE; part=w34d_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w34d_36x | COMPLETE; part=w34d_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34f_26 | COMPLETE; part=w34f_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w34f_36x | COMPLETE; part=w34f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34o_36x | COMPLETE; part=w34o_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34p_36x | COMPLETE; part=w34p_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34r_26 | COMPLETE; part=w34r_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w34r_36x | COMPLETE; part=w34r_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34rm_36x | COMPLETE; part=w34rm_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34rn_36x | COMPLETE; part=w34rn_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34t_36x | COMPLETE; part=w34t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34u_36x | COMPLETE; part=w34u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34x_36x | COMPLETE; part=w34x_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest)
devDebug 1.2.53 0fe631d (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, w34-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.54 dd9c0a6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.54 dd9c0a6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE))
1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest)
app-base.apk 5143193 bytes
app-dev-base.apk 31468995 bytes
app-dev-ns.apk 31733618 bytes
app-devstamp.apk 31733618 bytes
app.apk 5249379 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4310828 | 8398452
res | 487534 | 1394878
resources.arsc | 366660 | 366660
assets/dexopt | 23470 | 23470
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5793 | 25780
META-INF | 847 | 1288
TOTAL (entries) | 5217123 | 10261472

### APK size, 1.2.54 against 1.2.53 (same build setup)

group | 1.2.53 (bytes, compressed) | 1.2.54 | delta
---|---|---|---
dex | 4254709 | 4310828 | +56119
res (other) | 455274 | 487534 | +32260
resources.arsc | 351884 | 366660 | +14776
assets | 22985 | 23470 | +485
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5793 | 5793 | +0
META-INF | 846 | 847 | +1
APK file | 5143193 | 5249379 | +106186 (+103.7 KiB, +2.06 %)
without lib/x86_64 (the shipped ABIs) | | | +106186 (+103.7 KiB)

res/raw: 1.2.53 0 entries, 0 B compressed; 1.2.54 0 entries, 0 B compressed (+0 B; R8 renames resources)

## w34bd_36x

```
part w34bd_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 5689 ms
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## B0-dark. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0
## B-season-dark. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:36 EET
TZ: Fri 2026-12-18 22:36:28 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026
REC an-season-autumn-dark (emu): FRAMES: 246 recorded frames (0.00–20.36 s) → 408 frames at 20 fps
MOTION season-autumn-dark: motion +0.35 … +1.30 s after the tap (0.95 s, 4 changed frames of 408; largest change 6.0 % of the screen); picks [('25', '+0.55s'), ('mid', '+0.80s'), ('75', '+1.05s'), ('end', '+1.70s'), ('at3', '+3.35s'), ('at5', '+5.35s'), ('at7', '+7.35s'), ('at9', '+9.35s'), ('at11', '+11.35s')]; sheet 55 frames
SCENE season-autumn-dark: SCENEAT header +11.15 s, scene +11.65 s, delay 0.50 s (expected ≥ 0.9 s); final scene ink 7.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-autumn-dark colours: final frame, scene box: yellow 0.9 %, red 0.1 %, green 0.0 %
DATE season-autumn-dark (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:00 UTC
device date now: Fri Dec 18 20:37:30 UTC 2026
B-season-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-season-dark. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:38 EET
TZ: Fri 2026-12-18 22:38:09 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026
REC an-season-winter-dark (emu): FRAMES: 245 recorded frames (0.00–20.15 s) → 404 frames at 20 fps
MOTION season-winter-dark: motion -0.05 … +3.80 s after the tap (3.85 s, 12 changed frames of 404; largest change 65.9 % of the screen); picks [('25', '+0.90s'), ('mid', '+1.85s'), ('75', '+2.80s'), ('end', '+4.20s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 52 frames
SCENE season-winter-dark: SCENEAT header +9.10 s, scene +10.10 s, delay 1.00 s (expected ≥ 0.9 s); final scene ink 17.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-winter-dark colours: final frame, scene box: yellow 1.2 %, red 0.0 %, green 0.0 %
DATE season-winter-dark (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк 
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:00 UTC
device date now: Fri Dec 18 20:39:10 UTC 2026
B-season-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-season-dark. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:39 EET
TZ: Fri 2026-12-18 22:39:48 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027
REC an-season-spring-dark (emu): FRAMES: 251 recorded frames (0.00–20.28 s) → 407 frames at 20 fps
MOTION season-spring-dark: motion +0.10 … +3.50 s after the tap (3.40 s, 9 changed frames of 407; largest change 32.5 % of the screen); picks [('25', '+0.95s'), ('mid', '+1.80s'), ('75', '+2.65s'), ('end', '+3.90s'), ('at3', '+3.10s'), ('at5', '+5.10s'), ('at7', '+7.10s'), ('at9', '+9.10s'), ('at11', '+11.10s')]; sheet 52 frames
SCENE season-spring-dark: SCENEAT header +8.10 s, scene +11.35 s, delay 3.25 s (expected ≥ 0.9 s); final scene ink 15.1 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-spring-dark colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 6.2 %
DATE season-spring-dark (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-04-15 07:00 UTC
device date now: Fri Dec 18 20:40:49 UTC 2026
B-season-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-season-dark. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:41 EET
TZ: Fri 2026-12-18 22:41:28 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027
REC an-season-summer-dark (emu): FRAMES: 250 recorded frames (0.00–20.05 s) → 402 frames at 20 fps
MOTION season-summer-dark: motion +0.25 … +1.80 s after the tap (1.55 s, 6 changed frames of 402; largest change 13.8 % of the screen); picks [('25', '+0.60s'), ('mid', '+1.00s'), ('75', '+1.40s'), ('end', '+2.20s'), ('at3', '+3.25s'), ('at5', '+5.25s'), ('at7', '+7.25s'), ('at9', '+9.25s'), ('at11', '+11.25s')]; sheet 53 frames
SCENE season-summer-dark: SCENEAT header +7.45 s, scene +10.80 s, delay 3.35 s (expected ≥ 0.9 s); final scene ink 13.4 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-summer-dark colours: final frame, scene box: yellow 3.3 %, red 0.0 %, green 3.8 %
DATE season-summer-dark (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 20:42:28 UTC 2026
B-season-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-dark. Home after a cold start on: 030310002027.00:tricolor 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:43 EET
TZ: Fri 2026-12-18 22:43:07 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027
REC an-holiday-tricolor-dark (emu): FRAMES: 242 recorded frames (0.00–20.27 s) → 406 frames at 20 fps
MOTION holiday-tricolor-dark: motion -0.05 … +1.40 s after the tap (1.45 s, 5 changed frames of 406; largest change 60.6 % of the screen); picks [('25', '+0.30s'), ('mid', '+0.65s'), ('75', '+1.00s'), ('end', '+1.80s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
SCENE holiday-tricolor-dark: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-tricolor-dark colours: final frame, scene box: yellow 0.2 %, red 0.0 %, green 9.1 %
DATE holiday-tricolor-dark (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Sun Dec  6 10:00:02 EET 2026
REC an-holiday-nikulden-dark (emu): FRAMES: 233 recorded frames (0.00–20.01 s) → 401 frames at 20 fps
MOTION holiday-nikulden-dark: motion +0.15 … +3.50 s after the tap (3.35 s, 9 changed frames of 401; largest change 74.0 % of the screen); picks [('25', '+0.95s'), ('mid', '+1.80s'), ('75', '+2.65s'), ('end', '+3.90s'), ('at3', '+3.15s'), ('at5', '+5.15s'), ('at7', '+7.15s'), ('at9', '+9.15s'), ('at11', '+11.15s')]; sheet 54 frames
SCENE holiday-nikulden-dark: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-nikulden-dark colours: final frame, scene box: yellow 1.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-dark (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:00 UTC
device date now: Fri Dec 18 20:44:59 UTC 2026
B-holiday-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-dark. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:45 EET
TZ: Fri 2026-12-18 22:45:39 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-dark (emu): FRAMES: 235 recorded frames (0.00–20.08 s) → 402 frames at 20 fps
MOTION birthday-birthday-dark: motion +0.00 … +1.45 s after the tap (1.45 s, 5 changed frames of 402; largest change 36.6 % of the screen); picks [('25', '+0.35s'), ('mid', '+0.70s'), ('75', '+1.05s'), ('end', '+1.85s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 52 frames
SCENE birthday-birthday-dark: SCENEAT header +8.55 s, scene +9.10 s, delay 0.55 s (expected ≥ 0.9 s); final scene ink 20.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE birthday-birthday-dark colours: final frame, scene box: yellow 1.2 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-dark (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY dark: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY dark: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 20:46:46 UTC 2026
B-birthday-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-dark. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-dark: „За теб“ after 5 swipes; HDR 'За теб': text 1949..2019 (h 70 px), next node top 2061 (gap 42 px)
REC an-worm-home-dark (emu): FRAMES: 76 recorded frames (0.01–8.32 s) → 167 frames at 20 fps
MOTION worm-home-dark: motion +0.21 … +7.86 s after the tap (7.65 s, 24 changed frames of 167; largest change 4.6 % of the screen); picks [('25', '+2.11s'), ('mid', '+4.01s'), ('75', '+5.91s'), ('end', '+8.01s'), ('at0.8', '+1.01s'), ('at1.2', '+1.41s'), ('at1.8', '+2.01s'), ('at2.5', '+2.71s')]; sheet 29 frames
WORM-dark after: HDR 'За теб': not on the screen
## B-surprise-dark. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-dark (emu): FRAMES: 128 recorded frames (0.00–10.34 s) → 208 frames at 20 fps
MOTION worm-surprise-dark: motion +2.85 … +6.05 s after the tap (3.20 s, 7 changed frames of 208; largest change 34.0 % of the screen); picks [('25', '+3.65s'), ('mid', '+4.45s'), ('75', '+5.25s'), ('end', '+6.45s'), ('at2', '+4.85s'), ('at3', '+5.85s'), ('at4', '+6.85s')]; sheet 33 frames
SURPRISE-dark: text="Още една" text="Към книгата" 
## B-quiz-dark. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-dark (emu): FRAMES: 124 recorded frames (0.00–6.24 s) → 126 frames at 20 fps
MOTION quiz-q1-dark: motion +1.45 … +2.95 s after the tap (1.50 s, 7 changed frames of 126; largest change 7.3 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.20s'), ('75', '+2.55s'), ('end', '+3.35s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 25 frames
QUIZ-dark q1: RIGHT (recording quiz-q1-dark: kaval expected)
REC an-quiz-q2-dark (emu): FRAMES: 120 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION quiz-q2-dark: motion +1.50 … +3.80 s after the tap (2.30 s, 7 changed frames of 125; largest change 9.4 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.65s'), ('75', '+3.20s'), ('end', '+4.20s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 25 frames
QUIZ-dark q2: WRONG (recording quiz-q2-dark: jug expected)
REC an-quiz-q3-dark (emu): FRAMES: 124 recorded frames (0.00–6.22 s) → 125 frames at 20 fps
MOTION quiz-q3-dark: motion +1.60 … +2.90 s after the tap (1.30 s, 6 changed frames of 125; largest change 7.8 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.25s'), ('75', '+2.55s'), ('end', '+3.30s'), ('at0.5', '+2.10s'), ('at1.0', '+2.60s')]; sheet 24 frames
QUIZ-dark q3: WRONG (recording quiz-q3-dark: jug expected)
REC an-quiz-q4-dark (emu): FRAMES: 124 recorded frames (0.00–6.25 s) → 126 frames at 20 fps
MOTION quiz-q4-dark: motion +1.50 … +2.70 s after the tap (1.20 s, 5 changed frames of 126; largest change 9.8 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.10s'), ('75', '+2.40s'), ('end', '+3.10s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 26 frames
QUIZ-dark q4: WRONG (recording quiz-q4-dark: jug expected)
REC an-quiz-q5-dark (emu): FRAMES: 121 recorded frames (0.00–6.21 s) → 125 frames at 20 fps
MOTION quiz-q5-dark: motion +1.45 … +4.05 s after the tap (2.60 s, 6 changed frames of 125; largest change 10.1 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.75s'), ('75', '+3.40s'), ('end', '+4.45s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 25 frames
QUIZ-dark q5: WRONG (recording quiz-q5-dark: jug expected)
REC an-quiz-result-partial-dark (emu): FRAMES: 202 recorded frames (0.00–9.30 s) → 187 frames at 20 fps
MOTION quiz-result-partial-dark: motion +2.10 … +3.20 s after the tap (1.10 s, 3 changed frames of 187; largest change 28.8 % of the screen); picks [('25', '+2.35s'), ('mid', '+2.65s'), ('75', '+2.90s'), ('end', '+3.60s'), ('at0.8', '+2.90s'), ('at1.5', '+3.60s')]; sheet 31 frames
QUIZ-dark result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-dark answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
REC an-quiz-right-dark (emu): FRAMES: 124 recorded frames (0.00–6.26 s) → 126 frames at 20 fps
MOTION quiz-right-dark: motion +1.50 … +3.05 s after the tap (1.55 s, 7 changed frames of 126; largest change 7.3 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.25s'), ('75', '+2.65s'), ('end', '+3.45s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 24 frames
QUIZ-dark pass 2 q1: RIGHT
QUIZ-dark pass 2 q2: RIGHT
QUIZ-dark pass 2 q3: RIGHT
QUIZ-dark pass 2 q4: RIGHT
QUIZ-dark pass 2 q5: RIGHT
REC an-quiz-result-full-dark (emu): FRAMES: 219 recorded frames (0.00–10.32 s) → 207 frames at 20 fps
MOTION quiz-result-full-dark: motion +2.05 … +3.85 s after the tap (1.80 s, 7 changed frames of 207; largest change 27.2 % of the screen); picks [('25', '+2.50s'), ('mid', '+2.95s'), ('75', '+3.40s'), ('end', '+4.25s'), ('at0.8', '+2.85s'), ('at1.5', '+3.55s'), ('at2.5', '+4.55s')]; sheet 35 frames
QUIZ-dark result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-np-dark. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-dark (emu): FRAMES: 271 recorded frames (0.00–12.36 s) → 248 frames at 20 fps
MOTION np-press-dark: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 248; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at0.5', '+0.95s'), ('at1.0', '+1.45s'), ('at1.5', '+1.95s')]; sheet 33 frames
NP-dark first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-dark CACHED article reopened: page label after [ 2667 2810 2788 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-dark (emu): FRAMES: 126 recorded frames (0.00–6.21 s) → 125 frames at 20 fps
MOTION np-cached-dark: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 125; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s')]; sheet 21 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-dark (emu): FRAMES: 251 recorded frames (0.00–14.13 s) → 283 frames at 20 fps
MOTION np-press-slow-dark: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 283; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at1', '+1.45s'), ('at2', '+2.45s'), ('at3', '+3.45s'), ('at5', '+5.45s'), ('at6', '+6.45s')]; sheet 37 frames
NP-dark second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-dark. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-dark (emu): FRAMES: 162 recorded frames (0.00–12.28 s) → 246 frames at 20 fps
MOTION tl-dark: motion +1.50 … +3.25 s after the tap (1.75 s, 7 changed frames of 246; largest change 25.4 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.35s'), ('75', '+2.80s'), ('end', '+3.65s'), ('at0.9', '+2.40s'), ('at1.3', '+2.80s'), ('at2.2', '+3.70s')]; sheet 38 frames
TIMELINE-dark jank (4 recorded swipes): frames 47, janky 47 (100.00%), p50 600ms, p90 750ms, p95 750ms, p99 900ms, slow UI thread 33
## B-join-dark. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-dark before: consent [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line absent
REC an-join-heart-dark (emu): FRAMES: 161 recorded frames (0.00–9.25 s) → 186 frames at 20 fps
MOTION join-heart-dark: motion +1.45 … +4.15 s after the tap (2.70 s, 10 changed frames of 186; largest change 19.9 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.80s'), ('75', '+3.45s'), ('end', '+4.55s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.45s')]; sheet 32 frames
JOIN-dark after the consent tap: consent [checkable=true checked=true bounds=[42,1445][1038,1709]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-dark consent unticked again: [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line hidden
JOIN-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-dark. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-dark: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-dark (emu): FRAMES: 145 recorded frames (0.00–8.33 s) → 167 frames at 20 fps
MOTION emb-knot-dark: motion +2.25 … +4.00 s after the tap (1.75 s, 8 changed frames of 167; largest change 7.1 % of the screen); in the box 42 317 1038 1313: changes +2.45 … +6.50 s (8 changed frames, 4.05 s); picks [('25', '+2.65s'), ('mid', '+3.10s'), ('75', '+3.55s'), ('end', '+4.40s'), ('at0.4', '+2.65s'), ('at0.8', '+3.05s'), ('at1.2', '+3.45s'), ('at1.6', '+3.85s')]; sheet 31 frames
EMB-dark after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-dark: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-dark. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-dark (emu): FRAMES: 145 recorded frames (0.00–11.85 s) → 238 frames at 20 fps
MOTION onb-door-dark: motion +1.05 … +3.90 s after the tap (2.85 s, 9 changed frames of 238; largest change 36.7 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.45s'), ('75', '+3.15s'), ('end', '+4.30s'), ('at1', '+2.05s'), ('at2', '+3.05s'), ('at3', '+4.05s'), ('at4', '+5.05s')]; sheet 31 frames
ONB-dark page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-dark (emu): FRAMES: 157 recorded frames (0.00–8.23 s) → 165 frames at 20 fps
MOTION onb-book-dark: motion +1.95 … +4.85 s after the tap (2.90 s, 8 changed frames of 165; largest change 15.2 % of the screen); picks [('25', '+2.65s'), ('mid', '+3.40s'), ('75', '+4.10s'), ('end', '+5.25s'), ('at0.6', '+2.55s'), ('at1.2', '+3.15s'), ('at2', '+3.95s')]; sheet 31 frames
ONB-dark page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-dark (emu): FRAMES: 150 recorded frames (0.00–8.27 s) → 166 frames at 20 fps
MOTION onb-horo-dark: motion +2.55 … +4.90 s after the tap (2.35 s, 7 changed frames of 166; largest change 33.7 % of the screen); picks [('25', '+3.10s'), ('mid', '+3.70s'), ('75', '+4.30s'), ('end', '+5.30s'), ('at0.6', '+3.15s'), ('at1.2', '+3.75s'), ('at2', '+4.55s')]; sheet 31 frames
ONB-dark page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ONB-dark: FATAL(any process)=0 of the app=0 ANR=0
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## B99. Summary lines
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34bd_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34bd_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 27 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2765 мс, последен 2058 мс | Пълно показване: медиана 2936 мс, последно 2400 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2765 мс, последен 2058 мс" text="Пълно показване: медиана 2936 мс, последно 2400 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3945', '5618', '6260', '6682', '6969', '7282', '7668', '7961', '8303', '8614', '8915', '9170', '9451', '9723', '10025', '10976', '11640', '14191', '14777']): 1878 in 54 groups
     563  W/Codec2Client: query -- param skipped: index = #.
     397  W/ColorUtils: expected specified color aspects (#:#:#:#)
     166  W/HWUI: Image decoding logging dropped!
     142  E/MediaCodec: Media Quality Service not found.
     142  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     142  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      35  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      26  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      26  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      26  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      26  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      26  W/HWUI: Unknown dataspace #
      26  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      26  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      25  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/AMessage: failed to deliver message as target handler # is gone.
       7  W/g.chyavorec.app: Suspending all threads took: #.#ms
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@c#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#fd#a
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void cl#.l()(r#-map-id-#caf#a#f#ee#a#bd#f
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#c#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#e#a#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@aaa#db#
       2  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at java.util.Set com.android.org.consc
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ac#e#-b#-#a-b#bb-#bb#f#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=eb#d#e#-d#-#-a#-#b#aea#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@ad#da#
contact sheets: 28 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3945', '5618', '6260', '6682', '6969', '7282', '7668', '7961', '8303', '8614', '8915', '9170', '9451', '9723', '10025', '10976', '11640', '14191', '14777']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 158
   skipped-frames events=158 max=167 total=7853
== Davey: 499
   davey events=499 max=4135ms median=947ms
== NativeLink: 26
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34bl_26

```
part w34bl_26; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1588 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## B0-light. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0
## B-season-light. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:22 EET
TZ: Sat 2026-12-19 00:22:07 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026 (set as UTC 111808002026.00 for 111810002026.00 Europe/Sofia)
REC an-season-autumn-light (dev): FRAMES: 191 recorded frames (0.00–20.00 s) → 402 frames at 20 fps
MOTION season-autumn-light: motion +1.80 … +5.05 s after the tap (3.25 s, 30 changed frames of 402; largest change 82.5 % of the screen); picks [('25', '+2.60s'), ('mid', '+3.40s'), ('75', '+4.20s'), ('end', '+5.45s'), ('at3', '+4.80s'), ('at5', '+6.80s'), ('at7', '+8.80s'), ('at9', '+10.80s'), ('at11', '+12.80s')]; sheet 51 frames
SCENE season-autumn-light: SCENEAT header +3.05 s, scene +4.10 s, delay 1.05 s (expected ≥ 0.9 s); final scene ink 7.3 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION season-autumn-light-scene: motion +4.10 … +5.30 s after the tap (1.20 s, 30 changed frames of 402; largest change 82.5 % of the screen); in the box 834 132 952 253: changes +2.00 … +5.30 s (14 changed frames, 3.30 s); 2 box segment(s), the picks follow the last: +4.10 … +5.30 s; picks [('25', '+4.40s'), ('mid', '+4.70s'), ('75', '+5.00s'), ('end', '+5.70s'), ('at0.3', '+4.40s'), ('at0.6', '+4.70s'), ('at1.0', '+5.10s')]; sheet 0 frames
SCENE season-autumn-light colours: final frame, scene box: yellow 0.0 %, red 0.4 %, green 0.0 %
DATE season-autumn-light (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:00 UTC
device date now: Fri Dec 18 22:22:55 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:23 EET
TZ: Sat 2026-12-19 00:23:19 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026 (set as UTC 121808002026.00 for 121810002026.00 Europe/Sofia)
REC an-season-winter-light (dev): FRAMES: 189 recorded frames (0.00–19.96 s) → 402 frames at 20 fps
MOTION season-winter-light: motion +1.75 … +5.30 s after the tap (3.55 s, 26 changed frames of 402; largest change 60.1 % of the screen); picks [('25', '+2.60s'), ('mid', '+3.50s'), ('75', '+4.40s'), ('end', '+5.70s'), ('at3', '+4.75s'), ('at5', '+6.75s'), ('at7', '+8.75s'), ('at9', '+10.75s'), ('at11', '+12.75s')]; sheet 55 frames
SCENE season-winter-light: SCENEAT header +3.15 s, scene +3.40 s, delay 0.25 s (expected ≥ 0.9 s); final scene ink 12.0 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION season-winter-light-scene: motion +14.45 … +19.35 s after the tap (4.90 s, 26 changed frames of 402; largest change 60.1 % of the screen); in the box 834 132 952 253: changes +1.95 … +19.35 s (39 changed frames, 17.40 s); 3 box segment(s), the picks follow the last: +14.45 … +19.35 s; picks [('25', '+15.65s'), ('mid', '+16.90s'), ('75', '+18.10s'), ('end', '+19.75s'), ('at0.3', '+14.75s'), ('at0.6', '+15.05s'), ('at1.0', '+15.45s')]; sheet 0 frames
SCENE season-winter-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-light (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. мчк Бонифаций. Св. Бонифаций, еп. Фе
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:00 UTC
device date now: Fri Dec 18 22:24:07 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:24 EET
TZ: Sat 2026-12-19 00:24:31 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027 (set as UTC 041507002027.00 for 041510002027.00 Europe/Sofia)
REC an-season-spring-light (dev): FRAMES: 66 recorded frames (0.00–17.18 s) → 345 frames at 20 fps
MOTION season-spring-light: motion +1.85 … +4.55 s after the tap (2.70 s, 21 changed frames of 345; largest change 77.7 % of the screen); picks [('25', '+2.50s'), ('mid', '+3.20s'), ('75', '+3.85s'), ('end', '+4.95s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 48 frames
SCENE season-spring-light: SCENEAT header +3.10 s, scene +3.90 s, delay 0.80 s (expected ≥ 0.9 s); final scene ink 10.3 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION season-spring-light-scene: motion +3.90 … +4.85 s after the tap (0.95 s, 21 changed frames of 345; largest change 77.7 % of the screen); in the box 834 132 952 253: changes +2.00 … +4.85 s (11 changed frames, 2.85 s); 2 box segment(s), the picks follow the last: +3.90 … +4.85 s; picks [('25', '+4.10s'), ('mid', '+4.35s'), ('75', '+4.60s'), ('end', '+5.25s'), ('at0.3', '+4.20s'), ('at0.6', '+4.50s'), ('at1.0', '+4.90s')]; sheet 0 frames
SCENE season-spring-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 7.4 %
DATE season-spring-light (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-04-15 07:00 UTC
device date now: Fri Dec 18 22:25:17 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:25 EET
TZ: Sat 2026-12-19 00:25:41 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-light (dev): FRAMES: 68 recorded frames (0.00–17.29 s) → 348 frames at 20 fps
MOTION season-summer-light: motion +1.75 … +4.30 s after the tap (2.55 s, 20 changed frames of 348; largest change 77.2 % of the screen); picks [('25', '+2.35s'), ('mid', '+3.00s'), ('75', '+3.65s'), ('end', '+4.70s'), ('at3', '+4.75s'), ('at5', '+6.75s'), ('at7', '+8.75s'), ('at9', '+10.75s'), ('at11', '+12.75s')]; sheet 47 frames
SCENE season-summer-light: SCENEAT header +3.00 s, scene +3.95 s, delay 0.95 s (expected ≥ 0.9 s); final scene ink 12.9 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION season-summer-light-scene: motion +3.95 … +4.95 s after the tap (1.00 s, 20 changed frames of 348; largest change 77.2 % of the screen); in the box 834 132 952 253: changes +1.95 … +4.95 s (12 changed frames, 3.00 s); 2 box segment(s), the picks follow the last: +3.95 … +4.95 s; picks [('25', '+4.20s'), ('mid', '+4.45s'), ('75', '+4.70s'), ('end', '+5.35s'), ('at0.3', '+4.25s'), ('at0.6', '+4.55s'), ('at1.0', '+4.95s')]; sheet 0 frames
SCENE season-summer-light colours: final frame, scene box: yellow 3.7 %, red 0.0 %, green 4.4 %
DATE season-summer-light (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 22:26:27 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-light. Home after a cold start on: 030310002027.00:tricolor 030110002027.00:martenitsa 050610002027.00:gergyovden 062410002027.00:enyovden 110110002026.00:enlighteners 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:26 EET
TZ: Sat 2026-12-19 00:26:51 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027 (set as UTC 030308002027.00 for 030310002027.00 Europe/Sofia)
REC an-holiday-tricolor-light (dev): FRAMES: 58 recorded frames (0.00–17.32 s) → 348 frames at 20 fps
MOTION holiday-tricolor-light: motion +1.70 … +4.15 s after the tap (2.45 s, 19 changed frames of 348; largest change 70.5 % of the screen); picks [('25', '+2.30s'), ('mid', '+2.90s'), ('75', '+3.50s'), ('end', '+4.55s'), ('at3', '+4.70s'), ('at5', '+6.70s'), ('at7', '+8.70s'), ('at9', '+10.70s'), ('at11', '+12.70s')]; sheet 47 frames
SCENE holiday-tricolor-light: SCENEAT header +2.95 s, scene +3.00 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 23.7 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-tricolor-light-scene: motion +2.00 … +4.15 s after the tap (2.15 s, 19 changed frames of 348; largest change 70.5 % of the screen); in the box 834 132 952 253: changes +2.00 … +4.15 s (12 changed frames, 2.15 s); 1 box segment(s), the picks follow the last: +2.00 … +4.15 s; picks [('25', '+2.50s'), ('mid', '+3.05s'), ('75', '+3.60s'), ('end', '+4.55s'), ('at0.3', '+2.30s'), ('at0.6', '+2.60s'), ('at1.0', '+3.00s')]; sheet 0 frames
SCENE holiday-tricolor-light colours: final frame, scene box: yellow 0.0 %, red 8.6 %, green 9.4 %
DATE holiday-tricolor-light (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Mon Mar  1 10:00:02 EET 2027 (set as UTC 030108002027.00 for 030110002027.00 Europe/Sofia)
REC an-holiday-martenitsa-light (dev): FRAMES: 56 recorded frames (0.00–17.13 s) → 345 frames at 20 fps
MOTION holiday-martenitsa-light: motion +1.85 … +3.95 s after the tap (2.10 s, 18 changed frames of 345; largest change 70.7 % of the screen); picks [('25', '+2.35s'), ('mid', '+2.90s'), ('75', '+3.40s'), ('end', '+4.35s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 48 frames
SCENE holiday-martenitsa-light: SCENEAT header +2.90 s, scene +3.05 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 13.4 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-martenitsa-light-scene: motion +1.95 … +3.90 s after the tap (1.95 s, 18 changed frames of 345; largest change 70.7 % of the screen); in the box 834 132 952 253: changes +1.95 … +3.90 s (11 changed frames, 1.95 s); 1 box segment(s), the picks follow the last: +1.95 … +3.90 s; picks [('25', '+2.40s'), ('mid', '+2.90s'), ('75', '+3.40s'), ('end', '+4.30s'), ('at0.3', '+2.25s'), ('at0.6', '+2.55s'), ('at1.0', '+2.95s')]; sheet 0 frames
SCENE holiday-martenitsa-light colours: final frame, scene box: yellow 0.0 %, red 4.5 %, green 0.0 %
DATE holiday-martenitsa-light (2027-03-01 10:00 EET): greeting [text="Честита Баба Марта!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Thu May  6 10:00:02 EEST 2027 (set as UTC 050607002027.00 for 050610002027.00 Europe/Sofia)
REC an-holiday-gergyovden-light (dev): FRAMES: 189 recorded frames (0.00–19.88 s) → 398 frames at 20 fps
MOTION holiday-gergyovden-light: motion +1.85 … +4.05 s after the tap (2.20 s, 19 changed frames of 398; largest change 62.9 % of the screen); picks [('25', '+2.40s'), ('mid', '+2.95s'), ('75', '+3.50s'), ('end', '+4.45s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 53 frames
SCENE holiday-gergyovden-light: SCENEAT header +3.15 s, scene +3.30 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 13.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-gergyovden-light-scene: motion +2.00 … +4.30 s after the tap (2.30 s, 19 changed frames of 398; largest change 62.9 % of the screen); in the box 834 132 952 253: changes +2.00 … +4.30 s (12 changed frames, 2.30 s); 1 box segment(s), the picks follow the last: +2.00 … +4.30 s; picks [('25', '+2.55s'), ('mid', '+3.15s'), ('75', '+3.70s'), ('end', '+4.70s'), ('at0.3', '+2.30s'), ('at0.6', '+2.60s'), ('at1.0', '+3.00s')]; sheet 0 frames
SCENE holiday-gergyovden-light colours: final frame, scene box: yellow 0.0 %, red 0.1 %, green 6.1 %
DATE holiday-gergyovden-light (2027-05-06 10:00 EEST): greeting [text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка и Генчо" text="Всички имена (18)" content-desc="Изп
device date now: Thu Jun 24 10:00:02 EEST 2027 (set as UTC 062407002027.00 for 062410002027.00 Europe/Sofia)
REC an-holiday-enyovden-light (dev): FRAMES: 185 recorded frames (0.00–19.88 s) → 400 frames at 20 fps
MOTION holiday-enyovden-light: motion +1.95 … +4.00 s after the tap (2.05 s, 17 changed frames of 400; largest change 83.1 % of the screen); picks [('25', '+2.45s'), ('mid', '+2.95s'), ('75', '+3.45s'), ('end', '+4.40s'), ('at3', '+4.95s'), ('at5', '+6.95s'), ('at7', '+8.95s'), ('at9', '+10.95s'), ('at11', '+12.95s')]; sheet 53 frames
SCENE holiday-enyovden-light: SCENEAT header +3.15 s, scene +3.25 s, delay 0.10 s (expected ≥ 0.9 s); final scene ink 15.3 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-enyovden-light-scene: motion +2.05 … +4.00 s after the tap (1.95 s, 17 changed frames of 400; largest change 83.1 % of the screen); in the box 834 132 952 253: changes +2.05 … +17.10 s (9 changed frames, 15.05 s); 2 box segment(s), the picks follow the last: +2.05 … +4.00 s; picks [('25', '+2.50s'), ('mid', '+3.00s'), ('75', '+3.50s'), ('end', '+4.40s'), ('at0.3', '+2.35s'), ('at0.6', '+2.65s'), ('at1.0', '+3.05s')]; sheet 0 frames
SCENE holiday-enyovden-light colours: final frame, scene box: yellow 0.0 %, red 0.8 %, green 7.4 %
DATE holiday-enyovden-light (2027-06-24 10:00 EEST): greeting [text="Честит Еньовден!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Еньовден!" text="Днес билките са най-лековити, а утринната роса носи здраве." text="Имен ден: Еньо, Енчо, Яна, Янко, Деян и Деница" text="Всички имена (32)" content-desc="Из
device date now: Sun Nov  1 10:00:02 EET 2026 (set as UTC 110108002026.00 for 110110002026.00 Europe/Sofia)
REC an-holiday-enlighteners-light (dev): FRAMES: 189 recorded frames (0.00–19.88 s) → 400 frames at 20 fps
MOTION holiday-enlighteners-light: motion +1.80 … +3.95 s after the tap (2.15 s, 19 changed frames of 400; largest change 74.3 % of the screen); picks [('25', '+2.30s'), ('mid', '+2.85s'), ('75', '+3.40s'), ('end', '+4.35s'), ('at3', '+4.80s'), ('at5', '+6.80s'), ('at7', '+8.80s'), ('at9', '+10.80s'), ('at11', '+12.80s')]; sheet 50 frames
SCENE holiday-enlighteners-light: SCENEAT header +2.85 s, scene +3.05 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 11.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-enlighteners-light-scene: motion +2.00 … +4.25 s after the tap (2.25 s, 19 changed frames of 400; largest change 74.3 % of the screen); in the box 834 132 952 253: changes +2.00 … +4.25 s (12 changed frames, 2.25 s); 1 box segment(s), the picks follow the last: +2.00 … +4.25 s; picks [('25', '+2.55s'), ('mid', '+3.10s'), ('75', '+3.65s'), ('end', '+4.65s'), ('at0.3', '+2.30s'), ('at0.6', '+2.60s'), ('at1.0', '+3.00s')]; sheet 0 frames
SCENE holiday-enlighteners-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-light (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
device date now: Sun Dec  6 10:00:02 EET 2026 (set as UTC 120608002026.00 for 120610002026.00 Europe/Sofia)
REC an-holiday-nikulden-light (dev): FRAMES: 58 recorded frames (0.00–17.16 s) → 344 frames at 20 fps
MOTION holiday-nikulden-light: motion +1.75 … +4.25 s after the tap (2.50 s, 18 changed frames of 344; largest change 86.3 % of the screen); picks [('25', '+2.35s'), ('mid', '+3.00s'), ('75', '+3.60s'), ('end', '+4.65s'), ('at3', '+4.75s'), ('at5', '+6.75s'), ('at7', '+8.75s'), ('at9', '+10.75s'), ('at11', '+12.75s')]; sheet 47 frames
SCENE holiday-nikulden-light: SCENEAT header +3.10 s, scene +3.15 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 18.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-nikulden-light-scene: motion +2.00 … +3.60 s after the tap (1.60 s, 18 changed frames of 344; largest change 86.3 % of the screen); in the box 834 132 952 253: changes +2.00 … +3.60 s (7 changed frames, 1.60 s); 1 box segment(s), the picks follow the last: +2.00 … +3.60 s; picks [('25', '+2.40s'), ('mid', '+2.80s'), ('75', '+3.20s'), ('end', '+4.00s'), ('at0.3', '+2.30s'), ('at0.6', '+2.60s'), ('at1.0', '+3.00s')]; sheet 0 frames
SCENE holiday-nikulden-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-light (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:00 UTC
device date now: Fri Dec 18 22:31:05 UTC 2026
B-holiday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-light. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:31 EET
TZ: Sat 2026-12-19 00:31:29 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026 (set as UTC 121708002026.00 for 121710002026.00 Europe/Sofia)
REC an-birthday-birthday-light (dev): FRAMES: 187 recorded frames (0.00–20.00 s) → 402 frames at 20 fps
MOTION birthday-birthday-light: motion +1.75 … +5.45 s after the tap (3.70 s, 32 changed frames of 402; largest change 77.4 % of the screen); picks [('25', '+2.65s'), ('mid', '+3.60s'), ('75', '+4.50s'), ('end', '+5.85s'), ('at3', '+4.75s'), ('at5', '+6.75s'), ('at7', '+8.75s'), ('at9', '+10.75s'), ('at11', '+12.75s')]; sheet 52 frames
SCENE birthday-birthday-light: SCENEAT header +2.90 s, scene +3.10 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 16.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION birthday-birthday-light-scene: motion +13.45 … +19.15 s after the tap (5.70 s, 32 changed frames of 402; largest change 77.4 % of the screen); in the box 834 132 952 253: changes +1.95 … +19.15 s (39 changed frames, 17.20 s); 2 box segment(s), the picks follow the last: +13.45 … +19.15 s; picks [('25', '+14.85s'), ('mid', '+16.30s'), ('75', '+17.70s'), ('end', '+19.55s'), ('at0.3', '+13.75s'), ('at0.6', '+14.05s'), ('at1.0', '+14.45s')]; sheet 0 frames
SCENE birthday-birthday-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-light (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY light: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY light: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:00 UTC
device date now: Fri Dec 18 22:32:23 UTC 2026
B-birthday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-light. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-light: „За теб“ after 4 swipes; HDR 'За теб': text 1961..2031 (h 70 px), next node top 2064 (gap 33 px)
REC an-worm-home-light (dev): FRAMES: 28 recorded frames (0.00–4.14 s) → 84 frames at 20 fps
MOTION worm-home-light: motion +1.35 … +3.60 s after the tap (2.25 s, 20 changed frames of 84; largest change 45.9 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.45s'), ('75', '+3.00s'), ('end', '+3.85s'), ('at0.8', '+2.15s'), ('at1.2', '+2.55s'), ('at1.8', '+3.15s'), ('at2.5', '+3.85s')]; sheet 23 frames
WORM-light after: HDR 'За теб': text 1996..2064 (h 68 px), next node top 2064 (gap 0 px)
## B-surprise-light. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-light (dev): FRAMES: 44 recorded frames (0.00–6.31 s) → 127 frames at 20 fps
MOTION worm-surprise-light: motion +1.75 … +5.75 s after the tap (4.00 s, 25 changed frames of 127; largest change 86.6 % of the screen); picks [('25', '+2.75s'), ('mid', '+3.75s'), ('75', '+4.75s'), ('end', '+6.00s'), ('at2', '+3.75s'), ('at3', '+4.75s'), ('at4', '+5.75s')]; sheet 25 frames
SURPRISE-light: text="Още една" text="Към книгата" 
## B-quiz-light. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-light (dev): FRAMES: 19 recorded frames (0.00–2.92 s) → 59 frames at 20 fps
MOTION quiz-q1-light: motion +1.30 … +2.25 s after the tap (0.95 s, 11 changed frames of 59; largest change 19.7 % of the screen); picks [('25', '+1.50s'), ('mid', '+1.75s'), ('75', '+2.00s'), ('end', '+2.60s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 17 frames
QUIZ-light q1: WRONG (recording quiz-q1-light: jug expected)
REC an-quiz-q2-light (dev): FRAMES: 24 recorded frames (0.00–5.74 s) → 116 frames at 20 fps
MOTION quiz-q2-light: motion +1.30 … +2.20 s after the tap (0.90 s, 11 changed frames of 116; largest change 18.4 % of the screen); picks [('25', '+1.50s'), ('mid', '+1.75s'), ('75', '+1.95s'), ('end', '+2.60s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 22 frames
QUIZ-light q2: WRONG (recording quiz-q2-light: jug expected)
REC an-quiz-q3-light (dev): FRAMES: 19 recorded frames (0.00–2.90 s) → 60 frames at 20 fps
MOTION quiz-q3-light: motion +1.30 … +2.30 s after the tap (1.00 s, 12 changed frames of 60; largest change 20.5 % of the screen); picks [('25', '+1.55s'), ('mid', '+1.80s'), ('75', '+2.05s'), ('end', '+2.65s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 17 frames
QUIZ-light q3: WRONG (recording quiz-q3-light: jug expected)
REC an-quiz-q4-light (dev): FRAMES: 18 recorded frames (0.00–2.86 s) → 58 frames at 20 fps
MOTION quiz-q4-light: motion +1.30 … +2.20 s after the tap (0.90 s, 10 changed frames of 58; largest change 21.0 % of the screen); picks [('25', '+1.50s'), ('mid', '+1.75s'), ('75', '+1.95s'), ('end', '+2.55s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 16 frames
QUIZ-light q4: WRONG (recording quiz-q4-light: jug expected)
REC an-quiz-q5-light (dev): FRAMES: 18 recorded frames (0.00–2.84 s) → 58 frames at 20 fps
MOTION quiz-q5-light: motion +1.30 … +2.20 s after the tap (0.90 s, 11 changed frames of 58; largest change 18.4 % of the screen); picks [('25', '+1.50s'), ('mid', '+1.75s'), ('75', '+1.95s'), ('end', '+2.55s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 16 frames
QUIZ-light q5: WRONG (recording quiz-q5-light: jug expected)
REC an-quiz-result-partial-light (dev): FRAMES: 14 recorded frames (0.00–6.45 s) → 130 frames at 20 fps
MOTION quiz-result-partial-light: motion +1.40 … +1.70 s after the tap (0.30 s, 3 changed frames of 130; largest change 29.1 % of the screen); picks [('25', '+1.45s'), ('mid', '+1.55s'), ('75', '+1.60s'), ('end', '+2.10s'), ('at0.8', '+2.20s'), ('at1.5', '+2.90s')]; sheet 26 frames
QUIZ-light result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="0/5" text="0 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-light answers learned: Първа копка|Пролетта на варварите|Организирано читалищно дело|Театрален кръжец и зараждане на идеята|Нора Робъртс|
REC an-quiz-right-light (dev): FRAMES: 19 recorded frames (0.00–2.96 s) → 61 frames at 20 fps
MOTION quiz-right-light: motion +1.30 … +2.20 s after the tap (0.90 s, 10 changed frames of 61; largest change 14.0 % of the screen); picks [('25', '+1.50s'), ('mid', '+1.75s'), ('75', '+1.95s'), ('end', '+2.60s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 17 frames
QUIZ-light pass 2 q1: RIGHT
QUIZ-light pass 2 q2: RIGHT
QUIZ-light pass 2 q3: RIGHT
QUIZ-light pass 2 q4: RIGHT
QUIZ-light pass 2 q5: RIGHT
REC an-quiz-result-full-light (dev): FRAMES: 22 recorded frames (0.00–3.19 s) → 65 frames at 20 fps
MOTION quiz-result-full-light: motion +1.40 … +2.75 s after the tap (1.35 s, 13 changed frames of 65; largest change 23.5 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.05s'), ('75', '+2.40s'), ('end', '+2.90s'), ('at0.8', '+2.20s'), ('at1.5', '+2.90s'), ('at2.5', '+2.90s')]; sheet 17 frames
QUIZ-light result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-light: FATAL(any process)=0 of the app=0 ANR=0
## B-np-light. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-light (dev): FRAMES: 14 recorded frames (0.00–5.50 s) → 111 frames at 20 fps
MOTION np-press-light: motion +1.70 … +2.20 s after the tap (0.50 s, 5 changed frames of 111; largest change 71.1 % of the screen); picks [('25', '+1.80s'), ('mid', '+1.95s'), ('75', '+2.05s'), ('end', '+2.60s'), ('at0.5', '+2.20s'), ('at1.0', '+2.70s'), ('at1.5', '+3.20s')]; sheet 28 frames
NP-light first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-light CACHED article reopened: page label after [ 1529 1616 1627 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-light (dev): FRAMES: 9 recorded frames (0.00–2.36 s) → 48 frames at 20 fps
MOTION np-cached-light: motion +1.70 … +2.00 s after the tap (0.30 s, 4 changed frames of 48; largest change 52.2 % of the screen); picks [('25', '+1.75s'), ('mid', '+1.85s'), ('75', '+1.90s'), ('end', '+2.05s')]; sheet 14 frames
NET the app's connections DROPPED (uid 10077): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-light (dev): FRAMES: 97 recorded frames (0.00–8.72 s) → 175 frames at 20 fps
MOTION np-press-slow-light: motion +1.65 … +8.35 s after the tap (6.70 s, 64 changed frames of 175; largest change 70.2 % of the screen); picks [('25', '+3.30s'), ('mid', '+5.00s'), ('75', '+6.65s'), ('end', '+8.40s'), ('at0.5', '+2.15s'), ('at1', '+2.65s'), ('at2', '+3.65s'), ('at3', '+4.65s')]; sheet 30 frames
NP-light second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-light: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-light. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-light (dev): FRAMES: 125 recorded frames (0.00–11.38 s) → 229 frames at 20 fps
MOTION tl-light: motion +1.35 … +9.35 s after the tap (8.00 s, 71 changed frames of 229; largest change 25.1 % of the screen); picks [('25', '+3.35s'), ('mid', '+5.35s'), ('75', '+7.35s'), ('end', '+9.75s'), ('at0.9', '+2.25s'), ('at1.3', '+2.65s'), ('at2.2', '+3.55s')]; sheet 35 frames
TIMELINE-light jank (4 recorded swipes): frames 124, janky 121 (97.58%), p50 150ms, p90 150ms, p95 150ms, p99 150ms, slow UI thread 67
## B-join-light. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=0
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-light before: consent [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line absent
REC an-join-heart-light (dev): FRAMES: 44 recorded frames (0.00–8.75 s) → 185 frames at 20 fps
MOTION join-heart-light: motion +1.35 … +3.10 s after the tap (1.75 s, 21 changed frames of 185; largest change 14.5 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.20s'), ('75', '+2.65s'), ('end', '+3.50s'), ('at0.6', '+1.95s'), ('at1.2', '+2.55s'), ('at2', '+3.35s')]; sheet 32 frames
JOIN-light after the consent tap: consent [checkable=true checked=true bounds=[42,1261][1038,1525]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 0
JOIN-light consent unticked again: [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line hidden
JOIN-light: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-light. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-light: save @ 778 1958, the canvas on the screen [42 252 1038 1248]
REC an-emb-knot-light (dev): FRAMES: 32 recorded frames (0.00–6.00 s) → 121 frames at 20 fps
MOTION emb-knot-light: motion +4.60 … +4.70 s after the tap (0.10 s, 20 changed frames of 121; largest change 8.1 % of the screen); in the box 42 252 1038 1248: changes +1.65 … +4.70 s (15 changed frames, 3.05 s); 2 box segment(s), the picks follow the last: +4.60 … +4.70 s; picks [('25', '+4.60s'), ('mid', '+4.65s'), ('75', '+4.65s'), ('end', '+5.10s'), ('at0.4', '+5.00s'), ('at0.8', '+5.40s'), ('at1.2', '+5.70s'), ('at1.6', '+5.70s')]; sheet 22 frames
EMB-light after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-light: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-light. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-light (dev): FRAMES: 37 recorded frames (0.00–4.79 s) → 97 frames at 20 fps
MOTION onb-door-light: motion +1.95 … +4.00 s after the tap (2.05 s, 19 changed frames of 97; largest change 99.3 % of the screen); in the box 162 192 918 1152: changes +1.95 … +4.00 s (11 changed frames, 2.05 s); 1 box segment(s), the picks follow the last: +1.95 … +4.00 s; picks [('25', '+2.45s'), ('mid', '+2.95s'), ('75', '+3.45s'), ('end', '+4.40s'), ('at0.5', '+2.45s'), ('at1', '+2.95s'), ('at2', '+3.95s')]; sheet 23 frames
ONB-light page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-light (dev): FRAMES: 20 recorded frames (0.00–3.40 s) → 70 frames at 20 fps
MOTION onb-book-light: motion +1.45 … +2.60 s after the tap (1.15 s, 13 changed frames of 70; largest change 15.7 % of the screen); in the box 162 192 918 1152: changes +1.45 … +2.60 s (13 changed frames, 1.15 s); 1 box segment(s), the picks follow the last: +1.45 … +2.60 s; picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.00s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.15s')]; sheet 23 frames
ONB-light page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-light (dev): FRAMES: 21 recorded frames (0.00–3.82 s) → 77 frames at 20 fps
MOTION onb-horo-light: motion +1.60 … +3.45 s after the tap (1.85 s, 16 changed frames of 77; largest change 28.1 % of the screen); in the box 162 192 918 1152: changes +1.60 … +3.45 s (16 changed frames, 1.85 s); 1 box segment(s), the picks follow the last: +1.60 … +3.45 s; picks [('25', '+2.05s'), ('mid', '+2.50s'), ('75', '+2.95s'), ('end', '+3.50s'), ('at0.6', '+2.20s'), ('at1.2', '+2.80s'), ('at2', '+3.50s')]; sheet 17 frames
ONB-light page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ONB-light: FATAL(any process)=0 of the app=0 ANR=0
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## B99. Summary lines
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34bl_26 (API 26, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34bl_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 32 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 2 | Първи кадър: медиана 765 мс, последен 897 мс | Пълно показване: медиана 930 мс, последно 1226 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 2" text="Първи кадър: медиана 765 мс, последен 897 мс" text="Пълно показване: медиана 930 мс, последно 1226 мс" text="Няма записани грешки." content-desc="Назад" te
APP W/E lines (pids ['5260', '6379', '6753', '7219', '7437', '7847', '8081', '8382', '8599', '8888', '9105', '9367', '9622', '10005', '10389', '10771', '11060', '11298', '11748', '12138', '12630', '13489', '16824', '17723']): 123 in 16 groups
      31  E/eglCodecCommon: glUtilsParamSize: unknow param #
      26  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      26  E/ResourceType: Style contains key with bad entry: #
      26  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#aa#dd#-c#c#-#e#-b#-#c#b#d, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bc#-cc#f-#e#-#-#db#a#f#d#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#afcb#-c#-#f#-bf#-#cb#e#b#c#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#c#c#bb-#d#-#b#-aa#-b#f#c#ca#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=fa#ea#c-#-#a#-#f#-b#a#f#f#a, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#be#-#de-#cbe-bac#-#e#f#bf#c, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ac#a#a-dee#-#-#-#e#fd#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#ab#-#ea#-#-ade#-c#fca#e#e#a#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=cbf#d#-#f#-#aff-a#-#e#e#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=b#dca#-a#-#-#-c#fb#ac#ab#a, generation=#)
       1  W/zygote64: Long wait of #.#ms for Thread[#,tid=#,Native,Thread*=#,peer=#,"Jit thread pool worker thread #"] suspension!
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ab#d#-#c#e-#-a#-#fd#b, generation=#)
contact sheets: 33 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5260', '6379', '6753', '7219', '7437', '7847', '8081', '8382', '8599', '8888', '9105', '9367', '9622', '10005', '10389', '10771', '11060', '11298', '11748', '12138', '12630', '13489', '16824', '17723']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 16
   skipped-frames events=16 max=38 total=528
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34bl_36x

```
part w34bl_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3904 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## B0-light. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B-season-light. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:23 EET
TZ: Sat 2026-12-19 00:23:11 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026 (set as UTC 111808002026.00 for 111810002026.00 Europe/Sofia)
REC an-season-autumn-light (emu): FRAMES: 291 recorded frames (0.00–20.43 s) → 409 frames at 20 fps
MOTION season-autumn-light: motion +0.10 … +7.75 s after the tap (7.65 s, 17 changed frames of 409; largest change 79.3 % of the screen); picks [('25', '+2.00s'), ('mid', '+3.90s'), ('75', '+5.80s'), ('end', '+8.15s'), ('at3', '+3.10s'), ('at5', '+5.10s'), ('at7', '+7.10s'), ('at9', '+9.10s'), ('at11', '+11.10s')]; sheet 53 frames
SCENE season-autumn-light: SCENEAT header +8.80 s, scene +9.35 s, delay 0.55 s (expected ≥ 0.9 s); final scene ink 14.1 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-autumn-light-scene: motion +19.30 … +20.10 s after the tap (0.80 s, 17 changed frames of 409; largest change 79.3 % of the screen); in the box 834 197 952 318: changes +2.55 … +20.10 s (34 changed frames, 17.55 s); 3 box segment(s), the picks follow the last: +19.30 … +20.10 s; picks [('25', '+19.50s'), ('mid', '+19.70s'), ('75', '+19.90s'), ('end', '+20.10s'), ('at0.3', '+19.60s'), ('at0.6', '+19.90s'), ('at1.0', '+20.10s')]; sheet 0 frames
OWNER phone-light/01-season-autumn.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE season-autumn-light colours: final frame, scene box: yellow 0.0 %, red 0.4 %, green 0.0 %
DATE season-autumn-light (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:01 UTC
device date now: Fri Dec 18 22:24:14 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:24 EET
TZ: Sat 2026-12-19 00:24:52 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026 (set as UTC 121808002026.00 for 121810002026.00 Europe/Sofia)
REC an-season-winter-light (emu): FRAMES: 284 recorded frames (0.00–20.11 s) → 403 frames at 20 fps
MOTION season-winter-light: motion -0.10 … +4.00 s after the tap (4.10 s, 18 changed frames of 403; largest change 92.2 % of the screen); picks [('25', '+0.90s'), ('mid', '+1.95s'), ('75', '+2.95s'), ('end', '+4.40s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 53 frames
SCENE season-winter-light: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-winter-light-scene: motion +17.40 … +19.65 s after the tap (2.25 s, 18 changed frames of 403; largest change 92.2 % of the screen); in the box 834 197 952 318: changes -0.10 … +19.65 s (13 changed frames, 19.75 s); 4 box segment(s), the picks follow the last: +17.40 … +19.65 s; picks [('25', '+17.95s'), ('mid', '+18.50s'), ('75', '+19.05s'), ('end', '+19.80s'), ('at0.3', '+17.70s'), ('at0.6', '+18.00s'), ('at1.0', '+18.40s')]; sheet 0 frames
OWNER phone-light/02-season-winter.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE season-winter-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-light (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. мчк Бонифаций. Св. Бонифаций, еп. Фе
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:00 UTC
device date now: Fri Dec 18 22:25:54 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:26 EET
TZ: Sat 2026-12-19 00:26:31 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027 (set as UTC 041507002027.00 for 041510002027.00 Europe/Sofia)
REC an-season-spring-light (emu): FRAMES: 282 recorded frames (0.00–19.95 s) → 400 frames at 20 fps
MOTION season-spring-light: motion +0.15 … +5.10 s after the tap (4.95 s, 16 changed frames of 400; largest change 90.5 % of the screen); picks [('25', '+1.35s'), ('mid', '+2.60s'), ('75', '+3.85s'), ('end', '+5.50s'), ('at3', '+3.15s'), ('at5', '+5.15s'), ('at7', '+7.15s'), ('at9', '+9.15s'), ('at11', '+11.15s')]; sheet 51 frames
SCENE season-spring-light: SCENEAT header +9.20 s, scene +11.45 s, delay 2.25 s (expected ≥ 0.9 s); final scene ink 10.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-spring-light-scene: motion +11.45 … +12.25 s after the tap (0.80 s, 16 changed frames of 400; largest change 90.5 % of the screen); in the box 834 197 952 318: changes +3.05 … +12.25 s (4 changed frames, 9.20 s); 2 box segment(s), the picks follow the last: +11.45 … +12.25 s; picks [('25', '+11.65s'), ('mid', '+11.85s'), ('75', '+12.05s'), ('end', '+12.65s'), ('at0.3', '+11.75s'), ('at0.6', '+12.05s'), ('at1.0', '+12.45s')]; sheet 0 frames
OWNER phone-light/03-season-spring.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE season-spring-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 8.3 %
DATE season-spring-light (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-04-15 07:00 UTC
device date now: Fri Dec 18 22:27:33 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:28 EET
TZ: Sat 2026-12-19 00:28:09 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-light (emu): FRAMES: 277 recorded frames (0.00–20.11 s) → 403 frames at 20 fps
MOTION season-summer-light: motion +0.10 … +4.95 s after the tap (4.85 s, 16 changed frames of 403; largest change 78.9 % of the screen); picks [('25', '+1.30s'), ('mid', '+2.50s'), ('75', '+3.70s'), ('end', '+5.35s'), ('at3', '+3.10s'), ('at5', '+5.10s'), ('at7', '+7.10s'), ('at9', '+9.10s'), ('at11', '+11.10s')]; sheet 52 frames
SCENE season-summer-light: SCENEAT header +7.40 s, scene +9.95 s, delay 2.55 s (expected ≥ 0.9 s); final scene ink 13.2 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-summer-light-scene: motion +2.65 … +2.95 s after the tap (0.30 s, 16 changed frames of 403; largest change 78.9 % of the screen); in the box 834 197 952 318: changes +0.10 … +9.95 s (4 changed frames, 9.85 s); 3 box segment(s), the picks follow the last: +2.65 … +2.95 s; picks [('25', '+2.70s'), ('mid', '+2.80s'), ('75', '+2.85s'), ('end', '+3.35s'), ('at0.3', '+2.95s'), ('at0.6', '+3.25s'), ('at1.0', '+3.65s')]; sheet 0 frames
OWNER phone-light/04-season-summer.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE season-summer-light colours: final frame, scene box: yellow 3.5 %, red 0.0 %, green 4.7 %
DATE season-summer-light (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 22:29:13 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-light. Home after a cold start on: 030310002027.00:tricolor 030110002027.00:martenitsa 050610002027.00:gergyovden 062410002027.00:enyovden 110110002026.00:enlighteners 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:29 EET
TZ: Sat 2026-12-19 00:29:56 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027 (set as UTC 030308002027.00 for 030310002027.00 Europe/Sofia)
REC an-holiday-tricolor-light (emu): FRAMES: 285 recorded frames (0.00–20.33 s) → 408 frames at 20 fps
MOTION holiday-tricolor-light: motion -0.05 … +4.70 s after the tap (4.75 s, 16 changed frames of 408; largest change 83.4 % of the screen); picks [('25', '+1.10s'), ('mid', '+2.30s'), ('75', '+3.50s'), ('end', '+5.10s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 54 frames
SCENE holiday-tricolor-light: SCENEAT header +8.80 s, scene +9.35 s, delay 0.55 s (expected ≥ 0.9 s); final scene ink 23.8 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-tricolor-light-scene: motion +14.55 … +16.05 s after the tap (1.50 s, 16 changed frames of 408; largest change 83.4 % of the screen); in the box 834 197 952 318: changes +2.70 … +16.05 s (13 changed frames, 13.35 s); 4 box segment(s), the picks follow the last: +14.55 … +16.05 s; picks [('25', '+14.90s'), ('mid', '+15.30s'), ('75', '+15.65s'), ('end', '+16.45s'), ('at0.3', '+14.85s'), ('at0.6', '+15.15s'), ('at1.0', '+15.55s')]; sheet 0 frames
OWNER phone-light/1-holiday-tricolor.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE holiday-tricolor-light colours: final frame, scene box: yellow 0.0 %, red 8.3 %, green 9.3 %
DATE holiday-tricolor-light (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Mon Mar  1 10:00:02 EET 2027 (set as UTC 030108002027.00 for 030110002027.00 Europe/Sofia)
REC an-holiday-martenitsa-light (emu): FRAMES: 279 recorded frames (0.00–20.08 s) → 402 frames at 20 fps
MOTION holiday-martenitsa-light: motion +0.05 … +4.95 s after the tap (4.90 s, 14 changed frames of 402; largest change 77.0 % of the screen); picks [('25', '+1.25s'), ('mid', '+2.50s'), ('75', '+3.70s'), ('end', '+5.35s'), ('at3', '+3.05s'), ('at5', '+5.05s'), ('at7', '+7.05s'), ('at9', '+9.05s'), ('at11', '+11.05s')]; sheet 52 frames
SCENE holiday-martenitsa-light: SCENEAT header +9.05 s, scene +9.55 s, delay 0.50 s (expected ≥ 0.9 s); final scene ink 13.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-martenitsa-light-scene: motion +15.55 … +17.00 s after the tap (1.45 s, 14 changed frames of 402; largest change 77.0 % of the screen); in the box 834 197 952 318: changes +2.70 … +17.00 s (13 changed frames, 14.30 s); 4 box segment(s), the picks follow the last: +15.55 … +17.00 s; picks [('25', '+15.90s'), ('mid', '+16.25s'), ('75', '+16.60s'), ('end', '+17.40s'), ('at0.3', '+15.85s'), ('at0.6', '+16.15s'), ('at1.0', '+16.55s')]; sheet 0 frames
OWNER phone-light/1-holiday-martenitsa.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE holiday-martenitsa-light colours: final frame, scene box: yellow 0.0 %, red 4.5 %, green 0.0 %
DATE holiday-martenitsa-light (2027-03-01 10:00 EET): greeting [text="Честита Баба Марта!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Thu May  6 10:00:02 EEST 2027 (set as UTC 050607002027.00 for 050610002027.00 Europe/Sofia)
REC an-holiday-gergyovden-light (emu): FRAMES: 272 recorded frames (0.00–20.17 s) → 404 frames at 20 fps
MOTION holiday-gergyovden-light: motion -0.10 … +4.10 s after the tap (4.20 s, 17 changed frames of 404; largest change 85.5 % of the screen); picks [('25', '+0.95s'), ('mid', '+2.00s'), ('75', '+3.05s'), ('end', '+4.50s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 54 frames
SCENE holiday-gergyovden-light: SCENEAT header +8.00 s, scene +8.55 s, delay 0.55 s (expected ≥ 0.9 s); final scene ink 14.9 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-gergyovden-light-scene: motion +19.35 … +19.85 s after the tap (0.50 s, 17 changed frames of 404; largest change 85.5 % of the screen); in the box 834 197 952 318: changes -0.05 … +19.85 s (25 changed frames, 19.90 s); 6 box segment(s), the picks follow the last: +19.35 … +19.85 s; picks [('25', '+19.45s'), ('mid', '+19.60s'), ('75', '+19.70s'), ('end', '+19.85s'), ('at0.3', '+19.65s'), ('at0.6', '+19.85s'), ('at1.0', '+19.85s')]; sheet 0 frames
SCENE holiday-gergyovden-light colours: final frame, scene box: yellow 0.0 %, red 0.1 %, green 6.7 %
DATE holiday-gergyovden-light (2027-05-06 10:00 EEST): greeting [text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка и Генчо" text="Всички имена (18)" content-desc="Изп
device date now: Thu Jun 24 10:00:02 EEST 2027 (set as UTC 062407002027.00 for 062410002027.00 Europe/Sofia)
REC an-holiday-enyovden-light (emu): FRAMES: 283 recorded frames (0.00–20.28 s) → 406 frames at 20 fps
MOTION holiday-enyovden-light: motion -0.05 … +5.10 s after the tap (5.15 s, 18 changed frames of 406; largest change 92.2 % of the screen); picks [('25', '+1.20s'), ('mid', '+2.50s'), ('75', '+3.80s'), ('end', '+5.50s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
SCENE holiday-enyovden-light: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-enyovden-light-scene: motion +18.15 … +19.80 s after the tap (1.65 s, 18 changed frames of 406; largest change 92.2 % of the screen); in the box 834 197 952 318: changes -0.05 … +19.80 s (23 changed frames, 19.85 s); 6 box segment(s), the picks follow the last: +18.15 … +19.80 s; picks [('25', '+18.55s'), ('mid', '+18.95s'), ('75', '+19.35s'), ('end', '+19.95s'), ('at0.3', '+18.45s'), ('at0.6', '+18.75s'), ('at1.0', '+19.15s')]; sheet 0 frames
SCENE holiday-enyovden-light colours: final frame, scene box: yellow 0.0 %, red 0.7 %, green 7.9 %
DATE holiday-enyovden-light (2027-06-24 10:00 EEST): greeting [text="Честит Еньовден!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Еньовден!" text="Днес билките са най-лековити, а утринната роса носи здраве." text="Имен ден: Еньо, Енчо, Яна, Янко, Деян и Деница" text="Всички имена (32)" content-desc="Из
device date now: Sun Nov  1 10:00:02 EET 2026 (set as UTC 110108002026.00 for 110110002026.00 Europe/Sofia)
REC an-holiday-enlighteners-light (emu): FRAMES: 281 recorded frames (0.00–20.20 s) → 405 frames at 20 fps
MOTION holiday-enlighteners-light: motion +0.20 … +4.55 s after the tap (4.35 s, 13 changed frames of 405; largest change 83.5 % of the screen); picks [('25', '+1.25s'), ('mid', '+2.35s'), ('75', '+3.45s'), ('end', '+4.95s'), ('at3', '+3.20s'), ('at5', '+5.20s'), ('at7', '+7.20s'), ('at9', '+9.20s'), ('at11', '+11.20s')]; sheet 51 frames
SCENE holiday-enlighteners-light: SCENEAT header +9.95 s, scene +10.40 s, delay 0.45 s (expected ≥ 0.9 s); final scene ink 12.7 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-enlighteners-light-scene: motion +9.95 … +17.80 s after the tap (7.85 s, 13 changed frames of 405; largest change 83.5 % of the screen); in the box 834 197 952 318: changes +2.90 … +19.70 s (28 changed frames, 16.80 s); 4 box segment(s), the picks follow the last: +9.95 … +17.80 s; picks [('25', '+11.90s'), ('mid', '+13.85s'), ('75', '+15.80s'), ('end', '+18.20s'), ('at0.3', '+10.25s'), ('at0.6', '+10.55s'), ('at1.0', '+10.95s')]; sheet 0 frames
SCENE holiday-enlighteners-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-light (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
device date now: Sun Dec  6 10:00:02 EET 2026 (set as UTC 120608002026.00 for 120610002026.00 Europe/Sofia)
REC an-holiday-nikulden-light (emu): FRAMES: 286 recorded frames (0.00–20.17 s) → 404 frames at 20 fps
MOTION holiday-nikulden-light: motion +0.15 … +4.40 s after the tap (4.25 s, 15 changed frames of 404; largest change 85.4 % of the screen); picks [('25', '+1.20s'), ('mid', '+2.25s'), ('75', '+3.30s'), ('end', '+4.80s'), ('at3', '+3.15s'), ('at5', '+5.15s'), ('at7', '+7.15s'), ('at9', '+9.15s'), ('at11', '+11.15s')]; sheet 53 frames
SCENE holiday-nikulden-light: SCENEAT header +8.70 s, scene +12.35 s, delay 3.65 s (expected ≥ 0.9 s); final scene ink 18.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-nikulden-light-scene: motion +12.85 … +14.85 s after the tap (2.00 s, 15 changed frames of 404; largest change 85.4 % of the screen); in the box 834 197 952 318: changes +2.55 … +14.85 s (7 changed frames, 12.30 s); 3 box segment(s), the picks follow the last: +12.85 … +14.85 s; picks [('25', '+13.35s'), ('mid', '+13.85s'), ('75', '+14.35s'), ('end', '+15.25s'), ('at0.3', '+13.15s'), ('at0.6', '+13.45s'), ('at1.0', '+13.85s')]; sheet 0 frames
SCENE holiday-nikulden-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-light (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:01 UTC
device date now: Fri Dec 18 22:35:48 UTC 2026
B-holiday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-light. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:36 EET
TZ: Sat 2026-12-19 00:36:23 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026 (set as UTC 121708002026.00 for 121710002026.00 Europe/Sofia)
REC an-birthday-birthday-light (emu): FRAMES: 277 recorded frames (0.00–20.18 s) → 404 frames at 20 fps
MOTION birthday-birthday-light: motion +0.10 … +5.80 s after the tap (5.70 s, 17 changed frames of 404; largest change 85.8 % of the screen); picks [('25', '+1.50s'), ('mid', '+2.95s'), ('75', '+4.35s'), ('end', '+6.20s'), ('at3', '+3.10s'), ('at5', '+5.10s'), ('at7', '+7.10s'), ('at9', '+9.10s'), ('at11', '+11.10s')]; sheet 54 frames
SCENE birthday-birthday-light: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION birthday-birthday-light-scene: motion +18.80 … +19.75 s after the tap (0.95 s, 17 changed frames of 404; largest change 85.8 % of the screen); in the box 834 197 952 318: changes +0.10 … +19.75 s (19 changed frames, 19.65 s); 5 box segment(s), the picks follow the last: +18.80 … +19.75 s; picks [('25', '+19.00s'), ('mid', '+19.25s'), ('75', '+19.50s'), ('end', '+19.85s'), ('at0.3', '+19.10s'), ('at0.6', '+19.40s'), ('at1.0', '+19.80s')]; sheet 0 frames
OWNER phone-light/2-birthday.jpg ← the scene box (834 197 952 318), at1.0 of its last motion
SCENE birthday-birthday-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-light (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY light: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY light: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 22:37:32 UTC 2026
B-birthday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-light. Home after a cold start on: 050610002040.00:easter-on-gergyovden-2040 (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:38 EET
TZ: Sat 2026-12-19 00:38:10 EET; persist.sys.timezone Europe/Sofia
device date now: Sun May  6 10:00:02 EEST 2040 (set as UTC 050607002040.00 for 050610002040.00 Europe/Sofia)
REC an-holiday-easter-on-gergyovden-2040-light (emu): FRAMES: 288 recorded frames (0.00–20.36 s) → 408 frames at 20 fps
MOTION holiday-easter-on-gergyovden-2040-light: motion -0.05 … +4.40 s after the tap (4.45 s, 16 changed frames of 408; largest change 90.5 % of the screen); picks [('25', '+1.05s'), ('mid', '+2.15s'), ('75', '+3.25s'), ('end', '+4.80s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 54 frames
SCENE holiday-easter-on-gergyovden-2040-light: SCENEAT header +8.15 s, scene +8.65 s, delay 0.50 s (expected ≥ 0.9 s); final scene ink 28.4 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-easter-on-gergyovden-2040-light-scene: motion +19.75 … +20.00 s after the tap (0.25 s, 16 changed frames of 408; largest change 90.5 % of the screen); in the box 834 197 952 318: changes -0.05 … +20.00 s (27 changed frames, 20.05 s); 6 box segment(s), the picks follow the last: +19.75 … +20.00 s; picks [('25', '+19.80s'), ('mid', '+19.85s'), ('75', '+19.90s'), ('end', '+20.05s'), ('at0.3', '+20.05s'), ('at0.6', '+20.05s'), ('at1.0', '+20.05s')]; sheet 0 frames
SCENE holiday-easter-on-gergyovden-2040-light colours: final frame, scene box: yellow 0.0 %, red 18.2 %, green 0.0 %
DATE holiday-easter-on-gergyovden-2040-light (2040-05-06 10:00 EEST): greeting [text="Христос воскресе!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Христос воскресе!" text="Воистина воскресе! Честит Великден на всички!" text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка, Генчо, Велико, Велика, Величко, Величка и Велин" text="
timezone → Etc/UTC: prop Etc/UTC; device Sun 2040-05-06 07:00 UTC
device date now: Fri Dec 18 22:39:12 UTC 2026
B-holiday-light: FATAL(any process)=0 of the app=0 ANR=0
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:39 EET
TZ: Sat 2026-12-19 00:39:48 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar 17 10:00:02 EET 2027 (set as UTC 031708002027.00 for 031710002027.00 Europe/Sofia)
ONTHISDAY 17.03.2027 (light): „На този ден“ SHOWN (expected)
timezone → Etc/UTC: prop Etc/UTC; device Wed 2027-03-17 08:00 UTC
device date now: Fri Dec 18 22:40:36 UTC 2026
## B-worm-light. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-light: „За теб“ not on Home: text="Св Св Св Св Св Св Св Св Св Св Св Св Св Св Св Св" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страниц
## B-surprise-light. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-light (emu): FRAMES: 138 recorded frames (0.00–10.24 s) → 206 frames at 20 fps
MOTION worm-surprise-light: motion +2.80 … +9.95 s after the tap (7.15 s, 14 changed frames of 206; largest change 88.7 % of the screen); picks [('25', '+4.55s'), ('mid', '+6.35s'), ('75', '+8.15s'), ('end', '+9.95s'), ('at2', '+4.80s'), ('at3', '+5.80s'), ('at4', '+6.80s')]; sheet 31 frames
SURPRISE-light: text="Още една" text="Към книгата" 
## B-quiz-light. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-light (emu): FRAMES: 134 recorded frames (0.00–6.14 s) → 124 frames at 20 fps
MOTION quiz-q1-light: motion +1.45 … +2.50 s after the tap (1.05 s, 6 changed frames of 124; largest change 19.9 % of the screen); picks [('25', '+1.70s'), ('mid', '+1.95s'), ('75', '+2.20s'), ('end', '+2.90s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 28 frames
OWNER phone-light/quiz-q1.jpg ← quiz-q1-light-at0.5
QUIZ-light q1: WRONG (recording quiz-q1-light: jug expected)
REC an-quiz-q2-light (emu): FRAMES: 135 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q2-light: motion +1.45 … +2.70 s after the tap (1.25 s, 7 changed frames of 124; largest change 18.4 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.05s'), ('75', '+2.35s'), ('end', '+3.10s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 23 frames
OWNER phone-light/quiz-q2.jpg ← quiz-q2-light-at0.5
QUIZ-light q2: WRONG (recording quiz-q2-light: jug expected)
REC an-quiz-q3-light (emu): FRAMES: 136 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q3-light: motion +1.40 … +2.75 s after the tap (1.35 s, 6 changed frames of 124; largest change 20.9 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.05s'), ('75', '+2.40s'), ('end', '+3.15s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 24 frames
OWNER phone-light/quiz-q3.jpg ← quiz-q3-light-at0.5
QUIZ-light q3: WRONG (recording quiz-q3-light: jug expected)
REC an-quiz-q4-light (emu): FRAMES: 132 recorded frames (0.00–6.17 s) → 124 frames at 20 fps
MOTION quiz-q4-light: motion +1.45 … +2.50 s after the tap (1.05 s, 5 changed frames of 124; largest change 21.2 % of the screen); picks [('25', '+1.70s'), ('mid', '+1.95s'), ('75', '+2.20s'), ('end', '+2.90s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 28 frames
OWNER phone-light/quiz-q4.jpg ← quiz-q4-light-at0.5
QUIZ-light q4: WRONG (recording quiz-q4-light: jug expected)
REC an-quiz-q5-light (emu): FRAMES: 137 recorded frames (0.00–6.21 s) → 125 frames at 20 fps
MOTION quiz-q5-light: motion +1.45 … +2.70 s after the tap (1.25 s, 6 changed frames of 125; largest change 18.8 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.05s'), ('75', '+2.35s'), ('end', '+3.10s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 23 frames
OWNER phone-light/quiz-q5.jpg ← quiz-q5-light-at0.5
QUIZ-light q5: WRONG (recording quiz-q5-light: jug expected)
REC an-quiz-result-partial-light (emu): FRAMES: 217 recorded frames (0.00–9.22 s) → 185 frames at 20 fps
MOTION quiz-result-partial-light: motion +1.45 … +2.00 s after the tap (0.55 s, 2 changed frames of 185; largest change 28.4 % of the screen); picks [('25', '+1.55s'), ('mid', '+1.70s'), ('75', '+1.85s'), ('end', '+2.40s'), ('at0.8', '+2.25s'), ('at1.5', '+2.95s')]; sheet 36 frames
QUIZ-light result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="0/5" text="0 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-light answers learned: Първа копка|Пролетта на варварите|Организирано читалищно дело|Театрален кръжец и зараждане на идеята|Нора Робъртс|
REC an-quiz-right-light (emu): FRAMES: 137 recorded frames (0.00–6.23 s) → 125 frames at 20 fps
MOTION quiz-right-light: motion +1.45 … +2.60 s after the tap (1.15 s, 6 changed frames of 125; largest change 14.4 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.00s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 29 frames
OWNER phone-light/40-quiz-kaval.jpg ← quiz-right-light-at0.5
QUIZ-light pass 2 q1: RIGHT
QUIZ-light pass 2 q2: RIGHT
QUIZ-light pass 2 q3: RIGHT
QUIZ-light pass 2 q4: RIGHT
QUIZ-light pass 2 q5: RIGHT
REC an-quiz-result-full-light (emu): FRAMES: 231 recorded frames (0.00–10.25 s) → 206 frames at 20 fps
MOTION quiz-result-full-light: motion +1.65 … +3.20 s after the tap (1.55 s, 8 changed frames of 206; largest change 23.0 % of the screen); picks [('25', '+2.00s'), ('mid', '+2.40s'), ('75', '+2.80s'), ('end', '+3.60s'), ('at0.8', '+2.45s'), ('at1.5', '+3.15s'), ('at2.5', '+4.15s')]; sheet 32 frames
OWNER phone-light/42-quiz-wreath-gold.jpg ← quiz-result-full-light-end
QUIZ-light result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-light: FATAL(any process)=0 of the app=0 ANR=0
## B-np-light. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-light (emu): FRAMES: 267 recorded frames (0.00–12.31 s) → 247 frames at 20 fps
MOTION np-press-light: motion +2.35 … +4.50 s after the tap (2.15 s, 10 changed frames of 247; largest change 77.9 % of the screen); picks [('25', '+2.85s'), ('mid', '+3.40s'), ('75', '+3.95s'), ('end', '+4.90s'), ('at0.5', '+2.85s'), ('at1.0', '+3.35s'), ('at1.5', '+3.85s')]; sheet 38 frames
NP-light first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-light CACHED article reopened: page label after [ 2669 2738 2737 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-light (emu): FRAMES: 135 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION np-cached-light: motion +2.25 … +2.65 s after the tap (0.40 s, 3 changed frames of 125; largest change 36.9 % of the screen); picks [('25', '+2.35s'), ('mid', '+2.45s'), ('75', '+2.55s'), ('end', '+3.05s')]; sheet 27 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-light (emu): FRAMES: 274 recorded frames (0.00–14.16 s) → 284 frames at 20 fps
MOTION np-press-slow-light: motion +2.30 … +9.25 s after the tap (6.95 s, 33 changed frames of 284; largest change 77.1 % of the screen); picks [('25', '+4.00s'), ('mid', '+5.75s'), ('75', '+7.50s'), ('end', '+9.65s'), ('at0.5', '+2.80s'), ('at1', '+3.30s'), ('at2', '+4.30s'), ('at3', '+5.30s')]; sheet 39 frames
OWNER phone-light/43-newspaper-press.jpg ← np-press-slow-light-at1
NP-light second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-light: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-light. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-light (emu): FRAMES: 201 recorded frames (0.00–12.10 s) → 243 frames at 20 fps
MOTION tl-light: motion +1.45 … +9.00 s after the tap (7.55 s, 30 changed frames of 243; largest change 24.4 % of the screen); picks [('25', '+3.30s'), ('mid', '+5.20s'), ('75', '+7.10s'), ('end', '+9.40s'), ('at0.9', '+2.35s'), ('at1.3', '+2.75s'), ('at2.2', '+3.65s')]; sheet 37 frames
OWNER phone-light/44-timeline-quill.jpg ← tl-light-at1.3
TIMELINE-light jank (4 recorded swipes): frames 56, janky 55 (98.21%), p50 400ms, p90 500ms, p95 500ms, p99 550ms, slow UI thread 40
## B-join-light. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-light before: consent [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line absent
REC an-join-heart-light (emu): FRAMES: 198 recorded frames (0.00–9.37 s) → 188 frames at 20 fps
MOTION join-heart-light: motion +1.55 … +3.75 s after the tap (2.20 s, 10 changed frames of 188; largest change 20.1 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.65s'), ('75', '+3.20s'), ('end', '+4.15s'), ('at0.6', '+2.15s'), ('at1.2', '+2.75s'), ('at2', '+3.55s')]; sheet 32 frames
OWNER phone-light/45-join-heart.jpg ← join-heart-light-at1.2
JOIN-light after the consent tap: consent [checkable=true checked=true bounds=[42,1445][1038,1709]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-light consent unticked again: [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line hidden
JOIN-light: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-light. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-light: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-light (emu): FRAMES: 159 recorded frames (0.00–8.27 s) → 166 frames at 20 fps
MOTION emb-knot-light: motion +2.10 … +3.60 s after the tap (1.50 s, 11 changed frames of 166; largest change 9.7 % of the screen); in the box 42 317 1038 1313: changes +2.10 … +5.50 s (8 changed frames, 3.40 s); 2 box segment(s), the picks follow the last: +2.10 … +3.60 s; picks [('25', '+2.45s'), ('mid', '+2.85s'), ('75', '+3.20s'), ('end', '+4.00s'), ('at0.4', '+2.50s'), ('at0.8', '+2.90s'), ('at1.2', '+3.30s'), ('at1.6', '+3.70s')]; sheet 29 frames
OWNER phone-light/46-embroidery-knot.jpg ← emb-knot-light-at0.8
EMB-light after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-light: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-light. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-light (emu): FRAMES: 327 recorded frames (0.00–18.19 s) → 365 frames at 20 fps
MOTION onb-door-light: motion +8.00 … +9.75 s after the tap (1.75 s, 14 changed frames of 365; largest change 87.7 % of the screen); in the box 162 192 918 1152: changes +2.80 … +9.75 s (10 changed frames, 6.95 s); 2 box segment(s), the picks follow the last: +8.00 … +9.75 s; picks [('25', '+8.40s'), ('mid', '+8.85s'), ('75', '+9.30s'), ('end', '+10.15s'), ('at0.5', '+8.50s'), ('at1', '+9.00s'), ('at2', '+10.00s')]; sheet 50 frames
OWNER phone-light/30-onboarding-door.jpg ← onb-door-light-mid
ONB-light page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-light (emu): FRAMES: 188 recorded frames (0.00–9.23 s) → 186 frames at 20 fps
MOTION onb-book-light: motion +1.80 … +3.70 s after the tap (1.90 s, 7 changed frames of 186; largest change 14.5 % of the screen); in the box 162 192 918 1152: changes +1.80 … +3.70 s (7 changed frames, 1.90 s); 1 box segment(s), the picks follow the last: +1.80 … +3.70 s; picks [('25', '+2.25s'), ('mid', '+2.75s'), ('75', '+3.20s'), ('end', '+4.10s'), ('at0.6', '+2.40s'), ('at1.2', '+3.00s'), ('at2', '+3.80s')]; sheet 28 frames
OWNER phone-light/31-onboarding-book.jpg ← onb-book-light-mid
ONB-light page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-light (emu): FRAMES: 180 recorded frames (0.00–9.22 s) → 185 frames at 20 fps
MOTION onb-horo-light: motion +2.25 … +3.90 s after the tap (1.65 s, 7 changed frames of 185; largest change 32.2 % of the screen); in the box 162 192 918 1152: changes +2.25 … +3.90 s (7 changed frames, 1.65 s); 1 box segment(s), the picks follow the last: +2.25 … +3.90 s; picks [('25', '+2.65s'), ('mid', '+3.05s'), ('75', '+3.45s'), ('end', '+4.30s'), ('at0.6', '+2.85s'), ('at1.2', '+3.45s'), ('at2', '+4.25s')]; sheet 32 frames
OWNER phone-light/32-onboarding-horo.jpg ← onb-horo-light-mid
ONB-light page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ONB-light: FATAL(any process)=0 of the app=0 ANR=0
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## B99. Summary lines
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34bl_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34bl_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 32 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2848 мс, последен 2556 мс | Пълно показване: медиана 3051 мс, последно 2963 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2848 мс, последен 2556 мс" text="Пълно показване: медиана 3051 мс, последно 2963 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4241', '5648', '6063', '6354', '6651', '6942', '7317', '7611', '7955', '8268', '8567', '8847', '9074', '9302', '9503', '9725', '10006', '10268', '10571', '10852', '11136', '11394', '11742', '12736', '13399', '15879', '16444']): 2724 in 66 groups
     812  W/Codec2Client: query -- param skipped: index = #.
     569  W/ColorUtils: expected specified color aspects (#:#:#:#)
     245  W/HWUI: Image decoding logging dropped!
     203  E/MediaCodec: Media Quality Service not found.
     203  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     203  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      59  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      40  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      40  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      40  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      40  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      40  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      40  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      40  W/HWUI: Unknown dataspace #
      40  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/g.chyavorec.app: Suspending all threads took: #.#ms
       8  W/AMessage: failed to deliver message as target handler # is gone.
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#dc#d
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#d#e
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       4  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#b-#-#-bc#-a#dce#f, generation=#)
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#b#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@c#f
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object n#.t(java.lang.Object)
       2  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at yk# il#.i(long, java.lang.String)(r
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@f#cf#
       2  W/g.chyavorec.app: Long monitor contention with owner rg# connect https://release-assets.githubusercontent.com/... (#) at void u#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=cd#b#d-#faf-#c-#d#-a#d#ffa#, generation=#)
contact sheets: 33 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4241', '5648', '6063', '6354', '6651', '6942', '7317', '7611', '7955', '8268', '8567', '8847', '9074', '9302', '9503', '9725', '10006', '10268', '10571', '10852', '11136', '11394', '11742', '12736', '13399', '15879', '16444']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 179
   skipped-frames events=179 max=172 total=9480
== Davey: 444
   davey events=444 max=3577ms median=908ms
== NativeLink: 40
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34bm_36x

```
part w34bm_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3883 ms
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## B0-reduced. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B-season-reduced. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:35 EET
TZ: Fri 2026-12-18 22:35:08 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026
REC an-season-autumn-reduced (emu): FRAMES: 439 recorded frames (0.00–20.29 s) → 407 frames at 20 fps
MOTION season-autumn-reduced reduced: motion +2.40 … +3.15 s after the tap (0.75 s, 4 changed frames of 407; largest change 92.4 % of the screen) → changes for 0.75 s (see the sheet); picks [('first', '+2.40s'), ('plus0.2s', '+2.60s'), ('end', '+3.55s'), ('at3', '+5.40s'), ('at5', '+7.40s'), ('at7', '+9.40s'), ('at9', '+11.40s'), ('at11', '+13.40s')]; sheet 51 frames
SCENE season-autumn-reduced: SCENEAT header +7.15 s, the scene box never changed after it; final scene ink 7.4 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-autumn-reduced colours: final frame, scene box: yellow 0.0 %, red 0.4 %, green 0.0 %
DATE season-autumn-reduced (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:00 UTC
device date now: Fri Dec 18 20:36:01 UTC 2026
B-season-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-season-reduced. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:36 EET
TZ: Fri 2026-12-18 22:36:28 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026
REC an-season-winter-reduced (emu): FRAMES: 429 recorded frames (0.00–20.09 s) → 403 frames at 20 fps
MOTION season-winter-reduced reduced: motion +0.00 … +0.20 s after the tap (0.20 s, 2 changed frames of 403; largest change 0.3 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.00s'), ('plus0.2s', '+0.20s'), ('end', '+0.60s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 52 frames
SCENE season-winter-reduced: SCENEAT header +5.85 s, scene +5.95 s, delay 0.10 s (expected ≥ 0.9 s); final scene ink 12.4 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-winter-reduced colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-reduced (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк 
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:00 UTC
device date now: Fri Dec 18 20:37:21 UTC 2026
B-season-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-season-reduced. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:37 EET
TZ: Fri 2026-12-18 22:37:48 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027
REC an-season-spring-reduced (emu): FRAMES: 424 recorded frames (0.00–20.32 s) → 407 frames at 20 fps
MOTION season-spring-reduced reduced: motion -0.10 … +0.10 s after the tap (0.20 s, 2 changed frames of 407; largest change 0.1 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '-0.10s'), ('plus0.2s', '+0.10s'), ('end', '+0.50s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 52 frames
SCENE season-spring-reduced: SCENEAT header +6.20 s, scene +7.95 s, delay 1.75 s (expected ≥ 0.9 s); final scene ink 10.6 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-spring-reduced colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 8.4 %
DATE season-spring-reduced (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-04-15 07:00 UTC
device date now: Fri Dec 18 20:38:40 UTC 2026
B-season-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-season-reduced. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:39 EET
TZ: Fri 2026-12-18 22:39:07 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027
REC an-season-summer-reduced (emu): FRAMES: 441 recorded frames (0.00–20.17 s) → 404 frames at 20 fps
MOTION season-summer-reduced reduced: motion +2.30 … +3.10 s after the tap (0.80 s, 4 changed frames of 404; largest change 92.4 % of the screen) → changes for 0.80 s (see the sheet); picks [('first', '+2.30s'), ('plus0.2s', '+2.50s'), ('end', '+3.50s'), ('at3', '+5.30s'), ('at5', '+7.30s'), ('at7', '+9.30s'), ('at9', '+11.30s'), ('at11', '+13.30s')]; sheet 50 frames
SCENE season-summer-reduced: SCENEAT header +5.80 s, scene +7.30 s, delay 1.50 s (expected ≥ 0.9 s); final scene ink 13.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-summer-reduced colours: final frame, scene box: yellow 3.6 %, red 0.0 %, green 4.7 %
DATE season-summer-reduced (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 20:39:58 UTC 2026
B-season-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-reduced. Home after a cold start on: 030310002027.00:tricolor 030110002027.00:martenitsa 050610002027.00:gergyovden 062410002027.00:enyovden 110110002026.00:enlighteners 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:40 EET
TZ: Fri 2026-12-18 22:40:25 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027
REC an-holiday-tricolor-reduced (emu): FRAMES: 450 recorded frames (0.00–20.45 s) → 410 frames at 20 fps
MOTION holiday-tricolor-reduced reduced: motion -0.05 … +0.35 s after the tap (0.40 s, 4 changed frames of 410; largest change 0.2 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '-0.05s'), ('plus0.2s', '+0.15s'), ('end', '+0.75s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 56 frames
SCENE holiday-tricolor-reduced: SCENEAT header +6.60 s, the scene box never changed after it; final scene ink 23.8 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-tricolor-reduced colours: final frame, scene box: yellow 0.0 %, red 8.5 %, green 9.3 %
DATE holiday-tricolor-reduced (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-holiday-martenitsa-reduced (emu): FRAMES: 441 recorded frames (0.00–20.07 s) → 402 frames at 20 fps
MOTION holiday-martenitsa-reduced reduced: motion +2.15 … +2.75 s after the tap (0.60 s, 5 changed frames of 402; largest change 92.4 % of the screen) → changes for 0.60 s (see the sheet); picks [('first', '+2.15s'), ('plus0.2s', '+2.35s'), ('end', '+3.15s'), ('at3', '+5.15s'), ('at5', '+7.15s'), ('at7', '+9.15s'), ('at9', '+11.15s'), ('at11', '+13.15s')]; sheet 59 frames
SCENE holiday-martenitsa-reduced: SCENEAT header +6.00 s, scene +6.05 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 13.6 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-martenitsa-reduced colours: final frame, scene box: yellow 0.0 %, red 4.5 %, green 0.0 %
DATE holiday-martenitsa-reduced (2027-03-01 10:00 EET): greeting [text="Честита Баба Марта!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Thu May  6 10:00:02 EEST 2027
REC an-holiday-gergyovden-reduced (emu): FRAMES: 449 recorded frames (0.00–20.43 s) → 409 frames at 20 fps
MOTION holiday-gergyovden-reduced reduced: motion +2.40 … +3.20 s after the tap (0.80 s, 5 changed frames of 409; largest change 92.4 % of the screen) → changes for 0.80 s (see the sheet); picks [('first', '+2.40s'), ('plus0.2s', '+2.60s'), ('end', '+3.60s'), ('at3', '+5.40s'), ('at5', '+7.40s'), ('at7', '+9.40s'), ('at9', '+11.40s'), ('at11', '+13.40s')]; sheet 51 frames
SCENE holiday-gergyovden-reduced: SCENEAT header +7.60 s, the scene box never changed after it; final scene ink 15.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-gergyovden-reduced colours: final frame, scene box: yellow 0.0 %, red 0.1 %, green 6.8 %
DATE holiday-gergyovden-reduced (2027-05-06 10:00 EEST): greeting [text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка и Генчо" text="Всички имена (18)" content-desc="Изп
device date now: Thu Jun 24 10:00:02 EEST 2027
REC an-holiday-enyovden-reduced (emu): FRAMES: 444 recorded frames (0.00–20.22 s) → 405 frames at 20 fps
MOTION holiday-enyovden-reduced reduced: motion +0.05 … +0.05 s after the tap (0.00 s, 1 changed frames of 405; largest change 0.1 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.05s'), ('plus0.2s', '+0.25s'), ('end', '+0.45s'), ('at3', '+3.05s'), ('at5', '+5.05s'), ('at7', '+7.05s'), ('at9', '+9.05s'), ('at11', '+11.05s')]; sheet 48 frames
SCENE holiday-enyovden-reduced: SCENEAT header +5.70 s, scene +5.85 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 16.0 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-enyovden-reduced colours: final frame, scene box: yellow 0.0 %, red 0.6 %, green 8.0 %
DATE holiday-enyovden-reduced (2027-06-24 10:00 EEST): greeting [text="Честит Еньовден!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Еньовден!" text="Днес билките са най-лековити, а утринната роса носи здраве." text="Имен ден: Еньо, Енчо, Яна, Янко, Деян и Деница" text="Всички имена (32)" content-desc="Из
device date now: Sun Nov  1 10:00:02 EET 2026
REC an-holiday-enlighteners-reduced (emu): FRAMES: 441 recorded frames (0.00–20.09 s) → 403 frames at 20 fps
MOTION holiday-enlighteners-reduced reduced: motion +2.10 … +2.80 s after the tap (0.70 s, 5 changed frames of 403; largest change 92.4 % of the screen) → changes for 0.70 s (see the sheet); picks [('first', '+2.10s'), ('plus0.2s', '+2.30s'), ('end', '+3.20s'), ('at3', '+5.10s'), ('at5', '+7.10s'), ('at7', '+9.10s'), ('at9', '+11.10s'), ('at11', '+13.10s')]; sheet 50 frames
SCENE holiday-enlighteners-reduced: SCENEAT header +6.05 s, scene +6.20 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 11.9 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-enlighteners-reduced colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-reduced (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
device date now: Sun Dec  6 10:00:02 EET 2026
REC an-holiday-nikulden-reduced (emu): FRAMES: 442 recorded frames (0.00–20.02 s) → 401 frames at 20 fps
MOTION holiday-nikulden-reduced reduced: motion -0.05 … +0.15 s after the tap (0.20 s, 2 changed frames of 401; largest change 0.2 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '-0.05s'), ('plus0.2s', '+0.15s'), ('end', '+0.55s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 52 frames
SCENE holiday-nikulden-reduced: SCENEAT header +5.65 s, scene +5.90 s, delay 0.25 s (expected ≥ 0.9 s); final scene ink 18.7 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-nikulden-reduced colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-reduced (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:00 UTC
device date now: Fri Dec 18 20:45:13 UTC 2026
B-holiday-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-reduced. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:45 EET
TZ: Fri 2026-12-18 22:45:40 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-reduced (emu): FRAMES: 436 recorded frames (0.00–20.09 s) → 403 frames at 20 fps
MOTION birthday-birthday-reduced reduced: motion +2.20 … +2.90 s after the tap (0.70 s, 5 changed frames of 403; largest change 92.4 % of the screen) → changes for 0.70 s (see the sheet); picks [('first', '+2.20s'), ('plus0.2s', '+2.40s'), ('end', '+3.30s'), ('at3', '+5.20s'), ('at5', '+7.20s'), ('at7', '+9.20s'), ('at9', '+11.20s'), ('at11', '+13.20s')]; sheet 50 frames
SCENE birthday-birthday-reduced: SCENEAT header +5.70 s, scene +5.85 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 16.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE birthday-birthday-reduced colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-reduced (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY reduced: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY reduced: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:00 UTC
device date now: Fri Dec 18 20:46:36 UTC 2026
B-birthday-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-reduced. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-reduced: „За теб“ after 5 swipes; HDR 'За теб': text 1622..1692 (h 70 px), next node top 1734 (gap 42 px)
REC an-worm-home-reduced (emu): FRAMES: 180 recorded frames (0.00–8.14 s) → 164 frames at 20 fps
MOTION worm-home-reduced reduced: motion +0.35 … +2.70 s after the tap (2.35 s, 9 changed frames of 164; largest change 67.5 % of the screen) → changes for 2.35 s (see the sheet); picks [('first', '+0.35s'), ('plus0.2s', '+0.55s'), ('end', '+3.10s'), ('at0.8', '+1.15s'), ('at1.2', '+1.55s'), ('at1.8', '+2.15s'), ('at2.5', '+2.85s')]; sheet 31 frames
WORM-reduced after: HDR 'За теб': text 1619..1689 (h 70 px), next node top 1731 (gap 42 px)
## B-surprise-reduced. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-reduced (emu): FRAMES: 212 recorded frames (0.00–10.37 s) → 208 frames at 20 fps
MOTION worm-surprise-reduced reduced: motion +1.50 … +3.10 s after the tap (1.60 s, 6 changed frames of 208; largest change 88.2 % of the screen) → changes for 1.60 s (see the sheet); picks [('first', '+1.50s'), ('plus0.2s', '+1.70s'), ('end', '+3.50s'), ('at2', '+3.50s'), ('at3', '+4.50s'), ('at4', '+5.50s')]; sheet 33 frames
SURPRISE-reduced: text="Още една" text="Към книгата" 
## B-quiz-reduced. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-reduced (emu): FRAMES: 148 recorded frames (0.00–6.19 s) → 125 frames at 20 fps
MOTION quiz-q1-reduced reduced: motion +0.50 … +1.80 s after the tap (1.30 s, 4 changed frames of 125; largest change 13.2 % of the screen) → changes for 1.30 s (see the sheet); picks [('first', '+0.50s'), ('plus0.2s', '+0.70s'), ('end', '+2.20s'), ('at0.5', '+1.00s'), ('at1.0', '+1.50s')]; sheet 24 frames
QUIZ-reduced q1: RIGHT (recording quiz-q1-reduced: kaval expected)
REC an-quiz-q2-reduced (emu): FRAMES: 146 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q2-reduced reduced: motion +1.45 … +1.95 s after the tap (0.50 s, 3 changed frames of 124; largest change 20.2 % of the screen) → changes for 0.50 s (see the sheet); picks [('first', '+1.45s'), ('plus0.2s', '+1.65s'), ('end', '+2.35s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 29 frames
QUIZ-reduced q2: WRONG (recording quiz-q2-reduced: jug expected)
REC an-quiz-q3-reduced (emu): FRAMES: 147 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION quiz-q3-reduced reduced: motion +1.40 … +1.90 s after the tap (0.50 s, 3 changed frames of 125; largest change 18.5 % of the screen) → changes for 0.50 s (see the sheet); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+2.30s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 30 frames
QUIZ-reduced q3: WRONG (recording quiz-q3-reduced: jug expected)
REC an-quiz-q4-reduced (emu): FRAMES: 145 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q4-reduced reduced: motion +1.45 … +1.95 s after the tap (0.50 s, 3 changed frames of 124; largest change 21.0 % of the screen) → changes for 0.50 s (see the sheet); picks [('first', '+1.45s'), ('plus0.2s', '+1.65s'), ('end', '+2.35s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 29 frames
QUIZ-reduced q4: WRONG (recording quiz-q4-reduced: jug expected)
REC an-quiz-q5-reduced (emu): FRAMES: 148 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q5-reduced reduced: motion +1.40 … +1.60 s after the tap (0.20 s, 2 changed frames of 124; largest change 21.3 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+2.00s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 24 frames
QUIZ-reduced q5: WRONG (recording quiz-q5-reduced: jug expected)
REC an-quiz-result-partial-reduced (emu): FRAMES: 224 recorded frames (0.00–9.27 s) → 186 frames at 20 fps
MOTION quiz-result-partial-reduced reduced: motion +1.40 … +1.60 s after the tap (0.20 s, 2 changed frames of 186; largest change 31.3 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+2.00s'), ('at0.8', '+2.20s'), ('at1.5', '+2.90s')]; sheet 30 frames
QUIZ-reduced result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-reduced answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
REC an-quiz-right-reduced (emu): FRAMES: 146 recorded frames (0.00–6.18 s) → 125 frames at 20 fps
MOTION quiz-right-reduced reduced: motion +1.40 … +2.35 s after the tap (0.95 s, 4 changed frames of 125; largest change 13.2 % of the screen) → changes for 0.95 s (see the sheet); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+2.75s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
QUIZ-reduced pass 2 q1: RIGHT
QUIZ-reduced pass 2 q2: RIGHT
QUIZ-reduced pass 2 q3: RIGHT
QUIZ-reduced pass 2 q4: RIGHT
QUIZ-reduced pass 2 q5: RIGHT
REC an-quiz-result-full-reduced (emu): FRAMES: 246 recorded frames (0.00–10.22 s) → 205 frames at 20 fps
MOTION quiz-result-full-reduced reduced: motion +1.30 … +1.80 s after the tap (0.50 s, 3 changed frames of 205; largest change 25.1 % of the screen) → changes for 0.50 s (see the sheet); picks [('first', '+1.30s'), ('plus0.2s', '+1.50s'), ('end', '+2.20s'), ('at0.8', '+2.10s'), ('at1.5', '+2.80s'), ('at2.5', '+3.80s')]; sheet 37 frames
QUIZ-reduced result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-np-reduced. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-reduced (emu): FRAMES: 289 recorded frames (0.00–12.34 s) → 248 frames at 20 fps
MOTION np-press-reduced reduced: motion +0.45 … +2.75 s after the tap (2.30 s, 8 changed frames of 248; largest change 71.9 % of the screen) → changes for 2.30 s (see the sheet); picks [('first', '+0.45s'), ('plus0.2s', '+0.65s'), ('end', '+3.15s'), ('at0.5', '+0.95s'), ('at1.0', '+1.45s'), ('at1.5', '+1.95s')]; sheet 39 frames
NP-reduced first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-reduced CACHED article reopened: page label after [ 2361 2312 2563 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-reduced (emu): FRAMES: 142 recorded frames (0.00–6.19 s) → 125 frames at 20 fps
MOTION np-cached-reduced reduced: motion +0.45 … +2.25 s after the tap (1.80 s, 6 changed frames of 125; largest change 81.8 % of the screen) → changes for 1.80 s (see the sheet); picks [('first', '+0.45s'), ('plus0.2s', '+0.65s'), ('end', '+2.65s')]; sheet 27 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-reduced (emu): FRAMES: 337 recorded frames (0.00–14.36 s) → 288 frames at 20 fps
MOTION np-press-slow-reduced reduced: motion +0.45 … +1.70 s after the tap (1.25 s, 4 changed frames of 288; largest change 81.9 % of the screen) → changes for 1.25 s (see the sheet); picks [('first', '+0.45s'), ('plus0.2s', '+0.65s'), ('end', '+2.10s'), ('at1', '+1.45s'), ('at2', '+2.45s'), ('at3', '+3.45s'), ('at5', '+5.45s'), ('at6', '+6.45s')]; sheet 39 frames
NP-reduced second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-reduced. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-reduced (emu): FRAMES: 241 recorded frames (0.00–12.06 s) → 242 frames at 20 fps
MOTION tl-reduced reduced: motion +1.40 … +4.90 s after the tap (3.50 s, 14 changed frames of 242; largest change 25.1 % of the screen) → changes for 3.50 s (see the sheet); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+5.30s'), ('at0.9', '+2.30s'), ('at1.3', '+2.70s'), ('at2.2', '+3.60s')]; sheet 36 frames
TIMELINE-reduced jank (4 recorded swipes): frames 42, janky 42 (100.00%), p50 350ms, p90 450ms, p95 450ms, p99 500ms, slow UI thread 22
## B-join-reduced. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-reduced before: consent [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line absent
REC an-join-heart-reduced (emu): FRAMES: 211 recorded frames (0.00–9.28 s) → 186 frames at 20 fps
MOTION join-heart-reduced reduced: motion +1.40 … +2.00 s after the tap (0.60 s, 3 changed frames of 186; largest change 21.1 % of the screen) → changes for 0.60 s (see the sheet); picks [('first', '+1.40s'), ('plus0.2s', '+1.60s'), ('end', '+2.40s'), ('at0.6', '+2.00s'), ('at1.2', '+2.60s'), ('at2', '+3.40s')]; sheet 37 frames
JOIN-reduced after the consent tap: consent [checkable=true checked=true bounds=[42,1324][1038,1588]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-reduced consent unticked again: [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line hidden
JOIN-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-reduced. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-reduced: save @ 779 1958, the canvas on the screen [42 252 1038 1248]
REC an-emb-knot-reduced (emu): FRAMES: 170 recorded frames (0.00–8.28 s) → 166 frames at 20 fps
MOTION emb-knot-reduced reduced: motion +0.75 … +2.20 s after the tap (1.45 s, 3 changed frames of 166; largest change 6.2 % of the screen); in the box 42 252 1038 1248: changes +2.20 … +4.20 s (2 changed frames, 2.00 s) → changes for 1.45 s (see the sheet); picks [('first', '+0.75s'), ('plus0.2s', '+0.95s'), ('end', '+2.60s'), ('at0.4', '+1.15s'), ('at0.8', '+1.55s'), ('at1.2', '+1.95s'), ('at1.6', '+2.35s')]; sheet 29 frames
EMB-reduced after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-reduced: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-reduced. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-reduced (emu): FRAMES: 250 recorded frames (0.00–12.40 s) → 249 frames at 20 fps
MOTION onb-door-reduced reduced: motion +2.55 … +3.15 s after the tap (0.60 s, 4 changed frames of 249; largest change 92.9 % of the screen) → changes for 0.60 s (see the sheet); picks [('first', '+2.55s'), ('plus0.2s', '+2.75s'), ('end', '+3.55s'), ('at1', '+3.55s'), ('at2', '+4.55s'), ('at3', '+5.55s'), ('at4', '+6.55s')]; sheet 43 frames
ONB-reduced page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-reduced (emu): FRAMES: 191 recorded frames (0.00–8.20 s) → 165 frames at 20 fps
MOTION onb-book-reduced reduced: motion +1.50 … +1.75 s after the tap (0.25 s, 2 changed frames of 165; largest change 15.7 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.50s'), ('plus0.2s', '+1.70s'), ('end', '+2.15s'), ('at0.6', '+2.10s'), ('at1.2', '+2.70s'), ('at2', '+3.50s')]; sheet 29 frames
ONB-reduced page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-reduced (emu): FRAMES: 196 recorded frames (0.00–8.23 s) → 165 frames at 20 fps
MOTION onb-horo-reduced reduced: motion +1.70 … +1.70 s after the tap (0.00 s, 1 changed frames of 165; largest change 32.9 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.70s'), ('plus0.2s', '+1.90s'), ('end', '+2.10s'), ('at0.6', '+2.30s'), ('at1.2', '+2.90s'), ('at2', '+3.70s')]; sheet 24 frames
ONB-reduced page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ONB-reduced: FATAL(any process)=0 of the app=0 ANR=0
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## B99. Summary lines
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34bm_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34bm_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 32 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 1718 мс, последен 1027 мс | Пълно показване: медиана 1925 мс, последно 1441 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 1718 мс, последен 1027 мс" text="Пълно показване: медиана 1925 мс, последно 1441 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4270', '5640', '6019', '6400', '6652', '6977', '7329', '7619', '7982', '8298', '8537', '8764', '9058', '9296', '9512', '9723', '9986', '10245', '10570', '11350', '12044', '14556', '15107']): 1973 in 48 groups
     572  W/Codec2Client: query -- param skipped: index = #.
     407  W/ColorUtils: expected specified color aspects (#:#:#:#)
     179  W/HWUI: Image decoding logging dropped!
     143  E/MediaCodec: Media Quality Service not found.
     143  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     143  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      48  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      34  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      34  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      34  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      34  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      34  W/HWUI: Unknown dataspace #
      34  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      34  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      34  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/AMessage: failed to deliver message as target handler # is gone.
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@d#ed
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#e#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#e#e
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@c#a#f
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#fa#d#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#be#ca
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#c#-#f#-#-#c#b-#b#d#c#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#f#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#ffb#c-aca#-#a#-#ea#-#bc#df#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@f#b
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ea#c#ce-#c-#d#-b#d-#e#ffab#, generation=#)
contact sheets: 33 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4270', '5640', '6019', '6400', '6652', '6977', '7329', '7619', '7982', '8298', '8537', '8764', '9058', '9296', '9512', '9723', '9986', '10245', '10570', '11350', '12044', '14556', '15107']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 83
   skipped-frames events=83 max=111 total=3608
== Davey: 165
   davey events=165 max=2716ms median=975ms
== NativeLink: 34
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34bn_36x

```
part w34bn_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4112 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## B0-night. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B-season-night. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:23 EET
TZ: Sat 2026-12-19 00:23:16 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026 (set as UTC 111808002026.00 for 111810002026.00 Europe/Sofia)
REC an-season-autumn-night (emu): FRAMES: 284 recorded frames (0.00–20.33 s) → 407 frames at 20 fps
MOTION season-autumn-night: motion -0.05 … +4.45 s after the tap (4.50 s, 16 changed frames of 407; largest change 90.6 % of the screen); picks [('25', '+1.05s'), ('mid', '+2.20s'), ('75', '+3.30s'), ('end', '+4.85s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 54 frames
SCENE season-autumn-night: SCENEAT header +10.65 s, scene +10.70 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 8.9 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-autumn-night-scene: motion +10.65 … +18.00 s after the tap (7.35 s, 16 changed frames of 407; largest change 90.6 % of the screen); in the box 834 197 952 318: changes +2.80 … +19.85 s (22 changed frames, 17.05 s); 3 box segment(s), the picks follow the last: +10.65 … +18.00 s; picks [('25', '+12.45s'), ('mid', '+14.30s'), ('75', '+16.15s'), ('end', '+18.40s'), ('at0.3', '+10.95s'), ('at0.6', '+11.25s'), ('at1.0', '+11.65s')]; sheet 0 frames
SCENE season-autumn-night colours: final frame, scene box: yellow 0.0 %, red 0.3 %, green 0.0 %
DATE season-autumn-night (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:01 UTC
device date now: Fri Dec 18 22:24:20 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-season-night. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:24 EET
TZ: Sat 2026-12-19 00:24:56 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026 (set as UTC 121808002026.00 for 121810002026.00 Europe/Sofia)
REC an-season-winter-night (emu): FRAMES: 286 recorded frames (0.00–20.06 s) → 402 frames at 20 fps
MOTION season-winter-night: motion -0.05 … +4.30 s after the tap (4.35 s, 16 changed frames of 402; largest change 81.0 % of the screen); picks [('25', '+1.00s'), ('mid', '+2.10s'), ('75', '+3.20s'), ('end', '+4.70s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
SCENE season-winter-night: SCENEAT header +6.85 s, scene +6.95 s, delay 0.10 s (expected ≥ 0.9 s); final scene ink 11.8 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-winter-night-scene: motion +17.60 … +19.65 s after the tap (2.05 s, 16 changed frames of 402; largest change 81.0 % of the screen); in the box 834 197 952 318: changes +2.90 … +19.65 s (16 changed frames, 16.75 s); 4 box segment(s), the picks follow the last: +17.60 … +19.65 s; picks [('25', '+18.10s'), ('mid', '+18.60s'), ('75', '+19.10s'), ('end', '+19.75s'), ('at0.3', '+17.90s'), ('at0.6', '+18.20s'), ('at1.0', '+18.60s')]; sheet 0 frames
OWNER phone-night/02-season-winter.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE season-winter-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-night (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. мчк Бонифаций. Св. Бонифаций, еп. Фе
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:01 UTC
device date now: Fri Dec 18 22:26:00 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-season-night. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:26 EET
TZ: Sat 2026-12-19 00:26:36 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027 (set as UTC 041507002027.00 for 041510002027.00 Europe/Sofia)
REC an-season-spring-night (emu): FRAMES: 291 recorded frames (0.00–20.14 s) → 404 frames at 20 fps
MOTION season-spring-night: motion +0.40 … +4.90 s after the tap (4.50 s, 13 changed frames of 404; largest change 90.6 % of the screen); picks [('25', '+1.50s'), ('mid', '+2.65s'), ('75', '+3.75s'), ('end', '+5.30s'), ('at3', '+3.40s'), ('at5', '+5.40s'), ('at7', '+7.40s'), ('at9', '+9.40s'), ('at11', '+11.40s')]; sheet 51 frames
SCENE season-spring-night: SCENEAT header +7.55 s, scene +10.55 s, delay 3.00 s (expected ≥ 0.9 s); final scene ink 10.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-spring-night-scene: motion +10.55 … +10.90 s after the tap (0.35 s, 13 changed frames of 404; largest change 90.6 % of the screen); in the box 834 197 952 318: changes +2.75 … +10.90 s (4 changed frames, 8.15 s); 2 box segment(s), the picks follow the last: +10.55 … +10.90 s; picks [('25', '+10.60s'), ('mid', '+10.70s'), ('75', '+10.80s'), ('end', '+11.30s'), ('at0.3', '+10.85s'), ('at0.6', '+11.15s'), ('at1.0', '+11.55s')]; sheet 0 frames
SCENE season-spring-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 8.1 %
DATE season-spring-night (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-04-15 07:01 UTC
device date now: Fri Dec 18 22:27:39 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-season-night. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:28 EET
TZ: Sat 2026-12-19 00:28:17 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-night (emu): FRAMES: 286 recorded frames (0.00–19.98 s) → 400 frames at 20 fps
MOTION season-summer-night: motion -0.05 … +5.05 s after the tap (5.10 s, 15 changed frames of 400; largest change 92.2 % of the screen); picks [('25', '+1.20s'), ('mid', '+2.50s'), ('75', '+3.75s'), ('end', '+5.45s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 52 frames
SCENE season-summer-night: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-summer-night-scene: motion +10.75 … +11.15 s after the tap (0.40 s, 15 changed frames of 400; largest change 92.2 % of the screen); in the box 834 197 952 318: changes +2.90 … +11.15 s (4 changed frames, 8.25 s); 2 box segment(s), the picks follow the last: +10.75 … +11.15 s; picks [('25', '+10.85s'), ('mid', '+10.95s'), ('75', '+11.05s'), ('end', '+11.55s'), ('at0.3', '+11.05s'), ('at0.6', '+11.35s'), ('at1.0', '+11.75s')]; sheet 0 frames
OWNER phone-night/04-season-summer.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE season-summer-night colours: final frame, scene box: yellow 3.4 %, red 0.0 %, green 4.5 %
DATE season-summer-night (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 22:29:19 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-night. Home after a cold start on: 030310002027.00:tricolor 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:29 EET
TZ: Sat 2026-12-19 00:29:55 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027 (set as UTC 030308002027.00 for 030310002027.00 Europe/Sofia)
REC an-holiday-tricolor-night (emu): FRAMES: 276 recorded frames (0.00–20.30 s) → 407 frames at 20 fps
MOTION holiday-tricolor-night: motion -0.05 … +4.70 s after the tap (4.75 s, 14 changed frames of 407; largest change 83.5 % of the screen); picks [('25', '+1.10s'), ('mid', '+2.30s'), ('75', '+3.50s'), ('end', '+5.10s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 54 frames
SCENE holiday-tricolor-night: SCENEAT header +8.60 s, scene +9.05 s, delay 0.45 s (expected ≥ 0.9 s); final scene ink 23.7 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-tricolor-night-scene: motion +14.65 … +15.95 s after the tap (1.30 s, 14 changed frames of 407; largest change 83.5 % of the screen); in the box 834 197 952 318: changes +2.75 … +15.95 s (14 changed frames, 13.20 s); 4 box segment(s), the picks follow the last: +14.65 … +15.95 s; picks [('25', '+14.95s'), ('mid', '+15.30s'), ('75', '+15.60s'), ('end', '+16.35s'), ('at0.3', '+14.95s'), ('at0.6', '+15.25s'), ('at1.0', '+15.65s')]; sheet 0 frames
OWNER phone-night/1-holiday-tricolor.jpg ← the scene box (834 197 952 318), mid of its last motion
SCENE holiday-tricolor-night colours: final frame, scene box: yellow 0.0 %, red 8.3 %, green 9.2 %
DATE holiday-tricolor-night (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Sun Dec  6 10:00:02 EET 2026 (set as UTC 120608002026.00 for 120610002026.00 Europe/Sofia)
REC an-holiday-nikulden-night (emu): FRAMES: 285 recorded frames (0.00–20.39 s) → 409 frames at 20 fps
MOTION holiday-nikulden-night: motion +0.10 … +3.95 s after the tap (3.85 s, 11 changed frames of 409; largest change 86.7 % of the screen); picks [('25', '+1.05s'), ('mid', '+2.00s'), ('75', '+2.95s'), ('end', '+4.35s'), ('at3', '+3.10s'), ('at5', '+5.10s'), ('at7', '+7.10s'), ('at9', '+9.10s'), ('at11', '+11.10s')]; sheet 52 frames
SCENE holiday-nikulden-night: SCENEAT header +9.20 s, scene +12.70 s, delay 3.50 s (expected ≥ 0.9 s); final scene ink 18.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-nikulden-night-scene: motion +12.70 … +14.85 s after the tap (2.15 s, 11 changed frames of 409; largest change 86.7 % of the screen); in the box 834 197 952 318: changes +2.50 … +14.85 s (9 changed frames, 12.35 s); 3 box segment(s), the picks follow the last: +12.70 … +14.85 s; picks [('25', '+13.20s'), ('mid', '+13.75s'), ('75', '+14.30s'), ('end', '+15.25s'), ('at0.3', '+13.00s'), ('at0.6', '+13.30s'), ('at1.0', '+13.70s')]; sheet 0 frames
SCENE holiday-nikulden-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-night (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:01 UTC
device date now: Fri Dec 18 22:31:57 UTC 2026
B-holiday-night: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-night. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:32 EET
TZ: Sat 2026-12-19 00:32:35 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026 (set as UTC 121708002026.00 for 121710002026.00 Europe/Sofia)
REC an-birthday-birthday-night (emu): FRAMES: 283 recorded frames (0.00–20.21 s) → 405 frames at 20 fps
MOTION birthday-birthday-night: motion -0.05 … +4.50 s after the tap (4.55 s, 17 changed frames of 405; largest change 75.1 % of the screen); picks [('25', '+1.05s'), ('mid', '+2.20s'), ('75', '+3.35s'), ('end', '+4.90s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 54 frames
SCENE birthday-birthday-night: SCENEAT header +8.00 s, scene +8.50 s, delay 0.50 s (expected ≥ 0.9 s); final scene ink 16.0 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION birthday-birthday-night-scene: motion +17.20 … +19.75 s after the tap (2.55 s, 17 changed frames of 405; largest change 75.1 % of the screen); in the box 834 197 952 318: changes -0.05 … +19.75 s (28 changed frames, 19.80 s); 6 box segment(s), the picks follow the last: +17.20 … +19.75 s; picks [('25', '+17.80s'), ('mid', '+18.45s'), ('75', '+19.10s'), ('end', '+19.90s'), ('at0.3', '+17.50s'), ('at0.6', '+17.80s'), ('at1.0', '+18.20s')]; sheet 0 frames
OWNER phone-night/2-birthday.jpg ← the scene box (834 197 952 318), at1.0 of its last motion
SCENE birthday-birthday-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-night (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY night: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY night: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 22:33:43 UTC 2026
B-birthday-night: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-night. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-night: „За теб“ after 5 swipes; HDR 'За теб': text 1664..1734 (h 70 px), next node top 1776 (gap 42 px)
REC an-worm-home-night (emu): FRAMES: 157 recorded frames (0.00–8.19 s) → 165 frames at 20 fps
MOTION worm-home-night: motion +1.45 … +4.45 s after the tap (3.00 s, 12 changed frames of 165; largest change 64.5 % of the screen); picks [('25', '+2.20s'), ('mid', '+2.95s'), ('75', '+3.70s'), ('end', '+4.85s'), ('at0.8', '+2.25s'), ('at1.2', '+2.65s'), ('at1.8', '+3.25s'), ('at2.5', '+3.95s')]; sheet 31 frames
WORM-night after: HDR 'За теб': text 1775..1845 (h 70 px), next node top 1887 (gap 42 px)
## B-surprise-night. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-night (emu): FRAMES: 140 recorded frames (0.00–10.25 s) → 206 frames at 20 fps
MOTION worm-surprise-night: motion +2.95 … +9.60 s after the tap (6.65 s, 16 changed frames of 206; largest change 99.2 % of the screen); picks [('25', '+4.60s'), ('mid', '+6.25s'), ('75', '+7.90s'), ('end', '+9.95s'), ('at2', '+4.95s'), ('at3', '+5.95s'), ('at4', '+6.95s')]; sheet 33 frames
SURPRISE-night: text="Още една" text="Към книгата" 
## B-quiz-night. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-night (emu): FRAMES: 134 recorded frames (0.00–6.13 s) → 123 frames at 20 fps
MOTION quiz-q1-night: motion +1.40 … +2.85 s after the tap (1.45 s, 7 changed frames of 123; largest change 19.9 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.45s'), ('end', '+3.25s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
OWNER phone-night/quiz-q1.jpg ← quiz-q1-night-at0.5
QUIZ-night q1: WRONG (recording quiz-q1-night: jug expected)
REC an-quiz-q2-night (emu): FRAMES: 134 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q2-night: motion +1.40 … +2.60 s after the tap (1.20 s, 6 changed frames of 124; largest change 18.5 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.00s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 26 frames
OWNER phone-night/quiz-q2.jpg ← quiz-q2-night-at0.5
QUIZ-night q2: WRONG (recording quiz-q2-night: jug expected)
REC an-quiz-q3-night (emu): FRAMES: 133 recorded frames (0.00–6.14 s) → 124 frames at 20 fps
MOTION quiz-q3-night: motion +1.45 … +2.85 s after the tap (1.40 s, 6 changed frames of 124; largest change 20.8 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.15s'), ('75', '+2.50s'), ('end', '+3.25s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 24 frames
OWNER phone-night/quiz-q3.jpg ← quiz-q3-night-at0.5
QUIZ-night q3: WRONG (recording quiz-q3-night: jug expected)
REC an-quiz-q4-night (emu): FRAMES: 137 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION quiz-q4-night: motion +1.40 … +2.65 s after the tap (1.25 s, 5 changed frames of 125; largest change 21.2 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.05s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 23 frames
OWNER phone-night/quiz-q4.jpg ← quiz-q4-night-at0.5
QUIZ-night q4: WRONG (recording quiz-q4-night: jug expected)
REC an-quiz-q5-night (emu): FRAMES: 134 recorded frames (0.00–6.17 s) → 124 frames at 20 fps
MOTION quiz-q5-night: motion +1.45 … +2.65 s after the tap (1.20 s, 6 changed frames of 124; largest change 18.7 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.05s'), ('75', '+2.35s'), ('end', '+3.05s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 29 frames
OWNER phone-night/quiz-q5.jpg ← quiz-q5-night-at0.5
QUIZ-night q5: WRONG (recording quiz-q5-night: jug expected)
REC an-quiz-result-partial-night (emu): FRAMES: 214 recorded frames (0.00–9.22 s) → 185 frames at 20 fps
MOTION quiz-result-partial-night: motion +1.80 … +2.40 s after the tap (0.60 s, 2 changed frames of 185; largest change 28.0 % of the screen); picks [('25', '+1.95s'), ('mid', '+2.10s'), ('75', '+2.25s'), ('end', '+2.80s'), ('at0.8', '+2.60s'), ('at1.5', '+3.30s')]; sheet 37 frames
QUIZ-night result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="0/5" text="0 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-night answers learned: Първа копка|Пролетта на варварите|Организирано читалищно дело|Театрален кръжец и зараждане на идеята|Нора Робъртс|
REC an-quiz-right-night (emu): FRAMES: 134 recorded frames (0.00–6.14 s) → 124 frames at 20 fps
MOTION quiz-right-night: motion +1.40 … +2.75 s after the tap (1.35 s, 8 changed frames of 124; largest change 14.3 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.05s'), ('75', '+2.40s'), ('end', '+3.15s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 24 frames
OWNER phone-night/40-quiz-kaval.jpg ← quiz-right-night-at0.5
QUIZ-night pass 2 q1: RIGHT
QUIZ-night pass 2 q2: RIGHT
QUIZ-night pass 2 q3: RIGHT
QUIZ-night pass 2 q4: RIGHT
QUIZ-night pass 2 q5: RIGHT
REC an-quiz-result-full-night (emu): FRAMES: 235 recorded frames (0.00–10.23 s) → 205 frames at 20 fps
MOTION quiz-result-full-night: motion +1.40 … +3.05 s after the tap (1.65 s, 7 changed frames of 205; largest change 23.0 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.20s'), ('75', '+2.60s'), ('end', '+3.45s'), ('at0.8', '+2.20s'), ('at1.5', '+2.90s'), ('at2.5', '+3.90s')]; sheet 34 frames
QUIZ-night result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-night: FATAL(any process)=0 of the app=0 ANR=0
## B-np-night. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-night (emu): FRAMES: 275 recorded frames (0.00–12.28 s) → 246 frames at 20 fps
MOTION np-press-night: motion +2.40 … +3.80 s after the tap (1.40 s, 7 changed frames of 246; largest change 78.3 % of the screen); picks [('25', '+2.75s'), ('mid', '+3.10s'), ('75', '+3.45s'), ('end', '+4.20s'), ('at0.5', '+2.90s'), ('at1.0', '+3.40s'), ('at1.5', '+3.90s')]; sheet 36 frames
NP-night first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-night CACHED article reopened: page label after [ 2562 2740 2753 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-night (emu): FRAMES: 133 recorded frames (0.00–6.15 s) → 124 frames at 20 fps
MOTION np-cached-night: motion +2.20 … +2.65 s after the tap (0.45 s, 3 changed frames of 124; largest change 30.0 % of the screen); picks [('25', '+2.30s'), ('mid', '+2.40s'), ('75', '+2.50s'), ('end', '+3.05s')]; sheet 28 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-night (emu): FRAMES: 282 recorded frames (0.00–14.19 s) → 285 frames at 20 fps
MOTION np-press-slow-night: motion +2.25 … +8.55 s after the tap (6.30 s, 27 changed frames of 285; largest change 78.8 % of the screen); picks [('25', '+3.80s'), ('mid', '+5.40s'), ('75', '+6.95s'), ('end', '+8.95s'), ('at0.5', '+2.75s'), ('at1', '+3.25s'), ('at2', '+4.25s'), ('at3', '+5.25s')]; sheet 40 frames
NP-night second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-night: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-night. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-night (emu): FRAMES: 194 recorded frames (0.00–11.85 s) → 238 frames at 20 fps
MOTION tl-night: motion +1.50 … +8.40 s after the tap (6.90 s, 27 changed frames of 238; largest change 21.2 % of the screen); picks [('25', '+3.20s'), ('mid', '+4.95s'), ('75', '+6.65s'), ('end', '+8.80s'), ('at0.9', '+2.40s'), ('at1.3', '+2.80s'), ('at2.2', '+3.70s')]; sheet 35 frames
OWNER phone-night/44-timeline-quill.jpg ← tl-night-at1.3
TIMELINE-night jank (4 recorded swipes): frames 58, janky 58 (100.00%), p50 400ms, p90 550ms, p95 550ms, p99 650ms, slow UI thread 36
## B-join-night. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-night before: consent [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line absent
REC an-join-heart-night (emu): FRAMES: 188 recorded frames (0.00–9.21 s) → 185 frames at 20 fps
MOTION join-heart-night: motion +1.45 … +3.85 s after the tap (2.40 s, 10 changed frames of 185; largest change 19.1 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.65s'), ('75', '+3.25s'), ('end', '+4.25s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.45s')]; sheet 33 frames
OWNER phone-night/45-join-heart.jpg ← join-heart-night-at1.2
JOIN-night after the consent tap: consent [checkable=true checked=true bounds=[42,1324][1038,1588]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-night consent unticked again: [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line hidden
JOIN-night: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-night. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-night: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-night (emu): FRAMES: 156 recorded frames (0.00–8.26 s) → 166 frames at 20 fps
MOTION emb-knot-night: motion +2.25 … +3.55 s after the tap (1.30 s, 8 changed frames of 166; largest change 7.6 % of the screen); in the box 42 317 1038 1313: changes +2.25 … +5.80 s (8 changed frames, 3.55 s); 2 box segment(s), the picks follow the last: +2.25 … +3.55 s; picks [('25', '+2.55s'), ('mid', '+2.90s'), ('75', '+3.20s'), ('end', '+3.95s'), ('at0.4', '+2.65s'), ('at0.8', '+3.05s'), ('at1.2', '+3.45s'), ('at1.6', '+3.85s')]; sheet 28 frames
EMB-night after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-night: FATAL(any process)=0 of the app=0 ANR=0
## B0-nightdark. Нощ in the dark theme: a season, a holiday, the quiz, the join heart, the knot
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG nightdark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## B-season-nightdark. Home after a cold start on: 121810002026.00:winter 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:48 EET
TZ: Sat 2026-12-19 00:48:23 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026 (set as UTC 121808002026.00 for 121810002026.00 Europe/Sofia)
REC an-season-winter-nightdark (emu): FRAMES: 275 recorded frames (0.00–20.13 s) → 403 frames at 20 fps
MOTION season-winter-nightdark: motion +0.30 … +3.15 s after the tap (2.85 s, 8 changed frames of 403; largest change 36.9 % of the screen); picks [('25', '+1.00s'), ('mid', '+1.70s'), ('75', '+2.40s'), ('end', '+3.55s'), ('at3', '+3.30s'), ('at5', '+5.30s'), ('at7', '+7.30s'), ('at9', '+9.30s'), ('at11', '+11.30s')]; sheet 47 frames
SCENE season-winter-nightdark: SCENEAT header +7.50 s, scene +8.05 s, delay 0.55 s (expected ≥ 0.9 s); final scene ink 17.9 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-winter-nightdark-scene: motion +16.70 … +19.80 s after the tap (3.10 s, 8 changed frames of 403; largest change 36.9 % of the screen); in the box 834 197 952 318: changes +2.75 … +19.80 s (19 changed frames, 17.05 s); 4 box segment(s), the picks follow the last: +16.70 … +19.80 s; picks [('25', '+17.45s'), ('mid', '+18.25s'), ('75', '+19.00s'), ('end', '+19.80s'), ('at0.3', '+17.00s'), ('at0.6', '+17.30s'), ('at1.0', '+17.70s')]; sheet 0 frames
SCENE season-winter-nightdark colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-nightdark (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. мчк Бонифаций. Св. Бонифаций, еп. Фе
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-nightdark (emu): FRAMES: 277 recorded frames (0.00–20.10 s) → 403 frames at 20 fps
MOTION season-summer-nightdark: motion +0.75 … +3.05 s after the tap (2.30 s, 9 changed frames of 403; largest change 33.4 % of the screen); picks [('25', '+1.30s'), ('mid', '+1.90s'), ('75', '+2.45s'), ('end', '+3.45s'), ('at3', '+3.75s'), ('at5', '+5.75s'), ('at7', '+7.75s'), ('at9', '+9.75s'), ('at11', '+11.75s')]; sheet 55 frames
SCENE season-summer-nightdark: SCENEAT header +7.55 s, scene +10.10 s, delay 2.55 s (expected ≥ 0.9 s); final scene ink 13.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-summer-nightdark-scene: motion +10.10 … +10.55 s after the tap (0.45 s, 9 changed frames of 403; largest change 33.4 % of the screen); in the box 834 197 952 318: changes +2.25 … +10.55 s (4 changed frames, 8.30 s); 2 box segment(s), the picks follow the last: +10.10 … +10.55 s; picks [('25', '+10.20s'), ('mid', '+10.30s'), ('75', '+10.40s'), ('end', '+10.95s'), ('at0.3', '+10.40s'), ('at0.6', '+10.70s'), ('at1.0', '+11.10s')]; sheet 0 frames
SCENE season-summer-nightdark colours: final frame, scene box: yellow 2.8 %, red 0.0 %, green 3.7 %
DATE season-summer-nightdark (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 22:50:25 UTC 2026
B-season-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-nightdark. Home after a cold start on: 030310002027.00:tricolor (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:51 EET
TZ: Sat 2026-12-19 00:51:03 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027 (set as UTC 030308002027.00 for 030310002027.00 Europe/Sofia)
REC an-holiday-tricolor-nightdark (emu): FRAMES: 273 recorded frames (0.00–20.11 s) → 403 frames at 20 fps
MOTION holiday-tricolor-nightdark: motion +0.35 … +3.40 s after the tap (3.05 s, 9 changed frames of 403; largest change 35.7 % of the screen); picks [('25', '+1.10s'), ('mid', '+1.85s'), ('75', '+2.60s'), ('end', '+3.80s'), ('at3', '+3.35s'), ('at5', '+5.35s'), ('at7', '+7.35s'), ('at9', '+9.35s'), ('at11', '+11.35s')]; sheet 53 frames
SCENE holiday-tricolor-nightdark: SCENEAT header +7.75 s, scene +8.35 s, delay 0.60 s (expected ≥ 0.9 s); final scene ink 28.3 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-tricolor-nightdark-scene: motion +14.20 … +14.95 s after the tap (0.75 s, 9 changed frames of 403; largest change 35.7 % of the screen); in the box 834 197 952 318: changes +2.55 … +14.95 s (8 changed frames, 12.40 s); 3 box segment(s), the picks follow the last: +14.20 … +14.95 s; picks [('25', '+14.35s'), ('mid', '+14.55s'), ('75', '+14.75s'), ('end', '+15.35s'), ('at0.3', '+14.50s'), ('at0.6', '+14.80s'), ('at1.0', '+15.20s')]; sheet 0 frames
SCENE holiday-tricolor-nightdark colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 9.1 %
DATE holiday-tricolor-nightdark (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2027-03-03 08:00 UTC
device date now: Fri Dec 18 22:52:05 UTC 2026
B-holiday-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-nightdark. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-nightdark (emu): FRAMES: 133 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q1-nightdark: motion +1.40 … +2.80 s after the tap (1.40 s, 6 changed frames of 124; largest change 14.7 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.45s'), ('end', '+3.20s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 24 frames
QUIZ-nightdark q1: WRONG (recording quiz-q1-nightdark: jug expected)
REC an-quiz-q2-nightdark (emu): FRAMES: 129 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q2-nightdark: motion +1.45 … +2.75 s after the tap (1.30 s, 6 changed frames of 124; largest change 13.4 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.40s'), ('end', '+3.15s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 24 frames
QUIZ-nightdark q2: WRONG (recording quiz-q2-nightdark: jug expected)
REC an-quiz-q3-nightdark (emu): FRAMES: 130 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q3-nightdark: motion +1.45 … +2.60 s after the tap (1.15 s, 6 changed frames of 124; largest change 16.1 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.00s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 29 frames
QUIZ-nightdark q3: WRONG (recording quiz-q3-nightdark: jug expected)
REC an-quiz-q4-nightdark (emu): FRAMES: 128 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION quiz-q4-nightdark: motion +1.45 … +2.90 s after the tap (1.45 s, 6 changed frames of 125; largest change 15.9 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.15s'), ('75', '+2.50s'), ('end', '+3.30s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 25 frames
QUIZ-nightdark q4: WRONG (recording quiz-q4-nightdark: jug expected)
REC an-quiz-q5-nightdark (emu): FRAMES: 129 recorded frames (0.00–6.17 s) → 124 frames at 20 fps
MOTION quiz-q5-nightdark: motion +1.50 … +2.50 s after the tap (1.00 s, 5 changed frames of 124; largest change 13.2 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.00s'), ('75', '+2.25s'), ('end', '+2.90s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 24 frames
QUIZ-nightdark q5: WRONG (recording quiz-q5-nightdark: jug expected)
REC an-quiz-result-partial-nightdark (emu): FRAMES: 211 recorded frames (0.00–9.20 s) → 185 frames at 20 fps
MOTION quiz-result-partial-nightdark: motion +1.45 … +2.10 s after the tap (0.65 s, 2 changed frames of 185; largest change 23.8 % of the screen); picks [('25', '+1.60s'), ('mid', '+1.75s'), ('75', '+1.90s'), ('end', '+2.50s'), ('at0.8', '+2.25s'), ('at1.5', '+2.95s')]; sheet 30 frames
QUIZ-nightdark result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="0/5" text="0 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-nightdark answers learned: Първа копка|Пролетта на варварите|Организирано читалищно дело|Театрален кръжец и зараждане на идеята|Нора Робъртс|
REC an-quiz-right-nightdark (emu): FRAMES: 128 recorded frames (0.00–6.15 s) → 124 frames at 20 fps
MOTION quiz-right-nightdark: motion +1.45 … +2.70 s after the tap (1.25 s, 6 changed frames of 124; largest change 9.4 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.05s'), ('75', '+2.35s'), ('end', '+3.10s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 23 frames
QUIZ-nightdark pass 2 q1: RIGHT
QUIZ-nightdark pass 2 q2: RIGHT
QUIZ-nightdark pass 2 q3: RIGHT
QUIZ-nightdark pass 2 q4: RIGHT
QUIZ-nightdark pass 2 q5: RIGHT
REC an-quiz-result-full-nightdark (emu): FRAMES: 233 recorded frames (0.00–10.29 s) → 207 frames at 20 fps
MOTION quiz-result-full-nightdark: motion +1.50 … +3.25 s after the tap (1.75 s, 7 changed frames of 207; largest change 19.7 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.35s'), ('75', '+2.80s'), ('end', '+3.65s'), ('at0.8', '+2.30s'), ('at1.5', '+3.00s'), ('at2.5', '+4.00s')]; sheet 34 frames
QUIZ-nightdark result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-join-nightdark. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-nightdark before: consent [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line absent
REC an-join-heart-nightdark (emu): FRAMES: 174 recorded frames (0.00–9.26 s) → 186 frames at 20 fps
MOTION join-heart-nightdark: motion +1.50 … +4.05 s after the tap (2.55 s, 11 changed frames of 186; largest change 20.2 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.75s'), ('75', '+3.40s'), ('end', '+4.45s'), ('at0.6', '+2.10s'), ('at1.2', '+2.70s'), ('at2', '+3.50s')]; sheet 31 frames
OWNER phone-night-dark/45-join-heart.jpg ← join-heart-nightdark-at1.2
JOIN-nightdark after the consent tap: consent [checkable=true checked=true bounds=[42,1324][1038,1588]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-nightdark consent unticked again: [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line hidden
JOIN-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-nightdark. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-nightdark: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-nightdark (emu): FRAMES: 171 recorded frames (0.00–8.21 s) → 165 frames at 20 fps
MOTION emb-knot-nightdark: motion +1.85 … +2.10 s after the tap (0.25 s, 2 changed frames of 165; largest change 6.8 % of the screen); in the box 42 317 1038 1313: NO change; picks [('25', '+1.90s'), ('mid', '+1.95s'), ('75', '+2.00s'), ('end', '+2.50s'), ('at0.4', '+2.25s'), ('at0.8', '+2.65s'), ('at1.2', '+3.05s'), ('at1.6', '+3.45s')]; sheet 29 frames
EMB-nightdark after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-nightdark. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-nightdark (emu): FRAMES: 178 recorded frames (0.00–12.15 s) → 244 frames at 20 fps
MOTION tl-nightdark: motion +1.45 … +8.55 s after the tap (7.10 s, 22 changed frames of 244; largest change 25.1 % of the screen); picks [('25', '+3.20s'), ('mid', '+5.00s'), ('75', '+6.75s'), ('end', '+8.95s'), ('at0.9', '+2.35s'), ('at1.3', '+2.75s'), ('at2.2', '+3.65s')]; sheet 38 frames
TIMELINE-nightdark jank (4 recorded swipes): frames 45, janky 45 (100.00%), p50 550ms, p90 650ms, p95 650ms, p99 900ms, slow UI thread 29
## B-onb-night. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-night (emu): FRAMES: 324 recorded frames (0.00–18.36 s) → 368 frames at 20 fps
MOTION onb-door-night: motion +7.70 … +10.45 s after the tap (2.75 s, 14 changed frames of 368; largest change 82.6 % of the screen); in the box 162 192 918 1152: changes -0.10 … +10.45 s (11 changed frames, 10.55 s); 3 box segment(s), the picks follow the last: +7.70 … +10.45 s; picks [('25', '+8.35s'), ('mid', '+9.05s'), ('75', '+9.75s'), ('end', '+10.85s'), ('at0.5', '+8.20s'), ('at1', '+8.70s'), ('at2', '+9.70s')]; sheet 50 frames
ONB-night page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-night (emu): FRAMES: 193 recorded frames (0.00–9.22 s) → 185 frames at 20 fps
MOTION onb-book-night: motion +1.85 … +3.50 s after the tap (1.65 s, 8 changed frames of 185; largest change 15.5 % of the screen); in the box 162 192 918 1152: changes +1.85 … +3.50 s (8 changed frames, 1.65 s); 1 box segment(s), the picks follow the last: +1.85 … +3.50 s; picks [('25', '+2.25s'), ('mid', '+2.65s'), ('75', '+3.05s'), ('end', '+3.90s'), ('at0.6', '+2.45s'), ('at1.2', '+3.05s'), ('at2', '+3.85s')]; sheet 31 frames
ONB-night page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-night (emu): FRAMES: 187 recorded frames (0.00–9.29 s) → 187 frames at 20 fps
MOTION onb-horo-night: motion +2.40 … +4.25 s after the tap (1.85 s, 6 changed frames of 187; largest change 32.1 % of the screen); in the box 162 192 918 1152: changes +2.40 … +4.25 s (6 changed frames, 1.85 s); 1 box segment(s), the picks follow the last: +2.40 … +4.25 s; picks [('25', '+2.85s'), ('mid', '+3.30s'), ('75', '+3.75s'), ('end', '+4.65s'), ('at0.6', '+3.00s'), ('at1.2', '+3.60s'), ('at2', '+4.40s')]; sheet 29 frames
ONB-night page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ONB-night: FATAL(any process)=0 of the app=0 ANR=0
## B99. Summary lines
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34bn_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34bn_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 42 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3816 мс, последен 3816 мс | Пълно показване: медиана 3816 мс, последно 3816 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3816 мс, последен 3816 мс" text="Пълно показване: медиана 3816 мс, последно 3816 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4313', '5762', '6145', '6533', '6846', '7144', '7517', '7814', '8162', '8495', '8803', '9085', '9373', '9635', '9966', '10414', '10842', '11536', '14263', '14582', '14788', '15059', '15317', '15578', '15747', '16414', '18495']): 2542 in 59 groups
     772  W/Codec2Client: query -- param skipped: index = #.
     532  W/ColorUtils: expected specified color aspects (#:#:#:#)
     232  W/HWUI: Image decoding logging dropped!
     193  E/MediaCodec: Media Quality Service not found.
     193  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     193  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      47  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      37  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      37  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      37  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      37  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      37  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      37  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      37  W/HWUI: Unknown dataspace #
      37  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#a#a#
       4  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void jl#.l()(r#-map-id-b#cd#e#cd#a#d#fb#e
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       3  W/JobService: onNetworkChanged() not implemented in androidx.work.impl.background.systemjob.SystemJobService. Must override 
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@b#c#a
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#fbfb#
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object n#.t(java.lang.Object)
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#f#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#b#e#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#-#bf#-#b-#a#f-b#c, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#cde#
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at dl# jl#.i(java.lang.String)(r#-map-id-b#c
contact sheets: 43 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4313', '5762', '6145', '6533', '6846', '7144', '7517', '7814', '8162', '8495', '8803', '9085', '9373', '9635', '9966', '10414', '10842', '11536', '14263', '14582', '14788', '15059', '15317', '15578', '15747', '16414', '18495']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 124
   skipped-frames events=124 max=151 total=6932
== Davey: 383
   davey events=383 max=3537ms median=876ms
== NativeLink: 37
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34c_36x

```
part w34c_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=2307ms median=2365ms max=2836ms  all=[2836, 2353, 2307, 2645, 2365]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=1714ms median=2115ms max=2402ms  all=[2115, 1925, 2402, 1714, 2222]  states=['COLD']
## C-x-base-1. The cached newspaper article (3 reopenings), the timeline jank (2 × 6 swipes), the „За теб“ header geometry
CX base-1 newspaper first open: page after 2807 ms
CX base-1 NEWSPAPER cached reopen: [ 2754 2888 2728 ] ms
CX base-1 TIMELINE jank pass 1: frames 83, janky 83 (100.00%), p50 150ms, p90 200ms, p95 200ms, p99 250ms, slow UI thread 46
CX base-1 TIMELINE jank pass 2: frames 79, janky 79 (100.00%), p50 150ms, p90 250ms, p95 350ms, p99 400ms, slow UI thread 40
CX base-1 HOME „За теб“: HDR 'За теб': not on the screen
## C-new-1. 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=1904ms median=2024ms max=2530ms  all=[2024, 1904, 2530, 2286, 2023]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=1917ms median=2104ms max=2269ms  all=[2269, 2104, 1979, 1917, 2269]  states=['COLD']
## C-x-new-1. The cached newspaper article (3 reopenings), the timeline jank (2 × 6 swipes), the „За теб“ header geometry
CX new-1 newspaper first open: page after 2831 ms
CX new-1 NEWSPAPER cached reopen: [ 2735 2659 2823 ] ms
CX new-1 TIMELINE jank pass 1: frames 118, janky 116 (98.31%), p50 150ms, p90 200ms, p95 250ms, p99 250ms, slow UI thread 80
CX new-1 TIMELINE jank pass 2: frames 85, janky 85 (100.00%), p50 150ms, p90 300ms, p95 300ms, p99 300ms, slow UI thread 49
CX new-1 HOME „За теб“: HDR 'За теб': text 1741..1811 (h 70 px), next node top 1853 (gap 42 px)
## C-new-2. 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=2026ms median=2117ms max=2500ms  all=[2468, 2500, 2081, 2026, 2117]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=1621ms median=1983ms max=2050ms  all=[1983, 2050, 2047, 1964, 1621]  states=['COLD']
## C-base-2. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=1999ms median=2259ms max=2447ms  all=[2082, 2259, 2361, 1999, 2447]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=1569ms median=2150ms max=2522ms  all=[2522, 1919, 2150, 2499, 1569]  states=['COLD']
## C-base-3. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-3: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-3 installed n=5 min=1931ms median=2067ms max=2515ms  all=[2273, 2067, 1931, 1951, 2515]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-3 speed-prof n=5 min=1891ms median=2056ms max=2238ms  all=[2019, 1891, 2238, 2056, 2140]  states=['COLD']
## C-new-3. 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-3: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-3 installed n=5 min=1917ms median=2078ms max=2442ms  all=[2078, 2013, 1917, 2356, 2442]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-3 speed-prof n=5 min=1657ms median=1685ms max=2005ms  all=[1788, 1684, 1657, 2005, 1685]  states=['COLD']
## C-new-4. 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-4: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-4 installed n=5 min=1901ms median=2272ms max=2407ms  all=[1940, 2272, 1901, 2407, 2284]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-4 speed-prof n=5 min=1805ms median=1934ms max=2162ms  all=[2162, 1934, 1870, 2148, 1805]  states=['COLD']
## C-base-4. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-4: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-4 installed n=5 min=1889ms median=2089ms max=2719ms  all=[2719, 2301, 2089, 1919, 1889]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-4 speed-prof n=5 min=1708ms median=1855ms max=2017ms  all=[1855, 1940, 2017, 1841, 1708]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 20 per build and mode when every round ran)
START base-installed-all n=20 min=1889ms median=2287ms max=2836ms  all=[2836, 2353, 2307, 2645, 2365, 2082, 2259, 2361, 1999, 2447, 2273, 2067, 1931, 1951, 2515, 2719, 2301, 2089, 1919, 1889]  states=['COLD']
START new-installed-all  n=20 min=1901ms median=2099ms max=2530ms  all=[2024, 1904, 2530, 2286, 2023, 2468, 2500, 2081, 2026, 2117, 2078, 2013, 1917, 2356, 2442, 1940, 2272, 1901, 2407, 2284]  states=['COLD']
START base-sp-all        n=20 min=1569ms median=2018ms max=2522ms  all=[2115, 1925, 2402, 1714, 2222, 2522, 1919, 2150, 2499, 1569, 2019, 1891, 2238, 2056, 2140, 1855, 1940, 2017, 1841, 1708]  states=['COLD']
START new-sp-all         n=20 min=1621ms median=1972ms max=2269ms  all=[2269, 2104, 1979, 1917, 2269, 1983, 2050, 2047, 1964, 1621, 1788, 1684, 1657, 2005, 1685, 2162, 1934, 1870, 2148, 1805]  states=['COLD']
## C-onb-base-a. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-base-a: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
ONBT base-a #1: TotalTime 2104 ms; page 1 („Пропусни“) in a dump after 7297 ms; page 1 yes
ONBT base-a #2: TotalTime 2257 ms; page 1 („Пропусни“) in a dump after 8280 ms; page 1 yes
ONBT base-a #3: TotalTime 1937 ms; page 1 („Пропусни“) in a dump after 6771 ms; page 1 yes
ONBT base-a #4: TotalTime 2103 ms; page 1 („Пропусни“) in a dump after 7336 ms; page 1 yes
ONBT base-a #5: TotalTime 2233 ms; page 1 („Пропусни“) in a dump after 9891 ms; page 1 yes
## C-onb-new-a. 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-new-a: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
ONBT new-a #1: TotalTime 2134 ms; page 1 („Пропусни“) in a dump after 6074 ms; page 1 yes
ONBT new-a #2: TotalTime 2343 ms; page 1 („Пропусни“) in a dump after 6830 ms; page 1 yes
ONBT new-a #3: TotalTime 2453 ms; page 1 („Пропусни“) in a dump after 6875 ms; page 1 yes
ONBT new-a #4: TotalTime 2247 ms; page 1 („Пропусни“) in a dump after 7214 ms; page 1 yes
ONBT new-a #5: TotalTime 2910 ms; page 1 („Пропусни“) in a dump after 7840 ms; page 1 yes
## C-onb-new-b. 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-new-b: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
ONBT new-b #1: TotalTime 2208 ms; page 1 („Пропусни“) in a dump after 7311 ms; page 1 yes
ONBT new-b #2: TotalTime 2337 ms; page 1 („Пропусни“) in a dump after 7108 ms; page 1 yes
ONBT new-b #3: TotalTime 2257 ms; page 1 („Пропусни“) in a dump after 6597 ms; page 1 yes
ONBT new-b #4: TotalTime 2182 ms; page 1 („Пропусни“) in a dump after 6123 ms; page 1 yes
ONBT new-b #5: TotalTime 2040 ms; page 1 („Пропусни“) in a dump after 6469 ms; page 1 yes
## C-onb-base-b. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-base-b: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
ONBT base-b #1: TotalTime 2035 ms; page 1 („Пропусни“) in a dump after 6804 ms; page 1 yes
ONBT base-b #2: TotalTime 1904 ms; page 1 („Пропусни“) in a dump after 7382 ms; page 1 yes
ONBT base-b #3: TotalTime 2186 ms; page 1 („Пропусни“) in a dump after 6718 ms; page 1 yes
ONBT base-b #4: TotalTime 2078 ms; page 1 („Пропусни“) in a dump after 7705 ms; page 1 yes
ONBT base-b #5: TotalTime 2064 ms; page 1 („Пропусни“) in a dump after 7520 ms; page 1 yes
## C10. Onboarding first page on a fresh install (TotalTime and the first dump with page 1)
START onboarding base TotalTime n=10 min=1904ms median=2090ms max=2257ms  all=[2104, 2257, 1937, 2103, 2233, 2035, 1904, 2186, 2078, 2064]  states=[]
ONB-FIRST base: 6718 6771 6804 7297 7336 7382 7520 7705 8280 9891  → median 7359 ms
START onboarding new TotalTime n=10 min=2040ms median=2252ms max=2910ms  all=[2134, 2343, 2453, 2247, 2910, 2208, 2337, 2257, 2182, 2040]  states=[]
ONB-FIRST new: 6074 6123 6469 6597 6830 6875 7108 7214 7311 7840  → median 6852.5 ms
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34c_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34c_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
(dismissed '=Не сега': text="Известия от читалището" text="Искаш ли известия за сроковете на книгите, нови съобщения и събития? Можеш да ги про)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1812 мс, последен 1812 мс | Пълно показване: медиана 1812 мс, последно 1812 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1812 мс, последен 1812 мс" text="Пълно показване: медиана 1812 мс, последно 1812 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4392', '5188', '5492', '5786', '5956', '6055', '6132', '6251', '6346', '6418', '6522', '6630', '6701', '6772', '8223', '8527', '8658', '8732', '8822', '8894', '8970', '9051', '9147', '9219', '9291', '9362', '9435', '9506', '10683', '10984', '11114', '11186', '11258', '11358', '11429', '11499', '11593', '11666', '11736', '11807', '11879', '11951', '12183', '12470', '12602', '12680', '12750', '12821', '12894', '12965', '13061', '13131', '13203', '13272', '13343', '13414', '13634', '13921', '14048', '14119', '14191', '14260', '14330', '14402', '14496', '14567', '14642', '14712', '14782', '14851', '15066', '15360', '15489', '15559', '15630', '15701', '15772', '15844', '15935', '16010', '16082', '16152', '16223', '16294', '16519', '16816', '16943', '17016', '17087', '17159', '17230', '17300', '17413', '17483', '17551', '17622', '17694', '17768', '17991', '18282', '18418', '18490', '18567', '18641', '18710', '18798', '18888', '18960', '19030', '19101', '19171', '19241', '19466', '19568', '19675', '19782', '19894', '20000', '20212', '20311', '20416', '20522', '20639', '20748', '20954', '21073', '21180', '21286', '21394', '21502', '21701', '21799', '21905', '22013', '22119', '22222']): 6553 in 64 groups
    1928  W/Codec2Client: query -- param skipped: index = #.
    1368  W/ColorUtils: expected specified color aspects (#:#:#:#)
     627  W/HWUI: Image decoding logging dropped!
     482  E/MediaCodec: Media Quality Service not found.
     482  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     482  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     136  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
     136  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
     136  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
     136  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
     136  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
     136  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
     136  W/HWUI: Unknown dataspace #
      31  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      24  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      16  W/AMessage: failed to deliver message as target handler # is gone.
      15  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#e#aa#
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#e#aa#
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#cbc#
      11  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#cbc#
      10  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#abe#d
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@f#d#
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@f#d#
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#abe#d
       5  W/g.chyavorec.app: Suspending all threads took: #.#ms
       5  W/g.chyavorec.app: Missing inline cache for java.lang.Object g#.t(java.lang.Object)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#e#
       4  W/g.chyavorec.app: Missing inline cache for java.lang.Object n#.t(java.lang.Object)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@cadd#f#
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4392', '5188', '5492', '5786', '5956', '6055', '6132', '6251', '6346', '6418', '6522', '6630', '6701', '6772', '8223', '8527', '8658', '8732', '8822', '8894', '8970', '9051', '9147', '9219', '9291', '9362', '9435', '9506', '10683', '10984', '11114', '11186', '11258', '11358', '11429', '11499', '11593', '11666', '11736', '11807', '11879', '11951', '12183', '12470', '12602', '12680', '12750', '12821', '12894', '12965', '13061', '13131', '13203', '13272', '13343', '13414', '13634', '13921', '14048', '14119', '14191', '14260', '14330', '14402', '14496', '14567', '14642', '14712', '14782', '14851', '15066', '15360', '15489', '15559', '15630', '15701', '15772', '15844', '15935', '16010', '16082', '16152', '16223', '16294', '16519', '16816', '16943', '17016', '17087', '17159', '17230', '17300', '17413', '17483', '17551', '17622', '17694', '17768', '17991', '18282', '18418', '18490', '18567', '18641', '18710', '18798', '18888', '18960', '19030', '19101', '19171', '19241', '19466', '19568', '19675', '19782', '19894', '20000', '20212', '20311', '20416', '20522', '20639', '20748', '20954', '21073', '21180', '21286', '21394', '21502', '21701', '21799', '21905', '22013', '22119', '22222']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 154
   skipped-frames events=154 max=149 total=6431
== Davey: 382
   davey events=382 max=1804ms median=861ms
== NativeLink: 113
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34d_26

```
part w34d_26; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed 1.2.53 devDebug: devDebug 1.2.53 0fe631d (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, w34-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир));  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1544 ms
## D1. On 1.2.53 devDebug: the demo reader („Тихомир Демо Читател“) signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
CAP dev-base/d-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 1 ден" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.53: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## D2. adb install -r of the 1.2.54 devDebug, the first launch recorded (an ordinary day: no name day, no celebration)
adb install -r: Success; now:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
REC an-dev-upgrade-first (emu): FRAMES: 258 recorded frames (0.00–14.16 s) → 284 frames at 20 fps
MOTION dev-upgrade-first: motion +2.05 … +9.95 s after the tap (7.90 s, 34 changed frames of 284; largest change 70.7 % of the screen); picks [('25', '+4.00s'), ('mid', '+6.00s'), ('75', '+7.95s'), ('end', '+10.35s'), ('at2', '+4.05s'), ('at4', '+6.05s'), ('at6', '+8.05s'), ('at8', '+10.05s')]; sheet 41 frames
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" cont
REC an-dev-upgrade-my (emu): FRAMES: 178 recorded frames (0.00–8.00 s) → 161 frames at 20 fps
MOTION dev-upgrade-my: motion +1.75 … +3.10 s after the tap (1.35 s, 7 changed frames of 161; largest change 58.7 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.40s'), ('75', '+2.75s'), ('end', '+3.50s')]; sheet 28 frames
D2 Моето (18.12.2026): still SIGNED IN; name-day greeting none (expected); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
D2 streak: [text="6 седмици поред"]
## D3. Data after the update: the bell, „Искам да прочета“, the palette
D3 bell Игнажден: SET (expected SET)
D3 want list: text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книги" text="1 книга е просрочена" text="Искам да прочета" text="2 книги в списъка" text="Моето членство" text="Статус и валидност" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят про
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
## D4. „Моите книги“ and „Прочетени книги“ after the update
REC an-dev-upgrade-loans (emu): FRAMES: 185 recorded frames (0.00–8.20 s) → 165 frames at 20 fps
MOTION dev-upgrade-loans: motion +1.45 … +3.60 s after the tap (2.15 s, 10 changed frames of 165; largest change 29.8 % of the screen); picks [('25', '+1.95s'), ('mid', '+2.50s'), ('75', '+3.05s'), ('end', '+4.00s')]; sheet 30 frames
D4 loans: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" text="Срокът изтече на 16.12.2026" text="Уд
REC an-dev-upgrade-history (emu): FRAMES: 215 recorded frames (0.00–9.18 s) → 185 frames at 20 fps
MOTION dev-upgrade-history: motion +1.40 … +2.65 s after the tap (1.25 s, 8 changed frames of 185; largest change 13.8 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.05s')]; sheet 29 frames
D4 History snackbar []
## D5. A third book into „Искам да прочета“: no first-book confetti
REC an-dev-upgrade-want-third (emu): FRAMES: 196 recorded frames (0.00–8.41 s) → 169 frames at 20 fps
MOTION dev-upgrade-want-third: motion +1.85 … +3.25 s after the tap (1.40 s, 9 changed frames of 169; largest change 11.7 % of the screen); picks [('25', '+2.20s'), ('mid', '+2.55s'), ('75', '+2.90s'), ('end', '+3.65s')]; sheet 28 frames
D5 snackbar []
## D6. The name day after the update: the device date → 4.01.2027 — the posy once; a restart — static; back to today — none
## R-nameday-upgraded. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:27 EET
TZ: Sat 2026-12-19 00:27:33 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-upgraded (emu): FRAMES: 190 recorded frames (0.00–9.05 s) → 182 frames at 20 fps
MOTION nameday-upgraded: motion +1.40 … +4.65 s after the tap (3.25 s, 14 changed frames of 182; largest change 58.0 % of the screen); picks [('25', '+2.20s'), ('mid', '+3.00s'), ('75', '+3.80s'), ('end', '+5.05s'), ('at0.8', '+2.20s'), ('at1.4', '+2.80s'), ('at2.0', '+3.40s')]; sheet 30 frames
NAMEDAY-upgraded 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-upgraded posy box [58 723 258 921]
REC an-nameday-again-upgraded (emu): FRAMES: 155 recorded frames (0.00–7.28 s) → 146 frames at 20 fps
MOTION nameday-again-upgraded: motion +2.95 … +3.20 s after the tap (0.25 s, 9 changed frames of 146; largest change 59.0 % of the screen); in the box 58 723 258 921: changes +2.95 … +3.20 s (2 changed frames, 0.25 s); 1 box segment(s), the picks follow the last: +2.95 … +3.20 s; picks [('25', '+3.00s'), ('mid', '+3.05s'), ('75', '+3.10s'), ('end', '+3.60s')]; sheet 27 frames
REC an-nameday-restart-upgraded (emu): FRAMES: 139 recorded frames (0.01–7.06 s) → 142 frames at 20 fps
MOTION nameday-restart-upgraded: motion +2.61 … +3.11 s after the tap (0.50 s, 12 changed frames of 142; largest change 59.1 % of the screen); in the box 58 723 258 921: changes +2.61 … +3.11 s (2 changed frames, 0.50 s); 1 box segment(s), the picks follow the last: +2.61 … +3.11 s; picks [('25', '+2.71s'), ('mid', '+2.86s'), ('75', '+2.96s'), ('end', '+3.51s')]; sheet 31 frames
NAMEDAY-upgraded celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-upgraded 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:29:46 UTC 2026
NAMEDAY-upgraded today (18.12.2026): greeting none (expected)
NAMEDAY-upgraded: FATAL(any process)=0 of the app=0 ANR=0
## D7. Sign out (diary kept) and sign in again after the update
SIGNOUT d-so dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT d-so after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT d-so confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
LOGIN after-upgrade: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34d_26 (API 26, 1.2.54-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34d_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1
== MISSING: 0 distinct
== SMALL: 1 distinct
   'Виж публикацията'  [1 screens: d-bell-ignazhden]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 12 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 929 мс, последен 929 мс | Пълно показване: медиана 929 мс, последно 929 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 929 мс, последен 929 мс" text="Пълно показване: медиана 929 мс, последно 929 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5551', '7403', '8954', '9211', '9407', '9654', '10564']): 456 in 112 groups
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      10  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      10  E/ResourceType: Style contains key with bad entry: #
      10  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  E/eglCodecCommon: glUtilsParamSize: unknow param #
       9  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       9  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       5  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
contact sheets: 13 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10564']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34d_36x

```
part w34d_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed 1.2.53 devDebug: devDebug 1.2.53 0fe631d (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, w34-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир));  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7068 ms
## D1. On 1.2.53 devDebug: the demo reader („Тихомир Демо Читател“) signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
CAP dev-base/d-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 1 ден" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.53: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## D2. adb install -r of the 1.2.54 devDebug, the first launch recorded (an ordinary day: no name day, no celebration)
adb install -r: Success; now:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
REC an-dev-upgrade-first (emu): FRAMES: 219 recorded frames (0.00–14.13 s) → 283 frames at 20 fps
MOTION dev-upgrade-first: motion +2.85 … +4.60 s after the tap (1.75 s, 7 changed frames of 283; largest change 91.4 % of the screen); picks [('25', '+3.25s'), ('mid', '+3.70s'), ('75', '+4.15s'), ('end', '+5.00s'), ('at2', '+4.85s'), ('at4', '+6.85s'), ('at6', '+8.85s'), ('at8', '+10.85s')]; sheet 42 frames
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" cont
REC an-dev-upgrade-my (emu): FRAMES: 141 recorded frames (0.00–8.34 s) → 168 frames at 20 fps
MOTION dev-upgrade-my: motion +1.70 … +4.35 s after the tap (2.65 s, 6 changed frames of 168; largest change 58.4 % of the screen); picks [('25', '+2.35s'), ('mid', '+3.00s'), ('75', '+3.65s'), ('end', '+4.75s')]; sheet 30 frames
D2 Моето (18.12.2026): still SIGNED IN; name-day greeting none (expected); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
D2 streak: [text="6 седмици поред"]
## D3. Data after the update: the bell, „Искам да прочета“, the palette
D3 bell Игнажден: SET (expected SET)
D3 want list: text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книги" text="1 книга е просрочена" text="Искам да пр
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
## D4. „Моите книги“ and „Прочетени книги“ after the update
REC an-dev-upgrade-loans (emu): FRAMES: 156 recorded frames (0.00–8.30 s) → 167 frames at 20 fps
MOTION dev-upgrade-loans: motion +1.50 … +5.15 s after the tap (3.65 s, 9 changed frames of 167; largest change 32.2 % of the screen); picks [('25', '+2.40s'), ('mid', '+3.30s'), ('75', '+4.20s'), ('end', '+5.55s')]; sheet 28 frames
D4 loans: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" text="Срокът изтече на 16.12.2026" text="Уд
REC an-dev-upgrade-history (emu): FRAMES: 191 recorded frames (0.00–9.30 s) → 187 frames at 20 fps
MOTION dev-upgrade-history: motion +1.55 … +3.70 s after the tap (2.15 s, 6 changed frames of 187; largest change 28.5 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.60s'), ('75', '+3.15s'), ('end', '+4.10s')]; sheet 32 frames
D4 History snackbar []
## D5. A third book into „Искам да прочета“: no first-book confetti
REC an-dev-upgrade-want-third (emu): FRAMES: 145 recorded frames (0.00–8.31 s) → 167 frames at 20 fps
MOTION dev-upgrade-want-third: motion +2.30 … +6.95 s after the tap (4.65 s, 15 changed frames of 167; largest change 10.9 % of the screen); picks [('25', '+3.45s'), ('mid', '+4.60s'), ('75', '+5.75s'), ('end', '+7.35s')]; sheet 27 frames
D5 snackbar []
## D6. The name day after the update: the device date → 4.01.2027 — the posy once; a restart — static; back to today — none
## R-nameday-upgraded. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:30 EET
TZ: Sat 2026-12-19 00:30:55 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-upgraded (emu): FRAMES: 155 recorded frames (0.00–9.41 s) → 189 frames at 20 fps
MOTION nameday-upgraded: motion +0.45 … +5.95 s after the tap (5.50 s, 11 changed frames of 189; largest change 53.0 % of the screen); picks [('25', '+1.80s'), ('mid', '+3.20s'), ('75', '+4.55s'), ('end', '+6.35s'), ('at0.8', '+1.25s'), ('at1.4', '+1.85s'), ('at2.0', '+2.45s')]; sheet 31 frames
NAMEDAY-upgraded 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-upgraded posy box [58 788 258 986]
REC an-nameday-again-upgraded (emu): FRAMES: 98 recorded frames (0.00–7.23 s) → 145 frames at 20 fps
MOTION nameday-again-upgraded: motion +5.05 … +5.05 s after the tap (0.00 s, 8 changed frames of 145; largest change 49.4 % of the screen); in the box 58 788 258 986: changes +5.05 … +5.05 s (1 changed frames, 0.00 s); 1 box segment(s), the picks follow the last: +5.05 … +5.05 s; picks [('25', '+5.05s'), ('mid', '+5.05s'), ('75', '+5.05s'), ('end', '+5.45s')]; sheet 22 frames
REC an-nameday-restart-upgraded (emu): FRAMES: 102 recorded frames (0.00–7.36 s) → 148 frames at 20 fps
MOTION nameday-restart-upgraded: motion +5.40 … +5.40 s after the tap (0.00 s, 12 changed frames of 148; largest change 56.7 % of the screen); in the box 58 788 258 986: changes +3.80 … +5.40 s (2 changed frames, 1.60 s); 2 box segment(s), the picks follow the last: +5.40 … +5.40 s; picks [('25', '+5.40s'), ('mid', '+5.40s'), ('75', '+5.40s'), ('end', '+5.80s')]; sheet 23 frames
NAMEDAY-upgraded celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-upgraded 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:34:09 UTC 2026
NAMEDAY-upgraded today (18.12.2026): greeting none (expected)
NAMEDAY-upgraded: FATAL(any process)=0 of the app=0 ANR=0
## D7. Sign out (diary kept) and sign in again after the update
SIGNOUT d-so dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT d-so after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT d-so confirmed: guest (Вход on the screen); text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" text="Срокове и удължаване · след вход" 
LOGIN after-upgrade: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34d_36x (API 36, 1.2.54-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34d_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 12 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1738 мс, последен 1738 мс | Пълно показване: медиана 1738 мс, последно 1738 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1738 мс, последен 1738 мс" text="Пълно показване: медиана 1738 мс, последно 1738 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4253', '7058', '8754', '9277', '9725', '10129', '11038']): 1140 in 149 groups
     208  W/Codec2Client: query -- param skipped: index = #.
     148  W/ColorUtils: expected specified color aspects (#:#:#:#)
      64  W/HWUI: Image decoding logging dropped!
      52  E/MediaCodec: Media Quality Service not found.
      52  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      47  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      26  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      10  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      10  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      10  W/HWUI: Unknown dataspace #
       9  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       9  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
contact sheets: 13 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11038']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=38 total=72
== Davey: 7
   davey events=7 max=1388ms median=908ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34f_26

```
part w34f_26; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1683 ms
## N0. The wave 34 screens on a phone (1.2.54, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0); each screen turned to landscape and back
## M-crawl. „Моето“ › „Читалището“ › „Членска карта“: the tile and the member sign-in screen
MEMBER-crawl tile: section „Читалището“ ?; description [text="Вход с членски номер и ПИН"]
ROT member-tile-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT member-tile-crawl: back (0): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Доба; FATAL(any process)=0 of the app=0 ANR=0
MEMBER-crawl sign-in screen: heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят 
ROT member-signin-crawl: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT member-signin-crawl: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
MEMBER-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-crawl. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-crawl: „За теб“ after 5 swipes; HDR 'За теб': text 1592..1662 (h 70 px), next node top 1704 (gap 42 px)
REC an-worm-home-crawl (dev): FRAMES: 17 recorded frames (0.00–2.63 s) → 54 frames at 20 fps
MOTION worm-home-crawl: motion +0.10 … +1.90 s after the tap (1.80 s, 8 changed frames of 54; largest change 57.4 % of the screen); picks [('25', '+0.55s'), ('mid', '+1.00s'), ('75', '+1.45s'), ('end', '+2.30s'), ('at0.8', '+0.90s'), ('at1.2', '+1.30s'), ('at1.8', '+1.90s'), ('at2.5', '+2.35s')]; sheet 20 frames
WORM-crawl after: HDR 'За теб': text 1501..1571 (h 70 px), next node top 1613 (gap 42 px)
ROT worm-home-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT worm-home-crawl: back (0): front app; content-desc="Снимка 1" text="Фотодокументална изложба" text="30 снимки" content-desc="Сградата на читалището в Яворец" ; FATAL(any process)=0 of the app=0 ANR=0
## B-surprise-crawl. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-crawl (dev): FRAMES: 38 recorded frames (0.00–6.64 s) → 135 frames at 20 fps
MOTION worm-surprise-crawl: motion +1.90 … +6.15 s after the tap (4.25 s, 22 changed frames of 135; largest change 86.5 % of the screen); picks [('25', '+2.95s'), ('mid', '+4.00s'), ('75', '+5.05s'), ('end', '+6.40s'), ('at2', '+3.90s'), ('at3', '+4.90s'), ('at4', '+5.90s')]; sheet 23 frames
SURPRISE-crawl: text="Още една" text="Към книгата" 
ROT surprise-crawl: turned (0 → 1): front app; content-desc="Предложение: Студеният детството — Николай Димитров" text="Още една" text="Към книгата" content-desc="Затвори" 
ROT surprise-crawl: back (0): front app; content-desc="Предложение: Студеният детството — Николай Димитров" text="Още една" text="Към книгата" content-desc="Затв; FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-crawl. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-crawl (dev): FRAMES: 17 recorded frames (0.00–2.99 s) → 62 frames at 20 fps
MOTION quiz-q1-crawl: motion +1.30 … +2.40 s after the tap (1.10 s, 10 changed frames of 62; largest change 19.7 % of the screen); picks [('25', '+1.55s'), ('mid', '+1.85s'), ('75', '+2.10s'), ('end', '+2.75s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 19 frames
QUIZ-crawl q1: WRONG (recording quiz-q1-crawl: jug expected)
ROT quiz-crawl: turned (0 → 1): front app; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Прекъсване от войните" text="Проект „Глобални библиотеки“" text="Общносте
ROT quiz-crawl: back (0): front app; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Прекъсване от войните" text="Проект „Глобал; FATAL(any process)=0 of the app=0 ANR=0
REC an-quiz-q2-crawl (dev): FRAMES: 17 recorded frames (0.00–2.95 s) → 61 frames at 20 fps
MOTION quiz-q2-crawl: motion +1.30 … +2.35 s after the tap (1.05 s, 10 changed frames of 61; largest change 18.4 % of the screen); picks [('25', '+1.55s'), ('mid', '+1.80s'), ('75', '+2.05s'), ('end', '+2.70s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 19 frames
QUIZ-crawl q2: WRONG (recording quiz-q2-crawl: jug expected)
REC an-quiz-q3-crawl (dev): FRAMES: 16 recorded frames (0.00–2.92 s) → 60 frames at 20 fps
MOTION quiz-q3-crawl: motion +1.30 … +2.30 s after the tap (1.00 s, 10 changed frames of 60; largest change 20.5 % of the screen); picks [('25', '+1.55s'), ('mid', '+1.80s'), ('75', '+2.05s'), ('end', '+2.65s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 17 frames
QUIZ-crawl q3: WRONG (recording quiz-q3-crawl: jug expected)
REC an-quiz-q4-crawl (dev): FRAMES: 16 recorded frames (0.00–2.92 s) → 60 frames at 20 fps
MOTION quiz-q4-crawl: motion +1.35 … +2.30 s after the tap (0.95 s, 10 changed frames of 60; largest change 21.0 % of the screen); picks [('25', '+1.55s'), ('mid', '+1.80s'), ('75', '+2.05s'), ('end', '+2.65s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 20 frames
QUIZ-crawl q4: WRONG (recording quiz-q4-crawl: jug expected)
REC an-quiz-q5-crawl (dev): FRAMES: 17 recorded frames (0.00–3.02 s) → 62 frames at 20 fps
MOTION quiz-q5-crawl: motion +1.30 … +2.35 s after the tap (1.05 s, 10 changed frames of 62; largest change 18.4 % of the screen); picks [('25', '+1.55s'), ('mid', '+1.80s'), ('75', '+2.05s'), ('end', '+2.75s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 19 frames
QUIZ-crawl q5: WRONG (recording quiz-q5-crawl: jug expected)
REC an-quiz-result-partial-crawl (dev): FRAMES: 9 recorded frames (0.00–2.23 s) → 46 frames at 20 fps
MOTION quiz-result-partial-crawl: motion +1.30 … +1.70 s after the tap (0.40 s, 3 changed frames of 46; largest change 29.1 % of the screen); picks [('25', '+1.40s'), ('mid', '+1.50s'), ('75', '+1.60s'), ('end', '+1.95s'), ('at0.8', '+1.95s'), ('at1.5', '+1.95s')]; sheet 19 frames
QUIZ-crawl result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="0/5" text="0 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-crawl answers learned: Първа копка|Пролетта на варварите|Организирано читалищно дело|Театрален кръжец и зараждане на идеята|Нора Робъртс|
QUIZ-crawl: one pass only
## B-np-crawl. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-crawl (dev): FRAMES: 14 recorded frames (0.00–11.93 s) → 240 frames at 20 fps
MOTION np-press-crawl: motion +1.75 … +2.50 s after the tap (0.75 s, 6 changed frames of 240; largest change 53.2 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.10s'), ('75', '+2.30s'), ('end', '+2.90s'), ('at0.5', '+2.25s'), ('at1.0', '+2.75s'), ('at1.5', '+3.25s')]; sheet 36 frames
NP-crawl first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
ROT np-crawl: turned (0 → 1): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" co
ROT np-crawl: back (0): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" ; FATAL(any process)=0 of the app=0 ANR=0
NP-crawl CACHED article reopened: page label after [ 1699 1738 1757 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-crawl (dev): FRAMES: 9 recorded frames (0.00–2.56 s) → 52 frames at 20 fps
MOTION np-cached-crawl: motion +1.85 … +2.20 s after the tap (0.35 s, 4 changed frames of 52; largest change 52.4 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.00s'), ('75', '+2.10s'), ('end', '+2.25s')]; sheet 16 frames
NET the app's connections DROPPED (uid 10077): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-crawl (dev): FRAMES: 85 recorded frames (0.00–10.12 s) → 204 frames at 20 fps
MOTION np-press-slow-crawl: motion +1.80 … +8.55 s after the tap (6.75 s, 57 changed frames of 204; largest change 57.9 % of the screen); picks [('25', '+3.45s'), ('mid', '+5.15s'), ('75', '+6.85s'), ('end', '+8.95s'), ('at0.5', '+2.30s'), ('at1', '+2.80s'), ('at2', '+3.80s'), ('at3', '+4.80s')]; sheet 30 frames
NP-crawl second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-crawl. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-crawl (dev): FRAMES: 105 recorded frames (0.00–11.55 s) → 232 frames at 20 fps
MOTION tl-crawl: motion +1.35 … +9.30 s after the tap (7.95 s, 63 changed frames of 232; largest change 23.6 % of the screen); picks [('25', '+3.30s'), ('mid', '+5.30s'), ('75', '+7.30s'), ('end', '+9.70s'), ('at0.9', '+2.25s'), ('at1.3', '+2.65s'), ('at2.2', '+3.55s')]; sheet 36 frames
TIMELINE-crawl jank (4 recorded swipes): frames 104, janky 102 (98.08%), p50 150ms, p90 150ms, p95 200ms, p99 200ms, slow UI thread 54
ROT tl-crawl: turned (0 → 1): front app; content-desc="1927. Въздържателно дружество „Борба“. Основано от активни читалищни дейци с председател Илия Христов. Беседи, реферати и театрални пост
ROT tl-crawl: back (0): front app; content-desc="1927. Въздържателно дружество „Борба“. Основано от активни читалищни дейци с председател Илия Христов. Бес; FATAL(any process)=0 of the app=0 ANR=0
## B-join-crawl. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=0
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-crawl before: consent [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line absent
REC an-join-heart-crawl (dev): FRAMES: 36 recorded frames (0.00–8.61 s) → 182 frames at 20 fps
MOTION join-heart-crawl: motion +1.35 … +3.15 s after the tap (1.80 s, 18 changed frames of 182; largest change 12.9 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.25s'), ('75', '+2.70s'), ('end', '+3.55s'), ('at0.6', '+1.95s'), ('at1.2', '+2.55s'), ('at2', '+3.35s')]; sheet 32 frames
JOIN-crawl after the consent tap: consent [checkable=true checked=true bounds=[42,1261][1038,1525]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 0
ROT join-crawl: turned (0 → 1): front app; text="Библиотека" text="Фолклорна група" text="Народни танци" text="„Яворски хлапета“" text="Клубове и кръжоци" 
ROT join-crawl: back (0): front app; text="ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ)" text="Библиотека" text="Фолклорна група" text="Народни танци" ; FATAL(any process)=0 of the app=0 ANR=0
JOIN-crawl consent unticked again: [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line hidden
JOIN-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-crawl. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-crawl: save @ 778 1958, the canvas on the screen [42 252 1038 1248]
REC an-emb-knot-crawl (dev): FRAMES: 30 recorded frames (0.00–6.12 s) → 123 frames at 20 fps
MOTION emb-knot-crawl: motion +4.85 … +4.95 s after the tap (0.10 s, 18 changed frames of 123; largest change 6.2 % of the screen); in the box 42 252 1038 1248: changes +1.75 … +4.95 s (13 changed frames, 3.20 s); 2 box segment(s), the picks follow the last: +4.85 … +4.95 s; picks [('25', '+4.85s'), ('mid', '+4.90s'), ('75', '+4.90s'), ('end', '+5.35s'), ('at0.4', '+5.25s'), ('at0.8', '+5.65s'), ('at1.2', '+5.80s'), ('at1.6', '+5.80s')]; sheet 22 frames
EMB-crawl after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
ROT emb-crawl: turned (0 → 1): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="
ROT emb-crawl: back (0): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="; FATAL(any process)=0 of the app=0 ANR=0
EMB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-season-crawl. Home after a cold start on: 041510002027.00:spring 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:32 EET
TZ: Sat 2026-12-19 00:32:02 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027 (set as UTC 041507002027.00 for 041510002027.00 Europe/Sofia)
REC an-season-spring-crawl (dev): FRAMES: 57 recorded frames (0.00–16.99 s) → 341 frames at 20 fps
MOTION season-spring-crawl: motion +1.85 … +4.10 s after the tap (2.25 s, 14 changed frames of 341; largest change 82.8 % of the screen); picks [('25', '+2.40s'), ('mid', '+2.95s'), ('75', '+3.50s'), ('end', '+4.50s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 49 frames
SCENE season-spring-crawl: SCENEAT header +3.05 s, scene +3.75 s, delay 0.70 s (expected ≥ 0.9 s); final scene ink 10.4 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION season-spring-crawl-scene: motion +3.75 … +4.80 s after the tap (1.05 s, 14 changed frames of 341; largest change 82.8 % of the screen); in the box 834 132 952 253: changes +2.15 … +4.80 s (9 changed frames, 2.65 s); 2 box segment(s), the picks follow the last: +3.75 … +4.80 s; picks [('25', '+4.00s'), ('mid', '+4.25s'), ('75', '+4.50s'), ('end', '+5.20s'), ('at0.3', '+4.05s'), ('at0.6', '+4.35s'), ('at1.0', '+4.75s')]; sheet 0 frames
SCENE season-spring-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 7.3 %
DATE season-spring-crawl (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
ROT dates-spring-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-spring-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-crawl (dev): FRAMES: 59 recorded frames (0.00–17.04 s) → 342 frames at 20 fps
MOTION season-summer-crawl: motion +1.75 … +4.30 s after the tap (2.55 s, 19 changed frames of 342; largest change 77.6 % of the screen); picks [('25', '+2.35s'), ('mid', '+3.00s'), ('75', '+3.65s'), ('end', '+4.70s'), ('at3', '+4.75s'), ('at5', '+6.75s'), ('at7', '+8.75s'), ('at9', '+10.75s'), ('at11', '+12.75s')]; sheet 47 frames
SCENE season-summer-crawl: SCENEAT header +3.00 s, scene +3.85 s, delay 0.85 s (expected ≥ 0.9 s); final scene ink 13.0 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION season-summer-crawl-scene: motion +3.85 … +4.70 s after the tap (0.85 s, 19 changed frames of 342; largest change 77.6 % of the screen); in the box 834 132 952 253: changes +2.05 … +4.70 s (9 changed frames, 2.65 s); 2 box segment(s), the picks follow the last: +3.85 … +4.70 s; picks [('25', '+4.05s'), ('mid', '+4.25s'), ('75', '+4.45s'), ('end', '+5.10s'), ('at0.3', '+4.15s'), ('at0.6', '+4.45s'), ('at1.0', '+4.85s')]; sheet 0 frames
SCENE season-summer-crawl colours: final frame, scene box: yellow 3.6 %, red 0.0 %, green 4.4 %
DATE season-summer-crawl (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
ROT dates-summer-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-summer-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 22:34:03 UTC 2026
B-season-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-crawl. Home after a cold start on: 050610002027.00:gergyovden 110110002026.00:enlighteners (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:34 EET
TZ: Sat 2026-12-19 00:34:28 EET; persist.sys.timezone Europe/Sofia
device date now: Thu May  6 10:00:02 EEST 2027 (set as UTC 050607002027.00 for 050610002027.00 Europe/Sofia)
REC an-holiday-gergyovden-crawl (dev): FRAMES: 154 recorded frames (0.00–19.85 s) → 400 frames at 20 fps
MOTION holiday-gergyovden-crawl: motion +1.85 … +4.15 s after the tap (2.30 s, 16 changed frames of 400; largest change 82.5 % of the screen); picks [('25', '+2.40s'), ('mid', '+3.00s'), ('75', '+3.55s'), ('end', '+4.55s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 54 frames
SCENE holiday-gergyovden-crawl: SCENEAT header +3.45 s, scene +3.60 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 13.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-gergyovden-crawl-scene: motion +2.10 … +4.35 s after the tap (2.25 s, 16 changed frames of 400; largest change 82.5 % of the screen); in the box 834 132 952 253: changes +2.10 … +4.35 s (10 changed frames, 2.25 s); 1 box segment(s), the picks follow the last: +2.10 … +4.35 s; picks [('25', '+2.65s'), ('mid', '+3.20s'), ('75', '+3.75s'), ('end', '+4.75s'), ('at0.3', '+2.40s'), ('at0.6', '+2.70s'), ('at1.0', '+3.10s')]; sheet 0 frames
SCENE holiday-gergyovden-crawl colours: final frame, scene box: yellow 0.0 %, red 0.1 %, green 6.2 %
DATE holiday-gergyovden-crawl (2027-05-06 10:00 EEST): greeting [text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка и Генчо" text="Всички имена (18)" content-desc="Изп
ROT dates-gergyovden-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-gergyovden-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Sun Nov  1 10:00:02 EET 2026 (set as UTC 110108002026.00 for 110110002026.00 Europe/Sofia)
REC an-holiday-enlighteners-crawl (dev): FRAMES: 156 recorded frames (0.00–19.91 s) → 399 frames at 20 fps
MOTION holiday-enlighteners-crawl: motion +1.90 … +3.80 s after the tap (1.90 s, 13 changed frames of 399; largest change 78.1 % of the screen); picks [('25', '+2.35s'), ('mid', '+2.85s'), ('75', '+3.30s'), ('end', '+4.20s'), ('at3', '+4.90s'), ('at5', '+6.90s'), ('at7', '+8.90s'), ('at9', '+10.90s'), ('at11', '+12.90s')]; sheet 50 frames
SCENE holiday-enlighteners-crawl: SCENEAT header +2.85 s, scene +3.10 s, delay 0.25 s (expected ≥ 0.9 s); final scene ink 11.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION holiday-enlighteners-crawl-scene: motion +2.00 … +3.85 s after the tap (1.85 s, 13 changed frames of 399; largest change 78.1 % of the screen); in the box 834 132 952 253: changes +2.00 … +3.85 s (10 changed frames, 1.85 s); 1 box segment(s), the picks follow the last: +2.00 … +3.85 s; picks [('25', '+2.45s'), ('mid', '+2.90s'), ('75', '+3.35s'), ('end', '+4.25s'), ('at0.3', '+2.30s'), ('at0.6', '+2.60s'), ('at1.0', '+3.00s')]; sheet 0 frames
SCENE holiday-enlighteners-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-crawl (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
ROT dates-enlighteners-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-enlighteners-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-11-01 08:01 UTC
device date now: Fri Dec 18 22:36:36 UTC 2026
B-holiday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-crawl. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:36 EET
TZ: Sat 2026-12-19 00:37:00 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026 (set as UTC 121708002026.00 for 121710002026.00 Europe/Sofia)
REC an-birthday-birthday-crawl (dev): FRAMES: 155 recorded frames (0.00–19.96 s) → 402 frames at 20 fps
MOTION birthday-birthday-crawl: motion +1.80 … +5.55 s after the tap (3.75 s, 27 changed frames of 402; largest change 83.2 % of the screen); picks [('25', '+2.70s'), ('mid', '+3.65s'), ('75', '+4.60s'), ('end', '+5.95s'), ('at3', '+4.80s'), ('at5', '+6.80s'), ('at7', '+8.80s'), ('at9', '+10.80s'), ('at11', '+12.80s')]; sheet 51 frames
SCENE birthday-birthday-crawl: SCENEAT header +3.00 s, scene +3.25 s, delay 0.25 s (expected ≥ 0.9 s); final scene ink 16.0 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
MOTION birthday-birthday-crawl-scene: motion +12.90 … +19.55 s after the tap (6.65 s, 27 changed frames of 402; largest change 83.2 % of the screen); in the box 834 132 952 253: changes +2.10 … +19.55 s (49 changed frames, 17.45 s); 2 box segment(s), the picks follow the last: +12.90 … +19.55 s; picks [('25', '+14.55s'), ('mid', '+16.20s'), ('75', '+17.85s'), ('end', '+19.75s'), ('at0.3', '+13.20s'), ('at0.6', '+13.50s'), ('at1.0', '+13.90s')]; sheet 0 frames
SCENE birthday-birthday-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-crawl (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY crawl: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY crawl: „На този ден“ hidden (expected)
ROT dates-birthday-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-birthday-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 22:38:12 UTC 2026
B-birthday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-crawl. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-crawl (dev): FRAMES: 32 recorded frames (0.00–4.91 s) → 99 frames at 20 fps
MOTION onb-door-crawl: motion +2.00 … +4.25 s after the tap (2.25 s, 16 changed frames of 99; largest change 99.1 % of the screen); in the box 162 192 918 1152: changes +2.00 … +4.25 s (13 changed frames, 2.25 s); 1 box segment(s), the picks follow the last: +2.00 … +4.25 s; picks [('25', '+2.55s'), ('mid', '+3.10s'), ('75', '+3.65s'), ('end', '+4.60s'), ('at0.5', '+2.50s'), ('at1', '+3.00s'), ('at2', '+4.00s')]; sheet 22 frames
ONB-crawl page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
ROT onb1-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 1 от 3" text="Напред" 
ROT onb1-crawl: back (0): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — вина; FATAL(any process)=0 of the app=0 ANR=0
REC an-onb-book-crawl (dev): FRAMES: 20 recorded frames (0.00–3.62 s) → 74 frames at 20 fps
MOTION onb-book-crawl: motion +1.55 … +2.85 s after the tap (1.30 s, 13 changed frames of 74; largest change 15.9 % of the screen); in the box 162 192 918 1152: changes +1.55 … +2.85 s (13 changed frames, 1.30 s); 1 box segment(s), the picks follow the last: +1.55 … +2.85 s; picks [('25', '+1.85s'), ('mid', '+2.20s'), ('75', '+2.50s'), ('end', '+3.25s'), ('at0.6', '+2.15s'), ('at1.2', '+2.75s'), ('at2', '+3.35s')]; sheet 19 frames
ONB-crawl page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-crawl (dev): FRAMES: 16 recorded frames (0.00–3.83 s) → 78 frames at 20 fps
MOTION onb-horo-crawl: motion +1.65 … +3.55 s after the tap (1.90 s, 12 changed frames of 78; largest change 28.2 % of the screen); in the box 162 192 918 1152: changes +1.65 … +3.55 s (14 changed frames, 1.90 s); 1 box segment(s), the picks follow the last: +1.65 … +3.55 s; picks [('25', '+2.10s'), ('mid', '+2.60s'), ('75', '+3.05s'), ('end', '+3.55s'), ('at0.6', '+2.25s'), ('at1.2', '+2.85s'), ('at2', '+3.55s')]; sheet 19 frames
ONB-crawl page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ROT onb3-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 3 от 3" text="Вход с читателски данни" text="Продължи без вход" 
ROT onb3-crawl: back (0): front app; text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телеф; FATAL(any process)=0 of the app=0 ANR=0
ONB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.54)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.54)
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
CRAWL home/1 '18–23' @ 409 1444 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1415 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 1 ден" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 895 1746 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 1947 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Сградата на читалището в Яворец' @ 860 1947 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 11 targets: Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1344 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 900 1642 → app; back arrow no; tabs visible; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 1934 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 1934 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 1934 → app; back arrow yes; tabs hidden; text="Забравеният морето — том 3" text="Анета Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Снимка 1|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/3 'Пътят на пътя' @ 194 1853 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1853 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1853 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 8 targets: Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|
CRAWL home/4 'Място 1' @ 230 1538 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1538 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1538 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'СЪБИТИЕ  ·  16 октомври 2026 г.' @ 540 2016 → app; back arrow yes; tabs hidden; content-desc="Фолклорно пътешествие из Пиринска, Родопска и Тракийска област в Яворец." text="СЪБИТИЕ  ·  16 октомври 2026 г." text="Фолклорно пътешествие из Пиринска, Ро; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 6 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|
CRAWL my/0 'Вход' @ 540 935 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1061 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 283 1408 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моите книги' @ 797 1408 → app; back arrow yes; tabs hidden; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Чит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 283 1792 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моето членство' @ 797 1792 → app; back arrow yes; tabs hidden; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 8 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|Известия|Членска карта|
CRAWL my/1 'Известия' @ 540 1572 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самия телефон — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на прил; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/1 'Членска карта' @ 540 1880 → app; back arrow yes; tabs hidden; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 13 targets: Съобщения|Събития|Дейности|Контакти|За читалището|Стани член|Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|
CRAWL more/0 'Съобщения' @ 154 366 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 411 366 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 668 366 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 925 366 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 540 666 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 818 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 970 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1122 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1274 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1544 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е общес; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е общес; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1775 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 305 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 151 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 444 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 54 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.54)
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
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.54)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 13 минути" conten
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
BOOK grouped: text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 14 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всич
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.54)
CAP fn/e-01-list: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=43 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 2 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=19 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=46 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-05-calendar-next: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CAP fn/e-06-leaf: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.54)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.54)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | Палитра · Яворец · Яворец · Злато и жито · Левски · Зелено и сребро
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.54 (2001400) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1667|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1865|FIELD [0888000000] focused=false y=2063|FIELD [test@] focused=true y=2261|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1143|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1341|FIELD [0888000000] focused=false y=1539|FIELD [test@] focused=true y=1737|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=300|FIELD [0888000000] focused=false y=498|FIELD [test@] focused=true y=696|FIELD [] focused=false y=1582|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=306|FIELD [0888000000] focused=false y=504|FIELD [test@] focused=true y=702|FIELD [] focused=false y=1480|FIELD [] focused=false y=2258|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=473|FIELD [с. Яворец, ул. Тестова 1] focused=false y=671|FIELD [0888000000] focused=false y=869|FIELD [test@] focused=false y=1067|FIELD [Родител Тестов] focused=true y=1953|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов · Име на родител / настойник *
JOIN dark: FIELD [Родител Тестов] focused=true y=743|FIELD [] focused=false y=1521|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1909][1038,2173]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.54)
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
CAP gsearch/01-home-collapsed: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг · Коледни тържества в читалище
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | Предстоящи събития · Всички · 18–23 · ДЕК · Коледа — Дядо Коледа пристиг · Коледни тържества в читалище
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
SEARCH 'кога работи библиотеката': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: content-desc="Петък, 18 декември 2026 г., днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Маршрут" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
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
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34f_26 (API 26, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34f_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 68 screens analysed, 0 dumps failed; totals MISSING=11 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=46
== MISSING: 10 distinct
   View@[1045,222][1080,348]  [2 screens: e-02-list-2, e-03-list-3]
   View@[0,471][1001,558]  [1 screens: tab-catalog-2]
   View@[42,231][1038,245]  [1 screens: tab-more-2]
   View@[1045,390][1080,516]  [1 screens: e-01-list]
   View@[42,2040][1038,2064]  [1 screens: e-02-list-2]
   View@[42,296][1038,359]  [1 screens: e-03-list-3]
   View@[42,1994][524,2274]  [1 screens: g-02-albums-scrolled]
   View@[556,1994][1038,2274]  [1 screens: g-02-albums-scrolled]
   View@[84,2237][996,2274]  [1 screens: 51-fields]
   EditText@[84,2258][996,2274]  [1 screens: 53-org]
== SMALL: 26 distinct
   'Всички'  [6 screens: 11-collapsed-dark, b-10-off-shelf, e-02-list-2, e-03-list-3, tab-home, tab-news-2]
   ''  [5 screens: 51-fields, 53-org, e-02-list-2, e-03-list-3, tab-more-2]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Тест Тестов Тестов'  [3 screens: 52-minor, 53-org, 62-dark-2]
   'Библиотека'  [2 screens: e-02-list-2, e-03-list-3]
   'Народен обичай'  [2 screens: e-02-list-2, e-03-list-3]
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Клубове и кръжоци'  [2 screens: 52-minor, 62-dark-2]
   'Доброволчество'  [2 screens: 52-minor, 62-dark-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Полица'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
   'Събитие'  [1 screens: tab-news-2]
   'Белият дома'  [1 screens: b-20-grouped]
contact sheets: 41 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 445 мс, последен 445 мс | Пълно показване: медиана 445 мс, последно 445 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 445 мс, последен 445 мс" text="Пълно показване: медиана 445 мс, последно 445 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5249', '6837', '7571', '11512', '11877', '12267', '12484', '12944', '13435', '13651', '14186', '14489']): 360 in 91 groups
      57  E/ResourceType: Style contains key with bad entry: #
      17  E/eglCodecCommon: glUtilsParamSize: unknow param #
      14  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      14  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/BasicSecureTextField: 	at j#.a(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       6  W/BasicSecureTextField: 	at rb#.d(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       6  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  W/BasicSecureTextField: 	at q#.h(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       4  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       4  W/GoogleApiManager: The service for gp# is not available: g#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       3  W/BasicSecureTextField: 	at pu#.a(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at pu#.d(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at cs#.invoke(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at vx#.c(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at vx#.invoke(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at l#.c(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at es#.a(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at vx#.e(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at vx#.f(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at wa.invoke(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at m#.X(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at sh#.n(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at f#.j(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       3  W/BasicSecureTextField: 	at fb#.a(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
contact sheets: 42 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5249', '6837', '7571', '11512', '11877', '12267', '12484', '12944', '13435', '13651', '14186', '14489']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=43 total=335
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34f_36x

```
part w34f_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 3874 ms
## N0. The wave 34 screens on a phone (1.2.54, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0); each screen turned to landscape and back
## M-crawl. „Моето“ › „Читалището“ › „Членска карта“: the tile and the member sign-in screen; ONE sign-in attempt with the dummy number 1 / PIN 000000 (expected: „още не е включена“ — the bridge answers 503)
MEMBER-crawl tile: section „Читалището“ ?; description [text="Вход с членски номер и ПИН"]
ROT member-tile-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT member-tile-crawl: back (0): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Доба; FATAL(any process)=0 of the app=0 ANR=0
MEMBER-crawl sign-in screen: heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят 
ROT member-signin-crawl: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT member-signin-crawl: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
MEMBER-crawl: the single attempt (number 1, PIN 000000) → „Вход“ @ 540 1369
MEMBER-crawl after the attempt: „…още не е включена…“ ABSENT; „Грешен членски номер или ПИН“ no; locked no; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="1" text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Временно не можем да заредим данните. Опитай отново след мал
MEMBER-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-crawl. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-crawl: „За теб“ after 5 swipes; HDR 'За теб': text 1567..1637 (h 70 px), next node top 1679 (gap 42 px)
REC an-worm-home-crawl (emu): FRAMES: 167 recorded frames (0.00–8.35 s) → 168 frames at 20 fps
MOTION worm-home-crawl: motion +1.50 … +4.15 s after the tap (2.65 s, 10 changed frames of 168; largest change 59.9 % of the screen); picks [('25', '+2.15s'), ('mid', '+2.80s'), ('75', '+3.45s'), ('end', '+4.55s'), ('at0.8', '+2.30s'), ('at1.2', '+2.70s'), ('at1.8', '+3.30s'), ('at2.5', '+4.00s')]; sheet 30 frames
WORM-crawl after: HDR 'За теб': text 1939..2009 (h 70 px), next node top 2051 (gap 42 px)
ROT worm-home-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT worm-home-crawl: back (0): front app; text="18–23" text="ДЕК" text="Коледа — Дядо Коледа пристига" text="Коледни тържества в читалището и ДГ „Дъга“." ; FATAL(any process)=0 of the app=0 ANR=0
## B-surprise-crawl. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-crawl (emu): FRAMES: 141 recorded frames (0.00–10.35 s) → 208 frames at 20 fps
MOTION worm-surprise-crawl: motion +2.80 … +9.25 s after the tap (6.45 s, 16 changed frames of 208; largest change 88.8 % of the screen); picks [('25', '+4.40s'), ('mid', '+6.00s'), ('75', '+7.60s'), ('end', '+9.65s'), ('at2', '+4.80s'), ('at3', '+5.80s'), ('at4', '+6.80s')]; sheet 32 frames
SURPRISE-crawl: text="Още една" text="Към книгата" 
ROT surprise-crawl: turned (0 → 1): front app; content-desc="Предложение: Огънят на мечтите — Стефка Колева" text="Още една" text="Към книгата" content-desc="Затвори" 
ROT surprise-crawl: back (0): front app; content-desc="Предложение: Огънят на мечтите — Стефка Колева" text="Още една" text="Към книгата" content-desc="Затвори" ; FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-crawl. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-crawl (emu): FRAMES: 139 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q1-crawl: motion +1.40 … +2.65 s after the tap (1.25 s, 6 changed frames of 124; largest change 19.9 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.05s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 23 frames
QUIZ-crawl q1: WRONG (recording quiz-q1-crawl: jug expected)
ROT quiz-crawl: turned (0 → 1): front app; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Прекъсване от войните" text="Проект „Глобални библиотеки“" text="Общносте
ROT quiz-crawl: back (0): front app; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Прекъсване от войните" text="Проект „Глобал; FATAL(any process)=0 of the app=0 ANR=0
REC an-quiz-q2-crawl (emu): FRAMES: 135 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION quiz-q2-crawl: motion +1.45 … +2.50 s after the tap (1.05 s, 5 changed frames of 125; largest change 18.4 % of the screen); picks [('25', '+1.70s'), ('mid', '+1.95s'), ('75', '+2.20s'), ('end', '+2.90s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 28 frames
QUIZ-crawl q2: WRONG (recording quiz-q2-crawl: jug expected)
REC an-quiz-q3-crawl (emu): FRAMES: 133 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q3-crawl: motion +1.50 … +2.70 s after the tap (1.20 s, 6 changed frames of 124; largest change 20.9 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.10s'), ('75', '+2.40s'), ('end', '+3.10s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 26 frames
QUIZ-crawl q3: WRONG (recording quiz-q3-crawl: jug expected)
REC an-quiz-q4-crawl (emu): FRAMES: 135 recorded frames (0.00–6.14 s) → 124 frames at 20 fps
MOTION quiz-q4-crawl: motion +1.40 … +2.45 s after the tap (1.05 s, 5 changed frames of 124; largest change 21.2 % of the screen); picks [('25', '+1.65s'), ('mid', '+1.90s'), ('75', '+2.15s'), ('end', '+2.85s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
QUIZ-crawl q4: WRONG (recording quiz-q4-crawl: jug expected)
REC an-quiz-q5-crawl (emu): FRAMES: 135 recorded frames (0.00–6.22 s) → 125 frames at 20 fps
MOTION quiz-q5-crawl: motion +1.35 … +2.80 s after the tap (1.45 s, 7 changed frames of 125; largest change 18.8 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.05s'), ('75', '+2.40s'), ('end', '+3.20s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 25 frames
QUIZ-crawl q5: WRONG (recording quiz-q5-crawl: jug expected)
REC an-quiz-result-partial-crawl (emu): FRAMES: 214 recorded frames (0.00–9.25 s) → 186 frames at 20 fps
MOTION quiz-result-partial-crawl: motion +1.95 … +2.55 s after the tap (0.60 s, 2 changed frames of 186; largest change 28.4 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.25s'), ('75', '+2.40s'), ('end', '+2.95s'), ('at0.8', '+2.75s'), ('at1.5', '+3.45s')]; sheet 37 frames
QUIZ-crawl result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="0/5" text="0 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-crawl answers learned: Първа копка|Пролетта на варварите|Организирано читалищно дело|Театрален кръжец и зараждане на идеята|Нора Робъртс|
QUIZ-crawl: one pass only
## B-np-crawl. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-crawl (emu): FRAMES: 276 recorded frames (0.00–12.32 s) → 247 frames at 20 fps
MOTION np-press-crawl: motion +2.25 … +3.60 s after the tap (1.35 s, 5 changed frames of 247; largest change 67.8 % of the screen); picks [('25', '+2.55s'), ('mid', '+2.90s'), ('75', '+3.25s'), ('end', '+4.00s'), ('at0.5', '+2.75s'), ('at1.0', '+3.25s'), ('at1.5', '+3.75s')]; sheet 36 frames
NP-crawl first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
ROT np-crawl: turned (0 → 1): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" co
ROT np-crawl: back (0): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" ; FATAL(any process)=0 of the app=0 ANR=0
NP-crawl CACHED article reopened: page label after [ 2858 2807 2664 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-crawl (emu): FRAMES: 128 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION np-cached-crawl: motion +2.00 … +2.90 s after the tap (0.90 s, 4 changed frames of 124; largest change 35.6 % of the screen); picks [('25', '+2.20s'), ('mid', '+2.45s'), ('75', '+2.65s'), ('end', '+3.30s')]; sheet 24 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-crawl (emu): FRAMES: 277 recorded frames (0.00–14.16 s) → 284 frames at 20 fps
MOTION np-press-slow-crawl: motion +2.25 … +8.50 s after the tap (6.25 s, 28 changed frames of 284; largest change 79.1 % of the screen); picks [('25', '+3.80s'), ('mid', '+5.35s'), ('75', '+6.90s'), ('end', '+8.90s'), ('at0.5', '+2.75s'), ('at1', '+3.25s'), ('at2', '+4.25s'), ('at3', '+5.25s')]; sheet 40 frames
NP-crawl second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-crawl. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-crawl (emu): FRAMES: 196 recorded frames (0.00–11.97 s) → 240 frames at 20 fps
MOTION tl-crawl: motion +1.50 … +9.45 s after the tap (7.95 s, 30 changed frames of 240; largest change 23.7 % of the screen); picks [('25', '+3.45s'), ('mid', '+5.45s'), ('75', '+7.45s'), ('end', '+9.85s'), ('at0.9', '+2.40s'), ('at1.3', '+2.80s'), ('at2.2', '+3.70s')]; sheet 34 frames
TIMELINE-crawl jank (4 recorded swipes): frames 54, janky 54 (100.00%), p50 400ms, p90 500ms, p95 550ms, p99 550ms, slow UI thread 33
ROT tl-crawl: turned (0 → 1): front app; content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. 
ROT tl-crawl: back (0): front app; content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата г; FATAL(any process)=0 of the app=0 ANR=0
## B-join-crawl. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-crawl before: consent [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line absent
REC an-join-heart-crawl (emu): FRAMES: 194 recorded frames (0.00–9.26 s) → 186 frames at 20 fps
MOTION join-heart-crawl: motion +1.45 … +3.80 s after the tap (2.35 s, 11 changed frames of 186; largest change 20.1 % of the screen); picks [('25', '+2.00s'), ('mid', '+2.60s'), ('75', '+3.20s'), ('end', '+4.20s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.45s')]; sheet 33 frames
JOIN-crawl after the consent tap: consent [checkable=true checked=true bounds=[42,1445][1038,1709]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
ROT join-crawl: turned (0 → 1): front app; text="ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ)" text="Библиотека" text="Фолклорна група" text="Народни танци" text="„Яворски хлапета“" 
ROT join-crawl: back (0): front app; text="Колективно — организация" text="ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ)" text="Библиотека" text="Фолклорна група" ; FATAL(any process)=0 of the app=0 ANR=0
JOIN-crawl consent unticked again: [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line hidden
JOIN-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-crawl. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-crawl: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-crawl (emu): FRAMES: 156 recorded frames (0.00–8.24 s) → 166 frames at 20 fps
MOTION emb-knot-crawl: motion +5.70 … +5.80 s after the tap (0.10 s, 7 changed frames of 166; largest change 6.5 % of the screen); in the box 42 317 1038 1313: changes +2.30 … +5.80 s (8 changed frames, 3.50 s); 2 box segment(s), the picks follow the last: +5.70 … +5.80 s; picks [('25', '+5.70s'), ('mid', '+5.75s'), ('75', '+5.75s'), ('end', '+6.20s'), ('at0.4', '+6.10s'), ('at0.8', '+6.50s'), ('at1.2', '+6.90s'), ('at1.6', '+7.30s')]; sheet 26 frames
EMB-crawl after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
ROT emb-crawl: turned (0 → 1): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="
ROT emb-crawl: back (0): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="; FATAL(any process)=0 of the app=0 ANR=0
EMB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-season-crawl. Home after a cold start on: 041510002027.00:spring 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:36 EET
TZ: Sat 2026-12-19 00:36:17 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027 (set as UTC 041507002027.00 for 041510002027.00 Europe/Sofia)
REC an-season-spring-crawl (emu): FRAMES: 295 recorded frames (0.00–20.19 s) → 405 frames at 20 fps
MOTION season-spring-crawl: motion +0.10 … +4.45 s after the tap (4.35 s, 16 changed frames of 405; largest change 80.6 % of the screen); picks [('25', '+1.15s'), ('mid', '+2.25s'), ('75', '+3.35s'), ('end', '+4.85s'), ('at3', '+3.10s'), ('at5', '+5.10s'), ('at7', '+7.10s'), ('at9', '+9.10s'), ('at11', '+11.10s')]; sheet 51 frames
SCENE season-spring-crawl: SCENEAT header +8.95 s, scene +11.50 s, delay 2.55 s (expected ≥ 0.9 s); final scene ink 10.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-spring-crawl-scene: motion +11.50 … +12.05 s after the tap (0.55 s, 16 changed frames of 405; largest change 80.6 % of the screen); in the box 834 197 952 318: changes +2.55 … +12.05 s (4 changed frames, 9.50 s); 2 box segment(s), the picks follow the last: +11.50 … +12.05 s; picks [('25', '+11.60s'), ('mid', '+11.75s'), ('75', '+11.90s'), ('end', '+12.45s'), ('at0.3', '+11.80s'), ('at0.6', '+12.10s'), ('at1.0', '+12.50s')]; sheet 0 frames
SCENE season-spring-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 8.3 %
DATE season-spring-crawl (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
ROT dates-spring-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-spring-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-crawl (emu): FRAMES: 273 recorded frames (0.00–19.97 s) → 400 frames at 20 fps
MOTION season-summer-crawl: motion +0.40 … +5.15 s after the tap (4.75 s, 18 changed frames of 400; largest change 92.8 % of the screen); picks [('25', '+1.55s'), ('mid', '+2.75s'), ('75', '+3.95s'), ('end', '+5.55s'), ('at3', '+3.40s'), ('at5', '+5.40s'), ('at7', '+7.40s'), ('at9', '+9.40s'), ('at11', '+11.40s')]; sheet 50 frames
SCENE season-summer-crawl: SCENEAT header +7.30 s, scene +9.75 s, delay 2.45 s (expected ≥ 0.9 s); final scene ink 13.2 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-summer-crawl-scene: motion +9.75 … +10.00 s after the tap (0.25 s, 18 changed frames of 400; largest change 92.8 % of the screen); in the box 834 197 952 318: changes +3.65 … +10.00 s (3 changed frames, 6.35 s); 2 box segment(s), the picks follow the last: +9.75 … +10.00 s; picks [('25', '+9.80s'), ('mid', '+9.85s'), ('75', '+9.90s'), ('end', '+10.40s'), ('at0.3', '+10.05s'), ('at0.6', '+10.35s'), ('at1.0', '+10.75s')]; sheet 0 frames
SCENE season-summer-crawl colours: final frame, scene box: yellow 3.5 %, red 0.0 %, green 4.7 %
DATE season-summer-crawl (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
ROT dates-summer-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-summer-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 22:38:49 UTC 2026
B-season-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-crawl. Home after a cold start on: 050610002027.00:gergyovden 110110002026.00:enlighteners (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:39 EET
TZ: Sat 2026-12-19 00:39:27 EET; persist.sys.timezone Europe/Sofia
device date now: Thu May  6 10:00:02 EEST 2027 (set as UTC 050607002027.00 for 050610002027.00 Europe/Sofia)
REC an-holiday-gergyovden-crawl (emu): FRAMES: 283 recorded frames (0.00–19.97 s) → 400 frames at 20 fps
MOTION holiday-gergyovden-crawl: motion +0.15 … +4.90 s after the tap (4.75 s, 16 changed frames of 400; largest change 91.9 % of the screen); picks [('25', '+1.30s'), ('mid', '+2.50s'), ('75', '+3.70s'), ('end', '+5.30s'), ('at3', '+3.15s'), ('at5', '+5.15s'), ('at7', '+7.15s'), ('at9', '+9.15s'), ('at11', '+11.15s')]; sheet 53 frames
SCENE holiday-gergyovden-crawl: SCENEAT header +8.60 s, scene +8.65 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 13.8 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-gergyovden-crawl-scene: motion +13.05 … +18.65 s after the tap (5.60 s, 16 changed frames of 400; largest change 91.9 % of the screen); in the box 834 197 952 318: changes +2.65 … +18.65 s (26 changed frames, 16.00 s); 4 box segment(s), the picks follow the last: +13.05 … +18.65 s; picks [('25', '+14.45s'), ('mid', '+15.85s'), ('75', '+17.25s'), ('end', '+19.05s'), ('at0.3', '+13.35s'), ('at0.6', '+13.65s'), ('at1.0', '+14.05s')]; sheet 0 frames
SCENE holiday-gergyovden-crawl colours: final frame, scene box: yellow 0.0 %, red 0.1 %, green 6.8 %
DATE holiday-gergyovden-crawl (2027-05-06 10:00 EEST): greeting [text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка и Генчо" text="Всички имена (18)" content-desc="Изп
ROT dates-gergyovden-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-gergyovden-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Sun Nov  1 10:00:02 EET 2026 (set as UTC 110108002026.00 for 110110002026.00 Europe/Sofia)
REC an-holiday-enlighteners-crawl (emu): FRAMES: 277 recorded frames (0.00–20.00 s) → 401 frames at 20 fps
MOTION holiday-enlighteners-crawl: motion +0.00 … +4.35 s after the tap (4.35 s, 15 changed frames of 401; largest change 90.8 % of the screen); picks [('25', '+1.05s'), ('mid', '+2.15s'), ('75', '+3.25s'), ('end', '+4.75s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 51 frames
SCENE holiday-enlighteners-crawl: SCENEAT header +8.50 s, scene +8.85 s, delay 0.35 s (expected ≥ 0.9 s); final scene ink 15.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION holiday-enlighteners-crawl-scene: motion +18.95 … +19.65 s after the tap (0.70 s, 15 changed frames of 401; largest change 90.8 % of the screen); in the box 834 197 952 318: changes +2.35 … +19.65 s (33 changed frames, 17.30 s); 5 box segment(s), the picks follow the last: +18.95 … +19.65 s; picks [('25', '+19.10s'), ('mid', '+19.30s'), ('75', '+19.45s'), ('end', '+19.70s'), ('at0.3', '+19.25s'), ('at0.6', '+19.55s'), ('at1.0', '+19.70s')]; sheet 0 frames
SCENE holiday-enlighteners-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-crawl (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
ROT dates-enlighteners-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-enlighteners-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-11-01 08:01 UTC
device date now: Fri Dec 18 22:41:58 UTC 2026
B-holiday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-crawl. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:42 EET
TZ: Sat 2026-12-19 00:42:36 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026 (set as UTC 121708002026.00 for 121710002026.00 Europe/Sofia)
REC an-birthday-birthday-crawl (emu): FRAMES: 278 recorded frames (0.01–19.83 s) → 397 frames at 20 fps
MOTION birthday-birthday-crawl: motion +0.36 … +4.31 s after the tap (3.95 s, 17 changed frames of 397; largest change 92.4 % of the screen); picks [('25', '+1.30s'), ('mid', '+2.31s'), ('75', '+3.31s'), ('end', '+4.71s'), ('at3', '+3.35s'), ('at5', '+5.36s'), ('at7', '+7.36s'), ('at9', '+9.35s'), ('at11', '+11.35s')]; sheet 52 frames
SCENE birthday-birthday-crawl: SCENEAT header +8.40 s, scene +9.30 s, delay 0.90 s (expected ≥ 0.9 s); final scene ink 15.9 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION birthday-birthday-crawl-scene: motion +17.40 … +19.30 s after the tap (1.90 s, 17 changed frames of 397; largest change 92.4 % of the screen); in the box 834 197 952 318: changes +2.91 … +19.30 s (22 changed frames, 16.40 s); 4 box segment(s), the picks follow the last: +17.40 … +19.30 s; picks [('25', '+17.86s'), ('mid', '+18.36s'), ('75', '+18.80s'), ('end', '+19.50s'), ('at0.3', '+17.70s'), ('at0.6', '+18.00s'), ('at1.0', '+18.40s')]; sheet 0 frames
SCENE birthday-birthday-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-crawl (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY crawl: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY crawl: „На този ден“ hidden (expected)
ROT dates-birthday-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-birthday-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 22:44:01 UTC 2026
B-birthday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-crawl. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-crawl (emu): FRAMES: 331 recorded frames (0.00–18.00 s) → 361 frames at 20 fps
MOTION onb-door-crawl: motion +7.75 … +9.40 s after the tap (1.65 s, 13 changed frames of 361; largest change 92.7 % of the screen); in the box 162 192 918 1152: changes +2.70 … +9.40 s (8 changed frames, 6.70 s); 2 box segment(s), the picks follow the last: +7.75 … +9.40 s; picks [('25', '+8.15s'), ('mid', '+8.55s'), ('75', '+8.95s'), ('end', '+9.80s'), ('at0.5', '+8.25s'), ('at1', '+8.75s'), ('at2', '+9.75s')]; sheet 50 frames
ONB-crawl page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
ROT onb1-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 1 от 3" text="Напред" 
ROT onb1-crawl: back (0): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — вина; FATAL(any process)=0 of the app=0 ANR=0
REC an-onb-book-crawl (emu): FRAMES: 192 recorded frames (0.00–9.25 s) → 186 frames at 20 fps
MOTION onb-book-crawl: motion +1.90 … +3.75 s after the tap (1.85 s, 8 changed frames of 186; largest change 17.4 % of the screen); in the box 162 192 918 1152: changes +1.90 … +3.75 s (8 changed frames, 1.85 s); 1 box segment(s), the picks follow the last: +1.90 … +3.75 s; picks [('25', '+2.35s'), ('mid', '+2.80s'), ('75', '+3.25s'), ('end', '+4.15s'), ('at0.6', '+2.50s'), ('at1.2', '+3.10s'), ('at2', '+3.90s')]; sheet 29 frames
ONB-crawl page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-crawl (emu): FRAMES: 181 recorded frames (0.00–9.21 s) → 185 frames at 20 fps
MOTION onb-horo-crawl: motion +2.10 … +4.25 s after the tap (2.15 s, 7 changed frames of 185; largest change 33.7 % of the screen); in the box 162 192 918 1152: changes +2.10 … +4.25 s (7 changed frames, 2.15 s); 1 box segment(s), the picks follow the last: +2.10 … +4.25 s; picks [('25', '+2.60s'), ('mid', '+3.15s'), ('75', '+3.70s'), ('end', '+4.65s'), ('at0.6', '+2.70s'), ('at1.2', '+3.30s'), ('at2', '+4.10s')]; sheet 29 frames
ONB-crawl page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ROT onb3-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 3 от 3" text="Вход с читателски данни" text="Продължи без вход" 
ROT onb3-crawl: back (0): front app; text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телеф; FATAL(any process)=0 of the app=0 ANR=0
ONB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.54)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Последни новини · БИБЛИОТЕКА · · 11 ноември 2026 г. · Четем заедно – мъдростта на  · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта · Добави номера от своята карт
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=17 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=21 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.54)
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 547 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 548 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'СЪБИТИЕ' @ 449 1173 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Събития' @ 166 1774 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Галерия' @ 415 1774 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'За читалището' @ 664 1795 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1774 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 970 2082 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 11 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|
CRAWL home/1 '18–23' @ 409 1589 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1560 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 897 1891 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 2051 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Сградата на читалището в Яворец' @ 860 2051 → app; back arrow yes; tabs hidden; text="m" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 11 targets: Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1572 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 902 1870 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 2080 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 2080 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 2080 → app; back arrow yes; tabs hidden; text="m" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 7 targets: Всички|Книги|Новини|Събития|Достъпност|Електронен каталог на библиотеката|Годишни отчети|
CRAWL home/3 'Книги' @ 379 389 → app; back arrow yes; tabs hidden; text="m" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Новини' @ 612 389 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Достъпност' @ 540 714 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Електронен каталог на библиотеката' @ 540 929 → app; back arrow no; tabs visible; text="Из галерията" text="Всички снимки" content-desc="Снимка 1" text="Фотодокументална изложба" text="9 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Годишни отчети' @ 540 1165 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Пътят на пътя' @ 194 1134 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Огънят на здрача' @ 536 1134 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Дъхът на любовта' @ 878 1134 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 1' @ 230 1777 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1777 → app; back arrow yes; tabs hidden; text="to y" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1777 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 6 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|
CRAWL my/0 'Вход' @ 540 1000 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1126 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Читателска карта' @ 283 1473 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моите книги' @ 797 1473 → app; back arrow yes; tabs hidden; text="Влез, за да видиш книгите си" text="След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване." text="Вход" text="Чит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 283 1857 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Моето членство' @ 797 1857 → app; back arrow yes; tabs hidden; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 8 targets: Вход|Добави читателска карта|Читателска карта|Моите книги|Искам да прочета|Моето членство|Известия|Членска карта|
CRAWL my/1 'Известия' @ 540 1635 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самия телефон — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на прил; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/1 'Членска карта' @ 540 1943 → app; back arrow yes; tabs hidden; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски н; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more/1 'Познай Яворец' @ 540 1264 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Прекъсване от войните" text="Проект „Глобални библиотеки“" text="Общностен и информационен це; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1534 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1686 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1838 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.54 (2001400)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 370 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 150 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 440 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 58 targets opened; left the app: 0; FATAL lines 0
## F2. Catalogue: Cyrillic search, clear, every sort order, filters (1.2.54)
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
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.54)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 16 минути" conten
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
BOOK grouped: text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 18 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всич
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf (1.2.54)
CAP fn/e-01-list: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=44 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
EVENTS list: hints [text="след 2 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=49 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=5 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-04-calendar: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-05-calendar-next: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=82 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Ноември 2026
CAP fn/e-06-leaf: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP fn/e-07-leaf-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
EVENTS: FATAL(any process)=0 of the app=0 ANR=0
## G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums (1.2.54)
CAP fn/g-01-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-02-albums-scrolled: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=14 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP fn/g-03-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-04-photo: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP fn/g-05-photo-swiped: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=6 ellipsized=0 | Хорът на сцена · Затвори · 4 / 9  ·  Хорът на сцена · Сподели · Отвори в сайта · За снимката
VIEWER after 3 swipes: text="4 / 9  ·  Хорът на сцена"
CAP fn/g-06-back-album: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP fn/g-07-back-albums: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
GALLERY: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.54)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Покажи читалището на картата · Карта · Отвори сайта на читалището · Сайт · Адрес · пл. „9-ти септември“ 3, с. Я
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Яворец · Злато и жито · Левски · Зелено и сребро · Шевица
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.54 (2001400) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1732|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1930|FIELD [0888000000] focused=false y=2128|FIELD [test@] focused=true y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1203|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1401|FIELD [0888000000] focused=false y=1599|FIELD [test@] focused=true y=1797|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=442|FIELD [0888000000] focused=false y=640|FIELD [test@] focused=true y=838|FIELD [] focused=false y=1724|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=385|FIELD [0888000000] focused=false y=583|FIELD [test@] focused=true y=781|FIELD [] focused=false y=1559|FIELD [] focused=false y=2337|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=526|FIELD [с. Яворец, ул. Тестова 1] focused=false y=724|FIELD [0888000000] focused=false y=922|FIELD [test@] focused=false y=1120|FIELD [Родител Тестов] focused=true y=2006|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
CAP join2/62-dark-2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
CAP join2/63-dark-3: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | test@ · Имейл (ако имаш) · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация
JOIN dark: FIELD [test@] focused=false y=296|FIELD [Родител Тестов] focused=true y=1174|FIELD [] focused=false y=1952|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## SC. Scanner: manual entry of the ISBN-10 with X (080442957X) (1.2.54)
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
CAP gsearch/01-home-collapsed: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 181, 806, 247)
CAP gsearch/02-expanded-empty: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 181, 806, 247); IME mInputShown=true
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Библиотека] cx=309 (28% of W) bounds=(85, 778, 533, 831)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома във фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома във фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години пр
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=false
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
CAP gsearch/08-results-vazov-noime: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34f_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34f_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 69 screens analysed, 0 dumps failed; totals MISSING=8 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=30
== MISSING: 8 distinct
   View@[0,2114][1080,2127]  [1 screens: tab-news-2]
   View@[42,296][1038,308]  [1 screens: tab-more-2]
   View@[42,361][1038,424]  [1 screens: e-03-list-3]
   View@[42,2097][524,2337]  [1 screens: g-02-albums-scrolled]
   View@[556,2097][1038,2337]  [1 screens: g-02-albums-scrolled]
   View@[84,2297][996,2400]  [1 screens: 51-fields]
   EditText@[84,2337][996,2400]  [1 screens: 53-org]
   View@[84,2306][996,2400]  [1 screens: 61-dark-1]
== SMALL: 16 distinct
   'Всички'  [7 screens: 08-results-vazov-noime, 09-results-dark, 11-collapsed-dark, e-02-list-2, e-03-list-3, tab-home …]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   ''  [2 screens: e-03-list-3, tab-more-2]
   'Библиотека'  [2 screens: e-02-list-2, e-03-list-3]
   'Народен обичай'  [2 screens: e-02-list-2, e-03-list-3]
   'Тест Тестов Тестов'  [2 screens: 52-minor, 53-org]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
   'Събитие'  [1 screens: tab-news-2]
   '2 Блага Димитрова 105 г. от ро'  [1 screens: e-01-list]
   'КОЛЕДНО днес'  [1 screens: e-02-list-2]
   '6 Богоявление · Йордановден'  [1 screens: e-02-list-2]
   '9 Стефан Кралев 100 г. от рожд'  [1 screens: e-03-list-3]
== SAME-LABEL: 2 distinct
   'Всички' x2  [3 screens: b-10-off-shelf, b-20-grouped, b-21-grouped-2]
   '6 снимки' x2  [2 screens: g-01-albums, g-07-back-albums]
contact sheets: 42 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3113 мс, последен 3113 мс | Пълно показване: медиана 3113 мс, последно 3113 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3113 мс, последен 3113 мс" text="Пълно показване: медиана 3113 мс, последно 3113 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4218', '6430', '7185', '10404', '11015', '11505', '11763', '12121', '12521', '12764', '13180', '13452']): 2597 in 183 groups
     640  W/Codec2Client: query -- param skipped: index = #.
     449  W/ColorUtils: expected specified color aspects (#:#:#:#)
     188  W/HWUI: Image decoding logging dropped!
     160  E/MediaCodec: Media Quality Service not found.
     160  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     160  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      31  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      30  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      27  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      27  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@ed#aad#
      23  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      23  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      17  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      17  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      17  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      17  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      17  W/HWUI: Unknown dataspace #
      17  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      12  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
      11  W/BasicSecureTextField: 	at rb#.d(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
      10  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      10  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       9  W/BasicSecureTextField: 	at q#.h(r#-map-id-b#cd#e#cd#a#d#fb#e#b#f#cd#cc#b#c#a#c#ad#:#)
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
contact sheets: 43 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4218', '6430', '7185', '10404', '11015', '11505', '11763', '12121', '12521', '12764', '13180', '13452']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 126
   skipped-frames events=126 max=179 total=5352
== Davey: 356
   davey events=356 max=3408ms median=855ms
== NativeLink: 17
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34o_36x

```
part w34o_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4092 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## O1. The summer scene (8.07.2027): a cold start, screenshots back to back from the first frame
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 08:26 EET
TZ: Sat 2026-12-19 08:26:23 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:03 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
BURST 04-season-summer: 28 screenshots
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Sat Dec 19 06:27:08 UTC 2026
## O2. The onboarding door: pm clear, a cold start, screenshots back to back
BURST 30-onboarding-door: 30 screenshots
O2 page: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, пра
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## O3. The bookworm by „За теб“ (a new process, k−1 swipes, then the last swipe and screenshots)
O3: „За теб“ after 5 swipes
BURST 47-bookworm-home: 18 screenshots
O3 after: HDR 'За теб': text 1511..1581 (h 70 px), next node top 1623 (gap 42 px); content-desc="Снимка 1" text="Фотодокументална изложба" text="30 снимки" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читал
## O4. The reader (devstamp): the name-day posy on 4.01.2027 and the tree slide
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2939 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN o: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 08:33 EET
TZ: Sat 2026-12-19 08:33:35 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
BURST 50-nameday-geranium: 24 screenshots
O4 Моето: text="Честит имен ден, Тихомир!"
timezone → Etc/UTC: prop Etc/UTC; device Mon 2027-01-04 08:00 UTC
device date now: Sat Dec 19 06:34:31 UTC 2026
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
BURST 52-reading-tree: 12 screenshots
O4 tree: after 14 taps no (the last burst kept)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34o_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34o_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 13 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 2050 мс, последен 2050 мс | Пълно показване: медиана 2063 мс, последно 2363 мс | Топъл старт · 4 | Първи кадър: медиана 427 мс, последен 556 мс | Насечени кадри по екрани | home: 0,
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 2050 мс, последен 2050 мс" text="Пълно показване: медиана 2063 мс, последно 2363 мс" text="Топъл старт · 4" text="Първи кадър: медиана
APP W/E lines (pids ['4246', '5653', '6100', '6520', '6725', '7405', '7899', '8219', '8823', '9605', '10105']): 1190 in 131 groups
     300  W/Codec2Client: query -- param skipped: index = #.
     211  W/ColorUtils: expected specified color aspects (#:#:#:#)
      98  W/HWUI: Image decoding logging dropped!
      75  E/MediaCodec: Media Quality Service not found.
      75  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      48  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      30  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      27  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      17  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
       8  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       8  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       8  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/AMessage: failed to deliver message as target handler # is gone.
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       5  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       5  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       3  W/g.chyavorec.app: Missing inline cache for java.lang.Object n#.t(java.lang.Object)
       3  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       3  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
contact sheets: 14 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4246', '5653', '6100', '6520', '6725', '7405', '7899']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=82 total=354
== Davey: 24
   davey events=24 max=1021ms median=789ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34p_36x

```
part w34p_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5160 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN p: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## P1. „Моята читателска година“ opened and left to run: screenshots back to back for the whole story
BURST 52-reading-tree: 150 screenshots
P1 end: content-desc=" content-desc=" 
## P2. A renewal (devDebug demo only, confirmed at once by the test patch): screenshots back to back after the tap
BURST 54-renew-clock: 16 screenshots
P2: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: преди 2 минути" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.20
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34p_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34p_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 17 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1786 мс, последен 1786 мс | Пълно показване: медиана 1786 мс, последно 1786 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1786 мс, последен 1786 мс" text="Пълно показване: медиана 1786 мс, последно 1786 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4405', '5869', '7750']): 451 in 119 groups
      68  W/Codec2Client: query -- param skipped: index = #.
      47  W/ColorUtils: expected specified color aspects (#:#:#:#)
      24  W/HWUI: Image decoding logging dropped!
      17  E/MediaCodec: Media Quality Service not found.
      17  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      12  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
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
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Unknown dataspace #
contact sheets: 18 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7750']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=39 total=39
== Davey: 6
   davey events=6 max=1160ms median=874ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34r_26

```
part w34r_26; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.54 dd9c0a6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1762 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## R-nostreak-rot. A reader with no book returned in the last 21 days (flag before the first sign-in): no streak line, no flame
FLAG demo-nostreak on: files/ datastore demo-nostreak 
LOGIN ns-rot: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
STREAK-rot no-streak reader: streak line none (expected); reading card ?
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## R0-rot. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
LOGIN r-rot: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## M-rot. „Моето“ › „Читалището“ › „Членска карта“: the tile and the member sign-in screen
MEMBER-rot tile: section „Читалището“ ?; description [text="Вход с членски номер и ПИН"]
ROT member-tile-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT member-tile-rot: back (0): front app; text="Книги, които искаш да вземеш" text="Статус и валидност" text="Прочетени книги" text="Историята на четенето и подоб; FATAL(any process)=0 of the app=0 ANR=0
MEMBER-rot sign-in screen: heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят 
ROT member-signin-rot: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT member-signin-rot: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
MEMBER-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-nameday-rot. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:27 EET
TZ: Sat 2026-12-19 00:27:29 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-rot (emu): FRAMES: 191 recorded frames (0.00–9.15 s) → 184 frames at 20 fps
MOTION nameday-rot: motion +1.35 … +4.60 s after the tap (3.25 s, 14 changed frames of 184; largest change 57.4 % of the screen); picks [('25', '+2.15s'), ('mid', '+2.95s'), ('75', '+3.75s'), ('end', '+5.00s'), ('at0.8', '+2.15s'), ('at1.4', '+2.75s'), ('at2.0', '+3.35s')]; sheet 32 frames
NAMEDAY-rot 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-rot posy box [58 723 258 921]
REC an-nameday-again-rot (emu): FRAMES: 167 recorded frames (0.00–7.38 s) → 148 frames at 20 fps
MOTION nameday-again-rot: motion +2.65 … +2.90 s after the tap (0.25 s, 3 changed frames of 148; largest change 58.1 % of the screen); in the box 58 723 258 921: changes +2.65 … +2.90 s (2 changed frames, 0.25 s); 1 box segment(s), the picks follow the last: +2.65 … +2.90 s; picks [('25', '+2.70s'), ('mid', '+2.75s'), ('75', '+2.80s'), ('end', '+3.30s')]; sheet 27 frames
REC an-nameday-restart-rot (emu): FRAMES: 138 recorded frames (0.00–7.19 s) → 145 frames at 20 fps
MOTION nameday-restart-rot: motion +2.80 … +3.35 s after the tap (0.55 s, 10 changed frames of 145; largest change 60.9 % of the screen); in the box 58 723 258 921: changes +2.80 … +3.35 s (2 changed frames, 0.55 s); 1 box segment(s), the picks follow the last: +2.80 … +3.35 s; picks [('25', '+2.90s'), ('mid', '+3.05s'), ('75', '+3.20s'), ('end', '+3.75s')]; sheet 32 frames
NAMEDAY-rot celebrations store: nameday:2027-01-04 
ROT nameday-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT nameday-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001"; FATAL(any process)=0 of the app=0 ANR=0
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-rot 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:30:03 UTC 2026
NAMEDAY-rot today (18.12.2026): greeting none (expected)
NAMEDAY-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-rot. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-rot: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-rot (emu): FRAMES: 191 recorded frames (0.00–8.07 s) → 162 frames at 20 fps
MOTION kandilo-rot: motion +1.70 … +2.45 s after the tap (0.75 s, 6 changed frames of 162; largest change 13.6 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.05s'), ('75', '+2.25s'), ('end', '+2.85s'), ('at0.8', '+2.50s'), ('at1.4', '+3.10s'), ('at2.0', '+3.70s'), ('at2.8', '+4.50s')]; sheet 26 frames
ROT streak-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT streak-rot: back (0): front app; text="ЧИТАЛИЩЕТО" text="Членска карта" text="Вход с членски номер и ПИН" text="МОЕТО ЧЕТЕНЕ" ; FATAL(any process)=0 of the app=0 ANR=0
STREAK-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-rot. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-rot: the tree slide after 6 taps: tree; [content-desc="Читателското ти дръвче през 2026 г.: 30 листа — по едно за всяка прочетена книга.]
REC an-tree-rot (emu): FRAMES: 141 recorded frames (0.00–9.23 s) → 186 frames at 20 fps
MOTION tree-rot: motion -0.05 … +0.35 s after the tap (0.40 s, 3 changed frames of 186; largest change 0.8 % of the screen); picks [('25', '+0.05s'), ('mid', '+0.15s'), ('75', '+0.25s'), ('end', '+0.75s'), ('at0.8', '+0.75s'), ('at1.5', '+1.45s'), ('at2.5', '+2.45s'), ('at3.5', '+3.45s')]; sheet 34 frames
TREE-rot after: on the screen no; 
ROT tree-rot: turned (0 → 1): front app; content-desc="Благодарим ти, че четеш с нас! Библиотеката на читалището те очаква и през 2027 г. Твоята шевица: лента, избродирана от 30 книги през го
ROT tree-rot: back (0): front app; content-desc="Благодарим ти, че четеш с нас! Библиотеката на читалището те очаква и през 2027 г. Твоята шевица: лента, и; FATAL(any process)=0 of the app=0 ANR=0
## R-hold-rot. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-rot (emu): FRAMES: 212 recorded frames (0.00–9.38 s) → 188 frames at 20 fps
MOTION hold-rot: motion +1.75 … +3.35 s after the tap (1.60 s, 10 changed frames of 188; largest change 18.6 % of the screen); picks [('25', '+2.15s'), ('mid', '+2.55s'), ('75', '+2.95s'), ('end', '+3.75s'), ('at0.4', '+2.15s'), ('at0.8', '+2.55s'), ('at1.2', '+2.95s'), ('at1.8', '+3.55s')]; sheet 32 frames
HOLD-rot: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
ROT hold-rot: turned (0 → 1): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" 
ROT hold-rot: back (0): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-hold-again-rot (emu): FRAMES: 185 recorded frames (0.00–8.24 s) → 166 frames at 20 fps
MOTION hold-again-rot: motion +1.60 … +3.15 s after the tap (1.55 s, 9 changed frames of 166; largest change 23.5 % of the screen); picks [('25', '+1.95s'), ('mid', '+2.35s'), ('75', '+2.75s'), ('end', '+3.55s')]; sheet 29 frames
HOLD-rot reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-rot. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-rot (emu): FRAMES: 229 recorded frames (0.00–10.41 s) → 209 frames at 20 fps
MOTION renew-rot: motion +1.80 … +4.30 s after the tap (2.50 s, 11 changed frames of 209; largest change 16.8 % of the screen); picks [('25', '+2.40s'), ('mid', '+3.05s'), ('75', '+3.65s'), ('end', '+4.70s'), ('at0.4', '+2.20s'), ('at0.8', '+2.60s'), ('at1.2', '+3.00s'), ('at1.8', '+3.60s')]; sheet 27 frames
RENEW-rot: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" tex
ROT renew-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="
ROT renew-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просроч; FATAL(any process)=0 of the app=0 ANR=0
RENEW-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-rot. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-rot: „Подобни книги“ after 12 swipes; HDR 'Подобни книги': text 1763..1833 (h 70 px), next node top 1875 (gap 42 px)
REC an-worm-history-rot (emu): FRAMES: 176 recorded frames (0.00–8.16 s) → 164 frames at 20 fps
MOTION worm-history-rot: motion +1.75 … +3.85 s after the tap (2.10 s, 11 changed frames of 164; largest change 29.6 % of the screen); picks [('25', '+2.25s'), ('mid', '+2.80s'), ('75', '+3.30s'), ('end', '+4.25s'), ('at0.8', '+2.55s'), ('at1.2', '+2.95s'), ('at1.8', '+3.55s'), ('at2.5', '+4.25s')]; sheet 30 frames
ROT hworm-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Хайдушки копнежи" text="Яворов, Пейо" text="взета 12.04.2026 · върната 02.05.2026" text="Но
ROT hworm-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Хайдушки копнежи" text="Яворов, Пейо" text="взета 12.04.2026 ; FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34r_26 (API 26, 1.2.54-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34r_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 11 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 1052 мс, последен 1052 мс | Пълно показване: медиана 1052 мс, последно 1052 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 1052 мс, последен 1052 мс" text="Пълно показване: медиана 1052 мс, последно 1052 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['5413', '6352', '7640', '8377', '9722', '10020', '10315', '10570', '13364']): 670 in 111 groups
      33  E/ResourceType: Style contains key with bad entry: #
      18  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      18  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      16  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      14  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      12  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      12  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  E/eglCodecCommon: glUtilsParamSize: unknow param #
      12  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
      10  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       6  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       6  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
contact sheets: 12 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['13364']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=38 total=38
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34r_36x

```
part w34r_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.54 dd9c0a6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6187 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## R-nostreak-light. A reader with no book returned in the last 21 days (flag before the first sign-in): no streak line, no flame
FLAG demo-nostreak on: files/ datastore demo-nostreak profileInstalled 
LOGIN ns-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
STREAK-light no-streak reader: streak line none (expected); reading card ?
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## R0-light. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
LOGIN r-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## M-light. „Моето“ › „Читалището“ › „Членска карта“: the tile and the member sign-in screen
MEMBER-light tile: section „Читалището“ ?; description [text="Вход с членски номер и ПИН"]
OWNER phone-light/60-member-tile (screencap)
MEMBER-light sign-in screen: heading SHOWN; fields 2; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски номер" text="ПИН (6 цифри)" content-desc="Покажи ПИН-а" text="Вход" text="ПИН-ът не се пази на телефона. Картата и вносът се пазят 
OWNER phone-light/61-member-signin (screencap)
MEMBER-light: FATAL(any process)=0 of the app=0 ANR=0
## R-nameday-light. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:29 EET
TZ: Sat 2026-12-19 00:29:25 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-light (emu): FRAMES: 139 recorded frames (0.00–8.97 s) → 180 frames at 20 fps
MOTION nameday-light: motion +0.05 … +5.60 s after the tap (5.55 s, 13 changed frames of 180; largest change 55.6 % of the screen); picks [('25', '+1.40s'), ('mid', '+2.80s'), ('75', '+4.20s'), ('end', '+6.00s'), ('at0.8', '+0.85s'), ('at1.4', '+1.45s'), ('at2.0', '+2.05s')]; sheet 30 frames
OWNER phone-light/50-nameday-geranium.jpg ← nameday-light-at1.4
NAMEDAY-light 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-light posy box [58 723 258 921]
REC an-nameday-again-light (emu): FRAMES: 96 recorded frames (0.00–6.85 s) → 138 frames at 20 fps
MOTION nameday-again-light: motion +5.90 … +5.90 s after the tap (0.00 s, 7 changed frames of 138; largest change 52.3 % of the screen); in the box 58 723 258 921: changes +5.90 … +5.90 s (1 changed frames, 0.00 s); 1 box segment(s), the picks follow the last: +5.90 … +5.90 s; picks [('25', '+5.90s'), ('mid', '+5.90s'), ('75', '+5.90s'), ('end', '+6.30s')]; sheet 22 frames
REC an-nameday-restart-light (emu): FRAMES: 109 recorded frames (0.00–7.43 s) → 149 frames at 20 fps
MOTION nameday-restart-light: motion +4.80 … +4.80 s after the tap (0.00 s, 10 changed frames of 149; largest change 59.5 % of the screen); in the box 58 723 258 921: changes +3.15 … +4.80 s (2 changed frames, 1.65 s); 2 box segment(s), the picks follow the last: +4.80 … +4.80 s; picks [('25', '+4.80s'), ('mid', '+4.80s'), ('75', '+4.80s'), ('end', '+5.20s')]; sheet 22 frames
NAMEDAY-light celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-light 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:32:42 UTC 2026
NAMEDAY-light today (18.12.2026): greeting none (expected)
NAMEDAY-light: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-light. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-light: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-light (emu): FRAMES: 179 recorded frames (0.00–8.08 s) → 162 frames at 20 fps
MOTION kandilo-light: motion +1.45 … +2.55 s after the tap (1.10 s, 5 changed frames of 162; largest change 13.6 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.25s'), ('end', '+2.95s'), ('at0.8', '+2.25s'), ('at1.4', '+2.85s'), ('at2.0', '+3.45s'), ('at2.8', '+4.25s')]; sheet 32 frames
OWNER phone-light/51-streak-kandilo.jpg ← kandilo-light-at2.0
STREAK-light: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-light. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-light: the tree slide after 4 taps: tree; [content-desc="Читателското ти дръвче през 2026 г.: 30 листа — по едно за всяка прочетена книга.]
REC an-tree-light (emu): FRAMES: 85 recorded frames (0.00–8.96 s) → 180 frames at 20 fps
MOTION tree-light: motion -0.10 … +0.55 s after the tap (0.65 s, 3 changed frames of 180; largest change 1.4 % of the screen); picks [('25', '+0.05s'), ('mid', '+0.20s'), ('75', '+0.35s'), ('end', '+0.95s'), ('at0.8', '+0.70s'), ('at1.5', '+1.40s'), ('at2.5', '+2.40s'), ('at3.5', '+3.40s')]; sheet 27 frames
OWNER phone-light/52-reading-tree.jpg ← tree-light-at3.5
TREE-light after: on the screen no; 
## R-hold-light. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-light (emu): FRAMES: 164 recorded frames (0.00–9.33 s) → 187 frames at 20 fps
MOTION hold-light: motion +2.20 … +7.25 s after the tap (5.05 s, 12 changed frames of 187; largest change 18.4 % of the screen); picks [('25', '+3.45s'), ('mid', '+4.70s'), ('75', '+5.95s'), ('end', '+7.65s'), ('at0.4', '+2.60s'), ('at0.8', '+3.00s'), ('at1.2', '+3.40s'), ('at1.8', '+4.00s')]; sheet 31 frames
OWNER phone-light/53-hold-ribbon.jpg ← hold-light-at0.8
HOLD-light: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-light (emu): FRAMES: 157 recorded frames (0.00–8.28 s) → 166 frames at 20 fps
MOTION hold-again-light: motion +1.55 … +4.65 s after the tap (3.10 s, 7 changed frames of 166; largest change 25.6 % of the screen); picks [('25', '+2.30s'), ('mid', '+3.10s'), ('75', '+3.85s'), ('end', '+5.05s')]; sheet 29 frames
HOLD-light reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-light: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-light. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-light (emu): FRAMES: 189 recorded frames (0.00–10.35 s) → 208 frames at 20 fps
MOTION renew-light: motion +1.55 … +7.25 s after the tap (5.70 s, 10 changed frames of 208; largest change 16.6 % of the screen); picks [('25', '+2.95s'), ('mid', '+4.40s'), ('75', '+5.80s'), ('end', '+7.65s'), ('at0.4', '+1.95s'), ('at0.8', '+2.35s'), ('at1.2', '+2.75s'), ('at1.8', '+3.35s')]; sheet 34 frames
OWNER phone-light/54-renew-clock.jpg ← renew-light-at1.2
RENEW-light: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" tex
RENEW-light: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-light. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-light: „Подобни книги“ after 15 swipes; HDR 'Подобни книги': text 1833..1903 (h 70 px), next node top 1945 (gap 42 px)
REC an-worm-history-light (emu): FRAMES: 169 recorded frames (0.00–8.27 s) → 166 frames at 20 fps
MOTION worm-history-light: motion +0.20 … +2.30 s after the tap (2.10 s, 5 changed frames of 166; largest change 18.7 % of the screen); picks [('25', '+0.70s'), ('mid', '+1.25s'), ('75', '+1.75s'), ('end', '+2.70s'), ('at0.8', '+1.00s'), ('at1.2', '+1.40s'), ('at1.8', '+2.00s'), ('at2.5', '+2.70s')]; sheet 28 frames
## R0-dark. Again from a cleared app, dark
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
LOGIN r-dark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-dark. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:44 EET
TZ: Sat 2026-12-19 00:44:30 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-dark (emu): FRAMES: 151 recorded frames (0.00–9.38 s) → 188 frames at 20 fps
MOTION nameday-dark: motion +1.70 … +6.40 s after the tap (4.70 s, 9 changed frames of 188; largest change 43.3 % of the screen); picks [('25', '+2.85s'), ('mid', '+4.05s'), ('75', '+5.20s'), ('end', '+6.80s'), ('at0.8', '+2.50s'), ('at1.4', '+3.10s'), ('at2.0', '+3.70s')]; sheet 30 frames
NAMEDAY-dark 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-dark posy box [58 723 258 921]
REC an-nameday-again-dark (emu): FRAMES: 80 recorded frames (0.00–6.96 s) → 140 frames at 20 fps
MOTION nameday-again-dark: motion +4.30 … +5.00 s after the tap (0.70 s, 7 changed frames of 140; largest change 38.5 % of the screen); in the box 58 723 258 921: changes +4.30 … +5.00 s (2 changed frames, 0.70 s); 1 box segment(s), the picks follow the last: +4.30 … +5.00 s; picks [('25', '+4.45s'), ('mid', '+4.65s'), ('75', '+4.80s'), ('end', '+5.40s')]; sheet 22 frames
REC an-nameday-restart-dark (emu): FRAMES: 93 recorded frames (0.00–6.96 s) → 140 frames at 20 fps
MOTION nameday-restart-dark: motion +5.00 … +5.75 s after the tap (0.75 s, 11 changed frames of 140; largest change 46.5 % of the screen); in the box 58 723 258 921: changes +5.00 … +5.75 s (2 changed frames, 0.75 s); 1 box segment(s), the picks follow the last: +5.00 … +5.75 s; picks [('25', '+5.15s'), ('mid', '+5.35s'), ('75', '+5.55s'), ('end', '+6.15s')]; sheet 24 frames
NAMEDAY-dark celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-dark 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:47:39 UTC 2026
NAMEDAY-dark today (18.12.2026): greeting none (expected)
NAMEDAY-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-dark. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-dark: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-dark (emu): FRAMES: 181 recorded frames (0.00–8.19 s) → 165 frames at 20 fps
MOTION kandilo-dark: motion +1.60 … +2.75 s after the tap (1.15 s, 5 changed frames of 165; largest change 22.3 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.15s'), ('75', '+2.45s'), ('end', '+3.15s'), ('at0.8', '+2.40s'), ('at1.4', '+3.00s'), ('at2.0', '+3.60s'), ('at2.8', '+4.40s')]; sheet 30 frames
STREAK-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-dark. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-dark: the tree slide after 5 taps: tree; [content-desc="Читателското ти дръвче през 2026 г.: 30 листа — по едно за всяка прочетена книга.]
REC an-tree-dark (emu): FRAMES: 90 recorded frames (0.00–9.46 s) → 190 frames at 20 fps
MOTION tree-dark: motion +0.10 … +0.45 s after the tap (0.35 s, 2 changed frames of 190; largest change 0.1 % of the screen); picks [('25', '+0.15s'), ('mid', '+0.25s'), ('75', '+0.35s'), ('end', '+0.85s'), ('at0.8', '+0.90s'), ('at1.5', '+1.60s'), ('at2.5', '+2.60s'), ('at3.5', '+3.60s')]; sheet 32 frames
TREE-dark after: on the screen no; 
## R-hold-dark. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-dark (emu): FRAMES: 161 recorded frames (0.00–9.37 s) → 188 frames at 20 fps
MOTION hold-dark: motion +2.10 … +7.15 s after the tap (5.05 s, 10 changed frames of 188; largest change 18.7 % of the screen); picks [('25', '+3.35s'), ('mid', '+4.60s'), ('75', '+5.85s'), ('end', '+7.55s'), ('at0.4', '+2.50s'), ('at0.8', '+2.90s'), ('at1.2', '+3.30s'), ('at1.8', '+3.90s')]; sheet 31 frames
HOLD-dark: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-dark (emu): FRAMES: 157 recorded frames (0.00–8.32 s) → 167 frames at 20 fps
MOTION hold-again-dark: motion +1.60 … +3.50 s after the tap (1.90 s, 6 changed frames of 167; largest change 22.0 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.55s'), ('75', '+3.00s'), ('end', '+3.90s')]; sheet 26 frames
HOLD-dark reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-dark. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-dark (emu): FRAMES: 171 recorded frames (0.00–10.36 s) → 208 frames at 20 fps
MOTION renew-dark: motion +1.65 … +8.00 s after the tap (6.35 s, 10 changed frames of 208; largest change 17.1 % of the screen); picks [('25', '+3.20s'), ('mid', '+4.80s'), ('75', '+6.40s'), ('end', '+8.40s'), ('at0.4', '+2.05s'), ('at0.8', '+2.45s'), ('at1.2', '+2.85s'), ('at1.8', '+3.45s')]; sheet 33 frames
RENEW-dark: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" tex
RENEW-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-dark. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-dark: „Подобни книги“ after 16 swipes; HDR 'Подобни книги': text 1921..1991 (h 70 px), next node top 2033 (gap 42 px)
REC an-worm-history-dark (emu): FRAMES: 133 recorded frames (0.00–7.94 s) → 160 frames at 20 fps
MOTION worm-history-dark: motion +1.60 … +4.70 s after the tap (3.10 s, 7 changed frames of 160; largest change 17.8 % of the screen); picks [('25', '+2.35s'), ('mid', '+3.15s'), ('75', '+3.90s'), ('end', '+5.10s'), ('at0.8', '+2.40s'), ('at1.2', '+2.80s'), ('at1.8', '+3.40s'), ('at2.5', '+4.10s')]; sheet 26 frames
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34r_36x (API 36, 1.2.54-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34r_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 20 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1775 мс, последен 1775 мс | Пълно показване: медиана 1775 мс, последно 1775 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1775 мс, последен 1775 мс" text="Пълно показване: медиана 1775 мс, последно 1775 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4178', '5755', '6956', '7443', '8699', '9187', '9505', '9821', '12034', '12554', '13267', '13554', '13814', '14115', '16361']): 2324 in 170 groups
     431  W/Codec2Client: query -- param skipped: index = #.
     298  W/ColorUtils: expected specified color aspects (#:#:#:#)
     138  W/HWUI: Image decoding logging dropped!
     108  E/MediaCodec: Media Quality Service not found.
     108  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     103  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      50  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      27  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      24  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      24  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      21  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      21  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      21  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      21  W/HWUI: Unknown dataspace #
      21  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      20  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      20  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      20  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      20  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      13  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 21 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['16361']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 6
   skipped-frames events=6 max=44 total=212
== Davey: 10
   davey events=10 max=1591ms median=1021ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34rm_36x

```
part w34rm_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.54 dd9c0a6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5002 ms
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## R-nostreak-reduced. A reader with no book returned in the last 21 days (flag before the first sign-in): no streak line, no flame
FLAG demo-nostreak on: files/ datastore demo-nostreak profileInstalled 
LOGIN ns-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
STREAK-reduced no-streak reader: streak line none (expected); reading card ?
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## R0-reduced. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
LOGIN r-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-reduced. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:27 EET
TZ: Sat 2026-12-19 00:27:24 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-reduced (emu): FRAMES: 205 recorded frames (0.00–9.30 s) → 187 frames at 20 fps
MOTION nameday-reduced reduced: motion +1.60 … +3.00 s after the tap (1.40 s, 4 changed frames of 187; largest change 56.7 % of the screen) → changes for 1.40 s (see the sheet); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+3.40s'), ('at0.8', '+2.40s'), ('at1.4', '+3.00s'), ('at2.0', '+3.60s')]; sheet 30 frames
NAMEDAY-reduced 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-reduced posy box [58 788 258 986]
REC an-nameday-again-reduced (emu): FRAMES: 153 recorded frames (0.00–7.28 s) → 146 frames at 20 fps
MOTION nameday-again-reduced reduced: motion +2.20 … +2.70 s after the tap (0.50 s, 3 changed frames of 146; largest change 60.1 % of the screen); in the box 58 788 258 986: changes +2.20 … +2.70 s (2 changed frames, 0.50 s); 1 box segment(s), the picks follow the last: +2.20 … +2.70 s → changes for 0.50 s (see the sheet); picks [('first', '+2.20s'), ('plus0.2s', '+2.40s'), ('end', '+3.10s')]; sheet 31 frames
REC an-nameday-restart-reduced (emu): FRAMES: 157 recorded frames (0.00–7.32 s) → 147 frames at 20 fps
MOTION nameday-restart-reduced reduced: motion +2.30 … +3.20 s after the tap (0.90 s, 4 changed frames of 147; largest change 60.2 % of the screen); in the box 58 788 258 986: changes +2.30 … +3.20 s (2 changed frames, 0.90 s); 1 box segment(s), the picks follow the last: +2.30 … +3.20 s → changes for 0.90 s (see the sheet); picks [('first', '+2.30s'), ('plus0.2s', '+2.50s'), ('end', '+3.60s')]; sheet 25 frames
NAMEDAY-reduced celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-reduced 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:29:53 UTC 2026
NAMEDAY-reduced today (18.12.2026): greeting none (expected)
NAMEDAY-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-reduced. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-reduced: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-reduced (emu): FRAMES: 183 recorded frames (0.00–8.17 s) → 164 frames at 20 fps
MOTION kandilo-reduced reduced: motion +1.45 … +2.45 s after the tap (1.00 s, 4 changed frames of 164; largest change 12.2 % of the screen) → changes for 1.00 s (see the sheet); picks [('first', '+1.45s'), ('plus0.2s', '+1.65s'), ('end', '+2.85s'), ('at0.8', '+2.25s'), ('at1.4', '+2.85s'), ('at2.0', '+3.45s'), ('at2.8', '+4.25s')]; sheet 31 frames
STREAK-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-reduced. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-reduced: the tree slide after 6 taps: tree; [content-desc="Читателското ти дръвче през 2026 г.: 30 листа — по едно за всяка прочетена книга.]
REC an-tree-reduced (emu): FRAMES: 210 recorded frames (0.00–9.20 s) → 185 frames at 20 fps
MOTION tree-reduced reduced: motion +1.55 … +1.80 s after the tap (0.25 s, 2 changed frames of 185; largest change 21.5 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+1.55s'), ('plus0.2s', '+1.75s'), ('end', '+2.20s'), ('at0.8', '+2.35s'), ('at1.5', '+3.05s'), ('at2.5', '+4.05s'), ('at3.5', '+5.05s')]; sheet 31 frames
TREE-reduced after: on the screen yes 540 1222; content-desc="Читателското ти дръвче през 2026 г.: 30 листа — по едно за всяка прочетена книга.
## R-hold-reduced. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-reduced (emu): FRAMES: 204 recorded frames (0.00–9.26 s) → 186 frames at 20 fps
MOTION hold-reduced reduced: motion +1.50 … +2.40 s after the tap (0.90 s, 4 changed frames of 186; largest change 18.5 % of the screen) → changes for 0.90 s (see the sheet); picks [('first', '+1.50s'), ('plus0.2s', '+1.70s'), ('end', '+2.80s'), ('at0.4', '+1.90s'), ('at0.8', '+2.30s'), ('at1.2', '+2.70s'), ('at1.8', '+3.30s')]; sheet 30 frames
HOLD-reduced: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-reduced (emu): FRAMES: 175 recorded frames (0.00–8.26 s) → 166 frames at 20 fps
MOTION hold-again-reduced reduced: motion +1.50 … +3.05 s after the tap (1.55 s, 5 changed frames of 166; largest change 23.3 % of the screen) → changes for 1.55 s (see the sheet); picks [('first', '+1.50s'), ('plus0.2s', '+1.70s'), ('end', '+3.45s')]; sheet 28 frames
HOLD-reduced reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-reduced. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-reduced (emu): FRAMES: 224 recorded frames (0.00–10.30 s) → 207 frames at 20 fps
MOTION renew-reduced reduced: motion +1.75 … +2.40 s after the tap (0.65 s, 3 changed frames of 207; largest change 17.1 % of the screen) → changes for 0.65 s (see the sheet); picks [('first', '+1.75s'), ('plus0.2s', '+1.95s'), ('end', '+2.80s'), ('at0.4', '+2.15s'), ('at0.8', '+2.55s'), ('at1.2', '+2.95s'), ('at1.8', '+3.55s')]; sheet 32 frames
RENEW-reduced: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" tex
RENEW-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-reduced. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-reduced: „Подобни книги“ after 14 swipes; HDR 'Подобни книги': text 1720..1790 (h 70 px), next node top 1832 (gap 42 px)
REC an-worm-history-reduced (emu): FRAMES: 184 recorded frames (0.00–8.29 s) → 167 frames at 20 fps
MOTION worm-history-reduced reduced: motion +1.55 … +2.60 s after the tap (1.05 s, 5 changed frames of 167; largest change 25.8 % of the screen) → changes for 1.05 s (see the sheet); picks [('first', '+1.55s'), ('plus0.2s', '+1.75s'), ('end', '+3.00s'), ('at0.8', '+2.35s'), ('at1.2', '+2.75s'), ('at1.8', '+3.35s'), ('at2.5', '+4.05s')]; sheet 32 frames
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34rm_36x (API 36, 1.2.54-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34rm_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 10 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2078 мс, последен 2078 мс | Пълно показване: медиана 2078 мс, последно 2078 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2078 мс, последен 2078 мс" text="Пълно показване: медиана 2078 мс, последно 2078 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4405', '5861', '7029', '7497', '8391', '8920', '9179', '9555', '11746']): 1192 in 146 groups
     208  W/Codec2Client: query -- param skipped: index = #.
     149  W/ColorUtils: expected specified color aspects (#:#:#:#)
      69  W/HWUI: Image decoding logging dropped!
      52  E/MediaCodec: Media Quality Service not found.
      52  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      47  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      26  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      15  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      12  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      12  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      12  W/HWUI: Unknown dataspace #
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      11  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      11  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      10  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      10  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       9  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.ScaffoldLayout_FMILGgc$lambda$#$#(Scaffold.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.MeasurePassDelegate.measure-BRTryo#(MeasurePassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.$r#$lambda$A#Ql#frQ#rgxvKFg-ckjH#Pbi#A(Unknown Source:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState$createMeasurePolicy$#.measure-#p#s#s(SubcomposeL
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.BoxMeasurePolicy.measure-#p#s#s(Box.kt:#)
contact sheets: 11 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11746']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=58 total=94
== Davey: 9
   davey events=9 max=1859ms median=837ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34rn_36x

```
part w34rn_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.54 dd9c0a6 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5054 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## R0-night. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
LOGIN r-night: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-night. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:24 EET
TZ: Sat 2026-12-19 00:24:16 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-night (emu): FRAMES: 179 recorded frames (0.00–9.36 s) → 188 frames at 20 fps
MOTION nameday-night: motion +1.55 … +5.45 s after the tap (3.90 s, 7 changed frames of 188; largest change 50.8 % of the screen); picks [('25', '+2.50s'), ('mid', '+3.50s'), ('75', '+4.45s'), ('end', '+5.85s'), ('at0.8', '+2.35s'), ('at1.4', '+2.95s'), ('at2.0', '+3.55s')]; sheet 31 frames
OWNER phone-night/50-nameday-geranium.jpg ← nameday-night-at1.4
NAMEDAY-night 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-night posy box [58 788 258 986]
REC an-nameday-again-night (emu): FRAMES: 93 recorded frames (0.00–6.96 s) → 140 frames at 20 fps
MOTION nameday-again-night: motion +5.65 … +6.65 s after the tap (1.00 s, 9 changed frames of 140; largest change 47.7 % of the screen); in the box 58 788 258 986: changes +5.65 … +6.65 s (2 changed frames, 1.00 s); 1 box segment(s), the picks follow the last: +5.65 … +6.65 s; picks [('25', '+5.90s'), ('mid', '+6.15s'), ('75', '+6.40s'), ('end', '+6.65s')]; sheet 26 frames
REC an-nameday-restart-night (emu): FRAMES: 143 recorded frames (0.00–7.33 s) → 147 frames at 20 fps
MOTION nameday-restart-night: motion +3.30 … +4.50 s after the tap (1.20 s, 6 changed frames of 147; largest change 53.2 % of the screen); in the box 58 788 258 986: changes +3.30 … +4.50 s (2 changed frames, 1.20 s); 1 box segment(s), the picks follow the last: +3.30 … +4.50 s; picks [('25', '+3.60s'), ('mid', '+3.90s'), ('75', '+4.20s'), ('end', '+4.90s')]; sheet 27 frames
NAMEDAY-night celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-night 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:27:24 UTC 2026
NAMEDAY-night today (18.12.2026): greeting none (expected)
NAMEDAY-night: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-night. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-night: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-night (emu): FRAMES: 191 recorded frames (0.00–8.44 s) → 170 frames at 20 fps
MOTION kandilo-night: motion +1.45 … +2.55 s after the tap (1.10 s, 5 changed frames of 170; largest change 11.8 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.25s'), ('end', '+2.95s'), ('at0.8', '+2.25s'), ('at1.4', '+2.85s'), ('at2.0', '+3.45s'), ('at2.8', '+4.25s')]; sheet 32 frames
OWNER phone-night/51-streak-kandilo.jpg ← kandilo-night-at2.0
STREAK-night: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-night. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-night: the tree slide after 4 taps: tree; [content-desc="Читателското ти дръвче през 2026 г.: 30 листа — по едно за всяка прочетена книга.]
REC an-tree-night (emu): FRAMES: 98 recorded frames (0.00–8.90 s) → 179 frames at 20 fps
MOTION tree-night: motion -0.05 … +0.20 s after the tap (0.25 s, 2 changed frames of 179; largest change 0.8 % of the screen); picks [('25', '+0.00s'), ('mid', '+0.05s'), ('75', '+0.10s'), ('end', '+0.60s'), ('at0.8', '+0.75s'), ('at1.5', '+1.45s'), ('at2.5', '+2.45s'), ('at3.5', '+3.45s')]; sheet 30 frames
TREE-night after: on the screen no; 
## R-hold-night. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-night (emu): FRAMES: 185 recorded frames (0.00–9.27 s) → 186 frames at 20 fps
MOTION hold-night: motion +1.55 … +3.55 s after the tap (2.00 s, 8 changed frames of 186; largest change 17.6 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.55s'), ('75', '+3.05s'), ('end', '+3.95s'), ('at0.4', '+1.95s'), ('at0.8', '+2.35s'), ('at1.2', '+2.75s'), ('at1.8', '+3.35s')]; sheet 31 frames
HOLD-night: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-night (emu): FRAMES: 164 recorded frames (0.00–8.27 s) → 166 frames at 20 fps
MOTION hold-again-night: motion +1.55 … +4.60 s after the tap (3.05 s, 9 changed frames of 166; largest change 22.3 % of the screen); picks [('25', '+2.30s'), ('mid', '+3.05s'), ('75', '+3.80s'), ('end', '+5.00s')]; sheet 29 frames
HOLD-night reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-night: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-night. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-night (emu): FRAMES: 203 recorded frames (0.00–10.32 s) → 207 frames at 20 fps
MOTION renew-night: motion +1.55 … +7.25 s after the tap (5.70 s, 10 changed frames of 207; largest change 15.5 % of the screen); picks [('25', '+2.95s'), ('mid', '+4.40s'), ('75', '+5.80s'), ('end', '+7.65s'), ('at0.4', '+1.95s'), ('at0.8', '+2.35s'), ('at1.2', '+2.75s'), ('at1.8', '+3.35s')]; sheet 34 frames
RENEW-night: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" tex
RENEW-night: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-night. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-night: „Подобни книги“ after 14 swipes; HDR 'Подобни книги': text 1554..1624 (h 70 px), next node top 1666 (gap 42 px)
REC an-worm-history-night (emu): FRAMES: 179 recorded frames (0.00–8.42 s) → 169 frames at 20 fps
MOTION worm-history-night: motion +0.30 … +2.40 s after the tap (2.10 s, 7 changed frames of 169; largest change 28.6 % of the screen); picks [('25', '+0.80s'), ('mid', '+1.35s'), ('75', '+1.85s'), ('end', '+2.80s'), ('at0.8', '+1.10s'), ('at1.2', '+1.50s'), ('at1.8', '+2.10s'), ('at2.5', '+2.80s')]; sheet 27 frames
## R0-nightdark. Again from a cleared app, nightdark
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG nightdark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
LOGIN r-nightdark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-nightdark. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:38 EET
TZ: Sat 2026-12-19 00:38:50 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027 (set as UTC 010408002027.00 for 010410002027.00 Europe/Sofia)
REC an-nameday-nightdark (emu): FRAMES: 173 recorded frames (0.00–9.33 s) → 187 frames at 20 fps
MOTION nameday-nightdark: motion +1.55 … +6.00 s after the tap (4.45 s, 9 changed frames of 187; largest change 45.6 % of the screen); picks [('25', '+2.65s'), ('mid', '+3.75s'), ('75', '+4.85s'), ('end', '+6.40s'), ('at0.8', '+2.35s'), ('at1.4', '+2.95s'), ('at2.0', '+3.55s')]; sheet 32 frames
OWNER phone-night-dark/50-nameday-geranium.jpg ← nameday-nightdark-at1.4
NAMEDAY-nightdark 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-nightdark posy box [58 788 258 986]
REC an-nameday-again-nightdark (emu): FRAMES: 131 recorded frames (0.00–7.10 s) → 143 frames at 20 fps
MOTION nameday-again-nightdark: motion +2.50 … +3.05 s after the tap (0.55 s, 4 changed frames of 143; largest change 46.6 % of the screen); in the box 58 788 258 986: changes +2.50 … +3.05 s (2 changed frames, 0.55 s); 1 box segment(s), the picks follow the last: +2.50 … +3.05 s; picks [('25', '+2.60s'), ('mid', '+2.75s'), ('75', '+2.90s'), ('end', '+3.45s')]; sheet 32 frames
REC an-nameday-restart-nightdark (emu): FRAMES: 131 recorded frames (0.00–7.47 s) → 150 frames at 20 fps
MOTION nameday-restart-nightdark: motion +3.30 … +3.90 s after the tap (0.60 s, 11 changed frames of 150; largest change 47.9 % of the screen); in the box 58 788 258 986: changes +3.30 … +3.90 s (2 changed frames, 0.60 s); 1 box segment(s), the picks follow the last: +3.30 … +3.90 s; picks [('25', '+3.45s'), ('mid', '+3.60s'), ('75', '+3.75s'), ('end', '+4.30s')]; sheet 33 frames
NAMEDAY-nightdark celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027 (set as UTC 010508002027.00 for 010510002027.00 Europe/Sofia)
NAMEDAY-nightdark 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 22:41:54 UTC 2026
NAMEDAY-nightdark today (18.12.2026): greeting none (expected)
NAMEDAY-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-nightdark. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-nightdark: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-nightdark (emu): FRAMES: 184 recorded frames (0.00–8.46 s) → 170 frames at 20 fps
MOTION kandilo-nightdark: motion +1.45 … +3.05 s after the tap (1.60 s, 6 changed frames of 170; largest change 14.0 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.25s'), ('75', '+2.65s'), ('end', '+3.45s'), ('at0.8', '+2.25s'), ('at1.4', '+2.85s'), ('at2.0', '+3.45s'), ('at2.8', '+4.25s')]; sheet 30 frames
STREAK-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-nightdark. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-nightdark: the tree slide after 4 taps: tree; [content-desc="Читателското ти дръвче през 2026 г.: 30 листа — по едно за всяка прочетена книга.]
REC an-tree-nightdark (emu): FRAMES: 100 recorded frames (0.00–8.97 s) → 180 frames at 20 fps
MOTION tree-nightdark: motion -0.10 … +0.30 s after the tap (0.40 s, 3 changed frames of 180; largest change 0.4 % of the screen); picks [('25', '+0.00s'), ('mid', '+0.10s'), ('75', '+0.20s'), ('end', '+0.70s'), ('at0.8', '+0.70s'), ('at1.5', '+1.40s'), ('at2.5', '+2.40s'), ('at3.5', '+3.40s')]; sheet 33 frames
TREE-nightdark after: on the screen no; 
## R-hold-nightdark. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-nightdark (emu): FRAMES: 177 recorded frames (0.00–9.27 s) → 186 frames at 20 fps
MOTION hold-nightdark: motion +1.95 … +3.95 s after the tap (2.00 s, 9 changed frames of 186; largest change 18.7 % of the screen); picks [('25', '+2.45s'), ('mid', '+2.95s'), ('75', '+3.45s'), ('end', '+4.35s'), ('at0.4', '+2.35s'), ('at0.8', '+2.75s'), ('at1.2', '+3.15s'), ('at1.8', '+3.75s')]; sheet 31 frames
HOLD-nightdark: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-nightdark (emu): FRAMES: 163 recorded frames (0.00–8.26 s) → 166 frames at 20 fps
MOTION hold-again-nightdark: motion +1.60 … +3.50 s after the tap (1.90 s, 6 changed frames of 166; largest change 22.6 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.55s'), ('75', '+3.00s'), ('end', '+3.90s')]; sheet 26 frames
HOLD-nightdark reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-nightdark. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-nightdark (emu): FRAMES: 178 recorded frames (0.00–10.32 s) → 207 frames at 20 fps
MOTION renew-nightdark: motion +1.55 … +7.70 s after the tap (6.15 s, 10 changed frames of 207; largest change 17.0 % of the screen); picks [('25', '+3.05s'), ('mid', '+4.60s'), ('75', '+6.15s'), ('end', '+8.10s'), ('at0.4', '+1.95s'), ('at0.8', '+2.35s'), ('at1.2', '+2.75s'), ('at1.8', '+3.35s')]; sheet 32 frames
RENEW-nightdark: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 09.11.2026" tex
RENEW-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-nightdark. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-nightdark: „Подобни книги“ after 14 swipes; HDR 'Подобни книги': text 1906..1976 (h 70 px), next node top 2018 (gap 42 px)
REC an-worm-history-nightdark (emu): FRAMES: 171 recorded frames (0.00–8.43 s) → 170 frames at 20 fps
MOTION worm-history-nightdark: motion +0.05 … +2.75 s after the tap (2.70 s, 8 changed frames of 170; largest change 30.8 % of the screen); picks [('25', '+0.70s'), ('mid', '+1.40s'), ('75', '+2.05s'), ('end', '+3.15s'), ('at0.8', '+0.85s'), ('at1.2', '+1.25s'), ('at1.8', '+1.85s'), ('at2.5', '+2.55s')]; sheet 24 frames
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34rn_36x (API 36, 1.2.54-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34rn_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1718 мс, последен 1718 мс | Пълно показване: медиана 1718 мс, последно 1718 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1718 мс, последен 1718 мс" text="Пълно показване: медиана 1718 мс, последно 1718 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4361', '5862', '6884', '7456', '7724', '8058', '10252', '10775', '11517', '11803', '12063', '12364', '14449']): 1745 in 140 groups
     388  W/Codec2Client: query -- param skipped: index = #.
     283  W/ColorUtils: expected specified color aspects (#:#:#:#)
     125  W/HWUI: Image decoding logging dropped!
      97  E/MediaCodec: Media Quality Service not found.
      97  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      92  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      48  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      25  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      19  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      19  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      19  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      19  W/HWUI: Unknown dataspace #
      18  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      18  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['14449']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=35 total=35
== Davey: 5
   davey events=5 max=1078ms median=800ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34t_36x

```
part w34t_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4860 ms
## T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape — 1.2.54
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
## M-tablet. „Моето“ › „Читалището“ › „Членска карта“: the tile and the member sign-in screen
MEMBER-tablet: no „Членска карта“ tile: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите к
## B-worm-tablet. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-tablet: „За теб“ after 6 swipes; HDR 'За теб': text 1109..1163 (h 54 px), next node top 1195 (gap 32 px)
REC an-worm-home-tablet (emu): FRAMES: 60 recorded frames (0.00–8.08 s) → 162 frames at 20 fps
MOTION worm-home-tablet: motion -0.05 … +0.70 s after the tap (0.75 s, 2 changed frames of 162; largest change 0.4 % of the screen); picks [('25', '+0.10s'), ('mid', '+0.30s'), ('75', '+0.50s'), ('end', '+1.10s'), ('at0.8', '+0.75s'), ('at1.2', '+1.15s'), ('at1.8', '+1.75s'), ('at2.5', '+2.45s')]; sheet 29 frames
WORM-tablet after: HDR 'За теб': text 1291..1345 (h 54 px), next node top 1377 (gap 32 px)
ROT worm-home-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT worm-home-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
## B-surprise-tablet. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-tablet (emu): FRAMES: 131 recorded frames (0.00–10.29 s) → 207 frames at 20 fps
MOTION worm-surprise-tablet: motion +2.25 … +9.80 s after the tap (7.55 s, 11 changed frames of 207; largest change 26.5 % of the screen); picks [('25', '+4.10s'), ('mid', '+6.00s'), ('75', '+7.90s'), ('end', '+10.00s'), ('at2', '+4.25s'), ('at3', '+5.25s'), ('at4', '+6.25s')]; sheet 33 frames
SURPRISE-tablet: text="Още една" text="Към книгата" 
ROT surprise-tablet: turned (1 → 0): front app; content-desc="Предложение: Златният планините — Васил Пенчев" text="Още една" text="Към книгата" content-desc="Затвори" 
ROT surprise-tablet: back (1): front app; content-desc="Предложение: Златният планините — Васил Пенчев" text="Още една" text="Към книгата" content-desc="Затвори" ; FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-tablet. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
QUIZ-tablet q1: no answer buttons: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" 
QUIZ-tablet answers learned: 
QUIZ-tablet: one pass only
## B-np-tablet. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-tablet (emu): FRAMES: 220 recorded frames (0.00–11.94 s) → 240 frames at 20 fps
MOTION np-press-tablet: motion +1.60 … +6.10 s after the tap (4.50 s, 9 changed frames of 240; largest change 56.6 % of the screen); picks [('25', '+2.70s'), ('mid', '+3.85s'), ('75', '+4.95s'), ('end', '+6.50s'), ('at0.5', '+2.10s'), ('at1.0', '+2.60s'), ('at1.5', '+3.10s')]; sheet 35 frames
NP-tablet first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
ROT np-tablet: turned (1 → 0): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" co
ROT np-tablet: back (1): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" ; FATAL(any process)=0 of the app=0 ANR=0
NP-tablet CACHED article reopened: page label after [ 3006 3240 3013 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-tablet (emu): FRAMES: 99 recorded frames (0.00–6.19 s) → 125 frames at 20 fps
MOTION np-cached-tablet: motion +1.65 … +4.45 s after the tap (2.80 s, 7 changed frames of 125; largest change 50.9 % of the screen); picks [('25', '+2.35s'), ('mid', '+3.05s'), ('75', '+3.75s'), ('end', '+4.85s')]; sheet 26 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-tablet (emu): FRAMES: 216 recorded frames (0.00–14.32 s) → 287 frames at 20 fps
MOTION np-press-slow-tablet: motion +1.60 … +9.30 s after the tap (7.70 s, 22 changed frames of 287; largest change 52.6 % of the screen); picks [('25', '+3.50s'), ('mid', '+5.45s'), ('75', '+7.35s'), ('end', '+9.70s'), ('at0.5', '+2.10s'), ('at1', '+2.60s'), ('at2', '+3.60s'), ('at3', '+4.60s')]; sheet 41 frames
NP-tablet second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-tablet. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-tablet (emu): FRAMES: 157 recorded frames (0.01–11.98 s) → 240 frames at 20 fps
MOTION tl-tablet: motion +1.61 … +8.96 s after the tap (7.35 s, 18 changed frames of 240; largest change 11.5 % of the screen); picks [('25', '+3.42s'), ('mid', '+5.27s'), ('75', '+7.12s'), ('end', '+9.36s'), ('at0.9', '+2.52s'), ('at1.3', '+2.92s'), ('at2.2', '+3.82s')]; sheet 35 frames
TIMELINE-tablet jank (4 recorded swipes): frames 40, janky 40 (100.00%), p50 700ms, p90 800ms, p95 900ms, p99 950ms, slow UI thread 24
ROT tl-tablet: turned (1 → 0): front app; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основав
ROT tl-tablet: back (1): front app; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от; FATAL(any process)=0 of the app=0 ANR=0
## B-join-tablet. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-tablet before: consent [checkable=true checked=false bounds=[169,1007][2528,1127]]; ready line absent
REC an-join-heart-tablet (emu): FRAMES: 157 recorded frames (0.00–9.43 s) → 189 frames at 20 fps
MOTION join-heart-tablet: motion +2.45 … +4.60 s after the tap (2.15 s, 9 changed frames of 189; largest change 9.6 % of the screen); picks [('25', '+2.95s'), ('mid', '+3.50s'), ('75', '+4.05s'), ('end', '+5.00s'), ('at0.6', '+3.05s'), ('at1.2', '+3.65s'), ('at2', '+4.45s')]; sheet 32 frames
JOIN-tablet after the consent tap: consent [checkable=true checked=true bounds=[169,1007][2528,1127]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
ROT join-tablet: turned (1 → 0): front app; text="Тест Тестов Тестов" text="с. Яворец, ул. Тестова 1" text="Населено място и адрес *" text="0888000000" text="Телефон *" 
ROT join-tablet: back (1): front app; text="с. Яворец, ул. Тестова 1" text="Населено място и адрес *" text="0888000000" text="Телефон *" ; FATAL(any process)=0 of the app=0 ANR=0
JOIN-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-tablet. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-tablet: save @ 1870 1375, the canvas on the screen [1381 176 2421 833]
REC an-emb-knot-tablet (emu): FRAMES: 121 recorded frames (0.00–8.32 s) → 167 frames at 20 fps
MOTION emb-knot-tablet: motion +2.50 … +7.20 s after the tap (4.70 s, 10 changed frames of 167; largest change 2.6 % of the screen); in the box 1381 176 2421 833: NO change; picks [('25', '+3.65s'), ('mid', '+4.85s'), ('75', '+6.00s'), ('end', '+7.60s'), ('at0.4', '+2.90s'), ('at0.8', '+3.30s'), ('at1.2', '+3.70s'), ('at1.6', '+4.10s')]; sheet 27 frames
EMB-tablet after save: snackbar []; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" 
ROT emb-tablet: turned (1 → 0): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="
ROT emb-tablet: back (1): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="; FATAL(any process)=0 of the app=0 ANR=0
EMB-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-season-tablet. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:34 EET
TZ: Sat 2026-12-19 00:34:55 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-tablet (emu): FRAMES: 226 recorded frames (0.00–20.24 s) → 406 frames at 20 fps
MOTION season-summer-tablet: motion -0.05 … +1.50 s after the tap (1.55 s, 5 changed frames of 406; largest change 71.8 % of the screen); picks [('25', '+0.30s'), ('mid', '+0.70s'), ('75', '+1.10s'), ('end', '+1.90s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
SCENE season-summer-tablet: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 2472 98 2520 146, scene box 2372 100 2462 192]
MOTION season-summer-tablet-scene: motion -0.05 … +1.50 s after the tap (1.55 s, 5 changed frames of 406; largest change 71.8 % of the screen); in the box 2372 100 2462 192: NO change; picks [('25', '+0.30s'), ('mid', '+0.70s'), ('75', '+1.10s'), ('end', '+1.90s'), ('at0.3', '+0.25s'), ('at0.6', '+0.55s'), ('at1.0', '+0.95s')]; sheet 0 frames
SCENE season-summer-tablet colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-summer-tablet (2027-07-08 10:01 EEST): greeting []; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" 
ROT dates-summer-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-summer-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 22:36:24 UTC 2026
B-season-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-tablet. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:37 EET
TZ: Sat 2026-12-19 00:37:11 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026 (set as UTC 121708002026.00 for 121710002026.00 Europe/Sofia)
REC an-birthday-birthday-tablet (emu): FRAMES: 233 recorded frames (0.00–20.10 s) → 403 frames at 20 fps
MOTION birthday-birthday-tablet: motion +0.20 … +5.50 s after the tap (5.30 s, 14 changed frames of 403; largest change 69.9 % of the screen); picks [('25', '+1.50s'), ('mid', '+2.85s'), ('75', '+4.15s'), ('end', '+5.90s'), ('at3', '+3.20s'), ('at5', '+5.20s'), ('at7', '+7.20s'), ('at9', '+9.20s'), ('at11', '+11.20s')]; sheet 53 frames
SCENE birthday-birthday-tablet: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 2472 98 2520 146, scene box 2372 100 2462 192]
MOTION birthday-birthday-tablet-scene: motion +0.20 … +5.50 s after the tap (5.30 s, 14 changed frames of 403; largest change 69.9 % of the screen); in the box 2372 100 2462 192: NO change; picks [('25', '+1.50s'), ('mid', '+2.85s'), ('75', '+4.15s'), ('end', '+5.90s'), ('at0.3', '+0.50s'), ('at0.6', '+0.80s'), ('at1.0', '+1.20s')]; sheet 0 frames
SCENE birthday-birthday-tablet colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-tablet (2026-12-17 10:01 EET): greeting [text="Честит рожден ден, читалище!" ]; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" 
BIRTHDAY tablet: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY tablet: „На този ден“ hidden (expected)
ROT dates-birthday-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-birthday-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 22:38:48 UTC 2026
B-birthday-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-tablet. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-tablet (emu): FRAMES: 236 recorded frames (0.00–18.42 s) → 369 frames at 20 fps
MOTION onb-door-tablet: motion +0.65 … +4.90 s after the tap (4.25 s, 12 changed frames of 369; largest change 69.1 % of the screen); in the box 384 128 2176 768: NO change; picks [('25', '+1.70s'), ('mid', '+2.75s'), ('75', '+3.80s'), ('end', '+5.30s'), ('at0.5', '+1.15s'), ('at1', '+1.65s'), ('at2', '+2.65s')]; sheet 49 frames
ONB-tablet page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
ROT onb1-tablet: turned (1 → 0): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec
ROT onb1-tablet: back (1): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — вина; FATAL(any process)=0 of the app=0 ANR=0
REC an-onb-book-tablet (emu): FRAMES: 148 recorded frames (0.00–9.32 s) → 187 frames at 20 fps
MOTION onb-book-tablet: motion +2.40 … +4.30 s after the tap (1.90 s, 4 changed frames of 187; largest change 5.1 % of the screen); in the box 384 128 2176 768: NO change; picks [('25', '+2.85s'), ('mid', '+3.35s'), ('75', '+3.80s'), ('end', '+4.70s'), ('at0.6', '+3.00s'), ('at1.2', '+3.60s'), ('at2', '+4.40s')]; sheet 29 frames
ONB-tablet page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-tablet (emu): FRAMES: 128 recorded frames (0.00–9.36 s) → 188 frames at 20 fps
MOTION onb-horo-tablet: motion +3.30 … +5.75 s after the tap (2.45 s, 5 changed frames of 188; largest change 15.6 % of the screen); in the box 384 128 2176 768: NO change; picks [('25', '+3.90s'), ('mid', '+4.50s'), ('75', '+5.10s'), ('end', '+6.15s'), ('at0.6', '+3.90s'), ('at1.2', '+4.50s'), ('at2', '+5.30s')]; sheet 25 frames
ONB-tablet page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" content-desc="
ROT onb3-tablet: turned (1 → 0): front app; text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блес
ROT onb3-tablet: back (1): front app; text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телеф; FATAL(any process)=0 of the app=0 ANR=0
ONB-tablet: FATAL(any process)=0 of the app=0 ANR=0
## TR-tablet-rot. Rotation on every main screen (1.2.54)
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
CAP tablet-rot/r-my-port: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Примерна читателска карта с 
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
CAP tablet-rot/r-settings-land: targets=26 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=51 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · За читалището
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
## NH-tab-port. Начало: greeting, quick actions, then to the end (1.2.54, 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-port/tab-port-home-top: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=44 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
HOME tab-port-top: greeting [text="Добър вечер"] (Sofia 00 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
CAP tablet-port/home-tab-port-gallery-section: targets=30 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=55 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
HOME gallery section (home-tab-port): header at y=871; nodes below it:  Начало , Каталог , Моето , Новини , Още , Всички снимки , Снимка 1 , Фотодокументална изложба ,
SCROLL home-tab-port #12: uiautomator dump FAILED (screen never idle?)
CAP tablet-port/tab-port-home-end: targets=27 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дъхът на спомените — том 3
HOME-END tab-port: 15 swipes in 80 s, uiautomator dump failures 1; last texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" ; front app
GFX home-scroll-tab-port frames=  111  janky=111 (100.00%)  p50=850ms p90=1550ms p95=1750ms p99=2000ms  slowUI=46 slowDraw=111 highInput=0
HOME tab-port: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-tablet-port. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-tablet-port: „За теб“ after 4 swipes; HDR 'За теб': text 2061..2115 (h 54 px), next node top 2147 (gap 32 px)
REC an-worm-home-tablet-port (emu): FRAMES: 109 recorded frames (0.00–8.22 s) → 165 frames at 20 fps
MOTION worm-home-tablet-port: motion +0.40 … +1.40 s after the tap (1.00 s, 2 changed frames of 165; largest change 0.5 % of the screen); picks [('25', '+0.65s'), ('mid', '+0.90s'), ('75', '+1.15s'), ('end', '+1.80s'), ('at0.8', '+1.20s'), ('at1.2', '+1.60s'), ('at1.8', '+2.20s'), ('at2.5', '+2.90s')]; sheet 29 frames
WORM-tablet-port after: HDR 'За теб': text 1823..1877 (h 54 px), next node top 1909 (gap 32 px)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34t_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w34t_36x app FATAL blocks: 0; ANR of the app: 0
12-18 22:20:02.428   639  2822 E ActivityManager: ANR in com.google.android.gms.persistent
12-18 22:20:02.428   639  2822 E ActivityManager: PID: 1336
12-18 22:20:02.428   639  2822 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
A11Y AGG: 57 screens analysed, 0 dumps failed; totals MISSING=12 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=62
== MISSING: 8 distinct
   View@[329,1521][1207,1600]  [2 screens: r-my-land, r-my-land2]
   View@[329,1274][1041,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1073,1274][1785,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1817,1274][2528,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1273,1460][1676,1556]  [1 screens: r-gallery-land]
   View@[1700,1460][2102,1556]  [1 screens: r-gallery-land]
   View@[2126,1460][2528,1556]  [1 screens: r-gallery-land]
   View@[329,1502][1207,1598]  [1 screens: r-settings-land]
== SMALL: 14 distinct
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
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 23 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 3 | Първи кадър: медиана 2989 мс, последен 2769 мс | Пълно показване: медиана 3699 мс, последно 3431 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 3" text="Първи кадър: медиана 2989 мс, последен 2769 мс" text="Пълно показване: медиана 3699 мс, последно 3431 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4044', '5400', '7010', '7800', '10658', '11246', '11577', '12128', '12481', '17259', '18890']): 4312 in 49 groups
    1466  W/Codec2Client: query -- param skipped: index = #.
    1152  W/ColorUtils: expected specified color aspects (#:#:#:#)
     392  E/MediaCodec: Media Quality Service not found.
     392  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     392  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     302  W/HWUI: Image decoding logging dropped!
      15  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void jl#.l()(r#-map-id-b#cd#e#cd#a#d#fb#e
      14  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      14  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      14  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      13  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      13  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
      13  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       9  W/AMessage: failed to deliver message as target handler # is gone.
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#ef#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@a#f
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       3  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       3  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#
       3  W/FrameTracker: Missed App frame:JANK_APPLICATION, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#ce#
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object n#.t(java.lang.Object)
contact sheets: 24 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4044', '5400', '7010', '7800', '10658', '11246', '11577', '12128', '12481', '17259', '18890']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 226
   skipped-frames events=226 max=291 total=11893
== Davey: 981
   davey events=981 max=6001ms median=880ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w34u_36x

```
part w34u_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## U0. Install 1.2.53 (1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh
installed base: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5380 ms
## U1. On 1.2.53: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 1 ден" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 27 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
CAP base/b-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.53: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP base/b-palette: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
PALETTE on 1.2.53: current (under „Палитра“) [Шевица]; selected option ['Шевица']
CAP base/b-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
STATE before: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE before: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 17 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.54 over 1.2.53, the first launch recorded (no intro, no celebration expected; the season scene may play)
adb install -r: Success; now:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
REC an-upgrade-first (emu): FRAMES: 169 recorded frames (0.00–14.28 s) → 286 frames at 20 fps
MOTION upgrade-first: motion +4.80 … +7.25 s after the tap (2.45 s, 7 changed frames of 286; largest change 91.9 % of the screen); picks [('25', '+5.40s'), ('mid', '+6.00s'), ('75', '+6.60s'), ('end', '+7.65s'), ('at2', '+6.80s'), ('at4', '+8.80s'), ('at6', '+10.80s'), ('at8', '+12.80s')]; sheet 35 frames
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="1
CAP upgraded/u-01-first-screen: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
UPGRADE first screen: intro none; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="19 декември 2026 г. · Св. мчк Бонифаций. Св. Бонифаций, еп. Ф
HOME upgraded: greeting [text="Добър вечер"] (Sofia 00 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7692
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 17 files
STATE after-open: app jobs in JobScheduler: 0 []
## U3. After the update: the bells, „Искам да прочета“, the palette, every tab
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-want-list: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | Наличност към 14.12.2026 · Плъзни книга настрани, за да · Белият дома · Николай Симеонов · налична · Още действия: Белият дома
WANT list on 1.2.54: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-palette: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
CAP upgraded/u-tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=54 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Стани член · Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
## U4. A third book into „Искам да прочета“ after the update: the normal snackbar, NO first-book confetti
REC an-upgrade-want-third (emu): FRAMES: 133 recorded frames (0.00–8.30 s) → 167 frames at 20 fps
MOTION upgrade-want-third: motion +2.20 … +7.25 s after the tap (5.05 s, 12 changed frames of 167; largest change 6.6 % of the screen); picks [('25', '+3.45s'), ('mid', '+4.70s'), ('75', '+5.95s'), ('end', '+7.65s')]; sheet 29 frames
U4 snackbar [] (expected „Добавена…“)
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 17 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34u_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34u_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 15 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=9
== MISSING: 0 distinct
== SMALL: 6 distinct
   'Всички'  [4 screens: b-home, u-01-first-screen, u-tab-home, u-tab-news]
   'Известия'  [1 screens: u-tab-my]
   'Библиотека'  [1 screens: u-tab-news]
   'Народен обичай'  [1 screens: u-tab-news]
   'СБ БИБЛИОТЕКА след 14 дни'  [1 screens: u-tab-news]
   'Стани член Заявление · 2,00 € '  [1 screens: u-tab-more]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Първи старт след обновяването | Първи кадър 6928 мс, пълно показване 7856 мс | Студен старт · 1 | Първи кадър: медиана 2255 мс, последен 2255 мс | Пълно показване: медиана 2860 мс, последно 2860 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 6928 мс, пълно показване 7856 мс" text="Студен старт · 1" text="Първи кадър: медиана 2255 мс, последен 2255 мс" text="Пълно показв
APP W/E lines (pids ['4203', '7692', '9769']): 247 in 23 groups
      74  W/Codec2Client: query -- param skipped: index = #.
      54  W/ColorUtils: expected specified color aspects (#:#:#:#)
      21  W/HWUI: Image decoding logging dropped!
      19  E/MediaCodec: Media Quality Service not found.
      19  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      19  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Unknown dataspace #
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#a#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#f#db-#f-#-b#b#-#e#e#d#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object g#.t(java.lang.Object)
       1  W/g.chyavorec.app: Missing inline cache for void d#.u()
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#edb#ae
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4203', '7692', '9769']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 27
   skipped-frames events=27 max=203 total=1417
== Davey: 84
   davey events=84 max=4339ms median=870ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34x_36x

```
part w34x_36x; APK: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## X-base. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: a cold start recorded after the device date is moved (run 1: on 1.2.54 a frame of Начало, then the splash again, then Начало — is it the same on 1.2.53?)
installed x-base: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## B-season-base. Home after a cold start on: 121810002026.00:winter 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:21 EET
TZ: Sat 2026-12-19 00:21:49 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026 (set as UTC 121808002026.00 for 121810002026.00 Europe/Sofia)
REC an-season-winter-base (emu): FRAMES: 282 recorded frames (0.00–20.00 s) → 401 frames at 20 fps
MOTION season-winter-base: motion +0.40 … +4.85 s after the tap (4.45 s, 14 changed frames of 401; largest change 80.7 % of the screen); picks [('25', '+1.50s'), ('mid', '+2.60s'), ('75', '+3.70s'), ('end', '+5.25s'), ('at3', '+3.40s'), ('at5', '+5.40s'), ('at7', '+7.40s'), ('at9', '+9.40s'), ('at11', '+11.40s')]; sheet 51 frames
SCENE season-winter-base: SCENEAT header +8.15 s, scene +8.20 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 0.0 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-winter-base-scene: motion +11.00 … +11.60 s after the tap (0.60 s, 14 changed frames of 401; largest change 80.7 % of the screen); in the box 834 197 952 318: changes +3.55 … +11.60 s (5 changed frames, 8.05 s); 3 box segment(s), the picks follow the last: +11.00 … +11.60 s; picks [('25', '+11.15s'), ('mid', '+11.30s'), ('75', '+11.45s'), ('end', '+12.00s'), ('at0.3', '+11.30s'), ('at0.6', '+11.60s'), ('at1.0', '+12.00s')]; sheet 0 frames
SCENE season-winter-base colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-base (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. мчк Бонифаций. Св. Бонифаций, еп. Фе
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-base (emu): FRAMES: 289 recorded frames (0.00–20.08 s) → 402 frames at 20 fps
MOTION season-summer-base: motion +0.00 … +4.90 s after the tap (4.90 s, 16 changed frames of 402; largest change 90.6 % of the screen); picks [('25', '+1.20s'), ('mid', '+2.45s'), ('75', '+3.65s'), ('end', '+5.30s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 52 frames
SCENE season-summer-base: SCENEAT header +8.15 s, the scene box never changed after it; final scene ink 0.0 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-summer-base-scene: motion +2.60 … +2.65 s after the tap (0.05 s, 16 changed frames of 402; largest change 90.6 % of the screen); in the box 834 197 952 318: changes +2.60 … +2.65 s (2 changed frames, 0.05 s); 1 box segment(s), the picks follow the last: +2.60 … +2.65 s; picks [('25', '+2.60s'), ('mid', '+2.60s'), ('75', '+2.60s'), ('end', '+3.05s'), ('at0.3', '+2.90s'), ('at0.6', '+3.20s'), ('at1.0', '+3.60s')]; sheet 0 frames
SCENE season-summer-base colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-summer-base (2027-07-08 10:01 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 22:23:52 UTC 2026
B-season-base: FATAL(any process)=0 of the app=0 ANR=0
REC an-nodate-base (emu): FRAMES: 227 recorded frames (0.00–16.00 s) → 321 frames at 20 fps
MOTION nodate-base: motion +0.50 … +7.20 s after the tap (6.70 s, 23 changed frames of 321; largest change 74.3 % of the screen); picks [('25', '+2.15s'), ('mid', '+3.85s'), ('75', '+5.50s'), ('end', '+7.60s'), ('at3', '+3.50s'), ('at5', '+5.50s'), ('at7', '+7.50s'), ('at9', '+9.50s')]; sheet 43 frames
## X-new. 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, a: a cold start recorded after the device date is moved (run 1: on 1.2.54 a frame of Начало, then the splash again, then Начало — is it the same on 1.2.53?)
installed x-new: 1.2.54 dd9c0a6 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5249379;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## B-season-new. Home after a cold start on: 121810002026.00:winter 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 00:25 EET
TZ: Sat 2026-12-19 00:25:50 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026 (set as UTC 121808002026.00 for 121810002026.00 Europe/Sofia)
REC an-season-winter-new (emu): FRAMES: 281 recorded frames (0.00–20.19 s) → 405 frames at 20 fps
MOTION season-winter-new: motion -0.05 … +5.15 s after the tap (5.20 s, 16 changed frames of 405; largest change 86.7 % of the screen); picks [('25', '+1.25s'), ('mid', '+2.55s'), ('75', '+3.85s'), ('end', '+5.55s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
SCENE season-winter-new: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-winter-new-scene: motion +17.90 … +19.70 s after the tap (1.80 s, 16 changed frames of 405; largest change 86.7 % of the screen); in the box 834 197 952 318: changes +3.30 … +19.70 s (14 changed frames, 16.40 s); 4 box segment(s), the picks follow the last: +17.90 … +19.70 s; picks [('25', '+18.35s'), ('mid', '+18.80s'), ('75', '+19.25s'), ('end', '+19.90s'), ('at0.3', '+18.20s'), ('at0.6', '+18.50s'), ('at1.0', '+18.90s')]; sheet 0 frames
SCENE season-winter-new colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-new (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. мчк Бонифаций. Св. Бонифаций, еп. Фе
device date now: Thu Jul  8 10:00:02 EEST 2027 (set as UTC 070807002027.00 for 070810002027.00 Europe/Sofia)
REC an-season-summer-new (emu): FRAMES: 278 recorded frames (0.00–19.93 s) → 399 frames at 20 fps
MOTION season-summer-new: motion +0.05 … +4.85 s after the tap (4.80 s, 16 changed frames of 399; largest change 85.5 % of the screen); picks [('25', '+1.25s'), ('mid', '+2.45s'), ('75', '+3.65s'), ('end', '+5.25s'), ('at3', '+3.05s'), ('at5', '+5.05s'), ('at7', '+7.05s'), ('at9', '+9.05s'), ('at11', '+11.05s')]; sheet 53 frames
SCENE season-summer-new: SCENEAT header +9.35 s, scene +11.60 s, delay 2.25 s (expected ≥ 0.9 s); final scene ink 13.2 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
MOTION season-summer-new-scene: motion +11.60 … +12.15 s after the tap (0.55 s, 16 changed frames of 399; largest change 85.5 % of the screen); in the box 834 197 952 318: changes +3.00 … +12.15 s (4 changed frames, 9.15 s); 2 box segment(s), the picks follow the last: +11.60 … +12.15 s; picks [('25', '+11.70s'), ('mid', '+11.85s'), ('75', '+12.00s'), ('end', '+12.55s'), ('at0.3', '+11.90s'), ('at0.6', '+12.20s'), ('at1.0', '+12.60s')]; sheet 0 frames
SCENE season-summer-new colours: final frame, scene box: yellow 3.5 %, red 0.0 %, green 4.7 %
DATE season-summer-new (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 22:27:48 UTC 2026
B-season-new: FATAL(any process)=0 of the app=0 ANR=0
REC an-nodate-new (emu): FRAMES: 222 recorded frames (0.00–16.06 s) → 322 frames at 20 fps
MOTION nodate-new: motion +2.75 … +8.25 s after the tap (5.50 s, 15 changed frames of 322; largest change 92.2 % of the screen); picks [('25', '+4.10s'), ('mid', '+5.50s'), ('75', '+6.85s'), ('end', '+8.65s'), ('at3', '+5.75s'), ('at5', '+7.75s'), ('at7', '+9.75s'), ('at9', '+11.75s')]; sheet 45 frames
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34x_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34x_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 3867 мс, последен 6202 мс | Пълно показване: медиана 4450 мс, последно 6931 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 3867 мс, последен 6202 мс" text="Пълно показване: медиана 4450 мс, последно 6931 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4403', '5364', '6010', '6381', '6564', '6881', '7280', '7514', '7801', '7973']): 947 in 37 groups
     283  W/Codec2Client: query -- param skipped: index = #.
     193  W/ColorUtils: expected specified color aspects (#:#:#:#)
      86  W/HWUI: Image decoding logging dropped!
      71  E/MediaCodec: Media Quality Service not found.
      71  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      71  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      22  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      14  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      14  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      14  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      14  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      14  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      14  W/HWUI: Unknown dataspace #
      14  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      14  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       5  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#c#cf#
       2  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#e#e
       2  W/JobService: onNetworkChanged() not implemented in androidx.work.impl.background.systemjob.SystemJobService. Must override 
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@e#fdf#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@c#c#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@def#
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void jh#.run()(r#-map-id-b#cd#e#cd#a#d#fb
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#a#dd-#fb#-#bf-#-#cce#a#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=xg#@#e#c#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ec#-#e#e-#d#-#ce-e#a#f#f#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object g#.t(java.lang.Object)
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4403', '5364', '6010', '6381', '6564', '6881', '7280', '7514', '7801', '7973']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 66
   skipped-frames events=66 max=164 total=3249
== Davey: 151
   davey events=151 max=3033ms median=964ms
== NativeLink: 14
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

