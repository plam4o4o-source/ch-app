# TEMPORARY (debug/w30-check; results in emulator-results/v162perf): smoothness of 1.2.62 (wave42/integ 49f433c1) against
# 1.2.60 (v1.2.60) on a weak emulator (2 cores; API 28 with 1.5 GB, API 36 with 2 GB; software GPU). Both apps are the
# devRelease build (R8, baseline profile merged into main, compiled speed-profile after the first start), x86_64, throwaway
# key, with w38-devstamp.py --member (the demo reader of the dev flavour + TestMemberDemo — the member card answered inside
# the app; no FLAG_SECURE). 1.2.62 = org.chyavorec.app.dev, 1.2.60 = org.chyavorec.app.devb — installed side by side,
# rounds alternate. Nothing reaches the live site except the public read-only pages; no real sign-in.
# Every window: gfxinfo reset → the action (adb input only; positions found BEFORE, no uiautomator dump inside) →
# `dumpsys gfxinfo framestats` (HWUI percentiles of all frames + per-frame UI thread for the last 120); one extra round
# of 1.2.62 with a trace (Perfetto on 36, atrace text on 28; analysed by w27.py).
W42C_PARTS=" w42m_28 w42m_36x w42c_28 w42c_36x w42k_28 w42k_36x w42s_28 w42s_36x "
W20_PARTS="$W20_PARTS $W42C_PARTS"
W42P=$H_/w42p.py
P42_NEW=org.chyavorec.app.dev
P42_BASE=org.chyavorec.app.devb

v42() { case $1 in new) use_pkg $P42_NEW; MAPF=app-rel-new-mapping.txt;; base) use_pkg $P42_BASE; MAPF=app-rel-base-mapping.txt;; esac; VER=$1; [ -f "$MAPF" ] || MAPF=""; }
apk42() { case $1 in new) echo app-rel-new.apk;; base) echo app-rel-base.apk;; esac; }
m42() {  # $1 — name, $2 — s after the action, $3… — the action: one measured window
  local name=$1 secs=$2; shift 2
  sleep ${PRE:-1.2}
  [ "${TR42:-0}" = 1 ] && tr_start
  a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; sleep 0.3
  a dumpsys gfxinfo $PKG framestats > $OUT/fs27/before.txt 2>/dev/null
  a log -t PERFCHECK "'w42 $name $VER r$ROUND'"
  "$@"
  sleep $secs
  a dumpsys gfxinfo $PKG framestats > $OUT/fs27/$name.txt 2>/dev/null
  python3 $W42P gfx $OUT/fs27/$name.txt $name $VER ${ROUND:-1} $OUT/w42.csv 2>&1 | tee -a $SUM
  if [ "${TR42:-0}" = 1 ]; then
    tr_stop $name-$VER
    python3 $W27 fs $OUT/fs27/before.txt $OUT/fs27/$name.txt $name-$VER $OUT/fs.csv $OUT/fs27/$name-$VER.json 2>&1 | cut -c1-300 | tee -a $SUM
    tr_analyse $name-$VER
  fi
  rm -f $OUT/fs27/$name.txt
}
tapxy() { a input tap $1 $2; }
hswipe() { a input swipe $((W*85/100)) $1 $((W*15/100)) $1 ${2:-250}; }
hswipe_back() { a input swipe $((W*15/100)) $1 $((W*85/100)) $1 ${2:-250}; }
flings() { local i; for i in $(seq 1 ${1:-5}); do a input swipe $((W/2)) $((H*78/100)) $((W/2)) $((H*28/100)) 120; sleep 0.6; done; for i in $(seq 1 ${1:-5}); do a input swipe $((W/2)) $((H*28/100)) $((W/2)) $((H*78/100)) 120; sleep 0.6; done; }
pagescroll() { local i; for i in 1 2 3 4 5 6 7 8; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 280; sleep 0.5; done; for i in 1 2 3 4 5 6 7 8; do a input swipe $((W/2)) $((H*30/100)) $((W/2)) $((H*75/100)) 280; sleep 0.5; done; }
pull() { a input swipe $((W/2)) $((H*28/100)) $((W/2)) $((H*72/100)) 700; }
tabseq() { a input tap $T_READ; sleep 1.3; a input tap $T_PROF; sleep 1.3; a input tap $T_TODAY; sleep 1.3; }
idle42() {  # $1 — label: frames drawn in 8 s without touching (continuous redraw?)
  local f
  a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; sleep 8
  f=$(a dumpsys gfxinfo $PKG 2>/dev/null | tr -d '\r' | grep -m1 -oE 'Total frames rendered: *[0-9]+' | grep -oE '[0-9]+$')
  log "IDLE $1 [$VER]: ${f:-?} frames in 8 s without input ($([ "${f:-0}" -le 2 ] && echo 'no continuous redraw' || echo 'REDRAWS while idle'))"
}
install42() {  # both builds side by side; first start (profile installer), then speed-profile like a phone after a day
  local v
  for v in new base; do
    v42 $v; a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
    log "INSTALL $v: $(timeout 240 adb install -r $(apk42 $v) 2>&1 | tail -1) $(stat -c %s $(apk42 $v)) bytes"
    a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
  done
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
}
compile42() { local v; for v in new base; do v42 $v; a am force-stop $PKG; log "COMPILE $v: $(T=300 a cmd package compile -f -m speed-profile $PKG 2>&1 | tr -d '\r' | tail -1)"; done; }
prep42() {  # $1 — new | base: first start, warm-up, the demo reader and the demo member (asserted)
  v42 $1; CFG37=$PART-$1
  ft_app_restart; warmup
  if DEVSTAMP_PKG=$PKG reader_in38; then R42_OK=1; else R42_OK=0; log "HARNESS: the demo reader is NOT signed in for $1 — „Моето“ numbers of $1 are not comparable"; fi
  DEVSTAMP_PKG=$PKG MEMBER_REF=apk-rel-ref.txt member_in37 >/dev/null 2>&1 || true
  hub38; log "STATE $1: $(state37 | cut -c1-400)"
}
hubtop() {  # „Моето“ at the top without restarting the app (a fresh start only when something else is open)
  ready >/dev/null; tab my >/dev/null; sleep 2; top38 >/dev/null 2>&1; sleep 1; dims; dump
  has 'text="(Начало|Home)"' && has 'Тихомир Демо' || { hub38; sleep 2; dims; dump; }
}
pos42() {  # positions on „Моето“ (dump at the top, BEFORE the measured windows)
  hubtop
  MYT=$(xy --tab "$(tablabel my)" "$(tablabel more)"); HOMET=$(xy --tab "$(tablabel home)" "$(tablabel more)")
  T_TODAY=$(xy text '=Днес'); T_READ=$(xy text '=Четене'); T_PROF=$(xy text '=Профил')
  CARDY=$(python3 $W40 bounds $OUT/ui.xml 'Тихомир Демо|Читателска карта|Членска карта' center | awk '{print $2}')
  [ -n "$CARDY" ] || CARDY=$((H*30/100))
  log "POS $VER: my tab [$MYT] home [$HOMET] tabs [$T_TODAY | $T_READ | $T_PROF] card y $CARDY"
}
carousel42() {  # y of the cover carousel under „Сега чета“ (tab Днес) or „Искам да прочета“ → CARY (empty — none)
  local i b
  CARY=""
  for i in 1 2 3 4 5 6; do
    dump; b=$(python3 $W40 bounds $OUT/ui.xml 'Сега чета|Искам да прочета|Чета сега' box)
    if [ -n "$b" ]; then set -- $b; CARY=$(( $4 + H * 12 / 100 )); [ $CARY -lt $((H * 80 / 100)) ] && break; fi
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1
  done
  log "CAROUSEL $VER: header [$b] → swipe y ${CARY:-none}"
}

# ---------------------------------------------------------------- parts
p42_common() {
  helper_install; mark w30c; ime_init; anims 1
  [ -f app-rel-new.apk ] && [ -f app-rel-base.apk ] || { log "no app-rel-*.apk"; return 1; }
  grep -q 'member demo' apk-rel-ref.txt 2>/dev/null || { log "SAFETY: apk-rel-ref.txt does not say „member demo“ — stop"; return 1; }
  TR_APPS="$P42_NEW $P42_BASE"; v42 new; tr_init
  mkdir -p $OUT/fs27
  log "DEVICE: $(a getprop ro.product.model | tr -d '\r') API $SDK; cpus $(a nproc 2>/dev/null | tr -d '\r'); MemTotal $(a "grep MemTotal /proc/meminfo" | tr -d '\r' | awk '{print $2}') kB; $(a getprop ro.hardware.egl | tr -d '\r') EGL"
  install42; prep42 new; prep42 base; compile42
}
round42_my() {  # $1 — new | base
  local v=$1
  v42 $v; pos42
  [ -n "$MYT" ] && [ -n "$HOMET" ] && { a input tap $HOMET; sleep 2.5; m42 my-open 3 tapxy $MYT; }
  hubtop; m42 my-scroll 1.5 pagescroll
  hubtop; m42 my-wallet 2 eval "hswipe $CARDY 300; sleep 1.2; hswipe_back $CARDY 300"
  if [ $v = new ] && [ -n "$T_READ" ]; then hubtop; m42 my-tabs 1.5 tabseq; fi
  if [ $v = new ]; then hubtop; carousel42; [ -n "$CARY" ] && m42 my-carousel 2 eval "hswipe $CARY 300; sleep 0.9; hswipe $CARY 300; sleep 0.9; hswipe_back $CARY 300"; fi
  hubtop; m42 my-refresh 4 pull
}
part_w42m() {
  p42_common || { w30_end; return; }
  sec "M. „Моето“: open, scroll the page, wallet, tabs, cover carousel, pull to refresh (3 rounds, alternating)"
  for ROUND in 1 2 3; do for V in new base; do round42_my $V; done; done
  sec "M-T. 1.2.62 and 1.2.60 once more with a trace"
  TR42=1; ROUND=t; round42_my new; round42_my base; TR42=0
  sec "M-I. Idle: „Моето“ (wavy due line, cards) without input"
  for V in new base; do v42 $V; hubtop; idle42 my-top; [ -n "$T_READ" ] && [ $V = new ] && { a input tap $T_READ; sleep 3; idle42 my-reading; a input tap $T_TODAY; sleep 2; }; done
  sec "M-C. Checks: the tabs keep their place; wallet and carousel swipes do not take each other's gesture"
  v42 new; pos42
  if [ -n "$T_READ" ]; then a input tap $T_READ; sleep 2; a input tap $HOMET; sleep 2.5; a input tap $MYT; sleep 3; dump
    log "TABS KEEP: after Home and back the selected tab is [$(python3 $W42P tabsel $OUT/ui.xml)] (expected Четене)"; shot w42/tabs-after-return >/dev/null
    a input keyevent KEYCODE_HOME; sleep 2; launch >/dev/null; sleep 3; dump; log "TABS KEEP (app to background and back): [$(python3 $W42P tabsel $OUT/ui.xml)]"
    a input tap $T_TODAY; sleep 2; fi
  hubtop; w1=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null); carousel42
  if [ -n "$CARY" ]; then dump; c1=$(grep -oE 'content-desc="[^"]*"' $OUT/ui.xml | md5sum | cut -c1-8); hswipe $CARY 300; sleep 1.5; dump
    log "GESTURE carousel swipe: wallet [$w1] → [$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)] (must not change); carousel content $c1 → $(grep -oE 'content-desc="[^"]*"' $OUT/ui.xml | md5sum | cut -c1-8)"; shot w42/after-carousel-swipe >/dev/null; fi
  hubtop; w1=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null); hswipe $CARDY 300; sleep 1.5; dump
  log "GESTURE wallet swipe: wallet [$w1] → [$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)] (should change); $(texts 6 | cut -c1-160)"; shot w42/after-wallet-swipe >/dev/null
  python3 $W42P agg $OUT/w42.csv | tee -a $SUM > $OUT/w42-table.md
  w30_end
}
round42_card() {  # $1 — new | base: the reader card full screen, the member card (open, tilt, flip to QR)
  local v=$1 p q
  v42 $v; pos42
  hubtop; hswipe_back $CARDY 300; sleep 1.2; m42 card-open 4 tapxy $((W/2)) $CARDY; dump; log "CARD screen $v: $(texts 5 | cut -c1-160)"; [ $ROUND = 1 ] && shot w42/card-$v >/dev/null
  idle42 card-screen; back 2
  hubtop; hswipe $CARDY 300; sleep 1.5; dump; m42 member-open 4 tapxy $((W/2)) $CARDY; dump
  log "MEMBER screen $v: $(texts 5 | cut -c1-160)"; [ $ROUND = 1 ] && shot w42/member-$v >/dev/null
  m42 member-tilt 1.5 eval 'for t in 2:3:9 -3:2:9 4:-2:9 -2:-3:9 0:0:9.8; do adb emu sensor set acceleration $t >/dev/null 2>&1; sleep 0.6; done'
  idle42 member-screen
  dump; q=$(xy text '=Покажи QR кода'); [ -n "$q" ] || q=$(python3 $W40 bounds $OUT/ui.xml 'Покажи QR' center)
  if [ -n "$q" ]; then m42 member-flip 3 tapxy $q; dump; log "FLIP $v: QR shown $(has 'QR|Покажи лицето' && echo yes || echo no)"; [ $ROUND = 1 ] && shot w42/member-qr-$v >/dev/null
    p=$(xy text '=Покажи лицето на картата'); [ -n "$p" ] && { a input tap $p; sleep 2; }
  else log "FLIP $v: no „Покажи QR кода“"; fi
  back 2
}
part_w42c() {
  p42_common || { w30_end; return; }
  sec "C. Cards: the reader card full screen, the member card (open, tilt sheen, flip to QR) — 3 rounds"
  for ROUND in 1 2 3; do for V in new base; do round42_card $V; done; done
  sec "C-T. Once more with a trace"
  TR42=1; ROUND=t; round42_card new; round42_card base; TR42=0
  python3 $W42P agg $OUT/w42.csv | tee -a $SUM > $OUT/w42-table.md
  w30_end
}
catpos42() { ready >/dev/null; tab catalog >/dev/null; sleep 3; waitfor "$RX_RESULTS" 60 >/dev/null; dims; dump; CATT=$(xy --tab "$(tablabel catalog)" "$(tablabel more)"); SHELF=$(xy text '=Полица'); LIST=$(xy text '=Списък'); }
round42_cat() {
  local v=$1
  v42 $v; catpos42
  [ -n "$LIST" ] && { a input tap $LIST; sleep 2; }
  m42 cat-fling 2 flings 5
  if [ -n "$SHELF" ]; then a input tap $SHELF; sleep 2.5; m42 cat-shelf 2 flings 4; a input tap $LIST; sleep 2; fi
}
part_w42k() {
  local b1 b2 b3
  p42_common || { w30_end; return; }
  sec "K. Catalogue: fling (the bottom bar slides away and back in 1.2.62), shelf view — 3 rounds"
  for ROUND in 1 2 3; do for V in new base; do round42_cat $V; done; done
  sec "K-T. Once more with a trace"
  TR42=1; ROUND=t; round42_cat new; round42_cat base; TR42=0
  sec "K-B. The bottom bar: hides on scrolling down, returns on scrolling up and at the top; stays with touch exploration (TalkBack)"
  v42 new; catpos42; [ -n "$LIST" ] && { a input tap $LIST; sleep 2; }
  dump; b1=$(python3 $W42P bar $OUT/ui.xml $H)
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 1.5; dump; b2=$(python3 $W42P bar $OUT/ui.xml $H); shot w42/bar-after-down >/dev/null
  a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*60/100)) 400; sleep 1.5; dump; b3=$(python3 $W42P bar $OUT/ui.xml $H); shot w42/bar-after-up >/dev/null
  log "BAR 1.2.62: at the top [$b1]; after scrolling down [$b2] (expected HIDDEN); after scrolling a little up [$b3] (expected VISIBLE)"
  a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 400; sleep 1; dump; b2=$(python3 $W42P bar $OUT/ui.xml $H); tab home >/dev/null; sleep 2; dump
  log "BAR 1.2.62: hidden [$b2] → another tab [$(python3 $W42P bar $OUT/ui.xml $H)] (expected VISIBLE)"
  v42 base; catpos42; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 1.5; dump; log "BAR 1.2.60 after scrolling down: [$(python3 $W42P bar $OUT/ui.xml $H)] (1.2.60 does not hide it)"
  if [ "$SDK" -ge 33 ]; then
    v42 new; catpos42; [ -n "$LIST" ] && { a input tap $LIST; sleep 2; }
    log "WHEEL sanity (no TalkBack): $(a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,-6 2>&1 | head -1)"; sleep 1.5; dump; log "BAR after a mouse-wheel scroll, no TalkBack: [$(python3 $W42P bar $OUT/ui.xml $H)]"
    a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,10 >/dev/null 2>&1; sleep 1.5
    a11y_on; touchx true; sleep 2; catpos42
    a input mouse scroll $((W/2)) $((H/2)) --axis VSCROLL,-6 >/dev/null 2>&1; sleep 1.5; dump; log "BAR with touch exploration (as TalkBack) after a mouse-wheel scroll: [$(python3 $W42P bar $OUT/ui.xml $H)] (expected VISIBLE)"
    shot w42/bar-touch-exploration >/dev/null; touchx false; a11y_off
  else log "BAR with TalkBack: checked on API 36 only (the mouse-wheel scroll needs input scroll of API 33+)"; fi
  python3 $W42P agg $OUT/w42.csv | tee -a $SUM > $OUT/w42-table.md
  w30_end
}
cold42() {  # $1 — new | base, $2 — n: am start -W TotalTime after force-stop
  local i t all=""
  v42 $1
  for i in $(seq 1 $2); do a am force-stop $PKG; sleep 1.5; t=$(a am start -W -n $ACT 2>&1 | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+'); all="$all ${t:-?}"; sleep 4; done
  log "COLD $1: TotalTime ms [$all ]; median $(echo $all | tr ' ' '\n' | grep -E '^[0-9]+$' | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}')"
}
use5() {  # 5 minutes of use: tabs, Моето (all three tabs), cards, catalogue, news
  local t0=$SECONDS
  while [ $((SECONDS - t0)) -lt 300 ]; do
    tab home >/dev/null; sleep 2; sw_up 300; sleep 1; sw_down 300; sleep 1
    tab my >/dev/null; sleep 2.5; sw_up 300; sleep 1; sw_down 300; sleep 1
    [ -n "$T_READ" ] && { a input tap $T_READ; sleep 1.5; a input tap $T_PROF; sleep 1.5; a input tap $T_TODAY; sleep 1.5; }
    a input tap $((W/2)) $CARDY; sleep 2.5; back 1.5
    tab catalog >/dev/null; sleep 2; flings 2; tab news >/dev/null; sleep 2; sw_up 300; sleep 1
  done
}
part_w42s() {
  p42_common || { w30_end; return; }
  sec "S. Cold start: 6 per build, alternating (am start -W TotalTime)"
  for ROUND in 1 2 3; do cold42 new 2; cold42 base 2; done
  sec "S-M. Memory after five minutes of use (each build)"
  for V in new base; do v42 $V; pos42; use5; tab home >/dev/null; sleep 3
    a dumpsys meminfo $PKG > $OUT/mem-$V.txt 2>/dev/null; python3 $H_/parse.py mem $OUT/mem-$V.txt "5min-$V" | tee -a $SUM
    log "PROCESS $V: $(a pidof $PKG | tr -d '\r') alive after 5 min"; done
  w30_end
}
part_w42c_all() {
  case "$W42C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-rel-ref.txt 2>/dev/null)
  case $PART in
    w42m*) part_w42m;;
    w42c*) part_w42c;;
    w42k*) part_w42k;;
    w42s*) part_w42s;;
  esac
  return 0
}
