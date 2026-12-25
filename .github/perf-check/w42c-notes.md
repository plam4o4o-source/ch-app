Smoothness of 1.2.62 (wave42/integ 49f433c1) against 1.2.60 (v1.2.60) on a deliberately weak emulator: 2 cores, API 28
with 1.5 GB and API 36 with 2 GB, software GPU (swangle). Both apps are devRelease (R8, the baseline profile merged into
main, `cmd package compile -m speed-profile` after the first start), x86_64, throwaway key, with w38-devstamp.py --member
(the demo reader of the dev flavour and the member card answered inside the app; no real sign-in, nothing sent).
1.2.62 = org.chyavorec.app.dev, 1.2.60 = org.chyavorec.app.devb, installed side by side; rounds alternate new/base,
3 rounds + one traced round. Animations on (scale 1).

Each measured window: `dumpsys gfxinfo reset` → the action (adb input; positions found before) → `dumpsys gfxinfo
framestats`: HWUI total-frame P50/P90/P95/P99 and janky % of all frames, GPU P50/P90, UI-thread P50/P90/P99 and share
over 16.7 ms of the last ≤120 frames (G42 lines; table w42-table.md per part). Traces: Perfetto (36) / atrace (28),
the slow frames as main-thread slice trees (w27.py).

Columns: "UI" = vsync → the RenderThread starts issuing draw commands (as JankStats; includes waiting for the previous
frame). "main work" = the app's own main-thread work per frame without waiting (input + animation + measure/layout +
draw recording); "layout" = measure/layout alone; "RenderThread" = sync → frame completed (on the emulator this is the
software GPU). Main work is the part that carries over to a phone; RenderThread time mostly does not.
Idle: 8 s right after the action; on the card screens in round 1 also 8 s after 17 s without input (CardTilt rests after 15 s).
Run 2 (4090c585, after the review of run 1): both builds are org.chyavorec.app.dev and each is measured ALONE (install
it, demo reader + demo member, 3 rounds + 1 profiled round, then the other). Before every window: the package in front
and the expected screen by text, positions found again; < 5 frames, a failed assertion or a wrong screen after the
action → INVALID (row kept with the reason), retried once; the table counts valid rows of rounds 1–3 only. The
profiled round (p) adds Perfetto (36) / atrace (28) and simpleperf (cpu-clock, by thread and function; R8 names mapped
back with the mapping). Idle: 8 s right after the action, on the card screens again after 17 s more (CardTilt rests
after 15 s); a redraw is profiled the same way. w42f: the functional pass on API 36 and 26 (update from 1.2.60 and
the news channel, tabs keep place, swipes vs taps, the bar in the catalogue list and news and with touch exploration,
„Удължи всички“ with the demo reader, „В календара“ through the helper's catcher, tooltips on long press).
