# TEMPORARY (debug/w30-check; results in emulator-results/v156check): emulator check of the 1.2.56 candidate 04919c9b
# (wave36/integ) against the 1.2.55 candidate 22b505eb (wave35/integ). New in 1.2.56: member card stage 2 merged into
# the new hub — the CHM2 QR code and the offline pass on the member card screen, the new screen „Проверка на членска
# карта“ (Routes.MEMBER_VERIFY, deep link chyavorec://app/my/member-verify; staff sign in with a 16-character code), a
# third row „Проверка на членска карта“ in the „Членство“ group of „Моето“, privacy text additions.
# Loaded by run.sh after w35c.sh; uses its helpers (hub_open, bring_up, rchk, w33_signin, w34_cfg …).
# Builds: app.apk = 1.2.56 prodRelease (2001600), app-base.apk = 1.2.55 prodRelease (2001500), app-dev-ns.apk /
# app-dev-base.apk = devDebug 1.2.56 / 1.2.55 with w35-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир).
# Parts (names ending in 26 — API 26, in 36x — API 36):
#   w36a_26 / w36a_36x — A + E: the „Членство“ rows on the release build (guest; rotation; font 2.0) and on devDebug
#       with the demo reader (light — owner set on API 36, rotation, Нощ — owner set), the verify screen signed out,
#       two wrong codes (far shorter than 16 characters: the app's own check stops them, nothing is sent), the deep link
#   w36u_36x — B: release upgrade 1.2.55 → 1.2.56 with guest data; devDebug upgrade with the demo reader signed in
#   w36c_36x — C: cold start 1.2.55 against 1.2.56 (4 rounds: 10 + 10 per build and mode)
# HARD RULES kept here: no member sign-in (the member card screen is only looked at), no verifier code that the app
# would send (every typed code is checked below to be shorter than 16 letters/digits), no holds / renewals / e-mail /
# join.
W36C_PARTS=" w36a_26 w36a_36x w36u_36x w36c_36x "
W20_PARTS="$W20_PARTS $W36C_PARTS"
VERIFY_LINK=chyavorec://app/my/member-verify
RX_GROUP='text="(Членство|Моето членство|Членство в библиотеката|Библиотеката · [^"]*|Членска карта|Читалището · [^"]*|Проверка на членска карта|За служители — вход с код|Сканиране на QR кода на член)"'

oshot() {  # $1 — name: a full screenshot → shots/owner/$OWN_DIR/$1 (when OWN_DIR is set) or shots/m36/$CFG36/$1
  local d
  if [ -n "$OWN_DIR" ]; then d=owner/$OWN_DIR; else d=m36/$CFG36; fi
  shot $d/$1 >/dev/null
  dump; log "SHOT $d/$1: $(texts 12 | cut -c1-330)"
}
code_safe() {  # $1 — a code to type: 0 only when it has far fewer than the 16 letters/digits the app would send
  local n; n=$(printf '%s' "$1" | tr 'a-z' 'A-Z' | tr -cd 'A-Z0-9' | wc -c | tr -d ' ')
  [ "$n" -lt 10 ]
}
verify_screen() {  # $1 — config: the verify screen (signed out) is open: look, then two wrong codes (local check only)
  local C=$1 f b code i n=0
  dump
  log "VERIFY $C signed out: title $(has 'text="Проверка на членска карта"' && echo SHOWN || echo ABSENT); code fields $(xy --all class EditText | wc -l); intro $(has 'За служителите на читалището' && echo SHOWN || echo ABSENT); scan button $(has 'Сканиране на QR код' && echo 'SHOWN (unexpected when signed out)' || echo absent); $(texts 10 | cut -c1-300)"
  oshot 02-verify-signed-out; rchk verify-$C
  [ "${VER_WRONG:-1}" = 1 ] || return 0
  for code in AB12 abc-123; do
    code_safe "$code" || { log "SAFETY: '$code' is too long — not typed"; return 1; }
    n=$((n + 1))
    dump; f=$(xy --all class EditText | sed -n 1p)
    [ -n "$f" ] || { log "VERIFY $C: the code field not found"; return 1; }
    a input tap $f; sleep 1; a input keyevent KEYCODE_MOVE_END; for i in 1 2 3 4 5 6 7 8 9 10 11 12; do a input keyevent KEYCODE_DEL; done
    a input text "$code"; sleep 1; hide_ime; sleep 1
    dump; b=$(xy text '=Вход|=Sign in' --last)
    [ -n "$b" ] || { log "VERIFY $C: no „Вход“ button: $(texts 10 | cut -c1-200)"; return 1; }
    a input tap $b; sleep 3; dump
    log "VERIFY $C wrong code #$n ('$code', $(printf '%s' "$code" | tr 'a-z' 'A-Z' | tr -cd 'A-Z0-9' | wc -c | tr -d ' ') of 16): the local format message $(has 'Кодът е от 16 знака' && echo 'SHOWN (expected — nothing sent)' || echo ABSENT); „Грешен код“ $(has 'Грешен код за проверка' && echo 'SHOWN (a request was made!)' || echo no); offline/unavailable $(has 'Няма интернет връзка|Проверката още не е включена' && echo 'SHOWN (a request was made!)' || echo no); $(texts 12 | cut -c1-260)"
    [ $n = 1 ] && oshot 03-verify-wrong-code
  done
}
m36_rows() {  # $1 — config label: the „Членство“ group and each of its rows (looked at only — nothing submitted but the wrong codes)
  local C=$1
  CFG36=$C
  sec "M-$C. „Моето“ › „Членство“: the three rows; the verify screen signed out$([ "${VER_WRONG:-1}" = 1 ] && echo ' + two wrong codes (local check)'); the member card sign-in screen; the library membership ($(cfg_desc))"
  mark m-$C
  hub_open
  if bring_up '=Проверка на членска карта' 18; then
    log "GROUP $C: $(grep -oE "$RX_GROUP" $OUT/ui.xml | tr '\n' ' ')"
    oshot 01-membership-group; rchk group-$C
  else log "GROUP $C: no „Проверка на членска карта“ row: $(texts 20 | cut -c1-300)"; fi
  hub_open
  if bring_up 'Библиотеката · ' 18; then
    a input tap $P_FOUND; sleep 3; dump; log "ROW library $C → $(texts 6 | cut -c1-200)"
    oshot 05-library-membership; rchk lib-$C; back 2
  fi
  hub_open
  if bring_up 'Читалището · ' 18; then
    a input tap $P_FOUND; sleep 3.5; dump
    log "ROW member card $C → heading $(has 'Електронна членска карта' && echo SHOWN || echo ABSENT); fields $(xy --all class EditText | wc -l); $(texts 8 | cut -c1-240)"
    oshot 04-member-signin; rchk msign-$C; back 2
  fi
  hub_open
  if bring_up '=Проверка на членска карта' 18; then
    a input tap $P_FOUND; sleep 3.5; verify_screen $C; hide_ime; back 2
  fi
  leave
  log "M-$C: $(since_fatal m-$C)"
}
deep_verify() {  # $1 — label: the deep link to the verify screen, cold and warm
  local L=$1
  sec "L-$L. The deep link $VERIFY_LINK (cold, then warm)"
  mark dl-$L
  a am force-stop $PKG; sleep 2
  link "$VERIFY_LINK"; sleep 6; dump
  log "DEEPLINK $L cold → front $(infront); verify screen $(has 'Код за проверка' && echo SHOWN || echo ABSENT); $(texts 6 | cut -c1-200)"
  CFG36=link-$L; OWN_DIR_SAVE=$OWN_DIR; OWN_DIR=""; oshot verify-deeplink-cold; OWN_DIR=$OWN_DIR_SAVE
  back 2; leave; tab home >/dev/null; sleep 2
  link "$VERIFY_LINK"; sleep 4; dump
  log "DEEPLINK $L warm → verify screen $(has 'Код за проверка' && echo SHOWN || echo ABSENT); $(texts 6 | cut -c1-200)"
  back 2; leave
  log "DEEPLINK $L: $(since_fatal dl-$L)"
}
font36() {  # $1 — scale, $2 — label
  a settings put system font_scale $1; sleep 2; ft_app_restart
  VER_WRONG=0 m36_rows $2
  a settings put system font_scale 1.0; sleep 2; ft_app_restart
}
dev36_install() {  # $1 — apk: devDebug with the demo data path (org.chyavorec.app.dev)
  use_pkg $DEVSTAMP_PKG
  a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r $1 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  log "installed $1: $(ver)"
  ft_app_restart; warmup
}

# ---------------------------------------------------------------- A + E: the „Членство“ rows
part_w36a() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  OWN_DIR=""
  sec "A0. Release build ($CAND), guest: the „Членство“ rows with rotation; font 2.0; the deep link"
  w30_cfg rel; DENS=$(dens)
  ROTCHK=1; m36_rows rel-guest; ROTCHK=0
  t_ok font && font36 2.0 rel-font2
  t_ok link && deep_verify rel
  [ -f app-dev-ns.apk ] || { log "app-dev-ns.apk MISSING"; w30_end; return; }
  sec "A1. devDebug 1.2.56 with the demo reader signed in: light (owner set on API 36), rotation, Нощ (owner set on API 36), font 2.0"
  dev36_install app-dev-ns.apk
  CAND="$(cut -d' ' -f2 apk-dev-ns-ref.txt 2>/dev/null)-dev"
  w34_cfg light
  w33_signin a no || log "A1: demo sign-in FAILED"
  [ "$SDK" -ge 34 ] && OWN_DIR=phone-light
  m36_rows light
  OWN_DIR=""
  t_ok rot && { ROTCHK=1; VER_WRONG=0 m36_rows rot; ROTCHK=0; }
  t_ok night && { w34_cfg night; [ "$SDK" -ge 34 ] && OWN_DIR=phone-night; m36_rows night; OWN_DIR=""; w34_cfg light; }
  t_ok font && font36 2.0 dev-font2
  t_ok link && deep_verify dev
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^GROUP|^ROW|^VERIFY|^DEEPLINK|^SHOT owner|^M-|^SAFETY|^LOGIN' $SUM | cut -c1-420 > $OUT/m-summary.txt
  w30_end
}

# ---------------------------------------------------------------- B: upgrade 1.2.55 → 1.2.56
part_w36u() {
  local r s p
  helper_install
  anims 1; mark w30c; ime_init
  sec "U0. Release 1.2.55 ($(cut -c1-90 apk-base-ref.txt)), guest: a bell, want list ×2, palette Шевица"
  inst app-base.apk base apk-base-ref.txt || { w30_end; return; }
  CAND=1.2.55; w30_cfg base; DENS=$(dens)
  launch >/dev/null; sleep 8; dismiss; ready; dims; warmup
  bell_set "$T_SIL" u-bell; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added"; want_add "$BOOK_GRP" && log "WANT: $INV_GRP added"
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.55: $(pal_info)"; leave; fi
  a am force-stop $PKG; sleep 2
  sec "U1. adb install -r of the 1.2.56 release, the first launch, „Моето“ › „Членство“"
  mark upd-first
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt); w30_cfg upgraded; CFG36=upgraded; OWN_DIR=""
  launch >/dev/null; sleep 10; wn36 u-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub_open; bring_up '=Проверка на членска карта' 18 && { log "UPGRADE group: $(grep -oE "$RX_GROUP" $OUT/ui.xml | tr '\n' ' ')"; oshot upgraded-group; }
  ev_open "$T_SIL" && { s=$(bell_state); log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then log "UPGRADE want list: $(texts 14 | cut -c1-300)"; fi; leave
  if pal_picker; then log "UPGRADE palette: $(pal_info) (expected Шевица)"; leave; fi
  log "UPGRADE (release): $(since_fatal upd-first)"
  [ -f app-dev-base.apk ] && [ -f app-dev-ns.apk ] || { log "dev apks missing"; w30_end; return; }
  sec "D1. devDebug 1.2.55: the demo reader signed in (remember me), a bell, want list ×2, palette Шевица, a reading goal (52)"
  dev36_install app-dev-base.apk
  CAND=1.2.55-dev; w30_cfg dev-base; DENS=$(dens)
  w33_signin base no || log "D1: sign-in FAILED"
  bell_set "$T_SIL" d-bell; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added"; want_add "$BOOK_GRP" && log "WANT: $INV_GRP added"
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.55: $(pal_info)"; leave; fi
  hub_open
  if bring_up 'Постави цел' 20; then
    a input tap $P_FOUND; sleep 2.5; tap text 'по една на седмица' >/dev/null; sleep 1
    sbtn '=Запази целта' && { a input tap $P_FOUND; sleep 2.5; }
    bring_up 'Цел за' 4; log "D1 goal: $(grep -oE 'text="(Цел за [0-9]+|[0-9]+ от [0-9]+[^"]*|Започва на 1 януари[^"]*|52[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"
  else log "D1: no „Постави цел“"; fi
  hub_open; CFG36=dev-base; oshot hub-1.2.55
  a am force-stop $PKG; sleep 2
  sec "D2. adb install -r of the 1.2.56 devDebug: the first launch, „Моето“ (still signed in? the goal, the bell, the want list, the palette kept?)"
  mark dupd
  r=$(timeout 180 adb install -r app-dev-ns.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f2 apk-dev-ns-ref.txt 2>/dev/null)-dev; w30_cfg dev-upgraded; CFG36=dev-upgraded
  launch >/dev/null; sleep 10; wn36 d-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub_open; oshot upgraded-hub-top
  log "D2 Моето: $(has 'Тихомир Демо Читател' && echo 'still SIGNED IN' || echo 'NOT signed in')"
  hub_open; bring_up 'Цел за|Постави цел' 20 && { oshot upgraded-goal; log "D2 goal: $(grep -oE 'text="(Постави цел|Цел за [0-9]+|[0-9]+ от [0-9]+[^"]*|Започва на 1 януари[^"]*|52[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"; }
  hub_open; bring_up '=Проверка на членска карта' 18 && { log "D2 group: $(grep -oE "$RX_GROUP" $OUT/ui.xml | tr '\n' ' ')"; oshot upgraded-group; }
  ev_open "$T_SIL" && { s=$(bell_state); log "D3 bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then log "D3 want list: $(texts 14 | cut -c1-300)"; fi; leave
  if pal_picker; then log "D3 palette: $(pal_info) (expected Шевица)"; leave; fi
  log "DEV UPGRADE: $(since_fatal dupd)"
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^UPGRADE|^D[123]|^DEV UPGRADE|^LOGIN|^WANT|^PALETTE' $SUM | cut -c1-420 > $OUT/u-summary.txt
  w30_end
}

# ---------------------------------------------------------------- C: cold start
part_w36c() {
  local L
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c
  [ -f app-base.apk ] || log "app-base.apk MISSING — no 1.2.55 to compare"
  w30_cfg cs; CAND_SAVE=$CAND
  for L in base-1 new-1 new-2 base-2; do t_ok "cs $L" && { cs_round $L; CAND=$CAND_SAVE; }; done
  sec "C9. Cold start summary (TotalTime of am start -W, ms; 10 per build and mode)"
  cat $OUT/start-base-*-installed.txt > $OUT/start-base-installed-all.txt; cat $OUT/start-new-*-installed.txt > $OUT/start-new-installed-all.txt
  cat $OUT/start-base-*-sp.txt > $OUT/start-base-sp-all.txt; cat $OUT/start-new-*-sp.txt > $OUT/start-new-sp-all.txt
  for f in base-installed-all new-installed-all base-sp-all new-sp-all; do python3 $H_/parse.py starts $OUT/start-$f.txt "$f" | tee -a $SUM; done
  grep -h '^START ' $SUM | cut -c1-240 > $OUT/cs-summary.txt
  w30_end
}

part_w36c_all() {
  case "$W36C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w36a*) part_w36a;;
    w36u*) part_w36u;;
    w36c*) part_w36c;;
  esac
  return 0
}
