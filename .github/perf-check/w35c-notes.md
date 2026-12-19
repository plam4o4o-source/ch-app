TEMPORARY check on debug/w30-check of the 1.2.55 candidate 22b505eb (wave35/integ, the „Моето“ redesign) against
release 1.2.54 (main 4f3b0ebe). prodRelease (minified) x86_64 with a throwaway key, versionCode 2001500 (1.2.54:
2001400). The signed-in hub is checked on devDebug builds with `w35-devstamp.py` (test only; the reader services are the
local demo): the demo reader „Тихомир Демо Читател“, no FLAG_SECURE (screenshots of „Моето“), the demo renewal confirmed
at once, and flag files that shape the demo loans for the „Днес“ states (demo-soon, demo-today, demo-calm, demo-noloans;
default = one book overdue). pixel_6 1080x2400 at 420 dpi, Bulgarian. Nothing reaches the library: „Удължи“ only in
the devstamp demo build with the demo reader signed in; no e-mail, no join, no member-card sign-in.

Screenshots: `shots/owner/phone-light/` (w35rl_36x), `shots/owner/phone-night/`, `phone-night-dark/` (w35rn_36x),
`shots/owner/tablet*/` (w35t_36x) — full size; the other configs in `shots/hub/<config>/` (scaled). Animations are
captured as screenshots back to back (`shots/owner/cand/<name>/` or `shots/burst-<name>-<config>/`); `ENTRANCE … STILL /
MOVES` = the share of the screen that differs from the last shot. `ELEMENTS` lines: which elements were seen while the
hub was scrolled from top to bottom (texts), ✓ / ✗.

- A `w35f_26` / `w35f_36x` — release build, guest „Моето“ (every element, rotation, font 1.3 / 2.0, pull to refresh,
  the links), then the older crawl; `w35t_36x` — tablet, signed-in hub in landscape (rotation) and portrait, guest,
  rotation of every main screen; the reader parts turn each part of the hub to landscape and back on API 26 (`w35r_26`).
- B + F `w35rl_36x` (Яворец light, owner set) / `w35rd_36x` (dark) / `w35rn_36x` (Нощ, then Нощ dark) / `w35rm_36x`
  (reduced motion) / `w35r_26` (API 26, rotation, font 2.0): the hub top, the „Днес“ states (overdue, due soon, due
  today, all good, no loans) and „Удължи“, „Сега чета“, quick actions, „Членство“, the year card (big in December),
  stats, badges + sheet, „Преди година“, „Следваща книга“, pull-to-refresh, the header card → the card; then on
  15.10.2026: the slim year band + „Сподели годината“, the staggered entrance (first opening of the day, then again),
  the goal (unset → 52 → 6 = reached → removed); the guest hub; font 1.3 / 2.0.
- C `w35c_36x` — cold start TotalTime, 1.2.54 and 1.2.55 alternately in 8 rounds (20 + 20 per build and mode); the
  opening of „Моето“ with the demo reader (devDebug 1.2.54 / 1.2.55): tap → the reader's name in a dump, gfxinfo of the
  opening, 3 fresh + 3 after the loans cache is older than 3 min.
- D `w35u_36x` — release 1.2.54 with guest data (bell, want list, Шевица) → 1.2.55; `w35d_26` / `w35d_36x` — devDebug
  1.2.54 with the demo reader signed in → 1.2.55: still signed in, data kept, the goal store new (no goal).
- E — `size/apk-delta.txt`.
