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
