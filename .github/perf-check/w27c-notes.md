TEMPORARY fix check on debug/w27-check: 323bc628 on claude/charming-rubin-3lzor2 (the two `(?U)` regex crashes of
b6584400 fixed; the „Искам да прочета“ tablet pane with coverGridFits), built as prodRelease (minified) x86_64 with a
throwaway key (`app.apk`, org.chyavorec.app). No app code is changed. The wave 27 check of b6584400: ../v146check.

- `w27f33` / `w27f36x`: F1 the Home search bar expanded, quick answers „кога работи библиотеката“ and „кой е
  председателят“ with their sources, a normal query („вазов“) and its result list, dark (`tour/gsearch/`); F2
  „Стани член“ validation (`tour/joinv/`): airplane mode on for the whole section, the consent box never touched
  (checked unchecked in the dump right before every tap), send tapped with all fields empty, then with the name
  „Тест“ and the e-mail „abc“; F3 tablet 2560x1600 px landscape, „Искам да прочета“ in the right pane
  (`tour/tablet-landscape/`).
