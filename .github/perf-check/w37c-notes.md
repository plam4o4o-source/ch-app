Emulator check of the 1.2.57 candidate 8a0faf28 (wave37/integ: the „Моето“ membership redesign — guest doors, reader hub
with the library line and the hint, member card on top, the two-card wallet, staff row in Settings, member card screen
with flip / stamps / „За членове“ / „Покани приятел“ / tile prompt, Home quick action, dynamic shortcut, QS tile) against
release 1.2.56 (main 6fd3414f). Release builds: prodRelease (minified) x86_64, throwaway key, versionCode 2001700 /
2001600. devDebug (org.chyavorec.app.dev, the local demo reader „Тихомир Демо Читател“) with `w37-devstamp.py` (test
only: no FLAG_SECURE); the devstamp build also has `--member`: every request of the member-card client is answered
inside the app by a test interceptor (demo member „Тихомир Демо Член“, № 1, demo dues) — nothing reaches the bridge;
its member sign-in screen carries „ТЕСТОВО ДЕМО“, and the harness types the dummy 1 / 000000 only there.
The verify screen gets only „AB12“ (the app's own 16-character check stops it). No holds, renewals, e-mail or join.

- A + E `w37l_36x` — release guest (doors, member sign-in screen, join form opened, staff row → verify) with rotation;
  then the flow in light (owner set `shots/owner/phone-light/`): devDebug guest doors → demo reader (reader hub, Home
  quick actions, staff row) → + demo member (wallet: switch, swipe, peeking card; member card screen; dues unpaid
  variant; shortcut; QS tile) → reader signed out (member only) → member signed out (guest).
- `w37n_36x` — the flow in Нощ (owner set `phone-night`) + font 2.0; `w37a_26` — API 26: release crawl + the flow with
  rotation of every screen and font 2.0; `w37t_36x` — tablet 1600x2560 at 320 dpi, landscape (owner set `tablet`).
- B `w37u_36x` — release 1.2.56 → 1.2.57 (guest, bell, Шевица); devDebug 1.2.56 → 1.2.57 with the demo reader + goal.
- C `w37c_36x` — cold start (4 rounds, 10 + 10 per build and mode); opening „Моето“ with the demo reader (6 per build).
- D — `size/apk-delta.txt`.
