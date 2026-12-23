Emulator check of ЯВОРА (wave39/integ a5e22732 — the assistant, local answers + BgGPT through the site's
`/api/javora`). Not a release candidate: the owner approves the screenshots first. Release builds (prodRelease, minified,
throwaway key) are only used for the cold start against 1.2.58 and the APK size — ЯВОРА is never opened in them.

SAFETY: ЯВОРА runs only in the devDebug build with `w39-devstamp.py`: an OkHttp interceptor on the two ЯВОРА clients
answers `/api/javora` (GET ready; POST ask — NDJSON with ~1.5 s between the steps) and `/api/javora/report` inside the
app and never calls proceed; a network interceptor on the app's base client blocks any `/api/javora…` request that got as
far as the network (files/yavora-leak-log, „YAVORA-LEAK“ in logcat). Each part ends with „YAVORA SAFETY“: answered in
the app N, BLOCKED 0. Flag files choose the demo reply (site answer, wiki, not found ± article, 429, cut stream,
terms:true, ready=false, report ok / 404 / offline). All other site data (index, quick answers, news, events,
catalogue) is the real public site.

- `w39l_36x` / `w39d_36x` — light / dark: fresh install with an empty cache and a question at once; entries (Начало leaf,
  search empty and with a query, Още); the 11 questions answered locally (each answer logged as `ANSWER qN`).
- `w39a_36x` — consent (empty box → error, decline, accept), auto-ask, the switch, a phone number (nothing sent), the
  reply kinds, the report (sent / 404 → e-mail offer / offline), terms:true (no loop), withdrawal in Settings.
- `w39m_36x` — the motion (recordings, animations on / animator 0), rotation, leaving, unfinished question, „Нов
  разговор“ and Home during a request, the keyboard.
- `w39o_36x` / `w39o_26` — short pass + airplane mode (local answers, no BgGPT offer), font 2.0 (36).
- `w39t_36x` — tablet 1600x2560 in portrait and landscape. `w39c_36x` — cold start against 1.2.58.
- `w39n_36x` (run 5, devDebug of 93a15e5b — wave39/integ with the new BgGPT reply state): demo flag y-near →
  `found:false` + `near` (С хоро и песен във Водица) + `article` (Водица); the card light / dark (owner y18-near), the page
  link → the app's own news screen → back to the conversation, font 2.0 light. The release builds of the cold start and
  the APK size stay a5e22732.
- `w39k_36x` (run 6, devDebug of c54f6d86): Gboard, light — after a BgGPT answer the field is tapped (the end of the last
  card, „Докладвай отговора“, must stay above the keyboard), hidden again, scrolled to the greeting + keyboard (no jump),
  a second question sent with the keyboard open, „детски книги“ → „а само наличните?“ (no „от тях N налични“).
- run 7, devDebug of bea13790 (ЯВОРА with Claude). Demo flags: y-claude (GET `claude:true`; a POST with terms 2026-12-c
  is answered with engine claude — steps site→deep→wiki→web→write and a long 3-paragraph site answer), y-web (a web
  answer with an https source), y-reserve (engine bggpt); every POST line of the demo log carries `terms=`.
  `w39y_36x` light: offer, Claude consent (top / bottom / empty box), the privacy link, „Само BgGPT“ (declined → not
  remembered; accepted → 2026-12-a, kept after a restart), accept → 2026-12-c, steps, long answer + recording, web,
  reserve, phone number, Settings + withdrawal. `w39z_36x` dark: the same owner shots + Claude switched on after a
  BgGPT consent (offer, no automatic request). `w39w_36x` font 2.0 + tablet both orientations. `w39y_26` short pass.

