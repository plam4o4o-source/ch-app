# TEMPORARY (debug/w30-check; results in emulator-results/v149-150check): emulator check of two release candidates
# against release 1.2.48 (main 7d9670db):
#   1.2.49 = 9c441463 (wave30/integ): insets, navigation guard, holidays in the opening hours, „В ремонт“, texts / dates
#   1.2.50 = 28b78c0a (wave31/integ, contains 1.2.49): the new design (book page, catalogue, loans, Още, gallery, …)
# Loaded by run.sh after w29c.sh; uses the functions of the older parts (w20 tour, ft crawl, w27c search / join /
# hours, w29c bells). Builds (prodRelease, minified, x86_64, one throwaway key, package org.chyavorec.app):
#   app.apk = 1.2.50 (versionCode 2001000), app49.apk = 1.2.49 (2000900), app-base.apk = 1.2.48 (2000800);
#   app-dev.apk / app-dev49.apk — devDebug (org.chyavorec.app.dev, demo sign-in DEMO-0001) of 1.2.50 / 1.2.49.
# The workflow puts the 1.2.49 build in place of app.apk for the parts of 1.2.49 (w30f49*, w30v49*, w30s*, w30h*).
# Parts (names ending in 26 — API 26, in 36x — API 36; phone pixel_6 1080x2400 at 420 dpi):
#   w30f49_26 / w30f49_36x / w30f50_26 / w30f50_36x — functional crawl: every tab, every target on Начало / Моето /
#       Новини / Още, catalogue (search, filters, every sort order, shelf, scrubber tap / drag, a grouped book), book
#       actions (no hold), events list / calendar / leaf, gallery album → photo → swipe → back, contacts, documents,
#       settings, messages, „Стани член“ (NO send), scanner with the manual ISBN 080442957X, search
#   w30v49_26 / w30v49_36x / w30v50_26 / w30v50_36x — every screen in dark, at font scale 1.3 and 2.0
#   w30s26 / w30s36x — 1.2.48 then 1.2.49 (in-place update): 3-button navigation and the strip above the bottom bar,
#       the keyboard on Search / Login / the card form, double Back on Settings, display cutout (API 36)
#   w30h36x — 1.2.48 then 1.2.49: the clock on 25 Dec 2026 (a holiday) and 23 Dec 10:00 — Home / Contacts / book /
#       widget; the date formats (book, events, English; loans with the demo sign-in of the 1.2.49 devDebug)
#   w30o36x — 1.2.50 screenshots for the owner (light, then dark), loans with the demo sign-in of the 1.2.50 devDebug
#   w30t36x — tablet 1600x2560 at 320 dpi, landscape: 1.2.50 screenshots, rotation on every main screen; 1.2.49 rotation
#   w30u26 / w30u36x — upgrade 1.2.48 → 1.2.50 with data (bells, „Искам да прочета“): first launch, bells kept
W30C_PARTS=" w30f49b_26 w30f49b_36x w30f49_26 w30f49_36x w30f50_26 w30f50_36x w30v49_26 w30v49_36x w30v50_26 w30v50_36x w30s26 w30s36x w30h36x w30o36x w30t36x w30u26 w30u36x "
W20_PARTS="$W20_PARTS $W30C_PARTS"
WY=$H_/w30c.py
# 1.2.50: the catalogue controls are labelled chips („Най-подходящи ▾“ with the description „Подреждане: …“,
# „Филтри“, „Полица“ as a text chip) — substrings, so that the icon buttons of 1.2.48 / 1.2.49 match as well.
L_SORT='Подреждане|Sort'
L_FILTERS='Филтри|Filters'
INV_OFF=136      # „Белият детството“ — its only copy is not on the shelf („Попитай“ + „Кажи ми“)
INV_GRP=312      # „Белият дома“ — 7 copies, 5 on the shelf (grouped in the list on 1.2.50)
BOOK_OFF="$SITE/elektronen-katalog?inv=$INV_OFF"
BOOK_GRP="$SITE/elektronen-katalog?inv=$INV_GRP"
ISBN_X=080442957X
CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)   # 1.2.49 or 1.2.50 (the app.apk of this part)
SCRUB_ABC="АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЮЯ"

w30_cfg() { CFG=$1; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt; }
t_ok() {  # $1 — what: 0 while the part has time left (the emulator step stops at 125 min)
  [ $SECONDS -lt ${W30_LIMIT:-6500} ] && return 0
  log "TIME: '$1' SKIPPED — ${SECONDS} s since the start of the part"; return 1
}
w30_end() {
  sec "Z0. Crashes and ANRs of the whole part; accessibility findings"
  log "W30C $PART (API $SDK, $CAND): $(since_fatal w30c); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR lines $(grep -c 'ANR in ' $OUT/logcat-live.txt), app process deaths $(grep -cE 'Process org\.chyavorec\.app[^ ]* .*has died' $OUT/logcat-live.txt)"
  log "W30C $PART app FATAL blocks: $(grep -A3 'FATAL EXCEPTION' $OUT/logcat-live.txt | grep -c 'Process: org\.chyavorec'); ANR of the app: $(grep -cE 'ANR in org\.chyavorec' $OUT/logcat-live.txt)"
  grep -E 'FATAL EXCEPTION|ANR in |Process: org\.chyavorec' -A2 $OUT/logcat-live.txt | head -30 | cut -c1-240 | tee -a $SUM
  ls $OUT/a11y-*.txt >/dev/null 2>&1 && python3 $W20 a11yagg $OUT/a11y-*.txt 2>/dev/null | head -30 | tee -a $SUM
  ft_night no >/dev/null 2>&1; a settings put system font_scale 1.0
  all_sheets
  diag_end
}
# The test keyboards of the helper: pc — no view (Cyrillic letters by broadcast); kb — the same with a 280 dp view
# (takes the bottom of the screen like a real keyboard) and the action key by broadcast (performEditorAction).
ime_init() {
  local d; d=$(a settings get secure default_input_method | tr -d '\r')
  case "$d" in org.pc.helper*|null|'') ;; *) IME_DEF=$d;; esac
  [ -n "${IME_DEF:-}" ] || IME_DEF=$(a ime list -s 2>/dev/null | tr -d '\r' | grep -v org.pc.helper | head -1)
  a ime enable org.pc.helper/.Ime >/dev/null 2>&1; a ime enable org.pc.helper/.ImeKb >/dev/null 2>&1
  log "IME: default $IME_DEF; enabled: $(a ime list -s 2>/dev/null | tr -d '\r' | tr '\n' ' ')"
}
ime_use() {
  case $1 in
    pc) a ime set org.pc.helper/.Ime >/dev/null 2>&1;;
    kb) a ime enable org.pc.helper/.ImeKb >/dev/null 2>&1; a ime set org.pc.helper/.ImeKb >/dev/null 2>&1;;
    *) a ime set "${IME_DEF:-com.android.inputmethod.latin/.LatinIME}" >/dev/null 2>&1;;
  esac
  sleep 1.5; log "IME now: $(a settings get secure default_input_method | tr -d '\r')"
}
ime_action() { a am broadcast -a org.pc.helper.TYPE -p org.pc.helper --es action go >/dev/null 2>&1; }
imetop() { { a dumpsys window 2>/dev/null; a dumpsys window windows 2>/dev/null; } | tr -d '\r' | python3 $WY imeframe; }
seltab() { dump; python3 $WY seltab $OUT/ui.xml; }
dark() {  # $1 — yes | no: the system night mode (API 29+); below API 29 it reaches apps only in car mode, so there
  # the app's own Settings › Тема is used (Тъмна / Както системата)
  if [ "$SDK" -ge 29 ]; then ft_night $1; return 0; fi
  if open_settings && settings_item '=Тема|=Theme' >/dev/null; then
    sleep 1.5; tap text "$([ $1 = yes ] && echo '=Тъмна|=Dark' || echo '=Както системата|=System default')" --last >/dev/null; sleep 2.5
    log "THEME (in-app, API $SDK) → $1"
  fi
  leave
}
infront() { has "package=\"$PKG\"" && echo app || echo "OTHER $(fg)"; }

# Run 1 (API 26, 1.2.50): after the tour's Home search („12“, two Back presses) the expanded Home search stayed open
# through six more system Back presses, so the tour lost the catalogue screens. ready() now closes it with its own
# „Назад“ arrow after the first Back did not; hs_back() below records what the system Back key does there.
ready() {
  local i p
  for i in 1 2 3 4 5 6; do
    dismiss
    dump && has 'text="(Home|Начало)"' && has 'text="(More|Още|My|Моето)"' && return 0
    if ! has "package=\"$PKG\""; then echo "(app not in front: $(texts 6)) → relaunch"; launch >/dev/null; sleep 5; continue; fi
    if [ $i -ge 2 ] && has 'content-desc="(Лента за търсене|Search bar)"'; then
      p=$(xy content-desc '=Назад|=Back' --maxy $((H/4)))
      [ -n "$p" ] && { echo "(the Home search is still open after Back → its „Назад“ arrow)"; a input tap $p; sleep 2; continue; }
    fi
    if has "$RX_BACK"; then echo "(not on a tab screen: $(texts 6)) → back"; back 2
    else echo "(app in front, tab bar not found: $(texts 20))"; debug_ui ready; sleep 3; fi
  done
  log "WARN: tab bar not reached"; return 1
}
hs_open() { has 'content-desc="(Лента за търсене|Search bar)"' && has "$RX_BACK"; }
# Run 2: on API 26 the fast swipes of top_of() on Начало start on the Home search bar and are read as a tap — the
# search opens, and the system Back key does not close it (hs_back), so the crawl of Начало / Моето saw the search.
top_of() {
  local i p
  for i in 1 2 3 4; do sw_down 150; sleep 0.35; done
  if [ "${SDK:-36}" -lt 29 ]; then
    dump; if hs_open; then p=$(xy content-desc '=Назад|=Back' --maxy $((H/4))); [ -n "$p" ] && { echo "(top_of opened the Home search → its „Назад“ arrow)"; a input tap $p; sleep 1.5; for i in 1 2; do sw_down 300; sleep 0.4; done; }; fi
  fi
}
# Run 1: Още was left scrolled down by the crawl, and open_gallery() only scrolls further down.
open_gallery() {
  local i p=""
  ready; tab more; sleep 2.5; dims; top_of
  for i in 1 2 3 4; do dump; p=$(xy text "$L_GALLERY"); [ -n "$p" ] && break; sw_up 300; sleep 1; done
  [ -n "$p" ] || { log "WARN: Gallery not found in More"; debug_ui gallery; return 1; }
  a input tap $p; sleep 1.5
}
hs_back() {  # $1 — label: the Home search opened, „12“ typed (system keyboard), then the system Back key one press at a time
  local k
  sec "HB-$1. The Home search and the system Back key ($CAND, API $SDK)"
  mark hb
  leave; ready >/dev/null; tab home >/dev/null; sleep 2; top_of
  tap text "$L_HOMESEARCH" >/dev/null || { log "HB $1: no Home search"; return 1; }
  sleep 2.5; a input text 12; sleep 4; dump; shot hb/$1-0-typed >/dev/null
  log "HB $1 typed '12': IME $(ime_shown); search open $(hs_open && echo yes || echo no); $(texts 6 | cut -c1-160)"
  for k in 1 2 3 4 5; do
    back 2; dump; shot hb/$1-$k >/dev/null
    log "HB $1 after system Back #$k: IME $(ime_shown); search open $(hs_open && echo YES || echo no); tabs $(has 'text="(Начало|Home)"' && has 'text="(Още|More)"' && echo visible || echo hidden); field [$(grep -oE 'class="android.widget.EditText"[^>]*' $OUT/ui.xml | grep -oE 'text="[^"]*"' | head -1)] focused $(grep -oE 'class="android.widget.EditText"[^>]*focused="(true|false)"' $OUT/ui.xml | grep -oE 'focused="[a-z]+"' | head -1)"
    hs_open || break
  done
  if hs_open; then p=$(xy content-desc '=Назад|=Back' --maxy $((H/4))); a input tap $p; sleep 2; dump; log "HB $1: still open after 5 system Back presses — the „Назад“ arrow @ $p → search open $(hs_open && echo YES || echo no)"; shot hb/$1-arrow >/dev/null; fi
  log "HB $1: $(since_fatal hb)"
  leave
}

# ---------------------------------------------------------------- owner screenshots (full size, see a6post.py)
ocap() {  # $1 — name, [$2 — wait]: shots/owner/$CFG/$1.png (+ the dump in a11y/owner-$CFG/)
  sleep ${2:-0}
  mkdir -p $OUT/a11y/owner-$CFG
  shot owner/$CFG/$1 >/dev/null
  dump && cp $OUT/ui.xml $OUT/a11y/owner-$CFG/$1.xml
  log "OWNER $CFG/$1: front $(infront); $(texts 16 | cut -c1-380)"
}
oeshot() {  # $1 — name: the emulator's own screenshot (FLAG_SECURE screens) → shots/owner/$CFG/$1.png
  local f; f=$(eshot w30tmp-$$)
  mkdir -p $OUT/shots/owner/$CFG
  [ -n "$f" ] && [ -f "$f" ] && mv "$f" $OUT/shots/owner/$CFG/$1.png
  dump && { mkdir -p $OUT/a11y/owner-$CFG; cp $OUT/ui.xml $OUT/a11y/owner-$CFG/$1.xml; }
  log "OWNER $CFG/$1 (emulator screenshot): front $(infront); $(texts 16 | cut -c1-380)"
}

# ---------------------------------------------------------------- catalogue helpers
shelf_on() { dump; tap content-desc '=Полица|=Shelf' >/dev/null && return 0; tap text '=Полица|=Shelf' >/dev/null; }
shelf_off() { dump; tap content-desc '=Списък|=List' >/dev/null && return 0; tap text '=Полица|=Shelf' >/dev/null; }
sort_pick() {  # $1 — option (find.py syntax): opens the sort menu and picks it
  dump; tap content-desc "$L_SORT" >/dev/null || { log "SORT: no sort control: $(texts 10 | cut -c1-200)"; return 1; }
  sleep 1.5; dump; tap text "$1" >/dev/null || { log "SORT: no option '$1': $(texts 12 | cut -c1-260)"; back 1; return 1; }
  sleep 3
}
cat_open() { ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 90 >/dev/null; sleep 1.5; }
cat_type() {  # $1 — query: typed with the test keyboard (no view, so nothing covers the list; run 1: an ESC to hide
  # it went to the app as Back and left the catalogue) — it stays the input method until cat_clear
  ime_use pc
  dump; tap text "$L_SEARCH" >/dev/null || tap class EditText >/dev/null; sleep 1.5
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null && sleep 1
  ime_type "$1" 80; sleep $(( ${#1} / 8 + 6 ))
}
cat_clear() { dump; tap content-desc '=Изчисти|=Clear' >/dev/null && sleep 2; ime_use default; sleep 1; [ "$(ime_shown)" = mInputShown=true ] && back 1; }
cat_rows() { python3 $FT crawl $OUT/ui.xml $(results_top) $((H*88/100)) 90 | cut -f2 | grep -vE '^(Всичко|Заглавие|Автор|Ключова дума|ISBN|Инв\. №|Инвентарен номер|Всички)$' | head -${1:-4} | tr '\n' '|' | cut -c1-400; }

scrub_find() {  # → SCRUB="l t r b" (the alphabet scrubber); sorts by title when the default order has none
  dump; SCRUB=$(python3 $WY scrub $OUT/ui.xml)
  SORTED=0
  if [ -z "$SCRUB" ]; then
    log "SCRUBBER: not on the list with the default order → sort „Заглавие (А–Я)“"
    sort_pick 'Заглавие (А–Я)|Title (A–Z)' && { SORTED=1; dump; SCRUB=$(python3 $WY scrub $OUT/ui.xml); }
  fi
  [ -n "$SCRUB" ]
}
scrub_y() {  # $1 — letter: y of the letter on the scrubber (with „#“ first: the catalogue has titles with digits / Latin)
  local l t r b i
  read l t r b <<< "$SCRUB"
  i=$(python3 -c "import sys; print('#$SCRUB_ABC'.index(sys.argv[1]))" "$1")
  python3 $WY letter_y $l $t $r $b $i 29   # „#“ + 28 letters
}
scrub_x() { local l t r b; read l t r b <<< "$SCRUB"; echo $(( (l + r) / 2 )); }
scrub_drag() {  # $1 — shot name (path under shots/), $2 — from letter, $3 — to letter: finger held at $3 while the shot is taken
  local x y0 y1 k yk r
  x=$(scrub_x); y0=$(scrub_y $2); y1=$(scrub_y $3)
  if [ "$SDK" -ge 31 ]; then
    r=$(a input motionevent DOWN $x $y0 2>&1 | tr -d '\r' | head -1)
    if ! echo "$r" | grep -qiE 'error|unknown|usage'; then
      for k in 1 2 3 4 5 6; do yk=$(( y0 + (y1 - y0) * k / 6 )); a input motionevent MOVE $x $yk >/dev/null 2>&1; sleep 0.15; done
      sleep 0.8; shot $1 >/dev/null
      a input motionevent UP $x $y1 >/dev/null 2>&1
      log "SCRUB DRAG $2 → $3 (motionevent, held at $x,$y1 for the shot)"; return 0
    fi
  fi
  a input swipe $x $y0 $x $y1 5000 & local sp=$!
  sleep 3.2; shot $1 >/dev/null; wait $sp 2>/dev/null
  log "SCRUB DRAG $2 → $3 (a 5 s swipe, the shot at ~3 s)"
}
cat_section() {  # the catalogue beyond fn_catalog: shelf, scrubber, grouped copies
  local p
  sec "C2. Catalogue: shelf view, the alphabet scrubber (tap / drag), grouped copies and a grouped book ($CAND)"
  mark cat2
  cat_open; cap c-01-list 0
  log "CAT list: $(rcount) results; controls [$(python3 $WY nodes $OUT/ui.xml 'Подреждане|Филтри|Полица|Списък|Изненадай' | cut -d'|' -f2 | tr '\n' ',' | cut -c1-200)]; grouped rows: $(python3 $WY nodes $OUT/ui.xml 'екземпляр|copies' | head -2 | cut -d'|' -f2 | tr '\n' ',')"
  if shelf_on; then sleep 3; cap c-02-shelf 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 400; cap c-03-shelf-2 1.5; top_of; shelf_off; sleep 2; cap c-04-back-to-list 0; else log "SHELF: no shelf control: $(texts 10 | cut -c1-200)"; fi
  if scrub_find; then
    log "SCRUBBER bounds [$SCRUB]; node: $(grep -oE '(content-desc|text)="Азбучен[^"]*"' $OUT/ui.xml | head -1)"
    cap c-05-scrubber 0
    a input tap $(scrub_x) $(scrub_y М); sleep 3; cap c-06-scrub-tap-M 0; log "SCRUB tap М: top rows $(cat_rows 3)"
    scrub_drag tour/$CFG/c-07-scrub-drag-held В П; sleep 2; cap c-08-after-drag 0; log "SCRUB after the drag В→П: top rows $(cat_rows 3)"
    a input tap $(scrub_x) $(scrub_y Я); sleep 3; cap c-09-scrub-tap-YA 0; log "SCRUB tap Я: top rows $(cat_rows 3)"
    a input tap $(scrub_x) $(scrub_y '#'); sleep 3; cap c-09b-scrub-tap-hash 0; log "SCRUB tap # (the top letter): top rows $(cat_rows 3)"
    [ "$SORTED" = 1 ] && sort_pick '=Най-подходящи|=Relevance|=Best match' >/dev/null
  else log "SCRUBBER: none on the list ($CAND$( [ "$CAND" = 1.2.49 ] && echo ' — expected, the scrubber is new in 1.2.50'))"; fi
  cat_open; cat_type "Белият дома"; dump; cap c-10-grouped-search 0
  log "GROUPED 'Белият дома': $(rcount) results; rows $(cat_rows 8)"
  p=$(python3 $WY nodes $OUT/ui.xml 'екземпляр|copies' | head -1 | cut -d' ' -f1-2)
  [ -n "$p" ] || p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $(results_top) $((H*85/100)) 100)
  if [ -n "$p" ]; then a input tap $p; sleep 5; cap c-11-grouped-book 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap c-12-grouped-book-2 1.5
    log "GROUPED book: copies lines $(python3 $WY nodes $OUT/ui.xml 'екземпляр|на рафта|copies|on the shelf' | cut -d'|' -f2 | tr '\n' ',' | cut -c1-300)"; back 2; fi
  cat_clear
  log "CAT2: $(since_fatal cat2)"
}

# ---------------------------------------------------------------- book page (no hold)
bk_tap() {  # $1 — label (find.py syntax), $2 — attr: scrolls down to it and taps → 0
  local i p
  for i in 1 2 3 4; do dump; p=$(xy ${2:-text} "$1" --maxy $((H*92/100))); [ -n "$p" ] && { a input tap $p; return 0; }; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 400; sleep 1; done
  return 1
}
book_section() {
  sec "B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book ($CAND)"
  mark book
  link "$BOOK_URL" >/dev/null; sleep 5; cap b-01-on-shelf 0
  log "BOOK on the shelf: $(texts 24 | cut -c1-600)"
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap b-02-on-shelf-2 1.5
  bk_tap '=Библиографски данни|=Bibliographic details|=Подробности|=Details' && { sleep 2; cap b-03-details 0; bk_tap '=По-малко|=Less|=Show less' && { sleep 1.5; cap b-04-details-less 0; }; }
  top_of
  if bk_tap "$L_WANT"; then sleep 1.5; cap b-05-want-on 0; bk_tap "$L_WANT" && { sleep 1.5; cap b-06-want-off 0; }; fi
  top_of; dump
  tap content-desc "$L_SHARE" >/dev/null && { sleep 2.5; cap b-07-share 0; back 1.5; }
  dump; tap content-desc "$L_MORE_ACTIONS" >/dev/null && { sleep 1.5; cap b-08-more-actions 0; back 1.5; }
  back 2
  link "$BOOK_OFF" >/dev/null; sleep 5; cap b-10-off-shelf 0
  log "BOOK off the shelf: $(texts 24 | cut -c1-600)"
  if bk_tap 'Попитай|Ask'; then sleep 3; cap b-11-ask 0; log "ASK: front $(infront); $(texts 8 | cut -c1-200)"; has "package=\"$PKG\"" || { back 2; }; dump; has 'Попитай|Ask' || back 1.5; fi
  if bk_tap '=Кажи ми|Кажи ми, когато|Notify me'; then sleep 2; cap b-12-notify-on 0; bk_tap '=Ще ти кажем|Ще ти кажем, когато|We’ll notify|We will notify' && { sleep 2; cap b-13-notify-off 0; }; fi
  back 2
  link "$BOOK_GRP" >/dev/null; sleep 5; cap b-20-grouped 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap b-21-grouped-2 1.5
  log "BOOK grouped: $(texts 26 | cut -c1-600)"
  back 2
  log "BOOK: $(since_fatal book)"
}

# ---------------------------------------------------------------- events, gallery, the rest
events_section() {
  sec "E. Events: the list (month headers, „след N дни“), the calendar view, the next month, a leaf ($CAND)"
  mark ev
  link_pkg "$EVENTS_URL" >/dev/null; sleep 5; cal_checked || segment calendar
  dump; has 'content-desc="(List view|Изглед списък)"' && { tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
  cap e-01-list 1
  log "EVENTS list: hints [$(grep -oE 'text="(след|in) [0-9]+ [^"]*"' $OUT/ui.xml | head -4 | tr '\n' ' ')]; month headers [$(grep -oE 'text="(Януари|Февруари|Декември|Ноември|януари|декември|December|January)[^"]*"' $OUT/ui.xml | head -4 | tr '\n' ' ')]"
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 500; cap e-02-list-2 1.2
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 500; cap e-03-list-3 1.2
  top_of
  dump; has 'content-desc="(Calendar view|Изглед календар)"' && { tap content-desc '=Calendar view|=Изглед календар' >/dev/null; sleep 2.5; cap e-04-calendar 0; sw_left 200; sleep 2; cap e-05-calendar-next 0; tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
  if open_event 1; then cap e-06-leaf 1; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap e-07-leaf-2 1.5; back 2; fi
  leave
  log "EVENTS: $(since_fatal ev)"
}
gallery_section() {
  local p
  sec "G. Gallery: albums, an album, a photo, swipe ×3, back to the album and to the albums ($CAND)"
  mark gal
  if open_gallery && waitfor "$RX_GALLERY_LOADED" 40; then
    cap g-01-albums 1; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; cap g-02-albums-scrolled 1.2; top_of
    if open_album 1 && wait_cells 25; then
      sleep 3; cap g-03-album 0
      p=$(photo_cells | head -1)
      if [ -n "$p" ]; then a input tap $p; sleep 3.5; cap g-04-photo 0
        for k in 1 2 3; do sw_left 150; sleep 2.5; done; cap g-05-photo-swiped 0; log "VIEWER after 3 swipes: $(viewer_page)"
        back 2.5; cap g-06-back-album 0; fi
      back 2; cap g-07-back-albums 0
    else log "GALLERY: no album cells: $(texts 10 | cut -c1-200)"; fi
  else log "GALLERY: not loaded: $(texts 10 | cut -c1-200)"; fi
  leave
  log "GALLERY: $(since_fatal gal)"
}
misc_section() {
  local p
  sec "M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages ($CAND)"
  mark misc
  link "$SITE/kontakti" >/dev/null; sleep 5; cap m-01-contacts 0
  for p in 1 2 3; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 500; sleep 1.2; dump; has 'Работно време|Opening hours' && break; done; cap m-02-contacts-hours 0; back 2
  link "$SITE/load" >/dev/null; sleep 6; cap m-03-documents 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap m-04-documents-2 1.5; back 2
  if open_settings; then cap m-05-settings 1; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap m-06-settings-2 1.2
    settings_item '=Тема|=Theme' >/dev/null && { cap m-07-theme 2; back 1.5; }
    settings_item '=Език|=Language' >/dev/null && { cap m-08-language 2; back 1.5; }
    settings_item '=Размер на текста|=Text size' >/dev/null && { cap m-09-text-size 2; back 1.5; }
    settings_item 'Избери известията|Choose notifications' >/dev/null && { cap m-10-notifications 2.5; back 1.5; }
    settings_item '=За приложението|=About the app' >/dev/null && { cap m-11-about 2.5; back 1.5; }
    leave; fi
  if more_tile '=Съобщения|=Messages'; then cap m-12-messages 1
    dump; p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $((H/5)) $((H*80/100)) 120); [ -n "$p" ] && { a input tap $p; sleep 2.5; cap m-13-message 0; back 1.5; }
    leave; fi
  log "MISC: $(since_fatal misc)"
}
scan_section() {
  local p
  sec "SC. Scanner: manual entry of the ISBN-10 with X ($ISBN_X) ($CAND)"
  mark scan
  scanner; sleep 4; cap s-01-scanner 0
  if tap text "$L_MANUAL" >/dev/null; then sleep 2; dump
    p=$(xy class EditText); [ -n "$p" ] && { a input tap $p; sleep 1; }
    a input text "$ISBN_X"; sleep 1.5; cap s-02-typed 0
    log "SCAN manual field: [$(grep -oE 'text="[0-9Xx -]{9,}"' $OUT/ui.xml | head -1)]; texts $(texts 10 | cut -c1-240)"
    a input keyevent 66; sleep 4; dump
    if has 'class="android.widget.EditText"' && [ -n "$(xy text '=Търси|=Search')" ]; then tap text '=Търси|=Search' --last >/dev/null; sleep 4; fi
    cap s-03-result 0
    log "SCAN result for $ISBN_X: front $(infront); $(texts 14 | cut -c1-400)"
    log "    accepted as an ISBN: $(has 'Невалиден|невалиден|не е валиден|Invalid|not a valid' && echo 'NO (invalid code message)' || echo 'no invalid-code message')"
  else log "SCAN: no „$L_MANUAL“: $(texts 10 | cut -c1-200)"; fi
  back 2; back 2; leave
  log "SCAN: $(since_fatal scan)"
}
search_screen() {  # the Search screen from the top bar of Още: typing, the keyboard's Search key (helper kb keyboard)
  local it
  sec "SS. The Search screen (top bar of Още): „ва“ (many results) with the 280 dp test keyboard, then its Search key ($CAND)"
  mark ss
  ime_use kb
  leave; ready >/dev/null; tab more >/dev/null; sleep 2.5
  dump; tap content-desc '=Търсене|=Search' >/dev/null || { log "SEARCH SCREEN: no „Търсене“ in the top bar: $(texts 10 | cut -c1-200)"; ime_use default; return 1; }
  sleep 2.5; dump; tap class EditText >/dev/null; sleep 2
  ime_type "ва" 150; sleep 7
  it=$(imetop); cap ss-01-typed 0
  log "SEARCH SCREEN typed: IME $(ime_shown); keyboard top ${it:-?}; $(python3 $WY cover $OUT/ui.xml ${it:-x})"
  ime_action; sleep 2.5; cap ss-02-after-search-key 0
  log "SEARCH SCREEN after the Search key: IME $(ime_shown); keyboard top $(imetop); $(python3 $WY cover $OUT/ui.xml x); editor action: $(timeout 10 adb logcat -d -s PCIME:W 2>/dev/null | grep -i 'editor action' | tail -1 | cut -c1-160)"
  ime_use default
  back 1.5; leave
  log "SEARCH SCREEN: $(since_fatal ss)"
}
crawl_section() {
  local pg
  sec "F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back ($CAND)"
  : > $OUT/crawl-seen-home.txt; : > $OUT/crawl-seen-my.txt; : > $OUT/crawl-seen-more.txt; : > $OUT/crawl-seen-news.txt
  CRAWL_MAX=10
  for pg in 0 1 2 3 4; do t_ok "crawl home $pg" && crawl_page home $pg; done
  for pg in 0 1; do t_ok "crawl my $pg" && crawl_page my $pg; done
  for pg in 0 1 2 3; do t_ok "crawl more $pg" && crawl_page more $pg; done
  CRAWL_MAX=5; t_ok "crawl news" && crawl_page news 0
  log "CRAWL total: $(grep -c '^CRAWL .* → ' $SUM) targets opened; left the app: $(grep -c '^CRAWL .* → OTHER' $SUM); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt)"
}

# ---------------------------------------------------------------- part f: functional crawl
part_w30f() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg fn
  sec "F0. Tabs: Начало, Каталог, Моето, Новини, Още ($CAND)"
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap tab-$t 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 400; cap tab-$t-2 1.5; top_of; done
  t_ok homesearch && hs_back $(echo $CAND | tr -d .)
  w30_cfg fn
  t_ok crawl && crawl_section
  t_ok catalog && { sec "F2. Catalogue: Cyrillic search, clear, every sort order, filters ($CAND)"; fn_catalog; }
  t_ok catalog2 && cat_section
  t_ok book && book_section
  t_ok events && events_section
  t_ok gallery && gallery_section
  t_ok misc && misc_section
  t_ok join && w27_join2
  t_ok scan && scan_section
  t_ok search && w27_search
  t_ok searchscreen && search_screen
  w30_end
}

# ---------------------------------------------------------------- part v: dark, font 1.3, font 2.0
tour_extra() {  # after tour(): what it misses on 1.2.50 (the shelf chip), the scrubber, the Search screen, the book title
  local p
  cat_open
  shelf_on && { sleep 3; cap x-shelf 0; shelf_off; sleep 1.5; }
  if scrub_find; then cap x-scrubber 0; a input tap $(scrub_x) $(scrub_y К); sleep 3; cap x-scrub-K 0; [ "$SORTED" = 1 ] && sort_pick '=Най-подходящи|=Relevance' >/dev/null; fi
  link "$BOOK_OFF" >/dev/null; sleep 5; cap x-book-off-shelf 0
  log "BOOK TITLE ($CFG): $(python3 $WY nodes $OUT/ui.xml 'Белият детството' | head -2 | tr '\n' ' ')"
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap x-book-off-shelf-2 1.5; back 2
  link "$BOOK_GRP" >/dev/null; sleep 5; cap x-book-grouped 0; back 2
  link "$SITE/kontakti" >/dev/null; sleep 5; for p in 1 2 3; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 500; sleep 1.2; dump; has 'Работно време' && break; done; cap x-contacts-hours 0; back 2
  ready >/dev/null; tab more >/dev/null; sleep 2; dump
  tap content-desc '=Търсене|=Search' >/dev/null && { sleep 2.5; hide_ime; cap x-search-screen 0; back 1.5; back 1.5; }
  leave
}
part_w30v() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  sec "V1. Dark theme ($CAND)"
  dark yes; t_ok dark && { tour dark; tour_extra; }; dark no
  sec "V2. Font scale 2.0 ($CAND)"
  a settings put system font_scale 2.0; sleep 2; t_ok font200 && { tour font200; tour_extra; }
  sec "V3. Font scale 1.3 ($CAND)"
  a settings put system font_scale 1.3; sleep 2; t_ok font130 && { tour font130; tour_extra; }
  a settings put system font_scale 1.0
  w30_end
}

# ---------------------------------------------------------------- part s: 1.2.49 insets / keyboard / navigation guard against 1.2.48
nav3() {  # $1 — on | off: 3-button navigation (API 29+: the system overlay; API 26 has only the buttons)
  if [ "$SDK" -ge 29 ]; then
    if [ $1 = on ]; then a cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.threebutton >/dev/null 2>&1
    else a cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.gestural >/dev/null 2>&1; fi
    sleep 5
  fi
  log "NAV $1: overlays [$(a cmd overlay list 2>/dev/null | tr -d '\r' | grep -iE 'navbar' | tr -s ' ' | tr '\n' ' ')]; navigation_mode $(a settings get secure navigation_mode | tr -d '\r'); bar [$(a dumpsys window 2>/dev/null | tr -d '\r' | grep -m1 -oE 'type=navigationBars[^}]{0,80}frame=\[[0-9,]+\]\[[0-9,]+\]' | grep -oE 'frame=.*')]"
}
strip_tab() {  # $1 — label, $2 — tab: the gap between the list and the bottom bar at the top, scrolled, at the end
  local i n
  ready >/dev/null; tab $2 >/dev/null; sleep 3.5
  [ $2 = catalog ] && waitfor "$RX_RESULTS" 60 >/dev/null
  top_of; sleep 1
  for n in top mid end; do
    case $n in
      mid) for i in 1 2; do a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 500; sleep 1.2; done;;
      end) for i in 1 2 3 4 5 6 7 8; do sw_up 120; sleep 0.5; done; sleep 2;;
    esac
    dump; shot strip/$1-$2-$n >/dev/null; mkdir -p $OUT/strip; cp $OUT/ui.xml $OUT/strip/$1-$2-$n.xml
    log "STRIP $1 $2 ($n): $(python3 $WY strip $OUT/ui.xml $OUT/shots/strip/$1-$2-$n.png $W $H $DENS)"
  done
  top_of
}
strips() {  # $1 — label
  local t
  sec "S-$1. The strip between the list and the bottom bar: Каталог, Моето, Новини, Още"
  for t in catalog my news more; do strip_tab $1 $t; done
  leave
}
kb_forms() {  # $1 — label: the login form and the card form with the 280 dp test keyboard
  local p it
  sec "K-$1. Keyboard over the login form and the card form"
  ime_use kb
  leave; ready >/dev/null; tab my >/dev/null; sleep 2.5
  for p in 1 2 3; do dump; [ -n "$(xy text "$L_SIGNIN")" ] && break; sw_up 300; sleep 1; done
  if tap text "$L_SIGNIN" >/dev/null; then sleep 3; dump; p=$(xy --all class EditText | sed -n 1p)
    if [ -n "$p" ]; then a input tap $p; sleep 2.5; it=$(imetop); dump; shot kb/$1-login >/dev/null; cp $OUT/ui.xml $OUT/kb-$1-login.xml
      log "KB $1 login: IME $(ime_shown); keyboard top ${it:-?}; $(python3 $WY cover $OUT/ui.xml ${it:-x}); the sign-in button: [$(python3 $WY nodes $OUT/ui.xml '^(Вход|Sign in)$' | tail -1)]"
      a input swipe $((W/2)) $(( ${it:-$((H/2))} - 60 )) $((W/2)) $((H/5)) 600; sleep 1.5; dump; shot kb/$1-login-scrolled >/dev/null
      log "KB $1 login scrolled with the keyboard up: the sign-in button [$(python3 $WY nodes $OUT/ui.xml '^(Вход|Sign in)$' | tail -1)]; keyboard top $(imetop)"
    fi
    hide_ime; back 1.5; leave
  else log "KB $1: no „Вход“ on Моето"; fi
  card_screen; sleep 2; dump; log "KB $1 card screen: $(texts 12 | cut -c1-300)"
  p=$(xy --all class EditText | sed -n 1p)
  if [ -z "$p" ]; then tap text 'Добави|Въведи|Add|Enter' >/dev/null && { sleep 2.5; dump; p=$(xy --all class EditText | sed -n 1p); }; fi
  if [ -n "$p" ]; then a input tap $p; sleep 2.5; it=$(imetop); dump; shot kb/$1-card >/dev/null; cp $OUT/ui.xml $OUT/kb-$1-card.xml
    log "KB $1 card form: IME $(ime_shown); keyboard top ${it:-?}; $(python3 $WY cover $OUT/ui.xml ${it:-x}); buttons [$(python3 $WY nodes $OUT/ui.xml '^(Запази|Добави|Save|Add)' | tr '\n' ' ' | cut -c1-200)]"
  else log "KB $1 card: no text field: $(texts 12 | cut -c1-300)"; fi
  hide_ime; back 1.5; leave
  ime_use default
}
dback() {  # $1 — label: Settings, then (a) two taps on the top-bar „Назад“ at once, (b) two system Back key presses
  # in one input command → which tab? Then a double tap on the Settings row → one screen or two?
  local k r p i
  sec "D-$1. Double „Назад“ on Settings (expected: Още): the top-bar arrow (the guarded action) and the system Back key; double tap on the Settings row"
  leave
  for k in 1 2 3; do
    open_settings || break
    sleep 2.5; dump; p=$(xy content-desc '=Назад|=Back' --maxy $((H/4)))
    [ -n "$p" ] || { log "DBACK-ARROW $1 #$k: no „Назад“ arrow: $(texts 4 | cut -c1-100)"; leave; continue; }
    a "input tap $p & input tap $p"; sleep 3.5
    r=$(seltab); shot dback/$1-arrow-$k >/dev/null
    log "DBACK-ARROW $1 #$k: two taps on „Назад“ @ $p at once: front $(infront); selected tab [$r] $([ "$r" = 'Още' ] && echo '— More (OK)' || echo '— NOT More'); $(texts 4 | cut -c1-120)"
    has "package=\"$PKG\"" || { launch >/dev/null; sleep 4; dismiss; }
    leave
  done
  for k in 1 2 3; do
    open_settings || break
    sleep 2.5; dump; has "$RX_BACK" || log "DBACK-KEY $1 #$k: (Settings not open? $(texts 4 | cut -c1-100))"
    a input keyevent 4 4; sleep 3.5
    r=$(seltab); shot dback/$1-key-$k >/dev/null
    log "DBACK-KEY $1 #$k: two system Back key presses (one input command): front $(infront); selected tab [$r] $([ "$r" = 'Още' ] && echo '— More (OK)' || echo '— NOT More'); $(texts 4 | cut -c1-120)"
    has "package=\"$PKG\"" || { launch >/dev/null; sleep 4; dismiss; }
    leave
  done
  ready >/dev/null; tab more >/dev/null; sleep 2.5
  for i in 1 2 3 4 5; do dump; p=$(xy text '=Settings|=Настройки'); [ -n "$p" ] && break; sw_up 300; sleep 1; done
  if [ -n "$p" ]; then
    a "input tap $p & input tap $p"; sleep 3.5; dump; log "DTAP $1: after a double tap on „Настройки“: $(texts 4 | cut -c1-100)"
    p=$(xy content-desc '=Назад|=Back' --maxy $((H/4))); [ -n "$p" ] && a input tap $p || back 1; sleep 2.5; dump; r=$(python3 $WY seltab $OUT/ui.xml)
    log "DTAP $1: after ONE „Назад“: $(has "$RX_BACK" && echo "still on a screen ($(texts 3 | cut -c1-80)) — Settings was opened TWICE" || echo "on the tab [$r] — one screen")"
    shot dback/$1-dtap >/dev/null
  fi
  leave
}
cutout() {  # $1 — label: a tall display cutout, landscape (the cutout on the side): Home, Каталог, a book, Search
  local o
  [ "$SDK" -ge 29 ] || return 0
  sec "CU-$1. Display cutout (emulated), landscape"
  o=$(a cmd overlay list 2>/dev/null | tr -d '\r' | grep -oE 'com\.android\.internal\.display\.cutout\.emulation\.(tall|corner|double)' | head -1)
  [ -n "$o" ] || { log "CUTOUT: no emulation overlay: $(a cmd overlay list 2>/dev/null | tr -d '\r' | grep -i cutout | tr '\n' ' ' | cut -c1-200)"; return 0; }
  a cmd overlay enable-exclusive --category $o >/dev/null 2>&1 || a cmd overlay enable $o; sleep 4
  log "CUTOUT $o: $(a dumpsys window 2>/dev/null | tr -d '\r' | grep -m1 -oE 'DisplayCutout\{[^}]{0,160}' )"
  rot 1; ft_app_restart; dims
  ready >/dev/null; tab home >/dev/null; sleep 3; dump; shot cutout/$1-home >/dev/null; cp $OUT/ui.xml $OUT/cutout-$1-home.xml
  log "CUTOUT $1 home: left edges [$(python3 $WY nodes $OUT/ui.xml '^(Начало|Каталог|Още|Търси книга)' | awk -F'|' '{print $2 $3}' | tr '\n' ' ' | cut -c1-300)]"
  cat_open; dump; shot cutout/$1-catalog >/dev/null; cp $OUT/ui.xml $OUT/cutout-$1-catalog.xml
  log "CUTOUT $1 catalogue: [$(python3 $WY nodes $OUT/ui.xml '^(Каталог|Начало)$|Търси навсякъде' | awk -F'|' '{print $2 $3}' | tr '\n' ' ' | cut -c1-300)]"
  link "$BOOK_URL" >/dev/null; sleep 5; dump; shot cutout/$1-book >/dev/null
  log "CUTOUT $1 book: back arrow [$(xy --bounds content-desc '=Назад|=Back')]"
  back 2
  rot 0
  a cmd overlay disable $o >/dev/null 2>&1; sleep 3; ft_app_restart
}
part_w30s() {
  local r
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w30c
  ime_init
  nav3 on
  sec "S0. 1.2.48 ($(cut -c1-90 apk-base-ref.txt)) — fresh install"
  inst app-base.apk base apk-base-ref.txt || { log "BASE install failed — part stops"; w30_end; return; }
  CAND=1.2.48
  warmup; w30_cfg nav148
  strips 148
  t_ok kb148 && { CFG=kb148; search_screen; kb_forms 148; }
  t_ok dback148 && dback 148
  t_ok hb148 && hs_back 148
  t_ok cutout148 && cutout 148
  sec "S1. adb install -r of 1.2.49 over 1.2.48 (data kept)"
  mark upd49
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt)
  launch >/dev/null; sleep 6; dismiss; ready >/dev/null; log "first launch of 1.2.49: $(since_fatal upd49)"
  w30_cfg nav149
  strips 149
  t_ok kb149 && { CFG=kb149; search_screen; kb_forms 149; }
  t_ok dback149 && dback 149
  t_ok hb149 && hs_back 149
  t_ok cutout149 && cutout 149
  if [ "$SDK" -ge 29 ] && t_ok gesture; then
    sec "S2. 1.2.49 with gesture navigation (for reference)"
    nav3 off; ft_app_restart; w30_cfg gest149
    for t in catalog more; do strip_tab gest149 $t; done
    nav3 on
  fi
  a svc power stayon false
  w30_end
}

# ---------------------------------------------------------------- part h: holidays, date formats
hol_widget() {  # $1 — label: nudge the widget, read its lines
  log "nudge: $(a am broadcast -a org.chyavorec.app.widget.OPEN_STATUS -n $PKG/org.chyavorec.app.widget.ChitalishteWidgetReceiver 2>&1 | tr -d '\r' | tail -1)"
  sleep 3; wd_state hol-$1
  log "WIDGET $1 texts: $(python3 $H_/find.py $OUT/ui.xml --widget-texts $PKG | tr '\n' '|' | cut -c1-500)"
  log "WIDGET $1 holiday line: $(grep -oE 'text="[^"]*(Затворено|Отворено|Затваря|Отваря|празник)[^"]*"' $OUT/ui.xml | head -3 | tr '\n' ' ')"
}
hol_at() {  # $1 — label, $2 — MMDDhhmmYYYY.ss
  sec "H-$1. Clock $2 (Europe/Sofia): Home, a book, Contacts, the widget"
  set_date $2; w29_sysdlg
  h_scan $1
  log "HOLIDAY $1: Home/book/Contacts mention „празник“: $(grep -l 'празник\|Празник' $OUT/hours/$1-*.xml 2>/dev/null | xargs -r -n1 basename | tr '\n' ' ')"
  hol_widget $1
}
date_views() {  # $1 — label: book pages, the events list and a leaf → the date formats
  local f
  sec "DT-$1. Date formats: book pages, events list, a leaf ($(a cmd locale get-app-locales $PKG 2>/dev/null | tr -d '\r' | grep -oE '\[[^]]*\]'))"
  mkdir -p $OUT/dates/$1
  link "$BOOK_URL" >/dev/null; sleep 5; dump; cp $OUT/ui.xml $OUT/dates/$1/book-1.xml; shot dates/$1-book-1 >/dev/null
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 500; sleep 1.5; dump; cp $OUT/ui.xml $OUT/dates/$1/book-2.xml; shot dates/$1-book-2 >/dev/null
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 500; sleep 1.5; dump; cp $OUT/ui.xml $OUT/dates/$1/book-3.xml
  back 2
  link "$BOOK_GRP" >/dev/null; sleep 5; dump; cp $OUT/ui.xml $OUT/dates/$1/book-grp-1.xml; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 500; sleep 1.5; dump; cp $OUT/ui.xml $OUT/dates/$1/book-grp-2.xml; back 2
  log "DATES $1 book pages:"; python3 $WY dates $OUT/dates/$1/book-*.xml | tee -a $SUM
  link_pkg "$EVENTS_URL" >/dev/null; sleep 5; cal_checked || segment calendar
  dump; has 'content-desc="(List view|Изглед списък)"' && { tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
  dump; cp $OUT/ui.xml $OUT/dates/$1/events-1.xml; shot dates/$1-events >/dev/null
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; sleep 1.5; dump; cp $OUT/ui.xml $OUT/dates/$1/events-2.xml
  log "DATES $1 events list:"; python3 $WY dates $OUT/dates/$1/events-*.xml | tee -a $SUM
  if open_event 1; then cp $OUT/ui.xml $OUT/dates/$1/leaf-1.xml; shot dates/$1-leaf >/dev/null; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; sleep 1.5; dump; cp $OUT/ui.xml $OUT/dates/$1/leaf-2.xml; back 2
    log "DATES $1 event leaf:"; python3 $WY dates $OUT/dates/$1/leaf-*.xml | tee -a $SUM; fi
  link_pkg "$SITE/news" >/dev/null; sleep 4; segstate | grep -q 'News\[checked=true' || segment news; dump; cp $OUT/ui.xml $OUT/dates/$1/news-1.xml
  log "DATES $1 news list:"; python3 $WY dates $OUT/dates/$1/news-1.xml | tee -a $SUM
  leave
}
loans_dates() {  # $1 — label: the devDebug of this part, the demo sign-in, loans / Home card / history → dates
  sec "L-$1. Loans with the demo sign-in (devDebug: $(cut -c1-90 apk-dev-ref.txt 2>/dev/null))"
  [ -f app-dev.apk ] || { log "LOANS: app-dev.apk missing — skipped"; return 1; }
  dev_install
  ft_app_restart
  if dv_login; then
    mkdir -p $OUT/dates/$1
    open_link_dev my/loans; sleep 3; dump; cp $OUT/ui.xml $OUT/dates/$1/loans-1.xml; eshot dates-$1-loans-1 >/dev/null
    a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; sleep 1.5; dump; cp $OUT/ui.xml $OUT/dates/$1/loans-2.xml; eshot dates-$1-loans-2 >/dev/null
    log "LOANS $1: $(texts 30 | cut -c1-700)"
    log "DATES $1 loans:"; python3 $WY dates $OUT/dates/$1/loans-*.xml | tee -a $SUM
    back 1.5; leave
    tab home >/dev/null; sleep 3; dump; cp $OUT/ui.xml $OUT/dates/$1/home-1.xml; eshot dates-$1-home >/dev/null
    log "DATES $1 Home (the loan card):"; python3 $WY dates $OUT/dates/$1/home-1.xml | tee -a $SUM
    open_link_dev my/history 5; dump; cp $OUT/ui.xml $OUT/dates/$1/history-1.xml
    log "DATES $1 history:"; python3 $WY dates $OUT/dates/$1/history-1.xml | tee -a $SUM
    back 1.5; leave
  fi
  a am force-stop $PKG
  use_pkg org.chyavorec.app
}
part_w30h() {
  local r
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w30c
  w29_tz
  sec "H0. 1.2.48 ($(cut -c1-90 apk-base-ref.txt)) — fresh install, the main widget"
  inst app-base.apk base apk-base-ref.txt || { log "BASE install failed — part stops"; w30_end; return; }
  CAND=1.2.48
  set_date 122510002026.00; w29_sysdlg
  warmup
  w30_cfg hol148
  pin_from_settings 'Добави уиджета|Add the .* widget|Add the widget' main
  hol_at b48-dec25 122510002026.00
  set_date 122310002026.00; ft_app_restart
  t_ok dates148 && date_views b48-bg
  sec "H1. adb install -r of 1.2.49 over 1.2.48 (the widget stays)"
  mark upd49
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt)
  launch >/dev/null; sleep 6; dismiss; ready >/dev/null; log "first launch of 1.2.49: $(since_fatal upd49)"
  w30_cfg hol149
  hol_at n49-dec25 122510002026.00
  hol_at n49-dec24 122410002026.00
  hol_at n49-dec23 122310002026.00
  t_ok dates149 && date_views n49-bg
  t_ok dates149en && { ft_lang en-US; ft_app_restart; date_views n49-en; ft_lang bg-BG; ft_app_restart; }
  t_ok loans && loans_dates n49
  ft_date_restore; ft_app_restart
  a svc power stayon false
  w30_end
}

# ---------------------------------------------------------------- part o: owner screenshots of 1.2.50
o_gallery_open() {  # the photo growing from its tile: a recording, 3 frames of the transition, before / after
  local p d f
  if open_gallery && waitfor "$RX_GALLERY_LOADED" 40; then
    ocap gal-01-albums 1; a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*45/100)) 600; ocap gal-02-albums-title-collapsed 1.2; top_of
    if open_album 1 && wait_cells 25; then
      sleep 4; ocap gal-03-album-before 0
      p=$(photo_cells | sed -n 2p); [ -n "$p" ] || p=$(photo_cells | head -1)
      d=$OUT/gal-rec-$CFG; mkdir -p $d; a rm -f /sdcard/g.mp4
      adb shell screenrecord --time-limit 5 --size 720x1600 --bit-rate 8000000 /sdcard/g.mp4 >/dev/null 2>&1 & local rp=$!
      sleep 1.8; a input tap $p; wait $rp 2>/dev/null; sleep 1
      timeout 40 adb pull /sdcard/g.mp4 $d/open.mp4 >/dev/null 2>&1
      if [ -s $d/open.mp4 ]; then
        mkdir -p $d/frames; ffmpeg -loglevel error -i $d/open.mp4 -vf fps=30 -q:v 3 $d/frames/f%03d.jpg
        log "GALLERY OPEN ($CFG): $(python3 $WY pick3 $d/frames $OUT/shots/owner/$CFG gal-04-opening)"
        mkdir -p $OUT/frames/gal-open-$CFG; ls $d/frames/*.jpg 2>/dev/null | awk 'NR % 2 == 1' | head -60 | xargs -r -I{} cp {} $OUT/frames/gal-open-$CFG/
        jsheets $OUT/frames/gal-open-$CFG >/dev/null 2>&1
        rm -rf $d/frames
      else log "GALLERY OPEN ($CFG): no recording"; fi
      sleep 1; ocap gal-05-photo-after 0
      back 0.2; sleep 0.15; shot owner/$CFG/gal-06-closing-mid >/dev/null; sleep 2; ocap gal-07-back-in-album 0
      rm -f $d/open.mp4
    fi
    leave
  else log "OWNER gallery: not loaded"; fi
}
o_set() {  # $1 — full | brief
  local i p
  sec "O-$CFG. Screenshots for the owner ($(cfg_desc))"
  mark own-$CFG
  # book page
  link "$BOOK_URL" >/dev/null; sleep 5; ocap book-01-on-shelf 0
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 500; ocap book-02-on-shelf-scrolled 1.5
  bk_tap '=Библиографски данни|=Bibliographic details' && { sleep 2; ocap book-03-details-open 0; }
  back 2
  link "$BOOK_OFF" >/dev/null; sleep 5; ocap book-04-off-shelf-ask-notify 0; back 2
  link "$BOOK_GRP" >/dev/null; sleep 5; ocap book-05-grouped-copies 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 500; ocap book-06-grouped-scrolled 1.5; back 2
  # catalogue
  cat_open; ocap cat-01-list 0
  if scrub_find; then ocap cat-02-list-scrubber 0
    scrub_drag owner/$CFG/cat-03-scrubber-drag-bubble В Н; sleep 2; ocap cat-04-after-drag 0
    [ "$SORTED" = 1 ] && sort_pick '=Най-подходящи|=Relevance' >/dev/null
  else log "OWNER: no scrubber"; fi
  cat_type "Белият"; ocap cat-05-grouped-rows 0; cat_clear
  [ $1 = full ] && { shelf_on && { sleep 3; ocap cat-06-shelf 0; shelf_off; }; }
  # Home with „Най-търсени“
  ready >/dev/null; tab home >/dev/null; sleep 3; top_of; ocap home-01-top 0
  for i in $(seq 1 10); do dump; has 'Най-търсени|Most searched|Място 1|Place 1' && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 600; sleep 1.2; done
  p=$(python3 $WY nodes $OUT/ui.xml 'Най-търсени|Most searched' | head -1 | cut -d' ' -f2)
  [ -n "$p" ] && [ "$p" -gt $((H*45/100)) ] && { a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*35/100)) 600; sleep 1.2; }
  ocap home-02-naj-tarseni 0.5
  log "HOME ranking: $(python3 $WY nodes $OUT/ui.xml 'Най-търсени|Място [0-9]' | cut -d'|' -f2 | tr '\n' ',' | cut -c1-300)"
  top_of
  # Още
  ready >/dev/null; tab more >/dev/null; sleep 2.5; top_of; ocap more-01 0
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 600; ocap more-02-scrolled 1.5
  [ $1 = full ] && { a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 600; ocap more-03-end 1.5; }
  # Settings: the large title expanded / collapsed
  if open_settings; then ocap settings-01-title-expanded 1; a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*45/100)) 700; ocap settings-02-title-collapsing 1.2
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 600; ocap settings-03-title-collapsed 1.2; leave; fi
  # events: sticky month headers
  link_pkg "$EVENTS_URL" >/dev/null; sleep 5; cal_checked || segment calendar
  dump; has 'content-desc="(List view|Изглед списък)"' && { tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
  ocap events-01-list 1
  for i in 1 2 3; do a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*48/100)) 700; sleep 1.2; ocap events-0$((i + 1))-scrolled-sticky 0; done
  top_of; leave
  # contacts: the hours table (and the large title)
  link "$SITE/kontakti" >/dev/null; sleep 5; ocap contacts-01-title-expanded 0
  for i in 1 2 3 4; do a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*45/100)) 600; sleep 1.2; dump; has 'Работно време|Opening hours' && break; done
  p=$(python3 $WY nodes $OUT/ui.xml '^(Работно време|Opening hours)$' | head -1 | cut -d' ' -f2)
  [ -n "$p" ] && [ "$p" -gt $((H*40/100)) ] && { a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*30/100)) 600; sleep 1.2; }
  ocap contacts-02-hours-table 0.5; back 2
  if [ $1 = full ]; then
    link "$SITE/load" >/dev/null; sleep 6; ocap documents-01-title-expanded 0; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 600; ocap documents-02-title-collapsed 1.2; back 2
    more_tile '=Съобщения|=Messages' && { ocap messages-01-title-expanded 1; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 600; ocap messages-02-scrolled 1.2; leave; }
  fi
  # gallery: the photo grows from its tile
  o_gallery_open
  # Моето (guest)
  ready >/dev/null; tab my >/dev/null; sleep 3; ocap my-01-guest 0
  log "OWNER $CFG: $(since_fatal own-$CFG)"
}
o_loans() {  # $1 — label: devDebug 1.2.50 with the demo sign-in: Моето, loans, Home (FLAG_SECURE → emulator screenshots)
  sec "OL-$1. My › loans (devDebug of 1.2.50, demo sign-in DEMO-0001)"
  oeshot my-signed-in-01
  open_link_dev my/loans; sleep 3; oeshot loans-01
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 600; sleep 1.5; oeshot loans-02-scrolled
  log "LOANS ($CFG): $(texts 30 | cut -c1-700)"
  back 1.5; leave
  tab home >/dev/null; sleep 3; oeshot home-loan-card
  ready >/dev/null; tab my >/dev/null; sleep 3; oeshot my-signed-in-02
}
part_w30o() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg phone-light
  o_set full
  t_ok dark && { ft_night yes; ft_app_restart; w30_cfg phone-dark; o_set brief; ft_night no; ft_app_restart; }
  t_ok font2 && { a settings put system font_scale 2.0; ft_app_restart; w30_cfg phone-font200
    link "$BOOK_URL" >/dev/null; sleep 5; ocap book-01 0; back 2; link "$BOOK_OFF" >/dev/null; sleep 5; ocap book-02-off-shelf 0; back 2
    cat_open; ocap cat-01 0; ready >/dev/null; tab more >/dev/null; sleep 2; ocap more-01 0
    a settings put system font_scale 1.0; ft_app_restart; }
  if t_ok loans && [ -f app-dev.apk ]; then
    dev_install; ft_app_restart
    if dv_login; then
      w30_cfg phone-light; o_loans light
      ft_night yes; ft_app_restart; w30_cfg phone-dark; o_loans dark; ft_night no
    else log "OWNER loans: the demo sign-in failed — no signed-in reader"; fi
    a am force-stop $PKG; use_pkg org.chyavorec.app
  else log "OWNER loans: no devDebug build (app-dev.apk) — no signed-in reader"; fi
  w30_end
}

# ---------------------------------------------------------------- part t: tablet
t_rot() {  # $1 — label: the current screen in landscape, portrait, landscape again
  rot 1; sleep 2; cap r-$1-land 0
  rot 0; sleep 3; cap r-$1-port 0
  rot 1; sleep 3; cap r-$1-land2 0
  log "ROTATE $1: front $(infront); $(since_fatal rot)"
}
t_rotations() {  # rotation on every main screen
  sec "TR-$CFG. Rotation on every main screen ($CAND)"
  mark rot
  rot 1; ready >/dev/null
  tab home >/dev/null; sleep 3; t_rot home
  cat_open; t_rot catalog
  shelf_on && { sleep 3; t_rot shelf; shelf_off; sleep 1; }
  dump; p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $(results_top) $((H*85/100)) 100); [ -n "$p" ] && { a input tap $p; sleep 4; t_rot catalog-book; back 2; }
  link "$BOOK_URL" >/dev/null; sleep 5; t_rot book; back 2
  ready >/dev/null; tab my >/dev/null; sleep 3; t_rot my
  link_pkg "$SITE/news" >/dev/null; sleep 4; t_rot news
  open_article && { sleep 2; t_rot article; back 2; }
  link_pkg "$EVENTS_URL" >/dev/null; sleep 5; cal_checked || segment calendar; t_rot events
  open_event 1 && { t_rot event-leaf; back 2; }
  ready >/dev/null; tab more >/dev/null; sleep 3; t_rot more
  if open_gallery && waitfor "$RX_GALLERY_LOADED" 40; then t_rot gallery
    if open_album 1 && wait_cells 25; then sleep 2; t_rot album; p=$(photo_cells | head -1); [ -n "$p" ] && { a input tap $p; sleep 3; t_rot photo; back 2; }; back 2; fi
    leave; fi
  open_settings && { t_rot settings; leave; }
  link "$SITE/kontakti" >/dev/null; sleep 5; t_rot contacts; back 2
  ready >/dev/null; tab more >/dev/null; sleep 2; dump; tap content-desc '=Търсене|=Search' >/dev/null && { sleep 2.5; hide_ime; t_rot search; back 1.5; back 1.5; }
  scanner; sleep 4; t_rot scanner; back 2
  leave
  log "ROTATIONS $CFG: $(since_fatal rot)"
}
part_w30t() {
  local p
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  sec "T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape (1280x800 dp) — 1.2.50"
  a wm size 1600x2560; a wm density 320; sleep 4; rot 1; ft_app_restart; w30_cfg tablet-land
  log "TABLET: $(cfg_desc)"
  o_set brief
  t_ok rot50 && { w30_cfg tablet-rot50; t_rotations; }
  t_ok dark50 && { ft_night yes; ft_app_restart; w30_cfg tablet-land-dark
    ready >/dev/null; tab home >/dev/null; sleep 3; cap d-home 0; cat_open; cap d-catalog 0
    link "$BOOK_URL" >/dev/null; sleep 5; cap d-book 0; back 2; ready >/dev/null; tab more >/dev/null; sleep 2; cap d-more 0
    ft_night no; ft_app_restart; }
  if t_ok tablet49 && [ -f app49.apk ]; then
    sec "T1. 1.2.49 on the tablet (fresh install): rotation on every main screen"
    rot 0; a wm size reset; a wm density reset; sleep 3
    inst app49.apk n49 apk49-ref.txt; CAND=$(cut -d' ' -f1 apk49-ref.txt)
    a wm size 1600x2560; a wm density 320; sleep 4; rot 1
    launch >/dev/null; sleep 6; dismiss; ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 150 >/dev/null
    w30_cfg tablet-rot49; t_rotations
  fi
  rot 0; a wm size reset; a wm density reset; sleep 3; dims
  w30_end
}

# ---------------------------------------------------------------- part u: upgrade 1.2.48 → 1.2.50 with data
part_w30u() {
  local r s
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w30c
  w29_tz
  sec "U0. Install 1.2.48 ($(cut -c1-90 apk-base-ref.txt)) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia"
  set_date 121310002026.00
  inst app-base.apk base apk-base-ref.txt || { log "BASE install failed — part stops"; w30_end; return; }
  CAND=1.2.48
  w30_cfg base
  launch >/dev/null; sleep 8; dismiss; ready; dims
  warmup
  sec "U1. On 1.2.48: bells on Игнажден (20.12) and Силивистри (15.01); „Искам да прочета“ on two books; theme dark in Settings? (no — data only)"
  bell_set "$T_IGN" b-bell-ignazhden; leave
  bell_set "$T_SIL" b-bell-silivistri; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added" || log "WANT: 399560 not added"
  want_add "$BOOK_GRP" && log "WANT: $INV_GRP added" || log "WANT: $INV_GRP not added"
  if open_want_list; then cap b-want-list 1; log "WANT list on 1.2.48: $(texts 14 | cut -c1-300)"; fi
  leave
  a am force-stop $PKG; sleep 2
  w29_pull before
  sec "U2. adb install -r of 1.2.50 over 1.2.48, then the first launch"
  mark upd-pre
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1)
  log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt)
  sleep 3
  mark upd-first
  w30_cfg upgraded
  r=$(launch | tr '\n' ' '); log "first launch after the update: $r"
  sleep 4; wn36 01-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  sleep 2; dismiss; ready >/dev/null; cap u-01-first-screen 0
  sleep 20
  log "UPGRADE first launch: $(since_fatal upd-first); process $(a pidof $PKG | tr -d '\r')"
  w29_pull after-open
  sec "U3. After the update: the bells in the UI, „Искам да прочета“, every tab"
  ev_open "$T_IGN" && { s=$(bell_state); cap u-leaf-ignazhden 0; log "UPGRADE bell Игнажден: $s (expected SET)"; }; leave
  ev_open "$T_SIL" && { s=$(bell_state); cap u-leaf-silivistri 0; log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then cap u-want-list 1; log "WANT list on 1.2.50: $(texts 14 | cut -c1-300)"; fi
  leave
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap u-tab-$t 0; done
  a am force-stop $PKG; sleep 1; w29_pull after-ui
  log "UPGRADE: $(since_fatal upd-pre)"
  ft_date_restore; ft_app_restart
  a svc power stayon false
  w30_end
}

part_w30c() {
  case "$W30C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  case $PART in
    w30f*) part_w30f;;
    w30v*) part_w30v;;
    w30s*) part_w30s;;
    w30h*) part_w30h;;
    w30o*) part_w30o;;
    w30t*) part_w30t;;
    w30u*) part_w30u;;
  esac
  return 0
}
