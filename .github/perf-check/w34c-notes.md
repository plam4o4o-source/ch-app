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
