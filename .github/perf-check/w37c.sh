# TEMPORARY (debug/w30-check; results in emulator-results/v157check): emulator check of the 1.2.57 candidate 8a0faf28
# (wave37/integ, the „Моето“ membership redesign) against release 1.2.56 (main 6fd3414f). New: „Моето“ adapts to the
# person — guest: three doors („Чета в библиотеката“, „Член съм на читалището“, „Искам да стана член“); reader only:
# the reader hub + „Читател на библиотеката · …“ + the hint „Член си и на читалището?“; member only: the member card
# on top + dues + hint; both: a two-card wallet (swipe, tap the peeking card, the switch „Библиотека / Читалище“); the
# bottom „Членство“ group is gone; „Сканирай карта“ on top only for a signed-in verifier; the verifier sign-in moved
# to Settings › „За служителите на читалището“. The member card screen: green and gold face, tap flips to the QR, dues
# as stamps, „За членове“, „Покани приятел“, „Добави в бързите настройки“. Home quick action „Членска карта“ (members
# only), a dynamic shortcut and a Quick Settings tile „Членска карта“.
# Builds: app.apk = 1.2.57 prodRelease (2001700), app-base.apk = 1.2.56 prodRelease (2001600); devDebug (package
# org.chyavorec.app.dev, demo reader): app-dev-ns.apk = 1.2.57, app-dev-base.apk = 1.2.56 (both w37-devstamp.py:
# no FLAG_SECURE, demo reader „Тихомир Демо Читател“), app-devstamp.apk = 1.2.57 with w37-devstamp.py --member: a demo
# member answered inside the app (TestMemberDemo — no network), the marker „ТЕСТОВО ДЕМО“ on its member sign-in screen.
# Parts: w37l_36x (release guest crawl with rotation + the flow in light, owner set phone-light), w37n_36x (the flow in
# Нощ, owner set phone-night, font 2.0), w37a_26 (API 26: release crawl + the flow with rotation and font 2.0),
# w37t_36x (tablet 1600x2560 landscape, owner set tablet), w37u_36x (upgrades), w37c_36x (cold start, opening Моето).
# HARD RULES: the dummy member number 1 / PIN 000000 is typed ONLY in the devstamp build and ONLY when its sign-in screen
# shows „ТЕСТОВО ДЕМО“ (the demo interceptor answers; nothing is sent); the verify screen gets only „AB12“ (far shorter
# than 16 characters — stopped by the app's own check); no holds, renewals, e-mail; the join form is only opened.
W37C_PARTS=" w37l_36x w37n_36x w37a_26 w37t_36x w37u_36x w37c_36x "
W20_PARTS="$W20_PARTS $W37C_PARTS"
W37=$H_/w37c.py
TILE37=org.chyavorec.app.tile.MemberCardTileService
OWN37="01-guest-doors 02-reader-hub 02b-reader-hint 03-wallet-library-front 04-wallet-centre-front 05-member-only-hub 05b-member-only-hint 06-member-card-face 07-member-card-qr 08-member-card-stamps 09-members-corner 10-tile-prompt 11-settings-staff 12-member-signin 13-join-form 14-home-reader 15-home-member"

oshot37() {  # $1 — name: owner (OWN_DIR set and the name in OWN37) or shots/m37/$CFG37/$1
  local d
  if [ -n "$OWN_DIR" ] && case " $OWN37 " in *" $1 "*) true;; *) false;; esac; then d=owner/$OWN_DIR; else d=m37/$CFG37; fi
  shot $d/$1 >/dev/null
  dump; log "SHOT $d/$1: $(texts 14 | cut -c1-360)"
}
seg37() { dump; python3 $W37 seg $OUT/ui.xml 2>/dev/null; }
home_qa37() {  # $1 — label, $2 — owner shot name: Home scrolled to the quick actions → logged (+ shot)
  leave; tab home >/dev/null; sleep 3
  bring_up '=Читателска карта|=Членска карта|=Контакти|=За читалището' 8 >/dev/null
  dump; log "HOME QA $CFG37 ($1): [$(grep -oE 'text="(Читателска карта|Членска карта|Контакти|За читалището|Сканирай|Искам да прочета)"' $OUT/ui.xml | tr '\n' ' ')]"
  [ -n "${2:-}" ] && oshot37 $2
}
open_mcard37() {  # Home quick action „Членска карта“ → the member card screen → 0
  leave; tab home >/dev/null; sleep 3
  bring_up '=Членска карта' 8 || { log "HOME QA $CFG37: no „Членска карта“ quick action"; return 1; }
  a input tap $P_FOUND; sleep 4; dump
}
hint37() {  # the hint for the other card at the end of the hub → logged (+ shot)
  hub37
  if bring_up 'Член си и на читалището|Четеш и в библиотеката' 28; then log "HINT $CFG37: [$(grep -oE 'text="(Член си и на читалището\?[^"]*|Четеш и в библиотеката\?[^"]*|Добави карта)"' $OUT/ui.xml | tr '\n' ' ')]"; [ -n "${1:-}" ] && oshot37 $1; return 0
  else log "HINT $CFG37: no hint for the other card at the end of the hub"; return 1; fi
}
hub37() {  # „Моето“ from the top; whatever the flicks of hub_top opened is closed (v155: a fast flick acted as a tap)
  hub_open; dump
  if ! has 'text="(Начало|Home)"'; then log "(hub37: not on the tab root after the flicks — back: $(texts 4 | cut -c1-120))"; back 1.5; leave; tab my >/dev/null; sleep 2; dump; fi
}
state37() {  # one line: which state „Моето“ shows
  dump
  echo "doors $(grep -oE 'text="(Чета в библиотеката|Член съм на читалището|Искам да стана член)"' $OUT/ui.xml | wc -l); library line [$(grep -oE 'text="Читател на библиотеката · [^"]*"' $OUT/ui.xml | head -1)]; hint [$(grep -oE 'text="(Член си и на читалището\?[^"]*|Четеш и в библиотеката\?[^"]*)"' $OUT/ui.xml | head -1)]; wallet switch $(python3 $W37 seg $OUT/ui.xml 2>/dev/null); reader name $(has 'Тихомир Демо Читател' && echo yes || echo no); member name $(has 'Тихомир Демо Член' && echo yes || echo no); dues [$(grep -oE 'text="(Вносът за [0-9]+[^"]*|Платен[^"]*|Членски внос[^"]*)"' $OUT/ui.xml | head -1)]; scan $(has 'text="Сканирай карта"' && echo SHOWN || echo absent); old „Членство“ group $(has 'text="(ЧЛЕНСТВО|Членство)"' && echo PRESENT || echo gone)"
}
dev37() {  # $1 — apk, $2 — fresh | keep (adb install -r over the installed dev build keeps its data)
  use_pkg $DEVSTAMP_PKG
  a am force-stop $PKG
  [ "$2" = fresh ] && timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r $1 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  log "installed $1 ($2): $(ver)"
  ft_app_restart; [ "$2" = fresh ] && warmup
}
verify37() {  # the verify screen is open (signed out): one wrong code „AB12“ — the app's own check, nothing sent
  local f b code=AB12 i
  dump
  log "VERIFY $CFG37: title $(has 'text="Проверка на членска карта"' && echo SHOWN || echo ABSENT); code field $(xy --all class EditText | wc -l); scan button $(has 'Сканиране на QR код' && echo 'SHOWN (unexpected)' || echo absent)"
  [ "$(printf '%s' "$code" | tr -cd 'A-Z0-9' | wc -c | tr -d ' ')" -lt 10 ] || { log "SAFETY: code too long — not typed"; return 1; }
  f=$(xy --all class EditText | sed -n 1p); [ -n "$f" ] || return 1
  a input tap $f; sleep 1; for i in 1 2 3 4 5 6 7 8; do a input keyevent KEYCODE_DEL; done
  a input text "$code"; sleep 1; hide_ime; sleep 1
  dump; b=$(xy text '=Вход|=Sign in' --last); [ -n "$b" ] || { log "VERIFY $CFG37: no „Вход“"; return 1; }
  a input tap $b; sleep 3; dump
  log "VERIFY $CFG37 wrong code 'AB12' (4 of 16): local message $(has 'Кодът е от 16 знака' && echo 'SHOWN (nothing sent)' || echo ABSENT); „Грешен код“ $(has 'Грешен код за проверка' && echo 'SHOWN (a request was made!)' || echo no)"
  oshot37 verify-wrong-code
}
staff37() {  # Settings › „За служителите на читалището“ › „Проверка на членска карта“ → the verify screen
  local i p=""
  sec "S-$CFG37. Settings › „За служителите на читалището“ → the verify screen (one wrong code, local check)"
  mark s-$CFG37
  open_settings || return 1
  for i in $(seq 1 16); do dump; p=$(xy text '=Проверка на членска карта' --maxy $((H*85/100))); [ -n "$p" ] && has 'За служителите на читалището' && break; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 400; sleep 1; done
  if [ -z "$p" ]; then log "STAFF $CFG37: the staff row NOT found at the end of Settings: $(texts 12 | cut -c1-260)"; leave; return 1; fi
  log "STAFF $CFG37: group $(has 'text="За служителите на читалището"' && echo SHOWN || echo ABSENT); row [$(grep -oE 'text="(Вход с код от администратора|Влязъл служител[^"]*)"' $OUT/ui.xml | head -1)]"
  oshot37 11-settings-staff; rchk staff-$CFG37
  dump; p=$(xy text '=Проверка на членска карта' --maxy $((H*90/100)))
  [ -n "$p" ] || { log "STAFF $CFG37: the row not found after the rotation check"; leave; return 1; }
  a input tap $p; sleep 3.5; verify37; hide_ime; leave
  log "S-$CFG37: $(since_fatal s-$CFG37)"
}
doors37() {  # the guest doors: each one opened (the join form only looked at), back
  local p
  sec "G-$CFG37. Guest „Моето“: the three doors and where they lead"
  mark g-$CFG37
  hub37; log "STATE guest $CFG37: $(state37)"
  oshot37 01-guest-doors; rchk doors-$CFG37
  hub37; if bring_up '=Член съм на читалището' 8; then
    a input tap $P_FOUND; sleep 3.5; dump
    log "DOOR member $CFG37 → heading [$(grep -oE 'text="Електронна членска карта[^"]*"' $OUT/ui.xml | head -1)]; fields $(xy --all class EditText | wc -l)"
    has 'ТЕСТОВО ДЕМО' || oshot37 12-member-signin
    rchk msign-$CFG37; back 2
  else log "DOOR member $CFG37: not found"; fi
  hub37; if bring_up '=Искам да стана член' 10; then
    a input tap $P_FOUND; sleep 4; dump
    log "DOOR join $CFG37 → $(texts 8 | cut -c1-240) (the form is NOT submitted)"
    oshot37 13-join-form; rchk join-$CFG37; hide_ime; back 2; dump; has 'text="(Начало|Home)"' || back 2
  else log "DOOR join $CFG37: not found"; fi
  hub37; if bring_up '=Вход|=Добави читателска карта|=Добави карта' 8; then
    log "DOOR library $CFG37: button [$(grep -oE 'text="(Вход|Добави читателска карта|Добави карта)"' $OUT/ui.xml | head -2 | tr '\n' ' ')]"
  fi
  leave
  log "G-$CFG37: $(since_fatal g-$CFG37)"
}
member_in37() {  # the demo member sign-in (devstamp only, marker checked) → 0 when the demo card is there
  local p1 p2 b
  sec "M-$CFG37. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)"
  [ "$PKG" = "$DEVSTAMP_PKG" ] || { log "SAFETY: $PKG is not the dev package — no member sign-in"; return 1; }
  grep -q 'member demo' apk-devstamp-ref.txt 2>/dev/null || { log "SAFETY: apk-devstamp-ref.txt does not say „member demo“ — no member sign-in"; return 1; }
  if hint37; then a input tap $P_FOUND; sleep 3.5
  elif hub37; bring_up '=Член съм на читалището' 8; then a input tap $P_FOUND; sleep 3.5
  else log "MEMBER-IN $CFG37: no way to the member sign-in found: $(texts 12 | cut -c1-200)"; return 1; fi
  dump
  has 'ТЕСТОВО ДЕМО' || { log "SAFETY: no „ТЕСТОВО ДЕМО“ on the sign-in screen — nothing typed: $(texts 6 | cut -c1-200)"; back 2; return 1; }
  p1=$(xy --all class EditText | sed -n 1p); p2=$(xy --all class EditText | sed -n 2p)
  [ -n "$p1" ] && [ -n "$p2" ] || { log "MEMBER-IN $CFG37: fields not found"; back 2; return 1; }
  a input tap $p1; sleep 1; a input text 1; sleep 1
  a input tap $p2; sleep 1; a input text 000000; sleep 1; hide_ime; sleep 1
  dump; b=$(xy text '=Вход|=Sign in' --last); [ -n "$b" ] || { log "MEMBER-IN $CFG37: no „Вход“"; back 2; return 1; }
  a input tap $b; sleep 7; dump
  log "MEMBER-IN $CFG37: $(has 'Тихомир Демо Член' && echo 'DEMO MEMBER SHOWN' || echo 'demo member NOT shown'): $(texts 10 | cut -c1-260)"
  oshot37 member-after-signin
  leave
  has 'Тихомир Демо Член' || { tab my >/dev/null; sleep 3; dump; }
  return 0
}
wallet37() {  # the two-card wallet: the switch, a swipe, a tap on the peeking card
  local p y
  sec "W-$CFG37. The wallet (reader + member): „Библиотека / Читалище“, swipe, the peeking card"
  mark w-$CFG37
  hub37; log "STATE both $CFG37: $(state37)"
  [ "$(seg37)" = centre ] && { tap text '=Библиотека' >/dev/null; sleep 2; }
  log "WALLET $CFG37 front: $(seg37)"; oshot37 03-wallet-library-front; rchk wallet-$CFG37
  tap text '=Читалище' >/dev/null; sleep 2.5
  log "WALLET $CFG37 after „Читалище“: $(seg37)"; oshot37 04-wallet-centre-front
  tap text '=Библиотека' >/dev/null; sleep 2.5; log "WALLET $CFG37 after „Библиотека“: $(seg37)"
  y=$(python3 $H_/find.py $OUT/ui.xml text 'Тихомир Демо' 2>/dev/null | head -1 | cut -d' ' -f2); [ -n "$y" ] || y=$((H*25/100))
  a input swipe $((W*85/100)) $y $((W*15/100)) $y 350; sleep 2.5
  log "WALLET $CFG37 after a swipe (y $y): $(seg37); front $(infront)"
  dump; has 'text="(Начало|Home)"' || { log "(the swipe left the hub: $(texts 4 | cut -c1-120)) — back"; back 2; }
  dump; p=$(python3 $W37 peek $OUT/ui.xml $W $H 2>/dev/null)
  if [ -n "$p" ]; then a input tap $p; sleep 2.5; log "WALLET $CFG37 after a tap on the peeking card @ $p: $(seg37); front $(infront)"; dump; has 'text="(Начало|Home)"' || { log "(the tap opened: $(texts 4 | cut -c1-120)) — back"; back 2; }
  else log "WALLET $CFG37: the peeking card not located in the dump"; fi
  log "W-$CFG37: $(since_fatal w-$CFG37)"
}
card37() {  # Home quick action „Членска карта“ → the member card screen: face, QR, stamps, „За членове“, invite, tile prompt
  local p
  sec "C-$CFG37. Home quick actions; the member card screen"
  mark c-$CFG37
  home_qa37 member 15-home-member
  open_mcard37 || return 1
  log "CARD $CFG37: $(texts 14 | cut -c1-330)"
  oshot37 06-member-card-face; rchk mcard-$CFG37
  if tap text '=Покажи QR кода' >/dev/null; then sleep 2.5; dump; log "CARD $CFG37 QR side: $(has 'QR код за проверка' && echo SHOWN || echo '?'); $(texts 8 | cut -c1-200)"; oshot37 07-member-card-qr; rchk mqr-$CFG37
    tap text '=Покажи лицето на картата' >/dev/null; sleep 2
  else log "CARD $CFG37: no „Покажи QR кода“"; fi
  bring_up 'Платено|Неплатено' 10 && { log "STAMPS $CFG37: $(grep -oE 'text="(Платено|Неплатено|до [0-9.]+[^"]*|20[0-9][0-9])"' $OUT/ui.xml | tr '\n' ' ')"; oshot37 08-member-card-stamps; }
  bring_up 'За членове' 12 && { log "CORNER $CFG37: $(texts 10 | cut -c1-260)"; oshot37 09-members-corner; }
  if bring_up '=Покани приятел' 12; then
    oshot37 09b-invite
    a input tap $P_FOUND; sleep 3; log "INVITE $CFG37 → front $(infront) (the chooser; nothing sent)"; shot m37/$CFG37/invite-chooser >/dev/null; back 2
  fi
  if bring_up 'Добави в бързите настройки' 14; then
    oshot37 10-tile-prompt
    if [ "$SDK" -ge 33 ]; then a input tap $P_FOUND; sleep 3; dump; log "TILE PROMPT $CFG37 → $(texts 6 | cut -c1-200) (front $(infront))"; shot m37/$CFG37/tile-add-dialog >/dev/null; back 2; fi
  else log "TILE PROMPT $CFG37: not shown on the card screen"; fi
  leave
  log "C-$CFG37: $(since_fatal c-$CFG37)"
}
unpaid37() {  # the demo dues unpaid this year: the stamps and the dot in the wallet
  sec "U-$CFG37. The demo dues unpaid for this year (flag w37-unpaid)"
  dflag on w37-unpaid
  open_mcard37
  bring_up 'Платено|Неплатено' 10 && { log "STAMPS unpaid $CFG37: $(grep -oE 'text="(Платено|Неплатено|до [0-9.]+[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"; oshot37 08b-stamps-unpaid; }
  leave; hub37; log "STATE both, unpaid $CFG37: $(state37)"; oshot37 04b-wallet-unpaid
  dflag off w37-unpaid
  open_mcard37; leave
}
qs37() {  # the Quick Settings tile and the dynamic shortcut „Членска карта“
  local r
  sec "Q-$CFG37. Dynamic shortcut and Quick Settings tile „Членска карта“"
  log "SHORTCUT $CFG37: dynamic member-card $(a dumpsys shortcut 2>/dev/null | tr -d '\r' | grep -c 'id=member-card') line(s)"
  r=$(a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link my/member-card 2>&1 | tr -d '\r' | grep -E 'Status|Error|Exception' | head -2 | tr '\n' ' ')
  sleep 3; dump; log "SHORTCUT $CFG37 intent (as the launcher would): $r → $(texts 5 | cut -c1-160)"; leave
  [ "$SDK" -ge 33 ] || return 0
  a cmd statusbar add-tile $PKG/$TILE37 >/dev/null 2>&1; sleep 2
  a cmd statusbar expand-settings >/dev/null 2>&1; sleep 3; dump
  log "QS $CFG37: tile label $(grep -oE 'Членска карта' $OUT/ui.xml | wc -l) node(s); [$(grep -oE '(text|content-desc)="[^"]*Членска карта[^"]*"' $OUT/ui.xml | head -2 | tr '\n' ' ')]"
  shot m37/$CFG37/qs-panel >/dev/null
  a cmd statusbar click-tile $PKG/$TILE37 >/dev/null 2>&1; sleep 4; dump
  log "QS $CFG37 click → front $(infront); $(texts 6 | cut -c1-200)"
  shot m37/$CFG37/qs-click >/dev/null
  a cmd statusbar collapse >/dev/null 2>&1; leave
}
font37() {  # $1 — scale: the wallet and the card screen
  sec "F-$CFG37. font_scale $1: the wallet and the member card"
  a settings put system font_scale $1; sleep 2; ft_app_restart
  hub37; log "STATE font $1: $(state37)"; shot m37/$CFG37/font$1-hub >/dev/null
  open_mcard37; shot m37/$CFG37/font$1-card >/dev/null; dump; log "CARD font $1: $(texts 8 | cut -c1-200)"; leave
  a settings put system font_scale 1.0; sleep 2; ft_app_restart
}
signout37() {  # $1 — label: the reader signs out from the END of the hub (diary kept) → 0 (run 2: dv_signout's 8 swipes fell short)
  hub37
  bring_up '=Изход|=Sign out' 30 || { log "SIGNOUT $1: no „Изход“ at the end of the hub: $(texts 10 | cut -c1-200)"; return 1; }
  a input tap $P_FOUND; sleep 2; dump
  log "SIGNOUT $1 dialog: $(texts 8 | cut -c1-300)"
  tap text 'бележките от читателския дневник|notes in the reading diary' >/dev/null; sleep 1.2
  dump; tap text '=Изход|=Sign out' --last >/dev/null; sleep 4.5; dump
  log "SIGNOUT $1 confirmed: reader name $(has 'Тихомир Демо Читател' && echo 'STILL there' || echo gone)"
  ! has 'Тихомир Демо Читател'
}
flow37() {  # $1 — config (light | night | rot | tablet), [$2 — font scale to check]: guest → reader → both → member only → guest
  local C=$1
  CFG37=$C
  [ -f app-dev-ns.apk ] && [ -f app-devstamp.apk ] || { log "dev apks missing"; return 1; }
  sec "FLOW-$C. devDebug 1.2.57: guest doors → the demo reader → + the demo member (wallet) → member only → guest"
  mark flow-$C
  dev37 app-dev-ns.apk fresh
  w34_cfg $([ $C = night ] && echo night || echo light)
  t_ok doors && doors37
  w33_signin r-$C no || log "FLOW-$C: reader sign-in FAILED"
  hub37; log "STATE reader $C: $(state37)"; oshot37 02-reader-hub; rchk reader-$C
  hint37 02b-reader-hint
  home_qa37 reader 14-home-reader
  t_ok staff && staff37
  sec "FLOW-$C. adb install -r of the devstamp build (the member demo) over it — the reader stays"
  dev37 app-devstamp.apk keep
  if member_in37; then
    t_ok wallet && wallet37
    t_ok card && card37
    [ $C = light ] && t_ok unpaid && unpaid37
    t_ok qs && qs37
    [ -n "${2:-}" ] && t_ok font && font37 $2
    sec "MO-$C. Reader signed out (diary kept) → member only"
    if signout37 mo-$C; then hub37; log "STATE member only $C: $(state37)"; oshot37 05-member-only-hub; rchk monly-$C
      hint37 05b-member-only-hint; home_qa37 member-only
    else log "MO-$C: the reader sign-out failed"; fi
    sec "MX-$C. Member sign-out (the card screen › „Изход от членската карта“) → guest"
    if open_mcard37; then
      if bring_up '=Изход от членската карта' 16; then a input tap $P_FOUND; sleep 2; dump; tap text '=Изход' >/dev/null; sleep 4
        hub37; log "STATE after the member sign-out $C: $(state37)"; oshot37 guest-again
      else log "MX-$C: no „Изход от членската карта“"; fi
    fi
  fi
  a am force-stop $PKG
  log "FLOW-$C: $(since_fatal flow-$C)"
}
rel37() {  # release build, guest: the doors, the staff row
  sec "R0. Release 1.2.57 ($CAND), guest: the doors (member sign-in screen, join form), the staff row → verify"
  CFG37=rel; OWN_DIR=""
  w30_cfg rel; DENS=$(dens)
  doors37
  t_ok staff && staff37
}

# ---------------------------------------------------------------- parts
part_w37p() {  # w37l / w37n / w37a: phone
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  REC_HOW=emu
  case $PART in
    w37l*) ROTCHK=1; rel37; ROTCHK=0; OWN_DIR=phone-light; flow37 light;;
    w37n*) OWN_DIR=phone-night; flow37 night 2.0;;
    w37a*) ROTCHK=1; rel37; flow37 rot 2.0; ROTCHK=0;;
  esac
  OWN_DIR=""; a settings put system font_scale 1.0
  use_pkg org.chyavorec.app
  grep -E '^STATE|^DOOR|^STAFF|^VERIFY|^MEMBER-IN|^WALLET|^HOME QA|^CARD|^STAMPS|^CORNER|^INVITE|^TILE|^SHORTCUT|^QS|^SAFETY|^LOGIN|^SHOT owner|^[A-Z]+-[a-z0-9]+: FATAL' $SUM | cut -c1-420 > $OUT/m-summary.txt
  w30_end
}
part_w37t() {
  helper_install
  anims 1; mark w30c; ime_init
  REC_HOW=emu
  sec "T0. Tablet 1600x2560 px at density 320, portrait, every screen also turned to landscape and back (run 2: in landscape the reader sign-in button was not found by the harness)"
  a wm size 1600x2560; a wm density 320; sleep 4; rot 0; sleep 3; dims; ROTCHK=1
  OWN_DIR=tablet; OWN37="01-guest-doors 02-reader-hub 02b-reader-hint 03-wallet-library-front 04-wallet-centre-front 05-member-only-hub 06-member-card-face 11-settings-staff"
  flow37 tablet
  ROTCHK=0; OWN_DIR=""; rot 0; a wm size reset; a wm density reset; sleep 3; dims
  use_pkg org.chyavorec.app
  grep -E '^STATE|^DOOR|^WALLET|^CARD|^SAFETY|^MEMBER-IN|^SHOT owner' $SUM | cut -c1-420 > $OUT/m-summary.txt
  w30_end
}
part_w37u() {
  local r s
  helper_install
  anims 1; mark w30c; ime_init
  sec "U0. Release 1.2.56 ($(cut -c1-90 apk-base-ref.txt)), guest: a bell, palette Шевица"
  inst app-base.apk base apk-base-ref.txt || { w30_end; return; }
  CAND=1.2.56; w30_cfg base; DENS=$(dens)
  launch >/dev/null; sleep 8; dismiss; ready; dims; warmup
  bell_set "$T_SIL" u-bell; leave
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.56: $(pal_info)"; leave; fi
  a am force-stop $PKG; sleep 2
  sec "U1. adb install -r of the 1.2.57 release: „Моето“ as a guest (the doors), bell, palette"
  mark upd-first
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt); w30_cfg upgraded; CFG37=upgraded; OWN_DIR=""
  launch >/dev/null; sleep 10; wn36 u-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub37; log "UPGRADE release state: $(state37)"; oshot37 upgraded-guest
  ev_open "$T_SIL" && { s=$(bell_state); log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if pal_picker; then log "UPGRADE palette: $(pal_info) (expected Шевица)"; leave; fi
  log "UPGRADE (release): $(since_fatal upd-first)"
  [ -f app-dev-base.apk ] && [ -f app-dev-ns.apk ] || { log "dev apks missing"; w30_end; return; }
  sec "D1. devDebug 1.2.56: the demo reader signed in, a bell, palette Шевица, a reading goal (52)"
  dev37 app-dev-base.apk fresh
  CAND=1.2.56-dev; w30_cfg dev-base; DENS=$(dens); CFG37=dev-base
  w33_signin base no || log "D1: sign-in FAILED"
  bell_set "$T_SIL" d-bell; leave
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.56: $(pal_info)"; leave; fi
  hub_open
  if bring_up 'Постави цел' 20; then
    a input tap $P_FOUND; sleep 2.5; tap text 'по една на седмица' >/dev/null; sleep 1
    sbtn '=Запази целта' && { a input tap $P_FOUND; sleep 2.5; }
    bring_up 'Цел за' 4; log "D1 goal: $(grep -oE 'text="(Цел за [0-9]+|52[^"]*|Започва на 1 януари[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"
  else log "D1: no „Постави цел“"; fi
  hub37; oshot37 hub-1.2.56
  a am force-stop $PKG; sleep 2
  sec "D2. adb install -r of the 1.2.57 devDebug: still signed in, the reader state, goal / bell / palette kept"
  mark dupd
  r=$(timeout 180 adb install -r app-dev-ns.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f2 apk-dev-ns-ref.txt 2>/dev/null)-dev; w30_cfg dev-upgraded; CFG37=dev-upgraded
  launch >/dev/null; sleep 10; wn36 d-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub37; log "D2 state: $(state37)"; oshot37 upgraded-hub-top
  log "D2 Моето: $(has 'Тихомир Демо Читател' && echo 'still SIGNED IN' || echo 'NOT signed in')"
  hub_open; bring_up 'Цел за|Постави цел' 24 && { oshot37 upgraded-goal; log "D2 goal: $(grep -oE 'text="(Постави цел|Цел за [0-9]+|52[^"]*|Започва на 1 януари[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"; }
  ev_open "$T_SIL" && { s=$(bell_state); log "D3 bell Силивистри: $s (expected SET)"; }; leave
  if pal_picker; then log "D3 palette: $(pal_info) (expected Шевица)"; leave; fi
  log "DEV UPGRADE: $(since_fatal dupd)"
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^UPGRADE|^D[123]|^DEV UPGRADE|^LOGIN|^PALETTE' $SUM | cut -c1-420 > $OUT/u-summary.txt
  w30_end
}
part_w37c() {
  local L
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c
  w30_cfg cs; CAND_SAVE=$CAND
  for L in base-1 new-1 new-2 base-2; do t_ok "cs $L" && { cs_round $L; CAND=$CAND_SAVE; }; done
  sec "C9. Cold start summary (TotalTime of am start -W, ms; 10 per build and mode)"
  cat $OUT/start-base-*-installed.txt > $OUT/start-base-installed-all.txt; cat $OUT/start-new-*-installed.txt > $OUT/start-new-installed-all.txt
  cat $OUT/start-base-*-sp.txt > $OUT/start-base-sp-all.txt; cat $OUT/start-new-*-sp.txt > $OUT/start-new-sp-all.txt
  for f in base-installed-all new-installed-all base-sp-all new-sp-all; do python3 $H_/parse.py starts $OUT/start-$f.txt "$f" | tee -a $SUM; done
  for L in base new; do t_ok "my $L" && my_open_round $L; done
  grep -h '^START \|^MYOPEN ' $SUM | cut -c1-240 > $OUT/cs-summary.txt
  w30_end
}
part_w37c_all() {
  case "$W37C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w37l*|w37n*|w37a*) part_w37p;;
    w37t*) part_w37t;;
    w37u*) part_w37u;;
    w37c*) part_w37c;;
  esac
  return 0
}
