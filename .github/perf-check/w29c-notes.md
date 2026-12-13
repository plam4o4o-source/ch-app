TEMPORARY check on debug/w29-check: the events hotfix 70dfb4aa on claude/charming-rubin-3lzor2 (the 1.2.48
candidate) against release 1.2.47 (main 8ff0e84c). Both built as prodRelease (minified) x86_64 with the same
throwaway key and the same applicationId org.chyavorec.app, so `adb install -r` of the candidate over 1.2.47 is a
real update that keeps the data. No app code is changed. The live site chyavorec.org serves the calendar
(`/javora/index.json` and `/data/events-2027.json`). Device clock 13 Dec 2026 10:00 Europe/Sofia unless stated.

- `w29u26` / `w29u36x`: 1 upgrade — on 1.2.47 bells on Игнажден (20.12), Силивистри (15.01, rolled to 2027) and,
  informational, Богоявление (06.01; the 2027 site title is „Богоявление · Йордановден“, so the migration is
  expected to drop it); pinned shortcuts to Игнажден and Силивистри; state before / after in `state/` (event_reminders,
  WorkManager specs, event-keys prefs, public cache files: `events:list` = 6124…, `events:v2` = 28be…), shortcuts in
  `shortcut-*-app.txt`; 2 the list (`events-dec13.txt`, the checks in summary.txt as EVCHECK), the calendar marks, the
  leaves of Коледа / „Празник на пелина“ / Игнажден; 3 Home (`home/`) and the main widget; 4 the clock at 21 Dec 2026
  and 1 Jan 2027 10:00 (`events-dec21.txt`, `events-jan01.txt`; the list is collected down to mid-January only, so
  the December 2027 entries of the 2027 calendar are not part of the check).
- `w29n26` / `w29n36x`: 5 fresh install of the candidate; Settings › Известия › „Събития“ off → the bell of Игнажден
  → snackbar „Включи“ → tapped; off again → clock to 19 Dec 18:00:20 (the reminder time) → no reminder (if the
  WorkManager job does not run by itself after the clock jump it is forced with `cmd jobscheduler run -f` for that
  job only); on → bell on „Нова година“ (reminder 20 Dec 18:00) → clock to 20 Dec 18:00:20 → the reminder arrives.
