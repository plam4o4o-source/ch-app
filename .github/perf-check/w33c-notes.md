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
