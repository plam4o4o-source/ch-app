# TEMPORARY (debug/w30-check; results in emulator-results/v159check): emulator check of ЯВОРА (wave39/integ a5e22732,
# the assistant with BgGPT) — not a release candidate; against release 1.2.58 (v1.2.58 = 7cad1cecf) for start-up / size.
# SAFETY: ЯВОРА is used ONLY in the devDebug build with w39-devstamp.py: TestYavoraDemo answers /api/javora and
# /api/javora/report inside the app (never proceed), TestYavoraGuard blocks any /api/javora… request that reaches the
# network on any client (files/yavora-leak-log — asserted empty at the end of every part). The release build is only
# installed and cold-started (no ЯВОРА screen, no consent). Other site data (index, quick answers, news, events,
# catalogue) comes from the real public site as usual.
W39C_PARTS=" w39l_36x w39d_36x w39a_36x w39m_36x w39o_36x w39o_26 w39t_36x w39c_36x w39n_36x w39k_36x w39y_36x w39z_36x w39w_36x w39y_26 "
W20_PARTS="$W20_PARTS $W39C_PARTS"
W39=$H_/w39c.py
OWNY="y01-home-entry y02-search-entry y03-more-entry y04-greeting y05-quick-answer y06-events y07-books y08-offer y09-consent y10-consent-error y11-ai-steps y12-ai-site y13-ai-wiki y14-not-found y15-report y16-personal y17-busy y18-near c01-offer c02-consent-top c03-consent-bottom c04-consent-error c05-only-bggpt-consent c06-long-answer c07-web-answer c08-reserve c09-settings c10-settings-bggpt"
YQS=("Кой е председател на читалището?" "Кой води танцовия клуб?" "какво има този уикенд" "какво предстои" "кога е Коледа" "детски книги" "а само наличните?" "Къде гостува фолклорната група през септември?" "работно време" "благодаря" "Кога е роден Васил Левски?")
RX_BUSY39='text="(Търся…|BgGPT чете сайта…|Claude чете сайта…|Обмислям по-задълбочено…|Търся в Уикипедия…|Търся в интернет…|Пиша отговора…)"'

yshot() {  # $1 — name: owner (OWN_DIR set, name in OWNY) or shots/y39/$CFG39/$1
  local d
  if [ -n "$OWN_DIR" ] && case " $OWNY " in *" $1 "*) true;; *) false;; esac; then d=owner/$OWN_DIR; else d=y39/$CFG39; fi
  shot $d/$1 >/dev/null; dump; log "SHOT $d/$1: $(texts 10 | cut -c1-300)"
}
ycount() { a "run-as $PKG cat files/yavora-demo-log" 2>/dev/null | grep -c "POST /api/javora " | tr -d '\r'; }
yreports() { a "run-as $PKG cat files/yavora-demo-log" 2>/dev/null | grep -c "POST /api/javora/report" | tr -d '\r'; }
yleak() { a "run-as $PKG cat files/yavora-leak-log" 2>/dev/null | grep -c BLOCKED | tr -d '\r'; }
yflags() {  # $@ — the flags to switch on (all others off)
  local f
  for f in y-notready y-wiki y-notfound y-article y-near y-429 y-cut y-terms y-report404 y-fast y-offline y-claude y-web y-reserve; do a "run-as $PKG rm -f files/$f" 2>/dev/null; done
  for f in "$@"; do a "run-as $PKG touch files/$f" 2>/dev/null; done
  log "YFLAGS [$*]: $(a "run-as $PKG ls files" 2>/dev/null | tr -d '\r' | grep -E '^y-' | tr '\n' ' ')"
}
yinst() {  # $1 — fresh | keep: the devDebug build with the ЯВОРА demo
  use_pkg $DEVSTAMP_PKG
  a am force-stop $PKG
  [ "$1" = fresh ] && timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r app-devstamp.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  grep -q 'yavora demo' apk-devstamp-ref.txt 2>/dev/null || { log "SAFETY: apk-devstamp-ref.txt does not say „yavora demo“ — ЯВОРА is NOT opened in this part"; YSAFE=0; return 1; }
  YSAFE=1; log "installed the ЯВОРА demo build: $(ver)"
}
yguard() {  # the safety precondition before ЯВОРА is opened
  [ "${YSAFE:-0}" = 1 ] && [ "$PKG" = "$DEVSTAMP_PKG" ] && return 0
  log "SAFETY: not the ЯВОРА demo build ($PKG) — ЯВОРА not opened"; return 1
}
yopen() {  # $1 — more | home | search [query]: open ЯВОРА → 0
  local p
  yguard || return 1
  leave
  case $1 in
    more) tab more >/dev/null; sleep 2.5; bring_up '=Попитай ЯВОРА' 8 || { log "ENTRY more: no „Попитай ЯВОРА“"; return 1; }; a input tap $P_FOUND;;
    home) tab home >/dev/null; sleep 2.5; dump; p=$(xy content-desc '=Попитай ЯВОРА'); [ -n "$p" ] || { log "ENTRY home: no leaf „Попитай ЯВОРА“: $(texts 8 | cut -c1-160)"; return 1; }; a input tap $p;;
    search)
      tab home >/dev/null; sleep 2.5; tap text 'Търси книга, новина' >/dev/null || tap class EditText >/dev/null; sleep 2; dump
      log "ENTRY search (empty): ЯВОРА row $(has 'Попитай ЯВОРА' && echo SHOWN || echo absent); $(texts 8 | cut -c1-200)"
      [ -n "${2:-}" ] && { ime_use pc; ime_type "$2" 60; sleep 3; dump; log "ENTRY search („$2“): ЯВОРА row [$(grep -oE 'text="Попитай ЯВОРА[^"]*"' $OUT/ui.xml | head -1)]"; }
      p=$(xy text 'Попитай ЯВОРА'); [ -n "$p" ] || { log "ENTRY search: no ЯВОРА row"; return 1; }
      a input tap $p;;
  esac
  sleep 3; dump
  log "OPENED via $1: title $(has 'text="ЯВОРА"' && echo yes || echo NO); $(texts 6 | cut -c1-200)"
  has 'text="ЯВОРА"'
}
ywait() {  # until nothing is being searched / written (max $1 s, default 30)
  local i
  for i in $(seq 1 ${1:-30}); do dump; has "$RX_BUSY39" || return 0; sleep 1; done
  log "(ywait: still busy after ${1:-30} s)"
}
yask() {  # $1 — question, [$2 — label]: type it (test IME), send, wait, log the answer
  local f
  ime_use pc >/dev/null
  dump; f=$(python3 $W39 field $OUT/ui.xml); [ -n "$f" ] || { log "ASK: no input field"; return 1; }
  a input tap $(( ($(echo $f | cut -d' ' -f1) + $(echo $f | cut -d' ' -f3)) / 2 )) $(( ($(echo $f | cut -d' ' -f2) + $(echo $f | cut -d' ' -f4)) / 2 )); sleep 1
  ime_del 80 5; sleep 1; ime_type "$1" 40; sleep $(( ${#1} / 20 + 2 ))
  dump; tap content-desc '=Изпрати' >/dev/null || ime_action; sleep 1.5
  [ "${YNOWAIT:-}" = 1 ] && return 0
  ywait ${YWAIT:-30}; sleep 1.5; dump
  log "ANSWER ${2:-} [$1]: $(python3 $W39 answer $OUT/ui.xml | cut -c1-700)"
}
yoffer() {  # „Попитай BgGPT“ anywhere on the page (run 1: below the fold, a plain tap missed it) → tapped → 0
  bring_any '=Попитай BgGPT' 8 || { log "(yoffer: no „Попитай BgGPT“)"; return 1; }
  a input tap $P_FOUND; sleep 2
}
yaccept() {  # the offer → the box → „Приемам и питам“ → the answer
  yoffer || return 1
  bring_any 'На поне 14 години' 6 && { a input tap $P_FOUND; sleep 1; }
  bring_any '=Приемам и питам' 6 || { log "(yaccept: no „Приемам и питам“)"; return 1; }
  a input tap $P_FOUND; sleep 2.2; [ -n "${1:-}" ] && yshot $1; ywait 30; sleep 1.5
}
yconsent_state() { dump; echo "consent $(has 'Преди първия въпрос' && echo SHOWN || echo no); error $(has 'Отбележете, че приемате условията' && echo SHOWN || echo no); offer $(has 'text="Попитай BgGPT"' && echo SHOWN || echo no); POSTs $(ycount)"; }
ynew() {  # „Нов разговор“: a TextButton with a text label at normal font (no content-desc; run 2 missed it), an icon with content-desc at a big font
  tap text '=Нов разговор' >/dev/null 2>&1 || tap content-desc '=Нов разговор' >/dev/null 2>&1
}
yend() {  # the safety assertion of a part
  local l; l=$(yleak)
  log "YAVORA SAFETY $CFG39: requests answered inside the app: $(a "run-as $PKG cat files/yavora-demo-log" 2>/dev/null | grep -c . | tr -d '\r') (POST ask $(ycount), reports $(yreports)); BLOCKED at the network guard: ${l:-?} (must be 0); YAVORA-LEAK lines in logcat: $(grep -c 'YAVORA-LEAK' $OUT/logcat-live.txt 2>/dev/null)"
  a "run-as $PKG cat files/yavora-demo-log" 2>/dev/null | tr -d '\r' > $OUT/yavora-demo-log.txt
}
yfresh() {  # a fresh install, no warm-up: ЯВОРА at once (must wait for the data, not say „nothing found“)
  sec "F-$CFG39. Fresh install, empty cache: ЯВОРА at once, „работно време“"
  yinst fresh || return 1
  launch >/dev/null; sleep 4; dismiss; ready >/dev/null
  yopen more || return 1
  YNOWAIT=1 yask "работно време" fresh; local i t0=$SECONDS
  for i in $(seq 1 40); do dump; has "$RX_BUSY39" || break; sleep 1; done
  sleep 1; dump
  log "FRESH: busy for $((SECONDS - t0)) s; answer: $(python3 $W39 answer $OUT/ui.xml | cut -c1-500); „не открих нищо“ $(has 'Не открих нищо' && echo 'SHOWN (should have waited for the data)' || echo no)"
  yshot fresh-answer
}
yentries() {  # the three entries + the greeting
  sec "E-$CFG39. Entries: Начало (leaf), search (empty and with a query), Още"
  leave; tab home >/dev/null; sleep 3; yshot y01-home-entry
  yopen home && { yshot y04-greeting; back 2; }
  yopen search "кога е Коледа" && { yshot y02-search-entry-opened; ywait 20; log "SEARCH → ЯВОРА asked: $(python3 $W39 answer $OUT/ui.xml | cut -c1-300)"; back 2; }
  leave; tab home >/dev/null; sleep 2; tap text 'Търси книга, новина' >/dev/null; sleep 1.5; ime_use pc; ime_type "читалище" 60; sleep 3; yshot y02-search-entry; hide_ime; leave
  yopen more && { leave; tab more >/dev/null; sleep 2; bring_up '=Попитай ЯВОРА' 8; yshot y03-more-entry; }
}
yquestions() {  # the 11 questions, answered locally (no consent → nothing goes to BgGPT)
  local q i=0 n0
  sec "Q-$CFG39. The questions, answered locally (no consent)"
  yopen more || return 1
  n0=$(ycount)
  for q in "${YQS[@]}"; do
    i=$((i + 1)); yask "$q" q$i
    case $i in 1) yshot y05-quick-answer;; 3) yshot y06-events;; 6) yshot y07-books;; 11) yshot y08-offer;; *) shot y39/$CFG39/q$i >/dev/null;; esac
  done
  log "Q-$CFG39: POST to BgGPT during the local questions: $(( $(ycount) - n0 )) (expected 0 — no consent)"
}

# ---------------------------------------------------------------- parts
part_w39f() {  # w39l / w39d: light / dark — fresh install, entries, the questions
  helper_install
  anims 1; mark w30c; ime_init
  case $PART in w39d*) CFG39=dark; OWN_DIR=yavora-dark;; *) CFG39=light; OWN_DIR=yavora-light;; esac
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  t_ok fresh && yfresh
  [ $CFG39 = dark ] && { dark yes; sleep 3; }
  t_ok entries && yentries
  t_ok questions && yquestions
  yend; [ $CFG39 = dark ] && dark no
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^ENTRY|^OPENED|^FRESH|^SEARCH|^Q-|^YAVORA SAFETY|^SAFETY|^SHOT owner' $SUM | cut -c1-800 > $OUT/y-summary.txt
  w30_end
}
yai_round() {  # $1 — label, $2… flags: ask „Кога е роден Васил Левски?“ (auto — consent given), log the reply
  local L=$1; shift; yflags "$@"
  yopen more >/dev/null; ynew; sleep 1.5
  YWAIT=40 yask "Кога е роден Васил Левски?" ai-$L
  dump; log "AI $L: offer $(has 'text="Попитай BgGPT"' && echo shown || echo no); note [$(grep -oE 'text="(Създадено от BgGPT[^"]*|На нашия сайт няма отговор[^"]*|Не открих сигурен отговор[^"]*|BgGPT е зает[^"]*|Няма връзка с BgGPT[^"]*|BgGPT не отговаря[^"]*|BgGPT вече е с нови условия[^"]*|Твърде много[^"]*)"' $OUT/ui.xml | head -2 | tr '\n' ' ')]; POSTs $(ycount)"
}
part_w39a() {  # consent, auto, switch, withdrawal, terms, phone number, the reply kinds, the report
  local n
  helper_install
  anims 1; mark w30c; ime_init
  CFG39=ai; OWN_DIR=yavora-light
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  yinst fresh || { w30_end; return; }; ft_app_restart; warmup
  sec "A1. Consent: the box empty → the error; decline; accept"
  yflags
  yopen more || { w30_end; return; }
  yask "Кога е роден Васил Левски?" offer; yshot y08-offer
  yoffer; log "CONSENT shown: $(yconsent_state)"; yshot y09-consent
  bring_any '=Приемам и питам' 6 && { a input tap $P_FOUND; sleep 1.5; log "CONSENT accept with the box empty: $(yconsent_state)"; yshot y10-consent-error; }
  bring_any '=Не, благодаря' 6 && { a input tap $P_FOUND; sleep 1.5; log "CONSENT declined: $(yconsent_state)"; shot y39/ai/declined >/dev/null; }
  ynew; sleep 1; yask "Кога е роден Васил Левски?" offer-again
  n=$(ycount)
  yaccept y11-ai-steps
  log "CONSENT accepted → asked: POSTs $n → $(ycount); $(python3 $W39 answer $OUT/ui.xml | cut -c1-500)"
  yshot y12-ai-site
  sec "A2. Auto-ask afterwards; the switch „BgGPT се включва сам“"
  n=$(ycount); yask "Кой е първият учител в Яворец?" auto-on; log "AUTO on: POSTs $n → $(ycount) (expected +1 without the button)"
  bring_any 'BgGPT се включва сам' 6 && { a input tap $P_FOUND; sleep 1.5; dump; log "AUTO switch tapped: $(python3 $H_/find.py $OUT/ui.xml --state text 'BgGPT се включва сам')"; }
  n=$(ycount); yask "Какво е хоро?" auto-off; log "AUTO off: POSTs $n → $(ycount) (expected +0, the offer instead); offer $(has 'text="Попитай BgGPT"' && echo shown || echo no)"
  bring_any 'BgGPT се включва сам' 6 && { a input tap $P_FOUND; sleep 1; }
  sec "A2b. Withdrawal in Settings (consent valid now) → the next BgGPT question asks for consent again"
  leave; if open_settings && settings_find 'Оттегли съгласието за BgGPT'; then shot y39/ai/settings-yavora >/dev/null
    log "SETTINGS rows: [$(grep -oE 'text="(BgGPT се включва сам|Оттегли съгласието за BgGPT)"' $OUT/ui.xml | tr '\n' ' ')]"
    tap text 'Оттегли съгласието за BgGPT' >/dev/null; sleep 1.2; dump; log "WITHDRAW: snackbar $(has 'Съгласието за BgGPT е оттеглено' && echo SHOWN || echo no)"; shot y39/ai/withdrawn >/dev/null
    dump; log "WITHDRAW: the rows after it [$(grep -oE 'text="(BgGPT се включва сам|Оттегли съгласието за BgGPT)"' $OUT/ui.xml | tr '\n' ' ')] (expected gone)"
  else log "WITHDRAW: the Settings row was not found"; fi
  leave; yopen more >/dev/null; ynew; sleep 1; n=$(ycount)
  yask "Кога е роден Васил Левски?" after-withdraw; yoffer
  log "AFTER WITHDRAW: $(yconsent_state) (POSTs $n → $(ycount), expected +0)"
  bring_any 'На поне 14 години' 6 && { a input tap $P_FOUND; sleep 1; }; bring_any '=Приемам и питам' 6 && { a input tap $P_FOUND; ywait 30; }
  log "RE-ACCEPTED: POSTs $(ycount)"
  sec "A3. A phone number in the question — nothing may be sent"
  n=$(ycount); yask "Кой е на телефон 0888 000 000?" personal
  log "PERSONAL local: POSTs $n → $(ycount) (must stay)"
  yoffer && { sleep 2; dump; }
  log "PERSONAL via „Попитай BgGPT“: POSTs $n → $(ycount) (must stay); notice „Във въпроса има лични данни“ $(has 'Във въпроса има лични данни' && echo SHOWN || echo absent)"; yshot y16-personal
  sec "A4. The reply kinds (flag files): wiki, not found, not found + article, 429, cut stream, ready=false"
  yai_round wiki y-wiki; yshot y13-ai-wiki
  yai_round notfound y-notfound; yshot y14-not-found
  yai_round article y-article; shot y39/ai/not-found-article >/dev/null
  yai_round busy y-429; yshot y17-busy
  yai_round cut y-cut; shot y39/ai/cut >/dev/null
  yflags y-notready; leave; yopen more >/dev/null; ynew; sleep 1.5; dump
  log "READY=false: subtitle [$(grep -oE 'text="отговаря от данните на сайта[^"]*"' $OUT/ui.xml | head -1)]; BgGPT on the screen: [$(grep -oE '(text|content-desc)="[^"]*BgGPT[^"]*"' $OUT/ui.xml | head -3 | cut -c1-120 | tr '\n' ' ')]"
  n=$(ycount); yask "Кога е роден Васил Левски?" notready; log "READY=false ask: POSTs $n → $(ycount) (expected +0); offer $(has 'text="Попитай BgGPT"' && echo shown || echo no)"
  shot y39/ai/ready-false >/dev/null
  sec "A5. The report: sent; 404 → the e-mail offer; offline"
  for k in ok:"" 404:y-report404 offline:y-offline; do
    yflags; yopen more >/dev/null; ynew; sleep 1; YWAIT=40 yask "Кога е роден Васил Левски?" report-${k%%:*}
    [ -n "${k#*:}" ] && yflags ${k#*:}
    if bring_any '=Докладвай отговора' 6; then a input tap $P_FOUND; sleep 2; [ ${k%%:*} = ok ] && yshot y15-report
      tap text '=Грешен е' >/dev/null; sleep 0.8; tap text '=Изпрати' --last >/dev/null; sleep 4; dump
      log "REPORT ${k%%:*}: thanks $(has 'Благодарим! Докладът е изпратен' && echo SHOWN || echo no); unavailable+e-mail $(has 'Докладът не можа да се изпрати' && echo SHOWN || echo no)/$(has 'Изпрати с имейл' && echo button || echo no); offline $(has 'Няма връзка. Докладът не е изпратен' && echo SHOWN || echo no); reports $(yreports)"
      shot y39/ai/report-${k%%:*} >/dev/null; back 1.5
    else log "REPORT ${k%%:*}: no „Докладвай отговора“"; fi
  done
  yflags
  sec "A6. terms:true → consent again → no loop"
  yflags y-terms; n=$(ycount); yopen more >/dev/null; ynew; sleep 1
  YWAIT=40 yask "Кога е роден Васил Левски?" terms; log "TERMS 1: $(yconsent_state); outdated $(has 'BgGPT вече е с нови условия' && echo SHOWN || echo no)"
  shot y39/ai/terms-1 >/dev/null
  dump; has 'Преди първия въпрос' || yoffer
  bring_any 'На поне 14 години' 4 && { a input tap $P_FOUND; sleep 1; }
  bring_any '=Приемам и питам' 4 && { a input tap $P_FOUND; sleep 2; ywait 30; }
  sleep 8; log "TERMS 2 (accepted again, the server still says terms): $(yconsent_state); outdated $(has 'BgGPT вече е с нови условия' && echo SHOWN || echo no); POSTs $n → $(ycount) (a loop would keep growing)"
  sleep 15; log "TERMS after 15 s more: POSTs $(ycount)"; shot y39/ai/terms-2 >/dev/null
  yflags
  sec "A8. Dark: the AI shots"
  OWN_DIR=yavora-dark; dark yes; sleep 3
  yflags; yopen more >/dev/null; ynew; sleep 1
  bring_any 'На поне 14 години' 2 >/dev/null
  yask "Кога е роден Васил Левски?" dark-offer; yshot y08-offer
  yoffer; yshot y09-consent
  bring_any 'На поне 14 години' 6 && { a input tap $P_FOUND; sleep 1; }
  bring_any '=Приемам и питам' 6 && { a input tap $P_FOUND; sleep 2.2; yshot y11-ai-steps; ywait 30; sleep 2; yshot y12-ai-site; }
  yai_round wiki y-wiki; yshot y13-ai-wiki
  yflags; yopen more >/dev/null; ynew; sleep 1; yask "Кой е на телефон 0888 000 000?" dark-personal; yoffer; yshot y16-personal
  dark no; yflags
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^CONSENT|^AUTO|^PERSONAL|^AI |^READY|^REPORT|^TERMS|^WITHDRAW|^AFTER|^YAVORA SAFETY|^SAFETY|^SHOT owner' $SUM | cut -c1-800 > $OUT/y-summary.txt
  w30_end
}
ypost_after() { sleep ${1:-8}; echo "POSTs $(ycount)"; }
part_w39m() {  # the motion; rotation / leaving / „Нов разговор“ / Home during a request; the keyboard
  local n f
  helper_install
  anims 1; mark w30c; ime_init
  CFG39=motion; OWN_DIR=""; REC_HOW=emu
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  yinst fresh || { w30_end; return; }; ft_app_restart; warmup
  yflags; yopen more || { w30_end; return; }
  yask "Кога е роден Васил Левски?" m-offer
  yaccept; log "M0 consent accepted: POSTs $(ycount)"
  sec "M1. Steps, diamonds, words: a recording (animations on) and the same with animator scale 0"
  ynew; sleep 1
  ime_use pc; dump; f=$(python3 $W39 field $OUT/ui.xml); a input tap $(echo $f | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'); ime_type "Кога е роден Васил Левски?" 30; sleep 3; dump
  p=$(xy content-desc '=Изпрати'); [ -n "$p" ] && an_rec ai-steps 7 "a input tap $p" ""
  ywait 20; log "MOTION on: $(python3 $W39 answer $OUT/ui.xml | cut -c1-200)"
  anims 0; sleep 1
  # the app reads „remove animations“ on resume (ChitalishteRoot observeReducedMotion → ON_RESUME); run 3 changed it with
  # ЯВОРА in front, so the app still animated: Home → back makes the app resume with the new setting
  a input keyevent KEYCODE_HOME; sleep 2; launch >/dev/null; sleep 3; dump; has 'text="ЯВОРА"' || yopen more >/dev/null
  ynew; sleep 1
  dump; f=$(python3 $W39 field $OUT/ui.xml); a input tap $(echo $f | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'); ime_type "Кога е роден Васил Левски?" 30; sleep 3; dump
  p=$(xy content-desc '=Изпрати'); [ -n "$p" ] && an_rec ai-steps-anim0 7 "a input tap $p" ""
  ywait 20; log "MOTION off (animator 0): $(python3 $W39 answer $OUT/ui.xml | cut -c1-200)"
  anims 1
  sec "M2. Rotation during a request (asked once?)"
  ynew; sleep 1; n=$(ycount)
  # run 3: rot() waits 3 s + more, the answer (~6 s) was already there; turn at once and look within ~1.5 s
  YNOWAIT=1 yask "Кога е роден Васил Левски?" rot; a settings put system user_rotation 1; a wm user-rotation lock 1 >/dev/null 2>&1; sleep 1.2; dump
  log "ROT during: step [$(grep -oE "$RX_BUSY39" $OUT/ui.xml | head -1)] ($(grep -o 'BgGPT 4' $OUT/ui.xml | wc -l) BgGPT answer cards on the screen)"; shot y39/motion/rot-during >/dev/null
  sleep 6; dump; shot y39/motion/rot-landscape >/dev/null
  rot 0; ywait 20; sleep 1; dump; log "ROT after: POSTs $n → $(ycount) (expected +1); answer $(python3 $W39 answer $OUT/ui.xml | cut -c1-200)"
  sec "M3. Leaving ЯВОРА and coming back during a request"
  ynew; sleep 1; n=$(ycount)
  YNOWAIT=1 yask "Кога е роден Васил Левски?" leave; sleep 0.8; back 1.5; sleep 3; yopen more >/dev/null; ywait 20; sleep 1; dump
  log "LEAVE+RETURN: POSTs $n → $(ycount); answer $(python3 $W39 answer $OUT/ui.xml | cut -c1-200)"
  sec "M4. An unfinished question: rotation, leaving and coming back"
  ynew; sleep 1
  dump; f=$(python3 $W39 field $OUT/ui.xml); a input tap $(echo $f | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'); ime_type "Недовършен въпрос за" 30; sleep 2
  rot 1; sleep 2; dump; log "DRAFT after rotation: $(grep -oE 'text="Недовършен[^"]*"' $OUT/ui.xml | head -1)"; rot 0; sleep 2
  back 1.5; sleep 2; yopen more >/dev/null; dump; log "DRAFT after leaving and coming back: $(grep -oE 'text="Недовършен[^"]*"' $OUT/ui.xml | head -1)"
  ime_del 40 5
  sec "M5. „Нов разговор“ during a request: no late answer"
  n=$(ycount); YNOWAIT=1 yask "Кога е роден Васил Левски?" newconv; sleep 1.5; ynew; sleep 8; dump
  log "NEW CONVERSATION during a request: question bubble $(grep -c 'Вие: ' $OUT/ui.xml); late answer $(has 'тестов отговор' && echo 'SHOWN (should not)' || echo no); greeting $(has 'Здравейте! Аз съм ЯВОРА' && echo shown || echo no); POSTs $n → $(ycount)"
  shot y39/motion/new-during-request >/dev/null
  sec "M6. Home during a request, then back"
  n=$(ycount); YNOWAIT=1 yask "Кога е роден Васил Левски?" home; sleep 1; a input keyevent KEYCODE_HOME; sleep 6; launch >/dev/null; sleep 3; ywait 20; dump
  log "HOME+RETURN: on ЯВОРА $(has 'text="ЯВОРА"' && echo yes || echo NO); answer $(python3 $W39 answer $OUT/ui.xml | cut -c1-200); POSTs $n → $(ycount)"
  sec "M7. The keyboard open: the field and the last answer visible"
  ime_use default; sleep 1; dump; shot y39/motion/keyboard-before >/dev/null; f=$(python3 $W39 field $OUT/ui.xml); a input tap $(echo $f | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'); sleep 2.5; dump
  log "KEYBOARD: shown $(ime_shown); field [$(python3 $W39 field $OUT/ui.xml)]; IME window [$(a dumpsys window InputMethod 2>/dev/null | tr -d '\r' | grep -m2 -oE '(mFrame|frame)=\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]' | tr '\n' ' ')]; last answer on screen $(has 'тестов отговор' && echo yes || echo no)"
  shot y39/motion/keyboard-open >/dev/null; hide_ime; ime_use pc
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^MOTION|^ROT|^LEAVE|^DRAFT|^NEW|^HOME|^KEYBOARD|^REC|^an-|^YAVORA SAFETY|^SAFETY' $SUM | cut -c1-600 > $OUT/y-summary.txt
  w30_end
}
part_w39o() {  # offline (airplane): local answers, no BgGPT offer; API 26 / font 2.0 short pass
  local q
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  CFG39=offline-$SDK; OWN_DIR=""
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  yinst fresh || { w30_end; return; }; ft_app_restart; warmup
  sec "O1. Short pass online: entries, two questions, BgGPT once"
  yentries; yopen more >/dev/null; yask "работно време" o1; yask "Кога е роден Васил Левски?" o2
  yaccept && { log "ONLINE AI: $(python3 $W39 answer $OUT/ui.xml | cut -c1-300)"; }
  sec "O2. Airplane mode: local answers work, BgGPT is not offered"
  offline; sleep 3; yopen more >/dev/null; ynew; sleep 1.5; dump
  log "OFFLINE screen: subtitle [$(grep -oE 'text="отговаря от данните на сайта[^"]*"' $OUT/ui.xml | head -1)]; BgGPT mentioned $(grep -c 'BgGPT' $OUT/ui.xml)"
  for q in "работно време" "кога е Коледа" "детски книги" "Кога е роден Васил Левски?"; do yask "$q" offline; log "OFFLINE [$q]: offer $(has 'text="Попитай BgGPT"' && echo 'SHOWN (should not)' || echo no)"; done
  shot y39/$CFG39/offline >/dev/null
  online; sleep 4
  if [ "$SDK" -ge 33 ]; then
    sec "O3. Font 2.0"
    a settings put system font_scale 2.0; sleep 2; ft_app_restart; yopen more >/dev/null; yask "работно време" font2; shot y39/$CFG39/font2 >/dev/null
    a settings put system font_scale 1.0; sleep 2
  fi
  ROTCHK=1; yopen more >/dev/null && rchk yavora-$SDK; ROTCHK=0
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^ENTRY|^OPENED|^ONLINE|^OFFLINE|^ROT|^YAVORA SAFETY|^SAFETY' $SUM | cut -c1-600 > $OUT/y-summary.txt
  w30_end
}
part_w39t() {  # tablet, both orientations: short pass
  helper_install
  anims 1; mark w30c; ime_init
  CFG39=tablet; OWN_DIR=""
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  a wm size 1600x2560; a wm density 320; sleep 4; dims
  yinst fresh || { w30_end; return; }; ft_app_restart; warmup
  for o in 0 1; do
    rot $o; sleep 3; dims; CFG39=tablet-$o
    sec "T$o. Tablet, rotation $o: entries, two questions, BgGPT once"
    yopen more >/dev/null && { shot y39/$CFG39/greeting >/dev/null; yask "работно време" t$o-a; shot y39/$CFG39/answer >/dev/null; yask "детски книги" t$o-b; }
    if [ $o = 0 ]; then tap text '=Попитай BgGPT' >/dev/null || { yask "Кога е роден Васил Левски?" t-ai; tap text '=Попитай BgGPT' >/dev/null; }; sleep 2
      bring_any 'На поне 14 години' 6 && a input tap $P_FOUND; sleep 1; bring_any '=Приемам и питам' 6 && { a input tap $P_FOUND; ywait 30; }; fi
    yask "Кога е роден Васил Левски?" t$o-ai; shot y39/$CFG39/ai >/dev/null
  done
  rot 0; a wm size reset; a wm density reset; sleep 3
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^OPENED|^YAVORA SAFETY|^SAFETY' $SUM | cut -c1-600 > $OUT/y-summary.txt
  w30_end
}
part_w39c() {  # cold start, release ЯВОРА build against release 1.2.58 (no ЯВОРА screen is opened)
  local L
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c
  w30_cfg cs; CAND_SAVE=$CAND
  for L in base-1 new-1 new-2 base-2; do t_ok "cs $L" && { cs_round $L; CAND=$CAND_SAVE; }; done
  sec "C9. Cold start summary (TotalTime of am start -W, ms; 10 per build and mode)"
  cat $OUT/start-base-*-installed.txt > $OUT/start-base-installed-all.txt; cat $OUT/start-new-*-installed.txt > $OUT/start-new-installed-all.txt
  cat $OUT/start-base-*-sp.txt > $OUT/start-base-sp-all.txt; cat $OUT/start-new-*-sp.txt > $OUT/start-new-sp-all.txt
  for f in base-installed-all new-installed-all base-sp-all new-sp-all; do python3 $H_/parse.py starts $OUT/start-$f.txt "$f" | tee -a $SUM; done
  grep -h '^START ' $SUM | cut -c1-240 > $OUT/cs-summary.txt
  w30_end
}
part_w39n() {  # 93a15e5: found:false with „near“ (+ article) — the card, the page link → the app's news screen → back; light, dark, font 2.0
  local q="Колко участници имаше на фестивала във Водица?" p
  helper_install
  anims 1; mark w30c; ime_init
  CFG39=near; OWN_DIR=yavora-light
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  yinst fresh || { w30_end; return; }; ft_app_restart; warmup
  sec "N1. Light: the local answer, consent, BgGPT answers found:false + near + article"
  yflags y-near; yopen more || { w30_end; return; }
  yask "$q" near-local
  n=$(ycount); yaccept; sleep 1; dump
  log "NEAR light: POSTs $n → $(ycount); note [$(grep -oE 'text="Не съм сигурен в отговора[^"]*"' $OUT/ui.xml | head -1)]; page link [$(grep -oE 'text="С хоро и песен във Водица ·[^"]*"' $OUT/ui.xml | tail -1)]; wiki link [$(grep -oE 'text="Потърсете и в Уикипедия[^"]*"' $OUT/ui.xml | head -1)]; contacts link $(has 'text="Контакти и телефони"' && echo 'SHOWN (should not with near)' || echo no)"
  bring_any 'Потърсете и в Уикипедия' 3 >/dev/null; yshot y18-near
  sec "N2. The page link → the app's own news screen → back to the conversation"
  dump; p=$(python3 $W39 below $OUT/ui.xml 'Не съм сигурен в отговора' 'С хоро и песен във Водица')
  if [ -n "$p" ]; then a input tap $p; sleep 4; dump
    log "NEAR link: front $(a dumpsys activity activities 2>/dev/null | tr -d '\r' | grep -m1 -oE 'topResumedActivity=[^ ]+ [^ ]+ [^ ]+' ); ЯВОРА field $(python3 $W39 field $OUT/ui.xml | grep -q . && echo 'still on screen' || echo gone); article [$(texts 8 | cut -c1-300)]; „фестивала“ $(has 'фестивала' && echo yes || echo no)"
    shot y39/near/article >/dev/null
    back 2; sleep 1; dump
    log "NEAR back: ЯВОРА $(has 'text="ЯВОРА"' && echo yes || echo no); question bubble $(grep -o 'Вие: Колко участници' $OUT/ui.xml | wc -l); near note $(has 'Не съм сигурен в отговора' && echo kept || echo GONE); POSTs $(ycount)"
    shot y39/near/back >/dev/null
  else log "NEAR link: not found below the note"; fi
  sec "N3. Dark"
  OWN_DIR=yavora-dark; dark yes; sleep 3; yopen more >/dev/null; ynew; sleep 1; n=$(ycount)
  yask "$q" near-dark; [ "$(ycount)" = "$n" ] && { yoffer && { ywait 30; sleep 1.5; }; }
  dump; log "NEAR dark: POSTs $n → $(ycount); note $(has 'Не съм сигурен в отговора' && echo shown || echo no)"
  bring_any 'Потърсете и в Уикипедия' 3 >/dev/null; yshot y18-near
  dark no; sleep 2; OWN_DIR=yavora-light
  sec "N4. Font 2.0, light"
  a settings put system font_scale 2.0; sleep 2; ft_app_restart; yopen more >/dev/null; n=$(ycount)
  yask "$q" near-font2; [ "$(ycount)" = "$n" ] && { yoffer && { ywait 30; sleep 1.5; }; }
  bring_any 'Не съм сигурен в отговора' 4 >/dev/null; shot y39/near/font2-note >/dev/null
  bring_any 'Потърсете и в Уикипедия' 4 >/dev/null; dump; shot y39/near/font2-links >/dev/null
  log "NEAR font2: POSTs $n → $(ycount); page link [$(grep -oE 'text="С хоро и песен във Водица ·[^"]*"' $OUT/ui.xml | tail -1)]; wiki link [$(grep -oE 'text="Потърсете и в Уикипедия[^"]*"' $OUT/ui.xml | head -1)]"
  a settings put system font_scale 1.0; sleep 2
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^NEAR|^YAVORA SAFETY|^SAFETY|^YFLAGS' $SUM | cut -c1-600 > $OUT/y-summary.txt
  w30_end
}
kvis() {  # $1 — text: "VISIBLE (top–bottom, field top F)" when the last node with it ends above the field
  local r; r=$(python3 $W39 pos $OUT/ui.xml "$1")
  case "$r" in absent) echo "ABSENT";; *) set -- $r; if [ "$3" -gt 0 ] && [ "$2" -le $(( $3 + 2 )) ]; then echo "VISIBLE ($1–$2, field top $3)"; else echo "HIDDEN/BELOW ($1–$2, field top $3)"; fi;; esac
}
ktapfield() { local f; dump; f=$(python3 $W39 field $OUT/ui.xml); [ -n "$f" ] && a input tap $(echo $f | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'); }
part_w39k() {  # c54f6d86: the keyboard keeps the end of the conversation (KeepEndWhenShorter); „само наличните“ wording
  local g1 g2
  helper_install
  anims 1; mark w30c; ime_init
  CFG39=kbd; OWN_DIR=""
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  yinst fresh || { w30_end; return; }; ft_app_restart; warmup
  yflags; yopen more || { w30_end; return; }
  sec "K0. A question, BgGPT answers to the end"
  yask "Кога е роден Васил Левски?" k-local; yaccept; sleep 2; hide_ime; sleep 1; dump
  log "K0 answered: POSTs $(ycount); „Докладвай отговора“ $(kvis 'Докладвай отговора'); keyboard $(ime_shown)"
  shot y39/kbd/k0-answer >/dev/null
  sec "K1. Gboard: tap the field — the end of the last card stays above the keyboard"
  ime_use default; ktapfield; sleep 3; dump
  log "K1 keyboard open: $(ime_shown); IME $(a settings get secure default_input_method | tr -d '\r'); „Докладвай отговора“ $(kvis 'Докладвай отговора'); AI tag $(kvis 'Изкуствен интелект')"
  shot owner/kbd/k1-keyboard-end >/dev/null
  sec "K2. Hide the keyboard — still at the end"
  hide_ime; sleep 2; dump
  log "K2 keyboard hidden: $(ime_shown); „Докладвай отговора“ $(kvis 'Докладвай отговора')"
  shot y39/kbd/k2-hidden >/dev/null
  sec "K3. Scrolled up to the greeting, open the keyboard — the list does not jump"
  top38; dump; g1=$(python3 $W39 pos $OUT/ui.xml 'Здравейте! Аз съм ЯВОРА'); shot y39/kbd/k3-top >/dev/null
  ktapfield; sleep 3; dump; g2=$(python3 $W39 pos $OUT/ui.xml 'Здравейте! Аз съм ЯВОРА')
  log "K3 greeting before [$g1] after the keyboard [$g2] ($( [ "${g1%% *}" = "${g2%% *}" ] && echo 'NOT MOVED' || echo MOVED)); keyboard $(ime_shown)"
  shot y39/kbd/k3-top-keyboard >/dev/null
  sec "K4. A second question sent with Gboard open (typed with the test IME first: Gboard takes no Cyrillic by adb)"
  hide_ime; sleep 1; ime_use pc; ktapfield; sleep 1; ime_del 80 5; sleep 1; ime_type "работно време" 40; sleep 3
  ime_use default; sleep 1; dump; [ "$(ime_shown)" = "mInputShown=true" ] || { ktapfield; sleep 2.5; }
  dump; log "K4 before sending: $(ime_shown); field [$(grep -oE 'text="работно време"' $OUT/ui.xml | head -1)]"
  tap content-desc '=Изпрати' >/dev/null; sleep 1.5; ywait 20; sleep 1.5; dump
  log "K4 after: keyboard $(ime_shown); question $(kvis 'Вие: работно време'); answer „Понеделник – четвъртък“ $(kvis 'Понеделник – четвъртък'); POSTs $(ycount)"
  shot y39/kbd/k4-second-question >/dev/null
  hide_ime; sleep 1
  sec "K5. „детски книги“ then „а само наличните?“ — no „от тях N налични“ when all are available"
  ynew; sleep 1; yask "детски книги" k5a; yask "а само наличните?" k5b; dump
  log "K5 only available: [$(grep -oE 'text="Детски книги, само наличните[^"]*"' $OUT/ui.xml | head -1)]; „от тях“ in it $(grep -oE 'text="Детски книги, само наличните[^"]*"' $OUT/ui.xml | grep -q 'от тях' && echo 'YES (should not)' || echo no)"
  bring_any 'Детски книги, само наличните' 3 >/dev/null; shot owner/kbd/k5-only-available >/dev/null
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^K[0-9]|^YAVORA SAFETY|^SAFETY|^IME' $SUM | cut -c1-600 > $OUT/y-summary.txt
  w30_end
}
# ---------------------------------------------------------------- bea13790: Claude (run 7)
QC="Кога е роден Васил Левски?"
cterms() { a "run-as $PKG cat files/yavora-demo-log" 2>/dev/null | tr -d '\r' | grep "POST /api/javora " | tail -1 | grep -oE 'terms=[^ ]*' | cut -d= -f2; }
ctop() { a dumpsys activity activities 2>/dev/null | tr -d '\r' | grep -m1 -oE 'topResumedActivity=[^ ]+ [^ ]+ [^ ]+' | awk '{print $3}'; }
cbring() { bring_any "$1" ${2:-8} && return 0; top38; bring_any "$1" ${2:-8}; }  # down, then from the top
cup() {  # $1 — text: scroll UP in small slow steps until it is on the screen (the top of a card that ends at the bottom)
  local i; for i in $(seq 0 ${2:-8}); do dump; [ -n "$(xy text "$1" --maxy $((H*90/100)))" ] && return 0; a input swipe $((W/2)) $((H*40/100)) $((W/2)) $((H*62/100)) 500; sleep 0.8; done; return 1
}
ctopcard() { cbring '=Не, благодаря' 8 >/dev/null; cup 'Преди първия въпрос' 10 >/dev/null; }  # the consent card from its title
coffer() {  # $1 — Claude | BgGPT: the offer „Попитай $1“ → tapped
  cbring "=Попитай $1" 8 || { log "(coffer: no „Попитай $1“; on the screen: $(grep -oE 'text="Попитай [^"]*"' $OUT/ui.xml | head -2 | tr '\n' ' '))"; return 1; }
  a input tap $P_FOUND; sleep 2
}
cstate() {  # the consent card on the screen: which one, the error, POSTs
  dump; echo "consent $(has 'Преди първия въпрос' && echo SHOWN || echo no) [$(has 'Claude на Anthropic \(САЩ\)' && echo claude)$(has 'BgGPT 4 на INSAIT, създаден върху модела Gemma на Google\.' && has 'text="На поне 14 години' && echo bggpt)]; box18 $(has 'На поне 18 години' && echo yes || echo no); box14 $(has 'text="На поне 14 години' && echo yes || echo no); „Само BgGPT“ $(has 'text="Само BgGPT \(от 14 години\)"' && echo yes || echo no); privacy link $(has 'text="Политика за поверителност"' && echo yes || echo no); error $(has 'Отбележете, че приемате условията' && echo SHOWN || echo no); POSTs $(ycount)"
}
caccept() {  # $1 — 18 | 14: tick the box, „Приемам и питам“, [$2 — owner shot after 2 s]
  cbring "На поне $1 години" 6 && { a input tap $P_FOUND; sleep 1; }
  cbring '=Приемам и питам' 6 || { log "(caccept: no „Приемам и питам“)"; return 1; }
  a input tap $P_FOUND; sleep 2.2; [ -n "${2:-}" ] && yshot $2; ywait 40; sleep 4.5
}
csteps() {  # sample the step labels while BgGPT/Claude answers (the question is already sent)
  local i l seen=""
  for i in $(seq 1 24); do dump; l=$(grep -oE "$RX_BUSY39" $OUT/ui.xml | head -1 | sed 's/text="//; s/"$//'); [ -n "$l" ] && case "|$seen|" in *"|$l|"*) ;; *) seen="$seen|$l";; esac; has "$RX_BUSY39" || [ $i -lt 3 ] || break; sleep 0.4; done
  echo "${seen#|}"
}
clong() {  # the long answer: is its start (the AI tag) on the screen, where is its last paragraph
  dump; echo "tag Claude [$(python3 $W39 pos $OUT/ui.xml 'Изкуствен интелект · Claude')]; paragraph 1 [$(python3 $W39 pos $OUT/ui.xml 'абзац 1')]; paragraph 3 [$(python3 $W39 pos $OUT/ui.xml 'абзац 3')]; note [$(grep -oE 'text="Създадено от [^"]*"' $OUT/ui.xml | tail -1)]"
}
csettings() {  # $1 — shot name: Settings › Поверителност, the ЯВОРА rows
  leave; open_settings && settings_find 'Оттегли съгласието за' && { yshot $1; log "SETTINGS $1: rows [$(grep -oE 'text="((Claude|BgGPT) се включва сам|Оттегли съгласието за[^"]*)"' $OUT/ui.xml | tr '\n' ' ')]"; return 0; }
  log "SETTINGS $1: the ЯВОРА rows not found"; return 1
}
cwithdraw() {  # in Settings (csettings first): tap the withdrawal row
  local r; r=$(grep -oE 'text="Оттегли съгласието за[^"]*"' $OUT/ui.xml | head -1 | sed 's/text="//; s/"$//')
  [ -n "$r" ] && { tap text "=$r" >/dev/null; sleep 1.2; dump; log "WITHDRAW [$r]: snackbar $(has 'Съгласието за изкуствения интелект е оттеглено' && echo SHOWN || echo no); rows after [$(grep -oE 'text="((Claude|BgGPT) се включва сам|Оттегли съгласието за[^"]*)"' $OUT/ui.xml | tr '\n' ' ')]"; }
}
cfresh() {  # a fresh install with the Claude demo, ЯВОРА opened, the first question asked (local answer + offer)
  yinst fresh || return 1; ft_app_restart; warmup
  yflags y-claude ${CFLAGS:-}; yopen more || return 1
  dump; log "OPENED $CFG39: subtitle [$(grep -oE 'text="отговаря от данните на сайта[^"]*"' $OUT/ui.xml | head -1)]"
  yask "$QC" c-first
}
part_w39cl() {  # w39y (light, API 36 / 26) · w39z (dark + Claude switched on after a BgGPT consent): offer, consents, replies, Settings
  local n t s
  helper_install
  anims 1; mark w30c; ime_init
  case $PART in w39z*) CFG39=claude-dark; OWN_DIR=yavora-claude-dark;; w39y_26) CFG39=claude-26; OWN_DIR="";; *) CFG39=claude-light; OWN_DIR=yavora-claude-light;; esac
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }  # run 7: API 26 without it — the app in English, no „Попитай ЯВОРА“
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  case $PART in w39z*) dark yes; sleep 3;; esac
  sec "C1. Offer and the Claude consent (top, bottom, the box empty → error, nothing sent)"
  cfresh || { w30_end; return; }
  cbring '=Попитай Claude' 8 >/dev/null; yshot c01-offer
  log "OFFER: [$(grep -oE 'text="(Попитай [^"]*|Claude ще прочете[^"]*)"' $OUT/ui.xml | tr '\n' ' ')]"
  coffer Claude; ctopcard; log "CONSENT claude: $(cstate)"; yshot c02-consent-top
  cbring '=Не, благодаря' 6 >/dev/null; yshot c03-consent-bottom
  cbring '=Приемам и питам' 6 && { a input tap $P_FOUND; sleep 1.5; log "CONSENT empty box: $(cstate)"; yshot c04-consent-error; }
  if [ $PART != w39y_26 ]; then
    sec "C2. The privacy link inside the consent → the in-app page → Back → the consent"
    cbring '=Политика за поверителност' 6 && { a input tap $P_FOUND; sleep 3; dump
      log "PRIVACY: front $(ctop); ЯВОРА field $(python3 $W39 field $OUT/ui.xml | grep -q . && echo 'still there' || echo gone); [$(texts 5 | cut -c1-200)]"; shot y39/$CFG39/privacy >/dev/null
      back 2; dump; log "PRIVACY back: $(cstate)"; shot y39/$CFG39/privacy-back >/dev/null; }
    sec "C3. „Само BgGPT“ → the BgGPT consent; declined → not remembered (Claude offered again)"
    cbring '=Само BgGPT (от 14 години)' 6 && { a input tap $P_FOUND; sleep 1.5; ctopcard; log "ONLY BGGPT consent: $(cstate)"; yshot c05-only-bggpt-consent; }
    cbring '=Не, благодаря' 6 && { a input tap $P_FOUND; sleep 1.5; }
    ynew; sleep 1; yask "$QC" c-after-decline; dump; log "AFTER „Само BgGPT“ + decline: offer [$(grep -oE 'text="Попитай [^"]*"' $OUT/ui.xml | head -1)]; POSTs $(ycount)"
    coffer Claude >/dev/null
  fi
  sec "C4. Accept Claude: terms 2026-12-c, the steps, the long answer from its top, the reveal"
  n=$(ycount); cbring '=Приемам и питам' 6 >/dev/null
  cbring "На поне 18 години" 6 && { a input tap $P_FOUND; sleep 1; }
  cbring '=Приемам и питам' 6 && { a input tap $P_FOUND; sleep 0.3; log "STEPS claude: [$(csteps)]"; ywait 40; sleep 4.5; }
  log "ACCEPT claude: POSTs $n → $(ycount); terms $(cterms); $(clong)"
  [ $PART != w39y_26 ] && { yflags y-claude y-fast; ynew; sleep 1
    ime_use pc; ktapfield; sleep 1; ime_del 80 5; ime_type "$QC" 30; sleep 3; dump
    p=$(xy content-desc '=Изпрати'); [ -n "$p" ] && an_rec claude-long 9 "a input tap $p" ""
    ywait 20; sleep 1; log "LONG (recorded, 0.3 s steps): $(clong)"; }
  yshot c06-long-answer
  sec "C5. The web answer (opens outside the app), the reserve (BgGPT 4)"
  yflags y-claude y-web; ynew; sleep 1; n=$(ycount); yask "$QC" c-web; dump
  log "WEB: POSTs $n → $(ycount) terms $(cterms); note [$(grep -oE 'text="(На нашия сайт няма отговор[^"]*|Създадено от [^"]*)"' $OUT/ui.xml | tr '\n' ' ')]; link [$(grep -oE 'text="Example Domain[^"]*"' $OUT/ui.xml | head -1)]"
  yshot c07-web-answer
  p=$(python3 $W39 below $OUT/ui.xml 'намерено в интернет' 'Example Domain'); [ -z "$p" ] && { cbring 'Example Domain' 3 >/dev/null; p=$P_FOUND; }
  if [ -n "$p" ]; then a input tap $p; sleep 5; log "WEB link: front $(ctop)"; shot y39/$CFG39/web-opened >/dev/null; back 2; sleep 1
    [ "$(ctop | cut -d/ -f1)" = "$PKG" ] || { a am start -n $ACT >/dev/null 2>&1; sleep 3; }; dump; log "WEB back: front $(ctop); answer kept $(has 'от интернет' && echo yes || echo no)"
  else log "WEB link: not found"; fi
  yflags y-claude y-reserve; yopen more >/dev/null; ynew; sleep 1; n=$(ycount); yask "$QC" c-reserve; dump
  log "RESERVE: POSTs $n → $(ycount) terms $(cterms); tag [$(grep -oE 'text="Изкуствен интелект · [^"]*"' $OUT/ui.xml | tail -1)]; note [$(grep -oE 'text="Създадено от [^"]*"' $OUT/ui.xml | tail -1)]"
  yshot c08-reserve
  sec "C6. A phone number in the question — nothing sent"
  yflags y-claude; ynew; sleep 1; n=$(ycount); yask "Кой е на телефон 0888 000 000?" c-personal; coffer Claude >/dev/null; dump
  log "PERSONAL: POSTs $n → $(ycount) (must stay); notice $(has 'Във въпроса има лични данни' && echo SHOWN || echo absent)"
  shot y39/$CFG39/personal >/dev/null
  if [ $PART = w39y_26 ]; then yend; a am force-stop $PKG; use_pkg org.chyavorec.app; w30_end; return; fi
  sec "C7. Settings › Поверителност: the rows for Claude; withdraw"
  csettings c09-settings && cwithdraw
  case $PART in
  w39y*)
    sec "C8. „Само BgGPT“ accepted: terms 2026-12-a, kept after an app restart; withdraw → Claude offered again"
    yopen more >/dev/null; ynew; sleep 1; yask "$QC" c-only; coffer Claude >/dev/null
    cbring '=Само BgGPT (от 14 години)' 6 && { a input tap $P_FOUND; sleep 1.5; }
    n=$(ycount); caccept 14; log "ONLY BGGPT accepted: POSTs $n → $(ycount); terms $(cterms); tag [$(grep -oE 'text="Изкуствен интелект · [^"]*"' $OUT/ui.xml | tail -1)]"
    ft_app_restart; yopen more >/dev/null; n=$(ycount); yask "$QC" c-restart; dump
    log "AFTER RESTART: POSTs $n → $(ycount) (auto, +1); terms $(cterms); offer [$(grep -oE 'text="Попитай [^"]*"' $OUT/ui.xml | head -1)]; consent $(has 'Преди първия въпрос' && echo SHOWN || echo no)"
    csettings c10-settings-bggpt && cwithdraw
    yopen more >/dev/null; ynew; sleep 1; n=$(ycount); yask "$QC" c-after-withdraw; dump
    log "AFTER WITHDRAW: offer [$(grep -oE 'text="Попитай [^"]*"' $OUT/ui.xml | head -1)]; POSTs $n → $(ycount)"
    coffer Claude && log "AFTER WITHDRAW consent: $(cstate)";;
  w39z*)
    sec "C9. Claude off on the server: BgGPT consent given; then Claude on → the offer, no automatic request"
    yflags; leave; yopen more >/dev/null; ynew; sleep 1; n=$(ycount); yask "$QC" c-off; dump
    log "CLAUDE OFF: subtitle [$(grep -oE 'text="отговаря от данните на сайта[^"]*"' $OUT/ui.xml | head -1)]; offer [$(grep -oE 'text="Попитай [^"]*"' $OUT/ui.xml | head -1)]"
    coffer BgGPT && { log "CLAUDE OFF consent: $(cstate)"; caccept 14; log "CLAUDE OFF accepted: POSTs $n → $(ycount); terms $(cterms)"; }
    yflags y-claude; leave; yopen more >/dev/null; ynew; sleep 1; n=$(ycount); yask "$QC" c-on; sleep 3; dump
    log "CLAUDE ON: POSTs $n → $(ycount) (must stay: no automatic request); offer [$(grep -oE 'text="Попитай [^"]*"' $OUT/ui.xml | head -1)]; subtitle [$(grep -oE 'text="отговаря от данните на сайта[^"]*"' $OUT/ui.xml | head -1)]"
    shot y39/$CFG39/claude-on-offer >/dev/null
    coffer Claude && { log "CLAUDE ON consent: $(cstate)"; shot y39/$CFG39/claude-on-consent >/dev/null; }
    dark no;;
  esac
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^OFFER|^CONSENT|^PRIVACY|^ONLY|^AFTER|^STEPS|^ACCEPT|^LONG|^MOTION|^WEB|^RESERVE|^PERSONAL|^SETTINGS|^WITHDRAW|^CLAUDE|^OPENED|^YAVORA SAFETY' $SUM | cut -c1-700 > $OUT/y-summary.txt
  w30_end
}
part_w39cw() {  # font 2.0 and the tablet (both orientations): the consent and the long answer
  local o
  helper_install
  anims 1; mark w30c; ime_init
  CFG39=claude-font2; OWN_DIR=""
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  sec "W1. Font 2.0: the consent (top, bottom) and the long answer"
  a settings put system font_scale 2.0; sleep 2
  cfresh || { a settings put system font_scale 1.0; w30_end; return; }
  coffer Claude; ctopcard; log "FONT2 consent: $(cstate)"; shot y39/$CFG39/consent-top >/dev/null
  cbring '=Само BgGPT (от 14 години)' 8 >/dev/null; shot y39/$CFG39/consent-buttons >/dev/null
  cbring '=Не, благодаря' 6 >/dev/null; shot y39/$CFG39/consent-bottom >/dev/null
  yflags y-claude y-fast; caccept 18; log "FONT2 long: POSTs $(ycount) terms $(cterms); $(clong)"; shot y39/$CFG39/long-answer >/dev/null
  a settings put system font_scale 1.0; sleep 2
  a wm size 1600x2560; a wm density 320; sleep 4
  for o in 0 1; do
    rot $o; sleep 3; dims; CFG39=claude-tablet-$o
    sec "W2-$o. Tablet, rotation $o: the consent and the long answer"
    CFLAGS=y-fast cfresh || continue
    coffer Claude; ctopcard; log "TABLET $o consent: $(cstate)"; shot y39/$CFG39/consent >/dev/null
    cbring '=Не, благодаря' 6 >/dev/null; shot y39/$CFG39/consent-bottom >/dev/null
    caccept 18; log "TABLET $o long: POSTs $(ycount) terms $(cterms); $(clong)"; shot y39/$CFG39/long-answer >/dev/null
  done
  rot 0; a wm size reset; a wm density reset; sleep 3
  yend
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ANSWER|^FONT2|^TABLET|^OPENED|^YAVORA SAFETY' $SUM | cut -c1-700 > $OUT/y-summary.txt
  w30_end
}
part_w39c_all() {
  case "$W39C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w39l*|w39d*) part_w39f;;
    w39a*) part_w39a;;
    w39m*) part_w39m;;
    w39n*) part_w39n;;
    w39k*) part_w39k;;
    w39y*|w39z*) part_w39cl;;
    w39w*) part_w39cw;;
    w39o*) part_w39o;;
    w39t*) part_w39t;;
    w39c*) part_w39c;;
  esac
  return 0
}
