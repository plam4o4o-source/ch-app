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
- Run 1 (parts `wa33`/`wa36x`, `cs33`/`cs36x`): NEW = wave27/perf 09d4394e (the arriving catalogue rows get their
  cover a frame later). Cold start (h traces): the app's own code on the main thread is a few ms; the time goes to
  waiting — binder under a saturated 2-CPU emulator, the RenderThread creating the EGL context / loading the GL driver
  (API 36: `earlyPreloadGlContext` 1–2 s, which `activityResume` waits for), Skia shader compilation (cache misses) of
  the first frame; from the app: the 5 font files opened again on the main thread in the first frame (the warm-up via
  Resources.getFont does not fill Compose's cache) and background work competing for the CPU.
- Run 2 (parts `cs33`/`cs36x`, CS_R 20): NEW = wave27/perf b12889aa (+ the fonts warmed through Compose's
  FontFamily.Resolver; WorkManager scheduling, download/share pruning and the widget after the first drawn frame).
  `main_fonts` — font files opened on the main thread during the startup.
- Run 2 result: TotalTime medians base → x: API 33 2605 → 2491 ms, API 36 2086 → 2226 ms (20 each; within the noise,
  permutation p 0.63 / 0.15); `main_fonts` 5 → 0. The deferral of the background work was dropped.
- Run 3 (parts `cs33`/`cs36x`, CS_R 20): NEW = wave27/perf 2de2f7a1, the final head (the deferred rows of run 1 + only
  the font warm-up through Compose for the start).
