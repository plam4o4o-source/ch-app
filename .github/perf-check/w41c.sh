# TEMPORARY (debug/w30-check; results in emulator-results/v161check): 1.2.61 (wave41/integ 2d576661) — new-article
# notifications about every 2 h by day inside MessagePollWorker, quiet 21:00–8:00. devDebug only; /data/news.json and
# /data/app-messages.json are answered INSIDE the app by w41-devstamp.py (TestSiteFake, ETag + 304), a network guard blocks
# and counts any request to them that would leave the phone. The clock is moved as root; WorkManager's one-time job is
# run at once with `cmd jobscheduler run -f` (its delay is elapsed time, a clock change does not trigger it).
W41C_PARTS=" w41n_36x "
W20_PARTS="$W20_PARTS $W41C_PARTS"
W41=$H_/w41c.py

fput() {  # $1 — file name in the app's files/, $2 — local file: written with run-as (the app's own uid and label)
  timeout 20 adb exec-in "run-as $PKG sh -c 'cat > files/$1'" < "$2"
  log "FAKE $1: $(a "run-as $PKG sh -c 'wc -c < files/$1'" 2>/dev/null | tr -d '\r') bytes on the device ($(stat -c %s "$2") local)"
}
fnews() { python3 $W41 news $OUT/fake-news.json $1; fput fake-news.json $OUT/fake-news.json; }
fmsgs() { python3 $W41 msgs $OUT/fake-messages.json $1; fput fake-messages.json $OUT/fake-messages.json; }
flog() { a "run-as $PKG cat files/fake-site-log" 2>/dev/null | tr -d '\r' | cut -d' ' -f2-4 | tail -${1:-4} | tr '\n' ';'; }
fleak() { a "run-as $PKG cat files/fake-site-leak" 2>/dev/null | grep -c BLOCKED | tr -d '\r'; }
nposts() { a logcat -b events -d 2>/dev/null | tr -d '\r' | grep notification_enqueue | grep -cE "$PKG,$1,"; }
newsposts() { nposts 500; }
msgposts() { a logcat -b events -d 2>/dev/null | tr -d '\r' | grep notification_enqueue | grep -cE "$PKG,4[0-9]{4},"; }
wmdiag() {  # $1 — label: WorkManager's own list of works (class, job id, state) into the log
  local n0; n0=$(a logcat -d -s WM-DiagnosticsWrkr 2>/dev/null | wc -l)
  a am broadcast -a androidx.work.diagnostics.REQUEST_DIAGNOSTICS -p $PKG >/dev/null 2>&1; sleep 4
  a logcat -d -s WM-DiagnosticsWrkr 2>/dev/null | tr -d '\r' | tail -n +$((n0 + 1)) > $OUT/wmdiag-$1.txt
  log "WM $1: $(grep -E 'MessagePollWorker|PeriodicSyncWorker' $OUT/wmdiag-$1.txt | grep -E 'ENQUEUED|RUNNING' | sed -E 's/^.*WM-DiagnosticsWrkr: *//; s/org\.chyavorec\.app\.[a-z.]*\.//' | tr -s ' \t' ' ' | cut -c1-160 | tr '\n' ';')"
}
mpjob() { python3 $W41 wmjob $OUT/wmdiag-$1.txt MessagePollWorker; }
jobline() {  # $1 — job id: its delay as JobScheduler holds it
  [ -n "${1:-}" ] || { echo "-"; return 0; }
  a dumpsys jobscheduler 2>/dev/null | tr -d '\r' > $OUT/js-now.txt
  awk -v id="/$1:" 'index($0, "JOB #") && index($0, id) && index($0, "'$PKG'") {f=1; print; next} f && /JOB #/ {f=0} f' $OUT/js-now.txt | grep -E 'JOB #|Earliest run|Latest run|Required constraints|Ready:|enqueue|delay|Minimum latency' | head -8 | tr -s ' ' | tr '\n' ';' | cut -c1-500
}
runmp() {  # $1 — label: MessagePollWorker's job run now; then what it fetched, posted and planned next
  local j n0 m0
  wmdiag $1-before; j=$(mpjob $1-before); n0=$(newsposts); m0=$(msgposts)
  if [ -n "$j" ]; then log "RUN $1: job $j [$(jobline $j)] → $(a cmd jobscheduler run -f $PKG $j 2>&1 | tr -d '\r' | head -1) at device $(a date +%H:%M:%S | tr -d '\r')"
  else
    # no diagnostics: the app's one-time jobs (not the periodic PeriodicSyncWorker)
    a dumpsys jobscheduler 2>/dev/null | tr -d '\r' > $OUT/js-now.txt
    j=$(awk -v p="$PKG/" 'index($0,"JOB #") {if (id!="" && !per) print id; id=""; per=0; if (index($0,p)) {sub(/^.*JOB #[^\/]*\//,""); sub(/:.*/,""); id=$0}; next} /[Pp]eriodic/ {per=1} END {if (id!="" && !per) print id}' $OUT/js-now.txt | sort -u | tr '\n' ' ')
    log "RUN $1: no MessagePollWorker in the WorkManager diagnostics — one-time jobs of the app run instead: [$j]"
    for p in $j; do a cmd jobscheduler run -f $PKG $p >/dev/null 2>&1; done
  fi
  sleep 15
  wmdiag $1-after; j=$(mpjob $1-after)
  log "AFTER $1: fake-site [$(flog 3)]; news posts $n0 → $(newsposts); message posts $m0 → $(msgposts); leak $(fleak); next job $j [$(jobline $j)]"
}
nnews() { ndump $1; log "NEWS NOTICE $1: $(python3 $W40 nrec $OUT/notif-$1.txt $PKG 500 detail)"; }

part_w41n() {
  local o=owner/news p
  helper_install; mark w30c; ime_init
  CFG41=n36
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  grep -q 'fake site' apk-devstamp-ref.txt 2>/dev/null || { log "SAFETY: the devDebug build is not the fake-site build — part stopped"; w30_end; return; }
  use_pkg $DEVSTAMP_PKG; a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r app-devstamp.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  # the fake files BEFORE the first start: the app never asks the site for the two files
  a "run-as $PKG mkdir -p files"; echo 1 > $OUT/fake-flag; fput fake-site $OUT/fake-flag; fnews 0; fmsgs 0
  sec "S1. 28.12.2026 ~10:00: first start, „Новини“ on; the first check only remembers the articles"
  nset 122809582026.00; ft_app_restart; warmup
  leave; open_settings && settings_item '=Избери известията' >/dev/null; sleep 2.5; settings_find '=Новини' >/dev/null; dump
  log "SWITCH Новини: $(python3 $H_/find.py $OUT/ui.xml --state text '=Новини' 2>/dev/null | head -1); Съобщения $(python3 $H_/find.py $OUT/ui.xml --state text '=Съобщения' 2>/dev/null | head -1)"
  shot $o/s1-settings-news >/dev/null; leave; ehome; sleep 5
  runmp s1-first
  log "FIRST CHECK: news posts $(newsposts) (must be 0 — only remembered); fake-site log [$(flog 6)]"
  sec "S2. A new article; the clock +2 h 05 min → one „Нова публикация“, the tap opens the article"
  fnews 1; nset 122812052026.00; runmp s2-new
  nnews s2; a cmd statusbar expand-notifications; sleep 2.5; dump; shot $o/s2-shade >/dev/null
  log "SHADE s2: [$(grep -oE 'text="(Нова публикация|Нова тестова публикация[^"]*)"' $OUT/ui.xml | tr '\n' ' ')]"
  p=$(xy text 'Нова тестова публикация 1'); [ -n "$p" ] || p=$(xy text '=Нова публикация')
  if [ -n "$p" ]; then a input tap $p; sleep 4; dump; log "TAP s2: front $(fg); article title on the screen $(has 'Нова тестова публикация 1' && echo YES || echo NO); [$(texts 6 | cut -c1-240)]"; shot $o/s2-article >/dev/null; back 1.5; ehome
  else log "TAP s2: the notice not found in the shade"; a cmd statusbar collapse; fi
  sec "S3. Another article at 22:30 (quiet hours): nothing at night; at 08:05 next morning it comes once"
  fnews 2; nset 122822302026.00; runmp s3-night
  nset 122908052026.00; runmp s3-morning; nnews s3
  a cmd statusbar expand-notifications; sleep 2.5; dump; shot $o/s3-morning-shade >/dev/null; log "SHADE s3: [$(grep -oE 'text="(Нова публикация|Нова тестова публикация[^"]*)"' $OUT/ui.xml | tr '\n' ' ')]"; a cmd statusbar collapse; sleep 1
  runmp s3-again
  sec "S4. Site messages: a new message in app-messages.json still notifies"
  fmsgs 1; nset 122915002026.00; runmp s4-message  # the message interval may have grown to 6 h (unchanged file)
  ndump s4; log "MESSAGE NOTICE: $(python3 $FT notif $OUT/notif-s4.txt $PKG 2>/dev/null | grep -E 'Тестово съобщение|NOTIF total' | cut -c1-300 | tr '\n' ' ')"
  a cmd statusbar expand-notifications; sleep 2.5; shot $o/s4-message-shade >/dev/null; a cmd statusbar collapse
  log "SAFETY: requests to news.json / app-messages.json that reached the network: $(fleak) (must be 0); answered inside the app: $(a "run-as $PKG cat files/fake-site-log" 2>/dev/null | grep -c GET)"
  a "run-as $PKG cat files/fake-site-log" 2>/dev/null | tr -d '\r' > $OUT/fake-site-log.txt
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^CLOCK|^FAKE|^SWITCH|^WM |^RUN|^AFTER|^FIRST|^NEWS|^SHADE|^TAP|^MESSAGE|^SAFETY' $SUM | cut -c1-700 > $OUT/w41-summary.txt
  w30_end
}

part_w41c_all() {
  case "$W41C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  part_w41n
  return 0
}
