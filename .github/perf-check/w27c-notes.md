TEMPORARY check on debug/w27-check: the merged wave 27, b6584400 on claude/charming-rubin-3lzor2 (the 1.2.46
candidate), built as prodRelease (minified) x86_64 with a throwaway key (`app.apk`, org.chyavorec.app); A/B steps
against main c71e82e8 = release 1.2.45 (`app-base.apk`, org.chyavorec.app.b). No app code is changed.

- `w27a33` / `w27a36x`: 1 library vs centre hours — the live /library page read on the runner, Contacts at the
  device's own time, then Wednesday 2 Dec 07:30 / 10:00 / 12:00:30 / 13:00 Europe/Sofia (`shots/hours/`: Home badge,
  book badge with its height, Contacts blocks), English, the book at font 1.3; 3 „Стани член“ from Още and from
  Моето › Моето членство as a guest (`tour/join/`): fields typed with the test IME, kind minor / org, validation —
  „Изпрати заявлението“ is tapped ONLY with the consent box unchecked (checked in the dump right before) AND in
  airplane mode, so nothing can be sent; light and dark; 4 Home search pill collapsed / expanded, quick answers
  „кога работи библиотеката“ and „кой е председателят“ and their sources (`tour/gsearch/`); 5 catalogue typing and
  the rows after it settles (`tour/catalog/`); 7 documents sizes bg / en, theme and language dialogs with the gap
  above „Затвори“ (`tour/polish/`); 8 Settings / documents / search rows; on API 33 the same rows and dialogs on
  1.2.45 (`tour/base/`).
- `w27t33` / `w27t36x` (`tour/tablet-*`): 6 tablet 1600x2560 px at density 320 (800x1280 dp) and landscape
  (1280x800 dp): News columns, the article text width (≤ 680 dp, centred), the catalogue placeholder „Избери книга
  вляво“ and a book on the right, „Искам да прочета“ (7 books added) in the right pane; landscape English dark.
- `w27w33` / `w27w36x` (`shots/widget/`): 2 the main widget of 1.2.46 and of 1.2.45 pinned from their Settings;
  the device clock set to Tue 07:59:30 (with the alarm's own broadcast), Tue 16:29:35 (clock jump only), Wed
  15:59:40 (broadcast), Wed 16:29:30 (jump only); both widget lines polled every ~2 s (`WFAST` lines in summary.txt).
- Run 2: `w27j33` / `w27j36x` (`tour/join2/`): the form typed, kind minor / org / minor with the parent, light and dark,
  with NO send tap at all (run 1 showed the send tap crashes the app). `w27w33` / `w27w36x` again, with an isolated
  A/B: run 1 showed that with both versions alive the system delivers the 1.2.45 alarm together with the 1.2.46 one,
  so now one version is force-stopped (its alarms cancelled) while the other is watched (`new-only-*`, `base-only-*`).
