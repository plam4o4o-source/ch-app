# TEMPORARY (debug/full-test-143; results in emulator-results/v143full): full emulator test of main 474be27
# (release v1.2.43 + two dependency bumps). Loaded by run.sh after w28.sh; uses the functions of the older parts.
# Builds: app.apk — prodRelease (minified) x86_64 of main, org.chyavorec.app; app-base.apk — v1.2.42 as
# org.chyavorec.app.b (A/B in one emulator run); app-base-upd.apk — v1.2.42 as org.chyavorec.app (update, cold start);
# app-new-upd-local.apk — main with versionCode-1 and the update manifest on the runner; app-dev.apk — devDebug (demo).
# New parts (API 33; names ending in 36x — API 36):
#   vis33a / vis33b / vis36x — every screen (tour + the newer screens + „Дари спомен“ + empty states):
#                              vis33a bg light + dark, vis33b en light + dark, vis36x bg light + en dark
#   big33            — font 1.3 + dark (bg), font 1.5 + dark + English, phone landscape
#   fn33 / fn36x     — function: crawl of every target on Начало / Моето / Още, catalogue (Cyrillic search, filters,
#                      every sort order, „Искам да прочета“ + undo), gallery albums and viewer, settings through the UI
#   w25a33 / w25a36x — 1.2.43: „Отворено сега“ by device time (Home, book, Contacts), empty states, the first frames
#                      after a tab switch and after Back from a book, scroll position over a tab switch, animations off
#   dv33 / dv36x     — devDebug, demo sign-in: card, loans, renew, messages, diary; sign-out dialog with the diary
#                      checkbox (cancel, keep, delete, rotation); loan reminders by weekday (opening hours); dark / en
#   pf33 / pf36x     — main-thread CPU per frame (Perfetto, as w28) of the main flows, main against v1.2.42; memory
#   st33             — cold start A/B against v1.2.42 (part_start38)
#   ntf33            — notification settings (part_ng36)
# Parts of the older files run as they are: smk33 smk36x c36 tour38b func robust offline mon38 dev38 perf38 onb36 wd33
# upd33 dm33 gtb33 gtb36x fbk33 fbk36x fty33.
FT_PARTS=" vis33a vis33b vis36x big33 fn33 fn36x cr33 cr36x w25a33 w25a36x dv33 dv36x pf33 pf36x st33 ntf33 "
W20_PARTS="$W20_PARTS $FT_PARTS"
FT=$H_/ft.py
RX_BADGE='(Отворено до|Затваря скоро|Затворено · отваря|Open until|Closing soon|Closed · opens)'
TZ0=""

# ---------------------------------------------------------------- common
ft_night() { a cmd uimode night $1; sleep 3; }
ft_lang() { a cmd locale set-app-locales $PKG --locales $1; sleep 3; }
ft_tz() {  # $1 — IANA zone: the property (read by every new process) and the system service where it exists
  [ -n "$TZ0" ] || TZ0=$(a getprop persist.sys.timezone | tr -d '\r'); [ -n "$TZ0" ] || TZ0=GMT
  a settings put global auto_time_zone 0
  a "setprop persist.sys.timezone $1"
  a cmd alarm set-timezone $1 >/dev/null 2>&1
  a cmd time_zone_detector set_manual_time_zone --zone_id $1 >/dev/null 2>&1
  sleep 2; log "timezone → $1: prop $(a getprop persist.sys.timezone | tr -d '\r'); device $(a "date '+%a %Y-%m-%d %H:%M %Z'" | tr -d '\r')"
}
ft_date_restore() {  # the runner's clock (UTC) back on the device
  ft_tz "${TZ0:-GMT}"
  [ "${TZ0:-GMT}" = GMT ] || [ "${TZ0:-GMT}" = UTC ] || [ "${TZ0:-GMT}" = Etc/UTC ] || ft_tz GMT
  set_date $(date -u +%m%d%H%M%Y.%S)
  a settings put global auto_time 1; a settings put global auto_time_zone 1
  sleep 3; ft_sysdlg
}
# A system "… keeps stopping / isn't responding" dialog of ANOTHER app (System UI after a clock change): closed, logged.
ft_sysdlg() {
  local i
  for i in 1 2 3; do
    dump || return 0
    has 'keeps stopping|isn.t responding|спира|не отговаря' || return 0
    log "(system dialog: $(texts 3 | cut -c1-160) → closed)"
    tap text '=Close app|=Затваряне на приложението|=OK|=Wait|=Изчакване' >/dev/null; sleep 3
  done
}
ft_app_restart() { ft_sysdlg; a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 6; dismiss; ready >/dev/null; }
# Demo sign-in with the button (dev_signin of w25.sh hides the keyboard between the fields); → 0 when signed in
dv_login() { dev_signin no || dev_signin no || { log "DEMO sign-in FAILED twice"; return 1; }; }

# ---------------------------------------------------------------- empty states (embroidered medallion)
ft_empty() {
  sec "E-$CFG. Empty states: catalogue without results, search (start, no results), „Искам да прочета“ ($(cfg_desc))"
  ready; tab catalog; waitfor "$RX_RESULTS" 60 >/dev/null
  search_catalog qqzzxxqq >/dev/null; sleep 2; cap 60-empty-catalog 1; log "EMPTY catalogue $CFG: $(texts 14 | cut -c1-300)"
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null && sleep 1.5
  ready; tab home; sleep 2
  if tap text "$L_HOMESEARCH" >/dev/null; then
    sleep 2; hide_ime; cap 61-search-start 1
    dump; tap class EditText >/dev/null; sleep 1; a input text qqzzxxqq; sleep 4; hide_ime; cap 61b-empty-search 1
    log "EMPTY search $CFG: $(texts 12 | cut -c1-260)"
    back 1.5; back 1.5
  fi
  if open_want_list; then cap 62-want 1; log "WANT list $CFG: $(texts 10 | cut -c1-240)"; back 1.5; fi
  leave
}

# ---------------------------------------------------------------- 1. every screen
vis_cfg() {  # $1 — label, $2 — full | brief (the newer screens)
  local C=$1
  tour $C
  new_pass $C-new $2
  CFG=$C-x; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt; mark x-$C
  sec "X-$C. „Дари спомен“ ($(cfg_desc))"
  sm_donate brief
  ft_empty
  log "EXTRA $C: $(since_fatal x-$C); app process $(pidof_app)"
  mem $C-after-tour
}
part_vis() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark vis
  warmup
  mem first-launch
  case $PART in
    vis33a) vis_cfg bg-light full; ft_night yes; vis_cfg bg-dark brief; ft_night no;;
    vis33b) ft_lang en-US; vis_cfg en-light brief; ft_night yes; vis_cfg en-dark brief; ft_night no; ft_lang bg-BG;;
    vis36x) vis_cfg bg-light brief; ft_lang en-US; ft_night yes; vis_cfg en-dark brief; ft_night no; ft_lang bg-BG;;
  esac
  sec "VA. Accessibility findings over the tours; crashes of the whole part"
  python3 $W20 a11yagg $OUT/a11y-*.txt | head -40 | tee -a $SUM
  log "VIS $PART (API $SDK): $(since_fatal vis); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR $(grep -c 'ANR in ' $OUT/logcat-live.txt)"
  all_sheets
  diag_end
}
part_big() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark big
  warmup
  a settings put system font_scale 1.3; ft_night yes
  vis_cfg font130-dark brief
  a settings put system font_scale 1.5; ft_lang en-US
  tour font150-en-dark
  CFG=font150-en-dark-x; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt
  sm_donate brief; ft_empty
  more_tile "$L_TIMELINE" && { sleep 3; cap 70-timeline 0.5; swipes3; cap 70b-timeline-2 1.5; leave; }
  more_tile "$L_QUIZ" && { sleep 4; cap 71-quiz 0.5; leave; }
  ft_lang bg-BG; a settings put system font_scale 1.0; ft_night no; sleep 2
  rot 1
  TOUR_ROT=1 tour landscape-light
  CFG=landscape-light-x; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt
  sm_donate brief; ft_empty
  more_tile "$L_TIMELINE" && { sleep 3; cap 70-timeline 0.5; leave; }
  more_tile "$L_QUIZ" && { sleep 4; cap 71-quiz 0.5; leave; }
  rot 0
  sec "BA. Accessibility findings; crashes of the whole part"
  python3 $W20 a11yagg $OUT/a11y-*.txt | head -40 | tee -a $SUM
  log "BIG $PART (API $SDK): $(since_fatal big); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR $(grep -c 'ANR in ' $OUT/logcat-live.txt)"
  all_sheets
  diag_end
}

# ---------------------------------------------------------------- 2. function
crawl_page() {  # $1 — tab, $2 — page (swipes from the top): taps every new target, logs where it leads, comes back
  local TB=$1 pg=$2 i=0 k l p lab LINES
  crawl_goto() { ready >/dev/null; tab $TB >/dev/null; sleep 2; top_of; for k in $(seq 1 $pg); do a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*30/100)) 600; sleep 1.2; done; }
  crawl_goto; dump
  python3 $FT crawl $OUT/ui.xml $((H*10/100)) $((H*88/100)) 70 > $OUT/crawl-$TB-$pg.txt
  mapfile -t LINES < $OUT/crawl-$TB-$pg.txt
  log "CRAWL $TB page $pg: ${#LINES[@]} targets: $(cut -f2 $OUT/crawl-$TB-$pg.txt | tr '\n' '|' | cut -c1-600)"
  for l in "${LINES[@]}"; do
    p=${l%%$'\t'*}; lab=${l#*$'\t'}
    grep -qxF -- "$lab" $OUT/crawl-seen-$TB.txt 2>/dev/null && continue
    echo "$lab" >> $OUT/crawl-seen-$TB.txt
    i=$((i + 1)); [ $i -gt ${CRAWL_MAX:-12} ] && { log "CRAWL $TB page $pg: stopped after ${CRAWL_MAX:-12} targets"; break; }
    [ $i -gt 1 ] && crawl_goto
    mark cr; a input tap $p; sleep 3.5; dump
    log "CRAWL $TB/$pg '$lab' @ $p → $(has "package=\"$PKG\"" && echo app || echo "OTHER $(fg)"); back arrow $(has "$RX_BACK" && echo yes || echo no); tabs $(has 'text="(Начало|Home)"' && echo visible || echo hidden); $(texts 5 | cut -c1-170); $(since_fatal cr)"
    shot crawl/$TB-$pg-$(printf %02d $i) >/dev/null
    leave
  done
}
fn_crawl() {
  sec "F1. Crawl: every tappable target on Начало, Моето (guest) and Още — where it leads, then back to the tab"
  : > $OUT/crawl-seen-home.txt; : > $OUT/crawl-seen-my.txt; : > $OUT/crawl-seen-more.txt
  local pg
  for pg in 0 1 2 3 4; do crawl_page home $pg; done
  for pg in 0 1; do crawl_page my $pg; done
  for pg in 0 1 2; do crawl_page more $pg; done
  log "CRAWL total: $(grep -c '^CRAWL .* → ' $SUM) targets opened; left the app: $(grep -c '^CRAWL .* → OTHER' $SUM); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt)"
}
fn_catalog() {
  local n0 n1 l p lab SO
  sec "F2. Catalogue: Cyrillic search through the test IME, clear, no results, filter, every sort order, shelf"
  ime_init
  ready; tab catalog; waitfor "$RX_RESULTS" 60; n0=$(rcount); log "CAT all: $n0 results"
  ime_use pc
  tap text "$L_SEARCH" >/dev/null || tap class EditText >/dev/null; sleep 1.5
  ime_type "вазов" 150; sleep 6; dump; n1=$(rcount); shot fn/cat-01-vazov >/dev/null
  log "CAT search 'вазов': $n1 results; rows: $(python3 $FT crawl $OUT/ui.xml $(results_top) $((H*85/100)) 100 | head -3 | cut -f2 | tr '\n' '|' | cut -c1-300)"
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null; sleep 3; dump; log "CAT after the clear button: $(rcount) results (all: $n0)"
  ime_type "щъркел" 150; sleep 6; dump; shot fn/cat-02-shtarkel >/dev/null; log "CAT search 'щъркел': $(rcount) results; $(texts 10 | cut -c1-240)"
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null; sleep 2
  ime_use default; hide_ime
  f_catalog_ops
  ready; tab catalog; sleep 2
  if tap content-desc "$L_SORT" >/dev/null; then
    sleep 1.5; dump; python3 $FT crawl $OUT/ui.xml $((H*15/100)) $((H*97/100)) 60 > $OUT/sort-opts.txt; back 1.5
    mapfile -t SO < $OUT/sort-opts.txt
    log "SORT options found: $(cut -f2 $OUT/sort-opts.txt | tr '\n' '|' | cut -c1-300)"
    for l in "${SO[@]}"; do
      p=${l%%$'\t'*}; lab=${l#*$'\t'}
      tap content-desc "$L_SORT" >/dev/null || break
      sleep 1.5; a input tap $p; sleep 4; dump
      log "SORT '$lab': $(rcount) results; top rows: $(python3 $FT crawl $OUT/ui.xml $(results_top) $((H*85/100)) 100 | head -3 | cut -f2 | tr '\n' '|' | cut -c1-260)"
    done
  fi
  if tap content-desc "$L_FILTERS" >/dev/null; then
    sleep 2; dump; log "FILTERS (state after the checks above): $(python3 $FT checks $OUT/ui.xml | cut -f2,3 | tr '\t' '=' | tr '\n' ';' | cut -c1-400); $(texts 30 | cut -c1-500)"
    shot fn/cat-03-filters >/dev/null
    tap text '=Без филтри|=No filters|=Изчисти|=Clear' >/dev/null && sleep 1.5
    dump; tap text 'Покажи|резултат|Show|result' --last >/dev/null || back 1.5
    sleep 3; dump; log "CAT after clearing the filters: $(rcount) results; $(texts 8 | cut -c1-200)"
  fi
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null; sleep 2; dump; log "CAT query cleared: $(rcount) results (all at the start: $n0)"
}
fn_want() {
  sec "F3. Book page and „Искам да прочета“: add, the list, open from the list, remove, undo, remove → empty list"
  link "$BOOK_URL" >/dev/null; sleep 4; dump; shot fn/book-01 >/dev/null
  log "BOOK: $(texts 18 | cut -c1-500)"
  [ -z "$(xy text "$L_WANT")" ] && { a input swipe $((W/2)) $((H*2/3)) $((W/2)) $((H/3)) 300; sleep 1.5; dump; }
  log "WANT before: [$(xy --state text "$L_WANT" | cut -c1-40)]"
  tap text "$L_WANT" >/dev/null; sleep 1.2; shot fn/book-02-want-on >/dev/null; dump
  log "WANT after the tap: [$(xy --state text "$L_WANT" | cut -c1-40)]; $(grep -oE 'text="[^"]*(Добавен|добавен|Added|added|списък|list)[^"]*"' $OUT/ui.xml | head -2 | tr '\n' ' ')"
  back 2
  if open_want_list; then
    dump; shot fn/want-01-list >/dev/null; log "WANT list: has the book $(want_book_shown && echo yes || echo NO); $(texts 10 | cut -c1-260)"
    tap text '=12 -те вятъра' >/dev/null && { sleep 3; dump; log "WANT → book: back arrow $(has "$RX_BACK" && echo yes || echo no); $(texts 4 | cut -c1-120)"; back 2; }
    back 1.5
  fi
  link "$BOOK_URL" >/dev/null; sleep 4; dump
  [ -z "$(xy text "$L_WANT")" ] && { a input swipe $((W/2)) $((H*2/3)) $((W/2)) $((H/3)) 300; sleep 1.5; dump; }
  tap text "$L_WANT" >/dev/null; sleep 1; dump; shot fn/book-03-want-off >/dev/null
  log "WANT removed: [$(xy --state text "$L_WANT" | cut -c1-40)]; undo offered: $(has 'text="(Undo|Отмени)"' && echo yes || echo no)"
  if tap text "$L_UNDO" >/dev/null; then
    sleep 1.5; dump; log "WANT after undo: [$(xy --state text "$L_WANT" | cut -c1-40)]"
    tap text "$L_WANT" >/dev/null; sleep 6
  fi
  back 2
  if open_want_list; then dump; shot fn/want-02-after >/dev/null; log "WANT list after the removal: $(want_book_shown && echo 'STILL has the book' || echo 'book gone'); $(texts 8 | cut -c1-240)"; back 1.5; fi
  leave
}
fn_gallery() {
  local k n pg i tot
  sec "F4. Gallery: each album on the first screen — grid (are all cells drawn?), the viewer's count against the album's, paging"
  for k in 1 2 3 4 5 6; do
    open_gallery && waitfor "$RX_GALLERY_LOADED" 30 || { log "GALLERY: not loaded: $(texts 8 | cut -c1-200)"; leave; return 1; }
    dump
    [ $k = 1 ] && { log "GALLERY albums on the first screen: $(grep -oE 'text="[0-9]+ (photos?|снимк[аи])"' $OUT/ui.xml | tr '\n' ' ' | cut -c1-300)"; shot fn/gal-00-albums >/dev/null; }
    n=$(grep -oE 'text="[0-9]+ (photos?|снимк[аи])"' $OUT/ui.xml | sed -n ${k}p | grep -oE '[0-9]+')
    open_album $k >/dev/null || { log "GALLERY: no album $k on the first screen"; leave; break; }
    if wait_cells 20; then
      sleep 6; shot fn/gal-$k-grid >/dev/null; dump; photo_cells > $OUT/cells.txt
      log "ALBUM $k ($n photos on the cover): '$(texts 2 | cut -c1-120)'; visible cells $(wc -l < $OUT/cells.txt); $(python3 $FT blank $OUT/shots/fn/gal-$k-grid.png $(tr '\n' ' ' < $OUT/cells.txt) 2>&1 | tail -1)"
      if open_photo 1 >/dev/null; then
        sleep 2.5; pg=$(viewer_page); tot=$(echo "$pg" | grep -oE '/ [0-9]+' | grep -oE '[0-9]+')
        shot fn/gal-$k-photo-1 >/dev/null
        log "VIEWER album $k: $pg — the album cover says $n, the viewer has ${tot:-?} $([ -n "$tot" ] && [ -n "$n" ] && [ "$tot" != "$n" ] && echo '(DIFFERENT: photos hidden as missing?)'); $(python3 $FT photo $OUT/shots/fn/gal-$k-photo-1.png 2>&1 | tail -1)"
        if [ $k -le 2 ]; then
          for i in 2 3 4 5 6; do sw_left 150; sleep 2.5; pg=$(viewer_page); shot fn/gal-$k-photo-$i >/dev/null; log "VIEWER album $k #$i: $pg; $(python3 $FT photo $OUT/shots/fn/gal-$k-photo-$i.png 2>&1 | tail -1)"; done
        fi
        back 1.5
      fi
    else
      log "ALBUM $k ($n photos on the cover): no cells in 20 s: $(texts 8 | cut -c1-200)"; shot fn/gal-$k-nocells >/dev/null
    fi
    leave
  done
}
fn_toggle() {  # $1 — label of a switch row in Settings: state, tap, state, tap back
  local s0 s1 s2
  open_settings || return 1
  settings_find "$1" || { leave; return 1; }
  s0=$(python3 $WF checkstate $OUT/ui.xml "$1" | grep -oE 'checked=[a-z]+')
  tap text "$1" >/dev/null; sleep 2; dump; s1=$(python3 $WF checkstate $OUT/ui.xml "$1" | grep -oE 'checked=[a-z]+')
  shot fn/set-toggle-$(echo "$1" | tr -dc 'a-zA-Zа-яА-Я' | cut -c1-12) >/dev/null
  tap text "$1" >/dev/null; sleep 2; dump; s2=$(python3 $WF checkstate $OUT/ui.xml "$1" | grep -oE 'checked=[a-z]+')
  log "SETTING '$1': $s0 → tap → $s1 → tap → $s2 $([ "$s0" != "$s1" ] && [ "$s0" = "$s2" ] && echo OK || echo '(NOT toggled / not restored?)'); in front $(has "package=\"$PKG\"" && echo app || echo "OTHER $(fg)")"
  leave
}
fn_settings() {
  local o n l p lab st CK
  sec "F5. Settings through the UI: theme, text size, language, switches, notifications"
  for o in '=Светла|=Light' '=Тъмна|=Dark' '=Както системата|=System default'; do
    n=$(echo "$o" | tr -dc 'a-zA-Z' | cut -c1-9)
    if open_settings && settings_item '=Тема|=Theme' >/dev/null; then
      sleep 1.5; dump; [ $n = Light ] && log "THEME options: $(texts 10 | cut -c1-240)"
      tap text "$o" --last >/dev/null; sleep 2.5; back 1.5; sleep 1; shot fn/set-theme-$n >/dev/null
      log "THEME '$o': mean brightness of the settings screen $(python3 $FT lum $OUT/shots/fn/set-theme-$n.png 2>&1 | tail -1) (light ≈ 200+, dark < 80)"
    fi
    leave
  done
  set_text_size '=Голям|=Large' && { back 1.5; sleep 1; shot fn/set-text-large >/dev/null; }; leave
  ready; tab home; sleep 2; shot fn/set-text-large-home >/dev/null
  set_text_size '=Стандартен|=Standard' && back 1.5; leave
  app_locale_ui English; sleep 2; leave; dump
  log "LANGUAGE English from the UI: tabs $(grep -oE 'text="(Home|News|Catalogue|My library|More|Начало|Новини|Каталог|Моето|Още)"' $OUT/ui.xml | tr '\n' ' ')"
  shot fn/set-lang-en >/dev/null
  app_locale_ui Български; sleep 2; leave; dump
  log "LANGUAGE Български from the UI: tabs $(grep -oE 'text="(Home|News|Catalogue|My library|More|Начало|Новини|Каталог|Моето|Още)"' $OUT/ui.xml | tr '\n' ' ')"
  a cmd locale set-app-locales $PKG --locales bg-BG
  for o in 'Черно (OLED)' 'Цветове от тапета' 'Сезонни украси' 'Корици от интернет' 'Корици само по Wi-Fi' 'Разклащане за'; do fn_toggle "$o"; done
  if notif_screen; then
    shot fn/notif-1 >/dev/null; python3 $FT checks $OUT/ui.xml > $OUT/checks-0.txt
    log "NOTIF screen: $(texts 30 | cut -c1-600)"
    log "NOTIF switches: $(cut -f2,3 $OUT/checks-0.txt | tr '\t' '=' | tr '\n' ';' | cut -c1-600)"
    mapfile -t CK < <(head -4 $OUT/checks-0.txt)
    for l in "${CK[@]}"; do p=${l%%$'\t'*}; a input tap $p; sleep 1.2; done
    dump; python3 $FT checks $OUT/ui.xml > $OUT/checks-1.txt; shot fn/notif-2-toggled >/dev/null
    log "NOTIF after a tap on the first ${#CK[@]}: $(cut -f2,3 $OUT/checks-1.txt | tr '\t' '=' | tr '\n' ';' | cut -c1-600); in front $(has "package=\"$PKG\"" && echo app || echo "OTHER $(fg)")"
    a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 5; dismiss
    if notif_screen; then
      python3 $FT checks $OUT/ui.xml > $OUT/checks-2.txt
      log "NOTIF after a restart: $(cut -f2,3 $OUT/checks-2.txt | tr '\t' '=' | tr '\n' ';' | cut -c1-600); kept: $(cmp -s <(cut -f2,3 $OUT/checks-1.txt) <(cut -f2,3 $OUT/checks-2.txt) && echo yes || echo NO)"
      for l in "${CK[@]}"; do p=${l%%$'\t'*}; a input tap $p; sleep 1.2; done
      dump; python3 $FT checks $OUT/ui.xml > $OUT/checks-3.txt
      log "NOTIF restored: same as at the start: $(cmp -s <(cut -f2,3 $OUT/checks-0.txt) <(cut -f2,3 $OUT/checks-3.txt) && echo yes || echo NO)"
      slow_up; slow_up; dump; shot fn/notif-3-below >/dev/null; log "NOTIF below: $(python3 $FT checks $OUT/ui.xml | cut -f2,3 | tr '\t' '=' | tr '\n' ';' | cut -c1-500); $(texts 30 | cut -c1-500)"
    fi
  fi
  leave
}
part_cr() {  # round 2: the crawl alone, and the gallery pages probed from the runner
  local pth
  helper_install
  a am force-stop $PKG
  anims 1
  mark fn
  warmup
  CFG=cr; DENS=$(dens); dims; : > $OUT/a11y-cr.txt
  fn_crawl
  sec "G. From the runner: the photos of two gallery pages (original and the 384 px variant the app asks for)"
  for pth in fotodokumentalna-izlozhba tancov-klub; do
    timeout 500 python3 $H_/probe_images.py /$pth 45 384 > $OUT/probe-$pth.txt 2>&1
    log "PROBE /$pth: $(head -2 $OUT/probe-$pth.txt | tr '\n' ';'); originals: 200 × $(grep -c ' original 200 ' $OUT/probe-$pth.txt), 404 × $(grep -c ' original 404 ' $OUT/probe-$pth.txt), other × $(grep -E '^#' $OUT/probe-$pth.txt | grep -vcE ' original (200|404) '); w384 variant: 200 × $(grep -cE 'w384: 200' $OUT/probe-$pth.txt), 404 × $(grep -cE 'w384: 404' $OUT/probe-$pth.txt)"
    grep -E '^#' $OUT/probe-$pth.txt | cut -c1-170 | head -45 >> $SUM
  done
  sec "DN. „Дари спомен“ in light / dark, Bulgarian / English (the tile was not reached in round 1: „Още“ was left scrolled)"
  for pth in bg-light:no:bg-BG bg-dark:yes:bg-BG en-dark:yes:en-US en-light:no:en-US; do
    a cmd uimode night $(echo $pth | cut -d: -f2); ft_lang $(echo $pth | cut -d: -f3)
    ft_app_restart
    CFG=$(echo $pth | cut -d: -f1)-x; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt
    sm_donate full
  done
  ft_lang bg-BG; ft_night no
  log "CR $PART (API $SDK): $(since_fatal fn); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR $(grep -c 'ANR in ' $OUT/logcat-live.txt)"
  all_sheets
  diag_end
}
part_fn() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark fn
  warmup
  CFG=fn; DENS=$(dens); dims; : > $OUT/a11y-fn.txt
  fn_crawl
  fn_catalog
  fn_want
  fn_gallery
  fn_settings
  sec "F6. Documents / PDF, contacts actions"
  f_docs_pdf
  leave
  contacts_row fn
  leave
  sec "F9. Crashes and ANRs of the whole part"
  log "FN $PART (API $SDK): $(since_fatal fn); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR $(grep -c 'ANR in ' $OUT/logcat-live.txt)"
  all_sheets
  diag_end
}

# ---------------------------------------------------------------- 3. the 1.2.43 features (prodRelease)
badge_now() { dump; grep -oE "(text|content-desc)=\"$RX_BADGE[^\"]*\"" $OUT/ui.xml | head -1 | sed -E 's/^[a-z-]+="//; s/"$//'; }
badge_scan() {  # $1 — label, $2 — expected (regex), [$3 — shots]: the badge on Home, on a book page and in Contacts
  local L=$1 i h="" b="" c=""
  ft_app_restart; tab home >/dev/null; sleep 2.5; top_of
  for i in 1 2 3 4 5 6 7 8; do h=$(badge_now); [ -n "$h" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*42/100)) 500; sleep 1; done
  [ -n "${3:-}" ] && shot badge/$L-1-home >/dev/null
  link "$BOOK_URL" >/dev/null; sleep 4.5; b=$(badge_now)
  [ -n "$b" ] || { a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; b=$(badge_now); }
  [ -n "${3:-}" ] && shot badge/$L-2-book >/dev/null
  back 2
  link "$SITE/kontakti" >/dev/null; sleep 4.5
  for i in 1 2 3 4; do c=$(badge_now); [ -n "$c" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; done
  [ -n "${3:-}" ] && shot badge/$L-3-contacts >/dev/null
  back 2
  i=MISMATCH; echo "$h" | grep -qE "$2" && echo "$b" | grep -qE "$2" && echo "$c" | grep -qE "$2" && i=OK
  log "BADGE $L (device $(a "date '+%a %Y-%m-%d %H:%M %Z'" | tr -d '\r')): home [$h] book [$b] contacts [$c]; expected /$2/: $i"
}
badge_at() { set_date $2; badge_scan $1 "$3" ${4:-}; }
w25_badge() {
  local D b0 b1
  sec "A1. „Отворено сега“ on a fresh install, the device's own date and time zone"
  log "device: $(a date | tr -d '\r'); time zone property '$(a getprop persist.sys.timezone | tr -d '\r')'"
  badge_scan natural '.' shots
  link "$SITE/kontakti" >/dev/null; sleep 4.5; dump
  log "CONTACTS hours on the screen: $(grep -oE 'text="[^"]*(Понеделник|понеделник|Петък|петък|Събота|събота|Monday|Friday|Saturday|Работно време|Opening hours)[^"]*"' $OUT/ui.xml | tr '\n' ' ' | cut -c1-500)"
  back 2
  sec "A2. The badge by device time (time zone Europe/Sofia). With Mon–Thu 08:00–16:30, Fri 08:00–16:00, Sat–Sun closed:"
  ft_tz Europe/Sofia
  badge_at mon-1000 113010002026.00 'Отворено до 16:30' shots
  badge_at mon-1610 113016102026.00 'Затваря скоро — до 16:30' shots
  badge_at mon-1631 113016312026.00 'отваря утре в 08:00' shots
  badge_at tue-0630 120106302026.00 'отваря днес в 08:00' shots
  badge_at tue-0800 120108002026.30 'Отворено до 16:30'
  badge_at fri-1529 120415292026.00 'Отворено до 16:00'
  badge_at fri-1545 120415452026.00 'Затваря скоро — до 16:00'
  badge_at fri-1700 120417002026.00 'отваря в понеделник в 08:00' shots
  badge_at sat-1200 120512002026.00 'отваря в понеделник в 08:00'
  badge_at sun-1200 120612002026.00 'отваря утре в 08:00'
  sec "A2b. The badge changes by itself: Monday, from before 16:00 to after 16:00, on the Contacts screen (no restart)"
  set_date 113015582026.40; ft_app_restart
  link "$SITE/kontakti" >/dev/null; sleep 4; b0=$(badge_now); [ -n "$b0" ] || { sw_up 400; sleep 1; b0=$(badge_now); }
  log "BADGE live, at $(a "date '+%H:%M:%S'" | tr -d '\r'): [$b0]"
  sleep 85; b1=$(badge_now); log "BADGE live, at $(a "date '+%H:%M:%S'" | tr -d '\r'): [$b1] $(echo "$b1" | grep -q 'Затваря скоро' && echo '(changed without a restart: OK)' || echo '(NOT changed)')"
  shot badge/live-after >/dev/null; back 2
  sec "A2c. English and dark (Monday 10:00)"
  ft_lang en-US; ft_night yes
  badge_at en-dark-mon-1000 113010002026.00 'Open until 16:30' shots
  badge_at en-dark-fri-1700 120417002026.00 'opens on Monday at 08:00' shots
  ft_night no; ft_lang bg-BG
  sec "A2d. Another device time zone: America/New_York, Monday 03:00 there = 10:00 in Bulgaria"
  ft_tz America/New_York
  badge_at ny-mon-0300 113003002026.00 'Отворено до 16:30' shots
  ft_date_restore
  ft_app_restart
  log "device date restored: $(a date | tr -d '\r')"
}
w25_tabs() {
  local t k=0 f o p n
  declare -A TP
  sec "A4. Tab switch: three screencaps right after the tap and the settled frame; the scroll position over a switch; Back from a book"
  ft_app_restart; dims; pos_tabs; MY_=$(xy --tab "$(tablabel my)" '=More|=Още')
  TP[home]="$HOME_"; TP[news]="$NEWS"; TP[catalog]="$CAT"; TP[more]="$MORE_"; TP[my]="$MY_"
  mkdir -p $OUT/shots/tabs
  for t in news more catalog home my news home more catalog; do
    [ -n "${TP[$t]}" ] || { log "TAB-ENTRY $t: no position"; continue; }
    k=$((k + 1)); n=$(printf %02d $k)-$t
    a "rm -f /sdcard/tb*.png; input tap ${TP[$t]}; screencap -p /sdcard/tb1.png; screencap -p /sdcard/tb2.png; screencap -p /sdcard/tb3.png; sleep 2; screencap -p /sdcard/tb4.png" >/dev/null 2>&1
    for f in 1 2 3 4; do timeout 20 adb pull /sdcard/tb$f.png $OUT/shots/tabs/$n-$f.png >/dev/null 2>&1; done
    log "TAB-ENTRY $n: content area against the settled frame (shots 1, 2, 3 → 4): $(for f in 1 2 3; do printf '%s ' "$(python3 $W19 rdiff $OUT/shots/tabs/$n-$f.png $OUT/shots/tabs/$n-4.png "0 $((H*12/100)) $W $((H*88/100))" 2>/dev/null)"; done)"
    sleep 1
  done
  for t in home news more catalog my; do
    [ -n "${TP[$t]}" ] || continue
    o=more; [ $t = more ] && o=home
    a input tap ${TP[$t]}; sleep 3
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 700; sleep 0.8; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 700; sleep 2.5
    dump; cp $OUT/ui.xml $OUT/st-$t-0.xml; shot tabs/st-$t-0 >/dev/null
    a input tap ${TP[$o]}; sleep 2.5; a input tap ${TP[$t]}; sleep 3.5
    dump; cp $OUT/ui.xml $OUT/st-$t-1.xml; shot tabs/st-$t-1 >/dev/null
    log "TAB-STATE $t (scrolled, → $o → back): texts $(python3 $W20 sig $OUT/st-$t-0.xml $OUT/st-$t-1.xml); picture difference $(python3 $W19 rdiff $OUT/shots/tabs/st-$t-0.png $OUT/shots/tabs/st-$t-1.png "0 $((H*12/100)) $W $((H*88/100))" 2>/dev/null)"
    a input tap ${TP[$t]}; sleep 2
  done
  a input tap $CAT; waitfor "$RX_RESULTS" 30 >/dev/null; sleep 2; dump
  p=$(python3 $H_/find.py $OUT/ui.xml --clickables $(results_top) $((H*8/10)) 100 | sed -n 2p)
  if [ -n "$p" ]; then
    shot tabs/back-0-list >/dev/null
    a input tap $p; sleep 5; shot tabs/back-0-book >/dev/null
    a "rm -f /sdcard/tb*.png; input keyevent 4; screencap -p /sdcard/tb1.png; screencap -p /sdcard/tb2.png; screencap -p /sdcard/tb3.png; screencap -p /sdcard/tb4.png; sleep 2.5; screencap -p /sdcard/tb5.png" >/dev/null 2>&1
    for f in 1 2 3 4 5; do timeout 20 adb pull /sdcard/tb$f.png $OUT/shots/tabs/back-$f.png >/dev/null 2>&1; done
    log "BACK from a book: against the settled list (shots 1–4 → 5): $(for f in 1 2 3 4; do printf '%s ' "$(python3 $W19 rdiff $OUT/shots/tabs/back-$f.png $OUT/shots/tabs/back-5.png "0 $((H*12/100)) $W $((H*88/100))" 2>/dev/null)"; done); the list before against after: $(python3 $W19 rdiff $OUT/shots/tabs/back-0-list.png $OUT/shots/tabs/back-5.png "0 $((H*12/100)) $W $((H*88/100))" 2>/dev/null)"
  else log "BACK from a book: no row"; fi
}
part_w25a() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w25
  warmup
  CFG=w25; DENS=$(dens); dims; : > $OUT/a11y-w25.txt
  w25_badge
  CFG=empty-light; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt
  ft_empty
  ft_night yes; CFG=empty-dark; : > $OUT/a11y-$CFG.txt; ft_empty; ft_night no
  rot 1; CFG=empty-landscape; : > $OUT/a11y-$CFG.txt; ft_empty; rot 0
  w25_tabs
  sec "A6. Animations off (the three animation scales 0): tabs, quiz answer, event, „Дари спомен“"
  anims 0; ft_app_restart
  sm_cfg anim0
  sm_tabs brief; sm_quiz brief; sm_event no; sm_donate brief
  sm_end
  anims 1
  sec "A9. Crashes and ANRs of the whole part"
  log "W25A $PART (API $SDK): $(since_fatal w25); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR $(grep -c 'ANR in ' $OUT/logcat-live.txt)"
  all_sheets
  diag_end
}

# ---------------------------------------------------------------- 4. devDebug: demo sign-in
dv_notifs() {  # $1 — label
  a dumpsys notification --noredact 2>/dev/null | tr -d '\r' > $OUT/notif-$1.txt
  python3 $FT notif $OUT/notif-$1.txt $PKG 2>&1 | sed "s/^/[$1] /" | tee -a $SUM
}
dv_diary_state() { dump; log "DIARY $1: rating [$(grep -oE 'content-desc="[^"]*(Оценка|ating)[^"]*"' $OUT/ui.xml | head -2 | tr '\n' ' ')] note $(grep -q 'ftnote143' $OUT/ui.xml && echo PRESENT || echo absent); $(texts 8 | cut -c1-200)"; }
dv_diary_open() {  # the diary (history) with the rating row on the screen → 0
  local i
  open_link_dev my/history 5; sleep 1
  for i in 1 2 3 4; do dump; has 'Оценка на книгата|Book rating' && return 0; sw_up 400; sleep 1; done
  return 1
}
dv_rate() {
  local b l t r bt p
  dv_diary_open || { log "DIARY: no rating row: $(texts 14 | cut -c1-300)"; eshot dv/diary-norow >/dev/null; back 1.5; return 1; }
  dv_diary_state "before"
  b=$(xy --bounds content-desc 'Оценка на книгата|Book rating'); read l t r bt <<< "$b"
  a input tap $(( r - (r - l) * 6 / 100 )) $(( (t + bt) / 2 )); sleep 2
  dump; if tap text '=Добави бележка|=Add a note' >/dev/null; then
    sleep 1.2; dump; p=$(xy --all class EditText | sed -n 1p)
    [ -n "$p" ] && { a input tap $p; sleep 1; a input text ftnote143; sleep 1; hide_ime; }
    dump; tap text '=Запази|=Save' >/dev/null; sleep 1.5
  else log "DIARY: no 'Добави бележка': $(texts 14 | cut -c1-300)"; fi
  dv_diary_state "after 5 rosettes and a note"
  eshot dv/$1 >/dev/null
  back 1.5
}
dv_diary_check() {  # $1 — label, $2 — screenshot
  dv_diary_open || log "DIARY $1: rating row not found"
  dv_diary_state "$1"; eshot dv/$2 >/dev/null; back 1.5
}
dv_ck() { python3 $WF checkstate $OUT/ui.xml 'бележките от читателския дневник' | grep -oE "checked=[a-z]+|label not found" | head -1; }
dv_signout() {  # $1 — cancel | keep | rotate | delete, $2 — label
  local i p=""
  ready; tab my; sleep 2.5
  for i in 1 2 3 4 5 6 7 8; do dump; p=$(xy text '=Изход|=Sign out' --maxy $((H*90/100))); [ -n "$p" ] && break; sw_up 400; sleep 1; done
  [ -n "$p" ] || { log "SIGNOUT $2: no „Изход“ in Моето: $(texts 24 | cut -c1-500)"; debug_ui signout; return 1; }
  a input tap $p; sleep 2; dump; eshot dv/so-$2-1-dialog >/dev/null
  log "SIGNOUT $2 dialog: checkbox [$(dv_ck)]; $(texts 8 | cut -c1-420)"
  case $1 in
    cancel)
      tap text '=Отказ|=Cancel' >/dev/null; sleep 1.5; dump
      log "SIGNOUT $2 cancelled: „Изход“ still on the screen $(has 'text="(Изход|Sign out)"' && echo yes || echo NO); $(texts 5 | cut -c1-160)"; top_of; return 0;;
    keep|rotate)
      tap text 'бележките от читателския дневник|notes in the reading diary' >/dev/null; sleep 1.2; dump; eshot dv/so-$2-2-unchecked >/dev/null
      log "SIGNOUT $2 after a tap on the checkbox: [$(dv_ck)]; the note „остават само на този телефон“ $(has 'остават само на този телефон|stay on this phone' && echo SHOWN || echo absent)"
      if [ $1 = rotate ]; then
        rot 1; sleep 2; dump; eshot dv/so-$2-3-landscape >/dev/null
        log "SIGNOUT $2 in landscape: dialog $(has 'Изход от профила|Sign out of' && echo shown || echo GONE); checkbox [$(dv_ck)]; buttons $(has 'text="(Отказ|Cancel)"' && echo visible || echo 'NOT in the dump')"
        rot 0; sleep 2; dump; log "SIGNOUT $2 back in portrait: dialog $(has 'Изход от профила|Sign out of' && echo shown || echo GONE); checkbox [$(dv_ck)]"
      fi;;
  esac
  dump; tap text '=Изход|=Sign out' --last >/dev/null; sleep 4.5; dump
  log "SIGNOUT $2 confirmed: $(has 'text="(Вход|Sign in)"' && echo 'guest (Вход on the screen)' || echo 'NOT a guest screen'); $(texts 8 | cut -c1-240)"
  eshot dv/so-$2-9-after >/dev/null
}
dv_remind() {  # $1 — label, $2 — date: the 2-days-before reminder of „demo-2“ (due = that day + 2)
  set_date $2
  ft_sysdlg
  a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 6; dismiss; ready >/dev/null; tab my >/dev/null; sleep 4
  open_link_dev my/loans; sleep 2; dump
  log "LOANS on $(a "date '+%a %Y-%m-%d %H:%M'" | tr -d '\r'): $(grep -oE 'text="[^"]*(Срок|срок|Due|due|до [0-9]|[0-9]+ (дни|ден)|просроч|verdue)[^"]*"' $OUT/ui.xml | head -6 | tr '\n' ' ' | cut -c1-400)"
  [ -n "${3:-}" ] && eshot dv/loans-$1 >/dev/null
  back 1.5
  sleep 80; run_jobs >/dev/null 2>&1; sleep 15
  dv_notifs $1
}
dv_screens() {  # $1 — label: the signed-in screens as emulator screenshots (FLAG_SECURE)
  local L=$1 t p i
  ready; tab my; sleep 3; eshot dv/$L-01-my >/dev/null; sw_up 500; sleep 1.5; eshot dv/$L-02-my-2 >/dev/null; sw_up 500; sleep 1.5; eshot dv/$L-03-my-3 >/dev/null; top_of
  card_screen; sleep 3; eshot dv/$L-04-card >/dev/null
  dump; tap text "$L_CARDSHOW" >/dev/null && { sleep 3; eshot dv/$L-05-card-full >/dev/null; back 1.5; }
  leave
  open_link_dev my/loans; sleep 2; eshot dv/$L-06-loans >/dev/null; sw_up 500; sleep 1.5; eshot dv/$L-07-loans-2 >/dev/null; back 1.5
  open_link_dev my/history 5; sleep 1; eshot dv/$L-08-history >/dev/null; sw_up 500; sleep 1.5; eshot dv/$L-09-history-2 >/dev/null; back 1.5
  open_link_dev messages; sleep 2; eshot dv/$L-10-messages >/dev/null
  dump; p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $((H/5)) $((H*80/100)) 120); [ -n "$p" ] && { a input tap $p; sleep 2.5; eshot dv/$L-11-message >/dev/null; back 1.5; }
  back 1.5; leave
  for t in 'Моят профил|My profile' 'Моето членство|My membership' 'Известия|Notifications'; do
    ready >/dev/null; tab my >/dev/null; sleep 2; p=""
    for i in 1 2 3 4 5; do dump; p=$(xy text "$t" --maxy $((H*90/100))); [ -n "$p" ] && break; sw_up 400; sleep 1; done
    [ -n "$p" ] && { a input tap $p; sleep 3; eshot dv/$L-12-$(echo "$t" | tr -dc 'a-zA-Z' | cut -c1-12) >/dev/null; dump; log "MY tile '$t' ($L): $(texts 10 | cut -c1-240)"; leave; }
  done
}
part_dv() {
  local i p
  helper_install
  dev_install
  anims 1
  mark dv
  sec "D0. Time zone Europe/Sofia, device date Thursday 3 December 2026 12:00: the demo loan „demo-2“ is due in 2 days (Saturday, closed)"
  ft_tz Europe/Sofia
  set_date 120312002026.00
  warmup
  CFG=dv; DENS=$(dens); dims; : > $OUT/a11y-dv.txt
  sec "D1. Demo sign-in (DEMO-0001 / demo)"
  ready; tab my; sleep 3; eshot dv/00-my-guest >/dev/null
  dv_login || { log "DV: not signed in — the part stops here"; ft_date_restore; all_sheets; diag_end; use_pkg org.chyavorec.app; return 0; }
  eshot dv/00-after-signin >/dev/null
  sec "D2. Loan reminder two days before (Thursday → due Saturday, a closed day): the notification text"
  open_link_dev my/loans; sleep 2; dump; eshot dv/loans-thu >/dev/null
  log "LOANS (Thursday): $(texts 30 | cut -c1-700)"
  back 1.5
  sleep 80; run_jobs; sleep 15
  dv_notifs thu-1200
  a cmd statusbar expand-notifications; sleep 2.5; eshot dv/shade-thu >/dev/null; a cmd statusbar collapse; sleep 1
  sec "D3. The signed-in screens (light)"
  dv_screens light
  sec "D4. Renew"
  open_link_dev my/loans; sleep 2; dump
  p=$(xy text '=Удължи срока|=Renew')
  if [ -n "$p" ]; then a input tap $p; sleep 2.5; eshot dv/renew-1 >/dev/null; dump; log "RENEW: $(texts 30 | grep -oE '(Заявено|Удължен|Нов срок|чака|Удължаването|pending|Renew)[^"]*' | head -4 | tr '\n' '|')"
  else log "RENEW: no „Удължи срока“: $(texts 20 | cut -c1-300)"; fi
  back 1.5
  sec "D5. Diary: 5 rosettes and a note on the first book"
  dv_rate diary-1-rated
  sec "D6. Sign-out: cancel; then keep the diary (checkbox unticked, rotated while open) → sign in → the diary is back"
  dv_signout cancel c1
  dv_signout rotate k1
  dv_diary_check "as a guest after the sign-out (kept)" diary-2-guest
  dv_login
  dv_diary_check "after the next sign-in (kept → expected PRESENT)" diary-3-kept
  sec "D7. Sign-out with the default (delete the diary) → sign in → the diary is empty; a sign-out with an empty diary has no checkbox"
  dv_signout delete d1
  dv_login
  dv_diary_check "after the next sign-in (deleted → expected absent)" diary-4-deleted
  dv_signout cancel c2
  sec "D8. Reminder texts by weekday (each: new date, restart, loans, 80 s, jobs forced)"
  dv_remind mon-1100 113011002026.00 shot
  dv_remind fri-1200 120412002026.00
  dv_remind fri-1730 120417302026.00
  dv_remind sat-1100 120511002026.00
  dv_remind wed-2030-quiet-expect-none 120220302026.00
  a cmd statusbar expand-notifications; sleep 2.5; eshot dv/shade-end >/dev/null; a cmd statusbar collapse; sleep 1
  sec "D9. The signed-in screens in dark, and in English + dark"
  ft_night yes; ft_app_restart; dv_screens dark
  ft_lang en-US; ft_app_restart; dv_screens en-dark
  dv_signout cancel en
  ft_lang bg-BG; ft_night no
  sec "D10. StrictMode and errors of the debug build"
  python3 $WF strict $OUT/logcat-live.txt $PKG > $OUT/strictmode.txt 2>&1; head -16 $OUT/strictmode.txt | cut -c1-300 | tee -a $SUM
  ft_date_restore
  log "DV $PART (API $SDK): $(since_fatal dv); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR $(grep -c 'ANR in ' $OUT/logcat-live.txt); StrictMode lines $(grep -c ' StrictMode' $OUT/logcat-live.txt)"
  all_sheets
  diag_end
  use_pkg org.chyavorec.app
}

# ---------------------------------------------------------------- 5. main-thread CPU per frame of the main flows
pf_tile() {  # $1 — tile label in Още → P_TILE (position, after scrolling to it)
  local i
  a input tap $MORE_; sleep 2.5; P_TILE=""
  for i in 1 2 3 4 5; do dump; P_TILE=$(xy text "$1" --maxy $((H*90/100))); [ -n "$P_TILE" ] && return 0; sw_up 300; sleep 1; done
  return 1
}
pf_round() {  # $1 — variant, $2 — round: a new process, the main flows, each interaction in its own trace
  local v=$1 r=$2 p o
  v_use $v; v_launch
  [ $r = 1 ] && mem pf-$v-start
  wm "home-fling@$v@r$r" 1.5 gest g-scroll
  a input tap $HOME_; sleep 2
  w_catalog; dump; p=$(python3 $H_/find.py $OUT/ui.xml --clickables $(results_top) $((H*8/10)) 100 | sed -n 1p)
  if wt "book-open@$v@r$r" 4.5 "$p"; then wm "book-scroll@$v@r$r" 1.5 a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 300; back 3; fi
  a input tap $NEWS; sleep 4; segstate | grep -q 'News\[checked=true' || segment news >/dev/null
  dump; p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $((H*30/100)) $((H*80/100)) 200)
  wt "article-open@$v@r$r" 4.5 "$p" && back 3
  wm "news-fling@$v@r$r" 1.5 gest g-scroll
  a input tap $NEWS; sleep 2; dump; p=$(xy text "$L_CAL" --maxy $((H/2)))
  wt "calendar-open@$v@r$r" 4 "$p"
  dump; has 'content-desc="(List view|Изглед списък)"' && { tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
  dump; p=$(python3 $H_/find.py $OUT/ui.xml --clickables $((H/4)) $((H*85/100)) 150 | sed -n 1p)
  wt "event-open@$v@r$r" 4.5 "$p" && back 3
  segment news >/dev/null
  a input tap $MORE_; sleep 3; dump; p=$(xy text "$L_GALLERY")
  if wt "gallery-open@$v@r$r" 5 "$p"; then
    dump; p=$(xy --all text 'снимки|снимка|photos|photo' | sed -n 1p)
    if wt "album-open@$v@r$r" 6 "$p"; then
      dump; p=$(photo_cells | sed -n 1p)
      if wt "photo-open@$v@r$r" 4 "$p"; then wm "photo-swipe@$v@r$r" 2.5 a input swipe $((W*85/100)) $((H/2)) $((W*15/100)) $((H/2)) 150; back 2; fi
      back 2
    fi
    back 2
  fi
  leave
  if pf_tile "$L_TIMELINE" && wt "timeline-open@$v@r$r" 5 "$P_TILE"; then wm "timeline-fling@$v@r$r" 1.5 gest g-scroll; fi; leave
  if pf_tile "$L_QUIZ" && wt "quiz-open@$v@r$r" 6 "$P_TILE"; then
    dump; o=$(python3 $W24 quizopts $OUT/ui.xml $H $W | grep -m1 '^A' | cut -f1); o=${o#A }
    wt "quiz-answer@$v@r$r" 3.5 "$o"
  fi; leave
  if pf_tile "$L_DONATE" && wt "donate-open@$v@r$r" 4 "$P_TILE"; then :; fi; leave
  if pf_tile '=Settings|=Настройки' && wt "settings-open@$v@r$r" 4 "$P_TILE"; then wm "settings-fling@$v@r$r" 1.5 gest g-scroll; fi; leave
  a input tap $MY_; sleep 3; wm "my-fling@$v@r$r" 1.5 gest g-scroll
  a input tap $MORE_; sleep 3; wm "more-fling@$v@r$r" 1.5 gest g-scroll
  [ $r = ${PF_ROUNDS:-3} ] && mem pf-$v-after-walk
}
part_pf() {
  local r v
  w_setup
  for r in $(seq 1 ${PF_ROUNDS:-3}); do
    sec "P$r. Round $r: per build a new process; Home fling, book, article, News fling, calendar, event, gallery → album → photo, timeline, quiz, „Дари спомен“, settings, Моето, Още"
    for v in $(w_order $r base x); do pf_round $v $r; done
  done
  w_end
}

# ---------------------------------------------------------------- 6. older parts with v1.2.42 as the same package
ft_base_same_pkg() {
  [ -f app-base-upd.apk ] || { log "app-base-upd.apk missing"; return 1; }
  cp app-base-upd.apk app-base.apk; cp apk-base-upd-ref.txt apk-base-ref.txt
  log "base for this part: $(cat apk-base-ref.txt)"
}

part_ft() {
  case "$FT_PARTS" in *" $PART "*) ;; *) return 1;; esac
  case $PART in
    vis*) part_vis;;
    big33) part_big;;
    fn*) part_fn;;
    cr*) part_cr;;
    w25a*) part_w25a;;
    dv*) part_dv;;
    pf*) part_pf;;
    st33) ft_base_same_pkg && { PART=start38a; part_start38; PART=st33; };;
    ntf33) ft_base_same_pkg; part_ng36;;
  esac
  return 0
}
