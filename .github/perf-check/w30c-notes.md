TEMPORARY check on debug/w30-check of two release candidates against release 1.2.48 (main 7d9670db):
1.2.49 = 9c441463 (wave30/integ: insets, the navigation guard, holidays in the opening hours, „В ремонт“, updater /
notification / locale fixes, „ти“ texts and the date formats, ISBN-10 with X, the book title at large fonts, TalkBack
labels) and 1.2.50 = 28b78c0a (wave31/integ, contains 1.2.49: the new design). All built as prodRelease (minified)
x86_64 with the same throwaway key and package org.chyavorec.app (versionCodes 2000800 / 2000900 / 2001000), so
`adb install -r` of a candidate over 1.2.48 is a real update that keeps the data; the devDebug builds
(org.chyavorec.app.dev, demo sign-in DEMO-0001) give a signed-in reader for the loans. No app code is changed.

- `w30f49_26` / `w30f49_36x` / `w30f50_26` / `w30f50_36x` — crash crawl of one candidate: every tab, every target on
  Начало / Моето / Новини / Още (`CRAWL` lines), catalogue (search, every sort order, filters, shelf, the scrubber
  tap / drag, „Белият дома“ with 7 copies), the book page (details, „Искам да прочета“, share, more actions; a book off
  the shelf with „Попитай“ / „Кажи ми“; the hold is never tapped), events list / calendar / leaf, gallery album → photo
  → 3 swipes → back, contacts, documents, settings, messages, „Стани член“ (no send), the scanner with the manual
  ISBN 080442957X, the Home search and the Search screen. Shots in `shots/tour/fn/`.
- `w30v49_*` / `w30v50_*` — every screen (the w20 tour + the shelf chip, scrubber, contacts hours, Search) in dark,
  at font scale 2.0 and 1.3 (`shots/tour/dark|font200|font130/`).
- `w30s26` / `w30s36x` — 1.2.48 first, then 1.2.49 installed over it, with 3-button navigation: `STRIP` lines (bottom
  bar top, the list's bottom edge, the uniform band above the bar) for Каталог / Моето / Новини / Още / Начало at the
  top, scrolled and at the end (`shots/strip/`); `SEARCH SCREEN` / `KB` — the Search screen, the login and card forms
  with a 280 dp test keyboard (the helper's ImeKb) and its Search key; `DBACK` / `DTAP` — double Back on Settings;
  `CUTOUT` (API 36) — an emulated tall cutout in landscape.
- `w30h36x` — 1.2.48 then 1.2.49: the clock on 25 Dec 2026 10:00 (Коледа), 24 Dec and 23 Dec 10:00 (`HOURS`,
  `HOLIDAY`, `WIDGET` lines, `shots/hours/`, `shots/widget/`); `DATES` lines — the date formats on the book pages,
  events, news, in English, and in the loans / Home card / history of the 1.2.49 devDebug with the demo sign-in.
- `w30o36x` — 1.2.50 screenshots for the owner, full size in `shots/owner/phone-light/` (and `phone-dark/`,
  `phone-font200/`): book page, catalogue with grouped copies and the scrubber, the scrubber drag with the bubble,
  Home „Най-търсени“, Още, Settings with the large title expanded / collapsed, events with sticky month headers,
  contacts with the hours table, documents, messages, gallery opening (3 frames of the transition picked from a
  recording: `gal-04-opening-1/2/3`; all frames in `frames/`); loans with the demo sign-in (emulator screenshots,
  FLAG_SECURE).
- `w30t36x` — tablet 1600x2560 px at 320 dpi in landscape: the owner set (`shots/owner/tablet-land/`), rotation on every
  main screen of 1.2.50 and of 1.2.49 (`shots/tour/tablet-rot50|tablet-rot49/`).
- `w30u26` / `w30u36x` — 1.2.48 with bells on Игнажден and Силивистри and two books in „Искам да прочета“ →
  `adb install -r` 1.2.50 → first launch; the bells and the list after the update (`state/` before / after).
