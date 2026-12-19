Emulator check of the 1.2.56 candidate 04919c9b (wave36/integ: member card stage 2 merged into the new hub — CHM2 QR and
offline pass on the member card screen, the new screen „Проверка на членска карта“, its row in „Моето“ › „Членство“,
privacy text) against the 1.2.55 candidate 22b505eb. Release builds: prodRelease (minified) x86_64, throwaway key,
versionCode 2001600 / 2001500. devDebug builds with `w35-devstamp.py --nosecure` (test only: no FLAG_SECURE, demo reader
„Тихомир Демо Читател“; the reader services are the local demo). pixel_6 1080x2400 at 420 dpi, Bulgarian.
Nothing reaches a server with member data: no member sign-in (the member card screen is only looked at), and the verify
screen gets only two codes far shorter than 16 characters (AB12, abc-123), which the app's own check stops before any
request. No holds, renewals, e-mail or join.

- A + E `w36a_26` / `w36a_36x` — release (guest): the three „Членство“ rows opened with rotation, font 2.0, the deep link
  `chyavorec://app/my/member-verify` (cold, warm); devDebug with the demo reader: light (owner set `shots/owner/phone-light/`
  on API 36), rotation, Нощ (`shots/owner/phone-night/`), font 2.0, the deep link. Owner names: 01-membership-group,
  02-verify-signed-out, 03-verify-wrong-code, 04-member-signin, 05-library-membership.
- B `w36u_36x` — release 1.2.55 → 1.2.56 with guest data (bell, want list, Шевица); devDebug 1.2.55 → 1.2.56 with the demo
  reader signed in and a reading goal (52).
- C `w36c_36x` — cold start TotalTime, 1.2.55 and 1.2.56 alternately in 4 rounds (10 + 10 per build and mode).
- D — `size/apk-delta.txt`.
