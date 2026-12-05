# TEMPORARY (debug/w30-type; results in emulator-results/v145perf): wave 27 / perf —
#   wa33 / wa36x — typing in the catalogue search: MAIN 638b8a33 (`base`, org.chyavorec.app.b) against the candidate
#                  wave27/perf (`x`, org.chyavorec.app): part_y of w29.sh, 8 rounds × 3 words (+ × after each, a fast
#                  word and ×), each variant in a new process, the order alternating by round.
#   cs33 / cs36x — cold start: untraced `am start -W` TotalTime of base, x and h (MAIN + w30-start.patch, DEBUG ONLY:
#                  trace sections on the startup path, org.chyavorec.app.c), CS_R rounds; then traced cold starts
#                  (Perfetto) analysed by w30.py start: phases, main-thread states, top slices, other threads.
# Loaded by run.sh after w29.sh.
W30_PARTS=" wa33 wa36x cs33 cs36x "
W20_PARTS="$W20_PARTS $W30_PARTS"
W30PY=$H_/w30.py

v_use() {  # $1 — variant label → PKG/ACT and VFLAGS (w29.sh + h: the hooked MAIN build, org.chyavorec.app.c)
  case $1 in
    base) use_pkg org.chyavorec.app.b; VFLAGS="";;
    m|h) use_pkg org.chyavorec.app.c; VFLAGS="";;
    x) use_pkg org.chyavorec.app; VFLAGS="";;
    x-*) use_pkg org.chyavorec.app; VFLAGS=$(echo "${1#x-}" | tr '+' ',');;
  esac
}

# One cold start: all three stopped, then `am start -W` of the variant; the output appended to $2.
cs_once() {  # $1 — variant, $2 — file
  v_use $1; v_stop; a input keyevent KEYCODE_HOME; sleep 3
  a am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $ACT 2>&1 | tr -d '\r' \
    | grep -E "Status|LaunchState|TotalTime|WaitTime" | tr '\n' ' ' | tee -a $2; echo | tee -a $2
  sleep ${CS_AFTER:-6}
}
# One traced cold start: Perfetto from before the start to CS_TRACE_S after it.
cs_traced() {  # $1 — variant, $2 — index
  local v=$1 i=$2 f n tot
  v_use $v; v_stop; a input keyevent KEYCODE_HOME; sleep 3
  tr_start
  a log -t PERFCHECK "'w30 cold $v@$i'"
  tot=$(a am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $ACT 2>&1 | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+')
  sleep ${CS_TRACE_S:-5}
  n="cold-$v@$i"
  tr_stop "$n"
  f="$OUT/tr/$n.pftrace"
  [ -s "$f" ] || { log "C $n: no trace"; return 0; }
  timeout 300 python3 $W30PY start "$f" $PKG "$v@$i" $OUT/cs.csv "$tot" 2>&1 | cut -c1-1400 | tee -a $SUM
  # The first two traces of each variant are kept (gzip) for a closer look, within TRKEEP_MB.
  if [ "$i" -le 2 ] && [ $(du -sm $OUT/tr | cut -f1) -lt $TRKEEP_MB ]; then gzip -9 -f "$f"; TRKEPT=$((TRKEPT + 1)); else rm -f "$f"; fi
}
part_cs() {
  local r v i
  w29_setup
  TRKEEP_MB=60
  log "the starts: $(cat apk-*ref.txt 2>/dev/null | tr '\n' ';')"
  sec "C0. Warm-up: one cold start of each variant (not counted)"
  for v in base x h; do cs_once $v $OUT/start-warmup.txt; done
  for r in $(seq 1 ${CS_R:-14}); do
    sec "C$r. Round $r: an untraced cold start (am start -W) of each variant, the order alternating"
    for v in $(w_order $r base x h); do cs_once $v $OUT/start-$v.txt; done
  done
  sec "CT. Traced cold starts (Perfetto): h (MAIN with the startup sections) ×${CS_TH:-6}, base and x ×${CS_TX:-3}"
  for i in $(seq 1 ${CS_TH:-6}); do cs_traced h $i; done
  for i in $(seq 1 ${CS_TX:-3}); do cs_traced base $i; cs_traced x $i; done
  sec "CZ. Totals (untraced cold starts; base = MAIN 638b8a33, x = candidate, h = MAIN + trace sections)"
  for v in base x h; do python3 $W30PY totals "$v" $OUT/start-$v.txt | tee -a $SUM; done
  python3 $W30PY agg $OUT/cs.csv 2>&1 | tee $OUT/table-cs.md | tee -a $SUM
  log "CRASH: FATAL $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt); ANR $(grep -c 'ANR in org.chyavorec' $OUT/logcat-live.txt); traces kept: $TRKEPT"
  use_pkg org.chyavorec.app
}

part_w30() {
  case "$W30_PARTS" in *" $PART "*) ;; *) return 1;; esac
  case $PART in
    wa*) W29VARS_TY="base x"; W29R_TY=${W29R_TY:-8}; part_y;;
    cs*) part_cs;;
  esac
  return 0
}
