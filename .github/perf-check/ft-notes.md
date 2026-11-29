TEMPORARY test on debug/full-test-143: main 474be27 (release v1.2.43 + two dependency bumps), no app code changed.

- `app.apk` — prodRelease (minified) x86_64, throwaway key, org.chyavorec.app; `app-dev.apk` — devDebug (demo sign-in
  DEMO-0001); `app-base.apk` — v1.2.42 as org.chyavorec.app.b (A/B in one emulator run); `app-base-upd.apk` — v1.2.42
  as org.chyavorec.app (update, cold start A/B); `app-new-upd-local.apk` — main with versionCode-1 and the update
  manifest on the runner (the in-app update dialog).
- New parts (`ft.sh`): `vis33a` (bg light + dark), `vis33b` (en light + dark), `vis36x` (API 36: bg light, en dark) —
  every screen: `shots/tour/<config>/` is the tour, `<config>-new` the newer screens (embroidery, old newspaper,
  timeline, quiz, settings, event), `<config>-x` „Дари спомен“ and the empty states; `big33` — font 1.3 + dark, font
  1.5 + dark + English, phone landscape; `fn33` / `fn36x` — crawl of every target on Начало / Моето / Още, catalogue,
  „Искам да прочета“, gallery, settings through the UI; `w25a33` / `w25a36x` — the 1.2.43 features („Отворено сега“
  by device time, empty states, the first frames after a tab switch and after Back from a book, animations off);
  `dv33` / `dv36x` — devDebug with the demo sign-in (card, loans, renew, messages, diary, the sign-out dialog with the
  diary checkbox, loan reminders by weekday); `pf33` / `pf36x` — main-thread CPU per frame of the main flows (Perfetto,
  as in v142perf), main against v1.2.42, and memory; `st33` — cold start A/B; `ntf33` — notification settings.
- Parts of the older harness files, as they were: `smk33` `smk36x` (crash smoke: timeline, quiz to 5/5, event and
  calendar, „Дари спомен“, share to the app, dark, font 2.0, tablet), `c36` (API 36: tour, rotation, process death,
  monkey), `tour38b` (font 1.3, 320 dp, tablet), `robust` (rotation and process death on every screen), `offline`,
  `func`, `dev38`, `perf38` (idle CPU, jank, memory), `mon38` (monkey 2 × 6000), `upd33` (v1.2.42 → main with state),
  `dm33` (in-app update from a local HTTPS server), `wd33` (widgets), `onb36` (first launch), `gtb33` `gtb36x` `fbk33`
  `fty33` (frame CPU A/B: tab entries, Back from a book, typing in the catalogue search).
- Section titles inside the older parts still carry the version numbers they were written for (1.2.35 … 1.2.40):
  „new“ is always main 474be27 and „base“ v1.2.42.
- Host CPUs of the runners differ (a part can be 2× slower than another): compare numbers only within one part.
- The device clock is changed in `w25a*` and `dv*` (the „Отворено сега“ badge and the loan reminders depend on the
  weekday and the hour); it is set back from the runner's clock at the end of the part.
