# TEMPORARY (debug/w30-check; results in emulator-results/v164): the 1.2.64 candidate (wave44/integ 5bfa4c72 — Sofia Sans,
# 10 icons, three micro motions, the Canvas „living book“) against the released 1.2.63 (v1.2.63 = 7219eb2b).
# Same builds as v162perf: devRelease org.chyavorec.app.dev (R8, the baseline profile, speed-profile), x86_64, throwaway key,
# w38-devstamp.py --member (the demo reader — DemoInvLibServices, nothing leaves the app; the member card answered inside
# the app). Each build alone; both demo sign-ins asserted before measuring. Lessons of v162perf: no uiautomator while an
# idle / motion verdict depends on it (screenshots and gfxinfo only, ≥ 5 s after the last dump), screenshots for motion.
# The catalogue (katalog.json) is a public read-only GET; the slow network is the emulator's own (adb emu network speed/delay).
# Uses the functions of w42c.sh (meas42, prep42, member42, su_*, catview42, idle5 …).
W44C_PARTS=" v4f_26 v4f_36x v4e_26 v4e_36x v4d_26 v4d_36x v4a_26 v4a_36x v4b_26 v4b_36x v4c_26 v4c_36x p4s_28 p4s_36x p4m_28 p4m_36x p4k_28 p4k_36x p4f_28 p4f_36x "
W20_PARTS="$W20_PARTS $W44C_PARTS"
W44P=$H_/w44p.py
CATKEYS44="catalog:katalog.json catalog:fetchedAt catalog:meta catalog:home:2"

netslow() { log "  network slow: $(adb emu network speed gprs 2>&1 | tr -d '\r' | head -1) / $(adb emu network delay gprs 2>&1 | tr -d '\r' | head -1)"; }
netfast() { log "  network full: $(adb emu network speed full 2>&1 | tr -d '\r' | head -1) / $(adb emu network delay none 2>&1 | tr -d '\r' | head -1)"; }
catclear44() {  # only the catalogue cache (the index database and the cached katalog.json + its meta/summary); everything else stays
  local k h n=0
  a am force-stop $PKG; sleep 1
  a "rm -f /data/data/$PKG/databases/catalog-index.db /data/data/$PKG/databases/catalog-index.db-wal /data/data/$PKG/databases/catalog-index.db-shm /data/data/$PKG/databases/catalog-index.db-journal"
  for k in $CATKEYS44; do h=$(printf '%s' "$k" | sha256sum | cut -c1-64); a "rm -f /data/data/$PKG/no_backup/cache/public/$h.json" && n=$((n + 1)); done
  log "  catalogue cache cleared (index db + $n cache keys); left: $(a "ls /data/data/$PKG/databases/ 2>/dev/null | tr '\n' ' '" | tr -d '\r' | cut -c1-120)"
}
burst44() {  # $1 — label, $2 — seconds: screenshots as fast as adb allows, named by ms since the start → $OUT/b44/$1/
  local t0 t d=$OUT/b44/$1-$VER i=0
  rm -rf $d; mkdir -p $d; a "rm -rf /sdcard/b44; mkdir -p /sdcard/b44" >/dev/null 2>&1; t0=$(now_ms)
  while [ $(( $(now_ms) - t0 )) -lt $(( $2 * 1000 )) ]; do t=$(( $(now_ms) - t0 )); a screencap -p /sdcard/b44/$t.png >/dev/null 2>&1; i=$((i + 1)); done
  timeout 120 adb pull /sdcard/b44/. $d/ >/dev/null 2>&1
  BURSTN=$i
}
bookline44() {  # $1 — label: the book timeline of a burst; the frame with the most book → shots/w44/$2.png
  local r best
  r=$(python3 $W44P book $OUT/b44/$1-$VER ${BOOKMIN:-0} 2>&1); echo "$r" > $OUT/b44/$1-$VER.txt
  BOOKSUM=$(echo "$r" | grep '^BOOK' | head -1); best=$(echo "$r" | grep '^BEST' | awk '{print $2}')
  log "  burst $1 ($BURSTN frames): $BOOKSUM"
  echo "$r" | grep -E '^  t=' | head -40 | tr '\n' ' ' | cut -c1-900 | sed 's/^/    /' >> $SUM
  [ -n "${2:-}" ] && [ -n "$best" ] && { mkdir -p $OUT/shots/w44; cp $OUT/b44/$1-$VER/$best $OUT/shots/w44/$2.png; }
  mkdir -p $OUT/shots/w44/b44-$1-$VER; ls $OUT/b44/$1-$VER | sort -n | awk -v k=${BOOKEVERY:-2} 'NR % k == 1 || k == 1' | head -${BOOKMAX:-16} | while read f; do cp $OUT/b44/$1-$VER/$f $OUT/shots/w44/b44-$1-$VER/; done
}
scap44() { mkdir -p $OUT/shots/w44; a screencap -p /sdcard/s44.png; timeout 30 adb pull /sdcard/s44.png $OUT/shots/w44/$1.png >/dev/null 2>&1; }
both44() {  # $1 — new | base: prep (alone) with the demo reader AND member asserted (a second member attempt if needed)
  prep42 $1
  if [ "${M42_OK:-0}" != 1 ]; then
    VER=new member42 || true; VER=$1  # 1.2.63 has the „Профил“ tab too (since 1.2.62): the same way for both builds
    hub38; case "$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)" in none*|'') M42_OK=0;; *) M42_OK=1;; esac
  fi
  log "SIGNED-IN $1: demo reader $([ "${R42_OK:-0}" = 1 ] && echo yes || echo NO), demo member $([ "${M42_OK:-0}" = 1 ] && echo yes || echo NO) $([ "${R42_OK:-0}${M42_OK:-0}" = 11 ] && echo '— both confirmed' || echo '— HARNESS: not both; rows of this build are marked')"
}
loads44() {  # $1 — label, $2 — seconds: the catalogue tab tapped with gfxinfo reset → burst → frames of the load window
  local f
  a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; a dumpsys gfxinfo $PKG framestats > $OUT/fs27/before.txt 2>/dev/null
  a input tap $CATT; burst44 $1 $2
  a dumpsys gfxinfo $PKG framestats > $OUT/fs27/$1.txt 2>/dev/null
  python3 $W42P gfx $OUT/fs27/$1.txt ${1%%-r*} $VER ${ROUND:-1} $CSV42 OK 2>&1 | tee -a $SUM
}
loadsi44() {  # $1 — label, $2 — seconds: the catalogue opened by its pinned-shortcut intent (no tab tap, the burst starts at once)
  a dumpsys gfxinfo $PKG reset >/dev/null 2>&1; a dumpsys gfxinfo $PKG framestats > $OUT/fs27/before.txt 2>/dev/null
  a am start -a org.chyavorec.app.PIN_SHORTCUT -d chyavorec://app/catalog -n $ACT >/dev/null 2>&1; burst44 $1 $2
  a dumpsys gfxinfo $PKG framestats > $OUT/fs27/$1.txt 2>/dev/null
  python3 $W42P gfx $OUT/fs27/$1.txt ${1%%-r*} $VER ${ROUND:-1} $CSV42 OK 2>&1 | tee -a $SUM
}
cattab44() { dims; dump; CATT=$(xy --tab "$(tablabel catalog)" "$(tablabel more)"); [ -n "$CATT" ] || CATT="$((W*30/100)) $((H*95/100))"; }

# ---------------------------------------------------------------- v4a: the catalogue's living book (functional, 26 / 36)
part_v4a() {  # run 2: a slower network (gprs) and the catalogue opened at once by its intent — run 1 opened it ~15 s after the start, when the list had already arrived
  local s
  p42_common || { w30_end; return; }
  mkdir -p $OUT/shots/w44 $OUT/b44
  sec "A1. Clean install, slow network (gprs): the first catalogue load — the large book once, then the list at once"
  install42 new; netslow; launch >/dev/null; sleep 4; dismiss >/dev/null
  BOOKMIN=1200 loadsi44 cat-first-large-r1 40; BOOKMIN=1200 bookline44 cat-first-large-r1 owner-catalog-large-book; s=$BOOKSUM
  dims; waitfor "$RX_RESULTS" 240 >/dev/null; log "  the list after $(( 40 + ${WAITED:-0} / 1000 )) s: $(has "$RX_RESULTS" && echo shown || echo 'NOT shown')"; scap44 catalog-list-after-large
  sleep 6; idle5 catalogue-list-after-large
  log "CHECK A1 large book on the first catalogue load: $(case "$s" in *'seen in'*) echo "PASS? book seen — $s (the list replaced it: see b44 frames)";; *) echo "no book seen — $s";; esac)"
  sec "A2. Second start after clearing ONLY the catalogue cache, slow network: the small book, not the large one"
  catclear44; BOOKMIN=1200 loadsi44 cat-second-small-r1 40; BOOKMIN=1200 bookline44 cat-second-small-r1 owner-catalog-small-book; s=$BOOKSUM
  dims; waitfor "$RX_RESULTS" 240 >/dev/null; sleep 6; idle5 catalogue-list-after-small
  log "CHECK A2 small book after clearing the catalogue cache: $s (large ≈ 5–9 % of the middle, small ≈ 1–3 %)"
  sec "A3. Fast network, the catalogue already on the phone (a normal next start): no flash of a book"
  netfast; a am force-stop $PKG; sleep 1; BOOKMIN=1200 loadsi44 cat-cached-fast-r1 10; BOOKMIN=1200 bookline44 cat-cached-fast-r1
  log "CHECK A3 no book flash with the catalogue on the phone: $(case "$BOOKSUM" in *'not seen'*) echo "PASS — $BOOKSUM";; *) echo "FAIL? — $BOOKSUM";; esac)"
  sec "A4. Fast network, catalogue cache cleared: a book only if the load is felt (> 200 ms)"
  catclear44; BOOKMIN=1200 loadsi44 cat-cleared-fast-r1 20; BOOKMIN=1200 bookline44 cat-cleared-fast-r1
  log "  A4 (information): $BOOKSUM"
  w30_end
}

# ---------------------------------------------------------------- v4b: update 1.2.63 → candidate keeps the data (26 / 36)
part_v4b() {
  local s0 s1 w0 w1
  p42_common || { w30_end; return; }
  sec "B. 1.2.63 with the demo reader, member and „Искам да прочета“ → adb install -r the candidate (data kept) → starts, same state"
  both44 base; want42
  hub38; s0=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null); su_tabs >/dev/null 2>&1 && { a input tap $T_READ; sleep 3; dump; }; w0=$(grep -oE '(text|content-desc)="[^"]*Всички \([0-9]+\)[^"]*"' $OUT/ui.xml | head -1)
  log "BEFORE (1.2.63): wallet [$s0]; reader $(has 'Тихомир Демо' && echo yes || echo no); want-to-read [$w0]"; scap44 update-before
  v42 new; mark w44-update
  log "UPDATE: $(timeout 240 adb install -r $APK42 2>&1 | tail -1); $(a dumpsys package $PKG | tr -d '\r' | grep -m1 versionName | tr -s ' ')"
  launch >/dev/null; sleep 8; dismiss >/dev/null; ready >/dev/null; hub38; s1=$(python3 $W37 seg $OUT/ui.xml 2>/dev/null)
  su_tabs >/dev/null 2>&1 && { a input tap $T_READ; sleep 3; dump; }; w1=$(grep -oE '(text|content-desc)="[^"]*Всички \([0-9]+\)[^"]*"' $OUT/ui.xml | head -1)
  log "AFTER (1.2.64): wallet [$s1]; reader $(has 'Тихомир Демо' && echo yes || echo no); want-to-read [$w1]; in front $(fg | cut -c1-60)"; scap44 update-after
  log "CHECK B update keeps the data and starts: $([ -n "$s1" ] && [ "$s0" = "$s1" ] && [ "$w0" = "$w1" ] && infront42 && echo PASS || echo 'FAIL? (compare BEFORE/AFTER)')"
  sec "B2. The catalogue after the update (data cached): no large book expected"
  ready >/dev/null; tab home >/dev/null; sleep 1; cattab44; loads44 cat-after-update-r1 10; bookline44 cat-after-update-r1
  log "  B2 (information): $BOOKSUM"
  w30_end
}

# ---------------------------------------------------------------- v4c: snackbar, year, widget link, search, renew, idle, owner shots
openyear44() {  # „Моята читателска година“ from „Моето“ › Днес
  su_hub || return 1
  bring_any 'Моята читателска година' 12 || { log "  (no „Моята читателска година“ on Днес: $(texts 6 | cut -c1-120))"; return 1; }
  a input tap $P_FOUND
}
inv44() {  # a catalogue inventory number from the phone's own catalogue copy
  local h v
  v=$(a "sqlite3 /data/data/$PKG/databases/catalog-index.db 'select inv from catalog_books limit 1 offset 7' 2>/dev/null" | tr -d '\r' | grep -oE '^[0-9]+$' | head -1)
  if [ -z "$v" ]; then h=$(printf '%s' 'catalog:katalog.json' | sha256sum | cut -c1-64); v=$(a "head -c 20000 /data/data/$PKG/no_backup/cache/public/$h.json" | grep -oE '"inv" *: *[0-9]+' | sed -n 8p | grep -oE '[0-9]+$'); fi
  echo "$v"
}
openlink44() { a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link "$1" 2>&1 | tr -d '\r' | grep -E 'Status|Error' | head -1; }
part_v4c() {
  local p q s1 s2 inv b d
  p42_common || { w30_end; return; }
  both44 new; mkdir -p $OUT/shots/w44 $OUT/b44
  sec "C3. Add a book to „Искам да прочета“: the snackbar with the small book and the tick (screenshots)"
  catview42 Списък >/dev/null 2>&1; a input tap $((W/2)) $((H*55/100)); sleep 4
  if bring_any '=Искам да прочета' 8; then
    a input tap $P_FOUND; d=$OUT/b44/snack; mkdir -p $d
    for q in 300 900 1600 2600; do a screencap -p /sdcard/sn.png; timeout 20 adb pull /sdcard/sn.png $d/$q.png >/dev/null 2>&1; done
    cp $d/900.png $OUT/shots/w44/owner-snackbar.png; for q in 300 1600 2600; do cp $d/$q.png $OUT/shots/w44/snackbar-$q.png; done
    dump; log "CHECK C3 snackbar: $(has 'Добавена в „Искам да прочета“|Първата ти книга в „Искам да прочета“' && echo 'PASS (the snackbar text; the small book and the tick: see shots/w44/owner-snackbar + snackbar-*)' || echo "the snackbar text not in the dump after ~4 s (it may have gone) — see the screenshots: $(texts 5 | cut -c1-120)")"
    back 2
  else log "CHECK C3 snackbar: NOT RUN — no „Искам да прочета“ on the book page"; fi
  sec "C4. „Моята читателска година“: the first slide plays, the next slides work, Back works"
  if openyear44; then
    d=$OUT/b44/year; mkdir -p $d; for q in 400 1400 3000; do sleep 0.6; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $d/$q.png >/dev/null 2>&1; done
    cp $d/3000.png $OUT/shots/w44/owner-year-first-slide.png
    s1=$(python3 $W44P strip $d/400.png $d/3000.png 0.2 0.7 2>&1); log "  year first slide: 0.4 s → 3 s the middle changed by $s1 (the book plays)"
    idle5 year-first-slide-after-3s; log "  (the story auto-advances every 5.5 s with a progress bar — YearStory SLIDE_MS; frames while it plays are by design)"
    a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $d/s1.png >/dev/null 2>&1
    a input tap $((W*88/100)) $((H/2)); sleep 2.5; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $d/s2.png >/dev/null 2>&1
    a input tap $((W*88/100)) $((H/2)); sleep 2.5; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $d/s3.png >/dev/null 2>&1
    cp $d/s2.png $OUT/shots/w44/year-slide-2.png; cp $d/s3.png $OUT/shots/w44/year-slide-3.png
    s1=$(python3 $W44P strip $d/s1.png $d/s2.png 0.15 0.85 2>&1); s2=$(python3 $W44P strip $d/s2.png $d/s3.png 0.15 0.85 2>&1)
    sleep 50; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $d/end.png >/dev/null 2>&1; cp $d/end.png $OUT/shots/w44/year-after-50s.png; idle5 year-after-the-last-slide
    back 2; dump; b=$(has 'Тихомир Демо' && echo 'back on „Моето“' || echo "after Back: $(texts 4 | cut -c1-100)")
    log "CHECK C4 year: slide 1→2 changed by $s1, 2→3 by $s2; Back: $b → $(awk -v a="$s1" -v c="$s2" 'BEGIN{ if (a+0 > 5 && c+0 > 5) print "slides advance"; else print "slides did NOT change?" }'); $(echo "$b" | grep -q 'back on' && echo 'Back PASS' || echo 'Back FAIL?')"
  else log "CHECK C4 year: NOT RUN — no entry"; fi
  sec "C5. The widget link book-of-the-day/<inv> (the widget's own PendingIntent: OPEN_LINK to the non-exported alias), and the old link"
  inv=$(inv44); log "  inv $inv"
  if [ -n "$inv" ]; then
    for p in "book-of-the-day/$inv" "catalog/book/$inv"; do
      a am force-stop $PKG; sleep 1; log "  $p: $(openlink44 "$p")"; sleep 5; d=$(echo "$p" | cut -d/ -f1)
      scap44 widget-$d; [ "$d" = book-of-the-day ] && cp $OUT/shots/w44/widget-$d.png $OUT/shots/w44/owner-widget-book-page.png
      dump; s1=$(has 'Книга на деня' && echo 'label „Книга на деня“' || echo 'no label'); q=$(texts 4 | cut -c1-120)
      back 2; dump; s2=$(texts 4 | cut -c1-120)
      log "CHECK C5 $p: [$s1] on [$q]; after one Back: [$s2] → $([ "$q" != "$s2" ] && echo 'the book page is gone after one Back (opened once)' || echo 'STILL the same page after Back (opened twice?)')"
    done
  else log "CHECK C5: NOT RUN — no inventory number"; fi
  sec "C6. Home search: lens → arrow on opening, the arrow closes the search, arrow → lens; again with animator scale 0"
  for sc in 1 0; do
    anims $sc; front42 >/dev/null; su_home >/dev/null; p=$(xy text 'Търси книга'); [ -n "$p" ] || p=$(xy content-desc 'Търси')
    [ -n "$p" ] || { log "CHECK C6 (scale $sc): NOT RUN — no search bar"; continue; }
    scap44 search-closed-s$sc; a input tap $p; d=$OUT/b44/search-s$sc; mkdir -p $d
    for q in 1 2 3 4; do a screencap -p /sdcard/q.png; timeout 20 adb pull /sdcard/q.png $d/$q.png >/dev/null 2>&1; done
    sleep 1.5; scap44 search-open-s$sc; [ $sc = 1 ] && cp $OUT/shots/w44/search-open-s1.png $OUT/shots/w44/owner-home-search-open.png
    s1=$(python3 $W44P strip $d/1.png $OUT/shots/w44/search-open-s$sc.png 0.03 0.12 0 0.2 2>&1)
    dump; q=$(xy content-desc '=Назад|=Back' --maxy $((H/5)))
    if [ -n "$q" ]; then a input tap $q; sleep 2; dump; b=$(has 'Търси книга' && ! has 'content-desc="Назад"' && echo closed || echo "NOT closed: $(texts 4 | cut -c1-80)"); scap44 search-closed-again-s$sc
      s2=$(python3 $W44P strip $OUT/shots/w44/search-closed-s$sc.png $OUT/shots/w44/search-closed-again-s$sc.png 0.03 0.14 0 0.25 2>&1)
      log "CHECK C6 (animator scale $sc): opened → the back arrow „Назад“ present; first frame after the tap vs the end state (icon corner) Δ $s1 $([ $sc = 0 ] && echo '(scale 0: expected ~0 — end state at once)'); the arrow closes the search: $b; the closed bar vs before Δ $s2 (lens back)"
    else log "CHECK C6 (animator scale $sc): FAIL? no „Назад“ after opening: $(texts 4 | cut -c1-100)"; back 2; fi
  done
  if openyear44; then sleep 1; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $OUT/b44/year-s0-a.png >/dev/null 2>&1; sleep 2; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $OUT/b44/year-s0-b.png >/dev/null 2>&1
    log "CHECK C6 living book with animator scale 0 (year first slide): 1 s → 3 s the middle changed by $(python3 $W44P strip $OUT/b44/year-s0-a.png $OUT/b44/year-s0-b.png 0.2 0.7 2>&1) (≈ 0 = a still picture)"; cp $OUT/b44/year-s0-b.png $OUT/shots/w44/year-scale0.png; idle5 year-scale0; back 2; fi
  anims 1
  sec "C7. „Удължи срока“ on a demo loan (DemoInvLibServices — inside the app): the arrow in the chip once, nothing keeps moving"
  if loansx; then scap44 owner-moite-knigi
    if bring_any '=Удължи срока' 12 || bring_any 'Удължи срока на' 4; then
      a input tap $P_FOUND; sleep 1; dump; q=$(xy text '=Удължи' --last); has 'Удължаване на|За всяка книга' && [ -n "$q" ] && { a input tap $q; sleep 1; }
      d=$OUT/b44/renew; mkdir -p $d; for q in 1 2 3 4; do a screencap -p /sdcard/r.png; timeout 20 adb pull /sdcard/r.png $d/$q.png >/dev/null 2>&1; done
      idle5 loans-after-renewal; scap44 renew-after; sleep 6; idle5 loans-12s-after-renewal; dump
      log "CHECK C7 renew: chip $(has 'Заявено удължаване' && echo '„Заявено удължаване · чака библиотеката“ shown' || echo NOT shown); idle after: $IDLEF frames in 5 s → $([ "$IDLEF" = 0 ] && has 'Заявено удължаване' && echo PASS || echo 'see the shots')"
    else log "CHECK C7 renew: NOT RUN — no „Удължи срока“ on „Моите книги“: $(texts 10 | cut -c1-200)"; fi
  else log "CHECK C7 renew: NOT RUN — „Моите книги“ not reached"; fi
  sec "C8. Idle frames (5 s, ≥ 5 s after the last dump): Начало, Каталог (list), Моето Днес / Четене"
  su_home >/dev/null; idle5 nachalo
  catview42 Списък >/dev/null 2>&1; idle5 katalog-list
  su_tabs >/dev/null 2>&1; idle5 moeto-dnes; [ -n "$T_READ" ] && { a input tap $T_READ; idle5 moeto-chetene; }
  sec "C9. Owner screenshots: Още, a news article"
  ready >/dev/null; tab more >/dev/null; sleep 3; scap44 owner-oshte
  if su_news; then p=$(python3 $W40 bounds $OUT/ui.xml 'СЪБИТИЕ|НОВИНА|БИБЛИОТЕКА' center 2>/dev/null | head -1); [ -n "$p" ] || p="$((W/2)) $((H*60/100))"; a input tap $p; sleep 5; scap44 owner-news-article; back 2; fi
  w30_end
}

# ---------------------------------------------------------------- performance (API 28 / 36): 1.2.64 vs 1.2.63, each alone, median of 3
search44() { a input tap $SRCH; sleep 1.5; a input keyevent KEYCODE_BACK; sleep 1.5; }
su_search44() { su_home || return 1; SRCH=$(xy text 'Търси книга'); [ -n "$SRCH" ] || SRCH=$(xy content-desc 'Търси'); [ -n "$SRCH" ] || { SU_WHY="no search bar"; return 1; }; }
r44m() {
  meas42 my-open 3 su_home 'text="(Моето|My library)"' eval 'tapxy $MYT'
  meas42 my-scroll-1screen 1.5 su_hub 'Тихомир Демо' scroll1
  meas42 search-open-close 1.5 su_search44 'Търси книга|Търси' search44
}
r44k() {
  meas42 cat-fling 2 'catview42 Списък' 'text="Полица"' flings 5
  meas42 news-scroll 2 su_news 'content-desc="(Запази|Премахни)' flings 5
}
rounds44() {  # $1 — round function: each build alone, both sign-ins asserted, 3 rounds + 1 profiled
  local V
  for V in new base; do
    sec "$PART — $V ($( [ $V = new ] && echo 1.2.64 || echo 1.2.63 )) alone"
    both44 $V
    for ROUND in 1 2 3; do $1; done
    ROUND=p; TR42=1; SP42=1; $1; TR42=0; SP42=0
  done
  python3 $W42P agg $CSV42 | tee -a $SUM > $OUT/w42-table.md
}
part_p4m() { p42_common || { w30_end; return; }; rounds44 r44m; w30_end; }
part_p4k() { p42_common || { w30_end; return; }; rounds44 r44k; w30_end; }
gcmem44() {  # $1 — label: a forced GC (root: SIGUSR1 to the app = ART GC; then trim RUNNING_CRITICAL, 5 s), then meminfo at Начало
  local pid j n t
  front42 >/dev/null; ready >/dev/null; tab home >/dev/null; sleep 3; pid=$(pidof_app)
  a "kill -10 $pid" >/dev/null 2>&1; sleep 1; a am send-trim-memory $PKG RUNNING_CRITICAL >/dev/null 2>&1; sleep 5; a "kill -10 $pid" >/dev/null 2>&1; sleep 2
  a dumpsys meminfo $PKG > $OUT/mem-$1.txt 2>/dev/null
  j=$(grep -m1 -E '^ *Java Heap:' $OUT/mem-$1.txt | grep -oE '[0-9]+' | head -1); n=$(grep -m1 -E '^ *Native Heap:' $OUT/mem-$1.txt | grep -oE '[0-9]+' | head -1); t=$(grep -m1 -E 'TOTAL PSS:|^ *TOTAL:' $OUT/mem-$1.txt | grep -oE '[0-9]+' | head -1)
  log "MEMGC $1 [$VER pid $pid]: Java heap ${j:-?} KB, native ${n:-?} KB, total PSS ${t:-?} KB (after GC + trim)"
  GCJ=${j:-0}
}
route44() { tab my >/dev/null; sleep 2.5; tab catalog >/dev/null; sleep 2.5; flings 1; tab news >/dev/null; sleep 2.5; tab home >/dev/null; sleep 2; }
part_p4s() {
  local V p0 p1 k jn jb
  p42_common || { w30_end; return; }
  log "APK SIZE: 1.2.64 $(stat -c %s app-rel-new.apk) bytes, 1.2.63 $(stat -c %s app-rel-base.apk) bytes (devRelease x86_64 + arm; the release AAB differs)"
  for V in new base; do
    sec "S — $V alone: cold start ×5; five minutes of use; 3 memory readings after a forced GC (same route, same screen); before/after the living book (year story)"
    both44 $V; cold42 5
    front42; p0=$(pidof_app); use5; p1=$(pidof_app)
    log "PROCESS $V: pid $p0 → $p1 ($([ "$p0" = "$p1" ] && echo 'the same process' || echo 'RESTARTED'))"
    for k in 1 2 3; do route44; gcmem44 $V-gc$k; done
    gcmem44 $V-before-book
    if openyear44; then sleep 4; back 2; sleep 1; fi
    gcmem44 $V-after-book
    a dumpsys meminfo $PKG > $OUT/mem-$V.txt 2>/dev/null; python3 $H_/parse.py mem $OUT/mem-$V.txt "5min-$V" | tee -a $SUM
  done
  grep -h '^MEMGC' $SUM | sed 's/^/  /' > /dev/null
  w30_end
}
part_p4f() {  # the catalogue's first load with the book: large (clean data) and small (catalogue cache cleared), slow network; 1.2.63 = the Lottie page_flip
  local V
  p42_common || { w30_end; return; }
  for V in new base; do
    sec "F — $V alone: the catalogue first load (slow network), 3 × large (pm clear) and 3 × small (catalogue cache cleared)"
    install42 $V
    for ROUND in 1 2 3; do
      netslow; a pm clear $PKG >/dev/null 2>&1; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1; a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1
      launch >/dev/null; sleep 4; dismiss >/dev/null
      BOOKMIN=1200 loadsi44 catload-large-r$ROUND 30; BOOKMIN=1200 bookline44 catload-large-r$ROUND; dims; waitfor "$RX_RESULTS" 240 >/dev/null
      catclear44; BOOKMIN=1200 loadsi44 catload-small-r$ROUND 30; BOOKMIN=1200 bookline44 catload-small-r$ROUND; dims; waitfor "$RX_RESULTS" 240 >/dev/null
      netfast
    done
  done
  python3 $W42P agg $CSV42 | tee -a $SUM > $OUT/w42-table.md
  w30_end
}

# ---------------------------------------------------------------- v4d: the large book as the first item of the ready list (the new commit)
firstopen44() {  # $1 — label, $2 — seconds: the catalogue opened by its intent with a burst, then the list awaited; book timeline
  BOOKMIN=1200 loadsi44 $1 $2; BOOKMIN=1200 bookline44 $1 ${3:-}
  dims; waitfor "$RX_RESULTS" 240 >/dev/null; FIRSTLIST=$(has "$RX_RESULTS" && echo shown || echo 'NOT shown')
}
part_v4d() {
  local s b1 b2 p q
  p42_common || { w30_end; return; }
  mkdir -p $OUT/shots/w44 $OUT/b44
  sec "D1. Clean install, slow network: the first plain opening — the large book as the first item of the list, once"
  install42 new; netslow; launch >/dev/null; sleep 4; dismiss >/dev/null
  firstopen44 d1-clean-slow 40 owner-catalog-large-book; s=$BOOKSUM; scap44 d1-list-top
  log "CHECK D1 clean install, slow network: $s; the list $FIRSTLIST"
  sleep 6; idle5 d1-list-idle
  sec "D2. Second plain opening (same install): no large book"
  a am force-stop $PKG; sleep 1; firstopen44 d2-second-open 12; log "CHECK D2 second opening: $(case "$BOOKSUM" in *'not seen'*) echo "PASS — $BOOKSUM";; *) echo "a book seen? — $BOOKSUM";; esac)"
  sec "D3. Only the catalogue cache cleared, slow network: the small (loading) book, not the large one"
  catclear44; firstopen44 d3-cache-cleared-slow 40 owner-catalog-small-book; log "CHECK D3 small book: $BOOKSUM (small ≈ 1–3 % of the middle, large more)"
  sleep 6; idle5 d3-list-idle
  sec "D4. Clean install, fast network: the large book as the first item, the scrubber and the bottom bar with it"
  netfast; install42 new; launch >/dev/null; sleep 4; dismiss >/dev/null
  firstopen44 d4-clean-fast 20; s=$BOOKSUM; scap44 d4-list-top; log "CHECK D4 clean install, fast network: $s; the list $FIRSTLIST"
  dump; b1=$(python3 $W42P bar $OUT/ui.xml $H); log "  top: bar [$b1]; first rows: $(texts 12 | cut -c1-200)"
  p=$(xy text '=Б' --miny $((H*20/100))); q=$(xy text '=М' --miny $((H*20/100)))
  if [ -n "$p" ]; then a input tap $p; sleep 2; dump; log "CHECK D4 scrubber „Б“: first rows now: $(texts 14 | grep -oE 'text="[^"]{2,40}"' | sed -n 5,8p | tr '\n' ' ' | cut -c1-200)"; scap44 d4-scrubber-B
    [ -n "$q" ] && { a input tap $q; sleep 2; dump; log "  scrubber „М“: $(texts 14 | grep -oE 'text="[^"]{2,40}"' | sed -n 5,8p | tr '\n' ' ' | cut -c1-200)"; }
    p=$(xy text '=#' --miny $((H*20/100))); [ -n "$p" ] && { a input tap $p; sleep 2; scap44 d4-scrubber-top; log "  scrubber „#“ (back to the top, the book item again): see shots/w44/d4-scrubber-top"; }
  else log "CHECK D4 scrubber: no letters found: $(texts 8 | cut -c1-120)"; fi
  catview42 Списък >/dev/null 2>&1; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 0.8; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*45/100)) 400; sleep 1.5; b1=$(barnow)
  a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*58/100)) 400; sleep 1.5; b2=$(barnow)
  log "CHECK D4 bottom bar with the book item: down [$b1] (HIDDEN expected), a little up [$b2] (VISIBLE expected) → $(case "$b1:$b2" in HIDDEN*:VISIBLE*) echo PASS;; *) echo FAIL;; esac)"
  top38 >/dev/null 2>&1; sleep 6; idle5 d4-list-idle
  sec "D4b. Rotate once while the book item is showing (a fresh first opening): no crash"
  install42 new; launch >/dev/null; sleep 4; dismiss >/dev/null; a am start -a org.chyavorec.app.PIN_SHORTCUT -d chyavorec://app/catalog -n $ACT >/dev/null 2>&1; sleep 2.5; scap44 d4b-before-rotate
  a settings put system accelerometer_rotation 0; a settings put system user_rotation 1; sleep 4; scap44 d4b-landscape
  a settings put system user_rotation 0; sleep 4; scap44 d4b-portrait-again
  log "CHECK D4b rotation with the book showing: in front $(fg | cut -c1-60); process $(pidof_app) (see shots d4b-*)"
  sec "D5. 1.2.63 (catalogue used) → adb install -r the candidate: the large book once at the first catalogue opening"
  v42 base; a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1; log "  install 1.2.63: $(timeout 240 adb install -r $APK42 2>&1 | tail -1)"
  launch >/dev/null; sleep 5; dismiss >/dev/null; ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; log "  1.2.63 catalogue: $(has "$RX_RESULTS" && echo loaded || echo 'not loaded')"; tab home >/dev/null; sleep 2
  v42 new; log "  update: $(timeout 240 adb install -r $APK42 2>&1 | tail -1)"; launch >/dev/null; sleep 6; dismiss >/dev/null
  firstopen44 d5-after-update 15 owner-catalog-large-book-after-update; log "CHECK D5 after the update, first opening: $BOOKSUM"
  a am force-stop $PKG; sleep 1; firstopen44 d5-after-update-second 10; log "CHECK D5 after the update, second opening: $(case "$BOOKSUM" in *'not seen'*) echo "PASS (no book) — $BOOKSUM";; *) echo "a book seen? — $BOOKSUM";; esac)"
  sleep 6; idle5 d5-list-idle
  w30_end
}
# ---------------------------------------------------------------- v4e: the first opening by the TAB (plain) vs by the intent, fast network; the cold-start empty state
tabopen44() {  # $1 — label, $2 — seconds: launch, onboarding away, then the catalogue TAB tapped (a plain opening) with a burst
  launch >/dev/null; sleep 4; dismiss >/dev/null; ready >/dev/null; cattab44
  BOOKMIN=1200 loads44 $1 $2; BOOKMIN=1200 bookline44 $1
}
part_v4e() {
  local k
  p42_common || { w30_end; return; }
  mkdir -p $OUT/shots/w44 $OUT/b44; netfast
  for k in 1 2; do
    sec "E$k. Clean install, fast network, the catalogue opened by its TAB (plain): the large book as the first item?"
    install42 new; tabopen44 e$k-tab-fresh 15; scap44 e$k-tab-fresh-end; sleep 5; idle5 e$k-after
  done
  sec "E3. Clean install, fast network, opened by the pinned-shortcut intent right after the onboarding (as v4d D4)"
  install42 new; launch >/dev/null; sleep 4; dismiss >/dev/null; firstopen44 e3-intent-fresh 15; scap44 e3-intent-fresh-end
  sec "E4. Cold start straight into the catalogue (catalogue on the phone): any empty state „Не открихме книги“ before the list?"
  for k in 1 2; do a am force-stop $PKG; sleep 2; BOOKMIN=0 loadsi44 e4-cold-intent-$k 10; BOOKMIN=0 bookline44 e4-cold-intent-$k; done
  a am force-stop $PKG; sleep 2; launch >/dev/null; sleep 3; dismiss >/dev/null; cattab44; BOOKMIN=0 loads44 e4-cold-tab 10; BOOKMIN=0 bookline44 e4-cold-tab
  log "  E4: see shots/w44/b44-e4-* (the empty state „Не открихме книги по това търсене“ vs the list)"
  w30_end
}
# ---------------------------------------------------------------- v4f: the final check on 386db370 (the double initial search fixed)
fresh44() { install42 new; launch >/dev/null; sleep 4; dismiss >/dev/null; }
part_v4f() {
  local k q
  p42_common || { w30_end; return; }
  mkdir -p $OUT/shots/w44 $OUT/b44; netfast; export BOOKEVERY=1 BOOKMAX=40
  for k in 1 2 3; do
    sec "F$k. Clean install, fast network, first opening by the $([ $k = 3 ] && echo INTENT || echo TAB): the large book plays once and stays"
    fresh44
    if [ $k = 3 ]; then firstopen44 f$k-first-intent 12; else ready >/dev/null; cattab44; BOOKMIN=1200 loads44 f$k-first-tab 12; BOOKMIN=1200 bookline44 f$k-first-tab; fi
    scap44 f$k-first-end; sleep 3; idle5 f$k-book-idle
    if [ $k = 1 ]; then
      sec "F4. The reader's own search while the book shows: results without the book; cleared: the list without the book; no hits: the empty state"
      dims; dump; q=$(xy text 'Търси навсякъде'); log "  search field [$q]"
      if [ -n "$q" ]; then
        a input tap $q; sleep 2; a input text 66; sleep 4; hide_ime; sleep 1; scap44 f4-search-66; dump; log "CHECK F4 search „66“: $(texts 10 | cut -c1-220)"
        for i in 1 2 3; do a input keyevent KEYCODE_DEL; done; sleep 3; hide_ime; sleep 1; scap44 f4-search-cleared; dump; log "CHECK F4 cleared: $(texts 10 | cut -c1-220)"
        q=$(xy text 'Търси' | head -1); [ -n "$q" ] && a input tap $q; sleep 1.5; a input text zzqxw; sleep 4; hide_ime; sleep 1; scap44 f4-search-nohits; dump
        log "CHECK F4 no hits: $(has 'Не открихме книги' && echo '„Не открихме книги по това търсене“ shown — PASS' || echo "NOT shown: $(texts 8 | cut -c1-160)")"
        for i in 1 2 3 4 5 6; do a input keyevent KEYCODE_DEL; done; sleep 3; hide_ime; back 1.5
      fi
    fi
    sec "F$k-2. Second opening (cold start straight into the catalogue) by the $([ $k = 2 ] && echo INTENT || echo TAB): no book, no „Не открихме книги“"
    a am force-stop $PKG; sleep 2
    if [ $k = 2 ]; then BOOKMIN=1200 loadsi44 f$k-second-intent 12; BOOKMIN=1200 bookline44 f$k-second-intent; else launch >/dev/null; sleep 3; dismiss >/dev/null; cattab44; BOOKMIN=1200 loads44 f$k-second-tab 12; BOOKMIN=1200 bookline44 f$k-second-tab; fi
    sleep 4; dump; log "CHECK F$k-2 after the second opening: $(has 'Не открихме книги' && echo 'EMPTY STATE on screen' || echo 'no empty state now'); $(has "$RX_RESULTS" && echo 'list shown')"
    idle5 f$k-second-idle
  done
  sec "F5. 1.2.63 (Bulgarian, catalogue used) → install -r the candidate: the book once at the first opening, then none"
  v42 base; a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1; log "  install 1.2.63: $(timeout 240 adb install -r $APK42 2>&1 | tail -1)"
  a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
  launch >/dev/null; sleep 5; dismiss >/dev/null; ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; log "  1.2.63 catalogue: $(has "$RX_RESULTS" && echo loaded || echo 'not loaded')"; tab home >/dev/null; sleep 2
  v42 new; log "  update: $(timeout 240 adb install -r $APK42 2>&1 | tail -1)"; launch >/dev/null; sleep 6; dismiss >/dev/null; ready >/dev/null; cattab44
  BOOKMIN=1200 loads44 f5-after-update 12; BOOKMIN=1200 bookline44 f5-after-update owner-catalog-large-book-after-update; sleep 3; idle5 f5-book-idle
  a am force-stop $PKG; sleep 2; BOOKMIN=1200 loadsi44 f5-after-update-second 10; BOOKMIN=1200 bookline44 f5-after-update-second
  sleep 4; idle5 f5-end-idle
  w30_end
}
part_w44c_all() {
  case "$W44C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-rel-ref.txt 2>/dev/null)
  case $PART in
    v4f*) part_v4f;;
    v4e*) part_v4e;;
    v4d*) part_v4d;;
    v4a*) part_v4a;; v4b*) part_v4b;; v4c*) part_v4c;;
    p4s*) part_p4s;; p4m*) part_p4m;; p4k*) part_p4k;; p4f*) part_p4f;;
  esac
  return 0
}
