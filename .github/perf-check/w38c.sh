# TEMPORARY (debug/w30-check; results in emulator-results/v158check): emulator check of the 1.2.58 candidate ac060b9a
# (wave38/integ: card + hub + widget) against release 1.2.57 (main e83829d4f). New: „Моето“ as a member (no big QR
# button, no „Членски внос“ / „Членска карта“ rows, one dues line, „Докосни за QR кода“), the library validity label
# („Изтича след N дни“) + „Как се подновява“, the member card (years embroidery, sheen with the tilt, stitches once, the
# flight Моето ↔ card, the paid stamp striking once), press plates and the sliding pill, the mini card on scroll, the
# home-screen widget „Моята карта“, the community centre's name instead of the code „yavorec“, no sliver of the back card.
# Loaded by run.sh after w37c.sh; uses its flow helpers (oshot37, dev37, doors37, staff37, rel37 …); hub37 / hint37 /
# signout37 / member_in37 are redefined here (slow drags only — no flick that could act as a tap; bring_any that finds
# an element anywhere on a short page — v157 tablet).
# Builds: app.apk = 1.2.58 prodRelease (2001800), app-base.apk = 1.2.57 prodRelease (2001700); devDebug
# (org.chyavorec.app.dev, demo reader): app-dev-ns.apk = 1.2.58 (w38-devstamp.py: no FLAG_SECURE), app-devstamp.apk =
# 1.2.58 --member, app-dev-base.apk = 1.2.57 --member (the demo member answered inside the app by TestMemberDemo — no
# network; the sign-in screen of these builds says „ТЕСТОВО ДЕМО“; flags w37-unpaid / w38-nodues shape the dues).
# HARD RULES: the dummy 1 / 000000 only on a screen with „ТЕСТОВО ДЕМО“ in a build whose ref says „member demo“; the
# verify screen gets only „AB12“; no holds, renewals, e-mail (the renew note's „ask the library“ is not sent), the join
# form only opened; nothing reaches the reader bridge but the local demo.
W38C_PARTS=" w38v_36x w38l_36x w38n_36x w38a_26 w38t_36x w38m_36x w38p_36x w38w_36x w38w_26 w38u_36x w38c_36x "
W20_PARTS="$W20_PARTS $W38C_PARTS"
W38=$H_/w38c.py
OWN38="01-guest-doors 02-reader-hub 02b-reader-validity 03-library-membership 04-wallet-library-front 05-wallet-centre-front 06-member-only-hub 07-mini-card-library 08-mini-card-member 09-member-card-face 10-member-card-qr 11-settings-staff 12-member-signin 13-join-form 15-home-reader 16-home-member 17-reader-hint"
RX_DUES38='text="(Вносът за [0-9]+[^"]*|Членски внос[^"]*|Сума, срок[^"]*|[0-9]+[,.][0-9]+ €[^"]*|Неплатен[^"]*)"'

# ---------------------------------------------------------------- helpers
bring_any() {  # $1 — text (find.py syntax), $2 — max swipes: scroll until it is anywhere on the screen (up to 97 % — run 3: the tablet's „Изход“ sat at 93 %) → P_FOUND
  local i
  P_FOUND=""
  for i in $(seq 0 ${2:-20}); do
    dump; P_FOUND=$(xy text "$1" --maxy $((H*97/100))); [ -n "$P_FOUND" ] || P_FOUND=$(xy content-desc "$1" --maxy $((H*97/100)))
    [ -n "$P_FOUND" ] && return 0
    a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*40/100)) 450; sleep 1
  done
  return 1
}
top38() {  # the page scrolled to the top with SLOW drags only (no flick that could act as a tap)
  local i; for i in 1 2 3 4 5 6; do a input swipe $((W/2)) $((H*35/100)) $((W/2)) $((H*85/100)) 500; sleep 0.4; done; sleep 1
}
hub38() {  # „Моето“ at the top: a fresh start of the app (run 1: even slow drags from 35 % opened a card now and then)
  local i
  a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 5; dismiss; ready >/dev/null; tab my >/dev/null; sleep 3; dump
  for i in 1 2; do has 'text="(Начало|Home)"' && break; log "(hub38: not on the tab root — back: $(texts 4 | cut -c1-120))"; back 1.5; tab my >/dev/null; sleep 2; dump; done
}
hub37() { hub38; }
hint37() {  # the hint for the other card at the end of the hub (any height) → logged (+ shot)
  hub38
  if bring_any 'Член си и на читалището|Четеш и в библиотеката' 30; then log "HINT $CFG37: [$(grep -oE 'text="(Член си и на читалището\?[^"]*|Четеш и в библиотеката\?[^"]*|Добави карта)"' $OUT/ui.xml | tr '\n' ' ')]"; [ -n "${1:-}" ] && oshot37 $1; return 0
  else log "HINT $CFG37: no hint for the other card at the end of the hub"; return 1; fi
}
signout37() {  # $1 — label: the reader signs out from the end of the hub (diary kept) → 0
  hub38
  bring_any '=Изход|=Sign out' 30 || { log "SIGNOUT $1: no „Изход“ in the hub after 30 swipes: $(texts 10 | cut -c1-200)"; shot m38/$CFG37/signout-not-found >/dev/null; return 1; }
  a input tap $P_FOUND; sleep 2; dump
  log "SIGNOUT $1 dialog: $(texts 8 | cut -c1-300)"
  tap text 'бележките от читателския дневник|notes in the reading diary' >/dev/null; sleep 1.2
  dump; tap text '=Изход|=Sign out' --last >/dev/null; sleep 4.5; dump
  log "SIGNOUT $1 confirmed: reader name $(has 'Тихомир Демо Читател' && echo 'STILL there' || echo gone)"
  ! has 'Тихомир Демо Читател'
}
member_out38() {  # the member signs out (the card screen › „Изход от членската карта“) → 0
  open_mcard37 || return 1
  bring_any '=Изход от членската карта' 20 || { log "MX $CFG37: no „Изход от членската карта“"; leave; return 1; }
  a input tap $P_FOUND; sleep 2; dump; tap text '=Изход' --last >/dev/null; sleep 4; leave
}
member_in38() {  # [$1 — the ref file that must say „member demo“]
  MEMBER_REF=${1:-apk-devstamp-ref.txt} member_in37
}
member_in37() {  # the demo member sign-in (marker checked; MEMBER_REF says „member demo“) → 0
  local p1 p2 b ref=${MEMBER_REF:-apk-devstamp-ref.txt}
  sec "M-$CFG37. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)"
  [ "$PKG" = "$DEVSTAMP_PKG" ] || { log "SAFETY: $PKG is not the dev package — no member sign-in"; return 1; }
  grep -q 'member demo' $ref 2>/dev/null || { log "SAFETY: $ref does not say „member demo“ — no member sign-in"; return 1; }
  if hint37; then a input tap $P_FOUND; sleep 3.5
  elif hub38; bring_any '=Член съм на читалището' 8; then a input tap $P_FOUND; sleep 3.5
  else log "MEMBER-IN $CFG37: no way to the member sign-in found: $(texts 12 | cut -c1-200)"; return 1; fi
  dump
  has 'ТЕСТОВО ДЕМО' || { log "SAFETY: no „ТЕСТОВО ДЕМО“ on the sign-in screen — nothing typed: $(texts 6 | cut -c1-200)"; back 2; return 1; }
  p1=$(xy --all class EditText | sed -n 1p); p2=$(xy --all class EditText | sed -n 2p)
  [ -n "$p1" ] && [ -n "$p2" ] || { log "MEMBER-IN $CFG37: fields not found"; back 2; return 1; }
  a input tap $p1; sleep 1; a input text 1; sleep 1
  a input tap $p2; sleep 1; a input text 000000; sleep 1; hide_ime; sleep 1
  dump; b=$(xy text '=Вход|=Sign in' --last); [ -n "$b" ] || { log "MEMBER-IN $CFG37: no „Вход“"; back 2; return 1; }
  a input tap $b
  if [ -n "${MEMBER_BURST:-}" ]; then sleep 1.2; burst38 $MEMBER_BURST 10; fi
  sleep 6; dump
  log "MEMBER-IN $CFG37: $(has 'Тихомир Демо Член' && echo 'DEMO MEMBER SHOWN' || echo 'demo member NOT shown'): $(texts 10 | cut -c1-260)"
  [ -n "${MEMBER_BURST:-}" ] && cp $OUT/ui.xml $OUT/ui-after-member-signin.xml
  leave
  return 0
}
open_mcard_b38() {  # $1 — burst name, $2 — count: Home quick action „Членска карта“ → shots from the tap on → 0
  leave; tab home >/dev/null; sleep 3
  bring_up '=Членска карта' 8 || { log "HOME QA $CFG37: no „Членска карта“ quick action"; return 1; }
  a input tap $P_FOUND; burst38 $1 $2; sleep 2; dump
}
burst38() {  # $1 — name, $2 — count: screencaps back to back → $OUT/shots/b38/$1/NN.png
  local i d=$OUT/shots/b38/$1
  mkdir -p $d
  for i in $(seq -w 1 $2); do timeout 10 adb exec-out screencap -p > $d/$i.png 2>/dev/null; done
  find $d -size -2k -delete 2>/dev/null
}
motion38() {  # $1 — burst name, [$2 — "l t r b"]: STILL / MOVES of the box (whole screen without a box)
  local box=${2:-"0 0 $W $H"}
  python3 $W38 region $OUT/shots/b38/$1 $box 2>&1 | tail -1
}
state38() {  # the w37 state line + the wave-38 items of „Моето“
  echo "$(state37); validity [$(grep -oE 'text="(Изтича[^"]*|Валидна[^"]*|Изтекла[^"]*|Спряна[^"]*)"' $OUT/ui.xml | head -1)]; renew link $(has 'Как се подновява' && echo SHOWN || echo absent); tap-for-QR $(has 'Докосни за QR кода' && echo SHOWN || echo absent); big QR button $(has 'text="Покажи QR кода"' && echo 'PRESENT (should be gone)' || echo gone); rows „Членски внос“/„Членска карта“ $(has 'text="(Членски внос|Членска карта)"' && echo 'PRESENT (should be gone)' || echo gone); dues line [$(grep -oE "$RX_DUES38" $OUT/ui.xml | head -2 | tr '\n' ' ')]"
}
corners38() {  # $1 — label: the bottom corners of the front card (a sliver of the back card?)
  local box png
  dump; box=$(python3 $W38 cardbox $OUT/ui.xml $H 2>/dev/null)
  [ -n "$box" ] || { log "CORNERS $1: the front card not found"; return 1; }
  mkdir -p $OUT/shots/corners; png=$OUT/shots/corners/$1-full.png
  timeout 10 adb exec-out screencap -p > $png 2>/dev/null
  log "CORNERS $1 (front card $box): $(python3 $W38 corners $png $box $OUT/shots/corners/$1 2>&1 | tail -1)"
  rm -f $png
}
validity38() {  # the library validity label and „Как се подновява“ → the library membership screen (nothing sent)
  hub38
  log "VALIDITY $CFG37: [$(grep -oE 'text="(Изтича[^"]*|Валидна[^"]*|Изтекла[^"]*|Спряна[^"]*|Как се подновява)"' $OUT/ui.xml | tr '\n' ' ')]; content-desc [$(grep -oE 'content-desc="[^"]*(Изтича|Валидна)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-200)]"
  oshot37 02b-reader-validity
  if bring_any 'Как се подновява|Изтича|Валидна до' 4; then
    a input tap $P_FOUND; sleep 3.5; dump
    log "RENEW $CFG37 → $(texts 10 | cut -c1-300); renew note $(has 'се подновява в библиотеката' && echo SHOWN || echo absent) (the „ask the library“ e-mail is NOT sent)"
    oshot37 03-library-membership; rchk libm-$CFG37; leave
  else log "RENEW $CFG37: no validity row"; fi
}
tapqr38() {  # „Докосни за QR кода“ under the member card / the switch → the card screen
  hub38; [ "$(seg37)" = library ] && { tap text '=Читалище' >/dev/null; sleep 2; dump; }
  if bring_any 'Докосни за QR кода' 6; then a input tap $P_FOUND; sleep 3.5; dump
    log "TAP-FOR-QR $CFG37 → $(has 'Тихомир Демо Член' && echo 'member card screen' || echo OTHER); org [$(grep -oE '(text|content-desc)="[^"]*(yavorec|Васил Левски)[^"]*"' $OUT/ui.xml | head -2 | cut -c1-160 | tr '\n' ' ')]; the code „yavorec“ shown $(grep -q 'yavorec' $OUT/ui.xml && echo 'YES (should be the centre name)' || echo no)"
    leave
  else log "TAP-FOR-QR $CFG37: „Докосни за QR кода“ not found"; fi
}
mini_box38() { python3 $W38 bounds $OUT/ui.xml text '^(ЧИТАТЕЛСКА КАРТА|ЧЛЕНСКА КАРТА)$' 2>/dev/null; }
mini38() {  # $1 — library | member: the mini card on scroll (appears / disappears, a tap opens, a flick on it scrolls)
  local i y p opened=0 m
  hub38
  [ $1 = member ] && { tap text '=Читалище' >/dev/null; sleep 2; }
  [ $1 = library ] && { tap text '=Библиотека' >/dev/null; sleep 2; }
  for i in 1 2 3 4 5 6 7 8; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; sleep 0.8; dump; has 'Читателски № DEMO|Член № 1' || break; done; sleep 1; dump
  m=$(mini_box38)
  [ -n "$m" ] || shot m38/$CFG37/mini-$1-not-found >/dev/null
  log "MINI $1 $CFG37 after scrolling down: label [$m]; numbers on screen $(has 'Читателски № DEMO|Член № 1' && echo yes || echo no)"
  [ -n "$m" ] && oshot37 $([ $1 = member ] && echo 08-mini-card-member || echo 07-mini-card-library)
  if [ -n "$m" ]; then
    y=$(( ($(echo $m | cut -d' ' -f2) + $(echo $m | cut -d' ' -f4)) / 2 ))
    a input tap $((W/2)) $y; sleep 3; dump
    log "MINI $1 $CFG37 tap → $(has 'text="(Начало|Home)"' && echo 'nothing opened' || echo "opened: $(texts 5 | cut -c1-160)")"
    shot m38/$CFG37/mini-$1-opened >/dev/null; leave; tab my >/dev/null; sleep 2
    for i in 1 2 3 4 5; do
      dump; m=$(mini_box38)
      [ -n "$m" ] || { a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; sleep 1; dump; m=$(mini_box38); }
      [ -n "$m" ] || continue
      y=$(( ($(echo $m | cut -d' ' -f2) + $(echo $m | cut -d' ' -f4)) / 2 ))
      a input swipe $((W/2)) $y $((W/2)) $((y + H*35/100)) 150; sleep 2; dump
      has 'text="(Начало|Home)"' || { opened=$((opened + 1)); log "(MINI flick #$i opened: $(texts 4 | cut -c1-120))"; leave; tab my >/dev/null; sleep 2; }
      for p in 1 2; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 500; sleep 0.8; done
    done
    log "MINI $1 $CFG37: fast flicks starting on the mini card that opened a screen: $opened of 5 (expected 0 — they must scroll)"
  fi
  top38; sleep 1; dump
  log "MINI $1 $CFG37 back at the top: label [$(mini_box38)]; numbers $(has 'Читателски № DEMO|Член № 1' && echo yes || echo no) (the big cards are back → the mini card is gone)"
}
wallet38() {  # the wallet: switch, „Докосни за QR кода“ under the switch, the corners of the front card
  sec "W-$CFG37. The wallet: switch, „Докосни за QR кода“, the corners of the front card"
  mark w-$CFG37
  hub38; log "STATE both $CFG37: $(state38)"
  [ "$(seg37)" = centre ] && { tap text '=Библиотека' >/dev/null; sleep 2; }
  log "WALLET $CFG37 front: $(seg37)"; oshot37 04-wallet-library-front; rchk wallet-$CFG37
  corners38 $CFG37-library-front
  tap text '=Читалище' >/dev/null; sleep 2.5
  log "WALLET $CFG37 after „Читалище“: $(seg37)"; oshot37 05-wallet-centre-front
  corners38 $CFG37-centre-front
  tap text '=Библиотека' >/dev/null; sleep 2.5; log "WALLET $CFG37 after „Библиотека“: $(seg37)"
  tapqr38
  log "W-$CFG37: $(since_fatal w-$CFG37)"
}
card38() {  # the member card screen: face (org name), QR side, years
  sec "C-$CFG37. Home quick actions; the member card screen"
  mark c-$CFG37
  home_qa37 member 16-home-member
  open_mcard37 || return 1
  log "CARD $CFG37: $(texts 14 | cut -c1-330)"
  log "CARD $CFG37 org: [$(grep -oE '(text|content-desc)="[^"]*(yavorec|Васил Левски|Читалище)[^"]*"' $OUT/ui.xml | head -3 | cut -c1-160 | tr '\n' ' ')]; the code „yavorec“ shown $(grep -q 'yavorec' $OUT/ui.xml && echo 'YES (should be the centre name)' || echo no); years [$(grep -oE '(text|content-desc)="[^"]*(годин|розет)[^"]*"' $OUT/ui.xml | head -2 | cut -c1-200 | tr '\n' ' ')]"
  oshot37 09-member-card-face; rchk mcard-$CFG37
  if tap text '=Покажи QR кода' >/dev/null; then sleep 2.5; dump; log "CARD $CFG37 QR side: $(has 'QR КОД ЗА ПРОВЕРКА|QR код за проверка' && echo SHOWN || echo '?')"; oshot37 10-member-card-qr; rchk mqr-$CFG37; fi
  leave
  log "C-$CFG37: $(since_fatal c-$CFG37)"
}
flow38() {  # $1 — config (light | night | rot | tablet), [$2 — font scale]: guest → reader → both → member only → guest
  local C=$1
  CFG37=$C; OWN37=$OWN38
  [ -f app-dev-ns.apk ] && [ -f app-devstamp.apk ] || { log "dev apks missing"; return 1; }
  sec "FLOW-$C. devDebug 1.2.58: guest doors → the demo reader → + the demo member (wallet) → member only → guest"
  mark flow-$C
  dev37 app-dev-ns.apk fresh
  w34_cfg $([ $C = night ] && echo night || echo light)
  t_ok doors && doors37
  w33_signin r-$C no || log "FLOW-$C: reader sign-in FAILED"
  hub38; log "STATE reader $C: $(state38)"; oshot37 02-reader-hub; rchk reader-$C
  t_ok validity && validity38
  hint37 17-reader-hint
  home_qa37 reader 15-home-reader
  t_ok staff && staff37
  sec "FLOW-$C. adb install -r of the devstamp build (the member demo) over it — the reader stays"
  dev37 app-devstamp.apk keep
  if member_in38; then
    t_ok wallet && wallet38
    t_ok mini && { mini38 library; mini38 member; }
    t_ok card && card38
    [ -n "${2:-}" ] && t_ok font && font37 $2
    sec "MO-$C. Reader signed out (diary kept) → member only"
    if signout37 mo-$C; then hub38; log "STATE member only $C: $(state38)"; oshot37 06-member-only-hub; rchk monly-$C
      corners38 $C-member-only; tapqr38; mini38 member
    else log "MO-$C: the reader sign-out failed"; fi
    sec "MX-$C. Member sign-out → guest"
    member_out38 && { hub38; log "STATE after the member sign-out $C: $(state38)"; }
  fi
  a am force-stop $PKG
  log "FLOW-$C: $(since_fatal flow-$C)"
}

# ---------------------------------------------------------------- member card details (3, 4)
sensor38() {  # $1 — label, $2 — acceleration x:y:z, $3 — magnetic x:y:z: the emulator's sensors (console)
  local r
  r=$(timeout 10 adb emu sensor set acceleration $2 2>&1 | tr -d '\r' | tr '\n' ' '); r="$r / $(timeout 10 adb emu sensor set magnetic-field $3 2>&1 | tr -d '\r' | tr '\n' ' ')"
  sleep 2.5; log "SENSOR $1: acceleration $2, magnetic $3 → [$r]"
}
part_w38m() {
  local box sbox d
  helper_install
  anims 1; mark w30c; ime_init
  REC_HOW=emu; CFG37=card; OWN_DIR=member-card; OWN37="m02-years m03-sheen-a m03-sheen-b m04-qr-side m05-stamp-unpaid m06-stamp-struck m07-dues-unknown m08-hub-unpaid"
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  dev37 app-devstamp.apk fresh; w34_cfg light
  w33_signin m no || log "M: reader sign-in FAILED"
  sec "M1. The first member sign-in: the card screen right after it (the history stamps must NOT strike; the years stitch once)"
  MEMBER_BURST=m1-first-signin member_in38 || { log "M: member sign-in failed — the member-card checks are skipped"; w30_end; return; }
  MEMBER_BURST=""
  sbox=$(python3 $W38 bounds $OUT/ui-after-member-signin.xml content-desc '[0-9]{4}: ' 2>/dev/null)
  log "M1 right after the sign-in: stamps box [$sbox]; stamps $( [ -n "$sbox" ] && motion38 m1-first-signin "$sbox" || echo 'not on the screen'); whole screen $(motion38 m1-first-signin)"
  if open_mcard37; then
    sbox=$(python3 $W38 bounds $OUT/ui.xml content-desc '[0-9]{4}: ' 2>/dev/null)
    log "M1 years [$(grep -oE '(text|content-desc)="[^"]*(годин|розет)[^"]*"' $OUT/ui.xml | head -2 | cut -c1-200 | tr '\n' ' ')]; org [$(grep -oE '(text|content-desc)="[^"]*(yavorec|Васил Левски)[^"]*"' $OUT/ui.xml | head -2 | cut -c1-160 | tr '\n' ' ')]"
    oshot37 m02-years
    leave; open_mcard_b38 m1-second-open 10
    log "M1 second opening (nothing should stitch or strike again): $(motion38 m1-second-open); stamps $( [ -n "$sbox" ] && motion38 m1-second-open "$sbox")"
    leave
  fi
  sec "M2. The sheen with the tilt (emulator sensors over the console), two shots"
  if open_mcard37; then
    box=$(python3 $W38 cardbox $OUT/ui.xml $H 2>/dev/null); [ -n "$box" ] || box="0 $((H*12/100)) $W $((H*45/100))"
    log "SENSOR status: $(timeout 10 adb emu sensor status 2>&1 | tr -d '\r' | tr '\n' ' ' | cut -c1-300)"
    sensor38 a 0:9.81:0 0:30:-30; timeout 10 adb exec-out screencap -p > $OUT/sheen-a.png; oshot37 m03-sheen-a
    sensor38 b 4.5:7.5:4.5 20:20:-30; timeout 10 adb exec-out screencap -p > $OUT/sheen-b.png; oshot37 m03-sheen-b
    log "SHEEN card box [$box]: mean difference between the two tilts $(python3 $W38 diff $OUT/sheen-a.png $OUT/sheen-b.png $box 2>&1 | tail -1) (about 0 = the sheen did not move)"
    sensor38 rest 0:9.81:0 0:30:-30
    leave
  fi
  sec "M3. The flight Моето ↔ card (recording), leaving while the QR side shows, reopening"
  hub38; tap text '=Читалище' >/dev/null; sleep 2
  if bring_any 'Докосни за QR кода' 4; then
    an_rec flight-open 4 "a input tap $P_FOUND" ""
    dump; log "FLIGHT open → $(has 'Тихомир Демо Член' && echo 'card screen' || echo OTHER)"
    an_rec flight-back 4 "a input keyevent KEYCODE_BACK" ""
  fi
  if open_mcard37; then
    tap text '=Покажи QR кода' >/dev/null && sleep 2.5; oshot37 m04-qr-side
    an_rec flight-back-qr 4 "a input keyevent KEYCODE_BACK" ""
    dump; log "QR-LEAVE: back from the QR side → $(has 'text="(Начало|Home)"' && echo 'the tab root' || echo "$(texts 4 | cut -c1-100)")"
    open_mcard37 >/dev/null; log "QR-LEAVE reopened: QR side $(has 'QR КОД ЗА ПРОВЕРКА|QR код за проверка' && echo SHOWN || echo 'not shown (the face)')"; leave
  fi
  sec "M4. Opening from Home, the shortcut, the tile (no source for the flight)"
  open_mcard37 && { log "OPEN from Home QA → $(has 'Тихомир Демо Член' && echo 'card' || echo OTHER)"; leave; }
  a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link my/member-card >/dev/null 2>&1; sleep 3; dump
  log "OPEN from the shortcut intent → $(has 'Тихомир Демо Член' && echo 'card' || echo "OTHER: $(texts 4 | cut -c1-100)")"; leave
  if [ "$SDK" -ge 33 ]; then a cmd statusbar add-tile $PKG/$TILE37 >/dev/null 2>&1; sleep 1; a cmd statusbar click-tile $PKG/$TILE37 >/dev/null 2>&1; sleep 4; dump
    log "OPEN from the tile → $(has 'Тихомир Демо Член' && echo 'card' || echo "OTHER: $(texts 4 | cut -c1-100)")"; a cmd statusbar collapse >/dev/null 2>&1; leave; fi
  sec "M5. The paid stamp: the dues unpaid → paid between two visits; it strikes once"
  dflag on w37-unpaid
  if open_mcard37; then sleep 3; dump; log "M5 unpaid: stamps [$(grep -oE 'content-desc="[^"]*[0-9]{4}: [^"]*"' $OUT/ui.xml | head -1 | cut -c1-200)]"; oshot37 m05-stamp-unpaid; leave; fi
  hub38; log "M5 hub, dues unpaid: $(state38)"; oshot37 m08-hub-unpaid
  dflag off w37-unpaid
  leave; tab home >/dev/null; sleep 3
  bring_up '=Членска карта' 8 && { an_rec stamp-paid-first 5 "a input tap $P_FOUND" ""; leave; }
  leave; tab home >/dev/null; sleep 3
  bring_up '=Членска карта' 8 && { an_rec stamp-paid-again 5 "a input tap $P_FOUND" ""; leave; }
  dflag on w37-unpaid; open_mcard37 >/dev/null; sleep 2; leave; dflag off w37-unpaid
  if open_mcard_b38 m5-paid-first 12; then sbox=$(python3 $W38 bounds $OUT/ui.xml content-desc '[0-9]{4}: ' 2>/dev/null)
    log "M5 now paid: stamps [$(grep -oE 'content-desc="[^"]*[0-9]{4}: [^"]*"' $OUT/ui.xml | head -1 | cut -c1-200)]; stamps region on this visit (the strike expected): $( [ -n "$sbox" ] && motion38 m5-paid-first "$sbox")"
    oshot37 m06-stamp-struck; leave; fi
  if open_mcard_b38 m5-paid-again 10; then log "M5 the next visit (no strike expected): $( [ -n "$sbox" ] && motion38 m5-paid-again "$sbox")"; leave; fi
  hub38; log "M5 hub, dues paid: $(state38)"
  sec "M6. The dues unknown (the dues request answers 404): the member signs out and in again"
  member_out38; dflag on w38-nodues
  if member_in38; then hub38; log "M6 hub, dues unknown: $(state38)"; oshot37 m07-dues-unknown; fi
  dflag off w38-nodues
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^M[0-9]|^SENSOR|^SHEEN|^FLIGHT|^QR-LEAVE|^OPEN|^MEMBER-IN|^SAFETY|^SHOT owner' $SUM | cut -c1-420 > $OUT/m-summary.txt
  w30_end
}

# ---------------------------------------------------------------- press plates, pill, animations off, mini card, flick-as-tap
flicks38() {  # $1 — label: fast flicks at the top of „Моето“ from different heights; how many opened a screen
  local y i n=0 tot=0 per="" k
  for y in 20 28 36 44 52 60; do
    k=0
    for i in 1 2 3; do
      hub38
      a input swipe $((W/2)) $((H*y/100)) $((W/2)) $((H*95/100)) 150; sleep 2; dump; tot=$((tot + 1))
      if ! has 'text="(Начало|Home)"'; then k=$((k + 1)); n=$((n + 1)); log "(FLICK $1 from ${y}% #$i opened: $(texts 4 | cut -c1-120))"; back 1.5; fi
    done
    per="$per ${y}%:$k"
  done
  log "FLICK-AS-TAP $1: $n of $tot fast flicks at the top of „Моето“ opened a screen [per start height:$per]"
}
press38() {  # $1 — label: a long press on the quick action „Искам да прочета“ with shots during the press
  if bring_any '=Искам да прочета' 6; then
    local x=${P_FOUND% *} y=${P_FOUND#* }
    ( a input swipe $x $y $x $y 1800 & ); sleep 0.15; burst38 $1 6; sleep 2.5; dump
    log "PRESS $1 (plate „Искам да прочета“): $(motion38 $1 "$((x - W/5)) $((y - H/20)) $((x + W/5)) $((y + H/20))"); then $(has 'text="(Начало|Home)"' && echo 'still the hub' || echo "opened: $(texts 3 | cut -c1-80)")"
    leave
  else log "PRESS $1: no „Искам да прочета“ plate"; fi
}
drag38() {  # $1 — label: at the top, drags that START ON THE FRONT CARD (slow 500 ms, fast 150 ms) — do they open the
  # card? — and one swipe below the cards — does the page scroll?
  local box y d i n k per="" b0 b1
  for d in 500 150; do
    k=0
    for i in 1 2 3; do
      hub38; [ -n "${2:-}" ] && { tap text "=$2" >/dev/null; sleep 2; dump; }
      box=$(python3 $W38 cardbox $OUT/ui.xml $H 2>/dev/null); [ -n "$box" ] || { log "DRAG $1: no front card"; break; }
      y=$(( ($(echo $box | cut -d' ' -f2) + $(echo $box | cut -d' ' -f4)) / 2 ))
      a input swipe $((W/2)) $y $((W/2)) $((y + H*35/100)) $d; sleep 2; dump
      has 'text="(Начало|Home)"' || { k=$((k + 1)); log "(DRAG $1 ${d}ms #$i from the card @ y $y opened: $(texts 4 | cut -c1-120))"; back 1.5; }
    done
    per="$per ${d}ms:$k/3"
  done
  hub38; [ -n "${2:-}" ] && { tap text "=$2" >/dev/null; sleep 2; dump; }
  b0=$(python3 $W38 bounds $OUT/ui.xml text '^(Библиотека|Читалище|Докосни за QR кода|Изтича.*|Валидна.*)$' 2>/dev/null | cut -d' ' -f2)
  a input swipe $((W/2)) $((H*80/100)) $((W/2)) $((H*40/100)) 450; sleep 1.5; dump
  b1=$(python3 $W38 bounds $OUT/ui.xml text '^(Библиотека|Читалище|Докосни за QR кода|Изтича.*|Валидна.*)$' 2>/dev/null | cut -d' ' -f2)
  shot m38/$CFG37/drag-$1-after-scroll >/dev/null
  log "DRAG $1: drags starting on the front card that opened it [$per ]; a swipe 80→40 % below the cards moved the page: marker y ${b0:-?} → ${b1:-gone}"
}
part_w38p() {
  local p
  helper_install
  anims 1; mark w30c; ime_init
  CFG37=press; OWN_DIR=""
  [ -f app-devstamp.apk ] && [ -f app-dev-base.apk ] || { log "dev apks missing"; w30_end; return; }
  sec "P1. Flick-as-tap at the top of „Моето“ (reader signed in): 1.2.57 (dev base) against 1.2.58"
  dev37 app-dev-base.apk fresh; w34_cfg light; w33_signin p57 no; t_ok flick57 && flicks38 1.2.57
  dev37 app-devstamp.apk fresh; w34_cfg light; w33_signin p58 no; t_ok flick58 && flicks38 1.2.58
  sec "P2. The press plates morph on press; the sliding pill of the switch (animations on)"
  member_in38 || log "P2: member sign-in failed"
  hub38; press38 p2-press
  hub38; [ "$(seg37)" = centre ] && { tap text '=Библиотека' >/dev/null; sleep 2; }
  dump; p=$(xy text '=Читалище'); [ -n "$p" ] && { a input tap $p; burst38 p2-pill 6; sleep 1; log "PILL to „Читалище“ (animations on): $(motion38 p2-pill); now $(seg37)"; }
  sec "P3. Animations off (animator scale 0): the pill, the plate, the card"
  anims 0; sleep 1
  hub38; dump; p=$(xy text '=Библиотека'); [ -n "$p" ] && { a input tap $p; burst38 p3-pill-off 5; log "PILL to „Библиотека“ (animations off): $(motion38 p3-pill-off); now $(seg37)"; }
  hub38; press38 p3-press-off
  open_mcard37 && { log "CARD with animations off: $(has 'Тихомир Демо Член' && echo shown || echo NOT)"; tap text '=Покажи QR кода' >/dev/null; sleep 1.5; dump; log "QR with animations off: $(has 'QR КОД ЗА ПРОВЕРКА|QR код за проверка' && echo shown || echo NOT)"; leave; }
  anims 1
  sec "P4. The mini card (both cards): library front and member front"
  CFG37=mini; t_ok mini && { mini38 library; mini38 member; }
  sec "P5. Drags that start on the front card at the top (library front, member front) — do they open it; does the page scroll"
  CFG37=drag; t_ok drag && { drag38 both-library Библиотека; drag38 both-centre Читалище; }
  t_ok drag && signout37 p5 && drag38 member-only
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^FLICK|^PRESS|^PILL|^CARD|^QR|^MINI|^MEMBER-IN|^SAFETY|^LOGIN' $SUM | cut -c1-420 > $OUT/p-summary.txt
  w30_end
}

# ---------------------------------------------------------------- the widget „Моята карта“
wadd38() {  # Settings › „Добави „Моята карта““ → the launcher's pin dialog → 0 when bound
  local n
  if open_settings && settings_find 'Добави „Моята карта“|Моята карта'; then
    shot m38/widget/settings-row >/dev/null; log "WIDGET Settings row: [$(grep -oE 'text="[^"]*Моята карта[^"]*"' $OUT/ui.xml | head -2 | tr '\n' ' ')]"
    tap text 'Добави „Моята карта“|Моята карта' --maxy $((H*95/100)) >/dev/null; pin_dialog mycard
  fi
  go_home 3; n=$(wcount add)
  if [ "$n" -lt 1 ]; then log "WIDGET: not bound by the pin — the launcher's widget picker"; LABEL_W='Моята карта'; widget_add mycard; n=$(wcount add2); fi
  log "WIDGET bound: $n (ids $(wids)); options $(wopts add)"
  [ "$n" -ge 1 ]
}
WPAGE=0
whome38() {  # the home screen page that holds the widget (run 2: the pin put it on another page) — $1 ignored
  local i; go_home 2; go_home 1.5
  for i in $(seq 1 $WPAGE); do a input swipe $((W*85/100)) $((H/2)) $((W*15/100)) $((H/2)) 300; sleep 1.5; done
}
wfind38() {  # which home page shows the widget → WPAGE
  local n
  for n in 0 1 2 3; do WPAGE=$n; whome38; dump
    if grep -qE 'resource-id="org\.chyavorec\.app(\.dev)?:id/widget' $OUT/ui.xml; then
      WNS=$(grep -oE 'resource-id="org\.chyavorec\.app(\.dev)?:id/widget' $OUT/ui.xml | head -1 | sed -E 's/resource-id="//; s/:id\/widget//')
      log "WIDGET found on home page $n (resource namespace $WNS)"; return 0; fi
  done
  WPAGE=0; log "WIDGET not found on home pages 0–3"; shot m38/widget/not-found >/dev/null; return 1
}
wpicker38() {  # the launcher's widget picker: our app's row → the preview labelled „My card / Моята карта“ → dragged to page 0
  local i hp hy p
  go_home 2; go_home 2; dims
  lpress $((W/2)) $((H*45/100)) 1500; sleep 2; dump
  tap text '=Widgets|=Приспособления|=Уиджети|=Миниприложения' >/dev/null || { log "WIDGET picker: no „Widgets“ in the menu: $(texts 6 | cut -c1-160)"; go_home; return 1; }
  sleep 3
  for i in $(seq 1 14); do dump; hp=$(xy text 'Chitalishte Yavorets \(dev\)|Читалище Яворец \(dev\)'); [ -n "$hp" ] && break; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 500; sleep 1.2; done
  [ -n "$hp" ] || { log "WIDGET picker: our app not in the list"; shot m38/widget/picker-list >/dev/null; go_home; return 1; }
  a input tap $hp; sleep 2.5
  for i in 1 2 3 4 5 6; do dump; p=$(xy text '=My card|=Моята карта'); [ -n "$p" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1.2; done
  shot m38/widget/picker-app >/dev/null
  [ -n "$p" ] || { log "WIDGET picker: no „My card“ preview: $(texts 12 | cut -c1-200)"; go_home; return 1; }
  hy=${p#* }
  log "WIDGET picker: „My card“ label @ $p — dragging the preview above it"
  mdrag ${p% *} $((hy - 140)) $((W/2)) $((H*30/100))
  sleep 3; dump; log "WIDGET after the drag: fg $(fg); $(texts 6 | cut -c1-160)"
  go_home 2
}
wshot38() {  # $1 — name, [$2 — dark]: the home screen with the widget, light (+ dark)
  local d=m38/widget; [ -n "$OWN_DIR" ] && d=owner/$OWN_DIR
  whome38; sleep 1; log "WIDGET $1 light: $(wstate)"; shot $d/$1 >/dev/null
  if [ "${2:-}" = dark ]; then a cmd uimode night yes; sleep 5; whome38; sleep 2; log "WIDGET $1 dark: $(wstate)"; shot $d/$1-dark >/dev/null; a cmd uimode night no; sleep 4; whome38; fi
}
wtap38() {  # $1 — which card (1 | 2 | guest), $2 — label: tap → which screen
  local p=""
  whome38; sleep 1; dump
  case $1 in
    guest) p=$(xy text 'Към „Моето“|Добави картата'); [ -n "$p" ] || p=$(python3 $H_/find.py $OUT/ui.xml --widget-bounds $WNS | awk '{print int(($1+$3)/2), int(($2+$4)/2)}');;
    *) p=$(xy --all resource-id "=$WNS:id/widget_card" | sed -n ${1}p);;
  esac
  [ -n "$p" ] || { log "WIDGET tap $2: nothing to tap (card $1)"; return 1; }
  a input tap $p; sleep 4; dump
  log "WIDGET tap $2 (card $1 @ $p) → fg $(fg); $(has 'Тихомир Демо Член' && echo 'MEMBER CARD' || true) $(has 'Читателски № DEMO|DEMO-0001' && echo 'READER CARD' || true) $(has 'Чета в библиотеката|Член съм на читалището' && echo 'МОЕТО (doors)' || true); $(texts 5 | cut -c1-160)"
  shot m38/widget/tap-$2 >/dev/null
  go_home 2
}
part_w38w() {
  local wb
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  CFG37=widget; OWN37=""; OWN_DIR=$([ "$SDK" -ge 34 ] && echo widget-36 || echo widget-26); WNS=org.chyavorec.app
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  dev37 app-devstamp.apk fresh; w34_cfg light
  sec "WG1. Add „Моята карта“ from Settings"
  wadd38 || { log "WIDGET: not added — the widget checks are skipped"; w30_end; return; }
  wfind38 || { log "WIDGET: the pinned copy is not on a home page — adding one from the launcher's picker"; wpicker38; wcount picker >/dev/null; log "WIDGET bound now: $(wids)"; wfind38; }
  dump; wb=$(xy --widget-bounds $WNS); log "WIDGET default bounds [$wb]"
  CW=""; if [ -n "$wb" ]; then read WL WT WR WB <<< "$wb"; CW=$(( (WR - WL) / 4 )); CH=$(( WB - WT )); K=w38; fi
  sec "WG2. Guest"; wshot38 w1-guest dark; wtap38 guest guest
  sec "WG3. Library only (the demo reader)"; w33_signin wg no; go_home 3; sleep 3; wshot38 w2-library dark; wtap38 1 library
  sec "WG4. Both (+ the demo member)"
  if member_in38; then go_home 3; sleep 3; wshot38 w3-both dark; wtap38 1 both-first; wtap38 2 both-second
    sec "WG5. Sizes: small 2×1, large 4×2"
    [ -n "$CW" ] && { wresize 2 1 small && wshot38 w4-both-small dark; wresize 4 2 large && wshot38 w5-both-large dark; wresize 4 1 back && wshot38 w6-both-back; }
    sec "WG6. Member only (the reader signed out)"; signout37 wg && { go_home 3; sleep 3; wshot38 w7-member dark; wtap38 1 member; }
    sec "WG7. Signed out everywhere → the widget clears"; member_out38; go_home 3; sleep 3; wshot38 w8-guest-again
  fi
  a am force-stop $PKG; sleep 2; whome38; log "WIDGET after force-stop: $(wstate)"
  use_pkg org.chyavorec.app
  grep -E '^WIDGET|^PIN|^MEMBER-IN|^SAFETY|^LOGIN|^SIGNOUT|^RESIZE' $SUM | cut -c1-420 > $OUT/w-summary.txt
  w30_end
}


# ---------------------------------------------------------------- widget helpers of run.sh with the resource namespace
# (run 1: the dev build's RemoteViews carry the namespace org.chyavorec.app, not the applicationId …app.dev)
wstate() {  # уиджетът на началния екран (след dump)
  dump || { echo "(ui dump failed)"; return; }
  echo "views from ${WNS:-$PKG}: $(grep -c "resource-id=\"${WNS:-$PKG}:id/" $OUT/ui.xml) [ids: $(grep -oE "resource-id=\"${WNS:-$PKG}:id/[a-zA-Z0-9_]+\"" $OUT/ui.xml | sed -E 's/.*:id\///; s/"//' | sort -u | tr '\n' ' ' | cut -c1-200)]; bounds [$(xy --widget-bounds ${WNS:-$PKG})]; texts: $(python3 $H_/find.py $OUT/ui.xml --widget-texts ${WNS:-$PKG} | tr '\n' '|' | cut -c1-300); error text: $(grep -oE 'text="[^"]*(load widget|loading widget|add widget|Unable to load|не може да се зареди)[^"]*"' $OUT/ui.xml | head -1)"
}
wresize() {  # $1 — колони, $2 — редове, $3 — етикет
  local cols=$1 rows=$2 wb l t r b cx cy tx ty
  whome38 3; dump; wb=$(xy --widget-bounds ${WNS:-$PKG})
  [ -n "$wb" ] || { log "RESIZE $3: widget not on screen"; return 1; }
  read l t r b <<< "$wb"; cx=$(( (l + r) / 2 )); cy=$(( (t + b) / 2 ))
  tx=$(( WL + CW * cols - CW / 5 )); ty=$(( WT + CH * rows - CH / 5 ))
  if [ $(( r - tx )) -gt 20 ] || [ $(( tx - r )) -gt $(( CW / 2 )) ]; then
    lpress $cx $cy 1200; sleep 2; dump; shot widget/$K-resize-$3-frame
    a input draganddrop $((r - 6)) $cy $tx $cy 1500 2>&1 | head -2; sleep 2; whome38 3; whome38 2
    dump; wb=$(xy --widget-bounds ${WNS:-$PKG}); read l t r b <<< "$wb"; cx=$(( (l + r) / 2 ))
  fi
  if [ $(( b - ty )) -gt 20 ] || [ $(( ty - b )) -gt $(( CH / 2 )) ]; then
    lpress $cx $(( (t + b) / 2 )) 1200; sleep 2
    a input draganddrop $cx $((b - 6)) $cx $ty 1500 2>&1 | head -2; sleep 2; whome38 3; whome38 2
  fi
  wcount $K-$3 >/dev/null
  dump; log "RESIZE $3 (${cols}x${rows}): bounds [$(xy --widget-bounds ${WNS:-$PKG})] options $(wopts $K-$3)"
}

# ---------------------------------------------------------------- phones, tablet, upgrade, cold start
part_w38f() {  # w38l / w38n / w38a
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  REC_HOW=emu; OWN37=$OWN38
  case $PART in
    w38l*) ROTCHK=1; rel37; ROTCHK=0; OWN_DIR=phone-light; flow38 light;;
    w38n*) OWN_DIR=phone-night; flow38 night 2.0;;
    w38a*) ROTCHK=1; rel37; flow38 rot 2.0; ROTCHK=0;;
  esac
  OWN_DIR=""; a settings put system font_scale 1.0
  use_pkg org.chyavorec.app
  grep -E '^STATE|^DOOR|^STAFF|^VERIFY|^MEMBER-IN|^WALLET|^CORNERS|^MINI|^TAP-FOR-QR|^VALIDITY|^RENEW|^HOME QA|^CARD|^HINT|^SAFETY|^LOGIN|^SIGNOUT|^SHOT owner|^[A-Z]+-[a-z0-9]+: FATAL' $SUM | cut -c1-420 > $OUT/m-summary.txt
  w30_end
}
part_w38t() {
  helper_install
  anims 1; mark w30c; ime_init
  REC_HOW=emu
  sec "T0. Tablet 1600x2560 px at density 320, portrait; every screen also turned to landscape and back"
  a wm size 1600x2560; a wm density 320; sleep 4; rot 0; sleep 3; dims; ROTCHK=1
  OWN_DIR=tablet; OWN38="01-guest-doors 02-reader-hub 02b-reader-validity 04-wallet-library-front 05-wallet-centre-front 06-member-only-hub 07-mini-card-library 09-member-card-face 11-settings-staff"
  flow38 tablet
  ROTCHK=0; OWN_DIR=""; rot 0; a wm size reset; a wm density reset; sleep 3; dims
  use_pkg org.chyavorec.app
  grep -E '^STATE|^DOOR|^WALLET|^CORNERS|^MINI|^CARD|^SAFETY|^MEMBER-IN|^SIGNOUT|^LOGIN|^SHOT owner' $SUM | cut -c1-420 > $OUT/m-summary.txt
  w30_end
}
part_w38u() {
  local r s
  helper_install
  anims 1; mark w30c; ime_init
  sec "U0. Release 1.2.57 ($(cut -c1-90 apk-base-ref.txt)), guest: a bell, palette Шевица"
  inst app-base.apk base apk-base-ref.txt || { w30_end; return; }
  CAND=1.2.57; w30_cfg base; DENS=$(dens)
  launch >/dev/null; sleep 8; dismiss; ready; dims; warmup
  bell_set "$T_SIL" u-bell; leave
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.57: $(pal_info)"; leave; fi
  a am force-stop $PKG; sleep 2
  sec "U1. adb install -r of the 1.2.58 release: „Моето“ as a guest, bell, palette"
  mark upd-first
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt); w30_cfg upgraded; CFG37=upgraded; OWN_DIR=""
  launch >/dev/null; sleep 10; wn36 u-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub38; log "UPGRADE release state: $(state38)"; oshot37 upgraded-guest
  ev_open "$T_SIL" && { s=$(bell_state); log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if pal_picker; then log "UPGRADE palette: $(pal_info) (expected Шевица)"; leave; fi
  log "UPGRADE (release): $(since_fatal upd-first)"
  [ -f app-dev-base.apk ] && [ -f app-devstamp.apk ] || { log "dev apks missing"; w30_end; return; }
  sec "D1. devDebug 1.2.57 (member demo): the demo reader + the demo member, a bell, palette Шевица, a goal (52)"
  dev37 app-dev-base.apk fresh
  CAND=1.2.57-dev; w30_cfg dev-base; DENS=$(dens); CFG37=dev-base
  w33_signin base no || log "D1: reader sign-in FAILED"
  member_in38 apk-dev-base-ref.txt || log "D1: member sign-in FAILED"
  bell_set "$T_SIL" d-bell; leave
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.57: $(pal_info)"; leave; fi
  hub38
  if bring_any 'Постави цел' 30; then
    a input tap $P_FOUND; sleep 2.5; tap text 'по една на седмица' >/dev/null; sleep 1
    sbtn '=Запази целта' && { a input tap $P_FOUND; sleep 2.5; }
  fi
  hub38; log "D1 state: $(state38)"; oshot37 hub-1.2.57
  a am force-stop $PKG; sleep 2
  sec "D2. adb install -r of the 1.2.58 devDebug: both still signed in, the right state, goal / bell / palette kept"
  mark dupd
  r=$(timeout 180 adb install -r app-devstamp.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f2 apk-devstamp-ref.txt 2>/dev/null)-dev; w30_cfg dev-upgraded; CFG37=dev-upgraded
  launch >/dev/null; sleep 10; wn36 d-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub38; log "D2 state: $(state38)"; oshot37 upgraded-hub-top
  log "D2 Моето: reader $(has 'Тихомир Демо Читател' && echo 'still SIGNED IN' || echo 'NOT signed in'); wallet switch $(seg37)"
  open_mcard37 && { log "D2 member card: $(has 'Тихомир Демо Член' && echo shown || echo NOT)"; leave; }
  hub38; bring_any 'Цел за|Постави цел' 30 && log "D2 goal: $(grep -oE 'text="(Постави цел|Цел за [0-9]+|52[^"]*|Започва на 1 януари[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"
  ev_open "$T_SIL" && { s=$(bell_state); log "D3 bell Силивистри: $s (expected SET)"; }; leave
  if pal_picker; then log "D3 palette: $(pal_info) (expected Шевица)"; leave; fi
  log "DEV UPGRADE: $(since_fatal dupd)"
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^UPGRADE|^D[123]|^DEV UPGRADE|^LOGIN|^PALETTE|^MEMBER-IN|^SAFETY' $SUM | cut -c1-420 > $OUT/u-summary.txt
  w30_end
}
scroll38() {  # $1 — base | new: the hub with the demo reader, scrolling past the cards (the mini card) → gfxinfo
  local L=$1 apk i
  case $L in base) apk=app-dev-base.apk;; *) apk=app-dev-ns.apk;; esac
  sec "C-scroll-$L. Scrolling „Моето“ past the cards (the mini card) — frames"
  dev37 $apk fresh; w33_signin s-$L no
  for i in 1 2 3; do
    hub38; a dumpsys gfxinfo $PKG reset >/dev/null 2>&1
    a input swipe $((W/2)) $((H*80/100)) $((W/2)) $((H*30/100)) 400; sleep 1; a input swipe $((W/2)) $((H*80/100)) $((W/2)) $((H*30/100)) 400; sleep 1
    a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*80/100)) 400; sleep 1; a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*80/100)) 400; sleep 1.5
    a dumpsys gfxinfo $PKG > $OUT/gfx-scroll-$L-$i.txt 2>/dev/null
    log "SCROLL $L #$i: $(python3 $W34 jank $OUT/gfx-scroll-$L-$i.txt)"
  done
  a am force-stop $PKG; use_pkg org.chyavorec.app
}
part_w38c() {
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
  for L in base new; do t_ok "scroll $L" && scroll38 $L; done
  grep -h '^START \|^MYOPEN \|^SCROLL ' $SUM | cut -c1-240 > $OUT/cs-summary.txt
  w30_end
}

# ---------------------------------------------------------------- run 7: the widget with an ASSERTED reader sign-in
appfront38() {  # the app in the foreground with „Моето“ in the dump (up to 60 s) → 0
  local i
  for i in 1 2 3 4 5 6; do
    launch >/dev/null; sleep 6; dismiss; ready >/dev/null; tab my >/dev/null; sleep 3; dump
    fg | grep -q "$PKG/" && has 'text="Моето"' && return 0
    log "(appfront38: not yet — fg $(fg))"
  done
  return 1
}
reader_in38() {  # the demo reader signs in, asserted in the hub (one retry) → 0
  local k
  for k in 1 2; do
    appfront38 || { log "READER-IN $k: the app did not come to the foreground with „Моето“"; continue; }
    w33_signin v$k no >/dev/null
    hub38; if has 'Тихомир Демо Читател'; then log "READER-IN asserted (attempt $k): the hub shows „Тихомир Демо Читател“"; return 0; fi
    log "READER-IN attempt $k: the hub does NOT show the demo reader: $(texts 8 | cut -c1-200)"
  done
  return 1
}
wsee38() {  # $1 — state name: the widget page, its texts, one shot (+ dark when $2 = dark)
  local d=owner/widget-verified
  whome38; sleep 2; log "WIDGET $1: $(wstate)"; shot $d/$1 >/dev/null
  if [ "${2:-}" = dark ]; then a cmd uimode night yes; sleep 5; whome38; sleep 2; log "WIDGET $1 dark: $(wstate)"; shot $d/$1-dark >/dev/null; a cmd uimode night no; sleep 4; whome38; fi
}
unlock_switch38() {  # $1 — on | off: Settings › „Искай отключване за личните екрани“ (device PIN 1234 while on)
  [ $1 = on ] && log "set-pin: $(a locksettings set-pin 1234 2>&1 | tr -d '\r' | head -1)"
  appfront38 >/dev/null
  if open_privacy; then
    log "UNLOCK switch before ($1): $(python3 $W16 switch $OUT/ui.xml "$L_REQ")"
    tap text "$L_REQ" >/dev/null; sleep 3; dump
    has "$RX_PROMPT" && enter_pin; sleep 2; dump
    log "UNLOCK switch after ($1): $(python3 $W16 switch $OUT/ui.xml "$L_REQ"); fg $(fg)"
  fi
  leave
  [ $1 = off ] && log "clear pin: $(a locksettings clear --old 1234 2>&1 | tr -d '\r' | head -1)"
}
part_w38v() {
  local wb
  helper_install
  anims 1; mark w30c; ime_init
  CFG37=widgetv; OWN37=""; OWN_DIR=""; WNS=org.chyavorec.app.dev
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  dev37 app-devstamp.apk fresh; w34_cfg light
  sec "V1. Pin „Моята карта“ (Settings), find its page; then the demo reader — sign-in ASSERTED in the hub"
  wadd38 || { log "WIDGET: not added"; w30_end; return; }
  wfind38 || { log "WIDGET: not on a home page — stop"; w30_end; return; }
  wb=$(xy --widget-bounds $WNS); CW=""; if [ -n "$wb" ]; then read WL WT WR WB <<< "$wb"; CW=$(( (WR - WL) / 4 )); CH=$(( WB - WT )); K=w38v; fi
  wsee38 v0-guest
  if ! reader_in38; then log "HARNESS FAILURE: the demo reader could not be signed in — the widget states are NOT reported"; w30_end; return; fi
  sec "V2. Library only: the library card with the due line; a tap → the barcode"
  wsee38 v1-library dark; wtap38 1 library
  [ -n "$CW" ] && { wresize 4 2 lib-large && wsee38 v1b-library-4x2 dark; wresize 4 1 lib-back; }
  sec "V3. + the demo member: both cards; a tap on each; 2×1 and 4×2, light and dark"
  if member_in38; then
    appfront38 >/dev/null; hub38; log "BOTH asserted: reader $(has 'Тихомир Демо Читател' && echo yes || echo NO); switch $(seg37)"
    wsee38 v2-both dark; wtap38 1 both-first; wtap38 2 both-second
    [ -n "$CW" ] && { wresize 2 1 small && wsee38 v3-both-2x1 dark; wresize 4 2 large && wsee38 v4-both-4x2 dark; wresize 4 1 back && wsee38 v5-both-4x1; }
  else log "V3: the member sign-in failed"; fi
  sec "V4. „Искай отключване за личните екрани“ on: no due date on the widget; then off"
  unlock_switch38 on; wsee38 v6-locked; unlock_switch38 off; wsee38 v7-unlocked
  sec "V5. Reader „Изход“: the due date goes, the member card stays"
  appfront38 >/dev/null
  if signout37 v5; then wsee38 v8-member-only; else log "V5: the reader sign-out failed"; fi
  use_pkg org.chyavorec.app
  grep -E '^WIDGET|^READER-IN|^BOTH|^UNLOCK|^MEMBER-IN|^SAFETY|^LOGIN|^SIGNOUT|^RESIZE|^HARNESS|^V[0-9]' $SUM | cut -c1-420 > $OUT/v-summary.txt
  w30_end
}

part_w38c_all() {
  case "$W38C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w38l*|w38n*|w38a*) part_w38f;;
    w38t*) part_w38t;;
    w38m*) part_w38m;;
    w38p*) part_w38p;;
    w38w*) part_w38w;;
    w38v*) part_w38v;;
    w38u*) part_w38u;;
    w38c*) part_w38c;;
  esac
  return 0
}
