# Typing in the catalogue search after 1.2.43: NEW (16f6334f) against BASE (5a145786), emulator A/B

TEMPORARY A/B on debug/w29-type: typing in the catalogue search after 1.2.43 (main 474be274) against 1.2.42
(5a145786) — main-thread CPU (Running time) per doFrame from a Perfetto trace of each interaction, as in
[../v142perf/index.md](../v142perf/index.md) (harness w28.sh → w29.sh, analysis w29.py).

- BASE = org.chyavorec.app.b, NEW = org.chyavorec.app; both prodRelease (minified) x86_64, throwaway key; each variant
  in a new process, rounds alternate the order.
- NEW built with `w29-exp.patch` (DEBUG ONLY, never released): variants by launch flags (`--es w29 <flags>`), a label
  `base`, `x` (NEW without flags) or `x-<flag>+<flag>`: `old` — the catalogue list rows exactly as in 1.2.42
  (`animateItem()` with the fade out, onClick only navigates, no return-rows bookkeeping / window size read);
  `fo` — only the fade out of the removed rows restored; `nr` — only the return-rows bookkeeping removed (no stand-in
  rows, no window size read, onClick only navigates); `sx` — the suggestions row leaves without its fade/shrink.
  The patch also writes zero-length trace markers (`w29 scr` CatalogScreen body, `bar` top-bar actions, `sin` the
  search field, `chip` a field chip, `sug` the suggestions row, `item` a list item lambda, `row` BookListItem composed,
  `fresh` a new or reused row composition); their counts per interaction are in the tables (BASE has none).
- Parts: `ya33`/`ya36x` — typing 3 words (test IME, a letter every 350 ms; the debounce is 200 ms, so every letter is
  searched), × after each, then a word at 120 ms per letter (`typef`) and × (`clearf`); speed-profile (the APK's
  baseline profile, as installed from the store). `ys33`/`ys36x` — the same after `cmd package compile -m speed`
  (everything compiled: the code alone, without the differences of the profiles). `yb33`/`yb36x` — Back from a book
  (rows 1–3, key Back). API 33 unless the part name ends in 36x (API 36).
- Columns: `worst` — the highest CPU of one doFrame in the window; `entry frame` — the first doFrame with ≥ 8 ms,
  `next` — the one after it; frames over 25/30 ms in total; `CPU of all frames` — the sum over the doFrames of the
  window; `main-thread CPU` — all Running time of the main thread in the window (also input, IME, coroutines).
- Host CPUs of the runners differ (a part can be 2× slower than another): compare variants within one part.
- Run 1 (parts `ya*`, `ys*`, `yb*`): BASE 5a145786 against NEW = 474be274 + `w29-exp.patch`.
- Run 2 (parts `yc*`): NEW = 474be274 + `w29-exp2.patch` (= `w29-exp.patch` + two flags): `hp` — the page of results
  and „Покажи още“ read before the LazyColumn, not inside its item DSL (a new query with the same results does not
  rebuild the list items); `st` — the field chips capture only the selected field, not the whole query with its text
  (they are not recomposed at every letter).
- Runs 1–2: the catalogue rows of 1.2.43 are composed again at every state change while typing (marker `row` = `item`:
  ~55–66 rows per word against ~18–20 with `nr`/`old`): the row's onClick (opening a book with the heights of the
  visible rows for the return) held the current state and the layout key and was not remembered, so BookListItem was
  never skipped. `fo` (the fade out) made no consistent difference; `sx` shortened the frames after ×; `st` removed
  the chip recompositions (25 per word → 0); `hp` alone did nothing (the list DSL still held the same captures).
- Run 3, the final A/B (parts `za*` typing/×, `zb*` Back from a book; more rounds): BASE 5a145786 (`base`,
  org.chyavorec.app.b), MAIN 474be274 (`m`, org.chyavorec.app.c) and NEW = wave26/perf (`x`, the fix: the result list
  as CatalogResultList with remembered callbacks, the chips hold only the field, the suggestions row leaves at once);
  no patch, no markers.

## Runs and parts

debug/w29-type (runs in runs.txt, latest 46489058404 @ 9df2791). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x (API 36). Per-part table: <part>/table.md; screen recordings as frames in <part>/frames/<name>/ and contact sheets in <part>/sheets/. The previous A/B: [../v142perf/index.md](../v142perf/index.md).

| part | status |
|---|---|
| ya33 | COMPLETE; part=ya33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| ya36x | COMPLETE; part=ya36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| yb33 | COMPLETE; part=yb33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| yb36x | COMPLETE; part=yb36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| yc33 | COMPLETE; part=yc33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| yc36x | COMPLETE; part=yc36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| ys33 | COMPLETE; part=ys33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| ys36x | COMPLETE; part=ys36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| za33 | COMPLETE; part=za33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| za36x | COMPLETE; part=za36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| zb33 | COMPLETE; part=zb33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| zb36x | COMPLETE; part=zb36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE)
1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN, variant m)
1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW)
app.apk 4702662 bytes
app-base.apk 4682814 bytes
app-mid.apk 4701878 bytes
```

## ya33

```
part ya33; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 7763 64-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 5974 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~VemSsGd1KUf8opKMMsUt9Q==/org.chyavorec.app-dEUvjGrghrDeJ3K_4fTvoA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 5809 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~4fnrMLATpbH5-ek_DTv2Lw==/org.chyavorec.app.b-F-eDE365S_Q-u8Df7DwekA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 3.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 18 ms; marks  [no input slice: from the trace start]
  worst frame self: Choreographer#doFrame 30766 3.1
  after type 'приказ' (base): 2446 results
SKIP clear@base@r1-1: no position
M type@base@r1-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after type 'любов' (base): 2446 results
SKIP clear@base@r1-2: no position
M type@base@r1-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r1-3: no position
M typef@base@r1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (base): 2446 results
SKIP clearf@base@r1: no position
M type@x@r1-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x): 2446 results
SKIP clear@x@r1-1: no position
M type@x@r1-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x): 2446 results
SKIP clear@x@r1-2: no position
M type@x@r1-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r1-3: no position
M typef@x@r1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after fast type (x): 2446 results
SKIP clearf@x@r1: no position
M type@x-old@r1-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r1-1: no position
M type@x-old@r1-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r1-2: no position
M type@x-old@r1-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r1-3: no position
M typef@x-old@r1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 12 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r1: no position
M type@x-fo@r1-1: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r1-1: no position
M type@x-fo@r1-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r1-2: no position
M type@x-fo@r1-3: worst 1.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 18 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r1-3: no position
M typef@x-fo@r1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 2 ms, main thread 12 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r1: no position
M type@x-nr@r1-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r1-1: no position
M type@x-nr@r1-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r1-2: no position
M type@x-nr@r1-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 17 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r1-3: no position
M typef@x-nr@r1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 12 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r1: no position
M type@x-sx@r1-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 17 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r1-1: no position
M type@x-sx@r1-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r1-2: no position
M type@x-sx@r1-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r1-3: no position
M typef@x-sx@r1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r1: no position
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r2-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r2-1: no position
M type@x-sx@r2-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r2-2: no position
M type@x-sx@r2-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r2-3: no position
M typef@x-sx@r2: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.6
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r2: no position
M type@x-nr@r2-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r2-1: no position
M type@x-nr@r2-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r2-2: no position
M type@x-nr@r2-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 20 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r2-3: no position
M typef@x-nr@r2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r2: no position
M type@x-fo@r2-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r2-1: no position
M type@x-fo@r2-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r2-2: no position
M type@x-fo@r2-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r2-3: no position
M typef@x-fo@r2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r2: no position
M type@x-old@r2-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r2-1: no position
M type@x-old@r2-2: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r2-2: no position
M type@x-old@r2-3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r2-3: no position
M typef@x-old@r2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r2: no position
M type@x@r2-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x): 2446 results
SKIP clear@x@r2-1: no position
M type@x@r2-2: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  worst frame self: Choreographer#scheduleVsyncLocked 0.5
  after type 'любов' (x): 2446 results
SKIP clear@x@r2-2: no position
M type@x@r2-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r2-3: no position
M typef@x@r2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after fast type (x): 2446 results
SKIP clearf@x@r2: no position
M type@base@r2-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 18 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (base): 2446 results
SKIP clear@base@r2-1: no position
M type@base@r2-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'любов' (base): 2446 results
SKIP clear@base@r2-2: no position
M type@base@r2-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r2-3: no position
M typef@base@r2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after fast type (base): 2446 results
SKIP clearf@base@r2: no position
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (base): 2446 results
SKIP clear@base@r3-1: no position
M type@base@r3-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after type 'любов' (base): 2446 results
SKIP clear@base@r3-2: no position
M type@base@r3-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r3-3: no position
M typef@base@r3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (base): 2446 results
SKIP clearf@base@r3: no position
M type@x@r3-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 17 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x): 2446 results
SKIP clear@x@r3-1: no position
M type@x@r3-2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 18 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x): 2446 results
SKIP clear@x@r3-2: no position
M type@x@r3-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r3-3: no position
M typef@x@r3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after fast type (x): 2446 results
SKIP clearf@x@r3: no position
M type@x-old@r3-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 19 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r3-1: no position
M type@x-old@r3-2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r3-2: no position
M type@x-old@r3-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r3-3: no position
M typef@x-old@r3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 12 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r3: no position
M type@x-fo@r3-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 17 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r3-1: no position
M type@x-fo@r3-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r3-2: no position
M type@x-fo@r3-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r3-3: no position
M typef@x-fo@r3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r3: no position
M type@x-nr@r3-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r3-1: no position
M type@x-nr@r3-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r3-2: no position
M type@x-nr@r3-3: worst 2.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 8 ms, main thread 21 ms; marks  [no input slice: from the trace start]
  worst frame self: Choreographer#scheduleVsyncLocked 2.2
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r3-3: no position
M typef@x-nr@r3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r3: no position
M type@x-sx@r3-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 21 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r3-1: no position
M type@x-sx@r3-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r3-2: no position
M type@x-sx@r3-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r3-3: no position
M typef@x-sx@r3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r3: no position
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r4-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r4-1: no position
M type@x-sx@r4-2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r4-2: no position
M type@x-sx@r4-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 20 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r4-3: no position
M typef@x-sx@r4: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r4: no position
M type@x-nr@r4-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r4-1: no position
M type@x-nr@r4-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r4-2: no position
M type@x-nr@r4-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r4-3: no position
M typef@x-nr@r4: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 12 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r4: no position
M type@x-fo@r4-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r4-1: no position
M type@x-fo@r4-2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r4-2: no position
M type@x-fo@r4-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 17 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r4-3: no position
M typef@x-fo@r4: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r4: no position
M type@x-old@r4-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 18 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r4-1: no position
M type@x-old@r4-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r4-2: no position
M type@x-old@r4-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r4-3: no position
M typef@x-old@r4: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r4: no position
M type@x@r4-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 17 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x): 2446 results
SKIP clear@x@r4-1: no position
M type@x@r4-2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x): 2446 results
SKIP clear@x@r4-2: no position
M type@x@r4-3: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 15 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r4-3: no position
M typef@x@r4: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 12 ms; marks  [no input slice: from the trace start]
  after fast type (x): 2446 results
SKIP clearf@x@r4: no position
M type@base@r4-1: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (base): 2446 results
SKIP clear@base@r4-1: no position
M type@base@r4-2: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 14 ms; marks  [no input slice: from the trace start]
  after type 'любов' (base): 2446 results
SKIP clear@base@r4-2: no position
M type@base@r4-3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 16 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r4-3: no position
M typef@base@r4: worst 0.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 3 ms, main thread 13 ms; marks  [no input slice: from the trace start]
  after fast type (base): 2446 results
SKIP clearf@base@r4: no position
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 12 | 0.3 / 0.6 / 3.1 | 0.0 | 0.0 | 0 | 0 | 3 (3–4) | 16 (15–16) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 12 | 0.4 / 0.4 / 0.8 | 0.0 | 0.0 | 0 | 0 | 3 (3–4) | 16 (15–17) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-fo | 12 | 0.3 / 0.4 / 1.1 | 0.0 | 0.0 | 0 | 0 | 3 (3–4) | 15 (15–16) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-nr | 12 | 0.3 / 0.5 / 2.5 | 0.0 | 0.0 | 0 | 0 | 3 (3–3) | 15 (15–17) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-old | 12 | 0.3 / 0.4 / 0.6 | 0.0 | 0.0 | 0 | 0 | 3 (3–4) | 16 (15–16) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-sx | 12 | 0.3 / 0.3 / 0.4 | 0.0 | 0.0 | 0 | 0 | 3 (3–4) | 16 (15–17) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | base | 4 | 0.3 / 0.3 / 0.4 | 0.0 | 0.0 | 0 | 0 | 3 (3–3) | 13 (13–14) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 4 | 0.3 / 0.3 / 0.4 | 0.0 | 0.0 | 0 | 0 | 3 (3–3) | 14 (13–15) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-fo | 4 | 0.3 / 0.3 / 0.3 | 0.0 | 0.0 | 0 | 0 | 3 (3–3) | 13 (13–14) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-nr | 4 | 0.3 / 0.3 / 0.4 | 0.0 | 0.0 | 0 | 0 | 3 (3–3) | 13 (12–13) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-old | 4 | 0.3 / 0.3 / 0.3 | 0.0 | 0.0 | 0 | 0 | 3 (3–3) | 12 (12–13) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-sx | 4 | 0.3 / 0.5 / 0.8 | 0.0 | 0.0 | 0 | 0 | 3 (3–3) | 14 (13–14) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 0
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5172', '8376', '8950', '9295', '9766', '10176', '10503', '10897', '11242', '11571', '11899', '12234', '13304', '13656', '14001', '14329', '14658', '14990', '15332', '15661', '16051', '16402']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 82
   skipped-frames events=82 max=176 total=5340
== Davey: 127
   davey events=127 max=3424ms median=1399ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 1, 'FATAL': 1} → crashes.txt
```

## ya36x

```
part ya36x; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 9V45 96-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3132 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~kJGALfCIyAKYag7zbbzgqQ==/org.chyavorec.app-mProPufSeYwzhr9O32Ez5Q==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~OM089l9D_G8C9DuQbIJNfQ==/org.chyavorec.app.b-Lb_OoPOIdA7L2RmIZ1uuvA==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 2755 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~OM089l9D_G8C9DuQbIJNfQ==/org.chyavorec.app.b-Lb_OoPOIdA7L2RmIZ1uuvA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~lF5rrhdBM3qgp5CaTye_Zg==/org.pc.helper-ZXZ87gMho0DDHGU6ndQ8FQ==/base.apk| x86_64: [status=run-from-apk] [reason=unknown] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 24.6 ms CPU (rows composed in it 0); frames >16 4, >25 0, >30 0 of 60 (9 with >= 3 ms); entry frame 22.4 + next 22.3 (from the entry: 22.4, 22.3, 0.8, 0.8); frames 184 ms, main thread 125 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.3, TextStringSimpleNode::measure 4.9, AndroidOwner:measureAndLayout 4.6, AndroidOwner:draw 4.4, Compose:applyChanges 1.3, Constructing StaticLayout 1.1
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 8.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 8.5 + next 0.3 (from the entry: 8.5, 0.3, 0.2, 0.5); frames 18 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.1, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 1.0, Constructing StaticLayout 0.8
M type@base@r1-2: worst 22.5 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 45 (5 with >= 3 ms); entry frame 22.5 + next 0.2 (from the entry: 22.5, 0.2, 0.4, 0.3); frames 113 ms, main thread 95 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.3, TextStringSimpleNode::measure 4.5, Compose:applyChanges 4.4, AndroidOwner:draw 4.2, AndroidOwner:measureAndLayout 1.6, Constructing StaticLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 17.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (6 with >= 3 ms); entry frame 17.4 + next 5.0 (from the entry: 17.4, 5.0, 2.9, 14.0); frames 79 ms, main thread 77 ms; marks 
  worst frame self: Compose:recompose 5.4, AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 2.3, Recomposer:recompose 1.8, AndroidOwner:draw 1.7, Record View#draw() 0.9
M type@base@r1-3: worst 15.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 49 (6 with >= 3 ms); entry frame 10.2 + next 0.2 (from the entry: 10.2, 0.2, 0.4, 0.4); frames 98 ms, main thread 78 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.5, AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 2.3, Compose:applyChanges 1.8, AndroidOwner:draw 1.7, Constructing StaticLayout 1.5
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 8.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 8.1 + next 8.0 (from the entry: 8.1, 8.0, 1.2, 1.1); frames 38 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
M typef@base@r1: worst 2.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 84 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 62 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.1, AndroidOwner:measureAndLayout 0.5
  after fast type (base):  results
M clearf@base@r1: worst 7.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 25 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 1.5, Compose:recompose 1.4, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7, Compose:applyChanges 0.6
M type@x@r1-1: worst 21.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 67 (17 with >= 3 ms); entry frame 21.6 + next 0.8 (from the entry: 21.6, 0.8, 0.8, 4.4); frames 147 ms, main thread 124 ms; marks scr=11 bar=11 sin=11 chip=30 sug=6 item=75 row=75 fresh=24 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 10.7, Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.7, Constructing StaticLayout 1.7, Compose:applyChanges 1.3, AndroidOwner:draw 1.1
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 6.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 15 ms, main thread 23 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.1, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
M type@x@r1-2: worst 13.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 53 (6 with >= 3 ms); entry frame 10.4 + next 0.2 (from the entry: 10.4, 0.2, 0.4, 0.3); frames 82 ms, main thread 72 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=59 row=59 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.3, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.3, AndroidOwner:draw 1.3, Constructing StaticLayout 0.6
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 10.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 10.8 + next 10.7 (from the entry: 10.8, 10.7, 1.2, 1.1); frames 41 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.1, Constructing StaticLayout 1.0
M type@x@r1-3: worst 12.6 ms CPU (rows composed in it 13); frames >16 0, >25 0, >30 0 of 60 (10 with >= 3 ms); entry frame 11.2 + next 0.2 (from the entry: 11.2, 0.2, 0.7, 0.6); frames 110 ms, main thread 95 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.9, Compose:recompose 2.6, TextStringSimpleNode::measure 1.3, Compose:applyChanges 1.1, AndroidOwner:draw 0.9, Constructing StaticLayout 0.6
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 10.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (3 with >= 3 ms); entry frame 10.1 + next 10.0 (from the entry: 10.1, 10.0, 1.1, 1.0); frames 40 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.1, Compose:applyChanges 1.8, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.9
M typef@x@r1: worst 9.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 80 (4 with >= 3 ms); entry frame 9.7 + next 5.1 (from the entry: 9.7, 5.1, 5.1, 0.6); frames 86 ms, main thread 75 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.3, Constructing StaticLayout 1.8, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.7
  after fast type (x):  results
M clearf@x@r1: worst 5.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 15 ms, main thread 23 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.2, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6, Compose:applyChanges 0.5
M type@x-old@r1-1: worst 16.4 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 53 (12 with >= 3 ms); entry frame 8.7 + next 0.3 (from the entry: 8.7, 0.3, 0.5, 0.4); frames 135 ms, main thread 102 ms; marks scr=9 bar=9 sin=9 chip=30 sug=6 item=59 row=29 fresh=29 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.7, AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 1.7, Compose:applyChanges 1.7, Constructing StaticLayout 1.6
  after type 'приказ' (x-old): 250 results
M clear@x-old@r1-1: worst 14.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 14.7 + next 0.4 (from the entry: 14.7, 0.4, 0.3, 0.5); frames 25 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: Compose:recompose 4.5, TextLayout:initLayout 3.3, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.2
M type@x-old@r1-2: worst 19.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 49 (8 with >= 3 ms); entry frame 19.0 + next 0.3 (from the entry: 19.0, 0.3, 0.4, 0.3); frames 87 ms, main thread 81 ms; marks scr=9 bar=9 sin=9 chip=25 sug=5 item=61 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 7.1, TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 2.6, Compose:recompose 2.4, Compose:applyChanges 1.4, Constructing StaticLayout 1.4
  after type 'любов' (x-old): 196 results
M clear@x-old@r1-2: worst 8.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (5 with >= 3 ms); entry frame 8.8 + next 8.7 (from the entry: 8.8, 8.7, 4.4, 4.3); frames 45 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.4, AndroidOwner:draw 1.0, TextStringSimpleNode::measure 1.0, Constructing StaticLayout 0.7
M type@x-old@r1-3: worst 22.6 ms CPU (rows composed in it 4); frames >16 2, >25 0, >30 0 of 55 (9 with >= 3 ms); entry frame 12.0 + next 0.2 (from the entry: 12.0, 0.2, 0.4, 0.3); frames 138 ms, main thread 99 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=76 row=20 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.6, Compose:applyChanges 5.4, AndroidOwner:draw 5.1, Recomposer:recompose 2.0, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.4
  after type 'мария' (x-old): 44 results
M clear@x-old@r1-3: worst 8.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 31 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.9, Constructing StaticLayout 0.9
M typef@x-old@r1: worst 4.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 88 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 75 ms, main thread 72 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.2, Compose:recompose 1.2
  after fast type (x-old):  results
M clearf@x-old@r1: worst 6.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 20 ms, main thread 28 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 0.7, AndroidOwner:draw 0.6, TextStringSimpleNode::measure 0.5
M type@x-fo@r1-1: worst 20.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 61 (12 with >= 3 ms); entry frame 20.1 + next 0.3 (from the entry: 20.1, 0.3, 0.3, 0.5); frames 130 ms, main thread 111 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=61 row=61 fresh=24 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 6.1, Compose:recompose 5.3, AndroidOwner:measureAndLayout 4.5, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.1, Constructing StaticLayout 0.9
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r1-1: worst 11.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 11.1 + next 0.4 (from the entry: 11.1, 0.4, 0.4, 0.4); frames 21 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 4.2, Compose:recompose 1.7, Constructing StaticLayout 1.6, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.8
M type@x-fo@r1-2: worst 10.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 44 (6 with >= 3 ms); entry frame 10.3 + next 1.1 (from the entry: 10.3, 1.1, 1.0, 3.4); frames 63 ms, main thread 61 ms; marks scr=9 bar=9 sin=9 chip=25 sug=5 item=61 row=61 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.1, AndroidOwner:draw 1.0, Constructing StaticLayout 0.7
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r1-2: worst 6.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 45 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.3, AndroidOwner:draw 0.9, Compose:applyChanges 0.8, TextStringSimpleNode::measure 0.7, Constructing StaticLayout 0.6
M type@x-fo@r1-3: worst 11.1 ms CPU (rows composed in it 6); frames >16 0, >25 0, >30 0 of 53 (8 with >= 3 ms); entry frame 10.2 + next 0.2 (from the entry: 10.2, 0.2, 0.4, 0.3); frames 84 ms, main thread 74 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.7, Compose:applyChanges 2.2, AndroidOwner:measureAndLayout 1.9, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r1-3: worst 10.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 10.5 + next 8.8 (from the entry: 10.5, 8.8, 1.2, 1.2); frames 39 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.7, binder transaction 1.6, Compose:applyChanges 1.3, AndroidOwner:draw 1.2, TextStringSimpleNode::measure 0.9
M typef@x-fo@r1: worst 2.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 90 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 63 ms, main thread 62 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 0.6
  after fast type (x-fo):  results
M clearf@x-fo@r1: worst 4.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 13 ms, main thread 20 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.2, AndroidOwner:measureAndLayout 0.9, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6
M type@x-nr@r1-1: worst 14.1 ms CPU (rows composed in it 5); frames >16 0, >25 0, >30 0 of 72 (8 with >= 3 ms); entry frame 8.3 + next 0.5 (from the entry: 8.3, 0.5, 1.0, 1.0); frames 107 ms, main thread 85 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=62 row=25 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.2, Compose:onForgotten 3.2, Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.6, AndroidOwner:draw 0.9, Compose:applyChanges 0.8
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r1-1: worst 6.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 19 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.0, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.8, Constructing StaticLayout 0.6
M type@x-nr@r1-2: worst 10.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 52 (4 with >= 3 ms); entry frame 10.9 + next 0.4 (from the entry: 10.9, 0.4, 0.9, 0.8); frames 53 ms, main thread 55 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=54 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 3.7, Compose:recompose 1.9, TextStringSimpleNode::measure 1.4, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.1, AndroidOwner:draw 0.7
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r1-2: worst 7.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 34 ms, main thread 28 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.1, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.7
M type@x-nr@r1-3: worst 9.9 ms CPU (rows composed in it 2); frames >16 0, >25 0, >30 0 of 60 (13 with >= 3 ms); entry frame 9.9 + next 9.8 (from the entry: 9.9, 9.8, 0.6, 0.6); frames 120 ms, main thread 89 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=62 row=21 fresh=21 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.7, Compose:recompose 1.8, TextStringSimpleNode::measure 1.0, Compose:applyChanges 0.6
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r1-3: worst 9.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (2 with >= 3 ms); entry frame 9.6 + next 9.5 (from the entry: 9.6, 9.5, 1.0, 0.9); frames 38 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.2, Constructing StaticLayout 0.8
M typef@x-nr@r1: worst 13.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 85 (5 with >= 3 ms); entry frame 13.9 + next 13.8 (from the entry: 13.9, 13.8, 2.0, 2.0); frames 97 ms, main thread 79 ms; marks scr=9 bar=9 sin=9 chip=35 item=56 row=7 fresh=7 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.5, Constructing StaticLayout 3.7, Compose:recompose 1.9, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8
  after fast type (x-nr):  results
M clearf@x-nr@r1: worst 5.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.2, TextStringSimpleNode::measure 0.8, Constructing StaticLayout 0.7, AndroidOwner:draw 0.6
M type@x-sx@r1-1: worst 9.5 ms CPU (rows composed in it 6); frames >16 0, >25 0, >30 0 of 64 (14 with >= 3 ms); entry frame 9.0 + next 0.2 (from the entry: 9.0, 0.2, 0.4, 0.4); frames 132 ms, main thread 104 ms; marks scr=11 bar=11 sin=11 chip=30 sug=7 item=73 row=73 fresh=29 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.3, TextStringSimpleNode::measure 1.6, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.1, AndroidOwner:draw 1.1, Constructing StaticLayout 0.9
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r1-1: worst 10.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 10.4 + next 0.4 (from the entry: 10.4, 0.4, 0.3, 0.3); frames 19 ms, main thread 26 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 5.3, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 0.9, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.6
M type@x-sx@r1-2: worst 11.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 55 (9 with >= 3 ms); entry frame 11.5 + next 11.4 (from the entry: 11.5, 11.4, 3.6, 3.4); frames 85 ms, main thread 72 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.5, AndroidOwner:draw 1.4, Constructing StaticLayout 1.0
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r1-2: worst 7.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 22 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.8, Constructing StaticLayout 0.8
M type@x-sx@r1-3: worst 16.7 ms CPU (rows composed in it 13); frames >16 1, >25 0, >30 0 of 55 (8 with >= 3 ms); entry frame 14.9 + next 0.2 (from the entry: 14.9, 0.2, 0.2, 0.3); frames 84 ms, main thread 89 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.9, Compose:applyChanges 4.2, Compose:recompose 2.3, ViewRootImpl#setFrameRateCategory high, reason requested, - 1.5, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.0
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r1-3: worst 12.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 12.1 + next 0.3 (from the entry: 12.1, 0.3, 0.3, 0.3); frames 21 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 4.4, Compose:recompose 3.9, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M typef@x-sx@r1: worst 3.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 83 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 68 ms, main thread 68 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Recomposer:animation 3.1
  after fast type (x-sx):  results
M clearf@x-sx@r1: worst 5.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 15 ms, main thread 23 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6, Constructing StaticLayout 0.6
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r2-1: worst 15.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 67 (10 with >= 3 ms); entry frame 15.0 + next 0.3 (from the entry: 15.0, 0.3, 0.2, 0.4); frames 119 ms, main thread 102 ms; marks scr=9 bar=9 sin=9 chip=30 sug=4 item=62 row=62 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.8, Compose:applyChanges 4.0, Compose:recompose 2.3, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r2-1: worst 7.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 16 ms, main thread 22 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.0, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M type@x-sx@r2-2: worst 19.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 54 (6 with >= 3 ms); entry frame 14.0 + next 0.3 (from the entry: 14.0, 0.3, 0.3, 0.2); frames 78 ms, main thread 82 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.6, AndroidOwner:measureAndLayout 4.0, AndroidOwner:draw 3.7, Compose:recompose 2.3, Compose:onRemembered 2.2, Compose:applyChanges 1.3
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r2-2: worst 11.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 11.8 + next 11.7 (from the entry: 11.8, 11.7, 0.5, 0.4); frames 34 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.5, AndroidOwner:draw 1.0, Constructing StaticLayout 0.9
M type@x-sx@r2-3: worst 12.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 56 (10 with >= 3 ms); entry frame 12.4 + next 0.3 (from the entry: 12.4, 0.3, 0.2, 0.2); frames 110 ms, main thread 89 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=82 row=82 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.3, Compose:recompose 2.1, TextStringSimpleNode::measure 1.6, AndroidOwner:measureAndLayout 1.5, AndroidOwner:draw 1.1, Constructing StaticLayout 1.0
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r2-3: worst 12.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 12.4 + next 0.4 (from the entry: 12.4, 0.4, 0.4, 0.5); frames 21 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 5.1, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.3, AndroidOwner:draw 1.2, TextStringSimpleNode::measure 1.1, Constructing StaticLayout 0.9
M typef@x-sx@r2: worst 3.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 85 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 67 ms, main thread 76 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.2, AndroidOwner:measureAndLayout 0.6
  after fast type (x-sx):  results
M clearf@x-sx@r2: worst 5.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 16 ms, main thread 23 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.4, AndroidOwner:measureAndLayout 1.2, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
M type@x-nr@r2-1: worst 10.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 73 (13 with >= 3 ms); entry frame 10.4 + next 0.3 (from the entry: 10.4, 0.3, 0.3, 0.2); frames 121 ms, main thread 101 ms; marks scr=10 bar=10 sin=10 chip=30 sug=6 item=67 row=25 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.3, Constructing StaticLayout 1.9, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.5, Compose:applyChanges 1.2, AndroidOwner:draw 1.0
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r2-1: worst 11.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 11.2 + next 0.3 (from the entry: 11.2, 0.3, 0.3, 0.5); frames 20 ms, main thread 28 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 3.1, AndroidOwner:measureAndLayout 2.4, Compose:recompose 2.0, Compose:applyChanges 1.3, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
M type@x-nr@r2-2: worst 14.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 53 (7 with >= 3 ms); entry frame 14.6 + next 0.8 (from the entry: 14.6, 0.8, 1.4, 1.3); frames 82 ms, main thread 83 ms; marks scr=9 bar=9 sin=9 chip=25 sug=5 item=61 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.2, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.2, AndroidOwner:draw 1.0, Constructing StaticLayout 0.8
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r2-2: worst 9.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 9.3 + next 9.3 (from the entry: 9.3, 9.3, 1.4, 1.2); frames 36 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
M type@x-nr@r2-3: worst 10.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 58 (13 with >= 3 ms); entry frame 10.2 + next 0.4 (from the entry: 10.2, 0.4, 0.5, 0.3); frames 102 ms, main thread 86 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=83 row=20 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.9, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.3, AndroidOwner:draw 1.1, Constructing StaticLayout 1.1
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r2-3: worst 9.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 9.4 + next 9.3 (from the entry: 9.4, 9.3, 1.3, 1.2); frames 40 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.5, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 1.1, Constructing StaticLayout 0.7
M typef@x-nr@r2: worst 10.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 75 (5 with >= 3 ms); entry frame 10.7 + next 10.6 (from the entry: 10.7, 10.6, 2.1, 2.1); frames 100 ms, main thread 80 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=7 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.0, Constructing StaticLayout 0.8
  after fast type (x-nr):  results
M clearf@x-nr@r2: worst 13.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 13.0 + next 0.2 (from the entry: 13.0, 0.2, 0.5, 0.4); frames 30 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Constructing StaticLayout 4.0, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.5, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, Compose:applyChanges 0.7
M type@x-fo@r2-1: worst 21.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 53 (22 with >= 3 ms); entry frame 21.1 + next 20.8 (from the entry: 21.1, 20.8, 3.3, 3.2); frames 171 ms, main thread 125 ms; marks scr=11 bar=11 sin=11 chip=30 sug=8 item=75 row=75 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.8, TextStringSimpleNode::measure 4.3, Compose:applyChanges 3.6, Compose:recompose 2.9, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r2-1: worst 13.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 13.1 + next 0.6 (from the entry: 13.1, 0.6, 0.4, 0.4); frames 25 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 4.7, Compose:recompose 2.3, Constructing StaticLayout 1.4, TextStringSimpleNode::measure 1.3, Compose:applyChanges 1.3, AndroidOwner:draw 1.0
M type@x-fo@r2-2: worst 17.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 44 (7 with >= 3 ms); entry frame 17.6 + next 17.5 (from the entry: 17.6, 17.5, 0.9, 0.9); frames 83 ms, main thread 71 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=46 row=46 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.2, AndroidOwner:measureAndLayout 4.1, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.8, Constructing StaticLayout 1.1, AndroidOwner:draw 1.0
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r2-2: worst 7.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 36 ms, main thread 30 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8, Constructing StaticLayout 0.8
M type@x-fo@r2-3: worst 18.5 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 52 (13 with >= 3 ms); entry frame 18.5 + next 0.4 (from the entry: 18.5, 0.4, 0.3, 0.4); frames 146 ms, main thread 112 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=83 row=83 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 5.5, AndroidOwner:measureAndLayout 4.8, Constructing StaticLayout 2.9, Compose:recompose 2.1, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.1
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r2-3: worst 13.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 13.9 + next 13.8 (from the entry: 13.9, 13.8, 1.7, 1.5); frames 49 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 4.2, Compose:recompose 2.7, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.4, Constructing StaticLayout 0.9
M typef@x-fo@r2: worst 6.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 82 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 75 ms, main thread 82 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.6, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppCli 2.0, AndroidOwner:measureAndLayout 0.5
  after fast type (x-fo):  results
M clearf@x-fo@r2: worst 5.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 16 ms, main thread 24 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.4, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6, Compose:applyChanges 0.6, Constructing StaticLayout 0.6
M type@x-old@r2-1: worst 14.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 58 (11 with >= 3 ms); entry frame 14.3 + next 0.2 (from the entry: 14.3, 0.2, 0.4, 0.4); frames 132 ms, main thread 105 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=53 row=29 fresh=29 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.4, Compose:applyChanges 4.1, Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.4, AndroidOwner:draw 0.9, Constructing StaticLayout 0.8
  after type 'приказ' (x-old): 250 results
M clear@x-old@r2-1: worst 15.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 15.6 + next 0.3 (from the entry: 15.6, 0.3, 0.3, 0.4); frames 26 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 4.7, Constructing StaticLayout 3.8, AndroidOwner:draw 2.1, Compose:recompose 1.9, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.2
M type@x-old@r2-2: worst 15.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 45 (4 with >= 3 ms); entry frame 9.6 + next 0.3 (from the entry: 9.6, 0.3, 0.5, 0.5); frames 65 ms, main thread 73 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=55 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:onPositionedCallbacks 4.1, Compose:recompose 3.0, TextStringSimpleNode::measure 2.1, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.3, AndroidOwner:draw 1.1
  after type 'любов' (x-old): 196 results
M clear@x-old@r2-2: worst 9.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 9.1 + next 9.0 (from the entry: 9.1, 9.0, 1.5, 1.3); frames 41 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.0, Constructing StaticLayout 0.9
M type@x-old@r2-3: worst 18.2 ms CPU (rows composed in it 4); frames >16 2, >25 0, >30 0 of 51 (10 with >= 3 ms); entry frame 12.8 + next 0.2 (from the entry: 12.8, 0.2, 0.3, 0.3); frames 132 ms, main thread 97 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=69 row=20 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 4.6, Compose:applyChanges 3.7, Compose:onForgotten 3.2, Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.3
  after type 'мария' (x-old): 44 results
M clear@x-old@r2-3: worst 12.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 12.4 + next 12.3 (from the entry: 12.4, 12.3, 1.0, 1.0); frames 42 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 4.3, Compose:recompose 3.3, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
M typef@x-old@r2: worst 4.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 82 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 66 ms, main thread 66 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.5, Compose:recompose 1.1
  after fast type (x-old):  results
M clearf@x-old@r2: worst 4.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 21 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6
M type@x@r2-1: worst 16.9 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 66 (14 with >= 3 ms); entry frame 16.5 + next 0.2 (from the entry: 16.5, 0.2, 0.2, 0.4); frames 164 ms, main thread 119 ms; marks scr=11 bar=11 sin=11 chip=30 sug=8 item=74 row=74 fresh=29 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.6, TextStringSimpleNode::measure 3.9, AndroidOwner:draw 3.7, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.0, Constructing StaticLayout 0.5
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 10.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 10.4 + next 0.2 (from the entry: 10.4, 0.2, 0.5, 0.3); frames 18 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.4, Compose:recompose 1.7, AndroidOwner:draw 1.0, Compose:applyChanges 1.0, Constructing StaticLayout 0.7
M type@x@r2-2: worst 13.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 57 (6 with >= 3 ms); entry frame 13.4 + next 0.2 (from the entry: 13.4, 0.2, 0.4, 1.0); frames 67 ms, main thread 67 ms; marks scr=9 bar=9 sin=9 chip=25 sug=5 item=61 row=61 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.2, TextStringSimpleNode::measure 4.2, Compose:recompose 1.7, Compose:applyChanges 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.6
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 9.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (2 with >= 3 ms); entry frame 9.0 + next 8.9 (from the entry: 9.0, 8.9, 0.9, 0.8); frames 39 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.0, Constructing StaticLayout 0.7
M type@x@r2-3: worst 15.5 ms CPU (rows composed in it 13); frames >16 0, >25 0, >30 0 of 62 (9 with >= 3 ms); entry frame 15.5 + next 0.4 (from the entry: 15.5, 0.4, 1.0, 0.9); frames 89 ms, main thread 78 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.8, Compose:applyChanges 3.2, Compose:recompose 2.6, TextStringSimpleNode::measure 1.5, Constructing StaticLayout 0.8, AndroidOwner:draw 0.6
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 15.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 29 (3 with >= 3 ms); entry frame 15.1 + next 15.0 (from the entry: 15.1, 15.0, 1.3, 1.1); frames 49 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 5.3, Compose:recompose 2.6, TextStringSimpleNode::measure 1.9, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.4, Constructing StaticLayout 1.0
M typef@x@r2: worst 10.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 80 (6 with >= 3 ms); entry frame 10.0 + next 9.9 (from the entry: 10.0, 9.9, 2.6, 2.5); frames 109 ms, main thread 81 ms; marks scr=9 bar=9 sin=9 chip=35 sug=5 item=56 row=56 fresh=7 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.1, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.9
  after fast type (x):  results
M clearf@x@r2: worst 4.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 19 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.2, AndroidOwner:measureAndLayout 0.9, AndroidOwner:draw 0.7, TextStringSimpleNode::measure 0.6, Constructing StaticLayout 0.6
M type@base@r2-1: worst 25.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 52 (7 with >= 3 ms); entry frame 25.0 + next 24.9 (from the entry: 25.0, 24.9, 0.7, 0.6); frames 134 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 9.3, AndroidOwner:draw 4.3, Compose:applyChanges 3.4, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 1.8
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 9.6 + next 0.3 (from the entry: 9.6, 0.3, 0.2, 0.4); frames 18 ms, main thread 23 ms; marks 
  worst frame self: Compose:recompose 2.0, TextStringSimpleNode::measure 1.8, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.6, AndroidOwner:draw 1.0, Constructing StaticLayout 0.8
M type@base@r2-2: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 42 (3 with >= 3 ms); entry frame 12.8 + next 0.2 (from the entry: 12.8, 0.2, 0.4, 0.4); frames 71 ms, main thread 61 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.2, Compose:unobserve 2.1, Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.1, AndroidOwner:draw 0.9
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 11.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 11.3 + next 11.2 (from the entry: 11.3, 11.2, 1.4, 1.2); frames 44 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.2, Constructing StaticLayout 1.0
M type@base@r2-3: worst 19.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 51 (13 with >= 3 ms); entry frame 19.3 + next 3.8 (from the entry: 19.3, 3.8, 0.9, 0.9); frames 108 ms, main thread 93 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 9.0, TextStringSimpleNode::measure 4.4, Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.1, Constructing StaticLayout 0.8
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 9.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 9.4 + next 9.3 (from the entry: 9.4, 9.3, 1.1, 1.0); frames 39 ms, main thread 32 ms; marks 
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Marking thread roots 0.8
M typef@base@r2: worst 7.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 76 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 75 ms, main thread 79 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.3, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
  after fast type (base):  results
M clearf@base@r2: worst 5.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 20 ms; marks 
  worst frame self: Compose:recompose 1.2, AndroidOwner:measureAndLayout 1.1, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6, Constructing StaticLayout 0.6
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 17.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 55 (7 with >= 3 ms); entry frame 17.6 + next 0.2 (from the entry: 17.6, 0.2, 0.2, 0.2); frames 100 ms, main thread 95 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.4, AndroidOwner:measureAndLayout 3.8, Constructing StaticLayout 2.8, AndroidOwner:draw 2.1, TextStringSimpleNode::measure 1.5, Compose:applyChanges 1.3
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 9.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 9.4 + next 0.3 (from the entry: 9.4, 0.3, 0.2, 0.4); frames 19 ms, main thread 24 ms; marks 
  worst frame self: Compose:recompose 3.6, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M type@base@r3-2: worst 10.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 47 (5 with >= 3 ms); entry frame 9.0 + next 0.3 (from the entry: 9.0, 0.3, 0.2, 0.2); frames 75 ms, main thread 63 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.3, AndroidOwner:draw 1.3, Constructing StaticLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 7.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 34 ms, main thread 27 ms; marks 
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.1, AndroidOwner:draw 1.0, TextStringSimpleNode::measure 0.8, Constructing StaticLayout 0.6
M type@base@r3-3: worst 11.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 51 (11 with >= 3 ms); entry frame 8.1 + next 0.2 (from the entry: 8.1, 0.2, 1.0, 0.8); frames 116 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.6, Compose:recompose 2.0, TextStringSimpleNode::measure 1.0, Compose:applyChanges 0.7, AndroidOwner:draw 0.6
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 9.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 9.3 + next 9.2 (from the entry: 9.3, 9.2, 1.3, 1.2); frames 38 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.8, AndroidOwner:draw 1.3, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.1, Constructing StaticLayout 0.7
M typef@base@r3: worst 2.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 81 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 58 ms, main thread 62 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.2
  after fast type (base):  results
M clearf@base@r3: worst 6.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 23 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 1.6, Compose:recompose 1.5, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.7, Constructing StaticLayout 0.7
M type@x@r3-1: worst 11.2 ms CPU (rows composed in it 6); frames >16 0, >25 0, >30 0 of 68 (10 with >= 3 ms); entry frame 8.3 + next 0.2 (from the entry: 8.3, 0.2, 0.1, 0.3); frames 118 ms, main thread 98 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=61 row=61 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.2, Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.6
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 10.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 10.1 + next 0.5 (from the entry: 10.1, 0.5, 0.4, 0.5); frames 20 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.4, Constructing StaticLayout 1.2, AndroidOwner:draw 1.1
M type@x@r3-2: worst 15.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 54 (6 with >= 3 ms); entry frame 15.7 + next 0.8 (from the entry: 15.7, 0.8, 0.9, 0.8); frames 71 ms, main thread 85 ms; marks scr=9 bar=9 sin=9 chip=25 sug=5 item=60 row=60 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.8, Compose:applyChanges 4.2, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.4, AndroidOwner:draw 1.0
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 9.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 9.4 + next 9.3 (from the entry: 9.4, 9.3, 1.1, 1.0); frames 37 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.2, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 1.0, Constructing StaticLayout 0.9
M type@x@r3-3: worst 9.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 58 (8 with >= 3 ms); entry frame 9.9 + next 0.2 (from the entry: 9.9, 0.2, 0.3, 0.3); frames 82 ms, main thread 74 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.6, Compose:applyChanges 2.3, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 0.9, Constructing StaticLayout 0.8
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 9.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 9.9 + next 9.8 (from the entry: 9.9, 9.8, 1.1, 1.0); frames 37 ms, main thread 30 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Constructing StaticLayout 2.0, Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.9
M typef@x@r3: worst 4.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 84 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 63 ms, main thread 65 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.0
  after fast type (x):  results
M clearf@x@r3: worst 4.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 13 ms, main thread 18 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.1, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6, Constructing StaticLayout 0.5
M type@x-old@r3-1: worst 15.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 57 (12 with >= 3 ms); entry frame 11.8 + next 0.3 (from the entry: 11.8, 0.3, 0.3, 0.3); frames 131 ms, main thread 100 ms; marks scr=10 bar=10 sin=10 chip=30 sug=7 item=68 row=29 fresh=29 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.3, Compose:recompose 4.0, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.7, Constructing StaticLayout 1.0, AndroidOwner:draw 1.0
  after type 'приказ' (x-old): 250 results
M clear@x-old@r3-1: worst 9.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 9.2 + next 9.1 (from the entry: 9.2, 9.1, 0.5, 0.4); frames 28 ms, main thread 23 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
M type@x-old@r3-2: worst 17.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 46 (5 with >= 3 ms); entry frame 17.1 + next 0.2 (from the entry: 17.1, 0.2, 0.4, 0.3); frames 78 ms, main thread 68 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=46 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.7, AndroidOwner:draw 4.2, TextStringSimpleNode::measure 3.3, Compose:recompose 2.0, Compose:applyChanges 1.3, Constructing StaticLayout 0.8
  after type 'любов' (x-old): 196 results
M clear@x-old@r3-2: worst 10.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (5 with >= 3 ms); entry frame 9.6 + next 9.5 (from the entry: 9.6, 9.5, 1.1, 1.1); frames 52 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.1, Constructing StaticLayout 1.0
M type@x-old@r3-3: worst 20.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 53 (6 with >= 3 ms); entry frame 20.8 + next 0.2 (from the entry: 20.8, 0.2, 0.3, 0.4); frames 80 ms, main thread 84 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=55 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 7.5, Constructing StaticLayout 7.0, Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.1
  after type 'мария' (x-old): 44 results
M clear@x-old@r3-3: worst 7.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 32 ms, main thread 26 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M typef@x-old@r3: worst 5.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 82 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 65 ms, main thread 70 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 2.5, Compose:recompose 1.1, AndroidOwner:measureAndLayout 0.5
  after fast type (x-old):  results
M clearf@x-old@r3: worst 4.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 15 ms, main thread 24 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6, Constructing StaticLayout 0.5
M type@x-fo@r3-1: worst 12.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 54 (12 with >= 3 ms); entry frame 12.6 + next 0.2 (from the entry: 12.6, 0.2, 0.4, 0.3); frames 132 ms, main thread 100 ms; marks scr=9 bar=9 sin=9 chip=30 sug=6 item=59 row=59 fresh=29 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 3.3, Compose:recompose 1.8, Compose:applyChanges 1.0, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r3-1: worst 9.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 9.6 + next 0.3 (from the entry: 9.6, 0.3, 0.3, 0.4); frames 25 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 2.3, AndroidOwner:measureAndLayout 2.2, Compose:recompose 1.8, Compose:applyChanges 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.8
M type@x-fo@r3-2: worst 22.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 44 (4 with >= 3 ms); entry frame 12.4 + next 0.2 (from the entry: 12.4, 0.2, 0.2, 0.3); frames 73 ms, main thread 74 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=52 row=52 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 11.6, TextStringSimpleNode::measure 4.5, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r3-2: worst 16.4 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 16.4 + next 16.2 (from the entry: 16.4, 16.2, 1.3, 1.2); frames 53 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 4.8, TextStringSimpleNode::measure 3.3, Compose:applyChanges 3.0, Compose:recompose 2.1, AndroidOwner:draw 1.1, Constructing StaticLayout 0.9
M type@x-fo@r3-3: worst 13.1 ms CPU (rows composed in it 8); frames >16 0, >25 0, >30 0 of 49 (9 with >= 3 ms); entry frame 9.0 + next 0.3 (from the entry: 9.0, 0.3, 0.6, 0.5); frames 103 ms, main thread 79 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.2, AndroidOwner:draw 3.8, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 0.8, Compose:applyChanges 0.7
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r3-3: worst 10.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 10.2 + next 10.1 (from the entry: 10.2, 10.1, 1.1, 1.0); frames 40 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.0, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.1, Constructing StaticLayout 1.0
M typef@x-fo@r3: worst 4.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 84 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 66 ms, main thread 66 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.5
  after fast type (x-fo):  results
M clearf@x-fo@r3: worst 5.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 19 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6, Constructing StaticLayout 0.5
M type@x-nr@r3-1: worst 12.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 69 (5 with >= 3 ms); entry frame 12.9 + next 0.6 (from the entry: 12.9, 0.6, 1.4, 1.2); frames 79 ms, main thread 86 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=61 row=21 fresh=21 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.0, TextStringSimpleNode::measure 2.5, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.5, Constructing StaticLayout 1.4, AndroidOwner:draw 1.3
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r3-1: worst 14.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 14.3 + next 0.2 (from the entry: 14.3, 0.2, 0.4, 0.4); frames 21 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: AndroidOwner:draw 3.9, Constructing StaticLayout 3.7, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0
M type@x-nr@r3-2: worst 13.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 55 (2 with >= 3 ms); entry frame 13.7 + next 0.3 (from the entry: 13.7, 0.3, 0.3, 0.3); frames 58 ms, main thread 64 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=54 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.3, Compose:recompose 3.6, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r3-2: worst 8.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (2 with >= 3 ms); entry frame 8.5 + next 8.4 (from the entry: 8.5, 8.4, 1.1, 1.1); frames 34 ms, main thread 28 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.5, TextStringSimpleNode::measure 1.3, Compose:applyChanges 1.2, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
M type@x-nr@r3-3: worst 9.7 ms CPU (rows composed in it 6); frames >16 0, >25 0, >30 0 of 57 (13 with >= 3 ms); entry frame 9.7 + next 9.6 (from the entry: 9.7, 9.6, 3.7, 3.6); frames 107 ms, main thread 80 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=76 row=21 fresh=21 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.9, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.0, Compose:applyChanges 1.0, Constructing StaticLayout 0.8
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r3-3: worst 7.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 35 ms, main thread 28 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, AndroidOwner:draw 1.2, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.7
M typef@x-nr@r3: worst 5.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 90 (6 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 79 ms, main thread 82 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.2
  after fast type (x-nr):  results
M clearf@x-nr@r3: worst 5.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 13 ms, main thread 18 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.7, Constructing StaticLayout 0.5
M type@x-sx@r3-1: worst 15.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 67 (9 with >= 3 ms); entry frame 15.4 + next 0.2 (from the entry: 15.4, 0.2, 0.4, 0.4); frames 110 ms, main thread 107 ms; marks scr=11 bar=11 sin=11 chip=30 sug=5 item=75 row=75 fresh=25 [no input slice: from the trace start]
  worst frame self: TextLayout:initLayout 3.2, Constructing StaticLayout 3.2, AndroidOwner:draw 2.6, Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 1.2
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r3-1: worst 6.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 20 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.8, Constructing StaticLayout 0.6
M type@x-sx@r3-2: worst 17.9 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 55 (6 with >= 3 ms); entry frame 17.9 + next 17.8 (from the entry: 17.9, 17.8, 0.5, 0.4); frames 89 ms, main thread 73 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.3, Compose:applyChanges 4.6, Compose:recompose 2.1, AndroidOwner:draw 1.6, TextStringSimpleNode::measure 1.4, Constructing StaticLayout 0.8
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r3-2: worst 7.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 24 ms, main thread 23 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.0, AndroidOwner:draw 1.0, TextStringSimpleNode::measure 0.8, Constructing StaticLayout 0.6
M type@x-sx@r3-3: worst 10.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 66 (15 with >= 3 ms); entry frame 10.1 + next 0.3 (from the entry: 10.1, 0.3, 0.3, 0.3); frames 111 ms, main thread 92 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.6, AndroidOwner:draw 1.9, Compose:recompose 1.7, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.2, Constructing StaticLayout 0.7
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r3-3: worst 8.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (1 with >= 3 ms); entry frame 8.9 + next 0.4 (from the entry: 8.9, 0.4, 0.3, 0.4); frames 18 ms, main thread 23 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.0, Compose:recompose 2.0, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.0, Constructing StaticLayout 0.8
M typef@x-sx@r3: worst 5.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 85 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 68 ms, main thread 76 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.2, Compose:recompose 1.0
  after fast type (x-sx):  results
M clearf@x-sx@r3: worst 5.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 19 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.1, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r4-1: worst 7.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 67 (6 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 78 ms, main thread 79 ms; marks scr=10 bar=10 sin=10 chip=30 sug=4 item=69 row=69 fresh=21 [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.7, TextStringSimpleNode::measure 1.2, AndroidOwner:measureAndLayout 1.1, AndroidOwner:draw 0.8, Compose:applyChanges 0.8, Constructing StaticLayout 0.7
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r4-1: worst 6.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 15 ms, main thread 22 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.1, Constructing StaticLayout 1.0, TextStringSimpleNode::measure 1.0, Compose:applyChanges 0.9, AndroidOwner:draw 0.7
M type@x-sx@r4-2: worst 10.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 56 (2 with >= 3 ms); entry frame 9.9 + next 0.2 (from the entry: 9.9, 0.2, 0.3, 0.3); frames 57 ms, main thread 66 ms; marks scr=9 bar=9 sin=9 chip=25 sug=5 item=60 row=60 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9, TextStringSimpleNode::measure 1.4, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.1, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r4-2: worst 10.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 10.8 + next 0.3 (from the entry: 10.8, 0.3, 0.3, 0.4); frames 20 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.7, AndroidOwner:measureAndLayout 1.7, TextStringSimpleNode::measure 1.3, Compose:applyChanges 1.3, AndroidOwner:draw 1.0, Constructing StaticLayout 0.8
M type@x-sx@r4-3: worst 15.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 62 (12 with >= 3 ms); entry frame 15.9 + next 0.3 (from the entry: 15.9, 0.3, 0.2, 0.3); frames 121 ms, main thread 93 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=82 row=82 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.8, Compose:recompose 3.5, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.1, AndroidOwner:draw 1.0, Constructing StaticLayout 0.8
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r4-3: worst 7.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 16 ms, main thread 22 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.0, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8, Constructing StaticLayout 0.8
M typef@x-sx@r4: worst 4.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 84 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 69 ms, main thread 68 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 2.4, Compose:recompose 0.7
  after fast type (x-sx):  results
M clearf@x-sx@r4: worst 5.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 22 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.4, AndroidOwner:measureAndLayout 0.9, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6, Constructing StaticLayout 0.5
M type@x-nr@r4-1: worst 19.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 64 (3 with >= 3 ms); entry frame 19.1 + next 0.1 (from the entry: 19.1, 0.1, 0.2, 0.5); frames 85 ms, main thread 87 ms; marks scr=10 bar=10 sin=10 chip=30 sug=5 item=69 row=21 fresh=21 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.2, AndroidOwner:measureAndLayout 4.5, TextStringSimpleNode::measure 3.5, Choreographer#doFrame 245878 2.1, Compose:applyChanges 1.1, AndroidOwner:draw 1.0
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r4-1: worst 13.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 13.6 + next 0.4 (from the entry: 13.6, 0.4, 0.3, 0.4); frames 22 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: Constructing StaticLayout 3.8, TextStringSimpleNode::measure 3.3, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.3, AndroidOwner:draw 1.0
M type@x-nr@r4-2: worst 10.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 53 (5 with >= 3 ms); entry frame 10.6 + next 0.9 (from the entry: 10.6, 0.9, 0.8, 1.3); frames 55 ms, main thread 66 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=54 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.4, AndroidOwner:draw 1.3, Constructing StaticLayout 1.0
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r4-2: worst 9.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 9.7 + next 9.6 (from the entry: 9.7, 9.6, 1.0, 0.9); frames 40 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.2, Constructing StaticLayout 1.0, AndroidOwner:draw 0.9
M type@x-nr@r4-3: worst 12.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 60 (8 with >= 3 ms); entry frame 12.0 + next 0.2 (from the entry: 12.0, 0.2, 0.3, 0.3); frames 86 ms, main thread 83 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=59 row=19 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.9, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.0, Compose:applyChanges 1.0, Constructing StaticLayout 0.7
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r4-3: worst 10.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (3 with >= 3 ms); entry frame 10.7 + next 10.6 (from the entry: 10.7, 10.6, 2.9, 2.8); frames 44 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.1, Compose:recompose 1.7, Constructing StaticLayout 1.5, Compose:onForgotten 1.3, Compose:applyChanges 1.3, AndroidOwner:draw 1.0
M typef@x-nr@r4: worst 3.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 86 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 69 ms, main thread 67 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 [no input slice: from the trace start]
  worst frame self: Recomposer:animation 2.7
  after fast type (x-nr):  results
M clearf@x-nr@r4: worst 5.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 21 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.2, AndroidOwner:measureAndLayout 1.1, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6, Compose:applyChanges 0.5
M type@x-fo@r4-1: worst 13.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 59 (8 with >= 3 ms); entry frame 9.5 + next 0.3 (from the entry: 9.5, 0.3, 0.2, 0.2); frames 92 ms, main thread 86 ms; marks scr=9 bar=9 sin=9 chip=30 sug=4 item=63 row=63 fresh=20 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.8, Compose:recompose 2.5, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.3, AndroidOwner:draw 1.0, Constructing StaticLayout 0.9
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r4-1: worst 12.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 12.9 + next 0.3 (from the entry: 12.9, 0.3, 0.3, 0.4); frames 22 ms, main thread 26 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 4.1, Compose:applyChanges 3.4, Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.3, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M type@x-fo@r4-2: worst 18.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 48 (2 with >= 3 ms); entry frame 18.1 + next 0.2 (from the entry: 18.1, 0.2, 0.4, 0.4); frames 65 ms, main thread 67 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.7, Compose:applyChanges 4.5, Compose:recompose 4.2, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.2, Constructing StaticLayout 0.9
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r4-2: worst 8.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 39 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.2, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.7
M type@x-fo@r4-3: worst 15.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 54 (5 with >= 3 ms); entry frame 15.0 + next 0.2 (from the entry: 15.0, 0.2, 0.3, 0.2); frames 70 ms, main thread 73 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 5.2, AndroidOwner:draw 4.0, Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 1.2, Constructing StaticLayout 0.8
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r4-3: worst 18.0 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 18.0 + next 17.7 (from the entry: 18.0, 17.7, 1.1, 1.0); frames 55 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.8, AndroidOwner:draw 2.0, TextStringSimpleNode::measure 2.0, Constructing StaticLayout 1.7
M typef@x-fo@r4: worst 2.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 88 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 64 ms, main thread 67 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 0.8
  after fast type (x-fo):  results
M clearf@x-fo@r4: worst 5.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 13 ms, main thread 18 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.2, AndroidOwner:measureAndLayout 0.9, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.7, Constructing StaticLayout 0.5
M type@x-old@r4-1: worst 18.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 56 (6 with >= 3 ms); entry frame 18.6 + next 0.6 (from the entry: 18.6, 0.6, 1.5, 1.4); frames 84 ms, main thread 77 ms; marks scr=9 bar=9 sin=9 chip=30 sug=4 item=63 row=20 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.5, TextStringSimpleNode::measure 5.7, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.1, AndroidOwner:draw 0.9, Constructing StaticLayout 0.8
  after type 'приказ' (x-old): 250 results
M clear@x-old@r4-1: worst 12.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 12.6 + next 0.3 (from the entry: 12.6, 0.3, 0.2, 0.4); frames 21 ms, main thread 26 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.2, Compose:applyChanges 2.1, Compose:recompose 1.5, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.8, Constructing StaticLayout 0.6
M type@x-old@r4-2: worst 13.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 50 (2 with >= 3 ms); entry frame 11.7 + next 0.2 (from the entry: 11.7, 0.2, 0.2, 0.4); frames 57 ms, main thread 63 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=55 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.6, Compose:recompose 4.0, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.2, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
  after type 'любов' (x-old): 196 results
M clear@x-old@r4-2: worst 9.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 9.3 + next 9.2 (from the entry: 9.3, 9.2, 1.0, 0.9); frames 36 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.0, Constructing StaticLayout 0.8
M type@x-old@r4-3: worst 11.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 55 (9 with >= 3 ms); entry frame 11.5 + next 2.3 (from the entry: 11.5, 2.3, 2.2, 0.5); frames 95 ms, main thread 76 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=69 row=20 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.5, AndroidOwner:draw 1.4, Constructing StaticLayout 1.1
  after type 'мария' (x-old): 44 results
M clear@x-old@r4-3: worst 7.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 32 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.8, Constructing StaticLayout 0.6
M typef@x-old@r4: worst 5.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 91 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 64 ms, main thread 66 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.4, Compose:recompose 0.8
  after fast type (x-old):  results
M clearf@x-old@r4: worst 4.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 13 ms, main thread 18 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.1, AndroidOwner:measureAndLayout 0.9, TextStringSimpleNode::measure 0.6, AndroidOwner:draw 0.6
M type@x@r4-1: worst 14.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 69 (13 with >= 3 ms); entry frame 14.0 + next 0.2 (from the entry: 14.0, 0.2, 0.3, 0.3); frames 136 ms, main thread 99 ms; marks scr=11 bar=11 sin=11 chip=30 sug=8 item=74 row=74 fresh=29 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.2, AndroidOwner:draw 3.8, Compose:recompose 1.7, TextStringSimpleNode::measure 1.1, Compose:applyChanges 0.9, Constructing StaticLayout 0.7
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 11.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 11.7 + next 0.4 (from the entry: 11.7, 0.4, 0.3, 0.4); frames 18 ms, main thread 24 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:draw 4.1, Compose:recompose 1.5, Constructing StaticLayout 1.3, AndroidOwner:measureAndLayout 1.2, Compose:onForgotten 1.1, Compose:applyChanges 1.0
M type@x@r4-2: worst 9.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 55 (6 with >= 3 ms); entry frame 9.2 + next 9.2 (from the entry: 9.2, 9.2, 2.4, 2.4); frames 76 ms, main thread 62 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=59 row=59 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.5, Compose:applyChanges 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.7
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 6.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 27 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 30 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.4, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 0.9, AndroidOwner:draw 0.8, TextStringSimpleNode::measure 0.7, Constructing StaticLayout 0.6
M type@x@r4-3: worst 11.6 ms CPU (rows composed in it 6); frames >16 0, >25 0, >30 0 of 59 (10 with >= 3 ms); entry frame 8.2 + next 0.4 (from the entry: 8.2, 0.4, 0.3, 0.4); frames 104 ms, main thread 78 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=76 row=76 fresh=21 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.5, Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.3, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.6
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 13.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 28 (3 with >= 3 ms); entry frame 13.8 + next 13.6 (from the entry: 13.8, 13.6, 1.3, 1.2); frames 51 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.3, Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.9, AndroidOwner:draw 1.1, Constructing StaticLayout 0.9
M typef@x@r4: worst 5.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 90 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 70 ms, main thread 68 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 2.1, Compose:recompose 0.8, Compose:applyChanges 0.5, AndroidOwner:draw 0.5
  after fast type (x):  results
M clearf@x@r4: worst 5.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 19 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 0.9, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.6, Constructing StaticLayout 0.6
M type@base@r4-1: worst 12.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 58 (8 with >= 3 ms); entry frame 12.0 + next 11.9 (from the entry: 12.0, 11.9, 0.8, 0.7); frames 110 ms, main thread 84 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.7, TextStringSimpleNode::measure 2.1, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.5, AndroidOwner:draw 1.3, Constructing StaticLayout 1.2
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 20 ms, main thread 28 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
M type@base@r4-2: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 47 (6 with >= 3 ms); entry frame 15.9 + next 0.4 (from the entry: 15.9, 0.4, 0.4, 0.4); frames 88 ms, main thread 77 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.3, Compose:applyChanges 3.9, TextStringSimpleNode::measure 2.0, Compose:recompose 1.9, AndroidOwner:draw 1.1, Constructing StaticLayout 0.9
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 16.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 16.5 + next 16.4 (from the entry: 16.5, 16.4, 1.3, 1.2); frames 53 ms, main thread 41 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.3, Compose:recompose 2.8, Compose:applyChanges 1.3, AndroidOwner:draw 1.2, Recomposer:recompose 1.2, TextStringSimpleNode::measure 1.0
M type@base@r4-3: worst 18.6 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 51 (8 with >= 3 ms); entry frame 18.6 + next 0.7 (from the entry: 18.6, 0.7, 0.6, 0.5); frames 123 ms, main thread 98 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.0, AndroidOwner:measureAndLayout 4.7, AndroidOwner:draw 4.2, Compose:recompose 1.9, Compose:applyChanges 1.2, Constructing StaticLayout 0.8
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 10.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (5 with >= 3 ms); entry frame 10.1 + next 10.0 (from the entry: 10.1, 10.0, 1.3, 1.2); frames 47 ms, main thread 36 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.5, AndroidOwner:draw 1.3, TextStringSimpleNode::measure 1.2, Constructing StaticLayout 0.9
M typef@base@r4: worst 3.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 89 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 66 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppCli 0.6, Compose:applyChanges 0.6, Compose:recompose 0.6, Compose:onForgotten 0.6
  after fast type (base):  results
M clearf@base@r4: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 8.7 + next 0.2 (from the entry: 8.7, 0.2, 0.4, 0.4); frames 17 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.0, Constructing StaticLayout 0.8, AndroidOwner:draw 0.7
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 12 | 16.8 / 17.1 / 25.0 | 16.8 | 0.3 | 0 | 0 | 109 (90–121) | 90 (77–97) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 12 | 13.4 / 13.7 / 21.6 | 12.3 | 0.2 | 0 | 0 | 96 (77–131) | 82 (72–99) | 9 / 9 / 9 / 25 / 6 / 66 / 66 / 19
type | x-fo | 12 | 16.3 / 16.1 / 22.2 | 13.8 | 0.3 | 0 | 0 | 88 (71–131) | 76 (72–108) | 8 / 8 / 8 / 25 / 5 / 60 / 60 / 16
type | x-nr | 12 | 11.4 / 12.3 / 19.1 | 10.8 | 0.5 | 0 | 0 | 85 (63–107) | 84 (70–87) | 9 / 9 / 9 / 25 / 5 / 62 / 20 / 20
type | x-old | 12 | 16.8 / 16.9 / 22.6 | 12.4 | 0.2 | 0 | 0 | 91 (78–132) | 83 (74–100) | 8 / 8 / 8 / 25 / 5 / 60 / 20 / 20
type | x-sx | 12 | 13.7 / 13.4 / 19.7 | 13.2 | 0.3 | 0 | 0 | 100 (80–117) | 89 (74–100) | 9 / 9 / 9 / 25 / 5 / 68 / 68 / 20
clear | base | 12 | 9.4 / 10.4 / 17.4 | 9.4 | 6.5 | 0 | 0 | 38 (19–46) | 32 (26–35) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 12 | 10.1 / 10.3 / 15.1 | 10.1 | 9.1 | 0 | 0 | 37 (19–41) | 30 (25–33) | 2 / 2 / 2 / 5 / 2 / 14 / 14 / 8
clear | x-fo | 12 | 10.8 / 11.5 / 18.0 | 10.8 | 0.5 | 0 | 0 | 39 (25–48) | 32 (29–37) | 2 / 2 / 2 / 5 / 2 / 14 / 14 / 8
clear | x-nr | 12 | 9.5 / 9.9 / 14.3 | 9.5 | 4.4 | 0 | 0 | 35 (21–39) | 28 (27–32) | 2 / 2 / 2 / 5 / 2 / 14 / 8 / 8
clear | x-old | 12 | 9.2 / 10.4 / 15.6 | 9.2 | 4.5 | 0 | 0 | 32 (26–42) | 31 (26–34) | 2 / 2 / 2 / 5 / 2 / 14 / 8 / 8
clear | x-sx | 12 | 8.2 / 9.1 / 12.4 | 4.5 | 0.1 | 0 | 0 | 19 (16–21) | 23 (22–27) | 2 / 2 / 2 / 5 / 1 / 14 / 14 / 8
typef | base | 4 | 3.3 / 4.2 / 7.9 | 0.0 | 0.0 | 0 | 0 | 64 (59–73) | 66 (63–76) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 4 | 7.4 / 7.4 / 10.0 | 4.8 | 2.5 | 0 | 0 | 78 (65–103) | 72 (66–80) | 8 / 8 / 8 / 35 / 0 / 52 / 52 / 4
typef | x-fo | 4 | 3.5 / 3.9 / 6.0 | 0.0 | 0.0 | 0 | 0 | 65 (63–73) | 66 (63–78) | 9 / 9 / 9 / 40 / 0 / 56 / 56 / 0
typef | x-nr | 4 | 8.0 / 8.3 / 13.9 | 5.3 | 5.3 | 0 | 0 | 88 (72–99) | 80 (70–81) | 9 / 9 / 9 / 38 / 0 / 56 / 4 / 4
typef | x-old | 4 | 4.8 / 4.9 / 5.9 | 0.0 | 0.0 | 0 | 0 | 66 (64–73) | 68 (66–72) | 9 / 9 / 9 / 40 / 0 / 56 / 0 / 0
typef | x-sx | 4 | 4.2 / 4.1 / 5.1 | 0.0 | 0.0 | 0 | 0 | 68 (67–69) | 72 (68–76) | 9 / 9 / 9 / 40 / 0 / 56 / 56 / 0
clearf | base | 4 | 6.8 / 6.9 / 8.7 | 0.0 | 0.0 | 0 | 0 | 17 (15–17) | 24 (20–25) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 4 | 4.9 / 5.0 / 5.2 | 0.0 | 0.0 | 0 | 0 | 14 (13–15) | 19 (18–22) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-fo | 4 | 5.1 / 5.1 / 5.4 | 0.0 | 0.0 | 0 | 0 | 14 (13–16) | 19 (19–23) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-nr | 4 | 5.5 / 7.3 / 13.0 | 0.0 | 0.0 | 0 | 0 | 15 (13–27) | 23 (19–35) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-old | 4 | 4.9 / 5.1 / 6.3 | 0.0 | 0.0 | 0 | 0 | 15 (14–19) | 22 (19–27) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-sx | 4 | 5.2 / 5.2 / 5.6 | 0.0 | 0.0 | 0 | 0 | 16 (14–17) | 22 (20–23) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 0
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4548', '5989', '6770', '7291', '7761', '8265', '8715', '9185', '9673', '10137', '10642', '11107', '12496', '12951', '13399', '13867', '14332', '14803', '15299', '15759', '16209', '16682']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 35
   skipped-frames events=35 max=81 total=1928
== Davey: 64
   davey events=64 max=1640ms median=1098ms
== NativeLink: 22
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## yb33

```
part yb33; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 6467 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~X4-9zMpsGiEkbYtASGEdbg==/org.chyavorec.app-AI2c8RtxQjg6fnedDljh2w==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3221 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~JzlCtHj7tcPYpJSY4dekNA==/org.chyavorec.app.b-jPJQOxY14tyy1IbueX8yRg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
## B1. Round 1: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r1-1: worst 30.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (4 with >= 3 ms); entry frame 30.2 + next 5.4 (from the entry: 30.2, 5.4, 2.6, 2.4); frames 53 ms, main thread 61 ms; marks 
  worst frame self: Compose:recompose 10.2, AndroidOwner:measureAndLayout 8.4, AndroidOwner:draw 3.3, Compose:applyChanges 3.2, TextStringSimpleNode::measure 1.7, TextLayout:initLayout 1.5
M book-back@base@r1-2: worst 26.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (4 with >= 3 ms); entry frame 26.4 + next 2.8 (from the entry: 26.4, 2.8, 2.6, 2.5); frames 50 ms, main thread 60 ms; marks 
  worst frame self: Compose:recompose 10.9, AndroidOwner:measureAndLayout 8.5, Compose:applyChanges 1.8, AndroidOwner:draw 1.6, TextLayout:initLayout 1.4, TextStringSimpleNode::measure 1.3
M book-back@base@r1-3: worst 35.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 35.7 + next 5.6 (from the entry: 35.7, 5.6, 6.0, 4.5); frames 67 ms, main thread 76 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 13.9, Compose:recompose 7.8, TextLayout:initLayout 4.9, Compose:applyChanges 4.0, AndroidOwner:draw 2.2, TextStringSimpleNode::measure 1.5
M book-back@x@r1-1: worst 26.5 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 26.5 + next 10.5 (from the entry: 26.5, 10.5, 14.3, 8.5); frames 71 ms, main thread 79 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 12.7, Compose:recompose 5.4, TextStringSimpleNode::measure 3.6, Compose:applyChanges 1.6, AndroidOwner:draw 1.3, TextLayout:initLayout 0.6
M book-back@x@r1-2: worst 18.8 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 18.8 + next 10.2 (from the entry: 18.8, 10.2, 7.2, 3.0); frames 57 ms, main thread 71 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 6.1, AndroidOwner:measureAndLayout 5.3, Compose:applyChanges 2.2, AndroidOwner:draw 1.9, TextLayout:initLayout 0.7, Compose:onRemembered 0.7
M book-back@x@r1-3: worst 23.8 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 10 (8 with >= 3 ms); entry frame 23.8 + next 9.5 (from the entry: 23.8, 9.5, 9.3, 7.2); frames 69 ms, main thread 77 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 6.4, TextLayout:initLayout 5.3, AndroidOwner:measureAndLayout 3.9, AndroidOwner:draw 3.7, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.4
M book-back@x-fo@r1-1: worst 23.8 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 23.8 + next 7.6 (from the entry: 23.8, 7.6, 7.5, 6.0); frames 58 ms, main thread 69 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 8.0, TextStringSimpleNode::measure 6.7, AndroidOwner:measureAndLayout 3.8, AndroidOwner:draw 1.5, Compose:applyChanges 1.4, TextLayout:initLayout 1.4
M book-back@x-fo@r1-2: worst 20.3 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 20.3 + next 7.4 (from the entry: 20.3, 7.4, 15.7, 3.0); frames 63 ms, main thread 72 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.7, Compose:recompose 5.5, TextStringSimpleNode::measure 3.5, AndroidOwner:draw 1.5, Compose:applyChanges 1.3, TextLayout:initLayout 0.6
M book-back@x-fo@r1-3: worst 18.1 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 18.1 + next 6.3 (from the entry: 18.1, 6.3, 9.4, 2.7); frames 56 ms, main thread 64 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 5.9, AndroidOwner:measureAndLayout 5.3, AndroidOwner:draw 2.1, Compose:applyChanges 1.8, TextStringSimpleNode::measure 0.7, TextLayout:initLayout 0.7
M book-back@x-old@r1-1: worst 31.6 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 31.6 + next 6.7 (from the entry: 31.6, 6.7, 2.4, 4.9); frames 64 ms, main thread 72 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 9.5, AndroidOwner:measureAndLayout 9.4, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 3.2, Compose:applyChanges 2.1, TextLayout:initLayout 1.5
M book-back@x-old@r1-2: worst 26.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 26.4 + next 3.4 (from the entry: 26.4, 3.4, 5.8, 5.8); frames 59 ms, main thread 68 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 11.4, Compose:recompose 5.7, Compose:applyChanges 2.0, AndroidOwner:draw 1.8, Choreographer#doFrame 47386 1.6, TextLayout:initLayout 1.5
M book-back@x-old@r1-3: worst 20.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 20.7 + next 7.7 (from the entry: 20.7, 7.7, 2.1, 5.0); frames 54 ms, main thread 63 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 5.6, AndroidOwner:measureAndLayout 5.3, AndroidOwner:draw 2.6, Compose:applyChanges 1.9, Compose:sideeffects 1.7, TextLayout:initLayout 1.2
## B2. Round 2: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x-old@r2-1: worst 36.8 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 36.8 + next 4.2 (from the entry: 36.8, 4.2, 1.6, 4.3); frames 61 ms, main thread 70 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 11.2, Compose:recompose 10.0, Compose:applyChanges 4.9, TextStringSimpleNode::measure 4.7, AndroidOwner:draw 2.9, TextLayout:initLayout 1.4
M book-back@x-old@r2-2: worst 27.1 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 9 (6 with >= 3 ms); entry frame 27.1 + next 3.4 (from the entry: 27.1, 3.4, 2.9, 2.5); frames 53 ms, main thread 59 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 7.7, Compose:recompose 6.7, TextLayout:initLayout 6.6, Compose:applyChanges 1.9, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.3
M book-back@x-old@r2-3: worst 35.7 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 10 (6 with >= 3 ms); entry frame 35.7 + next 3.6 (from the entry: 35.7, 3.6, 3.5, 2.4); frames 71 ms, main thread 78 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 17.6, AndroidOwner:measureAndLayout 5.6, Compose:applyChanges 5.5, TextStringSimpleNode::measure 2.5, AndroidOwner:draw 1.6, TextLayout:initLayout 1.4
M book-back@x-fo@r2-1: worst 27.9 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 10 (6 with >= 3 ms); entry frame 27.9 + next 7.5 (from the entry: 27.9, 7.5, 7.5, 4.9); frames 66 ms, main thread 74 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 8.4, AndroidOwner:measureAndLayout 7.9, TextStringSimpleNode::measure 3.6, TextLayout:initLayout 2.6, AndroidOwner:draw 2.4, Compose:applyChanges 1.6
M book-back@x-fo@r2-2: worst 24.6 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 24.6 + next 12.6 (from the entry: 24.6, 12.6, 10.5, 5.3); frames 71 ms, main thread 79 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 10.9, AndroidOwner:measureAndLayout 5.5, Compose:applyChanges 4.5, AndroidOwner:draw 1.4, TextLayout:initLayout 0.6, TextStringSimpleNode::measure 0.5
M book-back@x-fo@r2-3: worst 24.0 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 24.0 + next 6.8 (from the entry: 24.0, 6.8, 13.1, 5.7); frames 72 ms, main thread 81 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 9.0, Compose:recompose 4.3, Compose:applyChanges 4.2, TextStringSimpleNode::measure 3.7, AndroidOwner:draw 1.4, TextLayout:initLayout 0.6
M book-back@x@r2-1: worst 22.9 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 22.9 + next 9.6 (from the entry: 22.9, 9.6, 14.6, 6.6); frames 74 ms, main thread 81 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 10.8, AndroidOwner:measureAndLayout 4.2, traversal 2.9, AndroidOwner:draw 1.6, Compose:applyChanges 1.3, TextLayout:initLayout 0.6
M book-back@x@r2-2: worst 14.4 ms CPU (rows composed in it 1); frames >16 0, >25 0, >30 0 of 9 (8 with >= 3 ms); entry frame 14.4 + next 11.2 (from the entry: 14.4, 11.2, 12.7, 6.3); frames 64 ms, main thread 72 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 5.5, AndroidOwner:measureAndLayout 3.9, AndroidOwner:draw 1.5, Compose:applyChanges 1.4, TextLayout:initLayout 0.6
M book-back@x@r2-3: worst 20.6 ms CPU (rows composed in it 1); frames >16 2, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 20.6 + next 16.2 (from the entry: 20.6, 16.2, 9.2, 7.5); frames 75 ms, main thread 89 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 5.1, Compose:applyChanges 4.6, AndroidOwner:measureAndLayout 3.9, Recomposer:recompose 3.3, AndroidOwner:draw 1.5, TextLayout:initLayout 0.6
M book-back@base@r2-1: worst 35.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (5 with >= 3 ms); entry frame 35.4 + next 4.5 (from the entry: 35.4, 4.5, 2.1, 2.6); frames 59 ms, main thread 68 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.7, Compose:recompose 9.2, Compose:applyChanges 5.5, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 3.4, TextLayout:initLayout 1.4
M book-back@base@r2-2: worst 27.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 27.1 + next 3.9 (from the entry: 27.1, 3.9, 4.8, 2.9); frames 56 ms, main thread 64 ms; marks 
  worst frame self: Compose:recompose 8.4, AndroidOwner:measureAndLayout 4.6, Compose:applyChanges 4.5, TextLayout:initLayout 4.3, AndroidOwner:draw 1.9, TextStringSimpleNode::measure 1.5
M book-back@base@r2-3: worst 38.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (6 with >= 3 ms); entry frame 38.9 + next 7.7 (from the entry: 38.9, 7.7, 3.3, 2.6); frames 68 ms, main thread 76 ms; marks 
  worst frame self: Compose:recompose 14.7, AndroidOwner:measureAndLayout 7.5, Compose:applyChanges 6.3, AndroidOwner:draw 3.6, Compose:onRemembered 2.3, TextStringSimpleNode::measure 1.7
## B3. Round 3: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r3-1: worst 20.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 20.4 + next 4.4 (from the entry: 20.4, 4.4, 3.1, 5.5); frames 51 ms, main thread 65 ms; marks 
  worst frame self: Compose:recompose 6.4, AndroidOwner:measureAndLayout 5.6, AndroidOwner:draw 2.5, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.4
M book-back@base@r3-2: worst 37.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (6 with >= 3 ms); entry frame 37.8 + next 3.5 (from the entry: 37.8, 3.5, 2.1, 6.0); frames 65 ms, main thread 74 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 12.4, Compose:recompose 10.8, Compose:applyChanges 5.7, AndroidOwner:draw 3.4, TextStringSimpleNode::measure 1.9, TextLayout:initLayout 1.7
M book-back@base@r3-3: worst 30.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (8 with >= 3 ms); entry frame 30.2 + next 11.7 (from the entry: 30.2, 11.7, 3.1, 5.5); frames 71 ms, main thread 79 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.6, Compose:recompose 9.5, TextLayout:initLayout 4.4, Compose:applyChanges 2.1, AndroidOwner:draw 2.0, TextStringSimpleNode::measure 1.2
M book-back@x@r3-1: worst 22.7 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 22.7 + next 11.3 (from the entry: 22.7, 11.3, 12.1, 5.9); frames 67 ms, main thread 75 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 10.1, Compose:recompose 7.5, Compose:applyChanges 1.7, AndroidOwner:draw 1.4, TextLayout:initLayout 0.5
M book-back@x@r3-2: worst 22.5 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 22.5 + next 8.1 (from the entry: 22.5, 8.1, 9.6, 3.3); frames 58 ms, main thread 65 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 7.8, Compose:applyChanges 6.4, AndroidOwner:measureAndLayout 4.5, AndroidOwner:draw 1.5, TextLayout:initLayout 0.6, TextStringSimpleNode::measure 0.5
M book-back@x@r3-3: worst 25.0 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 25.0 + next 8.7 (from the entry: 25.0, 8.7, 7.1, 2.9); frames 59 ms, main thread 66 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 8.4, AndroidOwner:measureAndLayout 8.2, Compose:onRemembered 3.2, Compose:applyChanges 1.8, AndroidOwner:draw 1.3, TextLayout:initLayout 0.7
M book-back@x-fo@r3-1: worst 27.1 ms CPU (rows composed in it 1); frames >16 2, >25 1, >30 0 of 9 (6 with >= 3 ms); entry frame 27.1 + next 7.4 (from the entry: 27.1, 7.4, 17.0, 6.0); frames 68 ms, main thread 76 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 10.5, AndroidOwner:measureAndLayout 5.1, Compose:applyChanges 4.7, Compose:sideeffects 3.1, AndroidOwner:draw 1.4, TextStringSimpleNode::measure 0.6
M book-back@x-fo@r3-2: worst 17.1 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 17.1 + next 14.2 (from the entry: 17.1, 14.2, 8.5, 6.3); frames 60 ms, main thread 68 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 7.1, AndroidOwner:measureAndLayout 4.3, AndroidOwner:draw 2.1, Compose:applyChanges 1.2, TextLayout:initLayout 0.8, TextStringSimpleNode::measure 0.5
M book-back@x-fo@r3-3: worst 24.2 ms CPU (rows composed in it 1); frames >16 2, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 24.2 + next 8.2 (from the entry: 24.2, 8.2, 20.0, 6.0); frames 74 ms, main thread 83 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 10.3, AndroidOwner:measureAndLayout 7.1, AndroidOwner:draw 2.6, Compose:applyChanges 1.5, TextLayout:initLayout 0.7, TextStringSimpleNode::measure 0.6
M book-back@x-old@r3-1: worst 42.2 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 9 (5 with >= 3 ms); entry frame 42.2 + next 4.3 (from the entry: 42.2, 4.3, 3.1, 2.5); frames 65 ms, main thread 73 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 24.4, AndroidOwner:measureAndLayout 6.3, Compose:applyChanges 3.6, AndroidOwner:draw 2.0, TextStringSimpleNode::measure 1.8, TextLayout:initLayout 1.7
M book-back@x-old@r3-2: worst 28.0 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 28.0 + next 3.9 (from the entry: 28.0, 3.9, 2.9, 6.6); frames 55 ms, main thread 62 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 8.9, AndroidOwner:measureAndLayout 8.5, Compose:applyChanges 4.7, AndroidOwner:draw 2.0, TextLayout:initLayout 1.4, TextStringSimpleNode::measure 1.3
M book-back@x-old@r3-3: worst 28.9 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 9 (5 with >= 3 ms); entry frame 28.9 + next 5.8 (from the entry: 28.9, 5.8, 2.8, 3.0); frames 63 ms, main thread 74 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 7.2, Compose:recompose 6.6, Compose:onRemembered 4.5, AndroidOwner:draw 3.5, Compose:applyChanges 2.2, TextStringSimpleNode::measure 1.9
## B4. Round 4: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x-old@r4-1: worst 32.3 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 32.3 + next 6.1 (from the entry: 32.3, 6.1, 5.4, 2.7); frames 61 ms, main thread 72 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 10.4, AndroidOwner:measureAndLayout 9.0, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 2.9, Compose:applyChanges 2.4, TextLayout:initLayout 1.3
M book-back@x-old@r4-2: worst 30.3 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 30.3 + next 5.0 (from the entry: 30.3, 5.0, 4.1, 9.8); frames 64 ms, main thread 72 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 8.3, Compose:applyChanges 6.3, AndroidOwner:measureAndLayout 6.2, TextStringSimpleNode::measure 4.8, AndroidOwner:draw 2.2, TextLayout:initLayout 1.2
M book-back@x-old@r4-3: worst 21.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 21.2 + next 7.6 (from the entry: 21.2, 7.6, 3.2, 2.7); frames 53 ms, main thread 61 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 7.8, AndroidOwner:measureAndLayout 5.5, AndroidOwner:draw 2.2, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.3, TextLayout:initLayout 1.2
M book-back@x-fo@r4-1: worst 33.6 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 1 of 10 (7 with >= 3 ms); entry frame 33.6 + next 8.3 (from the entry: 33.6, 8.3, 7.5, 8.3); frames 76 ms, main thread 86 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 15.0, AndroidOwner:measureAndLayout 6.2, Compose:onRemembered 4.7, AndroidOwner:draw 2.3, Compose:applyChanges 2.1, TextLayout:initLayout 0.9
M book-back@x-fo@r4-2: worst 30.2 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 1 of 9 (8 with >= 3 ms); entry frame 30.2 + next 8.9 (from the entry: 30.2, 8.9, 13.1, 9.4); frames 81 ms, main thread 88 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 9.0, AndroidOwner:draw 4.6, AndroidOwner:measureAndLayout 4.4, traversal 4.2, TextLayout:initLayout 3.7, Compose:applyChanges 2.8
M book-back@x-fo@r4-3: worst 26.8 ms CPU (rows composed in it 1); frames >16 2, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 26.8 + next 7.9 (from the entry: 26.8, 7.9, 17.8, 4.1); frames 81 ms, main thread 88 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 8.7, Compose:applyChanges 7.1, Compose:recompose 7.1, AndroidOwner:draw 1.5, TextLayout:initLayout 0.6
M book-back@x@r4-1: worst 16.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 14.7 + next 7.5 (from the entry: 14.7, 7.5, 16.6, 9.1); frames 64 ms, main thread 73 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 8.0, Compose:applyChanges 2.2, Compose:recompose 1.9, Recomposer:recompose 1.6, AndroidOwner:draw 1.3, TextLayout:initLayout 0.5
M book-back@x@r4-2: worst 26.0 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 26.0 + next 10.5 (from the entry: 26.0, 10.5, 15.1, 7.3); frames 72 ms, main thread 80 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 10.6, Compose:recompose 8.0, AndroidOwner:draw 2.7, Compose:applyChanges 1.4, TextLayout:initLayout 1.0, TextStringSimpleNode::measure 0.8
M book-back@x@r4-3: worst 21.5 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 21.5 + next 8.5 (from the entry: 21.5, 8.5, 10.9, 3.5); frames 63 ms, main thread 71 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:applyChanges 7.8, Compose:recompose 5.4, AndroidOwner:measureAndLayout 4.0, AndroidOwner:draw 1.6, TextLayout:initLayout 0.7
M book-back@base@r4-1: worst 20.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 20.3 + next 11.0 (from the entry: 20.3, 11.0, 3.4, 13.1); frames 65 ms, main thread 73 ms; marks 
  worst frame self: Compose:recompose 6.2, AndroidOwner:measureAndLayout 5.6, AndroidOwner:draw 2.4, Compose:applyChanges 2.0, TextLayout:initLayout 1.3, TextStringSimpleNode::measure 1.3
M book-back@base@r4-2: worst 28.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (6 with >= 3 ms); entry frame 28.8 + next 7.4 (from the entry: 28.8, 7.4, 3.1, 2.6); frames 58 ms, main thread 67 ms; marks 
  worst frame self: Compose:applyChanges 7.6, AndroidOwner:measureAndLayout 7.3, Compose:recompose 5.8, AndroidOwner:draw 2.1, Recomposer:recompose 2.0, TextLayout:initLayout 1.4
M book-back@base@r4-3: worst 44.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (5 with >= 3 ms); entry frame 44.5 + next 3.7 (from the entry: 44.5, 3.7, 1.7, 2.6); frames 68 ms, main thread 76 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 13.0, Compose:applyChanges 9.3, AndroidOwner:draw 7.0, Compose:recompose 6.8, TextStringSimpleNode::measure 5.0, TextLayout:initLayout 1.5
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
book-back | base | 12 | 30.2 / 31.3 / 44.5 | 30.2 | 5.0 | 10 | 7 | 62 (54–68) | 71 (64–76) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
book-back | x | 12 | 22.6 / 21.8 / 26.5 | 22.6 | 9.9 | 3 | 0 | 66 (60–72) | 74 (71–80) | 3 / 3 / 3 / 5 / 0 / 21 / 13 / 7
book-back | x-fo | 12 | 24.4 / 24.8 / 33.6 | 24.4 | 7.8 | 5 | 2 | 70 (61–76) | 77 (70–85) | 3 / 3 / 3 / 5 / 0 / 21 / 13 / 7
book-back | x-old | 12 | 29.6 / 30.1 / 42.2 | 29.6 | 4.7 | 10 | 6 | 61 (55–64) | 71 (62–73) | 2 / 2 / 2 / 5 / 0 / 7 / 9 / 7
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 28
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5952', '8365', '8921', '9314', '9714', '10099', '10469', '10827', '12022', '12463', '12837', '13215', '13573', '13937']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 49
   skipped-frames events=49 max=106 total=2936
== Davey: 69
   davey events=69 max=2765ms median=1321ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## yb36x

```
part yb36x; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 4785 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~4Ph4i99Bw1WW40SI4XKLcQ==/org.chyavorec.app-7XIX_nD_f2Qg-3zsCYnuCA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~WlLFxxWwJQM3AGBDX9SGyA==/org.chyavorec.app.b-dUwFvT5qpewH0tpchz3Zbg==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3779 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~WlLFxxWwJQM3AGBDX9SGyA==/org.chyavorec.app.b-dUwFvT5qpewH0tpchz3Zbg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
## B1. Round 1: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r1-1: worst 22.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (9 with >= 3 ms); entry frame 22.4 + next 4.4 (from the entry: 22.4, 4.4, 4.4, 5.0); frames 67 ms, main thread 59 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.1, Compose:recompose 6.0, AndroidOwner:draw 3.1, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.5
M book-back@base@r1-2: worst 28.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (9 with >= 3 ms); entry frame 28.9 + next 5.1 (from the entry: 28.9, 5.1, 5.1, 8.2); frames 80 ms, main thread 69 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 10.3, Compose:recompose 8.1, AndroidOwner:draw 2.6, Constructing StaticLayout 2.3, Compose:applyChanges 2.2, TextStringSimpleNode::measure 1.5
M book-back@base@r1-3: worst 43.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (11 with >= 3 ms); entry frame 43.7 + next 9.0 (from the entry: 43.7, 9.0, 9.0, 3.1); frames 95 ms, main thread 85 ms; marks 
  worst frame self: Compose:recompose 12.8, AndroidOwner:measureAndLayout 10.9, Compose:applyChanges 7.2, AndroidOwner:draw 4.1, Constructing StaticLayout 2.9, TextStringSimpleNode::measure 2.6
M book-back@x@r1-1: worst 27.3 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 15 (11 with >= 3 ms); entry frame 27.3 + next 9.0 (from the entry: 27.3, 9.0, 9.0, 7.7); frames 92 ms, main thread 75 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 8.0, AndroidOwner:measureAndLayout 6.5, TextLayout:initLayout 3.4, TextStringSimpleNode::measure 3.0, Compose:applyChanges 2.4, AndroidOwner:draw 2.0
M book-back@x@r1-2: worst 27.4 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 15 (11 with >= 3 ms); entry frame 27.4 + next 9.3 (from the entry: 27.4, 9.3, 9.2, 5.7); frames 85 ms, main thread 69 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.9, AndroidOwner:draw 6.0, Compose:recompose 4.3, Compose:onRemembered 3.3, TextLayout:initLayout 3.3, Compose:applyChanges 1.3
M book-back@x@r1-3: worst 20.2 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 20.2 + next 10.4 (from the entry: 20.2, 10.4, 8.7, 8.7); frames 89 ms, main thread 70 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.6, AndroidOwner:draw 4.8, Compose:recompose 4.0, TextAnnotatedStringNode:measure 1.2, Compose:applyChanges 1.2, Constructing StaticLayout 0.7
M book-back@x-fo@r1-1: worst 15.7 ms CPU (rows composed in it 1); frames >16 0, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 15.7 + next 8.9 (from the entry: 15.7, 8.9, 8.9, 8.9); frames 84 ms, main thread 66 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 6.5, AndroidOwner:measureAndLayout 3.5, AndroidOwner:draw 2.0, Compose:applyChanges 1.2, Constructing StaticLayout 0.6, TextStringSimpleNode::measure 0.5
M book-back@x-fo@r1-2: worst 23.6 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 23.6 + next 15.7 (from the entry: 23.6, 15.7, 9.1, 9.1); frames 93 ms, main thread 76 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 7.2, AndroidOwner:measureAndLayout 6.7, Compose:applyChanges 3.4, AndroidOwner:draw 2.7, TextAnnotatedStringNode:measure 1.5, Constructing StaticLayout 0.7
M book-back@x-fo@r1-3: worst 24.6 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 17 (7 with >= 3 ms); entry frame 24.6 + next 8.3 (from the entry: 24.6, 8.3, 8.3, 9.5); frames 83 ms, main thread 68 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 8.1, AndroidOwner:measureAndLayout 6.6, AndroidOwner:draw 5.2, Compose:applyChanges 1.2, Compose:onRemembered 0.8, Constructing StaticLayout 0.7
M book-back@x-old@r1-1: worst 38.0 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 15 (8 with >= 3 ms); entry frame 38.0 + next 4.2 (from the entry: 38.0, 4.2, 4.1, 2.0); frames 79 ms, main thread 70 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 9.2, Compose:applyChanges 8.5, AndroidOwner:measureAndLayout 8.2, TextStringSimpleNode::measure 4.7, AndroidOwner:draw 2.5, Constructing StaticLayout 1.3
M book-back@x-old@r1-2: worst 27.1 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 15 (7 with >= 3 ms); entry frame 27.1 + next 4.8 (from the entry: 27.1, 4.8, 4.7, 1.5); frames 62 ms, main thread 54 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 7.1, AndroidOwner:draw 7.1, Compose:recompose 6.4, Constructing StaticLayout 1.8, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.4
M book-back@x-old@r1-3: worst 26.9 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 18 (8 with >= 3 ms); entry frame 26.9 + next 5.3 (from the entry: 26.9, 5.3, 5.3, 2.8); frames 70 ms, main thread 58 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 9.8, Compose:applyChanges 6.2, AndroidOwner:measureAndLayout 4.3, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.5, Constructing StaticLayout 1.3
## B2. Round 2: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x-old@r2-1: worst 43.5 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 17 (10 with >= 3 ms); entry frame 43.5 + next 3.3 (from the entry: 43.5, 3.3, 3.3, 2.1); frames 84 ms, main thread 77 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 11.4, Compose:recompose 10.2, AndroidOwner:draw 6.8, Compose:applyChanges 6.3, Constructing StaticLayout 4.8, TextStringSimpleNode::measure 1.9
M book-back@x-old@r2-2: worst 42.1 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 16 (13 with >= 3 ms); entry frame 42.1 + next 6.8 (from the entry: 42.1, 6.8, 6.8, 3.4); frames 104 ms, main thread 85 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 12.4, Compose:recompose 10.0, AndroidOwner:draw 6.7, TextStringSimpleNode::measure 4.8, Compose:applyChanges 2.7, Recomposer:recompose 1.9
M book-back@x-old@r2-3: worst 34.0 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 18 (8 with >= 3 ms); entry frame 34.0 + next 6.2 (from the entry: 34.0, 6.2, 6.2, 3.0); frames 87 ms, main thread 71 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 17.7, AndroidOwner:measureAndLayout 6.3, AndroidOwner:draw 2.6, Compose:applyChanges 2.1, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.7
M book-back@x-fo@r2-1: worst 18.8 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 18.8 + next 8.9 (from the entry: 18.8, 8.9, 8.8, 15.6); frames 96 ms, main thread 77 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 7.9, AndroidOwner:measureAndLayout 4.0, AndroidOwner:draw 2.0, Compose:applyChanges 1.5, Constructing StaticLayout 0.8, TextStringSimpleNode::measure 0.7
M book-back@x-fo@r2-2: worst 22.4 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 22.4 + next 11.7 (from the entry: 22.4, 11.7, 11.7, 8.5); frames 92 ms, main thread 73 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 8.3, AndroidOwner:measureAndLayout 7.5, AndroidOwner:draw 2.7, Compose:applyChanges 1.3, Constructing StaticLayout 0.7, TextStringSimpleNode::measure 0.6
M book-back@x-fo@r2-3: worst 23.2 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 23.2 + next 13.6 (from the entry: 23.2, 13.6, 13.2, 13.1); frames 106 ms, main thread 84 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 8.9, AndroidOwner:measureAndLayout 6.2, AndroidOwner:draw 3.0, TextAnnotatedStringNode:measure 1.3, Compose:applyChanges 1.2, Constructing StaticLayout 0.8
M book-back@x@r2-1: worst 26.1 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 17 (11 with >= 3 ms); entry frame 26.1 + next 8.2 (from the entry: 26.1, 8.2, 8.1, 7.8); frames 85 ms, main thread 71 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 10.0, Compose:recompose 6.9, Compose:applyChanges 4.8, AndroidOwner:draw 1.7, Constructing StaticLayout 0.8, TextStringSimpleNode::measure 0.5
M book-back@x@r2-2: worst 15.8 ms CPU (rows composed in it 5); frames >16 0, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 14.5 + next 15.8 (from the entry: 14.5, 15.8, 12.3, 12.2); frames 89 ms, main thread 72 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 5.3, Compose:applyChanges 4.0, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.7, TextStringSimpleNode::measure 0.8, Constructing StaticLayout 0.7
M book-back@x@r2-3: worst 26.7 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 16 (12 with >= 3 ms); entry frame 26.7 + next 10.2 (from the entry: 26.7, 10.2, 10.2, 8.6); frames 93 ms, main thread 71 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Constructing StaticLayout 8.0, Compose:recompose 5.7, AndroidOwner:measureAndLayout 4.5, AndroidOwner:draw 2.6, Record View#draw() 2.2, Compose:applyChanges 1.5
M book-back@base@r2-1: worst 34.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (10 with >= 3 ms); entry frame 34.7 + next 4.3 (from the entry: 34.7, 4.3, 4.2, 2.5); frames 85 ms, main thread 72 ms; marks 
  worst frame self: Compose:recompose 16.1, AndroidOwner:measureAndLayout 6.3, AndroidOwner:draw 5.7, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.3
M book-back@base@r2-2: worst 39.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (10 with >= 3 ms); entry frame 39.0 + next 10.3 (from the entry: 39.0, 10.3, 10.3, 2.8); frames 104 ms, main thread 82 ms; marks 
  worst frame self: Compose:recompose 12.1, AndroidOwner:measureAndLayout 8.9, AndroidOwner:draw 5.7, Constructing StaticLayout 5.1, TextStringSimpleNode::measure 3.4, Compose:applyChanges 2.0
M book-back@base@r2-3: worst 32.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (10 with >= 3 ms); entry frame 32.4 + next 5.0 (from the entry: 32.4, 5.0, 4.9, 3.3); frames 77 ms, main thread 67 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.9, Compose:recompose 9.9, AndroidOwner:draw 3.4, TextStringSimpleNode::measure 2.6, Compose:applyChanges 2.4, Constructing StaticLayout 1.8
## B3. Round 3: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r3-1: worst 29.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 14 (12 with >= 3 ms); entry frame 29.2 + next 8.1 (from the entry: 29.2, 8.1, 8.0, 2.5); frames 84 ms, main thread 71 ms; marks 
  worst frame self: Compose:recompose 10.6, AndroidOwner:measureAndLayout 6.0, TextStringSimpleNode::measure 4.9, AndroidOwner:draw 2.2, Compose:applyChanges 1.9, Constructing StaticLayout 1.5
M book-back@base@r3-2: worst 46.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (11 with >= 3 ms); entry frame 46.5 + next 5.3 (from the entry: 46.5, 5.3, 5.3, 6.7); frames 104 ms, main thread 91 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 18.6, Compose:recompose 9.5, AndroidOwner:draw 6.6, Compose:applyChanges 6.2, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.8
M book-back@base@r3-3: worst 28.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 16 (12 with >= 3 ms); entry frame 28.2 + next 4.9 (from the entry: 28.2, 4.9, 4.9, 3.6); frames 73 ms, main thread 62 ms; marks 
  worst frame self: Compose:recompose 10.2, AndroidOwner:measureAndLayout 6.8, AndroidOwner:draw 3.8, Compose:applyChanges 2.1, Constructing StaticLayout 1.8, TextStringSimpleNode::measure 1.6
M book-back@x@r3-1: worst 19.5 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 19.5 + next 7.6 (from the entry: 19.5, 7.6, 7.6, 8.0); frames 82 ms, main thread 67 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:draw 5.7, Compose:recompose 4.7, AndroidOwner:measureAndLayout 4.1, Compose:applyChanges 1.8, Compose:onRemembered 0.8, Constructing StaticLayout 0.7
M book-back@x@r3-2: worst 27.0 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 0 of 17 (11 with >= 3 ms); entry frame 27.0 + next 8.4 (from the entry: 27.0, 8.4, 8.4, 6.6); frames 89 ms, main thread 74 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 9.5, AndroidOwner:measureAndLayout 8.3, AndroidOwner:draw 4.6, Compose:applyChanges 1.4, Constructing StaticLayout 0.8, TextStringSimpleNode::measure 0.7
M book-back@x@r3-3: worst 15.4 ms CPU (rows composed in it 1); frames >16 0, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 15.4 + next 12.5 (from the entry: 15.4, 12.5, 14.2, 14.2); frames 99 ms, main thread 75 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 5.4, AndroidOwner:measureAndLayout 3.7, AndroidOwner:draw 1.9, Compose:applyChanges 1.3, Constructing StaticLayout 0.8, TextStringSimpleNode::measure 0.7
M book-back@x-fo@r3-1: worst 26.7 ms CPU (rows composed in it 1); frames >16 2, >25 1, >30 0 of 17 (11 with >= 3 ms); entry frame 26.7 + next 9.1 (from the entry: 26.7, 9.1, 9.1, 17.5); frames 119 ms, main thread 94 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 9.8, Compose:recompose 9.0, Compose:applyChanges 3.0, AndroidOwner:draw 1.7, Constructing StaticLayout 0.9, TextStringSimpleNode::measure 0.8
M book-back@x-fo@r3-2: worst 24.4 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 24.4 + next 14.9 (from the entry: 24.4, 14.9, 7.3, 7.2); frames 83 ms, main thread 72 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: Compose:recompose 5.8, AndroidOwner:measureAndLayout 5.4, AndroidOwner:draw 4.7, Constructing StaticLayout 3.8, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.3
M book-back@x-fo@r3-3: worst 21.4 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 17 (7 with >= 3 ms); entry frame 21.4 + next 14.5 (from the entry: 21.4, 14.5, 9.0, 8.9); frames 91 ms, main thread 78 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.7, Compose:recompose 5.5, AndroidOwner:draw 5.1, Compose:applyChanges 1.4, Constructing StaticLayout 0.7, TextStringSimpleNode::measure 0.5
M book-back@x-old@r3-1: worst 30.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 15 (6 with >= 3 ms); entry frame 30.4 + next 4.8 (from the entry: 30.4, 4.8, 4.7, 2.4); frames 84 ms, main thread 72 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 9.2, Compose:applyChanges 5.9, AndroidOwner:measureAndLayout 5.3, AndroidOwner:draw 4.4, TextStringSimpleNode::measure 1.7, Constructing StaticLayout 1.6
M book-back@x-old@r3-2: worst 31.7 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 17 (10 with >= 3 ms); entry frame 31.7 + next 4.8 (from the entry: 31.7, 4.8, 4.7, 2.8); frames 98 ms, main thread 78 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 10.1, Constructing StaticLayout 7.4, AndroidOwner:measureAndLayout 4.7, AndroidOwner:draw 2.8, Compose:onRemembered 2.0, Compose:applyChanges 1.9
M book-back@x-old@r3-3: worst 26.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 15 (9 with >= 3 ms); entry frame 26.4 + next 5.6 (from the entry: 26.4, 5.6, 3.0, 2.8); frames 75 ms, main thread 64 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.1, Compose:recompose 5.3, Compose:applyChanges 4.9, Constructing StaticLayout 4.6, AndroidOwner:draw 2.1, TextStringSimpleNode::measure 1.8
## B4. Round 4: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x-old@r4-1: worst 22.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 15 (8 with >= 3 ms); entry frame 22.8 + next 6.5 (from the entry: 22.8, 6.5, 6.4, 2.5); frames 102 ms, main thread 75 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: Compose:recompose 5.9, AndroidOwner:measureAndLayout 5.5, AndroidOwner:draw 2.7, TextLayout:initLayout 2.5, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.7
M book-back@x-old@r4-2: worst 32.1 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 17 (11 with >= 3 ms); entry frame 32.1 + next 5.4 (from the entry: 32.1, 5.4, 5.3, 3.4); frames 90 ms, main thread 77 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 11.9, Compose:recompose 9.5, AndroidOwner:draw 3.7, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.5
M book-back@x-old@r4-3: worst 24.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 16 (9 with >= 3 ms); entry frame 24.6 + next 8.4 (from the entry: 24.6, 8.4, 8.3, 2.8); frames 84 ms, main thread 65 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=9 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.2, Compose:recompose 5.6, Compose:applyChanges 4.0, AndroidOwner:draw 3.2, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.7
M book-back@x-fo@r4-1: worst 23.2 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 23.2 + next 8.5 (from the entry: 23.2, 8.5, 8.5, 8.0); frames 98 ms, main thread 76 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 8.7, AndroidOwner:measureAndLayout 8.0, AndroidOwner:draw 2.1, Compose:applyChanges 1.3, Recomposer:recompose 0.8, Constructing StaticLayout 0.6
M book-back@x-fo@r4-2: worst 31.0 ms CPU (rows composed in it 1); frames >16 3, >25 3, >30 1 of 18 (12 with >= 3 ms); entry frame 31.0 + next 27.6 (from the entry: 31.0, 27.6, 27.6, 8.1); frames 150 ms, main thread 101 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 9.8, Compose:applyChanges 8.7, Compose:recompose 8.2, AndroidOwner:draw 1.5, Constructing StaticLayout 0.7, TextStringSimpleNode::measure 0.6
M book-back@x-fo@r4-3: worst 16.2 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 16.2 + next 13.4 (from the entry: 16.2, 13.4, 8.4, 8.4); frames 79 ms, main thread 65 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:applyChanges 4.1, Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.4, AndroidOwner:draw 2.3, Constructing StaticLayout 0.6, TextStringSimpleNode::measure 0.5
M book-back@x@r4-1: worst 41.7 ms CPU (rows composed in it 1); frames >16 1, >25 1, >30 1 of 17 (12 with >= 3 ms); entry frame 41.7 + next 8.9 (from the entry: 41.7, 8.9, 8.9, 8.7); frames 120 ms, main thread 96 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: Compose:recompose 12.2, AndroidOwner:measureAndLayout 10.2, AndroidOwner:draw 9.7, Compose:applyChanges 5.2, Constructing StaticLayout 1.2, TextAnnotatedStringNode:measure 0.8
M book-back@x@r4-2: worst 19.7 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 15 (9 with >= 3 ms); entry frame 19.7 + next 9.4 (from the entry: 19.7, 9.4, 7.3, 7.2); frames 71 ms, main thread 62 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.9, Compose:recompose 6.5, AndroidOwner:draw 1.9, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.2, Constructing StaticLayout 0.7
M book-back@x@r4-3: worst 23.3 ms CPU (rows composed in it 1); frames >16 1, >25 0, >30 0 of 16 (12 with >= 3 ms); entry frame 23.3 + next 13.5 (from the entry: 23.3, 13.5, 13.4, 12.4); frames 112 ms, main thread 80 ms; marks scr=3 bar=3 sin=3 chip=5 item=21 row=13 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 8.1, Compose:recompose 8.0, AndroidOwner:draw 1.7, Compose:applyChanges 1.4, Compose:sideeffects 1.1, Constructing StaticLayout 0.8
M book-back@base@r4-1: worst 33.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (11 with >= 3 ms); entry frame 33.5 + next 5.2 (from the entry: 33.5, 5.2, 5.2, 6.9); frames 94 ms, main thread 79 ms; marks 
  worst frame self: Compose:recompose 11.4, AndroidOwner:measureAndLayout 9.5, TextStringSimpleNode::measure 4.8, AndroidOwner:draw 2.6, Compose:applyChanges 1.9, Constructing StaticLayout 1.5
M book-back@base@r4-2: worst 27.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 16 (10 with >= 3 ms); entry frame 27.1 + next 13.8 (from the entry: 27.1, 13.8, 13.7, 3.3); frames 86 ms, main thread 67 ms; marks 
  worst frame self: Compose:recompose 9.9, AndroidOwner:measureAndLayout 4.9, Constructing StaticLayout 4.5, Compose:applyChanges 2.7, AndroidOwner:draw 2.0, TextStringSimpleNode::measure 1.5
M book-back@base@r4-3: worst 21.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (9 with >= 3 ms); entry frame 21.4 + next 5.6 (from the entry: 21.4, 5.6, 2.9, 2.8); frames 66 ms, main thread 56 ms; marks 
  worst frame self: Compose:recompose 6.6, AndroidOwner:measureAndLayout 5.5, AndroidOwner:draw 2.9, Compose:applyChanges 1.8, Constructing StaticLayout 1.5, TextStringSimpleNode::measure 1.4
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
book-back | base | 12 | 30.8 / 32.2 / 46.5 | 30.8 | 5.2 | 10 | 6 | 84 (74–95) | 70 (63–82) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
book-back | x | 12 | 24.7 / 24.2 / 41.7 | 24.7 | 9.4 | 6 | 1 | 89 (85–98) | 72 (69–75) | 3 / 3 / 3 / 5 / 0 / 21 / 13 / 7
book-back | x-fo | 12 | 23.2 / 22.6 / 31.0 | 23.2 | 12.6 | 4 | 1 | 92 (83–104) | 76 (69–83) | 3 / 3 / 3 / 5 / 0 / 21 / 13 / 7
book-back | x-old | 12 | 31.0 / 31.6 / 43.5 | 31.0 | 5.3 | 10 | 7 | 84 (76–96) | 71 (64–77) | 2 / 2 / 2 / 5 / 0 / 7 / 9 / 7
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 28
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3817', '5997', '6654', '7079', '7458', '7836', '8217', '8596', '9726', '10105', '10503', '10890', '11259', '11620']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 31
   skipped-frames events=31 max=225 total=2368
== Davey: 59
   davey events=59 max=3918ms median=1161ms
== NativeLink: 14
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## yc33

```
part yc33; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp2.patch, DEBUG ONLY: variants behind launch flags) size 4703206 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp2.patch, DEBUG ONLY: variants behind launch flags) size 4703206 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3834 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~8tvw1MfnvH7Qdty1kYPk0A==/org.chyavorec.app-nGPeiMBWR2a43Va97OZNfA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 2635 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~H2oRHEVtcJ04MLagVMArzQ==/org.chyavorec.app.b-ne3VcoQ1MQB1gjZJyH8zWw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 25.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 30 (9 with >= 3 ms); entry frame 9.8 + next 0.3 (from the entry: 9.8, 0.3, 5.5, 0.4); frames 116 ms, main thread 149 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.3, Compose:recompose 6.9, Compose:applyChanges 5.4, AndroidOwner:draw 2.3, TextStringSimpleNode::measure 1.8, TextLayout:initLayout 1.0
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 18.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (1 with >= 3 ms); entry frame 18.0 + next 0.3 (from the entry: 18.0, 0.3, 0.3, 0.3); frames 25 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 6.4, TextStringSimpleNode::measure 3.2, Record View#draw() 2.6, AndroidOwner:measureAndLayout 2.0, Compose:applyChanges 1.5, TextLayout:initLayout 0.9
M type@base@r1-2: worst 26.9 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 31 (7 with >= 3 ms); entry frame 18.4 + next 0.4 (from the entry: 18.4, 0.4, 0.3, 3.5); frames 91 ms, main thread 114 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 11.1, AndroidOwner:measureAndLayout 4.9, Compose:applyChanges 4.8, Compose:recompose 2.9, AndroidOwner:draw 1.2, TextLayout:initLayout 1.1
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 23.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 23.6 + next 0.8 (from the entry: 23.6, 0.8, 0.9, 1.4); frames 35 ms, main thread 44 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.1, TextStringSimpleNode::measure 5.2, AndroidOwner:draw 4.0, Compose:recompose 2.1, Compose:applyChanges 1.5, TextLayout:initLayout 0.8
M type@base@r1-3: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 30 (7 with >= 3 ms); entry frame 10.0 + next 0.3 (from the entry: 10.0, 0.3, 2.6, 8.6); frames 69 ms, main thread 101 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.4, TextLayout:initLayout 1.0
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 22.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 22.4 + next 1.1 (from the entry: 22.4, 1.1, 0.8, 0.7); frames 36 ms, main thread 45 ms; marks 
  worst frame self: Compose:recompose 4.7, TextLayout:initLayout 4.5, Compose:applyChanges 3.6, Record View#draw() 3.2, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 1.5
M typef@base@r1: worst 5.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 44 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 42 ms, main thread 74 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.7, Compose:recompose 1.2
  after fast type (base):  results
M clearf@base@r1: worst 8.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 8.9 + next 0.3 (from the entry: 8.9, 0.3, 0.4, 0.4); frames 18 ms, main thread 28 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.7, Compose:recompose 1.8, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.1, Compose:applyChanges 0.9, TextLayout:initLayout 0.8
M type@x@r1-1: worst 31.8 ms CPU (rows composed in it 7); frames >16 5, >25 3, >30 2 of 37 (10 with >= 3 ms); entry frame 25.6 + next 0.3 (from the entry: 25.6, 0.3, 0.3, 7.5); frames 166 ms, main thread 213 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=54 row=54 fresh=29 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.6, Compose:recompose 8.7, Compose:onRemembered 3.3, TextStringSimpleNode::measure 2.6, Compose:applyChanges 2.3, AndroidOwner:draw 1.8
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 32.0 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 17 (1 with >= 3 ms); entry frame 32.0 + next 0.5 (from the entry: 32.0, 0.5, 0.4, 0.3); frames 39 ms, main thread 54 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 9.9, Compose:recompose 6.1, TextStringSimpleNode::measure 5.1, TextLayout:initLayout 4.4, AndroidOwner:draw 2.9, Compose:applyChanges 2.4
M type@x@r1-2: worst 24.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 38 (9 with >= 3 ms); entry frame 24.5 + next 0.3 (from the entry: 24.5, 0.3, 0.4, 0.4); frames 93 ms, main thread 129 ms; marks scr=9 bar=9 sin=9 chip=25 sug=5 item=61 row=61 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.5, AndroidOwner:measureAndLayout 5.7, TextLayout:initLayout 4.3, AndroidOwner:draw 2.3, TextStringSimpleNode::measure 2.2, Compose:applyChanges 2.0
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 11.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 11.4 + next 1.3 (from the entry: 11.4, 1.3, 0.8, 0.8); frames 27 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.7, Compose:recompose 2.4, Compose:applyChanges 1.8, TextLayout:initLayout 1.2, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1
M type@x@r1-3: worst 24.3 ms CPU (rows composed in it 14); frames >16 1, >25 0, >30 0 of 33 (9 with >= 3 ms); entry frame 13.4 + next 0.3 (from the entry: 13.4, 0.3, 0.3, 8.4); frames 108 ms, main thread 132 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=69 row=69 fresh=21 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.2, TextLayout:initLayout 4.2, Compose:recompose 4.2, AndroidOwner:measureAndLayout 3.1, AndroidOwner:draw 2.0, Compose:applyChanges 1.3
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 12.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 12.1 + next 3.2 (from the entry: 12.1, 3.2, 0.8, 1.0); frames 27 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.5, AndroidOwner:measureAndLayout 2.5, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.1, TextLayout:initLayout 1.1
M typef@x@r1: worst 9.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 44 (7 with >= 3 ms); entry frame 9.5 + next 1.0 (from the entry: 9.5, 1.0, 5.0, 0.2); frames 61 ms, main thread 88 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.8, AndroidOwner:draw 3.2, AndroidOwner:measureAndLayout 0.6
  after fast type (x):  results
M clearf@x@r1: worst 8.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 8.3 + next 0.4 (from the entry: 8.3, 0.4, 0.3, 0.3); frames 16 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 2.0, TextStringSimpleNode::measure 2.0, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 0.8, TextLayout:initLayout 0.7, AndroidOwner:draw 0.6
M type@x-hp@r1-1: worst 27.0 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 37 (11 with >= 3 ms); entry frame 10.7 + next 0.3 (from the entry: 10.7, 0.3, 3.5, 0.5); frames 108 ms, main thread 137 ms; marks scr=11 bar=11 sin=11 chip=30 sug=8 item=74 row=74 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.3, TextStringSimpleNode::measure 5.1, Compose:applyChanges 4.8, Compose:recompose 4.4, AndroidOwner:draw 1.3, TextLayout:initLayout 1.2
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r1-1: worst 10.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 10.7 + next 0.3 (from the entry: 10.7, 0.3, 0.3, 0.3); frames 17 ms, main thread 26 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.5, AndroidOwner:draw 1.2, TextLayout:initLayout 1.0
M type@x-hp@r1-2: worst 24.0 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 33 (6 with >= 3 ms); entry frame 18.6 + next 0.3 (from the entry: 18.6, 0.3, 0.8, 5.5); frames 84 ms, main thread 108 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.9, Compose:recompose 5.1, Compose:applyChanges 4.8, TextLayout:initLayout 4.1, TextStringSimpleNode::measure 1.9, AndroidOwner:draw 1.3
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r1-2: worst 16.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 16.6 + next 1.0 (from the entry: 16.6, 1.0, 0.9, 0.7); frames 29 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 5.1, TextStringSimpleNode::measure 4.7, Compose:recompose 2.3, Compose:applyChanges 1.7, AndroidOwner:draw 1.1, TextLayout:initLayout 0.9
M type@x-hp@r1-3: worst 24.6 ms CPU (rows composed in it 14); frames >16 3, >25 0, >30 0 of 34 (8 with >= 3 ms); entry frame 17.5 + next 0.7 (from the entry: 17.5, 0.7, 0.3, 8.5); frames 114 ms, main thread 141 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=82 row=82 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.6, AndroidOwner:measureAndLayout 7.1, AndroidOwner:draw 4.1, TextStringSimpleNode::measure 1.3, Compose:applyChanges 1.0, TextLayout:initLayout 0.7
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r1-3: worst 23.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 23.1 + next 0.9 (from the entry: 23.1, 0.9, 0.9, 0.8); frames 36 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 5.4, AndroidOwner:draw 4.2, TextLayout:initLayout 4.0, Compose:onRemembered 3.2, Compose:recompose 2.4, Compose:applyChanges 1.6
M typef@x-hp@r1: worst 5.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 45 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 46 ms, main thread 73 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.6, Compose:recompose 1.5
  after fast type (x-hp):  results
M clearf@x-hp@r1: worst 22.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 22.0 + next 0.3 (from the entry: 22.0, 0.3, 0.3, 0.3); frames 29 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 6.7, TextLayout:initLayout 5.0, AndroidOwner:draw 4.1, Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.0
M type@x-st@r1-1: worst 22.3 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 39 (10 with >= 3 ms); entry frame 20.8 + next 0.3 (from the entry: 20.8, 0.3, 0.4, 3.3); frames 124 ms, main thread 152 ms; marks scr=10 bar=10 sin=10 sug=7 item=67 row=67 fresh=29 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.2, AndroidOwner:draw 3.3, Compose:recompose 3.2, AndroidOwner:measureAndLayout 2.7, TextLayout:initLayout 2.3, Compose:applyChanges 1.8
  after type 'приказ' (x-st): 250 results
M clear@x-st@r1-1: worst 23.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 23.6 + next 0.2 (from the entry: 23.6, 0.2, 0.3, 0.3); frames 30 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 14.2, AndroidOwner:draw 3.2, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.2, TextLayout:initLayout 0.9
M type@x-st@r1-2: worst 25.7 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 33 (4 with >= 3 ms); entry frame 25.7 + next 0.7 (from the entry: 25.7, 0.7, 0.4, 4.8); frames 67 ms, main thread 98 ms; marks scr=8 bar=8 sin=8 sug=5 item=52 row=52 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.1, AndroidOwner:measureAndLayout 4.9, Compose:recompose 4.7, TextStringSimpleNode::measure 3.6, Compose:applyChanges 3.6, TextLayout:initLayout 2.8
  after type 'любов' (x-st): 196 results
M clear@x-st@r1-2: worst 28.2 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 18 (2 with >= 3 ms); entry frame 28.2 + next 1.5 (from the entry: 28.2, 1.5, 0.9, 0.7); frames 40 ms, main thread 50 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 8.6, TextStringSimpleNode::measure 6.2, AndroidOwner:draw 4.2, Compose:applyChanges 3.7, AndroidOwner:measureAndLayout 3.7, TextLayout:initLayout 0.9
M type@x-st@r1-3: worst 19.4 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 33 (8 with >= 3 ms); entry frame 19.4 + next 0.9 (from the entry: 19.4, 0.9, 0.4, 5.2); frames 89 ms, main thread 110 ms; marks scr=8 bar=8 sin=8 sug=5 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.3, Compose:recompose 5.9, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.7, AndroidOwner:draw 1.5, TextLayout:initLayout 1.2
  after type 'мария' (x-st): 44 results
M clear@x-st@r1-3: worst 10.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 10.3 + next 1.1 (from the entry: 10.3, 1.1, 0.7, 0.8); frames 22 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.4, Compose:applyChanges 2.1, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 1.0, TextLayout:initLayout 0.9
M typef@x-st@r1: worst 9.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 42 (6 with >= 3 ms); entry frame 9.0 + next 0.1 (from the entry: 9.0, 0.1, 0.6, 0.6); frames 57 ms, main thread 80 ms; marks scr=9 bar=9 sin=9 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.7, AndroidOwner:measureAndLayout 3.4, Compose:applyChanges 0.5
  after fast type (x-st):  results
M clearf@x-st@r1: worst 19.3 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 19.3 + next 0.2 (from the entry: 19.3, 0.2, 0.2, 0.3); frames 25 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:applyChanges 7.0, TextStringSimpleNode::measure 6.2, Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.8, AndroidOwner:draw 0.9, TextLayout:initLayout 0.8
M type@x-hp+st@r1-1: worst 21.0 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 39 (6 with >= 3 ms); entry frame 17.3 + next 0.2 (from the entry: 17.3, 0.2, 0.3, 0.3); frames 99 ms, main thread 124 ms; marks scr=10 bar=10 sin=10 sug=5 item=68 row=68 fresh=24 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.4, Compose:recompose 5.4, TextStringSimpleNode::measure 2.4, Compose:applyChanges 1.8, TextLayout:initLayout 1.3, AndroidOwner:draw 0.9
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r1-1: worst 22.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 22.2 + next 0.3 (from the entry: 22.2, 0.3, 0.3, 0.3); frames 28 ms, main thread 41 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 7.9, Compose:applyChanges 5.6, TextStringSimpleNode::measure 3.3, Compose:recompose 2.4, AndroidOwner:draw 1.4, TextLayout:initLayout 0.9
M type@x-hp+st@r1-2: worst 27.6 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 38 (4 with >= 3 ms); entry frame 9.1 + next 0.3 (from the entry: 9.1, 0.3, 0.3, 0.3); frames 60 ms, main thread 86 ms; marks scr=8 bar=8 sin=8 sug=4 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.8, AndroidOwner:measureAndLayout 6.0, TextLayout:initLayout 5.3, AndroidOwner:draw 4.4, TextStringSimpleNode::measure 2.2, Compose:applyChanges 2.0
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r1-2: worst 10.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 10.7 + next 1.2 (from the entry: 10.7, 1.2, 0.9, 0.7); frames 24 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, TextLayout:initLayout 1.0
M type@x-hp+st@r1-3: worst 24.5 ms CPU (rows composed in it 14); frames >16 2, >25 0, >30 0 of 33 (6 with >= 3 ms); entry frame 18.9 + next 0.3 (from the entry: 18.9, 0.3, 1.0, 1.7); frames 92 ms, main thread 113 ms; marks scr=9 bar=9 sin=9 sug=6 item=79 row=79 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.5, AndroidOwner:measureAndLayout 4.3, TextLayout:initLayout 4.3, AndroidOwner:draw 3.9, TextStringSimpleNode::measure 1.3, Compose:applyChanges 0.9
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r1-3: worst 18.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 18.6 + next 1.0 (from the entry: 18.6, 1.0, 1.0, 0.7); frames 30 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 8.1, TextStringSimpleNode::measure 4.2, Compose:recompose 2.2, Compose:applyChanges 1.6, AndroidOwner:draw 0.9, TextLayout:initLayout 0.8
M typef@x-hp+st@r1: worst 7.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 40 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 47 ms, main thread 72 ms; marks scr=9 bar=9 sin=9 item=56 row=56 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.6, Compose:recompose 1.0
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r1: worst 8.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 8.5 + next 0.3 (from the entry: 8.5, 0.3, 0.3, 0.4); frames 15 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.7, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.0, TextLayout:initLayout 0.9, Compose:applyChanges 0.8
M type@x-hp+st+sx@r1-1: worst 11.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 38 (9 with >= 3 ms); entry frame 11.4 + next 3.0 (from the entry: 11.4, 3.0, 10.1, 2.4); frames 79 ms, main thread 116 ms; marks scr=10 bar=10 sin=10 sug=7 item=67 row=67 fresh=29 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.6, AndroidOwner:draw 1.2, TextLayout:initLayout 1.1
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r1-1: worst 11.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 11.4 + next 0.3 (from the entry: 11.4, 0.3, 0.3, 0.3); frames 23 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.1, TextLayout:initLayout 1.1
M type@x-hp+st+sx@r1-2: worst 21.4 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 39 (6 with >= 3 ms); entry frame 21.4 + next 0.3 (from the entry: 21.4, 0.3, 0.3, 0.3); frames 72 ms, main thread 111 ms; marks scr=8 bar=8 sin=8 sug=4 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.1, Compose:recompose 4.8, TextStringSimpleNode::measure 3.8, Compose:applyChanges 3.3, AndroidOwner:draw 1.7, TextLayout:initLayout 0.9
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r1-2: worst 22.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 22.1 + next 0.4 (from the entry: 22.1, 0.4, 0.6, 0.3); frames 32 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 8.1, Compose:recompose 5.2, Compose:applyChanges 4.2, AndroidOwner:draw 1.5, TextStringSimpleNode::measure 1.5, TextLayout:initLayout 0.8
M type@x-hp+st+sx@r1-3: worst 25.8 ms CPU (rows composed in it 6); frames >16 3, >25 1, >30 0 of 35 (7 with >= 3 ms); entry frame 18.6 + next 0.6 (from the entry: 18.6, 0.6, 0.4, 0.5); frames 104 ms, main thread 134 ms; marks scr=8 bar=8 sin=8 sug=5 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, TextStringSimpleNode::measure 7.8, AndroidOwner:draw 4.2, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.6, TextLayout:initLayout 0.9
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r1-3: worst 17.4 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 17.4 + next 0.4 (from the entry: 17.4, 0.4, 0.3, 0.3); frames 27 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 5.3, TextStringSimpleNode::measure 4.0, Compose:applyChanges 3.9, AndroidOwner:measureAndLayout 1.7, AndroidOwner:draw 1.1, TextLayout:initLayout 0.8
M typef@x-hp+st+sx@r1: worst 19.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 38 (4 with >= 3 ms); entry frame 19.5 + next 2.4 (from the entry: 19.5, 2.4, 0.4, 0.3); frames 57 ms, main thread 76 ms; marks scr=9 bar=9 sin=9 item=56 row=56 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 7.3, Compose:recompose 5.3, AndroidOwner:measureAndLayout 1.8, AndroidOwner:draw 1.8, TextLayout:initLayout 1.5, TextStringSimpleNode::measure 1.1
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r1: worst 12.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 12.1 + next 0.4 (from the entry: 12.1, 0.4, 0.4, 0.3); frames 24 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextLayout:initLayout 4.5, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.1, Compose:applyChanges 1.0
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-hp+st+sx@r2-1: worst 29.3 ms CPU (rows composed in it 7); frames >16 3, >25 2, >30 0 of 42 (7 with >= 3 ms); entry frame 29.3 + next 0.3 (from the entry: 29.3, 0.3, 0.3, 0.3); frames 117 ms, main thread 144 ms; marks scr=9 bar=9 sin=9 sug=3 item=63 row=63 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.6, AndroidOwner:measureAndLayout 7.3, AndroidOwner:draw 6.6, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.7, TextLayout:initLayout 1.2
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r2-1: worst 23.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 23.7 + next 0.3 (from the entry: 23.7, 0.3, 0.3, 0.3); frames 30 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.8, AndroidOwner:draw 4.0, Compose:recompose 3.8, TextStringSimpleNode::measure 3.5, TextLayout:initLayout 3.0, Compose:applyChanges 1.7
M type@x-hp+st+sx@r2-2: worst 16.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 39 (2 with >= 3 ms); entry frame 10.9 + next 0.3 (from the entry: 10.9, 0.3, 0.3, 0.3); frames 50 ms, main thread 72 ms; marks scr=8 bar=8 sin=8 sug=4 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.9, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.4, TextLayout:initLayout 1.1
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r2-2: worst 23.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 23.6 + next 0.3 (from the entry: 23.6, 0.3, 2.4, 0.3); frames 35 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 8.1, TextLayout:initLayout 7.7, Compose:recompose 2.7, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.5, AndroidOwner:draw 1.1
M type@x-hp+st+sx@r2-3: worst 21.0 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 35 (9 with >= 3 ms); entry frame 21.0 + next 0.6 (from the entry: 21.0, 0.6, 0.8, 6.7); frames 110 ms, main thread 133 ms; marks scr=10 bar=10 sin=10 sug=7 item=83 row=83 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 6.0, TextLayout:initLayout 4.2, AndroidOwner:measureAndLayout 4.1, Compose:recompose 2.5, AndroidOwner:draw 2.1, TextStringSimpleNode::measure 1.6
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r2-3: worst 10.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 10.7 + next 0.4 (from the entry: 10.7, 0.4, 0.3, 0.3); frames 22 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.1, AndroidOwner:draw 1.1
M typef@x-hp+st+sx@r2: worst 9.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 39 (5 with >= 3 ms); entry frame 8.5 + next 3.1 (from the entry: 8.5, 3.1, 2.1, 9.8); frames 56 ms, main thread 76 ms; marks scr=9 bar=9 sin=9 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.9, TextLayout:initLayout 2.1, Compose:onForgotten 0.7, Compose:recompose 0.7
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r2: worst 16.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 16.6 + next 0.3 (from the entry: 16.6, 0.3, 0.3, 0.3); frames 27 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 7.8, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 1.8, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4, Compose:applyChanges 1.0
M type@x-hp+st@r2-1: worst 25.1 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 39 (7 with >= 3 ms); entry frame 25.1 + next 0.6 (from the entry: 25.1, 0.6, 0.4, 0.4); frames 87 ms, main thread 121 ms; marks scr=10 bar=10 sin=10 sug=4 item=70 row=70 fresh=19 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.3, Compose:recompose 6.1, AndroidOwner:measureAndLayout 5.6, Compose:applyChanges 1.6, TextLayout:initLayout 1.5, AndroidOwner:draw 1.2
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r2-1: worst 30.1 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 17 (1 with >= 3 ms); entry frame 30.1 + next 0.3 (from the entry: 30.1, 0.3, 0.3, 0.3); frames 38 ms, main thread 47 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 12.7, AndroidOwner:draw 6.3, AndroidOwner:measureAndLayout 6.1, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.3, TextLayout:initLayout 0.9
M type@x-hp+st@r2-2: worst 22.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 39 (5 with >= 3 ms); entry frame 22.0 + next 3.4 (from the entry: 22.0, 3.4, 0.3, 0.3); frames 64 ms, main thread 97 ms; marks scr=8 bar=8 sin=8 sug=4 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.9, Compose:applyChanges 4.5, AndroidOwner:measureAndLayout 2.9, AndroidOwner:draw 2.0, TextStringSimpleNode::measure 1.8, TextLayout:initLayout 1.1
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r2-2: worst 21.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 21.2 + next 1.2 (from the entry: 21.2, 1.2, 0.9, 2.9); frames 35 ms, main thread 51 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 6.6, AndroidOwner:measureAndLayout 6.6, Compose:applyChanges 3.8, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.0, TextLayout:initLayout 1.0
M type@x-hp+st@r2-3: worst 22.6 ms CPU (rows composed in it 6); frames >16 2, >25 0, >30 0 of 34 (6 with >= 3 ms); entry frame 13.3 + next 0.6 (from the entry: 13.3, 0.6, 0.3, 1.7); frames 93 ms, main thread 118 ms; marks scr=8 bar=8 sin=8 sug=5 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.8, AndroidOwner:measureAndLayout 6.0, TextLayout:initLayout 3.6, TextStringSimpleNode::measure 2.5, Compose:applyChanges 1.7, AndroidOwner:draw 1.2
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r2-3: worst 9.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 9.9 + next 1.0 (from the entry: 9.9, 1.0, 1.0, 0.7); frames 21 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, TextLayout:initLayout 0.9
M typef@x-hp+st@r2: worst 12.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 38 (9 with >= 3 ms); entry frame 12.2 + next 4.9 (from the entry: 12.2, 4.9, 6.0, 6.7); frames 76 ms, main thread 102 ms; marks scr=9 bar=9 sin=9 sug=6 item=56 row=56 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.7, TextLayout:initLayout 1.3, AndroidOwner:draw 1.3
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r2: worst 9.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 9.0 + next 0.4 (from the entry: 9.0, 0.4, 0.3, 0.3); frames 18 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 1.3, TextLayout:initLayout 1.1, AndroidOwner:draw 0.9, Compose:applyChanges 0.9
M type@x-st@r2-1: worst 25.9 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 38 (10 with >= 3 ms); entry frame 9.6 + next 0.4 (from the entry: 9.6, 0.4, 0.3, 6.9); frames 109 ms, main thread 140 ms; marks scr=11 bar=11 sin=11 sug=7 item=74 row=74 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.3, AndroidOwner:measureAndLayout 5.6, TextStringSimpleNode::measure 5.2, AndroidOwner:draw 3.1, Compose:applyChanges 1.6, TextLayout:initLayout 1.3
  after type 'приказ' (x-st): 250 results
M clear@x-st@r2-1: worst 16.3 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 16.3 + next 0.3 (from the entry: 16.3, 0.3, 0.3, 0.3); frames 23 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 4.3, TextLayout:initLayout 3.9, TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.5, AndroidOwner:draw 1.0
M type@x-st@r2-2: worst 18.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 34 (5 with >= 3 ms); entry frame 18.9 + next 0.3 (from the entry: 18.9, 0.3, 0.3, 0.3); frames 62 ms, main thread 89 ms; marks scr=7 bar=7 sin=7 sug=4 item=46 row=46 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.8, AndroidOwner:measureAndLayout 4.3, TextStringSimpleNode::measure 4.1, Compose:recompose 2.7, TextLayout:initLayout 1.1, AndroidOwner:draw 1.1
  after type 'любов' (x-st): 196 results
M clear@x-st@r2-2: worst 29.8 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 18 (2 with >= 3 ms); entry frame 29.8 + next 1.2 (from the entry: 29.8, 1.2, 0.7, 0.9); frames 43 ms, main thread 58 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 8.1, TextLayout:initLayout 7.2, Compose:applyChanges 5.2, AndroidOwner:draw 4.2, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 1.4
M type@x-st@r2-3: worst 23.1 ms CPU (rows composed in it 14); frames >16 2, >25 0, >30 0 of 34 (7 with >= 3 ms); entry frame 18.7 + next 7.1 (from the entry: 18.7, 7.1, 1.6, 23.1); frames 88 ms, main thread 112 ms; marks scr=9 bar=9 sin=9 sug=6 item=82 row=82 fresh=20 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.2, Compose:recompose 4.4, AndroidOwner:draw 4.1, AndroidOwner:measureAndLayout 3.7, Compose:applyChanges 1.1, TextLayout:initLayout 0.8
  after type 'мария' (x-st): 44 results
M clear@x-st@r2-3: worst 24.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 24.6 + next 1.0 (from the entry: 24.6, 1.0, 0.8, 0.8); frames 36 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 7.3, Compose:recompose 5.3, TextLayout:initLayout 4.1, Compose:applyChanges 3.9, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 1.1
M typef@x-st@r2: worst 5.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 48 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 40 ms, main thread 68 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.2, Compose:recompose 1.3, AndroidOwner:measureAndLayout 0.6
  after fast type (x-st):  results
M clearf@x-st@r2: worst 17.4 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 17.4 + next 1.0 (from the entry: 17.4, 1.0, 0.4, 0.3); frames 27 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 4.4, TextLayout:initLayout 4.0, AndroidOwner:measureAndLayout 3.8, Compose:recompose 2.6, AndroidOwner:draw 1.0, Compose:applyChanges 1.0
M type@x-hp@r2-1: worst 59.5 ms CPU (rows composed in it 7); frames >16 3, >25 3, >30 1 of 37 (11 with >= 3 ms); entry frame 59.5 + next 0.4 (from the entry: 59.5, 0.4, 10.8, 0.5); frames 194 ms, main thread 231 ms; marks scr=11 bar=11 sin=11 chip=30 sug=7 item=74 row=74 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 22.3, Compose:applyChanges 14.8, Compose:recompose 11.2, traversal 3.1, TextStringSimpleNode::measure 3.1, AndroidOwner:draw 1.7
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r2-1: worst 17.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 17.1 + next 0.3 (from the entry: 17.1, 0.3, 0.3, 0.3); frames 25 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:draw 5.5, Compose:applyChanges 3.5, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.0
M type@x-hp@r2-2: worst 15.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 38 (7 with >= 3 ms); entry frame 12.9 + next 0.5 (from the entry: 12.9, 0.5, 0.4, 0.3); frames 72 ms, main thread 105 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.7, AndroidOwner:measureAndLayout 3.4, TextStringSimpleNode::measure 2.4, Compose:applyChanges 2.1, AndroidOwner:draw 1.5, TextLayout:initLayout 1.0
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r2-2: worst 37.2 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 18 (2 with >= 3 ms); entry frame 37.2 + next 2.2 (from the entry: 37.2, 2.2, 0.8, 0.9); frames 52 ms, main thread 65 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:applyChanges 10.6, Compose:recompose 8.5, AndroidOwner:draw 6.0, AndroidOwner:measureAndLayout 4.9, TextStringSimpleNode::measure 4.5, TextLayout:initLayout 1.3
M type@x-hp@r2-3: worst 31.7 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 1 of 35 (10 with >= 3 ms); entry frame 31.7 + next 0.9 (from the entry: 31.7, 0.9, 7.6, 0.5); frames 115 ms, main thread 146 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=76 row=76 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.4, TextLayout:initLayout 7.6, TextStringSimpleNode::measure 4.9, Compose:recompose 4.0, AndroidOwner:draw 2.6, Compose:applyChanges 2.3
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r2-3: worst 22.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 22.7 + next 5.8 (from the entry: 22.7, 5.8, 1.1, 0.8); frames 41 ms, main thread 52 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 5.3, AndroidOwner:draw 5.1, AndroidOwner:measureAndLayout 4.8, Compose:applyChanges 3.3, TextStringSimpleNode::measure 1.7, TextLayout:initLayout 1.2
M typef@x-hp@r2: worst 7.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 42 (8 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 54 ms, main thread 82 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.5, Compose:onForgotten 0.6, Compose:applyChanges 0.6
  after fast type (x-hp):  results
M clearf@x-hp@r2: worst 10.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 10.7 + next 0.4 (from the entry: 10.7, 0.4, 0.2, 0.3); frames 22 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 3.4, Compose:recompose 2.5, AndroidOwner:measureAndLayout 1.9, AndroidOwner:draw 0.9, TextLayout:initLayout 0.9, Compose:applyChanges 0.8
M type@x@r2-1: worst 30.9 ms CPU (rows composed in it 7); frames >16 3, >25 1, >30 1 of 38 (11 with >= 3 ms); entry frame 17.5 + next 0.3 (from the entry: 17.5, 0.3, 0.3, 7.9); frames 148 ms, main thread 177 ms; marks scr=11 bar=11 sin=11 chip=30 sug=7 item=74 row=74 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 6.1, AndroidOwner:measureAndLayout 6.0, TextStringSimpleNode::measure 5.3, AndroidOwner:draw 4.5, Compose:recompose 3.5, Compose:onRemembered 3.3
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 14.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 14.5 + next 0.4 (from the entry: 14.5, 0.4, 0.3, 0.4); frames 23 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 4.9, Compose:recompose 2.7, Compose:applyChanges 2.3, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.3, TextLayout:initLayout 0.9
M type@x@r2-2: worst 17.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 34 (9 with >= 3 ms); entry frame 10.9 + next 0.4 (from the entry: 10.9, 0.4, 0.3, 9.5); frames 76 ms, main thread 112 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=59 row=59 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.3, AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 3.2, Compose:applyChanges 2.2, AndroidOwner:draw 1.8, TextLayout:initLayout 1.5
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 15.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 15.5 + next 0.5 (from the entry: 15.5, 0.5, 0.3, 0.3); frames 28 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 4.5, Compose:applyChanges 3.2, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 1.5, AndroidOwner:draw 1.4, TextLayout:initLayout 1.1
M type@x@r2-3: worst 23.8 ms CPU (rows composed in it 6); frames >16 2, >25 0, >30 0 of 35 (10 with >= 3 ms); entry frame 14.2 + next 1.1 (from the entry: 14.2, 1.1, 0.5, 6.5); frames 120 ms, main thread 150 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.7, AndroidOwner:measureAndLayout 5.4, AndroidOwner:draw 2.5, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 0.9
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 29.3 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 18 (3 with >= 3 ms); entry frame 29.3 + next 4.8 (from the entry: 29.3, 4.8, 1.0, 0.8); frames 46 ms, main thread 61 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 9.7, TextLayout:initLayout 7.4, Compose:applyChanges 5.2, Compose:recompose 2.9, AndroidOwner:draw 1.6, TextStringSimpleNode::measure 1.5
M typef@x@r2: worst 6.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 42 (9 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 55 ms, main thread 83 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Record View#draw() 3.2, Compose:recompose 1.4, AndroidOwner:measureAndLayout 0.5
  after fast type (x):  results
M clearf@x@r2: worst 25.1 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 18 (2 with >= 3 ms); entry frame 25.1 + next 0.4 (from the entry: 25.1, 0.4, 0.4, 0.3); frames 34 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 8.6, AndroidOwner:draw 5.9, TextLayout:initLayout 4.4, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.3
M type@base@r2-1: worst 41.4 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 31 (10 with >= 3 ms); entry frame 21.6 + next 0.3 (from the entry: 21.6, 0.3, 3.2, 9.1); frames 138 ms, main thread 161 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 15.5, TextStringSimpleNode::measure 10.6, Compose:onForgotten 6.3, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 2.0, TextLayout:initLayout 1.5
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 24.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (1 with >= 3 ms); entry frame 24.7 + next 0.2 (from the entry: 24.7, 0.2, 0.3, 0.3); frames 31 ms, main thread 40 ms; marks 
  worst frame self: Compose:recompose 5.7, AndroidOwner:draw 5.5, Compose:applyChanges 4.1, TextStringSimpleNode::measure 3.9, TextLayout:initLayout 2.7, AndroidOwner:measureAndLayout 2.1
M type@base@r2-2: worst 31.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 29 (5 with >= 3 ms); entry frame 20.1 + next 0.3 (from the entry: 20.1, 0.3, 0.4, 2.5); frames 87 ms, main thread 115 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 12.4, AndroidOwner:measureAndLayout 10.3, TextStringSimpleNode::measure 2.6, Compose:applyChanges 2.3, AndroidOwner:draw 1.3, TextLayout:initLayout 1.3
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 29.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 16 (2 with >= 3 ms); entry frame 29.3 + next 0.9 (from the entry: 29.3, 0.9, 1.0, 1.2); frames 42 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 10.3, Compose:recompose 5.7, Compose:applyChanges 5.0, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 1.6, TextLayout:initLayout 1.0
M type@base@r2-3: worst 19.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 29 (7 with >= 3 ms); entry frame 19.7 + next 3.7 (from the entry: 19.7, 3.7, 18.0, 3.4); frames 70 ms, main thread 94 ms; marks  [no input slice: from the trace start]
  worst frame self: Recomposer:recompose 6.3, Compose:recompose 5.5, AndroidOwner:draw 3.7, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 0.8, TextStringSimpleNode::measure 0.8
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 19.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 19.7 + next 0.9 (from the entry: 19.7, 0.9, 0.7, 0.6); frames 32 ms, main thread 40 ms; marks 
  worst frame self: Compose:applyChanges 4.4, AndroidOwner:measureAndLayout 4.2, Recomposer:recompose 3.3, TextStringSimpleNode::measure 3.0, Compose:recompose 2.2, AndroidOwner:draw 1.0
M typef@base@r2: worst 14.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (4 with >= 3 ms); entry frame 14.7 + next 2.4 (from the entry: 14.7, 2.4, 2.6, 9.0); frames 59 ms, main thread 80 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.4, Compose:recompose 3.2, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.5, TextLayout:initLayout 1.1, AndroidOwner:draw 1.0
  after fast type (base):  results
M clearf@base@r2: worst 8.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 8.2 + next 0.3 (from the entry: 8.2, 0.3, 0.7, 0.3); frames 15 ms, main thread 24 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.1, Compose:recompose 1.9, TextStringSimpleNode::measure 1.2, Compose:applyChanges 0.9, TextLayout:initLayout 0.8, AndroidOwner:draw 0.8
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 28.3 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 33 (11 with >= 3 ms); entry frame 22.1 + next 0.3 (from the entry: 22.1, 0.3, 0.3, 5.4); frames 140 ms, main thread 167 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.0, Compose:recompose 5.5, Compose:applyChanges 5.1, AndroidOwner:draw 4.5, TextLayout:initLayout 4.4, TextStringSimpleNode::measure 2.0
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 9.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 9.4 + next 0.2 (from the entry: 9.4, 0.2, 0.4, 0.3); frames 16 ms, main thread 24 ms; marks 
  worst frame self: Compose:recompose 2.2, Compose:applyChanges 2.0, AndroidOwner:measureAndLayout 1.9, TextStringSimpleNode::measure 1.2, TextLayout:initLayout 0.9, AndroidOwner:draw 0.8
M type@base@r3-2: worst 27.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 28 (6 with >= 3 ms); entry frame 11.5 + next 0.2 (from the entry: 11.5, 0.2, 0.3, 8.8); frames 70 ms, main thread 95 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.1, Compose:recompose 6.9, Compose:applyChanges 5.3, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 1.4, TextLayout:initLayout 1.1
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 23.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 23.0 + next 0.3 (from the entry: 23.0, 0.3, 0.3, 0.3); frames 35 ms, main thread 43 ms; marks 
  worst frame self: Compose:recompose 5.8, AndroidOwner:measureAndLayout 4.7, AndroidOwner:draw 4.4, Compose:unobserve 3.3, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.2
M type@base@r3-3: worst 22.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 31 (6 with >= 3 ms); entry frame 22.1 + next 1.0 (from the entry: 22.1, 1.0, 0.4, 6.2); frames 71 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.2, TextLayout:initLayout 4.2, AndroidOwner:measureAndLayout 4.1, AndroidOwner:draw 2.3, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.8
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 20.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 20.9 + next 1.2 (from the entry: 20.9, 1.2, 0.9, 1.6); frames 33 ms, main thread 42 ms; marks 
  worst frame self: Compose:applyChanges 5.1, TextLayout:initLayout 4.9, AndroidOwner:measureAndLayout 3.9, AndroidOwner:draw 3.0, Compose:recompose 2.1, TextStringSimpleNode::measure 1.0
M typef@base@r3: worst 8.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 42 (6 with >= 3 ms); entry frame 8.3 + next 0.1 (from the entry: 8.3, 0.1, 3.5, 2.8); frames 45 ms, main thread 62 ms; marks  [no input slice: from the trace start]
  worst frame self: Recomposer:recompose 3.3, Record View#draw() 3.0, Compose:recompose 1.1
  after fast type (base):  results
M clearf@base@r3: worst 14.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 14.5 + next 0.3 (from the entry: 14.5, 0.3, 0.3, 0.3); frames 21 ms, main thread 30 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.1, Compose:recompose 4.9, TextStringSimpleNode::measure 1.3, TextLayout:initLayout 0.9, Compose:applyChanges 0.9, AndroidOwner:draw 0.9
M type@x@r3-1: worst 21.3 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 38 (9 with >= 3 ms); entry frame 11.0 + next 0.3 (from the entry: 11.0, 0.3, 5.3, 0.4); frames 114 ms, main thread 140 ms; marks scr=9 bar=9 sin=9 chip=30 sug=6 item=61 row=61 fresh=29 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.0, Compose:recompose 5.8, AndroidOwner:draw 4.3, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.5, TextLayout:initLayout 1.1
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 16.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 16.7 + next 0.3 (from the entry: 16.7, 0.3, 0.3, 0.3); frames 23 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 4.7, AndroidOwner:measureAndLayout 4.4, TextLayout:initLayout 3.4, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.9
M type@x@r3-2: worst 18.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 39 (5 with >= 3 ms); entry frame 18.2 + next 0.3 (from the entry: 18.2, 0.3, 0.3, 0.3); frames 63 ms, main thread 86 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 7.0, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.7, TextLayout:initLayout 1.9, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.2
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 11.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 11.7 + next 0.9 (from the entry: 11.7, 0.9, 0.8, 0.8); frames 24 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.3, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.3, TextLayout:initLayout 1.2, AndroidOwner:draw 1.1
M type@x@r3-3: worst 17.2 ms CPU (rows composed in it 6); frames >16 2, >25 0, >30 0 of 35 (10 with >= 3 ms); entry frame 10.0 + next 5.4 (from the entry: 10.0, 5.4, 0.4, 0.4); frames 91 ms, main thread 121 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.2, AndroidOwner:draw 3.9, Compose:unobserve 3.1, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 24.3 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 24.3 + next 1.0 (from the entry: 24.3, 1.0, 0.9, 0.7); frames 35 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:applyChanges 8.2, TextLayout:initLayout 4.3, Record View#draw() 3.2, Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 1.5
M typef@x@r3: worst 9.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 42 (6 with >= 3 ms); entry frame 9.1 + next 0.2 (from the entry: 9.1, 0.2, 3.4, 4.3); frames 53 ms, main thread 77 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.6, draw 3.0, AndroidOwner:measureAndLayout 0.6
  after fast type (x):  results
M clearf@x@r3: worst 9.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 9.2 + next 0.3 (from the entry: 9.2, 0.3, 0.3, 0.3); frames 16 ms, main thread 24 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 2.4, TextStringSimpleNode::measure 2.2, AndroidOwner:measureAndLayout 1.7, TextLayout:initLayout 1.0, Compose:applyChanges 1.0, AndroidOwner:draw 0.6
M type@x-hp@r3-1: worst 23.1 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 38 (10 with >= 3 ms); entry frame 9.4 + next 0.3 (from the entry: 9.4, 0.3, 0.3, 2.8); frames 118 ms, main thread 143 ms; marks scr=11 bar=11 sin=11 chip=30 sug=7 item=74 row=74 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.8, AndroidOwner:measureAndLayout 5.5, Compose:recompose 2.8, AndroidOwner:draw 2.5, Record View#draw() 2.0, Compose:applyChanges 1.6
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r3-1: worst 19.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 19.1 + next 0.3 (from the entry: 19.1, 0.3, 0.3, 3.4); frames 30 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 8.3, AndroidOwner:draw 4.1, Compose:recompose 2.2, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.4, TextLayout:initLayout 0.8
M type@x-hp@r3-2: worst 26.8 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 39 (4 with >= 3 ms); entry frame 13.9 + next 0.3 (from the entry: 13.9, 0.3, 0.3, 0.3); frames 73 ms, main thread 94 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.4, AndroidOwner:measureAndLayout 5.2, TextStringSimpleNode::measure 3.5, Record View#draw() 2.8, TextLayout:initLayout 2.4, Compose:applyChanges 2.3
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r3-2: worst 24.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 24.0 + next 1.1 (from the entry: 24.0, 1.1, 1.0, 0.7); frames 37 ms, main thread 55 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 7.8, Compose:applyChanges 6.1, TextStringSimpleNode::measure 4.6, Compose:recompose 2.5, AndroidOwner:draw 1.1, TextLayout:initLayout 0.9
M type@x-hp@r3-3: worst 20.5 ms CPU (rows composed in it 6); frames >16 2, >25 0, >30 0 of 36 (7 with >= 3 ms); entry frame 19.4 + next 0.3 (from the entry: 19.4, 0.3, 0.7, 0.4); frames 85 ms, main thread 118 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=72 row=72 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.7, AndroidOwner:draw 3.1, Compose:onForgotten 2.3, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.3
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r3-3: worst 22.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 22.9 + next 1.0 (from the entry: 22.9, 1.0, 1.9, 0.9); frames 35 ms, main thread 47 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 8.1, TextLayout:initLayout 4.9, TextStringSimpleNode::measure 4.1, Compose:recompose 2.2, Compose:applyChanges 1.6, AndroidOwner:draw 1.0
M typef@x-hp@r3: worst 21.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 41 (4 with >= 3 ms); entry frame 21.9 + next 1.8 (from the entry: 21.9, 1.8, 0.4, 6.0); frames 71 ms, main thread 91 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 9.0, AndroidOwner:measureAndLayout 5.1, Compose:recompose 2.5, Recomposer:recompose 2.3, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8
  after fast type (x-hp):  results
M clearf@x-hp@r3: worst 17.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 17.2 + next 0.2 (from the entry: 17.2, 0.2, 0.3, 0.3); frames 24 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 8.0, Compose:applyChanges 3.9, Compose:recompose 2.0, TextStringSimpleNode::measure 1.1, TextLayout:initLayout 0.9, AndroidOwner:draw 0.8
M type@x-st@r3-1: worst 20.9 ms CPU (rows composed in it 6); frames >16 1, >25 0, >30 0 of 39 (7 with >= 3 ms); entry frame 13.7 + next 0.3 (from the entry: 13.7, 0.3, 0.4, 4.0); frames 95 ms, main thread 123 ms; marks scr=10 bar=10 sin=10 sug=7 item=67 row=67 fresh=29 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.9, TextLayout:initLayout 3.8, Recomposer:recompose 3.2, Compose:applyChanges 2.3, Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.6
  after type 'приказ' (x-st): 250 results
M clear@x-st@r3-1: worst 22.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 22.8 + next 0.3 (from the entry: 22.8, 0.3, 0.3, 0.3); frames 28 ms, main thread 41 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 5.1, Compose:applyChanges 4.7, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 4.1, Compose:recompose 2.6, TextLayout:initLayout 1.0
M type@x-st@r3-2: worst 15.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 36 (5 with >= 3 ms); entry frame 9.9 + next 0.3 (from the entry: 9.9, 0.3, 0.3, 0.3); frames 58 ms, main thread 77 ms; marks scr=9 bar=9 sin=9 sug=6 item=58 row=58 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.6, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 2.6, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.3, AndroidOwner:draw 1.1
  after type 'любов' (x-st): 196 results
M clear@x-st@r3-2: worst 10.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 10.7 + next 1.1 (from the entry: 10.7, 1.1, 0.7, 0.7); frames 21 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.2, TextLayout:initLayout 0.9
M type@x-st@r3-3: worst 19.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 37 (4 with >= 3 ms); entry frame 19.7 + next 0.3 (from the entry: 19.7, 0.3, 0.8, 0.4); frames 69 ms, main thread 91 ms; marks scr=8 bar=8 sin=8 sug=4 item=73 row=73 fresh=18 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.9, Compose:recompose 4.6, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.7, AndroidOwner:draw 1.3, TextLayout:initLayout 1.2
  after type 'мария' (x-st): 44 results
M clear@x-st@r3-3: worst 16.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 16.0 + next 1.1 (from the entry: 16.0, 1.1, 0.8, 0.8); frames 27 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 5.3, AndroidOwner:measureAndLayout 5.2, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.0, TextLayout:initLayout 0.9
M typef@x-st@r3: worst 5.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 40 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 39 ms, main thread 59 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Recomposer:recompose 3.3, Compose:recompose 1.0
  after fast type (x-st):  results
M clearf@x-st@r3: worst 13.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 13.4 + next 0.2 (from the entry: 13.4, 0.2, 0.3, 0.3); frames 19 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 7.1, Compose:recompose 2.1, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 0.9, Compose:applyChanges 0.9, TextLayout:initLayout 0.8
M type@x-hp+st@r3-1: worst 23.9 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 38 (10 with >= 3 ms); entry frame 23.9 + next 0.5 (from the entry: 23.9, 0.5, 4.6, 1.1); frames 103 ms, main thread 124 ms; marks scr=10 bar=10 sin=10 sug=8 item=66 row=66 fresh=22 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.5, AndroidOwner:measureAndLayout 6.0, TextLayout:initLayout 5.3, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.9, AndroidOwner:draw 1.3
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r3-1: worst 10.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 10.9 + next 0.3 (from the entry: 10.9, 0.3, 0.3, 0.3); frames 17 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.0, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.1, AndroidOwner:draw 1.0
M type@x-hp+st@r3-2: worst 18.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 38 (4 with >= 3 ms); entry frame 15.8 + next 0.3 (from the entry: 15.8, 0.3, 0.3, 0.3); frames 58 ms, main thread 76 ms; marks scr=8 bar=8 sin=8 sug=4 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.3, TextLayout:initLayout 3.2, TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.1, Compose:unobserve 2.1
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r3-2: worst 24.3 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 24.3 + next 1.0 (from the entry: 24.3, 1.0, 0.9, 0.8); frames 34 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 10.4, Compose:recompose 6.0, Compose:applyChanges 2.1, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.5, TextLayout:initLayout 1.2
M type@x-hp+st@r3-3: worst 19.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 34 (7 with >= 3 ms); entry frame 19.5 + next 0.5 (from the entry: 19.5, 0.5, 0.4, 1.9); frames 79 ms, main thread 110 ms; marks scr=8 bar=8 sin=8 sug=5 item=63 row=63 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.4, AndroidOwner:measureAndLayout 5.1, Compose:applyChanges 5.0, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 0.9, AndroidOwner:draw 0.9
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r3-3: worst 17.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 17.5 + next 4.0 (from the entry: 17.5, 4.0, 0.9, 0.8); frames 31 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 5.1, TextStringSimpleNode::measure 4.2, Compose:applyChanges 3.6, Compose:recompose 2.1, AndroidOwner:draw 0.9, TextLayout:initLayout 0.8
M typef@x-hp+st@r3: worst 5.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 44 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 37 ms, main thread 56 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.0
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r3: worst 15.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 15.8 + next 0.2 (from the entry: 15.8, 0.2, 0.2, 0.3); frames 21 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 7.1, Compose:recompose 3.6, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.1, AndroidOwner:draw 1.0, Compose:applyChanges 1.0
M type@x-hp+st+sx@r3-1: worst 34.2 ms CPU (rows composed in it 7); frames >16 4, >25 2, >30 2 of 41 (9 with >= 3 ms); entry frame 21.3 + next 0.3 (from the entry: 21.3, 0.3, 5.2, 0.4); frames 146 ms, main thread 175 ms; marks scr=10 bar=10 sin=10 sug=7 item=66 row=66 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.7, Compose:applyChanges 10.2, TextLayout:initLayout 4.7, Compose:recompose 3.6, TextStringSimpleNode::measure 2.7, AndroidOwner:draw 1.2
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r3-1: worst 17.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 17.8 + next 2.4 (from the entry: 17.8, 2.4, 0.3, 0.5); frames 26 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 5.4, AndroidOwner:measureAndLayout 4.2, Compose:applyChanges 4.2, AndroidOwner:draw 1.4, TextStringSimpleNode::measure 1.1, TextLayout:initLayout 0.8
M type@x-hp+st+sx@r3-2: worst 24.4 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 36 (4 with >= 3 ms); entry frame 11.5 + next 0.3 (from the entry: 11.5, 0.3, 0.3, 0.3); frames 64 ms, main thread 91 ms; marks scr=9 bar=9 sin=9 sug=6 item=58 row=58 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7, AndroidOwner:measureAndLayout 5.6, Compose:applyChanges 4.7, TextLayout:initLayout 4.0, TextStringSimpleNode::measure 1.9, AndroidOwner:draw 1.1
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r3-2: worst 11.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 11.2 + next 0.6 (from the entry: 11.2, 0.6, 0.3, 0.4); frames 21 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.8, Compose:recompose 2.4, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.5, AndroidOwner:draw 1.2, TextLayout:initLayout 0.9
M type@x-hp+st+sx@r3-3: worst 21.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 36 (6 with >= 3 ms); entry frame 21.1 + next 0.7 (from the entry: 21.1, 0.7, 0.4, 0.4); frames 72 ms, main thread 94 ms; marks scr=8 bar=8 sin=8 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.6, Compose:recompose 5.8, Compose:applyChanges 2.7, TextStringSimpleNode::measure 1.9, AndroidOwner:draw 1.2, TextLayout:initLayout 1.1
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r3-3: worst 21.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 21.1 + next 0.3 (from the entry: 21.1, 0.3, 0.3, 0.3); frames 30 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 5.1, Compose:recompose 4.6, TextStringSimpleNode::measure 4.3, Compose:onForgotten 3.3, Compose:applyChanges 1.5, AndroidOwner:draw 1.0
M typef@x-hp+st+sx@r3: worst 6.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 44 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 46 ms, main thread 65 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:onForgotten 3.6, Compose:recompose 1.0, Compose:applyChanges 0.5
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r3: worst 17.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 17.6 + next 0.3 (from the entry: 17.6, 0.3, 0.4, 0.4); frames 24 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 5.3, AndroidOwner:measureAndLayout 3.6, TextLayout:initLayout 3.0, AndroidOwner:draw 2.1, TextStringSimpleNode::measure 1.5, Compose:applyChanges 1.3
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-hp+st+sx@r4-1: worst 21.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 39 (9 with >= 3 ms); entry frame 21.7 + next 0.3 (from the entry: 21.7, 0.3, 0.3, 5.7); frames 113 ms, main thread 153 ms; marks scr=10 bar=10 sin=10 sug=6 item=67 row=67 fresh=29 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 6.0, AndroidOwner:measureAndLayout 5.4, Compose:recompose 4.1, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.5, TextLayout:initLayout 1.3
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r4-1: worst 9.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 9.4 + next 0.3 (from the entry: 9.4, 0.3, 0.3, 0.3); frames 16 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.0, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 0.9, AndroidOwner:draw 0.9
M type@x-hp+st+sx@r4-2: worst 31.3 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 34 (5 with >= 3 ms); entry frame 12.1 + next 0.3 (from the entry: 12.1, 0.3, 0.3, 10.8); frames 78 ms, main thread 101 ms; marks scr=8 bar=8 sin=8 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.9, Compose:applyChanges 7.1, Compose:recompose 6.2, animation 3.1, AndroidOwner:draw 2.6, TextStringSimpleNode::measure 2.2
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r4-2: worst 18.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 18.7 + next 0.3 (from the entry: 18.7, 0.3, 0.4, 0.3); frames 27 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 6.1, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 3.3, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.4, TextLayout:initLayout 1.0
M type@x-hp+st+sx@r4-3: worst 21.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 38 (6 with >= 3 ms); entry frame 21.6 + next 0.3 (from the entry: 21.6, 0.3, 0.7, 0.4); frames 80 ms, main thread 105 ms; marks scr=9 bar=9 sin=9 sug=5 item=72 row=72 fresh=19 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.7, AndroidOwner:draw 4.1, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.6, Compose:applyChanges 1.4, TextLayout:initLayout 1.2
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r4-3: worst 19.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 19.2 + next 0.3 (from the entry: 19.2, 0.3, 0.3, 0.3); frames 28 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 4.9, Compose:applyChanges 4.6, TextStringSimpleNode::measure 4.2, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.9, TextLayout:initLayout 0.9
M typef@x-hp+st+sx@r4: worst 5.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 46 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 41 ms, main thread 71 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:onForgotten 3.5, Compose:recompose 0.7
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r4: worst 18.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 18.8 + next 0.3 (from the entry: 18.8, 0.3, 0.3, 0.3); frames 25 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 5.5, AndroidOwner:measureAndLayout 5.0, AndroidOwner:draw 4.2, TextStringSimpleNode::measure 1.3, Recomposer:recompose 1.0, TextLayout:initLayout 0.9
M type@x-hp+st@r4-1: worst 32.1 ms CPU (rows composed in it 6); frames >16 4, >25 2, >30 2 of 38 (12 with >= 3 ms); entry frame 23.2 + next 0.4 (from the entry: 23.2, 0.4, 3.1, 0.5); frames 161 ms, main thread 191 ms; marks scr=10 bar=10 sin=10 sug=6 item=68 row=68 fresh=29 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.2, Compose:applyChanges 5.5, AndroidOwner:draw 5.2, TextStringSimpleNode::measure 5.1, TextLayout:initLayout 4.1, AndroidOwner:measureAndLayout 2.2
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r4-1: worst 25.9 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 17 (1 with >= 3 ms); entry frame 25.9 + next 0.3 (from the entry: 25.9, 0.3, 0.4, 0.3); frames 33 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 6.4, AndroidOwner:measureAndLayout 5.5, Compose:applyChanges 5.1, AndroidOwner:draw 4.7, TextStringSimpleNode::measure 1.9, TextLayout:initLayout 1.3
M type@x-hp+st@r4-2: worst 30.5 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 34 (6 with >= 3 ms); entry frame 14.1 + next 0.3 (from the entry: 14.1, 0.3, 0.4, 5.1); frames 76 ms, main thread 105 ms; marks scr=8 bar=8 sin=8 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.5, TextStringSimpleNode::measure 6.0, Compose:recompose 5.8, Recomposer:recompose 3.3, AndroidOwner:draw 2.2, Compose:applyChanges 2.0
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r4-2: worst 27.9 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 18 (2 with >= 3 ms); entry frame 27.9 + next 1.3 (from the entry: 27.9, 1.3, 2.9, 0.8); frames 43 ms, main thread 53 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 9.4, TextLayout:initLayout 7.3, Compose:applyChanges 4.6, Compose:recompose 3.0, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.1
M type@x-hp+st@r4-3: worst 34.5 ms CPU (rows composed in it 6); frames >16 2, >25 1, >30 1 of 34 (7 with >= 3 ms); entry frame 19.0 + next 0.5 (from the entry: 19.0, 0.5, 0.3, 4.5); frames 106 ms, main thread 131 ms; marks scr=9 bar=9 sin=9 sug=6 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 14.9, AndroidOwner:measureAndLayout 6.8, TextStringSimpleNode::measure 6.7, Compose:applyChanges 2.2, AndroidOwner:draw 1.2, TextLayout:initLayout 1.1
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r4-3: worst 18.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 18.8 + next 1.1 (from the entry: 18.8, 1.1, 1.0, 0.7); frames 32 ms, main thread 41 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: TextLayout:initLayout 6.2, AndroidOwner:measureAndLayout 3.5, TextStringSimpleNode::measure 3.1, Compose:recompose 2.5, Compose:applyChanges 1.6, AndroidOwner:draw 1.0
M typef@x-hp+st@r4: worst 7.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 44 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 45 ms, main thread 68 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:onForgotten 3.8, Compose:recompose 1.2, Compose:applyChanges 0.7
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r4: worst 13.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 13.3 + next 0.3 (from the entry: 13.3, 0.3, 3.4, 0.4); frames 23 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 3.4, TextLayout:initLayout 2.9, Compose:recompose 2.3, AndroidOwner:draw 1.7, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.1
M type@x-st@r4-1: worst 28.7 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 42 (6 with >= 3 ms); entry frame 23.7 + next 0.3 (from the entry: 23.7, 0.3, 0.3, 0.3); frames 109 ms, main thread 136 ms; marks scr=10 bar=10 sin=10 sug=4 item=70 row=70 fresh=20 [no input slice: from the trace start]
  worst frame self: TextLayout:initLayout 7.3, AndroidOwner:measureAndLayout 6.3, TextStringSimpleNode::measure 5.9, Compose:recompose 3.8, Compose:applyChanges 1.9, AndroidOwner:draw 1.4
  after type 'приказ' (x-st): 250 results
M clear@x-st@r4-1: worst 18.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 18.9 + next 0.3 (from the entry: 18.9, 0.3, 0.3, 0.3); frames 25 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 7.5, AndroidOwner:measureAndLayout 5.0, Compose:recompose 2.3, Compose:applyChanges 1.5, AndroidOwner:draw 1.0, TextLayout:initLayout 0.9
M type@x-st@r4-2: worst 38.5 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 36 (3 with >= 3 ms); entry frame 15.8 + next 0.3 (from the entry: 15.8, 0.3, 0.3, 0.3); frames 80 ms, main thread 102 ms; marks scr=9 bar=9 sin=9 sug=6 item=61 row=61 fresh=15 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 11.2, Compose:recompose 7.0, Compose:applyChanges 5.3, AndroidOwner:draw 5.1, TextLayout:initLayout 4.2, TextStringSimpleNode::measure 2.9
  after type 'любов' (x-st): 196 results
M clear@x-st@r4-2: worst 24.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 24.9 + next 0.4 (from the entry: 24.9, 0.4, 0.3, 0.3); frames 35 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 8.4, AndroidOwner:measureAndLayout 7.1, AndroidOwner:draw 4.5, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.2, TextLayout:initLayout 0.9
M type@x-st@r4-3: worst 12.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 33 (7 with >= 3 ms); entry frame 12.4 + next 1.0 (from the entry: 12.4, 1.0, 0.3, 6.8); frames 76 ms, main thread 111 ms; marks scr=8 bar=8 sin=8 sug=5 item=63 row=63 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 2.9, Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.2, TextLayout:initLayout 1.1
  after type 'мария' (x-st): 44 results
M clear@x-st@r4-3: worst 18.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 18.9 + next 0.6 (from the entry: 18.9, 0.6, 0.3, 0.3); frames 29 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 5.2, AndroidOwner:measureAndLayout 5.0, Compose:recompose 4.3, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1, TextLayout:initLayout 0.8
M typef@x-st@r4: worst 5.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 43 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 41 ms, main thread 61 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 1.6
  after fast type (x-st):  results
M clearf@x-st@r4: worst 12.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 12.2 + next 0.3 (from the entry: 12.2, 0.3, 0.4, 0.3); frames 20 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 4.3, AndroidOwner:measureAndLayout 2.2, Compose:recompose 2.2, AndroidOwner:draw 1.1, Compose:applyChanges 1.0, TextLayout:initLayout 0.9
M type@x-hp@r4-1: worst 22.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 39 (8 with >= 3 ms); entry frame 11.7 + next 0.3 (from the entry: 11.7, 0.3, 0.3, 0.3); frames 102 ms, main thread 131 ms; marks scr=10 bar=10 sin=10 chip=30 sug=6 item=68 row=68 fresh=24 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.1, AndroidOwner:measureAndLayout 6.7, Compose:recompose 2.9, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.3, TextLayout:initLayout 0.7
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r4-1: worst 9.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 9.2 + next 0.3 (from the entry: 9.2, 0.3, 0.4, 0.3); frames 16 ms, main thread 25 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.9, TextLayout:initLayout 0.9
M type@x-hp@r4-2: worst 20.3 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 35 (7 with >= 3 ms); entry frame 12.8 + next 0.3 (from the entry: 12.8, 0.3, 0.6, 2.9); frames 74 ms, main thread 99 ms; marks scr=10 bar=10 sin=10 chip=25 sug=7 item=65 row=65 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.7, TextStringSimpleNode::measure 4.1, Compose:recompose 3.4, Compose:applyChanges 2.8, AndroidOwner:draw 1.4, TextLayout:initLayout 1.0
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r4-2: worst 29.0 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 18 (3 with >= 3 ms); entry frame 29.0 + next 4.2 (from the entry: 29.0, 4.2, 1.0, 0.7); frames 44 ms, main thread 58 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 9.6, AndroidOwner:measureAndLayout 8.3, Compose:applyChanges 4.2, postAndWait 3.1, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.0
M type@x-hp@r4-3: worst 26.0 ms CPU (rows composed in it 14); frames >16 3, >25 1, >30 0 of 35 (8 with >= 3 ms); entry frame 11.8 + next 0.6 (from the entry: 11.8, 0.6, 0.5, 4.5); frames 104 ms, main thread 126 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=82 row=82 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 5.9, Compose:recompose 4.9, AndroidOwner:draw 4.2, Compose:onForgotten 3.9, AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 1.7
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r4-3: worst 10.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 10.6 + next 1.0 (from the entry: 10.6, 1.0, 1.2, 0.7); frames 24 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.3, Compose:recompose 2.2, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 0.9, TextLayout:initLayout 0.9
M typef@x-hp@r4: worst 11.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 42 (7 with >= 3 ms); entry frame 11.6 + next 3.5 (from the entry: 11.6, 3.5, 0.4, 0.3); frames 58 ms, main thread 79 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.1, TextLayout:initLayout 0.8
  after fast type (x-hp):  results
M clearf@x-hp@r4: worst 13.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 19 (1 with >= 3 ms); entry frame 13.6 + next 0.6 (from the entry: 13.6, 0.6, 0.4, 0.3); frames 21 ms, main thread 30 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextLayout:initLayout 4.8, AndroidOwner:measureAndLayout 3.6, Compose:recompose 2.1, TextStringSimpleNode::measure 1.1, Compose:applyChanges 0.8, AndroidOwner:draw 0.7
M type@x@r4-1: worst 24.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 38 (10 with >= 3 ms); entry frame 13.6 + next 5.7 (from the entry: 13.6, 5.7, 0.5, 0.3); frames 100 ms, main thread 129 ms; marks scr=10 bar=10 sin=10 chip=30 sug=6 item=68 row=68 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.0, Compose:applyChanges 5.7, AndroidOwner:measureAndLayout 5.4, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.2, TextLayout:initLayout 1.1
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 7.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 22 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.7, TextLayout:initLayout 0.6
M type@x@r4-2: worst 25.5 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 35 (7 with >= 3 ms); entry frame 20.7 + next 0.3 (from the entry: 20.7, 0.3, 0.3, 2.4); frames 90 ms, main thread 114 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=59 row=59 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.6, TextStringSimpleNode::measure 5.1, Compose:applyChanges 4.9, TextLayout:initLayout 4.1, Compose:recompose 2.8, AndroidOwner:draw 1.1
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 16.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 16.0 + next 1.1 (from the entry: 16.0, 1.1, 0.9, 0.9); frames 28 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 5.5, AndroidOwner:measureAndLayout 4.1, Compose:recompose 2.2, Compose:applyChanges 1.5, AndroidOwner:draw 1.0, TextLayout:initLayout 0.8
M type@x@r4-3: worst 14.9 ms CPU (rows composed in it 8); frames >16 0, >25 0, >30 0 of 35 (9 with >= 3 ms); entry frame 14.9 + next 0.8 (from the entry: 14.9, 0.8, 8.9, 10.8); frames 85 ms, main thread 116 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=83 row=83 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7, AndroidOwner:measureAndLayout 4.4, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.7, TextLayout:initLayout 0.5
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 34.5 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 18 (2 with >= 3 ms); entry frame 34.5 + next 0.5 (from the entry: 34.5, 0.5, 0.3, 0.3); frames 45 ms, main thread 54 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 17.5, AndroidOwner:draw 7.9, Record View#draw() 2.2, Compose:recompose 2.2, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.2
M typef@x@r4: worst 7.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 41 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 53 ms, main thread 73 ms; marks scr=9 bar=9 sin=9 chip=40 item=56 row=56 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.5
  after fast type (x):  results
M clearf@x@r4: worst 17.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 17.9 + next 0.3 (from the entry: 17.9, 0.3, 0.3, 0.3); frames 25 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 5.2, TextStringSimpleNode::measure 4.2, Compose:applyChanges 4.0, Compose:recompose 2.1, AndroidOwner:draw 1.0, TextLayout:initLayout 0.9
M type@base@r4-1: worst 24.5 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 32 (8 with >= 3 ms); entry frame 20.3 + next 0.2 (from the entry: 20.3, 0.2, 2.5, 0.4); frames 114 ms, main thread 139 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.4, AndroidOwner:measureAndLayout 5.1, AndroidOwner:draw 4.2, TextLayout:initLayout 3.4, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.2
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 19.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (1 with >= 3 ms); entry frame 19.1 + next 0.3 (from the entry: 19.1, 0.3, 0.3, 0.3); frames 26 ms, main thread 36 ms; marks 
  worst frame self: Compose:recompose 4.9, Compose:applyChanges 4.5, TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 2.2, AndroidOwner:draw 1.8, TextLayout:initLayout 0.9
M type@base@r4-2: worst 28.3 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 31 (7 with >= 3 ms); entry frame 17.8 + next 0.2 (from the entry: 17.8, 0.2, 0.4, 0.4); frames 80 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.3, AndroidOwner:measureAndLayout 6.0, Compose:applyChanges 4.9, TextLayout:initLayout 4.1, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.2
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 30.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 30.3 + next 3.3 (from the entry: 30.3, 3.3, 0.9, 1.2); frames 44 ms, main thread 52 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 14.4, AndroidOwner:draw 6.2, Compose:applyChanges 4.8, Compose:recompose 2.2, TextStringSimpleNode::measure 1.2, TextLayout:initLayout 0.8
M type@base@r4-3: worst 20.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 29 (5 with >= 3 ms); entry frame 11.6 + next 0.3 (from the entry: 11.6, 0.3, 0.8, 2.7); frames 75 ms, main thread 96 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.4, Compose:applyChanges 4.4, AndroidOwner:draw 3.0, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.1, TextLayout:initLayout 0.7
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 9.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 9.4 + next 1.1 (from the entry: 9.4, 1.1, 1.0, 1.3); frames 20 ms, main thread 28 ms; marks 
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.0, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.9, TextLayout:initLayout 0.8
M typef@base@r4: worst 5.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 42 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 36 ms, main thread 61 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.5, animation 0.7, AndroidOwner:measureAndLayout 0.5
  after fast type (base):  results
M clearf@base@r4: worst 15.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 15.2 + next 0.2 (from the entry: 15.2, 0.2, 0.2, 0.3); frames 23 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 6.0, AndroidOwner:draw 4.1, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.1, Compose:applyChanges 0.9, TextLayout:initLayout 0.8
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 12 | 26.1 / 25.7 / 41.4 | 19.0 | 0.3 | 8 | 2 | 83 (70–116) | 107 (97–146) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 12 | 24.1 / 22.9 / 31.8 | 14.6 | 0.3 | 5 | 3 | 97 (86–119) | 129 (114–148) | 9 / 9 / 9 / 25 / 6 / 64 / 64 / 20
type | x-hp | 12 | 24.3 / 26.7 / 59.5 | 13.4 | 0.3 | 7 | 2 | 103 (76–115) | 129 (106–142) | 9 / 9 / 9 / 25 / 6 / 73 / 73 / 20
type | x-hp+st | 12 | 24.2 / 25.2 / 34.5 | 18.9 | 0.5 | 6 | 4 | 90 (67–102) | 115 (99–124) | 8 / 8 / 8 / 0 / 5 / 67 / 67 / 20
type | x-hp+st+sx | 12 | 21.6 / 23.3 / 34.2 | 21.1 | 0.3 | 6 | 3 | 79 (72–112) | 114 (96–141) | 9 / 9 / 9 / 0 / 5 / 66 / 66 / 19
type | x-st | 12 | 21.6 / 22.6 / 38.5 | 18.8 | 0.3 | 4 | 1 | 84 (67–105) | 111 (92–132) | 9 / 9 / 9 / 0 / 6 / 67 / 67 / 20
clear | base | 12 | 21.6 / 20.8 / 30.3 | 21.6 | 0.9 | 2 | 1 | 33 (25–36) | 41 (34–44) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 12 | 15.8 / 18.8 / 34.5 | 15.8 | 0.7 | 3 | 2 | 28 (23–38) | 39 (34–52) | 2 / 2 / 2 / 5 / 2 / 14 / 14 / 8
clear | x-hp | 12 | 20.9 / 20.2 / 37.2 | 20.9 | 1.0 | 2 | 1 | 32 (24–40) | 43 (34–54) | 2 / 2 / 2 / 5 / 2 / 14 / 14 / 8
clear | x-hp+st | 12 | 20.0 / 19.8 / 30.1 | 20.0 | 1.0 | 3 | 1 | 31 (25–35) | 41 (35–47) | 2 / 2 / 2 / 0 / 2 / 14 / 14 / 8
clear | x-hp+st+sx | 12 | 18.2 / 17.2 / 23.7 | 18.2 | 0.3 | 0 | 0 | 27 (22–30) | 38 (33–43) | 2 / 2 / 2 / 0 / 1 / 14 / 14 / 8
clear | x-st | 12 | 20.9 / 20.4 / 29.8 | 20.9 | 0.8 | 2 | 0 | 29 (23–36) | 40 (33–45) | 2 / 2 / 2 / 0 / 2 / 14 / 14 / 8
typef | base | 4 | 7.1 / 8.6 / 14.7 | 4.2 | 0.1 | 0 | 0 | 44 (38–55) | 68 (61–78) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 4 | 8.4 / 8.1 / 9.5 | 4.5 | 0.1 | 0 | 0 | 54 (53–60) | 80 (74–87) | 8 / 8 / 8 / 35 / 0 / 49 / 49 / 0
typef | x-hp | 4 | 9.4 / 11.7 / 21.9 | 5.8 | 0.9 | 0 | 0 | 56 (48–68) | 80 (74–89) | 8 / 8 / 8 / 35 / 0 / 49 / 49 / 4
typef | x-hp+st | 4 | 7.5 / 8.1 / 12.2 | 0.0 | 0.0 | 0 | 0 | 46 (39–69) | 70 (59–95) | 8 / 8 / 8 / 0 / 0 / 52 / 52 / 0
typef | x-hp+st+sx | 4 | 8.2 / 10.4 / 19.5 | 4.2 | 1.2 | 0 | 0 | 51 (42–57) | 73 (67–76) | 8 / 8 / 8 / 0 / 0 / 52 / 52 / 0
typef | x-st | 4 | 5.8 / 6.4 / 9.0 | 0.0 | 0.0 | 0 | 0 | 41 (39–53) | 64 (59–77) | 8 / 8 / 8 / 0 / 0 / 49 / 49 / 0
clearf | base | 4 | 11.7 / 11.7 / 15.2 | 11.7 | 0.3 | 0 | 0 | 19 (15–23) | 29 (25–32) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 4 | 13.5 / 15.1 / 25.1 | 13.5 | 0.3 | 1 | 0 | 20 (16–31) | 30 (25–41) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-hp | 4 | 15.4 / 15.9 / 22.0 | 15.4 | 0.3 | 0 | 0 | 23 (21–28) | 33 (30–37) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-hp+st | 4 | 11.2 / 11.7 / 15.8 | 11.2 | 0.3 | 0 | 0 | 20 (16–23) | 28 (26–33) | 2 / 2 / 2 / 0 / 0 / 7 / 7 / 7
clearf | x-hp+st+sx | 4 | 17.1 / 16.3 / 18.8 | 17.1 | 0.3 | 0 | 0 | 25 (24–26) | 36 (34–37) | 2 / 2 / 2 / 0 / 0 / 7 / 7 / 7
clearf | x-st | 4 | 15.4 / 15.6 / 19.3 | 15.4 | 0.2 | 0 | 0 | 22 (19–27) | 34 (28–41) | 2 / 2 / 2 / 0 / 0 / 7 / 7 / 7
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 41
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5968', '8104', '8821', '9593', '10056', '10552', '11055', '11512', '11995', '12497', '12961', '13403', '14754', '15197', '15632', '16107', '16555', '17013', '17457', '17905', '18343', '18776']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 68
   skipped-frames events=68 max=109 total=3747
== Davey: 94
   davey events=94 max=2584ms median=1334ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## yc36x

```
part yc36x; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp2.patch, DEBUG ONLY: variants behind launch flags) size 4703206 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp2.patch, DEBUG ONLY: variants behind launch flags) size 4703206 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 7763 64-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 5591 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~MCjv8zVutbS927EEmBPBjA==/org.chyavorec.app-sXO9k0cPfqcvQNg31OPuhg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~5j-EIOdhHQz0G5peq0I-Ww==/org.chyavorec.app.b-HfINgZENiNeZmRE3bAwMBw==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3954 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~5j-EIOdhHQz0G5peq0I-Ww==/org.chyavorec.app.b-HfINgZENiNeZmRE3bAwMBw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~ebZCjNYsUeNVUBeF1Os3mQ==/org.pc.helper-OnJGWfO2i1K34mmyL3kmpg==/base.apk| x86_64: [status=run-from-apk] [reason=unknown] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 25.2 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 40 (14 with >= 3 ms); entry frame 17.1 + next 0.4 (from the entry: 17.1, 0.4, 0.3, 3.7); frames 176 ms, main thread 124 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.9, Compose:recompose 4.7, TextStringSimpleNode::measure 4.3, AndroidOwner:draw 2.7, Compose:applyChanges 2.6, Constructing StaticLayout 2.6
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 15.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 15.3 + next 0.5 (from the entry: 15.3, 0.5, 0.3, 0.6); frames 25 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.9, TextStringSimpleNode::measure 2.7, AndroidOwner:measureAndLayout 2.7, AndroidOwner:draw 2.0, Constructing StaticLayout 1.9, Compose:applyChanges 1.8
M type@base@r1-2: worst 29.4 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 39 (12 with >= 3 ms); entry frame 17.9 + next 3.5 (from the entry: 17.9, 3.5, 3.4, 3.7); frames 124 ms, main thread 92 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.8, AndroidOwner:measureAndLayout 4.5, Constructing StaticLayout 4.4, Compose:recompose 4.2, Compose:applyChanges 2.4, AndroidOwner:draw 2.3
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 24.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 24.9 + next 24.8 (from the entry: 24.9, 24.8, 1.4, 1.3); frames 68 ms, main thread 46 ms; marks 
  worst frame self: TextStringSimpleNode::measure 7.8, Compose:recompose 5.6, AndroidOwner:draw 3.7, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 1.8, Constructing StaticLayout 1.8
M type@base@r1-3: worst 32.7 ms CPU (rows composed in it 0); frames >16 4, >25 4, >30 2 of 41 (14 with >= 3 ms); entry frame 15.4 + next 0.2 (from the entry: 15.4, 0.2, 1.8, 1.7); frames 209 ms, main thread 142 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 11.2, AndroidOwner:draw 4.9, TextStringSimpleNode::measure 4.8, TextLayout:initLayout 3.6, Compose:recompose 3.2, Compose:applyChanges 2.0
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 13.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (5 with >= 3 ms); entry frame 13.6 + next 13.5 (from the entry: 13.6, 13.5, 1.5, 1.4); frames 51 ms, main thread 37 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.6, Compose:recompose 2.5, TextStringSimpleNode::measure 2.3, Constructing StaticLayout 1.7, Compose:applyChanges 1.7, AndroidOwner:draw 1.5
M typef@base@r1: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 47 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 62 ms, main thread 58 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.6, Compose:recompose 1.4
  after fast type (base):  results
M clearf@base@r1: worst 11.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 11.0 + next 0.2 (from the entry: 11.0, 0.2, 0.3, 0.4); frames 20 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4, Compose:applyChanges 1.0
M type@x@r1-1: worst 25.4 ms CPU (rows composed in it 7); frames >16 4, >25 2, >30 0 of 53 (13 with >= 3 ms); entry frame 12.9 + next 0.7 (from the entry: 12.9, 0.7, 0.7, 0.0); frames 199 ms, main thread 138 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=53 row=53 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.4, AndroidOwner:measureAndLayout 5.5, Compose:recompose 4.4, Constructing StaticLayout 2.6, AndroidOwner:draw 2.3, Compose:applyChanges 2.1
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 12.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 12.9 + next 0.6 (from the entry: 12.9, 0.6, 0.5, 0.4); frames 24 ms, main thread 30 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.7, TextStringSimpleNode::measure 2.5, AndroidOwner:measureAndLayout 2.2, Constructing StaticLayout 1.6, Compose:applyChanges 1.5, AndroidOwner:draw 1.3
M type@x@r1-2: worst 20.9 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 45 (10 with >= 3 ms); entry frame 13.2 + next 0.3 (from the entry: 13.2, 0.3, 0.4, 0.3); frames 105 ms, main thread 87 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.3, Compose:recompose 4.0, AndroidOwner:measureAndLayout 3.6, AndroidOwner:draw 2.4, Compose:applyChanges 2.3, Constructing StaticLayout 2.3
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 14.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 14.3 + next 14.1 (from the entry: 14.3, 14.1, 1.3, 1.2); frames 47 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.2, TextStringSimpleNode::measure 2.3, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 2.0, AndroidOwner:draw 1.5, Constructing StaticLayout 1.3
M type@x@r1-3: worst 18.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 47 (14 with >= 3 ms); entry frame 18.5 + next 0.5 (from the entry: 18.5, 0.5, 0.4, 3.8); frames 132 ms, main thread 98 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=61 row=61 fresh=19 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.9, Compose:recompose 3.1, AndroidOwner:measureAndLayout 3.0, AndroidOwner:draw 2.5, Constructing StaticLayout 2.3, Compose:applyChanges 2.2
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 15.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 15.8 + next 15.7 (from the entry: 15.8, 15.7, 1.5, 1.5); frames 48 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.4, AndroidOwner:draw 2.7, AndroidOwner:measureAndLayout 2.7, Compose:recompose 2.3, Compose:applyChanges 1.8, Constructing StaticLayout 1.6
M typef@x@r1: worst 16.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 55 (8 with >= 3 ms); entry frame 16.6 + next 1.1 (from the entry: 16.6, 1.1, 1.0, 13.9); frames 104 ms, main thread 86 ms; marks scr=7 bar=7 sin=7 chip=30 sug=3 item=42 row=42 fresh=12 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.1, Compose:recompose 3.1, TextStringSimpleNode::measure 2.9, AndroidOwner:draw 2.5, Compose:applyChanges 2.0, Constructing StaticLayout 1.8
  after fast type (x):  results
M clearf@x@r1: worst 18.8 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 18.8 + next 18.7 (from the entry: 18.8, 18.7, 0.4, 0.4); frames 47 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:draw 5.0, AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 3.1, Compose:recompose 2.7, Constructing StaticLayout 2.0, Compose:applyChanges 1.1
M type@x-hp@r1-1: worst 21.3 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 54 (15 with >= 3 ms); entry frame 21.3 + next 1.0 (from the entry: 21.3, 1.0, 1.2, 1.1); frames 185 ms, main thread 137 ms; marks scr=9 bar=9 sin=9 chip=30 sug=7 item=59 row=59 fresh=23 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.4, Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.8, AndroidOwner:draw 2.7, Constructing StaticLayout 2.6, Compose:applyChanges 1.9
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r1-1: worst 13.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 13.4 + next 0.7 (from the entry: 13.4, 0.7, 0.5, 0.5); frames 25 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.6, TextStringSimpleNode::measure 2.3, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 2.0, Constructing StaticLayout 1.6, AndroidOwner:draw 1.4
M type@x-hp@r1-2: worst 23.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 44 (9 with >= 3 ms); entry frame 23.9 + next 1.0 (from the entry: 23.9, 1.0, 1.1, 1.1); frames 88 ms, main thread 85 ms; marks scr=8 bar=8 sin=8 chip=25 sug=6 item=52 row=52 fresh=8 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.0, Compose:applyChanges 6.0, AndroidOwner:measureAndLayout 3.3, Compose:recompose 3.2, Constructing StaticLayout 1.6, AndroidOwner:draw 1.5
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r1-2: worst 17.5 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 17.5 + next 17.4 (from the entry: 17.5, 17.4, 1.3, 1.2); frames 51 ms, main thread 41 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.1, Compose:recompose 3.1, AndroidOwner:measureAndLayout 3.0, Compose:applyChanges 2.2, AndroidOwner:draw 2.0, Constructing StaticLayout 1.9
M type@x-hp@r1-3: worst 29.2 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 45 (13 with >= 3 ms); entry frame 29.2 + next 1.0 (from the entry: 29.2, 1.0, 0.8, 5.3); frames 136 ms, main thread 116 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=70 row=70 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.3, TextStringSimpleNode::measure 6.3, AndroidOwner:measureAndLayout 3.5, Compose:onRemembered 2.7, AndroidOwner:draw 2.6, Constructing StaticLayout 1.9
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r1-3: worst 18.0 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 18.0 + next 17.8 (from the entry: 18.0, 17.8, 1.2, 1.1); frames 53 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.9, TextStringSimpleNode::measure 2.5, Compose:applyChanges 2.1, Compose:onPositionedCallbacks 2.1, AndroidOwner:draw 1.9
M typef@x-hp@r1: worst 30.4 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 50 (11 with >= 3 ms); entry frame 30.4 + next 30.3 (from the entry: 30.4, 30.3, 5.5, 5.4); frames 148 ms, main thread 103 ms; marks scr=8 bar=8 sin=8 chip=35 sug=4 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.7, TextStringSimpleNode::measure 7.3, AndroidOwner:measureAndLayout 5.2, Compose:applyChanges 3.8, AndroidOwner:draw 2.5, Constructing StaticLayout 2.0
  after fast type (x-hp):  results
M clearf@x-hp@r1: worst 29.2 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 24 (2 with >= 3 ms); entry frame 29.2 + next 0.5 (from the entry: 29.2, 0.5, 0.4, 0.4); frames 40 ms, main thread 50 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Constructing StaticLayout 6.7, Compose:recompose 6.2, TextStringSimpleNode::measure 6.1, AndroidOwner:measureAndLayout 5.9, AndroidOwner:draw 1.9, Compose:applyChanges 1.2
M type@x-st@r1-1: worst 20.9 ms CPU (rows composed in it 7); frames >16 4, >25 0, >30 0 of 52 (13 with >= 3 ms); entry frame 12.0 + next 0.5 (from the entry: 12.0, 0.5, 0.4, 0.5); frames 175 ms, main thread 118 ms; marks scr=8 bar=8 sin=8 sug=5 item=54 row=54 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.3, Compose:applyChanges 4.6, Constructing StaticLayout 4.2, Compose:recompose 2.5, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.1
  after type 'приказ' (x-st): 250 results
M clear@x-st@r1-1: worst 16.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 16.5 + next 0.5 (from the entry: 16.5, 0.5, 0.4, 0.4); frames 25 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 3.2, TextStringSimpleNode::measure 2.8, AndroidOwner:measureAndLayout 2.6, AndroidOwner:draw 2.1, Compose:applyChanges 2.0, Constructing StaticLayout 1.9
M type@x-st@r1-2: worst 27.5 ms CPU (rows composed in it 7); frames >16 3, >25 3, >30 0 of 43 (10 with >= 3 ms); entry frame 27.5 + next 0.5 (from the entry: 27.5, 0.5, 0.4, 2.8); frames 130 ms, main thread 104 ms; marks scr=8 bar=8 sin=8 sug=5 item=54 row=54 fresh=15 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.0, TextStringSimpleNode::measure 6.1, Constructing StaticLayout 5.3, Compose:recompose 2.9, AndroidOwner:draw 2.0, Compose:applyChanges 1.8
  after type 'любов' (x-st): 196 results
M clear@x-st@r1-2: worst 13.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 13.5 + next 13.4 (from the entry: 13.5, 13.4, 1.3, 1.2); frames 47 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.6, Compose:recompose 2.4, TextStringSimpleNode::measure 2.3, Compose:applyChanges 1.8, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4
M type@x-st@r1-3: worst 17.3 ms CPU (rows composed in it 8); frames >16 2, >25 0, >30 0 of 48 (11 with >= 3 ms); entry frame 14.6 + next 0.8 (from the entry: 14.6, 0.8, 0.7, 2.6); frames 151 ms, main thread 107 ms; marks scr=8 bar=8 sin=8 sug=5 item=63 row=63 fresh=20 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.1, AndroidOwner:draw 3.8, Compose:recompose 3.5, AndroidOwner:measureAndLayout 1.9, traversal 1.0, Compose:applyChanges 0.9
  after type 'мария' (x-st): 44 results
M clear@x-st@r1-3: worst 15.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (4 with >= 3 ms); entry frame 15.4 + next 15.3 (from the entry: 15.4, 15.3, 1.4, 1.3); frames 49 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 4.0, Compose:recompose 2.6, TextStringSimpleNode::measure 2.5, Compose:applyChanges 1.9, AndroidOwner:draw 1.4, Constructing StaticLayout 1.4
M typef@x-st@r1: worst 12.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 53 (4 with >= 3 ms); entry frame 12.5 + next 12.5 (from the entry: 12.5, 12.5, 2.1, 2.0); frames 77 ms, main thread 61 ms; marks scr=8 bar=8 sin=8 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.7, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4
  after fast type (x-st):  results
M clearf@x-st@r1: worst 11.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 11.3 + next 0.3 (from the entry: 11.3, 0.3, 0.4, 0.3); frames 20 ms, main thread 26 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 2.3, AndroidOwner:measureAndLayout 2.2, Compose:recompose 2.2, AndroidOwner:draw 1.5, Constructing StaticLayout 1.3, Compose:applyChanges 1.0
M type@x-hp+st@r1-1: worst 18.3 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 53 (6 with >= 3 ms); entry frame 16.1 + next 0.4 (from the entry: 16.1, 0.4, 0.4, 3.4); frames 74 ms, main thread 85 ms; marks scr=9 bar=9 sin=9 item=63 row=63 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.9, Compose:applyChanges 4.8, TextStringSimpleNode::measure 2.3, AndroidOwner:measureAndLayout 2.0, Constructing StaticLayout 1.2, AndroidOwner:draw 1.1
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r1-1: worst 25.7 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 20 (1 with >= 3 ms); entry frame 25.7 + next 0.5 (from the entry: 25.7, 0.5, 0.4, 2.7); frames 36 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 8.0, Compose:recompose 7.9, AndroidOwner:measureAndLayout 4.0, Compose:applyChanges 1.7, AndroidOwner:draw 1.5, Constructing StaticLayout 1.5
M type@x-hp+st@r1-2: worst 22.5 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 41 (10 with >= 3 ms); entry frame 16.9 + next 0.3 (from the entry: 16.9, 0.3, 0.4, 0.3); frames 109 ms, main thread 81 ms; marks scr=8 bar=8 sin=8 sug=5 item=54 row=54 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.6, AndroidOwner:measureAndLayout 4.1, Compose:recompose 3.9, AndroidOwner:draw 3.5, Compose:applyChanges 2.4, Constructing StaticLayout 2.2
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r1-2: worst 12.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 12.5 + next 12.4 (from the entry: 12.5, 12.4, 0.6, 0.5); frames 39 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.1, Compose:recompose 2.1, Compose:applyChanges 1.6, AndroidOwner:draw 1.4, Constructing StaticLayout 1.3
M type@x-hp+st@r1-3: worst 16.4 ms CPU (rows composed in it 6); frames >16 2, >25 0, >30 0 of 46 (11 with >= 3 ms); entry frame 14.1 + next 0.8 (from the entry: 14.1, 0.8, 0.7, 2.9); frames 130 ms, main thread 96 ms; marks scr=8 bar=8 sin=8 sug=5 item=63 row=63 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 3.9, Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 1.6, Constructing StaticLayout 1.3
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r1-3: worst 15.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (5 with >= 3 ms); entry frame 15.8 + next 15.7 (from the entry: 15.8, 15.7, 1.4, 1.2); frames 51 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.7, AndroidOwner:measureAndLayout 3.1, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 2.1, Compose:applyChanges 1.8, Constructing StaticLayout 1.4
M typef@x-hp+st@r1: worst 18.0 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 51 (10 with >= 3 ms); entry frame 18.0 + next 17.9 (from the entry: 18.0, 17.9, 2.0, 1.9); frames 99 ms, main thread 77 ms; marks scr=8 bar=8 sin=8 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.9, Compose:recompose 3.1, AndroidOwner:measureAndLayout 3.1, Constructing StaticLayout 2.4, AndroidOwner:draw 2.1, Compose:applyChanges 1.8
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r1: worst 14.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 14.1 + next 0.3 (from the entry: 14.1, 0.3, 0.4, 0.3); frames 24 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.7, Compose:recompose 2.6, Constructing StaticLayout 2.0, AndroidOwner:draw 1.9, Compose:applyChanges 1.2
M type@x-hp+st+sx@r1-1: worst 16.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 53 (8 with >= 3 ms); entry frame 16.8 + next 0.3 (from the entry: 16.8, 0.3, 0.6, 0.5); frames 78 ms, main thread 91 ms; marks scr=9 bar=9 sin=9 item=63 row=63 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.0, TextStringSimpleNode::measure 4.4, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.5, Compose:applyChanges 1.5, Constructing StaticLayout 1.5
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r1-1: worst 15.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 15.5 + next 0.7 (from the entry: 15.5, 0.7, 0.6, 0.5); frames 23 ms, main thread 30 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 3.3, AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 2.8, Compose:applyChanges 1.9, Constructing StaticLayout 1.6, AndroidOwner:draw 1.4
M type@x-hp+st+sx@r1-2: worst 20.8 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 44 (12 with >= 3 ms); entry frame 13.9 + next 0.4 (from the entry: 13.9, 0.4, 0.4, 3.1); frames 108 ms, main thread 91 ms; marks scr=7 bar=7 sin=7 sug=4 item=46 row=46 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.4, TextStringSimpleNode::measure 4.3, AndroidOwner:measureAndLayout 3.9, Compose:applyChanges 2.3, AndroidOwner:draw 2.1, Constructing StaticLayout 2.0
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r1-2: worst 27.0 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 22 (4 with >= 3 ms); entry frame 27.0 + next 26.9 (from the entry: 27.0, 26.9, 0.4, 0.3); frames 67 ms, main thread 47 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:applyChanges 11.9, AndroidOwner:draw 3.5, TextLayout:initLayout 2.9, Compose:recompose 2.5, TextStringSimpleNode::measure 2.0, AndroidOwner:measureAndLayout 2.0
M type@x-hp+st+sx@r1-3: worst 27.3 ms CPU (rows composed in it 6); frames >16 3, >25 2, >30 0 of 46 (12 with >= 3 ms); entry frame 24.8 + next 0.9 (from the entry: 24.8, 0.9, 0.8, 2.5); frames 179 ms, main thread 129 ms; marks scr=9 bar=9 sin=9 sug=6 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.8, Compose:applyChanges 5.6, Compose:recompose 4.8, TextStringSimpleNode::measure 1.9, animation 1.7, AndroidOwner:draw 1.5
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r1-3: worst 13.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (4 with >= 3 ms); entry frame 13.3 + next 13.2 (from the entry: 13.3, 13.2, 0.5, 0.4); frames 40 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.6, TextStringSimpleNode::measure 2.6, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.7, Constructing StaticLayout 1.5, AndroidOwner:draw 1.5
M typef@x-hp+st+sx@r1: worst 29.5 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 52 (10 with >= 3 ms); entry frame 29.5 + next 29.4 (from the entry: 29.5, 29.4, 4.8, 4.6); frames 136 ms, main thread 98 ms; marks scr=8 bar=8 sin=8 sug=4 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 9.1, AndroidOwner:measureAndLayout 4.9, TextStringSimpleNode::measure 4.2, Compose:recompose 3.8, AndroidOwner:draw 2.6, Constructing StaticLayout 2.6
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r1: worst 25.6 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 22 (1 with >= 3 ms); entry frame 25.6 + next 0.3 (from the entry: 25.6, 0.3, 0.3, 0.4); frames 34 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 5.8, Compose:recompose 5.3, Constructing StaticLayout 4.8, AndroidOwner:draw 4.4, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 1.2
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-hp+st+sx@r2-1: worst 31.6 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 1 of 54 (9 with >= 3 ms); entry frame 16.4 + next 0.5 (from the entry: 16.4, 0.5, 0.4, 0.6); frames 131 ms, main thread 118 ms; marks scr=9 bar=9 sin=9 sug=4 item=62 row=62 fresh=24 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 11.1, Compose:recompose 5.9, Constructing StaticLayout 4.9, AndroidOwner:measureAndLayout 3.3, AndroidOwner:draw 2.7, Compose:applyChanges 2.1
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r2-1: worst 25.8 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 22 (1 with >= 3 ms); entry frame 25.8 + next 0.4 (from the entry: 25.8, 0.4, 0.3, 0.4); frames 34 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 5.7, TextStringSimpleNode::measure 5.0, AndroidOwner:draw 4.8, Compose:applyChanges 4.0, Compose:recompose 3.1, Constructing StaticLayout 1.9
M type@x-hp+st+sx@r2-2: worst 38.4 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 44 (5 with >= 3 ms); entry frame 11.7 + next 2.3 (from the entry: 11.7, 2.3, 2.2, 0.4); frames 134 ms, main thread 93 ms; marks scr=9 bar=9 sin=9 sug=6 item=60 row=60 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.7, AndroidOwner:measureAndLayout 6.0, TextStringSimpleNode::measure 5.6, AndroidOwner:draw 5.4, Constructing StaticLayout 5.3, Record View#draw() 3.2
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r2-2: worst 16.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 16.2 + next 16.1 (from the entry: 16.2, 16.1, 0.5, 0.4); frames 43 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.2, TextStringSimpleNode::measure 2.8, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.1, AndroidOwner:draw 2.0, Constructing StaticLayout 1.8
M type@x-hp+st+sx@r2-3: worst 18.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 46 (10 with >= 3 ms); entry frame 18.1 + next 3.6 (from the entry: 18.1, 3.6, 0.6, 0.5); frames 118 ms, main thread 106 ms; marks scr=8 bar=8 sin=8 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 3.0, Compose:recompose 2.5, Compose:applyChanges 2.4, Constructing StaticLayout 2.1, AndroidOwner:draw 1.7
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r2-3: worst 18.9 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 18.9 + next 18.8 (from the entry: 18.9, 18.8, 0.3, 0.3); frames 50 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 4.8, TextStringSimpleNode::measure 3.3, Compose:recompose 2.4, TextLayout:initLayout 2.3, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.6
M typef@x-hp+st+sx@r2: worst 4.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 53 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 47 ms, main thread 52 ms; marks scr=7 bar=7 sin=7 item=42 row=42 [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.8, Compose:applyChanges 1.2, AndroidOwner:measureAndLayout 0.7
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r2: worst 14.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 14.4 + next 0.3 (from the entry: 14.4, 0.3, 0.3, 0.3); frames 22 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 5.0, AndroidOwner:measureAndLayout 2.4, Compose:recompose 2.1, AndroidOwner:draw 1.6, Constructing StaticLayout 1.5, Compose:applyChanges 0.9
M type@x-hp+st@r2-1: worst 28.6 ms CPU (rows composed in it 7); frames >16 3, >25 3, >30 0 of 50 (14 with >= 3 ms); entry frame 8.2 + next 0.2 (from the entry: 8.2, 0.2, 0.1, 0.0); frames 193 ms, main thread 140 ms; marks scr=9 bar=9 sin=9 sug=6 item=61 row=61 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 12.5, TextStringSimpleNode::measure 5.7, AndroidOwner:measureAndLayout 3.0, Constructing StaticLayout 2.1, AndroidOwner:draw 1.9, Compose:applyChanges 1.8
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r2-1: worst 15.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 15.5 + next 0.4 (from the entry: 15.5, 0.4, 0.3, 0.5); frames 22 ms, main thread 28 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 3.0, TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.5, AndroidOwner:draw 1.9, Compose:applyChanges 1.8, Constructing StaticLayout 1.7
M type@x-hp+st@r2-2: worst 39.3 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 43 (9 with >= 3 ms); entry frame 15.6 + next 0.3 (from the entry: 15.6, 0.3, 3.2, 3.1); frames 144 ms, main thread 102 ms; marks scr=9 bar=9 sin=9 sug=6 item=60 row=60 fresh=15 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.6, Compose:applyChanges 7.0, Constructing StaticLayout 6.8, Compose:recompose 6.2, AndroidOwner:measureAndLayout 6.0, AndroidOwner:draw 2.0
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r2-2: worst 13.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 9.2 + next 1.0 (from the entry: 9.2, 1.0, 0.7, 13.3); frames 48 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 2.5, AndroidOwner:measureAndLayout 2.5, Compose:recompose 2.4, Compose:applyChanges 1.5, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4
M type@x-hp+st@r2-3: worst 22.4 ms CPU (rows composed in it 14); frames >16 2, >25 0, >30 0 of 46 (8 with >= 3 ms); entry frame 12.9 + next 0.7 (from the entry: 12.9, 0.7, 0.7, 0.6); frames 129 ms, main thread 105 ms; marks scr=9 bar=9 sin=9 sug=6 item=85 row=85 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.6, Constructing StaticLayout 4.9, TextStringSimpleNode::measure 4.1, Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.5, Compose:applyChanges 1.0
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r2-3: worst 16.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.1 + next 16.0 (from the entry: 16.1, 16.0, 1.4, 1.3); frames 48 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.0, TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 2.1, Constructing StaticLayout 1.9, AndroidOwner:draw 1.8
M typef@x-hp+st@r2: worst 28.3 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 51 (13 with >= 3 ms); entry frame 28.3 + next 28.2 (from the entry: 28.3, 28.2, 7.0, 6.9); frames 145 ms, main thread 96 ms; marks scr=8 bar=8 sin=8 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 7.6, TextStringSimpleNode::measure 5.7, Constructing StaticLayout 3.8, Compose:recompose 3.3, AndroidOwner:measureAndLayout 3.2, AndroidOwner:draw 2.9
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r2: worst 22.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 22.0 + next 0.6 (from the entry: 22.0, 0.6, 0.5, 0.4); frames 31 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:draw 5.5, Compose:recompose 5.4, Constructing StaticLayout 5.3, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 2.1, Compose:applyChanges 0.9
M type@x-st@r2-1: worst 32.7 ms CPU (rows composed in it 7); frames >16 3, >25 2, >30 2 of 56 (11 with >= 3 ms); entry frame 22.6 + next 0.3 (from the entry: 22.6, 0.3, 3.1, 3.0); frames 189 ms, main thread 135 ms; marks scr=9 bar=9 sin=9 sug=6 item=61 row=61 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.4, Compose:recompose 9.4, AndroidOwner:draw 4.9, Constructing StaticLayout 3.1, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 1.7
  after type 'приказ' (x-st): 250 results
M clear@x-st@r2-1: worst 19.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 19.5 + next 0.5 (from the entry: 19.5, 0.5, 0.4, 0.5); frames 27 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 6.2, Constructing StaticLayout 4.6, Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.6, AndroidOwner:draw 1.3
M type@x-st@r2-2: worst 19.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 41 (9 with >= 3 ms); entry frame 14.8 + next 0.3 (from the entry: 14.8, 0.3, 0.5, 0.4); frames 98 ms, main thread 84 ms; marks scr=9 bar=9 sin=9 sug=6 item=60 row=60 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.4, TextStringSimpleNode::measure 4.1, AndroidOwner:measureAndLayout 3.1, AndroidOwner:draw 2.1, Compose:applyChanges 2.0, Constructing StaticLayout 1.9
  after type 'любов' (x-st): 196 results
M clear@x-st@r2-2: worst 16.5 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.5 + next 16.3 (from the entry: 16.5, 16.3, 0.7, 0.6); frames 48 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.0, TextStringSimpleNode::measure 2.8, AndroidOwner:measureAndLayout 2.5, Compose:applyChanges 2.1, AndroidOwner:draw 1.8, Constructing StaticLayout 1.7
M type@x-st@r2-3: worst 18.0 ms CPU (rows composed in it 13); frames >16 2, >25 0, >30 0 of 44 (12 with >= 3 ms); entry frame 14.1 + next 0.9 (from the entry: 14.1, 0.9, 0.8, 5.5); frames 128 ms, main thread 92 ms; marks scr=8 bar=8 sin=8 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.4, TextStringSimpleNode::measure 3.3, AndroidOwner:draw 2.2, Constructing StaticLayout 1.9, Compose:applyChanges 1.7
  after type 'мария' (x-st): 44 results
M clear@x-st@r2-3: worst 14.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 14.1 + next 14.0 (from the entry: 14.1, 14.0, 0.4, 0.3); frames 43 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.4, TextStringSimpleNode::measure 2.2, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.7, AndroidOwner:draw 1.6, Constructing StaticLayout 1.5
M typef@x-st@r2: worst 6.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 63 ms, main thread 61 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.6, Compose:onForgotten 0.6, Compose:applyChanges 0.5
  after fast type (x-st):  results
M clearf@x-st@r2: worst 18.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 18.0 + next 0.3 (from the entry: 18.0, 0.3, 0.2, 0.5); frames 25 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Constructing StaticLayout 3.7, AndroidOwner:measureAndLayout 3.6, TextLayout:initLayout 3.4, Compose:recompose 2.2, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.6
M type@x-hp@r2-1: worst 37.7 ms CPU (rows composed in it 7); frames >16 3, >25 2, >30 2 of 55 (15 with >= 3 ms); entry frame 21.7 + next 2.7 (from the entry: 21.7, 2.7, 0.6, 0.5); frames 222 ms, main thread 146 ms; marks scr=10 bar=10 sin=10 chip=30 sug=7 item=67 row=67 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.5, TextStringSimpleNode::measure 7.5, AndroidOwner:measureAndLayout 6.1, AndroidOwner:draw 5.3, TextLayout:initLayout 3.6, Constructing StaticLayout 2.4
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r2-1: worst 15.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 15.8 + next 0.4 (from the entry: 15.8, 0.4, 0.3, 0.5); frames 24 ms, main thread 30 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 3.4, Compose:recompose 3.3, TextStringSimpleNode::measure 2.7, Compose:applyChanges 2.0, Constructing StaticLayout 1.9, AndroidOwner:draw 1.3
M type@x-hp@r2-2: worst 20.0 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 43 (10 with >= 3 ms); entry frame 10.2 + next 0.3 (from the entry: 10.2, 0.3, 0.3, 0.4); frames 105 ms, main thread 78 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.3, Compose:recompose 3.7, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 2.4, AndroidOwner:draw 2.4, Constructing StaticLayout 2.2
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r2-2: worst 25.6 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 23 (3 with >= 3 ms); entry frame 25.6 + next 25.4 (from the entry: 25.6, 25.4, 1.0, 0.9); frames 68 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 5.8, Compose:recompose 5.7, AndroidOwner:draw 3.5, TextLayout:initLayout 3.5, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.9
M type@x-hp@r2-3: worst 26.3 ms CPU (rows composed in it 6); frames >16 3, >25 2, >30 0 of 46 (12 with >= 3 ms); entry frame 23.5 + next 6.5 (from the entry: 23.5, 6.5, 6.5, 0.5); frames 158 ms, main thread 112 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=57 row=57 fresh=15 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.2, Compose:recompose 5.8, AndroidOwner:measureAndLayout 5.1, Compose:applyChanges 3.4, AndroidOwner:draw 1.6, Constructing StaticLayout 1.1
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r2-3: worst 10.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 10.1 + next 10.1 (from the entry: 10.1, 10.1, 0.6, 0.5); frames 33 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.9, AndroidOwner:draw 1.7, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.5, Compose:applyChanges 1.2, Constructing StaticLayout 1.1
M typef@x-hp@r2: worst 17.5 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 56 (7 with >= 3 ms); entry frame 8.7 + next 0.4 (from the entry: 8.7, 0.4, 0.3, 0.0); frames 107 ms, main thread 82 ms; marks scr=8 bar=8 sin=8 chip=30 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.5, TextStringSimpleNode::measure 4.2, Compose:recompose 2.7, Constructing StaticLayout 1.9, Compose:applyChanges 1.7, AndroidOwner:draw 1.3
  after fast type (x-hp):  results
M clearf@x-hp@r2: worst 21.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 21.0 + next 0.3 (from the entry: 21.0, 0.3, 0.4, 0.3); frames 30 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 6.4, AndroidOwner:draw 5.2, Constructing StaticLayout 3.4, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 2.0, Compose:applyChanges 0.9
M type@x@r2-1: worst 25.5 ms CPU (rows composed in it 6); frames >16 4, >25 2, >30 0 of 51 (13 with >= 3 ms); entry frame 13.2 + next 0.5 (from the entry: 13.2, 0.5, 2.0, 1.8); frames 189 ms, main thread 128 ms; marks scr=9 bar=9 sin=9 chip=30 sug=6 item=62 row=62 fresh=25 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 9.4, Compose:recompose 5.7, TextStringSimpleNode::measure 2.6, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.6, AndroidOwner:draw 1.5
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 17.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 17.7 + next 0.5 (from the entry: 17.7, 0.5, 0.4, 0.5); frames 25 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:draw 4.6, TextStringSimpleNode::measure 2.8, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.5, Constructing StaticLayout 1.9, Compose:applyChanges 1.8
M type@x@r2-2: worst 22.7 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 44 (9 with >= 3 ms); entry frame 9.5 + next 0.5 (from the entry: 9.5, 0.5, 0.4, 0.5); frames 104 ms, main thread 84 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=52 row=52 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.1, Compose:recompose 3.6, TextStringSimpleNode::measure 3.1, Compose:applyChanges 1.9, AndroidOwner:draw 1.9, Constructing StaticLayout 1.7
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 16.4 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.4 + next 16.3 (from the entry: 16.4, 16.3, 1.4, 1.3); frames 48 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.0, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.9, Compose:applyChanges 2.2, AndroidOwner:draw 1.9, Constructing StaticLayout 1.8
M type@x@r2-3: worst 24.1 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 45 (14 with >= 3 ms); entry frame 24.1 + next 0.5 (from the entry: 24.1, 0.5, 0.6, 0.4); frames 139 ms, main thread 110 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=57 row=57 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, Compose:applyChanges 5.0, AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 3.2, Constructing StaticLayout 2.0, AndroidOwner:draw 1.4
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 12.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 12.4 + next 12.3 (from the entry: 12.4, 12.3, 1.2, 1.1); frames 41 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.3, Compose:recompose 2.1, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.9, Compose:applyChanges 1.5, Constructing StaticLayout 1.3
M typef@x@r2: worst 30.1 ms CPU (rows composed in it 7); frames >16 4, >25 2, >30 1 of 53 (14 with >= 3 ms); entry frame 30.1 + next 29.9 (from the entry: 30.1, 29.9, 3.6, 3.6); frames 170 ms, main thread 115 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=49 row=49 fresh=12 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 8.0, TextStringSimpleNode::measure 5.8, AndroidOwner:measureAndLayout 5.4, Compose:recompose 5.0, AndroidOwner:draw 2.2, Compose:applyChanges 2.0
  after fast type (x):  results
M clearf@x@r2: worst 23.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 23.0 + next 0.3 (from the entry: 23.0, 0.3, 0.3, 0.5); frames 33 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:applyChanges 7.1, Compose:recompose 5.2, TextStringSimpleNode::measure 4.3, AndroidOwner:measureAndLayout 2.4, Constructing StaticLayout 1.6, AndroidOwner:draw 1.4
M type@base@r2-1: worst 19.7 ms CPU (rows composed in it 0); frames >16 4, >25 0, >30 0 of 43 (10 with >= 3 ms); entry frame 9.1 + next 0.2 (from the entry: 9.1, 0.2, 0.0, 0.0); frames 138 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.1, Compose:recompose 3.5, AndroidOwner:measureAndLayout 3.1, Constructing StaticLayout 2.6, AndroidOwner:draw 2.4, Compose:applyChanges 2.0
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 14.0 + next 0.4 (from the entry: 14.0, 0.4, 0.3, 0.5); frames 23 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.5, AndroidOwner:draw 1.8, Constructing StaticLayout 1.7, Compose:applyChanges 1.6
M type@base@r2-2: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (8 with >= 3 ms); entry frame 9.1 + next 0.4 (from the entry: 9.1, 0.4, 0.2, 2.9); frames 80 ms, main thread 72 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 3.2, Compose:recompose 2.6, AndroidOwner:draw 2.1, Compose:applyChanges 1.6, Constructing StaticLayout 1.5
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 15.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 15.2 + next 15.1 (from the entry: 15.2, 15.1, 1.3, 1.2); frames 46 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 3.1, TextStringSimpleNode::measure 2.5, Compose:applyChanges 1.7, Constructing StaticLayout 1.7, AndroidOwner:draw 1.5
M type@base@r2-3: worst 16.7 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 41 (11 with >= 3 ms); entry frame 16.4 + next 0.8 (from the entry: 16.4, 0.8, 0.7, 5.9); frames 128 ms, main thread 95 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.2, Compose:recompose 3.1, TextStringSimpleNode::measure 3.0, Compose:applyChanges 1.7, AndroidOwner:draw 1.7, Constructing StaticLayout 1.5
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 17.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 17.8 + next 17.7 (from the entry: 17.8, 17.7, 1.4, 1.3); frames 54 ms, main thread 40 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 3.3, TextStringSimpleNode::measure 2.7, AndroidOwner:draw 2.5, Compose:recompose 2.5, Constructing StaticLayout 1.6
M typef@base@r2: worst 8.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 57 (5 with >= 3 ms); entry frame 8.8 + next 0.3 (from the entry: 8.8, 0.3, 0.2, 2.7); frames 60 ms, main thread 61 ms; marks  [no input slice: from the trace start]
  worst frame self: Recomposer:recompose 3.6, Compose:applyChanges 2.6, Compose:recompose 1.4, AndroidOwner:measureAndLayout 0.7
  after fast type (base):  results
M clearf@base@r2: worst 23.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 23.2 + next 0.4 (from the entry: 23.2, 0.4, 0.3, 0.4); frames 35 ms, main thread 45 ms; marks 
  worst frame self: Compose:recompose 7.4, AndroidOwner:measureAndLayout 5.8, AndroidOwner:draw 3.0, TextStringSimpleNode::measure 2.9, Constructing StaticLayout 2.0, Compose:applyChanges 1.3
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 22.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 45 (14 with >= 3 ms); entry frame 15.9 + next 0.3 (from the entry: 15.9, 0.3, 1.7, 1.5); frames 168 ms, main thread 117 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.7, Compose:recompose 4.3, AndroidOwner:measureAndLayout 3.6, AndroidOwner:draw 3.5, Constructing StaticLayout 2.6, Compose:applyChanges 2.3
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 13.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 13.0 + next 0.4 (from the entry: 13.0, 0.4, 0.3, 0.5); frames 24 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.7, Compose:applyChanges 1.6, Constructing StaticLayout 1.6
M type@base@r3-2: worst 30.0 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 38 (8 with >= 3 ms); entry frame 30.0 + next 0.9 (from the entry: 30.0, 0.9, 0.3, 2.2); frames 121 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.0, Compose:recompose 6.8, TextStringSimpleNode::measure 5.6, Compose:onPositionedCallbacks 2.7, AndroidOwner:measureAndLayout 2.3, Constructing StaticLayout 1.8
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 30.4 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 22 (3 with >= 3 ms); entry frame 30.4 + next 30.3 (from the entry: 30.4, 30.3, 1.2, 1.1); frames 77 ms, main thread 54 ms; marks 
  worst frame self: TextStringSimpleNode::measure 8.2, AndroidOwner:draw 6.2, AndroidOwner:measureAndLayout 5.8, Compose:applyChanges 3.5, Compose:recompose 3.0, Constructing StaticLayout 1.8
M type@base@r3-3: worst 23.5 ms CPU (rows composed in it 0); frames >16 4, >25 0, >30 0 of 41 (14 with >= 3 ms); entry frame 11.9 + next 0.8 (from the entry: 11.9, 0.8, 0.7, 2.8); frames 169 ms, main thread 114 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.6, TextStringSimpleNode::measure 5.2, AndroidOwner:draw 4.8, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 2.5, Constructing StaticLayout 1.2
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 33.7 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 22 (3 with >= 3 ms); entry frame 33.7 + next 33.6 (from the entry: 33.7, 33.6, 1.5, 1.4); frames 90 ms, main thread 59 ms; marks 
  worst frame self: TextStringSimpleNode::measure 10.4, Compose:recompose 5.5, Compose:applyChanges 5.1, AndroidOwner:measureAndLayout 4.8, AndroidOwner:draw 4.4, Constructing StaticLayout 1.7
M typef@base@r3: worst 16.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 50 (8 with >= 3 ms); entry frame 16.6 + next 16.5 (from the entry: 16.6, 16.5, 3.0, 2.9); frames 105 ms, main thread 82 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 2.2, Compose:applyChanges 2.0, Constructing StaticLayout 1.8, AndroidOwner:draw 1.6
  after fast type (base):  results
M clearf@base@r3: worst 19.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 19.5 + next 0.3 (from the entry: 19.5, 0.3, 0.3, 0.5); frames 30 ms, main thread 41 ms; marks 
  worst frame self: TextStringSimpleNode::measure 4.3, Compose:applyChanges 3.5, Constructing StaticLayout 3.4, Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.7, AndroidOwner:draw 1.6
M type@x@r3-1: worst 29.7 ms CPU (rows composed in it 7); frames >16 6, >25 1, >30 0 of 55 (15 with >= 3 ms); entry frame 29.7 + next 0.4 (from the entry: 29.7, 0.4, 0.4, 0.4); frames 200 ms, main thread 144 ms; marks scr=9 bar=9 sin=9 chip=30 sug=7 item=60 row=60 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.3, TextStringSimpleNode::measure 5.4, AndroidOwner:draw 4.1, Compose:applyChanges 4.0, AndroidOwner:measureAndLayout 2.7, Constructing StaticLayout 2.4
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 12.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 12.6 + next 0.6 (from the entry: 12.6, 0.6, 0.5, 0.4); frames 22 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 2.5, TextStringSimpleNode::measure 2.2, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.7, AndroidOwner:draw 1.6, Constructing StaticLayout 1.4
M type@x@r3-2: worst 27.7 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 41 (7 with >= 3 ms); entry frame 15.6 + next 0.9 (from the entry: 15.6, 0.9, 0.6, 0.4); frames 116 ms, main thread 87 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=46 row=46 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.5, AndroidOwner:draw 4.8, Compose:recompose 3.9, TextStringSimpleNode::measure 3.3, Compose:applyChanges 2.0, Constructing StaticLayout 1.6
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 24.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 24.6 + next 24.5 (from the entry: 24.6, 24.5, 0.6, 0.4); frames 63 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 7.9, Compose:applyChanges 5.0, Constructing StaticLayout 3.9, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.3
M type@x@r3-3: worst 19.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 45 (13 with >= 3 ms); entry frame 19.2 + next 0.5 (from the entry: 19.2, 0.5, 0.5, 0.4); frames 100 ms, main thread 83 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=57 row=57 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.6, Constructing StaticLayout 4.6, Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.5, AndroidOwner:draw 1.5
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 13.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 13.9 + next 13.8 (from the entry: 13.9, 13.8, 0.5, 0.4); frames 42 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.2, Compose:applyChanges 1.9, Constructing StaticLayout 1.6, AndroidOwner:draw 1.6
M typef@x@r3: worst 19.3 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 49 (7 with >= 3 ms); entry frame 19.3 + next 19.2 (from the entry: 19.3, 19.2, 2.6, 2.5); frames 112 ms, main thread 80 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 4.9, Compose:recompose 3.1, TextStringSimpleNode::measure 3.0, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 1.9, AndroidOwner:draw 1.9
  after fast type (x):  results
M clearf@x@r3: worst 16.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 24 (4 with >= 3 ms); entry frame 16.6 + next 3.4 (from the entry: 16.6, 3.4, 3.4, 0.4); frames 38 ms, main thread 41 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 5.4, TextStringSimpleNode::measure 4.2, Compose:recompose 2.3, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4, Compose:applyChanges 1.0
M type@x-hp@r3-1: worst 23.8 ms CPU (rows composed in it 7); frames >16 6, >25 0, >30 0 of 51 (20 with >= 3 ms); entry frame 18.2 + next 18.1 (from the entry: 18.2, 18.1, 0.4, 0.3); frames 227 ms, main thread 151 ms; marks scr=9 bar=9 sin=9 chip=30 sug=6 item=60 row=60 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.5, TextStringSimpleNode::measure 4.6, Compose:recompose 4.1, AndroidOwner:measureAndLayout 3.5, Constructing StaticLayout 2.2, Compose:applyChanges 2.0
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r3-1: worst 19.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 19.6 + next 0.5 (from the entry: 19.6, 0.5, 0.4, 0.5); frames 27 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:applyChanges 5.6, AndroidOwner:measureAndLayout 3.9, TextStringSimpleNode::measure 3.5, Compose:recompose 2.6, Constructing StaticLayout 1.5, AndroidOwner:draw 1.3
M type@x-hp@r3-2: worst 32.6 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 45 (7 with >= 3 ms); entry frame 15.2 + next 0.3 (from the entry: 15.2, 0.3, 0.4, 0.3); frames 123 ms, main thread 92 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=47 row=47 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 12.7, TextStringSimpleNode::measure 6.5, AndroidOwner:measureAndLayout 3.2, Recomposer:recompose 2.3, Compose:applyChanges 2.3, AndroidOwner:draw 1.8
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r3-2: worst 23.7 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 23.7 + next 23.5 (from the entry: 23.7, 23.5, 0.6, 0.5); frames 62 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 8.0, Compose:recompose 5.7, TextStringSimpleNode::measure 2.4, AndroidOwner:draw 2.2, Compose:applyChanges 2.0, Constructing StaticLayout 1.5
M type@x-hp@r3-3: worst 17.6 ms CPU (rows composed in it 8); frames >16 5, >25 0, >30 0 of 41 (11 with >= 3 ms); entry frame 17.5 + next 0.3 (from the entry: 17.5, 0.3, 0.8, 0.7); frames 143 ms, main thread 102 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=55 row=55 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.5, AndroidOwner:measureAndLayout 4.2, TextStringSimpleNode::measure 1.5, Compose:applyChanges 0.9, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r3-3: worst 19.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (5 with >= 3 ms); entry frame 19.6 + next 19.4 (from the entry: 19.6, 19.4, 1.4, 1.3); frames 62 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 3.7, Compose:recompose 2.9, TextLayout:initLayout 2.7, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.5, Compose:applyChanges 2.0
M typef@x-hp@r3: worst 15.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 51 (12 with >= 3 ms); entry frame 15.9 + next 15.8 (from the entry: 15.9, 15.8, 3.2, 3.1); frames 117 ms, main thread 84 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.8, AndroidOwner:draw 2.0, Constructing StaticLayout 1.8, Compose:applyChanges 1.8
  after fast type (x-hp):  results
M clearf@x-hp@r3: worst 20.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 20.7 + next 0.4 (from the entry: 20.7, 0.4, 0.5, 0.4); frames 29 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:applyChanges 6.3, Compose:recompose 5.2, AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.6, Constructing StaticLayout 1.4
M type@x-st@r3-1: worst 26.3 ms CPU (rows composed in it 7); frames >16 7, >25 3, >30 0 of 48 (10 with >= 3 ms); entry frame 25.9 + next 0.6 (from the entry: 25.9, 0.6, 0.4, 3.7); frames 195 ms, main thread 141 ms; marks scr=9 bar=9 sin=9 sug=5 item=62 row=62 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.4, TextStringSimpleNode::measure 5.2, AndroidOwner:measureAndLayout 4.1, Compose:applyChanges 3.8, Constructing StaticLayout 2.9, AndroidOwner:draw 2.8
  after type 'приказ' (x-st): 250 results
M clear@x-st@r3-1: worst 14.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 14.9 + next 0.6 (from the entry: 14.9, 0.6, 0.5, 0.5); frames 24 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 3.1, TextStringSimpleNode::measure 2.5, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 2.0, Constructing StaticLayout 1.8, AndroidOwner:draw 1.7
M type@x-st@r3-2: worst 56.2 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 40 (12 with >= 3 ms); entry frame 13.3 + next 0.3 (from the entry: 13.3, 0.3, 0.5, 0.4); frames 181 ms, main thread 123 ms; marks scr=8 bar=8 sin=8 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 17.1, TextStringSimpleNode::measure 12.5, Compose:recompose 10.4, Compose:applyChanges 3.8, Constructing StaticLayout 3.7, Compose:onForgotten 3.2
  after type 'любов' (x-st): 196 results
M clear@x-st@r3-2: worst 18.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 18.1 + next 18.0 (from the entry: 18.1, 18.0, 1.7, 1.5); frames 54 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.8, Compose:applyChanges 2.4, AndroidOwner:draw 2.3, Constructing StaticLayout 2.2
M type@x-st@r3-3: worst 15.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 47 (10 with >= 3 ms); entry frame 15.5 + next 3.0 (from the entry: 15.5, 3.0, 2.9, 5.1); frames 149 ms, main thread 111 ms; marks scr=9 bar=9 sin=9 sug=6 item=69 row=69 fresh=20 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 2.7, Compose:recompose 2.6, AndroidOwner:draw 2.1, Compose:applyChanges 2.0, Constructing StaticLayout 1.7
  after type 'мария' (x-st): 44 results
M clear@x-st@r3-3: worst 20.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (6 with >= 3 ms); entry frame 20.6 + next 20.5 (from the entry: 20.6, 20.5, 4.5, 4.4); frames 67 ms, main thread 49 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 5.8, AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.9, Compose:applyChanges 2.3, AndroidOwner:draw 1.9, Constructing StaticLayout 1.9
M typef@x-st@r3: worst 6.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 51 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 54 ms, main thread 49 ms; marks scr=7 bar=7 sin=7 item=42 row=42 [no input slice: from the trace start]
  worst frame self: traversal 3.1, Compose:recompose 0.7, Compose:applyChanges 0.6
  after fast type (x-st):  results
M clearf@x-st@r3: worst 21.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 21.7 + next 0.4 (from the entry: 21.7, 0.4, 0.4, 0.4); frames 31 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 9.2, Compose:recompose 3.6, AndroidOwner:draw 3.4, AndroidOwner:measureAndLayout 2.1, Constructing StaticLayout 1.4, Compose:applyChanges 1.0
M type@x-hp+st@r3-1: worst 25.8 ms CPU (rows composed in it 7); frames >16 7, >25 2, >30 0 of 51 (14 with >= 3 ms); entry frame 22.0 + next 0.3 (from the entry: 22.0, 0.3, 0.6, 0.5); frames 205 ms, main thread 140 ms; marks scr=9 bar=9 sin=9 sug=6 item=61 row=61 fresh=25 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 5.3, TextStringSimpleNode::measure 5.2, AndroidOwner:measureAndLayout 3.8, Compose:applyChanges 3.2, Compose:recompose 3.1, Compose:onForgotten 2.2
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r3-1: worst 10.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 10.5 + next 0.6 (from the entry: 10.5, 0.6, 0.5, 0.4); frames 20 ms, main thread 26 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.2, Compose:recompose 2.0, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.4, Constructing StaticLayout 1.2, Compose:applyChanges 1.2
M type@x-hp+st@r3-2: worst 27.7 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 46 (6 with >= 3 ms); entry frame 16.7 + next 0.5 (from the entry: 16.7, 0.5, 0.4, 0.5); frames 93 ms, main thread 97 ms; marks scr=8 bar=8 sin=8 sug=3 item=56 row=56 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.5, TextStringSimpleNode::measure 6.5, TextLayout:initLayout 3.6, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 2.1, AndroidOwner:draw 1.9
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r3-2: worst 16.4 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 16.4 + next 16.3 (from the entry: 16.4, 16.3, 0.6, 0.5); frames 49 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.1, Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 2.0, AndroidOwner:draw 2.0, Constructing StaticLayout 1.8
M type@x-hp+st@r3-3: worst 17.7 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 44 (12 with >= 3 ms); entry frame 17.7 + next 0.3 (from the entry: 17.7, 0.3, 1.0, 0.9); frames 126 ms, main thread 99 ms; marks scr=8 bar=8 sin=8 sug=5 item=59 row=59 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.0, AndroidOwner:draw 3.7, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 1.8, Constructing StaticLayout 1.7
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r3-3: worst 14.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 14.1 + next 14.0 (from the entry: 14.1, 14.0, 0.5, 0.4); frames 44 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.8, Compose:recompose 2.7, AndroidOwner:draw 1.6, Compose:applyChanges 1.5, Constructing StaticLayout 1.3
M typef@x-hp+st@r3: worst 5.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 50 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 58 ms, main thread 57 ms; marks scr=8 bar=8 sin=8 item=49 row=49 [no input slice: from the trace start]
  worst frame self: Record View#draw() 2.2, Compose:recompose 1.3, AndroidOwner:measureAndLayout 0.5
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r3: worst 25.2 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 22 (2 with >= 3 ms); entry frame 25.2 + next 0.4 (from the entry: 25.2, 0.4, 0.4, 0.4); frames 34 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 13.4, AndroidOwner:draw 4.4, Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.1, Constructing StaticLayout 1.3, Compose:applyChanges 0.9
M type@x-hp+st+sx@r3-1: worst 20.3 ms CPU (rows composed in it 7); frames >16 4, >25 0, >30 0 of 50 (12 with >= 3 ms); entry frame 10.3 + next 0.2 (from the entry: 10.3, 0.2, 1.2, 1.1); frames 161 ms, main thread 118 ms; marks scr=9 bar=9 sin=9 sug=4 item=63 row=63 fresh=26 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.3, Compose:recompose 3.8, AndroidOwner:measureAndLayout 3.3, AndroidOwner:draw 2.5, Constructing StaticLayout 2.4, Compose:applyChanges 2.2
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r3-1: worst 28.0 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 21 (1 with >= 3 ms); entry frame 28.0 + next 0.5 (from the entry: 28.0, 0.5, 0.5, 0.4); frames 35 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 11.1, Compose:recompose 8.6, Constructing StaticLayout 2.3, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.5, AndroidOwner:draw 1.3
M type@x-hp+st+sx@r3-2: worst 30.1 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 1 of 44 (9 with >= 3 ms); entry frame 15.3 + next 0.3 (from the entry: 15.3, 0.3, 0.3, 0.3); frames 118 ms, main thread 88 ms; marks scr=7 bar=7 sin=7 sug=4 item=48 row=48 fresh=15 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.8, Compose:recompose 6.2, AndroidOwner:measureAndLayout 3.8, AndroidOwner:draw 3.6, Compose:applyChanges 2.4, Constructing StaticLayout 2.3
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r3-2: worst 10.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 10.1 + next 10.0 (from the entry: 10.1, 10.0, 0.5, 0.4); frames 30 ms, main thread 27 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 1.9, AndroidOwner:draw 1.8, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.2, Constructing StaticLayout 1.0
M type@x-hp+st+sx@r3-3: worst 27.4 ms CPU (rows composed in it 13); frames >16 4, >25 2, >30 0 of 45 (9 with >= 3 ms); entry frame 14.7 + next 0.6 (from the entry: 14.7, 0.6, 0.6, 0.4); frames 152 ms, main thread 108 ms; marks scr=8 bar=8 sin=8 sug=4 item=73 row=73 fresh=18 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.8, Compose:recompose 5.8, Recomposer:recompose 3.4, TextStringSimpleNode::measure 2.7, AndroidOwner:draw 1.7, Compose:applyChanges 1.5
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r3-3: worst 21.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 21.6 + next 0.6 (from the entry: 21.6, 0.6, 0.5, 0.4); frames 34 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 8.9, Constructing StaticLayout 4.2, TextStringSimpleNode::measure 2.1, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.7, Compose:applyChanges 1.6
M typef@x-hp+st+sx@r3: worst 3.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 54 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 48 ms, main thread 61 ms; marks scr=7 bar=7 sin=7 item=42 row=42 [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.2, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppCli 0.8, AndroidOwner:measureAndLayout 0.5
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r3: worst 10.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 10.9 + next 0.4 (from the entry: 10.9, 0.4, 0.3, 0.4); frames 21 ms, main thread 30 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 2.0, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4, Compose:applyChanges 1.0
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-hp+st+sx@r4-1: worst 33.2 ms CPU (rows composed in it 7); frames >16 5, >25 2, >30 2 of 51 (12 with >= 3 ms); entry frame 21.8 + next 0.5 (from the entry: 21.8, 0.5, 0.4, 3.0); frames 207 ms, main thread 150 ms; marks scr=9 bar=9 sin=9 sug=4 item=61 row=61 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.3, AndroidOwner:draw 7.5, TextStringSimpleNode::measure 5.5, AndroidOwner:measureAndLayout 5.5, Compose:applyChanges 2.2, Constructing StaticLayout 1.9
  after type 'приказ' (x-hp+st+sx): 250 results
M clear@x-hp+st+sx@r4-1: worst 27.8 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 20 (1 with >= 3 ms); entry frame 27.8 + next 0.4 (from the entry: 27.8, 0.4, 0.4, 0.6); frames 37 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 11.5, AndroidOwner:draw 5.5, TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.6, Constructing StaticLayout 1.9, Compose:applyChanges 1.8
M type@x-hp+st+sx@r4-2: worst 18.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 44 (6 with >= 3 ms); entry frame 16.3 + next 0.5 (from the entry: 16.3, 0.5, 0.5, 2.2); frames 77 ms, main thread 79 ms; marks scr=8 bar=8 sin=8 sug=3 item=56 row=56 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.0, Compose:recompose 3.5, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.0, Constructing StaticLayout 2.0, AndroidOwner:draw 1.8
  after type 'любов' (x-hp+st+sx): 196 results
M clear@x-hp+st+sx@r4-2: worst 14.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 14.8 + next 0.5 (from the entry: 14.8, 0.5, 0.4, 0.6); frames 27 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.0, TextStringSimpleNode::measure 2.8, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 2.0, Constructing StaticLayout 1.9, AndroidOwner:draw 1.4
M type@x-hp+st+sx@r4-3: worst 35.5 ms CPU (rows composed in it 13); frames >16 3, >25 3, >30 2 of 45 (10 with >= 3 ms); entry frame 29.9 + next 1.0 (from the entry: 29.9, 1.0, 0.9, 2.5); frames 169 ms, main thread 131 ms; marks scr=8 bar=8 sin=8 sug=4 item=73 row=73 fresh=18 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.0, AndroidOwner:measureAndLayout 6.4, Compose:recompose 6.0, TextStringSimpleNode::measure 5.0, Constructing StaticLayout 4.7, AndroidOwner:draw 4.1
  after type 'мария' (x-hp+st+sx): 44 results
M clear@x-hp+st+sx@r4-3: worst 16.8 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 21 (6 with >= 3 ms); entry frame 16.8 + next 16.7 (from the entry: 16.8, 16.7, 0.7, 0.5); frames 53 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.3, TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.0, AndroidOwner:draw 2.0, Constructing StaticLayout 1.8
M typef@x-hp+st+sx@r4: worst 32.2 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 51 (16 with >= 3 ms); entry frame 32.2 + next 32.1 (from the entry: 32.2, 32.1, 7.5, 7.4); frames 154 ms, main thread 107 ms; marks scr=8 bar=8 sin=8 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.1, Compose:recompose 6.6, AndroidOwner:measureAndLayout 4.3, Compose:applyChanges 3.6, Constructing StaticLayout 3.1, AndroidOwner:draw 2.2
  after fast type (x-hp+st+sx):  results
M clearf@x-hp+st+sx@r4: worst 20.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 20.8 + next 0.4 (from the entry: 20.8, 0.4, 0.4, 0.3); frames 29 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 8.6, AndroidOwner:measureAndLayout 4.5, Compose:recompose 2.4, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4, Compose:applyChanges 1.1
M type@x-hp+st@r4-1: worst 54.5 ms CPU (rows composed in it 7); frames >16 5, >25 5, >30 5 of 53 (14 with >= 3 ms); entry frame 54.5 + next 0.6 (from the entry: 54.5, 0.6, 0.4, 3.1); frames 297 ms, main thread 210 ms; marks scr=8 bar=8 sin=8 sug=5 item=55 row=55 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 12.8, AndroidOwner:measureAndLayout 10.3, TextStringSimpleNode::measure 9.7, Constructing StaticLayout 8.7, Compose:recompose 7.2, Compose:applyChanges 4.1
  after type 'приказ' (x-hp+st): 250 results
M clear@x-hp+st@r4-1: worst 21.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 21.2 + next 21.1 (from the entry: 21.2, 21.1, 0.4, 0.3); frames 54 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 5.9, TextStringSimpleNode::measure 4.8, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.2, Constructing StaticLayout 2.0, AndroidOwner:draw 1.7
M type@x-hp+st@r4-2: worst 32.5 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 1 of 45 (11 with >= 3 ms); entry frame 18.5 + next 0.4 (from the entry: 18.5, 0.4, 0.5, 0.4); frames 106 ms, main thread 115 ms; marks scr=8 bar=8 sin=8 sug=3 item=56 row=56 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.7, Compose:recompose 6.7, AndroidOwner:measureAndLayout 6.2, Constructing StaticLayout 5.0, AndroidOwner:draw 4.2, Compose:applyChanges 2.0
  after type 'любов' (x-hp+st): 196 results
M clear@x-hp+st@r4-2: worst 16.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.6 + next 16.5 (from the entry: 16.6, 16.5, 0.6, 0.5); frames 49 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 3.2, TextStringSimpleNode::measure 2.8, AndroidOwner:measureAndLayout 2.8, AndroidOwner:draw 2.2, Compose:applyChanges 2.1, Constructing StaticLayout 1.7
M type@x-hp+st@r4-3: worst 35.5 ms CPU (rows composed in it 14); frames >16 6, >25 4, >30 2 of 46 (10 with >= 3 ms); entry frame 15.0 + next 1.1 (from the entry: 15.0, 1.1, 1.0, 2.9); frames 212 ms, main thread 140 ms; marks scr=8 bar=8 sin=8 sug=5 item=70 row=70 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.4, Compose:recompose 6.8, AndroidOwner:draw 4.8, Constructing StaticLayout 4.5, AIDL::cpp::IDisplayEventConnection::getLatestVsyncEventData: 2.6, TextStringSimpleNode::measure 2.5
  after type 'мария' (x-hp+st): 44 results
M clear@x-hp+st@r4-3: worst 24.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 24.1 + next 24.0 (from the entry: 24.1, 24.0, 1.4, 1.3); frames 66 ms, main thread 48 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 7.2, AndroidOwner:draw 5.0, AndroidOwner:measureAndLayout 3.2, Compose:recompose 3.0, Constructing StaticLayout 2.2, Compose:applyChanges 1.9
M typef@x-hp+st@r4: worst 4.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 53 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 59 ms, main thread 63 ms; marks scr=7 bar=7 sin=7 item=42 row=42 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 1.6, Compose:recompose 0.7
  after fast type (x-hp+st):  results
M clearf@x-hp+st@r4: worst 26.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 22 (2 with >= 3 ms); entry frame 26.4 + next 0.5 (from the entry: 26.4, 0.5, 0.5, 0.5); frames 37 ms, main thread 49 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:applyChanges 7.5, TextStringSimpleNode::measure 6.1, AndroidOwner:measureAndLayout 4.1, Compose:recompose 2.9, AndroidOwner:draw 2.5, Constructing StaticLayout 2.0
M type@x-st@r4-1: worst 18.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 49 (6 with >= 3 ms); entry frame 18.7 + next 0.6 (from the entry: 18.7, 0.6, 0.5, 3.4); frames 71 ms, main thread 87 ms; marks scr=8 bar=8 sin=8 item=56 row=56 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.8, TextStringSimpleNode::measure 3.7, AndroidOwner:measureAndLayout 3.2, AndroidOwner:draw 2.4, Constructing StaticLayout 2.2, Compose:applyChanges 1.9
  after type 'приказ' (x-st): 250 results
M clear@x-st@r4-1: worst 22.7 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 21 (4 with >= 3 ms); entry frame 10.4 + next 5.2 (from the entry: 10.4, 5.2, 22.7, 22.6); frames 66 ms, main thread 51 ms; marks scr=2 bar=2 sin=2 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 6.0, TextStringSimpleNode::measure 5.5, AndroidOwner:measureAndLayout 3.4, Constructing StaticLayout 2.1, Compose:applyChanges 2.1, AndroidOwner:draw 2.0
M type@x-st@r4-2: worst 25.3 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 42 (10 with >= 3 ms); entry frame 12.1 + next 0.5 (from the entry: 12.1, 0.5, 0.5, 0.4); frames 97 ms, main thread 98 ms; marks scr=8 bar=8 sin=8 sug=4 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.8, TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 3.9, Compose:applyChanges 2.8, AndroidOwner:draw 2.6, Constructing StaticLayout 2.1
  after type 'любов' (x-st): 196 results
M clear@x-st@r4-2: worst 18.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 18.2 + next 18.1 (from the entry: 18.2, 18.1, 0.6, 0.5); frames 52 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.7, Compose:recompose 3.5, TextStringSimpleNode::measure 3.4, Compose:applyChanges 2.1, Constructing StaticLayout 1.8, AndroidOwner:draw 1.8
M type@x-st@r4-3: worst 24.3 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 44 (10 with >= 3 ms); entry frame 24.3 + next 0.5 (from the entry: 24.3, 0.5, 0.4, 1.0); frames 163 ms, main thread 123 ms; marks scr=7 bar=7 sin=7 sug=4 item=56 row=56 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.4, Compose:recompose 5.0, TextStringSimpleNode::measure 3.6, AndroidOwner:measureAndLayout 3.4, Compose:applyChanges 3.2, Constructing StaticLayout 2.1
  after type 'мария' (x-st): 44 results
M clear@x-st@r4-3: worst 15.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 15.9 + next 15.8 (from the entry: 15.9, 15.8, 1.6, 1.4); frames 49 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.6, Compose:applyChanges 2.2, Constructing StaticLayout 1.9, AndroidOwner:draw 1.9
M typef@x-st@r4: worst 46.3 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 50 (11 with >= 3 ms); entry frame 46.3 + next 46.1 (from the entry: 46.3, 46.1, 3.9, 3.8); frames 174 ms, main thread 116 ms; marks scr=8 bar=8 sin=8 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.1, AndroidOwner:measureAndLayout 8.4, Constructing StaticLayout 7.8, AndroidOwner:draw 7.0, Compose:recompose 6.9, Compose:onForgotten 2.7
  after fast type (x-st):  results
M clearf@x-st@r4: worst 12.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 12.1 + next 0.3 (from the entry: 12.1, 0.3, 0.6, 0.4); frames 23 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.1, Constructing StaticLayout 1.6, AndroidOwner:draw 1.4, Compose:applyChanges 0.9
M type@x-hp@r4-1: worst 26.6 ms CPU (rows composed in it 7); frames >16 3, >25 1, >30 0 of 50 (16 with >= 3 ms); entry frame 26.6 + next 1.0 (from the entry: 26.6, 1.0, 1.0, 1.4); frames 188 ms, main thread 142 ms; marks scr=10 bar=10 sin=10 chip=30 sug=7 item=67 row=67 fresh=18 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 5.2, TextStringSimpleNode::measure 4.3, Compose:recompose 3.6, TextLayout:initLayout 3.6, AndroidOwner:measureAndLayout 3.6, AndroidOwner:draw 2.9
  after type 'приказ' (x-hp): 250 results
M clear@x-hp@r4-1: worst 17.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 17.2 + next 0.6 (from the entry: 17.2, 0.6, 0.5, 0.6); frames 30 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 3.3, AndroidOwner:measureAndLayout 3.1, TextStringSimpleNode::measure 2.9, AndroidOwner:draw 2.4, Compose:applyChanges 2.1, Constructing StaticLayout 1.8
M type@x-hp@r4-2: worst 28.3 ms CPU (rows composed in it 7); frames >16 3, >25 2, >30 0 of 43 (12 with >= 3 ms); entry frame 18.1 + next 0.5 (from the entry: 18.1, 0.5, 0.5, 6.3); frames 130 ms, main thread 101 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=46 row=46 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.7, TextStringSimpleNode::measure 5.3, Constructing StaticLayout 4.4, AndroidOwner:measureAndLayout 4.0, Compose:applyChanges 2.6, AndroidOwner:draw 2.2
  after type 'любов' (x-hp): 196 results
M clear@x-hp@r4-2: worst 20.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 20.1 + next 19.9 (from the entry: 20.1, 19.9, 0.6, 0.5); frames 58 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 4.0, Compose:recompose 3.9, TextStringSimpleNode::measure 3.2, Compose:applyChanges 2.4, AndroidOwner:draw 2.2, Constructing StaticLayout 2.1
M type@x-hp@r4-3: worst 23.8 ms CPU (rows composed in it 14); frames >16 3, >25 0, >30 0 of 48 (14 with >= 3 ms); entry frame 18.4 + next 0.9 (from the entry: 18.4, 0.9, 0.8, 0.6); frames 184 ms, main thread 133 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=55 row=55 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.9, TextStringSimpleNode::measure 4.9, AndroidOwner:measureAndLayout 4.3, AndroidOwner:draw 2.6, Constructing StaticLayout 1.7, Compose:applyChanges 1.5
  after type 'мария' (x-hp): 44 results
M clear@x-hp@r4-3: worst 22.7 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 22.7 + next 22.6 (from the entry: 22.7, 22.6, 0.6, 0.5); frames 63 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 6.5, TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 2.8, AndroidOwner:draw 2.3, Compose:applyChanges 2.1, Constructing StaticLayout 1.8
M typef@x-hp@r4: worst 5.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 56 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 65 ms, main thread 65 ms; marks scr=6 bar=6 sin=6 chip=25 item=35 row=35 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.1, AndroidOwner:measureAndLayout 0.7
  after fast type (x-hp):  results
M clearf@x-hp@r4: worst 25.2 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 22 (2 with >= 3 ms); entry frame 25.2 + next 0.6 (from the entry: 25.2, 0.6, 0.6, 0.6); frames 35 ms, main thread 49 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.9, TextStringSimpleNode::measure 6.8, Constructing StaticLayout 5.2, Compose:recompose 2.6, AndroidOwner:draw 1.6, Compose:applyChanges 1.0
M type@x@r4-1: worst 29.2 ms CPU (rows composed in it 7); frames >16 5, >25 2, >30 0 of 49 (13 with >= 3 ms); entry frame 22.1 + next 0.4 (from the entry: 22.1, 0.4, 0.6, 0.5); frames 188 ms, main thread 144 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=54 row=54 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.0, Compose:recompose 6.2, TextStringSimpleNode::measure 3.9, Constructing StaticLayout 3.2, AndroidOwner:draw 2.2, Compose:applyChanges 2.0
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 19.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 19.2 + next 0.4 (from the entry: 19.2, 0.4, 0.3, 0.5); frames 29 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 3.7, Compose:recompose 3.5, TextStringSimpleNode::measure 3.4, Compose:applyChanges 2.5, AndroidOwner:draw 2.3, Constructing StaticLayout 2.1
M type@x@r4-2: worst 40.6 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 41 (14 with >= 3 ms); entry frame 13.8 + next 0.3 (from the entry: 13.8, 0.3, 0.6, 0.5); frames 153 ms, main thread 117 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=60 row=60 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 12.6, TextStringSimpleNode::measure 7.2, AndroidOwner:measureAndLayout 6.8, Constructing StaticLayout 5.3, Compose:recompose 4.0, AndroidOwner:draw 2.7
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 33.4 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 22 (3 with >= 3 ms); entry frame 33.4 + next 33.3 (from the entry: 33.4, 33.3, 1.1, 1.0); frames 83 ms, main thread 56 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 7.7, AndroidOwner:measureAndLayout 6.0, Constructing StaticLayout 4.6, TextLayout:initLayout 3.9, Compose:applyChanges 3.9, TextStringSimpleNode::measure 3.4
M type@x@r4-3: worst 19.2 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 48 (14 with >= 3 ms); entry frame 19.2 + next 1.0 (from the entry: 19.2, 1.0, 0.8, 3.7); frames 154 ms, main thread 115 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=63 row=63 fresh=20 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.0, AndroidOwner:measureAndLayout 3.5, Compose:recompose 3.3, AndroidOwner:draw 1.7, Compose:applyChanges 1.7, Constructing StaticLayout 1.7
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 31.8 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 26 (3 with >= 3 ms); entry frame 13.8 + next 2.6 (from the entry: 13.8, 2.6, 1.2, 1.1); frames 88 ms, main thread 64 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 9.9, AndroidOwner:draw 8.1, Compose:recompose 3.6, Compose:applyChanges 3.3, Constructing StaticLayout 2.8, TextStringSimpleNode::measure 2.5
M typef@x@r4: worst 24.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 49 (13 with >= 3 ms); entry frame 24.2 + next 24.1 (from the entry: 24.2, 24.1, 3.4, 3.3); frames 129 ms, main thread 93 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.4, AndroidOwner:measureAndLayout 5.6, Compose:recompose 3.2, Compose:applyChanges 2.0, Constructing StaticLayout 1.9, AndroidOwner:draw 1.3
  after fast type (x):  results
M clearf@x@r4: worst 12.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 12.1 + next 0.3 (from the entry: 12.1, 0.3, 0.6, 0.4); frames 23 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 2.3, Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.1, AndroidOwner:draw 1.7, Constructing StaticLayout 1.6, Compose:applyChanges 1.0
M type@base@r4-1: worst 30.3 ms CPU (rows composed in it 0); frames >16 5, >25 1, >30 1 of 45 (10 with >= 3 ms); entry frame 30.3 + next 1.0 (from the entry: 30.3, 1.0, 0.9, 1.3); frames 146 ms, main thread 117 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.1, Compose:recompose 5.2, AndroidOwner:draw 5.1, Compose:applyChanges 4.5, TextStringSimpleNode::measure 3.1, Constructing StaticLayout 3.0
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 29.2 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 23 (3 with >= 3 ms); entry frame 29.2 + next 29.1 (from the entry: 29.2, 29.1, 0.4, 0.3); frames 76 ms, main thread 49 ms; marks 
  worst frame self: TextStringSimpleNode::measure 11.0, AndroidOwner:measureAndLayout 5.7, AndroidOwner:draw 4.1, Compose:recompose 2.8, Constructing StaticLayout 1.9, Compose:applyChanges 1.9
M type@base@r4-2: worst 23.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 36 (7 with >= 3 ms); entry frame 23.6 + next 0.9 (from the entry: 23.6, 0.9, 1.0, 0.9); frames 67 ms, main thread 70 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.9, AndroidOwner:measureAndLayout 3.8, TextStringSimpleNode::measure 3.8, TextLayout:initLayout 3.6, Compose:recompose 3.1, AndroidOwner:draw 1.9
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 15.7 + next 15.6 (from the entry: 15.7, 15.6, 1.3, 1.2); frames 50 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.7, Compose:applyChanges 2.1, AndroidOwner:draw 1.8, Constructing StaticLayout 1.6
M type@base@r4-3: worst 16.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 41 (15 with >= 3 ms); entry frame 15.5 + next 3.5 (from the entry: 15.5, 3.5, 1.2, 1.0); frames 146 ms, main thread 110 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.1, AndroidOwner:measureAndLayout 4.8, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 0.8, Compose:applyChanges 0.8, Constructing StaticLayout 0.6
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 13.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 13.8 + next 13.7 (from the entry: 13.8, 13.7, 1.1, 1.0); frames 46 ms, main thread 36 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 2.4, Compose:recompose 2.4, Compose:applyChanges 1.8, Constructing StaticLayout 1.5, AndroidOwner:draw 1.5
M typef@base@r4: worst 15.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 44 (12 with >= 3 ms); entry frame 15.1 + next 15.0 (from the entry: 15.1, 15.0, 4.0, 3.9); frames 97 ms, main thread 73 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.0, Compose:recompose 2.7, TextStringSimpleNode::measure 2.6, AndroidOwner:draw 2.1, Constructing StaticLayout 1.8, Compose:applyChanges 1.7
  after fast type (base):  results
M clearf@base@r4: worst 24.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 24.6 + next 0.3 (from the entry: 24.6, 0.3, 0.4, 0.4); frames 35 ms, main thread 42 ms; marks 
  worst frame self: TextStringSimpleNode::measure 6.5, Constructing StaticLayout 5.5, AndroidOwner:draw 5.0, Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 1.2
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 12 | 23.6 / 23.8 / 32.7 | 16.1 | 0.8 | 10 | 3 | 142 (122–169) | 105 (92–117) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 12 | 24.8 / 25.2 / 40.6 | 17.1 | 0.5 | 11 | 2 | 146 (108–189) | 112 (87–135) | 8 / 8 / 8 / 25 / 5 / 57 / 57 / 16
type | x-hp | 12 | 25.1 / 25.9 / 37.7 | 19.9 | 1.0 | 10 | 4 | 150 (125–187) | 114 (94–141) | 8 / 8 / 8 / 25 / 5 / 56 / 56 / 18
type | x-hp+st | 12 | 26.8 / 28.4 / 54.5 | 16.4 | 0.4 | 18 | 10 | 129 (106–202) | 103 (96–140) | 8 / 8 / 8 / 0 / 5 / 60 / 60 / 18
type | x-hp+st+sx | 12 | 27.4 / 26.5 / 38.4 | 16.4 | 0.5 | 14 | 8 | 133 (110–167) | 107 (91–126) | 8 / 8 / 8 / 0 / 4 / 62 / 62 / 18
type | x-st | 12 | 22.6 / 25.2 / 56.2 | 15.2 | 0.5 | 11 | 4 | 150 (106–179) | 109 (94–123) | 8 / 8 / 8 / 0 / 5 / 58 / 58 / 20
clear | base | 12 | 15.5 / 19.7 / 33.7 | 15.5 | 15.3 | 6 | 4 | 51 (31–74) | 38 (32–48) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 12 | 16.1 / 18.8 / 33.4 | 15.1 | 13.1 | 4 | 4 | 44 (26–59) | 36 (32–43) | 2 / 2 / 2 / 5 / 1 / 14 / 14 / 8
clear | x-hp | 12 | 18.8 / 18.6 / 25.6 | 18.8 | 17.6 | 2 | 0 | 52 (28–62) | 41 (33–45) | 2 / 2 / 2 / 5 / 1 / 14 / 14 / 8
clear | x-hp+st | 12 | 16.0 / 16.8 / 25.7 | 16.0 | 14.8 | 1 | 0 | 48 (37–50) | 37 (32–41) | 2 / 2 / 2 / 0 / 1 / 14 / 14 / 8
clear | x-hp+st+sx | 12 | 17.9 / 19.7 / 28.0 | 17.9 | 5.3 | 5 | 0 | 36 (31–48) | 38 (32–43) | 2 / 2 / 2 / 0 / 1 / 14 / 14 / 8
clear | x-st | 12 | 16.5 / 17.2 / 22.7 | 16.2 | 14.7 | 0 | 0 | 49 (31–53) | 38 (34–42) | 2 / 2 / 2 / 0 / 1 / 14 / 14 / 8
typef | base | 4 | 11.9 / 11.8 / 16.6 | 11.9 | 7.7 | 0 | 0 | 80 (60–103) | 67 (59–79) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 4 | 21.8 / 22.6 / 30.1 | 21.8 | 21.6 | 2 | 1 | 121 (106–160) | 90 (82–110) | 8 / 8 / 8 / 30 / 5 / 49 / 49 / 10
typef | x-hp | 4 | 16.7 / 17.2 / 30.4 | 12.3 | 8.1 | 2 | 2 | 112 (76–140) | 83 (70–98) | 8 / 8 / 8 / 30 / 2 / 49 / 49 / 7
typef | x-hp+st | 4 | 11.7 / 14.0 / 28.3 | 9.0 | 8.9 | 2 | 0 | 79 (58–133) | 70 (58–91) | 8 / 8 / 8 / 0 / 2 / 49 / 49 / 4
typef | x-hp+st+sx | 4 | 17.1 / 17.4 / 32.2 | 14.8 | 14.7 | 4 | 2 | 92 (47–150) | 79 (54–105) | 8 / 8 / 8 / 0 / 2 / 46 / 46 / 4
typef | x-st | 4 | 9.4 / 17.8 / 46.3 | 6.2 | 6.2 | 2 | 2 | 70 (56–150) | 61 (52–102) | 8 / 8 / 8 / 0 / 0 / 49 / 49 / 4
clearf | base | 4 | 21.4 / 19.6 / 24.6 | 21.4 | 0.3 | 0 | 0 | 33 (23–35) | 42 (36–44) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 4 | 17.7 / 17.6 / 23.0 | 17.7 | 1.8 | 0 | 0 | 35 (25–44) | 38 (35–40) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-hp | 4 | 23.1 / 24.0 / 29.2 | 23.1 | 0.5 | 2 | 0 | 33 (29–39) | 43 (37–50) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-hp+st | 4 | 23.6 / 21.9 / 26.4 | 23.6 | 0.5 | 2 | 0 | 32 (26–36) | 40 (31–48) | 2 / 2 / 2 / 0 / 0 / 7 / 7 / 7
clearf | x-hp+st+sx | 4 | 17.6 / 17.9 / 25.6 | 17.6 | 0.3 | 1 | 0 | 26 (21–32) | 34 (31–41) | 2 / 2 / 2 / 0 / 0 / 7 / 7 / 7
clearf | x-st | 4 | 15.1 / 15.8 / 21.7 | 15.1 | 0.3 | 0 | 0 | 24 (21–30) | 32 (27–35) | 2 / 2 / 2 / 0 / 0 / 7 / 7 / 7
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 58
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4002', '6282', '7098', '7606', '8053', '8522', '8972', '9416', '9869', '10344', '10801', '11240', '12636', '13110', '13556', '14017', '14508', '14954', '15393', '15854', '16295', '16754']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 71
   skipped-frames events=71 max=204 total=4535
== Davey: 162
   davey events=162 max=3536ms median=903ms
== NativeLink: 22
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## ys33

```
part ys33; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  Intel(R) Xeon(R) Platinum 8370C CPU @ 2.80GHz
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 5858 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~kT18vDjnRWG9JxCHlpmGXg==/org.chyavorec.app-iSc9W4ii7y5q1bVV1gYmeQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 4194 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~7hp68zk5mowhVlxgDq5KVA==/org.chyavorec.app.b-50emvMJRUP_pwZs99--jrQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
X compile org.chyavorec.app (speed): Success
X compile org.chyavorec.app.b (speed): Success
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (base): 2446 results
SKIP clear@base@r1-1: no position
M type@base@r1-2: worst 1.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 10 ms, main thread 47 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 1.0
  after type 'любов' (base): 2446 results
SKIP clear@base@r1-2: no position
M type@base@r1-3: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r1-3: no position
M typef@base@r1: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.5
  after fast type (base): 2446 results
SKIP clearf@base@r1: no position
M type@x@r1-1: worst 1.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 10 ms, main thread 42 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.7
  after type 'приказ' (x): 2446 results
SKIP clear@x@r1-1: no position
M type@x@r1-2: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 34 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x): 2446 results
SKIP clear@x@r1-2: no position
M type@x@r1-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 34 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r1-3: no position
M typef@x@r1: worst 2.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 8 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  worst frame self: Choreographer#scheduleVsyncLocked 1.1, AndroidOwner:draw 0.9
  after fast type (x): 2446 results
SKIP clearf@x@r1: no position
M type@x-old@r1-1: worst 1.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 10 ms, main thread 45 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.6
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r1-1: no position
M type@x-old@r1-2: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 37 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r1-2: no position
M type@x-old@r1-3: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 41 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r1-3: no position
M typef@x-old@r1: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 33 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r1: no position
M type@x-fo@r1-1: worst 1.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 9 ms, main thread 38 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.9
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r1-1: no position
M type@x-fo@r1-2: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 8 ms, main thread 36 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.5
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r1-2: no position
M type@x-fo@r1-3: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r1-3: no position
M typef@x-fo@r1: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 35 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r1: no position
M type@x-nr@r1-1: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 8 ms, main thread 39 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r1-1: no position
M type@x-nr@r1-2: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r1-2: no position
M type@x-nr@r1-3: worst 1.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.6
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r1-3: no position
M typef@x-nr@r1: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 38 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r1: no position
M type@x-sx@r1-1: worst 1.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 10 ms, main thread 54 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.5
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r1-1: no position
M type@x-sx@r1-2: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 40 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r1-2: no position
M type@x-sx@r1-3: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 36 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r1-3: no position
M typef@x-sx@r1: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 33 ms; marks  [no input slice: from the trace start]
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r1: no position
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r2-1: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r2-1: no position
M type@x-sx@r2-2: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 37 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r2-2: no position
M type@x-sx@r2-3: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 37 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r2-3: no position
M typef@x-sx@r2: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.5
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r2: no position
M type@x-nr@r2-1: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r2-1: no position
M type@x-nr@r2-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r2-2: no position
M type@x-nr@r2-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 27 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r2-3: no position
M typef@x-nr@r2: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r2: no position
M type@x-fo@r2-1: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 30 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r2-1: no position
M type@x-fo@r2-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r2-2: no position
M type@x-fo@r2-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 35 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r2-3: no position
M typef@x-fo@r2: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 24 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r2: no position
M type@x-old@r2-1: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 34 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r2-1: no position
M type@x-old@r2-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 35 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r2-2: no position
M type@x-old@r2-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r2-3: no position
M typef@x-old@r2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 24 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r2: no position
M type@x@r2-1: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x): 2446 results
SKIP clear@x@r2-1: no position
M type@x@r2-2: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x): 2446 results
SKIP clear@x@r2-2: no position
M type@x@r2-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 49 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r2-3: no position
M typef@x@r2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 22 ms; marks  [no input slice: from the trace start]
  after fast type (x): 2446 results
SKIP clearf@x@r2: no position
M type@base@r2-1: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (base): 2446 results
SKIP clear@base@r2-1: no position
M type@base@r2-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after type 'любов' (base): 2446 results
SKIP clear@base@r2-2: no position
M type@base@r2-3: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r2-3: no position
M typef@base@r2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 21 ms; marks  [no input slice: from the trace start]
  after fast type (base): 2446 results
SKIP clearf@base@r2: no position
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (base): 2446 results
SKIP clear@base@r3-1: no position
M type@base@r3-2: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'любов' (base): 2446 results
SKIP clear@base@r3-2: no position
M type@base@r3-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 34 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r3-3: no position
M typef@base@r3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 19 ms; marks  [no input slice: from the trace start]
  after fast type (base): 2446 results
SKIP clearf@base@r3: no position
M type@x@r3-1: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 28 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x): 2446 results
SKIP clear@x@r3-1: no position
M type@x@r3-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x): 2446 results
SKIP clear@x@r3-2: no position
M type@x@r3-3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 27 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r3-3: no position
M typef@x@r3: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 27 ms; marks  [no input slice: from the trace start]
  after fast type (x): 2446 results
SKIP clearf@x@r3: no position
M type@x-old@r3-1: worst 1.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 36 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.7
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r3-1: no position
M type@x-old@r3-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 28 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r3-2: no position
M type@x-old@r3-3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 28 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r3-3: no position
M typef@x-old@r3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 27 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r3: no position
M type@x-fo@r3-1: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 34 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r3-1: no position
M type@x-fo@r3-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r3-2: no position
M type@x-fo@r3-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r3-3: no position
M typef@x-fo@r3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 21 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r3: no position
M type@x-nr@r3-1: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r3-1: no position
M type@x-nr@r3-2: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 35 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r3-2: no position
M type@x-nr@r3-3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 34 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r3-3: no position
M typef@x-nr@r3: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r3: no position
M type@x-sx@r3-1: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 28 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r3-1: no position
M type@x-sx@r3-2: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 35 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r3-2: no position
M type@x-sx@r3-3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r3-3: no position
M typef@x-sx@r3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r3: no position
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r4-1: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 27 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-sx): 2446 results
SKIP clear@x-sx@r4-1: no position
M type@x-sx@r4-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-sx): 2446 results
SKIP clear@x-sx@r4-2: no position
M type@x-sx@r4-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 31 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-sx): 2446 results
SKIP clear@x-sx@r4-3: no position
M typef@x-sx@r4: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 24 ms; marks  [no input slice: from the trace start]
  after fast type (x-sx): 2446 results
SKIP clearf@x-sx@r4: no position
M type@x-nr@r4-1: worst 1.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 28 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.5
  after type 'приказ' (x-nr): 2446 results
SKIP clear@x-nr@r4-1: no position
M type@x-nr@r4-2: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 7 ms, main thread 30 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-nr): 2446 results
SKIP clear@x-nr@r4-2: no position
M type@x-nr@r4-3: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-nr): 2446 results
SKIP clear@x-nr@r4-3: no position
M typef@x-nr@r4: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 22 ms; marks  [no input slice: from the trace start]
  after fast type (x-nr): 2446 results
SKIP clearf@x-nr@r4: no position
M type@x-fo@r4-1: worst 0.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 32 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 0.5
  after type 'приказ' (x-fo): 2446 results
SKIP clear@x-fo@r4-1: no position
M type@x-fo@r4-2: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-fo): 2446 results
SKIP clear@x-fo@r4-2: no position
M type@x-fo@r4-3: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 24 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-fo): 2446 results
SKIP clear@x-fo@r4-3: no position
M typef@x-fo@r4: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 4 ms, main thread 21 ms; marks  [no input slice: from the trace start]
  after fast type (x-fo): 2446 results
SKIP clearf@x-fo@r4: no position
M type@x-old@r4-1: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 36 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x-old): 2446 results
SKIP clear@x-old@r4-1: no position
M type@x-old@r4-2: worst 0.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x-old): 2446 results
SKIP clear@x-old@r4-2: no position
M type@x-old@r4-3: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 30 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x-old): 2446 results
SKIP clear@x-old@r4-3: no position
M typef@x-old@r4: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 29 ms; marks  [no input slice: from the trace start]
  after fast type (x-old): 2446 results
SKIP clearf@x-old@r4: no position
M type@x@r4-1: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 28 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (x): 2446 results
SKIP clear@x@r4-1: no position
M type@x@r4-2: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'любов' (x): 2446 results
SKIP clear@x@r4-2: no position
M type@x@r4-3: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 27 ms; marks  [no input slice: from the trace start]
  after type 'мария' (x): 2446 results
SKIP clear@x@r4-3: no position
M typef@x@r4: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 25 ms; marks  [no input slice: from the trace start]
  after fast type (x): 2446 results
SKIP clearf@x@r4: no position
M type@base@r4-1: worst 0.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 6 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'приказ' (base): 2446 results
SKIP clear@base@r4-1: no position
M type@base@r4-2: worst 0.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 27 ms; marks  [no input slice: from the trace start]
  after type 'любов' (base): 2446 results
SKIP clear@base@r4-2: no position
M type@base@r4-3: worst 0.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 26 ms; marks  [no input slice: from the trace start]
  after type 'мария' (base): 2446 results
SKIP clear@base@r4-3: no position
M typef@base@r4: worst 0.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 5 ms, main thread 22 ms; marks  [no input slice: from the trace start]
  after fast type (base): 2446 results
SKIP clearf@base@r4: no position
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 12 | 0.6 / 0.7 / 1.3 | 0.0 | 0.0 | 0 | 0 | 5 (5–6) | 26 (26–30) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 12 | 0.6 / 0.7 / 1.3 | 0.0 | 0.0 | 0 | 0 | 6 (5–6) | 28 (27–34) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-fo | 12 | 0.6 / 0.8 / 1.6 | 0.0 | 0.0 | 0 | 0 | 6 (5–7) | 31 (27–35) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-nr | 12 | 0.7 / 0.7 / 1.4 | 0.0 | 0.0 | 0 | 0 | 6 (5–7) | 30 (28–33) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-old | 12 | 0.6 / 0.7 / 1.3 | 0.0 | 0.0 | 0 | 0 | 6 (5–6) | 34 (29–36) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x-sx | 12 | 0.6 / 0.7 / 1.1 | 0.0 | 0.0 | 0 | 0 | 6 (5–7) | 33 (27–37) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | base | 4 | 0.7 / 0.7 / 0.9 | 0.0 | 0.0 | 0 | 0 | 5 (4–5) | 22 (20–25) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 4 | 0.7 / 1.1 / 2.6 | 0.0 | 0.0 | 0 | 0 | 5 (5–7) | 26 (23–30) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-fo | 4 | 0.5 / 0.6 / 0.8 | 0.0 | 0.0 | 0 | 0 | 5 (4–6) | 23 (21–32) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-nr | 4 | 0.7 / 0.7 / 0.9 | 0.0 | 0.0 | 0 | 0 | 5 (5–6) | 25 (22–35) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-old | 4 | 0.6 / 0.6 / 0.7 | 0.0 | 0.0 | 0 | 0 | 5 (4–5) | 28 (25–32) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x-sx | 4 | 0.7 / 0.7 / 0.9 | 0.0 | 0.0 | 0 | 0 | 5 (4–6) | 25 (24–31) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 0
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4902', '8283', '8868', '9264', '9878', '10227', '10615', '10967', '11305', '11634', '11973', '12334', '13441', '13826', '14159', '14494', '14826', '15176', '15508', '15852', '16230', '16579']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 97
   skipped-frames events=97 max=157 total=6759
== Davey: 184
   davey events=184 max=4705ms median=990ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'FATAL': 1} → crashes.txt
```

## ys36x

```
part ys36x; APK: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 474be27 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW + w29-exp.patch, DEBUG ONLY: variants behind launch flags) size 4701986 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 7763 64-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 5468 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~f0CKcMA5R1C_4S2rnibeYA==/org.chyavorec.app--YKJCgfunkuFCCvR3Yuvlw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~Wz3gMtsmmknmebtmaM7TFQ==/org.chyavorec.app.b-EyEmrkBwF93XKyaN6FaT_Q==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 4579 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~Wz3gMtsmmknmebtmaM7TFQ==/org.chyavorec.app.b-EyEmrkBwF93XKyaN6FaT_Q==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~5y0ZMg6HCbFJpKjfJviy3Q==/org.pc.helper-MBVRA-DRpT_znelmIFu6Cg==/base.apk| x86_64: [status=run-from-apk] [reason=unknown] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
X compile org.chyavorec.app (speed): Success
X compile org.chyavorec.app.b (speed): Success
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 28.2 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 43 (12 with >= 3 ms); entry frame 28.2 + next 1.4 (from the entry: 28.2, 1.4, 1.3, 1.2); frames 154 ms, main thread 122 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.7, Constructing StaticLayout 4.5, TextStringSimpleNode::measure 4.0, Compose:recompose 2.9, AndroidOwner:draw 2.2, Compose:applyChanges 2.1
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 15.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 15.8 + next 1.6 (from the entry: 15.8, 1.6, 1.3, 0.4); frames 29 ms, main thread 39 ms; marks 
  worst frame self: TextStringSimpleNode::measure 3.1, AndroidOwner:measureAndLayout 2.7, Compose:recompose 2.5, AndroidOwner:draw 2.0, Compose:applyChanges 1.9, Constructing StaticLayout 1.8
M type@base@r1-2: worst 37.4 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 39 (10 with >= 3 ms); entry frame 14.6 + next 0.5 (from the entry: 14.6, 0.5, 0.3, 1.8); frames 138 ms, main thread 99 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 14.0, AndroidOwner:measureAndLayout 7.8, AndroidOwner:draw 3.9, Compose:recompose 3.3, TextLayout:initLayout 2.8, Compose:applyChanges 2.2
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 18.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 18.0 + next 17.9 (from the entry: 18.0, 17.9, 0.5, 0.4); frames 52 ms, main thread 40 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 3.2, Compose:recompose 2.9, AndroidOwner:draw 2.5, Compose:applyChanges 2.2, Constructing StaticLayout 2.0
M type@base@r1-3: worst 25.0 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 41 (11 with >= 3 ms); entry frame 25.0 + next 0.9 (from the entry: 25.0, 0.9, 0.9, 1.1); frames 139 ms, main thread 117 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.5, TextStringSimpleNode::measure 4.4, Compose:recompose 4.2, Constructing StaticLayout 2.4, Compose:applyChanges 2.0, AndroidOwner:draw 1.8
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 30.6 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 22 (6 with >= 3 ms); entry frame 30.6 + next 30.4 (from the entry: 30.6, 30.4, 1.2, 1.1); frames 88 ms, main thread 59 ms; marks 
  worst frame self: TextStringSimpleNode::measure 9.2, AndroidOwner:measureAndLayout 4.1, AndroidOwner:draw 3.3, Compose:applyChanges 3.2, Compose:recompose 3.1, traversal 3.1
M typef@base@r1: worst 18.7 ms CPU (rows composed in it 0); frames >16 4, >25 0, >30 0 of 45 (10 with >= 3 ms); entry frame 16.3 + next 16.2 (from the entry: 16.3, 16.2, 4.8, 4.7); frames 122 ms, main thread 86 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.6, TextStringSimpleNode::measure 2.7, Compose:recompose 2.5, Constructing StaticLayout 1.9, Compose:applyChanges 1.9, AndroidOwner:draw 1.8
  after fast type (base):  results
M clearf@base@r1: worst 27.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 22 (3 with >= 3 ms); entry frame 27.2 + next 0.5 (from the entry: 27.2, 0.5, 0.4, 0.6); frames 43 ms, main thread 52 ms; marks 
  worst frame self: TextStringSimpleNode::measure 6.6, Compose:recompose 5.2, TextLayout:initLayout 4.7, AndroidOwner:measureAndLayout 4.3, Constructing StaticLayout 2.1, AndroidOwner:draw 2.1
M type@x@r1-1: worst 21.5 ms CPU (rows composed in it 7); frames >16 4, >25 0, >30 0 of 52 (17 with >= 3 ms); entry frame 14.3 + next 7.4 (from the entry: 14.3, 7.4, 7.3, 0.6); frames 180 ms, main thread 133 ms; marks scr=9 bar=9 sin=9 chip=30 sug=6 item=63 row=63 fresh=21 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.7, AndroidOwner:measureAndLayout 4.2, Compose:recompose 3.1, AndroidOwner:draw 2.7, Constructing StaticLayout 2.6, Compose:applyChanges 2.2
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 17.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 17.7 + next 0.7 (from the entry: 17.7, 0.7, 0.5, 0.4); frames 30 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:recompose 6.1, Compose:applyChanges 4.2, TextStringSimpleNode::measure 2.0, AndroidOwner:measureAndLayout 1.9, Constructing StaticLayout 1.3, AndroidOwner:draw 1.0
M type@x@r1-2: worst 34.6 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 43 (8 with >= 3 ms); entry frame 13.2 + next 0.5 (from the entry: 13.2, 0.5, 0.5, 0.4); frames 128 ms, main thread 95 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=53 row=53 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.1, AndroidOwner:measureAndLayout 8.2, AndroidOwner:draw 4.4, TextStringSimpleNode::measure 4.2, TextLayout:initLayout 3.6, Compose:applyChanges 2.1
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 15.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (5 with >= 3 ms); entry frame 15.7 + next 15.6 (from the entry: 15.7, 15.6, 0.8, 0.6); frames 51 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 2.8, Compose:recompose 2.3, AndroidOwner:draw 1.9, Constructing StaticLayout 1.9, Compose:applyChanges 1.8
M type@x@r1-3: worst 43.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 44 (10 with >= 3 ms); entry frame 43.4 + next 0.9 (from the entry: 43.4, 0.9, 0.9, 2.0); frames 151 ms, main thread 133 ms; marks scr=7 bar=7 sin=7 chip=25 sug=5 item=52 row=52 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 11.2, TextStringSimpleNode::measure 10.0, Constructing StaticLayout 8.9, Compose:recompose 6.2, Compose:applyChanges 2.9, AndroidOwner:draw 2.2
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 24.3 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 9.3 + next 1.2 (from the entry: 9.3, 1.2, 1.9, 1.7); frames 68 ms, main thread 51 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Constructing StaticLayout 6.9, TextStringSimpleNode::measure 4.2, Compose:recompose 3.5, AndroidOwner:draw 3.4, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.8
M typef@x@r1: worst 6.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 49 (9 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 64 ms, main thread 65 ms; marks scr=7 bar=7 sin=7 chip=30 item=42 row=42 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.0, Compose:recompose 1.3
  after fast type (x):  results
M clearf@x@r1: worst 11.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 11.5 + next 0.3 (from the entry: 11.5, 0.3, 0.5, 0.4); frames 21 ms, main thread 29 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.1, Compose:recompose 2.0, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4, Compose:applyChanges 1.0
M type@x-old@r1-1: worst 22.1 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 41 (9 with >= 3 ms); entry frame 22.1 + next 0.4 (from the entry: 22.1, 0.4, 0.5, 0.4); frames 128 ms, main thread 100 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=63 row=21 fresh=21 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.5, Compose:recompose 5.4, AndroidOwner:measureAndLayout 3.0, AndroidOwner:draw 2.1, Constructing StaticLayout 2.1, Compose:applyChanges 1.8
  after type 'приказ' (x-old): 250 results
M clear@x-old@r1-1: worst 26.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 19 (1 with >= 3 ms); entry frame 26.4 + next 0.5 (from the entry: 26.4, 0.5, 0.4, 0.6); frames 36 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 5.6, Compose:recompose 5.3, Compose:applyChanges 4.9, AndroidOwner:draw 4.2, Constructing StaticLayout 2.8, TextStringSimpleNode::measure 2.3
M type@x-old@r1-2: worst 20.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 37 (4 with >= 3 ms); entry frame 12.1 + next 0.4 (from the entry: 12.1, 0.4, 0.3, 0.7); frames 91 ms, main thread 73 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=56 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.4, AndroidOwner:measureAndLayout 3.4, Constructing StaticLayout 3.3, Compose:recompose 3.2, AndroidOwner:draw 2.2, Compose:applyChanges 2.1
  after type 'любов' (x-old): 196 results
M clear@x-old@r1-2: worst 12.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 12.8 + next 12.6 (from the entry: 12.8, 12.6, 1.7, 1.5); frames 43 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.1, Compose:recompose 1.9, Compose:applyChanges 1.7, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4
M type@x-old@r1-3: worst 40.3 ms CPU (rows composed in it 7); frames >16 3, >25 3, >30 3 of 40 (10 with >= 3 ms); entry frame 35.8 + next 0.6 (from the entry: 35.8, 0.6, 0.4, 0.6); frames 187 ms, main thread 134 ms; marks scr=7 bar=7 sin=7 chip=25 sug=3 item=60 row=18 fresh=18 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.8, TextStringSimpleNode::measure 9.4, AndroidOwner:draw 8.2, AndroidOwner:measureAndLayout 7.2, Compose:applyChanges 1.7, Constructing StaticLayout 1.5
  after type 'мария' (x-old): 44 results
M clear@x-old@r1-3: worst 11.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (4 with >= 3 ms); entry frame 11.8 + next 11.6 (from the entry: 11.8, 11.6, 1.4, 1.3); frames 44 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.7, Compose:recompose 1.6, Constructing StaticLayout 1.3, Compose:applyChanges 1.3
M typef@x-old@r1: worst 43.6 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 47 (12 with >= 3 ms); entry frame 43.6 + next 43.5 (from the entry: 43.6, 43.5, 15.6, 15.5); frames 194 ms, main thread 125 ms; marks scr=7 bar=7 sin=7 chip=30 sug=4 item=42 row=12 fresh=12 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.2, AndroidOwner:draw 7.8, Compose:recompose 7.5, AndroidOwner:measureAndLayout 7.2, TextStringSimpleNode::measure 5.7, Compose:onForgotten 3.1
  after fast type (x-old):  results
M clearf@x-old@r1: worst 14.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 14.9 + next 0.3 (from the entry: 14.9, 0.3, 0.4, 0.3); frames 25 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 3.6, TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 2.4, Constructing StaticLayout 2.0, AndroidOwner:draw 1.4, Compose:applyChanges 1.1
M type@x-fo@r1-1: worst 33.0 ms CPU (rows composed in it 7); frames >16 3, >25 2, >30 2 of 46 (10 with >= 3 ms); entry frame 12.5 + next 3.1 (from the entry: 12.5, 3.1, 0.5, 0.5); frames 150 ms, main thread 123 ms; marks scr=9 bar=9 sin=9 chip=30 sug=6 item=61 row=61 fresh=21 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 5.8, TextStringSimpleNode::measure 5.7, AndroidOwner:measureAndLayout 4.9, TextLayout:initLayout 4.7, Compose:recompose 3.9, AndroidOwner:draw 3.2
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r1-1: worst 40.6 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 19 (2 with >= 3 ms); entry frame 40.6 + next 0.8 (from the entry: 40.6, 0.8, 0.6, 0.5); frames 53 ms, main thread 59 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 10.4, AndroidOwner:measureAndLayout 8.3, Constructing StaticLayout 6.7, Compose:recompose 4.9, AndroidOwner:draw 4.6, Compose:applyChanges 4.2
M type@x-fo@r1-2: worst 15.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 39 (9 with >= 3 ms); entry frame 15.6 + next 1.1 (from the entry: 15.6, 1.1, 1.1, 1.3); frames 66 ms, main thread 70 ms; marks scr=7 bar=7 sin=7 chip=25 sug=5 item=46 row=46 fresh=8 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.3, AndroidOwner:measureAndLayout 3.0, Compose:recompose 2.5, AndroidOwner:draw 2.2, Compose:applyChanges 1.8, Constructing StaticLayout 1.6
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r1-2: worst 17.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 17.1 + next 16.9 (from the entry: 17.1, 16.9, 1.5, 1.3); frames 54 ms, main thread 41 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 2.8, Compose:recompose 2.6, Compose:applyChanges 2.5, AndroidOwner:draw 2.0, Constructing StaticLayout 1.8
M type@x-fo@r1-3: worst 25.5 ms CPU (rows composed in it 7); frames >16 4, >25 2, >30 0 of 42 (13 with >= 3 ms); entry frame 12.3 + next 12.2 (from the entry: 12.3, 12.2, 0.4, 0.7); frames 172 ms, main thread 112 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=61 row=61 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.5, Compose:applyChanges 4.7, Compose:onForgotten 3.3, AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.7, AndroidOwner:draw 2.0
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r1-3: worst 17.8 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 17.8 + next 17.6 (from the entry: 17.8, 17.6, 1.7, 1.6); frames 56 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 3.2, Compose:recompose 2.8, AndroidOwner:draw 2.4, Compose:applyChanges 2.4, Constructing StaticLayout 1.9
M typef@x-fo@r1: worst 18.9 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 48 (13 with >= 3 ms); entry frame 18.9 + next 18.8 (from the entry: 18.9, 18.8, 4.2, 4.1); frames 116 ms, main thread 85 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=47 row=47 fresh=11 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.8, AndroidOwner:measureAndLayout 3.7, AndroidOwner:draw 3.5, Compose:recompose 2.4, Constructing StaticLayout 2.2, Compose:applyChanges 2.0
  after fast type (x-fo):  results
M clearf@x-fo@r1: worst 14.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 14.4 + next 0.5 (from the entry: 14.4, 0.5, 0.4, 0.3); frames 24 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.8, Compose:recompose 2.7, TextStringSimpleNode::measure 2.5, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4, Compose:applyChanges 1.1
M type@x-nr@r1-1: worst 45.6 ms CPU (rows composed in it 7); frames >16 7, >25 2, >30 2 of 49 (16 with >= 3 ms); entry frame 20.4 + next 0.4 (from the entry: 20.4, 0.4, 0.6, 0.4); frames 254 ms, main thread 175 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=63 row=26 fresh=26 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 10.9, AndroidOwner:draw 9.3, Compose:recompose 7.2, AndroidOwner:measureAndLayout 6.1, Constructing StaticLayout 4.2, draw-VRI[MainActivity] 3.1
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r1-1: worst 15.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 20 (2 with >= 3 ms); entry frame 15.0 + next 15.0 (from the entry: 15.0, 15.0, 0.4, 0.3); frames 39 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: Compose:recompose 2.7, TextStringSimpleNode::measure 2.6, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 2.0, Constructing StaticLayout 1.8, AndroidOwner:draw 1.5
M type@x-nr@r1-2: worst 29.5 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 43 (7 with >= 3 ms); entry frame 29.5 + next 0.4 (from the entry: 29.5, 0.4, 0.3, 0.5); frames 94 ms, main thread 98 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=55 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.0, AndroidOwner:measureAndLayout 6.8, Compose:applyChanges 6.3, Compose:recompose 3.2, Constructing StaticLayout 2.3, AndroidOwner:draw 2.3
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r1-2: worst 18.4 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (4 with >= 3 ms); entry frame 18.4 + next 18.2 (from the entry: 18.4, 18.2, 1.6, 1.4); frames 56 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 3.0, Compose:recompose 2.9, Compose:applyChanges 2.6, Constructing StaticLayout 2.1, AndroidOwner:draw 2.1
M type@x-nr@r1-3: worst 18.2 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 45 (10 with >= 3 ms); entry frame 18.2 + next 0.2 (from the entry: 18.2, 0.2, 1.0, 0.8); frames 142 ms, main thread 107 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=55 row=19 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 3.3, AndroidOwner:draw 2.8, Compose:recompose 2.5, Compose:applyChanges 2.4, Constructing StaticLayout 1.7
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r1-3: worst 15.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (4 with >= 3 ms); entry frame 15.0 + next 14.9 (from the entry: 15.0, 14.9, 1.2, 1.1); frames 55 ms, main thread 49 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.7, Compose:recompose 2.5, TextStringSimpleNode::measure 2.4, AndroidOwner:draw 2.0, Compose:applyChanges 2.0, Constructing StaticLayout 1.9
M typef@x-nr@r1: worst 14.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 50 (11 with >= 3 ms); entry frame 14.4 + next 14.1 (from the entry: 14.4, 14.1, 4.8, 4.1); frames 111 ms, main thread 82 ms; marks scr=7 bar=7 sin=7 chip=25 sug=5 item=42 row=7 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 2.0, Compose:applyChanges 1.6, Constructing StaticLayout 1.3
  after fast type (x-nr):  results
M clearf@x-nr@r1: worst 11.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 11.8 + next 0.3 (from the entry: 11.8, 0.3, 0.4, 0.4); frames 22 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.3, Compose:recompose 1.9, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4, Compose:applyChanges 1.0
M type@x-sx@r1-1: worst 23.7 ms CPU (rows composed in it 7); frames >16 6, >25 0, >30 0 of 49 (14 with >= 3 ms); entry frame 13.5 + next 0.4 (from the entry: 13.5, 0.4, 0.6, 0.5); frames 187 ms, main thread 131 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=63 row=63 fresh=26 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.7, AndroidOwner:measureAndLayout 4.4, Compose:recompose 3.8, AndroidOwner:draw 2.7, Constructing StaticLayout 2.6, Compose:applyChanges 2.5
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r1-1: worst 16.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 16.7 + next 0.7 (from the entry: 16.7, 0.7, 0.6, 0.4); frames 28 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 3.2, Compose:recompose 2.7, AndroidOwner:draw 2.1, Compose:applyChanges 2.1, Constructing StaticLayout 1.7
M type@x-sx@r1-2: worst 16.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 46 (8 with >= 3 ms); entry frame 14.9 + next 0.5 (from the entry: 14.9, 0.5, 0.7, 0.5); frames 78 ms, main thread 89 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=56 row=56 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.4, Compose:recompose 3.3, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.4, Constructing StaticLayout 1.7, AndroidOwner:draw 1.3
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r1-2: worst 19.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 21 (4 with >= 3 ms); entry frame 19.2 + next 19.1 (from the entry: 19.2, 19.1, 0.4, 0.3); frames 52 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Constructing StaticLayout 3.7, Compose:recompose 3.4, TextStringSimpleNode::measure 3.1, AndroidOwner:measureAndLayout 2.9, AndroidOwner:draw 2.7, Compose:applyChanges 2.0
M type@x-sx@r1-3: worst 17.9 ms CPU (rows composed in it 8); frames >16 2, >25 0, >30 0 of 45 (12 with >= 3 ms); entry frame 14.5 + next 0.4 (from the entry: 14.5, 0.4, 0.5, 0.4); frames 136 ms, main thread 101 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=63 row=63 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.6, Compose:recompose 4.8, Compose:applyChanges 2.0, AndroidOwner:measureAndLayout 1.8, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r1-3: worst 10.8 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 10.8 + next 10.7 (from the entry: 10.8, 10.7, 0.5, 0.4); frames 35 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 1.9, AndroidOwner:draw 1.7, Compose:recompose 1.6, Compose:applyChanges 1.3, Constructing StaticLayout 1.0
M typef@x-sx@r1: worst 8.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 54 (6 with >= 3 ms); entry frame 8.5 + next 0.3 (from the entry: 8.5, 0.3, 0.3, 2.9); frames 64 ms, main thread 67 ms; marks scr=7 bar=7 sin=7 chip=30 item=42 row=42 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.3, Recomposer:recompose 2.5, Compose:recompose 1.4, AndroidOwner:measureAndLayout 0.5
  after fast type (x-sx):  results
M clearf@x-sx@r1: worst 15.1 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 15.1 + next 0.4 (from the entry: 15.1, 0.4, 0.5, 0.5); frames 28 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 3.8, Compose:recompose 3.2, TextStringSimpleNode::measure 2.4, Compose:applyChanges 1.7, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r2-1: worst 22.7 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 50 (14 with >= 3 ms); entry frame 16.5 + next 0.4 (from the entry: 16.5, 0.4, 0.5, 0.4); frames 170 ms, main thread 120 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=53 row=53 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.4, AndroidOwner:measureAndLayout 4.2, Compose:recompose 3.4, Constructing StaticLayout 3.0, AndroidOwner:draw 2.9, Compose:applyChanges 2.4
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r2-1: worst 22.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 22.2 + next 22.0 (from the entry: 22.2, 22.0, 0.5, 0.4); frames 55 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 7.2, Compose:recompose 3.8, TextStringSimpleNode::measure 2.9, Constructing StaticLayout 2.8, AndroidOwner:draw 2.2, Compose:applyChanges 1.9
M type@x-sx@r2-2: worst 28.9 ms CPU (rows composed in it 7); frames >16 3, >25 3, >30 0 of 42 (10 with >= 3 ms); entry frame 28.6 + next 0.6 (from the entry: 28.6, 0.6, 0.5, 0.6); frames 134 ms, main thread 109 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=46 row=46 fresh=14 [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.6, TextStringSimpleNode::measure 5.2, AndroidOwner:measureAndLayout 3.6, Recomposer:recompose 3.4, Compose:applyChanges 2.1, Constructing StaticLayout 1.9
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r2-2: worst 25.1 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 21 (3 with >= 3 ms); entry frame 25.1 + next 24.9 (from the entry: 25.1, 24.9, 0.6, 0.4); frames 62 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 5.7, Compose:recompose 5.4, TextStringSimpleNode::measure 4.7, Constructing StaticLayout 3.8, Compose:applyChanges 2.1, AndroidOwner:draw 1.4
M type@x-sx@r2-3: worst 28.9 ms CPU (rows composed in it 6); frames >16 5, >25 2, >30 0 of 46 (12 with >= 3 ms); entry frame 21.6 + next 0.6 (from the entry: 21.6, 0.6, 0.5, 0.5); frames 175 ms, main thread 124 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 10.2, AndroidOwner:measureAndLayout 5.2, Compose:applyChanges 5.1, Compose:recompose 3.4, AndroidOwner:draw 1.7, Constructing StaticLayout 1.4
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r2-3: worst 16.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 20 (4 with >= 3 ms); entry frame 16.0 + next 15.8 (from the entry: 16.0, 15.8, 1.0, 0.9); frames 53 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 2.8, Compose:recompose 2.5, Constructing StaticLayout 2.2, Compose:applyChanges 2.1, AndroidOwner:draw 1.6
M typef@x-sx@r2: worst 17.8 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 53 (13 with >= 3 ms); entry frame 17.8 + next 17.7 (from the entry: 17.8, 17.7, 3.2, 3.1); frames 121 ms, main thread 89 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=49 row=49 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.5, TextStringSimpleNode::measure 3.2, Compose:recompose 2.8, AndroidOwner:draw 2.3, Constructing StaticLayout 2.2, Compose:applyChanges 2.1
  after fast type (x-sx):  results
M clearf@x-sx@r2: worst 27.9 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 24 (2 with >= 3 ms); entry frame 27.9 + next 0.5 (from the entry: 27.9, 0.5, 0.4, 0.4); frames 39 ms, main thread 47 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 9.2, AndroidOwner:measureAndLayout 6.1, AndroidOwner:draw 5.4, Constructing StaticLayout 2.8, Compose:recompose 2.2, Compose:applyChanges 1.1
M type@x-nr@r2-1: worst 29.0 ms CPU (rows composed in it 5); frames >16 4, >25 2, >30 0 of 51 (11 with >= 3 ms); entry frame 13.4 + next 0.8 (from the entry: 13.4, 0.8, 1.4, 1.3); frames 189 ms, main thread 141 ms; marks scr=8 bar=8 sin=8 chip=30 sug=6 item=53 row=23 fresh=23 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.3, Compose:applyChanges 5.1, AndroidOwner:draw 5.1, AndroidOwner:measureAndLayout 3.6, Compose:recompose 3.6, Constructing StaticLayout 2.4
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r2-1: worst 24.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 24.8 + next 0.4 (from the entry: 24.8, 0.4, 0.3, 0.6); frames 33 ms, main thread 43 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.9, TextStringSimpleNode::measure 4.8, Compose:applyChanges 4.1, AndroidOwner:draw 2.9, Compose:recompose 2.4, Constructing StaticLayout 1.8
M type@x-nr@r2-2: worst 19.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 45 (5 with >= 3 ms); entry frame 12.5 + next 0.3 (from the entry: 12.5, 0.3, 0.5, 0.4); frames 69 ms, main thread 77 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=56 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 3.8, Compose:recompose 3.1, AndroidOwner:draw 2.7, Compose:applyChanges 2.2, Constructing StaticLayout 2.1
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r2-2: worst 11.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (5 with >= 3 ms); entry frame 11.6 + next 11.5 (from the entry: 11.6, 11.5, 1.0, 0.9); frames 41 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.6, Compose:recompose 1.9, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.3, Constructing StaticLayout 1.1
M type@x-nr@r2-3: worst 15.6 ms CPU (rows composed in it 4); frames >16 0, >25 0, >30 0 of 46 (9 with >= 3 ms); entry frame 11.9 + next 0.3 (from the entry: 11.9, 0.3, 0.2, 0.5); frames 117 ms, main thread 86 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=49 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.0, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.8, AndroidOwner:draw 1.9, Compose:applyChanges 1.8, Constructing StaticLayout 1.5
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r2-3: worst 14.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 14.7 + next 14.6 (from the entry: 14.7, 14.6, 1.2, 1.1); frames 45 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.9, AndroidOwner:draw 2.5, TextStringSimpleNode::measure 2.3, Compose:recompose 2.1, Compose:applyChanges 1.8, Constructing StaticLayout 1.6
M typef@x-nr@r2: worst 30.0 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 1 of 51 (8 with >= 3 ms); entry frame 30.0 + next 30.0 (from the entry: 30.0, 30.0, 2.2, 2.1); frames 145 ms, main thread 99 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=49 row=7 fresh=7 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 8.2, Compose:recompose 7.2, TextStringSimpleNode::measure 5.8, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 2.2, AndroidOwner:draw 1.9
  after fast type (x-nr):  results
M clearf@x-nr@r2: worst 12.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 12.2 + next 0.8 (from the entry: 12.2, 0.8, 0.6, 0.4); frames 23 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.5, Compose:recompose 2.1, Constructing StaticLayout 1.6, AndroidOwner:draw 1.4, Compose:applyChanges 1.0
M type@x-fo@r2-1: worst 22.2 ms CPU (rows composed in it 7); frames >16 4, >25 0, >30 0 of 41 (17 with >= 3 ms); entry frame 15.2 + next 0.4 (from the entry: 15.2, 0.4, 0.6, 0.5); frames 185 ms, main thread 129 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=56 row=56 fresh=26 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.4, AndroidOwner:measureAndLayout 4.2, Compose:recompose 3.5, Constructing StaticLayout 2.7, AndroidOwner:draw 2.7, Compose:applyChanges 2.4
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r2-1: worst 13.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 13.9 + next 0.4 (from the entry: 13.9, 0.4, 0.3, 0.5); frames 25 ms, main thread 31 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.6, Compose:recompose 2.3, Compose:applyChanges 1.9, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4
M type@x-fo@r2-2: worst 14.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 37 (9 with >= 3 ms); entry frame 13.5 + next 0.4 (from the entry: 13.5, 0.4, 0.7, 0.6); frames 95 ms, main thread 77 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=49 row=49 fresh=15 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 3.2, Compose:recompose 2.2, AndroidOwner:draw 2.1, Compose:applyChanges 1.6, Constructing StaticLayout 1.5
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r2-2: worst 17.3 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 17.3 + next 17.2 (from the entry: 17.3, 17.2, 1.5, 1.4); frames 52 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 2.8, Constructing StaticLayout 2.6, Compose:recompose 2.5, Compose:applyChanges 2.1, AndroidOwner:draw 2.1
M type@x-fo@r2-3: worst 18.7 ms CPU (rows composed in it 13); frames >16 3, >25 0, >30 0 of 39 (10 with >= 3 ms); entry frame 17.3 + next 0.5 (from the entry: 17.3, 0.5, 0.4, 0.6); frames 121 ms, main thread 91 ms; marks scr=7 bar=7 sin=7 chip=20 sug=3 item=60 row=60 fresh=18 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.9, TextStringSimpleNode::measure 3.6, Compose:recompose 3.5, AndroidOwner:draw 2.2, Compose:applyChanges 1.9, Constructing StaticLayout 1.8
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r2-3: worst 11.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 11.6 + next 11.5 (from the entry: 11.6, 11.5, 0.5, 0.4); frames 40 ms, main thread 32 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.7, Compose:recompose 1.6, Compose:applyChanges 1.4, Constructing StaticLayout 1.1
M typef@x-fo@r2: worst 33.4 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 46 (13 with >= 3 ms); entry frame 33.4 + next 33.3 (from the entry: 33.4, 33.3, 4.6, 4.5); frames 141 ms, main thread 99 ms; marks scr=8 bar=8 sin=8 chip=30 sug=4 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.0, Compose:recompose 6.2, Compose:applyChanges 5.7, AndroidOwner:measureAndLayout 3.9, TextLayout:initLayout 3.5, Constructing StaticLayout 3.2
  after fast type (x-fo):  results
M clearf@x-fo@r2: worst 13.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 13.6 + next 0.4 (from the entry: 13.6, 0.4, 0.5, 0.4); frames 24 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:draw 2.9, Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.2, Constructing StaticLayout 1.4, Compose:applyChanges 1.1
M type@x-old@r2-1: worst 31.0 ms CPU (rows composed in it 7); frames >16 5, >25 1, >30 1 of 42 (20 with >= 3 ms); entry frame 31.0 + next 9.2 (from the entry: 31.0, 9.2, 9.2, 0.5); frames 213 ms, main thread 149 ms; marks scr=10 bar=10 sin=10 chip=30 sug=7 item=66 row=25 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.2, AndroidOwner:measureAndLayout 5.5, AndroidOwner:draw 5.1, Compose:applyChanges 4.9, Compose:recompose 3.6, Constructing StaticLayout 3.2
  after type 'приказ' (x-old): 250 results
M clear@x-old@r2-1: worst 17.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 17.8 + next 0.7 (from the entry: 17.8, 0.7, 0.6, 0.5); frames 29 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 3.6, AndroidOwner:measureAndLayout 3.5, Compose:recompose 2.9, Constructing StaticLayout 2.5, Compose:applyChanges 2.1, AndroidOwner:draw 1.8
M type@x-old@r2-2: worst 32.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 36 (5 with >= 3 ms); entry frame 32.4 + next 0.4 (from the entry: 32.4, 0.4, 0.3, 0.6); frames 100 ms, main thread 86 ms; marks scr=7 bar=7 sin=7 chip=25 sug=3 item=49 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 12.9, AndroidOwner:measureAndLayout 6.2, Compose:applyChanges 5.1, Compose:recompose 2.7, Constructing StaticLayout 2.2, AndroidOwner:draw 2.1
  after type 'любов' (x-old): 196 results
M clear@x-old@r2-2: worst 16.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 16.0 + next 15.9 (from the entry: 16.0, 15.9, 0.5, 0.4); frames 48 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.9, Compose:recompose 2.3, Compose:applyChanges 2.1, Constructing StaticLayout 1.9, AndroidOwner:draw 1.8
M type@x-old@r2-3: worst 29.4 ms CPU (rows composed in it 7); frames >16 5, >25 2, >30 0 of 40 (10 with >= 3 ms); entry frame 18.7 + next 0.4 (from the entry: 18.7, 0.4, 0.4, 0.7); frames 159 ms, main thread 116 ms; marks scr=7 bar=7 sin=7 chip=25 sug=3 item=54 row=19 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.7, Compose:recompose 5.8, Constructing StaticLayout 5.3, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 2.5, Compose:applyChanges 2.5
  after type 'мария' (x-old): 44 results
M clear@x-old@r2-3: worst 16.7 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 16.7 + next 16.5 (from the entry: 16.7, 16.5, 1.3, 1.1); frames 49 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 3.1, Compose:recompose 2.4, Compose:applyChanges 2.2, AndroidOwner:draw 2.0, Constructing StaticLayout 1.9
M typef@x-old@r2: worst 15.4 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 48 (11 with >= 3 ms); entry frame 15.4 + next 15.3 (from the entry: 15.4, 15.3, 10.2, 10.2); frames 113 ms, main thread 83 ms; marks scr=8 bar=8 sin=8 chip=35 sug=3 item=49 row=12 fresh=12 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 2.9, Compose:recompose 2.2, AndroidOwner:draw 2.0, Constructing StaticLayout 1.7, Compose:applyChanges 1.6
  after fast type (x-old):  results
M clearf@x-old@r2: worst 25.3 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 22 (4 with >= 3 ms); entry frame 25.3 + next 0.3 (from the entry: 25.3, 0.3, 0.3, 3.8); frames 46 ms, main thread 50 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.9, TextStringSimpleNode::measure 5.5, Compose:recompose 4.7, Constructing StaticLayout 3.9, AndroidOwner:draw 2.3, Compose:applyChanges 1.1
M type@x@r2-1: worst 38.6 ms CPU (rows composed in it 7); frames >16 5, >25 2, >30 2 of 52 (12 with >= 3 ms); entry frame 17.6 + next 0.5 (from the entry: 17.6, 0.5, 0.4, 2.9); frames 214 ms, main thread 146 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=54 row=54 fresh=25 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.5, Compose:recompose 6.6, Constructing StaticLayout 5.3, TextStringSimpleNode::measure 3.6, TextLayout:initLayout 3.4, draw-VRI[MainActivity] 3.2
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 17.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 17.7 + next 0.6 (from the entry: 17.7, 0.6, 0.5, 0.5); frames 28 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 2.8, AndroidOwner:measureAndLayout 2.5, Compose:onForgotten 2.5, Compose:recompose 2.3, Compose:applyChanges 2.2, Constructing StaticLayout 1.8
M type@x@r2-2: worst 23.4 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 45 (11 with >= 3 ms); entry frame 17.7 + next 0.5 (from the entry: 17.7, 0.5, 0.5, 9.2); frames 124 ms, main thread 98 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=46 row=46 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.6, TextStringSimpleNode::measure 4.5, Compose:recompose 3.7, AndroidOwner:draw 3.0, Compose:applyChanges 2.5, Constructing StaticLayout 2.3
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 13.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (4 with >= 3 ms); entry frame 13.5 + next 13.4 (from the entry: 13.5, 13.4, 0.6, 0.5); frames 43 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.3, Compose:recompose 2.0, Compose:applyChanges 1.8, AndroidOwner:draw 1.8, Constructing StaticLayout 1.4
M type@x@r2-3: worst 28.8 ms CPU (rows composed in it 13); frames >16 2, >25 2, >30 0 of 46 (12 with >= 3 ms); entry frame 14.3 + next 0.3 (from the entry: 14.3, 0.3, 0.5, 0.4); frames 145 ms, main thread 106 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=73 row=73 fresh=18 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.4, Constructing StaticLayout 8.1, AndroidOwner:measureAndLayout 3.8, Compose:recompose 3.1, AndroidOwner:draw 2.2, Compose:applyChanges 1.9
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 14.9 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 14.9 + next 14.8 (from the entry: 14.9, 14.8, 1.5, 1.4); frames 50 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.1, TextStringSimpleNode::measure 2.8, Compose:recompose 2.2, Compose:applyChanges 1.9, Constructing StaticLayout 1.7, AndroidOwner:draw 1.6
M typef@x@r2: worst 5.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 52 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 58 ms, main thread 58 ms; marks scr=6 bar=6 sin=6 chip=25 item=35 row=35 [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 0.7, Compose:applyChanges 0.6
  after fast type (x):  results
M clearf@x@r2: worst 32.8 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 21 (2 with >= 3 ms); entry frame 32.8 + next 0.5 (from the entry: 32.8, 0.5, 0.3, 0.3); frames 42 ms, main thread 54 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 11.0, AndroidOwner:measureAndLayout 10.0, AndroidOwner:draw 4.9, Compose:recompose 2.4, Constructing StaticLayout 2.0, Compose:applyChanges 1.3
M type@base@r2-1: worst 26.4 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 42 (13 with >= 3 ms); entry frame 26.4 + next 0.4 (from the entry: 26.4, 0.4, 0.3, 0.5); frames 159 ms, main thread 122 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.6, Constructing StaticLayout 5.3, TextStringSimpleNode::measure 3.7, Compose:recompose 2.5, AndroidOwner:draw 2.2, Compose:applyChanges 1.8
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 19.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 19.7 + next 0.4 (from the entry: 19.7, 0.4, 0.3, 0.4); frames 30 ms, main thread 35 ms; marks 
  worst frame self: AndroidOwner:draw 5.0, TextStringSimpleNode::measure 3.9, AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.5, Constructing StaticLayout 2.0, Compose:applyChanges 2.0
M type@base@r2-2: worst 32.9 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 2 of 36 (6 with >= 3 ms); entry frame 17.9 + next 0.5 (from the entry: 17.9, 0.5, 0.3, 2.4); frames 119 ms, main thread 90 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.3, AndroidOwner:draw 5.3, Compose:applyChanges 5.0, Compose:recompose 4.9, TextStringSimpleNode::measure 4.3, Constructing StaticLayout 1.7
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 35.7 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 22 (4 with >= 3 ms); entry frame 35.7 + next 35.5 (from the entry: 35.7, 35.5, 1.1, 1.0); frames 91 ms, main thread 60 ms; marks 
  worst frame self: TextStringSimpleNode::measure 9.2, Compose:recompose 8.1, AndroidOwner:draw 5.4, Constructing StaticLayout 4.7, AndroidOwner:measureAndLayout 3.4, Compose:applyChanges 3.0
M type@base@r2-3: worst 23.6 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 40 (8 with >= 3 ms); entry frame 11.3 + next 0.4 (from the entry: 11.3, 0.4, 0.3, 0.0); frames 129 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.1, Constructing StaticLayout 5.0, AndroidOwner:draw 4.1, AndroidOwner:measureAndLayout 2.8, Compose:recompose 2.4, Compose:applyChanges 1.8
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 15.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 15.2 + next 15.1 (from the entry: 15.2, 15.1, 0.5, 0.4); frames 47 ms, main thread 35 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.5, Compose:recompose 2.2, AndroidOwner:draw 1.8, Compose:applyChanges 1.8, Constructing StaticLayout 1.8
M typef@base@r2: worst 8.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 53 (7 with >= 3 ms); entry frame 8.8 + next 8.7 (from the entry: 8.8, 8.7, 0.5, 0.4); frames 65 ms, main thread 65 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.7, Compose:applyChanges 0.6, Compose:recompose 0.6
  after fast type (base):  results
M clearf@base@r2: worst 12.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 12.5 + next 0.3 (from the entry: 12.5, 0.3, 0.4, 0.3); frames 23 ms, main thread 31 ms; marks 
  worst frame self: TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.4, Compose:recompose 2.1, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4, Compose:applyChanges 0.9
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 35.9 ms CPU (rows composed in it 0); frames >16 5, >25 3, >30 3 of 43 (13 with >= 3 ms); entry frame 35.9 + next 0.5 (from the entry: 35.9, 0.5, 0.4, 3.1); frames 233 ms, main thread 163 ms; marks  [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 10.3, TextStringSimpleNode::measure 9.2, AndroidOwner:measureAndLayout 6.3, Compose:recompose 5.4, AndroidOwner:draw 1.8, Compose:applyChanges 1.6
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 16.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.7 + next 16.7 (from the entry: 16.7, 16.7, 0.6, 0.4); frames 48 ms, main thread 36 ms; marks 
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.6, Compose:applyChanges 2.5, Constructing StaticLayout 2.0, AndroidOwner:draw 2.0
M type@base@r3-2: worst 20.4 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 36 (10 with >= 3 ms); entry frame 18.4 + next 0.3 (from the entry: 18.4, 0.3, 0.6, 0.4); frames 104 ms, main thread 85 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.7, TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 4.1, Compose:applyChanges 2.0, AndroidOwner:draw 2.0, Constructing StaticLayout 1.7
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 11.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 11.7 + next 11.6 (from the entry: 11.7, 11.6, 1.6, 1.5); frames 41 ms, main thread 34 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.7, Compose:recompose 1.6, Compose:applyChanges 1.4, Constructing StaticLayout 1.3
M type@base@r3-3: worst 43.8 ms CPU (rows composed in it 0); frames >16 4, >25 2, >30 2 of 39 (8 with >= 3 ms); entry frame 8.9 + next 0.4 (from the entry: 8.9, 0.4, 0.0, 14.6); frames 193 ms, main thread 129 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 11.6, Compose:applyChanges 7.8, TextStringSimpleNode::measure 7.4, Compose:recompose 6.6, Constructing StaticLayout 5.5, AndroidOwner:draw 3.2
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 12.1 + next 12.0 (from the entry: 12.1, 12.0, 1.4, 1.2); frames 41 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.1, Compose:recompose 2.0, Compose:applyChanges 1.5, Constructing StaticLayout 1.3, AndroidOwner:draw 1.2
M typef@base@r3: worst 28.6 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 47 (9 with >= 3 ms); entry frame 28.6 + next 28.4 (from the entry: 28.6, 28.4, 2.9, 2.8); frames 113 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.1, Constructing StaticLayout 5.1, TextStringSimpleNode::measure 4.4, Compose:applyChanges 4.4, Compose:recompose 2.8, AndroidOwner:draw 1.9
  after fast type (base):  results
M clearf@base@r3: worst 21.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 21.2 + next 0.5 (from the entry: 21.2, 0.5, 0.4, 0.5); frames 36 ms, main thread 44 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.0, TextStringSimpleNode::measure 5.5, Compose:recompose 3.3, Constructing StaticLayout 1.6, AndroidOwner:draw 1.5, Compose:applyChanges 1.3
M type@x@r3-1: worst 28.9 ms CPU (rows composed in it 7); frames >16 5, >25 3, >30 0 of 47 (16 with >= 3 ms); entry frame 26.5 + next 0.4 (from the entry: 26.5, 0.4, 6.1, 5.9); frames 198 ms, main thread 142 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=54 row=54 fresh=25 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 8.8, Compose:recompose 5.7, TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 3.9, Compose:applyChanges 2.2, AndroidOwner:draw 2.2
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 20.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 20.5 + next 0.9 (from the entry: 20.5, 0.9, 0.6, 1.6); frames 33 ms, main thread 47 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.7, TextStringSimpleNode::measure 3.4, Constructing StaticLayout 3.0, Compose:recompose 2.3, AndroidOwner:draw 2.0, Compose:applyChanges 1.9
M type@x@r3-2: worst 22.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 46 (6 with >= 3 ms); entry frame 15.6 + next 0.3 (from the entry: 15.6, 0.3, 0.6, 0.5); frames 80 ms, main thread 89 ms; marks scr=7 bar=7 sin=7 chip=25 sug=1 item=49 row=49 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.9, AndroidOwner:measureAndLayout 4.3, Compose:applyChanges 3.7, Compose:recompose 3.2, Constructing StaticLayout 1.9, AndroidOwner:draw 1.8
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 17.1 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 17.1 + next 17.0 (from the entry: 17.1, 17.0, 0.8, 0.7); frames 50 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.5, Constructing StaticLayout 2.3, Compose:applyChanges 2.1, AndroidOwner:draw 2.1
M type@x@r3-3: worst 22.9 ms CPU (rows composed in it 8); frames >16 3, >25 0, >30 0 of 45 (12 with >= 3 ms); entry frame 18.0 + next 0.4 (from the entry: 18.0, 0.4, 0.5, 0.3); frames 166 ms, main thread 124 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=55 row=55 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.5, Constructing StaticLayout 6.3, Compose:recompose 3.3, TextStringSimpleNode::measure 2.4, AndroidOwner:draw 1.2, Compose:applyChanges 1.2
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 16.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.1 + next 16.0 (from the entry: 16.1, 16.0, 1.6, 1.5); frames 51 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.3, AndroidOwner:draw 2.7, TextStringSimpleNode::measure 2.6, Compose:recompose 2.5, Compose:applyChanges 1.8, Constructing StaticLayout 1.6
M typef@x@r3: worst 35.1 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 48 (13 with >= 3 ms); entry frame 35.1 + next 35.0 (from the entry: 35.1, 35.0, 3.5, 3.4); frames 149 ms, main thread 105 ms; marks scr=8 bar=8 sin=8 chip=35 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 6.8, Compose:applyChanges 6.5, AndroidOwner:measureAndLayout 6.1, TextStringSimpleNode::measure 5.0, AndroidOwner:draw 3.7, Compose:recompose 3.1
  after fast type (x):  results
M clearf@x@r3: worst 19.4 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 19.4 + next 0.4 (from the entry: 19.4, 0.4, 0.5, 0.4); frames 29 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 5.3, Compose:applyChanges 4.1, AndroidOwner:measureAndLayout 3.7, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.6, Constructing StaticLayout 1.6
M type@x-old@r3-1: worst 31.6 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 43 (11 with >= 3 ms); entry frame 31.6 + next 1.0 (from the entry: 31.6, 1.0, 0.9, 1.0); frames 151 ms, main thread 126 ms; marks scr=9 bar=9 sin=9 chip=30 sug=7 item=60 row=19 fresh=19 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.1, AndroidOwner:draw 6.0, Constructing StaticLayout 5.8, TextStringSimpleNode::measure 5.5, Compose:recompose 3.2, Compose:applyChanges 2.2
  after type 'приказ' (x-old): 250 results
M clear@x-old@r3-1: worst 15.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 15.2 + next 0.5 (from the entry: 15.2, 0.5, 0.4, 0.5); frames 27 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 2.6, Compose:recompose 2.3, AndroidOwner:draw 2.1, Compose:applyChanges 2.0, Constructing StaticLayout 1.8
M type@x-old@r3-2: worst 25.7 ms CPU (rows composed in it 7); frames >16 3, >25 1, >30 0 of 35 (8 with >= 3 ms); entry frame 25.7 + next 0.4 (from the entry: 25.7, 0.4, 0.3, 2.0); frames 104 ms, main thread 88 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=53 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 11.3, AndroidOwner:draw 4.9, TextStringSimpleNode::measure 2.7, Compose:recompose 2.3, Compose:applyChanges 1.7, Constructing StaticLayout 1.6
  after type 'любов' (x-old): 196 results
M clear@x-old@r3-2: worst 17.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 17.6 + next 17.5 (from the entry: 17.6, 17.5, 0.7, 0.5); frames 52 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.8, Compose:recompose 2.6, Compose:sideeffects 2.1, AndroidOwner:draw 2.1, Compose:applyChanges 1.8
M type@x-old@r3-3: worst 25.7 ms CPU (rows composed in it 7); frames >16 5, >25 1, >30 0 of 39 (11 with >= 3 ms); entry frame 25.7 + next 0.4 (from the entry: 25.7, 0.4, 0.4, 3.4); frames 147 ms, main thread 107 ms; marks scr=7 bar=7 sin=7 chip=20 sug=4 item=65 row=19 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 6.9, AndroidOwner:measureAndLayout 4.9, Constructing StaticLayout 3.7, AndroidOwner:draw 3.6, TextStringSimpleNode::measure 2.9, Compose:recompose 2.4
  after type 'мария' (x-old): 44 results
M clear@x-old@r3-3: worst 11.2 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (5 with >= 3 ms); entry frame 11.2 + next 11.1 (from the entry: 11.2, 11.1, 0.6, 0.5); frames 44 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.1, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.8, Compose:recompose 1.6, Compose:applyChanges 1.4, Constructing StaticLayout 1.1
M typef@x-old@r3: worst 21.4 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 45 (8 with >= 3 ms); entry frame 21.4 + next 21.4 (from the entry: 21.4, 21.4, 2.3, 2.2); frames 124 ms, main thread 85 ms; marks scr=8 bar=8 sin=8 chip=30 sug=6 item=46 row=11 fresh=11 [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 7.4, AndroidOwner:measureAndLayout 3.4, Compose:recompose 2.6, TextStringSimpleNode::measure 2.4, Compose:applyChanges 2.1, AndroidOwner:draw 2.0
  after fast type (x-old):  results
M clearf@x-old@r3: worst 18.6 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 18.6 + next 0.2 (from the entry: 18.6, 0.2, 0.4, 0.3); frames 28 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 5.8, Compose:recompose 4.0, Constructing StaticLayout 3.1, TextStringSimpleNode::measure 2.5, AndroidOwner:draw 1.2, Compose:applyChanges 1.0
M type@x-fo@r3-1: worst 28.3 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 43 (16 with >= 3 ms); entry frame 11.1 + next 0.6 (from the entry: 11.1, 0.6, 0.6, 0.5); frames 177 ms, main thread 122 ms; marks scr=9 bar=9 sin=9 chip=30 sug=5 item=61 row=61 fresh=24 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.0, Compose:applyChanges 5.9, Compose:recompose 4.0, AndroidOwner:measureAndLayout 3.9, Constructing StaticLayout 2.3, AndroidOwner:draw 1.9
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r3-1: worst 21.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 21.2 + next 0.4 (from the entry: 21.2, 0.4, 0.3, 0.6); frames 32 ms, main thread 41 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: Compose:applyChanges 5.3, AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 3.1, Constructing StaticLayout 2.9, Compose:recompose 2.8, AndroidOwner:draw 2.3
M type@x-fo@r3-2: worst 23.3 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 36 (14 with >= 3 ms); entry frame 17.4 + next 0.3 (from the entry: 17.4, 0.3, 0.4, 0.3); frames 119 ms, main thread 92 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=56 row=56 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.5, AndroidOwner:measureAndLayout 4.5, Compose:recompose 3.5, Compose:applyChanges 2.7, AndroidOwner:draw 2.6, Constructing StaticLayout 2.4
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r3-2: worst 15.0 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 15.0 + next 14.8 (from the entry: 15.0, 14.8, 0.7, 0.6); frames 47 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 2.5, Compose:recompose 2.4, Compose:applyChanges 2.1, AndroidOwner:draw 1.8, Constructing StaticLayout 1.6
M type@x-fo@r3-3: worst 17.9 ms CPU (rows composed in it 6); frames >16 2, >25 0, >30 0 of 38 (10 with >= 3 ms); entry frame 8.7 + next 0.4 (from the entry: 8.7, 0.4, 0.4, 0.1); frames 127 ms, main thread 98 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=49 row=49 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.3, Compose:recompose 3.2, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.5, AndroidOwner:draw 2.2, Constructing StaticLayout 1.6
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r3-3: worst 17.6 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 24 (7 with >= 3 ms); entry frame 17.6 + next 17.5 (from the entry: 17.6, 17.5, 5.3, 5.2); frames 71 ms, main thread 49 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.4, AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.7, Compose:applyChanges 2.4, AndroidOwner:draw 2.1, Constructing StaticLayout 2.0
M typef@x-fo@r3: worst 6.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 49 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 64 ms, main thread 56 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=49 [no input slice: from the trace start]
  worst frame self: postAndWait 2.6, Compose:applyChanges 1.0, Compose:recompose 0.7, Compose:onForgotten 0.6
  after fast type (x-fo):  results
M clearf@x-fo@r3: worst 11.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 11.3 + next 0.5 (from the entry: 11.3, 0.5, 0.4, 0.6); frames 23 ms, main thread 34 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.1, Compose:recompose 1.9, AndroidOwner:draw 1.7, Constructing StaticLayout 1.5, Compose:applyChanges 1.0
M type@x-nr@r3-1: worst 22.5 ms CPU (rows composed in it 7); frames >16 5, >25 0, >30 0 of 50 (15 with >= 3 ms); entry frame 22.5 + next 0.4 (from the entry: 22.5, 0.4, 0.5, 0.3); frames 178 ms, main thread 143 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=54 row=25 fresh=25 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.0, Compose:applyChanges 4.9, AndroidOwner:measureAndLayout 2.4, Compose:recompose 1.9, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r3-1: worst 17.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 17.9 + next 0.4 (from the entry: 17.9, 0.4, 0.3, 0.5); frames 28 ms, main thread 35 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 5.5, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.8, AndroidOwner:draw 2.0, Constructing StaticLayout 1.9, Compose:applyChanges 1.7
M type@x-nr@r3-2: worst 25.4 ms CPU (rows composed in it 7); frames >16 3, >25 1, >30 0 of 42 (9 with >= 3 ms); entry frame 25.4 + next 0.4 (from the entry: 25.4, 0.4, 0.3, 0.6); frames 111 ms, main thread 97 ms; marks scr=8 bar=8 sin=8 chip=25 sug=3 item=56 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.1, Compose:recompose 5.7, Constructing StaticLayout 4.2, TextStringSimpleNode::measure 3.5, Compose:applyChanges 2.3, AndroidOwner:draw 2.2
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r3-2: worst 35.4 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 24 (3 with >= 3 ms); entry frame 35.4 + next 35.2 (from the entry: 35.4, 35.2, 1.4, 1.3); frames 87 ms, main thread 59 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: TextStringSimpleNode::measure 8.0, AndroidOwner:measureAndLayout 7.5, Compose:recompose 6.4, Compose:applyChanges 4.7, AndroidOwner:draw 4.4, Constructing StaticLayout 2.1
M type@x-nr@r3-3: worst 23.2 ms CPU (rows composed in it 7); frames >16 5, >25 0, >30 0 of 46 (9 with >= 3 ms); entry frame 23.2 + next 0.3 (from the entry: 23.2, 0.3, 0.3, 0.5); frames 167 ms, main thread 120 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=63 row=18 fresh=18 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.4, TextStringSimpleNode::measure 5.1, Compose:recompose 3.1, Compose:applyChanges 2.5, Constructing StaticLayout 2.4, AndroidOwner:draw 2.2
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r3-3: worst 13.6 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 13.6 + next 13.5 (from the entry: 13.6, 13.5, 2.7, 2.6); frames 47 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.4, Compose:recompose 2.1, Compose:applyChanges 1.8, AndroidOwner:draw 1.6, Constructing StaticLayout 1.5
M typef@x-nr@r3: worst 23.9 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 51 (10 with >= 3 ms); entry frame 8.6 + next 8.5 (from the entry: 8.6, 8.5, 23.9, 23.8); frames 120 ms, main thread 85 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 row=7 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.3, AndroidOwner:measureAndLayout 5.2, Compose:recompose 3.0, TextStringSimpleNode::measure 2.7, AndroidOwner:draw 1.7, Constructing StaticLayout 1.6
  after fast type (x-nr):  results
M clearf@x-nr@r3: worst 17.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 17.7 + next 0.2 (from the entry: 17.7, 0.2, 0.5, 0.4); frames 28 ms, main thread 36 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 4.9, Compose:applyChanges 3.2, AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.1, AndroidOwner:draw 1.8, Constructing StaticLayout 1.6
M type@x-sx@r3-1: worst 34.5 ms CPU (rows composed in it 7); frames >16 4, >25 4, >30 4 of 47 (11 with >= 3 ms); entry frame 34.5 + next 34.4 (from the entry: 34.5, 34.4, 0.5, 0.4); frames 228 ms, main thread 144 ms; marks scr=9 bar=9 sin=9 chip=30 sug=4 item=62 row=62 fresh=24 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.4, AndroidOwner:measureAndLayout 9.1, AndroidOwner:draw 5.1, Constructing StaticLayout 5.0, Compose:recompose 2.6, Compose:applyChanges 1.8
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r3-1: worst 18.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 18.8 + next 0.7 (from the entry: 18.8, 0.7, 0.5, 0.5); frames 29 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 3.2, Compose:recompose 3.2, Constructing StaticLayout 2.4, AndroidOwner:draw 2.3, Compose:applyChanges 2.3
M type@x-sx@r3-2: worst 25.7 ms CPU (rows composed in it 7); frames >16 2, >25 1, >30 0 of 42 (11 with >= 3 ms); entry frame 17.4 + next 0.4 (from the entry: 17.4, 0.4, 0.7, 0.5); frames 91 ms, main thread 94 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.9, TextStringSimpleNode::measure 3.9, AndroidOwner:draw 3.7, Compose:recompose 3.2, Constructing StaticLayout 2.2, Compose:applyChanges 2.2
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r3-2: worst 19.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 19.2 + next 19.0 (from the entry: 19.2, 19.0, 0.6, 0.5); frames 52 ms, main thread 42 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Compose:recompose 4.7, TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.2, Constructing StaticLayout 2.1, AndroidOwner:draw 2.0
M type@x-sx@r3-3: worst 29.6 ms CPU (rows composed in it 7); frames >16 3, >25 1, >30 0 of 45 (14 with >= 3 ms); entry frame 29.6 + next 4.1 (from the entry: 29.6, 4.1, 4.1, 0.8); frames 172 ms, main thread 130 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=70 row=70 fresh=20 [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 7.3, AndroidOwner:measureAndLayout 6.3, TextStringSimpleNode::measure 5.7, Constructing StaticLayout 4.1, Compose:recompose 3.0, Compose:applyChanges 1.9
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r3-3: worst 21.2 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (4 with >= 3 ms); entry frame 21.2 + next 21.0 (from the entry: 21.2, 21.0, 0.7, 0.6); frames 60 ms, main thread 50 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: Constructing StaticLayout 5.8, TextStringSimpleNode::measure 3.0, AndroidOwner:measureAndLayout 3.0, Compose:recompose 2.9, AndroidOwner:draw 2.5, Compose:applyChanges 2.4
M typef@x-sx@r3: worst 29.4 ms CPU (rows composed in it 7); frames >16 4, >25 4, >30 0 of 51 (11 with >= 3 ms); entry frame 29.4 + next 29.2 (from the entry: 29.4, 29.2, 27.4, 27.2); frames 191 ms, main thread 130 ms; marks scr=7 bar=7 sin=7 chip=30 sug=4 item=42 row=42 fresh=12 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.6, Constructing StaticLayout 5.4, Compose:recompose 3.6, Record View#draw() 3.3, TextStringSimpleNode::measure 3.2, Compose:applyChanges 2.5
  after fast type (x-sx):  results
M clearf@x-sx@r3: worst 18.0 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 18.0 + next 0.3 (from the entry: 18.0, 0.3, 0.4, 0.4); frames 32 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 6.2, AndroidOwner:measureAndLayout 2.8, Compose:recompose 2.3, AndroidOwner:draw 2.2, Constructing StaticLayout 1.6, Compose:applyChanges 1.0
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x-sx@r4-1: worst 31.4 ms CPU (rows composed in it 7); frames >16 4, >25 3, >30 1 of 52 (12 with >= 3 ms); entry frame 28.1 + next 0.6 (from the entry: 28.1, 0.6, 0.5, 3.4); frames 166 ms, main thread 153 ms; marks scr=9 bar=9 sin=9 chip=30 sug=4 item=63 row=63 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.8, AndroidOwner:measureAndLayout 6.0, AndroidOwner:draw 4.7, TextStringSimpleNode::measure 4.3, Choreographer#doFrame 208038 3.1, Compose:applyChanges 1.7
  after type 'приказ' (x-sx): 250 results
M clear@x-sx@r4-1: worst 23.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 23.7 + next 0.7 (from the entry: 23.7, 0.7, 0.5, 0.4); frames 41 ms, main thread 54 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 6.6, Constructing StaticLayout 4.8, Compose:recompose 3.5, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 2.3, AndroidOwner:draw 1.5
M type@x-sx@r4-2: worst 20.2 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 40 (13 with >= 3 ms); entry frame 19.9 + next 0.4 (from the entry: 19.9, 0.4, 0.6, 0.5); frames 112 ms, main thread 97 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.3, AndroidOwner:measureAndLayout 3.7, Compose:recompose 3.6, AndroidOwner:draw 2.4, Compose:applyChanges 2.3, Constructing StaticLayout 2.1
  after type 'любов' (x-sx): 196 results
M clear@x-sx@r4-2: worst 35.0 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 21 (4 with >= 3 ms); entry frame 35.0 + next 34.9 (from the entry: 35.0, 34.9, 0.7, 0.5); frames 83 ms, main thread 57 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 8.5, Compose:applyChanges 7.3, AndroidOwner:measureAndLayout 6.4, Compose:recompose 6.4, Constructing StaticLayout 2.3, AndroidOwner:draw 2.3
M type@x-sx@r4-3: worst 18.9 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 45 (15 with >= 3 ms); entry frame 18.9 + next 3.6 (from the entry: 18.9, 3.6, 0.4, 0.3); frames 147 ms, main thread 110 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=55 row=55 fresh=14 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.4, TextStringSimpleNode::measure 3.3, Compose:recompose 3.2, AndroidOwner:draw 2.9, Compose:applyChanges 2.5, Constructing StaticLayout 2.0
  after type 'мария' (x-sx): 44 results
M clear@x-sx@r4-3: worst 18.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 18.7 + next 0.8 (from the entry: 18.7, 0.8, 0.6, 0.6); frames 34 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 3.4, AndroidOwner:measureAndLayout 3.3, Compose:recompose 3.1, AndroidOwner:draw 2.7, Compose:applyChanges 2.5, Constructing StaticLayout 1.8
M typef@x-sx@r4: worst 31.8 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 51 (11 with >= 3 ms); entry frame 31.8 + next 31.7 (from the entry: 31.8, 31.7, 4.0, 3.9); frames 137 ms, main thread 98 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=42 row=42 fresh=7 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.9, Compose:recompose 6.5, TextStringSimpleNode::measure 4.7, AndroidOwner:measureAndLayout 4.4, Constructing StaticLayout 2.8, AndroidOwner:draw 2.7
  after fast type (x-sx):  results
M clearf@x-sx@r4: worst 23.4 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 23.4 + next 0.5 (from the entry: 23.4, 0.5, 0.5, 0.4); frames 36 ms, main thread 48 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 5.7, AndroidOwner:draw 5.3, AndroidOwner:measureAndLayout 4.1, TextStringSimpleNode::measure 3.6, Constructing StaticLayout 2.2, Compose:applyChanges 1.3
M type@x-nr@r4-1: worst 40.0 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 1 of 55 (12 with >= 3 ms); entry frame 40.0 + next 0.5 (from the entry: 40.0, 0.5, 0.3, 3.3); frames 159 ms, main thread 148 ms; marks scr=10 bar=10 sin=10 chip=30 sug=5 item=70 row=19 fresh=19 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 10.9, TextStringSimpleNode::measure 10.9, AndroidOwner:draw 6.1, Compose:recompose 4.2, AndroidOwner:measureAndLayout 3.9, Constructing StaticLayout 2.4
  after type 'приказ' (x-nr): 250 results
M clear@x-nr@r4-1: worst 13.7 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 13.7 + next 0.8 (from the entry: 13.7, 0.8, 0.6, 0.4); frames 25 ms, main thread 33 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 2.9, AndroidOwner:measureAndLayout 2.5, Compose:recompose 2.1, AndroidOwner:draw 1.8, Compose:applyChanges 1.7, Constructing StaticLayout 1.6
M type@x-nr@r4-2: worst 22.1 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 42 (12 with >= 3 ms); entry frame 17.9 + next 0.3 (from the entry: 17.9, 0.3, 0.5, 0.3); frames 125 ms, main thread 99 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=60 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.8, AndroidOwner:measureAndLayout 4.5, Compose:recompose 3.5, Compose:applyChanges 2.4, AndroidOwner:draw 2.4, Constructing StaticLayout 2.3
  after type 'любов' (x-nr): 196 results
M clear@x-nr@r4-2: worst 16.5 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 16.5 + next 16.3 (from the entry: 16.5, 16.3, 0.7, 0.6); frames 47 ms, main thread 39 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.8, TextStringSimpleNode::measure 2.7, Compose:applyChanges 2.3, Constructing StaticLayout 1.9, AndroidOwner:draw 1.8
M type@x-nr@r4-3: worst 18.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 47 (12 with >= 3 ms); entry frame 18.5 + next 0.6 (from the entry: 18.5, 0.6, 0.6, 0.7); frames 137 ms, main thread 116 ms; marks scr=7 bar=7 sin=7 chip=25 sug=4 item=55 row=19 fresh=19 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.8, AndroidOwner:measureAndLayout 3.2, Compose:recompose 3.0, AndroidOwner:draw 2.8, Constructing StaticLayout 2.3, Compose:applyChanges 2.1
  after type 'мария' (x-nr): 44 results
M clear@x-nr@r4-3: worst 17.8 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 17.8 + next 17.7 (from the entry: 17.8, 17.7, 0.8, 0.6); frames 57 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.4, TextStringSimpleNode::measure 3.2, Compose:recompose 2.7, Compose:applyChanges 2.3, AndroidOwner:draw 2.2, Constructing StaticLayout 2.2
M typef@x-nr@r4: worst 6.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 51 (10 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 78 ms, main thread 66 ms; marks scr=8 bar=8 sin=8 chip=35 item=49 [no input slice: from the trace start]
  worst frame self: Compose:onForgotten 3.7, Compose:recompose 0.6, Compose:applyChanges 0.5, AndroidOwner:draw 0.5
  after fast type (x-nr):  results
M clearf@x-nr@r4: worst 33.4 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 22 (2 with >= 3 ms); entry frame 33.4 + next 0.4 (from the entry: 33.4, 0.4, 0.4, 0.5); frames 44 ms, main thread 55 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Constructing StaticLayout 8.4, AndroidOwner:measureAndLayout 6.6, Compose:recompose 6.2, TextStringSimpleNode::measure 3.4, animation 3.0, AndroidOwner:draw 2.0
M type@x-fo@r4-1: worst 30.4 ms CPU (rows composed in it 7); frames >16 5, >25 2, >30 2 of 41 (14 with >= 3 ms); entry frame 16.9 + next 0.5 (from the entry: 16.9, 0.5, 0.7, 0.5); frames 170 ms, main thread 125 ms; marks scr=9 bar=9 sin=9 chip=25 sug=4 item=63 row=63 fresh=21 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.5, TextStringSimpleNode::measure 6.3, Compose:recompose 5.8, Constructing StaticLayout 4.1, Compose:applyChanges 2.8, AndroidOwner:draw 2.3
  after type 'приказ' (x-fo): 250 results
M clear@x-fo@r4-1: worst 26.6 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 0 of 21 (1 with >= 3 ms); entry frame 26.6 + next 0.5 (from the entry: 26.6, 0.5, 0.4, 0.5); frames 39 ms, main thread 46 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: TextStringSimpleNode::measure 6.6, Compose:recompose 5.1, AndroidOwner:measureAndLayout 4.4, AndroidOwner:draw 3.5, Constructing StaticLayout 3.4, Compose:applyChanges 2.2
M type@x-fo@r4-2: worst 23.5 ms CPU (rows composed in it 7); frames >16 3, >25 0, >30 0 of 34 (12 with >= 3 ms); entry frame 19.0 + next 0.6 (from the entry: 19.0, 0.6, 0.6, 4.8); frames 124 ms, main thread 94 ms; marks scr=7 bar=7 sin=7 chip=20 sug=4 item=49 row=49 fresh=15 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.7, AndroidOwner:measureAndLayout 4.4, Compose:recompose 4.0, AndroidOwner:draw 2.7, Compose:applyChanges 2.5, Constructing StaticLayout 2.3
  after type 'любов' (x-fo): 196 results
M clear@x-fo@r4-2: worst 15.3 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 15.3 + next 15.2 (from the entry: 15.3, 15.2, 1.1, 1.0); frames 49 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.5, Compose:recompose 2.4, Compose:applyChanges 2.0, AndroidOwner:draw 1.9, Constructing StaticLayout 1.5
M type@x-fo@r4-3: worst 23.0 ms CPU (rows composed in it 6); frames >16 5, >25 0, >30 0 of 35 (18 with >= 3 ms); entry frame 17.4 + next 3.7 (from the entry: 17.4, 3.7, 3.6, 0.5); frames 183 ms, main thread 125 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=66 row=66 fresh=19 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.2, Compose:recompose 4.7, AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 2.5, Constructing StaticLayout 1.6, TextLayout:initLayout 1.5
  after type 'мария' (x-fo): 44 results
M clear@x-fo@r4-3: worst 33.0 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 23 (3 with >= 3 ms); entry frame 33.0 + next 32.9 (from the entry: 33.0, 32.9, 0.9, 0.7); frames 85 ms, main thread 63 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: TextStringSimpleNode::measure 11.1, AndroidOwner:measureAndLayout 5.4, Compose:applyChanges 5.1, AndroidOwner:draw 3.7, Compose:recompose 3.3, Constructing StaticLayout 2.1
M typef@x-fo@r4: worst 21.9 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 41 (11 with >= 3 ms); entry frame 21.9 + next 21.7 (from the entry: 21.9, 21.7, 3.9, 3.8); frames 113 ms, main thread 86 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.1, Compose:recompose 3.4, TextStringSimpleNode::measure 3.0, AndroidOwner:draw 2.2, Compose:applyChanges 2.2, Constructing StaticLayout 2.1
  after fast type (x-fo):  results
M clearf@x-fo@r4: worst 24.1 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 27 (2 with >= 3 ms); entry frame 24.1 + next 0.5 (from the entry: 24.1, 0.5, 0.4, 0.4); frames 39 ms, main thread 45 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 6.7, AndroidOwner:draw 5.5, AndroidOwner:measureAndLayout 3.7, Compose:recompose 3.1, Constructing StaticLayout 1.9, Compose:applyChanges 1.6
M type@x-old@r4-1: worst 39.7 ms CPU (rows composed in it 6); frames >16 5, >25 3, >30 2 of 43 (11 with >= 3 ms); entry frame 25.9 + next 0.6 (from the entry: 25.9, 0.6, 0.4, 2.1); frames 222 ms, main thread 153 ms; marks scr=8 bar=8 sin=8 chip=30 sug=4 item=55 row=29 fresh=29 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 17.4, AndroidOwner:measureAndLayout 6.8, AndroidOwner:draw 4.3, Constructing StaticLayout 3.6, Compose:recompose 3.5, Compose:applyChanges 2.2
  after type 'приказ' (x-old): 250 results
M clear@x-old@r4-1: worst 21.7 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 21.7 + next 0.5 (from the entry: 21.7, 0.5, 0.3, 0.5); frames 32 ms, main thread 38 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=7 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 6.0, AndroidOwner:draw 4.7, Compose:recompose 3.7, TextStringSimpleNode::measure 2.4, Compose:applyChanges 2.3, Constructing StaticLayout 1.5
M type@x-old@r4-2: worst 28.6 ms CPU (rows composed in it 7); frames >16 3, >25 2, >30 0 of 36 (12 with >= 3 ms); entry frame 16.1 + next 0.3 (from the entry: 16.1, 0.3, 0.6, 0.5); frames 115 ms, main thread 90 ms; marks scr=8 bar=8 sin=8 chip=25 sug=4 item=56 row=14 fresh=14 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.5, AndroidOwner:draw 6.2, AndroidOwner:measureAndLayout 4.5, Compose:recompose 3.9, Constructing StaticLayout 2.7, Compose:applyChanges 2.7
  after type 'любов' (x-old): 196 results
M clear@x-old@r4-2: worst 45.6 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 24 (3 with >= 3 ms); entry frame 45.6 + next 42.6 (from the entry: 45.6, 42.6, 1.5, 1.3); frames 108 ms, main thread 70 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 12.7, Compose:recompose 9.1, AndroidOwner:draw 5.1, TextStringSimpleNode::measure 4.8, Constructing StaticLayout 3.7, Choreographer#doFrame 238863 2.9
M type@x-old@r4-3: worst 18.4 ms CPU (rows composed in it 4); frames >16 4, >25 0, >30 0 of 37 (12 with >= 3 ms); entry frame 13.4 + next 13.4 (from the entry: 13.4, 13.4, 0.5, 0.3); frames 139 ms, main thread 90 ms; marks scr=7 bar=7 sin=7 chip=20 sug=3 item=60 row=18 fresh=18 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 3.1, Compose:recompose 2.6, AndroidOwner:draw 1.9, Constructing StaticLayout 1.6
  after type 'мария' (x-old): 44 results
M clear@x-old@r4-3: worst 17.7 ms CPU (rows composed in it 7); frames >16 2, >25 0, >30 0 of 22 (4 with >= 3 ms); entry frame 17.7 + next 17.6 (from the entry: 17.7, 17.6, 1.4, 1.2); frames 58 ms, main thread 47 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=8 fresh=8
  worst frame self: AndroidOwner:measureAndLayout 3.5, TextStringSimpleNode::measure 3.2, Compose:recompose 2.9, Compose:applyChanges 2.2, AndroidOwner:draw 2.0, Constructing StaticLayout 2.0
M typef@x-old@r4: worst 25.2 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 42 (12 with >= 3 ms); entry frame 25.2 + next 25.0 (from the entry: 25.2, 25.0, 3.4, 3.3); frames 130 ms, main thread 92 ms; marks scr=7 bar=7 sin=7 chip=30 sug=4 item=42 row=7 fresh=7 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.4, TextStringSimpleNode::measure 5.3, Compose:recompose 4.0, Compose:applyChanges 3.9, Constructing StaticLayout 2.6, AndroidOwner:draw 2.1
  after fast type (x-old):  results
M clearf@x-old@r4: worst 21.2 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 21.2 + next 0.4 (from the entry: 21.2, 0.4, 0.6, 0.5); frames 31 ms, main thread 40 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: TextStringSimpleNode::measure 7.3, Compose:recompose 4.2, AndroidOwner:measureAndLayout 3.0, AndroidOwner:draw 2.3, Constructing StaticLayout 2.2, Compose:applyChanges 1.1
M type@x@r4-1: worst 22.8 ms CPU (rows composed in it 6); frames >16 4, >25 0, >30 0 of 52 (14 with >= 3 ms); entry frame 15.7 + next 1.6 (from the entry: 15.7, 1.6, 1.5, 3.8); frames 182 ms, main thread 134 ms; marks scr=8 bar=8 sin=8 chip=30 sug=5 item=54 row=54 fresh=25 [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.9, TextStringSimpleNode::measure 3.8, AndroidOwner:measureAndLayout 3.2, AndroidOwner:draw 2.3, Constructing StaticLayout 1.9, Compose:applyChanges 1.8
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 31.0 ms CPU (rows composed in it 7); frames >16 1, >25 1, >30 1 of 20 (2 with >= 3 ms); entry frame 31.0 + next 0.6 (from the entry: 31.0, 0.6, 0.5, 0.4); frames 42 ms, main thread 50 ms; marks scr=2 bar=2 sin=2 chip=5 item=14 row=14 fresh=7
  worst frame self: AndroidOwner:measureAndLayout 11.1, TextStringSimpleNode::measure 6.1, Compose:recompose 5.5, Compose:applyChanges 2.3, AndroidOwner:draw 2.2, Constructing StaticLayout 2.1
M type@x@r4-2: worst 16.5 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 42 (15 with >= 3 ms); entry frame 15.2 + next 0.4 (from the entry: 15.2, 0.4, 3.6, 3.5); frames 117 ms, main thread 100 ms; marks scr=9 bar=9 sin=9 chip=25 sug=6 item=60 row=60 fresh=15 [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 3.0, Compose:recompose 2.4, AndroidOwner:draw 2.4, Compose:applyChanges 1.8, Constructing StaticLayout 1.8
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 15.5 ms CPU (rows composed in it 7); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 13.0 + next 1.3 (from the entry: 13.0, 1.3, 1.8, 1.6); frames 53 ms, main thread 44 ms; marks scr=2 bar=2 sin=2 chip=5 sug=1 item=14 row=14 fresh=8
  worst frame self: AndroidOwner:draw 3.7, AndroidOwner:measureAndLayout 2.3, Compose:recompose 2.0, TextStringSimpleNode::measure 1.9, Constructing StaticLayout 1.5, Compose:applyChanges 1.5
M type@x@r4-3: worst 40.8 ms CPU (rows composed in it 7); frames >16 3, >25 3, >30 1 of 46 (15 with >= 3 ms); entry frame 40.8 + next 0.6 (from the entry: 40.8, 0.6, 0.5, 6.0); frames 213 ms, main thread 161 ms; marks scr=8 bar=8 sin=8 chip=25 sug=5 item=70 row=70 fresh=20 [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.1, TextStringSimpleNode::measure 6.4, AndroidOwner:measureAndLayout 6.3, Constructing StaticLayout 6.2, AndroidOwner:draw 5.7, Compose:recompose 4.2
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 36.6 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 2 of 22 (3 with >= 3 ms); entry frame 36.6 + next 36.4 (from the entry: 36.6, 36.4, 1.7, 1.5); frames 93 ms, main thread 63 ms; marks scr=2 bar=2 sin=2 chip=5 sug=2 item=14 row=14 fresh=8
  worst frame self: Compose:applyChanges 8.7, AndroidOwner:measureAndLayout 8.0, AndroidOwner:draw 4.9, Compose:recompose 4.5, TextStringSimpleNode::measure 4.4, Constructing StaticLayout 4.0
M typef@x@r4: worst 25.3 ms CPU (rows composed in it 7); frames >16 2, >25 2, >30 0 of 54 (13 with >= 3 ms); entry frame 8.7 + next 0.4 (from the entry: 8.7, 0.4, 0.3, 6.4); frames 131 ms, main thread 105 ms; marks scr=8 bar=8 sin=8 chip=30 item=49 row=49 fresh=7 [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.7, Constructing StaticLayout 4.4, AndroidOwner:draw 4.2, Compose:recompose 2.4, TextStringSimpleNode::measure 2.3, Compose:applyChanges 2.0
  after fast type (x):  results
M clearf@x@r4: worst 17.8 ms CPU (rows composed in it 7); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 17.8 + next 0.4 (from the entry: 17.8, 0.4, 0.5, 0.4); frames 29 ms, main thread 37 ms; marks scr=2 bar=2 sin=2 chip=5 item=7 row=7 fresh=7
  worst frame self: Compose:recompose 4.6, TextStringSimpleNode::measure 3.1, AndroidOwner:measureAndLayout 3.0, AndroidOwner:draw 2.4, Constructing StaticLayout 2.1, Compose:applyChanges 1.2
M type@base@r4-1: worst 27.3 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 41 (11 with >= 3 ms); entry frame 24.9 + next 0.8 (from the entry: 24.9, 0.8, 1.1, 1.0); frames 173 ms, main thread 135 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.3, TextStringSimpleNode::measure 6.3, AndroidOwner:draw 5.8, Compose:recompose 3.1, Compose:applyChanges 1.8, Constructing StaticLayout 1.5
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 26.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 20 (1 with >= 3 ms); entry frame 26.9 + next 0.8 (from the entry: 26.9, 0.8, 0.6, 0.3); frames 39 ms, main thread 45 ms; marks 
  worst frame self: Compose:recompose 6.2, Compose:applyChanges 5.7, AndroidOwner:measureAndLayout 4.2, TextStringSimpleNode::measure 3.9, Constructing StaticLayout 3.1, AndroidOwner:draw 2.3
M type@base@r4-2: worst 34.5 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 2 of 36 (10 with >= 3 ms); entry frame 17.0 + next 0.5 (from the entry: 17.0, 0.5, 0.4, 0.4); frames 126 ms, main thread 94 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 11.4, AndroidOwner:measureAndLayout 4.7, Constructing StaticLayout 4.6, Compose:recompose 3.9, AndroidOwner:draw 2.8, Compose:applyChanges 2.6
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 19.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 20 (3 with >= 3 ms); entry frame 19.9 + next 19.7 (from the entry: 19.9, 19.7, 1.3, 1.2); frames 58 ms, main thread 41 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.0, Compose:recompose 3.5, TextStringSimpleNode::measure 3.2, AndroidOwner:draw 2.6, Compose:applyChanges 2.6, Constructing StaticLayout 2.0
M type@base@r4-3: worst 35.8 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 2 of 37 (11 with >= 3 ms); entry frame 22.0 + next 0.3 (from the entry: 22.0, 0.3, 0.7, 0.6); frames 171 ms, main thread 123 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.8, Compose:applyChanges 5.1, Compose:recompose 4.8, Constructing StaticLayout 4.7, AndroidOwner:draw 4.2, TextStringSimpleNode::measure 3.6
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 13.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 13.2 + next 13.1 (from the entry: 13.2, 13.1, 1.5, 1.4); frames 44 ms, main thread 36 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.3, Compose:recompose 1.8, AndroidOwner:draw 1.7, Compose:applyChanges 1.7, Constructing StaticLayout 1.4
M typef@base@r4: worst 21.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 43 (10 with >= 3 ms); entry frame 21.2 + next 21.1 (from the entry: 21.2, 21.1, 6.8, 6.7); frames 113 ms, main thread 81 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.3, AndroidOwner:measureAndLayout 4.1, TextStringSimpleNode::measure 2.8, Compose:applyChanges 2.4, Constructing StaticLayout 2.2, AndroidOwner:draw 1.7
  after fast type (base):  results
M clearf@base@r4: worst 11.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 11.5 + next 1.9 (from the entry: 11.5, 1.9, 0.2, 11.4); frames 31 ms, main thread 43 ms; marks 
  worst frame self: Recomposer:recompose 4.4, AndroidOwner:measureAndLayout 3.0, Compose:recompose 1.3, Compose:applyChanges 1.0, AndroidOwner:draw 0.6
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 12 | 30.5 / 30.9 / 43.8 | 20.2 | 0.5 | 17 | 13 | 146 (126–172) | 119 (96–128) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 12 | 26.1 / 28.7 / 43.4 | 16.6 | 0.5 | 13 | 6 | 158 (125–194) | 128 (98–140) | 8 / 8 / 8 / 25 / 5 / 54 / 54 / 19
type | x-fo | 12 | 23.1 / 23.0 / 33.0 | 15.4 | 0.6 | 8 | 4 | 139 (119–176) | 105 (91–124) | 8 / 8 / 8 / 25 / 4 / 58 / 58 / 18
type | x-nr | 12 | 22.9 / 25.8 / 45.6 | 19.4 | 0.4 | 8 | 3 | 140 (113–176) | 111 (98–143) | 8 / 8 / 8 / 25 / 4 / 56 / 18 / 18
type | x-old | 12 | 29.0 / 28.8 / 40.3 | 25.7 | 0.4 | 15 | 8 | 143 (107–180) | 104 (89–132) | 8 / 8 / 8 / 25 / 4 / 58 / 18 / 18
type | x-sx | 12 | 24.7 / 24.9 / 34.5 | 19.4 | 0.6 | 14 | 5 | 156 (118–174) | 115 (98–130) | 8 / 8 / 8 / 25 / 4 / 56 / 56 / 14
clear | base | 12 | 17.4 / 19.6 / 35.7 | 17.4 | 14.1 | 5 | 4 | 46 (40–56) | 38 (35–44) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 12 | 17.4 / 20.1 / 36.6 | 16.6 | 7.4 | 3 | 3 | 50 (36–53) | 44 (38–49) | 2 / 2 / 2 / 5 / 1 / 14 / 14 / 8
clear | x-fo | 12 | 17.5 / 20.6 / 40.6 | 17.5 | 15.0 | 4 | 3 | 50 (39–56) | 41 (36–48) | 2 / 2 / 2 / 5 / 1 / 14 / 14 / 8
clear | x-nr | 12 | 15.8 / 17.9 / 35.4 | 15.8 | 14.8 | 2 | 2 | 46 (35–55) | 39 (34–44) | 2 / 2 / 2 / 5 / 1 / 14 / 8 / 8
clear | x-old | 12 | 17.1 / 19.2 / 45.6 | 17.1 | 12.1 | 3 | 2 | 44 (33–51) | 38 (36–41) | 2 / 2 / 2 / 5 / 1 / 14 / 8 / 8
clear | x-sx | 12 | 19.2 / 20.6 / 35.0 | 19.2 | 17.4 | 3 | 2 | 52 (34–59) | 44 (38–49) | 2 / 2 / 2 / 5 / 1 / 14 / 14 / 8
typef | base | 4 | 19.9 / 19.3 / 28.6 | 18.8 | 18.6 | 2 | 0 | 113 (77–119) | 83 (69–87) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 4 | 15.8 / 18.0 / 35.1 | 4.3 | 0.2 | 4 | 2 | 98 (59–145) | 85 (60–106) | 8 / 8 / 8 / 30 / 0 / 46 / 46 / 4
typef | x-fo | 4 | 20.4 / 20.3 / 33.4 | 20.4 | 20.2 | 2 | 2 | 115 (76–135) | 86 (63–96) | 8 / 8 / 8 / 30 / 4 / 49 / 49 / 7
typef | x-nr | 4 | 19.1 / 18.8 / 30.0 | 11.5 | 11.3 | 2 | 1 | 115 (86–139) | 84 (70–96) | 8 / 8 / 8 / 32 / 2 / 49 / 7 / 7
typef | x-old | 4 | 23.3 / 26.4 / 43.6 | 23.3 | 23.2 | 4 | 2 | 127 (116–178) | 88 (84–116) | 8 / 8 / 8 / 30 / 4 / 44 / 12 / 12
typef | x-sx | 4 | 23.6 / 21.9 / 31.8 | 23.6 | 23.4 | 6 | 2 | 129 (79–177) | 93 (72–122) | 7 / 7 / 7 / 28 / 4 / 42 / 42 / 10
clearf | base | 4 | 16.9 / 18.1 / 27.2 | 16.9 | 0.5 | 1 | 0 | 33 (25–41) | 43 (34–50) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 4 | 18.6 / 20.4 / 32.8 | 18.6 | 0.4 | 1 | 1 | 29 (23–39) | 39 (31–50) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-fo | 4 | 14.0 / 15.9 / 24.1 | 14.0 | 0.5 | 0 | 0 | 24 (23–35) | 35 (34–43) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-nr | 4 | 14.9 / 18.8 / 33.4 | 14.9 | 0.3 | 1 | 1 | 26 (22–40) | 34 (31–50) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-old | 4 | 19.9 / 20.0 / 25.3 | 19.9 | 0.3 | 1 | 0 | 30 (26–43) | 38 (34–48) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
clearf | x-sx | 4 | 20.7 / 21.1 / 27.9 | 20.7 | 0.5 | 1 | 0 | 34 (29–38) | 47 (40–48) | 2 / 2 / 2 / 5 / 0 / 7 / 7 / 7
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 66
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3960', '6256', '7081', '7592', '8081', '8554', '9009', '9494', '9948', '10436', '10895', '11340', '12722', '13194', '13652', '14130', '14604', '15061', '15511', '15983', '16441', '16896']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 78
   skipped-frames events=78 max=193 total=5431
== Davey: 374
   davey events=374 max=3722ms median=794ms
== NativeLink: 22
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## za33

```
part za33; APK: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  INTEL(R) XEON(R) PLATINUM 8573C
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3623 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~Fk6pCa-CLyXsrNXITetwqg==/org.chyavorec.app-L4FWFgLj49qLLl-VRP4XLw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3724 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~-soExvp8lECt98IJ830pGw==/org.chyavorec.app.b-jbt6F7I_hr3boNDhd4o2PQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /data/app/~~6CaSfTYb9zioi9uhNNtrnQ==/org.chyavorec.app.c-yC82GKYemdZBCx8PqWK-HA==/base.apk| x86_64: [status=verify] [reason=install]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 3304 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~6CaSfTYb9zioi9uhNNtrnQ==/org.chyavorec.app.c-yC82GKYemdZBCx8PqWK-HA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 40.7 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 28 (10 with >= 3 ms); entry frame 40.7 + next 15.9 (from the entry: 40.7, 15.9, 0.9, 0.4); frames 137 ms, main thread 180 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.9, Compose:applyChanges 6.6, TextStringSimpleNode::measure 6.6, AndroidOwner:draw 5.1, TextLayout:initLayout 5.0, AndroidOwner:measureAndLayout 5.0
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 32.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (2 with >= 3 ms); entry frame 32.2 + next 0.4 (from the entry: 32.2, 0.4, 0.5, 0.9); frames 43 ms, main thread 59 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 14.1, Compose:recompose 6.6, AndroidOwner:draw 4.6, Compose:applyChanges 2.3, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.5
M type@base@r1-2: worst 25.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 25 (7 with >= 3 ms); entry frame 15.9 + next 1.3 (from the entry: 15.9, 1.3, 0.8, 3.1); frames 75 ms, main thread 115 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.0, AndroidOwner:measureAndLayout 4.7, TextStringSimpleNode::measure 3.7, AndroidOwner:draw 3.5, Compose:applyChanges 3.1, Record View#draw() 2.3
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 19.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 19.6 + next 1.4 (from the entry: 19.6, 1.4, 1.8, 0.8); frames 39 ms, main thread 54 ms; marks 
  worst frame self: Compose:recompose 3.5, TextStringSimpleNode::measure 3.5, Compose:applyChanges 3.3, AndroidOwner:measureAndLayout 3.2, Recomposer:recompose 1.9, AndroidOwner:draw 1.8
M type@base@r1-3: worst 38.2 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 26 (7 with >= 3 ms); entry frame 20.5 + next 0.3 (from the entry: 20.5, 0.3, 0.6, 9.5); frames 112 ms, main thread 141 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 11.7, Compose:applyChanges 8.4, Compose:recompose 7.4, AndroidOwner:draw 4.9, TextStringSimpleNode::measure 2.9, TextLayout:initLayout 1.5
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 13 (4 with >= 3 ms); entry frame 15.9 + next 1.6 (from the entry: 15.9, 1.6, 2.1, 0.7); frames 38 ms, main thread 57 ms; marks 
  worst frame self: Compose:recompose 3.5, AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 2.4, Compose:applyChanges 2.3, AndroidOwner:draw 1.6, TextLayout:initLayout 1.6
M typef@base@r1: worst 26.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 31 (7 with >= 3 ms); entry frame 26.2 + next 3.0 (from the entry: 26.2, 3.0, 4.1, 0.5); frames 69 ms, main thread 111 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.5, Compose:applyChanges 5.3, Compose:recompose 4.3, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.4, AndroidOwner:draw 1.1
  after fast type (base):  results
M clearf@base@r1: worst 21.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 8.3 + next 3.1 (from the entry: 8.3, 3.1, 0.2, 21.5); frames 39 ms, main thread 56 ms; marks 
  worst frame self: TextLayout:initLayout 6.8, Compose:applyChanges 3.6, AndroidOwner:measureAndLayout 3.1, Compose:recompose 3.1, TextStringSimpleNode::measure 2.9, AndroidOwner:draw 1.4
M type@m@r1-1: worst 35.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 39 (11 with >= 3 ms); entry frame 35.9 + next 1.5 (from the entry: 35.9, 1.5, 2.1, 1.4); frames 123 ms, main thread 189 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 9.4, AndroidOwner:measureAndLayout 8.8, Compose:recompose 7.9, Compose:applyChanges 2.5, Record View#draw() 2.3, TextLayout:initLayout 2.0
  after type 'приказ' (m): 250 results
M clear@m@r1-1: worst 28.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (3 with >= 3 ms); entry frame 28.1 + next 0.5 (from the entry: 28.1, 0.5, 0.5, 1.0); frames 41 ms, main thread 77 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.3, Compose:recompose 5.8, TextStringSimpleNode::measure 5.3, TextLayout:initLayout 4.5, AndroidOwner:draw 2.7, Compose:applyChanges 2.4
M type@m@r1-2: worst 43.3 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 28 (9 with >= 3 ms); entry frame 43.3 + next 0.5 (from the entry: 43.3, 0.5, 5.9, 0.7); frames 122 ms, main thread 172 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 23.8, AndroidOwner:measureAndLayout 7.0, AndroidOwner:draw 4.7, TextStringSimpleNode::measure 2.5, Compose:applyChanges 2.3, TextLayout:initLayout 1.6
  after type 'любов' (m): 196 results
M clear@m@r1-2: worst 36.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (2 with >= 3 ms); entry frame 36.0 + next 1.6 (from the entry: 36.0, 1.6, 1.0, 1.1); frames 54 ms, main thread 73 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 15.1, Compose:recompose 6.1, AndroidOwner:draw 4.5, Recomposer:recompose 3.1, Compose:applyChanges 2.5, TextStringSimpleNode::measure 2.3
M type@m@r1-3: worst 24.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 30 (9 with >= 3 ms); entry frame 14.2 + next 0.5 (from the entry: 14.2, 0.5, 1.8, 9.5); frames 120 ms, main thread 181 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.8, TextStringSimpleNode::measure 5.6, Compose:applyChanges 4.3, AndroidOwner:measureAndLayout 3.2, Compose:onForgotten 2.2, AndroidOwner:draw 1.2
  after type 'мария' (m): 44 results
M clear@m@r1-3: worst 16.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 16.6 + next 0.5 (from the entry: 16.6, 0.5, 0.6, 0.5); frames 37 ms, main thread 57 ms; marks 
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 3.0, TextStringSimpleNode::measure 2.4, AndroidOwner:draw 1.7, TextLayout:initLayout 1.6
M typef@m@r1: worst 21.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 30 (8 with >= 3 ms); entry frame 21.2 + next 5.0 (from the entry: 21.2, 5.0, 12.0, 2.7); frames 82 ms, main thread 119 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.2, AndroidOwner:measureAndLayout 4.1, TextStringSimpleNode::measure 4.1, Compose:applyChanges 2.8, AndroidOwner:draw 2.6, TextLayout:initLayout 2.0
  after fast type (m):  results
M clearf@m@r1: worst 14.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (4 with >= 3 ms); entry frame 14.7 + next 6.8 (from the entry: 14.7, 6.8, 0.7, 0.5); frames 32 ms, main thread 72 ms; marks 
  worst frame self: Compose:recompose 4.7, AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 1.5, TextLayout:initLayout 1.4, Compose:applyChanges 1.4
M type@x@r1-1: worst 30.2 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 35 (8 with >= 3 ms); entry frame 17.8 + next 2.1 (from the entry: 17.8, 2.1, 1.3, 6.1); frames 124 ms, main thread 177 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.6, Compose:recompose 6.9, Compose:applyChanges 4.9, AndroidOwner:draw 4.5, AndroidOwner:measureAndLayout 2.7, TextLayout:initLayout 1.3
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 19.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 19.0 + next 0.5 (from the entry: 19.0, 0.5, 0.6, 0.5); frames 29 ms, main thread 48 ms; marks 
  worst frame self: Compose:recompose 6.5, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.3, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.7, AndroidOwner:draw 1.6
M type@x@r1-2: worst 41.9 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 1 of 31 (10 with >= 3 ms); entry frame 29.1 + next 0.5 (from the entry: 29.1, 0.5, 3.9, 0.5); frames 119 ms, main thread 155 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 13.6, Compose:applyChanges 5.7, AndroidOwner:draw 5.0, TextLayout:initLayout 4.9, AndroidOwner:measureAndLayout 4.6, TextStringSimpleNode::measure 3.6
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 14.1 + next 0.6 (from the entry: 14.1, 0.6, 0.6, 0.5); frames 27 ms, main thread 39 ms; marks 
  worst frame self: Compose:recompose 3.3, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 2.2, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.5, AndroidOwner:draw 1.2
M type@x@r1-3: worst 30.3 ms CPU (rows composed in it 0); frames >16 4, >25 2, >30 1 of 31 (9 with >= 3 ms); entry frame 24.8 + next 0.4 (from the entry: 24.8, 0.4, 0.5, 3.4); frames 143 ms, main thread 204 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.1, Compose:recompose 6.0, TextStringSimpleNode::measure 5.0, Compose:applyChanges 4.7, AndroidOwner:draw 3.6, TextLayout:initLayout 1.5
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 15.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 15.6 + next 0.7 (from the entry: 15.6, 0.7, 0.5, 0.5); frames 31 ms, main thread 46 ms; marks 
  worst frame self: Compose:recompose 4.0, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.2, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.7, TextLayout:initLayout 1.5
M typef@x@r1: worst 16.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 34 (4 with >= 3 ms); entry frame 16.2 + next 2.9 (from the entry: 16.2, 2.9, 2.9, 0.4); frames 56 ms, main thread 89 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.8, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 3.1, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.4, AndroidOwner:draw 1.2
  after fast type (x):  results
M clearf@x@r1: worst 22.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 22.3 + next 0.4 (from the entry: 22.3, 0.4, 0.4, 0.6); frames 35 ms, main thread 51 ms; marks 
  worst frame self: Compose:recompose 7.4, TextStringSimpleNode::measure 5.8, AndroidOwner:measureAndLayout 3.1, TextLayout:initLayout 2.3, Compose:applyChanges 1.5, AndroidOwner:draw 1.5
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r2-1: worst 41.5 ms CPU (rows composed in it 0); frames >16 4, >25 3, >30 3 of 35 (10 with >= 3 ms); entry frame 14.7 + next 0.6 (from the entry: 14.7, 0.6, 0.8, 5.0); frames 180 ms, main thread 230 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 12.7, AndroidOwner:measureAndLayout 8.6, AndroidOwner:draw 6.1, TextStringSimpleNode::measure 4.2, Recomposer:recompose 3.4, TextLayout:initLayout 2.7
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 14.1 + next 0.7 (from the entry: 14.1, 0.7, 0.5, 0.4); frames 24 ms, main thread 38 ms; marks 
  worst frame self: Compose:recompose 3.3, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.1, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.5, TextLayout:initLayout 1.4
M type@x@r2-2: worst 22.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 29 (7 with >= 3 ms); entry frame 22.4 + next 0.5 (from the entry: 22.4, 0.5, 3.6, 1.8); frames 84 ms, main thread 124 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.6, TextStringSimpleNode::measure 4.0, Compose:onForgotten 3.3, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 2.0, TextLayout:initLayout 1.7
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 30.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 30.6 + next 4.8 (from the entry: 30.6, 4.8, 0.4, 0.4); frames 46 ms, main thread 61 ms; marks 
  worst frame self: TextStringSimpleNode::measure 9.4, AndroidOwner:measureAndLayout 6.3, TextLayout:initLayout 4.3, Compose:applyChanges 4.3, Compose:recompose 3.6, AndroidOwner:draw 1.7
M type@x@r2-3: worst 24.1 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 29 (10 with >= 3 ms); entry frame 19.1 + next 1.6 (from the entry: 19.1, 1.6, 7.3, 2.8); frames 127 ms, main thread 173 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, AndroidOwner:measureAndLayout 4.8, TextStringSimpleNode::measure 3.6, AndroidOwner:draw 3.4, Compose:applyChanges 1.9, TextLayout:initLayout 0.9
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 33.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 33.9 + next 0.6 (from the entry: 33.9, 0.6, 0.5, 0.5); frames 49 ms, main thread 64 ms; marks 
  worst frame self: TextStringSimpleNode::measure 8.3, AndroidOwner:measureAndLayout 7.2, Compose:recompose 5.5, AndroidOwner:draw 4.7, Compose:onRemembered 3.3, Compose:applyChanges 2.5
M typef@x@r2: worst 33.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 28 (7 with >= 3 ms); entry frame 33.0 + next 2.6 (from the entry: 33.0, 2.6, 5.7, 2.5); frames 87 ms, main thread 128 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.6, TextLayout:initLayout 4.8, AndroidOwner:draw 4.8, Recomposer:recompose 3.6, AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 2.5
  after fast type (x):  results
M clearf@x@r2: worst 30.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (3 with >= 3 ms); entry frame 30.4 + next 3.5 (from the entry: 30.4, 3.5, 0.8, 0.4); frames 45 ms, main thread 63 ms; marks 
  worst frame self: Compose:recompose 10.9, TextStringSimpleNode::measure 7.8, AndroidOwner:draw 4.7, AndroidOwner:measureAndLayout 2.9, TextLayout:initLayout 1.6, Compose:applyChanges 1.6
M type@m@r2-1: worst 42.6 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 1 of 36 (11 with >= 3 ms); entry frame 10.0 + next 0.5 (from the entry: 10.0, 0.5, 0.0, 5.5); frames 148 ms, main thread 199 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 10.4, Compose:applyChanges 9.7, AndroidOwner:measureAndLayout 6.7, TextLayout:initLayout 5.1, AndroidOwner:draw 4.9, Compose:recompose 4.6
  after type 'приказ' (m): 250 results
M clear@m@r2-1: worst 34.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 34.3 + next 2.3 (from the entry: 34.3, 2.3, 4.7, 0.5); frames 50 ms, main thread 68 ms; marks 
  worst frame self: TextLayout:initLayout 8.9, TextStringSimpleNode::measure 5.9, Compose:recompose 5.4, AndroidOwner:draw 4.6, Compose:onForgotten 3.3, AndroidOwner:measureAndLayout 3.0
M type@m@r2-2: worst 43.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 30 (9 with >= 3 ms); entry frame 13.9 + next 0.4 (from the entry: 13.9, 0.4, 0.0, 15.0); frames 117 ms, main thread 160 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 12.6, Compose:recompose 10.9, AndroidOwner:measureAndLayout 5.8, Compose:applyChanges 5.7, AndroidOwner:draw 5.0, TextLayout:initLayout 1.8
  after type 'любов' (m): 196 results
M clear@m@r2-2: worst 33.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 33.9 + next 0.6 (from the entry: 33.9, 0.6, 0.6, 0.5); frames 54 ms, main thread 71 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.4, Compose:recompose 7.1, TextStringSimpleNode::measure 6.9, TextLayout:initLayout 5.0, Compose:applyChanges 3.7, AndroidOwner:draw 1.8
M type@m@r2-3: worst 39.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 32 (11 with >= 3 ms); entry frame 39.4 + next 4.0 (from the entry: 39.4, 4.0, 1.7, 3.5); frames 127 ms, main thread 166 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.6, TextStringSimpleNode::measure 9.0, Compose:applyChanges 5.9, AndroidOwner:draw 4.7, Compose:recompose 4.3, Compose:onForgotten 3.3
  after type 'мария' (m): 44 results
M clear@m@r2-3: worst 14.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (4 with >= 3 ms); entry frame 14.9 + next 3.4 (from the entry: 14.9, 3.4, 0.6, 0.7); frames 35 ms, main thread 50 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.0, Compose:recompose 2.9, Compose:applyChanges 2.2, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.5, TextLayout:initLayout 1.5
M typef@m@r2: worst 8.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 33 (7 with >= 3 ms); entry frame 8.4 + next 0.7 (from the entry: 8.4, 0.7, 0.1, 5.4); frames 55 ms, main thread 83 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.6, AndroidOwner:draw 2.1, Compose:recompose 1.9, Compose:applyChanges 0.5
  after fast type (m):  results
M clearf@m@r2: worst 27.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (2 with >= 3 ms); entry frame 27.6 + next 0.4 (from the entry: 27.6, 0.4, 0.6, 0.5); frames 39 ms, main thread 60 ms; marks 
  worst frame self: Compose:recompose 11.8, Compose:applyChanges 6.7, AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.2, TextLayout:initLayout 1.6, AndroidOwner:draw 1.5
M type@base@r2-1: worst 24.0 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 28 (8 with >= 3 ms); entry frame 18.1 + next 6.1 (from the entry: 18.1, 6.1, 0.6, 22.9); frames 118 ms, main thread 168 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.0, Compose:recompose 4.7, AndroidOwner:measureAndLayout 3.7, Compose:applyChanges 3.4, TextLayout:initLayout 2.2, AndroidOwner:draw 1.5
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 14.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 14 (2 with >= 3 ms); entry frame 14.2 + next 0.4 (from the entry: 14.2, 0.4, 0.6, 0.6); frames 27 ms, main thread 43 ms; marks 
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.2, Compose:applyChanges 2.2, TextLayout:initLayout 1.5, AndroidOwner:draw 1.2
M type@base@r2-2: worst 25.5 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 25 (9 with >= 3 ms); entry frame 25.5 + next 3.4 (from the entry: 25.5, 3.4, 3.9, 6.4); frames 88 ms, main thread 127 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.3, AndroidOwner:draw 4.4, AndroidOwner:measureAndLayout 4.2, TextStringSimpleNode::measure 3.8, Compose:applyChanges 2.2, TextLayout:initLayout 1.6
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 15.7 + next 1.3 (from the entry: 15.7, 1.3, 1.3, 1.5); frames 31 ms, main thread 46 ms; marks 
  worst frame self: Compose:recompose 3.5, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 2.3, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 1.7, TextLayout:initLayout 1.4
M type@base@r2-3: worst 30.4 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 1 of 24 (8 with >= 3 ms); entry frame 20.9 + next 0.4 (from the entry: 20.9, 0.4, 3.6, 26.2); frames 121 ms, main thread 162 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.6, TextStringSimpleNode::measure 6.9, AndroidOwner:measureAndLayout 5.9, Compose:applyChanges 5.2, AndroidOwner:draw 1.3, TextLayout:initLayout 0.9
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 31.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (3 with >= 3 ms); entry frame 8.3 + next 2.1 (from the entry: 8.3, 2.1, 1.2, 31.9); frames 54 ms, main thread 70 ms; marks 
  worst frame self: TextStringSimpleNode::measure 8.1, Compose:recompose 7.8, AndroidOwner:measureAndLayout 5.3, AndroidOwner:draw 4.6, Compose:applyChanges 3.1, TextLayout:initLayout 1.5
M typef@base@r2: worst 29.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 32 (8 with >= 3 ms); entry frame 29.3 + next 0.5 (from the entry: 29.3, 0.5, 7.2, 0.2); frames 76 ms, main thread 121 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 11.2, Compose:recompose 5.9, Compose:applyChanges 5.3, AndroidOwner:measureAndLayout 3.3, TextLayout:initLayout 1.3, AndroidOwner:draw 1.2
  after fast type (base):  results
M clearf@base@r2: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 12.8 + next 1.3 (from the entry: 12.8, 1.3, 2.5, 0.5); frames 31 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.7, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.7, Compose:applyChanges 1.3, AndroidOwner:draw 1.3
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 31.1 ms CPU (rows composed in it 0); frames >16 4, >25 1, >30 1 of 29 (9 with >= 3 ms); entry frame 18.0 + next 0.4 (from the entry: 18.0, 0.4, 6.5, 0.6); frames 128 ms, main thread 173 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.7, TextStringSimpleNode::measure 6.1, Compose:applyChanges 5.1, Compose:onForgotten 3.2, AndroidOwner:measureAndLayout 2.9, AndroidOwner:draw 1.6
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 19.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 19.5 + next 0.4 (from the entry: 19.5, 0.4, 0.5, 0.5); frames 29 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 4.6, AndroidOwner:measureAndLayout 3.8, TextStringSimpleNode::measure 2.9, Compose:applyChanges 2.7, TextLayout:initLayout 1.8, Recomposer:recompose 1.5
M type@base@r3-2: worst 19.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 25 (7 with >= 3 ms); entry frame 14.5 + next 0.5 (from the entry: 14.5, 0.5, 0.7, 13.9); frames 80 ms, main thread 124 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.4, AndroidOwner:measureAndLayout 4.2, TextStringSimpleNode::measure 3.1, Compose:applyChanges 2.6, AndroidOwner:draw 1.9, TextLayout:initLayout 1.6
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 34.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 34.8 + next 0.5 (from the entry: 34.8, 0.5, 0.6, 0.7); frames 54 ms, main thread 66 ms; marks 
  worst frame self: TextLayout:initLayout 8.3, Compose:recompose 7.1, Compose:applyChanges 6.4, AndroidOwner:measureAndLayout 4.4, TextStringSimpleNode::measure 4.3, AndroidOwner:draw 1.8
M type@base@r3-3: worst 35.3 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 27 (6 with >= 3 ms); entry frame 17.1 + next 0.5 (from the entry: 17.1, 0.5, 0.7, 3.3); frames 97 ms, main thread 129 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 15.4, Compose:recompose 7.6, Compose:applyChanges 5.3, TextStringSimpleNode::measure 2.7, AndroidOwner:draw 1.7, TextLayout:initLayout 1.4
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 16.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (3 with >= 3 ms); entry frame 16.2 + next 1.5 (from the entry: 16.2, 1.5, 1.3, 1.6); frames 38 ms, main thread 58 ms; marks 
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 3.4, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M typef@base@r3: worst 32.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 27 (7 with >= 3 ms); entry frame 8.0 + next 0.3 (from the entry: 8.0, 0.3, 32.8, 4.0); frames 89 ms, main thread 120 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.9, AndroidOwner:measureAndLayout 6.2, AndroidOwner:draw 4.9, TextStringSimpleNode::measure 4.2, TextLayout:initLayout 4.2, Recomposer:recompose 3.4
  after fast type (base):  results
M clearf@base@r3: worst 30.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (2 with >= 3 ms); entry frame 30.3 + next 0.3 (from the entry: 30.3, 0.3, 0.5, 0.4); frames 43 ms, main thread 67 ms; marks 
  worst frame self: Compose:applyChanges 6.9, TextStringSimpleNode::measure 6.7, AndroidOwner:measureAndLayout 6.4, Compose:recompose 4.2, AndroidOwner:draw 3.2, TextLayout:initLayout 2.0
M type@m@r3-1: worst 42.9 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 33 (9 with >= 3 ms); entry frame 42.9 + next 0.5 (from the entry: 42.9, 0.5, 0.5, 10.2); frames 147 ms, main thread 192 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 11.2, Compose:applyChanges 9.7, TextLayout:initLayout 9.2, AndroidOwner:measureAndLayout 6.5, TextStringSimpleNode::measure 3.4, AndroidOwner:draw 1.5
  after type 'приказ' (m): 250 results
M clear@m@r3-1: worst 14.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 14.6 + next 0.5 (from the entry: 14.6, 0.5, 2.3, 0.7); frames 27 ms, main thread 43 ms; marks 
  worst frame self: Compose:recompose 3.3, AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.2, Compose:applyChanges 2.1, AndroidOwner:draw 1.6, TextLayout:initLayout 1.5
M type@m@r3-2: worst 30.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 31 (8 with >= 3 ms); entry frame 17.2 + next 0.6 (from the entry: 17.2, 0.6, 0.6, 4.7); frames 94 ms, main thread 132 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 9.2, Compose:recompose 8.0, TextStringSimpleNode::measure 4.4, AndroidOwner:measureAndLayout 3.9, AndroidOwner:draw 1.7, TextLayout:initLayout 1.7
  after type 'любов' (m): 196 results
M clear@m@r3-2: worst 15.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 15.6 + next 1.7 (from the entry: 15.6, 1.7, 1.5, 1.0); frames 34 ms, main thread 50 ms; marks 
  worst frame self: Compose:recompose 3.6, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 2.3, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 1.5, TextLayout:initLayout 1.4
M type@m@r3-3: worst 25.3 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 31 (9 with >= 3 ms); entry frame 15.6 + next 1.1 (from the entry: 15.6, 1.1, 12.2, 0.8); frames 116 ms, main thread 157 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.0, Compose:recompose 4.9, TextStringSimpleNode::measure 3.9, Compose:applyChanges 3.5, AndroidOwner:draw 1.5, TextLayout:initLayout 1.2
  after type 'мария' (m): 44 results
M clear@m@r3-3: worst 30.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (2 with >= 3 ms); entry frame 30.9 + next 1.4 (from the entry: 30.9, 1.4, 1.1, 1.0); frames 48 ms, main thread 66 ms; marks 
  worst frame self: Compose:applyChanges 10.0, TextStringSimpleNode::measure 7.7, AndroidOwner:measureAndLayout 4.0, Compose:recompose 3.6, TextLayout:initLayout 3.0, AndroidOwner:draw 1.3
M typef@m@r3: worst 43.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 33 (9 with >= 3 ms); entry frame 43.6 + next 4.2 (from the entry: 43.6, 4.2, 2.8, 10.4); frames 102 ms, main thread 132 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 13.6, Compose:applyChanges 8.3, TextLayout:initLayout 8.0, Compose:recompose 4.5, Choreographer#scheduleVsyncLocked 3.2, TextStringSimpleNode::measure 2.7
  after fast type (m):  results
M clearf@m@r3: worst 27.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (2 with >= 3 ms); entry frame 27.1 + next 0.5 (from the entry: 27.1, 0.5, 0.7, 0.7); frames 38 ms, main thread 54 ms; marks 
  worst frame self: Compose:recompose 6.9, TextStringSimpleNode::measure 5.4, Compose:applyChanges 5.0, AndroidOwner:draw 4.6, AndroidOwner:measureAndLayout 2.9, TextLayout:initLayout 1.5
M type@x@r3-1: worst 39.2 ms CPU (rows composed in it 0); frames >16 4, >25 3, >30 2 of 34 (8 with >= 3 ms); entry frame 26.7 + next 0.5 (from the entry: 26.7, 0.5, 0.5, 3.6); frames 156 ms, main thread 197 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.6, Compose:recompose 8.5, Compose:applyChanges 8.1, TextStringSimpleNode::measure 7.5, TextLayout:initLayout 3.1, AndroidOwner:draw 1.8
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 32.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (1 with >= 3 ms); entry frame 32.5 + next 0.8 (from the entry: 32.5, 0.8, 0.5, 0.5); frames 41 ms, main thread 56 ms; marks 
  worst frame self: Compose:recompose 7.0, AndroidOwner:measureAndLayout 5.8, Compose:applyChanges 5.4, TextStringSimpleNode::measure 5.1, Recomposer:recompose 3.5, AndroidOwner:draw 3.5
M type@x@r3-2: worst 33.5 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 28 (6 with >= 3 ms); entry frame 8.1 + next 0.3 (from the entry: 8.1, 0.3, 19.4, 1.3); frames 93 ms, main thread 131 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.1, Compose:recompose 7.2, Compose:applyChanges 5.0, AndroidOwner:draw 4.9, TextStringSimpleNode::measure 3.4, TextLayout:initLayout 1.6
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 26.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 16 (3 with >= 3 ms); entry frame 26.7 + next 0.7 (from the entry: 26.7, 0.7, 0.4, 0.4); frames 41 ms, main thread 57 ms; marks 
  worst frame self: Compose:applyChanges 8.6, Compose:recompose 5.4, AndroidOwner:measureAndLayout 4.4, TextLayout:initLayout 2.7, TextStringSimpleNode::measure 2.5, AndroidOwner:draw 1.8
M type@x@r3-3: worst 35.8 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 1 of 29 (7 with >= 3 ms); entry frame 16.0 + next 1.1 (from the entry: 16.0, 1.1, 2.2, 3.6); frames 119 ms, main thread 157 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 12.3, Compose:recompose 9.9, Compose:applyChanges 5.1, TextStringSimpleNode::measure 3.0, AndroidOwner:draw 2.4, TextLayout:initLayout 1.5
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 16.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 16.2 + next 0.5 (from the entry: 16.2, 0.5, 0.5, 0.5); frames 30 ms, main thread 46 ms; marks 
  worst frame self: Compose:recompose 4.2, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.5, TextStringSimpleNode::measure 2.2, TextLayout:initLayout 1.6, AndroidOwner:draw 1.4
M typef@x@r3: worst 4.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 32 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 36 ms, main thread 70 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.1, Compose:applyChanges 0.7, Compose:onForgotten 0.6
  after fast type (x):  results
M clearf@x@r3: worst 23.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 23.7 + next 0.6 (from the entry: 23.7, 0.6, 0.5, 3.5); frames 38 ms, main thread 55 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 11.4, Compose:recompose 3.4, TextStringSimpleNode::measure 2.7, TextLayout:initLayout 1.9, AndroidOwner:draw 1.9, Compose:applyChanges 1.6
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r4-1: worst 41.6 ms CPU (rows composed in it 0); frames >16 5, >25 2, >30 2 of 33 (8 with >= 3 ms); entry frame 17.7 + next 1.8 (from the entry: 17.7, 1.8, 3.6, 3.8); frames 164 ms, main thread 227 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 12.0, AndroidOwner:measureAndLayout 10.3, Compose:recompose 7.4, TextStringSimpleNode::measure 4.4, AndroidOwner:draw 4.2, TextLayout:initLayout 2.0
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 15.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (1 with >= 3 ms); entry frame 15.4 + next 0.6 (from the entry: 15.4, 0.6, 0.5, 0.5); frames 24 ms, main thread 37 ms; marks 
  worst frame self: Compose:recompose 3.8, AndroidOwner:measureAndLayout 2.9, TextStringSimpleNode::measure 2.4, Compose:applyChanges 2.3, TextLayout:initLayout 1.4, AndroidOwner:draw 1.4
M type@x@r4-2: worst 23.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 30 (7 with >= 3 ms); entry frame 20.0 + next 0.5 (from the entry: 20.0, 0.5, 0.4, 1.8); frames 82 ms, main thread 117 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.6, AndroidOwner:measureAndLayout 4.2, TextStringSimpleNode::measure 3.5, Compose:onForgotten 3.3, Compose:applyChanges 3.3, AndroidOwner:draw 1.8
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 16.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 16.9 + next 0.5 (from the entry: 16.9, 0.5, 0.4, 0.5); frames 29 ms, main thread 43 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.7, Compose:recompose 3.4, Compose:applyChanges 3.4, TextStringSimpleNode::measure 2.4, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M type@x@r4-3: worst 24.6 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 31 (7 with >= 3 ms); entry frame 24.0 + next 0.8 (from the entry: 24.0, 0.8, 4.1, 0.5); frames 105 ms, main thread 146 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.3, Compose:applyChanges 5.1, AndroidOwner:measureAndLayout 4.4, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.8, TextLayout:initLayout 1.2
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 15.9 + next 0.7 (from the entry: 15.9, 0.7, 0.5, 0.4); frames 31 ms, main thread 45 ms; marks 
  worst frame self: Compose:recompose 3.8, AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 2.3, Compose:applyChanges 2.3, TextLayout:initLayout 1.6, AndroidOwner:draw 1.6
M typef@x@r4: worst 5.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 34 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 40 ms, main thread 70 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 4.3, Compose:recompose 0.8
  after fast type (x):  results
M clearf@x@r4: worst 19.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 19.2 + next 6.7 (from the entry: 19.2, 6.7, 0.4, 0.5); frames 36 ms, main thread 52 ms; marks 
  worst frame self: Compose:applyChanges 4.7, Compose:recompose 4.6, AndroidOwner:measureAndLayout 3.6, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.6, AndroidOwner:draw 1.5
M type@m@r4-1: worst 47.9 ms CPU (rows composed in it 0); frames >16 4, >25 3, >30 2 of 34 (11 with >= 3 ms); entry frame 27.6 + next 0.6 (from the entry: 27.6, 0.6, 0.5, 3.9); frames 179 ms, main thread 236 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 15.7, AndroidOwner:measureAndLayout 10.3, TextStringSimpleNode::measure 8.2, Compose:applyChanges 5.8, AndroidOwner:draw 4.6, TextLayout:initLayout 2.0
  after type 'приказ' (m): 250 results
M clear@m@r4-1: worst 17.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 17.7 + next 0.5 (from the entry: 17.7, 0.5, 0.5, 0.5); frames 30 ms, main thread 46 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.9, Compose:recompose 3.6, TextStringSimpleNode::measure 3.2, Compose:applyChanges 2.0, TextLayout:initLayout 1.6, AndroidOwner:draw 1.3
M type@m@r4-2: worst 49.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 30 (10 with >= 3 ms); entry frame 14.3 + next 0.5 (from the entry: 14.3, 0.5, 0.5, 8.9); frames 124 ms, main thread 169 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 20.0, TextStringSimpleNode::measure 9.4, AndroidOwner:measureAndLayout 6.8, Compose:applyChanges 5.6, AndroidOwner:draw 5.0, TextLayout:initLayout 1.6
  after type 'любов' (m): 196 results
M clear@m@r4-2: worst 35.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (4 with >= 3 ms); entry frame 35.9 + next 1.9 (from the entry: 35.9, 1.9, 3.5, 3.9); frames 56 ms, main thread 71 ms; marks 
  worst frame self: Compose:recompose 11.6, Compose:applyChanges 8.4, AndroidOwner:measureAndLayout 6.3, TextLayout:initLayout 4.8, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.4
M type@m@r4-3: worst 18.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 31 (7 with >= 3 ms); entry frame 18.5 + next 1.0 (from the entry: 18.5, 1.0, 3.5, 0.8); frames 95 ms, main thread 130 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.8, Compose:recompose 3.4, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 2.2, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
  after type 'мария' (m): 44 results
M clear@m@r4-3: worst 15.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (4 with >= 3 ms); entry frame 15.5 + next 6.2 (from the entry: 15.5, 6.2, 3.2, 1.5); frames 40 ms, main thread 53 ms; marks 
  worst frame self: Compose:recompose 3.6, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 2.5, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M typef@m@r4: worst 18.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 32 (9 with >= 3 ms); entry frame 8.8 + next 2.3 (from the entry: 8.8, 2.3, 6.8, 0.5); frames 98 ms, main thread 135 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.3, AndroidOwner:measureAndLayout 4.1, Compose:applyChanges 2.5, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.7, AndroidOwner:draw 1.6
  after fast type (m):  results
M clearf@m@r4: worst 12.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 12.6 + next 0.5 (from the entry: 12.6, 0.5, 5.0, 0.4); frames 27 ms, main thread 43 ms; marks 
  worst frame self: Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.4, TextLayout:initLayout 1.4, AndroidOwner:draw 1.3
M type@base@r4-1: worst 40.2 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 27 (9 with >= 3 ms); entry frame 19.4 + next 0.4 (from the entry: 19.4, 0.4, 0.6, 6.5); frames 116 ms, main thread 154 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 11.0, AndroidOwner:draw 6.6, TextStringSimpleNode::measure 6.5, Compose:applyChanges 5.6, AndroidOwner:measureAndLayout 4.7, Recomposer:recompose 3.5
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 32.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (2 with >= 3 ms); entry frame 32.1 + next 0.4 (from the entry: 32.1, 0.4, 0.7, 0.5); frames 43 ms, main thread 55 ms; marks 
  worst frame self: Compose:recompose 6.9, AndroidOwner:draw 6.4, AndroidOwner:measureAndLayout 5.9, Compose:applyChanges 5.4, Compose:onRemembered 3.2, TextStringSimpleNode::measure 2.1
M type@base@r4-2: worst 49.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 26 (7 with >= 3 ms); entry frame 11.2 + next 0.4 (from the entry: 11.2, 0.4, 0.6, 3.5); frames 88 ms, main thread 123 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 18.3, Compose:recompose 9.5, Compose:applyChanges 6.9, AndroidOwner:draw 5.8, AndroidOwner:measureAndLayout 4.8, TextLayout:initLayout 2.2
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 34.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 13 (3 with >= 3 ms); entry frame 13.8 + next 1.6 (from the entry: 13.8, 1.6, 1.7, 34.2); frames 60 ms, main thread 71 ms; marks 
  worst frame self: Compose:recompose 8.5, AndroidOwner:measureAndLayout 6.3, AndroidOwner:draw 5.6, Compose:applyChanges 5.3, TextStringSimpleNode::measure 5.2, TextLayout:initLayout 1.9
M type@base@r4-3: worst 28.8 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 25 (7 with >= 3 ms); entry frame 28.8 + next 0.4 (from the entry: 28.8, 0.4, 0.5, 6.3); frames 117 ms, main thread 150 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.6, Compose:recompose 5.4, TextStringSimpleNode::measure 4.6, Compose:applyChanges 4.2, AndroidOwner:draw 3.3, TextLayout:initLayout 1.7
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 18.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 18.4 + next 2.0 (from the entry: 18.4, 2.0, 1.1, 1.7); frames 34 ms, main thread 46 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.4, Compose:recompose 3.0, Compose:applyChanges 2.3, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 2.2, TextLayout:initLayout 1.5
M typef@base@r4: worst 44.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 27 (10 with >= 3 ms); entry frame 44.3 + next 5.1 (from the entry: 44.3, 5.1, 1.7, 5.8); frames 101 ms, main thread 140 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 14.1, Compose:applyChanges 8.5, AndroidOwner:measureAndLayout 7.9, TextLayout:initLayout 4.9, AndroidOwner:draw 4.5, TextStringSimpleNode::measure 3.0
  after fast type (base):  results
M clearf@base@r4: worst 27.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (3 with >= 3 ms); entry frame 27.3 + next 0.3 (from the entry: 27.3, 0.3, 0.5, 0.4); frames 41 ms, main thread 61 ms; marks 
  worst frame self: AndroidOwner:draw 6.1, AndroidOwner:measureAndLayout 6.0, TextStringSimpleNode::measure 5.3, TextLayout:initLayout 3.8, Compose:recompose 3.0, Compose:applyChanges 2.5
## T5. Round 5: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r5-1: worst 37.4 ms CPU (rows composed in it 0); frames >16 4, >25 1, >30 1 of 28 (9 with >= 3 ms); entry frame 19.9 + next 0.3 (from the entry: 19.9, 0.3, 0.5, 5.3); frames 134 ms, main thread 178 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.1, Compose:applyChanges 8.7, Compose:recompose 7.5, Record View#draw() 3.3, TextStringSimpleNode::measure 3.2, AndroidOwner:draw 1.7
  after type 'приказ' (base): 250 results
M clear@base@r5-1: worst 13.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 14 (2 with >= 3 ms); entry frame 13.9 + next 0.4 (from the entry: 13.9, 0.4, 0.5, 0.4); frames 26 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 2.1, TextStringSimpleNode::measure 2.0, TextLayout:initLayout 1.6, AndroidOwner:draw 1.5
M type@base@r5-2: worst 46.1 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 1 of 24 (8 with >= 3 ms); entry frame 30.0 + next 0.5 (from the entry: 30.0, 0.5, 3.4, 46.1); frames 118 ms, main thread 152 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 11.1, Compose:recompose 10.8, TextLayout:initLayout 9.0, Compose:applyChanges 5.7, AndroidOwner:measureAndLayout 4.1, AndroidOwner:draw 4.1
  after type 'любов' (base): 196 results
M clear@base@r5-2: worst 15.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (5 with >= 3 ms); entry frame 15.1 + next 6.8 (from the entry: 15.1, 6.8, 4.3, 3.3); frames 41 ms, main thread 54 ms; marks 
  worst frame self: Compose:recompose 3.6, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.2, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M type@base@r5-3: worst 31.0 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 26 (8 with >= 3 ms); entry frame 22.3 + next 0.3 (from the entry: 22.3, 0.3, 0.5, 6.6); frames 107 ms, main thread 150 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.3, TextStringSimpleNode::measure 5.8, Compose:recompose 5.7, Compose:applyChanges 5.2, AndroidOwner:draw 1.6, TextLayout:initLayout 1.4
  after type 'мария' (base): 44 results
M clear@base@r5-3: worst 15.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (3 with >= 3 ms); entry frame 15.1 + next 1.3 (from the entry: 15.1, 1.3, 1.1, 4.9); frames 35 ms, main thread 48 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.3, Compose:recompose 3.2, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.5, TextLayout:initLayout 1.5
M typef@base@r5: worst 16.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 30 (8 with >= 3 ms); entry frame 16.8 + next 6.3 (from the entry: 16.8, 6.3, 3.8, 4.9); frames 69 ms, main thread 96 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.0, AndroidOwner:measureAndLayout 3.8, Compose:applyChanges 2.5, TextStringSimpleNode::measure 2.4, TextLayout:initLayout 1.6, AndroidOwner:draw 1.4
  after fast type (base):  results
M clearf@base@r5: worst 28.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 18 (2 with >= 3 ms); entry frame 9.0 + next 1.5 (from the entry: 9.0, 1.5, 0.2, 28.5); frames 43 ms, main thread 62 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 11.2, Compose:recompose 6.0, Compose:applyChanges 5.7, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.5, TextLayout:initLayout 1.4
M type@m@r5-1: worst 53.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 36 (9 with >= 3 ms); entry frame 22.2 + next 0.5 (from the entry: 22.2, 0.5, 0.4, 7.1); frames 139 ms, main thread 175 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 13.2, Compose:applyChanges 12.9, AndroidOwner:measureAndLayout 10.8, Compose:recompose 9.3, AndroidOwner:draw 2.9, TextLayout:initLayout 2.2
  after type 'приказ' (m): 250 results
M clear@m@r5-1: worst 33.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (2 with >= 3 ms); entry frame 33.6 + next 0.9 (from the entry: 33.6, 0.9, 0.6, 0.6); frames 46 ms, main thread 60 ms; marks 
  worst frame self: Compose:recompose 10.2, Compose:applyChanges 8.1, AndroidOwner:measureAndLayout 6.1, AndroidOwner:draw 4.5, TextStringSimpleNode::measure 2.2, TextLayout:initLayout 1.5
M type@m@r5-2: worst 35.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 29 (8 with >= 3 ms); entry frame 35.1 + next 0.5 (from the entry: 35.1, 0.5, 6.5, 0.6); frames 100 ms, main thread 158 ms; marks  [no input slice: from the trace start]
  worst frame self: TextLayout:initLayout 11.4, AndroidOwner:measureAndLayout 6.9, TextStringSimpleNode::measure 6.2, Compose:recompose 5.6, Compose:applyChanges 2.3, AndroidOwner:draw 1.7
  after type 'любов' (m): 196 results
M clear@m@r5-2: worst 34.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 34.4 + next 4.7 (from the entry: 34.4, 4.7, 1.1, 1.0); frames 56 ms, main thread 70 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.9, Compose:recompose 6.5, Compose:applyChanges 5.5, TextLayout:initLayout 5.3, TextStringSimpleNode::measure 3.4, Compose:unobserve 3.1
M type@m@r5-3: worst 17.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 31 (8 with >= 3 ms); entry frame 11.0 + next 0.5 (from the entry: 11.0, 0.5, 0.0, 17.2); frames 104 ms, main thread 152 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.6, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 2.3, Compose:applyChanges 1.7, TextLayout:initLayout 1.4, AndroidOwner:draw 1.2
  after type 'мария' (m): 44 results
M clear@m@r5-3: worst 18.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 18.6 + next 1.4 (from the entry: 18.6, 1.4, 1.6, 0.5); frames 34 ms, main thread 49 ms; marks 
  worst frame self: Compose:recompose 4.6, AndroidOwner:measureAndLayout 4.1, TextStringSimpleNode::measure 2.5, Compose:applyChanges 2.4, TextLayout:initLayout 2.1, AndroidOwner:draw 1.7
M typef@m@r5: worst 26.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 31 (9 with >= 3 ms); entry frame 26.8 + next 3.7 (from the entry: 26.8, 3.7, 9.1, 10.3); frames 97 ms, main thread 130 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.1, Compose:recompose 5.3, TextStringSimpleNode::measure 4.3, Compose:applyChanges 3.7, TextLayout:initLayout 2.5, AndroidOwner:draw 2.5
  after fast type (m):  results
M clearf@m@r5: worst 28.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (4 with >= 3 ms); entry frame 28.4 + next 5.7 (from the entry: 28.4, 5.7, 0.4, 0.3); frames 46 ms, main thread 61 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.2, Compose:applyChanges 6.6, Compose:recompose 6.5, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 1.5, TextLayout:initLayout 1.5
M type@x@r5-1: worst 49.2 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 1 of 33 (9 with >= 3 ms); entry frame 12.9 + next 0.5 (from the entry: 12.9, 0.5, 0.5, 2.0); frames 146 ms, main thread 189 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 15.9, AndroidOwner:measureAndLayout 13.2, TextStringSimpleNode::measure 9.3, AndroidOwner:draw 5.0, Compose:applyChanges 2.6, TextLayout:initLayout 2.0
  after type 'приказ' (x): 250 results
M clear@x@r5-1: worst 30.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (2 with >= 3 ms); entry frame 30.9 + next 0.6 (from the entry: 30.9, 0.6, 0.5, 0.5); frames 42 ms, main thread 57 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 14.2, TextStringSimpleNode::measure 6.6, Compose:recompose 3.8, Compose:applyChanges 2.3, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M type@x@r5-2: worst 31.2 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 31 (6 with >= 3 ms); entry frame 31.2 + next 0.5 (from the entry: 31.2, 0.5, 4.8, 2.1); frames 87 ms, main thread 129 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.0, AndroidOwner:draw 5.5, TextLayout:initLayout 4.8, Compose:recompose 4.6, TextStringSimpleNode::measure 4.2, Compose:applyChanges 2.9
  after type 'любов' (x): 196 results
M clear@x@r5-2: worst 17.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 17.1 + next 1.8 (from the entry: 17.1, 1.8, 0.5, 0.4); frames 32 ms, main thread 46 ms; marks 
  worst frame self: TextStringSimpleNode::measure 4.3, Compose:recompose 3.8, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.1, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M type@x@r5-3: worst 25.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 30 (8 with >= 3 ms); entry frame 16.0 + next 6.7 (from the entry: 16.0, 6.7, 0.7, 1.9); frames 107 ms, main thread 148 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, AndroidOwner:measureAndLayout 6.3, TextLayout:initLayout 4.4, TextStringSimpleNode::measure 2.4, Compose:applyChanges 1.6, AndroidOwner:draw 1.6
  after type 'мария' (x): 44 results
M clear@x@r5-3: worst 16.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 16.8 + next 0.6 (from the entry: 16.8, 0.6, 0.4, 0.4); frames 30 ms, main thread 46 ms; marks 
  worst frame self: Compose:recompose 4.7, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.6, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.6, AndroidOwner:draw 1.5
M typef@x@r5: worst 22.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 30 (6 with >= 3 ms); entry frame 22.1 + next 2.6 (from the entry: 22.1, 2.6, 5.9, 5.9); frames 73 ms, main thread 102 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.1, AndroidOwner:measureAndLayout 3.8, TextStringSimpleNode::measure 2.6, Compose:applyChanges 2.5, TextLayout:initLayout 1.9, AndroidOwner:draw 1.6
  after fast type (x):  results
M clearf@x@r5: worst 31.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (3 with >= 3 ms); entry frame 31.9 + next 4.9 (from the entry: 31.9, 4.9, 0.4, 0.4); frames 46 ms, main thread 62 ms; marks 
  worst frame self: TextStringSimpleNode::measure 8.5, AndroidOwner:measureAndLayout 8.1, TextLayout:initLayout 4.7, Compose:applyChanges 4.5, Compose:recompose 3.8, AndroidOwner:draw 1.5
## T6. Round 6: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r6-1: worst 44.6 ms CPU (rows composed in it 0); frames >16 4, >25 3, >30 3 of 34 (8 with >= 3 ms); entry frame 13.4 + next 3.1 (from the entry: 13.4, 3.1, 0.5, 4.0); frames 173 ms, main thread 219 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 16.5, Compose:recompose 6.4, Compose:onPositionedCallbacks 5.1, TextLayout:initLayout 4.3, Recomposer:recompose 3.4, AndroidOwner:draw 2.8
  after type 'приказ' (x): 250 results
M clear@x@r6-1: worst 32.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 32.1 + next 1.6 (from the entry: 32.1, 1.6, 3.6, 4.2); frames 48 ms, main thread 65 ms; marks 
  worst frame self: Compose:recompose 11.2, TextStringSimpleNode::measure 5.5, TextLayout:initLayout 4.8, AndroidOwner:draw 4.7, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.1
M type@x@r6-2: worst 30.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 29 (6 with >= 3 ms); entry frame 30.4 + next 0.5 (from the entry: 30.4, 0.5, 1.8, 0.5); frames 93 ms, main thread 143 ms; marks  [no input slice: from the trace start]
  worst frame self: TextLayout:initLayout 6.6, AndroidOwner:measureAndLayout 5.9, Compose:recompose 4.7, AndroidOwner:draw 4.6, Record View#draw() 3.2, TextStringSimpleNode::measure 2.4
  after type 'любов' (x): 196 results
M clear@x@r6-2: worst 14.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 14.9 + next 0.7 (from the entry: 14.9, 0.7, 0.4, 0.4); frames 29 ms, main thread 44 ms; marks 
  worst frame self: Compose:recompose 3.3, AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 2.1, Compose:applyChanges 2.1, AndroidOwner:draw 1.6, TextLayout:initLayout 1.3
M type@x@r6-3: worst 39.4 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 1 of 31 (6 with >= 3 ms); entry frame 26.2 + next 0.4 (from the entry: 26.2, 0.4, 1.3, 1.7); frames 109 ms, main thread 146 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 9.6, Compose:recompose 8.5, AndroidOwner:measureAndLayout 7.4, TextLayout:initLayout 7.0, TextStringSimpleNode::measure 3.3, AndroidOwner:draw 2.1
  after type 'мария' (x): 44 results
M clear@x@r6-3: worst 15.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 15.1 + next 0.7 (from the entry: 15.1, 0.7, 0.5, 0.4); frames 27 ms, main thread 40 ms; marks 
  worst frame self: Compose:recompose 3.6, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.2, TextLayout:initLayout 1.7, AndroidOwner:draw 1.4
M typef@x@r6: worst 17.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 31 (8 with >= 3 ms); entry frame 17.0 + next 5.9 (from the entry: 17.0, 5.9, 3.4, 2.6); frames 67 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.9, AndroidOwner:draw 1.7
  after fast type (x):  results
M clearf@x@r6: worst 28.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 18 (2 with >= 3 ms); entry frame 28.8 + next 3.6 (from the entry: 28.8, 3.6, 0.5, 1.3); frames 43 ms, main thread 62 ms; marks 
  worst frame self: TextLayout:initLayout 9.8, Compose:recompose 5.7, Compose:applyChanges 4.6, AndroidOwner:measureAndLayout 3.0, AndroidOwner:draw 2.6, TextStringSimpleNode::measure 2.3
M type@m@r6-1: worst 31.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 36 (10 with >= 3 ms); entry frame 31.4 + next 0.5 (from the entry: 31.4, 0.5, 0.6, 6.9); frames 124 ms, main thread 164 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 10.9, Compose:recompose 6.6, AndroidOwner:measureAndLayout 5.3, Compose:applyChanges 4.1, TextLayout:initLayout 1.8, AndroidOwner:draw 1.4
  after type 'приказ' (m): 250 results
M clear@m@r6-1: worst 24.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 24.3 + next 0.6 (from the entry: 24.3, 0.6, 0.5, 0.4); frames 34 ms, main thread 57 ms; marks 
  worst frame self: Compose:recompose 9.5, TextStringSimpleNode::measure 5.3, AndroidOwner:measureAndLayout 3.5, Compose:applyChanges 2.3, TextLayout:initLayout 1.6, AndroidOwner:draw 1.4
M type@m@r6-2: worst 23.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 32 (10 with >= 3 ms); entry frame 23.8 + next 0.6 (from the entry: 23.8, 0.6, 6.9, 0.8); frames 109 ms, main thread 149 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7, TextStringSimpleNode::measure 5.5, Compose:applyChanges 4.6, AndroidOwner:measureAndLayout 4.0, AndroidOwner:draw 1.6, TextLayout:initLayout 1.4
  after type 'любов' (m): 196 results
M clear@m@r6-2: worst 21.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (4 with >= 3 ms); entry frame 21.8 + next 1.6 (from the entry: 21.8, 1.6, 1.1, 4.2); frames 44 ms, main thread 64 ms; marks 
  worst frame self: Compose:recompose 5.8, Compose:applyChanges 4.0, TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 3.2, TextLayout:initLayout 2.5, AndroidOwner:draw 1.4
M type@m@r6-3: worst 21.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 31 (8 with >= 3 ms); entry frame 14.1 + next 3.1 (from the entry: 14.1, 3.1, 0.6, 4.1); frames 105 ms, main thread 143 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.3, AndroidOwner:draw 3.9, AndroidOwner:measureAndLayout 3.8, Compose:recompose 3.6, Recomposer:recompose 3.5, TextStringSimpleNode::measure 1.3
  after type 'мария' (m): 44 results
M clear@m@r6-3: worst 14.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (4 with >= 3 ms); entry frame 14.6 + next 4.5 (from the entry: 14.6, 4.5, 1.3, 4.4); frames 37 ms, main thread 53 ms; marks 
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.3, TextStringSimpleNode::measure 2.2, TextLayout:initLayout 1.4, AndroidOwner:draw 1.3
M typef@m@r6: worst 30.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 32 (8 with >= 3 ms); entry frame 30.8 + next 7.1 (from the entry: 30.8, 7.1, 0.6, 0.5); frames 81 ms, main thread 116 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.3, Compose:recompose 5.9, AndroidOwner:draw 5.4, TextLayout:initLayout 4.5, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 2.5
  after fast type (m):  results
M clearf@m@r6: worst 22.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 22.5 + next 0.6 (from the entry: 22.5, 0.6, 0.4, 0.4); frames 34 ms, main thread 50 ms; marks 
  worst frame self: Compose:applyChanges 7.2, Compose:recompose 5.0, AndroidOwner:measureAndLayout 3.4, TextStringSimpleNode::measure 2.8, TextLayout:initLayout 1.8, AndroidOwner:draw 1.5
M type@base@r6-1: worst 32.7 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 27 (9 with >= 3 ms); entry frame 14.3 + next 0.3 (from the entry: 14.3, 0.3, 0.6, 6.4); frames 134 ms, main thread 173 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.7, AndroidOwner:draw 6.6, AndroidOwner:measureAndLayout 6.1, TextStringSimpleNode::measure 6.0, Compose:applyChanges 1.7, TextLayout:initLayout 1.6
  after type 'приказ' (base): 250 results
M clear@base@r6-1: worst 33.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (2 with >= 3 ms); entry frame 33.7 + next 0.5 (from the entry: 33.7, 0.5, 0.5, 1.2); frames 45 ms, main thread 62 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.5, TextLayout:initLayout 8.2, TextStringSimpleNode::measure 5.6, Compose:recompose 4.1, Compose:applyChanges 4.0, AndroidOwner:draw 1.3
M type@base@r6-2: worst 24.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 26 (7 with >= 3 ms); entry frame 24.1 + next 1.2 (from the entry: 24.1, 1.2, 0.5, 7.1); frames 75 ms, main thread 105 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.7, AndroidOwner:measureAndLayout 6.6, Compose:recompose 3.5, Compose:applyChanges 2.2, TextLayout:initLayout 1.6, AndroidOwner:draw 1.5
  after type 'любов' (base): 196 results
M clear@base@r6-2: worst 13.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 13.8 + next 1.8 (from the entry: 13.8, 1.8, 1.0, 1.7); frames 31 ms, main thread 47 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.2, Compose:recompose 2.8, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.9, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M type@base@r6-3: worst 29.4 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 26 (9 with >= 3 ms); entry frame 23.2 + next 0.3 (from the entry: 23.2, 0.3, 0.8, 3.1); frames 106 ms, main thread 138 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.3, Compose:applyChanges 5.3, TextStringSimpleNode::measure 5.1, Record View#draw() 3.3, AndroidOwner:measureAndLayout 2.7, AndroidOwner:draw 1.2
  after type 'мария' (base): 44 results
M clear@base@r6-3: worst 15.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 15 (3 with >= 3 ms); entry frame 15.2 + next 1.2 (from the entry: 15.2, 1.2, 1.3, 1.5); frames 34 ms, main thread 47 ms; marks 
  worst frame self: Compose:recompose 3.1, AndroidOwner:measureAndLayout 3.0, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.7, TextLayout:initLayout 1.5
M typef@base@r6: worst 18.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 28 (8 with >= 3 ms); entry frame 18.9 + next 9.9 (from the entry: 18.9, 9.9, 3.6, 7.2); frames 72 ms, main thread 101 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.6, Compose:recompose 4.3, Compose:applyChanges 3.1, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.8, AndroidOwner:draw 1.6
  after fast type (base):  results
M clearf@base@r6: worst 17.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 17.4 + next 0.3 (from the entry: 17.4, 0.3, 0.4, 0.5); frames 31 ms, main thread 48 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.2, Compose:recompose 3.6, TextStringSimpleNode::measure 3.1, AndroidOwner:draw 2.0, Compose:applyChanges 1.6, TextLayout:initLayout 1.6
## T7. Round 7: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r7-1: worst 35.4 ms CPU (rows composed in it 0); frames >16 3, >25 3, >30 1 of 26 (9 with >= 3 ms); entry frame 28.6 + next 0.7 (from the entry: 28.6, 0.7, 10.2, 0.8); frames 152 ms, main thread 184 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 14.8, Compose:recompose 5.6, AndroidOwner:draw 5.0, TextStringSimpleNode::measure 4.1, Compose:applyChanges 2.5, TextLayout:initLayout 2.1
  after type 'приказ' (base): 250 results
M clear@base@r7-1: worst 19.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (2 with >= 3 ms); entry frame 19.1 + next 0.5 (from the entry: 19.1, 0.5, 0.6, 0.5); frames 29 ms, main thread 45 ms; marks 
  worst frame self: Compose:recompose 4.3, AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 3.1, TextStringSimpleNode::measure 3.0, AndroidOwner:draw 2.1, TextLayout:initLayout 2.0
M type@base@r7-2: worst 31.2 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 24 (8 with >= 3 ms); entry frame 31.2 + next 0.4 (from the entry: 31.2, 0.4, 6.6, 3.4); frames 91 ms, main thread 125 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.4, Compose:recompose 7.7, TextStringSimpleNode::measure 5.7, AndroidOwner:measureAndLayout 5.0, AndroidOwner:draw 1.8, TextLayout:initLayout 1.8
  after type 'любов' (base): 196 results
M clear@base@r7-2: worst 17.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 14 (3 with >= 3 ms); entry frame 17.8 + next 3.7 (from the entry: 17.8, 3.7, 0.4, 0.5); frames 37 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.7, Compose:recompose 3.4, TextStringSimpleNode::measure 2.5, Compose:applyChanges 2.3, AndroidOwner:draw 2.2, TextLayout:initLayout 1.3
M type@base@r7-3: worst 31.6 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 25 (8 with >= 3 ms); entry frame 20.8 + next 0.3 (from the entry: 20.8, 0.3, 0.6, 6.0); frames 100 ms, main thread 128 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.5, AndroidOwner:measureAndLayout 5.9, Compose:applyChanges 5.5, Recomposer:recompose 3.3, traversal 3.1, TextStringSimpleNode::measure 2.0
  after type 'мария' (base): 44 results
M clear@base@r7-3: worst 22.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 22.6 + next 2.8 (from the entry: 22.6, 2.8, 0.9, 1.8); frames 42 ms, main thread 57 ms; marks 
  worst frame self: Compose:recompose 5.8, TextStringSimpleNode::measure 4.8, Compose:applyChanges 4.1, AndroidOwner:measureAndLayout 3.5, AndroidOwner:draw 1.6, TextLayout:initLayout 1.5
M typef@base@r7: worst 20.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 27 (6 with >= 3 ms); entry frame 8.7 + next 0.5 (from the entry: 8.7, 0.5, 3.1, 3.0); frames 80 ms, main thread 116 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.7, AndroidOwner:measureAndLayout 4.2, TextStringSimpleNode::measure 3.1, Compose:applyChanges 2.6, TextLayout:initLayout 1.9, AndroidOwner:draw 1.9
  after fast type (base):  results
M clearf@base@r7: worst 17.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 17.6 + next 0.4 (from the entry: 17.6, 0.4, 0.5, 0.5); frames 28 ms, main thread 50 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.1, AndroidOwner:draw 3.8, Compose:recompose 3.3, TextStringSimpleNode::measure 2.4, TextLayout:initLayout 1.6, Compose:applyChanges 1.6
M type@m@r7-1: worst 28.5 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 34 (12 with >= 3 ms); entry frame 20.1 + next 0.4 (from the entry: 20.1, 0.4, 3.7, 0.8); frames 143 ms, main thread 185 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.7, AndroidOwner:draw 5.6, Recomposer:recompose 3.5, Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.8
  after type 'приказ' (m): 250 results
M clear@m@r7-1: worst 18.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 18.1 + next 0.7 (from the entry: 18.1, 0.7, 0.6, 0.5); frames 29 ms, main thread 43 ms; marks 
  worst frame self: Compose:applyChanges 5.2, Compose:recompose 3.9, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.1, TextLayout:initLayout 1.8, AndroidOwner:draw 1.2
M type@m@r7-2: worst 19.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 30 (9 with >= 3 ms); entry frame 16.7 + next 0.5 (from the entry: 16.7, 0.5, 0.5, 3.7); frames 88 ms, main thread 128 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.3, AndroidOwner:measureAndLayout 3.9, TextStringSimpleNode::measure 3.3, Compose:applyChanges 2.5, AndroidOwner:draw 2.0, TextLayout:initLayout 1.9
  after type 'любов' (m): 196 results
M clear@m@r7-2: worst 33.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (2 with >= 3 ms); entry frame 33.3 + next 1.5 (from the entry: 33.3, 1.5, 1.1, 1.0); frames 51 ms, main thread 66 ms; marks 
  worst frame self: Compose:recompose 9.7, AndroidOwner:measureAndLayout 8.4, Compose:applyChanges 5.7, AndroidOwner:draw 3.5, TextLayout:initLayout 2.5, TextStringSimpleNode::measure 2.1
M type@m@r7-3: worst 36.8 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 2 of 29 (7 with >= 3 ms); entry frame 11.9 + next 0.5 (from the entry: 11.9, 0.5, 0.0, 36.8); frames 130 ms, main thread 163 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.9, AndroidOwner:measureAndLayout 8.3, Compose:applyChanges 5.3, AndroidOwner:draw 4.8, TextLayout:initLayout 4.7, Compose:recompose 3.7
  after type 'мария' (m): 44 results
M clear@m@r7-3: worst 19.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 19.5 + next 0.6 (from the entry: 19.5, 0.6, 0.5, 0.4); frames 38 ms, main thread 55 ms; marks 
  worst frame self: AndroidOwner:draw 3.7, AndroidOwner:measureAndLayout 3.4, Compose:recompose 3.2, TextStringSimpleNode::measure 2.8, Compose:applyChanges 2.0, TextLayout:initLayout 1.9
M typef@m@r7: worst 7.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 36 (11 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 68 ms, main thread 107 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 2.6, Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.7
  after fast type (m):  results
M clearf@m@r7: worst 22.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 22.6 + next 0.4 (from the entry: 22.6, 0.4, 0.5, 0.5); frames 36 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.7, TextStringSimpleNode::measure 6.3, Compose:recompose 3.3, AndroidOwner:draw 1.6, TextLayout:initLayout 1.5, Compose:applyChanges 1.4
M type@x@r7-1: worst 30.1 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 1 of 34 (8 with >= 3 ms); entry frame 27.9 + next 0.5 (from the entry: 27.9, 0.5, 0.4, 5.6); frames 143 ms, main thread 187 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.2, TextStringSimpleNode::measure 7.0, Compose:recompose 6.0, Compose:applyChanges 5.3, TextLayout:initLayout 1.2, AndroidOwner:draw 1.1
  after type 'приказ' (x): 250 results
M clear@x@r7-1: worst 34.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (2 with >= 3 ms); entry frame 34.6 + next 0.5 (from the entry: 34.6, 0.5, 0.5, 2.1); frames 46 ms, main thread 59 ms; marks 
  worst frame self: TextLayout:initLayout 20.0, Compose:recompose 3.8, AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.8, Compose:applyChanges 2.5, AndroidOwner:draw 1.6
M type@x@r7-2: worst 36.3 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 1 of 32 (8 with >= 3 ms); entry frame 9.0 + next 0.4 (from the entry: 9.0, 0.4, 0.0, 25.2); frames 99 ms, main thread 131 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.0, AndroidOwner:measureAndLayout 7.6, TextLayout:initLayout 5.4, TextStringSimpleNode::measure 4.4, AndroidOwner:draw 4.3, Compose:applyChanges 3.2
  after type 'любов' (x): 196 results
M clear@x@r7-2: worst 25.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (3 with >= 3 ms); entry frame 25.2 + next 0.6 (from the entry: 25.2, 0.6, 0.6, 0.5); frames 38 ms, main thread 59 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.1, AndroidOwner:draw 5.9, Compose:recompose 4.9, Compose:applyChanges 3.0, TextStringSimpleNode::measure 2.3, TextLayout:initLayout 1.6
M type@x@r7-3: worst 17.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 30 (8 with >= 3 ms); entry frame 16.1 + next 4.2 (from the entry: 16.1, 4.2, 2.2, 0.4); frames 89 ms, main thread 134 ms; marks  [no input slice: from the trace start]
  worst frame self: TextLayout:initLayout 3.8, AndroidOwner:measureAndLayout 3.4, animation 3.2, Compose:recompose 3.1, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.1
  after type 'мария' (x): 44 results
M clear@x@r7-3: worst 32.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (3 with >= 3 ms); entry frame 32.5 + next 1.1 (from the entry: 32.5, 1.1, 0.4, 0.4); frames 47 ms, main thread 61 ms; marks 
  worst frame self: Compose:recompose 12.2, AndroidOwner:measureAndLayout 8.1, TextStringSimpleNode::measure 5.3, Compose:applyChanges 2.3, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4
M typef@x@r7: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 29 (5 with >= 3 ms); entry frame 14.1 + next 2.0 (from the entry: 14.1, 2.0, 5.7, 0.4); frames 50 ms, main thread 74 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.8, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.8, AndroidOwner:draw 1.4, TextLayout:initLayout 1.3
  after fast type (x):  results
M clearf@x@r7: worst 23.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 23.9 + next 0.4 (from the entry: 23.9, 0.4, 0.5, 2.8); frames 36 ms, main thread 51 ms; marks 
  worst frame self: Compose:recompose 6.4, TextLayout:initLayout 4.8, AndroidOwner:draw 3.2, AndroidOwner:measureAndLayout 3.1, TextStringSimpleNode::measure 2.2, Recomposer:recompose 2.2
## T8. Round 8: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r8-1: worst 35.2 ms CPU (rows composed in it 0); frames >16 4, >25 1, >30 1 of 33 (7 with >= 3 ms); entry frame 24.7 + next 0.4 (from the entry: 24.7, 0.4, 0.4, 0.4); frames 132 ms, main thread 171 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.7, Compose:applyChanges 7.2, AndroidOwner:draw 4.9, Compose:recompose 3.8, Recomposer:recompose 3.4, TextStringSimpleNode::measure 3.1
  after type 'приказ' (x): 250 results
M clear@x@r8-1: worst 13.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 13.1 + next 0.6 (from the entry: 13.1, 0.6, 0.4, 0.5); frames 23 ms, main thread 40 ms; marks 
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 2.5, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.9, TextLayout:initLayout 1.3, AndroidOwner:draw 1.3
M type@x@r8-2: worst 28.7 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 32 (9 with >= 3 ms); entry frame 28.7 + next 4.0 (from the entry: 28.7, 4.0, 3.6, 0.5); frames 85 ms, main thread 123 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 6.7, Compose:applyChanges 5.5, TextStringSimpleNode::measure 3.8, Compose:recompose 3.8, Compose:onForgotten 3.2, AndroidOwner:measureAndLayout 3.1
  after type 'любов' (x): 196 results
M clear@x@r8-2: worst 15.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 15.0 + next 0.5 (from the entry: 15.0, 0.5, 0.5, 0.4); frames 28 ms, main thread 42 ms; marks 
  worst frame self: Compose:recompose 3.9, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.1, Compose:applyChanges 2.0, TextLayout:initLayout 1.7, AndroidOwner:draw 1.6
M type@x@r8-3: worst 29.0 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 30 (8 with >= 3 ms); entry frame 16.9 + next 0.8 (from the entry: 16.9, 0.8, 3.8, 0.5); frames 118 ms, main thread 156 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.0, TextStringSimpleNode::measure 7.7, Compose:recompose 6.4, Compose:applyChanges 1.9, AndroidOwner:draw 1.5, TextLayout:initLayout 1.2
  after type 'мария' (x): 44 results
M clear@x@r8-3: worst 42.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 42.7 + next 0.6 (from the entry: 42.7, 0.6, 0.4, 0.5); frames 58 ms, main thread 72 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 14.6, Compose:applyChanges 11.5, Compose:recompose 6.9, AndroidOwner:draw 4.0, TextStringSimpleNode::measure 2.7, TextLayout:initLayout 1.7
M typef@x@r8: worst 35.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 31 (9 with >= 3 ms); entry frame 35.8 + next 10.8 (from the entry: 35.8, 10.8, 5.8, 3.7); frames 99 ms, main thread 125 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.4, Compose:applyChanges 8.9, AndroidOwner:measureAndLayout 7.0, TextStringSimpleNode::measure 3.1, Record View#draw() 2.3, TextLayout:initLayout 2.1
  after fast type (x):  results
M clearf@x@r8: worst 25.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (2 with >= 3 ms); entry frame 25.3 + next 0.5 (from the entry: 25.3, 0.5, 0.7, 0.4); frames 35 ms, main thread 50 ms; marks 
  worst frame self: TextStringSimpleNode::measure 6.8, Compose:applyChanges 4.5, Compose:recompose 3.5, Compose:onRemembered 3.2, AndroidOwner:measureAndLayout 2.9, TextLayout:initLayout 2.6
M type@m@r8-1: worst 42.1 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 2 of 34 (10 with >= 3 ms); entry frame 14.0 + next 0.5 (from the entry: 14.0, 0.5, 0.6, 3.6); frames 154 ms, main thread 211 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.9, TextStringSimpleNode::measure 9.3, TextLayout:initLayout 8.1, Compose:recompose 5.3, AndroidOwner:draw 4.9, Compose:applyChanges 2.5
  after type 'приказ' (m): 250 results
M clear@m@r8-1: worst 25.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 16 (2 with >= 3 ms); entry frame 25.5 + next 0.5 (from the entry: 25.5, 0.5, 0.4, 0.4); frames 36 ms, main thread 52 ms; marks 
  worst frame self: TextStringSimpleNode::measure 9.1, Compose:recompose 7.1, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.2, TextLayout:initLayout 1.6, AndroidOwner:draw 1.4
M type@m@r8-2: worst 27.3 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 29 (7 with >= 3 ms); entry frame 27.3 + next 0.6 (from the entry: 27.3, 0.6, 10.1, 0.6); frames 89 ms, main thread 127 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.6, AndroidOwner:draw 4.5, AndroidOwner:measureAndLayout 3.9, Compose:applyChanges 3.5, TextStringSimpleNode::measure 3.2, TextLayout:initLayout 1.8
  after type 'любов' (m): 196 results
M clear@m@r8-2: worst 31.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (3 with >= 3 ms); entry frame 31.2 + next 1.3 (from the entry: 31.2, 1.3, 1.0, 1.0); frames 53 ms, main thread 70 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 10.2, Compose:recompose 6.7, Compose:applyChanges 6.4, TextStringSimpleNode::measure 3.1, TextLayout:initLayout 1.9, AndroidOwner:draw 1.5
M type@m@r8-3: worst 20.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 30 (10 with >= 3 ms); entry frame 20.3 + next 1.2 (from the entry: 20.3, 1.2, 3.7, 6.9); frames 111 ms, main thread 147 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9, Choreographer#scheduleVsyncLocked 3.2, AndroidOwner:measureAndLayout 3.2, TextStringSimpleNode::measure 2.7, Compose:applyChanges 2.7, TextLayout:initLayout 1.6
  after type 'мария' (m): 44 results
M clear@m@r8-3: worst 16.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 16 (3 with >= 3 ms); entry frame 16.0 + next 4.5 (from the entry: 16.0, 4.5, 1.6, 1.8); frames 35 ms, main thread 49 ms; marks 
  worst frame self: Compose:recompose 3.6, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.4, AndroidOwner:draw 1.6, TextLayout:initLayout 1.5
M typef@m@r8: worst 6.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 35 (9 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 60 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: Recomposer:recompose 3.5, Compose:recompose 1.7, AndroidOwner:measureAndLayout 0.7
  after fast type (m):  results
M clearf@m@r8: worst 12.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 12.6 + next 0.5 (from the entry: 12.6, 0.5, 0.5, 0.5); frames 22 ms, main thread 38 ms; marks 
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.0, TextLayout:initLayout 1.5, AndroidOwner:draw 1.4, Compose:applyChanges 1.3
M type@base@r8-1: worst 26.6 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 29 (10 with >= 3 ms); entry frame 25.7 + next 0.4 (from the entry: 25.7, 0.4, 0.5, 7.1); frames 118 ms, main thread 156 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 8.2, AndroidOwner:measureAndLayout 6.4, Compose:recompose 5.6, TextStringSimpleNode::measure 2.4, TextLayout:initLayout 1.3, AndroidOwner:draw 1.2
  after type 'приказ' (base): 250 results
M clear@base@r8-1: worst 18.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (1 with >= 3 ms); entry frame 18.3 + next 0.4 (from the entry: 18.3, 0.4, 0.6, 0.4); frames 28 ms, main thread 41 ms; marks 
  worst frame self: TextStringSimpleNode::measure 5.1, Compose:recompose 4.8, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 2.1, TextLayout:initLayout 1.6, AndroidOwner:draw 1.1
M type@base@r8-2: worst 24.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 27 (9 with >= 3 ms); entry frame 23.8 + next 0.3 (from the entry: 23.8, 0.3, 7.4, 0.6); frames 86 ms, main thread 122 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.0, AndroidOwner:measureAndLayout 4.9, TextLayout:initLayout 4.9, TextStringSimpleNode::measure 3.6, Compose:applyChanges 2.8, AndroidOwner:draw 1.8
  after type 'любов' (base): 196 results
M clear@base@r8-2: worst 38.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (2 with >= 3 ms); entry frame 38.3 + next 1.4 (from the entry: 38.3, 1.4, 1.1, 1.6); frames 54 ms, main thread 69 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 12.4, Compose:recompose 11.1, TextLayout:initLayout 5.2, Compose:applyChanges 2.7, TextStringSimpleNode::measure 2.6, AndroidOwner:draw 1.7
M type@base@r8-3: worst 26.6 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 27 (7 with >= 3 ms); entry frame 24.3 + next 0.4 (from the entry: 24.3, 0.4, 0.6, 2.4); frames 110 ms, main thread 144 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 11.4, AndroidOwner:measureAndLayout 7.9, AndroidOwner:draw 2.9, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.2, TextLayout:initLayout 0.7
  after type 'мария' (base): 44 results
M clear@base@r8-3: worst 22.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (3 with >= 3 ms); entry frame 22.7 + next 1.2 (from the entry: 22.7, 1.2, 1.1, 1.7); frames 39 ms, main thread 51 ms; marks 
  worst frame self: Compose:applyChanges 5.7, TextLayout:initLayout 4.5, AndroidOwner:measureAndLayout 3.6, Compose:recompose 3.4, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.7
M typef@base@r8: worst 33.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 27 (8 with >= 3 ms); entry frame 33.5 + next 6.0 (from the entry: 33.5, 6.0, 15.1, 13.7); frames 104 ms, main thread 136 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 9.5, TextStringSimpleNode::measure 8.9, AndroidOwner:draw 4.8, Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.6, TextLayout:initLayout 1.7
  after fast type (base):  results
M clearf@base@r8: worst 23.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 23.6 + next 0.4 (from the entry: 23.6, 0.4, 0.5, 0.5); frames 37 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.4, Compose:recompose 5.2, AndroidOwner:draw 4.1, TextStringSimpleNode::measure 2.5, Compose:applyChanges 1.9, TextLayout:initLayout 1.9
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 24 | 31.1 / 31.9 / 49.6 | 21.6 | 0.4 | 27 | 14 | 111 (89–120) | 147 (125–166) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 24 | 30.8 / 32.8 / 49.2 | 19.6 | 0.5 | 33 | 22 | 118 (93–143) | 155 (132–188) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | m | 24 | 33.2 / 33.3 / 53.1 | 19.3 | 0.5 | 22 | 17 | 121 (104–137) | 163 (147–184) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | base | 24 | 18.8 / 22.1 / 38.3 | 18.1 | 1.3 | 7 | 7 | 38 (31–43) | 52 (46–59) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 24 | 17.0 / 22.5 / 42.7 | 17.0 | 0.6 | 10 | 8 | 31 (28–45) | 46 (42–59) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | m | 24 | 23.1 / 24.4 / 36.0 | 23.1 | 1.4 | 11 | 9 | 39 (35–51) | 57 (50–69) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | base | 8 | 27.8 / 27.8 / 44.3 | 22.5 | 4.0 | 5 | 3 | 78 (70–98) | 118 (104–132) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 8 | 16.6 / 18.5 / 35.8 | 16.6 | 2.6 | 2 | 2 | 62 (43–84) | 94 (71–119) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | m | 8 | 19.8 / 20.4 / 43.6 | 15.0 | 3.0 | 3 | 2 | 82 (62–98) | 118 (102–131) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | base | 8 | 22.6 / 22.4 / 30.3 | 17.5 | 0.4 | 3 | 1 | 38 (31–42) | 54 (50–61) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 8 | 24.6 / 25.7 / 31.9 | 24.6 | 2.0 | 4 | 2 | 37 (35–45) | 53 (51–62) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | m | 8 | 22.6 / 21.0 / 28.4 | 22.6 | 0.5 | 3 | 0 | 35 (29–38) | 53 (44–61) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 104
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4523', '7826', '9621', '10226', '12669', '13120', '15438', '15922', '18413', '18871']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 42
   skipped-frames events=42 max=130 total=2734
== Davey: 66
   davey events=66 max=3403ms median=1287ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'FATAL': 1} → crashes.txt
```

## za36x

```
part za36x; APK: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 4269 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~nLvl2pBoYkkJ33xDw7XPsw==/org.chyavorec.app-W0kv8Vnq0cjPohgDyRVW3A==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~knCpt9y2sbjKcqGnPT8Djw==/org.chyavorec.app.b-kCfyWGPPFgKv07hN8ZS8pQ==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3302 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~knCpt9y2sbjKcqGnPT8Djw==/org.chyavorec.app.b-kCfyWGPPFgKv07hN8ZS8pQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~CGvpkPhb6M_RLW3dbMZPDg==/org.chyavorec.app.c-8eQsra_D7-N__nWn-ibfhA==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 3196 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~CGvpkPhb6M_RLW3dbMZPDg==/org.chyavorec.app.c-8eQsra_D7-N__nWn-ibfhA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~bwFZHY1fzfEsUg09zWeQXg==/org.pc.helper-Zzd7J18qvgzk5sShWMgYaQ==/base.apk| x86_64: [status=run-from-apk] [reason=unknown] [primary-abi]|
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 22.8 ms CPU (rows composed in it 0); frames >16 6, >25 0, >30 0 of 42 (10 with >= 3 ms); entry frame 10.4 + next 2.3 (from the entry: 10.4, 2.3, 1.4, 1.3); frames 181 ms, main thread 132 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.1, Compose:recompose 4.9, TextStringSimpleNode::measure 4.2, Constructing StaticLayout 2.5, Compose:applyChanges 2.1, AndroidOwner:draw 2.1
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 26.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 21 (2 with >= 3 ms); entry frame 26.9 + next 0.7 (from the entry: 26.9, 0.7, 0.6, 0.7); frames 41 ms, main thread 50 ms; marks 
  worst frame self: TextStringSimpleNode::measure 7.7, Compose:recompose 6.9, AndroidOwner:measureAndLayout 5.6, Compose:applyChanges 2.1, AndroidOwner:draw 1.6, Constructing StaticLayout 1.6
M type@base@r1-2: worst 53.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 40 (9 with >= 3 ms); entry frame 53.1 + next 1.3 (from the entry: 53.1, 1.3, 1.3, 1.6); frames 127 ms, main thread 130 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 12.4, Constructing StaticLayout 12.3, Compose:recompose 9.9, Compose:applyChanges 8.7, AndroidOwner:measureAndLayout 5.6, AndroidOwner:draw 2.1
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 18.7 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 18.7 + next 2.0 (from the entry: 18.7, 2.0, 1.7, 1.6); frames 70 ms, main thread 60 ms; marks 
  worst frame self: Compose:recompose 6.1, AndroidOwner:measureAndLayout 4.5, Compose:applyChanges 4.1, AndroidOwner:draw 2.1
M type@base@r1-3: worst 26.6 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 37 (10 with >= 3 ms); entry frame 23.6 + next 0.3 (from the entry: 23.6, 0.3, 0.6, 0.5); frames 138 ms, main thread 106 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.0, Compose:recompose 4.2, TextLayout:initLayout 3.4, Compose:applyChanges 3.1, TextStringSimpleNode::measure 2.7, AndroidOwner:draw 2.7
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 23.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 23.8 + next 23.6 (from the entry: 23.8, 23.6, 0.8, 0.7); frames 69 ms, main thread 51 ms; marks 
  worst frame self: Compose:recompose 8.2, AndroidOwner:measureAndLayout 4.0, TextStringSimpleNode::measure 2.9, Compose:applyChanges 2.6, Constructing StaticLayout 1.9, AndroidOwner:draw 1.9
M typef@base@r1: worst 31.0 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 50 (12 with >= 3 ms); entry frame 31.0 + next 30.8 (from the entry: 31.0, 30.8, 6.0, 5.9); frames 138 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 12.5, animation 4.6, Compose:recompose 4.0, TextStringSimpleNode::measure 2.5, Compose:applyChanges 2.3, AndroidOwner:draw 1.8
  after fast type (base):  results
M clearf@base@r1: worst 31.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 26 (5 with >= 3 ms); entry frame 31.7 + next 0.6 (from the entry: 31.7, 0.6, 0.6, 0.4); frames 56 ms, main thread 62 ms; marks 
  worst frame self: TextStringSimpleNode::measure 9.2, AndroidOwner:measureAndLayout 7.2, Constructing StaticLayout 5.0, Compose:recompose 4.8, AndroidOwner:draw 2.8, Compose:applyChanges 1.6
M type@m@r1-1: worst 42.7 ms CPU (rows composed in it 0); frames >16 5, >25 4, >30 2 of 53 (16 with >= 3 ms); entry frame 22.6 + next 0.3 (from the entry: 22.6, 0.3, 0.5, 0.4); frames 292 ms, main thread 191 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 15.1, TextStringSimpleNode::measure 10.0, AndroidOwner:measureAndLayout 6.7, AndroidOwner:draw 4.8, Compose:applyChanges 2.2, Constructing StaticLayout 2.1
  after type 'приказ' (m): 250 results
M clear@m@r1-1: worst 17.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 17.2 + next 0.7 (from the entry: 17.2, 0.7, 0.6, 0.7); frames 31 ms, main thread 40 ms; marks 
  worst frame self: TextStringSimpleNode::measure 5.2, Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 2.4, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4
M type@m@r1-2: worst 29.0 ms CPU (rows composed in it 0); frames >16 3, >25 3, >30 0 of 41 (9 with >= 3 ms); entry frame 25.9 + next 0.6 (from the entry: 25.9, 0.6, 0.5, 0.8); frames 136 ms, main thread 114 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.7, Compose:applyChanges 6.9, AndroidOwner:measureAndLayout 4.6, TextStringSimpleNode::measure 4.0, AndroidOwner:draw 2.2, Constructing StaticLayout 1.7
  after type 'любов' (m): 196 results
M clear@m@r1-2: worst 16.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.4 + next 16.3 (from the entry: 16.4, 16.3, 0.9, 0.7); frames 56 ms, main thread 48 ms; marks 
  worst frame self: Compose:recompose 4.4, AndroidOwner:measureAndLayout 2.7, AndroidOwner:draw 2.1, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.9, Constructing StaticLayout 1.6
M type@m@r1-3: worst 33.2 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 49 (14 with >= 3 ms); entry frame 12.1 + next 0.7 (from the entry: 12.1, 0.7, 0.6, 0.5); frames 184 ms, main thread 128 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 9.1, Compose:recompose 5.7, TextStringSimpleNode::measure 4.9, AndroidOwner:draw 4.6, Compose:onForgotten 3.2, AndroidOwner:measureAndLayout 3.2
  after type 'мария' (m): 44 results
M clear@m@r1-3: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (5 with >= 3 ms); entry frame 9.6 + next 9.6 (from the entry: 9.6, 9.6, 1.5, 1.3); frames 43 ms, main thread 36 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.7, AndroidOwner:draw 1.5, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.4, Constructing StaticLayout 0.8
M typef@m@r1: worst 16.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 51 (9 with >= 3 ms); entry frame 16.1 + next 16.0 (from the entry: 16.1, 16.0, 5.8, 5.7); frames 111 ms, main thread 83 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.2, AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.3, AndroidOwner:draw 2.0, Compose:applyChanges 2.0, Constructing StaticLayout 1.8
  after fast type (m):  results
M clearf@m@r1: worst 24.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 24.4 + next 0.3 (from the entry: 24.4, 0.3, 0.3, 0.3); frames 35 ms, main thread 48 ms; marks 
  worst frame self: TextStringSimpleNode::measure 7.0, AndroidOwner:measureAndLayout 6.4, Compose:recompose 4.7, Constructing StaticLayout 3.2, AndroidOwner:draw 1.2, Compose:applyChanges 1.0
M type@x@r1-1: worst 25.3 ms CPU (rows composed in it 0); frames >16 4, >25 3, >30 0 of 53 (11 with >= 3 ms); entry frame 25.1 + next 0.9 (from the entry: 25.1, 0.9, 0.8, 0.5); frames 161 ms, main thread 140 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.6, AndroidOwner:measureAndLayout 6.5, TextStringSimpleNode::measure 3.7, Constructing StaticLayout 3.6, Compose:applyChanges 1.6, AndroidOwner:draw 1.5
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 24.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 24.0 + next 0.5 (from the entry: 24.0, 0.5, 0.3, 0.6); frames 32 ms, main thread 44 ms; marks 
  worst frame self: Compose:applyChanges 5.2, Compose:recompose 4.0, TextStringSimpleNode::measure 4.0, Recomposer:recompose 3.5, AndroidOwner:measureAndLayout 2.7, AndroidOwner:draw 1.6
M type@x@r1-2: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 51 (2 with >= 3 ms); entry frame 14.1 + next 0.3 (from the entry: 14.1, 0.3, 0.5, 0.4); frames 58 ms, main thread 79 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.2, Compose:recompose 3.2, TextStringSimpleNode::measure 3.0, Compose:applyChanges 1.8, AndroidOwner:draw 1.7, Constructing StaticLayout 1.6
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 24.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 24.6 + next 0.5 (from the entry: 24.6, 0.5, 0.4, 0.5); frames 38 ms, main thread 48 ms; marks 
  worst frame self: TextStringSimpleNode::measure 9.6, AndroidOwner:measureAndLayout 4.5, Compose:recompose 3.0, Compose:applyChanges 2.7, Constructing StaticLayout 2.0, AndroidOwner:draw 1.7
M type@x@r1-3: worst 27.6 ms CPU (rows composed in it 0); frames >16 7, >25 1, >30 0 of 45 (9 with >= 3 ms); entry frame 27.6 + next 0.4 (from the entry: 27.6, 0.4, 0.4, 0.5); frames 183 ms, main thread 140 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.6, Compose:recompose 8.5, AndroidOwner:measureAndLayout 3.9, Constructing StaticLayout 1.7, Compose:applyChanges 1.7, AndroidOwner:draw 1.6
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (4 with >= 3 ms); entry frame 14.1 + next 14.0 (from the entry: 14.1, 14.0, 0.5, 0.4); frames 41 ms, main thread 35 ms; marks 
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.8, AndroidOwner:draw 1.4, Constructing StaticLayout 1.3
M typef@x@r1: worst 5.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 51 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 54 ms, main thread 51 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.5, Compose:recompose 1.0
  after fast type (x):  results
M clearf@x@r1: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 14.0 + next 0.4 (from the entry: 14.0, 0.4, 0.4, 0.3); frames 23 ms, main thread 33 ms; marks 
  worst frame self: TextStringSimpleNode::measure 3.7, Constructing StaticLayout 2.5, Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.2, AndroidOwner:draw 1.3, Compose:applyChanges 1.0
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r2-1: worst 31.2 ms CPU (rows composed in it 0); frames >16 5, >25 2, >30 2 of 55 (13 with >= 3 ms); entry frame 16.1 + next 0.6 (from the entry: 16.1, 0.6, 0.5, 2.8); frames 224 ms, main thread 150 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.2, TextStringSimpleNode::measure 5.5, Compose:applyChanges 5.2, AndroidOwner:draw 3.8, AndroidOwner:measureAndLayout 3.6, Constructing StaticLayout 2.0
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 20.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 20.5 + next 0.8 (from the entry: 20.5, 0.8, 0.6, 0.5); frames 30 ms, main thread 39 ms; marks 
  worst frame self: Compose:recompose 5.2, AndroidOwner:draw 4.8, AndroidOwner:measureAndLayout 3.9, TextStringSimpleNode::measure 2.2, Compose:applyChanges 1.7, Constructing StaticLayout 1.4
M type@x@r2-2: worst 17.3 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 42 (5 with >= 3 ms); entry frame 16.5 + next 0.3 (from the entry: 16.5, 0.3, 0.5, 0.4); frames 80 ms, main thread 77 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.4, TextStringSimpleNode::measure 3.3, AndroidOwner:measureAndLayout 3.2, Compose:applyChanges 2.1, AndroidOwner:draw 1.9, Constructing StaticLayout 1.7
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 25.6 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 21 (3 with >= 3 ms); entry frame 25.6 + next 25.5 (from the entry: 25.6, 25.5, 0.6, 0.5); frames 62 ms, main thread 44 ms; marks 
  worst frame self: TextStringSimpleNode::measure 5.1, AndroidOwner:measureAndLayout 4.9, AndroidOwner:draw 4.1, Record View#draw() 3.3, Compose:recompose 2.8, Constructing StaticLayout 2.5
M type@x@r2-3: worst 32.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 50 (5 with >= 3 ms); entry frame 18.0 + next 0.6 (from the entry: 18.0, 0.6, 0.5, 0.4); frames 91 ms, main thread 97 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 7.6, Compose:recompose 6.6, AndroidOwner:measureAndLayout 5.3, Record View#draw() 5.2, Constructing StaticLayout 2.7, Compose:applyChanges 1.9
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 13.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 13.5 + next 13.3 (from the entry: 13.5, 13.3, 0.5, 0.4); frames 40 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.8, Constructing StaticLayout 1.6, AndroidOwner:draw 1.4
M typef@x@r2: worst 24.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 54 (8 with >= 3 ms); entry frame 24.8 + next 24.7 (from the entry: 24.8, 24.7, 1.6, 1.6); frames 115 ms, main thread 84 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.3, TextStringSimpleNode::measure 5.0, Compose:recompose 3.7, AndroidOwner:draw 2.9, Compose:applyChanges 1.9, Constructing StaticLayout 1.5
  after fast type (x):  results
M clearf@x@r2: worst 24.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 24.8 + next 0.8 (from the entry: 24.8, 0.8, 0.8, 0.3); frames 37 ms, main thread 44 ms; marks 
  worst frame self: Constructing StaticLayout 7.9, AndroidOwner:measureAndLayout 5.0, AndroidOwner:draw 4.8, Compose:recompose 2.8, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.1
M type@m@r2-1: worst 30.9 ms CPU (rows composed in it 0); frames >16 5, >25 3, >30 1 of 56 (12 with >= 3 ms); entry frame 30.9 + next 0.7 (from the entry: 30.9, 0.7, 0.6, 0.5); frames 225 ms, main thread 163 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.5, TextStringSimpleNode::measure 8.4, AndroidOwner:measureAndLayout 7.5, Compose:applyChanges 1.6, Constructing StaticLayout 1.4, AndroidOwner:draw 1.3
  after type 'приказ' (m): 250 results
M clear@m@r2-1: worst 31.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (1 with >= 3 ms); entry frame 31.9 + next 0.5 (from the entry: 31.9, 0.5, 0.4, 0.6); frames 39 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 10.1, Compose:recompose 6.4, Constructing StaticLayout 5.4, AndroidOwner:draw 4.7, Compose:applyChanges 2.1, TextStringSimpleNode::measure 2.0
M type@m@r2-2: worst 17.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 47 (6 with >= 3 ms); entry frame 13.8 + next 0.3 (from the entry: 13.8, 0.3, 0.4, 0.3); frames 87 ms, main thread 93 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.5, TextStringSimpleNode::measure 3.4, AndroidOwner:measureAndLayout 3.3, AndroidOwner:draw 2.3, Compose:applyChanges 2.2, Constructing StaticLayout 1.7
  after type 'любов' (m): 196 results
M clear@m@r2-2: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 12.1 + next 11.9 (from the entry: 12.1, 11.9, 1.4, 1.3); frames 40 ms, main thread 37 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.3, Compose:recompose 2.3, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.7, AndroidOwner:draw 1.4, Constructing StaticLayout 1.3
M type@m@r2-3: worst 17.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 46 (11 with >= 3 ms); entry frame 15.1 + next 0.4 (from the entry: 15.1, 0.4, 0.3, 0.4); frames 131 ms, main thread 99 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.1, AndroidOwner:draw 4.1, Constructing StaticLayout 3.0, Compose:recompose 2.6, TextStringSimpleNode::measure 1.2, Compose:applyChanges 0.9
  after type 'мария' (m): 44 results
M clear@m@r2-3: worst 14.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 14.8 + next 14.7 (from the entry: 14.8, 14.7, 0.7, 0.6); frames 44 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.2, Compose:applyChanges 2.1, AndroidOwner:draw 2.0, Constructing StaticLayout 1.4
M typef@m@r2: worst 12.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (9 with >= 3 ms); entry frame 12.9 + next 12.8 (from the entry: 12.9, 12.8, 2.6, 2.6); frames 108 ms, main thread 82 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.7, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.6, AndroidOwner:draw 1.5, Constructing StaticLayout 1.3
  after fast type (m):  results
M clearf@m@r2: worst 11.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 11.8 + next 0.3 (from the entry: 11.8, 0.3, 0.4, 0.3); frames 24 ms, main thread 32 ms; marks 
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4, Compose:applyChanges 1.0
M type@base@r2-1: worst 16.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 46 (10 with >= 3 ms); entry frame 13.4 + next 0.4 (from the entry: 13.4, 0.4, 0.3, 0.4); frames 153 ms, main thread 112 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.7, AndroidOwner:measureAndLayout 3.1, TextStringSimpleNode::measure 3.0, Compose:applyChanges 1.8, AndroidOwner:draw 1.8, Constructing StaticLayout 1.7
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 12.8 + next 1.5 (from the entry: 12.8, 1.5, 1.4, 0.5); frames 24 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.8, Constructing StaticLayout 1.4, AndroidOwner:draw 1.4
M type@base@r2-2: worst 19.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 34 (9 with >= 3 ms); entry frame 13.3 + next 0.3 (from the entry: 13.3, 0.3, 0.3, 0.4); frames 105 ms, main thread 81 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.9, TextStringSimpleNode::measure 3.5, Compose:applyChanges 2.2, AndroidOwner:draw 2.1, Constructing StaticLayout 1.7
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 9.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 9.0 + next 8.9 (from the entry: 9.0, 8.9, 0.6, 0.5); frames 32 ms, main thread 28 ms; marks 
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.2, Constructing StaticLayout 1.0, AndroidOwner:draw 0.9
M type@base@r2-3: worst 22.0 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 39 (13 with >= 3 ms); entry frame 22.0 + next 0.3 (from the entry: 22.0, 0.3, 3.3, 3.2); frames 120 ms, main thread 94 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.3, AndroidOwner:draw 2.9, Compose:recompose 2.6, TextStringSimpleNode::measure 2.5, Compose:applyChanges 2.0, Constructing StaticLayout 1.6
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 12.7 + next 12.6 (from the entry: 12.7, 12.6, 1.5, 1.4); frames 44 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.9, Compose:recompose 2.1, AndroidOwner:draw 1.9, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.6, Constructing StaticLayout 1.2
M typef@base@r2: worst 7.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 59 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 53 ms, main thread 60 ms; marks  [no input slice: from the trace start]
  worst frame self: Recomposer:recompose 3.0, AndroidOwner:measureAndLayout 2.6, Compose:recompose 1.2
  after fast type (base):  results
M clearf@base@r2: worst 20.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 20.6 + next 0.2 (from the entry: 20.6, 0.2, 0.4, 0.3); frames 30 ms, main thread 38 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.4, AndroidOwner:draw 3.6, Constructing StaticLayout 2.7, Compose:onRemembered 2.4, Compose:recompose 2.2, Compose:applyChanges 1.8
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 21.9 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 44 (14 with >= 3 ms); entry frame 21.9 + next 0.3 (from the entry: 21.9, 0.3, 0.6, 0.5); frames 136 ms, main thread 110 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.2, Compose:recompose 5.6, AndroidOwner:draw 3.5, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.7, Constructing StaticLayout 1.2
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 17.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 17.7 + next 0.4 (from the entry: 17.7, 0.4, 0.3, 0.5); frames 28 ms, main thread 35 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.7, Constructing StaticLayout 3.5, Compose:recompose 2.7, TextStringSimpleNode::measure 2.2, Compose:applyChanges 1.7, AndroidOwner:draw 1.5
M type@base@r3-2: worst 20.0 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 38 (9 with >= 3 ms); entry frame 18.5 + next 0.2 (from the entry: 18.5, 0.2, 0.6, 0.5); frames 102 ms, main thread 85 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.0, AndroidOwner:draw 3.1, AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.9, Compose:applyChanges 1.8, Constructing StaticLayout 1.4
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 14.1 + next 14.0 (from the entry: 14.1, 14.0, 1.5, 1.4); frames 45 ms, main thread 37 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.4, Constructing StaticLayout 2.4, Compose:recompose 2.3, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.9, AndroidOwner:draw 1.9
M type@base@r3-3: worst 22.8 ms CPU (rows composed in it 0); frames >16 5, >25 0, >30 0 of 41 (8 with >= 3 ms); entry frame 22.8 + next 0.5 (from the entry: 22.8, 0.5, 0.3, 2.7); frames 149 ms, main thread 116 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.8, Constructing StaticLayout 4.3, Record View#draw() 3.2, TextStringSimpleNode::measure 2.7, Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.4
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 10.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 10.7 + next 10.5 (from the entry: 10.7, 10.5, 0.6, 0.5); frames 37 ms, main thread 31 ms; marks 
  worst frame self: Compose:applyChanges 2.5, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.3, Constructing StaticLayout 0.9, AndroidOwner:draw 0.9
M typef@base@r3: worst 8.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 56 (2 with >= 3 ms); entry frame 8.5 + next 0.3 (from the entry: 8.5, 0.3, 0.2, 0.0); frames 53 ms, main thread 59 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.7, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppCli 2.4, Compose:recompose 1.3
  after fast type (base):  results
M clearf@base@r3: worst 11.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 11.6 + next 0.5 (from the entry: 11.6, 0.5, 0.4, 0.4); frames 23 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 1.8, AndroidOwner:draw 1.4, Constructing StaticLayout 1.3, Compose:applyChanges 1.0
M type@m@r3-1: worst 19.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 50 (14 with >= 3 ms); entry frame 10.3 + next 0.3 (from the entry: 10.3, 0.3, 0.0, 2.8); frames 148 ms, main thread 123 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 6.1, AndroidOwner:measureAndLayout 3.1, Compose:recompose 3.0, TextStringSimpleNode::measure 2.8, Compose:applyChanges 1.6, Constructing StaticLayout 1.6
  after type 'приказ' (m): 250 results
M clear@m@r3-1: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (2 with >= 3 ms); entry frame 10.8 + next 0.5 (from the entry: 10.8, 0.5, 0.4, 0.5); frames 20 ms, main thread 29 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.6, Constructing StaticLayout 1.2, AndroidOwner:draw 1.1
M type@m@r3-2: worst 19.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 45 (12 with >= 3 ms); entry frame 19.2 + next 0.4 (from the entry: 19.2, 0.4, 0.4, 0.3); frames 119 ms, main thread 96 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.9, Record View#draw() 2.6, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 2.3, Compose:applyChanges 2.0, AndroidOwner:draw 1.7
  after type 'любов' (m): 196 results
M clear@m@r3-2: worst 13.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 13.0 + next 12.9 (from the entry: 13.0, 12.9, 0.6, 0.5); frames 42 ms, main thread 37 ms; marks 
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.8, AndroidOwner:draw 1.4, Constructing StaticLayout 1.3
M type@m@r3-3: worst 18.7 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 44 (12 with >= 3 ms); entry frame 11.4 + next 0.6 (from the entry: 11.4, 0.6, 0.5, 4.0); frames 145 ms, main thread 114 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.1, AndroidOwner:measureAndLayout 3.9, Recomposer:recompose 3.5, TextStringSimpleNode::measure 2.2, Compose:applyChanges 1.7, AndroidOwner:draw 1.3
  after type 'мария' (m): 44 results
M clear@m@r3-3: worst 16.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 16.4 + next 16.2 (from the entry: 16.4, 16.2, 0.7, 0.6); frames 50 ms, main thread 43 ms; marks 
  worst frame self: Compose:recompose 3.6, TextStringSimpleNode::measure 2.6, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 2.3, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4
M typef@m@r3: worst 4.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 57 (7 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 62 ms, main thread 71 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.0, Compose:applyChanges 0.7, Compose:onForgotten 0.7, AndroidOwner:draw 0.6
  after fast type (m):  results
M clearf@m@r3: worst 22.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 22.9 + next 0.5 (from the entry: 22.9, 0.5, 0.4, 0.3); frames 34 ms, main thread 45 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.0, Compose:applyChanges 4.4, Compose:recompose 2.7, Constructing StaticLayout 2.5, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.3
M type@x@r3-1: worst 24.2 ms CPU (rows composed in it 0); frames >16 4, >25 0, >30 0 of 49 (9 with >= 3 ms); entry frame 11.8 + next 0.2 (from the entry: 11.8, 0.2, 0.4, 0.3); frames 159 ms, main thread 116 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.6, AndroidOwner:measureAndLayout 4.8, Constructing StaticLayout 3.6, TextStringSimpleNode::measure 2.9, Recomposer:recompose 2.4, AndroidOwner:draw 2.1
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 14.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 14.6 + next 0.7 (from the entry: 14.6, 0.7, 0.6, 0.5); frames 24 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.3, Compose:applyChanges 1.9, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4
M type@x@r3-2: worst 29.3 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 0 of 42 (3 with >= 3 ms); entry frame 19.0 + next 0.5 (from the entry: 19.0, 0.5, 0.5, 0.4); frames 108 ms, main thread 89 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 7.6, Compose:applyChanges 6.1, TextStringSimpleNode::measure 5.8, AndroidOwner:measureAndLayout 3.4, Compose:recompose 3.2, Constructing StaticLayout 1.4
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 21.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 24 (4 with >= 3 ms); entry frame 21.8 + next 21.7 (from the entry: 21.8, 21.7, 0.6, 0.4); frames 59 ms, main thread 46 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.0, Constructing StaticLayout 5.8, Compose:recompose 2.7, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.7, AndroidOwner:draw 1.2
M type@x@r3-3: worst 28.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 51 (4 with >= 3 ms); entry frame 12.5 + next 0.5 (from the entry: 12.5, 0.5, 0.6, 0.5); frames 82 ms, main thread 93 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 7.2, Compose:recompose 6.1, TextStringSimpleNode::measure 5.4, Constructing StaticLayout 3.7, AndroidOwner:measureAndLayout 3.3, AndroidOwner:draw 1.2
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 13.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 13.0 + next 0.5 (from the entry: 13.0, 0.5, 0.4, 0.4); frames 25 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.9, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4
M typef@x@r3: worst 11.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 55 (4 with >= 3 ms); entry frame 11.6 + next 11.5 (from the entry: 11.6, 11.5, 1.7, 1.6); frames 70 ms, main thread 67 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 1.7, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.4, Constructing StaticLayout 0.9
  after fast type (x):  results
M clearf@x@r3: worst 19.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 19.9 + next 0.5 (from the entry: 19.9, 0.5, 0.5, 0.4); frames 30 ms, main thread 40 ms; marks 
  worst frame self: AndroidOwner:draw 7.1, TextLayout:initLayout 3.5, Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 1.7, Constructing StaticLayout 1.2
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r4-1: worst 19.7 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 55 (13 with >= 3 ms); entry frame 19.7 + next 0.3 (from the entry: 19.7, 0.3, 0.4, 0.4); frames 177 ms, main thread 130 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.4, TextStringSimpleNode::measure 4.1, Compose:applyChanges 3.3, Compose:recompose 3.0, AndroidOwner:draw 1.4, Constructing StaticLayout 1.2
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 13.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 13.6 + next 13.6 (from the entry: 13.6, 13.6, 0.8, 0.8); frames 36 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.7, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4
M type@x@r4-2: worst 16.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 43 (5 with >= 3 ms); entry frame 12.8 + next 0.4 (from the entry: 12.8, 0.4, 0.5, 0.4); frames 98 ms, main thread 82 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.3, Compose:recompose 3.1, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.1, AndroidOwner:draw 1.8, Constructing StaticLayout 1.5
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 10.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (5 with >= 3 ms); entry frame 9.3 + next 7.7 (from the entry: 9.3, 7.7, 7.6, 0.7); frames 51 ms, main thread 40 ms; marks 
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.5, Compose:applyChanges 1.4, AndroidOwner:draw 1.4, Constructing StaticLayout 1.1
M type@x@r4-3: worst 19.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 48 (11 with >= 3 ms); entry frame 19.4 + next 0.4 (from the entry: 19.4, 0.4, 0.4, 0.5); frames 124 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 9.5, Compose:recompose 2.2, TextStringSimpleNode::measure 2.1, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.4, Constructing StaticLayout 1.1
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 20.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 20.1 + next 20.0 (from the entry: 20.1, 20.0, 0.4, 0.4); frames 53 ms, main thread 43 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.4, Compose:recompose 4.9, TextStringSimpleNode::measure 4.3, Compose:applyChanges 1.6, Constructing StaticLayout 1.4, AndroidOwner:draw 1.2
M typef@x@r4: worst 4.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 53 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 54 ms, main thread 53 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 0.8, AndroidOwner:draw 0.7, Compose:applyChanges 0.7, Compose:onForgotten 0.5
  after fast type (x):  results
M clearf@x@r4: worst 23.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 23.9 + next 0.4 (from the entry: 23.9, 0.4, 0.3, 0.2); frames 34 ms, main thread 44 ms; marks 
  worst frame self: Compose:applyChanges 6.2, AndroidOwner:draw 5.9, TextStringSimpleNode::measure 3.7, AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.6, Constructing StaticLayout 1.4
M type@m@r4-1: worst 22.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 51 (14 with >= 3 ms); entry frame 14.0 + next 0.5 (from the entry: 14.0, 0.5, 0.5, 0.4); frames 133 ms, main thread 121 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.6, TextStringSimpleNode::measure 4.0, AndroidOwner:measureAndLayout 3.1, AndroidOwner:draw 2.1, Compose:applyChanges 2.0, Constructing StaticLayout 2.0
  after type 'приказ' (m): 250 results
M clear@m@r4-1: worst 23.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 23.4 + next 0.9 (from the entry: 23.4, 0.9, 0.5, 0.4); frames 40 ms, main thread 47 ms; marks 
  worst frame self: Compose:recompose 5.4, Constructing StaticLayout 4.4, TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 3.4, AndroidOwner:draw 2.8, Compose:applyChanges 1.8
M type@m@r4-2: worst 26.5 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 42 (6 with >= 3 ms); entry frame 12.0 + next 0.8 (from the entry: 12.0, 0.8, 0.5, 0.4); frames 113 ms, main thread 88 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 7.0, Compose:recompose 6.2, Constructing StaticLayout 4.7, TextStringSimpleNode::measure 3.3, AndroidOwner:measureAndLayout 2.7, AndroidOwner:draw 1.5
  after type 'любов' (m): 196 results
M clear@m@r4-2: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (5 with >= 3 ms); entry frame 14.0 + next 13.8 (from the entry: 14.0, 13.8, 3.4, 3.3); frames 49 ms, main thread 45 ms; marks 
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 2.0, TextStringSimpleNode::measure 2.0, AndroidOwner:draw 1.7, Constructing StaticLayout 1.4
M type@m@r4-3: worst 16.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 45 (11 with >= 3 ms); entry frame 16.1 + next 0.3 (from the entry: 16.1, 0.3, 0.5, 0.3); frames 126 ms, main thread 98 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.4, TextStringSimpleNode::measure 2.4, Compose:recompose 2.4, AndroidOwner:draw 1.7, Compose:applyChanges 1.6, Constructing StaticLayout 1.5
  after type 'мария' (m): 44 results
M clear@m@r4-3: worst 14.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (4 with >= 3 ms); entry frame 14.6 + next 14.5 (from the entry: 14.6, 14.5, 0.6, 0.4); frames 45 ms, main thread 42 ms; marks 
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.2, Compose:applyChanges 1.9, AndroidOwner:draw 1.8, Constructing StaticLayout 1.4
M typef@m@r4: worst 9.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (5 with >= 3 ms); entry frame 9.7 + next 0.5 (from the entry: 9.7, 0.5, 0.4, 0.8); frames 65 ms, main thread 71 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.4, Recomposer:recompose 3.2, Compose:recompose 0.8, Compose:applyChanges 0.6, AndroidOwner:draw 0.5
  after fast type (m):  results
M clearf@m@r4: worst 20.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (4 with >= 3 ms); entry frame 20.7 + next 0.4 (from the entry: 20.7, 0.4, 3.5, 3.4); frames 37 ms, main thread 43 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.3, AndroidOwner:draw 4.6, Compose:applyChanges 4.6, Compose:recompose 2.4, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.1
M type@base@r4-1: worst 19.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 41 (15 with >= 3 ms); entry frame 13.6 + next 0.3 (from the entry: 13.6, 0.3, 9.0, 8.9); frames 169 ms, main thread 118 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9, AndroidOwner:measureAndLayout 3.4, TextStringSimpleNode::measure 3.2, Compose:applyChanges 2.2, Constructing StaticLayout 2.1, AndroidOwner:draw 2.0
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 13.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 13.7 + next 2.5 (from the entry: 13.7, 2.5, 2.3, 2.7); frames 30 ms, main thread 37 ms; marks 
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 2.4, Compose:applyChanges 1.7, Constructing StaticLayout 1.6, AndroidOwner:draw 1.5
M type@base@r4-2: worst 20.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 37 (8 with >= 3 ms); entry frame 12.3 + next 0.5 (from the entry: 12.3, 0.5, 0.4, 3.3); frames 89 ms, main thread 75 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.3, AndroidOwner:measureAndLayout 3.8, Compose:recompose 3.7, TextStringSimpleNode::measure 3.5, AndroidOwner:draw 1.9, Constructing StaticLayout 1.7
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 11.4 + next 11.3 (from the entry: 11.4, 11.3, 0.6, 0.5); frames 40 ms, main thread 38 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.6, AndroidOwner:draw 1.6, TextStringSimpleNode::measure 1.5, Constructing StaticLayout 1.1
M type@base@r4-3: worst 15.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 40 (13 with >= 3 ms); entry frame 15.8 + next 0.4 (from the entry: 15.8, 0.4, 0.3, 0.7); frames 117 ms, main thread 94 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.1, TextStringSimpleNode::measure 3.0, AndroidOwner:measureAndLayout 2.9, AndroidOwner:draw 2.0, Compose:applyChanges 1.9, Constructing StaticLayout 1.6
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 32.5 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 21 (3 with >= 3 ms); entry frame 32.5 + next 32.4 (from the entry: 32.5, 32.4, 1.4, 1.3); frames 82 ms, main thread 57 ms; marks 
  worst frame self: Constructing StaticLayout 6.6, AndroidOwner:measureAndLayout 6.4, Compose:applyChanges 6.4, AndroidOwner:draw 3.7, Compose:onRemembered 3.2, Compose:recompose 3.1
M typef@base@r4: worst 9.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (7 with >= 3 ms); entry frame 9.5 + next 0.5 (from the entry: 9.5, 0.5, 0.4, 0.7); frames 73 ms, main thread 68 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 3.6, TextStringSimpleNode::measure 3.4, Compose:recompose 0.7
  after fast type (base):  results
M clearf@base@r4: worst 19.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 19.6 + next 0.4 (from the entry: 19.6, 0.4, 0.4, 0.4); frames 30 ms, main thread 38 ms; marks 
  worst frame self: Compose:recompose 7.3, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 3.0, AndroidOwner:draw 2.6, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.1
## T5. Round 5: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r5-1: worst 24.1 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 43 (11 with >= 3 ms); entry frame 24.1 + next 0.4 (from the entry: 24.1, 0.4, 0.4, 0.6); frames 141 ms, main thread 115 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7, TextStringSimpleNode::measure 5.1, AndroidOwner:draw 4.4, Constructing StaticLayout 4.4, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.4
  after type 'приказ' (base): 250 results
M clear@base@r5-1: worst 20.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 20.2 + next 0.5 (from the entry: 20.2, 0.5, 0.4, 0.6); frames 31 ms, main thread 41 ms; marks 
  worst frame self: Compose:applyChanges 4.5, TextStringSimpleNode::measure 4.0, Constructing StaticLayout 3.4, Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.4, AndroidOwner:draw 1.4
M type@base@r5-2: worst 25.7 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 39 (10 with >= 3 ms); entry frame 25.7 + next 0.4 (from the entry: 25.7, 0.4, 0.3, 0.6); frames 117 ms, main thread 101 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.9, AndroidOwner:draw 5.7, Compose:recompose 5.5, TextStringSimpleNode::measure 2.8, Compose:applyChanges 1.7, Constructing StaticLayout 1.3
  after type 'любов' (base): 196 results
M clear@base@r5-2: worst 26.2 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 21 (5 with >= 3 ms); entry frame 26.2 + next 26.1 (from the entry: 26.2, 26.1, 4.4, 4.2); frames 76 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.7, Compose:recompose 5.6, Compose:applyChanges 5.2, Constructing StaticLayout 3.2, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.4
M type@base@r5-3: worst 23.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 40 (11 with >= 3 ms); entry frame 15.2 + next 0.3 (from the entry: 15.2, 0.3, 0.6, 0.4); frames 129 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.5, Constructing StaticLayout 4.3, TextLayout:initLayout 3.4, AndroidOwner:measureAndLayout 3.3, Compose:recompose 3.1, TextStringSimpleNode::measure 2.4
  after type 'мария' (base): 44 results
M clear@base@r5-3: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 12.1 + next 12.0 (from the entry: 12.1, 12.0, 1.2, 1.1); frames 44 ms, main thread 36 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.0, Compose:recompose 1.9, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.5, Constructing StaticLayout 1.1
M typef@base@r5: worst 4.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 56 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 53 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 2.2, Compose:recompose 1.4, AndroidOwner:measureAndLayout 0.6
  after fast type (base):  results
M clearf@base@r5: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 10.3 + next 0.3 (from the entry: 10.3, 0.3, 0.5, 0.4); frames 21 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.5, Constructing StaticLayout 1.2, Compose:applyChanges 0.9
M type@m@r5-1: worst 23.1 ms CPU (rows composed in it 0); frames >16 4, >25 0, >30 0 of 53 (15 with >= 3 ms); entry frame 14.2 + next 0.3 (from the entry: 14.2, 0.3, 0.4, 0.3); frames 210 ms, main thread 148 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 8.3, AndroidOwner:measureAndLayout 4.1, Compose:recompose 3.4, Compose:applyChanges 2.2, Constructing StaticLayout 2.1, AndroidOwner:draw 1.6
  after type 'приказ' (m): 250 results
M clear@m@r5-1: worst 30.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 22 (2 with >= 3 ms); entry frame 30.3 + next 0.7 (from the entry: 30.3, 0.7, 0.5, 0.6); frames 42 ms, main thread 51 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.3, Compose:applyChanges 4.4, Compose:recompose 4.1, AndroidOwner:draw 4.0, Recomposer:recompose 3.4, TextStringSimpleNode::measure 3.0
M type@m@r5-2: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 44 (14 with >= 3 ms); entry frame 14.6 + next 0.5 (from the entry: 14.6, 0.5, 0.5, 3.3); frames 104 ms, main thread 89 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.6, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 2.0, AndroidOwner:draw 1.6, Constructing StaticLayout 1.5
  after type 'любов' (m): 196 results
M clear@m@r5-2: worst 27.5 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 25 (5 with >= 3 ms); entry frame 27.5 + next 27.4 (from the entry: 27.5, 27.4, 1.4, 1.2); frames 80 ms, main thread 56 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.4, Compose:recompose 5.6, Compose:applyChanges 3.1, Compose:unobserve 3.1, TextStringSimpleNode::measure 1.7, Constructing StaticLayout 1.7
M type@m@r5-3: worst 19.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 47 (13 with >= 3 ms); entry frame 14.4 + next 0.3 (from the entry: 14.4, 0.3, 0.5, 0.4); frames 139 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.8, AndroidOwner:measureAndLayout 4.7, TextStringSimpleNode::measure 4.3, AndroidOwner:draw 1.6, Compose:applyChanges 1.3, Constructing StaticLayout 1.3
  after type 'мария' (m): 44 results
M clear@m@r5-3: worst 14.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 14.6 + next 14.5 (from the entry: 14.6, 14.5, 0.7, 0.5); frames 45 ms, main thread 39 ms; marks 
  worst frame self: Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 2.0, Compose:applyChanges 2.0, AndroidOwner:draw 1.8, Constructing StaticLayout 1.5
M typef@m@r5: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 50 (11 with >= 3 ms); entry frame 12.7 + next 12.6 (from the entry: 12.7, 12.6, 8.9, 8.9); frames 112 ms, main thread 86 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.7, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.1, Constructing StaticLayout 1.1
  after fast type (m):  results
M clearf@m@r5: worst 11.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 11.4 + next 0.4 (from the entry: 11.4, 0.4, 0.4, 0.3); frames 23 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 1.9, Constructing StaticLayout 1.2, AndroidOwner:draw 1.2, Compose:applyChanges 1.2
M type@x@r5-1: worst 26.5 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 54 (10 with >= 3 ms); entry frame 26.5 + next 0.6 (from the entry: 26.5, 0.6, 1.7, 1.6); frames 121 ms, main thread 110 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 10.3, Compose:recompose 6.2, Compose:applyChanges 3.8, AndroidOwner:measureAndLayout 2.2, Constructing StaticLayout 1.9, AndroidOwner:draw 1.0
  after type 'приказ' (x): 250 results
M clear@x@r5-1: worst 16.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 16.3 + next 0.5 (from the entry: 16.3, 0.5, 0.4, 0.5); frames 25 ms, main thread 32 ms; marks 
  worst frame self: Compose:recompose 3.0, draw-VRI[MainActivity] 3.0, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.0, Compose:applyChanges 2.0, AndroidOwner:draw 1.5
M type@x@r5-2: worst 17.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 46 (2 with >= 3 ms); entry frame 13.6 + next 0.4 (from the entry: 13.6, 0.4, 0.5, 0.4); frames 59 ms, main thread 70 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.5, Compose:recompose 3.5, AndroidOwner:measureAndLayout 3.2, AndroidOwner:draw 2.2, Compose:applyChanges 2.1, Constructing StaticLayout 1.6
  after type 'любов' (x): 196 results
M clear@x@r5-2: worst 15.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 15.6 + next 0.5 (from the entry: 15.6, 0.5, 0.4, 0.4); frames 28 ms, main thread 35 ms; marks 
  worst frame self: TextStringSimpleNode::measure 3.3, AndroidOwner:measureAndLayout 2.9, Constructing StaticLayout 2.7, Compose:recompose 2.4, AndroidOwner:draw 1.8, Compose:applyChanges 1.4
M type@x@r5-3: worst 20.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 49 (7 with >= 3 ms); entry frame 20.2 + next 0.3 (from the entry: 20.2, 0.3, 0.5, 0.4); frames 95 ms, main thread 96 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.5, Constructing StaticLayout 4.2, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.7, AndroidOwner:draw 1.4
  after type 'мария' (x): 44 results
M clear@x@r5-3: worst 12.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 12.4 + next 12.3 (from the entry: 12.4, 12.3, 0.4, 0.3); frames 36 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:draw 2.3, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 1.8, Compose:applyChanges 1.5, Constructing StaticLayout 1.3
M typef@x@r5: worst 25.5 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 52 (6 with >= 3 ms); entry frame 25.5 + next 25.3 (from the entry: 25.5, 25.3, 2.3, 2.3); frames 120 ms, main thread 85 ms; marks  [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 6.6, Compose:applyChanges 6.0, TextStringSimpleNode::measure 4.7, Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.4, AndroidOwner:draw 1.3
  after fast type (x):  results
M clearf@x@r5: worst 21.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 21.3 + next 0.3 (from the entry: 21.3, 0.3, 0.4, 0.4); frames 32 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 4.9, AndroidOwner:measureAndLayout 4.2, AndroidOwner:draw 3.8, Compose:applyChanges 3.7, TextStringSimpleNode::measure 2.3, Constructing StaticLayout 1.2
## T6. Round 6: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r6-1: worst 20.8 ms CPU (rows composed in it 0); frames >16 5, >25 0, >30 0 of 52 (6 with >= 3 ms); entry frame 20.8 + next 0.4 (from the entry: 20.8, 0.4, 0.4, 1.8); frames 137 ms, main thread 105 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.8, TextStringSimpleNode::measure 4.1, AndroidOwner:draw 2.9, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.5, Constructing StaticLayout 1.2
  after type 'приказ' (x): 250 results
M clear@x@r6-1: worst 13.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 13.9 + next 0.6 (from the entry: 13.9, 0.6, 0.5, 0.5); frames 23 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 3.5, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.9, Constructing StaticLayout 1.4, AndroidOwner:draw 1.4
M type@x@r6-2: worst 25.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 43 (7 with >= 3 ms); entry frame 13.4 + next 0.4 (from the entry: 13.4, 0.4, 0.5, 0.4); frames 112 ms, main thread 85 ms; marks  [no input slice: from the trace start]
  worst frame self: TextLayout:initLayout 5.4, TextStringSimpleNode::measure 4.6, Compose:recompose 4.1, AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 2.4, AndroidOwner:draw 1.8
  after type 'любов' (x): 196 results
M clear@x@r6-2: worst 26.5 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 22 (3 with >= 3 ms); entry frame 26.5 + next 26.3 (from the entry: 26.5, 26.3, 0.6, 0.4); frames 63 ms, main thread 47 ms; marks 
  worst frame self: TextStringSimpleNode::measure 9.3, Compose:recompose 5.7, AndroidOwner:measureAndLayout 5.3, AndroidOwner:draw 1.8, Compose:applyChanges 1.7, Constructing StaticLayout 1.4
M type@x@r6-3: worst 24.4 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 47 (9 with >= 3 ms); entry frame 19.7 + next 0.4 (from the entry: 19.7, 0.4, 0.6, 0.4); frames 159 ms, main thread 121 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.6, AndroidOwner:measureAndLayout 5.3, Constructing StaticLayout 3.1, TextStringSimpleNode::measure 2.9, Compose:applyChanges 1.8, Compose:onForgotten 1.3
  after type 'мария' (x): 44 results
M clear@x@r6-3: worst 20.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 20.6 + next 20.5 (from the entry: 20.6, 20.5, 0.5, 0.4); frames 52 ms, main thread 40 ms; marks 
  worst frame self: Compose:applyChanges 5.9, TextStringSimpleNode::measure 4.9, Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.5, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4
M typef@x@r6: worst 29.7 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 55 (3 with >= 3 ms); entry frame 29.7 + next 29.6 (from the entry: 29.7, 29.6, 2.2, 2.1); frames 117 ms, main thread 90 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.6, Compose:recompose 5.6, AndroidOwner:draw 5.1, Constructing StaticLayout 4.7, AndroidOwner:measureAndLayout 4.4, Compose:applyChanges 2.0
  after fast type (x):  results
M clearf@x@r6: worst 12.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 12.4 + next 0.4 (from the entry: 12.4, 0.4, 0.3, 0.5); frames 21 ms, main thread 32 ms; marks 
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 2.0, Constructing StaticLayout 1.6, AndroidOwner:draw 1.3, Compose:applyChanges 1.0
M type@m@r6-1: worst 23.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 53 (16 with >= 3 ms); entry frame 14.7 + next 0.5 (from the entry: 14.7, 0.5, 0.4, 0.3); frames 151 ms, main thread 112 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 6.7, AndroidOwner:measureAndLayout 6.3, TextStringSimpleNode::measure 3.1, Compose:recompose 3.0, Compose:applyChanges 1.7, Constructing StaticLayout 1.6
  after type 'приказ' (m): 250 results
M clear@m@r6-1: worst 11.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 11.1 + next 0.6 (from the entry: 11.1, 0.6, 0.4, 0.5); frames 20 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.1, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.6, AndroidOwner:draw 1.2, Constructing StaticLayout 1.2
M type@m@r6-2: worst 16.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 43 (10 with >= 3 ms); entry frame 12.8 + next 0.3 (from the entry: 12.8, 0.3, 0.5, 0.4); frames 110 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 3.1, TextStringSimpleNode::measure 2.9, Compose:applyChanges 2.1, AndroidOwner:draw 1.6, Constructing StaticLayout 1.4
  after type 'любов' (m): 196 results
M clear@m@r6-2: worst 22.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 22.9 + next 22.8 (from the entry: 22.9, 22.8, 1.1, 1.0); frames 62 ms, main thread 45 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.0, Compose:applyChanges 4.9, AndroidOwner:draw 4.7, Compose:recompose 2.5, TextStringSimpleNode::measure 1.9, Constructing StaticLayout 1.2
M type@m@r6-3: worst 14.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 45 (14 with >= 3 ms); entry frame 14.3 + next 0.3 (from the entry: 14.3, 0.3, 0.5, 0.3); frames 136 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 2.5, Compose:recompose 2.5, Compose:applyChanges 2.4, Constructing StaticLayout 2.4, AndroidOwner:measureAndLayout 2.1, AndroidOwner:draw 1.3
  after type 'мария' (m): 44 results
M clear@m@r6-3: worst 10.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 10.5 + next 10.4 (from the entry: 10.5, 10.4, 1.6, 1.4); frames 38 ms, main thread 34 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.4, Compose:recompose 1.8, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.4, Compose:applyChanges 1.3, Constructing StaticLayout 0.9
M typef@m@r6: worst 8.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 58 (8 with >= 3 ms); entry frame 8.9 + next 0.3 (from the entry: 8.9, 0.3, 0.2, 8.5); frames 77 ms, main thread 85 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.4, Recomposer:recompose 3.3
  after fast type (m):  results
M clearf@m@r6: worst 18.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 18.4 + next 2.9 (from the entry: 18.4, 2.9, 0.4, 0.3); frames 31 ms, main thread 38 ms; marks 
  worst frame self: TextStringSimpleNode::measure 6.6, AndroidOwner:draw 4.4, AndroidOwner:measureAndLayout 2.4, Compose:recompose 2.1, Constructing StaticLayout 1.1, Compose:applyChanges 1.0
M type@base@r6-1: worst 26.9 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 43 (7 with >= 3 ms); entry frame 12.9 + next 0.2 (from the entry: 12.9, 0.2, 0.6, 0.5); frames 145 ms, main thread 106 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.3, Compose:recompose 5.2, TextStringSimpleNode::measure 3.9, AndroidOwner:measureAndLayout 3.8, Compose:onRemembered 3.2, Compose:applyChanges 2.1
  after type 'приказ' (base): 250 results
M clear@base@r6-1: worst 15.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 15.1 + next 0.4 (from the entry: 15.1, 0.4, 0.3, 0.6); frames 29 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:draw 5.2, Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.5, Constructing StaticLayout 1.2
M type@base@r6-2: worst 11.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 37 (9 with >= 3 ms); entry frame 11.9 + next 0.3 (from the entry: 11.9, 0.3, 0.4, 0.4); frames 76 ms, main thread 67 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.2, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.6, Constructing StaticLayout 1.4, AndroidOwner:draw 1.3
  after type 'любов' (base): 196 results
M clear@base@r6-2: worst 11.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 11.6 + next 11.5 (from the entry: 11.6, 11.5, 1.4, 1.2); frames 39 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.3, Compose:recompose 2.0, AndroidOwner:draw 1.9, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.6, Constructing StaticLayout 1.1
M type@base@r6-3: worst 16.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 42 (10 with >= 3 ms); entry frame 16.0 + next 0.7 (from the entry: 16.0, 0.7, 0.3, 2.1); frames 104 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.2, Compose:recompose 2.6, AndroidOwner:draw 2.5, Compose:applyChanges 2.3, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.0
  after type 'мария' (base): 44 results
M clear@base@r6-3: worst 15.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 15.6 + next 14.7 (from the entry: 15.6, 14.7, 0.5, 0.4); frames 46 ms, main thread 35 ms; marks 
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.2, Compose:applyChanges 2.0, AndroidOwner:draw 1.7, Constructing StaticLayout 1.5
M typef@base@r6: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 52 (5 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 67 ms, main thread 62 ms; marks  [no input slice: from the trace start]
  worst frame self: Recomposer:recompose 4.4, Compose:recompose 1.2
  after fast type (base):  results
M clearf@base@r6: worst 12.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (4 with >= 3 ms); entry frame 12.0 + next 0.4 (from the entry: 12.0, 0.4, 0.3, 0.5); frames 29 ms, main thread 34 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.5, Compose:recompose 2.5, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.5, Constructing StaticLayout 1.4, Compose:applyChanges 1.0
## T7. Round 7: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r7-1: worst 20.4 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 43 (7 with >= 3 ms); entry frame 20.4 + next 0.3 (from the entry: 20.4, 0.3, 0.5, 0.4); frames 132 ms, main thread 101 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.2, Compose:applyChanges 4.9, TextStringSimpleNode::measure 2.7, AndroidOwner:measureAndLayout 2.4, AndroidOwner:draw 1.6, Constructing StaticLayout 1.6
  after type 'приказ' (base): 250 results
M clear@base@r7-1: worst 14.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (2 with >= 3 ms); entry frame 14.7 + next 0.4 (from the entry: 14.7, 0.4, 0.3, 0.5); frames 25 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.6, Compose:recompose 3.4, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.9, Constructing StaticLayout 1.5, AndroidOwner:draw 1.4
M type@base@r7-2: worst 16.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 38 (5 with >= 3 ms); entry frame 15.7 + next 0.3 (from the entry: 15.7, 0.3, 0.5, 0.4); frames 85 ms, main thread 74 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.6, TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 2.1, AndroidOwner:draw 1.8, Constructing StaticLayout 1.7
  after type 'любов' (base): 196 results
M clear@base@r7-2: worst 20.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 20.9 + next 20.8 (from the entry: 20.9, 20.8, 0.4, 0.3); frames 57 ms, main thread 41 ms; marks 
  worst frame self: AndroidOwner:draw 5.2, Compose:recompose 3.7, AndroidOwner:measureAndLayout 2.6, TextLayout:initLayout 2.1, TextStringSimpleNode::measure 2.1, Compose:applyChanges 2.0
M type@base@r7-3: worst 13.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 40 (12 with >= 3 ms); entry frame 13.0 + next 0.3 (from the entry: 13.0, 0.3, 0.6, 0.4); frames 125 ms, main thread 91 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 3.1, Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 0.8, Compose:onForgotten 0.7
  after type 'мария' (base): 44 results
M clear@base@r7-3: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 12.7 + next 12.6 (from the entry: 12.7, 12.6, 0.5, 0.4); frames 42 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.8, AndroidOwner:draw 1.3, Constructing StaticLayout 1.3
M typef@base@r7: worst 18.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 56 (5 with >= 3 ms); entry frame 18.4 + next 18.3 (from the entry: 18.4, 18.3, 0.4, 0.4); frames 92 ms, main thread 82 ms; marks  [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 4.4, Compose:recompose 3.7, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.9, AndroidOwner:draw 1.0
  after fast type (base):  results
M clearf@base@r7: worst 18.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 18.7 + next 0.4 (from the entry: 18.7, 0.4, 0.4, 0.3); frames 29 ms, main thread 37 ms; marks 
  worst frame self: TextStringSimpleNode::measure 4.6, Compose:recompose 3.7, TextLayout:initLayout 2.9, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 1.9, AndroidOwner:draw 1.5
M type@m@r7-1: worst 15.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 55 (14 with >= 3 ms); entry frame 11.3 + next 0.3 (from the entry: 11.3, 0.3, 0.7, 0.6); frames 168 ms, main thread 129 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.3, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 2.0, Recomposer:recompose 1.9, Constructing StaticLayout 1.7, AndroidOwner:draw 1.4
  after type 'приказ' (m): 250 results
M clear@m@r7-1: worst 17.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 8.4 + next 12.5 (from the entry: 8.4, 12.5, 0.2, 0.1); frames 44 ms, main thread 51 ms; marks 
  worst frame self: TextStringSimpleNode::measure 4.9, AndroidOwner:draw 3.3, AndroidOwner:measureAndLayout 3.2, Compose:recompose 2.7, Compose:applyChanges 1.6, Constructing StaticLayout 1.2
M type@m@r7-2: worst 17.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 44 (9 with >= 3 ms); entry frame 14.6 + next 0.4 (from the entry: 14.6, 0.4, 0.3, 0.5); frames 110 ms, main thread 90 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 3.4, Compose:recompose 3.3, Compose:applyChanges 2.2, AndroidOwner:draw 1.8, Constructing StaticLayout 1.7
  after type 'любов' (m): 196 results
M clear@m@r7-2: worst 23.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 23.2 + next 23.1 (from the entry: 23.2, 23.1, 0.5, 0.4); frames 62 ms, main thread 49 ms; marks 
  worst frame self: Compose:applyChanges 11.9, AndroidOwner:measureAndLayout 2.7, Compose:recompose 2.5, TextStringSimpleNode::measure 1.9, AndroidOwner:draw 1.5, Constructing StaticLayout 1.2
M type@m@r7-3: worst 28.4 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 47 (13 with >= 3 ms); entry frame 28.4 + next 0.8 (from the entry: 28.4, 0.8, 1.2, 1.1); frames 152 ms, main thread 128 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.0, Compose:recompose 6.1, Compose:applyChanges 5.0, AndroidOwner:draw 4.5, TextStringSimpleNode::measure 2.3, Constructing StaticLayout 1.3
  after type 'мария' (m): 44 results
M clear@m@r7-3: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 15.7 + next 15.6 (from the entry: 15.7, 15.6, 0.7, 0.6); frames 48 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.4, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.9, Constructing StaticLayout 1.4
M typef@m@r7: worst 9.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 52 (9 with >= 3 ms); entry frame 9.3 + next 9.2 (from the entry: 9.3, 9.2, 4.0, 3.9); frames 79 ms, main thread 78 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.1, Compose:recompose 1.9, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.7
  after fast type (m):  results
M clearf@m@r7: worst 11.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 11.6 + next 0.4 (from the entry: 11.6, 0.4, 0.5, 0.4); frames 23 ms, main thread 37 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.5, Compose:recompose 2.4, TextStringSimpleNode::measure 2.0, Constructing StaticLayout 1.3, AndroidOwner:draw 1.3, Compose:applyChanges 1.1
M type@x@r7-1: worst 30.7 ms CPU (rows composed in it 0); frames >16 3, >25 2, >30 2 of 56 (15 with >= 3 ms); entry frame 19.6 + next 0.7 (from the entry: 19.6, 0.7, 0.7, 0.5); frames 206 ms, main thread 139 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.8, Compose:applyChanges 5.5, Compose:recompose 4.1, TextStringSimpleNode::measure 3.8, Constructing StaticLayout 3.7, AndroidOwner:draw 1.8
  after type 'приказ' (x): 250 results
M clear@x@r7-1: worst 13.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 13.3 + next 0.5 (from the entry: 13.3, 0.5, 0.4, 0.5); frames 21 ms, main thread 28 ms; marks 
  worst frame self: Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.4, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.8, AndroidOwner:draw 1.5, Constructing StaticLayout 1.3
M type@x@r7-2: worst 26.7 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 43 (9 with >= 3 ms); entry frame 13.2 + next 0.4 (from the entry: 13.2, 0.4, 0.4, 0.3); frames 112 ms, main thread 86 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.1, Constructing StaticLayout 5.6, AndroidOwner:draw 3.1, AndroidOwner:measureAndLayout 3.0, TextStringSimpleNode::measure 2.6, Compose:applyChanges 2.0
  after type 'любов' (x): 196 results
M clear@x@r7-2: worst 16.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 16.7 + next 0.5 (from the entry: 16.7, 0.5, 0.4, 0.6); frames 31 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 7.8, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.6, Constructing StaticLayout 1.3, AndroidOwner:draw 1.2
M type@x@r7-3: worst 18.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 44 (9 with >= 3 ms); entry frame 12.1 + next 0.3 (from the entry: 12.1, 0.3, 0.4, 0.3); frames 132 ms, main thread 97 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.6, TextStringSimpleNode::measure 4.3, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 0.9, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
  after type 'мария' (x): 44 results
M clear@x@r7-3: worst 9.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (4 with >= 3 ms); entry frame 9.3 + next 9.2 (from the entry: 9.3, 9.2, 1.1, 0.5); frames 33 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 1.5, AndroidOwner:draw 1.3, Compose:applyChanges 1.2, Constructing StaticLayout 0.9
M typef@x@r7: worst 16.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 53 (4 with >= 3 ms); entry frame 16.0 + next 15.9 (from the entry: 16.0, 15.9, 2.2, 2.1); frames 103 ms, main thread 78 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 3.3, TextStringSimpleNode::measure 2.3, Compose:applyChanges 2.2, Constructing StaticLayout 1.7, AndroidOwner:draw 1.6
  after fast type (x):  results
M clearf@x@r7: worst 16.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 16.6 + next 0.3 (from the entry: 16.6, 0.3, 0.2, 0.6); frames 25 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.1, TextStringSimpleNode::measure 4.7, Compose:recompose 2.5, Constructing StaticLayout 1.3, AndroidOwner:draw 1.3, Compose:applyChanges 0.9
## T8. Round 8: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r8-1: worst 20.9 ms CPU (rows composed in it 0); frames >16 5, >25 0, >30 0 of 55 (10 with >= 3 ms); entry frame 9.2 + next 0.2 (from the entry: 9.2, 0.2, 0.5, 0.4); frames 176 ms, main thread 133 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.3, Compose:recompose 3.5, TextStringSimpleNode::measure 3.5, AndroidOwner:draw 2.2, Constructing StaticLayout 2.0, Compose:applyChanges 1.9
  after type 'приказ' (x): 250 results
M clear@x@r8-1: worst 18.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 18.5 + next 0.7 (from the entry: 18.5, 0.7, 0.5, 0.5); frames 27 ms, main thread 38 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.6, Compose:recompose 4.4, TextStringSimpleNode::measure 2.4, Compose:applyChanges 2.0, Constructing StaticLayout 1.6, AndroidOwner:draw 1.4
M type@x@r8-2: worst 30.1 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 43 (5 with >= 3 ms); entry frame 12.7 + next 0.4 (from the entry: 12.7, 0.4, 0.5, 0.4); frames 115 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.2, Compose:applyChanges 6.0, AndroidOwner:draw 5.2, Compose:recompose 3.2, TextStringSimpleNode::measure 2.9, Constructing StaticLayout 1.4
  after type 'любов' (x): 196 results
M clear@x@r8-2: worst 17.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 17.2 + next 0.5 (from the entry: 17.2, 0.5, 0.4, 0.5); frames 29 ms, main thread 38 ms; marks 
  worst frame self: AndroidOwner:draw 5.3, Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.9, Constructing StaticLayout 1.5
M type@x@r8-3: worst 13.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 47 (9 with >= 3 ms); entry frame 10.7 + next 0.4 (from the entry: 10.7, 0.4, 0.4, 0.4); frames 107 ms, main thread 84 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.7, TextStringSimpleNode::measure 2.7, Compose:applyChanges 1.6, AndroidOwner:draw 1.3, Constructing StaticLayout 1.1
  after type 'мария' (x): 44 results
M clear@x@r8-3: worst 19.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 19.0 + next 18.9 (from the entry: 19.0, 18.9, 0.6, 0.5); frames 49 ms, main thread 37 ms; marks 
  worst frame self: Compose:recompose 5.8, AndroidOwner:measureAndLayout 3.6, Compose:applyChanges 3.2, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 1.4, Constructing StaticLayout 1.4
M typef@x@r8: worst 3.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 55 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 43 ms, main thread 50 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 0.9, Compose:applyChanges 0.6, Compose:onForgotten 0.5
  after fast type (x):  results
M clearf@x@r8: worst 19.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 19.1 + next 0.3 (from the entry: 19.1, 0.3, 0.3, 0.4); frames 28 ms, main thread 35 ms; marks 
  worst frame self: Compose:recompose 4.5, Constructing StaticLayout 4.3, AndroidOwner:measureAndLayout 4.1, TextStringSimpleNode::measure 2.8, AndroidOwner:draw 1.7, Compose:applyChanges 1.0
M type@m@r8-1: worst 24.6 ms CPU (rows composed in it 0); frames >16 7, >25 0, >30 0 of 50 (16 with >= 3 ms); entry frame 24.6 + next 0.4 (from the entry: 24.6, 0.4, 0.4, 3.6); frames 200 ms, main thread 142 ms; marks  [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 7.0, Compose:recompose 6.1, TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 3.5, Compose:applyChanges 1.7, AndroidOwner:draw 1.7
  after type 'приказ' (m): 250 results
M clear@m@r8-1: worst 19.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 19.9 + next 0.5 (from the entry: 19.9, 0.5, 0.4, 0.5); frames 28 ms, main thread 35 ms; marks 
  worst frame self: TextStringSimpleNode::measure 6.3, AndroidOwner:measureAndLayout 4.4, Compose:recompose 2.9, Compose:applyChanges 2.3, AndroidOwner:draw 1.5, Constructing StaticLayout 1.5
M type@m@r8-2: worst 22.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 42 (12 with >= 3 ms); entry frame 13.9 + next 0.4 (from the entry: 13.9, 0.4, 0.5, 0.4); frames 106 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.4, Compose:recompose 3.8, TextStringSimpleNode::measure 2.8, Compose:applyChanges 2.1, AndroidOwner:draw 1.8, Constructing StaticLayout 1.4
  after type 'любов' (m): 196 results
M clear@m@r8-2: worst 18.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 18.7 + next 18.6 (from the entry: 18.7, 18.6, 0.6, 0.4); frames 52 ms, main thread 39 ms; marks 
  worst frame self: TextStringSimpleNode::measure 5.4, Compose:recompose 3.1, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 2.2, AndroidOwner:draw 1.7, Constructing StaticLayout 1.6
M type@m@r8-3: worst 14.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 47 (11 with >= 3 ms); entry frame 14.9 + next 0.3 (from the entry: 14.9, 0.3, 0.5, 0.4); frames 130 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: Marking thread roots 3.2, AndroidOwner:draw 2.3, Compose:recompose 2.1, TextStringSimpleNode::measure 2.0, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.3
  after type 'мария' (m): 44 results
M clear@m@r8-3: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 14.1 + next 14.0 (from the entry: 14.1, 14.0, 1.2, 1.1); frames 44 ms, main thread 35 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.7, Compose:recompose 2.4, AndroidOwner:draw 2.2, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.6
M typef@m@r8: worst 22.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 56 (6 with >= 3 ms); entry frame 22.7 + next 0.3 (from the entry: 22.7, 0.3, 0.2, 4.9); frames 80 ms, main thread 89 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 11.5, AndroidOwner:measureAndLayout 4.2, Recomposer:recompose 2.3, AndroidOwner:draw 1.1, Compose:onRemembered 0.8, Compose:applyChanges 0.7
  after fast type (m):  results
M clearf@m@r8: worst 23.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (1 with >= 3 ms); entry frame 23.5 + next 0.3 (from the entry: 23.5, 0.3, 0.4, 0.3); frames 33 ms, main thread 40 ms; marks 
  worst frame self: Compose:applyChanges 6.2, TextStringSimpleNode::measure 5.0, Constructing StaticLayout 4.4, AndroidOwner:measureAndLayout 3.0, Compose:recompose 2.4, AndroidOwner:draw 1.5
M type@base@r8-1: worst 23.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 41 (7 with >= 3 ms); entry frame 11.1 + next 1.0 (from the entry: 11.1, 1.0, 1.2, 1.0); frames 98 ms, main thread 81 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.1, Compose:recompose 5.0, AndroidOwner:draw 3.9, TextStringSimpleNode::measure 3.4, Compose:applyChanges 2.0, Constructing StaticLayout 1.7
  after type 'приказ' (base): 250 results
M clear@base@r8-1: worst 23.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 23.6 + next 0.4 (from the entry: 23.6, 0.4, 0.3, 0.6); frames 34 ms, main thread 40 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.4, Compose:recompose 5.2, Constructing StaticLayout 4.4, AndroidOwner:draw 3.6, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.8
M type@base@r8-2: worst 24.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 35 (5 with >= 3 ms); entry frame 11.5 + next 0.3 (from the entry: 11.5, 0.3, 0.4, 0.3); frames 93 ms, main thread 78 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.3, Compose:recompose 5.0, AndroidOwner:draw 5.0, AndroidOwner:measureAndLayout 3.4, Compose:applyChanges 2.1, Constructing StaticLayout 1.6
  after type 'любов' (base): 196 results
M clear@base@r8-2: worst 16.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 24 (5 with >= 3 ms); entry frame 16.6 + next 16.5 (from the entry: 16.6, 16.5, 1.5, 1.4); frames 64 ms, main thread 45 ms; marks 
  worst frame self: Compose:onForgotten 4.2, TextStringSimpleNode::measure 3.5, Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.8, AndroidOwner:draw 0.9
M type@base@r8-3: worst 37.0 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 39 (14 with >= 3 ms); entry frame 37.0 + next 0.5 (from the entry: 37.0, 0.5, 0.4, 2.7); frames 162 ms, main thread 125 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 13.2, AndroidOwner:measureAndLayout 8.5, TextStringSimpleNode::measure 4.7, TextLayout:initLayout 3.2, AndroidOwner:draw 2.8, Compose:recompose 2.4
  after type 'мария' (base): 44 results
M clear@base@r8-3: worst 26.8 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 21 (3 with >= 3 ms); entry frame 26.8 + next 26.7 (from the entry: 26.8, 26.7, 1.3, 1.2); frames 72 ms, main thread 49 ms; marks 
  worst frame self: Compose:recompose 5.8, Compose:applyChanges 5.4, TextStringSimpleNode::measure 5.2, AndroidOwner:measureAndLayout 4.6, AndroidOwner:draw 2.6, Constructing StaticLayout 1.5
M typef@base@r8: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (8 with >= 3 ms); entry frame 15.9 + next 15.8 (from the entry: 15.9, 15.8, 7.8, 7.7); frames 102 ms, main thread 83 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 4.4, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.3
  after fast type (base):  results
M clearf@base@r8: worst 14.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (2 with >= 3 ms); entry frame 14.4 + next 0.3 (from the entry: 14.4, 0.3, 0.5, 0.4); frames 24 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.2, Compose:recompose 2.5, TextStringSimpleNode::measure 1.9, AndroidOwner:draw 1.6, Constructing StaticLayout 1.5, Compose:applyChanges 1.0
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
type | base | 24 | 21.9 / 22.7 / 53.1 | 15.8 | 0.3 | 7 | 2 | 126 (103–144) | 100 (82–114) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 24 | 24.3 / 23.4 / 32.1 | 16.3 | 0.4 | 17 | 7 | 118 (96–161) | 97 (85–128) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | m | 24 | 19.5 / 22.1 / 42.7 | 14.5 | 0.4 | 15 | 5 | 136 (114–164) | 108 (94–128) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | base | 24 | 15.3 / 17.5 / 32.5 | 15.3 | 11.4 | 7 | 2 | 42 (31–62) | 37 (33–48) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 24 | 16.5 / 17.3 / 26.5 | 16.5 | 4.2 | 4 | 0 | 34 (27–50) | 37 (33–42) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | m | 24 | 16.0 / 17.5 / 31.9 | 15.2 | 13.4 | 4 | 2 | 44 (39–50) | 41 (36–48) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | base | 8 | 9.0 / 12.8 / 31.0 | 9.0 | 0.4 | 2 | 2 | 70 (53–100) | 67 (61–83) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 8 | 13.8 / 15.1 / 29.7 | 13.8 | 13.7 | 4 | 0 | 87 (54–117) | 73 (52–84) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | m | 8 | 11.2 / 12.1 / 22.7 | 11.2 | 4.8 | 0 | 0 | 80 (68–110) | 82 (73–86) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | base | 8 | 16.6 / 17.4 / 31.7 | 16.6 | 0.4 | 1 | 1 | 29 (23–30) | 35 (31–38) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 8 | 19.5 / 19.0 / 24.8 | 19.5 | 0.4 | 0 | 0 | 29 (24–33) | 37 (33–43) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | m | 8 | 19.5 / 18.1 / 24.4 | 19.5 | 0.4 | 0 | 0 | 32 (23–35) | 39 (34–45) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 34
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4096', '6369', '8070', '8605', '11031', '11504', '13855', '14336', '16748', '17218']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 30
   skipped-frames events=30 max=151 total=1948
== Davey: 72
   davey events=72 max=2837ms median=1020ms
== NativeLink: 10
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## zb33

```
part zb33; APK: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3801 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~WKRD4wR-5gmlozLcbS8iBg==/org.chyavorec.app-bUNFsu8i_qk0rB3lywpAVw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 2999 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~4vdSFVGdsNL2uIawuRrQSw==/org.chyavorec.app.b-TznV6dSltfXYor-AkNQGwQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /data/app/~~XBZyxbqmZcrLj0BAMwEhlw==/org.chyavorec.app.c-b7MKdDB-ttUgPe_Etq-CxA==/base.apk| x86_64: [status=verify] [reason=install]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 3070 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~XBZyxbqmZcrLj0BAMwEhlw==/org.chyavorec.app.c-b7MKdDB-ttUgPe_Etq-CxA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
## B1. Round 1: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r1-1: worst 40.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (6 with >= 3 ms); entry frame 40.5 + next 7.1 (from the entry: 40.5, 7.1, 2.6, 3.0); frames 72 ms, main thread 80 ms; marks 
  worst frame self: AndroidOwner:draw 9.1, Compose:recompose 8.6, AndroidOwner:measureAndLayout 7.0, TextStringSimpleNode::measure 5.5, TextLayout:initLayout 4.5, Recomposer:recompose 2.4
M book-back@base@r1-2: worst 19.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 19.8 + next 5.4 (from the entry: 19.8, 5.4, 2.1, 2.9); frames 43 ms, main thread 50 ms; marks 
  worst frame self: Compose:recompose 5.7, AndroidOwner:measureAndLayout 5.4, Compose:applyChanges 2.4, AndroidOwner:draw 2.3, TextStringSimpleNode::measure 1.5, TextLayout:initLayout 1.4
M book-back@base@r1-3: worst 32.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (5 with >= 3 ms); entry frame 32.5 + next 4.3 (from the entry: 32.5, 4.3, 2.1, 2.5); frames 58 ms, main thread 65 ms; marks 
  worst frame self: Compose:recompose 9.4, AndroidOwner:measureAndLayout 6.4, Compose:onRemembered 5.9, TextStringSimpleNode::measure 4.3, Compose:applyChanges 2.2, AndroidOwner:draw 2.1
M book-back@m@r1-1: worst 36.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (7 with >= 3 ms); entry frame 36.2 + next 11.1 (from the entry: 36.2, 11.1, 6.8, 9.0); frames 79 ms, main thread 87 ms; marks 
  worst frame self: Compose:recompose 13.3, AndroidOwner:measureAndLayout 12.1, AndroidOwner:draw 5.4, Compose:applyChanges 2.5, TextStringSimpleNode::measure 0.9, TextLayout:initLayout 0.7
M book-back@m@r1-2: worst 13.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 13.3 + next 10.2 (from the entry: 13.3, 10.2, 13.0, 3.1); frames 57 ms, main thread 70 ms; marks 
  worst frame self: Compose:recompose 4.6, AndroidOwner:measureAndLayout 3.6, AndroidOwner:draw 1.6, Compose:applyChanges 1.4, TextLayout:initLayout 0.6
M book-back@m@r1-3: worst 22.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (8 with >= 3 ms); entry frame 22.1 + next 8.8 (from the entry: 22.1, 8.8, 13.3, 6.3); frames 73 ms, main thread 82 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.7, Compose:recompose 5.5, AndroidOwner:draw 4.8, Compose:applyChanges 1.7, TextLayout:initLayout 0.7, TextStringSimpleNode::measure 0.5
M book-back@x@r1-1: worst 23.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 23.2 + next 6.9 (from the entry: 23.2, 6.9, 14.2, 3.5); frames 62 ms, main thread 72 ms; marks 
  worst frame self: Compose:recompose 10.1, AndroidOwner:measureAndLayout 8.7, Compose:applyChanges 1.3, AndroidOwner:draw 1.2, TextLayout:initLayout 0.6
M book-back@x@r1-2: worst 22.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 22.3 + next 9.0 (from the entry: 22.3, 9.0, 17.3, 2.9); frames 61 ms, main thread 68 ms; marks 
  worst frame self: Compose:recompose 5.8, AndroidOwner:measureAndLayout 4.9, Compose:applyChanges 4.6, TextStringSimpleNode::measure 3.6, AndroidOwner:draw 1.6, TextLayout:initLayout 0.7
M book-back@x@r1-3: worst 26.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 11 (7 with >= 3 ms); entry frame 26.6 + next 8.9 (from the entry: 26.6, 8.9, 9.0, 5.9); frames 66 ms, main thread 78 ms; marks 
  worst frame self: Compose:recompose 7.9, AndroidOwner:measureAndLayout 7.7, Compose:applyChanges 4.6, TextStringSimpleNode::measure 2.5, AndroidOwner:draw 2.2, TextLayout:initLayout 0.7
## B2. Round 2: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r2-1: worst 22.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 22.9 + next 9.3 (from the entry: 22.9, 9.3, 17.3, 5.9); frames 75 ms, main thread 82 ms; marks 
  worst frame self: Compose:recompose 8.2, TextLayout:initLayout 6.7, AndroidOwner:measureAndLayout 3.5, Compose:applyChanges 1.6, AndroidOwner:draw 1.6
M book-back@x@r2-2: worst 25.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (8 with >= 3 ms); entry frame 25.2 + next 8.6 (from the entry: 25.2, 8.6, 12.3, 6.9); frames 73 ms, main thread 80 ms; marks 
  worst frame self: Compose:recompose 10.0, AndroidOwner:measureAndLayout 7.1, AndroidOwner:draw 4.7, Compose:applyChanges 1.3, TextLayout:initLayout 0.6
M book-back@x@r2-3: worst 29.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 29.7 + next 6.7 (from the entry: 29.7, 6.7, 6.5, 3.8); frames 61 ms, main thread 69 ms; marks 
  worst frame self: Compose:applyChanges 7.8, TextStringSimpleNode::measure 6.6, Recomposer:recompose 4.7, Compose:recompose 4.4, AndroidOwner:measureAndLayout 3.5, AndroidOwner:draw 1.3
M book-back@m@r2-1: worst 21.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 21.9 + next 7.6 (from the entry: 21.9, 7.6, 12.1, 5.8); frames 63 ms, main thread 70 ms; marks 
  worst frame self: Compose:recompose 8.1, AndroidOwner:draw 5.3, AndroidOwner:measureAndLayout 5.0, Compose:applyChanges 1.7, TextLayout:initLayout 0.5
M book-back@m@r2-2: worst 15.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 15.0 + next 7.9 (from the entry: 15.0, 7.9, 13.1, 5.1); frames 56 ms, main thread 64 ms; marks 
  worst frame self: Compose:recompose 4.1, AndroidOwner:measureAndLayout 4.0, AndroidOwner:draw 3.6, Compose:applyChanges 1.4, TextLayout:initLayout 0.6, TextStringSimpleNode::measure 0.5
M book-back@m@r2-3: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 13.3 + next 15.9 (from the entry: 13.3, 15.9, 7.2, 3.3); frames 52 ms, main thread 60 ms; marks 
  worst frame self: Compose:recompose 6.7, TextLayout:initLayout 3.4, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.3, Compose:applyChanges 0.8, TextStringSimpleNode::measure 0.6
M book-back@base@r2-1: worst 22.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (4 with >= 3 ms); entry frame 22.1 + next 2.9 (from the entry: 22.1, 2.9, 5.2, 2.2); frames 43 ms, main thread 51 ms; marks 
  worst frame self: Compose:recompose 6.5, AndroidOwner:measureAndLayout 6.0, AndroidOwner:draw 2.5, Compose:applyChanges 2.2, TextLayout:initLayout 1.5, TextStringSimpleNode::measure 1.4
M book-back@base@r2-2: worst 28.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (5 with >= 3 ms); entry frame 28.4 + next 4.8 (from the entry: 28.4, 4.8, 3.0, 3.1); frames 50 ms, main thread 57 ms; marks 
  worst frame self: TextLayout:initLayout 7.8, Compose:recompose 5.9, AndroidOwner:measureAndLayout 4.7, TextStringSimpleNode::measure 4.1, Compose:applyChanges 2.9, AndroidOwner:draw 1.9
M book-back@base@r2-3: worst 19.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (6 with >= 3 ms); entry frame 19.0 + next 3.5 (from the entry: 19.0, 3.5, 2.6, 4.8); frames 49 ms, main thread 56 ms; marks 
  worst frame self: Compose:recompose 5.7, AndroidOwner:measureAndLayout 5.2, AndroidOwner:draw 2.8, Compose:applyChanges 1.9, TextLayout:initLayout 1.2, TextStringSimpleNode::measure 1.2
## B3. Round 3: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r3-1: worst 27.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (5 with >= 3 ms); entry frame 27.4 + next 5.3 (from the entry: 27.4, 5.3, 2.7, 5.5); frames 51 ms, main thread 60 ms; marks 
  worst frame self: Compose:recompose 10.5, AndroidOwner:measureAndLayout 6.5, TextStringSimpleNode::measure 3.4, Compose:applyChanges 2.4, AndroidOwner:draw 1.7, TextLayout:initLayout 1.5
M book-back@base@r3-2: worst 29.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (5 with >= 3 ms); entry frame 29.3 + next 6.4 (from the entry: 29.3, 6.4, 2.9, 2.5); frames 61 ms, main thread 68 ms; marks 
  worst frame self: Compose:recompose 10.1, AndroidOwner:measureAndLayout 8.9, Compose:applyChanges 4.5, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.3
M book-back@base@r3-3: worst 26.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (5 with >= 3 ms); entry frame 26.4 + next 2.2 (from the entry: 26.4, 2.2, 3.4, 2.7); frames 54 ms, main thread 61 ms; marks 
  worst frame self: Compose:recompose 10.4, AndroidOwner:measureAndLayout 5.2, TextLayout:initLayout 3.2, Compose:applyChanges 3.0, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.4
M book-back@m@r3-1: worst 25.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (6 with >= 3 ms); entry frame 25.8 + next 6.9 (from the entry: 25.8, 6.9, 14.7, 6.0); frames 65 ms, main thread 74 ms; marks 
  worst frame self: Compose:recompose 9.2, AndroidOwner:measureAndLayout 5.7, Compose:applyChanges 3.7, Recomposer:recompose 3.1, AndroidOwner:draw 1.4, TextLayout:initLayout 0.7
M book-back@m@r3-2: worst 23.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 23.7 + next 8.1 (from the entry: 23.7, 8.1, 7.5, 3.1); frames 56 ms, main thread 63 ms; marks 
  worst frame self: Compose:recompose 6.6, TextStringSimpleNode::measure 4.7, Compose:applyChanges 4.7, AndroidOwner:measureAndLayout 4.5, AndroidOwner:draw 1.5, TextLayout:initLayout 0.6
M book-back@m@r3-3: worst 16.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 14.4 + next 8.4 (from the entry: 14.4, 8.4, 16.6, 3.7); frames 59 ms, main thread 66 ms; marks 
  worst frame self: Compose:recompose 5.0, AndroidOwner:draw 4.1, TextStringSimpleNode::measure 3.5, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 0.6, TextLayout:initLayout 0.5
M book-back@x@r3-1: worst 23.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 23.2 + next 7.2 (from the entry: 23.2, 7.2, 23.3, 3.2); frames 73 ms, main thread 84 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.9, AndroidOwner:draw 5.9, Compose:recompose 4.7, TextLayout:initLayout 3.4, TextStringSimpleNode::measure 0.8, Compose:applyChanges 0.6
M book-back@x@r3-2: worst 20.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 20.6 + next 8.9 (from the entry: 20.6, 8.9, 19.4, 3.1); frames 69 ms, main thread 77 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.2, Compose:recompose 5.0, Compose:applyChanges 4.6, AndroidOwner:draw 1.6, TextLayout:initLayout 0.6
M book-back@x@r3-3: worst 22.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (8 with >= 3 ms); entry frame 22.1 + next 5.9 (from the entry: 22.1, 5.9, 11.6, 3.8); frames 65 ms, main thread 73 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.8, AndroidOwner:draw 4.6, Compose:recompose 4.6, Compose:applyChanges 3.7, TextLayout:initLayout 0.6
## B4. Round 4: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r4-1: worst 24.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 10 (6 with >= 3 ms); entry frame 24.5 + next 17.2 (from the entry: 24.5, 17.2, 9.7, 5.3); frames 67 ms, main thread 76 ms; marks 
  worst frame self: Compose:recompose 8.6, Compose:applyChanges 6.1, AndroidOwner:measureAndLayout 6.0, AndroidOwner:draw 1.5, TextLayout:initLayout 0.6
M book-back@x@r4-2: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 15.9 + next 14.3 (from the entry: 15.9, 14.3, 11.0, 5.0); frames 61 ms, main thread 71 ms; marks 
  worst frame self: Compose:recompose 7.5, AndroidOwner:measureAndLayout 3.5, AndroidOwner:draw 1.5, Compose:applyChanges 1.3, TextLayout:initLayout 0.6, TextStringSimpleNode::measure 0.5
M book-back@x@r4-3: worst 17.6 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 16.2 + next 6.3 (from the entry: 16.2, 6.3, 17.6, 6.0); frames 63 ms, main thread 72 ms; marks 
  worst frame self: TextStringSimpleNode::measure 5.7, Compose:applyChanges 3.7, Record View#draw() 2.1, AndroidOwner:measureAndLayout 1.8, Compose:recompose 1.5, AndroidOwner:draw 1.2
M book-back@m@r4-1: worst 17.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 10 (8 with >= 3 ms); entry frame 17.7 + next 9.7 (from the entry: 17.7, 9.7, 16.7, 6.6); frames 70 ms, main thread 77 ms; marks 
  worst frame self: Compose:recompose 4.4, AndroidOwner:measureAndLayout 3.6, AndroidOwner:draw 3.6, TextAnnotatedStringNode:measure 3.2, Compose:applyChanges 1.2, TextLayout:initLayout 0.5
M book-back@m@r4-2: worst 27.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 27.4 + next 9.0 (from the entry: 27.4, 9.0, 9.4, 8.9); frames 67 ms, main thread 78 ms; marks 
  worst frame self: Compose:recompose 10.7, AndroidOwner:measureAndLayout 6.9, TextStringSimpleNode::measure 4.1, Compose:applyChanges 1.7, AndroidOwner:draw 1.4, TextLayout:initLayout 1.0
M book-back@m@r4-3: worst 16.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 13.2 + next 7.0 (from the entry: 13.2, 7.0, 16.3, 2.9); frames 56 ms, main thread 64 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.0, TextLayout:initLayout 3.7, Compose:applyChanges 2.7, Compose:recompose 1.8, AndroidOwner:draw 1.4, TextStringSimpleNode::measure 0.6
M book-back@base@r4-1: worst 40.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (5 with >= 3 ms); entry frame 40.8 + next 4.5 (from the entry: 40.8, 4.5, 2.2, 5.9); frames 65 ms, main thread 75 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 13.4, Compose:recompose 9.4, TextStringSimpleNode::measure 4.7, Record View#draw() 4.2, AndroidOwner:draw 3.4, Compose:applyChanges 1.9
M book-back@base@r4-2: worst 22.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 22.1 + next 3.4 (from the entry: 22.1, 3.4, 5.0, 2.5); frames 48 ms, main thread 58 ms; marks 
  worst frame self: Compose:recompose 8.3, AndroidOwner:measureAndLayout 5.7, AndroidOwner:draw 2.3, Compose:applyChanges 2.1, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.2
M book-back@base@r4-3: worst 40.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (6 with >= 3 ms); entry frame 40.9 + next 4.0 (from the entry: 40.9, 4.0, 4.8, 2.1); frames 66 ms, main thread 74 ms; marks 
  worst frame self: Compose:recompose 14.9, AndroidOwner:measureAndLayout 9.9, TextLayout:initLayout 4.8, Compose:applyChanges 3.2, AndroidOwner:draw 3.1, TextStringSimpleNode::measure 2.1
## B5. Round 5: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r5-1: worst 28.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 28.2 + next 3.5 (from the entry: 28.2, 3.5, 3.2, 4.3); frames 55 ms, main thread 62 ms; marks 
  worst frame self: Run checkpoint function 7.5, Compose:recompose 6.9, AndroidOwner:measureAndLayout 5.7, AndroidOwner:draw 2.1, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.6
M book-back@base@r5-2: worst 24.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (8 with >= 3 ms); entry frame 24.0 + next 3.3 (from the entry: 24.0, 3.3, 8.4, 9.1); frames 60 ms, main thread 67 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.9, Compose:recompose 5.3, AndroidOwner:draw 5.2, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.4, TextLayout:initLayout 1.4
M book-back@base@r5-3: worst 27.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (6 with >= 3 ms); entry frame 27.5 + next 3.3 (from the entry: 27.5, 3.3, 5.9, 2.5); frames 54 ms, main thread 61 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.9, Compose:recompose 5.6, TextStringSimpleNode::measure 4.3, Compose:onRemembered 3.4, TextAnnotatedStringNode:measure 2.6, AndroidOwner:draw 2.0
M book-back@m@r5-1: worst 17.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 17.3 + next 8.8 (from the entry: 17.3, 8.8, 17.7, 5.3); frames 65 ms, main thread 73 ms; marks 
  worst frame self: Compose:recompose 6.1, AndroidOwner:measureAndLayout 4.6, Recomposer:recompose 3.8, AndroidOwner:draw 1.0, Compose:applyChanges 0.6, TextLayout:initLayout 0.5
M book-back@m@r5-2: worst 15.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 15.2 + next 8.0 (from the entry: 15.2, 8.0, 12.1, 5.8); frames 58 ms, main thread 65 ms; marks 
  worst frame self: Compose:recompose 4.4, AndroidOwner:measureAndLayout 4.0, Compose:applyChanges 2.4, TextLayout:initLayout 1.5, AndroidOwner:draw 1.5
M book-back@m@r5-3: worst 22.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 22.4 + next 14.1 (from the entry: 22.4, 14.1, 14.4, 5.8); frames 74 ms, main thread 82 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.1, Compose:recompose 5.1, AndroidOwner:draw 4.7, Compose:applyChanges 3.3, TextLayout:initLayout 0.6, TextStringSimpleNode::measure 0.5
M book-back@x@r5-1: worst 22.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 22.0 + next 12.7 (from the entry: 22.0, 12.7, 8.3, 5.9); frames 65 ms, main thread 74 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.8, Compose:recompose 7.6, AndroidOwner:draw 2.6, Compose:applyChanges 1.3, TextLayout:initLayout 1.2, TextStringSimpleNode::measure 0.5
M book-back@x@r5-2: worst 14.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 14.7 + next 8.8 (from the entry: 14.7, 8.8, 14.5, 5.9); frames 59 ms, main thread 66 ms; marks 
  worst frame self: Compose:recompose 4.2, Compose:applyChanges 3.8, AndroidOwner:measureAndLayout 3.3, AndroidOwner:draw 1.5, TextLayout:initLayout 0.6
M book-back@x@r5-3: worst 21.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (6 with >= 3 ms); entry frame 21.0 + next 6.8 (from the entry: 21.0, 6.8, 7.2, 2.7); frames 50 ms, main thread 57 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 11.3, Compose:recompose 4.8, Compose:applyChanges 1.4, AndroidOwner:draw 1.3, TextLayout:initLayout 0.7
## B6. Round 6: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r6-1: worst 29.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 29.6 + next 10.6 (from the entry: 29.6, 10.6, 15.3, 3.0); frames 75 ms, main thread 82 ms; marks 
  worst frame self: Compose:recompose 13.0, AndroidOwner:measureAndLayout 9.1, AndroidOwner:draw 2.2, Compose:applyChanges 1.8, Run checkpoint function 0.7, TextLayout:initLayout 0.6
M book-back@x@r6-2: worst 19.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 19.4 + next 8.4 (from the entry: 19.4, 8.4, 11.8, 3.4); frames 61 ms, main thread 71 ms; marks 
  worst frame self: Compose:recompose 7.5, AndroidOwner:measureAndLayout 3.8, computePalette 3.2, AndroidOwner:draw 1.5, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.6
M book-back@x@r6-3: worst 25.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 10 (5 with >= 3 ms); entry frame 25.0 + next 9.9 (from the entry: 25.0, 9.9, 14.1, 2.3); frames 65 ms, main thread 72 ms; marks 
  worst frame self: Compose:recompose 10.6, AndroidOwner:measureAndLayout 8.8, AndroidOwner:draw 2.2, Compose:applyChanges 1.3, TextLayout:initLayout 0.7
M book-back@m@r6-1: worst 25.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (8 with >= 3 ms); entry frame 25.3 + next 8.0 (from the entry: 25.3, 8.0, 14.5, 3.1); frames 68 ms, main thread 75 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.3, Compose:applyChanges 7.4, Compose:recompose 4.9, AndroidOwner:draw 1.5, TextLayout:initLayout 0.6
M book-back@m@r6-2: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 10 (7 with >= 3 ms); entry frame 12.8 + next 8.0 (from the entry: 12.8, 8.0, 12.5, 5.0); frames 57 ms, main thread 68 ms; marks 
  worst frame self: Compose:recompose 4.2, AndroidOwner:measureAndLayout 3.8, AndroidOwner:draw 1.6, Compose:applyChanges 1.3, TextLayout:initLayout 0.6
M book-back@m@r6-3: worst 26.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 9 (7 with >= 3 ms); entry frame 26.0 + next 8.4 (from the entry: 26.0, 8.4, 7.2, 8.4); frames 65 ms, main thread 76 ms; marks 
  worst frame self: Compose:recompose 12.1, AndroidOwner:measureAndLayout 7.0, AndroidOwner:draw 3.3, Compose:applyChanges 1.4, TextLayout:initLayout 0.6, TextStringSimpleNode::measure 0.6
M book-back@base@r6-1: worst 38.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 9 (8 with >= 3 ms); entry frame 38.6 + next 3.7 (from the entry: 38.6, 3.7, 9.2, 8.7); frames 80 ms, main thread 87 ms; marks 
  worst frame self: Compose:recompose 14.0, AndroidOwner:measureAndLayout 13.4, Compose:applyChanges 4.9, AndroidOwner:draw 2.1, TextLayout:initLayout 1.4, TextStringSimpleNode::measure 1.4
M book-back@base@r6-2: worst 22.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 9 (7 with >= 3 ms); entry frame 22.2 + next 5.5 (from the entry: 22.2, 5.5, 8.5, 4.8); frames 57 ms, main thread 65 ms; marks 
  worst frame self: Compose:recompose 6.2, AndroidOwner:measureAndLayout 5.5, Compose:onRemembered 2.6, AndroidOwner:draw 2.2, Compose:applyChanges 2.2, TextStringSimpleNode::measure 1.3
M book-back@base@r6-3: worst 45.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 10 (6 with >= 3 ms); entry frame 45.3 + next 5.0 (from the entry: 45.3, 5.0, 2.3, 3.2); frames 76 ms, main thread 84 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 14.6, AndroidOwner:draw 12.5, Compose:recompose 10.1, TextLayout:initLayout 2.3, Compose:applyChanges 2.2, TextStringSimpleNode::measure 1.4
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
book-back | base | 18 | 27.9 / 29.7 / 45.3 | 27.9 | 4.2 | 12 | 6 | 56 (50–65) | 63 (58–74) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
book-back | x | 18 | 22.6 / 22.5 / 29.7 | 22.6 | 8.9 | 4 | 0 | 65 (61–70) | 73 (70–78) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
book-back | m | 18 | 19.8 / 20.6 / 36.2 | 19.8 | 8.4 | 5 | 1 | 64 (57–69) | 72 (65–78) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 21
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5543', '8408', '10006', '10412', '12485', '12917', '14861', '15251']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 32
   skipped-frames events=32 max=91 total=1656
== Davey: 45
   davey events=45 max=2300ms median=1090ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'FATAL': 2} → crashes.txt
```

## zb36x

```
part zb36x; APK: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
base APK: 1.2.43 5a14578 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4682814 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.43 16f6334 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4702662 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  INTEL(R) XEON(R) PLATINUM 8573C
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 5005 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~IQbgjEXH74k_YXIAOdlUPQ==/org.chyavorec.app-S_kYjX1sLp7sV58zvElWKw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~uVWf-iRUlUIFxqbCPsVD1w==/org.chyavorec.app.b-6FO0JDC3k36TAOEE3tEN8Q==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3224 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~uVWf-iRUlUIFxqbCPsVD1w==/org.chyavorec.app.b-6FO0JDC3k36TAOEE3tEN8Q==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~k2E6nPZ8r547FcN_5uI_3g==/org.chyavorec.app.c-4F5j6k6nw9wj4AE8LjUMgQ==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.43 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 3583 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~k2E6nPZ8r547FcN_5uI_3g==/org.chyavorec.app.c-4F5j6k6nw9wj4AE8LjUMgQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]|
## B1. Round 1: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r1-1: worst 31.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (10 with >= 3 ms); entry frame 8.2 + next 31.0 (from the entry: 8.2, 31.0, 5.9, 5.7); frames 97 ms, main thread 87 ms; marks 
  worst frame self: Compose:recompose 8.7, AndroidOwner:measureAndLayout 7.5, AndroidOwner:draw 3.7, Compose:applyChanges 3.0, TextStringSimpleNode::measure 2.9, Constructing StaticLayout 2.3
M book-back@base@r1-2: worst 34.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 34.9 + next 11.6 (from the entry: 34.9, 11.6, 11.6, 3.3); frames 105 ms, main thread 86 ms; marks 
  worst frame self: Compose:recompose 9.0, AndroidOwner:measureAndLayout 8.5, Compose:applyChanges 4.7, AndroidOwner:draw 3.5, TextStringSimpleNode::measure 2.8, Constructing StaticLayout 2.7
M book-back@base@r1-3: worst 29.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (11 with >= 3 ms); entry frame 29.8 + next 4.4 (from the entry: 29.8, 4.4, 3.6, 3.6); frames 104 ms, main thread 86 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.0, Compose:recompose 6.9, AndroidOwner:draw 5.6, TextStringSimpleNode::measure 2.8, Compose:applyChanges 2.6, Constructing StaticLayout 2.3
M book-back@m@r1-1: worst 30.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 30.9 + next 9.9 (from the entry: 30.9, 9.9, 9.8, 15.8); frames 116 ms, main thread 92 ms; marks 
  worst frame self: Compose:recompose 10.0, AndroidOwner:measureAndLayout 9.8, AndroidOwner:draw 5.0, Compose:applyChanges 1.7, Constructing StaticLayout 1.1, TextStringSimpleNode::measure 0.9
M book-back@m@r1-2: worst 50.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (12 with >= 3 ms); entry frame 50.5 + next 10.9 (from the entry: 50.5, 10.9, 10.9, 8.0); frames 136 ms, main thread 110 ms; marks 
  worst frame self: Compose:recompose 11.2, AndroidOwner:measureAndLayout 8.9, Compose:applyChanges 6.4, AndroidOwner:draw 6.3, Constructing StaticLayout 5.3, TextStringSimpleNode::measure 4.0
M book-back@m@r1-3: worst 24.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (12 with >= 3 ms); entry frame 24.6 + next 15.2 (from the entry: 24.6, 15.2, 15.1, 9.7); frames 112 ms, main thread 86 ms; marks 
  worst frame self: Compose:recompose 7.7, AndroidOwner:measureAndLayout 6.1, Compose:applyChanges 2.5, AndroidOwner:draw 2.5, TextStringSimpleNode::measure 1.8, Constructing StaticLayout 1.4
M book-back@x@r1-1: worst 22.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 22.7 + next 9.5 (from the entry: 22.7, 9.5, 9.4, 9.9); frames 96 ms, main thread 87 ms; marks 
  worst frame self: Compose:recompose 5.7, AndroidOwner:measureAndLayout 5.2, TextStringSimpleNode::measure 5.0, AndroidOwner:draw 2.1, Compose:applyChanges 1.7, Constructing StaticLayout 1.1
M book-back@x@r1-2: worst 18.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 18.6 + next 14.8 (from the entry: 18.6, 14.8, 8.9, 8.8); frames 96 ms, main thread 82 ms; marks 
  worst frame self: Compose:recompose 5.8, AndroidOwner:measureAndLayout 4.7, AndroidOwner:draw 2.3, Compose:applyChanges 1.8, Constructing StaticLayout 1.1, TextStringSimpleNode::measure 0.9
M book-back@x@r1-3: worst 26.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 16 (12 with >= 3 ms); entry frame 26.5 + next 13.6 (from the entry: 26.5, 13.6, 13.6, 9.7); frames 120 ms, main thread 90 ms; marks 
  worst frame self: Compose:recompose 7.6, AndroidOwner:measureAndLayout 6.1, Constructing StaticLayout 4.3, traversal 2.1, AndroidOwner:draw 2.0, Compose:applyChanges 1.7
## B2. Round 2: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r2-1: worst 25.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (11 with >= 3 ms); entry frame 25.5 + next 13.3 (from the entry: 25.5, 13.3, 13.3, 9.1); frames 104 ms, main thread 86 ms; marks 
  worst frame self: Compose:recompose 6.9, AndroidOwner:measureAndLayout 6.2, Record View#draw() 3.2, AndroidOwner:draw 2.1, Compose:applyChanges 2.1, TextStringSimpleNode::measure 1.5
M book-back@x@r2-2: worst 37.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (11 with >= 3 ms); entry frame 37.5 + next 11.0 (from the entry: 37.5, 11.0, 10.9, 7.5); frames 108 ms, main thread 97 ms; marks 
  worst frame self: Compose:recompose 8.9, AndroidOwner:measureAndLayout 8.3, Compose:applyChanges 8.1, AndroidOwner:draw 7.0, Constructing StaticLayout 1.5, TextStringSimpleNode::measure 1.4
M book-back@x@r2-3: worst 34.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 34.4 + next 11.3 (from the entry: 34.4, 11.3, 11.3, 8.8); frames 117 ms, main thread 91 ms; marks 
  worst frame self: Compose:recompose 13.4, AndroidOwner:draw 8.9, AndroidOwner:measureAndLayout 5.1, Constructing StaticLayout 2.2, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.0
M book-back@m@r2-1: worst 36.5 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 17 (13 with >= 3 ms); entry frame 36.5 + next 18.2 (from the entry: 36.5, 18.2, 18.1, 10.5); frames 131 ms, main thread 107 ms; marks 
  worst frame self: TextStringSimpleNode::measure 11.2, Compose:recompose 8.3, AndroidOwner:measureAndLayout 5.8, Compose:applyChanges 4.7, AndroidOwner:draw 2.7, Constructing StaticLayout 1.5
M book-back@m@r2-2: worst 28.4 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 0 of 16 (12 with >= 3 ms); entry frame 28.4 + next 22.9 (from the entry: 28.4, 22.9, 22.8, 8.2); frames 137 ms, main thread 99 ms; marks 
  worst frame self: Compose:recompose 9.9, AndroidOwner:measureAndLayout 6.2, AndroidOwner:draw 5.4, Compose:applyChanges 2.4, Constructing StaticLayout 1.2, TextStringSimpleNode::measure 1.1
M book-back@m@r2-3: worst 36.6 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 18 (11 with >= 3 ms); entry frame 36.6 + next 10.4 (from the entry: 36.6, 10.4, 10.4, 10.1); frames 136 ms, main thread 105 ms; marks 
  worst frame self: Compose:recompose 12.5, AndroidOwner:draw 9.1, AndroidOwner:measureAndLayout 5.4, TextAnnotatedStringNode:measure 3.3, Compose:applyChanges 2.1, Constructing StaticLayout 1.4
M book-back@base@r2-1: worst 32.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (10 with >= 3 ms); entry frame 32.6 + next 5.5 (from the entry: 32.6, 5.5, 5.4, 2.8); frames 99 ms, main thread 82 ms; marks 
  worst frame self: Compose:recompose 10.7, AndroidOwner:measureAndLayout 6.7, AndroidOwner:draw 3.8, TextStringSimpleNode::measure 2.9, Compose:applyChanges 2.8, Constructing StaticLayout 2.2
M book-back@base@r2-2: worst 27.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (11 with >= 3 ms); entry frame 8.8 + next 27.3 (from the entry: 8.8, 27.3, 5.4, 3.4); frames 87 ms, main thread 78 ms; marks 
  worst frame self: Compose:recompose 7.1, AndroidOwner:measureAndLayout 6.9, AndroidOwner:draw 3.3, Compose:applyChanges 2.9, TextStringSimpleNode::measure 2.6, Constructing StaticLayout 2.1
M book-back@base@r2-3: worst 56.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (12 with >= 3 ms); entry frame 56.9 + next 7.1 (from the entry: 56.9, 7.1, 7.0, 3.1); frames 116 ms, main thread 108 ms; marks 
  worst frame self: Compose:recompose 15.6, Compose:applyChanges 12.0, AndroidOwner:measureAndLayout 8.5, AndroidOwner:draw 6.3, Constructing StaticLayout 6.2, TextStringSimpleNode::measure 4.5
## B3. Round 3: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r3-1: worst 74.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (9 with >= 3 ms); entry frame 74.4 + next 3.2 (from the entry: 74.4, 3.2, 3.1, 2.5); frames 115 ms, main thread 110 ms; marks 
  worst frame self: Compose:recompose 23.4, AndroidOwner:measureAndLayout 17.9, AndroidOwner:draw 7.6, Compose:applyChanges 6.6, Constructing StaticLayout 6.1, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppCli 3.7
M book-back@base@r3-2: worst 30.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (11 with >= 3 ms); entry frame 8.5 + next 30.3 (from the entry: 8.5, 30.3, 10.6, 10.6); frames 91 ms, main thread 79 ms; marks 
  worst frame self: Compose:recompose 7.4, AndroidOwner:measureAndLayout 7.4, AndroidOwner:draw 4.7, TextStringSimpleNode::measure 2.9, Compose:applyChanges 2.7, Constructing StaticLayout 2.3
M book-back@base@r3-3: worst 44.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 44.0 + next 9.3 (from the entry: 44.0, 9.3, 9.2, 3.3); frames 105 ms, main thread 90 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 12.1, Compose:recompose 11.7, AndroidOwner:draw 6.7, Constructing StaticLayout 5.1, TextStringSimpleNode::measure 3.3, Compose:applyChanges 2.6
M book-back@m@r3-1: worst 43.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (10 with >= 3 ms); entry frame 43.7 + next 10.5 (from the entry: 43.7, 10.5, 10.4, 12.5); frames 123 ms, main thread 109 ms; marks 
  worst frame self: Compose:recompose 15.1, TextAnnotatedStringNode:measure 10.1, AndroidOwner:measureAndLayout 7.7, AndroidOwner:draw 3.2, Compose:applyChanges 2.3, Constructing StaticLayout 1.7
M book-back@m@r3-2: worst 35.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (13 with >= 3 ms); entry frame 35.4 + next 12.9 (from the entry: 35.4, 12.9, 12.9, 7.9); frames 123 ms, main thread 104 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 12.9, Compose:recompose 10.1, Compose:applyChanges 5.7, AndroidOwner:draw 2.5, Constructing StaticLayout 1.1, TextStringSimpleNode::measure 1.0
M book-back@m@r3-3: worst 23.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (12 with >= 3 ms); entry frame 8.2 + next 23.1 (from the entry: 8.2, 23.1, 9.6, 9.6); frames 132 ms, main thread 94 ms; marks 
  worst frame self: Compose:recompose 8.0, AndroidOwner:measureAndLayout 5.7, AndroidOwner:draw 2.6, Compose:applyChanges 2.1, Constructing StaticLayout 1.4, TextStringSimpleNode::measure 1.0
M book-back@x@r3-1: worst 29.1 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (11 with >= 3 ms); entry frame 29.1 + next 11.1 (from the entry: 29.1, 11.1, 11.1, 9.0); frames 117 ms, main thread 95 ms; marks 
  worst frame self: Compose:recompose 10.2, AndroidOwner:measureAndLayout 6.2, TextStringSimpleNode::measure 4.0, AndroidOwner:draw 2.4, Compose:applyChanges 1.8, Constructing StaticLayout 1.4
M book-back@x@r3-2: worst 33.2 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 33.2 + next 18.4 (from the entry: 33.2, 18.4, 18.4, 8.3); frames 133 ms, main thread 98 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 15.0, Compose:recompose 7.4, AndroidOwner:draw 5.4, Compose:applyChanges 1.7, Constructing StaticLayout 1.0, TextStringSimpleNode::measure 0.9
M book-back@x@r3-3: worst 17.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 17.0 + next 8.2 (from the entry: 17.0, 8.2, 15.3, 15.1); frames 102 ms, main thread 81 ms; marks 
  worst frame self: Compose:recompose 5.0, AndroidOwner:measureAndLayout 4.4, AndroidOwner:draw 2.3, Compose:applyChanges 1.7, Constructing StaticLayout 1.1, TextStringSimpleNode::measure 0.9
## B4. Round 4: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r4-1: worst 35.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (11 with >= 3 ms); entry frame 35.4 + next 10.6 (from the entry: 35.4, 10.6, 10.5, 9.2); frames 104 ms, main thread 95 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 10.9, Compose:recompose 6.2, AndroidOwner:draw 5.4, Compose:applyChanges 4.8, TextStringSimpleNode::measure 4.1, TextLayout:initLayout 1.5
M book-back@x@r4-2: worst 25.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 15 (13 with >= 3 ms); entry frame 25.4 + next 14.9 (from the entry: 25.4, 14.9, 14.9, 14.9); frames 131 ms, main thread 102 ms; marks 
  worst frame self: Compose:recompose 10.6, AndroidOwner:measureAndLayout 5.5, AndroidOwner:draw 2.4, Compose:applyChanges 2.1, TextStringSimpleNode::measure 1.5, Constructing StaticLayout 1.2
M book-back@x@r4-3: worst 31.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (12 with >= 3 ms); entry frame 31.5 + next 12.2 (from the entry: 31.5, 12.2, 12.1, 10.0); frames 126 ms, main thread 94 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 12.7, Compose:recompose 7.7, AndroidOwner:draw 5.6, Compose:applyChanges 1.6, Constructing StaticLayout 1.2, TextStringSimpleNode::measure 0.9
M book-back@m@r4-1: worst 36.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (11 with >= 3 ms); entry frame 36.6 + next 14.8 (from the entry: 36.6, 14.8, 14.8, 10.2); frames 118 ms, main thread 99 ms; marks 
  worst frame self: Compose:recompose 17.7, AndroidOwner:measureAndLayout 6.5, TextStringSimpleNode::measure 3.8, AndroidOwner:draw 3.1, Compose:applyChanges 2.1, Constructing StaticLayout 1.1
M book-back@m@r4-2: worst 38.3 ms CPU (rows composed in it 0); frames >16 3, >25 3, >30 3 of 16 (12 with >= 3 ms); entry frame 38.3 + next 35.8 (from the entry: 38.3, 35.8, 35.8, 8.0); frames 168 ms, main thread 136 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 12.2, Compose:recompose 8.9, Constructing StaticLayout 7.2, AndroidOwner:draw 5.0, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.1
M book-back@m@r4-3: worst 36.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (14 with >= 3 ms); entry frame 36.3 + next 10.3 (from the entry: 36.3, 10.3, 10.3, 14.5); frames 130 ms, main thread 103 ms; marks 
  worst frame self: Compose:recompose 11.9, AndroidOwner:draw 9.2, AndroidOwner:measureAndLayout 5.6, Compose:applyChanges 3.9, Constructing StaticLayout 1.8, TextStringSimpleNode::measure 1.5
M book-back@base@r4-1: worst 50.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (10 with >= 3 ms); entry frame 50.8 + next 5.3 (from the entry: 50.8, 5.3, 5.3, 2.5); frames 111 ms, main thread 98 ms; marks 
  worst frame self: Compose:recompose 18.8, AndroidOwner:measureAndLayout 11.9, Compose:applyChanges 7.7, AndroidOwner:draw 3.8, TextStringSimpleNode::measure 2.9, Constructing StaticLayout 2.4
M book-back@base@r4-2: worst 36.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (10 with >= 3 ms); entry frame 36.6 + next 3.9 (from the entry: 36.6, 3.9, 3.8, 3.3); frames 82 ms, main thread 79 ms; marks 
  worst frame self: Compose:recompose 15.4, AndroidOwner:measureAndLayout 6.8, TextStringSimpleNode::measure 3.3, AndroidOwner:draw 3.3, Compose:applyChanges 2.6, Constructing StaticLayout 2.6
M book-back@base@r4-3: worst 44.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (12 with >= 3 ms); entry frame 44.5 + next 4.6 (from the entry: 44.5, 4.6, 4.5, 3.7); frames 114 ms, main thread 99 ms; marks 
  worst frame self: Compose:recompose 14.7, AndroidOwner:measureAndLayout 10.0, AndroidOwner:draw 5.9, TextAnnotatedStringNode:measure 3.3, TextStringSimpleNode::measure 2.7, Compose:applyChanges 2.7
## B5. Round 5: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@base@r5-1: worst 30.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (10 with >= 3 ms); entry frame 30.7 + next 5.6 (from the entry: 30.7, 5.6, 5.5, 2.6); frames 88 ms, main thread 78 ms; marks 
  worst frame self: Compose:recompose 8.3, AndroidOwner:measureAndLayout 7.3, AndroidOwner:draw 3.5, TextStringSimpleNode::measure 3.1, Compose:applyChanges 3.0, Constructing StaticLayout 2.3
M book-back@base@r5-2: worst 46.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (12 with >= 3 ms); entry frame 46.2 + next 4.3 (from the entry: 46.2, 4.3, 4.3, 4.2); frames 111 ms, main thread 93 ms; marks 
  worst frame self: Compose:recompose 12.1, Compose:applyChanges 9.2, AndroidOwner:measureAndLayout 7.8, AndroidOwner:draw 7.0, Constructing StaticLayout 2.9, TextStringSimpleNode::measure 2.9
M book-back@base@r5-3: worst 34.8 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 18 (12 with >= 3 ms); entry frame 34.8 + next 3.6 (from the entry: 34.8, 3.6, 3.5, 6.9); frames 92 ms, main thread 78 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.1, Compose:recompose 6.7, Compose:applyChanges 5.7, Compose:sideeffects 3.1, AndroidOwner:draw 3.0, TextStringSimpleNode::measure 2.6
M book-back@m@r5-1: worst 31.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (11 with >= 3 ms); entry frame 31.5 + next 10.7 (from the entry: 31.5, 10.7, 10.6, 9.2); frames 109 ms, main thread 97 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.6, Compose:recompose 7.5, AndroidOwner:draw 5.8, Compose:applyChanges 4.8, Constructing StaticLayout 1.1, TextStringSimpleNode::measure 0.9
M book-back@m@r5-2: worst 26.7 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (15 with >= 3 ms); entry frame 26.7 + next 12.5 (from the entry: 26.7, 12.5, 12.5, 7.6); frames 118 ms, main thread 96 ms; marks 
  worst frame self: Compose:recompose 9.3, Compose:applyChanges 5.6, AndroidOwner:measureAndLayout 4.9, AndroidOwner:draw 2.2, Constructing StaticLayout 1.2, TextStringSimpleNode::measure 1.1
M book-back@m@r5-3: worst 21.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 17 (11 with >= 3 ms); entry frame 17.8 + next 21.7 (from the entry: 17.8, 21.7, 10.2, 10.1); frames 99 ms, main thread 87 ms; marks 
  worst frame self: TextStringSimpleNode::measure 7.3, AndroidOwner:draw 4.5, Compose:recompose 4.2, AndroidOwner:measureAndLayout 2.1, Compose:applyChanges 1.1, Recomposer:recompose 0.7
M book-back@x@r5-1: worst 25.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (11 with >= 3 ms); entry frame 25.2 + next 11.7 (from the entry: 25.2, 11.7, 11.7, 9.2); frames 107 ms, main thread 87 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.9, Compose:recompose 6.4, Constructing StaticLayout 3.9, AndroidOwner:draw 3.3, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.0
M book-back@x@r5-2: worst 41.0 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 18 (14 with >= 3 ms); entry frame 41.0 + next 22.7 (from the entry: 41.0, 22.7, 22.7, 8.5); frames 150 ms, main thread 115 ms; marks 
  worst frame self: Compose:recompose 9.9, AndroidOwner:measureAndLayout 8.8, TextStringSimpleNode::measure 6.0, AndroidOwner:draw 5.7, Compose:applyChanges 4.2, TextLayout:initLayout 3.5
M book-back@x@r5-3: worst 29.5 ms CPU (rows composed in it 0); frames >16 3, >25 3, >30 0 of 16 (11 with >= 3 ms); entry frame 9.0 + next 29.5 (from the entry: 9.0, 29.5, 8.2, 25.6); frames 129 ms, main thread 101 ms; marks 
  worst frame self: Compose:recompose 11.4, Compose:applyChanges 4.8, AndroidOwner:measureAndLayout 4.4, Recomposer:recompose 3.1, AndroidOwner:draw 2.2, Constructing StaticLayout 1.0
## B6. Round 6: per variant a new process, Каталог, then rows 1-3: open, Back (measured)
M book-back@x@r6-1: worst 27.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 15 (12 with >= 3 ms); entry frame 27.1 + next 11.7 (from the entry: 27.1, 11.7, 11.7, 18.8); frames 121 ms, main thread 103 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 10.6, Compose:recompose 6.9, AndroidOwner:draw 2.9, Compose:applyChanges 1.9, Constructing StaticLayout 1.4, TextStringSimpleNode::measure 1.1
M book-back@x@r6-2: worst 31.1 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 8.3 + next 31.1 (from the entry: 8.3, 31.1, 19.8, 19.8); frames 135 ms, main thread 101 ms; marks 
  worst frame self: Compose:recompose 14.9, AndroidOwner:measureAndLayout 4.6, Constructing StaticLayout 4.2, Compose:applyChanges 2.4, AndroidOwner:draw 2.3, TextStringSimpleNode::measure 1.0
M book-back@x@r6-3: worst 39.8 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 18 (12 with >= 3 ms); entry frame 39.8 + next 18.9 (from the entry: 39.8, 18.9, 18.9, 10.6); frames 139 ms, main thread 106 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 15.4, Compose:recompose 10.5, AndroidOwner:draw 6.9, Compose:applyChanges 1.9, Constructing StaticLayout 1.3, TextStringSimpleNode::measure 1.3
M book-back@m@r6-1: worst 32.3 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 17 (11 with >= 3 ms); entry frame 32.3 + next 12.6 (from the entry: 32.3, 12.6, 12.6, 22.1); frames 118 ms, main thread 104 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 10.3, Compose:recompose 6.8, AndroidOwner:draw 5.5, Compose:applyChanges 4.8, TextAnnotatedStringNode:measure 1.3, TextStringSimpleNode::measure 1.0
M book-back@m@r6-2: worst 22.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 15 (11 with >= 3 ms); entry frame 22.7 + next 13.8 (from the entry: 22.7, 13.8, 13.7, 7.6); frames 104 ms, main thread 82 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 7.8, Compose:recompose 6.0, Compose:applyChanges 2.7, AndroidOwner:draw 2.1, Constructing StaticLayout 1.0, TextStringSimpleNode::measure 0.8
M book-back@m@r6-3: worst 28.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 18 (11 with >= 3 ms); entry frame 28.4 + next 13.0 (from the entry: 28.4, 13.0, 12.9, 9.6); frames 110 ms, main thread 83 ms; marks 
  worst frame self: Compose:recompose 11.5, AndroidOwner:measureAndLayout 5.6, AndroidOwner:draw 3.0, Compose:applyChanges 2.2, Constructing StaticLayout 1.6, TextAnnotatedStringNode:measure 1.3
M book-back@base@r6-1: worst 50.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 15 (10 with >= 3 ms); entry frame 50.3 + next 4.5 (from the entry: 50.3, 4.5, 4.4, 2.7); frames 103 ms, main thread 94 ms; marks 
  worst frame self: Compose:recompose 13.9, AndroidOwner:measureAndLayout 12.7, Constructing StaticLayout 5.7, TextLayout:initLayout 4.7, Compose:applyChanges 4.4, TextStringSimpleNode::measure 3.6
M book-back@base@r6-2: worst 47.6 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 8.7 + next 47.6 (from the entry: 8.7, 47.6, 12.2, 12.2); frames 116 ms, main thread 98 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 11.9, AndroidOwner:draw 9.9, Compose:recompose 9.2, TextLayout:initLayout 4.3, TextStringSimpleNode::measure 4.0, Compose:applyChanges 3.4
M book-back@base@r6-3: worst 45.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 16 (12 with >= 3 ms); entry frame 45.3 + next 10.2 (from the entry: 45.3, 10.2, 10.1, 3.5); frames 115 ms, main thread 96 ms; marks 
  worst frame self: Compose:recompose 16.9, AndroidOwner:measureAndLayout 8.4, TextStringSimpleNode::measure 5.8, Compose:applyChanges 5.0, AndroidOwner:draw 4.6, Constructing StaticLayout 2.1
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---
book-back | base | 18 | 40.3 / 41.6 / 74.4 | 35.8 | 5.5 | 18 | 16 | 104 (92–114) | 88 (79–98) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
book-back | x | 18 | 29.3 / 29.5 / 41.0 | 26.8 | 12.8 | 17 | 8 | 119 (104–132) | 95 (87–101) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
book-back | m | 18 | 31.9 / 32.5 / 50.5 | 31.9 | 12.9 | 16 | 13 | 120 (112–133) | 99 (91–105) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 47
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3987', '6019', '7451', '7880', '9799', '10196', '12103', '12500']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 26
   skipped-frames events=26 max=189 total=1833
== Davey: 58
   davey events=58 max=3515ms median=1114ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

