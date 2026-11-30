# TEMPORARY (debug/w29-type; results in emulator-results/v143type): typing in the catalogue search after 1.2.43 —
# main-thread CPU per frame while typing / clearing with ×, and Back from a book, BASE (org.chyavorec.app.b) against
# NEW (org.chyavorec.app), and for NEW the variants behind launch flags (`--es w29 <flag,flag>`) when NEW is built
# with the experimental patch (w29-exp.patch). A variant label: base | x (NEW without flags) | x-<flag>+<flag>.
# Measured as in w28.sh (a Perfetto trace of one interaction, CPU (Running) per doFrame), analysed by w29.py
# (+ the counts of the W29 trace markers of the experimental build, the whole main-thread CPU of the window).
# Loaded by run.sh after w28.sh.
W29_PARTS=" ya33 ya36x ys33 ys36x yb33 yb36x yc33 yc36x za33 za36x zs33 zs36x zb33 zb36x "
W20_PARTS="$W20_PARTS $W29_PARTS"
W29PY=$H_/w29.py
W29VARS_TY=${W29VARS_TY:-"base x x-old x-fo x-nr x-sx"}
W29VARS_BK=${W29VARS_BK:-"base x x-fo x-old"}
[ -f $H_/w29-vars.sh ] && . $H_/w29-vars.sh

# The final A/B: a third build (MAIN 474be274, org.chyavorec.app.c, variant label m) next to BASE and NEW.
v_use() {  # $1 — variant label → PKG/ACT and VFLAGS (overrides w28.sh: + m)
  case $1 in
    base) use_pkg org.chyavorec.app.b; VFLAGS="";;
    m) use_pkg org.chyavorec.app.c; VFLAGS="";;
    x) use_pkg org.chyavorec.app; VFLAGS="";;
    x-*) use_pkg org.chyavorec.app; VFLAGS=$(echo "${1#x-}" | tr '+' ',');;
  esac
}
v_stop() { a am force-stop org.chyavorec.app; a am force-stop org.chyavorec.app.b; a am force-stop org.chyavorec.app.c; }
w29_setup() {  # w_setup (NEW + BASE), and the MAIN build when app-mid.apk is there
  if [ -f app-mid.apk ]; then
    timeout 240 adb install -r app-mid.apk 2>&1 | tail -1
  fi
  w_setup
  if [ -f app-mid.apk ]; then
    TR_APPS="org.chyavorec.app org.chyavorec.app.b org.chyavorec.app.c"; tr_init; MAPF=""
    sec "S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile"
    v_use m
    a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
    log "S m: $(ver)"
    launch >/dev/null; sleep 8; ready >/dev/null
    tab catalog >/dev/null; waitfor "$RX_RESULTS" 150 && log "S m: catalogue after ${WAITED} ms" || log "S m: NO catalogue results"
    tab news >/dev/null; sleep 4; tab my >/dev/null; sleep 3; tab more >/dev/null; sleep 3; tab home >/dev/null; sleep 3
    x_compile
    v_use x; launch >/dev/null; sleep 6; ready >/dev/null
  fi
}
w29_ime() {  # the test IME enabled and selected (retried: right after the install it is sometimes not listed yet)
  local i
  for i in 1 2 3 4 5 6; do
    a ime list -s 2>/dev/null | tr -d '\r' | grep -q 'org.pc.helper/.Ime' && break
    sleep 5; a ime enable org.pc.helper/.Ime >/dev/null 2>&1
  done
  for i in 1 2 3; do
    ime_use pc
    [ "$(a settings get secure default_input_method | tr -d '\r')" = org.pc.helper/.Ime ] && return 0
    sleep 5
  done
  log "WARN: the test IME is not selected — typing will not reach the app"
}
v29_launch() {  # a new process of the current variant (v_use of w28.sh: PKG/ACT, VFLAGS), on Home
  v_stop; sleep 1
  a am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $ACT ${VFLAGS:+--es w29 $VFLAGS} >/dev/null 2>&1
  sleep 7; ready >/dev/null; sleep 1.5
}
# One measured interaction: $1 — name (<kind>@<variant>@r<round>[-<i>]), $2 — s after the action, $3… — the action.
wm29() {
  local name=$1 secs=$2 rc mb f; shift 2
  sleep 1.5
  tr_start
  a log -t PERFCHECK "'w29 $name'"
  "$@"
  sleep $secs
  tr_stop "$name"
  f="$OUT/tr/$name.pftrace"
  [ -s "$f" ] || { log "M $name: no trace"; return 0; }
  timeout 300 python3 $W29PY meas "$f" $PKG "$name" $OUT/m.csv "$MAPF" 2>&1 | cut -c1-600 | tee -a $SUM; rc=${PIPESTATUS[0]}
  mb=$(( $(du -sm $OUT/tr | cut -f1) ))
  if [ "$rc" = 3 ] && [ $mb -lt $TRKEEP_MB ]; then gzip -9 -f "$f"; TRKEPT=$((TRKEPT + 1)); else rm -f "$f"; fi
}
wt29() { if [ -z "$3" ]; then log "SKIP $1: no position"; return 1; fi; wm29 "$1" $2 tapxy $3; }
w29_speed() {  # both apps fully compiled (-m speed): the code without the differences of the profiles
  local p
  for p in org.chyavorec.app org.chyavorec.app.b org.chyavorec.app.c; do
    a pm path $p >/dev/null 2>&1 || continue
    a am force-stop $p; log "X compile $p (speed): $(T=600 a cmd package compile -m speed -f $p 2>&1 | tr -d '\r' | tail -1)"
  done
}
w29_end() {
  sec "Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant"
  python3 $W29PY agg $OUT/m.csv 2>&1 | tee $OUT/table.md | tee -a $SUM
  log "CRASH new: FATAL $(grep -A3 'FATAL EXCEPTION' $OUT/logcat-live.txt | grep -c 'Process: org.chyavorec.app,'), base: FATAL $(grep -A3 'FATAL EXCEPTION' $OUT/logcat-live.txt | grep -c 'Process: org.chyavorec.app.b,'); ANR $(grep -c 'ANR in org.chyavorec' $OUT/logcat-live.txt); traces kept: $TRKEPT"
  all_sheets >/dev/null 2>&1 || true
  use_pkg org.chyavorec.app
}

# ---------------------------------------------------------------- typing and × (clear)
y_round() {  # $1 — variant, $2 — round
  local v=$1 r=$2 k w n secs CLR SEARCH
  v_use $v; v29_launch
  w_catalog; dump
  SEARCH=$(xy text "$L_SEARCH"); [ -n "$SEARCH" ] || SEARCH=$(xy class EditText)
  a input tap $SEARCH; sleep 2
  k=0
  # a letter every 350 ms (each letter searched: the debounce is 200 ms), then ×
  for w in приказ любов мария; do
    k=$((k + 1)); n=$(python3 -c "import sys; print(len(sys.argv[1]))" "$w"); secs=$(python3 -c "print(2.5 + $n * 0.35)")
    wm29 "type@$v@r$r-$k" $secs ime_type "$w" 350
    dump; log "  after type '$w' ($v): $(rcount) results"
    CLR=$(xy content-desc '=Изчисти|=Clear')
    wt29 "clear@$v@r$r-$k" 3 "$CLR"
  done
  # fast typing: a letter every 120 ms (the debounce joins letters), then ×
  wm29 "typef@$v@r$r" 3.5 ime_type приказка 120
  dump; log "  after fast type ($v): $(rcount) results"
  CLR=$(xy content-desc '=Изчисти|=Clear')
  wt29 "clearf@$v@r$r" 3 "$CLR"
}
part_y() {
  local r v
  helper_install; ime_init
  w29_setup
  case $PART in ys*|zs*) w29_speed;; esac
  w29_ime
  for r in $(seq 1 ${W29R_TY:-4}); do
    sec "T$r. Round $r: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×"
    for v in $(w_order $r $W29VARS_TY); do y_round $v $r; done
  done
  ime_use default
  w29_end
}

# ---------------------------------------------------------------- Back from a book
yb_round() {  # $1 — variant, $2 — round
  local v=$1 r=$2 i p
  v_use $v; v29_launch
  w_catalog; dump
  for i in 1 2 3; do
    dump; p=$(python3 $H_/find.py $OUT/ui.xml --clickables $(results_top) $((H * 8 / 10)) 100 | sed -n ${i}p)
    [ -n "$p" ] || { log "  no row $i ($v)"; continue; }
    a input tap $p; sleep 4.5
    wm29 "book-back@$v@r$r-$i" 3.5 a input keyevent 4
    dump; has "$RX_RESULTS" || { log "  (not back on the list: $(texts 6 | cut -c1-160))"; ready >/dev/null; w_catalog; }
  done
}
part_yb() {
  local r v
  w29_setup
  for r in $(seq 1 ${W29R_BK:-4}); do
    sec "B$r. Round $r: per variant a new process, Каталог, then rows 1-3: open, Back (measured)"
    for v in $(w_order $r $W29VARS_BK); do yb_round $v $r; done
  done
  w29_end
}

part_w29() {
  case "$W29_PARTS" in *" $PART "*) ;; *) return 1;; esac
  # z* — the final A/B: BASE against NEW (the fix, no patch, no flags), more rounds
  # yc* — the cheap wins for typing itself (NEW with w29-exp2.patch: hp, st on top of the flags of w29-exp.patch)
  case $PART in yc*) W29VARS_TY="base x x-hp x-st x-hp+st x-hp+st+sx";; esac
  case $PART in z*) W29VARS_TY="base m x"; W29VARS_BK="base m x"; W29R_TY=${W29R_TY:-8}; W29R_BK=${W29R_BK:-6};; esac
  case $PART in ya*|ys*|yc*|za*|zs*) part_y;; yb*|zb*) part_yb;; esac
  return 0
}
