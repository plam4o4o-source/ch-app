TEMPORARY A/B on debug/w30-type (wave 27, stream perf): typing in the catalogue search and the cold start — main
638b8a33 (1.2.45) against the candidate wave27/perf. Harness: w29.sh (typing, part_y) + w30.sh (cold start), analysis
w29.py (main-thread CPU (Running) per doFrame of each interaction, as in [../v143type/index.md](../v143type/index.md))
and w30.py (cold starts).

- BASE = main 638b8a33 (`base`, org.chyavorec.app.b), NEW = wave27/perf (`x`, org.chyavorec.app), MID = main
  638b8a33 + `w30-start.patch` (`h`, org.chyavorec.app.c; DEBUG ONLY, never released: profileable by shell, trace
  sections `w30 …` around the steps of Application.onCreate and MainActivity.onCreate, markers when the root content is
  composed without/with the settings, async sections `w30 bg …` for the background warm-up, and every main-looper
  message as a section `msg …`). All prodRelease (minified) x86_64, throwaway key, compiled speed-profile from the
  APK's baseline profile (as installed from the store).
- Parts `wa33`/`wa36x` (API 33/36): typing as in v143type (test IME, a letter every 350 ms, 3 words with × after each,
  then a word at 120 ms per letter and ×), 8 rounds, each variant in a new process, the order alternating.
  Columns: `worst` — the highest CPU of one doFrame of the interaction; frames over 16/25/30 ms in total;
  `CPU of all frames` — the sum over the doFrames; `main-thread CPU` — all Running time of the main thread.
- Parts `cs33`/`cs36x`: cold starts (`am force-stop` of all three, Home, `am start -W`; the page cache stays warm),
  untraced, CS_R rounds × base/x/h alternating → TotalTime medians; then traced cold starts (Perfetto: sched, atrace
  gfx view am dalvik input wm res binder, the app sections) analysed by `w30.py start`: the startup window
  (android_startups), the phases (bindApplication, activityStart, activityResume, the first doFrame), the main thread
  running / runnable / sleeping / io, the top main-thread slices by CPU, the busiest threads of the app, the share
  of all CPUs busy.
- Host CPUs of the runners differ: compare variants within one part.
