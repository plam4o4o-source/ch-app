# TEMPORARY (debug/w30-check; results in emulator-results/v160check): emulator check of wave 40 — greeting cards
# („Честитки“) and the 8:00 notice for holidays and name days (wave40/integ a3433eed). devDebug build only (no FLAG_SECURE;
# ЯВОРА still answered inside the app by w39-devstamp.py). The device clock is moved with `date` as root (auto_time 0)
# and TIME_SET; nothing is sent anywhere, no sign-in, no form, no e-mail.
W40C_PARTS=" w40n_26 w40n_35 w40n_36x w40q_26 w40q_35 w40q_36x w40p_36x w40e_36x w40d_35 w40f_36x w40g_36x "
W20_PARTS="$W20_PARTS $W40C_PARTS"
W40=$H_/w40c.py
NID=530
ALIAS=org.chyavorec.app.OpenLink
OPEN_ACTION=org.chyavorec.app.action.OPEN_LINK

dnow() { a date +%H:%M:%S | tr -d '\r'; }
nset() {  # $1 — MMDDhhmmYYYY.ss local device time (auto_time off, TIME_SET to everyone as on a real clock change)
  a settings put global auto_time 0
  a date $1 >/dev/null 2>&1; a am broadcast -a android.intent.action.TIME_SET >/dev/null 2>&1; sleep 2
  log "CLOCK → $1: device $(a date | tr -d '\r')"
}
ndump() { a dumpsys notification --noredact 2>/dev/null | tr -d '\r' > $OUT/notif-$1.txt; }
nshown() { ndump now; python3 $W40 nrec $OUT/notif-now.txt $PKG $NID count; }
nposted() { a logcat -b events -d 2>/dev/null | tr -d '\r' | grep notification_enqueue | grep -c "$PKG,$NID,"; }
nalarm() {  # $1 — label: the app's DAY_NOTICE alarms
  a dumpsys alarm 2>/dev/null | tr -d '\r' > $OUT/alarm-$1.txt
  log "ALARM $1: $(python3 $W40 alarms $OUT/alarm-$1.txt $PKG | head -6 | tr '\n' ' ')"
}
nwait() {  # $1 — label, $2 — max s: poll until the notice is POSTED AGAIN (run 1: the notice of an earlier day was still
  # in the shade — it is replaced, not removed — and counted as the new one); log the device time and the event time
  local i t0=$SECONDS base; base=$(nposted)
  for i in $(seq 1 $(( ${2:-300} / 2 ))); do
    [ "$(nposted)" -gt "$base" ] 2>/dev/null && {
      log "NOTICE $1: APPEARED at device $(dnow) (after $((SECONDS - t0)) s of waiting); posts so far $(nposted); enqueue event [$(a logcat -b events -d -v time 2>/dev/null | tr -d '\r' | grep notification_enqueue | grep "$PKG,$NID," | tail -1 | cut -c1-18)]"
      return 0; }
    sleep 2
  done
  log "NOTICE $1: NOT posted within ${2:-300} s (device $(dnow))"; nalarm $1-missing; return 1
}
ndetail() {  # $1 — label: title, text, actions, picture, visibility of the posted notice
  ndump $1; log "NOTICE $1 detail: $(python3 $W40 nrec $OUT/notif-$1.txt $PKG $NID detail)"
}
nexpand() {  # the shade open and the notice expanded (dragged down on its title)
  local p
  a cmd statusbar expand-notifications; sleep 2.5; dims; dump
  p=$(python3 $W40 bounds $OUT/ui.xml "${1:-Днес|Today|Имен ден|There is}" center)
  [ -n "$p" ] && { set -- $p; a input swipe $1 $2 $1 $(( $2 + H/4 )) 400; sleep 2; }
  dump
}
ncollapse() { a cmd statusbar collapse; sleep 1.5; }
nlock() {  # $1 — shot: the screen off and on — the lock screen with the notice ($NPIN=1: a PIN first — run 1: the emulator
  # has no lock screen without one)
  [ "${NPIN:-0}" = 1 ] && { a locksettings set-pin 1111 >/dev/null 2>&1; sleep 1; }
  a input keyevent KEYCODE_SLEEP; sleep 2.5; a input keyevent KEYCODE_WAKEUP; sleep 3; dump
  log "LOCK $1: keyguard $(a dumpsys window 2>/dev/null | tr -d '\r' | grep -m1 -oE 'isStatusBarKeyguard=[a-z]+|mShowingLockscreen=[a-z]+|KeyguardShowing=[a-z]+|keyguardShowing=[a-z]+'); [$(texts 14 | cut -c1-400)]"
  shot $1 >/dev/null
  [ "${NPIN:-0}" = 1 ] && { a locksettings clear --old 1111 >/dev/null 2>&1; sleep 1; }
  a wm dismiss-keyguard >/dev/null 2>&1; sleep 1.5; a input keyevent KEYCODE_MENU >/dev/null 2>&1; sleep 1
}
ntap() {  # $1 — button text in the expanded notice (exact) → tapped
  local p; dump; p=$(xy text "=$1"); [ -n "$p" ] || p=$(xy text "=$(echo "$1" | tr '[:lower:]' '[:upper:]')")
  [ -n "$p" ] || { log "(ntap: no „$1“ on the screen: $(texts 12 | cut -c1-240))"; return 1; }
  a input tap $p; sleep 3.5; dump
}
dl() {  # $1 — internal link (day/YYYY-MM-DD[/greeting]) through the app's own non-exported entry (root shell)
  a am start -n $PKG/$ALIAS -a $OPEN_ACTION --es deep_link "$1" -d "chyavorec://link/$(echo "$1" | sed 's#/#%2F#g')" >/dev/null 2>&1; sleep 4; dump
}
ehome() { a input keyevent KEYCODE_HOME; sleep 1.5; }
softboot() {  # framework restart (system_server and zygote) — the alarms are lost like after a reboot; the clock stays
  local i
  log "SOFT RESTART at device $(dnow)"; a stop; sleep 4; a start
  for i in $(seq 1 60); do sleep 3; a service check activity 2>/dev/null | grep -q found && a dumpsys window 2>/dev/null | grep -q 'mCurrentFocus=.*[a-zA-Z]' && break; done
  sleep 25; a wm dismiss-keyguard >/dev/null 2>&1; sleep 2
  log "SOFT RESTART done at device $(dnow) (after $((i * 3 + 25)) s); boot broadcasts to the app: $(a logcat -d 2>/dev/null | tr -d '\r' | grep -c 'BOOT_COMPLETED')"
}
eopen() {  # $1 — YYYY-MM-DD: the clock on that day 10:00, the editor through the notice's own link
  local d=$1; nset ${d:5:2}${d:8:2}1000${d:0:4}.00; dl "day/$d/greeting"
  log "EDITOR $d: opened $(has 'Честитка от Яворец|Greetings from Yavorets|greeting card' && echo yes || echo NO); kinds [$(grep -oE 'text="(Празник|Имен ден|Сезон|Holiday|Name day|Season)"' $OUT/ui.xml | tr '\n' ' ')]; preview [$(grep -oE 'content-desc="(Преглед на картичката|Card preview)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-400)]"
}
echips() { grep -oE 'text="[^"]*"' $OUT/ui.xml | sed -n "/За чие име е картичката\|Буквата на картичката\|Whose name\|The letter/,/Лично за\|Personal/p" | tr '\n' ' ' | cut -c1-300; }
echip() {  # $1 — a name chip (exact): the chip row swiped left until it is on the screen → "x y"
  local i p r
  for i in 1 2 3 4 5 6; do dump; p=$(xy text "=$1"); [ -n "$p" ] && { echo "$p"; return 0; }
    r=$(python3 $W40 chip $OUT/ui.xml 1); [ -n "$r" ] || return 1
    set -- "$1" $r; a input swipe $((W*80/100)) $3 $((W*30/100)) $3 500; sleep 1; done; return 1
}
eshare() {  # $1 — label: „Сподели картичката“ → the system share sheet; the render time; the shared file kept
  local p t0 t1 i f
  dump; p=$(xy text '=Сподели картичката|=Share the card'); [ -n "$p" ] || { a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 400; sleep 1; dump; p=$(xy text '=Сподели картичката|=Share the card'); }
  [ -n "$p" ] || { log "SHARE $1: no share button"; return 1; }
  t0=$(date +%s%N); a input tap $p
  for i in $(seq 1 60); do f=$(fg); case "$f" in *hooser*|*esolver*|*intentresolver*|*ChooserActivity*) break;; esac; sleep 0.25; done
  t1=$(date +%s%N); sleep 1.5; dump
  log "SHARE $1: system sheet after $(( (t1 - t0) / 1000000 )) ms (tap → sheet in front, incl. the card render; adb overhead ~0.1–0.3 s); front $f; [$(texts 6 | cut -c1-200)]"
  shot ${2:-y40/$CFG40/share-$1} >/dev/null
  f=$(a "run-as $PKG ls -t cache/share" 2>/dev/null | tr -d '\r' | head -1)
  if [ -n "$f" ]; then mkdir -p $OUT/shots/owner/shared; timeout 30 adb exec-out run-as $PKG cat "cache/share/$f" > "$OUT/shots/owner/shared/$1.png" 2>/dev/null
    log "SHARED FILE $1: cache/share/$f, $(stat -c %s "$OUT/shots/owner/shared/$1.png") bytes"
    mkdir -p $OUT/shared; cp "$OUT/shots/owner/shared/$1.png" "$OUT/shared/$1-original.${f##*.}"
  else log "SHARED FILE $1: none in cache/share"; fi
  back 1.5; dump; has 'Честитка от Яворец|Greetings from Yavorets' && back 1.5
}
einstall() {  # the devDebug build, Bulgarian, notifications allowed, first start through the intro
  yinst fresh || true
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
  ft_app_restart; warmup
  ndump ch; log "CHANNEL holidays: $(grep -m1 -oE "NotificationChannel\{mId='holidays'[^}]{0,200}" $OUT/notif-ch.txt | cut -c1-220)"
}

# ---------------------------------------------------------------- the 8:00 notice (API 26 / 35 / 36)
part_w40n() {
  local doze=0 o
  helper_install; mark w30c; ime_init
  case $PART in *26) CFG40=n26;; *35) CFG40=n35; doze=1;; *) CFG40=n36; doze=1;; esac
  o=owner/notice-$CFG40
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  einstall
  sec "N1. 25.12.2026: clock 07:58 → the notice at 8:00 (once, picture, „Изпрати честитка“ / „За празника“)"
  ehome; nset 122507582026.00; nalarm n1-0758
  nwait 25.12 420 && { ndetail 25.12; nexpand; shot $o/n01-25-12-expanded >/dev/null; log "SHADE 25.12: [$(texts 14 | cut -c1-500)]"; ncollapse
    NPIN=1 nlock $o/n02-25-12-lockscreen
    sec "N2. „Изпрати честитка“ → the editor for 25.12; then reopen and a clock change after 8:00 → no second notice"
    nexpand; ntap 'Изпрати честитка' && log "TAP send 25.12: editor $(has 'Честитка от Яворец' && echo OPENED || echo no); front $(fg); preview [$(grep -oE 'content-desc="Преглед на картичката[^"]*"' $OUT/ui.xml | head -1 | cut -c1-300)]"
    shot $o/n03-25-12-editor-from-notice >/dev/null
    log "AFTER the tap: notice still shown $(nshown)"
    back 1.5; ehome; launch >/dev/null; sleep 9; ehome; nset 122508302026.00; sleep 9
    log "NO SECOND 25.12: shown now $(nshown); posts for the day $(nposted) (must be 1)"
    [ $SDK -lt 30 ] && { sec "N2b. API $SDK: the card render time (share)"; eopen 2026-12-25; eshare render-$CFG40; eopen 2026-12-25; eshare render-$CFG40-2; ehome; }; }
  sec "N3. 27.12.2026 Стефановден: 07:59 → the notice; next day „Всички имена“ keeps the date"
  ehome; nset 122707592026.00; o2=$(nposted)
  nwait 27.12 300 && { ndetail 27.12; nexpand; shot $o/n04-27-12-expanded >/dev/null; ncollapse
    nset 122809002026.00; sleep 3; log "NEXT DAY 28.12 09:00: the 27.12 notice still shown $(nshown)"
    nexpand; ntap 'Всички имена' && log "TAP all names (28.12): sheet date 27.12 $(has '27 (декември|ДЕКЕМВРИ)' && echo YES || echo NO); Стефан $(has 'Стефан' && echo yes || echo no); [$(texts 10 | cut -c1-400)]"
    shot $o/n05-27-12-names-next-day >/dev/null; back 1.5; ehome; }
  sec "N4. 01.01.2027: clock 07:56, framework restart before 8:00 → the notice still comes"
  nset 010107562027.00; nalarm n4-before; softboot; nalarm n4-after-restart
  nwait 01.01 480 && { ndetail 01.01; nexpand; shot $o/n06-01-01-after-restart >/dev/null; ncollapse; }
  sec "N5. 19.02.2027 (quiet: no card button, no picture)$([ $doze = 1 ] && echo '; the device forced into Doze before 8:00')"
  ehome
  if [ $doze = 1 ]; then
    nset 021907552027.00; nalarm n5-before
    a input keyevent KEYCODE_SLEEP; sleep 2; a dumpsys battery unplug; sleep 1
    log "DOZE: $(a dumpsys deviceidle force-idle 2>&1 | tr -d '\r' | head -2 | tr '\n' ' '); state $(a dumpsys deviceidle get deep 2>&1 | tr -d '\r') at device $(dnow)"
    nwait 19.02-doze 1500; log "DOZE state when it came: $(a dumpsys deviceidle get deep 2>&1 | tr -d '\r')"
    a dumpsys deviceidle unforce >/dev/null 2>&1; a dumpsys battery reset >/dev/null 2>&1; a input keyevent KEYCODE_WAKEUP; sleep 2; a wm dismiss-keyguard >/dev/null 2>&1; sleep 1
  else
    nset 021907592027.00; nwait 19.02 300
  fi
  ndetail 19.02; nexpand; shot $o/n07-19-02-quiet >/dev/null; log "SHADE 19.02: [$(texts 12 | cut -c1-400)]"; ncollapse
  log "POSTS of the whole part: $(nposted) (25.12, 27.12, 01.01, 19.02 → 4 expected)"
  a logcat -b events -d -v time 2>/dev/null | tr -d '\r' | grep notification_enqueue | grep "$PKG,$NID," | cut -c1-200 > $OUT/notice-posts.txt
  log "POST times: $(cut -c1-18 $OUT/notice-posts.txt | tr '\n' ' ')"
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^CLOCK|^ALARM|^NOTICE|^SHADE|^LOCK|^TAP|^AFTER|^NO SECOND|^NEXT DAY|^SOFT|^DOZE|^POST|^SHARE|^EDITOR|^CHANNEL' $SUM | cut -c1-700 > $OUT/w40-summary.txt
  w30_end
}

# ---------------------------------------------------------------- run 2 of the notice: lock screen with a PIN, 19.02 quiet (+ Doze), API 26 focus
part_w40q() {
  local doze=0 o
  helper_install; mark w30c; ime_init
  case $PART in *26) CFG40=q26;; *35) CFG40=q35; doze=1;; *) CFG40=q36; doze=1;; esac
  o=owner/notice-$CFG40
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  einstall
  sec "Q1. 25.12.2026 07:59 → the notice; the lock screen (with a PIN)"
  ehome; nset 122507592026.00
  nwait 25.12 300 && { ndetail 25.12; NPIN=1 nlock $o/q01-25-12-lockscreen-pin; }
  if [ $SDK -lt 30 ]; then
    sec "Q1b. API $SDK: the editor opened from the notice — is the personal line focused / the keyboard up? (run 1 screenshot)"
    nexpand; ntap 'Изпрати честитка'; sleep 1.5; dump
    log "FOCUS from the notice: keyboard $(ime_shown); focused [$(grep -oE 'focused="true"[^>]*' $OUT/ui.xml | grep -oE '(text|content-desc)="[^"]*"' | head -2 | tr '\n' ' ')]; IME $(a settings get secure default_input_method | tr -d '\r')"
    shot $o/q02-26-editor-from-notice >/dev/null; back 1.5; back 1.5; ehome
    a am force-stop $PKG; sleep 1; dl day/2026-12-25/greeting; sleep 1.5; dump
    log "FOCUS from the link (cold): keyboard $(ime_shown); focused [$(grep -oE 'focused="true"[^>]*' $OUT/ui.xml | grep -oE '(text|content-desc)="[^"]*"' | head -2 | tr '\n' ' ')]"
    shot $o/q03-26-editor-cold >/dev/null; back 1.5; ehome
  fi
  sec "Q2. 19.02.2027 (quiet: no card button, no picture)$([ $doze = 1 ] && echo '; the device forced into Doze before 8:00')"
  ehome
  if [ $doze = 1 ]; then
    nset 021907552027.00; nalarm q2-before
    a input keyevent KEYCODE_SLEEP; sleep 2; a dumpsys battery unplug; sleep 1
    log "DOZE: $(a dumpsys deviceidle force-idle 2>&1 | tr -d '\r' | head -2 | tr '\n' ' '); state $(a dumpsys deviceidle get deep 2>&1 | tr -d '\r') at device $(dnow)"
    nwait 19.02-doze 1500; log "DOZE state when it came: $(a dumpsys deviceidle get deep 2>&1 | tr -d '\r')"
    a dumpsys deviceidle unforce >/dev/null 2>&1; a dumpsys battery reset >/dev/null 2>&1; a input keyevent KEYCODE_WAKEUP; sleep 2; a wm dismiss-keyguard >/dev/null 2>&1; sleep 1
  else
    nset 021907592027.00; nwait 19.02 300
  fi
  ndetail 19.02; nexpand; shot $o/q04-19-02-quiet >/dev/null; log "SHADE 19.02: [$(texts 12 | cut -c1-400)]"; ncollapse
  a logcat -b events -d -v time 2>/dev/null | tr -d '\r' | grep notification_enqueue | grep "$PKG,$NID," | cut -c1-200 > $OUT/notice-posts.txt
  log "POST times: $(cut -c1-18 $OUT/notice-posts.txt | tr '\n' ' ')"
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^CLOCK|^ALARM|^NOTICE|^SHADE|^LOCK|^FOCUS|^DOZE|^POST|^CHANNEL' $SUM | cut -c1-700 > $OUT/w40-summary.txt
  w30_end
}

# ---------------------------------------------------------------- Settings › Известия, „Моите хора“ (API 36)
part_w40p() {
  local o=owner/notice-settings p
  helper_install; mark w30c; ime_init
  CFG40=p36
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  einstall
  nset 122110002026.00  # run 3: from 21.12, so that 22.12 (Анастасия — not in the list) can be checked as silent
  sec "P1. Settings › Известия: the three switches; „Само за моите хора“ on; Стефан and Лазар added"
  leave; open_settings && settings_item '=Избери известията|=Choose notifications' >/dev/null; sleep 2.5  # run 1: the item is „Избери известията“
  settings_find '=Само за моите хора' >/dev/null; a input swipe $((W/2)) $((H*55/100)) $((W/2)) $((H*35/100)) 500; sleep 1.5; dump
  log "SWITCHES: Празници $(python3 $H_/find.py $OUT/ui.xml --state text '=Празници' 2>/dev/null | head -1); Имени дни $(python3 $H_/find.py $OUT/ui.xml --state text '=Имени дни' 2>/dev/null | head -1); Само за моите хора $(python3 $H_/find.py $OUT/ui.xml --state text '=Само за моите хора' 2>/dev/null | head -1)"
  shot $o/p01-three-switches >/dev/null
  tap text '=Само за моите хора' >/dev/null; sleep 2; dump; log "ONLY MINE on: [$(texts 30 | grep -oE 'text="(Моите хора[^"]*|Добави поне[^"]*|Име)"' | tr '\n' ' ')]"
  ime_use pc
  for n in Стефан Лазар; do
    # run 3: ime_del and ime_type were queued together in the helper and the deletes ate the first letters („фан“, „ар“) —
    # no delete now (the field starts empty, „Добави“ clears it); wait for the whole name and the hint „Имен ден: …“
    dump; p=$(python3 $W39 field $OUT/ui.xml); [ -n "$p" ] || { a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*40/100)) 500; sleep 1; dump; p=$(python3 $W39 field $OUT/ui.xml); }
    [ -n "$p" ] || { log "PERSON $n: FAIL — no field on the screen"; continue; }
    set -- $p; a input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )); sleep 1.5; ime_type "$n" 80
    for i in $(seq 1 15); do sleep 1; dump; has "text=\"$n\"" && has 'text="Имен ден: ' && break; done
    shot y40/$CFG40/person-$n >/dev/null
    if has "text=\"$n\"" && has 'text="Имен ден: '; then
      log "PERSON $n typed: OK — field [$n]; hint [$(grep -oE 'text="Имен ден: [^"]*"' $OUT/ui.xml | head -1)]"
    else
      log "PERSON $n typed: FAIL — field [$(grep -oE 'class="android.widget.EditText"[^>]*' $OUT/ui.xml | grep -oE 'text="[^"]*"' | head -1)]; hint [$(grep -oE 'text="(Имен ден: |Само малкото|„)[^"]*"' $OUT/ui.xml | head -1)]"
    fi
    # „Добави“ may be cut off at the bottom: brought up first; the IME action (Done → add) otherwise
    bring_any '=Добави' 3 >/dev/null && { a input tap $P_FOUND; sleep 2; } || { ime_action; sleep 2; }
    dump; log "PERSON $n after „Добави“: listed $(has "text=\"$n\"" && echo yes || echo NO); title [$(grep -oE 'text="Моите хора[^"]*"' $OUT/ui.xml | head -1)]"
  done
  top38 >/dev/null 2>&1; bring_any 'Моите хора' 6 >/dev/null; dump
  log "PEOPLE: [$(grep -oE 'text="(Моите хора[^"]*|Стефан|Лазар|Имен ден[^"]*|[0-9]+ [а-я]+[^"]*)"' $OUT/ui.xml | tr '\n' ' ' | cut -c1-500)]"
  shot $o/p02-my-people >/dev/null
  leave
  sec "P1b. 22.12.2026: a pure name day of names not in the list (Анастасия …) — must stay silent"
  ehome; nset 122207592026.00; b=$(nposted); sleep 150
  log "SILENT 22.12: posts $b → $(nposted) (must stay); device $(dnow); shown now $(nshown)"
  sec "P3. 27.12.2026: „от твоя списък“; the lock screen with a PIN hides the names"
  nset 122707592026.00; nwait 27.12 300 && { ndetail 27.12; nexpand; shot $o/p04-27-12-from-my-list >/dev/null; ncollapse
    a locksettings set-pin 1111 >/dev/null 2>&1; a settings put secure lock_screen_allow_private_notifications 0; sleep 1
    nlock $o/p06-27-12-lock-pin-hide-sensitive
    a settings put secure lock_screen_allow_private_notifications 1; nlock $o/p07-27-12-lock-pin-show-all
    a locksettings clear --old 1111 >/dev/null 2>&1; sleep 1; a wm dismiss-keyguard >/dev/null 2>&1; sleep 1; }
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^CLOCK|^NOTICE|^SWITCHES|^ONLY|^PERSON|^PEOPLE|^LOCK|^CHANNEL|^SILENT|^EDITOR' $SUM | cut -c1-700 > $OUT/w40-summary.txt
  w30_end
}

# ---------------------------------------------------------------- the editor (light, API 36) and dark / large font / English (API 35)
eday() {  # $1 — YYYY-MM-DD, $2 — shot dir: the editor of the day and its choices
  local d=$1 o=$2 k=${1:5:2}-${1:8:2}-${1:0:4} p
  eopen $d; shot $o/e-$k >/dev/null
  case $d in
    2026-12-25) tap text '=Имен ден|=Name day' >/dev/null && { sleep 2; dump; log "EDITOR $d name day: [$(grep -oE 'content-desc="(Преглед на картичката|Card preview)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-300)]; chips [$(echips)]"; shot $o/e-$k-name-day >/dev/null
      [ "${W40F:-0}" = 1 ] && { p=$(echip 'Емил'); [ -n "$p" ] && { a input tap $p; sleep 2.5; dump; shot $o/e-$k-name-day-emil >/dev/null
        log "EDITOR $d letter: Емил selected [$(python3 $W40 chipsel $OUT/ui.xml)]; preview changed $(python3 $W40 pdiff $OUT/shots/$o/e-$k-name-day.png $OUT/shots/$o/e-$k-name-day-emil.png "$(python3 $W40 bounds $OUT/ui.xml 'Преглед на картичката|Card preview' box)") % of its pixels"; }; }; };;
    2026-12-21|2026-12-22) tap text '=Сезон|=Season' >/dev/null && { sleep 2; dump; log "EDITOR $d season: [$(grep -oE 'content-desc="(Преглед на картичката|Card preview)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-300)]"; shot $o/e-$k-season >/dev/null; };;
    2026-12-27)
      log "EDITOR $d chips: [$(echips)]"; cp $OUT/shots/$o/e-$k.png $OUT/e-a.png 2>/dev/null
      p=""; [ "${W40F:-0}" = 1 ] || p=$(echip 'Венцислав'); [ -n "$p" ] && {  # run 2: 27.12 has only С-names (Стефан … Станислав) — W40F skips it a input tap $p; sleep 2.5; dump; shot $o/e-$k-other-name >/dev/null  # run 1: Стефка — the same С
        log "EDITOR $d other name: Венцислав selected [$(python3 $W40 chipsel $OUT/ui.xml)]; preview changed $(python3 $W40 pdiff $OUT/e-a.png $OUT/shots/$o/e-$k-other-name.png "$(python3 $W40 bounds $OUT/ui.xml 'Преглед на картичката|Card preview' box)") % of its pixels"; }
      ime_use pc; bring_any 'Лично за|Personal' 3 >/dev/null; p=$(python3 $W39 field $OUT/ui.xml); [ -n "$p" ] && { set -- $p; a input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )); sleep 1; ime_type "За Стефан — с обич от Яворец" 50; sleep 3; dump  # run 1: hide_ime (Back) closed the sheet
        log "EDITOR $d personal line (field: [$(grep -oE 'text="За Стефан[^"]*"' $OUT/ui.xml | head -1)]): [$(grep -oE 'content-desc="(Преглед на картичката|Card preview)[^"]*"' $OUT/ui.xml | head -1 | cut -c1-400)]"; shot $o/e-$k-personal-line >/dev/null; }
      eshare $CFG40-27-12 $o/e-$k-share-sheet;;
  esac
  back 1.5; dump; has 'Честитка от Яворец|Greetings from Yavorets' && back 1.5
}
part_w40e() {
  local o d
  helper_install; mark w30c; ime_init
  case $PART in w40d*) CFG40=dark; o=owner/greet-dark;; *) CFG40=light; o=owner/greet-light;; esac
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  einstall
  [ $CFG40 = dark ] && { dark yes; sleep 2; }
  sec "E1. The editor ($CFG40): 25.12 (Празник / Имен ден), 27.12 (names, personal line, share), 22.12 (Имен ден / Сезон), 01.01.2027, 02.05.2027, 06.05.2027, 17.12.2027"
  if [ $CFG40 = light ]; then
    for d in 2026-12-25 2026-12-27 2026-12-21 2026-12-22 2027-01-01 2027-05-02 2027-05-06 2027-12-17; do eday $d $o; done  # 21.12: the solstice day in Sofia time (run 1: no choice on 22.12)
    nset 122510002026.00; dl day/2026-12-25; log "DAY SHEET 25.12: [$(texts 10 | cut -c1-400)]"; shot $o/d-25-12-day-sheet >/dev/null; back 1.5
    nset 122710002026.00; dl day/2026-12-27; log "DAY SHEET 27.12: [$(texts 10 | cut -c1-400)]"; shot $o/d-27-12-day-sheet >/dev/null; back 1.5
  else
    for d in 2026-12-25 2026-12-27 2026-12-21 2027-01-01; do eday $d $o; done
    nset 122510002026.00; dl day/2026-12-25; shot $o/d-25-12-day-sheet >/dev/null; back 1.5
    sec "E2. Dark: the 8:00 notice of 06.01.2027 (run 1: 27.12 was already shown at 10:00 when the editor moved the clock there)"
    ehome; nset 010607592027.00; nwait 06.01-dark 300 && { ndetail 06.01-dark; nexpand; shot $o/n-06-01-expanded-dark >/dev/null; ncollapse; }
    dark no; sleep 2
    sec "E3. Large font (1.5), light: the editor of 25.12"
    a settings put system font_scale 1.5; sleep 2; eday 2026-12-25 owner/greet-extra; a settings put system font_scale 1.0; sleep 2
    sec "E4. English: the editor of 27.12, the day sheet and the 8:00 notice of 01.01.2027"
    a cmd locale set-app-locales $PKG --locales en-US; a am force-stop $PKG; sleep 1
    eopen 2026-12-27; shot owner/greet-extra/en-e-12-27-2026 >/dev/null; back 1.5
    dl day/2026-12-27; log "DAY SHEET EN 27.12: [$(texts 10 | cut -c1-300)]"; shot owner/greet-extra/en-d-27-12-day-sheet >/dev/null; back 1.5
    ehome; nset 010707592027.00; nwait 07.01-en 300 && { ndetail 07.01-en; nexpand; shot owner/greet-extra/en-n-07-01-expanded >/dev/null; ncollapse; }
    a cmd locale set-app-locales $PKG --locales bg-BG
  fi
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^CLOCK|^EDITOR|^SHARE|^SHARED|^DAY SHEET|^NOTICE|^CHANNEL' $SUM | cut -c1-700 > $OUT/w40-summary.txt
  w30_end
}

part_w40f() {  # run 3: the letter (25.12 Христо → Емил), the personal line and the share with it (27.12)
  local o=owner/greet-light
  helper_install; mark w30c; ime_init
  CFG40=light; W40F=1
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  einstall
  sec "F1. 25.12 name day: another name → another letter; 27.12: the personal line, share with it"
  eday 2026-12-25 $o; eday 2026-12-27 $o
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^CLOCK|^EDITOR|^SHARE|^SHARED' $SUM | cut -c1-700 > $OUT/w40-summary.txt
  w30_end
}
part_w40g() {  # run 5: another letter by another name (07.01.2027 Ивановден: Иван → Ваня, the card with the letter) and the
  # personal line „За баба Мария“ on the shared card (25.12 has the star drawing without a letter and no name chips)
  local o=owner/greet-letter p i t
  helper_install; mark w30c; ime_init
  CFG40=light
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  einstall
  sec "G1. 07.01.2027: the letter chips; Иван → Ваня changes the letter on the preview"
  eopen 2027-01-07; sleep 2; dump; shot $o/g01-07-01-ivan >/dev/null
  log "LETTER chips: [$(python3 $W40 chipsel $OUT/ui.xml)]; preview [$(grep -oE 'content-desc="Преглед на картичката[^"]*"' $OUT/ui.xml | head -1 | cut -c1-200)]"
  p=$(echip 'Ваня')
  if [ -n "$p" ]; then a input tap $p; sleep 3; dump; shot $o/g02-07-01-vanya >/dev/null
    log "LETTER Ваня: selected [$(python3 $W40 chipsel $OUT/ui.xml)]; preview changed $(python3 $W40 pdiff $OUT/shots/$o/g01-07-01-ivan.png $OUT/shots/$o/g02-07-01-vanya.png "$(python3 $W40 bounds $OUT/ui.xml 'Преглед на картичката' box)") % of its pixels (box $(python3 $W40 bounds $OUT/ui.xml 'Преглед на картичката' box))"
  else log "LETTER Ваня: FAIL — chip not found"; fi
  sec "G2. The personal line „За баба Мария“ (typed in full, no delete, no Back): in the preview, then shared"
  ime_use pc; bring_any 'Лично за' 3 >/dev/null; dump; p=$(python3 $W39 field $OUT/ui.xml)
  if [ -n "$p" ]; then set -- $p; a input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )); sleep 1.5; ime_type "За баба Мария" 80
    for i in $(seq 1 15); do sleep 1; dump; has 'text="За баба Мария"' && break; done
    t=$(grep -oE 'content-desc="Преглед на картичката[^"]*"' $OUT/ui.xml | head -1)
    log "LINE: field $(has 'text="За баба Мария"' && echo 'OK [За баба Мария]' || echo "FAIL [$(grep -oE 'class="android.widget.EditText"[^>]*' $OUT/ui.xml | grep -oE 'text="[^"]*"' | head -1)]"); in the preview description $(echo "$t" | grep -q 'За баба Мария' && echo YES || echo NO); [$(echo "$t" | cut -c1-260)]"
    shot $o/g03-07-01-line-field >/dev/null
    top38 >/dev/null 2>&1; sleep 1; shot $o/g04-07-01-line-preview >/dev/null
    eshare g-07-01-line $o/g05-share-sheet
  else log "LINE: FAIL — no field"; fi
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^CLOCK|^EDITOR|^LETTER|^LINE|^SHARE|^SHARED' $SUM | cut -c1-700 > $OUT/w40-summary.txt
  w30_end
}
part_w40c_all() {
  case "$W40C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w40n*) part_w40n;;
    w40q*) part_w40q;;
    w40p*) part_w40p;;
    w40e*|w40d*) part_w40e;;
    w40f*) part_w40f;;
    w40g*) part_w40g;;
  esac
  return 0
}
