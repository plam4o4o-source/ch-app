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
