# Check of the 1.2.54 candidate dd9c0a61 (wave34/integ) against 1.2.53 (main 0fe631d4)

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

debug/w30-check (runs in runs.txt, latest 50398117375 @ 88ed62d). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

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
| w34r_26 | COMPLETE; part=w34r_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w34r_36x | COMPLETE;  |
| w34rm_36x | COMPLETE; part=w34rm_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34rn_36x | COMPLETE; part=w34rn_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34t_36x | COMPLETE; part=w34t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w34u_36x | COMPLETE; part=w34u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest)
devDebug 1.2.53 0fe631d (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, w34-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.54 49cb38b (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.54 49cb38b (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE))
1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest)
app-base.apk 5143193 bytes
app-dev-base.apk 31468995 bytes
app-dev-ns.apk 31576554 bytes
app-devstamp.apk 31576554 bytes
app.apk 5198971 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4270066 | 8322220
res | 487527 | 1394878
resources.arsc | 357064 | 357064
assets/dexopt | 23429 | 23429
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5793 | 25780
META-INF | 847 | 1288
TOTAL (entries) | 5166717 | 10175603

### APK size, 1.2.54 against 1.2.53 (same build setup)

group | 1.2.53 (bytes, compressed) | 1.2.54 | delta
---|---|---|---
dex | 4254709 | 4270066 | +15357
res (other) | 455274 | 487527 | +32253
resources.arsc | 351884 | 357064 | +5180
assets | 22985 | 23429 | +444
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5793 | 5793 | +0
META-INF | 846 | 847 | +1
APK file | 5143193 | 5198971 | +55778 (+54.5 KiB, +1.08 %)
without lib/x86_64 (the shipped ABIs) | | | +55778 (+54.5 KiB)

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
part w34bl_26; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 2216 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## B0-light. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0
## B-season-light. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:36 EET
TZ: Fri 2026-12-18 22:37:00 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026
REC an-season-autumn-light (dev): FRAMES: 80 recorded frames (0.00–19.86 s) → 401 frames at 20 fps
MOTION season-autumn-light: motion +1.60 … +7.15 s after the tap (5.55 s, 19 changed frames of 401; largest change 95.7 % of the screen); picks [('25', '+2.95s'), ('mid', '+4.35s'), ('75', '+5.75s'), ('end', '+7.55s'), ('at3', '+4.60s'), ('at5', '+6.60s'), ('at7', '+8.60s'), ('at9', '+10.60s'), ('at11', '+12.60s')]; sheet 53 frames
SCENE season-autumn-light: SCENEAT header +4.30 s, scene +6.10 s, delay 1.80 s (expected ≥ 0.9 s); final scene ink 7.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-autumn-light colours: final frame, scene box: yellow 0.0 %, red 0.4 %, green 0.0 %
DATE season-autumn-light (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:00 UTC
device date now: Fri Dec 18 20:37:56 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:38 EET
TZ: Fri 2026-12-18 22:38:27 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026
REC an-season-winter-light (dev): FRAMES: 86 recorded frames (0.00–19.93 s) → 404 frames at 20 fps
MOTION season-winter-light: motion +1.85 … +9.65 s after the tap (7.80 s, 30 changed frames of 404; largest change 62.5 % of the screen); picks [('25', '+3.80s'), ('mid', '+5.75s'), ('75', '+7.70s'), ('end', '+10.05s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 53 frames
SCENE season-winter-light: SCENEAT header +4.05 s, scene +4.25 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 12.3 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-winter-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-light (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк 
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:00 UTC
device date now: Fri Dec 18 20:39:19 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:39 EET
TZ: Fri 2026-12-18 22:39:49 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 22:39:52 EET 2026
REC an-season-spring-light (dev): FRAMES: 95 recorded frames (0.00–19.81 s) → 400 frames at 20 fps
MOTION season-spring-light: motion +2.50 … +10.45 s after the tap (7.95 s, 36 changed frames of 400; largest change 97.1 % of the screen); picks [('25', '+4.45s'), ('mid', '+6.45s'), ('75', '+8.45s'), ('end', '+10.85s'), ('at3', '+5.50s'), ('at5', '+7.50s'), ('at7', '+9.50s'), ('at9', '+11.50s'), ('at11', '+13.50s')]; sheet 50 frames
SCENE season-spring-light: SCENEAT header +3.90 s, scene +4.10 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 12.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-spring-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-spring-light (2026-12-18 22:40 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 20:40 UTC
device date now: Fri Dec 18 20:40:41 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:41 EET
TZ: Fri 2026-12-18 22:41:12 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 22:41:14 EET 2026
REC an-season-summer-light (dev): FRAMES: 95 recorded frames (0.00–20.01 s) → 404 frames at 20 fps
MOTION season-summer-light: motion +1.75 … +9.55 s after the tap (7.80 s, 35 changed frames of 404; largest change 83.1 % of the screen); picks [('25', '+3.70s'), ('mid', '+5.65s'), ('75', '+7.60s'), ('end', '+9.95s'), ('at3', '+4.75s'), ('at5', '+6.75s'), ('at7', '+8.75s'), ('at9', '+10.75s'), ('at11', '+12.75s')]; sheet 53 frames
SCENE season-summer-light: SCENEAT header +4.05 s, scene +4.25 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 12.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-summer-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-summer-light (2026-12-18 22:41 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 20:42 UTC
device date now: Fri Dec 18 20:42:04 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-light. Home after a cold start on: 030310002027.00:tricolor 030110002027.00:martenitsa 050610002027.00:gergyovden 062410002027.00:enyovden 110110002026.00:enlighteners 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:42 EET
TZ: Fri 2026-12-18 22:42:34 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027
REC an-holiday-tricolor-light (dev): FRAMES: 39 recorded frames (0.00–19.29 s) → 387 frames at 20 fps
MOTION holiday-tricolor-light: motion +2.35 … +2.50 s after the tap (0.15 s, 2 changed frames of 387; largest change 97.3 % of the screen); picks [('25', '+2.35s'), ('mid', '+2.40s'), ('75', '+2.45s'), ('end', '+2.90s'), ('at3', '+5.35s'), ('at5', '+7.35s'), ('at7', '+9.35s'), ('at9', '+11.35s'), ('at11', '+13.35s')]; sheet 49 frames
SCENE holiday-tricolor-light: SCENEAT header +4.10 s, scene +4.35 s, delay 0.25 s (expected ≥ 0.9 s); final scene ink 23.8 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-tricolor-light colours: final frame, scene box: yellow 0.0 %, red 8.6 %, green 9.4 %
DATE holiday-tricolor-light (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-holiday-martenitsa-light (dev): FRAMES: 45 recorded frames (0.00–19.31 s) → 388 frames at 20 fps
MOTION holiday-martenitsa-light: motion +1.85 … +6.15 s after the tap (4.30 s, 18 changed frames of 388; largest change 91.7 % of the screen); picks [('25', '+2.90s'), ('mid', '+4.00s'), ('75', '+5.05s'), ('end', '+6.55s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 51 frames
SCENE holiday-martenitsa-light: SCENEAT header +4.20 s, scene +4.45 s, delay 0.25 s (expected ≥ 0.9 s); final scene ink 13.3 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-martenitsa-light colours: final frame, scene box: yellow 0.0 %, red 4.5 %, green 0.0 %
DATE holiday-martenitsa-light (2027-03-01 10:00 EET): greeting [text="Честита Баба Марта!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Mon Mar  1 10:00:48 EET 2027
REC an-holiday-gergyovden-light (dev): FRAMES: 45 recorded frames (0.00–19.01 s) → 382 frames at 20 fps
MOTION holiday-gergyovden-light: motion +1.90 … +5.50 s after the tap (3.60 s, 14 changed frames of 382; largest change 91.6 % of the screen); picks [('25', '+2.80s'), ('mid', '+3.70s'), ('75', '+4.60s'), ('end', '+5.90s'), ('at3', '+4.90s'), ('at5', '+6.90s'), ('at7', '+8.90s'), ('at9', '+10.90s'), ('at11', '+12.90s')]; sheet 50 frames
SCENE holiday-gergyovden-light: SCENEAT header +3.95 s, scene +4.15 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 13.4 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-gergyovden-light colours: final frame, scene box: yellow 0.0 %, red 4.5 %, green 0.0 %
DATE holiday-gergyovden-light (2027-03-01 10:01 EET): greeting [text="Честита Баба Марта!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Mon Mar  1 10:01:34 EET 2027
REC an-holiday-enyovden-light (dev): FRAMES: 42 recorded frames (0.00–18.94 s) → 381 frames at 20 fps
MOTION holiday-enyovden-light: motion +1.95 … +5.40 s after the tap (3.45 s, 12 changed frames of 381; largest change 94.4 % of the screen); picks [('25', '+2.80s'), ('mid', '+3.65s'), ('75', '+4.50s'), ('end', '+5.80s'), ('at3', '+4.95s'), ('at5', '+6.95s'), ('at7', '+8.95s'), ('at9', '+10.95s'), ('at11', '+12.95s')]; sheet 52 frames
SCENE holiday-enyovden-light: SCENEAT header +3.85 s, scene +4.15 s, delay 0.30 s (expected ≥ 0.9 s); final scene ink 13.4 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-enyovden-light colours: final frame, scene box: yellow 0.0 %, red 4.5 %, green 0.0 %
DATE holiday-enyovden-light (2027-03-01 10:02 EET): greeting [text="Честита Баба Марта!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Sun Nov  1 10:00:02 EET 2026
REC an-holiday-enlighteners-light (dev): FRAMES: 94 recorded frames (0.00–19.97 s) → 406 frames at 20 fps
MOTION holiday-enlighteners-light: motion +1.80 … +5.60 s after the tap (3.80 s, 13 changed frames of 406; largest change 91.1 % of the screen); picks [('25', '+2.75s'), ('mid', '+3.70s'), ('75', '+4.65s'), ('end', '+6.00s'), ('at3', '+4.80s'), ('at5', '+6.80s'), ('at7', '+8.80s'), ('at9', '+10.80s'), ('at11', '+12.80s')]; sheet 51 frames
SCENE holiday-enlighteners-light: SCENEAT header +4.05 s, scene +4.25 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 11.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-enlighteners-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-light (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
device date now: Sun Dec  6 10:00:02 EET 2026
REC an-holiday-nikulden-light (dev): FRAMES: 41 recorded frames (0.00–19.16 s) → 387 frames at 20 fps
MOTION holiday-nikulden-light: motion +1.75 … +5.70 s after the tap (3.95 s, 13 changed frames of 387; largest change 52.7 % of the screen); picks [('25', '+2.70s'), ('mid', '+3.70s'), ('75', '+4.70s'), ('end', '+6.10s'), ('at3', '+4.75s'), ('at5', '+6.75s'), ('at7', '+8.75s'), ('at9', '+10.75s'), ('at11', '+12.75s')]; sheet 51 frames
SCENE holiday-nikulden-light: SCENEAT header +4.05 s, scene +4.40 s, delay 0.35 s (expected ≥ 0.9 s); final scene ink 18.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-nikulden-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-light (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:00 UTC
device date now: Fri Dec 18 20:47:16 UTC 2026
B-holiday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-light. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:47 EET
TZ: Fri 2026-12-18 22:47:46 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-light (dev): FRAMES: 92 recorded frames (0.00–20.05 s) → 405 frames at 20 fps
MOTION birthday-birthday-light: motion +2.00 … +9.90 s after the tap (7.90 s, 33 changed frames of 405; largest change 62.3 % of the screen); picks [('25', '+3.95s'), ('mid', '+5.95s'), ('75', '+7.90s'), ('end', '+10.30s'), ('at3', '+5.00s'), ('at5', '+7.00s'), ('at7', '+9.00s'), ('at9', '+11.00s'), ('at11', '+13.00s')]; sheet 51 frames
SCENE birthday-birthday-light: SCENEAT header +4.00 s, scene +4.20 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 16.5 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE birthday-birthday-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-light (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY light: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY light: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:00 UTC
device date now: Fri Dec 18 20:48:45 UTC 2026
B-birthday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-light. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-light: „За теб“ after 5 swipes; HDR 'За теб': text 1845..1915 (h 70 px), next node top 1957 (gap 42 px)
REC an-worm-home-light (dev): FRAMES: 19 recorded frames (0.00–5.34 s) → 108 frames at 20 fps
MOTION worm-home-light: motion +1.45 … +4.05 s after the tap (2.60 s, 12 changed frames of 108; largest change 64.7 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.75s'), ('75', '+3.40s'), ('end', '+4.45s'), ('at0.8', '+2.25s'), ('at1.2', '+2.65s'), ('at1.8', '+3.25s'), ('at2.5', '+3.95s')]; sheet 23 frames
WORM-light after: HDR 'За теб': text 1617..1687 (h 70 px), next node top 1729 (gap 42 px)
## B-surprise-light. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-light (dev): FRAMES: 29 recorded frames (0.00–7.62 s) → 154 frames at 20 fps
MOTION worm-surprise-light: motion +1.65 … +7.25 s after the tap (5.60 s, 18 changed frames of 154; largest change 85.3 % of the screen); picks [('25', '+3.05s'), ('mid', '+4.45s'), ('75', '+5.85s'), ('end', '+7.35s'), ('at2', '+3.65s'), ('at3', '+4.65s'), ('at4', '+5.65s')]; sheet 28 frames
SURPRISE-light: text="Още една" text="Към книгата" 
## B-quiz-light. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-light (dev): FRAMES: 13 recorded frames (0.00–4.48 s) → 116 frames at 20 fps
MOTION quiz-q1-light: motion +1.40 … +2.60 s after the tap (1.20 s, 9 changed frames of 116; largest change 12.9 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.00s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
QUIZ-light q1: RIGHT (recording quiz-q1-light: kaval expected)
REC an-quiz-q2-light (dev): FRAMES: 15 recorded frames (0.00–4.14 s) → 85 frames at 20 fps
MOTION quiz-q2-light: motion +1.40 … +3.65 s after the tap (2.25 s, 9 changed frames of 85; largest change 19.9 % of the screen); picks [('25', '+1.95s'), ('mid', '+2.50s'), ('75', '+3.05s'), ('end', '+3.90s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 20 frames
QUIZ-light q2: WRONG (recording quiz-q2-light: jug expected)
REC an-quiz-q3-light (dev): FRAMES: 12 recorded frames (0.00–3.13 s) → 64 frames at 20 fps
MOTION quiz-q3-light: motion +1.35 … +2.60 s after the tap (1.25 s, 8 changed frames of 64; largest change 18.3 % of the screen); picks [('25', '+1.65s'), ('mid', '+1.95s'), ('75', '+2.25s'), ('end', '+2.85s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 17 frames
QUIZ-light q3: WRONG (recording quiz-q3-light: jug expected)
REC an-quiz-q4-light (dev): FRAMES: 12 recorded frames (0.00–3.13 s) → 66 frames at 20 fps
MOTION quiz-q4-light: motion +1.40 … +2.60 s after the tap (1.20 s, 8 changed frames of 66; largest change 20.9 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+2.95s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 20 frames
QUIZ-light q4: WRONG (recording quiz-q4-light: jug expected)
REC an-quiz-q5-light (dev): FRAMES: 12 recorded frames (0.00–3.10 s) → 64 frames at 20 fps
MOTION quiz-q5-light: motion +1.35 … +2.45 s after the tap (1.10 s, 7 changed frames of 64; largest change 21.1 % of the screen); picks [('25', '+1.60s'), ('mid', '+1.90s'), ('75', '+2.15s'), ('end', '+2.85s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 22 frames
QUIZ-light q5: WRONG (recording quiz-q5-light: jug expected)
REC an-quiz-result-partial-light (dev): FRAMES: 10 recorded frames (0.00–2.86 s) → 59 frames at 20 fps
MOTION quiz-result-partial-light: motion +1.70 … +2.45 s after the tap (0.75 s, 4 changed frames of 59; largest change 31.0 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.05s'), ('75', '+2.25s'), ('end', '+2.60s'), ('at0.8', '+2.50s'), ('at1.5', '+2.60s')]; sheet 15 frames
QUIZ-light result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-light answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
REC an-quiz-right-light (dev): FRAMES: 14 recorded frames (0.00–5.11 s) → 139 frames at 20 fps
MOTION quiz-right-light: motion +1.40 … +2.75 s after the tap (1.35 s, 9 changed frames of 139; largest change 12.9 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.05s'), ('75', '+2.40s'), ('end', '+3.15s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
QUIZ-light pass 2 q1: RIGHT
QUIZ-light pass 2 q2: RIGHT
QUIZ-light pass 2 q3: RIGHT
QUIZ-light pass 2 q4: RIGHT
QUIZ-light pass 2 q5: RIGHT
REC an-quiz-result-full-light (dev): FRAMES: 16 recorded frames (0.00–3.70 s) → 76 frames at 20 fps
MOTION quiz-result-full-light: motion +1.45 … +3.10 s after the tap (1.65 s, 10 changed frames of 76; largest change 25.3 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.25s'), ('75', '+2.65s'), ('end', '+3.45s'), ('at0.8', '+2.25s'), ('at1.5', '+2.95s'), ('at2.5', '+3.45s')]; sheet 21 frames
QUIZ-light result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-light: FATAL(any process)=0 of the app=0 ANR=0
## B-np-light. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-light (dev): FRAMES: 10 recorded frames (0.00–3.25 s) → 69 frames at 20 fps
MOTION np-press-light: motion +1.85 … +2.75 s after the tap (0.90 s, 5 changed frames of 69; largest change 73.7 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.30s'), ('75', '+2.50s'), ('end', '+3.10s'), ('at0.5', '+2.35s'), ('at1.0', '+2.85s'), ('at1.5', '+3.10s')]; sheet 20 frames
NP-light first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-light CACHED article reopened: page label after [ 1911 1932 1991 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-light (dev): FRAMES: 10 recorded frames (0.00–3.25 s) → 67 frames at 20 fps
MOTION np-cached-light: motion +2.05 … +2.85 s after the tap (0.80 s, 3 changed frames of 67; largest change 77.8 % of the screen); picks [('25', '+2.25s'), ('mid', '+2.45s'), ('75', '+2.65s'), ('end', '+3.00s')]; sheet 18 frames
NET the app's connections DROPPED (uid 10077): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-light (dev): FRAMES: 55 recorded frames (0.00–9.21 s) → 186 frames at 20 fps
MOTION np-press-slow-light: motion +1.95 … +8.85 s after the tap (6.90 s, 49 changed frames of 186; largest change 57.9 % of the screen); picks [('25', '+3.65s'), ('mid', '+5.40s'), ('75', '+7.10s'), ('end', '+8.95s'), ('at1', '+2.95s'), ('at2', '+3.95s'), ('at3', '+4.95s'), ('at5', '+6.95s'), ('at6', '+7.95s')]; sheet 31 frames
NP-light second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-light: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-light. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-light (dev): FRAMES: 71 recorded frames (0.00–11.97 s) → 242 frames at 20 fps
MOTION tl-light: motion +1.40 … +8.85 s after the tap (7.45 s, 43 changed frames of 242; largest change 25.0 % of the screen); picks [('25', '+3.25s'), ('mid', '+5.10s'), ('75', '+6.95s'), ('end', '+9.25s'), ('at0.9', '+2.30s'), ('at1.3', '+2.70s'), ('at2.2', '+3.60s')]; sheet 37 frames
TIMELINE-light jank (4 recorded swipes): frames 78, janky 77 (98.72%), p50 250ms, p90 300ms, p95 300ms, p99 300ms, slow UI thread 50
## B-join-light. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=0
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-light before: consent [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line absent
REC an-join-heart-light (dev): FRAMES: 30 recorded frames (0.00–8.58 s) → 182 frames at 20 fps
MOTION join-heart-light: motion +1.35 … +3.60 s after the tap (2.25 s, 14 changed frames of 182; largest change 14.9 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.45s'), ('75', '+3.00s'), ('end', '+4.00s'), ('at0.6', '+1.95s'), ('at1.2', '+2.55s'), ('at2', '+3.35s')]; sheet 33 frames
JOIN-light after the consent tap: consent [checkable=true checked=true bounds=[42,1261][1038,1525]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 0
JOIN-light consent unticked again: [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line hidden
JOIN-light: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-light. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-light: save @ 778 1958, the canvas on the screen [42 252 1038 1248]
REC an-emb-knot-light (dev): FRAMES: 23 recorded frames (0.00–6.61 s) → 136 frames at 20 fps
MOTION emb-knot-light: motion +1.90 … +3.75 s after the tap (1.85 s, 11 changed frames of 136; largest change 6.2 % of the screen); in the box 42 252 1038 1248: changes +2.20 … +5.85 s (9 changed frames, 3.65 s); picks [('25', '+2.35s'), ('mid', '+2.80s'), ('75', '+3.25s'), ('end', '+4.15s'), ('at0.4', '+2.30s'), ('at0.8', '+2.70s'), ('at1.2', '+3.10s'), ('at1.6', '+3.50s')]; sheet 24 frames
EMB-light after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-light: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-light. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-light (dev): FRAMES: 29 recorded frames (0.00–6.88 s) → 139 frames at 20 fps
MOTION onb-door-light: motion +2.05 … +6.50 s after the tap (4.45 s, 14 changed frames of 139; largest change 99.4 % of the screen); picks [('25', '+3.15s'), ('mid', '+4.25s'), ('75', '+5.35s'), ('end', '+6.60s'), ('at1', '+3.05s'), ('at2', '+4.05s'), ('at3', '+5.05s'), ('at4', '+6.05s')]; sheet 26 frames
ONB-light page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-light (dev): FRAMES: 13 recorded frames (0.00–3.91 s) → 80 frames at 20 fps
MOTION onb-book-light: motion +1.65 … +3.00 s after the tap (1.35 s, 8 changed frames of 80; largest change 16.1 % of the screen); picks [('25', '+1.95s'), ('mid', '+2.30s'), ('75', '+2.65s'), ('end', '+3.40s'), ('at0.6', '+2.25s'), ('at1.2', '+2.85s'), ('at2', '+3.65s')]; sheet 18 frames
ONB-light page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-light (dev): FRAMES: 12 recorded frames (0.00–4.33 s) → 88 frames at 20 fps
MOTION onb-horo-light: motion +2.20 … +4.05 s after the tap (1.85 s, 9 changed frames of 88; largest change 35.5 % of the screen); picks [('25', '+2.65s'), ('mid', '+3.10s'), ('75', '+3.55s'), ('end', '+4.05s'), ('at0.6', '+2.80s'), ('at1.2', '+3.40s'), ('at2', '+4.05s')]; sheet 17 frames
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 2 | Първи кадър: медиана 1266 мс, последен 1361 мс | Пълно показване: медиана 1576 мс, последно 1982 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 2" text="Първи кадър: медиана 1266 мс, последен 1361 мс" text="Пълно показване: медиана 1576 мс, последно 1982 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['5257', '6655', '7009', '7338', '7565', '7870', '8099', '8395', '8599', '8889', '9129', '9362', '9595', '9823', '10045', '10332', '10603', '10832', '11188', '12106', '12936', '16095', '16977']): 114 in 9 groups
      30  E/eglCodecCommon: glUtilsParamSize: unknow param #
      26  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      26  E/ResourceType: Style contains key with bad entry: #
      26  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=b#f-#a#-#d#-b#e#-a#cbb#c#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#f#b#-#b-#-#c#-b#d#c#d#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#da#a-#aef-#cc#-a#d#-d#c#d#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=db#a#efd-ac#-#cd#-b#d#-#da#c#ab#a, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ac#c-bb#d-#-#a-#ae#f#dbae, generation=#)
contact sheets: 33 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5257', '6655', '7009', '7338', '7565', '7870', '8099', '8395', '8599', '8889', '9129', '9362', '9595', '9823', '10045', '10332', '10603', '10832', '11188', '12106', '12936', '16095', '16977']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 54
   skipped-frames events=54 max=66 total=2173
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34bl_36x

```
part w34bl_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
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
first-install catalogue results after 3887 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## B0-light. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B-season-light. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:35 EET
TZ: Fri 2026-12-18 22:35:44 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026
REC an-season-autumn-light (emu): FRAMES: 284 recorded frames (0.00–20.02 s) → 401 frames at 20 fps
MOTION season-autumn-light: motion +0.30 … +5.55 s after the tap (5.25 s, 18 changed frames of 401; largest change 87.6 % of the screen); picks [('25', '+1.60s'), ('mid', '+2.90s'), ('75', '+4.20s'), ('end', '+5.95s'), ('at3', '+3.30s'), ('at5', '+5.30s'), ('at7', '+7.30s'), ('at9', '+9.30s'), ('at11', '+11.30s')]; sheet 52 frames
OWNER phone-light/01-season-autumn.jpg ← season-autumn-light-at9
SCENE season-autumn-light: SCENEAT header +9.20 s, scene +10.95 s, delay 1.75 s (expected ≥ 0.9 s); final scene ink 7.4 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-autumn-light colours: final frame, scene box: yellow 0.0 %, red 0.4 %, green 0.0 %
DATE season-autumn-light (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:00 UTC
device date now: Fri Dec 18 20:36:41 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:37 EET
TZ: Fri 2026-12-18 22:37:20 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026
REC an-season-winter-light (emu): FRAMES: 289 recorded frames (0.00–20.31 s) → 407 frames at 20 fps
MOTION season-winter-light: motion -0.10 … +4.70 s after the tap (4.80 s, 17 changed frames of 407; largest change 72.8 % of the screen); picks [('25', '+1.10s'), ('mid', '+2.30s'), ('75', '+3.50s'), ('end', '+5.10s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 51 frames
OWNER phone-light/02-season-winter.jpg ← season-winter-light-at9
SCENE season-winter-light: SCENEAT header +6.70 s, scene +6.90 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 11.9 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-winter-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-light (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк 
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:00 UTC
device date now: Fri Dec 18 20:38:17 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:38 EET
TZ: Fri 2026-12-18 22:38:54 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027
REC an-season-spring-light (emu): FRAMES: 298 recorded frames (0.00–20.45 s) → 410 frames at 20 fps
MOTION season-spring-light: motion -0.10 … +5.60 s after the tap (5.70 s, 18 changed frames of 410; largest change 79.8 % of the screen); picks [('25', '+1.30s'), ('mid', '+2.75s'), ('75', '+4.15s'), ('end', '+6.00s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 54 frames
OWNER phone-light/03-season-spring.jpg ← season-spring-light-at9
SCENE season-spring-light: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-spring-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 8.3 %
DATE season-spring-light (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-04-15 07:00 UTC
device date now: Fri Dec 18 20:39:50 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-season-light. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:40 EET
TZ: Fri 2026-12-18 22:40:27 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027
REC an-season-summer-light (emu): FRAMES: 284 recorded frames (0.00–20.06 s) → 402 frames at 20 fps
MOTION season-summer-light: motion +0.05 … +5.15 s after the tap (5.10 s, 15 changed frames of 402; largest change 90.6 % of the screen); picks [('25', '+1.30s'), ('mid', '+2.60s'), ('75', '+3.85s'), ('end', '+5.55s'), ('at3', '+3.05s'), ('at5', '+5.05s'), ('at7', '+7.05s'), ('at9', '+9.05s'), ('at11', '+11.05s')]; sheet 53 frames
OWNER phone-light/04-season-summer.jpg ← season-summer-light-at9
SCENE season-summer-light: SCENEAT header +10.25 s, scene +10.70 s, delay 0.45 s (expected ≥ 0.9 s); final scene ink 13.2 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-summer-light colours: final frame, scene box: yellow 3.5 %, red 0.0 %, green 4.7 %
DATE season-summer-light (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 20:41:25 UTC 2026
B-season-light: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-light. Home after a cold start on: 030310002027.00:tricolor 030110002027.00:martenitsa 050610002027.00:gergyovden 062410002027.00:enyovden 110110002026.00:enlighteners 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:42 EET
TZ: Fri 2026-12-18 22:42:04 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027
REC an-holiday-tricolor-light (emu): FRAMES: 281 recorded frames (0.00–19.99 s) → 401 frames at 20 fps
MOTION holiday-tricolor-light: motion -0.05 … +4.25 s after the tap (4.30 s, 15 changed frames of 401; largest change 88.8 % of the screen); picks [('25', '+1.00s'), ('mid', '+2.10s'), ('75', '+3.15s'), ('end', '+4.65s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
OWNER phone-light/1-holiday-tricolor.jpg ← holiday-tricolor-light-at9
SCENE holiday-tricolor-light: SCENEAT header +8.00 s, scene +8.40 s, delay 0.40 s (expected ≥ 0.9 s); final scene ink 23.8 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-tricolor-light colours: final frame, scene box: yellow 0.0 %, red 8.3 %, green 9.3 %
DATE holiday-tricolor-light (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Mon Mar  1 10:00:02 EET 2027
REC an-holiday-martenitsa-light (emu): FRAMES: 277 recorded frames (0.00–20.10 s) → 403 frames at 20 fps
MOTION holiday-martenitsa-light: motion -0.05 … +2.55 s after the tap (2.60 s, 9 changed frames of 403; largest change 40.3 % of the screen); picks [('25', '+0.60s'), ('mid', '+1.25s'), ('75', '+1.90s'), ('end', '+2.95s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
OWNER phone-light/1-holiday-martenitsa.jpg ← holiday-martenitsa-light-at9
SCENE holiday-martenitsa-light: SCENEAT header +8.70 s, scene +9.25 s, delay 0.55 s (expected ≥ 0.9 s); final scene ink 13.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-martenitsa-light colours: final frame, scene box: yellow 0.0 %, red 4.5 %, green 0.0 %
DATE holiday-martenitsa-light (2027-03-01 10:00 EET): greeting [text="Честита Баба Марта!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честита Баба Марта!" text="Първа пролет! Закичи се с мартеница за здраве и късмет." text="Имен ден: Евдокия, Марта и Мартин" content-desc="Изпрати честитка" content-desc="Скрий поз
device date now: Thu May  6 10:00:02 EEST 2027
REC an-holiday-gergyovden-light (emu): FRAMES: 287 recorded frames (0.00–20.07 s) → 402 frames at 20 fps
MOTION holiday-gergyovden-light: motion +0.05 … +4.85 s after the tap (4.80 s, 17 changed frames of 402; largest change 85.4 % of the screen); picks [('25', '+1.25s'), ('mid', '+2.45s'), ('75', '+3.65s'), ('end', '+5.25s'), ('at3', '+3.05s'), ('at5', '+5.05s'), ('at7', '+7.05s'), ('at9', '+9.05s'), ('at11', '+11.05s')]; sheet 54 frames
SCENE holiday-gergyovden-light: SCENEAT header +8.95 s, scene +9.65 s, delay 0.70 s (expected ≥ 0.9 s); final scene ink 13.8 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-gergyovden-light colours: final frame, scene box: yellow 0.0 %, red 0.1 %, green 6.7 %
DATE holiday-gergyovden-light (2027-05-06 10:00 EEST): greeting [text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка и Генчо" text="Всички имена (18)" content-desc="Изп
device date now: Thu Jun 24 10:00:02 EEST 2027
REC an-holiday-enyovden-light (emu): FRAMES: 285 recorded frames (0.00–20.07 s) → 402 frames at 20 fps
MOTION holiday-enyovden-light: motion -0.10 … +5.75 s after the tap (5.85 s, 20 changed frames of 402; largest change 89.1 % of the screen); picks [('25', '+1.35s'), ('mid', '+2.80s'), ('75', '+4.25s'), ('end', '+6.15s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 54 frames
SCENE holiday-enyovden-light: SCENEAT header +7.50 s, scene +7.65 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 15.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-enyovden-light colours: final frame, scene box: yellow 0.0 %, red 0.7 %, green 7.9 %
DATE holiday-enyovden-light (2027-06-24 10:00 EEST): greeting [text="Честит Еньовден!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Еньовден!" text="Днес билките са най-лековити, а утринната роса носи здраве." text="Имен ден: Еньо, Енчо, Яна, Янко, Деян и Деница" text="Всички имена (32)" content-desc="Из
device date now: Sun Nov  1 10:00:02 EET 2026
REC an-holiday-enlighteners-light (emu): FRAMES: 287 recorded frames (0.00–20.22 s) → 405 frames at 20 fps
MOTION holiday-enlighteners-light: motion -0.10 … +4.25 s after the tap (4.35 s, 19 changed frames of 405; largest change 75.0 % of the screen); picks [('25', '+0.95s'), ('mid', '+2.05s'), ('75', '+3.15s'), ('end', '+4.65s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 50 frames
SCENE holiday-enlighteners-light: SCENEAT header +9.70 s, scene +10.05 s, delay 0.35 s (expected ≥ 0.9 s); final scene ink 9.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-enlighteners-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-light (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
device date now: Sun Dec  6 10:00:02 EET 2026
REC an-holiday-nikulden-light (emu): FRAMES: 279 recorded frames (0.00–19.88 s) → 398 frames at 20 fps
MOTION holiday-nikulden-light: motion +0.00 … +4.45 s after the tap (4.45 s, 17 changed frames of 398; largest change 83.5 % of the screen); picks [('25', '+1.10s'), ('mid', '+2.20s'), ('75', '+3.30s'), ('end', '+4.85s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 50 frames
SCENE holiday-nikulden-light: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-nikulden-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-light (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:00 UTC
device date now: Fri Dec 18 20:47:19 UTC 2026
B-holiday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-light. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:47 EET
TZ: Fri 2026-12-18 22:47:56 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-light (emu): FRAMES: 268 recorded frames (0.00–20.01 s) → 401 frames at 20 fps
MOTION birthday-birthday-light: motion -0.05 … +4.95 s after the tap (5.00 s, 16 changed frames of 401; largest change 83.5 % of the screen); picks [('25', '+1.20s'), ('mid', '+2.45s'), ('75', '+3.70s'), ('end', '+5.35s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 52 frames
OWNER phone-light/2-birthday.jpg ← birthday-birthday-light-at11
SCENE birthday-birthday-light: SCENEAT header +7.45 s, scene +7.60 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 15.9 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE birthday-birthday-light colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-light (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY light: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY light: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 20:48:59 UTC 2026
B-birthday-light: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-light. Home after a cold start on: 050610002040.00:easter-on-gergyovden-2040 (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:49 EET
TZ: Fri 2026-12-18 22:49:36 EET; persist.sys.timezone Europe/Sofia
device date now: Sun May  6 10:00:02 EEST 2040
REC an-holiday-easter-on-gergyovden-2040-light (emu): FRAMES: 288 recorded frames (0.00–20.17 s) → 404 frames at 20 fps
MOTION holiday-easter-on-gergyovden-2040-light: motion +0.25 … +4.35 s after the tap (4.10 s, 14 changed frames of 404; largest change 89.8 % of the screen); picks [('25', '+1.25s'), ('mid', '+2.30s'), ('75', '+3.30s'), ('end', '+4.75s'), ('at3', '+3.25s'), ('at5', '+5.25s'), ('at7', '+7.25s'), ('at9', '+9.25s'), ('at11', '+11.25s')]; sheet 53 frames
SCENE holiday-easter-on-gergyovden-2040-light: SCENEAT header +8.30 s, scene +8.70 s, delay 0.40 s (expected ≥ 0.9 s); final scene ink 28.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-easter-on-gergyovden-2040-light colours: final frame, scene box: yellow 0.0 %, red 18.2 %, green 0.0 %
DATE holiday-easter-on-gergyovden-2040-light (2040-05-06 10:00 EEST): greeting [text="Христос воскресе!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Христос воскресе!" text="Воистина воскресе! Честит Великден на всички!" text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка, Генчо, Велико, Велика, Величко, Величка и Велин" text="
timezone → Etc/UTC: prop Etc/UTC; device Sun 2040-05-06 07:00 UTC
device date now: Fri Dec 18 20:50:33 UTC 2026
B-holiday-light: FATAL(any process)=0 of the app=0 ANR=0
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:51 EET
TZ: Fri 2026-12-18 22:51:09 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar 17 10:00:02 EET 2027
ONTHISDAY 17.03.2027 (light): „На този ден“ SHOWN (expected)
timezone → Etc/UTC: prop Etc/UTC; device Wed 2027-03-17 08:00 UTC
device date now: Fri Dec 18 20:51:56 UTC 2026
## B-worm-light. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-light: „За теб“ after 5 swipes; HDR 'За теб': text 1684..1754 (h 70 px), next node top 1796 (gap 42 px)
REC an-worm-home-light (emu): FRAMES: 95 recorded frames (0.00–8.30 s) → 167 frames at 20 fps
MOTION worm-home-light: motion +0.20 … +7.90 s after the tap (7.70 s, 24 changed frames of 167; largest change 6.7 % of the screen); picks [('25', '+2.10s'), ('mid', '+4.05s'), ('75', '+5.95s'), ('end', '+8.00s'), ('at0.8', '+1.00s'), ('at1.2', '+1.40s'), ('at1.8', '+2.00s'), ('at2.5', '+2.70s')]; sheet 29 frames
OWNER phone-light/47-bookworm-home.jpg ← worm-home-light-at1.8
WORM-light after: HDR 'За теб': not on the screen
## B-surprise-light. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-light (emu): FRAMES: 140 recorded frames (0.00–10.06 s) → 202 frames at 20 fps
MOTION worm-surprise-light: motion +2.95 … +9.75 s after the tap (6.80 s, 15 changed frames of 202; largest change 88.8 % of the screen); picks [('25', '+4.65s'), ('mid', '+6.35s'), ('75', '+8.05s'), ('end', '+9.75s'), ('at2', '+4.95s'), ('at3', '+5.95s'), ('at4', '+6.95s')]; sheet 33 frames
SURPRISE-light: text="Още една" text="Към книгата" 
## B-quiz-light. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-light (emu): FRAMES: 135 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q1-light: motion +1.35 … +2.85 s after the tap (1.50 s, 9 changed frames of 124; largest change 12.6 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.10s'), ('75', '+2.45s'), ('end', '+3.25s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 25 frames
OWNER phone-light/quiz-q1.jpg ← quiz-q1-light-at0.5
QUIZ-light q1: RIGHT (recording quiz-q1-light: kaval expected)
REC an-quiz-q2-light (emu): FRAMES: 133 recorded frames (0.01–6.20 s) → 125 frames at 20 fps
MOTION quiz-q2-light: motion +1.45 … +2.81 s after the tap (1.35 s, 7 changed frames of 125; largest change 19.7 % of the screen); picks [('25', '+1.76s'), ('mid', '+2.10s'), ('75', '+2.46s'), ('end', '+3.21s'), ('at0.5', '+1.95s'), ('at1.0', '+2.46s')]; sheet 24 frames
OWNER phone-light/quiz-q2.jpg ← quiz-q2-light-at0.5
QUIZ-light q2: WRONG (recording quiz-q2-light: jug expected)
REC an-quiz-q3-light (emu): FRAMES: 133 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q3-light: motion +1.45 … +2.55 s after the tap (1.10 s, 6 changed frames of 124; largest change 18.4 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.25s'), ('end', '+2.95s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 28 frames
OWNER phone-light/quiz-q3.jpg ← quiz-q3-light-at0.5
QUIZ-light q3: WRONG (recording quiz-q3-light: jug expected)
REC an-quiz-q4-light (emu): FRAMES: 134 recorded frames (0.00–6.15 s) → 124 frames at 20 fps
MOTION quiz-q4-light: motion +1.45 … +2.75 s after the tap (1.30 s, 7 changed frames of 124; largest change 20.6 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.40s'), ('end', '+3.15s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 24 frames
OWNER phone-light/quiz-q4.jpg ← quiz-q4-light-at0.5
QUIZ-light q4: WRONG (recording quiz-q4-light: jug expected)
REC an-quiz-q5-light (emu): FRAMES: 135 recorded frames (0.00–6.17 s) → 124 frames at 20 fps
MOTION quiz-q5-light: motion +1.45 … +2.60 s after the tap (1.15 s, 6 changed frames of 124; largest change 20.9 % of the screen); picks [('25', '+1.70s'), ('mid', '+2.00s'), ('75', '+2.30s'), ('end', '+3.00s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 29 frames
OWNER phone-light/quiz-q5.jpg ← quiz-q5-light-at0.5
QUIZ-light q5: WRONG (recording quiz-q5-light: jug expected)
REC an-quiz-result-partial-light (emu): FRAMES: 212 recorded frames (0.00–9.24 s) → 186 frames at 20 fps
MOTION quiz-result-partial-light: motion +1.95 … +2.90 s after the tap (0.95 s, 3 changed frames of 186; largest change 30.7 % of the screen); picks [('25', '+2.15s'), ('mid', '+2.40s'), ('75', '+2.65s'), ('end', '+3.30s'), ('at0.8', '+2.75s'), ('at1.5', '+3.45s')]; sheet 33 frames
QUIZ-light result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-light answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
QUIZ-light pass 2 q1: RIGHT
QUIZ-light pass 2 q2: RIGHT
QUIZ-light pass 2 q3: RIGHT
QUIZ-light pass 2 q4: RIGHT
QUIZ-light pass 2 q5: RIGHT
REC an-quiz-result-full-light (emu): FRAMES: 238 recorded frames (0.00–10.26 s) → 206 frames at 20 fps
MOTION quiz-result-full-light: motion +1.45 … +2.90 s after the tap (1.45 s, 7 changed frames of 206; largest change 25.3 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.15s'), ('75', '+2.50s'), ('end', '+3.30s'), ('at0.8', '+2.25s'), ('at1.5', '+2.95s'), ('at2.5', '+3.95s')]; sheet 33 frames
OWNER phone-light/42-quiz-wreath-gold.jpg ← quiz-result-full-light-end
QUIZ-light result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-light: FATAL(any process)=0 of the app=0 ANR=0
## B-np-light. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-light (emu): FRAMES: 280 recorded frames (0.00–12.39 s) → 249 frames at 20 fps
MOTION np-press-light: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 249; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at0.5', '+0.95s'), ('at1.0', '+1.45s'), ('at1.5', '+1.95s')]; sheet 33 frames
OWNER phone-light/43-newspaper-press.jpg ← np-press-light-at0.5
NP-light first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-light CACHED article reopened: page label after [ 2714 2792 2788 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-light (emu): FRAMES: 131 recorded frames (0.00–6.17 s) → 124 frames at 20 fps
MOTION np-cached-light: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 124; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s')]; sheet 21 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-light (emu): FRAMES: 284 recorded frames (0.00–14.36 s) → 288 frames at 20 fps
MOTION np-press-slow-light: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 288; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at1', '+1.45s'), ('at2', '+2.45s'), ('at3', '+3.45s'), ('at5', '+5.45s'), ('at6', '+6.45s')]; sheet 37 frames
NP-light second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-light: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-light. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-light (emu): FRAMES: 198 recorded frames (0.00–12.16 s) → 244 frames at 20 fps
MOTION tl-light: motion +1.50 … +8.70 s after the tap (7.20 s, 28 changed frames of 244; largest change 24.3 % of the screen); picks [('25', '+3.30s'), ('mid', '+5.10s'), ('75', '+6.90s'), ('end', '+9.10s'), ('at0.9', '+2.40s'), ('at1.3', '+2.80s'), ('at2.2', '+3.70s')]; sheet 36 frames
OWNER phone-light/44-timeline-quill.jpg ← tl-light-at1.3
TIMELINE-light jank (4 recorded swipes): frames 53, janky 53 (100.00%), p50 400ms, p90 500ms, p95 550ms, p99 600ms, slow UI thread 32
## B-join-light. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-light before: consent [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line absent
REC an-join-heart-light (emu): FRAMES: 186 recorded frames (0.00–9.23 s) → 185 frames at 20 fps
MOTION join-heart-light: motion +1.45 … +4.70 s after the tap (3.25 s, 12 changed frames of 185; largest change 19.5 % of the screen); picks [('25', '+2.25s'), ('mid', '+3.05s'), ('75', '+3.85s'), ('end', '+5.10s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.45s')]; sheet 32 frames
OWNER phone-light/45-join-heart.jpg ← join-heart-light-at1.2
JOIN-light after the consent tap: consent [checkable=true checked=true bounds=[42,1324][1038,1588]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-light consent unticked again: [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line hidden
JOIN-light: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-light. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-light: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-light (emu): FRAMES: 153 recorded frames (0.00–8.25 s) → 166 frames at 20 fps
MOTION emb-knot-light: motion +1.95 … +3.60 s after the tap (1.65 s, 9 changed frames of 166; largest change 9.7 % of the screen); in the box 42 317 1038 1313: changes +2.15 … +5.65 s (8 changed frames, 3.50 s); picks [('25', '+2.35s'), ('mid', '+2.75s'), ('75', '+3.15s'), ('end', '+4.00s'), ('at0.4', '+2.35s'), ('at0.8', '+2.75s'), ('at1.2', '+3.15s'), ('at1.6', '+3.55s')]; sheet 30 frames
OWNER phone-light/46-embroidery-knot.jpg ← emb-knot-light-at0.8
EMB-light after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-light: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-light. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-light (emu): FRAMES: 169 recorded frames (0.00–12.14 s) → 244 frames at 20 fps
MOTION onb-door-light: motion +0.00 … +4.85 s after the tap (4.85 s, 15 changed frames of 244; largest change 75.5 % of the screen); picks [('25', '+1.20s'), ('mid', '+2.40s'), ('75', '+3.60s'), ('end', '+5.25s'), ('at1', '+1.00s'), ('at2', '+2.00s'), ('at3', '+3.00s'), ('at4', '+4.00s')]; sheet 36 frames
OWNER phone-light/30-onboarding-door.jpg ← onb-door-light-at2
ONB-light page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-light (emu): FRAMES: 168 recorded frames (0.00–8.24 s) → 166 frames at 20 fps
MOTION onb-book-light: motion +1.85 … +3.60 s after the tap (1.75 s, 8 changed frames of 166; largest change 15.9 % of the screen); picks [('25', '+2.25s'), ('mid', '+2.70s'), ('75', '+3.15s'), ('end', '+4.00s'), ('at0.6', '+2.45s'), ('at1.2', '+3.05s'), ('at2', '+3.85s')]; sheet 30 frames
OWNER phone-light/31-onboarding-book.jpg ← onb-book-light-at1.2
ONB-light page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-light (emu): FRAMES: 158 recorded frames (0.00–8.24 s) → 166 frames at 20 fps
MOTION onb-horo-light: motion +2.50 … +4.40 s after the tap (1.90 s, 7 changed frames of 166; largest change 32.1 % of the screen); picks [('25', '+2.95s'), ('mid', '+3.45s'), ('75', '+3.90s'), ('end', '+4.80s'), ('at0.6', '+3.10s'), ('at1.2', '+3.70s'), ('at2', '+4.50s')]; sheet 27 frames
OWNER phone-light/32-onboarding-horo.jpg ← onb-horo-light-at1.2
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2644 мс, последен 2360 мс | Пълно показване: медиана 2867 мс, последно 2806 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2644 мс, последен 2360 мс" text="Пълно показване: медиана 2867 мс, последно 2806 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4284', '5692', '6093', '6466', '6774', '7063', '7438', '7731', '8071', '8399', '8687', '8957', '9197', '9424', '9648', '9875', '10169', '10435', '10742', '11009', '11274', '11549', '11903', '12789', '13443', '15965', '16533']): 2758 in 63 groups
     824  W/Codec2Client: query -- param skipped: index = #.
     587  W/ColorUtils: expected specified color aspects (#:#:#:#)
     248  W/HWUI: Image decoding logging dropped!
     206  E/MediaCodec: Media Quality Service not found.
     206  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     206  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      59  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      40  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      40  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      40  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      40  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      40  W/HWUI: Unknown dataspace #
      40  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      40  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      40  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       5  W/g.chyavorec.app: Suspending all threads took: #.#ms
       5  W/AMessage: failed to deliver message as target handler # is gone.
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#abf#c
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@f#d#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#d#ab#
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#b#aabd
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@e#f#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@bc#f#c#
       2  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#b#e-#-#c#-a#-#d#f#f#f#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#-#a#-#da#-#b#-#c#c#c#db, generation=#)
contact sheets: 33 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4284', '5692', '6093', '6466', '6774', '7063', '7438', '7731', '8071', '8399', '8687', '8957', '9197', '9424', '9648', '9875', '10169', '10435', '10742', '11009', '11274', '11549', '11903', '12789', '13443', '15965', '16533']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 158
   skipped-frames events=158 max=179 total=8470
== Davey: 429
   davey events=429 max=3346ms median=899ms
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
part w34bn_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15700 MB RAM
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
first-install catalogue results after 4721 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## B0-night. Every wave 34 animation of the release build (guest), 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0
## B-season-night. Home after a cold start on: 111810002026.00:autumn (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:35 EET
TZ: Fri 2026-12-18 22:35:43 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Nov 18 10:00:02 EET 2026
REC an-season-autumn-night (emu): FRAMES: 275 recorded frames (0.00–20.06 s) → 402 frames at 20 fps
MOTION season-autumn-night: motion +0.05 … +5.35 s after the tap (5.30 s, 18 changed frames of 402; largest change 77.0 % of the screen); picks [('25', '+1.35s'), ('mid', '+2.70s'), ('75', '+4.00s'), ('end', '+5.75s'), ('at3', '+3.05s'), ('at5', '+5.05s'), ('at7', '+7.05s'), ('at9', '+9.05s'), ('at11', '+11.05s')]; sheet 53 frames
SCENE season-autumn-night: SCENEAT header +9.00 s, scene +11.40 s, delay 2.40 s (expected ≥ 0.9 s); final scene ink 7.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-autumn-night colours: final frame, scene box: yellow 0.0 %, red 0.3 %, green 0.0 %
DATE season-autumn-night (2026-11-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2026-11-18 08:00 UTC
device date now: Fri Dec 18 20:36:42 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-season-night. Home after a cold start on: 121810002026.00:winter (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:37 EET
TZ: Fri 2026-12-18 22:37:18 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026
REC an-season-winter-night (emu): FRAMES: 283 recorded frames (0.00–20.34 s) → 408 frames at 20 fps
MOTION season-winter-night: motion -0.05 … +3.90 s after the tap (3.95 s, 16 changed frames of 408; largest change 83.8 % of the screen); picks [('25', '+0.90s'), ('mid', '+1.90s'), ('75', '+2.90s'), ('end', '+4.30s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 52 frames
OWNER phone-night/02-season-winter.jpg ← season-winter-night-at9
SCENE season-winter-night: SCENEAT header +7.85 s, scene +8.20 s, delay 0.35 s (expected ≥ 0.9 s); final scene ink 12.0 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-winter-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-night (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк 
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 08:00 UTC
device date now: Fri Dec 18 20:38:15 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-season-night. Home after a cold start on: 041510002027.00:spring (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:38 EET
TZ: Fri 2026-12-18 22:38:52 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027
REC an-season-spring-night (emu): FRAMES: 289 recorded frames (0.00–20.40 s) → 409 frames at 20 fps
MOTION season-spring-night: motion +0.00 … +6.35 s after the tap (6.35 s, 23 changed frames of 409; largest change 89.5 % of the screen); picks [('25', '+1.55s'), ('mid', '+3.15s'), ('75', '+4.75s'), ('end', '+6.75s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 53 frames
SCENE season-spring-night: SCENEAT header +10.20 s, scene +12.40 s, delay 2.20 s (expected ≥ 0.9 s); final scene ink 10.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-spring-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 8.1 %
DATE season-spring-night (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-04-15 07:00 UTC
device date now: Fri Dec 18 20:39:50 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-season-night. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:40 EET
TZ: Fri 2026-12-18 22:40:27 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027
REC an-season-summer-night (emu): FRAMES: 279 recorded frames (0.00–20.00 s) → 401 frames at 20 fps
MOTION season-summer-night: motion +0.00 … +4.75 s after the tap (4.75 s, 15 changed frames of 401; largest change 89.4 % of the screen); picks [('25', '+1.15s'), ('mid', '+2.35s'), ('75', '+3.55s'), ('end', '+5.15s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 51 frames
OWNER phone-night/04-season-summer.jpg ← season-summer-night-at9
SCENE season-summer-night: SCENEAT header +7.75 s, scene +10.15 s, delay 2.40 s (expected ≥ 0.9 s); final scene ink 13.2 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-summer-night colours: final frame, scene box: yellow 3.4 %, red 0.0 %, green 4.5 %
DATE season-summer-night (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 20:41:25 UTC 2026
B-season-night: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-night. Home after a cold start on: 030310002027.00:tricolor 120610002026.00:nikulden (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:42 EET
TZ: Fri 2026-12-18 22:42:03 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027
REC an-holiday-tricolor-night (emu): FRAMES: 279 recorded frames (0.00–19.84 s) → 398 frames at 20 fps
MOTION holiday-tricolor-night: motion +0.35 … +4.15 s after the tap (3.80 s, 17 changed frames of 398; largest change 85.4 % of the screen); picks [('25', '+1.30s'), ('mid', '+2.25s'), ('75', '+3.20s'), ('end', '+4.55s'), ('at3', '+3.35s'), ('at5', '+5.35s'), ('at7', '+7.35s'), ('at9', '+9.35s'), ('at11', '+11.35s')]; sheet 51 frames
OWNER phone-night/1-holiday-tricolor.jpg ← holiday-tricolor-night-at9
SCENE holiday-tricolor-night: SCENEAT header +8.10 s, scene +11.95 s, delay 3.85 s (expected ≥ 0.9 s); final scene ink 23.7 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-tricolor-night colours: final frame, scene box: yellow 0.0 %, red 8.3 %, green 9.2 %
DATE holiday-tricolor-night (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
device date now: Sun Dec  6 10:00:02 EET 2026
REC an-holiday-nikulden-night (emu): FRAMES: 285 recorded frames (0.00–20.40 s) → 409 frames at 20 fps
MOTION holiday-nikulden-night: motion +0.15 … +1.85 s after the tap (1.70 s, 7 changed frames of 409; largest change 7.8 % of the screen); picks [('25', '+0.55s'), ('mid', '+1.00s'), ('75', '+1.40s'), ('end', '+2.25s'), ('at3', '+3.15s'), ('at5', '+5.15s'), ('at7', '+7.15s'), ('at9', '+9.15s'), ('at11', '+11.15s')]; sheet 53 frames
SCENE holiday-nikulden-night: SCENEAT header +9.60 s, scene +10.35 s, delay 0.75 s (expected ≥ 0.9 s); final scene ink 18.5 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-nikulden-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-nikulden-night (2026-12-06 10:00 EET): greeting [text="Честит Никулден!" text="Ден на рибарите и моряците." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Никулден!" text="Ден на рибарите и моряците." text="Имен ден: Никола, Николай, Николина, Нина и Никол" text="Всички имена (12)" content-desc="Изпрати честитка" 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-06 08:00 UTC
device date now: Fri Dec 18 20:43:53 UTC 2026
B-holiday-night: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-night. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:44 EET
TZ: Fri 2026-12-18 22:44:31 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-night (emu): FRAMES: 285 recorded frames (0.00–19.91 s) → 399 frames at 20 fps
MOTION birthday-birthday-night: motion +0.00 … +1.30 s after the tap (1.30 s, 6 changed frames of 399; largest change 9.0 % of the screen); picks [('25', '+0.30s'), ('mid', '+0.65s'), ('75', '+0.95s'), ('end', '+1.70s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 51 frames
OWNER phone-night/2-birthday.jpg ← birthday-birthday-night-at11
SCENE birthday-birthday-night: SCENEAT header +9.35 s, scene +9.70 s, delay 0.35 s (expected ≥ 0.9 s); final scene ink 15.7 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE birthday-birthday-night colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-night (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY night: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY night: „На този ден“ hidden (expected)
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 20:45:35 UTC 2026
B-birthday-night: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-night. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-night: „За теб“ after 5 swipes; HDR 'За теб': text 1720..1790 (h 70 px), next node top 1832 (gap 42 px)
REC an-worm-home-night (emu): FRAMES: 88 recorded frames (0.00–7.79 s) → 157 frames at 20 fps
MOTION worm-home-night: motion -0.05 … +7.50 s after the tap (7.55 s, 23 changed frames of 157; largest change 7.8 % of the screen); picks [('25', '+1.80s'), ('mid', '+3.70s'), ('75', '+5.60s'), ('end', '+7.50s'), ('at0.8', '+0.75s'), ('at1.2', '+1.15s'), ('at1.8', '+1.75s'), ('at2.5', '+2.45s')]; sheet 27 frames
WORM-night after: HDR 'За теб': not on the screen
## B-surprise-night. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-night (emu): FRAMES: 142 recorded frames (0.00–10.19 s) → 205 frames at 20 fps
MOTION worm-surprise-night: motion +0.05 … +0.05 s after the tap (0.00 s, 1 changed frames of 205; largest change 0.0 % of the screen); picks [('25', '+0.05s'), ('mid', '+0.05s'), ('75', '+0.05s'), ('end', '+0.45s'), ('at2', '+2.05s'), ('at3', '+3.05s'), ('at4', '+4.05s')]; sheet 28 frames
SURPRISE-night: text="Още една" text="Към книгата" 
## B-quiz-night. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-night (emu): FRAMES: 135 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q1-night: motion +1.40 … +2.80 s after the tap (1.40 s, 9 changed frames of 124; largest change 12.9 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.45s'), ('end', '+3.20s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 24 frames
OWNER phone-night/quiz-q1.jpg ← quiz-q1-night-at0.5
QUIZ-night q1: RIGHT (recording quiz-q1-night: kaval expected)
REC an-quiz-q2-night (emu): FRAMES: 134 recorded frames (0.00–6.18 s) → 125 frames at 20 fps
MOTION quiz-q2-night: motion +1.50 … +2.70 s after the tap (1.20 s, 7 changed frames of 125; largest change 19.7 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.10s'), ('75', '+2.40s'), ('end', '+3.10s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 26 frames
OWNER phone-night/quiz-q2.jpg ← quiz-q2-night-at0.5
QUIZ-night q2: WRONG (recording quiz-q2-night: jug expected)
REC an-quiz-q3-night (emu): FRAMES: 136 recorded frames (0.00–6.19 s) → 125 frames at 20 fps
MOTION quiz-q3-night: motion +1.45 … +2.90 s after the tap (1.45 s, 7 changed frames of 125; largest change 18.4 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.15s'), ('75', '+2.50s'), ('end', '+3.30s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 25 frames
OWNER phone-night/quiz-q3.jpg ← quiz-q3-night-at0.5
QUIZ-night q3: WRONG (recording quiz-q3-night: jug expected)
REC an-quiz-q4-night (emu): FRAMES: 133 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q4-night: motion +1.45 … +2.50 s after the tap (1.05 s, 6 changed frames of 124; largest change 20.8 % of the screen); picks [('25', '+1.70s'), ('mid', '+1.95s'), ('75', '+2.20s'), ('end', '+2.90s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 28 frames
OWNER phone-night/quiz-q4.jpg ← quiz-q4-night-at0.5
QUIZ-night q4: WRONG (recording quiz-q4-night: jug expected)
REC an-quiz-q5-night (emu): FRAMES: 132 recorded frames (0.00–6.15 s) → 124 frames at 20 fps
MOTION quiz-q5-night: motion +1.45 … +2.95 s after the tap (1.50 s, 7 changed frames of 124; largest change 21.1 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.20s'), ('75', '+2.55s'), ('end', '+3.35s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 25 frames
OWNER phone-night/quiz-q5.jpg ← quiz-q5-night-at0.5
QUIZ-night q5: WRONG (recording quiz-q5-night: jug expected)
REC an-quiz-result-partial-night (emu): FRAMES: 215 recorded frames (0.00–9.24 s) → 186 frames at 20 fps
MOTION quiz-result-partial-night: motion +1.45 … +2.40 s after the tap (0.95 s, 4 changed frames of 186; largest change 30.2 % of the screen); picks [('25', '+1.65s'), ('mid', '+1.90s'), ('75', '+2.15s'), ('end', '+2.80s'), ('at0.8', '+2.25s'), ('at1.5', '+2.95s')]; sheet 33 frames
QUIZ-night result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-night answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
QUIZ-night pass 2 q1: RIGHT
QUIZ-night pass 2 q2: RIGHT
QUIZ-night pass 2 q3: RIGHT
QUIZ-night pass 2 q4: RIGHT
QUIZ-night pass 2 q5: RIGHT
REC an-quiz-result-full-night (emu): FRAMES: 235 recorded frames (0.00–10.26 s) → 206 frames at 20 fps
MOTION quiz-result-full-night: motion +1.50 … +3.00 s after the tap (1.50 s, 8 changed frames of 206; largest change 25.0 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.25s'), ('75', '+2.60s'), ('end', '+3.40s'), ('at0.8', '+2.30s'), ('at1.5', '+3.00s'), ('at2.5', '+4.00s')]; sheet 32 frames
QUIZ-night result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-night: FATAL(any process)=0 of the app=0 ANR=0
## B-np-night. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-night (emu): FRAMES: 270 recorded frames (0.00–12.33 s) → 247 frames at 20 fps
MOTION np-press-night: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 247; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at0.5', '+0.95s'), ('at1.0', '+1.45s'), ('at1.5', '+1.95s')]; sheet 33 frames
NP-night first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
NP-night CACHED article reopened: page label after [ 2703 2701 2939 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-night (emu): FRAMES: 131 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION np-cached-night: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 125; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s')]; sheet 21 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-night (emu): FRAMES: 289 recorded frames (0.00–14.45 s) → 290 frames at 20 fps
MOTION np-press-slow-night: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 290; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at1', '+1.45s'), ('at2', '+2.45s'), ('at3', '+3.45s'), ('at5', '+5.45s'), ('at6', '+6.45s')]; sheet 37 frames
NP-night second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-night: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-night. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-night (emu): FRAMES: 199 recorded frames (0.00–12.18 s) → 244 frames at 20 fps
MOTION tl-night: motion +1.40 … +9.35 s after the tap (7.95 s, 35 changed frames of 244; largest change 21.6 % of the screen); picks [('25', '+3.35s'), ('mid', '+5.35s'), ('75', '+7.35s'), ('end', '+9.75s'), ('at0.9', '+2.30s'), ('at1.3', '+2.70s'), ('at2.2', '+3.60s')]; sheet 35 frames
OWNER phone-night/44-timeline-quill.jpg ← tl-night-at1.3
TIMELINE-night jank (4 recorded swipes): frames 54, janky 54 (100.00%), p50 400ms, p90 500ms, p95 550ms, p99 600ms, slow UI thread 42
## B-join-night. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-night before: consent [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line absent
REC an-join-heart-night (emu): FRAMES: 191 recorded frames (0.00–9.25 s) → 186 frames at 20 fps
MOTION join-heart-night: motion +1.45 … +3.90 s after the tap (2.45 s, 11 changed frames of 186; largest change 19.8 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.65s'), ('75', '+3.25s'), ('end', '+4.30s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.45s')]; sheet 31 frames
OWNER phone-night/45-join-heart.jpg ← join-heart-night-at1.2
JOIN-night after the consent tap: consent [checkable=true checked=true bounds=[42,1445][1038,1709]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-night consent unticked again: [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line hidden
JOIN-night: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-night. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-night: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-night (emu): FRAMES: 161 recorded frames (0.00–8.23 s) → 165 frames at 20 fps
MOTION emb-knot-night: motion +1.85 … +3.35 s after the tap (1.50 s, 7 changed frames of 165; largest change 9.7 % of the screen); in the box 42 317 1038 1313: changes +2.05 … +5.40 s (7 changed frames, 3.35 s); picks [('25', '+2.20s'), ('mid', '+2.60s'), ('75', '+2.95s'), ('end', '+3.75s'), ('at0.4', '+2.25s'), ('at0.8', '+2.65s'), ('at1.2', '+3.05s'), ('at1.6', '+3.45s')]; sheet 29 frames
EMB-night after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-night: FATAL(any process)=0 of the app=0 ANR=0
## B0-nightdark. Нощ in the dark theme: a season, a holiday, the quiz, the join heart, the knot
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG nightdark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## B-season-nightdark. Home after a cold start on: 121810002026.00:winter 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 23:00 EET
TZ: Fri 2026-12-18 23:00:05 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 10:00:02 EET 2026
REC an-season-winter-nightdark (emu): FRAMES: 286 recorded frames (0.00–20.38 s) → 408 frames at 20 fps
MOTION season-winter-nightdark: motion +0.45 … +3.15 s after the tap (2.70 s, 11 changed frames of 408; largest change 30.2 % of the screen); picks [('25', '+1.10s'), ('mid', '+1.80s'), ('75', '+2.45s'), ('end', '+3.55s'), ('at3', '+3.45s'), ('at5', '+5.45s'), ('at7', '+7.45s'), ('at9', '+9.45s'), ('at11', '+11.45s')]; sheet 54 frames
SCENE season-winter-nightdark: SCENEAT header +7.05 s, scene +7.10 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 18.0 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-winter-nightdark colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-winter-nightdark (2026-12-18 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк 
device date now: Thu Jul  8 10:00:02 EEST 2027
REC an-season-summer-nightdark (emu): FRAMES: 290 recorded frames (0.00–19.99 s) → 401 frames at 20 fps
MOTION season-summer-nightdark: motion +0.30 … +3.05 s after the tap (2.75 s, 10 changed frames of 401; largest change 34.0 % of the screen); picks [('25', '+0.95s'), ('mid', '+1.65s'), ('75', '+2.35s'), ('end', '+3.45s'), ('at3', '+3.30s'), ('at5', '+5.30s'), ('at7', '+7.30s'), ('at9', '+9.30s'), ('at11', '+11.30s')]; sheet 47 frames
SCENE season-summer-nightdark: SCENEAT header +8.10 s, scene +8.40 s, delay 0.30 s (expected ≥ 0.9 s); final scene ink 13.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-summer-nightdark colours: final frame, scene box: yellow 2.8 %, red 0.0 %, green 3.7 %
DATE season-summer-nightdark (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:00 UTC
device date now: Fri Dec 18 21:01:54 UTC 2026
B-season-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-nightdark. Home after a cold start on: 030310002027.00:tricolor (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 23:02 EET
TZ: Fri 2026-12-18 23:02:35 EET; persist.sys.timezone Europe/Sofia
device date now: Wed Mar  3 10:00:02 EET 2027
REC an-holiday-tricolor-nightdark (emu): FRAMES: 277 recorded frames (0.00–20.31 s) → 407 frames at 20 fps
MOTION holiday-tricolor-nightdark: motion +0.25 … +3.50 s after the tap (3.25 s, 12 changed frames of 407; largest change 32.3 % of the screen); picks [('25', '+1.05s'), ('mid', '+1.85s'), ('75', '+2.65s'), ('end', '+3.90s'), ('at3', '+3.25s'), ('at5', '+5.25s'), ('at7', '+7.25s'), ('at9', '+9.25s'), ('at11', '+11.25s')]; sheet 54 frames
SCENE holiday-tricolor-nightdark: SCENEAT header +7.40 s, scene +8.15 s, delay 0.75 s (expected ≥ 0.9 s); final scene ink 28.3 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-tricolor-nightdark colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 9.1 %
DATE holiday-tricolor-nightdark (2027-03-03 10:00 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="3 март – Ден на Освобождението" text="Национален празник на България. Честит празник!" text="Към книгите" content-desc="Изпрати честитка" content-desc="Скрий поздрава" 
timezone → Etc/UTC: prop Etc/UTC; device Wed 2027-03-03 08:00 UTC
device date now: Fri Dec 18 21:03:32 UTC 2026
B-holiday-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-nightdark. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-nightdark (emu): FRAMES: 129 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q1-nightdark: motion +1.40 … +2.95 s after the tap (1.55 s, 8 changed frames of 124; largest change 7.4 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.15s'), ('75', '+2.55s'), ('end', '+3.35s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
QUIZ-nightdark q1: RIGHT (recording quiz-q1-nightdark: kaval expected)
REC an-quiz-q2-nightdark (emu): FRAMES: 134 recorded frames (0.00–6.19 s) → 125 frames at 20 fps
MOTION quiz-q2-nightdark: motion +1.45 … +2.75 s after the tap (1.30 s, 5 changed frames of 125; largest change 14.2 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.40s'), ('end', '+3.15s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 24 frames
QUIZ-nightdark q2: WRONG (recording quiz-q2-nightdark: jug expected)
REC an-quiz-q3-nightdark (emu): FRAMES: 129 recorded frames (0.00–6.17 s) → 124 frames at 20 fps
MOTION quiz-q3-nightdark: motion +1.45 … +2.80 s after the tap (1.35 s, 6 changed frames of 124; largest change 13.1 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.45s'), ('end', '+3.20s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 24 frames
QUIZ-nightdark q3: WRONG (recording quiz-q3-nightdark: jug expected)
REC an-quiz-q4-nightdark (emu): FRAMES: 129 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q4-nightdark: motion +1.45 … +2.80 s after the tap (1.35 s, 6 changed frames of 124; largest change 15.4 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.45s'), ('end', '+3.20s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 24 frames
QUIZ-nightdark q4: WRONG (recording quiz-q4-nightdark: jug expected)
REC an-quiz-q5-nightdark (emu): FRAMES: 130 recorded frames (0.00–6.16 s) → 124 frames at 20 fps
MOTION quiz-q5-nightdark: motion +1.50 … +2.75 s after the tap (1.25 s, 6 changed frames of 124; largest change 15.9 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.10s'), ('75', '+2.40s'), ('end', '+3.15s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 23 frames
QUIZ-nightdark q5: WRONG (recording quiz-q5-nightdark: jug expected)
REC an-quiz-result-partial-nightdark (emu): FRAMES: 211 recorded frames (0.00–9.23 s) → 185 frames at 20 fps
MOTION quiz-result-partial-nightdark: motion +1.70 … +2.60 s after the tap (0.90 s, 3 changed frames of 185; largest change 26.9 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.15s'), ('75', '+2.35s'), ('end', '+3.00s'), ('at0.8', '+2.50s'), ('at1.5', '+3.20s')]; sheet 29 frames
QUIZ-nightdark result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-nightdark answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
REC an-quiz-right-nightdark (emu): FRAMES: 131 recorded frames (0.00–6.14 s) → 124 frames at 20 fps
MOTION quiz-right-nightdark: motion +1.40 … +2.85 s after the tap (1.45 s, 7 changed frames of 124; largest change 7.4 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.10s'), ('75', '+2.45s'), ('end', '+3.25s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
QUIZ-nightdark pass 2 q1: RIGHT
QUIZ-nightdark pass 2 q2: RIGHT
QUIZ-nightdark pass 2 q3: RIGHT
QUIZ-nightdark pass 2 q4: RIGHT
QUIZ-nightdark pass 2 q5: RIGHT
REC an-quiz-result-full-nightdark (emu): FRAMES: 227 recorded frames (0.00–10.25 s) → 206 frames at 20 fps
MOTION quiz-result-full-nightdark: motion +1.90 … +3.70 s after the tap (1.80 s, 7 changed frames of 206; largest change 21.9 % of the screen); picks [('25', '+2.35s'), ('mid', '+2.80s'), ('75', '+3.25s'), ('end', '+4.10s'), ('at0.8', '+2.70s'), ('at1.5', '+3.40s'), ('at2.5', '+4.40s')]; sheet 35 frames
QUIZ-nightdark result (pass 2): text="Отлично! Познаваш Яворец!" text="5/5" text="5 верни от 5" text="Шевицата е цяла!" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори"  (expected 5 от 5 — the gold wreath)
QUIZ-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-join-nightdark. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-nightdark before: consent [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line absent
REC an-join-heart-nightdark (emu): FRAMES: 181 recorded frames (0.00–9.21 s) → 185 frames at 20 fps
MOTION join-heart-nightdark: motion +1.45 … +3.85 s after the tap (2.40 s, 10 changed frames of 185; largest change 20.3 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.65s'), ('75', '+3.25s'), ('end', '+4.25s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.45s')]; sheet 33 frames
OWNER phone-night-dark/45-join-heart.jpg ← join-heart-nightdark-at1.2
JOIN-nightdark after the consent tap: consent [checkable=true checked=true bounds=[42,1445][1038,1709]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
JOIN-nightdark consent unticked again: [checkable=true checked=false bounds=[42,1445][1038,1709]]; ready line hidden
JOIN-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-nightdark. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-nightdark: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-nightdark (emu): FRAMES: 176 recorded frames (0.00–8.23 s) → 165 frames at 20 fps
MOTION emb-knot-nightdark: motion +1.85 … +2.00 s after the tap (0.15 s, 2 changed frames of 165; largest change 6.9 % of the screen); in the box 42 317 1038 1313: NO change; picks [('25', '+1.85s'), ('mid', '+1.90s'), ('75', '+1.95s'), ('end', '+2.40s'), ('at0.4', '+2.25s'), ('at0.8', '+2.65s'), ('at1.2', '+3.05s'), ('at1.6', '+3.45s')]; sheet 27 frames
EMB-nightdark after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
EMB-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-nightdark. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-nightdark (emu): FRAMES: 177 recorded frames (0.00–12.01 s) → 241 frames at 20 fps
MOTION tl-nightdark: motion +1.50 … +8.55 s after the tap (7.05 s, 24 changed frames of 241; largest change 24.9 % of the screen); picks [('25', '+3.25s'), ('mid', '+5.00s'), ('75', '+6.75s'), ('end', '+8.95s'), ('at0.9', '+2.40s'), ('at1.3', '+2.80s'), ('at2.2', '+3.70s')]; sheet 36 frames
TIMELINE-nightdark jank (4 recorded swipes): frames 47, janky 47 (100.00%), p50 550ms, p90 700ms, p95 750ms, p99 750ms, slow UI thread 34
## B-onb-night. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-night (emu): FRAMES: 176 recorded frames (0.00–12.29 s) → 247 frames at 20 fps
MOTION onb-door-night: motion -0.05 … +5.15 s after the tap (5.20 s, 20 changed frames of 247; largest change 69.4 % of the screen); picks [('25', '+1.25s'), ('mid', '+2.55s'), ('75', '+3.85s'), ('end', '+5.55s'), ('at1', '+0.95s'), ('at2', '+1.95s'), ('at3', '+2.95s'), ('at4', '+3.95s')]; sheet 37 frames
ONB-night page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
REC an-onb-book-night (emu): FRAMES: 169 recorded frames (0.00–8.28 s) → 166 frames at 20 fps
MOTION onb-book-night: motion +1.50 … +3.60 s after the tap (2.10 s, 7 changed frames of 166; largest change 14.7 % of the screen); picks [('25', '+2.00s'), ('mid', '+2.55s'), ('75', '+3.05s'), ('end', '+4.00s'), ('at0.6', '+2.10s'), ('at1.2', '+2.70s'), ('at2', '+3.50s')]; sheet 28 frames
ONB-night page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-night (emu): FRAMES: 159 recorded frames (0.00–8.19 s) → 165 frames at 20 fps
MOTION onb-horo-night: motion +2.45 … +4.50 s after the tap (2.05 s, 7 changed frames of 165; largest change 32.2 % of the screen); picks [('25', '+2.95s'), ('mid', '+3.45s'), ('75', '+3.95s'), ('end', '+4.90s'), ('at0.6', '+3.05s'), ('at1.2', '+3.65s'), ('at2', '+4.45s')]; sheet 30 frames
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
contact sheets: 41 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3814 мс, последен 3814 мс | Пълно показване: медиана 3814 мс, последно 3814 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3814 мс, последен 3814 мс" text="Пълно показване: медиана 3814 мс, последно 3814 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4197', '5668', '6074', '6445', '6747', '7028', '7429', '7717', '8075', '8371', '8629', '8892', '9182', '9445', '9747', '10681', '11334', '14070', '14393', '14593', '14862', '15129', '15385', '15561', '16210', '18321']): 2497 in 55 groups
     748  W/Codec2Client: query -- param skipped: index = #.
     534  W/ColorUtils: expected specified color aspects (#:#:#:#)
     225  W/HWUI: Image decoding logging dropped!
     187  E/MediaCodec: Media Quality Service not found.
     187  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     187  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      47  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      36  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      36  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      36  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      36  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      36  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      36  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      36  W/HWUI: Unknown dataspace #
      36  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      12  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       7  W/AMessage: failed to deliver message as target handler # is gone.
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@e#fcc#
       5  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#ba#f#
       4  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void cl#.l()(r#-map-id-#caf#a#f#ee#a#bd#f
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#a#e
       3  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#baf#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#e#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@ddfa#e#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#fade-d#f-#ca#-a#d-bf#c#faca#e, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#c#eb#
contact sheets: 42 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4197', '5668', '6074', '6445', '6747', '7028', '7429', '7717', '8075', '8371', '8629', '8892', '9182', '9445', '9747', '10681', '11334', '14070', '14393', '14593', '14862', '15129', '15385', '15561', '16210', '18321']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 152
   skipped-frames events=152 max=162 total=7627
== Davey: 386
   davey events=386 max=3568ms median=884ms
== NativeLink: 36
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34c_36x

```
part w34c_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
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
## C-base-1. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=3669ms median=4311ms max=4865ms  all=[4442, 3669, 4090, 4311, 4865]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=2250ms median=2713ms max=3449ms  all=[3449, 2890, 2541, 2713, 2250]  states=['COLD']
## C-x-base-1. The cached newspaper article (3 reopenings), the timeline jank (2 × 6 swipes), the „За теб“ header geometry
CX base-1 newspaper first open: page after 3020 ms
CX base-1 NEWSPAPER cached reopen: [ 3020 2926 3008 ] ms
CX base-1 TIMELINE jank pass 1: frames 64, janky 63 (98.44%), p50 250ms, p90 300ms, p95 300ms, p99 450ms, slow UI thread 29
CX base-1 TIMELINE jank pass 2: frames 66, janky 65 (98.48%), p50 250ms, p90 350ms, p95 400ms, p99 550ms, slow UI thread 32
CX base-1 HOME „За теб“: HDR 'За теб': text 1537..1607 (h 70 px), next node top 1649 (gap 42 px)
## C-new-1. 1.2.54 49cb38b built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=2375ms median=2666ms max=2832ms  all=[2816, 2580, 2832, 2375, 2666]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=2476ms median=2598ms max=2984ms  all=[2476, 2476, 2984, 2881, 2598]  states=['COLD']
## C-x-new-1. The cached newspaper article (3 reopenings), the timeline jank (2 × 6 swipes), the „За теб“ header geometry
CX new-1 newspaper first open: page after 2902 ms
CX new-1 NEWSPAPER cached reopen: [ 2945 3039 3241 ] ms
CX new-1 TIMELINE jank pass 1: frames 88, janky 86 (97.73%), p50 250ms, p90 350ms, p95 350ms, p99 400ms, slow UI thread 58
CX new-1 TIMELINE jank pass 2: frames 73, janky 71 (97.26%), p50 250ms, p90 350ms, p95 400ms, p99 500ms, slow UI thread 40
CX new-1 HOME „За теб“: HDR 'За теб': text 1805..1875 (h 70 px), next node top 1917 (gap 42 px)
## C-new-2. 1.2.54 49cb38b built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=2660ms median=3419ms max=3586ms  all=[2855, 3536, 3586, 3419, 2660]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=2082ms median=2574ms max=3032ms  all=[2319, 2082, 2744, 2574, 3032]  states=['COLD']
## C-base-2. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=2353ms median=2656ms max=3001ms  all=[2542, 2656, 3001, 2678, 2353]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=2481ms median=2531ms max=2949ms  all=[2949, 2531, 2520, 2481, 2739]  states=['COLD']
## C-base-3. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-3: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-3 installed n=5 min=2674ms median=2864ms max=3031ms  all=[2864, 2768, 2996, 3031, 2674]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-3 speed-prof n=5 min=2386ms median=2536ms max=3046ms  all=[2594, 2386, 3046, 2536, 2454]  states=['COLD']
## C-new-3. 1.2.54 49cb38b built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-3: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-3 installed n=5 min=2578ms median=2921ms max=3198ms  all=[3198, 2578, 3040, 2921, 2877]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-3 speed-prof n=5 min=2197ms median=2877ms max=3161ms  all=[3161, 2877, 2815, 3014, 2197]  states=['COLD']
## C-new-4. 1.2.54 49cb38b built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-4: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-4 installed n=5 min=2924ms median=3076ms max=3557ms  all=[3076, 3355, 2965, 3557, 2924]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-4 speed-prof n=5 min=2101ms median=2888ms max=3260ms  all=[2101, 2888, 2684, 3260, 3095]  states=['COLD']
## C-base-4. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-4: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-4 installed n=5 min=2680ms median=2800ms max=3255ms  all=[3255, 2680, 2800, 3080, 2795]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-4 speed-prof n=5 min=2536ms median=2863ms max=3078ms  all=[2536, 2863, 2941, 2564, 3078]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 20 per build and mode when every round ran)
START base-installed-all n=20 min=2353ms median=2930ms max=4865ms  all=[4442, 3669, 4090, 4311, 4865, 2542, 2656, 3001, 2678, 2353, 2864, 2768, 2996, 3031, 2674, 3255, 2680, 2800, 3080, 2795]  states=['COLD']
START new-installed-all  n=20 min=2375ms median=2922ms max=3586ms  all=[2816, 2580, 2832, 2375, 2666, 2855, 3536, 3586, 3419, 2660, 3198, 2578, 3040, 2921, 2877, 3076, 3355, 2965, 3557, 2924]  states=['COLD']
START base-sp-all        n=20 min=2250ms median=2579ms max=3449ms  all=[3449, 2890, 2541, 2713, 2250, 2949, 2531, 2520, 2481, 2739, 2594, 2386, 3046, 2536, 2454, 2536, 2863, 2941, 2564, 3078]  states=['COLD']
START new-sp-all         n=20 min=2082ms median=2780ms max=3260ms  all=[2476, 2476, 2984, 2881, 2598, 2319, 2082, 2744, 2574, 3032, 3161, 2877, 2815, 3014, 2197, 2101, 2888, 2684, 3260, 3095]  states=['COLD']
## C-onb-base-a. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-base-a: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
ONBT base-a #1: TotalTime 3172 ms; page 1 („Пропусни“) in a dump after 11141 ms; page 1 yes
ONBT base-a #2: TotalTime 3440 ms; page 1 („Пропусни“) in a dump after 12016 ms; page 1 yes
ONBT base-a #3: TotalTime 3334 ms; page 1 („Пропусни“) in a dump after 12296 ms; page 1 yes
ONBT base-a #4: TotalTime 2966 ms; page 1 („Пропусни“) in a dump after 14339 ms; page 1 yes
ONBT base-a #5: TotalTime 3267 ms; page 1 („Пропусни“) in a dump after 10584 ms; page 1 yes
## C-onb-new-a. 1.2.54 49cb38b built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-new-a: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
ONBT new-a #1: TotalTime 2721 ms; page 1 („Пропусни“) in a dump after 8190 ms; page 1 yes
ONBT new-a #2: TotalTime 2800 ms; page 1 („Пропусни“) in a dump after 10060 ms; page 1 yes
ONBT new-a #3: TotalTime 2797 ms; page 1 („Пропусни“) in a dump after 8494 ms; page 1 yes
ONBT new-a #4: TotalTime 3098 ms; page 1 („Пропусни“) in a dump after 10363 ms; page 1 yes
ONBT new-a #5: TotalTime 2851 ms; page 1 („Пропусни“) in a dump after 9668 ms; page 1 yes
## C-onb-new-b. 1.2.54 49cb38b built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-new-b: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
ONBT new-b #1: TotalTime 3416 ms; page 1 („Пропусни“) in a dump after 10435 ms; page 1 yes
ONBT new-b #2: TotalTime 3193 ms; page 1 („Пропусни“) in a dump after 10344 ms; page 1 yes
ONBT new-b #3: TotalTime 3029 ms; page 1 („Пропусни“) in a dump after 9847 ms; page 1 yes
ONBT new-b #4: TotalTime 2628 ms; page 1 („Пропусни“) in a dump after 9828 ms; page 1 yes
ONBT new-b #5: TotalTime 2578 ms; page 1 („Пропусни“) in a dump after 9752 ms; page 1 yes
## C-onb-base-b. 1.2.53 0fe631d built prodRelease (minified), x86_64 added, a: the onboarding's first page on a fresh install (pm clear), 5 times
installed onb-base-b: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
ONBT base-b #1: TotalTime 3947 ms; page 1 („Пропусни“) in a dump after 11965 ms; page 1 yes
ONBT base-b #2: TotalTime 3178 ms; page 1 („Пропусни“) in a dump after 14547 ms; page 1 yes
ONBT base-b #3: TotalTime 3129 ms; page 1 („Пропусни“) in a dump after 12509 ms; page 1 yes
ONBT base-b #4: TotalTime 2652 ms; page 1 („Пропусни“) in a dump after 12531 ms; page 1 yes
ONBT base-b #5: TotalTime 3413 ms; page 1 („Пропусни“) in a dump after 12360 ms; page 1 yes
## C10. Onboarding first page on a fresh install (TotalTime and the first dump with page 1)
START onboarding base TotalTime n=10 min=2652ms median=3222ms max=3947ms  all=[3172, 3440, 3334, 2966, 3267, 3947, 3178, 3129, 2652, 3413]  states=[]
ONB-FIRST base: 10584 11141 11965 12016 12296 12360 12509 12531 14339 14547  → median 12328 ms
START onboarding new TotalTime n=10 min=2578ms median=2826ms max=3416ms  all=[2721, 2800, 2797, 3098, 2851, 3416, 3193, 3029, 2628, 2578]  states=[]
ONB-FIRST new: 8190 8494 9668 9752 9828 9847 10060 10344 10363 10435  → median 9837.5 ms
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34c_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=1; FATAL lines 0, ANR lines 2, app process deaths 0
W30C w34c_36x app FATAL blocks: 0; ANR of the app: 0
12-18 20:33:00.212   642  3107 E ActivityManager: ANR in com.google.android.gms.persistent
12-18 20:33:00.212   642  3107 E ActivityManager: PID: 1355
12-18 20:33:00.212   642  3107 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
--
12-18 20:34:04.277   642  4580 E ActivityManager: ANR in com.google.android.gms.persistent
12-18 20:34:04.277   642  4580 E ActivityManager: PID: 3193
12-18 20:34:04.277   642  4580 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.53 (2001300) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2598 мс, последен 2598 мс | Пълно показване: медиана 2598 мс, последно 2598 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.53 (2001300)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2598 мс, последен 2598 мс" text="Пълно показване: медиана 2598 мс, последно 2598 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4117', '5376', '5819', '5955', '6130', '6237', '6385', '6698', '6825', '6941', '7048', '7118', '7189', '7262', '8494', '8782', '8928', '9001', '9072', '9143', '9215', '9311', '9404', '9487', '9576', '9646', '9719', '9791', '10970', '11266', '11401', '11471', '11549', '11644', '11716', '11787', '11879', '11952', '12022', '12094', '12167', '12244', '12473', '12759', '12888', '12959', '13031', '13103', '13175', '13245', '13340', '13411', '13480', '13549', '13619', '13690', '13921', '14214', '14342', '14415', '14487', '14566', '14651', '14720', '14815', '14888', '14958', '15029', '15112', '15184', '15419', '15710', '15842', '15914', '15986', '16056', '16128', '16200', '16294', '16368', '16441', '16512', '16583', '16654', '16874', '17162', '17325', '17415', '17486', '17558', '17629', '17698', '17792', '17864', '17934', '18012', '18085', '18153', '18383', '18674', '18805', '18875', '18955', '19025', '19096', '19164', '19259', '19329', '19400', '19471', '19540', '19610', '19831', '19932', '20057', '20160', '20282', '20438', '20637', '20735', '20843', '20968', '21073', '21209', '21427', '21528', '21651', '21775', '21899', '22021', '22247', '22347', '22471', '22606', '22731', '22852']): 6708 in 56 groups
    1968  W/Codec2Client: query -- param skipped: index = #.
    1442  W/ColorUtils: expected specified color aspects (#:#:#:#)
     630  W/HWUI: Image decoding logging dropped!
     494  E/MediaCodec: Media Quality Service not found.
     494  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     494  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     136  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
     136  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
     136  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
     136  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
     136  W/HWUI: Unknown dataspace #
     136  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
     136  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      38  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      31  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#d#
      28  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#d#
      24  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      18  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@e#a#
      14  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@e#a#
      12  W/AMessage: failed to deliver message as target handler # is gone.
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       5  W/g.chyavorec.app: Missing inline cache for java.lang.Object g#.t(java.lang.Object)
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#e#a#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#f#d#f
       3  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void dl#.l()(r#-map-id-e#d#b#db#dde#f#ecf
       3  W/g.chyavorec.app: Long monitor contention with owner binder:#_# (#) at boolean android.os.MessageQueue.enqueueMessageLegacy(andr
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#e#a#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#b#bd
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#fca#
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4117', '5376', '5819', '5955', '6130', '6237', '6385', '6698', '6825', '6941', '7048', '7118', '7189', '7262', '8494', '8782', '8928', '9001', '9072', '9143', '9215', '9311', '9404', '9487', '9576', '9646', '9719', '9791', '10970', '11266', '11401', '11471', '11549', '11644', '11716', '11787', '11879', '11952', '12022', '12094', '12167', '12244', '12473', '12759', '12888', '12959', '13031', '13103', '13175', '13245', '13340', '13411', '13480', '13549', '13619', '13690', '13921', '14214', '14342', '14415', '14487', '14566', '14651', '14720', '14815', '14888', '14958', '15029', '15112', '15184', '15419', '15710', '15842', '15914', '15986', '16056', '16128', '16200', '16294', '16368', '16441', '16512', '16583', '16654', '16874', '17162', '17325', '17415', '17486', '17558', '17629', '17698', '17792', '17864', '17934', '18012', '18085', '18153', '18383', '18674', '18805', '18875', '18955', '19025', '19096', '19164', '19259', '19329', '19400', '19471', '19540', '19610', '19831', '19932', '20057', '20160', '20282', '20438', '20637', '20735', '20843', '20968', '21073', '21209', '21427', '21528', '21651', '21775', '21899', '22021', '22247', '22347', '22471', '22606', '22731', '22852']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 390
   skipped-frames events=390 max=199 total=19174
== Davey: 869
   davey events=869 max=3609ms median=981ms
== NativeLink: 113
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

## w34d_26

```
part w34d_26; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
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
first-install catalogue results after 1770 ms
## D1. On 1.2.53 devDebug: the demo reader („Тихомир Демо Читател“) signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
CAP dev-base/d-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.53: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## D2. adb install -r of the 1.2.54 devDebug, the first launch recorded (an ordinary day: no name day, no celebration)
adb install -r: Success; now:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
REC an-dev-upgrade-first (emu): FRAMES: 292 recorded frames (0.00–13.94 s) → 280 frames at 20 fps
MOTION dev-upgrade-first: motion +1.90 … +2.40 s after the tap (0.50 s, 5 changed frames of 280; largest change 73.1 % of the screen); picks [('25', '+2.00s'), ('mid', '+2.15s'), ('75', '+2.25s'), ('end', '+2.80s'), ('at2', '+3.90s'), ('at4', '+5.90s'), ('at6', '+7.90s'), ('at8', '+9.90s')]; sheet 45 frames
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" cont
REC an-dev-upgrade-my (emu): FRAMES: 187 recorded frames (0.00–8.01 s) → 161 frames at 20 fps
MOTION dev-upgrade-my: motion +1.40 … +3.05 s after the tap (1.65 s, 9 changed frames of 161; largest change 58.2 % of the screen); picks [('25', '+1.80s'), ('mid', '+2.20s'), ('75', '+2.60s'), ('end', '+3.45s')]; sheet 30 frames
D2 Моето (18.12.2026): still SIGNED IN; name-day greeting none (expected); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
D2 streak: [text="6 седмици поред"]
## D3. Data after the update: the bell, „Искам да прочета“, the palette
D3 bell Игнажден: SET (expected SET)
D3 want list: text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книги" text="1 книга е просрочена" text="Искам да прочета" text="2 книги в списъка" text="Моето
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
## D4. „Моите книги“ and „Прочетени книги“ after the update
REC an-dev-upgrade-loans (emu): FRAMES: 193 recorded frames (0.00–8.21 s) → 165 frames at 20 fps
MOTION dev-upgrade-loans: motion +1.40 … +3.30 s after the tap (1.90 s, 12 changed frames of 165; largest change 45.4 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.35s'), ('75', '+2.80s'), ('end', '+3.70s')]; sheet 27 frames
D4 loans: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" text="Срокът изтече на 15.12.2026" text="Уд
REC an-dev-upgrade-history (emu): FRAMES: 221 recorded frames (0.00–9.20 s) → 185 frames at 20 fps
MOTION dev-upgrade-history: motion +1.45 … +2.50 s after the tap (1.05 s, 7 changed frames of 185; largest change 19.1 % of the screen); picks [('25', '+1.70s'), ('mid', '+1.95s'), ('75', '+2.20s'), ('end', '+2.90s')]; sheet 34 frames
D4 History snackbar []
## D5. A third book into „Искам да прочета“: no first-book confetti
REC an-dev-upgrade-want-third (emu): FRAMES: 200 recorded frames (0.00–8.38 s) → 168 frames at 20 fps
MOTION dev-upgrade-want-third: motion +1.80 … +3.40 s after the tap (1.60 s, 14 changed frames of 168; largest change 8.6 % of the screen); picks [('25', '+2.20s'), ('mid', '+2.60s'), ('75', '+3.00s'), ('end', '+3.80s')]; sheet 29 frames
D5 snackbar []
## D6. The name day after the update: the device date → 4.01.2027 — the posy once; a restart — static; back to today — none
## R-nameday-upgraded. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:40 EET
TZ: Fri 2026-12-18 22:40:55 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-upgraded (emu): FRAMES: 220 recorded frames (0.00–9.41 s) → 189 frames at 20 fps
MOTION nameday-upgraded: motion +0.45 … +4.00 s after the tap (3.55 s, 17 changed frames of 189; largest change 58.0 % of the screen); picks [('25', '+1.30s'), ('mid', '+2.20s'), ('75', '+3.10s'), ('end', '+4.40s'), ('at0.8', '+1.25s'), ('at1.4', '+1.85s'), ('at2.0', '+2.45s')]; sheet 33 frames
NAMEDAY-upgraded 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-upgraded posy box [58 723 258 921]
REC an-nameday-again-upgraded (emu): FRAMES: 174 recorded frames (0.00–7.39 s) → 149 frames at 20 fps
MOTION nameday-again-upgraded: motion +0.45 … +2.65 s after the tap (2.20 s, 6 changed frames of 149; largest change 58.8 % of the screen); in the box 58 723 258 921: changes +2.30 … +2.65 s (2 changed frames, 0.35 s); picks [('25', '+1.00s'), ('mid', '+1.55s'), ('75', '+2.10s'), ('end', '+3.05s')]; sheet 28 frames
REC an-nameday-restart-upgraded (emu): FRAMES: 161 recorded frames (0.00–7.16 s) → 144 frames at 20 fps
MOTION nameday-restart-upgraded: motion +0.00 … +3.30 s after the tap (3.30 s, 18 changed frames of 144; largest change 58.9 % of the screen); in the box 58 723 258 921: changes +2.75 … +3.30 s (2 changed frames, 0.55 s); picks [('25', '+0.80s'), ('mid', '+1.65s'), ('75', '+2.45s'), ('end', '+3.70s')]; sheet 25 frames
NAMEDAY-upgraded celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-upgraded 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:43:04 UTC 2026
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 724 мс, последен 724 мс | Пълно показване: медиана 724 мс, последно 724 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 724 мс, последен 724 мс" text="Пълно показване: медиана 724 мс, последно 724 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5644', '7395', '8915', '9165', '9363', '9615', '10517']): 484 in 109 groups
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  E/eglCodecCommon: glUtilsParamSize: unknow param #
      11  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      10  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      10  E/ResourceType: Style contains key with bad entry: #
      10  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       6  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       6  E/StrictMode: 	at okhttp#.internal.http#.Http#Connection$ReaderRunnable.invoke(Http#Connection.kt:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
contact sheets: 13 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10517']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'SIGNAL': 2} → crashes.txt
```

## w34d_36x

```
part w34d_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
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
installed 1.2.53 devDebug: devDebug 1.2.53 0fe631d (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001300, w34-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир));  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7314 ms
## D1. On 1.2.53 devDebug: the demo reader („Тихомир Демо Читател“) signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
CAP dev-base/d-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.53: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## D2. adb install -r of the 1.2.54 devDebug, the first launch recorded (an ordinary day: no name day, no celebration)
adb install -r: Success; now:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
REC an-dev-upgrade-first (emu): FRAMES: 215 recorded frames (0.00–14.01 s) → 281 frames at 20 fps
MOTION dev-upgrade-first: motion +2.50 … +4.90 s after the tap (2.40 s, 8 changed frames of 281; largest change 81.0 % of the screen); picks [('25', '+3.10s'), ('mid', '+3.70s'), ('75', '+4.30s'), ('end', '+5.30s'), ('at2', '+4.50s'), ('at4', '+6.50s'), ('at6', '+8.50s'), ('at8', '+10.50s')]; sheet 41 frames
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" cont
REC an-dev-upgrade-my (emu): FRAMES: 137 recorded frames (0.00–8.37 s) → 168 frames at 20 fps
MOTION dev-upgrade-my: motion +1.65 … +5.20 s after the tap (3.55 s, 7 changed frames of 168; largest change 58.1 % of the screen); picks [('25', '+2.50s'), ('mid', '+3.40s'), ('75', '+4.30s'), ('end', '+5.60s')]; sheet 31 frames
D2 Моето (18.12.2026): still SIGNED IN; name-day greeting none (expected); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
D2 streak: [text="6 седмици поред"]
## D3. Data after the update: the bell, „Искам да прочета“, the palette
D3 bell Игнажден: SET (expected SET)
D3 want list: text="БИБЛИОТЕКА" text="Читателска карта" text="Покажи картата на гишето" text="Моите книги" text="1 книга е просрочена" text="Искам да прочета" text="2 книги в списъка" text="Моето членство" text="Статус и валидност" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят про
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
## D4. „Моите книги“ and „Прочетени книги“ after the update
REC an-dev-upgrade-loans (emu): FRAMES: 151 recorded frames (0.00–8.25 s) → 166 frames at 20 fps
MOTION dev-upgrade-loans: motion +1.55 … +5.10 s after the tap (3.55 s, 10 changed frames of 166; largest change 30.9 % of the screen); picks [('25', '+2.40s'), ('mid', '+3.30s'), ('75', '+4.20s'), ('end', '+5.50s')]; sheet 31 frames
D4 loans: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" text="Срокът изтече на 15.12.2026" text="Уд
REC an-dev-upgrade-history (emu): FRAMES: 193 recorded frames (0.00–9.28 s) → 186 frames at 20 fps
MOTION dev-upgrade-history: motion +1.60 … +3.15 s after the tap (1.55 s, 6 changed frames of 186; largest change 13.8 % of the screen); picks [('25', '+1.95s'), ('mid', '+2.35s'), ('75', '+2.75s'), ('end', '+3.55s')]; sheet 31 frames
D4 History snackbar []
## D5. A third book into „Искам да прочета“: no first-book confetti
REC an-dev-upgrade-want-third (emu): FRAMES: 139 recorded frames (0.00–8.34 s) → 168 frames at 20 fps
MOTION dev-upgrade-want-third: motion +2.30 … +4.95 s after the tap (2.65 s, 11 changed frames of 168; largest change 6.6 % of the screen); picks [('25', '+2.95s'), ('mid', '+3.60s'), ('75', '+4.25s'), ('end', '+5.35s')]; sheet 23 frames
D5 snackbar []
## D6. The name day after the update: the device date → 4.01.2027 — the posy once; a restart — static; back to today — none
## R-nameday-upgraded. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:43 EET
TZ: Fri 2026-12-18 22:43:26 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-upgraded (emu): FRAMES: 133 recorded frames (0.00–8.93 s) → 179 frames at 20 fps
MOTION nameday-upgraded: motion +0.45 … +6.40 s after the tap (5.95 s, 16 changed frames of 179; largest change 53.7 % of the screen); picks [('25', '+1.90s'), ('mid', '+3.40s'), ('75', '+4.90s'), ('end', '+6.80s'), ('at0.8', '+1.25s'), ('at1.4', '+1.85s'), ('at2.0', '+2.45s')]; sheet 31 frames
NAMEDAY-upgraded 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-upgraded posy box [58 788 258 986]
REC an-nameday-again-upgraded (emu): FRAMES: 87 recorded frames (0.00–7.25 s) → 146 frames at 20 fps
MOTION nameday-again-upgraded: motion -0.05 … +3.45 s after the tap (3.50 s, 8 changed frames of 146; largest change 50.7 % of the screen); in the box 58 788 258 986: changes +2.80 … +3.45 s (2 changed frames, 0.65 s); picks [('25', '+0.80s'), ('mid', '+1.70s'), ('75', '+2.55s'), ('end', '+3.85s')]; sheet 28 frames
REC an-nameday-restart-upgraded (emu): FRAMES: 115 recorded frames (0.00–7.30 s) → 147 frames at 20 fps
MOTION nameday-restart-upgraded: motion -0.05 … +0.15 s after the tap (0.20 s, 2 changed frames of 147; largest change 9.2 % of the screen); in the box 58 788 258 986: changes +2.85 … +3.45 s (2 changed frames, 0.60 s); picks [('25', '+0.00s'), ('mid', '+0.05s'), ('75', '+0.10s'), ('end', '+0.55s')]; sheet 26 frames
NAMEDAY-upgraded celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-upgraded 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:46:48 UTC 2026
NAMEDAY-upgraded today (18.12.2026): greeting none (expected)
NAMEDAY-upgraded: FATAL(any process)=0 of the app=0 ANR=0
## D7. Sign out (diary kept) and sign in again after the update
SIGNOUT d-so dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT d-so after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT d-so confirmed: guest (Вход on the screen); content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Добави читателска карта" text="БИБЛИОТЕКА" text="Читателска карта" text="Добави номера от своята карта" text="Моите книги" 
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2024 мс, последен 2024 мс | Пълно показване: медиана 2024 мс, последно 2024 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2024 мс, последен 2024 мс" text="Пълно показване: медиана 2024 мс, последно 2024 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4230', '7154', '8818', '9354', '9621', '9980', '10896']): 1151 in 158 groups
     208  W/Codec2Client: query -- param skipped: index = #.
     144  W/ColorUtils: expected specified color aspects (#:#:#:#)
      64  W/HWUI: Image decoding logging dropped!
      52  E/MediaCodec: Media Quality Service not found.
      52  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      47  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      25  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      10  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      10  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      10  W/HWUI: Unknown dataspace #
       9  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       9  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       9  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       5  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 13 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10896']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=47 total=148
== Davey: 10
   davey events=10 max=1605ms median=1010ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34f_26

```
part w34f_26; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1718 ms
## N0. The wave 34 screens on a phone (1.2.54, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0); each screen turned to landscape and back
## B-worm-crawl. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-crawl: „За теб“ after 5 swipes; HDR 'За теб': text 1580..1650 (h 70 px), next node top 1692 (gap 42 px)
REC an-worm-home-crawl (dev): FRAMES: 17 recorded frames (0.00–3.85 s) → 78 frames at 20 fps
MOTION worm-home-crawl: motion +1.40 … +3.20 s after the tap (1.80 s, 13 changed frames of 78; largest change 58.9 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.30s'), ('75', '+2.75s'), ('end', '+3.55s'), ('at0.8', '+2.20s'), ('at1.2', '+2.60s'), ('at1.8', '+3.20s'), ('at2.5', '+3.55s')]; sheet 22 frames
WORM-crawl after: HDR 'За теб': text 1625..1695 (h 70 px), next node top 1737 (gap 42 px)
ROT worm-home-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT worm-home-crawl: back (0): front app; text="Из галерията" text="Всички снимки" content-desc="Снимка 1" text="Фотодокументална изложба" ; FATAL(any process)=0 of the app=0 ANR=0
## B-surprise-crawl. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-crawl (dev): FRAMES: 36 recorded frames (0.00–6.87 s) → 139 frames at 20 fps
MOTION worm-surprise-crawl: motion +1.95 … +6.50 s after the tap (4.55 s, 22 changed frames of 139; largest change 86.4 % of the screen); picks [('25', '+3.05s'), ('mid', '+4.20s'), ('75', '+5.35s'), ('end', '+6.60s'), ('at2', '+3.95s'), ('at3', '+4.95s'), ('at4', '+5.95s')]; sheet 26 frames
SURPRISE-crawl: text="Още една" text="Към книгата" 
ROT surprise-crawl: turned (0 → 1): front app; content-desc="Предложение: Сянката на войната — Ивана Пенчева" text="Още една" text="Към книгата" content-desc="Затвори" 
ROT surprise-crawl: back (0): front app; content-desc="Предложение: Сянката на войната — Ивана Пенчева" text="Още една" text="Към книгата" content-desc="Затвори"; FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-crawl. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-crawl (dev): FRAMES: 19 recorded frames (0.00–4.54 s) → 92 frames at 20 fps
MOTION quiz-q1-crawl: motion +1.35 … +2.55 s after the tap (1.20 s, 12 changed frames of 92; largest change 12.9 % of the screen); picks [('25', '+1.65s'), ('mid', '+1.95s'), ('75', '+2.25s'), ('end', '+2.95s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 26 frames
QUIZ-crawl q1: RIGHT (recording quiz-q1-crawl: kaval expected)
ROT quiz-crawl: turned (0 → 1): front app; text="Въпрос 1 от 5" text="Коя от тези книги е написана от Нора Робъртс?" text="Град на демони" text="Мечтатели" text="Лятно щастие по време на път" 
ROT quiz-crawl: back (0): front app; text="Въпрос 1 от 5" text="Коя от тези книги е написана от Нора Робъртс?" text="Град на демони" text="Мечтатели" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-quiz-q2-crawl (dev): FRAMES: 15 recorded frames (0.00–2.95 s) → 60 frames at 20 fps
MOTION quiz-q2-crawl: motion +1.35 … +2.40 s after the tap (1.05 s, 10 changed frames of 60; largest change 19.9 % of the screen); picks [('25', '+1.60s'), ('mid', '+1.85s'), ('75', '+2.10s'), ('end', '+2.65s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 21 frames
QUIZ-crawl q2: WRONG (recording quiz-q2-crawl: jug expected)
REC an-quiz-q3-crawl (dev): FRAMES: 15 recorded frames (0.00–2.92 s) → 60 frames at 20 fps
MOTION quiz-q3-crawl: motion +1.35 … +2.35 s after the tap (1.00 s, 10 changed frames of 60; largest change 18.3 % of the screen); picks [('25', '+1.60s'), ('mid', '+1.85s'), ('75', '+2.10s'), ('end', '+2.65s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 20 frames
QUIZ-crawl q3: WRONG (recording quiz-q3-crawl: jug expected)
REC an-quiz-q4-crawl (dev): FRAMES: 17 recorded frames (0.00–4.54 s) → 92 frames at 20 fps
MOTION quiz-q4-crawl: motion +1.30 … +2.25 s after the tap (0.95 s, 9 changed frames of 92; largest change 20.9 % of the screen); picks [('25', '+1.50s'), ('mid', '+1.75s'), ('75', '+2.00s'), ('end', '+2.65s'), ('at0.5', '+1.80s'), ('at1.0', '+2.30s')]; sheet 21 frames
QUIZ-crawl q4: WRONG (recording quiz-q4-crawl: jug expected)
REC an-quiz-q5-crawl (dev): FRAMES: 15 recorded frames (0.00–2.96 s) → 60 frames at 20 fps
MOTION quiz-q5-crawl: motion +1.35 … +2.35 s after the tap (1.00 s, 10 changed frames of 60; largest change 21.1 % of the screen); picks [('25', '+1.60s'), ('mid', '+1.85s'), ('75', '+2.10s'), ('end', '+2.65s'), ('at0.5', '+1.85s'), ('at1.0', '+2.35s')]; sheet 20 frames
QUIZ-crawl q5: WRONG (recording quiz-q5-crawl: jug expected)
REC an-quiz-result-partial-crawl (dev): FRAMES: 10 recorded frames (0.00–2.42 s) → 50 frames at 20 fps
MOTION quiz-result-partial-crawl: motion +1.35 … +2.05 s after the tap (0.70 s, 6 changed frames of 50; largest change 31.0 % of the screen); picks [('25', '+1.50s'), ('mid', '+1.70s'), ('75', '+1.85s'), ('end', '+2.15s'), ('at0.8', '+2.15s'), ('at1.5', '+2.15s')]; sheet 15 frames
QUIZ-crawl result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-crawl answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
QUIZ-crawl: one pass only
## B-np-crawl. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-crawl (dev): FRAMES: 14 recorded frames (0.00–5.27 s) → 107 frames at 20 fps
MOTION np-press-crawl: motion +1.60 … +2.60 s after the tap (1.00 s, 7 changed frames of 107; largest change 53.2 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.10s'), ('75', '+2.35s'), ('end', '+3.00s'), ('at0.5', '+2.10s'), ('at1.0', '+2.60s'), ('at1.5', '+3.10s')]; sheet 22 frames
NP-crawl first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
ROT np-crawl: turned (0 → 1): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" co
ROT np-crawl: back (0): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" ; FATAL(any process)=0 of the app=0 ANR=0
NP-crawl CACHED article reopened: page label after [ 1754 1771 1669 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-crawl (dev): FRAMES: 9 recorded frames (0.00–2.67 s) → 55 frames at 20 fps
MOTION np-cached-crawl: motion +1.90 … +2.30 s after the tap (0.40 s, 3 changed frames of 55; largest change 52.4 % of the screen); picks [('25', '+2.00s'), ('mid', '+2.10s'), ('75', '+2.20s'), ('end', '+2.40s')]; sheet 18 frames
NET the app's connections DROPPED (uid 10077): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-crawl (dev): FRAMES: 75 recorded frames (0.00–9.00 s) → 181 frames at 20 fps
MOTION np-press-slow-crawl: motion +1.80 … +8.65 s after the tap (6.85 s, 67 changed frames of 181; largest change 57.9 % of the screen); picks [('25', '+3.50s'), ('mid', '+5.20s'), ('75', '+6.90s'), ('end', '+8.70s'), ('at1', '+2.80s'), ('at2', '+3.80s'), ('at3', '+4.80s'), ('at5', '+6.80s'), ('at6', '+7.80s')]; sheet 28 frames
NP-crawl second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-crawl. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-crawl (dev): FRAMES: 100 recorded frames (0.00–11.96 s) → 241 frames at 20 fps
MOTION tl-crawl: motion +1.35 … +9.30 s after the tap (7.95 s, 57 changed frames of 241; largest change 24.3 % of the screen); picks [('25', '+3.30s'), ('mid', '+5.30s'), ('75', '+7.30s'), ('end', '+9.70s'), ('at0.9', '+2.25s'), ('at1.3', '+2.65s'), ('at2.2', '+3.55s')]; sheet 37 frames
TIMELINE-crawl jank (4 recorded swipes): frames 100, janky 98 (98.00%), p50 150ms, p90 200ms, p95 200ms, p99 200ms, slow UI thread 61
ROT tl-crawl: turned (0 → 1): front app; content-desc="1927. Въздържателно дружество „Борба“. Основано от активни читалищни дейци с председател Илия Христов. Беседи, реферати и театрални пост
ROT tl-crawl: back (0): front app; content-desc="1927. Въздържателно дружество „Борба“. Основано от активни читалищни дейци с председател Илия Христов. Бес; FATAL(any process)=0 of the app=0 ANR=0
## B-join-crawl. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=0
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-crawl before: consent [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line absent
REC an-join-heart-crawl (dev): FRAMES: 36 recorded frames (0.00–8.68 s) → 184 frames at 20 fps
MOTION join-heart-crawl: motion +1.45 … +3.20 s after the tap (1.75 s, 16 changed frames of 184; largest change 12.7 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.30s'), ('75', '+2.75s'), ('end', '+3.60s'), ('at0.6', '+2.05s'), ('at1.2', '+2.65s'), ('at2', '+3.45s')]; sheet 33 frames
JOIN-crawl after the consent tap: consent [checkable=true checked=true bounds=[42,1261][1038,1525]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 0
ROT join-crawl: turned (0 → 1): front app; text="Библиотека" text="Фолклорна група" text="Народни танци" text="„Яворски хлапета“" text="Клубове и кръжоци" 
ROT join-crawl: back (0): front app; text="ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ)" text="Библиотека" text="Фолклорна група" text="Народни танци" ; FATAL(any process)=0 of the app=0 ANR=0
JOIN-crawl consent unticked again: [checkable=true checked=false bounds=[42,1261][1038,1525]]; ready line hidden
JOIN-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-crawl. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-crawl: save @ 778 1958, the canvas on the screen [42 252 1038 1248]
REC an-emb-knot-crawl (dev): FRAMES: 28 recorded frames (0.00–6.11 s) → 123 frames at 20 fps
MOTION emb-knot-crawl: motion +1.70 … +3.30 s after the tap (1.60 s, 13 changed frames of 123; largest change 6.2 % of the screen); in the box 42 252 1038 1248: changes +1.95 … +5.35 s (12 changed frames, 3.40 s); picks [('25', '+2.10s'), ('mid', '+2.50s'), ('75', '+2.90s'), ('end', '+3.70s'), ('at0.4', '+2.10s'), ('at0.8', '+2.50s'), ('at1.2', '+2.90s'), ('at1.6', '+3.30s')]; sheet 26 frames
EMB-crawl after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
ROT emb-crawl: turned (0 → 1): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="
ROT emb-crawl: back (0): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="; FATAL(any process)=0 of the app=0 ANR=0
EMB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-season-crawl. Home after a cold start on: 041510002027.00:spring 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:44 EET
TZ: Fri 2026-12-18 22:44:15 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 22:44:17 EET 2026
REC an-season-spring-crawl (dev): FRAMES: 138 recorded frames (0.00–19.88 s) → 400 frames at 20 fps
MOTION season-spring-crawl: motion +1.90 … +9.90 s after the tap (8.00 s, 52 changed frames of 400; largest change 87.1 % of the screen); picks [('25', '+3.90s'), ('mid', '+5.90s'), ('75', '+7.90s'), ('end', '+10.30s'), ('at3', '+4.90s'), ('at5', '+6.90s'), ('at7', '+8.90s'), ('at9', '+10.90s'), ('at11', '+12.90s')]; sheet 50 frames
SCENE season-spring-crawl: SCENEAT header +3.65 s, scene +3.95 s, delay 0.30 s (expected ≥ 0.9 s); final scene ink 12.0 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-spring-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-spring-crawl (2026-12-18 22:44 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк
ROT dates-spring-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-spring-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Fri Dec 18 22:45:14 EET 2026
REC an-season-summer-crawl (dev): FRAMES: 138 recorded frames (0.00–19.96 s) → 402 frames at 20 fps
MOTION season-summer-crawl: motion +1.80 … +9.80 s after the tap (8.00 s, 53 changed frames of 402; largest change 52.7 % of the screen); picks [('25', '+3.80s'), ('mid', '+5.80s'), ('75', '+7.80s'), ('end', '+10.20s'), ('at3', '+4.80s'), ('at5', '+6.80s'), ('at7', '+8.80s'), ('at9', '+10.80s'), ('at11', '+12.80s')]; sheet 50 frames
SCENE season-summer-crawl: SCENEAT header +3.30 s, scene +3.50 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 11.8 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE season-summer-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-summer-crawl (2026-12-18 22:45 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк
ROT dates-summer-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-summer-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Fri 2026-12-18 20:46 UTC
device date now: Fri Dec 18 20:46:13 UTC 2026
B-season-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-crawl. Home after a cold start on: 050610002027.00:gergyovden 110110002026.00:enlighteners (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:46 EET
TZ: Fri 2026-12-18 22:46:39 EET; persist.sys.timezone Europe/Sofia
device date now: Fri Dec 18 22:46:41 EET 2026
REC an-holiday-gergyovden-crawl (dev): FRAMES: 137 recorded frames (0.00–19.81 s) → 399 frames at 20 fps
MOTION holiday-gergyovden-crawl: motion +1.85 … +9.85 s after the tap (8.00 s, 54 changed frames of 399; largest change 86.5 % of the screen); picks [('25', '+3.85s'), ('mid', '+5.85s'), ('75', '+7.85s'), ('end', '+10.25s'), ('at3', '+4.85s'), ('at5', '+6.85s'), ('at7', '+8.85s'), ('at9', '+10.85s'), ('at11', '+12.85s')]; sheet 52 frames
SCENE holiday-gergyovden-crawl: SCENEAT header +3.35 s, scene +3.55 s, delay 0.20 s (expected ≥ 0.9 s); final scene ink 12.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-gergyovden-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-gergyovden-crawl (2026-12-18 22:47 EET): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк
ROT dates-gergyovden-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-gergyovden-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Sun Nov  1 10:00:02 EET 2026
REC an-holiday-enlighteners-crawl (dev): FRAMES: 136 recorded frames (0.00–19.95 s) → 402 frames at 20 fps
MOTION holiday-enlighteners-crawl: motion +1.95 … +4.55 s after the tap (2.60 s, 16 changed frames of 402; largest change 94.3 % of the screen); picks [('25', '+2.60s'), ('mid', '+3.25s'), ('75', '+3.90s'), ('end', '+4.95s'), ('at3', '+4.95s'), ('at5', '+6.95s'), ('at7', '+8.95s'), ('at9', '+10.95s'), ('at11', '+12.95s')]; sheet 53 frames
SCENE holiday-enlighteners-crawl: SCENEAT header +3.25 s, scene +3.50 s, delay 0.25 s (expected ≥ 0.9 s); final scene ink 11.2 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE holiday-enlighteners-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-crawl (2026-11-01 10:00 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
ROT dates-enlighteners-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-enlighteners-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-11-01 08:00 UTC
device date now: Fri Dec 18 20:48:38 UTC 2026
B-holiday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-crawl. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:49 EET
TZ: Fri 2026-12-18 22:49:04 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-crawl (dev): FRAMES: 137 recorded frames (0.00–19.93 s) → 401 frames at 20 fps
MOTION birthday-birthday-crawl: motion +1.90 … +9.90 s after the tap (8.00 s, 54 changed frames of 401; largest change 83.4 % of the screen); picks [('25', '+3.90s'), ('mid', '+5.90s'), ('75', '+7.90s'), ('end', '+10.30s'), ('at3', '+4.90s'), ('at5', '+6.90s'), ('at7', '+8.90s'), ('at9', '+10.90s'), ('at11', '+12.90s')]; sheet 51 frames
SCENE birthday-birthday-crawl: SCENEAT header +3.35 s, scene +3.40 s, delay 0.05 s (expected ≥ 0.9 s); final scene ink 15.8 % [messages icon 965 130 1028 193, scene box 834 132 952 253]
SCENE birthday-birthday-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-crawl (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY crawl: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY crawl: „На този ден“ hidden (expected)
ROT dates-birthday-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-birthday-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 20:50:11 UTC 2026
B-birthday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-crawl. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-crawl (dev): FRAMES: 31 recorded frames (0.00–5.31 s) → 107 frames at 20 fps
MOTION onb-door-crawl: motion +1.80 … +5.00 s after the tap (3.20 s, 17 changed frames of 107; largest change 99.2 % of the screen); picks [('25', '+2.60s'), ('mid', '+3.40s'), ('75', '+4.20s'), ('end', '+5.00s'), ('at1', '+2.80s'), ('at2', '+3.80s'), ('at3', '+4.80s'), ('at4', '+5.00s')]; sheet 20 frames
ONB-crawl page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
ROT onb1-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 1 от 3" text="Напред" 
ROT onb1-crawl: back (0): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — вина; FATAL(any process)=0 of the app=0 ANR=0
REC an-onb-book-crawl (dev): FRAMES: 18 recorded frames (0.00–4.98 s) → 125 frames at 20 fps
MOTION onb-book-crawl: motion +1.50 … +2.95 s after the tap (1.45 s, 11 changed frames of 125; largest change 16.5 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.20s'), ('75', '+2.55s'), ('end', '+3.35s'), ('at0.6', '+2.10s'), ('at1.2', '+2.70s'), ('at2', '+3.50s')]; sheet 24 frames
ONB-crawl page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-crawl (dev): FRAMES: 15 recorded frames (0.00–3.91 s) → 79 frames at 20 fps
MOTION onb-horo-crawl: motion +1.60 … +3.60 s after the tap (2.00 s, 13 changed frames of 79; largest change 31.9 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.60s'), ('75', '+3.10s'), ('end', '+3.60s'), ('at0.6', '+2.20s'), ('at1.2', '+2.80s'), ('at2', '+3.60s')]; sheet 17 frames
ONB-crawl page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ROT onb3-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 3 от 3" text="Вход с читателски данни" text="Продължи без вход" 
ROT onb3-crawl: back (0): front app; text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телеф; FATAL(any process)=0 of the app=0 ANR=0
ONB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.54)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=33 ellipsized=0 | Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=25 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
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
CRAWL home/1 '18–23' @ 409 1429 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1400 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 895 1731 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 1939 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Сградата на читалището в Яворец' @ 860 1939 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 10 targets: 18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1282 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 900 1580 → app; back arrow no; tabs visible; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 1903 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 1903 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 1903 → app; back arrow no; tabs visible; text="Събития" text="Галерия" text="За читалището" text="Контакти" text="КАЛЕНДАР" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 10 targets: Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/3 'Пътят на пътя' @ 194 1922 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1922 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1922 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 9 targets: Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Място 1' @ 230 1797 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1797 → app; back arrow no; tabs visible; content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният изгрева" text="НАЙ-ЧЕТЕНИ И НОВИ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1797 → app; back arrow no; tabs visible; content-desc="Снимка 1" text="Фотодокументална изложба" text="9 снимки" content-desc="Фолклорен състав при читалището" text="БИБЛИОТЕКА" ; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more/0 'Събития' @ 411 366 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 668 366 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 925 366 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 540 666 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 818 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 970 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1122 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1274 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1544 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васил Левски – 1922“ е общес; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1775 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.54 (2001400)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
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
EVENTS list: hints [text="след 2 дни" text="след 3 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=46 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=50 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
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
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Палитра · Яворец · Яворец · Злато и жито · Левски · Зелено и сребро
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.54 (2001400) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1667|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1865|FIELD [0888000000] focused=false y=2063|FIELD [test@] focused=true y=2261|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1125|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1323|FIELD [0888000000] focused=false y=1521|FIELD [test@] focused=true y=1719|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=387|FIELD [0888000000] focused=false y=585|FIELD [test@] focused=true y=783|FIELD [] focused=false y=1669|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=422|FIELD [0888000000] focused=false y=620|FIELD [test@] focused=true y=818|FIELD [] focused=false y=1596|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=11 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=19 ellipsized=0 | ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=417|FIELD [с. Яворец, ул. Тестова 1] focused=false y=615|FIELD [0888000000] focused=false y=813|FIELD [test@] focused=false y=1011|FIELD [Родител Тестов] focused=true y=1897|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов · Име на родител / настойник *
JOIN dark: FIELD [Родител Тестов] focused=true y=765|FIELD [] focused=false y=1543|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1931][1038,2195]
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
CAP gsearch/01-home-collapsed: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Гласът на реката · Петър Георгиев · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=27 ellipsized=0 | Гласът на реката · Петър Георгиев · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Снимка 1 · Фотодокументална изложба · 9 снимки · Фолклорен състав при читалищ · БИБЛИОТЕКА · Нови постъпления
SEARCH 'кога работи библиотеката': quick answer absent; [Новини] cx=760 (70% of W) bounds=(699, 2190, 822, 2232)|
    texts: content-desc="Снимка 1" text="Фотодокументална изложба" text="9 снимки" content-desc="Фолклорен състав при читалището" text="БИБЛИОТЕКА" text="Нови постъпления" text="Към каталога" text="Читалище · Затворено · отваря в понеделник в 08:00" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" content-desc="Черният изгрева" text="НАЙ-ЧЕТЕНИ И НОВИ" text="За теб" content-desc="Пътят на пътя" content-desc="Огънят на здрача" 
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
A11Y AGG: 68 screens analysed, 0 dumps failed; totals MISSING=13 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=45
== MISSING: 11 distinct
   View@[1045,222][1080,348]  [2 screens: e-02-list-2, e-03-list-3]
   View@[860,2267][1059,2274]  [2 screens: 01-home-collapsed, 02-expanded-empty]
   View@[0,471][1001,577]  [1 screens: tab-catalog-2]
   View@[913,2037][1039,2082]  [1 screens: tab-news-2]
   View@[42,231][1038,245]  [1 screens: tab-more-2]
   View@[1045,390][1080,516]  [1 screens: e-01-list]
   View@[42,1938][524,2274]  [1 screens: g-02-albums-scrolled]
   View@[556,1938][1038,2274]  [1 screens: g-02-albums-scrolled]
   View@[0,2243][1080,2274]  [1 screens: m-10-notifications]
   View@[84,2271][408,2274]  [1 screens: 54-minor-parent]
   View@[429,2271][842,2274]  [1 screens: 54-minor-parent]
== SMALL: 29 distinct
   'Всички'  [5 screens: 11-collapsed-dark, b-10-off-shelf, e-03-list-3, tab-home, tab-news-2]
   ''  [5 screens: 01-home-collapsed, 02-expanded-empty, 54-minor-parent, tab-more-2, tab-news-2]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Клубове и кръжоци'  [2 screens: 53-org, 62-dark-2]
   'Доброволчество'  [2 screens: 53-org, 62-dark-2]
   'Фолклорен състав при читалищет'  [1 screens: tab-home-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Полица'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
   'Събитие'  [1 screens: tab-news-2]
   'Белият дома'  [1 screens: b-20-grouped]
   'Времето на спомените'  [1 screens: b-20-grouped]
contact sheets: 41 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 803 мс, последен 803 мс | Пълно показване: медиана 803 мс, последно 803 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 803 мс, последен 803 мс" text="Пълно показване: медиана 803 мс, последно 803 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5371', '7081', '10906', '11325', '11757', '11960', '12407', '12878', '13092', '13599', '13869']): 200 in 87 groups
      60  E/ResourceType: Style contains key with bad entry: #
      17  E/eglCodecCommon: glUtilsParamSize: unknow param #
      14  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      14  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/GooglePlayServicesUtil: Google Play services out of date for org.chyavorec.app.  Requires # but found #
       4  W/GoogleApiManager: The service for sm# is not available: z#{statusCode=SERVICE_VERSION_UPDATE_REQUIRED, resolution=null, message=
       2  W/ConnectionStatusConfig: Dynamic lookup for intent failed for action: com.google.android.gms.chimera.container.moduleinstall.ModuleInst
       2  W/GmsClient: unable to connect to service: com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.STAR
       2  W/BasicSecureTextField: 	at q#.a(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       2  W/BasicSecureTextField: 	at g#.d(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       2  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#d#-e#-#eca-#d#c-#bb#e#c#ea#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ec#e#-#b#-#c-#c#-b#d#b#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#b-#e#e-#a#a-aa#-#b#b#e#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ce#-#-#b-a#a-#e#baa#c, generation=#)
       1  W/LibraryVersion: Failed to get app version for libraryName: play-services-code-scanner
       1  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       1  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       1  W/BasicSecureTextField: 	at hs#.a(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       1  W/BasicSecureTextField: 	at hs#.d(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       1  W/BasicSecureTextField: 	at qp#.invoke(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       1  W/BasicSecureTextField: 	at px#.c(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       1  W/BasicSecureTextField: 	at px#.invoke(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       1  W/BasicSecureTextField: 	at y#.c(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       1  W/BasicSecureTextField: 	at sp#.a(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
       1  W/BasicSecureTextField: 	at qp#.f(r#-map-id-#caf#a#f#ee#a#bd#f#f#e#f#bd#de#fa#e#:#)
contact sheets: 42 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5371', '7081', '10906', '11325', '11757', '11960', '12407', '12878', '13092', '13599', '13869']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 16
   skipped-frames events=16 max=49 total=599
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'SIGNAL': 2} → crashes.txt
```

## w34f_36x

```
part w34f_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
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
first-install catalogue results after 5377 ms
## N0. The wave 34 screens on a phone (1.2.54, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0); each screen turned to landscape and back
## B-worm-crawl. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-crawl: „За теб“ after 5 swipes; HDR 'За теб': text 1771..1841 (h 70 px), next node top 1883 (gap 42 px)
REC an-worm-home-crawl (emu): FRAMES: 121 recorded frames (0.00–8.38 s) → 168 frames at 20 fps
MOTION worm-home-crawl: motion +1.45 … +5.15 s after the tap (3.70 s, 9 changed frames of 168; largest change 63.7 % of the screen); picks [('25', '+2.35s'), ('mid', '+3.30s'), ('75', '+4.20s'), ('end', '+5.55s'), ('at0.8', '+2.25s'), ('at1.2', '+2.65s'), ('at1.8', '+3.25s'), ('at2.5', '+3.95s')]; sheet 27 frames
WORM-crawl after: HDR 'За теб': text 1865..1935 (h 70 px), next node top 1977 (gap 42 px)
ROT worm-home-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT worm-home-crawl: back (0): front app; text="18–23" text="ДЕК" text="Коледни тържества в читалището и ДГ „Дъга“." text="КОЛЕДНО" ; FATAL(any process)=0 of the app=0 ANR=0
## B-surprise-crawl. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-crawl (emu): FRAMES: 115 recorded frames (0.00–9.73 s) → 196 frames at 20 fps
MOTION worm-surprise-crawl: motion +2.90 … +7.40 s after the tap (4.50 s, 11 changed frames of 196; largest change 88.7 % of the screen); picks [('25', '+4.00s'), ('mid', '+5.15s'), ('75', '+6.25s'), ('end', '+7.80s'), ('at2', '+4.90s'), ('at3', '+5.90s'), ('at4', '+6.90s')]; sheet 30 frames
SURPRISE-crawl: text="Още една" text="Към книгата" 
ROT surprise-crawl: turned (0 → 1): front app; content-desc="Предложение: Дългият вятъра — Тодор Русев" text="Още една" text="Към книгата" content-desc="Затвори" 
ROT surprise-crawl: back (0): front app; content-desc="Предложение: Дългият вятъра — Тодор Русев" text="Още една" text="Към книгата" content-desc="Затвори" ; FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-crawl. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
REC an-quiz-q1-crawl (emu): FRAMES: 114 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION quiz-q1-crawl: motion +1.45 … +3.20 s after the tap (1.75 s, 7 changed frames of 125; largest change 12.6 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.30s'), ('75', '+2.75s'), ('end', '+3.60s'), ('at0.5', '+1.95s'), ('at1.0', '+2.45s')]; sheet 27 frames
QUIZ-crawl q1: RIGHT (recording quiz-q1-crawl: kaval expected)
ROT quiz-crawl: turned (0 → 1): front app; text="Въпрос 1 от 5" text="Коя от тези книги е написана от Нора Робъртс?" text="Град на демони" text="Мечтатели" text="Лятно щастие по време на път" 
ROT quiz-crawl: back (0): front app; text="Въпрос 1 от 5" text="Коя от тези книги е написана от Нора Робъртс?" text="Град на демони" text="Мечтатели" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-quiz-q2-crawl (emu): FRAMES: 116 recorded frames (0.00–6.18 s) → 124 frames at 20 fps
MOTION quiz-q2-crawl: motion +1.55 … +2.85 s after the tap (1.30 s, 5 changed frames of 124; largest change 19.7 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.20s'), ('75', '+2.50s'), ('end', '+3.25s'), ('at0.5', '+2.05s'), ('at1.0', '+2.55s')]; sheet 24 frames
QUIZ-crawl q2: WRONG (recording quiz-q2-crawl: jug expected)
REC an-quiz-q3-crawl (emu): FRAMES: 115 recorded frames (0.00–6.19 s) → 125 frames at 20 fps
MOTION quiz-q3-crawl: motion +1.40 … +2.95 s after the tap (1.55 s, 6 changed frames of 125; largest change 18.4 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.15s'), ('75', '+2.55s'), ('end', '+3.35s'), ('at0.5', '+1.90s'), ('at1.0', '+2.40s')]; sheet 25 frames
QUIZ-crawl q3: WRONG (recording quiz-q3-crawl: jug expected)
REC an-quiz-q4-crawl (emu): FRAMES: 114 recorded frames (0.00–6.22 s) → 125 frames at 20 fps
MOTION quiz-q4-crawl: motion +1.50 … +3.20 s after the tap (1.70 s, 6 changed frames of 125; largest change 20.6 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.35s'), ('75', '+2.75s'), ('end', '+3.60s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s')]; sheet 25 frames
QUIZ-crawl q4: WRONG (recording quiz-q4-crawl: jug expected)
REC an-quiz-q5-crawl (emu): FRAMES: 116 recorded frames (0.00–6.21 s) → 125 frames at 20 fps
MOTION quiz-q5-crawl: motion +1.55 … +3.00 s after the tap (1.45 s, 5 changed frames of 125; largest change 20.9 % of the screen); picks [('25', '+1.90s'), ('mid', '+2.25s'), ('75', '+2.60s'), ('end', '+3.40s'), ('at0.5', '+2.05s'), ('at1.0', '+2.55s')]; sheet 25 frames
QUIZ-crawl q5: WRONG (recording quiz-q5-crawl: jug expected)
REC an-quiz-result-partial-crawl (emu): FRAMES: 188 recorded frames (0.00–9.29 s) → 187 frames at 20 fps
MOTION quiz-result-partial-crawl: motion +2.15 … +3.45 s after the tap (1.30 s, 4 changed frames of 187; largest change 30.7 % of the screen); picks [('25', '+2.45s'), ('mid', '+2.80s'), ('75', '+3.10s'), ('end', '+3.85s'), ('at0.8', '+2.95s'), ('at1.5', '+3.65s')]; sheet 29 frames
QUIZ-crawl result (pass 1): text="Утре ще е по-добре — Яворец има още какво да разкаже." text="1/5" text="1 верни от 5" text="Избродирай отговорите" text="Серия: 1 ден подред" text="Нови въпроси — утре." text="Сподели резултата" text="Затвори" 
QUIZ-crawl answers learned: Град на демони|Дружество „Воля“|Джулия Стаг|1922|1900|
QUIZ-crawl: one pass only
## B-np-crawl. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-crawl (emu): FRAMES: 218 recorded frames (0.00–11.92 s) → 239 frames at 20 fps
MOTION np-press-crawl: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 239; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at0.5', '+0.95s'), ('at1.0', '+1.45s'), ('at1.5', '+1.95s')]; sheet 32 frames
NP-crawl first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
ROT np-crawl: turned (0 → 1): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" co
ROT np-crawl: back (0): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" ; FATAL(any process)=0 of the app=0 ANR=0
NP-crawl CACHED article reopened: page label after [ 2902 3258 2829 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-crawl (emu): FRAMES: 108 recorded frames (0.00–6.20 s) → 125 frames at 20 fps
MOTION np-cached-crawl: motion +2.35 … +3.50 s after the tap (1.15 s, 4 changed frames of 125; largest change 37.5 % of the screen); picks [('25', '+2.60s'), ('mid', '+2.90s'), ('75', '+3.20s'), ('end', '+3.90s')]; sheet 29 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-crawl (emu): FRAMES: 206 recorded frames (0.00–13.96 s) → 280 frames at 20 fps
MOTION np-press-slow-crawl: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 280; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at1', '+1.45s'), ('at2', '+2.45s'), ('at3', '+3.45s'), ('at5', '+5.45s'), ('at6', '+6.45s')]; sheet 36 frames
NP-crawl second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-crawl. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-crawl (emu): FRAMES: 146 recorded frames (0.00–11.99 s) → 241 frames at 20 fps
MOTION tl-crawl: motion +1.50 … +9.20 s after the tap (7.70 s, 27 changed frames of 241; largest change 24.1 % of the screen); picks [('25', '+3.40s'), ('mid', '+5.35s'), ('75', '+7.25s'), ('end', '+9.60s'), ('at0.9', '+2.40s'), ('at1.3', '+2.80s'), ('at2.2', '+3.70s')]; sheet 36 frames
TIMELINE-crawl jank (4 recorded swipes): frames 48, janky 48 (100.00%), p50 500ms, p90 700ms, p95 800ms, p99 950ms, slow UI thread 39
ROT tl-crawl: turned (0 → 1): front app; content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата го утвърждава на 1 май 1924 г. 
ROT tl-crawl: back (0): front app; content-desc="1923–1924. Устав и държавно признание. Уставът е приет на 22 януари 1923 г. Министерството на просветата г; FATAL(any process)=0 of the app=0 ANR=0
## B-join-crawl. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-crawl before: consent [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line absent
REC an-join-heart-crawl (emu): FRAMES: 145 recorded frames (0.00–9.37 s) → 188 frames at 20 fps
MOTION join-heart-crawl: motion +1.60 … +4.30 s after the tap (2.70 s, 9 changed frames of 188; largest change 20.5 % of the screen); picks [('25', '+2.25s'), ('mid', '+2.95s'), ('75', '+3.60s'), ('end', '+4.70s'), ('at0.6', '+2.20s'), ('at1.2', '+2.80s'), ('at2', '+3.60s')]; sheet 32 frames
JOIN-crawl after the consent tap: consent [checkable=true checked=true bounds=[42,1324][1038,1588]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
ROT join-crawl: turned (0 → 1): front app; text="Библиотека" text="Фолклорна група" text="Народни танци" text="„Яворски хлапета“" text="Клубове и кръжоци" 
ROT join-crawl: back (0): front app; text="ИНТЕРЕСУВА МЕ (ПО ЖЕЛАНИЕ)" text="Библиотека" text="Фолклорна група" text="Народни танци" ; FATAL(any process)=0 of the app=0 ANR=0
JOIN-crawl consent unticked again: [checkable=true checked=false bounds=[42,1324][1038,1588]]; ready line hidden
JOIN-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-crawl. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-crawl: save @ 779 2023, the canvas on the screen [42 317 1038 1313]
REC an-emb-knot-crawl (emu): FRAMES: 127 recorded frames (0.00–8.31 s) → 167 frames at 20 fps
MOTION emb-knot-crawl: motion +2.30 … +4.25 s after the tap (1.95 s, 6 changed frames of 167; largest change 6.3 % of the screen); in the box 42 317 1038 1313: changes +2.80 … +6.55 s (6 changed frames, 3.75 s); picks [('25', '+2.75s'), ('mid', '+3.25s'), ('75', '+3.75s'), ('end', '+4.65s'), ('at0.4', '+2.70s'), ('at0.8', '+3.10s'), ('at1.2', '+3.50s'), ('at1.6', '+3.90s')]; sheet 26 frames
EMB-crawl after save: snackbar []; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" con
ROT emb-crawl: turned (0 → 1): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="
ROT emb-crawl: back (0): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="; FATAL(any process)=0 of the app=0 ANR=0
EMB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-season-crawl. Home after a cold start on: 041510002027.00:spring 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:48 EET
TZ: Fri 2026-12-18 22:48:19 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Apr 15 10:00:02 EEST 2027
REC an-season-spring-crawl (emu): FRAMES: 216 recorded frames (0.00–19.98 s) → 400 frames at 20 fps
MOTION season-spring-crawl: motion +0.00 … +3.70 s after the tap (3.70 s, 8 changed frames of 400; largest change 18.3 % of the screen); picks [('25', '+0.90s'), ('mid', '+1.85s'), ('75', '+2.75s'), ('end', '+4.10s'), ('at3', '+3.00s'), ('at5', '+5.00s'), ('at7', '+7.00s'), ('at9', '+9.00s'), ('at11', '+11.00s')]; sheet 51 frames
SCENE season-spring-crawl: SCENEAT header +10.85 s, scene +15.80 s, delay 4.95 s (expected ≥ 0.9 s); final scene ink 10.6 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-spring-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 8.3 %
DATE season-spring-crawl (2027-04-15 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
ROT dates-spring-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-spring-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Thu Jul  8 10:00:02 EEST 2027
REC an-season-summer-crawl (emu): FRAMES: 202 recorded frames (0.00–20.07 s) → 402 frames at 20 fps
MOTION season-summer-crawl: motion +0.40 … +4.55 s after the tap (4.15 s, 13 changed frames of 402; largest change 85.3 % of the screen); picks [('25', '+1.40s'), ('mid', '+2.45s'), ('75', '+3.50s'), ('end', '+4.95s'), ('at3', '+3.40s'), ('at5', '+5.40s'), ('at7', '+7.40s'), ('at9', '+9.40s'), ('at11', '+11.40s')]; sheet 53 frames
SCENE season-summer-crawl: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE season-summer-crawl colours: final frame, scene box: yellow 3.5 %, red 0.0 %, green 4.7 %
DATE season-summer-crawl (2027-07-08 10:00 EEST): greeting []; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Няма интернет връзка. Показваме последно наличните данни." 
ROT dates-summer-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-summer-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 20:50:54 UTC 2026
B-season-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-holiday-crawl. Home after a cold start on: 050610002027.00:gergyovden 110110002026.00:enlighteners (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:51 EET
TZ: Fri 2026-12-18 22:51:36 EET; persist.sys.timezone Europe/Sofia
device date now: Thu May  6 10:00:02 EEST 2027
REC an-holiday-gergyovden-crawl (emu): FRAMES: 216 recorded frames (0.01–20.14 s) → 403 frames at 20 fps
MOTION holiday-gergyovden-crawl: motion -0.04 … +7.41 s after the tap (7.45 s, 18 changed frames of 403; largest change 89.4 % of the screen); picks [('25', '+1.81s'), ('mid', '+3.66s'), ('75', '+5.51s'), ('end', '+7.81s'), ('at3', '+2.96s'), ('at5', '+4.96s'), ('at7', '+6.96s'), ('at9', '+8.96s'), ('at11', '+10.96s')]; sheet 53 frames
SCENE holiday-gergyovden-crawl: SCENEAT header +10.96 s, scene +11.11 s, delay 0.15 s (expected ≥ 0.9 s); final scene ink 13.9 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-gergyovden-crawl colours: final frame, scene box: yellow 0.0 %, red 0.1 %, green 6.7 %
DATE holiday-gergyovden-crawl (2027-05-06 10:00 EEST): greeting [text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" text="Ден на храбростта и празник на Българската армия." text="Имен ден: Георги, Гергана, Галя, Ганка, Гинка и Генчо" text="Всички имена (18)" content-desc="Изп
ROT dates-gergyovden-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-gergyovden-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит Гергьовден!" ; FATAL(any process)=0 of the app=0 ANR=0
device date now: Sun Nov  1 10:00:02 EET 2026
REC an-holiday-enlighteners-crawl (emu): FRAMES: 208 recorded frames (0.00–20.17 s) → 404 frames at 20 fps
MOTION holiday-enlighteners-crawl: motion -0.05 … +7.90 s after the tap (7.95 s, 19 changed frames of 404; largest change 90.9 % of the screen); picks [('25', '+1.90s'), ('mid', '+3.90s'), ('75', '+5.90s'), ('end', '+8.30s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 53 frames
SCENE holiday-enlighteners-crawl: SCENEAT header +16.05 s, scene +16.45 s, delay 0.40 s (expected ≥ 0.9 s); final scene ink 13.7 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE holiday-enlighteners-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE holiday-enlighteners-crawl (2026-11-01 10:01 EET): greeting [text="Ден на народните будители" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" text="Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!" text="Имен ден: Аргир" content-desc="Изпрати честитка" co
ROT dates-enlighteners-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-enlighteners-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Ден на народните будители" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-11-01 08:01 UTC
device date now: Fri Dec 18 20:54:13 UTC 2026
B-holiday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-crawl. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:54 EET
TZ: Fri 2026-12-18 22:54:58 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-crawl (emu): FRAMES: 215 recorded frames (0.00–20.28 s) → 406 frames at 20 fps
MOTION birthday-birthday-crawl: motion -0.10 … +1.00 s after the tap (1.10 s, 4 changed frames of 406; largest change 84.9 % of the screen); picks [('25', '+0.15s'), ('mid', '+0.45s'), ('75', '+0.70s'), ('end', '+1.40s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 53 frames
SCENE birthday-birthday-crawl: SCENEAT header +14.35 s, scene +14.90 s, delay 0.55 s (expected ≥ 0.9 s); final scene ink 15.1 % [messages icon 965 195 1028 258, scene box 834 197 952 318]
SCENE birthday-birthday-crawl colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-crawl (2026-12-17 10:01 EET): greeting [text="Честит рожден ден, читалище!" ]; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" text="Днес читалището в Яворец навършва 104 години — от 17 декември 1922 г. Благодарим ти, че си част от него!" text="Имен ден: Даниел, Даниела, Данаи
BIRTHDAY crawl: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY crawl: „На този ден“ hidden (expected)
ROT dates-birthday-crawl: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-birthday-crawl: back (0): front app; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Честит рожден ден, читалище!" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 20:56:26 UTC 2026
B-birthday-crawl: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-crawl. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-crawl (emu): FRAMES: 127 recorded frames (0.00–12.12 s) → 243 frames at 20 fps
MOTION onb-door-crawl: motion +0.70 … +2.05 s after the tap (1.35 s, 5 changed frames of 243; largest change 8.8 % of the screen); picks [('25', '+1.00s'), ('mid', '+1.35s'), ('75', '+1.70s'), ('end', '+2.45s'), ('at1', '+1.70s'), ('at2', '+2.70s'), ('at3', '+3.70s'), ('at4', '+4.70s')]; sheet 36 frames
ONB-crawl page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
ROT onb1-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 1 от 3" text="Напред" 
ROT onb1-crawl: back (0): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — вина; FATAL(any process)=0 of the app=0 ANR=0
REC an-onb-book-crawl (emu): FRAMES: 135 recorded frames (0.00–8.23 s) → 165 frames at 20 fps
MOTION onb-book-crawl: motion +2.15 … +4.20 s after the tap (2.05 s, 7 changed frames of 165; largest change 14.7 % of the screen); picks [('25', '+2.65s'), ('mid', '+3.15s'), ('75', '+3.65s'), ('end', '+4.60s'), ('at0.6', '+2.75s'), ('at1.2', '+3.35s'), ('at2', '+4.15s')]; sheet 30 frames
ONB-crawl page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-crawl (emu): FRAMES: 121 recorded frames (0.00–8.28 s) → 166 frames at 20 fps
MOTION onb-horo-crawl: motion +3.25 … +5.30 s after the tap (2.05 s, 5 changed frames of 166; largest change 32.2 % of the screen); picks [('25', '+3.75s'), ('mid', '+4.25s'), ('75', '+4.75s'), ('end', '+5.70s'), ('at0.6', '+3.85s'), ('at1.2', '+4.45s'), ('at2', '+5.25s')]; sheet 30 frames
ONB-crawl page 3: text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телефона. Наклони го — фолиото блести." text="Вход и читателска карта" text="Влез с д
ROT onb3-crawl: turned (0 → 1): front app; text="Пропусни" content-desc="Страница 3 от 3" text="Вход с читателски данни" text="Продължи без вход" 
ROT onb3-crawl: back (0): front app; text="Пропусни" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти в телеф; FATAL(any process)=0 of the app=0 ANR=0
ONB-crawl: FATAL(any process)=0 of the app=0 ANR=0
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.54)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Последни новини · СЪБИТИЕ · · 15 декември 2026 г. · Коледна магия в Яворец – теа · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.54)
CRAWL home page 0: 0 targets: 
CRAWL home page 1: 11 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|
CRAWL home/1 'СЪБИТИЕ' @ 449 487 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Събития' @ 166 1088 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Галерия' @ 415 1088 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'За читалището' @ 664 1109 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Контакти' @ 913 1088 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички' @ 970 1415 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1653 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1624 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 897 1955 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 30  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайт; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 2083 → app; back arrow yes; tabs hidden; text="ц" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: stopped after 10 targets
CRAWL home page 2: 0 targets: 
CRAWL home page 3: 4 targets: Всички|Книги|Новини|Събития|
CRAWL home/3 'Книги' @ 379 389 → app; back arrow yes; tabs hidden; text="Св" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Новини' @ 612 389 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 30" content-desc="Затвори" text="1 / 30" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 10 targets: Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Към каталога' @ 902 346 → app; back arrow no; tabs visible; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Дъхът на спомените — том 3' @ 194 725 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Гласът на реката' @ 536 725 → app; back arrow no; tabs visible; text="Нови постъпления" text="Към каталога" text="Читалище · Затворено · отваря в понеделник в 08:00" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на ре; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Забравеният морето — том 3' @ 878 725 → app; back arrow yes; tabs hidden; text="Забравеният морето — том 3" text="Анета Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Пътят на пътя' @ 194 1398 → app; back arrow yes; tabs hidden; text="Св Св" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Огънят на здрача' @ 536 1398 → app; back arrow yes; tabs hidden; text="Св Св" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Дъхът на любовта' @ 878 1398 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 1' @ 230 1991 → app; back arrow no; tabs visible; content-desc="Снимка 1" text="Фотодокументална изложба" text="30 снимки" content-desc="Сградата на читалището в Яворец" content-desc="Фолклорен състав при читалището" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1991 → app; back arrow yes; tabs hidden; text="Св Св н" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1991 → app; back arrow yes; tabs hidden; text="Св " content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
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
CRAWL more page 1: 10 targets: Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|
CRAWL more/1 'Лента на времето' @ 540 1275 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1427 → app; back arrow no; tabs visible; text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" text="Устав, отчети, юбилейният вестник" text="ЗАНИМАНИЯ" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1697 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1849 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 2001 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.54 (2001400)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/2 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.54 (2001400)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 370 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 150 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 440 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 50 targets opened; left the app: 0; FATAL lines 0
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
EVENTS list: hints [text="след 2 дни" text="след 3 дни" ]; month headers [text="Януари 2027" text="Декември 2026" ]
CAP fn/e-02-list-2: targets=19 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=6 | front: app | texts=47 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP fn/e-03-list-3: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=48 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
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
CAP fn/m-02-contacts-hours: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=27 ellipsized=0 | Покажи читалището на картата · Карта · Отвори сайта на читалището · Сайт · Адрес · пл. „9-ти септември“ 3, с. Я
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=11 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Размер на текста · Стандартен · Палитра · Яворец · Яворец · Злато и жито
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.54 (2001400) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1732|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1930|FIELD [0888000000] focused=false y=2128|FIELD [test@] focused=true y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1226|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1424|FIELD [0888000000] focused=false y=1622|FIELD [test@] focused=true y=1820|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=351|FIELD [с. Яворец, ул. Тестова 1] focused=false y=549|FIELD [0888000000] focused=false y=747|FIELD [test@] focused=true y=945|FIELD [] focused=false y=1831|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=304|FIELD [с. Яворец, ул. Тестова 1] focused=false y=502|FIELD [0888000000] focused=false y=700|FIELD [test@] focused=true y=898|FIELD [] focused=false y=1676|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@ · Имейл (ако имаш)
JOIN minor-parent: FIELD [с. Яворец, ул. Тестова 1] focused=false y=296|FIELD [0888000000] focused=false y=454|FIELD [test@] focused=false y=652|FIELD [Родител Тестов] focused=true y=1538|FIELD [] focused=false y=2316|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=13 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=19 ellipsized=0 | test@ · ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението
JOIN dark: FIELD [test@] focused=false y=296|FIELD [Родител Тестов] focused=true y=1065|FIELD [] focused=false y=1843|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2231][1038,2357]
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
CAP gsearch/01-home-collapsed: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
SEARCH collapsed: field [Търси книга, новина, събитие…] cx=503 (46% of W) bounds=(179, 514, 827, 580)
CAP gsearch/02-expanded-empty: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=1 [Търси книга, новина, събитие…] | Лента за търсене · Назад · Търси книга, новина, събитие · Сканирай баркод · Всички · Книги
SEARCH expanded: field [Търси книга, новина, събитие…] cx=482 (44% of W) bounds=(158, 181, 806, 247); IME mInputShown=true
CAP gsearch/03-qa-library: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кога работи библиотеката': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Библиотека] cx=309 (28% of W) bounds=(85, 778, 533, 831)|
    texts: text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Работно време на библиотеката" text="Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни." text="Източник: Библиотека" 
CAP gsearch/04-qa-library-source: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=17 ellipsized=0 | НЧ „Васил Левски – 1922“ · с · Библиотека — знанието е за в · Публичната библиотека на чит · Електронен каталог · 7 200+ Тома във фонда · 1909 Начало на фонда
SEARCH 04-qa-library-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“ · с. Яворец" text="Библиотека — знанието е за всички" text="Публичната библиотека на читалището — безплатна, достъпна и отворена за всеки жител на Яворец и околността от 1909 година." text="Електронен каталог " text="7 200+ Тома във фонда" text="1909 Начало на фонда" text="Безплатно Достъп за всички" text="6 Вида услуги" text="За библиотеката" text="Над 100 години пр
SEARCH 04-qa-library-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кога работи библиотеката" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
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
CAP gsearch/08-results-vazov-noime: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34f_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=1; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w34f_36x app FATAL blocks: 0; ANR of the app: 0
12-18 20:34:09.685   644  4309 E ActivityManager: ANR in com.google.android.gms.persistent
12-18 20:34:09.685   644  4309 E ActivityManager: PID: 2442
12-18 20:34:09.685   644  4309 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 69 screens analysed, 0 dumps failed; totals MISSING=15 DOUBLE=0 SAME-LABEL=5 SMALL(<48dp)=30
== MISSING: 15 distinct
   View@[0,2092][1001,2127]  [1 screens: tab-catalog-2]
   View@[42,296][1038,308]  [1 screens: tab-more-2]
   View@[42,361][1038,424]  [1 screens: e-02-list-2]
   View@[42,2087][524,2337]  [1 screens: g-02-albums-scrolled]
   View@[556,2087][1038,2337]  [1 screens: g-02-albums-scrolled]
   View@[42,2321][1038,2400]  [1 screens: m-06-settings-2]
   View@[0,2308][1080,2400]  [1 screens: m-10-notifications]
   View@[84,2320][996,2400]  [1 screens: 51-fields]
   View@[84,2331][469,2400]  [1 screens: 52-minor]
   View@[490,2331][939,2400]  [1 screens: 52-minor]
   View@[84,2302][538,2400]  [1 screens: 53-org]
   View@[559,2302][974,2400]  [1 screens: 53-org]
   EditText@[84,2316][996,2400]  [1 screens: 54-minor-parent]
   View@[84,2318][469,2400]  [1 screens: 62-dark-2]
   View@[490,2318][939,2400]  [1 screens: 62-dark-2]
== SMALL: 19 distinct
   'Всички'  [7 screens: 01-home-collapsed, 08-results-vazov-noime, 09-results-dark, 11-collapsed-dark, e-02-list-2, tab-home …]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   ''  [2 screens: e-02-list-2, tab-more-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Известия'  [1 screens: tab-my]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
   'Събитие'  [1 screens: tab-news-2]
   'Запази: Четем заедно – мъдрост'  [1 screens: tab-news-2]
   '2 Блага Димитрова 105 г. от ро'  [1 screens: e-01-list]
   'Библиотека'  [1 screens: e-02-list-2]
contact sheets: 41 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 4181 мс, последен 4181 мс | Пълно показване: медиана 4181 мс, последно 4181 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 4181 мс, последен 4181 мс" text="Пълно показване: медиана 4181 мс, последно 4181 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3997', '6976', '10326', '10811', '11251', '11545', '11885', '12282', '12532', '12960', '13224']): 2323 in 193 groups
     635  W/Codec2Client: query -- param skipped: index = #.
     471  W/ColorUtils: expected specified color aspects (#:#:#:#)
     172  W/HWUI: Image decoding logging dropped!
     163  E/MediaCodec: Media Quality Service not found.
     163  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     163  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      34  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      28  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      27  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      20  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      20  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      20  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#f#ad#
      16  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      16  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      16  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      16  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      16  W/HWUI: Unknown dataspace #
      16  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      11  W/g.chyavorec.app: Suspending all threads took: #.#ms
      11  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       6  W/FrameTracker: Missed App frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       6  W/FrameTracker: Missed SF frame:UNKNOWN: #, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       6  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at java.util.Set com.android.org.consc
       4  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       4  W/AMessage: failed to deliver message as target handler # is gone.
       4  W/g.chyavorec.app: Missing inline cache for void k#.u()
       4  W/g.chyavorec.app: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at void pl#.c(il#, long)(r#-map-id-#ca
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#e#b#
       4  E/FrameTracker: force finish cuj, time out: J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
contact sheets: 42 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3997', '6976', '10326', '10811', '11251', '11545', '11885', '12282', '12532', '12960', '13224']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 346
   skipped-frames events=346 max=300 total=16704
== Davey: 1015
   davey events=1015 max=4957ms median=932ms
== NativeLink: 16
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w34r_26

```
part w34r_26; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.54 49cb38b (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2287 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
## R0-rot. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0)
LOGIN r-rot: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-rot. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:38 EET
TZ: Fri 2026-12-18 22:38:22 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-rot (emu): FRAMES: 133 recorded frames (0.00–9.07 s) → 182 frames at 20 fps
MOTION nameday-rot: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 182; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at0.8', '+1.25s'), ('at1.4', '+1.85s'), ('at2.0', '+2.45s')]; sheet 27 frames
NAMEDAY-rot 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-rot posy box [58 723 258 921]
REC an-nameday-again-rot (emu): FRAMES: 119 recorded frames (0.00–6.95 s) → 140 frames at 20 fps
MOTION nameday-again-rot: motion +2.15 … +3.60 s after the tap (1.45 s, 4 changed frames of 140; largest change 58.3 % of the screen); in the box 58 723 258 921: changes +3.35 … +3.60 s (2 changed frames, 0.25 s); picks [('25', '+2.50s'), ('mid', '+2.85s'), ('75', '+3.20s'), ('end', '+4.00s')]; sheet 25 frames
REC an-nameday-restart-rot (emu): FRAMES: 91 recorded frames (0.00–7.37 s) → 148 frames at 20 fps
MOTION nameday-restart-rot: motion +0.30 … +1.60 s after the tap (1.30 s, 6 changed frames of 148; largest change 20.4 % of the screen); in the box 58 723 258 921: changes +3.85 … +4.20 s (2 changed frames, 0.35 s); picks [('25', '+0.60s'), ('mid', '+0.95s'), ('75', '+1.25s'), ('end', '+2.00s')]; sheet 25 frames
NAMEDAY-rot celebrations store: nameday:2027-01-04 
ROT nameday-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT nameday-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001"; FATAL(any process)=0 of the app=0 ANR=0
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-rot 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:41:15 UTC 2026
NAMEDAY-rot today (18.12.2026): greeting none (expected)
NAMEDAY-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-rot. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-rot: [text="6 седмици поред"] after 4 swipes
REC an-kandilo-rot (emu): FRAMES: 169 recorded frames (0.00–8.27 s) → 166 frames at 20 fps
MOTION kandilo-rot: motion +1.95 … +2.75 s after the tap (0.80 s, 5 changed frames of 166; largest change 13.6 % of the screen); picks [('25', '+2.15s'), ('mid', '+2.35s'), ('75', '+2.55s'), ('end', '+3.15s'), ('at0.8', '+2.75s'), ('at1.4', '+3.35s'), ('at2.0', '+3.95s'), ('at2.8', '+4.75s')]; sheet 29 frames
ROT streak-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT streak-rot: back (0): front app; text="Книги, които искаш да вземеш" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профи; FATAL(any process)=0 of the app=0 ANR=0
FLAG demo-nostreak on: files/ datastore demo-nostreak 
STREAK-rot with no book returned in the last 21 days: streak line SHOWN (unexpected): text="6 седмици поред"; reading card ?
FLAG demo-nostreak off: files/ datastore 
STREAK-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-rot. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-rot: the tree slide after 7 taps: tree; []
REC an-tree-rot (emu): FRAMES: 102 recorded frames (0.00–8.92 s) → 179 frames at 20 fps
MOTION tree-rot: motion +0.00 … +0.95 s after the tap (0.95 s, 4 changed frames of 179; largest change 1.1 % of the screen); picks [('25', '+0.20s'), ('mid', '+0.45s'), ('75', '+0.70s'), ('end', '+1.35s'), ('at0.8', '+0.80s'), ('at1.5', '+1.50s'), ('at2.5', '+2.50s'), ('at3.5', '+3.50s')]; sheet 29 frames
TREE-rot after: on the screen no; 
ROT tree-rot: turned (0 → 1): front app; content-desc="Благодарим ти, че четеш с нас! Библиотеката на читалището те очаква и през 2027 г. Твоята шевица: лента, избродирана от 30 книги през го
ROT tree-rot: back (0): front app; content-desc="Благодарим ти, че четеш с нас! Библиотеката на читалището те очаква и през 2027 г. Твоята шевица: лента, и; FATAL(any process)=0 of the app=0 ANR=0
## R-hold-rot. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-rot (emu): FRAMES: 158 recorded frames (0.00–8.96 s) → 180 frames at 20 fps
MOTION hold-rot: motion +1.90 … +3.85 s after the tap (1.95 s, 8 changed frames of 180; largest change 18.6 % of the screen); picks [('25', '+2.35s'), ('mid', '+2.85s'), ('75', '+3.35s'), ('end', '+4.25s'), ('at0.4', '+2.30s'), ('at0.8', '+2.70s'), ('at1.2', '+3.10s'), ('at1.8', '+3.70s')]; sheet 28 frames
HOLD-rot: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
ROT hold-rot: turned (0 → 1): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" 
ROT hold-rot: back (0): front app; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
REC an-hold-again-rot (emu): FRAMES: 153 recorded frames (0.00–8.21 s) → 165 frames at 20 fps
MOTION hold-again-rot: motion +1.70 … +3.90 s after the tap (2.20 s, 7 changed frames of 165; largest change 23.3 % of the screen); picks [('25', '+2.25s'), ('mid', '+2.80s'), ('75', '+3.35s'), ('end', '+4.30s')]; sheet 28 frames
HOLD-rot reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-rot. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-rot (emu): FRAMES: 150 recorded frames (0.00–9.03 s) → 181 frames at 20 fps
MOTION renew-rot: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 181; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at0.4', '+0.85s'), ('at0.8', '+1.25s'), ('at1.2', '+1.65s'), ('at1.8', '+2.25s')]; sheet 27 frames
RENEW-rot: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" tex
ROT renew-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо автор" text="просрочена с 3 дни" text="Взета на
ROT renew-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просроч; FATAL(any process)=0 of the app=0 ANR=0
RENEW-rot: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-rot. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-rot: „Подобни книги“ after 12 swipes; HDR 'Подобни книги': text 1931..2001 (h 70 px), next node top 2043 (gap 42 px)
REC an-worm-history-rot (emu): FRAMES: 144 recorded frames (0.00–8.15 s) → 164 frames at 20 fps
MOTION worm-history-rot: motion +1.85 … +4.75 s after the tap (2.90 s, 11 changed frames of 164; largest change 26.2 % of the screen); picks [('25', '+2.55s'), ('mid', '+3.30s'), ('75', '+4.00s'), ('end', '+5.15s'), ('at0.8', '+2.65s'), ('at1.2', '+3.05s'), ('at1.8', '+3.65s'), ('at2.5', '+4.35s')]; sheet 31 frames
ROT hworm-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чичовци" text="Вазов, Иван" text="взета 29.04.2026 · върната 18.05.2026" text="Хайдушки коп
ROT hworm-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чичовци" text="Вазов, Иван" text="взета 29.04.2026 · върната ; FATAL(any process)=0 of the app=0 ANR=0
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 1220 мс, последен 1220 мс | Пълно показване: медиана 1220 мс, последно 1220 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 1220 мс, последен 1220 мс" text="Пълно показване: медиана 1220 мс, последно 1220 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['5821', '6716', '7560', '7869', '8172', '8436', '9121', '9488', '11428']): 262 in 90 groups
      31  E/ResourceType: Style contains key with bad entry: #
      12  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      12  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       5  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       3  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       3  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       2  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       2  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
contact sheets: 12 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11428']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=37 total=37
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34r_36x

```
part w34r_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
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
installed devstamp: devDebug 1.2.54 49cb38b (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 10202 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## R0-light. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
LOGIN r-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-light. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:38 EET
TZ: Fri 2026-12-18 22:38:05 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-light (emu): FRAMES: 99 recorded frames (0.00–9.04 s) → 182 frames at 20 fps
MOTION nameday-light: motion -0.10 … +2.35 s after the tap (2.45 s, 7 changed frames of 182; largest change 21.0 % of the screen); picks [('25', '+0.50s'), ('mid', '+1.10s'), ('75', '+1.70s'), ('end', '+2.75s'), ('at0.8', '+0.70s'), ('at1.4', '+1.30s'), ('at2.0', '+1.90s')]; sheet 31 frames
OWNER phone-light/50-nameday-geranium.jpg ← nameday-light-at1.4
NAMEDAY-light 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-light posy box [58 788 258 986]
REC an-nameday-again-light (emu): FRAMES: 82 recorded frames (0.00–6.91 s) → 139 frames at 20 fps
MOTION nameday-again-light: motion +1.65 … +3.10 s after the tap (1.45 s, 4 changed frames of 139; largest change 0.5 % of the screen); in the box 58 788 258 986: NO change; picks [('25', '+2.00s'), ('mid', '+2.35s'), ('75', '+2.70s'), ('end', '+3.50s')]; sheet 25 frames
REC an-nameday-restart-light (emu): FRAMES: 109 recorded frames (0.00–7.35 s) → 148 frames at 20 fps
MOTION nameday-restart-light: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 148; largest change 0.0 % of the screen); in the box 58 788 258 986: changes +4.30 … +5.80 s (2 changed frames, 1.50 s); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s')]; sheet 23 frames
NAMEDAY-light celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-light 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:41:39 UTC 2026
NAMEDAY-light today (18.12.2026): greeting none (expected)
NAMEDAY-light: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-light. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-light: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-light (emu): FRAMES: 183 recorded frames (0.00–8.25 s) → 166 frames at 20 fps
MOTION kandilo-light: motion +1.15 … +2.50 s after the tap (1.35 s, 5 changed frames of 166; largest change 11.9 % of the screen); picks [('25', '+1.45s'), ('mid', '+1.80s'), ('75', '+2.15s'), ('end', '+2.90s'), ('at0.8', '+1.95s'), ('at1.4', '+2.55s'), ('at2.0', '+3.15s'), ('at2.8', '+3.95s')]; sheet 27 frames
OWNER phone-light/51-streak-kandilo.jpg ← kandilo-light-at2.0
FLAG demo-nostreak on: files/ datastore demo-nostreak profileInstalled 
STREAK-light with no book returned in the last 21 days: streak line SHOWN (unexpected): text="6 седмици поред"; reading card ?
FLAG demo-nostreak off: files/ datastore profileInstalled 
STREAK-light: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-light. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-light: the tree slide after 4 taps: tree; []
REC an-tree-light (emu): FRAMES: 70 recorded frames (0.00–9.05 s) → 182 frames at 20 fps
MOTION tree-light: motion +0.25 … +8.20 s after the tap (7.95 s, 14 changed frames of 182; largest change 26.7 % of the screen); picks [('25', '+2.20s'), ('mid', '+4.20s'), ('75', '+6.20s'), ('end', '+8.60s'), ('at0.8', '+1.05s'), ('at1.5', '+1.75s'), ('at2.5', '+2.75s'), ('at3.5', '+3.75s')]; sheet 31 frames
OWNER phone-light/52-reading-tree.jpg ← tree-light-at3.5
TREE-light after: on the screen no; 
## R-hold-light. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-light (emu): FRAMES: 143 recorded frames (0.00–9.36 s) → 188 frames at 20 fps
MOTION hold-light: motion +2.25 … +4.40 s after the tap (2.15 s, 7 changed frames of 188; largest change 18.5 % of the screen); picks [('25', '+2.75s'), ('mid', '+3.30s'), ('75', '+3.85s'), ('end', '+4.80s'), ('at0.4', '+2.65s'), ('at0.8', '+3.05s'), ('at1.2', '+3.45s'), ('at1.8', '+4.05s')]; sheet 32 frames
OWNER phone-light/53-hold-ribbon.jpg ← hold-light-at0.8
HOLD-light: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-light (emu): FRAMES: 137 recorded frames (0.00–8.31 s) → 167 frames at 20 fps
MOTION hold-again-light: motion +1.65 … +1.65 s after the tap (0.00 s, 1 changed frames of 167; largest change 0.1 % of the screen); picks [('25', '+1.65s'), ('mid', '+1.65s'), ('75', '+1.65s'), ('end', '+2.05s')]; sheet 24 frames
HOLD-light reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-light: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-light. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-light (emu): FRAMES: 143 recorded frames (0.00–9.36 s) → 188 frames at 20 fps
MOTION renew-light: motion +1.65 … +5.20 s after the tap (3.55 s, 7 changed frames of 188; largest change 23.4 % of the screen); picks [('25', '+2.50s'), ('mid', '+3.40s'), ('75', '+4.30s'), ('end', '+5.60s'), ('at0.4', '+2.05s'), ('at0.8', '+2.45s'), ('at1.2', '+2.85s'), ('at1.8', '+3.45s')]; sheet 33 frames
OWNER phone-light/54-renew-clock.jpg ← renew-light-at0.8
RENEW-light: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" tex
RENEW-light: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-light. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-light: „Подобни книги“ after 16 swipes; HDR 'Подобни книги': text 1885..1955 (h 70 px), next node top 1997 (gap 42 px)
REC an-worm-history-light (emu): FRAMES: 119 recorded frames (0.00–8.24 s) → 166 frames at 20 fps
MOTION worm-history-light: motion +0.00 … +0.10 s after the tap (0.10 s, 2 changed frames of 166; largest change 17.6 % of the screen); picks [('25', '+0.00s'), ('mid', '+0.05s'), ('75', '+0.05s'), ('end', '+0.50s'), ('at0.8', '+0.80s'), ('at1.2', '+1.20s'), ('at1.8', '+1.80s'), ('at2.5', '+2.50s')]; sheet 26 frames
## R0-dark. Again from a cleared app, dark
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
LOGIN r-dark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-dark. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:55 EET
TZ: Fri 2026-12-18 22:55:21 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-dark (emu): FRAMES: 90 recorded frames (0.00–8.82 s) → 177 frames at 20 fps
MOTION nameday-dark: motion +0.20 … +2.30 s after the tap (2.10 s, 6 changed frames of 177; largest change 18.8 % of the screen); picks [('25', '+0.70s'), ('mid', '+1.25s'), ('75', '+1.75s'), ('end', '+2.70s'), ('at0.8', '+1.00s'), ('at1.4', '+1.60s'), ('at2.0', '+2.20s')]; sheet 29 frames
NAMEDAY-dark 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-dark posy box [58 788 258 986]
REC an-nameday-again-dark (emu): FRAMES: 73 recorded frames (0.00–7.16 s) → 144 frames at 20 fps
MOTION nameday-again-dark: motion +0.00 … +1.40 s after the tap (1.40 s, 7 changed frames of 144; largest change 13.5 % of the screen); in the box 58 788 258 986: changes +0.00 … +6.70 s (3 changed frames, 6.70 s); picks [('25', '+0.35s'), ('mid', '+0.70s'), ('75', '+1.05s'), ('end', '+1.80s')]; sheet 26 frames
REC an-nameday-restart-dark (emu): FRAMES: 101 recorded frames (0.01–7.37 s) → 148 frames at 20 fps
MOTION nameday-restart-dark: motion +1.81 … +5.21 s after the tap (3.40 s, 7 changed frames of 148; largest change 45.6 % of the screen); in the box 58 788 258 986: changes +4.16 … +5.21 s (2 changed frames, 1.05 s); picks [('25', '+2.66s'), ('mid', '+3.51s'), ('75', '+4.36s'), ('end', '+5.61s')]; sheet 25 frames
NAMEDAY-dark celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-dark 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:58:49 UTC 2026
NAMEDAY-dark today (18.12.2026): greeting none (expected)
NAMEDAY-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-dark. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-dark: [text="6 седмици поред"] after 4 swipes
REC an-kandilo-dark (emu): FRAMES: 160 recorded frames (0.00–7.92 s) → 159 frames at 20 fps
MOTION kandilo-dark: motion +1.65 … +2.90 s after the tap (1.25 s, 5 changed frames of 159; largest change 18.6 % of the screen); picks [('25', '+1.95s'), ('mid', '+2.25s'), ('75', '+2.55s'), ('end', '+3.30s'), ('at0.8', '+2.45s'), ('at1.4', '+3.05s'), ('at2.0', '+3.65s'), ('at2.8', '+4.45s')]; sheet 26 frames
STREAK-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-dark. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-dark: the tree slide after 4 taps: tree; []
REC an-tree-dark (emu): FRAMES: 92 recorded frames (0.00–8.45 s) → 170 frames at 20 fps
MOTION tree-dark: motion +3.30 … +7.30 s after the tap (4.00 s, 9 changed frames of 170; largest change 27.0 % of the screen); picks [('25', '+4.30s'), ('mid', '+5.30s'), ('75', '+6.30s'), ('end', '+7.70s'), ('at0.8', '+4.10s'), ('at1.5', '+4.80s'), ('at2.5', '+5.80s'), ('at3.5', '+6.80s')]; sheet 28 frames
TREE-dark after: on the screen no; 
## R-hold-dark. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-dark (emu): FRAMES: 154 recorded frames (0.00–9.33 s) → 187 frames at 20 fps
MOTION hold-dark: motion +1.55 … +4.05 s after the tap (2.50 s, 8 changed frames of 187; largest change 18.9 % of the screen); picks [('25', '+2.15s'), ('mid', '+2.80s'), ('75', '+3.40s'), ('end', '+4.45s'), ('at0.4', '+1.95s'), ('at0.8', '+2.35s'), ('at1.2', '+2.75s'), ('at1.8', '+3.35s')]; sheet 25 frames
HOLD-dark: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-dark (emu): FRAMES: 147 recorded frames (0.01–8.30 s) → 167 frames at 20 fps
MOTION hold-again-dark: motion +1.66 … +4.16 s after the tap (2.50 s, 6 changed frames of 167; largest change 25.9 % of the screen); picks [('25', '+2.26s'), ('mid', '+2.91s'), ('75', '+3.51s'), ('end', '+4.56s')]; sheet 29 frames
HOLD-dark reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-dark. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-dark (emu): FRAMES: 117 recorded frames (0.00–9.33 s) → 187 frames at 20 fps
MOTION renew-dark: motion +0.45 … +0.50 s after the tap (0.05 s, 2 changed frames of 187; largest change 0.0 % of the screen); picks [('25', '+0.45s'), ('mid', '+0.45s'), ('75', '+0.45s'), ('end', '+0.90s'), ('at0.4', '+0.85s'), ('at0.8', '+1.25s'), ('at1.2', '+1.65s'), ('at1.8', '+2.25s')]; sheet 27 frames
RENEW-dark: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" tex
RENEW-dark: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-dark. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-dark: „Подобни книги“ after 15 swipes; HDR 'Подобни книги': text 1554..1624 (h 70 px), next node top 1666 (gap 42 px)
REC an-worm-history-dark (emu): FRAMES: 139 recorded frames (0.00–8.20 s) → 165 frames at 20 fps
MOTION worm-history-dark: motion +0.05 … +2.90 s after the tap (2.85 s, 8 changed frames of 165; largest change 30.9 % of the screen); picks [('25', '+0.75s'), ('mid', '+1.45s'), ('75', '+2.15s'), ('end', '+3.30s'), ('at0.8', '+0.85s'), ('at1.2', '+1.25s'), ('at1.8', '+1.85s'), ('at2.5', '+2.55s')]; sheet 24 frames
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34r_36x (API 36, 1.2.54-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34r_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2735 мс, последен 2735 мс | Пълно показване: медиана 2735 мс, последно 2735 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2735 мс, последен 2735 мс" text="Пълно показване: медиана 2735 мс, последно 2735 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4373', '6038', '7060', '7588', '7855', '8169', '8801', '9140', '10804', '11335', '12066', '12341', '12593', '12927', '14801']): 1925 in 161 groups
     428  W/Codec2Client: query -- param skipped: index = #.
     306  W/ColorUtils: expected specified color aspects (#:#:#:#)
     135  W/HWUI: Image decoding logging dropped!
     107  E/MediaCodec: Media Quality Service not found.
     107  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     102  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      44  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      27  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      21  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      21  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      21  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      21  W/HWUI: Unknown dataspace #
      20  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      20  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      11  W/yavorec.app.dev: Suspending all threads took: #.#ms
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['14801']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=67 total=232
== Davey: 13
   davey events=13 max=1994ms median=1003ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34rm_36x

```
part w34rm_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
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
installed devstamp: devDebug 1.2.54 49cb38b (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5431 ms
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
## R0-reduced. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
LOGIN r-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-reduced. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:37 EET
TZ: Fri 2026-12-18 22:37:04 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-reduced (emu): FRAMES: 203 recorded frames (0.00–9.37 s) → 188 frames at 20 fps
MOTION nameday-reduced reduced: motion +0.45 … +3.25 s after the tap (2.80 s, 6 changed frames of 188; largest change 56.7 % of the screen) → changes for 2.80 s (see the sheet); picks [('first', '+0.45s'), ('plus0.2s', '+0.65s'), ('end', '+3.65s'), ('at0.8', '+1.25s'), ('at1.4', '+1.85s'), ('at2.0', '+2.45s')]; sheet 32 frames
NAMEDAY-reduced 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-reduced posy box [58 788 258 986]
REC an-nameday-again-reduced (emu): FRAMES: 152 recorded frames (0.00–7.28 s) → 146 frames at 20 fps
MOTION nameday-again-reduced reduced: motion +0.45 … +2.65 s after the tap (2.20 s, 5 changed frames of 146; largest change 60.2 % of the screen); in the box 58 788 258 986: changes +2.00 … +2.65 s (2 changed frames, 0.65 s) → changes for 2.20 s (see the sheet); picks [('first', '+0.45s'), ('plus0.2s', '+0.65s'), ('end', '+3.05s')]; sheet 28 frames
REC an-nameday-restart-reduced (emu): FRAMES: 155 recorded frames (0.00–7.30 s) → 147 frames at 20 fps
MOTION nameday-restart-reduced reduced: motion +0.45 … +3.30 s after the tap (2.85 s, 7 changed frames of 147; largest change 60.2 % of the screen); in the box 58 788 258 986: changes +2.25 … +3.30 s (2 changed frames, 1.05 s) → changes for 2.85 s (see the sheet); picks [('first', '+0.45s'), ('plus0.2s', '+0.65s'), ('end', '+3.70s')]; sheet 28 frames
NAMEDAY-reduced celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-reduced 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:39:34 UTC 2026
NAMEDAY-reduced today (18.12.2026): greeting none (expected)
NAMEDAY-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-reduced. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-reduced: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-reduced (emu): FRAMES: 180 recorded frames (0.00–8.02 s) → 161 frames at 20 fps
MOTION kandilo-reduced reduced: motion +1.50 … +2.50 s after the tap (1.00 s, 5 changed frames of 161; largest change 13.4 % of the screen) → changes for 1.00 s (see the sheet); picks [('first', '+1.50s'), ('plus0.2s', '+1.70s'), ('end', '+2.90s'), ('at0.8', '+2.30s'), ('at1.4', '+2.90s'), ('at2.0', '+3.50s'), ('at2.8', '+4.30s')]; sheet 28 frames
FLAG demo-nostreak on: files/ datastore demo-nostreak profileInstalled 
STREAK-reduced with no book returned in the last 21 days: streak line SHOWN (unexpected): text="6 седмици поред"; reading card ?
FLAG demo-nostreak off: files/ datastore profileInstalled 
STREAK-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-reduced. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-reduced: the tree slide after 7 taps: tree; []
REC an-tree-reduced (emu): FRAMES: 212 recorded frames (0.00–9.25 s) → 186 frames at 20 fps
MOTION tree-reduced reduced: motion +1.60 … +2.75 s after the tap (1.15 s, 3 changed frames of 186; largest change 21.6 % of the screen) → changes for 1.15 s (see the sheet); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+3.15s'), ('at0.8', '+2.40s'), ('at1.5', '+3.10s'), ('at2.5', '+4.10s'), ('at3.5', '+5.10s')]; sheet 32 frames
TREE-reduced after: on the screen yes 540 1222; 
## R-hold-reduced. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-reduced (emu): FRAMES: 204 recorded frames (0.00–9.32 s) → 187 frames at 20 fps
MOTION hold-reduced reduced: motion +1.90 … +2.90 s after the tap (1.00 s, 4 changed frames of 187; largest change 18.5 % of the screen) → changes for 1.00 s (see the sheet); picks [('first', '+1.90s'), ('plus0.2s', '+2.10s'), ('end', '+3.30s'), ('at0.4', '+2.30s'), ('at0.8', '+2.70s'), ('at1.2', '+3.10s'), ('at1.8', '+3.70s')]; sheet 31 frames
HOLD-reduced: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-reduced (emu): FRAMES: 172 recorded frames (0.00–8.28 s) → 166 frames at 20 fps
MOTION hold-again-reduced reduced: motion +1.60 … +3.60 s after the tap (2.00 s, 5 changed frames of 166; largest change 23.3 % of the screen) → changes for 2.00 s (see the sheet); picks [('first', '+1.60s'), ('plus0.2s', '+1.80s'), ('end', '+4.00s')]; sheet 26 frames
HOLD-reduced reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-reduced. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-reduced (emu): FRAMES: 200 recorded frames (0.00–9.31 s) → 187 frames at 20 fps
MOTION renew-reduced reduced: motion +0.05 … +0.05 s after the tap (0.00 s, 1 changed frames of 187; largest change 0.0 % of the screen) → STILL within 0.4 s — the final frame at once; picks [('first', '+0.05s'), ('plus0.2s', '+0.25s'), ('end', '+0.45s'), ('at0.4', '+0.45s'), ('at0.8', '+0.85s'), ('at1.2', '+1.25s'), ('at1.8', '+1.85s')]; sheet 26 frames
RENEW-reduced: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" tex
RENEW-reduced: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-reduced. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-reduced: „Подобни книги“ after 15 swipes; HDR 'Подобни книги': text 1660..1730 (h 70 px), next node top 1772 (gap 42 px)
REC an-worm-history-reduced (emu): FRAMES: 184 recorded frames (0.02–8.35 s) → 167 frames at 20 fps
MOTION worm-history-reduced reduced: motion +1.57 … +2.67 s after the tap (1.10 s, 5 changed frames of 167; largest change 38.0 % of the screen) → changes for 1.10 s (see the sheet); picks [('first', '+1.57s'), ('plus0.2s', '+1.77s'), ('end', '+3.07s'), ('at0.8', '+2.37s'), ('at1.2', '+2.77s'), ('at1.8', '+3.37s'), ('at2.5', '+4.07s')]; sheet 32 frames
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
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1843 мс, последен 1843 мс | Пълно показване: медиана 1843 мс, последно 1843 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1843 мс, последен 1843 мс" text="Пълно показване: медиана 1843 мс, последно 1843 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4387', '5881', '6878', '7419', '7696', '7996', '8555', '8931', '10511']): 988 in 143 groups
     211  W/Codec2Client: query -- param skipped: index = #.
     155  W/ColorUtils: expected specified color aspects (#:#:#:#)
      67  W/HWUI: Image decoding logging dropped!
      53  E/MediaCodec: Media Quality Service not found.
      53  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      48  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      23  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      15  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      12  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      12  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      12  W/HWUI: Unknown dataspace #
      11  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      11  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      11  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.ScaffoldLayout_FMILGgc$lambda$#$#(Scaffold.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.$r#$lambda$A#Ql#frQ#rgxvKFg-ckjH#Pbi#A(Unknown Source:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState$createMeasurePolicy$#.measure-#p#s#s(SubcomposeL
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.BoxMeasurePolicy.measure-#p#s#s(Box.kt:#)
contact sheets: 11 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10511']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=38 total=70
== Davey: 7
   davey events=7 max=1050ms median=857ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34rn_36x

```
part w34rn_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.54 49cb38b (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w34-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, no FLAG_SECURE));  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4866 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
## R0-night. The demo reader's wave 34 animations (1.2.54-devstamp, 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
LOGIN r-night: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-night. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:37 EET
TZ: Fri 2026-12-18 22:37:42 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-night (emu): FRAMES: 177 recorded frames (0.00–9.40 s) → 189 frames at 20 fps
MOTION nameday-night: motion +0.45 … +6.05 s after the tap (5.60 s, 12 changed frames of 189; largest change 50.8 % of the screen); picks [('25', '+1.85s'), ('mid', '+3.25s'), ('75', '+4.65s'), ('end', '+6.45s'), ('at0.8', '+1.25s'), ('at1.4', '+1.85s'), ('at2.0', '+2.45s')]; sheet 31 frames
OWNER phone-night/50-nameday-geranium.jpg ← nameday-night-at1.4
NAMEDAY-night 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-night posy box [58 788 258 986]
REC an-nameday-again-night (emu): FRAMES: 125 recorded frames (0.00–7.26 s) → 146 frames at 20 fps
MOTION nameday-again-night: motion +0.45 … +3.25 s after the tap (2.80 s, 5 changed frames of 146; largest change 54.8 % of the screen); in the box 58 788 258 986: changes +2.45 … +3.25 s (2 changed frames, 0.80 s); picks [('25', '+1.15s'), ('mid', '+1.85s'), ('75', '+2.55s'), ('end', '+3.65s')]; sheet 28 frames
REC an-nameday-restart-night (emu): FRAMES: 138 recorded frames (0.00–7.26 s) → 146 frames at 20 fps
MOTION nameday-restart-night: motion +1.65 … +3.70 s after the tap (2.05 s, 6 changed frames of 146; largest change 57.3 % of the screen); in the box 58 788 258 986: changes +2.65 … +2.90 s (2 changed frames, 0.25 s); picks [('25', '+2.15s'), ('mid', '+2.65s'), ('75', '+3.15s'), ('end', '+4.10s')]; sheet 28 frames
NAMEDAY-night celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-night 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:40:48 UTC 2026
NAMEDAY-night today (18.12.2026): greeting none (expected)
NAMEDAY-night: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-night. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-night: [text="6 седмици поред"] after 4 swipes
REC an-kandilo-night (emu): FRAMES: 188 recorded frames (0.00–8.15 s) → 164 frames at 20 fps
MOTION kandilo-night: motion +1.50 … +2.40 s after the tap (0.90 s, 5 changed frames of 164; largest change 11.4 % of the screen); picks [('25', '+1.70s'), ('mid', '+1.95s'), ('75', '+2.15s'), ('end', '+2.80s'), ('at0.8', '+2.30s'), ('at1.4', '+2.90s'), ('at2.0', '+3.50s'), ('at2.8', '+4.30s')]; sheet 28 frames
OWNER phone-night/51-streak-kandilo.jpg ← kandilo-night-at2.0
STREAK-night: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-night. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-night: the tree slide after 5 taps: tree; []
REC an-tree-night (emu): FRAMES: 106 recorded frames (0.00–9.13 s) → 183 frames at 20 fps
MOTION tree-night: motion -0.05 … +1.00 s after the tap (1.05 s, 6 changed frames of 183; largest change 1.0 % of the screen); picks [('25', '+0.20s'), ('mid', '+0.45s'), ('75', '+0.70s'), ('end', '+1.40s'), ('at0.8', '+0.75s'), ('at1.5', '+1.45s'), ('at2.5', '+2.45s'), ('at3.5', '+3.45s')]; sheet 34 frames
TREE-night after: on the screen no; 
## R-hold-night. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-night (emu): FRAMES: 180 recorded frames (0.00–9.29 s) → 187 frames at 20 fps
MOTION hold-night: motion +1.65 … +3.60 s after the tap (1.95 s, 9 changed frames of 187; largest change 17.6 % of the screen); picks [('25', '+2.10s'), ('mid', '+2.60s'), ('75', '+3.10s'), ('end', '+4.00s'), ('at0.4', '+2.05s'), ('at0.8', '+2.45s'), ('at1.2', '+2.85s'), ('at1.8', '+3.45s')]; sheet 31 frames
HOLD-night: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-night (emu): FRAMES: 163 recorded frames (0.01–8.26 s) → 166 frames at 20 fps
MOTION hold-again-night: motion +1.61 … +4.71 s after the tap (3.10 s, 9 changed frames of 166; largest change 22.3 % of the screen); picks [('25', '+2.36s'), ('mid', '+3.16s'), ('75', '+3.91s'), ('end', '+5.11s')]; sheet 27 frames
HOLD-night reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-night: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-night. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-night (emu): FRAMES: 181 recorded frames (0.00–9.30 s) → 187 frames at 20 fps
MOTION renew-night: motion +0.45 … +4.60 s after the tap (4.15 s, 11 changed frames of 187; largest change 22.7 % of the screen); picks [('25', '+1.45s'), ('mid', '+2.50s'), ('75', '+3.55s'), ('end', '+5.00s'), ('at0.4', '+0.85s'), ('at0.8', '+1.25s'), ('at1.2', '+1.65s'), ('at1.8', '+2.25s')]; sheet 30 frames
RENEW-night: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" tex
RENEW-night: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-night. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-night: „Подобни книги“ after 14 swipes; HDR 'Подобни книги': text 1689..1759 (h 70 px), next node top 1801 (gap 42 px)
REC an-worm-history-night (emu): FRAMES: 180 recorded frames (0.00–8.26 s) → 166 frames at 20 fps
MOTION worm-history-night: motion +0.05 … +0.25 s after the tap (0.20 s, 2 changed frames of 166; largest change 0.1 % of the screen); picks [('25', '+0.10s'), ('mid', '+0.15s'), ('75', '+0.20s'), ('end', '+0.65s'), ('at0.8', '+0.85s'), ('at1.2', '+1.25s'), ('at1.8', '+1.85s'), ('at2.5', '+2.55s')]; sheet 28 frames
## R0-nightdark. Again from a cleared app, nightdark
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
FRESH: org.chyavorec.app.dev data cleared, first launch: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG nightdark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
LOGIN r-nightdark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
## R-nameday-nightdark. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:51 EET
TZ: Fri 2026-12-18 22:51:31 EET; persist.sys.timezone Europe/Sofia
device date now: Mon Jan  4 10:00:02 EET 2027
REC an-nameday-nightdark (emu): FRAMES: 172 recorded frames (0.00–9.39 s) → 189 frames at 20 fps
MOTION nameday-nightdark: motion +0.45 … +5.65 s after the tap (5.20 s, 14 changed frames of 189; largest change 44.5 % of the screen); picks [('25', '+1.75s'), ('mid', '+3.05s'), ('75', '+4.35s'), ('end', '+6.05s'), ('at0.8', '+1.25s'), ('at1.4', '+1.85s'), ('at2.0', '+2.45s')]; sheet 31 frames
OWNER phone-night-dark/50-nameday-geranium.jpg ← nameday-nightdark-at1.4
NAMEDAY-nightdark 4.01: greeting [text="Честит имен ден, Тихомир!"] (expected „Честит имен ден, Тихомир!“); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="Честит имен ден, Тихомир!" text="Читалището ти пожелава зд
NAMEDAY-nightdark posy box [58 788 258 986]
REC an-nameday-again-nightdark (emu): FRAMES: 126 recorded frames (0.00–7.31 s) → 147 frames at 20 fps
MOTION nameday-again-nightdark: motion +0.45 … +2.65 s after the tap (2.20 s, 6 changed frames of 147; largest change 46.6 % of the screen); in the box 58 788 258 986: changes +2.35 … +2.65 s (2 changed frames, 0.30 s); picks [('25', '+1.00s'), ('mid', '+1.55s'), ('75', '+2.10s'), ('end', '+3.05s')]; sheet 28 frames
REC an-nameday-restart-nightdark (emu): FRAMES: 115 recorded frames (0.00–7.22 s) → 145 frames at 20 fps
MOTION nameday-restart-nightdark: motion +0.45 … +4.50 s after the tap (4.05 s, 13 changed frames of 145; largest change 49.1 % of the screen); in the box 58 788 258 986: changes +3.35 … +3.95 s (2 changed frames, 0.60 s); picks [('25', '+1.45s'), ('mid', '+2.45s'), ('75', '+3.45s'), ('end', '+4.90s')]; sheet 26 frames
NAMEDAY-nightdark celebrations store: nameday:2027-01-04 
device date now: Tue Jan  5 10:00:02 EET 2027
NAMEDAY-nightdark 5.01: greeting none (expected)
timezone → Etc/UTC: prop Etc/UTC; device Tue 2027-01-05 08:00 UTC
device date now: Fri Dec 18 20:54:37 UTC 2026
NAMEDAY-nightdark today (18.12.2026): greeting none (expected)
NAMEDAY-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-streak-nightdark. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing
STREAK-nightdark: [text="6 седмици поред"] after 5 swipes
REC an-kandilo-nightdark (emu): FRAMES: 185 recorded frames (0.00–8.03 s) → 161 frames at 20 fps
MOTION kandilo-nightdark: motion +1.50 … +2.50 s after the tap (1.00 s, 5 changed frames of 161; largest change 17.7 % of the screen); picks [('25', '+1.75s'), ('mid', '+2.00s'), ('75', '+2.25s'), ('end', '+2.90s'), ('at0.8', '+2.30s'), ('at1.4', '+2.90s'), ('at2.0', '+3.50s'), ('at2.8', '+4.30s')]; sheet 28 frames
STREAK-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-tree-nightdark. „Моята читателска година“: the reading tree slide (one leaf per book)
TREE-nightdark: the tree slide after 14 taps: NOT FOUND; []
## R-hold-nightdark. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay
HOLD: book https://chyavorec.org/elektronen-katalog?inv=399560 has „Заяви книгата“
REC an-hold-nightdark (emu): FRAMES: 181 recorded frames (0.00–9.28 s) → 186 frames at 20 fps
MOTION hold-nightdark: motion +1.80 … +3.80 s after the tap (2.00 s, 9 changed frames of 186; largest change 18.7 % of the screen); picks [('25', '+2.30s'), ('mid', '+2.80s'), ('75', '+3.30s'), ('end', '+4.20s'), ('at0.4', '+2.20s'), ('at0.8', '+2.60s'), ('at1.2', '+3.00s'), ('at1.8', '+3.60s')]; sheet 28 frames
HOLD-nightdark: snackbar []; „Заявена“ SHOWN; text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
REC an-hold-again-nightdark (emu): FRAMES: 169 recorded frames (0.01–8.25 s) → 166 frames at 20 fps
MOTION hold-again-nightdark: motion +1.51 … +4.16 s after the tap (2.65 s, 7 changed frames of 166; largest change 27.7 % of the screen); picks [('25', '+2.16s'), ('mid', '+2.81s'), ('75', '+3.46s'), ('end', '+4.56s')]; sheet 30 frames
HOLD-nightdark reopened after 35 s: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура
HOLD-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-renew-nightdark. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar
REC an-renew-nightdark (emu): FRAMES: 164 recorded frames (0.00–9.33 s) → 187 frames at 20 fps
MOTION renew-nightdark: motion +0.45 … +4.45 s after the tap (4.00 s, 11 changed frames of 187; largest change 24.1 % of the screen); picks [('25', '+1.45s'), ('mid', '+2.45s'), ('75', '+3.45s'), ('end', '+4.85s'), ('at0.4', '+0.85s'), ('at0.8', '+1.25s'), ('at1.2', '+1.65s'), ('at1.8', '+2.25s')]; sheet 30 frames
RENEW-nightdark: snackbar []; text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 08.11.2026" tex
RENEW-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## R-worm-nightdark. „Прочетени книги“: the bookworm by „Подобни книги“
HWORM-nightdark: „Подобни книги“ after 14 swipes; HDR 'Подобни книги': text 1576..1646 (h 70 px), next node top 1688 (gap 42 px)
REC an-worm-history-nightdark (emu): FRAMES: 174 recorded frames (0.00–8.32 s) → 167 frames at 20 fps
MOTION worm-history-nightdark: motion +0.05 … +2.65 s after the tap (2.60 s, 10 changed frames of 167; largest change 25.0 % of the screen); picks [('25', '+0.70s'), ('mid', '+1.35s'), ('75', '+2.00s'), ('end', '+3.05s'), ('at0.8', '+0.85s'), ('at1.2', '+1.25s'), ('at1.8', '+1.85s'), ('at2.5', '+2.55s')]; sheet 23 frames
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34rn_36x (API 36, 1.2.54-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34rn_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 18 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2164 мс, последен 2164 мс | Пълно показване: медиана 2164 мс, последно 2164 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2164 мс, последен 2164 мс" text="Пълно показване: медиана 2164 мс, последно 2164 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4331', '5845', '6862', '7397', '7671', '7989', '9953', '10481', '11206', '11536', '11796', '12099', '14160']): 1746 in 143 groups
     388  W/Codec2Client: query -- param skipped: index = #.
     267  W/ColorUtils: expected specified color aspects (#:#:#:#)
     124  W/HWUI: Image decoding logging dropped!
      97  E/MediaCodec: Media Quality Service not found.
      97  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      92  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      43  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      25  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      19  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      19  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      19  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      19  W/HWUI: Unknown dataspace #
      18  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      18  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/yavorec.app.dev: Suspending all threads took: #.#ms
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 19 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['14160']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=41 total=76
== Davey: 5
   davey events=5 max=1563ms median=894ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34t_36x

```
part w34t_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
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
first-install catalogue results after 3458 ms
## T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape — 1.2.54
TABLET: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
## B-worm-tablet. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WORM-tablet: „За теб“ after 6 swipes; HDR 'За теб': text 1081..1135 (h 54 px), next node top 1167 (gap 32 px)
REC an-worm-home-tablet (emu): FRAMES: 169 recorded frames (0.00–7.99 s) → 161 frames at 20 fps
MOTION worm-home-tablet: motion +1.40 … +3.30 s after the tap (1.90 s, 9 changed frames of 161; largest change 13.9 % of the screen); picks [('25', '+1.85s'), ('mid', '+2.35s'), ('75', '+2.80s'), ('end', '+3.70s'), ('at0.8', '+2.20s'), ('at1.2', '+2.60s'), ('at1.8', '+3.20s'), ('at2.5', '+3.90s')]; sheet 27 frames
WORM-tablet after: HDR 'За теб': not on the screen
ROT worm-home-tablet: turned (1 → 0): front app; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия 
ROT worm-home-tablet: back (1): front app; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември; FATAL(any process)=0 of the app=0 ANR=0
## B-surprise-tablet. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“
REC an-worm-surprise-tablet (emu): FRAMES: 142 recorded frames (0.00–10.33 s) → 207 frames at 20 fps
MOTION worm-surprise-tablet: motion +1.80 … +1.80 s after the tap (0.00 s, 1 changed frames of 207; largest change 6.3 % of the screen); picks [('25', '+1.80s'), ('mid', '+1.80s'), ('75', '+1.80s'), ('end', '+2.20s'), ('at2', '+3.80s'), ('at3', '+4.80s'), ('at4', '+5.80s')]; sheet 28 frames
SURPRISE-tablet: text="Още една" text="Към книгата" 
ROT surprise-tablet: turned (1 → 0): front app; content-desc="Предложение: Гласът на горите — Катя Тонева" text="Още една" text="Към книгата" content-desc="Затвори" 
ROT surprise-tablet: back (1): front app; content-desc="Предложение: Гласът на горите — Катя Тонева" text="Още една" text="Към книгата" content-desc="Затвори" ; FATAL(any process)=0 of the app=0 ANR=0
## B-quiz-tablet. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)
QUIZ-tablet q1: no answer buttons: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" text="Събития" text="Дейности" text="Контакти" text="ЧИТАЛИЩЕТО" text="За читалището" text="История и мисия" 
QUIZ-tablet answers learned: 
QUIZ-tablet: one pass only
## B-np-tablet. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once
REC an-np-press-tablet (emu): FRAMES: 250 recorded frames (0.00–12.34 s) → 248 frames at 20 fps
MOTION np-press-tablet: motion +1.50 … +5.30 s after the tap (3.80 s, 10 changed frames of 248; largest change 56.6 % of the screen); picks [('25', '+2.45s'), ('mid', '+3.40s'), ('75', '+4.35s'), ('end', '+5.70s'), ('at0.5', '+2.00s'), ('at1.0', '+2.50s'), ('at1.5', '+3.00s')]; sheet 36 frames
NP-tablet first open: Страница 1 от 1; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" content-desc="Отвори във външно приложение" content-
ROT np-tablet: turned (1 → 0): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" text="Баба Дамяна разказва" co
ROT np-tablet: back (1): front app; content-desc="Баба Дамяна разказва. Страница 1 от 1. Щипни или докосни двукратно, за да увеличиш." content-desc="Назад" ; FATAL(any process)=0 of the app=0 ANR=0
NP-tablet CACHED article reopened: page label after [ 2986 2943 3004 ] ms (dump polling, ~0.3–1 s per dump)
REC an-np-cached-tablet (emu): FRAMES: 108 recorded frames (0.00–6.25 s) → 126 frames at 20 fps
MOTION np-cached-tablet: motion +1.50 … +3.85 s after the tap (2.35 s, 6 changed frames of 126; largest change 12.5 % of the screen); picks [('25', '+2.05s'), ('mid', '+2.65s'), ('75', '+3.25s'), ('end', '+4.25s')]; sheet 25 frames
NET the app's connections DROPPED (uid 10216): 1 rule(s)
NET the app's connections allowed again: 0 rule(s) left
REC an-np-press-slow-tablet (emu): FRAMES: 243 recorded frames (0.00–14.25 s) → 286 frames at 20 fps
MOTION np-press-slow-tablet: motion +1.65 … +9.25 s after the tap (7.60 s, 35 changed frames of 286; largest change 56.6 % of the screen); picks [('25', '+3.55s'), ('mid', '+5.45s'), ('75', '+7.35s'), ('end', '+9.65s'), ('at1', '+2.65s'), ('at2', '+3.65s'), ('at3', '+4.65s'), ('at5', '+6.65s'), ('at6', '+7.65s')]; sheet 40 frames
NP-tablet second article (connections held 5 s): Страница 1 от 2; content-desc="Баба Дамяна разказва (продължение). Страница 1 от 2. Щипни или докосни двукратно, за да увеличиш." content-desc="Предишна страница" text="Страница 1 от 2" content-desc="Следваща страница
NET the app's connections allowed again: 0 rule(s) left
NP-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-tl-tablet. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)
REC an-tl-tablet (emu): FRAMES: 178 recorded frames (0.00–12.19 s) → 245 frames at 20 fps
MOTION tl-tablet: motion +1.55 … +9.50 s after the tap (7.95 s, 26 changed frames of 245; largest change 10.8 % of the screen); picks [('25', '+3.50s'), ('mid', '+5.50s'), ('75', '+7.50s'), ('end', '+9.90s'), ('at0.9', '+2.45s'), ('at1.3', '+2.85s'), ('at2.2', '+3.75s')]; sheet 37 frames
TIMELINE-tablet jank (4 recorded swipes): frames 42, janky 42 (100.00%), p50 600ms, p90 650ms, p95 700ms, p99 800ms, slow UI thread 33
ROT tl-tablet: turned (1 → 0): front app; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основав
ROT tl-tablet: back (1): front app; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от; FATAL(any process)=0 of the app=0 ANR=0
## B-join-tablet. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)
offline: airplane=1
IME now: org.pc.helper/.Ime
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
JOIN-tablet before: consent [checkable=true checked=false bounds=[169,1007][2528,1127]]; ready line absent
REC an-join-heart-tablet (emu): FRAMES: 176 recorded frames (0.00–9.26 s) → 186 frames at 20 fps
MOTION join-heart-tablet: motion +1.40 … +3.85 s after the tap (2.45 s, 10 changed frames of 186; largest change 12.8 % of the screen); picks [('25', '+2.00s'), ('mid', '+2.60s'), ('75', '+3.20s'), ('end', '+4.25s'), ('at0.6', '+2.00s'), ('at1.2', '+2.60s'), ('at2', '+3.40s')]; sheet 31 frames
JOIN-tablet after the consent tap: consent [checkable=true checked=true bounds=[169,1007][2528,1127]]; ready line „Всичко е попълнено…“ SHOWN; sent no; airplane 1
ROT join-tablet: turned (1 → 0): front app; text="Тест Тестов Тестов" text="с. Яворец, ул. Тестова 1" text="Населено място и адрес *" text="0888000000" text="Телефон *" 
ROT join-tablet: back (1): front app; text="с. Яворец, ул. Тестова 1" text="Населено място и адрес *" text="0888000000" text="Телефон *" ; FATAL(any process)=0 of the app=0 ANR=0
JOIN-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-emb-tablet. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“
EMB-tablet: save @ 1870 1395, the canvas on the screen [1381 176 2421 853]
REC an-emb-knot-tablet (emu): FRAMES: 144 recorded frames (0.00–8.32 s) → 167 frames at 20 fps
MOTION emb-knot-tablet: motion +2.10 … +3.75 s after the tap (1.65 s, 7 changed frames of 167; largest change 3.7 % of the screen); in the box 1381 176 2421 853: NO change; picks [('25', '+2.50s'), ('mid', '+2.90s'), ('75', '+3.30s'), ('end', '+4.15s'), ('at0.4', '+2.50s'), ('at0.8', '+2.90s'), ('at1.2', '+3.30s'), ('at1.6', '+3.70s')]; sheet 30 frames
EMB-tablet after save: snackbar []; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Съобщения" 
ROT emb-tablet: turned (1 → 0): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="
ROT emb-tablet: back (1): front app; content-desc="Платно за шевица, 15 на 15 клетки, 7 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="; FATAL(any process)=0 of the app=0 ANR=0
EMB-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-season-tablet. Home after a cold start on: 070810002027.00:summer (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:46 EET
TZ: Fri 2026-12-18 22:46:33 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Jul  8 10:00:02 EEST 2027
REC an-season-summer-tablet (emu): FRAMES: 253 recorded frames (0.00–20.29 s) → 407 frames at 20 fps
MOTION season-summer-tablet: motion -0.10 … +2.45 s after the tap (2.55 s, 8 changed frames of 407; largest change 71.9 % of the screen); picks [('25', '+0.50s'), ('mid', '+1.15s'), ('75', '+1.80s'), ('end', '+2.85s'), ('at3', '+2.90s'), ('at5', '+4.90s'), ('at7', '+6.90s'), ('at9', '+8.90s'), ('at11', '+10.90s')]; sheet 53 frames
SCENE season-summer-tablet: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 2472 98 2520 146, scene box 2372 100 2462 192]
SCENE season-summer-tablet colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE season-summer-tablet (2027-07-08 10:00 EEST): greeting []; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" 
ROT dates-summer-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-summer-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2027-07-08 07:01 UTC
device date now: Fri Dec 18 20:47:49 UTC 2026
B-season-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-birthday-tablet. Home after a cold start on: 121710002026.00:birthday (device date moved, Europe/Sofia)
timezone → Europe/Sofia: prop Europe/Sofia; device Fri 2026-12-18 22:48 EET
TZ: Fri 2026-12-18 22:48:31 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Dec 17 10:00:02 EET 2026
REC an-birthday-birthday-tablet (emu): FRAMES: 256 recorded frames (0.00–20.30 s) → 407 frames at 20 fps
MOTION birthday-birthday-tablet: motion -0.05 … +4.95 s after the tap (5.00 s, 17 changed frames of 407; largest change 70.2 % of the screen); picks [('25', '+1.20s'), ('mid', '+2.45s'), ('75', '+3.70s'), ('end', '+5.35s'), ('at3', '+2.95s'), ('at5', '+4.95s'), ('at7', '+6.95s'), ('at9', '+8.95s'), ('at11', '+10.95s')]; sheet 52 frames
SCENE birthday-birthday-tablet: SCENEAT: the messages icon box looks the same in the first frame (the header was already drawn?) [messages icon 2472 98 2520 146, scene box 2372 100 2462 192]
SCENE birthday-birthday-tablet colours: final frame, scene box: yellow 0.0 %, red 0.0 %, green 0.0 %
DATE birthday-birthday-tablet (2026-12-17 10:00 EET): greeting [text="Честит рожден ден, читалище!" ]; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" 
BIRTHDAY tablet: title SHOWN; years [навършва 104 години] (expected 104 in 2026)
BIRTHDAY tablet: „На този ден“ hidden (expected)
ROT dates-birthday-tablet: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT dates-birthday-tablet: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-12-17 08:01 UTC
device date now: Fri Dec 18 20:49:55 UTC 2026
B-birthday-tablet: FATAL(any process)=0 of the app=0 ANR=0
## B-onb-tablet. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)
REC an-onb-door-tablet (emu): FRAMES: 155 recorded frames (0.00–12.33 s) → 247 frames at 20 fps
MOTION onb-door-tablet: motion +1.05 … +5.00 s after the tap (3.95 s, 13 changed frames of 247; largest change 70.0 % of the screen); picks [('25', '+2.00s'), ('mid', '+3.00s'), ('75', '+4.00s'), ('end', '+5.40s'), ('at1', '+2.05s'), ('at2', '+3.05s'), ('at3', '+4.05s'), ('at4', '+5.05s')]; sheet 37 frames
ONB-tablet page 1: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в
ROT onb1-tablet: turned (1 → 0): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec
ROT onb1-tablet: back (1): front app; text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — вина; FATAL(any process)=0 of the app=0 ANR=0
REC an-onb-book-tablet (emu): FRAMES: 156 recorded frames (0.00–8.33 s) → 167 frames at 20 fps
MOTION onb-book-tablet: motion +1.95 … +3.45 s after the tap (1.50 s, 6 changed frames of 167; largest change 5.1 % of the screen); picks [('25', '+2.30s'), ('mid', '+2.70s'), ('75', '+3.05s'), ('end', '+3.85s'), ('at0.6', '+2.55s'), ('at1.2', '+3.15s'), ('at2', '+3.95s')]; sheet 29 frames
ONB-tablet page 2: text="Пропусни" text="Удобно за теб" text="Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“." text="Размер на текста" text="Малък" text="Стандартен" 
REC an-onb-horo-tablet (emu): FRAMES: 144 recorded frames (0.00–8.26 s) → 166 frames at 20 fps
MOTION onb-horo-tablet: motion +2.90 … +5.40 s after the tap (2.50 s, 6 changed frames of 166; largest change 15.6 % of the screen); picks [('25', '+3.50s'), ('mid', '+4.15s'), ('75', '+4.75s'), ('end', '+5.80s'), ('at0.6', '+3.50s'), ('at1.2', '+4.10s'), ('at2', '+4.90s')]; sheet 29 frames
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
## NH-tab-port. Начало: greeting, quick actions, then to the end (1.2.54, 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0)
CAP tablet-port/tab-port-home-top: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=44 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
HOME tab-port-top: greeting [text="Добър вечер"] (Sofia 23 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
CAP tablet-port/home-tab-port-gallery-section: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Последни новини
HOME gallery section (home-tab-port): header at y=1275; nodes below it:  Каталог , Моето , Новини , Още , Всички снимки , Снимка 1 , Фотодокументална изложба , 9 снимки ,
CAP tablet-port/tab-port-home-end: targets=27 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Дъхът на спомените — том 3
HOME-END tab-port: 10 swipes in 52 s, uiautomator dump failures 0; last texts: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том 3" ; front app
GFX home-scroll-tab-port frames=   84  janky=84 (100.00%)  p50=650ms p90=1250ms p95=1350ms p99=1550ms  slowUI=30 slowDraw=84 highInput=0
HOME tab-port: FATAL(any process)=0 of the app=0 ANR=0
## B-worm-tablet-port. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)
WARN: tab bar not reached
WORM-tablet-port: „За теб“ after 3 swipes; HDR 'За теб': text 2077..2131 (h 54 px), next node top 2163 (gap 32 px)
REC an-worm-home-tablet-port (emu): FRAMES: 200 recorded frames (0.00–8.21 s) → 165 frames at 20 fps
MOTION worm-home-tablet-port: NO CHANGE after the tap (max 0 px)
WORM-tablet-port after: HDR 'За теб': not on the screen
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34t_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34t_36x app FATAL blocks: 0; ANR of the app: 0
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
contact sheets: 24 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2997 мс, последен 2710 мс | Пълно показване: медиана 3200 мс, последно 3115 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2997 мс, последен 2710 мс" text="Пълно показване: медиана 3200 мс, последно 3115 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4182', '5386', '7206', '10111', '10640', '10967', '11488', '11817', '16641']): 3475 in 45 groups
    1189  W/Codec2Client: query -- param skipped: index = #.
     887  W/ColorUtils: expected specified color aspects (#:#:#:#)
     311  E/MediaCodec: Media Quality Service not found.
     311  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     311  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     270  W/HWUI: Image decoding logging dropped!
      14  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      14  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      14  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      13  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void cl#.l()(r#-map-id-#caf#a#f#ee#a#bd#f
      11  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      11  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      11  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      11  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      11  W/HWUI: Unknown dataspace #
      10  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      10  W/AMessage: failed to deliver message as target handler # is gone.
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@d#d#d
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@ffc#
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#d#bc#
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       3  W/InteractionJankMonitor: Initializing without READ_DEVICE_CONFIG permission. enabled=true, interval=#, missedFrameThreshold=#, frameTim
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@f#d#c#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#e#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@#d#f
       2  W/RemoteInputConnectionImpl: requestCursorUpdates on inactive InputConnection
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#ebe#
contact sheets: 25 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4182', '5386', '7206', '10111', '10640', '10967', '11488', '11817', '16641']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 126
   skipped-frames events=126 max=243 total=6213
== Davey: 508
   davey events=508 max=4486ms median=867ms
== NativeLink: 11
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w34u_36x

```
part w34u_36x; APK: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
base APK: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.54 49cb38b built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5198971 bytes
installed:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## U0. Install 1.2.53 (1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh
installed base: 1.2.53 0fe631d built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001300; update manifest: the real one (releases/latest) size 5143193;  versionCode=2001300 minSdk=26 targetSdk=37  versionName=1.2.53 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5263 ms
## U1. On 1.2.53: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 2 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 28 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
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
STATE before: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE before: app jobs in JobScheduler: 0 []
## U2. adb install -r of 1.2.54 over 1.2.53, the first launch recorded (no intro, no celebration expected; the season scene may play)
adb install -r: Success; now:  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
REC an-upgrade-first (emu): FRAMES: 182 recorded frames (0.00–14.33 s) → 287 frames at 20 fps
MOTION upgrade-first: motion +3.65 … +6.20 s after the tap (2.55 s, 6 changed frames of 287; largest change 92.2 % of the screen); picks [('25', '+4.25s'), ('mid', '+4.90s'), ('75', '+5.55s'), ('end', '+6.60s'), ('at2', '+5.65s'), ('at4', '+7.65s'), ('at6', '+9.65s'), ('at8', '+11.65s')]; sheet 41 frames
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="1
CAP upgraded/u-01-first-screen: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
UPGRADE first screen: intro none; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="18 декември 2026 г. · Св. Модест, патр. Йерусалимски. Св. мчк
HOME upgraded: greeting [text="Добър вечер"] (Sofia 22 h → expected „Добър вечер…“); quick actions [Събития / Галерия / За читалището / Контакти → GUEST set]
UPGRADE first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7507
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
WANT list on 1.2.54: text="Наличност към 14.12.2026" text="Плъзни книга настрани, за да я премахнеш." text="Белият дома" text="Николай Симеонов" text="налична" content-desc="Още действия: Белият дома" text="12 -те вятъра" text="Гарфилд, Джудит и др." text="налична" content-desc="Още действия: 12 -те вятъра" content-desc
CAP upgraded/u-palette: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
CAP upgraded/u-tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP upgraded/u-tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP upgraded/u-tab-my: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Вход · Добави читателска карта · БИБЛИОТЕКА · Читателска карта
CAP upgraded/u-tab-news: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=50 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед календар · Всички · Библиотека
CAP upgraded/u-tab-more: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Стани член · Заявление · 2,00 € на година · Галерия · Снимки от сайта · Дари спомен · Стари снимки за фотоархива
## U4. A third book into „Искам да прочета“ after the update: the normal snackbar, NO first-book confetti
REC an-upgrade-want-third (emu): FRAMES: 127 recorded frames (0.00–8.18 s) → 164 frames at 20 fps
MOTION upgrade-want-third: motion +1.85 … +5.10 s after the tap (3.25 s, 10 changed frames of 164; largest change 6.6 % of the screen); picks [('25', '+2.65s'), ('mid', '+3.45s'), ('75', '+4.25s'), ('end', '+5.50s')]; sheet 30 frames
U4 snackbar [] (expected „Добавена…“)
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 16 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w34u_36x (API 36, 1.2.54): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w34u_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 15 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=7
== MISSING: 0 distinct
== SMALL: 5 distinct
   'Всички'  [3 screens: b-home, u-01-first-screen, u-tab-home]
   'Известия'  [1 screens: u-tab-my]
   'СБ 105 г. от рождението на Бла'  [1 screens: u-tab-news]
   'Жан-Батист Молиер'  [1 screens: u-tab-news]
   'Добави на началния екран'  [1 screens: u-tab-more]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: чака | Първи старт след обновяването | Първи кадър 5555 мс, пълно показване 6820 мс | Студен старт · 1 | Първи кадър: медиана 2224 мс, последен 2224 мс | Пълно показване: медиана 2748 мс, последно 2748 мс | Преди това · Версия 1
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 5555 мс, пълно показване 6820 мс" text="Студен старт · 1" text="Първи кадър: медиана 2224 мс, последен 2224 мс" text="Пълно показв
APP W/E lines (pids ['4198', '7507', '9663']): 256 in 26 groups
      77  W/Codec2Client: query -- param skipped: index = #.
      57  W/ColorUtils: expected specified color aspects (#:#:#:#)
      21  W/HWUI: Image decoding logging dropped!
      20  E/MediaCodec: Media Quality Service not found.
      20  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      20  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       3  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       3  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       3  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=le#@#f#a#
       3  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#c#f#
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#b#-#f#d-#d#-#d#d-#b#, generation=#)
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at n# b#.a(java.lang.Object, bi#, i#)(r#-map
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object g#.t(java.lang.Object)
       1  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       1  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object li#.getValue()(r#-map-id
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void cl#.l()(r#-map-id-#caf#a#f#ee#a#bd#f
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=qe#@#b#e#
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4198', '7507', '9663']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 20
   skipped-frames events=20 max=100 total=1062
== Davey: 74
   davey events=74 max=2762ms median=880ms
== NativeLink: 3
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

