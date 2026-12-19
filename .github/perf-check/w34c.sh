# TEMPORARY (debug/w30-check; results in emulator-results/v154check): emulator check of the 1.2.54 release candidate
# 49cb38b1 (wave34/integ) against release 1.2.53 (main 0fe631d4). New in the candidate: 15 Lottie animations (wave 34) —
# the season scene in the Home header, five new holiday ornaments + the redrawn martenitsa, the chitalishte birthday
# (17 Dec), the reader's name day posy in „Моето“, the reading streak flame (кандило), the reading tree slide of
# „Моята година“, the bookworm by the recommendation headers and in „Изненадай ме“, the hold ribbon, the renewal clock,
# the quiz kaval / jug / wreath, the newspaper printing press, the timeline quill, the onboarding door / book / horo,
# the join handshake heart, the embroidery knot.
# Loaded by run.sh after w33c.sh; uses the functions of the older parts. Builds (one throwaway key, x86_64 added):
#   app.apk = 1.2.54 prodRelease (minified, versionCode 2001400), app-base.apk = 1.2.53 prodRelease (2001300),
#   app-devstamp.apk = devDebug of 49cb38b1 with w34-devstamp.py (the reader's animations: demo reader „Тихомир Демо
#   Читател“, the demo renewal confirmed at once, flag files), app-dev-base.apk / app-dev-ns.apk = devDebug of
#   1.2.53 / 1.2.54 with w34-devstamp.py --nosecure (no FLAG_SECURE, the same demo name) — the upgrade with the reader.
# Parts (names ending in 26 — API 26, in 36x — API 36; phone pixel_6 1080x2400 at 420 dpi):
#   w34f_26 / w34f_36x — A: crash crawl: the wave 34 screens (each turned to landscape and back), then the older crawl
#   w34t_36x           — A: tablet 1600x2560 at 320 dpi, landscape: the wave 34 screens, rotation, every main screen
#   w34bl_36x / w34bd_36x / w34bn_36x / w34bm_36x / w34bl_26 — B (release, guest): Яворец light (+ owner set),
#       dark, Нощ (light, then dark; owner night set), reduced motion, API 26
#   w34r_36x / w34rn_36x / w34rm_36x / w34r_26 — B (devstamp, demo reader): light (+ owner) then dark; Нощ (+ owner
#       night) then Нощ dark; reduced motion; API 26 with rotation
#   w34c_36x           — C: cold start 1.2.53 against 1.2.54 (8 rounds = 20 + 20 per build and mode), the onboarding
#       first page on a fresh install (10 + 10), the cached newspaper article, the timeline jank, the „За теб“ header
#   w34u_36x           — D: upgrade 1.2.53 → 1.2.54 (release, guest data)
#   w34d_26 / w34d_36x — D: upgrade 1.2.53 → 1.2.54 devDebug with the demo reader signed in: no celebration on an
#       ordinary day, the name day only on 4 January (once), data kept
# Nothing is sent to the library or the chitalishte: holds and renewals only in the devDebug builds, whose reader
# services are the local demo (and only when the demo reader is signed in); the join form is filled with the device
# in airplane mode and „Изпрати заявлението“ is never tapped.
W34C_PARTS=" w34p_36x w34o_36x w34x_36x w34f_26 w34f_36x w34t_36x w34bl_36x w34bd_36x w34bn_36x w34bm_36x w34bl_26 w34r_36x w34rn_36x w34rm_36x w34r_26 w34c_36x w34u_36x w34d_26 w34d_36x "
W20_PARTS="$W20_PARTS $W34C_PARTS"
W34=$H_/w34c.py
RNAME='Тихомир Демо Читател'
NAMEDAY_DATE=010410002027.00      # 4 January 2027 — Тихомир (Събор на 70-те апостоли)
NAMEDAY_NEXT=010510002027.00
# Ordinary days (no name day, no ornament): the season scene
SEASONS34="111810002026.00:autumn 121810002026.00:winter 041510002027.00:spring 070810002027.00:summer"
HOLIDAYS34="030310002027.00:tricolor 030110002027.00:martenitsa 050610002027.00:gergyovden 062410002027.00:enyovden 110110002026.00:enlighteners 120610002026.00:nikulden"
BIRTHDAY34="121710002026.00:birthday"
EASTER40="050610002040.00:easter-on-gergyovden-2040"
L_HOLD='=Заяви книгата|=Place a hold'
L_RENEW='=Удължи срока|=Renew'
L_FORYOU='=За теб|=For you'
L_SIMILAR='=Подобни книги|=Similar books'
RX_STREAK='седмици? поред|weeks? in a row'
L_STREAK='седмици поред|седмица поред|weeks in a row|week in a row'
RX_NAMEDAY='Честит имен ден'
DEVSTAMP_PKG=org.chyavorec.app.dev
# The curated owner sets (phone, API 36): ~23 in Яворец light, ~8 in Нощ, a few in Нощ dark
QQ="quiz-q1 quiz-q2 quiz-q3 quiz-q4 quiz-q5"
OWN_LIGHT="01-season-autumn 02-season-winter 03-season-spring 04-season-summer 1-holiday-tricolor 1-holiday-martenitsa 2-birthday 30-onboarding-door 31-onboarding-book 32-onboarding-horo $QQ 40-quiz-kaval 41-quiz-jug 42-quiz-wreath-gold 43-newspaper-press 44-timeline-quill 45-join-heart 46-embroidery-knot 47-bookworm-home 50-nameday-geranium 51-streak-kandilo 52-reading-tree 53-hold-ribbon 54-renew-clock"
OWN_NIGHT="02-season-winter 04-season-summer 1-holiday-tricolor 2-birthday $QQ 40-quiz-kaval 44-timeline-quill 45-join-heart 50-nameday-geranium 51-streak-kandilo"
OWN_NIGHTDARK="02-season-winter 04-season-summer 45-join-heart 50-nameday-geranium"

# ---------------------------------------------------------------- common
# A recording around one command. $1 — name, $2 — seconds, $3 — command (eval'd 1.5 s into the recording),
# [$4 — reduced], [$5 — owner name: the OWN_PICK pick → shots/owner/$OWN_DIR/$5.jpg full size], [$6 — box "l t r b":
# also the change inside it]. AN34_KEEP=1 — the frames stay in $OUT/rec-tmp/an-$1 (the caller removes them).
an34() {
  local n=an-$1 r own=""
  REC_FPS=${REC_FPS34:-20} rec_do $n $2 "$3" || { rm -rf $OUT/rec-tmp/$n; return 1; }
  [ -n "${5:-}" ] && [ -n "$OWN_DIR" ] && [ -z "${4:-}" ] && own="${OWN_PICK:-mid}:$OUT/shots/owner/$OWN_DIR/$5.jpg"
  # OWN_ONLY — the curated owner set of the part (other owner names are left out)
  [ -n "$own" ] && [ -n "${OWN_ONLY:-}" ] && case " $OWN_ONLY " in *" $5 "*) ;; *) own="";; esac
  r=$(W34_OWN="$own" W34_BOX="${6:-}" W34_SW=$W python3 $W34 motion $OUT/rec-tmp/$n/f 0.3 $OUT/shots/anim $1 $OUT/sheets ${4:-} 2>&1 | tail -1)
  log "$r"
  [ -n "$own" ] && [ -f "${own#*:}" ] && log "OWNER $OWN_DIR/$5.jpg ← $1-${OWN_PICK:-mid}"
  [ "${AN34_KEEP:-0}" = 1 ] || rm -rf $OUT/rec-tmp/$n
  return 0
}
own_spec() {  # $1 — owner name → "PICK:path" (or nothing: no owner dir, reduced motion or not in OWN_ONLY)
  [ -n "${1:-}" ] && [ -n "$OWN_DIR" ] && [ -z "${RM:-}" ] || return 0
  [ -n "${OWN_ONLY:-}" ] && case " $OWN_ONLY " in *" $1 "*) ;; *) return 0;; esac
  echo "${OWN_PICK:-mid}:$OUT/shots/owner/$OWN_DIR/$1.jpg"
}
dp() { echo $(( $1 * ${DENS:-420} / 160 )); }
w34_cfg() { w33_cfg "$@"; DENS=$(dens); dims; }
home_msg_box() {  # the messages icon of the Home header → "l t r b"
  dump; python3 $W34 bounds $OUT/ui.xml 'Съобщения|непрочетен|Messages|unread' $((H/5))
}
w34_guard_demo() {  # holds / renewals only in the devDebug build with the demo reader signed in
  [ "$PKG" = "$DEVSTAMP_PKG" ] || { log "SAFETY: package $PKG is not the devDebug demo build — NOT reachable safely, skipped"; return 1; }
  a dumpsys package $PKG | grep -q 'versionName=.*' || { log "SAFETY: $PKG not installed — skipped"; return 1; }
  ready >/dev/null; tab my >/dev/null; sleep 2.5; dump
  has "$RNAME" || { log "SAFETY: the demo reader is not signed in — skipped"; return 1; }
  return 0
}
bring_up() {  # $1 — text (find.py syntax), $2 — max swipes: scrolls until it is in the upper 15–60 % of the screen → P_FOUND
  local i y
  P_FOUND=""
  for i in $(seq 1 ${2:-14}); do
    dump; P_FOUND=$(xy text "$1" --maxy $((H*88/100)))
    if [ -n "$P_FOUND" ]; then
      y=${P_FOUND#* }
      [ $y -le $((H*60/100)) ] && return 0
      a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*70/100 - (y - H*45/100))) 700; sleep 1.2; dump; P_FOUND=$(xy text "$1" --maxy $((H*88/100)))
      [ -n "$P_FOUND" ] && return 0
    fi
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1
  done
  return 1
}
# swipes (small, 25 % of the screen) until $1 is on the screen → SW_N (the number of swipes); 255 if never
count_swipes() {
  local i
  SW_N=255
  for i in $(seq 0 ${2:-16}); do
    dump; [ -n "$(xy text "$1" --maxy $((H*85/100)))" ] && { SW_N=$i; return 0; }
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1
  done
  return 1
}
swipes_n() { local i; for i in $(seq 1 $1); do a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; done; }
SWIPE25="a input swipe \$((W/2)) \$((H*70/100)) \$((W/2)) \$((H*45/100)) 500"

# ---------------------------------------------------------------- the membership card (stage 1, added to 1.2.54 in dd9c0a61)
MEMBER_TRIED=0
an_member() {  # $1 — config, $2 — yes: the ONE sign-in attempt of the part (dummy 1 / 000000; the bridge answers 503)
  local C=$1 p1 p2 b
  sec "M-$C. „Моето“ › „Читалището“ › „Членска карта“: the tile and the member sign-in screen$([ "${2:-no}" = yes ] && echo '; ONE sign-in attempt with the dummy number 1 / PIN 000000 (expected: „още не е включена“ — the bridge answers 503)')"
  mark mem-$C
  ready >/dev/null; tab my >/dev/null; sleep 2.5; top_of
  bring_up '=Членска карта|=Membership card' 10 || { log "MEMBER-$C: no „Членска карта“ tile: $(texts 20 | cut -c1-300)"; return 1; }
  log "MEMBER-$C tile: section „Читалището“ $(has 'text="(Читалището|The centre|Chitalishte)"' && echo shown || echo '?'); description [$(grep -oE 'text="(Вход с членски номер и ПИН|QR код и членски внос)[^"]*"' $OUT/ui.xml | head -1)]"
  [ -n "$OWN_DIR" ] && { shot owner/$OWN_DIR/60-member-tile >/dev/null; log "OWNER $OWN_DIR/60-member-tile (screencap)"; }
  rchk member-tile-$C
  bring_up '=Членска карта|=Membership card' 4 || return 1
  a input tap $P_FOUND; sleep 3.5; dump
  log "MEMBER-$C sign-in screen: heading $(has 'Електронна членска карта' && echo SHOWN || echo ABSENT); fields $(xy --all class EditText | wc -l); $(texts 10 | cut -c1-300)"
  shot anim/member-signin-$C >/dev/null
  [ -n "$OWN_DIR" ] && { shot owner/$OWN_DIR/61-member-signin >/dev/null; log "OWNER $OWN_DIR/61-member-signin (screencap)"; }
  rchk member-signin-$C
  if [ "${2:-no}" = yes ] && [ "$MEMBER_TRIED" = 0 ]; then
    MEMBER_TRIED=1
    dump; p1=$(xy --all class EditText | sed -n 1p); p2=$(xy --all class EditText | sed -n 2p)
    if [ -n "$p1" ] && [ -n "$p2" ]; then
      a input tap $p1; sleep 1; a input text 1; sleep 1
      a input tap $p2; sleep 1; a input text 000000; sleep 1; hide_ime; sleep 1
      dump; b=$(xy text '=Вход|=Sign in' --last)
      log "MEMBER-$C: the single attempt (number 1, PIN 000000) → „Вход“ @ ${b:-NOT FOUND}"
      if [ -n "$b" ]; then
        a input tap $b; sleep 8; dump
        log "MEMBER-$C after the attempt: „…още не е включена…“ $(has 'още не е включена|not switched on|not available yet' && echo 'SHOWN (expected: bridge 503)' || echo ABSENT); „Грешен членски номер или ПИН“ $(has 'Грешен членски номер' && echo SHOWN || echo no); locked $(has 'Твърде много опити' && echo SHOWN || echo no); $(texts 12 | cut -c1-300)"
        shot anim/member-attempt-$C >/dev/null
      fi
    else log "MEMBER-$C: the two fields not found — no attempt"; fi
  fi
  back 2; leave
  log "MEMBER-$C: $(since_fatal mem-$C)"
}

# ---------------------------------------------------------------- B: dates (season scene, holidays, birthday)
set_date34() {  # $1 — MMDDhhmmYYYY.ss in Europe/Sofia: set in UTC (run 1: on API 26 `date` with a local summer-time
  # date — April…October — was refused and the device kept today's date)
  local u
  u=$(python3 -c "
import sys, datetime
from zoneinfo import ZoneInfo
v = sys.argv[1]
d = datetime.datetime(int(v[8:12]), int(v[0:2]), int(v[2:4]), int(v[4:6]), int(v[6:8]), int(v[13:15]), tzinfo=ZoneInfo('Europe/Sofia'))
print(d.astimezone(datetime.timezone.utc).strftime('%m%d%H%M%Y.%S'))" "$1" 2>/dev/null)
  [ -n "$u" ] || { set_date $1; return; }
  a settings put global auto_time 0; a settings put global auto_time_zone 0
  a date -u $u >/dev/null 2>&1; a am broadcast -a android.intent.action.TIME_SET >/dev/null 2>&1; sleep 2
  log "device date now: $(a date | tr -d '\r') (set as UTC $u for $1 Europe/Sofia)"
}
an_dates() {  # $1 — config, $2 — RM, $3 — kind (season | holiday | birthday), then MMDDhhmmYYYY.ss:label …
  local C=$1 RM=${2:-} K=$3 d L mb ml mt mr mbb sb n
  shift 3
  sec "B-$K-$C. Home after a cold start on: $* (device date moved, Europe/Sofia)"
  mark bd-$K-$C
  w29_tz
  for d in "$@"; do
    t_ok "dates $d" || break
    L=${d#*:}
    set_date34 ${d%%:*}; w29_sysdlg
    a am force-stop $PKG; sleep 1
    n=$K-$L-$C
    local own_name; own_name=$(case $K in season) echo "0${SEASON_NO:-1}-season-$L";; holiday) echo "1-holiday-$L";; *) echo 2-birthday;; esac)
    W33_PICKS="3 5 7 9 11" AN34_KEEP=1 an34 $n 20 "launch >/dev/null" "$RM"
    sleep 1; dump
    mb=$(home_msg_box)
    if [ -n "$mb" ] && [ -d $OUT/rec-tmp/an-$n/f ]; then
      read ml mt mr mbb <<< "$mb"
      sb="$((ml - $(dp 50))) $((mt + $(dp 1))) $((ml - $(dp 5))) $((mt + $(dp 47)))"
      log "SCENE $n: $(python3 $W34 sceneat $OUT/rec-tmp/an-$n/f 0.3 "$mb" "$sb" $W 2>&1 | tail -1) [messages icon $mb, scene box $sb]"
      # run 2: the picks (and the owner shot) of the scene box itself — the middle of its last motion
      log "$(W34_NOSHEET=1 W34_OWN="$(OWN_PICK=${OWN_PICK_DATES:-mid} own_spec $own_name)" W34_BOX="$sb" W34_SW=$W W33_PICKS="0.3 0.6 1.0" python3 $W34 motion $OUT/rec-tmp/an-$n/f 0.3 $OUT/shots/anim $n-scene $OUT/sheets $RM 2>&1 | tail -1)"
      [ -n "$(own_spec $own_name)" ] && log "OWNER $OWN_DIR/$own_name.jpg ← the scene box ($sb), ${OWN_PICK_DATES:-mid} of its last motion"
      python3 - "$OUT/rec-tmp/an-$n/f" "$sb" $W $OUT/shots/anim/$n-header.jpg <<'EOF' 2>/dev/null || true
import os, sys
from PIL import Image
d, box, sw, dst = sys.argv[1], sys.argv[2], int(sys.argv[3]), sys.argv[4]
f = sorted(x for x in os.listdir(d) if x.endswith('.jpg'))[-1]
im = Image.open(os.path.join(d, f)).convert('RGB')
k = im.width / float(sw)
l, t, r, b = [int(int(v) * k) for v in box.split()]
c = im.crop((max(0, l - int(500 * k)), max(0, t - int(40 * k)), min(im.width, r + int(220 * k)), b + int(40 * k)))
c = c.resize((c.width * 2, c.height * 2))
c.save(dst, quality=82)
s = im.crop((l, t, r, b))
px = list(s.getdata())
yel = sum(1 for p in px if p[0] > 170 and p[1] > 110 and p[2] < 110 and p[0] - p[2] > 90)
print(f"yellow {yel * 100.0 / max(1, len(px)):.1f} % of the scene box")
EOF
      log "SCENE $n colours: $(python3 - "$OUT/rec-tmp/an-$n/f" "$sb" $W <<'EOF' 2>&1 | tail -1
import os, sys
from PIL import Image
d, box, sw = sys.argv[1], sys.argv[2], int(sys.argv[3])
f = sorted(x for x in os.listdir(d) if x.endswith('.jpg'))[-1]
im = Image.open(os.path.join(d, f)).convert('RGB')
k = im.width / float(sw)
l, t, r, b = [int(int(v) * k) for v in box.split()]
px = list(im.crop((l, t, r, b)).getdata())
yel = sum(1 for p in px if p[0] > 170 and p[1] > 110 and p[2] < 110 and p[0] - p[2] > 90)
red = sum(1 for p in px if p[0] > 150 and p[1] < 90 and p[2] < 90)
grn = sum(1 for p in px if p[1] > 100 and p[1] - p[0] > 40 and p[1] - p[2] > 10)
print(f"final frame, scene box: yellow {yel * 100.0 / max(1, len(px)):.1f} %, red {red * 100.0 / max(1, len(px)):.1f} %, green {grn * 100.0 / max(1, len(px)):.1f} %")
EOF
)"
    else log "SCENE $n: messages icon not found / no frames — no timing"; fi
    rm -rf $OUT/rec-tmp/an-$n
    shot anim/$n-screen >/dev/null
    log "DATE $n ($(a "date '+%Y-%m-%d %H:%M %Z'" | tr -d '\r')): greeting [$(grep -oE 'text="(Честит|Весел|Ден на|Гергьов|Еньов|Никул|Баба Марта|Освобожд|Христос|Будител|Ден на народните)[^"]*"' $OUT/ui.xml | head -2 | tr '\n' ' ' | cut -c1-200)]; $(texts 8 | cut -c1-260)"
    if [ $K = birthday ]; then
      log "BIRTHDAY $C: title $(has 'Честит рожден ден, читалище!' && echo SHOWN || echo ABSENT); years [$(grep -oE 'навършва [0-9]+ години' $OUT/ui.xml | head -1)] (expected 104 in 2026)"
      a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1.5; dump
      shot anim/$n-scrolled >/dev/null
      log "BIRTHDAY $C: „На този ден“ $(has 'На този ден|On this day' && echo 'SHOWN (expected hidden on the birthday)' || echo 'hidden (expected)')"
      sw_down 300; sleep 1
    fi
    rchk dates-$L-$C
  done
  ft_date_restore; ft_app_restart
  log "B-$K-$C: $(since_fatal bd-$K-$C)"
}
an_onturn() {  # 17 March (the other „На този ден“ day): it must still be there (control for the birthday hiding)
  local C=$1
  w29_tz; set_date34 031710002027.00; w29_sysdlg; ft_app_restart; sleep 3; tab home >/dev/null; sleep 2; top_of
  local i; for i in 1 2 3; do dump; has 'На този ден|On this day' && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1.2; done
  log "ONTHISDAY 17.03.2027 ($C): „На този ден“ $(has 'На този ден|On this day' && echo 'SHOWN (expected)' || echo ABSENT)"
  ft_date_restore; ft_app_restart
}

# ---------------------------------------------------------------- B: onboarding (fresh data)
an_onb() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} p
  sec "B-onb-$C. Onboarding on a fresh install (pm clear): door (page 1), book off the shelf (page 2), horo (page 3)"
  mark onb-$C
  a am force-stop $PKG; a pm clear $PKG >/dev/null 2>&1
  a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1
  a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1; no_camera >/dev/null
  local ob="$((W*15/100)) $((H*8/100)) $((W*85/100)) $((H*48/100))"
  W33_PICKS="0.5 1 2" OWN_PICK=mid an34 onb-door-$C 18 "launch >/dev/null" "$RM" 30-onboarding-door "$ob"
  dump; log "ONB-$C page 1: $(texts 8 | cut -c1-240)"
  rchk onb1-$C
  dump; p=$(xy text '=Напред|=Next')
  if [ -n "$p" ]; then
    W33_PICKS="0.6 1.2 2" OWN_PICK=mid an34 onb-book-$C 9 "a input tap $p" "$RM" 31-onboarding-book "$ob"
    dump; log "ONB-$C page 2: $(texts 6 | cut -c1-200)"
    p=$(xy text '=Напред|=Next')
    if [ -n "$p" ]; then
      W33_PICKS="0.6 1.2 2" OWN_PICK=mid an34 onb-horo-$C 9 "a input tap $p" "$RM" 32-onboarding-horo "$ob"
      dump; log "ONB-$C page 3: $(texts 6 | cut -c1-200)"
      rchk onb3-$C
    else log "ONB-$C: no „Напред“ on page 2"; fi
  else log "ONB-$C: no „Напред“ on page 1: $(texts 10 | cut -c1-200)"; fi
  tap text '=Продължи без вход|=Continue without signing in' >/dev/null || tap text '=Продължи|=Пропусни|=Skip' >/dev/null
  sleep 4; dismiss; ready >/dev/null
  log "ONB-$C: $(since_fatal onb-$C)"
}

# ---------------------------------------------------------------- B: quiz
quiz_reset() { a am force-stop $PKG; sleep 1; quiz_file_rm; launch >/dev/null; sleep 7; dismiss; ready >/dev/null; }
an_quiz() {  # $1 — config, $2 — RM: pass 1 the first answers (kaval / jug recorded), result wreath; pass 2 all right → gold
  local C=$1 RM=${2:-} i o n res want kav=0 jug=0
  sec "B-quiz-$C. „Познай Яворец“: kaval on a right answer, jug on a wrong one, the wreath on the result (gold only at 5 of 5)"
  mark quiz-$C
  quiz_reset
  quiz_open || { log "QUIZ-$C: not opened"; leave; return 1; }
  : > $OUT/quiz-answers.txt
  for i in 1 2 3 4 5; do
    dump; python3 $W24 quizopts $OUT/ui.xml $H $W > $OUT/qo.txt
    grep -q '^A' $OUT/qo.txt || { sw_up 400; sleep 1; dump; python3 $W24 quizopts $OUT/ui.xml $H $W > $OUT/qo.txt; }
    o=$(grep -m1 '^A' $OUT/qo.txt | cut -f1); o=${o#A }
    [ -n "$o" ] || { log "QUIZ-$C q$i: no answer buttons: $(texts 12 | cut -c1-200)"; break; }
    W33_PICKS="0.5 1.0" OWN_PICK=at0.5 an34 quiz-q$i-$C 6 "a input tap $o" "$RM" quiz-q$i
    dump; res=$(python3 $W24 quizres $OUT/ui.xml)
    log "QUIZ-$C q$i: ${res%%	*} (recording quiz-q$i-$C: $(case "$res" in RIGHT*) echo kaval;; WRONG*) echo jug;; *) echo '?';; esac) expected)"
    case "$res" in
      RIGHT*) awk -F'\t' -v c="A $o" '$1 == c {print $2; exit}' $OUT/qo.txt >> $OUT/quiz-answers.txt
        [ -n "$OWN_DIR" ] && [ -f $OUT/shots/owner/$OWN_DIR/quiz-q$i.jpg ] && { [ $kav = 0 ] && mv $OUT/shots/owner/$OWN_DIR/quiz-q$i.jpg $OUT/shots/owner/$OWN_DIR/40-quiz-kaval.jpg; kav=1; };;
      *) echo "$res" | cut -f2 >> $OUT/quiz-answers.txt
        [ -n "$OWN_DIR" ] && [ -f $OUT/shots/owner/$OWN_DIR/quiz-q$i.jpg ] && { [ $jug = 0 ] && mv $OUT/shots/owner/$OWN_DIR/quiz-q$i.jpg $OUT/shots/owner/$OWN_DIR/41-quiz-jug.jpg; jug=1; };;
    esac
    [ -n "$OWN_DIR" ] && rm -f $OUT/shots/owner/$OWN_DIR/quiz-q$i.jpg
    [ $i = 1 ] && rchk quiz-$C
    n=$(quiz_next_xy); [ -n "$n" ] || { log "QUIZ-$C q$i: no next button"; break; }
    if [ $i = 5 ]; then
      W33_PICKS="0.8 1.5" OWN_PICK=end an34 quiz-result-partial-$C 9 "a input tap $n" "$RM" 42-quiz-wreath-partial
      dump; log "QUIZ-$C result (pass 1): $(texts 8 | cut -c1-240)"
    else a input tap $n; sleep 1.8; fi
  done
  log "QUIZ-$C answers learned: $(tr '\n' '|' < $OUT/quiz-answers.txt | cut -c1-200)"
  leave
  [ "$C" = crawl ] || [ "$C" = tablet ] || [ "$C" = rot ] && { log "QUIZ-$C: one pass only"; return 0; }
  quiz_reset
  quiz_open || { leave; return 1; }
  for i in 1 2 3 4 5; do
    dump; python3 $W24 quizopts $OUT/ui.xml $H $W > $OUT/qo.txt
    grep -q '^A' $OUT/qo.txt || { sw_up 400; sleep 1; dump; python3 $W24 quizopts $OUT/ui.xml $H $W > $OUT/qo.txt; }
    want=$(sed -n ${i}p $OUT/quiz-answers.txt)
    o=$(awk -F'\t' -v w="$want" '$1 ~ /^A / && $2 == w {print $1; exit}' $OUT/qo.txt)
    [ -z "$o" ] && o=$(awk -F'\t' -v w="$want" '$1 ~ /^A / && index($2, w) {print $1; exit}' $OUT/qo.txt)
    [ -z "$o" ] && { log "QUIZ-$C pass 2 q$i: '$want' not among the answers"; o=$(grep -m1 '^A' $OUT/qo.txt | cut -f1); }
    o=${o#A }; [ -n "$o" ] || break
    if [ $i = 1 ] && [ $kav = 0 ]; then W33_PICKS="0.5 1.0" OWN_PICK=at0.5 an34 quiz-right-$C 6 "a input tap $o" "$RM" 40-quiz-kaval
    else a input tap $o; sleep 2.2; fi
    dump; log "QUIZ-$C pass 2 q$i: $(python3 $W24 quizres $OUT/ui.xml | cut -f1)"
    n=$(quiz_next_xy); [ -n "$n" ] || break
    if [ $i = 5 ]; then
      W33_PICKS="0.8 1.5 2.5" OWN_PICK=end an34 quiz-result-full-$C 10 "a input tap $n" "$RM" 42-quiz-wreath-gold
      dump; log "QUIZ-$C result (pass 2): $(texts 8 | cut -c1-240) (expected 5 от 5 — the gold wreath)"
    else a input tap $n; sleep 1.8; fi
  done
  leave
  log "QUIZ-$C: $(since_fatal quiz-$C)"
}

# ---------------------------------------------------------------- B: newspaper
np_rows() { dump; python3 $H_/find.py $OUT/ui.xml --clickables $((H/6)) $((H*92/100)) 150; }
np_open_time() {  # $1 — x y: tap → the page label (dump polling) → ms
  a input tap $1
  waitfor 'Страница [0-9]+ от [0-9]+|Page [0-9]+ of [0-9]+' 40 >/dev/null
  echo $WAITED
}
an_np() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} i p p2 t s=""
  sec "B-np-$C. „Старият вестник“: the printing press while an article downloads (first open; then a second article with the app's connections held for 5 s); a cached article opens at once"
  mark np-$C
  more_tile "$L_NEWS_PAPER" || return 1
  for i in $(seq 1 10); do [ -n "$(np_rows | head -1)" ] && break; sleep 2; done
  p=$(np_rows | sed -n 1p); p2=$(np_rows | sed -n 2p)
  [ -n "$p" ] || { log "NP-$C: no article rows: $(texts 10 | cut -c1-200)"; leave; return 1; }
  W33_PICKS="0.5 1.0 1.5" an34 np-press-$C 12 "a input tap $p" "$RM"
  dump; log "NP-$C first open: $(grep -oE 'Страница [0-9]+ от [0-9]+' $OUT/ui.xml | head -1); $(texts 6 | cut -c1-200)"
  rchk np-$C
  back 2
  for i in 1 2 3; do t=$(np_open_time "$p"); s="$s $t"; back 2; sleep 1; done
  log "NP-$C CACHED article reopened: page label after [$s ] ms (dump polling, ~0.3–1 s per dump)"
  an34 np-cached-$C 6 "a input tap $p" "$RM"
  back 2
  if [ -n "$p2" ]; then
    netslow
    W33_PICKS="0.5 1 2 3" OWN_PICK=at1 an34 np-press-slow-$C 14 "a input tap $p2; sleep 5; netfast" "$RM" 43-newspaper-press
    dump; log "NP-$C second article (connections held 5 s): $(grep -oE 'Страница [0-9]+ от [0-9]+|Статията не се отвори[^\"]*' $OUT/ui.xml | head -1); $(texts 6 | cut -c1-200)"
    netfast; back 2
  fi
  leave
  log "NP-$C: $(since_fatal np-$C)"
}

# ---------------------------------------------------------------- B: timeline
an_tl() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-}
  sec "B-tl-$C. „Лента на времето“: the quill writes the year in each medallion as it scrolls into view (and the jank of the scroll)"
  mark tl-$C
  more_tile "$L_TIMELINE" || return 1
  sleep 3
  a dumpsys gfxinfo $PKG reset >/dev/null 2>&1
  W33_PICKS="0.9 1.3 2.2" OWN_PICK=at1.3 an34 tl-$C 12 "for i in 1 2 3 4; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 700; sleep 1.4; done" "$RM" 44-timeline-quill
  a dumpsys gfxinfo $PKG > $OUT/gfx-tl-$C.txt 2>/dev/null
  log "TIMELINE-$C jank (4 recorded swipes): $(python3 $W34 jank $OUT/gfx-tl-$C.txt)"
  rchk tl-$C
  leave
}

# ---------------------------------------------------------------- B: join (never sent)
an_join() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} st
  sec "B-join-$C. „Стани член“: handshake → shevitsa heart when the form is complete, BEFORE sending (airplane mode on; „Изпрати заявлението“ never tapped)"
  mark join-$C
  offline
  more_tile "$L_JOIN" >/dev/null || { online; return 1; }
  sleep 2
  ime_use pc
  j_type "$L_JNAME" "Тест Тестов Тестов"
  j_type "$L_JPLACE" "с. Яворец, ул. Тестова 1"
  j_type "$L_JPHONE" "0888000000"
  ime_use default; hide_ime
  top_of; sleep 0.5
  if bring_up "$RX_JCONSENT" 16; then
    st=$(python3 $WK consent $OUT/ui.xml "$RX_JCONSENT")
    log "JOIN-$C before: consent [$st]; ready line $(has 'Всичко е попълнено' && echo SHOWN || echo absent)"
    W33_PICKS="0.6 1.2 2" OWN_PICK=at1.2 an34 join-heart-$C 9 "a input tap $P_FOUND" "$RM" 45-join-heart
    dump; st=$(python3 $WK consent $OUT/ui.xml "$RX_JCONSENT")
    log "JOIN-$C after the consent tap: consent [$st]; ready line „Всичко е попълнено…“ $(has 'Всичко е попълнено' && echo SHOWN || echo ABSENT); sent $(has "$RX_JSENT" && echo 'SHOWN (!!)' || echo no); airplane $(a settings get global airplane_mode_on | tr -d '\r')"
    shot anim/join-ready-$C-screen >/dev/null
    rchk join-$C
    dump; P_FOUND=$(xy text "$RX_JCONSENT" --maxy $((H*90/100)))
    [ -n "$P_FOUND" ] && { a input tap $P_FOUND; sleep 1.5; dump; log "JOIN-$C consent unticked again: [$(python3 $WK consent $OUT/ui.xml "$RX_JCONSENT")]; ready line $(has 'Всичко е попълнено' && echo SHOWN || echo hidden)"; }
  else log "JOIN-$C: the consent row not found"; fi
  back 2; dump; has 'Откажи|Изхвърли|Discard' && { tap text '=Изхвърли|=Откажи се|=Discard' >/dev/null || back 2; }
  leave
  online; sleep 6
  log "JOIN-$C: $(since_fatal join-$C)"
}

# ---------------------------------------------------------------- B: embroidery
an_emb() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} b l t r bt i p
  sec "B-emb-$C. „Извези шевица“: the needle ties a knot badge after a successful „Запази шевицата“"
  mark emb-$C
  more_tile "$L_EMB" || return 1
  dump; b=$(xy --bounds content-desc 'Платно за шевица|Embroidery canvas')
  [ -n "$b" ] || { log "EMB-$C: canvas not found: $(texts 12 | cut -c1-200)"; leave; return 1; }
  read l t r bt <<< "$b"
  for i in "20 20" "35 35" "50 50" "65 35" "80 20" "50 80" "30 70"; do tapfrac $l $t $r $bt ${i% *} ${i#* }; sleep 0.4; done
  p=""
  for i in 1 2 3 4 5 6 7 8; do dump; p=$(xy text '=Запази шевицата|=Save the pattern' --maxy $((H*92/100))); [ -n "$p" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*55/100)) 500; sleep 1; done
  [ -n "$p" ] || { log "EMB-$C: „Запази шевицата“ not found"; leave; return 1; }
  b=$(xy --bounds content-desc 'Платно за шевица|Embroidery canvas'); log "EMB-$C: save @ $p, the canvas on the screen [$b]"
  W33_PICKS="0.4 0.8 1.2 1.6" OWN_PICK=at0.8 an34 emb-knot-$C 8 "a input tap $p" "$RM" 46-embroidery-knot "$b"
  dump; log "EMB-$C after save: snackbar [$(grep -oE 'text="Шевицата е запазена[^"]*"' $OUT/ui.xml | head -1)]; $(texts 6 | cut -c1-160)"
  rchk emb-$C
  leave
  log "EMB-$C: $(since_fatal emb-$C)"
}

# ---------------------------------------------------------------- B: the bookworm (Home „За теб“, „Изненадай ме“)
an_worm_home() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} b
  sec "B-worm-$C. The bookworm by „За теб“ on Home (the swipe that brings it into view recorded)"
  mark worm-$C
  ready >/dev/null; tab home >/dev/null; sleep 3; top_of; hs_close >/dev/null 2>&1
  count_swipes "$L_FORYOU" 16; local k=$SW_N
  [ $k = 255 ] && { log "WORM-$C: „За теб“ not on Home: $(texts 12 | cut -c1-200)"; return 1; }
  dump; log "WORM-$C: „За теб“ after $k swipes; $(python3 $W34 below $OUT/ui.xml 'За теб')"
  # run 1: re-selecting Начало opened the Home search (the swipes then typed on the keyboard) — a new process instead
  a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 7; dismiss; ready >/dev/null; hs_close >/dev/null 2>&1
  dump; has 'Лента за търсене' || log "WORM-$C: Home search bar not in the dump"
  ime_shown | grep -q true && { hide_ime; back 1.5; }
  [ $k -gt 0 ] && swipes_n $((k - 1))
  W33_PICKS="0.8 1.2 1.8 2.5" OWN_PICK=at1.8 an34 worm-home-$C 8 "$SWIPE25" "$RM" 47-bookworm-home
  dump; log "WORM-$C after: $(python3 $W34 below $OUT/ui.xml 'За теб')"
  rchk worm-home-$C
}
an_worm_surprise() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} p
  sec "B-surprise-$C. „Изненадай ме“ in the catalogue: the bookworm by „Предложение“"
  mark surp-$C
  ready >/dev/null; tab catalog >/dev/null; waitfor "$RX_RESULTS" 60 >/dev/null; sleep 1; dump
  p=$(xy content-desc "$L_SURPRISE"); [ -n "$p" ] || p=$(xy text "$L_SURPRISE")
  [ -n "$p" ] || { log "SURPRISE-$C: no dice button"; return 1; }
  W33_PICKS="2 3 4" OWN_PICK=at3 an34 worm-surprise-$C 10 "a input tap $p" "$RM" 48-bookworm-surprise
  dump; log "SURPRISE-$C: $(grep -oE 'text="(Предложение|Към книгата|Още една)"' $OUT/ui.xml | tr '\n' ' ')"
  rchk surprise-$C
  dump; has 'text="(Към книгата|Още една|Предложение)"' && { tap content-desc '=Затвори|=Close' >/dev/null || back 1.5; sleep 1.5; }
}
b34_set() {  # $1 — config, $2 — RM: the guest animations once
  local C=$1 RM=${2:-}
  t_ok worm && an_worm_home $C "$RM"
  t_ok surprise && an_worm_surprise $C "$RM"
  t_ok quiz && an_quiz $C "$RM"
  t_ok np && an_np $C "$RM"
  t_ok tl && an_tl $C "$RM"
  t_ok join && an_join $C "$RM"
  t_ok emb && an_emb $C "$RM"
}
part_w34b() {
  local C
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  case $PART in w34bl*) C=light;; w34bd*) C=dark;; w34bn*) C=night;; *) C=reduced;; esac
  RM=""; [ $C = reduced ] && RM=reduced
  OWN_DIR=""; [ "$SDK" -ge 34 ] && case $C in light) OWN_DIR=phone-light;; night) OWN_DIR=phone-night;; esac
  case $C in light) OWN_ONLY="$OWN_LIGHT";; night) OWN_ONLY="$OWN_NIGHT";; esac
  w34_cfg $C
  sec "B0-$C. Every wave 34 animation of the release build (guest), $(cfg_desc)"
  if t_ok seasons; then
    local i=1 d
    for d in $SEASONS34; do SEASON_NO=$i an_dates $C "$RM" season $d; i=$((i + 1)); done
  fi
  case $C in
    light|reduced) t_ok holidays && an_dates $C "$RM" holiday $HOLIDAYS34;;
    *) t_ok holidays && an_dates $C "$RM" holiday 030310002027.00:tricolor 120610002026.00:nikulden;;
  esac
  t_ok birthday && OWN_PICK_DATES=at1.0 an_dates $C "$RM" birthday $BIRTHDAY34
  [ $C = light ] && [ "$SDK" -ge 34 ] && { t_ok easter40 && an_dates $C "" holiday $EASTER40; t_ok onthisday && an_onturn $C; }
  b34_set $C "$RM"
  if [ $C != night ] && t_ok onb; then an_onb $C "$RM"; w34_cfg $C; fi
  if [ $C = night ] && t_ok nightdark; then
    sec "B0-nightdark. Нощ in the dark theme: a season, a holiday, the quiz, the join heart, the knot"
    [ -n "$OWN_DIR" ] && OWN_DIR=phone-night-dark; OWN_ONLY="$OWN_NIGHTDARK"
    w34_cfg nightdark
    an_dates nightdark "" season 121810002026.00:winter 070810002027.00:summer
    an_dates nightdark "" holiday 030310002027.00:tricolor
    an_quiz nightdark ""; an_join nightdark ""; an_emb nightdark ""; an_tl nightdark ""
    dark no
  fi
  [ $C = night ] && t_ok onb && { OWN_DIR=""; an_onb night ""; }
  anims 1
  sec "B99. Summary lines"
  grep -E '^MOTION |^SCENE |^DATE |^BIRTHDAY|^ONTHISDAY|^QUIZ-|^NP-|^TIMELINE-|^JOIN-|^EMB-|^WORM-|^SURPRISE-|^ONB-|^OWNER ' $SUM | cut -c1-420 > $OUT/b-summary.txt
  w30_end
}

# ---------------------------------------------------------------- A: crash crawl (phone) and tablet
part_w34f() {
  local i t
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  w30_cfg fn; DENS=$(dens)
  sec "N0. The wave 34 screens on a phone ($CAND, $(cfg_desc)); each screen turned to landscape and back"
  ROTCHK=1; OWN_DIR=""
  t_ok member && an_member crawl $([ "$SDK" -ge 34 ] && echo yes || echo no)
  b34_set crawl ""
  t_ok dates && an_dates crawl "" season 041510002027.00:spring 070810002027.00:summer
  t_ok dates && an_dates crawl "" holiday 050610002027.00:gergyovden 110110002026.00:enlighteners
  t_ok dates && an_dates crawl "" birthday $BIRTHDAY34
  t_ok onb && an_onb crawl ""
  ROTCHK=0
  sec "F0. Tabs: Начало, Каталог, Моето, Новини, Още ($CAND)"
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap tab-$t 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 400; cap tab-$t-2 1.5; top_of; done
  t_ok crawl && crawl_section
  t_ok catalog && { sec "F2. Catalogue: Cyrillic search, clear, every sort order, filters ($CAND)"; fn_catalog; }
  t_ok book && book_section
  t_ok events && events_section
  t_ok gallery && gallery_section
  t_ok misc && misc_section
  t_ok join2 && w27_join2
  t_ok scan && scan_section
  t_ok search && w27_search
  w30_end
}
part_w34t() {
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  sec "T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape — $CAND"
  a wm size 1600x2560; a wm density 320; sleep 4; rot 1; ft_app_restart; w30_cfg tablet-land
  DENS=$(dens); log "TABLET: $(cfg_desc)"
  ROTCHK=1; OWN_DIR=""
  t_ok member && an_member tablet no
  b34_set tablet ""
  t_ok dates && an_dates tablet "" season 070810002027.00:summer
  t_ok dates && an_dates tablet "" birthday $BIRTHDAY34
  t_ok onb && an_onb tablet ""
  ROTCHK=0
  t_ok rot && { w30_cfg tablet-rot; t_rotations; }
  t_ok port && { rot 0; sleep 3; ft_app_restart; w30_cfg tablet-port; home_walk tab-port; an_worm_home tablet-port ""; }
  rot 0; a wm size reset; a wm density reset; sleep 3; dims
  w30_end
}

# ---------------------------------------------------------------- B: the reader (devstamp, demo)
an_nameday() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} tb wb box l t r b l2 t2 r2 b2
  sec "R-nameday-$C. The device date → 4.01.2027 (Тихомир): „Моето“ — the geranium posy and „Честит имен ден, Тихомир!“ once; again (static); the next day — none"
  mark nd-$C
  w29_tz; set_date34 $NAMEDAY_DATE; w29_sysdlg
  ft_app_restart; tab home >/dev/null; sleep 3
  W33_PICKS="0.8 1.4 2.0" OWN_PICK=at1.4 an34 nameday-$C 9 "a input tap \$(python3 \$H_/find.py \$OUT/ui.xml --tab '=My library|=Моето' '=More|=Още')" "$RM" 50-nameday-geranium
  dump; shot anim/nameday-$C-screen >/dev/null
  log "NAMEDAY-$C 4.01: greeting [$(grep -oE "text=\"$RX_NAMEDAY[^\"]*\"" $OUT/ui.xml | head -1)] (expected „Честит имен ден, Тихомир!“); $(texts 8 | cut -c1-200)"
  tb=$(xy --bounds text "$RX_NAMEDAY"); wb=$(xy --bounds text 'Читалището ти пожелава|wishes you')
  box=""
  if [ -n "$tb" ]; then read l t r b <<< "$tb"; [ -n "$wb" ] && read l2 t2 r2 b2 <<< "$wb" || b2=$b
    box="$((l - $(dp 82))) $(( (t + b2) / 2 - $(dp 38) )) $((l - $(dp 6))) $(( (t + b2) / 2 + $(dp 38) ))"; fi
  log "NAMEDAY-$C posy box [$box]"
  tab home >/dev/null; sleep 2; dump
  an34 nameday-again-$C 7 "a input tap \$(python3 \$H_/find.py \$OUT/ui.xml --tab '=My library|=Моето' '=More|=Още')" "$RM" "" "$box"
  a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 7; dismiss; ready >/dev/null; dump
  an34 nameday-restart-$C 7 "a input tap \$(python3 \$H_/find.py \$OUT/ui.xml --tab '=My library|=Моето' '=More|=Още')" "$RM" "" "$box"
  log "NAMEDAY-$C celebrations store: $(a "run-as $PKG sh -c 'cat files/datastore/*.preferences_pb' 2>/dev/null || cat /data/data/$PKG/files/datastore/*.preferences_pb" 2>/dev/null | tr -c '[:print:]' ' ' | grep -oE 'nameday:[0-9-]+' | sort -u | tr '\n' ' ')"
  rchk nameday-$C
  set_date34 $NAMEDAY_NEXT; w29_sysdlg; ft_app_restart; tab my >/dev/null; sleep 3; dump
  log "NAMEDAY-$C 5.01: greeting $(has "$RX_NAMEDAY" && echo 'SHOWN (unexpected)' || echo 'none (expected)')"
  ft_date_restore; ft_app_restart; tab my >/dev/null; sleep 3; dump
  log "NAMEDAY-$C today ($(a "date '+%d.%m.%Y'" | tr -d '\r')): greeting $(has "$RX_NAMEDAY" && echo 'SHOWN (unexpected)' || echo 'none (expected)')"
  log "NAMEDAY-$C: $(since_fatal nd-$C)"
}
an_streak() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} k
  sec "R-streak-$C. „Моето четене“: the кандило flame of the reading streak and „N седмици поред“; with no streak (flag) — nothing"
  mark st-$C
  ready >/dev/null; tab my >/dev/null; sleep 3; top_of
  count_swipes "$L_STREAK" 14; k=$SW_N
  dump; log "STREAK-$C: [$(grep -oE "text=\"[0-9]+ ($RX_STREAK)\"" $OUT/ui.xml | head -1)] after $k swipes"
  if [ $k != 255 ]; then
    tab home >/dev/null; sleep 2; tab my >/dev/null; sleep 2.5; top_of; sleep 1
    [ $k -gt 0 ] && swipes_n $((k - 1))
    W33_PICKS="0.8 1.4 2.0 2.8" OWN_PICK=at2.0 an34 kandilo-$C 8 "$SWIPE25" "$RM" 51-streak-kandilo
    rchk streak-$C
  fi
  log "STREAK-$C: $(since_fatal st-$C)"
}
year_open() {  # the year story opened from „Моето“ → 0
  local k
  ready >/dev/null; tab my >/dev/null; sleep 2; top_of
  year_card_find || return 1
  tap text "$L_YEAR" >/dev/null
  for k in $(seq 1 20); do sleep 1; dump && has 'Затвори|Слайд' && return 0; done
  return 1
}
year_close() { local i; for i in 1 2 3; do dump; has 'Слайд [0-9]+ от|Затвори' || return 0; back 2; done; }
an_tree() {  # $1 — config, $2 — RM: the taps to the tree slide counted; the story opened again and the last tap recorded
  local C=$1 RM=${2:-} k n=0 st=""
  sec "R-tree-$C. „Моята читателска година“: the reading tree slide (one leaf per book)"
  mark tree-$C
  year_open || { log "TREE-$C: no year story"; return 1; }
  for k in $(seq 0 14); do
    dump
    [ "$(python3 $W34 onscreen $OUT/ui.xml $W $H 'Читателското ти дръвче' | cut -d' ' -f1)" = yes ] && { st=tree; n=$k; break; }
    a input tap $((W*88/100)) $((H/2)); sleep 1.5
  done
  log "TREE-$C: the tree slide after $n taps: ${st:-NOT FOUND}; [$(grep -oE '(text|content-desc)="[^"]*[0-9]+ листа?[^"]{0,40}' $OUT/ui.xml | head -1)]"
  year_close
  if [ "$st" = tree ] && [ $n -gt 0 ] && year_open; then
    for k in $(seq 1 $((n - 1))); do a input tap $((W*88/100)) $((H/2)); sleep 1.5; done
    W33_PICKS="0.8 1.5 2.5 3.5" OWN_PICK=at3.5 an34 tree-$C 9 "a input tap $((W*88/100)) $((H/2))" "$RM" 52-reading-tree
    dump; log "TREE-$C after: on the screen $(python3 $W34 onscreen $OUT/ui.xml $W $H 'Читателското ти дръвче'); $(grep -oE '(text|content-desc)="[^"]*[0-9]+ листа?[^"]{0,40}' $OUT/ui.xml | head -1)"
    rchk tree-$C
    year_close
  fi
  leave
}
hold_book() {  # → a book page with „Заяви книгата“ open (P_FOUND), or 1
  local u
  for u in "$BOOK_URL" "$BOOK_GRP" $(for i in 5 12 20 33 47 61 75 90; do echo "$SITE/elektronen-katalog?inv=$i"; done); do
    link "$u" >/dev/null; sleep 5
    bring_up "$L_HOLD" 3 && { log "HOLD: book $u has „Заяви книгата“"; return 0; }
    leave
  done
  return 1
}
an_hold() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} u
  sec "R-hold-$C. Hold placed (devDebug demo only): the ribbon bookmark ties a bow in the snackbar and in „Заявена“; reopened after 35 s — the tied bow, no replay"
  mark hold-$C
  w34_guard_demo || return 1
  leave
  hold_book || { log "HOLD-$C: no book with „Заяви книгата“ found — not reachable"; return 1; }
  W33_PICKS="0.4 0.8 1.2 1.8" OWN_PICK=at0.8 an34 hold-$C 9 "a input tap $P_FOUND" "$RM" 53-hold-ribbon
  dump; shot anim/hold-$C-screen >/dev/null
  log "HOLD-$C: snackbar [$(grep -oE 'text="Заявката е изпратена[^"]*"' $OUT/ui.xml | head -1)]; „Заявена“ $(has '=Заявена|text="Заявена"' && echo SHOWN || echo '?'); $(texts 8 | cut -c1-200)"
  rchk hold-$C
  back 2; leave; sleep 35
  u=$(grep -oE 'HOLD: book [^ ]+' $SUM | tail -1 | cut -d' ' -f3)
  an34 hold-again-$C 8 "link '$u' >/dev/null" "$RM"
  bring_up 'Заявена' 3; dump; log "HOLD-$C reopened after 35 s: $(texts 8 | cut -c1-200)"
  shot anim/hold-again-$C-screen >/dev/null
  leave
  log "HOLD-$C: $(since_fatal hold-$C)"
}
an_renew() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-}
  sec "R-renew-$C. Renewal (devDebug demo only, confirmed at once by the test patch): the clock spins back + the calendar flips in the snackbar"
  mark renew-$C
  w34_guard_demo || return 1
  open_link_dev my/loans 5
  bring_up "$L_RENEW" 6 || { log "RENEW-$C: no „Удължи срока“: $(texts 12 | cut -c1-200)"; back 2; return 1; }
  W33_PICKS="0.4 0.8 1.2 1.8" OWN_PICK=at1.2 an34 renew-$C 10 "a input tap $P_FOUND" "$RM" 54-renew-clock
  dump; shot anim/renew-$C-screen >/dev/null
  log "RENEW-$C: snackbar [$(grep -oE 'text="(Удължено до|Заявката е изпратена)[^"]*"' $OUT/ui.xml | head -1)]; $(texts 8 | cut -c1-200)"
  rchk renew-$C
  back 2; leave
  log "RENEW-$C: $(since_fatal renew-$C)"
}
an_worm_hist() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-} k
  sec "R-worm-$C. „Прочетени книги“: the bookworm by „Подобни книги“"
  mark hworm-$C
  open_link_dev my/history 6
  count_swipes "$L_SIMILAR" 40; k=$SW_N
  dump; log "HWORM-$C: „Подобни книги“ after $k swipes; $(python3 $W34 below $OUT/ui.xml 'Подобни книги')"
  back 2
  [ $k = 255 ] && return 1
  open_link_dev my/history 6
  [ $k -gt 0 ] && swipes_n $((k - 1))
  W33_PICKS="0.8 1.2 1.8 2.5" OWN_PICK=at1.8 an34 worm-history-$C 8 "$SWIPE25" "$RM" 55-bookworm-history
  rchk hworm-$C
  back 2; leave
}
r34_set() {  # $1 — config, $2 — RM
  local C=$1 RM=${2:-}
  t_ok "nameday $C" && an_nameday $C "$RM"
  t_ok "streak $C" && an_streak $C "$RM"
  t_ok "tree $C" && an_tree $C "$RM"
  t_ok "hold $C" && an_hold $C "$RM"
  t_ok "renew $C" && an_renew $C "$RM"
  t_ok "hworm $C" && an_worm_hist $C "$RM"
}
part_w34r() {
  local C C2=""
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk (the devstamp build failed?)"; w30_end; return; }
  REC_HOW=emu
  use_pkg $DEVSTAMP_PKG
  timeout 180 adb install -r app-devstamp.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  log "installed devstamp: $(cat apk-devstamp-ref.txt 2>/dev/null); $(ver)"
  CAND="$(cut -d' ' -f2 apk-devstamp-ref.txt 2>/dev/null)-devstamp"
  ft_app_restart; warmup
  case $PART in w34rn*) C=night; C2=nightdark;; w34rm*) C=reduced;; w34r_26) C=rot;; *) C=light; C2=dark;; esac
  RM=""; [ $C = reduced ] && RM=reduced
  OWN_DIR=""; [ "$SDK" -ge 34 ] && case $C in light) OWN_DIR=phone-light;; night) OWN_DIR=phone-night;; esac
  case $C in light) OWN_ONLY="$OWN_LIGHT";; night) OWN_ONLY="$OWN_NIGHT";; esac
  [ $C = rot ] && ROTCHK=1
  w34_cfg $([ $C = rot ] && echo light || echo $C)
  if [ $C != night ] && t_ok nostreak; then
    sec "R-nostreak-$C. A reader with no book returned in the last 21 days (flag before the first sign-in): no streak line, no flame"
    dflag on demo-nostreak
    w33_signin ns-$C no
    ready >/dev/null; tab my >/dev/null; sleep 3; top_of
    count_swipes "$L_STREAK" 10
    dump; log "STREAK-$C no-streak reader: streak line $([ $SW_N = 255 ] && echo 'none (expected)' || echo "SHOWN (unexpected): $(grep -oE "text=\"[0-9]+ ($RX_STREAK)\"" $OUT/ui.xml | head -1)"); reading card $(has 'Моето четене|My reading' && echo present || echo '?')"
    shot anim/nostreak-$C >/dev/null
    w33_fresh; w34_cfg $([ $C = rot ] && echo light || echo $C)
  fi
  sec "R0-$C. The demo reader's wave 34 animations ($CAND, $(cfg_desc))"
  w33_signin r-$C no || { log "R0-$C: sign-in FAILED"; }
  [ $C = light ] || [ $C = rot ] && t_ok member && an_member $C no
  r34_set $C "$RM"
  ROTCHK=0
  if [ -n "$C2" ] && t_ok "$C2"; then
    sec "R0-$C2. Again from a cleared app, $C2"
    [ -n "$OWN_DIR" ] && OWN_DIR=$( [ $C2 = nightdark ] && echo phone-night-dark || echo ""); OWN_ONLY="$OWN_NIGHTDARK"
    w33_fresh; w34_cfg $C2
    w33_signin r-$C2 no
    r34_set $C2 ""
    dark no
  fi
  anims 1
  grep -E '^MOTION |^NAMEDAY-|^STREAK-|^TREE-|^HOLD|^RENEW-|^HWORM-|^SAFETY|^LOGIN |^OWNER ' $SUM | cut -c1-420 > $OUT/r-summary.txt
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

# ---------------------------------------------------------------- C: cold start 1.2.53 against 1.2.54 and more
obt_round() {  # $1 — label (base-a / new-a …): 5 fresh first launches (pm clear) → TotalTime and the first page in a dump
  local L=$1 apk ref i t0 tt fp
  case $L in base*) apk=app-base.apk; ref=apk-base-ref.txt;; *) apk=app.apk; ref=apk-ref.txt;; esac
  sec "C-onb-$L. $(cut -c1-60 $ref): the onboarding's first page on a fresh install (pm clear), 5 times"
  inst $apk onb-$L $ref || return 1
  anims 1
  launch >/dev/null; sleep 8; a am force-stop $PKG; sleep 2
  : > $OUT/onb-$L.txt
  for i in 1 2 3 4 5; do
    a am force-stop $PKG; a pm clear $PKG >/dev/null 2>&1; a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1; sleep 3
    mark onbt-$L-$i
    t0=$(now_ms)
    tt=$(launch | tr -d '\r' | grep -oE 'TotalTime: [0-9]+' | grep -oE '[0-9]+')
    waitfor 'Пропусни|Skip' 30 >/dev/null; fp=$(( $(now_ms) - t0 ))
    [ $WAITED = -1 ] && fp=-1
    echo "TotalTime: ${tt:--1}" >> $OUT/onb-$L.txt
    echo "ONB-FIRST $fp" >> $OUT/onb-$L.txt
    log "ONBT $L #$i: TotalTime ${tt:-?} ms; page 1 („Пропусни“) in a dump after $fp ms; page 1 $(has 'Читалище Яворец' && echo yes || echo ?)"
    sleep 4
  done
}
c_extra() {  # $1 — label: the cached newspaper article, the timeline jank, the „За теб“ header ($CAND build installed)
  local L=$1 i p t s="" k
  sec "C-x-$L. The cached newspaper article (3 reopenings), the timeline jank (2 × 6 swipes), the „За теб“ header geometry"
  if more_tile "$L_NEWS_PAPER"; then
    for i in $(seq 1 10); do p=$(np_rows | head -1); [ -n "$p" ] && break; sleep 2; done
    if [ -n "$p" ]; then
      t=$(np_open_time "$p"); log "CX $L newspaper first open: page after $t ms"; back 2; sleep 1
      for i in 1 2 3; do t=$(np_open_time "$p"); s="$s $t"; back 2; sleep 1; done
      log "CX $L NEWSPAPER cached reopen: [$s ] ms"
    fi
    leave
  fi
  if more_tile "$L_TIMELINE"; then
    sleep 3
    for k in 1 2; do
      a dumpsys gfxinfo $PKG reset >/dev/null 2>&1
      for i in 1 2 3 4 5 6; do a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 600; sleep 0.9; done
      a dumpsys gfxinfo $PKG > $OUT/gfx-tl-$L-$k.txt 2>/dev/null
      log "CX $L TIMELINE jank pass $k: $(python3 $W34 jank $OUT/gfx-tl-$L-$k.txt)"
      top_of; sleep 1
    done
    leave
  fi
  ready >/dev/null; tab home >/dev/null; sleep 3; top_of
  count_swipes "$L_FORYOU" 16
  dump; log "CX $L HOME „За теб“: $(python3 $W34 below $OUT/ui.xml 'За теб')"
  shot cs/$L-for-you >/dev/null
  top_of
}
part_w34c() {
  local L
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c
  [ -f app-base.apk ] || log "app-base.apk MISSING — no 1.2.53 to compare"
  w30_cfg cs; CAND_SAVE=$CAND
  for L in base-1 new-1 new-2 base-2 base-3 new-3 new-4 base-4; do
    t_ok "cs $L" && { cs_round $L; case $L in base-1|new-1) t_ok "cx $L" && c_extra $L;; esac; CAND=$CAND_SAVE; }
  done
  sec "C9. Cold start summary (TotalTime of am start -W, ms; 20 per build and mode when every round ran)"
  cat $OUT/start-base-*-installed.txt > $OUT/start-base-installed-all.txt; cat $OUT/start-new-*-installed.txt > $OUT/start-new-installed-all.txt
  cat $OUT/start-base-*-sp.txt > $OUT/start-base-sp-all.txt; cat $OUT/start-new-*-sp.txt > $OUT/start-new-sp-all.txt
  for f in base-installed-all new-installed-all base-sp-all new-sp-all; do python3 $H_/parse.py starts $OUT/start-$f.txt "$f" | tee -a $SUM; done
  for L in base-a new-a new-b base-b; do t_ok "onb $L" && obt_round $L; done
  sec "C10. Onboarding first page on a fresh install (TotalTime and the first dump with page 1)"
  cat $OUT/onb-base-*.txt > $OUT/onb-base-all.txt 2>/dev/null; cat $OUT/onb-new-*.txt > $OUT/onb-new-all.txt 2>/dev/null
  for f in base new; do
    python3 $H_/parse.py starts $OUT/onb-$f-all.txt "onboarding $f TotalTime" | tee -a $SUM
    log "ONB-FIRST $f: $(grep -oE 'ONB-FIRST -?[0-9]+' $OUT/onb-$f-all.txt | awk '{print $2}' | sort -n | tr '\n' ' ') → median $(grep -oE 'ONB-FIRST [0-9]+' $OUT/onb-$f-all.txt | awk '{print $2}' | sort -n | awk '{a[NR]=$1} END{if(NR) print (NR%2 ? a[(NR+1)/2] : (a[NR/2]+a[NR/2+1])/2); else print "?"}') ms"
  done
  grep -h '^START \|^ONB-FIRST \|^ONBT \|^CX ' $SUM | cut -c1-240 > $OUT/cs-summary.txt
  w30_end
}

# ---------------------------------------------------------------- D: upgrade 1.2.53 → 1.2.54 (release, guest data)
part_w34u() {
  local r s p
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w30c
  sec "U0. Install 1.2.53 ($(cut -c1-90 apk-base-ref.txt)) — fresh"
  inst app-base.apk base apk-base-ref.txt || { log "BASE install failed — part stops"; w30_end; return; }
  CAND=1.2.53
  w30_cfg base; DENS=$(dens)
  launch >/dev/null; sleep 8; dismiss; ready; dims
  warmup
  sec "U1. On 1.2.53: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица"
  bell_set "$T_IGN" b-bell-ignazhden; leave
  bell_set "$T_SIL" b-bell-silivistri; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added" || log "WANT: 399560 not added"
  want_add "$BOOK_GRP" && log "WANT: $INV_GRP added" || log "WANT: $INV_GRP not added"
  if open_want_list; then cap b-want-list 1; log "WANT list on 1.2.53: $(texts 14 | cut -c1-300)"; fi
  leave
  if pal_picker; then pal_set shevitsa; cap b-palette 0; log "PALETTE on 1.2.53: $(pal_info)"; leave; fi
  home_top; cap b-home 0
  a am force-stop $PKG; sleep 2
  w29_pull before
  sec "U2. adb install -r of 1.2.54 over 1.2.53, the first launch recorded (no intro, no celebration expected; the season scene may play)"
  mark upd-pre
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1)
  log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt)
  sleep 3
  mark upd-first
  w30_cfg upgraded
  W33_PICKS="2 4 6 8" an34 upgrade-first 14 "launch >/dev/null" ""
  sleep 2; wn36 01-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  sleep 2; dismiss; ready >/dev/null; cap u-01-first-screen 0
  log "UPGRADE first screen: intro $(has 'Пропусни|Skip' && echo 'SHOWN (unexpected)' || echo none); $(texts 10 | cut -c1-260)"
  home_info upgraded
  sleep 10
  log "UPGRADE first launch: $(since_fatal upd-first); process $(a pidof $PKG | tr -d '\r')"
  w29_pull after-open
  sec "U3. After the update: the bells, „Искам да прочета“, the palette, every tab"
  ev_open "$T_IGN" && { s=$(bell_state); cap u-leaf-ignazhden 0; log "UPGRADE bell Игнажден: $s (expected SET)"; }; leave
  ev_open "$T_SIL" && { s=$(bell_state); cap u-leaf-silivistri 0; log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then cap u-want-list 1; log "WANT list on 1.2.54: $(texts 14 | cut -c1-300)"; fi
  leave
  if pal_picker; then cap u-palette 0; log "UPGRADE palette: $(pal_info) (expected Шевица)"; leave; fi
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap u-tab-$t 0; done
  sec "U4. A third book into „Искам да прочета“ after the update: the normal snackbar, NO first-book confetti"
  leave; link "$BOOK_OFF" >/dev/null; sleep 5; p=$(want_xy)
  if [ -n "$p" ]; then
    an34 upgrade-want-third 8 "a input tap $p" ""
    dump; log "U4 snackbar [$(grep -oE 'text="(Добавена|Първата ти книга)[^"]*"' $OUT/ui.xml | head -1)] (expected „Добавена…“)"
  else log "U4: no „Искам да прочета“ on the book"; fi
  leave
  a am force-stop $PKG; sleep 1; w29_pull after-ui
  log "UPGRADE: $(since_fatal upd-pre)"
  a svc power stayon false
  w30_end
}

# ---------------------------------------------------------------- D: upgrade with the demo reader signed in
part_w34d() {
  local r s p
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  [ -f app-dev-base.apk ] && [ -f app-dev-ns.apk ] || { log "app-dev-base.apk / app-dev-ns.apk missing"; w30_end; return; }
  REC_HOW=emu
  use_pkg $DEVSTAMP_PKG
  a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r app-dev-base.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  log "installed 1.2.53 devDebug: $(cat apk-dev-base-ref.txt 2>/dev/null); $(ver)"
  CAND=1.2.53-dev
  launch >/dev/null; sleep 8; dismiss; ready; dims; warmup
  w30_cfg dev-base; DENS=$(dens)
  sec "D1. On 1.2.53 devDebug: the demo reader („$RNAME“) signed in (remember me), a bell, „Искам да прочета“ ×2, palette Шевица, Моето / loans / history opened"
  w33_signin base no || log "D1: the sign-in on 1.2.53 FAILED"
  bell_set "$T_IGN" d-bell-ignazhden; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added" || log "WANT: 399560 not added"
  want_add "$BOOK_GRP" && log "WANT: $INV_GRP added" || log "WANT: $INV_GRP not added"
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.53: $(pal_info)"; leave; fi
  open_link_dev my/loans 5; back 2; open_link_dev my/history 5; back 2; leave
  a am force-stop $PKG; sleep 2
  sec "D2. adb install -r of the 1.2.54 devDebug, the first launch recorded (an ordinary day: no name day, no celebration)"
  mark dupd
  r=$(timeout 180 adb install -r app-dev-ns.apk 2>&1 | tr -d '\r' | tail -1)
  log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f2 apk-dev-ns-ref.txt 2>/dev/null)-dev
  w30_cfg dev-upgraded
  W33_PICKS="2 4 6 8" an34 dev-upgrade-first 14 "launch >/dev/null" ""
  sleep 2; wn36 d-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  sleep 2; dismiss; ready >/dev/null; sleep 2
  ready >/dev/null; tab home >/dev/null; sleep 1
  an34 dev-upgrade-my 8 "a input tap \$(python3 \$H_/find.py \$OUT/ui.xml --tab '=My library|=Моето' '=More|=Още')" ""
  dump; shot anim/dev-upgrade-my-screen >/dev/null
  log "D2 Моето ($(a "date '+%d.%m.%Y'" | tr -d '\r')): $(has "$RNAME" && echo 'still SIGNED IN' || echo 'NOT signed in'); name-day greeting $(has "$RX_NAMEDAY" && echo 'SHOWN (UNEXPECTED — not the name day)' || echo 'none (expected)'); $(texts 8 | cut -c1-200)"
  count_swipes "$L_STREAK" 12; dump; log "D2 streak: [$(grep -oE "text=\"[0-9]+ ($RX_STREAK)\"" $OUT/ui.xml | head -1)]"
  top_of
  sec "D3. Data after the update: the bell, „Искам да прочета“, the palette"
  ev_open "$T_IGN" && { s=$(bell_state); log "D3 bell Игнажден: $s (expected SET)"; }; leave
  if open_want_list; then log "D3 want list: $(texts 14 | cut -c1-300)"; fi; leave
  if pal_picker; then log "D3 palette: $(pal_info) (expected Шевица)"; leave; fi
  sec "D4. „Моите книги“ and „Прочетени книги“ after the update"
  an34 dev-upgrade-loans 8 "open_link_dev my/loans 0" ""
  dump; log "D4 loans: $(texts 10 | cut -c1-240)"
  back 2
  an34 dev-upgrade-history 9 "open_link_dev my/history 0" ""
  dump; log "D4 History snackbar [$(grep -oE 'text="Прочете [0-9]+ книги[^"]*"' $OUT/ui.xml | head -1)]"
  back 2
  sec "D5. A third book into „Искам да прочета“: no first-book confetti"
  leave; link "$BOOK_OFF" >/dev/null; sleep 5; p=$(want_xy)
  [ -n "$p" ] && { an34 dev-upgrade-want-third 8 "a input tap $p" ""; dump; log "D5 snackbar [$(grep -oE 'text="(Добавена|Първата ти книга)[^"]*"' $OUT/ui.xml | head -1)]"; }
  leave
  sec "D6. The name day after the update: the device date → 4.01.2027 — the posy once; a restart — static; back to today — none"
  OWN_DIR=""
  an_nameday upgraded ""
  sec "D7. Sign out (diary kept) and sign in again after the update"
  dv_signout keep d-so
  w33_signin after-upgrade no
  log "DEV UPGRADE: $(since_fatal dupd)"
  grep -E '^MOTION |^NAMEDAY-|^LOGIN |snackbar|^D[0-9]' $SUM | cut -c1-420 > $OUT/d-summary.txt
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

# ---------------------------------------------------------------- control: a cold start after a date jump, 1.2.53 against 1.2.54
part_w34x() {
  local L apk ref
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c
  w30_cfg x; DENS=$(dens)
  for L in base new; do
    case $L in base) apk=app-base.apk; ref=apk-base-ref.txt;; *) apk=app.apk; ref=apk-ref.txt;; esac
    sec "X-$L. $(cut -c1-60 $ref): a cold start recorded after the device date is moved (run 1: on 1.2.54 a frame of Начало, then the splash again, then Начало — is it the same on 1.2.53?)"
    inst $apk x-$L $ref || continue
    CAND=$(cut -d' ' -f1 $ref)
    launch >/dev/null; sleep 8; dismiss; ready >/dev/null; dims
    tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; tab home >/dev/null; sleep 3
    an_dates $L "" season 121810002026.00:winter 070810002027.00:summer
    W33_PICKS="3 5 7 9" an34 nodate-$L 16 "a am force-stop $PKG; sleep 1; launch >/dev/null" ""
  done
  grep -E '^MOTION |^SCENE |^DATE ' $SUM | cut -c1-400 > $OUT/x-summary.txt
  w30_end
}

# ---------------------------------------------------------------- run 3: owner candidates by burst screenshots
# Run 2's automatic picks missed five owner shots (the summer scene, the onboarding door, the bookworm, the name-day posy,
# the tree): here full-size screencaps are taken back to back right after the action (no uiautomator dump in between —
# it waits for the animations to end), and the owner set is chosen from them by hand afterwards.
burst() {  # $1 — name, $2 — count: screencaps back to back → shots/owner/cand/$1/NN.png
  local i d=$OUT/shots/owner/cand/$1
  mkdir -p $d
  for i in $(seq -w 1 $2); do timeout 10 adb exec-out screencap -p > $d/$i.png 2>/dev/null; done
  find $d -size -2k -delete 2>/dev/null
  log "BURST $1: $(ls $d | wc -l) screenshots"
}
part_w34o() {
  local k n i
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  w34_cfg light
  sec "O1. The summer scene (8.07.2027): a cold start, screenshots back to back from the first frame"
  w29_tz; set_date34 070810002027.00; w29_sysdlg
  a am force-stop $PKG; sleep 1
  launch >/dev/null; burst 04-season-summer 28
  ft_date_restore; ft_app_restart
  sec "O2. The onboarding door: pm clear, a cold start, screenshots back to back"
  a am force-stop $PKG; a pm clear $PKG >/dev/null 2>&1
  a cmd locale set-app-locales $PKG --locales bg-BG >/dev/null 2>&1; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
  launch >/dev/null; burst 30-onboarding-door 30
  dump; log "O2 page: $(texts 6 | cut -c1-200)"
  tap text '=Пропусни|=Skip' >/dev/null; sleep 4; dismiss; ready >/dev/null
  w34_cfg light
  sec "O3. The bookworm by „За теб“ (a new process, k−1 swipes, then the last swipe and screenshots)"
  ready >/dev/null; sleep 2; top_of
  count_swipes "$L_FORYOU" 16; k=$SW_N
  log "O3: „За теб“ after $k swipes"
  if [ $k != 255 ]; then
    a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 8; dismiss
    [ $k -gt 0 ] && swipes_n $((k - 1))
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; burst 47-bookworm-home 18
    dump; log "O3 after: $(python3 $W34 below $OUT/ui.xml 'За теб'); $(texts 6 | cut -c1-160)"
  fi
  [ -f app-devstamp.apk ] || { w30_end; return; }
  sec "O4. The reader (devstamp): the name-day posy on 4.01.2027 and the tree slide"
  REC_HOW=emu
  use_pkg $DEVSTAMP_PKG
  timeout 180 adb install -r app-devstamp.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  ft_app_restart; warmup; w34_cfg light
  w33_signin o no
  w29_tz; set_date34 $NAMEDAY_DATE; w29_sysdlg
  ft_app_restart; sleep 2; dump
  a input tap $(python3 $H_/find.py $OUT/ui.xml --tab '=My library|=Моето' '=More|=Още'); burst 50-nameday-geranium 24
  dump; log "O4 Моето: $(grep -oE "text=\"$RX_NAMEDAY[^\"]*\"" $OUT/ui.xml | head -1)"
  ft_date_restore; ft_app_restart
  if year_open; then
    for n in $(seq 0 14); do
      dump
      [ "$(python3 $W34 onscreen $OUT/ui.xml $W $H 'Читателското ти дръвче' | cut -d' ' -f1)" = yes ] && break
      rm -rf $OUT/shots/owner/cand/52-reading-tree
      a input tap $((W*88/100)) $((H/2)); burst 52-reading-tree 12
    done
    log "O4 tree: after $n taps $(python3 $W34 onscreen $OUT/ui.xml $W $H 'Читателското ти дръвче') (the last burst kept)"
    year_close
  fi
  leave
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

part_w34p() {  # run 4: the year story runs by itself — one long burst from its opening (the tree slide grows on its own)
  helper_install
  anims 1; mark w30c; ime_init
  [ -f app-devstamp.apk ] || { w30_end; return; }
  use_pkg $DEVSTAMP_PKG
  timeout 180 adb install -r app-devstamp.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  ft_app_restart; warmup; w34_cfg light
  w33_signin p no
  sec "P1. „Моята читателска година“ opened and left to run: screenshots back to back for the whole story"
  if year_open; then burst 52-reading-tree 150; dump; log "P1 end: $(grep -oE 'content-desc="[^"]{0,90}' $OUT/ui.xml | head -2 | tr '\n' ' ')"; year_close; fi
  leave
  sec "P2. A renewal (devDebug demo only, confirmed at once by the test patch): screenshots back to back after the tap"
  if w34_guard_demo; then
    open_link_dev my/loans 5
    if bring_up "$L_RENEW" 6; then a input tap $P_FOUND; burst 54-renew-clock 16; dump; log "P2: $(texts 8 | cut -c1-200)"; fi
    back 2; leave
  fi
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

part_w34c_all() {
  case "$W34C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w34x*) part_w34x;;
    w34o*) part_w34o;;
    w34p*) part_w34p;;
    w34f*) part_w34f;;
    w34t*) part_w34t;;
    w34b*) part_w34b;;
    w34r*) part_w34r;;
    w34c*) part_w34c;;
    w34u*) part_w34u;;
    w34d*) part_w34d;;
  esac
  return 0
}
