# TEMPORARY (debug/w30-check; results in emulator-results/v165): the release gate of the 1.2.65 candidate (wave45/integ
# 6c050a485) against the released 1.2.64 (v1.2.64 = a71e561ba). Builds: devRelease org.chyavorec.app.dev of both, x86_64,
# the same throwaway key (so 1.2.64 → 1.2.65 is a real in-place update), with w45-devstamp.py = w38 --member (no
# FLAG_SECURE, the dev flavour's demo reader Тихомир — DemoInvLibServices, nothing of the reader reaches the library; the
# demo member answered inside the app) + the ЯВОРА demo and guard of w39 (nothing of /api/javora reaches the site).
# Renewals are the demo services' own; no join form, no real account. The device clock is moved as root (date + TIME_SET)
# for the „next day“ step; the network is switched off with svc (wifi + data) for the sign-out step.
# Uses the functions of w42c.sh / w44c.sh / w40c.sh / w38c.sh … (prep42, both44, member42, su_*, catpos42, nset, idle5 …).
W45C_PARTS=" g5u_26 g5u_36x g5m_26 g5m_36x g5p_28 g5p_36x g5f_28 g5f_36x g5s_26 g5s_36x g5o_36x "
W20_PARTS="$W20_PARTS $W45C_PARTS"
W45P=$H_/w45p.py

# ---------------------------------------------------------------- the demo reader sign-in (1.2.64+: „Вход“ may sit under the
# visible part of the guest „Моето“, behind the bottom bar — s45 run: the plain tap missed it). Same as w33c's, with the
# button brought to the upper part first; LOGIN45 logs which „Моето“ tab is selected right after the sign-in.
w33_signin() {  # $1 — label, $2 — rec | no
  local p1 p2 i v b bx by
  ready >/dev/null; tab my >/dev/null; sleep 3
  if bring_up "$L_SIGNIN" 8 || bring_any "$L_SIGNIN" 4; then a input tap $P_FOUND
  else
    # signed in as a member only: the reader card is added through the hint „Четеш и в библиотеката?“ (as member42 for the member)
    top38 >/dev/null 2>&1; dump; p1=$(xy text '=Профил'); [ -n "$p1" ] && { a input tap $p1; sleep 2.5; }
    if bring_any 'Четеш и в библиотеката' 25; then b=$(xy text '=Добави карта'); if [ -n "$b" ]; then a input tap $b; else a input tap $P_FOUND; fi
      sleep 3; dump; log "LOGIN $1: through the hint „Четеш и в библиотеката?“ (member-only state): [$(texts 8 | cut -c1-200)]"
      # run 4: „Добави карта“ opens the digital card form (number + name, „Запази“) — its „Вход с читателски данни“ leads to the sign-in
      b=$(xy text '=Вход с читателски данни'); [ -n "$b" ] && { a input tap $b; sleep 3; log "LOGIN $1: → „Вход с читателски данни“"; }
    else log "LOGIN $1: no 'Вход' and no reader hint on Моето: $(texts 14 | cut -c1-300)"; return 1; fi
  fi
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
  a input tap $bx $by; sleep 6; dump
  LOGTAB45="Днес $(python3 $W42P sel $OUT/ui.xml '^Днес$'), Четене $(python3 $W42P sel $OUT/ui.xml '^Четене$'), Профил $(python3 $W42P sel $OUT/ui.xml '^Профил$')"
  log "LOGIN45 $1: right after the sign-in — reader $(has 'Демо Читател' && echo shown || echo 'not shown'); tabs [$LOGTAB45]; [$(texts 6 | cut -c1-200)]"
  shot g45/$PART/login-$1 >/dev/null
  ready >/dev/null; tab my >/dev/null; sleep 3; dump
  log "LOGIN $1: $(has 'Демо Читател' && echo 'SIGNED IN' || echo 'NOT signed in'): $(texts 8 | cut -c1-200)"
  has 'Демо Читател'
}

# ---------------------------------------------------------------- helpers
gshot() { shot g45/$PART/$1 >/dev/null; }
netoff45() { a svc wifi disable >/dev/null 2>&1; a svc data disable >/dev/null 2>&1; sleep 3; log "  network OFF: $(a dumpsys connectivity 2>/dev/null | tr -d '\r' | grep -m1 -E 'Active default network' | cut -c1-80)"; }
neton45() { a svc wifi enable >/dev/null 2>&1; a svc data enable >/dev/null 2>&1; sleep 8; log "  network ON: $(a dumpsys connectivity 2>/dev/null | tr -d '\r' | grep -m1 -E 'Active default network' | cut -c1-80)"; }
tomorrow45() {  # MMDDhhmmYYYY.ss (device local time) of 10:00 on the APP's next day — the app counts days in Europe/Sofia
  # (run 2: the device is UTC; at 22:55 UTC it was already the 29th in Sofia, so „UTC date + 1“ was the same app day)
  local e tz d
  e=$(a date +%s | tr -d '\r'); tz=$(a getprop persist.sys.timezone | tr -d '\r'); [ -n "$tz" ] || tz=UTC
  d=$(TZ=Europe/Sofia date -d "@$e +1 day" +%F 2>/dev/null || TZ=Europe/Sofia date -d "@$((e + 86400))" +%F)
  TZ=$tz date -d "TZ=\"Europe/Sofia\" $d 10:00" +%m%d%H%M%Y.00
}
catbook45() {  # $1 — label: a plain opening of the catalogue tab; the large book shown? (the result line pushed down by it) → CATBOOK yes|no
  local y p t0
  front42 >/dev/null; ready >/dev/null; tab home >/dev/null; sleep 2; dims
  t0=$SECONDS; tab catalog >/dev/null; sleep 2.5; scap44 cat-$1-early
  waitfor "$RX_RESULTS" 150 >/dev/null; sleep 2; dump; scap44 cat-$1
  y=$(python3 $W45P resy $OUT/ui.xml 2>/dev/null)
  if [ -z "$y" ]; then CATBOOK=unknown
  elif [ "$y" -gt $((H*36/100)) ]; then CATBOOK=yes; else CATBOOK=no; fi
  log "CATBOOK $1 [$VER]: the large book $CATBOOK (result line at y=${y:-?} of $H, after $((SECONDS - t0)) s; shots/w44/cat-$1.png); top [$(texts 8 | cut -c1-200)]"
  tab home >/dev/null; sleep 2
}
myhub45() {  # „Моето“ state: reader, member, tabs, want carousel → one line
  hub38; dump
  echo "reader $(has 'Тихомир Демо Читател' && echo SIGNED-IN || echo signed-out); card [$(grep -oE 'text="(ЧИТАТЕЛСКА КАРТА|Читателска карта|ЧЛЕНСКА КАРТА|Членска карта)"' $OUT/ui.xml | head -2 | tr '\n' ' ')]; wallet $(python3 $W37 seg $OUT/ui.xml 2>/dev/null | cut -c1-60); tabs [Днес $(python3 $W42P sel $OUT/ui.xml '^Днес$')]; guest doors $(grep -cE 'text="(Чета в библиотеката|Добави читателска карта)"' $OUT/ui.xml)"
}
wantcount45() {  # the „Искам да прочета“ part of „Четене“ → its texts (compared before / after the update)
  su_hub >/dev/null 2>&1; dump; local p; p=$(xy text '=Четене'); [ -n "$p" ] && { a input tap $p; sleep 2.5; }
  bring_up 'Искам да прочета' 10 >/dev/null; sleep 1; dump
  python3 $W45P after $OUT/ui.xml 'Искам да прочета' 12
}
bell45() {  # the bell on an upcoming event of the site's calendar (events-2027.json: 06.01 Богоявление, 07.01 Ивановден, 15.01 Силивистри) → BELLT
  local t
  BELLT=""
  for t in 'Богоявление' 'Ивановден' 'Силивистри'; do
    if bell_set "$t" u0-bell; then BELLT=$t; log "BELL45 '$t': SET"; gshot bell-set; leave; return 0; fi
    leave
  done
  log "BELL45: no bell could be set"; return 1
}
bellcheck45() {  # the bell of BELLT → "SET" / "off" / "not found"
  [ -n "$BELLT" ] || { echo "no title"; return; }
  if ev_open "$BELLT" >/dev/null 2>&1; then bell_state; else echo "event not found"; fi
}
signout45() {  # $1 — offline | online; $2 — label: the reader signs out from „Профил“; offline: the network off and the app
  # killed right after the confirming tap
  local p q
  hub38; p=$(xy text '=Профил'); [ -n "$p" ] && { a input tap $p; sleep 2.5; }
  bring_any '=Изход' 25 || { log "SIGNOUT45 $2: no „Изход“: $(texts 10 | cut -c1-200)"; return 1; }
  a input tap $P_FOUND; sleep 2.5; dump; log "SIGNOUT45 $2 dialog: [$(texts 8 | cut -c1-300)]"; gshot signout-dialog-$2
  [ "$1" = offline ] && netoff45
  dump; q=$(xy text '=Изход' --last); [ -n "$q" ] || { log "SIGNOUT45 $2: no confirming „Изход“"; [ "$1" = offline ] && neton45; back 2; return 1; }
  if [ "$1" = offline ]; then mark so-$2; a "input tap $q; am force-stop $PKG"; log "SIGNOUT45 $2: confirmed and killed at once (pid now: $(pidof_app))"
  else a input tap $q; sleep 4; fi
  return 0
}
yearfirst45() {  # the year story's current slide: its description (content-desc of the slide; run 1: the texts are the same on every slide)
  grep -oE 'content-desc="[^"]{16,}"' $OUT/ui.xml | grep -vE 'Затвори|Сподели|Следващ|Предишен' | head -1 | cut -c1-200
}
cpu45() {  # $1 — label: CPU of the app over 10 s without input (utime+stime ticks of /proc/pid/stat)
  local pid s1 s2
  sleep 5; pid=$(pidof_app); [ -n "$pid" ] || { log "CPU45 $1: no process"; return; }
  s1=$(a "cat /proc/$pid/stat" | tr -d '\r' | awk '{print $14+$15}'); sleep 10; s2=$(a "cat /proc/$pid/stat" | tr -d '\r' | awk '{print $14+$15}')
  log "CPU45 $1 [$VER]: $(( (s2 - s1) * 10 )) ms CPU in 10 s idle ($((s2 - s1)) ticks)"
}
flash45() {  # $1 — label, $2 — tap x y: burst of screenshots for 1.6 s after the tap → the flattest frame of the content area
  local d=$OUT/b45/$1 t0 t i=0
  mkdir -p $d; a "rm -rf /sdcard/b45; mkdir -p /sdcard/b45" >/dev/null 2>&1
  a input tap $2 $3; t0=$(now_ms)
  while [ $(( $(now_ms) - t0 )) -lt 1600 ]; do t=$(( $(now_ms) - t0 )); a screencap -p /sdcard/b45/$t.png >/dev/null 2>&1; i=$((i + 1)); done
  timeout 120 adb pull /sdcard/b45/. $d/ >/dev/null 2>&1
  log "FLASH45 $1 [$VER]: $i frames; $(python3 $W45P flat $d 0.30 0.86 2>&1 | tail -1)"
}

# ---------------------------------------------------------------- g5u: the update from 1.2.64 with data; the book; sign-out offline
part_g5u() {
  local r s p d
  p42_common || { w30_end; return; }
  mkdir -p $OUT/shots/w44
  sec "U0. 1.2.64 alone: install, demo reader + member, „Искам да прочета“, a bell (the catalogue opened in the warm-up = the book seen on 1.2.64)"
  both44 base
  want42
  bell45 || log "U0: HARNESS — no bell set"
  log "U0 state 1.2.64: $(myhub45)"; gshot u0-hub-1.2.64
  WANT_U0=$(wantcount45); log "U0 want 1.2.64: [$WANT_U0]"; gshot u0-want-1.2.64
  catbook45 base-again
  a am force-stop $PKG; sleep 2
  sec "U1. adb install -r of 1.2.65 over it (the same key): still signed in, card, list and bell kept, no crash"
  mark upd45
  r=$(timeout 240 adb install -r app-rel-new.apk 2>&1 | tr -d '\r' | tail -1); v42 new; log "U1 adb install -r: $r; now: $(a dumpsys package $PKG | grep -m2 -E 'versionName|versionCode' | tr -s ' ' | tr -d '\r' | tr '\n' ' ')"
  launch >/dev/null; sleep 10; wn36 u1-whats-new && { tap text '=Добре|=OK|=Разбрах|=Затвори|=Продължи' >/dev/null || back 2; }
  dismiss >/dev/null; ready >/dev/null
  CHECK_U1=$(myhub45); log "CHECK 1 hub after the update: $CHECK_U1"; gshot u1-hub-1.2.65
  s=$(wantcount45); log "CHECK 1 want after the update: [$s] → $([ -n "$WANT_U0" ] && [ "$s" = "$WANT_U0" ] && echo 'PASS (the same books)' || echo 'CHECK SCREENS (differs or empty)')"; gshot u1-want-1.2.65
  log "CHECK 1 bell after the update '$BELLT': $(bellcheck45)"; leave
  log "CHECK 1 crashes since the update: $(since_fatal upd45)"
  sec "U2. The large book after the update (1.2.64 had shown it): first opening today → shown; second → not"
  catbook45 after-update-1; B1=$CATBOOK
  catbook45 after-update-2; B2=$CATBOOK
  log "CHECK 3 after the update: first $B1 (expected yes), second $B2 (expected no) → $([ "$B1-$B2" = yes-no ] && echo PASS || echo FAIL)"
  sec "U3. The process killed, cold start: still signed in"
  a am kill $PKG >/dev/null 2>&1; a am force-stop $PKG; sleep 2; launch >/dev/null; sleep 8; dismiss >/dev/null
  log "CHECK 1 after kill + cold start: $(myhub45)"; gshot u3-hub-after-kill
  sec "U4. The next day (the clock +1 day, 10:00): the book once again, then not"
  nset $(tomorrow45); a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 6; dismiss >/dev/null
  catbook45 next-day-1; B1=$CATBOOK
  catbook45 next-day-2; B2=$CATBOOK
  log "CHECK 3 next day: first $B1 (expected yes), second $B2 (expected no) → $([ "$B1-$B2" = yes-no ] && echo PASS || echo FAIL)"
  a settings put global auto_time 1; sleep 3; log "  clock back to network time: $(a date | tr -d '\r')"
  sec "U5. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“"
  if signout45 offline u5; then
    neton45; launch >/dev/null; sleep 8; dismiss >/dev/null
    s=$(myhub45); log "CHECK 2 after the offline sign-out + kill + start: $s → $(echo "$s" | grep -q 'reader signed-out' && echo 'PASS (signed out)' || echo 'FAIL (still signed in)')"; gshot u5-after-signout
    a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 8; dismiss >/dev/null; log "  once more after a second cold start: $(myhub45)"
    if DEVSTAMP_PKG=$PKG w33_signin again no; then log "CHECK 2 sign in again: tabs right after [$LOGTAB45] → $(echo "$LOGTAB45" | grep -q 'Днес selected' && echo 'PASS („Днес“)' || echo 'FAIL (not on „Днес“)')"
    else log "CHECK 2 sign in again: HARNESS — the sign-in did not complete"; fi
  else neton45; log "CHECK 2: NOT RUN — the sign-out could not be started"; fi
  log "CHECK g5u crashes since the update: $(since_fatal upd45)"
  a am force-stop $PKG
  w30_end
}

# ---------------------------------------------------------------- g5m: „Моето“ tabs, renew / Удължи всички, the year story with animations off
part_g5m() {
  local s1 s2 p d t1 t2 t3 tl i last prev
  p42_common || { w30_end; return; }
  mkdir -p $OUT/shots/w44 $OUT/b45
  sec "M0. 1.2.65 alone: install, demo reader + member"
  WANT42=1 both44 new
  sec "M1. Днес / Четене / Профил: screenshots right after each tap (an empty content area = a flash)"
  if su_tabs; then
    for i in 1 2; do
      flash45 r$i-today-to-reading $T_READ; sleep 1.5
      flash45 r$i-reading-to-profile $T_PROF; sleep 1.5
      flash45 r$i-profile-to-today $T_TODAY; sleep 1.5
      flash45 r$i-today-to-profile $T_PROF; sleep 1.5
      flash45 r$i-profile-to-reading $T_READ; sleep 1.5
      flash45 r$i-reading-to-today $T_TODAY; sleep 1.5
    done
  else log "CHECK 4 tabs: NOT RUN — $SU_WHY"; fi
  sec "M2. Renew one book in „Моите книги“ (demo), back: „Днес“ shows the same; then „Удължи всички“"
  su_hub >/dev/null; top38 >/dev/null 2>&1; dump; t1=$(grep -oE '(text|content-desc)=\"[^\"]*(Под игото|Демо заглавие|Заявено|чака|срок|Срок|просроч|Върни|връщане)[^\"]*\"' $OUT/ui.xml | head -8 | tr '\n' ' ')
  log "M2 Днес before: [$t1]"; gshot m2-today-before
  if loansx; then gshot m2-loans-before
    if bring_any '=Удължи срока' 12 || bring_any 'Удължи срока на' 4; then
      a input tap $P_FOUND; sleep 1.2; dump; p=$(xy text '=Удължи' --last); has 'Удължаване на|За всяка книга' && [ -n "$p" ] && { a input tap $p; sleep 1; }
      sleep 4; dump; t2=$(grep -oE 'text="[^"]*(Заявено удължаване|чака библиотеката|Удължено|нов срок)[^"]*"' $OUT/ui.xml | head -4 | tr '\n' ' ')
      log "M2 loans after the renewal: [$t2]"; gshot m2-loans-after
      back 2; sleep 2; dump; top38 >/dev/null 2>&1; dump
      t3=$(grep -oE '(text|content-desc)=\"[^\"]*(Под игото|Демо заглавие|Заявено|чака|срок|Срок|просроч|Върни|връщане)[^\"]*\"' $OUT/ui.xml | head -8 | tr '\n' ' ')
      log "M2 Днес after Back (same visit): [$t3] — on „Днес“: $(python3 $W42P sel $OUT/ui.xml '^Днес$')"; gshot m2-today-after
      log "CHECK 4 renew → Днес: $(echo "$t2" | grep -qE 'Заявено|чака|Удължено|нов срок' && echo "$t3" | grep -qE 'Заявено|чака|Удължено|нов срок' && echo 'PASS (the renewed state is on „Моите книги“ and on „Днес“)' || echo 'CHECK SCREENS (the renewed state not found in both dumps)')"
      su_hub >/dev/null; top38 >/dev/null 2>&1; dump; log "M2 Днес after a fresh visit: [$(grep -oE '(text|content-desc)=\"[^\"]*(Под игото|Демо заглавие|Заявено|чака|срок|Срок|просроч|Върни|връщане)[^\"]*\"' $OUT/ui.xml | head -8 | tr '\n' ' ')]"
    else log "CHECK 4 renew: NOT RUN — no „Удължи срока“: $(texts 10 | cut -c1-200)"; fi
  else log "CHECK 4 renew: NOT RUN — „Моите книги“ not reached"; fi
  a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 6; dismiss >/dev/null  # the demo's pending renewals live in the process; MIN_BOOKS = 2
  if loansx; then
    if bring_any '=Удължи всички' 10; then
      a input tap $P_FOUND; sleep 2; dump; log "M2 „Удължи всички“ dialog: [$(texts 10 | cut -c1-400)]"; gshot m2-renew-all-dialog
      p=$(xy text '=Удължи|=Удължи всички|=Изпрати' --last); [ -n "$p" ] && a input tap $p
      for i in 1 2 3 4 5 6 7 8 9 10; do sleep 1; dump; has 'Всички заявки са приети|Не всички заявки са приети|Няма приета заявка|Изпращаме заявки' && break; done
      log "CHECK 4 „Удължи всички“: [$(grep -oE 'text="(Всички заявки са приети|Не всички заявки са приети|Няма приета заявка|Изпращаме заявки[^"]*|[^"]*не получихме отговор[^"]*)"' $OUT/ui.xml | head -2 | tr '\n' ' ')] $(has 'Всички заявки са приети|Не всички заявки са приети|Изпращаме заявки' && echo '→ PASS (works)' || echo '→ CHECK (no result text)')"
      gshot m2-renew-all-after; sleep 3; dump; log "  loans after „Удължи всички“: [$(grep -oE 'text="[^"]*(Заявено удължаване|чака библиотеката)[^"]*"' $OUT/ui.xml | wc -l) pending chips]"
    else log "CHECK 4 „Удължи всички“: NOT RUN — no button (all renewed already?): $(texts 10 | cut -c1-200)"; fi
  fi
  sec "M3. The year story: system animations switched off by adb while it is open — no jump to the last slide"
  anims 1
  if openyear44; then
    sleep 1.5; dump; s1=$(yearfirst45); gshot m3-year-open
    anims 0; sleep 2.5; dump; s2=$(yearfirst45); gshot m3-year-anims-off
    sleep 4; dump; tl=$(yearfirst45); gshot m3-year-anims-off-6s
    prev=""; last=""
    for i in $(seq 1 14); do a input tap $((W*88/100)) $((H/2)); sleep 1.5; dump; if has 'text="Днес"' && has 'text="(Начало|Home)"'; then last=$prev; break; fi; last=$(yearfirst45); [ "$last" = "$prev" ] && break; prev=$last; gshot m3-year-step-$i; done
    gshot m3-year-last
    log "M3 slide texts: open [$s1]; 2.5 s after anims 0 [$s2]; 6.5 s after [$tl]; last slide [$last]"
    log "CHECK 5 year with animations off: $([ -n "$last" ] && [ "$s2" = "$last" ] && echo 'FAIL — jumped to the last slide' || echo 'PASS (not on the last slide)')"
    back 2; anims 1; sleep 2
    log "CHECK 5 „Моето“ after animations back on: $(myhub45)"
    if openyear44; then d=$OUT/b45/year-on; mkdir -p $d; sleep 0.4; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $d/a.png >/dev/null 2>&1; sleep 2.6; a screencap -p /sdcard/y.png; timeout 20 adb pull /sdcard/y.png $d/b.png >/dev/null 2>&1
      cp $d/b.png $OUT/shots/w44/year-first-slide-anims-on.png
      log "CHECK 5 living book after animations back on: 0.4 s → 3 s the middle changed by $(python3 $W44P strip $d/a.png $d/b.png 0.2 0.7 2>&1) (> 5 = it plays)"; back 2; fi
  else anims 1; log "CHECK 5: NOT RUN — no „Моята читателска година“ ($SU_WHY)"; fi
  log "CHECK g5m crashes: $(since_fatal w30c)"
  a am force-stop $PKG
  w30_end
}

# ---------------------------------------------------------------- g5p: first / cold start, memory, widget after the deferred start, idle
part_g5p() {
  local V k t all p0 p1 s
  p42_common || { w30_end; return; }
  mkdir -p $OUT/shots/w44
  for V in new base; do
    sec "P — $V ($( [ $V = new ] && echo 1.2.65 || echo 1.2.64 )) alone: first start ×3, cold start ×5, memory, the widget, idle"
    all=""
    for k in 1 2 3; do install42 $V; sleep 3; t=$(a am start -W -n $ACT 2>&1 | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+'); all="$all ${t:-?}"; sleep 8; done
    log "FIRST $VER: TotalTime ms [$all ]; median $(echo $all | tr ' ' '\n' | grep -E '^[0-9]+$' | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}')"
    both44 $V; cold42 5
    front42; p0=$(pidof_app); use5; p1=$(pidof_app)
    log "PROCESS $V: pid $p0 → $p1 ($([ "$p0" = "$p1" ] && echo 'the same process' || echo 'RESTARTED'))"
    for k in 1 2 3; do route44; gcmem44 $V-gc$k; done
    sec "P-W $V: the „Моята карта“ widget: placed; after a cold start (the deferred start work) a sign-out / sign-in in the app reaches it"
    if wadd38 && wfind38; then
      whome38; s=$(wstate); log "WIDGET45 $V placed: $s"; shot g45/$PART/widget-$V-placed >/dev/null
      a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 9; dismiss >/dev/null
      if signout45 online w-$V; then sleep 3; whome38; sleep 3; s=$(wstate); log "CHECK 6 widget after the in-app sign-out [$V]: $s"; shot g45/$PART/widget-$V-signed-out >/dev/null
        front42 >/dev/null; DEVSTAMP_PKG=$PKG w33_signin w-$V no >/dev/null; sleep 3; whome38; sleep 3; s=$(wstate); log "CHECK 6 widget after signing in again [$V]: $s"; shot g45/$PART/widget-$V-signed-in >/dev/null
      fi
    else log "CHECK 6 widget [$V]: NOT RUN — the widget could not be placed"; fi
    sec "P-I $V: idle (frames and CPU) on Начало, Каталог, Моето"
    front42 >/dev/null; su_home >/dev/null; idle5 nachalo-$V; cpu45 nachalo
    catview42 Списък >/dev/null 2>&1; idle5 katalog-$V; cpu45 katalog
    su_hub >/dev/null; idle5 moeto-$V; cpu45 moeto
    log "CHECK g5p $V crashes: $(since_fatal w30c)"
  done
  w30_end
}
# ---------------------------------------------------------------- g5f: the first start again, the builds alternating (run 1 of g5p
# measured 1.2.65 first, right after the emulator boot, and 1.2.64 ~40 min later — the order may be the difference)
firstone45() {  # $1 — new | base: a clean install, the first launch: TotalTime and „Fully drawn“ → FT45 / FD45
  local t
  install42 $1; sleep 20; a logcat -c >/dev/null 2>&1
  t=$(a am start -W -n $ACT 2>&1 | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+'); FT45=${t:-?}; sleep 12
  FD45=$(a logcat -d 2>/dev/null | tr -d '\r' | grep -m1 -E "Fully drawn $PKG" | grep -oE '\+[0-9]+s?[0-9]*ms' | head -1); FD45=${FD45:-none}
  a am force-stop $PKG; sleep 2
}
part_g5f() {
  local k V fn="" fb="" dn="" db="" cn="" cb="" t
  p42_common || { w30_end; return; }
  sec "F0. 3 minutes of quiet after the boot (the system settles), then the builds alternate: base, new, base, new …"
  sleep 180
  for k in 1 2 3 4 5; do
    for V in base new; do
      firstone45 $V
      log "FIRST45 round $k $V: TotalTime $FT45 ms, fully drawn $FD45"
      if [ $V = new ]; then fn="$fn $FT45"; dn="$dn $FD45"; else fb="$fb $FT45"; db="$db $FD45"; fi
      t=$(a am start -W -n $ACT 2>&1 | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+'); sleep 6; a am force-stop $PKG; sleep 2
      t=$(a am start -W -n $ACT 2>&1 | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+'); sleep 6; a am force-stop $PKG; sleep 2
      if [ $V = new ]; then cn="$cn ${t:-?}"; else cb="$cb ${t:-?}"; fi
    done
  done
  med() { echo $* | tr ' ' '\n' | grep -E '^[0-9]+$' | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}'; }
  log "CHECK 6 first start (alternating, 5 each): 1.2.65 [$fn ] median $(med $fn) ms; 1.2.64 [$fb ] median $(med $fb) ms; fully drawn 1.2.65 [$dn ], 1.2.64 [$db ]"
  log "CHECK 6 third start (no data change, not compiled): 1.2.65 [$cn ] median $(med $cn) ms; 1.2.64 [$cb ] median $(med $cb) ms"
  log "CHECK g5f crashes: $(since_fatal w30c)"
  w30_end
}
part_g5s() {  # point 2 alone on 1.2.65 (run 6): reader + member in, the reader signs out offline, killed; start; sign in again
  local s
  p42_common || { w30_end; return; }
  both44 new
  sec "S1. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“"
  if signout45 offline s1; then
    neton45; launch >/dev/null; sleep 8; dismiss >/dev/null
    s=$(myhub45); log "CHECK 2 after the offline sign-out + kill + start: $s → $(echo "$s" | grep -q 'reader signed-out' && echo 'PASS (signed out)' || echo 'FAIL (still signed in)')"; gshot s1-after-signout
    if w33_signin again no; then log "CHECK 2 sign in again: tabs right after [$LOGTAB45] → $(echo "$LOGTAB45" | grep -q 'Днес selected' && echo 'PASS („Днес“)' || echo 'FAIL (not on „Днес“)')"
    else log "CHECK 2 sign in again: HARNESS — the sign-in did not complete"; fi
    log "CHECK 2 after a cold start: $(myhub45)"; gshot s1-hub-after-sign-in
  else neton45; log "CHECK 2: NOT RUN — the sign-out could not be started"; fi
  log "CHECK g5s crashes: $(since_fatal w30c)"
  w30_end
}
oshot45() { shot owner/v165/$1 >/dev/null; dump; log "OWNER v165/$1: [$(texts 8 | cut -c1-200)]"; }
part_g5o() {  # full-size screenshots of 1.2.65 for the owner (run 7)
  local p
  p42_common || { w30_end; return; }
  both44 new
  sec "O1. „Моето“: Днес, Четене, Профил"
  if su_tabs; then oshot45 01-moeto-dnes; a input tap $T_READ; sleep 3; oshot45 02-moeto-chetene; a input tap $T_PROF; sleep 3; oshot45 03-moeto-profil; a input tap $T_TODAY; sleep 2; fi
  sec "O2. „Моите книги“ after a demo renewal"
  if loansx; then
    if bring_any '=Удължи срока' 12; then a input tap $P_FOUND; sleep 1.2; dump; p=$(xy text '=Удължи' --last); has 'Удължаване на|За всяка книга' && [ -n "$p" ] && { a input tap $p; sleep 1; }; sleep 6; fi
    top38 >/dev/null 2>&1; oshot45 04-moite-knigi-renewed
  fi
  sec "O3. The catalogue on the next app day: the large book"
  nset $(tomorrow45); a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 6; dismiss >/dev/null
  ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; sleep 2; oshot45 05-catalog-daily-book
  a settings put global auto_time 1; sleep 3
  sec "O4. The year story, first slide"
  if openyear44; then sleep 3; oshot45 06-year-first-slide; back 2; fi
  log "CHECK g5o crashes: $(since_fatal w30c)"
  w30_end
}
part_w45c_all() {
  case "$W45C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-rel-ref.txt 2>/dev/null); CFG=g45-$PART; DENS=420  # run 1: cap() (bell_set) needs CFG under set -u
  case $PART in g5u*) part_g5u;; g5m*) part_g5m;; g5p*) part_g5p;; g5f*) part_g5f;; g5s*) part_g5s;; g5o*) part_g5o;; esac
  grep -E '^CHECK|^FIRST45|^CATBOOK|^FLASH45|^FIRST|^COLD|^MEMGC|^WIDGET45|^CPU45|^IDLE5|^LOGIN45|^SIGNOUT45|^BELL45|^U[0-9]|^M[0-9]|^WHATS-NEW|^HARNESS|^SAFETY|^SIGNED-IN' $SUM | cut -c1-900 > $OUT/g45-summary.txt
  return 0
}
