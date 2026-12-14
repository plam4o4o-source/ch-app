# TEMPORARY (debug/w30-check; results in emulator-results/v150final): the final check of the 1.2.50 candidate
# 616e755e (wave31/integ) before the release — the fixes added after 28b78c0a (emulator-results/v149-150check):
#   1. the book fact strip: „бълг.“ in the 4-column strip at font 1.0 (no mid-word break), long call numbers, font 2.0
#   2. the Home search on API 26: system Back (keyboard, then the search), the in-app arrow, opening again; on API 36
#      also the predictive back gesture
#   3. fast double system Back on Settings → Още; a single Back everywhere; predictive back from a book page (API 36)
#   4. the catalogue chip row at font 1.0: end margin after „Полица“, „Нови постъпления“ whole
#   5. crash crawl of every tab and the main screens (part_w30f), tablet rotation (t_rotations of w30c.sh)
# Loaded by run.sh after w30c.sh; uses the functions of the older parts. Build: prodRelease (minified) x86_64 of
# 616e755e, package org.chyavorec.app, throwaway key, versionCode 2001000.
# Parts: w31k_26 / w31k_36x — items 1–4; w31f_26 / w31f_36x — the crawl; w31t_36x — tablet rotation.
W31C_PARTS=" w31k_26 w31k_36x w31f_26 w31f_36x w31t_36x w31h_26 w31h_36x "
W20_PARTS="$W20_PARTS $W31C_PARTS"
W31=$H_/w31c.py
# Books for the fact strip: 136 „Белият детството“ (the v149-150 break „българск / и“), 399560 (on the shelf), and the
# longest call numbers in the catalogue (ЦБ/949.72.052.2/Б 26 …), one with UDC D8, one in English, one in German.
FACT_INVS="136 399560 399663 399657 399514 399633 399665 312"

w31_scr() { dump; echo "tab [$(python3 $WY seltab $OUT/ui.xml)] front $(infront) IME $(ime_shown | sed 's/mInputShown=//') $(python3 $W31 screen $OUT/ui.xml | cut -c1-260)"; }
# The system back gesture (gesture navigation, API 29+): a swipe from the left edge.
gback() { a input swipe 3 $((H/2)) $((W*45/100)) $((H/2)) ${1:-250}; sleep ${2:-2}; }
# A slow back gesture from the left edge, held at ~40 % for a screenshot ($1 — shot name), then released.
gback_held() {
  local k x y=$((H/2))
  a input motionevent DOWN 3 $y >/dev/null 2>&1
  for k in 1 2 3 4 5 6 7 8; do x=$(( 3 + (W*40/100) * k / 8 )); a input motionevent MOVE $x $y >/dev/null 2>&1; sleep 0.08; done
  sleep 0.5; shot $1 >/dev/null
  a input motionevent UP $x $y >/dev/null 2>&1
}
gest_on() { [ "$SDK" -ge 29 ] && nav3 off; }

# ---------------------------------------------------------------- 1. the fact strip
fact_book() {  # $1 — inventory number, $2 — label (font): the strip of one book page
  local i n
  link "$SITE/elektronen-katalog?inv=$1" >/dev/null; sleep 5
  for i in 1 2 3 4; do
    dump
    if has 'text="(Година|Език|Сигнатура|Раздел)"'; then
      n=$(python3 $WY nodes $OUT/ui.xml '^(Език|Година|Сигнатура|Раздел)$' | awk -F'|' '{print $3}' | grep -oE '[0-9]+\)$' | tr -d ')' | sort -n | tail -1)
      [ -n "$n" ] && [ "$n" -lt $((H*88/100)) ] && break
    fi
    a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*45/100)) 600; sleep 1.5
  done
  sleep 1; shot facts/$2-$1 >/dev/null; dump; mkdir -p $OUT/facts; cp $OUT/ui.xml $OUT/facts/$2-$1.xml
  log "FACTS-BOOK $2 inv $1: $(texts 3 | cut -c1-120)"
  log "$(python3 $W31 facts $OUT/ui.xml $OUT/shots/facts/$2-$1.png $OUT/shots/facts/crops $2-$1 2>&1 | cut -c1-900)"
  [ -f $OUT/shots/facts/crops/$2-$1-lang-value.png ] && log "    OCR of the language value: [$(python3 $W31 ocr $OUT/shots/facts/crops/$2-$1-lang-value.png 2>&1 | head -1 | cut -c1-80)]"
  back 2
}
facts_section() {  # $1 — font label: every book of FACT_INVS
  local inv
  sec "K1-$1. Book fact strip ($(cfg_desc)): $FACT_INVS"
  mark facts-$1
  for inv in $FACT_INVS; do fact_book $inv $1; done
  leave
  log "FACTS $1: $(since_fatal facts-$1)"
}

# ---------------------------------------------------------------- 4. the catalogue chip row
chips_section() {
  local s
  sec "K4. Catalogue chip row at font $(a settings get system font_scale | tr -d '\r'): „Най-подходящи ▾ / Филтри / Полица“, then each sort order"
  mark chips
  cat_open; top_of; sleep 1.5; shot chips/01-default >/dev/null; dump; mkdir -p $OUT/chips; cp $OUT/ui.xml $OUT/chips/01-default.xml
  log "$(python3 $W31 chips $OUT/ui.xml $OUT/shots/chips/01-default.png $OUT/shots/chips/crops 01-default $W $DENS 2>&1 | cut -c1-900)"
  local i=0 n
  for s in 'Нови постъпления' 'Година (стари първо)' 'Година (нови първо)' 'Заглавие (А–Я)' 'Автор (А–Я)' 'Най-подходящи'; do
    i=$((i + 1)); sort_pick "=$s" || continue
    top_of; sleep 1.5; n=$i
    shot chips/sort-$n >/dev/null; dump; cp $OUT/ui.xml $OUT/chips/sort-$n.xml
    log "CHIPS sort „$s“: content-desc [$(grep -oE 'content-desc="Подреждане[^"]*"' $OUT/ui.xml | head -1)]"
    log "$(python3 $W31 chips $OUT/ui.xml $OUT/shots/chips/sort-$n.png $OUT/shots/chips/crops sort-$n $W $DENS 2>&1 | cut -c1-900)"
  done
  leave
  log "CHIPS: $(since_fatal chips)"
}

# ---------------------------------------------------------------- 2. the Home search and Back
# Run 1 (API 36): uiautomator dump failed now and then while the expanded search was open (the screen not idle), which
# read as „closed“ / „did not open“ (the screenshots show it open) — the dump is retried, and a failed one is reported.
dumpr() { dump && return 0; sleep 1; dump && return 0; sleep 2; dump && return 0; sleep 3; dump; }
hs_open_home() {  # Начало at the top, tap the search pill → 0 when the expanded search is open
  leave; ready >/dev/null; tab home >/dev/null; sleep 2.5; top_of; sleep 1
  dump; hs_open && { log "(the Home search was already open)"; return 0; }
  tap text "$L_HOMESEARCH" >/dev/null || { log "HS: no Home search pill: $(texts 6 | cut -c1-160)"; return 1; }
  sleep 2.5; dumpr; hs_open
}
hs_state() { dumpr || { echo "UI DUMP FAILED (4 tries); IME $(ime_shown | sed 's/mInputShown=//')"; return; }; echo "search $(hs_open && echo OPEN || echo closed); IME $(ime_shown | sed 's/mInputShown=//'); tabs $(has 'text="(Начало|Home)"' && has 'text="(Още|More)"' && echo visible || echo hidden); field focused $(grep -oE 'class="android.widget.EditText"[^>]*focused="(true|false)"' $OUT/ui.xml | grep -oE 'focused="[a-z]+"' | head -1 | grep -oE 'true|false')"; }
hs_reopen() {  # $1 — label: after closing, the pill opens the search again
  local s
  sleep 1.5; s=$(hs_state); log "HS $1 1.5 s later (no re-expand?): $s"
  dumpr; if hs_open; then log "HS $1: RE-EXPANDED by itself — FAIL"; return 1; fi
  tap text "$L_HOMESEARCH" >/dev/null || { log "HS $1: the pill not found to open again: $(texts 6 | cut -c1-160)"; return 1; }
  sleep 2.5; s=$(hs_state); shot hs/$1-reopened >/dev/null
  log "HS $1 opened again: $s $(echo "$s" | grep -q 'search OPEN' && echo '— OK' || echo '— did NOT open')"
  dump; local p; p=$(xy content-desc '=Назад|=Back' --maxy $((H/4))); [ -n "$p" ] && { a input tap $p; sleep 1.5; }
  dump; hs_open && { back 1.5; back 1.5; }
}
hs_section() {
  local r k s p closed
  sec "K2. Home search and Back ($CAND, API $SDK): system Back key; the in-app arrow; $( [ "$SDK" -ge 29 ] && echo 'the back gesture (predictive back); ')opening again"
  mark hs
  ime_use default
  for r in 1 2 3; do
    hs_open_home || { log "HS key-$r: the search did not open: $(texts 6 | cut -c1-160)"; continue; }
    [ $r = 3 ] || { a input text 12; sleep 3; }
    s=$(hs_state); shot hs/key-$r-0 >/dev/null; log "HS key-$r open$( [ $r = 3 ] && echo ' (nothing typed)' || echo ", typed '12'"): $s"
    closed=0
    for k in 1 2 3 4; do
      back 2; s=$(hs_state); shot hs/key-$r-$k >/dev/null
      log "HS key-$r after system Back #$k: $s"
      echo "$s" | grep -qE 'search OPEN|DUMP FAILED' || { closed=$k; break; }
    done
    log "HS key-$r RESULT: $([ $closed = 0 ] && echo 'NOT closed by 4 system Back presses — FAIL' || echo "closed by system Back #$closed (expected #2 with the keyboard up: #1 hides the keyboard)")"
    [ $closed = 0 ] && { p=$(xy content-desc '=Назад|=Back' --maxy $((H/4))); [ -n "$p" ] && a input tap $p; sleep 2; leave; continue; }
    hs_reopen key-$r
  done
  for r in 1 2; do
    hs_open_home || { log "HS arrow-$r: the search did not open"; continue; }
    a input text 12; sleep 3; s=$(hs_state); shot hs/arrow-$r-0 >/dev/null; log "HS arrow-$r open, typed '12': $s"
    closed=0
    for k in 1 2 3; do
      dump; p=$(xy content-desc '=Назад|=Back' --maxy $((H/4)))
      [ -n "$p" ] || { log "HS arrow-$r: no „Назад“ arrow on the search: $(texts 6 | cut -c1-160)"; break; }
      a input tap $p; sleep 2; s=$(hs_state); shot hs/arrow-$r-$k >/dev/null
      log "HS arrow-$r after the „Назад“ arrow #$k @ $p: $s"
      echo "$s" | grep -qE 'search OPEN|DUMP FAILED' || { closed=$k; break; }
    done
    log "HS arrow-$r RESULT: $([ $closed = 0 ] && echo 'NOT closed by the arrow — FAIL' || echo "closed by arrow tap #$closed")"
    [ $closed = 0 ] && { leave; continue; }
    hs_reopen arrow-$r
  done
  if [ "$SDK" -ge 29 ]; then
    gest_on; dims
    for r in 1 2; do
      hs_open_home || { log "HS gesture-$r: the search did not open"; continue; }
      a input text 12; sleep 3; s=$(hs_state); shot hs/gesture-$r-0 >/dev/null; log "HS gesture-$r open, typed '12': $s"
      closed=0
      for k in 1 2 3 4; do
        if [ $r = 2 ] && [ $k -ge 2 ]; then gback_held hs/gesture-$r-$k-held; sleep 2; else gback; fi
        s=$(hs_state); shot hs/gesture-$r-$k >/dev/null
        log "HS gesture-$r after back gesture #$k$( [ $r = 2 ] && [ $k -ge 2 ] && echo ' (slow, held for a shot)'): $s"
        echo "$s" | grep -qE 'search OPEN|DUMP FAILED' || { closed=$k; break; }
      done
      log "HS gesture-$r RESULT: $([ $closed = 0 ] && echo 'NOT closed by 4 back gestures — FAIL' || echo "closed by back gesture #$closed")"
      [ $closed = 0 ] && { leave; continue; }
      hs_reopen gesture-$r
    done
  fi
  leave
  log "HS: $(since_fatal hs)"
}

# ---------------------------------------------------------------- 3. double Back, single Back, predictive back
dback_gesture() {  # API 29+: two back gestures right after each other on Settings
  local k r
  for k in 1 2 3; do
    open_settings || break
    sleep 2.5
    a "input swipe 3 $((H/2)) $((W*45/100)) $((H/2)) 120; input swipe 3 $((H/2)) $((W*45/100)) $((H/2)) 120"; sleep 3.5
    r=$(seltab); shot dback/gesture-$k >/dev/null
    log "DBACK-GESTURE #$k: two back gestures one after the other: front $(infront); selected tab [$r] $([ "$r" = 'Още' ] && echo '— More (OK)' || echo '— NOT More'); $(texts 4 | cut -c1-120)"
    has "package=\"$PKG\"" || { launch >/dev/null; sleep 4; dismiss; }
    leave
  done
}
SB_N=0; SB_FAIL=0
sb_do() {  # $1 — method key|gesture
  if [ $1 = gesture ]; then gback 250 2.5; else back 2.5; fi
}
sb_check() {  # $1 — method, $2 — name, $3 — check (shell condition on the dump after Back), $4 — what is expected,
  # [$5 — info: the expectation is a guess about the design, not counted as a failure]
  local s0 s1 ok
  sleep 2; s0=$(w31_scr); shot sb/$1-$2-0 >/dev/null
  sb_do $1
  s1=$(w31_scr); shot sb/$1-$2-1 >/dev/null
  if eval "$3"; then ok=OK; elif [ "${5:-}" = info ]; then ok="INFO (differs)"; else ok=FAIL; SB_FAIL=$((SB_FAIL + 1)); fi
  SB_N=$((SB_N + 1))
  log "SB $1 $2: $ok (expected: $4) | before: $(echo "$s0" | cut -c1-200) | after: $(echo "$s1" | cut -c1-260)"
}
on_tab() { [ "$(python3 $WY seltab $OUT/ui.xml)" = "$1" ] && ! has "$RX_BACK" && has "package=\"$PKG\""; }
first_book() {  # [$1 — row, from 1]: the catalogue, then that result row → the book page
  local p
  cat_open; top_of; dump
  p=$(python3 $H_/find.py $OUT/ui.xml --clickables $(results_top) $((H*85/100)) 100 | sed -n ${1:-1}p)
  [ -n "$p" ] || { log "no catalogue row: $(texts 8 | cut -c1-200)"; return 1; }
  a input tap $p; sleep 4; dump; has "$RX_BACK"
}
single_back() {  # $1 — key | gesture
  local m=$1 p
  sec "K3-$m. A single system Back ($m) on every kind of screen ($CAND, API $SDK)"
  mark sb-$m
  [ $m = gesture ] && { gest_on; dims; }
  open_settings && sb_check $m settings "on_tab Още" "Още"
  more_tile '=Контакти|=Contacts' && sb_check $m contacts "on_tab Още" "Още"
  more_tile '=Съобщения|=Messages' && sb_check $m messages "on_tab Още" "Още"
  more_tile '=Документи и архив|=Documents' && sb_check $m documents "on_tab Още" "Още"
  if open_gallery && waitfor "$RX_GALLERY_LOADED" 40; then
    if open_album 1 && wait_cells 25; then
      p=$(photo_cells | head -1)
      if [ -n "$p" ]; then a input tap $p; sleep 3.5; sb_check $m photo "! has 'text=\"[0-9]+ / [0-9]+' && ! has \"\$RX_GALLERY_LOADED\" && has \"\$RX_BACK\"" "the album (photo viewer closed)"; fi
      dump; has "$RX_GALLERY_LOADED" || sb_check $m album "has \"\$RX_GALLERY_LOADED\"" "the album list"
    fi
    dump; has "$RX_GALLERY_LOADED" && sb_check $m gallery "on_tab Още" "Още"
  fi
  leave
  first_book && sb_check $m catalog-book "has \"\$RX_RESULTS\" && [ \"\$(python3 \$WY seltab \$OUT/ui.xml)\" = Каталог ]" "the catalogue list"
  leave
  if open_event 1; then sb_check $m event-leaf "on_tab Новини" "the events list (Новини)"; fi
  leave
  link_pkg "$SITE/news" >/dev/null; sleep 4; segstate | grep -q 'News\[checked=true' || segment news
  dump; p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $((H/3)) $((H*80/100)) 200)
  if [ -n "$p" ]; then a input tap $p; sleep 4; dump; has "$RX_BACK" && sb_check $m article "on_tab Новини" "the news list (Новини)"; fi
  leave
  ready >/dev/null; tab my >/dev/null; sleep 2.5
  if tap text "$L_SIGNIN" >/dev/null; then sleep 3; sb_check $m login "on_tab Моето" "Моето"; fi
  leave
  ready >/dev/null; tab more >/dev/null; sleep 2.5; dump
  if tap content-desc '=Търсене|=Search' >/dev/null; then sleep 2.5
    [ "$(ime_shown)" = mInputShown=true ] && { sb_do $m; log "SB $m search-screen: the first Back with the keyboard up → $(w31_scr | cut -c1-200)"; }
    sb_check $m search-screen "on_tab Още" "Още"
  fi
  leave
  ready >/dev/null; tab catalog >/dev/null; sleep 3; sb_check $m tab-catalog "on_tab Начало" "Начало (the start tab)" info
  ready >/dev/null; tab home >/dev/null; sleep 3; sb_check $m tab-home "! has \"package=\\\"\$PKG\\\"\"" "the app leaves the screen (launcher)" info
  launch >/dev/null; sleep 4; dismiss; ready >/dev/null
  log "SB $m TOTAL: $SB_N checks so far, $SB_FAIL FAIL; $(since_fatal sb-$m)"
}
pback_book() {  # API 29+: predictive back from a book page opened from the catalogue: recording + a held shot
  local r d f
  sec "K3-PB. Predictive back gesture from a book page to the catalogue (cover animation; recording, frames)"
  mark pb
  gest_on; dims
  log "predictive back: app enableOnBackInvokedCallback=$(a dumpsys package $PKG 2>/dev/null | tr -d '\r' | grep -m1 -oE 'ENABLE_ON_BACK_INVOKED_CALLBACK|enableOnBackInvokedCallback' || echo '(not shown by dumpsys)'); navigation_mode $(a settings get secure navigation_mode | tr -d '\r')"
  for r in 1 2 3; do
    first_book $r || { log "PB $r: no book page"; leave; continue; }
    sleep 1.5; shot pb/$r-0-book >/dev/null; log "PB $r book page: $(w31_scr | cut -c1-200)"
    d=$OUT/pb-rec-$r; mkdir -p $d; a rm -f /sdcard/pb.mp4
    adb shell screenrecord --time-limit 6 --size 720x1600 --bit-rate 8000000 /sdcard/pb.mp4 >/dev/null 2>&1 & local rp=$!
    sleep 1.5
    gback_held pb/$r-1-held-40pct
    wait $rp 2>/dev/null; sleep 1.5
    shot pb/$r-2-after >/dev/null
    log "PB $r after the gesture: $(w31_scr | cut -c1-220) → $(has "$RX_RESULTS" && [ "$(python3 $WY seltab $OUT/ui.xml)" = Каталог ] && echo 'the catalogue — OK' || echo 'NOT the catalogue — FAIL')"
    timeout 40 adb pull /sdcard/pb.mp4 $d/pb.mp4 >/dev/null 2>&1
    if [ -s $d/pb.mp4 ]; then
      mkdir -p $d/frames; ffmpeg -loglevel error -i $d/pb.mp4 -vf fps=15 -q:v 3 $d/frames/f%03d.jpg
      log "PB $r frames: $(python3 $WY pick3 $d/frames $OUT/shots/pb pb-$r 2>&1 | tail -1)"
      mkdir -p $OUT/frames/pb-$r; ls $d/frames/*.jpg 2>/dev/null | head -90 | xargs -r -I{} cp {} $OUT/frames/pb-$r/
      jsheets $OUT/frames/pb-$r >/dev/null 2>&1
      rm -rf $d
    else log "PB $r: no recording"; fi
    leave
  done
  log "PB: $(since_fatal pb)"
}
dback_section() {
  sec "K3. Fast double Back on Settings (expected: Още), $CAND, API $SDK"
  mark dback
  [ "$SDK" -ge 29 ] && nav3 on
  dback 150f
  if [ "$SDK" -ge 29 ]; then gest_on; dims; dback 150f-gestnav; dback_gesture; fi
  log "DBACK totals: arrow OK $(grep -c '^DBACK-ARROW .*More (OK)' $SUM) / $(grep -c '^DBACK-ARROW .*selected tab' $SUM); key OK $(grep -c '^DBACK-KEY .*More (OK)' $SUM) / $(grep -c '^DBACK-KEY .*selected tab' $SUM); gesture OK $(grep -c '^DBACK-GESTURE .*More (OK)' $SUM) / $(grep -c '^DBACK-GESTURE .*selected tab' $SUM)"
  log "DBACK: $(since_fatal dback)"
}

# ---------------------------------------------------------------- part k: items 1–4
part_w31k() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg k
  log "K: $(cfg_desc)"
  t_ok facts100 && facts_section font100
  t_ok chips && chips_section
  t_ok hs && hs_section
  t_ok dback && dback_section
  t_ok sbkey && single_back key
  if [ "$SDK" -ge 29 ]; then t_ok pback && pback_book; t_ok sbgest && single_back gesture; fi
  t_ok facts200 && { a settings put system font_scale 2.0; sleep 2; ft_app_restart; dims; facts_section font200; a settings put system font_scale 1.0; sleep 2; ft_app_restart; }
  sec "K9. Summary lines"
  grep -E '^(FACTS [a-z]|HS .* RESULT|HS .* opened again|HS .*RE-EXPANDED|DBACK-(ARROW|KEY|GESTURE)|DBACK totals|SB .* (OK|FAIL) \(|SB .* TOTAL|PB [0-9] after|CHIPS [0-9a-z])' $SUM | cut -c1-260 > $OUT/k-summary.txt
  cat $OUT/k-summary.txt >> $SUM
  w30_end
}

# ---------------------------------------------------------------- part t: tablet rotation only
part_w31t() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  sec "T0. Tablet 1600x2560 px at density 320 (800x1280 dp) — 1.2.50 final ($CAND)"
  a wm size 1600x2560; a wm density 320; sleep 4; rot 1; ft_app_restart; w30_cfg tablet-rot
  log "TABLET: $(cfg_desc)"
  t_rotations
  rot 1; link "$BOOK_URL" >/dev/null; sleep 5; dump; shot facts/tablet-land-399560 >/dev/null; log "$(python3 $W31 facts $OUT/ui.xml $OUT/shots/facts/tablet-land-399560.png $OUT/shots/facts/crops tablet-land-399560 2>&1 | cut -c1-600)"; back 2
  rot 0; a wm size reset; a wm density reset; sleep 3; dims
  w30_end
}

part_w31h() {  # run 2: the Home search and Back again, with the retried dump (API 36: key, arrow, gesture ×2 each)
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg h
  hs_section
  t_ok hs2 && { sec "K2b. The Home search and Back — a second pass"; hs_section; }
  sec "K9. Summary lines"
  grep -E '^HS .* (RESULT|opened again|RE-EXPANDED|did not open|DUMP FAILED)' $SUM | cut -c1-260 > $OUT/h-summary.txt
  cat $OUT/h-summary.txt >> $SUM
  w30_end
}

part_w31c() {
  case "$W31C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  case $PART in
    w31k*) part_w31k;;
    w31f*) part_w30f;;
    w31t*) part_w31t;;
    w31h*) part_w31h;;
  esac
  return 0
}
