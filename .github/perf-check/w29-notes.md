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
