Emulator check of the 1.2.58 candidate ac060b9a (wave38/integ: card + hub + widget) against release 1.2.57 (main
e83829d4f). Release builds: prodRelease (minified) x86_64, throwaway key, versionCode 2001800 / 2001700. devDebug
(org.chyavorec.app.dev, local demo reader „Тихомир Демо Читател“) with `w38-devstamp.py` (test only: no FLAG_SECURE);
devstamp (1.2.58) and devbase (1.2.57) also `--member`: every request of the member-card client is answered inside the
app by a test interceptor (demo member „Тихомир Демо Член“, № 1, organization code „yavorec“, demo dues; flags
w37-unpaid / w38-nodues) — nothing reaches the bridge; its sign-in screen says „ТЕСТОВО ДЕМО“ and the harness types the
dummy 1 / 000000 only there. The verify screen gets only „AB12“. No holds, renewals, e-mail or join submissions.

- `w38l_36x` — release guest (doors, staff row → verify) with rotation, then the light flow (owner `shots/owner/phone-light/`):
  guest doors → demo reader (validity label, „Как се подновява“, hint, Home quick actions, staff row) → + demo member
  (wallet, corners of the front card, „Докосни за QR кода“, mini card library / member, card screen with the centre's name)
  → member only → guest. `w38n_36x` — the same in Нощ + font 2.0; `w38a_26` — API 26 with rotation + font 2.0;
  `w38t_36x` — tablet 1600x2560 portrait with rotation (owner `tablet`).
- `w38m_36x` — the member card: first sign-in (history must not strike), years, sheen with two tilts (emulator sensors),
  flight Моето ↔ card (recordings), leaving on the QR side, opening from Home / shortcut / tile, unpaid → paid stamp
  strike once, dues unknown (owner `member-card`).
- `w38p_36x` — flick-as-tap at the top of Моето 1.2.57 vs 1.2.58 (18 fast flicks each), press plates, sliding pill,
  animations off, mini card.
- `w38w_36x` / `w38w_26` — widget „Моята карта“ from Settings: guest, library, both, member only, signed out; taps;
  small 2×1 / large 4×2; light / dark (owner `widget-36`, `widget-26`).
- `w38u_36x` — upgrades 1.2.57 → 1.2.58 (release guest; devDebug with the demo reader + demo member and a goal).
- `w38c_36x` — cold start (4 rounds), opening Моето (6 per build), scrolling Моето past the cards (frames).
