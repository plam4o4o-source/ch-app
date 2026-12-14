TEMPORARY final check on debug/w30-check of the 1.2.50 candidate 616e755e (wave31/integ) before the release, after
the check of 28b78c0a (emulator-results/v149-150check). Built as prodRelease (minified) x86_64 with a throwaway key,
package org.chyavorec.app, versionCode 2001000; pixel_6 1080x2400 at 420 dpi, Bulgarian. No app code is changed.

- `w31k_26` / `w31k_36x` — the fixes since 28b78c0a:
  - `FACTS` (K1) — the fact strip of book pages 136, 399560, the longest call numbers (399663 ЦБ/949.72.052.2/Б 26,
    399657, 399514, 399633, 399665) and 312 (German) at font 1.0 and 2.0: rows × columns from the dump, text lines per
    cell from the screenshot (a value broken over two lines = 3 bands), OCR of the language value; crops in
    `shots/facts/crops/` (`*-strip.png`, `*-lang.png`).
  - `CHIPS` (K4) — the catalogue control row at font 1.0: end margin after „Полица“ (node and drawn edge), whether the
    row scrolls, for the default order and every sort order („Нови постъпления“ …); crops in `shots/chips/crops/`.
  - `HS` (K2) — the Home search: system Back one press at a time (typed „12“ ×2, nothing typed ×1), the in-app
    „Назад“ arrow ×2, the back gesture on API 36 ×2 (one slow, held for a shot); after closing — no re-expand
    1.5 s later, and the pill opens it again (`shots/hs/`).
  - `DBACK` (K3) — Settings: two arrow taps at once ×3, two Back key presses in one input command ×3, double tap on
    the row; API 36 with 3-button and with gesture navigation, plus two back gestures one after the other ×3
    (`shots/dback/`). `SB` — a single Back (key; API 36 also the gesture) on Settings, Contacts, Messages,
    Documents, photo → album → albums → Още, a catalogue book, an event, an article, the login, the Search screen,
    the tabs (`shots/sb/`). `PB` (API 36) — predictive back gesture from a catalogue book page: a shot held at 40 %,
    a recording, the frames (`frames/pb-*`, `sheets/pb-*`, `shots/pb/`).
- `w31f_26` / `w31f_36x` — crash crawl (`part_w30f`: every tab and target, catalogue, book actions, events, gallery,
  contacts, documents, settings, messages, „Стани член“ without sending, scanner, searches).
- `w31h_26` / `w31h_36x` (run 2) — the `HS` section twice more, with the uiautomator dump retried (run 1 on API 36:
  a failed dump while the search was open read as „did not open“).
- `w31t_36x` — tablet 1600x2560 at 320 dpi: rotation on every main screen (`shots/tour/tablet-rot/`).
