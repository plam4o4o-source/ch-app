# TEMPORARY (debug/w27-check; results in emulator-results/v146check): emulator check of the merged wave 27
# (b6584400 on claude/charming-rubin-3lzor2, the 1.2.46 candidate). Loaded by run.sh after w26c.sh; uses the
# functions of the older parts. Builds: app.apk — prodRelease (minified) x86_64 of b6584400, org.chyavorec.app;
# app-base.apk — main c71e82e8 (release 1.2.45) as org.chyavorec.app.b (A/B steps in the same emulator run).
# Parts (API 33; names ending in 36x — API 36):
#   w27a33 / w27a36x — 1 library and centre hours (Contacts blocks, Home badge, book badge at 10:00 and 13:00 on a
#                      weekday, Europe/Sofia); 3 „Стани член“ (from Още and from Моето › Моето членство as a guest;
#                      fields, kind, validation errors — send is tapped ONLY with the consent unchecked AND offline);
#                      4 global search quick answers and the pill; 5 catalogue typing; 7 documents sizes, theme /
#                      language dialogs; 8 Settings / search / documents rows. On API 33 the rows and dialogs on 1.2.45.
#   w27t33 / w27t36x — 6 tablet 1600x2560 px at density 320 (800x1280 dp) and landscape (1280x800 dp): News grid,
#                      article width, catalogue placeholder and book on the right, „Искам да прочета“ in the right pane
#   w27w33 / w27w36x — 2 the main widget of 1.2.46 and of 1.2.45 on the home screen; the opening-hours line across
#                      Tue 08:00, Tue 16:30 and Wed 16:00 (device clock, Europe/Sofia), polled every ~2 s
W27C_PARTS=" w27a33 w27a36x w27t33 w27t36x w27w33 w27w36x w27j33 w27j36x w27f33 w27f36x "
W20_PARTS="$W20_PARTS $W27C_PARTS"
WK=$H_/w27c.py
L_JOIN='=Стани член|=Become a member'
L_JSEND='=Изпрати заявлението|=Send the application'
RX_JCONSENT='Желая да бъда приет|I wish to be admitted'
L_JNAME='Име, презиме и фамилия *|First, middle and last name *'
L_JPLACE='Населено място и адрес *|Town or village and address *'
L_JPHONE='Телефон *|Phone *'
L_JEMAIL='Имейл (ако имаш)|E-mail (if you have one)'
L_JMINOR='спомагателен член (до 18|associate member (under 18'
L_JADULT='действителен член (навършени|full member (18 and over'
L_JORG='Колективно — организация|Collective — an organisation'
L_JPARENT='Име на родител / настойник|guardian’s name'
L_JORGF='Наименование на организацията|Name of the organisation|name of the organisation'
RX_JOFFLINE='Няма връзка с интернет. Заявлението|No internet connection. Your application'
RX_JSENT='Заявлението е изпратено|application has been sent|Application sent'
RX_JSENDTXT='Изпрати заявлението|Send the application'

w27_cfg() { CFG=$1; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt; }
w27_end() {
  sec "Z0. Crashes and ANRs of the whole part"
  log "W27C $PART (API $SDK): $(since_fatal w27c); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR lines $(grep -c 'ANR in ' $OUT/logcat-live.txt), app process deaths $(grep -cE 'Process org\.chyavorec\.app[^ ]* .*has died' $OUT/logcat-live.txt)"
  log "W27C $PART app FATAL blocks: $(grep -A3 'FATAL EXCEPTION' $OUT/logcat-live.txt | grep -c 'Process: org\.chyavorec'); ANR of the app: $(grep -cE 'ANR in org\.chyavorec' $OUT/logcat-live.txt)"
  grep -E 'FATAL EXCEPTION|ANR in |Process: org\.chyavorec' -A2 $OUT/logcat-live.txt | head -24 | cut -c1-240 | tee -a $SUM
  all_sheets
  diag_end
}
scroll_find() {  # $1 — text (find.py syntax): scrolls down slowly until it is on the screen → P_FOUND
  local i
  P_FOUND=""
  for i in $(seq 1 ${2:-14}); do dump; P_FOUND=$(xy text "$1" --maxy $((H*90/100))); [ -n "$P_FOUND" ] && return 0; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*42/100)) 450; sleep 1; done
  return 1
}

# ================================================================ 1. library vs centre hours
h_badges() { python3 $WK badges $OUT/ui.xml | tr '\n' '|' | cut -c1-900; }
h_scan() {  # $1 — label: Home badge, book badge, Contacts blocks (with shots)
  local L=$1 i
  ft_app_restart; tab home >/dev/null; sleep 3; top_of
  for i in $(seq 1 9); do dump; grep -qE '(text|content-desc)="(Читалище|Centre) · ' $OUT/ui.xml && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; done
  mkdir -p $OUT/hours; cp $OUT/ui.xml $OUT/hours/$L-home.xml 2>/dev/null; shot hours/$L-1-home >/dev/null
  log "HOURS $L home (device $(a "date '+%a %d %b %H:%M %Z'" | tr -d '\r')): $(grep -oE '(text|content-desc)="(Читалище|Centre) · [^"]*"' $OUT/ui.xml | head -2 | tr '\n' ' ')"
  log "    home nodes: $(h_badges)"
  link "$BOOK_URL" >/dev/null; sleep 5
  for i in 1 2 3; do dump; grep -qE '(text|content-desc)="(Отворено|Затворено|Затваря|Отваря|Open|Closed|Closing|Opens)[^"]*"' $OUT/ui.xml && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*50/100)) 500; sleep 1; done
  cp $OUT/ui.xml $OUT/hours/$L-book.xml 2>/dev/null; shot hours/$L-2-book >/dev/null
  log "HOURS $L book: $(grep -oE '(text|content-desc)="(Отворено|Затворено|Затваря|Отваря|Open|Closed|Closing|Opens)[^"]*"' $OUT/ui.xml | head -3 | tr '\n' ' ')"
  log "    book nodes (h = height in px; one line of labelMedium at 420 dpi ≈ 42 px): $(h_badges)"
  back 2
  link "$SITE/kontakti" >/dev/null; sleep 5
  for i in $(seq 1 7); do dump; [ -n "$(xy text '=Библиотека|=Library' --maxy $((H*70/100)))" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; done
  cp $OUT/ui.xml $OUT/hours/$L-contacts.xml 2>/dev/null; shot hours/$L-3-contacts >/dev/null
  log "HOURS $L contacts: $(h_badges)"
  a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*45/100)) 500; sleep 1.5; dump; shot hours/$L-4-contacts-2 >/dev/null
  log "    contacts after a short scroll: $(h_badges)"
  back 2
}
w27_hours() {
  local f
  w27_cfg hours
  sec "1. Library vs centre hours: the live /library page, Contacts at the device's own time, then Wednesday 2 Dec 10:00 and 13:00 (Europe/Sofia)"
  mark hours
  log "RUNNER /library: $(timeout 40 curl -s --max-time 30 "$SITE/library" | sed 's/<[^>]*>/\n/g' | grep -E '[0-9]{2}:[0-9]{2}|[Пп]онеделник|[Сс]ъбота|почивн' | tr -s ' \t' ' ' | head -8 | tr '\n' '|' | cut -c1-500)"
  log "RUNNER /kontakti: $(timeout 40 curl -s --max-time 30 "$SITE/kontakti" | sed 's/<[^>]*>/\n/g' | grep -E '[0-9]{2}:[0-9]{2} ?[–-]' | tr -s ' \t' ' ' | head -6 | tr '\n' '|' | cut -c1-400)"
  link "$SITE/kontakti" >/dev/null; sleep 8
  for i in $(seq 1 7); do dump; [ -n "$(xy text '=Библиотека|=Library' --maxy $((H*70/100)))" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; done
  cap 01-contacts-now 1; log "HOURS contacts at the device's own time ($(a date | tr -d '\r')): $(h_badges)"
  back 2
  f=$(a "grep -rl 'library-hours' /data/data/$PKG/ 2>/dev/null" | tr -d '\r' | head -3 | tr '\n' ' ')
  log "HOURS cache files with 'library-hours': ${f:-none}"
  for x in $f; do log "    $x: $(a "grep -ao 'library-hours.\{0,200\}' $x 2>/dev/null" | tr -d '\r' | head -2 | tr '\n' '|' | cut -c1-300)"; done
  ft_tz Europe/Sofia
  set_date 120210002026.00; h_scan wed-1000
  set_date 120213002026.00; h_scan wed-1300
  set_date 120207302026.00; h_scan wed-0730
  set_date 120212002026.30; h_scan wed-1200
  sec "1b. English, Wednesday 10:00 and 13:00 (Home and Contacts)"
  ft_lang en-US
  set_date 120210002026.00; h_scan en-wed-1000
  set_date 120213002026.00; h_scan en-wed-1300
  ft_lang bg-BG
  sec "1c. Book page at font scale 1.3 (13:00): the badge falls back to the short text or wraps"
  a settings put system font_scale 1.3; set_date 120213002026.00; ft_app_restart
  link "$BOOK_URL" >/dev/null; sleep 5; dump; shot hours/font130-wed-1300-book >/dev/null; log "HOURS font 1.3 book: $(h_badges)"; back 2
  a settings put system font_scale 1.0
  ft_date_restore; ft_app_restart
  log "HOURS: $(since_fatal hours)"
}

# ================================================================ 3. „Стани член“
j_consent() { dump; python3 $WK consent $OUT/ui.xml "$RX_JCONSENT"; }
j_state() { dump; log "JOIN $1: $(python3 $WK fields $OUT/ui.xml | tr '\n' '|' | cut -c1-900); parent field $(has "$(echo "$L_JPARENT" | cut -d'|' -f1)|guardian" && echo SHOWN || echo absent); org field $(has 'Наименование на организацията|name of the organisation' && echo SHOWN || echo absent); offline notice $(has "$RX_JOFFLINE" && echo 'SHOWN (a send was attempted!)' || echo absent); sent $(has "$RX_JSENT" && echo 'SHOWN (!!)' || echo no); consent $(python3 $WK consent $OUT/ui.xml "$RX_JCONSENT")"; }
j_type() {  # $1 — field label, $2 — text
  top_of; sleep 0.5
  scroll_find "$1" || { log "JOIN: field '$1' not found"; return 1; }
  a input tap $P_FOUND; sleep 1.2; ime_type "$2" 90; sleep $(( ${#2} / 8 + 2 ))
}
j_tap() {  # $1 — text: scrolls to it and taps
  top_of; sleep 0.5
  scroll_find "$1" || { log "JOIN: '$1' not found"; return 1; }
  a input tap $P_FOUND; sleep 1.5
}
j_send_safe() {  # $1 — label. Taps „Изпрати заявлението“ ONLY when the consent box is visibly unchecked AND the device is offline.
  local st p ap
  ap=$(a settings get global airplane_mode_on | tr -d '\r')
  [ "$ap" = 1 ] || { log "JOIN $1: airplane mode is '$ap' — send NOT tapped (safety)"; return 1; }
  top_of; sleep 0.5
  scroll_find "$L_JSEND" 16 || { log "JOIN $1: send button not found"; return 1; }
  st=$(python3 $WK consent $OUT/ui.xml "$RX_JCONSENT")
  if ! echo "$st" | grep -q 'checkable=true checked=false'; then
    a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*60/100)) 500; sleep 1.2; dump
    st=$(python3 $WK consent $OUT/ui.xml "$RX_JCONSENT")
  fi
  echo "$st" | grep -q 'checkable=true checked=false' || { log "JOIN $1: consent state '$st' — send NOT tapped (safety)"; return 1; }
  p=$(xy text "$L_JSEND" --maxy $((H*92/100)))
  [ -n "$p" ] || { log "JOIN $1: send button off screen after the consent check — not tapped"; return 1; }
  dump; st=$(python3 $WK consent $OUT/ui.xml "$RX_JCONSENT")
  echo "$st" | grep -q 'checkable=true checked=false' || { log "JOIN $1: consent state '$st' on the final check — send NOT tapped"; return 1; }
  log "JOIN $1: consent [$st], airplane mode on → tap „Изпрати заявлението“ @ $p (validation must stop it: the consent is required)"
  a input tap $p; sleep 3
}
w27_join() {
  local p
  w27_cfg join
  sec "3. „Стани член“: from Още (tile) and from Моето › Моето членство as a guest; fields, kind, validation errors (send only with the consent unchecked and offline), light / dark"
  mark join
  ime_init
  more_tile "$L_JOIN" || { log "JOIN: tile not found in Още"; }
  sleep 2; cap 01-from-more 0; log "JOIN from Още: $(texts 14 | cut -c1-400)"
  for p in 2 3 4 5 6 7 8; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 600; sleep 1.2; cap 0$p-scroll-$p 0; has "$RX_JSENDTXT" && has 'chitalishte_yavorec|chyavorec.org' && break; done
  leave
  if my_tile '=Моето членство|=My membership'; then
    sleep 2; cap 10-membership-guest 0; log "MEMBERSHIP guest: invite $(has 'Още не си член|Not a member yet' && echo SHOWN || echo absent); $(texts 14 | cut -c1-400)"
    dump; p=$(xy text "$L_JOIN" --last)
    if [ -n "$p" ]; then a input tap $p; sleep 3; cap 11-from-membership 0; log "JOIN from Моето членство: $(texts 8 | cut -c1-300)"; else log "MEMBERSHIP: no „Стани член“ button"; debug_ui membership; fi
  fi
  leave
  sec "3b. The form: send tapped with every field empty (offline, consent unchecked) → field errors"
  offline
  more_tile "$L_JOIN" >/dev/null; sleep 2
  ime_use pc
  j_state empty-before
  if j_send_safe empty; then cap 20-empty-sent 0; j_state empty-after-send; top_of; cap 21-empty-errors-top 1; j_state empty-top
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 600; cap 22-empty-errors-2 1; fi
  sec "3c. Filled name / place / phone, a bad e-mail, kind → minor (parent field), org, back to minor with no parent; send again"
  j_type "$L_JNAME" "Тест Тестов Тестов"; cap 30-name 0
  j_type "$L_JPLACE" "с. Яворец, ул. Тестова 1"
  j_type "$L_JPHONE" "0888000000"
  j_type "$L_JEMAIL" "test@"; cap 31-fields 0; j_state filled
  j_tap "$L_JMINOR" && { cap 32-minor 0; j_state minor; }
  j_tap "$L_JORG" && { cap 33-org 0; j_state org; }
  j_tap "$L_JMINOR" && { cap 34-minor-again 0; j_state minor-again; }
  if j_send_safe invalid; then cap 35-invalid-sent 0; j_state invalid-after-send; top_of; cap 36-invalid-top 1
    for p in 1 2 3 4 5 6; do a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*36/100)) 600; sleep 1; dump; has 'Моля, напиши името на родителя|parent’s or guardian’s name\.' && break; done
    cap 37-invalid-parent 1
    for p in 1 2 3 4 5 6; do a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*36/100)) 600; sleep 1; dump; has "$RX_JSENDTXT" && break; done
    cap 38-invalid-bottom 1; fi
  j_tap "$L_JADULT" && { cap 39-adult 0; j_state adult; }
  sec "3d. Dark theme (system night mode): the form with the errors"
  ft_night yes; sleep 2; top_of; cap 40-dark-top 1
  a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*36/100)) 600; cap 41-dark-2 1
  for p in 1 2 3 4 5 6 7; do a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*36/100)) 600; sleep 1; dump; has "$RX_JSENDTXT" && break; done
  cap 42-dark-bottom 1; j_state dark
  ft_night no; sleep 2
  ime_use default; hide_ime
  leave
  online; sleep 12; log "online again: airplane $(a settings get global airplane_mode_on | tr -d '\r')"
  log "JOIN: logcat lines with 'membership' since the start of the section: $(since join 'api/membership|chlenstvo' | head -5 | cut -c1-200 | tr '\n' '|')"
  log "JOIN: $(since_fatal join)"
}

# ================================================================ 4. global search quick answers, pill
s_query() {  # $1 — label, $2 — query: types into the expanded Home search, waits for results
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null 2>&1; sleep 1
  ime_type "$2" 70; sleep $(( ${#2} / 12 + 6 ))
  cap $1 0
  log "SEARCH '$2': quick answer $(has 'text="(Бърз отговор|Quick answer|БЪРЗ ОТГОВОР|QUICK ANSWER)"' && echo SHOWN || echo absent); $(python3 $WK where $OUT/ui.xml '^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)' $W | tr '\n' '|' | cut -c1-700)"
  log "    texts: $(texts 16 | cut -c1-600)"
}
s_source() {  # $1 — label: taps „Източник: …“ → the page
  local p
  dump; p=$(xy text 'Източник:|Source:')
  [ -n "$p" ] || { log "SEARCH $1: no „Източник:“"; return 1; }
  a input tap $p; sleep 5; cap $1 0
  log "SEARCH $1: after the source tap: fg $(fg); $(texts 10 | cut -c1-400)"
  back 2; dump; log "SEARCH $1: after Back: $(sbstate 2>/dev/null | cut -c1-200); $(texts 6 | cut -c1-200)"
}
s_reopen() { leave; ready >/dev/null; tab home >/dev/null; sleep 2; top_of; tap text "$L_HOMESEARCH" >/dev/null; sleep 2.5; dump; log "SEARCH reopened: $(sbstate 2>/dev/null | cut -c1-160)"; }
w27_search() {
  w27_cfg gsearch
  sec "4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source"
  mark gs
  ime_init; ime_use pc
  ready; tab home >/dev/null; sleep 2; top_of; cap 01-home-collapsed 1
  log "SEARCH collapsed: field $(python3 $WK where $OUT/ui.xml 'Търси книга|Search books' $W | head -1)"
  tap text "$L_HOMESEARCH" >/dev/null; sleep 2.5; cap 02-expanded-empty 0
  log "SEARCH expanded: field $(python3 $WK where $OUT/ui.xml 'Търси книга|Search books' $W | head -1); IME $(ime_shown)"
  s_query 03-qa-library "кога работи библиотеката"
  s_source 04-qa-library-source
  s_reopen
  s_query 05-qa-chairman "кой е председателят"
  s_source 06-qa-chairman-source
  s_reopen
  s_query 07-results-vazov "вазов"
  hide_ime; cap 08-results-vazov-noime 1
  log "SEARCH result rows: $(python3 $WK rows $OUT/ui.xml $((H*12/100)) $((H*92/100)) | tail -1)"
  ft_night yes; sleep 2; cap 09-results-dark 1
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null 2>&1; sleep 1; ime_type "кога работи библиотеката" 60; sleep 7; hide_ime; cap 10-qa-dark 1
  back 1.5; dump; has 'Търси книга|Search books' || back 1.5
  cap 11-collapsed-dark 1
  ft_night no; sleep 2
  ime_use default
  leave
  log "SEARCH: $(since_fatal gs)"
}

# ================================================================ 5. catalogue typing (w_search of w26c + rows)
w27_catalog() {
  local n0
  w27_cfg catalog
  sec "5. Catalogue: typing (Cyrillic, test IME), the rows after typing settles (title / author / cover), „×“ clears"
  mark cat
  ime_init
  ready; tab catalog; waitfor "$RX_RESULTS" 60 >/dev/null; n0=$(rcount); cap 01-all 0; log "CATALOG all: $n0 results"
  ime_use pc
  tap text "$L_SEARCH" >/dev/null || tap class EditText >/dev/null; sleep 1.5
  ime_type "ва" 300; sleep 0.4; shot tour/$CFG/02a-va-0.4s >/dev/null; sleep 3.5; cap 02-va 0; log "CATALOG 'ва': field [$(ftext)] $(rcount) results; $(python3 $WK rows $OUT/ui.xml $(results_top) $((H*90/100)) | tr '\n' '|' | cut -c1-500)"
  ime_type "зов" 300; sleep 0.4; shot tour/$CFG/03a-vazov-0.4s >/dev/null; sleep 3.5; cap 03-vazov 0; log "CATALOG 'вазов': field [$(ftext)] $(rcount) results; $(python3 $WK rows $OUT/ui.xml $(results_top) $((H*90/100)) | tr '\n' '|' | cut -c1-500)"
  hide_ime; cap 04-vazov-noime 1
  dump; if tap content-desc '=Изчисти|=Clear' >/dev/null; then sleep 3; cap 05-cleared 0; log "CATALOG after „×“: field [$(ftext)] $(rcount) results (all: $n0)"; else log "CATALOG: no „×“: $(texts 14 | cut -c1-300)"; fi
  tap text "$L_SEARCH" >/dev/null || tap class EditText >/dev/null; sleep 1.5
  ime_type "щъркел" 120; sleep 4; cap 06-shtarkel 0; log "CATALOG 'щъркел': field [$(ftext)] $(rcount) results; $(python3 $WK rows $OUT/ui.xml $(results_top) $((H*90/100)) | tr '\n' '|' | cut -c1-400)"
  ime_del 6 150; sleep 0.3; shot tour/$CFG/07a-deleted-0.3s >/dev/null; sleep 3.5; cap 07-deleted 0; log "CATALOG after deleting: field [$(ftext)] $(rcount) results (all: $n0)"
  ime_type "12" 250; sleep 4; cap 08-12 0; log "CATALOG '12': $(rcount) results; $(python3 $WK rows $OUT/ui.xml $(results_top) $((H*90/100)) | tail -1)"
  hide_ime; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 300; sleep 2.5; cap 09-12-scrolled 0; log "CATALOG '12' scrolled: $(python3 $WK rows $OUT/ui.xml $((H*12/100)) $((H*90/100)) | tail -1)"
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null; sleep 2
  ime_use default; hide_ime
  log "CATALOG: $(since_fatal cat)"
  leave
}

# ================================================================ 7. polish, 8. list rows
p_docs() {  # $1 — label
  link "$SITE/load" >/dev/null; sleep 6
  cap docs-$1-1 0; log "DOCS $1: $(python3 $WK sizes $OUT/ui.xml)"
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 500; cap docs-$1-2 1.5; log "DOCS $1 (scrolled): $(python3 $WK sizes $OUT/ui.xml)"
  back 2
}
p_dialogs() {  # $1 — label: Settings top, the theme and language dialogs (the gap above „Затвори“)
  open_settings || return 1
  sleep 1.5; cap settings-$1-top 0
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; cap settings-$1-2 1.5
  if settings_item '=Тема|=Theme' >/dev/null; then sleep 2; cap theme-dialog-$1 0; log "THEME DIALOG $1: $(python3 $WK gap $OUT/ui.xml $DENS)"; back 1.5; fi
  if settings_item '=Език|=Language' >/dev/null; then sleep 2; cap lang-dialog-$1 0; log "LANGUAGE DIALOG $1: $(python3 $WK gap $OUT/ui.xml $DENS)"; back 1.5; fi
  leave
}
p_search_list() {  # $1 — label: the Home search results for „вазов“ (rows)
  ime_init; ime_use pc
  ready; tab home >/dev/null; sleep 2; top_of
  tap text "$L_HOMESEARCH" >/dev/null; sleep 2.5
  ime_type "вазов" 120; sleep 7; hide_ime; cap search-$1 1
  log "SEARCH LIST $1: $(python3 $WK rows $OUT/ui.xml $((H*12/100)) $((H*92/100)) | tail -1); $(texts 12 | cut -c1-300)"
  ime_use default; back 1.5; leave
}
w27_polish() {
  w27_cfg polish
  sec "7/8. Documents sizes (КБ/МБ, English KB/MB), Settings rows, the theme and language dialogs (gap above „Затвори“)"
  mark pol
  p_docs bg
  p_dialogs bg
  ft_lang en-US; ft_app_restart
  p_docs en
  p_dialogs en
  ft_lang bg-BG; ft_app_restart
  log "POLISH: $(since_fatal pol)"
}

part_w27a() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w27c
  warmup
  w27_hours
  w27_join
  w27_search
  w27_catalog
  w27_polish
  if [ "$SDK" = 33 ] && [ -f app-base.apk ]; then
    sec "AB. Rows and dialogs on main c71e82e8 (release 1.2.45, org.chyavorec.app.b): Settings, documents, search list, theme / language dialogs"
    timeout 240 adb install -r app-base.apk 2>&1 | tail -1
    use_pkg org.chyavorec.app.b
    a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
    log "BASE installed: $(cat apk-base-ref.txt 2>/dev/null | cut -c1-120); $(ver)"
    launch >/dev/null; sleep 7; dismiss; ready >/dev/null; dims
    tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; tab home >/dev/null; sleep 3
    w27_cfg base
    p_docs base
    p_dialogs base
    p_search_list base
    a am force-stop $PKG
    use_pkg org.chyavorec.app
  fi
  w27_cfg rows-new
  p_search_list new
  w27_end
}

# ================================================================ 6. tablet
t_where() { python3 $WK where $OUT/ui.xml "$1" $W | head -${2:-3} | tr '\n' '|' | cut -c1-500; }
t_news() {  # $1 — label
  ready >/dev/null; tab news >/dev/null; sleep 5; segstate | grep -q 'News\[checked=true' || segment news; sleep 2
  cap 10-news 1; log "TABLET $1 news: $(python3 $WK cols $OUT/ui.xml $W $H)"
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 500; cap 11-news-2 1.5; log "TABLET $1 news scrolled: $(python3 $WK cols $OUT/ui.xml $W $H)"
  top_of
}
t_article() {  # $1 — label
  if open_article; then sleep 2; cap 20-article 0
    log "TABLET $1 article: $(python3 $WK textw $OUT/ui.xml $W $DENS | tr '\n' '|')"
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 500; cap 21-article-2 1.5
    log "TABLET $1 article scrolled: $(python3 $WK textw $OUT/ui.xml $W $DENS | tr '\n' '|')"
    back 2
  else log "TABLET $1: article not opened: $(texts 8 | cut -c1-200)"; cap 20-article-failed 0; back 2; fi
  leave
}
t_catalog() {  # $1 — label
  local p
  ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 60 >/dev/null; sleep 2
  cap 30-catalog 0; log "TABLET $1 catalogue: placeholder [$(t_where 'Избери книга вляво|Pick a book on the left' 1)]; results header [$(t_where '[0-9]+ (резултата?|results?)' 1)]"
  dump; p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $(results_top) $((H*85/100)) 100)
  if [ -n "$p" ]; then a input tap $p; sleep 5; cap 31-catalog-book 0
    log "TABLET $1 catalogue after a tap on the first row (@ $p): placeholder [$(t_where 'Избери книга вляво|Pick a book on the left' 1)]; want button [$(t_where '^(Искам да прочета|Want to read)$' 1)]; texts: $(texts 10 | cut -c1-300)"
    back 2; sleep 1; cap 32-catalog-after-back 0; log "TABLET $1 after Back: placeholder [$(t_where 'Избери книга вляво|Pick a book on the left' 1)]"
  else log "TABLET $1: no catalogue row to tap"; fi
  leave
}
t_want() {  # $1 — label
  local p
  if open_want_list; then sleep 2; cap 40-want 0
    log "TABLET $1 want-to-read: title [$(t_where '^(Искам да прочета|Want to read)$' 2)]; cells right of 35% W: $(python3 $WK cols $OUT/ui.xml $W $H $((W*35/100)))"
    log "TABLET $1 want-to-read texts: $(texts 14 | cut -c1-400)"
    dump; p=$(python3 $H_/find.py $OUT/ui.xml --clickables $((H*15/100)) $((H*80/100)) 150 | awk -v m=$((W*40/100)) '$1 > m' | head -1)
    if [ -n "$p" ]; then a input tap $p; sleep 5; cap 41-want-book 0; log "TABLET $1 a cover tapped (@ $p): $(t_where '^(Искам да прочета|Want to read|Премахни|Remove)' 2); $(texts 8 | cut -c1-240)"; back 2; cap 42-want-after-back 1; fi
  else cap 40-want-failed 0; fi
  leave
}
part_w27t() {
  local n=0 inv
  helper_install
  a am force-stop $PKG
  anims 1
  mark w27c
  warmup
  sec "6a. „Искам да прочета“: books added by inventory-number links (phone layout)"
  for inv in $(seq 1 40); do want_add "$SITE/elektronen-katalog?inv=$inv" && n=$((n + 1)); [ $n -ge 7 ] && break; done
  log "WANT added $n books (inv 1..$inv)"
  mark tab
  sec "6b. Tablet portrait 1600x2560 px at density 320 (800x1280 dp)"
  a wm size 1600x2560; a wm density 320; sleep 4; ft_app_restart; w27_cfg tablet-portrait
  log "TABLET: $(cfg_desc)"
  ready >/dev/null; tab home >/dev/null; cap 01-home 3
  t_news portrait; t_article portrait; t_catalog portrait; t_want portrait
  sec "6c. Tablet landscape (2560x1600 px, 1280x800 dp)"
  rot 1; sleep 3; ready >/dev/null; w27_cfg tablet-landscape
  log "TABLET: $(cfg_desc)"
  tab home >/dev/null; cap 01-home 3
  t_news landscape; t_article landscape; t_catalog landscape; t_want landscape
  sec "6d. Landscape, dark, English: News and the catalogue"
  ft_lang en-US; ft_night yes; ft_app_restart; w27_cfg tablet-landscape-en-dark
  t_news land-en-dark; t_catalog land-en-dark
  ft_night no; ft_lang bg-BG
  rot 0; a wm size reset; a wm density reset; sleep 3; dims; ft_app_restart
  log "TABLET: $(since_fatal tab)"
  w27_end
}

# ================================================================ 2. widget line at the boundaries, 1.2.46 against 1.2.45
NEWP=org.chyavorec.app; BASEP=org.chyavorec.app.b
wl() { dump; python3 $WK wlines $OUT/ui.xml; }
wpage() {  # → the home page showing the most of our main widgets; WSEEN — the packages there
  local i best=-1 bi=0 s n
  go_home 3
  for i in 0 1 2 3; do
    s=$(wl); n=$(echo "$s" | grep -o '=\[' | wc -l)
    [ "$n" -gt "$best" ] && { best=$n; bi=$i; }
    [ "$n" -ge 2 ] && break
    [ $i -lt 3 ] && { a input swipe $((W*88/100)) $((H*55/100)) $((W*12/100)) $((H*55/100)) 220; sleep 2; }
  done
  if [ "$n" -lt "$best" ]; then go_home 3; for i in $(seq 1 $bi); do a input swipe $((W*88/100)) $((H*55/100)) $((W*12/100)) $((H*55/100)) 220; sleep 2; done; fi
  WSEEN=$(wl); log "WPAGE: page $bi from the first: $WSEEN"
}
walarm2() { log "ALARM $1: $(a dumpsys alarm 2>/dev/null | tr -d '\r' | grep -B1 -A3 'OPEN_STATUS' | grep -E 'OPEN_STATUS|origWhen|whenElapsed' | tr -s ' ' | head -8 | tr '\n' '|' | cut -c1-700)"; }
wnudge2() { a am broadcast -a org.chyavorec.app.widget.OPEN_STATUS -n $1/org.chyavorec.app.widget.ChitalishteWidgetReceiver 2>&1 | tr -d '\r' | tail -1; }
wpass() {  # $1 — label, $2 — MMDDhhmmYYYY.ss, $3 — nudge | none, $4 — HHMMSS to poll until, [$5 — new | base: nudge only it]
  local last="" now s t k=0
  sec "2-$1. Device clock → $2 (Europe/Sofia), $3; the widget lines polled every ~2 s until $4 (no app UI touched)"
  set_date $2; ft_sysdlg
  sleep 2; s=$(wl); log "WLINE $1 right after the clock change ($(a "date '+%a %H:%M:%S'" | tr -d '\r')): $s"
  if [ $3 = nudge ]; then
    [ "${5:-both}" = base ] || log "nudge $NEWP (the alarm's own broadcast): $(wnudge2 $NEWP)"
    [ "${5:-both}" = new ] || { [ -n "$(a pm path $BASEP 2>/dev/null)" ] && log "nudge $BASEP: $(wnudge2 $BASEP)"; }
    sleep 3; s=$(wl); log "WLINE $1 after the nudge ($(a "date '+%H:%M:%S'" | tr -d '\r')): $s"
  fi
  shot widget/$1-0-start >/dev/null
  walarm2 $1-start
  last="$s"
  while :; do
    t=$(a "date +%H%M%S" | tr -d '\r'); [ "$t" \> "$4" ] && break
    k=$((k + 1)); [ $k -gt 200 ] && break
    s=$(wl)
    if [ "$s" != "$last" ]; then log "WFAST $1 ${t:0:2}:${t:2:2}:${t:4:2}: $s  ← CHANGED"; shot widget/$1-changed-$t >/dev/null; walarm2 $1-$t
    elif [ $((k % 10)) = 1 ]; then log "WFAST $1 ${t:0:2}:${t:2:2}:${t:4:2}: $s"; fi
    last="$s"; sleep 0.4
  done
  log "WLINE $1 end ($(a "date '+%H:%M:%S'" | tr -d '\r')): $(wl)"; shot widget/$1-9-end >/dev/null
}
part_w27w() {
  local i s
  helper_install
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w27c
  warmup
  log "launcher: $(launcher)"
  if [ -f app-base.apk ]; then
    sec "2a. Install 1.2.45 (main c71e82e8) as org.chyavorec.app.b next to 1.2.46"
    timeout 240 adb install -r app-base.apk 2>&1 | tail -1
    use_pkg $BASEP; a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
    log "BASE: $(ver)"
    launch >/dev/null; sleep 7; dismiss; ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; link "$SITE/kontakti" >/dev/null; sleep 5; back 2
    use_pkg $NEWP
  fi
  link "$SITE/kontakti" >/dev/null; sleep 5; back 2
  sec "2b. The main widget of each version pinned from its Settings"
  pin_from_settings 'Добави уиджета|Add the .* widget|Add the widget' main-new; wd_state 10-main-new
  if [ -f app-base.apk ]; then use_pkg $BASEP; pin_from_settings 'Добави уиджета|Add the .* widget|Add the widget' main-base; use_pkg $NEWP; fi
  wd_state 11-both
  wpage; shot widget/12-page >/dev/null
  ft_tz Europe/Sofia
  wpass tue-0800 120107592026.30 nudge 080215
  wpass tue-1630 120116292026.35 none 163215
  sec "2c. Isolated A/B (run 2): with both versions alive, the system batches the 1.2.45 alarm with the 1.2.46 one. Now only ONE version runs: the other is force-stopped (that cancels its alarms; its widget stays as it was)"
  a am force-stop $BASEP; sleep 1; wpage
  log "only $NEWP: alarms of $BASEP after force-stop: $(a dumpsys alarm 2>/dev/null | tr -d '\r' | grep -c "OPEN_STATUS.*$BASEP\|$BASEP.*OPEN_STATUS")"
  wpass new-only-wed-0800 120207592026.30 nudge 080215 new
  wpass new-only-wed-1630 120216292026.35 none 163215
  if [ -f app-base.apk ]; then
    a am force-stop $NEWP; sleep 1
    use_pkg $BASEP; launch >/dev/null; sleep 6; dismiss; go_home 3; use_pkg $NEWP
    wpage
    wpass base-only-thu-0800 120307592026.30 nudge 080315 base
    wpass base-only-thu-1630 120316292026.35 none 163315
    use_pkg $NEWP; launch >/dev/null; sleep 5; go_home 2
  fi
  ft_date_restore
  wd_state 70-restored
  a svc power stayon false
  w27_end
}

# ---------------------------------------------------------------- run 2: the form without any send tap (run 1 showed
# that the send tap crashes: MembershipRules.<clinit> → PatternSyntaxException on "(?U)")
w27_join2() {
  local p
  w27_cfg join2
  sec "3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark"
  mark join2
  ime_init
  more_tile "$L_JOIN" >/dev/null; sleep 2
  ime_use pc
  j_type "$L_JNAME" "Тест Тестов Тестов"
  j_type "$L_JPLACE" "с. Яворец, ул. Тестова 1"
  j_type "$L_JPHONE" "0888000000"
  j_type "$L_JEMAIL" "test@"
  top_of; scroll_find "$L_JNAME"; cap 50-fields-top 0; j_state filled
  a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; cap 51-fields 1; j_state filled-2
  j_tap "$L_JMINOR" && { a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*45/100)) 400; cap 52-minor 1; j_state minor; }
  j_tap "$L_JORG" && { a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*45/100)) 400; cap 53-org 1; j_state org; }
  j_tap "$L_JMINOR" && { scroll_find "$L_JPARENT"; [ -n "$P_FOUND" ] && { a input tap $P_FOUND; sleep 1.2; ime_type "Родител Тестов" 90; sleep 3; }; cap 54-minor-parent 1; j_state minor-parent; }
  ime_use default; hide_ime
  ft_night yes; sleep 3; top_of; cap 60-dark-top 1
  for p in 1 2 3; do a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*36/100)) 600; cap 6$p-dark-$p 1; done
  j_state dark
  ft_night no; sleep 2
  leave
  log "JOIN2 (no send tap): $(since_fatal join2)"
}
part_w27j() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w27c
  warmup
  w27_join2
  w27_end
}

# ---------------------------------------------------------------- fix check (323bc628, results in emulator-results/v146fix)
w27_joinv() {
  w27_cfg joinv
  sec "F2. „Стани член“ validation: airplane mode ON for the whole section, consent NEVER touched; send with all fields empty, then with a one-word name and the e-mail „abc“"
  mark joinv
  ime_init
  offline
  more_tile "$L_JOIN" >/dev/null; sleep 2
  ime_use pc
  j_state empty-before
  if j_send_safe empty; then cap 20-empty-sent 0; j_state empty-after-send; top_of; cap 21-empty-errors-top 1; j_state empty-top
    for p in 1 2 3 4; do a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*36/100)) 600; cap 2$((p + 1))-empty-errors-$p 1; done; j_state empty-bottom; fi
  j_type "$L_JNAME" "Тест"
  j_type "$L_JEMAIL" "abc"
  if j_send_safe invalid; then cap 30-invalid-sent 0; j_state invalid-after-send; top_of; cap 31-invalid-top 1; j_state invalid-top
    for p in 1 2 3 4; do a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*36/100)) 600; cap 3$((p + 1))-invalid-$p 1; done; j_state invalid-bottom; fi
  ime_use default; hide_ime
  log "JOINV: airplane mode at the end of the section: $(a settings get global airplane_mode_on | tr -d '\r'); app in front: $(dump; has "package=\"$PKG\"" && echo yes || echo NO)"
  leave
  online; sleep 12
  log "JOINV: $(since_fatal joinv)"
}
w27_tabwant() {
  local n=0 inv p
  sec "F3. Tablet landscape (2560x1600 px, density 320): „Искам да прочета“ in the right pane"
  for inv in $(seq 1 40); do want_add "$SITE/elektronen-katalog?inv=$inv" && n=$((n + 1)); [ $n -ge 7 ] && break; done
  log "WANT added $n books (inv 1..$inv)"
  mark tabw
  a wm size 1600x2560; a wm density 320; sleep 4; rot 1; sleep 3; ft_app_restart; w27_cfg tablet-landscape
  log "TABLET: $(cfg_desc)"
  if open_want_list; then sleep 3; cap 40-want 0
    log "TABLET want-to-read: title [$(t_where '^(Искам да прочета|Want to read)$' 2)]; cells right of 50% W: $(python3 $WK cols $OUT/ui.xml $W $H $((W*50/100)))"
    log "TABLET want-to-read texts: $(texts 20 | cut -c1-500)"
    dump; p=$(python3 $H_/find.py $OUT/ui.xml --clickables $((H*15/100)) $((H*80/100)) 150 | awk -v m=$((W*58/100)) '$1 > m' | head -1)
    if [ -n "$p" ]; then a input tap $p; sleep 5; cap 41-want-book 0; log "TABLET a cover in the right pane tapped (@ $p): $(t_where '^(Искам да прочета|Want to read|Премахни|Remove)' 2); $(texts 8 | cut -c1-240)"; back 2; cap 42-want-after-back 1; log "TABLET after Back: cells right of 50% W: $(python3 $WK cols $OUT/ui.xml $W $H $((W*50/100)))"; fi
  else cap 40-want-failed 0; fi
  leave
  rot 0; a wm size reset; a wm density reset; sleep 3; dims; ft_app_restart
  log "TABLET: $(since_fatal tabw)"
}
part_w27f() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w27c
  warmup
  w27_search
  w27_joinv
  w27_tabwant
  w27_end
}

part_w27c() {
  case "$W27C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  case $PART in
    w27a*) part_w27a;;
    w27t*) part_w27t;;
    w27w*) part_w27w;;
    w27j*) part_w27j;;
    w27f*) part_w27f;;
  esac
  return 0
}
