# TEMPORARY (debug/w30-check; results in emulator-results/v162perf): smoothness of 1.2.62 (wave42/integ 4090c585, the
# complete candidate with the design pass) against 1.2.60 (v1.2.60) on a weak emulator (2 cores; API 28 with 1.5 GB,
# API 36 with 2 GB; software GPU), and a functional pass on API 36 and API 26.
# Run 2 (after the review of run 1 — run 1 drove the wrong app and had no member card in 1.2.62):
#   - both builds are devRelease org.chyavorec.app.dev (R8, the baseline profile merged into main, speed-profile
#     compiled after the first start), x86_64, throwaway key, w38-devstamp.py --member (the demo reader of the dev
#     flavour: DemoInvLibServices — holds/renewals never leave the app; the member card answered inside the app by
#     TestMemberDemo; no FLAG_SECURE). Each build is MEASURED ALONE: install it (the other one uninstalled), sign in
#     the demo reader and the demo member, all its rounds, then the other build.
#   - before EVERY measured window: the package is in front (dumpsys window) and the expected screen is shown (by
#     text); the positions are found again from a fresh dump. A window with < 5 frames, a failed assertion or a wrong
#     screen after the action is INVALID (not 0) and is retried once. 3 numbered rounds; one more profiled round (p):
#     Perfetto (36) / atrace (28) + simpleperf (cpu-clock samples by thread and function, R8 names mapped back).
# Nothing reaches the live site except its public read-only pages (news); no real sign-in, no real renewal.
W42C_PARTS=" w42t_36x w42x_26 w42x_36x w42a_28 w42a_36x w42b_28 w42b_36x w42c_28 w42c_36x w42d_28 w42d_36x w42k_28 w42k_36x w42w_28 w42w_36x w42s_28 w42s_36x w42f_36x w42f_26 "
W20_PARTS="$W20_PARTS $W42C_PARTS"
W42P=$H_/w42p.py
P42=org.chyavorec.app.dev
CSV42=$OUT/w42.csv

v42() { use_pkg $P42; case $1 in new) MAPF=app-rel-new-mapping.txt; APK42=app-rel-new.apk;; base) MAPF=app-rel-base-mapping.txt; APK42=app-rel-base.apk;; esac; VER=$1; [ -f "$MAPF" ] || MAPF=""; }
infront42() { fg | grep -q "^$PKG/"; }
front42() {  # the app in front (without a restart when it is only behind something)
  infront42 && return 0
  a am start -n $ACT >/dev/null 2>&1; sleep 3; dismiss >/dev/null 2>&1
  infront42 || { launch >/dev/null; sleep 4; dismiss >/dev/null 2>&1; }
  infront42 && return 0
  # something on top of the app's task (a browser tab opened from the app, a system dialog): log it, Back twice, then a fresh start
  log "  (front42: in front is [$(fg)] — Back)"; back 2; infront42 && return 0; back 2; infront42 && return 0
  log "  (front42: still [$(fg)] — fresh start of $PKG)"; a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 5; dismiss >/dev/null 2>&1
  infront42
}
inval42() { python3 $W42P inval "$1" $VER ${ROUND:-1} "$2" $CSV42 2>&1 | tee -a $SUM; }

# ---------------------------------------------------------------- simpleperf (functions on the CPU, by thread)
sp_init() {
  if a "command -v simpleperf" 2>/dev/null | grep -q simpleperf; then SPOK=1; log "simpleperf: $(a simpleperf --version 2>&1 | tr -d '\r' | head -1)"; else SPOK=0; log "simpleperf: not on this image"; fi
}
sp_start() {
  SPBG=""; [ "${SPOK:-0}" = 1 ] || return 0
  SPP=$(pidof_app); [ -n "$SPP" ] || return 0
  a rm -f /data/local/tmp/sp42.data >/dev/null 2>&1
  ( timeout 200 adb shell simpleperf record -p $SPP -e cpu-clock -f 400 --duration 150 -o /data/local/tmp/sp42.data >/dev/null 2>&1 ) &
  SPBG=$!; sleep 1.5
}
sp_stop() {
  [ -n "${SPBG:-}" ] || return 0
  local i; a "pkill -INT simpleperf" >/dev/null 2>&1
  for i in $(seq 1 60); do kill -0 $SPBG 2>/dev/null || break; sleep 0.5; done; kill $SPBG 2>/dev/null || true
}
sp_report() {  # $1 — name
  [ -n "${SPBG:-}" ] || return 0
  T=150 a "simpleperf report -i /data/local/tmp/sp42.data --sort tid,comm,symbol --percent-limit 0.02" > $OUT/sp-$1.txt 2>&1
  python3 $W42P sp $OUT/sp-$1.txt "$MAPF" "$SPP" $1 2>&1 | cut -c1-1600 | tee -a $SUM
  mkdir -p $OUT/sp; gzip -c $OUT/sp-$1.txt > $OUT/sp/$1.txt.gz 2>/dev/null; rm -f $OUT/sp-$1.txt; SPBG=""
}

# ---------------------------------------------------------------- one measured window
m42run() {  # $1 — name, $2 — s after the action, $3… — the action; POST42 / NOPOST42 — regex the screen must (not) show after
  local name=$1 secs=$2 st=OK rc; shift 2
  sleep ${PRE:-1.2}
  [ "${TR42:-0}" = 1 ] && tr_start
  [ "${SP42:-0}" = 1 ] && sp_start
  a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; sleep 0.3
  a dumpsys gfxinfo $PKG framestats > $OUT/fs27/before.txt 2>/dev/null
  a log -t PERFCHECK "'w42 $name $VER r$ROUND'"
  "$@"
  sleep $secs
  a dumpsys gfxinfo $PKG framestats > $OUT/fs27/$name.txt 2>/dev/null
  [ "${SP42:-0}" = 1 ] && sp_stop
  [ "${TR42:-0}" = 1 ] && tr_stop $name-$VER
  if [ -n "${POST42:-}${NOPOST42:-}" ]; then
    dump
    if ! infront42; then st="INVALID: after the action in front is [$(fg)]"
    elif [ -n "${POST42:-}" ] && ! has "$POST42"; then st="INVALID: after the action the screen is not /$POST42/: $(texts 4 | cut -c1-110)"
    elif [ -n "${NOPOST42:-}" ] && has "$NOPOST42"; then st="INVALID: after the action the screen shows /$NOPOST42/ (the gesture opened something): $(texts 4 | cut -c1-110)"; fi
  fi
  python3 $W42P gfx $OUT/fs27/$name.txt $name $VER ${ROUND:-1} $CSV42 "$st" 2>&1 | tee -a $SUM; rc=${PIPESTATUS[0]}
  if [ "${TR42:-0}" = 1 ]; then
    python3 $W27 fs $OUT/fs27/before.txt $OUT/fs27/$name.txt $name-$VER $OUT/fs.csv $OUT/fs27/$name-$VER.json 2>&1 | cut -c1-300 | tee -a $SUM
    tr_analyse $name-$VER
  fi
  [ "${SP42:-0}" = 1 ] && sp_report $name-$VER
  rm -f $OUT/fs27/$name.txt
  return $rc
}
meas42() {  # $1 — name, $2 — s after, $3 — the set-up (eval; finds the positions; leaves a fresh dump), $4 — regex the screen must show, $5… — the action (positions: use eval '…')
  local name=$1 secs=$2 setup=$3 expect=$4 k rc; shift 4
  for k in 1 2; do
    SU_WHY=""
    if ! eval "$setup"; then inval42 $name "set-up: ${SU_WHY:-failed} (attempt $k)"; continue; fi
    if ! infront42; then inval42 $name "in front is [$(fg)], not $PKG (attempt $k)"; continue; fi
    if ! has "$expect"; then inval42 $name "the screen is not /$expect/: $(texts 4 | cut -c1-110) (attempt $k)"; continue; fi
    m42run $name $secs "$@"; rc=$?
    eval "${AFTER42:-:}"
    [ $rc = 0 ] && return 0
  done
  return 1
}

# ---------------------------------------------------------------- gestures
tapxy() { a input tap $1 $2; }
hswipe() { a input swipe $((W*85/100)) $1 $((W*15/100)) $1 ${2:-250}; }
hswipe_back() { a input swipe $((W*15/100)) $1 $((W*85/100)) $1 ${2:-250}; }
flings() { local i; for i in $(seq 1 ${1:-5}); do a input swipe $((W/2)) $((H*78/100)) $((W/2)) $((H*28/100)) 120; sleep 0.6; done; for i in $(seq 1 ${1:-5}); do a input swipe $((W/2)) $((H*28/100)) $((W/2)) $((H*78/100)) 120; sleep 0.6; done; }
pagescroll() { local i; for i in 1 2 3 4 5 6; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 280; sleep 0.5; done; for i in 1 2 3 4 5 6; do a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*75/100)) 280; sleep 0.5; done; }
scroll1() {  # like with like: only the first screen height of „Днес“ (the wallet and the covers stay in view): 2 × 45 % down and back, twice
  local i; for i in 1 2; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 280; sleep 0.5; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 280; sleep 0.5
    a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*75/100)) 280; sleep 0.5; a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*75/100)) 280; sleep 0.5; done
}
pull() { a input swipe $((W/2)) $((H*28/100)) $((W/2)) $((H*72/100)) 700; }
tabseq() { a input tap $T_READ; sleep 1.3; a input tap $T_PROF; sleep 1.3; a input tap $T_TODAY; sleep 1.3; }
tilt42() { local t; for t in 2:3:9 -3:2:9 4:-2:9 -2:-3:9 0:0:9.8; do adb emu sensor set acceleration $t >/dev/null 2>&1; sleep 0.6; done; }
slowdown() { a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; }

# ---------------------------------------------------------------- install, sign-in (each build alone)
install42() {  # $1 — new | base: uninstall whatever is there, install this build, locale, notifications
  v42 $1; a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
  log "INSTALL $1 alone: $(timeout 240 adb install -r $APK42 2>&1 | tail -1) $(stat -c %s $APK42) bytes; $(a pm list packages 2>/dev/null | tr -d '\r' | grep -c 'org.chyavorec') chyavorec package(s) on the device"
  a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG >/dev/null 2>&1 || true; }
}
compile42() { a am force-stop $PKG; log "COMPILE $VER: $(T=300 a cmd package compile -f -m speed-profile $PKG 2>&1 | tr -d '\r' | tail -1)"; }
member42() {  # the demo member through the hint for the other card (1.2.62: in the „Профил“ tab) — marker checked
  local p p1 p2 b
  hub38; sleep 1
  [ "$VER" = new ] && { dump; p=$(xy text '=Профил'); [ -n "$p" ] && { a input tap $p; sleep 2.5; }; }
  bring_any 'Член си и на читалището' 25 || { log "MEMBER42 $VER: no hint for the member card: $(texts 6 | cut -c1-160)"; return 1; }
  b=$(xy text '=Добави карта'); if [ -n "$b" ]; then a input tap $b; else a input tap $P_FOUND; fi; sleep 3; waitfor 'ТЕСТОВО ДЕМО' 25 >/dev/null; dump
  has 'ТЕСТОВО ДЕМО' || { log "SAFETY: no „ТЕСТОВО ДЕМО“ on the member sign-in screen — nothing typed: $(texts 6 | cut -c1-200)"; back 2; return 1; }
  p1=$(xy --all class EditText | sed -n 1p); p2=$(xy --all class EditText | sed -n 2p)
  [ -n "$p1" ] && [ -n "$p2" ] || { log "MEMBER42 $VER: fields not found"; back 2; return 1; }
  a input tap $p1; sleep 1; a input text 1; sleep 1; a input tap $p2; sleep 1; a input text 000000; sleep 1; hide_ime; sleep 1
  dump; b=$(xy text '=Вход|=Sign in' --last); [ -n "$b" ] || { log "MEMBER42 $VER: no „Вход“"; back 2; return 1; }
  a input tap $b; sleep 8
  hub38; log "MEMBER42 $VER: wallet switch $(python3 $W37 seg $OUT/ui.xml 2>/dev/null)"
}
want42() {  # 4 catalogue books into „Искам да прочета“ (a local list on the phone — nothing is sent) → the cover carousel of the tab „Четене“
  local i k p y n=0
  catview42 Списък >/dev/null 2>&1 || catpos42
  for k in 1 2 3 4 5 6; do
    [ $n -ge 4 ] && break
    catpos42; for i in $(seq 1 $((k - 1))); do slowdown; done; dump
    log "  (want42 $k: tapping the row under (W/2, 55 %): $(python3 $W42P at $OUT/ui.xml $((W/2)) $((H*55/100)) | cut -c1-120))"
    a input tap $((W/2)) $((H*55/100)); sleep 4
    bring_any '=Искам да прочета' 8 || { log "  (want42: no „Искам да прочета“ on the book page: $(texts 4 | cut -c1-100))"; back 2; continue; }
    a input tap $P_FOUND; sleep 2; dump
    has 'Добавена в „Искам да прочета“|Първата ти книга в „Искам да прочета“' && n=$((n + 1))
    back 2; back 1
  done
  log "WANT: $n books added to „Искам да прочета“ (local list) for the carousel"
}
prep42() {  # $1 — new | base: install alone, first start, the demo reader and member (asserted), compile, restart
  local s
  install42 $1; CFG37=$PART-$1; M42_OK=0
  ft_app_restart; warmup
  if DEVSTAMP_PKG=$PKG reader_in38; then R42_OK=1; else R42_OK=0; log "HARNESS: the demo reader is NOT signed in for $1"; fi
  if [ "${NOMEMBER42:-0}" != 1 ]; then
    if [ $1 = new ]; then member42 || { log "  (member42: second attempt)"; member42 || true; }; else DEVSTAMP_PKG=$PKG MEMBER_REF=apk-rel-ref.txt member_in37 >/dev/null 2>&1 || true; fi
    hub38; s=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)
    case "$s" in none*|'') log "HARNESS: the demo member is NOT signed in for $1 (wallet: $s)";; *) M42_OK=1; log "MEMBER $1: two-card wallet ($s)";; esac
  fi
  [ "${WANT42:-0}" = 1 ] && [ $1 = new ] && want42
  compile42; ft_app_restart; hub38
  log "STATE $1: $(state37 | cut -c1-300)"
}

# ---------------------------------------------------------------- set-ups (positions from a fresh dump; SU_WHY on failure)
su_hub() {  # „Моето“ at the top (1.2.62: the tab „Днес“)
  local p
  front42 || { SU_WHY="the app is not in front: $(fg)"; return 1; }
  ready >/dev/null; tab my >/dev/null; sleep 2; top38 >/dev/null 2>&1; sleep 0.8; dims; dump
  has 'Тихомир Демо' && has 'text="(Начало|Home)"' || { hub38; sleep 1.5; dims; dump; }
  if [ "$VER" = new ]; then p=$(xy text '=Днес'); if [ -n "$p" ] && [ "$(python3 $W42P sel $OUT/ui.xml '^Днес$')" = 'not selected' ]; then a input tap $p; sleep 2; top38 >/dev/null 2>&1; dump; fi; fi
  has 'Тихомир Демо' || { SU_WHY="„Моето“ without the demo reader: $(texts 4 | cut -c1-100)"; return 1; }
}
su_home() {
  front42 || { SU_WHY="not in front"; return 1; }
  ready >/dev/null; tab home >/dev/null; sleep 2.5; dims; dump
  MYT=$(xy --tab "$(tablabel my)" "$(tablabel more)"); [ -n "$MYT" ] || { SU_WHY="no „Моето“ tab"; return 1; }
}
su_tabs() {
  su_hub || return 1
  T_TODAY=$(xy text '=Днес'); T_READ=$(xy text '=Четене'); T_PROF=$(xy text '=Профил')
  [ -n "$T_TODAY" ] && [ -n "$T_READ" ] && [ -n "$T_PROF" ] || { SU_WHY="the three tabs not found [$T_TODAY|$T_READ|$T_PROF]"; return 1; }
}
cardy42() { python3 $W40 bounds $OUT/ui.xml "$1" center 2>/dev/null | head -1 | awk '{print $2}'; }
su_wallet() {  # the two-card wallet: WALY on the pager row (or the card itself)
  local s
  su_hub || return 1
  s=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null); case "$s" in none*|'') SU_WHY="one card only (no member card): $s"; return 1;; esac
  WALY=$(python3 $W42P hrow $OUT/ui.xml 'Читателска карта|ЧИТАТЕЛСКА|Членска карта|ЧЛЕНСКА|Тихомир Демо' | head -1 | awk '{print $1}')
  [ -n "$WALY" ] || WALY=$(cardy42 'Тихомир Демо|Читателска карта|Членска карта')
  [ -n "$WALY" ] || { SU_WHY="no card found"; return 1; }
  [ "${ROUND:-1}" = 1 ] && log "AT my-wallet [$VER] swipe start ($((W*85/100)),$WALY): $(python3 $W42P at $OUT/ui.xml $((W*85/100)) $WALY)"
  return 0
}
su_carousel() {  # the cover carousel under „Сега чета“ / „Искам да прочета“ → CARY on the scrolling row itself
  local i b r p
  su_hub || return 1
  CARY=""
  for i in 1 2 3 4 5 6 7 8; do
    b=$(python3 $W40 bounds $OUT/ui.xml 'Сега чета|Искам да прочета|Чета сега' box 2>/dev/null | head -1)
    if [ -n "$b" ]; then set -- $b; r=$(python3 $W42P hrow $OUT/ui.xml '' $4 | head -1)
      [ -n "$r" ] && { CARY=${r%% *}; [ $CARY -lt $((H*82/100)) ] && [ $CARY -gt $((H*15/100)) ] && break; CARY=""; }; fi
    slowdown; dump
  done
  if [ -z "$CARY" ] && [ "$VER" = new ]; then  # „Искам да прочета“ is in the tab „Четене“
    p=$(xy text '=Четене'); [ -n "$p" ] || { top38 >/dev/null 2>&1; dump; p=$(xy text '=Четене'); }
    if [ -n "$p" ]; then a input tap $p; sleep 3; dump
      for i in 1 2 3 4; do b=$(python3 $W40 bounds $OUT/ui.xml 'Сега чета|Искам да прочета|Чета сега' box 2>/dev/null | head -1)
        if [ -n "$b" ]; then set -- $b; r=$(python3 $W42P hrow $OUT/ui.xml '' $4 | head -1); [ -n "$r" ] && { CARY=${r%% *}; [ $CARY -lt $((H*82/100)) ] && break; CARY=""; }; fi
        slowdown; dump; done; fi
  fi
  [ -n "$CARY" ] || { SU_WHY="no carousel row on screen (header [$b]; texts with чета/прочета: $(grep -oE '(text|content-desc)="[^"]*(чета|прочета)[^"]*"' $OUT/ui.xml | head -3 | tr '\n' ' ' | cut -c1-160); rows: $(python3 $W42P hrow $OUT/ui.xml '' 0 | head -3 | tr '\n' ' ' | cut -c1-160))"; return 1; }
  [ "${ROUND:-1}" = 1 ] && log "AT my-carousel [$VER] swipe start ($((W*85/100)),$CARY): $(python3 $W42P at $OUT/ui.xml $((W*85/100)) $CARY)"
  return 0
}
wseg42() {  # $1 — library | centre: the wallet shows that card
  local s; s=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)
  case "$1:$s" in library:centre*) tap text '=Библиотека' >/dev/null; sleep 2; dump;; centre:library*) tap text '=Читалище' >/dev/null; sleep 2; dump;; esac
}
su_card() { su_hub || return 1; wseg42 library; CARDY=$(cardy42 'Читателска карта|ЧИТАТЕЛСКА КАРТА|Тихомир Демо Читател'); [ -n "$CARDY" ] || { SU_WHY="no reader card"; return 1; }; }
su_member() { su_hub || return 1; [ "${M42_OK:-0}" = 1 ] || { SU_WHY="no demo member"; return 1; }; wseg42 centre; MEMY=$(cardy42 'Членска карта|ЧЛЕНСКА КАРТА|Тихомир Демо Член'); [ -n "$MEMY" ] || { SU_WHY="no member card in the wallet"; return 1; }; }
su_memscreen() {  # the member card full screen, face up → QBTN
  if infront42 && dump && has 'text="Покажи QR кода"'; then :; else
    su_member || return 1; a input tap $((W/2)) $MEMY; sleep 4; dump
    has 'text="Покажи QR кода"' || { SU_WHY="the member card screen did not open: $(texts 4 | cut -c1-100)"; return 1; }
  fi
  QBTN=$(xy text '=Покажи QR кода')
}
catpos42() {
  local i
  ready >/dev/null; tab catalog >/dev/null; sleep 3; waitfor "$RX_RESULTS" 60 >/dev/null; dims
  for i in 1 2 3; do
    dump; SHELF=$(xy text '=Полица'); [ -n "$SHELF" ] || SHELF=$(xy content-desc 'Полица'); [ -n "$SHELF" ] || SHELF=$(xy text 'Полица')
    LIST=$(xy text '=Списък'); [ -n "$SHELF" ] && break
    [ $i = 1 ] && log "  (catalogue: no „Полица“ yet: $(texts 30 | cut -c1-600))"; top38 >/dev/null 2>&1; sleep 2
  done
}
catview42() {  # $1 — Списък | Полица: the catalogue in that view, asserted (1.2.60: segmented Списък | Полица; 1.2.62 after the design pass: one chip „Полица“, selected = shelf)
  local p st
  front42 || { SU_WHY="not in front"; return 1; }
  catpos42
  [ -n "$SHELF" ] || { SU_WHY="no „Полица“ control: $(texts 4 | cut -c1-100)"; return 1; }
  if [ -n "$LIST" ]; then
    p=$LIST; [ "$1" = Полица ] && p=$SHELF
    [ "$(python3 $W42P sel $OUT/ui.xml "^$1\$")" = selected ] || { a input tap $p; sleep 2.5; dump; }
    st=$(python3 $W42P sel $OUT/ui.xml "^$1\$"); CATSEL="segmented, $1 $st"
    [ "$st" = 'not selected' ] && { SU_WHY="„$1“ is not selected after tapping it"; return 1; }
  else
    st=$(python3 $W42P sel $OUT/ui.xml '^Полица$')
    if { [ "$1" = Полица ] && [ "$st" != selected ]; } || { [ "$1" = Списък ] && [ "$st" = selected ]; }; then a input tap $SHELF; sleep 2.5; dump; st=$(python3 $W42P sel $OUT/ui.xml '^Полица$'); fi
    CATSEL="chip „Полица“ $st"
    if [ "$1" = Полица ] && [ "$st" != selected ]; then SU_WHY="the chip „Полица“ is not selected after tapping it"; return 1; fi
    if [ "$1" = Списък ] && [ "$st" = selected ]; then SU_WHY="the chip „Полица“ stays selected (no list view)"; return 1; fi
  fi
  return 0
}
su_news() {
  front42 || { SU_WHY="not in front"; return 1; }
  ready >/dev/null; tab news >/dev/null; sleep 3; dims; dump
  has 'text="Новини"[^>]*checked="true"' || { segment news >/dev/null 2>&1; dump; }
  waitfor 'content-desc="Запази' 40 >/dev/null; top38 >/dev/null 2>&1; dump
  has 'content-desc="(Запази|Премахни)' || { SU_WHY="no news rows with the save button: $(texts 4 | cut -c1-100)"; return 1; }
}

# ---------------------------------------------------------------- idle: frames without input (and what draws them)
idle42() {  # $1 — label, $2 — regex of the screen, [$3 — regex it must NOT show]: frames in 8 s; on a redraw a profiled 8 s (trace + simpleperf)
  local f
  infront42 && dump && has "$2" && { [ -z "${3:-}" ] || ! has "$3"; } || { log "IDLE $1 [$VER]: NOT MEASURED — the screen is not /$2/ (front $(fg)): $(texts 4 | cut -c1-100)"; return 1; }
  a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; sleep 8
  f=$(a dumpsys gfxinfo $PKG 2>/dev/null | tr -d '\r' | grep -m1 -oE 'Total frames rendered: *[0-9]+' | grep -oE '[0-9]+$')
  log "IDLE $1 [$VER]: ${f:-?} frames in 8 s without input ($([ "${f:-0}" -le 2 ] && echo 'no continuous redraw' || echo 'REDRAWS while idle'))"
  if [ "${f:-0}" -gt 2 ]; then
    tr_start; sp_start; a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; a dumpsys gfxinfo $PKG framestats > $OUT/fs27/before.txt 2>/dev/null
    sleep 8; a dumpsys gfxinfo $PKG framestats > $OUT/fs27/idle.txt 2>/dev/null; sp_stop; tr_stop idle-$1-$VER
    python3 $W27 fs $OUT/fs27/before.txt $OUT/fs27/idle.txt idle-$1-$VER $OUT/fs.csv $OUT/fs27/idle-$1-$VER.json 2>&1 | cut -c1-300 | tee -a $SUM
    tr_analyse idle-$1-$VER; sp_report idle-$1-$VER
  fi
}

# ---------------------------------------------------------------- the parts
p42_common() {
  helper_install; mark w30c; ime_init; anims 1
  [ -f app-rel-new.apk ] && [ -f app-rel-base.apk ] || { log "no app-rel-*.apk"; return 1; }
  grep -q 'member demo' apk-rel-ref.txt 2>/dev/null || { log "SAFETY: apk-rel-ref.txt does not say „member demo“ — stop"; return 1; }
  TR_APPS="$P42"; v42 new; tr_init; sp_init
  mkdir -p $OUT/fs27
  log "DEVICE: $(a getprop ro.product.model | tr -d '\r') API $SDK; cpus $(a nproc 2>/dev/null | tr -d '\r'); MemTotal $(a "grep MemTotal /proc/meminfo" | tr -d '\r' | awk '{print $2}') kB; $(a getprop ro.hardware.egl | tr -d '\r') EGL"
}
rounds42() {  # $1 — the round function, $2 — an extra step per build: for each build alone — prep, 3 numbered rounds, one profiled round
  local V
  for V in new base; do
    sec "$PART — $V ($( [ $V = new ] && echo 1.2.62 || echo 1.2.60 )) alone: install, demo reader and member, 3 rounds + 1 profiled"
    prep42 $V
    for ROUND in 1 2 3; do $1; done
    ROUND=p; TR42=1; SP42=1; $1; TR42=0; SP42=0
    [ -n "${2:-}" ] && $2
  done
  python3 $W42P agg $CSV42 | tee -a $SUM > $OUT/w42-table.md
}
r42a() {
  meas42 my-open 3 su_home 'text="(Моето|My library)"' eval 'tapxy $MYT'
  meas42 my-scroll 1.5 su_hub 'Тихомир Демо' pagescroll
  meas42 my-scroll-1screen 1.5 su_hub 'Тихомир Демо' scroll1
  POST42='Тихомир Демо' meas42 my-refresh 3 su_hub 'Тихомир Демо' pull
}
r42b() {
  NOPOST42='content-desc="(Затвори|Close)"|Моят профил' POST42='text="(Начало|Home)"' meas42 my-wallet 2 su_wallet 'Тихомир Демо' eval 'hswipe $WALY 300; sleep 1.2; hswipe_back $WALY 300'
  if [ $VER = new ]; then
    meas42 my-tabs 1.5 su_tabs 'text="Четене"' tabseq
    NOPOST42='content-desc="(Затвори|Close)"|Моят профил' POST42='text="(Начало|Home)"' meas42 my-carousel 2 su_carousel 'Сега чета|Искам да прочета|Чета сега' eval 'hswipe $CARY 300; sleep 0.9; hswipe $CARY 300; sleep 0.9; hswipe_back $CARY 300'
  fi
}
idle42b() {
  sec "$PART — idle „Моето“ [$VER]"
  su_hub && idle42 my-today 'Тихомир Демо'
  if [ $VER = new ] && su_tabs; then a input tap $T_READ; sleep 3; idle42 my-reading 'text="Четене"'; a input tap $T_PROF; sleep 3; idle42 my-profile 'text="Профил"'; a input tap $T_TODAY; sleep 2; fi
}
r42c() {
  POST42='ЧИТАТЕЛСКА КАРТА' NOPOST42='text="(Начало|Home)"' AFTER42='back 2' meas42 card-open 4 su_card 'Читателска карта|ЧИТАТЕЛСКА КАРТА|Тихомир Демо Читател' eval 'tapxy $((W/2)) $CARDY'
  POST42='text="Покажи QR кода"' AFTER42='back 2' meas42 member-open 4 su_member 'Членска карта|ЧЛЕНСКА КАРТА|Тихомир Демо Член' eval 'tapxy $((W/2)) $MEMY'
}
idle42c() {
  sec "$PART — idle card screens [$VER] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)"
  if su_card; then a input tap $((W/2)) $CARDY; sleep 4; idle42 card-screen 'ЧИТАТЕЛСКА КАРТА' 'text="(Начало|Home)"'; sleep 9; idle42 card-screen-after-17s 'ЧИТАТЕЛСКА КАРТА' 'text="(Начало|Home)"'; shot w42/card-$VER >/dev/null; back 2; fi
  if su_memscreen; then idle42 member-screen 'text="Покажи QR кода"'; sleep 9; idle42 member-screen-after-17s 'text="Покажи QR кода"'; shot w42/member-$VER >/dev/null; back 2; fi
}
r42d() {
  meas42 member-tilt 1.5 su_memscreen 'text="Покажи QR кода"' tilt42
  POST42='Покажи лицето на картата' AFTER42='p=$(xy text "=Покажи лицето на картата"); [ -n "$p" ] && { a input tap $p; sleep 2; }' meas42 member-flip 3 su_memscreen 'text="Покажи QR кода"' eval 'tapxy $QBTN'
  back 2
}
r42k() {
  meas42 cat-fling 2 'catview42 Списък' 'text="Полица"' flings 5
  meas42 cat-shelf 2 'catview42 Полица' 'text="Полица"' flings 4
}
r42w() { meas42 news-scroll 2 su_news 'content-desc="(Запази|Премахни)' flings 5; }

part_w42a() { p42_common || { w30_end; return; }; rounds42 r42a; w30_end; }
part_w42b() { p42_common || { w30_end; return; }; WANT42=1 rounds42 r42b idle42b; w30_end; }
part_w42c() { p42_common || { w30_end; return; }; rounds42 r42c idle42c; w30_end; }
part_w42d() { p42_common || { w30_end; return; }; rounds42 r42d; w30_end; }
part_w42k() { p42_common || { w30_end; return; }; NOMEMBER42=1 rounds42 r42k; w30_end; }
part_w42w() { p42_common || { w30_end; return; }; NOMEMBER42=1 rounds42 r42w; w30_end; }

cold42() {  # $1 — n: am start -W TotalTime after force-stop
  local i t all=""
  for i in $(seq 1 $1); do a am force-stop $PKG; sleep 2; t=$(a am start -W -n $ACT 2>&1 | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+'); all="$all ${t:-?}"; sleep 5; done
  log "COLD $VER: TotalTime ms [$all ]; median $(echo $all | tr ' ' '\n' | grep -E '^[0-9]+$' | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}')"
}
use5() {  # 5 minutes of use of the build in front: tabs, Моето (all tabs), the cards, catalogue, news
  local t0=$SECONDS
  while [ $((SECONDS - t0)) -lt 300 ]; do
    front42 >/dev/null
    tab home >/dev/null; sleep 2; flings 1
    tab my >/dev/null; sleep 2.5; top38 >/dev/null 2>&1; dims; dump
    T_READ=$(xy text '=Четене'); T_PROF=$(xy text '=Профил'); T_TODAY=$(xy text '=Днес')
    [ -n "$T_READ" ] && [ -n "$T_PROF" ] && [ -n "$T_TODAY" ] && { a input tap $T_READ; sleep 1.5; a input tap $T_PROF; sleep 1.5; a input tap $T_TODAY; sleep 1.5; }
    CARDY=$(cardy42 'Тихомир Демо|Читателска карта|Членска карта'); [ -n "$CARDY" ] && { a input tap $((W/2)) $CARDY; sleep 2.5; back 1.5; }
    tab catalog >/dev/null; sleep 2; flings 2; tab news >/dev/null; sleep 2; flings 1
  done
}
part_w42s() {
  local V p0 p1
  p42_common || { w30_end; return; }
  for V in new base; do
    sec "S — $V alone: cold start ×5 (am start -W TotalTime), then the memory after five minutes of use"
    prep42 $V
    cold42 5
    front42; p0=$(pidof_app); use5; front42; ready >/dev/null; tab home >/dev/null; sleep 4; p1=$(pidof_app)
    log "PROCESS $V: pid before the 5 min $p0, after $p1 ($([ "$p0" = "$p1" ] && echo 'the same process — never killed' || echo 'RESTARTED during the 5 min')); in front: $(fg)"
    a dumpsys meminfo $PKG > $OUT/mem-$V.txt 2>/dev/null; python3 $H_/parse.py mem $OUT/mem-$V.txt "5min-$V" | tee -a $SUM
    grep -E 'Java Heap|Native Heap|TOTAL PSS|TOTAL:' $OUT/mem-$V.txt | head -4 | tr -s ' ' | sed "s/^/  MEM $V: /" | tee -a $SUM
  done
  w30_end
}

# ---------------------------------------------------------------- functional pass (API 36 and API 26)
loans42() {  # „Моите книги“ through the quick action „Книги“ on „Моето“ (the deep link did not open it in run 2)
  local p
  su_hub || return 1
  p=$(xy text '=Книги'); [ -n "$p" ] || p=$(xy content-desc '^Книги')
  [ -n "$p" ] && { a input tap $p; sleep 4; }; dump
  log "LOANS screen: $(texts 6 | cut -c1-200)"
}
chan42() {
  a dumpsys notification --noredact > $OUT/notif-$1.txt 2>/dev/null
  grep -q "NotificationChannel{" $OUT/notif-$1.txt || a dumpsys notification > $OUT/notif-$1.txt 2>/dev/null
  python3 $W42P chan $OUT/notif-$1.txt $PKG
}
barnow() { dump; python3 $W42P bar $OUT/ui.xml $H; }
fswipe42() {  # $1 — label, $2 — y, $3 — duration: a horizontal swipe; what is under its start, what it did
  local before after sb sa
  dump; before=$(texts 60 | md5sum | cut -c1-8); sb=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)
  log "SWIPE $1: start ($((W*85/100)),$2) is on: $(python3 $W42P at $OUT/ui.xml $((W*85/100)) $2)"
  hswipe $2 $3; sleep 2; dump; after=$(texts 60 | md5sum | cut -c1-8); sa=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)
  if ! infront42; then SWRES="FAIL (another app in front: $(fg))"
  elif has 'text="Моят профил"|text="Покажи QR кода"' || ! has 'text="(Начало|Home)"'; then SWRES="FAIL — the swipe ended as a TAP (opened: $(texts 4 | cut -c1-120))"
  else SWRES="no tap; wallet [$sb] → [$sa]; screen content $before → $after"; fi
  log "SWIPE $1 ($3 ms): $SWRES"; shot w42/swipe-$1 >/dev/null
}
part_w42f() {
  local s1 s2 p q b i ok
  p42_common || { w30_end; return; }
  sec "F1. Update from 1.2.60: the news channel (news_sound, importance 3, with sound) and no old „news“"
  install42 base; ft_app_restart; sleep 6; log "CHANNELS 1.2.60: $(chan42 base)"
  v42 new; log "UPDATE to 1.2.62 (adb install -r, data kept): $(timeout 240 adb install -r $APK42 2>&1 | tail -1); $(a dumpsys package $PKG | tr -d '\r' | grep -m1 versionName | tr -s ' ')"
  ft_app_restart; sleep 8; s2=$(chan42 new); log "CHANNELS 1.2.62 after the update: $s2"
  case "$s2" in *"news_sound(importance 3"*) ok=1;; *) ok=0;; esac
  echo "$s2" | grep -qE "(^|; )news\(importance [0-9-]+, sound [^,]*, deleted (false|\?)\)" && ok=0
  log "CHECK news channel: $([ $ok = 1 ] && echo PASS || echo FAIL) (news_sound importance 3 present; old „news“ gone or deleted)"
  sec "F2. The demo reader; a horizontal swipe on the ONE card (no member yet) — does it end as a tap?"
  CFG37=$PART-new; warmup; DEVSTAMP_PKG=$PKG reader_in38 || log "HARNESS: the demo reader is NOT signed in"
  if su_hub; then p=$(cardy42 'Читателска карта|ЧИТАТЕЛСКА КАРТА|Тихомир Демо Читател'); [ -n "$p" ] && { fswipe42 lone-card-300 $p 300; front42; su_hub; fswipe42 lone-card-700 $p 700; }; fi
  want42
  member42 || true; hub38; s1=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null); case "$s1" in none*|'') M42_OK=0;; *) M42_OK=1;; esac; log "MEMBER: wallet [$s1]"
  sec "F3. The tabs of „Моето“ keep their place"
  if su_tabs; then
    shot w42/owner-my-today >/dev/null; a input tap $T_READ; sleep 3; shot w42/owner-my-reading >/dev/null; a input tap $T_PROF; sleep 3; shot w42/owner-my-profile >/dev/null
    a input tap $T_READ; sleep 2; tab home >/dev/null; sleep 2.5; tab my >/dev/null; sleep 3; dump; s1=$(python3 $W42P tabsel $OUT/ui.xml)
    a input keyevent KEYCODE_HOME; sleep 2; a am start -n $ACT >/dev/null 2>&1; sleep 4; dump; s2=$(python3 $W42P tabsel $OUT/ui.xml)
    log "CHECK tabs keep place: Четене → Home tab → back [$s1]; app to background → back [$s2] → $([ "$s1" = Четене ] && [ "$s2" = Четене ] && echo PASS || echo FAIL)"
    if su_tabs; then a input tap $T_PROF; sleep 2; tab catalog >/dev/null; sleep 3; tab my >/dev/null; sleep 3; dump; s1=$(python3 $W42P tabsel $OUT/ui.xml); log "CHECK tabs keep place: Профил → Каталог → back [$s1] → $([ "$s1" = Профил ] && echo PASS || echo FAIL)"; fi
    if su_tabs; then a input tap $T_TODAY; sleep 2; fi
  else log "CHECK tabs keep place: NOT RUN — $SU_WHY"; fi
  sec "F4. The wallet swipe and the carousel swipe: no stolen gesture, no tap at the end"
  if su_wallet; then fswipe42 wallet-300 $WALY 300; front42; su_wallet && fswipe42 wallet-700 $WALY 700; else log "SWIPE wallet: NOT RUN — $SU_WHY"; fi
  if su_carousel; then fswipe42 carousel-300 $CARY 300; front42; su_carousel && fswipe42 carousel-700 $CARY 700; else log "SWIPE carousel: NOT RUN — $SU_WHY"; fi
  sec "F5. The bottom bar: the catalogue LIST, a tab switch while hidden, news; touch exploration"
  if catview42 Списък; then
    log "BAR catalogue list ($CATSEL): top [$(barnow)]"
    a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 0.8; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 1.5; b=$(barnow); shot w42/bar-list-down >/dev/null
    a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*58/100)) 400; sleep 1.5; s1=$(barnow)
    log "CHECK bar catalogue list: after scrolling down [$b] (HIDDEN expected), a little up [$s1] (VISIBLE expected) → $(case "$b:$s1" in HIDDEN*:VISIBLE*) echo PASS;; *) echo FAIL;; esac)"
    a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 400; sleep 1.5; b=$(barnow)
    log "  tab switch while hidden (the pinned-shortcut intent for „Новини“ — ACTION_VIEW takes only https site links): $(a am start -W -a org.chyavorec.app.PIN_SHORTCUT -d chyavorec://app/news -n $ACT 2>&1 | tr -d '\r' | grep -E 'Status|Error' | tr '\n' ' ' | cut -c1-120)"; sleep 4; s1=$(barnow); q=$(texts 3 | cut -c1-80); shot w42/bar-after-tab-switch >/dev/null
    log "CHECK bar after a tab switch while hidden (pinned shortcut to „Новини“): before [$b], after [$s1] on [$q] → $(case "$b:$s1" in HIDDEN*:VISIBLE*) echo PASS;; VISIBLE*:*) echo 'INCONCLUSIVE (not hidden before)';; *) echo FAIL;; esac)"
    if catview42 Списък; then
      a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 400; sleep 0.8; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 400; sleep 1.5; b=$(barnow)
      a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*58/100)) 400; sleep 1.5; tab news >/dev/null; sleep 3; s1=$(barnow); tab catalog >/dev/null; sleep 3; s2=$(barnow)
      log "CHECK bar after switching tabs from a scrolled list: hidden [$b] → (shown, „Новини“) [$s1] → back to the scrolled catalogue [$s2] → $(case "$s1:$s2" in VISIBLE*:VISIBLE*) echo PASS;; *) echo FAIL;; esac)"
      a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 400; sleep 0.8; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 400; sleep 1.5; b=$(barnow)
      back 3; s1=$(barnow); log "CHECK bar after Back while hidden: [$b] → [$s1] on [$(texts 3 | cut -c1-80)]"
    fi
  else log "CHECK bar catalogue list: NOT RUN — $SU_WHY"; fi
  if su_news; then
    a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 0.8; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 1.5; b=$(barnow)
    a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*58/100)) 400; sleep 1.5; s1=$(barnow)
    log "CHECK bar news: after scrolling down [$b] (HIDDEN expected), a little up [$s1] (VISIBLE expected) → $(case "$b:$s1" in HIDDEN*:VISIBLE*) echo PASS;; *) echo FAIL;; esac)"
  else log "CHECK bar news: NOT RUN — $SU_WHY"; fi
  if [ "$SDK" -ge 33 ] && catview42 Списък; then
    for i in 1 2 3; do a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,10 >/dev/null 2>&1; sleep 0.6; done; sleep 1; dump; s1=$(texts 40 | md5sum | cut -c1-8)
    a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,-3 >/dev/null 2>&1; sleep 1.2; a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,-6 >/dev/null 2>&1; sleep 1.5; b=$(barnow); s2=$(texts 40 | md5sum | cut -c1-8)
    log "BAR control (mouse wheel, no TalkBack): [$b], the list moved $s1 → $s2 (must be HIDDEN for the next check to mean anything)"
    for i in 1 2 3; do a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,10 >/dev/null 2>&1; sleep 0.6; done; sleep 1
    a11y_on; touchx true; sleep 2; dump; s1=$(texts 40 | md5sum | cut -c1-8)
    a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,-3 >/dev/null 2>&1; sleep 1.2; a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,-6 >/dev/null 2>&1; sleep 1.5; s2=$(barnow); q=$(texts 40 | md5sum | cut -c1-8)
    log "CHECK bar with touch exploration (as TalkBack): [$s2], the list moved $s1 → $q → $(case "$b:$s2" in HIDDEN*:VISIBLE*) echo PASS;; VISIBLE*:*) echo 'INCONCLUSIVE (the control did not hide it)';; *) echo FAIL;; esac)"
    shot w42/bar-touch-exploration >/dev/null; touchx false; a11y_off
  else log "CHECK bar with touch exploration: API $SDK — checked on API 36 only (the mouse-wheel scroll needs API 33+; a finger swipe is taken by touch exploration)"; fi
  sec "F6. „Удължи всички“ with the demo reader (DemoInvLibServices: answered inside the app) and „В календара“"
  loans42
  if has 'ДЕМО ДАННИ|Демо заглавие'; then
    log "LOANS: $(texts 12 | cut -c1-300)"; shot w42/loans >/dev/null
    if bring_any '=Удължи всички' 10; then
      a input tap $P_FOUND; sleep 3; dump; log "RENEW-ALL dialog: $(texts 10 | cut -c1-300)"; shot w42/renew-all-dialog >/dev/null
      p=$(xy text '=Удължи|=Удължи ги|=Изпрати|=Изпрати заявките|=Да' --last); [ -n "$p" ] || p=$(xy --all class Button | tail -1)
      if [ -n "$p" ]; then a input tap $p; sleep 8; dump; log "RENEW-ALL after: $(texts 14 | cut -c1-360)"; shot w42/renew-all-after >/dev/null
        log "CHECK renew all: $(has 'Всички заявки са приети|удължен|Удължена|заявено|Новият срок|приети' && echo 'PASS (the summary is shown)' || echo 'CHECK the shot (no summary text found)')"
      else log "CHECK renew all: FAIL — no confirm button in the dialog"; fi
    else log "CHECK renew all: NOT SHOWN — „Удължи всички“ not on the loans screen (needs ≥ 2 renewable loans): $(texts 10 | cut -c1-200)"; fi
    loans42
    if bring_any 'Добави срока в календара' 10; then
      mark w42-cal; a input tap $P_FOUND; sleep 4
      log "CHECK „В календара“: in front $(fg); the calendar editor got: $(since w42-cal 'PCCATCH' | head -1 | sed 's/.*PCCATCH *: //' | cut -c1-400)"; shot w42/owner-calendar-fields >/dev/null
      shot w42/calendar >/dev/null; back 2
    else log "CHECK „В календара“: NOT FOUND on the loans screen"; fi
  else log "SAFETY: the loans screen does not show the demo data — nothing tapped: $(texts 8 | cut -c1-200)"; fi
  sec "F7. Tooltip on long press does not press the button (the save button of the first news row; the search button)"
  if su_news; then
    p=$(xy content-desc 'Запази|Премахни'); s1=$(grep -oE 'content-desc="(Запази|Премахни)[^"]*"' $OUT/ui.xml | head -1)
    a input swipe $p $p 1100; sleep 0.3; i=$(a dumpsys window windows 2>/dev/null | grep -E 'Window #' | grep -ciE 'popup|tooltip'); shot w42/tooltip-news >/dev/null; sleep 2.5; dump
    s2=$(grep -oE 'content-desc="(Запази|Премахни)[^"]*"' $OUT/ui.xml | head -1)
    log "CHECK tooltip long press (news save): popup windows right after [$i]; the button before [$s1] after [$s2] → $([ -n "$s1" ] && [ "$s1" = "$s2" ] && echo 'PASS (not pressed)' || echo 'FAIL (pressed or not found)')"
    [ -n "$s1" ] && [ "$s1" != "$s2" ] && { a input tap $p; sleep 2; log "  (the saved state put back: $(dump; grep -oE 'content-desc="(Запази|Премахни)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-60))"; }
    q=$(xy content-desc '=Търсене|=Search'); if [ -n "$q" ]; then
      s1=$(texts 25 | md5sum | cut -c1-8); b=$(texts 3 | cut -c1-80)
      a input swipe $q $q 1100; sleep 0.3; i=$(a dumpsys window windows 2>/dev/null | grep -E 'Window #' | grep -ciE 'popup|tooltip'); shot w42/tooltip-search >/dev/null; sleep 2.5; dump; s2=$(texts 25 | md5sum | cut -c1-8)
      log "CHECK tooltip long press (search): popup windows [$i]; screen [$b] $s1 → [$(texts 3 | cut -c1-80)] $s2 → $([ "$s1" = "$s2" ] && echo 'unchanged → PASS (not pressed)' || echo 'CHANGED → FAIL (pressed?)')"
      [ "$s1" != "$s2" ] && back 2
    fi
  fi
  w30_end
}

# ---------------------------------------------------------------- w42x: the three points the release waits for (API 26, 36)
W42X=$H_/w42x.py
rawdump42() { T=40 a uiautomator dump /sdcard/x42.xml 2>&1 | tr -d '\r' | tail -1 | cut -c1-120; }
idle5() {  # $1 — label: frames rendered in 5 s without touch, 5 s after the screen opened
  local f
  sleep 5; a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; sleep 5
  f=$(a dumpsys gfxinfo $PKG 2>/dev/null | tr -d '\r' | grep -m1 -oE 'Total frames rendered: *[0-9]+' | grep -oE '[0-9]+$')
  log "IDLE5 $1: ${f:-?} frames in 5 s without touch (front $(fg | cut -c1-60)) → $(case "${f:-}" in '') echo 'UNKNOWN (no frame count)';; *) [ "$f" -le 2 ] && echo 'PASS (no continuous redraw)' || echo "REDRAWS — $f frames while idle";; esac)"
  IDLEF=${f:-?}
}
loansx() {  # „Моите книги“ from the quick action „Книги“ (startsWith/contains), the title asserted
  local p
  su_hub || return 1
  p=$(python3 $W40 bounds $OUT/ui.xml 'Книги' center 2>/dev/null | head -1); [ -n "$p" ] || p=$(xy content-desc 'Книги' | head -1); [ -n "$p" ] || p=$(xy text 'Книги' | head -1)
  log "LOANS: the quick action „Книги“ at [$p] ($(python3 $W42P at $OUT/ui.xml ${p:-0 0} | cut -c1-120))"
  [ -n "$p" ] && { a input tap $p; sleep 4; }; dump
  has 'text="Моите книги"' && return 0
  log "LOANS: no title „Моите книги“ after the tap: $(texts 6 | cut -c1-200) — the loans screen has no intent of its own (my/loans is not in SHORTCUT_LINKS/PINNED_LINKS), so no fallback"
  return 1
}
part_w42x() {
  local p q y b0 i n before after s1 s2 top row
  p42_common || { w30_end; return; }
  NOMEMBER42=1 WANT42=1 prep42 new
  sec "X1. „Удължи всички“ (DemoInvLibServices — the demo reader inside the app; nothing real) with confirm and summary"
  if loansx && has 'ДЕМО ДАННИ|Демо заглавие|DEMO-'; then
    log "CHECK title „Моите книги“: PASS"; shot w42/owner-loans >/dev/null
    if bring_any '=Удължи всички' 12; then
      a input tap $P_FOUND; sleep 3; dump; log "RENEW-ALL dialog: $(texts 8 | cut -c1-300)"; shot w42/owner-renew-all-dialog >/dev/null
      q=$(xy text '=Удължи' --last)
      if has 'За всяка книга изпращаме' && [ -n "$q" ]; then
        a input tap $q; sleep 10; dump; shot w42/owner-renew-all-summary >/dev/null
        b0=$(grep -oE 'text="(Всички заявки са приети|Не всички заявки са приети|Няма приета заявка)"' $OUT/ui.xml | head -1)
        log "RENEW-ALL summary: $(texts 14 | cut -c1-400)"
        log "CHECK „Удължи всички“: confirm dialog shown, „Удължи“ tapped → summary [$b0] → $(case "$b0" in *'Всички заявки са приети'*) echo PASS;; *'Не всички'*|*'Няма приета'*) echo 'PASS with a partial result (see the summary)';; *) echo 'FAIL (no summary)';; esac)"
        p=$(xy text '=Добре'); [ -n "$p" ] && { a input tap $p; sleep 2; }
      else log "CHECK „Удължи всички“: FAIL — no confirm dialog with „Удължи“: $(texts 8 | cut -c1-200)"; back 2; fi
    else log "CHECK „Удължи всички“: NOT SHOWN on „Моите книги“ (it needs ≥ 2 renewable loans): $(texts 14 | cut -c1-300)"; fi
    sec "X2. „В календара“ (the image has no calendar app: the helper's catcher takes the ACTION_INSERT and logs its fields)"
    loansx >/dev/null
    if bring_any 'Добави срока в календара' 12; then
      mark w42x-cal; a input tap $P_FOUND; sleep 4
      if fg | grep -q 'ResolverActivity\|ChooserActivity'; then  # more than one calendar app on the image: pick the helper's catcher
        dump; log "CALENDAR: a chooser of the system: $(texts 8 | cut -c1-200)"; shot w42/calendar-chooser >/dev/null
        q=$(xy text 'PC catcher|PC helper'); [ -n "$q" ] && { a input tap $q; sleep 2; dump; q=$(xy text '=Just once|=Само веднъж|=Само този път|=JUST ONCE|=САМО ВЕДНЪЖ'); [ -n "$q" ] && a input tap $q; sleep 4; log "CALENDAR: after the choice: $(fg)"; }
      fi
      shot w42/owner-calendar-fields >/dev/null
      s1=$(since w42x-cal 'PCCATCH' | head -1 | sed 's/.*PCCATCH *: //')
      log "CALENDAR: in front $(fg); fields: $(echo "$s1" | cut -c1-500)"
      log "CHECK „В календара“: $(echo "$s1" | grep -q 'action=android.intent.action.INSERT' && echo "$s1" | grep -q 'title=Да върна' && echo "$s1" | grep -q 'allDay=true' && echo "$s1" | grep -q 'beginTime=' && echo 'PASS (INSERT with title „Да върна …“, all day, begin/end time, description)' || echo 'FAIL (fields missing — see CALENDAR)')"
      back 2
    else log "CHECK „В календара“: NOT FOUND on „Моите книги“ (only for a loan with an upcoming due date): $(texts 10 | cut -c1-200)"; fi
  else log "CHECK „Удължи всички“ / „В календара“: NOT RUN — „Моите книги“ not reached or no demo data"; fi
  sec "X2b. Tooltip while held (owner screenshot): the save button of a news row, finger down 2.5 s"
  if su_news; then p=$(xy content-desc 'Запази|Премахни'); s1=$(grep -oE 'content-desc="(Запази|Премахни)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-60)
    mkdir -p $OUT/shots/w42; ( a input swipe $p $p 2500 >/dev/null 2>&1 & ); sleep 1.6; a screencap -p /sdcard/tt.png; timeout 30 adb pull /sdcard/tt.png $OUT/shots/w42/owner-tooltip-held.png >/dev/null 2>&1; sleep 3; dump
    log "TOOLTIP held: screenshot taken at 1.6 s of a 2.5 s hold; the button before [$s1] after [$(grep -oE 'content-desc="(Запази|Премахни)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-60)]"; fi
  sec "X3. The cover carousel of „Четене“ by screenshots (no uiautomator in the measured part), idle frames"
  su_tabs || log "HARNESS: tabs not found: $SU_WHY"
  idle5 dnes-top
  log "  uiautomator on „Днес“ top: $(rawdump42)"
  for i in 1 2; do slowdown; done; idle5 dnes-scrolled-to-Сега-чета; log "  uiautomator there: $(rawdump42)"; shot w42/owner-dnes-sega-cheta >/dev/null
  top38 >/dev/null 2>&1; dims; dump; T_READ=$(xy text '=Четене')
  if [ -n "$T_READ" ]; then
    a input tap $T_READ; idle5 chetene; log "  uiautomator on „Четене“: $(rawdump42)"; shot w42/owner-my-reading >/dev/null
    dump; b0=$(python3 $W40 bounds $OUT/ui.xml 'Искам да прочета' box 2>/dev/null | head -1); row=""
    if [ -n "$b0" ]; then set -- $b0; row=$(python3 $W42P hrow $OUT/ui.xml '' $4 | head -1); y=$(( $4 + H*13/100 )); else y=$((H*55/100)); fi
    [ -n "$row" ] && y=${row%% *}
    top=$((H*12/100))
    log "CAROUSEL: header [$b0], scrolling row [$row] → swipe y $y (start on: $(python3 $W42P at $OUT/ui.xml $((W*85/100)) $y | cut -c1-120))"
    for d in 300 700; do
      a screencap -p /sdcard/c0.png; timeout 30 adb pull /sdcard/c0.png $OUT/c0.png >/dev/null 2>&1
      hswipe $y $d; sleep 2
      a screencap -p /sdcard/c1.png; timeout 30 adb pull /sdcard/c1.png $OUT/c1.png >/dev/null 2>&1; mkdir -p $OUT/shots/w42; cp $OUT/c1.png $OUT/shots/w42/owner-carousel-after-$d.png
      s1=$(python3 $W42X diff $OUT/c0.png $OUT/c1.png $((y - H*9/100)) $((y + H*9/100)) 2>&1); s2=$(python3 $W42X diff $OUT/c0.png $OUT/c1.png 0 $top 2>&1)
      log "CHECK carousel swipe ($d ms): the cover row changed by $s1 (mean |Δ| 0–255), the title bar by $s2; in front $(fg | cut -c1-60) → $(echo "$s1$s2" | grep -qE '^[0-9.]+$' 2>/dev/null; awk -v r="$s1" -v t="$s2" 'BEGIN{ if (r !~ /^[0-9.]+$/ || t !~ /^[0-9.]+$/) { print "UNKNOWN (no screenshot diff)"; exit } if (r+0 > 8 && t+0 < 3) print "PASS (the row moved, no book page opened)"; else if (r+0 <= 8) print "FAIL? the row did not move"; else print "FAIL — the title bar changed (a book page opened?)" }')"
      infront42 || front42
    done
    a input tap $T_READ >/dev/null 2>&1; sleep 1; idle5 chetene-after-swipes
  else log "CHECK carousel swipe: NOT RUN — no „Четене“ tab"; fi
  w30_end
}
# ---------------------------------------------------------------- w42t: the bar with touch exploration (API 36, mouse wheel — finger swipes are taken by touch exploration)
wheel42() { a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,$1 >/dev/null 2>&1; }
wdown42() { wheel42 -3; sleep 1.2; wheel42 -6; sleep 1.8; }
wtop42() { local i; for i in 1 2 3 4; do wheel42 10; sleep 0.6; done; sleep 1.2; }
catlink42() { a am start -W -a org.chyavorec.app.PIN_SHORTCUT -d chyavorec://app/catalog -n $ACT 2>&1 | tr -d '\r' | grep -m1 -E 'Status' ; }
axstate42() {  # touch exploration right now: the system (dumpsys accessibility) and an ordinary app process (the helper's receiver) — no uiautomator
  local d h
  d=$(a dumpsys accessibility 2>/dev/null | tr -d '\r' | grep -m1 -oE 'touchExplorationEnabled=\w+')
  h=$(a am broadcast -n org.pc.helper/.Cmd -a org.pc.helper.TX 2>/dev/null | tr -d '\r' | grep -oE 'TX [^"]*' | head -1)
  echo "system $d; app process: ${h:-?}"
}
scap42() { a screencap -p /sdcard/t42.png; timeout 30 adb pull /sdcard/t42.png $OUT/$1.png >/dev/null 2>&1; mkdir -p $OUT/shots/w42; cp $OUT/$1.png $OUT/shots/w42/bar-$1.png 2>/dev/null; }
barshot42() {  # $1 — screenshot name: the bottom strip (91–96 % of the height) against T0's visible and hidden screenshots
  local dv dh
  dv=$(python3 $W42X diff $OUT/$1.png $OUT/t0-visible.png $((H*91/100)) $((H*96/100)) 2>&1); dh=$(python3 $W42X diff $OUT/$1.png $OUT/t0-hidden.png $((H*91/100)) $((H*96/100)) 2>&1)
  echo "$dv" | grep -qE '^[0-9.]+$' || { echo "UNKNOWN (no screenshot diff: $(echo "$dv" | tail -1 | cut -c1-80))"; return; }
  awk -v v="$dv" -v h="$dh" 'BEGIN{ if (v+0 < 6) printf "VISIBLE (Δ to the visible bar %s, to hidden %s)", v, h; else printf "HIDDEN? (Δ to the visible bar %s, to hidden %s)", v, h }'
}
txcase42() {  # $1 — label: the scroll under touch exploration; no uiautomator from here to the verdict
  local s0 s1 r1 r2
  sleep 12; s0=$(axstate42); scap42 $1-before
  wdown42; s1=$(axstate42); scap42 $1-after; r1=$(barshot42 $1-after)
  sleep 5; scap42 $1-after5s; r2=$(barshot42 $1-after5s)
  log "  $1: before the scroll [$s0], after [$s1]; before: $(barshot42 $1-before)"
  if ! echo "$s0" | grep -q 'touchExplorationEnabled=true.*touchExploration=true' || ! echo "$s1" | grep -q 'touchExplorationEnabled=true.*touchExploration=true'; then
    log "CHECK $1: INCONCLUSIVE — touch exploration not on in both readings; bar after [$r1], +5 s [$r2]"
  else
    log "CHECK $1: bar after the wheel scroll [$r1], 5 s later [$r2] → $(case "$r1:$r2" in VISIBLE*:VISIBLE*) echo PASS;; *) echo 'FAIL — the bar hid with touch exploration on';; esac)"
  fi
}
part_w42t() {
  local b0 b1 c0 c1
  p42_common || { w30_end; return; }
  NOMEMBER42=1 prep42 new
  sec "T. The bottom bar with touch exploration (as TalkBack), verdict by screenshots — no uiautomator between turning it on and the verdict"
  catview42 Списък || log "HARNESS: catalogue list: $SU_WHY"
  wtop42; b0=$(barnow); scap42 t0-visible; c0=$(texts 40 | md5sum | cut -c1-8); wdown42; scap42 t0-hidden; b1=$(barnow); c1=$(texts 40 | md5sum | cut -c1-8)
  log "T0 control (no TalkBack, uiautomator allowed here): top [$b0] → mouse wheel down [$b1], the list moved $c0 → $c1; touch exploration now [$(axstate42)] → $(case "$b0:$b1" in VISIBLE*:HIDDEN*) echo 'control OK (visible and hidden reference screenshots taken)';; *) echo 'control NOT OK — the checks below are inconclusive';; esac)"
  wtop42
  a11y_on; touchx true
  txcase42 T1-turned-on-while-running
  wtop42
  a am force-stop $PKG; sleep 1; log "  cold start with touch exploration on, straight into the catalogue (no tap): $(catlink42)"; sleep 8
  txcase42 T2-started-with-it-on
  touchx false; a11y_off; sleep 12
  log "T3 touch exploration off again: [$(axstate42)]"; wtop42; wdown42; scap42 t3-after; log "CHECK T3 control after turning it off: $(barshot42 t3-after) (HIDDEN expected)"
  w30_end
}
part_w42c_all() {
  case "$W42C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-rel-ref.txt 2>/dev/null)
  case $PART in
    w42a*) part_w42a;; w42b*) part_w42b;; w42c*) part_w42c;; w42d*) part_w42d;;
    w42x*) part_w42x;;
    w42t*) part_w42t;;
    w42k*) part_w42k;; w42w*) part_w42w;; w42s*) part_w42s;; w42f*) part_w42f;;
  esac
  return 0
}
