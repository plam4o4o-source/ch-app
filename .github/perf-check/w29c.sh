# TEMPORARY (debug/w29-check; results in emulator-results/v148check): emulator check of the events hotfix
# 70dfb4aa (claude/charming-rubin-3lzor2, the 1.2.48 candidate) against release 1.2.47 = main 8ff0e84c.
# Loaded by run.sh after w27c.sh; uses the functions of the older parts. Builds (same throwaway key, same package
# org.chyavorec.app, so 1.2.47 → 1.2.48 is a real in-place update that keeps the data):
#   app.apk      — prodRelease (minified) x86_64 of 70dfb4aa, versionCode 2000800
#   app-base.apk — prodRelease (minified) x86_64 of 8ff0e84c (1.2.47), versionCode 2000700
# Parts (names ending in 26 — API 26, in 36x — API 36):
#   w29u26 / w29u36x — 1 upgrade path (bells + pinned shortcuts on 1.2.47, install over, migration), 2 the events list,
#                      calendar, leaves, 3 Home and the widget, 4 the clock at 21 Dec and 1 Jan 2027
#   w29n26 / w29n36x — 5 Settings › Известия › „Събития“ and the bell (snackbar „Включи“), the reminder with the
#                      switch off (none) and on (arrives), on a fresh install of the candidate
# Device clock: 13 Dec 2026 10:00 Europe/Sofia unless a step says otherwise.
W29C_PARTS=" w29u26 w29u36x w29n26 w29n36x "
W20_PARTS="$W20_PARTS $W29C_PARTS"
WX=$H_/w29c.py
L_REMIND='=Напомни ми|=Remind me'
L_UNREMIND='=Премахни напомнянето|=Remove the reminder'
RX_SWITCHOFF='Напомнянията за събития са изключени|Event reminders are turned off'
L_SWITCHON='=Включи|=Turn on'
RX_EVSWITCH='^(Събития|Events)$'
T_IGN='Игнажден'; T_SIL='Силивистри'; T_BOG='Богоявление'; T_XMAS='Коледа — Дядо Коледа пристига'; T_NY='Нова година'; T_PEL='Празник на пелина'
F_EVLIST=612423772c0c154bffdd7e11b5c640bfc1ddeca2ac901e3f0e4d789a0305a85f   # sha256("events:list") — the 1.2.47 cache
F_EVLISTH=3111e84832a545071aec2e0ef263b24aaa12d794051cd0f53d1e2a730e049d2f  # sha256("events:list#sha256")
F_EVV2=28be698d91fa5b369cf4e08352deb71d32ab61e9ac58647d223367d6b0fb0aa3     # sha256("events:v2") — the 1.2.48 cache
F_EVV2H=b5c8a0fa724f16cd23cc582962e3b06b64b2c67d3114597975f73db31eb98b31    # sha256("events:v2#sha256")

w29_cfg() { CFG=$1; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt; }
w29_tz() {  # Europe/Sofia on every API level (ft_tz + the AlarmManager binder call that API 26 needs)
  ft_tz Europe/Sofia
  # (run 1: a bare TIMEZONE_CHANGED broadcast without the time-zone extra crashed SystemUI on API 26 — not sent any more;
  # the AlarmManager call sends the proper one)
  if [ "$SDK" -lt 29 ]; then a service call alarm 3 s16 Europe/Sofia >/dev/null 2>&1; sleep 1; fi
  w29_sysdlg
  log "TZ: $(a "date '+%a %Y-%m-%d %H:%M:%S %Z'" | tr -d '\r'); persist.sys.timezone $(a getprop persist.sys.timezone | tr -d '\r')"
}
w29_sysdlg() {  # system „… has stopped / спря / не отговаря“ dialogs (ft_sysdlg misses „спря“): closed and logged
  local i
  for i in 1 2 3; do
    dump || return 0
    has 'keeps stopping|has stopped|isn.t responding|спира|спря|не отговаря' || return 0
    log "(system dialog: $(texts 3 | cut -c1-160) → closed)"
    tap text '=Close app|=Затваряне на приложението|=Затваряне|=OK|=Wait|=Изчакване' >/dev/null || back 1; sleep 3
  done
}
w29_at() {  # $1 — MMDDhhmmYYYY.ss (Europe/Sofia), [$2 — keep: do not restart the app]
  set_date $1; w29_sysdlg
  [ "${2:-}" = keep ] || ft_app_restart
}
w29_end() {
  sec "Z0. Crashes and ANRs of the whole part"
  log "W29C $PART (API $SDK): $(since_fatal w29c); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR lines $(grep -c 'ANR in ' $OUT/logcat-live.txt), app process deaths $(grep -cE 'Process org\.chyavorec\.app[^ ]* .*has died' $OUT/logcat-live.txt)"
  log "W29C $PART app FATAL blocks: $(grep -A3 'FATAL EXCEPTION' $OUT/logcat-live.txt | grep -c 'Process: org\.chyavorec'); ANR of the app: $(grep -cE 'ANR in org\.chyavorec' $OUT/logcat-live.txt)"
  grep -E 'FATAL EXCEPTION|ANR in |Process: org\.chyavorec' -A2 $OUT/logcat-live.txt | head -24 | cut -c1-240 | tee -a $SUM
  log "W29C $PART app log lines with events.key-migration / EventKey / WM errors: $(grep -E 'key-migration|EventKey|WM-WorkerWrapper.*(fail|Fail)|WM-.*Exception' $OUT/logcat-live.txt | head -6 | cut -c1-220 | tr '\n' '|')"
  all_sheets
  diag_end
}

# ---------------------------------------------------------------- state: DB rows, WorkManager, cache files, shortcuts
w29_pull() {  # $1 — label → $OUT/state/$1/: chitalishte.db, androidx.work.workdb (+wal/shm), prefs, notification dump
  local d=$OUT/state/$1 f
  mkdir -p $d
  for f in databases/chitalishte.db databases/chitalishte.db-wal databases/chitalishte.db-shm no_backup/androidx.work.workdb no_backup/androidx.work.workdb-wal no_backup/androidx.work.workdb-shm databases/androidx.work.workdb databases/androidx.work.workdb-wal databases/androidx.work.workdb-shm; do
    [ -s $d/$(basename $f) ] && continue
    timeout 30 adb exec-out "cat /data/data/$PKG/$f 2>/dev/null" > $d/$(basename $f) 2>/dev/null; [ -s $d/$(basename $f) ] || rm -f $d/$(basename $f)
  done
  a "cat /data/data/$PKG/shared_prefs/event-keys.xml 2>/dev/null" | tr -d '\r' > $d/event-keys.xml
  timeout 20 adb exec-out "cat /data/data/$PKG/files/datastore/settings.preferences_pb 2>/dev/null" > $d/settings.pb 2>/dev/null
  a "ls -l /data/data/$PKG/no_backup/cache/public/ 2>/dev/null" | tr -d '\r' > $d/cache-public.txt
  a dumpsys jobscheduler 2>/dev/null | tr -d '\r' > $d/jobscheduler-all.txt
  grep -E "JOB #.*$PKG" $d/jobscheduler-all.txt | sort -u > $d/jobs.txt
  grep -nE "$PKG" $d/jobscheduler-all.txt | head -60 > $d/jobscheduler-app-lines.txt; rm -f $d/jobscheduler-all.txt
  log "STATE $1: $(python3 $WX rem $d)"
  python3 $WX work $d | tee -a $SUM
  log "STATE $1: event-keys prefs [$(grep -oE '<boolean[^>]*>' $d/event-keys.xml | tr '\n' ' ')]; notify_events [$(python3 $W15 prefs-dump $d/settings.pb 2>/dev/null | grep -E 'notify_events' | tr '\n' ' ')]"
  log "STATE $1: public cache — events:list $(grep -q $F_EVLIST $d/cache-public.txt && echo PRESENT || echo absent), events:list#sha256 $(grep -q $F_EVLISTH $d/cache-public.txt && echo PRESENT || echo absent), events:v2 $(grep -q $F_EVV2 $d/cache-public.txt && echo "PRESENT ($(grep $F_EVV2 $d/cache-public.txt | awk '{print $5}') bytes)" || echo absent), events:v2#sha256 $(grep -q $F_EVV2H $d/cache-public.txt && echo PRESENT || echo absent); $(grep -c '\.json' $d/cache-public.txt) files"
  log "STATE $1: app jobs in JobScheduler: $(grep -cE '^ *JOB #' $d/jobs.txt) [$(grep -oE 'JOB #[^ ]+' $d/jobs.txt | tr '\n' ' ' | cut -c1-200)]"
}
w29_shortcuts() {  # $1 — label: the pinned shortcuts (ids, labels, flags, the intent data)
  a dumpsys shortcut 2>/dev/null | tr -d '\r' > $OUT/shortcut-$1.txt
  awk -v p="Package: $PKG" 'index($0, p) {f=1; print; next} f && /(Package|Launcher): / {f=0} f' $OUT/shortcut-$1.txt > $OUT/shortcut-$1-app.txt
  log "SHORTCUTS $1: $(grep -oE 'ShortcutInfo \{id=[^,]+|shortLabel=[^,]+|flags=0x[0-9a-f]+ \[[^]]*\]|dat=[^ ]+|disabledMessage=[^,]+' $OUT/shortcut-$1-app.txt | sed 's/ShortcutInfo {/ |/' | tr '\n' ' ' | cut -c1-900)"
}
w29_force() {  # $1 — JobScheduler id: forced run; API 34+ WorkManager puts its jobs in a namespace (run 3 on API 36:
  # „Could not find job“ without it)
  local r
  r=$(a cmd jobscheduler run -f $PKG $1 2>&1 | tr -d '\r' | head -1)
  if echo "$r" | grep -qi 'could not find'; then
    r="$r; with -n androidx.work.systemjobscheduler: $(a cmd jobscheduler run -f -n androidx.work.systemjobscheduler $PKG $1 2>&1 | tr -d '\r' | head -1)"
  fi
  echo "$r"
}
w29_notif() {  # $1 — label → the count of event-reminder notifications (stdout: the number)
  a dumpsys notification --noredact 2>/dev/null | tr -d '\r' > $OUT/notif-$1.txt
  python3 $WX notif $OUT/notif-$1.txt | tee -a $SUM | grep -oE 'NOTIFICATIONS: [0-9]+' | grep -oE '[0-9]+'
}

# ---------------------------------------------------------------- the events list (Новини › Календар, list view)
ev_list_open() {
  local i
  w29_sysdlg
  link_pkg "$EVENTS_URL" >/dev/null; sleep 5
  for i in 1 2 3; do dump; has "$RX_BACK" || break; back 1.5; done
  cal_checked || segment calendar
  dump; has 'content-desc="(List view|Изглед списък)"' && { tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
  for i in 1 2 3 4 5 6 7 8 9 10; do dump; has 'text="[^"]*(Игнажден|Коледа|Блага Димитрова|Силивистри|Празник на пелина)' && return 0; sleep 3; done
  log "EVENTS list: no known title after 30 s: $(texts 12 | cut -c1-300)"; debug_ui evlist; return 1
}
ev_top() {  # top of the list; a swipe read as a tap (slow API 26) opens a leaf → back to the list
  local i
  top_of; sleep 0.5
  for i in 1 2; do dump; has "$RX_BACK" || return 0; log "(top_of opened a screen: $(texts 3 | cut -c1-100) → back)"; back 1.5; done
}
ev_collect() {  # $1 — label: the list from the top, scrolled slowly; rows → $OUT/events-$1.txt (+ shots)
  local i n same=0 top
  ev_list_open
  ev_top; sleep 1; dims
  : > $OUT/events-$1.txt
  mkdir -p $OUT/evlist
  top=$((H*10/100))
  for i in $(seq 1 12); do
    dump; cp $OUT/ui.xml $OUT/evlist/$1-$i.xml 2>/dev/null; shot evlist/$1-$i >/dev/null
    python3 $WX seq $OUT/ui.xml $top $((H*93/100)) > $OUT/seq.txt
    n=$(python3 $WX merge $OUT/events-$1.txt $OUT/seq.txt)
    [ "$n" = 0 ] && same=$((same + 1)) || same=0
    [ $same -ge 2 ] && break
    grep -qE 'Стефан Кралев|Силивистри|Жан-Батист Молиер' $OUT/events-$1.txt && [ $i -ge 3 ] && break
    a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*38/100)) 700; sleep 1.5
  done
  log "EVENTS $1 ($(a "date '+%d %b %Y %H:%M %Z'" | tr -d '\r')): $(wc -l < $OUT/events-$1.txt) rows"
  python3 $WX evcheck $OUT/events-$1.txt $2 | tee -a $SUM
  top_of
}
ev_open() {  # $1 — title: scrolls the list to it and opens the leaf
  ev_list_open || return 1
  ev_top
  scroll_find "$1" 16 || { log "EVENT '$1' not found in the list"; debug_ui ev-notfound; return 1; }
  a input tap $P_FOUND; sleep 4; dump; has "$RX_BACK"
}
ev_leaf_log() {  # $1 — label
  local i
  dump; cap $1 0
  for i in 1 2; do a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 500; sleep 1.2; cap $1-$((i + 1)) 0; done
  log "LEAF $1: $(texts 30 | cut -c1-700)"
  log "LEAF $1: „Повтаря се“ $(grep -q 'Повтаря се\|повтаря се' $OUT/a11y/$CFG/$1*.xml 2>/dev/null && echo 'PRESENT (!)' || echo absent); bell $(cat $OUT/a11y/$CFG/$1*.xml 2>/dev/null | grep -qE 'Премахни напомнянето' && echo 'SET (Премахни напомнянето)' || (cat $OUT/a11y/$CFG/$1*.xml 2>/dev/null | grep -q 'Напомни ми' && echo 'not set (Напомни ми)' || echo 'no bell button'))"
  top_of
}
bell_state() {  # → "SET" / "off" / "none" on the open leaf (scrolls to the actions)
  local i
  for i in 1 2 3 4 5; do dump; has 'Премахни напомнянето|Remove the reminder' && { echo SET; return; }; has '"Напомни ми"|"Remind me"' && { echo off; return; }; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*42/100)) 500; sleep 1; done
  echo none
}
bell_tap() {  # taps the bell on the open leaf → 0 if the button was found
  local i p
  for i in 1 2 3 4 5; do dump; p=$(xy text "$L_REMIND|$L_UNREMIND" --maxy $((H*92/100))); [ -z "$p" ] && p=$(xy content-desc "$L_REMIND|$L_UNREMIND" --maxy $((H*92/100))); [ -n "$p" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*42/100)) 500; sleep 1; done
  [ -n "$p" ] || { log "BELL: no bell button: $(texts 14 | cut -c1-300)"; return 1; }
  a input tap $p; sleep 0.8
}
bell_set() {  # $1 — title, $2 — label: opens the leaf and sets its bell (if not set)
  local s
  ev_open "$1" || return 1
  s=$(bell_state)
  if [ "$s" = off ]; then bell_tap; sleep 1.5; dismiss >/dev/null; s=$(bell_state); fi
  cap $2 0
  log "BELL '$1': now $s; snackbar [$(grep -oE 'text="(Ще получиш напомняне|Напомнянията за събития|Известията за събития|Събитието е минало)[^"]*"' $OUT/ui.xml | head -1)]; leaf: $(texts 6 | cut -c1-200)"
  [ "$s" = SET ]
}
pin_event() {  # $1 — title, $2 — label: the leaf's „Още действия“ → „Добави на началния екран“ → the launcher dialog
  ev_open "$1" || return 1
  top_of; dump
  tap content-desc '=Още действия|=More actions' >/dev/null || { log "PIN $2: no „Още действия“ on the leaf: $(texts 10 | cut -c1-200)"; return 1; }
  sleep 1.5; dump; shot shortcuts/$2-menu >/dev/null
  tap text '=Добави на началния екран|=Add to home screen' >/dev/null || { log "PIN $2: no „Добави на началния екран“ in the menu: $(texts 8 | cut -c1-200)"; back 1.5; return 1; }
  pin_dialog $2
  sleep 2; dump; log "PIN $2: after the dialog: fg $(fg); $(texts 6 | cut -c1-200)"
  leave
}
home_shortcut() {  # $1 — shortcut label on the home screen, $2 — label: taps it, logs what opens
  local i p
  go_home 3; dims
  for i in 0 1 2; do dump; p=$(xy text "=$1" --maxy $((H*90/100))); [ -n "$p" ] && break; a input swipe $((W*88/100)) $((H*55/100)) $((W*12/100)) $((H*55/100)) 220; sleep 2; done
  shot shortcuts/$2-home >/dev/null
  [ -n "$p" ] || { log "HOME SHORTCUT '$1' not found on the home pages: $(texts 16 | cut -c1-260)"; go_home 2; return 1; }
  a input tap $p; sleep 5; dump; cap $2-opened 0
  log "HOME SHORTCUT '$1' tapped → fg $(fg); $(texts 10 | cut -c1-300)"
  leave
}
home_check() {  # $1 — label: Home — the „Предстоящи събития“ cards and the 30-day count
  local i
  ready >/dev/null; tab home >/dev/null; sleep 4; top_of
  mkdir -p $OUT/home
  for i in 1 2 3 4 5 6 7 8; do
    dump; cp $OUT/ui.xml $OUT/home/$1-$i.xml; shot home/$1-$i >/dev/null
    has 'през следващите 30 дни' && log "HOME $1 count: [$(python3 $WX around $OUT/ui.xml 'през следващите 30 дни' 3)]"
    has 'Предстоящи събития' && log "HOME $1 upcoming: $(python3 $WX after $OUT/ui.xml '^Предстоящи събития' 14)"
    has 'Предстоящи събития' && has 'през следващите 30 дни' && [ $i -ge 2 ] && break
    a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*42/100)) 600; sleep 1.5
  done
  top_of
}
widget_check() {  # $1 — label: the main widget on the home screen (events lines)
  wd_state widget-$1
  log "WIDGET $1 texts: $(python3 $H_/find.py $OUT/ui.xml --widget-texts $PKG | tr '\n' '|' | cut -c1-500)"
}
cal_check() {  # $1 — label: the calendar view of the month, the marked days
  ev_list_open
  dump; has 'content-desc="(Calendar view|Изглед календар)"' && { tap content-desc '=Calendar view|=Изглед календар' >/dev/null; sleep 2.5; }
  cap cal-$1 0
  log "CALENDAR $1: $(python3 $WX calmarks $OUT/ui.xml); header: $(grep -oE 'text="[^"]*20(26|27)"' $OUT/ui.xml | head -2 | tr '\n' ' ')"
  dump; has 'content-desc="(List view|Изглед списък)"' && { tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
}
notif_toggle() {  # $1 — on | off: Settings › Известия › „Събития“ → the wanted state; logs the before / after
  local s p i
  w29_sysdlg
  open_settings || return 1
  settings_item '=Избери известията|=Choose notifications' >/dev/null || { leave; return 1; }
  sleep 2.5
  for i in 1 2 3 4 5 6; do dump; p=$(xy text '=Събития|=Events' --maxy $((H*92/100))); [ -n "$p" ] && break; sw_up 300; sleep 1; done
  [ -n "$p" ] || { log "SWITCH: „Събития“ not found: $(texts 16 | cut -c1-300)"; debug_ui switch; leave; return 1; }
  s=$(python3 $WX toggle $OUT/ui.xml "$RX_EVSWITCH")
  if { [ $1 = off ] && echo "$s" | grep -q 'checked=true'; } || { [ $1 = on ] && echo "$s" | grep -q 'checked=false'; }; then
    a input tap $p; sleep 2; dump
    # the label did not toggle it → the switch itself
    [ "$(python3 $WX toggle $OUT/ui.xml "$RX_EVSWITCH" | grep -oE 'checked=[a-z]+')" = "$(echo "$s" | grep -oE 'checked=[a-z]+')" ] && { p=$(python3 $WX toggle $OUT/ui.xml "$RX_EVSWITCH" | grep -oE '@ [0-9]+ [0-9]+' | cut -c3-); [ -n "$p" ] && { log "SWITCH: label tap did not toggle → tap the switch @ $p"; a input tap $p; sleep 2; dump; }; }
  fi
  cap switch-$1-$(date +%s) 0
  log "SWITCH „Събития“ → $1: before [$s] after [$(python3 $WX toggle $OUT/ui.xml "$RX_EVSWITCH")]; desc: $(grep -oE 'text="Напомнянията, зададени[^"]*"' $OUT/ui.xml | head -1)"
  leave
}
switch_state() { open_settings >/dev/null && settings_item '=Избери известията|=Choose notifications' >/dev/null; sleep 2; dump; local i; for i in 1 2 3; do has 'text="(Събития|Events)"' && break; sw_up 300; sleep 1; dump; done; python3 $WX toggle $OUT/ui.xml "$RX_EVSWITCH"; leave >/dev/null; }

# ---------------------------------------------------------------- part u: upgrade, list, Home, clock
part_w29u() {
  local r s
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w29c
  w29_tz
  sec "1a. Install 1.2.47 ($(cut -c1-110 apk-base-ref.txt)) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia"
  set_date 121310002026.00
  inst app-base.apk base apk-base-ref.txt || { log "BASE install failed — part stops"; w29_end; return; }
  w29_cfg base
  launch >/dev/null; sleep 8; dismiss; ready; dims
  link_pkg "$EVENTS_URL" >/dev/null; sleep 10; ev_list_open
  ev_collect base ref
  log "1.2.47 list (reference): $(head -14 $OUT/events-base.txt | cut -c1-80 | tr '\n' '|')"
  sec "1b. On 1.2.47: bells on Игнажден (20.12), Силивистри (15.01, rolled to 2027) and — informational — Богоявление (06.01; the 2027 site title is „Богоявление · Йордановден“); pinned shortcuts to Игнажден and Силивистри"
  bell_set "$T_IGN" b-bell-ignazhden; leave
  bell_set "$T_SIL" b-bell-silivistri; leave
  bell_set "$T_BOG" b-bell-bogoyavlenie; leave
  pin_event "$T_IGN" b-pin-ignazhden
  pin_event "$T_SIL" b-pin-silivistri
  w29_shortcuts before
  go_home 3; shot shortcuts/before-home >/dev/null
  a am force-stop $PKG; sleep 2
  w29_pull before
  sec "1c. adb install -r of the candidate over 1.2.47 (data kept), then open it"
  mark upd-pre
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1)
  log "adb install -r: $r; now: $(ver)"
  sleep 3
  w29_shortcuts after-install-not-opened
  mark upd-first
  w29_cfg upgraded
  r=$(launch | tr '\n' ' '); log "first launch after the update: $r"
  sleep 4; wn36 01-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  sleep 2; dismiss; ready >/dev/null
  sleep 20
  log "after the first launch: $(since_fatal upd-first); process $(a pidof $PKG | tr -d '\r')"
  w29_pull after-open
  w29_shortcuts after-open
  sec "1d. The bells in the UI after the update (leaves of Игнажден, Силивистри, Богоявление); the pinned shortcuts"
  ev_open "$T_IGN" && { s=$(bell_state); cap u-leaf-ignazhden 0; log "UPGRADE bell Игнажден: $s (expected SET)"; }; leave
  ev_open "$T_SIL" && { s=$(bell_state); cap u-leaf-silivistri 0; log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  ev_open "Богоявление · Йордановден" && { s=$(bell_state); cap u-leaf-bogoyavlenie 0; log "UPGRADE bell Богоявление · Йордановден (informational): $s"; }; leave
  home_shortcut "$T_IGN" u-sc-ignazhden
  home_shortcut "$T_SIL" u-sc-silivistri
  a am force-stop $PKG; sleep 1; w29_pull after-ui; launch >/dev/null; sleep 5; dismiss; ready >/dev/null
  log "UPGRADE: $(since_fatal upd-pre)"

  sec "2. The events list on the candidate (13 Dec 2026 10:00): cards, order, the calendar, the leaves"
  w29_cfg list-dec13
  ev_collect dec13 dec13
  cal_check dec13
  ev_open "$T_XMAS" && { ev_leaf_log leaf-xmas; log "LEAF Коледа: period line „18–23 декември 2026“ $(grep -q '18–23 декември 2026' $OUT/a11y/$CFG/leaf-xmas*.xml && echo SHOWN || echo 'NOT SHOWN')"; }; leave
  ev_open "$T_PEL" && { ev_leaf_log leaf-pelin; log "LEAF Празник на пелина: undated line $(grep -q 'декември 2026 — без точен ден' $OUT/a11y/$CFG/leaf-pelin*.xml && echo 'SHOWN („декември 2026 — без точен ден“)' || echo 'NOT SHOWN')"; }; leave
  ev_open "$T_IGN" && ev_leaf_log leaf-ignazhden; leave

  sec "3. Home: „Предстоящи събития“ and the 30-day count (expected 8: Коледа, Игнажден, Нова година, Блага Димитрова, Умберто Еко, Богоявление · Йордановден, Ивановден, Стефан Кралев); the main widget"
  w29_cfg home-dec13
  home_check dec13
  pin_from_settings 'Добави уиджета|Add the .* widget|Add the widget' main
  widget_check dec13

  sec "4a. Clock → 21 Dec 2026 10:00: Коледа is ongoing"
  w29_at 122110002026.00
  w29_cfg list-dec21
  ev_collect dec21 dec21
  ev_open "$T_XMAS" && { ev_leaf_log leaf-xmas-dec21; log "LEAF Коледа on 21 Dec: countdown 'днес' $(grep -qE 'text="днес"|днес' $OUT/a11y/$CFG/leaf-xmas-dec21.xml && echo shown || echo absent)"; }; leave
  w29_cfg home-dec21; home_check dec21; widget_check dec21
  w29_pull dec21
  w29_notif dec21 >/dev/null
  sec "4b. Clock → 1 Jan 2027 10:00: December is gone, January 2027 is listed"
  w29_at 010110002027.00
  w29_cfg list-jan01
  ev_collect jan01 jan01
  cal_check jan01
  w29_cfg home-jan01; home_check jan01; widget_check jan01
  w29_pull jan01

  ft_date_restore; ft_app_restart
  a svc power stayon false
  w29_end
}

# ---------------------------------------------------------------- part n: the „Събития“ switch and the bell
part_w29n() {
  local s n job k p
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w29c
  w29_tz
  sec "5a. Candidate fresh install, clock 13 Dec 2026 10:00 Europe/Sofia; the switch Settings › Известия › „Събития“ off"
  w29_at 121310002026.00
  w29_cfg notif
  ev_list_open
  notif_toggle off
  log "SWITCH state read back: $(switch_state)"
  a am force-stop $PKG; sleep 1; w29_pull n-switch-off; launch >/dev/null; sleep 5; dismiss; ready >/dev/null
  sec "5b. With the switch off, tap the bell of Игнажден: the snackbar with „Включи“; tap „Включи“ → switch on and the bell set"
  if ev_open "$T_IGN"; then
    log "BELL before: $(bell_state)"
    bell_tap; sleep 1.2; dump; cap n-snackbar 0
    log "SNACKBAR: text $(has "$RX_SWITCHOFF" && echo SHOWN || echo absent) [$(grep -oE 'text="(Напомнянията за събития|Event reminders)[^"]*"' $OUT/ui.xml | head -1)]; action „Включи“ $(xy text "$L_SWITCHON" >/dev/null; [ -n "$(xy text "$L_SWITCHON")" ] && echo SHOWN || echo absent); bell $(has 'Премахни напомнянето' && echo 'SET (!)' || echo 'not set')"
    p=$(xy text "$L_SWITCHON")
    if [ -n "$p" ]; then a input tap $p; sleep 2.5; dump; cap n-after-vklyuchi 0
      log "AFTER „Включи“: bell $(bell_state); snackbar [$(grep -oE 'text="(Ще получиш напомняне|Напомнянията за събития)[^"]*"' $OUT/ui.xml | head -1)]"
    else log "SNACKBAR: no „Включи“ to tap: $(texts 14 | cut -c1-300)"; fi
  fi
  leave
  log "SWITCH state after „Включи“: $(switch_state)"
  a am force-stop $PKG; sleep 1; w29_pull n-after-vklyuchi; launch >/dev/null; sleep 5; dismiss; ready >/dev/null
  sec "5c. Switch off again; clock → 19 Dec 2026 18:00:20 (the Игнажден reminder time, 18:00 the day before): NO reminder"
  notif_toggle off
  log "SWITCH state: $(switch_state)"
  go_home 2
  w29_pull n-before-off-fire
  k=$(w29_notif n-before-off)
  mark offfire
  w29_at 121918002026.20 keep
  for n in 1 2 3 4 5 6; do sleep 10; s=$(w29_notif n-off-wait-$n); [ "${s:-0}" -gt "${k:-0}" ] && break; done
  log "OFF: after 60 s at the reminder time: event-reminder notifications $s (before $k)"
  w29_pull n-off-wait
  job=$(python3 $WX due $OUT/state/n-off-wait 'Игнажден|игнажден' | head -1)
  if [ -n "$job" ]; then log "OFF: the Игнажден work is still ENQUEUED (no natural run after the clock jump) → forced run of job $job: $(w29_force $job)"; sleep 25
  else log "OFF: the Игнажден work is no longer ENQUEUED (ran on its own, or JobScheduler id unknown)"; fi
  s=$(w29_notif n-off-end); log "OFF RESULT: event-reminder notifications $s (before $k) — expected none new"
  a cmd statusbar expand-notifications; sleep 2.5; shot notif/off-shade >/dev/null; a cmd statusbar collapse; sleep 1
  w29_pull n-off-end
  log "OFF: WM lines since the jump: $(since offfire 'EventReminderWorker' | head -6 | cut -c1-200 | tr '\n' '|')"
  sec "5d. Switch on; bell on „Нова година“ (21–23 Dec → reminder 20 Dec 18:00); clock → 20 Dec 2026 18:00:20: the reminder ARRIVES"
  launch >/dev/null; sleep 4; dismiss; ready >/dev/null
  notif_toggle on
  log "SWITCH state: $(switch_state)"
  ev_open "$T_IGN" && { log "Игнажден bell after the silent reminder (informational): $(bell_state)"; cap n-ignazhden-after-off 0; }; leave
  bell_set "$T_NY" n-bell-novagodina; leave
  go_home 2
  w29_pull n-before-on-fire
  k=$(w29_notif n-before-on)
  mark onfire
  w29_at 122018002026.20 keep
  for n in 1 2 3 4 5 6; do sleep 10; s=$(w29_notif n-on-wait-$n); [ "${s:-0}" -gt "${k:-0}" ] && break; done
  log "ON: after up to 60 s at the reminder time: event-reminder notifications $s (before $k)"
  if [ "${s:-0}" -le "${k:-0}" ]; then
    w29_pull n-on-wait
    job=$(python3 $WX due $OUT/state/n-on-wait 'Нова година|нова-година' | head -1)
    if [ -n "$job" ]; then log "ON: the Нова година work is still ENQUEUED → forced run of job $job: $(w29_force $job)"; sleep 25
    else log "ON: the Нова година work is not ENQUEUED / no JobScheduler id"; fi
    s=$(w29_notif n-on-end)
  fi
  log "ON RESULT: event-reminder notifications $s (before $k) — expected one new for „Нова година“"
  a cmd statusbar expand-notifications; sleep 3; dims; dump; shot notif/on-shade >/dev/null; cp $OUT/ui.xml $OUT/shade-on.xml 2>/dev/null
  log "ON shade: $(texts 16 | cut -c1-400)"
  a cmd statusbar collapse; sleep 1
  w29_pull n-on-end
  log "ON: WM lines since the jump: $(since onfire 'EventReminderWorker' | head -6 | cut -c1-200 | tr '\n' '|')"
  ft_date_restore; ft_app_restart
  a svc power stayon false
  w29_end
}

part_w29c() {
  case "$W29C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  case $PART in
    w29u*) part_w29u;;
    w29n*) part_w29n;;
  esac
  return 0
}
