TEMPORARY check on debug/w26-check: the merged wave 26, aa31b92f on claude/charming-rubin-3lzor2 (the 1.2.44
candidate), built as prodRelease (minified) x86_64 with a throwaway key (`app.apk`, org.chyavorec.app); A/B steps
against main 474be27 = release 1.2.43 (`app-base.apk`, org.chyavorec.app.b). No app code is changed.

- `w26a33` / `w26a36x` (`shots/tour/<step>/`, `shots/w26/`, `frames/`): 1 guest „Моето“ and its tiles (invitation, not
  „Сесията е изтекла“); 2 gallery album counts while the photos are probed, after force-stop + relaunch (screen
  recording 15/s and OCR of the counts) and after `am kill`; 3 „За читалището“ counters as stat cards; 4 article pill
  (hide / return / end), paragraphs, drop cap, the last line; 8 timeline stitches; 9 palette / theme change with the
  circular reveal (recordings at 20/s in `frames/`, a screencap burst in `shots/theme/`); 10 catalogue search typing;
  on API 33 the guest and gallery steps again on 1.2.43 (`guest-base`, `gal-base-*`).
- `w26b33` / `w26b36x`: 5 English — every screen (`tour/en-light`), the Cyrillic texts per screen (`cyr-en-light.txt`),
  font scale 1.5 English (`tour/font150-en`); 6 tablet Home 800x1280 dp and 1280x800 dp (`tour/tablet-*`).
- `w26w33` / `w26w36x` (`shots/widget/`): 7 both widgets pinned from Settings; the opening-hours line, the alarm
  (`dumpsys alarm`), the device clock across Monday 16:30, a jump to Tuesday 07:59 → 08:00, Friday 16:00; English,
  dark. The device clock is set back from the runner's clock at the end.
