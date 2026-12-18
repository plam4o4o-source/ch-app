# TEMPORARY (debug/w30-check; results in emulator-results/v153check): emulator check of the 1.2.53 release candidate
# 531f9d4a (wave33/integ) against release 1.2.52 (main 7b8eaa66). New in the candidate: 15 Lottie animations (wave 33) —
# pull-to-refresh (a shevitsa row), the page-flip book over the catalogue / news skeleton, the „Върната“ stamp, the
# hourglass of a loan due in ≤ 3 days / overdue, the library card issued on the first sign-in, the milestone confetti,
# the holiday animations next to the Home greeting, the reading lamp of „Тема“, the maple leaf (Home hero skeleton,
# the village page), bagpipe + drum beside the horo, the owl librarian of two empty states, the book onto the shelf in
# the want-to-read snackbar, the scanner beam / success frame, the envelope after „Дари спомен“, the developing photo.
# Loaded by run.sh after w32c.sh; uses the functions of the older parts. Builds (one throwaway key, x86_64 added):
#   app.apk = 1.2.53 prodRelease (minified, versionCode 2001300), app-base.apk = 1.2.52 prodRelease (2001200),
#   app-dev.apk = devDebug of 531f9d4a (org.chyavorec.app.dev, demo sign-in DEMO-0001), app-dev-base.apk = devDebug of
#   7b8eaa66 (1.2.52, the same debug key — upgrade with a signed-in reader), app-devstamp.apk = devDebug of 531f9d4a
#   with w33-devstamp.py (the demo reader can return a book: flag files; test build only).
# Parts (names ending in 26 — API 26, in 36x — API 36; phone pixel_6 1080x2400 at 420 dpi):
#   w33f_26 / w33f_36x — A: crash crawl: the wave 33 screens (with rotation), then the crawl of part_w32f
#   w33t_36x           — A: tablet 1600x2560 at 320 dpi, landscape: the wave 33 screens, rotation, every main screen
#   w33bl_36x / w33bd_36x / w33bn_36x / w33bm_36x — B: every animation recorded: Яворец light (+ owner set), Яворец
#       dark, Нощ (light, then dark: a short round), reduced motion (animator scales 0); w33bl_26 / w33bm_26 — API 26
#   w33r_36x / w33r_26 / w33rm_36x — B: the reader (devDebug demo): card issued on the first sign-in only, hourglass on
#       Home and in „Моите книги“, the History milestone confetti (and a tap through it), the year story's last slide;
#       w33rm_36x — reduced motion
#   w33s_36x           — B: devstamp: the „Върната“ stamp (light, dark, reduced), the owl of the empty loans / messages
#   w33c_36x           — C: cold start, 1.2.52 against 1.2.53, 8 rounds (4 each × 5 starts as installed + 5 after
#       speed-profile = 20 + 20 per build); heap dumps: Lottie classes after a cold start to Начало
#   w33u_26 / w33u_36x — D: upgrade 1.2.52 → 1.2.53 (release, guest data: bells, „Искам да прочета“, Шевица)
#   w33d_26 / w33d_36x — D: upgrade 1.2.52 → 1.2.53 devDebug with the demo reader signed in: no card issue (not even
#       after signing out and in again), no unexpected confetti, data kept
# Nothing is sent: no hold, no renewal, no membership application; „Дари спомен“ stops at the system chooser (closed
# with Back, airplane mode on) — the app only hands the letter to an e-mail app, and none is chosen.
W33C_PARTS=" w33o_36x w33f_26 w33f_36x w33t_36x w33bl_36x w33bd_36x w33bn_36x w33bm_36x w33bl_26 w33bm_26 w33r_36x w33r_26 w33rm_36x w33s_36x w33c_36x w33u_26 w33u_36x w33d_26 w33d_36x "
W20_PARTS="$W20_PARTS $W33C_PARTS"
W33=$H_/w33c.py
VILLAGE_URL="$SITE/selo-yavorec"
L_SEND='=Изпрати|=Send'
L_CONSENT='Съгласен/съгласна|I agree'
RX_DONATE_PHOTO1='(Премахни|Махни) снимка 1|Remove photo 1'
APP_UID=""
OWN_DIR=""; OWN_PICK=mid; ROTCHK=0; RM=""; RBK=""
DEV_PKG=org.chyavorec.app.dev

# ---------------------------------------------------------------- common
w33_fresh() {  # the app's data cleared (as a new install), first launch through the intro
  a am force-stop $PKG; a pm clear $PKG >/dev/null 2>&1
  a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1
  a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1; no_camera >/dev/null
  launch >/dev/null; sleep 8; dismiss; ready >/dev/null; dims
  log "FRESH: $PKG data cleared, first launch: $(texts 6 | cut -c1-160)"
}
w33_nocache() {  # every cache and database gone, the settings (DataStore: intro seen, theme, palette) kept → first loads
  a am force-stop $PKG; sleep 1
  a "cd /data/data/$PKG && rm -rf databases cache code_cache no_backup/cache app_webview && for f in files/*; do case \$f in files/datastore) ;; *) rm -rf \$f;; esac; done"
  log "NOCACHE: left $(a "cd /data/data/$PKG && find . -maxdepth 2 | sort | head -24" | tr -d '\r' | tr '\n' ' ' | cut -c1-360)"
}
# Run 1: the emulator's „network speed gsm“ did not slow the Wi-Fi of the API 36 image (every first load was instant),
# so the app's own connections are dropped (iptables, root): they hang, and each screen stays on its first-load skeleton.
netslow() {
  [ -n "$APP_UID" ] || APP_UID=$(a "stat -c %u /data/data/$PKG" | tr -d '\r')
  a "iptables -I OUTPUT -m owner --uid-owner $APP_UID -j DROP; ip6tables -I OUTPUT -m owner --uid-owner $APP_UID -j DROP" >/dev/null 2>&1
  log "NET the app's connections DROPPED (uid $APP_UID): $(a "iptables -S OUTPUT 2>&1" | tr -d '\r' | grep -c "owner $APP_UID") rule(s)"
}
netfast() {
  local i
  for i in 1 2 3; do a "iptables -D OUTPUT -m owner --uid-owner $APP_UID -j DROP; ip6tables -D OUTPUT -m owner --uid-owner $APP_UID -j DROP" >/dev/null 2>&1; done
  log "NET the app's connections allowed again: $(a "iptables -S OUTPUT 2>&1" | tr -d '\r' | grep -c "owner $APP_UID") rule(s) left"
}
tabxy() { local ref='=More|=Още'; [ $1 = more ] && ref='=Home|=Начало'; dump || return 1; xy --tab "$(tablabel $1)" "$ref"; }
open_link_any() { a am start -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link "$1" >/dev/null 2>&1; }
# A recording around one command and its motion. $1 — name, $2 — seconds, $3 — command (eval'd 1.5 s into the
# recording), [$4 — reduced], [$5 — owner name: the OWN_PICK pick → shots/owner/$OWN_DIR/$5.jpg]. Run 1 measured the
# motion from 1.0 s of the video, but the action shows up earlier in the emulator's recordings (the video starts later
# than the command that starts it) — the motion is now measured from 0.3 s: nothing else moves before the action.
an_rec() {
  local n=an-$1 r
  REC_FPS=30 rec_do $n $2 "$3" || { rm -rf $OUT/rec-tmp/$n; return 1; }
  r=$(W33_HALF=$([ -n "$OWN_DIR" ] && echo 0 || echo 1) python3 $W33 motion $OUT/rec-tmp/$n/f 0.3 $OUT/shots/owner/anim $1 $OUT/frames/$n ${4:-} 2>&1 | tail -1)
  log "$r"
  if [ -n "${5:-}" ] && [ -n "$OWN_DIR" ] && [ -z "${4:-}" ] && [ -f $OUT/shots/owner/anim/$1-$OWN_PICK.jpg ]; then
    mkdir -p $OUT/shots/owner/$OWN_DIR; cp $OUT/shots/owner/anim/$1-$OWN_PICK.jpg $OUT/shots/owner/$OWN_DIR/$5.jpg
    log "OWNER $OWN_DIR/$5.jpg ← $1-$OWN_PICK"
  fi
  jsheets $OUT/frames/$n >/dev/null 2>&1
  rm -rf $OUT/rec-tmp/$n
}
rchk() {  # $1 — label: when ROTCHK=1, the current screen turned to the other orientation and back (no crash, app kept)
  [ "$ROTCHK" = 1 ] || return 0
  local r0 r1; r0=$(a settings get system user_rotation | tr -d '\r'); r1=$([ "$r0" = 1 ] && echo 0 || echo 1)
  mark rot-$1
  rot $r1; sleep 2; dump; shot rotation/$1-turned >/dev/null
  log "ROT $1: turned ($r0 → $r1): front $(infront); $(texts 5 | cut -c1-150)"
  rot $r0; sleep 2; dump
  log "ROT $1: back ($r0): front $(infront); $(texts 4 | cut -c1-120); $(since_fatal rot-$1)"
}
w33_cfg() {  # $1 — light | dark | night | nightdark | reduced
  case $1 in dark|nightdark) dark yes;; *) dark no;; esac
  case $1 in
    night*) pal_picker && { pal_set night; log "PALETTE: $(pal_info)"; leave; };;
    *) pal_picker && { dump; has "$PAL_DESC_yavorets" && { pal_set yavorets >/dev/null; }; leave; };;
  esac
  if [ $1 = reduced ]; then anims 0; else anims 1; fi
  ft_app_restart
  w30_cfg phone-$1; DENS=$(dens)
  log "CONFIG $1: $(cfg_desc); animator $(a settings get global animator_duration_scale | tr -d '\r')"
}

# ---------------------------------------------------------------- B: the animations of the release build (guest)
an_first_loads() {  # B1
  local C=$1 RM=${2:-} p i
  sec "B1-$C. First loads (no cache, the app's connections hanging): maple leaf over the Home hero skeleton, page-flip book over the news and catalogue skeleton, photo developing in the gallery skeleton"
  mark b1-$C
  w33_nocache; netslow
  W33_PICKS="5 6 7 8 9" OWN_PICK=at7 an_rec leaf-home-$C 14 "launch >/dev/null" "$RM" 04-leaf-home
  dump; log "B1-$C Начало, cold start without cache: $(texts 10 | cut -c1-240)"
  p=$(tabxy news); [ -n "$p" ] && an_rec book-news-$C 8 "a input tap $p" "$RM" 03-book-news
  dump; log "B1-$C Новини: caption [$(grep -oE 'text="Прелистваме[^"]*"' $OUT/ui.xml | head -1)]; $(texts 8 | cut -c1-200)"
  rchk first-news-$C
  p=$(tabxy catalog); [ -n "$p" ] && an_rec book-catalogue-$C 8 "a input tap $p" "$RM" 02-book-catalogue
  dump; log "B1-$C Каталог: caption [$(grep -oE 'text="Прелистваме[^"]*"' $OUT/ui.xml | head -1)]; $(texts 8 | cut -c1-200)"
  rchk first-catalogue-$C
  ready >/dev/null; tab more >/dev/null; sleep 2.5; top_of; p=""
  for i in 1 2 3 4; do dump; p=$(xy text "$L_GALLERY"); [ -n "$p" ] && break; sw_up 300; sleep 1; done
  [ -n "$p" ] && an_rec photo-develop-gallery-$C 8 "a input tap $p" "$RM" 14-photo-develop-gallery
  dump; log "B1-$C Галерия: $(texts 8 | cut -c1-200)"
  rchk first-gallery-$C
  netfast; sleep 2; ft_app_restart
  # the catalogue needs its data for the rest (book page, scanner)
  ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null && log "B1-$C catalogue loaded after ${WAITED} ms (full speed)"; tab home >/dev/null; sleep 2
  log "B1-$C: $(since_fatal b1-$C)"
}
an_refresh() {  # B2; REFRESH_SCREENS — which screens
  local C=$1 RM=${2:-} s
  sec "B2-$C. Pull-to-refresh: the shevitsa row stitched while pulling, then the gold thread (${REFRESH_SCREENS:-home catalog news events gallery about})"
  mark b2-$C
  for s in ${REFRESH_SCREENS:-home catalog news events gallery about}; do
    t_ok "refresh $s" || break
    case $s in
      home|catalog|news) ready >/dev/null; tab $s >/dev/null; sleep 3; top_of; [ $s = home ] && hs_close >/dev/null;;
      events) leave; link_pkg "$EVENTS_URL" >/dev/null; sleep 5;;
      gallery) open_gallery >/dev/null; sleep 5;;
      about) leave; link "$ABOUT_URL" >/dev/null; sleep 6;;
      kontakti|load) leave; link "$SITE/$s" >/dev/null; sleep 6;;
      messages) leave; open_link_any messages; sleep 5;;
    esac
    sleep 4
    an_rec refresh-$s-$C 8 "a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*72/100)) 1500" "$RM" $( [ $s = home ] && echo 01-refresh-home )
    dump; log "B2-$C $s after the pull: front $(infront); $(texts 5 | cut -c1-160)"
    rchk refresh-$s-$C
    leave
  done
  log "B2-$C: $(since_fatal b2-$C)"
}
an_village() {  # B3
  local C=$1 RM=${2:-}
  sec "B3-$C. The village page („Яворец“, /selo-yavorec): the maple leaf falls above the text"
  mark b3-$C
  leave
  OWN_PICK=end an_rec leaf-village-$C 8 "link $VILLAGE_URL >/dev/null" "$RM" 05-leaf-village
  dump; log "B3-$C: front $(infront); $(texts 8 | cut -c1-240)"
  rchk village-$C
  leave
}
an_ensemble() {  # B4: the heading „Групи и състави“ first on the screen → the next swipe recorded (bagpipe, horo, drum)
  local C=$1 RM=${2:-} i y=""
  sec "B4-$C. „За читалището“ › Състави: bagpipe and drum beside the horo"
  mark b4-$C
  leave; link "$ABOUT_URL" >/dev/null; sleep 6
  for i in $(seq 1 60); do
    a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*50/100)) 600; sleep 1.2
    dump; y=$(python3 $WY nodes $OUT/ui.xml 'Групи и състави' | head -1 | cut -d' ' -f2)
    [ -n "$y" ] && break
  done
  [ -n "$y" ] || { log "B4-$C: „Групи и състави“ not found"; leave; return 1; }
  log "B4-$C: the heading first seen after $i swipes at y=$y (of $H)"
  OWN_PICK=end an_rec ensemble-$C 9 "a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 900" "$RM" 06-ensemble
  dump; log "B4-$C after: $(python3 $WY nodes $OUT/ui.xml 'Групи и състави' | head -1)"
  shot owner/anim/ensemble-$C-screen >/dev/null
  rchk ensemble-$C
  leave
}
an_owl_msgs() {  # B5
  local C=$1 RM=${2:-}
  sec "B5-$C. „Съобщения“ (the owl librarian when there are none)"
  mark b5-$C
  leave
  OWN_PICK=end an_rec owl-messages-$C 7 "open_link_any messages" "$RM" 07-owl-messages
  dump; log "B5-$C Съобщения: empty state $(has 'Няма съобщения' && echo SHOWN || echo 'not shown (the list has messages)'); $(texts 8 | cut -c1-240)"
  rchk messages-$C
  leave
}
want_xy() { local i p=""; for i in 1 2 3 4; do dump; p=$(xy text "$L_WANT" --maxy $((H*88/100))); [ -n "$p" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1.2; done; echo "$p"; }
an_want() {  # B6
  local C=$1 RM=${2:-} p bk
  sec "B6-$C. „Искам да прочета“: the first book ever (milestone confetti from the tap, the book onto the shelf in the snackbar) and Back tapped during the confetti; then removed and added again (no confetti)"
  mark b6-$C
  leave; link "$BOOK_URL" >/dev/null; sleep 5
  p=$(want_xy); [ -n "$p" ] || { log "B6-$C: no „Искам да прочета“: $(texts 12 | cut -c1-240)"; leave; return 1; }
  log "B6-$C before: [$(xy --state text "$L_WANT")]"
  bk=$(xy content-desc '=Назад|=Back' --maxy $((H/5)))
  if [ -z "$RM" ] && [ -n "$bk" ]; then
    W33_PICKS="0.5 1.0 1.5 2.0 2.5" OWN_PICK=at1.5 an_rec want-first-$C 8 "a input tap $p; sleep 0.9; a input tap $bk" "" 08-want-first-confetti
    sleep 1; dump
    log "B6-$C TOUCH-THROUGH: Back tapped ~0.9 s after „Искам да прочета“ (during the confetti) → the book page $(has 'text="(Начало|Home)"' && has 'text="(Още|More)"' && ! has "$RX_BACK" && echo 'CLOSED — the tap went through the confetti' || echo "still open? $(texts 6 | cut -c1-160)")"
    leave; link "$BOOK_URL" >/dev/null; sleep 5; p=$(want_xy)
  else
    an_rec want-first-$C 8 "a input tap $p" "$RM"
    dump; log "B6-$C first book: snackbar [$(grep -oE 'text="(Добавена|Първата ти книга)[^"]*"' $OUT/ui.xml | head -1)]"
    sleep 4
  fi
  log "B6-$C the book again: [$(xy --state text "$L_WANT")] (expected checked=true)"
  if xy --state text "$L_WANT" | grep -q 'checked=true'; then a input tap $p; sleep 5; p=$(want_xy); log "B6-$C removed: [$(xy --state text "$L_WANT")]"; fi
  W33_PICKS="0.5 1.0" an_rec want-again-$C 7 "a input tap $p" "$RM" 09-want-shelf
  dump; log "B6-$C added again: [$(xy --state text "$L_WANT")]; snackbar [$(grep -oE 'text="(Добавена|Първата ти книга)[^"]*"' $OUT/ui.xml | head -1)]"
  rchk want-$C
  back 2; leave
  log "B6-$C: $(since_fatal b6-$C)"
}
an_lamp() {  # B7
  local C=$1 RM=${2:-} p o1 o2 n1 n2
  sec "B7-$C. Settings › „Тема“: the reading lamp lights up / goes out on a theme change"
  mark b7-$C
  case $C in dark|nightdark) o1='=Светла|=Light'; n1=lamp-off; o2='=Тъмна|=Dark'; n2=lamp-on;; *) o1='=Тъмна|=Dark'; n1=lamp-on; o2='=Светла|=Light'; n2=lamp-off;; esac
  open_settings || return 1
  settings_item '=Тема|=Theme' >/dev/null || { leave; return 1; }
  sleep 1.5; dump; p=$(xy text "$o1" --last)
  [ -n "$p" ] && an_rec $n1-$C 6 "a input tap $p" "$RM" $( [ $n1 = lamp-on ] && echo 10-lamp-on || echo 10b-lamp-off )
  dump; log "B7-$C after $o1: $(texts 6 | cut -c1-160)"
  rchk lamp-$C
  settings_item '=Тема|=Theme' >/dev/null && { sleep 1.5; dump; p=$(xy text "$o2" --last); [ -n "$p" ] && an_rec $n2-$C 6 "a input tap $p" "$RM" $( [ $n2 = lamp-on ] && echo 10-lamp-on || echo 10b-lamp-off ); }
  settings_item '=Тема|=Theme' >/dev/null && { sleep 1.5; tap text '=Както системата|=System default' --last >/dev/null; sleep 2; }
  dump; log "B7-$C theme back to the system: $(texts 6 | cut -c1-160)"
  leave
  [ "$SDK" -lt 29 ] && [ $C = dark ] && dark yes
  log "B7-$C: $(since_fatal b7-$C)"
}
an_scan() {  # B8
  local C=$1 RM=${2:-} p i
  sec "B8-$C. Scanner: the beam while the Google scanner opens, the success frame for a found book (manual 399560), rotation"
  mark b8-$C
  leave
  an_rec scan-open-$C 9 "scanner" "$RM" 11-scan-beam
  dump; log "B8-$C after opening: fg $(fg); $(texts 8 | cut -c1-200)"
  shot owner/anim/scan-open-$C-screen >/dev/null
  for i in 1 2; do has "package=\"$PKG\"" && break; back 2; dump; done
  log "B8-$C the scan screen: front $(infront); $(texts 8 | cut -c1-200)"
  rchk scan-intro-$C
  if tap text "$L_MANUAL" >/dev/null; then
    sleep 2; dump; p=$(xy class EditText); [ -n "$p" ] && { a input tap $p; sleep 1; }
    a input text $INV; sleep 1.5; dump; p=$(xy text '=Търси|=Search' --last)
    if [ -n "$p" ]; then W33_PICKS="0.4 0.8" OWN_PICK=end an_rec scan-success-$C 7 "a input tap $p" "$RM" 12-scan-success
    else W33_PICKS="0.4 0.8" an_rec scan-success-$C 7 "a input keyevent 66" "$RM" 12-scan-success; fi
    dump; log "B8-$C after the manual code: $(texts 12 | cut -c1-300); hit sheet $(has 'Отвори книгата|Open book' && echo SHOWN || echo absent)"
    rchk scan-hit-$C
  else log "B8-$C: no „$L_MANUAL“: $(texts 10 | cut -c1-200)"; fi
  back 2; back 2; leave
  log "B8-$C: $(since_fatal b8-$C)"
}
an_donate() {  # B9
  local C=$1 RM=${2:-} p i send
  sec "B9-$C. „Дари спомен“: the photo developing in the intro; a shared test photo, consent, „Изпрати“ → the system chooser closed with Back (airplane mode, nothing sent) → the envelope"
  mark b9-$C
  [ -n "$SHARE_URI" ] || share_prep || { log "B9-$C: no test photo"; return 1; }
  leave
  # run 2: `am start SEND` with --grant-read-uri-permission → „1 снимка не се прочете“; the helper shares it as a
  # gallery does (ClipData + FLAG_GRANT_READ_URI_PERMISSION)
  OWN_PICK=end an_rec photo-develop-donate-$C 9 "a am start -n org.pc.helper/.Send --es uri $SHARE_URI --es pkg $PKG >/dev/null 2>&1" "$RM" 15-photo-develop-donate
  for i in 1 2 3 4 5 6; do dump; has "$RX_DONATE_PHOTO1" && break; sleep 1.5; done
  log "B9-$C donate: front $(infront); photo $(has "$RX_DONATE_PHOTO1" && echo SHOWN || echo none); $(texts 8 | cut -c1-200)"
  rchk donate-$C
  has "$RX_DONATE_PHOTO1" || { leave; return 1; }
  offline
  scroll_find "$L_CONSENT" 10 && { a input tap $P_FOUND; sleep 1.2; }
  scroll_find "$L_SEND" 6; send=$P_FOUND
  dump; log "B9-$C consent [$(python3 $WF checkstate $OUT/ui.xml 'Съгласен' | cut -c1-80)]; „Изпрати“ @ ${send:-NOT FOUND} enabled $(grep -oE 'text="Изпрати"[^>]*' $OUT/ui.xml | head -1 | grep -oE 'enabled="[a-z]+"' | head -1)"
  if [ -n "$send" ]; then
    : > $OUT/donate-fg-$C.txt
    an_rec envelope-donate-$C 12 "a input tap $send; sleep 3; fg > $OUT/donate-fg-$C.txt; case \"\$(cat $OUT/donate-fg-$C.txt)\" in *$PKG/*) ;; *) a input keyevent KEYCODE_BACK;; esac; sleep 1.5; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500" "$RM" 13-envelope-donate
    dump; log "B9-$C after „Изпрати“: the window in front 3 s after the tap [$(cat $OUT/donate-fg-$C.txt)] (closed with Back); now front $(infront); „Писмото е готово“ $(has 'Писмото е готово' && echo SHOWN || echo absent); $(texts 8 | cut -c1-200)"
    shot owner/anim/envelope-donate-$C-screen >/dev/null
  fi
  online; sleep 3; leave
  log "B9-$C: $(since_fatal b9-$C)"
}
an_festive() {  # B10: $1 — config, $2 — RM, then dates MMDDhhmmYYYY.ss:label
  local C=$1 RM=${2:-} d
  shift 2
  sec "B10-$C. The holiday animation next to the Home greeting: the device date moved (Europe/Sofia): $*"
  mark b10-$C
  w29_tz
  for d in "$@"; do
    t_ok "festive $d" || break
    set_date ${d%%:*}; w29_sysdlg
    a am force-stop $PKG; sleep 1
    # run 2: after the date jump the cold start reached Начало only after ~9 s on API 36 — 20 s recorded
    W33_PICKS="4 5 6 7 8 9 10 11 12 13" OWN_PICK=at9 an_rec festive-${d#*:}-$C 20 "launch >/dev/null" "$RM" 16-festive-${d#*:}
    sleep 1; dump; shot owner/anim/festive-${d#*:}-$C-screen >/dev/null
    log "B10-$C ${d#*:} ($(a "date '+%Y-%m-%d %H:%M %Z'" | tr -d '\r')): $(texts 8 | cut -c1-260)"
  done
  ft_date_restore; ft_app_restart
  log "B10-$C: $(since_fatal b10-$C)"
}
FESTIVE_ALL="122510002026.00:christmas 010110002027.00:new-year 030110002027.00:martenitsa 050210002027.00:easter 052410002027.00:may24"
b_set() {  # $1 — config, $2 — RM: every animation of the release build once
  local C=$1 RM=${2:-}
  t_ok want && an_want $C "$RM"
  t_ok loads && an_first_loads $C "$RM"
  t_ok refresh && an_refresh $C "$RM"
  t_ok village && an_village $C "$RM"
  t_ok ensemble && an_ensemble $C "$RM"
  t_ok owl && an_owl_msgs $C "$RM"
  t_ok lamp && an_lamp $C "$RM"
  t_ok scan && an_scan $C "$RM"
  t_ok donate && an_donate $C "$RM"
}
part_w33b() {
  local C
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  case $PART in w33bl*) C=light;; w33bd*) C=dark;; w33bn*) C=night;; *) C=reduced;; esac
  RM=""; [ $C = reduced ] && RM=reduced
  OWN_DIR=""; [ "$SDK" -ge 34 ] && case $C in light) OWN_DIR=phone-light;; night) OWN_DIR=phone-night;; esac
  w33_cfg $C
  sec "B0-$C. Every wave 33 animation of the release build, $(cfg_desc)"
  b_set $C "$RM"
  case $C in
    light) t_ok festive && an_festive $C "$RM" $FESTIVE_ALL;;
    *) t_ok festive && an_festive $C "$RM" 122510002026.00:christmas 030110002027.00:martenitsa;;
  esac
  if [ $C = night ] && t_ok nightdark; then
    sec "B0-nightdark. Нощ in the dark theme: pull-to-refresh, the shelf snackbar, the lamp, the holiday"
    [ -n "$OWN_DIR" ] && OWN_DIR=phone-night-dark
    w33_cfg nightdark
    REFRESH_SCREENS="home news" an_refresh nightdark ""
    an_lamp nightdark ""
    an_festive nightdark "" 122510002026.00:christmas
    dark no
  fi
  anims 1
  sec "B99. Summary lines"
  grep -E '^MOTION |TOUCH-THROUGH|^B[0-9]+-[a-z]+ .*(snackbar|empty state|Писмото|caption|hit sheet)' $SUM | cut -c1-400 > $OUT/b-summary.txt; cat $OUT/b-summary.txt >> $SUM
  w30_end
}

# ---------------------------------------------------------------- A: crash crawl (phone) and tablet
part_w33f() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  w30_cfg fn; DENS=$(dens)
  sec "N0. The wave 33 screens on a phone ($CAND, $(cfg_desc)); each screen turned to landscape and back"
  ROTCHK=1; OWN_DIR=""
  b_set crawl ""
  REFRESH_SCREENS="kontakti load messages" an_refresh crawl ""
  sec "N1. Scanner opened and closed three times"
  mark n1
  for i in 1 2 3; do scanner; sleep 4; dump; log "SCANNER #$i open: fg $(fg); $(texts 5 | cut -c1-140)"; back 2; back 2; dump; log "SCANNER #$i closed: front $(infront)"; leave; done
  log "N1: $(since_fatal n1)"
  t_ok festive && an_festive crawl "" 122510002026.00:christmas 030110002027.00:martenitsa
  ROTCHK=0
  sec "F0. Tabs: Начало, Каталог, Моето, Новини, Още ($CAND)"
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap tab-$t 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 400; cap tab-$t-2 1.5; top_of; done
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
  w30_end
}
part_w33t() {
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  sec "T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape — $CAND"
  a wm size 1600x2560; a wm density 320; sleep 4; rot 1; ft_app_restart; w30_cfg tablet-land
  DENS=$(dens); log "TABLET: $(cfg_desc)"
  ROTCHK=1; OWN_DIR=""
  b_set tablet ""
  t_ok festive && an_festive tablet "" 122510002026.00:christmas
  ROTCHK=0
  t_ok rot && { w30_cfg tablet-rot; t_rotations; }
  t_ok port && { rot 0; sleep 3; ft_app_restart; w30_cfg tablet-port; home_walk tab-port; REFRESH_SCREENS="home catalog" an_refresh tablet-port ""; }
  rot 0; a wm size reset; a wm density reset; sleep 3; dims
  w30_end
}

# ---------------------------------------------------------------- B: the reader (devDebug demo)
w33_signin() {  # $1 — label, $2 — rec | no, [$3 — owner name]: DEMO-0001 / demo with the button (as dev_signin)
  local p1 p2 i v b bx by
  ready >/dev/null; tab my >/dev/null; sleep 3
  tap text "$L_SIGNIN" >/dev/null || { log "LOGIN $1: no 'Вход' on Моето: $(texts 12 | cut -c1-240)"; return 1; }
  sleep 3
  for i in 1 2; do
    dump; p1=$(xy --all class EditText | sed -n 1p); p2=$(xy --all class EditText | sed -n 2p)
    [ -n "$p1" ] && [ -n "$p2" ] || { log "LOGIN $1: fields not found: $(texts 12 | cut -c1-200)"; return 1; }
    a input tap $p1; sleep 1; a input keyevent KEYCODE_MOVE_END; for v in 1 2 3 4 5 6 7 8 9 10 11 12 13 14; do a input keyevent KEYCODE_DEL; done
    a input text DEMO-000; sleep 0.5; a input text 1; sleep 1; hide_ime; sleep 1
    dump; p2=$(xy --all class EditText | sed -n 2p); a input tap $p2; sleep 1; a input text demo; sleep 1; hide_ime; sleep 1
    dump; v=$(grep -oE 'text="DEMO-0001"' $OUT/ui.xml | head -1)
    [ -n "$v" ] && break
  done
  for i in 1 2 3 4 5; do
    dump
    python3 $WF checkstate $OUT/ui.xml 'Запомни ме' | grep -q 'checked=false' && { tap text 'Запомни ме' >/dev/null; sleep 1; dump; }
    b=$(python3 $W25 loginbtn $OUT/ui.xml $W $H)
    [ -n "$b" ] && python3 $WF checkstate $OUT/ui.xml 'Запомни ме' | grep -q 'checked=true' && break
    a input swipe $((W/2)) $((H*62/100)) $((W/2)) $((H*38/100)) 500; sleep 1.2
  done
  [ -n "$b" ] || { log "LOGIN $1: the sign-in button NOT found"; debug_ui login-$1; return 1; }
  bx=$(echo $b | cut -d' ' -f1); by=$(echo $b | cut -d' ' -f2)
  if [ "$2" = rec ]; then
    W33_PICKS="0.4 0.8 1.2 1.6 2.2" OWN_PICK=at0.8 an_rec login-$1 11 "a input tap $bx $by" "$RM" ${3:-}
  else a input tap $bx $by; sleep 6; fi
  ready >/dev/null; tab my >/dev/null; sleep 3; dump
  log "LOGIN $1: $(has 'Демо Читател' && echo 'SIGNED IN' || echo 'NOT signed in'): $(texts 8 | cut -c1-200)"
  has 'Демо Читател'
}
card_flag() {  # „card_issue_shown“ in the settings DataStore (root)
  a "cat /data/data/$PKG/files/datastore/settings.preferences_pb 2>/dev/null" | grep -c card_issue_shown | tr -d '\r'
}
year_finale() {  # $1 — label, [$2 — owner name]: the year story to the slide before the last (ARCHETYPE, „Твоят
  # читателски тип“, always the last but one), then the tap to the last slide (OUTRO) recorded. The pager composes the
  # neighbouring slides off the screen, so a slide counts only when its node is centred on the screen.
  local i k st=""
  ready >/dev/null; tab my >/dev/null; sleep 2; top_of
  year_card_find || { log "YEAR $1: no year card on Моето"; return 1; }
  tap text "$L_YEAR" >/dev/null
  for i in $(seq 1 20); do sleep 1; dump && has 'Затвори|Твоят читателски тип|Благодарим ти, че четеш' && break; done
  mkdir -p $OUT/debug; cp $OUT/ui.xml $OUT/debug/year-$1-open.xml 2>/dev/null
  for k in $(seq 1 14); do
    dump
    if [ "$(python3 $W33 onscreen $OUT/ui.xml $W $H 'Твоят читателски тип' | cut -d' ' -f1)" = yes ]; then st=archetype; break; fi
    if [ "$(python3 $W33 onscreen $OUT/ui.xml $W $H 'Благодарим ти, че четеш' | cut -d' ' -f1)" = yes ]; then st=outro; break; fi
    a input tap $((W*88/100)) $((H/2)); sleep 1.5
  done
  cp $OUT/ui.xml $OUT/debug/year-$1-before.xml 2>/dev/null
  log "YEAR $1: after $k steps the slide on the screen: ${st:-unknown} ($(grep -oE 'content-desc="[^"]{0,70}' $OUT/ui.xml | head -3 | tr '\n' '|'))"
  if [ "$st" = archetype ]; then
    W33_PICKS="0.5 0.9 1.3" OWN_PICK=at0.9 an_rec year-finale-$1 8 "a input tap $((W*88/100)) $((H/2))" "$RM" ${2:-}
    dump; log "YEAR $1 after the tap: OUTRO on the screen $(python3 $W33 onscreen $OUT/ui.xml $W $H 'Благодарим ти, че четеш')"
  else log "YEAR $1: the last but one slide not reached — no recording"; fi
  back 2; sleep 1; dump; has 'Затвори' && back 2
}
r_set() {  # $1 — config label, [$2 — touch: Back tapped during the History confetti]
  local C=$1 bk
  sec "R1-$C. The first sign-in of this install: the library card is issued (Lottie) — expected $([ -n "$RM" ] && echo 'NOT under reduced motion (sign-in at once)' || echo 'YES')"
  mark r1-$C
  log "R1-$C card_issue_shown before: $(card_flag)"
  w33_signin first-$C rec 20-card-issue || return 1
  log "R1-$C card_issue_shown after: $(card_flag) (expected 1)"
  sec "R2-$C. Начало: the due card with the hourglass (demo: one loan in 2 days, one overdue)"
  mark r2-$C
  a am force-stop $PKG; sleep 1
  W33_PICKS="1.5 2.5 3.5" an_rec due-home-$C 10 "launch >/dev/null" "$RM" 21-hourglass-home
  dump; log "R2-$C Начало: $(texts 12 | cut -c1-300)"
  sec "R3-$C. „Моите книги“: the hourglass beside the days of the loan due in 2 days and of the overdue one"
  mark r3-$C
  W33_PICKS="0.6 1.2" an_rec loans-$C 8 "open_link_dev my/loans 0" "$RM" 22-hourglass-loans
  dump; log "R3-$C loans: $(grep -oE 'text="[^"]*(дни|ден|просроч|Срок|срок)[^"]*"' $OUT/ui.xml | head -6 | tr '\n' ' ' | cut -c1-300)"
  RBK=$(xy content-desc '=Назад|=Back' --maxy $((H/5))); [ -n "$RBK" ] || RBK="$((W*7/100)) $((H*8/100))"
  an_rec refresh-loans-$C 8 "a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*72/100)) 1500" "$RM"
  back 2
  sec "R4-$C. „Прочетени книги“: the milestone confetti once (demo: ~29 books → 25), the snackbar; opened again — none$([ "${2:-}" = touch ] && echo '; Back tapped during the confetti')"
  mark r4-$C
  if [ "${2:-}" = touch ]; then
    W33_PICKS="0.5 1.0 1.5" an_rec history-$C 9 "open_link_dev my/history 0; sleep 1.6; a input tap $RBK" "$RM"
    sleep 1; dump; log "R4-$C TOUCH-THROUGH (the back arrow tapped @ $RBK 1.6 s after opening, during the confetti): History $(has "$RX_BACK" && has 'text="Прочетени книги"' && echo 'STILL OPEN — the tap did not go through?' || echo 'closed — the tap went through')"
  else
    W33_PICKS="0.8 1.2 1.6 2.0" OWN_PICK=at1.6 an_rec history-$C 9 "open_link_dev my/history 0" "$RM" 23-history-confetti
    dump; log "R4-$C snackbar [$(grep -oE 'text="Прочете [0-9]+ книги[^"]*"' $OUT/ui.xml | head -1)]; $(texts 6 | cut -c1-200)"
    back 2
  fi
  an_rec history-again-$C 8 "open_link_dev my/history 0" "$RM"
  dump; log "R4-$C again: snackbar [$(grep -oE 'text="Прочете [0-9]+ книги[^"]*"' $OUT/ui.xml | head -1)] (expected none)"
  back 2
  sec "R5-$C. „Моята читателска година“: the confetti on the last slide (once a year)"
  mark r5-$C
  year_finale $C 24-year-confetti
  sec "R6-$C. Sign out (diary kept) and sign in again: the card must NOT be issued again"
  mark r6-$C
  dv_signout keep so-$C
  log "R6-$C card_issue_shown: $(card_flag)"
  w33_signin again-$C rec
  sec "R7-$C. Съобщения (demo: two personal messages)"
  an_rec messages-reader-$C 7 "open_link_dev messages 0" "$RM"
  dump; log "R7-$C: $(texts 8 | cut -c1-200)"
  back 2; leave
  log "R-$C: $(since_fatal r1-$C)"
}
part_w33r() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  [ -f app-dev-ns.apk ] && { cp app-dev-ns.apk app-dev.apk; cp apk-dev-ns-ref.txt apk-dev-ref.txt; log "app-dev.apk := app-dev-ns.apk (devDebug without FLAG_SECURE — run 1: the emulator recorder drew the secure screens black)"; }
  [ -f app-dev.apk ] || { log "no app-dev.apk"; w30_end; return; }
  REC_HOW=emu
  dev_install; ft_app_restart; warmup
  local C=light; [ $PART = w33rm_36x ] && C=reduced
  RM=""; [ $C = reduced ] && RM=reduced
  OWN_DIR=""; [ "$SDK" -ge 34 ] && [ $C = light ] && OWN_DIR=phone-light
  w33_cfg $C
  r_set $C
  if [ $PART = w33r_36x ] && t_ok dark; then
    sec "R0-dark. The reader again from a cleared app, dark theme (Back tapped during the History confetti)"
    OWN_DIR=""
    w33_fresh; w33_cfg dark
    r_set dark touch
    dark no
  fi
  anims 1
  grep -E '^MOTION |TOUCH-THROUGH|^LOGIN |card_issue|snackbar' $SUM | cut -c1-400 > $OUT/r-summary.txt
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}
dflag() {  # $1 — on | off, $2 — flag name: a flag file of the devstamp build in the app's files/
  if [ $1 = on ]; then a "run-as $PKG touch files/$2" 2>/dev/null || a "touch /data/data/$PKG/files/$2"
  else a "run-as $PKG rm -f files/$2" 2>/dev/null; a "rm -f /data/data/$PKG/files/$2"; fi
  log "FLAG $2 $1: files/ $(a "ls /data/data/$PKG/files" | tr -d '\r' | tr '\n' ' ' | cut -c1-200)"
}
part_w33s() {
  local C
  helper_install
  anims 1; mark w30c; ime_init
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk (the devstamp build failed?)"; w30_end; return; }
  REC_HOW=emu
  use_pkg $DEV_PKG
  timeout 180 adb install -r app-devstamp.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  log "installed devstamp: $(cat apk-devstamp-ref.txt 2>/dev/null); $(a dumpsys package $PKG | grep -m2 -E 'versionName|versionCode' | tr -s ' ' | tr -d '\r' | tr '\n' ' ')"
  ft_app_restart; warmup
  for C in light dark reduced; do
    t_ok "stamp $C" || break
    RM=""; [ $C = reduced ] && RM=reduced
    OWN_DIR=""; [ "$SDK" -ge 34 ] && [ $C = light ] && OWN_DIR=phone-light
    [ $C = light ] || w33_fresh
    w33_cfg $C
    sec "S1-$C. „Моите книги“ of the demo reader; „Под игото“ returned (flag) → pull to refresh → the „Върната“ stamp"
    mark s1-$C
    w33_signin s-$C no || continue
    open_link_dev my/loans 5
    an_rec stamp-known-$C 8 "a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*72/100)) 1500" "$RM"
    dump; log "S1-$C loans before the return: $(grep -oE 'text="(Под игото|Демо заглавие[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"
    dflag on demo-return
    W33_PICKS="1.0 1.6 2.2 3.0" OWN_PICK=at1.6 an_rec stamp-$C 14 "a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*72/100)) 1500" "$RM" 25-return-stamp
    dump; log "S1-$C after: stamp card $(has 'Върната|Прочетени книги' && echo SHOWN || echo 'not in the dump'); $(texts 12 | cut -c1-300)"
    sleep 6; dump; log "S1-$C 6 s later: $(grep -oE 'text="(Под игото|Демо заглавие[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"
    back 2
    if [ $C = light ]; then
      sec "S2-$C. No loans (flag) → the owl of „Нямаш заети книги“; no personal messages (flag) → „Няма съобщения“"
      dflag on demo-noloans
      open_link_dev my/loans 4
      an_rec owl-loans-$C 9 "a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*72/100)) 1500" "$RM" 26-owl-loans
      dump; log "S2-$C loans: empty state $(has 'Нямаш заети книги' && echo SHOWN || echo absent); $(texts 8 | cut -c1-200)"
      back 2
      dflag on demo-nomsgs
      open_link_dev messages 4
      an_rec owl-messages-reader-$C 9 "a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*72/100)) 1500" "$RM" 27-owl-messages-reader
      dump; log "S2-$C messages: empty state $(has 'Няма съобщения' && echo SHOWN || echo 'absent (site messages?)'); $(texts 8 | cut -c1-200)"
      back 2
      dflag off demo-noloans; dflag off demo-nomsgs
    fi
    dflag off demo-return
    leave
    log "S-$C: $(since_fatal s1-$C)"
  done
  dark no; anims 1
  grep -E '^MOTION |^S[12]-' $SUM | cut -c1-400 > $OUT/s-summary.txt
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

# ---------------------------------------------------------------- C: cold start 1.2.52 against 1.2.53, heap dumps
heap_dump() {  # $1 — label, $2 — mapping: the app's heap → the Lottie classes loaded
  local f=/data/local/tmp/w33-$1.hprof i s0=-1 s1
  a rm -f $f
  a am dumpheap $PKG $f >/dev/null 2>&1
  for i in $(seq 1 30); do sleep 2; s1=$(a "stat -c %s $f 2>/dev/null" | tr -d '\r'); [ -n "$s1" ] && [ "$s1" = "$s0" ] && [ "$s1" -gt 0 ] && break; s0=$s1; done
  timeout 180 adb pull $f $OUT/heap-$1.hprof >/dev/null 2>&1
  if [ -s $OUT/heap-$1.hprof ]; then log "HEAP $1 ($(stat -c %s $OUT/heap-$1.hprof) B): $(python3 $W33 hprof $OUT/heap-$1.hprof $2 2>&1 | tail -1)"
  else log "HEAP $1: no heap dump"; fi
  rm -f $OUT/heap-$1.hprof; a rm -f $f
}
w33_heap() {  # $1 — new | base
  local apk=app.apk ref=apk-ref.txt map=app-mapping.txt
  [ $1 = base ] && { apk=app-base.apk; ref=apk-base-ref.txt; map=app-base-mapping.txt; }
  sec "C8-$1. Lottie on the startup path: heap dump 8 s after a cold start to Начало (caches warm, nothing touched)$([ $1 = new ] && echo '; then Settings open (the lamp: a Lottie — the control)')"
  inst $apk heap-$1 $ref || return 1
  anims 1
  launch >/dev/null; sleep 8; dismiss; ready >/dev/null
  tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; tab news >/dev/null; sleep 4; tab home >/dev/null; sleep 4
  a am force-stop $PKG; sleep 3; launch >/dev/null; sleep 8
  shot cs/heap-$1-home >/dev/null
  heap_dump $1-home $map
  if [ $1 = new ]; then open_settings && { sleep 4; heap_dump $1-settings $map; leave; }; fi
}
part_w33c() {
  local L
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c
  [ -f app-base.apk ] || log "app-base.apk MISSING — no 1.2.52 to compare"
  w30_cfg cs; CAND_SAVE=$CAND
  for L in base-1 new-1 new-2 base-2 base-3 new-3 new-4 base-4; do t_ok "cs $L" && { cs_round $L; CAND=$CAND_SAVE; }; done
  sec "C9. Cold start summary (TotalTime of am start -W, ms; 20 per build and mode when every round ran)"
  cat $OUT/start-base-*-installed.txt > $OUT/start-base-installed-all.txt; cat $OUT/start-new-*-installed.txt > $OUT/start-new-installed-all.txt
  cat $OUT/start-base-*-sp.txt > $OUT/start-base-sp-all.txt; cat $OUT/start-new-*-sp.txt > $OUT/start-new-sp-all.txt
  for f in base-installed-all new-installed-all base-sp-all new-sp-all; do python3 $H_/parse.py starts $OUT/start-$f.txt "$f" | tee -a $SUM; done
  grep -h '^START ' $SUM | cut -c1-200 > $OUT/cs-summary.txt
  t_ok heap && { w33_heap base; w33_heap new; }
  grep -h '^HEAP ' $SUM | cut -c1-600 >> $OUT/cs-summary.txt
  w30_end
}

# ---------------------------------------------------------------- D: upgrade 1.2.52 → 1.2.53 (release, guest data)
part_w33u() {
  local r s p
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w30c
  sec "U0. Install 1.2.52 ($(cut -c1-90 apk-base-ref.txt)) — fresh"
  inst app-base.apk base apk-base-ref.txt || { log "BASE install failed — part stops"; w30_end; return; }
  CAND=1.2.52
  w30_cfg base; DENS=$(dens)
  launch >/dev/null; sleep 8; dismiss; ready; dims
  warmup
  sec "U1. On 1.2.52: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица"
  bell_set "$T_IGN" b-bell-ignazhden; leave
  bell_set "$T_SIL" b-bell-silivistri; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added" || log "WANT: 399560 not added"
  want_add "$BOOK_GRP" && log "WANT: $INV_GRP added" || log "WANT: $INV_GRP not added"
  if open_want_list; then cap b-want-list 1; log "WANT list on 1.2.52: $(texts 14 | cut -c1-300)"; fi
  leave
  if pal_picker; then pal_set shevitsa; cap b-palette 0; log "PALETTE on 1.2.52: $(pal_info)"; leave; fi
  home_top; cap b-home 0
  a am force-stop $PKG; sleep 2
  w29_pull before
  sec "U2. adb install -r of 1.2.53 over 1.2.52, the first launch recorded (no card, no confetti expected)"
  mark upd-pre
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1)
  log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt)
  sleep 3
  mark upd-first
  w30_cfg upgraded
  an_rec upgrade-first 12 "launch >/dev/null" ""
  sleep 2; wn36 01-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  sleep 2; dismiss; ready >/dev/null; cap u-01-first-screen 0
  home_info upgraded
  sleep 10
  log "UPGRADE first launch: $(since_fatal upd-first); process $(a pidof $PKG | tr -d '\r')"
  w29_pull after-open
  sec "U3. After the update: the bells, „Искам да прочета“, the palette, every tab"
  ev_open "$T_IGN" && { s=$(bell_state); cap u-leaf-ignazhden 0; log "UPGRADE bell Игнажден: $s (expected SET)"; }; leave
  ev_open "$T_SIL" && { s=$(bell_state); cap u-leaf-silivistri 0; log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then cap u-want-list 1; log "WANT list on 1.2.53: $(texts 14 | cut -c1-300)"; fi
  leave
  if pal_picker; then cap u-palette 0; log "UPGRADE palette: $(pal_info) (expected Шевица)"; leave; fi
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap u-tab-$t 0; done
  sec "U4. A third book into „Искам да прочета“ after the update: the normal snackbar, NO first-book confetti"
  leave; link "$BOOK_OFF" >/dev/null; sleep 5; p=$(want_xy)
  if [ -n "$p" ]; then
    xy --state text "$L_WANT" | grep -q 'checked=true' && log "U4: already on the list"
    an_rec upgrade-want-third 8 "a input tap $p" ""
    dump; log "U4 snackbar [$(grep -oE 'text="(Добавена|Първата ти книга)[^"]*"' $OUT/ui.xml | head -1)] (expected „Добавена…“, not „Първата ти книга…“)"
  else log "U4: no „Искам да прочета“ on the book"; fi
  leave
  a am force-stop $PKG; sleep 1; w29_pull after-ui
  log "UPGRADE: $(since_fatal upd-pre)"
  a svc power stayon false
  w30_end
}

# ---------------------------------------------------------------- D: upgrade 1.2.52 → 1.2.53 devDebug, the reader signed in
part_w33d() {
  local r s p
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  [ -f app-dev-ns.apk ] && { cp app-dev-ns.apk app-dev.apk; cp apk-dev-ns-ref.txt apk-dev-ref.txt; log "app-dev.apk := app-dev-ns.apk (devDebug without FLAG_SECURE); 1.2.52: $(cat apk-dev-base-ref.txt 2>/dev/null)"; }
  [ -f app-dev-base.apk ] && [ -f app-dev.apk ] || { log "app-dev-base.apk / app-dev.apk missing"; w30_end; return; }
  REC_HOW=emu
  use_pkg $DEV_PKG
  a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r app-dev-base.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  log "installed 1.2.52 devDebug: $(cat apk-dev-base-ref.txt 2>/dev/null); $(ver)"
  CAND=1.2.52-dev
  launch >/dev/null; sleep 8; dismiss; ready; dims; warmup
  w30_cfg dev-base; DENS=$(dens)
  sec "D1. On 1.2.52 devDebug: the demo reader signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened"
  w33_signin base no || log "D1: the sign-in on 1.2.52 FAILED"
  bell_set "$T_IGN" d-bell-ignazhden; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added" || log "WANT: 399560 not added"
  want_add "$BOOK_GRP" && log "WANT: $INV_GRP added" || log "WANT: $INV_GRP not added"
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.52: $(pal_info)"; leave; fi
  open_link_dev my/loans 5; back 2; open_link_dev my/history 5; back 2; leave
  log "D1 card_issue_shown on 1.2.52: $(card_flag) (the key does not exist there)"
  a am force-stop $PKG; sleep 2
  sec "D2. adb install -r of the 1.2.53 devDebug, the first launch recorded"
  mark dupd
  r=$(timeout 180 adb install -r app-dev.apk 2>&1 | tr -d '\r' | tail -1)
  log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f2 apk-dev-ref.txt 2>/dev/null)-dev
  w30_cfg dev-upgraded
  an_rec dev-upgrade-first 12 "launch >/dev/null" ""
  sleep 2; wn36 d-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  sleep 2; dismiss; ready >/dev/null; sleep 4
  log "D2 card_issue_shown after the first launch of 1.2.53: $(card_flag) (expected 1: the signed-in reader is marked)"
  ready >/dev/null; tab my >/dev/null; sleep 3; dump; log "D2 Моето: $(has 'Демо Читател' && echo 'still SIGNED IN' || echo 'NOT signed in'); $(texts 8 | cut -c1-200)"
  sec "D3. Data after the update: the bell, „Искам да прочета“, the palette"
  ev_open "$T_IGN" && { s=$(bell_state); log "D3 bell Игнажден: $s (expected SET)"; }; leave
  if open_want_list; then oeshot d-want-list; log "D3 want list: $(texts 14 | cut -c1-300)"; fi; leave
  if pal_picker; then log "D3 palette: $(pal_info) (expected Шевица)"; leave; fi
  sec "D4. „Моите книги“ and „Прочетени книги“ after the update (the History milestone: once, if at all — recorded)"
  an_rec dev-upgrade-loans 8 "open_link_dev my/loans 0" ""
  back 2
  an_rec dev-upgrade-history 9 "open_link_dev my/history 0" ""
  dump; log "D4 History snackbar [$(grep -oE 'text="Прочете [0-9]+ книги[^"]*"' $OUT/ui.xml | head -1)]"
  back 2
  sec "D5. A third book into „Искам да прочета“: no first-book confetti"
  leave; link "$BOOK_OFF" >/dev/null; sleep 5; p=$(want_xy)
  [ -n "$p" ] && { an_rec dev-upgrade-want-third 8 "a input tap $p" ""; dump; log "D5 snackbar [$(grep -oE 'text="(Добавена|Първата ти книга)[^"]*"' $OUT/ui.xml | head -1)]"; }
  leave
  sec "D6. Sign out (diary kept) and sign in again after the update: NO card issue expected"
  dv_signout keep d-so
  w33_signin after-upgrade rec
  log "D6 card_issue_shown: $(card_flag)"
  log "DEV UPGRADE: $(since_fatal dupd)"
  grep -E '^MOTION |card_issue|^LOGIN |snackbar|^D[0-9]' $SUM | cut -c1-400 > $OUT/d-summary.txt
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

# ---------------------------------------------------------------- run 3: owner set and the holidays on API 36
part_w33o() {
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  OWN_DIR=phone-light; w33_cfg light
  sec "O0. The owner set (phone, light, Яворец), the holidays recorded for 20 s, „Дари спомен“ through the helper"
  b_set light ""
  t_ok festive && an_festive light "" $FESTIVE_ALL
  if t_ok nightdark; then
    OWN_DIR=phone-night-dark; w33_cfg nightdark
    REFRESH_SCREENS="home" an_refresh nightdark ""
    an_lamp nightdark ""; an_ensemble nightdark ""; an_owl_msgs nightdark ""
    an_festive nightdark "" 122510002026.00:christmas 030110002027.00:martenitsa
    dark no; pal_picker && { pal_set yavorets; leave; }
  fi
  grep -E '^MOTION |TOUCH-THROUGH|^OWNER |^B9-' $SUM | cut -c1-400 > $OUT/o-summary.txt
  w30_end
}

part_w33c_all() {
  case "$W33C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w33f*) part_w33f;;
    w33o*) part_w33o;;
    w33t*) part_w33t;;
    w33b*) part_w33b;;
    w33rm*|w33r_*) part_w33r;;
    w33s*) part_w33s;;
    w33c*) part_w33c;;
    w33u*) part_w33u;;
    w33d*) part_w33d;;
  esac
  return 0
}
